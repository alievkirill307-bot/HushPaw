'''Android integration layer for the embedded Telegram WS proxy.

The desktop project (``proxy/``) is run inside the ByeByeDPI process via
Chaquopy.  Kotlin never touches ``proxy_config`` directly: it sends a JSON
configuration to :func:`start`, polls :func:`get_state` / :func:`get_stats`
and receives log lines through the ``TgProxyBridge`` Java class.

Everything that touches the proxy singleton runs on a dedicated worker
thread with its own asyncio loop, so the proxy keeps working while the UI
is destroyed and survives activity re-creation.
'''

from __future__ import annotations
import asyncio
import json
import logging
import os
import threading
import time
import traceback
from collections import deque
from typing import (Any, Deque, Dict, Optional)
_state_lock = threading.Lock()
_thread: Optional[threading.Thread] = None
_loop: Optional[asyncio.AbstractEventLoop] = None
_stop_event: Optional[asyncio.Event] = None
_stop_requested = threading.Event()
_state = 'stopped'
_error: Optional[str] = None
_secret = ''
_dd_link = ''
_ee_link = ''
_port = 1443
_host = '127.0.0.1'
_started_at = 0.0
_MAX_LOGS = 500
_logs: Deque[Dict[str, Any]] = deque(maxlen=_MAX_LOGS)
_logs_lock = threading.Lock()
_log_seq = 0
_handler: Optional[logging.Handler] = None
_bridge_cls = None
_log = logging.getLogger('tg-mtproto-proxy')

def _bridge():
    '''Return the Kotlin bridge class, or ``None`` outside of Android.'''

    global _bridge_cls
    if _bridge_cls is None:
        try:
            from java import jclass
            _bridge_cls = jclass('io.github.romanvht.byedpi.tgproxy.TgProxyBridge')
        except Exception:
            _bridge_cls = False
    return _bridge_cls or None

def _call_bridge(name: str, *args) -> None:
    cls = _bridge()
    if cls is None:
        return
    try:
        getattr(cls, name)(*args)
    except Exception:
        pass

class _BridgeLogHandler(logging.Handler):
    def emit(self, record: logging.LogRecord) -> None:
        global _log_seq
        try:
            msg = record.getMessage()
        except Exception:
            msg = str(record.msg)
        if record.exc_info:
            try:
                msg += '\n' + ''.join(traceback.format_exception(*record.exc_info))
            except Exception:
                pass
        with _logs_lock:
            _log_seq += 1
            entry = {'id': _log_seq, 't': int(time.time() * 1000), 'level': record.levelname, 'msg': msg}
            _logs.append(entry)
        _call_bridge('onLog', record.levelname, msg)


def _setup_logging(verbose: bool) -> None:
    global _handler
    root = logging.getLogger()
    root.setLevel(logging.DEBUG if verbose else logging.INFO)
    if _handler is None:
        _handler = _BridgeLogHandler()
    if _handler not in root.handlers:
        root.addHandler(_handler)
    for name in ('asyncio', 'httpx', 'httpcore', 'urllib3'):
        logging.getLogger(name).setLevel(logging.WARNING)

def set_verbose(verbose: bool) -> None:
    logging.getLogger().setLevel(logging.DEBUG if verbose else logging.INFO)

def _normalize_secret(value: Any) -> str:
    secret = str(value or '').strip().lower()
    if len(secret) == 32:
        try:
            bytes.fromhex(secret)
            return secret
        except ValueError:
            pass
    return os.urandom(16).hex()

def _apply_config(cfg: Dict[str, Any]) -> None:
    from proxy.config import (proxy_config, coerce_domain_list, parse_dc_ip_list)
    proxy_config.port = int(cfg.get('port', 1443))
    proxy_config.host = str(cfg.get('host') or '127.0.0.1')
    proxy_config.secret = _normalize_secret(cfg.get('secret'))
    try:
        proxy_config.buffer_size = max(4, int(cfg.get('buffer_kb', 256))) * 1024
    except (TypeError, ValueError):
        proxy_config.buffer_size = 262144
    try:
        proxy_config.pool_size = max(0, int(cfg.get('pool_size', 4)))
    except (TypeError, ValueError):
        proxy_config.pool_size = 4
    proxy_config.fallback_cfproxy = not bool(cfg.get('no_cfproxy', False))
    proxy_config.cfproxy_h2_media = not bool(cfg.get('no_h2', False))
    proxy_config.disable_secure = bool(cfg.get('no_secure', False))
    proxy_config.proxy_protocol = bool(cfg.get('proxy_protocol', False))
    proxy_config.force_test_dc = bool(cfg.get('force_test_dc', False))
    proxy_config.fake_tls_domain = str(cfg.get('fake_tls_domain') or '').strip()
    proxy_config.upstream_socks = str(cfg.get('upstream_socks') or '').strip()
    proxy_config.upstream_socks_fallback = bool(cfg.get('upstream_socks_fallback', True))
    proxy_config.cfproxy_user_domains = coerce_domain_list(cfg.get('cfproxy_domains') or [])
    proxy_config.cfproxy_worker_domains = coerce_domain_list(cfg.get('cfproxy_worker_domains') or [])
    dc_list = cfg.get('dc_ip') or []
    if dc_list:
        try:
            proxy_config.dc_redirects = parse_dc_ip_list(list(dc_list))
            return
        except ValueError as exc:
            _log.warning('Ignoring invalid DC redirect list: %s', exc)
            return

def _build_links(secret: str) -> None:
    global _dd_link, _ee_link
    from proxy.config import proxy_config
    from proxy.utils import get_link_host
    link_host = get_link_host(proxy_config.host) or '127.0.0.1'
    port = proxy_config.port
    _dd_link = f'tg://proxy?server={link_host}&port={port}&secret=dd{secret}'
    ftls = proxy_config.fake_tls_domain
    if ftls:
        _ee_link = f'tg://proxy?server={link_host}&port={port}&secret=ee{secret}{ftls.encode("ascii").hex()}'
        return
    _ee_link = ''

def start(config_json: str) -> str:
    '''Start the proxy on a worker thread.  Returns immediately.'''

    global _state, _error, _stop_requested, _thread
    with _state_lock:
        if _thread is not None and _thread.is_alive():
            return json.dumps({'ok': True, 'state': _state, 'port': _port, 'secret': _secret, 'dd_link': _dd_link, 'ee_link': _ee_link})
        _state = 'starting'
        _error = None
        _stop_requested = threading.Event()
        _thread = threading.Thread(target=_thread_main, args=(config_json or '{}',), name='tgws-proxy', daemon=True)
        _thread.start()
    return json.dumps({'ok': True, 'state': 'starting'})

def stop() -> str:
    '''Ask the proxy to stop and wait (bounded) for the worker thread.'''

    global _state
    request_stop()
    with _state_lock:
        if _state in ('running', 'starting'):
            _state = 'stopping'
    thread = _thread
    if thread is not None and thread.is_alive() and thread is not threading.current_thread():
        thread.join(timeout=8)
    return get_state()

def request_stop() -> None:
    '''Signal the worker thread without waiting (safe on the UI thread).'''

    _stop_requested.set()
    loop = _loop
    event = _stop_event
    if loop is not None and event is not None:
        try:
            loop.call_soon_threadsafe(event.set)
            return
        except RuntimeError:
            return

def get_state() -> str:
    with _state_lock:
        uptime = int(time.time() - _started_at) if _started_at else 0
        running = _state == 'running'
        return json.dumps({'state': _state, 'running': running, 'port': _port, 'host': _host, 'secret': _secret, 'dd_link': _dd_link, 'ee_link': _ee_link, 'error': _error, 'uptime': uptime})

def is_running() -> bool:
    return _state == 'running'

def get_logs(since: int = 0, limit: int = _MAX_LOGS) -> str:
    with _logs_lock:
        items = [e for e in _logs if e['id'] > since]
        if limit and len(items) > limit:
            items = items[-limit:]
        return json.dumps({'next': _log_seq, 'items': items})

def clear_logs() -> None:
    global _log_seq
    with _logs_lock:
        _logs.clear()
        _log_seq = 0

_STAT_FIELDS = ('connections_total', 'connections_active', 'connections_ws', 'connections_h2', 'h2_tcp_connections', 'h2_requests', 'h2_errors', 'connections_tcp_fallback', 'connections_cfproxy', 'connections_fronting', 'connections_bad', 'connections_masked', 'ws_errors', 'bytes_up', 'bytes_down', 'pool_hits', 'pool_misses', 'cf_pool_hits', 'cf_pool_misses')

def get_stats() -> str:
    try:
        from proxy.stats import stats
    except Exception:
        return '{}'
    data = {name: int(getattr(stats, name, 0)) for name in _STAT_FIELDS}
    with _state_lock:
        data['uptime'] = int(time.time() - _started_at) if _started_at else 0
    return json.dumps(data)

def get_dd_link() -> str:
    return _dd_link

def get_ee_link() -> str:
    return _ee_link

def get_secret() -> str:
    return _secret

def _thread_main(config_json: str) -> None:
    global _secret, _port, _host, _loop, _stop_event, _state, _error, _started_at
    stop_event = None
    loop = None
    try:
        cfg = json.loads(config_json or '{}')
        _setup_logging(bool(cfg.get('verbose', False)))
        _log.info('Loading Telegram WS proxy engine')
        _apply_config(cfg)
        from proxy.config import proxy_config
        from proxy.tg_ws_proxy import _run as run_proxy
        with _state_lock:
            _secret = proxy_config.secret
            _port = proxy_config.port
            _host = proxy_config.host
        _build_links(_secret)
        loop = asyncio.new_event_loop()
        asyncio.set_event_loop(loop)
        stop_event = asyncio.Event()
        with _state_lock:
            _loop = loop
            _stop_event = stop_event
        if _stop_requested.is_set():
            stop_event.set()
        def on_listening() -> None:
            global _state, _error, _started_at
            with _state_lock:
                _state = 'running'
                _error = None
                _started_at = time.time()
                port = _port
            _log.info('Proxy is listening on %s:%d', proxy_config.host, proxy_config.port)
            _call_bridge('onStarted', int(port))
            _call_bridge('onStateChanged', 'running')

        loop.run_until_complete(run_proxy(stop_event, on_listening))
    except asyncio.CancelledError:
        pass
    except BaseException as exc:
        message = f'{type(exc).__name__}: {exc}'
        with _state_lock:
            _state = 'error'
            _error = message
        _log.error('Proxy failed: %s\n%s', message,
                   ''.join(traceback.format_exception(type(exc), exc, exc.__traceback__)))
        _call_bridge('onError', message)
        _call_bridge('onStateChanged', 'error')
    finally:
        with _state_lock:
            _loop = None
            _stop_event = None
            if _state != 'error':
                _state = 'stopped'
            _started_at = 0.0
            final_state = _state
        if loop is not None:
            try:
                loop.run_until_complete(loop.shutdown_asyncgens())
            except Exception:
                pass
            try:
                loop.close()
            except Exception:
                pass
        if final_state != 'error':
            _log.info('Proxy stopped')
            _call_bridge('onStopped')
        _call_bridge('onStateChanged', final_state)


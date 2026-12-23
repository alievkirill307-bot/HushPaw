'''Outbound connection helper.

All proxy-initiated connections go through :func:`open_stream`, which
optionally tunnels them through an upstream SOCKS5 server (ByeDPI on
Android).  Keeping the choice in one place makes the rest of the code
independent of the transport.
'''

from __future__ import annotations
import asyncio
import logging
from typing import Optional
from .config import proxy_config
from . import socks5
log = logging.getLogger('tg-mtproto-proxy')

def socks_enabled() -> bool:
    return bool(proxy_config.upstream_socks)

async def open_stream(host: str, port: int, *, ssl=None, server_hostname: Optional[str] = None, timeout: Optional[float] = None):
    '''Open a TCP (optionally TLS) connection, honouring upstream SOCKS5.'''

    if proxy_config.upstream_socks:
        try:
            return await socks5.open_connection(host, port, ssl=ssl, server_hostname=server_hostname, socks_addr=proxy_config.upstream_socks, timeout=timeout if timeout is not None else 10.0)
        except (OSError, asyncio.TimeoutError) as exc:
            if not proxy_config.upstream_socks_fallback:
                raise
            log.warning('Upstream SOCKS5 %s failed (%s); connecting directly', proxy_config.upstream_socks, exc)
    kwargs = {}
    if ssl is not None:
        kwargs['ssl'] = ssl
        kwargs['server_hostname'] = server_hostname or host
    connection = asyncio.open_connection(host, port, **kwargs)
    if timeout is not None:
        return await asyncio.wait_for(connection, timeout)
    return await connection


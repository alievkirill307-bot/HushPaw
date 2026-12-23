'''Minimal asyncio SOCKS5 client used for the optional upstream proxy.

The Android build can route every outbound connection through the local
ByeDPI SOCKS5 server (``127.0.0.1:<port>``).  ByeDPI applies its DPI
evasion strategy to the forwarded TCP stream, so the Telegram WS proxy
keeps working even when direct TLS to Telegram/CloudFlare is blocked.

Only the "no authentication" method and the CONNECT command are needed.
Domain names are sent as-is (ATYP=3): ByeDPI resolves them itself, which
also keeps DNS resolution on the proxy side.
'''

from __future__ import annotations
import asyncio
import ipaddress
import logging
import socket
import struct
from typing import Optional, Tuple
log = logging.getLogger('tg-mtproto-proxy')
SOCKS5_VERSION = 5
SOCKS5_CMD_CONNECT = 1
SOCKS5_ATYP_IPV4 = 1
SOCKS5_ATYP_DOMAIN = 3
SOCKS5_ATYP_IPV6 = 4
_REPLY_REASONS = {1: 'general SOCKS server failure', 2: 'connection not allowed by ruleset', 3: 'network unreachable', 4: 'host unreachable', 5: 'connection refused', 6: 'TTL expired', 7: 'command not supported', 8: 'address type not supported'}

class Socks5Error(OSError):
    '''Raised when the SOCKS5 proxy rejects or breaks the connection.'''

def parse_addr(value: str) -> Tuple[str, int]:
    '''Parse ``host:port`` / ``[ipv6]:port``.'''

    value = (value or '').strip()
    if not value:
        raise ValueError('empty SOCKS5 address')
    if value.startswith('['):
        host, sep, port = value[1:].partition(']:')
        if not sep:
            raise ValueError(f'invalid SOCKS5 address: {value!r}')
    else:
        host, sep, port = value.rpartition(':')
        if not sep:
            raise ValueError(f'invalid SOCKS5 address {value!r}, expected host:port')
    if not host:
        raise ValueError(f'invalid SOCKS5 address: {value!r}')
    try:
        port_num = int(port)
    except ValueError:
        raise ValueError(f'invalid SOCKS5 port: {port!r}') from None
    if not 1 <= port_num <= 65535:
        raise ValueError(f'invalid SOCKS5 port: {port_num}')
    return host, port_num

async def _recv_exactly(sock: socket.socket, size: int, deadline: float) -> bytes:
    loop = asyncio.get_running_loop()
    buf = bytearray()
    while len(buf) < size:
        remaining = deadline - loop.time()
        if remaining <= 0:
            raise asyncio.TimeoutError()
        chunk = await asyncio.wait_for(loop.sock_recv(sock, size - len(buf)), remaining)
        if not chunk:
            raise Socks5Error('SOCKS5 proxy closed the connection')
        buf.extend(chunk)
    return bytes(buf)

async def _send_all(sock: socket.socket, data: bytes, deadline: float) -> None:
    loop = asyncio.get_running_loop()
    remaining = deadline - loop.time()
    if remaining <= 0:
        raise asyncio.TimeoutError()
    await asyncio.wait_for(loop.sock_sendall(sock, data), remaining)

def _build_request(host: str, port: int) -> bytes:
    try:
        ip = ipaddress.ip_address(host)
    except ValueError:
        data = host.encode('idna')
        if not data or len(data) > 255:
            raise Socks5Error(f'invalid SOCKS5 domain: {host!r}') from None
        return bytes((SOCKS5_VERSION, SOCKS5_CMD_CONNECT, 0, SOCKS5_ATYP_DOMAIN, len(data))) + data + struct.pack('>H', port)
    atyp = SOCKS5_ATYP_IPV4 if ip.version == 4 else SOCKS5_ATYP_IPV6
    return bytes((SOCKS5_VERSION, SOCKS5_CMD_CONNECT, 0, atyp)) + ip.packed + struct.pack('>H', port)

async def _handshake(sock: socket.socket, host: str, port: int, deadline: float) -> None:
    await _send_all(sock, b'\x05\x01\x00', deadline)
    ver, method = await _recv_exactly(sock, 2, deadline)
    if ver != SOCKS5_VERSION:
        raise Socks5Error(f'unexpected SOCKS5 version: {ver}')
    if method != 0:
        raise Socks5Error('SOCKS5 proxy requires authentication')
    await _send_all(sock, _build_request(host, port), deadline)
    ver, rep, _rsv, atyp = await _recv_exactly(sock, 4, deadline)
    if ver != SOCKS5_VERSION:
        raise Socks5Error(f'unexpected SOCKS5 version: {ver}')
    if rep != 0:
        reason = _REPLY_REASONS.get(rep, f'error {rep}')
        raise Socks5Error(f'SOCKS5 CONNECT failed: {reason}')
    if atyp == SOCKS5_ATYP_IPV4:
        await _recv_exactly(sock, 4, deadline)
    elif atyp == SOCKS5_ATYP_IPV6:
        await _recv_exactly(sock, 16, deadline)
    elif atyp == SOCKS5_ATYP_DOMAIN:
        length = (await _recv_exactly(sock, 1, deadline))[0]
        await _recv_exactly(sock, length, deadline)
    else:
        raise Socks5Error(f'unsupported SOCKS5 address type: {atyp}')
    await _recv_exactly(sock, 2, deadline)

async def open_connection(host: str, port: int, *, ssl=None, server_hostname: Optional[str] = None, socks_addr: str, timeout: float = 10.0):
    '''Open a TCP/TLS stream to ``host:port`` through a SOCKS5 proxy.'''

    socks_host, socks_port = parse_addr(socks_addr)
    loop = asyncio.get_running_loop()
    deadline = loop.time() + timeout
    infos = await asyncio.wait_for(loop.getaddrinfo(socks_host, socks_port, type=socket.SOCK_STREAM), timeout)
    if not infos:
        raise Socks5Error(f'cannot resolve SOCKS5 proxy {socks_host!r}')
    family, socktype, proto, _canonname, sockaddr = infos[0]
    sock = socket.socket(family, socktype, proto)
    sock.setblocking(False)
    try:
        remaining = deadline - loop.time()
        if remaining <= 0:
            raise asyncio.TimeoutError()
        await asyncio.wait_for(loop.sock_connect(sock, sockaddr), remaining)
        await _handshake(sock, host, port, deadline)
        if ssl is None:
            reader, writer = await asyncio.open_connection(sock=sock)
        else:
            reader, writer = await asyncio.open_connection(sock=sock, ssl=ssl, server_hostname=server_hostname or host)
        return reader, writer
    except BaseException:
        try:
            sock.close()
        except OSError:
            pass
        raise


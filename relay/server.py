"""Private two-player TLS relay for Lemuroid. Python 3.11+. No ROM hosting."""
import argparse
import asyncio
import re
import ssl

waiting = {}
clients = set()


async def pump(reader, writer):
    while data := await reader.read(65536):
        writer.write(data)
        await asyncio.wait_for(writer.drain(), 30)


async def pair(left, right):
    a, b = left
    c, d = right
    b.write(b"\x01")
    d.write(b"\x01")
    await asyncio.gather(b.drain(), d.drain())
    tasks = [asyncio.create_task(pump(a, d)), asyncio.create_task(pump(c, b))]
    try:
        await asyncio.wait(tasks, return_when=asyncio.FIRST_COMPLETED)
    finally:
        for task in tasks:
            task.cancel()
        await asyncio.gather(*tasks, return_exceptions=True)


async def handle(reader, writer):
    if len(clients) >= 64:
        writer.close()
        return
    clients.add(writer)
    slot = None
    done = None
    try:
        line = await asyncio.wait_for(reader.readline(), 10)
        match = re.fullmatch(rb"LR1 ([HJ]) ([a-f0-9]{32})\n", line)
        if not match:
            return
        role, code = match.groups()
        if role == b"H":
            if code in waiting or len(waiting) >= 24:
                return
            slot = asyncio.get_running_loop().create_future()
            waiting[code] = slot
            try:
                guest, done = await asyncio.wait_for(slot, 180)
            finally:
                if waiting.get(code) is slot:
                    del waiting[code]
            if not reader.at_eof():
                await pair((reader, writer), guest)
        else:
            dest = waiting.pop(code, None)
            if dest is None or dest.done():
                return
            finished = asyncio.Event()
            dest.set_result(((reader, writer), finished))
            await finished.wait()
    except (OSError, TimeoutError, ValueError):
        pass
    finally:
        if done is not None:
            done.set()
        clients.discard(writer)
        writer.close()


async def main(args):
    context = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
    context.minimum_version = ssl.TLSVersion.TLSv1_2
    context.load_cert_chain(args.cert, args.key)
    server = await asyncio.start_server(handle, args.bind, args.port, ssl=context,
                                        limit=65536, ssl_handshake_timeout=8)
    async with server:
        await server.serve_forever()


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--cert", required=True)
    parser.add_argument("--key", required=True)
    parser.add_argument("--bind", default="127.0.0.1")
    parser.add_argument("--port", type=int, default=55436)
    asyncio.run(main(parser.parse_args()))

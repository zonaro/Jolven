import asyncio
import ssl
import unittest
import server


class RelayTest(unittest.IsolatedAsyncioTestCase):
    async def asyncSetUp(self):
        context = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
        context.load_cert_chain("test.pem", "test.key")
        listener = await asyncio.start_server(server.handle, "127.0.0.1", 0, ssl=context)
        self.port = listener.sockets[0].getsockname()[1]
        self.addCleanup(listener.close)
        self.clients = ssl.create_default_context(cafile="test.pem")

    async def connect(self, header):
        reader, writer = await asyncio.open_connection("127.0.0.1", self.port, ssl=self.clients, server_hostname="localhost")
        self.addCleanup(writer.close)
        writer.write(header + b"\n")
        await writer.drain()
        return reader, writer

    async def test_pair(self):
        token = b"a" * 32
        a, b = await self.connect(b"LR1 H " + token)
        for _ in range(100):
            if token in server.waiting:
                break
            await asyncio.sleep(0.01)
        self.assertIn(token, server.waiting)
        for bad in (b"LR1 H " + token, b"LR1 J " + b"b"*32, b"LR1 J invalid"):
            reader, _ = await self.connect(bad)
            self.assertEqual(await reader.read(1), b"")
        c, d = await self.connect(b"LR1 J " + token)
        self.assertEqual(await a.readexactly(1), b"\x01")
        self.assertEqual(await c.readexactly(1), b"\x01")
        payload = bytes(range(256)) * 1024
        b.write(payload)
        d.write(b"input")
        self.assertEqual(await c.readexactly(len(payload)), payload)
        self.assertEqual(await a.readexactly(5), b"input")
        extra, _ = await self.connect(b"LR1 J " + token)
        self.assertEqual(await extra.read(1), b"")
        d.close()
        self.assertEqual(await asyncio.wait_for(a.read(1), 3), b"")


if __name__ == "__main__":
    unittest.main()

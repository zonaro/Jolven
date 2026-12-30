package com.swordfish.lemuroid.app.mobile.feature.main

import com.swordfish.lemuroid.lib.patch.IpsPatcher
import java.util.zip.Adler32
import java.util.zip.CRC32

/** Kotlin implementation of BPS1, UPS1 and RFC 3284's default code table.
 * Format reference: marcrobledo/RomPatcher.js. Never edits the input. */
internal object RomPatch {
    const val LIMIT = 32 * 1024 * 1024
    val extensions = setOf("bps", "ips", "ups", "xdelta", "xdelta3", "vcdiff", "vcd")
    data class Source(val size: Int, val crc: Long)
    private class Reader(val data: ByteArray, var pos: Int = 0, val end: Int = data.size) {
        fun byte(): Int {
            require(pos < end) { "Patch incompleto" }
            return data[pos++].toInt() and 255
        }
        fun section(size: Int): Reader {
            require(size in 0..(end - pos))
            pos += size
            return Reader(data, pos - size, pos)
        }
        fun number(bps: Boolean = false): Int {
            var n = 0L
            var weight = 1L
            repeat(5) {
                val b = byte()
                n = if (bps) n + (b and 127) * weight else n * 128 + (b and 127)
                require(n <= Int.MAX_VALUE)
                if ((b >= 128) == bps) return n.toInt()
                weight *= 128
                if (bps) n += weight
            }
            error("Número inválido no patch")
        }
        fun relative(): Int {
            val n = number(true)
            return if (n % 2 == 0) n / 2 else -(n / 2)
        }
    }

    private fun crc(bytes: ByteArray, count: Int = bytes.size) =
        CRC32().apply { update(bytes, 0, count) }.value

    private fun trailer(data: ByteArray, back: Int): Long {
        val r = Reader(data, data.size - back)
        return (0..3).sumOf { r.byte().toLong() shl (8 * it) }
    }

    private fun magic(bytes: ByteArray) = String(bytes, 0, minOf(4, bytes.size), Charsets.ISO_8859_1)

    fun source(patch: ByteArray): Source? {
        if (magic(patch) !in listOf("BPS1", "UPS1")) return null
        require(patch.size >= 18 && crc(patch, patch.size - 4) == trailer(patch, 4)) { "CRC do patch inválido" }
        return Source(Reader(patch, 4, patch.size - 12).number(true), trailer(patch, 12))
    }

    fun apply(rom: ByteArray, patch: ByteArray): ByteArray {
        require(rom.size <= LIMIT)
        if (magic(patch) == "PATC") return IpsPatcher.applyPatch(rom, patch)
        if (magic(patch) == "\u00d6\u00c3\u00c4\u0000") return delta(rom, patch)
        val expected = requireNotNull(source(patch)) { "Formato de patch incompatível" }
        require(expected == Source(rom.size, crc(rom))) { "A ROM não corresponde ao patch" }
        val r = Reader(patch, 4, patch.size - 12)
        r.number(true)
        val size = r.number(true)
        require(size in 1..LIMIT)
        var offset = 0
        val output = if (magic(patch) == "UPS1") {
            val out = rom.copyOf(size)
            while (r.pos < r.end) {
                offset += r.number(true)
                while (true) {
                    val b = r.byte()
                    if (b == 0) {
                        offset++
                        break
                    }
                    require(offset in 0 until maxOf(size, rom.size))
                    if (offset < size) out[offset] = (out[offset].toInt() xor b).toByte()
                    offset++
                }
            }
            out
        } else {
            r.section(r.number(true))
            val out = ByteArray(size)
            var src = 0
            var dst = 0
            while (r.pos < r.end) {
                val op = r.number(true)
                val count = (op ushr 2) + 1
                require(count <= size - offset)
                when (op and 3) {
                    0 -> rom.copyInto(out, offset, offset, offset + count)
                    1 -> {
                        val data = r.section(count)
                        patch.copyInto(out, offset, data.pos, data.end)
                    }
                    2 -> {
                        src += r.relative()
                        require(src in 0..(rom.size - count))
                        rom.copyInto(out, offset, src, src + count)
                        src += count
                    }
                    3 -> {
                        dst += r.relative()
                        require(dst in 0 until offset)
                        repeat(count) { out[offset + it] = out[dst++] }
                    }
                }
                offset += count
            }
            require(offset == size)
            out
        }
        require(crc(output) == trailer(patch, 8)) { "CRC da cópia inválido" }
        return output
    }

    private data class Op(val mode: Int, val length: Int)
    private val table = buildList<List<Op>> {
        add(listOf(Op(-2, 0)))
        for (len in 0..17) add(listOf(Op(-1, len)))
        for (mode in 0..8) {
            add(listOf(Op(mode, 0)))
            for (len in 4..18) add(listOf(Op(mode, len)))
        }
        for (mode in 0..8) for (a in 1..4) for (c in 4..(if (mode < 6) 6 else 4)) {
            add(listOf(Op(-1, a), Op(mode, c)))
        }
        for (mode in 0..8) add(listOf(Op(mode, 4), Op(-1, 1)))
    }

    private fun delta(rom: ByteArray, patch: ByteArray): ByteArray {
        val r = Reader(patch, 4)
        val flags = r.byte()
        require(flags and 250 == 0) { "Tabela VCDIFF personalizada não suportada" }
        if (flags and 1 != 0) r.byte()
        if (flags and 4 != 0) r.section(r.number())
        var out = ByteArray(0)
        var base = 0
        while (r.pos < r.end) {
            val mode = r.byte()
            require(mode in 0..7 && mode and 3 != 3)
            val length = if (mode and 3 != 0) r.number() else 0
            val start = if (mode and 3 != 0) r.number() else 0
            val previous = mode and 2 != 0
            require(start <= (if (previous) base else rom.size) - length)
            val window = r.section(r.number())
            val size = window.number()
            require(size in 1..(LIMIT - base))
            if (base + size > out.size) out = out.copyOf(maxOf(base + size, minOf(LIMIT, out.size * 2)))
            require(window.byte() == 0) { "XDelta com compressão secundária não suportado" }
            val d = window.number()
            val i = window.number()
            val a = window.number()
            var checksum = 0L
            if (mode and 4 != 0) repeat(4) { checksum = checksum * 256 + window.byte() }
            val data = window.section(d)
            val commands = window.section(i)
            val addresses = window.section(a)
            require(window.pos == window.end)
            val near = IntArray(4)
            val same = IntArray(768)
            var next = 0
            var n = 0
            while (commands.pos < commands.end) {
                for (op in table[commands.byte()]) {
                    val count = if (op.length == 0) commands.number() else op.length
                    require(count in 1..(size - n))
                    when (op.mode) {
                        -2 -> out.fill(data.byte().toByte(), base + n, base + n + count)
                        -1 -> {
                            val chunk = data.section(count)
                            patch.copyInto(out, base + n, chunk.pos, chunk.end)
                        }
                        else -> {
                            val address = when (op.mode) {
                                0 -> addresses.number()
                                1 -> length + n - addresses.number()
                                in 2..5 -> near[op.mode - 2] + addresses.number()
                                else -> same[(op.mode - 6) * 256 + addresses.byte()]
                            }
                            require(address in 0 until length + n)
                            near[next++ % 4] = address
                            same[address % 768] = address
                            if (address < length) {
                                require(count <= length - address)
                                (if (previous) out else rom).copyInto(out, base + n, start + address, start + address + count)
                            } else {
                                repeat(count) { out[base + n + it] = out[base + address - length + it] }
                            }
                        }
                    }
                    n += count
                }
            }
            require(n == size && data.pos == data.end && addresses.pos == addresses.end)
            if (mode and 4 != 0) require(Adler32().apply { update(out, base, size) }.value == checksum) { "Adler-32 inválido" }
            base += size
        }
        require(base > 0)
        return out.copyOf(base)
    }
}

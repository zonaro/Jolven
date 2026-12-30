package com.swordfish.lemuroid.app.mobile.feature.main

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.zip.CRC32

class RomPatchTest {
    private val input = "ABC".toByteArray()
    private val output = "AXC".toByteArray()

    private fun crc(bytes: ByteArray): ByteArray {
        val sum = CRC32().apply { update(bytes) }.value
        return ByteArray(4) { (sum ushr (8 * it)).toByte() }
    }

    private fun patch(
        type: String,
        ops: ByteArray,
    ): ByteArray {
        val body = type.toByteArray() + byteArrayOf(-125, -125) + ops + crc(input) + crc(output)
        return body + crc(body)
    }

    @Test
    fun bpsLiteralBetweenSourceReads() {
        val bytes = patch("BPS1", byteArrayOf(-128, -128, -127, 88, -128))
        assertEquals(3, RomPatch.source(bytes)?.size)
        assertArrayEquals(output, RomPatch.apply(input, bytes))
    }

    @Test
    fun upsXor() {
        assertArrayEquals(output, RomPatch.apply(input, patch("UPS1", byteArrayOf(-127, 26, 0))))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsWrongBase() {
        RomPatch.apply(output, patch("UPS1", byteArrayOf(-127, 26, 0)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDamagedPatch() {
        val bytes = patch("UPS1", byteArrayOf(-127, 26, 0))
        bytes[7] = 0
        RomPatch.apply(input, bytes)
    }

    @Test
    fun xdeltaCopyAndLiteral() {
        val bytes = byteArrayOf(-42, -61, -60, 0, 0, 1, 3, 0, 10, 4, 0, 1, 3, 1, 33, 19, 3, 2, 0)
        assertArrayEquals("ABC!".toByteArray(), RomPatch.apply(input, bytes))
    }

    @Test
    fun xdeltaCompressedLiteral() {
        val stream =
            byteArrayOf(
                -3,
                55,
                122,
                88,
                90,
                0,
                0,
                4,
                -26,
                -42,
                -76,
                70,
                2,
                0,
                33,
                1,
                22,
                0,
                0,
                0,
                116,
                47,
                -27,
                -93,
                -32,
                0,
                59,
                0,
                6,
                93,
                0,
                16,
                -18,
                78,
                0,
                0,
                0,
            )
        val header = byteArrayOf(-42, -61, -60, 0, 1, 2, 0, 45, 60, 1, 38, 2, 0, 60)
        val bytes = header + stream + byteArrayOf(1, 60)
        assertArrayEquals(ByteArray(60) { 33 }, RomPatch.apply(input, bytes))
    }

    @Test
    fun archivePathsStayLocal() {
        assertEquals("game.gba", safeName("../../game.gba"))
        assertEquals("mod.bps", safeName("folder\\mod.bps"))
        assertEquals("download.bin", safeName(".."))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsTruncatedWindow() {
        RomPatch.apply(input, byteArrayOf(-42, -61, -60, 0, 0, 0, 10))
    }
}

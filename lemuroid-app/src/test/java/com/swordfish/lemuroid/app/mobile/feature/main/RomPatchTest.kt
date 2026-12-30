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

    private fun patch(type: String, ops: ByteArray): ByteArray {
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

    @Test(expected = IllegalArgumentException::class)
    fun rejectsTruncatedWindow() {
        RomPatch.apply(input, byteArrayOf(-42, -61, -60, 0, 0, 0, 10))
    }
}

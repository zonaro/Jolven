package com.swordfish.lemuroid.app

import com.swordfish.lemuroid.lib.patch.IpsError
import com.swordfish.lemuroid.lib.patch.IpsPatcher
import org.junit.Assert.assertArrayEquals
import org.junit.Test

class IpsCopyTest {
    @Test
    fun appliesLiteralAndRunWithoutMutatingInput() {
        val original = byteArrayOf(1, 2, 3)
        val patch = "PATCH".toByteArray() + byteArrayOf(0, 0, 1, 0, 1, 7, 0, 0, 2, 0, 0, 0, 2, 9) + "EOF".toByteArray()
        assertArrayEquals(byteArrayOf(1, 7, 9, 9), IpsPatcher.applyPatch(original, patch))
        assertArrayEquals(byteArrayOf(1, 2, 3), original)
    }

    @Test(expected = IpsError::class)
    fun rejectsIncompleteRecord() {
        IpsPatcher.applyPatch(byteArrayOf(0), "PATCH".toByteArray() + byteArrayOf(0, 0, 1, 0, 2, 4))
    }
}

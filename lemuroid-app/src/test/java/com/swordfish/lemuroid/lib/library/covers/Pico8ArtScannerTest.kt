package com.swordfish.lemuroid.lib.library.covers

import com.swordfish.lemuroid.lib.library.db.entity.Game
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.net.URI

class Pico8ArtScannerTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun extractsLabelAsCoverForPico8Png() {
        val dir = tempFolder.newFolder("art")
        val cart =
            TestPng.pico8Cart(label = { x, y ->
                if (((x / 16) + (y / 16)) % 2 == 0) 0xFFFF004D.toInt() else 0xFF29ADFF.toInt()
            })

        val result = scan("game.p8.png", cart, dir)

        val cover = result.cover
        assertNotNull(cover)
        val decoded = Pico8Label.decode(File(URI.create(cover)).readBytes())
        assertNotNull(decoded)
        assertEquals(TestPng.LABEL_SIZE, decoded!!.width)
        assertEquals(TestPng.LABEL_SIZE, decoded.height)
        assertEquals(0xFFFF004D.toInt(), decoded.pixels[0])
    }

    @Test
    fun ignoresTextP8Cart() {
        val dir = tempFolder.newFolder("art")
        val cart = "--lua\nprint(\"not a png\")\n".toByteArray()

        val result = scan("game.p8", cart, dir)

        assertTrue(result.isEmpty)
        assertNull(result.cover)
    }

    @Test
    fun ignoresCartWithBlankLabel() {
        val dir = tempFolder.newFolder("art")
        val cart =
            TestPng.rgba(TestPng.CART_WIDTH, TestPng.CART_HEIGHT) { x, y ->
                if (x in TestPng.LABEL_X until TestPng.LABEL_X + TestPng.LABEL_SIZE &&
                    y in TestPng.LABEL_Y until TestPng.LABEL_Y + TestPng.LABEL_SIZE
                ) {
                    val low = x % 4
                    0xFF1D2B53.toInt() or low or (low shl 8) or (low shl 16)
                } else {
                    0xFF1D2B53.toInt()
                }
            }

        val result = scan("game.p8.png", cart, dir)

        assertTrue(result.isEmpty)
        assertNull(result.cover)
    }

    @Test
    fun ignoresInvalidPng() {
        val dir = tempFolder.newFolder("art")

        val result = scan("game.p8.png", "not a png".toByteArray(), dir)

        assertTrue(result.isEmpty)
        assertNull(result.cover)
    }

    @Test
    fun ignoresNonPico8File() {
        val dir = tempFolder.newFolder("art")
        val cart = TestPng.pico8Cart()

        val result = scan("game.gba", cart, dir)

        assertTrue(result.isEmpty)
        assertNull(result.cover)
    }

    @Test
    fun replacesPreviousLabelForSameGame() {
        val dir = tempFolder.newFolder("art")
        val first =
            TestPng.pico8Cart(label = { x, y ->
                if ((x + y) % 2 ==
                    0
                ) {
                    0xFFFF004D.toInt()
                } else {
                    0xFF29ADFF.toInt()
                }
            })
        val second =
            TestPng.pico8Cart(label = { x, y ->
                if ((x - y) % 2 ==
                    0
                ) {
                    0xFF008761.toInt()
                } else {
                    0xFF7E2553.toInt()
                }
            })

        val firstResult = scan("game.p8.png", first, dir)
        val secondResult = scan("game.p8.png", second, dir)

        assertNotNull(firstResult.cover)
        assertNotNull(secondResult.cover)
        assertEquals(1, dir.listFiles()?.count { it.name.startsWith("label-") })
        assertTrue(secondResult.cover!!.endsWith(".png"))
        val decoded = Pico8Label.decode(File(URI.create(secondResult.cover)).readBytes())
        assertNotNull(decoded)
        assertEquals(0xFF008761.toInt(), decoded!!.pixels[0])
    }

    private fun scan(
        fileName: String,
        bytes: ByteArray,
        outputDir: File,
    ): FolderArtworkScanner.FolderArt {
        val uri = "file:///roms/$fileName"
        return Pico8ArtScanner.find(
            game =
                Game(
                    fileName = fileName,
                    fileUri = uri,
                    title = fileName,
                    systemId = "pico8",
                    developer = null,
                    coverFrontUrl = null,
                    lastIndexedAt = 0L,
                ),
            readBytes = { readUri -> if (readUri == uri) bytes else null },
            outputDir = outputDir,
            toUri = { it.toURI().toString() },
        )
    }
}

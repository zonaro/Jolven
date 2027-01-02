package com.swordfish.lemuroid.lib.library.covers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.URI
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ZipArtworkScannerTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun createZip(entries: List<Pair<String, ByteArray>>): File {
        val zip = tempFolder.newFile("game-${System.nanoTime()}.zip")
        ZipOutputStream(FileOutputStream(zip)).use { output ->
            entries.forEach { (name, bytes) ->
                output.putNextEntry(ZipEntry(name))
                output.write(bytes)
                output.closeEntry()
            }
        }
        return zip
    }

    private fun bytesOf(text: String) = text.toByteArray(Charsets.UTF_8)

    @Test
    fun detectsCoverAndScreenInPngJpgAndWebp() {
        val cover = bytesOf("fake-png-cover")
        val screen = bytesOf("fake-webp-screen")
        val zip =
            createZip(
                listOf(
                    "Chrono Trigger.sfc" to bytesOf("rom"),
                    "cover.png" to cover,
                    "screen.WEBP" to screen,
                ),
            )
        val outputDir = tempFolder.newFolder("art")
        val result =
            ZipArtworkScanner.scanZip(zip, "Chrono Trigger", "sfc", outputDir)
        assertTrue(result.cover!!.startsWith("file:"))
        assertTrue(result.screen!!.startsWith("file:"))
        assertEquals("fake-png-cover", File(result.cover!!.removePrefix("file:")).readText())
        assertEquals("fake-webp-screen", File(result.screen!!.removePrefix("file:")).readText())
    }

    @Test
    fun detectsJpegAndSubdirectoryEntries() {
        val zip =
            createZip(
                listOf(
                    "Game/Game.nes" to bytesOf("rom"),
                    "Game/front.jpeg" to bytesOf("jpeg-front"),
                    "Game/title.jpg" to bytesOf("jpg-title"),
                ),
            )
        val result =
            ZipArtworkScanner.scanZip(zip, "Game/Game.nes", "nes", tempFolder.newFolder("art"))
        assertEquals("jpeg-front", File(result.cover!!.removePrefix("file:")).readText())
        assertEquals("jpg-title", File(result.screen!!.removePrefix("file:")).readText())
    }

    @Test
    fun extractsLabelFromPico8PngInsideZip() {
        val cart =
            TestPng.pico8Cart(
                label = { x, y ->
                    if (((x / 16) + (y / 16)) % 2 == 0) 0xFFFF004D.toInt() else 0xFF29ADFF.toInt()
                },
            )
        val zip = createZip(listOf("Game.p8.png" to cart, "Game.sfc" to bytesOf("rom")))
        val result = ZipArtworkScanner.scanZip(zip, "Game.p8.png", "p8.png", tempFolder.newFolder("art"))

        val cover = result.cover
        assertNotNull(cover)
        val decoded = Pico8Label.decode(File(URI.create(cover!!)).readBytes())
        assertNotNull(decoded)
        assertEquals(TestPng.LABEL_SIZE, decoded!!.width)
        assertEquals(TestPng.LABEL_SIZE, decoded.height)
        assertEquals(0xFFFF004D.toInt(), decoded.pixels[0])
    }

    @Test
    fun ambiguousZipIgnoresGenericNamesButAcceptsQualifiedOnes() {
        val zip =
            createZip(
                listOf(
                    "Game A.nes" to bytesOf("rom-a"),
                    "Game B.nes" to bytesOf("rom-b"),
                    "cover.png" to bytesOf("generic"),
                    "Game A-cover.webp" to bytesOf("qualified-cover"),
                    "Game A_screen.jpg" to bytesOf("qualified-screen"),
                ),
            )
        val result =
            ZipArtworkScanner.scanZip(zip, "Game A.nes", "nes", tempFolder.newFolder("art"))
        assertEquals("qualified-cover", File(result.cover!!.removePrefix("file:")).readText())
        assertEquals("qualified-screen", File(result.screen!!.removePrefix("file:")).readText())
    }

    @Test
    fun invalidZipReturnsEmptyArtWithoutThrowing() {
        val fakeZip = tempFolder.newFile("corrupt.zip")
        fakeZip.writeBytes(bytesOf("this is definitely not a zip archive"))
        val result =
            ZipArtworkScanner.scanZip(fakeZip, "Game.nes", "nes", tempFolder.newFolder("art"))
        assertNull(result.cover)
        assertNull(result.screen)
        assertTrue(result.isEmpty)
    }

    @Test
    fun truncatedZipReturnsEmptyArtWithoutThrowing() {
        val valid =
            createZip(
                listOf("Game.nes" to bytesOf("rom"), "cover.png" to bytesOf("cover")),
            )
        val corrupt = tempFolder.newFile("truncated.zip")
        corrupt.writeBytes(valid.readBytes().copyOfRange(0, valid.length().toInt() - 24))
        val result =
            ZipArtworkScanner.scanZip(corrupt, "Game.nes", "nes", tempFolder.newFolder("art"))
        assertNull(result.cover)
        assertNull(result.screen)
    }

    @Test
    fun oversizedImageIsSkipped() {
        val zip =
            createZip(
                listOf(
                    "Game.nes" to bytesOf("rom"),
                    "cover.png" to ByteArray(ZipArtworkScanner.MAX_IMAGE_BYTES + 1),
                    "screen.jpg" to bytesOf("small-screen"),
                ),
            )
        val result =
            ZipArtworkScanner.scanZip(zip, "Game.nes", "nes", tempFolder.newFolder("art"))
        assertNull(result.cover)
        assertEquals("small-screen", File(result.screen!!.removePrefix("file:")).readText())
    }

    @Test
    fun scanStreamReadsArtworkAndToleratesInvalidData() {
        val zipBytes =
            ByteArrayOutputStream().use { output ->
                ZipOutputStream(output).use { zip ->
                    zip.putNextEntry(ZipEntry("Game.nes"))
                    zip.write(bytesOf("rom"))
                    zip.closeEntry()
                    zip.putNextEntry(ZipEntry("cover.png"))
                    zip.write(bytesOf("stream-cover"))
                    zip.closeEntry()
                }
                output.toByteArray()
            }
        val outputDir = tempFolder.newFolder("stream-art")
        val result =
            ZipArtworkScanner.scanStream(
                ByteArrayInputStream(zipBytes),
                "Game.nes",
                "nes",
                outputDir,
                "stream-test",
            )
        assertEquals("stream-cover", File(result.cover!!.removePrefix("file:")).readText())

        val invalid =
            ZipArtworkScanner.scanStream(
                ByteArrayInputStream(bytesOf("not a zip")),
                "Game.nes",
                "nes",
                outputDir,
                "stream-invalid",
            )
        assertTrue(invalid.isEmpty)
    }

    @Test
    fun extractedArtworkIsReusedFromCache() {
        val zip =
            createZip(
                listOf("Game.nes" to bytesOf("rom"), "cover.png" to bytesOf("cached-cover")),
            )
        val outputDir = tempFolder.newFolder("cache")
        val first = ZipArtworkScanner.scanZip(zip, "Game.nes", "nes", outputDir)
        val second = ZipArtworkScanner.scanZip(zip, "Game.nes", "nes", outputDir)
        assertEquals(first.cover, second.cover)
        assertEquals("cached-cover", File(first.cover!!.removePrefix("file:")).readText())
    }
}

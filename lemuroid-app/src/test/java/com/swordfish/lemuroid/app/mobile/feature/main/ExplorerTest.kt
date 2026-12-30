package com.swordfish.lemuroid.app.mobile.feature.main

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class ExplorerTest {
    @Test
    fun conflictKeepsBoth() {
        assertEquals("Mario (2).gba", availableName("Mario.gba", setOf("mario.gba", "mario (1).gba")))
        assertEquals(".data (1)", availableName(".data", setOf(".data")))
    }

    @Test
    fun traversalIsRejected() {
        for (name in listOf("../escape", "/root", "C:/a", "a/../../b", "a\\..\\b")) {
            assertNull(ArchiveEntryPathPolicy.normalizeEntryName(name))
            assertFalse(validLeaf(name))
        }
        assertEquals("a/game.gba", ArchiveEntryPathPolicy.normalizeEntryName("a/game.gba"))
    }

    @Test(expected = ArchiveExtractionException::class)
    fun extractionCannotExceedDeclaredSize() {
        ArchiveExtractionBudget().consume("test", 4L, 3L, 4)
    }

    @Test
    fun renameChecksCollisionsBeforeWriting() {
        val files = listOf("a.gba", "b.gba").map { FileItem("/games/$it", it, false, 0L) }
        assertFalse(BatchRenameEngine.preview(files, BatchRenameOptions("same{ext}")).isValid)
        val plan = BatchRenameEngine.preview(files, BatchRenameOptions("{counter}-{name}{ext}"))
        assertEquals(listOf("01-a.gba", "02-b.gba"), plan.changedItems.map { it.newName })
    }
}

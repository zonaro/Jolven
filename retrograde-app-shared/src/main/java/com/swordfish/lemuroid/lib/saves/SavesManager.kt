package com.swordfish.lemuroid.lib.saves

import com.swordfish.lemuroid.common.kotlin.committedSaveInfo
import com.swordfish.lemuroid.common.kotlin.readCommittedSave
import com.swordfish.lemuroid.common.kotlin.runCatchingWithRetry
import com.swordfish.lemuroid.common.kotlin.writeBytesAtomic
import com.swordfish.lemuroid.lib.library.db.entity.Game
import com.swordfish.lemuroid.lib.storage.DirectoriesManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class SavesManager(
    private val directoriesManager: DirectoriesManager,
) {
    suspend fun getSaveRAM(game: Game): ByteArray? =
        withContext(Dispatchers.IO) {
            val result =
                runCatchingWithRetry(FILE_ACCESS_RETRIES) {
                    val saveFile = getSaveFile(getSaveRAMFileName(game))
                    synchronized(saveLock) { saveFile.readCommittedSave() }
                }
            result.getOrNull()
        }

    suspend fun setSaveRAM(
        game: Game,
        data: ByteArray,
    ) {
        withContext(Dispatchers.IO) {
            val result =
                runCatchingWithRetry(FILE_ACCESS_RETRIES) {
                    if (data.isEmpty()) {
                        return@runCatchingWithRetry
                    }

                    val saveFile = getSaveFile(getSaveRAMFileName(game))
                    synchronized(saveLock) {
                        val committed = saveFile.readCommittedSave()
                        if (committed != null) {
                            if (data.contentEquals(committed)) return@synchronized
                            try {
                                val previous = File(saveFile.parentFile?.parentFile, "saves-previous")
                                previous.mkdirs()
                                File(previous, saveFile.name).writeBytesAtomic(committed)
                            } catch (error: java.io.IOException) {
                                android.util.Log.w("SavesManager", "Could not preserve previous save", error)
                            }
                        }
                        saveFile.writeBytesAtomic(data)
                    }
                }
            result.getOrThrow()
        }
    }

    suspend fun getSaveRAMInfo(game: Game): SaveInfo =
        withContext(Dispatchers.IO) {
            val saveFile = getSaveFile(getSaveRAMFileName(game))
            val (exists, modified) = synchronized(saveLock) { saveFile.committedSaveInfo() }
            SaveInfo(exists, modified)
        }

    private suspend fun getSaveFile(fileName: String): File =
        withContext(Dispatchers.IO) {
            val savesDirectory = directoriesManager.getSavesDirectory()
            File(savesDirectory, fileName)
        }

    /** This name should make it compatible with RetroArch so that users can freely sync saves across the two application. */
    private fun getSaveRAMFileName(game: Game) = "${game.saveName.substringBeforeLast(".")}.srm"

    companion object {
        private val saveLock = Any()
        private const val FILE_ACCESS_RETRIES = 3
    }
}

package com.swordfish.lemuroid.lib.savesync

import android.app.Activity
import android.content.Context
import com.swordfish.lemuroid.lib.library.CoreID
import com.swordfish.lemuroid.lib.library.GameSystem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

abstract class SaveSyncManager {
    data class RemoteSave(
        val id: String,
        val name: String,
        val bytes: Long,
    )

    open val canBrowseCloud = false

    open fun listCloudSaves(): List<RemoteSave> = emptyList()

    open fun exportCloudSave(
        save: RemoteSave,
        output: java.io.OutputStream,
    ): Unit = error("Sem integração de nuvem")

    abstract fun getProvider(): String

    abstract fun getSettingsActivity(): Class<out Activity>?

    abstract fun isSupported(): Boolean

    abstract fun isConfigured(): Boolean

    abstract fun getLastSyncInfo(): String

    abstract fun getConfigInfo(): String

    abstract fun sync(cores: Set<CoreID>): Flow<Int>

    abstract fun computeSavesSpace(): String

    abstract fun computeStatesSpace(core: CoreID): String

    /** Only an accessible, selected folder can be empty. Propagate read failures to the launcher. */
    open suspend fun isSaveFolderEmpty(): Boolean = false

    open fun isSrmSyncEnabled(): Boolean = false

    open fun syncSrm(cores: Set<CoreID>): Flow<Int> = emptyFlow()

    open fun uploadSrmOnExit(cores: Set<CoreID>): Int = 0

    open fun checkSrmBeforePlay(cores: Set<CoreID>): SrmVersionCheck = SrmVersionCheck.UP_TO_DATE

    fun getDisplayNameForCore(
        context: Context,
        coreID: CoreID,
    ): String {
        val systems = GameSystem.findSystemForCore(coreID)
        val systemHasMultipleCores = systems.any { it.systemCoreConfigs.size > 1 }

        val chunks =
            mutableListOf<String>().apply {
                add(systems.joinToString(", ") { context.getString(it.shortTitleResId) })

                if (systemHasMultipleCores) {
                    add(coreID.coreDisplayName)
                }

                add(computeStatesSpace(coreID))
            }

        return chunks.joinToString(" - ")
    }
}

package com.swordfish.lemuroid.lib.savesync

import com.swordfish.lemuroid.lib.storage.smb.SmbFiles
import com.swordfish.lemuroid.lib.storage.smb.SmbShare
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.LinkedHashMap

/**
 * Syncs favorites and "Continue Playing" (last access + order) between devices over the SMB/NAS
 * path. Uses a single JSON document per share with a deterministic merge rule:
 *
 *  - Favorites are unioned (a game favorited on any device stays favorited).
 *  - lastPlayedAt is the maximum of the two sides.
 *  - Continue Playing order is rebuilt from lastPlayedAt (most recent first), de-duplicated by key.
 *
 * This avoids duplicates after offline edits and reconnection: entries are keyed by a stable
 * game key (systemId/fileName) and merged instead of overwritten.
 */
@kotlinx.serialization.ExperimentalSerializationApi
class SmbFavoritesSync(
    private val share: SmbFiles,
    private val folder: String,
    private val stateFile: File,
    private val json: Json = Json { ignoreUnknownKeys = true; prettyPrint = true },
) {
    private val remotePath = SmbShare.join(SmbShare.join(folder, ".jolven"), "library-state.json")

    @Serializable
    data class Entry(
        val key: String,
        val isFavorite: Boolean = false,
        val lastPlayedAt: Long? = null,
    )

    @Serializable
    data class State(
        val entries: List<Entry> = emptyList(),
    )

    fun sync(): Int {
        if (!share.folderExists(folder)) throw java.io.IOException("SMB folder unavailable")
        val local = readLocal()
        val remote = readRemote()
        val merged = merge(local, remote)
        val changed = if (merged != local) 1 else 0
        val remoteChanged = if (merged != remote) 1 else 0
        writeLocal(merged)
        writeRemote(merged)
        return changed + remoteChanged
    }

    private fun readLocal(): State {
        if (!stateFile.exists()) return State()
        return runCatching { json.decodeFromString(State.serializer(), stateFile.readText()) }.getOrDefault(State())
    }

    private fun readRemote(): State {
        if (!share.folderExists(SmbShare.join(folder, ".jolven"))) return State()
        val entry = share.list(SmbShare.join(folder, ".jolven")).firstOrNull { it.name == "library-state.json" }
            ?: return State()
        return try {
            val text = share.openRead(remotePath).use { it.bufferedReader().readText() }
            json.decodeFromString(State.serializer(), text)
        } catch (e: Exception) {
            State()
        }
    }

    private fun writeLocal(state: State) {
        stateFile.parentFile?.mkdirs()
        stateFile.writeText(json.encodeToString(state))
    }

    private fun writeRemote(state: State) {
        share.makeDirectories(SmbShare.join(folder, ".jolven"))
        val bytes = json.encodeToString(state).toByteArray()
        share.replaceFile(remotePath, bytes.size.toLong(), share.info(remotePath), mutableSetOf(), {}, { output ->
            output.write(bytes)
        })
    }

    private fun merge(a: State, b: State): State {
        val byKey = LinkedHashMap<String, Entry>()
        for (e in a.entries + b.entries) {
            val existing = byKey[e.key]
            byKey[e.key] = if (existing == null) e else Entry(
                key = e.key,
                isFavorite = existing.isFavorite || e.isFavorite,
                lastPlayedAt = maxOf(existing.lastPlayedAt ?: 0L, e.lastPlayedAt ?: 0L).takeIf { it > 0L },
            )
        }
        val ordered = byKey.values.sortedByDescending { it.lastPlayedAt ?: 0L }
        return State(ordered)
    }

}

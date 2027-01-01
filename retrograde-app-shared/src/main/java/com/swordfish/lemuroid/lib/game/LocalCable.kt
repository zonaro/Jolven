package com.swordfish.lemuroid.lib.game

import android.content.Context
import com.swordfish.lemuroid.lib.library.CoreID
import com.swordfish.lemuroid.lib.library.db.entity.Game
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

object LocalCable {
    @Volatile
    var sessionId: String? = null
        private set

    fun clearSession() {
        sessionId = null
    }

    private fun hash(data: ByteArray) =
        MessageDigest.getInstance("SHA-256").digest(data).joinToString("") {
            "%02x".format(it)
        }

    private fun key(game: Game) = hash((game.systemId + "|" + game.fileUri).toByteArray())

    private fun prefs(context: Context) = context.getSharedPreferences("local-cable", 0)

    private fun partner(
        context: Context,
        game: Game,
    ) = prefs(context).getString(key(game), null)?.takeIf { it.matches(Regex("[a-f0-9]{64}")) }

    fun label(
        context: Context,
        game: Game,
    ) = prefs(context).getString(key(game) + "-name", null)

    fun saveGame(
        context: Context,
        game: Game,
        core: CoreID,
    ): Game {
        if (core != CoreID.TGBDUAL) return game
        val other = partner(context, game) ?: "same"
        return game.copy(fileName = "Link-" + key(game) + "-" + other + ".gb")
    }

    fun validate(bytes: ByteArray) {
        require(bytes.size in 32768..8388608 && bytes.size % 16384 == 0) { "Selecione uma ROM GB ou GBC descompactada" }
        var check = 0
        for (i in 0x134..0x14c) check = check - bytes[i] - 1
        require(check.toByte() == bytes[0x14d]) { "Cabeçalho de Game Boy inválido" }
    }

    fun select(
        context: Context,
        game: Game,
        bytes: ByteArray?,
    ) {
        val id =
            bytes?.let {
                validate(it)
                val digest = hash(it)
                val file = android.util.AtomicFile(File(context.filesDir, "link-$digest.gb"))
                if (!file.baseFile.exists()) {
                    val stream = file.startWrite()
                    try {
                        stream.write(it)
                        file.finishWrite(stream)
                    } catch (error: Exception) {
                        file.failWrite(stream)
                        throw error
                    }
                }
                digest
            }
        val title =
            bytes
                ?.copyOfRange(0x134, 0x143)
                ?.toString(Charsets.US_ASCII)
                ?.substringBefore('\u0000')
                ?.trim()
        check(
            prefs(context)
                .edit()
                .putString(key(game), id)
                .putString(key(game) + "-name", title)
                .commit(),
        )
    }

    fun pack(
        context: Context,
        game: Game,
        first: File,
    ): ByteArray {
        require(first.length() in 32768L..8388608L)
        val left = first.readBytes()
        val right = partner(context, game)?.let { File(context.filesDir, "link-$it.gb").readBytes() } ?: left
        validate(left)
        validate(right)
        return ByteBuffer
            .allocate(8 + left.size + right.size)
            .order(ByteOrder.LITTLE_ENDIAN)
            .put("LGB2".toByteArray())
            .putInt(left.size)
            .put(left)
            .put(right)
            .array()
            .also {
                sessionId =
                    "tgb2/" + hash(it)
            }
    }
}

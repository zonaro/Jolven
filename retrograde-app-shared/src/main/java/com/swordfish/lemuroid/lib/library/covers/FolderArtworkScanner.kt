package com.swordfish.lemuroid.lib.library.covers

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.swordfish.lemuroid.common.files.CompoundExtensions
import com.swordfish.lemuroid.lib.library.db.entity.Game
import java.io.File
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/** Finds cover and screen artwork stored in the same folder as a game (single game or M3U). */
object FolderArtworkScanner {
    private const val CACHE_TTL_MS = 30_000L
    private val entriesCache = ConcurrentHashMap<String, Pair<Long, List<Pair<String, String>>>>()

    /** Clears cached folder listings, e.g. after a library index finishes. */
    fun invalidate() = entriesCache.clear()

    private val IMAGE_EXTENSIONS = setOf("png", "jpg", "jpeg", "webp")

    private val COVER_NAMES = setOf("cover", "box", "boxart", "front", "folder")
    private val SCREEN_NAMES = setOf("screen", "screenshot", "snap", "title", "titles")

    private val PRIMARY_EXTENSIONS =
        setOf(
            "m3u",
            "cue",
            "iso",
            "chd",
            "pbp",
            "cso",
            "rvz",
            "gcz",
            "wbfs",
            "wia",
            "zip",
            "7z",
            "rar",
            "nes",
            "sfc",
            "smc",
            "gb",
            "gbc",
            "gba",
            "nds",
            "3ds",
            "n64",
            "z64",
            "v64",
            "md",
            "gen",
            "smd",
            "gg",
            "sms",
            "32x",
            "pce",
            "ngp",
            "ngc",
            "ws",
            "wsc",
            "a26",
            "a78",
            "lnx",
            "jag",
            "fds",
            "unf",
            "rom",
            "dol",
            "elf",
            "gcm",
            "cdi",
            "gdi",
            "fd",
            "tap",
            "dsk",
        )

    data class FolderArt(
        val cover: String? = null,
        val screen: String? = null,
    ) {
        val isEmpty: Boolean get() = cover == null && screen == null
    }

    /** Lists sibling files of [game] for file:// and SAF content:// URIs. */
    fun find(
        context: Context,
        game: Game,
    ): FolderArt {
        val gameUri = runCatching { Uri.parse(game.fileUri) }.getOrNull() ?: return FolderArt()

        val cacheKey =
            when (gameUri.scheme) {
                "file" ->
                    gameUri.path
                        ?.let(::File)
                        ?.parentFile
                        ?.absolutePath
                "content" ->
                    DocumentFile
                        .fromSingleUri(context, gameUri)
                        ?.parentFile
                        ?.uri
                        ?.toString()
                else -> null
            } ?: return FolderArt()

        val cached = entriesCache[cacheKey]
        val entries =
            if (cached != null && System.currentTimeMillis() - cached.first < CACHE_TTL_MS) {
                cached.second
            } else {
                val fresh =
                    when (gameUri.scheme) {
                        "file" -> {
                            val parent = File(cacheKey)
                            parent.listFiles()?.filter { it.isFile }?.map { it.name to Uri.fromFile(it).toString() }
                                ?: emptyList()
                        }
                        "content" -> {
                            val parent = DocumentFile.fromSingleUri(context, Uri.parse(cacheKey)) ?: return FolderArt()
                            parent.listFiles().filter { it.isFile }.mapNotNull { child ->
                                val name = child.name ?: return@mapNotNull null
                                name to child.uri.toString()
                            }
                        }
                        else -> emptyList()
                    }
                entriesCache[cacheKey] = System.currentTimeMillis() to fresh
                fresh
            }
        val isPico8 = Pico8ArtScanner.isPico8Cart(game.fileName)
        val pico8Carts =
            if (isPico8) {
                entries
                    .map { it.first }
                    .filter { Pico8ArtScanner.isPico8Cart(it) }
                    .map { it.lowercase(Locale.ROOT) }
                    .toSet()
            } else {
                null
            }
        // O .p8.png é a fonte da etiqueta, não uma imagem de capa comum: ele sai da lista e
        // entra pela extração da região 128x128, para não usar o PNG inteiro (com o dado do
        // cartucho) como capa.
        val artworkEntries =
            if (isPico8) {
                entries.filter { (name, _) -> !name.equals(game.fileName, ignoreCase = true) }
            } else {
                entries
            }
        val gameBase =
            if (isPico8) {
                CompoundExtensions.discard(
                    game.fileName,
                )
            } else {
                game.fileName.substringBeforeLast('.')
            }
        val gameExtension = if (isPico8) "p8.png" else game.fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
        val folderArt = resolve(artworkEntries, gameBase, gameExtension, pico8Carts)
        val zipArt = ZipArtworkScanner.find(context, game, gameUri)
        val pico8Art = if (isPico8 && folderArt.cover == null) Pico8ArtScanner.find(context, game) else FolderArt()
        return FolderArt(
            cover = folderArt.cover ?: zipArt.cover ?: pico8Art.cover,
            screen = folderArt.screen ?: zipArt.screen,
        )
    }

    /** True when [name] has an artwork image extension, regardless of its role. */
    fun isImageName(name: String): Boolean = name.substringAfterLast('.', "").lowercase(Locale.ROOT) in IMAGE_EXTENSIONS

    /**
     * Pure matching logic so ambiguous folders can be tested without Android storage.
     *
     * In a folder with a single game (or a single M3U), generic names like `cover.png` or
     * `screen.webp` are accepted. In a folder with multiple games, only names qualified with
     * the game's own base name (`Game-cover.jpg`, `Game_screen.png`, `Game.png`) are accepted.
     * Every role accepts png, jpg, jpeg and webp (case-insensitive).
     */
    fun resolve(
        entries: List<Pair<String, String?>>,
        gameName: String,
        gameExtension: String,
        gameFileNames: Set<String>? = null,
    ): FolderArt {
        val images =
            entries
                .mapNotNull { (name, uri) ->
                    if (uri.isNullOrBlank() || !isImageName(name)) return@mapNotNull null
                    val base = name.substringBeforeLast('.').lowercase(Locale.ROOT)
                    ImageEntry(base = base, uri = uri)
                }.sortedBy { it.uri }

        val gameBase = gameName.lowercase(Locale.ROOT)
        val ambiguous = isAmbiguous(entries, gameBase, gameExtension.lowercase(Locale.ROOT), gameFileNames)

        val cover = pick(images, gameBase, COVER_NAMES, ambiguous)
        val screen = pick(images, gameBase, SCREEN_NAMES, ambiguous).takeIf { it != cover }
        return FolderArt(cover = cover, screen = screen)
    }

    private fun isAmbiguous(
        entries: List<Pair<String, String?>>,
        gameBase: String,
        gameExtension: String,
        gameFileNames: Set<String>?,
    ): Boolean {
        val games =
            if (gameFileNames != null) {
                // PICO-8: só os cartuchs contam como jogos; `cover.png` não é um segundo jogo.
                entries.filter { (name, _) -> name.lowercase(Locale.ROOT) in gameFileNames }
            } else {
                entries.filter { (name, _) ->
                    val extension = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                    extension in PRIMARY_EXTENSIONS || extension == gameExtension
                }
            }
        // A single M3U folder may contain several disc images; it is still one game.
        if (gameFileNames == null &&
            games.count { (name, _) -> name.substringAfterLast('.', "").lowercase(Locale.ROOT) == "m3u" } == 1
        ) {
            return false
        }
        val distinctBases = games.map { (name, _) -> baseName(name).lowercase(Locale.ROOT) }.distinct()
        return distinctBases.size > 1 && distinctBases.any { it != gameBase }
    }

    private fun baseName(name: String): String {
        val lower = name.lowercase(Locale.ROOT)
        return when {
            lower.endsWith(".p8.png") -> name.dropLast(".p8.png".length)
            lower.endsWith(".p8") -> name.dropLast(".p8".length)
            else -> name.substringBeforeLast('.')
        }
    }

    private fun pick(
        images: List<ImageEntry>,
        gameBase: String,
        roleNames: Set<String>,
        ambiguous: Boolean,
    ): String? {
        // Qualified names work in every folder, including ambiguous ones.
        images
            .firstOrNull { image -> roleSuffix(image.base, gameBase) in roleNames }
            ?.let { return it.uri }
        if (!ambiguous) {
            images.firstOrNull { it.base in roleNames }?.let { return it.uri }
        }
        // An image named exactly like the game is unambiguous in any folder.
        return images.firstOrNull { it.base == gameBase }?.uri
    }

    private fun roleSuffix(
        base: String,
        gameBase: String,
    ): String? {
        if (!base.startsWith(gameBase)) return null
        return base
            .removePrefix(gameBase)
            .trimStart('-', '_', '.', ' ')
            .trim()
            .ifEmpty { null }
    }

    private data class ImageEntry(
        val base: String,
        val uri: String,
    )
}

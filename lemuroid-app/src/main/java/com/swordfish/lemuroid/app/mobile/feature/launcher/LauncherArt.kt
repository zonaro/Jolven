// Adapted from soujoaomoraes/Cartridge (GPL-3.0), see CARTRIDGE.md
package com.swordfish.lemuroid.app.mobile.feature.launcher

/**
 * Deriva a tela de título e a tela de jogo a partir da URL da capa do libretro-thumbnails.
 * Capas escolhidas pela pessoa (file:, content:) ficam como estão.
 */
object LauncherArt {
    @androidx.compose.runtime.Composable
    fun forGame(game: com.swordfish.lemuroid.lib.library.db.entity.Game): List<String> =
        listOfNotNull(
            com.swordfish.lemuroid.app.mobile.feature.main
                .backgroundUrl(game),
        ) + bigArt(game.coverFrontUrl)

    private const val HOST = "://thumbnails.libretro.com/"
    private const val BOXARTS = "/Named_Boxarts/"

    fun cover(url: String?): String? = url?.takeIf { it.isNotBlank() }

    fun title(url: String?): String? = swap(url, "/Named_Titles/")

    fun snap(url: String?): String? = swap(url, "/Named_Snaps/")

    /**
     * Arte grande: tela de título; se ela não existir (404), a própria capa. Nada para o ícone de um jogo
     * Java (32 px, ficava quadriculado ampliado): o tema mostra o fundo do bloco (o wallpaper do console;
     * no ★ Favoritos, a arte dos Favoritos).
     */
    fun bigArt(url: String?): List<String> {
        if (url?.contains("/cartridge-java-icones/") == true) return emptyList()
        return listOfNotNull(title(url), cover(url)).distinct()
    }

    /** Bloco da fileira: tela de jogo; se ela não existir, a própria capa. */
    fun tileArt(url: String?): List<String> = listOfNotNull(snap(url), cover(url)).distinct()

    private fun swap(
        url: String?,
        folder: String,
    ): String? {
        val clean = cover(url) ?: return null
        if (!clean.contains(HOST) || !clean.contains(BOXARTS)) return clean
        return clean.replace(BOXARTS, folder)
    }
}

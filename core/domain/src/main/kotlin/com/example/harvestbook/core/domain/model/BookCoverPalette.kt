package com.example.harvestbook.core.domain.model

/**
 * Deterministic colored letter-tile palette for books without cover art.
 * Hex values picked to harmonise with the warm-paper theme.
 */
object BookCoverPalette {
    val HEX: List<String> = listOf(
        "#A04B3D", // brick (Project Hail Mary)
        "#2F5570", // navy (Three-Body)
        "#5A4632", // umber (Dune)
        "#5A8C5A", // forest (Children of Time)
        "#7B5D8C", // mauve
        "#88542F", // burnt orange
        "#4A6B4F", // moss
        "#3B5169", // slate
    )

    fun colorHexFor(title: String): String =
        HEX[Math.floorMod(title.hashCode(), HEX.size)]

    fun letterFor(title: String): String =
        title.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "?"
}

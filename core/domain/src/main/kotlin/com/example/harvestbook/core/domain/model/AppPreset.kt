package com.example.harvestbook.core.domain.model

data class AppPreset(
    val packageName: String,
    val displayName: String,
    val brandHex: String,
)

object AppPresets {
    val ALL: List<AppPreset> = listOf(
        AppPreset("com.amazon.kindle", "Kindle", "#FF9900"),
        AppPreset("com.overdrive.mobile.android.libby", "Libby", "#3164D9"),
        AppPreset("com.kobobooks.android", "Kobo", "#B12704"),
        AppPreset("com.google.android.apps.books", "Google Play Books", "#4285F4"),
        AppPreset("com.flyersoft.moonreaderp", "Moon+ Reader", "#8E44AD"),
    )
}

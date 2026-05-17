package com.example.harvestbook.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightScheme = lightColorScheme(
    primary = AccentUmber,
    onPrimary = PaperWhite,
    primaryContainer = AccentSoft,
    onPrimaryContainer = InkDark,
    secondary = AccentUmber,
    background = PaperCream,
    onBackground = InkDark,
    surface = PaperWhite,
    onSurface = InkDark,
    surfaceVariant = PaperDivider,
    onSurfaceVariant = InkMuted,
    error = ErrorTerracotta,
    onError = PaperWhite,
)

private val DarkScheme = darkColorScheme(
    primary = DarkAccent,
    onPrimary = DarkBg,
    background = DarkBg,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = DarkText,
    error = ErrorTerracotta,
    onError = DarkText,
)

@Composable
fun HarvestBookTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = HarvestBookTypography,
        shapes = HarvestBookShapes,
        content = content,
    )
}

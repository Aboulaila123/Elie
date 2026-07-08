package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = GoldOnPrimary,
    secondary = GoldSecondary,
    onSecondary = ObsidianBg,
    tertiary = GoldTertiary,
    background = ObsidianBg,
    onBackground = TextWhite,
    surface = ObsidianSurface,
    onSurface = TextWhite,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = TextMuted
)

private val LightColorScheme = lightColorScheme(
    primary = TechPrimary,
    onPrimary = TechOnPrimary,
    secondary = TechSecondary,
    onSecondary = ObsidianBg,
    tertiary = GoldTertiary,
    background = TechBg,
    onBackground = ObsidianBg,
    surface = TechSurface,
    onSurface = ObsidianBg,
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF64748B)
)

// Global State to allow dynamic theme toggle across screens
val LocalThemeIsDark = compositionLocalOf { mutableStateOf(true) }

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to true for the premium black & gold look!
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DefaultColorScheme = lightColorScheme(
    primary = NaturalPrimary,
    secondary = NaturalSecondary,
    tertiary = NaturalTertiary,
    background = NaturalBackground,
    surface = NaturalSurface,
    onBackground = NaturalOnBackground,
    onSurface = NaturalOnSurface,
    primaryContainer = Color(0xFFEFEBE9),
    secondaryContainer = Color(0xFFE0D4C3),
    onPrimaryContainer = Color(0xFF2D1606),
    onSecondaryContainer = Color(0xFF2D1606)
)

private val EmeraldColorScheme = darkColorScheme(
    primary = TropicalPrimary,
    secondary = TropicalSecondary,
    tertiary = TropicalTertiary,
    background = TropicalBackground,
    surface = TropicalSurface,
    onBackground = TropicalOnBackground,
    onSurface = TropicalOnBackground,
    primaryContainer = Color(0xFF004D40),
    secondaryContainer = Color(0xFF002D40)
)

private val NeonColorScheme = darkColorScheme(
    primary = NeonPrimary,
    secondary = NeonSecondary,
    tertiary = NeonTertiary,
    background = NeonBackground,
    surface = NeonSurface,
    onBackground = NeonOnBackground,
    onSurface = NeonOnBackground,
    primaryContainer = Color(0xFF4A0072),
    secondaryContainer = Color(0xFF004D40)
)

private val SunsetColorScheme = darkColorScheme(
    primary = SunsetPrimary,
    secondary = SunsetSecondary,
    tertiary = SunsetTertiary,
    background = SunsetBackground,
    surface = SunsetSurface,
    onBackground = SunsetOnBackground,
    onSurface = SunsetOnBackground,
    primaryContainer = Color(0xFF5D2018),
    secondaryContainer = Color(0xFF422B00)
)

@Composable
fun MyApplicationTheme(
    themeId: String = "default",
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeId) {
        "neon" -> NeonColorScheme
        "sunset" -> SunsetColorScheme
        "emerald" -> EmeraldColorScheme
        else -> DefaultColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    secondary = LightSecondary,
    tertiary = LightTertiary,
    background = LightBackground,
    surface = LightSurface,
    onBackground = LightOnBackground,
    onSurface = LightOnSurface
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    secondary = DarkSecondary,
    tertiary = DarkTertiary,
    background = DarkBackground,
    surface = DarkSurface,
    onBackground = DarkOnBackground,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant
)

private val AmoledColorScheme = darkColorScheme(
    primary = AmoledPrimary,
    secondary = DarkSecondary,
    tertiary = DarkTertiary,
    background = AmoledBackground,
    surface = AmoledSurface,
    onBackground = Color.White,
    onSurface = Color.White
)

private val HighContrastColorScheme = darkColorScheme(
    primary = HighContrastPrimary,
    secondary = Color.White,
    tertiary = HighContrastPrimary,
    background = HighContrastBackground,
    surface = HighContrastSurface,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun SmartRemoteTheme(
    themeType: String = "dark",
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeType) {
        "light" -> LightColorScheme
        "amoled" -> AmoledColorScheme
        "accessibility_hc" -> HighContrastColorScheme
        else -> DarkColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

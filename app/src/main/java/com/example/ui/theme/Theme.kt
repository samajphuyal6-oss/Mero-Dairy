package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = DairyBlueDark,
    secondary = DairySecondaryDark,
    tertiary = DairyTertiaryDark,
    background = DairyBackgroundDark,
    surface = DairySurfaceDark,
    onPrimary = DairyOnPrimaryDark,
    onSurface = DairyOnSurfaceDark,
    onBackground = DairyOnSurfaceDark,
    surfaceVariant = DairySurfaceVariantDark,
    onSurfaceVariant = DairyOnSurfaceVariantDark,
    outline = DairyOutlineDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    error = AlertError
)

private val LightColorScheme = lightColorScheme(
    primary = DairyBlueLight,
    secondary = DairySecondaryLight,
    tertiary = DairyTertiaryLight,
    background = DairyBackgroundLight,
    surface = DairySurfaceLight,
    onPrimary = DairyOnPrimaryLight,
    onSurface = DairyOnSurfaceLight,
    onBackground = DairyOnSurfaceLight,
    surfaceVariant = DairyBackgroundLight,
    onSurfaceVariant = DairyOnSurfaceLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark mode as primary, supports runtime toggle!
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

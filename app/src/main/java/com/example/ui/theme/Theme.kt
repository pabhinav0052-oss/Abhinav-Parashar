package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = EcoMint,
    secondary = EcoLagoon,
    tertiary = EcoSand,
    background = EcoDarkBg,
    surface = EcoDarkSurface,
    onPrimary = EcoDarkBg,
    onSecondary = EcoDarkBg,
    onBackground = EcoSand,
    onSurface = EcoSand,
    primaryContainer = Color(0xFF20510A),
    onPrimaryContainer = Color(0xFFB8F397),
    surfaceVariant = Color(0xFF44483D),
    onSurfaceVariant = Color(0xFFC5C8BA)
)

private val LightColorScheme = lightColorScheme(
    primary = EcoProfessionalGreen,
    secondary = EcoLagoon,
    tertiary = EcoButtonGray,
    background = EcoPolishBg,
    surface = EcoSurfaceWhite,
    onPrimary = EcoSurfaceWhite,
    onSecondary = EcoPolishText,
    onBackground = EcoPolishText,
    onSurface = EcoPolishText,
    primaryContainer = EcoAccentGreen,
    onPrimaryContainer = Color(0xFF151E0B),
    surfaceVariant = EcoButtonGray,
    onSurfaceVariant = EcoTextSecondary
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

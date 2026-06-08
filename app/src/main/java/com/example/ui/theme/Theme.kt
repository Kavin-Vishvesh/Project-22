package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Project22ColorScheme = darkColorScheme(
    primary = ElectricBlue,
    secondary = CarbonBlack,
    tertiary = NeonCyan,
    background = DeepBlack,
    surface = CardGray,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = DeepBlack,
    onBackground = Color.White,
    onSurface = Color.White,
    error = RedDanger,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    // We enforce the Project 22 Dolby HUD Dark theme at all times to align with the prompt requirements
    MaterialTheme(
        colorScheme = Project22ColorScheme,
        typography = Typography,
        content = content
    )
}

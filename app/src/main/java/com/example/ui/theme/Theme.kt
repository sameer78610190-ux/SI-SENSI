package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkGamingColorScheme = darkColorScheme(
    primary = NeonOrange,
    secondary = NeonCyan,
    tertiary = NeonGreen,
    background = CarbonDarkBg,
    surface = CarbonCardBg,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = CarbonTextPrimary,
    onSurface = CarbonTextPrimary,
    outline = CarbonBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force Dark Theme for Gaming UI/UX
    dynamicColor: Boolean = false, // Disable dynamic colors to preserve dark neon aesthetic
    content: @Composable () -> Unit
) {
    // We enforce DarkGamingColorScheme as the main color theme to meet the user's "premium dark neon" requirement.
    MaterialTheme(
        colorScheme = DarkGamingColorScheme,
        typography = Typography,
        content = content
    )
}

package com.weathersnap.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF2F6F73),
    onPrimary = Color.White,
    secondary = Color(0xFF8A5A44),
    tertiary = Color(0xFFD38B2C),
    background = Color(0xFFF7F7F2),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE7E5D8),
    outline = Color(0xFF77786D)
)

private val DarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFF8FD4D4),
    secondary = Color(0xFFE0B69F),
    tertiary = Color(0xFFF5C06A)
)

@Composable
fun WeatherSnapTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content
    )
}

package com.vivekdankh.vedic.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF8B5E00),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDEA8),
    secondary = Color(0xFF7A3E6D),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFF2D6A63),
    background = Color(0xFFFFF8EE),
    surface = Color(0xFFFFFDF8),
    onBackground = Color(0xFF241A10),
    onSurface = Color(0xFF241A10)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFBD50),
    onPrimary = Color(0xFF442C00),
    primaryContainer = Color(0xFF633F00),
    secondary = Color(0xFFE7B5DA),
    background = Color(0xFF17120C),
    surface = Color(0xFF211A12),
    onBackground = Color(0xFFF2E7DA),
    onSurface = Color(0xFFF2E7DA)
)

@Composable
fun VedicTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}

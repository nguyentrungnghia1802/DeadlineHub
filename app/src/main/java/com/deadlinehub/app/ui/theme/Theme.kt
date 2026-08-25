package com.deadlinehub.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors =
    lightColorScheme(
        primary = Color(0xFF325CA8),
        onPrimary = Color.White,
        secondary = Color(0xFF5B5F71),
        tertiary = Color(0xFF765A91)
    )

private val DarkColors =
    darkColorScheme(
        primary = Color(0xFFABC7FF),
        onPrimary = Color(0xFF0B2F63),
        secondary = Color(0xFFC3C6D8),
        tertiary = Color(0xFFE2B9FF)
    )

@Composable
fun DeadlineHubTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content
    )
}

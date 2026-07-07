package com.gogopro.player.goplayerpro.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFF62B1F6),
    background = Color(0xFF000000),
    surface = Color(0xFF101114),
    onBackground = Color.White
)
private val LightColors = lightColorScheme(
    primary = Color(0xFF62B1F6),
    background = Color(0xFFFAFAFA),
    surface = Color.White
)

@Composable
fun GoPlayerTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        content = content
    )
}
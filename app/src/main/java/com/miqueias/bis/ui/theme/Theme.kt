package com.miqueias.bis.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF0F4C5C),
    secondary = Color(0xFF1F3D2E),
    tertiary = Color(0xFFC9A961)
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFF7FB3C0),
    secondary = Color(0xFFA7B89F),
    tertiary = Color(0xFFC9A961)
)

@Composable
fun BiSTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}

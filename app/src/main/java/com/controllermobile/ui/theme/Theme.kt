package com.controllermobile.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val AppBackground = Color(0xFF0E1116)
val AppSurface = Color(0xFF171B22)
val AppSurfaceHigh = Color(0xFF202632)
val TextPrimary = Color(0xFFE6E8EB)
val TextSecondary = Color(0xFF9AA3AF)
val StatusGreen = Color(0xFF4DD07A)
val StatusAmber = Color(0xFFFFC94D)
val StatusRed = Color(0xFFFF6B6B)

private val Colors = darkColorScheme(
    primary = Color(0xFF4F8CFF),
    onPrimary = Color.White,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = AppSurface,
    onSurface = TextPrimary,
    surfaceVariant = AppSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    outline = Color(0xFF3A4250),
)

@Composable
fun ControllerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}

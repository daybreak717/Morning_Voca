package com.morningvoca.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PrimaryBlue = Color(0xFF00B4D8)
val PrimaryLight = Color(0xFF90E0EF)
val BgLight = Color(0xFFF0F9FC)
val ErrorRed = Color(0xFFF44336)
val SuccessGreen = Color(0xFF4CAF50)

private val LightColors = lightColorScheme(
    primary = PrimaryBlue,
    secondary = PrimaryLight,
    background = BgLight,
    surface = Color.White,
    error = ErrorRed,
)

private val DarkColors = darkColorScheme(
    primary = PrimaryBlue,
    secondary = PrimaryLight,
)

@Composable
fun MorningVocaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(colorScheme = colors, content = content)
}

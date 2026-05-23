package com.snoozetimer.stretch.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Teal700,
    onPrimary = Color.White,
    primaryContainer = Mint100,
    onPrimaryContainer = Teal900,
    secondary = Teal500,
    background = Mint50,
    onBackground = Teal900,
    surface = Color.White,
    onSurface = Teal900,
)

private val DarkColors = darkColorScheme(
    primary = Teal500,
    onPrimary = Teal900,
    primaryContainer = Teal900,
    onPrimaryContainer = Mint100,
    secondary = Teal500,
    background = Color(0xFF0A1F1A),
    onBackground = Mint100,
    surface = Color(0xFF122A24),
    onSurface = Mint100,
)

@Composable
fun StretchSnoozeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}

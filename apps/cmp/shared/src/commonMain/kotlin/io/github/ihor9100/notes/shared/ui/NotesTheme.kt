package io.github.ihor9100.notes.shared.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF2F6B4F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB3F1CE),
    onPrimaryContainer = Color(0xFF002114),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF98D4B3),
    onPrimary = Color(0xFF003825),
    primaryContainer = Color(0xFF145238),
    onPrimaryContainer = Color(0xFFB3F1CE),
)

@Composable
internal fun NotesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}

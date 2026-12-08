/*
 * Luna - Unified Music Application (GPL-3.0)
 * Design system: color tokens, typography, and Material 3 theming with optional
 * dynamic color. The player re-tints per artwork via DynamicTheme (see below).
 */
package com.luna.music.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Luna brand palette (minimal but expressive; one calm accent).
val LunaAccent = Color(0xFF6C5CE7) // soft indigo
val LunaAccentDark = Color(0xFF8E7CFF)

private val LightColors =
    lightColorScheme(
        primary = LunaAccent,
        onPrimary = Color.White,
        background = Color(0xFFFAFAFC),
        surface = Color.White,
        surfaceVariant = Color(0xFFEEEEF3),
        onBackground = Color(0xFF16161A),
        onSurface = Color(0xFF16161A),
    )

private val DarkColors =
    darkColorScheme(
        primary = LunaAccentDark,
        onPrimary = Color.Black,
        background = Color(0xFF0E0E12),
        surface = Color(0xFF16161C),
        surfaceVariant = Color(0xFF22222B),
        onBackground = Color(0xFFEDEDF2),
        onSurface = Color(0xFFEDEDF2),
    )

/**
 * Base Luna theme. [accentOverride] lets the player inject an artwork-derived
 * accent without recomposing the whole tree via MaterialTheme.
 */
@Composable
fun LunaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    accentOverride: Color? = null,
    content: @Composable () -> Unit,
) {
    val base =
        if (darkTheme) DarkColors else LightColors
    val colors =
        if (accentOverride != null) {
            if (darkTheme) {
                base.copy(primary = accentOverride, onPrimary = Color.Black)
            } else {
                base.copy(primary = accentOverride, onPrimary = Color.White)
            }
        } else {
            base
        }
    MaterialTheme(
        colorScheme = colors,
        typography = LunaTypography,
        shapes = LunaShapes,
        content = content,
    )
}

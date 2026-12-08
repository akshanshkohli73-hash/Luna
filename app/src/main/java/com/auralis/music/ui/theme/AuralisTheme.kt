package com.auralis.music.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF101114)
private val Charcoal = Color(0xFF1B1C20)
private val WarmWhite = Color(0xFFF5EEE6)
private val Paper = Color(0xFFF7F3EE)
private val Coral = Color(0xFFF28C73)
private val Muted = Color(0xFFAAA7A4)

private val AuralisDark = darkColorScheme(
    primary = Coral,
    onPrimary = Ink,
    secondary = Color(0xFFD6B9A8),
    background = Ink,
    onBackground = WarmWhite,
    surface = Charcoal,
    onSurface = WarmWhite,
    surfaceVariant = Color(0xFF292A2F),
    onSurfaceVariant = Muted,
    outline = Color(0xFF515158),
)

private val AuralisLight = lightColorScheme(
    primary = Color(0xFF9F452F),
    onPrimary = Color.White,
    secondary = Color(0xFF745548),
    background = Paper,
    onBackground = Color(0xFF201C19),
    surface = Color(0xFFFFFBF7),
    onSurface = Color(0xFF201C19),
    surfaceVariant = Color(0xFFE9E1D9),
    onSurfaceVariant = Color(0xFF625B55),
    outline = Color(0xFF817770),
)

private val AuralisTypography = androidx.compose.material3.Typography().copy(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 26.sp,
        lineHeight = 32.sp,
    ),
)

@Composable
fun AuralisTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) AuralisDark else AuralisLight,
        typography = AuralisTypography,
        content = content,
    )
}

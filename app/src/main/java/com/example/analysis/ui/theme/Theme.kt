package com.example.analysis.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary          = Color(0xFFD32F2F),     // brand red from the design
    onPrimary        = Color.White,
    secondary        = Color(0xFF6A45FF),     // London-trip purple
    background       = Color(0xFFF7F7F9),     // page background, very pale grey
    surface          = Color.White,           // sheet background
    surfaceVariant   = Color(0xFFEAEAEE),     // card background — clearly distinct from white sheet
    onSurface        = Color(0xFF1A1A1A),
    onSurfaceVariant = Color(0xFF5C5C66)
)

private val DarkColors = darkColorScheme(
    primary          = Color(0xFFE57373),
    onPrimary        = Color.Black,
    secondary        = Color(0xFF8B6FFF),
    background       = Color(0xFF101012),
    surface          = Color(0xFF1A1A1A),
    surfaceVariant   = Color(0xFF2C2C32),
    onSurface        = Color(0xFFEDEDED),
    onSurfaceVariant = Color(0xFFB0B0B6)
)

@Composable
fun AnalysisTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography  = AnalysisTypography,
        content     = content
    )
}

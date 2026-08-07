package com.encaja.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val scheme = lightColorScheme(
    primary = Color(0xFF0F5132),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3EBDD),
    onPrimaryContainer = Color(0xFF062516),
    secondary = Color(0xFF1B6FA8),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6E8F5),
    onSecondaryContainer = Color(0xFF05263B),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    background = Color(0xFFF7F9F7),
    onBackground = Color(0xFF14181A),
    surface = Color.White,
    onSurface = Color(0xFF14181A),
    surfaceVariant = Color(0xFFE7EDE9),
    onSurfaceVariant = Color(0xFF41494B),
    outline = Color(0xFF9AA5A0)
)

@Composable
fun EnCajaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = Typography(), content = content)
}

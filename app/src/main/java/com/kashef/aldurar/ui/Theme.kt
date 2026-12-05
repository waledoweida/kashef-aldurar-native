package com.kashef.aldurar.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val KashefGreen = Color(0xFF0B3B2E)
val KashefGreenLight = Color(0xFF11503E)
val KashefGold = Color(0xFFC8A24A)
val KashefGoldLight = Color(0xFFE6CB84)
val KashefCream = Color(0xFFF7F2E7)
val KashefInk = Color(0xFF12281F)
val KashefInkSoft = Color(0xFF4A5C53)

private val colors = lightColorScheme(
    primary = KashefGreen,
    onPrimary = Color.White,
    primaryContainer = KashefGreenLight,
    onPrimaryContainer = Color.White,
    secondary = KashefGold,
    onSecondary = KashefInk,
    secondaryContainer = KashefGoldLight,
    onSecondaryContainer = KashefInk,
    background = KashefCream,
    onBackground = KashefInk,
    surface = Color.White,
    onSurface = KashefInk,
    surfaceVariant = KashefCream,
    onSurfaceVariant = KashefInkSoft
)

@Composable
fun KashefTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = Typography(), content = content)
}

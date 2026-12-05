package com.kashef.aldurar.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kashef.aldurar.R

val KashefGreen = Color(0xFF0B3B2E)
val KashefGreenDeep = Color(0xFF06251C)
val KashefGreenLight = Color(0xFF11503E)
val KashefGold = Color(0xFFC8A24A)
val KashefGoldLight = Color(0xFFE6CB84)
val KashefCream = Color(0xFFF7F2E7)
val KashefInk = Color(0xFF12281F)
val KashefInkSoft = Color(0xFF4A5C53)

val CairoFont = FontFamily(
    Font(R.font.cairo_regular, FontWeight.Normal),
    Font(R.font.cairo_bold, FontWeight.Bold)
)

val AmiriFont = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal)
)

private val KashefTypography = Typography(
    displaySmall = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 42.sp),
    headlineMedium = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 34.sp),
    headlineSmall = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 26.sp),
    titleSmall = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 32.sp),
    bodyMedium = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 28.sp),
    bodySmall = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 22.sp),
    labelLarge = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Bold, fontSize = 15.sp),
    labelMedium = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Normal, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Normal, fontSize = 11.sp)
)

private val LightColors = lightColorScheme(
    primary = KashefGreen,
    onPrimary = Color.White,
    primaryContainer = KashefGreenLight,
    onPrimaryContainer = Color.White,
    secondary = KashefGold,
    onSecondary = KashefGreenDeep,
    secondaryContainer = Color(0xFFF3E6C8),
    onSecondaryContainer = Color(0xFF4A3A12),
    background = KashefCream,
    onBackground = KashefInk,
    surface = Color.White,
    onSurface = KashefInk,
    surfaceVariant = Color(0xFFEFE9DA),
    onSurfaceVariant = KashefInkSoft,
    outline = Color(0xFFD8D0BC)
)

private val DarkColors = darkColorScheme(
    primary = KashefGoldLight,
    onPrimary = KashefGreenDeep,
    primaryContainer = Color(0xFF123A2E),
    onPrimaryContainer = KashefGoldLight,
    secondary = KashefGold,
    onSecondary = KashefGreenDeep,
    secondaryContainer = Color(0xFF2A2416),
    onSecondaryContainer = KashefGoldLight,
    background = Color(0xFF061410),
    onBackground = Color(0xFFF1EADA),
    surface = Color(0xFF0D231B),
    onSurface = Color(0xFFF1EADA),
    surfaceVariant = Color(0xFF14332A),
    onSurfaceVariant = Color(0xFFB9C6BC),
    outline = Color(0xFF2A473C)
)

@Composable
fun KashefTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = KashefTypography,
        content = content
    )
}

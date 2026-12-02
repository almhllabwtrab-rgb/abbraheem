package com.lawfirm.manager.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val NavyPrimary = Color(0xFF1A237E)
val NavyDark = Color(0xFF0D134D)
val GoldAccent = Color(0xFFC5A059)
val GoldSoft = Color(0xFFE7D3A3)
val BackgroundLight = Color(0xFFF8F9FA)
val SurfaceLight = Color(0xFFFFFFFF)
val BackgroundDark = Color(0xFF0F141E)
val SurfaceDark = Color(0xFF171E2E)

private val LightColors = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE1FF),
    onPrimaryContainer = NavyDark,
    secondary = GoldAccent,
    onSecondary = NavyDark,
    secondaryContainer = Color(0xFFF6EBD2),
    onSecondaryContainer = Color(0xFF3E2D00),
    background = BackgroundLight,
    onBackground = Color(0xFF141824),
    surface = SurfaceLight,
    onSurface = Color(0xFF141824),
    surfaceVariant = Color(0xFFECEFF4),
    onSurfaceVariant = Color(0xFF454B59)
)

private val DarkColors = darkColorScheme(
    primary = GoldAccent,
    onPrimary = NavyDark,
    primaryContainer = NavyPrimary,
    onPrimaryContainer = Color.White,
    secondary = GoldSoft,
    onSecondary = NavyDark,
    background = BackgroundDark,
    onBackground = Color(0xFFF1F3F8),
    surface = SurfaceDark,
    onSurface = Color(0xFFF1F3F8),
    surfaceVariant = Color(0xFF232C42),
    onSurfaceVariant = Color(0xFFB8C0D4)
)

val JudicialTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp
    )
)

@Composable
fun LawFirmTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = JudicialTypography,
        content = content
    )
}

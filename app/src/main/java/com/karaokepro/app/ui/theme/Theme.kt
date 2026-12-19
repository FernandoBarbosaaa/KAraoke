package com.karaokepro.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object KaraokeColors {
    val Background = Color(0xFF0B0F17)
    val Surface = Color(0xFF131B2B)
    val SurfaceElevated = Color(0xFF1A253A)
    val SurfaceHighlight = Color(0xFF23324D)
    val Border = Color(0xFF2A3B58)

    val Gold = Color(0xFFF59E0B)
    val GoldLight = Color(0xFFFCD34D)
    val GoldContainer = Color(0xFF3A2909)

    val Cyan = Color(0xFF06B6D4)
    val CyanLight = Color(0xFF67E8F9)
    val CyanContainer = Color(0xFF0A2E38)

    val Emerald = Color(0xFF10B981)
    val Rose = Color(0xFFEF4444)
    val Violet = Color(0xFF8B5CF6)

    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
}

private val KaraokeDarkScheme = darkColorScheme(
    primary = KaraokeColors.Gold,
    onPrimary = Color(0xFF1A1200),
    primaryContainer = KaraokeColors.GoldContainer,
    onPrimaryContainer = KaraokeColors.GoldLight,
    secondary = KaraokeColors.Cyan,
    onSecondary = Color(0xFF001F26),
    secondaryContainer = KaraokeColors.CyanContainer,
    onSecondaryContainer = KaraokeColors.CyanLight,
    tertiary = KaraokeColors.Emerald,
    background = KaraokeColors.Background,
    onBackground = KaraokeColors.TextPrimary,
    surface = KaraokeColors.Surface,
    onSurface = KaraokeColors.TextPrimary,
    surfaceVariant = KaraokeColors.SurfaceElevated,
    onSurfaceVariant = KaraokeColors.TextSecondary,
    outline = KaraokeColors.Border,
    error = KaraokeColors.Rose,
    onError = Color.White
)

private val KaraokeTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp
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
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    )
)

@Composable
fun KaraokeProTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KaraokeDarkScheme,
        typography = KaraokeTypography,
        content = content
    )
}

fun parseHexColor(hex: String, fallback: Color = KaraokeColors.Cyan): Color {
    return try {
        val clean = hex.removePrefix("#")
        val value = clean.toLong(16)
        when (clean.length) {
            6 -> Color(0xFF000000 or value)
            8 -> Color(value)
            else -> fallback
        }
    } catch (_: Throwable) {
        fallback
    }
}

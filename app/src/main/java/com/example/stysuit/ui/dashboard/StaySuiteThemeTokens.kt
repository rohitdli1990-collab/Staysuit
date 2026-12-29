package com.example.stysuit.ui.dashboard

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class StaySuitePalette(
    val canvas: Color = Color(0xFFF6F4EE),
    val surface: Color = Color(0xFFFFFFFF),
    val surfaceBorder: Color = Color(0xFFE7E3DA),
    val divider: Color = Color(0xFFECE8E0),
    val inkPrimary: Color = Color(0xFF191D1A),
    val inkSecondary: Color = Color(0xFF6B6F69),
    val inkTertiary: Color = Color(0xFF939690),
    val heroDark: Color = Color(0xFF233229),
    val heroDarkChip: Color = Color(0xFF33453A),
    val heroDarkTrack: Color = Color(0xFF3B4F43),
    val heroDarkProgress: Color = Color(0xFFB7D697),
    val heroDarkOn: Color = Color(0xFFFFFFFF),
    val heroDarkMuted: Color = Color(0xFFC2CEC5),
    val liveDot: Color = Color(0xFFA7D48C),
    val accent: Color = Color(0xFFA94632),
    val accentSoft: Color = Color(0xFFF6E4DE),
    val sageSoft: Color = Color(0xFFEDF0E6),
    val sageBorder: Color = Color(0xFFE0E5D7),
    val sageTrack: Color = Color(0xFFD5DBC9),
    val sageProgress: Color = Color(0xFF385341),
    val sageInk: Color = Color(0xFF2F4C38),
    val amberSoft: Color = Color(0xFFFAF0DC),
    val amberInk: Color = Color(0xFF9A5C1F),
    val roseSoft: Color = Color(0xFFFBEAE5),
    val roseInk: Color = Color(0xFFA63E2C),
    val neutralSoft: Color = Color(0xFFEEF0EE),
    val neutralInk: Color = Color(0xFF4A5350),
    val creamSegment: Color = Color(0xFFF6F4EC),
    val chipSelected: Color = Color(0xFF1B201D),
    val maintenanceBar: Color = Color(0xFFD6A492),
    val scrim: Color = Color(0x73000000)
)

val LocalStaySuitePalette = staticCompositionLocalOf { StaySuitePalette() }

object StaySuiteTheme {
    val palette: StaySuitePalette
        @Composable
        get() = LocalStaySuitePalette.current
}

private val StaySuiteColorScheme = lightColorScheme(
    primary = Color(0xFFA94632),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF6E4DE),
    onPrimaryContainer = Color(0xFF6B281B),
    secondary = Color(0xFF233229),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEDF0E6),
    onSecondaryContainer = Color(0xFF1F2B23),
    background = Color(0xFFF6F4EE),
    onBackground = Color(0xFF191D1A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF191D1A),
    surfaceVariant = Color(0xFFEDF0E6),
    onSurfaceVariant = Color(0xFF6B6F69),
    outline = Color(0xFFE7E3DA),
    outlineVariant = Color(0xFFECE8E0)
)

private val StaySuiteTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 42.sp,
        lineHeight = 46.sp,
        letterSpacing = (-1.0).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.6).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.2).sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.6.sp
    )
)

@Composable
fun StaySuiteDesignTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalStaySuitePalette provides StaySuitePalette()) {
        MaterialTheme(
            colorScheme = StaySuiteColorScheme,
            typography = StaySuiteTypography,
            content = content
        )
    }
}

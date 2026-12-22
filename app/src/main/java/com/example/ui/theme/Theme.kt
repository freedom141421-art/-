package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class GlassPalette(
    val isDark: Boolean,
    val backgroundBase: Color,
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val glassBorder: Color,
    val glassHighlightTop: Color,
    val glassShadow: Color,
    val glassSubtleFill: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentSecondary: Color,
    val selfBubble: Color,
    val selfBubbleText: Color,
    val peerBubble: Color,
    val peerBubbleText: Color,
    val divider: Color,
    val danger: Color,
    val success: Color,
    val navPillActive: Color,
)

private val LightGlassPalette = GlassPalette(
    isDark = false,
    backgroundBase = LightBgBase,
    glassSurface = LightGlassSurface,
    glassSurfaceStrong = LightGlassSurfaceStrong,
    glassBorder = LightGlassBorder,
    glassHighlightTop = Color(0xF5FFFFFF),
    glassShadow = LightGlassRimShadow,
    glassSubtleFill = Color(0x140A2540),
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    accent = GlassSkyBlue,
    accentSecondary = GlassCyan,
    selfBubble = LightBubbleSelf,
    selfBubbleText = Color.White,
    peerBubble = LightBubblePeer,
    peerBubbleText = LightTextPrimary,
    divider = Color(0x181B355A),
    danger = GlassCoral,
    success = GlassMint,
    navPillActive = Color(0x280A84FF),
)

private val DarkGlassPalette = GlassPalette(
    isDark = true,
    backgroundBase = DarkBgBase,
    glassSurface = DarkGlassSurface,
    glassSurfaceStrong = DarkGlassSurfaceStrong,
    glassBorder = DarkGlassBorder,
    glassHighlightTop = Color(0x5AFFFFFF),
    glassShadow = DarkGlassRimShadow,
    glassSubtleFill = Color(0x22FFFFFF),
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    accent = Color(0xFF4AA3FF),
    accentSecondary = GlassCyan,
    selfBubble = DarkBubbleSelf,
    selfBubbleText = Color.White,
    peerBubble = DarkBubblePeer,
    peerBubbleText = DarkTextPrimary,
    divider = Color(0x24FFFFFF),
    danger = GlassCoral,
    success = GlassMint,
    navPillActive = Color(0x3D4AA3FF),
)

val LocalGlassPalette = staticCompositionLocalOf { LightGlassPalette }

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF4AA3FF),
    onPrimary = Color.White,
    secondary = GlassCyan,
    tertiary = GlassViolet,
    background = DarkBgBase,
    surface = DarkGlassSurfaceStrong,
    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary,
    error = GlassCoral,
)

private val LightColorScheme = lightColorScheme(
    primary = GlassSkyBlue,
    onPrimary = Color.White,
    secondary = GlassCyan,
    tertiary = GlassIndigo,
    background = LightBgBase,
    surface = LightGlassSurfaceStrong,
    onBackground = LightTextPrimary,
    onSurface = LightTextPrimary,
    error = GlassCoral,
)

@Composable
fun LiquidChatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkGlassPalette else LightGlassPalette
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalGlassPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

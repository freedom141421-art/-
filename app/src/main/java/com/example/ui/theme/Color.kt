package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core iOS Liquid Glass Palette
val GlassSkyBlue = Color(0xFF0A84FF)
val GlassCyan = Color(0xFF32ADE6)
val GlassIndigo = Color(0xFF5E5CE6)
val GlassViolet = Color(0xFF8B5CF6)
val GlassMint = Color(0xFF30D158)
val GlassAmber = Color(0xFFFF9F0A)
val GlassCoral = Color(0xFFFF453A)
val GlassRose = Color(0xFFFF375F)

// Light Glass (晨曦琉璃)
val LightBgBase = Color(0xFFEEF4FC)
val LightGlassSurface = Color(0xB8FFFFFF)       // 72% white frosted pane
val LightGlassSurfaceStrong = Color(0xDEFFFFFF) // 87% white elevated sheet
val LightGlassBorder = Color(0xD9FFFFFF)
val LightGlassRimShadow = Color(0x181B355A)
val LightTextPrimary = Color(0xFF101B2D)
val LightTextSecondary = Color(0xFF5A6B84)
val LightBubbleSelf = Color(0xFF0A84FF)
val LightBubblePeer = Color(0xCCFFFFFF)

// Dark Glass (极夜琉璃)
val DarkBgBase = Color(0xFF0A1020)
val DarkGlassSurface = Color(0x701B263F)        // translucent deep sapphire pane
val DarkGlassSurfaceStrong = Color(0xBD182238)
val DarkGlassBorder = Color(0x45FFFFFF)
val DarkGlassRimShadow = Color(0x4D000000)
val DarkTextPrimary = Color(0xFFF3F6FC)
val DarkTextSecondary = Color(0xFF9EB0CC)
val DarkBubbleSelf = Color(0xFF1E7BFF)
val DarkBubblePeer = Color(0x9924324E)

// Online status accent colors
val StatusOnline = Color(0xFF30D158)
val StatusAway = Color(0xFFFF9F0A)
val StatusBusy = Color(0xFFFF453A)
val StatusHidden = Color(0xFF8E9BB0)
val StatusMusic = Color(0xFFFF375F)
val StatusStudy = Color(0xFF5E5CE6)

// Avatar gradient pairs for liquid glass monogram badges
val AvatarGradients: List<Pair<Color, Color>> = listOf(
    Color(0xFF38BDF8) to Color(0xFF0A84FF),
    Color(0xFFFF8FAB) to Color(0xFFFF4D7D),
    Color(0xFFA78BFA) to Color(0xFF6366F1),
    Color(0xFF34D399) to Color(0xFF059669),
    Color(0xFFFBBF24) to Color(0xFFF97316),
    Color(0xFF22D3EE) to Color(0xFF0284C7),
    Color(0xFFF472B6) to Color(0xFF9333EA),
    Color(0xFF60A5FA) to Color(0xFF4F46E5),
)

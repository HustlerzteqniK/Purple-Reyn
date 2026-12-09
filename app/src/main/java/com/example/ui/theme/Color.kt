package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Theme Tones
val ObsidianDark = Color(0xFF0B0F19)
val ObsidianCard = Color(0xFF121826)
val ObsidianElevated = Color(0xFF1A2234)
val ObsidianBorder = Color(0xFF28334E)

// Neon & Luxury Accents
val ElectricAmethyst = Color(0xFFA855F7)
val DeepViolet = Color(0xFF7C3AED)
val VividCyan = Color(0xFF06B6D4)
val EmeraldCash = Color(0xFF10B981)
val GoldMetallic = Color(0xFFFFD700)
val GoldAmber = Color(0xFFF59E0B)
val GoldLight = Color(0xFFFEF08A)

// Brand Accents
val PayPalBlue = Color(0xFF0070BA)
val PayPalDarkBlue = Color(0xFF003087)
val HollywoodPurple = Color(0xFF9333EA)
val HollywoodMagenta = Color(0xFFDB2777)
val BitcoinOrange = Color(0xFFF7931A)

// Text Tones
val TextWhite = Color(0xFFF8FAFC)
val TextMuted = Color(0xFF94A3B8)
val TextDark = Color(0xFF0F172A)

// Realistic Gradients
val PremiumGoldBrush = Brush.horizontalGradient(
    listOf(Color(0xFFFFE082), Color(0xFFFFD700), Color(0xFFF59E0B), Color(0xFFD97706))
)

val TitaniumCardBrush = Brush.linearGradient(
    listOf(Color(0xFF263248), Color(0xFF161E2E), Color(0xFF0F1523))
)

val AmethystGlowBrush = Brush.linearGradient(
    listOf(Color(0xFFA855F7), Color(0xFF7C3AED), Color(0xFF4C1D95))
)

val PayPalButtonBrush = Brush.horizontalGradient(
    listOf(Color(0xFF0079C1), Color(0xFF00457C), Color(0xFF002F6C))
)

val HollywoodVoucherBrush = Brush.linearGradient(
    listOf(Color(0xFF9333EA), Color(0xFFC026D3), Color(0xFFDB2777))
)

val EmeraldGlowBrush = Brush.horizontalGradient(
    listOf(Color(0xFF34D399), Color(0xFF10B981), Color(0xFF059669))
)

val GlassBorderBrush = Brush.linearGradient(
    listOf(
        Color.White.copy(alpha = 0.35f),
        Color.White.copy(alpha = 0.08f),
        Color(0xFFA855F7).copy(alpha = 0.3f)
    )
)


package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val NeonPink = ElectricAmethyst
val NeonCyan = VividCyan
val NeonPurple = DeepViolet
val DarkBackground = ObsidianDark
val DarkSurface = ObsidianCard
val LightBackground = Color(0xFFF1F5F9)
val LightSurface = Color(0xFFFFFFFF)

private val DarkColorScheme = darkColorScheme(
    primary = ElectricAmethyst,
    secondary = VividCyan,
    tertiary = GoldMetallic,
    background = ObsidianDark,
    surface = ObsidianCard,
    surfaceVariant = ObsidianElevated,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = TextWhite,
    onSurface = TextWhite,
    onSurfaceVariant = TextMuted,
    primaryContainer = ObsidianElevated,
    onPrimaryContainer = ElectricAmethyst,
    secondaryContainer = ObsidianBorder,
    onSecondaryContainer = VividCyan,
    outline = ObsidianBorder
)

private val LightColorScheme = lightColorScheme(
    primary = DeepViolet,
    secondary = VividCyan,
    tertiary = GoldAmber,
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = Color(0xFFE2E8F0),
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = Color.White,
    onBackground = TextDark,
    onSurface = TextDark,
    onSurfaceVariant = Color(0xFF475569),
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = DeepViolet,
    secondaryContainer = Color(0xFFCFFAFE),
    onSecondaryContainer = Color(0xFF0E7490),
    outline = Color(0xFFCBD5E1)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to rich obsidian dark theme for realistic luxury rewards feel
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}


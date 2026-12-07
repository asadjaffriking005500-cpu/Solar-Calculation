package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Core Brand Palette (Solar + Pakistan feel)
val DeepSolarGreen = Color(0xFF0B3D2E)
val EmeraldSolarGreen = Color(0xFF146B4F)
val SunYellow = Color(0xFFFFB703)
val WarmOrange = Color(0xFFFB8500)
val WarmCream = Color(0xFFFFF8E7)
val PureWhite = Color(0xFFFFFFFF)
val DarkForest = Color(0xFF12261E)
val FreshGreen = Color(0xFF2BB673)

// Light Mode Semantic Tokens
val LightBackground = WarmCream
val LightSurface = PureWhite
val LightSurfaceVariant = Color(0xFFF5EEDB)
val LightOnBackground = DarkForest
val LightMutedText = Color(0x9912261E)
val LightBorder = Color(0x330B3D2E)

// Dark Mode Semantic Tokens (low-light readability)
val DarkBackground = Color(0xFF071A14)
val DarkSurface = Color(0xFF0E2920)
val DarkSurfaceVariant = Color(0xFF15372B)
val DarkOnBackground = Color(0xFFF3F7F4)
val DarkMutedText = Color(0xFFA7C4B5)
val DarkBorder = Color(0x4034D399)
val DarkFreshGreen = Color(0xFF34D399)
val DarkHeroEnd = Color(0xFF0F4C39)

@Immutable
data class SolarExtendedColors(
  val heroGradientStart: Color,
  val heroGradientEnd: Color,
  val ctaYellow: Color,
  val ctaYellowPressed: Color,
  val ctaOnYellow: Color,
  val warmOrange: Color,
  val bachatGreen: Color,
  val mutedText: Color,
  val cardBorder: Color,
  val resultBannerBg: Color,
  val resultBannerText: Color,
  val chipSelectedBg: Color,
  val chipUnselectedBg: Color,
  val isDark: Boolean,
)

val LightSolarExtendedColors =
  SolarExtendedColors(
    heroGradientStart = DeepSolarGreen,
    heroGradientEnd = EmeraldSolarGreen,
    ctaYellow = SunYellow,
    ctaYellowPressed = WarmOrange,
    ctaOnYellow = DeepSolarGreen,
    warmOrange = WarmOrange,
    bachatGreen = FreshGreen,
    mutedText = LightMutedText,
    cardBorder = LightBorder,
    resultBannerBg = DeepSolarGreen,
    resultBannerText = PureWhite,
    chipSelectedBg = Color(0x26FFB703),
    chipUnselectedBg = Color(0xFFF7F2E4),
    isDark = false,
  )

val DarkSolarExtendedColors =
  SolarExtendedColors(
    heroGradientStart = Color(0xFF092E22),
    heroGradientEnd = DarkHeroEnd,
    ctaYellow = SunYellow,
    ctaYellowPressed = WarmOrange,
    ctaOnYellow = Color(0xFF071A14),
    warmOrange = WarmOrange,
    bachatGreen = DarkFreshGreen,
    mutedText = DarkMutedText,
    cardBorder = DarkBorder,
    resultBannerBg = Color(0xFF0D4433),
    resultBannerText = DarkOnBackground,
    chipSelectedBg = Color(0x33FFB703),
    chipUnselectedBg = DarkSurfaceVariant,
    isDark = true,
  )

val LocalSolarColors = staticCompositionLocalOf { LightSolarExtendedColors }

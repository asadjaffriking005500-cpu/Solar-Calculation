package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val SolarDarkColorScheme =
  darkColorScheme(
    primary = SunYellow,
    onPrimary = DeepSolarGreen,
    primaryContainer = DarkHeroEnd,
    onPrimaryContainer = DarkOnBackground,
    secondary = WarmOrange,
    onSecondary = DarkBackground,
    tertiary = DarkFreshGreen,
    onTertiary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMutedText,
    outline = DarkBorder,
  )

private val SolarLightColorScheme =
  lightColorScheme(
    primary = DeepSolarGreen,
    onPrimary = PureWhite,
    primaryContainer = EmeraldSolarGreen,
    onPrimaryContainer = PureWhite,
    secondary = SunYellow,
    onSecondary = DeepSolarGreen,
    tertiary = FreshGreen,
    onTertiary = PureWhite,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightMutedText,
    outline = LightBorder,
  )

@Composable
fun SolarPakistanTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) SolarDarkColorScheme else SolarLightColorScheme
  val extendedColors = if (darkTheme) DarkSolarExtendedColors else LightSolarExtendedColors

  CompositionLocalProvider(LocalSolarColors provides extendedColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = SolarTypography,
      content = content,
    )
  }
}

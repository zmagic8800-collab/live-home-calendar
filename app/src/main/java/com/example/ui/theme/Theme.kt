package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val UtsavDarkColorScheme = darkColorScheme(
  primary = ElectricCyan,
  onPrimary = DeepSpaceBg,
  primaryContainer = GlassCardElevated,
  onPrimaryContainer = SoftCyanGlow,
  secondary = FestiveGold,
  onSecondary = DeepSpaceBg,
  secondaryContainer = ColorTokens.GoldContainer,
  onSecondaryContainer = FestiveGold,
  tertiary = LotusPink,
  background = DeepSpaceBg,
  onBackground = CrispWhite,
  surface = DeepGlassSurface,
  onSurface = CrispWhite,
  surfaceVariant = GlassCardElevated,
  onSurfaceVariant = MutedSlate,
  outline = GlassBorder,
)

private val UtsavLightColorScheme = lightColorScheme(
  primary = LightPrimary,
  onPrimary = LightSurface,
  secondary = WarmAmber,
  tertiary = LotusPink,
  background = LightBg,
  onBackground = LightOnSurface,
  surface = LightSurface,
  onSurface = LightOnSurface,
)

private object ColorTokens {
  val GoldContainer = androidx.compose.ui.graphics.Color(0xFF2B2108)
}

@Composable
fun Utsav3DTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) UtsavDarkColorScheme else UtsavLightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    content = content,
  )
}

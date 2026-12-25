package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class MeteoExtraColors(
  val isDark: Boolean,
  val glassCard: Color,
  val glassCardStrong: Color,
  val glassBorder: Color,
  val heroText: Color,
  val heroMuted: Color,
  val accentCyan: Color,
  val brandMagenta: Color,
  val sunAmber: Color,
  val goodGreen: Color,
  val heatCoral: Color,
  val rainBlue: Color,
  val navBarBg: Color,
)

val LocalMeteoColors = staticCompositionLocalOf {
  MeteoExtraColors(
    isDark = true,
    glassCard = Color(0x99101C3A),
    glassCardStrong = Color(0xCC14254C),
    glassBorder = Color(0x3D7DD3FC),
    heroText = DarkInk,
    heroMuted = DarkInkMuted,
    accentCyan = ElectricCyan,
    brandMagenta = CarlosMagenta,
    sunAmber = AmberSun,
    goodGreen = EmeraldGood,
    heatCoral = CoralHeat,
    rainBlue = RainBlue,
    navBarBg = Color(0xEB070E22),
  )
}

private val DarkColorScheme =
  darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF15346D),
    onPrimaryContainer = SkyGlow,
    secondary = ElectricCyan,
    onSecondary = Color(0xFF041A2E),
    tertiary = CarlosMagenta,
    onTertiary = Color.White,
    background = DeepNavyBg,
    onBackground = DarkInk,
    surface = MidnightNavy,
    onSurface = DarkInk,
    surfaceVariant = NavySurfaceHigh,
    onSurfaceVariant = DarkInkMuted,
    outline = Color(0x407DD3FC),
    error = CoralHeat,
    onError = Color.White,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E6FF),
    onPrimaryContainer = Color(0xFF002A66),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    tertiary = Color(0xFFB326CE),
    onTertiary = Color.White,
    background = LightBg,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightInkMuted,
    outline = Color(0x330A66E8),
    error = Color(0xFFDC2626),
    onError = Color.White,
  )

private val AppShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun MeteoDzTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  isArabic: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val extra =
    if (darkTheme) {
      MeteoExtraColors(
        isDark = true,
        glassCard = Color(0x750E1A36),
        glassCardStrong = Color(0xC2132247),
        glassBorder = Color(0x387DD3FC),
        heroText = Color(0xFFF6F9FF),
        heroMuted = Color(0xFFC2D4F4),
        accentCyan = ElectricCyan,
        brandMagenta = CarlosMagenta,
        sunAmber = AmberSun,
        goodGreen = EmeraldGood,
        heatCoral = CoralHeat,
        rainBlue = RainBlue,
        navBarBg = Color(0xEB070E22),
      )
    } else {
      MeteoExtraColors(
        isDark = false,
        glassCard = Color(0xD6FFFFFF),
        glassCardStrong = Color(0xF5FFFFFF),
        glassBorder = Color(0x2E0A66E8),
        heroText = Color(0xFF0A1633),
        heroMuted = Color(0xFF3E5580),
        accentCyan = Color(0xFF0284C7),
        brandMagenta = Color(0xFFB326CE),
        sunAmber = Color(0xFFD97706),
        goodGreen = Color(0xFF059669),
        heatCoral = Color(0xFFE11D48),
        rainBlue = Color(0xFF2563EB),
        navBarBg = Color(0xF2F7FAFF),
      )
    }

  CompositionLocalProvider(LocalMeteoColors provides extra) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = buildAppTypography(isArabic),
      shapes = AppShapes,
      content = content,
    )
  }
}

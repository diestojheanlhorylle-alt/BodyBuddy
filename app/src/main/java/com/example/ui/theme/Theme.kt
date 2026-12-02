package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
  primary = SurgicalTealDark,
  onPrimary = Color(0xFF042F2E),
  primaryContainer = SurgicalTealContainerDark,
  onPrimaryContainer = OnSurgicalTealContainerDark,
  secondary = ArterialCoralDark,
  onSecondary = Color(0xFF450F0A),
  secondaryContainer = ArterialCoralContainerDark,
  onSecondaryContainer = OnArterialCoralContainerDark,
  tertiary = NeuralIndigoDark,
  onTertiary = Color(0xFF1E1B4B),
  tertiaryContainer = NeuralIndigoContainerDark,
  onTertiaryContainer = OnNeuralIndigoContainerDark,
  background = MidnightBackground,
  onBackground = MidnightInk,
  surface = MidnightSurface,
  onSurface = MidnightInk,
  surfaceVariant = MidnightSurfaceVariant,
  onSurfaceVariant = MidnightInkMuted,
  outline = MidnightOutline,
  outlineVariant = MidnightOutlineVariant,
)

private val LightColorScheme = lightColorScheme(
  primary = SurgicalTeal,
  onPrimary = Color.White,
  primaryContainer = SurgicalTealContainer,
  onPrimaryContainer = OnSurgicalTealContainer,
  secondary = ArterialCoral,
  onSecondary = Color.White,
  secondaryContainer = ArterialCoralContainer,
  onSecondaryContainer = OnArterialCoralContainer,
  tertiary = NeuralIndigo,
  onTertiary = Color.White,
  tertiaryContainer = NeuralIndigoContainer,
  onTertiaryContainer = OnNeuralIndigoContainer,
  background = AtlasBackground,
  onBackground = AtlasInk,
  surface = AtlasSurface,
  onSurface = AtlasInk,
  surfaceVariant = AtlasSurfaceVariant,
  onSurfaceVariant = AtlasInkMuted,
  outline = AtlasOutline,
  outlineVariant = AtlasOutlineVariant,
)

val BodyBuddyShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun BodyBuddyTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = BodyBuddyTypography,
    shapes = BodyBuddyShapes,
    content = content,
  )
}

package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val XijingLightColorScheme =
  lightColorScheme(
    primary = DawnTealDeep,
    onPrimary = Color.White,
    primaryContainer = DawnTeal.copy(alpha = 0.2f),
    onPrimaryContainer = InkDark,
    secondary = DawnPeachDeep,
    onSecondary = Color.White,
    secondaryContainer = DawnPeach.copy(alpha = 0.22f),
    onSecondaryContainer = InkDark,
    tertiary = Tier4Blossom,
    onTertiary = InkDark,
    background = WarmCream,
    onBackground = InkDark,
    surface = WarmCream,
    onSurface = InkDark,
    surfaceVariant = Color(0xFFF0E7DC),
    onSurfaceVariant = InkMuted,
    outline = Color(0xFFD5C8BA),
  )

private val XijingDarkColorScheme =
  darkColorScheme(
    primary = DawnTeal,
    onPrimary = Color(0xFF0E211C),
    primaryContainer = Color(0xFF1F473D),
    onPrimaryContainer = Color(0xFFD6F0E8),
    secondary = DawnPeach,
    onSecondary = Color(0xFF2D160B),
    secondaryContainer = Color(0xFF5A311F),
    onSecondaryContainer = Color(0xFFFFDFD1),
    tertiary = Tier4Blossom,
    onTertiary = Color(0xFF3E1924),
    background = Color(0xFF111917),
    onBackground = Color(0xFFF2ECE4),
    surface = Color(0xFF16211E),
    onSurface = Color(0xFFF2ECE4),
    surfaceVariant = Color(0xFF23302C),
    onSurfaceVariant = Color(0xFFB5C0BC),
    outline = Color(0xFF3B4A45),
  )

val XijingShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp),
  )

@Composable
fun XijingTheme(
  darkTheme: Boolean = false,
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = if (darkTheme) XijingDarkColorScheme else XijingLightColorScheme,
    typography = Typography,
    shapes = XijingShapes,
    content = content,
  )
}

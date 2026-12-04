package com.example.sporto_programele.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Accent green. The light variant is darker so text on white keeps a 5:1 contrast,
// the dark variant is brighter so it stays readable on graphite (8.9:1).
private val GreenLight = Color(0xFF15803D)
private val GreenDark = Color(0xFF34D27A)

internal val DarkColors = darkColorScheme(
    primary = GreenDark,
    onPrimary = Color(0xFF07140C),
    primaryContainer = Color(0xFF113D24),
    onPrimaryContainer = Color(0xFFB5F2CC),
    inversePrimary = GreenLight,
    secondary = Color(0xFFA2A8AF),
    onSecondary = Color(0xFF0E0F11),
    secondaryContainer = Color(0xFF2A2E34),
    onSecondaryContainer = Color(0xFFE1E4E8),
    tertiary = Color(0xFFA2A8AF),
    onTertiary = Color(0xFF0E0F11),
    tertiaryContainer = Color(0xFF2A2E34),
    onTertiaryContainer = Color(0xFFE1E4E8),
    background = Color(0xFF0E0F11),
    onBackground = Color(0xFFEDEEF0),
    surface = Color(0xFF0E0F11),
    onSurface = Color(0xFFEDEEF0),
    surfaceVariant = Color(0xFF202328),
    onSurfaceVariant = Color(0xFFA2A8AF),
    surfaceTint = Color(0xFF0E0F11),
    surfaceBright = Color(0xFF26292E),
    surfaceDim = Color(0xFF0E0F11),
    surfaceContainerLowest = Color(0xFF0A0B0C),
    surfaceContainerLow = Color(0xFF131518),
    surfaceContainer = Color(0xFF17191C),
    surfaceContainerHigh = Color(0xFF1C1F23),
    surfaceContainerHighest = Color(0xFF202328),
    inverseSurface = Color(0xFFEDEEF0),
    inverseOnSurface = Color(0xFF17191C),
    outline = Color(0xFF3A3F46),
    outlineVariant = Color(0xFF2A2E34),
    error = Color(0xFFF87171),
    onError = Color(0xFF2A0A0A),
    errorContainer = Color(0xFF4A1717),
    onErrorContainer = Color(0xFFFECACA),
    scrim = Color(0xFF000000)
)

internal val LightColors = lightColorScheme(
    primary = GreenLight,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCF5E5),
    onPrimaryContainer = Color(0xFF0B3D1D),
    inversePrimary = GreenDark,
    secondary = Color(0xFF5B6168),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE6E8EB),
    onSecondaryContainer = Color(0xFF1E2125),
    tertiary = Color(0xFF5B6168),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE6E8EB),
    onTertiaryContainer = Color(0xFF1E2125),
    background = Color(0xFFF4F5F6),
    onBackground = Color(0xFF111315),
    surface = Color(0xFFF4F5F6),
    onSurface = Color(0xFF111315),
    surfaceVariant = Color(0xFFECEEF0),
    onSurfaceVariant = Color(0xFF5B6168),
    surfaceTint = Color(0xFFF4F5F6),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFE4E6E9),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAFAFB),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEEF0F2),
    surfaceContainerHighest = Color(0xFFECEEF0),
    inverseSurface = Color(0xFF1E2125),
    inverseOnSurface = Color(0xFFF1F2F3),
    outline = Color(0xFFC9CDD2),
    outlineVariant = Color(0xFFE1E4E7),
    error = Color(0xFFC62828),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFDE2E2),
    onErrorContainer = Color(0xFF5F1414),
    scrim = Color(0xFF000000)
)

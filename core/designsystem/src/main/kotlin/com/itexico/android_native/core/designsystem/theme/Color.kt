package com.itexico.android_native.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Material 3 tonal palette generated from a cinematic amber seed (#FFB300). The neutrals carry a
// warm tint so posters and backdrops sit on surfaces that feel like a dimmed movie theater.

internal val LightColorScheme = lightColorScheme(
    primary = Color(0xFF7A5900),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDF9E),
    onPrimaryContainer = Color(0xFF261A00),
    inversePrimary = Color(0xFFFABD00),
    secondary = Color(0xFF6B5D3F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF4E0BB),
    onSecondaryContainer = Color(0xFF241A04),
    tertiary = Color(0xFF4B6548),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCDEBC5),
    onTertiaryContainer = Color(0xFF072109),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFFF8F2),
    onBackground = Color(0xFF1F1B16),
    surface = Color(0xFFFFF8F2),
    onSurface = Color(0xFF1F1B16),
    surfaceVariant = Color(0xFFEFE0CF),
    onSurfaceVariant = Color(0xFF4F4539),
    inverseSurface = Color(0xFF35302A),
    inverseOnSurface = Color(0xFFF9EFE6),
    outline = Color(0xFF817567),
    outlineVariant = Color(0xFFD2C5B4),
    surfaceDim = Color(0xFFE3D8CF),
    surfaceBright = Color(0xFFFFF8F2),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCF2E9),
    surfaceContainer = Color(0xFFF6ECE3),
    surfaceContainerHigh = Color(0xFFF0E7DE),
    surfaceContainerHighest = Color(0xFFEBE1D9),
)

internal val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFABD00),
    onPrimary = Color(0xFF402D00),
    primaryContainer = Color(0xFF5C4200),
    onPrimaryContainer = Color(0xFFFFDF9E),
    inversePrimary = Color(0xFF7A5900),
    secondary = Color(0xFFD7C4A0),
    onSecondary = Color(0xFF3A2F15),
    secondaryContainer = Color(0xFF52452A),
    onSecondaryContainer = Color(0xFFF4E0BB),
    tertiary = Color(0xFFB1CFAA),
    onTertiary = Color(0xFF1D361D),
    tertiaryContainer = Color(0xFF344D32),
    onTertiaryContainer = Color(0xFFCDEBC5),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF17130E),
    onBackground = Color(0xFFEBE1D9),
    surface = Color(0xFF17130E),
    onSurface = Color(0xFFEBE1D9),
    surfaceVariant = Color(0xFF4F4539),
    onSurfaceVariant = Color(0xFFD2C5B4),
    inverseSurface = Color(0xFFEBE1D9),
    inverseOnSurface = Color(0xFF35302A),
    outline = Color(0xFF9B8F80),
    outlineVariant = Color(0xFF4F4539),
    surfaceDim = Color(0xFF17130E),
    surfaceBright = Color(0xFF3E3832),
    surfaceContainerLowest = Color(0xFF110E09),
    surfaceContainerLow = Color(0xFF1F1B16),
    surfaceContainer = Color(0xFF231F1A),
    surfaceContainerHigh = Color(0xFF2E2924),
    surfaceContainerHighest = Color(0xFF39342E),
)

/** Color of rating stars. Fixed (not themed) because it reads as "rating" in every palette. */
val RatingStarColor = Color(0xFFFFC107)

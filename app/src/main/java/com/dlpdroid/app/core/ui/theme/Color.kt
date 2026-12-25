package com.dlpdroid.app.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.ui.graphics.Color

// Curated dlpDroid Expressive Indigo-Violet & Electric Teal palette
val PulseLightColorScheme: ColorScheme = expressiveLightColorScheme().copy(
    primary = Color(0xFF4F37C8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE4DFFF),
    onPrimaryContainer = Color(0xFF28127F),
    secondary = Color(0xFF006A6A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF9CF1F0),
    onSecondaryContainer = Color(0xFF003B3B),
    tertiary = Color(0xFFB3266B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD8E6),
    onTertiaryContainer = Color(0xFF660035),
    background = Color(0xFFFCF8FF),
    onBackground = Color(0xFF1B1B22),
    surface = Color(0xFFFCF8FF),
    onSurface = Color(0xFF1B1B22),
    surfaceVariant = Color(0xFFE5E0F0),
    onSurfaceVariant = Color(0xFF474554),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F2FC),
    surfaceContainer = Color(0xFFF0ECF7),
    surfaceContainerHigh = Color(0xFFEAE5F1),
    surfaceContainerHighest = Color(0xFFE4E0EC),
)

val PulseDarkColorScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFFC5B8FF),
    onPrimary = Color(0xFF23007A),
    primaryContainer = Color(0xFF391EA8),
    onPrimaryContainer = Color(0xFFE4DFFF),
    secondary = Color(0xFF7ADAD9),
    onSecondary = Color(0xFF003737),
    secondaryContainer = Color(0xFF004F4F),
    onSecondaryContainer = Color(0xFF9CF1F0),
    tertiary = Color(0xFFFFB0CE),
    onTertiary = Color(0xFF650035),
    tertiaryContainer = Color(0xFF8F0B4E),
    onTertiaryContainer = Color(0xFFFFD8E6),
    background = Color(0xFF13131A),
    onBackground = Color(0xFFE5E1EC),
    surface = Color(0xFF13131A),
    onSurface = Color(0xFFE5E1EC),
    surfaceVariant = Color(0xFF464554),
    onSurfaceVariant = Color(0xFFC8C5D6),
    outline = Color(0xFF918F9F),
    outlineVariant = Color(0xFF464554),
    surfaceContainerLowest = Color(0xFF0D0D14),
    surfaceContainerLow = Color(0xFF1B1B23),
    surfaceContainer = Color(0xFF1F1F28),
    surfaceContainerHigh = Color(0xFF2A2933),
    surfaceContainerHighest = Color(0xFF35343F),
)

fun ColorScheme.toAmoledBlack(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0A0A0E),
    surfaceContainer = Color(0xFF111116),
    surfaceContainerHigh = Color(0xFF18181F),
    surfaceContainerHighest = Color(0xFF21212B),
)

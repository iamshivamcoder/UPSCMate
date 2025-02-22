package com.example.upscmate.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Base Colors with psychological meaning
val psych_deep_blue = Color(0xFF1976D2) // Trust, Professionalism
val psych_sage_green = Color(0xFF4CAF50) // Growth, Success
val psych_royal_purple = Color(0xFF673AB7) // Wisdom, Quality
val psych_warm_orange = Color(0xFFF57C00) // Energy, Creativity
val psych_focus_red = Color(0xFFD32F2F) // Important, Alert

// Light Theme Colors
val md_theme_light_primary = psych_deep_blue
val md_theme_light_onPrimary = Color.White
val md_theme_light_primaryContainer = Color(0xFFBBDEFB)
val md_theme_light_onPrimaryContainer = psych_deep_blue
val md_theme_light_secondary = psych_sage_green
val md_theme_light_onSecondary = Color.White
val md_theme_light_secondaryContainer = Color(0xFFC8E6C9)
val md_theme_light_onSecondaryContainer = Color(0xFF1B5E20)
val md_theme_light_tertiary = psych_warm_orange
val md_theme_light_onTertiary = Color.White
val md_theme_light_tertiaryContainer = Color(0xFFFFE0B2)
val md_theme_light_onTertiaryContainer = Color(0xFFE65100)
val md_theme_light_error = psych_focus_red
val md_theme_light_onError = Color.White
val md_theme_light_errorContainer = Color(0xFFFFEBEE)
val md_theme_light_onErrorContainer = Color(0xFFB71C1C)
val md_theme_light_background = Color(0xFFFAFAFA)
val md_theme_light_onBackground = Color(0xFF1A1C1E)
val md_theme_light_surface = Color(0xFFFFFBFE)
val md_theme_light_onSurface = Color(0xFF1A1C1E)

// Dark Theme Colors
val md_theme_dark_primary = psych_deep_blue
val md_theme_dark_onPrimary = Color(0xFF1A1C1E)
val md_theme_dark_primaryContainer = Color(0xFF1565C0)
val md_theme_dark_onPrimaryContainer = psych_deep_blue
val md_theme_dark_secondary = psych_sage_green
val md_theme_dark_onSecondary = Color(0xFF1A1C1E)
val md_theme_dark_secondaryContainer = Color(0xFF2E7D32)
val md_theme_dark_onSecondaryContainer = psych_sage_green
val md_theme_dark_tertiary = psych_warm_orange
val md_theme_dark_onTertiary = Color(0xFF1A1C1E)
val md_theme_dark_tertiaryContainer = Color(0xFFE65100)
val md_theme_dark_onTertiaryContainer = psych_warm_orange
val md_theme_dark_error = psych_focus_red
val md_theme_dark_onError = Color(0xFF1A1C1E)
val md_theme_dark_errorContainer = Color(0xFFB71C1C)
val md_theme_dark_onErrorContainer = psych_focus_red
val md_theme_dark_background = Color(0xFF1A1C1E)
val md_theme_dark_onBackground = Color(0xFFE3E2E6)
val md_theme_dark_surface = Color(0xFF1A1C1E)
val md_theme_dark_onSurface = Color(0xFFE3E2E6)

// Define color schemes
val LightColors = lightColorScheme(
    primary = md_theme_light_primary,
    onPrimary = md_theme_light_onPrimary,
    primaryContainer = md_theme_light_primaryContainer,
    onPrimaryContainer = md_theme_light_onPrimaryContainer,
    secondary = md_theme_light_secondary,
    onSecondary = md_theme_light_onSecondary,
    secondaryContainer = md_theme_light_secondaryContainer,
    onSecondaryContainer = md_theme_light_onSecondaryContainer,
    tertiary = md_theme_light_tertiary,
    onTertiary = md_theme_light_onTertiary,
    tertiaryContainer = md_theme_light_tertiaryContainer,
    onTertiaryContainer = md_theme_light_onTertiaryContainer,
    error = md_theme_light_error,
    onError = md_theme_light_onError,
    errorContainer = md_theme_light_errorContainer,
    onErrorContainer = md_theme_light_onErrorContainer,
    background = md_theme_light_background,
    onBackground = md_theme_light_onBackground,
    surface = md_theme_light_surface,
    onSurface = md_theme_light_onSurface
)

val DarkColors = darkColorScheme(
    primary = md_theme_dark_primary,
    onPrimary = md_theme_dark_onPrimary,
    primaryContainer = md_theme_dark_primaryContainer,
    onPrimaryContainer = md_theme_dark_onPrimaryContainer,
    secondary = md_theme_dark_secondary,
    onSecondary = md_theme_dark_onSecondary,
    secondaryContainer = md_theme_dark_secondaryContainer,
    onSecondaryContainer = md_theme_dark_onSecondaryContainer,
    tertiary = md_theme_dark_tertiary,
    onTertiary = md_theme_dark_onTertiary,
    tertiaryContainer = md_theme_dark_tertiaryContainer,
    onTertiaryContainer = md_theme_dark_onTertiaryContainer,
    error = md_theme_dark_error,
    onError = md_theme_dark_onError,
    errorContainer = md_theme_dark_errorContainer,
    onErrorContainer = md_theme_dark_onErrorContainer,
    background = md_theme_dark_background,
    onBackground = md_theme_dark_onBackground,
    surface = md_theme_dark_surface,
    onSurface = md_theme_dark_onSurface
)

// Psychological Function Colors
val color_focus = psych_deep_blue
val color_memory = psych_warm_orange
val color_analysis = psych_royal_purple
val color_growth = psych_sage_green
val color_important = psych_focus_red
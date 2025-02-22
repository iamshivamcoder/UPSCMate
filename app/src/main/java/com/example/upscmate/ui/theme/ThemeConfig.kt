package com.example.upscmate.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// Psychological color utilities
object PsychColors {
    // Focus-related colors
    val studyPrimary = md_theme_light_primary
    val memoryHighlight = md_theme_light_tertiary
    val analysisAccent = psych_royal_purple
    
    // Progress and growth
    val progressIndicator = md_theme_light_secondary
    val motivationalElement = md_theme_light_tertiary
    val importantHighlight = md_theme_light_error
    
    // Surface colors for different cognitive loads
    fun getSurfaceColor(elevation: Int): Color {
        return when (elevation) {
            0 -> md_theme_light_surface
            1 -> Color(0xFFF8F9FA) // Slight elevation for cards
            2 -> Color(0xFFF1F3F4) // Medium elevation for interactive elements
            else -> Color(0xFFE8EAF6) // Higher elevation for important UI elements
        }
    }
}

enum class ThemeType {
    LIGHT, DARK, SYSTEM
}

enum class ColorScheme {
    DEFAULT, BLUE, GREEN;

    fun getPrimaryColor(): Color = when (this) {
        DEFAULT -> PsychColors.studyPrimary
        BLUE -> PsychColors.studyPrimary
        GREEN -> PsychColors.progressIndicator
    }
}

object ThemeConfig {
    var currentTheme by mutableStateOf(ThemeType.SYSTEM)
    var currentColorScheme by mutableStateOf(ColorScheme.DEFAULT)
    var isEyeComfortMode by mutableStateOf(false)
} 
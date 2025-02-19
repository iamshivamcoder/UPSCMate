package com.example.upscmate.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

enum class ThemeType {
    LIGHT, DARK, SYSTEM
}

enum class ColorScheme {
    DEFAULT, BLUE, GREEN;

    fun getPrimaryColor(): Color = when (this) {
        DEFAULT -> md_theme_light_primary
        BLUE -> upscmate_focus_color
        GREEN -> upscmate_study_color
    }
}

object ThemeConfig {
    var currentTheme by mutableStateOf(ThemeType.SYSTEM)
    var currentColorScheme by mutableStateOf(ColorScheme.DEFAULT)
    var isEyeComfortMode by mutableStateOf(false)
} 
package com.example.upscmate.utils

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object ThemeConfig {
    var currentTheme by mutableStateOf(ThemeType.SYSTEM)
    var isEyeComfortMode by mutableStateOf(false)
}

enum class ThemeType {
    LIGHT,
    DARK,
    SYSTEM
} 
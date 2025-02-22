package com.example.upscmate.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

class ThemeState {
    var isDarkMode by mutableStateOf(false)
        private set

    fun toggleTheme() {
        isDarkMode = !isDarkMode
    }
}

val LocalThemeState = staticCompositionLocalOf { ThemeState() }

// companion object is removed as it's not needed with the new implementation
// class ThemeState {
//     companion object {
//         val isDarkTheme: Any = TODO()
//     }
// }
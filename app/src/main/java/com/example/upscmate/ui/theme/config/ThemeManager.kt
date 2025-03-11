package com.example.upscmate.ui.theme.config

import android.content.Context
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.preferences.ThemePreferencesStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.upscmate.ui.theme.color.ColorPalette

enum class ThemeType {
    LIGHT, DARK, SYSTEM
}

enum class ThemeMode {
    DEFAULT, HIGH_CONTRAST, OLED
}

enum class EyeComfortLevel {
    OFF, LOW, MEDIUM, HIGH
}

/**
 * Configuration data class holding all theme-related settings
 */
@Stable
data class ThemeConfig(
    val themeType: ThemeType = ThemeType.SYSTEM,
    val themeMode: ThemeMode = ThemeMode.DEFAULT,
    val eyeComfortLevel: EyeComfortLevel = EyeComfortLevel.OFF,
    val isDynamicColorEnabled: Boolean = false,
    val isAmoledOptimized: Boolean = false
)

/**
 * ViewModel managing theme configuration state
 */
class ThemeManager : ViewModel() {
    companion object {
        @Volatile private var instance: ThemeManager? = null

        fun getInstance(context: Context): ThemeManager {
            return instance ?: synchronized(this) {
                instance ?: ThemeManager().also { 
                    instance = it
                    it.initialize(context)
                }
            }
        }
    }

    private val _themeConfig = MutableStateFlow(ThemeConfig())
    val themeConfig: StateFlow<ThemeConfig> = _themeConfig.asStateFlow()

    private var _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _currentTheme = MutableStateFlow(ThemeType.SYSTEM)
    val currentTheme: StateFlow<ThemeType> = _currentTheme.asStateFlow()
    
    private lateinit var themePrefs: ThemePreferencesStore

    fun updateThemeType(type: ThemeType) {
        viewModelScope.launch {
            themePrefs.updateThemeType(type)
            _themeConfig.update { it.copy(themeType = type) }
            _currentTheme.value = type
        }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            themePrefs.updateThemeMode(mode)
            _themeConfig.update { it.copy(themeMode = mode) }
        }
    }

    fun updateEyeComfortLevel(level: EyeComfortLevel) {
        viewModelScope.launch {
            themePrefs.updateEyeComfortLevel(level)
            _themeConfig.update { it.copy(eyeComfortLevel = level) }
        }
    }

    fun toggleDynamicColor() {
        viewModelScope.launch {
            val newValue = !_themeConfig.value.isDynamicColorEnabled
            themePrefs.updateDynamicColorEnabled(newValue)
            _themeConfig.update { it.copy(isDynamicColorEnabled = newValue) }
        }
    }

    fun toggleAmoledOptimization() {
        viewModelScope.launch {
            val newValue = !_themeConfig.value.isAmoledOptimized
            themePrefs.updateAmoledOptimized(newValue)
            _themeConfig.update { it.copy(isAmoledOptimized = newValue) }
        }
    }

    private fun initialize(context: Context) {
        if (!::themePrefs.isInitialized) {
            themePrefs = ThemePreferencesStore(context)

            viewModelScope.launch {
                themePrefs.themeType.collect { type ->
                    _themeConfig.update { it.copy(themeType = type) }
                }
            }

            viewModelScope.launch {
                themePrefs.themeMode.collect { mode ->
                    _themeConfig.update { it.copy(themeMode = mode) }
                }
            }

            viewModelScope.launch {
                themePrefs.eyeComfortLevel.collect { level ->
                    _themeConfig.update { it.copy(eyeComfortLevel = level) }
                }
            }

            viewModelScope.launch {
                themePrefs.isDynamicColorEnabled.collect { enabled ->
                    _themeConfig.update { it.copy(isDynamicColorEnabled = enabled) }
                }
            }

            viewModelScope.launch {
                themePrefs.isAmoledOptimized.collect { enabled ->
                    _themeConfig.update { it.copy(isAmoledOptimized = enabled) }
                }
            }
        }
    }

    fun getCurrentTheme(): ThemeType {
        return _currentTheme.value
    }

    fun setTheme(theme: ThemeType) {
        _currentTheme.value = theme
    }
    
    /**
     * Apply eye comfort filter based on the current level
     */
    fun applyEyeComfortFilter(baseColor: Color): Color {
        return when (_themeConfig.value.eyeComfortLevel) {
            EyeComfortLevel.OFF -> baseColor
            EyeComfortLevel.LOW -> baseColor.adjustForEyeComfort(0.1f)
            EyeComfortLevel.MEDIUM -> baseColor.adjustForEyeComfort(0.2f)
            EyeComfortLevel.HIGH -> baseColor.adjustForEyeComfort(0.3f)
        }
    }

    /**
     * Helper function to apply warm filter for eye comfort
     */
    private fun Color.adjustForEyeComfort(intensity: Float): Color {
        val warmFilter = if (_isDarkTheme.value) {
            ColorPalette.NightFilter
        } else {
            ColorPalette.WarmFilter
        }
        return warmFilter.copy(alpha = intensity).compositeOver(this)
    }
}
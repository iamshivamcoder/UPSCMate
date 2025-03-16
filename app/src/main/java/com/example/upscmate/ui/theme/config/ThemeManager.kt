package com.example.upscmate.ui.theme.config

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.preferences.ThemePreferencesStore
import com.example.upscmate.ui.theme.color.ColorPalette
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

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
 * Optimized to reduce redundancy and improve reliability
 */
@HiltViewModel
class ThemeManager @Inject constructor(
    private val themePrefs: ThemePreferencesStore,
    private val context: Context
) : ViewModel() {

    private val _themeConfig = MutableStateFlow(ThemeConfig())
    val themeConfig: StateFlow<ThemeConfig> = _themeConfig.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _currentTheme = MutableStateFlow(themePrefs.getCurrentThemeType())
    val currentTheme: StateFlow<ThemeType> = _currentTheme.asStateFlow()

    init {
        initializeThemePreferences()
    }

    private fun initializeThemePreferences() {
        // Set initial dark mode based on cached value
        updateDarkThemeState(_currentTheme.value)

        // Observe theme preferences
        viewModelScope.launch {
            themePrefs.themeType
                .catch { e -> 
                    Timber.e(e, "Error collecting theme type preference")
                    // Use system theme as default in case of errors
                    _themeConfig.update { it.copy(themeType = ThemeType.SYSTEM) }
                    _currentTheme.value = ThemeType.SYSTEM
                    updateDarkThemeState(ThemeType.SYSTEM)
                }
                .collect { type ->
                    Timber.d("Theme type updated: $type")
                    _themeConfig.update { it.copy(themeType = type) }
                    _currentTheme.value = type
                    updateDarkThemeState(type)
                }
        }

        viewModelScope.launch {
            themePrefs.themeMode
                .catch { e -> 
                    Timber.e(e, "Error collecting theme mode preference")
                    _themeConfig.update { it.copy(themeMode = ThemeMode.DEFAULT) }
                }
                .collect { mode ->
                    Timber.d("Theme mode updated: $mode")
                    _themeConfig.update { it.copy(themeMode = mode) }
                }
        }

        viewModelScope.launch {
            themePrefs.eyeComfortLevel
                .catch { e -> 
                    Timber.e(e, "Error collecting eye comfort level preference")
                    _themeConfig.update { it.copy(eyeComfortLevel = EyeComfortLevel.OFF) }
                }
                .collect { level ->
                    Timber.d("Eye comfort level updated: $level")
                    _themeConfig.update { it.copy(eyeComfortLevel = level) }
                }
        }

        viewModelScope.launch {
            themePrefs.isDynamicColorEnabled
                .catch { e -> 
                    Timber.e(e, "Error collecting dynamic color preference")
                    _themeConfig.update { it.copy(isDynamicColorEnabled = false) }
                }
                .collect { enabled ->
                    Timber.d("Dynamic color preference updated: $enabled")
                    _themeConfig.update { it.copy(isDynamicColorEnabled = enabled) }
                }
        }

        viewModelScope.launch {
            themePrefs.isAmoledOptimized
                .catch { e -> 
                    Timber.e(e, "Error collecting AMOLED optimization preference")
                    _themeConfig.update { it.copy(isAmoledOptimized = false) }
                }
                .collect { enabled ->
                    Timber.d("AMOLED optimization preference updated: $enabled")
                    _themeConfig.update { it.copy(isAmoledOptimized = enabled) }
                }
        }
    }

    /**
     * Update theme type in both ThemeManager and ThemePreferencesStore
     * ThemePreferencesStore will sync with UserPreferencesRepository
     */
    fun updateThemeType(type: ThemeType) {
        viewModelScope.launch {
            try {
                Timber.d("Updating theme type to $type")
                // Update datastore which will notify all collectors
                themePrefs.updateThemeType(type)
                
                // We already update these in the collectors above, but we update
                // them here too for immediate UI feedback before the flow emits
                _themeConfig.update { it.copy(themeType = type) }
                _currentTheme.value = type
                updateDarkThemeState(type)
            } catch (e: Exception) {
                Timber.e(e, "Failed to update theme type")
            }
        }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            try {
                themePrefs.updateThemeMode(mode)
                // Immediate UI feedback
                _themeConfig.update { it.copy(themeMode = mode) }
            } catch (e: Exception) {
                Timber.e(e, "Failed to update theme mode")
            }
        }
    }

    fun updateEyeComfortLevel(level: EyeComfortLevel) {
        viewModelScope.launch {
            try {
                themePrefs.updateEyeComfortLevel(level)
                // Immediate UI feedback
                _themeConfig.update { it.copy(eyeComfortLevel = level) }
            } catch (e: Exception) {
                Timber.e(e, "Failed to update eye comfort level")
            }
        }
    }

    fun toggleDynamicColor() {
        viewModelScope.launch {
            try {
                val newValue = !_themeConfig.value.isDynamicColorEnabled
                themePrefs.updateDynamicColorEnabled(newValue)
                // Immediate UI feedback
                _themeConfig.update { it.copy(isDynamicColorEnabled = newValue) }
            } catch (e: Exception) {
                Timber.e(e, "Failed to toggle dynamic color")
            }
        }
    }

    fun toggleAmoledOptimization() {
        viewModelScope.launch {
            try {
                val newValue = !_themeConfig.value.isAmoledOptimized
                themePrefs.updateAmoledOptimized(newValue)
                // Immediate UI feedback
                _themeConfig.update { it.copy(isAmoledOptimized = newValue) }
            } catch (e: Exception) {
                Timber.e(e, "Failed to toggle AMOLED optimization")
            }
        }
    }

    private fun updateDarkThemeState(themeType: ThemeType) {
        _isDarkTheme.value = when (themeType) {
            ThemeType.DARK -> true
            ThemeType.LIGHT -> false
            ThemeType.SYSTEM -> {
                // Use context to determine system dark mode
                try {
                    context.resources.configuration.uiMode and 
                    android.content.res.Configuration.UI_MODE_NIGHT_MASK == 
                    android.content.res.Configuration.UI_MODE_NIGHT_YES
                } catch (e: Exception) {
                    Timber.e(e, "Failed to detect system dark mode, defaulting to light mode")
                    false
                }
            }
        }
        Timber.d("Dark theme updated: ${_isDarkTheme.value}")
    }

    fun getCurrentTheme(): ThemeType {
        return _currentTheme.value
    }

    fun setTheme(theme: ThemeType) {
        updateThemeType(theme)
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
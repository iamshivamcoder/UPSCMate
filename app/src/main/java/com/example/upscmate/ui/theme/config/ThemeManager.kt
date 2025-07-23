package com.example.upscmate.ui.theme.config
import com.example.upscmate.data.preferences.ThemePreferencesStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

data class ThemeConfig(
    val themeType: ThemeType = ThemeType.SYSTEM,
    val themeMode: ThemeMode = ThemeMode.DEFAULT,
    val dynamicColorEnabled: Boolean = false,
    val amoledOptimized: Boolean = false
)

enum class ThemeType {
    SYSTEM, LIGHT, DARK
}

enum class ThemeMode {
    DEFAULT, AMOLED_OPTIMIZED
}

@Singleton
class ThemeManager @Inject constructor(
    private val themePrefs: ThemePreferencesStore
) {

    private val _themeConfig = MutableStateFlow(ThemeConfig())
    val themeConfig: StateFlow<ThemeConfig> = _themeConfig.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme

    init {
        observeThemePreferences()
    }

    private fun observeThemePreferences() {
        // Observe theme type
        themePrefs.themeType.onEach { type ->
            _themeConfig.update { it.copy(themeType = type) }
            updateDarkThemeStatus(type, _themeConfig.value.themeMode)
        }.launchIn(CoroutineScope(Dispatchers.Main + SupervisorJob()))

        // Observe theme mode
        themePrefs.themeMode.onEach { mode ->
            _themeConfig.update { it.copy(themeMode = mode) }
            updateDarkThemeStatus(_themeConfig.value.themeType, mode)
        }.launchIn(CoroutineScope(Dispatchers.Main + SupervisorJob()))

        // Observe dynamic color
        themePrefs.isDynamicColorEnabled.onEach { enabled ->
            _themeConfig.update { it.copy(dynamicColorEnabled = enabled) }
        }.launchIn(CoroutineScope(Dispatchers.Main + SupervisorJob()))

        // Observe AMOLED optimized
        themePrefs.isAmoledOptimized.onEach { enabled ->
            _themeConfig.update { it.copy(amoledOptimized = enabled) }
        }.launchIn(CoroutineScope(Dispatchers.Main + SupervisorJob()))
    }

    private fun updateDarkThemeStatus(themeType: ThemeType, themeMode: ThemeMode) {
        val isSystemDark = false // Placeholder, as isSystemInDarkTheme is removed

        val newDarkTheme = when (themeType) {
            ThemeType.SYSTEM -> isSystemDark
            ThemeType.LIGHT -> false
            ThemeType.DARK -> true
        }
        _isDarkTheme.value = newDarkTheme
    }

    suspend fun updateThemeType(type: ThemeType) {
        themePrefs.updateThemeType(type)
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        themePrefs.updateThemeMode(mode)
    }

    suspend fun updateDynamicColorEnabled(enabled: Boolean) {
        themePrefs.updateDynamicColorEnabled(enabled)
    }

    suspend fun updateAmoledOptimized(enabled: Boolean) {
        themePrefs.updateAmoledOptimized(enabled)
    }
}
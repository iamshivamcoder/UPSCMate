package com.example.upscmate.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.upscmate.data.repository.profile.UserPreferencesRepository
import com.example.upscmate.ui.theme.config.EyeComfortLevel
import com.example.upscmate.ui.theme.config.ThemeMode
import com.example.upscmate.ui.theme.config.ThemeType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "theme_preferences")

/**
 * DataStore wrapper for managing theme-related preferences
 * Optimized to work with UserPreferencesRepository and sync preferences
 */
@Singleton
class ThemePreferencesStore @Inject constructor(
    private val context: Context,
    private val userPrefsRepository: UserPreferencesRepository? = null
) {
    private val storeScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    companion object {
        // Preference Keys
        private val THEME_TYPE = stringPreferencesKey("theme_type")
        private val THEME_MODE = stringPreferencesKey("theme_mode")
        private val EYE_COMFORT_LEVEL = stringPreferencesKey("eye_comfort_level")
        private val DYNAMIC_COLOR_ENABLED = booleanPreferencesKey("dynamic_color_enabled")
        private val AMOLED_OPTIMIZED = booleanPreferencesKey("amoled_optimized")
    }

    // Cache for faster access
    private val _themeTypeCache = context.themeDataStore.data
        .catch { e -> 
            Timber.e(e, "Error reading theme type from DataStore")
            emit(emptyPreferences())
        }
        .map { preferences ->
            parseThemeType(preferences[THEME_TYPE])
        }
        .stateIn(
            scope = storeScope,
            started = SharingStarted.Eagerly,
            initialValue = ThemeType.SYSTEM
        )

    val themeType: Flow<ThemeType> = context.themeDataStore.data
        .catch { e -> 
            Timber.e(e, "Error reading theme type from DataStore")
            emit(emptyPreferences())
        }
        .map { preferences ->
            parseThemeType(preferences[THEME_TYPE])
        }

    val themeMode: Flow<ThemeMode> = context.themeDataStore.data
        .catch { e -> 
            Timber.e(e, "Error reading theme mode from DataStore")
            emit(emptyPreferences())
        }
        .map { preferences ->
            parseThemeMode(preferences[THEME_MODE])
        }

    val eyeComfortLevel: Flow<EyeComfortLevel> = context.themeDataStore.data
        .catch { e -> 
            Timber.e(e, "Error reading eye comfort level from DataStore")
            emit(emptyPreferences())
        }
        .map { preferences ->
            parseEyeComfortLevel(preferences[EYE_COMFORT_LEVEL])
        }

    val isDynamicColorEnabled: Flow<Boolean> = context.themeDataStore.data
        .catch { e -> 
            Timber.e(e, "Error reading dynamic color preference from DataStore")
            emit(emptyPreferences())
        }
        .map { preferences ->
            preferences[DYNAMIC_COLOR_ENABLED] ?: false
        }

    val isAmoledOptimized: Flow<Boolean> = context.themeDataStore.data
        .catch { e -> 
            Timber.e(e, "Error reading AMOLED optimization preference from DataStore")
            emit(emptyPreferences())
        }
        .map { preferences ->
            preferences[AMOLED_OPTIMIZED] ?: false
        }

    // Parse preferences with error handling
    private fun parseThemeType(value: String?): ThemeType {
        return try {
            value?.let { ThemeType.valueOf(it) } ?: ThemeType.SYSTEM
        } catch (e: Exception) {
            Timber.e(e, "Invalid theme type value: $value")
            ThemeType.SYSTEM
        }
    }
    
    private fun parseThemeMode(value: String?): ThemeMode {
        return try {
            value?.let { ThemeMode.valueOf(it) } ?: ThemeMode.DEFAULT
        } catch (e: Exception) {
            Timber.e(e, "Invalid theme mode value: $value")
            ThemeMode.DEFAULT
        }
    }
    
    private fun parseEyeComfortLevel(value: String?): EyeComfortLevel {
        return try {
            value?.let { EyeComfortLevel.valueOf(it) } ?: EyeComfortLevel.OFF
        } catch (e: Exception) {
            Timber.e(e, "Invalid eye comfort level value: $value")
            EyeComfortLevel.OFF
        }
    }

    suspend fun updateThemeType(type: ThemeType) {
        try {
            Timber.d("Updating theme type to: $type")
            context.themeDataStore.edit { preferences ->
                preferences[THEME_TYPE] = type.name
            }
            
            // Sync with UserPreferencesRepository if available
            userPrefsRepository?.let {
                storeScope.launch {
                    try {
                        val themeString = when (type) {
                            ThemeType.LIGHT -> "light"
                            ThemeType.DARK -> "dark"
                            ThemeType.SYSTEM -> "system"
                        }
                        it.setThemePreference(type)
                    } catch (e: Exception) {
                        Timber.e(e, "Failed to sync theme preference with UserPreferencesRepository")
                    }
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to update theme type in DataStore")
        }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        try {
            context.themeDataStore.edit { preferences ->
                preferences[THEME_MODE] = mode.name
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to update theme mode in DataStore")
        }
    }

    suspend fun updateEyeComfortLevel(level: EyeComfortLevel) {
        try {
            context.themeDataStore.edit { preferences ->
                preferences[EYE_COMFORT_LEVEL] = level.name
            }
            
            // Sync with UserPreferencesRepository if available
            userPrefsRepository?.let {
                storeScope.launch {
                    try {
                        it.setEyeComfortMode(level != EyeComfortLevel.OFF)
                    } catch (e: Exception) {
                        Timber.e(e, "Failed to sync eye comfort preference with UserPreferencesRepository")
                    }
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to update eye comfort level in DataStore")
        }
    }

    suspend fun updateDynamicColorEnabled(enabled: Boolean) {
        try {
            context.themeDataStore.edit { preferences ->
                preferences[DYNAMIC_COLOR_ENABLED] = enabled
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to update dynamic color setting in DataStore")
        }
    }

    suspend fun updateAmoledOptimized(enabled: Boolean) {
        try {
            context.themeDataStore.edit { preferences ->
                preferences[AMOLED_OPTIMIZED] = enabled
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to update AMOLED optimization setting in DataStore")
        }
    }
    
    // Get current cached theme type (for synchronous access)
    fun getCurrentThemeType(): ThemeType = _themeTypeCache.value
}
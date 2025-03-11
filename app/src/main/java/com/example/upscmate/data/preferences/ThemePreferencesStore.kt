package com.example.upscmate.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.upscmate.ui.theme.config.EyeComfortLevel
import com.example.upscmate.ui.theme.config.ThemeMode
import com.example.upscmate.ui.theme.config.ThemeType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "theme_preferences")

/**
 * DataStore wrapper for managing theme-related preferences
 */
class ThemePreferencesStore(private val context: Context) {

    companion object {
        // Preference Keys
        private val THEME_TYPE = stringPreferencesKey("theme_type")
        private val THEME_MODE = stringPreferencesKey("theme_mode")
        private val EYE_COMFORT_LEVEL = stringPreferencesKey("eye_comfort_level")
        private val DYNAMIC_COLOR_ENABLED = booleanPreferencesKey("dynamic_color_enabled")
        private val AMOLED_OPTIMIZED = booleanPreferencesKey("amoled_optimized")
    }

    val themeType: Flow<ThemeType> = context.themeDataStore.data.map { preferences ->
        ThemeType.valueOf(
            preferences[THEME_TYPE] ?: ThemeType.SYSTEM.name
        )
    }

    val themeMode: Flow<ThemeMode> = context.themeDataStore.data.map { preferences ->
        ThemeMode.valueOf(
            preferences[THEME_MODE] ?: ThemeMode.DEFAULT.name
        )
    }

    val eyeComfortLevel: Flow<EyeComfortLevel> = context.themeDataStore.data.map { preferences ->
        EyeComfortLevel.valueOf(
            preferences[EYE_COMFORT_LEVEL] ?: EyeComfortLevel.OFF.name
        )
    }

    val isDynamicColorEnabled: Flow<Boolean> = context.themeDataStore.data.map { preferences ->
        preferences[DYNAMIC_COLOR_ENABLED] ?: false
    }

    val isAmoledOptimized: Flow<Boolean> = context.themeDataStore.data.map { preferences ->
        preferences[AMOLED_OPTIMIZED] ?: false
    }

    suspend fun updateThemeType(type: ThemeType) {
        context.themeDataStore.edit { preferences ->
            preferences[THEME_TYPE] = type.name
        }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.themeDataStore.edit { preferences ->
            preferences[THEME_MODE] = mode.name
        }
    }

    suspend fun updateEyeComfortLevel(level: EyeComfortLevel) {
        context.themeDataStore.edit { preferences ->
            preferences[EYE_COMFORT_LEVEL] = level.name
        }
    }

    suspend fun updateDynamicColorEnabled(enabled: Boolean) {
        context.themeDataStore.edit { preferences ->
            preferences[DYNAMIC_COLOR_ENABLED] = enabled
        }
    }

    suspend fun updateAmoledOptimized(enabled: Boolean) {
        context.themeDataStore.edit { preferences ->
            preferences[AMOLED_OPTIMIZED] = enabled
        }
    }
}
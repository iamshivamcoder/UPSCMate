package com.example.upscmate.data.repository.profile

import android.content.SharedPreferences
import androidx.annotation.VisibleForTesting
import com.example.upscmate.data.database.dao.profile.UserPreferencesDao
import com.example.upscmate.data.database.entity.profile.UserPreferencesEntity
import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.ui.theme.config.ThemeType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class UserPreferencesRepository @Inject constructor(
    private val userPreferencesDao: UserPreferencesDao,
    private val profileRepository: ProfileRepository,
    @Named("appPrefs") private val sharedPreferences: SharedPreferences
) {
    companion object {
        // Categories
        const val CATEGORY_APP = "app"
        const val CATEGORY_STUDY = "study"
        const val CATEGORY_UI = "ui"
        
        // Keys
        const val KEY_THEME = "theme"
        const val KEY_LANGUAGE = "language" 
        const val KEY_EYE_COMFORT = "eye_comfort"
        const val KEY_EXAM_TARGET = "exam_target"
        const val KEY_OPTIONAL_SUBJECT = "optional_subject"
        const val KEY_INITIALIZATION = "initialization_complete"
        
        // Default values
        const val DEFAULT_USER_ID = "current_user"
        const val DEFAULT_THEME = "system"
        const val DEFAULT_LANGUAGE = "English"
        const val DEFAULT_EYE_COMFORT = "false"
        const val DEFAULT_EXAM_TARGET = "UPSC CSE 2026"
        const val DEFAULT_OPTIONAL_SUBJECT = "Not Selected"
    }
    
    init {
        // Check if app has been initialized before
        val isInitialized = sharedPreferences.getBoolean(KEY_INITIALIZATION, false)
        if (!isInitialized) {
            try {
                runBlocking {
                    initializeDefaultValues()
                }
            } catch (e: Exception) {
                android.util.Log.e("PrefsRepository", "Failed to initialize default values", e)
                
                // Store preferences in SharedPreferences as fallback
                with(sharedPreferences.edit()) {
                    putString("ui_theme", DEFAULT_THEME)
                    putString("ui_eye_comfort", DEFAULT_EYE_COMFORT)
                    putString("app_language", DEFAULT_LANGUAGE)
                    putString("study_exam_target", DEFAULT_EXAM_TARGET)
                    putString("study_optional_subject", DEFAULT_OPTIONAL_SUBJECT)
                    putBoolean(KEY_INITIALIZATION, true)
                    apply()
                }
            }
        }
    }

    @VisibleForTesting
    suspend fun initializeDefaultValues() {
        withContext(Dispatchers.IO) {
            try {
                // First, ensure a default user profile exists
                profileRepository.createOrUpdateProfile(
                    UserProfileEntity(
                        userId = DEFAULT_USER_ID,
                        name = "Default User",
                        email = "default@upscmate.app",
                        photoUrl = null
                    )
                )
                
                setPreference(category = CATEGORY_UI, key = KEY_THEME, value = DEFAULT_THEME)
                setPreference(category = CATEGORY_UI, key = KEY_EYE_COMFORT, value = DEFAULT_EYE_COMFORT)
                setPreference(category = CATEGORY_APP, key = KEY_LANGUAGE, value = DEFAULT_LANGUAGE)
                setPreference(category = CATEGORY_STUDY, key = KEY_EXAM_TARGET, value = DEFAULT_EXAM_TARGET)
                setPreference(category = CATEGORY_STUDY, key = KEY_OPTIONAL_SUBJECT, value = DEFAULT_OPTIONAL_SUBJECT)
                
                // Mark initialization as complete
                sharedPreferences.edit().putBoolean(KEY_INITIALIZATION, true).apply()
            } catch (e: Exception) {
                // Log error but don't throw - we'll retry on next app launch
                android.util.Log.e("PrefsRepository", "Failed to initialize default values", e)
            }
        }
    }
    
    // SharedPreferences for fast access to frequently used settings
    private fun saveToPrefs(key: String, value: String) {
        sharedPreferences.edit().putString(key, value).apply()
    }
    
    private fun getFromPrefs(key: String, defaultValue: String): String {
        return sharedPreferences.getString(key, defaultValue) ?: defaultValue
    }
    
    // Database operations for persistent storage
    suspend fun setPreference(
        userId: String = DEFAULT_USER_ID,
        category: String,
        key: String,
        value: String
    ) = withContext(Dispatchers.IO) {
        try {
            userPreferencesDao.setPreference(userId, category, key, value)
            
            // Also cache in SharedPreferences for faster access
            val prefKey = "${category}_${key}"
            saveToPrefs(prefKey, value)
        } catch (e: Exception) {
            android.util.Log.e("PrefsRepository", "Error saving preference to database, falling back to SharedPrefs", e)
            
            // Fallback to SharedPreferences only
            val prefKey = "${category}_${key}"
            saveToPrefs(prefKey, value)
        }
    }
    
    suspend fun getPreference(
        userId: String = DEFAULT_USER_ID,
        category: String,
        key: String,
        defaultValue: String
    ): String = withContext(Dispatchers.IO) {
        try {
            // Always get from database first to ensure latest value
            val preference = userPreferencesDao.getPreference(userId, category, key)
            val result = preference?.value ?: run {
                // If no value in database, check SharedPreferences
                val prefKey = "${category}_${key}"
                val fromPrefs = getFromPrefs(prefKey, "")
                
                if (fromPrefs.isNotEmpty()) {
                    // If found in prefs but not in DB, sync back to DB
                    setPreference(userId, category, key, fromPrefs)
                    fromPrefs
                } else {
                    // If not found anywhere, use default and save it
                    setPreference(userId, category, key, defaultValue)
                    defaultValue
                }
            }
            
            // Update cache in SharedPreferences
            val prefKey = "${category}_${key}"
            saveToPrefs(prefKey, result)
            
            result
        } catch (e: Exception) {
            android.util.Log.e("PrefsRepository", "Error getting preference from database, falling back to SharedPrefs", e)
            
            // Fallback to SharedPreferences only
            val prefKey = "${category}_${key}"
            getFromPrefs(prefKey, defaultValue)
        }
    }
    
    fun getUserPreferences(userId: String = DEFAULT_USER_ID): Flow<List<UserPreferencesEntity>> {
        return userPreferencesDao.getUserPreferences(userId)
    }
    
    fun getPreferencesByCategory(
        userId: String = DEFAULT_USER_ID,
        category: String
    ): Flow<Map<String, String>> {
        return userPreferencesDao.getPreferencesByCategory(userId, category)
            .map { preferences ->
                preferences.associate { it.key to it.value }
            }
    }
    
    // Specific preference getters and setters
    
    suspend fun getThemePreference(): ThemeType {
        val themeString = getPreference(
            category = CATEGORY_UI,
            key = KEY_THEME,
            defaultValue = DEFAULT_THEME
        )
        
        return when (themeString.lowercase()) {
            "light" -> ThemeType.LIGHT
            "dark" -> ThemeType.DARK
            else -> ThemeType.SYSTEM
        }
    }
    
    suspend fun setThemePreference(theme: ThemeType) {
        val themeString = when (theme) {
            ThemeType.LIGHT -> "light"
            ThemeType.DARK -> "dark"
            ThemeType.SYSTEM -> "system"
        }
        
        setPreference(
            category = CATEGORY_UI,
            key = KEY_THEME,
            value = themeString
        )
    }
    
    suspend fun getEyeComfortMode(): Boolean {
        val value = getPreference(
            category = CATEGORY_UI,
            key = KEY_EYE_COMFORT,
            defaultValue = DEFAULT_EYE_COMFORT
        )
        
        return value.toBoolean()
    }
    
    suspend fun setEyeComfortMode(enabled: Boolean) {
        setPreference(
            category = CATEGORY_UI,
            key = KEY_EYE_COMFORT,
            value = enabled.toString()
        )
    }
    
    suspend fun getLanguage(): String {
        return getPreference(
            category = CATEGORY_APP,
            key = KEY_LANGUAGE,
            defaultValue = DEFAULT_LANGUAGE
        )
    }
    
    suspend fun setLanguage(language: String) {
        setPreference(
            category = CATEGORY_APP,
            key = KEY_LANGUAGE,
            value = language
        )
    }
    
    suspend fun getExamTarget(): String {
        return getPreference(
            category = CATEGORY_STUDY,
            key = KEY_EXAM_TARGET,
            defaultValue = DEFAULT_EXAM_TARGET
        )
    }
    
    suspend fun setExamTarget(target: String) {
        setPreference(
            category = CATEGORY_STUDY,
            key = KEY_EXAM_TARGET,
            value = target
        )
    }
    
    suspend fun getOptionalSubject(): String {
        return getPreference(
            category = CATEGORY_STUDY,
            key = KEY_OPTIONAL_SUBJECT,
            defaultValue = DEFAULT_OPTIONAL_SUBJECT
        )
    }
    
    suspend fun setOptionalSubject(subject: String) {
        setPreference(
            category = CATEGORY_STUDY,
            key = KEY_OPTIONAL_SUBJECT,
            value = subject
        )
    }
}
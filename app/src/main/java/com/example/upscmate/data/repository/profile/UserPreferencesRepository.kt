package com.example.upscmate.data.repository.profile

import android.content.SharedPreferences
import androidx.annotation.VisibleForTesting
import com.example.upscmate.data.database.dao.profile.UserPreferencesDao
import com.example.upscmate.data.database.entity.profile.UserPreferencesEntity
import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.ui.theme.config.ThemeType
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class UserPreferencesRepository @Inject constructor(
    private val userPreferencesDao: UserPreferencesDao,
    private val profileRepository: ProfileRepository,
    @Named("appPrefs") private val sharedPreferences: SharedPreferences,
    private val auth: FirebaseAuth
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
        const val KEY_DAILY_GOAL = "daily_goal_minutes"
        const val KEY_WEEKLY_GOAL = "weekly_goal_hours"
        const val KEY_INITIALIZATION = "initialization_complete"
        const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
        const val KEY_STUDY_REMINDERS = "study_reminders"
        const val KEY_GOAL_UPDATES = "goal_updates"
        const val KEY_REVISION_ALERTS = "revision_alerts"
        const val KEY_TEST_RESULTS = "test_results"
        const val KEY_NEW_CONTENT = "new_content"
        
        // Default values
        const val DEFAULT_THEME = "system"
        const val DEFAULT_LANGUAGE = "English"
        const val DEFAULT_EYE_COMFORT = "false"
        const val DEFAULT_EXAM_TARGET = "UPSC CSE 2026"
        const val DEFAULT_OPTIONAL_SUBJECT = "Not Selected"
        const val DEFAULT_NOTIFICATIONS_ENABLED = "true"
        const val DEFAULT_STUDY_REMINDERS = "true"
        const val DEFAULT_GOAL_UPDATES = "true"
        const val DEFAULT_REVISION_ALERTS = "true"
        const val DEFAULT_TEST_RESULTS = "true"
        const val DEFAULT_NEW_CONTENT = "false"
    }
    
    /**
     * Get the current user ID from Firebase Auth or use a fallback for local database
     */
    private fun getCurrentUserId(): String {
        // Get the authenticated user ID if available
        val firebaseUserId = auth.currentUser?.uid
        
        // Return the Firebase user ID if available, or use a fallback for local DB only
        return firebaseUserId ?: "local_user"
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
                Timber.e(e, "Failed to initialize default values")
                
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
                // Use the current user ID instead of a hardcoded constant
                val userId = getCurrentUserId()
                
                // First, ensure a default user profile exists
                profileRepository.createOrUpdateProfile(
                    UserProfileEntity(
                        userId = userId,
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
                setPreference(category = CATEGORY_APP, key = KEY_NOTIFICATIONS_ENABLED, value = DEFAULT_NOTIFICATIONS_ENABLED)
                setPreference(category = CATEGORY_APP, key = KEY_STUDY_REMINDERS, value = DEFAULT_STUDY_REMINDERS)
                setPreference(category = CATEGORY_APP, key = KEY_GOAL_UPDATES, value = DEFAULT_GOAL_UPDATES)
                setPreference(category = CATEGORY_APP, key = KEY_REVISION_ALERTS, value = DEFAULT_REVISION_ALERTS)
                setPreference(category = CATEGORY_APP, key = KEY_TEST_RESULTS, value = DEFAULT_TEST_RESULTS)
                setPreference(category = CATEGORY_APP, key = KEY_NEW_CONTENT, value = DEFAULT_NEW_CONTENT)
                
                // Mark initialization as complete
                sharedPreferences.edit().putBoolean(KEY_INITIALIZATION, true).apply()
            } catch (e: Exception) {
                // Log error but don't throw - we'll retry on next app launch
                Timber.e(e, "Failed to initialize default values")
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
        userId: String? = null,
        category: String,
        key: String,
        value: String
    ) = withContext(Dispatchers.IO) {
        // Use provided user ID or get current user ID
        val actualUserId = userId ?: getCurrentUserId()
        
        try {
            Timber.d("Saving preference: $category/$key = $value for user $actualUserId")
            
            // Ensure user profile exists before adding preferences
            val userExists = ensureUserExists(actualUserId)
            if (userExists) {
                userPreferencesDao.setPreference(actualUserId, category, key, value)
            } else {
                Timber.w("Cannot save preference to database: user $actualUserId doesn't exist")
            }
            
            // Also cache in SharedPreferences for faster access
            val prefKey = "${category}_${key}"
            saveToPrefs(prefKey, value)
            Timber.d("Preference saved successfully")
        } catch (e: Exception) {
            Timber.e(e, "Error saving preference to database, falling back to SharedPrefs")
            
            // Fallback to SharedPreferences only
            val prefKey = "${category}_${key}"
            saveToPrefs(prefKey, value)
            
            // Try again with a delay if it's a transaction error
            if (e.message?.contains("database is locked", ignoreCase = true) == true) {
                Timber.d("Database was locked, retrying after delay")
                try {
                    delay(500)
                    // Make sure user exists before retry
                    if (ensureUserExists(actualUserId)) {
                        userPreferencesDao.setPreference(actualUserId, category, key, value)
                        Timber.d("Retry succeeded")
                    }
                } catch (retryE: Exception) {
                    Timber.e(retryE, "Retry failed")
                }
            }
        }
    }
    
    /**
     * Ensures that the user profile exists in the database
     * Returns true if user exists or was created, false if failed
     */
    private suspend fun ensureUserExists(userId: String): Boolean {
        return try {
            val profile = profileRepository.getUserProfile().firstOrNull()
            
            if (profile != null) {
                // User already exists
                return true
            }
            
            // User doesn't exist, create a minimal profile
            Timber.d("Creating default profile for user $userId")
            profileRepository.createOrUpdateProfile(
                UserProfileEntity(
                    userId = userId,
                    name = "Default User",
                    email = "default@upscmate.app",
                    photoUrl = null
                )
            )
            
            // Wait for transaction to complete
            delay(100)
            true
        } catch (e: Exception) {
            Timber.e(e, "Failed to ensure user exists")
            false
        }
    }
    
    suspend fun getPreference(
        userId: String? = null,
        category: String,
        key: String,
        defaultValue: String
    ): String = withContext(Dispatchers.IO) {
        // Use provided user ID or get current user ID
        val actualUserId = userId ?: getCurrentUserId()
        
        try {
            // Always get from database first to ensure latest value
            val preference = userPreferencesDao.getPreference(actualUserId, category, key)
            val result = preference?.value ?: run {
                // If no value in database, check SharedPreferences
                val prefKey = "${category}_${key}"
                val fromPrefs = getFromPrefs(prefKey, "")
                
                if (fromPrefs.isNotEmpty()) {
                    // If found in prefs but not in DB, sync back to DB
                    setPreference(actualUserId, category, key, fromPrefs)
                    fromPrefs
                } else {
                    // If not found anywhere, use default and save it
                    setPreference(actualUserId, category, key, defaultValue)
                    defaultValue
                }
            }
            
            // Update cache in SharedPreferences
            val prefKey = "${category}_${key}"
            saveToPrefs(prefKey, result)
            
            result
        } catch (e: Exception) {
            Timber.e(e, "Error getting preference from database, falling back to SharedPrefs")
            
            // Fallback to SharedPreferences only
            val prefKey = "${category}_${key}"
            getFromPrefs(prefKey, defaultValue)
        }
    }
    
    fun getUserPreferences(userId: String? = null): Flow<List<UserPreferencesEntity>> {
        val actualUserId = userId ?: getCurrentUserId()
        return userPreferencesDao.getUserPreferences(actualUserId)
    }
    
    fun getPreferencesByCategory(
        userId: String? = null,
        category: String
    ): Flow<Map<String, String>> {
        val actualUserId = userId ?: getCurrentUserId()
        return userPreferencesDao.getPreferencesByCategory(actualUserId, category)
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
        
        Timber.d("Retrieved theme preference: $themeString")
        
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
        
        Timber.d("Setting theme preference to: $themeString")
        setPreference(
            category = CATEGORY_UI,
            key = KEY_THEME,
            value = themeString
        )
        
        // Also save directly to SharedPreferences for immediate access
        saveToPrefs("ui_theme", themeString)
        Timber.d("Theme preference saved to both DB and SharedPrefs")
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
    
    suspend fun setStudyGoals(dailyGoalMinutes: Int, weeklyGoalHours: Int) {
        // Save daily goal
        setPreference(
            category = CATEGORY_STUDY,
            key = KEY_DAILY_GOAL,
            value = dailyGoalMinutes.toString()
        )
        
        // Save weekly goal
        setPreference(
            category = CATEGORY_STUDY,
            key = KEY_WEEKLY_GOAL,
            value = weeklyGoalHours.toString()
        )
        
        // Try to update profile entity if available
        try {
            val profile = profileRepository.getUserProfile().firstOrNull()
            if (profile != null) {
                val updatedProfile = profile.copy(
                    dailyGoalMinutes = dailyGoalMinutes,
                    weeklyGoalHours = weeklyGoalHours
                )
                profileRepository.updateProfile(updatedProfile)
                Timber.d("Updated study goals in user profile")
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to update study goals in profile entity")
        }
    }
    
    /**
     * Data class to hold notification preferences
     */
    data class NotificationPreferences(
        val notificationsEnabled: Boolean = true,
        val studyRemindersEnabled: Boolean = true,
        val goalUpdatesEnabled: Boolean = true,
        val revisionAlertsEnabled: Boolean = true,
        val testResultsEnabled: Boolean = true,
        val newContentEnabled: Boolean = false
    )
    
    /**
     * Get all notification preferences as a single object
     */
    fun getNotificationPreferences(): Flow<NotificationPreferences> {
        return getPreferencesByCategory(category = CATEGORY_APP).map { prefs ->
            NotificationPreferences(
                notificationsEnabled = (prefs[KEY_NOTIFICATIONS_ENABLED] ?: DEFAULT_NOTIFICATIONS_ENABLED).toBoolean(),
                studyRemindersEnabled = (prefs[KEY_STUDY_REMINDERS] ?: DEFAULT_STUDY_REMINDERS).toBoolean(),
                revisionAlertsEnabled = (prefs[KEY_REVISION_ALERTS] ?: DEFAULT_REVISION_ALERTS).toBoolean(),
                goalUpdatesEnabled = (prefs[KEY_GOAL_UPDATES] ?: DEFAULT_GOAL_UPDATES).toBoolean(),
                testResultsEnabled = (prefs[KEY_TEST_RESULTS] ?: DEFAULT_TEST_RESULTS).toBoolean(),
                newContentEnabled = (prefs[KEY_NEW_CONTENT] ?: DEFAULT_NEW_CONTENT).toBoolean()
            )
        }
    }
    
    /**
     * Update notification preferences
     */
    suspend fun updateNotificationPreferences(prefs: NotificationPreferences) {
        setPreference(category = CATEGORY_APP, key = KEY_NOTIFICATIONS_ENABLED, value = prefs.notificationsEnabled.toString())
        setPreference(category = CATEGORY_APP, key = KEY_STUDY_REMINDERS, value = prefs.studyRemindersEnabled.toString())
        setPreference(category = CATEGORY_APP, key = KEY_GOAL_UPDATES, value = prefs.goalUpdatesEnabled.toString())
        setPreference(category = CATEGORY_APP, key = KEY_REVISION_ALERTS, value = prefs.revisionAlertsEnabled.toString())
        setPreference(category = CATEGORY_APP, key = KEY_TEST_RESULTS, value = prefs.testResultsEnabled.toString())
        setPreference(category = CATEGORY_APP, key = KEY_NEW_CONTENT, value = prefs.newContentEnabled.toString())
    }
    
    /**
     * Update a specific notification preference
     */
    suspend fun updateNotificationPreference(key: String, enabled: Boolean) {
        when (key) {
            KEY_NOTIFICATIONS_ENABLED -> setPreference(category = CATEGORY_APP, key = KEY_NOTIFICATIONS_ENABLED, value = enabled.toString())
            KEY_STUDY_REMINDERS -> setPreference(category = CATEGORY_APP, key = KEY_STUDY_REMINDERS, value = enabled.toString())
            KEY_GOAL_UPDATES -> setPreference(category = CATEGORY_APP, key = KEY_GOAL_UPDATES, value = enabled.toString())
            KEY_REVISION_ALERTS -> setPreference(category = CATEGORY_APP, key = KEY_REVISION_ALERTS, value = enabled.toString())
            KEY_TEST_RESULTS -> setPreference(category = CATEGORY_APP, key = KEY_TEST_RESULTS, value = enabled.toString())
            KEY_NEW_CONTENT -> setPreference(category = CATEGORY_APP, key = KEY_NEW_CONTENT, value = enabled.toString())
        }
    }
}
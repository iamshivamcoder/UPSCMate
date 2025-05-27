package com.example.upscmate.data.repository.profile

import android.content.SharedPreferences
import androidx.annotation.VisibleForTesting
import com.example.upscmate.data.database.dao.profile.UserPreferencesDao
import com.example.upscmate.data.database.entity.profile.UserPreferencesEntity
import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.ui.theme.config.ThemeType
import com.google.firebase.auth.FirebaseAuth
import com.example.upscmate.data.repository.firestore.FirestoreRepository // Added
import com.example.upscmate.util.Resource // Added
import kotlinx.coroutines.CoroutineScope // Added
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope // Added for launching Firestore sync
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch // Added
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
    private val auth: FirebaseAuth,
    private val firestoreRepository: FirestoreRepository // Added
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
     * Get the current user ID from Firebase Auth. Returns null if no user is signed in.
     */
    private fun getCurrentUserId(): String? {
        // Get the authenticated user ID if available
        return auth.currentUser?.uid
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
            val userId = getCurrentUserId()
            if (userId == null) {
                Timber.i("User not signed in. Skipping default preferences initialization in Room.")
                // Mark SharedPreferences initialization as complete for non-user specific global defaults if any
                // sharedPreferences.edit().putBoolean(KEY_INITIALIZATION, true).apply() // This might be set globally
                return@withContext
            }

            try {
                Timber.d("Initializing default values for user: $userId")
                // First, ensure a user profile exists for this userId.
                // This might be redundant if profile creation is handled robustly elsewhere upon login.
                // For now, we ensure it for preference initialization.
                val profile = profileRepository.getUserProfileById(userId).firstOrNull()
                if (profile == null) {
                    Timber.d("No profile found for $userId during init defaults. Creating one.")
                    profileRepository.createOrUpdateProfile(
                        UserProfileEntity(
                            userId = userId,
                            name = "New User", // Or derive from auth if possible
                            email = auth.currentUser?.email ?: "$userId@upscmate.app", // Use Firebase email if available
                            photoUrl = auth.currentUser?.photoUrl?.toString()
                        )
                    )
                }
                
                // Set preferences using the determined userId.
                // The setPreference method itself now uses getCurrentUserId() if no explicit userId is passed,
                // so we pass it explicitly here to ensure it's for the correct user.
                setPreference(userId = userId, category = CATEGORY_UI, key = KEY_THEME, value = DEFAULT_THEME)
                setPreference(userId = userId, category = CATEGORY_UI, key = KEY_EYE_COMFORT, value = DEFAULT_EYE_COMFORT)
                setPreference(userId = userId, category = CATEGORY_APP, key = KEY_LANGUAGE, value = DEFAULT_LANGUAGE)
                setPreference(userId = userId, category = CATEGORY_STUDY, key = KEY_EXAM_TARGET, value = DEFAULT_EXAM_TARGET)
                setPreference(userId = userId, category = CATEGORY_STUDY, key = KEY_OPTIONAL_SUBJECT, value = DEFAULT_OPTIONAL_SUBJECT)
                setPreference(userId = userId, category = CATEGORY_APP, key = KEY_NOTIFICATIONS_ENABLED, value = DEFAULT_NOTIFICATIONS_ENABLED)
                setPreference(userId = userId, category = CATEGORY_APP, key = KEY_STUDY_REMINDERS, value = DEFAULT_STUDY_REMINDERS)
                setPreference(userId = userId, category = CATEGORY_APP, key = KEY_GOAL_UPDATES, value = DEFAULT_GOAL_UPDATES)
                setPreference(userId = userId, category = CATEGORY_APP, key = KEY_REVISION_ALERTS, value = DEFAULT_REVISION_ALERTS)
                setPreference(userId = userId, category = CATEGORY_APP, key = KEY_TEST_RESULTS, value = DEFAULT_TEST_RESULTS)
                setPreference(userId = userId, category = CATEGORY_APP, key = KEY_NEW_CONTENT, value = DEFAULT_NEW_CONTENT)
                
                // Mark initialization as complete for this user (consider making KEY_INITIALIZATION user-specific if needed)
                // For now, this global flag means "default set for at least one user or globally"
                sharedPreferences.edit().putBoolean(KEY_INITIALIZATION, true).apply()
                Timber.d("Default values initialization complete for user $userId.")
            } catch (e: Exception) {
                // Log error but don't throw - we'll retry on next app launch or when user context is available
                Timber.e(e, "Failed to initialize default values for user $userId")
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
        
        if (actualUserId == null) {
            Timber.w("Cannot save preference $category/$key: no user signed in. Value '$value' not saved to Room or SharedPreferences.")
            return@withContext
        }
        
        try {
            Timber.d("Saving preference: $category/$key = $value for user $actualUserId")
            
            // Ensure user profile exists before adding preferences.
            // ensureUserExists should ideally handle profile creation if it's truly the first time for this userId.
            val userExists = ensureUserExists(actualUserId) // This now takes a non-null String
            if (userExists) {
                userPreferencesDao.setPreference(actualUserId, category, key, value)
            } else {
                // This case should be less likely if ensureUserExists works or profile is created on login
                Timber.w("Cannot save preference to database: user profile for $actualUserId could not be ensured.")
            }
            
            // Also cache in SharedPreferences for faster access (consider if these should also be user-specific keys)
            val prefKey = "${category}_${key}"
            saveToPrefs(prefKey, value) // Local SharedPreferences cache update
            Timber.d("Local preference $category/$key saved successfully for user $actualUserId")

            // Sync to Firestore if it's a designated key
            if (key == KEY_OPTIONAL_SUBJECT || key == KEY_THEME) {
                val firestoreKey = "$category.$key" // e.g., "study.optional_subject" or "ui.theme"
                // Launch a background task to sync this preference to Firestore
                GlobalScope.launch(Dispatchers.IO) { // Using GlobalScope for simplicity, consider a custom scope
                    Timber.d("Attempting to sync preference to Firestore: $firestoreKey = $value for user $actualUserId")
                    try {
                        val syncResult = firestoreRepository.updateUserPreference(actualUserId, firestoreKey, value)
                        if (syncResult is Resource.Success) {
                            Timber.i("Successfully synced preference $firestoreKey to Firestore for user $actualUserId.")
                        } else if (syncResult is Resource.Error) {
                            Timber.e("Failed to sync preference $firestoreKey to Firestore for user $actualUserId: ${syncResult.message}")
                        }
                    } catch (e: Exception) {
                        Timber.e(e, "Exception while syncing preference $firestoreKey to Firestore for user $actualUserId.")
                    }
                }
            }

        } catch (e: Exception) {
            Timber.e(e, "Error saving preference $category/$key for user $actualUserId locally, falling back to SharedPrefs. Firestore sync skipped.")
            
            // Fallback to SharedPreferences only
            val prefKey = "${category}_${key}"
            saveToPrefs(prefKey, value)
            
            // Try again with a delay if it's a transaction error for local DB
            if (e.message?.contains("database is locked", ignoreCase = true) == true) {
                Timber.d("Database was locked, retrying after delay")
                try {
                    delay(500)
                    // Make sure user exists before retry
            if (ensureUserExists(actualUserId)) { // actualUserId is confirmed non-null here
                        userPreferencesDao.setPreference(actualUserId, category, key, value)
                Timber.d("Retry succeeded for user $actualUserId")
                    }
                } catch (retryE: Exception) {
                    Timber.e(retryE, "Retry failed")
                }
            }
        }
    }
    
    /**
     * Ensures that the user profile exists in the database
     * Returns true if user exists or was created, false if failed.
     * Takes a non-null userId.
     */
    private suspend fun ensureUserExists(userId: String): Boolean { // userId is now non-null
        // if (userId == null) { // This check is no longer needed due to parameter type
        //     Timber.w("ensureUserExists called with null userId.")
        //     return false
        // }
        return try {
            // Attempt to get the specific user's profile
            val profile = profileRepository.getUserProfileById(userId).firstOrNull()
            
            if (profile != null) {
                // User already exists
                return true
            }
            
            // User doesn't exist, create a minimal profile for this specific userId
            Timber.d("Creating default profile for user $userId as it was not found.")
            profileRepository.createOrUpdateProfile(
                UserProfileEntity(
                    userId = userId, // Use the specific userId
                    name = auth.currentUser?.displayName ?: "New User", // Use Firebase display name if available
                    email = auth.currentUser?.email ?: "$userId@upscmate.app", // Use Firebase email if available
                    photoUrl = auth.currentUser?.photoUrl?.toString() // Use Firebase photo URL if available
                )
            )
            
            // Wait for transaction to complete if necessary, or confirm operation
            delay(100) // Consider if this delay is always needed
            Timber.d("Profile creation/check complete for user $userId.")
            true
        } catch (e: Exception) {
            Timber.e(e, "Failed to ensure user $userId exists: ${e.message}")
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

        if (actualUserId == null) {
            Timber.i("No user signed in, returning default preference for $category/$key.")
            return defaultValue
        }
        
        try {
            // Always get from database first for the specific user
            val preference = userPreferencesDao.getPreference(actualUserId, category, key)
            val result = preference?.value ?: run {
                // If no value in database for this user, check SharedPreferences (which might hold older non-user-specific values or last user's cache)
                // This part needs careful consideration: should SharedPreferences act as a fallback for a specific user's DB miss?
                // For strict user-specific prefs, if it's not in DB for user X, it's not set for user X.
                // The current logic tries to sync from sharedPrefs if found there but not in DB.
                // This sync should only happen if sharedPrefs are also user-specific or if this is a desired migration path.

                val prefKey = "${category}_${key}" // This key is NOT user-specific in SharedPreferences
                val fromPrefs = getFromPrefs(prefKey, "") // Reads potentially global or last-user's value

                if (fromPrefs.isNotEmpty() && fromPrefs != defaultValue) { // Found something in SharedPreferences
                    Timber.d("Preference $category/$key for user $actualUserId not in Room, but found in SharedPreferences ('$fromPrefs'). Syncing to Room for this user.")
                    // Sync this value to the current user's Room DB
                    setPreference(actualUserId, category, key, fromPrefs) // This will save it for actualUserId
                    fromPrefs
                } else {
                    // Not found in user's DB, and not found (or is default) in SharedPreferences.
                    // Save the default value to this user's Room DB.
                    Timber.d("Preference $category/$key for user $actualUserId not found. Setting and returning default: '$defaultValue'.")
                    setPreference(actualUserId, category, key, defaultValue)
                    defaultValue
                }
            }
            
            // Update (potentially global) SharedPreferences cache with the value resolved for this user.
            // This means SharedPreferences will reflect the last active user's preference for this key.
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
        return actualUserId?.let {
            userPreferencesDao.getUserPreferences(it)
        } ?: kotlinx.coroutines.flow.flowOf(emptyList()) // Return empty flow if no user
    }
    
    fun getPreferencesByCategory(
        userId: String? = null,
        category: String
    ): Flow<Map<String, String>> {
        val actualUserId = userId ?: getCurrentUserId()
        return actualUserId?.let {
            userPreferencesDao.getPreferencesByCategory(it, category)
                .map { preferences ->
                    preferences.associate { it.key to it.value }
                }
        } ?: kotlinx.coroutines.flow.flowOf(emptyMap()) // Return empty flow if no user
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

    /**
     * Fetches preferences from Firestore for a given user and updates the local Room database.
     * This is typically called after user login or on app startup if a user is already logged in.
     */
    suspend fun syncPreferencesFromFirestore(userId: String) = withContext(Dispatchers.IO) {
        Timber.d("Attempting to sync preferences from Firestore for user $userId")
        try {
            val firestorePrefsResource = firestoreRepository.getUserPreferencesFlow(userId).firstOrNull()

            if (firestorePrefsResource is Resource.Success) {
                val firestorePrefsMap = firestorePrefsResource.data
                if (firestorePrefsMap != null && firestorePrefsMap.isNotEmpty()) {
                    Timber.i("Received ${firestorePrefsMap.size} preferences from Firestore for user $userId.")
                    for ((firestoreKey, value) in firestorePrefsMap) {
                        try {
                            // Parse firestoreKey (e.g., "study.optional_subject") into category and key
                            val parts = firestoreKey.split(".", limit = 2)
                            if (parts.size == 2) {
                                val category = parts[0]
                                val key = parts[1]

                                // Check if these are the keys we want to sync from Firestore
                                if ((category == CATEGORY_STUDY && key == KEY_OPTIONAL_SUBJECT) ||
                                    (category == CATEGORY_UI && key == KEY_THEME)) {
                                    
                                    // Get current local value to avoid unnecessary writes if value is already same
                                    val currentLocalValue = userPreferencesDao.getPreference(userId, category, key)?.value
                                    if (currentLocalValue != value) {
                                        Timber.d("Syncing Firestore preference to local: User $userId, $category.$key = $value (Local was: $currentLocalValue)")
                                        userPreferencesDao.setPreference(userId, category, key, value)
                                        // SharedPreferences will be updated by the setPreference call via saveToPrefs
                                    } else {
                                        Timber.d("Local preference for $userId, $category.$key already matches Firestore value ('$value'). No sync needed.")
                                    }
                                }
                            } else {
                                Timber.w("Invalid Firestore preference key format: $firestoreKey for user $userId")
                            }
                        } catch (e: Exception) {
                            Timber.e(e, "Error processing Firestore preference $firestoreKey for user $userId")
                        }
                    }
                    Timber.i("Finished syncing preferences from Firestore for user $userId.")
                } else {
                    Timber.d("No preferences found in Firestore for user $userId, or data was null/empty.")
                }
            } else if (firestorePrefsResource is Resource.Error) {
                Timber.e("Failed to fetch preferences from Firestore for user $userId: ${firestorePrefsResource.message}")
            } else {
                Timber.d("No Firestore preferences data available for user $userId upon sync attempt (resource was null or not Success).")
            }
        } catch (e: Exception) {
            Timber.e(e, "Exception during syncPreferencesFromFirestore for user $userId.")
        }
    }
}
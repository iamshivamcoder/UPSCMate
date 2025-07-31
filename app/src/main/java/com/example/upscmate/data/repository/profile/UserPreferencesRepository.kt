package com.example.upscmate.data.repository.profile

import androidx.annotation.VisibleForTesting
import com.example.upscmate.data.database.dao.profile.UserPreferencesDao
import com.example.upscmate.data.database.entity.profile.UserPreferencesEntity
// import com.example.upscmate.data.database.entity.profile.UserProfileEntity // No longer directly creating this
import com.example.upscmate.domain.model.profile.UserProfile // Import UserProfile domain model
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.ui.theme.config.ThemeType
import com.example.upscmate.util.Resource
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesRepository @Inject constructor(
    private val userPreferencesDao: UserPreferencesDao,
    private val profileRepository: ProfileRepository,
    private val auth: FirebaseAuth,
    private val firestoreRepository: FirestoreRepository
) {
    companion object {
        // Categories
        const val CATEGORY_APP = "app"
        const val CATEGORY_STUDY = "study"
        const val CATEGORY_UI = "ui"
        
        // Keys
        const val KEY_THEME = "theme"
        const val KEY_EXAM_TARGET = "exam_target"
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
        const val DEFAULT_EXAM_TARGET = "UPSC CSE 2026"
        const val DEFAULT_NOTIFICATIONS_ENABLED = "true"
        const val DEFAULT_STUDY_REMINDERS = "true"
        const val DEFAULT_GOAL_UPDATES = "true"
        const val DEFAULT_REVISION_ALERTS = "true"
        const val DEFAULT_TEST_RESULTS = "true"
        const val DEFAULT_NEW_CONTENT = "false"
    }
    
    private fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }
    
    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    init {
        repositoryScope.launch {
            initializeDefaultValues()
        }
    }

    @VisibleForTesting
    suspend fun initializeDefaultValues() {
        withContext(Dispatchers.IO) {
            val userId = getCurrentUserId()
            if (userId == null) {
                Timber.i("User not signed in. Skipping default preferences initialization in Room.")
                return@withContext
            }

            try {
                Timber.d("Initializing default values for user: $userId")
                val profile = profileRepository.getUserProfileByIdDirectly(userId) // Use direct variant for initial check
                if (profile == null) {
                    Timber.d("No profile found for $userId during init defaults. Creating one.")
                    profileRepository.saveUserProfile( // Changed to saveUserProfile
                        UserProfile( // Create UserProfile domain model
                            userId = userId,
                            name = auth.currentUser?.displayName ?: "New User",
                            email = auth.currentUser?.email ?: "$userId@upscmate.app",
                            photoUrl = auth.currentUser?.photoUrl?.toString(),
                            joinDate = System.currentTimeMillis(),
                            lastActive = System.currentTimeMillis()
                        )
                    )
                }
                
                setPreference(userId = userId, category = CATEGORY_UI, key = KEY_THEME, value = DEFAULT_THEME)
                setPreference(userId = userId, category = CATEGORY_STUDY, key = KEY_EXAM_TARGET, value = DEFAULT_EXAM_TARGET)
                setPreference(userId = userId, category = CATEGORY_APP, key = KEY_NOTIFICATIONS_ENABLED, value = DEFAULT_NOTIFICATIONS_ENABLED)
                setPreference(userId = userId, category = CATEGORY_APP, key = KEY_STUDY_REMINDERS, value = DEFAULT_STUDY_REMINDERS)
                setPreference(userId = userId, category = CATEGORY_APP, key = KEY_GOAL_UPDATES, value = DEFAULT_GOAL_UPDATES)
                setPreference(userId = userId, category = CATEGORY_APP, key = KEY_REVISION_ALERTS, value = DEFAULT_REVISION_ALERTS)
                setPreference(userId = userId, category = CATEGORY_APP, key = KEY_TEST_RESULTS, value = DEFAULT_TEST_RESULTS)
                setPreference(userId = userId, category = CATEGORY_APP, key = KEY_NEW_CONTENT, value = DEFAULT_NEW_CONTENT)
                
                Timber.d("Default values initialization complete for user $userId.")
            } catch (e: Exception) {
                Timber.e(e, "Failed to initialize default values for user $userId")
            }
        }
    }
    
    suspend fun setPreference(
        userId: String? = null,
        category: String,
        key: String,
        value: String
    ) = withContext(Dispatchers.IO) {
        val actualUserId = userId ?: getCurrentUserId()

        if (actualUserId == null) {
            Timber.w("Cannot save preference $category/$key: no user signed in. Value '$value' not saved.")
            return@withContext
        }

        try {
            Timber.d("Saving preference: $category/$key = $value for user $actualUserId")

            if (ensureUserExists(actualUserId)) {
                userPreferencesDao.setPreference(actualUserId, category, key, value)
                Timber.d("Database preference $category/$key saved successfully for user $actualUserId")

                if (key == KEY_THEME || key == KEY_DAILY_GOAL || key == KEY_WEEKLY_GOAL) {
                    val firestoreKey = "$category.$key"
                    repositoryScope.launch {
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
            } else {
                Timber.w("Cannot save preference to database: user profile for $actualUserId could not be ensured.")
            }
        } catch (e: Exception) {
            Timber.e(e, "Error saving preference $category/$key for user $actualUserId.")
            if (e.message?.contains("database is locked", ignoreCase = true) == true) {
                Timber.d("Database was locked, retrying after delay")
                try {
                    delay(500)
                    if (ensureUserExists(actualUserId)) {
                        userPreferencesDao.setPreference(actualUserId, category, key, value)
                        Timber.d("Retry succeeded for user $actualUserId")
                    }
                } catch (retryE: Exception) {
                    Timber.e(retryE, "Retry failed")
                }
            }
        }
    }
    
    private suspend fun ensureUserExists(userId: String): Boolean {
        return try {
            val profile = profileRepository.getUserProfileByIdDirectly(userId) // Use direct variant
            
            if (profile != null) {
                return true
            }
            
            Timber.d("Creating default profile for user $userId as it was not found.")
            profileRepository.saveUserProfile( // Changed to saveUserProfile
                UserProfile( // Create UserProfile domain model
                    userId = userId,
                    name = auth.currentUser?.displayName ?: "New User",
                    email = auth.currentUser?.email ?: "$userId@upscmate.app",
                    photoUrl = auth.currentUser?.photoUrl?.toString(),
                    joinDate = System.currentTimeMillis(),
                    lastActive = System.currentTimeMillis()
                )
            )
            
delay(100) 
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
        val actualUserId = userId ?: getCurrentUserId()
        if (actualUserId == null) {
            Timber.i("No user signed in, returning default preference for $category/$key.")
            return@withContext defaultValue
        }

        try {
            userPreferencesDao.getPreference(actualUserId, category, key)?.value ?: defaultValue
        } catch (e: Exception) {
            Timber.e(e, "Error getting preference for $category/$key: ${e.message}")
            defaultValue
        }
    }
    
    fun getUserPreferences(userId: String? = null): Flow<List<UserPreferencesEntity>> {
        val actualUserId = userId ?: getCurrentUserId()
        return actualUserId?.let {
            userPreferencesDao.getUserPreferences(it)
        } ?: kotlinx.coroutines.flow.flowOf(emptyList()) 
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
        } ?: kotlinx.coroutines.flow.flowOf(emptyMap()) 
    }
    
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
    
    suspend fun setStudyGoals(dailyGoalMinutes: Int, weeklyGoalHours: Int) {
        setPreference(
            category = CATEGORY_STUDY,
            key = KEY_DAILY_GOAL,
            value = dailyGoalMinutes.toString()
        )
        
        setPreference(
            category = CATEGORY_STUDY,
            key = KEY_WEEKLY_GOAL,
            value = weeklyGoalHours.toString()
        )
        
        try {
            // Since profileRepository.getUserProfile() returns Flow<UserProfile?>, 
            // and this is a suspend function, we should use .firstOrNull() to get the current value.
            // Also, ensure it refers to the *current* user's profile.
            val currentUserId = getCurrentUserId()
            if (currentUserId != null) {
                 // Changed to use getCurrentProfileDirectly for non-flow context
                val profile = profileRepository.getCurrentProfileDirectly() 
                if (profile != null) {
                    val updatedProfile = profile.copy(
                        dailyGoalMinutes = dailyGoalMinutes,
                        weeklyGoalHours = weeklyGoalHours
                    )
                    profileRepository.saveUserProfile(updatedProfile) // Changed to saveUserProfile
                    Timber.d("Updated study goals in user profile")
                } else {
                    Timber.w("Could not update study goals in profile: current user profile not found.")
                }
            } else {
                 Timber.w("Could not update study goals in profile: no current user ID.")
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to update study goals in profile entity")
        }
    }
    
    data class NotificationPreferences(
        val notificationsEnabled: Boolean = true,
        val studyRemindersEnabled: Boolean = true,
        val goalUpdatesEnabled: Boolean = true,
        val revisionAlertsEnabled: Boolean = true,
        val testResultsEnabled: Boolean = true,
        val newContentEnabled: Boolean = false
    )
    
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
    
    suspend fun updateNotificationPreferences(prefs: NotificationPreferences) {
        setPreference(category = CATEGORY_APP, key = KEY_NOTIFICATIONS_ENABLED, value = prefs.notificationsEnabled.toString())
        setPreference(category = CATEGORY_APP, key = KEY_STUDY_REMINDERS, value = prefs.studyRemindersEnabled.toString())
        setPreference(category = CATEGORY_APP, key = KEY_GOAL_UPDATES, value = prefs.goalUpdatesEnabled.toString())
        setPreference(category = CATEGORY_APP, key = KEY_REVISION_ALERTS, value = prefs.revisionAlertsEnabled.toString())
        setPreference(category = CATEGORY_APP, key = KEY_TEST_RESULTS, value = prefs.testResultsEnabled.toString())
        setPreference(category = CATEGORY_APP, key = KEY_NEW_CONTENT, value = prefs.newContentEnabled.toString())
    }
    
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

    suspend fun syncPreferencesFromFirestore(userId: String) = withContext(Dispatchers.IO) {
        Timber.d("Attempting to sync preferences from Firestore for user $userId")
        try {
            val firestorePrefsResource = firestoreRepository.getUserPreferencesFlow(userId).firstOrNull()

            if (firestorePrefsResource is Resource.Success) {
                val firestorePrefsMap = firestorePrefsResource.data
                if (firestorePrefsMap.isNotEmpty()) {
                    Timber.i("Received ${firestorePrefsMap.size} preferences from Firestore for user $userId.")
                    for ((firestoreKey, value) in firestorePrefsMap) {
                        try {
                            val parts = firestoreKey.split(".", limit = 2)
                            if (parts.size == 2) {
                                val category = parts[0]
                                val key = parts[1]

                                if ((category == CATEGORY_UI && key == KEY_THEME)) {
                                    val currentLocalValue = userPreferencesDao.getPreference(userId, category, key)?.value
                                    if (currentLocalValue != value) {
                                        Timber.d("Syncing Firestore preference to local: User $userId, $category.$key = $value (Local was: $currentLocalValue)")
                                        userPreferencesDao.setPreference(userId, category, key, value)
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

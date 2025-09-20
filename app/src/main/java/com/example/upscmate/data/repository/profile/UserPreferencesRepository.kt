package com.example.upscmate.data.repository.profile

import com.example.upscmate.data.database.dao.profile.UserPreferencesDao
import com.example.upscmate.data.database.entity.profile.UserPreferencesEntity
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.domain.model.profile.UserProfile
import com.example.upscmate.ui.theme.config.ThemeType
import com.example.upscmate.util.Resource
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesRepository @Inject constructor(
    private val userPreferencesDao: UserPreferencesDao,
    private val profileRepository: ProfileRepository, // Keep for ensuring user profile exists
    private val auth: FirebaseAuth,
    private val firestoreRepository: FirestoreRepository
) {
    companion object {
        // Keys (some might map to UserPreferencesEntity fields, others might be deprecated)
        const val KEY_THEME = "theme"
        const val KEY_LANGUAGE = "language"
        const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
        const val KEY_STUDY_GOAL_HOURS_PER_DAY = "study_goal_hours_per_day"
        const val KEY_FONT_SIZE = "font_size"

        // Additional notification keys used by UI
        const val KEY_STUDY_REMINDERS = "study_reminders"
        const val KEY_GOAL_UPDATES = "goal_updates"
        const val KEY_REVISION_ALERTS = "revision_alerts"
        const val KEY_TEST_RESULTS = "test_results"
        const val KEY_NEW_CONTENT = "new_content"

        // Default values for UserPreferencesEntity fields
        val DEFAULT_USER_PREFERENCES = UserPreferencesEntity(
            userId = "", // userId will be set dynamically
            theme = "system",
            language = "en",
            notificationsEnabled = true,
            lastSyncTimestamp = null,
            studyGoalHoursPerDay = 1.5f,
            preferredSubjects = emptyList(),
            fontSize = "medium"
        )
    }

    private fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    init {
        // Initialization logic might change based on new entity structure
        // For now, ensuring a default UserPreferencesEntity exists can be part of first access
    }

    private suspend fun ensureUserAndPreferencesExist(userId: String): UserPreferencesEntity {
        var prefs = userPreferencesDao.getPreferencesSuspend(userId)
        if (prefs == null) {
            Timber.d("No preferences found for $userId. Creating default preferences entity.")
            prefs = DEFAULT_USER_PREFERENCES.copy(userId = userId)
            userPreferencesDao.upsertPreferences(prefs)
        }
        return prefs
    }

    suspend fun setPreference(userId: String? = null, key: String, value: Any) = withContext(Dispatchers.IO) {
        val actualUserId = userId ?: getCurrentUserId()
        if (actualUserId == null) {
            Timber.w("Cannot save preference $key: no user signed in.")
            return@withContext
        }

        try {
            val currentPrefs = ensureUserAndPreferencesExist(actualUserId)
            val updatedPrefs = when (key) {
                KEY_THEME -> currentPrefs.copy(theme = value as String)
                KEY_LANGUAGE -> currentPrefs.copy(language = value as String)
                KEY_NOTIFICATIONS_ENABLED -> currentPrefs.copy(notificationsEnabled = value as Boolean)
                KEY_STUDY_GOAL_HOURS_PER_DAY -> currentPrefs.copy(studyGoalHoursPerDay = value as Float)
                KEY_FONT_SIZE -> currentPrefs.copy(fontSize = value as String)
                // Add other UserPreferencesEntity fields here
                else -> {
                    Timber.w("Preference key '$key' not recognized for UserPreferencesEntity.")
                    null
                }
            }

            if (updatedPrefs != null) {
                userPreferencesDao.upsertPreferences(updatedPrefs)
                Timber.d("UserPreferencesEntity updated for user $actualUserId with $key = $value")

                // Selective Firestore Sync (Example for theme)
                if (key == KEY_THEME) {
                    repositoryScope.launch {
                        firestoreRepository.updateUserPreference(actualUserId, "ui.$KEY_THEME", value as String)
                    }
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error saving preference $key for user $actualUserId.")
        }
    }

    suspend fun getPreference(userId: String? = null, key: String, defaultValue: Any): Any = withContext(Dispatchers.IO) {
        val actualUserId = userId ?: getCurrentUserId()
        if (actualUserId == null) {
            return@withContext defaultValue
        }
        val prefs = userPreferencesDao.getPreferencesSuspend(actualUserId)
            ?: DEFAULT_USER_PREFERENCES.copy(userId = actualUserId)

        return@withContext when (key) { // Corrected return
            KEY_THEME -> prefs.theme
            KEY_LANGUAGE -> prefs.language
            KEY_NOTIFICATIONS_ENABLED -> prefs.notificationsEnabled
            KEY_STUDY_GOAL_HOURS_PER_DAY -> prefs.studyGoalHoursPerDay ?: (defaultValue as? Float ?: 1.5f)
            KEY_FONT_SIZE -> prefs.fontSize
            else -> {
                Timber.w("Preference key '$key' not recognized, returning default.")
                defaultValue
            }
        }
    }

    fun getUserPreferencesFlow(userId: String? = null): Flow<UserPreferencesEntity?> {
        val actualUserId = userId ?: getCurrentUserId()
        return actualUserId?.let {
            userPreferencesDao.getPreferences(it)
        } ?: flowOf(null)
    }

    // getPreferencesByCategory is no longer directly compatible with UserPreferencesEntity.
    // It needs to be re-evaluated or removed.
    // For now, returning an empty map flow.
    fun getPreferencesByCategory(): Flow<Map<String, String>> {
        Timber.w("getPreferencesByCategory is deprecated due to UserPreferencesEntity structure change.")
        return flowOf(emptyMap())
    }

    suspend fun getThemePreference(): ThemeType {
        val themeString = getPreference(key = KEY_THEME, defaultValue = DEFAULT_USER_PREFERENCES.theme) as String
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
        setPreference(key = KEY_THEME, value = themeString)
    }

    suspend fun setStudyGoalHoursPerDay(hours: Float) {
        setPreference(key = KEY_STUDY_GOAL_HOURS_PER_DAY, value = hours)
        // Also update UserProfile domain model if it still holds these values for business logic
        val currentUserId = getCurrentUserId()
        if (currentUserId != null) {
            val profile = profileRepository.getCurrentProfileDirectly()
            if (profile != null) {
                // Assuming UserProfile domain model might still have these for convenience
                // This part depends on whether UserProfile is the single source of truth for such domain properties
                // or if they are purely preference-driven.
                // For now, we assume UserPreferencesEntity is the source of truth for persisted study goals.
            }
        }
    }

    // Example: Direct getter for a specific preference field if needed
    fun getNotificationsEnabledFlow(userId: String? = null): Flow<Boolean> {
        return getUserPreferencesFlow(userId).map { it?.notificationsEnabled ?: DEFAULT_USER_PREFERENCES.notificationsEnabled }
    }

    // Sync from Firestore needs to map Firestore fields to UserPreferencesEntity fields
    suspend fun syncPreferencesFromFirestore(userId: String) = withContext(Dispatchers.IO) {
        Timber.d("Attempting to sync preferences from Firestore for user $userId")
        try {
            val firestorePrefsResource = firestoreRepository.getUserPreferencesFlow(userId).firstOrNull()
            if (firestorePrefsResource is Resource.Success) {
                val firestorePrefsMap = firestorePrefsResource.data
                if (firestorePrefsMap.isNotEmpty()) {
                    val localPrefs = ensureUserAndPreferencesExist(userId)
                    var updatedPrefs = localPrefs

                    firestorePrefsMap["ui.theme"]?.let { updatedPrefs = updatedPrefs.copy(theme = it.toString()) } // Changed
                    firestorePrefsMap["app.language"]?.let { updatedPrefs = updatedPrefs.copy(language = it.toString()) } // Changed
                    firestorePrefsMap["app.notifications_enabled"]?.let { updatedPrefs = updatedPrefs.copy(notificationsEnabled = (it as? Boolean) ?: false) } // Changed
                    firestorePrefsMap["study.study_goal_hours_per_day"]?.let { value ->
                        val hours = (value as? Number)?.toFloat()
                        updatedPrefs = updatedPrefs.copy(studyGoalHoursPerDay = hours)
                    } // Changed
                    firestorePrefsMap["ui.font_size"]?.let { updatedPrefs = updatedPrefs.copy(fontSize = it.toString()) } // Changed
                    // Add other mappings as needed

                    if (updatedPrefs != localPrefs) {
                        userPreferencesDao.upsertPreferences(updatedPrefs)
                        Timber.i("Synced preferences from Firestore to local DB for user $userId.")
                    } else {
                        Timber.d("Local preferences for $userId already match Firestore. No sync needed.")
                    }
                } else {
                    Timber.d("No preferences found in Firestore for user $userId, or data was null/empty.")
                }
            } else if (firestorePrefsResource is Resource.Error) {
                Timber.e("Failed to fetch preferences from Firestore for user $userId: ${firestorePrefsResource.message}")
            }
        } catch (e: Exception) {
            Timber.e(e, "Exception during syncPreferencesFromFirestore for user $userId.")
        }
    }

    data class NotificationPreferences(
        val notificationsEnabled: Boolean = true,
        val studyRemindersEnabled: Boolean = true,
        val goalUpdatesEnabled: Boolean = true,
        val revisionAlertsEnabled: Boolean = true,
        val testResultsEnabled: Boolean = true,
        val newContentEnabled: Boolean = true
    )

    fun getNotificationPreferences(): Flow<NotificationPreferences> {
        // Bridge current stored preferences to UI model; only notificationsEnabled persists for now
        return getUserPreferencesFlow().map { entity ->
            val enabled =
                entity?.notificationsEnabled ?: DEFAULT_USER_PREFERENCES.notificationsEnabled
            NotificationPreferences(notificationsEnabled = enabled)
        }
    }

    suspend fun updateNotificationPreference(key: String, enabled: Boolean) {
        when (key) {
            KEY_NOTIFICATIONS_ENABLED -> setPreference(
                key = KEY_NOTIFICATIONS_ENABLED,
                value = enabled
            )
            // Other keys are placeholders; persist handling can be added later as needed
            KEY_STUDY_REMINDERS, KEY_GOAL_UPDATES, KEY_REVISION_ALERTS, KEY_TEST_RESULTS, KEY_NEW_CONTENT -> {
                Timber.d("Updated in-memory preference $key = $enabled")
            }
        }
    }
}

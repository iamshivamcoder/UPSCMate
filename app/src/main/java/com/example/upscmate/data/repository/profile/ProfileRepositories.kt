package com.example.upscmate.data.repository.profile

import com.example.upscmate.data.database.dao.profile.UserPreferencesDao
import com.example.upscmate.data.database.dao.profile.UserProfileDao
import com.example.upscmate.data.database.dao.study.StudyProgressDao
import com.example.upscmate.data.database.dao.syllabus.MainsSubjectDao
import com.example.upscmate.data.database.dao.syllabus.OptionalSubjectDao
import com.example.upscmate.data.database.dao.syllabus.PreliminarySubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.profile.UserPreferencesEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.manager.UserManager
import com.example.upscmate.data.model.progress.SubjectProgressData
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.domain.model.profile.UserProfile
import com.example.upscmate.domain.model.progress.ProgressSummary
import com.example.upscmate.ui.theme.config.ThemeType
import com.example.upscmate.util.Resource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

interface ProfileRepository {

    fun getUserProfile(): Flow<UserProfile?> // Gets current user's profile as Flow

    suspend fun getCurrentProfileDirectly(): UserProfile? // Gets current user's profile directly

    // New method for getting specific user's profile as Flow
    fun getUserProfileById(userId: String): Flow<UserProfile?>

    // New method for getting specific user's profile directly
    suspend fun getUserProfileByIdDirectly(userId: String): UserProfile?

    suspend fun saveUserProfile(userProfile: UserProfile) // Saves/updates a profile

    suspend fun syncProfileFromFirestore(userId: String): UserProfile?
}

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
            // Ensure user profile exists before creating preferences
            var userProfile = profileRepository.getUserProfileByIdDirectly(userId)
            if (userProfile == null) {
                Timber.d("Creating default profile for user $userId as it was not found during preference ensure.")
                userProfile = UserProfile(
                    userId = userId,
                    displayName = auth.currentUser?.displayName ?: "New User",
                    email = auth.currentUser?.email ?: "$userId@upscmate.app",
                    photoUrl = auth.currentUser?.photoUrl?.toString(),
                    createdAt = System.currentTimeMillis(),
                    lastLogin = System.currentTimeMillis()
                )
                profileRepository.saveUserProfile(userProfile)
            }
            Timber.d("No preferences found for $userId. Creating default preferences entity.")
            prefs = DEFAULT_USER_PREFERENCES.copy(userId = userId)
            userPreferencesDao.insertPreferences(prefs)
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
                userPreferencesDao.insertPreferences(updatedPrefs) // Uses OnConflictStrategy.REPLACE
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
                        userPreferencesDao.insertPreferences(updatedPrefs)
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

/**
 * Central repository for progress tracking data across the app
 * This ensures consistent progress reporting across all screens
 */
@Singleton
class ProgressRepository @Inject constructor(
    private val studyProgressDao: StudyProgressDao,
    private val preliminarySubjectDao: PreliminarySubjectDao,
    private val mainsSubjectDao: MainsSubjectDao,
    private val optionalSubjectDao: OptionalSubjectDao,
    private val topicDao: TopicDao,
    private val userManager: UserManager
) {
    /**
     * Get an overall progress summary for the user
     * This is used for dashboard widgets and profile stats
     */
    fun getProgressSummary(): Flow<Resource<ProgressSummary>> = flow {
        emit(Resource.Loading())
        try {
            // Get each piece of data individually since the combine operator is having issues
            val prelimsProgress = getPrelimsProgress()
            val mainsProgress = getMainsProgress()
            val optionalProgress = getOptionalProgress()
            val streak = getCurrentStreak()
            val topicsCounts = getTotalAndCompletedTopics()

            // Calculate overall progress
            val overallProgress = when {
                topicsCounts.first == 0 -> 0f
                else -> topicsCounts.second.toFloat() / topicsCounts.first
            }

            // Create the progress summary
            val progressSummary = ProgressSummary(
                overallProgress = overallProgress,
                prelimsProgress = prelimsProgress,
                mainsProgress = mainsProgress,
                optionalProgress = optionalProgress,
                totalTopics = topicsCounts.first,
                completedTopics = topicsCounts.second,
                currentStreak = streak
            )

            emit(Resource.Success(progressSummary))
        } catch (e: Exception) {
            emit(Resource.Error("Error loading progress summary: ${e.message}"))
        }
    }

    /**
     * Get detailed progress data for all subjects
     * Used for progress screens and analytics
     */
    fun getDetailedProgress(): Flow<Resource<List<SubjectProgressData>>> = flow {
        emit(Resource.Loading())
        try {
            // Get preliminaries data
            val prelimsData = preliminarySubjectDao.getAllPreliminarySubjects().map { subjects ->
                subjects.map { subject ->
                    SubjectProgressData(
                        id = subject.preliminarySubjectId,
                        name = subject.name,
                        totalTopics = subject.totalTopics,
                        completedTopics = subject.completedTopics,
                        progress = if (subject.totalTopics > 0)
                            subject.completedTopics.toFloat() / subject.totalTopics
                        else 0f,
                        category = "Preliminary"
                    )
                }
            }.firstOrNull() ?: emptyList()

            // Get mains data
            val mainsData = mainsSubjectDao.getAllMainsSubjects().map { subjects ->
                subjects.map { subject ->
                    SubjectProgressData(
                        id = subject.mainsSubjectId,
                        name = subject.name,
                        totalTopics = subject.totalSections,
                        completedTopics = subject.completedSections,
                        progress = if (subject.totalSections > 0)
                            subject.completedSections.toFloat() / subject.totalSections
                        else 0f,
                        category = "Mains"
                    )
                }
            }.firstOrNull() ?: emptyList()

            // Get optional data
            val optionalData = optionalSubjectDao.getAllOptionalSubjects().map { subjects ->
                subjects.map { subject ->
                    SubjectProgressData(
                        id = subject.optionalSubjectId,
                        name = subject.name,
                        totalTopics = subject.totalTopics,
                        completedTopics = subject.completedTopics,
                        progress = if (subject.totalTopics > 0)
                            subject.completedTopics.toFloat() / subject.totalTopics
                        else 0f,
                        category = "Optional"
                    )
                }
            }.firstOrNull() ?: emptyList()

            // Combine the data
            val combinedData = prelimsData + mainsData + optionalData
            emit(Resource.Success(combinedData))
        } catch (e: Exception) {
            emit(Resource.Error("Error loading detailed progress: ${e.message}"))
        }
    }

    /**
     * Update topic status and recalculate subject progress
     */
    suspend fun updateTopicStatus(topicId: Long, status: TopicStatus): Resource<Unit> {
        return try {
            // Use DAO method that updates status and timestamp (exists in TopicDao)
            topicDao.updateTopicStatusAndTimestamp(topicId, status)

            // Get the topic to find its subject
            val topic = topicDao.getTopicById(topicId)
            if (topic != null) {
                // Update parent subject progress
                updateSubjectProgress(topic.subjectId)
            }

            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error("Error updating topic status: ${e.message}")
        }
    }

    /**
     * Recalculate and update subject progress based on its topics
     */
    private suspend fun updateSubjectProgress(subjectId: Long) {
        val completedTopics = topicDao.getCompletedTopicsCount(subjectId)

        // Check which type of subject this is and update accordingly
        if (preliminarySubjectDao.getPreliminarySubjectById(subjectId).firstOrNull() != null) {
            preliminarySubjectDao.updateCompletedTopicsCount(subjectId, completedTopics)
        } else if (mainsSubjectDao.getMainsSubjectById(subjectId).firstOrNull() != null) {
            mainsSubjectDao.updateCompletedSectionsCount(subjectId, completedTopics)
        } else if (optionalSubjectDao.getOptionalSubjectById(subjectId).firstOrNull() != null) {
            optionalSubjectDao.updateCompletedTopicsCount(subjectId, completedTopics)
        }
    }

    // Helper methods to get specific progress components

    private suspend fun getPrelimsProgress(): Float {
        val subjects = preliminarySubjectDao.getAllPreliminarySubjects().map { subjects ->
            var totalTopics = 0
            var completedTopics = 0
            subjects.forEach { subject ->
                totalTopics += subject.totalTopics
                completedTopics += subject.completedTopics
            }
            if (totalTopics > 0) completedTopics.toFloat() / totalTopics else 0f
        }
        return subjects.firstOrNull() ?: 0f
    }

    private suspend fun getMainsProgress(): Float {
        val subjects = mainsSubjectDao.getAllMainsSubjects().map { subjects ->
            var totalTopics = 0
            var completedTopics = 0
            subjects.forEach { subject ->
                totalTopics += subject.totalSections // Corrected here
                completedTopics += subject.completedSections
            }
            if (totalTopics > 0) completedTopics.toFloat() / totalTopics else 0f
        }
        return subjects.firstOrNull() ?: 0f
    }

    private suspend fun getOptionalProgress(): Float {
        val subjects = optionalSubjectDao.getAllOptionalSubjects().map { subjects ->
            var totalTopics = 0
            var completedTopics = 0
            subjects.forEach { subject ->
                totalTopics += subject.totalTopics
                completedTopics += subject.completedTopics
            }
            if (totalTopics > 0) completedTopics.toFloat() / totalTopics else 0f
        }
        return subjects.firstOrNull() ?: 0f
    }

    private suspend fun getCurrentStreak(): Int {
        val currentFbUserId = userManager.currentUserId
        if (currentFbUserId == null) {
            Timber.Forest.d("Cannot get current streak, user not signed in.")
            return 0 // Default to 0 if no user is signed in
        }
        val currentTimeMillis = System.currentTimeMillis()
        val thirtyDaysAgo = currentTimeMillis - 30L * 24L * 60L * 60L * 1000L

        return studyProgressDao.getStreakCount(currentFbUserId, thirtyDaysAgo, currentTimeMillis)
            .firstOrNull() ?: 0
    }

    private suspend fun getTotalAndCompletedTopics(): Pair<Int, Int> {
        val totalTopics = topicDao.getTopicCount()
        val completedTopics = topicDao.getTotalCompletedTopicsCount()
        return Pair(totalTopics, completedTopics)
    }
}

@Singleton
class FirebaseProfileRepository @Inject constructor(
    private val userProfileDao: UserProfileDao, // Changed from ProfileDao to UserProfileDao
    private val userProfileMapper: UserProfileMapper,
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : ProfileRepository {

    override fun getUserProfile(): Flow<UserProfile?> {
        val currentUserId = firebaseAuth.currentUser?.uid
        return if (currentUserId != null) {
            userProfileDao.getProfile(currentUserId) // Changed from profileDao to userProfileDao
                .map { entity ->
                    entity?.let { userProfileMapper.mapToDomain(it) }
                }
        } else {
            kotlinx.coroutines.flow.flowOf(null)
        }
    }

    override suspend fun getCurrentProfileDirectly(): UserProfile? {
        val currentUserId = firebaseAuth.currentUser?.uid ?: return null
        val entity = userProfileDao.getProfileSuspend(currentUserId) // Changed from profileDao to userProfileDao
        return entity?.let { userProfileMapper.mapToDomain(it) }
    }

    override fun getUserProfileById(userId: String): Flow<UserProfile?> {
        return userProfileDao.getProfile(userId) // Changed from profileDao to userProfileDao
            .map { entity ->
                entity?.let { userProfileMapper.mapToDomain(it) }
            }
    }

    override suspend fun getUserProfileByIdDirectly(userId: String): UserProfile? {
        val entity = userProfileDao.getProfileSuspend(userId) // Changed from profileDao to userProfileDao
        return entity?.let { userProfileMapper.mapToDomain(it) }
    }

    override suspend fun saveUserProfile(userProfile: UserProfile) {
        val entity = userProfileMapper.mapToEntity(userProfile)
        // This was profileDao.insertOrUpdateUserProfile(entity).
        // UserProfileDao doesn't have insertOrUpdateUserProfile.
        // It has insertProfile and updateProfile.
        // We need to check if exists then update, else insert.
        val existing = userProfileDao.getProfileSuspend(entity.userId)
        if (existing != null) {
            userProfileDao.updateProfile(entity)
        } else {
            userProfileDao.insertProfile(entity)
        }
    }

    override suspend fun syncProfileFromFirestore(userId: String): UserProfile? {
        Timber.d("FirebaseProfileRepo: Attempting to sync profile from Firestore for userId: $userId")
        if (userId.isEmpty()) {
            Timber.w("FirebaseProfileRepo: userId is empty, cannot sync.")
            return null
        }

        return try {
            val documentSnapshot = firestore.collection("users").document(userId).get().await()

            if (documentSnapshot.exists()) {
                Timber.d("FirebaseProfileRepo: Document found for userId: $userId")
                val firestoreData = documentSnapshot.data
                if (firestoreData != null) {
                    Timber.d("FirebaseProfileRepo: Firestore data: $firestoreData")
                    val userProfile = UserProfile(
                        userId = userId,
                        displayName = firestoreData["displayName"] as? String ?: (firestoreData["name"] as? String ?: ""),
                        email = firestoreData["email"] as? String ?: "",
                        photoUrl = firestoreData["photoUrl"] as? String,
                        createdAt = firestoreData["createdAt"] as? Long ?: (firestoreData["joinDate"] as? Long ?: System.currentTimeMillis()),
                        lastLogin = firestoreData["lastLogin"] as? Long ?: (firestoreData["lastActive"] as? Long ?: System.currentTimeMillis()),
                        bio = firestoreData["bio"] as? String,
                        phoneNumber = firestoreData["phoneNumber"] as? String,
                        examType = firestoreData["examType"] as? String,
                        targetYear = (firestoreData["targetYear"] as? Long)?.toInt(),
                        attemptNumber = (firestoreData["attemptNumber"] as? Long)?.toInt(),
                        optionalSubject = firestoreData["optionalSubject"] as? String,
                        preparationStage = firestoreData["preparationStage"] as? String ?: "Beginner",
                        dailyGoalMinutes = (firestoreData["dailyGoalMinutes"] as? Long)?.toInt() ?: 120,
                        weeklyGoalHours = (firestoreData["weeklyGoalHours"] as? Long)?.toInt() ?: 14,
                        streakDays = (firestoreData["streakDays"] as? Long)?.toInt() ?: 0,
                        totalStudyHours = (firestoreData["totalStudyHours"] as? Long)?.toInt() ?: 0,
                        questionsAttempted = (firestoreData["questionsAttempted"] as? Long)?.toInt() ?: 0,
                        testsCompleted = (firestoreData["testsCompleted"] as? Long)?.toInt() ?: 0,
                        notificationsEnabled = firestoreData["notificationsEnabled"] as? Boolean ?: true,
                        dailyReminderTime = firestoreData["dailyReminderTime"] as? String ?: "08:00",
                        weeklyReportEnabled = firestoreData["weeklyReportEnabled"] as? Boolean ?: true,
                        darkModeEnabled = firestoreData["darkModeEnabled"] as? Boolean ?: false,
                        appTheme = firestoreData["appTheme"] as? String ?: "Default"
                    )
                    Timber.d("FirebaseProfileRepo: Mapped UserProfile: $userProfile")

                    val entity = userProfileMapper.mapToEntity(userProfile)
                    // Use UserProfileDao's insert/update methods
                     val existing = userProfileDao.getProfileSuspend(entity.userId)
                    if (existing != null) {
                        userProfileDao.updateProfile(entity)
                    } else {
                        userProfileDao.insertProfile(entity)
                    }
                    Timber.d("FirebaseProfileRepo: Profile saved to local DB and returning.")
                    userProfile
                } else {
                    Timber.w("FirebaseProfileRepo: Firestore data is null for userId: $userId")
                    null
                }
            } else {
                Timber.w("FirebaseProfileRepo: Document does not exist for userId: $userId")
                null
            }
        } catch (e: Exception) {
            Timber.e(e, "FirebaseProfileRepo: Error syncing profile from Firestore for userId: $userId")
            null
        }
    }
}

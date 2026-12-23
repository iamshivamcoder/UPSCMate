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
    private val profileRepository: ProfileRepository,
    private val auth: FirebaseAuth,
    private val firestoreRepository: FirestoreRepository,
    @javax.inject.Named("appPrefs") private val appPrefs: android.content.SharedPreferences? = null
) {
    companion object {
        const val KEY_THEME = "theme"
        const val KEY_LANGUAGE = "language"
        const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
        const val KEY_STUDY_GOAL_HOURS_PER_DAY = "study_goal_hours_per_day"
        const val KEY_FONT_SIZE = "font_size"

        const val KEY_STUDY_REMINDERS = "study_reminders"
        const val KEY_GOAL_UPDATES = "goal_updates"
        const val KEY_REVISION_ALERTS = "revision_alerts"
        const val KEY_TEST_RESULTS = "test_results"
        const val KEY_NEW_CONTENT = "new_content"

        val DEFAULT_USER_PREFERENCES = UserPreferencesEntity(
            userId = "",
            theme = "system",
            language = "en",
            notificationsEnabled = true,
            lastSyncTimestamp = null,
            studyGoalHoursPerDay = 2.0f,
            preferredSubjects = emptyList(),
            fontSize = "medium"
        )
    }

    private fun getCurrentUserId(): String? = auth.currentUser?.uid

    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val notificationPrefUpdates = kotlinx.coroutines.flow.MutableStateFlow(0)

    private fun prefKeyFor(userId: String, key: String) = "user_${userId}_$key"

    private suspend fun ensureUserAndPreferencesExist(userId: String): UserPreferencesEntity {
        var prefs = userPreferencesDao.getPreferencesSuspend(userId)
        if (prefs == null) {
            var userProfile = profileRepository.getUserProfileByIdDirectly(userId)
            if (userProfile == null) {
                Timber.d("Creating default profile for user $userId during preference ensure.")
                userProfile = UserProfile(
                    userId = userId,
                    displayName = auth.currentUser?.displayName ?: "New User",
                    email = auth.currentUser?.email ?: "",
                    photoUrl = auth.currentUser?.photoUrl?.toString(),
                    createdAt = System.currentTimeMillis(),
                    lastLogin = System.currentTimeMillis()
                )
                profileRepository.saveUserProfile(userProfile)
            }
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

        val currentPrefs = ensureUserAndPreferencesExist(actualUserId)
        when (key) {
            KEY_THEME -> {
                userPreferencesDao.upsertPreferences(currentPrefs.copy(theme = value.toString()))
                repositoryScope.launch {
                    firestoreRepository.updateUserPreference(actualUserId, "ui.$KEY_THEME", value.toString())
                }
            }
            KEY_LANGUAGE -> userPreferencesDao.upsertPreferences(currentPrefs.copy(language = value.toString()))
            KEY_NOTIFICATIONS_ENABLED -> userPreferencesDao.upsertPreferences(currentPrefs.copy(notificationsEnabled = value as Boolean))
            KEY_STUDY_GOAL_HOURS_PER_DAY -> {
                val hours = (value as Number).toFloat()
                userPreferencesDao.upsertPreferences(currentPrefs.copy(studyGoalHoursPerDay = hours))
            }
            KEY_FONT_SIZE -> userPreferencesDao.upsertPreferences(currentPrefs.copy(fontSize = value.toString()))
            PreferencesKeys.EXAM_TARGET.name, "exam_target" -> {
                val target = value.toString()
                appPrefs?.edit()?.putString(prefKeyFor(actualUserId, PreferencesKeys.EXAM_TARGET.name), target)?.apply()
                repositoryScope.launch {
                    firestoreRepository.updateUserPreference(actualUserId, "exam_target", target)
                }
            }
            PreferencesKeys.DAILY_GOAL_MINUTES.name, "daily_goal_minutes" -> {
                val minutes = (value as Number).toInt().coerceIn(30, 480)
                appPrefs?.edit()?.putInt(prefKeyFor(actualUserId, PreferencesKeys.DAILY_GOAL_MINUTES.name), minutes)?.apply()
                userPreferencesDao.upsertPreferences(currentPrefs.copy(studyGoalHoursPerDay = minutes / 60f))
                val profile = profileRepository.getUserProfileByIdDirectly(actualUserId)
                if (profile != null) {
                    profileRepository.saveUserProfile(profile.copy(dailyGoalMinutes = minutes))
                }
            }
            PreferencesKeys.WEEKLY_GOAL_HOURS.name, "weekly_goal_hours" -> {
                val hours = (value as Number).toInt().coerceIn(7, 56)
                appPrefs?.edit()?.putInt(prefKeyFor(actualUserId, PreferencesKeys.WEEKLY_GOAL_HOURS.name), hours)?.apply()
                val profile = profileRepository.getUserProfileByIdDirectly(actualUserId)
                if (profile != null) {
                    profileRepository.saveUserProfile(profile.copy(weeklyGoalHours = hours))
                }
            }
            KEY_STUDY_REMINDERS, KEY_GOAL_UPDATES, KEY_REVISION_ALERTS, KEY_TEST_RESULTS, KEY_NEW_CONTENT -> {
                appPrefs?.edit()?.putBoolean(prefKeyFor(actualUserId, key), value as Boolean)?.apply()
                notificationPrefUpdates.value = notificationPrefUpdates.value + 1
            }
            else -> {
                appPrefs?.edit()?.let { editor ->
                    when (value) {
                        is Boolean -> editor.putBoolean(prefKeyFor(actualUserId, key), value)
                        is Int -> editor.putInt(prefKeyFor(actualUserId, key), value)
                        is Long -> editor.putLong(prefKeyFor(actualUserId, key), value)
                        is Float -> editor.putFloat(prefKeyFor(actualUserId, key), value)
                        else -> editor.putString(prefKeyFor(actualUserId, key), value.toString())
                    }
                    editor.apply()
                }
            }
        }
    }

    suspend fun getPreference(userId: String? = null, key: String, defaultValue: Any): Any = withContext(Dispatchers.IO) {
        val actualUserId = userId ?: getCurrentUserId() ?: return@withContext defaultValue
        val prefs = userPreferencesDao.getPreferencesSuspend(actualUserId)
            ?: DEFAULT_USER_PREFERENCES.copy(userId = actualUserId)

        return@withContext when (key) {
            KEY_THEME -> prefs.theme
            KEY_LANGUAGE -> prefs.language
            KEY_NOTIFICATIONS_ENABLED -> prefs.notificationsEnabled
            KEY_STUDY_GOAL_HOURS_PER_DAY -> prefs.studyGoalHoursPerDay ?: (defaultValue as? Float ?: 2.0f)
            KEY_FONT_SIZE -> prefs.fontSize
            PreferencesKeys.EXAM_TARGET.name, "exam_target" -> {
                appPrefs?.getString(prefKeyFor(actualUserId, PreferencesKeys.EXAM_TARGET.name), null)
                    ?: defaultValue
            }
            PreferencesKeys.DAILY_GOAL_MINUTES.name, "daily_goal_minutes" -> {
                val stored = appPrefs?.getInt(prefKeyFor(actualUserId, PreferencesKeys.DAILY_GOAL_MINUTES.name), -1) ?: -1
                if (stored > 0) stored else {
                    profileRepository.getUserProfileByIdDirectly(actualUserId)?.dailyGoalMinutes?.takeIf { it > 0 }
                        ?: defaultValue
                }
            }
            PreferencesKeys.WEEKLY_GOAL_HOURS.name, "weekly_goal_hours" -> {
                val stored = appPrefs?.getInt(prefKeyFor(actualUserId, PreferencesKeys.WEEKLY_GOAL_HOURS.name), -1) ?: -1
                if (stored > 0) stored else {
                    profileRepository.getUserProfileByIdDirectly(actualUserId)?.weeklyGoalHours?.takeIf { it > 0 }
                        ?: defaultValue
                }
            }
            KEY_STUDY_REMINDERS, KEY_GOAL_UPDATES, KEY_REVISION_ALERTS, KEY_TEST_RESULTS, KEY_NEW_CONTENT -> {
                appPrefs?.getBoolean(prefKeyFor(actualUserId, key), defaultValue as? Boolean ?: true) ?: (defaultValue as? Boolean ?: true)
            }
            else -> {
                when (defaultValue) {
                    is Boolean -> appPrefs?.getBoolean(prefKeyFor(actualUserId, key), defaultValue) ?: defaultValue
                    is Int -> appPrefs?.getInt(prefKeyFor(actualUserId, key), defaultValue) ?: defaultValue
                    is Long -> appPrefs?.getLong(prefKeyFor(actualUserId, key), defaultValue) ?: defaultValue
                    is Float -> appPrefs?.getFloat(prefKeyFor(actualUserId, key), defaultValue) ?: defaultValue
                    else -> appPrefs?.getString(prefKeyFor(actualUserId, key), defaultValue.toString()) ?: defaultValue
                }
            }
        }
    }

    fun getUserPreferencesFlow(userId: String? = null): Flow<UserPreferencesEntity?> {
        val actualUserId = userId ?: getCurrentUserId()
        return actualUserId?.let { userPreferencesDao.getPreferences(it) } ?: flowOf(null)
    }

    fun getPreferencesByCategory(): Flow<Map<String, String>> = flowOf(emptyMap())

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
    }

    fun getNotificationsEnabledFlow(userId: String? = null): Flow<Boolean> {
        return getUserPreferencesFlow(userId).map { it?.notificationsEnabled ?: DEFAULT_USER_PREFERENCES.notificationsEnabled }
    }

    suspend fun syncPreferencesFromFirestore(userId: String) = withContext(Dispatchers.IO) {
        Timber.d("Attempting to sync preferences from Firestore for user $userId")
        try {
            val firestorePrefsResource = kotlinx.coroutines.withTimeoutOrNull(5000L) {
                firestoreRepository.getUserPreferencesFlow(userId).firstOrNull { it !is Resource.Loading }
            }
            if (firestorePrefsResource is Resource.Success) {
                val firestorePrefsMap = firestorePrefsResource.data
                if (firestorePrefsMap.isNotEmpty()) {
                    val localPrefs = ensureUserAndPreferencesExist(userId)
                    var updatedPrefs = localPrefs

                    firestorePrefsMap["ui.theme"]?.let { updatedPrefs = updatedPrefs.copy(theme = it) }
                    firestorePrefsMap["app.language"]?.let { updatedPrefs = updatedPrefs.copy(language = it) }
                    firestorePrefsMap["app.notifications_enabled"]?.let { updatedPrefs = updatedPrefs.copy(notificationsEnabled = it.toBoolean()) }
                    firestorePrefsMap["study.study_goal_hours_per_day"]?.let { value ->
                        value.toFloatOrNull()?.let { updatedPrefs = updatedPrefs.copy(studyGoalHoursPerDay = it) }
                    }
                    firestorePrefsMap["ui.font_size"]?.let { updatedPrefs = updatedPrefs.copy(fontSize = it) }
                    firestorePrefsMap["exam_target"]?.let {
                        appPrefs?.edit()?.putString(prefKeyFor(userId, PreferencesKeys.EXAM_TARGET.name), it)?.apply()
                    }

                    if (updatedPrefs != localPrefs) {
                        userPreferencesDao.upsertPreferences(updatedPrefs)
                        Timber.i("Synced preferences from Firestore to local DB for user $userId.")
                    }
                }
            } else if (firestorePrefsResource is Resource.Error) {
                Timber.e("Failed to fetch preferences from Firestore for user $userId: ${firestorePrefsResource.message}")
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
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
        val actualUserId = getCurrentUserId()
        return kotlinx.coroutines.flow.combine(
            getUserPreferencesFlow(actualUserId),
            notificationPrefUpdates
        ) { entity, _ ->
            val masterEnabled = entity?.notificationsEnabled ?: DEFAULT_USER_PREFERENCES.notificationsEnabled
            val uid = actualUserId
            NotificationPreferences(
                notificationsEnabled = masterEnabled,
                studyRemindersEnabled = if (uid != null) appPrefs?.getBoolean(prefKeyFor(uid, KEY_STUDY_REMINDERS), true) ?: true else true,
                goalUpdatesEnabled = if (uid != null) appPrefs?.getBoolean(prefKeyFor(uid, KEY_GOAL_UPDATES), true) ?: true else true,
                revisionAlertsEnabled = if (uid != null) appPrefs?.getBoolean(prefKeyFor(uid, KEY_REVISION_ALERTS), true) ?: true else true,
                testResultsEnabled = if (uid != null) appPrefs?.getBoolean(prefKeyFor(uid, KEY_TEST_RESULTS), true) ?: true else true,
                newContentEnabled = if (uid != null) appPrefs?.getBoolean(prefKeyFor(uid, KEY_NEW_CONTENT), true) ?: true else true
            )
        }
    }

    suspend fun updateNotificationPreference(key: String, enabled: Boolean) {
        when (key) {
            KEY_NOTIFICATIONS_ENABLED -> setPreference(key = KEY_NOTIFICATIONS_ENABLED, value = enabled)
            KEY_STUDY_REMINDERS, KEY_GOAL_UPDATES, KEY_REVISION_ALERTS, KEY_TEST_RESULTS, KEY_NEW_CONTENT -> {
                setPreference(key = key, value = enabled)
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
        userProfileDao.upsertProfile(entity)
    }

    override suspend fun syncProfileFromFirestore(userId: String): UserProfile? {
        Timber.d("FirebaseProfileRepo: Attempting to sync profile from Firestore for userId: $userId")
        if (userId.isEmpty()) {
            Timber.w("FirebaseProfileRepo: userId is empty, cannot sync.")
            return null
        }

        return try {
            val existingLocal = userProfileDao.getProfileSuspend(userId)?.let { userProfileMapper.mapToDomain(it) }
            val documentSnapshot = firestore.collection("users").document(userId).get().await()

            if (documentSnapshot.exists()) {
                val firestoreData = documentSnapshot.data
                if (firestoreData != null) {
                    val userProfile = UserProfile(
                        userId = userId,
                        displayName = (firestoreData["displayName"] as? String)
                            ?: (firestoreData["display_name"] as? String)
                            ?: (firestoreData["name"] as? String)
                            ?: existingLocal?.displayName.orEmpty(),
                        email = (firestoreData["email"] as? String)
                            ?: existingLocal?.email.orEmpty(),
                        photoUrl = (firestoreData["photoUrl"] as? String)
                            ?: (firestoreData["profile_image_url"] as? String)
                            ?: existingLocal?.photoUrl,
                        createdAt = extractLongTimestamp(firestoreData["createdAt"] ?: firestoreData["created_at"] ?: firestoreData["joinDate"])
                            ?: existingLocal?.createdAt
                            ?: System.currentTimeMillis(),
                        lastLogin = extractLongTimestamp(firestoreData["lastLogin"] ?: firestoreData["last_active"] ?: firestoreData["lastActive"])
                            ?: existingLocal?.lastLogin
                            ?: System.currentTimeMillis(),
                        bio = (firestoreData["bio"] as? String) ?: existingLocal?.bio,
                        phoneNumber = (firestoreData["phoneNumber"] as? String) ?: existingLocal?.phoneNumber,
                        examType = (firestoreData["examType"] as? String)
                            ?: (firestoreData["exam_type"] as? String)
                            ?: existingLocal?.examType,
                        targetYear = ((firestoreData["targetYear"] ?: firestoreData["target_year"]) as? Number)?.toInt()
                            ?: existingLocal?.targetYear,
                        attemptNumber = ((firestoreData["attemptNumber"] ?: firestoreData["attempt_number"]) as? Number)?.toInt()
                            ?: existingLocal?.attemptNumber,
                        optionalSubject = (firestoreData["optionalSubject"] as? String)
                            ?: (firestoreData["optional_subject"] as? String)
                            ?: existingLocal?.optionalSubject,
                        preparationStage = (firestoreData["preparationStage"] as? String)
                            ?: (firestoreData["preparation_stage"] as? String)
                            ?: existingLocal?.preparationStage
                            ?: "Beginner",
                        dailyGoalMinutes = ((firestoreData["dailyGoalMinutes"] ?: firestoreData["daily_goal_minutes"]) as? Number)?.toInt()
                            ?: existingLocal?.dailyGoalMinutes
                            ?: 120,
                        weeklyGoalHours = ((firestoreData["weeklyGoalHours"] ?: firestoreData["weekly_goal_hours"]) as? Number)?.toInt()
                            ?: existingLocal?.weeklyGoalHours
                            ?: 14,
                        streakDays = ((firestoreData["streakDays"] ?: firestoreData["study_streak"]) as? Number)?.toInt()
                            ?: existingLocal?.streakDays
                            ?: 0,
                        totalStudyHours = ((firestoreData["totalStudyHours"] ?: firestoreData["total_study_time"]) as? Number)?.toInt()
                            ?: existingLocal?.totalStudyHours
                            ?: 0,
                        questionsAttempted = ((firestoreData["questionsAttempted"] ?: firestoreData["questions_attempted"]) as? Number)?.toInt()
                            ?: existingLocal?.questionsAttempted
                            ?: 0,
                        testsCompleted = ((firestoreData["testsCompleted"] ?: firestoreData["tests_completed"]) as? Number)?.toInt()
                            ?: existingLocal?.testsCompleted
                            ?: 0,
                        notificationsEnabled = (firestoreData["notificationsEnabled"] as? Boolean)
                            ?: existingLocal?.notificationsEnabled
                            ?: true,
                        dailyReminderTime = (firestoreData["dailyReminderTime"] as? String)
                            ?: existingLocal?.dailyReminderTime,
                        weeklyReportEnabled = (firestoreData["weeklyReportEnabled"] as? Boolean)
                            ?: existingLocal?.weeklyReportEnabled
                            ?: false,
                        darkModeEnabled = (firestoreData["darkModeEnabled"] as? Boolean)
                            ?: existingLocal?.darkModeEnabled
                            ?: false,
                        appTheme = (firestoreData["appTheme"] as? String)
                            ?: existingLocal?.appTheme
                            ?: "system"
                    )
                    userProfileDao.upsertProfile(userProfileMapper.mapToEntity(userProfile))
                    userProfile
                } else {
                    existingLocal
                }
            } else {
                existingLocal
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e, "FirebaseProfileRepo: Error syncing profile from Firestore for userId: $userId")
            null
        }
    }

    private fun extractLongTimestamp(value: Any?): Long? {
        return when (value) {
            is Number -> value.toLong()
            is com.google.firebase.Timestamp -> value.toDate().time
            is java.util.Date -> value.time
            else -> null
        }
    }
}

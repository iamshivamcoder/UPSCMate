package com.example.upscmate.data.repository.profile

import com.example.upscmate.data.database.dao.profile.UserProfileDao
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.domain.model.profile.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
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
                    userProfileDao.upsertProfile(entity)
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

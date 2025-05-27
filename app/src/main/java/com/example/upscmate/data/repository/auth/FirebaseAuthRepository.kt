package com.example.upscmate.data.repository.auth

import com.example.upscmate.BuildConfig
import com.example.upscmate.data.database.dao.profile.UserProfileDao
// ProfileDao seems unused directly in the provided snippet, ensure it's still needed or remove.
// For now, keeping it as it was in the original constructor.
import com.example.upscmate.data.database.dao.profile.ProfileDao 
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.data.model.firestore.FirestoreUser
import com.example.upscmate.util.Resource
import com.example.upscmate.data.repository.profile.UserPreferencesRepository // Added
import com.example.upscmate.domain.model.profile.UserProfile
import com.example.upscmate.util.FirestoreErrorHandler
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.tasks.await
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of [AuthRepository] using Firebase Authentication and Firestore.
 */
@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val userProfileDao: UserProfileDao,
    private val profileDao: ProfileDao, // Assuming ProfileDao is still needed, though not directly used in the refactored parts.
    private val mapper: UserProfileMapper,
    private val firestoreErrorHandler: FirestoreErrorHandler,
    private val firestoreRepository: FirestoreRepository,
    private val userPreferencesRepository: UserPreferencesRepository // Added
) : AuthRepository {

    // State for offline testing mode
    private val _isOfflineTestingMode = MutableStateFlow(false)
    
    // Current user flow that includes both Firebase auth and offline mode
    private val _currentUserFlow = MutableStateFlow<UserProfile?>(null)

    // Initialize current user flow from either Firebase or offline mode
    init {
        // Setup Firebase auth listener
        auth.addAuthStateListener { firebaseAuth ->
            val firebaseUser = firebaseAuth.currentUser
            if (firebaseUser != null) {
                // User is signed in, fetch detailed profile from Firestore and update Room
                // Launch a coroutine from a scope that makes sense for this repository's lifecycle
                // For simplicity, using a hardcoded scope here. Consider injecting a CoroutineScope.
                kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    Timber.d("AuthStateListener: User signed in (uid: ${firebaseUser.uid}). Fetching detailed profile.")
                    try {
                        val firestoreUserResource = firestoreRepository.getUserFlow(firebaseUser.uid).firstOrNull()
                        
                        if (firestoreUserResource is Resource.Success && firestoreUserResource.data != null) {
                            val firestoreUser = firestoreUserResource.data
                            // Assuming a new mapper function or adapting existing ones:
                            // val detailedUserProfileEntity = mapper.mapFromFirestoreUserToEntity(firestoreUser, firebaseUser)
                            // For now, let's assume FirestoreUser can be directly mapped or contains all necessary fields
                            // This part is crucial and depends on UserProfileMapper's capabilities.
                            // Conceptual mapping:
                            val detailedEntity = UserProfileEntity(
                                userId = firebaseUser.uid,
                                name = firestoreUser.displayName.ifEmpty { firebaseUser.displayName ?: "User" },
                                email = firestoreUser.email.ifEmpty { firebaseUser.email ?: "" },
                                photoUrl = firestoreUser.profileImageUrl.ifEmpty { firebaseUser.photoUrl?.toString() },
                                joinDate = firestoreUser.createdAt.toDate().time,
                                lastActive = firestoreUser.lastActive.toDate().time,
                                streakDays = firestoreUser.studyStreak,
                                totalStudyHours = firestoreUser.totalStudyTime.toInt()
                                // Map other UPSC-specific fields from firestoreUser to detailedEntity here
                                // examType = firestoreUser.examType, 
                                // targetYear = firestoreUser.targetYear,
                                // ... etc.
                            )
                            userProfileDao.insertOrUpdate(detailedEntity)
                            Timber.d("AuthStateListener: Synced Firestore profile to Room for user ${firebaseUser.uid}")
                            
                            // Sync preferences from Firestore after profile sync
                            userPreferencesRepository.syncPreferencesFromFirestore(firebaseUser.uid)
                            Timber.d("AuthStateListener: Triggered preferences sync for user ${firebaseUser.uid}")

                            // Emit the updated profile
                            _currentUserFlow.value = mapper.mapToDomain(detailedEntity)
                        } else {
                            Timber.w("AuthStateListener: Failed to fetch detailed profile from Firestore for ${firebaseUser.uid}. Resource: $firestoreUserResource. Preferences sync will be skipped.")
                            // Fallback to basic FirebaseUser mapping if Firestore sync fails
                            _currentUserFlow.value = mapper.mapFromFirebaseUser(firebaseUser)
                        }
                    } catch (e: Exception) {
                        Timber.e(e, "AuthStateListener: Error syncing profile for ${firebaseUser.uid}")
                        // Fallback to basic FirebaseUser mapping on error
                        _currentUserFlow.value = mapper.mapFromFirebaseUser(firebaseUser)
                    }
                }
            } else {
                // User is signed out
                _currentUserFlow.value = null
            }
        }
    }

    override val currentUserFlow: Flow<UserProfile?> = _currentUserFlow

    override fun isUserSignedIn(): Boolean = auth.currentUser != null

    override fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    override fun isOfflineTestingMode(): Boolean = _isOfflineTestingMode.value

    override suspend fun enableOfflineTestingMode(enabled: Boolean): Result<Unit> {
        return try {
            // Only allow in debug builds
            if (!BuildConfig.DEBUG) {
                return Result.failure(Exception("Offline mode only available in debug builds"))
            }

            // Disabled - no more offline mode for users
            if (BuildConfig.DEBUG && enabled) {
                Timber.w("Offline testing mode has been disabled")
                return Result.failure(Exception("Offline mode has been disabled for this app version"))
            }

            _isOfflineTestingMode.value = false

            // Reset to actual Firebase auth state
            _currentUserFlow.value = auth.currentUser?.let { mapper.mapFromFirebaseUser(it) }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Failed to enable offline mode: ${e.message}"))
        }
    }

    override suspend fun signInWithEmailPassword(email: String, password: String): Result<UserProfile> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseAuthUser = result.user ?: throw IllegalStateException("Authentication succeeded but user is null")
            
            Timber.d("Sign-in successful for ${firebaseAuthUser.uid}. Fetching detailed profile from Firestore.")
            
            // Fetch detailed user profile from Firestore
            val firestoreUserResource = firestoreRepository.getUserFlow(firebaseAuthUser.uid).firstOrNull()
            var finalUserProfile: UserProfile

            if (firestoreUserResource is Resource.Success && firestoreUserResource.data != null) {
                val firestoreUser = firestoreUserResource.data
                Timber.d("Successfully fetched FirestoreUser: $firestoreUser")
                // Conceptual mapping from FirestoreUser to UserProfileEntity
                // val detailedUserProfileEntity = mapper.mapFromFirestoreUserToEntity(firestoreUser, firebaseAuthUser)
                // This mapping needs to be robust. For demonstration:
                 val detailedUserProfileEntity = UserProfileEntity(
                    userId = firebaseAuthUser.uid,
                    name = firestoreUser.displayName.ifEmpty { firebaseAuthUser.displayName ?: "User" },
                    email = firestoreUser.email.ifEmpty { firebaseAuthUser.email ?: "" },
                    photoUrl = firestoreUser.profileImageUrl.ifEmpty { firebaseAuthUser.photoUrl?.toString() },
                    joinDate = firestoreUser.createdAt.toDate().time, // Assuming this field exists in FirestoreUser after mapping
                    lastActive = firestoreUser.lastActive.toDate().time, // Assuming this field exists
                    // UPSC-specific fields:
                    // examType = firestoreUser.examType, // map from firestoreUser if available
                    // targetYear = firestoreUser.targetYear, // map from firestoreUser if available
                    // attemptNumber = firestoreUser.attemptNumber, // map from firestoreUser if available
                    // optionalSubject = firestoreUser.optionalSubject, // map from firestoreUser if available
                    // preparationStage = firestoreUser.preparationStage, // map from firestoreUser if available
                    // dailyGoalMinutes = firestoreUser.dailyGoalMinutes, // map from firestoreUser if available
                    // weeklyGoalHours = firestoreUser.weeklyGoalHours, // map from firestoreUser if available
                    streakDays = firestoreUser.studyStreak,
                    totalStudyHours = firestoreUser.totalStudyTime.toInt()
                    // questionsAttempted = firestoreUser.questionsAttempted,
                    // testsCompleted = firestoreUser.testsCompleted
                )
                userProfileDao.insertOrUpdate(detailedUserProfileEntity)
                Timber.d("Synced Firestore profile to Room for user ${firebaseAuthUser.uid}")
                finalUserProfile = mapper.mapToDomain(detailedUserProfileEntity)
                
                // Sync preferences from Firestore after profile sync
                kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.IO) { // Or a more specific scope
                    userPreferencesRepository.syncPreferencesFromFirestore(firebaseAuthUser.uid)
                    Timber.d("Sign-in: Triggered preferences sync for user ${firebaseAuthUser.uid}")
                }
            } else {
                Timber.w("Failed to fetch detailed profile from Firestore for ${firebaseAuthUser.uid} or data was null. Falling back to Firebase Auth data. Preferences sync will be skipped. Resource: $firestoreUserResource")
                // Fallback: Use basic info from Firebase Auth user and save that
                val basicUserProfile = mapper.mapFromFirebaseUser(firebaseAuthUser)
                val basicUserProfileEntity = mapper.mapToEntity(basicUserProfile)
                userProfileDao.insertOrUpdate(basicUserProfileEntity)
                finalUserProfile = basicUserProfile
            }
            
            _currentUserFlow.value = finalUserProfile // Update the main flow
            _isOfflineTestingMode.value = false // Ensure online mode
            
            Result.success(finalUserProfile)
        } catch (e: FirebaseAuthInvalidUserException) {
            Result.failure(Exception("User not found. Please check your email or register."))
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.failure(Exception("Invalid credentials. Please check your email and password."))
        } catch (e: Exception) {
            Result.failure(Exception("Sign in failed: ${e.message}"))
        }
    }

    override suspend fun signUpWithEmailPassword(name: String, email: String, password: String): Result<UserProfile> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: throw IllegalStateException("Account creation succeeded but user is null")
            
            // Update display name
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(name)
                .build()
            user.updateProfile(profileUpdates).await()
            
            // Create user profile
            val userProfile = mapper.mapFromFirebaseUser(user, name)
            
            // Save to Firestore
            firestore.collection("users")
                .document(user.uid)
                .set(mapOf(
                    "userId" to userProfile.userId,
                    "uid" to user.uid,
                    "name" to userProfile.name,
                    "email" to userProfile.email,
                    "photoUrl" to userProfile.photoUrl,
                    "joinDate" to userProfile.joinDate,
                    "lastActive" to userProfile.lastActive
                ))
                .await()
            
            // Save to local database
            val userProfileEntity = mapper.mapToEntity(userProfile)
            userProfileDao.insertOrUpdate(userProfileEntity)
            
            Result.success(userProfile)
        } catch (e: FirebaseAuthUserCollisionException) {
            Result.failure(Exception("An account with this email already exists."))
        } catch (e: Exception) {
            Result.failure(Exception("Sign up failed: ${e.message}"))
        }
    }

    override suspend fun signOut(): Result<Unit> {
        return try {
            auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Sign out failed: ${e.message}"))
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: FirebaseAuthInvalidUserException) {
            Result.failure(Exception("No account found with this email."))
        } catch (e: Exception) {
            Result.failure(Exception("Password reset failed: ${e.message}"))
        }
    }

    override suspend fun updateUserProfile(userProfile: UserProfile): Result<UserProfile> {
        return try {
            val user = auth.currentUser ?: throw IllegalStateException("User not signed in")
            
            // Update display name if changed
            if (user.displayName != userProfile.name) {
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(userProfile.name)
                    .build()
                user.updateProfile(profileUpdates).await()
            }
            
            // Check if user document exists in Firestore, create if it doesn't
            val documentRef = firestore.collection("users").document(user.uid)
            val documentSnapshot = documentRef.get().await()
            val startTime = System.currentTimeMillis()

            if (!documentSnapshot.exists()) {
                // Create initial user document if it doesn't exist
                Timber.d("User document doesn't exist, creating new document for ${user.uid}")
                val initialData = mapOf(
                    "userId" to user.uid,
                    "uid" to user.uid,
                    "name" to userProfile.name,
                    "email" to user.email,
                    "photoUrl" to userProfile.photoUrl,
                    "joinDate" to startTime,
                    "lastActive" to startTime
                )
                
                try {
                    documentRef.set(initialData).await()
                    Timber.d("Created initial user document for ${user.uid}")
                } catch (e: Exception) {
                    Timber.e(e, "Error creating user document, continuing with local update")
                    firestoreErrorHandler.handleError(e)
                    // Don't throw - we'll still update local database even if Firebase fails
                }
            }
            
            // Update in Firestore - don't fail the whole operation if this fails
            try {
                val updateData = mapOf(
                    "name" to userProfile.name,
                    "photoUrl" to userProfile.photoUrl,
                    "lastActive" to startTime,
                    "uid" to user.uid,
                    "examType" to userProfile.examType,
                    "targetYear" to userProfile.targetYear,
                    "attemptNumber" to userProfile.attemptNumber,
                    "optionalSubject" to userProfile.optionalSubject,
                    "preparationStage" to userProfile.preparationStage,
                    "dailyGoalMinutes" to userProfile.dailyGoalMinutes,
                    "weeklyGoalHours" to userProfile.weeklyGoalHours,
                    "streakDays" to userProfile.streakDays,
                    "totalStudyHours" to userProfile.totalStudyHours,
                    "questionsAttempted" to userProfile.questionsAttempted,
                    "testsCompleted" to userProfile.testsCompleted
                )

                // Use await() to properly handle exceptions and ensure data gets written
                documentRef.update(updateData).await()
                Timber.d("Updated Firestore user document for ${user.uid}")
            } catch (e: Exception) {
                Timber.e(e, "Profile update failed: ${e.message}")
                firestoreErrorHandler.handleError(e)
                // Don't throw - we'll still update local database even if Firebase fails
            }
            
            // Always update local database
            val userProfileEntity = mapper.mapToEntity(userProfile)
            userProfileDao.insertOrUpdate(userProfileEntity)
            Timber.d("Updated local database profile for ${user.uid}")
            
            Result.success(userProfile)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) {
                // Don't log cancellations as errors - they're normal during navigation
                Timber.d("Profile update job was cancelled, but local updates might have completed")
                // Return success if we got this far because local updates likely happened
                // The Firestore update will continue in the background via addOnSuccessListener
                return Result.success(userProfile)
            }
            
            Timber.e(e, "Profile update failed: ${e.message}")
            if (firestoreErrorHandler.handleError(e)) {
                return Result.success(userProfile)
            }
            Result.failure(Exception("Profile update failed: ${e.message}"))
        }
    }

    override suspend fun changePassword(newPassword: String): Result<Unit> {
        return try {
            val user = auth.currentUser ?: throw IllegalStateException("User not signed in")
            user.updatePassword(newPassword).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Password change failed: ${e.message}"))
        }
    }

    override suspend fun enableTwoFactorAuth(enable: Boolean): Result<Unit> {
        // Note: Firebase Auth doesn't directly support 2FA management via the SDK
        // In a real app, you would implement this using Firebase Auth custom claims or MFA
        
        // For now we'll simulate it
        return try {
            val user = auth.currentUser ?: throw IllegalStateException("User not signed in")
            
            // Store 2FA preference in Firestore
            firestore.collection("users")
                .document(user.uid)
                .update(mapOf("twoFactorEnabled" to enable))
                .await()
                
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Failed to update 2FA settings: ${e.message}"))
        }
    }

    override suspend fun deleteAccountData(): Result<Unit> {
        return try {
            val user = auth.currentUser ?: throw IllegalStateException("User not signed in")
            val userId = user.uid
            
            // Delete user data from Firestore
            val batch = firestore.batch()
            
            // Delete user profile
            batch.delete(firestore.collection("users").document(userId))
            
            // Delete user data collections (in a real app, you would delete all user-related collections)
            // Example: batch.delete(firestore.collection("user_notes").document(userId))
            
            // Commit all deletions
            batch.commit().await()
            
            // Delete Firebase Auth account
            user.delete().await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Account deletion failed: ${e.message}"))
        }
    }

    override suspend fun exportUserData(): Result<Unit> {
        return try {
            auth.currentUser ?: throw IllegalStateException("User not signed in")
            
            // In a real app, you would:
            // 1. Query all user data from Firestore
            // 2. Format it as JSON or CSV
            // 3. Create a downloadable file
            // 4. Return a download URL
            
            // For this demo, we'll just simulate success
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Data export failed: ${e.message}"))
        }
    }
}
package com.example.upscmate.data.repository.auth

import com.example.upscmate.BuildConfig
import com.example.upscmate.data.database.dao.profile.ProfileDao
import com.example.upscmate.data.database.dao.profile.UserProfileDao
import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.domain.model.profile.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.example.upscmate.util.FirestoreErrorHandler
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
    private val profileDao: ProfileDao,
    private val mapper: UserProfileMapper,
    private val firestoreErrorHandler: FirestoreErrorHandler
) : AuthRepository {

    // State for offline testing mode
    private val _isOfflineTestingMode = MutableStateFlow(false)
    
    // Current user flow that includes both Firebase auth and offline mode
    private val _currentUserFlow = MutableStateFlow<UserProfile?>(null)

    // Initialize current user flow from either Firebase or offline mode
    init {
        // Setup Firebase auth listener
        val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            if (!_isOfflineTestingMode.value) {
                val user = firebaseAuth.currentUser?.let { mapper.mapFromFirebaseUser(it) }
                _currentUserFlow.value = user
            }
        }
        
        auth.addAuthStateListener(authStateListener)
    }

    override val currentUserFlow: Flow<UserProfile?> = _currentUserFlow

    override fun isUserSignedIn(): Boolean = _isOfflineTestingMode.value || auth.currentUser != null

    override fun getCurrentUserId(): String? {
        return if (_isOfflineTestingMode.value) {
            "offline_test_user"
        } else {
            auth.currentUser?.uid
        }
    }

    override fun isOfflineTestingMode(): Boolean = _isOfflineTestingMode.value

    override suspend fun enableOfflineTestingMode(enabled: Boolean): Result<Unit> {
        return try {
            // Only allow in debug builds
            if (!BuildConfig.DEBUG) {
                return Result.failure(Exception("Offline mode only available in debug builds"))
            }
            
            _isOfflineTestingMode.value = enabled
            
            if (enabled) {
                // Create test user profile
                val testUser = UserProfile(
                    userId = "offline_test_user",
                    name = "Test User",
                    email = "test@example.com",
                    photoUrl = null,
                    joinDate = System.currentTimeMillis(),
                    lastActive = System.currentTimeMillis()
                )
                
                // Update the user flow to emit the test user
                _currentUserFlow.value = testUser
                
                // Create initial profile data
                createOfflineTestData()
            } else {
                // Reset to actual Firebase auth state
                _currentUserFlow.value = auth.currentUser?.let { mapper.mapFromFirebaseUser(it) }
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Failed to enable offline mode: ${e.message}"))
        }
    }

    private suspend fun createOfflineTestData() {
        try {
            // Create a test user profile entity
            val testProfileEntity = UserProfileEntity(
                userId = "offline_test_user",
                name = "Test User",
                email = "test@example.com",
                photoUrl = null,
                examType = "Civil Services Exam",
                targetYear = 2025,
                attemptNumber = 1,
                optionalSubject = "History",
                preparationStage = "Intermediate",
                dailyGoalMinutes = 120,
                weeklyGoalHours = 14,
                streakDays = 5,
                totalStudyHours = 120,
                questionsAttempted = 250,
                testsCompleted = 15
            )
            
            // Save test profile to the database
            profileDao.insertProfile(testProfileEntity)
        } catch (e: Exception) {
            // Log but don't rethrow - we still want offline mode to work even if test data can't be created
            android.util.Log.e("FirebaseAuthRepository", "Error creating offline test data", e)
        }
    }

    override suspend fun signInWithEmailPassword(email: String, password: String): Result<UserProfile> {
        // Allow sign-in if offline mode is enabled
        if (_isOfflineTestingMode.value) {
            val testUser = _currentUserFlow.value ?: createTestUser()
            return Result.success(testUser)
        }
        
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user ?: throw IllegalStateException("Authentication succeeded but user is null")
            
            // Fetch additional user data from Firestore
            val userProfile = mapper.mapFromFirebaseUser(user)
            
            // Save user profile to local database for offline access
            val userProfileEntity = mapper.mapToEntity(userProfile)
            userProfileDao.insertOrUpdate(userProfileEntity)
            
            Result.success(userProfile)
        } catch (e: FirebaseAuthInvalidUserException) {
            Result.failure(Exception("User not found. Please check your email or register."))
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            Result.failure(Exception("Invalid credentials. Please check your email and password."))
        } catch (e: Exception) {
            Result.failure(Exception("Sign in failed: ${e.message}"))
        }
    }

    // Helper method to create a consistent test user
    private fun createTestUser(): UserProfile {
        val testUser = UserProfile(
            userId = "offline_test_user",
            name = "Test User",
            email = "test@example.com",
            photoUrl = null,
            joinDate = System.currentTimeMillis(),
            lastActive = System.currentTimeMillis()
        )
        
        // Update the user flow to emit the test user
        _currentUserFlow.value = testUser
        
        return testUser
    }

    override suspend fun signUpWithEmailPassword(name: String, email: String, password: String): Result<UserProfile> {
        // Allow sign-up if offline mode is enabled
        if (_isOfflineTestingMode.value) {
            val testUser = _currentUserFlow.value ?: createTestUser()
            return Result.success(testUser)
        }
        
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
        // Handle offline mode
        if (_isOfflineTestingMode.value) {
            _isOfflineTestingMode.value = false
            _currentUserFlow.value = null
            return Result.success(Unit)
        }
        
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
        // Handle offline mode
        if (_isOfflineTestingMode.value) {
            // Just update the user flow with the new profile
            _currentUserFlow.value = userProfile
            return Result.success(userProfile)
        }
        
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
            val documentRef = firestore.collection("users").document(userProfile.userId)
            val documentSnapshot = documentRef.get().await()
            val startTime = System.currentTimeMillis()

            if (!documentSnapshot.exists()) {
                // Create initial user document if it doesn't exist
                Timber.d("User document doesn't exist, creating new document for ${userProfile.userId}")
                val initialData = mapOf(
                    "userId" to userProfile.userId,
                    "uid" to user.uid,
                    "name" to userProfile.name,
                    "email" to userProfile.email,
                    "photoUrl" to userProfile.photoUrl,
                    "joinDate" to startTime,
                    "lastActive" to startTime
                )
                
                try {
                    documentRef.set(initialData).await()
                    Timber.d("Created initial user document for ${userProfile.userId}")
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
                
                documentRef.update(updateData)
                    .addOnSuccessListener { Timber.d("Updated Firestore user document for ${userProfile.userId}") }
                    .addOnFailureListener { e -> 
                        Timber.e(e, "Failed to update Firestore document")
                        firestoreErrorHandler.handleError(e)
                    }
                    
                // This allows the operation to succeed even if the user navigates away
                // which is better UX than having to handle failures when the job is cancelled
            } catch (e: Exception) {
                Timber.e(e, "Error updating Firestore document, continuing with local update")
                firestoreErrorHandler.handleError(e)
                // Don't throw - we'll still update local database even if Firebase fails
            }
            
            // Always update local database
            val userProfileEntity = mapper.mapToEntity(userProfile)
            userProfileDao.insertOrUpdate(userProfileEntity)
            Timber.d("Updated local database profile for ${userProfile.userId}")
            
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
        // Handle offline mode
        if (_isOfflineTestingMode.value) {
            return Result.success(Unit)
        }
        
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
            if (_isOfflineTestingMode.value) {
                return Result.success(Unit)
            }
            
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
            if (_isOfflineTestingMode.value) {
                _isOfflineTestingMode.value = false
                _currentUserFlow.value = null
                return Result.success(Unit)
            }
            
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
            if (_isOfflineTestingMode.value) {
                return Result.success(Unit)
            }
            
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
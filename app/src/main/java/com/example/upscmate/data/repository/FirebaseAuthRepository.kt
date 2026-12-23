package com.example.upscmate.data.repository

import com.example.upscmate.BuildConfig
import com.example.upscmate.data.database.dao.profile.UserMappingDao
import com.example.upscmate.data.database.dao.profile.UserPreferencesDao
import com.example.upscmate.data.database.dao.profile.UserProfileDao
import com.example.upscmate.data.preferences.LoginHistoryStore
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.data.repository.profile.UserPreferencesRepository
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.domain.model.profile.UserProfile
import com.example.upscmate.util.FirestoreErrorHandler
import com.example.upscmate.util.Resource
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of [AuthRepository] using Firebase Authentication, Firestore, and Room.
 */
@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val userProfileDao: UserProfileDao,
    private val userPreferencesDao: UserPreferencesDao,
    private val userMappingDao: UserMappingDao,
    private val mapper: UserProfileMapper,
    private val firestoreErrorHandler: FirestoreErrorHandler,
    private val firestoreRepository: FirestoreRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val loginHistoryStore: LoginHistoryStore,
    private val firebaseStorage: FirebaseStorage
) : AuthRepository {

    private val repositoryScope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO + CoroutineExceptionHandler { _, throwable ->
            Timber.e(throwable, "Uncaught exception in FirebaseAuthRepository scope")
        }
    )

    private val _isOfflineTestingMode = MutableStateFlow(false)
    // Seed synchronously from auth.currentUser to avoid cold-start Login flash
    private val _currentUserFlow = MutableStateFlow(
        auth.currentUser?.let { mapper.mapFromFirebaseUser(it) }
    )

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val firebaseUser = firebaseAuth.currentUser
        if (firebaseUser != null) {
            // Immediately reflect cached Auth user while syncing Room/Firestore in background
            repositoryScope.launch {
                try {
                    val existingLocal = userProfileDao.getProfileSuspend(firebaseUser.uid)
                        ?.let { mapper.mapToDomain(it) }
                    if (existingLocal != null) {
                        _currentUserFlow.value = existingLocal
                    } else if (_currentUserFlow.value?.userId != firebaseUser.uid) {
                        _currentUserFlow.value = mapper.mapFromFirebaseUser(firebaseUser)
                    }

                    val firestoreBasicUserResource = withTimeoutOrNull(5000L) {
                        firestoreRepository.getBasicUserFlow(firebaseUser.uid)
                            .firstOrNull { it !is Resource.Loading }
                    }

                    if (firestoreBasicUserResource is Resource.Success) {
                        val basic = firestoreBasicUserResource.data
                        val merged = (existingLocal ?: mapper.mapFromFirebaseUser(firebaseUser)).copy(
                            displayName = basic.displayName.ifBlank {
                                existingLocal?.displayName?.ifBlank { null }
                                    ?: firebaseUser.displayName ?: "User"
                            },
                            email = basic.email.ifBlank {
                                existingLocal?.email?.ifBlank { null }
                                    ?: firebaseUser.email.orEmpty()
                            },
                            photoUrl = basic.profileImageUrl.ifBlank {
                                existingLocal?.photoUrl ?: firebaseUser.photoUrl?.toString()
                            },
                            createdAt = existingLocal?.createdAt ?: basic.createdAt.time,
                            lastLogin = basic.lastActive.time
                        )
                        userProfileDao.upsertProfile(mapper.mapToEntity(merged))
                        userPreferencesRepository.syncPreferencesFromFirestore(firebaseUser.uid)
                        _currentUserFlow.value = merged
                    } else if (existingLocal == null) {
                        val fallback = mapper.mapFromFirebaseUser(firebaseUser)
                        userProfileDao.upsertProfile(mapper.mapToEntity(fallback))
                        _currentUserFlow.value = fallback
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Timber.e(e, "AuthStateListener: Error syncing profile for ${firebaseUser.uid}")
                    if (_currentUserFlow.value == null) {
                        _currentUserFlow.value = mapper.mapFromFirebaseUser(firebaseUser)
                    }
                }
            }
        } else {
            _currentUserFlow.value = null
        }
    }

    init {
        auth.addAuthStateListener(authStateListener)
    }

    override val currentUserFlow: Flow<UserProfile?> = _currentUserFlow

    override fun isUserSignedIn(): Boolean = auth.currentUser != null

    override fun getCurrentUserId(): String? = auth.currentUser?.uid

    override fun getCurrentUserEmail(): String? =
        auth.currentUser?.email ?: _currentUserFlow.value?.email?.takeIf { it.isNotBlank() }

    override fun getEnrolledMfaFactorCount(): Int =
        runCatching { auth.currentUser?.multiFactor?.enrolledFactors?.size ?: 0 }.getOrDefault(0)

    override fun isOfflineTestingMode(): Boolean = _isOfflineTestingMode.value

    override suspend fun enableOfflineTestingMode(enabled: Boolean): Result<Unit> {
        return try {
            if (!BuildConfig.DEBUG) {
                return Result.failure(Exception("Offline mode only available in debug builds"))
            }
            if (enabled) {
                Timber.w("Offline testing mode has been disabled")
                return Result.failure(Exception("Offline mode has been disabled for this app version"))
            }
            _isOfflineTestingMode.value = false
            _currentUserFlow.value = auth.currentUser?.let { mapper.mapFromFirebaseUser(it) }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Failed to enable offline mode: ${e.message}"))
        }
    }

    override suspend fun signInWithEmailPassword(email: String, password: String): Result<UserProfile> {
        return try {
            val trimmedEmail = email.trim()
            val result = auth.signInWithEmailAndPassword(trimmedEmail, password).await()
            val firebaseUser = result.user
                ?: throw IllegalStateException("Authentication succeeded but user is null")

            val existingLocal = userProfileDao.getProfileSuspend(firebaseUser.uid)
                ?.let { mapper.mapToDomain(it) }

            val firestoreUserResource = withTimeoutOrNull(5000L) {
                firestoreRepository.getUserFlow(firebaseUser.uid)
                    .firstOrNull { it !is Resource.Loading }
            }

            val finalProfile = if (firestoreUserResource is Resource.Success) {
                val remote = firestoreUserResource.data
                (existingLocal ?: mapper.mapFromFirebaseUser(firebaseUser)).copy(
                    displayName = remote.displayName.ifBlank {
                        existingLocal?.displayName?.ifBlank { null }
                            ?: firebaseUser.displayName ?: "User"
                    },
                    email = remote.email.ifBlank {
                        existingLocal?.email?.ifBlank { null }
                            ?: firebaseUser.email.orEmpty()
                    },
                    photoUrl = remote.profileImageUrl.ifBlank {
                        existingLocal?.photoUrl ?: firebaseUser.photoUrl?.toString()
                    },
                    createdAt = existingLocal?.createdAt ?: remote.createdAt.toDate().time,
                    lastLogin = System.currentTimeMillis()
                )
            } else {
                (existingLocal ?: mapper.mapFromFirebaseUser(firebaseUser)).copy(
                    lastLogin = System.currentTimeMillis()
                )
            }

            userProfileDao.upsertProfile(mapper.mapToEntity(finalProfile))
            loginHistoryStore.recordLogin(firebaseUser.uid, "Email & Password")
            repositoryScope.launch {
                userPreferencesRepository.syncPreferencesFromFirestore(firebaseUser.uid)
            }

            _currentUserFlow.value = finalProfile
            _isOfflineTestingMode.value = false
            Result.success(finalProfile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(friendlyAuthMessage("Sign in failed", e), e))
        }
    }

    override suspend fun signUpWithEmailPassword(name: String, email: String, password: String): Result<UserProfile> {
        return try {
            val trimmedName = name.trim()
            val trimmedEmail = email.trim()
            val result = auth.createUserWithEmailAndPassword(trimmedEmail, password).await()
            val user = result.user
                ?: throw IllegalStateException("Account creation succeeded but user is null")

            // Best-effort profile update so Auth creation doesn't leave an orphaned contradictory state
            runCatching {
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(trimmedName)
                    .build()
                user.updateProfile(profileUpdates).await()
            }.onFailure { Timber.w(it, "Could not update FirebaseAuth displayName during signup") }

            val userProfile = mapper.mapFromFirebaseUser(user, trimmedName).copy(
                email = trimmedEmail,
                lastLogin = System.currentTimeMillis()
            )
            userProfileDao.upsertProfile(mapper.mapToEntity(userProfile))
            loginHistoryStore.recordLogin(user.uid, "Account Created")

            runCatching {
                firestore.collection("users")
                    .document(user.uid)
                    .set(buildFirestoreProfileMap(userProfile, user.uid), SetOptions.merge())
                    .await()
            }.onFailure { Timber.w(it, "Deferred Firestore profile write after signup") }

            _currentUserFlow.value = userProfile
            Result.success(userProfile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(friendlyAuthMessage("Sign up failed", e), e))
        }
    }

    override suspend fun signOut(): Result<Unit> {
        return try {
            auth.signOut()
            _currentUserFlow.value = null
            _isOfflineTestingMode.value = false
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Sign out failed: ${e.message}", e))
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email.trim()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(friendlyAuthMessage("Password reset failed", e), e))
        }
    }

    override suspend fun reauthenticate(password: String): Result<Unit> {
        return try {
            val user = auth.currentUser ?: return Result.failure(IllegalStateException("User not signed in"))
            val email = user.email?.takeIf { it.isNotBlank() }
                ?: return Result.failure(
                    IllegalStateException("This account does not use an email & password sign-in method.")
                )
            val credential = EmailAuthProvider.getCredential(email, password)
            user.reauthenticate(credential).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(friendlyAuthMessage("Verification failed", e), e))
        }
    }

    override suspend fun updateUserProfile(userProfile: UserProfile): Result<UserProfile> {
        return try {
            val user = auth.currentUser ?: throw IllegalStateException("User not signed in")

            if (user.displayName != userProfile.displayName) {
                runCatching {
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(userProfile.displayName)
                        .build()
                    user.updateProfile(profileUpdates).await()
                }.onFailure { Timber.w(it, "Could not update FirebaseAuth displayName") }
            }

            // Always persist locally first (offline-first so onboarding/profile edits never vanish)
            userProfileDao.upsertProfile(mapper.mapToEntity(userProfile))
            _currentUserFlow.value = userProfile

            try {
                firestore.collection("users")
                    .document(user.uid)
                    .set(buildFirestoreProfileMap(userProfile, user.uid), SetOptions.merge())
                    .await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.w(e, "Firestore profile sync failed; local copy preserved")
                firestoreErrorHandler.handleError(e)
            }

            Result.success(userProfile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e, "Profile update failed: ${e.message}")
            Result.failure(Exception("Profile update failed: ${e.message}", e))
        }
    }

    override suspend fun changePassword(newPassword: String): Result<Unit> {
        return try {
            val user = auth.currentUser ?: throw IllegalStateException("User not signed in")
            user.updatePassword(newPassword).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(friendlyAuthMessage("Password change failed", e), e))
        }
    }

    override suspend fun enableTwoFactorAuth(enable: Boolean): Result<Unit> {
        val enrolledCount = getEnrolledMfaFactorCount()
        return if (enable && enrolledCount == 0) {
            Result.failure(
                UnsupportedOperationException(
                    "Multi-factor enrollment requires phone/authenticator verification in Firebase Console."
                )
            )
        } else {
            try {
                val user = auth.currentUser ?: throw IllegalStateException("User not signed in")
                firestore.collection("users")
                    .document(user.uid)
                    .set(mapOf("twoFactorEnabled" to (enable && enrolledCount > 0)), SetOptions.merge())
                    .await()
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(Exception("Failed to update 2FA settings: ${e.message}", e))
            }
        }
    }

    override suspend fun deleteAccountData(): Result<Unit> {
        return try {
            val user = auth.currentUser ?: throw IllegalStateException("User not signed in")
            val userId = user.uid

            // Verify session freshness before touching remote data
            user.reload().await()

            // Best-effort remote cleanup (Storage avatar + root profile doc)
            runCatching {
                firebaseStorage.reference.child("profile_images/$userId.jpg").delete().await()
            }
            runCatching {
                firestore.collection("users").document(userId).delete().await()
            }

            // Delete Auth account; if Firebase rejects with recent-login error, caller sees clear error
            user.delete().await()

            // Clean up local user-scoped records
            runCatching { userProfileDao.deleteProfile(userId) }
            runCatching { userPreferencesDao.deletePreferences(userId) }
            runCatching { userMappingDao.deleteByFirebaseUserId(userId) }
            runCatching { loginHistoryStore.clearForUser(userId) }

            _currentUserFlow.value = null
            _isOfflineTestingMode.value = false
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(friendlyAuthMessage("Account deletion failed", e), e))
        }
    }

    override suspend fun exportUserData(): Result<Unit> {
        return try {
            auth.currentUser ?: throw IllegalStateException("User not signed in")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Data export failed: ${e.message}", e))
        }
    }

    private fun buildFirestoreProfileMap(profile: UserProfile, uid: String): Map<String, Any?> = mapOf(
        "userId" to uid,
        "uid" to uid,
        "displayName" to profile.displayName,
        "email" to profile.email,
        "photoUrl" to profile.photoUrl,
        "createdAt" to profile.createdAt,
        "lastLogin" to (profile.lastLogin ?: System.currentTimeMillis()),
        "bio" to profile.bio,
        "phoneNumber" to profile.phoneNumber,
        "examType" to profile.examType,
        "targetYear" to profile.targetYear,
        "attemptNumber" to profile.attemptNumber,
        "optionalSubject" to profile.optionalSubject,
        "preparationStage" to profile.preparationStage,
        "dailyGoalMinutes" to profile.dailyGoalMinutes,
        "weeklyGoalHours" to profile.weeklyGoalHours,
        "streakDays" to profile.streakDays,
        "totalStudyHours" to profile.totalStudyHours,
        "questionsAttempted" to profile.questionsAttempted,
        "testsCompleted" to profile.testsCompleted,
        "notificationsEnabled" to profile.notificationsEnabled,
        "dailyReminderTime" to profile.dailyReminderTime,
        "weeklyReportEnabled" to profile.weeklyReportEnabled,
        "darkModeEnabled" to profile.darkModeEnabled,
        "appTheme" to profile.appTheme
    )

    private fun friendlyAuthMessage(prefix: String, e: Exception): String = when (e) {
        is FirebaseAuthWeakPasswordException -> "Password is too weak. Please choose a stronger password."
        is FirebaseAuthInvalidUserException -> "No account found with this email address."
        is FirebaseAuthUserCollisionException -> "An account with this email already exists."
        is FirebaseAuthRecentLoginRequiredException -> "Please re-enter your password to continue."
        is FirebaseAuthInvalidCredentialsException -> "Invalid email or password. Please check your credentials."
        is FirebaseNetworkException -> "Network error. Please check your internet connection and try again."
        is FirebaseTooManyRequestsException -> "Too many attempts. Please wait a moment and try again."
        is FirebaseAuthException -> when (e.errorCode) {
            "ERROR_USER_DISABLED" -> "This account has been disabled."
            "ERROR_INVALID_CREDENTIAL" -> "Invalid email or password. Please check your credentials."
            else -> "$prefix: ${e.localizedMessage ?: e.errorCode}"
        }
        else -> "$prefix: ${e.localizedMessage ?: "Unexpected error"}"
    }
}


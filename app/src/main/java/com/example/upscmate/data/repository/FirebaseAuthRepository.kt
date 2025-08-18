package com.example.upscmate.data.repository

import com.example.upscmate.BuildConfig
import com.example.upscmate.data.database.dao.profile.UserProfileDao // Changed import
import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.data.repository.profile.UserPreferencesRepository
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.domain.model.profile.UserProfile
import com.example.upscmate.util.Resource
import com.example.upscmate.util.FirestoreErrorHandler // Added import
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of [AuthRepository] using Firebase Authentication and Firestore.
 */
@OptIn(DelicateCoroutinesApi::class)
@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val userProfileDao: UserProfileDao, // Changed here
    private val mapper: UserProfileMapper,
    private val firestoreErrorHandler: FirestoreErrorHandler,
    private val firestoreRepository: FirestoreRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : AuthRepository {

    private val _isOfflineTestingMode = MutableStateFlow(false)
    private val _currentUserFlow = MutableStateFlow<UserProfile?>(null)

    init {
        auth.addAuthStateListener { firebaseAuth ->
            val firebaseUser = firebaseAuth.currentUser
            if (firebaseUser != null) {
                GlobalScope.launch(Dispatchers.IO) {
                    Timber.Forest.d("AuthStateListener: User signed in (uid: ${firebaseUser.uid}). Fetching basic profile.")
                    try {
                        val firestoreBasicUserResource = firestoreRepository.getBasicUserFlow(firebaseUser.uid).firstOrNull()

                        if (firestoreBasicUserResource is Resource.Success) {
                            val firestoreBasicUser = firestoreBasicUserResource.data
                            val detailedEntity = UserProfileEntity(
                                userId = firebaseUser.uid,
                                displayName = firestoreBasicUser.displayName.ifEmpty {
                                    firebaseUser.displayName ?: "User"
                                },
                                email = firestoreBasicUser.email.ifEmpty {
                                    firebaseUser.email ?: ""
                                },
                                photoUrl = firestoreBasicUser.profileImageUrl.ifEmpty { firebaseUser.photoUrl?.toString() },
                                createdAt = firestoreBasicUser.createdAt.time,
                                lastLogin = firestoreBasicUser.lastActive.time
                            )
                            val existing = userProfileDao.getProfileSuspend(detailedEntity.userId)
                            if (existing != null) {
                                userProfileDao.updateProfile(detailedEntity)
                            } else {
                                userProfileDao.insertProfile(detailedEntity)
                            }
                            Timber.Forest.d("AuthStateListener: Synced Firestore basic profile to Room for user ${firebaseUser.uid}")

                            userPreferencesRepository.syncPreferencesFromFirestore(firebaseUser.uid)
                            Timber.Forest.d("AuthStateListener: Triggered preferences sync for user ${firebaseUser.uid}")

                            _currentUserFlow.value = mapper.mapToDomain(detailedEntity)
                        } else if (firestoreBasicUserResource is Resource.Error) {
                            Timber.Forest.e("AuthStateListener: Error fetching profile from Firestore for ${firebaseUser.uid}: ${firestoreBasicUserResource.message}")
                             _currentUserFlow.value = mapper.mapFromFirebaseUser(firebaseUser)
                        } else {
                            Timber.Forest.w("AuthStateListener: Failed to fetch basic profile from Firestore for ${firebaseUser.uid}. Resource: $firestoreBasicUserResource. Preferences sync will be skipped.")
                            _currentUserFlow.value = mapper.mapFromFirebaseUser(firebaseUser)
                        }
                    } catch (e: Exception) {
                        Timber.Forest.e(e, "AuthStateListener: Error syncing profile for ${firebaseUser.uid}")
                        _currentUserFlow.value = mapper.mapFromFirebaseUser(firebaseUser)
                    }
                }
            } else {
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
            if (!BuildConfig.DEBUG) {
                return Result.failure(Exception("Offline mode only available in debug builds"))
            }
            if (BuildConfig.DEBUG && enabled) {
                Timber.Forest.w("Offline testing mode has been disabled")
                return Result.failure(Exception("Offline mode has been disabled for this app version"))
            }
            _isOfflineTestingMode.value = false
            _currentUserFlow.value = auth.currentUser?.let { mapper.mapFromFirebaseUser(it) }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Failed to enable offline mode: ${e.message}"))
        }
    }

    @OptIn(DelicateCoroutinesApi::class)
    override suspend fun signInWithEmailPassword(email: String, password: String): Result<UserProfile> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseAuthUser = result.user ?: throw IllegalStateException("Authentication succeeded but user is null")

            Timber.Forest.d("Sign-in successful for ${firebaseAuthUser.uid}. Fetching detailed profile from Firestore.")

            val firestoreUserResource = firestoreRepository.getUserFlow(firebaseAuthUser.uid).firstOrNull()
            var finalUserProfile: UserProfile

            if (firestoreUserResource is Resource.Success) {
                val firestoreUser = firestoreUserResource.data
                Timber.Forest.d("Successfully fetched FirestoreUser: $firestoreUser")
                 val detailedUserProfileEntity = UserProfileEntity(
                     userId = firebaseAuthUser.uid,
                     displayName = firestoreUser.displayName.ifEmpty {
                         firebaseAuthUser.displayName ?: "User"
                     },
                     email = firestoreUser.email.ifEmpty { firebaseAuthUser.email ?: "" },
                     photoUrl = firestoreUser.profileImageUrl.ifEmpty { firebaseAuthUser.photoUrl?.toString() },
                     createdAt = firestoreUser.createdAt.toDate().time,
                     lastLogin = firestoreUser.lastActive.toDate().time
                 )
                val existing = userProfileDao.getProfileSuspend(detailedUserProfileEntity.userId)
                if (existing != null) {
                    userProfileDao.updateProfile(detailedUserProfileEntity)
                } else {
                    userProfileDao.insertProfile(detailedUserProfileEntity)
                }
                Timber.Forest.d("Synced Firestore profile to Room for user ${firebaseAuthUser.uid}")
                finalUserProfile = mapper.mapToDomain(detailedUserProfileEntity)

                GlobalScope.launch(Dispatchers.IO) {
                    userPreferencesRepository.syncPreferencesFromFirestore(firebaseAuthUser.uid)
                    Timber.Forest.d("Sign-in: Triggered preferences sync for user ${firebaseAuthUser.uid}")
                }
            } else {
                Timber.Forest.w("Failed to fetch detailed profile from Firestore for ${firebaseAuthUser.uid} or data was null. Falling back to Firebase Auth data. Preferences sync will be skipped. Resource: $firestoreUserResource")
                val basicUserProfile = mapper.mapFromFirebaseUser(firebaseAuthUser)
                val basicUserProfileEntity = mapper.mapToEntity(basicUserProfile)
                val existing = userProfileDao.getProfileSuspend(basicUserProfileEntity.userId)
                if (existing != null) {
                    userProfileDao.updateProfile(basicUserProfileEntity)
                } else {
                    userProfileDao.insertProfile(basicUserProfileEntity)
                }
                finalUserProfile = basicUserProfile
            }

            _currentUserFlow.value = finalUserProfile
            _isOfflineTestingMode.value = false

            Result.success(finalUserProfile)
        } catch (_: FirebaseAuthInvalidUserException) {
            Result.failure(Exception("User not found. Please check your email or register."))
        } catch (_: FirebaseAuthInvalidCredentialsException) {
            Result.failure(Exception("Invalid credentials. Please check your email and password."))
        } catch (e: Exception) {
            Result.failure(Exception("Sign in failed: ${e.message}"))
        }
    }

    override suspend fun signUpWithEmailPassword(name: String, email: String, password: String): Result<UserProfile> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: throw IllegalStateException("Account creation succeeded but user is null")

            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(name)
                .build()
            user.updateProfile(profileUpdates).await()

            val userProfile = mapper.mapFromFirebaseUser(user, name) 

            firestore.collection("users")
                .document(user.uid)
                .set(mapOf(
                    "userId" to userProfile.userId,
                    "uid" to user.uid,
                    "displayName" to userProfile.displayName,
                    "email" to userProfile.email,
                    "photoUrl" to userProfile.photoUrl,
                    "createdAt" to userProfile.createdAt,
                    "lastLogin" to userProfile.lastLogin
                ))
                .await()

            val userProfileEntity = mapper.mapToEntity(userProfile) 
            val existing = userProfileDao.getProfileSuspend(userProfileEntity.userId)
            if (existing != null) {
                userProfileDao.updateProfile(userProfileEntity)
            } else {
                userProfileDao.insertProfile(userProfileEntity)
            }

            Result.success(userProfile)
        } catch (_: FirebaseAuthUserCollisionException) {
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
        } catch (_: FirebaseAuthInvalidUserException) {
            Result.failure(Exception("No account found with this email."))
        } catch (e: Exception) {
            Result.failure(Exception("Password reset failed: ${e.message}"))
        }
    }

    override suspend fun updateUserProfile(userProfile: UserProfile): Result<UserProfile> {
        return try {
            val user = auth.currentUser ?: throw IllegalStateException("User not signed in")

            if (user.displayName != userProfile.displayName) {
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(userProfile.displayName)
                    .build()
                user.updateProfile(profileUpdates).await()
            }

            val documentRef = firestore.collection("users").document(user.uid)
            val documentSnapshot = documentRef.get().await()
            val startTime = System.currentTimeMillis()

            if (!documentSnapshot.exists()) {
                Timber.Forest.d("User document doesn't exist, creating new document for ${user.uid}")
                val initialData = mapOf(
                    "userId" to user.uid,
                    "uid" to user.uid,
                    "displayName" to userProfile.displayName,
                    "email" to user.email, 
                    "photoUrl" to userProfile.photoUrl,
                    "createdAt" to startTime, 
                    "lastLogin" to startTime 
                )

                try {
                    documentRef.set(initialData).await()
                    Timber.Forest.d("Created initial user document for ${user.uid}")
                } catch (e: Exception) {
                    Timber.Forest.e(e, "Error creating user document, failing update operation")
                    firestoreErrorHandler.handleError(e)
                    return Result.failure(Exception("Failed to create user document in Firestore: ${e.message}"))
                }
            }

            try {
                val updateData = mutableMapOf<String, Any?>(
                    "displayName" to userProfile.displayName,
                    "photoUrl" to userProfile.photoUrl,
                    "lastLogin" to startTime,
                    "uid" to user.uid
                )
                  if (userProfile.bio != null) updateData["bio"] = userProfile.bio
                  if (userProfile.phoneNumber != null) updateData["phoneNumber"] = userProfile.phoneNumber

                documentRef.update(updateData).await()
                Timber.Forest.d("Updated Firestore user document for ${user.uid}")
            } catch (e: Exception) {
                Timber.Forest.e(e, "Profile update failed in Firestore: ${e.message}")
                firestoreErrorHandler.handleError(e)
                return Result.failure(Exception("Failed to update profile in Firestore: ${e.message}"))
            }

            val userProfileEntity = mapper.mapToEntity(userProfile) 
            val existing = userProfileDao.getProfileSuspend(userProfileEntity.userId)
            if (existing != null) {
                userProfileDao.updateProfile(userProfileEntity)
            } else {
                userProfileDao.insertProfile(userProfileEntity)
            }
            Timber.Forest.d("Updated local database profile for ${user.uid} after successful Firestore update")

            Result.success(userProfile)
        } catch (e: Exception) {
            if (e is CancellationException) {
                Timber.Forest.d("Profile update job was cancelled")
                return Result.failure(Exception("Profile update was cancelled"))
            }

            Timber.Forest.e(e, "Profile update failed: ${e.message}")
            if (firestoreErrorHandler.handleError(e)) {
                return Result.success(userProfile)
            }
            return Result.failure(Exception("Profile update failed: ${e.message}"))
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
        return try {
            val user = auth.currentUser ?: throw IllegalStateException("User not signed in")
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

            val batch = firestore.batch()
            batch.delete(firestore.collection("users").document(userId))
            batch.commit().await()

            // userProfileDao.deleteUserProfile(userId) // Example: Implement if needed

            user.delete().await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Account deletion failed: ${e.message}"))
        }
    }

    override suspend fun exportUserData(): Result<Unit> {
        return try {
            auth.currentUser ?: throw IllegalStateException("User not signed in")
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Data export failed: ${e.message}"))
        }
    }
}

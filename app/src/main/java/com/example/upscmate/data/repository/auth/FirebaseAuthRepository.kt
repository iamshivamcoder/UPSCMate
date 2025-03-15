package com.example.upscmate.data.repository.auth

import com.example.upscmate.data.database.dao.profile.UserProfileDao
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.domain.model.profile.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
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
    private val mapper: UserProfileMapper
) : AuthRepository {

    override val currentUserFlow: Flow<UserProfile?> = callbackFlow {
        val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.let { user ->
                mapper.mapFromFirebaseUser(user)
            })
        }
        
        auth.addAuthStateListener(authStateListener)
        
        awaitClose {
            auth.removeAuthStateListener(authStateListener)
        }
    }

    override fun isUserSignedIn(): Boolean = auth.currentUser != null

    override fun getCurrentUserId(): String? = auth.currentUser?.uid

    override suspend fun signInWithEmailPassword(email: String, password: String): Result<UserProfile> {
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
            
            // Update in Firestore
            firestore.collection("users")
                .document(userProfile.userId)
                .update(mapOf(
                    "name" to userProfile.name,
                    "photoUrl" to userProfile.photoUrl,
                    "lastActive" to System.currentTimeMillis()
                ))
                .await()
            
            // Update local database
            val userProfileEntity = mapper.mapToEntity(userProfile)
            userProfileDao.insertOrUpdate(userProfileEntity)
            
            Result.success(userProfile)
        } catch (e: Exception) {
            Result.failure(Exception("Profile update failed: ${e.message}"))
        }
    }
}
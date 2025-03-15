package com.example.upscmate.data.repository

import com.example.upscmate.domain.model.profile.UserProfile
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for handling authentication operations.
 * Following the repository pattern, this interface defines the contract for all auth operations,
 * abstracting away the implementation details from the rest of the application.
 */
interface AuthRepository {
    /**
     * Current authentication state as a Flow that emits whenever auth state changes
     */
    val currentUserFlow: Flow<UserProfile?>

    /**
     * Checks if user is currently authenticated
     * @return true if user is signed in, false otherwise
     */
    fun isUserSignedIn(): Boolean

    /**
     * Gets the current user ID if authenticated
     * @return User ID string or null if not authenticated
     */
    fun getCurrentUserId(): String?

    /**
     * Signs in a user with email and password
     * @param email User's email
     * @param password User's password
     * @return Result with UserProfile on success or Exception on failure
     */
    suspend fun signInWithEmailPassword(email: String, password: String): Result<UserProfile>

    /**
     * Creates a new user account with email and password
     * @param name User's name
     * @param email User's email
     * @param password User's password
     * @return Result with UserProfile on success or Exception on failure
     */
    suspend fun signUpWithEmailPassword(name: String, email: String, password: String): Result<UserProfile>

    /**
     * Signs out the current user
     * @return Result with Unit on success or Exception on failure
     */
    suspend fun signOut(): Result<Unit>

    /**
     * Sends a password reset email to the given address
     * @param email Email address to send password reset link
     * @return Result with Unit on success or Exception on failure
     */
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>

    /**
     * Updates the user profile information
     * @param userProfile Updated user profile data
     * @return Result with updated UserProfile on success or Exception on failure
     */
    suspend fun updateUserProfile(userProfile: UserProfile): Result<UserProfile>
}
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
     * Enables offline testing mode - only for debug builds
     * @param enabled Whether offline mode should be enabled
     * @return Result with Unit on success or Exception on failure
     */
    suspend fun enableOfflineTestingMode(enabled: Boolean = true): Result<Unit>

    /**
     * Checks if offline testing mode is currently enabled
     * @return true if offline mode is enabled, false otherwise
     */
    fun isOfflineTestingMode(): Boolean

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
    
    /**
     * Changes user's password
     * @param newPassword New password to set
     * @return Result with Unit on success or Exception on failure
     */
    suspend fun changePassword(newPassword: String): Result<Unit>
    
    /**
     * Enables or disables two-factor authentication
     * @param enable Whether to enable or disable 2FA
     * @return Result with Unit on success or Exception on failure
     */
    suspend fun enableTwoFactorAuth(enable: Boolean): Result<Unit>
    
    /**
     * Deletes all account data permanently
     * @return Result with Unit on success or Exception on failure
     */
    suspend fun deleteAccountData(): Result<Unit>
    
    /**
     * Gets the current user's email address if available.
     */
    fun getCurrentUserEmail(): String? = null

    /**
     * Reauthenticates the currently signed-in user with their password.
     */
    suspend fun reauthenticate(password: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("Reauthentication not supported"))

    /**
     * Returns the number of enrolled Firebase MFA factors on the current user.
     */
    fun getEnrolledMfaFactorCount(): Int = 0

    /**
     * Exports user data to a downloadable format
     * @return Result with Unit on success or Exception on failure
     */
    suspend fun exportUserData(): Result<Unit>
}
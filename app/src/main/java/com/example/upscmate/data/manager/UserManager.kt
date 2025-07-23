package com.example.upscmate.data.manager

import com.example.upscmate.data.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.absoluteValue

/**
 * UserManager provides a centralized way to access user information across the app.
 * It ensures all components can consistently access the current user ID.
 */
@Singleton
class UserManager @Inject constructor(
    private val authRepository: AuthRepository
) {
    /**
     * The current user ID as a String, which is the format used by Firebase Auth
     */
    val currentUserId: String?
        get() = authRepository.getCurrentUserId()

    /**
     * The current user ID as a Long, which is the format used by most local database operations
     * Returns null if no user is authenticated
     */
    val currentUserIdAsLong: Long?
        get() {
            val userId = authRepository.getCurrentUserId()
            return userId?.hashCode()?.toLong()?.absoluteValue
        }
    
    /**
     * Provides a default user ID for database operations when no user is authenticated.
     * This is used for local database operations where a Long is expected. While `hashCode()` can have collisions, for local, non-globally unique identifiers, it's generally acceptable.
     */
    val userIdForDatabase: Long
        get() = currentUserIdAsLong ?: DEFAULT_USER_ID // Consider changing DEFAULT_USER_ID to 0L or an invalid ID to prevent writes.

    /**
     * Check if user is currently authenticated
     */
    fun isUserSignedIn(): Boolean = authRepository.isUserSignedIn()
    
    /**
     * Flow that emits user authentication state changes
     */
    val isAuthenticated: Flow<Boolean> = authRepository.currentUserFlow.map { it != null }

    companion object {
        // Default user ID for database operations when no user is authenticated
        const val DEFAULT_USER_ID = 11L

    }
}
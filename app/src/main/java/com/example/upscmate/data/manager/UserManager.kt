package com.example.upscmate.data.manager

import com.example.upscmate.data.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.absoluteValue
import javax.inject.Inject
import javax.inject.Singleton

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
    @Deprecated("Unsafe for persistent storage due to potential collisions and instability. Use currentUserId: String? instead for Firebase UIDs.", ReplaceWith("currentUserId"))
    val currentUserIdAsLong: Long?
        get() {
            val userId = authRepository.getCurrentUserId()
            return userId?.hashCode()?.toLong()?.absoluteValue
        }
    
    /**
     * Provides a default user ID for database operations when no user is authenticated.
     * THIS IS DEPRECATED for user-specific persistent storage. It can lead to data misattribution or loss.
     * Use currentUserId: String? and handle null (logged-out state) appropriately.
     * For legacy non-user-specific data or temporary fallback where 0L is not suitable, this might still be used with extreme caution.
     */
    @Deprecated("Unsafe for persistent storage of user-specific data. Use currentUserId: String? and handle null states.", ReplaceWith("currentUserId"))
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
        
        // Default demo user ID for early test screens
        const val DEMO_USER_ID = 11L
    }
}
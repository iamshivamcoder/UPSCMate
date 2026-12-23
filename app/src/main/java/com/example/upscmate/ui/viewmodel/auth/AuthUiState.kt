package com.example.upscmate.ui.viewmodel.auth

import com.example.upscmate.domain.model.profile.UserProfile
import androidx.compose.runtime.Immutable

/**
 * Represents the state of the authentication screens.
 */
@Immutable
sealed class AuthUiState {
    /**
     * Initial state of the screen or when no authentication related operations are happening.
     */
    data object Initial : AuthUiState()

    /**
     * Loading state during authentication operations.
     */
    data object Loading : AuthUiState()

    /**
     * Success state when a user is authenticated.
     * @property user The authenticated user profile
     */
    data class Success(val user: UserProfile) : AuthUiState()

    /**
     * Emitted only after the password reset request actually succeeds.
     */
    data object PasswordResetEmailSent : AuthUiState()

    /**
     * Error state when authentication fails.
     * @property message The error message to display
     */
    data class Error(val message: String) : AuthUiState()
}

/**
 * Events that can be triggered on authentication screens.
 */
sealed class AuthUiEvent {
    /**
     * Sign in with email and password event.
     * @property email User's email
     * @property password User's password
     */
    data class SignIn(val email: String, val password: String) : AuthUiEvent()

    /**
     * Sign up with email, password, and name event.
     * @property name User's display name
     * @property email User's email
     * @property password User's password
     */
    data class SignUp(val name: String, val email: String, val password: String) : AuthUiEvent()

    /**
     * Sign out event.
     */
    data object SignOut : AuthUiEvent()

    /**
     * Send password reset email event.
     * @property email User's email
     */
    data class ForgotPassword(val email: String) : AuthUiEvent()
    
    /**
     * Clear any current error state.
     */
    data object ClearError : AuthUiEvent()

    /**
     * Enable offline testing mode
     * This is only available in debug builds
     */
    data object EnableOfflineMode : AuthUiEvent()
}
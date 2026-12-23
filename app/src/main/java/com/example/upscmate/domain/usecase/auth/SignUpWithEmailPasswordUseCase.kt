package com.example.upscmate.domain.usecase.auth

import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.domain.model.profile.UserProfile
import javax.inject.Inject

/**
 * Use case for creating a new user account with email and password.
 */
class SignUpWithEmailPasswordUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    /**
     * Executes the sign-up operation.
     * 
     * @param name User's display name
     * @param email User's email address
     * @param password User's password
     * @return Result containing UserProfile on success or Exception on failure
     */
    suspend operator fun invoke(name: String, email: String, password: String): Result<UserProfile> {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()
        if (trimmedName.isBlank()) {
            return Result.failure(IllegalArgumentException("Name cannot be empty"))
        }

        if (trimmedEmail.isBlank()) {
            return Result.failure(IllegalArgumentException("Email cannot be empty"))
        }

        if (!isValidEmail(trimmedEmail)) {
            return Result.failure(IllegalArgumentException("Invalid email format"))
        }

        if (password.isBlank()) {
            return Result.failure(IllegalArgumentException("Password cannot be empty"))
        }

        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters"))
        }

        return authRepository.signUpWithEmailPassword(trimmedName, trimmedEmail, password)
    }

    private fun isValidEmail(email: String): Boolean {
        return EMAIL_REGEX.matches(email)
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
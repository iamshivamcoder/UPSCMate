package com.example.upscmate.domain.usecase.auth

import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.domain.model.profile.UserProfile
import javax.inject.Inject

/**
 * Use case for signing in a user with email and password.
 */
class SignInWithEmailPasswordUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    /**
     * Executes the sign-in operation.
     * 
     * @param email User's email address
     * @param password User's password
     * @return Result containing UserProfile on success or Exception on failure
     */
    suspend operator fun invoke(email: String, password: String): Result<UserProfile> {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank()) {
            return Result.failure(IllegalArgumentException("Email cannot be empty"))
        }

        if (!EMAIL_REGEX.matches(trimmedEmail)) {
            return Result.failure(IllegalArgumentException("Invalid email format"))
        }

        if (password.isBlank()) {
            return Result.failure(IllegalArgumentException("Password cannot be empty"))
        }

        return authRepository.signInWithEmailPassword(trimmedEmail, password)
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
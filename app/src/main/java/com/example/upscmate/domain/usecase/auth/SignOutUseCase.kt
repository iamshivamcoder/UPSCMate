package com.example.upscmate.domain.usecase.auth

import com.example.upscmate.data.repository.AuthRepository
import javax.inject.Inject

/**
 * Use case for signing out the current user.
 */
class SignOutUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    /**
     * Executes the sign-out operation.
     * 
     * @return Result with Unit on success or Exception on failure
     */
    suspend operator fun invoke(): Result<Unit> {
        return authRepository.signOut()
    }
}
package com.example.upscmate.domain.usecase.auth

import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.domain.model.profile.UserProfile
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AuthUseCasesTest {

    private val authRepository: AuthRepository = mockk()
    private val signInUseCase = SignInWithEmailPasswordUseCase(authRepository)
    private val signUpUseCase = SignUpWithEmailPasswordUseCase(authRepository)

    private val sampleUser = UserProfile(
        userId = "uid-1",
        displayName = "Shivam",
        email = "aspirant@upscmate.in",
        createdAt = 1L
    )

    @Test
    fun `signIn trims email and delegates to repository`() = runTest {
        coEvery { authRepository.signInWithEmailPassword("aspirant@upscmate.in", "Secret@123") } returns Result.success(sampleUser)

        val result = signInUseCase("  aspirant@upscmate.in  ", "Secret@123")

        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrNull()).isEqualTo(sampleUser)
        coVerify(exactly = 1) { authRepository.signInWithEmailPassword("aspirant@upscmate.in", "Secret@123") }
    }

    @Test
    fun `signIn rejects invalid email without calling repository`() = runTest {
        val result = signInUseCase("not-an-email", "Secret@123")

        assertThat(result.isFailure).isTrue()
        coVerify(exactly = 0) { authRepository.signInWithEmailPassword(any(), any()) }
    }

    @Test
    fun `signIn rejects blank password`() = runTest {
        val result = signInUseCase("aspirant@upscmate.in", "")

        assertThat(result.isFailure).isTrue()
        coVerify(exactly = 0) { authRepository.signInWithEmailPassword(any(), any()) }
    }

    @Test
    fun `signUp trims name and email and delegates to repository`() = runTest {
        coEvery { authRepository.signUpWithEmailPassword("Shivam", "aspirant@upscmate.in", "Secret@123") } returns Result.success(sampleUser)

        val result = signUpUseCase("  Shivam  ", "  aspirant@upscmate.in ", "Secret@123")

        assertThat(result.isSuccess).isTrue()
        coVerify(exactly = 1) { authRepository.signUpWithEmailPassword("Shivam", "aspirant@upscmate.in", "Secret@123") }
    }

    @Test
    fun `signUp rejects blank name, invalid email, and short password`() = runTest {
        assertThat(signUpUseCase("  ", "aspirant@upscmate.in", "Secret@123").isFailure).isTrue()
        assertThat(signUpUseCase("Shivam", "bad-email", "Secret@123").isFailure).isTrue()
        assertThat(signUpUseCase("Shivam", "aspirant@upscmate.in", "12345").isFailure).isTrue()
        coVerify(exactly = 0) { authRepository.signUpWithEmailPassword(any(), any(), any()) }
    }
}

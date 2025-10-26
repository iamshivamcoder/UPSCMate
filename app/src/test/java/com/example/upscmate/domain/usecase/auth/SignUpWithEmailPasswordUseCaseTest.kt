package com.example.upscmate.domain.usecase.auth

import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.domain.model.profile.UserProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

@ExperimentalCoroutinesApi
class SignUpWithEmailPasswordUseCaseTest {

    @Mock
    private lateinit var mockAuthRepository: AuthRepository

    private lateinit var signUpWithEmailPasswordUseCase: SignUpWithEmailPasswordUseCase

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        signUpWithEmailPasswordUseCase = SignUpWithEmailPasswordUseCase(mockAuthRepository)
    }

    @Test
    fun `invoke with blank name returns failure`() = runTest {
        val result = signUpWithEmailPasswordUseCase("", "test@example.com", "password")
        assertTrue(result.isFailure)
        assertEquals("Name cannot be empty", result.exceptionOrNull()?.message)
    }

    @Test
    fun `invoke with blank email returns failure`() = runTest {
        val result = signUpWithEmailPasswordUseCase("Test User", "", "password")
        assertTrue(result.isFailure)
        assertEquals("Email cannot be empty", result.exceptionOrNull()?.message)
    }

    @Test
    fun `invoke with invalid email returns failure`() = runTest {
        val result = signUpWithEmailPasswordUseCase("Test User", "invalid-email", "password")
        assertTrue(result.isFailure)
        assertEquals("Invalid email format", result.exceptionOrNull()?.message)
    }

    @Test
    fun `invoke with blank password returns failure`() = runTest {
        val result = signUpWithEmailPasswordUseCase("Test User", "test@example.com", "")
        assertTrue(result.isFailure)
        assertEquals("Password cannot be empty", result.exceptionOrNull()?.message)
    }

    @Test
    fun `invoke with short password returns failure`() = runTest {
        val result = signUpWithEmailPasswordUseCase("Test User", "test@example.com", "12345")
        assertTrue(result.isFailure)
        assertEquals("Password must be at least 6 characters", result.exceptionOrNull()?.message)
    }

    @Test
    fun `invoke with valid data returns success`() = runTest {
        val name = "Test User"
        val email = "test@example.com"
        val password = "password"
        val userProfile = UserProfile("uid", name, email, null)
        `when`(mockAuthRepository.signUpWithEmailPassword(name, email, password)).thenReturn(Result.success(userProfile))

        val result = signUpWithEmailPasswordUseCase(name, email, password)

        assertTrue(result.isSuccess)
        assertEquals(userProfile, result.getOrNull())
        verify(mockAuthRepository).signUpWithEmailPassword(name, email, password)
    }

    @Test
    fun `invoke with existing email returns failure`() = runTest {
        val name = "Test User"
        val email = "test@example.com"
        val password = "password"
        val exception = RuntimeException("Email already in use")
        `when`(mockAuthRepository.signUpWithEmailPassword(name, email, password)).thenReturn(Result.failure(exception))

        val result = signUpWithEmailPasswordUseCase(name, email, password)

        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
        verify(mockAuthRepository).signUpWithEmailPassword(name, email, password)
    }
}
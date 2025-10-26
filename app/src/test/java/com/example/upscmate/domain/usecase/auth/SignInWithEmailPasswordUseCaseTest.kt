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
class SignInWithEmailPasswordUseCaseTest {

    @Mock
    private lateinit var mockAuthRepository: AuthRepository

    private lateinit var signInWithEmailPasswordUseCase: SignInWithEmailPasswordUseCase

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        signInWithEmailPasswordUseCase = SignInWithEmailPasswordUseCase(mockAuthRepository)
    }

    @Test
    fun `invoke with blank email returns failure`() = runTest {
        val result = signInWithEmailPasswordUseCase("", "password")
        assertTrue(result.isFailure)
        assertEquals("Email cannot be empty", result.exceptionOrNull()?.message)
    }

    @Test
    fun `invoke with blank password returns failure`() = runTest {
        val result = signInWithEmailPasswordUseCase("test@example.com", "")
        assertTrue(result.isFailure)
        assertEquals("Password cannot be empty", result.exceptionOrNull()?.message)
    }

    @Test
    fun `invoke with valid credentials returns success`() = runTest {
        val email = "test@example.com"
        val password = "password"
        val userProfile = UserProfile("uid", "Test User", email, null)
        `when`(mockAuthRepository.signInWithEmailPassword(email, password)).thenReturn(Result.success(userProfile))

        val result = signInWithEmailPasswordUseCase(email, password)

        assertTrue(result.isSuccess)
        assertEquals(userProfile, result.getOrNull())
        verify(mockAuthRepository).signInWithEmailPassword(email, password)
    }

    @Test
    fun `invoke with invalid credentials returns failure`() = runTest {
        val email = "test@example.com"
        val password = "wrongpassword"
        val exception = RuntimeException("Invalid credentials")
        `when`(mockAuthRepository.signInWithEmailPassword(email, password)).thenReturn(Result.failure(exception))

        val result = signInWithEmailPasswordUseCase(email, password)

        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
        verify(mockAuthRepository).signInWithEmailPassword(email, password)
    }
}
package com.example.upscmate.domain.usecase.auth

import com.example.upscmate.data.repository.AuthRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

@ExperimentalCoroutinesApi
class SignOutUseCaseTest {

    @Mock
    private lateinit var mockAuthRepository: AuthRepository

    private lateinit var signOutUseCase: SignOutUseCase

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        signOutUseCase = SignOutUseCase(mockAuthRepository)
    }

    @Test
    fun `invoke calls authRepository signOut and returns success`() = runTest {
        `when`(mockAuthRepository.signOut()).thenReturn(Result.success(Unit))
        val result = signOutUseCase()

        assertTrue(result.isSuccess)
        verify(mockAuthRepository).signOut()
    }

    @Test
    fun `invoke calls authRepository signOut and returns failure`() = runTest {
        val exception = RuntimeException("Sign out failed")
        `when`(mockAuthRepository.signOut()).thenReturn(Result.failure(exception))

        val result = signOutUseCase()

        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
        verify(mockAuthRepository).signOut()
    }
}
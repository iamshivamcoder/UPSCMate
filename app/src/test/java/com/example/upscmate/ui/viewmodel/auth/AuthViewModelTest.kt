package com.example.upscmate.ui.viewmodel.auth

import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.domain.model.profile.UserProfile
import com.example.upscmate.domain.usecase.auth.SignInWithEmailPasswordUseCase
import com.example.upscmate.domain.usecase.auth.SignOutUseCase
import com.example.upscmate.domain.usecase.auth.SignUpWithEmailPasswordUseCase
import com.example.upscmate.ui.viewmodel.common.BaseViewModelTest
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest : BaseViewModelTest() {

    private lateinit var authRepository: AuthRepository
    private lateinit var profileRepository: ProfileRepository
    private lateinit var signInUseCase: SignInWithEmailPasswordUseCase
    private lateinit var signUpUseCase: SignUpWithEmailPasswordUseCase
    private lateinit var signOutUseCase: SignOutUseCase
    private lateinit var currentUserFlow: MutableStateFlow<UserProfile?>
    private lateinit var viewModel: AuthViewModel

    private val testUser = UserProfile(
        userId = "u1",
        displayName = "Test Aspirant",
        email = "test@upscmate.in",
        createdAt = 100L
    )

    @Before
    override fun setup() {
        super.setup()
        currentUserFlow = MutableStateFlow(null)
        authRepository = mockk(relaxed = true)
        profileRepository = mockk(relaxed = true)
        every { authRepository.currentUserFlow } returns currentUserFlow
        signInUseCase = mockk()
        signUpUseCase = mockk()
        signOutUseCase = mockk()

        viewModel = AuthViewModel(
            authRepository = authRepository,
            profileRepository = profileRepository,
            signInWithEmailPasswordUseCase = signInUseCase,
            signUpWithEmailPasswordUseCase = signUpUseCase,
            signOutUseCase = signOutUseCase
        )
    }

    @Test
    fun `signIn success transitions to Success`() = runTest {
        coEvery { signInUseCase("test@upscmate.in", "Pass@123") } returns Result.success(testUser)

        viewModel.onEvent(AuthUiEvent.SignIn("  test@upscmate.in  ", "Pass@123"))
        advanceUntilIdle()

        assertThat(viewModel.uiState.value).isEqualTo(AuthUiState.Success(testUser))
    }

    @Test
    fun `signIn failure transitions to Error`() = runTest {
        coEvery { signInUseCase("test@upscmate.in", "wrong") } returns Result.failure(IllegalArgumentException("Invalid credentials"))

        viewModel.onEvent(AuthUiEvent.SignIn("test@upscmate.in", "wrong"))
        advanceUntilIdle()

        assertThat(viewModel.uiState.value).isEqualTo(AuthUiState.Error("Invalid credentials"))
    }

    @Test
    fun `double tap signIn while loading only executes once`() = runTest {
        coEvery { signInUseCase(any(), any()) } coAnswers {
            delay(50)
            Result.success(testUser)
        }

        viewModel.onEvent(AuthUiEvent.SignIn("test@upscmate.in", "Pass@123"))
        viewModel.onEvent(AuthUiEvent.SignIn("test@upscmate.in", "Pass@123"))
        advanceUntilIdle()

        coVerify(exactly = 1) { signInUseCase("test@upscmate.in", "Pass@123") }
    }

    @Test
    fun `forgotPassword emits PasswordResetEmailSent only on success`() = runTest {
        coEvery { authRepository.sendPasswordResetEmail("test@upscmate.in") } returns Result.success(Unit)

        viewModel.onEvent(AuthUiEvent.ForgotPassword("  test@upscmate.in  "))
        advanceUntilIdle()

        assertThat(viewModel.uiState.value).isEqualTo(AuthUiState.PasswordResetEmailSent)
    }

    @Test
    fun `forgotPassword failure emits Error instead of PasswordResetEmailSent`() = runTest {
        coEvery { authRepository.sendPasswordResetEmail("bad@upscmate.in") } returns Result.failure(RuntimeException("No account found"))

        viewModel.onEvent(AuthUiEvent.ForgotPassword("bad@upscmate.in"))
        advanceUntilIdle()

        assertThat(viewModel.uiState.value).isInstanceOf(AuthUiState.Error::class.java)
    }

    @Test
    fun `null user emission clears zombie Success state`() = runTest {
        currentUserFlow.value = testUser
        advanceUntilIdle()
        assertThat(viewModel.uiState.value).isEqualTo(AuthUiState.Success(testUser))

        currentUserFlow.value = null
        advanceUntilIdle()
        assertThat(viewModel.uiState.value).isEqualTo(AuthUiState.Initial)
    }

    @Test
    fun `signOut clears state back to Initial`() = runTest {
        currentUserFlow.value = testUser
        advanceUntilIdle()
        coEvery { signOutUseCase() } returns Result.success(Unit)

        viewModel.onEvent(AuthUiEvent.SignOut)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value).isEqualTo(AuthUiState.Initial)
    }
}

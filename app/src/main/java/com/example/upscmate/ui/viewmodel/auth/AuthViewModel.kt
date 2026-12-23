package com.example.upscmate.ui.viewmodel.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.BuildConfig
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.domain.usecase.auth.SignInWithEmailPasswordUseCase
import com.example.upscmate.domain.usecase.auth.SignOutUseCase
import com.example.upscmate.domain.usecase.auth.SignUpWithEmailPasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for handling authentication operations.
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val signInWithEmailPasswordUseCase: SignInWithEmailPasswordUseCase,
    private val signUpWithEmailPasswordUseCase: SignUpWithEmailPasswordUseCase,
    private val signOutUseCase: SignOutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Initial)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    @Volatile
    private var authOperationInFlight = false

    init {
        // Observe authentication state changes including sign-out / account deletion (null)
        viewModelScope.launch {
            authRepository.currentUserFlow.collect { user ->
                if (user != null) {
                    _uiState.value = AuthUiState.Success(user)
                } else {
                    _uiState.update { current ->
                        if (current is AuthUiState.Success || (!authOperationInFlight && current is AuthUiState.Loading)) {
                            AuthUiState.Initial
                        } else {
                            current
                        }
                    }
                }
            }
        }
    }

    /**
     * Handles UI events from authentication screens.
     * @param event The authentication event to handle
     */
    fun onEvent(event: AuthUiEvent) {
        when (event) {
            is AuthUiEvent.SignIn -> signInWithEmailPassword(event.email, event.password)
            is AuthUiEvent.SignUp -> signUpWithEmailPassword(event.name, event.email, event.password)
            is AuthUiEvent.SignOut -> signOut()
            is AuthUiEvent.ForgotPassword -> sendPasswordResetEmail(event.email)
            is AuthUiEvent.ClearError -> clearError()
            is AuthUiEvent.EnableOfflineMode -> enableOfflineMode()
        }
    }

    /**
     * Attempts to sign in with email and password.
     */
    private fun signInWithEmailPassword(email: String, password: String) {
        if (authOperationInFlight) return
        authOperationInFlight = true
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                signInWithEmailPasswordUseCase(email.trim(), password)
                    .onSuccess { user ->
                        _uiState.value = AuthUiState.Success(user)
                    }
                    .onFailure { error ->
                        _uiState.value = AuthUiState.Error(error.message ?: "Failed to sign in")
                    }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "Failed to sign in")
            } finally {
                authOperationInFlight = false
            }
        }
    }

    /**
     * Attempts to create a new account with email and password.
     */
    private fun signUpWithEmailPassword(name: String, email: String, password: String) {
        if (authOperationInFlight) return
        authOperationInFlight = true
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                signUpWithEmailPasswordUseCase(name.trim(), email.trim(), password)
                    .onSuccess { user ->
                        _uiState.value = AuthUiState.Success(user)
                    }
                    .onFailure { error ->
                        _uiState.value = AuthUiState.Error(error.message ?: "Failed to sign up")
                    }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "Failed to sign up")
            } finally {
                authOperationInFlight = false
            }
        }
    }

    /**
     * Signs out the current user.
     */
    private fun signOut() {
        if (authOperationInFlight) return
        authOperationInFlight = true
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                signOutUseCase()
                    .onSuccess {
                        _uiState.value = AuthUiState.Initial
                    }
                    .onFailure { error ->
                        _uiState.value = AuthUiState.Error(error.message ?: "Failed to sign out")
                    }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "Failed to sign out")
            } finally {
                authOperationInFlight = false
            }
        }
    }

    /**
     * Sends a password reset email.
     */
    private fun sendPasswordResetEmail(email: String) {
        if (authOperationInFlight) return
        val trimmed = email.trim()
        if (trimmed.isBlank()) {
            _uiState.value = AuthUiState.Error("Please enter your email address")
            return
        }
        authOperationInFlight = true
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                authRepository.sendPasswordResetEmail(trimmed)
                    .onSuccess {
                        _uiState.value = AuthUiState.PasswordResetEmailSent
                    }
                    .onFailure { error ->
                        _uiState.value = AuthUiState.Error(error.message ?: "Failed to send password reset email")
                    }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(e.message ?: "Failed to send password reset email")
            } finally {
                authOperationInFlight = false
            }
        }
    }

    /**
     * Clears any error or transient reset-sent state.
     */
    private fun clearError() {
        _uiState.update {
            if (it is AuthUiState.Error || it is AuthUiState.PasswordResetEmailSent) AuthUiState.Initial else it
        }
    }

    /**
     * Enables offline testing mode for debugging purposes
     */
    private fun enableOfflineMode() {
        if (!BuildConfig.DEBUG || authOperationInFlight) return
        authOperationInFlight = true
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                authRepository.enableOfflineTestingMode(true)
                    .onSuccess {
                        _uiState.value = AuthUiState.Initial
                    }
                    .onFailure { error ->
                        _uiState.value = AuthUiState.Error(error.message ?: "Failed to enable offline mode")
                    }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error("Failed to enable offline mode: ${e.message}")
            } finally {
                authOperationInFlight = false
            }
        }
    }
}
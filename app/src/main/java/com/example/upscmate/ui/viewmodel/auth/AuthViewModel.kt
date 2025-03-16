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

    init {
        // Observe authentication state changes
        viewModelScope.launch {
            authRepository.currentUserFlow.collect { user ->
                user?.let {
                    _uiState.value = AuthUiState.Success(it)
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
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            
            signInWithEmailPasswordUseCase(email, password)
                .onSuccess { user ->
                    _uiState.value = AuthUiState.Success(user)
                }
                .onFailure { error ->
                    _uiState.value = AuthUiState.Error(error.message ?: "Failed to sign in")
                }
        }
    }

    /**
     * Attempts to create a new account with email and password.
     */
    private fun signUpWithEmailPassword(name: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            
            signUpWithEmailPasswordUseCase(name, email, password)
                .onSuccess { user ->
                    _uiState.value = AuthUiState.Success(user)
                }
                .onFailure { error ->
                    _uiState.value = AuthUiState.Error(error.message ?: "Failed to sign up")
                }
        }
    }

    /**
     * Signs out the current user.
     */
    private fun signOut() {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            
            signOutUseCase()
                .onSuccess {
                    _uiState.value = AuthUiState.Initial
                }
                .onFailure { error ->
                    _uiState.value = AuthUiState.Error(error.message ?: "Failed to sign out")
                }
        }
    }

    /**
     * Sends a password reset email.
     */
    private fun sendPasswordResetEmail(email: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            
            authRepository.sendPasswordResetEmail(email)
                .onSuccess {
                    _uiState.value = AuthUiState.Initial
                }
                .onFailure { error ->
                    _uiState.value = AuthUiState.Error(error.message ?: "Failed to send password reset email")
                }
        }
    }

    /**
     * Clears any error state.
     */
    private fun clearError() {
        _uiState.update { 
            if (it is AuthUiState.Error) AuthUiState.Initial else it
        }
    }

    /**
     * Enables offline testing mode for debugging purposes
     * This bypasses authentication and uses local test data
     */
    private fun enableOfflineMode() {
        // Only available in debug builds
        if (BuildConfig.DEBUG) {
            viewModelScope.launch {
                _uiState.value = AuthUiState.Loading
                
                try {
                    // Enable offline mode in the repository
                    authRepository.enableOfflineTestingMode(true)
                        .onSuccess {
                            // Collect the latest user from the flow
                            authRepository.currentUserFlow.collect { user ->
                                if (user != null) {
                                    _uiState.value = AuthUiState.Success(user)
                                    return@collect // Exit flow collection once we have a user
                                }
                            }
                        }
                        .onFailure { error ->
                            _uiState.value = AuthUiState.Error(error.message ?: "Failed to enable offline mode")
                        }
                } catch (e: Exception) {
                    _uiState.value = AuthUiState.Error("Failed to enable offline mode: ${e.message}")
                }
            }
        }
    }
}
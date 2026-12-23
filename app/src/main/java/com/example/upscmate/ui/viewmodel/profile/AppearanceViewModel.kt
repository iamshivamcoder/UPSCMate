package com.example.upscmate.ui.viewmodel.profile

import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.ui.viewmodel.common.BaseViewModel
import com.example.upscmate.ui.viewmodel.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.firstOrNull
import timber.log.Timber
import javax.inject.Inject

/**
 * UI State for Appearance settings screen
 */
data class AppearanceUiState(
    val darkModeEnabled: Boolean = false,
    val appTheme: String = "Default",
    override val isLoading: Boolean = false,
    override val error: String? = null,
    override val message: String? = null
) : UiState {
    override fun copyCommon(
        isLoading: Boolean,
        error: String?,
        message: String?
    ): UiState = copy(
        isLoading = isLoading,
        error = error,
        message = message
    )
}

/**
 * ViewModel for managing appearance settings
 * MIGRATED TO BaseViewModel
 */
@HiltViewModel
class AppearanceViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository
) : BaseViewModel<AppearanceUiState>(AppearanceUiState()) {

    private val currentUserId: String?
        get() = authRepository.getCurrentUserId()
    
    init {
        loadAppearanceSettings()
    }
    
    fun loadAppearanceSettings() = launchWithLoading {
        val profile = profileRepository.getUserProfile().firstOrNull()
        profile?.let {
            updateState { state ->
                state.copy(
                    darkModeEnabled = it.darkModeEnabled,
                    appTheme = it.appTheme
                )
            }
            Timber.d("Loaded appearance settings: darkMode=${it.darkModeEnabled}, theme=${it.appTheme}")
        }
    }
    
    fun updateAppearanceSettings(darkModeEnabled: Boolean, appTheme: String) = launchWithLoading {
        if (currentUserId == null) {
            setError("Cannot update appearance settings: User not logged in")
            return@launchWithLoading
        }

        val currentProfile = profileRepository.getCurrentProfileDirectly()
            ?: run {
                setError("Cannot update appearance settings: Current profile not found")
                return@launchWithLoading
            }

        val updatedProfile = currentProfile.copy(
            darkModeEnabled = darkModeEnabled,
            appTheme = appTheme
        )

        profileRepository.saveUserProfile(updatedProfile)
        
        updateState { it.copy(darkModeEnabled = darkModeEnabled, appTheme = appTheme) }

        // Sync updated profile to Firebase
        val result = authRepository.updateUserProfile(updatedProfile) 
        if (result.isSuccess) {
            Timber.d("Profile successfully synced to Firebase")
        } else {
            Timber.e("Failed to sync profile: ${result.exceptionOrNull()?.message}")
        }
        
        Timber.d("Updated appearance settings: darkMode=$darkModeEnabled, theme=$appTheme")
    }
}
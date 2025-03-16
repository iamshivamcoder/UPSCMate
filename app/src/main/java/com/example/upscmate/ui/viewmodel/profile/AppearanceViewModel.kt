package com.example.upscmate.ui.viewmodel.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.domain.mapper.UserProfileMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * ViewModel for managing appearance settings
 */
@HiltViewModel
class AppearanceViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val userProfileMapper: UserProfileMapper
) : ViewModel() {

    private val _darkModeEnabled = MutableStateFlow(false)
    val darkModeEnabled: StateFlow<Boolean> = _darkModeEnabled.asStateFlow()
    
    private val _appTheme = MutableStateFlow("Default")
    val appTheme: StateFlow<String> = _appTheme.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Get current user ID from auth repository
    private val currentUserId: String?
        get() = authRepository.getCurrentUserId()
    
    init {
        loadAppearanceSettings()
    }
    
    /**
     * Load the current appearance settings
     */
    fun loadAppearanceSettings() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                val profile = profileRepository.getUserProfile().firstOrNull()
                profile?.let {
                    _darkModeEnabled.value = it.darkModeEnabled
                    _appTheme.value = it.appTheme
                    
                    Timber.d("Loaded appearance settings: darkMode=${it.darkModeEnabled}, theme=${it.appTheme}")
                }
                
            } catch (e: Exception) {
                Timber.e(e, "Error loading appearance settings")
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Update appearance settings
     */
    fun updateAppearanceSettings(darkModeEnabled: Boolean, appTheme: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                if (currentUserId == null) {
                    Timber.e("Cannot update appearance settings: User not logged in")
                    return@launch
                }

                // Get current profile
                val currentProfile = try {
                    profileRepository.getUserProfile().firstOrNull()
                } catch (e: Exception) {
                    null
                } ?: return@launch

                // Create updated profile with appearance settings
                val updatedEntity = currentProfile.copy(
                    darkModeEnabled = darkModeEnabled,
                    appTheme = appTheme
                )

                // Save to repository
                profileRepository.updateProfile(updatedEntity)
                
                // Update local state
                _darkModeEnabled.value = darkModeEnabled
                _appTheme.value = appTheme

                // Sync updated profile to Firebase
                try {
                    val domainProfile = userProfileMapper.mapToDomain(updatedEntity)
                    val result = authRepository.updateUserProfile(domainProfile)
                    if (result.isSuccess) {
                        Timber.d("Profile successfully synced to Firebase")
                    } else {
                        Timber.e("Failed to sync profile: ${result.exceptionOrNull()?.message}")
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Failed to sync updated profile to Firebase")
                }
                
                Timber.d("Updated appearance settings: darkMode=$darkModeEnabled, theme=$appTheme")
            } catch (e: Exception) {
                Timber.e(e, "Error updating appearance settings")
            } finally {
                _isLoading.value = false
            }
        }
    }
}
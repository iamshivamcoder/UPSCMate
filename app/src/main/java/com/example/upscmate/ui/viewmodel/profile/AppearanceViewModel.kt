package com.example.upscmate.ui.viewmodel.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
// import com.example.upscmate.domain.mapper.UserProfileMapper // No longer needed here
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
    private val profileRepository: ProfileRepository
    // private val userProfileMapper: UserProfileMapper // Removed as it's not used
) : ViewModel() {

    private val _darkModeEnabled = MutableStateFlow(false)
    val darkModeEnabled: StateFlow<Boolean> = _darkModeEnabled.asStateFlow()
    
    private val _appTheme = MutableStateFlow("Default")
    val appTheme: StateFlow<String> = _appTheme.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val currentUserId: String?
        get() = authRepository.getCurrentUserId()
    
    init {
        loadAppearanceSettings()
    }
    
    fun loadAppearanceSettings() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                // profileRepository.getUserProfile() already returns Flow<UserProfile?>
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
    
    fun updateAppearanceSettings(darkModeEnabled: Boolean, appTheme: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                if (currentUserId == null) {
                    Timber.e("Cannot update appearance settings: User not logged in")
                    return@launch
                }

                val currentProfile = profileRepository.getCurrentProfileDirectly() // Use direct suspend fun
                 ?: run {
                    Timber.e("Cannot update appearance settings: Current profile not found")
                    _isLoading.value = false
                    return@launch
                }

                val updatedProfile = currentProfile.copy(
                    darkModeEnabled = darkModeEnabled,
                    appTheme = appTheme
                )

                profileRepository.saveUserProfile(updatedProfile) // Changed to saveUserProfile
                
                _darkModeEnabled.value = darkModeEnabled
                _appTheme.value = appTheme

                // Sync updated profile to Firebase
                // updatedProfile is already a UserProfile (domain model)
                val result = authRepository.updateUserProfile(updatedProfile) 
                if (result.isSuccess) {
                    Timber.d("Profile successfully synced to Firebase")
                } else {
                    Timber.e("Failed to sync profile: ${result.exceptionOrNull()?.message}")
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
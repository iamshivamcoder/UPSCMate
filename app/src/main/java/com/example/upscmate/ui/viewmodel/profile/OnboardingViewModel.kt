package com.example.upscmate.ui.viewmodel.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.domain.mapper.UserProfileMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

/**
 * States for the onboarding process
 */
sealed class OnboardingState {
    object NotStarted : OnboardingState()
    object Required : OnboardingState()
    object InProgress : OnboardingState()
    object Completed : OnboardingState()
}

/**
 * UI state for onboarding screen
 */
sealed class OnboardingUiState {
    object Loading : OnboardingUiState()
    object Success : OnboardingUiState()
    data class Error(val message: String) : OnboardingUiState()
}

/**
 * ViewModel for managing user onboarding process
 */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val userProfileMapper: UserProfileMapper
) : ViewModel() {

    private val _uiState = MutableStateFlow<OnboardingUiState>(OnboardingUiState.Loading)
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    private val _onboardingState = MutableStateFlow<OnboardingState>(OnboardingState.NotStarted)
    val onboardingState: StateFlow<OnboardingState> = _onboardingState.asStateFlow()

    // Get current user ID from auth repository
    private val currentUserId: String?
        get() = authRepository.getCurrentUserId()

    init {
        checkOnboardingStatus()
    }

    /**
     * Checks if the user needs to complete onboarding
     */
    fun checkOnboardingStatus() {
        viewModelScope.launch {
            try {
                _uiState.value = OnboardingUiState.Loading
                
                val profileEntity = profileRepository.getUserProfile().firstOrNull()
                
                if (profileEntity != null) {
                    checkOnboardingState(profileEntity)
                } else {
                    _onboardingState.value = OnboardingState.Required
                }
                
                _uiState.value = OnboardingUiState.Success
            } catch (e: Exception) {
                Timber.e(e, "Error checking onboarding status")
                _uiState.value = OnboardingUiState.Error("Failed to check onboarding status: ${e.message}")
            }
        }
    }

    /**
     * Determine if onboarding is required based on profile fields
     */
    private fun checkOnboardingState(profileEntity: UserProfileEntity) {
        Timber.d("Checking onboarding state with profile data: examType=${profileEntity.examType}, targetYear=${profileEntity.targetYear}, optionalSubject=${profileEntity.optionalSubject}")
        
        // Check if key profile fields are filled in
        val needsOnboarding = profileEntity.examType == null ||
                profileEntity.targetYear == null ||
                profileEntity.optionalSubject == null
                
        _onboardingState.value = if (needsOnboarding) {
            Timber.d("Onboarding is required because: " + 
                    "examType is ${if (profileEntity.examType == null) "missing" else "present"}, " +
                    "targetYear is ${if (profileEntity.targetYear == null) "missing" else "present"}, " +
                    "optionalSubject is ${if (profileEntity.optionalSubject == null) "missing" else "present"}")
            OnboardingState.Required
        } else {
            Timber.d("Onboarding is complete - all required fields are present")
            OnboardingState.Completed
        }
    }
    
    /**
     * Complete the onboarding process with user preferences
     */
    fun completeOnboarding(
        examType: String,
        targetYear: Int,
        attemptNumber: Int?,
        optionalSubject: String?,
        preparationStage: String,
        dailyGoalMinutes: Int,
        weeklyGoalHours: Int
    ) {
        viewModelScope.launch {
            try {
                _uiState.value = OnboardingUiState.Loading
                val userId = currentUserId ?: return@launch

                Timber.d("Starting onboarding completion with examType: $examType, " +
                         "targetYear: $targetYear, attemptNumber: $attemptNumber")

                // Validate required fields
                if (examType.isBlank() || targetYear <= 0 || optionalSubject.isNullOrBlank()) {
                    Timber.w("Onboarding validation failed - required fields missing: " +
                             "examType: ${examType.isBlank()}, " +
                             "targetYear: ${targetYear <= 0}, " +
                             "optionalSubject: ${optionalSubject.isNullOrBlank()}")
                    _uiState.value = OnboardingUiState.Error("Please fill in all required fields")
                    return@launch
                }

                // Get current profile from a background thread
                val currentProfile = withContext(Dispatchers.IO) {
                    try {
                        profileRepository.getUserProfile().firstOrNull()
                    } catch (e: Exception) {
                        Timber.e(e, "Error getting profile during onboarding")
                        null
                    }
                } ?: run {
                    Timber.e("Current profile is null during onboarding")
                    _uiState.value = OnboardingUiState.Error("Profile not found")
                    return@launch
                }

                // Log current profile state before update
                Timber.d("Current profile before update: examType=${currentProfile.examType}, targetYear=${currentProfile.targetYear}, optionalSubject=${currentProfile.optionalSubject}")

                // Create updated profile with onboarding data
                val updatedEntity = currentProfile.copy(
                    examType = examType,
                    targetYear = targetYear,
                    attemptNumber = attemptNumber,
                    optionalSubject = optionalSubject,
                    preparationStage = preparationStage,
                    dailyGoalMinutes = dailyGoalMinutes,
                    weeklyGoalHours = weeklyGoalHours,
                    lastActive = System.currentTimeMillis()
                )

                // Save to repository in background thread
                withContext(Dispatchers.IO) {
                    profileRepository.updateProfile(updatedEntity)
                    Timber.d("Profile updated with onboarding data")
                    Timber.d("Database update attempted with examType: $examType, targetYear: $targetYear, optionalSubject: $optionalSubject")
                }

                // Wait a moment to ensure persistence
                delay(200)
                
                // Verify the update was successful by retrieving the updated profile
                val verifiedProfile = withContext(Dispatchers.IO) {
                    try {
                        profileRepository.getUserProfile().first()
                    } catch (e: Exception) {
                        Timber.e(e, "Error verifying profile update")
                        updatedEntity // Fallback to the entity we tried to save
                    }
                } ?: updatedEntity // Additional null check
                
                // Log the verified profile data to check if it was saved correctly
                Timber.d("Verified profile: examType=${verifiedProfile.examType}, targetYear=${verifiedProfile.targetYear}, optionalSubject=${verifiedProfile.optionalSubject}")
                
                // Verify critical fields are updated
                if (verifiedProfile.examType != examType || 
                    verifiedProfile.targetYear != targetYear || 
                    verifiedProfile.optionalSubject != optionalSubject) {
                        
                    Timber.w("Profile verification failed - attempting another save")
                    Timber.w("Profile verification failed - expected examType: $examType, got: ${verifiedProfile.examType}")
                    Timber.w("Profile verification failed - expected targetYear: $targetYear, got: ${verifiedProfile.targetYear}")
                    Timber.w("Profile verification failed - expected optionalSubject: $optionalSubject, got: ${verifiedProfile.optionalSubject}")
                    // If critical fields didn't update, try one more time
                    withContext(Dispatchers.IO) {
                        profileRepository.updateProfile(updatedEntity)
                        delay(300) // Wait longer on second attempt
                    }
                }
                
                // Check onboarding state with final profile
                val finalProfile = withContext(Dispatchers.IO) {
                    profileRepository.getUserProfile().first() ?: verifiedProfile
                }
                
                Timber.d("Onboarding completed - updated profile values: " +
                          "examType: ${finalProfile.examType}, " +
                          "targetYear: ${finalProfile.targetYear}, " +
                          "optionalSubject: ${finalProfile.optionalSubject}, " +
                          "dailyGoal: ${finalProfile.dailyGoalMinutes} min")
                
                // Update onboarding state
                checkOnboardingState(finalProfile)
                _uiState.value = OnboardingUiState.Success
                
                // Also update Firebase
                try {
                    val domainProfile = userProfileMapper.mapToDomain(finalProfile)
                    authRepository.updateUserProfile(domainProfile)
                } catch (e: Exception) {
                    Timber.e(e, "Failed to sync profile to Firebase, but local update succeeded")
                }

            } catch (e: Exception) {
                Timber.e(e, "Failed to save profile during onboarding")
                _uiState.value = OnboardingUiState.Error("Failed to save profile: ${e.localizedMessage}")
            }
        }
    }
}
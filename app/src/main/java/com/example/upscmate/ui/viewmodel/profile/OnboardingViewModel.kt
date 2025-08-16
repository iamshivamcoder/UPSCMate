package com.example.upscmate.ui.viewmodel.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.domain.model.profile.UserProfile 
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject


sealed class OnboardingUiState {
    object Loading : OnboardingUiState()
    object Success : OnboardingUiState()
    data class Error(val message: String) : OnboardingUiState()
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<OnboardingUiState>(OnboardingUiState.Loading)
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    // Use OnboardingState from ProfileViewModel
    private val _onboardingState = MutableStateFlow<OnboardingState>(OnboardingState.Initial) 
    val onboardingState: StateFlow<OnboardingState> = _onboardingState.asStateFlow()

    private val currentUserId: String?
        get() = authRepository.getCurrentUserId()

    init {
        checkOnboardingStatus()
    }

    fun checkOnboardingStatus() {
        viewModelScope.launch {
            try {
                _uiState.value = OnboardingUiState.Loading
                
                val profile = profileRepository.getCurrentProfileDirectly()
                
                if (profile != null) {
                    updateLocalOnboardingStateFromProfile(profile) 
                } else {
                    // If no profile, it's definitely required.
                    _onboardingState.value = OnboardingState.Required 
                }
                
                _uiState.value = OnboardingUiState.Success
            } catch (e: Exception) {
                Timber.e(e, "Error checking onboarding status")
                _uiState.value = OnboardingUiState.Error("Failed to check onboarding status: ${e.message}")
                _onboardingState.value = OnboardingState.Error("Failed to check status: ${e.message}")
            }
        }
    }

    // Renamed from checkOnboardingState to avoid confusion and reflect its action on the ViewModel's state
    private fun updateLocalOnboardingStateFromProfile(profile: UserProfile) {
        Timber.d("updateLocalOnboardingStateFromProfile with data: examType=${profile.examType}, targetYear=${profile.targetYear}, optionalSubject=${profile.optionalSubject}")
        
        val needsOnboarding = profile.examType.isNullOrBlank() ||
                profile.targetYear == null || profile.targetYear <= 0 ||
                profile.optionalSubject.isNullOrBlank()
        _onboardingState.value = if (needsOnboarding) {
            Timber.d("Onboarding is required because: examType is %s, targetYear is %s, optionalSubject is %s",
                if (profile.examType.isNullOrBlank()) "missing/blank" else "present",
                if (profile.targetYear == null || profile.targetYear <= 0) "missing/invalid" else "present",
                if (profile.optionalSubject.isNullOrBlank()) "missing/blank" else "present")
            OnboardingState.Required
        } else {
            Timber.d("Onboarding is complete - all required fields are present")
            OnboardingState.Completed
        }
    }
    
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
                // _onboardingState.value = OnboardingState.InProgress // No longer exists, Loading UI state covers this
                val userId = currentUserId ?: run {
                    _uiState.value = OnboardingUiState.Error("User not logged in")
                    _onboardingState.value = OnboardingState.Error("User not logged in")
                    return@launch
                }

                Timber.d("Starting onboarding completion with examType: %s, targetYear: %d, attemptNumber: %s", examType, targetYear, attemptNumber)

                if (examType.isBlank() || targetYear <= 0 || optionalSubject.isNullOrBlank()) {
                    Timber.w("Onboarding validation failed - required fields missing: examType: %b, targetYear: %b, optionalSubject: %b", examType.isBlank(), targetYear <= 0, optionalSubject.isNullOrBlank())
                    _uiState.value = OnboardingUiState.Error("Please fill in all required fields: Exam Type, Target Year, and Optional Subject.")
                    return@launch
                }

                val currentDomainProfile = withContext(Dispatchers.IO) {
                    profileRepository.getCurrentProfileDirectly()
                } ?: run {
                    Timber.e("Current profile is null during onboarding")
                    _uiState.value = OnboardingUiState.Error("Profile not found. Please try again.")
                    _onboardingState.value = OnboardingState.Error("Profile not found for onboarding")
                    return@launch
                }

                Timber.d("Current profile before update: examType=%s, targetYear=%s, optionalSubject=%s", currentDomainProfile.examType, currentDomainProfile.targetYear, currentDomainProfile.optionalSubject)

                val updatedDomainProfile = currentDomainProfile.copy(
                    examType = examType,
                    targetYear = targetYear,
                    attemptNumber = attemptNumber,
                    optionalSubject = optionalSubject,
                    preparationStage = preparationStage,
                    dailyGoalMinutes = dailyGoalMinutes,
                    weeklyGoalHours = weeklyGoalHours,
                    lastLogin = System.currentTimeMillis() // Changed lastActive to lastLogin
                )

                withContext(Dispatchers.IO) {
                    profileRepository.saveUserProfile(updatedDomainProfile)
                    Timber.d("Profile updated with onboarding data")
                    Timber.d("Database update attempted with examType: $examType, targetYear: $targetYear, optionalSubject: $optionalSubject")
                }

                delay(200) 
                
                val verifiedProfile = withContext(Dispatchers.IO) {
                    profileRepository.getCurrentProfileDirectly() ?: updatedDomainProfile
                }
                
                Timber.d("Verified profile: examType=%s, targetYear=%s, optionalSubject=%s", verifiedProfile.examType, verifiedProfile.targetYear, verifiedProfile.optionalSubject)

                // Sync with Firebase
                val syncResult = authRepository.updateUserProfile(verifiedProfile) 
                if (syncResult.isSuccess) {
                    Timber.d("Onboarding data synced to Firebase successfully.")
                } else {
                    Timber.e(syncResult.exceptionOrNull(), "Failed to sync onboarding data to Firebase, but local update succeeded")
                    // Not treating as a fatal error for onboarding completion itself, local is saved.
                }

                updateLocalOnboardingStateFromProfile(verifiedProfile)
                _uiState.value = OnboardingUiState.Success
                Timber.d("Onboarding completed - updated profile values: examType: %s, targetYear: %s, optionalSubject: %s, dailyGoal: %d min. Current local state: %s", verifiedProfile.examType, verifiedProfile.targetYear, verifiedProfile.optionalSubject, verifiedProfile.dailyGoalMinutes, _onboardingState.value)

            } catch (e: Exception) {
                Timber.e(e, "Failed to save profile during onboarding")
                _uiState.value = OnboardingUiState.Error("Failed to save profile: ${e.localizedMessage}")
                _onboardingState.value = OnboardingState.Error("Failed to save profile: ${e.message}")
            }
        }
    }
}
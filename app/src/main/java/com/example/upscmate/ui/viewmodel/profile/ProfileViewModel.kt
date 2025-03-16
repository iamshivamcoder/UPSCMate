package com.example.upscmate.ui.viewmodel.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.practice.PracticeRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.data.repository.study.StudyProgressRepository
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.ui.model.UiUserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

sealed class ProfileUiState {
    object Loading : ProfileUiState()
    object Success : ProfileUiState()
    object NeedsOnboarding : ProfileUiState()
    data class Error(val message: String) : ProfileUiState()
}

sealed class OnboardingState {
    object NotStarted : OnboardingState()
    object Required : OnboardingState()
    object InProgress : OnboardingState()
    object Completed : OnboardingState()
}

data class StudyStats(
    val studyHours: Int = 0,
    val questionsAnswered: Int = 0,
    val testsCompleted: Int = 0,
    val streakDays: Int = 0
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val studyProgressRepository: StudyProgressRepository,
    private val practiceRepository: PracticeRepository,
    private val userProfileMapper: UserProfileMapper
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _userProfile = MutableStateFlow<UiUserProfile?>(null)
    val userProfile: StateFlow<UiUserProfile?> = _userProfile.asStateFlow()

    private val _studyStats = MutableStateFlow<StudyStats>(StudyStats())
    val studyStats: StateFlow<StudyStats> = _studyStats.asStateFlow()

    private val _onboardingState = MutableStateFlow<OnboardingState>(OnboardingState.NotStarted)
    val onboardingState: StateFlow<OnboardingState> = _onboardingState.asStateFlow()

    // Connectivity monitoring
    private val _isNetworkAvailable = MutableStateFlow(true)

    // Get current user ID from auth repository
    private val currentUserId: String?
        get() = authRepository.getCurrentUserId()

    // Use a single job to prevent multiple concurrent data loading attempts
    private val loadingJob = MutableStateFlow<Job?>(null)

    init {
        loadUserDataOnce()

        // Start a periodic refresh job for real-time data
        viewModelScope.launch {
            while (isActive) {
                delay(300000) // 5 minutes
                refreshStatsOnly()
            }
        }
    }

    private fun loadUserDataOnce() {
        // Cancel any existing loading job first to avoid conflicts
        loadingJob.value?.cancel()

        val job = viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading

            val userId = currentUserId
            if (userId == null) {
                _uiState.value = ProfileUiState.Error("User not logged in")
                return@launch
            }

            try {
                // Use a suspension point here to ensure proper sequencing
                val profileLoaded = loadUserProfileData()

                // Only load study stats after profile is loaded successfully
                if (profileLoaded && _uiState.value is ProfileUiState.Success) {
                    loadStudyStatsData()
                }
            } catch (e: Exception) {
                if (e is CancellationException) {
                    Timber.d("Loading job was cancelled")
                } else {
                    _uiState.value = ProfileUiState.Error("Error loading user data: ${e.message}")
                    Timber.e(e, "Error in loadUserData")
                }
            } finally {
                // Clear the job reference when done
                if (loadingJob.value == this) {
                    loadingJob.value = null
                }
            }
        }

        // Store the new job
        loadingJob.value = job
    }

    private suspend fun loadUserProfileData(): Boolean {
        val userId = currentUserId
        if (userId == null) {
            _uiState.value = ProfileUiState.Error("User not logged in")
            Timber.d("loadUserProfileData: User not logged in")
            return false
        }

        try {
            Timber.d("loadUserProfileData: Starting to load profile")
            
            // Use first() instead of collect() to make this a single operation
            // This prevents continuous collection that might lead to cancellation issues
            val profileEntity = profileRepository.getUserProfile()
                .flowOn(Dispatchers.IO)
                .catch { e ->
                    Timber.e(e, "loadUserProfileData: Error loading profile")
                    throw e  // Re-throw to be caught by the outer try-catch
                }
                .firstOrNull()
                
            if (profileEntity == null) {
                Timber.d("loadUserProfileData: No profile found, creating initial profile")
                // Check if we need to create an initial profile
                createInitialProfile(userId)
                return false
            } else {
                Timber.d("loadUserProfileData: Profile found, mapping to UI model")
                val domainProfile = userProfileMapper.mapToDomain(profileEntity)
                val uiProfile = userProfileMapper.mapToUiModel(domainProfile)
                _userProfile.value = uiProfile
                _uiState.value = ProfileUiState.Success
                Timber.d("loadUserProfileData: Profile loaded successfully")

                // Check if onboarding is needed
                checkOnboardingState(profileEntity)
                return true
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                Timber.d("loadUserProfileData: Job cancelled")
                throw e  // Propagate cancellation
            } else {
                _uiState.value = ProfileUiState.Error("Error loading profile: ${e.message}")
                Timber.e(e, "Error loading profile")
                return false
            }
        }
    }

    private suspend fun loadStudyStatsData() {
        try {
            Timber.d("loadStudyStatsData: Starting to load stats")
            
            // Calculate statistics from different repositories using withContext to avoid blocking
            val totalStudyHours = withContext(Dispatchers.IO) { calculateTotalStudyHours() }
            val totalQuestions = withContext(Dispatchers.IO) { calculateTotalQuestions() }
            val totalTests = withContext(Dispatchers.IO) { calculateTotalTests() }
            val streakDays = withContext(Dispatchers.IO) { calculateStreak() }
            
            Timber.d("loadStudyStatsData: Stats calculated - hours: $totalStudyHours, questions: $totalQuestions, tests: $totalTests, streak: $streakDays")

            // Only update stats if they're different to avoid UI recompositions
            val currentStats = _studyStats.value
            if (currentStats.studyHours != totalStudyHours || 
                currentStats.questionsAnswered != totalQuestions ||
                currentStats.testsCompleted != totalTests ||
                currentStats.streakDays != streakDays) {
                
                _studyStats.value = StudyStats(
                    studyHours = totalStudyHours,
                    questionsAnswered = totalQuestions,
                    testsCompleted = totalTests,
                    streakDays = streakDays
                )
                
                Timber.d("loadStudyStatsData: Stats state updated")
            } else {
                Timber.d("loadStudyStatsData: No change in stats, skipping update")
            }

            // Don't update profile in this method - it's causing a loop
            // We'll update profile stats in a separate background job
            withContext(Dispatchers.IO) {
                updateStatsInBackground(totalStudyHours, totalQuestions, totalTests, streakDays)
            }

        } catch (e: Exception) {
            if (e is CancellationException) {
                Timber.d("loadStudyStatsData: Job was cancelled")
                throw e
            } else {
                // Log error but don't change UI state as profile could still be displayed
                Timber.e(e, "Error loading stats")
            }
        }
    }
    
    // Background method to update profile stats without affecting UI
    private suspend fun updateStatsInBackground(
        hours: Int,
        questions: Int,
        tests: Int,
        streak: Int
    ) = withContext(Dispatchers.IO) {
        try {
            // Get profile entity directly from repository without storing in StateFlow
            val profileEntity = profileRepository.getUserProfile().firstOrNull()

            if (profileEntity != null) {
                updateProfileWithStats(
                    profileEntity,
                    hours,
                    questions,
                    tests,
                    streak
                )
                
                // Sync updated profile to Firebase
                try {
                    val domainProfile = userProfileMapper.mapToDomain(profileEntity)
                    val result = authRepository.updateUserProfile(domainProfile)
                    if (result.isSuccess) {
                        Timber.d("Profile successfully synced to Firebase")
                    } else {
                        Timber.e("Failed to sync profile: ${result.exceptionOrNull()?.message}")
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Failed to sync updated stats to Firebase")
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to update stats in background")
        }
    }

    private suspend fun createInitialProfile(userId: String) {
        try {
            // Try to get the current user from auth repository
            val user = try {
                authRepository.currentUserFlow.firstOrNull()
            } catch (e: Exception) {
                Timber.e(e, "Error getting user from auth repository")
                null
            }

            if (user != null) {
                // Create a profile entity from the user
                val profileEntity = UserProfileEntity(
                    userId = userId,
                    name = user.name,
                    email = user.email,
                    photoUrl = user.photoUrl
                )

                // Save to repository
                profileRepository.createOrUpdateProfile(profileEntity)

                // Set onboarding state
                _onboardingState.value = OnboardingState.Required
                _uiState.value = ProfileUiState.NeedsOnboarding

                // Load the profile again
                loadUserProfileData()
            } else {
                // Create a minimal profile if we couldn't get user info
                val defaultProfile = UserProfileEntity(
                    userId = userId,
                    name = "User",
                    email = "user@example.com",
                    photoUrl = null
                )

                profileRepository.createOrUpdateProfile(defaultProfile)
                _onboardingState.value = OnboardingState.Required
                _uiState.value = ProfileUiState.NeedsOnboarding
            }
        } catch (e: Exception) {
            _uiState.value = ProfileUiState.Error("Failed to create profile: ${e.message}")
        }
    }

    private fun checkOnboardingState(profileEntity: UserProfileEntity) {
        // Check if key profile fields are filled in
        val needsOnboarding = profileEntity.examType == null ||
                profileEntity.targetYear == null ||
                profileEntity.optionalSubject == null

        _onboardingState.value = if (needsOnboarding) {
            OnboardingState.Required
        } else {
            OnboardingState.Completed
        }
    }

    private fun loadStudyStats() {
        viewModelScope.launch {
            try {
                // Calculate statistics from different repositories
                val totalStudyHours = calculateTotalStudyHours()
                val totalQuestions = calculateTotalQuestions()
                val totalTests = calculateTotalTests()
                val streakDays = calculateStreak()

                _studyStats.value = StudyStats(
                    studyHours = totalStudyHours,
                    questionsAnswered = totalQuestions,
                    testsCompleted = totalTests,
                    streakDays = streakDays
                )

                // Update the profile with latest stats if we have a profile
                val profileEntity = try {
                    profileRepository.getUserProfile().firstOrNull()
                } catch (e: Exception) {
                    null
                }

                if (profileEntity != null) {
                    updateProfileWithStats(
                        profileEntity,
                        totalStudyHours,
                        totalQuestions,
                        totalTests,
                        streakDays
                    )
                    
                    // Sync updated profile to Firebase
                    try {
                        val domainProfile = userProfileMapper.mapToDomain(profileEntity)
                        val result = authRepository.updateUserProfile(domainProfile)
                        if (result.isSuccess) {
                            Timber.d("Profile successfully synced to Firebase")
                        } else {
                            Timber.e("Failed to sync profile: ${result.exceptionOrNull()?.message}")
                        }
                    } catch (e: Exception) {
                        Timber.e(e, "Failed to sync updated stats to Firebase")
                    }
                }

            } catch (e: Exception) {
                // Log error but don't change UI state as profile could still be displayed
                Timber.e(e, "Error loading stats")
            }
        }
    }

    fun refreshData() {
        // Cancel any existing loading job first to avoid conflicts
        loadingJob.value?.cancel()

        val job = viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading

            val userId = currentUserId
            if (userId == null) {
                _uiState.value = ProfileUiState.Error("User not logged in")
                return@launch
            }

            try {
                // Use a suspension point here to ensure proper sequencing
                val profileLoaded = loadUserProfileData()

                // Only load study stats after profile is loaded successfully
                if (profileLoaded && _uiState.value is ProfileUiState.Success) {
                    loadStudyStatsData()

                    // Update profile in Firebase if network is available
                    syncProfileToFirebase()
                }
            } catch (e: Exception) {
                if (e is CancellationException) {
                    Timber.d("Loading job was cancelled")
                } else {
                    _uiState.value = ProfileUiState.Error("Error loading user data: ${e.message}")
                    Timber.e(e, "Error in loadUserData")
                }
            } finally {
                // Clear the job reference when done
                if (loadingJob.value == this) {
                    loadingJob.value = null
                }
            }
        }

        // Store the new job
        loadingJob.value = job
    }

    private fun refreshStatsOnly() {
        viewModelScope.launch {
            try {
                if (_uiState.value is ProfileUiState.Success) {
                    loadStudyStatsData()
                }
            } catch (e: Exception) {
                Timber.e(e, "Error refreshing stats")
            }
        }
    }

    private suspend fun syncProfileToFirebase() {
        try {
            val profile = _userProfile.value ?: return
            val userProfile = userProfileMapper.mapFromUiModel(profile)

            val result = authRepository.updateUserProfile(userProfile)
            if (result.isSuccess) {
                Timber.d("Profile successfully synced to Firebase")
            } else {
                Timber.e("Failed to sync profile: ${result.exceptionOrNull()?.message}")
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to sync profile to Firebase")
        }
    }

    private suspend fun updateProfileWithStats(
        profile: UserProfileEntity,
        hours: Int,
        questions: Int,
        tests: Int,
        streak: Int
    ) {
        try {
            // Only update if something has actually changed
            if (profile.totalStudyHours != hours ||
                profile.questionsAttempted != questions ||
                profile.testsCompleted != tests ||
                profile.streakDays != streak) {
                
                // Create updated profile with new stats
                val updatedProfile = profile.copy(
                    totalStudyHours = hours,
                    questionsAttempted = questions,
                    testsCompleted = tests,
                    streakDays = streak,
                    lastActive = System.currentTimeMillis()
                )
                
                // Save to repository
                profileRepository.updateProfile(updatedProfile)
                
                // Don't update the UI state - the profile is already loaded
                // and we don't want to trigger another recompose
            }
        } catch (e: Exception) {
            Timber.e(e, "Error updating profile stats")
        }
    }

    fun updateBasicProfile(name: String, email: String, photoUrl: String?) {
        viewModelScope.launch {
            try {
                _uiState.value = ProfileUiState.Loading
                if (currentUserId == null) {
                    _uiState.value = ProfileUiState.Error("User not logged in")
                    return@launch
                }

                // Get current profile
                val currentProfile = try {
                    profileRepository.getUserProfile().firstOrNull()
                } catch (e: Exception) {
                    Timber.e(e, "Error retrieving current profile: ${e.message}")
                    null
                } ?: run {
                    _uiState.value = ProfileUiState.Error("Profile not found")
                    return@launch
                }

                Timber.d("Updating profile - Current name: ${currentProfile.name}, New name: $name")

                // Create updated profile
                val updatedEntity = currentProfile.copy(
                    name = name,
                    email = email,
                    photoUrl = photoUrl,
                    lastActive = System.currentTimeMillis()
                )

                // Save to repository
                Timber.d("Saving updated profile with name: $name, email: $email")
                profileRepository.updateProfile(updatedEntity)

                // Wait to ensure DB transaction completes
                delay(200)
                
                // Verify the update by getting the latest profile
                val verifiedProfile = withContext(Dispatchers.IO) {
                    try {
                        profileRepository.getUserProfile().first() ?: updatedEntity
                    } catch (e: Exception) {
                        Timber.e(e, "Error verifying profile update: ${e.message}")
                        updatedEntity
                    }
                }
                
                Timber.d("Profile updated - Verified name: ${verifiedProfile.name}")

                // Update UI state
                val domainProfile = userProfileMapper.mapToDomain(verifiedProfile)
                _userProfile.value = userProfileMapper.mapToUiModel(domainProfile)
                _uiState.value = ProfileUiState.Success

                // Also update Firebase profile
                try {
                    val result = authRepository.updateUserProfile(domainProfile)
                    if (result.isSuccess) {
                        Timber.d("Profile successfully synced to Firebase")
                    } else {
                        Timber.e("Failed to sync profile to Firebase: ${result.exceptionOrNull()?.message}")
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Failed to sync profile to Firebase")
                }

            } catch (e: Exception) {
                Timber.e(e, "Failed to update profile: ${e.localizedMessage}")
                _uiState.value = ProfileUiState.Error("Failed to update profile: ${e.localizedMessage}")
            }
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
                _uiState.value = ProfileUiState.Loading
                val userId = currentUserId ?: return@launch

                Timber.d("Starting onboarding completion with examType: $examType, " +
                         "targetYear: $targetYear, attemptNumber: $attemptNumber")

                // Get current profile from a background thread
                val currentProfile = withContext(Dispatchers.IO) {
                    try {
                        profileRepository.getUserProfile().firstOrNull()
                    } catch (e: Exception) {
                        Timber.e(e, "Error getting profile during onboarding")
                        null
                    }
                } ?: run {
                    _uiState.value = ProfileUiState.Error("Profile not found")
                    return@launch
                }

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
                
                // Verify critical fields are updated
                if (verifiedProfile.examType != examType || 
                    verifiedProfile.targetYear != targetYear || 
                    verifiedProfile.attemptNumber != attemptNumber) {
                        
                    Timber.w("Profile verification failed - attempting another save")
                    // If critical fields didn't update, try one more time
                    withContext(Dispatchers.IO) {
                        profileRepository.updateProfile(updatedEntity)
                        delay(300) // Wait longer on second attempt
                    }
                }
                
                // Map and update UI state on main thread
                val finalProfile = withContext(Dispatchers.IO) {
                    profileRepository.getUserProfile().first() ?: verifiedProfile
                }
                
                Timber.d("Onboarding completed - updated profile values: " +
                          "examType: ${finalProfile.examType}, " +
                          "targetYear: ${finalProfile.targetYear}, " +
                          "dailyGoal: ${finalProfile.dailyGoalMinutes} min")
                          
                val domainProfile = userProfileMapper.mapToDomain(finalProfile)
                _userProfile.value = userProfileMapper.mapToUiModel(domainProfile)
                _onboardingState.value = OnboardingState.Completed
                _uiState.value = ProfileUiState.Success
                
                // Also update Firebase
                try {
                    authRepository.updateUserProfile(domainProfile)
                } catch (e: Exception) {
                    Timber.e(e, "Failed to sync profile to Firebase, but local update succeeded")
                }

            } catch (e: Exception) {
                Timber.e(e, "Failed to save profile during onboarding")
                _uiState.value = ProfileUiState.Error("Failed to save profile: ${e.localizedMessage}")
            }
        }
    }

    fun updateUserPreference(category: String, key: String, value: String) {
        viewModelScope.launch {
            try {
                val currentId = currentUserId ?: return@launch
                profileRepository.setPreference(currentId, category, key, value)
            } catch (e: Exception) {
                Timber.e(e, "Error updating preference")
            }
        }
    }

    fun updateAppearanceSettings(darkModeEnabled: Boolean, appTheme: String) {
        viewModelScope.launch {
            try {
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
            } catch (e: Exception) {
                Timber.e(e, "Error updating appearance settings")
            }
        }
    }

    private suspend fun calculateTotalStudyHours(): Int {
        // Get actual study data from the repository
        try {
            val currentTimeMillis = System.currentTimeMillis()
            val thirtyDaysAgo = currentTimeMillis - 30L * 24L * 60L * 60L * 1000L
            
            // Convert minutes to hours
            val totalStudyTime = studyProgressRepository.getTotalStudyTime(
                thirtyDaysAgo, 
                currentTimeMillis
            ).first()
            
            val result = when (totalStudyTime) {
                is Result.Success -> (totalStudyTime.data ?: 0) / 60
                else -> 0
            }
            
            Timber.d("Fetched total study hours: $result")
            return result
        } catch (e: Exception) {
            Timber.e(e, "Error calculating total study hours, using default value")
            return 0
        }
    }

    private suspend fun calculateTotalQuestions(): Int {
        try {
            val stats = practiceRepository.getPracticeStats()
            return when (stats) {
                is com.example.upscmate.util.Resource.Success -> stats.data.questionsAttempted
                else -> 0
            }
        } catch (e: Exception) {
            Timber.e(e, "Error calculating total questions")
            return 0
        }
    }

    private suspend fun calculateTotalTests(): Int {
        try {
            val stats = practiceRepository.getPracticeStats()
            return when (stats) {
                is com.example.upscmate.util.Resource.Success -> stats.data.testsTaken
                else -> 0
            }
        } catch (e: Exception) {
            Timber.e(e, "Error calculating total tests")
            return 0
        }
    }

    private suspend fun calculateStreak(): Int {
        // Get actual streak data from the repository
        try {
            val streakData = studyProgressRepository.getCurrentStreak().first()
            return when (streakData) {
                is Result.Success -> streakData.data ?: 0
                else -> 0
            }
        } catch (e: Exception) {
            Timber.e(e, "Error calculating streak, using default value")
            return 0
        }
    }
}
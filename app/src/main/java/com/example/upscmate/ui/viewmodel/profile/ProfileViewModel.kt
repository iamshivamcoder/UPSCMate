package com.example.upscmate.ui.viewmodel.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
// import com.example.upscmate.data.database.entity.profile.UserProfileEntity // No longer primary type for profiles here
import com.example.upscmate.domain.model.profile.UserProfile // Import UserProfile
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.practice.PracticeRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.data.repository.study.StudyProgressRepository
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.ui.model.UiUserProfile
import com.example.upscmate.util.Resource
import com.google.firebase.storage.FirebaseStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

// Make OnboardingState public so it can be imported elsewhere
public sealed class OnboardingState {
    object Initial : OnboardingState()
    object NotRequired : OnboardingState()
    object Required : OnboardingState()
    object Completed : OnboardingState()
    data class Error(val message: String) : OnboardingState()
}

sealed class ProfileUiState {
    object Loading : ProfileUiState()
    object Success : ProfileUiState()
    object NeedsOnboarding : ProfileUiState() // This might be better represented by OnboardingState.Required
    data class Error(val message: String) : ProfileUiState()
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val studyProgressRepository: StudyProgressRepository,
    private val practiceRepository: PracticeRepository,
    private val userProfileMapper: UserProfileMapper,
    private val firebaseStorage: FirebaseStorage
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _userProfile = MutableStateFlow<UiUserProfile?>(null)
    val userProfile: StateFlow<UiUserProfile?> = _userProfile.asStateFlow()

    // Correctly typed and initialized
    private val _onboardingState = MutableStateFlow<OnboardingState>(OnboardingState.Initial)
    val onboardingState: StateFlow<OnboardingState> = _onboardingState.asStateFlow()

    private val _studyStats = MutableStateFlow(StudyStats(studyHours = 0, questionsAnswered = 0, testsCompleted = 0, streakDays = 0)) // Explicitly pass defaults
    val studyStats: StateFlow<StudyStats> = _studyStats.asStateFlow()

    @Volatile
    private var isRefreshing: Boolean = false

    private val currentUserId: String?
        get() = authRepository.getCurrentUserId()

    init {
        viewModelScope.launch {
            if (!authRepository.isUserSignedIn()) {
                _uiState.value = ProfileUiState.Error("User not logged in")
                _onboardingState.value = OnboardingState.Error("User not logged in")
                Timber.w("User not logged in when initializing ProfileViewModel")
                return@launch
            }

            _uiState.value = ProfileUiState.Loading

            val cachedProfile = profileRepository.getCurrentProfileDirectly() // Returns UserProfile?

            if (cachedProfile != null) {
                Timber.d("ProfileViewModel: Found cached profile. Displaying immediately.")
                val uiProfile = userProfileMapper.mapToUiModel(cachedProfile)
                val authEmail = getAuthenticatedUserEmail()
                _userProfile.value = uiProfile.copy(email = authEmail ?: uiProfile.email)
                checkOnboardingState(cachedProfile) 
                _uiState.value = ProfileUiState.Success 
                loadStudyStats() 
            } else {
                Timber.d("ProfileViewModel: No cached profile found. Collecting from repository flow.")
                profileRepository.getUserProfile() 
                    .flowOn(Dispatchers.IO)
                    .catch { e ->
                        Timber.e(e, "Error collecting profile: ${e.message}")
                        _uiState.value = ProfileUiState.Error("Error loading profile: ${e.message}")
                        _onboardingState.value = OnboardingState.Error("Error loading profile")
                    }
                    .collect { profile -> 
                        val userId = currentUserId
                        if (userId == null) {
                            _uiState.value = ProfileUiState.Error("User became logged out during profile collection")
                            _onboardingState.value = OnboardingState.Error("User logged out")
                            Timber.w("User logged out during profile collection.")
                            return@collect
                        }

                        if (profile == null) {
                            Timber.d("ProfileViewModel: No profile found in DB for userId: $userId. Creating initial profile.")
                            createInitialProfile(userId)
                        } else {
                            Timber.d("ProfileViewModel: Profile found/updated for userId: $userId. Name: ${profile.name}, ExamType: ${profile.examType}")
                            val uiProfile = userProfileMapper.mapToUiModel(profile)
                            val authEmail = getAuthenticatedUserEmail()
                            _userProfile.value = uiProfile.copy(email = authEmail ?: uiProfile.email)
                            
                            checkOnboardingState(profile) 
                            Timber.d("ProfileViewModel: After checkOnboardingState, _onboardingState.value is ${_onboardingState.value}")
                            _uiState.value = ProfileUiState.Success
                            loadStudyStats()
                        }
                    }
            }
            
            currentUserId?.let {
                Timber.d("ProfileViewModel: Triggering background sync of full profile from Firebase via AuthStateListener.")
                authRepository.currentUserFlow.firstOrNull() 
            }
        }
    }

    private suspend fun createInitialProfile(userId: String) {
        try {
            Timber.d("createInitialProfile called for userId: $userId")
            val userDomainProfileFromAuth = authRepository.currentUserFlow.firstOrNull()

            if (userDomainProfileFromAuth != null) {
                Timber.d("createInitialProfile: User domain profile found from authRepository. Name: ${userDomainProfileFromAuth.name}")
                profileRepository.saveUserProfile(userDomainProfileFromAuth) 

                val authenticatedEmail = getAuthenticatedUserEmail()
                val uiProfile = userProfileMapper.mapToUiModel(userDomainProfileFromAuth).copy(
                    email = authenticatedEmail ?: userDomainProfileFromAuth.email
                )
                _userProfile.value = uiProfile
                Timber.d("createInitialProfile: Updated _userProfile.value with fetched domain profile. Email: ${uiProfile.email}")
                 _onboardingState.value = OnboardingState.Required // Set onboarding state
            } else {
                Timber.w("createInitialProfile: User domain profile NOT found from authRepository. Creating default profile.")
                val defaultUserProfile = UserProfile(
                    userId = userId,
                    name = "User", 
                    email = getAuthenticatedUserEmail() ?: "user@example.com",
                    photoUrl = null,
                    joinDate = System.currentTimeMillis(),
                    lastActive = System.currentTimeMillis()
                )
                profileRepository.saveUserProfile(defaultUserProfile) 
                _userProfile.value = userProfileMapper.mapToUiModel(defaultUserProfile)
                Timber.d("createInitialProfile: Updated _userProfile.value with default profile. Email: ${_userProfile.value?.email}")
                 _onboardingState.value = OnboardingState.Required // Set onboarding state
            }
            
            // _uiState.value = ProfileUiState.NeedsOnboarding // No longer used, handled by _onboardingState
            Timber.d("createInitialProfile: Set _onboardingState.value to Required for userId: $userId")

        } catch (e: Exception) {
            Timber.e(e, "Failed to create initial profile for userId: $userId. Error: ${e.message}")
            _uiState.value = ProfileUiState.Error("Failed to create profile: ${e.message}")
            _onboardingState.value = OnboardingState.Error("Failed to create profile")
        }
    }

    private fun checkOnboardingState(profile: UserProfile) {
        Timber.d("Checking onboarding state with profile data: examType=${profile.examType}, targetYear=${profile.targetYear}, optionalSubject=${profile.optionalSubject}")
        
        val needsOnboarding = profile.examType.isNullOrBlank() ||
                profile.targetYear == null || profile.targetYear!! <= 0 ||
                profile.optionalSubject.isNullOrBlank()

        Timber.d("checkOnboardingState - examType: ${profile.examType}, targetYear: ${profile.targetYear}")

        _onboardingState.value = if (needsOnboarding) {
            OnboardingState.Required
        } else {
            Timber.d("checkOnboardingState: Onboarding is complete - all required fields are present")
            Timber.i("Profile onboarding completed for user: ${profile.userId}, name: ${profile.name}")
            OnboardingState.Completed
        }
        Timber.d("Onboarding state updated to: ${_onboardingState.value}")
    }

    private fun loadStudyStats() {
        viewModelScope.launch {
            try {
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

                val currentProfile = profileRepository.getCurrentProfileDirectly() // Returns UserProfile?

                if (currentProfile != null) {
                    updateProfileWithStats(
                        currentProfile, // Pass UserProfile
                        totalStudyHours,
                        totalQuestions,
                        totalTests,
                        streakDays
                    )
                    
                    val result = authRepository.updateUserProfile(currentProfile) 
                    if (result.isSuccess) {
                        Timber.d("Profile successfully synced to Firebase after stats update")
                    } else {
                        Timber.e("Failed to sync profile after stats update: ${result.exceptionOrNull()?.message}")
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error loading stats")
            }
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            if (isRefreshing) return@launch
            val userId = currentUserId
            if (userId == null) {
                _uiState.value = ProfileUiState.Error("Cannot refresh: User not logged in")
                _onboardingState.value = OnboardingState.Error("User not logged in for refresh")
                return@launch
            }

            isRefreshing = true
            _uiState.value = ProfileUiState.Loading

            try {
                profileRepository.syncProfileFromFirestore(userId) 
                loadStudyStats() 
                _uiState.value = ProfileUiState.Success
            } catch (e: Exception) {
                Timber.e(e, "Error refreshing data")
                _uiState.value = ProfileUiState.Error("Failed to refresh data: ${e.message}")
            } finally {
                isRefreshing = false
            }
        }
    }

    private suspend fun updateProfileWithStats(
        profile: UserProfile, 
        hours: Int,
        questions: Int,
        tests: Int,
        streak: Int
    ) {
        try {
            if (profile.totalStudyHours != hours ||
                profile.questionsAttempted != questions ||
                profile.testsCompleted != tests ||
                profile.streakDays != streak) {
                
                val updatedProfile = profile.copy( 
                    totalStudyHours = hours,
                    questionsAttempted = questions,
                    testsCompleted = tests,
                    streakDays = streak,
                    lastActive = System.currentTimeMillis()
                )
                
                profileRepository.saveUserProfile(updatedProfile) 
            }
        } catch (e: Exception) {
            Timber.e(e, "Error updating profile stats")
        }
    }

    fun updateBasicProfile(name: String, photoUrl: String?) {
        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading
            val userId = currentUserId ?: run {
                _uiState.value = ProfileUiState.Error("User not logged in")
                return@launch
            }
            val authenticatedEmail = getAuthenticatedUserEmail() ?: run {
                _uiState.value = ProfileUiState.Error("Could not retrieve authenticated email.")
                return@launch
            }
            val currentDomainProfile = profileRepository.getCurrentProfileDirectly() ?: run {
                 _uiState.value = ProfileUiState.Error("Current profile data not available.")
                return@launch
            }

            val userProfileToUpdate = currentDomainProfile.copy(
                name = name,
                email = authenticatedEmail, 
                photoUrl = photoUrl,
                lastActive = System.currentTimeMillis()
            )

            Timber.d("Attempting to update profile for user ID: $userId with name: $name, email: $authenticatedEmail, photoUrl: $photoUrl")

            try {
                val result = authRepository.updateUserProfile(userProfileToUpdate)
                if (result.isSuccess) {
                    Timber.i("Profile update successful for user ID: $userId.")
                    _uiState.value = ProfileUiState.Success
                } else {
                    val errorMessage = result.exceptionOrNull()?.message ?: "Unknown error during profile update."
                    Timber.e("Profile update failed for user ID: $userId. Error: $errorMessage")
                    _uiState.value = ProfileUiState.Error("Failed to update profile: $errorMessage")
                }
            } catch (e: Exception) {
                Timber.e(e, "Exception during profile update for user ID: $userId. Error: ${e.localizedMessage}")
                _uiState.value = ProfileUiState.Error("An unexpected error occurred: ${e.localizedMessage}")
            }
        }
    }

    fun uploadProfileImage(imageUri: Uri) {
        val userId = currentUserId ?: return
        
        viewModelScope.launch {
            try {
                _uiState.value = ProfileUiState.Loading
                val storageRef = firebaseStorage.reference
                val profileImagesRef = storageRef.child("profile_images/$userId.jpg")
                
                val uploadTask = profileImagesRef.putFile(imageUri)
                uploadTask.addOnSuccessListener { 
                    profileImagesRef.downloadUrl.addOnSuccessListener { downloadUri ->
                        viewModelScope.launch {
                            updateBasicProfile(
                                _userProfile.value?.name ?: "",
                                downloadUri.toString()
                            )
                        }
                    }.addOnFailureListener { e ->
                         _uiState.value = ProfileUiState.Error("Failed to get download URL: ${e.message}")
                        Timber.e(e, "Failed to get download URL after image upload")
                    }
                }.addOnFailureListener { e ->
                    _uiState.value = ProfileUiState.Error("Failed to upload image: ${e.message}")
                    Timber.e(e, "Failed to upload profile image")
                }
            } catch (e: Exception) {
                _uiState.value = ProfileUiState.Error("Failed to upload image: ${e.message}")
                Timber.e(e, "Failed to upload profile image")
            }
        }
    }

    private suspend fun calculateTotalStudyHours(): Int {
        try {
            val totalMinutes = studyProgressRepository.getTotalStudyTime(0, System.currentTimeMillis()).first().getOrNull() ?: 0
            val totalHours = totalMinutes / 60
            Timber.d("Fetched total study hours: $totalHours")
            return totalHours
        } catch (e: Exception) {
            Timber.e(e, "Error calculating total study hours")
            return 0
        }
    }

    private suspend fun calculateTotalQuestions(): Int {
        try {
            val stats = practiceRepository.getPracticeStats()
            return when (stats) {
                is Resource.Success -> stats.data.questionsAttempted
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
                is Resource.Success -> stats.data.testsTaken
                else -> 0
            }
        } catch (e: Exception) {
            Timber.e(e, "Error calculating total tests")
            return 0
        }
    }

    private suspend fun calculateStreak(): Int {
        try {
            val streakData = studyProgressRepository.getCurrentStreak().first()
            return when (streakData) {
                is com.example.upscmate.data.model.Result.Success -> streakData.data
                else -> 0
            }
        } catch (e: Exception) {
            Timber.e(e, "Error calculating streak")
            return 0
        }
    }

    fun completeOnboarding(
        name: String, 
        photoUrl: String?, 
        examType: String,
        targetYear: Int?,
        attemptNumber: Int?,
        optionalSubject: String,
        preparationStage: String,
        dailyGoalMinutes: Int,
        weeklyGoalHours: Int
    ) {
        if (isRefreshing) {
            Timber.d("Already processing profile update, skipping concurrent onboarding request")
            return
        }

        viewModelScope.launch {
            isRefreshing = true 
            _uiState.value = ProfileUiState.Loading

            val userId = currentUserId ?: run {
                _uiState.value = ProfileUiState.Error("User not logged in")
                _onboardingState.value = OnboardingState.Error("User not logged in")
                isRefreshing = false
                return@launch
            }

            Timber.d("Starting onboarding completion for user ID: $userId with examType: $examType")

            if (examType.isBlank() || (targetYear ?: 0) <= 0 || optionalSubject.isBlank()) {
                if (!(examType.isBlank() && (targetYear ?: 0) <= 0 && optionalSubject.isBlank())) {
                    Timber.w("Onboarding validation failed for user ID: $userId")
                    _uiState.value = ProfileUiState.Error("Please fill in all required fields: Exam Type, Target Year, and Optional Subject.")
                    isRefreshing = false 
                    return@launch
                }
                Timber.w("Onboarding validation - all primary fields blank. Proceeding.")
            }

            val authenticatedEmail = getAuthenticatedUserEmail() ?: run {
                _uiState.value = ProfileUiState.Error("Could not retrieve authenticated email.")
                isRefreshing = false
                return@launch
            }
            
            val currentDomainProfile = withContext(Dispatchers.IO) {
                profileRepository.getCurrentProfileDirectly() 
            } ?: run {
                _uiState.value = ProfileUiState.Error("Profile not found. Cannot complete onboarding.")
                _onboardingState.value = OnboardingState.Error("Profile not found for onboarding")
                Timber.e("completeOnboarding: Profile not found for user ID: $userId.")
                isRefreshing = false
                return@launch
            }
            
            val updatedUserProfile = currentDomainProfile.copy(
                name = name,
                photoUrl = photoUrl,
                email = authenticatedEmail, 
                examType = examType,
                targetYear = targetYear,
                attemptNumber = attemptNumber,
                optionalSubject = optionalSubject,
                preparationStage = preparationStage,
                dailyGoalMinutes = if (dailyGoalMinutes <= 0 && currentDomainProfile.dailyGoalMinutes > 0) currentDomainProfile.dailyGoalMinutes else dailyGoalMinutes,
                weeklyGoalHours = if (weeklyGoalHours <= 0 && currentDomainProfile.weeklyGoalHours > 0) currentDomainProfile.weeklyGoalHours else weeklyGoalHours,
                lastActive = System.currentTimeMillis()
            )

            Timber.d("Attempting to save onboarding data for user ID: $userId. Profile: $updatedUserProfile")

            var retryCount = 0
            val maxRetries = 3
            var result: Result<UserProfile>? = null

            while (retryCount < maxRetries && (result == null || result.isFailure)) {
                try {
                    result = authRepository.updateUserProfile(updatedUserProfile)
                    if (result.isSuccess) {
                        Timber.i("Onboarding data saved successfully for user ID: $userId on attempt ${retryCount + 1}.")
                        _onboardingState.value = OnboardingState.Completed
                        _uiState.value = ProfileUiState.Success
                        break
                    } else {
                        val errorMsg = result.exceptionOrNull()?.message ?: "Unknown error."
                        Timber.e("Failed to save onboarding data for user ID: $userId on attempt ${retryCount + 1}. Error: $errorMsg")
                        retryCount++
                        if (retryCount < maxRetries) delay(1000L * retryCount) 
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Exception during onboarding data save for user ID: $userId on attempt ${retryCount + 1}. Error: ${e.localizedMessage}")
                    retryCount++
                    if (retryCount < maxRetries) delay(1000L * retryCount)
                    else result = Result.failure(e) 
                }
            }

            if (result?.isSuccess != true) {
                val finalErrorMsg = result?.exceptionOrNull()?.message ?: "Failed after $maxRetries attempts."
                Timber.e("Failed to complete onboarding for user ID: $userId. Final error: $finalErrorMsg")
                _uiState.value = ProfileUiState.Error("Failed to save profile: $finalErrorMsg")
                 _onboardingState.value = OnboardingState.Error("Failed to save profile after retries")
            }
            
            isRefreshing = false 
        }
    }

    fun getAuthenticatedUserEmail(): String? {
        val currentProfile = _userProfile.value
        if (currentProfile != null && currentProfile.email.isNotBlank() &&
            !currentProfile.email.equals("default@upscmate.app", ignoreCase = true) &&
            !currentProfile.email.equals("user@example.com", ignoreCase = true) 
        ) {
            return currentProfile.email
        }
        return try {
            com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.email
        } catch (e: Exception) {
            Timber.e(e, "Error getting Firebase Auth user email directly")
            null
        }
    }
}

// Data class for study stats, used by ProfileViewModel and potentially StudyStatsViewModel
data class StudyStats(
    val studyHours: Int = 0, // Ensure default values are here
    val questionsAnswered: Int = 0,
    val testsCompleted: Int = 0,
    val streakDays: Int = 0,
    val dailyStudyGoal: Long? = null, 
    val questionsGoal: Int? = null,
    val testsGoal: Int? = null,
    val lastUpdated: Long = 0L
)

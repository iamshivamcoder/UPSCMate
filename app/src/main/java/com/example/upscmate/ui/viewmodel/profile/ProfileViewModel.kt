package com.example.upscmate.ui.viewmodel.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.practice.PracticeRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.data.repository.study.StudyProgressRepository
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.domain.model.profile.UserProfile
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
import kotlinx.coroutines.CancellationException

sealed class OnboardingState {
    object Initial : OnboardingState()
    object Required : OnboardingState()
    object Completed : OnboardingState()
    data class Error(val message: String) : OnboardingState()
}

sealed class ProfileUiState {
    object Loading : ProfileUiState()
    object Success : ProfileUiState()
    object NeedsOnboarding : ProfileUiState()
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

    private val _onboardingState = MutableStateFlow<OnboardingState>(OnboardingState.Initial)
    val onboardingState: StateFlow<OnboardingState> = _onboardingState.asStateFlow()

    private val _studyStats = MutableStateFlow(StudyStats(studyHours = 0, questionsAnswered = 0, testsCompleted = 0, streakDays = 0))
    val studyStats: StateFlow<StudyStats> = _studyStats.asStateFlow()

    @Volatile
    private var isRefreshing: Boolean = false

    private val currentUserId: String?
        get() = authRepository.getCurrentUserId()

    init {
        viewModelScope.launch {
            val userId = currentUserId
            if (userId == null) {
                _uiState.value = ProfileUiState.Error("User not logged in")
                _onboardingState.value = OnboardingState.Error("User not logged in")
                Timber.w("User not logged in when initializing ProfileViewModel")
                return@launch
            }

            _uiState.value = ProfileUiState.Loading

            val cachedProfile = profileRepository.getCurrentProfileDirectly()
            if (cachedProfile != null) {
                Timber.d("ProfileViewModel: Found cached profile. Displaying immediately.")
                val uiProfile = userProfileMapper.mapToUiModel(cachedProfile)
                val authEmail = getAuthenticatedUserEmail()
                _userProfile.value = uiProfile.copy(email = authEmail ?: uiProfile.email)
                checkOnboardingState(cachedProfile)
                _uiState.value = ProfileUiState.Success
                loadStudyStats()
            }

            Timber.d("ProfileViewModel: Initiating Firestore sync for user $userId")
            try {
                val syncedProfile = profileRepository.syncProfileFromFirestore(userId)
                if (syncedProfile != null) {
                    Timber.d("ProfileViewModel: Profile synced from Firestore. Name: ${syncedProfile.displayName}")
                    val uiProfile = userProfileMapper.mapToUiModel(syncedProfile)
                    val authEmail = getAuthenticatedUserEmail()
                    _userProfile.value = uiProfile.copy(email = authEmail ?: uiProfile.email)
                    checkOnboardingState(syncedProfile)
                    _uiState.value = ProfileUiState.Success
                    loadStudyStats()
                } else if (cachedProfile == null) {
                    Timber.d("ProfileViewModel: No profile from Firestore and no cache. Creating initial profile for $userId")
                    createInitialProfile(userId)
                }
            } catch (e: Exception) {
                Timber.e(e, "Error syncing profile from Firestore: ${e.message}")
                if (cachedProfile == null) {
                    _uiState.value = ProfileUiState.Error("Error loading profile: ${e.message}")
                    _onboardingState.value = OnboardingState.Error("Error loading profile")
                }
            }

            if (_userProfile.value == null && cachedProfile == null) {
                 Timber.d("ProfileViewModel: No cached or synced profile. Collecting from repository flow.")
                 profileRepository.getUserProfile()
                     .flowOn(Dispatchers.IO)
                     .catch { e ->
                         Timber.e(e, "Error collecting profile from flow: ${e.message}")
                         _uiState.value = ProfileUiState.Error("Error loading profile: ${e.message}")
                         _onboardingState.value = OnboardingState.Error("Error loading profile")
                     }
                     .collect { profile ->
                         if (profile == null) {
                             if(currentUserId != null) {
                                Timber.d("ProfileViewModel: Still no profile in DB for userId: $userId. Creating initial profile from flow collect.")
                                createInitialProfile(userId)
                             } else {
                                _uiState.value = ProfileUiState.Error("User became logged out during profile collection")
                                _onboardingState.value = OnboardingState.Error("User logged out")
                                Timber.w("User logged out during profile collection.")
                             }
                         } else {
                             Timber.d("ProfileViewModel: Profile found/updated via flow for userId: $userId. Name: ${profile.displayName}")
                             val uiProfile = userProfileMapper.mapToUiModel(profile)
                             val authEmail = getAuthenticatedUserEmail()
                             _userProfile.value = uiProfile.copy(email = authEmail ?: uiProfile.email)
                             checkOnboardingState(profile)
                             _uiState.value = ProfileUiState.Success
                             loadStudyStats()
                         }
                     }
            }
        }
    }

    private suspend fun createInitialProfile(userId: String) {
        try {
            Timber.d("createInitialProfile called for userId: $userId")
            val userDomainProfileFromAuth = authRepository.currentUserFlow.firstOrNull()

            if (userDomainProfileFromAuth != null) {
                Timber.d("createInitialProfile: User domain profile found from authRepository. Name: ${userDomainProfileFromAuth.displayName}")
                profileRepository.saveUserProfile(userDomainProfileFromAuth)

                val authenticatedEmail = getAuthenticatedUserEmail()
                val uiProfile = userProfileMapper.mapToUiModel(userDomainProfileFromAuth).copy(
                    email = authenticatedEmail ?: userDomainProfileFromAuth.email
                )
                _userProfile.value = uiProfile
                _onboardingState.value = OnboardingState.Required
                Timber.d("createInitialProfile: Updated _userProfile.value with fetched domain profile. Email: ${uiProfile.email}, Onboarding: Required")
            } else {
                Timber.w("createInitialProfile: User domain profile NOT found from authRepository. Creating default local profile.")
                val defaultUserProfile = UserProfile(
                    userId = userId,
                    displayName = "User", // Changed from name
                    email = getAuthenticatedUserEmail() ?: "user@example.com",
                    photoUrl = null,
                    createdAt = System.currentTimeMillis(), // Changed from joinDate
                    lastLogin = System.currentTimeMillis() // Changed from lastActive
                )
                profileRepository.saveUserProfile(defaultUserProfile)
                _userProfile.value = userProfileMapper.mapToUiModel(defaultUserProfile)
                _onboardingState.value = OnboardingState.Required
                Timber.d("createInitialProfile: Updated _userProfile.value with default profile. Email: ${_userProfile.value?.email}, Onboarding: Required")
            }
             _uiState.value = ProfileUiState.Success
        } catch (e: Exception) {
            Timber.e(e, "Failed to create initial profile for userId: $userId. Error: ${e.message}")
            _uiState.value = ProfileUiState.Error("Failed to create profile: ${e.message}")
            _onboardingState.value = OnboardingState.Error("Failed to create profile")
        }
    }

    private fun checkOnboardingState(profile: UserProfile) {
        Timber.d("Checking onboarding state with profile data: examType=${profile.examType}, targetYear=${profile.targetYear}, optionalSubject=${profile.optionalSubject}")
        
        val needsOnboarding = profile.examType.isNullOrBlank() ||
                profile.targetYear == null || profile.targetYear ?: 0 <= 0 || 
                profile.optionalSubject.isNullOrBlank()

        Timber.d("checkOnboardingState - examType: ${profile.examType}, targetYear: ${profile.targetYear}, needsOnboarding: $needsOnboarding")

        _onboardingState.value = if (needsOnboarding) {
            OnboardingState.Required
        } else {
            Timber.d("checkOnboardingState: Onboarding is complete - all required fields are present for user: ${profile.userId}")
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

                val currentProfile = profileRepository.getCurrentProfileDirectly() 

                if (currentProfile != null) {
                    updateProfileWithStats(
                        currentProfile, 
                        totalStudyHours,
                        totalQuestions,
                        totalTests,
                        streakDays
                    )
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
            Timber.d("refreshData called for user $userId")

            try {
                val syncedProfile = profileRepository.syncProfileFromFirestore(userId)
                if (syncedProfile != null) {
                    Timber.d("refreshData: Profile synced from Firestore. Name: ${syncedProfile.displayName}")
                    val uiProfile = userProfileMapper.mapToUiModel(syncedProfile)
                    val authEmail = getAuthenticatedUserEmail()
                    _userProfile.value = uiProfile.copy(email = authEmail ?: uiProfile.email)
                    checkOnboardingState(syncedProfile)
                    loadStudyStats()
                    _uiState.value = ProfileUiState.Success
                } else {
                    Timber.w("refreshData: syncProfileFromFirestore returned null for user $userId. May fallback to local cache if available.")
                    if (_userProfile.value == null) {
                         _uiState.value = ProfileUiState.Error("Failed to refresh profile. No data available.")
                         _onboardingState.value = OnboardingState.Error("Failed to refresh profile")
                    } else {
                        _uiState.value = ProfileUiState.Success
                    }
                }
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
                    lastLogin = System.currentTimeMillis() // Changed from lastActive
                )
                
                profileRepository.saveUserProfile(updatedProfile)
                 val syncToFirestoreResult = authRepository.updateUserProfile(updatedProfile)
                 if (syncToFirestoreResult.isSuccess) {
                    Timber.d("Profile with updated stats successfully synced to Firestore.")
                 } else {
                    Timber.e(syncToFirestoreResult.exceptionOrNull(), "Failed to sync profile with updated stats to Firestore.")
                 }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error updating profile stats")
        }
    }

    fun updateBasicProfile(
        displayName: String, // Changed from name
        photoUrl: String?,
        examType: String?,
        targetYear: Int?,
        attemptNumber: Int?,
        preparationStage: String?
    ) {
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
                displayName = displayName.ifBlank { currentDomainProfile.displayName }, // Changed from name
                email = authenticatedEmail, 
                photoUrl = photoUrl ?: currentDomainProfile.photoUrl,
                examType = examType?.ifBlank { currentDomainProfile.examType } ?: currentDomainProfile.examType,
                targetYear = if (targetYear != null && targetYear > 0) targetYear else currentDomainProfile.targetYear,
                attemptNumber = if (attemptNumber != null && attemptNumber > 0) attemptNumber else currentDomainProfile.attemptNumber,
                preparationStage = preparationStage?.ifBlank { currentDomainProfile.preparationStage } ?: currentDomainProfile.preparationStage,
                lastLogin = System.currentTimeMillis() // Changed from lastActive
            )

            Timber.d("Attempting to update profile for user ID: $userId with profile: $userProfileToUpdate")

            try {
                val result = authRepository.updateUserProfile(userProfileToUpdate)
                if (result.isSuccess) {
                    Timber.i("Profile update successful for user ID: $userId.")
                    val updatedProfile = result.getOrNull() ?: userProfileToUpdate
                    val uiProfile = userProfileMapper.mapToUiModel(updatedProfile)
                    _userProfile.value = uiProfile
                    checkOnboardingState(updatedProfile)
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
                            val currentProfile = _userProfile.value
                            updateBasicProfile(
                                displayName = currentProfile?.displayName ?: currentUserId ?: "User", // Changed from name
                                photoUrl = downloadUri.toString(),
                                examType = currentProfile?.examType,
                                targetYear = currentProfile?.targetYear,
                                attemptNumber = currentProfile?.attemptNumber,
                                preparationStage = currentProfile?.preparationStage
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
            val joinDate = _userProfile.value?.createdAt ?: 0L // Changed from joinDate
            val totalMinutes: Long =
                studyProgressRepository.getTotalStudyTime(joinDate, System.currentTimeMillis()).first()
                    .getOrNull()?.toLong() ?: 0L
            val totalHours = (totalMinutes / 60L).toInt()
            Timber.d("Fetched total study hours: $totalHours")
            return totalHours
        } catch (e: Exception) {
            Timber.e(e, "Error calculating total study hours")
            return 0
        }
    }

    private suspend fun calculateTotalQuestions(): Int {
        // ... (no changes needed here as it uses PracticeRepository)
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
        // ... (no changes needed here as it uses PracticeRepository)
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
        displayName: String, // Changed from name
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
            _uiState.value = ProfileUiState.Loading
            isRefreshing = true 
            
            val userId = currentUserId ?: run {
                _uiState.value = ProfileUiState.Error("User not logged in")
                _onboardingState.value = OnboardingState.Error("User not logged in")
                isRefreshing = false
                return@launch
            }

            Timber.d("Starting onboarding completion for user ID: $userId with examType: $examType")

            if (examType.isBlank() || (targetYear ?: 0) <= 0 || optionalSubject.isBlank()) {
                if (!(examType.isBlank() && (targetYear ?: 0) <= 0 && optionalSubject.isBlank())) {
                    Timber.w("Onboarding validation: Some required fields are blank for user ID: $userId. Proceeding with provided data.")
                } else {
                     Timber.w("Onboarding validation: All primary fields are blank for user ID: $userId. This might not be intended.")
                }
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
                displayName = displayName.ifBlank { currentDomainProfile.displayName }, // Changed from name
                photoUrl = photoUrl ?: currentDomainProfile.photoUrl,
                email = authenticatedEmail, 
                examType = examType.ifBlank { currentDomainProfile.examType },
                targetYear = if ((targetYear ?: 0) <= 0) currentDomainProfile.targetYear else targetYear,
                attemptNumber = attemptNumber ?: currentDomainProfile.attemptNumber,
                optionalSubject = optionalSubject.ifBlank { currentDomainProfile.optionalSubject },
                preparationStage = preparationStage.ifBlank { currentDomainProfile.preparationStage },
                dailyGoalMinutes = if (dailyGoalMinutes > 0) dailyGoalMinutes else currentDomainProfile.dailyGoalMinutes,
                weeklyGoalHours = if (weeklyGoalHours > 0) weeklyGoalHours else currentDomainProfile.weeklyGoalHours,
                lastLogin = System.currentTimeMillis() // Changed from lastActive
            )

            Timber.d("Attempting to save onboarding data for user ID: $userId. Profile: $updatedUserProfile")

            var finalResultAsCustom: com.example.upscmate.data.model.Result<UserProfile>? = null
            var retryCount = 0
            val maxRetries = 3

            try {
                while (retryCount < maxRetries) {
                    val attemptResultAsKotlin: kotlin.Result<UserProfile> // Explicitly Kotlin Result
                    try {
                        Timber.d("Calling authRepository.updateUserProfile - Attempt: ${retryCount + 1}")
                        attemptResultAsKotlin = authRepository.updateUserProfile(updatedUserProfile)
                        
                        if (attemptResultAsKotlin.isSuccess) {
                            Timber.i("Onboarding data saved successfully via authRepository for user ID: $userId on attempt ${retryCount + 1}.")
                            val userProfileData = attemptResultAsKotlin.getOrNull()
                            if (userProfileData != null) {
                                finalResultAsCustom = com.example.upscmate.data.model.Result.Success(userProfileData)
                            } else {
                                // This case should ideally not happen if isSuccess is true and result is UserProfile
                                Timber.e("authRepository.updateUserProfile returned success but data is null for user ID: $userId")
                                finalResultAsCustom = com.example.upscmate.data.model.Result.Error(Exception("Profile update succeeded but returned no data."))
                            }
                            break
                        } else {
                            val exception = attemptResultAsKotlin.exceptionOrNull() ?: Exception("Unknown error.")
                            val errorMsg = exception.message ?: "Unknown error."
                            Timber.e("Failed to save onboarding data via authRepository for user ID: $userId on attempt ${retryCount + 1}. Error: $errorMsg")
                            finalResultAsCustom = com.example.upscmate.data.model.Result.Error(exception as Exception)
                            if (exception is CancellationException) {
                                Timber.w("Attempt ${retryCount + 1} was cancelled. Breaking retry loop.")
                                break
                            }
                        }
                    } catch (e: CancellationException) {
                        Timber.w(e, "Coroutine cancelled during authRepository.updateUserProfile call for user ID: $userId on attempt ${retryCount + 1}.")
                        finalResultAsCustom = com.example.upscmate.data.model.Result.Error(e)
                        break
                    } catch (e: Exception) {
                        Timber.e(e, "Exception during authRepository.updateUserProfile call for user ID: $userId on attempt ${retryCount + 1}. Error: ${e.localizedMessage}")
                        finalResultAsCustom = com.example.upscmate.data.model.Result.Error(e)
                    }

                    retryCount++
                    if (finalResultAsCustom is com.example.upscmate.data.model.Result.Success) break

                    if (retryCount < maxRetries) {
                         Timber.d("Delaying before next retry attempt: $retryCount")
                         delay(1000L * retryCount)
                    }
                }

                if (finalResultAsCustom is com.example.upscmate.data.model.Result.Success) {
                    Timber.i("Onboarding process fully successful for user ID: $userId.")
                    val successfullyUpdatedProfile = finalResultAsCustom.data // Already UserProfile
                    
                    val uiProfile = userProfileMapper.mapToUiModel(successfullyUpdatedProfile)
                    _userProfile.value = uiProfile

                    checkOnboardingState(successfullyUpdatedProfile)
                    _uiState.value = ProfileUiState.Success
                } else {
                    val errorForLog = (finalResultAsCustom as? com.example.upscmate.data.model.Result.Error)?.exception?.message ?: "Failed after $maxRetries attempts or due to unhandled error."
                    Timber.e("Failed to complete onboarding for user ID: $userId. Final error: $errorForLog")
                    _uiState.value = ProfileUiState.Error("Failed to save profile: ${(finalResultAsCustom as? com.example.upscmate.data.model.Result.Error)?.exception?.message ?: "Max retries reached."}")
                    
                    val onboardingErrorMessage = (finalResultAsCustom as? com.example.upscmate.data.model.Result.Error)?.exception?.message ?: "Failed after retries."
                    _onboardingState.value = OnboardingState.Error("Failed to save profile: $onboardingErrorMessage")
                }
            } finally {
                 isRefreshing = false 
                 Timber.d("Exiting completeOnboarding for user ID: $userId. isRefreshing set to false. Final Success State: ${(finalResultAsCustom is com.example.upscmate.data.model.Result.Success)}")
            }
        }
    }

    fun getAuthenticatedUserEmail(): String? {
        val currentProfile = _userProfile.value
        if (currentProfile != null && currentProfile.email?.isNotBlank() == true &&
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

data class StudyStats(
    val studyHours: Int = 0,
    val questionsAnswered: Int = 0,
    val testsCompleted: Int = 0,
    val streakDays: Int = 0,
    val dailyStudyGoal: Long? = null, 
    val questionsGoal: Int? = null,
    val testsGoal: Int? = null,
    val lastUpdated: Long = 0L
)

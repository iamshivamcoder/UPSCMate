package com.example.upscmate.ui.viewmodel.profile

// import com.example.upscmate.data.database.entity.profile.UserProfileEntity // No longer primary type for profiles here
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
            val userId = currentUserId
            if (userId == null) {
                _uiState.value = ProfileUiState.Error("User not logged in")
                _onboardingState.value = OnboardingState.Error("User not logged in")
                Timber.w("User not logged in when initializing ProfileViewModel")
                return@launch
            }

            _uiState.value = ProfileUiState.Loading

            // Attempt to load and display cached profile first for faster UI response
            val cachedProfile = profileRepository.getCurrentProfileDirectly()
            if (cachedProfile != null) {
                Timber.d("ProfileViewModel: Found cached profile. Displaying immediately.")
                val uiProfile = userProfileMapper.mapToUiModel(cachedProfile)
                val authEmail = getAuthenticatedUserEmail()
                _userProfile.value = uiProfile.copy(email = authEmail ?: uiProfile.email)
                checkOnboardingState(cachedProfile)
                _uiState.value = ProfileUiState.Success
                loadStudyStats() // Load stats based on cached profile
            }

            // Regardless of cache, try to sync from Firestore and update
            Timber.d("ProfileViewModel: Initiating Firestore sync for user $userId")
            try {
                val syncedProfile = profileRepository.syncProfileFromFirestore(userId)
                if (syncedProfile != null) {
                    Timber.d("ProfileViewModel: Profile synced from Firestore. Name: ${syncedProfile.name}")
                    val uiProfile = userProfileMapper.mapToUiModel(syncedProfile)
                    val authEmail = getAuthenticatedUserEmail()
                    _userProfile.value = uiProfile.copy(email = authEmail ?: uiProfile.email)
                    checkOnboardingState(syncedProfile)
                    _uiState.value = ProfileUiState.Success // Ensure UI state reflects success
                    loadStudyStats() // Reload stats with potentially newer profile data
                } else if (cachedProfile == null) {
                    // Only create initial if sync also fails and there was no cache
                    Timber.d("ProfileViewModel: No profile from Firestore and no cache. Creating initial profile for $userId")
                    createInitialProfile(userId)
                }
            } catch (e: Exception) {
                Timber.e(e, "Error syncing profile from Firestore: ${e.message}")
                if (cachedProfile == null) { // Only show error if there's nothing to display
                    _uiState.value = ProfileUiState.Error("Error loading profile: ${e.message}")
                    _onboardingState.value = OnboardingState.Error("Error loading profile")
                }
            }

            // Fallback: If after sync and cache check, _userProfile is still null,
            // try collecting from the repository flow as a last resort.
            // This handles cases where sync might fail but local DB might have been populated by other means.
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
                             if(currentUserId != null) { // Check again, in case of race condition with logout
                                Timber.d("ProfileViewModel: Still no profile in DB for userId: $userId. Creating initial profile from flow collect.")
                                createInitialProfile(userId)
                             } else {
                                _uiState.value = ProfileUiState.Error("User became logged out during profile collection")
                                _onboardingState.value = OnboardingState.Error("User logged out")
                                Timber.w("User logged out during profile collection.")
                             }
                         } else {
                             Timber.d("ProfileViewModel: Profile found/updated via flow for userId: $userId. Name: ${profile.name}")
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
            // Attempt to get user details from Auth repository (e.g., Firebase Auth)
            val userDomainProfileFromAuth = authRepository.currentUserFlow.firstOrNull()

            if (userDomainProfileFromAuth != null) {
                Timber.d("createInitialProfile: User domain profile found from authRepository. Name: ${userDomainProfileFromAuth.name}")
                // Save this initial profile (potentially fetched from Firebase Auth) to local DB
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
                    name = "User",
                    email = getAuthenticatedUserEmail() ?: "user@example.com", // Use authenticated email if available
                    photoUrl = null,
                    joinDate = System.currentTimeMillis(),
                    lastActive = System.currentTimeMillis()
                    // Initialize other essential fields with defaults if necessary
                )
                profileRepository.saveUserProfile(defaultUserProfile)
                _userProfile.value = userProfileMapper.mapToUiModel(defaultUserProfile)
                _onboardingState.value = OnboardingState.Required
                Timber.d("createInitialProfile: Updated _userProfile.value with default profile. Email: ${_userProfile.value?.email}, Onboarding: Required")
            }
             _uiState.value = ProfileUiState.Success // Profile (initial) is now available
        } catch (e: Exception) {
            Timber.e(e, "Failed to create initial profile for userId: $userId. Error: ${e.message}")
            _uiState.value = ProfileUiState.Error("Failed to create profile: ${e.message}")
            _onboardingState.value = OnboardingState.Error("Failed to create profile")
        }
    }

    private fun checkOnboardingState(profile: UserProfile) {
        Timber.d("Checking onboarding state with profile data: examType=${profile.examType}, targetYear=${profile.targetYear}, optionalSubject=${profile.optionalSubject}")
        
        val needsOnboarding = profile.examType.isNullOrBlank() ||
                profile.targetYear == null || profile.targetYear!! <= 0 || // Ensure targetYear is not null before checking value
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
                    
                    // Consider if syncing to Firebase Auth (not Firestore user profile doc) is still needed here
                    // authRepository.updateUserProfile(currentProfile) 
                    // This was likely intended to sync the UserProfile object to your Firestore 'users' collection,
                    // which should be handled by saveUserProfile in profileRepository after stats update.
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
                    Timber.d("refreshData: Profile synced from Firestore. Name: ${syncedProfile.name}")
                    val uiProfile = userProfileMapper.mapToUiModel(syncedProfile)
                    val authEmail = getAuthenticatedUserEmail()
                    _userProfile.value = uiProfile.copy(email = authEmail ?: uiProfile.email)
                    checkOnboardingState(syncedProfile)
                    loadStudyStats() // Reload stats with the latest profile
                    _uiState.value = ProfileUiState.Success
                } else {
                    Timber.w("refreshData: syncProfileFromFirestore returned null for user $userId. May fallback to local cache if available.")
                    // If sync fails, the existing _userProfile (from cache or previous successful sync) will remain.
                    // If _userProfile is null, it indicates a more persistent issue.
                    if (_userProfile.value == null) {
                         _uiState.value = ProfileUiState.Error("Failed to refresh profile. No data available.")
                         _onboardingState.value = OnboardingState.Error("Failed to refresh profile")
                    } else {
                        // Still show success if there's some data, even if sync failed this time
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
                    lastActive = System.currentTimeMillis()
                )
                
                profileRepository.saveUserProfile(updatedProfile) // This saves to local Room
                // Now, also sync this updated profile to Firestore
                // This assumes saveUserProfile in FirebaseProfileRepository also pushes to Firestore,
                // or we need a specific method like profileRepository.syncProfileToFirestore(updatedProfile)
                 val syncToFirestoreResult = authRepository.updateUserProfile(updatedProfile) // This updates Firebase Auth user profile AND Firestore user document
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
        name: String,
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
                name = name.ifBlank { currentDomainProfile.name }, // Keep existing name if new one is blank
                email = authenticatedEmail, 
                photoUrl = photoUrl ?: currentDomainProfile.photoUrl, // Keep existing photoUrl if new one is null
                examType = examType?.ifBlank { currentDomainProfile.examType } ?: currentDomainProfile.examType,
                targetYear = if (targetYear != null && targetYear > 0) targetYear else currentDomainProfile.targetYear,
                attemptNumber = if (attemptNumber != null && attemptNumber > 0) attemptNumber else currentDomainProfile.attemptNumber,
                preparationStage = preparationStage?.ifBlank { currentDomainProfile.preparationStage } ?: currentDomainProfile.preparationStage,
                lastActive = System.currentTimeMillis()
            )

            Timber.d("Attempting to update profile for user ID: $userId with profile: $userProfileToUpdate")

            try {
                // This updates Firebase Auth display name/photo AND the Firestore user document
                val result = authRepository.updateUserProfile(userProfileToUpdate)
                if (result.isSuccess) {
                    Timber.i("Profile update successful for user ID: $userId.")
                    // Refresh local state from the source of truth (repository which should now have the synced data)
                    // Also, re-check onboarding state as it might have changed
                    refreshData() // This will pull the latest from Firestore via syncProfileFromFirestore and then check onboarding state
                    // _uiState.value = ProfileUiState.Success // refreshData will set this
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
                             // Fetch current values for other fields before calling updateBasicProfile
                            val currentProfile = _userProfile.value
                            updateBasicProfile(
                                name = currentProfile?.name ?: currentUserId ?: "User",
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
            // Assuming 0 is a valid userId for non-user-specific total time, or adapt if needed
            val totalMinutes: Long =
                studyProgressRepository.getTotalStudyTime(0, System.currentTimeMillis()).first()
                    .getOrNull()?.toLong() ?: 0L
            val totalHours = (totalMinutes / 60L).toInt() // Convert Long to Int, ensure Long division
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
            _uiState.value = ProfileUiState.Loading // Set loading state at the beginning
            isRefreshing = true 
            
            val userId = currentUserId ?: run {
                _uiState.value = ProfileUiState.Error("User not logged in")
                _onboardingState.value = OnboardingState.Error("User not logged in")
                isRefreshing = false
                return@launch
            }

            Timber.d("Starting onboarding completion for user ID: $userId with examType: $examType")

            // Validation (optional, as per original logic, it proceeds anyway)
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
                name = name.ifBlank { currentDomainProfile.name },
                photoUrl = photoUrl ?: currentDomainProfile.photoUrl,
                email = authenticatedEmail, 
                examType = examType.ifBlank { currentDomainProfile.examType },
                targetYear = if ((targetYear ?: 0) <= 0) currentDomainProfile.targetYear else targetYear,
                attemptNumber = attemptNumber ?: currentDomainProfile.attemptNumber,
                optionalSubject = optionalSubject.ifBlank { currentDomainProfile.optionalSubject },
                preparationStage = preparationStage.ifBlank { currentDomainProfile.preparationStage },
                dailyGoalMinutes = if (dailyGoalMinutes <= 0 && (currentDomainProfile.dailyGoalMinutes ?: 0) > 0) currentDomainProfile.dailyGoalMinutes else dailyGoalMinutes,
                weeklyGoalHours = if (weeklyGoalHours <= 0 && (currentDomainProfile.weeklyGoalHours ?: 0) > 0) currentDomainProfile.weeklyGoalHours else weeklyGoalHours,
                lastActive = System.currentTimeMillis()
            )

            Timber.d("Attempting to save onboarding data for user ID: $userId. Profile: $updatedUserProfile")

            var overallSuccess = false
            var finalResult: Result<UserProfile>? = null
            var retryCount = 0
            val maxRetries = 3

            try { // Outer try to ensure isRefreshing is reset in finally
                while (retryCount < maxRetries) {
                    var attemptResult: Result<UserProfile>? = null
                    try {
                        Timber.d("Calling authRepository.updateUserProfile - Attempt: ${retryCount + 1}")
                        attemptResult = authRepository.updateUserProfile(updatedUserProfile)
                        
                        if (attemptResult.isSuccess) {
                            Timber.i("Onboarding data saved successfully via authRepository for user ID: $userId on attempt ${retryCount + 1}.")
                            finalResult = attemptResult
                            overallSuccess = true
                            break // Exit retry loop on success
                        } else {
                            val errorMsg = attemptResult.exceptionOrNull()?.message ?: "Unknown error."
                            Timber.e("Failed to save onboarding data via authRepository for user ID: $userId on attempt ${retryCount + 1}. Error: $errorMsg")
                            finalResult = attemptResult // Store last failure
                            if (attemptResult.exceptionOrNull() is kotlinx.coroutines.CancellationException) {
                                Timber.w("Attempt ${retryCount + 1} was cancelled. Breaking retry loop.")
                                break // Don't retry on cancellation
                            }
                        }
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        Timber.w(e, "Coroutine cancelled during authRepository.updateUserProfile call for user ID: $userId on attempt ${retryCount + 1}.")
                        finalResult = Result.failure(e)
                        break // Don't retry on cancellation
                    } catch (e: Exception) {
                        Timber.e(e, "Exception during authRepository.updateUserProfile call for user ID: $userId on attempt ${retryCount + 1}. Error: ${e.localizedMessage}")
                        finalResult = Result.failure(e)
                        // Continue to retry for other exceptions
                    }

                    retryCount++
                    if (overallSuccess) break // Should have already broken if success

                    if (retryCount < maxRetries) {
                         Timber.d("Delaying before next retry attempt: $retryCount")
                         delay(1000L * retryCount)
                    }
                }

                // After the loop, check the overallSuccess flag
                if (overallSuccess && finalResult != null && finalResult.isSuccess) {
                    Timber.i("Onboarding process fully successful for user ID: $userId.")
                    // NOW, after confirmed success, update states that trigger navigation
                    // Use the profile from the successful result if available, otherwise the one we tried to save
                    checkOnboardingState(finalResult.getOrNull() ?: updatedUserProfile) 
                    _uiState.value = ProfileUiState.Success
                } else {
                    val errorForLog = finalResult?.exceptionOrNull()?.message ?: "Failed after $maxRetries attempts or due to unhandled error."
                    Timber.e("Failed to complete onboarding for user ID: $userId. Final error: $errorForLog")
                    _uiState.value = ProfileUiState.Error("Failed to save profile: ${finalResult?.exceptionOrNull()?.message ?: "Max retries reached."}")
                    
                    val onboardingErrorMessage = finalResult?.exceptionOrNull()?.message ?: "Failed after retries."
                    _onboardingState.value = OnboardingState.Error("Failed to save profile: $onboardingErrorMessage")
                }
            } finally {
                 isRefreshing = false 
                 Timber.d("Exiting completeOnboarding for user ID: $userId. isRefreshing set to false. Final Success State: $overallSuccess")
            }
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

package com.example.upscmate.ui.viewmodel.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.entity.profile.UserProfileEntity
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

/**
 * UI state for profile screen
 */
sealed class ProfileUiState {
    object Loading : ProfileUiState()
    object Success : ProfileUiState()
    object NeedsOnboarding : ProfileUiState()
    data class Error(val message: String) : ProfileUiState()
}

/**
 * Core ViewModel for profile management
 */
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

    private val _onboardingState = MutableStateFlow<OnboardingState>(OnboardingState.NotStarted)
    val onboardingState: StateFlow<OnboardingState> = _onboardingState.asStateFlow()

    private val _studyStats = MutableStateFlow(StudyStats(0, 0, 0, 0))
    val studyStats: StateFlow<StudyStats> = _studyStats.asStateFlow()

    @Volatile
    private var isRefreshing: Boolean = false

    // Get current user ID from auth repository
    private val currentUserId: String?
        get() = authRepository.getCurrentUserId()

    

    init {
        viewModelScope.launch {
            if (!authRepository.isUserSignedIn()) {
                _uiState.value = ProfileUiState.Error("User not logged in")
                Timber.w("User not logged in when initializing ProfileViewModel")
                return@launch
            }

            _uiState.value = ProfileUiState.Loading // Set loading initially

            // First, attempt to load from cache immediately
            val cachedProfileEntity = profileRepository.getCurrentProfileDirectly() // Synchronous read from cache/DB

            if (cachedProfileEntity != null) {
                Timber.d("ProfileViewModel: Found cached profile. Displaying immediately.")
                val domainProfile = userProfileMapper.mapToDomain(cachedProfileEntity)
                val uiProfile = userProfileMapper.mapToUiModel(domainProfile)
                val authEmail = getAuthenticatedUserEmail()
                _userProfile.value = uiProfile.copy(email = authEmail ?: uiProfile.email)
                checkOnboardingState(cachedProfileEntity)
                _uiState.value = ProfileUiState.Success // Show success with cached data
                loadStudyStats() // Load stats in background
            } else {
                Timber.d("ProfileViewModel: No cached profile found. Waiting for full profile from repository.")
                // If no cached profile, then proceed with collecting from the flow
                profileRepository.getUserProfile()
                    .flowOn(Dispatchers.IO)
                    .catch { e ->
                        Timber.e(e, "Error collecting profile: ${e.message}")
                        _uiState.value = ProfileUiState.Error("Error loading profile: ${e.message}")
                    }
                    .collect { profileEntity ->
                        val userId = currentUserId
                        if (userId == null) {
                            _uiState.value = ProfileUiState.Error("User became logged out during profile collection")
                            Timber.w("User logged out during profile collection.")
                            return@collect
                        }

                        if (profileEntity == null) {
                            Timber.d("ProfileViewModel: No profile entity found in DB for userId: $userId. Creating initial profile.")
                            createInitialProfile(userId)
                        } else {
                            Timber.d("ProfileViewModel: Profile entity found/updated in DB for userId: $userId. Name: ${profileEntity.name}, ExamType: ${profileEntity.examType}, TargetYear: ${profileEntity.targetYear}, OptionalSubject: ${profileEntity.optionalSubject}")
                            val domainProfile = userProfileMapper.mapToDomain(profileEntity)
                            val uiProfile = userProfileMapper.mapToUiModel(domainProfile)
                            val authEmail = getAuthenticatedUserEmail()

                            _userProfile.value = uiProfile.copy(email = authEmail ?: uiProfile.email)
                            
                            checkOnboardingState(profileEntity)
                            Timber.d("ProfileViewModel: After checkOnboardingState, _onboardingState.value is ${_onboardingState.value}")
                            _uiState.value = ProfileUiState.Success
                            Timber.d("ProfileViewModel: Profile loaded and _userProfile updated. Onboarding state: ${_onboardingState.value}")
                            loadStudyStats()
                        }
                    }
            }
            
            // After initial load (either from cache or fresh), ensure a full sync from Firebase
            // This will update the local DB and thus the cachedProfile flow
            // This should run in the background and not block the UI
            if (currentUserId != null) {
                Timber.d("ProfileViewModel: Triggering background sync of full profile from Firebase.")
                authRepository.currentUserFlow.firstOrNull() // This will trigger the AuthStateListener in FirebaseAuthRepository
            }
        }
    }

    // Old loadUserProfile() is removed as its logic is now in the init collector.

    
    
    // Background method to update profile stats without affecting UI
    private suspend fun updateStatsInBackground(
        hours: Int,
        questions: Int,
        tests: Int,
        streak: Int
    ) = withContext(Dispatchers.IO) {
        try {
            // Don't trigger recursive profile updates that could cause loops
            if (isRefreshing) {
                Timber.d("Skipping updateStatsInBackground during refresh")
                return@withContext
            }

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

                // Sync updated profile to Firebase but don't recursively refresh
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
            Timber.d("createInitialProfile called for userId: $userId")
            // Attempt to get userDomainProfile from authRepository.currentUserFlow.firstOrNull()
            val userDomainProfile = try {
                authRepository.currentUserFlow.firstOrNull()
            } catch (e: Exception) {
                Timber.e(e, "Error getting userDomainProfile from auth repository for userId: $userId")
                null
            }

            if (userDomainProfile != null) {
                Timber.d("createInitialProfile: User domain profile found from authRepository for userId: $userId. Name: ${userDomainProfile.name}")
                // Ensure this profile is saved locally for robustness
                val profileEntity = userProfileMapper.mapToEntity(userDomainProfile)
                profileRepository.createOrUpdateProfile(profileEntity) // This ensures local DB is updated

                // Map userDomainProfile to UiUserProfile and update _userProfile.value
                val authenticatedEmail = getAuthenticatedUserEmail() // Get authenticated email
                val uiProfile = userProfileMapper.mapToUiModel(userDomainProfile).copy(
                    email = authenticatedEmail ?: userDomainProfile.email // Prioritize authenticated email
                )
                _userProfile.value = uiProfile
                Timber.d("createInitialProfile: Updated _userProfile.value with fetched domain profile. Email: ${uiProfile.email}")
            } else {
                Timber.w("createInitialProfile: User domain profile NOT found from authRepository for userId: $userId. Creating default profile.")
                // Create the minimal "default" UserProfileEntity
                val defaultProfileEntity = UserProfileEntity(
                    userId = userId,
                    name = "User", // Default name
                    email = getAuthenticatedUserEmail() ?: "user@example.com", // Default email, try authenticated first
                    photoUrl = null
                    // Other fields will be default as per UserProfileEntity definition
                )
                // Save it using profileRepository.createOrUpdateProfile()
                profileRepository.createOrUpdateProfile(defaultProfileEntity)

                // Map this default entity to UiUserProfile and update _userProfile.value
                _userProfile.value = userProfileMapper.mapToUiModel(userProfileMapper.mapToDomain(defaultProfileEntity))
                Timber.d("createInitialProfile: Updated _userProfile.value with default profile. Email: ${_userProfile.value?.email}")
            }
            
            // Set UI state to NeedsOnboarding
            _uiState.value = ProfileUiState.NeedsOnboarding
            Timber.d("createInitialProfile: Set _uiState.value to NeedsOnboarding for userId: $userId")

        } catch (e: Exception) {
            Timber.e(e, "Failed to create initial profile for userId: $userId. Error: ${e.message}")
            _uiState.value = ProfileUiState.Error("Failed to create profile: ${e.message}")
        }
    }

    private fun checkOnboardingState(profileEntity: UserProfileEntity) {
        Timber.d("Checking onboarding state with profile data: examType=${profileEntity.examType}, targetYear=${profileEntity.targetYear}, optionalSubject=${profileEntity.optionalSubject}")
        
        // Check if key profile fields are filled in
        val needsOnboarding = profileEntity.examType.isNullOrBlank() ||
                profileEntity.targetYear == null || profileEntity.targetYear <= 0 ||
                profileEntity.optionalSubject.isNullOrBlank()

        // Add detailed logging to help diagnose the issue
        Timber.d("checkOnboardingState - examType: ${profileEntity.examType}, " +
                "targetYear: ${profileEntity.targetYear}, " +
                "optionalSubject: ${profileEntity.optionalSubject}")

        _onboardingState.value = if (needsOnboarding) {
            Timber.d("checkOnboardingState: Onboarding is required because: " +
                    "examType is ${if (profileEntity.examType.isNullOrBlank()) "missing" else "present"}, " +
                    "targetYear is ${if (profileEntity.targetYear == null || profileEntity.targetYear <= 0) "missing" else "present"}, " +
                    "optionalSubject is ${if (profileEntity.optionalSubject.isNullOrBlank()) "missing" else "present"}"
            )
            OnboardingState.Required
        } else {
            Timber.d("checkOnboardingState: Onboarding is complete - all required fields are present")
            Timber.i("Profile onboarding completed for user: ${profileEntity.userId}, name: ${profileEntity.name}")
            OnboardingState.Completed
        }
        
        // Log the state transition for debugging
        Timber.d("Onboarding state updated to: ${_onboardingState.value}")
    }

    private fun loadStudyStats() {
        viewModelScope.launch {
            try {
                // Prevent infinite loops when stats are already being loaded
                if (isRefreshing) {
                    Timber.d("Already refreshing, skipping loadStudyStats")
                    return@launch
                }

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
        viewModelScope.launch {
            if (isRefreshing) return@launch

            isRefreshing = true
            _uiState.value = ProfileUiState.Loading

            try {
                profileRepository.refreshCache()
                loadStudyStats() // This will load stats and update the profile
                _uiState.value = ProfileUiState.Success // Ensure state is reset to Success
            } catch (e: Exception) {
                Timber.e(e, "Error refreshing data")
                _uiState.value = ProfileUiState.Error("Failed to refresh data")
            } finally {
                isRefreshing = false
            }
        }
    }

    private suspend fun syncProfileToFirebase(profileToSync: com.example.upscmate.domain.model.profile.UserProfile? = null) {
        try {
            // Skip sync if already refreshing and no specific profile is passed
            // (allowing specific profile sync even if general refresh is ongoing, e.g. for stats update)
            if (isRefreshing && profileToSync == null) {
                Timber.d("Already refreshing (general), skipping Firebase sync")
                return
            }

            val profileToUpdate = profileToSync ?: _userProfile.value?.let { userProfileMapper.mapFromUiModel(it) }

            if (profileToUpdate == null) {
                Timber.w("syncProfileToFirebase: No profile data to sync.")
                return
            }
            
            Timber.d("syncProfileToFirebase: Attempting to sync profile: ${profileToUpdate.userId}, Name: ${profileToUpdate.name}, Email: ${profileToUpdate.email}")

            val result = authRepository.updateUserProfile(profileToUpdate)
            if (result.isSuccess) {
                Timber.d("Profile successfully synced to Firebase: ${profileToUpdate.userId}")
            } else {
                Timber.e("Failed to sync profile ${profileToUpdate.userId}: ${result.exceptionOrNull()?.message}")
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to sync profile to Firebase: ${profileToSync?.userId}")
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

    fun updateBasicProfile(name: String, photoUrl: String?, toString: String) {
        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading

            val userId = currentUserId
            if (userId == null) {
                _uiState.value = ProfileUiState.Error("User not logged in")
                Timber.w("updateBasicProfile: User not logged in.")
                return@launch
            }

            val authenticatedEmail = getAuthenticatedUserEmail()
            if (authenticatedEmail == null) {
                _uiState.value = ProfileUiState.Error("Could not retrieve authenticated email.")
                Timber.e("updateBasicProfile: Authenticated email is null.")
                return@launch
            }

            // Get the existing UserProfile from StateFlow or fetch if necessary
            // For this refactor, we assume _userProfile.value has the current state
            // or that fetching logic would be added here if it could be null.
            val currentUiProfile = _userProfile.value
            if (currentUiProfile == null) {
                _uiState.value = ProfileUiState.Error("Current profile data not available.")
                Timber.e("updateBasicProfile: _userProfile.value is null. Cannot proceed with update.")
                // Optionally, trigger a profile load here: loadUserProfile() and then retry/return
                return@launch
            }

            // Create the domain object for the update. Preserve existing fields.
            val userProfileToUpdate = userProfileMapper.mapFromUiModel(currentUiProfile).copy(
                name = name,
                email = authenticatedEmail, // Use authenticated email
                photoUrl = photoUrl,
                lastActive = System.currentTimeMillis() // Update last active time
            )

            Timber.d("Attempting to update profile for user ID: $userId with name: $name, email: $authenticatedEmail, photoUrl: $photoUrl")

            try {
                val result = authRepository.updateUserProfile(userProfileToUpdate)

                if (result.isSuccess) {
                    Timber.i("Profile update successful for user ID: $userId. ViewModel _userProfile should update reactively via flow from repository.")
                    // The local DB is updated by authRepository.updateUserProfile.
                    // The _userProfile StateFlow should be updated by the collector in init/loadUserProfile
                    // that observes changes from profileRepository.getUserProfile().
                    // If _userProfile is not updating, ensure the flow collection in loadUserProfile() is correctly set up
                    // and that profileRepository.getUserProfile() emits on change.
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
                
                // Upload image to Firebase Storage
                val storageRef = firebaseStorage.reference
                // TODO: Implement image compression/resizing before uploading to Firebase Storage
                val profileImagesRef = storageRef.child("profile_images/$userId.jpg")
                
                val uploadTask = profileImagesRef.putFile(imageUri)
                uploadTask.addOnSuccessListener {
                    // Get the download URL
                    profileImagesRef.downloadUrl.addOnSuccessListener { downloadUri ->
                        // Update profile with new photo URL
                        viewModelScope.launch {
                            updateBasicProfile(
                                _userProfile.value?.name ?: "",
                                _userProfile.value?.email ?: "",
                                downloadUri.toString()
                            )
                        }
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

    /**
     * Update a user preference
     */
    fun updateUserPreference(category: String, key: String, value: String) {
        viewModelScope.launch {
            try {
                val currentId = currentUserId ?: return@launch
                profileRepository.setPreference(currentId, category, key, value)
                Timber.d("Updated preference: $category/$key=$value")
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
                is Resource.Success<*> -> totalStudyTime.getOrNull()?.let { 
                    (it as? Int)?.div(60) ?: 0
                } ?: 0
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
        // Get actual streak data from the repository
        try {
            val streakData = studyProgressRepository.getCurrentStreak().first()
            return when (streakData) {
                is Resource.Success<*> -> streakData.getOrNull()?.let {
                    (it as? Int) ?: 0
                } ?: 0
                else -> 0
            }
        } catch (e: Exception) {
            Timber.e(e, "Error calculating streak, using default value")
            return 0
        }
    }

    /**
     * Complete the onboarding process with user preferences
     */
    fun completeOnboarding(
        name: String, 
        photoUrl: String?, 
        examType: String,
        targetYear: Int,
        attemptNumber: Int,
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
            isRefreshing = true // Mark as refreshing at the start of the operation
            _uiState.value = ProfileUiState.Loading

            val userId = currentUserId
            if (userId == null) {
                _uiState.value = ProfileUiState.Error("User not logged in")
                Timber.w("completeOnboarding: User not logged in.")
                isRefreshing = false // Reset flag
                return@launch
            }

            Timber.d("Starting onboarding completion for user ID: $userId with examType: $examType, targetYear: $targetYear, optionalSubject: $optionalSubject")

            // Validate required fields (as per existing logic)
            if (examType.isBlank() || targetYear <= 0 || optionalSubject.isBlank()) {
                // Condition to allow preserving existing values if all inputs are blank (as per original logic)
                if (!(examType.isBlank() && targetYear <= 0 && optionalSubject.isBlank())) {
                    Timber.w("Onboarding validation failed - some required fields missing for user ID: $userId")
                    _uiState.value = ProfileUiState.Error("Please fill in all required fields: Exam Type, Target Year, and Optional Subject.")
                    isRefreshing = false // Reset flag
                    return@launch
                }
                Timber.w("Onboarding validation - all primary fields (examType, targetYear, optionalSubject) are blank. Will proceed with current values if available.")
            }

            val authenticatedEmail = getAuthenticatedUserEmail()
            if (authenticatedEmail == null) {
                _uiState.value = ProfileUiState.Error("Could not retrieve authenticated email.")
                Timber.e("completeOnboarding: Authenticated email is null for user ID: $userId.")
                isRefreshing = false // Reset flag
                return@launch
            }

            // Fetch the most recent UserProfile domain object
            val currentDomainProfile: com.example.upscmate.domain.model.profile.UserProfile? = try {
                withContext(Dispatchers.IO) {
                    profileRepository.getUserProfile().firstOrNull()?.let {
                        userProfileMapper.mapToDomain(it)
                    } ?: authRepository.currentUserFlow.firstOrNull() // Fallback to auth repo if local is null
                }
            } catch (e: Exception) {
                Timber.e(e, "Error fetching profile for user ID: $userId during onboarding.")
                null
            }

            if (currentDomainProfile == null) {
                _uiState.value = ProfileUiState.Error("Profile not found. Cannot complete onboarding.")
                Timber.e("completeOnboarding: Profile not found for user ID: $userId.")
                isRefreshing = false // Reset flag
                return@launch
            }

            // Create updated UserProfile domain object
            // Preserve existing values if inputs are blank (especially for non-required fields)
            val updatedUserProfile = currentDomainProfile.copy(
                name = name, // Use passed name
                photoUrl = photoUrl, // Use passed photoUrl
                email = authenticatedEmail, // Ensure authenticated email
                examType = if (examType.isBlank() && currentDomainProfile.examType?.isNotBlank() == true) currentDomainProfile.examType else examType,
                targetYear = if (targetYear <= 0 && currentDomainProfile.targetYear != null && currentDomainProfile.targetYear > 0) currentDomainProfile.targetYear else targetYear,
                attemptNumber = attemptNumber, // attemptNumber can be 0 or more
                optionalSubject = if (optionalSubject.isBlank() && currentDomainProfile.optionalSubject?.isNotBlank() == true) currentDomainProfile.optionalSubject else optionalSubject,
                preparationStage = if (preparationStage.isBlank() && currentDomainProfile.preparationStage?.isNotBlank() == true) currentDomainProfile.preparationStage else preparationStage,
                dailyGoalMinutes = if (dailyGoalMinutes <= 0 && currentDomainProfile.dailyGoalMinutes > 0) currentDomainProfile.dailyGoalMinutes else dailyGoalMinutes,
                weeklyGoalHours = if (weeklyGoalHours <= 0 && currentDomainProfile.weeklyGoalHours > 0) currentDomainProfile.weeklyGoalHours else weeklyGoalHours,
                lastActive = System.currentTimeMillis()
            )

            Timber.d("Attempting to save onboarding data for user ID: $userId. Profile to save: $updatedUserProfile")

            // Implement retry mechanism for syncing
            var retryCount = 0
            val maxRetries = 3
            var result: Result<com.example.upscmate.domain.model.profile.UserProfile>? = null

            while (retryCount < maxRetries && result == null || result?.isFailure == true) {
                try {
                    result = authRepository.updateUserProfile(updatedUserProfile)
                    if (result.isSuccess) {
                        Timber.i("Onboarding data saved successfully for user ID: $userId on attempt ${retryCount + 1}.")
                        // _userProfile StateFlow will be updated by its collector observing profileRepository
                        _onboardingState.value = OnboardingState.Completed
                        _uiState.value = ProfileUiState.Success
                        break
                    } else {
                        val errorMsg = result.exceptionOrNull()?.message ?: "Unknown error saving onboarding data."
                        Timber.e("Failed to save onboarding data for user ID: $userId on attempt ${retryCount + 1}. Error: $errorMsg")
                        retryCount++
                        if (retryCount < maxRetries) {
                            Timber.d("Retrying onboarding data save. Attempt ${retryCount + 1} of $maxRetries")
                            delay(1000L * retryCount) // Exponential backoff
                        }
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Exception during onboarding data save for user ID: $userId on attempt ${retryCount + 1}. Error: ${e.localizedMessage}")
                    retryCount++
                    if (retryCount < maxRetries) {
                        Timber.d("Retrying onboarding data save due to exception. Attempt ${retryCount + 1} of $maxRetries")
                        delay(1000L * retryCount) // Exponential backoff
                    }
                }
            }

            if (result?.isSuccess == true) {
                Timber.i("Onboarding completed successfully after retries for user ID: $userId")
                _onboardingState.value = OnboardingState.Completed
                _uiState.value = ProfileUiState.Success
            } else {
                val finalErrorMsg = result?.exceptionOrNull()?.message ?: "Failed after $maxRetries attempts."
                Timber.e("Failed to complete onboarding after $maxRetries attempts for user ID: $userId. Final error: $finalErrorMsg")
                _uiState.value = ProfileUiState.Error("Failed to save profile after retries: $finalErrorMsg")
            }
            
            isRefreshing = false // Reset flag at the end of the operation
        }
    }

    sealed class OnboardingState {
        object NotStarted : OnboardingState()
        object Required : OnboardingState()
        object Completed : OnboardingState()
    }

    /**
     * Get authenticated user email from Firebase Auth
     * Returns null if not available
     */
    fun getAuthenticatedUserEmail(): String? {
        // Since we can't access Flow.value directly, we have to rely on 
        // the cached profile or direct Firebase Auth access

        // First check if we have the profile cached with a valid email
        val currentProfile = _userProfile.value
        if (currentProfile != null && currentProfile.email.isNotBlank() &&
            !currentProfile.email.equals("default@upscmate.app", ignoreCase = true)
        ) {
            return currentProfile.email
        }

        // Direct approach with Firebase Auth
        return try {
            val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
            user?.email
        } catch (e: Exception) {
            Timber.e(e, "Error getting Firebase Auth user email directly")
            null
        }
    }
}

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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.Job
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

    // Get current user ID from auth repository
    private val currentUserId: String?
        get() = authRepository.getCurrentUserId()

    // Use a single job to prevent multiple concurrent data loading attempts
    private val loadingJob = MutableStateFlow<Job?>(null)

    // Cache timestamp to prevent frequent reloads
    private var lastProfileLoadTime = 0L
    private var lastStatsLoadTime = 0L
    private val CACHE_DURATION_MS = 60000L // 1 minute

    // Flag to prevent refresh loops
    private var isRefreshing = false

    init {
        // Check if user is signed in first to avoid unnecessary operations
        if (!authRepository.isUserSignedIn()) {
            _uiState.value = ProfileUiState.Error("User not logged in")
            Timber.w("User not logged in when initializing ProfileViewModel")
        } else {
            loadUserProfile()
        }
    }

    /**
     * Load basic profile data
     */
    private fun loadUserProfile() {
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
                val profileEntity = profileRepository.getUserProfile()
                    .flowOn(Dispatchers.IO)
                    .catch { e ->
                        Timber.e(e, "Error loading profile: ${e.message}")
                        throw e
                    }
                    .firstOrNull()
                    
                if (profileEntity == null) {
                    Timber.d("No profile found, creating initial profile")
                    createInitialProfile(userId)
                    lastProfileLoadTime = System.currentTimeMillis()
                } else {
                    Timber.d("Profile found, mapping to UI model")
                    val domainProfile = userProfileMapper.mapToDomain(profileEntity)
                    val uiProfile = userProfileMapper.mapToUiModel(domainProfile)

                    // Make sure we're using the actual Firebase Auth email
                    val authEmail = getAuthenticatedUserEmail()
                    if (authEmail != null) {
                        // Update the email in the UI profile with the one from Firebase Auth
                        _userProfile.value = uiProfile.copy(email = authEmail)
                    } else {
                        _userProfile.value = uiProfile
                    }

                    // Force onboarding to be complete since user has a profile
                    _onboardingState.value = OnboardingState.Completed
                    _uiState.value = ProfileUiState.Success
                    
                    lastProfileLoadTime = System.currentTimeMillis()
                    Timber.d("Profile loaded successfully")
                }
            } catch (e: Exception) {
                if (e is CancellationException) {
                    Timber.d("Loading job was cancelled")
                } else {
                    _uiState.value = ProfileUiState.Error("Error loading profile: ${e.message}")
                    Timber.e(e, "Error loading profile")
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

        if (System.currentTimeMillis() - lastProfileLoadTime < CACHE_DURATION_MS) {
            Timber.d("loadUserProfileData: Profile data is cached, skipping reload")
            return true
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
                lastProfileLoadTime = System.currentTimeMillis()
                return false
            } else {
                Timber.d("loadUserProfileData: Profile found, mapping to UI model")
                val domainProfile = userProfileMapper.mapToDomain(profileEntity)
                val uiProfile = userProfileMapper.mapToUiModel(domainProfile)
                val authEmail = getAuthenticatedUserEmail()
                if (authEmail != null) {
                    _userProfile.value = uiProfile.copy(email = authEmail)
                } else {
                    _userProfile.value = uiProfile
                }
                _uiState.value = ProfileUiState.Success
                Timber.d("loadUserProfileData: Profile loaded successfully")

                // Force onboarding to be complete since user has a profile
                _onboardingState.value = OnboardingState.Completed
                lastProfileLoadTime = System.currentTimeMillis()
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
        if (System.currentTimeMillis() - lastStatsLoadTime < CACHE_DURATION_MS) {
            Timber.d("loadStudyStatsData: Study stats data is cached, skipping reload")
            return
        }

        try {
            Timber.d("loadStudyStatsData: Starting to load stats")
            
            // Batch load all statistics in a single IO operation to minimize thread switching
            val stats = withContext(Dispatchers.IO) {
                val hours = calculateTotalStudyHours()
                val questions = calculateTotalQuestions()
                val tests = calculateTotalTests()
                val streak = calculateStreak()
                StudyStats(hours, questions, tests, streak)
            }
            
            Timber.d("loadStudyStatsData: Stats calculated - hours: ${stats.studyHours}, questions: ${stats.questionsAnswered}, tests: ${stats.testsCompleted}, streak: ${stats.streakDays}")

            // Only update stats if they're different to avoid UI recompositions
            val currentStats = _studyStats.value
            if (currentStats != stats) {
                
                _studyStats.value = stats
                
                Timber.d("loadStudyStatsData: Stats state updated")
            } else {
                Timber.d("loadStudyStatsData: No change in stats, skipping update")
            }

            // Don't update profile in this method - it's causing a loop
            // We'll update profile stats in a separate background job
            withContext(Dispatchers.IO) {
                updateStatsInBackground(stats.studyHours, stats.questionsAnswered, stats.testsCompleted, stats.streakDays)
            }
            lastStatsLoadTime = System.currentTimeMillis()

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
                
                _uiState.value = ProfileUiState.NeedsOnboarding
                Timber.d("Initial profile created, needs onboarding")
                
                // Load the profile again
                val newProfile = profileRepository.getUserProfile().firstOrNull()
                if (newProfile != null) {
                    val domainProfile = userProfileMapper.mapToDomain(newProfile)
                    val authEmail = getAuthenticatedUserEmail()
                    if (authEmail != null) {
                        _userProfile.value =
                            userProfileMapper.mapToUiModel(domainProfile).copy(email = authEmail)
                    } else {
                        _userProfile.value = userProfileMapper.mapToUiModel(domainProfile)
                    }
                }
            } else {
                // Create a minimal profile if we couldn't get user info
                val defaultProfile = UserProfileEntity(
                    userId = userId,
                    name = "User",
                    email = "user@example.com",
                    photoUrl = null
                )

                profileRepository.createOrUpdateProfile(defaultProfile)
                _uiState.value = ProfileUiState.NeedsOnboarding
                Timber.d("Default profile created, needs onboarding")
            }
        } catch (e: Exception) {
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
        // Skip if already refreshing to prevent infinite loops
        if (isRefreshing) {
            Timber.d("Already refreshing, skipping duplicate refresh request")
            return
        }

        // Cancel any existing loading job first to avoid conflicts
        loadingJob.value?.cancel()

        // Reset cache timestamps to force reload
        lastProfileLoadTime = 0
        lastStatsLoadTime = 0

        // Set refreshing flag
        isRefreshing = true

        val job = viewModelScope.launch {
            val currentState = _uiState.value
            _uiState.value = ProfileUiState.Loading

            // Clear cached user profile to force a complete refresh
            _userProfile.value = null

            val userId = currentUserId
            if (userId == null) {
                _uiState.value = ProfileUiState.Error("User not logged in")
                isRefreshing = false
                return@launch
            }

            try {
                Timber.d("Starting complete profile refresh")

                // Load the profile directly from the database
                val profileEntity = withContext(Dispatchers.IO) {
                    profileRepository.getUserProfile().firstOrNull()
                }

                if (profileEntity == null) {
                    _uiState.value = ProfileUiState.Error("Profile not found")
                    isRefreshing = false
                    return@launch
                }

                // Map to domain model
                val domainProfile = userProfileMapper.mapToDomain(profileEntity)

                // Get the authenticated email
                val authEmail = getAuthenticatedUserEmail()

                // Update UI model with authenticated email if available
                val uiProfile = userProfileMapper.mapToUiModel(domainProfile)
                if (authEmail != null) {
                    _userProfile.value = uiProfile.copy(email = authEmail)
                    Timber.d("Updated profile with authenticated email: $authEmail")
                } else {
                    _userProfile.value = uiProfile
                    Timber.d("Using profile email: ${uiProfile.email}")
                }

                // Force onboarding to be complete since user has a profile
                _onboardingState.value = OnboardingState.Completed
                _uiState.value = ProfileUiState.Success

                // Load study stats
                try {
                    withContext(Dispatchers.IO) {
                        val hours = calculateTotalStudyHours()
                        val questions = calculateTotalQuestions()
                        val tests = calculateTotalTests()
                        val streak = calculateStreak()
                        _studyStats.value = StudyStats(hours, questions, tests, streak)

                        // Update the database with stats but don't trigger additional refreshes
                        val profileEntity = profileRepository.getCurrentProfileDirectly()
                        if (profileEntity != null) {
                            val updatedProfile = profileEntity.copy(
                                totalStudyHours = hours,
                                questionsAttempted = questions,
                                testsCompleted = tests,
                                streakDays = streak,
                                lastActive = System.currentTimeMillis()
                            )

                            // Direct update without triggering callbacks
                            profileRepository.updateProfile(updatedProfile)
                        }
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Error loading study stats during refresh")
                }

                // Sync with Firebase
                syncProfileToFirebase()

                Timber.d("Complete profile refresh completed successfully")
            } catch (e: Exception) {
                if (e is CancellationException) {
                    Timber.d("Loading job was cancelled")
                    throw e
                } else {
                    _uiState.value = ProfileUiState.Error("Error loading user data: ${e.message}")
                    Timber.e(e, "Error in complete profile refresh: ${e.message}")
                }
            } finally {
                // Clear the job reference when done
                if (loadingJob.value == this) {
                    loadingJob.value = null
                }
                // Reset refreshing flag
                isRefreshing = false
            }
        }

        // Store the new job
        loadingJob.value = job
    }

    private suspend fun syncProfileToFirebase() {
        try {
            // Skip sync if already refreshing to prevent loops
            if (isRefreshing) {
                Timber.d("Already refreshing, skipping Firebase sync")
                return
            }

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

                // Create updated profile - keep existing email to avoid constraint errors
                val updatedEntity = currentProfile.copy(
                    name = name,
                    photoUrl = photoUrl,
                    email = currentProfile.email, // Keep existing email
                    lastActive = System.currentTimeMillis()
                )

                // Save to repository
                Timber.d("Saving updated profile with name: $name")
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

                // Create UI profile with Firebase Auth email for display purposes
                val domainProfile = userProfileMapper.mapToDomain(verifiedProfile)
                val uiProfile = userProfileMapper.mapToUiModel(domainProfile)

                // Get the email from Firebase Auth to display the actual login email
                val authEmail = getAuthenticatedUserEmail()
                if (authEmail != null) {
                    _userProfile.value = uiProfile.copy(email = authEmail)
                    Timber.d("Profile email set to authenticated email: $authEmail")
                } else {
                    _userProfile.value = uiProfile
                    Timber.d("Using profile email: ${uiProfile.email}")
                }

                // Launch a separate fire-and-forget coroutine for Firebase sync
                GlobalScope.launch(Dispatchers.IO) {
                    try {
                        Timber.d("Starting Firebase profile sync in background")
                        val result = authRepository.updateUserProfile(domainProfile)
                        if (result.isSuccess) {
                            Timber.d("Profile successfully synced to Firebase")
                        } else {
                            Timber.e("Failed to sync profile to Firebase: ${result.exceptionOrNull()?.message}")
                        }
                    } catch (e: Exception) {
                        // Don't let Firebase sync failures affect the UI state
                        if (e is CancellationException) {
                            Timber.d("Firebase sync was cancelled, but local updates were completed")
                        } else {
                            Timber.e(e, "Failed to sync profile to Firebase: ${e.message}")
                        }
                    }
                }
                
                // Set the UI state to success immediately after local DB update
                _uiState.value = ProfileUiState.Success

            } catch (e: Exception) {
                Timber.e(e, "Failed to update profile: ${e.localizedMessage}")
                _uiState.value = ProfileUiState.Error("Failed to update profile: ${e.localizedMessage}")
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
        examType: String,
        targetYear: Int,
        attemptNumber: Int,
        optionalSubject: String,
        preparationStage: String,
        dailyGoalMinutes: Int,
        weeklyGoalHours: Int
    ) {
        // Avoid multiple concurrent calls
        if (isRefreshing) {
            Timber.d("Already processing profile update, skipping concurrent onboarding request")
            return
        }

        viewModelScope.launch {
            try {
                isRefreshing = true
                val currentState = _uiState.value
                if (currentState is ProfileUiState.Loading) {
                    // Don't change state if already loading
                    Timber.d("Skipping state change - already in Loading state")
                } else {
                    _uiState.value = ProfileUiState.Loading
                }

                currentUserId ?: run {
                    _uiState.value = ProfileUiState.Error("User not logged in")
                    return@launch
                }

                Timber.d("Starting onboarding completion with examType: $examType, " +
                         "targetYear: $targetYear, attemptNumber: $attemptNumber")

                // Validate required fields
                if (examType.isBlank() && targetYear <= 0 && optionalSubject.isBlank()) {
                    Timber.w("Onboarding validation - all fields empty, will preserve existing values")
                } else if (examType.isBlank() || targetYear <= 0 || optionalSubject.isBlank()) {
                    // Only validate if the user is attempting to set some values
                    Timber.w("Onboarding validation failed - some required fields missing")
                    _uiState.value = ProfileUiState.Error("Please fill in all required fields")
                    return@launch
                }

                // Get current profile
                val currentProfile = withContext(Dispatchers.IO) {
                    try {
                        profileRepository.getUserProfile().first()
                    } catch (e: Exception) {
                        Timber.e(e, "Error getting profile during onboarding")
                        null
                    }
                } ?: run {
                    Timber.e("Current profile is null during onboarding")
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

                Timber.d(
                    "Profile update prepared with: examType=$examType, " +
                            "targetYear=$targetYear, attemptNumber=$attemptNumber, " +
                            "optionalSubject=$optionalSubject"
                )

                // Save to repository in background thread
                withContext(Dispatchers.IO) {
                    profileRepository.updateProfile(updatedEntity)
                    Timber.d("Profile updated with onboarding data")
                }

                // Verify profile was updated
                val verifiedProfile = withContext(Dispatchers.IO) {
                    try {
                        profileRepository.getUserProfile().first()
                    } catch (e: Exception) {
                        Timber.e(e, "Error verifying profile update")
                        updatedEntity // Fallback
                    }
                } ?: updatedEntity

                Timber.d(
                    "Verified profile after update: examType=${verifiedProfile.examType}, " +
                            "targetYear=${verifiedProfile.targetYear}, " +
                            "optionalSubject=${verifiedProfile.optionalSubject}"
                )

                // Update UI model
                val domainProfile = userProfileMapper.mapToDomain(verifiedProfile)
                val authEmail = getAuthenticatedUserEmail()
                if (authEmail != null) {
                    _userProfile.value =
                        userProfileMapper.mapToUiModel(domainProfile).copy(email = authEmail)
                } else {
                    _userProfile.value = userProfileMapper.mapToUiModel(domainProfile)
                }
                
                // Update onboarding state
                checkOnboardingState(verifiedProfile)

                // Force onboarding completed state regardless of database values
                _onboardingState.value = OnboardingState.Completed

                if (currentState is ProfileUiState.Loading) {
                    Timber.d("Not changing UI state since we were already in Loading state")
                } else {
                    _uiState.value = ProfileUiState.Success
                }
                
                // Sync to Firebase
                try {
                    authRepository.updateUserProfile(domainProfile)
                    Timber.d("Profile synced to Firebase after onboarding")
                } catch (e: Exception) {
                    Timber.e(e, "Failed to sync profile to Firebase after onboarding")
                }
                
            } catch (e: Exception) {
                Timber.e(e, "Failed to complete onboarding")
                _uiState.value = ProfileUiState.Error("Failed to save profile: ${e.localizedMessage}")
            } finally {
                isRefreshing = false
            }
        }
    }

    sealed class OnboardingState {
        object NotStarted : OnboardingState()
        object Required : OnboardingState()
        object Completed : OnboardingState()
    }

    data class StudyStats(
        val studyHours: Int,
        val questionsAnswered: Int,
        val testsCompleted: Int,
        val streakDays: Int
    )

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
package com.example.upscmate.ui.viewmodel.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.dao.study.StudyProgressDao
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.manager.UserManager
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.practice.PracticeRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.domain.model.profile.UserProfile
import com.example.upscmate.ui.model.UiUserProfile
import com.example.upscmate.util.Resource
import com.google.firebase.storage.FirebaseStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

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
    private val practiceRepository: PracticeRepository,
    private val userProfileMapper: UserProfileMapper,
    private val firebaseStorage: FirebaseStorage,
    private val studySessionDao: StudySessionDao,
    private val studyProgressDao: StudyProgressDao,
    private val userManager: UserManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _userProfile = MutableStateFlow<UiUserProfile?>(null)
    val userProfile: StateFlow<UiUserProfile?> = _userProfile.asStateFlow()

    private val _onboardingState = MutableStateFlow<OnboardingState>(OnboardingState.Initial)
    val onboardingState: StateFlow<OnboardingState> = _onboardingState.asStateFlow()

    private val _studyStats = MutableStateFlow(StudyStats(studyHours = 0, questionsAnswered = 0, testsCompleted = 0, streakDays = 0))
    val studyStats: StateFlow<StudyStats> = _studyStats.asStateFlow()

    private val _uploadedPhotoUrl = MutableStateFlow<String?>(null)
    val uploadedPhotoUrl: StateFlow<String?> = _uploadedPhotoUrl.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val updateInFlight = AtomicBoolean(false)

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
                val uiProfile = userProfileMapper.mapToUiModel(cachedProfile)
                val authEmail = getAuthenticatedUserEmail()
                _userProfile.value = uiProfile.copy(email = authEmail ?: uiProfile.email)
                checkOnboardingState(cachedProfile)
                _uiState.value = ProfileUiState.Success
                loadStudyStats()
            }

            try {
                val syncedProfile = profileRepository.syncProfileFromFirestore(userId)
                if (syncedProfile != null) {
                    val uiProfile = userProfileMapper.mapToUiModel(syncedProfile)
                    val authEmail = getAuthenticatedUserEmail()
                    _userProfile.value = uiProfile.copy(email = authEmail ?: uiProfile.email)
                    checkOnboardingState(syncedProfile)
                    _uiState.value = ProfileUiState.Success
                    loadStudyStats()
                } else if (cachedProfile == null) {
                    createInitialProfile(userId)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Error syncing profile from Firestore: ${e.message}")
                if (cachedProfile == null) {
                    _uiState.value = ProfileUiState.Error("Error loading profile: ${e.message}")
                    _onboardingState.value = OnboardingState.Error("Error loading profile")
                }
            }

            if (_userProfile.value == null && cachedProfile == null) {
                profileRepository.getUserProfile()
                    .flowOn(Dispatchers.IO)
                    .catch { e ->
                        Timber.e(e, "Error collecting profile from flow: ${e.message}")
                        _uiState.value = ProfileUiState.Error("Error loading profile: ${e.message}")
                        _onboardingState.value = OnboardingState.Error("Error loading profile")
                    }
                    .collect { profile ->
                        if (profile == null) {
                            if (currentUserId != null) {
                                createInitialProfile(userId)
                            } else {
                                _uiState.value = ProfileUiState.Error("User became logged out")
                                _onboardingState.value = OnboardingState.Error("User logged out")
                            }
                        } else {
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

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun clearUploadedPhotoUrl() {
        _uploadedPhotoUrl.value = null
    }

    fun resetErrorState() {
        if (_uiState.value is ProfileUiState.Error) {
            _uiState.value = if (_userProfile.value != null) ProfileUiState.Success else ProfileUiState.Loading
        }
    }

    private suspend fun createInitialProfile(userId: String) {
        try {
            val authProfile = authRepository.currentUserFlow.firstOrNull()
            val profile = authProfile ?: UserProfile(
                userId = userId,
                displayName = "User",
                email = getAuthenticatedUserEmail().orEmpty(),
                photoUrl = null,
                createdAt = System.currentTimeMillis(),
                lastLogin = System.currentTimeMillis()
            )
            profileRepository.saveUserProfile(profile)
            val uiProfile = userProfileMapper.mapToUiModel(profile).copy(
                email = getAuthenticatedUserEmail() ?: profile.email
            )
            _userProfile.value = uiProfile
            checkOnboardingState(profile)
            _uiState.value = ProfileUiState.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e, "Failed to create initial profile for userId: $userId")
            _uiState.value = ProfileUiState.Error("Failed to create profile: ${e.message}")
            _onboardingState.value = OnboardingState.Error("Failed to create profile")
        }
    }

    private fun checkOnboardingState(profile: UserProfile) {
        val needsOnboarding = profile.examType.isNullOrBlank() ||
            profile.targetYear == null || profile.targetYear <= 0
        _onboardingState.value = if (needsOnboarding) OnboardingState.Required else OnboardingState.Completed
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
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Error loading stats")
            }
        }
    }

    fun refreshData() {
        if (!updateInFlight.compareAndSet(false, true)) return
        viewModelScope.launch {
            val userId = currentUserId
            if (userId == null) {
                updateInFlight.set(false)
                _uiState.value = ProfileUiState.Error("Cannot refresh: User not logged in")
                return@launch
            }

            _isRefreshing.value = true
            if (_userProfile.value == null) {
                _uiState.value = ProfileUiState.Loading
            }
            try {
                val cachedProfile = profileRepository.getCurrentProfileDirectly()
                if (cachedProfile != null) {
                    val uiProfile = userProfileMapper.mapToUiModel(cachedProfile)
                    val authEmail = getAuthenticatedUserEmail()
                    _userProfile.value = uiProfile.copy(email = authEmail ?: uiProfile.email)
                    checkOnboardingState(cachedProfile)
                    _uiState.value = ProfileUiState.Success
                }

                val syncedProfile = profileRepository.syncProfileFromFirestore(userId)
                if (syncedProfile != null) {
                    val uiProfile = userProfileMapper.mapToUiModel(syncedProfile)
                    val authEmail = getAuthenticatedUserEmail()
                    _userProfile.value = uiProfile.copy(email = authEmail ?: uiProfile.email)
                    checkOnboardingState(syncedProfile)
                    _uiState.value = ProfileUiState.Success
                } else if (cachedProfile == null) {
                    _uiState.value = ProfileUiState.Error("Failed to refresh profile. No data available.")
                }
                loadStudyStats()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Error refreshing data")
                if (_userProfile.value == null) {
                    _uiState.value = ProfileUiState.Error("Failed to refresh data: ${e.message}")
                } else {
                    _actionMessage.value = "Could not sync online profile; showing saved data"
                }
            } finally {
                _isRefreshing.value = false
                updateInFlight.set(false)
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
            val safeHours = maxOf(hours, 0)
            val safeStreak = maxOf(streak, 0)
            if (profile.totalStudyHours != safeHours ||
                profile.questionsAttempted != questions ||
                profile.testsCompleted != tests ||
                profile.streakDays != safeStreak
            ) {
                val updatedProfile = profile.copy(
                    totalStudyHours = safeHours,
                    questionsAttempted = questions,
                    testsCompleted = tests,
                    streakDays = safeStreak,
                    lastLogin = System.currentTimeMillis()
                )
                profileRepository.saveUserProfile(updatedProfile)
                _userProfile.value = userProfileMapper.mapToUiModel(updatedProfile)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e, "Error updating profile stats")
        }
    }

    fun updateBasicProfile(
        displayName: String,
        photoUrl: String?,
        examType: String?,
        targetYear: Int?,
        attemptNumber: Int?,
        preparationStage: String?,
        optionalSubject: String? = null
    ) {
        if (!updateInFlight.compareAndSet(false, true)) return
        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading
            try {
                val userId = currentUserId ?: run {
                    _uiState.value = ProfileUiState.Error("User not logged in")
                    return@launch
                }
                val currentDomainProfile = profileRepository.getCurrentProfileDirectly() ?: run {
                    _uiState.value = ProfileUiState.Error("Current profile data not available.")
                    return@launch
                }
                val authEmail = getAuthenticatedUserEmail() ?: currentDomainProfile.email

                val userProfileToUpdate = currentDomainProfile.copy(
                    displayName = displayName.trim().ifBlank { currentDomainProfile.displayName },
                    email = authEmail,
                    photoUrl = photoUrl ?: currentDomainProfile.photoUrl,
                    examType = examType?.trim()?.ifBlank { null } ?: currentDomainProfile.examType,
                    targetYear = if (targetYear != null && targetYear > 0) targetYear else currentDomainProfile.targetYear,
                    attemptNumber = if (attemptNumber != null && attemptNumber > 0) attemptNumber else currentDomainProfile.attemptNumber,
                    optionalSubject = optionalSubject?.trim()?.ifBlank { null } ?: currentDomainProfile.optionalSubject,
                    preparationStage = preparationStage?.trim()?.ifBlank { null } ?: currentDomainProfile.preparationStage,
                    lastLogin = System.currentTimeMillis()
                )

                val result = authRepository.updateUserProfile(userProfileToUpdate)
                if (result.isSuccess) {
                    val updatedProfile = result.getOrNull() ?: userProfileToUpdate
                    _userProfile.value = userProfileMapper.mapToUiModel(updatedProfile)
                    checkOnboardingState(updatedProfile)
                    _actionMessage.value = "Profile updated"
                    _uiState.value = ProfileUiState.Success
                } else {
                    val errorMessage = result.exceptionOrNull()?.message ?: "Unknown error during profile update."
                    Timber.e("Profile update failed for $userId: $errorMessage")
                    _uiState.value = ProfileUiState.Error("Failed to update profile: $errorMessage")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Exception during profile update")
                _uiState.value = ProfileUiState.Error("An unexpected error occurred: ${e.localizedMessage}")
            } finally {
                updateInFlight.set(false)
            }
        }
    }

    fun uploadProfileImage(imageUri: Uri) {
        val userId = currentUserId ?: return
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val profileImagesRef = firebaseStorage.reference.child("profile_images/$userId.jpg")
                profileImagesRef.putFile(imageUri).await()
                val downloadUrl = profileImagesRef.downloadUrl.await().toString()
                _uploadedPhotoUrl.value = downloadUrl
                val current = profileRepository.getCurrentProfileDirectly()
                if (current != null) {
                    val updated = current.copy(photoUrl = downloadUrl)
                    authRepository.updateUserProfile(updated)
                }
                _actionMessage.value = "Profile photo updated"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Failed to upload profile image")
                _actionMessage.value = "Photo upload failed: ${e.message}"
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    private suspend fun calculateTotalStudyHours(): Int {
        return try {
            val localUserId = userManager.userIdForDatabase
            if (localUserId != null) {
                val now = System.currentTimeMillis()
                val yearAgo = now - 365L * 24L * 60L * 60L * 1000L
                val sessions = studySessionDao.getSessionsBetweenDates(yearAgo, now, localUserId)
                    .firstOrNull().orEmpty()
                val totalMillis = sessions.sumOf { s ->
                    if (s.duration > 10_000) s.duration.toLong() else s.duration.toLong() * 60_000L
                }
                (totalMillis / 3_600_000L).toInt()
            } else {
                val uid = currentUserId ?: return 0
                val now = System.currentTimeMillis()
                val yearAgo = now - 365L * 24L * 60L * 60L * 1000L
                val mins = studyProgressDao.getTotalStudyTime(uid, yearAgo, now).firstOrNull() ?: 0
                mins / 60
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e, "Error calculating total study hours")
            0
        }
    }

    private suspend fun calculateTotalQuestions(): Int {
        return try {
            val stats = practiceRepository.getPracticeStats()
            when (stats) {
                is Resource.Success -> stats.data.questionsAttempted
                else -> 0
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e, "Error calculating total questions")
            0
        }
    }

    private suspend fun calculateTotalTests(): Int {
        return try {
            val stats = practiceRepository.getPracticeStats()
            when (stats) {
                is Resource.Success -> stats.data.testsTaken
                else -> 0
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e, "Error calculating total tests")
            0
        }
    }

    private suspend fun calculateStreak(): Int {
        return try {
            val uid = currentUserId ?: return 0
            val now = System.currentTimeMillis()
            val thirtyDaysAgo = now - 30L * 24L * 60L * 60L * 1000L
            studyProgressDao.getStreakCount(uid, thirtyDaysAgo, now).firstOrNull() ?: 0
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e, "Error calculating streak")
            0
        }
    }

    fun completeOnboarding(
        displayName: String,
        photoUrl: String?,
        examType: String,
        targetYear: Int?,
        attemptNumber: Int?,
        optionalSubject: String,
        preparationStage: String,
        dailyGoalMinutes: Int,
        weeklyGoalHours: Int
    ) {
        if (!updateInFlight.compareAndSet(false, true)) return

        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading
            _isRefreshing.value = true
            try {
                val userId = currentUserId ?: run {
                    _uiState.value = ProfileUiState.Error("User not logged in")
                    _onboardingState.value = OnboardingState.Error("User not logged in")
                    return@launch
                }

                val currentDomainProfile = withContext(Dispatchers.IO) {
                    profileRepository.getCurrentProfileDirectly()
                } ?: UserProfile(
                    userId = userId,
                    displayName = displayName.trim().ifBlank { "User" },
                    email = getAuthenticatedUserEmail().orEmpty(),
                    createdAt = System.currentTimeMillis(),
                    lastLogin = System.currentTimeMillis()
                )

                val updatedUserProfile = currentDomainProfile.copy(
                    displayName = displayName.trim().ifBlank { currentDomainProfile.displayName },
                    photoUrl = photoUrl ?: currentDomainProfile.photoUrl,
                    email = getAuthenticatedUserEmail() ?: currentDomainProfile.email,
                    examType = examType.trim().ifBlank { currentDomainProfile.examType },
                    targetYear = if ((targetYear ?: 0) <= 0) currentDomainProfile.targetYear else targetYear,
                    attemptNumber = attemptNumber ?: currentDomainProfile.attemptNumber,
                    optionalSubject = optionalSubject.trim().ifBlank { currentDomainProfile.optionalSubject },
                    preparationStage = preparationStage.trim().ifBlank { currentDomainProfile.preparationStage },
                    dailyGoalMinutes = if (dailyGoalMinutes > 0) dailyGoalMinutes else currentDomainProfile.dailyGoalMinutes,
                    weeklyGoalHours = if (weeklyGoalHours > 0) weeklyGoalHours else currentDomainProfile.weeklyGoalHours,
                    lastLogin = System.currentTimeMillis()
                )

                val attemptResult = authRepository.updateUserProfile(updatedUserProfile)
                if (attemptResult.isSuccess) {
                    val saved = attemptResult.getOrNull() ?: updatedUserProfile
                    _userProfile.value = userProfileMapper.mapToUiModel(saved)
                    checkOnboardingState(saved)
                    _actionMessage.value = "Profile setup complete!"
                    _uiState.value = ProfileUiState.Success
                } else {
                    val err = attemptResult.exceptionOrNull()?.message ?: "Failed to save profile"
                    _uiState.value = ProfileUiState.Error("Failed to save profile: $err")
                    _onboardingState.value = OnboardingState.Error("Failed to save profile: $err")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = ProfileUiState.Error("Failed to save profile: ${e.message}")
                _onboardingState.value = OnboardingState.Error("Failed to save profile: ${e.message}")
            } finally {
                _isRefreshing.value = false
                updateInFlight.set(false)
            }
        }
    }

    fun getAuthenticatedUserEmail(): String? {
        val fromAuth = authRepository.getCurrentUserEmail()
        if (!fromAuth.isNullOrBlank()) return fromAuth
        val currentEmail = _userProfile.value?.email
        if (!currentEmail.isNullOrBlank() &&
            !currentEmail.equals("default@upscmate.app", ignoreCase = true) &&
            !currentEmail.equals("user@example.com", ignoreCase = true)
        ) {
            return currentEmail
        }
        return null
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

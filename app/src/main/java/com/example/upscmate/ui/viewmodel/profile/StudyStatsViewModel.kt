package com.example.upscmate.ui.viewmodel.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.repository.AuthRepository // Added import
import com.example.upscmate.data.repository.practice.PracticeRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.data.repository.study.StudyProgressRepository
// import com.example.upscmate.domain.mapper.UserProfileMapper // May become unused
import com.example.upscmate.domain.model.practice.PracticeStats
import com.example.upscmate.domain.model.profile.UserProfile // Import UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

// StudyStats data class already defined in ProfileViewModel.kt
// If used elsewhere, it should be in its own file.
// data class StudyStats(
// val studyHours: Int = 0,
// val questionsAnswered: Int = 0,
// val testsCompleted: Int = 0,
// val streakDays: Int = 0
// )

@HiltViewModel
class StudyStatsViewModel @Inject constructor(
    private val studyProgressRepository: StudyProgressRepository,
    private val practiceRepository: PracticeRepository,
    private val profileRepository: ProfileRepository,
    // private val userProfileMapper: UserProfileMapper, // Keep for now, might remove
    private val authRepository: AuthRepository // Corrected type to AuthRepository
) : ViewModel() {

    private val _studyStats = MutableStateFlow(com.example.upscmate.ui.viewmodel.profile.StudyStats(studyHours = 0, questionsAnswered = 0, testsCompleted = 0, streakDays = 0)) // Use StudyStats from ProfileViewModel with explicit defaults
    val studyStats: StateFlow<com.example.upscmate.ui.viewmodel.profile.StudyStats> = _studyStats.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var lastStatsLoadTime = 0L
    private val CACHE_DURATION_MS = 60000L 
    
    init {
        loadStudyStats()
    }

    fun loadStudyStats() {
        // Compare with explicitly created default instance
        if (System.currentTimeMillis() - lastStatsLoadTime < CACHE_DURATION_MS && _studyStats.value != com.example.upscmate.ui.viewmodel.profile.StudyStats(studyHours = 0, questionsAnswered = 0, testsCompleted = 0, streakDays = 0)) {
            Timber.d("Study stats data is cached and not default, skipping reload")
            return
        }

        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                val stats = withContext(Dispatchers.IO) {
                    val hours = calculateTotalStudyHours()
                    val questions = calculateTotalQuestions()
                    val tests = calculateTotalTests()
                    val streak = calculateStreak()
                    com.example.upscmate.ui.viewmodel.profile.StudyStats(hours, questions, tests, streak)
                }

                if (_studyStats.value != stats) {
                    _studyStats.value = stats
                    Timber.d("Stats state updated")
                } else {
                    Timber.d("No change in stats, skipping update")
                }
                
                updateProfileWithStats(
                    stats.studyHours,
                    stats.questionsAnswered,
                    stats.testsCompleted,
                    stats.streakDays
                )

                lastStatsLoadTime = System.currentTimeMillis()
            } catch (e: Exception) {
                Timber.e(e, "Error loading study statistics")
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun updateProfileWithStats(
        hours: Int,
        questions: Int,
        tests: Int,
        streak: Int
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val currentProfile = profileRepository.getCurrentProfileDirectly() // Returns UserProfile?
                if (currentProfile == null) {
                    Timber.w("Cannot update profile with stats: current profile is null")
                    return@launch
                }

                if (currentProfile.totalStudyHours != hours ||
                    currentProfile.questionsAttempted != questions ||
                    currentProfile.testsCompleted != tests ||
                    currentProfile.streakDays != streak
                ) {
                    val updatedProfile = currentProfile.copy( // .copy() on UserProfile returns UserProfile
                        totalStudyHours = hours,
                        questionsAttempted = questions,
                        testsCompleted = tests,
                        streakDays = streak,
                        lastActive = System.currentTimeMillis()
                    )
                    
                    profileRepository.saveUserProfile(updatedProfile) // Changed to saveUserProfile
                    
                    // updatedProfile is already UserProfile domain model
                    val result = authRepository.updateUserProfile(updatedProfile) 
                    if (result.isSuccess) {
                        Timber.d("Profile stats synced to Firebase")
                    } else {
                        Timber.e("Failed to sync stats to Firebase: ${result.exceptionOrNull()?.message}")
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error updating profile with stats")
            }
        }
    }

    private suspend fun calculateTotalStudyHours(): Int {
        try {
            val currentTimeMillis = System.currentTimeMillis()
            // Using a broader range for total hours, or make it configurable if needed.
            val totalStudyTime = studyProgressRepository.getTotalStudyTime(0, currentTimeMillis).first()
            
            val result = when (totalStudyTime) {
                is Result.Success -> totalStudyTime.data / 60
                else -> 0
            }
            
            Timber.d("Fetched total study hours: $result")
            return result
        } catch (e: Exception) {
            Timber.e(e, "Error calculating total study hours")
            return 0
        }
    }

    private suspend fun calculateTotalQuestions(): Int {
        try {
            val stats = practiceRepository.getPracticeStats()
            return when (stats) {
                is com.example.upscmate.util.Resource.Success<*> -> {
                    val practiceStats = stats.data as? PracticeStats
                    practiceStats?.questionsAttempted ?: 0
                }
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
                is com.example.upscmate.util.Resource.Success<*> -> {
                    val practiceStats = stats.data as? PracticeStats
                    practiceStats?.testsTaken ?: 0
                }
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
                is Result.Success -> streakData.data
                else -> 0
            }
        } catch (e: Exception) {
            Timber.e(e, "Error calculating streak")
            return 0
        }
    }
}
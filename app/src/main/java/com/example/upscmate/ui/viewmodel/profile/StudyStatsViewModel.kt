package com.example.upscmate.ui.viewmodel.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.repository.practice.PracticeRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.data.repository.study.StudyProgressRepository
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.domain.model.practice.PracticeStats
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

/**
 * Data class for study statistics
 */
data class StudyStats(
    val studyHours: Int = 0,
    val questionsAnswered: Int = 0,
    val testsCompleted: Int = 0,
    val streakDays: Int = 0
)

/**
 * ViewModel for handling study statistics
 */
@HiltViewModel
class StudyStatsViewModel @Inject constructor(
    private val studyProgressRepository: StudyProgressRepository,
    private val practiceRepository: PracticeRepository,
    private val profileRepository: ProfileRepository,
    private val userProfileMapper: UserProfileMapper,
    private val authRepository: com.example.upscmate.data.repository.AuthRepository
) : ViewModel() {

    private val _studyStats = MutableStateFlow<StudyStats>(StudyStats())
    val studyStats: StateFlow<StudyStats> = _studyStats.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Cache timestamp to prevent frequent reloads
    private var lastStatsLoadTime = 0L
    private val CACHE_DURATION_MS = 60000L // 1 minute
    
    init {
        loadStudyStats()
    }

    /**
     * Load study statistics
     */
    fun loadStudyStats() {
        if (System.currentTimeMillis() - lastStatsLoadTime < CACHE_DURATION_MS) {
            Timber.d("Study stats data is cached, skipping reload")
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
                    StudyStats(hours, questions, tests, streak)
                }
                
                Timber.d("Stats calculated - hours: ${stats.studyHours}, " + 
                        "questions: ${stats.questionsAnswered}, " +
                        "tests: ${stats.testsCompleted}, " +
                        "streak: ${stats.streakDays}")

                // Only update if different to avoid UI recompositions
                if (_studyStats.value != stats) {
                    _studyStats.value = stats
                    Timber.d("Stats state updated")
                } else {
                    Timber.d("No change in stats, skipping update")
                }
                
                // Update profile stats in background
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
    
    /**
     * Force refresh the stats
     */
    fun refreshStats() {
        lastStatsLoadTime = 0
        loadStudyStats()
    }
    
    /**
     * Update profile with stats
     */
    private fun updateProfileWithStats(
        hours: Int,
        questions: Int,
        tests: Int,
        streak: Int
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Get profile entity directly from repository
                val profileEntity = profileRepository.getUserProfile().first() ?: return@launch

                // Only update if something has actually changed
                if (profileEntity.totalStudyHours != hours ||
                    profileEntity.questionsAttempted != questions ||
                    profileEntity.testsCompleted != tests ||
                    profileEntity.streakDays != streak
                ) {
                    // Create updated profile
                    val updatedProfile = profileEntity.copy(
                        totalStudyHours = hours,
                        questionsAttempted = questions,
                        testsCompleted = tests,
                        streakDays = streak,
                        lastActive = System.currentTimeMillis()
                    )
                    
                    // Save to repository
                    profileRepository.updateProfile(updatedProfile)
                    
                    // Sync to Firebase
                    try {
                        val domainProfile = userProfileMapper.mapToDomain(updatedProfile)
                        val result = authRepository.updateUserProfile(domainProfile)
                        if (result.isSuccess) {
                            Timber.d("Profile stats synced to Firebase")
                        } else {
                            Timber.e("Failed to sync stats to Firebase: ${result.exceptionOrNull()?.message}")
                        }
                    } catch (e: Exception) {
                        Timber.e(e, "Error syncing stats to Firebase")
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error updating profile with stats")
            }
        }
    }

    /**
     * Calculate total study hours
     */
    private suspend fun calculateTotalStudyHours(): Int {
        try {
            val currentTimeMillis = System.currentTimeMillis()
            val thirtyDaysAgo = currentTimeMillis - 30L * 24L * 60L * 60L * 1000L
            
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
            Timber.e(e, "Error calculating total study hours")
            return 0
        }
    }

    /**
     * Calculate total questions answered
     */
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

    /**
     * Calculate total tests completed
     */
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

    /**
     * Calculate current streak days
     */
    private suspend fun calculateStreak(): Int {
        try {
            val streakData = studyProgressRepository.getCurrentStreak().first()
            return when (streakData) {
                is Result.Success -> streakData.data ?: 0
                else -> 0
            }
        } catch (e: Exception) {
            Timber.e(e, "Error calculating streak")
            return 0
        }
    }
}
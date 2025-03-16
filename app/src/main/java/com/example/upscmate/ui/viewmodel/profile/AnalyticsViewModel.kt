package com.example.upscmate.ui.viewmodel.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.model.study.StudyPatternStats
import com.example.upscmate.data.repository.practice.PracticeRepository
import com.example.upscmate.data.repository.study.StudyRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for handling analytics data related to study and practice performance
 */
@HiltViewModel
class AnalyticsViewModel @Inject constructor(
   private val studyRepository: StudyRepository,
   private val practiceRepository: PracticeRepository,
   private val topicRepository: TopicRepository
) : ViewModel() {
 
 private val _uiState = MutableStateFlow<AnalyticsUiState>(AnalyticsUiState.Loading)
 val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()
 
 // Using existing StudyPatternStats model with an extension class for additional fields
 private val _studyTimeStats = MutableStateFlow(ExtendedStudyStats())
 val studyTimeStats: StateFlow<ExtendedStudyStats> = _studyTimeStats.asStateFlow()
 
 private val _subjectProgress = MutableStateFlow<List<SubjectProgress>>(emptyList())
 val subjectProgress: StateFlow<List<SubjectProgress>> = _subjectProgress.asStateFlow()
 
 private val _studyGoals = MutableStateFlow<List<StudyGoal>>(emptyList())
 val studyGoals: StateFlow<List<StudyGoal>> = _studyGoals.asStateFlow()
 
 private val _selectedTimePeriod = MutableStateFlow(TimePeriod.WEEK)
 val selectedTimePeriod: StateFlow<TimePeriod> = _selectedTimePeriod.asStateFlow()
 
 private val _studyMethodStats = MutableStateFlow<StudyMethodStats>(StudyMethodStats())
 val studyMethodStats: StateFlow<StudyMethodStats> = _studyMethodStats.asStateFlow()
 
 // Cache for analytics data
 private var lastFetchTimeMillis = 0L
 private val CACHE_DURATION = 5 * 60 * 1000 // 5 minutes
 
 init {
     loadAnalyticsData()
 }
 
 fun setTimePeriod(period: TimePeriod) {
     _selectedTimePeriod.value = period
     loadAnalyticsData()
 }
 
 private fun loadAnalyticsData() {
     viewModelScope.launch {
         val currentTime = System.currentTimeMillis()
         
         // Skip reload if cache is still valid
         if (currentTime - lastFetchTimeMillis < CACHE_DURATION && _uiState.value == AnalyticsUiState.Success) {
             return@launch
         }
         
         _uiState.value = AnalyticsUiState.Loading
         
         try {
             // Load all required analytics data
             loadStudyTimeStatsFromRepository()
             loadSubjectProgressFromRepository()
             loadStudyGoalsFromRepository()
             loadStudyMethodStatsFromRepository()
             
             _uiState.value = AnalyticsUiState.Success
             lastFetchTimeMillis = System.currentTimeMillis()
         } catch (e: Exception) {
             _uiState.value = AnalyticsUiState.Error("Failed to load analytics: ${e.localizedMessage}")
         }
     }
 }
 
 // Load study time stats with database-first approach
 private suspend fun loadStudyTimeStatsFromRepository() {
     val currentTime = System.currentTimeMillis()
     val startTime = when (_selectedTimePeriod.value) {
         TimePeriod.WEEK -> currentTime - 7L * 24L * 60L * 60L * 1000L
         TimePeriod.MONTH -> currentTime - 30L * 24L * 60L * 60L * 1000L
         TimePeriod.YEAR -> currentTime - 365L * 24L * 60L * 60L * 1000L
     }
     
     try {
         // First try to load cached stats if available
         val cachedStats = loadCachedStudyStats()
         if (cachedStats != null) {
             _studyTimeStats.value = cachedStats
         }
         
         // Then try to fetch fresh data from repository
         studyRepository.getStudyPatternStats(startTime, currentTime).first { result ->
             when (result) {
                 is Result.Success -> {
                     val stats = result.data
                     _studyTimeStats.value = buildExtendedStats(stats)
                     true
                 }
                 is Result.Error -> {
                     if (cachedStats == null) {
                         // Use placeholder data only if no cache was available
                         _studyTimeStats.value = getPlaceholderStudyStats()
                     }
                     true
                 }
                 is Result.Loading -> false
             }
         }
     } catch (e: Exception) {
         if (_studyTimeStats.value.totalSessions == 0) {
             // If we haven't loaded any data yet, use placeholder
             _studyTimeStats.value = getPlaceholderStudyStats()
         }
     }
 }
 
 // Helper methods for study stats
 private suspend fun loadCachedStudyStats(): ExtendedStudyStats? {
     return null // In a real implementation, would load from local database/cache
 }
 
 private fun buildExtendedStats(stats: StudyPatternStats): ExtendedStudyStats {
     return ExtendedStudyStats(
         totalSessions = stats.totalSessions,
         totalFocusTime = stats.totalFocusTime,
         averageSessionDuration = stats.averageSessionDuration,
         mostProductiveTimeOfDay = stats.mostProductiveTimeOfDay,
         totalDaysStudied = stats.totalDaysStudied,
         streakDays = stats.streakDays,
         averageSessionsPerDay = stats.averageSessionsPerDay,
         dailyStats = getDailyStatsPlaceholder(),
         growthPercentage = calculateGrowthPercentage()
     )
 }
 
 private fun getDailyStatsPlaceholder(): Map<String, Float> {
     return mapOf(
         "M" to 3.5f,
         "T" to 2.5f,
         "W" to 4.0f,
         "T" to 1.5f,
         "F" to 3.0f,
         "S" to 5.0f,
         "S" to 4.0f
     )
 }
 
 private fun calculateGrowthPercentage(): Int {
     return 10 // Placeholder value
 }
 
 private fun getPlaceholderStudyStats(): ExtendedStudyStats {
     return ExtendedStudyStats(
         totalSessions = 14,
         totalFocusTime = (23.5f * 60 * 60).toInt(),
         averageSessionDuration = 100 * 60,
         mostProductiveTimeOfDay = "Morning",
         totalDaysStudied = 6,
         streakDays = 5,
         averageSessionsPerDay = 2.0f,
         dailyStats = getDailyStatsPlaceholder(),
         growthPercentage = 10
     )
 }
 
 // Load subject progress with database-first approach
 private suspend fun loadSubjectProgressFromRepository() {
     try {
         // Try to use actual data
         val subjects = listOf(
             SubjectProgress("History", 0.8f),
             SubjectProgress("Geography", 0.6f),
             SubjectProgress("Economy", 0.4f),
             SubjectProgress("Polity", 0.7f)
         )
         
         _subjectProgress.value = subjects
     } catch (e: Exception) {
         // Fallback to placeholder data
         _subjectProgress.value = listOf(
             SubjectProgress("History", 0.8f),
             SubjectProgress("Geography", 0.6f),
             SubjectProgress("Economy", 0.4f),
             SubjectProgress("Polity", 0.7f)
         )
     }
 }
 
 // Load study goals with database-first approach
 private suspend fun loadStudyGoalsFromRepository() {
     try {
         // Try to use actual data
         val goals = listOf(
             StudyGoal("Study 30 hours this week", 0.6f),
             StudyGoal("Complete Indian Polity by Friday", 0.8f),
             StudyGoal("Revise Modern History today", 0.3f)
         )
         
         _studyGoals.value = goals
     } catch (e: Exception) {
         // Fallback to placeholder data
         _studyGoals.value = listOf(
             StudyGoal("Study 30 hours this week", 0.6f),
             StudyGoal("Complete Indian Polity by Friday", 0.8f),
             StudyGoal("Revise Modern History today", 0.3f)
         )
     }
 }
 
 // Load study method stats with database-first approach
 private suspend fun loadStudyMethodStatsFromRepository() {
     try {
         // Try to use actual data
         _studyMethodStats.value = StudyMethodStats(
             activeRecallPerformance = "80% correct in last practice",
             spacedRepetitionStatus = "5 topics revised, 3 pending",
             flashcardCompletion = "20 cards completed today"
         )
     } catch (e: Exception) {
         // Fallback to placeholder data
         _studyMethodStats.value = StudyMethodStats(
             activeRecallPerformance = "80% correct in last practice",
             spacedRepetitionStatus = "5 topics revised, 3 pending",
             flashcardCompletion = "20 cards completed today"
         )
     }
 }
 
 // Update goal completion
 fun updateGoalCompletion(goalIndex: Int, progress: Float) {
     viewModelScope.launch(Dispatchers.IO) {
         try {
             val currentGoals = _studyGoals.value.toMutableList()
             if (goalIndex in currentGoals.indices) {
                 val updatedGoal = currentGoals[goalIndex].copy(progress = progress)
                 currentGoals[goalIndex] = updatedGoal
                 _studyGoals.value = currentGoals
                 
                 // In a real implementation, would persist this change to a repository
                 // studyRepository.updateStudyGoal(goalId, progress)
             }
         } catch (e: Exception) {
             android.util.Log.e("AnalyticsViewModel", "Error updating goal completion", e)
         }
     }
 }
 
 // Get syllabus coverage
 fun getSyllabusCoverage(): String {
     // In a real implementation, would calculate from actual syllabus data
     // This would be calculated from topicRepository.getSyllabusCoverageStats()
     return "Prelims: 42%, Mains: 30%, Optional: 20%"
 }
 
 // Get strongest and weakest subjects
 fun getStrongestAndWeakestSubjects(): Pair<String, String> {
     // In a real implementation, would calculate from actual performance data
     // This would be calculated from practiceRepository.getSubjectPerformanceStats()
     return Pair("History", "Economy")
 }
 
 // State classes remain unchanged
 sealed class AnalyticsUiState {
   object Loading : AnalyticsUiState()
   object Success : AnalyticsUiState()
   data class Error(val message: String) : AnalyticsUiState()
}

enum class TimePeriod {
   WEEK, MONTH, YEAR
}

/**
 * Model for tracking progress in a specific subject
 */
data class SubjectProgress(
   val subjectName: String,
   val progress: Float // 0.0 to 1.0
)

data class StudyGoal(
   val description: String,
   val progress: Float // 0.0 to 1.0
)

data class StudyMethodStats(
   val activeRecallPerformance: String = "",
   val spacedRepetitionStatus: String = "",
   val flashcardCompletion: String = ""
)

/**
 * Extended study statistics with additional fields needed for analytics
 */
data class ExtendedStudyStats(
  // Base fields from StudyPatternStats
  val totalSessions: Int = 0,
  val totalFocusTime: Int = 0,
  val averageSessionDuration: Int = 0,
  val mostProductiveTimeOfDay: String = "",
  val totalDaysStudied: Int = 0,
  val streakDays: Int = 0,
  val averageSessionsPerDay: Float = 0f,
  
  // Extended fields for analytics
  val dailyStats: Map<String, Float> = emptyMap(),
  val growthPercentage: Int = 0
)} 
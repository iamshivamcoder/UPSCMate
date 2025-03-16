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
         TimePeriod.YEAR -> {
             // Calculate start of current year instead of just 365 days back
             val calendar = java.util.Calendar.getInstance()
             calendar.timeInMillis = currentTime
             val year = calendar.get(java.util.Calendar.YEAR)
             calendar.clear()
             calendar.set(year, 0, 1, 0, 0, 0) // January 1st of current year
             calendar.timeInMillis
         }
     }
     
     try {
         // Then try to fetch fresh data from repository
         studyRepository.getStudyPatternStats(startTime, currentTime).first { result ->
             when (result) {
                 is Result.Success -> {
                     val stats = result.data
                     _studyTimeStats.value = buildExtendedStats(stats)
                     android.util.Log.d("AnalyticsViewModel", "Loaded real study stats: $stats")
                     true
                 }
                 is Result.Error -> {
                     // Use placeholder data as fallback
                     _studyTimeStats.value = getPlaceholderStudyStats()
                     android.util.Log.d("AnalyticsViewModel", "Using placeholder study stats: ${result.exception.message}")
                     true
                 }
                 is Result.Loading -> false
             }
         }
     } catch (e: Exception) {
         android.util.Log.e("AnalyticsViewModel", "Error loading study stats", e)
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
         // Use available methods to calculate subject progress
         val subjects = mutableListOf<SubjectProgress>()
         
         // Get all the main subjects from the repository
         val mainSubjects = listOf("History", "Geography", "Economics", "Polity", "Science")
         
         // For each subject, get completion stats from the repository
         for (subject in mainSubjects) {
             try {
                 val subjectEntity = topicRepository.getTopicByName(subject)
                 if (subjectEntity != null) {
                     val completedCount = topicRepository.getCompletedTopicsCount(subjectEntity.id)
                     val totalCount = topicRepository.getChildCountForParent(subjectEntity.id)
                     
                     val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f
                     subjects.add(SubjectProgress(subject, progress))
                     android.util.Log.d("AnalyticsViewModel", "Subject $subject: $completedCount/$totalCount = $progress")
                 }
             } catch (e: Exception) {
                 android.util.Log.e("AnalyticsViewModel", "Error calculating progress for $subject", e)
             }
         }
         if (subjects.isNotEmpty()) {
             _subjectProgress.value = subjects
             android.util.Log.d("AnalyticsViewModel", "Using real subject progress data")
         } else {
             // Fallback to placeholder data if no subjects found
             usePlaceholderSubjectData()
             android.util.Log.d("AnalyticsViewModel", "No subjects found, using placeholder data")
         }
     } catch (e: Exception) {
         android.util.Log.e("AnalyticsViewModel", "Error loading subjects", e)
         usePlaceholderSubjectData()
     }
 }
 
 private fun usePlaceholderSubjectData() {
     // Fallback to placeholder data
     _subjectProgress.value = listOf(
         SubjectProgress("History", 0.8f),
         SubjectProgress("Geography", 0.6f),
         SubjectProgress("Economy", 0.4f),
         SubjectProgress("Polity", 0.7f)
     )
 }
 
 // Load study goals with database-first approach
 private suspend fun loadStudyGoalsFromRepository() {
     try {
         // Try to get recent study sessions
         val recentSessionsResult = studyRepository.getRecentSessions(5).first()
         android.util.Log.d("AnalyticsViewModel", "Fetched recent sessions: $recentSessionsResult")
         
         val goals = mutableListOf<StudyGoal>()
         
         // Convert recent sessions to goals
         if (recentSessionsResult is Result.Success && recentSessionsResult.data.isNotEmpty()) {
             val sessions = recentSessionsResult.data
             for (session in sessions.take(3)) { // Take up to 3 sessions
                 // Calculate progress as (current time - start time) / duration if ongoing
                 val progress = if (session.completed) 1.0f else session.progressPercentage
                 goals.add(StudyGoal("${session.sessionType} session", progress))
             }
             android.util.Log.d("AnalyticsViewModel", "Created ${goals.size} goals from sessions")
         }
         
         // Add any pending topics as goals if we have less than 3
         if (goals.size < 3) {
             try {
                 val pendingTopics = topicRepository.getInProgressTopics(3 - goals.size)
                     .first()
                 
                 for (topic in pendingTopics) {
                     val progress = (topic.prelimsProgress + topic.mainsProgress) / 2
                     goals.add(StudyGoal("Complete ${topic.name}", progress))
                 }
             } catch (e: Exception) {
                 android.util.Log.e("AnalyticsViewModel", "Error loading pending topics", e)
             }
         }
         
         // If we have goals, use them, otherwise fallback to placeholders
         if (goals.isNotEmpty()) {
             _studyGoals.value = goals
             android.util.Log.d("AnalyticsViewModel", "Using real study goals data")
         } else {
             usePlaceholderGoals()
         }
     } catch (e: Exception) {
         android.util.Log.e("AnalyticsViewModel", "Error loading study goals", e)
         usePlaceholderGoals()
     }
 }
 
 private fun usePlaceholderGoals() {
     // Fallback to placeholder data
     _studyGoals.value = listOf(
         StudyGoal("Study 30 hours this week", 0.6f),
         StudyGoal("Complete Indian Polity by Friday", 0.8f),
         StudyGoal("Revise Modern History today", 0.3f)
     )
     android.util.Log.d("AnalyticsViewModel", "Using placeholder study goals")
 }
 
 // Load study method stats with database-first approach
 private suspend fun loadStudyMethodStatsFromRepository() {
     try {
         // Calculate real active recall performance from practice repository
         val practiceStatsResult = practiceRepository.getPracticeStats()
         var activeRecallMsg = "No practice data yet"
         var spacedRepMsg = "No revision data yet"
         
         when (practiceStatsResult) {
             is com.example.upscmate.util.Resource.Success<*> -> {
                 val data = practiceStatsResult.data
                 if (data is com.example.upscmate.domain.model.practice.PracticeStats) {
                     val accuracy = if (data.questionsAttempted > 0) {
                         (data.correctAnswers * 100f / data.questionsAttempted).toInt()
                     } else 0
                     activeRecallMsg = "$accuracy% correct in ${data.questionsAttempted} questions"
                 }
             }
             else -> android.util.Log.d("AnalyticsViewModel", "No practice stats available")
         }
         
         // Try to get topic revision data
         val latestTopics = topicRepository.getStudiedTopics(0L, 0.1f).first()
         if (latestTopics.isNotEmpty()) {
             val revised = latestTopics.count { it.revisionCount > 0 }
             val pending = latestTopics.count { it.status == com.example.upscmate.data.database.entity.syllabus.TopicStatus.IN_PROGRESS }
             spacedRepMsg = "$revised topics revised, $pending pending"
         }
         
         // Set the stats with available real data
         _studyMethodStats.value = StudyMethodStats(
             activeRecallPerformance = activeRecallMsg,
             spacedRepetitionStatus = spacedRepMsg,
             flashcardCompletion = "20 cards completed today" // Could be enhanced in future
         )
     } catch (e: Exception) {
         android.util.Log.e("AnalyticsViewModel", "Error loading study method stats", e)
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
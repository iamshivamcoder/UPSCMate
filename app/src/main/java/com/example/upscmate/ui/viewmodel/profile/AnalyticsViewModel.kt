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
  
  init {
      loadAnalyticsData()
  }
  
  fun setTimePeriod(period: TimePeriod) {
      _selectedTimePeriod.value = period
      loadAnalyticsData()
  }
  
  private fun loadAnalyticsData() {
      viewModelScope.launch {
          _uiState.value = AnalyticsUiState.Loading
          
          try {
              // Load all required analytics data
              loadStudyTimeStats()
              loadSubjectProgress()
              loadStudyGoals()
              loadStudyMethodStats()
              
              _uiState.value = AnalyticsUiState.Success
          } catch (e: Exception) {
              _uiState.value = AnalyticsUiState.Error("Failed to load analytics: ${e.localizedMessage}")
          }
      }
  }
  
  private suspend fun loadStudyTimeStats() {
      val currentTime = System.currentTimeMillis()
      val startTime = when (_selectedTimePeriod.value) {
          TimePeriod.WEEK -> currentTime - 7 * 24 * 60 * 60 * 1000
          TimePeriod.MONTH -> currentTime - 30 * 24 * 60 * 60 * 1000
          TimePeriod.YEAR -> currentTime - 365 * 24 * 60 * 60 * 1000
      }
      
      // In a real implementation, would fetch actual data from study repository
      try {
          // For now, using placeholder data
          val dailyHours = mapOf(
              "M" to 3.5f,
              "T" to 2.5f,
              "W" to 4.0f,
              "T" to 1.5f,
              "F" to 3.0f,
              "S" to 5.0f,
              "S" to 4.0f
          )
          
          _studyTimeStats.value = ExtendedStudyStats(
              // Base StudyPatternStats fields
              totalSessions = 14,
              totalFocusTime = (23.5f * 60 * 60).toInt(), // Convert hours to seconds
              averageSessionDuration = 100 * 60, // 100 minutes in seconds
              mostProductiveTimeOfDay = "Morning",
              totalDaysStudied = 6,
              streakDays = 5,
              averageSessionsPerDay = 2.0f,
              
              // Extended fields
              dailyStats = dailyHours,
              growthPercentage = 10
          )
      } catch (e: Exception) {
          android.util.Log.e("AnalyticsViewModel", "Error loading study time stats", e)
          throw e
      }
  }
  
  private suspend fun loadSubjectProgress() {
      // In a real implementation, would fetch actual data from topic repository
      try {
          // This would be a real repository call in a complete implementation
          // val subjects = topicRepository.getSubjectProgressList()
          
          // For now, using placeholder data
          val subjects = listOf(
              SubjectProgress("History", 0.8f),
              SubjectProgress("Geography", 0.6f),
              SubjectProgress("Economy", 0.4f),
              SubjectProgress("Polity", 0.7f)
          )
          
          _subjectProgress.value = subjects
      } catch (e: Exception) {
          android.util.Log.e("AnalyticsViewModel", "Error loading subject progress", e)
          throw e
      }
  }
  
  private suspend fun loadStudyGoals() {
      // In a real implementation, would fetch actual goals from repository
      try {
          // This would be a real repository call in a complete implementation
          // val goals = studyRepository.getActiveStudyGoals()
          
          // For now, using placeholder data
          val goals = listOf(
              StudyGoal("Study 30 hours this week", 0.6f),
              StudyGoal("Complete Indian Polity by Friday", 0.8f),
              StudyGoal("Revise Modern History today", 0.3f)
          )
          
          _studyGoals.value = goals
      } catch (e: Exception) {
          android.util.Log.e("AnalyticsViewModel", "Error loading study goals", e)
          throw e
      }
  }
  
  private suspend fun loadStudyMethodStats() {
      // In a real implementation, would fetch actual stats from repositories
      try {
          // This would be a real repository call in a complete implementation
          // val stats = studyRepository.getStudyMethodStats()
          
          // For now, using placeholder data
          _studyMethodStats.value = StudyMethodStats(
              activeRecallPerformance = "80% correct in last practice",
              spacedRepetitionStatus = "5 topics revised, 3 pending",
              flashcardCompletion = "20 cards completed today"
          )
      } catch (e: Exception) {
          android.util.Log.e("AnalyticsViewModel", "Error loading study method stats", e)
          throw e
      }
  }
  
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
  
  fun getSyllabusCoverage(): String {
      // In a real implementation, would calculate from actual syllabus data
      // This would be calculated from topicRepository.getSyllabusCoverageStats()
      return "Prelims: 42%, Mains: 30%, Optional: 20%"
  }
  
  fun getStrongestAndWeakestSubjects(): Pair<String, String> {
      // In a real implementation, would calculate from actual performance data
      // This would be calculated from practiceRepository.getSubjectPerformanceStats()
      return Pair("History", "Economy")
  }
}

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
)
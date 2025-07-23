package com.example.upscmate.ui.viewmodel.syllabus

import com.example.upscmate.analytics.ErrorLogger
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.dao.study.StudyProgressDao
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.dao.syllabus.MainsSubjectDao
import com.example.upscmate.data.database.dao.syllabus.OptionalSubjectDao
import com.example.upscmate.data.database.dao.syllabus.PreliminarySubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.manager.UserManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

/**
 * ViewModel for the "My Progress" screen that tracks progress across all syllabus components
 */
@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val studySessionDao: StudySessionDao,
    private val studyProgressDao: StudyProgressDao,
    private val preliminarySubjectDao: PreliminarySubjectDao,
    private val mainsSubjectDao: MainsSubjectDao,
    private val optionalSubjectDao: OptionalSubjectDao,
    private val topicDao: TopicDao,
    private val userManager: UserManager,
    private val errorLogger: ErrorLogger
) : ViewModel() {

    // UI state for progress screen
    data class ProgressUiState(
        val isLoading: Boolean = true,
        // Key metrics
        val weeklyStudyHours: Int = 0,
        val currentStreak: Int = 0,
        val totalTopics: Int = 0,
        val completedTopics: Int = 0,
        // Category-wise progress
        val subjectProgress: Map<String, Float> = emptyMap(),
        // Category-wise colors
        val categoryColors: List<androidx.compose.ui.graphics.Color> = emptyList(),
        // Category data for pie chart
        val categoryProgress: List<Pair<String, Float>> = emptyList(),
        // Study patterns by day
        val weeklyStudyPattern: Map<String, Int> = emptyMap(),
        val weeklyHours: List<Int> = emptyList(),
        val weekDays: List<String> = emptyList(),
        // Error state
        val error: String? = null,
        // Flag for refresh status
        val refreshing: Boolean = false
    )

    private val _uiState = MutableStateFlow(ProgressUiState())
    val uiState: StateFlow<ProgressUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            loadAllProgressData()
        }
    }

    // Function to refresh data when requested by the user
    fun refreshData() {
        viewModelScope.launch {
            _uiState.update { it.copy(refreshing = true, error = null) }
            try {
                loadAllProgressData()
                _uiState.update { it.copy(refreshing = false) }
            } catch (e: Exception) {
                errorLogger.logError(e)
                _uiState.update { it.copy(
                    refreshing = false,
                    error = "Error refreshing data: ${e.message}" 
                )}
            }
        }
    }

    private suspend fun loadAllProgressData() {
        try {
            // 1. Get all data separately to avoid API level issues with combine
            val weeklyStudyHours = getWeeklyStudyTime().first()
            val currentStreak = getCurrentStreak().first()
            val topicsProgress = getTopicsProgress().first()
            val subjectProgress = getCategoryWiseProgress().first()
            val weeklyPattern = getWeeklyStudyPattern().first()
            val categoryData = getPrelimsCategoryData().first()
                
            // Process weekly study pattern data into the format needed by the UI
            val sortedDays = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
            val weeklyHours = sortedDays.map { day -> weeklyPattern[day] ?: 0 }
            val weekDays = sortedDays.map { it.take(3) } // "Mon", "Tue", etc.

            // Assign colors to categories based on subject matter
            // Using fixed color values since ThemeConfig.AppColors needs a Composable context
            val categoryColors = listOf(
                Color(0xFF795548), // History - brown
                Color(0xFF009688), // Geography - teal 
                Color(0xFF3F51B5), // Polity - indigo
                Color(0xFFFF9800), // Economy - orange
                Color(0xFF4CAF50), // Environment - green
                Color(0xFF9C27B0)  // Science & Tech - purple
            )

            // 2. Update the UI state with all progress metrics
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = false,
                    weeklyStudyHours = weeklyStudyHours,
                    currentStreak = currentStreak,
                    totalTopics = topicsProgress.first,
                    completedTopics = topicsProgress.second,
                    subjectProgress = subjectProgress,
                    categoryProgress = categoryData,
                    categoryColors = categoryColors,
                    weeklyStudyPattern = weeklyPattern,
                    weeklyHours = weeklyHours,
                    weekDays = weekDays,
                    error = null
                )
            }
        } catch (e: Exception) {
            errorLogger.logError(e)
            _uiState.update { 
                it.copy(
                    isLoading = false, 
                    error = "Error loading progress data: ${e.message}"
                ) 
            }
        }
    }

    // Get total study hours this week
    private fun getWeeklyStudyTime(): Flow<Int> {
        // Calculate time range for this week (last 7 days)
        val currentTimeMillis = System.currentTimeMillis()
        val oneWeekAgo = currentTimeMillis - 7 * 24 * 60 * 60 * 1000 // 7 days in milliseconds

        // Get study sessions between one week ago and now
        return studySessionDao.getSessionsBetweenDates(
            oneWeekAgo,
            currentTimeMillis,
            userManager.userIdForDatabase
        ).map { sessions ->
            // Total hours = total minutes / 60
            (sessions.sumOf { it.duration } / 60).toInt()
        }
    }

    // Get current streak of consecutive days with study sessions
    private fun getCurrentStreak(): Flow<Int> {
        val currentTimeMillis = System.currentTimeMillis()
        val thirtyDaysAgo = currentTimeMillis - 30 * 24 * 60 * 60 * 1000L // 30 days in milliseconds

        return studyProgressDao.getStreakCount(
            userManager.currentUserId ?: "demo_user_11",
            thirtyDaysAgo,
            currentTimeMillis
        )
    }

    // Get total and completed topics count
    private fun getTopicsProgress(): Flow<Pair<Int, Int>> {
        return combine(
            preliminarySubjectDao.getAllPreliminarySubjects(),
            mainsSubjectDao.getAllMainsSubjects(),
            optionalSubjectDao.getAllOptionalSubjects()
        ) { prelimsSubjects, mainsSubjects, optionalSubjects ->
            var totalTopics = 0
            var completedTopics = 0

            // Count topics from preliminary subjects
            prelimsSubjects.forEach { subject ->
                totalTopics += subject.totalTopics
                completedTopics += subject.completedTopics
            }

            // Count topics from mains subjects
            mainsSubjects.forEach { subject ->
                totalTopics += subject.totalSections
                completedTopics += subject.completedSections
            }

            // Count topics from optional subjects
            optionalSubjects.forEach { subject ->
                totalTopics += subject.totalTopics
                completedTopics += subject.completedTopics
            }

            Pair(totalTopics, completedTopics)
        }
    }

    // Get progress percentage by subject category
    private fun getCategoryWiseProgress(): Flow<Map<String, Float>> {
        return combine(
            preliminarySubjectDao.getAllPreliminarySubjects(),
            mainsSubjectDao.getAllMainsSubjects(),
            optionalSubjectDao.getAllOptionalSubjects()
        ) { prelimsSubjects, mainsSubjects, optionalSubjects ->
            val progressMap = mutableMapOf<String, Float>()

            // Add preliminary subjects progress with standardized names
            prelimsSubjects.forEach { subject ->
                val progress = if (subject.totalTopics > 0) {
                    subject.completedTopics.toFloat() / subject.totalTopics
                } else 0f
                val name = when (subject.name) {
                    "History" -> "Prelims History"
                    "Geography" -> "Prelims Geography" 
                    "Polity" -> "Prelims Polity"
                    "Economy" -> "Prelims Economy"
                    "Environment" -> "Prelims Environment"
                    "Science & Technology" -> "Prelims S&T"
                    "Current Affairs" -> "Prelims Current Affairs"
                    "CSAT" -> "Prelims CSAT"
                    else -> "Prelims ${subject.name}"
                }
                progressMap[name] = progress
            }

            // Add mains subjects progress
            mainsSubjects.forEach { subject ->
                val progress = if (subject.totalSections > 0) {
                    subject.completedSections.toFloat() / subject.totalSections
                } else 0f
                progressMap[subject.name] = progress
            }

            // Add optional subjects progress
            optionalSubjects.forEach { subject ->
                val progress = if (subject.totalTopics > 0) {
                    subject.completedTopics.toFloat() / subject.totalTopics
                } else 0f
                // Prefix optional papers to distinguish them
                val name = if (subject.name.startsWith("Optional")) {
                    subject.name
                } else {
                    "Optional ${subject.name}"
                }
                progressMap[name] = progress
            }

            progressMap
        }
    }

    // Get category-wise data for pie chart (preliminary subject breakdown)
    private fun getPrelimsCategoryData(): Flow<List<Pair<String, Float>>> {
        return preliminarySubjectDao.getAllPreliminarySubjects().map { subjects ->
            val categories = mutableListOf<Pair<String, Float>>()

            subjects.forEach { subject ->
                if (subject.name == "History" || 
                    subject.name == "Geography" || 
                    subject.name == "Polity" || 
                    subject.name == "Economy" || 
                    subject.name == "Environment" || 
                    subject.name == "Science & Technology") {

                    val progress = if (subject.totalTopics > 0) {
                        subject.completedTopics.toFloat() / subject.totalTopics
                    } else 0f

                    categories.add(subject.name to progress)
                }
            }

            // If we don't have enough categories, add some default ones
            val defaultCategories = listOf(
                "History" to 0.0f,
                "Geography" to 0.0f,
                "Polity" to 0.0f,
                "Economy" to 0.0f,
                "Environment" to 0.0f,
                "Science & Technology" to 0.0f
            )

            if (categories.size < 6) {
                val existingNames = categories.map { it.first }
                defaultCategories.forEach { category ->
                    if (category.first !in existingNames) {
                        categories.add(category)
                    }
                }
            }

            categories
        }
    }

    // Get study time pattern for each day of the week
    private fun getWeeklyStudyPattern(): Flow<Map<String, Int>> {
        val daysOfWeek = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
        val currentTimeMillis = System.currentTimeMillis()
        val oneWeekAgo = currentTimeMillis - 7 * 24 * 60 * 60 * 1000 // 7 days in milliseconds

        return studyProgressDao.getProgressRange(
            oneWeekAgo,
            currentTimeMillis,
            userManager.currentUserId ?: "demo_user_11"
        ).map { dailyProgressList ->
            val pattern = mutableMapOf<String, Int>()
            
            // Initialize all days with 0
            daysOfWeek.forEach { day -> pattern[day] = 0 }
            
            // Fill in actual data from daily progress
            dailyProgressList.forEach { progress ->
                // Use calendar instead of LocalDateTime for API compatibility
                val calendar = Calendar.getInstance()
                calendar.timeInMillis = progress.date
                
                // Get day of week as a string (0 = Sunday, 1 = Monday, etc.)
                val dayIndex = (calendar.get(Calendar.DAY_OF_WEEK) - 2 + 7) % 7 // Convert to 0-6 (Mon-Sun)
                val dayName = daysOfWeek[dayIndex]
                
                pattern[dayName] = progress.totalStudyTime / 60  // Convert minutes to hours
            }
            
            pattern
        }
    }

    // Function to mark a topic as completed
    fun markTopicCompleted(topicId: Long) {
        viewModelScope.launch {
            topicDao.updateTopicStatus(topicId, TopicStatus.COMPLETED)
            updateParentSubjectProgress(topicId)
            // Refresh data after updating progress
            loadAllProgressData()
        }
    }

    // Update the progress of the parent subject when a topic is completed
    private suspend fun updateParentSubjectProgress(topicId: Long) {
        val topic = topicDao.getTopicById(topicId) ?: return
        val subjectId = topic.subjectId
        
        // Check which type of subject this topic belongs to
        // First check preliminary subjects
        preliminarySubjectDao.getPreliminarySubjectById(subjectId).firstOrNull()?.let { subject ->
            val completedCount = topicDao.getCompletedTopicsCount(subjectId)
            preliminarySubjectDao.updateCompletedTopicsCount(subjectId, completedCount)
            return
        }
        
        // Try optional subjects if not preliminary
        optionalSubjectDao.getOptionalSubjectById(subjectId).firstOrNull()?.let { subject ->
            val completedCount = topicDao.getCompletedTopicsCount(subjectId)
            optionalSubjectDao.updateCompletedTopicsCount(subjectId, completedCount)
            return
        }
        
        // If not preliminary or optional, it must be a mains subject
        try {
            val completedCount = topicDao.getCompletedTopicsCount(subjectId)
            mainsSubjectDao.updateCompletedSectionsCount(subjectId, completedCount)
        } catch (e: Exception) {
            errorLogger.logError(e)
            // Log error and handle the exception gracefully
            // In a real app, you might want to log this or show a notification
        }
    }

    // Function to return study data for display in UI components
    fun getStudyData() = _uiState.value.run {
        com.example.upscmate.ui.screens.syllabus.progress.StudyData(
            weeklyStudyHours = weeklyStudyHours,
            totalTopicsCovered = completedTopics,
            totalTopics = totalTopics,
            streakDays = currentStreak,
            weeklyHours = weeklyHours,
            weekDays = weekDays
        )
    }
}

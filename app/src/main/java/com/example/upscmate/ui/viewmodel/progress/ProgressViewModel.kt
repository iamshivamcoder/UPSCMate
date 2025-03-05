package com.example.upscmate.ui.viewmodel.progress

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.dao.study.StudyProgressDao
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.dao.syllabus.MainsSubjectDao
import com.example.upscmate.data.database.dao.syllabus.OptionalSubjectDao
import com.example.upscmate.data.database.dao.syllabus.PreliminarySubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.study.DailyProgressEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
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
    private val topicDao: TopicDao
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
        // Study patterns by day
        val weeklyStudyPattern: Map<String, Int> = emptyMap()
    )

    private val _uiState = MutableStateFlow(ProgressUiState())
    val uiState: StateFlow<ProgressUiState> = _uiState.asStateFlow()
    
    // Default user ID - assuming single user for now
    private val userId: Long = 1L

    init {
        viewModelScope.launch {
            loadAllProgressData()
        }
    }

    private suspend fun loadAllProgressData() {
        // 1. Combine data from multiple sources
        combine(
            getWeeklyStudyTime(),
            getCurrentStreak(),
            getTopicsProgress(),
            getCategoryWiseProgress(),
            getWeeklyStudyPattern()
        ) { weeklyStudyHours, currentStreak, topicsProgress, categoryProgress, weeklyPattern ->
            // 2. Update the UI state with all progress metrics
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = false,
                    weeklyStudyHours = weeklyStudyHours,
                    currentStreak = currentStreak,
                    totalTopics = topicsProgress.first,
                    completedTopics = topicsProgress.second,
                    subjectProgress = categoryProgress,
                    weeklyStudyPattern = weeklyPattern
                )
            }
        }.collect {}
    }

    // Get total study hours this week
    @RequiresApi(Build.VERSION_CODES.O)
    private fun getWeeklyStudyTime(): Flow<Int> {
        // Calculate the start of the current week (Sunday)
        val startOfWeek = LocalDate.now().minusDays(LocalDate.now().dayOfWeek.value.toLong())
            .atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        val currentTime = LocalDate.now().atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()

        // Get study sessions between the start of the week and now
        return studySessionDao.getSessionsBetweenDates(startOfWeek, currentTime).map { sessions ->
            // Total hours = total minutes / 60
            (sessions.sumOf { it.duration } / 60).toInt()
        }
    }

    // Get current streak of consecutive days with study sessions
    @RequiresApi(Build.VERSION_CODES.O)
    private fun getCurrentStreak(): Flow<Int> {
        val currentDate = LocalDate.now()
        val endDate = currentDate.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        val startDate = currentDate.minusDays(30).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        
        return studyProgressDao.getStreakCount(userId, startDate, endDate)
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

            // Add preliminary subjects progress
            prelimsSubjects.forEach { subject ->
                val progress = if (subject.totalTopics > 0) {
                    subject.completedTopics.toFloat() / subject.totalTopics
                } else 0f
                progressMap[subject.name] = progress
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
                progressMap[subject.name] = progress
            }

            progressMap
        }
    }

    // Get study time pattern for each day of the week
    @RequiresApi(Build.VERSION_CODES.O)
    private fun getWeeklyStudyPattern(): Flow<Map<String, Int>> {
        val daysOfWeek = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
        val currentDate = LocalDate.now()
        
        // Get first day of week (previous Sunday)
        val startDate = currentDate.minusDays(currentDate.dayOfWeek.value.toLong())
        val startTimestamp = startDate.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        val endTimestamp = LocalDate.now().atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        
        return studyProgressDao.getProgressRange(startTimestamp, endTimestamp, userId).map { dailyProgressList ->
            val pattern = mutableMapOf<String, Int>()
            
            // Initialize all days with 0
            daysOfWeek.forEach { day -> pattern[day] = 0 }
            
            // Fill in actual data from daily progress
            dailyProgressList.forEach { progress ->
                val localDateTime = LocalDateTime.ofEpochSecond(progress.date / 1000, 0, ZoneOffset.UTC)
                val dayOfWeek = localDateTime.dayOfWeek.name
                pattern[dayOfWeek] = progress.totalStudyTime / 60  // Convert minutes to hours
            }
            
            pattern
        }
    }

    // Function to mark a topic as completed
    fun markTopicCompleted(topicId: Long) {
        viewModelScope.launch {
            topicDao.updateTopicStatus(topicId, TopicStatus.COMPLETED)
            updateParentSubjectProgress(topicId)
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
            // Log error and handle the exception gracefully
            // In a real app, you might want to log this or show a notification
        }
    }
}
package com.example.upscmate.ui.viewmodel.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.entity.study.SessionType
import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.repository.practice.PracticeRepository
import com.example.upscmate.data.model.study.StudyPatternStats
import com.example.upscmate.data.repository.study.StudyRepository
import com.example.upscmate.data.repository.syllabus.SubjectRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.Calendar
import javax.inject.Inject

/**
 * ViewModel for handling analytics data related to study and practice performance
 */
@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val studyRepository: StudyRepository,
    private val practiceRepository: PracticeRepository,
    private val topicRepository: TopicRepository,
    private val subjectRepository: SubjectRepository,
    private val flashcardRepository: com.example.upscmate.data.repository.study.FlashcardRepository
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

    private val _syllabusCoverage = MutableStateFlow("No syllabus data available")
    val syllabusCoverage: StateFlow<String> = _syllabusCoverage.asStateFlow()

    private val _practiceAccuracy = MutableStateFlow(0f)
    val practiceAccuracy: StateFlow<Float> = _practiceAccuracy.asStateFlow()

    // Cache for analytics data keyed by selected time period
    private var lastFetchTimeMillis = 0L
    private var lastLoadedPeriod: TimePeriod? = null
    private val cacheDuration = 5 * 60 * 1000 // 5 minutes

    init {
        loadAnalyticsData()
    }

    fun setTimePeriod(period: TimePeriod) {
        if (_selectedTimePeriod.value != period) {
            _selectedTimePeriod.value = period
            lastFetchTimeMillis = 0L
        }
        loadAnalyticsData()
    }

    /**
     * Force refresh analytics data ignoring cache
     */
    fun refreshAnalyticsData() {
        lastFetchTimeMillis = 0L
        lastLoadedPeriod = null
        _uiState.value = AnalyticsUiState.Loading

        viewModelScope.launch {
            try {
                loadStudyTimeStatsFromRepository()
                loadSubjectProgressFromRepository()
                loadStudyGoalsFromRepository()
                loadStudyMethodStatsFromRepository()
                loadSyllabusCoverageFromRepository()
                loadPracticeAccuracyFromRepository()

                _uiState.value = AnalyticsUiState.Success
                lastFetchTimeMillis = System.currentTimeMillis()
                lastLoadedPeriod = _selectedTimePeriod.value

                Timber.d("Analytics data refreshed successfully")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value =
                    AnalyticsUiState.Error("Failed to refresh data: ${e.localizedMessage}")
                Timber.e(e, "Error refreshing analytics data")
            }
        }
    }

    private fun loadAnalyticsData() {
        viewModelScope.launch {
            val currentTime = System.currentTimeMillis()
            val period = _selectedTimePeriod.value

            // Skip reload only if cache is valid AND matches the requested period
            if (currentTime - lastFetchTimeMillis < cacheDuration &&
                lastLoadedPeriod == period &&
                _uiState.value == AnalyticsUiState.Success
            ) {
                return@launch
            }

            _uiState.value = AnalyticsUiState.Loading

            try {
                loadStudyTimeStatsFromRepository()
                loadSubjectProgressFromRepository()
                loadStudyGoalsFromRepository()
                loadStudyMethodStatsFromRepository()
                loadSyllabusCoverageFromRepository()
                loadPracticeAccuracyFromRepository()

                _uiState.value = AnalyticsUiState.Success
                lastFetchTimeMillis = System.currentTimeMillis()
                lastLoadedPeriod = period
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Failed to load analytics data: ${e.message}")
                _uiState.value = AnalyticsUiState.Error("Failed to load analytics: ${e.localizedMessage ?: e.message ?: "Unknown error"}")
            }
        }
    }

    // Load study time stats with database-first approach
    private suspend fun loadStudyTimeStatsFromRepository() {
        val currentTime = System.currentTimeMillis()
        val (startTime, prevStartTime, prevEndTime) = when (_selectedTimePeriod.value) {
            TimePeriod.WEEK -> Triple(
                currentTime - 7L * 24 * 60 * 60 * 1000,
                currentTime - 14L * 24 * 60 * 60 * 1000,
                currentTime - 7L * 24 * 60 * 60 * 1000
            )
            TimePeriod.MONTH -> Triple(
                currentTime - 30L * 24 * 60 * 60 * 1000,
                currentTime - 60L * 24 * 60 * 60 * 1000,
                currentTime - 30L * 24 * 60 * 60 * 1000
            )
            TimePeriod.YEAR -> {
                val calendar = Calendar.getInstance().apply { timeInMillis = currentTime }
                calendar.set(Calendar.DAY_OF_YEAR, 1)
                val currentYearStart = calendar.timeInMillis
                calendar.add(Calendar.YEAR, -1)
                val prevYearStart = calendar.timeInMillis
                val prevYearEnd = currentYearStart - 1L
                Triple(currentYearStart, prevYearStart, prevYearEnd)
            }
        }

        try {
            val dailyStats = getActualDailyStats(startTime, currentTime) ?: emptyMap()

            val currentPeriodResult = withContext(Dispatchers.IO) {
                studyRepository.getStudyPatternStats(startTime, currentTime).first()
            }
            val previousPeriodResult = withContext(Dispatchers.IO) {
                studyRepository.getStudyPatternStats(prevStartTime, prevEndTime).first()
            }

            if (currentPeriodResult is Result.Success) {
                val currentStats = currentPeriodResult.data
                val previousStats = (previousPeriodResult as? Result.Success)?.data

                val growth = calculateGrowthPercentage(currentStats, previousStats)

                _studyTimeStats.value = buildExtendedStats(
                    stats = currentStats,
                    dailyStats = dailyStats,
                    growthPercentage = growth
                )
                Timber.d("Loaded real study stats: $currentStats")
            } else {
                _studyTimeStats.value = ExtendedStudyStats(dailyStats = dailyStats)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e, "Error loading study stats")
            _studyTimeStats.value = ExtendedStudyStats()
        }
    }

    // Helper method to get actual daily stats across the full period range
    private suspend fun getActualDailyStats(startTime: Long, endTime: Long): Map<String, Float>? {
        return try {
            val sessions = studyRepository.getSessionsBetweenDates(startTime, endTime).first()
            if (sessions is Result.Success && sessions.data.isNotEmpty()) {
                buildDailyStatsFromSessions(sessions.data, _selectedTimePeriod.value)
            } else {
                null
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e, "Error building daily stats from sessions")
            null
        }
    }

    internal fun buildDailyStatsFromSessions(
        sessions: List<StudySessionEntity>,
        timePeriod: TimePeriod
    ): Map<String, Float> {
        return try {
            val focusSessions = sessions.filter { it.sessionType == SessionType.FOCUS }

            when (timePeriod) {
                TimePeriod.WEEK -> {
                    val calendar = Calendar.getInstance()
                    val dayLabels = linkedMapOf(
                        Calendar.MONDAY to "Mon",
                        Calendar.TUESDAY to "Tue",
                        Calendar.WEDNESDAY to "Wed",
                        Calendar.THURSDAY to "Thu",
                        Calendar.FRIDAY to "Fri",
                        Calendar.SATURDAY to "Sat",
                        Calendar.SUNDAY to "Sun"
                    )
                    val statsMap = linkedMapOf<String, Float>()
                    dayLabels.values.forEach { statsMap[it] = 0f }

                    focusSessions.forEach { session ->
                        calendar.timeInMillis = session.startTime
                        val label = dayLabels[calendar.get(Calendar.DAY_OF_WEEK)] ?: return@forEach
                        statsMap[label] = (statsMap[label] ?: 0f) + durationToHours(session.duration)
                    }
                    statsMap
                }

                TimePeriod.MONTH -> {
                    val calendar = Calendar.getInstance()
                    val statsMap = linkedMapOf("W1" to 0f, "W2" to 0f, "W3" to 0f, "W4" to 0f)

                    focusSessions.forEach { session ->
                        calendar.timeInMillis = session.startTime
                        val weekOfMonth = calendar.get(Calendar.WEEK_OF_MONTH).coerceIn(1, 5)
                        val label = "W$weekOfMonth"
                        statsMap[label] = (statsMap[label] ?: 0f) + durationToHours(session.duration)
                    }
                    statsMap
                }

                TimePeriod.YEAR -> {
                    val calendar = Calendar.getInstance()
                    val monthLabels = listOf(
                        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
                    )
                    val statsMap = linkedMapOf<String, Float>()
                    monthLabels.forEach { statsMap[it] = 0f }

                    focusSessions.forEach { session ->
                        calendar.timeInMillis = session.startTime
                        val month = calendar.get(Calendar.MONTH)
                        if (month in monthLabels.indices) {
                            val label = monthLabels[month]
                            statsMap[label] = (statsMap[label] ?: 0f) + durationToHours(session.duration)
                        }
                    }
                    statsMap
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error building daily stats")
            emptyMap()
        }
    }

    companion object {
        /** Converts session duration stored in milliseconds (or legacy minutes if <= 10,000) to hours. */
        fun durationToHours(duration: Int): Float {
            if (duration <= 0) return 0f
            return if (duration > 10_000) duration / 3_600_000f else duration / 60f
        }
    }

    private fun calculateGrowthPercentage(currentStats: StudyPatternStats, previousStats: StudyPatternStats?): Int {
        if (previousStats == null || previousStats.totalFocusTime == 0) {
            return if (currentStats.totalFocusTime > 0) 100 else 0
        }

        val previousTime = previousStats.totalFocusTime.toFloat()
        val currentTime = currentStats.totalFocusTime.toFloat()

        if (previousTime == 0f) {
            return if (currentTime > 0f) 100 else 0
        }

        val growth = ((currentTime - previousTime) / previousTime) * 100
        return growth.toInt()
    }

    private fun buildExtendedStats(
        stats: StudyPatternStats,
        dailyStats: Map<String, Float> = emptyMap(),
        growthPercentage: Int = 0
    ): ExtendedStudyStats {
        return ExtendedStudyStats(
            totalSessions = stats.totalSessions,
            totalFocusTime = stats.totalFocusTime,
            averageSessionDuration = stats.averageSessionDuration,
            mostProductiveTimeOfDay = stats.mostProductiveTimeOfDay,
            totalDaysStudied = stats.totalDaysStudied,
            streakDays = stats.streakDays,
            averageSessionsPerDay = stats.averageSessionsPerDay,
            dailyStats = dailyStats,
            growthPercentage = growthPercentage
        )
    }

    private fun getDailyStatsPlaceholder(): Map<String, Float> {
        return emptyMap()
    }

    private fun getPlaceholderStudyStats(): ExtendedStudyStats {
        return ExtendedStudyStats()
    }

    // Load subject progress with database-first approach
    private suspend fun loadSubjectProgressFromRepository() {
        try {
            val subjects = withContext(Dispatchers.IO) {
                subjectRepository.getAllSubjects().first()
            }

            val subjectProgressList = subjects.mapNotNull { subject ->
                if (subject.totalTopics > 0) {
                    val progress = subject.completedTopics.toFloat() / subject.totalTopics.toFloat()
                    SubjectProgress(subject.name, progress)
                } else {
                    null
                }
            }

            _subjectProgress.value = subjectProgressList
            Timber.d("Loaded ${subjectProgressList.size} subjects with progress data")

        } catch (e: Exception) {
            if (e is CancellationException) {
                Timber.d("Subject progress loading cancelled")
            } else {
                Timber.e(e, "Error loading subjects")
            }
            if (e !is CancellationException || _subjectProgress.value.isEmpty()) {
                _subjectProgress.value = emptyList()
            }
        }
    }

    // Load study goals with database-first approach
    private suspend fun loadStudyGoalsFromRepository() {
        try {
            val goals = mutableListOf<StudyGoal>()
            
            withContext(Dispatchers.IO) {
                try {
                    // Try to get recent study sessions
                    val recentSessionsResult = studyRepository.getRecentSessions(5).first()
                    
                    // Convert recent sessions to goals
                    if (recentSessionsResult is Result.Success && recentSessionsResult.data.isNotEmpty()) {
                        val sessions = recentSessionsResult.data
                        for (session in sessions.take(3)) { // Take up to 3 sessions
                            // Calculate progress as (current time - start time) / duration if ongoing
                            val progress = if (session.completed) 1.0f else session.progressPercentage
                            goals.add(StudyGoal("${session.sessionType} session", progress))
                        }
                        Timber.d("Created ${goals.size} goals from sessions")
                    }
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    Timber.e(e, "Error fetching recent sessions: ${e.message}")
                }

                // Add any pending topics as goals if we have less than 3
                if (goals.size < 3) {
                    try {
                        val pendingTopics = topicRepository.getInProgressTopics(3 - goals.size).first()
                        
                        for (topic in pendingTopics) {
                            val progress = (topic.prelimsProgress + topic.mainsProgress) / 2f
                            goals.add(StudyGoal("Complete ${topic.name}", progress))
                        }
                    } catch (e: Exception) {
                        if (e is CancellationException) throw e
                        Timber.e(e, "Error fetching pending topics: ${e.message}")
                    }
                }
            }

            // Always use real data, even if empty
            _studyGoals.value = goals
            Timber.d("Setting ${goals.size} study goals")
            
        } catch (e: Exception) {
            if (e is CancellationException) {
                Timber.d("Study goals loading cancelled")
            } else {
                Timber.e(e, "Error loading study goals")
            }
            // Use empty list instead of placeholder data
            _studyGoals.value = emptyList()
        }
    }

    // Add a study goal
    fun addStudyGoal(description: String, initialProgress: Float = 0f) {
        viewModelScope.launch {
            try {
                val currentGoals = _studyGoals.value.toMutableList()
                currentGoals.add(StudyGoal(description, initialProgress))
                _studyGoals.value = currentGoals
                // In a real implementation, would also persist this change to a database
            } catch (e: Exception) {
                Timber.e(e, "Error adding study goal")
            }
        }
    }

    // Load study method stats with database-first approach
    private suspend fun loadStudyMethodStatsFromRepository() {
        try {
            // Calculate real active recall performance from practice repository
            var activeRecallMsg = "No practice data yet"
            var spacedRepMsg = "No revision data yet"
            var flashcardMsg = "No flashcard data yet"

            withContext(Dispatchers.IO) {
                // Combine all operations into a single withContext to avoid cancellation issues
                try {
                    // Get practice stats
                    try {
                        val practiceStatsResult = practiceRepository.getPracticeStats()
                        
                        if (practiceStatsResult is com.example.upscmate.util.Resource.Success<*>) {
                            val data = practiceStatsResult.data
                            if (data is com.example.upscmate.domain.model.practice.PracticeStats) {
                                val accuracy = if (data.questionsAttempted > 0) {
                                    (data.correctAnswers * 100f / data.questionsAttempted).toInt()
                                } else 0
                                activeRecallMsg = "$accuracy% correct in ${data.questionsAttempted} questions"
                            }
                        }
                    } catch (e: Exception) {
                        if (e is CancellationException) throw e
                        Timber.e(e, "Error fetching practice stats: ${e.message}")
                    }
                    
                    // Get topic revision data
                    try {
                        val latestTopics = topicRepository.getStudiedTopics(0L, 0.1f).first()
                        if (latestTopics.isNotEmpty()) {
                            val revised = latestTopics.count { it.revisionCount > 0 }
                            val pending = latestTopics.count { 
                                it.status == com.example.upscmate.data.database.entity.syllabus.TopicStatus.IN_PROGRESS 
                            }
                            spacedRepMsg = "$revised topics revised, $pending pending"
                        } else {
                            spacedRepMsg = "No revision data available"
                        }
                    } catch (e: Exception) {
                        if (e is CancellationException) throw e
                        Timber.e(e, "Error loading topic revision data: ${e.message}")
                    }
                    
                    // Get flashcard stats if we had a method for that
                    // Currently just using placeholder text
                    try {
                        val allFlashcards = flashcardRepository.getAll().first()
                        val dueForReview = flashcardRepository.getDueForReview().first()
                        val reviewedCount = allFlashcards.size - dueForReview.size
                        flashcardMsg = "$reviewedCount/${allFlashcards.size} reviewed"
                    } catch (e: Exception) {
                        if (e is CancellationException) throw e
                        Timber.e(e, "Error loading flashcard stats: ${e.message}")
                    }
                } catch (e: CancellationException) {
                    throw e  // Propagate cancellation to properly cancel the parent coroutine
                } catch (e: Exception) {
                    Timber.e(e, "Error loading study method stats: ${e.message}")
                }
            }
            
            // Set the stats with available real data - this runs outside withContext to avoid UI freezing
            _studyMethodStats.value = StudyMethodStats(
                activeRecallPerformance = activeRecallMsg,
                spacedRepetitionStatus = spacedRepMsg,
                flashcardCompletion = flashcardMsg
            )
        } catch (e: Exception) {
            if (e is CancellationException) {
                Timber.d("Study method stats loading was cancelled")
            } else {
                Timber.e(e, "Error loading study method stats")
            }

            // Initialize with empty values rather than fake data
            _studyMethodStats.value = StudyMethodStats(
                activeRecallPerformance = "No practice data available",
                spacedRepetitionStatus = "No revision data available",
                flashcardCompletion = "No flashcard data available"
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
                Timber.e("Error updating goal completion: ${e.message}")
            }
        }
    }

    // Get syllabus coverage
    fun getSyllabusCoverage(): String {
        return syllabusCoverage.value
    }

    private suspend fun loadSyllabusCoverageFromRepository() {
        try {
            val totalTopics = topicRepository.getTotalTopicsCount()
            val completedTopics = topicRepository.getTotalCompletedTopicsCount()

            if (totalTopics > 0) {
                val percentage = (completedTopics.toFloat() / totalTopics.toFloat() * 100).toInt()
                _syllabusCoverage.value = "$percentage% completed"
            } else {
                _syllabusCoverage.value = "No syllabus data available"
            }
        } catch (e: Exception) {
            Timber.e(e, "Error loading syllabus coverage")
            _syllabusCoverage.value = "Error loading data"
        }
    }

    private suspend fun loadPracticeAccuracyFromRepository() {
        try {
            val result = practiceRepository.getPracticeStats()
            if (result is com.example.upscmate.util.Resource.Success<*>) {
                val stats = result.data as com.example.upscmate.domain.model.practice.PracticeStats
                _practiceAccuracy.value = stats.accuracyRate
            } else if (result is com.example.upscmate.util.Resource.Error) {
                Timber.e(result.message)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error loading practice accuracy")
            _practiceAccuracy.value = 0f
        }
    }

    // Get strongest and weakest subjects
    fun getStrongestAndWeakestSubjects(): Pair<String, String> {
        // First check if we have any subject progress data to use
        if (_subjectProgress.value.isEmpty()) {
            // Return empty state message when no real data exists
            return Pair("No data available", "No data available")
        }

        try {
            // Get subjects with at least some progress
            val subjectsWithProgress = _subjectProgress.value.filter { it.progress > 0 }

            // If we don't have enough subjects with progress, return empty message
            if (subjectsWithProgress.size < 2) {
                return Pair("No data available", "No data available")
            }

            // Find strongest and weakest based on progress
            val strongest = subjectsWithProgress.maxByOrNull { it.progress }?.subjectName ?: "No data"
            val weakest = subjectsWithProgress.minByOrNull { it.progress }?.subjectName ?: "No data"

            return Pair(strongest, weakest)
        } catch (e: Exception) {
            Timber.e(e, "Error calculating subject performance")
            return Pair("No data available", "No data available")
        }
    }
}

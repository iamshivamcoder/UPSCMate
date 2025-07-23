package com.example.upscmate.ui.screens.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.analytics.ErrorLogger
import com.example.upscmate.data.database.entity.study.DailyProgressEntity
import com.example.upscmate.data.database.entity.study.StudyGoalEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.manager.UserManager
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.model.firestore.FirestoreStudySession
import com.example.upscmate.data.repository.firestore.SessionStats
import com.example.upscmate.data.repository.firestore.StudySessionRepository
import com.example.upscmate.data.repository.study.RevisionTrackingRepository
import com.example.upscmate.data.repository.study.StudyProgressRepository
import com.example.upscmate.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

private const val TAG = "StudyProgressViewModel"

// Make RevisionItem public
data class UiRevisionItem(
    val topic: String,
    val lastRevised: String,
    val progress: Float,
    val id: Long
)

data class StudyProgressState(
    val currentGoal: StudyGoalEntity? = null,
    val todayProgress: DailyProgressEntity? = null,
    val weeklyProgress: List<DailyProgressEntity> = emptyList(),
    val currentStreak: Int = 0,
    val dueRevisions: List<UiRevisionItem> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
) {
    val dailyGoalHours: Float
        get() = currentGoal?.dailyTimeTarget?.div(60f) ?: 0f
    
    val dailyProgressHours: Float
        get() = todayProgress?.totalStudyTime?.div(60f) ?: 0f
        
    val goalAchieved: Boolean
        get() = todayProgress?.goalAchieved ?: false

    val weeklyStats: List<Float>
        get() = weeklyProgress.map { progress ->
            progress.totalStudyTime.toFloat() / (currentGoal?.dailyTimeTarget ?: 1)
        }
}

@HiltViewModel
class StudyProgressViewModel @Inject constructor(
    private val studyProgressRepository: StudyProgressRepository,
    private val revisionTrackingRepository: RevisionTrackingRepository,
    private val userManager: UserManager,
    private val errorLogger: ErrorLogger
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudyProgressState())
    val uiState: StateFlow<StudyProgressState> = _uiState.asStateFlow()

    init {
        Timber.d("Initializing StudyProgressViewModel")
        try {
            loadAllData()
        } catch (e:Exception) {
            Timber.e(e, "Error during ViewModel initialization")
            errorLogger.logError(e)
            _uiState.update { it.copy(
                isLoading = false,
                error = "Error initializing: ${e.message}"
            )}
        }
    }

    private fun loadAllData() {
        Timber.d("Starting loadAllData()")
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null) }
                
                // Check for existing study goal, but do not set a hardcoded default
                Timber.d("Checking for existing study goal")
                val currentGoal = studyProgressRepository.getCurrentGoal().first()
                if (currentGoal is Result.Success && currentGoal.data == null) {
                    Timber.d("No current goal found, will prompt user to set one if needed")
                    // Do not set a hardcoded default; instead, UI should prompt user to set a goal
                }

                Timber.d("Starting to combine data streams")
                // Combine all data streams
                combine(
                    studyProgressRepository.getCurrentGoal().onEach { Timber.d("Goal stream: $it") },
                    studyProgressRepository.getTodayProgress().onEach { Timber.d("Today stream: $it") },
                    studyProgressRepository.getWeeklyProgress().onEach { Timber.d("Weekly stream: $it") },
                    studyProgressRepository.getCurrentStreak().onEach { Timber.d("Streak stream: $it") },
                    revisionTrackingRepository.getDueRevisions().onEach { Timber.d("Revisions stream: $it") }
                ) { goalResult, todayResult, weeklyResult, streakResult, revisionsResult ->
                    Timber.d("All streams combined, processing results")
                    
                    when {
                        goalResult is Result.Error -> {
                            Timber.e(goalResult.exception, "Goal error")
                            _uiState.update { it.copy(
                                isLoading = false,
                                error = "Goal error: ${goalResult.exception.message}"
                            )}
                        }
                        todayResult is Result.Error -> {
                            Timber.e(todayResult.exception, "Today error")
                            _uiState.update { it.copy(
                                isLoading = false,
                                error = "Today error: ${todayResult.exception.message}"
                            )}
                        }
                        weeklyResult is Result.Error -> {
                            Timber.e(weeklyResult.exception, "Weekly error")
                            _uiState.update { it.copy(
                                isLoading = false,
                                error = "Weekly error: ${weeklyResult.exception.message}"
                            )}
                        }
                        streakResult is Result.Error -> {
                            Timber.e(streakResult.exception, "Streak error")
                            _uiState.update { it.copy(
                                isLoading = false,
                                error = "Streak error: ${streakResult.exception.message}"
                            )}
                        }
                        revisionsResult is Result.Error -> {
                            Timber.e(revisionsResult.exception, "Revisions error")
                            _uiState.update { it.copy(
                                isLoading = false,
                                error = "Revisions error: ${revisionsResult.exception.message}"
                            )}
                        }
                        goalResult is Result.Success &&
                        todayResult is Result.Success &&
                        weeklyResult is Result.Success &&
                        streakResult is Result.Success &&
                        revisionsResult is Result.Success -> {
                            Timber.d("All data loaded successfully")
                            _uiState.update { it.copy(
                                currentGoal = goalResult.data,
                                todayProgress = todayResult.data,
                                weeklyProgress = weeklyResult.data,
                                currentStreak = streakResult.data,
                                dueRevisions = mapTopicsToRevisionItems(revisionsResult.data),
                                isLoading = false,
                                error = null
                            )}
                        }
                        else -> {
                            Timber.d("One or more streams still loading")
                            _uiState.update { it.copy(isLoading = true) }
                        }
                    }
                }.catch { e ->
                    Timber.e(e, "Error in data stream")
                    errorLogger.logError(e)
                    _uiState.update { it.copy(
                        isLoading = false,
                        error = "Stream error: ${e.message}"
                    )}
                }.collect()
            } catch (e: Exception) {
                Timber.e(e, "Fatal error in loadAllData")
                errorLogger.logError(e)
                _uiState.update { it.copy(
                    isLoading = false,
                    error = "Fatal error: ${e.message}"
                )}
            }
        }
    }

    private fun mapTopicsToRevisionItems(topics: List<TopicEntity>): List<UiRevisionItem> {
        Timber.d("Mapping ${topics.size} topics to revision items")
        return topics.map { topic ->
            UiRevisionItem(
                topic = topic.name,
                lastRevised = formatLastRevised(topic.lastStudied),
                progress = calculateTopicProgress(topic),
                id = topic.id
            )
        }
    }

    private fun formatLastRevised(timestamp: Long?): String {
        if (timestamp == null) return "Never"
        val days = revisionTrackingRepository.getDaysSinceLastRevision(timestamp)
        return when {
            days == 0 -> "Today"
            days == 1 -> "Yesterday"
            days < 7 -> "$days days ago"
            days < 30 -> "${days / 7} weeks ago"
            else -> "${days / 30} months ago"
        }
    }

    private fun calculateTopicProgress(topic: TopicEntity): Float {
        return when (topic.status) {
            TopicStatus.NOT_STARTED -> 0f
            TopicStatus.IN_PROGRESS -> (topic.revisionCount.toFloat() / 5f).coerceIn(0f, 1f)
            TopicStatus.COMPLETED -> 1f
            else -> 0f // Default case for unknown status
        }
    }

    fun setStudyGoal(dailyMinutes: Int, weeklyMinutes: Int) {
        Timber.d("Setting study goal: daily=$dailyMinutes, weekly=$weeklyMinutes")
        viewModelScope.launch {
            try {
                when (val result = studyProgressRepository.setStudyGoal(dailyMinutes, weeklyMinutes)) {
                    is Result.Success -> {
                        Timber.d("Study goal set successfully")
                        loadAllData()
                    }
                    is Result.Error -> {
                        Timber.e(result.exception, "Error setting study goal")
                        result.exception?.let { errorLogger.logError(it) }
                        _uiState.update { it.copy(
                            error = "Goal error: ${result.exception?.message}"
                        )}
                    }
                    else -> Unit
                }
            } catch (e: Exception) {
                Timber.e(e, "Fatal error setting study goal")
                errorLogger.logError(e)
                _uiState.update { it.copy(
                    error = "Goal error: ${e.message}"
                )}
            }
        }
    }

    fun updateProgress(
        totalMinutes: Int,
        focusMinutes: Int,
        breakMinutes: Int,
        sessionsCompleted: Int
    ) {
        Timber.d("Updating progress: total=$totalMinutes, focus=$focusMinutes, break=$breakMinutes, sessions=$sessionsCompleted")
        viewModelScope.launch {
            try {
                when (val result = studyProgressRepository.updateDailyProgress(
                    totalMinutes, focusMinutes, breakMinutes, sessionsCompleted
                )) {
                    is Result.Success -> {
                        Timber.d("Progress updated successfully")
                        loadAllData()
                    }
                    is Result.Error -> {
                        Timber.e(result.exception, "Error updating progress")
                        result.exception?.let { errorLogger.logError(it) }
                        _uiState.update { it.copy(
                            error = "Progress error: ${result.exception?.message}"
                        )}
                    }
                    else -> Unit
                }
            } catch (e: Exception) {
                Timber.e(e, "Fatal error updating progress")
                errorLogger.logError(e)
                _uiState.update { it.copy(
                    error = "Progress error: ${e.message}"
                )}
            }
        }
    }

    fun markTopicAsRevised(topicId: Long) {
        Timber.d("Marking topic $topicId as revised")
        viewModelScope.launch {
            try {
                revisionTrackingRepository.markTopicAsRevised(topicId)
                Timber.d("Topic marked as revised successfully")
                loadAllData()
            } catch (e: Exception) {
                Timber.e(e, "Error marking topic as revised")
                errorLogger.logError(e)
                _uiState.update { it.copy(
                    error = "Revision error: ${e.message}"
                )}
            }
        }
    }

    fun retryDataLoad() {
        Timber.d("Retrying data load")
        loadAllData()
    }
}

@HiltViewModel
class StudySessionViewModel @Inject constructor(
    private val studySessionRepository: StudySessionRepository,
    private val userManager: UserManager,
    private val studyProgressRepository: StudyProgressRepository,
    private val errorLogger: ErrorLogger
) : ViewModel() {

    private val _currentSession = MutableStateFlow<FirestoreStudySession?>(null)
    val currentSession: StateFlow<FirestoreStudySession?> = _currentSession

    private val _sessionStats = MutableStateFlow<Resource<SessionStats>?>(null)
    val sessionStats: StateFlow<Resource<SessionStats>?> = _sessionStats

    private val _todaysSessions = MutableStateFlow<Resource<List<FirestoreStudySession>>?>(null)
    val todaysSessions: StateFlow<Resource<List<FirestoreStudySession>>?> = _todaysSessions

    fun startSession(subject: String, topic: String, type: FirestoreStudySession.StudyType = FirestoreStudySession.StudyType.GENERAL) {
        viewModelScope.launch {
            try {
                val session = FirestoreStudySession(
                    userId = userManager.currentUserId ?: "anonymous", 
                    subject = subject,
                    topic = topic,
                    studyType = type.name
                )

                when (val result = studySessionRepository.createSession(session)) {
                    is Resource.Success -> {
                        _currentSession.value = result.data
                        Timber.d("Study session started: ${result.data.id}")
                    }
                    is Resource.Error -> {
                        Timber.e(result.exception, "Failed to start session")
                        result.exception?.let { errorLogger.logError(it) }
                    }
                    else -> {}
                }
            } catch (e: Exception) {
                Timber.e(e, "Error starting session")
                e.let { errorLogger.logError(it) }
            }
        }
    }

    fun completeSession(durationMinutes: Int, targetAchieved: Boolean = true, notes: String = "") {
        viewModelScope.launch {
            _currentSession.value?.let { session ->
                try {
                    val updatedSession = session.copy(
                        durationMinutes = durationMinutes,
                        isCompleted = true,
                        targetAchieved = targetAchieved,
                        notes = notes
                    )

                    when (val result = studySessionRepository.updateSession(updatedSession)) {
                        is Resource.Success -> {
                            _currentSession.value = null
                            Timber.d("Study session completed: ${result.data.id}")
                            loadTodaysSessions()
                            loadSessionStats()
                            // Try to update progress directly
                            try {
                                // Calculate focus and break time
                                val focusMinutes = when (session.studyType) {
                                    "FOCUS" -> durationMinutes
                                    else -> (durationMinutes * 0.8f).toInt()
                                }
                                val breakMinutes = durationMinutes - focusMinutes
                                
                                // Update progress repository directly
                                studyProgressRepository?.updateDailyProgress(
                                    durationMinutes, 
                                    focusMinutes, 
                                    breakMinutes, 
                                    1
                                )
                                
                                Timber.d("Updated study progress for analytics")
                            } catch (e: Exception) {
                                Timber.e(e, "Failed to update progress: ${e.message}")
                            }
                        }
                        is Resource.Error -> {
                            Timber.e(result.exception, "Failed to complete session")
                            result.exception?.let { errorLogger.logError(it) }
                        }
                        else -> {}
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Error completing session")
                    e.let { errorLogger.logError(it) }
                }
            }
        }
    }

    fun loadSessionStats() {
        viewModelScope.launch {
            _sessionStats.value = Resource.loading()
            try {
                val stats = studySessionRepository.getSessionStats(userManager.currentUserId ?: "anonymous")
                _sessionStats.value = stats
            } catch (e: Exception) {
                Timber.e(e, "Error loading session stats")
                e.let { errorLogger.logError(it) }
                _sessionStats.value = Resource.error("Failed to load stats: ${e.message}", e)
            }
        }
    }

    fun loadTodaysSessions() {
        viewModelScope.launch {
            studySessionRepository.getTodaysSessions(userManager.currentUserId ?: "anonymous")
                .catch { e: Throwable ->
                    Timber.e(e, "Error loading today's sessions")
                    e.let { errorLogger.logError(it) }
                    _todaysSessions.value =
                        Resource.error("Failed to load sessions: ${e.message}", e as? Exception)
                }
                .collect { resource ->
                    _todaysSessions.value = resource
                }
        }
    }

    companion object {
        private const val TAG = "StudySessionViewModel"
    }
}

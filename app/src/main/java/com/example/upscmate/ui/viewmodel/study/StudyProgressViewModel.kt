package com.example.upscmate.ui.screens.study

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.entity.study.DailyProgressEntity
import com.example.upscmate.data.database.entity.study.StudyGoalEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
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
    private val revisionTrackingRepository: RevisionTrackingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudyProgressState())
    val uiState: StateFlow<StudyProgressState> = _uiState.asStateFlow()

    init {
        Log.d(TAG, "Initializing StudyProgressViewModel")
        try {
            loadAllData()
        } catch (e: Exception) {
            Log.e(TAG, "Error during ViewModel initialization", e)
            _uiState.update { it.copy(
                isLoading = false,
                error = "Error initializing: ${e.message}"
            )}
        }
    }

    private fun loadAllData() {
        Log.d(TAG, "Starting loadAllData()")
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null) }
                
                // First set default study goal if none exists
                Log.d(TAG, "Checking for existing study goal")
                val currentGoal = studyProgressRepository.getCurrentGoal().first()
                if (currentGoal is Result.Success && currentGoal.data == null) {
                    Log.d(TAG, "No current goal found, setting default")
                    setStudyGoal(180, 900) // 3 hours daily, 15 hours weekly
                }

                Log.d(TAG, "Starting to combine data streams")
                // Combine all data streams
                combine(
                    studyProgressRepository.getCurrentGoal().onEach { Log.d(TAG, "Goal stream: $it") },
                    studyProgressRepository.getTodayProgress().onEach { Log.d(TAG, "Today stream: $it") },
                    studyProgressRepository.getWeeklyProgress().onEach { Log.d(TAG, "Weekly stream: $it") },
                    studyProgressRepository.getCurrentStreak().onEach { Log.d(TAG, "Streak stream: $it") },
                    revisionTrackingRepository.getDueRevisions().onEach { Log.d(TAG, "Revisions stream: $it") }
                ) { goalResult, todayResult, weeklyResult, streakResult, revisionsResult ->
                    Log.d(TAG, "All streams combined, processing results")
                    
                    when {
                        goalResult is Result.Error -> {
                            Log.e(TAG, "Goal error", goalResult.exception)
                            _uiState.update { it.copy(
                                isLoading = false,
                                error = "Goal error: ${goalResult.exception.message}"
                            )}
                        }
                        todayResult is Result.Error -> {
                            Log.e(TAG, "Today error", todayResult.exception)
                            _uiState.update { it.copy(
                                isLoading = false,
                                error = "Today error: ${todayResult.exception.message}"
                            )}
                        }
                        weeklyResult is Result.Error -> {
                            Log.e(TAG, "Weekly error", weeklyResult.exception)
                            _uiState.update { it.copy(
                                isLoading = false,
                                error = "Weekly error: ${weeklyResult.exception.message}"
                            )}
                        }
                        streakResult is Result.Error -> {
                            Log.e(TAG, "Streak error", streakResult.exception)
                            _uiState.update { it.copy(
                                isLoading = false,
                                error = "Streak error: ${streakResult.exception.message}"
                            )}
                        }
                        revisionsResult is Result.Error -> {
                            Log.e(TAG, "Revisions error", revisionsResult.exception)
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
                            Log.d(TAG, "All data loaded successfully")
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
                            Log.d(TAG, "One or more streams still loading")
                            _uiState.update { it.copy(isLoading = true) }
                        }
                    }
                }.catch { e ->
                    Log.e(TAG, "Error in data stream", e)
                    _uiState.update { it.copy(
                        isLoading = false,
                        error = "Stream error: ${e.message}"
                    )}
                }.collect()
            } catch (e: Exception) {
                Log.e(TAG, "Fatal error in loadAllData", e)
                _uiState.update { it.copy(
                    isLoading = false,
                    error = "Fatal error: ${e.message}"
                )}
            }
        }
    }

    private fun mapTopicsToRevisionItems(topics: List<TopicEntity>): List<UiRevisionItem> {
        Log.d(TAG, "Mapping ${topics.size} topics to revision items")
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
        Log.d(TAG, "Setting study goal: daily=$dailyMinutes, weekly=$weeklyMinutes")
        viewModelScope.launch {
            try {
                when (val result = studyProgressRepository.setStudyGoal(dailyMinutes, weeklyMinutes)) {
                    is Result.Success -> {
                        Log.d(TAG, "Study goal set successfully")
                        loadAllData()
                    }
                    is Result.Error -> {
                        Log.e(TAG, "Error setting study goal", result.exception)
                        _uiState.update { it.copy(
                            error = "Goal error: ${result.exception.message}"
                        )}
                    }
                    else -> Unit
                }
            } catch (e: Exception) {
                Log.e(TAG, "Fatal error setting study goal", e)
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
        Log.d(TAG, "Updating progress: total=$totalMinutes, focus=$focusMinutes, break=$breakMinutes, sessions=$sessionsCompleted")
        viewModelScope.launch {
            try {
                when (val result = studyProgressRepository.updateDailyProgress(
                    totalMinutes, focusMinutes, breakMinutes, sessionsCompleted
                )) {
                    is Result.Success -> {
                        Log.d(TAG, "Progress updated successfully")
                        loadAllData()
                    }
                    is Result.Error -> {
                        Log.e(TAG, "Error updating progress", result.exception)
                        _uiState.update { it.copy(
                            error = "Progress error: ${result.exception.message}"
                        )}
                    }
                    else -> Unit
                }
            } catch (e: Exception) {
                Log.e(TAG, "Fatal error updating progress", e)
                _uiState.update { it.copy(
                    error = "Progress error: ${e.message}"
                )}
            }
        }
    }

    fun markTopicAsRevised(topicId: Long) {
        Log.d(TAG, "Marking topic $topicId as revised")
        viewModelScope.launch {
            try {
                revisionTrackingRepository.markTopicAsRevised(topicId)
                Log.d(TAG, "Topic marked as revised successfully")
                loadAllData()
            } catch (e: Exception) {
                Log.e(TAG, "Error marking topic as revised", e)
                _uiState.update { it.copy(
                    error = "Revision error: ${e.message}"
                )}
            }
        }
    }

    fun retryDataLoad() {
        Log.d(TAG, "Retrying data load")
        loadAllData()
    }
}

@HiltViewModel
class StudySessionViewModel @Inject constructor(
    private val studySessionRepository: StudySessionRepository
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
                    userId = "test_user", // TODO: Replace with actual user ID
                    subject = subject,
                    topic = topic,
                    studyType = type.name
                )

                when (val result = studySessionRepository.createSession(session)) {
                    is Resource.Success -> {
                        _currentSession.value = result.data
                        Log.d(TAG, "Study session started: ${result.data.id}")
                    }
                    is Resource.Error -> {
                        Log.e(TAG, "Failed to start session", result.exception)
                    }
                    else -> {}
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error starting session", e)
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
                            Log.d(TAG, "Study session completed: ${result.data.id}")
                            loadTodaysSessions()
                            loadSessionStats()
                        }
                        is Resource.Error -> {
                            Log.e(TAG, "Failed to complete session", result.exception)
                        }
                        else -> {}
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error completing session", e)
                }
            }
        }
    }

    fun loadSessionStats() {
        viewModelScope.launch {
            _sessionStats.value = Resource.loading()
            try {
                val stats = studySessionRepository.getSessionStats("test_user") // TODO: Replace with actual user ID
                _sessionStats.value = stats
            } catch (e: Exception) {
                Log.e(TAG, "Error loading session stats", e)
                _sessionStats.value = Resource.error("Failed to load stats: ${e.message}", e)
            }
        }
    }

    fun loadTodaysSessions() {
        viewModelScope.launch {
            studySessionRepository.getTodaysSessions("test_user") // TODO: Replace with actual user ID
                .catch { e: Throwable ->
                    Log.e(TAG, "Error loading today's sessions", e)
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
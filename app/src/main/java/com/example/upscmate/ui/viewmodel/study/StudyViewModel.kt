package com.example.upscmate.ui.viewmodel.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.entity.study.SessionType
import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.manager.UserManager
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.model.study.StudyPatternStats
import com.example.upscmate.data.model.study.StudyUiState
import com.example.upscmate.data.repository.study.RevisionRepository
import com.example.upscmate.data.repository.study.StudyRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.domain.model.study.RevisionSchedule
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class StudyViewModel @Inject constructor(
    private val studyRepository: StudyRepository,
    private val topicRepository: TopicRepository,
    private val revisionRepository: RevisionRepository,
    private val userManager: UserManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<StudyUiState>(StudyUiState.Loading)
    val uiState: StateFlow<StudyUiState> = _uiState.asStateFlow()

    private val _studyStats = MutableStateFlow<Result<StudyPatternStats>>(Result.Loading)
    val studyStats: StateFlow<Result<StudyPatternStats>> = _studyStats.asStateFlow()

    private val _recentSessions = MutableStateFlow<Result<List<StudySessionEntity>>>(Result.Loading)
    val recentSessions: StateFlow<Result<List<StudySessionEntity>>> = _recentSessions.asStateFlow()

    private val _dueRevisions = MutableStateFlow<List<RevisionSchedule>>(emptyList())
    val dueRevisions: StateFlow<List<RevisionSchedule>> = _dueRevisions.asStateFlow()

    private val _currentTopicId = MutableStateFlow<Long?>(null)
    val currentTopicId: StateFlow<Long?> = _currentTopicId.asStateFlow()

    private var initialDataJob: kotlinx.coroutines.Job? = null
    private var recentSessionsJob: kotlinx.coroutines.Job? = null
    private var studyStatsJob: kotlinx.coroutines.Job? = null
    private var dueRevisionsJob: kotlinx.coroutines.Job? = null

    init {
        Timber.d("Initializing ViewModel")
        loadDueRevisions()

        viewModelScope.launch {
            userManager.isAuthenticated
                .distinctUntilChanged()
                .collect { isAuthenticated ->
                    if (isAuthenticated) {
                        loadInitialData()
                    } else {
                        initialDataJob?.cancel()
                        recentSessionsJob?.cancel()
                        studyStatsJob?.cancel()
                        _uiState.value = StudyUiState.Error("Please sign in to access study data")
                        _recentSessions.value = Result.Success(emptyList())
                        _studyStats.value = Result.Success(StudyPatternStats(0, 0, 0, "", 0, 0, 0f))
                    }
                }
        }
    }

    private fun loadDueRevisions() {
        dueRevisionsJob?.cancel()
        dueRevisionsJob = viewModelScope.launch {
            revisionRepository.getDueRevisions(limit = 3)
                .catch { e -> Timber.e(e, "Error loading due revisions for Study Hub") }
                .collect { revisions ->
                    _dueRevisions.value = revisions
                }
        }
    }

    fun setCurrentTopic(topicId: Long) {
        _currentTopicId.value = topicId
    }

    fun markCurrentTopicAsCompleted() {
        viewModelScope.launch {
            _currentTopicId.value?.let { topicId ->
                topicRepository.markTopicAsCompleted(topicId)
            }
        }
    }

    private fun loadInitialData() {
        initialDataJob?.cancel()
        initialDataJob = viewModelScope.launch {
            _uiState.value = StudyUiState.Loading
            loadRecentSessions()
            loadStudyStats()
            _uiState.value = StudyUiState.Idle
        }
    }

    fun startStudySession(topicIds: List<Long>, durationMinutes: Int) {
        viewModelScope.launch {
            _uiState.value = StudyUiState.Loading
            val currentTime = System.currentTimeMillis()
            
            val session = StudySessionEntity(
                userId = userManager.userIdForDatabase ?: 1L,
                startTime = currentTime,
                duration = durationMinutes * 60 * 1000,
                sessionType = SessionType.FOCUS
            )

            when (val result = studyRepository.startSession(session, topicIds)) {
                is Result.Success -> {
                    _uiState.value = StudyUiState.ActiveSession(
                        sessionId = result.data,
                        startTime = session.startTime,
                        duration = session.duration,
                        topicIds = topicIds
                    )
                    loadRecentSessions()
                }
                is Result.Error -> {
                    _uiState.value = StudyUiState.Error(result.exception.message ?: "Failed to start session")
                }
                Result.Loading -> Unit // Should not happen for suspend function
            }
        }
    }

    fun endSession(sessionId: Long) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState !is StudyUiState.ActiveSession) {
                return@launch
            }

            // Update session end time and mark completed
            val endTime = System.currentTimeMillis()
            val session = StudySessionEntity(
                sessionId = sessionId,
                userId = userManager.userIdForDatabase ?: 1L,
                startTime = currentState.startTime,
                endTime = endTime,
                duration = (endTime - currentState.startTime).toInt(),
                sessionType = SessionType.FOCUS,
                completed = true,
                progressPercentage = 100f
            )

            when (val result = studyRepository.updateSession(session)) {
                is Result.Success -> {
                    _uiState.value = StudyUiState.Idle
                    loadRecentSessions()
                    loadStudyStats()
                }
                is Result.Error -> {
                    _uiState.value = StudyUiState.Error(result.exception.message ?: "Failed to end session")
                }
                Result.Loading -> Unit // Should not happen for suspend function
            }
        }
    }

    private fun loadRecentSessions() {
        recentSessionsJob?.cancel()
        recentSessionsJob = viewModelScope.launch {
            Timber.d("Starting to load recent sessions")
            studyRepository.getRecentSessions()
                .flowOn(Dispatchers.IO)
                .onStart { _recentSessions.value = Result.Loading }
                .catch { error ->
                    Timber.e(error, "Error loading sessions")
                    _recentSessions.value = Result.Error(Exception(error))
                }
                .distinctUntilChanged()
                .collect { result ->
                    Timber.d("Received session result: $result")
                    _recentSessions.value = result
                }
        }
    }

    private fun loadStudyStats() {
        studyStatsJob?.cancel()
        studyStatsJob = viewModelScope.launch {
            Timber.d("Starting to load study stats")
            val currentTime = System.currentTimeMillis()
            val startOfToday = Calendar.getInstance().apply {
                timeInMillis = currentTime
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            Timber.d("Loading today's stats from $startOfToday to $currentTime")
            studyRepository.getStudyPatternStats(startOfToday, currentTime)
                .flowOn(Dispatchers.IO)
                .onStart { _studyStats.value = Result.Loading }
                .catch { error ->
                    Timber.e(error, "Error loading stats")
                    _studyStats.value = Result.Error(Exception(error))
                }
                .distinctUntilChanged()
                .collect { result ->
                    Timber.d("Received stats result: $result")
                    _studyStats.value = result
                }
        }
    }
}
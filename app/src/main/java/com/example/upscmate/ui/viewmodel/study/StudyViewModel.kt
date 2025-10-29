package com.example.upscmate.ui.viewmodel.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.entity.study.SessionType
import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.manager.UserManager
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.model.study.StudyPatternStats
import com.example.upscmate.data.model.study.StudyUiState
import com.example.upscmate.data.repository.study.StudyRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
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
import javax.inject.Inject

@HiltViewModel
class StudyViewModel @Inject constructor(
    private val studyRepository: StudyRepository,
    private val topicRepository: TopicRepository,
    private val userManager: UserManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<StudyUiState>(StudyUiState.Loading)
    val uiState: StateFlow<StudyUiState> = _uiState.asStateFlow()

    private val _studyStats = MutableStateFlow<Result<StudyPatternStats>>(Result.Loading)
    val studyStats: StateFlow<Result<StudyPatternStats>> = _studyStats.asStateFlow()

    private val _recentSessions = MutableStateFlow<Result<List<StudySessionEntity>>>(Result.Loading)
    val recentSessions: StateFlow<Result<List<StudySessionEntity>>> = _recentSessions.asStateFlow()

    private val _currentTopicId = MutableStateFlow<Long?>(null)
    val currentTopicId: StateFlow<Long?> = _currentTopicId.asStateFlow()

    init {
        Timber.d("Initializing ViewModel")
        
        // Check if user is authenticated before loading data
        if (userManager.isUserSignedIn()) {
            loadInitialData()
        } else {
            // Handle unauthenticated state
            _uiState.value = StudyUiState.Error("Please sign in to access study data")
        }
        
        // Observe authentication changes
        viewModelScope.launch {
            userManager.isAuthenticated.collect { isAuthenticated ->
                if (isAuthenticated) {
                    loadInitialData()
                } else {
                    _uiState.value = StudyUiState.Loading
                    _recentSessions.value = Result.Success(emptyList())
                    _studyStats.value = Result.Success(StudyPatternStats(0, 0, 0, "", 0, 0, 0f))
                }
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
        viewModelScope.launch {
            try {
                Timber.d("Initial check for sessions")
                _uiState.value = StudyUiState.Loading
                studyRepository.getRecentSessions()
                    .flowOn(Dispatchers.IO)
                    .catch { error ->
                        Timber.e(error, "Error checking sessions")
                        _uiState.value = StudyUiState.Error(error.message ?: "Failed to check sessions")
                    }
                    .distinctUntilChanged()
                    .collect { result ->
                        Timber.d("Session check result: $result")
                        when (result) {
                            is Result.Success -> {
                                if (result.data.isEmpty()) {
                                    Timber.d("No sessions found, adding test data")
                                    try {
                                        studyRepository.addTestData()
                                        Timber.d("Test data added successfully")
                                    } catch (e: Exception) {
                                        Timber.e(e, "Error adding test data")
                                    }
                                }
                                // Load study data
                                loadRecentSessions()
                                loadStudyStats()
                                _uiState.value = StudyUiState.Idle
                            }
                            is Result.Error -> {
                                Timber.e(result.exception, "Error checking sessions")
                                _uiState.value = StudyUiState.Error(result.exception.message ?: "Failed to check sessions")
                                // Still try to load data even if check fails
                                loadRecentSessions()
                                loadStudyStats()
                                _uiState.value = StudyUiState.Idle
                            }
                            Result.Loading -> {
                                _uiState.value = StudyUiState.Loading
                            }
                        }
                    }
            } catch (e: Exception) {
                Timber.e(e, "Error during initialization")
                _uiState.value = StudyUiState.Error(e.message ?: "Failed to initialize")
                // Still try to load data even if initialization fails
                loadRecentSessions()
                loadStudyStats()
                _uiState.value = StudyUiState.Idle
            }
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

            // Update session end time
            val endTime = System.currentTimeMillis()
            val session = StudySessionEntity(
                sessionId = sessionId,
                userId = userManager.userIdForDatabase ?: 1L,
                startTime = currentState.startTime,
                endTime = endTime,
                duration = (endTime - currentState.startTime).toInt(),
                sessionType = SessionType.FOCUS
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
        viewModelScope.launch {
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
        viewModelScope.launch {
            Timber.d("Starting to load study stats")
            val currentTime = System.currentTimeMillis()
            val thirtyDaysAgo = currentTime - (30L * 24 * 60 * 60 * 1000)
            
            Timber.d("Loading stats from ${thirtyDaysAgo} to ${currentTime}")
            studyRepository.getStudyPatternStats(thirtyDaysAgo, currentTime)
                .flowOn(Dispatchers.IO)
                .onStart { _studyStats.value = Result.Loading }
                .catch { error ->
                    Timber.e(error, "Error loading stats")
                    _studyStats.value = Result.Error(Exception(error))
                }
                .distinctUntilChanged()
                .collect { result ->
                    Timber.d("Received stats result: $result")
                    _studyStats.value = mapStudyPatternStats(result)
                }
        }
    }

    /**
     * Maps between StudyPatternStats types to avoid type mismatch
     */
    private fun mapStudyPatternStats(
        result: Result<StudyRepository.StudyPatternStats>
    ): Result<com.example.upscmate.data.model.study.StudyPatternStats> {
        return when (result) {
            is Result.Success -> {
                val repoStats = result.data
                Result.Success(
                    com.example.upscmate.data.model.study.StudyPatternStats(
                        totalSessions = repoStats.totalSessions,
                        totalFocusTime = repoStats.totalFocusTime,
                        averageSessionDuration = repoStats.averageSessionDuration,
                        mostProductiveTimeOfDay = repoStats.mostProductiveTimeOfDay,
                        totalDaysStudied = repoStats.totalDaysStudied,
                        streakDays = repoStats.streakDays,
                        averageSessionsPerDay = repoStats.averageSessionsPerDay
                    )
                )
            }
            is Result.Error -> Result.Error(result.exception)
            Result.Loading -> Result.Loading
        }
    }
}
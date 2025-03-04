package com.example.upscmate.ui.screens.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.entity.study.SessionType
import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.model.study.StudyPatternStats
import com.example.upscmate.data.repository.study.StudyRepository
import com.example.upscmate.data.model.study.StudyUiState
import com.example.upscmate.data.repository.syllabus.SyllabusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StudyViewModel @Inject constructor(
    private val studyRepository: StudyRepository,
    private val syllabusRepository: SyllabusRepository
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
        android.util.Log.d("StudyViewModel", "Initializing ViewModel")
        
        // First check and add test data if needed, then load data once
        viewModelScope.launch {
            try {
                android.util.Log.d("StudyViewModel", "Initial check for sessions")
                _uiState.value = StudyUiState.Loading
                studyRepository.getRecentSessions()
                    .flowOn(Dispatchers.IO)
                    .catch { error ->
                        android.util.Log.e("StudyViewModel", "Error checking sessions", error)
                        _uiState.value = StudyUiState.Error(error.message ?: "Failed to check sessions")
                    }
                    .distinctUntilChanged()
                    .collect { result ->
                        android.util.Log.d("StudyViewModel", "Session check result: $result")
                        when (result) {
                            is Result.Success -> {
                                if (result.data.isEmpty()) {
                                    android.util.Log.d("StudyViewModel", "No sessions found, adding test data")
                                    try {
                                        studyRepository.addTestData()
                                        android.util.Log.d("StudyViewModel", "Test data added successfully")
                                    } catch (e: Exception) {
                                        android.util.Log.e("StudyViewModel", "Error adding test data", e)
                                    }
                                }
                                // Load data and ensure UI is in Idle state for interaction
                                loadInitialData()
                                _uiState.value = StudyUiState.Idle
                            }
                            is Result.Error -> {
                                android.util.Log.e("StudyViewModel", "Error checking sessions", result.exception)
                                _uiState.value = StudyUiState.Error(result.exception.message ?: "Failed to check sessions")
                                // Still try to load data even if check fails
                                loadInitialData()
                                _uiState.value = StudyUiState.Idle
                            }
                            Result.Loading -> {
                                _uiState.value = StudyUiState.Loading
                            }
                        }
                    }
            } catch (e: Exception) {
                android.util.Log.e("StudyViewModel", "Error during initialization", e)
                _uiState.value = StudyUiState.Error(e.message ?: "Failed to initialize")
                // Still try to load data even if initialization fails
                loadInitialData()
                _uiState.value = StudyUiState.Idle
            }
        }
    }

    fun setCurrentTopic(topicId: Long) {
        _currentTopicId.value = topicId
    }

    fun markCurrentTopicAsCompleted() {
        viewModelScope.launch {
            _currentTopicId.value?.let { topicId ->
                syllabusRepository.markTopicAsCompleted(topicId)
            }
        }
    }

    private fun loadInitialData() {
        loadRecentSessions()
        loadStudyStats()
    }

    fun startStudySession(topicIds: List<Long>, durationMinutes: Int) {
        viewModelScope.launch {
            _uiState.value = StudyUiState.Loading
            val currentTime = System.currentTimeMillis()
            
            val session = StudySessionEntity(
                startTime = currentTime,
                duration = durationMinutes * 60 * 1000,
                sessionType = SessionType.FOCUS.toString()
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
            val session = StudySessionEntity(
                sessionId = sessionId,
                startTime = currentState.startTime,
                duration = (System.currentTimeMillis() - currentState.startTime).toInt(),
                sessionType = SessionType.FOCUS.toString()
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
            android.util.Log.d("StudyViewModel", "Starting to load recent sessions")
            studyRepository.getRecentSessions()
                .flowOn(Dispatchers.IO)
                .onStart { _recentSessions.value = Result.Loading }
                .catch { error ->
                    android.util.Log.e("StudyViewModel", "Error loading sessions", error)
                    _recentSessions.value = Result.Error(Exception(error))
                }
                .distinctUntilChanged()
                .collect { result ->
                    android.util.Log.d("StudyViewModel", "Received session result: $result")
                    _recentSessions.value = result
                }
        }
    }

    private fun loadStudyStats() {
        viewModelScope.launch {
            android.util.Log.d("StudyViewModel", "Starting to load study stats")
            val currentTime = System.currentTimeMillis()
            val thirtyDaysAgo = currentTime - (30L * 24 * 60 * 60 * 1000)
            
            android.util.Log.d("StudyViewModel", "Loading stats from ${thirtyDaysAgo} to ${currentTime}")
            studyRepository.getStudyPatternStats(thirtyDaysAgo, currentTime)
                .flowOn(Dispatchers.IO)
                .onStart { _studyStats.value = Result.Loading }
                .catch { error ->
                    android.util.Log.e("StudyViewModel", "Error loading stats", error)
                    _studyStats.value = Result.Error(Exception(error))
                }
                .distinctUntilChanged()
                .collect { result ->
                    android.util.Log.d("StudyViewModel", "Received stats result: $result")
                    _studyStats.value = result
                }
        }
    }
}
package com.example.upscmate.ui.screens.study

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.model.firestore.FirestoreStudySession
import com.example.upscmate.data.repository.firestore.SessionStats
import com.example.upscmate.data.repository.firestore.StudySessionRepository
import com.example.upscmate.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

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
                    _todaysSessions.value = Resource.error("Failed to load sessions: ${e.message}", e as? Exception)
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
package com.example.upscmate.ui.viewmodel.study

import android.content.Context
import android.os.Parcelable
import android.os.PowerManager
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize
import timber.log.Timber

@Parcelize
data class StudySessionState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val isMinimized: Boolean = false,
    val startTime: Long = 0,
    val pauseStartTime: Long = 0,
    val totalPausedTimeMs: Long = 0,
    val elapsedTimeMs: Long = 0,
    val currentSubjectId: Long? = null,
    val currentSubjectName: String? = null,
    val currentTopicIds: List<Long> = emptyList(),
    val currentTopicNames: List<String> = emptyList(),
    val activityLevel: Float = 1.0f,
    val interactionCount: Int = 0,
    val sessionsCompleted: Int = 0,
    val totalStudyTimeMs: Long = 0,
    val dailyStudyTimeMs: Long = 0,
    val weeklyStudyTimeMs: Long = 0,
    val notes: String = ""
) : Parcelable

@dagger.hilt.android.lifecycle.HiltViewModel
class StudySessionViewModel @javax.inject.Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val studyRepository: com.example.upscmate.data.repository.study.StudyRepository,
    private val userManager: com.example.upscmate.data.manager.UserManager
) : ViewModel() {
    private val _sessionState = MutableStateFlow(
        savedStateHandle.get<StudySessionState>("session_state") ?: StudySessionState()
    )
    val sessionState: StateFlow<StudySessionState> = _sessionState.asStateFlow()
    
    private var timerJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var inactivityCheckJob: Job? = null
    private var lastInteractionTime = System.currentTimeMillis()
    
    // Constants
    private val INACTIVITY_THRESHOLD_MS = 3 * 60 * 1000L // 3 minutes
    private val INACTIVITY_CHECK_INTERVAL_MS = 30 * 1000L // 30 seconds

    init {
        // Restore state from SavedStateHandle
        viewModelScope.launch {
            _sessionState.collect { state ->
                savedStateHandle["session_state"] = state
            }
        }
    }

    /**
     * Setup wake lock to keep timer running when screen is off
     */
    fun setupWakeLock(context: Context) {
        wakeLock = (context.getSystemService(Context.POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "UPSCMate::StudySession")
    }

    /**
     * Start a new study session
     */
    fun startSession(subjectId: Long?, subjectName: String?, topicIds: List<Long> = emptyList(), topicNames: List<String> = emptyList()) {
        timerJob?.cancel()
        
        // Record start time
        val now = System.currentTimeMillis()
        
        _sessionState.update { state ->
            state.copy(
                isRunning = true,
                isPaused = false,
                isMinimized = false,
                startTime = now,
                pauseStartTime = 0L,
                totalPausedTimeMs = 0L,
                elapsedTimeMs = 0L,
                currentSubjectId = subjectId,
                currentSubjectName = subjectName,
                currentTopicIds = topicIds,
                currentTopicNames = topicNames,
                interactionCount = 0,
                activityLevel = 1.0f
            )
        }
        
        startSessionTimer()
        startInactivityCheck()
        acquireWakeLock()
        
        Timber.d("Study session started: subject=$subjectName, topics=${topicNames.joinToString()}")
    }
    
    /**
     * Register user interaction to detect inactivity
     */
    fun registerInteraction() {
        lastInteractionTime = System.currentTimeMillis()
        
        _sessionState.update { state ->
            state.copy(
                interactionCount = state.interactionCount + 1,
                activityLevel = calculateActivityLevel(state.interactionCount + 1, state.elapsedTimeMs)
            )
        }
    }
    
    /**
     * Calculate activity level based on interactions per minute
     */
    private fun calculateActivityLevel(interactions: Int, elapsedMs: Long): Float {
        if (elapsedMs < 60000L) return 1.0f // First minute is always active
        
        val minutes = elapsedMs / 60000f
        val interactionsPerMinute = interactions / minutes
        
        // Scale: 0-1 interactions/min = 0.3, 1-3 = 0.6, 3+ = 1.0
        return when {
            interactionsPerMinute >= 3 -> 1.0f
            interactionsPerMinute >= 1 -> 0.6f
            else -> 0.3f
        }
    }

    /**
     * Check for inactivity to detect if user has stopped studying
     */
    private fun startInactivityCheck() {
        inactivityCheckJob?.cancel()
        inactivityCheckJob = viewModelScope.launch {
            while (isActive && _sessionState.value.isRunning && !_sessionState.value.isPaused) {
                val currentTime = System.currentTimeMillis()
                val timeSinceLastInteraction = currentTime - lastInteractionTime
                
                if (timeSinceLastInteraction > INACTIVITY_THRESHOLD_MS) {
                    Timber.d("Inactivity detected (${timeSinceLastInteraction/1000}s) - auto-pausing session")
                    pauseSession(isAutoPause = true)
                }
                
                delay(INACTIVITY_CHECK_INTERVAL_MS)
            }
        }
    }

    /**
     * Start the session timer to track elapsed time
     */
    private fun startSessionTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            try {
                while (isActive && _sessionState.value.isRunning) {
                if (!_sessionState.value.isPaused) {
                    val now = System.currentTimeMillis()
                    val startTime = _sessionState.value.startTime
                    val totalPausedTime = _sessionState.value.totalPausedTimeMs
                    val elapsedTime = now - startTime - totalPausedTime
                    
                    _sessionState.update { state ->
                        state.copy(
                            elapsedTimeMs = elapsedTime,
                            activityLevel = calculateActivityLevel(state.interactionCount, elapsedTime)
                        )
                    }
                }
                delay(1000) // Update every second
            }
            } finally {
                releaseWakeLock()
            }
        }
    }

    /**
     * Toggle between pause and resume
     */
    fun togglePause() {
        if (_sessionState.value.isPaused) {
            resumeSession()
        } else {
            pauseSession()
        }
    }

    /**
     * Pause the current session
     */
    fun pauseSession(isAutoPause: Boolean = false) {
        if (_sessionState.value.isPaused) return
        
        val now = System.currentTimeMillis()
        
        _sessionState.update { state ->
            state.copy(
                isPaused = true,
                pauseStartTime = now
            )
        }
        
        if (isAutoPause) {
            Timber.d("Session auto-paused due to inactivity")
        } else {
            Timber.d("Session manually paused")
        }
    }

    /**
     * Resume a paused session
     */
    fun resumeSession() {
        if (!_sessionState.value.isPaused) return
        
        val now = System.currentTimeMillis()
        val pausedTime = now - _sessionState.value.pauseStartTime
        
        _sessionState.update { state ->
            state.copy(
                isPaused = false,
                pauseStartTime = 0L,
                totalPausedTimeMs = state.totalPausedTimeMs + pausedTime
            )
        }
        
        // Reset inactivity tracker
        lastInteractionTime = now
        startInactivityCheck()
        
        Timber.d("Session resumed after ${pausedTime/1000} seconds pause")
    }

    /**
     * End the current session and save statistics
     */
    fun endSession(saveSession: Boolean = true) {
        val currentState = _sessionState.value

        if (saveSession && currentState.isRunning) {
            val elapsedTimeMs = currentState.elapsedTimeMs

            // Don't count sessions less than 1 minute
            if (elapsedTimeMs > 60000L) {
                // Save session data
                viewModelScope.launch {
                    try {
                        val userId = userManager.userIdForDatabase ?: 1L // Default to 1L if null
                        val sessionEntity = com.example.upscmate.data.database.entity.study.StudySessionEntity(
                            userId = userId,
                            startTime = currentState.startTime,
                            endTime = System.currentTimeMillis(),
                            duration = elapsedTimeMs.toInt(),
                            sessionType = com.example.upscmate.data.database.entity.study.SessionType.FOCUS, // Assuming standard study session is FOCUS
                            progressPercentage = 100f, // Or calculated based on topics?
                            completed = true
                        )

                        val result = studyRepository.startSession(
                            session = sessionEntity,
                            topicIds = currentState.currentTopicIds
                        )
                        
                        if (result is com.example.upscmate.data.model.Result.Success) {
                            Timber.d("Session successfully saved with ID: ${result.data}")
                        } else {
                            Timber.e("Failed to save session: ${(result as? com.example.upscmate.data.model.Result.Error)?.exception?.message}")
                        }

                        // Update local state
                        _sessionState.update { state ->
                            state.copy(
                                sessionsCompleted = state.sessionsCompleted + 1,
                                totalStudyTimeMs = state.totalStudyTimeMs + elapsedTimeMs,
                                dailyStudyTimeMs = state.dailyStudyTimeMs + elapsedTimeMs,
                                weeklyStudyTimeMs = state.weeklyStudyTimeMs + elapsedTimeMs
                            )
                        }
                    } catch (e: Exception) {
                        Timber.e(e, "Failed to save study session: ${e.message}")
                    }
                }

                Timber.d("Study session completed: ${elapsedTimeMs/60000} minutes, activity level: ${currentState.activityLevel}")
            } else {
                Timber.d("Study session discarded: too short (${elapsedTimeMs/1000} seconds)")
            }
        }
        
        // Stop timers and release resources
        timerJob?.cancel()
        inactivityCheckJob?.cancel()
        releaseWakeLock()
        
        _sessionState.update { state ->
            state.copy(
                isRunning = false,
                isPaused = false,
                elapsedTimeMs = 0L,
                notes = ""
            )
        }
    }
    
    /**
     * Update notes for the current session
     */
    fun updateNotes(notes: String) {
        _sessionState.update { state ->
            state.copy(notes = notes)
        }
    }

    /**
     * Minimize the session UI to a floating control
     */
    fun minimizeSession() {
        _sessionState.update { it.copy(isMinimized = true) }
    }

    /**
     * Restore the minimized session UI to full view
     */
    fun restoreSession() {
        _sessionState.update { it.copy(isMinimized = false) }
    }

    /**
     * Format milliseconds into a human-readable duration string (HH:MM:SS)
     */
    fun formatTime(timeMs: Long): String {
        val totalSeconds = (timeMs / 1000).toInt()
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        
        return if (hours > 0) {
            "%d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            "%02d:%02d".format(minutes, seconds)
        }
    }
    
    /**
     * Format minutes for display
     */
    fun formatMinutes(timeMs: Long): String {
        val minutes = timeMs / 60000
        return "$minutes min"
    }

    /**
     * Acquire wake lock to keep CPU running during session
     */
    private fun acquireWakeLock() {
        try {
            wakeLock?.let {
                if (!it.isHeld) {
                    it.acquire(4 * 60 * 60 * 1000L) // 4 hours max
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to acquire wake lock")
        }
    }

    /**
     * Release wake lock when session ends
     */
    private fun releaseWakeLock() {
        try {
            wakeLock?.let {
                if (it.isHeld) {
                    it.release()
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to release wake lock")
        }
    }

    override fun onCleared() {
        val currentState = _sessionState.value
        val elapsedMs = if (currentState.isRunning && currentState.startTime > 0L) {
            (System.currentTimeMillis() - currentState.startTime - currentState.totalPausedTimeMs).coerceAtLeast(0L)
        } else {
            currentState.elapsedTimeMs
        }
        timerJob?.cancel()
        inactivityCheckJob?.cancel()
        releaseWakeLock()

        if (currentState.isRunning && elapsedMs >= 60_000L) {
            val session = com.example.upscmate.data.database.entity.study.StudySessionEntity(
                userId = userManager.userIdForDatabase ?: 1L,
                startTime = currentState.startTime,
                endTime = System.currentTimeMillis(),
                duration = elapsedMs.toInt(),
                sessionType = com.example.upscmate.data.database.entity.study.SessionType.FOCUS,
                completed = false,
                progressPercentage = 0f
            )
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                runCatching { studyRepository.startSession(session, currentState.currentTopicIds) }
                    .onFailure { Timber.e(it, "Failed to persist active session in onCleared") }
            }
        }
        super.onCleared()
    }
}
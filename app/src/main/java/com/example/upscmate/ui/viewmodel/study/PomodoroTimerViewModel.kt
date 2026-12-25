package com.example.upscmate.ui.screens.study.pomodoro

import timber.log.Timber
import android.content.Context
import android.os.Parcelable
import android.os.PowerManager
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.parcelize.Parcelize

@Parcelize
data class TimerState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val isBreakTime: Boolean = false,
    val isMinimized: Boolean = false,
    val soundEnabled: Boolean = true,
    val selectedDuration: Int = 25,
    val remainingSeconds: Int = 25 * 60,
    val progress: Float = 1f,
    val pomodorosCompleted: Int = 0,
    val currentSession: Int = 0,
    val pomoGoal: Int = 4,
    val totalSessions: Int = 4,
    val streak: Int = 0
) : Parcelable

class PomodoroTimerViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _timerState = MutableStateFlow(
        savedStateHandle.get<TimerState>("timer_state") ?: TimerState()
    )
    val timerState: StateFlow<TimerState> = _timerState.asStateFlow()
    
    private var timerJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var startTimeMs: Long = 0
    private var pauseStartMs: Long = 0
    private var pausedTimeMs: Long = 0

    init {
        // Restore state from SavedStateHandle
        viewModelScope.launch {
            _timerState.collect { state ->
                savedStateHandle["timer_state"] = state
            }
        }
    }

    fun setupWakeLock(context: Context) {
        wakeLock = (context.getSystemService(Context.POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "UPSCMate::PomodoroTimer")
    }

    fun startTimer(durationMinutes: Int) {
        timerJob?.cancel()
        
        val totalSeconds = durationMinutes * 60
        startTimeMs = System.currentTimeMillis()
        pauseStartMs = 0
        pausedTimeMs = 0

        _timerState.update { state ->
            state.copy(
                isRunning = true,
                isPaused = false,
                isMinimized = false,
                remainingSeconds = totalSeconds,
                progress = 1f,
                selectedDuration = durationMinutes
            )
        }

        timerJob = viewModelScope.launch {
            try {
                acquireWakeLock()
                while (isActive && _timerState.value.remainingSeconds > 0) {
                    if (!_timerState.value.isPaused) {
                        val now = System.currentTimeMillis()
                        val elapsed = (now - startTimeMs - pausedTimeMs).coerceAtLeast(0L)
                        val remaining = maxOf(0, totalSeconds - (elapsed / 1000).toInt())
                        
                        _timerState.update { state ->
                            state.copy(
                                remainingSeconds = remaining,
                                progress = remaining.toFloat() / totalSeconds
                            )
                        }

                        if (remaining <= 0) {
                            handleTimerCompletion()
                            break
                        }
                    }
                    delay(100)
                }
            } finally {
                releaseWakeLock()
            }
        }
    }

    fun togglePause() {
        val currentState = _timerState.value
        val now = System.currentTimeMillis()
        if (currentState.isPaused) {
            // Resume: accumulate pause duration without resetting startTimeMs
            if (pauseStartMs > 0L) {
                pausedTimeMs += (now - pauseStartMs).coerceAtLeast(0L)
                pauseStartMs = 0L
            }
            _timerState.update { it.copy(isPaused = false) }
        } else {
            // Pause: record when pause began
            pauseStartMs = now
            _timerState.update { it.copy(isPaused = true) }
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        releaseWakeLock()
        startTimeMs = 0
        pauseStartMs = 0
        pausedTimeMs = 0
        _timerState.value = TimerState()
    }

    fun minimizeTimer() {
        _timerState.update { it.copy(isMinimized = true) }
    }

    fun restoreTimer() {
        _timerState.update { it.copy(isMinimized = false) }
    }

    private fun handleTimerCompletion() {
        val currentState = _timerState.value
        
        if (currentState.isBreakTime) {
            _timerState.update { state ->
                state.copy(
                    currentSession = (state.currentSession + 1) % state.totalSessions
                )
            }
            startFocusSession()
        } else {
            val newCompleted = currentState.pomodorosCompleted + 1
            _timerState.update { state ->
                state.copy(streak = state.streak + 1)
            }
            startBreakSession(newCompleted)
        }
    }

    private fun startFocusSession() {
        val currentState = _timerState.value
        val duration = currentState.selectedDuration
        _timerState.value = currentState.copy(
            isRunning = false,
            isPaused = false,
            isBreakTime = false,
            remainingSeconds = duration * 60
        )
        startTimer(duration)
    }

    private fun startBreakSession(completedPomodoros: Int) {
        val isLongBreak = completedPomodoros % 4 == 0
        val breakDuration = if (isLongBreak) 15 else 5

        _timerState.value = _timerState.value.copy(
            isRunning = false,
            isPaused = false,
            isBreakTime = true,
            remainingSeconds = breakDuration * 60,
            pomodorosCompleted = completedPomodoros
        )
        startTimer(breakDuration)
    }

    fun resetProgress() {
        _timerState.value = _timerState.value.copy(
            pomodorosCompleted = 0,
            currentSession = 0,
            streak = 0
        )
    }

    fun toggleSound() {
        _timerState.value = _timerState.value.copy(
            soundEnabled = !_timerState.value.soundEnabled
        )
    }

    private fun acquireWakeLock() {
        try {
            wakeLock?.let {
                if (!it.isHeld) {
                    val durationMs = (_timerState.value.remainingSeconds + 60) * 1000L
                    it.acquire(durationMs)
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Exception caught")
        }
    }

    private fun releaseWakeLock() {
        try {
            wakeLock?.let {
                if (it.isHeld) {
                    it.release()
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Exception caught")
        }
    }

    fun formatTime(seconds: Int): String {
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        return "%02d:%02d".format(minutes, remainingSeconds)
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
    }
}
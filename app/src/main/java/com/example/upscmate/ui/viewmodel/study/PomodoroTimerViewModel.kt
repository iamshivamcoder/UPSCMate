package com.example.upscmate.ui.screens.study.pomodoro

import android.content.Context
import android.os.Parcelable
import android.os.PowerManager
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.first
import kotlinx.parcelize.Parcelize
import timber.log.Timber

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
    private var lastTimerMs: Long = 0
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
        lastTimerMs = System.currentTimeMillis()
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
                        val elapsed = now - lastTimerMs - pausedTimeMs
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
        if (currentState.isPaused) {
            // Resume
            pausedTimeMs += System.currentTimeMillis() - lastTimerMs
            lastTimerMs = System.currentTimeMillis()
            _timerState.update { it.copy(isPaused = false) }
        } else {
            // Pause
            lastTimerMs = System.currentTimeMillis()
            _timerState.update { it.copy(isPaused = true) }
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        releaseWakeLock()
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
                    currentSession = (state.currentSession + 1) % state.totalSessions,
                    streak = if (!state.isBreakTime) state.streak + 1 else state.streak
                )
            }
            startFocusSession()
        } else {
            val newCompleted = currentState.pomodorosCompleted + 1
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
            Timber.e(e)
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
            Timber.e(e)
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
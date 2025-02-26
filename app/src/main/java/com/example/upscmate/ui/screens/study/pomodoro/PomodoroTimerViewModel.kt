package com.example.upscmate.ui.screens.study.pomodoro

import android.os.Parcelable
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.upscmate.ui.theme.ThemeConfig
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import android.content.Context
import android.os.PowerManager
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
            e.printStackTrace()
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
            e.printStackTrace()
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
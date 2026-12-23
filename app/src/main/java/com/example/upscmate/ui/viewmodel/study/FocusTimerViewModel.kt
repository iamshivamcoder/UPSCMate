package com.example.upscmate.ui.viewmodel.study

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.viewModelScope
import com.example.upscmate.service.FocusTimerService
import com.example.upscmate.util.AnalyticsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class FocusTimerState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val elapsedTimeSeconds: Int = 0,
    val remainingTimeSeconds: Int = 0,
    val progress: Float = 0f,
    val goalDurationMinutes: Int = 25,
    val focusBreaks: Int = 0,
    val appSwitches: Int = 0,
    val studyTopic: String = "",
    val studySubject: String = "",
    val studyGoal: String = ""
)

/**
 * ViewModel that manages the Focus Timer functionality.
 * Uses a foreground service to track focus time even when the app is in background.
 */
@HiltViewModel
class FocusTimerViewModel @Inject constructor(
    application: Application,
    private val analyticsManager: AnalyticsManager
) : AndroidViewModel(application), DefaultLifecycleObserver {

    private val _timerState = MutableStateFlow(FocusTimerState())
    val timerState: StateFlow<FocusTimerState> = _timerState.asStateFlow()
    
    private var focusService: FocusTimerService? = null
    private var bound = false
    private var appInForeground = true
    private var uiUpdateJob: kotlinx.coroutines.Job? = null
    
    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as? FocusTimerService.LocalBinder
            focusService = binder?.getService()
            bound = true
            startUiUpdateLoop()
        }
        
        override fun onServiceDisconnected(name: ComponentName?) {
            uiUpdateJob?.cancel()
            uiUpdateJob = null
            focusService = null
            bound = false
        }
    }
    
    /**
     * Bind to the focus timer service
     */
    fun bindService() {
        if (bound) return
        val intent = Intent(getApplication(), FocusTimerService::class.java)
        runCatching {
            getApplication<Application>().bindService(
                intent,
                connection,
                Context.BIND_AUTO_CREATE
            )
        }.onFailure { Timber.e(it, "Failed to bind FocusTimerService") }
    }
    
    /**
     * Unbind from the focus timer service
     */
    fun unbindService() {
        uiUpdateJob?.cancel()
        uiUpdateJob = null
        if (bound) {
            runCatching {
                getApplication<Application>().unbindService(connection)
            }.onFailure { Timber.w(it, "FocusTimerService already unbound") }
            bound = false
            focusService = null
        }
    }
    
    /**
     * Start a focus timer session
     */
    fun startFocusTimer(
        durationMinutes: Int = 25,
        topic: String = "",
        subject: String = "",
        goal: String = ""
    ) {
        val intent = Intent(getApplication(), FocusTimerService::class.java).apply {
            action = FocusTimerService.ACTION_START
            putExtra(FocusTimerService.EXTRA_DURATION, durationMinutes)
            putExtra(FocusTimerService.EXTRA_TOPIC, topic)
            putExtra(FocusTimerService.EXTRA_SUBJECT, subject)
            putExtra(FocusTimerService.EXTRA_GOAL, goal)
        }
        
        androidx.core.content.ContextCompat.startForegroundService(getApplication(), intent)
        bindService()
        
        _timerState.update { 
            it.copy(
                isRunning = true,
                isPaused = false,
                goalDurationMinutes = durationMinutes,
                remainingTimeSeconds = durationMinutes * 60,
                studyTopic = topic,
                studySubject = subject,
                studyGoal = goal
            )
        }
    }
    
    /**
     * Pause the timer
     */
    fun pauseTimer() {
        val intent = Intent(getApplication(), FocusTimerService::class.java).apply {
            action = FocusTimerService.ACTION_PAUSE
        }
        runCatching { getApplication<Application>().startService(intent) }
        _timerState.update { it.copy(isPaused = true) }
    }
    
    /**
     * Resume the timer
     */
    fun resumeTimer() {
        val intent = Intent(getApplication(), FocusTimerService::class.java).apply {
            action = FocusTimerService.ACTION_RESUME
        }
        runCatching { getApplication<Application>().startService(intent) }
        _timerState.update { it.copy(isPaused = false) }
    }
    
    /**
     * Stop the timer
     */
    fun stopTimer() {
        uiUpdateJob?.cancel()
        uiUpdateJob = null
        val intent = Intent(getApplication(), FocusTimerService::class.java).apply {
            action = FocusTimerService.ACTION_STOP
        }
        runCatching { getApplication<Application>().startService(intent) }
        unbindService()
        _timerState.value = FocusTimerState()
    }
    
    /**
     * Format the remaining time as a string (MM:SS)
     */
    fun formatTime(seconds: Int): String {
        val safeSeconds = seconds.coerceAtLeast(0)
        val minutes = safeSeconds / 60
        val remainingSeconds = safeSeconds % 60
        return "%02d:%02d".format(minutes, remainingSeconds)
    }
    
    /**
     * Start a loop that updates the UI state from the service (cancelling any previous loop)
     */
    private fun startUiUpdateLoop() {
        uiUpdateJob?.cancel()
        uiUpdateJob = viewModelScope.launch {
            while (isActive) {
                updateTimerState()
                delay(500)
            }
        }
    }
    
    /**
     * Update the timer state from the service
     */
    private fun updateTimerState() {
        focusService ?: return
        
        if (!bound) return
        
        _timerState.update { currentState ->
            currentState.copy(
                isRunning = focusService?.isTimerRunning() ?: false,
                isPaused = focusService?.isTimerPaused() ?: false,
                elapsedTimeSeconds = focusService?.getElapsedTimeSeconds() ?: 0,
                remainingTimeSeconds = focusService?.getRemainingTimeSeconds() ?: 0,
                progress = focusService?.getProgress() ?: 0f,
                focusBreaks = focusService?.getFocusBreakCount() ?: 0,
                appSwitches = focusService?.getAppSwitchCount() ?: 0,
                goalDurationMinutes = focusService?.getTotalDuration() ?: 25
            )
        }
    }
    
    // Lifecycle Observer methods to track app foreground/background state
    
    override fun onResume(owner: LifecycleOwner) {
        appInForeground = true
        notifyAppForeground()
    }
    
    override fun onPause(owner: LifecycleOwner) {
        appInForeground = false
        notifyAppBackground()
    }
    
    private fun notifyAppForeground() {
        // Update the service that the app is in foreground
        focusService?.recordAppSwitch("com.example.upscmate")
    }
    
    private fun notifyAppBackground() {
        // Update the service that the app went to background
        focusService?.recordAppSwitch("background")
    }
    
    override fun onCleared() {
        super.onCleared()
        unbindService()
    }
}
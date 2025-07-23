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
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.upscmate.service.FocusTimerService
import com.example.upscmate.util.AnalyticsManager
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
 * This replaces the old PomodoroTimerViewModel with a more robust implementation
 * that uses a foreground service to track focus time even when the app is in background.
 */
class FocusTimerViewModel @Inject constructor(
    application: Application,
    private val analyticsManager: AnalyticsManager
) : AndroidViewModel(application), DefaultLifecycleObserver {

    constructor(application: Application) : this(
        application,
        (application.applicationContext as com.example.upscmate.UPSCMateApplication).let {
            it.analyticsManager ?: throw IllegalStateException("AnalyticsManager not initialized")
        }
    )

    private val _timerState = MutableStateFlow(FocusTimerState())
    val timerState: StateFlow<FocusTimerState> = _timerState.asStateFlow()
    
    private var focusService: FocusTimerService? = null
    private var bound = false
    private var appInForeground = true
    
    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as? FocusTimerService.LocalBinder
            focusService = binder?.getService()
            bound = true
            
            // Start UI update loop when bound
            startUiUpdateLoop()
        }
        
        override fun onServiceDisconnected(name: ComponentName?) {
            focusService = null
            bound = false
        }
    }
    
    /**
     * Bind to the focus timer service
     */
    fun bindService() {
        val intent = Intent(getApplication(), FocusTimerService::class.java)
        getApplication<Application>().bindService(
            intent, 
            connection, 
            Context.BIND_AUTO_CREATE
        )
    }
    
    /**
     * Unbind from the focus timer service
     */
    fun unbindService() {
        if (bound) {
            getApplication<Application>().unbindService(connection)
            bound = false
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
        
        getApplication<Application>().startService(intent)
        bindService()
        
        _timerState.update { 
            it.copy(
                isRunning = true,
                isPaused = false,
                goalDurationMinutes = durationMinutes,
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
        getApplication<Application>().startService(intent)
        
        _timerState.update { it.copy(isPaused = true) }
    }
    
    /**
     * Resume the timer
     */
    fun resumeTimer() {
        val intent = Intent(getApplication(), FocusTimerService::class.java).apply {
            action = FocusTimerService.ACTION_RESUME
        }
        getApplication<Application>().startService(intent)
        
        _timerState.update { it.copy(isPaused = false) }
    }
    
    /**
     * Stop the timer
     */
    fun stopTimer() {
        val intent = Intent(getApplication(), FocusTimerService::class.java).apply {
            action = FocusTimerService.ACTION_STOP
        }
        getApplication<Application>().startService(intent)
        
        _timerState.update {
            FocusTimerState()
        }
    }
    
    /**
     * Format the remaining time as a string (MM:SS)
     */
    fun formatTime(seconds: Int): String {
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        return "%02d:%02d".format(minutes, remainingSeconds)
    }
    
    /**
     * Start a loop that updates the UI state from the service
     */
    private fun startUiUpdateLoop() {
        viewModelScope.launch {
            while (isActive) {
                updateTimerState()
                delay(500)  // Update every half second
            }
        }
    }
    
    /**
     * Update the timer state from the service
     */
    private fun updateTimerState() {
        val service = focusService ?: return
        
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
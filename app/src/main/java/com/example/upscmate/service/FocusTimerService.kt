package com.example.upscmate.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.example.upscmate.MainActivity
import com.example.upscmate.R
import com.example.upscmate.util.AnalyticsManager
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject

/**
 * A foreground service that implements a Forest-like focus timer
 * - Tracks user focus time even when the app is minimized
 * - Records session data to Firebase
 * - Provides app usage tracking
 * - Cannot be easily interrupted without consequences
 */
@AndroidEntryPoint
class FocusTimerService : Service() {
    
    companion object {
        private const val NOTIFICATION_CHANNEL_ID = "focus_timer_channel"
        private const val NOTIFICATION_ID = 1001
        private const val APP_CHECK_INTERVAL = 1000L // Check active app every second
        
        const val ACTION_START = "com.example.upscmate.ACTION_START_FOCUS"
        const val ACTION_PAUSE = "com.example.upscmate.ACTION_PAUSE_FOCUS"
        const val ACTION_RESUME = "com.example.upscmate.ACTION_RESUME_FOCUS"
        const val ACTION_STOP = "com.example.upscmate.ACTION_STOP_FOCUS"
        const val ACTION_UPDATE = "com.example.upscmate.ACTION_UPDATE_FOCUS"
        
        const val EXTRA_DURATION = "duration_minutes"
        const val EXTRA_TOPIC = "study_topic"
        const val EXTRA_SUBJECT = "study_subject"
        const val EXTRA_GOAL = "study_goal"
    }
    
    @Inject
    lateinit var analyticsManager: AnalyticsManager
    
    @Inject
    lateinit var userManager: com.example.upscmate.data.manager.UserManager
    
    @Inject
    lateinit var firestore: FirebaseFirestore

    private val binder = LocalBinder()
    private var wakeLock: PowerManager.WakeLock? = null
    private val serviceJob = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.Main + serviceJob)
    private var appMonitorJob: kotlinx.coroutines.Job? = null
    private var periodicUpdateJob: kotlinx.coroutines.Job? = null
    private var autoStopJob: kotlinx.coroutines.Job? = null
    
    // Timer state
    private var isRunning = false
    private var isPaused = false
    private var startTimeMs = 0L
    private var pausedTimeMs = 0L
    private var totalPausedTimeMs = 0L
    private var lastCheckedTimeMs = 0L
    private var goalDurationMinutes = 25
    private var elapsedTimeSeconds = 0
    private var studyTopic = ""
    private var studySubject = ""
    private var studyGoal = ""
    
    // Session data
    private var sessionId = ""
    private var focusBreaks = 0
    private var appSwitches = 0
    private var lastForegroundPackage = ""
    
    public inner class LocalBinder : Binder() {
        fun getService(): FocusTimerService = this@FocusTimerService
        
        fun getRemainingTimeSeconds(): Int {
            val goalSeconds = goalDurationMinutes * 60
            return maxOf(0, goalSeconds - getElapsedTimeSeconds())
        }
        
        fun getElapsedTimeSeconds(): Int {
            if (!isRunning) return elapsedTimeSeconds
            
            val now = System.currentTimeMillis()
            val adjustedStartTime = startTimeMs + totalPausedTimeMs
            
            return if (isPaused) {
                elapsedTimeSeconds
            } else {
                ((now - adjustedStartTime) / 1000).toInt()
            }
        }
        
        fun getProgress(): Float {
            val goalSeconds = goalDurationMinutes * 60
            val elapsed = getElapsedTimeSeconds().toFloat()
            return (elapsed / goalSeconds).coerceIn(0f, 1f)
        }
        
        fun isTimerRunning(): Boolean = isRunning
        fun isTimerPaused(): Boolean = isPaused
        fun getFocusBreakCount(): Int = focusBreaks
        fun getAppSwitchCount(): Int = appSwitches
        fun getTotalDuration(): Int = goalDurationMinutes
    }
    
    fun isTimerRunning(): Boolean = isRunning
    
    fun isTimerPaused(): Boolean = isPaused
    
    fun getElapsedTimeSeconds(): Int = binder.getElapsedTimeSeconds()
    
    fun getRemainingTimeSeconds(): Int = binder.getRemainingTimeSeconds()
    
    fun getProgress(): Float = binder.getProgress()
    
    fun getFocusBreakCount(): Int = focusBreaks
    
    fun getAppSwitchCount(): Int = appSwitches
    
    fun getTotalDuration(): Int = goalDurationMinutes
    
    override fun onCreate() {
        super.onCreate()
        setupWakeLock()
        createNotificationChannel()
    }
    
    override fun onBind(intent: Intent?): IBinder {
        return binder
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val durationMinutes = intent.getIntExtra(EXTRA_DURATION, 25)
                val topic = intent.getStringExtra(EXTRA_TOPIC) ?: ""
                val subject = intent.getStringExtra(EXTRA_SUBJECT) ?: ""
                val goal = intent.getStringExtra(EXTRA_GOAL) ?: ""
                startFocusTimer(durationMinutes, topic, subject, goal)
            }
            ACTION_PAUSE -> pauseTimer()
            ACTION_RESUME -> resumeTimer()
            ACTION_STOP -> stopTimer()
            ACTION_UPDATE -> updateNotification()
        }
        
        return START_NOT_STICKY
    }
    
    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        if (isRunning && !isPaused) {
            // User removed the app from recents while timer was running
            recordFocusBreak("app_removed")
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
        releaseWakeLock()
        
        // If the service is being destroyed while the timer is still running,
        // record this as an incomplete session
        if (isRunning) {
            recordSessionEnd(successful = false)
        }
    }
    
    private fun setupWakeLock() {
        wakeLock = (getSystemService(Context.POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "UPSCMate::FocusTimerService")
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Focus Timer"
            val descriptionText = "Shows the current focus timer status"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(NOTIFICATION_CHANNEL_ID, name, importance).apply {
                description = descriptionText
                setShowBadge(true)
            }
            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun startFocusTimer(durationMinutes: Int, topic: String, subject: String, goal: String) {
        if (isRunning) return
        
        // Initialize timer state
        isRunning = true
        isPaused = false
        startTimeMs = System.currentTimeMillis()
        pausedTimeMs = 0
        totalPausedTimeMs = 0
        elapsedTimeSeconds = 0
        goalDurationMinutes = durationMinutes
        studyTopic = topic
        studySubject = subject
        studyGoal = goal
        focusBreaks = 0
        appSwitches = 0
        sessionId = UUID.randomUUID().toString()
        
        // Start as a foreground service
        startForeground(NOTIFICATION_ID, createNotification())
        
        // Acquire wake lock to keep CPU running
        acquireWakeLock()
        
        // Record session start in Firebase
        recordSessionStart()
        
        // Begin app usage monitoring
        startAppMonitoring()
        
        // Begin periodic updates
        startPeriodicUpdates()
        
        // Log event
        analyticsManager.logEvent("focus_session_started", mapOf(
            "duration" to durationMinutes,
            "topic" to topic,
            "subject" to subject,
            "session_id" to sessionId
        ))
        
        Timber.d("Focus timer started: $durationMinutes minutes")
    }
    
    private fun pauseTimer() {
        if (!isRunning || isPaused) return
        
        isPaused = true
        pausedTimeMs = System.currentTimeMillis()
        updateNotification()
        
        // Log pause event
        analyticsManager.logEvent("focus_session_paused", mapOf(
            "session_id" to sessionId,
            "elapsed_seconds" to elapsedTimeSeconds
        ))
        
        Timber.d("Focus timer paused at ${elapsedTimeSeconds}s")
    }
    
    private fun resumeTimer() {
        if (!isRunning || !isPaused) return
        
        val now = System.currentTimeMillis()
        totalPausedTimeMs += (now - pausedTimeMs)
        isPaused = false
        updateNotification()
        
        // Log resume event
        analyticsManager.logEvent("focus_session_resumed", mapOf(
            "session_id" to sessionId,
            "elapsed_seconds" to elapsedTimeSeconds,
            "pause_duration_seconds" to ((now - pausedTimeMs) / 1000)
        ))
        
        Timber.d("Focus timer resumed")
    }
    
    private fun stopTimer() {
        if (!isRunning) return
        
        // Calculate final elapsed time
        elapsedTimeSeconds = binder.getElapsedTimeSeconds()
        
        // Record session completion
        val isSuccessful = elapsedTimeSeconds >= goalDurationMinutes * 60 * 0.8  // 80% completion is considered successful
        recordSessionEnd(isSuccessful)
        
        // Reset timer state
        isRunning = false
        isPaused = false
        
        // Release resources without permanently killing service scope
        releaseWakeLock()
        appMonitorJob?.cancel()
        periodicUpdateJob?.cancel()
        autoStopJob?.cancel()
        appMonitorJob = null
        periodicUpdateJob = null
        autoStopJob = null
        
        // Stop foreground service
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
        
        Timber.d("Focus timer stopped at ${elapsedTimeSeconds}s (${if (isSuccessful) "completed" else "incomplete"})")
    }
    
    private fun acquireWakeLock() {
        try {
            wakeLock?.let {
                if (!it.isHeld) {
                    it.acquire(goalDurationMinutes * 60 * 1000L + 60000L)  // Add 1 minute buffer
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to acquire wake lock")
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
            Timber.e(e, "Failed to release wake lock")
        }
    }
    
    private fun startAppMonitoring() {
        appMonitorJob?.cancel()
        appMonitorJob = scope.launch {
            while (isActive && isRunning) {
                if (!isPaused) {
                    checkForegroundApp()
                }
                delay(APP_CHECK_INTERVAL)
            }
        }
    }
    
    private fun startPeriodicUpdates() {
        periodicUpdateJob?.cancel()
        periodicUpdateJob = scope.launch {
            while (isActive && isRunning) {
                if (!isPaused) {
                    // Update elapsed time
                    elapsedTimeSeconds = binder.getElapsedTimeSeconds()
                    
                    // Update notification less frequently (only on minute changes)
                    if (elapsedTimeSeconds % 60 == 0) {
                        updateNotification()
                    }
                    
                    // Record progress to Firebase every minute
                    if (elapsedTimeSeconds % 60 == 0 && elapsedTimeSeconds > 0) {
                        recordProgress()
                    }
                    
                    // Check if timer completed
                    if (elapsedTimeSeconds >= goalDurationMinutes * 60) {
                        handleTimerCompletion()
                        break
                    }
                }
                delay(1000)
            }
        }
    }
    
    private fun checkForegroundApp() {
        try {
            val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
            
            val appProcesses = activityManager.runningAppProcesses ?: return
            val ourAppInfo = appProcesses.firstOrNull { 
                it.processName == packageName &&
                it.importance == android.app.ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND 
            }
            
            val isOurAppInForeground = ourAppInfo != null
            
            if (lastForegroundPackage == packageName && !isOurAppInForeground) {
                recordAppSwitch("background")
                lastForegroundPackage = "background"
            } 
            else if (isOurAppInForeground) {
                lastForegroundPackage = packageName
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to check foreground app")
        }
    }
    
    private fun handleTimerCompletion() {
        // Send a local broadcast that the timer completed
        val intent = Intent("com.example.upscmate.FOCUS_TIMER_COMPLETED").apply {
            putExtra("session_id", sessionId)
            putExtra("elapsed_seconds", elapsedTimeSeconds)
            putExtra("focus_breaks", focusBreaks)
        }
        sendBroadcast(intent)
        
        // Record the successful session
        recordSessionEnd(true)
        
        // Update the notification
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val notification = createCompletionNotification()
        notificationManager.notify(NOTIFICATION_ID, notification)
        
        // Stop the foreground service
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_DETACH)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(false)
        }
        
        // Reset state
        isRunning = false
        appMonitorJob?.cancel()
        appMonitorJob = null
        
        // Stop the service after a delay
        autoStopJob?.cancel()
        autoStopJob = scope.launch {
            delay(30000) // Keep notification for 30 seconds
            stopSelf()
        }
    }
    
    private fun recordFocusBreak(reason: String) {
        focusBreaks++
        
        // Record to Firebase only when signed in
        if (userManager.currentUserId != null) {
            firestore.collection("studySessions")
                .document(sessionId)
                .collection("events")
                .add(mapOf(
                    "type" to "focus_break",
                    "timestamp" to System.currentTimeMillis(),
                    "elapsed_seconds" to elapsedTimeSeconds,
                    "reason" to reason
                ))
                .addOnSuccessListener {
                    Timber.d("Focus break recorded: $reason")
                }
                .addOnFailureListener { e ->
                    Timber.e(e, "Failed to record focus break")
                }
        }
        
        // Log event
        analyticsManager.logEvent("focus_break_detected", mapOf(
            "session_id" to sessionId,
            "elapsed_seconds" to elapsedTimeSeconds,
            "reason" to reason,
            "break_count" to focusBreaks
        ))
    }
    
    fun recordAppSwitch(packageName: String) {
        if (!isRunning || isPaused) return
        
        if (lastForegroundPackage != packageName && packageName != "com.example.upscmate" && lastForegroundPackage == "com.example.upscmate") {
            appSwitches++
            
            // Record to Firebase only when signed in
            if (userManager.currentUserId != null) {
                firestore.collection("studySessions")
                    .document(sessionId)
                    .collection("events")
                    .add(mapOf(
                        "type" to "app_switch",
                        "timestamp" to System.currentTimeMillis(),
                        "elapsed_seconds" to elapsedTimeSeconds,
                        "target_package" to packageName
                    ))
                    .addOnSuccessListener {
                        Timber.d("App switch recorded: $packageName")
                    }
                    .addOnFailureListener { e ->
                        Timber.e(e, "Failed to record app switch")
                    }
            }
            
            // Log event
            analyticsManager.logEvent("focus_app_switch", mapOf(
                "session_id" to sessionId,
                "elapsed_seconds" to elapsedTimeSeconds,
                "switch_count" to appSwitches
            ))
            
            recordFocusBreak("app_switch")
        }
        
        lastForegroundPackage = packageName
    }
    
    private fun recordSessionStart() {
        val uid = userManager.currentUserId ?: return
        val data = mapOf(
            "id" to sessionId,
            "start_time" to System.currentTimeMillis(),
            "goal_duration_minutes" to goalDurationMinutes,
            "topic" to studyTopic,
            "subject" to studySubject,
            "goal" to studyGoal,
            "state" to "started",
            "user_id" to uid,
            "device" to Build.MODEL
        )
        
        firestore.collection("studySessions")
            .document(sessionId)
            .set(data)
            .addOnSuccessListener {
                Timber.d("Session start recorded to Firestore")
            }
            .addOnFailureListener { e ->
                Timber.e(e, "Failed to record session start")
            }
    }
    
    private fun recordProgress() {
        if (userManager.currentUserId == null) return
        val data = mapOf(
            "elapsed_seconds" to elapsedTimeSeconds,
            "elapsed_percentage" to binder.getProgress(),
            "timestamp" to System.currentTimeMillis(),
            "focus_breaks" to focusBreaks,
            "app_switches" to appSwitches
        )
        
        firestore.collection("studySessions")
            .document(sessionId)
            .update(data)
            .addOnSuccessListener {
                Timber.d("Session progress updated")
            }
            .addOnFailureListener { e ->
                Timber.e(e, "Failed to update session progress")
            }
    }
    
    private fun recordSessionEnd(successful: Boolean) {
        if (userManager.currentUserId == null) return
        val data = mapOf(
            "end_time" to System.currentTimeMillis(),
            "elapsed_seconds" to elapsedTimeSeconds,
            "completed" to successful,
            "state" to if (successful) "completed" else "abandoned",
            "focus_breaks" to focusBreaks,
            "app_switches" to appSwitches,
            "completion_percentage" to binder.getProgress()
        )
        
        firestore.collection("studySessions")
            .document(sessionId)
            .update(data)
            .addOnSuccessListener {
                Timber.d("Session end recorded: completed=$successful")
            }
            .addOnFailureListener { e ->
                Timber.e(e, "Failed to record session end")
            }
        
        // Log analytics event
        val eventName = if (successful) "focus_session_completed" else "focus_session_abandoned"
        analyticsManager.logEvent(eventName, mapOf(
            "session_id" to sessionId,
            "duration_seconds" to elapsedTimeSeconds,
            "goal_duration_minutes" to goalDurationMinutes,
            "completion_percentage" to binder.getProgress(),
            "focus_breaks" to focusBreaks,
            "app_switches" to appSwitches
        ))
    }
    
    private fun formatTimeRemaining(): String {
        val remainingSeconds = binder.getRemainingTimeSeconds()
        val minutes = remainingSeconds / 60
        val seconds = remainingSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }
    
    private fun updateNotification() {
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, createNotification())
    }
    
    private fun createNotification(): Notification {
        val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        
        // Create intent for opening the app
        val notificationIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("open_focus_timer", true)
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent, pendingIntentFlags
        )
        
        // Action buttons
        val actionIntent = Intent(this, FocusTimerService::class.java)
        
        val pauseResumeAction = if (isPaused) {
            actionIntent.action = ACTION_RESUME
            PendingIntent.getService(this, 1, actionIntent, pendingIntentFlags)
        } else {
            actionIntent.action = ACTION_PAUSE
            PendingIntent.getService(this, 2, actionIntent, pendingIntentFlags)
        }
        
        val stopIntent = Intent(this, FocusTimerService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 3, stopIntent, pendingIntentFlags
        )
        
        // Calculate progress
        val progress = (binder.getProgress() * 100).toInt()
        val timeDisplay = formatTimeRemaining()
        val title = if (isPaused) {
            getString(R.string.focus_timer_paused)
        } else {
            getString(R.string.focus_timer_running)
        }
        
        val contentText = getString(R.string.focus_timer_notification_content, studySubject, studyTopic, timeDisplay)
        
        // Create the notification
        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(contentText)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setProgress(100, progress, false)
            .addAction(
                if (isPaused) android.R.drawable.ic_media_play else android.R.drawable.ic_media_pause,
                if (isPaused) getString(R.string.resume) else getString(R.string.pause),
                pauseResumeAction
            )
            .addAction(
                android.R.drawable.ic_delete,
                getString(R.string.stop),
                stopPendingIntent
            )
            .build()
    }
    
    private fun createCompletionNotification(): Notification {
        val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        
        // Create intent for opening the app
        val notificationIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("show_session_summary", true)
            putExtra("session_id", sessionId)
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent, pendingIntentFlags
        )
        
        // Create the notification
        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle(getString(R.string.focus_session_completed))
            .setContentText(getString(R.string.focus_session_completed_msg, goalDurationMinutes, focusBreaks))
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
    }
    
    private fun getUserId(): String {
        return userManager.currentUserId ?: "anonymous_user"
    }
}
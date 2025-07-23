package com.example.upscmate.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import com.example.upscmate.util.AnalyticsManager
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import javax.inject.Inject

/**
 * Service that periodically sends heartbeat events to Firebase
 * to maintain user's online status in Firebase Console
 */
@AndroidEntryPoint
class HeartbeatService : Service() {

    @Inject
    lateinit var analyticsManager: AnalyticsManager
    
    private val binder = LocalBinder()
    private val handler = Handler(Looper.getMainLooper())
    private var isRunning = false
    
    // Heartbeat interval - once every 3 minutes to maintain presence
    // Changed from 5 minutes to 3 minutes for more frequent updates
    private val heartbeatIntervalMs = 3 * 60 * 1000L
    
    // Runnable that sends heartbeat
    private val heartbeatRunnable = object : Runnable {
        override fun run() {
            if (!isRunning) return
            
            try {
                // Send heartbeat event to Firebase Analytics
                analyticsManager.recordUserPresence()
                Timber.d("Heartbeat sent to Firebase")
            } catch (e: Exception) {
                Timber.e(e, "Failed to send heartbeat")
            }
            
            // Schedule next heartbeat
            handler.postDelayed(this, heartbeatIntervalMs)
        }
    }
    
    inner class LocalBinder : Binder() {
        fun getService(): HeartbeatService = this@HeartbeatService
    }
    
    override fun onBind(intent: Intent?): IBinder {
        return binder
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!isRunning) {
            isRunning = true
            startHeartbeat()
            Timber.d("HeartbeatService started")
        }
        
        // If service is killed, restart it
        return START_STICKY
    }
    
    override fun onDestroy() {
        super.onDestroy()
        stopHeartbeat()
        Timber.d("HeartbeatService destroyed")
    }
    
    /**
     * Start sending heartbeats to Firebase
     */
    private fun startHeartbeat() {
        // Send initial heartbeat immediately
        try {
            analyticsManager.recordUserPresence()
            Timber.d("Initial heartbeat sent to Firebase")
        } catch (e: Exception) {
            Timber.e(e, "Failed to send initial heartbeat: ${e.message}")
        }
        
        // Schedule recurring heartbeats
        handler.postDelayed(heartbeatRunnable, heartbeatIntervalMs)
    }
    
    /**
     * Stop sending heartbeats
     */
    private fun stopHeartbeat() {
        isRunning = false
        handler.removeCallbacks(heartbeatRunnable)
    }
}
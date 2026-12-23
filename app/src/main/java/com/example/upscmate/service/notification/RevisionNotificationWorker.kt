package com.example.upscmate.service.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkerParameters
import com.example.upscmate.MainActivity
import com.example.upscmate.R
import com.example.upscmate.data.repository.profile.UserPreferencesRepository
import com.example.upscmate.data.repository.study.RevisionRepository
import com.example.upscmate.ui.theme.ThemeConfig
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import timber.log.Timber

@HiltWorker
class RevisionNotificationWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted params: WorkerParameters,
    private val revisionRepository: RevisionRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : CoroutineWorker(context, params) {

    companion object {
        const val REVISION_NOTIFICATION_CHANNEL_ID = "revision_notifications"
        const val REVISION_NOTIFICATION_CHANNEL_NAME = "Revision Reminders"
        const val REVISION_NOTIFICATION_ID = 2001
        
        // Output data keys
        const val KEY_NOTIFICATION_SHOWN = "notification_shown"
        const val KEY_DUE_REVISIONS_COUNT = "due_revisions_count"
    }

    override suspend fun doWork(): Result {
        try {
            // Check both master notification toggle and revision alerts toggle
            val notifPrefs = userPreferencesRepository.getNotificationPreferences().first()
            if (!notifPrefs.notificationsEnabled || !notifPrefs.revisionAlertsEnabled) {
                Timber.d("Revision notifications are disabled by user")
                return Result.success()
            }
            
            // Create notification channel for Android O and above
            createNotificationChannelIfNeeded()
            
            // Get due revisions
            val dueRevisionsCount = revisionRepository.getDueRevisionsCount().first()
            
            // Only show notification if there are due revisions
            if (dueRevisionsCount > 0) {
                showRevisionNotification(dueRevisionsCount)
                
                // Return success with information about the notification
                val outputData = Data.Builder()
                    .putBoolean(KEY_NOTIFICATION_SHOWN, true)
                    .putInt(KEY_DUE_REVISIONS_COUNT, dueRevisionsCount)
                    .build()
                
                return Result.success(outputData)
            } else {
                Timber.d("No due revisions found, skipping notification")
                return Result.success()
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e, "Failed to process revision notifications")
            return Result.failure()
        }
    }
    
    private fun createNotificationChannelIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                REVISION_NOTIFICATION_CHANNEL_ID,
                REVISION_NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for topic revisions due based on spaced repetition"
                enableLights(true)
                lightColor = android.graphics.Color.rgb(
                    (ThemeConfig.AppColors.memory.red * 255).toInt(),
                    (ThemeConfig.AppColors.memory.green * 255).toInt(),
                    (ThemeConfig.AppColors.memory.blue * 255).toInt()
                )
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun showRevisionNotification(dueRevisionsCount: Int) {
        // Create an intent to open the app
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("destination", "revision")
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Build the notification
        val notification = NotificationCompat.Builder(context, REVISION_NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Time for Revision!")
            .setContentText("You have $dueRevisionsCount topics due for revision today")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        try {
            // Show the notification
            with(NotificationManagerCompat.from(context)) {
                notify(REVISION_NOTIFICATION_ID, notification)
            }
            Timber.d("Revision notification shown for $dueRevisionsCount topics")
        } catch (e: SecurityException) {
            Timber.e(e, "Permission denied for showing notification")
        }
    }
}
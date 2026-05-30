package com.example.upscmate.util.io

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import timber.log.Timber
import java.io.File
import java.util.concurrent.TimeUnit

class CleanupWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val cacheDir = applicationContext.cacheDir
            if (cacheDir != null && cacheDir.exists()) {
                val sevenDaysAgo = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7)
                cleanupDirectory(cacheDir, sevenDaysAgo)
            }
            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "Error during cleanup worker")
            Result.failure()
        }
    }

    private fun cleanupDirectory(dir: File, olderThan: Long) {
        val files = dir.listFiles() ?: return
        for (file in files) {
            if (file.isDirectory) {
                cleanupDirectory(file, olderThan)
                if (file.listFiles()?.isEmpty() == true) {
                    file.delete()
                }
            } else if (file.lastModified() < olderThan) {
                file.delete()
                Timber.d("Deleted old file: ${file.absolutePath}")
            }
        }
    }
}

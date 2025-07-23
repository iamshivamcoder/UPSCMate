package com.example.upscmate.util.syllabus

import android.content.Context
import com.example.upscmate.data.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Utility class to help recover missing syllabus data.
 * This can be called from any screen when syllabus data is found to be missing.
 */
object SyllabusRecoveryUtil {
    
    /**
     * Force reload all syllabus data from assets
     * @param context The application context
     * @param onComplete Callback when operation completes (success or failure)
     */
    fun recoverSyllabusData(context: Context, onComplete: (success: Boolean) -> Unit) {
        Timber.tag("SyllabusRecovery").d("Starting emergency syllabus data recovery")
        
        // Create a scope for the recovery operation
        val recoveryScope = CoroutineScope(Dispatchers.IO)
        
        recoveryScope.launch {
            try {
                // Call the emergency recovery method in AppDatabase
                AppDatabase.recoverSyllabusData(context)
                
                // Log and notify completion
                Timber.tag("SyllabusRecovery").d("Syllabus recovery completed successfully")
                
                // Switch back to main thread for the callback
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    onComplete(true)
                }
            } catch (e: Exception) {
                // Log the error
                Timber.tag("SyllabusRecovery").e(e, "Error during syllabus recovery")
                
                // Notify failure
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    onComplete(false)
                }
            }
        }
    }
    
    /**
     * Clear all syllabus data and reload from scratch
     * This is a more drastic approach that should only be used as a last resort
     * @param context The application context
     * @param onComplete Callback when operation completes
     */
    fun clearAndReloadSyllabusData(context: Context, onComplete: (success: Boolean) -> Unit) {
        Timber.tag("SyllabusRecovery").d("Starting clean slate syllabus recovery")
        
        val recoveryScope = CoroutineScope(Dispatchers.IO)
        
        recoveryScope.launch {
            try {
                // First clear all existing syllabus data
                AppDatabase.clearAllSyllabusData(context)
                Timber.tag("SyllabusRecovery").d("Existing syllabus data cleared")
                
                // Then recover from JSON assets
                AppDatabase.recoverSyllabusData(context)
                Timber.tag("SyllabusRecovery").d("Syllabus data reloaded successfully")
                
                // Notify completion
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    onComplete(true)
                }
            } catch (e: Exception) {
                Timber.tag("SyllabusRecovery").e(e, "Error during clear and reload syllabus recovery")
                
                // Notify failure
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    onComplete(false)
                }
            }
        }
    }
}
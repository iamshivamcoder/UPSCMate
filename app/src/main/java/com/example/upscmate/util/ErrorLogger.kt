package com.example.upscmate.util

import com.google.firebase.crashlytics.FirebaseCrashlytics
import timber.log.Timber

/**
 * Centralized error logging utility to standardize error messages
 * and reduce duplication of Timber.e calls
 */
object ErrorLogger {
    
    /**
     * Log a repository error
     */
    fun repository(operation: String, e: Exception, details: String? = null) {
        val message = buildString {
            append("[Repository] $operation failed")
            if (details != null) append(": $details")
        }
        Timber.e(e, message)
        try {
            FirebaseCrashlytics.getInstance().recordException(e)
        } catch (ex: Exception) {
            // Ignore if Crashlytics is not initialized
        }
    }

    /**
     * Log a ViewModel error
     */
    fun viewModel(viewModelName: String, operation: String, e: Exception) {
        Timber.e(e, "[$viewModelName] $operation failed: ${e.message}")
    }

    /**
     * Log a use case error
     */
    fun useCase(useCaseName: String, operation: String, e: Exception) {
        Timber.e(e, "[UseCase:$useCaseName] $operation failed: ${e.message}")
    }

    /**
     * Log a Firebase error
     */
    fun firebase(service: String, operation: String, e: Exception) {
        Timber.e(e, "[Firebase:$service] $operation failed: ${e.message}")
    }

    /**
     * Log a database error
     */
    fun database(operation: String, e: Exception, table: String? = null) {
        val message = if (table != null) {
            "[Database:$table] $operation failed"
        } else {
            "[Database] $operation failed"
        }
        Timber.e(e, message)
        try {
            FirebaseCrashlytics.getInstance().recordException(e)
        } catch (ex: Exception) {
            // Ignore if Crashlytics is not initialized
        }
    }

    /**
     * Log a network error
     */
    fun network(endpoint: String, e: Exception) {
        Timber.e(e, "[Network] Request to $endpoint failed: ${e.message}")
    }

    /**
     * Log a general error with custom tag
     */
    fun general(tag: String, message: String, e: Exception? = null) {
        if (e != null) {
            Timber.e(e, "[$tag] $message")
        } else {
            Timber.e("[$tag] $message")
        }
    }
}

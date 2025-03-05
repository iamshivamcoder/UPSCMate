package com.example.upscmate.util

import android.util.Log
import com.example.upscmate.BuildConfig

/**
 * Custom logger class to handle logging consistently across the app.
 * Logs are automatically disabled in release builds.
 */
object Logger {
    private const val APP_TAG = "UPSCMate"
    private val isDebugBuild = BuildConfig.DEBUG
    
    /**
     * Log a debug message with automatic tag generation based on caller class
     */
    fun d(message: String, tag: String? = null) {
        if (isDebugBuild) {
            val finalTag = tag ?: getCaller()
            Log.d("$APP_TAG:$finalTag", message)
        }
    }
    
    /**
     * Log an info message with automatic tag generation based on caller class
     */
    fun i(message: String, tag: String? = null) {
        val finalTag = tag ?: getCaller()
        Log.i("$APP_TAG:$finalTag", message)
    }
    
    /**
     * Log a warning message with automatic tag generation based on caller class
     */
    fun w(message: String, tag: String? = null) {
        val finalTag = tag ?: getCaller()
        Log.w("$APP_TAG:$finalTag", message)
    }
    
    /**
     * Log an error message with automatic tag generation based on caller class
     */
    fun e(message: String, throwable: Throwable? = null, tag: String? = null) {
        val finalTag = tag ?: getCaller()
        if (throwable != null) {
            Log.e("$APP_TAG:$finalTag", message, throwable)
        } else {
            Log.e("$APP_TAG:$finalTag", message)
        }
    }
    
    /**
     * Log a database operation for debugging
     */
    fun db(operation: String, entity: String, details: String? = null) {
        if (isDebugBuild) {
            val message = if (details != null) {
                "$operation $entity: $details"
            } else {
                "$operation $entity"
            }
            
            Log.d("$APP_TAG:Database", message)
        }
    }
    
    /**
     * Log a network operation for debugging
     */
    fun network(operation: String, endpoint: String, details: String? = null) {
        if (isDebugBuild) {
            val message = if (details != null) {
                "$operation $endpoint: $details"
            } else {
                "$operation $endpoint"
            }
            
            Log.d("$APP_TAG:Network", message)
        }
    }
    
    /**
     * Get the calling class name for auto-tagging
     */
    private fun getCaller(): String {
        val stackTrace = Thread.currentThread().stackTrace
        return if (stackTrace.size >= 4) {
            val className = stackTrace[4].className
            className.substring(className.lastIndexOf('.') + 1)
        } else {
            "Unknown"
        }
    }
    
    /**
     * Log the time taken for an operation
     */
    fun <T> time(tag: String, block: () -> T): T {
        if (!isDebugBuild) return block()
        
        val start = System.currentTimeMillis()
        val result = block()
        val end = System.currentTimeMillis()
        
        Log.d("$APP_TAG:Timing", "$tag took ${end - start}ms")
        return result
    }
    
    /**
     * Log an event for analytics
     */
    fun event(name: String, params: Map<String, Any>? = null) {
        if (isDebugBuild) {
            val paramsString = params?.entries?.joinToString(", ") { "${it.key}=${it.value}" } ?: ""
            Log.d("$APP_TAG:Event", "$name $paramsString")
        }
        
        // In a real implementation, we would send this to Firebase Analytics or similar
        // FirebaseAnalytics.getInstance(context).logEvent(name, bundleOf(*params))
    }
}
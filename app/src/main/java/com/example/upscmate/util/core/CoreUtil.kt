package com.example.upscmate.util.core

// Imports from Logger.kt

// Imports from CoroutineExceptionHandler.kt
// Timber is already imported
import com.example.upscmate.BuildConfig
import timber.log.Timber

// Content from Logger.kt
/**
 * Custom logger class to handle logging consistently across the app.
 * Logs are automatically disabled in release builds.
 */
object Logger {
    private const val APP_TAG = "UPSCMate"
    private val isDebugBuild = BuildConfig.DEBUG
    
    // Class-level cache for caller tags to avoid frequent stack trace lookups
    private val callerCache = mutableMapOf<Int, String>()
    
    /**
     * Log a debug message with automatic tag generation based on caller class
     * @param message Message to log
     * @param tag Optional tag override, uses calling class name if null
     */
    fun d(message: String, tag: String? = null) {
        if (isDebugBuild) {
            val finalTag = tag ?: getCallerFromCache()
            Timber.tag("$APP_TAG:$finalTag").d(message)
        }
    }
    
    /**
     * Log an info message with automatic tag generation based on caller class
     */
    fun i(message: String, tag: String? = null) {
        val finalTag = tag ?: getCallerFromCache()
        Timber.tag("$APP_TAG:$finalTag").i(message)
    }
    
    /**
     * Log a warning message with automatic tag generation based on caller class
     */
    fun w(message: String, tag: String? = null) {
        val finalTag = tag ?: getCallerFromCache()
        Timber.tag("$APP_TAG:$finalTag").w(message)
    }
    
    /**
     * Log an error message with automatic tag generation based on caller class
     */
    fun e(message: String, throwable: Throwable? = null, tag: String? = null) {
        val finalTag = tag ?: getCallerFromCache()
        if (throwable != null) {
            Timber.tag("$APP_TAG:$finalTag").e(throwable, message)
        } else {
            Timber.tag("$APP_TAG:$finalTag").e(message)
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
            
            Timber.tag("$APP_TAG:Database").d(message)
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
            
            Timber.tag("$APP_TAG:Network").d(message)
        }
    }
    
    /**
     * Get the calling class name for auto-tagging from cache
     */
    private fun getCallerFromCache(): String {
        val stackTrace = Thread.currentThread().stackTrace
        val callerHashCode = stackTrace[4].hashCode()
        
        return callerCache[callerHashCode] ?: run {
            val className = stackTrace[4].className
            val callerName = className.substring(className.lastIndexOf('.') + 1)
            callerCache[callerHashCode] = callerName
            callerName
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
        
        Timber.tag("$APP_TAG:Timing").d("$tag took ${end - start}ms")
        return result
    }
    
    /**
     * Log an event for analytics
     */
    fun event(name: String, params: Map<String, Any>? = null) {
        if (isDebugBuild) {
            val paramsString = params?.entries?.joinToString(", ") { "${it.key}=${it.value}" } ?: ""
            Timber.tag("$APP_TAG:Event").d("$name $paramsString")
        }
        
        // In a real implementation, we would send this to Firebase Analytics or similar
        // FirebaseAnalytics.getInstance(context).logEvent(name, bundleOf(*params))
    }
}

// Content from StringUtils.kt
/**
 * Converts a string to Title Case format
 * Example: "who was vijaya laksh" → "Who Was Vijaya Laksh"
 * 
 * @return The string in title case format
 */
fun String.toTitleCase(): String {
    // List of words that should remain lowercase unless at the beginning
    val minorWords = setOf("a", "an", "the", "and", "but", "or", "for", "nor", 
                         "on", "at", "to", "from", "by", "in", "of")
                         
    return this.split(" ").mapIndexed { index, word ->
        when {
            word.isEmpty() -> ""
            index == 0 || !minorWords.contains(word.lowercase()) -> 
                word.first().uppercase() + word.drop(1).lowercase()
            else -> word.lowercase()
        }
    }.joinToString(" ")
}

// Content from CoroutineExceptionHandler.kt

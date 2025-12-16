package com.example.upscmate.util.syllabus

import com.example.upscmate.analytics.ErrorLogger
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.ui.viewmodel.syllabus.TopicWithProgress
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import com.example.upscmate.domain.model.syllabus.Topic as DomainTopic
import com.example.upscmate.ui.viewmodel.syllabus.Topic as UiTopic

/**
 * Unified progress utility for managing topic progress across the app
 * This centralizes all progress-related logic to avoid duplication
 */
object ProgressUtil {
    private const val TAG = "ProgressUtil"
    private const val PROGRESS_DEBOUNCE_MS = 300L
    
    private val progressDebounceJobs = java.util.concurrent.ConcurrentHashMap<String, Job>()
    private val progressCache = java.util.concurrent.ConcurrentHashMap<String, Float>()
    private val mutex = kotlinx.coroutines.sync.Mutex()
    private lateinit var errorLogger: ErrorLogger
    
    /**
     * Update a topic's progress with proper debouncing and verification
     * 
     * @param viewModel SyllabusViewModel to use for the update
     * @param topicIdOrName Topic ID or name to update
     * @param progress Progress value (0f-1f)
     * @param preparationType Optional preparation type (defaults to current selection in viewModel)
     * @param scope CoroutineScope to use for the update
     * @param callback Optional callback for success/failure
     */
    fun updateTopicProgress(
        viewModel: SyllabusViewModel,
        topicIdOrName: Any,
        progress: Float,
        scope: CoroutineScope,
        callback: ((Boolean) -> Unit)? = null
    ) {
        // Create a unique key for this progress update
        val updateKey = when (topicIdOrName) {
            is Long -> "id:$topicIdOrName"
            is String -> "name:$topicIdOrName" 
            else -> return // Unsupported type
        }
        
        // Launch in scope to allow mutex suspension
        scope.launch {
            mutex.withLock {
                // Check cache to avoid duplicate updates
                val cachedProgress = progressCache[updateKey]
                if (cachedProgress != null && kotlin.math.abs(cachedProgress - progress) < 0.01f) {
                    Timber.tag(TAG).d("Skipping duplicate progress update for $updateKey: $progress")
                    callback?.invoke(true)
                    return@withLock
                }
                
                // Cancel any pending update for this topic
                progressDebounceJobs[updateKey]?.cancel()
                
                // Update cache immediately
                progressCache[updateKey] = progress
                
                // Debounce the update
                val job = launch {
                    try {
                        delay(PROGRESS_DEBOUNCE_MS)
                        
                        // Perform the update based on ID or name
                        when (topicIdOrName) {
                            is Long -> {
                                Timber.tag(TAG).d("Updating progress by ID $topicIdOrName to $progress")
                                viewModel.updateTopicProgress(topicIdOrName, progress)
                            }
                            is String -> {
                                Timber.tag(TAG).d("Updating progress by name '$topicIdOrName' to $progress")
                                viewModel.updateTopicProgressByName(topicIdOrName, progress)
                            }
                        }
                        
                        // Verify update after a short delay
                        delay(500)
                        val verified = verifyProgressUpdate(viewModel, topicIdOrName, progress)
                        
                        if (verified) {
                            Timber.tag(TAG).d("✅ Progress update verified for $updateKey")
                        } else {
                            Timber.tag(TAG).w("⚠️ Progress update could not be verified for $updateKey")
                        }
                        
                        callback?.invoke(verified)
                    } catch (e: Exception) {
                        Timber.tag(TAG).e(e, "❌ Error updating progress for $updateKey: ${e.message}")
                        if (::errorLogger.isInitialized) {
                            errorLogger.logError(e)
                        }
                        callback?.invoke(false)
                    } finally {
                        progressDebounceJobs.remove(updateKey)
                    }
                }
                progressDebounceJobs[updateKey] = job
            }
        }
    }
    
    /**
     * Verify a progress update was successful by checking the topic's current progress
     */
    private suspend fun verifyProgressUpdate(
        viewModel: SyllabusViewModel, 
        topicIdOrName: Any, 
        expectedProgress: Float
    ): Boolean {
        try {
            // Get current topic based on ID or name
            val topic: Any? = when (topicIdOrName) {
                is Long -> {
                    val topics = viewModel.uiState.value.topics
                    topics.find { it.topic.id == topicIdOrName }?.topic
                }
                is String -> viewModel.getTopicByName(topicIdOrName)
                else -> null
            } ?: return false
            
            // Get the current progress based on preparation type
            val currentProgress = when (topic) {
                is UiTopic -> {
                    if (viewModel.uiState.value.selectedType == PreparationType.PRELIMS) {
                        topic.prelimsProgress
                    } else {
                        topic.mainsProgress
                    }
                }
                is DomainTopic -> {
                    if (viewModel.uiState.value.selectedType == PreparationType.PRELIMS) {
                        topic.prelimsProgress
                    } else {
                        topic.mainsProgress
                    }
                }
                else -> return false
            }
            
            // Check if the progress matches (with a small tolerance for floating point issues)
            return kotlin.math.abs(currentProgress - expectedProgress) < 0.01f
        } catch (e: Exception) {
            Timber.tag(TAG).e(e, "Error verifying progress update: ${e.message}")
            if (::errorLogger.isInitialized) {
                errorLogger.logError(e)
            }
            return false
        }
    }
    
    /**
     * Calculate overall progress for a list of topics
     * 
     * @param topics List of topics to calculate progress for
     * @return Float representing overall progress (0f-1f)
     */
    fun calculateOverallProgress(topics: List<TopicWithProgress>): Float {
        if (topics.isEmpty()) return 0f
        
        val totalProgress = topics.sumOf { it.prelimsProgress.toDouble() }
        return (totalProgress / topics.size).toFloat()
    }
    
    /**
     * Clear the progress cache
     */
    fun initialize(errorLogger: ErrorLogger) {
        this.errorLogger = errorLogger
    }
}
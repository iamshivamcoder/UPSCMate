package com.example.upscmate.ui.viewmodel.syllabus

import com.example.upscmate.data.database.entity.syllabus.PreparationType
import kotlinx.coroutines.flow.StateFlow
import timber.log.Timber
import javax.inject.Inject
import com.example.upscmate.domain.model.syllabus.Topic as DomainTopic
import com.example.upscmate.ui.viewmodel.syllabus.Topic as UiTopic

/**
 * Coordinator class that orchestrates interactions between various Syllabus manager classes.
 * It provides a unified interface for the SyllabusViewModel to interact with different managers,
 * ensuring consistent error handling and coordinated operations.
 */
class SyllabusCoordinator @Inject constructor(
    private val topicManager: SyllabusTopicManager,
    private val dataManager: SyllabusDataManager,
    private val uiStateManager: SyllabusUiStateManager,
    private val progressManager: SyllabusProgressManager
) {
    private val TAG = "SyllabusCoordinator"
    
    // Expose UI state for ViewModel to observe
    val uiState: StateFlow<SyllabusUiState> get() = uiStateManager.uiState
    
    // Expose progress map for ViewModel to observe
    val topicProgressMap: StateFlow<Map<Long, Float>> get() = progressManager.topicProgressMap
    
    // Track initialization state
    private var isInitialized = false
    
    /**
     * Initialize the syllabus system, ensuring all necessary data is loaded
     * @return Boolean indicating success or failure
     */
    suspend fun initializeSyllabus(): Boolean {
        try {
            logDebug("⭐ Initializing syllabus system")
            uiStateManager.setLoading(true, "Initializing syllabus...")
            
            // Attempt to initialize syllabus data
            val initSuccess = dataManager.initializeSyllabus()
            if (!initSuccess) {
                uiStateManager.setError("Failed to initialize syllabus data")
                uiStateManager.setLoading(false)
                return false
            }
            
            isInitialized = true
            uiStateManager.setMessage("Syllabus initialized successfully")
            uiStateManager.setLoading(false)
            return true
        } catch (e: Exception) {
            logError("❌ Error initializing syllabus: ${e.message}", e)
            uiStateManager.setError("Failed to initialize syllabus: ${e.message}")
            uiStateManager.setLoading(false)
            return false
        }
    }
    
    /**
     * Check if system is initialized, and initialize if needed
     * @return Boolean indicating if the system is initialized and ready
     */
    suspend fun ensureInitialized(): Boolean {
        if (isInitialized) return true
        return initializeSyllabus()
    }
    
    /**
     * Set the current subject and load its topics
     * @param subjectId The ID of the subject to load
     */
    suspend fun setCurrentSubject(subjectId: Long?) {
        try {
            if (subjectId == null) {
                uiStateManager.setSubjectId(null)
                logDebug("Cleared current subject")
                return
            }
            
            // Ensure system is initialized
            if (!ensureInitialized()) {
                uiStateManager.setError("Cannot load subject: System not initialized")
                return
            }
            
            // Check if this is the same subject we already have
            if (uiState.value.subjectId == subjectId && 
                uiState.value.topics.isNotEmpty() && 
                uiState.value.topics.firstOrNull()?.topic?.subjectId == subjectId) {
                logDebug("Subject $subjectId already selected with topics loaded, skipping")
                return
            }
            
            // Special handling for subject ID 21 (Psychology Paper I)
            val isPsychologyPaper1 = subjectId == 21L
            if (isPsychologyPaper1) {
                logDebug("Loading Psychology Paper I (ID: $subjectId) - special handling applied")
            }
            
            // Clear existing topics and show loading state
            uiStateManager.clearTopicsForNewSubject(subjectId)
            
            // Attempt to load subject details
            val subject = dataManager.getSubjectWithTopicCount(subjectId)
            if (subject == null) {
                // Special handling for Psychology Paper I if not found
                if (isPsychologyPaper1) {
                    logWarning("Psychology Paper I subject not found. Attempting to load from JSON.")
                    val updatedCount = dataManager.updateSyllabusFromJsonForSubject(subjectId)
                    if (updatedCount > 0) {
                        val reloadedSubject = dataManager.getSubjectWithTopicCount(subjectId)
                        if (reloadedSubject != null) {
                            uiStateManager.setSubject(reloadedSubject)
                            loadTopicsForCurrentSubject(subjectId, isPsychologyPaper1)
                            return
                        }
                    }
                }
                
                uiStateManager.setError("Subject with ID $subjectId not found")
                uiStateManager.setLoading(false)
                return
            }
            
            // Set the subject in UI state
            uiStateManager.setSubject(subject)
            
            // Load topics for the subject
            loadTopicsForCurrentSubject(subjectId, isPsychologyPaper1)
            
            // Clear the topic cache when subject changes
            clearCache()
            
        } catch (e: Exception) {
            logError("Error setting current subject: ${e.message}", e)
            uiStateManager.setError("Error loading subject: ${e.message}")
            uiStateManager.setLoading(false)
        }
    }
    
    /**
     * Load topics for the current subject
     * @param subjectId The ID of the subject
     * @param isHighVolume Whether this subject has a high volume of topics (e.g. History)
     */
    private suspend fun loadTopicsForCurrentSubject(subjectId: Long, isHighVolume: Boolean = false) {
        try {
            val topics = dataManager.loadTopicsForSubject(subjectId, isHighVolume)
            
            // Populate progress map with initial values
            val progressMap = topics.associate {
                val selectedType = uiState.value.selectedType
                val progress = when(selectedType) {
                    PreparationType.PRELIMS -> it.prelimsProgress
                    PreparationType.MAINS -> it.mainsProgress
                    PreparationType.BOTH -> (it.prelimsProgress + it.mainsProgress) / 2f
                }
                it.topic.id to progress
            }
            progressManager.bulkUpdateProgress(progressMap)
            
            // Update UI state with loaded topics
            uiStateManager.setTopics(topics)
            logDebug("Loaded ${topics.size} topics for subject $subjectId")
            
        } catch (e: Exception) {
            logError("Error loading topics for subject $subjectId: ${e.message}", e)
            uiStateManager.setError("Error loading topics: ${e.message}")
            uiStateManager.setLoading(false)
        }
    }
    
    /**
     * Update the progress of a topic
     * @param topicId The ID of the topic to update
     * @param preparationType The preparation type (PRELIMS, MAINS, BOTH)
     * @param progress The new progress value (0-1)
     * @return Boolean indicating success
     */
    suspend fun updateTopicProgress(
        topicId: Long, 
        preparationType: PreparationType, 
        progress: Float
    ): Boolean {
        try {
            // Validate input
            if (progress < 0f || progress > 1f) {
                logWarning("Progress value out of range: $progress")
                uiStateManager.setError("Progress must be between 0 and 1")
                return false
            }
            
            // Update progress in database
            val success = progressManager.updateProgress(topicId, preparationType, progress)
            
            if (success) {
                // Update UI state
                uiStateManager.updateTopicProgress(topicId, progress, preparationType)
                
                // Clear topic from cache
                topicManager.removeFromCache(topicId)
                
                logDebug("Successfully updated progress for topic $topicId to $progress")
                return true
            } else {
                uiStateManager.setError("Failed to update progress in database")
                return false
            }
        } catch (e: Exception) {
            logError("Error updating topic progress: ${e.message}", e)
            uiStateManager.setError("Error updating progress: ${e.message}")
            return false
        }
    }
    
    /**
     * Get a topic by name with advanced matching
     * @param topicName The name of the topic to find
     * @return The domain topic if found, null otherwise
     */
    suspend fun getTopicByName(topicName: String): DomainTopic? {
        try {
            // Ask the topic manager to find the topic
            val topic = topicManager.getTopicByName(topicName)
            
            // If not found in database, try in UI state
            if (topic == null) {
                val foundInState = findTopicInState(topicName)
                if (foundInState != null) {
                    logDebug("Found topic in UI state: $topicName with ID ${foundInState.id}")
                    return topicManager.toDomainTopic(foundInState)
                }
            }
            
            return topic
        } catch (e: Exception) {
            logError("Error finding topic by name: ${e.message}", e)
            return null
        }
    }
    
    /**
     * Find topic in current UI state with efficient matching
     */
    private fun findTopicInState(topicName: String): UiTopic? {
        return topicManager.findTopicInTopics(topicName, uiState.value.topics)
    }
    
    /**
     * Update topic progress by topic name
     * @param topicName The name of the topic
     * @param progress The new progress value
     */
    suspend fun updateTopicProgressByName(topicName: String, progress: Float): Boolean {
        try {
            logDebug("Progress update request for: $topicName to $progress")
            val topic = getTopicByName(topicName)
            
            if (topic != null) {
                // Update with the current preparation type from UI state
                val currentType = uiState.value.selectedType
                val success = updateTopicProgress(topic.id, currentType, progress)
                
                if (success) {
                    // Clear cache for this topic to ensure fresh data next lookup
                    topicManager.removeFromCache(topicName)
                    return true
                }
            } else {
                logWarning("Topic not found for progress update: $topicName")
                uiStateManager.setError("Topic not found: $topicName")
            }
            
            return false
        } catch (e: Exception) {
            logError("Error updating progress by name: ${e.message}", e)
            uiStateManager.setError("Error updating progress: ${e.message}")
            return false
        }
    }
    
    /**
     * Refresh the topics for the current subject
     */
    suspend fun refreshTopics() {
        try {
            if (!uiStateManager.uiState.value.isLoading) {
                uiStateManager.setLoading(true, null)
            }
            
            val subjectId = uiState.value.subjectId
            if (subjectId != null) {
                loadTopicsForCurrentSubject(subjectId, subjectId == 1L)
            } else {
                // If no subject ID is selected, load all subjects
                logDebug("No specific subject ID selected, loading all subjects")
                
                val existingSubjects = dataManager.getAllSubjects()
                if (existingSubjects.isNotEmpty()) {
                    val result = dataManager.loadTopicsForExistingSubjects(existingSubjects)
                    uiStateManager.setTopics(result.first)
                    uiStateManager.setMessage(result.second)
                    if (result.third != null) {
                        uiStateManager.setError(result.third)
                    }
                } else {
                    uiStateManager.setMessage("No subjects found. Please initialize syllabus.")
                    uiStateManager.setLoading(false)
                }
            }
        } catch (e: Exception) {
            logError("Error refreshing topics: ${e.message}", e)
            uiStateManager.setError("Error refreshing topics: ${e.message}")
            uiStateManager.setLoading(false)
        }
    }
    
    /**
     * Update syllabus from JSON files
     */
    suspend fun updateSyllabusFromJson(): Boolean {
        try {
            logDebug("Starting syllabus update from JSON")
            uiStateManager.setLoading(true, "Updating syllabus from JSON...")
            
            // Use the data manager to update from JSON
            val (updatedCount, elapsedTime) = dataManager.updateSyllabusFromJson()
            
            // Update UI state with results
            uiStateManager.setMessage(
                "Syllabus updated with $updatedCount changes in ${elapsedTime}ms"
            )
            uiStateManager.setLoading(false)
            
            // Clear cache to ensure fresh data
            clearCache()
            
            // Refresh topics to show updated data
            refreshTopics()
            
            return true
        } catch (e: Exception) {
            logError("Error updating syllabus from JSON: ${e.message}", e)
            uiStateManager.setError("Error updating syllabus: ${e.message}")
            uiStateManager.setLoading(false)
            return false
        }
    }
    
    /**
     * Update syllabus from JSON for a specific subject
     * @param subjectId The ID of the subject to update
     */
    suspend fun updateSyllabusFromJsonForSubject(subjectId: Long): Boolean {
        try {
            logDebug("Starting targeted syllabus update for subject ID: $subjectId")
            uiStateManager.setLoading(true, "Updating subject from JSON...")
            
            // Clear cache to ensure fresh data
            clearCache()
            
            // Update from JSON for specific subject
            val updatedCount = dataManager.updateSyllabusFromJsonForSubject(subjectId)
            
            // Update UI state with results
            if (updatedCount > 0) {
                uiStateManager.setMessage("Updated $updatedCount entries for subject $subjectId")
                
                // Set the subject again to refresh data
                setCurrentSubject(subjectId)
                return true
            } else {
                uiStateManager.setError("No updates found for subject $subjectId")
                uiStateManager.setLoading(false)
                return false
            }
        } catch (e: Exception) {
            logError("Error updating syllabus for subject $subjectId: ${e.message}", e)
            uiStateManager.setError("Error updating syllabus: ${e.message}")
            uiStateManager.setLoading(false)
            return false
        }
    }
    
    /**
     * Set current navigation level and topic ID
     */
    fun navigateToSubtopic(topicId: Long) {
        uiStateManager.navigateToSubtopic(topicId)
    }
    
    /**
     * Navigate back to previous level
     */
    fun navigateBack(targetLevel: Int? = null) {
        uiStateManager.navigateBack(targetLevel)
    }
    
    /**
     * Set preparation type
     */
    fun setPreparationType(type: PreparationType) {
        uiStateManager.setPreparationType(type)
    }
    
    /**
     * Clear any error message
     */
    fun clearError() {
        uiStateManager.clearError()
    }
    
    /**
     * Clear the topic cache
     */
    fun clearCache() {
        topicManager.clearCache()
        logDebug("Topic cache cleared")
    }
    
    // Logging helper functions
    private fun logDebug(message: String) {
        Timber.tag(TAG).d(message)
    }
    
    private fun logError(message: String, error: Throwable? = null) {
        if (error != null) {
            Timber.tag(TAG).e(error, message)
        } else {
            Timber.tag(TAG).e(message)
        }
    }
    
    private fun logWarning(message: String) {
        Timber.tag(TAG).w(message)
    }
}
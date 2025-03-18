package com.example.upscmate.ui.viewmodel.syllabus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.repository.syllabus.SubjectRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import com.example.upscmate.domain.model.syllabus.Topic
import com.example.upscmate.domain.usecase.syllabus.GetInProgressTopicsUseCase
import com.example.upscmate.domain.usecase.syllabus.GetStudiedTopicsUseCase
import com.example.upscmate.domain.usecase.syllabus.GetTopicByIdUseCase
import com.example.upscmate.domain.usecase.syllabus.GetTopicsByPreparationTypeUseCase
import com.example.upscmate.domain.usecase.syllabus.GetTopicsBySubjectUseCase
import com.example.upscmate.domain.usecase.syllabus.MarkTopicAsCompletedUseCase
import com.example.upscmate.domain.usecase.syllabus.MarkTopicAsStudiedUseCase
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressParams
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class SyllabusViewModel @Inject constructor(
    private val getTopicsByPreparationTypeUseCase: GetTopicsByPreparationTypeUseCase,
    private val updateTopicProgressUseCase: UpdateTopicProgressUseCase,
    private val getTopicsBySubjectUseCase: GetTopicsBySubjectUseCase,
    private val getTopicByIdUseCase: GetTopicByIdUseCase,
    private val markTopicAsStudiedUseCase: MarkTopicAsStudiedUseCase,
    private val markTopicAsCompletedUseCase: MarkTopicAsCompletedUseCase,
    private val getInProgressTopicsUseCase: GetInProgressTopicsUseCase,
    private val getStudiedTopicsUseCase: GetStudiedTopicsUseCase,
    private val topicMapper: TopicMapper,
    private val topicRepository: TopicRepository,
    private val subjectRepository: SubjectRepository
) : ViewModel() {

    // UI state manager for handling UI state updates
    private val stateManager = SyllabusUiStateManager()
    
    // Topic manager for handling topic operations
    private val topicManager = SyllabusTopicManager(topicMapper, topicRepository)
    
    // Progress manager for handling topic progress
    private val progressManager = SyllabusProgressManager(
        updateTopicProgressUseCase,
        topicManager
    )

    // Data manager for handling syllabus data operations
    private val dataManager = SyllabusDataManager(
        subjectRepository,
        topicRepository,
        topicMapper,
        getTopicsBySubjectUseCase,
        topicManager
    )

    // Expose UI state from the state manager
    val uiState = stateManager.uiState
    
    // Expose progress map from progress manager
    val topicProgressMap = progressManager.topicProgressMap

    // Data class for Topic display
    data class TopicData(
        val id: Long,
        val title: String,
        val description: String?,
        val progress: Float,
        val subtopics: List<String>
    )

    private var hasInitializedSyllabus = false

    fun onEvent(event: SyllabusEvent) {
        when (event) {
            is SyllabusEvent.UpdateProgress -> updateTopicProgress(event.topicId, event.progress)
            is SyllabusEvent.SelectSubject -> setCurrentSubject(event.subjectId)
            SyllabusEvent.RefreshTopics -> debouncedRefreshTopics()
            SyllabusEvent.ClearError -> stateManager.clearError()
            SyllabusEvent.InitializeSyllabus -> initializeSyllabus()
            SyllabusEvent.UpdateSyllabusFromJson -> updateSyllabusFromJson()
            is SyllabusEvent.NavigateToSubtopic -> {
                stateManager.navigateToSubtopic(event.topicId)
            }
            is SyllabusEvent.UpdateSyllabusFromJsonForSubject -> updateSyllabusFromJsonForSubject(event.subjectId)
            else -> {} // Ignore other events
        }
    }

    // Get topic by name with caching
    suspend fun getTopicByName(topicName: String): com.example.upscmate.domain.model.syllabus.Topic? {
        val topic = topicManager.getTopicByName(topicName)
        
        // If not found in database, try in UI state
        if (topic == null) {
            val foundInState = findTopicInState(topicName)
            if (foundInState != null) {
                Timber.tag("SyllabusViewModel").d("🧠 Found topic in UI state: $topicName with ID ${foundInState.id}")
                return topicManager.toDomainTopic(foundInState)
            }
        }
        
        return topic
    }
    
    // Find topic in UI state with efficient matching
    private fun findTopicInState(topicName: String): Topic? {
        return topicManager.findTopicInTopics(topicName, uiState.value.topics)
    }

    // Optimized topic progress update
    fun updateTopicProgressByName(topicName: String, progress: Float) {
        viewModelScope.launch {
            try {
                // Find topic but avoid redundant lookups
                Timber.tag("SyllabusViewModel").d("🔄 Progress update request for: $topicName to $progress")
                val topic = getTopicByName(topicName)
                
                if (topic != null) {
                    // Update local state immediately for responsive UI
                    progressManager.updateLocalProgress(topic.id, progress)
                    
                    // Update the UI state
                    stateManager.updateTopicProgress(
                        topicId = topic.id,
                        progress = progress,
                        preparationType = uiState.value.selectedType
                    )
                    
                    // Update database without waiting for completion
                    val currentType = uiState.value.selectedType
                    Timber.tag("SyllabusViewModel").d(" Updating progress in database for topic ${topic.id} ($topicName)")
                    
                    val params = UpdateTopicProgressParams(
                        topicId = topic.id,
                        preparationType = currentType,
                        progress = progress
                    )
                    
                    val updateSuccess = updateTopicProgressUseCase(params)
                    
                    // Verify the update by checking the database directly
                    if (updateSuccess) {
                        // Give database a moment to complete the transaction
                        kotlinx.coroutines.delay(200)
                        
                        // Double-check that the update was actually applied
                        val updatedTopic = getTopicByName(topicName)
                        val actualProgress = updatedTopic?.prelimsProgress ?: 0f
                        
                        if (Math.abs(actualProgress - progress) > 0.01f) {
                            Timber.tag("SyllabusViewModel").w("❗ Progress verification failed - Expected: $progress, Actual: $actualProgress")
                        } else {
                            Timber.tag("SyllabusViewModel").d("✅ Progress verified for $topicName ($progress)")
                        }
                    }
                    
                    if (updateSuccess) {
                        Timber.tag("SyllabusViewModel").d("✅ Progress update for $topicName successfully completed")
                        topicManager.removeFromCache(topicName)
                    }
                    
                    // Request debounced refresh
                    debouncedRefreshTopics()
                } else {
                    Timber.tag("SyllabusViewModel").w("⚠️ Topic not found for progress update: $topicName")
                }
            } catch (e: Exception) {
                Timber.tag("SyllabusViewModel").e("❌ Error updating progress: ${e.message}", e)
            }
        }
    }
    
    // Direct progress update from UI (e.g. from progress slider)
    fun updateTopicProgress(topicId: Long, progress: Float) {
        viewModelScope.launch {
            try {
                // First check if topic exists
                val found = uiState.value.topics.find { it.topic.id == topicId }
                if (found == null) {
                    Timber.tag("SyllabusViewModel").e("Topic not found with ID: $topicId")
                    return@launch
                }
              
                val preparationType = uiState.value.selectedType
              
                // Update database using progress manager
                val success = progressManager.updateProgress(
                  topicId = topicId,
                  preparationType = preparationType,
                  progress = progress
               )
              
              if (success) {
                  // Update UI state
                  stateManager.updateTopicProgress(
                      topicId = topicId,
                      progress = progress,
                      preparationType = preparationType
                  )
                  
                  // Force immediate refresh
                  refreshTopics()
                  
                  logDebug("💾 Progress updated to $progress for topic $topicId")
              } else {
                  stateManager.setError("Failed to update progress. Please try again.")
              }
          } catch (e: Exception) {
              logError("Error updating topic progress: ${e.message}", e)
              stateManager.setError("Failed to update progress: ${e.message}")
          }
      }
  }

    // Debounced refresh to avoid excessive updates
    private fun debouncedRefreshTopics() {
        val now = System.currentTimeMillis()
        
        // Skip if recent refresh happened
        if (now - lastRefreshTime < REFRESH_DEBOUNCE_MS) {
            logDebug("⏱️ Skipping refresh, too recent")
            return
        }
        
        // Cancel any pending refresh
        refreshJob?.cancel()
        
        // Schedule a new refresh with delay
        refreshJob = viewModelScope.launch {
            delay(REFRESH_DEBOUNCE_MS * 2)
            refreshTopics()
            lastRefreshTime = System.currentTimeMillis()
        }
    }

    /**
     * Sets the current subject being viewed and refreshes the topics.
     * @param subjectId The ID of the subject to set as current
     */
    fun setCurrentSubject(subjectId: Long?) {
        if (subjectId == null) {
            stateManager.setSubjectId(null)
            return
        }
        
       // Check if this is the same subject and we already have topics for it
       if (uiState.value.subjectId == subjectId &&
           uiState.value.topics.isNotEmpty() &&
           uiState.value.topics.firstOrNull()?.topic?.subjectId == subjectId) {
           logDebug("Subject $subjectId already selected with topics loaded, skipping")
           return
       }

        // Special handling for History (ID 1) to improve performance
        val isHistory = subjectId == 1L

        // Clear existing topics when selecting a new subject
        stateManager.clearTopicsForNewSubject(subjectId)

        viewModelScope.launch {
            try {
                // First load the subject entity and update total topics
                logDebug("Loading subject with ID: $subjectId")
                val subject = dataManager.getSubjectWithTopicCount(subjectId)

                if (subject != null) {
                    logDebug("Subject loaded: ${subject.name} with ${subject.totalTopics} topics")
                    stateManager.setSubject(subject)

                    // Set a smaller initial UI update for History to avoid lag
                    if (isHistory) {
                        stateManager.setLoading(true, "Loading History data...")
                    }

                    // Delegate topic loading to data manager
                    val processedTopics = dataManager.loadTopicsForSubject(subjectId, isHistory)

                    // Update UI state
                    stateManager.setTopics(processedTopics)

                    logDebug("UI state updated with ${processedTopics.size} topics for subject $subjectId")
                    
                    // Clear topic cache when subject changes
                    topicManager.clearCache()
                } else {
                    logError("Subject with ID $subjectId not found")
                    stateManager.setError("Subject with ID $subjectId not found")
                    stateManager.setLoading(false)
                }
            } catch (e: Exception) {
                logError("Error loading subject: ${e.message}", e)
                stateManager.setError("Error loading subject: ${e.message}")
                stateManager.setLoading(false)
            }
        }
    }

    private fun refreshTopics() {
        // Only update loading state if we're not already loading
        if (!uiState.value.isLoading) {
            stateManager.setLoading(true, null)
        }

        val subjectId = uiState.value.subjectId
        if (subjectId != null) {
            logDebug("Refreshing topics for subject ID: $subjectId")
            viewModelScope.launch {
                try {
                    // Delegate to data manager for processing
                    val processedTopics = dataManager.loadTopicsForSubject(subjectId, subjectId == 1L)

                    // Update the UI state
                    stateManager.setTopics(processedTopics)

                    logDebug("UI state updated with ${processedTopics.size} topics for subject $subjectId")
                    
                    // Clear topic cache after refresh
                    topicManager.clearCache()
                } catch (e: Exception) {
                    logError("Exception in refreshTopics: ${e.message}", e)
                    stateManager.setError("Error loading topics: ${e.message}")
                    stateManager.setLoading(false)
                }
            }
        } else {
            // If no subject ID is selected, load all subjects
            logDebug("No specific subject ID selected, loading all subjects")
            viewModelScope.launch {
                try {
                    val allSubjects = subjectRepository.getAllSubjects().first()
                    if (allSubjects.isNotEmpty()) {
                        loadTopicsForExistingSubjects(allSubjects)
                    } else {
                        stateManager.setLoading(false, "No subjects found. Please initialize syllabus.")
                    }
                } catch (e: Exception) {
                    logError("Error loading all subjects: ${e.message}")
                    stateManager.setError("Failed to load subjects: ${e.message}")
                    stateManager.setLoading(false)
                }
            }
        }
    }

    private fun initializeSyllabus() {
        logDebug("⭐ Starting syllabus initialization")
        viewModelScope.launch {
            try {
                val startTime = System.currentTimeMillis()
                stateManager.setLoading(true, "Initializing syllabus...")
                
                // Delegate to data manager for initializing syllabus
                val initialized = dataManager.initializeSyllabus()
                
                if (initialized) {
                    val existingSubjects = subjectRepository.getAllSubjects().first()
                    
                    if (existingSubjects.isNotEmpty()) {
                        val (topics, message, error) = dataManager.loadTopicsForExistingSubjects(existingSubjects)
                        
                        // Update UI state with loaded topics
                        stateManager.updateState { it -> 
                            it.copy(
                                topics = topics,
                                message = message,
                                error = error,
                                isLoading = false
                            ) 
                        }
                        
                        hasInitializedSyllabus = true
                        val endTime = System.currentTimeMillis()
                        logDebug("⚡ Initialization completed in ${endTime - startTime}ms with ${topics.size} topics")
                    } else {
                        stateManager.updateState { it -> 
                            it.copy(
                                error = "No subjects found after initialization",
                                isLoading = false
                            )
                        }
                    }
                } else {
                    stateManager.setError("Failed to initialize syllabus. Please try again.")
                    stateManager.setLoading(false)
                }
            } catch (e: Exception) {
                logError("❌ Error initializing syllabus: ${e.message}")
                stateManager.setError("Failed to load syllabus: ${e.message}")
                stateManager.setLoading(false)
            }
        }
    }

    /**
     * Helper function to load all topics for a list of subjects
     */
    private suspend fun loadTopicsForExistingSubjects(subjects: List<SubjectEntity>) {
        // Delegate to data manager
        val (allTopics, message, error) = dataManager.loadTopicsForExistingSubjects(subjects)
        
        // Update UI state
        stateManager.updateState { it ->
            it.copy(
                topics = allTopics,
                message = message,
                isLoading = false,
                error = error
            )
        }
        
        logDebug("UI state updated with ${allTopics.size} topics across ${subjects.size} subjects")
    }

    /**
     * Force updates syllabus data from JSON files
     * This will load new topics that have been added to the JSON files
     */
    fun updateSyllabusFromJson() {
        logDebug("⭐ Starting syllabus update from JSON")
        viewModelScope.launch {
            try {
                // Clear cache to ensure fresh data is loaded
                topicManager.clearCache()
                stateManager.setLoading(true, "Updating syllabus from JSON...")
                
                // Delegate to data manager for JSON update
                val (totalUpdated, elapsedTime) = dataManager.updateSyllabusFromJson()
                
                // Reload all subjects after update
                val updatedSubjects = subjectRepository.getAllSubjects().first()
                loadTopicsForExistingSubjects(updatedSubjects)
                
                stateManager.setMessage("Syllabus updated with $totalUpdated changes in ${elapsedTime}ms")
                stateManager.setLoading(false)
                
                logDebug("⚡ Syllabus update completed with $totalUpdated changes")
            } catch (e: Exception) {
                logError("❌ Error updating syllabus: ${e.message}")
                stateManager.setError("Failed to update syllabus: ${e.message}")
                stateManager.setLoading(false)
            }
        }
    }
    
    /**
     * Updates syllabus data specifically for a given subject ID
     * This ensures the subject's JSON file is properly loaded
     * @param subjectId The ID of the subject to update
     */
    fun updateSyllabusFromJsonForSubject(subjectId: Long) {
        logDebug("⭐ Starting targeted syllabus update for subject ID: $subjectId")
        viewModelScope.launch {
            try {
                // Clear cache to ensure fresh data is loaded
                topicManager.clearCache()
                
                // Delegate to data manager
                val updatedCount = dataManager.updateSyllabusFromJsonForSubject(subjectId)
                
                if (updatedCount > 0) {
                    // Ensure we're still focusing on this subject
                    setCurrentSubject(subjectId)
                    
                    // Give a brief delay to let the database update complete
                    delay(100)
                    
                    // Force a refresh of the topics to ensure we see the new data
                    refreshTopics()
                    
                    stateManager.setMessage("Updated $updatedCount entries for this subject")
                } else {
                    stateManager.setError("No updates found for this subject")
                    stateManager.setLoading(false)
                }
            } catch (e: Exception) {
                logError("❌ Error updating syllabus for subject $subjectId: ${e.message}", e)
                stateManager.setError("Failed to update syllabus: ${e.message}")
                stateManager.setLoading(false)
            }
        }
    }

    private var refreshJob: Job? = null
    private var lastRefreshTime = 0L
    private val REFRESH_DEBOUNCE_MS = 500L

    // Logging helper functions to ensure consistent logging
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
    
    private fun logInfo(message: String) {
        Timber.tag(TAG).i(message)
    }
    
    private fun logWarning(message: String) {
        Timber.tag(TAG).w(message)
    }

    companion object {
        private const val TAG = "SyllabusViewModel"
    }
}
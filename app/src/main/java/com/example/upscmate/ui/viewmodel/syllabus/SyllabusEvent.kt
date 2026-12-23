package com.example.upscmate.ui.viewmodel.syllabus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.model.syllabus.RecommendedTopic
import com.example.upscmate.data.model.syllabus.SyllabusRecommendation
import com.example.upscmate.domain.usecase.ai.GetSyllabusRecommendationsUseCase
import com.example.upscmate.domain.usecase.ai.SyllabusRecommendationParams
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressParams
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

sealed class SyllabusEvent {
    // Progress events
    data class UpdateProgress(
        val topicId: Long,
        val preparationType: PreparationType,
        val progress: Float
    ) : SyllabusEvent()

    // Selection events
    data class SelectPreparationType(val type: PreparationType) : SyllabusEvent()
    data class SelectSubject(val subjectId: Long?) : SyllabusEvent()
    
    // Combined initialization event to avoid race conditions
    data class Initialize(
        val preparationType: PreparationType,
        val subjectId: Long? = null
    ) : SyllabusEvent()

    // Status events
    object RefreshTopics : SyllabusEvent()
    object ClearError : SyllabusEvent()
    object InitializeSyllabus : SyllabusEvent()
    object UpdateSyllabusFromJson : SyllabusEvent()

    // Topic events
    data class MarkTopicStudied(val topicId: Long) : SyllabusEvent()
    data class MarkTopicCompleted(val topicId: Long) : SyllabusEvent()

    // Navigation events
    data class NavigateToChapter(val subjectId: Long) : SyllabusEvent()
    data class NavigateToTopic(val chapterId: Long) : SyllabusEvent()
    data class NavigateToSubtopic(val topicId: Long) : SyllabusEvent()
    data class NavigateBack(val targetLevel: Int? = null) : SyllabusEvent()

    // Subject-specific syllabus update
    data class UpdateSyllabusFromJsonForSubject(val subjectId: Long) : SyllabusEvent()

    // Loading and message events
    data class SetLoading(val isLoading: Boolean, val message: String? = null) : SyllabusEvent()
    data class SetMessage(val message: String) : SyllabusEvent() 
    data class SetError(val error: String) : SyllabusEvent()
    data class ScheduleRevision(val topicId: Long, val confidence: Float) : SyllabusEvent()
}

data class SyllabusError(
    val message: String,
    val type: ErrorType = ErrorType.GENERIC
) {
    enum class ErrorType {
        GENERIC,
        NETWORK,
        DATABASE,
        VALIDATION
    }
}

/**
 * Coordinator class that orchestrates interactions between various Syllabus manager classes.
 * It provides a unified interface for the SyllabusViewModel to interact with different managers,
 * ensuring consistent error handling and coordinated operations.
 */
class SyllabusCoordinator @Inject constructor(
    private val topicManager: SyllabusTopicManager,
    private val dataManager: SyllabusDataManager,
    private val uiStateManager: SyllabusUiStateManager,
    private val updateTopicProgressUseCase: UpdateTopicProgressUseCase // Changed from SyllabusProgressManager
) {
    private val TAG = "SyllabusCoordinator"

    // Expose UI state for ViewModel to observe
    val uiState: StateFlow<SyllabusUiState> get() = uiStateManager.uiState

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
            // Directly call the use case
            val updated = updateTopicProgressUseCase(
                UpdateTopicProgressParams(
                    topicId,
                    preparationType,
                    progress
                )
            )
            if (!updated) {
                logWarning("Use case returned false for progress update on topic $topicId")
                uiStateManager.setError("Failed to update progress")
                return false
            }

            // Update UI state
            uiStateManager.updateTopicProgress(topicId, progress, preparationType)

            // Clear topic from cache
            topicManager.removeFromCache(topicId)

            logDebug("Successfully updated progress for topic $topicId to $progress")
            return true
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
    suspend fun getTopicByName(topicName: String): com.example.upscmate.domain.model.syllabus.Topic? {
        try {
            // Ask the topic manager to find the topic
            val topic = topicManager.getTopicByName(topicName)

            // If not found in database, try in UI state
            if (topic == null) {
                val foundInState = findTopicInState(topicName)
                if (foundInState != null) {
                    logDebug("Found topic in UI state: $topicName with ID ${foundInState.id}")
                    // Ensure topicManager has toDomainTopic or handle conversion here
                    return topicManager.toDomainTopic(foundInState) // This relies on SyllabusTopicManager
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
    private fun findTopicInState(topicName: String): Topic? {
        return topicManager.findTopicInTopics(topicName, uiState.value.topics)
    }

    // Logging helper functions
    private fun logDebug(message: String) {
        Timber.Forest.tag(TAG).d(message)
    }

    private fun logError(message: String, error: Throwable? = null) {
        if (error != null) {
            Timber.Forest.tag(TAG).e(error, message)
        } else {
            Timber.Forest.tag(TAG).e(message)
        }
    }

    private fun logWarning(message: String) {
        Timber.Forest.tag(TAG).w(message)
    }
}

@HiltViewModel
class SyllabusRecommendationViewModel @Inject constructor(
    private val getSyllabusRecommendationsUseCase: GetSyllabusRecommendationsUseCase
) : ViewModel() {

    // UI states
    sealed class RecommendationState {
        object Initial : RecommendationState()
        object Loading : RecommendationState()
        data class Success(val recommendations: SyllabusRecommendation) : RecommendationState()
        data class Error(val message: String) : RecommendationState()
    }

    private val _recommendationState =
        MutableStateFlow<RecommendationState>(RecommendationState.Initial)
    val recommendationState: StateFlow<RecommendationState> = _recommendationState.asStateFlow()

    private val _examDate = MutableStateFlow<String?>(null)
    val examDate: StateFlow<String?> = _examDate.asStateFlow()

    fun updateExamDate(date: String?) {
        _examDate.value = date
    }

    fun getRecommendations() {
        _recommendationState.value = RecommendationState.Loading

        viewModelScope.launch {
            try {
                val completedTopics = listOf("Indian Polity", "Ancient History", "Geography")
                val upcomingTopics = listOf(
                    "Economics",
                    "Modern History",
                    "International Relations",
                    "Environment",
                    "Science and Technology"
                )

                val params = SyllabusRecommendationParams(
                    completedTopics = completedTopics,
                    upcomingTopics = upcomingTopics,
                    examDate = _examDate.value
                )

                when (val result = getSyllabusRecommendationsUseCase.invoke(params)) {
                    is Result.Success -> {
                        // TODO: Process result.data instead of mock data for actual recommendations
                        val mockRecommendation = SyllabusRecommendation(
                            strengthAreas = completedTopics.take(3),
                            recommendedTopics = upcomingTopics.take(5).mapIndexed { index, topic ->
                                RecommendedTopic(
                                    name = topic,
                                    reason = "Important for UPSC exam preparation (Priority ${index + 1})"
                                )
                            },
                            studyStrategy = "Focus on completing core topics first, then move to advanced topics.",
                            topicConnections = "Connect Indian history with geography concepts for better retention."
                        )

                        _recommendationState.value = RecommendationState.Success(mockRecommendation)

                        Timber.d("AI Response for syllabus recommendations: ${result.data}")
                    }
                    is Result.Error -> {
                        _recommendationState.value = RecommendationState.Error(
                            result.exception.message ?: "Unknown error getting syllabus recommendations" // Access exception.message
                        )
                        Timber.e(result.exception, "Error getting syllabus recommendations")
                    }
                    is Result.Loading -> {
                        _recommendationState.value = RecommendationState.Loading
                    }
                }
            } catch (e: Exception) {
                _recommendationState.value = RecommendationState.Error(
                    e.message ?: "An unexpected error occurred"
                )
                Timber.e(e, "Unexpected error during syllabus recommendation generation")
            }
        }
    }

    fun clearState() {
        _recommendationState.value = RecommendationState.Initial
        _examDate.value = null
    }
}
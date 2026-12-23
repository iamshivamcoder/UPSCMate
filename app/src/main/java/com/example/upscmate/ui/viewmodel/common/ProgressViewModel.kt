package com.example.upscmate.ui.viewmodel.common

import com.example.upscmate.data.manager.UserManager
import com.example.upscmate.data.repository.profile.ProgressRepository
import com.example.upscmate.domain.model.progress.ProgressSummary
import com.example.upscmate.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import timber.log.Timber
import javax.inject.Inject

/**
 * UI State for Progress tracking
 */
data class ProgressUiState(
    val progressSummary: Resource<ProgressSummary> = Resource.Loading(),
    val isRefreshing: Boolean = false,
    override val isLoading: Boolean = false,
    override val error: String? = null,
    override val message: String? = null
) : UiState {
    override fun copyCommon(
        isLoading: Boolean,
        error: String?,
        message: String?
    ): UiState = copy(
        isLoading = isLoading,
        error = error,
        message = message
    )
}

/**
 * A shared ViewModel that provides progress data to multiple screens
 * This ensures consistency in progress reporting across the app
 * 
 * MIGRATED TO BaseViewModel
 */
@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val progressRepository: ProgressRepository,
    private val userManager: UserManager
) : BaseViewModel<ProgressUiState>(ProgressUiState()) {

    init {
        // Only load progress data if user is authenticated
        if (userManager.isUserSignedIn()) {
            loadProgressData()
        } else {
            updateState { it.copy(progressSummary = Resource.Error("Please sign in to view your progress")) }
        }
        
        // Observe authentication state changes
        launch {
            userManager.isAuthenticated.collect { isAuthenticated ->
                if (isAuthenticated) {
                    loadProgressData()
                } else {
                    updateState { it.copy(progressSummary = Resource.Error("Please sign in to view your progress")) }
                }
            }
        }
    }

    /**
     * Load all progress data from repository
     */
    fun loadProgressData() {
        launch {
            updateState { it.copy(isRefreshing = true) }
            progressRepository.getProgressSummary().collect { result ->
                updateState { state ->
                    state.copy(
                        progressSummary = result,
                        isRefreshing = result is Resource.Loading
                    )
                }
            }
        }
    }

    /**
     * Update topic status and refresh progress data
     */
    fun updateTopicStatus(topicId: Long, isCompleted: Boolean) = launchWithLoading {
        val status = if (isCompleted) {
            com.example.upscmate.data.database.entity.syllabus.TopicStatus.COMPLETED
        } else {
            com.example.upscmate.data.database.entity.syllabus.TopicStatus.IN_PROGRESS
        }
        
        val result = progressRepository.updateTopicStatus(topicId, status)
        
        if (result is Resource.Success) {
            loadProgressData()
        }
    }

    /**
     * Convenience method for getting a simple progress percent
     */
    fun getOverallProgressPercent(): Int {
        val summary = uiState.value.progressSummary
        return if (summary is Resource.Success) {
            (summary.data.overallProgress * 100).toInt()
        } else {
            0
        }
    }
    
    /**
     * Get the percentage of completed topics
     */
    fun getCompletedTopicsPercent(): Int {
        val summary = uiState.value.progressSummary
        return if (summary is Resource.Success) {
            val total = summary.data.totalTopics
            if (total > 0) {
                (summary.data.completedTopics * 100 / total)
            } else {
                0
            }
        } else {
            0
        }
    }
    
    /**
     * Get a formatted string showing completed/total topics
     */
    fun getTopicsProgressText(): String {
        val summary = uiState.value.progressSummary
        return if (summary is Resource.Success) {
            "${summary.data.completedTopics}/${summary.data.totalTopics} topics"
        } else {
            "0/0 topics"
        }
    }
}
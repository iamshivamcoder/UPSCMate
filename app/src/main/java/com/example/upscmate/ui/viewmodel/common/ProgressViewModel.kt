package com.example.upscmate.ui.viewmodel.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.manager.UserManager
import com.example.upscmate.data.repository.progress.ProgressRepository
import com.example.upscmate.domain.model.progress.ProgressSummary
import com.example.upscmate.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * A shared ViewModel that provides progress data to multiple screens
 * This ensures consistency in progress reporting across the app
 */
@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val progressRepository: ProgressRepository,
    private val userManager: UserManager
) : ViewModel() {

    // Progress summary for dashboard and quick stats
    private val _progressSummary = MutableStateFlow<Resource<ProgressSummary>>(Resource.Loading())
    val progressSummary: StateFlow<Resource<ProgressSummary>> = _progressSummary.asStateFlow()

    // Loading state for UI components
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        // Only load progress data if user is authenticated
        if (userManager.isUserSignedIn()) {
            loadProgressData()
        } else {
            _progressSummary.value = Resource.Error("Please sign in to view your progress")
        }
        
        // Observe authentication state changes
        viewModelScope.launch {
            userManager.isAuthenticated.collect { isAuthenticated ->
                if (isAuthenticated) {
                    loadProgressData()
                } else {
                    _progressSummary.value = Resource.Error("Please sign in to view your progress")
                }
            }
        }
    }

    /**
     * Load all progress data from repository
     */
    fun loadProgressData() {
        viewModelScope.launch {
            _isRefreshing.value = true
            progressRepository.getProgressSummary().collect { result ->
                _progressSummary.value = result
                if (result !is Resource.Loading) {
                    _isRefreshing.value = false
                }
            }
        }
    }

    /**
     * Update topic status and refresh progress data
     */
    fun updateTopicStatus(topicId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            val status = if (isCompleted) {
                com.example.upscmate.data.database.entity.syllabus.TopicStatus.COMPLETED
            } else {
                com.example.upscmate.data.database.entity.syllabus.TopicStatus.IN_PROGRESS
            }
            
            val result = progressRepository.updateTopicStatus(topicId, status)
            
            if (result is Resource.Success) {
                // Reload data to update progress
                loadProgressData()
            }
        }
    }

    /**
     * Convenience method for getting a simple progress percent
     * for use in small UI components that just need a number
     */
    fun getOverallProgressPercent(): Int {
        val summary = _progressSummary.value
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
        val summary = _progressSummary.value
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
        val summary = _progressSummary.value
        return if (summary is Resource.Success) {
            "${summary.data.completedTopics}/${summary.data.totalTopics} topics"
        } else {
            "0/0 topics"
        }
    }
}
package com.example.upscmate.ui.viewmodel.study

import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.repository.study.RevisionRepository
import com.example.upscmate.domain.model.study.RevisionSchedule
import com.example.upscmate.ui.viewmodel.common.BaseViewModel
import com.example.upscmate.ui.viewmodel.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

/**
 * UI State for Revision screen
 */
data class RevisionUiState(
    val dueRevisions: List<RevisionSchedule> = emptyList(),
    val dueRevisionsCount: Int = 0,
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
 * ViewModel for handling spaced repetition system functionality
 * 
 * MIGRATED TO BaseViewModel - Reduced from 145 lines to ~80 lines!
 */
@HiltViewModel
class RevisionViewModel @Inject constructor(
    private val revisionRepository: RevisionRepository
) : BaseViewModel<RevisionUiState>(RevisionUiState()) {

    private var revisionsJob: Job? = null
    private var countJob: Job? = null

    init {
        loadDueRevisions()
        monitorDueRevisionsCount()
    }
    
    /**
     * Load all revisions due for today
     */
    fun loadDueRevisions() {
        revisionsJob?.cancel()
        revisionsJob = viewModelScope.launch {
            revisionRepository.getDueRevisions()
                .catch { e ->
                    setError("Failed to load revisions: ${e.localizedMessage}")
                }
                .collect { revisions ->
                    updateState { it.copy(dueRevisions = revisions) }
                }
        }
    }
    
    /**
     * Load due revisions limited to a specific number
     */
    fun loadDueRevisions(limit: Int) {
        revisionsJob?.cancel()
        revisionsJob = viewModelScope.launch {
            revisionRepository.getDueRevisions(limit)
                .catch { e ->
                    setError("Failed to load revisions: ${e.localizedMessage}")
                }
                .collect { revisions ->
                    updateState { it.copy(dueRevisions = revisions) }
                }
        }
    }
    
    /**
     * Monitor the count of due revisions
     */
    private fun monitorDueRevisionsCount() {
        countJob?.cancel()
        countJob = viewModelScope.launch {
            revisionRepository.getDueRevisionsCount()
                .catch { _ ->
                    // Silent fail for count monitoring
                }
                .collect { count ->
                    updateState { it.copy(dueRevisionsCount = count) }
                }
        }
    }
    
    /**
     * Mark a topic as revised with the given confidence level
     */
    fun markTopicAsRevised(topicId: Long, confidence: Float) = launchWithLoading {
        val result = revisionRepository.markTopicAsRevised(topicId, confidence)
        if (!result) {
            setError("Failed to update revision status")
        }
    }
    
    /**
     * Schedule a new topic for revision
     */
    fun scheduleTopicRevision(topicId: Long, confidence: Float = 0.5f) = launchWithLoading {
        val result = revisionRepository.scheduleTopicRevision(topicId, confidence)
        if (result <= 0) {
            setError("Failed to schedule topic for revision")
        }
    }
    
    /**
     * Calculate the next optimal revision date for a topic based on repetition count and confidence
     */
    fun calculateNextRevisionDate(repetitionCount: Int, confidence: Float): Date {
        return com.example.upscmate.domain.model.study.calculateNextRevision(repetitionCount, confidence)
    }
}
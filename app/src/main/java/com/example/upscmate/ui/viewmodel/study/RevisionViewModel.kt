package com.example.upscmate.ui.viewmodel.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.repository.study.RevisionRepository
import com.example.upscmate.domain.model.study.RevisionSchedule
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.Date
import javax.inject.Inject

/**
 * ViewModel for handling spaced repetition system functionality
 */
@HiltViewModel
class RevisionViewModel @Inject constructor(
    private val revisionRepository: RevisionRepository
) : ViewModel() {

    private val _dueRevisions = MutableStateFlow<List<RevisionSchedule>>(emptyList())
    val dueRevisions: StateFlow<List<RevisionSchedule>> = _dueRevisions
    
    private val _dueRevisionsCount = MutableStateFlow(0)
    val dueRevisionsCount: StateFlow<Int> = _dueRevisionsCount
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        loadDueRevisions()
        monitorDueRevisionsCount()
    }
    
    /**
     * Load all revisions due for today
     */
    fun loadDueRevisions() {
        _isLoading.value = true
        _error.value = null
        
        viewModelScope.launch {
            revisionRepository.getDueRevisions()
                .catch { e ->
                    Timber.e(e, "Error loading due revisions")
                    _error.value = "Failed to load revisions: ${e.localizedMessage}"
                    _isLoading.value = false
                }
                .collect { revisions ->
                    _dueRevisions.value = revisions
                    _isLoading.value = false
                }
        }
    }
    
    /**
     * Load due revisions limited to a specific number
     */
    fun loadDueRevisions(limit: Int) {
        _isLoading.value = true
        _error.value = null
        
        viewModelScope.launch {
            revisionRepository.getDueRevisions(limit)
                .catch { e ->
                    Timber.e(e, "Error loading due revisions")
                    _error.value = "Failed to load revisions: ${e.localizedMessage}"
                    _isLoading.value = false
                }
                .collect { revisions ->
                    _dueRevisions.value = revisions
                    _isLoading.value = false
                }
        }
    }
    
    /**
     * Monitor the count of due revisions
     */
    private fun monitorDueRevisionsCount() {
        viewModelScope.launch {
            revisionRepository.getDueRevisionsCount()
                .catch { e ->
                    Timber.e(e, "Error getting due revisions count")
                }
                .collect { count ->
                    _dueRevisionsCount.value = count
                }
        }
    }
    
    /**
     * Mark a topic as revised with the given confidence level
     * @param topicId The ID of the topic revised
     * @param confidence The confidence level (0.0 to 1.0) the user had when reviewing the topic
     */
    fun markTopicAsRevised(topicId: Long, confidence: Float) {
        viewModelScope.launch {
            try {
                val result = revisionRepository.markTopicAsRevised(topicId, confidence)
                if (result) {
                    // Refresh the list of due revisions
                    loadDueRevisions()
                } else {
                    _error.value = "Failed to update revision status"
                }
            } catch (e: Exception) {
                Timber.e(e, "Error marking topic as revised")
                _error.value = "Error updating revision: ${e.localizedMessage}"
            }
        }
    }
    
    /**
     * Schedule a new topic for revision
     * @param topicId The ID of the topic to schedule
     * @param confidence The initial confidence level (0.0 to 1.0)
     */
    fun scheduleTopicRevision(topicId: Long, confidence: Float = 0.5f) {
        viewModelScope.launch {
            try {
                val result = revisionRepository.scheduleTopicRevision(topicId, confidence)
                if (result <= 0) {
                    _error.value = "Failed to schedule topic for revision"
                }
            } catch (e: Exception) {
                Timber.e(e, "Error scheduling topic for revision")
                _error.value = "Error scheduling revision: ${e.localizedMessage}"
            }
        }
    }
    
    /**
     * Calculate the next optimal revision date for a topic based on repetition count and confidence
     */
    fun calculateNextRevisionDate(repetitionCount: Int, confidence: Float): Date {
        return com.example.upscmate.domain.model.study.calculateNextRevision(repetitionCount, confidence)
    }
}
package com.example.upscmate.ui.viewmodel.syllabus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.repository.study.RevisionRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository // Added import
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import com.example.upscmate.domain.model.syllabus.Topic
import com.example.upscmate.domain.usecase.syllabus.GetTopicByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * ViewModel for displaying topic details and managing attributes
 */
@HiltViewModel
class SyllabusTopicViewModel @Inject constructor(
    private val getTopicByIdUseCase: GetTopicByIdUseCase,
    private val topicMapper: TopicMapper,
    private val topicRepository: TopicRepository,
    private val revisionRepository: RevisionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TopicDetailUiState())
    val uiState: StateFlow<TopicDetailUiState> = _uiState.asStateFlow()

    fun loadTopicDetails(topicId: Long) {
        _uiState.update {
            it.copy(
                isLoading = true,
                error = null,
                currentTopic = null,
                childTopics = emptyList(),
                feedbackMessage = null
            )
        }

        viewModelScope.launch {
            try {
                Timber.d("Loading topic details for ID: $topicId")
                val entity = topicRepository.getTopicById(topicId)
                if (entity != null) {
                    val topic = topicMapper.mapToDomain(entity)
                    val children = topicRepository.getChildTopicsByParentIdSync(topicId)
                        .map { topicMapper.mapToDomain(it) }
                    val progress = ((topic.prelimsProgress + topic.mainsProgress) / 2f).coerceIn(0f, 1f)
                    _uiState.update {
                        it.copy(
                            currentTopic = topic,
                            childTopics = children,
                            progress = progress,
                            isCompleted = entity.status == com.example.upscmate.data.database.entity.syllabus.TopicStatus.COMPLETED,
                            isFlagged = entity.isFlagged,
                            isLoading = false,
                            error = null
                        )
                    }
                } else {
                    Timber.e("Topic not found with ID: $topicId")
                    _uiState.update {
                        it.copy(
                            error = "Topic not found",
                            isLoading = false
                        )
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Error loading topic details")
                _uiState.update {
                    it.copy(
                        error = "Error loading topic: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun updateTopicProgress(progress: Float) {
        val currentTopic = _uiState.value.currentTopic ?: return
        val clamped = progress.coerceIn(0f, 1f)
        val previousProgress = _uiState.value.progress
        val previousCompleted = _uiState.value.isCompleted

        _uiState.update { it.copy(progress = clamped, isCompleted = clamped >= 1f, isSaving = true, error = null) }

        viewModelScope.launch {
            try {
                val ok = topicRepository.updateBothProgress(currentTopic.id, clamped)
                if (ok) {
                    val updatedEntity = topicRepository.getTopicById(currentTopic.id)
                    if (updatedEntity != null) {
                        updatedEntity.parentId?.let { parentId ->
                            val children = topicRepository.getChildTopicsByParentIdSync(parentId)
                            if (children.isNotEmpty()) {
                                val avg = children.map { (it.prelimsProgress + it.mainsProgress) / 2f }.average().toFloat().coerceIn(0f, 1f)
                                topicRepository.updateBothProgress(parentId, avg)
                            }
                        }
                        com.example.upscmate.ui.components.syllabus.SyllabusHelper.clearAllCaches()
                        _uiState.update {
                            it.copy(
                                currentTopic = topicMapper.mapToDomain(updatedEntity),
                                progress = clamped,
                                isCompleted = updatedEntity.status == com.example.upscmate.data.database.entity.syllabus.TopicStatus.COMPLETED,
                                isSaving = false,
                                feedbackMessage = if (clamped >= 1f) "Marked as completed!" else "Progress saved (${(clamped * 100).toInt()}%)"
                            )
                        }
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            progress = previousProgress,
                            isCompleted = previousCompleted,
                            isSaving = false,
                            feedbackMessage = "Failed to save progress"
                        )
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Error updating topic progress")
                _uiState.update {
                    it.copy(
                        progress = previousProgress,
                        isCompleted = previousCompleted,
                        isSaving = false,
                        feedbackMessage = "Error updating progress: ${e.message}"
                    )
                }
            }
        }
    }

    fun toggleCompleted() {
        val currentTopic = _uiState.value.currentTopic ?: return
        val newCompleted = !_uiState.value.isCompleted
        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            try {
                topicRepository.setTopicCompleted(currentTopic.id, newCompleted)
                val updatedEntity = topicRepository.getTopicById(currentTopic.id)
                com.example.upscmate.ui.components.syllabus.SyllabusHelper.clearAllCaches()
                _uiState.update {
                    it.copy(
                        currentTopic = updatedEntity?.let { e -> topicMapper.mapToDomain(e) } ?: it.currentTopic,
                        progress = if (newCompleted) 1f else 0f,
                        isCompleted = newCompleted,
                        isSaving = false,
                        feedbackMessage = if (newCompleted) "Topic marked complete" else "Topic marked incomplete"
                    )
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Error toggling topic completion")
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        feedbackMessage = "Failed to update completion: ${e.message}"
                    )
                }
            }
        }
    }

    fun toggleFlag() {
        val currentTopic = _uiState.value.currentTopic ?: return
        val newFlag = !_uiState.value.isFlagged
        _uiState.update { it.copy(isFlagged = newFlag) }

        viewModelScope.launch {
            try {
                topicRepository.updateTopicFlag(currentTopic.id, newFlag)
                _uiState.update {
                    it.copy(feedbackMessage = if (newFlag) "Topic bookmarked" else "Bookmark removed")
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Error toggling topic flag")
                _uiState.update {
                    it.copy(
                        isFlagged = !newFlag,
                        feedbackMessage = "Failed to update bookmark"
                    )
                }
            }
        }
    }

    fun scheduleTopicRevision(topicId: Long, confidence: Float) {
        viewModelScope.launch {
            try {
                val id = revisionRepository.scheduleTopicRevision(topicId, confidence)
                _uiState.update {
                    it.copy(
                        feedbackMessage = if (id > 0L) "Revision scheduled!" else "Please sign in to schedule revisions"
                    )
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Error scheduling topic for revision")
                _uiState.update {
                    it.copy(feedbackMessage = "Error scheduling revision: ${e.message}")
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}

/**
 * UI State for topic details screen
 */
data class TopicDetailUiState(
    val currentTopic: Topic? = null,
    val childTopics: List<Topic> = emptyList(),
    val progress: Float? = null,
    val isCompleted: Boolean = false,
    val isFlagged: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val feedbackMessage: String? = null
)

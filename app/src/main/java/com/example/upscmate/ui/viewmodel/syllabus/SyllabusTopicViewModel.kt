package com.example.upscmate.ui.viewmodel.syllabus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.repository.syllabus.TopicRepository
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
    private val topicRepository: TopicRepository
) : ViewModel() {

    // UI State for topic details
    private val _uiState = MutableStateFlow(TopicDetailUiState())
    val uiState: StateFlow<TopicDetailUiState> = _uiState.asStateFlow()
    
    // Load topic details by ID
    fun loadTopicDetails(topicId: Long) {
        _uiState.update { it.copy(isLoading = true) }
        
        viewModelScope.launch {
            try {
                Timber.d("Loading topic details for ID: $topicId")
                val topic = getTopicByIdUseCase(topicId)
                
                if (topic != null) {
                    Timber.d("Topic loaded: ${topic.name}")
                    
                    // Calculate progress based on both prelims and mains
                    val progress = (topic.prelimsProgress + topic.mainsProgress) / 2f
                    
                    _uiState.update { 
                        it.copy(
                            currentTopic = topic,
                            progress = progress,
                            isLoading = false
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
    
    // Update topic progress
    fun updateTopicProgress(progress: Float) {
        val currentTopic = _uiState.value.currentTopic ?: return
        
        // Update local UI state immediately for better UX
        _uiState.update { it.copy(progress = progress) }
        
        viewModelScope.launch {
            try {
                // Update in database
                val topicEntity = topicRepository.getTopicById(currentTopic.id)
                if (topicEntity != null) {
                    // Update both prelims and mains progress for now
                    val updatedEntity = topicEntity.copy(
                        prelimsProgress = progress,
                        mainsProgress = progress
                    )
                    topicRepository.updateTopic(updatedEntity)
                    
                    // Update UI state with correct domain model
                    val updatedTopic = topicMapper.mapToDomain(updatedEntity)
                    _uiState.update { 
                        it.copy(
                            currentTopic = updatedTopic,
                            progress = progress
                        )
                    }
                    
                    Timber.d("Topic progress updated: $progress")
                } else {
                    Timber.e("Failed to update topic progress - entity not found")
                    _uiState.update { 
                        it.copy(error = "Failed to update progress") 
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error updating topic progress")
                _uiState.update { 
                    it.copy(error = "Error updating progress: ${e.message}")
                }
            }
        }
    }
}

/**
 * UI State for topic details screen
 */
data class TopicDetailUiState(
    val currentTopic: Topic? = null,
    val progress: Float? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)
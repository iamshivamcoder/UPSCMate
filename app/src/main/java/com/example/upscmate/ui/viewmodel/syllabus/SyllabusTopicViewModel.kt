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

   // Create a private inner class for progress management
   private val progressManager = TopicProgressManager(topicMapper, topicRepository)
   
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
   
   // Update topic progress (delegated to manager)
   fun updateTopicProgress(progress: Float) {
       val currentTopic = _uiState.value.currentTopic ?: return
       
       // Update local UI state immediately for better UX
       _uiState.update { it.copy(progress = progress) }
       
       viewModelScope.launch {
           try {
               // Delegate to progress manager
               val result = progressManager.updateProgress(currentTopic.id, progress)
               
               when (result) {
                   is ProgressResult.Success -> {
                       _uiState.update { 
                           it.copy(currentTopic = result.updatedTopic) 
                       }
                       Timber.d("Topic progress updated: $progress")
                   }
                   is ProgressResult.Failure -> {
                       _uiState.update { 
                           it.copy(error = result.errorMessage) 
                       }
                       Timber.e(result.exception, "Failed to update progress")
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
   
   /**
    * Inner class for managing topic progress operations
    * Encapsulates database interactions and error handling
    */
   private inner class TopicProgressManager(
       private val topicMapper: TopicMapper,
       private val topicRepository: TopicRepository
   ) {
       /**
        * Updates a topic's progress in the database
        * @param topicId The ID of the topic to update
        * @param progress The new progress value (0.0-1.0)
        * @return ProgressResult indicating success or failure
        */
       suspend fun updateProgress(topicId: Long, progress: Float): ProgressResult {
           return try {
               // Get topic from repository
               val topicEntity = topicRepository.getTopicById(topicId)
               
               if (topicEntity != null) {
                   // Update both prelims and mains progress
                   val updatedEntity = topicEntity.copy(
                       prelimsProgress = progress,
                       mainsProgress = progress
                   )
                   topicRepository.updateTopic(updatedEntity)
                   
                   // Map to domain model
                   val updatedTopic = topicMapper.mapToDomain(updatedEntity)
                   ProgressResult.Success(updatedTopic)
               } else {
                   Timber.e("Failed to update topic progress - entity not found")
                   ProgressResult.Failure("Topic not found in database")
               }
           } catch (e: Exception) {
               Timber.e(e, "Error in progress manager while updating topic")
               ProgressResult.Failure("Database error while updating progress", e)
           }
       }
   }
   
   /**
    * Sealed class for progress operation results
    */
   sealed class ProgressResult {
       data class Success(val updatedTopic: Topic) : ProgressResult()
       data class Failure(val errorMessage: String, val exception: Exception? = null) : ProgressResult()
   }

    fun scheduleTopicRevision(topicId: Long, confidence: Float) {
        viewModelScope.launch {
            try {
                revisionRepository.scheduleTopicRevision(topicId, confidence)
            } catch (e: Exception) {
                Timber.e(e, "Error scheduling topic for revision")
                _uiState.update { 
                    it.copy(error = "Error scheduling revision: ${e.message}")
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

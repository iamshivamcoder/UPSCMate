package com.example.upscmate.ui.viewmodel.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.repository.practice.QuestionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.upscmate.domain.model.practice.Question

// Simple data class to represent a topic until proper implementation
data class TopicOption(val id: Long, val name: String)

@HiltViewModel
class AddQuestionViewModel @Inject constructor(
    private val questionRepository: QuestionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AddQuestionState>(AddQuestionState.Initial)
    val uiState: StateFlow<AddQuestionState> = _uiState.asStateFlow()
    
    // Temporary hardcoded topics for testing
    private val _topics = MutableStateFlow<List<TopicOption>>(
        listOf(
            TopicOption(1, "Indian Polity"),
            TopicOption(2, "Geography"),
            TopicOption(3, "History"),
            TopicOption(4, "Economy"),
            TopicOption(5, "Science & Technology"),
            TopicOption(6, "Environment"),
            TopicOption(7, "Current Affairs")
        )
    )
    val topics: StateFlow<List<TopicOption>> = _topics.asStateFlow()
    
    fun addQuestion(question: Question, syncWithRemote: Boolean = true) {
        viewModelScope.launch {
            _uiState.value = AddQuestionState.Loading
            
            try {
                questionRepository.addQuestion(question, syncWithRemote)
                _uiState.value = AddQuestionState.Success(
                    "Question added successfully${if (syncWithRemote) " and synced to remote" else ""}"
                )
            } catch (e: Exception) {
                _uiState.value = AddQuestionState.Error(
                    "Failed to add question: ${e.message ?: "Unknown error"}"
                )
            }
        }
    }
    
    sealed class AddQuestionState {
        data object Initial : AddQuestionState()
        data object Loading : AddQuestionState()
        data class Success(val message: String) : AddQuestionState()
        data class Error(val message: String) : AddQuestionState()
    }
}
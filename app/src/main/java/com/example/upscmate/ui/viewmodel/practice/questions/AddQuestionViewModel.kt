package com.example.upscmate.ui.viewmodel.practice.questions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.repository.practice.QuestionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.upscmate.domain.model.practice.Question

// Simple data class to represent a topic until proper implementation
data class Topic(val id: Long, val name: String)

@HiltViewModel
class AddQuestionViewModel @Inject constructor(
    private val questionRepository: QuestionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AddQuestionState>(AddQuestionState.Initial)
    val uiState: StateFlow<AddQuestionState> = _uiState.asStateFlow()
    
    // Temporary hardcoded topics for testing
    private val _topics = MutableStateFlow<List<Topic>>(
        listOf(
            Topic(1, "Indian Polity"),
            Topic(2, "Geography"),
            Topic(3, "History"),
            Topic(4, "Economy"),
            Topic(5, "Science & Technology"),
            Topic(6, "Environment"),
            Topic(7, "Current Affairs")
        )
    )
    val topics: StateFlow<List<Topic>> = _topics.asStateFlow()
    
    fun addQuestion(question: Question, syncWithRemote: Boolean = true) {
        viewModelScope.launch {
            _uiState.value = AddQuestionState.Loading
            
            try {
                val id = questionRepository.addQuestion(question, syncWithRemote)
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
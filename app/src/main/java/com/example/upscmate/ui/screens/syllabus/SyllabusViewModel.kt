package com.example.upscmate.ui.screens.syllabus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.models.Chapter
import com.example.upscmate.data.models.Subject
import com.example.upscmate.data.models.Subtopic
import com.example.upscmate.data.models.Topic
import com.example.upscmate.data.repository.SyllabusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SyllabusViewModel @Inject constructor(
    private val repository: SyllabusRepository
) : ViewModel() {
    
    private val _currentLevel = MutableStateFlow<SyllabusLevel>(SyllabusLevel.PAPER)
    val currentLevel = _currentLevel.asStateFlow()
    
    private val _currentParentId = MutableStateFlow<String?>(null)
    val currentParentId = _currentParentId.asStateFlow()
    
    private val _subjects = MutableStateFlow<List<Subject>>(emptyList())
    val subjects = _subjects.asStateFlow()
    
    private val _chapters = MutableStateFlow<List<Chapter>>(emptyList())
    val chapters = _chapters.asStateFlow()
    
    private val _topics = MutableStateFlow<List<Topic>>(emptyList())
    val topics = _topics.asStateFlow()
    
    private val _subtopics = MutableStateFlow<List<Subtopic>>(emptyList())
    val subtopics = _subtopics.asStateFlow()
    
    private val _parentStack = MutableStateFlow<List<String>>(emptyList())
    val parentStack = _parentStack.asStateFlow()
    
    init {
        loadInitialData()
    }
    
    private fun loadInitialData() {
        viewModelScope.launch {
            repository.getSubjectsForPaper("GS1")
                .collect { subjects ->
                    _subjects.value = subjects
                }
        }
    }
    
    fun navigateToSubject(subjectId: String) {
        viewModelScope.launch {
            _currentLevel.value = SyllabusLevel.SUBJECT
            _currentParentId.value = subjectId
            _parentStack.value = _parentStack.value + subjectId
            repository.getChaptersForSubject(subjectId)
                .collect { chapters ->
                    _chapters.value = chapters
                }
        }
    }
    
    fun navigateToChapter(chapterId: String) {
        viewModelScope.launch {
            _currentLevel.value = SyllabusLevel.CHAPTER
            _currentParentId.value = chapterId
            _parentStack.value = _parentStack.value + chapterId
            repository.getTopicsForChapter(chapterId)
                .collect { topics ->
                    _topics.value = topics
                }
        }
    }
    
    fun navigateToTopic(topicId: String) {
        viewModelScope.launch {
            _currentLevel.value = SyllabusLevel.TOPIC
            _currentParentId.value = topicId
            _parentStack.value = _parentStack.value + topicId
            repository.getSubtopicsForTopic(topicId)
                .collect { subtopics ->
                    _subtopics.value = subtopics
                }
        }
    }
    
    fun navigateUp() {
        if (_parentStack.value.isNotEmpty()) {
            val newParents = _parentStack.value.dropLast(1)
            _parentStack.value = newParents
            
            when (_currentLevel.value) {
                SyllabusLevel.TOPIC -> {
                    _currentLevel.value = SyllabusLevel.CHAPTER
                    newParents.lastOrNull()?.let { chapterId ->
                        _currentParentId.value = chapterId
                        viewModelScope.launch {
                            repository.getTopicsForChapter(chapterId)
                                .collect { topics ->
                                    _topics.value = topics
                                }
                        }
                    }
                }
                SyllabusLevel.CHAPTER -> {
                    _currentLevel.value = SyllabusLevel.SUBJECT
                    newParents.lastOrNull()?.let { subjectId ->
                        _currentParentId.value = subjectId
                        viewModelScope.launch {
                            repository.getChaptersForSubject(subjectId)
                                .collect { chapters ->
                                    _chapters.value = chapters
                                }
                        }
                    }
                }
                SyllabusLevel.SUBJECT -> {
                    _currentLevel.value = SyllabusLevel.PAPER
                    _currentParentId.value = null
                    viewModelScope.launch {
                        loadInitialData()
                    }
                }
                else -> { }
            }
        }
    }
    
    fun markTopicComplete(topicId: String, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateTopicCompletion(topicId, isCompleted)
        }
    }
    
    fun markSubtopicComplete(subtopicId: String, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateSubtopicCompletion(subtopicId, isCompleted)
        }
    }


}

enum class SyllabusLevel {
    PAPER,
    SUBJECT,
    CHAPTER,
    TOPIC
}
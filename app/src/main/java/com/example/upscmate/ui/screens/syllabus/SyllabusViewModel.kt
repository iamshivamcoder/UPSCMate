package com.example.upscmate.ui.screens.syllabus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.models.Chapter
import com.example.upscmate.data.models.NodeType
import com.example.upscmate.data.models.Subject
import com.example.upscmate.data.models.Subtopic
import com.example.upscmate.data.models.Topic
import com.example.upscmate.data.repository.SyllabusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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

    private val _expandedNodes = MutableStateFlow<Set<String>>(emptySet())
    val expandedNodes = _expandedNodes.asStateFlow()
    
    data class SyllabusNode(
        val id: String,
        val title: String,
        val type: NodeType,
        val hasChildren: Boolean,
        val isCompleted: Boolean = false,
        val progress: Float = 0f,
        val hasAiSuggestion: Boolean = false
    )

    private val _aiSuggestions = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val aiSuggestions: StateFlow<Map<String, Boolean>> = _aiSuggestions.asStateFlow()

    init {
        loadInitialData()
        viewModelScope.launch {
            collectAiSuggestions()
        }
    }
    
    fun toggleNodeExpansion(nodeId: String) {
        _expandedNodes.value = _expandedNodes.value.toMutableSet().apply {
            if (contains(nodeId)) remove(nodeId) else add(nodeId)
        }
    }

    fun isNodeExpanded(nodeId: String): Boolean {
        return _expandedNodes.value.contains(nodeId)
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
    
    fun navigateToStudy(nodeId: String) {
        viewModelScope.launch {
            // Implementation for navigation to study screen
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

    private suspend fun collectAiSuggestions() {
        // Implement AI suggestions collection logic
    }

    // Extension functions to convert data models to SyllabusNode
    fun Subject.toNode() = SyllabusNode(
        id = subjectId,
        title = name,
        type = NodeType.SUBJECT,
        hasChildren = true,
        progress = progress
    )

    fun Chapter.toNode() = SyllabusNode(
        id = chapterId,
        title = name,
        type = NodeType.CHAPTER,
        hasChildren = true,
        progress = progress
    )

    fun Topic.toNode() = SyllabusNode(
        id = topicId,
        title = name,
        type = NodeType.TOPIC,
        hasChildren = true, // Topics can have subtopics
        isCompleted = isCompleted,
        progress = 0f // Topics don't have progress
    )

    fun Subtopic.toNode() = SyllabusNode(
        id = subtopicId,
        title = name,
        type = NodeType.SUBTOPIC,
        hasChildren = false,
        isCompleted = isCompleted
    )
}

enum class SyllabusLevel {
    PAPER,
    SUBJECT,
    CHAPTER,
    TOPIC
}
package com.example.upscmate.ui.screens.admin

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.repository.syllabus.SubjectRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.compose.runtime.getValue

@HiltViewModel
class SyllabusEditorViewModel @Inject constructor(
    private val subjectRepository: SubjectRepository,
    private val topicRepository: TopicRepository
) : ViewModel() {

    // Subjects list
    private val _subjects = MutableStateFlow<List<SubjectEntity>>(emptyList())
    val subjects: StateFlow<List<SubjectEntity>> = _subjects.asStateFlow()
    
    // Selected subject
    private val _selectedSubject = MutableStateFlow<SubjectEntity?>(null)
    val selectedSubject: StateFlow<SubjectEntity?> = _selectedSubject.asStateFlow()
    
    // Topics for selected subject
    private val _topics = MutableStateFlow<List<TopicEntity>>(emptyList())
    val topics: StateFlow<List<TopicEntity>> = _topics.asStateFlow()
    
    // Selected topic for editing or deletion
    private val _selectedTopic = MutableStateFlow<TopicEntity?>(null)
    val selectedTopic: StateFlow<TopicEntity?> = _selectedTopic.asStateFlow()
    
    // Dialog state
    val showAddDialog = mutableStateOf(false)
    val showEditDialog = mutableStateOf(false)
    val showDeleteDialog = mutableStateOf(false)
    
    // Load all subjects
    fun loadSubjects() {
        viewModelScope.launch {
            _subjects.value = subjectRepository.getAllSubjects().first()
        }
    }
    
    // Select a subject and load its topics
    fun selectSubject(subject: SubjectEntity) {
        _selectedSubject.value = subject
        loadTopicsForSubject(subject.subjectId)
    }
    
    // Load topics for a subject
    private fun loadTopicsForSubject(subjectId: Long) {
        viewModelScope.launch {
            _topics.value = topicRepository.getTopicsBySubjectSync(subjectId)
        }
    }
    
    // Select a topic for editing or deletion
    fun selectTopic(topic: TopicEntity) {
        _selectedTopic.value = topic
    }
    
    // Dialog control functions
    fun showTopicAddDialog() {
        if (_selectedSubject.value != null) {
            showAddDialog.value = true
        }
    }
    
    fun showTopicEditDialog() {
        showEditDialog.value = true
    }
    
    fun showTopicDeleteDialog() {
        showDeleteDialog.value = true
    }
    
    fun hideAddDialog() {
        showAddDialog.value = false
    }
    
    fun hideEditDialog() {
        showEditDialog.value = false
        _selectedTopic.value = null
    }
    
    fun hideDeleteDialog() {
        showDeleteDialog.value = false
        _selectedTopic.value = null
    }
    
    // Add a new topic
    fun addTopic(name: String, description: String, importance: Int) {
        val subject = _selectedSubject.value ?: return
        
        viewModelScope.launch {
            // Generate a unique ID for the topic
            val topicId = System.currentTimeMillis()
            
            val newTopic = TopicEntity(
                id = topicId,
                subjectId = subject.subjectId,
                name = name,
                description = description,
                importance = importance.coerceIn(1, 5),
                level = 1  // Top level chapter by default
            )
            
            topicRepository.insertTopic(newTopic)
            loadTopicsForSubject(subject.subjectId)
        }
    }
    
    // Update an existing topic
    fun updateTopic(name: String, description: String, importance: Int) {
        val topic = _selectedTopic.value ?: return
        
        viewModelScope.launch {
            val updatedTopic = topic.copy(
                name = name,
                description = description,
                importance = importance.coerceIn(1, 5),
                updatedAt = System.currentTimeMillis()
            )
            
            topicRepository.updateTopic(updatedTopic)
            loadTopicsForSubject(topic.subjectId)
        }
    }
    
    // Delete a topic
    fun deleteTopic(topic: TopicEntity) {
        viewModelScope.launch {
            topicRepository.deleteTopic(topic)
            loadTopicsForSubject(topic.subjectId)
        }
    }
}
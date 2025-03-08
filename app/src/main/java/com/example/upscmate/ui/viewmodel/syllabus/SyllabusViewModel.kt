package com.example.upscmate.ui.viewmodel.syllabus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.repository.syllabus.SubjectRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import com.example.upscmate.domain.model.syllabus.Topic
import com.example.upscmate.domain.usecase.syllabus.GetInProgressTopicsUseCase
import com.example.upscmate.domain.usecase.syllabus.GetStudiedTopicsUseCase
import com.example.upscmate.domain.usecase.syllabus.GetTopicByIdUseCase
import com.example.upscmate.domain.usecase.syllabus.GetTopicsByPreparationTypeUseCase
import com.example.upscmate.domain.usecase.syllabus.GetTopicsBySubjectUseCase
import com.example.upscmate.domain.usecase.syllabus.MarkTopicAsCompletedUseCase
import com.example.upscmate.domain.usecase.syllabus.MarkTopicAsStudiedUseCase
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressParams
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject


@HiltViewModel
class SyllabusViewModel @Inject constructor(
    private val getTopicsByPreparationTypeUseCase: GetTopicsByPreparationTypeUseCase,
    private val updateTopicProgressUseCase: UpdateTopicProgressUseCase,
    private val getTopicsBySubjectUseCase: GetTopicsBySubjectUseCase,
    private val getTopicByIdUseCase: GetTopicByIdUseCase,
    private val markTopicAsStudiedUseCase: MarkTopicAsStudiedUseCase,
    private val markTopicAsCompletedUseCase: MarkTopicAsCompletedUseCase,
    private val getInProgressTopicsUseCase: GetInProgressTopicsUseCase,
    private val getStudiedTopicsUseCase: GetStudiedTopicsUseCase,
    private val topicMapper: TopicMapper,
    private val topicRepository: TopicRepository,
    private val subjectRepository: SubjectRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SyllabusUiState())
    val uiState: StateFlow<SyllabusUiState> = _uiState.asStateFlow()

    private val _topicProgressMap = MutableStateFlow<Map<Long, Float>>(emptyMap())
    val topicProgressMap = _topicProgressMap.asStateFlow()

    // Data class for Topic display
    data class TopicData(
        val id: Long,
        val title: String,
        val description: String?,
        val progress: Float,
        val subtopics: List<String>
    )

    private val fileNames = listOf(
        "history_syllabus.json",
        "geography_syllabus.json",
        "polity_syllabus.json",
        "economy_syllabus.json",
        "gs_paper1_syllabus.json"
    )

    init {
        // Removed observeTopics() call
    }

    private var hasInitializedSyllabus = false

    fun onEvent(event: SyllabusEvent) {
        when (event) {
            is SyllabusEvent.UpdateProgress -> updateTopicProgress(event.topicId, event.progress)
            is SyllabusEvent.SelectSubject -> setCurrentSubject(event.subjectId)
            SyllabusEvent.RefreshTopics -> refreshTopics()
            SyllabusEvent.ClearError -> _uiState.update { it.copy(error = null) }
            SyllabusEvent.InitializeSyllabus -> initializeSyllabus()
            is SyllabusEvent.NavigateToSubtopic -> {
                _uiState.update { it.copy(
                    currentTopicId = event.topicId,
                    currentLevel = 3
                ) }
            }
            else -> {} // Ignore other events
        }
    }

    suspend fun getTopicByName(topicName: String): com.example.upscmate.domain.model.syllabus.Topic? {
        try {
            // First try to get the most recent data directly from the repository
            android.util.Log.d("SyllabusViewModel", "Fetching topic directly from repository: $topicName")
            val entity = topicRepository.getTopicByName(topicName)
            if (entity != null) {
                val topic = topicMapper.mapToDomain(entity)
                android.util.Log.d("SyllabusViewModel", "Found topic in database: $topicName with ID ${topic.id}")
                return topic
            }

            // First, find the topic by name in our local state
            android.util.Log.d("SyllabusViewModel", "Topic not found in database, checking local state: $topicName")
            val found = uiState.value.topics.find { it.topic.name == topicName }

           // If found, properly map it to the domain model
           if (found != null) {
               // Create a domain Topic object instead of unsafe casting
                android.util.Log.d("SyllabusViewModel", "Found topic in local state: ${found.topic.name} with ID ${found.topic.id}")
               return com.example.upscmate.domain.model.syllabus.Topic(
                   id = found.topic.id,
                   subjectId = found.topic.subjectId,
                   name = found.topic.name,
                   description = found.topic.description,
                   importance = found.topic.importance,
                   status = found.topic.status,
                   prelimsProgress = found.prelimsProgress,
                   mainsProgress = found.mainsProgress,
                   lastStudiedFor = found.lastStudiedFor,
                   prelimsRevisionCount = found.topic.prelimsRevisionCount,
                   mainsRevisionCount = found.topic.mainsRevisionCount,
                   lastStudied = found.topic.lastStudied,
                   createdAt = found.topic.createdAt,
                   updatedAt = found.topic.updatedAt
               )
           }

            // Not found anywhere
            android.util.Log.d("SyllabusViewModel", "Topic not found anywhere: $topicName")
            return null
        } catch (e: Exception) {
            android.util.Log.e("SyllabusViewModel", "Error getting topic by name: ${e.message}")
            return null
        }
    }

    /**
     * Sets the current subject being viewed and refreshes the topics.
     * @param subjectId The ID of the subject to set as current
     */
    fun setCurrentSubject(subjectId: Long) {
        // Check if this is the same subject and we already have topics for it
        if (_uiState.value.subjectId == subjectId &&
            _uiState.value.topics.isNotEmpty() &&
            _uiState.value.topics.first().topic.subjectId == subjectId) {
            android.util.Log.d("SyllabusViewModel", "Subject $subjectId already selected with topics loaded, skipping")
            return
        }

        // Special handling for History (ID 1) to improve performance
        val isHistory = subjectId == 1L

        // Clear existing topics when selecting a new subject
        _uiState.update {
            it.copy(
                subjectId = subjectId,
                isLoading = true,
                topics = emptyList() // Clear the topic list when changing subjects
            )
        }

        viewModelScope.launch {
            try {
                // First load the subject entity
                android.util.Log.d("SyllabusViewModel", "Loading subject with ID: $subjectId")
                val subject = subjectRepository.getSubjectById(subjectId)

                if (subject != null) {
                    android.util.Log.d("SyllabusViewModel", "Subject loaded: ${subject.name} with ${subject.totalTopics} topics")
                    _uiState.update { it.copy(subject = subject) }

                    // Performance optimization - use different dispatchers based on subject size
                    // History has more data, so use a different dispatcher configuration
                    val dispatcher = if (isHistory) {
                        // Use a more optimized dispatcher configuration for History
                        kotlinx.coroutines.Dispatchers.IO.limitedParallelism(1)
                    } else {
                        kotlinx.coroutines.Dispatchers.IO
                    }

                    // Set a smaller initial UI update for History to avoid lag
                    if (isHistory) {
                        _uiState.update { 
                            it.copy(
                                message = "Loading History data...",
                                isLoading = true
                            )
                        }
                    }

                    // Load topics directly for this specific subject
                    val topicsForSubject = getTopicsBySubjectUseCase(subjectId)
                        .flowOn(dispatcher)
                        .catch { e ->
                            android.util.Log.e("SyllabusViewModel", "Error getting topics: ${e.message}", e)
                            _uiState.update {
                                it.copy(error = e.message, isLoading = false)
                            }
                        }
                        .first()

                    android.util.Log.d("SyllabusViewModel", "Fetched ${topicsForSubject.size} topics for subject $subjectId")

                    // Process topics and update UI state directly
                    val processedTopics = kotlinx.coroutines.withContext(dispatcher) {
                        // For History, batch process to avoid UI lag
                        if (isHistory) {
                            android.util.Log.d("SyllabusViewModel", "Using optimized processing for History")
                        }

                        topicsForSubject
                            .filter { it.subjectId == subjectId } // Double-check filter
                            .map { domainTopic ->
                                val topicEntity = topicRepository.getTopicById(domainTopic.id)
                                val syllabusTopicData = topicEntity?.let {
                                    topicMapper.mapToDomain(it)
                                } ?: Topic(
                                    id = domainTopic.id,
                                    subjectId = domainTopic.subjectId,
                                    name = domainTopic.name,
                                    description = domainTopic.description,
                                    importance = domainTopic.importance,
                                    status = domainTopic.status,
                                    prelimsProgress = domainTopic.prelimsProgress,
                                    mainsProgress = domainTopic.mainsProgress,
                                    lastStudiedFor = domainTopic.lastStudiedFor,
                                    prelimsRevisionCount = domainTopic.prelimsRevisionCount,
                                    mainsRevisionCount = domainTopic.mainsRevisionCount,
                                    lastStudied = null,
                                    createdAt = Date(),
                                    updatedAt = Date()
                                )
                                TopicWithProgress(
                                    topic = syllabusTopicData,
                                    prelimsProgress = domainTopic.prelimsProgress,
                                    mainsProgress = domainTopic.mainsProgress,
                                    lastStudiedFor = domainTopic.lastStudiedFor,
                                    revisionsDue = false
                                )
                            }
                    }

                    _uiState.update {
                        it.copy(
                            topics = processedTopics,
                            isLoading = false
                        )
                    }

                    android.util.Log.d("SyllabusViewModel", "UI state updated with ${processedTopics.size} topics for subject $subjectId")
                } else {
                    android.util.Log.e("SyllabusViewModel", "Subject with ID $subjectId not found")
                    _uiState.update {
                        it.copy(
                            error = "Subject with ID $subjectId not found",
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("SyllabusViewModel", "Error loading subject: ${e.message}", e)
                _uiState.update {
                    it.copy(
                        error = "Error loading subject: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun updateTopicProgressByName(topicName: String, progress: Float) {
        viewModelScope.launch {
            try {
                // Find the topic by name
                val topic = getTopicByName(topicName)
                if (topic != null) {
                    // Update the progress using the existing method
                    updateTopicProgress(
                        topicId = topic.id,
                        progress = progress
                    )
                    
                    // Directly update the progress map as well to ensure UI consistency
                    _topicProgressMap.update { currentMap ->
                        currentMap.toMutableMap().apply {
                            put(topic.id, progress)
                        }
                    }
                    
                    // Log for debugging
                    android.util.Log.d("SyllabusViewModel", "Directly updated progress map for topic ${topic.id} with progress $progress")
                } else {
                    android.util.Log.e("SyllabusViewModel", "Topic not found: $topicName")
                    _uiState.update {
                        it.copy(error = "Topic not found: $topicName")
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("SyllabusViewModel", "Error updating topic progress: ${e.message}", e)
                _uiState.update {
                    it.copy(error = e.message)
                }
            }
        }
    }

    // Direct method for updating topic progress from UI
    fun updateTopicProgress(topicId: Long, progress: Float) {
        viewModelScope.launch {
            try {
                val found = _uiState.value.topics.find { it.topic.id == topicId }
                if (found == null) {
                    android.util.Log.e("SyllabusViewModel", "Topic not found with ID: $topicId")
                    return@launch
                }
                
                // Get the current preparation type from UI state
                val currentPrepType = _uiState.value.selectedType
                
                updateProgress(
                    topicId = topicId,
                    preparationType = currentPrepType,
                    progress = progress
                )
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = e.message ?: "Error updating topic progress")
                }
            }
        }
    }

    private fun markTopicAsStudied(topicId: Long) {
        // Removed
    }

    private fun markTopicAsCompleted(topicId: Long) {
        // Removed
    }

    private fun updateProgress(topicId: Long, preparationType: PreparationType, progress: Float) {
        viewModelScope.launch {
            try {
                val params = UpdateTopicProgressParams(
                    topicId = topicId,
                    preparationType = preparationType,
                    progress = progress
                )
                updateTopicProgressUseCase(params)
                _topicProgressMap.update { currentMap ->
                    currentMap.toMutableMap().apply {
                        put(topicId, progress)
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = e.message)
                }
            }
        }
    }

    private fun refreshTopics() {
        // Only update loading state if we're not already loading
        // This prevents multiple loading indicators and multiple state changes
        if (!_uiState.value.isLoading) {
            _uiState.update { it.copy(isLoading = true, error = null) }
        }

        val subjectId = _uiState.value.subjectId
        if (subjectId != null) {
            android.util.Log.d("SyllabusViewModel", "Refreshing topics for subject ID: $subjectId")
            viewModelScope.launch {
                try {
                    // Use a single collection to avoid multiple state updates
                    val topics = getTopicsBySubjectUseCase(subjectId)
                        .flowOn(kotlinx.coroutines.Dispatchers.IO)
                        .catch { e ->
                            android.util.Log.e("SyllabusViewModel", "Error getting topics: ${e.message}", e)
                            _uiState.update {
                                it.copy(
                                    error = e.message,
                                    isLoading = false
                                )
                            }
                        }
                        .first() // Get just the first emission to prevent continuous updates

                    android.util.Log.d("SyllabusViewModel", "Collected ${topics.size} topics for subject $subjectId")

                    // Process data in IO dispatcher to avoid blocking the main thread
                    val processedTopics = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        topics
                            .filter { it.subjectId == subjectId } // Ensure we only include topics for the selected subject
                            .map { domainTopic ->
                                val topicEntity = topicRepository.getTopicById(domainTopic.id)
                                val syllabusTopicData = topicEntity?.let {
                                    topicMapper.mapToDomain(it)
                                } ?: Topic(
                                    id = domainTopic.id,
                                    subjectId = domainTopic.subjectId,
                                    name = domainTopic.name,
                                    description = domainTopic.description,
                                    importance = domainTopic.importance,
                                    status = domainTopic.status,
                                    prelimsProgress = domainTopic.prelimsProgress,
                                    mainsProgress = domainTopic.mainsProgress,
                                    lastStudiedFor = domainTopic.lastStudiedFor,
                                    prelimsRevisionCount = domainTopic.prelimsRevisionCount,
                                    mainsRevisionCount = domainTopic.mainsRevisionCount,
                                    lastStudied = null,
                                    createdAt = Date(),
                                    updatedAt = Date()
                                )
                                TopicWithProgress(
                                    topic = syllabusTopicData,
                                    prelimsProgress = domainTopic.prelimsProgress,
                                    mainsProgress = domainTopic.mainsProgress,
                                    lastStudiedFor = domainTopic.lastStudiedFor,
                                    revisionsDue = false
                                )
                            }
                    }

                    // Do a single update to the UI state with processed data - replace ALL topics
                    _uiState.update { state ->
                        state.copy(
                            topics = processedTopics, // Replace all topics with just those for this subject
                            isLoading = false
                        )
                    }

                    android.util.Log.d("SyllabusViewModel", "UI state updated with ${processedTopics.size} topics for subject $subjectId")
                } catch (e: Exception) {
                    android.util.Log.e("SyllabusViewModel", "Exception in refreshTopics: ${e.message}", e)
                    _uiState.update {
                        it.copy(
                            error = "Error loading topics: ${e.message}",
                            isLoading = false
                        )
                    }
                }
            }
        } else {
            android.util.Log.e("SyllabusViewModel", "Cannot refresh topics: subjectId is null")
            _uiState.update { it.copy(isLoading = false, error = "No subject selected") }
        }
    }

    private fun initializeSyllabus() {
        android.util.Log.d(TAG, "⭐ Starting syllabus initialization")
        viewModelScope.launch {
            try {
                val startTime = System.currentTimeMillis()
                _uiState.update { it.copy(isLoading = true, error = null, message = null) }
                
                // Avoid duplicate initialization within the same session
                if (hasInitializedSyllabus) {
                    android.util.Log.d(TAG, "Syllabus already initialized in this session, skipping")
                    _uiState.update { it.copy(isLoading = false, message = "Syllabus already loaded") }
                    return@launch
                }

                // Check for existing subjects first - only load from JSON if database is empty
                val existingSubjects = subjectRepository.getAllSubjects().first()
                
                if (existingSubjects.isNotEmpty()) {
                    android.util.Log.d(TAG, "✅ Found ${existingSubjects.size} existing subjects in database")
                    
                    // Load topics for existing subjects without touching JSON
                    loadTopicsForExistingSubjects(existingSubjects)
                    hasInitializedSyllabus = true
                    
                    val endTime = System.currentTimeMillis()
                    android.util.Log.d(TAG, "⚡ Used existing database data in ${endTime - startTime}ms")
                    return@launch
                }
                
                // Database is empty, load from JSON files
                android.util.Log.d(TAG, "📚 Database is empty, loading from JSON files")
                var totalLoaded = 0
                
                // Try to load from each JSON file
                for (fileName in fileNames) {
                    try {
                        android.util.Log.d(TAG, "📖 Loading $fileName")
                        val count = subjectRepository.loadSyllabusFromJson(fileName)
                        android.util.Log.d(TAG, "✅ Loaded $count subjects from $fileName")
                        totalLoaded += count
                    } catch (e: Exception) {
                        android.util.Log.e(TAG, "❌ Error loading $fileName: ${e.message}")
                    }
                }

                // Check if JSON loading was successful
                val loadedSubjects = subjectRepository.getAllSubjects().first()
                
                if (loadedSubjects.isEmpty()) {
                    // Last resort: use the basic fallback method if JSON failed completely
                    android.util.Log.d(TAG, "⚠️ JSON loading failed, using basic fallback method")
                    val populated = subjectRepository.populateUPSCSyllabus()
                    android.util.Log.d(TAG, "📊 Populated $populated basic subjects")
                    
                    val fallbackSubjects = subjectRepository.getAllSubjects().first()
                    if (fallbackSubjects.isEmpty()) {
                        throw Exception("Failed to load any subjects after all attempts")
                    }
                    
                    loadTopicsForExistingSubjects(fallbackSubjects)
                } else {
                    loadTopicsForExistingSubjects(loadedSubjects)
                }
                
                hasInitializedSyllabus = true
                val endTime = System.currentTimeMillis()
                _uiState.update { it.copy(message = "Syllabus loaded successfully") }
                android.util.Log.d(TAG, "⚡ Initialization completed in ${endTime - startTime}ms")

            } catch (e: Exception) {
                android.util.Log.e(TAG, "❌ Error initializing syllabus: ${e.message}")
                _uiState.update {
                    it.copy(
                        error = "Failed to load syllabus: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }

    /**
     * Helper function to load all topics for a list of subjects
     */
    private suspend fun loadTopicsForExistingSubjects(subjects: List<SubjectEntity>) {
        var allTopics = mutableListOf<TopicWithProgress>()
        
        for (subject in subjects) {
            android.util.Log.d(TAG, "Loading subject with ID: ${subject.subjectId}")
            val subjectEntity = subjectRepository.getSubjectById(subject.subjectId)

            if (subjectEntity != null) {
                android.util.Log.d(TAG, "Subject loaded: ${subjectEntity.name} with ${subjectEntity.totalTopics} topics")
                
                try {
                    // Load topics for this specific subject
                    val topicsForSubject = getTopicsBySubjectUseCase(subject.subjectId)
                        .flowOn(kotlinx.coroutines.Dispatchers.IO)
                        .catch { e ->
                            android.util.Log.e(TAG, "Error getting topics: ${e.message}", e)
                        }
                        .first()

                    android.util.Log.d(TAG, "Fetched ${topicsForSubject.size} topics for subject ${subject.subjectId}")

                    // Process topics and update UI state directly
                    val processedTopics = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        topicsForSubject
                            .filter { it.subjectId == subject.subjectId }
                            .map { domainTopic ->
                                val topicEntity = topicRepository.getTopicById(domainTopic.id)
                                val syllabusTopicData = topicEntity?.let {
                                    topicMapper.mapToDomain(it)
                                } ?: Topic(
                                    id = domainTopic.id,
                                    subjectId = domainTopic.subjectId,
                                    name = domainTopic.name,
                                    description = domainTopic.description,
                                    importance = domainTopic.importance,
                                    status = domainTopic.status,
                                    prelimsProgress = domainTopic.prelimsProgress,
                                    mainsProgress = domainTopic.mainsProgress,
                                    lastStudiedFor = domainTopic.lastStudiedFor,
                                    prelimsRevisionCount = domainTopic.prelimsRevisionCount,
                                    mainsRevisionCount = domainTopic.mainsRevisionCount,
                                    lastStudied = null,
                                    createdAt = Date(),
                                    updatedAt = Date()
                                )
                                TopicWithProgress(
                                    topic = syllabusTopicData,
                                    prelimsProgress = domainTopic.prelimsProgress,
                                    mainsProgress = domainTopic.mainsProgress,
                                    lastStudiedFor = domainTopic.lastStudiedFor,
                                    revisionsDue = false
                                )
                            }
                    }
                    
                    allTopics.addAll(processedTopics)
                } catch (e: Exception) {
                    android.util.Log.e(TAG, "Error processing subject ${subject.subjectId}: ${e.message}")
                }
            } else {
                android.util.Log.e(TAG, "Subject with ID ${subject.subjectId} not found")
            }
        }
        
        _uiState.update {
            it.copy(
                topics = allTopics,
                message = "Syllabus loaded successfully",
                isLoading = false
            )
        }
        
        android.util.Log.d(TAG, "UI state updated with ${allTopics.size} topics across ${subjects.size} subjects")
    }

    companion object {
        private const val TAG = "SyllabusViewModel"
    }
}
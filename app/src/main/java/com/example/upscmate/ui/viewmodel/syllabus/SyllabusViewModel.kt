package com.example.upscmate.ui.viewmodel.syllabus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.repository.syllabus.SyllabusRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import com.example.upscmate.domain.model.syllabus.Topic
import com.example.upscmate.domain.usecase.syllabus.GetInProgressTopicsUseCase
import com.example.upscmate.domain.usecase.syllabus.GetStudiedTopicsUseCase
import com.example.upscmate.domain.usecase.syllabus.GetTopicByIdUseCase
import com.example.upscmate.domain.usecase.syllabus.GetTopicsByPreparationTypeParams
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
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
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
    private val syllabusRepository: SyllabusRepository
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

    init {
        observeTopics()
    }

    fun onEvent(event: SyllabusEvent) {
        when (event) {
            is SyllabusEvent.UpdateProgress -> updateProgress(
                topicId = event.topicId,
                preparationType = event.preparationType,
                progress = event.progress
            )
            is SyllabusEvent.SelectPreparationType -> {
                _uiState.update { it.copy(selectedType = event.type) }
                refreshTopics()
            }
            is SyllabusEvent.SelectSubject -> {
                _uiState.update { it.copy(subjectId = event.subjectId) }
                refreshTopics()
            }
            SyllabusEvent.RefreshTopics -> refreshTopics()
            SyllabusEvent.ClearError -> _uiState.update { it.copy(error = null) }
            SyllabusEvent.InitializeSyllabus -> initializeSyllabus()
            is SyllabusEvent.MarkTopicStudied -> markTopicAsStudied(event.topicId)
            is SyllabusEvent.MarkTopicCompleted -> markTopicAsCompleted(event.topicId)
        }
    }

    suspend fun getTopicByName(topicName: String): com.example.upscmate.domain.model.syllabus.Topic? {
        try {
            // First, find the topic by name in our local state
            val found = uiState.value.topics.find { it.topic.name == topicName }
            
            // If found, return it directly
            if (found != null) {
                return found.topic as? com.example.upscmate.domain.model.syllabus.Topic
            }
            
            // If not found in our state, try to fetch it from the repository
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
        
        _uiState.update { it.copy(subjectId = subjectId, isLoading = true) }
        
        viewModelScope.launch {
            try {
                // First load the subject entity
                android.util.Log.d("SyllabusViewModel", "Loading subject with ID: $subjectId")
                val subject = syllabusRepository.getSubjectById(subjectId)
                
                if (subject != null) {
                    android.util.Log.d("SyllabusViewModel", "Subject loaded: ${subject.name} with ${subject.totalTopics} topics")
                    _uiState.update { it.copy(subject = subject) }
                } else {
                    android.util.Log.e("SyllabusViewModel", "Subject with ID $subjectId not found")
                    _uiState.update { 
                        it.copy(
                            error = "Subject with ID $subjectId not found",
                            isLoading = false
                        )
                    }
                }
                
                // Then refresh topics for this subject
                refreshTopics()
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
                val topic = getTopicByName(topicName) as? com.example.upscmate.domain.model.syllabus.Topic
                if (topic != null) {
                    // Update the progress using the existing method
                    updateProgress(
                        topicId = topic.id,
                        preparationType = PreparationType.BOTH,
                        progress = progress
                    )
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
                updateProgress(
                    topicId = topicId,
                    preparationType = PreparationType.BOTH, 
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
        viewModelScope.launch {
            try {
                markTopicAsStudiedUseCase(topicId)
                refreshTopics()
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        error = e.message ?: "Failed to initialize syllabus",
                        isLoading = false
                    )
                }
                android.util.Log.e("SyllabusViewModel", "Error initializing syllabus", e)
            }
        }
    }
    
    private fun markTopicAsCompleted(topicId: Long) {
        viewModelScope.launch {
            try {
                markTopicAsCompletedUseCase(topicId)
                refreshTopics()
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(error = e.message)
                }
            }
        }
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
                        topics.map { domainTopic -> 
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
                    
                    // Do a single update to the UI state with processed data
                    _uiState.update { state ->
                        state.copy(
                            topics = processedTopics,
                            isLoading = false
                        )
                    }
                    
                    android.util.Log.d("SyllabusViewModel", "UI state updated with ${processedTopics.size} topics")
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

    private fun observeTopics() {
        viewModelScope.launch {
            _uiState
                .map { it.subjectId }
                .filterNotNull()
                .distinctUntilChanged() // Only react to actual changes in subjectId
                .debounce(300) // Add debounce to prevent rapid changes
                .collectLatest { subjectId ->
                    android.util.Log.d("SyllabusViewModel", "observeTopics: collecting for subject $subjectId")
                    val params = GetTopicsByPreparationTypeParams(
                        subjectId = subjectId,
                        preparationType = _uiState.value.selectedType
                    )
                    
                    getTopicsByPreparationTypeUseCase(params)
                        .flowOn(kotlinx.coroutines.Dispatchers.IO)
                        .catch { e ->
                            android.util.Log.e("SyllabusViewModel", "Error observing topics: ${e.message}", e)
                            _uiState.update { 
                                it.copy(
                                    error = "Error loading topics: ${e.message}",
                                    isLoading = false
                                )
                            }
                        }
                        .debounce(200) // Collect less frequently to avoid UI flickering
                        .collectLatest { topics ->
                            android.util.Log.d("SyllabusViewModel", "observeTopics: received ${topics.size} topics")
                            
                            // Skip processing if topics haven't changed
                            if (topics.size == _uiState.value.topics.size && !_uiState.value.isLoading) {
                                return@collectLatest
                            }
                            
                            // Process data in IO dispatcher
                            val processedTopics = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                topics.map { domainTopic -> 
                                    // Use the factory method from TopicWithProgress for better consistency
                                    TopicWithProgress.fromDomainTopic(domainTopic)
                                }
                            }
                            
                            // Update UI state with processed data - single atomic update
                            _uiState.update { state ->
                                state.copy(
                                    topics = processedTopics,
                                    isLoading = false
                                )
                            }
                        }
                }
        }
    }
    
    private suspend fun createHistoryTopics(subjectId: Long) {
        val historyTopics = listOf(
           TopicEntity(
               subjectId = subjectId,
               name = "Ancient Indian History",
               description = "Indus Valley Civilization, Vedic Period, Mauryan Empire",
               importance = 3,
               status = TopicStatus.NOT_STARTED,
               prelimsProgress = 0f,
               mainsProgress = 0f,
               prelimsRevisionCount = 0,
               mainsRevisionCount = 0,
               lastStudiedFor = null,
               lastStudied = null
           ),
           TopicEntity(
               subjectId = subjectId,
               name = "Medieval Indian History",
               description = "Delhi Sultanate, Mughal Empire, Vijayanagara Empire",
               importance = 3,
               status = TopicStatus.NOT_STARTED,
               prelimsProgress = 0f,
               mainsProgress = 0f,
               prelimsRevisionCount = 0,
               mainsRevisionCount = 0,
               lastStudiedFor = null,
               lastStudied = null
           ),
           TopicEntity(
               subjectId = subjectId,
               name = "Modern Indian History",
               description = "British rule, Freedom Struggle, Post-Independence India",
               importance = 3,
               status = TopicStatus.NOT_STARTED,
               prelimsProgress = 0f,
               mainsProgress = 0f,
               prelimsRevisionCount = 0,
               mainsRevisionCount = 0,
               lastStudiedFor = null,
               lastStudied = null
           )
       )
       
       // Add topics to database
       historyTopics.forEach { topic -> 
          try {
              topicRepository.insertTopic(topic)
          } catch (e: Exception) {
              // Log error but continue
              android.util.Log.e("SyllabusViewModel", "Failed to add topic: ${e.message}")
          }
       }
    }
    
    private suspend fun createGeographyTopics(subjectId: Long) {
        // TODO: Implement geography topics creation
    }
    
    private suspend fun createPolityTopics(subjectId: Long) {
        // TODO: Implement polity topics creation
    }
    
    private suspend fun createEconomyTopics(subjectId: Long) {
        // TODO: Implement economy topics creation
    }
    
    private suspend fun createEnvironmentTopics(subjectId: Long) {
        // TODO: Implement environment topics creation
    }
    
    private suspend fun createScienceTechTopics(subjectId: Long) {
        // TODO: Implement science and tech topics creation
    }
    
    private suspend fun createUPSCSyllabus() {
        // Create main subjects
        val subjects = listOf(
            SubjectEntity(
                subjectId = 1L,
                name = "History",
                description = "Indian History from Ancient to Modern times",
                iconUrl = null,
                totalTopics = 0,  // Will update after adding topics
                completedTopics = 0,
                orderIndex = 1
            ),
            SubjectEntity(
                subjectId = 2L,
                name = "Geography",
                description = "Indian and World Geography - Physical, Social, Economic",
                iconUrl = null,
                totalTopics = 0,
                completedTopics = 0,
                orderIndex = 2
            ),
            SubjectEntity(
                subjectId = 3L,
                name = "Polity",
                description = "Indian Polity and Governance - Constitution, Political System",
                iconUrl = null,
                totalTopics = 0,
                completedTopics = 0,
                orderIndex = 3
            ),
            SubjectEntity(
                subjectId = 4L,
                name = "Economy",
                description = "Economic and Social Development - Sustainable Development, Poverty, Inclusion, Demographics",
                iconUrl = null,
                totalTopics = 0,
                completedTopics = 0,
                orderIndex = 4
            ),
            SubjectEntity(
                subjectId = 5L,
                name = "Environment",
                description = "General issues on Environmental Ecology, Bio-diversity and Climate Change",
                iconUrl = null,
                totalTopics = 0,
                completedTopics = 0,
                orderIndex = 5
            ),
            SubjectEntity(
                subjectId = 6L,
                name = "Science & Technology",
                description = "General Science and Technology developments and their applications and effects in everyday life",
                iconUrl = null,
                totalTopics = 0,
                completedTopics = 0,
                orderIndex = 6
            )
        )
        
        // Insert all subjects
        subjects.forEach { subject ->
            // Add subject to database
        }
        
        // Create topics for each subject
        subjects.forEach { subject ->
            when (subject.name) {
                "History" -> createHistoryTopics(subject.subjectId)
                "Geography" -> createGeographyTopics(subject.subjectId)
                "Polity" -> createPolityTopics(subject.subjectId)
                "Economy" -> createEconomyTopics(subject.subjectId)
                "Environment" -> createEnvironmentTopics(subject.subjectId)
                "Science & Technology" -> createScienceTechTopics(subject.subjectId)
                else -> {}
            }
        }
    }
    
    // Existing methods for creating topics for each subject
    // ...
    
    private fun convertToSyllabusTopic(domainTopic: com.example.upscmate.domain.model.Topic): Topic {
        return Topic(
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
    }

    private fun initializeSyllabus() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null, message = null) }
                
                syllabusRepository.populateUPSCSyllabus()
                syllabusRepository.populateMainsSyllabus()
                syllabusRepository.populateOptionalSyllabus()

                val allSubjects = syllabusRepository.getAllSubjects().first()
                
                val allTopics = mutableListOf<TopicWithProgress>()
                for (subject in allSubjects) {
                    val topics = getTopicsBySubjectUseCase(subject.subjectId).first()
                    val processed = topics.map { topic ->
                        TopicWithProgress(
                            topic = topicMapper.mapToDomain(topicRepository.getTopicById(topic.id)!!),
                            prelimsProgress = topic.prelimsProgress,
                            mainsProgress = topic.mainsProgress,
                            lastStudiedFor = topic.lastStudiedFor,
                            revisionsDue = false
                        )
                    }
                    allTopics.addAll(processed)
                    android.util.Log.d("SyllabusViewModel", "Loaded ${processed.size} topics for ${subject.name}")
                }

                _uiState.update { currentState ->
                    currentState.copy(
                        topics = allTopics,
                        subject = allSubjects.firstOrNull(),
                        subjectId = allSubjects.firstOrNull()?.subjectId,
                        selectedType = PreparationType.BOTH,
                        isLoading = false,
                        message = "Loaded ${allTopics.size} topics across ${allSubjects.size} subjects"
                    )
                }
                
                // Clear success message after delay, but keep other state intact
                kotlinx.coroutines.delay(3000)
                _uiState.update { currentState -> 
                    currentState.copy(message = null)
                }
                
            } catch (e: Exception) {
                android.util.Log.e("SyllabusViewModel", "Error initializing syllabus", e)
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = "Failed to initialize syllabus: ${e.message ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    companion object {
        private const val TAG = "SyllabusViewModel"
    }
}
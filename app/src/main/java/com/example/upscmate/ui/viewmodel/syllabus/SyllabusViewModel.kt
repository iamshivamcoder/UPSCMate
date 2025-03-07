package com.example.upscmate.ui.viewmodel.syllabus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.entity.syllabus.PreparationType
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
            // First, find the topic by name in our local state
            val found = uiState.value.topics.find { it.topic.name == topicName }

            // If found, properly map it to the domain model
            if (found != null) {
                // Create a domain Topic object instead of unsafe casting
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

            // If not found in our state, try to fetch it from the repository
            val entity = topicRepository.getTopicByName(topicName)
            return entity?.let { topicMapper.mapToDomain(it) }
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

                    // Load topics directly for this specific subject
                    val topicsForSubject = getTopicsBySubjectUseCase(subjectId)
                        .flowOn(kotlinx.coroutines.Dispatchers.IO)
                        .catch { e ->
                            android.util.Log.e("SyllabusViewModel", "Error getting topics: ${e.message}", e)
                            _uiState.update {
                                it.copy(error = e.message, isLoading = false)
                            }
                        }
                        .first()

                    android.util.Log.d("SyllabusViewModel", "Fetched ${topicsForSubject.size} topics for subject $subjectId")

                    // Process topics and update UI state directly
                    val processedTopics = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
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
                val topic = getTopicByName(topicName) as? com.example.upscmate.domain.model.syllabus.Topic
                if (topic != null) {
                    // Update the progress using the existing method
                    updateTopicProgress(
                        topicId = topic.id,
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

    private fun observeTopics() {
        // Removed
    }

    private fun initializeSyllabus() {
        android.util.Log.d(TAG, "⭐ Starting syllabus initialization")
        viewModelScope.launch {
            try {
                val startTime = System.currentTimeMillis()
                _uiState.update { it.copy(isLoading = true, error = null, message = null) }
                android.util.Log.d(TAG, "🔄 Loading state updated: loading=true")

                // Clear existing data first
                try {
                    topicRepository.deleteAllTopics()
                    subjectRepository.deleteAllSubjects()
                    android.util.Log.d(TAG, "🗑️ Cleared existing syllabus data")
                } catch (e: Exception) {
                    android.util.Log.e(TAG, "❌ Error clearing existing data: ${e.message}")
                }

                // Check for existing subjects
                val existingSubjects = subjectRepository.getAllSubjects().first()
                if (existingSubjects.isNotEmpty()) {
                    android.util.Log.d(TAG, "✅ Found ${existingSubjects.size} existing subjects")
                    // Load all topics for all subjects
                    var allTopics = mutableListOf<TopicWithProgress>()
                    for (subject in existingSubjects) {
                        android.util.Log.d("SyllabusViewModel", "Loading subject with ID: ${subject.subjectId}")
                        val subjectEntity = subjectRepository.getSubjectById(subject.subjectId)

                        if (subjectEntity != null) {
                            android.util.Log.d("SyllabusViewModel", "Subject loaded: ${subjectEntity.name} with ${subjectEntity.totalTopics} topics")
                            // Load topics directly for this specific subject
                            val topicsForSubject = getTopicsBySubjectUseCase(subject.subjectId)
                                .flowOn(kotlinx.coroutines.Dispatchers.IO)
                                .catch { e ->
                                    android.util.Log.e("SyllabusViewModel", "Error getting topics: ${e.message}", e)
                                    _uiState.update {
                                        it.copy(error = e.message, isLoading = false)
                                    }
                                }
                                .first()

                            android.util.Log.d("SyllabusViewModel", "Fetched ${topicsForSubject.size} topics for subject ${subject.subjectId}")

                            // Process topics and update UI state directly
                            val processedTopics = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                topicsForSubject
                                    .filter { it.subjectId == subject.subjectId } // Double-check filter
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
                        } else {
                            android.util.Log.e("SyllabusViewModel", "Subject with ID ${subject.subjectId} not found")
                            _uiState.update {
                                it.copy(
                                    error = "Subject with ID ${subject.subjectId} not found",
                                    isLoading = false
                                )
                            }
                        }
                    }
                    _uiState.update {
                        it.copy(
                            topics = allTopics,
                            isLoading = false
                        )
                    }
                    android.util.Log.d("SyllabusViewModel", "UI state updated with ${allTopics.size} topics for all subjects")
                } else {
                    android.util.Log.d(TAG, "📚 No subjects found, loading from JSON files")

                // Verify subjects were loaded - use populateUPSCSyllabus as a fallback
                var newSubjects = subjectRepository.getAllSubjects().first()

                    var totalLoaded = 0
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

                android.util.Log.d(TAG, "📊 Total subjects now available: ${newSubjects.size}")

                    // If no subjects were loaded through JSON but topics were created,
                    // use populateUPSCSyllabus to create the basic subject entries
                    if (newSubjects.isEmpty()) {
                        android.util.Log.d(TAG, "⚠️ No subjects loaded from JSON, trying fallback method")
                        val populated = subjectRepository.populateUPSCSyllabus()
                        android.util.Log.d(TAG, "📊 Populated $populated basic subjects")
                        newSubjects = subjectRepository.getAllSubjects().first()
                    }

                    android.util.Log.d(TAG, "📊 Total subjects now available: ${newSubjects.size}")

                    if (newSubjects.isEmpty()) {
                        throw Exception("Failed to load any subjects")
                    }

                    // Load topics for all subjects
                    var allTopics = mutableListOf<TopicWithProgress>()
                    for (subject in newSubjects) {
                        android.util.Log.d("SyllabusViewModel", "Loading subject with ID: ${subject.subjectId}")
                        val subjectEntity = subjectRepository.getSubjectById(subject.subjectId)

                        if (subjectEntity != null) {
                            android.util.Log.d("SyllabusViewModel", "Subject loaded: ${subjectEntity.name} with ${subjectEntity.totalTopics} topics")
                            // Load topics directly for this specific subject
                            val topicsForSubject = getTopicsBySubjectUseCase(subject.subjectId)
                                .flowOn(kotlinx.coroutines.Dispatchers.IO)
                                .catch { e ->
                                    android.util.Log.e("SyllabusViewModel", "Error getting topics: ${e.message}", e)
                                    _uiState.update {
                                        it.copy(error = e.message, isLoading = false)
                                    }
                                }
                                .first()

                            android.util.Log.d("SyllabusViewModel", "Fetched ${topicsForSubject.size} topics for subject ${subject.subjectId}")

                            // Process topics and update UI state directly
                            val processedTopics = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                topicsForSubject
                                    .filter { it.subjectId == subject.subjectId } // Double-check filter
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
                        } else {
                            android.util.Log.e("SyllabusViewModel", "Subject with ID ${subject.subjectId} not found")
                            _uiState.update {
                                it.copy(
                                    error = "Subject with ID ${subject.subjectId} not found",
                                    isLoading = false
                                )
                            }
                        }
                    }
                    _uiState.update {
                        it.copy(
                            topics = allTopics,
                            isLoading = false
                        )
                    }
                    android.util.Log.d("SyllabusViewModel", "UI state updated with ${allTopics.size} topics for all subjects")
                }
                _uiState.update { it.copy(
                    message = "Syllabus loaded successfully",
                    isLoading = false
                ) }

                val endTime = System.currentTimeMillis()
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

    companion object {
        private const val TAG = "SyllabusViewModel"
    }
}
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.Date
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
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

    // Cache to avoid redundant topic lookups
    private val topicCache = ConcurrentHashMap<String, Topic>()
    
    // Debounce refresh operations
    private var refreshJob: Job? = null
    private var lastRefreshTime = 0L
    private val REFRESH_DEBOUNCE_MS = 500L

    // Helper function to create a Topic from a domainTopic with optional topicEntity
    private fun createTopicFromDomain(
        domainTopic: com.example.upscmate.domain.model.syllabus.Topic,
        topicEntity: com.example.upscmate.data.database.entity.syllabus.TopicEntity? = null
    ): Topic {
        return topicEntity?.let {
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
    }

    // Helper function to create TopicWithProgress from a domain topic
    private suspend fun createTopicWithProgress(domainTopic: com.example.upscmate.domain.model.syllabus.Topic): TopicWithProgress {
        val topicEntity = topicRepository.getTopicById(domainTopic.id)
        val syllabusTopicData = createTopicFromDomain(domainTopic, topicEntity)

        return TopicWithProgress(
            topic = syllabusTopicData,
            prelimsProgress = domainTopic.prelimsProgress,
            mainsProgress = domainTopic.mainsProgress,
            lastStudiedFor = domainTopic.lastStudiedFor,
            revisionsDue = false
        )
    }

    // Data class for Topic display
    data class TopicData(
        val id: Long,
        val title: String,
        val description: String?,
        val progress: Float,
        val subtopics: List<String>
    )

    private val fileNames = listOf(
        "preliminary/history_syllabus.json",
        "preliminary/geography_syllabus.json",
        "preliminary/polity_syllabus.json",
        "preliminary/economy_syllabus.json",
        "preliminary/environment_syllabus.json",
        "preliminary/science_tech_syllabus.json",
        "mains/gs_paper1_syllabus.json",
        "mains/gs_paper2_syllabus.json",
        "mains/gs_paper3_syllabus.json",
        "mains/gs_paper4_syllabus.json",
        "mains/essay_syllabus.json",
        "governance_syllabus.json", // Added governance syllabus
        "optionals/optional_subjects_syllabus.json",
        "optionals/psychology_paper1_syllabus.json",
        "preliminary/csat_syllabus.json",
        "preliminary/prelims_gs_syllabus.json"
    )

    init {
        // Removed observeTopics() call
    }

    private var hasInitializedSyllabus = false

    fun onEvent(event: SyllabusEvent) {
        when (event) {
            is SyllabusEvent.UpdateProgress -> updateTopicProgress(event.topicId, event.progress)
            is SyllabusEvent.SelectSubject -> setCurrentSubject(event.subjectId)
            SyllabusEvent.RefreshTopics -> debouncedRefreshTopics()
            SyllabusEvent.ClearError -> _uiState.update { it.copy(error = null) }
            SyllabusEvent.InitializeSyllabus -> initializeSyllabus()
            SyllabusEvent.UpdateSyllabusFromJson -> updateSyllabusFromJson()
            is SyllabusEvent.NavigateToSubtopic -> {
                _uiState.update { it.copy(
                    currentTopicId = event.topicId,
                    currentLevel = 3
                ) }
            }
            is SyllabusEvent.UpdateSyllabusFromJsonForSubject -> updateSyllabusFromJsonForSubject(event.subjectId)
            else -> {} // Ignore other events
        }
    }

    // Get topic by name with caching
    suspend fun getTopicByName(topicName: String): com.example.upscmate.domain.model.syllabus.Topic? {
        try {
            // Check cache first to avoid redundant lookups
            topicCache[topicName]?.let { 
                logDebug("🔍 Cache hit for topic: $topicName")
                return toDomainTopic(it)
            }
            
            // Try repository only once per request
            val entity = topicRepository.getTopicByName(topicName)
            if (entity != null) {
                val topic = topicMapper.mapToDomain(entity)
                logDebug("📂 Found topic in database: $topicName with ID ${topic.id}")
                // Cache for future lookups
                val mappedTopic = createTopicFromDomain(topic)
                topicCache[topicName] = mappedTopic
                return topic
            }

            // Try local state with optimized search
            val foundInState = findTopicInState(topicName)
            if (foundInState != null) {
                logDebug("🧠 Found topic in UI state: $topicName with ID ${foundInState.id}")
                val domainTopic = toDomainTopic(foundInState)
                topicCache[topicName] = foundInState
                return domainTopic
            }

            // Not found
            logWarning("❓ Topic not found anywhere: $topicName")
            return null
        } catch (e: Exception) {
            logError("❌ Error finding topic: ${e.message}", e)
            return null
        }
    }
    
    // Convert UI topic to domain topic
    private fun toDomainTopic(topic: Topic): com.example.upscmate.domain.model.syllabus.Topic {
        return com.example.upscmate.domain.model.syllabus.Topic(
            id = topic.id,
            subjectId = topic.subjectId,
            name = topic.name,
            description = topic.description,
            importance = topic.importance,
            status = topic.status,
            prelimsProgress = topic.prelimsProgress,
            mainsProgress = topic.mainsProgress,
            lastStudiedFor = topic.lastStudiedFor,
            prelimsRevisionCount = topic.prelimsRevisionCount,
            mainsRevisionCount = topic.mainsRevisionCount,
            lastStudied = topic.lastStudied,
            createdAt = topic.createdAt,
            updatedAt = topic.updatedAt
        )
    }
    
    // Find topic in UI state with efficient matching
    private fun findTopicInState(topicName: String): Topic? {
        // Quick exact match first
        _uiState.value.topics.find { it.topic.name == topicName }?.let {
            return it.topic
        }
        
        // Case-insensitive match
        _uiState.value.topics.find { 
            it.topic.name.equals(topicName, ignoreCase = true) 
        }?.let {
            return it.topic
        }
        
        // Partial match as fallback
        _uiState.value.topics.find { 
            it.topic.name.contains(topicName, ignoreCase = true) || 
            topicName.contains(it.topic.name, ignoreCase = true) 
        }?.let {
            return it.topic
        }
        
        // Keyword matching for multi-word topics
        if (topicName.contains(" ")) {
            val keywords = topicName.split(" ")
                .filter { it.length > 3 }
                .toSet()
                
            if (keywords.isNotEmpty()) {
                val bestMatch = _uiState.value.topics
                    .mapNotNull { topic ->
                        val matchCount = keywords.count { keyword ->
                            topic.topic.name.contains(keyword, ignoreCase = true)
                        }
                        if (matchCount > 0) Pair(topic, matchCount) else null
                    }
                    .maxByOrNull { it.second }
                
                return bestMatch?.first?.topic
            }
        }
        
        return null
    }

    // Optimized topic progress update
    fun updateTopicProgressByName(topicName: String, progress: Float) {
        viewModelScope.launch {
            try {
                // Find topic but avoid redundant lookups
                logDebug("🔄 Progress update request for: $topicName to $progress")
                val topic = getTopicByName(topicName)
                
                if (topic != null) {
                    // Update local state immediately for responsive UI
                    updateLocalProgress(topic.id, progress)
                    
                    // Update database without waiting for completion
                    val currentType = _uiState.value.selectedType
                    logDebug("💾 Updating progress in database for topic ${topic.id} ($topicName)")
                    
                    val params = UpdateTopicProgressParams(
                        topicId = topic.id,
                        preparationType = currentType,
                        progress = progress
                    )
                    
                    updateTopicProgressUseCase(params)
                    
                    // Request debounced refresh
                    debouncedRefreshTopics()
                    
                    // Clear cache for this topic to ensure fresh data next lookup
                    topicCache.remove(topicName)
                } else {
                    logWarning("⚠️ Topic not found for progress update: $topicName")
                }
            } catch (e: Exception) {
                logError("❌ Error updating progress: ${e.message}", e)
            }
        }
    }
    
    // Update local progress state immediately
    private fun updateLocalProgress(topicId: Long, progress: Float) {
        // Update topic list
        _uiState.update { state ->
            val updatedTopics = state.topics.map { topicWithProgress ->
                if (topicWithProgress.topic.id == topicId) {
                    // Clear the topic from cache before updating state
                    topicCache.entries.removeIf { it.value.id == topicId }
                    
                    when (_uiState.value.selectedType) {
                        PreparationType.PRELIMS -> topicWithProgress.copy(
                            prelimsProgress = progress,
                            topic = topicWithProgress.topic.copy(
                                prelimsProgress = progress,
                                updatedAt = Date()
                            )
                        )
                        PreparationType.MAINS -> topicWithProgress.copy(
                            mainsProgress = progress,
                            topic = topicWithProgress.topic.copy(
                                mainsProgress = progress,
                                updatedAt = Date()
                            )
                        )
                        PreparationType.BOTH -> topicWithProgress.copy(
                            prelimsProgress = progress,
                            mainsProgress = progress,
                            topic = topicWithProgress.topic.copy(
                                prelimsProgress = progress,
                                mainsProgress = progress,
                                updatedAt = Date()
                            )
                        )
                    }
                } else topicWithProgress
            }
            
            state.copy(topics = updatedTopics)
        }
        
        // Update progress map for quick access
        _topicProgressMap.update { currentMap ->
            currentMap.toMutableMap().apply {
                put(topicId, progress)
            }
        }
        
        logDebug("🔄 Local state updated for topic $topicId with progress $progress")
    }

    // Direct progress update from UI (e.g. from progress slider)
    fun updateTopicProgress(topicId: Long, progress: Float) {
        viewModelScope.launch {
            try {
                // First check if topic exists
                val found = _uiState.value.topics.find { it.topic.id == topicId }
                if (found == null) {
                    logError("Topic not found with ID: $topicId")
                    return@launch
                }
               
                val preparationType = _uiState.value.selectedType
               
                // Update database first
                val params = UpdateTopicProgressParams(
                   topicId = topicId,
                   preparationType = preparationType,
                   progress = progress
               )
               
               val success = updateTopicProgressUseCase(params)
               
               if (success) {
                   // Only update local state and progress map if database update succeeded
                   updateLocalProgress(topicId, progress)
                   
                   // Clear topic from cache
                   topicCache.entries.removeIf { it.value.id == topicId }
                   
                   // Force immediate refresh
                   refreshTopics()
                   
                   // Update progress map
                   _topicProgressMap.update { map ->
                       map.toMutableMap().apply {
                           put(topicId, progress)
                       }
                   }
                   
                   logDebug("💾 Progress updated to $progress for topic $topicId")
               } else {
                   logError("Failed to update progress in database")
                   _uiState.update { 
                       it.copy(error = "Failed to update progress. Please try again.") 
                   }
               }
           } catch (e: Exception) {
               logError("Error updating topic progress: ${e.message}", e)
               _uiState.update { 
                   it.copy(error = "Failed to update progress: ${e.message}") 
               }
           }
       }
   }

    // Debounced refresh to avoid excessive updates
    private fun debouncedRefreshTopics() {
        val now = System.currentTimeMillis()
        
        // Skip if recent refresh happened
        if (now - lastRefreshTime < REFRESH_DEBOUNCE_MS) {
            logDebug("⏱️ Skipping refresh, too recent")
            return
        }
        
        // Cancel any pending refresh
        refreshJob?.cancel()
        
        // Schedule a new refresh with delay
        refreshJob = viewModelScope.launch {
            delay(REFRESH_DEBOUNCE_MS)
            refreshTopics()
            lastRefreshTime = System.currentTimeMillis()
        }
    }

    /**
     * Sets the current subject being viewed and refreshes the topics.
     * @param subjectId The ID of the subject to set as current
     */
    fun setCurrentSubject(subjectId: Long?) {
        if (subjectId == null) {
            _uiState.update { it.copy(subjectId = null) }
            return
        }
        
       // Check if this is the same subject and we already have topics for it
       if (_uiState.value.subjectId == subjectId &&
           _uiState.value.topics.isNotEmpty() &&
           _uiState.value.topics.firstOrNull()?.topic?.subjectId == subjectId) {
           logDebug("Subject $subjectId already selected with topics loaded, skipping")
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
                // First load the subject entity and update total topics
                logDebug("Loading subject with ID: $subjectId")
                val subject = subjectRepository.getSubjectById(subjectId)
                val topicCount = topicRepository.getTopicsBySubjectSync(subjectId).size

                if (subject != null) {
                    // Update subject with correct topic count
                    val updatedSubject = subject.copy(totalTopics = topicCount)
                    subjectRepository.updateSubject(updatedSubject)
                    logDebug("Subject loaded: ${subject.name} with $topicCount topics")
                    _uiState.update { it.copy(subject = updatedSubject) }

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
                            logError("Error getting topics: ${e.message}", e)
                            _uiState.update {
                                it.copy(error = e.message, isLoading = false)
                            }
                        }
                        .first()

                    logDebug("Fetched ${topicsForSubject.size} topics for subject $subjectId")

                    // Process topics and update UI state directly
                    val processedTopics = kotlinx.coroutines.withContext(dispatcher) {
                        // For History, batch process to avoid UI lag
                        if (isHistory) {
                            logDebug("Using optimized processing for History")
                        }

                        topicsForSubject
                            .filter { it.subjectId == subjectId } // Double-check filter
                            .map { domainTopic ->
                                createTopicWithProgress(domainTopic)
                            }
                    }

                    _uiState.update {
                        it.copy(
                            topics = processedTopics,
                            isLoading = false
                        )
                    }

                    logDebug("UI state updated with ${processedTopics.size} topics for subject $subjectId")
                    
                    // Clear topic cache when subject changes
                    topicCache.clear()
                } else {
                    logError("Subject with ID $subjectId not found")
                    _uiState.update {
                        it.copy(
                            error = "Subject with ID $subjectId not found",
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                logError("Error loading subject: ${e.message}", e)
                _uiState.update {
                    it.copy(
                        error = "Error loading subject: ${e.message}",
                        isLoading = false
                    )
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
            logDebug("Refreshing topics for subject ID: $subjectId")
            viewModelScope.launch {
                try {
                    // Use a single collection to avoid multiple state updates
                    val topics = getTopicsBySubjectUseCase(subjectId)
                        .flowOn(kotlinx.coroutines.Dispatchers.IO)
                        .catch { e ->
                            logError("Error getting topics: ${e.message}", e)
                            _uiState.update {
                                it.copy(
                                    error = e.message,
                                    isLoading = false
                                )
                            }
                        }
                        .first() // Get just the first emission to prevent continuous updates

                    logDebug("Collected ${topics.size} topics for subject $subjectId")

                    // Process data in IO dispatcher to avoid blocking the main thread
                    val processedTopics = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        topics
                            .filter { it.subjectId == subjectId } // Ensure we only include topics for the selected subject
                            .map { domainTopic ->
                                createTopicWithProgress(domainTopic)
                            }
                    }

                    // Do a single update to the UI state with processed data - replace ALL topics
                    _uiState.update { state ->
                        state.copy(
                            topics = processedTopics, // Replace all topics with just those for this subject
                            isLoading = false
                        )
                    }

                    logDebug("UI state updated with ${processedTopics.size} topics for subject $subjectId")
                    
                    // Clear topic cache after refresh
                    topicCache.clear()
                } catch (e: Exception) {
                    logError("Exception in refreshTopics: ${e.message}", e)
                    _uiState.update {
                        it.copy(
                            error = "Error loading topics: ${e.message}",
                            isLoading = false
                        )
                    }
                }
            }
        } else {
            // If no subject ID is selected, load all subjects
            logDebug("No specific subject ID selected, loading all subjects")
            viewModelScope.launch {
                try {
                    val allSubjects = subjectRepository.getAllSubjects().first()
                    if (allSubjects.isNotEmpty()) {
                        loadTopicsForExistingSubjects(allSubjects)
                    } else {
                        _uiState.update { it.copy(isLoading = false, message = "No subjects found. Please initialize syllabus.") }
                    }
                } catch (e: Exception) {
                    logError("Error loading all subjects: ${e.message}")
                    _uiState.update { it.copy(isLoading = false, error = "Failed to load subjects: ${e.message}") }
                }
            }
        }
    }

    private fun initializeSyllabus() {
        logDebug("⭐ Starting syllabus initialization")
        viewModelScope.launch {
            try {
                val startTime = System.currentTimeMillis()
                _uiState.update { it.copy(isLoading = true, error = null, message = "Initializing syllabus...") }
                
                val existingSubjects = subjectRepository.getAllSubjects().first()
                
                if (existingSubjects.isNotEmpty()) {
                    logDebug("✅ Found ${existingSubjects.size} existing subjects in database")
                    
                    loadTopicsForExistingSubjects(existingSubjects)
                    
                    if (_uiState.value.topics.isNotEmpty()) {
                        hasInitializedSyllabus = true
                        val endTime = System.currentTimeMillis()
                        _uiState.update { it.copy(message = "Syllabus loaded successfully with ${_uiState.value.topics.size} topics") }
                        logDebug("⚡ Used existing database data in ${endTime - startTime}ms with ${_uiState.value.topics.size} topics")
                        return@launch
                    } else {
                        logDebug("⚠️ No topics were loaded despite finding subjects in database. Will try local JSON files.")
                    }
                }
                
                logDebug("📚 Loading from local JSON files")
                var totalLoaded = 0

                // Reverting back to the original approach of loading files one by one
                for (fileName in fileNames) {
                    try {
                        logDebug("📖 Loading $fileName")
                        val count = subjectRepository.loadSyllabusFromJson(fileName)
                        logDebug("✅ Loaded $count subjects from $fileName")
                        totalLoaded += count
                    } catch (e: Exception) {
                        logError("❌ Error loading $fileName: ${e.message}")
                    }
                }
                logDebug("✅ Loaded $totalLoaded subjects from JSON files")
                
                val loadedSubjects = subjectRepository.getAllSubjects().first()
                
                if (loadedSubjects.isEmpty()) {
                    logDebug("⚠️ JSON loading failed, using basic fallback method")
                    val populated = subjectRepository.populateUPSCSyllabus()
                    logDebug("📊 Populated $populated basic subjects")
                    
                    val fallbackSubjects = subjectRepository.getAllSubjects().first()
                    if (fallbackSubjects.isEmpty()) {
                        throw Exception("Failed to load any subjects after all attempts")
                    }
                    
                    loadTopicsForExistingSubjects(fallbackSubjects)
                } else {
                    loadTopicsForExistingSubjects(loadedSubjects)
                }
                
                if (_uiState.value.topics.isNotEmpty()) {
                    hasInitializedSyllabus = true
                    val endTime = System.currentTimeMillis()
                    _uiState.update { it.copy(message = "Syllabus loaded successfully with ${_uiState.value.topics.size} topics") }
                    logDebug("⚡ Initialization completed in ${endTime - startTime}ms with ${_uiState.value.topics.size} topics")
                } else {
                    _uiState.update { 
                        it.copy(
                            error = "Failed to load any topics. Please check your connection and try again.",
                            isLoading = false
                        )
                    }
                    logError("❌ Failed to load any topics after all initialization attempts")
                }

            } catch (e: Exception) {
                logError("❌ Error initializing syllabus: ${e.message}")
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
        var hasErrors = false
        
        for (subject in subjects) {
            logDebug("Loading subject with ID: ${subject.subjectId}")
            val subjectEntity = subjectRepository.getSubjectById(subject.subjectId)

            if (subjectEntity != null) {
                try {
                    // Load topics for this specific subject
                    val topicCount = topicRepository.getTopicsBySubjectSync(subject.subjectId).size
                    
                    // Update subject with correct topic count if needed
                    if (subjectEntity.totalTopics != topicCount) {
                        val updatedSubject = subjectEntity.copy(totalTopics = topicCount)
                        subjectRepository.updateSubject(updatedSubject)
                        logDebug("Updated topic count for ${updatedSubject.name}: $topicCount")
                    }
                    
                    logDebug("Subject loaded: ${subjectEntity.name} with $topicCount topics")
                    
                    val topicsForSubject = getTopicsBySubjectUseCase(subject.subjectId)
                        .flowOn(kotlinx.coroutines.Dispatchers.IO)
                        .catch { e ->
                            logError("Error getting topics: ${e.message}", e)
                            hasErrors = true
                        }
                        .first()

                    logDebug("Fetched ${topicsForSubject.size} topics for subject ${subject.subjectId}")

                    // Process topics and update UI state directly
                    val processedTopics = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        topicsForSubject
                            .filter { it.subjectId == subject.subjectId }
                            .map { domainTopic ->
                                createTopicWithProgress(domainTopic)
                            }
                    }
                    
                    allTopics.addAll(processedTopics)
                } catch (e: Exception) {
                    logError("Error processing subject ${subject.subjectId}: ${e.message}")
                    hasErrors = true
                }
            } else {
                logError("Subject with ID ${subject.subjectId} not found")
                hasErrors = true
            }
        }
        
        _uiState.update {
            it.copy(
                topics = allTopics,
                message = if (hasErrors) "Some data may be incomplete" else "Syllabus loaded successfully",
                isLoading = false,
                error = if (hasErrors) "Some subjects failed to load completely" else null
            )
        }
        
        logDebug("UI state updated with ${allTopics.size} topics across ${subjects.size} subjects")
    }

    /**
     * Force updates syllabus data from JSON files
     * This will load new topics that have been added to the JSON files
     */
    fun updateSyllabusFromJson() {
        logDebug("⭐ Starting syllabus update from JSON")
        viewModelScope.launch {
            try {
                // Clear cache to ensure fresh data is loaded
                topicCache.clear()
                _uiState.update { it.copy(isLoading = true, error = null, message = "Updating syllabus from JSON...") }
                
                val startTime = System.currentTimeMillis()
                
                // Use the repository's update method
                var totalUpdated = 0
                
                // Make sure to update the psychology_paper1_syllabus.json file first
                try {
                    logDebug("📖 Updating from optionals/psychology_paper1_syllabus.json")
                    val psychCount = subjectRepository.updateSyllabusFromJson("optionals/psychology_paper1_syllabus.json")
                    logDebug("✅ Updated $psychCount entries from psychology_paper1_syllabus.json")
                    totalUpdated += psychCount
                } catch (e: Exception) {
                    logError("❌ Error updating from psychology_paper1_syllabus.json: ${e.message}")
                }
                
                // Process the rest of the files
                for (fileName in fileNames) {
                    // Skip psychology file since we've already processed it
                    if (fileName == "optionals/psychology_paper1_syllabus.json") continue
                    
                    try {
                        logDebug("📖 Updating from $fileName")
                        val count = subjectRepository.updateSyllabusFromJson(fileName)
                        logDebug("✅ Updated $count entries from $fileName")
                        totalUpdated += count
                    } catch (e: Exception) {
                        logError("❌ Error updating from $fileName: ${e.message}")
                    }
                }
                
                // Reload all subjects after update
                val updatedSubjects = subjectRepository.getAllSubjects().first()
                loadTopicsForExistingSubjects(updatedSubjects)
                
                val endTime = System.currentTimeMillis()
                _uiState.update { 
                    it.copy(
                        message = "Syllabus updated with $totalUpdated changes in ${endTime - startTime}ms",
                        isLoading = false
                    ) 
                }
                
                logDebug("⚡ Syllabus update completed with $totalUpdated changes")
            } catch (e: Exception) {
                logError("❌ Error updating syllabus: ${e.message}")
                _uiState.update {
                    it.copy(
                        error = "Failed to update syllabus: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }
    
    /**
     * Updates syllabus data specifically for a given subject ID
     * This ensures the subject's JSON file is properly loaded
     * @param subjectId The ID of the subject to update
     */
    fun updateSyllabusFromJsonForSubject(subjectId: Long) {
        logDebug("⭐ Starting targeted syllabus update for subject ID: $subjectId")
        viewModelScope.launch {
            try {
                // Clear cache to ensure fresh data is loaded
                topicCache.clear()
                
                // Special handling for Psychology Paper 1 (ID 21)
                if (subjectId == 21L) {
                    // Make sure we're updating from the right file
                    logDebug("📋 Updating Psychology Paper 1 syllabus from JSON")
                    val count = subjectRepository.updateSyllabusFromJson("optionals/psychology_paper1_syllabus.json")
                    logDebug("✅ Updated $count entries for Psychology Paper 1")
                    
                    // Important - keep the subject ID selected to avoid loading fallback data
                    setCurrentSubject(subjectId)
                    
                    // Give a brief delay to let the database update complete
                    delay(100)
                    
                    // Force a refresh of the topics to ensure we see the new data
                    refreshTopics()
                } else {
                    // For other subjects, determine the file based on the ID
                    val fileName = when (subjectId) {
                        22L -> "optionals/psychology_paper2_syllabus.json" 
                        1L -> "preliminary/history_syllabus.json"
                        2L -> "preliminary/geography_syllabus.json"
                        3L -> "preliminary/polity_syllabus.json"
                        4L -> "preliminary/economy_syllabus.json"
                        5L -> "preliminary/environment_syllabus.json"
                        6L -> "preliminary/science_tech_syllabus.json"
                        11L -> "mains/gs_paper1_syllabus.json"
                        12L -> "mains/gs_paper2_syllabus.json"
                        13L -> "mains/gs_paper3_syllabus.json"
                        14L -> "mains/gs_paper4_syllabus.json"
                        15L -> "mains/essay_syllabus.json"
                        else -> null
                    }
                    
                    if (fileName != null) {
                        logDebug("📋 Updating subject $subjectId from JSON file: $fileName")
                        val count = subjectRepository.updateSyllabusFromJson(fileName)
                        logDebug("✅ Updated $count entries from $fileName for subject $subjectId")
                        
                        // Ensure we're still focusing on this subject
                        setCurrentSubject(subjectId)
                        
                        // Force a refresh of the topics
                        refreshTopics()
                    } else {
                        logError("❌ No matching file found for subject ID: $subjectId")
                        _uiState.update { 
                            it.copy(
                                error = "No syllabus file found for this subject",
                                isLoading = false
                            ) 
                        }
                    }
                }
            } catch (e: Exception) {
                logError("❌ Error updating syllabus for subject $subjectId: ${e.message}", e)
                _uiState.update { 
                    it.copy(
                        error = "Failed to update syllabus: ${e.message}",
                        isLoading = false
                    ) 
                }
            }
        }
    }

    // Logging helper functions to ensure consistent logging
    private fun logDebug(message: String) {
        Timber.tag(TAG).d(message)
    }
    
    private fun logError(message: String, error: Throwable? = null) {
        if (error != null) {
            Timber.tag(TAG).e(error, message)
        } else {
            Timber.tag(TAG).e(message)
        }
    }
    
    private fun logInfo(message: String) {
        Timber.tag(TAG).i(message)
    }
    
    private fun logWarning(message: String) {
        Timber.tag(TAG).w(message)
    }

    companion object {
        private const val TAG = "SyllabusViewModel"
    }
}
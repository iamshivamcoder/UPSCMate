package com.example.upscmate.ui.viewmodel.syllabus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.model.syllabus.PreparationType
import com.example.upscmate.data.model.syllabus.SubjectEntity
import com.example.upscmate.data.model.syllabus.Topic
import com.example.upscmate.data.model.syllabus.TopicWithProgress
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import com.example.upscmate.domain.usecase.syllabus.GetInProgressTopicsUseCase
import com.example.upscmate.domain.usecase.syllabus.GetStudiedTopicsUseCase
import com.example.upscmate.domain.usecase.syllabus.GetTopicByIdUseCase
import com.example.upscmate.domain.usecase.syllabus.GetTopicsByPreparationTypeUseCase
import com.example.upscmate.domain.usecase.syllabus.GetTopicsBySubjectUseCase
import com.example.upscmate.domain.usecase.syllabus.MarkTopicAsCompletedUseCase
import com.example.upscmate.domain.usecase.syllabus.MarkTopicAsStudiedUseCase
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressUseCase
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressParams
import com.example.upscmate.data.repository.syllabus.SubjectRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
 update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import kotlin.math.abs

@HiltViewModel
class SyllabusViewModel @Inject constructor(
    private val getTopicsByPreparationTypeUseCase: GetTopicsByPreparationTypeUseCase,
    // private val updateTopicProgressUseCase: UpdateTopicProgressUseCase, // Re-injecting this
    private val getTopicsBySubjectUseCase: GetTopicsBySubjectUseCase,
    private val getTopicByIdUseCase: GetTopicByIdUseCase,
    private val markTopicAsStudiedUseCase: MarkTopicAsStudiedUseCase,
    private val markTopicAsCompletedUseCase: MarkTopicAsCompletedUseCase,
    private val getInProgressTopicsUseCase: GetInProgressTopicsUseCase,
    private val getStudiedTopicsUseCase: GetStudiedTopicsUseCase,
    private val topicMapper: TopicMapper,
    private val topicRepository: TopicRepository,
    private val subjectRepository: SubjectRepository,
    private val stateManager: SyllabusUiStateManager,
    private val topicManager: SyllabusTopicManager,
    private val dataManager: SyllabusDataManager,
    private val updateTopicProgressUseCase: UpdateTopicProgressUseCase, // Added back
    private val defaultDispatcher: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    private val TAG = "SyllabusViewModel"

    val uiState: StateFlow<SyllabusUiState> = stateManager.uiState

    // Debounce for search and refresh
    private var searchJob: Job? = null
    private var refreshJob: Job? = null
    private val debouncePeriod = 300L

    // TODO: Expose these as StateFlow from a dedicated StudyStatsManager or similar
    val studiedTopicsCount: StateFlow<Int> = getStudiedTopicsUseCase(Unit)
        .map { result -> result.getOrNull()?.size ?: 0 }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val inProgressTopicsCount: StateFlow<Int> = getInProgressTopicsUseCase(Unit)
        .map { result -> result.getOrNull()?.size ?: 0 }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)


    init {
        logDebug("SyllabusViewModel initialized.")
        initializeSyllabus() // Initialize with default or last selected type
        observeTopicSearch()
    }

    private fun logDebug(message: String) = Timber.tag(TAG).d(message)
    private fun logError(message: String, throwable: Throwable? = null) = Timber.tag(TAG).e(throwable, message)


    private suspend fun executeProgressUpdate(topicId: Long, preparationType: PreparationType, progress: Float): Boolean {
        return try {
            updateTopicProgressUseCase(UpdateTopicProgressParams(topicId, preparationType, progress))
            topicManager.removeFromCache(topicId) // Invalidate cache after successful update
            true
        } catch (e: Exception) {
            logError("Failed to execute progress update for topic $topicId", e)
            false
        }
    }


    fun onEvent(event: SyllabusEvent) {
        logDebug("Received event: $event")
        when (event) {
            is SyllabusEvent.SelectPreparationType -> {
                stateManager.setPreparationType(event.type)
                refreshTopics()
            }
            is SyllabusEvent.SelectSubject -> setCurrentSubject(event.subject)
            is SyllabusEvent.UpdateProgress -> {
                logDebug("SyllabusEvent.UpdateProgress: ${event.topicId}, ${event.progress}, ${event.preparationType}")
                viewModelScope.launch {
                    try {
                        val success = executeProgressUpdate(
                            topicId = event.topicId,
                            preparationType = event.preparationType,
                            progress = event.progress
                        )
                        if (success) {
                            stateManager.updateTopicProgress(
                                topicId = event.topicId,
                                progress = event.progress,
                                preparationType = event.preparationType
                            )
                            logDebug("Progress updated to ${event.progress} for topic ${event.topicId}")
                        } else {
                            stateManager.setError("Failed to update progress. Please try again.")
                        }
                    } catch (e: Exception) {
                        logError("Error handling UpdateProgress event: ${e.message}", e)
                        stateManager.setError("Failed to update progress: ${e.message}")
                    }
                }
            }
            is SyllabusEvent.SearchTopics -> {
                stateManager.setSearchQuery(event.query)
                // Search is handled by observeTopicSearch
            }
            is SyllabusEvent.ToggleSortOrder -> {
                // stateManager.toggleSortOrder()
                // refreshTopics() // Re-apply sort
            }
            is SyllabusEvent.SortTopicsBy -> {
                 // stateManager.setSortCriteria(event.criteria)
                 // refreshTopics() // Re-apply sort
            }
            is SyllabusEvent.RefreshSyllabus -> refreshTopics(force = true)
            is SyllabusEvent.ClearError -> stateManager.clearError()
            is SyllabusEvent.MarkAsStudied -> markTopicStudied(event.topicId, event.isStudied)
            is SyllabusEvent.MarkAsCompleted -> markTopicCompleted(event.topicId, event.isCompleted)

            is SyllabusEvent.LoadTopicsForSubject -> {
                event.subjectId?.let { loadTopicsForSubject(it, event.forceRefresh) }
            }
            is SyllabusEvent.InitializeForSubject -> {
                 // initializeForSubject(event.subjectName)
            }
            is SyllabusEvent.UpdateSyllabusFromJson -> {
                updateSyllabusFromJson()
            }
            is SyllabusEvent.UpdateSyllabusForSubjectFromJson -> {
                // updateSyllabusFromJsonForSubject(event.subjectId)
            }
            is SyllabusEvent.ResetData -> {
                // Implement data reset logic if needed
            }
             is SyllabusEvent.GetTopicDetails -> {
                // getTopicDetails(event.topicId)
            }

        }
    }

    private fun observeTopicSearch() {
        viewModelScope.launch {
            uiState.map { it.searchQuery }
                .distinctUntilChanged()
                .debounce(debouncePeriod)
                .collect { query ->
                    if (query.isBlank() && uiState.value.isSearching) {
                        stateManager.setIsSearching(false)
                        // Optional: reload all topics if search was active
                        // refreshTopics()
                    } else if (query.isNotBlank()) {
                        stateManager.setIsSearching(true)
                        performSearch(query)
                    }
                }
        }
    }

    private fun performSearch(query: String) {
        logDebug("Performing search for: $query")
        stateManager.setLoading(true)
        viewModelScope.launch(defaultDispatcher) {
            try {
                // Search in current subject's topics or all topics if no subject selected
                val topicsToSearch = uiState.value.currentSubject?.let { subject ->
                    dataManager.loadTopicsForSubject(subject.id)
                } ?: dataManager.getAllTopicsWithProgress()


                val filteredResults = topicsToSearch.filter {
                    it.topic.name.contains(query, ignoreCase = true) ||
                    it.topic.description?.contains(query, ignoreCase = true) == true
                    // Add more sophisticated search logic if needed (e.g., keywords)
                }
                stateManager.setTopics(filteredResults, 상태 = "Search Results")
            } catch (e: Exception) {
                logError("Error during search: ${e.message}", e)
                stateManager.setError("Search failed: ${e.message}")
            } finally {
                stateManager.setLoading(false)
            }
        }
    }


    private fun initializeSyllabus(forceRefresh: Boolean = false) {
        logDebug("Initializing syllabus with type: ${uiState.value.selectedType}")
        stateManager.setLoading(true)
        viewModelScope.launch(defaultDispatcher) {
            try {
                dataManager.manageSyllabusData(
                    preparationType = uiState.value.selectedType,
                    forceRefresh = forceRefresh,
                    subjectId = uiState.value.currentSubject?.id
                )
                // After manageSyllabusData, which should populate caches, refresh topics
                refreshTopicsInternal()
            } catch (e: Exception) {
                logError("Error initializing syllabus: ${e.message}", e)
                stateManager.setError("Syllabus initialization failed: ${e.message}")
            } finally {
                 // stateManager.setLoading(false) // setLoading(false) should be called in refreshTopicsInternal
            }
        }
    }

    fun refreshTopics(force: Boolean = false) {
        refreshJob?.cancel() // Cancel any ongoing refresh
        refreshJob = viewModelScope.launch(defaultDispatcher) {
            if (force) {
                delay(debouncePeriod) // Add a small delay if forced, to allow UI to settle
                logDebug("Force refreshing topics...")
                dataManager.invalidateCache() // Invalidate data manager caches if forced
                topicManager.clearCache() // Invalidate topic manager cache
            } else {
                logDebug("Debounced refresh topics...")
                delay(debouncePeriod) // Debounce regular refreshes
            }
            refreshTopicsInternal()
        }
    }


    private suspend fun refreshTopicsInternal() {
        stateManager.setLoading(true)
        try {
            val currentSubjectId = uiState.value.currentSubject?.id
            val topics = if (currentSubjectId != null) {
                logDebug("Refreshing topics for subject ID: $currentSubjectId")
                dataManager.loadTopicsForSubject(currentSubjectId)
            } else {
                logDebug("Refreshing topics for preparation type: ${uiState.value.selectedType}")
                dataManager.loadTopicsByPreparationType(uiState.value.selectedType)
            }
            stateManager.setTopics(topics, 상태 = if (currentSubjectId != null) "Subject Topics" else "Preparation Type Topics")
        } catch (e: Exception) {
            logError("Error refreshing topics: ${e.message}", e)
            stateManager.setError("Failed to load topics: ${e.message}")
        } finally {
            stateManager.setLoading(false)
        }
    }


    private fun setCurrentSubject(subjectEntity: SubjectEntity?) {
        logDebug("Setting current subject to: ${subjectEntity?.name ?: "None"}")
        viewModelScope.launch {
            if (subjectEntity == null) {
                stateManager.setCurrentSubject(null)
                refreshTopics() // Load topics for the current preparation type (all subjects)
            } else {
                stateManager.setLoading(true) // Show loading while fetching subject details
                try {
                    val subjectWithCount = dataManager.getSubjectWithTopicCount(subjectEntity.id)
                    stateManager.setCurrentSubject(subjectWithCount)
                    if (subjectWithCount != null) {
                        loadTopicsForSubject(subjectWithCount.id)
                    } else {
                         stateManager.setError("Failed to load subject details.")
                         stateManager.setLoading(false)
                    }
                } catch (e: Exception) {
                    logError("Error setting current subject: ${e.message}", e)
                    stateManager.setError("Failed to load subject: ${e.message}")
                    stateManager.setLoading(false)
                }
                // setLoading(false) will be handled by loadTopicsForSubject or error cases
            }
        }
    }


    private fun loadTopicsForSubject(subjectId: Long, forceRefresh: Boolean = false) {
        logDebug("Loading topics for subject ID: $subjectId, Force refresh: $forceRefresh")
        stateManager.setLoading(true)
        viewModelScope.launch(defaultDispatcher) {
            try {
                if(forceRefresh) {
                    dataManager.invalidateSubjectCache(subjectId)
                    topicManager.clearCache() // Consider more granular cache clearing if possible
                }
                val topics = dataManager.loadTopicsForSubject(subjectId)
                stateManager.setTopics(topics, 상태 = "Loaded Subject Topics")
            } catch (e: Exception) {
                logError("Error loading topics for subject $subjectId: ${e.message}", e)
                stateManager.setError("Failed to load topics for subject: ${e.message}")
            } finally {
                stateManager.setLoading(false)
            }
        }
    }


    fun updateTopicProgress(topicId: Long, progress: Float) {
        viewModelScope.launch {
            try {
                val foundTopic = uiState.value.topics.find { it.topic.id == topicId }
                if (foundTopic == null) {
                    logError("Topic not found with ID: $topicId for progress update")
                    stateManager.setError("Topic not found, cannot update progress.")
                    return@launch
                }
                // Determine preparation type based on which progress is being updated
                // This logic might need refinement if a single progress slider updates one type.
                // Assuming selectedType is the one to update for now.
                val preparationType = uiState.value.selectedType

                val success = executeProgressUpdate(
                    topicId = topicId,
                    preparationType = preparationType,
                    progress = progress
                )
                if (success) {
                    stateManager.updateTopicProgress(
                        topicId = topicId,
                        progress = progress,
                        preparationType = preparationType
                    )
                    logDebug("💾 Progress updated to $progress for topic $topicId with preparation type $preparationType")
                } else {
                    stateManager.setError("Failed to update progress. Please try again.")
                }
            } catch (e: Exception) {
                logError("Error updating topic progress: ${e.message}", e)
                stateManager.setError("Failed to update progress: ${e.message}")
            }
        }
    }

    // Optimized topic progress update by name
    fun updateTopicProgressByName(topicName: String, progress: Float) {
        viewModelScope.launch {
            try {
                Timber.tag(TAG).d("🔄 Progress update request by name: $topicName to $progress")
                val domainTopic = topicManager.getTopicByName(topicName)

                if (domainTopic != null) {
                    // Assuming uiState.value.selectedType is the correct context for this update
                    updateTopicProgress(domainTopic.id, progress)
                } else {
                    Timber.tag(TAG).w("⚠️ Topic not found by name for progress update: $topicName")
                    stateManager.setError("Topic '$topicName' not found.")
                }
            } catch (e: Exception) {
                Timber.tag(TAG).e(e, "❌ Error in updateTopicProgressByName for '$topicName': ${e.message}")
                stateManager.setError("Error updating progress for '$topicName'.")
            }
        }
    }


    private fun markTopicStudied(topicId: Long, isStudied: Boolean) {
        viewModelScope.launch {
            try {
                markTopicAsStudiedUseCase(MarkTopicAsStudiedUseCase.Params(topicId, isStudied))
                // Refresh or update UI state accordingly
                // For now, a simple refresh. Consider more granular update.
                val preparationType = uiState.value.selectedType
                val currentProgress = uiState.value.topics.find { it.topic.id == topicId }?.let {
                    if (preparationType == PreparationType.PRELIMS) it.prelimsProgress else it.mainsProgress
                } ?: 0f

                if(isStudied && currentProgress < 1f){
                     updateTopicProgress(topicId, 1f) // Mark as 100% complete if studied
                } else if (!isStudied && currentProgress == 1f) {
                    // Optionally, reset progress if unmarked from studied and was 100%
                    // updateTopicProgress(topicId, 0f)
                }
                 stateManager.updateTopicStudiedStatus(topicId, isStudied)


            } catch (e: Exception) {
                logError("Error marking topic as studied: ${e.message}", e)
                stateManager.setError("Failed to update studied status: ${e.message}")
            }
        }
    }

    private fun markTopicCompleted(topicId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            try {
                markTopicAsCompletedUseCase(MarkTopicAsCompletedUseCase.Params(topicId, isCompleted))
                // Refresh or update UI state accordingly
                 val preparationType = uiState.value.selectedType
                 if(isCompleted) {
                     updateTopicProgress(topicId, 1.0f) // Mark as 100% if completed
                 }
                 stateManager.updateTopicCompletedStatus(topicId, isCompleted)

            } catch (e: Exception) {
                logError("Error marking topic as completed: ${e.message}", e)
                stateManager.setError("Failed to update completion status: ${e.message}")
            }
        }
    }

    private fun updateSyllabusFromJson() {
        logDebug("Updating syllabus from JSON...")
        stateManager.setLoading(true)
        viewModelScope.launch(defaultDispatcher) {
            try {
                dataManager.manageSyllabusData(
                    preparationType = uiState.value.selectedType, // Or a default type for full update
                    forceRefresh = true, // Force refresh as it's a manual trigger
                    subjectId = null // Null for full syllabus update
                )
                topicManager.clearCache() // Clear topic cache after full update
                refreshTopicsInternal() // Refresh topics to reflect changes
                stateManager.setMessage("Syllabus updated from JSON successfully.")
            } catch (e: Exception) {
                logError("Error updating syllabus from JSON: ${e.message}", e)
                stateManager.setError("Syllabus update from JSON failed: ${e.message}")
            } finally {
                // stateManager.setLoading(false) // setLoading(false) should be in refreshTopicsInternal
            }
        }
    }


    // Fallback for getting a topic if not in TopicManager's cache/DB but present in UI state
    // This is less likely to be needed if data loading is robust
    fun getTopicByName(name: String): Topic? {
        val domainTopic = topicManager.getTopicByName(name)
        if (domainTopic != null) {
            return domainTopic
        }
        // Fallback: Check current UI state if not found by TopicManager
        val uiTopicInState = topicManager.findTopicInTopics(name, uiState.value.topics)
        return uiTopicInState?.let { convertUiTopicToDomainTopic(it.topic) }
    }

    // Helper to convert UI model to Domain model if needed for fallback
    // This assumes UiTopic and DomainTopic have compatible structures for this conversion
    private fun convertUiTopicToDomainTopic(uiTopic: com.example.upscmate.ui.viewmodel.syllabus.Topic): Topic {
        return Topic(
            id = uiTopic.id,
            parentId = uiTopic.parentId,
            name = uiTopic.name,
            description = uiTopic.description,
            subject = uiState.value.currentSubject?.name ?: uiTopic.subjectName ?: "Unknown", // Attempt to get current subject
            preparationType = uiState.value.selectedType, // Current selected type
            keywords = uiTopic.keywords ?: emptyList(),
            bookReferences = uiTopic.bookReferences ?: emptyList(),
            estimatedTime = uiTopic.estimatedTime ?: 0,
            difficulty = uiTopic.difficulty ?: "Medium",
            isCompleted = uiTopic.isCompleted ?: false,
            isStudied = uiTopic.isStudied ?: false,
            notes = uiTopic.notes,
            mainsProgress = uiTopic.mainsProgress ?: 0f,
            prelimsProgress = uiTopic.prelimsProgress ?: 0f,
            order = uiTopic.order ?: 0
        )
    }

    override fun onCleared() {
        super.onCleared()
        searchJob?.cancel()
        refreshJob?.cancel()
        logDebug("SyllabusViewModel cleared.")
    }
}

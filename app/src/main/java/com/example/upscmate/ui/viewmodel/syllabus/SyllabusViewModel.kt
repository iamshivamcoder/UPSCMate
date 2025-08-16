package com.example.upscmate.ui.viewmodel.syllabus

// import kotlinx.coroutines.Dispatchers // No longer needed directly for default
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.di.DefaultDispatcher
import com.example.upscmate.domain.usecase.syllabus.GetInProgressTopicsUseCase
import com.example.upscmate.domain.usecase.syllabus.GetStudiedTopicsParams
import com.example.upscmate.domain.usecase.syllabus.GetStudiedTopicsUseCase
import com.example.upscmate.domain.usecase.syllabus.GetTopicByIdUseCase
import com.example.upscmate.domain.usecase.syllabus.GetTopicsByPreparationTypeUseCase
import com.example.upscmate.domain.usecase.syllabus.GetTopicsBySubjectUseCase
import com.example.upscmate.domain.usecase.syllabus.MarkTopicAsCompletedUseCase
import com.example.upscmate.domain.usecase.syllabus.MarkTopicAsStudiedUseCase
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressParams
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import com.example.upscmate.domain.model.syllabus.Topic as DomainTopic

@HiltViewModel
class SyllabusViewModel @Inject constructor(
    private val getTopicsByPreparationTypeUseCase: GetTopicsByPreparationTypeUseCase,
    private val getTopicsBySubjectUseCase: GetTopicsBySubjectUseCase,
    private val getTopicByIdUseCase: GetTopicByIdUseCase,
    private val markTopicAsStudiedUseCase: MarkTopicAsStudiedUseCase,
    private val markTopicAsCompletedUseCase: MarkTopicAsCompletedUseCase,
    private val getInProgressTopicsUseCase: GetInProgressTopicsUseCase,
    private val getStudiedTopicsUseCase: GetStudiedTopicsUseCase,
    private val stateManager: SyllabusUiStateManager,
    private val topicManager: SyllabusTopicManager,
    private val dataManager: SyllabusDataManager,
    private val updateTopicProgressUseCase: UpdateTopicProgressUseCase,
    @DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher // Added qualifier
) : ViewModel() {

    private val TAG = "SyllabusViewModel"

    val uiState: StateFlow<SyllabusUiState> = stateManager.uiState

    private var searchJob: Job? = null
    private var refreshJob: Job? = null
    private val debouncePeriod = 300L

    val studiedTopicsCount: StateFlow<Int> = getStudiedTopicsUseCase(GetStudiedTopicsParams(subjectId = 0L))
        .map { list -> list.size }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val inProgressTopicsCount: StateFlow<Int> = getInProgressTopicsUseCase(limit = 10)
        .map { list -> list.size }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)


    init {
        logDebug("SyllabusViewModel initialized.")
        initializeSyllabus()
        observeTopicSearch()
    }

    private fun logDebug(message: String) = Timber.tag(TAG).d(message)
    private fun logError(message: String, throwable: Throwable? = null) = Timber.tag(TAG).e(throwable, message)


    private suspend fun executeProgressUpdate(topicId: Long, preparationType: PreparationType, progress: Float): Boolean {
        return try {
            updateTopicProgressUseCase(UpdateTopicProgressParams(topicId, preparationType, progress))
            topicManager.removeFromCache(topicId)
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
            is SyllabusEvent.SelectSubject -> {
                 stateManager.setSubjectId(event.subjectId)
                 refreshTopics()
            }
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
            is SyllabusEvent.RefreshTopics -> refreshTopics(force = true)
            is SyllabusEvent.ClearError -> stateManager.clearError()
            is SyllabusEvent.MarkTopicStudied -> {
                viewModelScope.launch {
                    val topic = getTopicByIdUseCase(event.topicId)
                    topic?.let { domainTopic ->
                        val currentIsStudied = domainTopic.status == TopicStatus.STUDIED || domainTopic.status == TopicStatus.COMPLETED
                        markTopicStudied(event.topicId, !currentIsStudied)
                    } ?: stateManager.setError("Topic not found for study status update.")
                }
            }
            is SyllabusEvent.MarkTopicCompleted -> {
                viewModelScope.launch {
                    val topic = getTopicByIdUseCase(event.topicId)
                    topic?.let { domainTopic ->
                        val currentIsCompleted = domainTopic.status == TopicStatus.COMPLETED
                        markTopicCompleted(event.topicId, !currentIsCompleted)
                    } ?: stateManager.setError("Topic not found for completion status update.")
                }
            }
            is SyllabusEvent.InitializeSyllabus -> initializeSyllabus(forceRefresh = true)
            is SyllabusEvent.UpdateSyllabusFromJson -> {
                updateSyllabusFromJson()
            }
            is SyllabusEvent.UpdateSyllabusFromJsonForSubject -> {
                 logDebug("UpdateSyllabusFromJsonForSubject event received for ${event.subjectId}, not fully implemented.")
            }
            is SyllabusEvent.NavigateToChapter -> stateManager.navigateToSubject(event.subjectId)
            is SyllabusEvent.NavigateToTopic -> stateManager.navigateToSubtopic(event.chapterId)
            is SyllabusEvent.NavigateToSubtopic -> stateManager.navigateToSubtopic(event.topicId)
            is SyllabusEvent.NavigateBack -> stateManager.navigateBack(event.targetLevel)
            is SyllabusEvent.SetLoading -> stateManager.setLoading(event.isLoading, event.message)
            is SyllabusEvent.SetMessage -> stateManager.setMessage(event.message)
            is SyllabusEvent.SetError -> stateManager.setError(event.error)
            is SyllabusEvent.ScheduleRevision -> {
                logDebug("ScheduleRevision event received for ${event.topicId}, not implemented.")
            }
        }
    }

    private fun observeTopicSearch() {
        viewModelScope.launch {
            logDebug("Search observation temporarily disabled, needs SyllabusUiState.searchQuery field and isSearching field if used.")
        }
    }

    private fun performSearch(query: String) {
        logDebug("Performing search for: $query")
        stateManager.setLoading(true)
        viewModelScope.launch(defaultDispatcher) {
            try {
                val topicsToSearch: List<TopicWithProgress> = uiState.value.subject?.let { 
                    emptyList() 
                } ?: emptyList()

                val filteredResults = topicsToSearch.filter {
                    it.topic.name.contains(query, ignoreCase = true) || 
                    (it.topic.description?.contains(query, ignoreCase = true) == true) 
                }
                stateManager.setTopics(filteredResults)
                stateManager.setMessage("Search Results for: $query")
            } catch (e: Exception) {
                logError("Error during search: ${e.message}", e)
                stateManager.setError("Search failed: ${e.message}")
            } finally {
                stateManager.setLoading(false)
            }
        }
    }

    private fun initializeSyllabus(forceRefresh: Boolean = false) {
        logDebug("Initializing syllabus...")
        stateManager.setLoading(true)
        viewModelScope.launch(defaultDispatcher) {
            try {
                dataManager.manageSyllabusData(
                    forceRefresh = forceRefresh,
                    subjectId = uiState.value.subjectId, 
                    isInitialLoad = true 
                )
                refreshTopicsInternal()
            } catch (e: Exception) {
                logError("Error initializing syllabus: ${e.message}", e)
                stateManager.setError("Syllabus initialization failed: ${e.message}")
            }
        }
    }

    fun refreshTopics(force: Boolean = false) {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch(defaultDispatcher) {
            if (force) {
                delay(debouncePeriod)
                logDebug("Force refreshing topics...")
                dataManager.manageSyllabusData(forceRefresh = true, subjectId = uiState.value.subjectId)
                topicManager.clearCache()
            } else {
                logDebug("Debounced refresh topics...")
                delay(debouncePeriod) 
            }
            refreshTopicsInternal()
        }
    }

    private suspend fun refreshTopicsInternal() {
        stateManager.setLoading(true)
        try {
            val currentSubjectId = uiState.value.subjectId
            val topics: List<TopicWithProgress> = if (currentSubjectId != null) {
                logDebug("Refreshing topics for subject ID: $currentSubjectId")
                dataManager.loadTopicsForSubject(currentSubjectId)
            } else {
                logDebug("Refreshing topics for all subjects / selected preparation type: ${uiState.value.selectedType}")
                val allSubjects = dataManager.getAllSubjects()
                val allTopics = mutableListOf<TopicWithProgress>()
                allSubjects.forEach { subject ->
                    allTopics.addAll(dataManager.loadTopicsForSubject(subject.subjectId))
                }
                allTopics
            }
            stateManager.setTopics(topics)
        } catch (e: Exception) {
            logError("Error refreshing topics: ${e.message}", e)
            stateManager.setError("Failed to load topics: ${e.message}")
        } finally {
            stateManager.setLoading(false)
        }
    }

    private fun loadTopicsForSubject(subjectId: Long, forceRefresh: Boolean = false) {
        logDebug("Loading topics for subject ID: $subjectId, Force refresh: $forceRefresh")
        stateManager.setLoading(true)
        viewModelScope.launch(defaultDispatcher) {
            try {
                if(forceRefresh) {
                    dataManager.manageSyllabusData(forceRefresh = true, subjectId = subjectId)
                    topicManager.clearCache()
                }
                val topics = dataManager.loadTopicsForSubject(subjectId)
                stateManager.setTopics(topics)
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
                val foundTopicWithProgress = uiState.value.topics.find { it.topic.id == topicId }
                if (foundTopicWithProgress == null) {
                    logError("Topic not found with ID: $topicId for progress update")
                    stateManager.setError("Topic not found, cannot update progress.")
                    return@launch
                }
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

    fun updateTopicProgressByName(topicName: String, progress: Float) {
        viewModelScope.launch {
            try {
                Timber.tag(TAG).d("🔄 Progress update request by name: $topicName to $progress")
                val domainTopic = getTopicByName(topicName)

                if (domainTopic != null) {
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
                markTopicAsStudiedUseCase(topicId) 
                val preparationType = uiState.value.selectedType
                val topicWithProgress = uiState.value.topics.find { it.topic.id == topicId } 
                val currentProgress = topicWithProgress?.let {
                    if (preparationType == PreparationType.PRELIMS) it.prelimsProgress else it.mainsProgress
                } ?: 0f

                if(isStudied && currentProgress < 1f){
                     updateTopicProgress(topicId, 1f)
                } 
                refreshTopics() 
            } catch (e: Exception) {
                logError("Error marking topic as studied: ${e.message}", e)
                stateManager.setError("Failed to update studied status: ${e.message}")
            }
        }
    }

    private fun markTopicCompleted(topicId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            try {
                markTopicAsCompletedUseCase(topicId)
                 if(isCompleted) {
                     updateTopicProgress(topicId, 1.0f)
                 }
                refreshTopics() 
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
                    forceRefresh = true,
                    subjectId = null
                )
                topicManager.clearCache()
                refreshTopicsInternal()
                stateManager.setMessage("Syllabus updated from JSON successfully.")
            } catch (e: Exception) {
                logError("Error updating syllabus from JSON: ${e.message}", e)
                stateManager.setError("Syllabus update from JSON failed: ${e.message}")
            }
        }
    }

    suspend fun getTopicByName(name: String): DomainTopic? { 
        val uiTopic = uiState.value.topics.find { it.topic.name.equals(name, ignoreCase = true) }?.topic
        return uiTopic?.let { topicManager.toDomainTopic(it) }
    }

    override fun onCleared() {
        super.onCleared()
        searchJob?.cancel()
        refreshJob?.cancel()
        logDebug("SyllabusViewModel cleared.")
    }
}

package com.example.upscmate.ui.viewmodel.syllabus

// import kotlinx.coroutines.Dispatchers // No longer needed directly for default
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.analytics.ErrorLogger
import com.example.upscmate.data.database.dao.study.StudyProgressDao
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.dao.syllabus.MainsSubjectDao
import com.example.upscmate.data.database.dao.syllabus.OptionalSubjectDao
import com.example.upscmate.data.database.dao.syllabus.PreliminarySubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.manager.UserManager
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.Calendar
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
    @Volatile private var loadAllTopicsMode = false

    val studiedTopicsCount: StateFlow<Int> = getStudiedTopicsUseCase(GetStudiedTopicsParams(subjectId = 0L))
        .map { list -> list.size }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val inProgressTopicsCount: StateFlow<Int> = getInProgressTopicsUseCase(limit = 10)
        .map { list -> list.size }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)


    init {
        logDebug("SyllabusViewModel initialized.")
        observeTopicSearch()
    }

    fun loadAllSubjectsTopics() {
        loadAllTopicsMode = true
        stateManager.setSubjectId(null)
        stateManager.clearError()
        viewModelScope.launch(defaultDispatcher) {
            stateManager.setLoading(true)
            try {
                dataManager.manageSyllabusData(forceRefresh = false, subjectId = null, isInitialLoad = true)
                refreshTopicsInternal()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                logError("Error loading all syllabus topics: ${e.message}", e)
                stateManager.setError("Failed to load syllabus: ${e.message}")
            } finally {
                stateManager.setLoading(false)
            }
        }
    }

    fun clearMessage() {
        stateManager.clearMessage()
    }

    private fun logDebug(message: String) = Timber.tag(TAG).d(message)
    private fun logError(message: String, throwable: Throwable? = null) = Timber.tag(TAG).e(throwable, message)


    private suspend fun executeProgressUpdate(topicId: Long, preparationType: PreparationType, progress: Float): Boolean {
        return try {
            val ok = updateTopicProgressUseCase(UpdateTopicProgressParams(topicId, preparationType, progress))
            if (ok) {
                topicManager.removeFromCache(topicId)
                com.example.upscmate.ui.components.syllabus.SyllabusHelper.clearAllCaches()
            }
            ok
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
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
                stateManager.setSubjectId(null)
                refreshTopics()
            }
            is SyllabusEvent.SelectSubject -> {
                stateManager.setSubjectId(event.subjectId)
                refreshTopics()
            }
            is SyllabusEvent.Initialize -> {
                logDebug("Initialize event: preparationType=${event.preparationType}, subjectId=${event.subjectId}")
                stateManager.clearError()
                stateManager.setPreparationType(event.preparationType)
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
                            refreshTopicsInternal()
                            logDebug("Progress updated to ${event.progress} for topic ${event.topicId}")
                        } else {
                            stateManager.setError("Failed to update progress. Please try again.")
                        }
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        logError("Error handling UpdateProgress event: ${e.message}", e)
                        stateManager.setError("Failed to update progress: ${e.message}")
                    }
                }
            }
            is SyllabusEvent.RefreshTopics -> {
                stateManager.clearError()
                com.example.upscmate.ui.components.syllabus.SyllabusHelper.clearAllCaches()
                refreshTopics(force = false)
            }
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
            is SyllabusEvent.InitializeSyllabus -> initializeSyllabus(forceRefresh = false)
            is SyllabusEvent.UpdateSyllabusFromJson -> updateSyllabusFromJson()
            is SyllabusEvent.UpdateSyllabusFromJsonForSubject -> {
                loadTopicsForSubject(event.subjectId, forceRefresh = true)
            }
            is SyllabusEvent.NavigateToChapter -> stateManager.navigateToSubject(event.subjectId)
            is SyllabusEvent.NavigateToTopic -> stateManager.navigateToTopic(event.chapterId)
            is SyllabusEvent.NavigateToSubtopic -> stateManager.navigateToSubtopic(event.topicId)
            is SyllabusEvent.NavigateBack -> stateManager.navigateBack(event.targetLevel)
            is SyllabusEvent.SetLoading -> stateManager.setLoading(event.isLoading, event.message)
            is SyllabusEvent.SetMessage -> stateManager.setMessage(event.message)
            is SyllabusEvent.SetError -> stateManager.setError(event.error)
            is SyllabusEvent.ScheduleRevision -> {
                logDebug("ScheduleRevision event received for ${event.topicId}, handled via TopicDetailScreen.")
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
            } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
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
            } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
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
            val topics: List<TopicWithProgress> = when {
                currentSubjectId != null -> {
                    logDebug("Refreshing topics for subject ID: $currentSubjectId")
                    dataManager.loadTopicsForSubject(currentSubjectId)
                }
                loadAllTopicsMode -> {
                    logDebug("Refreshing ALL topics across Prelims, Mains, and Optionals")
                    dataManager.loadAllTopics()
                }
                else -> {
                    logDebug("Refreshing topics for preparation type: ${uiState.value.selectedType}")
                    dataManager.loadTopicsForPreparationType(uiState.value.selectedType)
                }
            }
            com.example.upscmate.ui.components.syllabus.SyllabusHelper.clearAllCaches()
            stateManager.setTopics(topics)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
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
                if (forceRefresh) {
                    dataManager.manageSyllabusData(forceRefresh = true, subjectId = subjectId)
                    topicManager.clearCache()
                }
                val topics = dataManager.loadTopicsForSubject(subjectId)
                com.example.upscmate.ui.components.syllabus.SyllabusHelper.clearAllCaches()
                stateManager.setTopics(topics)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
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
                val preparationType = foundTopicWithProgress?.let {
                    when (it.topic.subjectId) {
                        in 1L..10L -> PreparationType.PRELIMS
                        in 11L..20L -> PreparationType.MAINS
                        else -> PreparationType.BOTH
                    }
                } ?: uiState.value.selectedType

                val success = executeProgressUpdate(
                    topicId = topicId,
                    preparationType = preparationType,
                    progress = progress.coerceIn(0f, 1f)
                )
                if (success) {
                    stateManager.updateTopicProgress(
                        topicId = topicId,
                        progress = progress.coerceIn(0f, 1f),
                        preparationType = preparationType
                    )
                    refreshTopicsInternal()
                } else {
                    stateManager.setError("Failed to update progress. Please try again.")
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                logError("Error updating topic progress: ${e.message}", e)
                stateManager.setError("Failed to update progress: ${e.message}")
            }
        }
    }

    fun updateTopicProgressByName(topicName: String, progress: Float) {
        viewModelScope.launch {
            try {
                val domainTopic = getTopicByName(topicName)
                if (domainTopic != null) {
                    updateTopicProgress(domainTopic.id, progress)
                } else {
                    stateManager.setError("Topic '$topicName' not found.")
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.tag(TAG).e(e, "Error in updateTopicProgressByName for '$topicName': ${e.message}")
                stateManager.setError("Error updating progress for '$topicName'.")
            }
        }
    }

    private fun markTopicStudied(topicId: Long, isStudied: Boolean) {
        viewModelScope.launch {
            try {
                if (isStudied) {
                    markTopicAsStudiedUseCase(topicId)
                } else {
                    markTopicAsCompletedUseCase(topicId, completed = false)
                }
                topicManager.removeFromCache(topicId)
                com.example.upscmate.ui.components.syllabus.SyllabusHelper.clearAllCaches()
                refreshTopicsInternal()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                logError("Error marking topic as studied: ${e.message}", e)
                stateManager.setError("Failed to update studied status: ${e.message}")
            }
        }
    }

    private fun markTopicCompleted(topicId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            try {
                markTopicAsCompletedUseCase(topicId, completed = isCompleted)
                topicManager.removeFromCache(topicId)
                com.example.upscmate.ui.components.syllabus.SyllabusHelper.clearAllCaches()
                refreshTopicsInternal()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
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
                com.example.upscmate.ui.components.syllabus.SyllabusHelper.clearAllCaches()
                refreshTopicsInternal()
                stateManager.setMessage("Syllabus updated from JSON successfully.")
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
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

/**
 * ViewModel for the "My Progress" screen that tracks progress across all syllabus components
 * NOTE: Renamed from ProgressViewModel to avoid conflict with common/ProgressViewModel
 */
@HiltViewModel
class SyllabusProgressViewModel @Inject constructor(
    private val studySessionDao: StudySessionDao,
    private val studyProgressDao: StudyProgressDao,
    private val preliminarySubjectDao: PreliminarySubjectDao,
    private val mainsSubjectDao: MainsSubjectDao,
    private val optionalSubjectDao: OptionalSubjectDao,
    private val topicDao: TopicDao,
    private val userManager: UserManager,
    private val errorLogger: ErrorLogger
) : ViewModel() {

    // UI state for progress screen
    data class ProgressUiState(
        val isLoading: Boolean = true,
        // Key metrics
        val weeklyStudyHours: Int = 0,
        val currentStreak: Int = 0,
        val totalTopics: Int = 0,
        val completedTopics: Int = 0,
        // Category-wise progress
        val subjectProgress: Map<String, Float> = emptyMap(),
        // Category-wise colors
        val categoryColors: List<Color> = emptyList(),
        // Category data for pie chart
        val categoryProgress: List<Pair<String, Float>> = emptyList(),
        // Study patterns by day
        val weeklyStudyPattern: Map<String, Int> = emptyMap(),
        val weeklyHours: List<Int> = emptyList(),
        val weekDays: List<String> = emptyList(),
        // Error state
        val error: String? = null,
        // Flag for refresh status
        val refreshing: Boolean = false
    )

    private val _uiState = MutableStateFlow(ProgressUiState())
    val uiState: StateFlow<ProgressUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            loadAllProgressData()
        }
    }

    // Function to refresh data when requested by the user
    fun refreshData() {
        viewModelScope.launch {
            _uiState.update { it.copy(refreshing = true, error = null) }
            try {
                loadAllProgressData()
                _uiState.update { it.copy(refreshing = false) }
            } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
                errorLogger.logError(e)
                _uiState.update { it.copy(
                    refreshing = false,
                    error = "Error refreshing data: ${e.message}"
                )}
            }
        }
    }

    private suspend fun loadAllProgressData() {
        try {
            // 1. Get all data separately to avoid API level issues with combine
            val weeklyStudyHours = getWeeklyStudyTime().first()
            val currentStreak = getCurrentStreak().first()
            val topicsProgress = getTopicsProgress().first()
            val subjectProgress = getCategoryWiseProgress().first()
            val weeklyPattern = getWeeklyStudyPattern().first()
            val categoryData = getPrelimsCategoryData().first()

            // Process weekly study pattern data into the format needed by the UI
            val sortedDays = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
            val weeklyHours = sortedDays.map { day -> weeklyPattern[day] ?: 0 }
            val weekDays = sortedDays.map { it.take(3) } // "Mon", "Tue", etc.

            // Assign colors to categories based on subject matter
            // Using fixed color values since ThemeConfig.AppColors needs a Composable context
            val categoryColors = listOf(
                Color(0xFF795548), // History - brown
                Color(0xFF009688), // Geography - teal
                Color(0xFF3F51B5), // Polity - indigo
                Color(0xFFFF9800), // Economy - orange
                Color(0xFF4CAF50), // Environment - green
                Color(0xFF9C27B0)  // Science & Tech - purple
            )

            // 2. Update the UI state with all progress metrics
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = false,
                    weeklyStudyHours = weeklyStudyHours,
                    currentStreak = currentStreak,
                    totalTopics = topicsProgress.first,
                    completedTopics = topicsProgress.second,
                    subjectProgress = subjectProgress,
                    categoryProgress = categoryData,
                    categoryColors = categoryColors,
                    weeklyStudyPattern = weeklyPattern,
                    weeklyHours = weeklyHours,
                    weekDays = weekDays,
                    error = null
                )
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            errorLogger.logError(e)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    error = "Error loading progress data: ${e.message}"
                )
            }
        }
    }

    // Get total study hours this week
    private fun getWeeklyStudyTime(): Flow<Int> {
        val currentTimeMillis = System.currentTimeMillis()
        val oneWeekAgo = currentTimeMillis - 7 * 24 * 60 * 60 * 1000L
        val userId = userManager.userIdForDatabase ?: return kotlinx.coroutines.flow.flowOf(0)

        return studySessionDao.getSessionsBetweenDates(
            oneWeekAgo,
            currentTimeMillis,
            userId
        ).map { sessions ->
            // Convert session duration (stored in ms for large values or minutes if small) safely to hours
            val totalMillis = sessions.sumOf { d ->
                if (d.duration > 1000L * 10L) d.duration.toLong() else d.duration.toLong() * 60_000L
            }
            (totalMillis / 3_600_000L).toInt()
        }
    }

    // Get current streak of consecutive days with study sessions
    private fun getCurrentStreak(): Flow<Int> {
        val userId = userManager.currentUserId ?: return kotlinx.coroutines.flow.flowOf(0)
        val currentTimeMillis = System.currentTimeMillis()
        val thirtyDaysAgo = currentTimeMillis - 30 * 24 * 60 * 60 * 1000L

        return studyProgressDao.getStreakCount(
            userId,
            thirtyDaysAgo,
            currentTimeMillis
        )
    }

    // Get live total and completed topics count from canonical topics table
    private fun getTopicsProgress(): Flow<Pair<Int, Int>> {
        return combine(
            topicDao.getPrelimsTopics(),
            topicDao.getMainsTopics(),
            topicDao.getOptionalTopics()
        ) { prelims, mains, optionals ->
            val all = (prelims + mains + optionals).distinctBy { it.id }
            val completed = all.count { it.status == TopicStatus.COMPLETED }
            Pair(all.size, completed)
        }
    }

    // Get live progress percentage by subject from canonical topics table
    private fun getCategoryWiseProgress(): Flow<Map<String, Float>> {
        return combine(
            topicDao.getPrelimsTopics(),
            topicDao.getMainsTopics(),
            topicDao.getOptionalTopics()
        ) { prelims, mains, optionals ->
            val progressMap = linkedMapOf<String, Float>()
            val allBySubject = (prelims + mains + optionals).distinctBy { it.id }.groupBy { it.subjectId }
            val sortedIds = allBySubject.keys.sorted()
            for (sid in sortedIds) {
                val list = allBySubject[sid] ?: continue
                val name = com.example.upscmate.util.syllabus.SyllabusConstants.SUBJECT_ID_TO_NAME[sid] ?: "Subject $sid"
                val pct = if (list.isNotEmpty()) {
                    list.count { it.status == TopicStatus.COMPLETED }.toFloat() / list.size
                } else 0f
                progressMap[name] = pct.coerceIn(0f, 1f)
            }
            progressMap
        }
    }

    // Get live category-wise data for pie chart (preliminary subject breakdown)
    private fun getPrelimsCategoryData(): Flow<List<Pair<String, Float>>> {
        val coreIds = listOf(1L, 2L, 3L, 4L, 5L, 6L)
        return topicDao.getPrelimsTopics().map { topics ->
            val bySubject = topics.groupBy { it.subjectId }
            coreIds.map { sid ->
                val list = bySubject[sid].orEmpty()
                val label = com.example.upscmate.util.syllabus.SyllabusConstants.SUBJECT_ID_TO_NAME[sid] ?: "Subject $sid"
                val pct = if (list.isNotEmpty()) {
                    list.count { it.status == TopicStatus.COMPLETED }.toFloat() / list.size
                } else 0f
                label to pct.coerceIn(0f, 1f)
            }
        }
    }

    // Get study time pattern for each day of the week
    private fun getWeeklyStudyPattern(): Flow<Map<String, Int>> {
        val daysOfWeek = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
        val userId = userManager.currentUserId ?: return kotlinx.coroutines.flow.flowOf(daysOfWeek.associateWith { 0 })
        val currentTimeMillis = System.currentTimeMillis()
        val oneWeekAgo = currentTimeMillis - 7 * 24 * 60 * 60 * 1000L

        return studyProgressDao.getProgressRange(
            oneWeekAgo,
            currentTimeMillis,
            userId
        ).map { dailyProgressList ->
            val pattern = mutableMapOf<String, Int>()
            daysOfWeek.forEach { day -> pattern[day] = 0 }

            dailyProgressList.forEach { progress ->
                val calendar = Calendar.getInstance()
                calendar.timeInMillis = progress.date
                val dayIndex = (calendar.get(Calendar.DAY_OF_WEEK) - 2 + 7) % 7
                val dayName = daysOfWeek[dayIndex]
                pattern[dayName] = (pattern[dayName] ?: 0) + (progress.totalStudyTime / 60)
            }
            pattern
        }
    }

}
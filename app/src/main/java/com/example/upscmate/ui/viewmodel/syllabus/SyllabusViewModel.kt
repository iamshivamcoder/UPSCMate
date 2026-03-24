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
import androidx.compose.runtime.getValue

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
                refreshTopics()
            }
            is SyllabusEvent.SelectSubject -> {
                 stateManager.setSubjectId(event.subjectId)
                 refreshTopics()
            }
            // New combined initialization event - sets both values before refreshing
            is SyllabusEvent.Initialize -> {
                logDebug("Initialize event: preparationType=${event.preparationType}, subjectId=${event.subjectId}")
                stateManager.setPreparationType(event.preparationType)
                stateManager.setSubjectId(event.subjectId)
                // Only trigger refresh if topics are empty or we have a specific subject
                if (uiState.value.topics.isEmpty() || event.subjectId != null) {
                    refreshTopics()
                }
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
                    } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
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
            val topics: List<TopicWithProgress> = if (currentSubjectId != null) {
                logDebug("Refreshing topics for subject ID: $currentSubjectId")
                dataManager.loadTopicsForSubject(currentSubjectId)
            } else {
                logDebug("Refreshing topics for all subjects / selected preparation type: ${uiState.value.selectedType}")
                dataManager.loadTopicsForPreparationType(uiState.value.selectedType)
            }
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
                if(forceRefresh) {
                    dataManager.manageSyllabusData(forceRefresh = true, subjectId = subjectId)
                    topicManager.clearCache()
                }
                val topics = dataManager.loadTopicsForSubject(subjectId)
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
                Timber.tag(TAG).d("🔄 Progress update request by name: $topicName to $progress")
                val domainTopic = getTopicByName(topicName)

                if (domainTopic != null) {
                    updateTopicProgress(domainTopic.id, progress)
                } else {
                    Timber.tag(TAG).w("⚠️ Topic not found by name for progress update: $topicName")
                    stateManager.setError("Topic '$topicName' not found.")
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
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
                markTopicAsCompletedUseCase(topicId)
                 if(isCompleted) {
                     updateTopicProgress(topicId, 1.0f)
                 }
                refreshTopics() 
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
        // Calculate time range for this week (last 7 days)
        val currentTimeMillis = System.currentTimeMillis()
        val oneWeekAgo = currentTimeMillis - 7 * 24 * 60 * 60 * 1000 // 7 days in milliseconds

        // Get study sessions between one week ago and now
        return studySessionDao.getSessionsBetweenDates(
            oneWeekAgo,
            currentTimeMillis,
            userManager.userIdForDatabase ?: 1L
        ).map { sessions ->
            // Total hours = total minutes / 60
            (sessions.sumOf { it.duration } / 60)
        }
    }

    // Get current streak of consecutive days with study sessions
    private fun getCurrentStreak(): Flow<Int> {
        val currentTimeMillis = System.currentTimeMillis()
        val thirtyDaysAgo = currentTimeMillis - 30 * 24 * 60 * 60 * 1000L // 30 days in milliseconds

        return studyProgressDao.getStreakCount(
            userManager.currentUserId ?: "demo_user_11",
            thirtyDaysAgo,
            currentTimeMillis
        )
    }

    // Get total and completed topics count
    private fun getTopicsProgress(): Flow<Pair<Int, Int>> {
        return combine(
            preliminarySubjectDao.getAllPreliminarySubjects(),
            mainsSubjectDao.getAllMainsSubjects(),
            optionalSubjectDao.getAllOptionalSubjects()
        ) { prelimsSubjects, mainsSubjects, optionalSubjects ->
            var totalTopics = 0
            var completedTopics = 0

            // Count topics from preliminary subjects
            prelimsSubjects.forEach { subject ->
                totalTopics += subject.totalTopics
                completedTopics += subject.completedTopics
            }

            // Count topics from mains subjects
            mainsSubjects.forEach { subject ->
                totalTopics += subject.totalSections
                completedTopics += subject.completedSections
            }

            // Count topics from optional subjects
            optionalSubjects.forEach { subject ->
                totalTopics += subject.totalTopics
                completedTopics += subject.completedTopics
            }

            Pair(totalTopics, completedTopics)
        }
    }

    // Get progress percentage by subject category
    private fun getCategoryWiseProgress(): Flow<Map<String, Float>> {
        return combine(
            preliminarySubjectDao.getAllPreliminarySubjects(),
            mainsSubjectDao.getAllMainsSubjects(),
            optionalSubjectDao.getAllOptionalSubjects()
        ) { prelimsSubjects, mainsSubjects, optionalSubjects ->
            val progressMap = mutableMapOf<String, Float>()

            // Add preliminary subjects progress with standardized names
            prelimsSubjects.forEach { subject ->
                val progress = if (subject.totalTopics > 0) {
                    subject.completedTopics.toFloat() / subject.totalTopics
                } else 0f
                val name = when (subject.name) {
                    "History" -> "Prelims History"
                    "Geography" -> "Prelims Geography"
                    "Polity" -> "Prelims Polity"
                    "Economy" -> "Prelims Economy"
                    "Environment" -> "Prelims Environment"
                    "Science & Technology" -> "Prelims S&T"
                    "Current Affairs" -> "Prelims Current Affairs"
                    "CSAT" -> "Prelims CSAT"
                    else -> "Prelims ${subject.name}"
                }
                progressMap[name] = progress
            }

            // Add mains subjects progress
            mainsSubjects.forEach { subject ->
                val progress = if (subject.totalSections > 0) {
                    subject.completedSections.toFloat() / subject.totalSections
                } else 0f
                progressMap[subject.name] = progress
            }

            // Add optional subjects progress
            optionalSubjects.forEach { subject ->
                val progress = if (subject.totalTopics > 0) {
                    subject.completedTopics.toFloat() / subject.totalTopics
                } else 0f
                // Prefix optional papers to distinguish them
                val name = if (subject.name.startsWith("Optional")) {
                    subject.name
                } else {
                    "Optional ${subject.name}"
                }
                progressMap[name] = progress
            }

            progressMap
        }
    }

    // Get category-wise data for pie chart (preliminary subject breakdown)
    private fun getPrelimsCategoryData(): Flow<List<Pair<String, Float>>> {
        return preliminarySubjectDao.getAllPreliminarySubjects().map { subjects ->
            val categories = mutableListOf<Pair<String, Float>>()

            subjects.forEach { subject ->
                if (subject.name == "History" ||
                    subject.name == "Geography" ||
                    subject.name == "Polity" ||
                    subject.name == "Economy" ||
                    subject.name == "Environment" ||
                    subject.name == "Science & Technology") {

                    val progress = if (subject.totalTopics > 0) {
                        subject.completedTopics.toFloat() / subject.totalTopics
                    } else 0f

                    categories.add(subject.name to progress)
                }
            }

            // If we don't have enough categories, add some default ones
            val defaultCategories = listOf(
                "History" to 0.0f,
                "Geography" to 0.0f,
                "Polity" to 0.0f,
                "Economy" to 0.0f,
                "Environment" to 0.0f,
                "Science & Technology" to 0.0f
            )

            if (categories.size < 6) {
                val existingNames = categories.map { it.first }
                defaultCategories.forEach { category ->
                    if (category.first !in existingNames) {
                        categories.add(category)
                    }
                }
            }

            categories
        }
    }

    // Get study time pattern for each day of the week
    private fun getWeeklyStudyPattern(): Flow<Map<String, Int>> {
        val daysOfWeek = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
        val currentTimeMillis = System.currentTimeMillis()
        val oneWeekAgo = currentTimeMillis - 7 * 24 * 60 * 60 * 1000 // 7 days in milliseconds

        return studyProgressDao.getProgressRange(
            oneWeekAgo,
            currentTimeMillis,
            userManager.currentUserId ?: "demo_user_11"
        ).map { dailyProgressList ->
            val pattern = mutableMapOf<String, Int>()

            // Initialize all days with 0
            daysOfWeek.forEach { day -> pattern[day] = 0 }

            // Fill in actual data from daily progress
            dailyProgressList.forEach { progress ->
                // Use calendar instead of LocalDateTime for API compatibility
                val calendar = Calendar.getInstance()
                calendar.timeInMillis = progress.date

                // Get day of week as a string (0 = Sunday, 1 = Monday, etc.)
                val dayIndex = (calendar.get(Calendar.DAY_OF_WEEK) - 2 + 7) % 7 // Convert to 0-6 (Mon-Sun)
                val dayName = daysOfWeek[dayIndex]

                pattern[dayName] = progress.totalStudyTime / 60  // Convert minutes to hours
            }

            pattern
        }
    }

}
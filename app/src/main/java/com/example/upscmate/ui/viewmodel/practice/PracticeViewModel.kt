package com.example.upscmate.ui.viewmodel.practice

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.repository.practice.IPracticeRepository
import com.example.upscmate.data.repository.practice.IQuestionRepository
import com.example.upscmate.data.repository.study.StudyProgressRepository
import com.example.upscmate.domain.model.practice.Practice
import com.example.upscmate.domain.model.practice.PracticeMode
import com.example.upscmate.domain.model.practice.PracticeSettings
import com.example.upscmate.domain.model.practice.PracticeStats
import com.example.upscmate.domain.model.practice.Question
import com.example.upscmate.domain.model.practice.QuestionDifficulty
import com.example.upscmate.domain.model.practice.SubjectPerformance
import com.example.upscmate.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PracticeUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val errorSource: ErrorSource? = null,
    val practiceStats: PracticeStats = PracticeStats(),
    val settings: PracticeSettings = PracticeSettings(
        defaultDifficulty = "Medium",
        questionsPerSession = 10,
        timePerQuestion = 2,
        showExplanations = true,
        enableSoundEffects = true
    ),
    val searchQuery: String = "",
    val selectedFilters: Set<String> = emptySet(),
    val subjectPerformances: Map<String, Float> = emptyMap(),
    val dailyStreak: Int = 0,
    val questionsAnswered: Int = 0,
    val accuracy: Float = 0f,
    val selectedCategory: String = "All",
    val retryCount: Int = 0
)

enum class ErrorSource {
    INITIAL_LOAD,
    SEARCH,
    PRACTICE_START,
    SETTINGS_UPDATE,
    STATS_REFRESH
}

sealed class PracticeEvent {
    data class UpdateSearchQuery(val query: String) : PracticeEvent()
    data class UpdateFilters(val filters: Set<String>) : PracticeEvent()
    data class UpdateSettings(val settings: PracticeSettings) : PracticeEvent()
    data class SelectCategory(val category: String) : PracticeEvent()
    data class StartPractice(val mode: PracticeMode, val difficulty: QuestionDifficulty? = null) : PracticeEvent()
    data class RetryOperation(val source: ErrorSource? = null) : PracticeEvent()
    object ClearFilters : PracticeEvent()
    object RefreshStats : PracticeEvent()
}

@HiltViewModel
class PracticeViewModel @Inject constructor(
    private val practiceRepository: IPracticeRepository,
    private val questionRepository: IQuestionRepository,
    private val studyProgressRepository: StudyProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PracticeUiState())
    val state: StateFlow<PracticeUiState> = _state.asStateFlow()

    private var _currentPractice by mutableStateOf<Practice?>(null)
    private val _searchResults = MutableStateFlow<List<Question>>(emptyList())
    val searchResults = _searchResults.asStateFlow()

    private val maxRetryAttempts = 3
    private val baseRetryDelayMs = 1000L // 1 second base delay

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorSource = ErrorSource.INITIAL_LOAD)
            
            try {
                // Load practice stats
                when (val result = practiceRepository.getPracticeStats()) {
                    is Resource.Success<PracticeStats> -> {
                        val stats = result.data
                        val performances = when (val perfResult = practiceRepository.getSubjectPerformances()) {
                            is Resource.Success<List<SubjectPerformance>> -> perfResult.data
                            is Resource.Error<List<SubjectPerformance>> -> emptyList()
                            is Resource.Loading<List<SubjectPerformance>> -> emptyList()
                            else -> emptyList()
                        }
                        
                        _state.value = _state.value.copy(
                            practiceStats = stats,
                            subjectPerformances = performances.associate { it.subjectName to it.performance },
                            dailyStreak = stats.dailyStreak,
                            questionsAnswered = stats.questionsAttempted,
                            accuracy = stats.accuracyRate,
                            error = null,
                            errorSource = null,
                            isLoading = false,
                            retryCount = 0
                        )
                    }
                    is Resource.Error<PracticeStats> -> {
                        _state.value = _state.value.copy(
                            error = result.message,
                            errorSource = ErrorSource.INITIAL_LOAD,
                            retryCount = _state.value.retryCount + 1,
                            isLoading = false
                        )
                        if (shouldAutoRetry()) {
                            retryWithBackoff()
                        }
                    }
                    is Resource.Loading<PracticeStats> -> {
                        // No need to show loading state for refresh
                    }
                    else -> {
                        // Handle unknown state
                        _state.value = _state.value.copy(
                            error = "Unknown result state",
                            errorSource = ErrorSource.INITIAL_LOAD,
                            retryCount = _state.value.retryCount + 1,
                            isLoading = false
                        )
                        if (shouldAutoRetry()) {
                            retryWithBackoff()
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("PracticeViewModel", "Error loading initial data", e)
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Failed to load practice data: ${e.message}",
                    errorSource = ErrorSource.INITIAL_LOAD,
                    retryCount = _state.value.retryCount + 1
                )
                if (shouldAutoRetry()) {
                    retryWithBackoff()
                }
            }
        }
    }

    fun onEvent(event: PracticeEvent) {
        when (event) {
            is PracticeEvent.UpdateSearchQuery -> {
                handleSearch(event.query)
            }
            is PracticeEvent.UpdateFilters -> {
                _state.value = _state.value.copy(selectedFilters = event.filters)
                refreshSearchResults()
            }
            is PracticeEvent.UpdateSettings -> {
                updateSettings(event.settings)
            }
            is PracticeEvent.SelectCategory -> {
                _state.value = _state.value.copy(selectedCategory = event.category)
            }
            is PracticeEvent.StartPractice -> {
                startPractice(event.mode, event.difficulty)
            }
            is PracticeEvent.RetryOperation -> {
                when (event.source) {
                    ErrorSource.INITIAL_LOAD -> loadInitialData()
                    ErrorSource.SEARCH -> handleSearch(_state.value.searchQuery)
                    ErrorSource.STATS_REFRESH -> refreshStats()
                    ErrorSource.SETTINGS_UPDATE -> updateSettings(_state.value.settings)
                    ErrorSource.PRACTICE_START -> {
                        val currentPractice = _currentPractice
                        if (currentPractice != null) {
                            startPractice(currentPractice.mode, currentPractice.difficulty)
                        } else {
                            // Default to custom practice if no existing practice
                            startPractice(PracticeMode.CUSTOM, null)
                        }
                    }
                    null -> loadInitialData() // Default to loading initial data if no source specified
                }
            }
            PracticeEvent.ClearFilters -> {
                _state.value = _state.value.copy(selectedFilters = emptySet())
                refreshSearchResults()
            }
            PracticeEvent.RefreshStats -> {
                refreshStats()
            }
        }
    }

    private fun handleSearch(query: String) {
        _state.value = _state.value.copy(
            searchQuery = query,
            isLoading = true,
            errorSource = ErrorSource.SEARCH
        )
        
        viewModelScope.launch {
            try {
                when (val result = questionRepository.searchQuestions(query, _state.value.selectedFilters)) {
                    is Resource.Success<List<Question>> -> {
                        _searchResults.value = result.data
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = null,
                            errorSource = null,
                            retryCount = 0
                        )
                    }
                    is Resource.Error<List<Question>> -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = result.message,
                            errorSource = ErrorSource.SEARCH,
                            retryCount = _state.value.retryCount + 1
                        )
                        if (shouldAutoRetry()) {
                            retryWithBackoff()
                        }
                    }
                    is Resource.Loading<List<Question>> -> {
                        // Already set loading state above
                    }
                    else -> {
                        // Handle unknown state
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = "Unknown result state",
                            errorSource = ErrorSource.SEARCH,
                            retryCount = _state.value.retryCount + 1
                        )
                        if (shouldAutoRetry()) {
                            retryWithBackoff()
                        }
                    }
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Search failed: ${e.message}",
                    errorSource = ErrorSource.SEARCH,
                    retryCount = _state.value.retryCount + 1
                )
                if (shouldAutoRetry()) {
                    retryWithBackoff()
                }
            }
        }
    }

    private fun refreshSearchResults() {
        if (_state.value.searchQuery.isNotEmpty()) {
            handleSearch(_state.value.searchQuery)
        }
    }

    private fun updateSettings(settings: PracticeSettings) {
        viewModelScope.launch {
            try {
                when (val result = practiceRepository.updateSettings(settings)) {
                    is Resource.Success<PracticeSettings> -> {
                        _state.value = _state.value.copy(
                            settings = settings,
                            error = null,
                            errorSource = null,
                            retryCount = 0
                        )
                    }
                    is Resource.Error<PracticeSettings> -> {
                        _state.value = _state.value.copy(
                            error = result.message,
                            errorSource = ErrorSource.SETTINGS_UPDATE,
                            retryCount = _state.value.retryCount + 1
                        )
                        if (shouldAutoRetry()) {
                            retryWithBackoff()
                        }
                    }
                    is Resource.Loading<PracticeSettings> -> {
                        // No need to handle loading state for settings update
                    }
                    else -> {
                        // Handle unknown state
                        _state.value = _state.value.copy(
                            error = "Unknown result state",
                            errorSource = ErrorSource.SETTINGS_UPDATE,
                            retryCount = _state.value.retryCount + 1
                        )
                        if (shouldAutoRetry()) {
                            retryWithBackoff()
                        }
                    }
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = "Failed to update settings: ${e.message}",
                    errorSource = ErrorSource.SETTINGS_UPDATE,
                    retryCount = _state.value.retryCount + 1
                )
                if (shouldAutoRetry()) {
                    retryWithBackoff()
                }
            }
        }
    }

    private fun startPractice(mode: PracticeMode, difficulty: QuestionDifficulty? = null) {
        _state.value = _state.value.copy(isLoading = true, errorSource = ErrorSource.PRACTICE_START)
        viewModelScope.launch {
            
            try {
                val result = when (mode) {
                    PracticeMode.DAILY -> practiceRepository.startDailyPractice()
                    PracticeMode.CUSTOM -> practiceRepository.startCustomPractice(
                        questionsPerSession = _state.value.settings.questionsPerSession,
                        difficulty = difficulty ?: QuestionDifficulty.fromString(
                            _state.value.settings.defaultDifficulty
                        )
                    )
                    PracticeMode.MOCK -> practiceRepository.startMockTest(
                        difficulty = difficulty ?: QuestionDifficulty.fromString(
                            _state.value.settings.defaultDifficulty
                        )
                    )
                }

                when (result) {
                    is Resource.Success<Practice> -> {
                        _currentPractice = result.data
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = null,
                            errorSource = null,
                            retryCount = 0
                        )
                    }
                    is Resource.Error<Practice> -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = result.message,
                            errorSource = ErrorSource.PRACTICE_START,
                            retryCount = _state.value.retryCount + 1
                        )
                        if (shouldAutoRetry()) {
                            retryWithBackoff()
                        }
                    }
                    is Resource.Loading<Practice> -> {
                        // Already set loading state above
                    }
                    else -> {
                        // Handle unknown state
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = "Unknown result state",
                            errorSource = ErrorSource.PRACTICE_START,
                            retryCount = _state.value.retryCount + 1
                        )
                        if (shouldAutoRetry()) {
                            retryWithBackoff()
                        }
                    }
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Failed to start practice: ${e.message}",
                    errorSource = ErrorSource.PRACTICE_START,
                    retryCount = _state.value.retryCount + 1
                )
                if (shouldAutoRetry()) {
                    retryWithBackoff()
                }
            }
        }
    }

    private fun refreshStats() {
        _state.value = _state.value.copy(isLoading = true, errorSource = ErrorSource.STATS_REFRESH)
        viewModelScope.launch {
            try {
                when (val result = practiceRepository.getPracticeStats()) {
                    is Resource.Success<PracticeStats> -> {
                        val stats = result.data
                        val performances = when (val perfResult = practiceRepository.getSubjectPerformances()) {
                            is Resource.Success<List<SubjectPerformance>> -> perfResult.data
                            is Resource.Error<List<SubjectPerformance>> -> emptyList()
                            is Resource.Loading<List<SubjectPerformance>> -> emptyList()
                            else -> emptyList()
                        }
                        
                       _state.value = _state.value.copy(
                           practiceStats = stats,
                           subjectPerformances = performances.associate { it.subjectName to it.performance },
                           dailyStreak = stats.dailyStreak,
                           questionsAnswered = stats.questionsAttempted,
                           accuracy = stats.accuracyRate,
                           error = null,
                           errorSource = null,
                           isLoading = false,
                           retryCount = 0
                       )
                    }
                    is Resource.Error<PracticeStats> -> {
                        _state.value = _state.value.copy(
                            error = result.message,
                            errorSource = ErrorSource.STATS_REFRESH,
                            retryCount = _state.value.retryCount + 1
                        )
                        if (shouldAutoRetry()) {
                            retryWithBackoff()
                        }
                    }
                    is Resource.Loading<PracticeStats> -> {
                        // No need to show loading state for refresh
                    }
                    else -> {
                        // Handle unknown state
                        _state.value = _state.value.copy(
                            error = "Unknown result state",
                            errorSource = ErrorSource.STATS_REFRESH,
                            retryCount = _state.value.retryCount + 1
                        )
                        if (shouldAutoRetry()) {
                            retryWithBackoff()
                        }
                    }
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = "Failed to refresh stats: ${e.message}",
                    errorSource = ErrorSource.STATS_REFRESH,
                    retryCount = _state.value.retryCount + 1
                )
                if (shouldAutoRetry()) {
                    retryWithBackoff()
                }
            }
        }
    }

    fun getCurrentPractice(): Practice? = _currentPractice

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    /**
     * Determines if a retry should be attempted automatically based on retry count and error type
     */
    fun shouldAutoRetry(): Boolean {
        val currentState = _state.value
        // Only auto-retry for network or temporary errors, and if we haven't exceeded max retries
        return currentState.retryCount < maxRetryAttempts && 
              (currentState.error?.contains("network", ignoreCase = true) == true ||
               currentState.error?.contains("timeout", ignoreCase = true) == true ||
               currentState.error?.contains("connection", ignoreCase = true) == true)
    }
   
    /**
     * Calculates the delay for exponential backoff retry
     */
    fun getRetryDelayMs(): Long {
        // Exponential backoff: delay = base_delay * 2^retry_count
        val retryCount = _state.value.retryCount.coerceAtMost(5) // Prevent overflow
        return baseRetryDelayMs * (1L shl retryCount)
    }
   
    /**
     * Retries the last failed operation with exponential backoff if appropriate
     */
    fun retryWithBackoff() {
        val currentState = _state.value
        val errorSource = currentState.errorSource ?: return
       
        viewModelScope.launch {
            // Apply exponential backoff
            val delayMs = getRetryDelayMs()
            kotlinx.coroutines.delay(delayMs)
           
            // Dispatch retry event
            onEvent(PracticeEvent.RetryOperation(errorSource))
        }
    }
   
    /**
     * Get a user-friendly error message from the technical error
     */
    fun getUserFriendlyErrorMessage(): String {
       val error = _state.value.error ?: return "An unknown error occurred"
       
       return when {
           error.contains("network", ignoreCase = true) || 
           error.contains("connection", ignoreCase = true) || 
           error.contains("timeout", ignoreCase = true) -> 
               "Network connection issue. Please check your internet connection and try again."
               
           error.contains("not found", ignoreCase = true) -> 
               "The requested resource could not be found. Please try a different query."
               
           error.contains("permission", ignoreCase = true) || 
           error.contains("unauthorized", ignoreCase = true) || 
           error.contains("access", ignoreCase = true) -> 
               "You don't have permission to access this feature. Please log in again or contact support."
               
           error.contains("service", ignoreCase = true) || 
           error.contains("server", ignoreCase = true) -> 
               "The service is currently unavailable. Please try again later."
               
           _state.value.retryCount > 0 -> 
               "Still having trouble? Our servers might be busy. Please try again in a few moments."
               
           else -> error
       }
   }
   
   /**
    * Check if the error is a network-related error
    */
   fun isNetworkError(): Boolean {
       val error = _state.value.error ?: return false
       return error.contains("network", ignoreCase = true) || 
              error.contains("connection", ignoreCase = true) || 
              error.contains("timeout", ignoreCase = true) ||
              error.contains("server", ignoreCase = true)
   }
}
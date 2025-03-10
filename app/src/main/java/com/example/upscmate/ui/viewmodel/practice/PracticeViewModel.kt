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
    val selectedCategory: String = "All"
)

sealed class PracticeEvent {
    data class UpdateSearchQuery(val query: String) : PracticeEvent()
    data class UpdateFilters(val filters: Set<String>) : PracticeEvent()
    data class UpdateSettings(val settings: PracticeSettings) : PracticeEvent()
    data class SelectCategory(val category: String) : PracticeEvent()
    data class StartPractice(val mode: PracticeMode, val difficulty: QuestionDifficulty? = null) : PracticeEvent()
    object ClearFilters : PracticeEvent()
    object RetryFailedOperation : PracticeEvent()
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

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            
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
                            subjectPerformances = performances.associate { it.subject to it.performance },
                            dailyStreak = stats.dailyStreak,
                            questionsAnswered = stats.questionsAnswered,
                            accuracy = stats.accuracy,
                            error = null,
                            isLoading = false
                        )
                    }
                    is Resource.Error<PracticeStats> -> {
                        _state.value = _state.value.copy(
                            error = result.message,
                            isLoading = false
                        )
                    }
                    is Resource.Loading<PracticeStats> -> {
                        // No need to show loading state for refresh
                    }
                    else -> {
                        // Handle unknown state
                        _state.value = _state.value.copy(
                            error = "Unknown result state",
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e("PracticeViewModel", "Error loading initial data", e)
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Failed to load practice data: ${e.message}"
                )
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
            PracticeEvent.ClearFilters -> {
                _state.value = _state.value.copy(selectedFilters = emptySet())
                refreshSearchResults()
            }
            PracticeEvent.RetryFailedOperation -> {
                loadInitialData()
            }
            PracticeEvent.RefreshStats -> {
                refreshStats()
            }
        }
    }

    private fun handleSearch(query: String) {
        _state.value = _state.value.copy(
            searchQuery = query,
            isLoading = true
        )
        
        viewModelScope.launch {
            try {
                when (val result = questionRepository.searchQuestions(query, _state.value.selectedFilters)) {
                    is Resource.Success<List<Question>> -> {
                        _searchResults.value = result.data
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = null
                        )
                    }
                    is Resource.Error<List<Question>> -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                    is Resource.Loading<List<Question>> -> {
                        // Already set loading state above
                    }
                    else -> {
                        // Handle unknown state
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = "Unknown result state"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Search failed: ${e.message}"
                )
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
                            error = null
                        )
                    }
                    is Resource.Error<PracticeSettings> -> {
                        _state.value = _state.value.copy(
                            error = result.message
                        )
                    }
                    is Resource.Loading<PracticeSettings> -> {
                        // No need to handle loading state for settings update
                    }
                    else -> {
                        // Handle unknown state
                        _state.value = _state.value.copy(
                            error = "Unknown result state"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = "Failed to update settings: ${e.message}"
                )
            }
        }
    }

    private fun startPractice(mode: PracticeMode, difficulty: QuestionDifficulty? = null) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            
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
                            error = null
                        )
                    }
                    is Resource.Error<Practice> -> {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                    is Resource.Loading<Practice> -> {
                        // Already set loading state above
                    }
                    else -> {
                        // Handle unknown state
                        _state.value = _state.value.copy(
                            isLoading = false,
                            error = "Unknown result state"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Failed to start practice: ${e.message}"
                )
            }
        }
    }

    private fun refreshStats() {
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
                            subjectPerformances = performances.associate { it.subject to it.performance },
                            dailyStreak = stats.dailyStreak,
                            questionsAnswered = stats.questionsAnswered,
                            accuracy = stats.accuracy,
                            error = null
                        )
                    }
                    is Resource.Error<PracticeStats> -> {
                        _state.value = _state.value.copy(
                            error = result.message
                        )
                    }
                    is Resource.Loading<PracticeStats> -> {
                        // No need to show loading state for refresh
                    }
                    else -> {
                        // Handle unknown state
                        _state.value = _state.value.copy(
                            error = "Unknown result state"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = "Failed to refresh stats: ${e.message}"
                )
            }
        }
    }

    fun getCurrentPractice(): Practice? = _currentPractice

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
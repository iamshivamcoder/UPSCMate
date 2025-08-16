package com.example.upscmate.ui.viewmodel.syllabus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.model.syllabus.RecommendedTopic
import com.example.upscmate.data.model.syllabus.SyllabusRecommendation
import com.example.upscmate.domain.usecase.ai.GetSyllabusRecommendationsUseCase
import com.example.upscmate.domain.usecase.ai.SyllabusRecommendationParams
import com.example.upscmate.data.model.Result // Changed import
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class SyllabusRecommendationViewModel @Inject constructor(
    private val getSyllabusRecommendationsUseCase: GetSyllabusRecommendationsUseCase
) : ViewModel() {

    // UI states
    sealed class RecommendationState {
        object Initial : RecommendationState()
        object Loading : RecommendationState()
        data class Success(val recommendations: SyllabusRecommendation) : RecommendationState()
        data class Error(val message: String) : RecommendationState()
    }

    private val _recommendationState = MutableStateFlow<RecommendationState>(RecommendationState.Initial)
    val recommendationState: StateFlow<RecommendationState> = _recommendationState.asStateFlow()

    private val _examDate = MutableStateFlow<String?>(null)
    val examDate: StateFlow<String?> = _examDate.asStateFlow()

    fun updateExamDate(date: String?) {
        _examDate.value = date
    }

    fun getRecommendations() {
        _recommendationState.value = RecommendationState.Loading

        viewModelScope.launch {
            try {
                val completedTopics = listOf("Indian Polity", "Ancient History", "Geography")
                val upcomingTopics = listOf(
                    "Economics",
                    "Modern History",
                    "International Relations",
                    "Environment",
                    "Science and Technology"
                )
                
                val params = SyllabusRecommendationParams(
                    completedTopics = completedTopics,
                    upcomingTopics = upcomingTopics,
                    examDate = _examDate.value
                )

                when (val result = getSyllabusRecommendationsUseCase.invoke(params)) {
                    is Result.Success -> {
                        // TODO: Process result.data instead of mock data for actual recommendations
                        val mockRecommendation = SyllabusRecommendation(
                            strengthAreas = completedTopics.take(3),
                            recommendedTopics = upcomingTopics.take(5).mapIndexed { index, topic ->
                            RecommendedTopic(
                                    name = topic,
                                    reason = "Important for UPSC exam preparation (Priority ${index + 1})"
                                )
                            },
                            studyStrategy = "Focus on completing core topics first, then move to advanced topics.",
                            topicConnections = "Connect Indian history with geography concepts for better retention."
                        )
                        
                        _recommendationState.value = RecommendationState.Success(mockRecommendation)
                        
                        Timber.d("AI Response for syllabus recommendations: ${result.data}")
                    }
                    is Result.Error -> {
                        _recommendationState.value = RecommendationState.Error(
                            result.exception.message ?: "Unknown error getting syllabus recommendations" // Access exception.message
                        )
                        Timber.e(result.exception, "Error getting syllabus recommendations")
                    }
                    is Result.Loading -> {
                        _recommendationState.value = RecommendationState.Loading
                    }
                }
            } catch (e: Exception) {
                _recommendationState.value = RecommendationState.Error(
                    e.message ?: "An unexpected error occurred"
                )
                Timber.e(e, "Unexpected error during syllabus recommendation generation")
            }
        }
    }

    fun clearState() {
        _recommendationState.value = RecommendationState.Initial
        _examDate.value = null
    }
}
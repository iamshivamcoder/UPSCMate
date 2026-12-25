package com.example.upscmate.ui.viewmodel.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.model.Result
import com.example.upscmate.domain.repository.AIRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class SummarizerUiState(
    val inputText: String = "",
    val summaryText: String = "",
    val examInsights: String = "",
    val relatedTopics: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val summaryLength: String = "Medium",
    val error: String? = null
)

internal data class ParsedSummaryResponse(
    val summary: String,
    val examInsights: String,
    val relatedTopics: List<String>
)

internal fun parseSummarizerResponse(fullResponse: String): ParsedSummaryResponse {
    val summaryPattern =
        "SUMMARY:(.*?)(?:EXAM INSIGHTS:|RELATED TOPICS:|$)".toRegex(setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    val insightsPattern =
        "EXAM INSIGHTS:(.*?)(?:RELATED TOPICS:|$)".toRegex(setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    val topicsPattern =
        "RELATED TOPICS:(.*?)$".toRegex(setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))

    val summary = summaryPattern.find(fullResponse)?.groupValues?.get(1)?.trim()
        ?.takeIf { it.isNotEmpty() } ?: fullResponse.trim()
    val examInsights = insightsPattern.find(fullResponse)?.groupValues?.get(1)?.trim().orEmpty()
    val topicsText = topicsPattern.find(fullResponse)?.groupValues?.get(1)?.trim().orEmpty()
    val topics = topicsText.split("\n")
        .map { it.trim().removePrefix("- ").removePrefix("* ").trim() }
        .filter { it.isNotEmpty() }

    return ParsedSummaryResponse(
        summary = summary,
        examInsights = examInsights,
        relatedTopics = topics
    )
}

@HiltViewModel
class SummarizerViewModel @Inject constructor(
    private val aiRepository: AIRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SummarizerUiState())
    val uiState: StateFlow<SummarizerUiState> = _uiState.asStateFlow()

    fun updateInputText(text: String) {
        _uiState.value = _uiState.value.copy(inputText = text)
    }

    fun updateSummaryLength(length: String) {
        _uiState.value = _uiState.value.copy(summaryLength = length)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun summarizeText() {
        val currentState = _uiState.value
        if (currentState.inputText.isBlank()) {
            _uiState.value = currentState.copy(error = "Please enter some text to summarize")
            return
        }

        _uiState.value = currentState.copy(
            isLoading = true,
            summaryText = "",
            examInsights = "",
            relatedTopics = emptyList(),
            error = null
        )

        viewModelScope.launch {
            try {
                val detailLevel = when (currentState.summaryLength) {
                    "Short" -> "Create a brief summary focusing only on the most essential key points. Keep it very concise."
                    "Detailed" -> "Create a comprehensive summary that covers all major points and important details, while still being more concise than the original."
                    else -> "Create a balanced summary that covers the key points and important details with moderate depth."
                }

                val prompt = """
                    As a UPSC exam coach, create a ${currentState.summaryLength.lowercase()} summary of the following text.
                    $detailLevel
                    
                    The summary should:
                    - Highlight the key points and main ideas
                    - Organize information in a logical structure
                    - Include relevant facts, dates, and concepts important for UPSC exams
                    - Be clear and easy to understand
                    - Include exam-oriented insights for Prelims, Mains, and Optional papers where relevant
                    
                    Additionally, suggest 3-5 related topics that would be valuable for deeper study.
                    
                    Format your response as follows:
                    
                    SUMMARY:
                    [Your summary here]
                    
                    EXAM INSIGHTS:
                    [Brief insights about how this content applies to different UPSC exams]
                    
                    RELATED TOPICS:
                    [List of 3-5 related topics for further study]
                    
                    Text to summarize:
                    ${currentState.inputText}
                """.trimIndent()

                val result = aiRepository.askUPSCQuestion(prompt)
                when (result) {
                    is Result.Success -> {
                        val parsed = parseSummarizerResponse(result.data)
                        val combinedSummary = if (parsed.examInsights.isNotBlank()) {
                            "${parsed.summary}\n\nExam Insights:\n${parsed.examInsights}"
                        } else {
                            parsed.summary
                        }

                        _uiState.value = _uiState.value.copy(
                            summaryText = combinedSummary,
                            examInsights = parsed.examInsights,
                            relatedTopics = parsed.relatedTopics,
                            isLoading = false
                        )
                    }
                    is Result.Error -> {
                        _uiState.value = _uiState.value.copy(
                            error = "Error: ${result.exception.message}",
                            isLoading = false
                        )
                    }
                    else -> {
                        _uiState.value = _uiState.value.copy(
                            error = "An unexpected error occurred",
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error summarizing text")
                _uiState.value = _uiState.value.copy(
                    error = "Error: ${e.message ?: "Unknown error occurred"}",
                    isLoading = false
                )
            }
        }
    }
}

package com.example.upscmate.ui.viewmodel.practice

import timber.log.Timber
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.domain.model.mocktest.MockTest
import com.example.upscmate.data.database.entity.practice.MockTestEntity
import com.example.upscmate.domain.repository.MockTestRepository
import com.example.upscmate.domain.usecase.practice.CreateMockTestUseCase
import com.example.upscmate.domain.usecase.practice.EvaluateMockTestUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject
import kotlin.math.roundToInt
import com.example.upscmate.domain.model.practice.Question as DomainQuestion

sealed interface MockTestUiState {
    data object Initial : MockTestUiState
    data object Loading : MockTestUiState
    data class InProgress(
        val mockTest: MockTest? = null,
        val questions: List<DomainQuestion>,
        val currentQuestionIndex: Int = 0,
        val answers: Map<Int, Int> = emptyMap(),
        val timeRemaining: Int = 0,
        val startTime: Long = System.currentTimeMillis(),
        val showAnswers: Boolean = false,
        val questionTimings: MutableMap<Int, Long> = mutableMapOf(), 
        val currentQuestionStartTime: Long = System.currentTimeMillis() 
    ) : MockTestUiState
    data class Completed(val result: MockTestResult) : MockTestUiState
    data class Error(val message: String) : MockTestUiState
}

data class MockTestResult(
    val id: Long,
    val title: String,
    val score: Int,
    val totalMarks: Int,
    val correctAnswers: Int,
    val wrongAnswers: Int,
    val unattempted: Int,
    val timeTaken: Long,  
    val accuracy: Float,   
    val subjectWisePerformance: Map<String, Float>? = null,
    val difficultyWiseAccuracy: Map<String, Float>? = null,
    val averageTimePerQuestion: Float? = null
)

@HiltViewModel
class MockTestViewModel @Inject constructor(
    private val createMockTestUseCase: CreateMockTestUseCase,
    private val evaluateMockTestUseCase: EvaluateMockTestUseCase,
    private val mockTestRepository: MockTestRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<MockTestUiState>(MockTestUiState.Initial)
    val uiState: StateFlow<MockTestUiState> = _uiState.asStateFlow()

    fun startTest(difficulty: String) {
        val current = _uiState.value
        if (current is MockTestUiState.InProgress &&
            current.mockTest?.entity?.difficulty.equals(difficulty, ignoreCase = true)
        ) {
            return
        }
        viewModelScope.launch {
            _uiState.value = MockTestUiState.Loading
            
            try {
                // Create a new mock test based on difficulty
                val duration = when (difficulty.lowercase()) {
                    "easy" -> 30L
                    "medium" -> 60L
                    else -> 90L
                }
                
                val totalQuestions = when (difficulty.lowercase()) {
                    "easy" -> 10
                    "medium" -> 20
                    else -> 30
                }

                val newTestEntity = MockTestEntity(
                    title = "$difficulty Mock Test",
                    description = "A mock test with $totalQuestions questions",
                    duration = duration,
                    totalQuestions = totalQuestions,
                    marksPerQuestion = 2,
                    negativeMarking = 0.33f,
                    difficulty = difficulty.uppercase(),
                    instructionsHtml = generateInstructions(difficulty, totalQuestions, duration),
                    passingPercentage = 35f,
                    timePerQuestion = 2,
                    createdAt = Date(),
                    updatedAt = Date(),
                    startedAt = Date()
                )

                val newTest = MockTest(entity = newTestEntity)

                // Get test ID based on difficulty
                val existingTests = mockTestRepository.getAllMockTests().first()
                val existingTest =
                    existingTests.find { it.entity.difficulty == difficulty.uppercase() }
                
                // Use existingTest.id if exists, or default to 1L
                val testId = if (existingTest != null) existingTest.entity.id else 1L
                
                // Load questions from the database
                val questions = mockTestRepository.getMockTestQuestions(testId).first()
                
                // If we have questions in the database, use them
                val formattedQuestions = questions.map { entity ->
                    DomainQuestion(
                        id = entity.entity.id.toString(),
                        index = entity.entity.orderNumber - 1,
                        text = entity.entity.questionText,
                        options = entity.entity.options,
                        correctOptionIndex = entity.entity.correctOptionIndex,
                        explanation = entity.entity.explanation,
                        topicId = entity.entity.externalQuestionId ?: 1L,
                        difficulty = when (entity.entity.difficulty.uppercase()) {
                            "EASY" -> 1
                            "MEDIUM" -> 2
                            "HARD" -> 3
                            else -> 2
                        },
                        topic = entity.entity.topic
                    )
                }
                
                // Fallback to generated questions if database is empty
                val finalQuestions = if (formattedQuestions.isNotEmpty()) {
                    formattedQuestions
                } else {
                    println("DEBUG: No questions found in database for $difficulty difficulty, using generated questions")
                    generateSampleQuestions(totalQuestions)
                }
                
                _uiState.value = MockTestUiState.InProgress(
                    mockTest = newTest,
                    questions = finalQuestions,
                    timeRemaining = (duration * 60).toInt() // Convert to seconds
                )
                
                // For debugging - print the number of questions loaded
                println("DEBUG: Loaded ${finalQuestions.size} questions for $difficulty difficulty")
                
            } catch (e: Exception) {
                // Print the error for debugging
                println("DEBUG: Error in startTest: ${e.message}")
                Timber.e(e, "Exception caught")
                
                _uiState.value = MockTestUiState.Error("Error: ${e.message}")
            }
        }
    }

    fun answerQuestion(questionIndex: Int, optionIndex: Int) {
        val currentState = _uiState.value as? MockTestUiState.InProgress ?: return
        val newAnswers = currentState.answers + (questionIndex to optionIndex)
        _uiState.value = currentState.copy(answers = newAnswers)
    }

    fun moveToNextQuestion() {
        val currentState = _uiState.value as? MockTestUiState.InProgress ?: return
        if (currentState.currentQuestionIndex < currentState.questions.size - 1) {
            // Update timing for current question before moving
            val timeSpent = System.currentTimeMillis() - currentState.currentQuestionStartTime
            val updatedTimings = currentState.questionTimings.toMutableMap()
            updatedTimings[currentState.currentQuestionIndex] = timeSpent

            _uiState.value = currentState.copy(
                currentQuestionIndex = currentState.currentQuestionIndex + 1,
                currentQuestionStartTime = System.currentTimeMillis(),
                questionTimings = updatedTimings
            )
        }
    }

    fun moveToPreviousQuestion() {
        val currentState = _uiState.value as? MockTestUiState.InProgress ?: return
        if (currentState.currentQuestionIndex > 0) {
            // Update timing for current question before moving
            val timeSpent = System.currentTimeMillis() - currentState.currentQuestionStartTime
            val updatedTimings = currentState.questionTimings.toMutableMap()
            updatedTimings[currentState.currentQuestionIndex] = timeSpent

            _uiState.value = currentState.copy(
                currentQuestionIndex = currentState.currentQuestionIndex - 1,
                currentQuestionStartTime = System.currentTimeMillis(),
                questionTimings = updatedTimings
            )
        }
    }

    fun updateQuestionIndex(index: Int) {
        val currentState = _uiState.value as? MockTestUiState.InProgress ?: return
        if (index in 0 until currentState.questions.size) {
            // Update timing for current question before moving
            val timeSpent = System.currentTimeMillis() - currentState.currentQuestionStartTime
            val updatedTimings = currentState.questionTimings.toMutableMap()
            updatedTimings[currentState.currentQuestionIndex] = timeSpent

            _uiState.value = currentState.copy(
                currentQuestionIndex = index,
                currentQuestionStartTime = System.currentTimeMillis(),
                questionTimings = updatedTimings
            )
        }
    }

    fun submitTest() {
        val currentState = _uiState.value as? MockTestUiState.InProgress ?: return
        val mockTest = currentState.mockTest ?: return
        
        viewModelScope.launch {
            try {
                // Calculate score, accuracy etc. locally
                var correctCount = 0
                var wrongCount = 0
                
                // Track performance by subject and difficulty
                val subjectPerformance = mutableMapOf<String, MutableList<Boolean>>()
                val difficultyPerformance = mutableMapOf<String, MutableList<Boolean>>()
                val questionTimes = mutableListOf<Long>()
                
                // Use the actual correct answers from our loaded questions
                currentState.answers.forEach { (questionIndex, userAnswer) ->
                    val question = currentState.questions[questionIndex]
                    val correctAnswer = question.correctOptionIndex
                    val isCorrect = userAnswer == correctAnswer
                    
                    // Track subject-wise performance
                    val subject = if (question.topic.isNullOrEmpty()) "General" else question.topic
                    subjectPerformance.getOrPut(subject) { mutableListOf() }.add(isCorrect)
                    
                    // Track difficulty-wise performance
                    val difficulty = when (question.difficulty) {
                        1 -> "EASY"
                        2 -> "MEDIUM"
                        else -> "HARD"
                    }
                    difficultyPerformance.getOrPut(difficulty) { mutableListOf() }.add(isCorrect)
                    
                    if (isCorrect) {
                        correctCount++
                    } else {
                        wrongCount++
                    }
                    
                    // Add time taken for this question
                    val timeSpent = currentState.questionTimings[questionIndex] ?: 0L
                    questionTimes.add(timeSpent)
                }
                
                val unattemptedCount = currentState.questions.size - (correctCount + wrongCount)
                val score =
                    (correctCount * mockTest.entity.marksPerQuestion) - (wrongCount * mockTest.entity.marksPerQuestion * mockTest.entity.negativeMarking).roundToInt()
                val totalMarks = currentState.questions.size * mockTest.entity.marksPerQuestion
                val accuracy = if (correctCount + wrongCount > 0) {
                    (correctCount.toFloat() / (correctCount + wrongCount)) * 100
                } else 0f
                
                // Calculate time taken in minutes
                val timeElapsed = System.currentTimeMillis() - currentState.startTime
                val timeTakenMinutes = timeElapsed / (1000 * 60)
                
                // Calculate average time per question
                val averageTimePerQuestion = if (questionTimes.isNotEmpty()) {
                    questionTimes.average().toFloat()
                } else 0f
                
                // Calculate subject-wise accuracy
                val subjectWiseAccuracy = subjectPerformance.mapValues { (_, attempts) ->
                    if (attempts.isNotEmpty()) {
                        attempts.count { it }.toFloat() / attempts.size * 100
                    } else 0f
                }
                
                // Calculate difficulty-wise accuracy
                val difficultyWiseAccuracy = difficultyPerformance.mapValues { (_, attempts) ->
                    if (attempts.isNotEmpty()) {
                        attempts.count { it }.toFloat() / attempts.size * 100
                    } else 0f
                }
                
                // In a real implementation, update the mock test in the database
                // Get evaluation result (not used yet but might be useful in future)
                @Suppress("UNUSED_VARIABLE") val evaluationResult =
                    evaluateMockTestUseCase(mockTest.entity.id).getOrNull()
                
                // Update UI state with results
                val result = MockTestResult(
                    id = mockTest.entity.id,
                    title = mockTest.entity.title,
                    score = score,
                    totalMarks = totalMarks,
                    correctAnswers = correctCount,
                    wrongAnswers = wrongCount,
                    unattempted = unattemptedCount,
                    timeTaken = timeTakenMinutes,
                    accuracy = accuracy,
                    subjectWisePerformance = subjectWiseAccuracy,
                    difficultyWiseAccuracy = difficultyWiseAccuracy,
                    averageTimePerQuestion = averageTimePerQuestion
                )
                
                _uiState.value = MockTestUiState.Completed(result)
            } catch (e: Exception) {
                _uiState.value = MockTestUiState.Error("Error submitting test: ${e.message}")
            }
        }
    }

    fun updateTimeRemaining(timeRemaining: Int) {
        val currentState = _uiState.value as? MockTestUiState.InProgress ?: return
        _uiState.value = currentState.copy(timeRemaining = timeRemaining)
        
        // Auto-submit when time runs out
        if (timeRemaining <= 0) {
            submitTest()
        }
    }
    
    fun toggleShowAnswers() {
        val currentState = _uiState.value as? MockTestUiState.InProgress ?: return
        _uiState.value = currentState.copy(showAnswers = !currentState.showAnswers)
    }
    
    // Helper function to generate sample questions for demo purposes
    private fun generateSampleQuestions(count: Int): List<DomainQuestion> {
        val questions = listOf(
            DomainQuestion(
                id = "1",
                index = 0,
                text = "Consider the following statements:\n1. Aadhaar metadata cannot be stored for more than three months.\n2. State cannot enter into any contract with private corporations for sharing of Aadhaar data.\n3. Aadhaar is mandatory for obtaining insurance products.\n4. Aadhaar is mandatory for getting benefits funded out of the Consolidated Fund of India.\nWhich of the statements given above is/are correct?",
                options = listOf(
                    "1 and 4 only",
                    "2 and 4 only",
                    "3 only",
                    "1, 2 and 3 only"
                ),
                correctOptionIndex = 1,
                topicId = 1L,
                difficulty = 2,
                topic = "Polity",
                explanation = "Supreme Court had ruled that Aadhaar metadata can not be stored for more than six months."
            ),
            DomainQuestion(
                id = "2",
                index = 1,
                text = "Rajya Sabha has equal powers with Lok Sabha in",
                options = listOf(
                    "the matter of creating new All India Services",
                    "amending the Constitution",
                    "the removal of the government",
                    "making cut motions"
                ),
                correctOptionIndex = 1,
                topicId = 1L,
                difficulty = 2,
                topic = "Polity",
                explanation = "Rajya Sabha has equal powers with Lok Sabha in the amendment of the constitutional bill."
            ),
            DomainQuestion(
                id = "3",
                index = 2,
                text = "With reference to the funds under Members of Parliament Local Area Development Scheme (MPLADS), which of the following statements are correct?",
                options = listOf(
                    "1 and 2 only",
                    "3 and 4 only",
                    "1, 2 and 3 only",
                    "1, 2 and 4 only"
                ),
                correctOptionIndex = 3,
                topicId = 1L,
                difficulty = 2,
                topic = "Polity",
                explanation = "All works to meet locally felt infrastructure and development needs."
            )
        )
        
        return if (count <= questions.size) {
            questions.subList(0, count)
        } else {
            questions
        }
    }
    
    private fun generateInstructions(difficulty: String, totalQuestions: Int, duration: Long): String {
        return """
            <h2>Test Instructions</h2>
            <ul>
                <li>This is a <strong>$difficulty level</strong> mock test.</li>
                <li>Total questions: $totalQuestions</li>
                <li>Time allowed: $duration minutes</li>
                <li>Marks per question: 2</li>
            </ul>
        """.trimIndent()
    }
}
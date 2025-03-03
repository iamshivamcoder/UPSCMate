package com.example.upscmate.ui.viewmodel.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.dao.mocktest.MockTestDao
import com.example.upscmate.data.database.entity.practice.mocktest.MockTestEntity
import com.example.upscmate.domain.mapper.practice.MockTestMapper
import com.example.upscmate.domain.model.practice.MockTest
import com.example.upscmate.domain.model.practice.Question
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

sealed interface MockTestUiState {
    data object Initial : MockTestUiState
    data object Loading : MockTestUiState
    data class InProgress(
        val mockTest: MockTest? = null,
        val questions: List<com.example.upscmate.domain.model.practice.Question>,
        val currentQuestionIndex: Int = 0,
        val answers: Map<Int, Int> = emptyMap(),
        val timeRemaining: Int = 0,
        val startTime: Long = System.currentTimeMillis(),
        val showAnswers: Boolean = false
    ) : MockTestUiState
    data class Completed(val result: MockTestResult) : MockTestUiState
    data class Error(val message: String) : MockTestUiState
}

data class Question(
    val index: Int,
    val text: String,
    val options: List<String>,
    val selectedOption: Int? = null
)

data class MockTestResult(
    val id: Long,
    val title: String,
    val score: Int,
    val totalMarks: Int,
    val correctAnswers: Int,
    val wrongAnswers: Int,
    val unattempted: Int,
    val timeTaken: Long,  // in minutes
    val accuracy: Float,   // percentage
    val subjectWisePerformance: Map<String, Float>? = null,
    val difficultyWiseAccuracy: Map<String, Float>? = null,
    val averageTimePerQuestion: Float? = null
)

@HiltViewModel
class MockTestViewModel @Inject constructor(
    private val createMockTestUseCase: CreateMockTestUseCase,
    private val evaluateMockTestUseCase: EvaluateMockTestUseCase,
    private val mockTestDao: MockTestDao,
    private val mockTestMapper: MockTestMapper
) : ViewModel() {

    private val _uiState = MutableStateFlow<MockTestUiState>(MockTestUiState.Initial)
    val uiState: StateFlow<MockTestUiState> = _uiState.asStateFlow()

    fun startTest(difficulty: String) {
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
                
                val newTest = MockTest(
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
                    startedAt = Date()
                )
                
                // Get test ID based on difficulty
                val existingTests = mockTestDao.getAllMockTests().first()
                val existingTest = existingTests.find { it.difficulty == difficulty.uppercase() }
                
                val testId = existingTest?.id ?: 1L
                
                // Load questions from the database
                val dbQuestions = mockTestDao.getMockTestQuestions(testId).first()
                
                // If we have questions in the database, use them
                val questions = if (dbQuestions.isNotEmpty()) {
                    dbQuestions.map { entity ->
                        Question(
                            index = entity.orderNumber - 1,
                            text = entity.questionText,
                            options = entity.options,
                            correctOptionIndex = entity.correctOptionIndex,
                            explanation = entity.explanation ?: "",
                            difficulty = when (entity.difficulty) {
                                "EASY" -> 1
                                "MEDIUM" -> 2
                                "HARD" -> 3
                                else -> 2
                            },
                            topic = entity.topic ?: "",
                            topicId = 1L // Default topic ID if not available
                        )
                    }
                } else {
                    // Fallback to generated questions if database is empty
                    println("DEBUG: No questions found in database for $difficulty difficulty, using generated questions")
                    generateSampleQuestions(totalQuestions)
                }
                
                _uiState.value = MockTestUiState.InProgress(
                    mockTest = newTest.copy(id = testId),
                    questions = questions,
                    timeRemaining = (duration * 60).toInt() // Convert to seconds
                )
                
                // For debugging - print the number of questions loaded
                println("DEBUG: Loaded ${questions.size} questions for $difficulty difficulty")
                
            } catch (e: Exception) {
                // Print the error for debugging
                println("DEBUG: Error in startTest: ${e.message}")
                e.printStackTrace()
                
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
            _uiState.value = currentState.copy(
                currentQuestionIndex = currentState.currentQuestionIndex + 1
            )
        }
    }

    fun moveToPreviousQuestion() {
        val currentState = _uiState.value as? MockTestUiState.InProgress ?: return
        if (currentState.currentQuestionIndex > 0) {
            _uiState.value = currentState.copy(
                currentQuestionIndex = currentState.currentQuestionIndex - 1
            )
        }
    }

    fun submitTest() {
        val currentState = _uiState.value as? MockTestUiState.InProgress ?: return
        val mockTest = currentState.mockTest ?: return
        
        viewModelScope.launch {
            try {
                // Calculate score
                var correctCount = 0
                var wrongCount = 0
                var totalTime = 0L
                
                // Track performance by subject and difficulty
                val subjectPerformance = mutableMapOf<String, MutableList<Boolean>>()
                val difficultyPerformance = mutableMapOf<String, MutableList<Boolean>>()
                val questionTimes = mutableListOf<Long>()
                
                // Now use the actual correct answers from our loaded questions
                currentState.answers.forEach { (questionIndex, userAnswer) ->
                    val question = currentState.questions[questionIndex]
                    val correctAnswer = question.correctOptionIndex
                    val isCorrect = userAnswer == correctAnswer
                    
                    // Track subject-wise performance
                    val subject = question.topic ?: "General"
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
                    
                    // Add time taken for this question (simulated)
                    questionTimes.add((1..120).random().toLong()) // Random time between 1-120 seconds
                }
                
                val unattemptedCount = currentState.questions.size - (correctCount + wrongCount)
                val score = (correctCount * mockTest.marksPerQuestion) - (wrongCount * mockTest.marksPerQuestion * mockTest.negativeMarking).roundToInt()
                val totalMarks = currentState.questions.size * mockTest.marksPerQuestion
                val accuracy = if (correctCount + wrongCount > 0) {
                    (correctCount.toFloat() / (correctCount + wrongCount)) * 100
                } else 0f
                
                // Calculate time taken in minutes
                val timeElapsed = System.currentTimeMillis() - currentState.startTime
                val timeTakenMinutes = timeElapsed / (1000 * 60)
                
                // Calculate average time per question
                val averageTimePerQuestion = if (questionTimes.isNotEmpty()) {
                    questionTimes.average().toFloat()
                } else null
                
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
                evaluateMockTestUseCase(
                    mockTestId = mockTest.id,
                    score = score,
                    accuracy = accuracy,
                    timeTaken = timeTakenMinutes,
                    attemptedQuestions = correctCount + wrongCount,
                    correctAnswers = correctCount,
                    incorrectAnswers = wrongCount,
                    skippedQuestions = unattemptedCount,
                    averageTimePerQuestion = averageTimePerQuestion,
                    subjectWisePerformance = subjectWiseAccuracy,
                    difficultyWiseAccuracy = difficultyWiseAccuracy
                ).getOrNull()
                
                // Update UI state with results
                val result = MockTestResult(
                    id = mockTest.id,
                    title = mockTest.title,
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
    private fun generateSampleQuestions(count: Int): List<com.example.upscmate.domain.model.practice.Question> {
        val sampleTopics = listOf(
            "Indian Polity", "Geography", "History", "Economics", 
            "Environment", "Science & Tech", "Current Affairs"
        )
        
        val questions = mutableListOf<com.example.upscmate.domain.model.practice.Question>()
        
        for (i in 0 until count) {
            val topic = sampleTopics[i % sampleTopics.size]
            val question = com.example.upscmate.domain.model.practice.Question(
                index = i,
                text = "Sample question $i about $topic?",
                options = listOf(
                    "Option A for question $i", 
                    "Option B for question $i",
                    "Option C for question $i", 
                    "Option D for question $i"
                ),
                correctOptionIndex = i % 4, // Cycle through 0,1,2,3 as correct answers
                topicId = (i % sampleTopics.size + 1).toLong(), // Assign topic IDs from 1-7
                difficulty = (i % 3) + 1, // 1=Easy, 2=Medium, 3=Hard
                topic = topic // Add topic name for analytics
            )
            questions.add(question)
            println("DEBUG: Generated question: ${question.text}")
        }
        
        println("DEBUG: Returning ${questions.size} questions")
        return questions
    }
    
    private fun generateInstructions(difficulty: String, totalQuestions: Int, duration: Long): String {
        return """
            <h2>Test Instructions</h2>
            <ul>
                <li>This is a <strong>$difficulty level</strong> mock test.</li>
                <li>Total questions: $totalQuestions</li>
                <li>Time allowed: $duration minutes</li>
                <li>Marks per question: 2</li>
                <li>Negative marking: 0.33 marks for wrong answers</li>
                <li>Passing percentage: 35%</li>
            </ul>
            <p><strong>Note:</strong></p>
            <ul>
                <li>You can mark questions for review and return to them later</li>
                <li>The test will auto-submit when the time is up</li>
                <li>Make sure you have a stable internet connection</li>
            </ul>
        """.trimIndent()
    }
}
package com.example.upscmate.ui.viewmodel.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.dao.mocktest.MockTestDao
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
        val questions: List<Question>,
        val currentQuestionIndex: Int = 0,
        val answers: Map<Int, Int> = emptyMap(),
        val timeRemaining: Int = 0,
        val startTime: Long = System.currentTimeMillis(),
        val showAnswers: Boolean = false,
        val questionTimings: MutableMap<Int, Long> = mutableMapOf(), // Track time spent on each question
        val currentQuestionStartTime: Long = System.currentTimeMillis() // Track when current question was started
    ) : MockTestUiState
    data class Completed(val result: MockTestResult) : MockTestUiState
    data class Error(val message: String) : MockTestUiState
}

data class Question(
    val id: String,
    val index: Int,
    val text: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val topicId: Long,
    val difficulty: Int,
    val topic: String,
    val explanation: String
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
                            id = entity.id.toString(),
                            index = entity.orderNumber - 1,
                            text = entity.questionText,
                            options = entity.options,
                            correctOptionIndex = entity.correctOptionIndex,
                            explanation = entity.explanation ?: "",
                            topicId = entity.questionId ?: 1L,
                            difficulty = when (entity.difficulty) {
                                "EASY" -> 1
                                "MEDIUM" -> 2
                                "HARD" -> 3
                                else -> 2
                            },
                            topic = entity.topic ?: ""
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
                    
                    // Add time taken for this question
                    val timeSpent = currentState.questionTimings[questionIndex] ?: 0L
                    questionTimes.add(timeSpent)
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
    private fun generateSampleQuestions(count: Int): List<Question> {
        val questions = listOf(
            Question(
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
                explanation = "Supreme Court had ruled that Aadhaar metadata can not be stored for more than six months. The Supreme court held making Aadhaar mandatory for other services apart from welfare schemes as unconstitutional, including for insurance. The part of section 57 which allowed providing private corporations to verify Aadhaar data was held unconstitutional."
            ),
            Question(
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
                explanation = "Rajya Sabha has equal powers with Lok Sabha in the amendment of the constitutional bill. Unlike money bill, the constitutional amendment bill has to be approved by both the houses of Parliament with special majority."
            ),
            Question(
                id = "3",
                index = 2,
                text = "With reference to the funds under Members of Parliament Local Area Development Scheme (MPLADS), which of the following statements are correct?\n1. MPLADS funds must be used to create durable assets like physical infrastructure for health, education, etc.\n2. A specified portion of each MP's fund must benefit SC/ST populations.\n3. MPLADS funds are sanctioned on yearly basis and the unused funds cannot be carried forward to the next year.\n4. The district authority must inspect at least 10% of all works under implementation every year.\nSelect the correct answer using the code given below:",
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
                explanation = "All works to meet locally felt infrastructure and development needs, with an emphasis on creation of durable assets in the constituency are permissible under MPLADS. MPs are to recommend at least 15% for SC and 7.5% for ST populations. MPLADS Funds are non-lapsable. The district authority would inspect at least 10% of the works under implementation every year."
            ),
            Question(
                id = "4",
                index = 3,
                text = "Which one of the following categories of 'Fundamental Rights' incorporates against untouchability as a form of discrimination?",
                options = listOf(
                    "Right against Exploitation",
                    "Right to Freedom",
                    "Right to Constitutional Remedies",
                    "Right to Equality"
                ),
                correctOptionIndex = 3,
                topicId = 1L,
                difficulty = 2,
                topic = "Polity",
                explanation = "Untouchability as a form of discrimination is incorporated under Article 17 as one of the five rights under the spectrum of right to equality (Articles 14-18)."
            ),
            Question(
                id = "5",
                index = 4,
                text = "In India, separation of judiciary from the executive is enjoined by",
                options = listOf(
                    "the Preamble of the Constitution",
                    "a Directive Principle of State Policy",
                    "the Seventh Schedule",
                    "the conventional practice"
                ),
                correctOptionIndex = 1,
                topicId = 1L,
                difficulty = 2,
                topic = "Polity",
                explanation = "Article 50 of the Indian Constitution recommends state to take efforts to separate the judiciary from the executive in the public services of the State."
            ),
            Question(
                id = "6",
                index = 5,
                text = "Along with the Budget, the Finance Minister also places other documents before the Parliament which include 'The Macro Economic Framework Statement'. The aforesaid document is presented because this is mandated by",
                options = listOf(
                    "Long standing parliamentary convention",
                    "Article 112 and Article 110(1) of the Constitution of India",
                    "Article 113 of the Constitution of India",
                    "Provisions of the Fiscal Responsibility and Budget Management Act, 2003"
                ),
                correctOptionIndex = 3,
                topicId = 2L,
                difficulty = 3,
                topic = "Economy",
                explanation = "FRBM Act provides a legal institutional framework for fiscal consolidation. The Act requires the government to lay before the parliament three policy statements including Macroeconomic Framework Policy Statement."
            ),
            Question(
                id = "7",
                index = 6,
                text = "A constitutional government by definition is a",
                options = listOf(
                    "government by legislature",
                    "popular government",
                    "multi-party government",
                    "limited government"
                ),
                correctOptionIndex = 3,
                topicId = 1L,
                difficulty = 2,
                topic = "Polity",
                explanation = "Constitutional government in essence is about constitutionalism which is about limited government."
            ),
            Question(
                id = "8",
                index = 7,
                text = "Other than the Fundamental Rights, which of the following parts of the Constitution of India reflect/reflects the principles and provisions of the Universal Declaration of Human Rights (1948)?\n1. Preamble\n2. Directive Principles of State Policy\n3. Fundamental Duties\nSelect the correct answer using the code given below:",
                options = listOf(
                    "1 and 2 only",
                    "2 only",
                    "1 and 3 only",
                    "1, 2 and 3"
                ),
                correctOptionIndex = 3,
                topicId = 1L,
                difficulty = 3,
                topic = "Polity",
                explanation = "The Preamble mentions liberty, equality, fraternity, justice which overlap with the 1948 declaration. The declaration also talks of socio-economic rights which are in the Directive Principles. The declaration also talks of duties of individual towards society as seen in the Fundamental Duties."
            ),
            Question(
                id = "9",
                index = 8,
                text = "In India, Legal Services Authorities provide free legal services to which of the following type of citizens?\n1. Person with an annual income of less than Rs 1,00,000\n2. Transgender with an annual income of less than Rs 2,00,000\n3. Member of Other Backward Classes (OBC) with an annual income of less than ₹ 3,00,000\n4. All Senior Citizens\nSelect the correct answer using the code given below:",
                options = listOf(
                    "1 and 2 only",
                    "3 and 4 only",
                    "2 and 3 only",
                    "1 and 4 only"
                ),
                correctOptionIndex = 0,
                topicId = 1L,
                difficulty = 3,
                topic = "Polity",
                explanation = "Persons eligible for free legal services include persons with annual income not exceeding ₹1 lakh. There is provision for free legal aid to transgenders upto 2 lakhs in Delhi. There is free aid to SC/ST community but not for OBCs. Senior citizens' eligibility depends on rules framed by respective State Governments."
            ),
            Question(
                id = "10",
                index = 9,
                text = "Consider the following pairs:\nInternational agreement/set-up — Subject\n1. Alma-Ata Declaration — Healthcare of the people\n2. Hague Convention — Biological and chemical weapons\n3. Talanoa Dialogue — Global climate change\n4. Under2 Coalition — Child rights\nWhich of the pairs given above is/are correctly matched?",
                options = listOf(
                    "1 and 2 only",
                    "4 only",
                    "1 and 3 only",
                    "2, 3 and 4 only"
                ),
                correctOptionIndex = 2,
                topicId = 3L,
                difficulty = 3,
                topic = "International Relations",
                explanation = "The Alma Ata declaration on \"Health for All\" focussed on multi-dimensional, intersectoral healthcare. The Talanoa Dialogue facilitates parties to take stock of progress post-Paris climate agreement. The Hague Convention concerns civil aspects of international child abduction. The Under2 Coalition is a memorandum for reducing greenhouse gas emissions."
            ),
            Question(
                id = "11",
                index = 10,
                text = "A Parliamentary System of Government is one in which",
                options = listOf(
                    "all political parties in the Parliament are represented in the Government",
                    "the Government is responsible to the Parliament and can be removed by it",
                    "the Government is elected by the people and can be removed by them",
                    "the Government is chosen by the Parliament but cannot be removed by it before completion of a fixed term"
                ),
                correctOptionIndex = 1,
                topicId = 1L, 
                difficulty = 1,
                topic = "Polity",
                explanation = "By definition, a parliamentary system of government is one in which the executive is responsible to the legislature. This responsibility means that executive stays in power as long as it enjoys the confidence of the house."
            ),
            Question(
                id = "12",
                index = 11,
                text = "Which part of the Constitution of India declares the ideal of Welfare State?",
                options = listOf(
                    "Directive Principles of State Policy",
                    "Fundamental Rights",
                    "Preamble",
                    "Seventh Schedule"
                ),
                correctOptionIndex = 0,
                topicId = 1L,
                difficulty = 2,
                topic = "Polity",
                explanation = "The Directive Principles constitute a comprehensive economic, social and political programme for a modern democratic State. They embody the concept of a 'welfare state' through socialistic principles."
            ),
            Question(
                id = "13",
                index = 12,
                text = "Consider the following statements:\n1. The Constitution of India defines its 'basic structure' in terms of federalism, secularism, fundamental rights and democracy.\n2. The Constitution of India provides for 'judicial review' to safeguard the citizens' liberties and to preserve the ideals on which the Constitution is based.\nWhich of the statements given above is/are correct?",
                options = listOf(
                    "1 only",
                    "2 only",
                    "Both 1 and 2",
                    "Neither 1 nor 2"
                ),
                correctOptionIndex = 1,
                topicId = 1L,
                difficulty = 2,
                topic = "Polity",
                explanation = "The doctrine of basic features is neither defined nor mentioned anywhere in the Constitution. It was laid down in the Keshavnand Bharati case by the Supreme Court. The Constitution itself confers the power of judicial review on the judiciary to uphold the supremacy of the Constitution."
            ),
            Question(
                id = "14",
                index = 13,
                text = "One common agreement between Gandhism and Marxism is",
                options = listOf(
                    "the final goal of a stateless society",
                    "class struggle",
                    "abolition of private property",
                    "economic determinism"
                ),
                correctOptionIndex = 0,
                topicId = 3L,
                difficulty = 3,
                topic = "Political Science",
                explanation = "According to Marx, after class struggle and establishment of socialism, there will be no need for a repressive state. According to Gandhiji, ideal society is a Stateless democracy where social life is self-regulated."
            ),
            Question(
                id = "15",
                index = 14,
                text = "In the context of India, which one of the following is the characteristic appropriate for bureaucracy?",
                options = listOf(
                    "An agency for widening the scope of parliamentary democracy",
                    "An agency for strengthening the structure of federalism",
                    "An agency for facilitating political stability and economic growth",
                    "An agency for the implementation of public policy"
                ),
                correctOptionIndex = 3,
                topicId = 1L,
                difficulty = 1,
                topic = "Polity",
                explanation = "Bureaucracy or the permanent executive is primarily responsible for providing policy inputs to elected representatives and implementation of the public policy approved by the popular executive."
            ),
            Question(
                id = "16",
                index = 15,
                text = "The Preamble to the Constitution of India is",
                options = listOf(
                    "a part of the Constitution but has no legal effect",
                    "not a part of the Constitution and has no legal effect either",
                    "part of the Constitution and has the same legal effect as any other part",
                    "a part of the Constitution but has no legal effect independently of other parts"
                ),
                correctOptionIndex = 3, // D is correct
                topicId = 1L,
                difficulty = 2,
                topic = "Polity",
                explanation = "In the Kesavananda Bharati case (1973), the Supreme Court held that Preamble is a part of the Constitution. But as observed in both Berubari Union case and Kesavnanda Bharati Case, it is not the source of any substantive power on its own."
            ),
            Question(
                id = "17",
                index = 16,
                text = "\"Gold Tranche\" (Reserve Tranche) refers to",
                options = listOf(
                    "a loan system of the World Bank",
                    "one of the operations of a Central Bank",
                    "a credit system granted by WTO to its members",
                    "credit system granted by IMF to its members"
                ),
                correctOptionIndex = 3, // D is correct
                topicId = 2L,
                difficulty = 2,
                topic = "Economy",
                explanation = "The IMF is funded through its members and their quota contributions. The reserve tranche is an emergency account that IMF members can access at any time without agreeing to conditions or paying a service fee."
            ),
            Question(
                id = "18",
                index = 17,
                text = "With reference to the provisions contained in Part IV of the Constitution of India, which of the following statements is/are correct?\n1. They shall be enforceable by courts.\n2. They shall not be enforceable by any court.\n3. The principles laid down in this part are to influence the making of laws by the State.\nSelect the correct answer using the code given below:",
                options = listOf(
                    "1 only",
                    "2 only",
                    "1 and 3 only",
                    "2 and 3 only"
                ),
                correctOptionIndex = 3, // D is correct
                topicId = 1L,
                difficulty = 2,
                topic = "Polity",
                explanation = "The Directive Principles are non-justiciable in nature, that is, they are not legally enforceable by the courts for their violation. Nevertheless, the Constitution says that these principles are fundamental in governance and it shall be the duty of the State to apply these principles in making laws."
            ),
            Question(
                id = "19",
                index = 18,
                text = "Consider the following statements:\n1. According to the Constitution of India, a person who is eligible to vote can be made a minister in a State for six months even if he/she is not a member of the Legislature of that State.\n2. According to the Representation of People Act, 1951, a person convicted of a criminal offence and sentenced to imprisonment for five years is permanently disqualified from contesting an election even after his release from prison.\nWhich of the statements given above is/are correct?",
                options = listOf(
                    "1 only",
                    "2 only",
                    "Both 1 and 2",
                    "Neither 1 nor 2"
                ),
                correctOptionIndex = 3, // D is correct
                topicId = 1L,
                difficulty = 3,
                topic = "Polity",
                explanation = "A minister who is not a legislature member must become one within six months, but no eligibility to vote is mentioned. According to the RPA, 1951, a person convicted for 2+ years is disqualified for 6 years after release, not permanently."
            ),
            Question(
                id = "20",
                index = 19,
                text = "Consider the following statements:\n1. The President of India can summon a session of the Parliament at such place as he/she thinks fit.\n2. The Constitution of India provides for three sessions of the Parliament in a year, but it is not mandatory to conduct all three sessions.\n3. There is no minimum number of days of that the Parliament is required to meet in a year.\nWhich of the statements given above is/are correct?",
                options = listOf(
                    "1 only",
                    "2 only",
                    "1 and 3 only",
                    "2 and 3 only"
                ),
                correctOptionIndex = 2, // C is correct
                topicId = 1L,
                difficulty = 2,
                topic = "Polity",
                explanation = "Article 85(1) empowers the President to summon Parliament at a place he thinks fit. The Constitution only provides for a maximum gap of 6 months between sessions but no minimum number of days or sessions per year."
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
package com.example.upscmate.data.repository.practice

import androidx.room.Transaction
import com.example.upscmate.data.database.dao.practice.QuestionDao
import com.example.upscmate.data.database.entity.practice.AttemptEntity
import com.example.upscmate.data.database.entity.practice.QuestionEntity
import com.example.upscmate.data.database.entity.practice.QuestionOptionEntity
import com.example.upscmate.data.database.relations.QuestionWithOptions
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.model.ValidationResult
import com.example.upscmate.data.model.isValid
import com.example.upscmate.data.model.practice.QuestionValidation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import com.example.upscmate.domain.model.practice.PracticeSettings
import com.example.upscmate.domain.model.practice.PracticeStats
import com.example.upscmate.domain.model.practice.Practice
import com.example.upscmate.domain.model.practice.PracticeMode
import com.example.upscmate.domain.model.practice.Question
import com.example.upscmate.domain.model.practice.QuestionDifficulty
import com.example.upscmate.domain.model.practice.SubjectPerformance
import com.example.upscmate.util.Resource

interface IPracticeRepository {
   suspend fun getPracticeStats(): Resource<PracticeStats>
   suspend fun getSubjectPerformances(): Resource<List<SubjectPerformance>>
   suspend fun updateSettings(settings: PracticeSettings): Resource<PracticeSettings>
   suspend fun startDailyPractice(): Resource<Practice>
   suspend fun startCustomPractice(questionsPerSession: Int, difficulty: QuestionDifficulty): Resource<Practice>
   suspend fun startMockTest(difficulty: QuestionDifficulty): Resource<Practice>
   suspend fun searchQuestions(query: String, filters: Set<String>): Resource<List<com.example.upscmate.domain.model.practice.Question>>
}

@Singleton
class PracticeRepository @Inject constructor(
   private val questionDao: QuestionDao
) : IPracticeRepository {
    fun getRandomQuestions(topicId: Long, count: Int): Flow<Result<List<QuestionWithOptions>>> =
        questionDao.getRandomQuestionsByTopic(topicId, count)
            .map<List<QuestionWithOptions>, Result<List<QuestionWithOptions>>> { Result.Success(it) }
            .catch { emit(Result.Error(Exception(it))) }

    fun getQuestionsByDifficulty(
        topicId: Long,
        difficulty: Int
    ): Flow<Result<List<QuestionWithOptions>>> =
        questionDao.getQuestionsByTopicAndDifficulty(topicId, difficulty)
            .map<List<QuestionWithOptions>, Result<List<QuestionWithOptions>>> { Result.Success(it) }
            .catch { emit(Result.Error(Exception(it))) }

    fun getQuestion(questionId: Long): Flow<Result<QuestionWithOptions>> =
        questionDao.getQuestionWithOptions(questionId)
            .map<QuestionWithOptions, Result<QuestionWithOptions>> { Result.Success(it) }
            .catch { emit(Result.Error(Exception(it))) }

    @Transaction
    suspend fun addQuestion(
        question: QuestionEntity,
        options: List<QuestionOptionEntity>
    ): Result<Long> {
        return try {
            // Validate question and options
            val questionValidation = QuestionValidation.validateQuestion(question)
            val optionsValidation = QuestionValidation.validateOptions(options)

            if (!questionValidation.isValid()) {
                return Result.Error(Exception((questionValidation as ValidationResult.Invalid).errors.joinToString()))
            }

            if (!optionsValidation.isValid()) {
                return Result.Error(Exception((optionsValidation as ValidationResult.Invalid).errors.joinToString()))
            }

            val id = questionDao.insertQuestionWithOptions(question, options)
            Result.Success(id)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    @Transaction
    suspend fun updateQuestion(
        question: QuestionEntity,
        options: List<QuestionOptionEntity>
    ): Result<Unit> {
        return try {
            // Validate question and options
            val questionValidation = QuestionValidation.validateQuestion(question)
            val optionsValidation = QuestionValidation.validateOptions(options)

            if (!questionValidation.isValid()) {
                return Result.Error(Exception((questionValidation as ValidationResult.Invalid).errors.joinToString()))
            }

            if (!optionsValidation.isValid()) {
                return Result.Error(Exception((optionsValidation as ValidationResult.Invalid).errors.joinToString()))
            }

            questionDao.updateQuestionWithOptions(question, options)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    @Transaction
    suspend fun deleteQuestion(question: QuestionEntity): Result<Unit> {
        return try {
            questionDao.deleteQuestionWithOptions(question)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    // New method for submitting practice attempts
    @Transaction
    suspend fun submitPracticeAttempt(
        questionId: Long,
        selectedOption: String,
        timeSpent: Long
    ): Result<Unit> {
        return try {
            // Track the attempt in the database
            questionDao.insertAttempt(
                AttemptEntity(
                    questionId = questionId,
                    selectedOption = selectedOption,
                    timeSpent = timeSpent,
                    timestamp = System.currentTimeMillis()
                )
            )
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    // New method for batch question operations
    @Transaction
    suspend fun addQuestions(
        questions: List<Pair<QuestionEntity, List<QuestionOptionEntity>>>
    ): Result<List<Long>> {
        return try {
            val ids = mutableListOf<Long>()
            
            questions.forEach { (question, options) ->
                // Validate each question and its options
                val questionValidation = QuestionValidation.validateQuestion(question)
                val optionsValidation = QuestionValidation.validateOptions(options)

                if (!questionValidation.isValid()) {
                    return Result.Error(Exception((questionValidation as ValidationResult.Invalid).errors.joinToString()))
                }

                if (!optionsValidation.isValid()) {
                    return Result.Error(Exception((optionsValidation as ValidationResult.Invalid).errors.joinToString()))
                }

                val id = questionDao.insertQuestionWithOptions(question, options)
                ids.add(id)
            }
            
            Result.Success(ids)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun getPracticeStats(): Resource<PracticeStats> {
        return try {
            val questionsAttempted = questionDao.getTotalAttemptsCount()
            val correctAnswers = questionDao.getCorrectAnswersCount()
            val accuracyRate = if (questionsAttempted > 0) 
                correctAnswers.toFloat() / questionsAttempted 
            else 0f
            
            Resource.Success(
                PracticeStats(
                    questionsAttempted = questionsAttempted,
                    correctAnswers = correctAnswers,
                    accuracyRate = accuracyRate,
                    avgTimePerQuestion = questionDao.getAverageTimePerQuestion() ?: 0L,
                    testsTaken = questionDao.getTestsCount(),
                    lastPracticeDate = questionDao.getLastAttemptDate() ?: 0L
                )
            )
        } catch (e: Exception) {
            android.util.Log.e("PracticeRepository", "Error getting practice stats", e)
            Resource.Error(e.message ?: "Failed to retrieve practice statistics")
        }
    }

    override suspend fun getSubjectPerformances(): Resource<List<SubjectPerformance>> {
        return try {
            val subjectPerformances = questionDao.getSubjectPerformanceStats().map { stats ->
                SubjectPerformance(
                    subjectId = stats.subjectId,
                    subjectName = stats.subjectName ?: "Unknown Subject",
                    questionsAttempted = stats.totalAttempts,
                    correctAnswers = stats.correctAnswers,
                    accuracy = if (stats.totalAttempts > 0) 
                        stats.correctAnswers.toFloat() / stats.totalAttempts 
                    else 0f,
                    avgTimePerQuestion = stats.avgTimePerQuestion ?: 0L,
                    lastPracticeDate = stats.lastAttemptDate ?: 0L
                )
            }
            
            Resource.Success(subjectPerformances)
        } catch (e: Exception) {
            android.util.Log.e("PracticeRepository", "Error getting subject performances", e)
            Resource.Error(e.message ?: "Failed to retrieve subject performance data")
        }
    }

    override suspend fun updateSettings(settings: PracticeSettings): Resource<PracticeSettings> {
        // TODO: implement updateSettings
        return Resource.Success(settings)
    }

    override suspend fun startDailyPractice(): Resource<Practice> {
        // TODO: implement startDailyPractice
        return Resource.Success(
            Practice(
                mode = PracticeMode.DAILY,
                difficulty = QuestionDifficulty.MEDIUM,
                questions = emptyList()
            )
        )
    }

    override suspend fun startCustomPractice(questionsPerSession: Int, difficulty: QuestionDifficulty): Resource<Practice> {
        // TODO: implement startCustomPractice
        return Resource.Success(
            Practice(
                mode = PracticeMode.CUSTOM,
                difficulty = difficulty,
                questions = emptyList()
            )
        )
    }

    override suspend fun startMockTest(difficulty: QuestionDifficulty): Resource<Practice> {
        // TODO: implement startMockTest
        return Resource.Success(
            Practice(
                mode = PracticeMode.MOCK,
                difficulty = difficulty,
                questions = emptyList()
            )
        )
    }

    override suspend fun searchQuestions(query: String, filters: Set<String>): Resource<List<com.example.upscmate.domain.model.practice.Question>> {
        // TODO: implement searchQuestions
        return Resource.Success(emptyList())
    }
}
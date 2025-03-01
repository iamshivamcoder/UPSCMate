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

@Singleton
class PracticeRepository @Inject constructor(
    private val questionDao: QuestionDao
) {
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
}
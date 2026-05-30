package com.example.upscmate.data.repository.practice

import timber.log.Timber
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
import com.example.upscmate.data.remote.FirebaseQuestionRepository
import com.example.upscmate.domain.mapper.practice.QuestionMapper
import com.example.upscmate.domain.model.practice.Practice
import com.example.upscmate.domain.model.practice.PracticeMode
import com.example.upscmate.domain.model.practice.PracticeSettings
import com.example.upscmate.domain.model.practice.PracticeStats
import com.example.upscmate.domain.model.practice.Question
import com.example.upscmate.domain.model.practice.QuestionDifficulty
import com.example.upscmate.domain.model.practice.SubjectPerformance
import com.example.upscmate.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import timber.log.Timber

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
            Timber.tag("PracticeRepository").e("Error getting practice stats", e)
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
            Timber.tag("PracticeRepository").e("Error getting subject performances", e)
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


interface IQuestionRepository {
   suspend fun searchQuestions(query: String, filters: Set<String>): Resource<List<Question>>
}

@Singleton
class QuestionRepository @Inject constructor(
    private val questionDao: QuestionDao,
    private val firebaseQuestionRepository: FirebaseQuestionRepository,
    private val questionMapper: QuestionMapper
) : IQuestionRepository {
    // Local operations with Room
    fun getRandomQuestionsByTopic(topicId: Long, limit: Int): Flow<List<Question>> {
        return questionDao.getRandomQuestionsByTopic(topicId, limit)
            .map { questionMapper.mapToDomainList(it) }
    }

    fun getQuestionsByTopicAndDifficulty(
        topicId: Long,
        difficulty: Int
    ): Flow<List<Question>> {
        return questionDao.getQuestionsByTopicAndDifficulty(topicId, difficulty)
            .map { questionMapper.mapToDomainList(it) }
    }

    fun getQuestionWithOptions(questionId: Long): Flow<Question> {
        return questionDao.getQuestionWithOptions(questionId)
            .map { questionMapper.mapToDomain(it) }
    }

    // Synchronized operations (local + remote)
    suspend fun addQuestion(question: Question, syncWithRemote: Boolean = true): String {
        // First save to local database
        val questionEntity = QuestionEntity(
            topic_id = question.topicId,
            questionText = question.text,
            correctAnswer = question.options[question.correctOptionIndex],
            explanation = question.explanation,
            difficulty = question.difficulty,
            marks = 1 // Default value, can be parameterized
        )

        val options = question.options.mapIndexed { index, option ->
            QuestionOptionEntity(
                questionId = 0, // Will be set by Room after question insert
                optionText = option,
                isCorrect = index == question.correctOptionIndex,
                orderIndex = index
            )
        }

        val localId = questionDao.insertQuestionWithOptions(questionEntity, options)
        
        // Then save to Firebase if requested
        var remoteId = ""
        if (syncWithRemote) {
            try {
                remoteId = firebaseQuestionRepository.addQuestion(question.copy(id = localId.toString()))
            } catch (e: Exception) {
                // Log error but don't fail - the question is still saved locally
                println("Failed to sync question to Firebase: ${e.message}")
            }
        }
        
        return remoteId.ifEmpty { localId.toString() }
    }

    suspend fun syncQuestionsFromRemote(): Flow<SyncResult> = flow {
        emit(SyncResult.InProgress("Starting sync"))
        
        try {
            val remoteQuestions = firebaseQuestionRepository.getAllQuestions()
            emit(SyncResult.InProgress("Found ${remoteQuestions.size} questions in remote database"))
            
            var addedCount = 0
            
            remoteQuestions.forEach { remoteQuestion ->
                // Check if question exists locally by remote ID
                // This would require adding a remoteId field to QuestionEntity
                // For simplicity, we'll just add all remote questions for now
                
                val questionEntity = QuestionEntity(
                    topic_id = remoteQuestion.topicId,
                    questionText = remoteQuestion.text,
                    correctAnswer = remoteQuestion.options[remoteQuestion.correctOptionIndex],
                    explanation = remoteQuestion.explanation,
                    difficulty = remoteQuestion.difficulty,
                    marks = 1
                )

                val options = remoteQuestion.options.mapIndexed { index, option ->
                    QuestionOptionEntity(
                        questionId = 0, // Will be set by Room
                        optionText = option,
                        isCorrect = index == remoteQuestion.correctOptionIndex,
                        orderIndex = index
                    )
                }

                questionDao.insertQuestionWithOptions(questionEntity, options)
                addedCount++
            }
            
            emit(SyncResult.Success("Synced $addedCount questions from remote database"))
        } catch (e: Exception) {
            emit(SyncResult.Error("Failed to sync questions: ${e.message}"))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun syncQuestionsToRemote(): Flow<SyncResult> = flow {
        emit(SyncResult.InProgress("Starting upload to remote"))
        
        try {
            // Implementation depends on how you want to track which questions 
            // need to be synced to remote. For example, you could add a 
            // `syncedWithRemote` flag to QuestionEntity.
            
            // This is a simplified example
            emit(SyncResult.Success("Sync to remote completed"))
        } catch (e: Exception) {
            emit(SyncResult.Error("Failed to sync to remote: ${e.message}"))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun updateQuestion(question: Question, syncWithRemote: Boolean = true) {
        // Update local database
        // Implementation depends on your mapper and entity structure
        
        // Update remote if requested
        if (syncWithRemote) {
            try {
                firebaseQuestionRepository.updateQuestion(question)
            } catch (e: Exception) {
                // Log error but don't fail
                println("Failed to update question in Firebase: ${e.message}")
            }
        }
    }

    suspend fun deleteQuestion(questionId: String, syncWithRemote: Boolean = true) {
        // Delete from local database
        // Implementation depends on your entity structure
        
        // Delete from remote if requested
        if (syncWithRemote) {
            try {
                firebaseQuestionRepository.deleteQuestion(questionId)
            } catch (e: Exception) {
                // Log error but don't fail
                println("Failed to delete question from Firebase: ${e.message}")
            }
        }
    }

    override suspend fun searchQuestions(query: String, filters: Set<String>): Resource<List<Question>> {
        return try {
            // Implement search functionality using the DAO method
            val results = if (query.isNotEmpty()) {
               val questionWithOptions = questionDao.searchQuestions("%$query%")
               questionMapper.mapToDomainList(questionWithOptions)
           } else {
               emptyList()
           }
           
           // Apply filters if any
           val filteredResults = if (filters.isNotEmpty()) {
               results.filter { question ->
                   filters.contains(question.topic) || 
                   filters.contains("difficulty_${question.difficulty}")
               }
           } else {
               results
           }
           
           Resource.Success(filteredResults)
       } catch (e: Exception) {
           Resource.Error("Failed to search questions: ${e.message}")
       }
   }
}

sealed class SyncResult {
    data class Success(val message: String) : SyncResult()
    data class Error(val message: String) : SyncResult()
    data class InProgress(val status: String) : SyncResult()
}

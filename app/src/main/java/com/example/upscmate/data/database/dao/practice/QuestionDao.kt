package com.example.upscmate.data.database.dao.practice

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.upscmate.data.database.entity.practice.AttemptEntity
import com.example.upscmate.data.database.entity.practice.QuestionEntity
import com.example.upscmate.data.database.entity.practice.QuestionOptionEntity
import com.example.upscmate.data.database.relations.QuestionWithOptions
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    @Transaction
    @Query("""
        SELECT * FROM questions 
        WHERE topic_id = :topicId 
        ORDER BY RANDOM() 
        LIMIT :limit
    """)
    fun getRandomQuestionsByTopic(topicId: Long, limit: Int): Flow<List<QuestionWithOptions>>

    @Transaction
    @Query("""
        SELECT * FROM questions 
        WHERE topic_id = :topicId 
        AND difficulty = :difficulty 
        ORDER BY questionId
    """)
    fun getQuestionsByTopicAndDifficulty(
        topicId: Long,
        difficulty: Int
    ): Flow<List<QuestionWithOptions>>

    @Transaction
    @Query("SELECT * FROM questions WHERE questionId = :questionId")
    fun getQuestionWithOptions(questionId: Long): Flow<QuestionWithOptions>

    @Insert
    suspend fun insertQuestion(question: QuestionEntity): Long

    @Insert
    suspend fun insertOptions(options: List<QuestionOptionEntity>)

    @Transaction
    suspend fun insertQuestionWithOptions(
        question: QuestionEntity,
        options: List<QuestionOptionEntity>
    ): Long {
        val questionId = insertQuestion(question)
        insertOptions(options.map { it.copy(questionId = questionId) })
        return questionId
    }

    @Update
    suspend fun updateQuestion(question: QuestionEntity)

    @Update
    suspend fun updateOptions(options: List<QuestionOptionEntity>)

    @Transaction
    suspend fun updateQuestionWithOptions(
        question: QuestionEntity,
        options: List<QuestionOptionEntity>
    ) {
        updateQuestion(question)
        updateOptions(options)
    }

    @Delete
    suspend fun deleteQuestion(question: QuestionEntity)

    @Query("DELETE FROM question_options WHERE questionId = :questionId")
    suspend fun deleteOptionsForQuestion(questionId: Long)

    @Transaction
    suspend fun deleteQuestionWithOptions(question: QuestionEntity) {
        deleteOptionsForQuestion(question.questionId)
        deleteQuestion(question)
    }

    @Insert
    suspend fun insertAttempt(attempt: AttemptEntity): Long

    @Transaction
    @Query("""
        SELECT * FROM question_attempts 
        WHERE question_id = :questionId 
        ORDER BY timestamp DESC
    """)
    fun getAttemptsForQuestion(questionId: Long): Flow<List<AttemptEntity>>

    @Transaction
    @Query("""
       SELECT * FROM questions 
       WHERE questionText LIKE :searchQuery
       ORDER BY questionId
   """)
   suspend fun searchQuestions(searchQuery: String): List<QuestionWithOptions>

    // Analytics related queries
    @Query("SELECT COUNT(*) FROM question_attempts")
    suspend fun getTotalAttemptsCount(): Int
    
    @Query("""
        SELECT COUNT(*) FROM question_attempts qa
        JOIN questions q ON qa.question_id = q.questionId
        WHERE qa.selected_option = q.correctAnswer
    """)
    suspend fun getCorrectAnswersCount(): Int
    
    @Query("SELECT AVG(time_spent) FROM question_attempts")
    suspend fun getAverageTimePerQuestion(): Long?
    
    @Query("SELECT COUNT(DISTINCT timestamp / (24 * 60 * 60 * 1000)) FROM question_attempts")
    suspend fun getTestsCount(): Int
    
    @Query("SELECT MAX(timestamp) FROM question_attempts")
    suspend fun getLastAttemptDate(): Long?
    
    @Query("""
        SELECT 
            s.subjectId, 
            s.name as subjectName, 
            COUNT(*) as totalAttempts,
            SUM(CASE WHEN qa.selected_option = q.correctAnswer THEN 1 ELSE 0 END) as correctAnswers,
            AVG(qa.time_spent) as avgTimePerQuestion,
            MAX(qa.timestamp) as lastAttemptDate
        FROM question_attempts qa
        JOIN questions q ON qa.question_id = q.questionId
        JOIN topics t ON q.topic_id = t.id
        JOIN subjects s ON t.subjectId = s.subjectId
        GROUP BY s.subjectId
    """)
    suspend fun getSubjectPerformanceStats(): List<SubjectPerformanceStats>
    
    // Inner data class for subject performance statistics
    data class SubjectPerformanceStats(
        val subjectId: Long,
        val subjectName: String?,
        val totalAttempts: Int,
        val correctAnswers: Int,
        val avgTimePerQuestion: Long?,
        val lastAttemptDate: Long?
    )
}
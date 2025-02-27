package com.example.upscmate.data.database.dao.syllabus

import androidx.room.*
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface TopicDao {
    @Query("SELECT * FROM topics WHERE subjectId = :subjectId ORDER BY name")
    fun getTopicsBySubject(subjectId: Long): Flow<List<TopicEntity>>

    @Query("""
        SELECT * FROM topics 
        WHERE subjectId = :subjectId 
        AND status = :status 
        ORDER BY lastStudied DESC
    """)
    fun getTopicsByStatus(
        subjectId: Long,
        status: TopicStatus
    ): Flow<List<TopicEntity>>

    @Query("""
        SELECT * FROM topics 
        WHERE status = 'IN_PROGRESS' 
        ORDER BY lastStudied DESC 
        LIMIT :limit
    """)
    fun getInProgressTopics(limit: Int): Flow<List<TopicEntity>>

    @Insert
    suspend fun insertTopic(topic: TopicEntity): Long

    @Update
    suspend fun updateTopic(topic: TopicEntity)

    @Delete
    suspend fun deleteTopic(topic: TopicEntity)

    @Query("UPDATE topics SET status = :status WHERE topicId = :topicId")
    suspend fun updateTopicStatus(topicId: Long, status: TopicStatus)

    @Query("UPDATE topics SET lastStudied = :timestamp WHERE topicId = :topicId")
    suspend fun updateLastStudied(topicId: Long, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE topics SET revisionCount = revisionCount + 1 WHERE topicId = :topicId")
    suspend fun incrementRevisionCount(topicId: Long)

    @Transaction
    suspend fun markTopicAsStudied(topicId: Long) {
        updateLastStudied(topicId)
        incrementRevisionCount(topicId)
        updateTopicStatus(topicId, TopicStatus.IN_PROGRESS)
    }

    @Transaction
    suspend fun markTopicAsCompleted(topicId: Long) {
        updateLastStudied(topicId)
        updateTopicStatus(topicId, TopicStatus.COMPLETED)
        getTopicById(topicId)?.subjectId?.let { subjectId ->
            updateCompletedTopicsCount(subjectId)
        }
    }

    @Query("SELECT * FROM topics WHERE topicId = :topicId")
    suspend fun getTopicById(topicId: Long): TopicEntity?

    @Query("""
        UPDATE subjects 
        SET completedTopics = completedTopics + 1 
        WHERE subjectId = :subjectId
    """)
    suspend fun updateCompletedTopicsCount(subjectId: Long)

    @Query("""
        SELECT COUNT(*) 
        FROM topics 
        WHERE subjectId = :subjectId 
        AND status = 'COMPLETED'
    """)
    suspend fun getCompletedTopicsCount(subjectId: Long): Int
}
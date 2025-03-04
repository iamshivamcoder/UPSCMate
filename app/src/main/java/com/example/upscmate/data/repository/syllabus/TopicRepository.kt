package com.example.upscmate.data.repository.syllabus

import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import kotlinx.coroutines.flow.Flow

interface TopicRepository {
    fun getTopicsBySubject(subjectId: Long): Flow<List<TopicEntity>>
    
    fun getTopicsByStatus(subjectId: Long, status: TopicStatus): Flow<List<TopicEntity>>
    
    fun getInProgressTopics(limit: Int): Flow<List<TopicEntity>>
    
    suspend fun insertTopic(topic: TopicEntity): Long
    
    suspend fun updateTopic(topic: TopicEntity)
    
    suspend fun deleteTopic(topic: TopicEntity)
    
    suspend fun updateTopicStatus(topicId: Long, status: TopicStatus)
    
    suspend fun updateLastStudied(topicId: Long, timestamp: Long = System.currentTimeMillis())
    
    suspend fun incrementRevisionCount(topicId: Long)
    
    suspend fun updateTopicPrelimsProgress(topicId: Long, progress: Float)
    
    suspend fun updateTopicMainsProgress(topicId: Long, progress: Float)
    
    suspend fun updateTopicBothProgress(topicId: Long, progress: Float)
    
    suspend fun updatePrelimsProgress(
        topicId: Long,
        progress: Float,
        timestamp: Long = System.currentTimeMillis()
    )
    
    suspend fun updateMainsProgress(
        topicId: Long,
        progress: Float,
        timestamp: Long = System.currentTimeMillis()
    )
    
    suspend fun updateBothProgress(
        topicId: Long,
        progress: Float,
        timestamp: Long = System.currentTimeMillis()
    )
    
    fun getStudiedTopics(subjectId: Long, minProgress: Float = 0f): Flow<List<TopicEntity>>
    
    fun getTopicsByPreparationType(
        subjectId: Long,
        preparationType: PreparationType
    ): Flow<List<TopicEntity>>
    
    suspend fun markTopicAsStudied(topicId: Long)
    
    suspend fun markTopicAsCompleted(topicId: Long)
    
    suspend fun getTopicById(topicId: Long): TopicEntity?
    
    suspend fun getCompletedTopicsCount(subjectId: Long): Int
}
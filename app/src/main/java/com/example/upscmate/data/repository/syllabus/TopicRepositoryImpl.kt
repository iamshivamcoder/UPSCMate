package com.example.upscmate.data.repository.syllabus

import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TopicRepositoryImpl @Inject constructor(
    private val topicDao: TopicDao
) : TopicRepository {
    
    override fun getTopicsBySubject(subjectId: Long): Flow<List<TopicEntity>> =
        topicDao.getTopicsBySubject(subjectId)
    
    override fun getTopicsByStatus(subjectId: Long, status: TopicStatus): Flow<List<TopicEntity>> =
        topicDao.getTopicsByStatus(subjectId, status)
    
    override fun getInProgressTopics(limit: Int): Flow<List<TopicEntity>> =
        topicDao.getInProgressTopics(limit)
    
    override suspend fun insertTopic(topic: TopicEntity): Long =
        topicDao.insertTopic(topic)
    
    override suspend fun updateTopic(topic: TopicEntity) =
        topicDao.updateTopic(topic)
    
    override suspend fun deleteTopic(topic: TopicEntity) =
        topicDao.deleteTopic(topic)
    
    override suspend fun updateTopicStatus(topicId: Long, status: TopicStatus) =
        topicDao.updateTopicStatus(topicId, status)
    
    override suspend fun updateLastStudied(topicId: Long, timestamp: Long) =
        topicDao.updateLastStudied(topicId, timestamp)
    
    override suspend fun incrementRevisionCount(topicId: Long) =
        topicDao.incrementRevisionCount(topicId)
    
    override suspend fun updateTopicPrelimsProgress(topicId: Long, progress: Float) =
        topicDao.updateTopicPrelimsProgress(topicId, progress)
    
    override suspend fun updateTopicMainsProgress(topicId: Long, progress: Float) =
        topicDao.updateTopicMainsProgress(topicId, progress)
    
    override suspend fun updateTopicBothProgress(topicId: Long, progress: Float) =
        topicDao.updateTopicBothProgress(topicId, progress)
    
    override suspend fun updatePrelimsProgress(
        topicId: Long,
        progress: Float,
        timestamp: Long
    ) = topicDao.updatePrelimsProgress(topicId, progress, timestamp)
    
    override suspend fun updateMainsProgress(
        topicId: Long,
        progress: Float,
        timestamp: Long
    ) = topicDao.updateMainsProgress(topicId, progress, timestamp)
    
    override suspend fun updateBothProgress(
        topicId: Long,
        progress: Float,
        timestamp: Long
    ) = topicDao.updateBothProgress(topicId, progress, timestamp)
    
    override fun getStudiedTopics(subjectId: Long, minProgress: Float): Flow<List<TopicEntity>> =
        topicDao.getStudiedTopics(subjectId, minProgress)
    
    override fun getTopicsByPreparationType(
        subjectId: Long,
        preparationType: PreparationType
    ): Flow<List<TopicEntity>> = topicDao.getTopicsByPreparationType(subjectId, preparationType)
    
    override suspend fun markTopicAsStudied(topicId: Long) =
        topicDao.markTopicAsStudied(topicId)
    
    override suspend fun markTopicAsCompleted(topicId: Long) =
        topicDao.markTopicAsCompleted(topicId)
    
    override suspend fun getTopicById(topicId: Long): TopicEntity? =
        topicDao.getTopicById(topicId)
    
    override suspend fun getCompletedTopicsCount(subjectId: Long): Int =
        topicDao.getCompletedTopicsCount(subjectId)
}
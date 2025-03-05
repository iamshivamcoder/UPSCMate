package com.example.upscmate.data.repository.syllabus

import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject
import javax.inject.Singleton
import android.util.Log

@Singleton
class TopicRepositoryImpl @Inject constructor(
    private val topicDao: TopicDao
) : TopicRepository {
    
    override fun getTopicsBySubject(subjectId: Long): Flow<List<TopicEntity>> =
        topicDao.getTopicsBySubject(subjectId)
            .onStart { Log.d("TopicRepository", "Loading topics for subject: $subjectId") }
            .map { topics ->
                Log.d("TopicRepository", "Loaded ${topics.size} topics for subject: $subjectId")
                topics
            }
            .catch { e -> 
                Log.e("TopicRepository", "Error loading topics for subject $subjectId: ${e.message}", e)
                throw e
            }
    
    override fun getTopicsByStatus(subjectId: Long, status: TopicStatus): Flow<List<TopicEntity>> =
        topicDao.getTopicsByStatus(subjectId, status)
    
    override fun getInProgressTopics(limit: Int): Flow<List<TopicEntity>> =
        topicDao.getInProgressTopics(limit)
    
    override suspend fun insertTopic(topic: TopicEntity): Long {
        return try {
            Log.d("TopicRepository", "Inserting topic: ${topic.name}")
            val id = topicDao.insertTopic(topic)
            Log.d("TopicRepository", "Successfully inserted topic with ID: $id")
            id
        } catch (e: Exception) {
            Log.e("TopicRepository", "Error inserting topic: ${e.message}", e)
            throw e
        }
    }
    
    override suspend fun updateTopic(topic: TopicEntity) {
        try {
            Log.d("TopicRepository", "Updating topic: ${topic.id} - ${topic.name}")
            topicDao.updateTopic(topic)
            Log.d("TopicRepository", "Successfully updated topic: ${topic.id}")
        } catch (e: Exception) {
            Log.e("TopicRepository", "Error updating topic: ${e.message}", e)
            throw e
        }
    }
    
    override suspend fun deleteTopic(topic: TopicEntity) {
        try {
            Log.d("TopicRepository", "Deleting topic: ${topic.id} - ${topic.name}")
            topicDao.deleteTopic(topic)
            Log.d("TopicRepository", "Successfully deleted topic: ${topic.id}")
        } catch (e: Exception) {
            Log.e("TopicRepository", "Error deleting topic: ${e.message}", e)
            throw e
        }
    }
    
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
    
    override suspend fun updateTopicBothProgress(topicId: Long, progress: Float) {
        try {
            Log.d("TopicRepository", "Updating both progress for topic $topicId to $progress")
            topicDao.updateTopicBothProgress(topicId, progress)
            
            // Update topic status based on progress
            when {
                progress >= 1.0f -> updateTopicStatus(topicId, TopicStatus.COMPLETED)
                progress > 0f -> updateTopicStatus(topicId, TopicStatus.IN_PROGRESS)
                else -> {}
            }
            
            Log.d("TopicRepository", "Successfully updated both progress for topic: $topicId")
        } catch (e: Exception) {
            Log.e("TopicRepository", "Error updating both progress: ${e.message}", e)
            throw e
        }
    }
    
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
    
    override suspend fun markTopicAsStudied(topicId: Long) {
        try {
            Log.d("TopicRepository", "Marking topic as studied: $topicId")
            topicDao.markTopicAsStudied(topicId)
            Log.d("TopicRepository", "Successfully marked topic as studied: $topicId")
        } catch (e: Exception) {
            Log.e("TopicRepository", "Error marking topic as studied: ${e.message}", e)
            throw e
        }
    }
    
    override suspend fun markTopicAsCompleted(topicId: Long) {
        try {
            Log.d("TopicRepository", "Marking topic as completed: $topicId")
            topicDao.markTopicAsCompleted(topicId)
            Log.d("TopicRepository", "Successfully marked topic as completed: $topicId")
        } catch (e: Exception) {
            Log.e("TopicRepository", "Error marking topic as completed: ${e.message}", e)
            throw e
        }
    }
    
    override suspend fun getTopicById(topicId: Long): TopicEntity? =
        topicDao.getTopicById(topicId)
    
    override suspend fun getCompletedTopicsCount(subjectId: Long): Int =
        topicDao.getCompletedTopicsCount(subjectId)
}
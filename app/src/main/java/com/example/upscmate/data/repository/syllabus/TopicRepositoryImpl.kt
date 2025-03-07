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

@Singleton
class TopicRepositoryImpl @Inject constructor(
    private val topicDao: TopicDao
) : TopicRepository {

    // Basic CRUD Operations
    override suspend fun getTopicById(topicId: Long): TopicEntity? =
        topicDao.getTopicById(topicId)

    override suspend fun insertTopic(topic: TopicEntity): Long {
        return try {
            android.util.Log.d("TopicRepository", "Inserting topic: ${topic.name}")
            val id = topicDao.insertTopic(topic)
            android.util.Log.d("TopicRepository", "Successfully inserted topic with ID: $id")
            id
        } catch (e: Exception) {
            android.util.Log.e("TopicRepository", "Error inserting topic: ${e.message}")
            throw e
        }
    }

    override suspend fun updateTopic(topic: TopicEntity) {
        try {
            topicDao.updateTopic(topic)
        } catch (e: Exception) {
            android.util.Log.e("TopicRepository", "Error updating topic: ${e.message}")
            throw e
        }
    }

    override suspend fun deleteTopic(topic: TopicEntity) {
        try {
            topicDao.deleteTopic(topic)
        } catch (e: Exception) {
            android.util.Log.e("TopicRepository", "Error deleting topic: ${e.message}")
            throw e
        }
    }

    override fun getTopicsBySubject(subjectId: Long): Flow<List<TopicEntity>> =
        topicDao.getTopicsBySubject(subjectId)
            .onStart { android.util.Log.d("TopicRepository", "Loading topics for subject: $subjectId") }
            .catch { e -> 
                android.util.Log.e("TopicRepository", "Error loading topics: ${e.message}")
                throw e
            }

    override suspend fun getTopicsBySubjectSync(subjectId: Long): List<TopicEntity> =
        topicDao.getTopicsBySubjectSync(subjectId)

    override suspend fun getTopicByName(name: String): TopicEntity? =
        topicDao.getTopicByName(name)

    override suspend fun getTopicBySubjectAndName(subjectId: Long, name: String): TopicEntity? =
        topicDao.getTopicBySubjectAndName(subjectId, name)

    override suspend fun insertTopicsSafely(topics: List<TopicEntity>) {
        topics.forEach { topic ->
            try {
                val existingTopic = topicDao.getTopicBySubjectAndName(topic.subjectId, topic.name)
                if (existingTopic == null) {
                    topicDao.insertTopic(topic)
                }
            } catch (e: Exception) {
                android.util.Log.e("TopicRepository", "Error creating topic ${topic.name}: ${e.message}")
            }
        }
    }

    // Topic Status and Progress
    override suspend fun updateTopicProgress(
        topicId: Long,
        preparationType: PreparationType,
        progress: Float
    ): Boolean {
        return try {
            when (preparationType) {
                PreparationType.PRELIMS -> topicDao.updatePrelimsProgress(topicId, progress)
                PreparationType.MAINS -> topicDao.updateMainsProgress(topicId, progress)
                PreparationType.BOTH -> topicDao.updateBothProgress(topicId, progress)
            }
            
            // Update status based on progress
            if (progress >= 1.0f) {
                updateTopicStatus(topicId, TopicStatus.COMPLETED)
            } else if (progress > 0f) {
                updateTopicStatus(topicId, TopicStatus.IN_PROGRESS)
            }
            true
        } catch (e: Exception) {
            android.util.Log.e("TopicRepository", "Error updating topic progress: ${e.message}")
            false
        }
    }

    override suspend fun updateTopicStatus(topicId: Long, status: TopicStatus) {
        try {
            topicDao.updateTopicStatus(topicId, status)
        } catch (e: Exception) {
            android.util.Log.e("TopicRepository", "Error updating topic status: ${e.message}")
            throw e
        }
    }

    override suspend fun markTopicAsStudied(topicId: Long) {
        try {
            topicDao.markTopicAsStudied(topicId)
        } catch (e: Exception) {
            android.util.Log.e("TopicRepository", "Error marking topic as studied: ${e.message}")
            throw e
        }
    }

    override suspend fun markTopicAsCompleted(topicId: Long) {
        try {
            topicDao.markTopicAsCompleted(topicId)
        } catch (e: Exception) {
            android.util.Log.e("TopicRepository", "Error marking topic as completed: ${e.message}")
            throw e
        }
    }

    override suspend fun updateTopicPrelimsProgress(topicId: Long, progress: Float) =
        topicDao.updatePrelimsProgress(topicId, progress)

    override suspend fun updateTopicMainsProgress(topicId: Long, progress: Float) =
        topicDao.updateMainsProgress(topicId, progress)

    override suspend fun updateTopicBothProgress(topicId: Long, progress: Float) {
        try {
            topicDao.updateTopicBothProgress(topicId, progress)
            when {
                progress >= 1.0f -> updateTopicStatus(topicId, TopicStatus.COMPLETED)
                progress > 0f -> updateTopicStatus(topicId, TopicStatus.IN_PROGRESS)
                else -> {}
            }
        } catch (e: Exception) {
            android.util.Log.e("TopicRepository", "Error updating both progress: ${e.message}")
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

    override suspend fun updateTopicProgressByName(
        topicName: String,
        subjectId: Long?,
        progress: Float
    ): Boolean {
        return try {
            val topic = if (subjectId != null) {
                getTopicBySubjectAndName(subjectId, topicName)
            } else {
                getTopicByName(topicName)
            }
            topic?.let { updateTopicProgress(it.id, PreparationType.BOTH, progress) } ?: false
        } catch (e: Exception) {
            android.util.Log.e("TopicRepository", "Error updating topic progress by name: ${e.message}")
            false
        }
    }

    override suspend fun updateLastStudied(topicId: Long, timestamp: Long) =
        topicDao.updateLastStudied(topicId, timestamp)

    override suspend fun incrementRevisionCount(topicId: Long) =
        topicDao.incrementRevisionCount(topicId)

    // Topic Queries
    override fun getTopicsByStatus(subjectId: Long, status: TopicStatus): Flow<List<TopicEntity>> =
        topicDao.getTopicsByStatus(subjectId, status)

    override fun getInProgressTopics(limit: Int): Flow<List<TopicEntity>> =
        topicDao.getInProgressTopics(limit)

    override fun getStudiedTopics(subjectId: Long, minProgress: Float): Flow<List<TopicEntity>> =
        topicDao.getStudiedTopics(subjectId, minProgress)

    override fun getTopicsByPreparationType(
        subjectId: Long,
        preparationType: PreparationType
    ): Flow<List<TopicEntity>> = topicDao.getTopicsByPreparationType(subjectId, preparationType)

    // Hierarchical Structure
    override fun getChaptersBySubject(subjectId: Long): Flow<List<TopicEntity>> =
        topicDao.getChaptersBySubject(subjectId)

    override fun getTopicsByChapter(chapterId: Long): Flow<List<TopicEntity>> =
        topicDao.getTopicsByChapter(chapterId)

    override fun getSubtopicsByTopic(topicId: Long): Flow<List<TopicEntity>> =
        topicDao.getSubtopicsByTopic(topicId)

    override fun getChildrenForParent(parentId: Long): Flow<List<TopicEntity>> =
        topicDao.getChildrenForParent(parentId)

    // Statistics
    override suspend fun getCompletedTopicsCount(subjectId: Long): Int =
        topicDao.getCompletedTopicsCount(subjectId)

    override suspend fun getChildCountForParent(parentId: Long): Int =
        topicDao.getChildCountForParent(parentId)
}
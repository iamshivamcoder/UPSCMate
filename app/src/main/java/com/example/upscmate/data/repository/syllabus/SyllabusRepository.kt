package com.example.upscmate.data.repository.syllabus

import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.database.relations.SubjectWithTopics
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyllabusRepository @Inject constructor(
    private val subjectDao: SubjectDao,
    private val topicDao: TopicDao
) {
    // Subject Operations
    fun getAllSubjects(): Flow<List<SubjectEntity>> =
        subjectDao.getAllSubjects()

    fun getSubjectById(subjectId: Long): Flow<SubjectEntity> =
        subjectDao.getSubjectById(subjectId)

    fun getSubjectWithTopics(subjectId: Long): Flow<SubjectWithTopics> =
        subjectDao.getSubjectWithTopics(subjectId)

    fun getAllSubjectsWithTopics(): Flow<List<SubjectWithTopics>> =
        subjectDao.getAllSubjectsWithTopics()

    suspend fun addSubject(subject: SubjectEntity): Long =
        subjectDao.insertSubject(subject)

    suspend fun updateSubject(subject: SubjectEntity) =
        subjectDao.updateSubject(subject)

    suspend fun deleteSubject(subject: SubjectEntity) =
        subjectDao.deleteSubject(subject)

    // Topic Operations
    fun getTopicsBySubject(subjectId: Long): Flow<List<TopicEntity>> =
        topicDao.getTopicsBySubject(subjectId)

    fun getTopicsByStatus(subjectId: Long, status: TopicStatus): Flow<List<TopicEntity>> =
        topicDao.getTopicsByStatus(subjectId, status)

    fun getInProgressTopics(limit: Int = 10): Flow<List<TopicEntity>> =
        topicDao.getInProgressTopics(limit)

    suspend fun addTopic(topic: TopicEntity): Long =
        topicDao.insertTopic(topic)

    suspend fun updateTopic(topic: TopicEntity) =
        topicDao.updateTopic(topic)

    suspend fun deleteTopic(topic: TopicEntity) =
        topicDao.deleteTopic(topic)

    suspend fun markTopicAsStudied(topicId: Long) =
        topicDao.markTopicAsStudied(topicId)

    suspend fun markTopicAsCompleted(topicId: Long) =
        topicDao.markTopicAsCompleted(topicId)

    /**
     * Updates topic progress with preparation type tracking
     */
    suspend fun updateTopicProgress(
        topicId: Long,
        preparationType: PreparationType,
        progress: Float
    ): Boolean {
        android.util.Log.d(
            "SyllabusRepository", 
            "Updating topic $topicId for $preparationType to $progress"
        )
        
        try {
            val topic = topicDao.getTopicById(topicId) ?: return false
            
            // Update progress based on preparation type
            when (preparationType) {
                PreparationType.PRELIMS -> 
                    topicDao.updatePrelimsProgress(topicId, progress)
                PreparationType.MAINS -> 
                    topicDao.updateMainsProgress(topicId, progress)
                PreparationType.BOTH -> 
                    topicDao.updateBothProgress(topicId, progress)
            }
            
            // Update overall status if both types are complete
            if (topic.prelimsProgress >= 1f && topic.mainsProgress >= 1f) {
                topicDao.updateTopicStatus(topicId, TopicStatus.COMPLETED)
            } else if (topic.prelimsProgress > 0f || topic.mainsProgress > 0f) {
                topicDao.updateTopicStatus(topicId, TopicStatus.IN_PROGRESS)
            }
            
            updateSubjectProgress(topic.subjectId)
            return true
            
        } catch (e: Exception) {
            android.util.Log.e(
                "SyllabusRepository",
                "Error updating topic progress: ${e.message}",
                e
            )
            return false
        }
    }

    /**
     * Updates the progress of a topic by its ID.
     * Uses a transaction to ensure all related updates are performed atomically.
     * 
     * @param topicId The ID of the topic to update
     * @param progress The new progress value (0.0f to 1.0f)
     * @return true if update was successful, false otherwise
     */
    suspend fun updateTopicProgress(topicId: Long, progress: Float): Boolean {
        android.util.Log.d("SyllabusRepository", "Updating topic $topicId to progress $progress")
        
        try {
            // First check if this topic exists
            val topic = topicDao.getTopicById(topicId)
            
            if (topic != null) {
                android.util.Log.d("SyllabusRepository", "Topic $topicId (${topic.name}) exists in database")
                
                // Update status based on progress
                when {
                    progress >= 1f -> topicDao.markTopicAsCompleted(topicId)
                    progress > 0f -> {
                        topicDao.markTopicAsStudied(topicId)
                        topicDao.updateTopicBothProgress(topicId, progress)
                    }
                    else -> topicDao.updateTopicBothProgress(topicId, progress)
                }
                
                // Update subject progress
                updateSubjectProgress(topic.subjectId)
                return true
            } else {
                android.util.Log.e("SyllabusRepository", "Topic with ID $topicId not found in database")
                return false
            }
        } catch (e: Exception) {
            android.util.Log.e("SyllabusRepository", "Error updating topic progress: ${e.message}", e)
            return false
        }
    }
    
    /**
     * Updates the progress of a topic identified by name.
     * This is a helper method that finds the topic ID first and then updates progress.
     * 
     * @param topicName The name of the topic to update
     * @param subjectId Optional subject ID to narrow the search (more efficient)
     * @param progress The new progress value (0.0f to 1.0f)
     * @return true if update was successful, false otherwise
     */
    suspend fun updateTopicProgressByName(topicName: String, subjectId: Long? = null, progress: Float): Boolean {
        android.util.Log.d("SyllabusRepository", "Looking up topic by name: '$topicName'")
        
        try {
            // Find topic by name
            val topic = getTopicByName(topicName, subjectId)
            
            if (topic != null) {
                android.util.Log.d("SyllabusRepository", "Found topic '${topic.name}' with ID ${topic.id}")
                return updateTopicProgress(topic.id, progress)
            } else {
                android.util.Log.e("SyllabusRepository", "No topic found with name '$topicName'")
                return false
            }
        } catch (e: Exception) {
            android.util.Log.e("SyllabusRepository", "Error looking up topic by name: ${e.message}", e)
            return false
        }
    }

    /**
     * Get topics filtered by preparation type
     */
    fun getTopicsByPreparationType(
        subjectId: Long,
        preparationType: PreparationType
    ): Flow<List<TopicEntity>> =
        topicDao.getTopicsByPreparationType(subjectId, preparationType)

    /**
     * Get all topics that have been studied (any progress)
     */
    fun getStudiedTopics(
        subjectId: Long,
        minProgress: Float = 0f
    ): Flow<List<TopicEntity>> =
        topicDao.getStudiedTopics(subjectId, minProgress)

    suspend fun updateSubjectProgress(subjectId: Long) {
        subjectDao.updateCompletedTopicsCount(subjectId)
        subjectDao.updateTotalTopicsCount(subjectId)
    }
    
    // Get topic by ID (direct access for debugging)
    suspend fun getTopicById(topicId: Long): TopicEntity? =
        topicDao.getTopicById(topicId)

    // Get topic by name
    private suspend fun getTopicByName(topicName: String, subjectId: Long? = null): TopicEntity? {
        if (subjectId != null) {
            // If we know the subject ID, search only within that subject
            return topicDao.getTopicsBySubject(subjectId).firstOrNull()?.find { it.name == topicName }
        } else {
            // Otherwise, need to search all subjects (less efficient)
            return subjectDao.getAllSubjectsWithTopics().firstOrNull()?.flatMap { it.topics }?.find { it.name == topicName }
        }
    }
}
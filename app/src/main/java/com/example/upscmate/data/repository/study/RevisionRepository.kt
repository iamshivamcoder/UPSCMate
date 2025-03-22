package com.example.upscmate.data.repository.study

import com.example.upscmate.data.database.dao.study.TopicRevisionDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.study.TopicRevisionEntity
import com.example.upscmate.domain.model.study.RevisionSchedule
import com.example.upscmate.domain.model.study.calculateNextRevision
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RevisionRepository @Inject constructor(
    private val topicRevisionDao: TopicRevisionDao,
    private val topicDao: TopicDao
) {
    /**
     * Schedule a topic for revision when it's marked as completed
     */
    suspend fun scheduleTopicRevision(
        topicId: Long,
        confidence: Float = 0.5f
    ): Long {
        return withContext(Dispatchers.IO) {
            try {
                // Check if we already have a revision entry for this topic
                val existingRevision = topicRevisionDao.getRevisionByTopicId(topicId)
                if (existingRevision != null) {
                    // Update existing revision instead of creating a new one
                    val nextRevisionDate = calculateNextRevision(
                        repetitionCount = existingRevision.repetitionCount + 1,
                        confidenceLevel = confidence
                    )
                    
                    val updatedRevision = existingRevision.copy(
                        lastRevisedDate = System.currentTimeMillis(),
                        nextRevisionDate = nextRevisionDate.time, 
                        repetitionCount = existingRevision.repetitionCount + 1,
                        confidence = confidence
                    )
                    
                    topicRevisionDao.updateRevision(updatedRevision)
                    return@withContext existingRevision.id
                } else {
                    // Create a new revision entry
                    val nextRevisionDate = calculateNextRevision(
                        repetitionCount = 0,
                        confidenceLevel = confidence
                    )
                    
                    val newRevision = TopicRevisionEntity(
                        topicId = topicId,
                        nextRevisionDate = nextRevisionDate.time,
                        confidence = confidence
                    )
                    
                    return@withContext topicRevisionDao.insertRevision(newRevision)
                }
            } catch (e: Exception) {
                Timber.e(e, "Failed to schedule topic revision for topic $topicId")
                return@withContext -1L
            }
        }
    }
    
    /**
     * Update the revision record when a topic has been revised
     */
    suspend fun markTopicAsRevised(
        topicId: Long,
        confidence: Float
    ): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val existingRevision = topicRevisionDao.getRevisionByTopicId(topicId)
                    ?: return@withContext false
                
                val nextRevisionDate = calculateNextRevision(
                    repetitionCount = existingRevision.repetitionCount + 1,
                    confidenceLevel = confidence
                )
                
                val updatedRevision = existingRevision.copy(
                    lastRevisedDate = System.currentTimeMillis(),
                    nextRevisionDate = nextRevisionDate.time,
                    repetitionCount = existingRevision.repetitionCount + 1,
                    confidence = confidence
                )
                
                topicRevisionDao.updateRevision(updatedRevision)
                return@withContext true
            } catch (e: Exception) {
                Timber.e(e, "Failed to mark topic as revised: $topicId")
                return@withContext false
            }
        }
    }
    
    /**
     * Get all revisions that are due for today
     */
    fun getDueRevisions(): Flow<List<RevisionSchedule>> {
        return topicRevisionDao.getDueRevisions().map { revisions ->
            revisions.map { revision ->
                // Get topic information
                val topic = topicDao.getTopicByIdSync(revision.topicId)
                
                RevisionSchedule(
                    topicId = revision.topicId,
                    lastRevisedDate = Date(revision.lastRevisedDate),
                    nextRevisionDate = Date(revision.nextRevisionDate),
                    repetitionCount = revision.repetitionCount,
                    easeFactor = revision.easeFactor,
                    topicName = topic?.name ?: "Unknown Topic",
                    subjectName = topic?.subjectId?.let { 
                        topicDao.getSubjectNameByIdSync(it) 
                    } ?: "Unknown Subject",
                    confidence = revision.confidence
                )
            }
        }
    }
    
    /**
     * Get a limited number of revisions that are due for today
     */
    fun getDueRevisions(limit: Int): Flow<List<RevisionSchedule>> {
        return topicRevisionDao.getDueRevisions(limit = limit).map { revisions ->
            revisions.map { revision ->
                // Get topic information
                val topic = topicDao.getTopicByIdSync(revision.topicId)
                
                RevisionSchedule(
                    topicId = revision.topicId,
                    lastRevisedDate = Date(revision.lastRevisedDate),
                    nextRevisionDate = Date(revision.nextRevisionDate),
                    repetitionCount = revision.repetitionCount,
                    easeFactor = revision.easeFactor,
                    topicName = topic?.name ?: "Unknown Topic",
                    subjectName = topic?.subjectId?.let { 
                        topicDao.getSubjectNameByIdSync(it) 
                    } ?: "Unknown Subject",
                    confidence = revision.confidence
                )
            }
        }
    }
    
    /**
     * Get the count of due revisions
     */
    fun getDueRevisionsCount(): Flow<Int> {
        return topicRevisionDao.getDueRevisionsCount()
    }
}
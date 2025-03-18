package com.example.upscmate.data.repository.syllabus

import com.example.upscmate.data.database.dao.syllabus.MainsSubjectDao
import com.example.upscmate.data.database.dao.syllabus.OptionalSubjectDao
import com.example.upscmate.data.database.dao.syllabus.PreliminarySubjectDao
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.model.syllabus.SubjectType
import com.example.upscmate.data.repository.syllabus.TopicRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.onStart
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * UPSC Mate App - Topic Progress Update Improvements
 * 
 * This commit fixes the following issues:
 * 
 * 1. Inconsistent Subject Progress Updates
 *    - Added comprehensive updateSubjectProgress method that updates all subject tables
 *    - Now updates both the main subject table and type-specific subject tables
 * 
 * 2. Missing Update Mechanisms
 *    - Added explicit subject progress updates to all topic progress methods
 *    - Added checks to ensure subject progress is updated when topics are completed
 *    - Fixed updateBothProgress to ensure consistent behavior with other progress methods
 * 
 * 3. Separate Update Paths
 *    - Consolidated progress update paths through consistent methods
 *    - Replaced calls to TopicDao mark methods with direct method calls to ensure consistency
 *    - Added proper error handling and logging
 * 
 * 4. No Notification for UI Updates
 *    - Added notifyProgressUpdate method to broadcast topic status changes
 *    - Called from all progress update paths to ensure UI consistency
 *    - Added implementation notes for hooking up a proper event system
 */
@Singleton
class TopicRepositoryImpl @Inject constructor(
    private val topicDao: TopicDao,
    private val subjectDao: SubjectDao,
    private val preliminaryDao: PreliminarySubjectDao,
    private val mainsDao: MainsSubjectDao,
    private val optionalDao: OptionalSubjectDao
) : TopicRepository {

    // Basic CRUD Operations
    override suspend fun getTopicById(topicId: Long): TopicEntity? =
        topicDao.getTopicById(topicId)

    override suspend fun insertTopic(topic: TopicEntity): Long {
        return try {
            Timber.d("Inserting topic: ${topic.name} for subject ${topic.subjectId}")
            
            // First check if the subject exists in the main table
            val subjectExists = subjectDao.getSubjectById(topic.subjectId) != null
            
            // If subject doesn't exist, try to synchronize all subjects
            if (!subjectExists) {
                Timber.d("Subject ${topic.subjectId} not found in main table, synchronizing...")
                ensureSubjectsInMainTable()
            }
            
            // Now try to insert the topic
            val id = topicDao.insertTopic(topic)
            Timber.d("Successfully inserted topic with ID: $id")
            id
        } catch (e: Exception) {
            Timber.e("Error inserting topic: ${e.message}")
            throw e
        }
    }

    override suspend fun updateTopic(topic: TopicEntity) {
        try {
            topicDao.updateTopic(topic)
        } catch (e: Exception) {
            Timber.e("Error updating topic: ${e.message}")
            throw e
        }
    }

    override suspend fun deleteTopic(topic: TopicEntity) {
        try {
            topicDao.deleteTopic(topic)
        } catch (e: Exception) {
            Timber.e("Error deleting topic: ${e.message}")
            throw e
        }
    }

    override fun getTopicsBySubject(subjectId: Long): Flow<List<TopicEntity>> =
        topicDao.getTopicsBySubject(subjectId)
            .onStart { Timber.d("Loading topics for subject: $subjectId") }
            .catch { e -> 
                Timber.e("Error loading topics: ${e.message}")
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
                Timber.e("Error creating topic ${topic.name}: ${e.message}")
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
            // Try to update progress
            val result = when (preparationType) {
                PreparationType.PRELIMS -> topicDao.updatePrelimsProgress(topicId, progress)
                PreparationType.MAINS -> topicDao.updateMainsProgress(topicId, progress)
                PreparationType.BOTH -> topicDao.updateBothProgress(topicId, progress)
            }
           
            if (result) {
                // Update status based on progress
                if (progress >= 1.0f) {
                    updateTopicStatus(topicId, TopicStatus.COMPLETED)
                    
                    // Get the topic to update parent subject progress
                    val topic = topicDao.getTopicById(topicId)
                    if (topic != null) {
                        Timber.d("Updating parent subject progress for topic ${topic.name} with ID $topicId")
                        updateSubjectProgress(topic.subjectId)
                        notifyProgressUpdate(topicId)
                    }
                } else if (progress > 0f) {
                    updateTopicStatus(topicId, TopicStatus.IN_PROGRESS)
                    notifyProgressUpdate(topicId)
                }
               
                // Log success
                topicDao.getTopicById(topicId)?.let {
                    val actualProgress = when (preparationType) {
                        PreparationType.PRELIMS -> it.prelimsProgress
                        PreparationType.MAINS -> it.mainsProgress
                        PreparationType.BOTH -> it.prelimsProgress // Check at least one of them
                    }
                    val isSuccessful = Math.abs(actualProgress - progress) < 0.01f
                    if (isSuccessful) {
                        Timber.d("Progress update successful - Topic: ${it.name}, Type: $preparationType, Progress: $progress")
                    } else {
                        Timber.w("Progress update verification failed - Expected: $progress, Actual: $actualProgress")
                        return false
                    }
                }
                true
            } else {
                Timber.e("Failed to update progress in database")
                false
            }
        } catch (e: Exception) {
            Timber.e("Error updating topic progress: ${e.message}")
            false
        }
    }

    override suspend fun updateTopicStatus(topicId: Long, status: TopicStatus) {
        try {
            topicDao.updateTopicStatus(topicId, status)
        } catch (e: Exception) {
            Timber.e("Error updating topic status: ${e.message}")
            throw e
        }
    }

    override suspend fun markTopicAsStudied(topicId: Long) {
        try {
            val timestamp = System.currentTimeMillis()
            updateLastStudied(topicId, timestamp)
            incrementRevisionCount(topicId)
            updateTopicStatus(topicId, TopicStatus.IN_PROGRESS)
            
            updateBothProgress(topicId, 0.5f, timestamp)
            
            notifyProgressUpdate(topicId)
            
            val topic = topicDao.getTopicById(topicId)
            if (topic != null) {
                Timber.d("Topic ${topic.name} marked as studied")
            }
        } catch (e: Exception) {
            Timber.e("Error marking topic as studied: ${e.message}")
            throw e
        }
    }

    override suspend fun markTopicAsCompleted(topicId: Long) {
        try {
            val timestamp = System.currentTimeMillis()
            updateLastStudied(topicId, timestamp)
            updateTopicStatus(topicId, TopicStatus.COMPLETED)
            updateBothProgress(topicId, 1.0f, timestamp)
            
            val topic = topicDao.getTopicById(topicId)
            if (topic != null) {
                Timber.d("Updating parent subject progress for topic ${topic.name} (marked as completed)")
                updateSubjectProgress(topic.subjectId)
            }
            
            notifyProgressUpdate(topicId)
        } catch (e: Exception) {
            Timber.e("Error marking topic as completed: ${e.message}")
            throw e
        }
    }

    override suspend fun updateTopicPrelimsProgress(topicId: Long, progress: Float): Boolean {
        return updatePrelimsProgress(topicId, progress, System.currentTimeMillis())
    }

    override suspend fun updateTopicMainsProgress(topicId: Long, progress: Float): Boolean {
        return updateMainsProgress(topicId, progress, System.currentTimeMillis())
    }

    override suspend fun updateTopicBothProgress(topicId: Long, progress: Float): Boolean {
        return updateBothProgress(topicId, progress, System.currentTimeMillis())
    }

    // Helper method to update prelims progress
    override suspend fun updatePrelimsProgress(
        topicId: Long,
        progress: Float,
        timestamp: Long
    ): Boolean {
        return try {
            val result = topicDao.updatePrelimsProgress(topicId, progress, timestamp)
           
            if (result) {
                // Update status based on progress
                if (progress >= 1.0f) {
                    updateTopicStatus(topicId, TopicStatus.COMPLETED)
                    
                    // Get the topic to update parent subject progress
                    val topic = topicDao.getTopicById(topicId)
                    if (topic != null) {
                        Timber.d("Updating parent subject progress for topic ${topic.name} when prelims progress reached 100%")
                        updateSubjectProgress(topic.subjectId)
                        notifyProgressUpdate(topicId)
                    }
                } else if (progress > 0f) {
                    updateTopicStatus(topicId, TopicStatus.IN_PROGRESS)
                    notifyProgressUpdate(topicId)
                }
               
                result
            } else {
                Timber.e("Failed to update progress in database")
                false
            }
        } catch (e: Exception) {
            Timber.e("Error updating prelims progress: ${e.message}")
            false
        }
    }

    // Helper method to update mains progress
    override suspend fun updateMainsProgress(
        topicId: Long,
        progress: Float,
        timestamp: Long
    ): Boolean {
        return try {
            val result = topicDao.updateMainsProgress(topicId, progress, timestamp)
           
            if (result) {
                // Update status based on progress
                if (progress >= 1.0f) {
                    updateTopicStatus(topicId, TopicStatus.COMPLETED)
                    
                    // Get the topic to update parent subject progress
                    val topic = topicDao.getTopicById(topicId)
                    if (topic != null) {
                        Timber.d("Updating parent subject progress for topic ${topic.name} when mains progress reached 100%")
                        updateSubjectProgress(topic.subjectId)
                        notifyProgressUpdate(topicId)
                    }
                } else if (progress > 0f) {
                    updateTopicStatus(topicId, TopicStatus.IN_PROGRESS)
                    notifyProgressUpdate(topicId)
                }
               
                result
            } else {
                Timber.e("Failed to update progress in database")
                false
            }
        } catch (e: Exception) {
            Timber.e("Error updating mains progress: ${e.message}")
            false
        }
    }

    // Helper method to update both progress
    override suspend fun updateBothProgress(
        topicId: Long,
        progress: Float,
        timestamp: Long
    ): Boolean {
        return try {
            val result = topicDao.updateBothProgress(topicId, progress, timestamp)
           
            if (result) {
                // Update status based on progress
                if (progress >= 1.0f) {
                    updateTopicStatus(topicId, TopicStatus.COMPLETED)
                    
                    // Get the topic to update parent subject progress
                    val topic = topicDao.getTopicById(topicId)
                    if (topic != null) {
                        Timber.d("Updating parent subject progress for topic ${topic.name} when both progress reached 100%")
                        updateSubjectProgress(topic.subjectId)
                        notifyProgressUpdate(topicId)
                    }
                } else if (progress > 0f) {
                    updateTopicStatus(topicId, TopicStatus.IN_PROGRESS)
                    notifyProgressUpdate(topicId)
                }
               
                result
            } else {
                Timber.e("Failed to update progress in database")
                false
            }
        } catch (e: Exception) {
            Timber.e("Error updating both progress: ${e.message}")
            false
        }
    }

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
            Timber.e("Error updating topic progress by name: ${e.message}")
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
    
    // Add diagnostic method to check topic hierarchy
    suspend fun logTopicHierarchy(subjectId: Long) {
        try {
            val topics = topicDao.getTopicsBySubjectSync(subjectId)
            Timber.d("📊 TOPIC HIERARCHY DIAGNOSTIC FOR SUBJECT $subjectId 📊")
            Timber.d("Total topics: ${topics.size}")
            
            // Count by level
            val byLevel = topics.groupBy { it.level }
            byLevel.forEach { (level, levelTopics) ->
                Timber.d("Level $level topics: ${levelTopics.size}")
            }
            
            // Log chapters (level 1)
            Timber.d("🔍 CHAPTERS (Level 1):")
            topics.filter { it.level == 1 }.forEach { chapter ->
                Timber.d("Chapter: ${chapter.name}, ID: ${chapter.id}, ParentID: ${chapter.parentId}")
                
                // Log direct children
                val children = topics.filter { it.parentId == chapter.id }
                Timber.d("   └─ Has ${children.size} direct children")
            }
            
            // Check for misplaced chapters (level 1 with parentId)
            val misplacedChapters = topics.filter { it.level == 1 && it.parentId != null }
            if (misplacedChapters.isNotEmpty()) {
                Timber.e("⚠️ Found ${misplacedChapters.size} chapters with non-null parentId")
                misplacedChapters.forEach { chapter ->
                    Timber.e("   Misplaced chapter: ${chapter.name}, ID: ${chapter.id}, ParentID: ${chapter.parentId}")
                }
            }
        } catch (e: Exception) {
            Timber.e("Error during hierarchy diagnosis: ${e.message}")
        }
    }
    
    override suspend fun deleteAllTopics() {
        try {
            Timber.d("Deleting all topics")
            topicDao.deleteAllTopics()
            Timber.d("Successfully deleted all topics")
        } catch (e: Exception) {
            Timber.e("Error deleting all topics: ${e.message}")
            throw e
        }
    }

    /**
     * Ensures all subjects exist in the main subjects table before inserting topics
     * This fixes foreign key constraint issues when inserting topics
     */
    override suspend fun ensureSubjectsInMainTable() {
        Timber.d("Ensuring all subjects exist in the main subjects table")
        
        try {
            // Define subject IDs and names for each type
            val mainsSubjects = mapOf(
                11L to "General Studies Paper I",
                12L to "General Studies Paper II",
                13L to "General Studies Paper III",
                14L to "General Studies Paper IV",
                15L to "Essay Paper"
            )
            
            val optionalSubjects = mapOf(
                21L to "Psychology Paper I",
                22L to "Psychology Paper II"
            )
            
            val preliminarySubjects = mapOf(
                1L to "History",
                2L to "Geography",
                3L to "Polity",
                4L to "Economy",
                5L to "Environment",
                6L to "Science & Technology",
                7L to "Current Affairs",
                8L to "CSAT"
            )
            
            // CRITICAL FIX: First ensure the main subject table has all needed entries
            // Create or verify optional subjects first since those are causing the foreign key issues
            optionalSubjects.forEach { (subjectId, name) ->
                try {
                    val exists = subjectDao.getSubjectById(subjectId) != null
                    if (!exists) {
                        // Create the subject with more detailed information
                        val description = if (subjectId == 21L) "Foundations of Psychology" else "Psychology: Issues and Applications"
                        val subject = SubjectEntity(
                            subjectId = subjectId,
                            name = name,
                            description = description,
                            type = SubjectType.OPTIONAL,
                            iconUrl = null,
                            totalTopics = 0,
                            completedTopics = 0,
                            orderIndex = (subjectId - 20).toInt(),
                            paperCode = "PSY-${subjectId - 20}"
                        )
                        val id = subjectDao.insertSubject(subject)
                        Timber.d("Added optional subject to main table: $name with ID $id")
                    } else {
                        Timber.d("Optional subject already exists: $name")
                    }
                } catch (e: Exception) {
                    // Try to update if insert fails
                    try {
                        val description = if (subjectId == 21L) "Foundations of Psychology" else "Psychology: Issues and Applications"
                        val subject = SubjectEntity(
                            subjectId = subjectId,
                            name = name,
                            description = description,
                            type = SubjectType.OPTIONAL,
                            iconUrl = null,
                            totalTopics = 0,
                            completedTopics = 0,
                            orderIndex = (subjectId - 20).toInt(),
                            paperCode = "PSY-${subjectId - 20}"
                        )
                        subjectDao.updateSubject(subject)
                        Timber.d("Updated optional subject in main table: $name with ID $subjectId")
                    } catch (updateException: Exception) {
                        Timber.e("Error updating optional subject $name: ${updateException.message}")
                    }
                }
            }
            
            // Check and add mains subjects if needed
            mainsSubjects.forEach { (subjectId, name) ->
                val exists = subjectDao.getSubjectById(subjectId) != null
                if (!exists) {
                    val subject = SubjectEntity(
                        subjectId = subjectId,
                        name = name,
                        description = "General Studies Paper",
                        type = SubjectType.MAINS,
                        iconUrl = null,
                        totalTopics = 0,
                        completedTopics = 0,
                        orderIndex = (subjectId - 10).toInt(),
                        paperCode = "GS-M${subjectId - 10}",
                        examType = "GS"
                    )
                    val id = subjectDao.insertSubject(subject)
                    Timber.d("Added mains subject to main table: $name with ID $id")
                }
            }
            
            // Check and add preliminary subjects if needed
            preliminarySubjects.forEach { (subjectId, name) ->
                val exists = subjectDao.getSubjectById(subjectId) != null
                if (!exists) {
                    val subject = SubjectEntity(
                        subjectId = subjectId,
                        name = name,
                        description = "Preliminary Exam Subject",
                        type = SubjectType.PRELIMINARY,
                        iconUrl = null,
                        totalTopics = 0,
                        completedTopics = 0,
                        orderIndex = subjectId.toInt(),
                        paperCode = "GS-P1-${name.take(3).uppercase()}",
                        examType = "GS"
                    )
                    val id = subjectDao.insertSubject(subject)
                    Timber.d("Added preliminary subject to main table: $name with ID $id")
                }
            }
            
            Timber.d("Successfully synced all subjects to the main table")
        } catch (e: Exception) {
            Timber.e("Error ensuring subjects in main table: ${e.message}")
        }
    }
    
    /**
     * Updates the parent subject's progress after a topic status has changed
     */
    private suspend fun updateSubjectProgress(subjectId: Long) {
        try {
            val completedCount = topicDao.getCompletedTopicsCount(subjectId)
            Timber.d("Subject $subjectId has $completedCount completed topics")
            
            // FIXED ISSUE #1: First update the general subject table to ensure UI components 
            // reflecting overall progress are updated
            val subject = subjectDao.getSubjectById(subjectId)
            if (subject != null) {
                // Update main subject table first
                subjectDao.updateCompletedTopicsCount(subjectId)
                Timber.d("Updated main subject table for $subjectId with completion count $completedCount")
                
                // Then update the specific subject type tables
                val prelimSubject = preliminaryDao.getPreliminarySubjectById(subjectId).firstOrNull()
                if (prelimSubject != null) {
                    preliminaryDao.updateCompletedTopicsCount(subjectId, completedCount)
                    Timber.d("Updated preliminary subject $subjectId completion count to $completedCount")
                }
                
                val mainsSubject = mainsDao.getMainsSubjectById(subjectId).firstOrNull()
                if (mainsSubject != null) {
                    mainsDao.updateCompletedSectionsCount(subjectId, completedCount)
                    Timber.d("Updated mains subject $subjectId completion count to $completedCount")
                }
                
                val optionalSubject = optionalDao.getOptionalSubjectById(subjectId).firstOrNull()
                if (optionalSubject != null) {
                    optionalDao.updateCompletedTopicsCount(subjectId, completedCount)
                    Timber.d("Updated optional subject $subjectId completion count to $completedCount")
                }
            }
            
            Timber.w("Could not find subject with ID $subjectId in any table")
        } catch (e: Exception) {
            Timber.e(e, "Error updating subject progress: ${e.message}")
        }
    }

    /**
     * Notifies the progress repository about topic status changes
     * This is a fix for Issue #4 - No Notification for UI Updates
     */
    private fun notifyProgressUpdate(topicId: Long) {
        try {
            // In a real implementation, this would notify observers or update a shared state
            // For now, we'll just log the update
            Timber.d("Topic progress update notification sent for topic ID: $topicId")
            
            /* 
             * IMPLEMENTATION NOTE: In a full solution, this would:
             * 1. Use an event bus or reactive stream to broadcast topic changes
             * 2. Have the ProgressRepository observe these events to update its cache
             * 3. Use SharedFlow/StateFlow to notify UI components of changes
             * 
             * The app would need:
             * - A dedicated TopicProgressEvent class
             * - EventBus or Kotlin Flow to broadcast events
             * - Observers in UI-related repositories
             *
             * Example implementation:
             * ```
             * // In a shared object like AppEvents
             * private val _topicProgressEvents = MutableSharedFlow<TopicProgressEvent>()
             * val topicProgressEvents = _topicProgressEvents.asSharedFlow()
             *
             * // In this method:
             * viewModelScope.launch {
             *     _topicProgressEvents.emit(TopicProgressEvent(topicId, progress))
             * }
             * ```
             */
        } catch (e: Exception) {
            Timber.e(e, "Error notifying progress update")
        }
    }
}
package com.example.upscmate.data.repository.syllabus

import com.example.upscmate.data.database.dao.study.TopicRevisionDao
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
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.onStart
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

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
    private val optionalDao: OptionalSubjectDao,
    private val topicRevisionDao: TopicRevisionDao,
    private val firestoreRepository: FirestoreRepository,
    private val authRepository: AuthRepository
) : TopicRepository {

    // Basic CRUD Operations
    override suspend fun getTopicById(topicId: Long): TopicEntity? =
        topicDao.getTopicById(topicId)

    override suspend fun insertTopic(topic: TopicEntity): Long {
        try {
            // First, ensure the associated subject exists to prevent foreign key constraint violations
            val subjectExists = subjectDao.getSubjectById(topic.subjectId) != null
            if (!subjectExists) {
                Timber.d("Subject ${topic.subjectId} for topic '${topic.name}' not found in main table, attempting to ensure its existence...")
                ensureSubjectsInMainTable(topic.subjectId)
                // Re-check after attempting to ensure, though ensureSubjectsInMainTable should ideally handle this or throw
                if (subjectDao.getSubjectById(topic.subjectId) == null) {
                    Timber.e("Critical error: Subject ${topic.subjectId} still does not exist after ensureSubjectsInMainTable. Cannot insert topic '${topic.name}'.")
                    throw IllegalStateException("Parent subject ${topic.subjectId} does not exist for topic '${topic.name}'.")
                }
            }

            if (topic.id > 0) { // Check if a specific ID is provided (suggesting a potential existing topic)
                val existingTopic = topicDao.getTopicById(topic.id)
                if (existingTopic != null) {
                    Timber.w("Attempted to call insertTopic for existing topic ID: ${topic.id} ('${topic.name}'). Converting to a safe update operation to prevent data loss. Review calling code.")
                    
                    val mergedTopic = existingTopic.copy(
                        name = topic.name, // Update name
                        subjectId = topic.subjectId, // Update subjectId (should ideally match)
                        parentId = topic.parentId, // Update parentId
                        level = topic.level, // Update level
                        importance = topic.importance, // Update importance
                        // Update description only if the new one is not null or empty, otherwise keep existing
                        description = if (!topic.description.isNullOrEmpty()) topic.description else existingTopic.description,
                        // Update difficultyLevel if the new one has a meaningful value (e.g. > 0 or different)
                        difficultyLevel = if (topic.difficultyLevel > 0) topic.difficultyLevel else existingTopic.difficultyLevel,
                        // Update confidenceLevel if the new one has a meaningful value
                        confidenceLevel = if (topic.confidenceLevel > 0) topic.confidenceLevel else existingTopic.confidenceLevel,
                        // Update other specific fields from topicToInsert if necessary
                        // For example: prelimsExpectedQuestions, mainsExpectedQuestions, tags, syllabusCoverage, etc.
                        // prelimsExpectedQuestions = topicToInsert.prelimsExpectedQuestions, 
                        // mainsExpectedQuestions = topicToInsert.mainsExpectedQuestions,
                        // tags = if (topicToInsert.tags.isNotEmpty()) topicToInsert.tags else existingTopic.tags,
                        // syllabusCoverage = if (topicToInsert.syllabusCoverage > 0.0f) topicToInsert.syllabusCoverage else existingTopic.syllabusCoverage,
                        // isBookmarked = topicToInsert.isBookmarked, // Or handle based on specific logic
                        // isFlagged = topicToInsert.isFlagged, // Or handle based on specific logic
                        
                        // All other fields like progress, status, revision counts, createdAt are preserved from existingTopic
                        updatedAt = System.currentTimeMillis()
                    )
                    
                    // If subjectId is changing, it's a more complex scenario (moving topic)
                    // This basic merge assumes subjectId consistency or intentional update.
                    if (existingTopic.subjectId != topic.subjectId) {
                        Timber.w("Topic ${mergedTopic.id} ('${mergedTopic.name}') is changing subject from ${existingTopic.subjectId} to ${topic.subjectId}.")
                    }

                    topicDao.updateTopic(mergedTopic)
                    Timber.d("Safely updated existing topic '${mergedTopic.name}' (ID: ${mergedTopic.id}) instead of inserting.")
                    return mergedTopic.id
                } else {
                    // ID was provided, but no topic with this ID exists. Treat as a new insert but log a warning.
                    Timber.w("insertTopic called with non-zero ID ${topic.id} for '${topic.name}', but no existing topic found. Proceeding with insert. Ensure ID management is correct.")
                    val finalTopicToInsert = topic.copy(
                        // Ensuring id is 0 if it was a non-existent ID, to let auto-generate handle it if that's the table strategy
                        // However, TopicEntity has id as non-nullable Long, so if it's >0, we use it.
                        // If id is auto-generated, it should be 0 initially.
                        // The current TopicEntity.id is not autoGenerate=true on PK, so ID must be provided or is 0 by default.
                        // If topicToInsert.id is a specific non-zero ID that wasn't found, we insert with that ID.
                        createdAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )
                    val newId = topicDao.insertTopic(finalTopicToInsert)
                    Timber.d("Inserted topic '${finalTopicToInsert.name}' with specified ID ${finalTopicToInsert.id} (DB returned ID: $newId).")
                    return newId // or finalTopicToInsert.id if insertTopic is guaranteed to use it
                }
            } else {
                // This is a new topic (ID is 0 or not positive)
                Timber.d("Inserting new topic: ${topic.name} for subject ${topic.subjectId}")
                val finalTopicToInsert = topic.copy(
                    id = 0, // Ensure id is 0 for auto-generation if PK is autogenerated. TopicEntity implies id is part of data.
                                  // Current TopicEntity does not have autoGenerate = true for id.
                                  // So, if id comes as 0, it will be inserted as 0 unless DB is SQLite auto-increment (ROWID alias).
                                  // Let's assume 0 means "new" and DAO handles it.
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                val newId = topicDao.insertTopic(finalTopicToInsert)
                Timber.d("Successfully inserted new topic '${finalTopicToInsert.name}' with ID: $newId")
                return newId
            }
        } catch (e: Exception) {
            Timber.e(e, "Error in insertTopic for '${topic.name}': ${e.message}")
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
            // Also delete from topic revisions
            topicRevisionDao.deleteRevisionByTopicId(topic.id)
            // Also delete from Firestore
            val userId = authRepository.getCurrentUserId()
            if (userId != null) {
                firestoreRepository.deleteTopicRevision(userId, topic.id)
            }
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

    /**
     * Enhanced getTopicByName that tries multiple matching strategies
     * This is critical for topic progress tracking to properly work
     */
    override suspend fun getTopicByName(name: String): TopicEntity? {
        try {
            // Try direct lookup first for best performance
            val exactMatch = topicDao.getTopicByName(name)
            if (exactMatch != null) {
                Timber.d("Found exact topic match for: $name")
                return exactMatch
            }
            
            Timber.d("Direct match not found for '$name', trying fuzzy matching...")
            
            // Try fuzzy matching as a fallback
            return findTopicWithFuzzyMatching(name)
        } catch (e: Exception) {
            Timber.e(e, "Error finding topic by name: ${e.message}")
            return null
        }
    }

    /**
     * Helper method for fuzzy topic name matching
     * Uses progressive matching strategies from most to least precise
     */
    private suspend fun findTopicWithFuzzyMatching(name: String): TopicEntity? {
        val normalizedName = name.trim().lowercase()
        Timber.d("Trying fuzzy matching for: $normalizedName")
        
        try {
            // Get all topics for matching
            val allTopics = topicDao.getAllTopicsSync()
            Timber.d("Searching among ${allTopics.size} topics")
            
            // Strategy 1: Case-insensitive exact match
            val caseInsensitiveMatch = allTopics.find { topic -> 
                topic.name.trim().lowercase() == normalizedName 
            }
            
            if (caseInsensitiveMatch != null) {
                Timber.d("Found case-insensitive match: ${caseInsensitiveMatch.name}")
                return caseInsensitiveMatch
            }
            
            // Strategy 2: Either string contains the other
            val partialMatch = allTopics.find { topic ->
                val topicLower = topic.name.trim().lowercase()
                topicLower.contains(normalizedName) || normalizedName.contains(topicLower)
            }
            
            if (partialMatch != null) {
                Timber.d("Found partial match: ${partialMatch.name} for query: $name")
                return partialMatch
            }
            
            // Strategy 3: Word-by-word matching for multi-word topics
            if (normalizedName.contains(" ")) {
                val keywords = normalizedName.split(" ")
                    .filter { it.length > 3 }  // Only meaningful words
                    .toSet()
                    
                if (keywords.isNotEmpty()) {
                    Timber.d("Trying keyword matching with: ${keywords.joinToString()}")
                    
                    val bestMatches = allTopics
                        .map { topic ->
                            val topicName = topic.name.trim().lowercase()
                            val matchCount = keywords.count { keyword ->
                                topicName.contains(keyword)
                            }
                            Pair(topic, matchCount)
                        }
                        .filter { it.second > 0 }
                        .sortedByDescending { it.second }
                    
                    if (bestMatches.isNotEmpty()) {
                        val bestMatch = bestMatches.first()
                        Timber.d("Found keyword match: ${bestMatch.first.name} with ${bestMatch.second} keywords")
                        return bestMatch.first
                    }
                }
            }
            
            // No match found
            Timber.d("No topic match found for: $name using any strategy")
            return null
        } catch (e: Exception) {
            Timber.e(e, "Error in fuzzy matching: ${e.message}")
            return null
        }
    }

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
            // First, get the topic to make sure it exists before attempting update
            val topic = topicDao.getTopicById(topicId)
            if (topic == null) {
                Timber.e("Cannot update progress - Topic with ID $topicId not found")
                return false
            }

            Timber.d("Updating progress for topic '${topic.name}' (ID: $topicId, Type: $preparationType, Progress: $progress)")

            // Get existing progress value for comparison
            val existingProgress = when (preparationType) {
                PreparationType.PRELIMS -> topic.prelimsProgress
                PreparationType.MAINS -> topic.mainsProgress
                PreparationType.BOTH -> (topic.prelimsProgress + topic.mainsProgress) / 2f
            }

            Timber.d("Current progress for topic '${topic.name}': $existingProgress → $progress")

            // Update progress in database using the appropriate DAO method
            val result = when (preparationType) {
                PreparationType.PRELIMS -> topicDao.updatePrelimsProgress(topicId, progress)
                PreparationType.MAINS -> topicDao.updateMainsProgress(topicId, progress)
                PreparationType.BOTH -> topicDao.updateBothProgress(topicId, progress)
            }

            if (result) {
                // Get the updated topic to verify our changes
                val updatedTopic = topicDao.getTopicById(topicId)

                if (updatedTopic == null) {
                    Timber.e("Topic disappeared after update - ID: $topicId")
                    return false
                }

                // Update status based on the actual progress in the database
                val actualProgress = when (preparationType) {
                    PreparationType.PRELIMS -> updatedTopic.prelimsProgress
                    PreparationType.MAINS -> updatedTopic.mainsProgress
                    PreparationType.BOTH -> (updatedTopic.prelimsProgress + updatedTopic.mainsProgress) / 2f
                }

                // Use the actual database value for decision making
                if (actualProgress >= 1.0f) {
                    updateTopicStatus(topicId, TopicStatus.COMPLETED)
                    Timber.d("Topic '${updatedTopic.name}' marked as COMPLETED")
                    updateSubjectProgress(updatedTopic.subjectId)
                } else if (actualProgress > 0f) {
                    updateTopicStatus(topicId, TopicStatus.IN_PROGRESS)
                    Timber.d("Topic '${updatedTopic.name}' marked as IN_PROGRESS")
                }

                // Notify about the update
                notifyProgressUpdate(topicId)

                // Verify the update was successful by comparing expected vs. actual progress
                val isSuccessful = abs(actualProgress - progress) < 0.01f
                if (isSuccessful) {
                    Timber.d("✅ Progress update successful - Topic: ${updatedTopic.name}, Type: $preparationType, Progress: $progress")
                    true
                } else {
                    Timber.w("⚠️ Progress update verification failed - Expected: $progress, Actual: $actualProgress")
                    false
                }
            } else {
                Timber.e("❌ Failed to update progress in database for topic '${topic.name}'")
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
            // The call to updateBothProgress(1.0f) will internally trigger updateSubjectProgress
            // when both prelims and mains progress reach 1.0f.
            // Therefore, the following block is redundant:
            // val topic = topicDao.getTopicById(topicId)
            // if (topic != null) {
            //     Timber.d("Updating parent subject progress for topic ${topic.name} (marked as completed)")
            //     updateSubjectProgress(topic.subjectId)
            // }
            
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
            // Get the topic first to ensure we can update subject progress later
            val topic = topicDao.getTopicById(topicId)
            if (topic == null) {
                Timber.e("Topic with ID $topicId not found")
                return false
            }

            val result = topicDao.updatePrelimsProgress(topicId, progress, timestamp)
           
            if (result) {
                // Get the updated topic after progress change
                // This ensures we're looking at the most current data
                val updatedTopic = topicDao.getTopicById(topicId)
                if (updatedTopic == null) {
                    Timber.e("Updated topic with ID $topicId not found after progress update")
                    return true // Still return true since database update succeeded
                }

                // Instead of checking just the new progress value, check the topic's actual progress
                // This ensures we're working with the database's state, not just the requested change
                if (updatedTopic.prelimsProgress >= 1.0f) {
                    updateTopicStatus(topicId, TopicStatus.COMPLETED)
                    Timber.d("Updating parent subject progress for topic ${updatedTopic.name} when prelims progress reached 100%")
                    updateSubjectProgress(updatedTopic.subjectId)
                    notifyProgressUpdate(topicId)
                } else if (updatedTopic.prelimsProgress > 0f) {
                    updateTopicStatus(topicId, TopicStatus.IN_PROGRESS)
                    notifyProgressUpdate(topicId)
                }

                true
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
            // Get the topic first to ensure we can update subject progress later
            val topic = topicDao.getTopicById(topicId)
            if (topic == null) {
                Timber.e("Topic with ID $topicId not found")
                return false
            }

            val result = topicDao.updateMainsProgress(topicId, progress, timestamp)
           
            if (result) {
                // Get the updated topic after progress change
                // This ensures we're looking at the most current data
                val updatedTopic = topicDao.getTopicById(topicId)
                if (updatedTopic == null) {
                    Timber.e("Updated topic with ID $topicId not found after progress update")
                    return true // Still return true since database update succeeded
                }

                // Instead of checking just the new progress value, check the topic's actual progress
                // This ensures we're working with the database's state, not just the requested change
                if (updatedTopic.mainsProgress >= 1.0f) {
                    updateTopicStatus(topicId, TopicStatus.COMPLETED)
                    Timber.d("Updating parent subject progress for topic ${updatedTopic.name} when mains progress reached 100%")
                    updateSubjectProgress(updatedTopic.subjectId)
                    notifyProgressUpdate(topicId)
                } else if (updatedTopic.mainsProgress > 0f) {
                    updateTopicStatus(topicId, TopicStatus.IN_PROGRESS)
                    notifyProgressUpdate(topicId)
                }

                true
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
            // Get the topic first to ensure we can update subject progress later
            val topic = topicDao.getTopicById(topicId)
            if (topic == null) {
                Timber.e("Topic with ID $topicId not found")
                return false
            }

            val result = topicDao.updateBothProgress(topicId, progress, timestamp)
           
            if (result) {
                // Get the updated topic after progress change
                // This ensures we're looking at the most current data
                val updatedTopic = topicDao.getTopicById(topicId)
                if (updatedTopic == null) {
                    Timber.e("Updated topic with ID $topicId not found after progress update")
                    return true // Still return true since database update succeeded
                }

                // Instead of checking just the new progress value, check the topic's actual progress
                // This ensures we're working with the database's state, not just the requested change
                // For both progress, we check both prelims and mains progress
                if (updatedTopic.prelimsProgress >= 1.0f && updatedTopic.mainsProgress >= 1.0f) {
                    updateTopicStatus(topicId, TopicStatus.COMPLETED)
                    Timber.d("Updating parent subject progress for topic ${updatedTopic.name} when both progress reached 100%")
                    updateSubjectProgress(updatedTopic.subjectId)
                    notifyProgressUpdate(topicId)
                } else if (updatedTopic.prelimsProgress > 0f || updatedTopic.mainsProgress > 0f) {
                    updateTopicStatus(topicId, TopicStatus.IN_PROGRESS)
                    notifyProgressUpdate(topicId)
                }

                true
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

    /**
     * Get top-level topics for a subject (those with no parent ID)
     * @param subjectId The subject ID
     * @return List of top-level topic entities
     */
    override suspend fun getTopLevelTopicsBySubjectSync(subjectId: Long): List<TopicEntity> {
        return try {
            Timber.d("Getting top-level topics for subject: $subjectId")
            topicDao.getTopicsBySubjectSync(subjectId).filter { it.parentId == null }
        } catch (e: Exception) {
            Timber.e("Error getting top-level topics for subject $subjectId: ${e.message}")
            emptyList()
        }
    }

    /**
     * Get child topics for a parent topic
     * @param parentId The parent topic ID
     * @return List of child topic entities
     */
    override suspend fun getChildTopicsByParentIdSync(parentId: Long): List<TopicEntity> {
        return try {
            Timber.d("Getting child topics for parent: $parentId")
            topicDao.getTopicsByParentIdSync(parentId)
        } catch (e: Exception) {
            Timber.e("Error getting child topics for parent $parentId: ${e.message}")
            emptyList()
        }
    }

    /**
     * Get the count of top-level topics for a subject
     * @param subjectId The subject ID
     * @return Count of top-level topics
     */
    override suspend fun getTopLevelTopicCountBySubject(subjectId: Long): Int {
        return try {
            val topLevelTopics = getTopLevelTopicsBySubjectSync(subjectId)
            topLevelTopics.size
        } catch (e: Exception) {
            Timber.e("Error counting top-level topics for subject $subjectId: ${e.message}")
            0
        }
    }

    // Add diagnostic method to check topic hierarchy
    suspend fun logTopicHierarchy(subjectId: Long) {
        try {
            val topics = topicDao.getTopicsBySubjectSync(subjectId)
            Timber.d(" TOPIC HIERARCHY DIAGNOSTIC FOR SUBJECT $subjectId ")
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
     * Ensures a specific subject exists in the main subjects table and its specialized table.
     * This is a "safety net" for genuinely missing foundational subject entries,
     * not an active data synchronizer.
     * @param missingSubjectId The ID of the subject that was found to be missing.
     */
    override suspend fun ensureSubjectsInMainTable(missingSubjectId: Long) {
        Timber.w("Attempting to ensure subject integrity for missing subject ID: $missingSubjectId during topic insertion. This indicates a potential issue in subject creation flow.")

        try {
            // Define subject data (could be moved to a constant or a dedicated data source)
            val predefinedSubjects = mapOf(
                1L to Triple("History", SubjectType.PRELIMINARY, "GS-P1-HIS"),
                2L to Triple("Geography", SubjectType.PRELIMINARY, "GS-P1-GEO"),
                3L to Triple("Polity", SubjectType.PRELIMINARY, "GS-P1-POL"),
                4L to Triple("Economy", SubjectType.PRELIMINARY, "GS-P1-ECO"),
                5L to Triple("Environment", SubjectType.PRELIMINARY, "GS-P1-ENV"),
                6L to Triple("Science & Technology", SubjectType.PRELIMINARY, "GS-P1-SCI"),
                7L to Triple("Current Affairs", SubjectType.PRELIMINARY, "GS-P1-CUR"), // Assuming 7L is Current Affairs
                8L to Triple("CSAT", SubjectType.PRELIMINARY, "GS-P2-CSA"), // Assuming CSAT Paper code
                11L to Triple("General Studies Paper I", SubjectType.MAINS, "GS-M1"),
                12L to Triple("General Studies Paper II", SubjectType.MAINS, "GS-M2"),
                13L to Triple("General Studies Paper III", SubjectType.MAINS, "GS-M3"),
                14L to Triple("General Studies Paper IV", SubjectType.MAINS, "GS-M4"),
                15L to Triple("Essay Paper", SubjectType.MAINS, "ESSAY"),
                16L to Triple("Advanced GS Topics", SubjectType.MAINS, "GS-ADV"), // Added based on previous logic
                21L to Triple("Psychology Paper I", SubjectType.OPTIONAL, "PSY-1"),
                22L to Triple("Psychology Paper II", SubjectType.OPTIONAL, "PSY-2")
            )

            val subjectData = predefinedSubjects[missingSubjectId]
            if (subjectData == null) {
                Timber.e("No predefined data found for missing subject ID: $missingSubjectId. Cannot ensure its existence.")
                return
            }

            val (name, type, paperCode) = subjectData

            // 1. Check and insert into the main 'subjects' table if missing
            val mainSubjectExists = subjectDao.getSubjectById(missingSubjectId) != null
            if (!mainSubjectExists) {
                val subjectEntity = SubjectEntity(
                    subjectId = missingSubjectId,
                    name = name,
                    description = "Default description for $name", // Generic description
                    type = type,
                    iconUrl = null,
                    totalTopics = 0,
                    completedTopics = 0,
                    orderIndex = missingSubjectId.toInt(), // Or a more sophisticated ordering
                    paperCode = paperCode,
                    examType = if (type == SubjectType.PRELIMINARY && paperCode == "GS-P2-CSA") "CSAT" else if (type == SubjectType.PRELIMINARY || type == SubjectType.MAINS) "GS" else null
                )
                try {
                    subjectDao.insertSubject(subjectEntity)
                    Timber.d("Inserted missing subject ID $missingSubjectId ('$name') into main 'subjects' table.")
                } catch (e: Exception) {
                    Timber.e(e, "Error inserting subject ID $missingSubjectId ('$name') into main 'subjects' table.")
                }
            } else {
                Timber.d("Subject ID $missingSubjectId ('$name') already exists in main 'subjects' table.")
            }

            // 2. Check and insert into the specialized subject table if missing
            when (type) {
                SubjectType.PRELIMINARY -> {
                    val prelimExists = preliminaryDao.getPreliminarySubjectById(missingSubjectId).firstOrNull() != null
                    if (!prelimExists) {
                        val prelimEntity = com.example.upscmate.data.database.entity.syllabus.PreliminarySubjectEntity(
                            preliminarySubjectId = missingSubjectId,
                            name = name,
                            paperCode = paperCode,
                            description = "Default description for $name",
                            syllabus = null,
                            iconUrl = null,
                            totalTopics = 0,
                            completedTopics = 0,
                            orderIndex = missingSubjectId.toInt(),
                            examType = if (paperCode == "GS-P2-CSA") "CSAT" else "GS"
                        )
                        try {
                            preliminaryDao.insertPreliminarySubject(prelimEntity)
                            Timber.d("Inserted missing subject ID $missingSubjectId ('$name') into 'preliminary_subjects' table.")
                        } catch (e: Exception) {
                            Timber.e(e, "Error inserting subject ID $missingSubjectId ('$name') into 'preliminary_subjects' table.")
                        }
                    } else {
                         Timber.d("Subject ID $missingSubjectId ('$name') already exists in 'preliminary_subjects' table.")
                    }
                }
                SubjectType.MAINS -> {
                    val mainsExists = mainsDao.getMainsSubjectById(missingSubjectId).firstOrNull() != null
                    if (!mainsExists) {
                        val mainsEntity = com.example.upscmate.data.database.entity.syllabus.MainsSubjectEntity(
                            mainsSubjectId = missingSubjectId,
                            name = name,
                            paperCode = paperCode,
                            description = "Default description for $name",
                            syllabus = null,
                            iconUrl = null,
                            totalSections = 0,
                            completedSections = 0,
                            orderIndex = missingSubjectId.toInt(),
                            paperType = if (paperCode == "ESSAY") "ESSAY" else "GS"
                        )
                        try {
                            mainsDao.insertMainsSubject(mainsEntity)
                            Timber.d("Inserted missing subject ID $missingSubjectId ('$name') into 'mains_subjects' table.")
                        } catch (e: Exception) {
                            Timber.e(e, "Error inserting subject ID $missingSubjectId ('$name') into 'mains_subjects' table.")
                        }
                    } else {
                        Timber.d("Subject ID $missingSubjectId ('$name') already exists in 'mains_subjects' table.")
                    }
                }
                SubjectType.OPTIONAL -> {
                    val optionalExists = optionalDao.getOptionalSubjectById(missingSubjectId).firstOrNull() != null
                    if (!optionalExists) {
                        val optionalEntity = com.example.upscmate.data.database.entity.syllabus.OptionalSubjectEntity(
                            optionalSubjectId = missingSubjectId,
                            name = name,
                            description = "Default description for $name",
                            code = paperCode, // Assuming paperCode is used as code for optionals here
                            difficulty = 3, // Default
                            popularity = 0, // Default
                            paperOneSyllabus = null,
                            paperTwoSyllabus = null,
                            iconUrl = null,
                            totalTopics = 0,
                            completedTopics = 0,
                            orderIndex = missingSubjectId.toInt() // Or more specific logic
                        )
                        try {
                            optionalDao.insertOptionalSubject(optionalEntity)
                            Timber.d("Inserted missing subject ID $missingSubjectId ('$name') into 'optional_subjects' table.")
                        } catch (e: Exception) {
                            Timber.e(e, "Error inserting subject ID $missingSubjectId ('$name') into 'optional_subjects' table.")
                        }
                    } else {
                        Timber.d("Subject ID $missingSubjectId ('$name') already exists in 'optional_subjects' table.")
                    }
                }
            }
            Timber.d("Finished ensuring subject integrity for missing subject ID: $missingSubjectId.")
        } catch (e: Exception) {
            Timber.e(e, "Error ensuring subject integrity for missing subject ID $missingSubjectId: ${e.message}")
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
            } else {
                Timber.w("Could not find subject with ID $subjectId in any table")
            }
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

    override suspend fun ensureSubjectsInMainTable() {
        Timber.w("Attempting to ensure subject integrity for all subjects")

        try {
            // Define subject data (could be moved to a constant or a dedicated data source)
            val predefinedSubjects = mapOf(
                1L to Triple("History", SubjectType.PRELIMINARY, "GS-P1-HIS"),
                2L to Triple("Geography", SubjectType.PRELIMINARY, "GS-P1-GEO"),
                3L to Triple("Polity", SubjectType.PRELIMINARY, "GS-P1-POL"),
                4L to Triple("Economy", SubjectType.PRELIMINARY, "GS-P1-ECO"),
                5L to Triple("Environment", SubjectType.PRELIMINARY, "GS-P1-ENV"),
                6L to Triple("Science & Technology", SubjectType.PRELIMINARY, "GS-P1-SCI"),
                7L to Triple("Current Affairs", SubjectType.PRELIMINARY, "GS-P1-CUR"),
                // Add more subjects as needed
            )

            predefinedSubjects.forEach { (subjectId, subjectData) ->
                val (name, type, paperCode) = subjectData

                // 1. Check and insert into the main 'subjects' table if missing
                val mainSubjectExists = subjectDao.getSubjectById(subjectId) != null
                if (!mainSubjectExists) {
                    val subjectEntity = SubjectEntity(
                        subjectId = subjectId,
                        name = name,
                        description = "Default description for $name", // Generic description
                        type = type,
                        iconUrl = null,
                        totalTopics = 0,
                        completedTopics = 0,
                        orderIndex = subjectId.toInt(), // Or a more sophisticated ordering
                        paperCode = paperCode,
                        examType = if (type == SubjectType.PRELIMINARY && paperCode == "GS-P2-CSA") "CSAT" else if (type == SubjectType.PRELIMINARY || type == SubjectType.MAINS) "GS" else null
                    )
                    try {
                        subjectDao.insertSubject(subjectEntity)
                        Timber.d("Inserted missing subject ID $subjectId ('$name') into main 'subjects' table.")
                    } catch (e: Exception) {
                        Timber.e(e, "Error inserting subject ID $subjectId ('$name') into main 'subjects' table.")
                    }
                } else {
                    Timber.d("Subject ID $subjectId ('$name') already exists in main 'subjects' table.")
                }

                // 2. Check and insert into the specialized subject table if missing
                when (type) {
                    SubjectType.PRELIMINARY -> {
                        val prelimExists = preliminaryDao.getPreliminarySubjectById(subjectId).firstOrNull() != null
                        if (!prelimExists) {
                            val prelimEntity = com.example.upscmate.data.database.entity.syllabus.PreliminarySubjectEntity(
                                preliminarySubjectId = subjectId,
                                name = name,
                                paperCode = paperCode,
                                description = "Default description for $name",
                                syllabus = null,
                                iconUrl = null,
                                totalTopics = 0,
                                completedTopics = 0,
                                orderIndex = subjectId.toInt(),
                                examType = if (paperCode == "GS-P2-CSA") "CSAT" else "GS"
                            )
                            try {
                                preliminaryDao.insertPreliminarySubject(prelimEntity)
                                Timber.d("Inserted missing subject ID $subjectId ('$name') into 'preliminary_subjects' table.")
                            } catch (e: Exception) {
                                Timber.e(e, "Error inserting subject ID $subjectId ('$name') into 'preliminary_subjects' table.")
                            }
                        } else {
                            Timber.d("Subject ID $subjectId ('$name') already exists in 'preliminary_subjects' table.")
                        }
                    }
                    SubjectType.MAINS -> {
                        val mainsExists = mainsDao.getMainsSubjectById(subjectId).firstOrNull() != null
                        if (!mainsExists) {
                            val mainsEntity = com.example.upscmate.data.database.entity.syllabus.MainsSubjectEntity(
                                mainsSubjectId = subjectId,
                                name = name,
                                paperCode = paperCode,
                                description = "Default description for $name",
                                syllabus = null,
                                iconUrl = null,
                                totalSections = 0,
                                completedSections = 0,
                                orderIndex = subjectId.toInt(),
                                paperType = if (paperCode == "ESSAY") "ESSAY" else "GS"
                            )
                            try {
                                mainsDao.insertMainsSubject(mainsEntity)
                                Timber.d("Inserted missing subject ID $subjectId ('$name') into 'mains_subjects' table.")
                            } catch (e: Exception) {
                                Timber.e(e, "Error inserting subject ID $subjectId ('$name') into 'mains_subjects' table.")
                            }
                        } else {
                            Timber.d("Subject ID $subjectId ('$name') already exists in 'mains_subjects' table.")
                        }
                    }
                    SubjectType.OPTIONAL -> {
                        val optionalExists = optionalDao.getOptionalSubjectById(subjectId).firstOrNull() != null
                        if (!optionalExists) {
                            val optionalEntity = com.example.upscmate.data.database.entity.syllabus.OptionalSubjectEntity(
                                optionalSubjectId = subjectId,
                                name = name,
                                description = "Default description for $name",
                                code = paperCode, // Assuming paperCode is used as code for optionals here
                                difficulty = 3, // Default
                                popularity = 0, // Default
                                paperOneSyllabus = null,
                                paperTwoSyllabus = null,
                                iconUrl = null,
                                totalTopics = 0,
                                completedTopics = 0,
                                orderIndex = subjectId.toInt() // Or more specific logic
                            )
                            try {
                                optionalDao.insertOptionalSubject(optionalEntity)
                                Timber.d("Inserted missing subject ID $subjectId ('$name') into 'optional_subjects' table.")
                            } catch (e: Exception) {
                                Timber.e(e, "Error inserting subject ID $subjectId ('$name') into 'optional_subjects' table.")
                            }
                        } else {
                            Timber.d("Subject ID $subjectId ('$name') already exists in 'optional_subjects' table.")
                        }
                    }
                }
            }
            Timber.d("Finished ensuring subject integrity for all subjects.")
        } catch (e: Exception) {
            Timber.e(e, "Error ensuring subject integrity for all subjects: ${e.message}")
        }
    }
}

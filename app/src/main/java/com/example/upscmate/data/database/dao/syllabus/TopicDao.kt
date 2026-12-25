package com.example.upscmate.data.database.dao.syllabus

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import kotlinx.coroutines.flow.Flow
import timber.log.Timber

@Dao
interface TopicDao {
    @Query("SELECT * FROM topics WHERE subjectId = :subjectId ORDER BY name")
    fun getTopicsBySubject(subjectId: Long): Flow<List<TopicEntity>>

    @Query("""
        SELECT * FROM topics 
        WHERE subjectId = :subjectId 
        AND status = :status 
        ORDER BY last_studied DESC
    """)
    fun getTopicsByStatus(
        subjectId: Long,
        status: TopicStatus
    ): Flow<List<TopicEntity>>

    @Query("""
        SELECT * FROM topics 
        WHERE status = 'IN_PROGRESS' 
        ORDER BY last_studied DESC 
        LIMIT :limit
    """)
    fun getInProgressTopics(limit: Int): Flow<List<TopicEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTopic(topic: TopicEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertTopicSync(topic: TopicEntity): Long

    @Transaction
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTopics(topics: List<TopicEntity>): List<Long>

    @Transaction
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllTopics(topics: List<TopicEntity>): List<Long>

    @Update
    suspend fun updateTopic(topic: TopicEntity)

    @Transaction
    @Update
    suspend fun updateTopics(topics: List<TopicEntity>)

    @Delete
    suspend fun deleteTopic(topic: TopicEntity)

    @Query("UPDATE topics SET status = :status, last_studied = :timestamp WHERE id = :topicId")
    suspend fun updateTopicStatusAndTimestamp(topicId: Long, status: TopicStatus, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE topics SET last_studied = :timestamp WHERE id = :topicId")
    suspend fun updateLastStudied(topicId: Long, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE topics SET last_studied_for = :preparationType WHERE id = :topicId")
    suspend fun updateLastStudiedFor(topicId: Long, preparationType: PreparationType)


    @Transaction
    @Query("""
       UPDATE topics 
       SET status = :status,
       last_studied = :timestamp
       WHERE id IN (:topicIds)
   """)
    suspend fun updateTopicsStatus(
        topicIds: List<Long>,
        status: TopicStatus,
        timestamp: Long = System.currentTimeMillis()
    )

    @Query("UPDATE topics SET revision_count = revision_count + 1 WHERE id = :topicId")
    suspend fun incrementRevisionCount(topicId: Long)

    @Query("UPDATE topics SET prelims_revision_count = prelims_revision_count + 1 WHERE id = :topicId")
    suspend fun incrementPrelimsRevisionCount(topicId: Long)

    @Query("UPDATE topics SET mains_revision_count = mains_revision_count + 1 WHERE id = :topicId")
    suspend fun incrementMainsRevisionCount(topicId: Long)

    @Query("UPDATE topics SET prelims_revision_count = prelims_revision_count + 1, mains_revision_count = mains_revision_count + 1 WHERE id = :topicId")
    suspend fun incrementBothRevisionCounts(topicId: Long)

    @Query("UPDATE topics SET prelims_progress = :progress WHERE id = :topicId")
    suspend fun updateTopicPrelimsProgress(topicId: Long, progress: Float): Int

    @Query("UPDATE topics SET mains_progress = :progress WHERE id = :topicId")
    suspend fun updateTopicMainsProgressOnly(topicId: Long, progress: Float): Int

    @Query("UPDATE topics SET prelims_progress = :progress, mains_progress = :progress WHERE id = :topicId")
    suspend fun updateTopicBothProgress(topicId: Long, progress: Float): Int

    @Query("UPDATE topics SET status = :status WHERE id = :topicId")
    suspend fun updateTopicStatusOnly(topicId: Long, status: TopicStatus)

    private fun computeCombinedStatus(prelims: Float, mains: Float): TopicStatus = when {
        prelims >= 1.0f && mains >= 1.0f -> TopicStatus.COMPLETED
        prelims > 0f || mains > 0f -> TopicStatus.IN_PROGRESS
        else -> TopicStatus.NOT_STARTED
    }

    @Transaction
    suspend fun updatePrelimsProgress(
        topicId: Long,
        progress: Float,
        timestamp: Long = System.currentTimeMillis()
    ): Boolean {
        val clamped = progress.coerceIn(0f, 1f)
        val updateResult = updateTopicPrelimsProgress(topicId, clamped)
        if (updateResult > 0) {
            val current = getTopicById(topicId) ?: return false
            val newStatus = computeCombinedStatus(clamped, current.mainsProgress)
            updateLastStudiedFor(topicId, PreparationType.PRELIMS)
            if (newStatus != TopicStatus.NOT_STARTED) {
                updateTopicStatusAndTimestamp(topicId, newStatus, timestamp)
            } else {
                updateTopicStatusOnly(topicId, newStatus)
            }
            current.parentId?.let { recalculateParentProgress(it) }
            updateCompletedTopicsCount(current.subjectId)
            val updatedTopic = getTopicById(topicId) ?: return false
            return kotlin.math.abs(updatedTopic.prelimsProgress - clamped) < 0.01f
        }
        return false
    }

    @Transaction
    suspend fun updateMainsProgress(
        topicId: Long,
        progress: Float,
        timestamp: Long = System.currentTimeMillis()
    ): Boolean {
        val clamped = progress.coerceIn(0f, 1f)
        val updateResult = updateTopicMainsProgressOnly(topicId, clamped)
        if (updateResult > 0) {
            val current = getTopicById(topicId) ?: return false
            val newStatus = computeCombinedStatus(current.prelimsProgress, clamped)
            updateLastStudiedFor(topicId, PreparationType.MAINS)
            if (newStatus != TopicStatus.NOT_STARTED) {
                updateTopicStatusAndTimestamp(topicId, newStatus, timestamp)
            } else {
                updateTopicStatusOnly(topicId, newStatus)
            }
            current.parentId?.let { recalculateParentProgress(it) }
            updateCompletedTopicsCount(current.subjectId)
            val updatedTopic = getTopicById(topicId) ?: return false
            return kotlin.math.abs(updatedTopic.mainsProgress - clamped) < 0.01f
        }
        return false
    }

    @Transaction
    suspend fun updateBothProgress(
        topicId: Long,
        progress: Float,
        timestamp: Long = System.currentTimeMillis()
    ): Boolean {
        val clamped = progress.coerceIn(0f, 1f)
        val updateResult = updateTopicBothProgress(topicId, clamped)
        if (updateResult > 0) {
            val current = getTopicById(topicId) ?: return false
            val newStatus = computeCombinedStatus(clamped, clamped)
            updateLastStudiedFor(topicId, PreparationType.BOTH)
            if (newStatus != TopicStatus.NOT_STARTED) {
                updateTopicStatusAndTimestamp(topicId, newStatus, timestamp)
            } else {
                updateTopicStatusOnly(topicId, newStatus)
            }
            current.parentId?.let { recalculateParentProgress(it) }
            updateCompletedTopicsCount(current.subjectId)
            val updatedTopic = getTopicById(topicId) ?: return false
            return kotlin.math.abs(updatedTopic.prelimsProgress - clamped) < 0.01f &&
                kotlin.math.abs(updatedTopic.mainsProgress - clamped) < 0.01f
        }
        return false
    }

    @Transaction
    suspend fun updateTopicProgress(
        topicId: Long,
        progress: Float,
        timestamp: Long = System.currentTimeMillis()
    ): Boolean {
        val clamped = progress.coerceIn(0f, 1f)
        val updateResult = updateTopicPrelimsProgress(topicId, clamped)
        if (updateResult > 0) {
            val current = getTopicById(topicId) ?: return false
            val newStatus = computeCombinedStatus(clamped, current.mainsProgress)
            if (newStatus != TopicStatus.NOT_STARTED) {
                updateTopicStatusAndTimestamp(topicId, newStatus, timestamp)
            } else {
                updateTopicStatusOnly(topicId, newStatus)
            }
            current.parentId?.let { recalculateParentProgress(it) }
            updateCompletedTopicsCount(current.subjectId)
            val updatedTopic = getTopicById(topicId) ?: return false
            val success = kotlin.math.abs(updatedTopic.prelimsProgress - clamped) < 0.01f
            if (!success) {
                Timber.Forest.tag("TopicDao")
                    .w("Progress verification failed - Expected: $clamped, Actual: ${updatedTopic.prelimsProgress}")
            }
            return success
        }
        return false
    }

    @Query("""
        SELECT * FROM topics 
        WHERE subjectId = :subjectId 
        AND (prelims_progress > :minProgress OR mains_progress > :minProgress)
        ORDER BY last_studied DESC
    """)
    fun getStudiedTopics(
        subjectId: Long,
        minProgress: Float = 0f
    ): Flow<List<TopicEntity>>

    // Legacy query - only returns studied topics (kept for compatibility)
    @Query("SELECT * FROM topics WHERE last_studied_for = :preparationType ORDER BY last_studied DESC")
    fun getStudiedTopicsByPreparationType(preparationType: PreparationType): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE subjectId = :subjectId AND last_studied_for = :preparationType ORDER BY last_studied DESC")
    fun getStudiedTopicsByPreparationType(subjectId: Long, preparationType: PreparationType): Flow<List<TopicEntity>>

    // NEW: Get ALL topics for preliminary subjects (IDs 1-10) - not filtered by study status
    @Query("""
        SELECT * FROM topics 
        WHERE subjectId BETWEEN 1 AND 10 
        ORDER BY subjectId, level, name
    """)
    fun getPrelimsTopics(): Flow<List<TopicEntity>>

    // NEW: Get ALL topics for mains subjects (IDs 11-20)
    @Query("""
        SELECT * FROM topics 
        WHERE subjectId BETWEEN 11 AND 20 
        ORDER BY subjectId, level, name
    """)
    fun getMainsTopics(): Flow<List<TopicEntity>>

    // NEW: Get ALL topics for optional subjects (IDs 21+)
    @Query("""
        SELECT * FROM topics 
        WHERE subjectId >= 21 
        ORDER BY subjectId, level, name
    """)
    fun getOptionalTopics(): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE subjectId = :subjectId ORDER BY name")
    suspend fun getTopicsBySubjectSync(subjectId: Long): List<TopicEntity>

    @Transaction
    suspend fun markTopicAsStudied(topicId: Long) {
        val existing = getTopicById(topicId) ?: return
        if (existing.status == TopicStatus.COMPLETED) return // Never downgrade completed topic
        updateTopicStatusAndTimestamp(topicId, TopicStatus.IN_PROGRESS)
        incrementRevisionCount(topicId)
        val newPrelims = maxOf(existing.prelimsProgress, 0.5f)
        val newMains = maxOf(existing.mainsProgress, 0.5f)
        updateTopicPrelimsProgress(topicId, newPrelims)
        updateTopicMainsProgressOnly(topicId, newMains)
        existing.parentId?.let { recalculateParentProgress(it) }
        updateCompletedTopicsCount(existing.subjectId)
    }

    @Transaction
    suspend fun markTopicAsCompleted(topicId: Long) {
        setTopicCompleted(topicId, true)
    }

    @Transaction
    suspend fun setTopicCompleted(topicId: Long, completed: Boolean) {
        val existing = getTopicById(topicId) ?: return
        val newStatus = if (completed) TopicStatus.COMPLETED else TopicStatus.NOT_STARTED
        val newProgress = if (completed) 1.0f else 0.0f
        if (completed) {
            updateTopicStatusAndTimestamp(topicId, newStatus)
        } else {
            updateTopicStatusOnly(topicId, newStatus)
        }
        updateTopicBothProgress(topicId, newProgress)
        if (completed && existing.status != TopicStatus.COMPLETED) {
            incrementRevisionCount(topicId)
            incrementBothRevisionCounts(topicId)
        }
        // Cascade completion state down to all descendants
        cascadeCompletionToChildren(topicId, completed)
        // Roll up parent topic status recursively
        existing.parentId?.let { parentId ->
            recalculateParentProgress(parentId)
        }
        updateCompletedTopicsCount(existing.subjectId)
    }

    @Transaction
    suspend fun cascadeCompletionToChildren(parentId: Long, completed: Boolean) {
        val children = getChildrenByParentSync(parentId)
        val newStatus = if (completed) TopicStatus.COMPLETED else TopicStatus.NOT_STARTED
        val newProgress = if (completed) 1.0f else 0.0f
        val now = System.currentTimeMillis()
        children.forEach { child ->
            if (completed) {
                updateTopicStatusAndTimestamp(child.id, newStatus, now)
            } else {
                updateTopicStatusOnly(child.id, newStatus)
            }
            updateTopicBothProgress(child.id, newProgress)
            if (completed && child.status != TopicStatus.COMPLETED) {
                incrementRevisionCount(child.id)
                incrementBothRevisionCounts(child.id)
            }
            cascadeCompletionToChildren(child.id, completed)
        }
    }

    @Transaction
    suspend fun recalculateParentProgress(parentId: Long) {
        val parent = getTopicById(parentId) ?: return
        val children = getChildrenByParentSync(parentId)
        if (children.isEmpty()) return
        val avgPrelims = children.map { it.prelimsProgress }.average().toFloat().coerceIn(0f, 1f)
        val avgMains = children.map { it.mainsProgress }.average().toFloat().coerceIn(0f, 1f)
        val allCompleted = children.all { it.status == TopicStatus.COMPLETED }
        val anyStarted = children.any { it.status != TopicStatus.NOT_STARTED || it.prelimsProgress > 0f || it.mainsProgress > 0f }
        val parentStatus = when {
            allCompleted -> TopicStatus.COMPLETED
            anyStarted -> TopicStatus.IN_PROGRESS
            else -> TopicStatus.NOT_STARTED
        }
        updateTopicPrelimsProgress(parentId, avgPrelims)
        updateTopicMainsProgressOnly(parentId, avgMains)
        if (parentStatus == TopicStatus.NOT_STARTED) {
            updateTopicStatusOnly(parentId, parentStatus)
        } else {
            updateTopicStatusAndTimestamp(parentId, parentStatus)
        }
        parent.parentId?.let { grandParentId ->
            recalculateParentProgress(grandParentId)
        }
    }

    @Query("SELECT * FROM topics WHERE parent_id = :parentId")
    suspend fun getChildrenByParentSync(parentId: Long): List<TopicEntity>

    @Query("UPDATE topics SET is_flagged = :isFlagged, updated_at = :timestamp WHERE id = :topicId")
    suspend fun updateTopicFlag(topicId: Long, isFlagged: Boolean, timestamp: Long = System.currentTimeMillis())

    @Query("""
        UPDATE topics
        SET name = :name,
            description = :description,
            importance = :importance,
            parent_id = :parentId,
            level = :level,
            content_json = :contentJson,
            resources_json = :resourcesJson
        WHERE id = :id
    """)
    suspend fun updateTopicMetadata(
        id: Long,
        name: String,
        description: String?,
        importance: Int,
        parentId: Long?,
        level: Int,
        contentJson: String? = null,
        resourcesJson: String? = null
    )

    @Query("SELECT * FROM topics WHERE id = :topicId")
    suspend fun getTopicById(topicId: Long): TopicEntity?

    @Query("SELECT * FROM topics WHERE subjectId = :subjectId AND name = :name LIMIT 1")
    suspend fun getTopicBySubjectAndName(subjectId: Long, name: String): TopicEntity?

    @Query("SELECT * FROM topics WHERE name = :name LIMIT 1")
    suspend fun getTopicByName(name: String): TopicEntity?

    @Query("SELECT * FROM topics WHERE name = :name")
    fun getTopicsByName(name: String): Flow<List<TopicEntity>>

    @Query("""
        UPDATE subjects 
        SET completedTopics = (
            SELECT COUNT(*) 
            FROM topics 
            WHERE subjectId = :subjectId 
            AND status = 'COMPLETED'
        )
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

    /**
     * Gets all chapters (level 1) for a subject
     */
    @Query("""
       SELECT * FROM topics
       WHERE subjectId = :subjectId
       AND parent_id IS NULL
       AND level = 1
       ORDER BY name
   """)
    fun getChaptersBySubject(subjectId: Long): Flow<List<TopicEntity>>

    /**
     * Gets all topics (level 2) for a chapter
     */
    @Query("""
       SELECT * FROM topics
       WHERE parent_id = :parentId
       AND level = 2
       ORDER BY name
   """)
    fun getTopicsByChapter(parentId: Long): Flow<List<TopicEntity>>

    /**
     * Gets all subtopics (level 3) for a topic
     */
    @Query("""
       SELECT * FROM topics
       WHERE parent_id = :parentId
       AND level = 3
       ORDER BY name
   """)
    fun getSubtopicsByTopic(parentId: Long): Flow<List<TopicEntity>>

    /**
     * Gets child count for a parent topic
     */
    @Query("""
       SELECT COUNT(*) FROM topics
       WHERE parent_id = :parentId
   """)
    suspend fun getChildCountForParent(parentId: Long): Int

    /**
     * Gets all direct children for a parent topic
     */
    @Query("""
       SELECT * FROM topics
       WHERE parent_id = :parentId
       ORDER BY name
   """)
    fun getChildrenForParent(parentId: Long): Flow<List<TopicEntity>>

    /**
     * Gets all direct children for a parent topic (synchronous version)
     */
    @Query(
        """
       SELECT * FROM topics
       WHERE parent_id = :parentId
       ORDER BY name
   """
    )
    suspend fun getTopicsByParentIdSync(parentId: Long): List<TopicEntity>

    @Query("DELETE FROM topics")
    suspend fun deleteAllTopics()

    @Query("SELECT COUNT(*) FROM topics WHERE status = 'COMPLETED'")
    suspend fun getTotalCompletedTopicsCount(): Int

    /**
     * Get the total count of topics
     */
    @Query("SELECT COUNT(*) FROM topics")
    suspend fun getTopicCount(): Int

    /**
     * Gets all topics to support advanced topic matching
     */
    @Query("SELECT * FROM topics")
    suspend fun getAllTopicsSync(): List<TopicEntity>

    /**
     * Gets topic by ID (synchronous version for revision system)
     */
    @Query("SELECT * FROM topics WHERE id = :topicId")
    fun getTopicByIdSync(topicId: Long): TopicEntity?

    /**
     * Gets subject name by ID (synchronous version for revision system)
     */
    @Query("SELECT name FROM subjects WHERE subjectId = :subjectId LIMIT 1")
    fun getSubjectNameByIdSync(subjectId: Long): String?
}
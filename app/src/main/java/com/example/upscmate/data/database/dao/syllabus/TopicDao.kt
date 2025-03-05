package com.example.upscmate.data.database.dao.syllabus

import androidx.room.*
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface TopicDao {
    @Query("SELECT * FROM topics WHERE subject_id = :subjectId ORDER BY name")
    fun getTopicsBySubject(subjectId: Long): Flow<List<TopicEntity>>

    @Query("""
        SELECT * FROM topics 
        WHERE subject_id = :subjectId 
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

    @Insert
    suspend fun insertTopic(topic: TopicEntity): Long

    @Update
    suspend fun updateTopic(topic: TopicEntity)

    @Delete
    suspend fun deleteTopic(topic: TopicEntity)

    @Query("UPDATE topics SET status = :status WHERE id = :topicId")
    suspend fun updateTopicStatus(topicId: Long, status: TopicStatus)

    @Query("UPDATE topics SET last_studied = :timestamp WHERE id = :topicId")
    suspend fun updateLastStudied(topicId: Long, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE topics SET revision_count = revision_count + 1 WHERE id = :topicId")
    suspend fun incrementRevisionCount(topicId: Long)

    @Query("UPDATE topics SET prelims_progress = :progress WHERE id = :topicId")
    suspend fun updateTopicPrelimsProgress(topicId: Long, progress: Float)

    @Query("UPDATE topics SET mains_progress = :progress WHERE id = :topicId")
    suspend fun updateTopicMainsProgress(topicId: Long, progress: Float)

    @Query("UPDATE topics SET prelims_progress = :progress, mains_progress = :progress WHERE id = :topicId")
    suspend fun updateTopicBothProgress(topicId: Long, progress: Float)

    @Query("""
        UPDATE topics 
        SET prelims_progress = :progress,
            last_studied_for = 'PRELIMS',
            prelims_revision_count = prelims_revision_count + 1,
            last_studied = :timestamp
        WHERE id = :topicId
    """)
    suspend fun updatePrelimsProgress(
        topicId: Long, 
        progress: Float,
        timestamp: Long = System.currentTimeMillis()
    )

    @Query("""
        UPDATE topics 
        SET mains_progress = :progress,
            last_studied_for = 'MAINS',
            mains_revision_count = mains_revision_count + 1,
            last_studied = :timestamp
        WHERE id = :topicId
    """)
    suspend fun updateMainsProgress(
        topicId: Long, 
        progress: Float,
        timestamp: Long = System.currentTimeMillis()
    )

    @Query("""
        UPDATE topics 
        SET prelims_progress = :progress,
            mains_progress = :progress,
            last_studied_for = 'BOTH',
            prelims_revision_count = prelims_revision_count + 1,
            mains_revision_count = mains_revision_count + 1,
            last_studied = :timestamp
        WHERE id = :topicId
    """)
    suspend fun updateBothProgress(
        topicId: Long, 
        progress: Float,
        timestamp: Long = System.currentTimeMillis()
    )

    @Query("""
        SELECT * FROM topics 
        WHERE subject_id = :subjectId 
        AND (prelims_progress >= :minProgress OR mains_progress >= :minProgress)
        ORDER BY last_studied DESC
    """)
    fun getStudiedTopics(
        subjectId: Long,
        minProgress: Float = 0f
    ): Flow<List<TopicEntity>>

    @Query("""
        SELECT * FROM topics
        WHERE subject_id = :subjectId
        AND last_studied_for = :preparationType
        ORDER BY last_studied DESC
    """)
    fun getTopicsByPreparationType(
        subjectId: Long,
        preparationType: PreparationType
    ): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE subject_id = :subjectId ORDER BY name")
    suspend fun getTopicsBySubjectSync(subjectId: Long): List<TopicEntity>

    @Transaction
    suspend fun markTopicAsStudied(topicId: Long) {
        updateLastStudied(topicId)
        incrementRevisionCount(topicId)
        updateTopicStatus(topicId, TopicStatus.IN_PROGRESS)
        updateTopicBothProgress(topicId, 0.5f)  // Default to 50% for in progress
    }

    @Transaction
    suspend fun markTopicAsCompleted(topicId: Long) {
        updateLastStudied(topicId)
        updateTopicStatus(topicId, TopicStatus.COMPLETED)
        updateTopicBothProgress(topicId, 1.0f)  // 100% for completed
        getTopicById(topicId)?.subjectId?.let { subjectId ->
            updateCompletedTopicsCount(subjectId)
        }
    }

    @Query("SELECT * FROM topics WHERE id = :topicId")
    suspend fun getTopicById(topicId: Long): TopicEntity?

    @Query("SELECT * FROM topics WHERE subject_id = :subjectId AND name = :name LIMIT 1")
    suspend fun getTopicBySubjectAndName(subjectId: Long, name: String): TopicEntity?

    @Query("SELECT * FROM topics WHERE name = :name LIMIT 1")
    suspend fun getTopicByName(name: String): TopicEntity?

    @Query("SELECT * FROM topics WHERE name = :name")
    fun getTopicsByName(name: String): Flow<List<TopicEntity>>

    @Query("""
        UPDATE subjects 
        SET completedTopics = completedTopics + 1 
        WHERE subjectId = :subjectId
    """)
    suspend fun updateCompletedTopicsCount(subjectId: Long)

    @Query("""
        SELECT COUNT(*) 
        FROM topics 
        WHERE subject_id = :subjectId 
        AND status = 'COMPLETED'
    """)
    suspend fun getCompletedTopicsCount(subjectId: Long): Int
}
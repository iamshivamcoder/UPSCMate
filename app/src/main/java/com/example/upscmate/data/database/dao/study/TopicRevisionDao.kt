package com.example.upscmate.data.database.dao.study

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.upscmate.data.database.entity.study.TopicRevisionEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for accessing and managing topic revision data using the spaced repetition algorithm
 */
@Dao
interface TopicRevisionDao {
    
    /**
     * Insert a new topic revision entry
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRevision(revision: TopicRevisionEntity): Long
    
    /**
     * Update an existing revision record
     */
    @Update
    suspend fun updateRevision(revision: TopicRevisionEntity)
    
    /**
     * Get a revision entry by topic ID
     */
    @Query("SELECT * FROM topic_revisions WHERE topic_id = :topicId")
    suspend fun getRevisionByTopicId(topicId: Long): TopicRevisionEntity?
    
    /**
     * Get all revisions that are due (next_revision_date <= current time)
     * Ordered by next revision date
     */
    @Query("SELECT * FROM topic_revisions WHERE next_revision_date <= :currentTime ORDER BY next_revision_date ASC")
    fun getDueRevisions(currentTime: Long = System.currentTimeMillis()): Flow<List<TopicRevisionEntity>>
    
    /**
     * Get a limited number of revisions that are due
     */
    @Query("SELECT * FROM topic_revisions WHERE next_revision_date <= :currentTime ORDER BY next_revision_date ASC LIMIT :limit")
    fun getDueRevisions(currentTime: Long = System.currentTimeMillis(), limit: Int): Flow<List<TopicRevisionEntity>>
    
    /**
     * Get the count of due revisions
     */
    @Query("SELECT COUNT(*) FROM topic_revisions WHERE next_revision_date <= :currentTime")
    fun getDueRevisionsCount(currentTime: Long = System.currentTimeMillis()): Flow<Int>
    
    /**
     * Get all revision entries
     */
    @Query("SELECT * FROM topic_revisions ORDER BY next_revision_date ASC")
    fun getAllRevisions(): Flow<List<TopicRevisionEntity>>
    
    /**
     * Get all revisions for a specific topic
     */
    @Query("SELECT * FROM topic_revisions WHERE topic_id = :topicId")
    fun getRevisionsByTopic(topicId: Long): Flow<List<TopicRevisionEntity>>
    
    /**
     * Get revision by ID
     */
    @Query("SELECT * FROM topic_revisions WHERE id = :id")
    suspend fun getRevisionById(id: Long): TopicRevisionEntity?
    
    /**
     * Delete a revision
     */
    @Delete
    suspend fun deleteRevision(revision: TopicRevisionEntity)
    
    /**
     * Delete a revision by ID
     */
    @Query("DELETE FROM topic_revisions WHERE id = :id")
    suspend fun deleteRevisionById(id: Long)
    
    /**
     * Check if a topic has any revisions
     */
    @Query("SELECT EXISTS(SELECT 1 FROM topic_revisions WHERE topic_id = :topicId)")
    suspend fun hasRevisionForTopic(topicId: Long): Boolean
}
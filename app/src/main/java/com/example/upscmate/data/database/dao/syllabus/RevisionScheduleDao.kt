package com.example.upscmate.data.database.dao.syllabus

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.RevisionScheduleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RevisionScheduleDao {
    @Query("SELECT * FROM revision_schedules WHERE topic_id = :topicId AND preparationType = :type")
    fun getRevisionSchedule(topicId: Long, type: PreparationType): Flow<RevisionScheduleEntity?>

    @Query("""
        SELECT * FROM revision_schedules 
        WHERE nextRevision <= :currentTime 
        ORDER BY nextRevision ASC
    """)
    fun getDueRevisions(currentTime: Long = System.currentTimeMillis()): Flow<List<RevisionScheduleEntity>>

    @Query("""
        SELECT * FROM revision_schedules 
        WHERE nextRevision <= :currentTime 
        AND preparationType = :type
        ORDER BY nextRevision ASC
    """)
    fun getDueRevisionsByType(
        type: PreparationType,
        currentTime: Long = System.currentTimeMillis()
    ): Flow<List<RevisionScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertRevisionSchedule(schedule: RevisionScheduleEntity)

    @Update
    suspend fun updateRevisionSchedule(schedule: RevisionScheduleEntity)

    @Delete
    suspend fun deleteRevisionSchedule(schedule: RevisionScheduleEntity)

    @Query("""
        UPDATE revision_schedules 
        SET confidence = :confidence,
            updatedAt = :timestamp
        WHERE id = :scheduleId
    """)
    suspend fun updateConfidence(
        scheduleId: Long,
        confidence: Float,
        timestamp: Long = System.currentTimeMillis()
    )

    @Query("""
        SELECT COUNT(*) 
        FROM revision_schedules 
        WHERE topic_id = :topicId 
        AND preparationType = :type
        AND revisionNumber >= 5
    """)
    suspend fun getCompletedRevisionsCount(topicId: Long, type: PreparationType): Int
}
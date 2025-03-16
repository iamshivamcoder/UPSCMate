package com.example.upscmate.data.database.dao.study

import androidx.room.*
import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.database.entity.study.StudySessionTopicCrossRef
import com.example.upscmate.data.database.relations.StudySessionWithTopics
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {
    @Query("""
        SELECT * FROM study_sessions 
        WHERE strftime('%Y-%m-%d', startTime/1000, 'unixepoch') = strftime('%Y-%m-%d', :date/1000, 'unixepoch')
        AND userId = :userId
    """)
    fun getSessionsByDate(date: Long, userId: Long): Flow<List<StudySessionEntity>>

    @Query("""
        SELECT * FROM study_sessions 
        WHERE userId = :userId 
        ORDER BY startTime DESC 
        LIMIT :limit
    """)
    fun getRecentSessions(limit: Int, userId: Long): Flow<List<StudySessionEntity>>

    @Insert
    suspend fun insertSession(session: StudySessionEntity): Long

    @Insert
    suspend fun insertSessionTopicRef(ref: StudySessionTopicCrossRef)

    @Insert
    suspend fun insertAllSessions(sessions: List<StudySessionEntity>): List<Long>

    @Insert
    suspend fun insertAllSessionTopicRefs(refs: List<StudySessionTopicCrossRef>)

    @Transaction
    suspend fun insertSessionWithTopics(session: StudySessionEntity, topicIds: List<Long>): Long {
        val sessionId = insertSession(session)
        topicIds.forEach { topicId ->
            insertSessionTopicRef(
                StudySessionTopicCrossRef(
                    sessionId = sessionId,
                    topicId = topicId
                )
            )
        }
        return sessionId
    }

    @Update
    suspend fun updateSession(session: StudySessionEntity)

    @Delete
    suspend fun deleteSession(session: StudySessionEntity)

    @Query("""
        SELECT SUM(duration) 
        FROM study_sessions 
        WHERE sessionType = :focusSessionType 
        AND strftime('%Y-%m-%d', startTime/1000, 'unixepoch') = strftime('%Y-%m-%d', :date/1000, 'unixepoch')
        AND userId = :userId
    """)
    fun getTotalFocusTimeForDate(date: Long, focusSessionType: String = "FOCUS", userId: Long): Flow<Int?>

    @Transaction
    @Query("SELECT * FROM study_sessions WHERE sessionId = :sessionId")
    fun getSessionWithTopics(sessionId: Long): Flow<StudySessionWithTopics>

    @Query("""
        SELECT * FROM study_sessions 
        WHERE startTime >= :startDate AND startTime <= :endDate
        AND userId = :userId
        ORDER BY startTime DESC
    """)
    fun getSessionsBetweenDates(startDate: Long, endDate: Long, userId: Long): Flow<List<StudySessionEntity>>
}
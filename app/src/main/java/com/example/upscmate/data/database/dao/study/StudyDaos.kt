package com.example.upscmate.data.database.dao.study

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.upscmate.data.database.entity.study.DailyProgressEntity
import com.example.upscmate.data.database.entity.study.DownloadStatus
import com.example.upscmate.data.database.entity.study.FlashcardEntity
import com.example.upscmate.data.database.entity.study.MindMapEntity
import com.example.upscmate.data.database.entity.study.MindMapLayoutType
import com.example.upscmate.data.database.entity.study.NoteEntity
import com.example.upscmate.data.database.entity.study.ResourceEntity
import com.example.upscmate.data.database.entity.study.ResourceType
import com.example.upscmate.data.database.entity.study.StudyGoalEntity
import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.database.entity.study.StudySessionTopicCrossRef
import com.example.upscmate.data.database.entity.study.TopicRevisionEntity
import com.example.upscmate.data.database.relations.StudySessionWithTopics
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes WHERE id = :id")
    fun getNoteById(id: Long): Flow<NoteEntity?>

    @Query("SELECT * FROM notes WHERE topic_id = :topicId ORDER BY updated_at DESC")
    fun getNotesByTopic(topicId: Long): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes ORDER BY updated_at DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Query("""
        SELECT * FROM notes 
        WHERE title LIKE '%' || :query || '%' 
        OR content LIKE '%' || :query || '%'
        ORDER BY updated_at DESC
    """)
    fun searchNotes(query: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE is_favorite = 1 ORDER BY updated_at DESC")
    fun getFavoriteNotes(): Flow<List<NoteEntity>>

    @Query("""
        SELECT * FROM notes 
        WHERE topic_id = :topicId 
        AND tags LIKE '%' || :tag || '%'
        ORDER BY updated_at DESC
    """)
    fun getNotesByTopicAndTag(topicId: Long, tag: String): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    @Query("""
        UPDATE notes 
        SET review_count = review_count + 1,
            last_reviewed_at = :timestamp
        WHERE id = :id
    """)
    suspend fun updateNoteReviewStatus(id: Long, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE notes SET is_favorite = :isFavorite WHERE id = :id")
    suspend fun updateNoteFavoriteStatus(id: Long, isFavorite: Boolean)
}

@Dao
interface MindMapDao {
    @Query("SELECT * FROM mind_maps WHERE id = :id")
    fun getMindMapById(id: Long): Flow<MindMapEntity?>

    @Query("SELECT * FROM mind_maps WHERE topic_id = :topicId ORDER BY updated_at DESC")
    fun getMindMapsByTopic(topicId: Long): Flow<List<MindMapEntity>>

    @Query("SELECT * FROM mind_maps ORDER BY updated_at DESC")
    fun getAllMindMaps(): Flow<List<MindMapEntity>>

    @Query("""
        SELECT * FROM mind_maps 
        WHERE title LIKE '%' || :query || '%' 
        OR description LIKE '%' || :query || '%'
        ORDER BY updated_at DESC
    """)
    fun searchMindMaps(query: String): Flow<List<MindMapEntity>>

    @Query("SELECT * FROM mind_maps WHERE is_favorite = 1 ORDER BY updated_at DESC")
    fun getFavoriteMindMaps(): Flow<List<MindMapEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMindMap(mindMap: MindMapEntity): Long

    @Update
    suspend fun updateMindMap(mindMap: MindMapEntity)

    @Delete
    suspend fun deleteMindMap(mindMap: MindMapEntity)

    @Query("DELETE FROM mind_maps WHERE id = :id")
    suspend fun deleteMindMapById(id: Long)

    @Query("""
        UPDATE mind_maps 
        SET last_accessed_at = :timestamp
        WHERE id = :id
    """)
    suspend fun updateMindMapAccessTime(id: Long, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE mind_maps SET is_favorite = :isFavorite WHERE id = :id")
    suspend fun updateMindMapFavoriteStatus(id: Long, isFavorite: Boolean)

    @Query("UPDATE mind_maps SET layout_type = :layoutType WHERE id = :id")
    suspend fun updateMindMapLayout(id: Long, layoutType: MindMapLayoutType)

    @Query("""
        SELECT * FROM mind_maps
        WHERE topic_id = :topicId
        AND layout_type = :layoutType
        ORDER BY updated_at DESC
    """)
    fun getMindMapsByTopicAndLayout(
        topicId: Long,
        layoutType: MindMapLayoutType
    ): Flow<List<MindMapEntity>>

    @Transaction
    suspend fun duplicateMindMap(id: Long, newTitle: String): Long? {
        val original = getMindMapById(id).firstOrNull() ?: return null
        return insertMindMap(
            original.copy(
                id = 0,
                title = newTitle,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                lastAccessedAt = null
            )
        )
    }
}

@Dao
interface ResourceDao {
    @Query("SELECT * FROM resources WHERE id = :id")
    fun getResourceById(id: Long): Flow<ResourceEntity?>

    @Query("SELECT * FROM resources WHERE topic_id = :topicId ORDER BY updated_at DESC")
    fun getResourcesByTopic(topicId: Long): Flow<List<ResourceEntity>>

    @Query("""
        SELECT * FROM resources 
        WHERE topic_id = :topicId 
        AND type = :type 
        ORDER BY updated_at DESC
    """)
    fun getResourcesByTopicAndType(topicId: Long, type: ResourceType): Flow<List<ResourceEntity>>

    @Query("SELECT * FROM resources ORDER BY updated_at DESC")
    fun getAllResources(): Flow<List<ResourceEntity>>

    @Query("""
        SELECT * FROM resources 
        WHERE title LIKE '%' || :query || '%' 
        OR description LIKE '%' || :query || '%'
        ORDER BY updated_at DESC
    """)
    fun searchResources(query: String): Flow<List<ResourceEntity>>

    @Query("SELECT * FROM resources WHERE is_favorite = 1 ORDER BY updated_at DESC")
    fun getFavoriteResources(): Flow<List<ResourceEntity>>

    @Query("SELECT * FROM resources WHERE type = :type ORDER BY updated_at DESC")
    fun getResourcesByType(type: ResourceType): Flow<List<ResourceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResource(resource: ResourceEntity): Long

    @Update
    suspend fun updateResource(resource: ResourceEntity)

    @Delete
    suspend fun deleteResource(resource: ResourceEntity)

    @Query("DELETE FROM resources WHERE id = :id")
    suspend fun deleteResourceById(id: Long)

    @Query("""
        UPDATE resources 
        SET download_status = :status
        WHERE id = :id
    """)
    suspend fun updateDownloadStatus(id: Long, status: DownloadStatus)

    @Query("""
        UPDATE resources 
        SET last_accessed_at = :timestamp,
            access_count = access_count + 1
        WHERE id = :id
    """)
    suspend fun updateResourceAccessInfo(id: Long, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE resources SET is_favorite = :isFavorite WHERE id = :id")
    suspend fun updateResourceFavoriteStatus(id: Long, isFavorite: Boolean)

    @Query("""
        SELECT * FROM resources
        WHERE download_status = :status
        ORDER BY updated_at DESC
    """)
    fun getResourcesByDownloadStatus(status: DownloadStatus): Flow<List<ResourceEntity>>

    @Transaction
    suspend fun updateResourceProgress(id: Long, downloadStatus: DownloadStatus, localPath: String?) {
        updateDownloadStatus(id, downloadStatus)
        if (localPath != null) {
            updateLocalPath(id, localPath)
        }
    }

    @Query("UPDATE resources SET local_path = :localPath WHERE id = :id")
    suspend fun updateLocalPath(id: Long, localPath: String)
}

@Dao
interface FlashcardDao {
    @Query("SELECT * FROM flashcards WHERE id = :id")
    suspend fun getById(id: Long): FlashcardEntity?

    @Query("SELECT * FROM flashcards ORDER BY created_at DESC")
    fun getAll(): Flow<List<FlashcardEntity>>

    @Query("""
        SELECT * FROM flashcards
        WHERE topic_id = :topicId
        ORDER BY next_review_date ASC
    """)
    fun getByTopic(topicId: Long): Flow<List<FlashcardEntity>>

    @Query("""
        SELECT * FROM flashcards
        WHERE next_review_date <= :currentTime
        ORDER BY next_review_date ASC
    """)
    fun getDueForReview(currentTime: Long): Flow<List<FlashcardEntity>>

    @Query("""
        SELECT * FROM flashcards
        WHERE difficulty = :difficulty
        ORDER BY next_review_date ASC
    """)
    fun getByDifficulty(difficulty: String): Flow<List<FlashcardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(flashcard: FlashcardEntity): Long

    @Update
    suspend fun update(flashcard: FlashcardEntity)

    @Delete
    suspend fun delete(flashcard: FlashcardEntity)

    @Query("DELETE FROM flashcards WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("""
        SELECT COUNT(*) FROM flashcards
        WHERE topic_id = :topicId
    """)
    fun getCountByTopic(topicId: Long): Flow<Int>

    @Query("""
        UPDATE flashcards
        SET review_count = review_count + 1,
            last_reviewed = :reviewTime,
            next_review_date = :nextReviewDate,
            confidence_level = :confidenceLevel,
            difficulty = :difficulty,
            updated_at = :reviewTime
        WHERE id = :id
    """)
    suspend fun updateReviewStatus(
        id: Long,
        reviewTime: Long,
        nextReviewDate: Long,
        confidenceLevel: Int,
        difficulty: String
    )

    @Transaction
    @Query("""
        SELECT f.* FROM flashcards f
        INNER JOIN topics t ON f.topic_id = t.id
        WHERE t.subjectId = :subjectId
        ORDER BY f.next_review_date ASC
    """)
    fun getBySubject(subjectId: Long): Flow<List<FlashcardEntity>>
}

@Dao
interface StudySessionDao {
    @Query("""
        SELECT * FROM study_sessions 
        WHERE strftime('%Y-%m-%d', startTime/1000, 'unixepoch', 'localtime') = strftime('%Y-%m-%d', :date/1000, 'unixepoch', 'localtime')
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

    @Query("UPDATE study_sessions SET duration = :duration, endTime = :endTime WHERE sessionId = :sessionId")
    suspend fun updateSessionEndTime(sessionId: Long, endTime: Long, duration: Int)

    @Delete
    suspend fun deleteSession(session: StudySessionEntity)

    @Query("""
        SELECT SUM(duration) 
        FROM study_sessions 
        WHERE sessionType = :focusSessionType 
        AND strftime('%Y-%m-%d', startTime/1000, 'unixepoch', 'localtime') = strftime('%Y-%m-%d', :date/1000, 'unixepoch', 'localtime')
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

@Dao
interface StudyProgressDao {
    // Study Goals
    @Query("SELECT * FROM study_goals WHERE isActive = 1 AND userId = :userId LIMIT 1")
    fun getCurrentGoal(userId: String): Flow<StudyGoalEntity?> // Changed userId to String

    @Insert
    suspend fun insertGoal(goal: StudyGoalEntity): Long

    @Update
    suspend fun updateGoal(goal: StudyGoalEntity)

    // Daily Progress
    @Query("SELECT * FROM daily_progress WHERE date = :date AND userId = :userId")
    fun getDailyProgress(date: Long, userId: String): Flow<DailyProgressEntity?> // Changed userId to String

    @Query("""
        SELECT * FROM daily_progress 
        WHERE date BETWEEN :startDate AND :endDate 
        AND userId = :userId 
        ORDER BY date DESC
    """)
    fun getProgressRange(startDate: Long, endDate: Long, userId: String): Flow<List<DailyProgressEntity>> // Changed userId to String

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyProgress(progress: DailyProgressEntity)

    @Query("""
        SELECT COUNT(*) FROM daily_progress 
        WHERE userId = :userId 
        AND goalAchieved = 1 
        AND date >= :startDate 
        AND date <= :endDate
    """)
    fun getStreakCount(userId: String, startDate: Long, endDate: Long): Flow<Int> // Changed userId to String

    @Query("""
        SELECT SUM(totalStudyTime) 
        FROM daily_progress 
        WHERE userId = :userId 
        AND date >= :startDate 
        AND date <= :endDate
    """)
    fun getTotalStudyTime(userId: String, startDate: Long, endDate: Long): Flow<Int?> // Changed userId to String

    @Transaction
    @Query("""
        SELECT * FROM daily_progress 
        WHERE userId = :userId 
        ORDER BY date DESC 
        LIMIT 7
    """)
    fun getLastSevenDaysProgress(userId: String): Flow<List<DailyProgressEntity>> // Changed userId to String
}

@Dao
interface TopicRevisionDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRevision(revision: TopicRevisionEntity): Long
    
    @Update
    suspend fun updateRevision(revision: TopicRevisionEntity)
    
    @Query("SELECT * FROM topic_revisions WHERE topic_id = :topicId")
    suspend fun getRevisionByTopicId(topicId: Long): TopicRevisionEntity?
    
    @Query("SELECT * FROM topic_revisions WHERE next_revision_date <= :currentTime ORDER BY next_revision_date ASC")
    fun getDueRevisions(currentTime: Long = System.currentTimeMillis()): Flow<List<TopicRevisionEntity>>
    
    @Query("SELECT * FROM topic_revisions WHERE next_revision_date <= :currentTime ORDER BY next_revision_date ASC LIMIT :limit")
    fun getDueRevisions(currentTime: Long = System.currentTimeMillis(), limit: Int): Flow<List<TopicRevisionEntity>>
    
    @Query("SELECT COUNT(*) FROM topic_revisions WHERE next_revision_date <= :currentTime")
    fun getDueRevisionsCount(currentTime: Long = System.currentTimeMillis()): Flow<Int>
    
    @Query("SELECT * FROM topic_revisions ORDER BY next_revision_date ASC")
    fun getAllRevisions(): Flow<List<TopicRevisionEntity>>
    
    @Query("SELECT * FROM topic_revisions WHERE topic_id = :topicId")
    fun getRevisionsByTopic(topicId: Long): Flow<List<TopicRevisionEntity>>
    
    @Query("SELECT * FROM topic_revisions WHERE id = :id")
    suspend fun getRevisionById(id: Long): TopicRevisionEntity?
    
    @Delete
    suspend fun deleteRevision(revision: TopicRevisionEntity)
    
    @Query("DELETE FROM topic_revisions WHERE id = :id")
    suspend fun deleteRevisionById(id: Long)
    
    @Query("DELETE FROM topic_revisions WHERE topic_id = :topicId")
    suspend fun deleteRevisionByTopicId(topicId: Long)
}

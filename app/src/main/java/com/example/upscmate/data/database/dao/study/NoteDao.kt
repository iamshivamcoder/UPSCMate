package com.example.upscmate.data.database.dao.study

import androidx.room.*
import com.example.upscmate.data.database.entity.study.NoteEntity
import kotlinx.coroutines.flow.Flow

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
package com.example.upscmate.data.database.dao.study

import androidx.room.*
import com.example.upscmate.data.database.entity.study.MindMapEntity
import com.example.upscmate.data.database.entity.study.MindMapLayoutType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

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
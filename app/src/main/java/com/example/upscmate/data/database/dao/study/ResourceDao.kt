package com.example.upscmate.data.database.dao.study

import androidx.room.*
import com.example.upscmate.data.database.entity.study.ResourceEntity
import com.example.upscmate.data.database.entity.study.ResourceType
import com.example.upscmate.data.database.entity.study.DownloadStatus
import kotlinx.coroutines.flow.Flow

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
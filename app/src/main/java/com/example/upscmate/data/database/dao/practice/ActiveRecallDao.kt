package com.example.upscmate.data.database.dao.practice

import androidx.room.*
import com.example.upscmate.data.database.entity.practice.ActiveRecallEntity
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface ActiveRecallDao {
    @Query("SELECT * FROM active_recall ORDER BY nextRecallDate ASC")
    fun getAllActiveRecalls(): Flow<List<ActiveRecallEntity>>

    @Query("SELECT * FROM active_recall WHERE id = :id")
    suspend fun getActiveRecallById(id: Long): ActiveRecallEntity?

    @Query("""
        SELECT * FROM active_recall 
        WHERE nextRecallDate <= :date 
        ORDER BY nextRecallDate ASC
    """)
    fun getDueRecalls(date: Date = Date()): Flow<List<ActiveRecallEntity>>

    @Query("""
        SELECT * FROM active_recall 
        WHERE topic LIKE '%' || :query || '%' 
        OR concept LIKE '%' || :query || '%'
    """)
    fun searchActiveRecalls(query: String): Flow<List<ActiveRecallEntity>>

    @Query("""
        SELECT * FROM active_recall 
        WHERE recallStrength < :threshold 
        ORDER BY recallStrength ASC
    """)
    fun getWeakRecalls(threshold: Int = 3): Flow<List<ActiveRecallEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActiveRecall(activeRecall: ActiveRecallEntity): Long

    @Update
    suspend fun updateActiveRecall(activeRecall: ActiveRecallEntity)

    @Delete
    suspend fun deleteActiveRecall(activeRecall: ActiveRecallEntity)

    @Query("DELETE FROM active_recall WHERE id = :id")
    suspend fun deleteActiveRecallById(id: Long)

    @Query("""
        UPDATE active_recall 
        SET recallStrength = :strength, 
            lastRecallDate = :date,
            nextRecallDate = :nextDate,
            recallAttempts = recallAttempts + 1,
            successfulRecalls = successfulRecalls + :wasSuccessful,
            updatedAt = :date
        WHERE id = :id
    """)
    suspend fun updateRecallProgress(
        id: Long, 
        strength: Int,
        date: Date = Date(),
        nextDate: Date,
        wasSuccessful: Int
    )
}
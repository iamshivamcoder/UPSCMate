package com.example.upscmate.data.database.dao.syllabus

import androidx.room.*
import com.example.upscmate.data.database.entity.syllabus.OptionalSubjectEntity
import com.example.upscmate.data.database.relations.OptionalSubjectWithTopics
import kotlinx.coroutines.flow.Flow

/**
 * DAO for accessing and manipulating Optional Subject data in the database
 */
@Dao
interface OptionalSubjectDao {
    @Query("SELECT * FROM optional_subjects ORDER BY orderIndex")
    fun getAllOptionalSubjects(): Flow<List<OptionalSubjectEntity>>

    @Query("SELECT * FROM optional_subjects WHERE optionalSubjectId = :optionalSubjectId")
    fun getOptionalSubjectById(optionalSubjectId: Long): Flow<OptionalSubjectEntity>

    @Query("SELECT * FROM optional_subjects WHERE code = :code")
    fun getOptionalSubjectByCode(code: String): Flow<OptionalSubjectEntity?>

    @Query("SELECT * FROM optional_subjects ORDER BY popularity DESC")
    fun getOptionalSubjectsByPopularity(): Flow<List<OptionalSubjectEntity>>

    @Query("SELECT * FROM optional_subjects ORDER BY difficulty")
    fun getOptionalSubjectsByDifficulty(): Flow<List<OptionalSubjectEntity>>

    @Transaction
    @Query("SELECT * FROM optional_subjects WHERE optionalSubjectId = :optionalSubjectId")
    fun getOptionalSubjectWithTopics(optionalSubjectId: Long): Flow<OptionalSubjectWithTopics>

    @Transaction
    @Query("SELECT * FROM optional_subjects ORDER BY orderIndex")
    fun getAllOptionalSubjectsWithTopics(): Flow<List<OptionalSubjectWithTopics>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOptionalSubject(optionalSubject: OptionalSubjectEntity): Long

    @Update
    suspend fun updateOptionalSubject(optionalSubject: OptionalSubjectEntity)

    @Delete
    suspend fun deleteOptionalSubject(optionalSubject: OptionalSubjectEntity)

    @Query("""
        UPDATE optional_subjects 
        SET completedTopics = :completedCount
        WHERE optionalSubjectId = :optionalSubjectId
    """)
    suspend fun updateCompletedTopicsCount(optionalSubjectId: Long, completedCount: Int)

    @Query("""
        UPDATE optional_subjects 
        SET totalTopics = :totalTopics
        WHERE optionalSubjectId = :optionalSubjectId
    """)
    suspend fun updateTotalTopicsCount(optionalSubjectId: Long, totalTopics: Int)

    @Query("""
        UPDATE optional_subjects 
        SET popularity = popularity + 1
        WHERE optionalSubjectId = :optionalSubjectId
    """)
    suspend fun incrementPopularity(optionalSubjectId: Long)

    @Query("DELETE FROM optional_subjects")
    suspend fun deleteAllOptionalSubjects()

    /**
     * Get the count of optional subjects
     */
    @Query("SELECT COUNT(*) FROM optional_subjects")
    suspend fun getOptionalSubjectCount(): Int
}
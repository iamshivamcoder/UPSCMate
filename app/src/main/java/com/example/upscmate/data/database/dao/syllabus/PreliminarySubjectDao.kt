package com.example.upscmate.data.database.dao.syllabus

import androidx.room.*
import com.example.upscmate.data.database.entity.syllabus.PreliminarySubjectEntity
import com.example.upscmate.data.database.relations.PreliminarySubjectWithTopics
import kotlinx.coroutines.flow.Flow

/**
 * DAO for accessing and manipulating Preliminary subject data in the database
 */
@Dao
interface PreliminarySubjectDao {
    @Query("SELECT * FROM preliminary_subjects ORDER BY orderIndex")
    fun getAllPreliminarySubjects(): Flow<List<PreliminarySubjectEntity>>

    @Query("SELECT * FROM preliminary_subjects WHERE preliminarySubjectId = :preliminarySubjectId")
    fun getPreliminarySubjectById(preliminarySubjectId: Long): Flow<PreliminarySubjectEntity>

    @Query("SELECT * FROM preliminary_subjects WHERE examType = :examType ORDER BY orderIndex")
    fun getPreliminarySubjectsByType(examType: String): Flow<List<PreliminarySubjectEntity>>

    @Query("SELECT * FROM preliminary_subjects WHERE paperCode = :paperCode")
    fun getPreliminarySubjectByPaperCode(paperCode: String): Flow<PreliminarySubjectEntity?>

    @Transaction
    @Query("SELECT * FROM preliminary_subjects WHERE preliminarySubjectId = :preliminarySubjectId")
    fun getPreliminarySubjectWithTopics(preliminarySubjectId: Long): Flow<PreliminarySubjectWithTopics>

    @Transaction
    @Query("SELECT * FROM preliminary_subjects ORDER BY orderIndex")
    fun getAllPreliminarySubjectsWithTopics(): Flow<List<PreliminarySubjectWithTopics>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreliminarySubject(preliminarySubject: PreliminarySubjectEntity): Long

    @Update
    suspend fun updatePreliminarySubject(preliminarySubject: PreliminarySubjectEntity)

    @Delete
    suspend fun deletePreliminarySubject(preliminarySubject: PreliminarySubjectEntity)

    @Query("""
        UPDATE preliminary_subjects 
        SET completedTopics = :completedCount
        WHERE preliminarySubjectId = :preliminarySubjectId
    """)
    suspend fun updateCompletedTopicsCount(preliminarySubjectId: Long, completedCount: Int)

    @Query("""
        UPDATE preliminary_subjects 
        SET totalTopics = :totalTopics
        WHERE preliminarySubjectId = :preliminarySubjectId
    """)
    suspend fun updateTotalTopicsCount(preliminarySubjectId: Long, totalTopics: Int)

    @Query("DELETE FROM preliminary_subjects")
    suspend fun deleteAllPreliminarySubjects()

    /**
     * Get the count of preliminary subjects
     */
    @Query("SELECT COUNT(*) FROM preliminary_subjects")
    suspend fun getPreliminarySubjectCount(): Int
}
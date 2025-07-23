package com.example.upscmate.data.database.dao.syllabus

import androidx.room.*
import com.example.upscmate.data.database.entity.syllabus.MainsSubjectEntity
import com.example.upscmate.data.database.relations.MainsSubjectWithSections
import kotlinx.coroutines.flow.Flow

/**
 * DAO for accessing and manipulating Mains subject data in the database
 */
@Dao
interface MainsSubjectDao {
    @Query("SELECT * FROM mains_subjects ORDER BY orderIndex")
    fun getAllMainsSubjects(): Flow<List<MainsSubjectEntity>>

    @Query("SELECT * FROM mains_subjects WHERE mainsSubjectId = :mainsSubjectId")
    fun getMainsSubjectById(mainsSubjectId: Long): Flow<MainsSubjectEntity>

    @Query("SELECT * FROM mains_subjects WHERE paperType = :paperType ORDER BY orderIndex")
    fun getMainsSubjectsByType(paperType: String): Flow<List<MainsSubjectEntity>>

    @Query("SELECT * FROM mains_subjects WHERE paperCode = :paperCode")
    fun getMainsSubjectByPaperCode(paperCode: String): Flow<MainsSubjectEntity?>

    @Transaction
    @Query("SELECT * FROM mains_subjects WHERE mainsSubjectId = :mainsSubjectId")
    fun getMainsSubjectWithSections(mainsSubjectId: Long): Flow<MainsSubjectWithSections>

    @Transaction
    @Query("SELECT * FROM mains_subjects ORDER BY orderIndex")
    fun getAllMainsSubjectsWithSections(): Flow<List<MainsSubjectWithSections>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMainsSubject(mainsSubject: MainsSubjectEntity): Long

    @Update
    suspend fun updateMainsSubject(mainsSubject: MainsSubjectEntity)

    @Delete
    suspend fun deleteMainsSubject(mainsSubject: MainsSubjectEntity)

    @Query("""
        UPDATE mains_subjects 
        SET completedSections = :completedCount
        WHERE mainsSubjectId = :mainsSubjectId
    """)
    suspend fun updateCompletedSectionsCount(mainsSubjectId: Long, completedCount: Int)

    @Query("""
        UPDATE mains_subjects 
        SET totalSections = :totalSections
        WHERE mainsSubjectId = :mainsSubjectId
    """)
    suspend fun updateTotalSectionsCount(mainsSubjectId: Long, totalSections: Int)

    @Query("DELETE FROM mains_subjects")
    suspend fun deleteAllMainsSubjects()

    /**
     * Get the count of mains subjects
     */
    @Query("SELECT COUNT(*) FROM mains_subjects")
    suspend fun getMainsSubjectCount(): Int
}
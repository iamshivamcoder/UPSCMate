package com.example.upscmate.data.database.dao.syllabus

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.relations.SubjectWithTopics
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY orderIndex")
    fun getAllSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects ORDER BY orderIndex")
    suspend fun getAllSubjectsSync(): List<SubjectEntity>


    @Query("SELECT * FROM subjects WHERE subjectId = :subjectId")
    suspend fun getSubjectById(subjectId: Long): SubjectEntity?

    @Query("SELECT * FROM subjects WHERE name = :name LIMIT 1")
    suspend fun getSubjectByName(name: String): SubjectEntity?

    @Transaction
    @Query("SELECT * FROM subjects WHERE subjectId = :subjectId")
    fun getSubjectWithTopics(subjectId: Long): Flow<SubjectWithTopics>

    @Transaction
    @Query("SELECT * FROM subjects ORDER BY orderIndex")
    fun getAllSubjectsWithTopics(): Flow<List<SubjectWithTopics>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: SubjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSubjectIgnore(subject: SubjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSubjects(subjects: List<SubjectEntity>): List<Long>

    @Update
    suspend fun updateSubject(subject: SubjectEntity)

    @Delete
    suspend fun deleteSubject(subject: SubjectEntity)

    @Query("""
        UPDATE subjects 
        SET completedTopics = (
            SELECT COUNT(*) 
            FROM topics 
            WHERE subjectId = :subjectId 
            AND status = 'COMPLETED'
        )
        WHERE subjectId = :subjectId
    """)
    suspend fun updateCompletedTopicsCount(subjectId: Long)

    @Query("""
        UPDATE subjects 
        SET totalTopics = (
            SELECT COUNT(*) 
            FROM topics 
            WHERE subjectId = :subjectId
        )
        WHERE subjectId = :subjectId
    """)
    suspend fun updateTotalTopicsCount(subjectId: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM subjects WHERE subjectId = :subjectId)")
    fun exists(subjectId: Long): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM subjects WHERE name = :name)")
    suspend fun exists(name: String): Boolean

    @Query("DELETE FROM subjects")
    suspend fun deleteAllSubjects()
}
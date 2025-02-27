package com.example.upscmate.data.database.dao.syllabus

import androidx.room.*
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.relations.SubjectWithTopics
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY orderIndex")
    fun getAllSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects WHERE subjectId = :subjectId")
    fun getSubjectById(subjectId: Long): Flow<SubjectEntity>

    @Transaction
    @Query("SELECT * FROM subjects WHERE subjectId = :subjectId")
    fun getSubjectWithTopics(subjectId: Long): Flow<SubjectWithTopics>

    @Transaction
    @Query("SELECT * FROM subjects ORDER BY orderIndex")
    fun getAllSubjectsWithTopics(): Flow<List<SubjectWithTopics>>

    @Insert
    suspend fun insertSubject(subject: SubjectEntity): Long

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
}
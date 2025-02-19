package com.example.upscmate.data.dao

import androidx.room.*
import com.example.upscmate.data.models.StudySession
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {
    @Query("SELECT * FROM study_sessions")
    fun getAllSessions(): Flow<List<StudySession>>

    @Query("SELECT AVG(duration) FROM study_sessions")
    fun getStudyProgress(): Flow<Float>

    @Insert
    suspend fun insertSession(session: StudySession)

    @Query("UPDATE study_sessions SET duration = :progress WHERE id = (SELECT MAX(id) FROM study_sessions)")
    suspend fun updateProgress(progress: Float)
} 
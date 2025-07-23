package com.example.upscmate.data.repository.firestore

import com.example.upscmate.data.model.firestore.FirestoreStudySession
import com.example.upscmate.util.Resource
import kotlinx.coroutines.flow.Flow

interface StudySessionRepository {
    suspend fun createSession(session: FirestoreStudySession): Resource<FirestoreStudySession>
    suspend fun updateSession(session: FirestoreStudySession): Resource<FirestoreStudySession>
    suspend fun completeSession(sessionId: String): Resource<FirestoreStudySession>
    fun getSessionsByUser(userId: String): Flow<Resource<List<FirestoreStudySession>>>
    fun getSessionsByUserAndSubject(userId: String, subject: String): Flow<Resource<List<FirestoreStudySession>>>
    fun getSessionsByUserAndTopic(userId: String, topic: String): Flow<Resource<List<FirestoreStudySession>>>
    fun getTodaysSessions(userId: String): Flow<Resource<List<FirestoreStudySession>>>
    suspend fun getSessionStats(userId: String): Resource<SessionStats>
}

data class SessionStats(
    val totalSessions: Int = 0,
    val completedSessions: Int = 0,
    val totalDurationMinutes: Int = 0,
    val averageDurationMinutes: Int = 0,
    val targetAchievedCount: Int = 0,
    val typeDistribution: Map<FirestoreStudySession.StudyType, Int> = emptyMap()
)
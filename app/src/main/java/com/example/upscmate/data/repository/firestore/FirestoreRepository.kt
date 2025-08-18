package com.example.upscmate.data.repository.firestore

import com.example.upscmate.data.model.firestore.FirestoreBasicUser
import com.example.upscmate.data.model.firestore.FirestoreStudySession
import com.example.upscmate.data.model.firestore.FirestoreTopicRevision
import com.example.upscmate.data.model.firestore.FirestoreUser
import com.example.upscmate.util.Resource
import kotlinx.coroutines.flow.Flow

interface FirestoreRepository {
    // User operations
    suspend fun createUser(user: FirestoreUser): Resource<FirestoreUser>
    suspend fun updateUser(user: FirestoreUser): Resource<FirestoreUser>
    fun getUserFlow(userId: String): Flow<Resource<FirestoreUser>>
    fun getBasicUserFlow(userId: String): Flow<Resource<FirestoreBasicUser>>
    
    // Study session operations
    suspend fun createStudySession(session: FirestoreStudySession): Resource<FirestoreStudySession>
    suspend fun updateStudySession(session: FirestoreStudySession): Resource<FirestoreStudySession>
    suspend fun completeStudySession(sessionId: String): Resource<FirestoreStudySession>
    fun getUserStudySessions(userId: String): Flow<Resource<List<FirestoreStudySession>>>
    
    // Analytics operations
    suspend fun updateStudyStreak(userId: String)
    suspend fun updateTotalStudyTime(userId: String, additionalMinutes: Long)

    // User Preferences operations
    fun getUserPreferencesFlow(userId: String): Flow<Resource<Map<String, String>>>
    suspend fun updateUserPreference(userId: String, preferenceKey: String, preferenceValue: String): Resource<Unit>

    // Topic Revision operations
    suspend fun createTopicRevision(revision: FirestoreTopicRevision): Resource<FirestoreTopicRevision>
    suspend fun updateTopicRevision(revision: FirestoreTopicRevision): Resource<FirestoreTopicRevision>
    fun getTopicRevisionFlow(userId: String, topicId: Long): Flow<Resource<FirestoreTopicRevision>>
    fun getDueTopicRevisionsFlow(userId: String): Flow<Resource<List<FirestoreTopicRevision>>>
    suspend fun deleteTopicRevision(userId: String, topicId: Long): Resource<Unit>
}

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
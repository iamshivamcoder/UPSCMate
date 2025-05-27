package com.example.upscmate.data.repository.firestore

import com.example.upscmate.data.model.firestore.FirestoreUser
import com.example.upscmate.data.model.firestore.FirestoreStudySession
import kotlinx.coroutines.flow.Flow
import com.example.upscmate.util.Resource

interface FirestoreRepository {
    // User operations
    suspend fun createUser(user: FirestoreUser): Resource<FirestoreUser>
    suspend fun updateUser(user: FirestoreUser): Resource<FirestoreUser>
    fun getUserFlow(userId: String): Flow<Resource<FirestoreUser>>
    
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
}
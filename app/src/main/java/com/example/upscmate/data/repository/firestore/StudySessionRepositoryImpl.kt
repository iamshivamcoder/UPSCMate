package com.example.upscmate.data.repository.firestore

import android.util.Log
import com.example.upscmate.data.model.firestore.FirestoreStudySession
import com.example.upscmate.util.Resource
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StudySessionRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : StudySessionRepository {

    companion object {
        private const val TAG = "StudySessionRepository"
    }

    override suspend fun createSession(session: FirestoreStudySession): Resource<FirestoreStudySession> = try {
        Log.d(TAG, "Creating study session: $session")
        val docRef = firestore.collection(FirestoreStudySession.COLLECTION_NAME).document()
        val sessionWithId = session.copy(id = docRef.id)
        docRef.set(sessionWithId).await()
        Log.d(TAG, "Study session created successfully")
        Resource.success(sessionWithId)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to create study session", e)
        Resource.error("Failed to create study session: ${e.message}", e)
    }

    override suspend fun updateSession(session: FirestoreStudySession): Resource<FirestoreStudySession> = try {
        Log.d(TAG, "Updating study session: $session")
        firestore.collection(FirestoreStudySession.COLLECTION_NAME)
            .document(session.id)
            .set(session.copy(updatedAt = Timestamp.now()), SetOptions.merge())
            .await()
        Log.d(TAG, "Study session updated successfully")
        Resource.success(session)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to update study session", e)
        Resource.error("Failed to update study session: ${e.message}", e)
    }

    override suspend fun completeSession(sessionId: String): Resource<FirestoreStudySession> = try {
        Log.d(TAG, "Completing study session: $sessionId")
        val docRef = firestore.collection(FirestoreStudySession.COLLECTION_NAME).document(sessionId)
        val session = docRef.get().await().toObject(FirestoreStudySession::class.java)
            ?: throw Exception("Session not found")
        
        val completedSession = session.copy(
            isCompleted = true,
            updatedAt = Timestamp.now()
        )
        docRef.set(completedSession, SetOptions.merge()).await()
        Log.d(TAG, "Study session completed successfully")
        Resource.success(completedSession)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to complete study session", e)
        Resource.error("Failed to complete study session: ${e.message}", e)
    }

    override fun getSessionsByUser(userId: String): Flow<Resource<List<FirestoreStudySession>>> = callbackFlow {
        trySend(Resource.loading())
        
        val subscription = firestore.collection(FirestoreStudySession.COLLECTION_NAME)
            .whereEqualTo("user_id", userId)
            .orderBy("start_time", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error getting user sessions", error)
                    trySend(Resource.error("Failed to get sessions: ${error.message}", error))
                    return@addSnapshotListener
                }

                val sessions = snapshot?.documents?.mapNotNull {
                    it.toObject(FirestoreStudySession::class.java)
                } ?: emptyList()
                
                Log.d(TAG, "Retrieved ${sessions.size} sessions for user")
                trySend(Resource.success(sessions))
            }

        awaitClose { subscription.remove() }
    }

    override fun getSessionsByUserAndSubject(userId: String, subject: String): Flow<Resource<List<FirestoreStudySession>>> = callbackFlow {
        trySend(Resource.loading())
        
        val subscription = firestore.collection(FirestoreStudySession.COLLECTION_NAME)
            .whereEqualTo("user_id", userId)
            .whereEqualTo("subject", subject)
            .orderBy("start_time", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error getting subject sessions", error)
                    trySend(Resource.error("Failed to get sessions: ${error.message}", error))
                    return@addSnapshotListener
                }

                val sessions = snapshot?.documents?.mapNotNull {
                    it.toObject(FirestoreStudySession::class.java)
                } ?: emptyList()
                
                Log.d(TAG, "Retrieved ${sessions.size} sessions for subject")
                trySend(Resource.success(sessions))
            }

        awaitClose { subscription.remove() }
    }

    override fun getSessionsByUserAndTopic(userId: String, topic: String): Flow<Resource<List<FirestoreStudySession>>> = callbackFlow {
        trySend(Resource.loading())
        
        val subscription = firestore.collection(FirestoreStudySession.COLLECTION_NAME)
            .whereEqualTo("user_id", userId)
            .whereEqualTo("topic", topic)
            .orderBy("start_time", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error getting topic sessions", error)
                    trySend(Resource.error("Failed to get sessions: ${error.message}", error))
                    return@addSnapshotListener
                }

                val sessions = snapshot?.documents?.mapNotNull {
                    it.toObject(FirestoreStudySession::class.java)
                } ?: emptyList()
                
                Log.d(TAG, "Retrieved ${sessions.size} sessions for topic")
                trySend(Resource.success(sessions))
            }

        awaitClose { subscription.remove() }
    }

    override fun getTodaysSessions(userId: String): Flow<Resource<List<FirestoreStudySession>>> = callbackFlow {
        trySend(Resource.loading())
        
        // Get today's start and end timestamps
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val startOfDay = Timestamp(calendar.time)
        
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val startOfNextDay = Timestamp(calendar.time)
        
        val subscription = firestore.collection(FirestoreStudySession.COLLECTION_NAME)
            .whereEqualTo("user_id", userId)
            .whereGreaterThanOrEqualTo("start_time", startOfDay)
            .whereLessThan("start_time", startOfNextDay)
            .orderBy("start_time", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error getting today's sessions", error)
                    trySend(Resource.error("Failed to get sessions: ${error.message}", error))
                    return@addSnapshotListener
                }

                val sessions = snapshot?.documents?.mapNotNull {
                    it.toObject(FirestoreStudySession::class.java)
                } ?: emptyList()
                
                Log.d(TAG, "Retrieved ${sessions.size} sessions for today")
                trySend(Resource.success(sessions))
            }

        awaitClose { subscription.remove() }
    }

    override suspend fun getSessionStats(userId: String): Resource<SessionStats> = try {
        val snapshot = firestore.collection(FirestoreStudySession.COLLECTION_NAME)
            .whereEqualTo("user_id", userId)
            .get()
            .await()

        val sessions = snapshot.documents.mapNotNull {
            it.toObject(FirestoreStudySession::class.java)
        }

        val stats = SessionStats(
            totalSessions = sessions.size,
            completedSessions = sessions.count { it.isCompleted },
            totalDurationMinutes = sessions.sumOf { it.durationMinutes },
            averageDurationMinutes = if (sessions.isNotEmpty()) 
                sessions.sumOf { it.durationMinutes } / sessions.size else 0,
            targetAchievedCount = sessions.count { it.targetAchieved },
            typeDistribution = sessions
                .groupBy { FirestoreStudySession.StudyType.valueOf(it.studyType) }
                .mapValues { it.value.size }
        )
        
        Log.d(TAG, "Generated stats: $stats")
        Resource.success(stats)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to get session stats", e)
        Resource.error("Failed to get session stats: ${e.message}", e)
    }
}
package com.example.upscmate.data.repository.firestore

import android.util.Log
import com.example.upscmate.data.model.firestore.FirestoreUser
import com.example.upscmate.data.model.firestore.FirestoreStudySession
import com.example.upscmate.util.Resource
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : FirestoreRepository {

    companion object {
        private const val TAG = "FirestoreRepository"
        private const val USERS_COLLECTION = "users"
        private const val STUDY_SESSIONS_COLLECTION = "study_sessions"
    }

    override suspend fun createUser(user: FirestoreUser): Resource<FirestoreUser> = try {
        Log.d(TAG, "Creating user: $user")
        firestore.collection(USERS_COLLECTION)
            .document(user.uid)
            .set(user)
            .await()
        Log.d(TAG, "User created successfully")
        Resource.success(user)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to create user", e)
        Resource.error("Failed to create user: ${e.message}", e)
    }

    override suspend fun updateUser(user: FirestoreUser): Resource<FirestoreUser> = try {
        Log.d(TAG, "Updating user: $user")
        firestore.collection(USERS_COLLECTION)
            .document(user.uid)
            .set(user, SetOptions.merge())
            .await()
        Log.d(TAG, "User updated successfully")
        Resource.success(user)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to update user", e)
        Resource.error("Failed to update user: ${e.message}", e)
    }

    override fun getUserFlow(userId: String): Flow<Resource<FirestoreUser>> = callbackFlow {
        Log.d(TAG, "Starting user flow for ID: $userId")
        trySend(Resource.loading())

        val subscription = firestore.collection(USERS_COLLECTION)
            .document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error listening to user updates", error)
                    trySend(Resource.error("Failed to get user: ${error.message}", error))
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val user = snapshot.toObject(FirestoreUser::class.java)
                    if (user != null) {
                        Log.d(TAG, "User data received: $user")
                        trySend(Resource.success(user))
                    } else {
                        Log.e(TAG, "Failed to parse user data")
                        trySend(Resource.error("Failed to parse user data"))
                    }
                } else {
                    Log.e(TAG, "User document not found")
                    trySend(Resource.error("User not found"))
                }
            }

        Log.d(TAG, "User flow subscription started")
        awaitClose {
            Log.d(TAG, "Closing user flow subscription")
            subscription.remove()
        }
    }

    override suspend fun createStudySession(session: FirestoreStudySession): Resource<FirestoreStudySession> = try {
        val docRef = firestore.collection(STUDY_SESSIONS_COLLECTION).document()
        val sessionWithId = session.copy(id = docRef.id)
        docRef.set(sessionWithId).await()
        Resource.success(sessionWithId)
    } catch (e: Exception) {
        Resource.error("Failed to create study session: ${e.message}", e)
    }

    override suspend fun updateStudySession(session: FirestoreStudySession): Resource<FirestoreStudySession> = try {
        firestore.collection(STUDY_SESSIONS_COLLECTION)
            .document(session.id)
            .set(session, SetOptions.merge())
            .await()
        Resource.success(session)
    } catch (e: Exception) {
        Resource.error("Failed to update study session: ${e.message}", e)
    }

    override suspend fun completeStudySession(sessionId: String): Resource<FirestoreStudySession> = try {
        val docRef = firestore.collection(STUDY_SESSIONS_COLLECTION).document(sessionId)
        val session = docRef.get().await().toObject(FirestoreStudySession::class.java)
            ?: throw Exception("Session not found")
        
        val updatedSession = session.copy(isCompleted = true)
        docRef.set(updatedSession, SetOptions.merge()).await()
        Resource.success(updatedSession)
    } catch (e: Exception) {
        Resource.error("Failed to complete study session: ${e.message}", e)
    }

    override fun getUserStudySessions(userId: String): Flow<Resource<List<FirestoreStudySession>>> = callbackFlow {
        trySend(Resource.loading())

        val subscription = firestore.collection(STUDY_SESSIONS_COLLECTION)
            .whereEqualTo("user_id", userId)
            .orderBy("start_time")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.error("Failed to get study sessions: ${error.message}", error))
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val sessions = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(FirestoreStudySession::class.java)
                    }
                    trySend(Resource.success(sessions))
                } else {
                    trySend(Resource.error("No study sessions found"))
                }
            }

        awaitClose { subscription.remove() }
    }

    override suspend fun updateStudyStreak(userId: String) {
        try {
            val userRef = firestore.collection(USERS_COLLECTION).document(userId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(userRef)
                val currentStreak = snapshot.getLong("study_streak") ?: 0
                transaction.update(userRef, "study_streak", currentStreak + 1)
            }.await()
        } catch (e: Exception) {
            // Log error but don't fail
            e.printStackTrace()
        }
    }

    override suspend fun updateTotalStudyTime(userId: String, additionalMinutes: Long) {
        try {
            val userRef = firestore.collection(USERS_COLLECTION).document(userId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(userRef)
                val currentTime = snapshot.getLong("total_study_time") ?: 0
                transaction.update(userRef, "total_study_time", currentTime + additionalMinutes)
            }.await()
        } catch (e: Exception) {
            // Log error but don't fail
            e.printStackTrace()
        }
    }
}
package com.example.upscmate.data.repository.firestore

import com.example.upscmate.data.model.firestore.FirestoreBasicUser
import com.example.upscmate.data.model.firestore.FirestoreStudySession
import com.example.upscmate.data.model.firestore.FirestoreTopicRevision
import com.example.upscmate.data.model.firestore.FirestoreUser
import com.example.upscmate.util.Resource
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import timber.log.Timber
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
        private const val TOPIC_REVISIONS_COLLECTION = "topic_revisions"
    }

    override suspend fun createUser(user: FirestoreUser): Resource<FirestoreUser> = try {
        Timber.d("Creating user: $user")
        firestore.collection(USERS_COLLECTION)
            .document(user.uid)
            .set(user)
            .await()
        Timber.d("User created successfully")
        Resource.success(user)
    } catch (e: Exception) {
        Timber.e(e, "Failed to create user")
        Resource.error("Failed to create user: ${e.message}", e)
    }

    override suspend fun updateUser(user: FirestoreUser): Resource<FirestoreUser> = try {
        Timber.d("Updating user: $user")
        firestore.collection(USERS_COLLECTION)
            .document(user.uid)
            .set(user, SetOptions.merge())
            .await()
        Timber.d("User updated successfully")
        Resource.success(user)
    } catch (e: Exception) {
        Timber.e(e, "Failed to update user")
        Resource.error("Failed to update user: ${e.message}", e)
    }

    override fun getUserFlow(userId: String): Flow<Resource<FirestoreUser>> = callbackFlow {
        Timber.d("Starting user flow for ID: $userId")
        trySend(Resource.loading())

        val subscription = firestore.collection(USERS_COLLECTION)
            .document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Timber.e(error, "Error listening to user updates")
                    trySend(Resource.error("Failed to get user: ${error.message}", error))
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val user = snapshot.toObject(FirestoreUser::class.java)
                    if (user != null) {
                        Timber.d("User data received: $user")
                        trySend(Resource.success(user))
                    } else {
                        Timber.e("Failed to parse user data")
                        trySend(Resource.error("Failed to parse user data"))
                    }
                } else {
                    Timber.e("User document not found")
                    trySend(Resource.error("User not found"))
                }
            }

        Timber.d("User flow subscription started")
        awaitClose {
            Timber.d("Closing user flow subscription")
            subscription.remove()
        }
    }

    override fun getBasicUserFlow(userId: String): Flow<Resource<FirestoreBasicUser>> = callbackFlow {
        Timber.d("Starting basic user flow for ID: $userId")
        trySend(Resource.loading())

        val subscription = firestore.collection(USERS_COLLECTION)
            .document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Timber.e(error, "Error listening to basic user updates")
                    trySend(Resource.error("Failed to get basic user: ${error.message}", error))
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val basicUser = snapshot.toObject(FirestoreBasicUser::class.java)
                    if (basicUser != null) {
                        Timber.d("Basic user data received: $basicUser")
                        trySend(Resource.success(basicUser))
                    } else {
                        Timber.e("Failed to parse basic user data")
                        trySend(Resource.error("Failed to parse basic user data"))
                    }
                } else {
                    Timber.e("Basic user document not found")
                    trySend(Resource.error("Basic user not found"))
                }
            }

        Timber.d("Basic user flow subscription started")
        awaitClose {
            Timber.d("Closing basic user flow subscription")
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

    override fun getUserPreferencesFlow(userId: String): Flow<Resource<Map<String, String>>> = callbackFlow {
        Timber.d("Starting user preferences flow for ID: $userId")
        trySend(Resource.loading())

        val userDocumentRef = firestore.collection(USERS_COLLECTION).document(userId)
        val subscription = userDocumentRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Timber.e(error, "Error listening to user preferences updates for $userId")
                trySend(Resource.error("Failed to get user preferences: ${error.message}", error))
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                val user = snapshot.toObject(FirestoreUser::class.java)
                if (user != null) {
                    Timber.d("User preferences data received for $userId: ${user.preferencesMap}")
                    trySend(Resource.success(user.preferencesMap))
                } else {
                    Timber.e("Failed to parse user data for preferences for $userId")
                    // Send empty map if user exists but map is null or parsing fails, or error if that's more appropriate
                    trySend(Resource.success(emptyMap())) // Or Resource.error if this state is unexpected
                }
            } else {
                Timber.d("User document not found for preferences for $userId. Sending empty map.")
                trySend(Resource.success(emptyMap())) // No user doc means no prefs, not necessarily an error.
            }
        }
        Timber.d("User preferences flow subscription started for $userId")
        awaitClose {
            Timber.d("Closing user preferences flow subscription for $userId")
            subscription.remove()
        }
    }

    override suspend fun updateUserPreference(userId: String, preferenceKey: String, preferenceValue: String): Resource<Unit> = try {
        Timber.d("Updating user preference for $userId: $preferenceKey = $preferenceValue")
        val userDocumentRef = firestore.collection(USERS_COLLECTION).document(userId)
        
        // Update a specific key within the 'preferencesMap' field.
        // This uses dot notation to update a field within a map.
        // Ensures that only this specific preference is updated and other parts of the map remain untouched.
        userDocumentRef.update("preferencesMap.$preferenceKey", preferenceValue).await()
        
        Timber.d("User preference updated successfully for $userId")
        Resource.success(Unit)
    } catch (e: Exception) {
        Timber.e(e, "Failed to update user preference for $userId: $preferenceKey")
        Resource.error("Failed to update user preference: ${e.message}", e)
    }

    override suspend fun createTopicRevision(revision: FirestoreTopicRevision): Resource<FirestoreTopicRevision> = try {
        val docRef = firestore.collection(TOPIC_REVISIONS_COLLECTION).document()
        val revisionWithId = revision.copy(id = docRef.id)
        docRef.set(revisionWithId).await()
        Timber.d("Topic revision created successfully: ${revisionWithId.id}")
        Resource.success(revisionWithId)
    } catch (e: Exception) {
        Timber.e(e, "Failed to create topic revision")
        Resource.error("Failed to create topic revision: ${e.message}", e)
    }

    override suspend fun updateTopicRevision(revision: FirestoreTopicRevision): Resource<FirestoreTopicRevision> = try {
        firestore.collection(TOPIC_REVISIONS_COLLECTION)
            .document(revision.id)
            .set(revision, SetOptions.merge())
            .await()
        Timber.d("Topic revision updated successfully: ${revision.id}")
        Resource.success(revision)
    } catch (e: Exception) {
        Timber.e(e, "Failed to update topic revision")
        Resource.error("Failed to update topic revision: ${e.message}", e)
    }

    override fun getTopicRevisionFlow(userId: String, topicId: Long): Flow<Resource<FirestoreTopicRevision>> = callbackFlow {
        Timber.d("Starting topic revision flow for userId: $userId, topicId: $topicId")
        trySend(Resource.loading())

        val subscription = firestore.collection(TOPIC_REVISIONS_COLLECTION)
            .whereEqualTo("user_id", userId)
            .whereEqualTo("topic_id", topicId)
            .limit(1) // Assuming only one revision entry per user-topic pair
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Timber.e(error, "Error listening to topic revision updates")
                    trySend(Resource.error("Failed to get topic revision: ${error.message}", error))
                    return@addSnapshotListener
                }

                if (snapshot != null && !snapshot.isEmpty) {
                    val revision = snapshot.documents.first().toObject(FirestoreTopicRevision::class.java)
                    if (revision != null) {
                        Timber.d("Topic revision data received: $revision")
                        trySend(Resource.success(revision))
                    } else {
                        Timber.e("Failed to parse topic revision data")
                        trySend(Resource.error("Failed to parse topic revision data"))
                    }
                } else {
                    Timber.d("Topic revision document not found for userId: $userId, topicId: $topicId")
                    trySend(Resource.error("Topic revision not found"))
                }
            }

        Timber.d("Topic revision flow subscription started")
        awaitClose {
            Timber.d("Closing topic revision flow subscription")
            subscription.remove()
        }
    }

    override fun getDueTopicRevisionsFlow(userId: String): Flow<Resource<List<FirestoreTopicRevision>>> = callbackFlow {
        Timber.d("Starting due topic revisions flow for userId: $userId")
        trySend(Resource.loading())

        val currentTime = Timestamp.now().toDate().time // Get current time in milliseconds

        val subscription = firestore.collection(TOPIC_REVISIONS_COLLECTION)
            .whereEqualTo("user_id", userId)
            .whereLessThanOrEqualTo("next_revision_date", Timestamp(java.util.Date(currentTime))) // Query for due revisions
            .orderBy("next_revision_date")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Timber.e(error, "Error listening to due topic revisions updates")
                    trySend(Resource.error("Failed to get due topic revisions: ${error.message}", error))
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val revisions = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(FirestoreTopicRevision::class.java)
                    }
                    Timber.d("Due topic revisions data received: ${revisions.size} revisions")
                    trySend(Resource.success(revisions))
                } else {
                    Timber.d("No due topic revisions found for userId: $userId")
                    trySend(Resource.success(emptyList()))
                }
            }

        Timber.d("Due topic revisions flow subscription started")
        awaitClose {
            Timber.d("Closing due topic revisions flow subscription")
            subscription.remove()
        }
    }

    override suspend fun deleteTopicRevision(userId: String, topicId: Long): Resource<Unit> = try {
        Timber.d("Deleting topic revision for userId: $userId, topicId: $topicId")
        val querySnapshot = firestore.collection(TOPIC_REVISIONS_COLLECTION)
            .whereEqualTo("user_id", userId)
            .whereEqualTo("topic_id", topicId)
            .get()
            .await()

        if (!querySnapshot.isEmpty) {
            for (document in querySnapshot.documents) {
                document.reference.delete().await()
                Timber.d("Deleted Firestore topic revision document: ${document.id}")
            }
            Resource.success(Unit)
        } else {
            Timber.d("No Firestore topic revision found for userId: $userId, topicId: $topicId")
            Resource.success(Unit) // Consider it a success if nothing to delete
        }
    } catch (e: Exception) {
        Timber.e(e, "Failed to delete topic revision for userId: $userId, topicId: $topicId")
        Resource.error("Failed to delete topic revision: ${e.message}", e)
    }
}

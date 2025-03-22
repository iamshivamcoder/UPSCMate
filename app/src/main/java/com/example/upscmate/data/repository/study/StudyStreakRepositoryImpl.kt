package com.example.upscmate.data.repository.study

import com.example.upscmate.domain.model.study.Badge
import com.example.upscmate.domain.model.study.BadgeType
import com.example.upscmate.domain.model.study.StudyStreak
import com.example.upscmate.domain.repository.StudyStreakRepository
import com.example.upscmate.domain.util.Result
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of [StudyStreakRepository] that tracks study streaks and badges
 */
@Singleton
class StudyStreakRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : StudyStreakRepository {

    private val _studyStreakFlow = MutableStateFlow(StudyStreak(0, 0, 0))
    
    init {
        // Load initial data
        val userId = auth.currentUser?.uid
        if (userId != null) {
            firestore.collection("users")
                .document(userId)
                .collection("stats")
                .document("streak")
                .get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        val currentStreak = document.getLong("currentStreak")?.toInt() ?: 0
                        val longestStreak = document.getLong("longestStreak")?.toInt() ?: 0
                        val lastStudyDate = document.getTimestamp("lastStudyDate")?.toDate()
                        
                        val lastStudyTimestamp = lastStudyDate?.time ?: 0
                        
                        _studyStreakFlow.value = StudyStreak(
                            currentStreak = currentStreak,
                            longestStreak = longestStreak,
                            lastStudyDate = lastStudyTimestamp
                        )
                    }
                }
                .addOnFailureListener {
                    // Error loading study streak - silent fail
                }
        }
    }

    override suspend fun getStudyStreak(): Result<StudyStreak> {
        val userId =
            auth.currentUser?.uid ?: return Result.Error(Exception("User not authenticated"))
        
        return try {
            val document = firestore.collection("users")
                .document(userId)
                .collection("stats")
                .document("streak")
                .get()
                .await()
            
            if (document.exists()) {
                val currentStreak = document.getLong("currentStreak")?.toInt() ?: 0
                val longestStreak = document.getLong("longestStreak")?.toInt() ?: 0
                val lastStudyDate = document.getTimestamp("lastStudyDate")?.toDate()

                val lastStudyTimestamp = lastStudyDate?.time ?: 0
                
                val streak = StudyStreak(
                    currentStreak = currentStreak,
                    longestStreak = longestStreak,
                    lastStudyDate = lastStudyTimestamp
                )
                
                Result.Success(streak)
            } else {
                Result.Success(StudyStreak(0, 0, 0))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override fun getStudyStreakFlow(): Flow<StudyStreak> {
        return _studyStreakFlow.asStateFlow()
    }

    override suspend fun recordStudyActivity(): Result<StudyStreak> {
        val userId =
            auth.currentUser?.uid ?: return Result.Error(Exception("User not authenticated"))
        
        try {
            val document = firestore.collection("users")
                .document(userId)
                .collection("stats")
                .document("streak")
                .get()
                .await()
            
            val calendar = Calendar.getInstance()
            val today = calendar.time
            
            val currentStreak: Int
            val longestStreak: Int
            
            if (document.exists()) {
                val lastStudyDate = document.getTimestamp("lastStudyDate")?.toDate()
                val existingCurrentStreak = document.getLong("currentStreak")?.toInt() ?: 0
                val existingLongestStreak = document.getLong("longestStreak")?.toInt() ?: 0
                
                // Calculate if the streak continues or resets
                if (lastStudyDate != null) {
                    val diffInMillis = today.time - lastStudyDate.time
                    val diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis)
                    
                    currentStreak = when {
                        diffInDays == 0L -> existingCurrentStreak  // Already recorded today
                        diffInDays == 1L -> existingCurrentStreak + 1  // Consecutive day
                        else -> 1  // Streak broken, start new
                    }
                } else {
                    currentStreak = 1 // First time studying
                }
                
                longestStreak = maxOf(existingLongestStreak, currentStreak)
            } else {
                // First entry
                currentStreak = 1
                longestStreak = 1
            }
            
            // Update Firestore
            firestore.collection("users")
                .document(userId)
                .collection("stats")
                .document("streak")
                .set(mapOf(
                    "currentStreak" to currentStreak,
                    "longestStreak" to longestStreak,
                    "lastStudyDate" to today
                ))
                .await()
            
            val updatedStreak = StudyStreak(
                currentStreak = currentStreak,
                longestStreak = longestStreak,
                lastStudyDate = today.time
            )
            
            // Update the flow
            _studyStreakFlow.value = updatedStreak
            
            return Result.Success(updatedStreak)
        } catch (e: Exception) {
            return Result.Error(e)
        }
    }

    override suspend fun checkAndGrantBadges(): Result<List<Badge>> {
        val userId =
            auth.currentUser?.uid ?: return Result.Error(Exception("User not authenticated"))
        
        try {
            val streak = getStudyStreak()
            if (streak is Result.Error) {
                return Result.Error(
                    Exception("Failed to check badges"),
                    "Failed to get streak data"
                )
            }
            
            val currentStreak = (streak as Result.Success).data.currentStreak
            val newBadges = mutableListOf<Badge>()
            
            // Check streak milestones
            when {
                currentStreak >= 30 -> {
                    addBadgeIfNew(userId, Badge.createStreak(30))?.let {
                        newBadges.add(it)
                    }
                }
                currentStreak >= 14 -> {
                    addBadgeIfNew(userId, Badge.createStreak(14))?.let {
                        newBadges.add(it)
                    }
                }
                currentStreak >= 7 -> {
                    addBadgeIfNew(userId, Badge.createStreak(7))?.let {
                        newBadges.add(it)
                    }
                }
                currentStreak >= 3 -> {
                    addBadgeIfNew(userId, Badge.createStreak(3))?.let {
                        newBadges.add(it)
                    }
                }
            }
            
            return Result.Success(newBadges)
        } catch (e: Exception) {
            return Result.Error(e)
        }
    }

    private suspend fun addBadgeIfNew(userId: String, badge: Badge): Badge? {
        val badgeDoc = firestore.collection("users")
            .document(userId)
            .collection("badges")
            .document(badge.id)
            .get()
            .await()
            
        if (!badgeDoc.exists()) {
            firestore.collection("users")
                .document(userId)
                .collection("badges")
                .document(badge.id)
                .set(badge)
                .await()
                
            return badge
        }
        
        return null
    }

    override suspend fun markBadgeAsViewed(badgeId: String): Result<Unit> {
        val userId =
            auth.currentUser?.uid ?: return Result.Error(Exception("User not authenticated"))
        
        return try {
            firestore.collection("users")
                .document(userId)
                .collection("badges")
                .document(badgeId)
                .update("isNew", false)
                .await()
                
            Result.Success(Unit)
        } catch (e: Exception) {
            return Result.Error(e)
        }
    }

    override suspend fun getAllBadges(): Result<List<Badge>> {
        val userId =
            auth.currentUser?.uid ?: return Result.Error(Exception("User not authenticated"))
        
        return try {
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("badges")
                .get()
                .await()
                
            val badges = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Badge::class.java)
            }
            
            Result.Success(badges)
        } catch (e: Exception) {
            return Result.Error(e)
        }
    }

    override suspend fun getNewBadges(): Result<List<Badge>> {
        val userId =
            auth.currentUser?.uid ?: return Result.Error(Exception("User not authenticated"))
        
        return try {
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("badges")
                .whereEqualTo("isNew", true)
                .get()
                .await()
                
            val badges = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Badge::class.java)
            }
            
            Result.Success(badges)
        } catch (e: Exception) {
            return Result.Error(e)
        }
    }
}
package com.example.upscmate.data.repository.study

import com.example.upscmate.domain.model.study.Badge
import com.example.upscmate.domain.model.study.StudyStreak
import com.example.upscmate.domain.repository.StudyStreakRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import timber.log.Timber
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StudyStreakRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : StudyStreakRepository {

    override suspend fun getStudyStreak(): Result<StudyStreak> {
        return try {
            val userId =
                auth.currentUser?.uid ?: return Result.failure(Exception("User not authenticated"))
            val snapshot = firestore.collection("streaks")
                .document(userId)
                .get()
                .await()

            if (snapshot.exists()) {
                val streak =
                    snapshot.toObject(StudyStreak::class.java) ?: getDefaultStudyStreak()
                Result.success(streak)
            } else {
                // Return default streak if none exists
                Result.success(getDefaultStudyStreak())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getStudyStreakFlow(): Flow<StudyStreak> {
        return flow {
            val streakResult = getStudyStreak()
            if (streakResult.isSuccess) {
                emit(
                    streakResult.getOrNull() ?: getDefaultStudyStreak()
                )
            }
        }.catch { e ->
            emit(getDefaultStudyStreak())
        }
    }

    override suspend fun recordStudyActivity(): Result<StudyStreak> {
        return try {
            val userId =
                auth.currentUser?.uid ?: return Result.failure(Exception("User not authenticated"))

            // This is a simplified implementation
            // In a real app, you'd need to actually calculate the streak based on previous activity
            val streak = StudyStreak(
                currentStreak = 1,
                longestStreak = 1,
                lastStudyDate = System.currentTimeMillis(),
                studyDates = emptyList(),
                badges = emptyList()
            )

            firestore.collection("streaks")
                .document(userId)
                .set(streak)
                .await()

            Result.success(streak)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun checkAndGrantBadges(): Result<List<Badge>> {
        // Placeholder implementation
        return Result.success(emptyList())
    }

    override suspend fun markBadgeAsViewed(badgeId: String): Result<Unit> {
        // Placeholder implementation
        return Result.success(Unit)
    }

    override suspend fun getAllBadges(): Result<List<Badge>> {
        // Placeholder implementation
        return Result.success(emptyList())
    }

    override suspend fun getNewBadges(): Result<List<Badge>> {
        // Placeholder implementation
        return Result.success(emptyList())
    }

    private fun getDefaultStudyStreak(): StudyStreak {
        return StudyStreak(
            currentStreak = 0,
            longestStreak = 0,
            lastStudyDate = 0L,
            studyDates = emptyList(),
            badges = emptyList()
        )
    }
}
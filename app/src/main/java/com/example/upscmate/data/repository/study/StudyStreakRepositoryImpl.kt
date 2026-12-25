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

            val docRef = firestore.collection("streaks").document(userId)
            val snapshot = docRef.get().await()
            val now = System.currentTimeMillis()
            val cal = java.util.Calendar.getInstance()
            fun localDay(ms: Long): Long {
                cal.timeInMillis = ms
                val offset = cal.timeZone.getOffset(ms)
                return (ms + offset) / (24L * 60 * 60 * 1000)
            }
            val today = localDay(now)

            val existingStreak = if (snapshot.exists()) {
                val prevCurrent = snapshot.getLong("currentStreak")?.toInt() ?: 0
                val prevLongest = snapshot.getLong("longestStreak")?.toInt() ?: 0
                val prevLastDate = snapshot.getLong("lastStudyDate") ?: 0L
                @Suppress("UNCHECKED_CAST")
                val prevDates = (snapshot.get("studyDates") as? List<Number>)?.map { it.toLong() }.orEmpty()
                val prevDay = if (prevLastDate > 0L) localDay(prevLastDate) else -1L
                val newCurrent = when {
                    prevDay == today -> prevCurrent.coerceAtLeast(1)
                    prevDay == today - 1L -> prevCurrent + 1
                    else -> 1
                }
                val newLongest = maxOf(prevLongest, newCurrent)
                val updatedDates = (prevDates + now)
                    .distinctBy { localDay(it) }
                    .sortedDescending()
                    .take(60)
                StudyStreak(
                    currentStreak = newCurrent,
                    longestStreak = newLongest,
                    lastStudyDate = now,
                    studyDates = updatedDates,
                    badges = emptyList()
                )
            } else {
                StudyStreak(
                    currentStreak = 1,
                    longestStreak = 1,
                    lastStudyDate = now,
                    studyDates = listOf(now),
                    badges = emptyList()
                )
            }

            docRef.set(existingStreak, com.google.firebase.firestore.SetOptions.merge()).await()
            Result.success(existingStreak)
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
package com.example.upscmate.data.repository.study

import android.content.Context
import com.example.upscmate.data.database.dao.study.TopicRevisionDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.study.TopicRevisionEntity
import com.example.upscmate.data.model.firestore.FirestoreTopicRevision
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.domain.model.study.RevisionInterval
import com.example.upscmate.domain.model.study.RevisionSchedule
import com.example.upscmate.domain.model.study.calculateNextRevision
import com.google.firebase.Timestamp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RevisionRepository @Inject constructor(
    private val topicRevisionDao: TopicRevisionDao,
    private val topicDao: TopicDao,
    private val firestoreRepository: FirestoreRepository,
    private val authRepository: AuthRepository,
    private val context: Context? = null
) {
    private data class RevisionPrefs(
        val initialIntervalDays: Int = RevisionInterval.FIRST_REVIEW.days,
        val intervalMultiplier: Float = 1.0f,
        val useSpacedRepetition: Boolean = true,
        val adaptToPerformance: Boolean = true
    )

    private fun readRevisionPrefs(): RevisionPrefs {
        val prefs = context?.getSharedPreferences("revision_settings_prefs", Context.MODE_PRIVATE)
            ?: return RevisionPrefs()
        return RevisionPrefs(
            initialIntervalDays = prefs.getInt("initial_interval", RevisionInterval.FIRST_REVIEW.days),
            intervalMultiplier = prefs.getFloat("interval_multiplier", 1.0f),
            useSpacedRepetition = prefs.getBoolean("use_spaced_repetition", true),
            adaptToPerformance = prefs.getBoolean("adapt_to_performance", true)
        )
    }

    private fun nextDate(repetitionCount: Int, confidence: Float): Date {
        val prefs = readRevisionPrefs()
        return calculateNextRevision(
            repetitionCount = repetitionCount,
            confidenceLevel = confidence,
            initialIntervalDays = prefs.initialIntervalDays,
            intervalMultiplier = prefs.intervalMultiplier,
            useSpacedRepetition = prefs.useSpacedRepetition,
            adaptToPerformance = prefs.adaptToPerformance
        )
    }

    suspend fun scheduleTopicRevision(
        topicId: Long,
        confidence: Float = 0.5f
    ): Long {
        return withContext(Dispatchers.IO) {
            try {
                val existingRevision = topicRevisionDao.getRevisionByTopicId(topicId)
                val userId = authRepository.getCurrentUserId()

                if (existingRevision != null) {
                    val nextRevisionDate = nextDate(
                        repetitionCount = existingRevision.repetitionCount + 1,
                        confidence = confidence
                    )

                    val updatedRevision = existingRevision.copy(
                        lastRevisedDate = System.currentTimeMillis(),
                        nextRevisionDate = nextRevisionDate.time,
                        repetitionCount = existingRevision.repetitionCount + 1,
                        confidence = confidence
                    )

                    topicRevisionDao.updateRevision(updatedRevision)

                    if (!userId.isNullOrBlank()) {
                        val firestoreRevision = FirestoreTopicRevision(
                            id = updatedRevision.id.toString(),
                            userId = userId,
                            topicId = updatedRevision.topicId,
                            lastRevisedDate = Timestamp(Date(updatedRevision.lastRevisedDate)),
                            nextRevisionDate = Timestamp(Date(updatedRevision.nextRevisionDate)),
                            repetitionCount = updatedRevision.repetitionCount,
                            easeFactor = updatedRevision.easeFactor,
                            confidence = updatedRevision.confidence
                        )
                        firestoreRepository.updateTopicRevision(firestoreRevision)
                    }

                    return@withContext existingRevision.id
                } else {
                    val nextRevisionDate = nextDate(
                        repetitionCount = 0,
                        confidence = confidence
                    )

                    val newRevision = TopicRevisionEntity(
                        topicId = topicId,
                        nextRevisionDate = nextRevisionDate.time,
                        confidence = confidence
                    )

                    val localId = topicRevisionDao.insertRevision(newRevision)

                    if (!userId.isNullOrBlank() && localId > 0L) {
                        val firestoreRevision = FirestoreTopicRevision(
                            id = localId.toString(),
                            userId = userId,
                            topicId = newRevision.topicId,
                            lastRevisedDate = Timestamp(Date(newRevision.lastRevisedDate)),
                            nextRevisionDate = Timestamp(Date(newRevision.nextRevisionDate)),
                            repetitionCount = newRevision.repetitionCount,
                            easeFactor = newRevision.easeFactor,
                            confidence = newRevision.confidence
                        )
                        firestoreRepository.createTopicRevision(firestoreRevision)
                    }

                    return@withContext localId
                }
            } catch (e: Exception) {
                Timber.Forest.e(e, "Failed to schedule topic revision for topic $topicId")
                return@withContext -1L
            }
        }
    }

    suspend fun markTopicAsRevised(
        topicId: Long,
        confidence: Float
    ): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val existingRevision = topicRevisionDao.getRevisionByTopicId(topicId)
                if (existingRevision == null) {
                    return@withContext scheduleTopicRevision(topicId, confidence) > 0L
                }

                val nextRevisionDate = nextDate(
                    repetitionCount = existingRevision.repetitionCount + 1,
                    confidence = confidence
                )

                val updatedRevision = existingRevision.copy(
                    lastRevisedDate = System.currentTimeMillis(),
                    nextRevisionDate = nextRevisionDate.time,
                    repetitionCount = existingRevision.repetitionCount + 1,
                    confidence = confidence
                )

                topicRevisionDao.updateRevision(updatedRevision)

                val userId = authRepository.getCurrentUserId()
                if (!userId.isNullOrBlank()) {
                    val firestoreRevision = FirestoreTopicRevision(
                        id = updatedRevision.id.toString(),
                        userId = userId,
                        topicId = updatedRevision.topicId,
                        lastRevisedDate = Timestamp(Date(updatedRevision.lastRevisedDate)),
                        nextRevisionDate = Timestamp(Date(updatedRevision.nextRevisionDate)),
                        repetitionCount = updatedRevision.repetitionCount,
                        easeFactor = updatedRevision.easeFactor,
                        confidence = updatedRevision.confidence
                    )
                    firestoreRepository.updateTopicRevision(firestoreRevision)
                }

                return@withContext true
            } catch (e: Exception) {
                Timber.Forest.e(e, "Failed to mark topic as revised: $topicId")
                return@withContext false
            }
        }
    }

    fun getDueRevisions(): Flow<List<RevisionSchedule>> {
        val currentTime = System.currentTimeMillis()
        return topicRevisionDao.getDueRevisions(currentTime)
            .map { entities -> mapEntitiesToSchedules(entities) }
            .flowOn(Dispatchers.IO)
    }

    fun getDueRevisions(limit: Int): Flow<List<RevisionSchedule>> {
        val currentTime = System.currentTimeMillis()
        return topicRevisionDao.getDueRevisions(currentTime, limit)
            .map { entities -> mapEntitiesToSchedules(entities) }
            .flowOn(Dispatchers.IO)
    }

    fun getDueRevisionsCount(): Flow<Int> {
        return topicRevisionDao.getDueRevisionsCount(System.currentTimeMillis())
            .flowOn(Dispatchers.IO)
    }

    private suspend fun mapEntitiesToSchedules(entities: List<TopicRevisionEntity>): List<RevisionSchedule> {
        return entities.map { entity ->
            val topic = topicDao.getTopicByIdSync(entity.topicId)
            val subjectName = topic?.subjectId?.let { topicDao.getSubjectNameByIdSync(it) }
            RevisionSchedule(
                topicId = entity.topicId,
                lastRevisedDate = Date(entity.lastRevisedDate),
                nextRevisionDate = Date(entity.nextRevisionDate),
                repetitionCount = entity.repetitionCount,
                easeFactor = entity.easeFactor,
                topicName = topic?.name ?: "Unknown Topic",
                subjectName = subjectName ?: "Unknown Subject",
                confidence = entity.confidence
            )
        }
    }
}
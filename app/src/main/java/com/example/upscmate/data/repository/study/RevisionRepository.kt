package com.example.upscmate.data.repository.study

import com.example.upscmate.data.database.dao.study.TopicRevisionDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.model.firestore.FirestoreTopicRevision
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.domain.model.study.RevisionSchedule
import com.example.upscmate.domain.model.study.calculateNextRevision
import com.example.upscmate.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flowOf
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
    private val authRepository: AuthRepository
) {
    suspend fun scheduleTopicRevision(
        topicId: Long,
        confidence: Float = 0.5f
    ): Long {
        return withContext(Dispatchers.IO) {
            try {
                val existingRevision = topicRevisionDao.getRevisionByTopicId(topicId)
                val userId = authRepository.getCurrentUserId() ?: return@withContext -1L

                if (existingRevision != null) {
                    val nextRevisionDate = calculateNextRevision(
                        repetitionCount = existingRevision.repetitionCount + 1,
                        confidenceLevel = confidence
                    )

                    val updatedRevision = existingRevision.copy(
                        lastRevisedDate = System.currentTimeMillis(),
                        nextRevisionDate = nextRevisionDate.time,
                        repetitionCount = existingRevision.repetitionCount + 1,
                        confidence = confidence
                    )

                    topicRevisionDao.updateRevision(updatedRevision)

                    val firestoreRevision = FirestoreTopicRevision(
                        id = updatedRevision.id.toString(),
                        userId = userId,
                        topicId = updatedRevision.topicId,
                        lastRevisedDate = com.google.firebase.Timestamp(Date(updatedRevision.lastRevisedDate)),
                        nextRevisionDate = com.google.firebase.Timestamp(Date(updatedRevision.nextRevisionDate)),
                        repetitionCount = updatedRevision.repetitionCount,
                        easeFactor = updatedRevision.easeFactor,
                        confidence = updatedRevision.confidence
                    )
                    firestoreRepository.updateTopicRevision(firestoreRevision)

                    return@withContext existingRevision.id
                } else {
                    val nextRevisionDate = calculateNextRevision(
                        repetitionCount = 0,
                        confidenceLevel = confidence
                    )

                    val newRevision = com.example.upscmate.data.database.entity.study.TopicRevisionEntity(
                        topicId = topicId,
                        nextRevisionDate = nextRevisionDate.time,
                        confidence = confidence
                    )

                    val localId = topicRevisionDao.insertRevision(newRevision)

                    val firestoreRevision = FirestoreTopicRevision(
                        id = localId.toString(),
                        userId = userId,
                        topicId = newRevision.topicId,
                        lastRevisedDate = com.google.firebase.Timestamp(Date(newRevision.lastRevisedDate)),
                        nextRevisionDate = com.google.firebase.Timestamp(Date(newRevision.nextRevisionDate)),
                        repetitionCount = newRevision.repetitionCount,
                        easeFactor = newRevision.easeFactor,
                        confidence = newRevision.confidence
                    )
                    firestoreRepository.createTopicRevision(firestoreRevision)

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
                val userId = authRepository.getCurrentUserId() ?: return@withContext false
                val existingRevision = topicRevisionDao.getRevisionByTopicId(topicId)
                    ?: return@withContext false

                val nextRevisionDate = calculateNextRevision(
                    repetitionCount = existingRevision.repetitionCount + 1,
                    confidenceLevel = confidence
                )

                val updatedRevision = existingRevision.copy(
                    lastRevisedDate = System.currentTimeMillis(),
                    nextRevisionDate = nextRevisionDate.time,
                    repetitionCount = existingRevision.repetitionCount + 1,
                    confidence = confidence
                )

                topicRevisionDao.updateRevision(updatedRevision)

                val firestoreRevision = FirestoreTopicRevision(
                    id = updatedRevision.id.toString(),
                    userId = userId,
                    topicId = updatedRevision.topicId,
                    lastRevisedDate = com.google.firebase.Timestamp(Date(updatedRevision.lastRevisedDate)),
                    nextRevisionDate = com.google.firebase.Timestamp(Date(updatedRevision.nextRevisionDate)),
                    repetitionCount = updatedRevision.repetitionCount,
                    easeFactor = updatedRevision.easeFactor,
                    confidence = updatedRevision.confidence
                )
                firestoreRepository.updateTopicRevision(firestoreRevision)

                return@withContext true
            } catch (e: Exception) {
                Timber.Forest.e(e, "Failed to mark topic as revised: $topicId")
                return@withContext false
            }
        }
    }

    fun getDueRevisions(): Flow<List<RevisionSchedule>> {
        val userId = authRepository.getCurrentUserId() ?: return emptyFlow()
        return firestoreRepository.getDueTopicRevisionsFlow(userId).map { resource ->
            when (resource) {
                is Resource.Success -> {
                    resource.data.map { firestoreRevision ->
                        val topic = topicDao.getTopicByIdSync(firestoreRevision.topicId)
                        RevisionSchedule(
                            topicId = firestoreRevision.topicId,
                            lastRevisedDate = firestoreRevision.lastRevisedDate.toDate(),
                            nextRevisionDate = firestoreRevision.nextRevisionDate.toDate(),
                            repetitionCount = firestoreRevision.repetitionCount,
                            easeFactor = firestoreRevision.easeFactor,
                            topicName = topic?.name ?: "Unknown Topic",
                            subjectName = topic?.subjectId?.let {
                                topicDao.getSubjectNameByIdSync(it)
                            } ?: "Unknown Subject",
                            confidence = firestoreRevision.confidence
                        )
                    }
                }
                is Resource.Error -> {
                    Timber.Forest.e(resource.exception, "Error fetching due revisions from Firestore")
                    emptyList()
                }
                is Resource.Loading -> {
                    emptyList()
                }
            }
        }.flowOn(Dispatchers.IO)
    }

    fun getDueRevisions(limit: Int): Flow<List<RevisionSchedule>> {
        return getDueRevisions().map { it.take(limit) }
    }

    fun getDueRevisionsCount(): Flow<Int> {
        val userId = authRepository.getCurrentUserId() ?: return flowOf(0)
        return firestoreRepository.getDueTopicRevisionsFlow(userId)
            .map { resource ->
                when (resource) {
                    is Resource.Success -> resource.data.size
                    is Resource.Error -> {
                        Timber.Forest.e(resource.exception, "Error fetching due revisions count from Firestore")
                        0
                    }
                    is Resource.Loading -> -1
                }
            }
            .filter { it >= 0 }
    }
}
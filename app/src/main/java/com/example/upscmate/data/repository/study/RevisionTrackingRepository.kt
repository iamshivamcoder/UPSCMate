package com.example.upscmate.data.repository.study

import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.model.Result
import com.example.upscmate.utils.FlowExtensions.asResult
import kotlinx.coroutines.flow.*
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RevisionTrackingRepository @Inject constructor(
    private val topicDao: TopicDao
) {
    companion object {
        private val ONE_WEEK = TimeUnit.DAYS.toMillis(7)
        private val ONE_MONTH = TimeUnit.DAYS.toMillis(30)
    }

    // Get topics due for revision (not studied in last week)
    fun getDueRevisions(limit: Int = 5): Flow<Result<List<TopicEntity>>> =
        topicDao.getInProgressTopics(limit)
            .map { topics ->
                topics.filter { topic ->
                    val lastStudied = topic.lastStudied ?: 0
                    val timeSinceLastStudy = System.currentTimeMillis() - lastStudied
                    timeSinceLastStudy >= ONE_WEEK
                }
            }
            .asResult()

    // Get topic progress
    fun getTopicProgress(topicId: Long): Flow<Result<Float>> = flow {
        val topic = topicDao.getTopicById(topicId)
        topic?.let {
            val progress = when (it.status) {
                TopicStatus.NOT_STARTED -> 0f
                TopicStatus.IN_PROGRESS -> {
                    val daysSinceStart = (System.currentTimeMillis() - (it.lastStudied ?: 0)) / TimeUnit.DAYS.toMillis(1)
                    val progressValue = (it.revisionCount.toFloat() / 5f).coerceIn(0f, 1f)
                    if (daysSinceStart > 30) progressValue * 0.8f else progressValue
                }
                TopicStatus.COMPLETED -> 1f
            }
            emit(Result.Success(progress))
        } ?: emit(Result.Error(Exception("Topic not found")))
    }

    // Get subject completion stats
    suspend fun getSubjectProgress(subjectId: Long): Float {
        val completedCount = topicDao.getCompletedTopicsCount(subjectId)
        val totalTopics = topicDao.getTopicsBySubject(subjectId)
            .first().size
        return if (totalTopics > 0) completedCount.toFloat() / totalTopics else 0f
    }

    // Mark topic as revised
    suspend fun markTopicAsRevised(topicId: Long) {
        topicDao.markTopicAsStudied(topicId)
    }

    // Calculate days since last revision
    fun getDaysSinceLastRevision(lastStudied: Long?): Int {
        if (lastStudied == null) return Int.MAX_VALUE
        return ((System.currentTimeMillis() - lastStudied) / TimeUnit.DAYS.toMillis(1)).toInt()
    }
}
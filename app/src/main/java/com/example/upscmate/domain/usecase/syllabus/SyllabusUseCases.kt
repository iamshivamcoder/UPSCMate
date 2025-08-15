package com.example.upscmate.domain.usecase.syllabus

// Consolidated Imports:
import com.example.upscmate.analytics.ErrorLogger
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import com.example.upscmate.domain.model.syllabus.Topic
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import com.example.upscmate.domain.model.Topic as DomainTopic // Alias from GetTopicsByPreparationTypeUseCase.kt

// Content from GetTopicUseCases.kt
class GetTopicByIdUseCase @Inject constructor(
    private val topicRepository: TopicRepository,
    private val mapper: TopicMapper
) {
    suspend operator fun invoke(id: Long): Topic? =
        topicRepository.getTopicById(id)?.let { mapper.mapToDomain(it) }
}

class GetTopicsBySubjectUseCase @Inject constructor(
    private val topicRepository: TopicRepository,
    private val mapper: TopicMapper
) {
    operator fun invoke(subjectId: Long): Flow<List<Topic>> =
        topicRepository.getTopicsBySubject(subjectId).map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }
}

class GetInProgressTopicsUseCase @Inject constructor(
    private val topicRepository: TopicRepository,
    private val mapper: TopicMapper
) {
    operator fun invoke(limit: Int): Flow<List<Topic>> =
        topicRepository.getInProgressTopics(limit).map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }
}

class GetStudiedTopicsUseCase @Inject constructor(
    private val topicRepository: TopicRepository,
    private val mapper: TopicMapper
) {
    operator fun invoke(params: GetStudiedTopicsParams): Flow<List<Topic>> =
        topicRepository.getStudiedTopics(params.subjectId, params.minProgress).map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }
}

data class GetStudiedTopicsParams(
    val subjectId: Long,
    val minProgress: Float = 0f
)

// Content from TopicActionUseCases.kt
class MarkTopicAsStudiedUseCase @Inject constructor(
    private val topicRepository: TopicRepository
) {
    suspend operator fun invoke(id: Long) {
        topicRepository.markTopicAsStudied(id)
    }
}

class MarkTopicAsCompletedUseCase @Inject constructor(
    private val topicRepository: TopicRepository
) {
    suspend operator fun invoke(id: Long) {
        topicRepository.markTopicAsCompleted(id)
    }
}

class UpdateTopicStatusUseCase @Inject constructor(
    private val topicRepository: TopicRepository
) {
    suspend operator fun invoke(params: UpdateTopicStatusParams) {
        topicRepository.updateTopicStatus(params.topicId, params.status)
    }
}

data class UpdateTopicStatusParams(
    val topicId: Long,
    val status: TopicStatus
)

class SaveTopicUseCase @Inject constructor(
    private val topicRepository: TopicRepository,
    private val mapper: TopicMapper
) {
    suspend operator fun invoke(topic: Topic): Long {
        val entity = mapper.mapToEntity(topic)
        return topicRepository.insertTopic(entity)
    }
}

class DeleteTopicUseCase @Inject constructor(
    private val topicRepository: TopicRepository,
    private val mapper: TopicMapper
) {
    suspend operator fun invoke(topic: Topic) {
        val entity = mapper.mapToEntity(topic)
        topicRepository.deleteTopic(entity)
    }
}

// Content from UpdateTopicProgressUseCase.kt
data class UpdateTopicProgressParams(
    val topicId: Long,
    val preparationType: PreparationType,
    val progress: Float
)

class UpdateTopicProgressUseCase @Inject constructor(
    private val topicRepository: TopicRepository,
    private val errorLogger: ErrorLogger
) {
    suspend operator fun invoke(params: UpdateTopicProgressParams): Boolean {
        // Log the progress update
        android.util.Log.d("UpdateTopicProgress",
            "Updating topic ${params.topicId} progress: ${params.progress} for prep type: ${params.preparationType}")

        return try {
            // FIXED: Ensure proper handling of all preparation types
            // First, validate the parameters
            if (params.progress < 0f || params.progress > 1f) {
                android.util.Log.e("UpdateTopicProgress",
                    "Invalid progress value: ${params.progress}. Must be between 0 and 1.")
                return false
            }

            // Use the most direct repository method for each preparation type
            val result: Boolean = when (params.preparationType) {
                PreparationType.PRELIMS -> {
                    topicRepository.updatePrelimsProgress(
                        topicId = params.topicId,
                        progress = params.progress
                    )
                }
                PreparationType.MAINS -> {
                    topicRepository.updateMainsProgress(
                        topicId = params.topicId,
                        progress = params.progress
                    )
                }
                PreparationType.BOTH -> {
                    // Use the dedicated "both" method to ensure atomic update
                    topicRepository.updateBothProgress(
                        topicId = params.topicId,
                        progress = params.progress
                    )
                }
            }

            if (!result) {
                android.util.Log.e("UpdateTopicProgress", "Failed to update topic progress")
            }

            result
        } catch (e: Exception) {
            android.util.Log.e("UpdateTopicProgress", "Error updating topic progress: ${e.message}")
            errorLogger.logError(e)
            e.printStackTrace()
            false
        }
    }
}

// Content from GetTopicsByPreparationTypeUseCase.kt
data class GetTopicsByPreparationTypeParams(
    val subjectId: Long,
    val preparationType: PreparationType
)

class GetTopicsByPreparationTypeUseCase @Inject constructor(
    private val topicRepository: TopicRepository,
    private val mapper: TopicMapper // Changed from topicMapper
) {
    operator fun invoke(params: GetTopicsByPreparationTypeParams): Flow<List<DomainTopic>> {
        return topicRepository.getTopicsByPreparationType(
            subjectId = params.subjectId,
            preparationType = params.preparationType
        ).map { entities ->
            entities.map { entity ->
              // Manual mapping since we have time property issues
              DomainTopic(
                  id = entity.id,
                  subjectId = entity.subjectId,
                  name = entity.name,
                  description = entity.description,
                  importance = entity.importance,
                  status = entity.status,
                  lastStudied = entity.lastStudied,
                  revisionCount = entity.prelimsRevisionCount + entity.mainsRevisionCount,
                  prelimsProgress = entity.prelimsProgress,
                  mainsProgress = entity.mainsProgress,
                  lastStudiedFor = entity.lastStudiedFor,
                  prelimsRevisionCount = entity.prelimsRevisionCount,
                  mainsRevisionCount = entity.mainsRevisionCount,
                  createdAt = entity.createdAt,
                  updatedAt = entity.updatedAt
              )
          }
      }
   }
}

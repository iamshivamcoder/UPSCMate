package com.example.upscmate.domain.usecase.syllabus

import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import com.example.upscmate.domain.model.Topic as DomainTopic

/**
 * Gets topics filtered by preparation type
 */
data class GetTopicsByPreparationTypeParams(
    val subjectId: Long,
    val preparationType: PreparationType
)

class GetTopicsByPreparationTypeUseCase @Inject constructor(
    private val topicRepository: TopicRepository,
    private val topicMapper: TopicMapper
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
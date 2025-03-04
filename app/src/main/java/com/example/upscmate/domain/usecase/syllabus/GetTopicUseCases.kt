package com.example.upscmate.domain.usecase.syllabus

import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import com.example.upscmate.domain.model.syllabus.Topic
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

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
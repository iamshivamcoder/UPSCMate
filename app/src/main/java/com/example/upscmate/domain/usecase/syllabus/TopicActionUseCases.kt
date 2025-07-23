package com.example.upscmate.domain.usecase.syllabus

import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import com.example.upscmate.domain.model.syllabus.Topic
import javax.inject.Inject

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
/**
 * UPSCMate App
 * Module: Syllabus
 * Feature: Topic Progress
 * 
 * Purpose: Updates the progress of a topic
 * 
 * Location Rule: This file must remain in domain/usecase/syllabus/
 * Naming Rule: Must follow pattern UpdateTopicProgressUseCase.kt
 */

package com.example.upscmate.domain.usecase.syllabus

import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.repository.syllabus.TopicRepository
import javax.inject.Inject

data class UpdateTopicProgressParams(
    val topicId: Long,
    val preparationType: PreparationType,
    val progress: Float
)

class UpdateTopicProgressUseCase @Inject constructor(
    private val topicRepository: TopicRepository
) {
    suspend operator fun invoke(params: UpdateTopicProgressParams) {
        when (params.preparationType) {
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
                topicRepository.updateBothProgress(
                    topicId = params.topicId,
                    progress = params.progress
                )
            }
        }
    }
}
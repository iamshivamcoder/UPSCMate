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
    suspend operator fun invoke(params: UpdateTopicProgressParams): Boolean {
        // Log the progress update
        android.util.Log.d("UpdateTopicProgress", 
            "Updating topic ${params.topicId} progress: ${params.progress} for prep type: ${params.preparationType}")
        
        return try {
            val result = when (params.preparationType) {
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
                    // Log warning about BOTH usage
                    android.util.Log.w("UpdateTopicProgress", 
                        "Using PreparationType.BOTH is discouraged. Consider using a specific type instead.")
                        
                    // Update both prelims and mains progress separately instead of using BOTH
                    val prelimsResult = topicRepository.updatePrelimsProgress(
                        topicId = params.topicId,
                        progress = params.progress
                    )
                    val mainsResult = topicRepository.updateMainsProgress(
                        topicId = params.topicId,
                        progress = params.progress
                    )
                    prelimsResult && mainsResult
                }
            }
            
            if (!result) {
                android.util.Log.e("UpdateTopicProgress", "Failed to update topic progress")
            }
            
            result
        } catch (e: Exception) {
            android.util.Log.e("UpdateTopicProgress", "Error updating topic progress: ${e.message}")
            false
        }
    }
}
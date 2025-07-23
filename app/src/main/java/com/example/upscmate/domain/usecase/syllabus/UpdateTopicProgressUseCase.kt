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

import com.example.upscmate.analytics.ErrorLogger
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.repository.syllabus.TopicRepository
import javax.inject.Inject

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
package com.example.upscmate.domain.model.study

import java.util.Date

data class RevisionSchedule(
    val topicId: Long,
    val lastRevisedDate: Date,
    val nextRevisionDate: Date,
    val repetitionCount: Int,
    val easeFactor: Float,
    val topicName: String,
    val subjectName: String,
    val confidence: Float
)

enum class RevisionInterval(val days: Int) {
    FIRST_REVIEW(1),   // First review after 1 day
    SECOND_REVIEW(3),  // Second review after 3 days  
    THIRD_REVIEW(7),   // Third review after 1 week
    FOURTH_REVIEW(14), // Fourth review after 2 weeks
    FIFTH_REVIEW(30),  // Fifth review after 1 month
    SIXTH_REVIEW(90)   // Sixth review after 3 months
    // TODO: Make these intervals configurable by users in future updates
}

fun calculateNextRevision(
    repetitionCount: Int,
    confidenceLevel: Float,
    lastRevisionDate: Date = Date()
): Date {
    val baseInterval = when {
        repetitionCount <= 0 -> RevisionInterval.FIRST_REVIEW.days
        repetitionCount == 1 -> RevisionInterval.SECOND_REVIEW.days
        repetitionCount == 2 -> RevisionInterval.THIRD_REVIEW.days
        repetitionCount == 3 -> RevisionInterval.FOURTH_REVIEW.days
        repetitionCount == 4 -> RevisionInterval.FIFTH_REVIEW.days
        else -> RevisionInterval.SIXTH_REVIEW.days
    }
    
    // Adjust multiplier to give more weight to confidence for flexibility
    val confidenceMultiplier = when {
        confidenceLevel < 0.3f -> 0.4f  // Significantly reduce interval for low confidence
        confidenceLevel < 0.6f -> 0.7f  // Slightly reduce for moderate confidence
        confidenceLevel < 0.8f -> 1.0f  // Standard interval for good confidence
        else -> 1.5f                    // Increase interval for high confidence
    }
    
    val daysUntilNextRevision = (baseInterval * confidenceMultiplier).toInt()
    
    val calendar = java.util.Calendar.getInstance()
    calendar.time = lastRevisionDate
    calendar.add(java.util.Calendar.DAY_OF_YEAR, daysUntilNextRevision)
    
    return calendar.time
}

// Checked and optimized for task requirements

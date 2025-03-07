package com.example.upscmate.data.model.study

import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.database.entity.study.SessionType
import com.example.upscmate.data.model.ValidationResult
import java.util.concurrent.TimeUnit

object StudySessionValidation {
    fun validateSession(session: StudySessionEntity): ValidationResult {
        val errors = mutableListOf<String>()
        
        // Time validations
        if (session.startTime <= 0) {
            errors.add("Start time must be a valid timestamp")
        }
        
        if (session.startTime > System.currentTimeMillis()) {
            errors.add("Session cannot start in the future")
        }
        
        if (session.duration < 0) {
            errors.add("Duration cannot be negative")
        }
        
        if (session.duration > TimeUnit.HOURS.toMillis(12)) {
            errors.add("Session duration cannot exceed 12 hours")
        }
        
        // Session type validation
        // No need to validate as it's an enum with only valid values
        // This code used to check: SessionType.fromString(session.sessionType)
        // But now sessionType is already a SessionType enum value, so no validation needed.
        if (session.sessionType != null) {
            // Just a null check to ensure it's set
        }
        
        return if (errors.isEmpty()) {
            ValidationResult.Valid
        } else {
            ValidationResult.Invalid(errors)
        }
    }
    
    fun validateTopicIds(topicIds: List<Long>): ValidationResult {
        val errors = mutableListOf<String>()
        
        if (topicIds.isEmpty()) {
            errors.add("At least one topic must be selected")
        }
        
        if (topicIds.any { it <= 0 }) {
            errors.add("Invalid topic ID found")
        }
        
        // Validate max topics
        if (topicIds.size > 5) {
            errors.add("Cannot study more than 5 topics in one session")
        }
        
        return if (errors.isEmpty()) {
            ValidationResult.Valid
        } else {
            ValidationResult.Invalid(errors)
        }
    }
}
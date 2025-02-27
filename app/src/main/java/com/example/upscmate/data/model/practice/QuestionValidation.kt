package com.example.upscmate.data.model.practice

import com.example.upscmate.data.database.entity.practice.QuestionEntity
import com.example.upscmate.data.database.entity.practice.QuestionOptionEntity
import com.example.upscmate.data.model.ValidationResult

object QuestionValidation {
    fun validateQuestion(question: QuestionEntity): ValidationResult {
        val errors = mutableListOf<String>()
        
        if (question.questionText.isBlank()) {
            errors.add("Question text cannot be empty")
        }
        
        if (question.difficulty !in 1..5) {
            errors.add("Difficulty must be between 1 and 5")
        }
        
        if (question.marks <= 0) {
            errors.add("Marks must be greater than 0")
        }
        
        return if (errors.isEmpty()) {
            ValidationResult.Valid
        } else {
            ValidationResult.Invalid(errors)
        }
    }
    
    fun validateOptions(options: List<QuestionOptionEntity>): ValidationResult {
        val errors = mutableListOf<String>()
        
        if (options.isEmpty()) {
            errors.add("At least one option is required")
        }
        
        val hasCorrectAnswer = options.any { it.isCorrect }
        if (!hasCorrectAnswer) {
            errors.add("At least one correct answer is required")
        }
        
        options.forEach { option ->
            if (option.optionText.isBlank()) {
                errors.add("Option text cannot be empty")
            }
        }
        
        return if (errors.isEmpty()) {
            ValidationResult.Valid
        } else {
            ValidationResult.Invalid(errors)
        }
    }
}
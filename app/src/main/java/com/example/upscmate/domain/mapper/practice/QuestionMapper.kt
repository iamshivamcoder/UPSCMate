package com.example.upscmate.domain.mapper.practice

import com.example.upscmate.data.database.relations.QuestionWithOptions
import com.example.upscmate.domain.model.practice.Question
import javax.inject.Inject

class QuestionMapper @Inject constructor() {
    
    fun mapToDomain(questionWithOptions: QuestionWithOptions): Question {
        val question = questionWithOptions.question
        val options = questionWithOptions.options.sortedBy { it.orderIndex }
        
        // Find the correct option index
        val correctOptionIndex = options.indexOfFirst { it.isCorrect }
        
        return Question(
            id = question.questionId.toString(),
            index = 0, // This is not stored in the database, typically set by UI
            text = question.questionText,
            options = options.map { it.optionText },
            correctOptionIndex = correctOptionIndex.takeIf { it >= 0 } ?: 0,
            explanation = question.explanation,
            topicId = question.topic_id,
            difficulty = question.difficulty,
            topic = null, // This should be set by the repository or UI layer
            selectedOption = null // This is typically set by UI, not from database
        )
    }
    
    fun mapToDomainList(questionsWithOptions: List<QuestionWithOptions>): List<Question> {
        return questionsWithOptions.mapIndexed { index, questionWithOptions ->  
            mapToDomain(questionWithOptions).copy(index = index)
        }
    }
    
    // You might need additional mapping methods depending on your use cases
}
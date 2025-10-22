package com.example.upscmate.domain.mapper.practice

import com.example.upscmate.data.database.entity.practice.MockTestAttemptEntity
import com.example.upscmate.data.database.entity.practice.MockTestEntity
import com.example.upscmate.data.database.entity.practice.MockTestQuestionEntity
import com.example.upscmate.domain.model.mocktest.MockTest
import com.example.upscmate.domain.model.mocktest.MockTestQuestion
import javax.inject.Inject

/**
* Mapper for converting between MockTest domain models and database entities
* 
* This consolidated mapper handles both the domain and data layer mapping needs
*/
class MockTestMapper @Inject constructor() {

   fun mapToEntity(domain: MockTest): MockTestEntity = domain.entity

   fun toDomain(
       entity: MockTestEntity,
       questions: List<MockTestQuestionEntity> = emptyList(),
       attempts: List<MockTestAttemptEntity> = emptyList()
   ): MockTest {
       val domainQuestions = questions.map { questionEntity ->
           toQuestion(questionEntity, attempts.find { it.questionId == questionEntity.id })
       }
       return MockTest(
           entity = entity,
           questions = domainQuestions
       )
   }

    fun toQuestionEntity(domain: MockTestQuestion): MockTestQuestionEntity = domain.entity

    fun toQuestion(entity: MockTestQuestionEntity, attempt: MockTestAttemptEntity? = null): MockTestQuestion =
        MockTestQuestion(
            entity = entity,
            selectedOptionIndex = attempt?.selectedOptionIndex,
            isMarkedForReview = attempt?.isMarkedForReview ?: false,
            isAttempted = attempt != null,
            timeTaken = attempt?.timeTaken,
            isCorrect = attempt?.isCorrect
        )
}
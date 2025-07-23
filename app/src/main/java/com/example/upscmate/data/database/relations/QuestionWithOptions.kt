package com.example.upscmate.data.database.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.upscmate.data.database.entity.practice.QuestionEntity
import com.example.upscmate.data.database.entity.practice.QuestionOptionEntity

data class QuestionWithOptions(
    @Embedded val question: QuestionEntity,
    @Relation(
        parentColumn = "questionId",
        entityColumn = "questionId"
    )
    val options: List<QuestionOptionEntity>
)
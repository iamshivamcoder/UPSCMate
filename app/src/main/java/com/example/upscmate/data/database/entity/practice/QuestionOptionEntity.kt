package com.example.upscmate.data.database.entity.practice

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "question_options",
    foreignKeys = [
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["questionId"],
            childColumns = ["questionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("questionId")]
)
data class QuestionOptionEntity(
    @PrimaryKey(autoGenerate = true)
    val optionId: Long = 0,
    val questionId: Long,
    val optionText: String,
    val isCorrect: Boolean,
    val orderIndex: Int  // For maintaining option order
)
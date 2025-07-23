package com.example.upscmate.data.database.entity.practice

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(
    tableName = "question_attempts",
    foreignKeys = [
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["questionId"],  
            childColumns = ["question_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("question_id")]
)
data class AttemptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "question_id")
    val questionId: Long,
    
    @ColumnInfo(name = "selected_option")
    val selectedOption: String,
    
    @ColumnInfo(name = "time_spent")
    val timeSpent: Long,
    
    @ColumnInfo(name = "timestamp")
    val timestamp: Long
)
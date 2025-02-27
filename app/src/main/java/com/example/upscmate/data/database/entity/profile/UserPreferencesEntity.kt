package com.example.upscmate.data.database.entity.profile

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(
    tableName = "user_preferences",
    foreignKeys = [
        ForeignKey(
            entity = UserProfileEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("userId"),
        Index(value = ["category", "prefKey"])
    ]
)
data class UserPreferencesEntity(
    @PrimaryKey(autoGenerate = true)
    val prefId: Long = 0,
    val userId: String,
    val category: String,
    
    @ColumnInfo(name = "prefKey")
    val key: String,
    val value: String,
    val updatedAt: Long = System.currentTimeMillis()
)
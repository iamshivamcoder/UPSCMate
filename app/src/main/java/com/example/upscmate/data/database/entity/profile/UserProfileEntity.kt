package com.example.upscmate.data.database.entity.profile

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_profiles",
    indices = [Index("email", unique = true)]
)
data class UserProfileEntity(
    @PrimaryKey
    val userId: String,  // Firebase UID or custom ID
    val name: String,
    val email: String,
    val photoUrl: String?,
    val joinDate: Long = System.currentTimeMillis(),
    val lastActive: Long = System.currentTimeMillis()
)
package com.example.upscmate.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey
    val id: Int = 1,  
    val name: String = "",
    val email: String = "",
    // Add other fields as needed
)
package com.example.upscmate.data.database.entity.profile

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_mapping",
    indices = [Index(value = ["firebase_user_id"], unique = true)]
)
data class UserMapping(
    @PrimaryKey(autoGenerate = true)
    @JvmField
    val localUserId: Long = 0,
    @JvmField
    val firebaseUserId: String
)

package com.example.upscmate.data.database.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.data.database.entity.profile.UserPreferencesEntity

data class UserWithPreferences(
    @Embedded val profile: UserProfileEntity,
    @Relation(
        parentColumn = "userId",
        entityColumn = "userId"
    )
    val preferences: List<UserPreferencesEntity>
)
package com.example.upscmate.data.database.entity.profile

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "user_profiles",
    indices = [
        Index("email", unique = true)
    ]
)
data class UserProfileEntity(
    @PrimaryKey @ColumnInfo(name = "user_id") val userId: String,
    @ColumnInfo(name = "email") val email: String?,
    @ColumnInfo(name = "display_name") val displayName: String?,
    @ColumnInfo(name = "photo_url") val photoUrl: String?,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "last_login") val lastLogin: Long? = null,
    @ColumnInfo(name = "bio") val bio: String? = null,
    @ColumnInfo(name = "phone_number") val phoneNumber: String? = null
)

@Entity(tableName = "user_preferences")
data class UserPreferencesEntity(
    @PrimaryKey @ColumnInfo(name = "user_id") val userId: String,
    @ColumnInfo(name = "theme") val theme: String = "system",
    @ColumnInfo(name = "language") val language: String = "en",
    @ColumnInfo(name = "notifications_enabled") val notificationsEnabled: Boolean = true,
    @ColumnInfo(name = "last_sync_timestamp") val lastSyncTimestamp: Long? = null,
    @ColumnInfo(name = "study_goal_hours_per_day") val studyGoalHoursPerDay: Float? = null,
    @ColumnInfo(name = "preferred_subjects") val preferredSubjects: List<String>? = null,
    @ColumnInfo(name = "font_size") val fontSize: String = "medium"
)

data class UserWithPreferences(
    @Embedded val profile: UserProfileEntity,
    @Relation(
        parentColumn = "user_id",
        entityColumn = "user_id"
    )
    val preferences: UserPreferencesEntity?
)

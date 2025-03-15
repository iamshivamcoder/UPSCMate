package com.example.upscmate.domain.mapper

import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.domain.model.profile.UserProfile
import com.google.firebase.auth.FirebaseUser
import javax.inject.Inject

/**
 * Mapper class to convert between domain, entity, and Firebase models for user profiles.
 */
class UserProfileMapper @Inject constructor() {

    /**
     * Maps a domain model to a database entity model
     */
    fun mapToEntity(domainModel: UserProfile): UserProfileEntity {
        return UserProfileEntity(
            userId = domainModel.userId,
            name = domainModel.name,
            email = domainModel.email,
            photoUrl = domainModel.photoUrl,
            joinDate = domainModel.joinDate,
            lastActive = domainModel.lastActive
        )
    }
    
    /**
     * Maps a database entity model to a domain model
     */
    fun mapToDomain(entityModel: UserProfileEntity): UserProfile {
        return UserProfile(
            userId = entityModel.userId,
            name = entityModel.name,
            email = entityModel.email,
            photoUrl = entityModel.photoUrl,
            joinDate = entityModel.joinDate,
            lastActive = entityModel.lastActive
        )
    }
    
    /**
     * Maps a FirebaseUser to a domain UserProfile model
     * Used when authenticating with Firebase
     */
    fun mapFromFirebaseUser(firebaseUser: FirebaseUser, name: String? = null): UserProfile {
        return UserProfile(
            userId = firebaseUser.uid,
            name = name ?: firebaseUser.displayName ?: "User",
            email = firebaseUser.email ?: "",
            photoUrl = firebaseUser.photoUrl?.toString(),
            joinDate = System.currentTimeMillis(),
            lastActive = System.currentTimeMillis()
        )
    }
}
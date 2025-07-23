package com.example.upscmate.domain.repository

import com.example.upscmate.domain.model.study.Badge
import com.example.upscmate.domain.model.study.StudyStreak
import com.example.upscmate.domain.util.Result
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for accessing and managing study streaks and badges
 */
interface StudyStreakRepository {
    /**
     * Get the current study streak
     */
    suspend fun getStudyStreak(): Result<StudyStreak>
    
    /**
     * Get the study streak as a Flow
     */
    fun getStudyStreakFlow(): Flow<StudyStreak>
    
    /**
     * Update the study streak when a study session is completed
     */
    suspend fun recordStudyActivity(): Result<StudyStreak>
    
    /**
     * Check and grant any eligible badges
     */
    suspend fun checkAndGrantBadges(): Result<List<Badge>>
    
    /**
     * Mark a badge as viewed (no longer new)
     */
    suspend fun markBadgeAsViewed(badgeId: String): Result<Unit>
    
    /**
     * Get all badges earned by the user
     */
    suspend fun getAllBadges(): Result<List<Badge>>
    
    /**
     * Get all new badges that the user hasn't seen yet
     */
    suspend fun getNewBadges(): Result<List<Badge>>
}
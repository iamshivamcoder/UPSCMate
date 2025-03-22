package com.example.upscmate.domain.model.study

import kotlinx.serialization.Serializable

/**
 * Model representing a user's study streak and achievement badges
 */
@Serializable
data class StudyStreak(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastStudyDate: Long = 0,
    val studyDates: List<Long> = emptyList(),
    val badges: List<Badge> = emptyList()
)

/**
 * Different types of badges that can be earned
 */
@Serializable
enum class BadgeType {
    BRONZE_STREAK, // 3-day streak
    SILVER_STREAK, // 7-day streak
    GOLD_STREAK,   // 14-day streak
    PLATINUM_STREAK, // 30-day streak
    
    BRONZE_CARDS, // Reviewed 50 cards
    SILVER_CARDS, // Reviewed 200 cards
    GOLD_CARDS,   // Reviewed 500 cards
    
    BRONZE_ACCURACY, // 70% correct answers
    SILVER_ACCURACY, // 85% correct answers
    GOLD_ACCURACY    // 95% correct answers
}

/**
 * Achievement badge earned by the user
 */
@Serializable
data class Badge(
    val id: String,
    val type: BadgeType,
    val name: String,
    val description: String,
    val earnedDate: Long = System.currentTimeMillis(),
    val isNew: Boolean = true
) {
    companion object {
        fun createStreak(days: Int): Badge {
            return when {
                days >= 30 -> Badge(
                    id = "platinum_streak",
                    type = BadgeType.PLATINUM_STREAK,
                    name = "Platinum Streak",
                    description = "Studied for 30 consecutive days!"
                )
                days >= 14 -> Badge(
                    id = "gold_streak",
                    type = BadgeType.GOLD_STREAK,
                    name = "Gold Streak",
                    description = "Studied for 14 consecutive days!"
                )
                days >= 7 -> Badge(
                    id = "silver_streak",
                    type = BadgeType.SILVER_STREAK,
                    name = "Silver Streak",
                    description = "Studied for 7 consecutive days!"
                )
                days >= 3 -> Badge(
                    id = "bronze_streak",
                    type = BadgeType.BRONZE_STREAK,
                    name = "Bronze Streak",
                    description = "Studied for 3 consecutive days!"
                )
                else -> throw IllegalArgumentException("Invalid streak days: $days")
            }
        }

        fun createCardReview(count: Int): Badge {
            return when {
                count >= 500 -> Badge(
                    id = "gold_cards",
                    type = BadgeType.GOLD_CARDS,
                    name = "Flashcard Master",
                    description = "Reviewed 500 flashcards!"
                )
                count >= 200 -> Badge(
                    id = "silver_cards",
                    type = BadgeType.SILVER_CARDS,
                    name = "Flashcard Expert",
                    description = "Reviewed 200 flashcards!"
                )
                count >= 50 -> Badge(
                    id = "bronze_cards",
                    type = BadgeType.BRONZE_CARDS,
                    name = "Flashcard Enthusiast",
                    description = "Reviewed 50 flashcards!"
                )
                else -> throw IllegalArgumentException("Invalid card count: $count")
            }
        }
    }
}
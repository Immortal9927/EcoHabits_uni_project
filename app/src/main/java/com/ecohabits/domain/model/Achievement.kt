package com.ecohabits.domain.model

enum class Achievement {
    FIRST_CHALLENGE,
    HUNDRED_POINTS,
    WEEK_STREAK,
    TEN_CHALLENGES;

    fun isUnlocked(stats: UserStats): Boolean = when (this) {
        FIRST_CHALLENGE -> stats.completedChallenges >= 1
        HUNDRED_POINTS -> stats.totalPoints >= 100
        WEEK_STREAK -> stats.longestStreak >= 7
        TEN_CHALLENGES -> stats.completedChallenges >= 10
    }
}

data class AchievementState(
    val achievement: Achievement,
    val unlocked: Boolean
)

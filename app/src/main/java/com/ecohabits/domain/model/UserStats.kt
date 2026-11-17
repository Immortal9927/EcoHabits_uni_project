package com.ecohabits.domain.model

data class UserStats(
    val totalPoints: Int = 0,
    val completedChallenges: Int = 0,
    val activeChallenges: Int = 0,
    val availableChallenges: Int = 0,
    val totalCo2Kg: Double = 0.0,
    val activeDays: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val completionPercent: Int = 0
) {
    val totalChallenges: Int
        get() = completedChallenges + activeChallenges + availableChallenges
}

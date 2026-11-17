package com.ecohabits.domain

import com.ecohabits.domain.model.Achievement
import com.ecohabits.domain.model.AchievementState
import com.ecohabits.domain.model.Category
import com.ecohabits.domain.model.CategoryStats
import com.ecohabits.domain.model.Challenge
import com.ecohabits.domain.model.ChallengeProgress
import com.ecohabits.domain.model.ChallengeStatus
import com.ecohabits.domain.model.UserStats
import java.time.LocalDate

/**
 * Pure functions that turn challenge data into the numbers shown in Home and
 * Statistics. Keeping this out of the ViewModels makes the maths easy to test.
 */
object StatsCalculator {

    fun userStats(
        challenges: List<Challenge>,
        progresses: List<ChallengeProgress>,
        today: LocalDate
    ): UserStats {
        val completed = challenges.count { it.status == ChallengeStatus.COMPLETED }
        val active = challenges.count { it.status == ChallengeStatus.ACTIVE }
        val available = challenges.count { it.status == ChallengeStatus.AVAILABLE }

        val points = challenges
            .filter { it.status == ChallengeStatus.COMPLETED }
            .sumOf { it.points }

        val allCompletedDates = progresses
            .flatMap { it.completedDates }
            .toSet()

        return UserStats(
            totalPoints = points,
            completedChallenges = completed,
            activeChallenges = active,
            availableChallenges = available,
            totalCo2Kg = progresses.sumOf { it.co2SavedKg },
            activeDays = allCompletedDates.size,
            currentStreak = StreakCalculator.currentStreak(allCompletedDates, today),
            longestStreak = StreakCalculator.longestStreak(allCompletedDates),
            completionPercent = if (challenges.isEmpty()) 0 else completed * 100 / challenges.size
        )
    }

    fun categoryStats(
        challenges: List<Challenge>,
        progresses: List<ChallengeProgress>
    ): List<CategoryStats> = Category.entries.map { category ->
        val inCategory = challenges.filter { it.category == category }
        CategoryStats(
            category = category,
            total = inCategory.size,
            completed = inCategory.count { it.status == ChallengeStatus.COMPLETED },
            active = inCategory.count { it.status == ChallengeStatus.ACTIVE },
            co2Kg = progresses
                .filter { it.challenge.category == category }
                .sumOf { it.co2SavedKg }
        )
    }

    fun achievements(stats: UserStats): List<AchievementState> =
        Achievement.entries.map { AchievementState(it, it.isUnlocked(stats)) }
}

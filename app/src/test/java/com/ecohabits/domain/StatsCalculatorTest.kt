package com.ecohabits.domain

import com.ecohabits.domain.model.Achievement
import com.ecohabits.domain.model.Category
import com.ecohabits.domain.model.Challenge
import com.ecohabits.domain.model.ChallengeProgress
import com.ecohabits.domain.model.ChallengeStatus
import com.ecohabits.domain.model.UserStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class StatsCalculatorTest {

    private val today = LocalDate.of(2026, 11, 13)
    private val start = LocalDate.of(2026, 11, 10)

    private val completed = challenge(
        id = 1,
        points = 20,
        category = Category.MOBILITY,
        status = ChallengeStatus.COMPLETED,
        duration = 3
    )
    private val active = challenge(
        id = 2,
        points = 30,
        category = Category.NUTRITION,
        status = ChallengeStatus.ACTIVE,
        duration = 7
    )
    private val available = challenge(
        id = 3,
        points = 40,
        category = Category.ENERGY,
        status = ChallengeStatus.AVAILABLE,
        startedOn = null
    )

    @Test
    fun `derives points completed counts and completion percentage`() {
        val stats = StatsCalculator.userStats(
            challenges = listOf(completed, active, available),
            progresses = listOf(
                progressFor(completed, (0L..2L).map { start.plusDays(it) }),
                progressFor(active, listOf(start, start.plusDays(1)))
            ),
            today = today
        )

        assertEquals(20, stats.totalPoints)
        assertEquals(1, stats.completedChallenges)
        assertEquals(1, stats.activeChallenges)
        assertEquals(1, stats.availableChallenges)
        assertEquals(3, stats.totalChallenges)
        assertEquals(100 / 3, stats.completionPercent)
        assertEquals(3, stats.activeDays)
        assertEquals(3, stats.currentStreak)
    }

    @Test
    fun `co2 is based on completed days for every started challenge`() {
        val stats = StatsCalculator.userStats(
            challenges = listOf(completed, active, available),
            progresses = listOf(
                progressFor(completed, (0L..2L).map { start.plusDays(it) }),
                progressFor(active, listOf(start, start.plusDays(1)))
            ),
            today = today
        )

        val expected = Category.MOBILITY.co2KgPerDay * 3 + Category.NUTRITION.co2KgPerDay * 2
        assertEquals(expected, stats.totalCo2Kg, 0.0001)
    }

    @Test
    fun `category statistics are grouped and sorted by enum order`() {
        val categories = StatsCalculator.categoryStats(
            challenges = listOf(completed, active, available),
            progresses = listOf(progressFor(completed, listOf(start)))
        )

        assertEquals(Category.entries, categories.map { it.category })

        val mobility = categories.first { it.category == Category.MOBILITY }
        assertEquals(1, mobility.total)
        assertEquals(1, mobility.completed)
        assertEquals(100, mobility.completionPercent)

        val energy = categories.first { it.category == Category.ENERGY }
        assertEquals(1, energy.total)
        assertEquals(1, energy.available)
    }

    @Test
    fun `achievements unlock at their thresholds`() {
        val stats = UserStats(
            totalPoints = 120,
            completedChallenges = 10,
            longestStreak = 7
        )
        val achievements = StatsCalculator.achievements(stats).associateBy { it.achievement }

        assertTrue(achievements.getValue(Achievement.FIRST_CHALLENGE).unlocked)
        assertTrue(achievements.getValue(Achievement.HUNDRED_POINTS).unlocked)
        assertTrue(achievements.getValue(Achievement.WEEK_STREAK).unlocked)
        assertTrue(achievements.getValue(Achievement.TEN_CHALLENGES).unlocked)
    }

    @Test
    fun `achievements stay locked below their thresholds`() {
        val stats = UserStats(totalPoints = 99, completedChallenges = 2, longestStreak = 6)
        val achievements = StatsCalculator.achievements(stats).associateBy { it.achievement }

        assertTrue(achievements.getValue(Achievement.FIRST_CHALLENGE).unlocked)
        assertFalse(achievements.getValue(Achievement.HUNDRED_POINTS).unlocked)
        assertFalse(achievements.getValue(Achievement.WEEK_STREAK).unlocked)
        assertFalse(achievements.getValue(Achievement.TEN_CHALLENGES).unlocked)
    }

    @Test
    fun `potential impact scales with duration and is clamped`() {
        val challenge = challenge(id = 9, points = 10, category = Category.NUTRITION)

        assertEquals(Category.NUTRITION.co2KgPerDay * 3, challenge.potentialCo2Kg(3), 0.0001)
        assertEquals(
            Category.NUTRITION.co2KgPerDay * 7,
            challenge.co2SavedKg(100),
            0.0001
        )
    }

    private fun progressFor(
        challenge: Challenge,
        dates: List<LocalDate>
    ): ChallengeProgress = ChallengeProgress(
        challenge = challenge,
        completedDates = dates.toSet(),
        today = today
    )

    private fun challenge(
        id: Long,
        points: Int,
        category: Category,
        status: ChallengeStatus = ChallengeStatus.ACTIVE,
        duration: Int = 7,
        startedOn: LocalDate? = start
    ): Challenge = Challenge(
        id = id,
        title = "Challenge $id",
        description = "Test",
        category = category,
        points = points,
        durationDays = duration,
        status = status,
        startedAt = startedOn
            ?.atStartOfDay(ZoneId.systemDefault())
            ?.toInstant()
            ?.toEpochMilli()
    )
}

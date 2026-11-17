package com.ecohabits.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StreakCalculatorTest {

    private val today = LocalDate.of(2026, 11, 13)

    @Test
    fun `empty history has no streak`() {
        assertEquals(0, StreakCalculator.currentStreak(emptySet(), today))
        assertEquals(0, StreakCalculator.longestStreak(emptySet()))
    }

    @Test
    fun `streak counts consecutive days ending today`() {
        val dates = setOf(
            today,
            today.minusDays(1),
            today.minusDays(2)
        )

        assertEquals(3, StreakCalculator.currentStreak(dates, today))
    }

    @Test
    fun `streak survives a morning without a check-in`() {
        val dates = setOf(
            today.minusDays(1),
            today.minusDays(2)
        )

        assertEquals(2, StreakCalculator.currentStreak(dates, today))
    }

    @Test
    fun `streak stops at the first gap`() {
        val dates = setOf(
            today,
            today.minusDays(1),
            today.minusDays(3),
            today.minusDays(4)
        )

        assertEquals(2, StreakCalculator.currentStreak(dates, today))
    }

    @Test
    fun `old history does not count as current streak`() {
        val dates = setOf(today.minusDays(5), today.minusDays(6))

        assertEquals(0, StreakCalculator.currentStreak(dates, today))
    }

    @Test
    fun `longest streak is found across the whole history`() {
        val dates = setOf(
            today.minusDays(20),
            today.minusDays(19),
            today.minusDays(18),
            today.minusDays(17),
            today.minusDays(2),
            today.minusDays(1)
        )

        assertEquals(4, StreakCalculator.longestStreak(dates))
    }
}

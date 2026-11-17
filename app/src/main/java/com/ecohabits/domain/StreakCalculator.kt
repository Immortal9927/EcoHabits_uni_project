package com.ecohabits.domain

import java.time.LocalDate

object StreakCalculator {

    /**
     * Consecutive days with at least one completed habit. The streak is allowed
     * to end yesterday, so opening the app in the morning does not reset it.
     */
    fun currentStreak(completedDates: Set<LocalDate>, today: LocalDate): Int {
        val start = when {
            today in completedDates -> today
            today.minusDays(1) in completedDates -> today.minusDays(1)
            else -> return 0
        }

        var streak = 0
        var cursor = start
        while (cursor in completedDates) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun longestStreak(completedDates: Set<LocalDate>): Int {
        if (completedDates.isEmpty()) return 0

        var longest = 1
        var current = 1
        val sorted = completedDates.sorted()

        for (index in 1 until sorted.size) {
            current = if (sorted[index] == sorted[index - 1].plusDays(1)) current + 1 else 1
            if (current > longest) longest = current
        }
        return longest
    }
}

package com.ecohabits.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * A started challenge together with the days the user has ticked off.
 *
 * Only completed days are stored in the database. Missed days are derived:
 * a day in the past inside the challenge window without a tick is missed. This
 * keeps the persistence layer small and means no background job has to sweep
 * forgotten days.
 */
data class ChallengeProgress(
    val challenge: Challenge,
    val completedDates: Set<LocalDate>,
    val today: LocalDate
) {
    init {
        require(challenge.startedAt != null) {
            "ChallengeProgress requires a started challenge"
        }
    }

    val startDate: LocalDate = requireNotNull(challenge.startDate)
    val endDate: LocalDate = startDate.plusDays((challenge.durationDays - 1).toLong())
    val dateRange: ClosedRange<LocalDate> = startDate..endDate

    /** LocalDate ranges are not iterable, so materialise the window once. */
    private val challengeDates: List<LocalDate> = List(challenge.durationDays.coerceAtLeast(0)) {
        startDate.plusDays(it.toLong())
    }

    val completedDays: Int = challengeDates.count { it in completedDates }
    val missedDays: Int = challengeDates.count { it < today && it !in completedDates }
    val openDays: Int = challengeDates.count { it >= today && it !in completedDates }

    val progressFraction: Float =
        if (challenge.durationDays <= 0) 0f
        else (completedDays.toFloat() / challenge.durationDays).coerceIn(0f, 1f)

    val progressPercent: Int = (progressFraction * 100).roundToInt()

    val co2SavedKg: Double = challenge.co2SavedKg(completedDays)

    val currentDay: Int = ChronoUnit.DAYS
        .between(startDate, today.coerceAtMost(endDate))
        .plus(1)
        .toInt()
        .coerceIn(1, challenge.durationDays)

    val daysRemaining: Int = max(0, challenge.durationDays - currentDay)

    val isFinished: Boolean = completedDays >= challenge.durationDays

    fun stateOn(date: LocalDate): DayState = when {
        date !in dateRange -> DayState.NOT_IN_CHALLENGE
        date in completedDates -> DayState.COMPLETED
        date < today -> DayState.MISSED
        else -> DayState.OPEN
    }

    /** Days in the future and days outside the challenge window cannot be edited. */
    fun canToggle(date: LocalDate): Boolean =
        challenge.isActive && date in dateRange && !date.isAfter(today)
}

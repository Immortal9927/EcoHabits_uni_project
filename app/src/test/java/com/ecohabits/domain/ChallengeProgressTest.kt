package com.ecohabits.domain

import com.ecohabits.domain.model.Category
import com.ecohabits.domain.model.Challenge
import com.ecohabits.domain.model.ChallengeProgress
import com.ecohabits.domain.model.ChallengeStatus
import com.ecohabits.domain.model.DayState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class ChallengeProgressTest {

    private val today = LocalDate.of(2026, 11, 13)
    private val start = LocalDate.of(2026, 11, 10)

    @Test
    fun `counts completed missed and open days`() {
        val progress = progress(
            completed = setOf(
                start,
                start.plusDays(1),
                today
            )
        )

        assertEquals(3, progress.completedDays)
        assertEquals(1, progress.missedDays) // 12 Nov
        assertEquals(3, progress.openDays) // 14, 15, 16 Nov
        assertEquals(4, progress.currentDay)
        assertEquals(3f / 7f, progress.progressFraction, 0.0001f)
    }

    @Test
    fun `maps dates to day states`() {
        val progress = progress(completed = setOf(start))

        assertEquals(DayState.COMPLETED, progress.stateOn(start))
        assertEquals(DayState.MISSED, progress.stateOn(start.plusDays(1)))
        assertEquals(DayState.OPEN, progress.stateOn(today))
        assertEquals(DayState.OPEN, progress.stateOn(start.plusDays(6)))
        assertEquals(DayState.NOT_IN_CHALLENGE, progress.stateOn(start.minusDays(1)))
        assertEquals(DayState.NOT_IN_CHALLENGE, progress.stateOn(start.plusDays(7)))
    }

    @Test
    fun `only past and today can be toggled while active`() {
        val progress = progress(completed = emptySet())

        assertTrue(progress.canToggle(start))
        assertTrue(progress.canToggle(today))
        assertFalse(progress.canToggle(today.plusDays(1)))
        assertFalse(progress.canToggle(start.minusDays(1)))
    }

    @Test
    fun `completed challenge is read only`() {
        val progress = ChallengeProgress(
            challenge = challenge(status = ChallengeStatus.COMPLETED),
            completedDates = emptySet(),
            today = today
        )

        assertFalse(progress.canToggle(today))
    }

    @Test
    fun `co2 is derived from completed days`() {
        val progress = progress(completed = setOf(start, start.plusDays(1)))

        assertEquals(Category.MOBILITY.co2KgPerDay * 2, progress.co2SavedKg, 0.0001)
    }

    @Test
    fun `challenge is finished when every day is checked`() {
        val allDays = (0L until 7L).map { start.plusDays(it) }.toSet()
        val progress = progress(completed = allDays)

        assertTrue(progress.isFinished)
        assertEquals(100, progress.progressPercent)
        assertEquals(0, progress.openDays)
    }

    @Test
    fun `current day is clamped after the challenge ended`() {
        val progress = ChallengeProgress(
            challenge = challenge(),
            completedDates = emptySet(),
            today = start.plusDays(30)
        )

        assertEquals(7, progress.currentDay)
        assertEquals(0, progress.daysRemaining)
    }

    private fun progress(completed: Set<LocalDate>): ChallengeProgress = ChallengeProgress(
        challenge = challenge(),
        completedDates = completed,
        today = today
    )

    private fun challenge(status: ChallengeStatus = ChallengeStatus.ACTIVE): Challenge = Challenge(
        id = 1,
        title = "Walk",
        description = "Test",
        category = Category.MOBILITY,
        points = 20,
        durationDays = 7,
        status = status,
        startedAt = start.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    )
}

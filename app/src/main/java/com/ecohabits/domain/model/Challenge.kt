package com.ecohabits.domain.model

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class Challenge(
    val id: Long = 0,
    val title: String,
    val description: String,
    val category: Category,
    val points: Int,
    val durationDays: Int,
    val status: ChallengeStatus = ChallengeStatus.AVAILABLE,
    val isVisibleOnHome: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val startedAt: Long? = null,
    val completedAt: Long? = null
) {
    val isAvailable: Boolean get() = status == ChallengeStatus.AVAILABLE
    val isActive: Boolean get() = status == ChallengeStatus.ACTIVE
    val isCompleted: Boolean get() = status == ChallengeStatus.COMPLETED

    val startDate: LocalDate?
        get() = startedAt?.let {
            Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
        }

    val co2KgPerDay: Double get() = category.co2KgPerDay

    fun potentialCo2Kg(days: Int = durationDays): Double =
        category.co2KgPerDay * days.coerceAtLeast(0)

    fun co2SavedKg(completedDays: Int): Double =
        category.co2KgPerDay * completedDays.coerceIn(0, durationDays)

    companion object {
        const val MIN_DURATION_DAYS = 3
        const val MAX_DURATION_DAYS = 30
        val DURATION_OPTIONS = listOf(3, 7, 14, 30)
    }
}

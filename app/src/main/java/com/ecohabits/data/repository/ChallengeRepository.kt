package com.ecohabits.data.repository

import androidx.room.withTransaction
import com.ecohabits.data.local.EcoHabitsDatabase
import com.ecohabits.data.local.dao.ChallengeDao
import com.ecohabits.data.local.dao.DayProgressDao
import com.ecohabits.data.local.entity.ChallengeEntity
import com.ecohabits.data.local.entity.DayProgressEntity
import com.ecohabits.data.seed.ChallengeSeeds
import com.ecohabits.domain.model.Category
import com.ecohabits.domain.model.Challenge
import com.ecohabits.domain.model.ChallengeProgress
import com.ecohabits.domain.model.ChallengeStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.LocalDate

/**
 * Single source of truth for challenges and their day-by-day progress.
 *
 * Multi-step writes run in a database transaction so a challenge can never be
 * left half-started or half-completed.
 */
class ChallengeRepository(
    private val database: EcoHabitsDatabase,
    private val challengeDao: ChallengeDao,
    private val dayProgressDao: DayProgressDao,
    private val clock: Clock = Clock.systemDefaultZone()
) {
    private val challengeEntities = challengeDao.observeAll()
    private val dayEntities = dayProgressDao.observeAll()

    val challenges: Flow<List<Challenge>> =
        challengeEntities.map { entities -> entities.map(ChallengeEntity::toDomain) }

    val progresses: Flow<List<ChallengeProgress>> =
        combine(challengeEntities, dayEntities) { entities, days ->
            val byChallenge = days.groupBy { it.challengeId }
            entities.mapNotNull { entity ->
                entity.toProgress(byChallenge[entity.id].orEmpty())
            }
        }

    val completedDates: Flow<Set<LocalDate>> =
        dayEntities.map { days -> days.map { LocalDate.ofEpochDay(it.epochDay) }.toSet() }

    fun observeChallenge(id: Long): Flow<Challenge?> =
        challengeDao.observeById(id).map { it?.toDomain() }

    fun observeProgress(id: Long): Flow<ChallengeProgress?> =
        combine(
            challengeDao.observeById(id),
            dayProgressDao.observeForChallenge(id)
        ) { entity, days ->
            entity?.toProgress(days.orEmpty())
        }

    suspend fun seedIfEmpty() {
        database.withTransaction {
            if (challengeDao.count() == 0) {
                val now = clock.millis()
                challengeDao.insertAll(
                    ChallengeSeeds.all.map { ChallengeEntity.fromSeed(it, now) }
                )
            }
        }
    }

    suspend fun addCustomChallenge(
        title: String,
        description: String,
        category: Category,
        points: Int
    ): Long = challengeDao.insert(
        ChallengeEntity(
            title = title.trim(),
            description = description.trim(),
            category = category,
            points = points,
            durationDays = 7,
            createdAt = clock.millis()
        )
    )

    suspend fun startChallenge(id: Long, days: Int) {
        require(days in Challenge.MIN_DURATION_DAYS..Challenge.MAX_DURATION_DAYS) {
            "Unsupported duration: $days"
        }
        database.withTransaction {
            dayProgressDao.deleteForChallenge(id)
            challengeDao.start(id, days, clock.millis())
        }
    }

    /**
     * Toggles a day and returns true when that tick completed the challenge.
     */
    suspend fun toggleDay(id: Long, date: LocalDate): Boolean = database.withTransaction {
        val challenge = challengeDao.getById(id)?.toDomain()
            ?: return@withTransaction false
        if (challenge.status != ChallengeStatus.ACTIVE) return@withTransaction false

        val start = challenge.startDate ?: return@withTransaction false
        val end = start.plusDays((challenge.durationDays - 1).toLong())
        val today = today()
        if (date < start || date > end || date.isAfter(today)) {
            return@withTransaction false
        }

        val epochDay = date.toEpochDay()
        val existing = dayProgressDao.getDay(id, epochDay)
        if (existing != null) {
            dayProgressDao.deleteDay(id, epochDay)
            return@withTransaction false
        }

        dayProgressDao.insert(
            DayProgressEntity(challengeId = id, epochDay = epochDay, completedAt = clock.millis())
        )
        val completed = dayProgressDao.countInRange(id, start.toEpochDay(), end.toEpochDay())
        if (completed >= challenge.durationDays) {
            challengeDao.complete(id, clock.millis())
            true
        } else {
            false
        }
    }

    suspend fun abandonChallenge(id: Long) {
        database.withTransaction {
            dayProgressDao.deleteForChallenge(id)
            challengeDao.reset(id)
        }
    }

    suspend fun resetAllProgress() {
        database.withTransaction {
            dayProgressDao.deleteAll()
            challengeDao.resetAll()
        }
    }

    suspend fun setVisibleOnHome(id: Long, visible: Boolean) {
        challengeDao.setVisibleOnHome(id, visible)
    }

    suspend fun restoreAllToHome() {
        challengeDao.restoreAllToHome()
    }

    private fun today(): LocalDate = LocalDate.now(clock)

    private fun ChallengeEntity.toProgress(days: List<DayProgressEntity>): ChallengeProgress? {
        val domain = toDomain()
        if (domain.status == ChallengeStatus.AVAILABLE || domain.startedAt == null) return null
        return ChallengeProgress(
            challenge = domain,
            completedDates = days.map { LocalDate.ofEpochDay(it.epochDay) }.toSet(),
            today = today()
        )
    }
}

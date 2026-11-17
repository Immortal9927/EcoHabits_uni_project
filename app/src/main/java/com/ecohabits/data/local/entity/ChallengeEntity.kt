package com.ecohabits.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ecohabits.data.seed.ChallengeSeed
import com.ecohabits.domain.model.Category
import com.ecohabits.domain.model.Challenge
import com.ecohabits.domain.model.ChallengeStatus

@Entity(tableName = "challenges")
data class ChallengeEntity(
    @PrimaryKey(autoGenerate = true)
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
    fun toDomain(): Challenge = Challenge(
        id = id,
        title = title,
        description = description,
        category = category,
        points = points,
        durationDays = durationDays,
        status = status,
        isVisibleOnHome = isVisibleOnHome,
        createdAt = createdAt,
        startedAt = startedAt,
        completedAt = completedAt
    )

    companion object {
        fun fromSeed(seed: ChallengeSeed, now: Long = System.currentTimeMillis()): ChallengeEntity =
            ChallengeEntity(
                title = seed.title,
                description = seed.description,
                category = seed.category,
                points = seed.points,
                durationDays = seed.durationDays,
                createdAt = now
            )
    }
}

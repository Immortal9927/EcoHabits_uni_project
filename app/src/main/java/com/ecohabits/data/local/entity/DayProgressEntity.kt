package com.ecohabits.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * One row per completed day. The primary key prevents duplicate ticks and the
 * foreign key removes the rows when a challenge is deleted.
 */
@Entity(
    tableName = "day_progress",
    primaryKeys = ["challengeId", "epochDay"],
    foreignKeys = [
        ForeignKey(
            entity = ChallengeEntity::class,
            parentColumns = ["id"],
            childColumns = ["challengeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("challengeId")]
)
data class DayProgressEntity(
    val challengeId: Long,
    val epochDay: Long,
    val completedAt: Long = System.currentTimeMillis()
)

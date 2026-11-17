package com.ecohabits.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.ecohabits.data.local.entity.ChallengeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChallengeDao {

    @Query("SELECT * FROM challenges ORDER BY category ASC, points ASC")
    fun observeAll(): Flow<List<ChallengeEntity>>

    @Query("SELECT * FROM challenges WHERE id = :id")
    fun observeById(id: Long): Flow<ChallengeEntity?>

    @Query("SELECT * FROM challenges WHERE id = :id")
    suspend fun getById(id: Long): ChallengeEntity?

    @Query("SELECT COUNT(*) FROM challenges")
    suspend fun count(): Int

    @Insert
    suspend fun insert(challenge: ChallengeEntity): Long

    @Insert
    suspend fun insertAll(challenges: List<ChallengeEntity>): List<Long>

    @Query(
        """
        UPDATE challenges
        SET status = 'ACTIVE', durationDays = :days, startedAt = :startedAt,
            completedAt = NULL, isVisibleOnHome = 1
        WHERE id = :id
        """
    )
    suspend fun start(id: Long, days: Int, startedAt: Long)

    @Query("UPDATE challenges SET status = 'COMPLETED', completedAt = :completedAt WHERE id = :id")
    suspend fun complete(id: Long, completedAt: Long)

    @Query(
        """
        UPDATE challenges
        SET status = 'AVAILABLE', startedAt = NULL, completedAt = NULL
        WHERE id = :id
        """
    )
    suspend fun reset(id: Long)

    @Query(
        """
        UPDATE challenges
        SET status = 'AVAILABLE', startedAt = NULL, completedAt = NULL
        """
    )
    suspend fun resetAll()

    @Query("UPDATE challenges SET isVisibleOnHome = :visible WHERE id = :id")
    suspend fun setVisibleOnHome(id: Long, visible: Boolean)

    @Query("UPDATE challenges SET isVisibleOnHome = 1")
    suspend fun restoreAllToHome()
}

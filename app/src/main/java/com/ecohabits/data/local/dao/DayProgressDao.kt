package com.ecohabits.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ecohabits.data.local.entity.DayProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DayProgressDao {

    @Query("SELECT * FROM day_progress")
    fun observeAll(): Flow<List<DayProgressEntity>>

    @Query("SELECT * FROM day_progress WHERE challengeId = :challengeId")
    fun observeForChallenge(challengeId: Long): Flow<List<DayProgressEntity>>

    @Query("SELECT * FROM day_progress WHERE challengeId = :challengeId AND epochDay = :epochDay")
    suspend fun getDay(challengeId: Long, epochDay: Long): DayProgressEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(day: DayProgressEntity)

    @Query("DELETE FROM day_progress WHERE challengeId = :challengeId AND epochDay = :epochDay")
    suspend fun deleteDay(challengeId: Long, epochDay: Long)

    @Query("DELETE FROM day_progress WHERE challengeId = :challengeId")
    suspend fun deleteForChallenge(challengeId: Long)

    @Query("DELETE FROM day_progress")
    suspend fun deleteAll()

    @Query(
        """
        SELECT COUNT(*) FROM day_progress
        WHERE challengeId = :challengeId AND epochDay BETWEEN :from AND :to
        """
    )
    suspend fun countInRange(challengeId: Long, from: Long, to: Long): Int
}

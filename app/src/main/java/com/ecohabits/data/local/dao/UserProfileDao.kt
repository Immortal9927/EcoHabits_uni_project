package com.ecohabits.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ecohabits.data.local.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observe(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun get(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity)

    @Query("UPDATE user_profile SET name = :name WHERE id = 1")
    suspend fun updateName(name: String)

    @Query(
        """
        UPDATE user_profile
        SET remindersEnabled = :enabled, reminderHour = :hour, reminderMinute = :minute
        WHERE id = 1
        """
    )
    suspend fun updateReminders(enabled: Boolean, hour: Int, minute: Int)

    @Query("UPDATE user_profile SET reminderHour = :hour, reminderMinute = :minute WHERE id = 1")
    suspend fun updateReminderTime(hour: Int, minute: Int)
}

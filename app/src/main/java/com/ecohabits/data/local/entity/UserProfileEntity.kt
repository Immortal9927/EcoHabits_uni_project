package com.ecohabits.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ecohabits.domain.model.UserProfile

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey
    val id: Int = SINGLE_USER_ID,
    val name: String = UserProfile.DEFAULT_NAME,
    val remindersEnabled: Boolean = false,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0
) {
    fun toDomain(): UserProfile = UserProfile(
        name = name,
        remindersEnabled = remindersEnabled,
        reminderHour = reminderHour,
        reminderMinute = reminderMinute
    )

    companion object {
        const val SINGLE_USER_ID = 1
    }
}

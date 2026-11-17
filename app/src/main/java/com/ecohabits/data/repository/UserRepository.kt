package com.ecohabits.data.repository

import com.ecohabits.data.local.dao.UserProfileDao
import com.ecohabits.data.local.entity.UserProfileEntity
import com.ecohabits.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserRepository(
    private val userProfileDao: UserProfileDao
) {
    val profile: Flow<UserProfile?> =
        userProfileDao.observe().map { it?.toDomain() }

    suspend fun ensureProfile() {
        if (userProfileDao.get() == null) {
            userProfileDao.upsert(UserProfileEntity())
        }
    }

    suspend fun getProfile(): UserProfile =
        userProfileDao.get()?.toDomain() ?: UserProfile()

    suspend fun updateName(name: String) {
        val current = userProfileDao.get() ?: UserProfileEntity()
        userProfileDao.upsert(current.copy(name = name.trim()))
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        val current = userProfileDao.get() ?: UserProfileEntity()
        userProfileDao.updateReminders(enabled, current.reminderHour, current.reminderMinute)
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        val current = userProfileDao.get() ?: UserProfileEntity()
        userProfileDao.updateReminderTime(hour, minute)
        userProfileDao.updateReminders(current.remindersEnabled, hour, minute)
    }
}

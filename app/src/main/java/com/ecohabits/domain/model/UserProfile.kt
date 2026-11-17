package com.ecohabits.domain.model

import java.time.LocalTime

data class UserProfile(
    val name: String = DEFAULT_NAME,
    val remindersEnabled: Boolean = false,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0
) {
    val reminderTime: LocalTime get() = LocalTime.of(reminderHour, reminderMinute)

    companion object {
        const val DEFAULT_NAME = "Alex"
        const val MAX_NAME_LENGTH = 30
    }
}

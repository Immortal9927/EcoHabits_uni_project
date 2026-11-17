package com.ecohabits.di

import android.content.Context
import com.ecohabits.data.local.EcoHabitsDatabase
import com.ecohabits.data.reminder.ReminderScheduler
import com.ecohabits.data.repository.ChallengeRepository
import com.ecohabits.data.repository.UserRepository

/**
 * Small manual dependency graph. The app is intentionally annotation-free:
 * every dependency is visible in one place, which keeps build times low and
 * makes the wiring easy to follow.
 */
class AppContainer(context: Context) {

    private val database = EcoHabitsDatabase.getInstance(context)

    val challengeRepository = ChallengeRepository(
        database = database,
        challengeDao = database.challengeDao(),
        dayProgressDao = database.dayProgressDao()
    )

    val userRepository = UserRepository(database.userProfileDao())

    val reminderScheduler = ReminderScheduler(context)
}

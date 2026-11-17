package com.ecohabits.data.reminder

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.ecohabits.domain.model.UserProfile
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/**
 * Schedules one unique periodic WorkManager job. WorkManager persists the job
 * across reboots, so no BOOT_COMPLETED receiver is required.
 */
class ReminderScheduler(private val context: Context) {

    fun schedule(hour: Int, minute: Int) {
        val now = LocalDateTime.now()
        var nextRun = now.toLocalDate().atTime(hour, minute)
        if (!nextRun.isAfter(now)) {
            nextRun = nextRun.plusDays(1)
        }
        val initialDelay = Duration.between(now, nextRun).toMillis().coerceAtLeast(1_000L)

        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .addTag(WORK_TAG)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
    }

    fun sync(profile: UserProfile?) {
        if (profile?.remindersEnabled == true) {
            schedule(profile.reminderHour, profile.reminderMinute)
        } else {
            cancel()
        }
    }

    companion object {
        const val UNIQUE_WORK_NAME = "daily_reminder"
        const val WORK_TAG = "reminder"
    }
}

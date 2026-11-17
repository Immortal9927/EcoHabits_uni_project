package com.ecohabits.data.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import com.ecohabits.R

object Notifications {
    const val CHANNEL_ID = "daily_reminder"
    const val NOTIFICATION_ID = 1001

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notification_channel_description)
        }

        context.getSystemService(NotificationManager::class.java)
            ?.createNotificationChannel(channel)
    }
}

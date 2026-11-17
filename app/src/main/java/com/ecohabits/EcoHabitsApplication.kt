package com.ecohabits

import android.app.Application
import com.ecohabits.data.reminder.Notifications
import com.ecohabits.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class EcoHabitsApplication : Application() {

    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        Notifications.createChannel(this)

        applicationScope.launch {
            container.userRepository.ensureProfile()
            container.challengeRepository.seedIfEmpty()
            container.reminderScheduler.sync(container.userRepository.getProfile())
        }
    }
}

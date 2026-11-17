package com.ecohabits.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecohabits.data.reminder.ReminderScheduler
import com.ecohabits.data.repository.ChallengeRepository
import com.ecohabits.data.repository.UserRepository
import com.ecohabits.domain.model.UserProfile
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ProfileMessage {
    NAME_SAVED,
    REMINDERS_ENABLED,
    REMINDERS_DISABLED,
    HIDDEN_RESTORED,
    PROGRESS_RESET
}

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val challengeRepository: ChallengeRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    val profile: StateFlow<UserProfile?> = userRepository.profile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    private val messageChannel = Channel<ProfileMessage>(Channel.BUFFERED)
    val messages = messageChannel.receiveAsFlow()

    fun saveName(name: String) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return

        viewModelScope.launch {
            userRepository.updateName(trimmed)
            messageChannel.send(ProfileMessage.NAME_SAVED)
        }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userRepository.setRemindersEnabled(enabled)
            val profile = userRepository.getProfile()
            reminderScheduler.sync(profile)
            messageChannel.send(
                if (enabled) ProfileMessage.REMINDERS_ENABLED else ProfileMessage.REMINDERS_DISABLED
            )
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            userRepository.setReminderTime(hour, minute)
            val profile = userRepository.getProfile()
            if (profile.remindersEnabled) {
                reminderScheduler.schedule(profile.reminderHour, profile.reminderMinute)
            }
        }
    }

    fun restoreHiddenChallenges() {
        viewModelScope.launch {
            challengeRepository.restoreAllToHome()
            messageChannel.send(ProfileMessage.HIDDEN_RESTORED)
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            challengeRepository.resetAllProgress()
            messageChannel.send(ProfileMessage.PROGRESS_RESET)
        }
    }
}

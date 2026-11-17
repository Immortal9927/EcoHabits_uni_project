package com.ecohabits.ui.screens.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecohabits.data.repository.ChallengeRepository
import com.ecohabits.domain.model.ChallengeProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class ProgressViewModel(
    private val challengeId: Long,
    private val challengeRepository: ChallengeRepository
) : ViewModel() {

    val progress: StateFlow<ChallengeProgress?> = challengeRepository
        .observeProgress(challengeId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    private val _justCompleted = MutableStateFlow(false)
    val justCompleted: StateFlow<Boolean> = _justCompleted.asStateFlow()

    fun toggleDay(date: LocalDate) {
        viewModelScope.launch {
            if (challengeRepository.toggleDay(challengeId, date)) {
                _justCompleted.value = true
            }
        }
    }

    fun consumeCompletion() {
        _justCompleted.value = false
    }

    fun abandon(onAbandoned: () -> Unit) {
        viewModelScope.launch {
            challengeRepository.abandonChallenge(challengeId)
            onAbandoned()
        }
    }
}

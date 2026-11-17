package com.ecohabits.ui.screens.challenge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecohabits.data.repository.ChallengeRepository
import com.ecohabits.domain.model.Challenge
import com.ecohabits.domain.model.ChallengeProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChallengeDetailUiState(
    val challenge: Challenge?,
    val progress: ChallengeProgress?
)

class ChallengeDetailViewModel(
    private val challengeId: Long,
    private val challengeRepository: ChallengeRepository
) : ViewModel() {

    val uiState: StateFlow<ChallengeDetailUiState?> = combine(
        challengeRepository.observeChallenge(challengeId),
        challengeRepository.observeProgress(challengeId)
    ) { challenge, progress ->
        ChallengeDetailUiState(challenge, progress)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    private val _startFailed = MutableStateFlow(false)
    val startFailed: StateFlow<Boolean> = _startFailed.asStateFlow()

    private val _starting = MutableStateFlow(false)
    val starting: StateFlow<Boolean> = _starting.asStateFlow()

    fun start(days: Int, onStarted: () -> Unit) {
        if (_starting.value) return

        viewModelScope.launch {
            _starting.value = true
            runCatching { challengeRepository.startChallenge(challengeId, days) }
                .onSuccess { onStarted() }
                .onFailure { _startFailed.value = true }
            _starting.value = false
        }
    }

    fun clearStartError() {
        _startFailed.value = false
    }
}

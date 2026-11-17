package com.ecohabits.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecohabits.data.repository.ChallengeRepository
import com.ecohabits.data.repository.UserRepository
import com.ecohabits.domain.StatsCalculator
import com.ecohabits.domain.model.ChallengeProgress
import com.ecohabits.domain.model.UserProfile
import com.ecohabits.domain.model.UserStats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HomeUiState(
    val userName: String,
    val stats: UserStats,
    val active: List<ChallengeProgress>,
    val completed: List<ChallengeProgress>,
    val hasHiddenChallenges: Boolean
)

class HomeViewModel(
    private val challengeRepository: ChallengeRepository,
    userRepository: UserRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState?> = combine(
        challengeRepository.challenges,
        challengeRepository.progresses,
        userRepository.profile
    ) { challenges, progresses, profile ->
        val stats = StatsCalculator.userStats(challenges, progresses, LocalDate.now())
        HomeUiState(
            userName = profile?.name ?: UserProfile.DEFAULT_NAME,
            stats = stats,
            active = progresses
                .filter { it.challenge.isActive && it.challenge.isVisibleOnHome }
                .sortedByDescending { it.challenge.startedAt },
            completed = progresses
                .filter { it.challenge.isCompleted && it.challenge.isVisibleOnHome }
                .sortedByDescending { it.challenge.completedAt },
            hasHiddenChallenges = challenges.any { !it.isVisibleOnHome && !it.isAvailable }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    fun hideFromHome(challengeId: Long) {
        viewModelScope.launch {
            challengeRepository.setVisibleOnHome(challengeId, visible = false)
        }
    }

    fun restoreToHome(challengeId: Long) {
        viewModelScope.launch {
            challengeRepository.setVisibleOnHome(challengeId, visible = true)
        }
    }
}

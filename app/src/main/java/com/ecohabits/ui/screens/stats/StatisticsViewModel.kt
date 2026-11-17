package com.ecohabits.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecohabits.data.repository.ChallengeRepository
import com.ecohabits.domain.StatsCalculator
import com.ecohabits.domain.model.AchievementState
import com.ecohabits.domain.model.CategoryStats
import com.ecohabits.domain.model.UserStats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class StatisticsUiState(
    val stats: UserStats,
    val categories: List<CategoryStats>,
    val achievements: List<AchievementState>
)

class StatisticsViewModel(
    challengeRepository: ChallengeRepository
) : ViewModel() {

    val uiState: StateFlow<StatisticsUiState?> = combine(
        challengeRepository.challenges,
        challengeRepository.progresses
    ) { challenges, progresses ->
        val stats = StatsCalculator.userStats(challenges, progresses, LocalDate.now())
        StatisticsUiState(
            stats = stats,
            categories = StatsCalculator.categoryStats(challenges, progresses),
            achievements = StatsCalculator.achievements(stats)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )
}

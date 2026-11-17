package com.ecohabits.ui.screens.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecohabits.data.repository.ChallengeRepository
import com.ecohabits.domain.model.Category
import com.ecohabits.domain.model.Challenge
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class CategoryOverview(
    val category: Category,
    val total: Int,
    val completed: Int,
    val active: Int,
    val available: Int
) {
    val completionPercent: Int get() = if (total == 0) 0 else completed * 100 / total
}

data class CatalogUiState(
    val categories: List<CategoryOverview>
)

class CatalogViewModel(
    challengeRepository: ChallengeRepository
) : ViewModel() {

    val uiState: StateFlow<CatalogUiState?> = challengeRepository.challenges
        .map { challenges ->
            CatalogUiState(
                categories = Category.entries.map { category ->
                    val inCategory = challenges.filter { it.category == category }
                    CategoryOverview(
                        category = category,
                        total = inCategory.size,
                        completed = inCategory.count { it.isCompleted },
                        active = inCategory.count { it.isActive },
                        available = inCategory.count { it.isAvailable }
                    )
                }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )
}

data class CategoryDetailUiState(
    val category: Category,
    val challenges: List<Challenge>,
    val total: Int,
    val completed: Int,
    val active: Int
)

class CategoryDetailViewModel(
    private val category: Category,
    challengeRepository: ChallengeRepository
) : ViewModel() {

    val uiState: StateFlow<CategoryDetailUiState?> = challengeRepository.challenges
        .map { challenges ->
            val inCategory = challenges.filter { it.category == category }
            CategoryDetailUiState(
                category = category,
                challenges = inCategory,
                total = inCategory.size,
                completed = inCategory.count { it.isCompleted },
                active = inCategory.count { it.isActive }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )
}

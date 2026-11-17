package com.ecohabits.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ecohabits.di.AppContainer
import com.ecohabits.domain.model.Category
import com.ecohabits.ui.screens.catalog.CatalogViewModel
import com.ecohabits.ui.screens.catalog.CategoryDetailViewModel
import com.ecohabits.ui.screens.challenge.ChallengeDetailViewModel
import com.ecohabits.ui.screens.custom.CustomChallengeViewModel
import com.ecohabits.ui.screens.home.HomeViewModel
import com.ecohabits.ui.screens.profile.ProfileViewModel
import com.ecohabits.ui.screens.progress.ProgressViewModel
import com.ecohabits.ui.screens.stats.StatisticsViewModel

@Composable
fun rememberHomeViewModel(container: AppContainer): HomeViewModel {
    val vmFactory = remember(container) {
        viewModelFactory {
            initializer {
                HomeViewModel(
                    challengeRepository = container.challengeRepository,
                    userRepository = container.userRepository
                )
            }
        }
    }
    return viewModel(factory = vmFactory)
}

@Composable
fun rememberCatalogViewModel(container: AppContainer): CatalogViewModel {
    val vmFactory = remember(container) {
        viewModelFactory {
            initializer { CatalogViewModel(container.challengeRepository) }
        }
    }
    return viewModel(factory = vmFactory)
}

@Composable
fun rememberCategoryDetailViewModel(
    container: AppContainer,
    category: Category
): CategoryDetailViewModel {
    val vmFactory = remember(container, category) {
        viewModelFactory {
            initializer {
                CategoryDetailViewModel(
                    category = category,
                    challengeRepository = container.challengeRepository
                )
            }
        }
    }
    return viewModel(key = "category-${category.name}", factory = vmFactory)
}

@Composable
fun rememberChallengeDetailViewModel(
    container: AppContainer,
    challengeId: Long
): ChallengeDetailViewModel {
    val vmFactory = remember(container, challengeId) {
        viewModelFactory {
            initializer {
                ChallengeDetailViewModel(
                    challengeId = challengeId,
                    challengeRepository = container.challengeRepository
                )
            }
        }
    }
    return viewModel(key = "challenge-$challengeId", factory = vmFactory)
}

@Composable
fun rememberProgressViewModel(
    container: AppContainer,
    challengeId: Long
): ProgressViewModel {
    val vmFactory = remember(container, challengeId) {
        viewModelFactory {
            initializer {
                ProgressViewModel(
                    challengeId = challengeId,
                    challengeRepository = container.challengeRepository
                )
            }
        }
    }
    return viewModel(key = "progress-$challengeId", factory = vmFactory)
}

@Composable
fun rememberStatisticsViewModel(container: AppContainer): StatisticsViewModel {
    val vmFactory = remember(container) {
        viewModelFactory {
            initializer { StatisticsViewModel(container.challengeRepository) }
        }
    }
    return viewModel(factory = vmFactory)
}

@Composable
fun rememberProfileViewModel(container: AppContainer): ProfileViewModel {
    val vmFactory = remember(container) {
        viewModelFactory {
            initializer {
                ProfileViewModel(
                    userRepository = container.userRepository,
                    challengeRepository = container.challengeRepository,
                    reminderScheduler = container.reminderScheduler
                )
            }
        }
    }
    return viewModel(factory = vmFactory)
}

@Composable
fun rememberCustomChallengeViewModel(container: AppContainer): CustomChallengeViewModel {
    val vmFactory = remember(container) {
        viewModelFactory {
            initializer { CustomChallengeViewModel(container.challengeRepository) }
        }
    }
    return viewModel(factory = vmFactory)
}

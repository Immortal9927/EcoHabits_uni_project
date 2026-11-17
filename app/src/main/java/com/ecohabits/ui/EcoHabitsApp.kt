package com.ecohabits.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ecohabits.di.AppContainer
import com.ecohabits.domain.model.Category
import com.ecohabits.ui.navigation.Routes
import com.ecohabits.ui.screens.catalog.CatalogScreen
import com.ecohabits.ui.screens.catalog.CategoryDetailScreen
import com.ecohabits.ui.screens.challenge.ChallengeDetailScreen
import com.ecohabits.ui.screens.custom.CreateChallengeScreen
import com.ecohabits.ui.screens.home.HomeScreen
import com.ecohabits.ui.screens.profile.ProfileScreen
import com.ecohabits.ui.screens.progress.ProgressScreen
import com.ecohabits.ui.screens.stats.StatisticsScreen

@Composable
fun EcoHabitsApp(
    container: AppContainer,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = rememberHomeViewModel(container),
                onOpenProgress = { navController.navigate(Routes.progress(it)) },
                onOpenChallenge = { navController.navigate(Routes.challenge(it)) },
                onDiscover = { navController.navigateTopLevel(Routes.DISCOVER) },
                onNavigate = navController::navigateTopLevel
            )
        }

        composable(Routes.DISCOVER) {
            CatalogScreen(
                viewModel = rememberCatalogViewModel(container),
                onOpenCategory = { navController.navigate(Routes.category(it)) },
                onCreateCustom = { navController.navigate(Routes.CUSTOM_CHALLENGE) },
                onNavigate = navController::navigateTopLevel
            )
        }

        composable(Routes.CUSTOM_CHALLENGE) {
            CreateChallengeScreen(
                viewModel = rememberCustomChallengeViewModel(container),
                onBack = { navController.popBackStack() },
                onCreated = { id ->
                    navController.navigate(Routes.challenge(id)) {
                        popUpTo(Routes.CUSTOM_CHALLENGE) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.STATS) {
            StatisticsScreen(
                viewModel = rememberStatisticsViewModel(container),
                onNavigate = navController::navigateTopLevel
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                viewModel = rememberProfileViewModel(container),
                onNavigate = navController::navigateTopLevel
            )
        }

        composable(
            route = Routes.CATEGORY_PATTERN,
            arguments = listOf(navArgument(Routes.CATEGORY_ARG) { type = NavType.StringType })
        ) { entry ->
            val category = entry.arguments
                ?.getString(Routes.CATEGORY_ARG)
                ?.let { name -> Category.entries.firstOrNull { it.name == name } }
                ?: Category.MOBILITY

            CategoryDetailScreen(
                viewModel = rememberCategoryDetailViewModel(container, category),
                onOpenChallenge = { navController.navigate(Routes.challenge(it)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.CHALLENGE_PATTERN,
            arguments = listOf(navArgument(Routes.CHALLENGE_ID_ARG) { type = NavType.LongType })
        ) { entry ->
            val challengeId = entry.arguments?.getLong(Routes.CHALLENGE_ID_ARG) ?: 0L

            ChallengeDetailScreen(
                viewModel = rememberChallengeDetailViewModel(container, challengeId),
                onBack = { navController.popBackStack() },
                onStarted = { navController.navigate(Routes.progress(challengeId)) },
                onOpenProgress = { navController.navigate(Routes.progress(challengeId)) }
            )
        }

        composable(
            route = Routes.PROGRESS_PATTERN,
            arguments = listOf(navArgument(Routes.CHALLENGE_ID_ARG) { type = NavType.LongType })
        ) { entry ->
            val challengeId = entry.arguments?.getLong(Routes.CHALLENGE_ID_ARG) ?: 0L

            ProgressScreen(
                viewModel = rememberProgressViewModel(container, challengeId),
                onBack = { navController.popBackStack() },
                onCompleted = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                },
                onAbandoned = { navController.popBackStack() }
            )
        }
    }
}

private fun NavHostController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

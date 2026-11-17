package com.ecohabits.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecohabits.R
import com.ecohabits.domain.model.UserStats
import com.ecohabits.ui.components.ActiveChallengeCard
import com.ecohabits.ui.components.CompletedChallengeCard
import com.ecohabits.ui.components.EcoBottomBar
import com.ecohabits.ui.components.EmptyStateCard
import com.ecohabits.ui.components.InfoBanner
import com.ecohabits.ui.components.LoadingScreen
import com.ecohabits.ui.components.SectionHeader
import com.ecohabits.ui.components.StatTile
import com.ecohabits.ui.navigation.Routes
import com.ecohabits.ui.util.asKg
import kotlinx.coroutines.launch
import java.time.LocalTime

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenProgress: (Long) -> Unit,
    onOpenChallenge: (Long) -> Unit,
    onDiscover: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val removedMessage = stringResource(R.string.home_removed)
    val undoLabel = stringResource(R.string.undo)

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            EcoBottomBar(currentRoute = Routes.HOME, onNavigate = onNavigate)
        }
    ) { padding ->
        val uiState = state
        if (uiState == null) {
            LoadingScreen(modifier = Modifier.padding(padding))
            return@Scaffold
        }

        HomeContent(
            state = uiState,
            modifier = Modifier.padding(padding),
            onOpenProgress = onOpenProgress,
            onOpenChallenge = onOpenChallenge,
            onDiscover = onDiscover,
            onHide = { id ->
                viewModel.hideFromHome(id)
                scope.launch {
                    val result = snackbarHostState.showSnackbar(
                        message = removedMessage,
                        actionLabel = undoLabel,
                        withDismissAction = true
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.restoreToHome(id)
                    }
                }
            }
        )
    }
}

@Composable
private fun HomeContent(
    state: HomeUiState,
    onOpenProgress: (Long) -> Unit,
    onOpenChallenge: (Long) -> Unit,
    onDiscover: () -> Unit,
    onHide: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item { Greeting(userName = state.userName) }

        item { StatsRow(stats = state.stats) }

        item {
            SectionHeader(title = stringResource(R.string.home_in_progress))
        }

        item {
            if (state.active.isEmpty()) {
                EmptyStateCard(
                    emoji = "🌱",
                    title = stringResource(R.string.home_no_active_title),
                    body = stringResource(R.string.home_no_active_body),
                    actionLabel = stringResource(R.string.home_browse),
                    onAction = onDiscover
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.active, key = { it.challenge.id }) { progress ->
                        ActiveChallengeCard(
                            progress = progress,
                            onOpen = { onOpenProgress(progress.challenge.id) },
                            onHide = { onHide(progress.challenge.id) }
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(title = stringResource(R.string.home_completed))
        }

        item {
            if (state.completed.isEmpty()) {
                Text(
                    text = stringResource(R.string.home_completed_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.completed, key = { it.challenge.id }) { progress ->
                        CompletedChallengeCard(
                            progress = progress,
                            onOpen = { onOpenChallenge(progress.challenge.id) },
                            onHide = { onHide(progress.challenge.id) }
                        )
                    }
                }
            }
        }

        item { DiscoverPrompt(onDiscover = onDiscover) }

        if (state.hasHiddenChallenges) {
            item {
                InfoBanner(
                    text = stringResource(R.string.home_hidden_hint),
                    emoji = "👀"
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun Greeting(userName: String) {
    val hour = remember { LocalTime.now().hour }
    val greeting = stringResource(
        when (hour) {
            in 5..11 -> R.string.greeting_morning
            in 12..17 -> R.string.greeting_afternoon
            else -> R.string.greeting_evening
        }
    )

    Column {
        Text(
            text = stringResource(R.string.home_greeting, greeting, userName),
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.home_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StatsRow(stats: UserStats) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatTile(
            emoji = "🏆",
            value = stats.totalPoints.toString(),
            label = stringResource(R.string.home_points),
            accent = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        StatTile(
            emoji = "🌍",
            value = stats.totalCo2Kg.asKg(),
            label = stringResource(R.string.home_co2),
            accent = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f)
        )
        StatTile(
            emoji = "🔥",
            value = stats.currentStreak.toString(),
            label = stringResource(R.string.home_streak),
            accent = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun DiscoverPrompt(onDiscover: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(R.string.home_discover_title),
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.home_discover_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(onClick = onDiscover) {
                Text(stringResource(R.string.home_discover_action))
            }
        }
    }
}

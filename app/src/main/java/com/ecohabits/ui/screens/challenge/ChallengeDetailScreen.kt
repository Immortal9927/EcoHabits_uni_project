package com.ecohabits.ui.screens.challenge

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecohabits.R
import com.ecohabits.domain.model.Challenge
import com.ecohabits.domain.model.ChallengeProgress
import com.ecohabits.ui.components.ConfirmDialog
import com.ecohabits.ui.components.EcoTopBar
import com.ecohabits.ui.components.ErrorPane
import com.ecohabits.ui.components.LoadingScreen
import com.ecohabits.ui.components.Pill
import com.ecohabits.ui.components.SectionHeader
import com.ecohabits.ui.theme.accent
import com.ecohabits.ui.theme.container
import com.ecohabits.ui.theme.emoji
import com.ecohabits.ui.theme.labelRes
import com.ecohabits.ui.util.asKg
import kotlin.math.roundToInt

@Composable
fun ChallengeDetailScreen(
    viewModel: ChallengeDetailViewModel,
    onBack: () -> Unit,
    onStarted: () -> Unit,
    onOpenProgress: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val starting by viewModel.starting.collectAsStateWithLifecycle()
    val startFailed by viewModel.startFailed.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val startFailedMessage = stringResource(R.string.challenge_start_failed)
    LaunchedEffect(startFailed) {
        if (startFailed) {
            snackbarHostState.showSnackbar(startFailedMessage)
            viewModel.clearStartError()
        }
    }

    val challenge = state?.challenge
    var selectedDays by rememberSaveable(challenge?.id) {
        mutableIntStateOf(challenge?.durationDays ?: 7)
    }
    var showRestartDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            EcoTopBar(
                title = challenge?.title ?: "",
                onBack = onBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (challenge != null) {
                ChallengeBottomBar(
                    challenge = challenge,
                    starting = starting,
                    onStart = { viewModel.start(selectedDays, onStarted) },
                    onOpenProgress = onOpenProgress,
                    onStartAgain = { showRestartDialog = true }
                )
            }
        }
    ) { padding ->
        when {
            state == null -> LoadingScreen(modifier = Modifier.padding(padding))

            challenge == null -> ErrorPane(
                title = stringResource(R.string.challenge_not_found),
                body = stringResource(R.string.error_generic),
                modifier = Modifier.padding(padding)
            )

            else -> ChallengeDetailContent(
                challenge = challenge,
                progress = state?.progress,
                selectedDays = selectedDays,
                onSelectDays = { selectedDays = it },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        }
    }

    if (showRestartDialog) {
        ConfirmDialog(
            title = stringResource(R.string.restart_confirm_title),
            body = stringResource(R.string.restart_confirm_body),
            confirmLabel = stringResource(R.string.start_again),
            onConfirm = {
                showRestartDialog = false
                viewModel.start(selectedDays, onStarted)
            },
            onDismiss = { showRestartDialog = false }
        )
    }
}

@Composable
private fun ChallengeDetailContent(
    challenge: Challenge,
    progress: ChallengeProgress?,
    selectedDays: Int,
    onSelectDays: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        HeroCard(challenge)

        if (challenge.isActive && progress != null) {
            Spacer(modifier = Modifier.height(16.dp))
            ActiveSummary(progress)
        }

        if (challenge.isCompleted && progress != null) {
            Spacer(modifier = Modifier.height(16.dp))
            CompletedSummary(progress)
        }

        if (!challenge.isActive) {
            Spacer(modifier = Modifier.height(24.dp))
            SectionHeader(title = stringResource(R.string.challenge_duration_title))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.challenge_duration_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            DurationGrid(
                selectedDays = selectedDays,
                onSelectDays = onSelectDays
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        ImpactCard(challenge = challenge, selectedDays = selectedDays)
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun HeroCard(challenge: Challenge) {
    val accent = challenge.category.accent()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = challenge.category.container()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(92.dp),
                shape = CircleShape,
                color = accent.copy(alpha = 0.16f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = challenge.category.emoji, fontSize = 46.sp)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Pill(
                text = stringResource(challenge.category.labelRes),
                color = accent
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = challenge.title,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = challenge.description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(
                    text = pluralStringResource(
                        R.plurals.point_count,
                        challenge.points,
                        challenge.points
                    ),
                    color = accent
                )
                Pill(
                    text = pluralStringResource(
                        R.plurals.day_count,
                        challenge.durationDays,
                        challenge.durationDays
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(
                    R.string.co2_per_day,
                    challenge.category.co2KgPerDay.asKg()
                ),
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ActiveSummary(progress: ChallengeProgress) {
    val accent = progress.challenge.category.accent()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = progress.challenge.category.container()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = stringResource(R.string.challenge_active_title),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(
                    R.string.challenge_active_body,
                    progress.currentDay,
                    progress.challenge.durationDays
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp),
                color = accent,
                trackColor = accent.copy(alpha = 0.18f),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun CompletedSummary(progress: ChallengeProgress) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = stringResource(R.string.challenge_completed_title),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(
                    R.string.challenge_completed_body,
                    progress.co2SavedKg.asKg()
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DurationGrid(
    selectedDays: Int,
    onSelectDays: (Int) -> Unit
) {
    val labelForDays = mapOf(
        3 to R.string.duration_quick,
        7 to R.string.duration_week,
        14 to R.string.duration_two_weeks,
        30 to R.string.duration_month
    )
    val options = Challenge.DURATION_OPTIONS.map { days ->
        days to labelForDays.getValue(days)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { (days, labelRes) ->
                    DurationOption(
                        days = days,
                        label = stringResource(labelRes),
                        selected = selectedDays == days,
                        onClick = { onSelectDays(days) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DurationOption(
    days: Int,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = MaterialTheme.shapes.large
    Surface(
        modifier = modifier
            .height(96.dp)
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surface,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurface,
        border = if (selected) null else BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = pluralStringResource(R.plurals.day_count, days, days),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(text = label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun ImpactCard(challenge: Challenge, selectedDays: Int) {
    val co2 = challenge.potentialCo2Kg(selectedDays)
    val carKm = (co2 / 0.12).roundToInt()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "🌍", fontSize = 32.sp)
            Spacer(modifier = Modifier.size(14.dp))
            Column {
                Text(
                    text = stringResource(R.string.impact_title),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = pluralStringResource(
                        R.plurals.impact_body,
                        selectedDays,
                        co2.asKg(),
                        selectedDays
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.impact_car, carKm),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ChallengeBottomBar(
    challenge: Challenge,
    starting: Boolean,
    onStart: () -> Unit,
    onOpenProgress: () -> Unit,
    onStartAgain: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Button(
                onClick = when {
                    challenge.isActive -> onOpenProgress
                    challenge.isCompleted -> onStartAgain
                    else -> onStart
                },
                enabled = !starting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (starting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = stringResource(
                            when {
                                challenge.isActive -> R.string.open_progress
                                challenge.isCompleted -> R.string.start_again
                                else -> R.string.start_challenge
                            }
                        ),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

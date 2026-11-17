package com.ecohabits.ui.screens.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecohabits.R
import com.ecohabits.domain.model.ChallengeProgress
import com.ecohabits.domain.model.DayState
import com.ecohabits.ui.components.ChallengeCompletedDialog
import com.ecohabits.ui.components.ConfirmDialog
import com.ecohabits.ui.components.EcoTopBar
import com.ecohabits.ui.components.InfoBanner
import com.ecohabits.ui.components.LoadingScreen
import com.ecohabits.ui.components.ProgressRing
import com.ecohabits.ui.theme.accent
import com.ecohabits.ui.theme.container
import com.ecohabits.ui.theme.emoji
import com.ecohabits.ui.theme.labelRes
import com.ecohabits.ui.util.asKg
import com.ecohabits.ui.util.asMediumDate
import com.ecohabits.ui.util.asMonthLabel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel,
    onBack: () -> Unit,
    onCompleted: () -> Unit,
    onAbandoned: () -> Unit
) {
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val justCompleted by viewModel.justCompleted.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showAbandonDialog by rememberSaveable { mutableStateOf(false) }

    val dayMarked = stringResource(R.string.day_marked)
    val dayUnmarked = stringResource(R.string.day_unmarked)

    Scaffold(
        topBar = {
            EcoTopBar(
                title = progress?.challenge?.title ?: "",
                onBack = onBack,
                actions = {
                    if (progress?.challenge?.isActive == true) {
                        IconButton(onClick = { showAbandonDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.cd_abandon),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        val ui = progress
        if (ui == null) {
            LoadingScreen(modifier = Modifier.padding(padding))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            ProgressHeader(ui)

            Spacer(modifier = Modifier.height(16.dp))

            ProgressSummary(ui)

            Spacer(modifier = Modifier.height(20.dp))

            CalendarCard(
                progress = ui,
                onToggleDay = { date ->
                    val wasCompleted = ui.stateOn(date) == DayState.COMPLETED
                    viewModel.toggleDay(date)
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            if (wasCompleted) dayUnmarked else dayMarked
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            InfoBanner(text = stringResource(R.string.progress_tip))

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showAbandonDialog) {
        ConfirmDialog(
            title = stringResource(R.string.abandon_title),
            body = stringResource(R.string.abandon_body),
            confirmLabel = stringResource(R.string.abandon_confirm),
            destructive = true,
            onConfirm = {
                showAbandonDialog = false
                viewModel.abandon(onAbandoned)
            },
            onDismiss = { showAbandonDialog = false }
        )
    }

    if (justCompleted && progress != null) {
        ChallengeCompletedDialog(
            progress = requireNotNull(progress),
            onDismiss = {
                viewModel.consumeCompletion()
                onCompleted()
            }
        )
    }
}

@Composable
private fun ProgressHeader(progress: ChallengeProgress) {
    val challenge = progress.challenge
    val accent = challenge.category.accent()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = challenge.category.container()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.16f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = challenge.category.emoji, fontSize = 24.sp)
                    }
                }
                Spacer(modifier = Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(challenge.category.labelRes),
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                    Text(
                        text = stringResource(
                            R.string.progress_day_of,
                            progress.currentDay,
                            challenge.durationDays
                        ),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Text(
                    text = "${progress.progressPercent}%",
                    style = MaterialTheme.typography.titleLarge,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(
                    R.string.progress_started_on,
                    progress.startDate.asMediumDate()
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProgressSummary(progress: ChallengeProgress) {
    val accent = progress.challenge.category.accent()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProgressRing(
                progress = progress.progressFraction,
                size = 160.dp,
                strokeWidth = 16.dp,
                color = accent
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${progress.progressPercent}%",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = stringResource(R.string.status_completed),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SummaryStat(
                    value = progress.completedDays.toString(),
                    label = stringResource(R.string.progress_completed),
                    color = accent
                )
                SummaryStat(
                    value = progress.missedDays.toString(),
                    label = stringResource(R.string.progress_missed),
                    color = if (progress.missedDays > 0) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                SummaryStat(
                    value = progress.openDays.toString(),
                    label = stringResource(R.string.progress_open),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.co2_saved, progress.co2SavedKg.asKg()),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SummaryStat(
    value: String,
    label: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CalendarCard(
    progress: ChallengeProgress,
    onToggleDay: (LocalDate) -> Unit
) {
    var monthOffset by rememberSaveable { mutableIntStateOf(0) }
    val month = YearMonth.now().plusMonths(monthOffset.toLong())
    val accent = progress.challenge.category.accent()

    val firstOfMonth = month.atDay(1)
    val leadingBlanks = (firstOfMonth.dayOfWeek.value + 6) % 7
    val gridStart = firstOfMonth.minusDays(leadingBlanks.toLong())
    val dates = List(42) { gridStart.plusDays(it.toLong()) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { monthOffset-- }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.month_previous)
                    )
                }
                Text(
                    text = month.asMonthLabel(),
                    style = MaterialTheme.typography.titleMedium
                )
                IconButton(onClick = { monthOffset++ }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.month_next)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf(
                    R.string.weekday_monday,
                    R.string.weekday_tuesday,
                    R.string.weekday_wednesday,
                    R.string.weekday_thursday,
                    R.string.weekday_friday,
                    R.string.weekday_saturday,
                    R.string.weekday_sunday
                ).forEach { labelRes ->
                    Text(
                        text = stringResource(labelRes),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            dates.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { date ->
                        CalendarDayCell(
                            date = date,
                            inCurrentMonth = YearMonth.from(date) == month,
                            progress = progress,
                            accent = accent,
                            onClick = { onToggleDay(date) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    date: LocalDate,
    inCurrentMonth: Boolean,
    progress: ChallengeProgress,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state = progress.stateOn(date)
    val enabled = progress.canToggle(date)
    val isToday = date == progress.today

    val background = when (state) {
        DayState.COMPLETED -> accent
        DayState.MISSED -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
        DayState.OPEN -> if (isToday) accent.copy(alpha = 0.16f) else Color.Transparent
        DayState.NOT_IN_CHALLENGE -> Color.Transparent
    }
    val contentColor = when (state) {
        DayState.COMPLETED -> if (accent.luminance() > 0.5f) Color.Black else Color.White
        DayState.MISSED -> MaterialTheme.colorScheme.error
        DayState.OPEN -> if (isToday) accent else MaterialTheme.colorScheme.onSurface
        DayState.NOT_IN_CHALLENGE ->
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    }
    val alpha = if (inCurrentMonth) 1f else 0.45f

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .clip(MaterialTheme.shapes.small)
                .clickable(enabled = enabled, onClick = onClick),
            shape = MaterialTheme.shapes.small,
            color = background.copy(alpha = background.alpha * alpha),
            border = if (isToday) BorderStroke(2.dp, accent) else null
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (state == DayState.COMPLETED) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text(
                        text = date.dayOfMonth.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = contentColor.copy(alpha = contentColor.alpha * alpha),
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

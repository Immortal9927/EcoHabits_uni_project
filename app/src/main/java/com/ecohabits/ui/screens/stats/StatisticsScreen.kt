package com.ecohabits.ui.screens.stats

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecohabits.R
import com.ecohabits.domain.model.Achievement
import com.ecohabits.domain.model.AchievementState
import com.ecohabits.domain.model.CategoryStats
import com.ecohabits.domain.model.UserStats
import com.ecohabits.ui.components.EcoBottomBar
import com.ecohabits.ui.components.EcoTopBar
import com.ecohabits.ui.components.LoadingScreen
import com.ecohabits.ui.components.Pill
import com.ecohabits.ui.components.ProgressRing
import com.ecohabits.ui.components.SectionHeader
import com.ecohabits.ui.navigation.Routes
import com.ecohabits.ui.theme.accent
import com.ecohabits.ui.theme.container
import com.ecohabits.ui.theme.emoji
import com.ecohabits.ui.theme.labelRes
import com.ecohabits.ui.util.asKg

@Composable
fun StatisticsScreen(
    viewModel: StatisticsViewModel,
    onNavigate: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { EcoTopBar(title = stringResource(R.string.stats_title)) },
        bottomBar = {
            EcoBottomBar(currentRoute = Routes.STATS, onNavigate = onNavigate)
        }
    ) { padding ->
        val ui = state
        if (ui == null) {
            LoadingScreen(modifier = Modifier.padding(padding))
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.stats_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item { OverallCard(stats = ui.stats) }

            item { CompletionCard(stats = ui.stats) }

            item {
                SectionHeader(
                    title = stringResource(R.string.stats_categories),
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            items(ui.categories, key = { it.category.name }) { category ->
                CategoryStatsRow(category)
            }

            item {
                SectionHeader(
                    title = stringResource(R.string.stats_achievements),
                    modifier = Modifier.padding(top = 10.dp)
                )
            }

            items(ui.achievements, key = { it.achievement.name }) { achievement ->
                AchievementRow(achievement)
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun OverallCard(stats: UserStats) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = stats.totalPoints.toString(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(R.string.stats_total_points),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            Text(
                text = stringResource(R.string.co2_saved, stats.totalCo2Kg.asKg()),
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Metric(
                    value = stats.completedChallenges.toString(),
                    label = stringResource(R.string.stats_completed),
                    color = MaterialTheme.colorScheme.primary
                )
                Metric(
                    value = stats.activeDays.toString(),
                    label = stringResource(R.string.stats_active_days),
                    color = MaterialTheme.colorScheme.secondary
                )
                Metric(
                    value = stats.currentStreak.toString(),
                    label = stringResource(R.string.stats_current_streak),
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

@Composable
private fun Metric(value: String, label: String, color: Color) {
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
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CompletionCard(stats: UserStats) {
    val fraction = stats.completionPercent / 100f
    val motivation = when {
        stats.totalChallenges == 0 -> R.string.stats_motivation_zero
        stats.completionPercent == 0 -> R.string.stats_motivation_low
        stats.completionPercent < 60 -> R.string.stats_motivation_mid
        else -> R.string.stats_motivation_high
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProgressRing(
                progress = fraction,
                size = 112.dp,
                strokeWidth = 12.dp
            ) {
                Text(
                    text = "${stats.completionPercent}%",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Spacer(modifier = Modifier.size(18.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.stats_completion_title),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = pluralStringResource(
                        R.plurals.stats_completion_body,
                        stats.totalChallenges,
                        stats.completedChallenges,
                        stats.totalChallenges
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(motivation),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun CategoryStatsRow(stats: CategoryStats) {
    val category = stats.category
    val accent = category.accent()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(46.dp),
                shape = CircleShape,
                color = category.container()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = category.emoji, fontSize = 22.sp)
                }
            }

            Spacer(modifier = Modifier.size(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(category.labelRes),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(
                            R.string.stats_category_progress,
                            stats.completed,
                            stats.total
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { stats.completionPercent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = accent,
                    trackColor = accent.copy(alpha = 0.18f),
                    strokeCap = StrokeCap.Round
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.co2_saved, stats.co2Kg.asKg()),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AchievementRow(state: AchievementState) {
    val alpha = if (state.unlocked) 1f else 0.55f

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(46.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f * alpha)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = achievementEmoji(state.achievement), fontSize = 22.sp)
                }
            }

            Spacer(modifier = Modifier.size(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(achievementTitleRes(state.achievement)),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha)
                )
                Text(
                    text = stringResource(achievementBodyRes(state.achievement)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha)
                )
            }

            Pill(
                text = stringResource(
                    if (state.unlocked) R.string.achievement_unlocked
                    else R.string.achievement_locked
                ),
                color = if (state.unlocked) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun achievementEmoji(achievement: Achievement): String = when (achievement) {
    Achievement.FIRST_CHALLENGE -> "🌱"
    Achievement.HUNDRED_POINTS -> "💯"
    Achievement.WEEK_STREAK -> "🔥"
    Achievement.TEN_CHALLENGES -> "🏆"
}

private fun achievementTitleRes(achievement: Achievement): Int = when (achievement) {
    Achievement.FIRST_CHALLENGE -> R.string.achievement_first_title
    Achievement.HUNDRED_POINTS -> R.string.achievement_points_title
    Achievement.WEEK_STREAK -> R.string.achievement_streak_title
    Achievement.TEN_CHALLENGES -> R.string.achievement_collector_title
}

private fun achievementBodyRes(achievement: Achievement): Int = when (achievement) {
    Achievement.FIRST_CHALLENGE -> R.string.achievement_first_body
    Achievement.HUNDRED_POINTS -> R.string.achievement_points_body
    Achievement.WEEK_STREAK -> R.string.achievement_streak_body
    Achievement.TEN_CHALLENGES -> R.string.achievement_collector_body
}

package com.ecohabits.ui.screens.catalog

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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecohabits.R
import com.ecohabits.ui.components.ChallengeRowCard
import com.ecohabits.ui.components.EcoTopBar
import com.ecohabits.ui.components.EmptyStateCard
import com.ecohabits.ui.components.LoadingScreen
import com.ecohabits.ui.components.SectionHeader
import com.ecohabits.ui.theme.accent
import com.ecohabits.ui.theme.container
import com.ecohabits.ui.theme.descriptionRes
import com.ecohabits.ui.theme.emoji
import com.ecohabits.ui.theme.labelRes
import com.ecohabits.ui.util.asKg

@Composable
fun CategoryDetailScreen(
    viewModel: CategoryDetailViewModel,
    onOpenChallenge: (Long) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            EcoTopBar(
                title = state?.category?.let { stringResource(it.labelRes) }
                    ?: stringResource(R.string.catalog_categories),
                onBack = onBack
            )
        }
    ) { padding ->
        val uiState = state
        if (uiState == null) {
            LoadingScreen(modifier = Modifier.padding(padding))
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { CategoryHero(uiState) }

            item {
                SectionHeader(
                    title = stringResource(R.string.category_challenges),
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            if (uiState.challenges.isEmpty()) {
                item {
                    EmptyStateCard(
                        emoji = "🌱",
                        title = stringResource(R.string.category_empty),
                        body = stringResource(R.string.catalog_subtitle)
                    )
                }
            } else {
                items(uiState.challenges, key = { it.id }) { challenge ->
                    ChallengeRowCard(
                        challenge = challenge,
                        onOpen = { onOpenChallenge(challenge.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun CategoryHero(state: CategoryDetailUiState) {
    val category = state.category
    val accent = category.accent()
    val fraction = if (state.total == 0) 0f else state.completed.toFloat() / state.total

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = category.container()
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.16f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = category.emoji, fontSize = 28.sp)
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = stringResource(category.labelRes),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = pluralStringResource(
                            R.plurals.catalog_done_of,
                            state.total,
                            state.completed,
                            state.total
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(category.descriptionRes),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp),
                color = accent,
                trackColor = accent.copy(alpha = 0.18f),
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CategoryStat(
                    value = (state.total - state.completed - state.active).coerceAtLeast(0).toString(),
                    label = stringResource(R.string.status_available),
                    modifier = Modifier.weight(1f)
                )
                CategoryStat(
                    value = state.active.toString(),
                    label = stringResource(R.string.status_active),
                    modifier = Modifier.weight(1f)
                )
                CategoryStat(
                    value = state.completed.toString(),
                    label = stringResource(R.string.status_completed),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(
                    R.string.category_co2_potential,
                    category.co2KgPerDay.asKg()
                ),
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun CategoryStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

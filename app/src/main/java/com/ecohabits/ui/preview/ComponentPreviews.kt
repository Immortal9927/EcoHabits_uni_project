package com.ecohabits.ui.preview

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ecohabits.domain.model.Category
import com.ecohabits.domain.model.Challenge
import com.ecohabits.domain.model.ChallengeProgress
import com.ecohabits.domain.model.ChallengeStatus
import com.ecohabits.ui.components.ActiveChallengeCard
import com.ecohabits.ui.components.CategoryCard
import com.ecohabits.ui.components.ChallengeRowCard
import com.ecohabits.ui.components.CompletedChallengeCard
import com.ecohabits.ui.components.ProgressRing
import com.ecohabits.ui.components.StatTile
import com.ecohabits.ui.theme.EcoHabitsTheme
import com.ecohabits.ui.theme.PreviewSurface
import java.time.LocalDate
import java.time.ZoneId

private val sampleStart = LocalDate.of(2026, 11, 11)
private val sampleToday = LocalDate.of(2026, 11, 17)

private val sampleChallenge = Challenge(
    id = 1,
    title = "Walk instead of drive",
    description = "Swap short car trips for a 30-minute walk.",
    category = Category.MOBILITY,
    points = 20,
    durationDays = 7,
    status = ChallengeStatus.ACTIVE,
    startedAt = sampleStart.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
)

private val sampleProgress = ChallengeProgress(
    challenge = sampleChallenge,
    completedDates = (0L..5L).map { sampleStart.plusDays(it) }.toSet(),
    today = sampleToday
)

private val completedProgress = ChallengeProgress(
    challenge = sampleChallenge.copy(status = ChallengeStatus.COMPLETED),
    completedDates = (0L..6L).map { sampleStart.plusDays(it) }.toSet(),
    today = sampleToday
)

@Preview(showBackground = true, widthDp = 380, heightDp = 260)
@Composable
private fun ActiveCardPreview() {
    PreviewSurface {
        Box(modifier = Modifier.padding(16.dp)) {
            ActiveChallengeCard(progress = sampleProgress, onOpen = {}, onHide = {})
        }
    }
}

@Preview(showBackground = true, widthDp = 380, heightDp = 260)
@Composable
private fun CompletedCardPreview() {
    PreviewSurface {
        Box(modifier = Modifier.padding(16.dp)) {
            CompletedChallengeCard(progress = completedProgress, onOpen = {}, onHide = {})
        }
    }
}

@Preview(showBackground = true, widthDp = 380)
@Composable
private fun ChallengeRowPreview() {
    PreviewSurface {
        Box(modifier = Modifier.padding(16.dp)) {
            ChallengeRowCard(challenge = sampleChallenge, onOpen = {})
        }
    }
}

@Preview(showBackground = true, widthDp = 380)
@Composable
private fun CategoryCardPreview() {
    PreviewSurface {
        Box(modifier = Modifier.padding(16.dp)) {
            CategoryCard(
                category = Category.NUTRITION,
                total = 4,
                completed = 2,
                active = 1,
                available = 1,
                onClick = {}
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 380, heightDp = 260)
@Composable
private fun StatsPreview() {
    PreviewSurface {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    emoji = "🏆",
                    value = "120",
                    label = "Points",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    emoji = "🌍",
                    value = "18.4",
                    label = "CO₂ saved",
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    emoji = "🔥",
                    value = "7",
                    label = "Day streak",
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Preview(
    showBackground = true,
    widthDp = 260,
    heightDp = 260,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun ProgressRingPreview() {
    EcoHabitsTheme(darkTheme = true) {
        Box(modifier = Modifier.padding(24.dp)) {
            ProgressRing(progress = 0.86f, size = 160.dp) {
                Text(
                    text = "86%",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }
    }
}

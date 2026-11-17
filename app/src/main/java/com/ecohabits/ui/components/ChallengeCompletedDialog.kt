package com.ecohabits.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ecohabits.R
import com.ecohabits.domain.model.ChallengeProgress
import com.ecohabits.ui.util.asKg

@Composable
fun ChallengeCompletedDialog(
    progress: ChallengeProgress,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Text(text = "🎉", fontSize = 40.sp) },
        title = { Text(stringResource(R.string.completion_title)) },
        text = {
            Column {
                Text(
                    text = stringResource(
                        R.string.completion_body,
                        progress.challenge.title,
                        progress.co2SavedKg.asKg()
                    )
                )
                Text(
                    text = pluralStringResource(
                        R.plurals.completion_points,
                        progress.challenge.points,
                        progress.challenge.points
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text(stringResource(R.string.completion_confirm))
            }
        }
    )
}

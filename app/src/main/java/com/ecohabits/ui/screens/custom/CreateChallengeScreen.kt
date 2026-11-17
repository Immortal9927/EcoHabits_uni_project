package com.ecohabits.ui.screens.custom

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecohabits.R
import com.ecohabits.domain.model.Category
import com.ecohabits.ui.components.EcoTopBar
import com.ecohabits.ui.components.InfoBanner
import com.ecohabits.ui.theme.accent
import com.ecohabits.ui.theme.container
import com.ecohabits.ui.theme.emoji
import com.ecohabits.ui.theme.labelRes
import com.ecohabits.ui.util.asKg
import kotlin.math.roundToInt

@Composable
fun CreateChallengeScreen(
    viewModel: CustomChallengeViewModel,
    onBack: () -> Unit,
    onCreated: (Long) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var categoryName by rememberSaveable { mutableStateOf(Category.MOBILITY.name) }
    var points by rememberSaveable { mutableIntStateOf(20) }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    val saving by viewModel.saving.collectAsStateWithLifecycle()
    val saveFailed by viewModel.saveFailed.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val category = Category.entries.firstOrNull { it.name == categoryName } ?: Category.MOBILITY

    val titleError = if (showErrors && title.isBlank()) {
        stringResource(R.string.custom_name_error)
    } else {
        null
    }
    val descriptionError = if (showErrors && description.isBlank()) {
        stringResource(R.string.custom_description_error)
    } else {
        null
    }
    val saveFailedMessage = stringResource(R.string.error_generic)

    LaunchedEffect(saveFailed) {
        if (saveFailed) {
            snackbarHostState.showSnackbar(saveFailedMessage)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            EcoTopBar(
                title = stringResource(R.string.custom_title),
                onBack = onBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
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
                        onClick = {
                            showErrors = true
                            if (title.isNotBlank() && description.isNotBlank()) {
                                viewModel.create(
                                    title = title,
                                    description = description,
                                    category = category,
                                    points = points,
                                    onCreated = onCreated
                                )
                            }
                        },
                        enabled = !saving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        if (saving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.custom_create),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = stringResource(R.string.custom_intro),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 60) title = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.custom_name_label)) },
                placeholder = { Text(stringResource(R.string.custom_name_placeholder)) },
                singleLine = true,
                isError = titleError != null,
                supportingText = if (titleError != null) {
                    { Text(titleError) }
                } else {
                    null
                }
            )

            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= 300) description = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.custom_description_label)) },
                placeholder = { Text(stringResource(R.string.custom_description_placeholder)) },
                minLines = 4,
                maxLines = 8,
                isError = descriptionError != null,
                supportingText = if (descriptionError != null) {
                    { Text(descriptionError) }
                } else {
                    null
                }
            )

            Column {
                Text(
                    text = stringResource(R.string.custom_category_label),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Category.entries.chunked(2).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            row.forEach { option ->
                                CategoryChoice(
                                    category = option,
                                    selected = option == category,
                                    onClick = { categoryName = option.name },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.custom_points_label),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = points.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = points.toFloat(),
                    onValueChange = {
                        points = ((it / 10f).roundToInt() * 10).coerceIn(10, 50)
                    },
                    valueRange = 10f..50f,
                    steps = 3
                )
                Text(
                    text = stringResource(R.string.custom_points_hint),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            InfoBanner(
                text = stringResource(
                    R.string.custom_impact_hint,
                    category.co2KgPerDay.asKg()
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun CategoryChoice(
    category: Category,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = category.accent()
    val shape = MaterialTheme.shapes.medium

    Surface(
        modifier = modifier
            .height(62.dp)
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = if (selected) category.container() else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = category.emoji, fontSize = 20.sp)
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = stringResource(category.labelRes),
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

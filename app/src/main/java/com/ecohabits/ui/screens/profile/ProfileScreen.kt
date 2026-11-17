package com.ecohabits.ui.screens.profile

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.DateFormat
import android.widget.TimePicker
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ecohabits.BuildConfig
import com.ecohabits.R
import com.ecohabits.domain.model.UserProfile
import com.ecohabits.ui.components.ConfirmDialog
import com.ecohabits.ui.components.EcoBottomBar
import com.ecohabits.ui.components.EcoTopBar
import com.ecohabits.ui.components.LoadingScreen
import com.ecohabits.ui.navigation.Routes
import com.ecohabits.ui.util.asShortTime
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onNavigate: (String) -> Unit
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    val nameSaved = stringResource(R.string.profile_name_saved)
    val remindersEnabledMessage = stringResource(R.string.profile_reminders_enabled)
    val remindersDisabledMessage = stringResource(R.string.profile_reminders_disabled)
    val hiddenRestored = stringResource(R.string.profile_restore_done)
    val progressReset = stringResource(R.string.profile_reset_done)
    val permissionDenied = stringResource(R.string.profile_reminders_denied)

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            val text = when (message) {
                ProfileMessage.NAME_SAVED -> nameSaved
                ProfileMessage.REMINDERS_ENABLED -> remindersEnabledMessage
                ProfileMessage.REMINDERS_DISABLED -> remindersDisabledMessage
                ProfileMessage.HIDDEN_RESTORED -> hiddenRestored
                ProfileMessage.PROGRESS_RESET -> progressReset
            }
            snackbarHostState.showSnackbar(text)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setRemindersEnabled(true)
        } else {
            scope.launch { snackbarHostState.showSnackbar(permissionDenied) }
        }
    }

    Scaffold(
        topBar = { EcoTopBar(title = stringResource(R.string.profile_title)) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            EcoBottomBar(currentRoute = Routes.PROFILE, onNavigate = onNavigate)
        }
    ) { padding ->
        val ui = profile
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
            item { ProfileHeader(profile = ui) }

            item { NameCard(profile = ui, onSave = viewModel::saveName) }

            item {
                ReminderCard(
                    profile = ui,
                    onToggle = { enabled ->
                        val needsPermission = enabled &&
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED

                        if (needsPermission) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            viewModel.setRemindersEnabled(enabled)
                        }
                    },
                    onTimeChanged = viewModel::setReminderTime
                )
            }

            item {
                DataCard(
                    onRestore = viewModel::restoreHiddenChallenges,
                    onReset = { showResetDialog = true }
                )
            }

            item { AboutCard() }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }

    if (showResetDialog) {
        ConfirmDialog(
            title = stringResource(R.string.profile_reset_title),
            body = stringResource(R.string.profile_reset_body),
            confirmLabel = stringResource(R.string.profile_reset_confirm),
            destructive = true,
            onConfirm = {
                showResetDialog = false
                viewModel.resetProgress()
            },
            onDismiss = { showResetDialog = false }
        )
    }
}

@Composable
private fun ProfileHeader(profile: UserProfile) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(84.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = profile.name.firstOrNull()?.uppercase() ?: "A",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.profile_hello, profile.name),
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = stringResource(R.string.home_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun NameCard(profile: UserProfile, onSave: (String) -> Unit) {
    var editing by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf("") }

    val nameError = when {
        draft.isBlank() -> stringResource(R.string.profile_name_error_empty)
        draft.length > UserProfile.MAX_NAME_LENGTH -> stringResource(R.string.profile_name_error_long)
        else -> null
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(R.string.profile_name_title),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (editing) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.profile_name_label)) },
                    singleLine = true,
                    isError = nameError != null,
                    supportingText = if (nameError != null) {
                        { Text(nameError) }
                    } else {
                        null
                    }
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { editing = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                    Spacer(modifier = Modifier.size(4.dp))
                    Button(
                        onClick = {
                            onSave(draft)
                            editing = false
                        },
                        enabled = nameError == null
                    ) {
                        Text(stringResource(R.string.save))
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    TextButton(
                        onClick = {
                            draft = profile.name
                            editing = true
                        }
                    ) {
                        Text(stringResource(R.string.profile_name_edit))
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderCard(
    profile: UserProfile,
    onToggle: (Boolean) -> Unit,
    onTimeChanged: (Int, Int) -> Unit
) {
    val context = LocalContext.current
    val time = profile.reminderTime
    val timePicker = remember(time) {
        TimePickerDialog(
            context,
            { _: TimePicker, hour: Int, minute: Int -> onTimeChanged(hour, minute) },
            time.hour,
            time.minute,
            DateFormat.is24HourFormat(context)
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.profile_reminders_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.profile_reminders_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.size(12.dp))
                Switch(
                    checked = profile.remindersEnabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            if (profile.remindersEnabled) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.profile_reminders_time),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    TextButton(onClick = { timePicker.show() }) {
                        Text(
                            text = time.asShortTime(),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DataCard(
    onRestore: () -> Unit,
    onReset: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(R.string.profile_data_title),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onRestore,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.profile_restore))
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onReset,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(stringResource(R.string.profile_reset))
            }
        }
    }
}

@Composable
private fun AboutCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(R.string.profile_about_title),
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.profile_about_body, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.profile_about_legal),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Start
            )
        }
    }
}

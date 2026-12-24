package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemeMode
import com.example.data.model.WeightUnit
import com.example.domain.DateUtil
import com.example.ui.components.NativeTimePickerDialog
import com.example.ui.viewmodel.DisciplineViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: DisciplineViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by viewModel.settings.collectAsState()
    val defs by viewModel.allDefinitions.collectAsState()
    val backupPreview by viewModel.backupPreview.collectAsState()
    val backupError by viewModel.backupError.collectAsState()

    var nameInput by remember(settings.userName) { mutableStateOf(settings.userName) }
    var waterInput by remember(settings.waterTargetMl) { mutableStateOf(settings.waterTargetMl.toString()) }
    var proteinInput by remember(settings.proteinTargetGrams) { mutableStateOf(settings.proteinTargetGrams.toString()) }
    var showDayEndPicker by remember { mutableStateOf(false) }
    var showBriefingPicker by remember { mutableStateOf(false) }
    var showReflectionPicker by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var showResetDialog by remember { mutableStateOf(false) }
    var deleteHistoryOnReset by remember { mutableStateOf(false) }
    var showManageRoutine by remember { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Backup") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Profile & Appearance
            item {
                SettingsCard("Profile & Theme") {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            viewModel.updateSettings { s -> s.copy(userName = it) }
                        },
                        label = { Text("Your name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { viewModel.updateSettings { s -> s.copy(themeMode = mode) } },
                                label = { Text(mode.displayName) }
                            )
                        }
                    }
                    SettingsToggleRow(
                        "24-hour time format",
                        settings.use24HourFormat
                    ) { v -> viewModel.updateSettings { it.copy(use24HourFormat = v) } }
                }
            }

            // Routine & Fitness Settings
            item {
                SettingsCard("Routine & Fitness Targets") {
                    OutlinedButton(
                        onClick = { showDayEndPicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Day-End Cutoff: ${DateUtil.formatTime(settings.dayEndMinutes, settings.use24HourFormat)}")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = waterInput,
                            onValueChange = {
                                waterInput = it.filter(Char::isDigit)
                                it.toIntOrNull()?.coerceIn(500, 10000)?.let { v ->
                                    viewModel.updateSettings { s -> s.copy(waterTargetMl = v) }
                                }
                            },
                            label = { Text("Water (ml)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = proteinInput,
                            onValueChange = {
                                proteinInput = it.filter(Char::isDigit)
                                it.toIntOrNull()?.coerceIn(20, 400)?.let { v ->
                                    viewModel.updateSettings { s -> s.copy(proteinTargetGrams = v) }
                                }
                            },
                            label = { Text("Protein (g)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Weight unit:", style = MaterialTheme.typography.bodyMedium)
                        WeightUnit.entries.forEach { u ->
                            FilterChip(
                                selected = settings.weightUnit == u,
                                onClick = { viewModel.updateSettings { it.copy(weightUnit = u) } },
                                label = { Text(u.label.uppercase()) }
                            )
                        }
                    }
                    SettingsToggleRow(
                        "Skipped days break habit streaks",
                        settings.streakBreakOnSkipped
                    ) { v -> viewModel.updateSettings { it.copy(streakBreakOnSkipped = v) } }
                    OutlinedButton(
                        onClick = { showManageRoutine = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Enable / Disable Routine Tasks (${defs.size})")
                    }
                }
            }

            // Notifications
            item {
                SettingsCard("Notifications") {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        OutlinedButton(
                            onClick = { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.Notifications, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Grant Notification Permission")
                        }
                    }
                    SettingsToggleRow("Task reminders", settings.taskRemindersEnabled) { v ->
                        viewModel.updateSettings { it.copy(taskRemindersEnabled = v) }
                    }
                    SettingsToggleRow("Prayer reminders", settings.prayerRemindersEnabled) { v ->
                        viewModel.updateSettings { it.copy(prayerRemindersEnabled = v) }
                    }
                    SettingsToggleRow("Workout reminders", settings.workoutRemindersEnabled) { v ->
                        viewModel.updateSettings { it.copy(workoutRemindersEnabled = v) }
                    }
                    SettingsToggleRow("Daily morning briefing", settings.dailyBriefingEnabled) { v ->
                        viewModel.updateSettings { it.copy(dailyBriefingEnabled = v) }
                    }
                    TextButton(onClick = { showBriefingPicker = true }) {
                        Text("Briefing time: ${DateUtil.formatTime(settings.dailyBriefingMinutes, settings.use24HourFormat)}")
                    }
                    SettingsToggleRow("Evening reflection reminder", settings.reflectionReminderEnabled) { v ->
                        viewModel.updateSettings { it.copy(reflectionReminderEnabled = v) }
                    }
                    TextButton(onClick = { showReflectionPicker = true }) {
                        Text("Reflection time: ${DateUtil.formatTime(settings.reflectionReminderMinutes, settings.use24HourFormat)}")
                    }
                    SettingsToggleRow("Notification sound", settings.notificationSound) { v ->
                        viewModel.updateSettings { it.copy(notificationSound = v) }
                    }
                    SettingsToggleRow("Vibration", settings.notificationVibration) { v ->
                        viewModel.updateSettings { it.copy(notificationVibration = v) }
                    }
                    Text(
                        "Note: Exact delivery depends on Android battery optimization settings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Data Backup & Restore
            item {
                SettingsCard("Data Backup & Restore (JSON)") {
                    Text(
                        "All personal data stays locally on your device. Export a versioned JSON backup anytime.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                scope.launch {
                                    val json = viewModel.exportBackupJson()
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/json"
                                        putExtra(Intent.EXTRA_SUBJECT, "Personal Discipline Backup")
                                        putExtra(Intent.EXTRA_TEXT, json)
                                    }
                                    context.startActivity(Intent.createChooser(send, "Export Discipline Backup"))
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share JSON")
                        }
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val json = viewModel.exportBackupJson()
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Discipline Backup", json))
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.clearBackupPreview()
                            importText = ""
                            showImportDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.Backup, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Import & Preview Backup JSON")
                    }
                }
            }

            // Privacy & Reset Routine
            item {
                SettingsCard("Privacy & Reset") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("Device Lock on Open", style = MaterialTheme.typography.bodyLarge)
                                Text("Uses your phone's screen lock", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = settings.appLockEnabled,
                            onCheckedChange = { v -> viewModel.updateSettings { it.copy(appLockEnabled = v) } }
                        )
                    }
                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.Restore, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset Routine to Defaults", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (showDayEndPicker) {
        NativeTimePickerDialog("Day-End Cutoff", settings.dayEndMinutes, settings.use24HourFormat, false,
            onDismiss = { showDayEndPicker = false },
            onConfirm = { m -> if (m != null) viewModel.updateSettings { it.copy(dayEndMinutes = m) }; showDayEndPicker = false }
        )
    }
    if (showBriefingPicker) {
        NativeTimePickerDialog("Daily Briefing Time", settings.dailyBriefingMinutes, settings.use24HourFormat, false,
            onDismiss = { showBriefingPicker = false },
            onConfirm = { m -> if (m != null) viewModel.updateSettings { it.copy(dailyBriefingMinutes = m) }; showBriefingPicker = false }
        )
    }
    if (showReflectionPicker) {
        NativeTimePickerDialog("Reflection Reminder Time", settings.reflectionReminderMinutes, settings.use24HourFormat, false,
            onDismiss = { showReflectionPicker = false },
            onConfirm = { m -> if (m != null) viewModel.updateSettings { it.copy(reflectionReminderMinutes = m) }; showReflectionPicker = false }
        )
    }

    if (showManageRoutine) {
        AlertDialog(
            onDismissRequest = { showManageRoutine = false },
            title = { Text("Active Routine Tasks") },
            text = {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(defs.size) { i ->
                        val d = defs[i]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(d.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Switch(checked = d.isActive, onCheckedChange = { viewModel.toggleTaskDefinitionActive(d.id, it) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showManageRoutine = false }) { Text("Done") }
            }
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false; viewModel.clearBackupPreview() },
            title = { Text("Import JSON Backup") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = importText,
                        onValueChange = { importText = it },
                        label = { Text("Paste exported JSON") },
                        minLines = 4,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (backupError != null) {
                        Text(backupError ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    backupPreview?.let { p ->
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Preview Ready", style = MaterialTheme.typography.labelLarge)
                                Text("Tasks: ${p.taskDefCount} (${p.duplicateTaskCount} matching titles)", style = MaterialTheme.typography.bodySmall)
                                Text("History entries: ${p.occurrenceCount} • Prayers: ${p.prayerCount}", style = MaterialTheme.typography.bodySmall)
                                Text("Workouts: ${p.workoutCount} • Reviews: ${p.reviewCount} • Habits: ${p.habitCount}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false; viewModel.clearBackupPreview() }) { Text("Cancel") }
            },
            confirmButton = {
                val p = backupPreview
                if (p == null) {
                    Button(onClick = { viewModel.previewBackupJson(importText) }, enabled = importText.isNotBlank()) {
                        Text("Validate")
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = {
                            viewModel.commitBackupRestore(p.payload, replaceExisting = false)
                            showImportDialog = false
                        }) { Text("Merge") }
                        Button(onClick = {
                            viewModel.commitBackupRestore(p.payload, replaceExisting = true)
                            showImportDialog = false
                        }) { Text("Replace") }
                    }
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Routine to Defaults?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("This restores your 31 configured routine tasks.")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = deleteHistoryOnReset, onCheckedChange = { deleteHistoryOnReset = it })
                        Text("Also delete past task history", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.resetRoutineToDefaults(deleteHistoryOnReset)
                    showResetDialog = false
                }) { Text("Reset") }
            }
        )
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

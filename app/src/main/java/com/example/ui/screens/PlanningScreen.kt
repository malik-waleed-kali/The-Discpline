package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.local.TaskOccurrenceEntity
import com.example.domain.DateUtil
import com.example.ui.components.NativeTimePickerDialog
import com.example.ui.components.PriorityPill
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.DisciplineViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanningScreen(
    viewModel: DisciplineViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val settings by viewModel.settings.collectAsState()
    val tomorrowIso = remember { DateUtil.addDays(DateUtil.todayIso(), 1) }
    val tomorrowOccs by viewModel.tomorrowOccurrences.collectAsState()

    var rescheduling by remember { mutableStateOf<TaskOccurrenceEntity?>(null) }
    var showAddOneTime by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Plan Tomorrow", style = MaterialTheme.typography.titleLarge)
                        Text(DateUtil.formatFullDisplayDate(tomorrowIso), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Adjust tomorrow's times or remove tasks for tomorrow only — your permanent routine stays completely unchanged.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            item {
                Button(
                    onClick = { showAddOneTime = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add One-Time Task for Tomorrow")
                }
            }
            items(tomorrowOccs, key = { it.occurrenceId }) { occ ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(occ.titleSnapshot, style = MaterialTheme.typography.titleSmall)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = DateUtil.formatTime(occ.scheduledTimeMinutes, settings.use24HourFormat),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                PriorityPill(occ.prioritySnapshot)
                                if (occ.isAdjusted) {
                                    Text("Adjusted", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                        IconButton(onClick = { rescheduling = occ }) {
                            Icon(Icons.Outlined.Schedule, contentDescription = "Adjust time")
                        }
                        IconButton(onClick = { viewModel.removeOccurrenceOnly(occ) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Disable for tomorrow", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    rescheduling?.let { occ ->
        NativeTimePickerDialog(
            title = "Tomorrow: ${occ.titleSnapshot}",
            initialMinutes = occ.scheduledTimeMinutes ?: 480,
            is24Hour = settings.use24HourFormat,
            allowClear = true,
            onDismiss = { rescheduling = null },
            onConfirm = { min ->
                viewModel.rescheduleOccurrence(occ.occurrenceId, min, occ.deadlineMinutes)
                rescheduling = null
            }
        )
    }

    if (showAddOneTime) {
        TaskEditorSheet(
            occurrence = null,
            selectedDate = tomorrowIso,
            use24Hour = settings.use24HourFormat,
            defaultReminderLead = settings.defaultReminderLeadMinutes,
            onDismiss = { showAddOneTime = false },
            onSaveNew = { def ->
                viewModel.createTask(def.copy(repeatType = "SPECIFIC_DATE", specificDate = tomorrowIso), tomorrowIso)
                showAddOneTime = false
            },
            onSaveEdit = { _, _, _, _, _, _ -> }
        )
    }
}

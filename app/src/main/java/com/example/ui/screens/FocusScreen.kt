package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.DateUtil
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.FocusModeType
import com.example.ui.viewmodel.FocusViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusScreen(
    focusViewModel: FocusViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val state by focusViewModel.state.collectAsState()
    val history by focusViewModel.history.collectAsState()
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(state.sessionFinished) {
        if (state.sessionFinished) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val totalSec = (state.plannedMinutes * 60).coerceAtLeast(1)
    val progress = ((totalSec - state.remainingSeconds).toFloat() / totalSec.toFloat()).coerceIn(0f, 1f)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Focus Mode") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = state.selectedTaskTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FocusModeType.entries.forEach { m ->
                            FilterChip(
                                selected = state.mode == m,
                                onClick = { focusViewModel.selectMode(m) },
                                label = { Text(m.label) }
                            )
                        }
                    }

                    if (!state.isRunning && state.mode == FocusModeType.CUSTOM) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(10, 20, 30, 45, 60).forEach { mins ->
                                FilterChip(
                                    selected = state.plannedMinutes == mins,
                                    onClick = { focusViewModel.setPlannedMinutes(mins) },
                                    label = { Text("${mins}m") }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val track = MaterialTheme.colorScheme.surfaceVariant
                    val activeColor = MaterialTheme.colorScheme.primary
                    Box(
                        modifier = Modifier.size(230.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                            drawArc(track, 0f, 360f, false, style = stroke)
                            drawArc(activeColor, -90f, progress * 360f, false, style = stroke)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = DateUtil.formatCountdown(state.remainingSeconds.toLong()),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontFamily = MonoFontFamily,
                                    fontSize = 40.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = when {
                                    state.isRunning && state.isPaused -> "Paused"
                                    state.isRunning -> "Stay focused"
                                    else -> "Ready • ${state.plannedMinutes} min"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!state.isRunning) {
                            Button(
                                onClick = { focusViewModel.start() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("focus_start_button")
                            ) {
                                Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Start Focus")
                            }
                        } else {
                            Button(
                                onClick = { focusViewModel.pauseOrResume() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("focus_pause_button")
                            ) {
                                Icon(if (state.isPaused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (state.isPaused) "Resume" else "Pause")
                            }
                            OutlinedButton(
                                onClick = { focusViewModel.endSession() },
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("focus_end_button")
                            ) {
                                Icon(Icons.Outlined.Stop, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("End")
                            }
                        }
                    }

                    Text(
                        text = "Focus sessions are tracked separately and never auto-complete your task.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            item {
                Text(
                    text = "Recent Focus Sessions (${history.size})",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            items(history.take(15), key = { it.id }) { session ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text(session.taskTitleSnapshot, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${DateUtil.formatDisplayDate(session.scheduledDate)} • ${session.mode.lowercase().replaceFirstChar { it.uppercase() }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = DateUtil.formatCountdown(session.actualSeconds.toLong()),
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    if (state.sessionFinished) {
        AlertDialog(
            onDismissRequest = { focusViewModel.dismissFinishedPrompt() },
            icon = { Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("Focus Session Logged") },
            text = {
                Text(
                    if (state.selectedOccurrenceId != null)
                        "Would you also like to mark \"${state.selectedTaskTitle}\" as Completed?"
                    else
                        "Great work! Your focus session has been saved to history."
                )
            },
            dismissButton = {
                TextButton(onClick = { focusViewModel.dismissFinishedPrompt() }) {
                    Text(if (state.selectedOccurrenceId != null) "Not Yet" else "Done")
                }
            },
            confirmButton = {
                if (state.selectedOccurrenceId != null) {
                    Button(onClick = { focusViewModel.confirmTaskCompleted() }) {
                        Text("Mark Completed")
                    }
                }
            }
        )
    }
}

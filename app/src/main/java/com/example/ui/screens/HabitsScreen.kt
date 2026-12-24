package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.HabitSummary
import com.example.ui.components.iconForName
import com.example.ui.theme.DisciplineColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.DisciplineViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    viewModel: DisciplineViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val summaries by viewModel.habitSummaries.collectAsState()
    val settings by viewModel.settings.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Habits & Streaks") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Outlined.Add, contentDescription = "Add custom habit")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (settings.streakBreakOnSkipped)
                            "Streak rule: Unscheduled & paused days never break streaks. Skipped days reset streaks."
                        else
                            "Streak rule: Unscheduled, paused, and skipped days never break your streak. Change this in Settings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            items(summaries, key = { it.habit.id }) { summary ->
                HabitCard(
                    summary = summary,
                    onToggleToday = { viewModel.toggleHabitToday(summary) },
                    onToggleDay = { date, status ->
                        val next = when (status) {
                            "COMPLETED" -> "SKIPPED"
                            "SKIPPED" -> "PAUSED"
                            "PAUSED" -> "PENDING"
                            else -> "COMPLETED"
                        }
                        viewModel.setHabitStatus(summary.habit.id, date, next)
                    },
                    onDelete = if (summary.habit.isCustom) {
                        { viewModel.deleteHabit(summary.habit) }
                    } else null
                )
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var mask by remember { mutableIntStateOf(0b1111111) }
        val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Custom Habit") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Habit name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Scheduled Days", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        dayLabels.forEachIndexed { idx, lbl ->
                            val bit = 1 shl idx
                            FilterChip(
                                selected = (mask and bit) != 0,
                                onClick = { mask = mask xor bit },
                                label = { Text(lbl) }
                            )
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addCustomHabit(name, if (mask == 0) 0b1111111 else mask)
                        showAddDialog = false
                    },
                    enabled = name.isNotBlank()
                ) { Text("Add Habit") }
            }
        )
    }
}

@Composable
private fun HabitCard(
    summary: HabitSummary,
    onToggleToday: () -> Unit,
    onToggleDay: (String, String) -> Unit,
    onDelete: (() -> Unit)?
) {
    val sem = DisciplineColors.semantic
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleToday) {
                    Icon(
                        imageVector = if (summary.todayCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = "Toggle ${summary.habit.name} today",
                        tint = if (summary.todayCompleted) sem.completed else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Icon(
                    imageVector = iconForName(summary.habit.iconName),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(summary.habit.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${summary.monthlyPercent}% monthly • Best: ${summary.bestStreak}d",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = sem.gold.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Outlined.LocalFireDepartment, contentDescription = null, tint = sem.gold, modifier = Modifier.size(14.dp))
                        Text(
                            "${summary.currentStreak}d",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold),
                            color = sem.gold
                        )
                    }
                }
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete custom habit", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            // 7-day visual consistency grid (tap any day to cycle Complete/Skip/Pause/Pending)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                summary.last7Days.forEach { cell ->
                    val bg = when (cell.status) {
                        "COMPLETED" -> sem.completed
                        "SKIPPED" -> sem.skipped
                        "PAUSED" -> sem.dueNow.copy(alpha = 0.45f)
                        "MISSED" -> sem.missed.copy(alpha = 0.35f)
                        "UNSCHEDULED" -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    val fg = if (cell.status == "COMPLETED" || cell.status == "SKIPPED") Color.White
                    else MaterialTheme.colorScheme.onSurfaceVariant

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(bg)
                            .clickable(enabled = cell.isScheduled) {
                                onToggleDay(cell.dateIso, cell.status)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = cell.dayLetter,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = fg
                            )
                            Text(
                                text = when (cell.status) {
                                    "COMPLETED" -> "✓"
                                    "SKIPPED" -> "S"
                                    "PAUSED" -> "P"
                                    "MISSED" -> "×"
                                    "UNSCHEDULED" -> "–"
                                    else -> "·"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = fg
                            )
                        }
                    }
                }
            }
        }
    }
}

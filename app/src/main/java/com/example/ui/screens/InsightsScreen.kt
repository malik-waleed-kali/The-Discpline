package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.DateUtil
import com.example.ui.components.CircularProgressRing
import com.example.ui.theme.DisciplineColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.AnalyticsPeriod
import com.example.ui.viewmodel.DisciplineViewModel

@Composable
fun InsightsScreen(
    viewModel: DisciplineViewModel,
    onOpenHabits: () -> Unit,
    onOpenFocus: () -> Unit
) {
    val period by viewModel.analyticsPeriod.collectAsState()
    val stats by viewModel.periodStats.collectAsState()
    val observations by viewModel.observations.collectAsState()
    val habitSummaries by viewModel.habitSummaries.collectAsState()
    val weeklyReports by viewModel.weeklyReports.collectAsState()
    val sem = DisciplineColors.semantic

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Insights & Analytics", style = MaterialTheme.typography.headlineMedium)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    AnalyticsPeriod.entries.forEachIndexed { idx, p ->
                        SegmentedButton(
                            selected = period == p,
                            onClick = { viewModel.setAnalyticsPeriod(p) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = AnalyticsPeriod.entries.size),
                            label = { Text(p.label) }
                        )
                    }
                }
            }
        }

        // Contextual Quick Navigation: Habits & Streaks + Focus Mode
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = onOpenHabits,
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.large,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("insights_open_habits_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.LocalFireDepartment, contentDescription = null, tint = sem.gold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Habits & Streaks", style = MaterialTheme.typography.titleSmall)
                            Text("${habitSummaries.size} tracked", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
                Surface(
                    onClick = onOpenFocus,
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.large,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("insights_open_focus_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Icon(Icons.Outlined.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Focus Mode", style = MaterialTheme.typography.titleSmall)
                            Text("Pomodoro & timer", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Core Progress Summary Card
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressRing(percent = stats.completionPercent, size = 82.dp)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("${stats.periodLabel} Summary", style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                StatMini("Done", "${stats.completedTasks}", sem.completed)
                                StatMini("Missed", "${stats.missedTasks}", sem.missed)
                                StatMini("Skipped", "${stats.skippedTasks}", sem.skipped)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                StatMini("Focus", DateUtil.formatDurationMinutes(stats.productiveMinutes), MaterialTheme.colorScheme.primary)
                                StatMini("Prayers", "${stats.prayerPercent}%", sem.dueNow)
                                StatMini("Habits", "${stats.habitPercent}%", sem.gold)
                            }
                        }
                    }

                    // Daily bar visualization (for Weekly/Monthly)
                    if (stats.dailySeries.size > 1) {
                        val visible = stats.dailySeries.takeLast(10)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(82.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            visible.forEach { pt ->
                                val barFrac = (pt.percent / 100f).coerceIn(0.06f, 1f)
                                val barColor = when {
                                    pt.total == 0 -> MaterialTheme.colorScheme.surfaceVariant
                                    pt.percent >= 80 -> sem.completed
                                    pt.percent >= 50 -> sem.overdue
                                    else -> sem.missed
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    Text(
                                        text = if (pt.total > 0) "${pt.percent}" else "–",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height((barFrac * 48).dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(barColor)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = pt.label.take(1),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Smart Discipline Assistant (offline data-driven rules)
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Discipline Assistant", style = MaterialTheme.typography.titleMedium)
            }
        }
        items(observations) { obs ->
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(obs.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(obs.periodLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(obs.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }

        // Time Block Breakdown
        if (stats.sectionBreakdown.isNotEmpty()) {
            item {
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
                        Text("Routine Time Blocks", style = MaterialTheme.typography.titleMedium)
                        stats.sectionBreakdown.forEach { sec ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(sec.sectionName, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        "${sec.completed}/${sec.total} (${sec.percent}%)",
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily)
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { sec.percent / 100f },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                    color = when {
                                        sec.percent >= 80 -> sem.completed
                                        sec.percent >= 50 -> sem.overdue
                                        else -> sem.missed
                                    },
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Missed Task Analysis
        if (stats.mostMissedTasks.isNotEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.large,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = sem.missed, modifier = Modifier.size(18.dp))
                            Text("Needs Attention", style = MaterialTheme.typography.titleMedium)
                        }
                        stats.mostMissedTasks.forEach { m ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(m.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Text(
                                    "${m.missedCount} missed • ${m.completionRate}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                    color = sem.missed
                                )
                            }
                        }
                    }
                }
            }
        }

        // Weekly Discipline Report Generator & History
        item {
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Assessment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Weekly Discipline Report", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "Save a snapshot of your week's performance, strongest/weakest days, and suggestions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { viewModel.generateWeeklyReport() },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Generate This Week's Report") }

                    weeklyReports.take(5).forEach { r ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${r.weekStartDate} → ${r.weekEndDate}", style = MaterialTheme.typography.labelLarge)
                                    Text(
                                        "${r.overallPercent}%",
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    "Best: ${r.strongestDay} • Weakest: ${r.weakestDay} • Prayers: ${r.prayerPercent}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "Top habit: ${r.mostConsistentHabit} • Most missed: ${r.mostMissedTask}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMini(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column {
        Text(
            value,
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold),
            color = color
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

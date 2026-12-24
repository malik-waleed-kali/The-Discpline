package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetLogEntity
import com.example.domain.AnalyticsEngine
import com.example.domain.DateUtil
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.DisciplineColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.FitnessViewModel

@Composable
fun NutritionAndWeightSection(fitnessViewModel: FitnessViewModel) {
    val settings by fitnessViewModel.settings.collectAsState()
    val waterToday by fitnessViewModel.todayWaterLogs.collectAsState()
    val waterWeek by fitnessViewModel.weekWaterLogs.collectAsState()
    val proteinToday by fitnessViewModel.todayProteinLogs.collectAsState()
    val weights by fitnessViewModel.bodyWeightLogs.collectAsState()

    val waterTotal = waterToday.sumOf { it.amountMl }
    val waterRemaining = (settings.waterTargetMl - waterTotal).coerceAtLeast(0)
    val waterPct = if (settings.waterTargetMl > 0) (waterTotal.toFloat() / settings.waterTargetMl).coerceIn(0f, 1f) else 0f

    val proteinTotal = proteinToday.sumOf { it.grams }
    val proteinRemaining = (settings.proteinTargetGrams - proteinTotal).coerceAtLeast(0)
    val proteinPct = if (settings.proteinTargetGrams > 0) (proteinTotal.toFloat() / settings.proteinTargetGrams).coerceIn(0f, 1f) else 0f

    var customWater by remember { mutableStateOf("") }
    var foodName by remember { mutableStateOf("") }
    var proteinGrams by remember { mutableStateOf("") }
    var weightInput by remember { mutableStateOf("") }
    var weightNote by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Water Tracker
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.WaterDrop, contentDescription = null, tint = DisciplineColors.semantic.dueNow)
                        Text("Water Tracker", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "$waterTotal / ${settings.waterTargetMl} ml",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                        color = DisciplineColors.semantic.dueNow
                    )
                }
                LinearProgressIndicator(
                    progress = { waterPct },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = DisciplineColors.semantic.dueNow,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    if (waterRemaining == 0) "Daily water target reached!" else "$waterRemaining ml remaining today",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(250, 500, 750).forEach { ml ->
                        FilledTonalButton(
                            onClick = { fitnessViewModel.addWater(ml) },
                            modifier = Modifier.weight(1f)
                        ) { Text("+${ml}") }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customWater,
                        onValueChange = { customWater = it.filter(Char::isDigit) },
                        label = { Text("Custom ml") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val ml = customWater.toIntOrNull() ?: return@Button
                            fitnessViewModel.addWater(ml)
                            customWater = ""
                        },
                        enabled = customWater.toIntOrNull()?.let { it > 0 } == true
                    ) { Text("Add") }
                }

                // 7-day weekly water progress mini bars
                val last7 = remember(waterWeek) {
                    val today = DateUtil.todayIso()
                    (6 downTo 0).map { d ->
                        val iso = DateUtil.addDays(today, -d)
                        val sum = waterWeek.filter { it.scheduledDate == iso }.sumOf { it.amountMl }
                        DateUtil.dayOfWeekLetter(iso) to sum
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    last7.forEach { (letter, ml) ->
                        val frac = if (settings.waterTargetMl > 0) (ml.toFloat() / settings.waterTargetMl).coerceIn(0.08f, 1f) else 0.08f
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height((frac * 44).dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (ml >= settings.waterTargetMl) DisciplineColors.semantic.completed
                                        else DisciplineColors.semantic.dueNow.copy(alpha = 0.55f)
                                    )
                            )
                            Text(letter, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Protein Tracker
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Restaurant, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Protein Tracker", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "$proteinTotal / ${settings.proteinTargetGrams} g",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                LinearProgressIndicator(
                    progress = { proteinPct },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Text(
                    if (proteinRemaining == 0) "Daily protein target reached!" else "$proteinRemaining g remaining today",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = foodName,
                        onValueChange = { foodName = it },
                        label = { Text("Food") },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                    OutlinedTextField(
                        value = proteinGrams,
                        onValueChange = { proteinGrams = it.filter(Char::isDigit) },
                        label = { Text("g") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.7f)
                    )
                    IconButton(
                        onClick = {
                            val g = proteinGrams.toIntOrNull() ?: return@IconButton
                            fitnessViewModel.addProtein(foodName.ifBlank { "Protein entry" }, g)
                            foodName = ""
                            proteinGrams = ""
                        }
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Add protein entry", tint = MaterialTheme.colorScheme.primary)
                    }
                }
                proteinToday.forEach { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(entry.foodName, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text("${entry.grams}g", style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily))
                        IconButton(onClick = { fitnessViewModel.deleteProtein(entry) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete protein entry", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Body Weight Tracker
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.large,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            val unit = settings.weightUnit.label
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.MonitorWeight, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text("Body Weight Check-In ($unit)", style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    "Tracking your weight never automatically changes your nutrition targets.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (weights.size >= 2) {
                    val lineColor = MaterialTheme.colorScheme.primary
                    val displayVals = weights.takeLast(14).map {
                        if (unit == "lb") it.weightKg * 2.20462 else it.weightKg
                    }
                    val minV = displayVals.minOrNull() ?: 0.0
                    val maxV = displayVals.maxOrNull() ?: 1.0
                    val span = (maxV - minV).takeIf { it > 0.01 } ?: 1.0
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .padding(vertical = 8.dp)
                    ) {
                        val path = Path()
                        displayVals.forEachIndexed { idx, v ->
                            val x = (idx.toFloat() / (displayVals.size - 1).coerceAtLeast(1)) * size.width
                            val y = size.height - (((v - minV) / span).toFloat() * size.height)
                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            drawCircle(color = lineColor, radius = 4.dp.toPx(), center = Offset(x, y))
                        }
                        drawPath(path, color = lineColor, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        label = { Text("Weight ($unit)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = weightNote,
                        onValueChange = { weightNote = it },
                        label = { Text("Note") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val parsed = weightInput.toDoubleOrNull() ?: return@Button
                            val kg = if (unit == "lb") parsed / 2.20462 else parsed
                            fitnessViewModel.addBodyWeight(kg, weightNote)
                            weightInput = ""
                            weightNote = ""
                        },
                        enabled = weightInput.toDoubleOrNull()?.let { it > 0.0 } == true
                    ) { Text("Log") }
                }

                weights.takeLast(5).reversed().forEach { w ->
                    val dv = if (unit == "lb") w.weightKg * 2.20462 else w.weightKg
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(DateUtil.formatDisplayDate(w.scheduledDate), style = MaterialTheme.typography.bodyMedium)
                            if (w.note.isNotBlank()) {
                                Text(w.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text("${formatWeight(dv, unit)} $unit", style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily))
                        IconButton(onClick = { fitnessViewModel.deleteBodyWeight(w) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete weight entry", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WorkoutHistorySection(
    sessions: List<WorkoutSessionEntity>,
    setLogs: List<WorkoutSetLogEntity>,
    unit: String
) {
    val prs = remember(setLogs) {
        setLogs.filter { it.isPersonalRecord }.take(10)
    }
    val progressRows = remember(sessions, setLogs) {
        AnalyticsEngine.buildExerciseProgressRows(sessions, setLogs)
    }
    val displayFactor = if (unit == "lb") 2.20462 else 1.0

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Exercise Progress (latest vs previous session)
        if (progressRows.isNotEmpty()) {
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.FitnessCenter, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Exercise Progress", style = MaterialTheme.typography.titleMedium)
                    }
                    progressRows.forEach { row ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    row.exerciseName,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    "${formatWeight(row.latestBestWeightKg * displayFactor, unit)} $unit × ${row.latestBestReps}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            val subText = if (row.previousBestWeightKg != null && row.previousBestReps != null && row.previousDateIso != null) {
                                "Prev (${DateUtil.formatDisplayDate(row.previousDateIso)}): ${formatWeight(row.previousBestWeightKg * displayFactor, unit)} $unit × ${row.previousBestReps} → Latest (${DateUtil.formatDisplayDate(row.latestDateIso)})"
                            } else {
                                "First logged on ${DateUtil.formatDisplayDate(row.latestDateIso)}"
                            }
                            Text(
                                subText,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (prs.isNotEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = DisciplineColors.semantic.gold)
                        Text("Personal Records", style = MaterialTheme.typography.titleMedium)
                    }
                    prs.forEach { pr ->
                        val w = pr.weightKg * displayFactor
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(pr.exerciseNameSnapshot, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${formatWeight(w, unit)} $unit × ${pr.reps}",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold),
                                color = DisciplineColors.semantic.gold
                            )
                        }
                    }
                }
            }
        }

        if (sessions.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Outlined.FitnessCenter,
                title = "No workout history yet",
                subtitle = "Completed training and rest days will appear here with week-over-week progress and personal records."
            )
        } else {
            sessions.forEach { s ->
                val sessionSets = setLogs.filter { it.sessionId == s.id && it.isCompleted }
                val groupedSets = sessionSets.groupBy { it.exerciseNameSnapshot }
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                    tonalElevation = 1.dp,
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
                            Text(s.dayTitleSnapshot, style = MaterialTheme.typography.titleSmall)
                            Text(
                                DateUtil.formatDisplayDate(s.scheduledDate),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            if (s.isRestDay) "Rest & Recovery completed"
                            else "${DateUtil.formatDurationMinutes(s.durationMinutes)} • ${sessionSets.size} sets completed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (groupedSets.isNotEmpty()) {
                            Column(
                                modifier = Modifier.padding(top = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                groupedSets.forEach { (exName, logs) ->
                                    val summary = logs.sortedBy { it.setNumber }.joinToString(", ") {
                                        "${formatWeight(it.weightKg * displayFactor, unit)}×${it.reps}"
                                    }
                                    Text(
                                        "$exName: $summary",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (s.notes.isNotBlank()) {
                            Text(s.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

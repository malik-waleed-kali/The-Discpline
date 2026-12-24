package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ExerciseDefinitionEntity
import com.example.data.local.WorkoutDayPlanEntity
import com.example.domain.AnalyticsEngine
import com.example.domain.DateUtil
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.DisciplineColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.TealPrimary
import com.example.ui.viewmodel.FitnessViewModel
import java.util.Locale

@Composable
fun GymScreen(
    fitnessViewModel: FitnessViewModel
) {
    val haptics = LocalHapticFeedback.current
    val settings by fitnessViewModel.settings.collectAsState()
    val dayPlans by fitnessViewModel.dayPlans.collectAsState()
    val allExercises by fitnessViewModel.allExercises.collectAsState()
    val selectedDay by fitnessViewModel.selectedCycleDay.collectAsState()
    val activeSets by fitnessViewModel.activeSets.collectAsState()
    val checkedRecovery by fitnessViewModel.checkedRecoveryItems.collectAsState()
    val restTimer by fitnessViewModel.restTimer.collectAsState()
    val overloadHints by fitnessViewModel.overloadHints.collectAsState()
    val allSessions by fitnessViewModel.allSessions.collectAsState()
    val allSetLogs by fitnessViewModel.allSetLogs.collectAsState()

    var innerTab by remember { mutableIntStateOf(0) } // 0=Workout, 1=Nutrition, 2=History
    var showAddExercise by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showEditRecovery by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var showStartScheduleDialog by remember { mutableStateOf(false) }
    var editingExercise by remember { mutableStateOf<ExerciseDefinitionEntity?>(null) }

    val todayIso = remember { DateUtil.todayIso() }
    val scheduledTodayCycleDay = remember(settings.workoutScheduleStartDate, settings.workoutScheduleStartDayOfWeek, todayIso) {
        DateUtil.computeWorkoutCycleDay(
            targetDateIso = todayIso,
            startDateIso = settings.workoutScheduleStartDate,
            startDayOfWeek = settings.workoutScheduleStartDayOfWeek
        )
    }
    val currentPlan = dayPlans.find { it.cycleDay == selectedDay }
    val dayExercises = remember(allExercises, selectedDay) {
        allExercises.filter { it.cycleDay == selectedDay }
    }

    LaunchedEffect(selectedDay, dayExercises) {
        fitnessViewModel.ensureActiveSetsForExercises(dayExercises)
        fitnessViewModel.loadOverloadHintsForDay(selectedDay)
    }

    LaunchedEffect(restTimer.completedAlert) {
        if (restTimer.completedAlert) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = if (restTimer.isActive) 112.dp else 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .clip(MaterialTheme.shapes.large)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.gym_focus_banner_1798045655509),
                        contentDescription = "Gym focus abstract banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(Color(0xEE0B1424), Color(0x660F1F38))))
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "GYM & WORKOUT STUDIO",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF8DE3DC)
                        )
                        Column {
                            Text(
                                text = currentPlan?.let { "${it.label}: ${it.title}" } ?: "7-Day Training Split",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                maxLines = 2
                            )
                            val daySuffix = DateUtil.scheduledWeekdayShortForCycleDay(
                                cycleDay = currentPlan?.cycleDay ?: settings.activeWorkoutCycleDay,
                                startDateIso = settings.workoutScheduleStartDate,
                                startDayOfWeek = settings.workoutScheduleStartDayOfWeek
                            )?.let { " • $it" } ?: ""
                            Text(
                                text = "Day ${currentPlan?.cycleDay ?: settings.activeWorkoutCycleDay} of 7$daySuffix • Rest days never count as missed",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFBDD0E2)
                            )
                        }
                    }
                }
            }

            // Inner Segmented Tabs
            item {
                val tabs = listOf("Workout", "Nutrition", "History & PRs")
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = innerTab == idx,
                            onClick = { innerTab = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                            label = { Text(label, maxLines = 1) }
                        )
                    }
                }
            }

            when (innerTab) {
                0 -> {
                    // Schedule Start Day / Date Banner
                    item {
                        WorkoutStartScheduleBanner(
                            settings = settings,
                            dayPlans = dayPlans,
                            todayIso = todayIso,
                            onEditClick = { showStartScheduleDialog = true }
                        )
                    }

                    // Exact 7-Day Split Selector (with mapped weekday when configured)
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            dayPlans.forEach { plan ->
                                val dayShort = DateUtil.scheduledWeekdayShortForCycleDay(
                                    cycleDay = plan.cycleDay,
                                    startDateIso = settings.workoutScheduleStartDate,
                                    startDayOfWeek = settings.workoutScheduleStartDayOfWeek
                                )
                                val isToday = scheduledTodayCycleDay == plan.cycleDay
                                val chipLabel = buildString {
                                    append(plan.label)
                                    if (dayShort != null) append(" • $dayShort")
                                    if (isToday) append(" ★")
                                }
                                FilterChip(
                                    selected = selectedDay == plan.cycleDay,
                                    onClick = { fitnessViewModel.selectCycleDay(plan.cycleDay) },
                                    label = { Text(chipLabel) },
                                    modifier = Modifier.testTag("gym_day_chip_${plan.cycleDay}")
                                )
                            }
                        }
                    }

                    if (currentPlan != null) {
                        if (currentPlan.isRestDay) {
                            // Rest and Recovery Checklist
                            item {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = MaterialTheme.shapes.large,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Outlined.SelfImprovement, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Text("${currentPlan.label} — Rest & Recovery", style = MaterialTheme.typography.titleMedium)
                                        }
                                        Text(
                                            "Recovery days support muscle growth and never count as missed workouts.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }

                            val itemsList = currentPlan.recoveryChecklistText
                                .lines()
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }

                            if (itemsList.isEmpty()) {
                                item {
                                    EmptyStateCard(
                                        icon = Icons.Outlined.SelfImprovement,
                                        title = "Complete Rest Day",
                                        subtitle = "Your workout schedule marks ${currentPlan.label} for complete rest. Optionally add personal recovery notes or stretching items below.",
                                        action = {
                                            Button(onClick = { showEditRecovery = true }) {
                                                Text("Add Recovery Notes")
                                            }
                                        }
                                    )
                                }
                            } else {
                                items(itemsList) { itemText ->
                                    val checked = itemText in checkedRecovery
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = checked,
                                                onCheckedChange = { fitnessViewModel.toggleRecoveryItem(itemText) }
                                            )
                                            Text(itemText, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                                item {
                                    OutlinedButton(
                                        onClick = { showEditRecovery = true },
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text("Edit Recovery Checklist") }
                                }
                            }

                            item {
                                Button(
                                    onClick = { showFinishDialog = true },
                                    modifier = Modifier.fillMaxWidth().height(50.dp)
                                ) {
                                    Icon(Icons.Outlined.CheckCircle, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Log Rest Day Complete")
                                }
                            }
                        } else {
                            // Training Day Configuration Actions
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { showAddExercise = true },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Add Exercise")
                                    }
                                    OutlinedButton(
                                        onClick = { showImportDialog = true },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Outlined.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Import Plan")
                                    }
                                }
                            }

                            if (dayExercises.isEmpty()) {
                                item {
                                    EmptyStateCard(
                                        icon = Icons.Outlined.FitnessCenter,
                                        title = "No exercises listed",
                                        subtitle = "Add or import exercises for ${currentPlan.label} (${currentPlan.title}).",
                                        action = {
                                            Button(onClick = { showImportDialog = true }) {
                                                Text("Import Workout Plan")
                                            }
                                        }
                                    )
                                }
                            } else {
                                // Preserve exact PDF order while showing clean muscle-group section labels
                                val groupedByMuscle = dayExercises.fold(mutableListOf<Pair<String, MutableList<ExerciseDefinitionEntity>>>()) { acc, ex ->
                                    val key = ex.muscleGroup.trim().ifEmpty { "General" }
                                    if (acc.isNotEmpty() && acc.last().first.equals(key, ignoreCase = true)) {
                                        acc.last().second.add(ex)
                                    } else {
                                        acc.add(key to mutableListOf(ex))
                                    }
                                    acc
                                }
                                groupedByMuscle.forEach { (muscleLabel, groupExercises) ->
                                    item(key = "header_${selectedDay}_${muscleLabel}_${groupExercises.first().id}") {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.padding(top = 4.dp)
                                        ) {
                                            Text(
                                                text = muscleLabel.uppercase(Locale.US),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    items(groupExercises, key = { it.id }) { ex ->
                                        val exSets = activeSets.filter { it.exerciseId == ex.id }
                                        val hint = overloadHints[ex.id]
                                        val lastSummary = remember(ex.id, allSessions, allSetLogs) {
                                            AnalyticsEngine.getLastSessionSummary(ex, allSessions, allSetLogs)
                                        }
                                        val unit = settings.weightUnit.label
                                        val displayFactor = if (unit == "lb") 2.20462 else 1.0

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
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.Top
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(ex.name, style = MaterialTheme.typography.titleMedium)
                                                        Text(
                                                            "${ex.muscleGroup} • ${ex.targetSets} × ${ex.targetRepsMin}–${ex.targetRepsMax} reps • Rest ${ex.restSeconds}s",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                        if (ex.instructions.isNotBlank()) {
                                                            Text(
                                                                ex.instructions,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.secondary
                                                            )
                                                        }
                                                    }
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        IconButton(
                                                            onClick = { editingExercise = ex },
                                                            modifier = Modifier.testTag("gym_edit_exercise_${ex.id}")
                                                        ) {
                                                            Icon(
                                                                Icons.Outlined.Edit,
                                                                contentDescription = "Edit ${ex.name}",
                                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                        IconButton(onClick = { fitnessViewModel.deleteExercise(ex) }) {
                                                            Icon(
                                                                Icons.Outlined.DeleteOutline,
                                                                contentDescription = "Remove exercise",
                                                                tint = MaterialTheme.colorScheme.error
                                                            )
                                                        }
                                                    }
                                                }

                                            if (hint != null) {
                                                Surface(
                                                    color = DisciplineColors.semantic.completed.copy(alpha = 0.12f),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(8.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Outlined.TrendingUp,
                                                            contentDescription = null,
                                                            tint = DisciplineColors.semantic.completed,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Text(
                                                            hint.message,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                }
                                            }

                                                // Last Session Progress Card
                                                if (lastSummary != null) {
                                                    val bestDisplayW = lastSummary.bestSet.weightKg * displayFactor
                                                    val setsBreakdown = lastSummary.sets.joinToString(" • ") { s ->
                                                        "S${s.setNumber}: ${formatWeight(s.weightKg * displayFactor, unit)} $unit × ${s.reps}"
                                                    }
                                                    Surface(
                                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                                        ) {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                            ) {
                                                                Icon(
                                                                    Icons.Outlined.History,
                                                                    contentDescription = null,
                                                                    tint = MaterialTheme.colorScheme.primary,
                                                                    modifier = Modifier.size(14.dp)
                                                                )
                                                                Text(
                                                                    "Last time • ${AnalyticsEngine.formatRelativeSessionDate(lastSummary.sessionDateIso, todayIso)}",
                                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                                    color = MaterialTheme.colorScheme.primary
                                                                )
                                                            }
                                                            Text(
                                                                "Best: ${formatWeight(bestDisplayW, unit)} $unit × ${lastSummary.bestSet.reps} reps",
                                                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.SemiBold),
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                            Text(
                                                                setsBreakdown,
                                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }
                                                }

                                                // Set Rows with per-set last-time comparison
                                                exSets.forEach { setEntry ->
                                                    val displayWeight = setEntry.weightKg * displayFactor
                                                    val prevSet = lastSummary?.sets?.find { it.setNumber == setEntry.setNumber }
                                                        ?: lastSummary?.bestSet
                                                    val delta = AnalyticsEngine.compareSetProgress(
                                                        currentWeightKg = setEntry.weightKg,
                                                        currentReps = setEntry.reps,
                                                        previousSet = prevSet,
                                                        unitLabel = unit
                                                    )
                                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Text(
                                                                "S${setEntry.setNumber}",
                                                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                                                modifier = Modifier.width(26.dp),
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                            OutlinedTextField(
                                                                value = if (displayWeight == 0.0) "" else formatWeight(displayWeight, unit),
                                                                onValueChange = { txt ->
                                                                    val parsed = txt.toDoubleOrNull() ?: 0.0
                                                                    val kg = if (unit == "lb") parsed / 2.20462 else parsed
                                                                    fitnessViewModel.updateSetWeight(ex.id, setEntry.setNumber, kg)
                                                                },
                                                                label = { Text(unit) },
                                                                singleLine = true,
                                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                            OutlinedTextField(
                                                                value = if (setEntry.reps == 0) "" else setEntry.reps.toString(),
                                                                onValueChange = { txt ->
                                                                    fitnessViewModel.updateSetReps(ex.id, setEntry.setNumber, txt.toIntOrNull() ?: 0)
                                                                },
                                                                label = { Text("reps") },
                                                                singleLine = true,
                                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                                modifier = Modifier.weight(0.9f)
                                                            )
                                                            IconButton(
                                                                onClick = {
                                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                    fitnessViewModel.toggleSetCompleted(ex.id, setEntry.setNumber)
                                                                }
                                                            ) {
                                                                Icon(
                                                                    imageVector = if (setEntry.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                                                    contentDescription = "Complete set ${setEntry.setNumber}",
                                                                    tint = if (setEntry.isCompleted) DisciplineColors.semantic.completed else MaterialTheme.colorScheme.outline,
                                                                    modifier = Modifier.size(28.dp)
                                                                )
                                                            }
                                                        }
                                                        if (prevSet != null) {
                                                            Row(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .padding(start = 32.dp, end = 8.dp),
                                                                horizontalArrangement = Arrangement.SpaceBetween
                                                            ) {
                                                                Text(
                                                                    "Last: ${formatWeight(prevSet.weightKg * displayFactor, unit)} $unit × ${prevSet.reps}",
                                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                )
                                                                if (delta != null) {
                                                                    Text(
                                                                        delta.label,
                                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                                            fontFamily = MonoFontFamily,
                                                                            fontWeight = if (delta.isImproved) FontWeight.Bold else FontWeight.Normal
                                                                        ),
                                                                        color = when {
                                                                            delta.isImproved -> DisciplineColors.semantic.completed
                                                                            delta.isMatched -> MaterialTheme.colorScheme.onSurfaceVariant
                                                                            else -> MaterialTheme.colorScheme.outline
                                                                        }
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                        }
                                    }
                                }
                                }

                                item {
                                    Button(
                                        onClick = { showFinishDialog = true },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp)
                                            .testTag("gym_finish_workout_button")
                                    ) {
                                        Icon(Icons.Outlined.CheckCircle, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Finish & Save Workout")
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item { NutritionAndWeightSection(fitnessViewModel) }
                }

                2 -> {
                    item { WorkoutHistorySection(allSessions, allSetLogs, settings.weightUnit.label) }
                }
            }
        }

        // Floating Non-Blocking Rest Timer
        AnimatedVisibility(
            visible = restTimer.isActive,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp)
        ) {
            Surface(
                color = NavyDeep,
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Timer, contentDescription = null, tint = Color(0xFF2BB3A9))
                        Column {
                            Text(
                                text = if (restTimer.remainingSeconds == 0) "Rest Done!" else DateUtil.formatCountdown(restTimer.remainingSeconds.toLong()),
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                restTimer.exerciseName,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFBDD0E2),
                                maxLines = 1
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { fitnessViewModel.adjustRestTimer(-15) }) {
                            Text("-15s", color = Color(0xFFBFF0EA))
                        }
                        TextButton(onClick = { fitnessViewModel.adjustRestTimer(15) }) {
                            Text("+15s", color = Color(0xFFBFF0EA))
                        }
                        IconButton(onClick = { fitnessViewModel.togglePauseRestTimer() }) {
                            Icon(
                                if (restTimer.isPaused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause,
                                contentDescription = if (restTimer.isPaused) "Resume rest timer" else "Pause rest timer",
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = { fitnessViewModel.dismissRestTimer() }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Skip rest timer", tint = Color(0xFFBDD0E2))
                        }
                    }
                }
            }
        }
    }

    if (showAddExercise && currentPlan != null) {
        ExerciseEditorDialog(
            title = "Add Exercise",
            confirmLabel = "Add",
            initial = null,
            cycleDay = currentPlan.cycleDay,
            sortOrder = dayExercises.size + 1,
            onDismiss = { showAddExercise = false },
            onSave = { ex ->
                fitnessViewModel.addExercise(ex)
                showAddExercise = false
            }
        )
    }

    editingExercise?.let { currentEx ->
        ExerciseEditorDialog(
            title = "Edit Exercise",
            confirmLabel = "Save",
            initial = currentEx,
            cycleDay = currentEx.cycleDay,
            sortOrder = currentEx.sortOrder,
            onDismiss = { editingExercise = null },
            onSave = { updated ->
                fitnessViewModel.updateExercise(updated)
                editingExercise = null
            }
        )
    }

    if (showImportDialog && currentPlan != null) {
        var raw by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Import ${currentPlan.label} Exercises") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Paste one exercise per line using:\nName | Muscle Group | Sets | Min-Max | RestSec",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = raw,
                        onValueChange = { raw = it },
                        placeholder = { Text("Pull-Ups | Back | 4 | 8-12 | 90\nLateral Raises | Shoulders | 3 | 12-15 | 60") },
                        minLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("Cancel") }
            },
            confirmButton = {
                Button(onClick = {
                    fitnessViewModel.importExercisesFromText(currentPlan.cycleDay, raw)
                    showImportDialog = false
                }, enabled = raw.isNotBlank()) { Text("Save Exercises") }
            }
        )
    }

    if (showEditRecovery && currentPlan != null) {
        var checklistText by remember { mutableStateOf(currentPlan.recoveryChecklistText) }
        AlertDialog(
            onDismissRequest = { showEditRecovery = false },
            title = { Text("Edit Recovery Checklist") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter one recovery instruction per line.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = checklistText,
                        onValueChange = { checklistText = it },
                        minLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditRecovery = false }) { Text("Cancel") }
            },
            confirmButton = {
                Button(onClick = {
                    fitnessViewModel.saveRecoveryChecklist(currentPlan, checklistText)
                    showEditRecovery = false
                }) { Text("Save") }
            }
        )
    }

    if (showStartScheduleDialog) {
        WorkoutStartScheduleDialog(
            settings = settings,
            dayPlans = dayPlans,
            todayIso = todayIso,
            onDismiss = { showStartScheduleDialog = false },
            onSelectStartWeekday = { dow -> fitnessViewModel.setWorkoutStartDayOfWeek(dow) },
            onSelectStartDate = { dateIso -> fitnessViewModel.setWorkoutStartDate(dateIso) },
            onClearSchedule = { fitnessViewModel.clearWorkoutStartSchedule() }
        )
    }

    if (showFinishDialog && currentPlan != null) {
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text(if (currentPlan.isRestDay) "Complete Rest Day?" else "Confirm Workout Complete?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (currentPlan.isRestDay) "Logs your recovery day and advances your training cycle."
                        else "Saves your session, updates personal records, marks Today's Gym Workout task Completed, and updates your Gym habit.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Session notes (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) { Text("Cancel") }
            },
            confirmButton = {
                Button(onClick = {
                    fitnessViewModel.finishWorkout(currentPlan, notes)
                    showFinishDialog = false
                }) { Text("Confirm & Save") }
            }
        )
    }
}

@Composable
private fun ExerciseEditorDialog(
    title: String,
    confirmLabel: String,
    initial: ExerciseDefinitionEntity?,
    cycleDay: Int,
    sortOrder: Int,
    onDismiss: () -> Unit,
    onSave: (ExerciseDefinitionEntity) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var muscle by remember(initial) { mutableStateOf(initial?.muscleGroup ?: "") }
    var setsText by remember(initial) { mutableStateOf((initial?.targetSets ?: 3).toString()) }
    var minRepText by remember(initial) { mutableStateOf((initial?.targetRepsMin ?: 8).toString()) }
    var maxRepText by remember(initial) { mutableStateOf((initial?.targetRepsMax ?: 12).toString()) }
    var restText by remember(initial) { mutableStateOf((initial?.restSeconds ?: 90).toString()) }
    var notes by remember(initial) { mutableStateOf(initial?.instructions ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Exercise name") }, singleLine = true)
                OutlinedTextField(value = muscle, onValueChange = { muscle = it }, label = { Text("Muscle group") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = setsText, onValueChange = { setsText = it.filter(Char::isDigit) }, label = { Text("Sets") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = minRepText, onValueChange = { minRepText = it.filter(Char::isDigit) }, label = { Text("Min") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = maxRepText, onValueChange = { maxRepText = it.filter(Char::isDigit) }, label = { Text("Max") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = restText, onValueChange = { restText = it.filter(Char::isDigit) }, label = { Text("Rest timer (seconds)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Note (optional)") }, singleLine = true)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = {
                    val minR = minRepText.toIntOrNull()?.coerceAtLeast(1) ?: 8
                    val maxR = maxRepText.toIntOrNull()?.coerceAtLeast(minR) ?: minR
                    val entity = (initial ?: ExerciseDefinitionEntity(
                        cycleDay = cycleDay,
                        name = "",
                        muscleGroup = "General",
                        targetSets = 3,
                        targetRepsMin = 8,
                        targetRepsMax = 12,
                        restSeconds = 90,
                        sortOrder = sortOrder
                    )).copy(
                        name = name.trim(),
                        muscleGroup = muscle.trim().ifEmpty { "General" },
                        targetSets = setsText.toIntOrNull()?.coerceIn(1, 15) ?: 3,
                        targetRepsMin = minR,
                        targetRepsMax = maxR,
                        restSeconds = restText.toIntOrNull()?.coerceIn(15, 600) ?: 90,
                        instructions = notes.trim()
                    )
                    onSave(entity)
                },
                enabled = name.isNotBlank()
            ) { Text(confirmLabel) }
        }
    )
}

internal fun formatWeight(value: Double, unit: String): String {
    return if (value % 1.0 == 0.0) value.toInt().toString()
    else String.format(Locale.US, "%.1f", value)
}

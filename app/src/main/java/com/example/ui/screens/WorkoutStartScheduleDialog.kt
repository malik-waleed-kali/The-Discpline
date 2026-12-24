package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.WorkoutDayPlanEntity
import com.example.data.model.UserSettings
import com.example.domain.DateUtil
import java.util.TimeZone

@Composable
fun WorkoutStartScheduleBanner(
    settings: UserSettings,
    dayPlans: List<WorkoutDayPlanEntity>,
    todayIso: String,
    onEditClick: () -> Unit
) {
    val scheduledTodayCycleDay = DateUtil.computeWorkoutCycleDay(
        targetDateIso = todayIso,
        startDateIso = settings.workoutScheduleStartDate,
        startDayOfWeek = settings.workoutScheduleStartDayOfWeek
    )
    val todayPlan = scheduledTodayCycleDay?.let { d -> dayPlans.find { it.cycleDay == d } }

    val titleText = when {
        !settings.workoutScheduleStartDate.isNullOrBlank() ->
            "Starts ${DateUtil.formatDisplayDate(settings.workoutScheduleStartDate)}"
        settings.workoutScheduleStartDayOfWeek != null ->
            "Starts every ${DateUtil.weekdayName(settings.workoutScheduleStartDayOfWeek)}"
        else -> "Set Schedule Start Day or Date"
    }

    val subtitleText = when {
        todayPlan != null ->
            "Today (${DateUtil.dayOfWeekShort(todayIso)}) is ${todayPlan.label}: ${todayPlan.title}"
        else ->
            "Pick Day 1 (e.g. Monday) so Tuesday automatically becomes Day 2"
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.CalendarMonth,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(
                onClick = onEditClick,
                modifier = Modifier.testTag("gym_set_start_day_button")
            ) {
                Text(
                    if (scheduledTodayCycleDay != null) "Change" else "Set Start"
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutStartScheduleDialog(
    settings: UserSettings,
    dayPlans: List<WorkoutDayPlanEntity>,
    todayIso: String,
    onDismiss: () -> Unit,
    onSelectStartWeekday: (Int) -> Unit,
    onSelectStartDate: (String) -> Unit,
    onClearSchedule: () -> Unit
) {
    var selectedModeDate by remember(settings) {
        mutableStateOf(settings.workoutScheduleStartDate)
    }
    var selectedDow by remember(settings) {
        mutableStateOf(settings.workoutScheduleStartDayOfWeek ?: DateUtil.dayOfWeekIndex(todayIso))
    }
    var useExactDate by remember(settings) {
        mutableStateOf(!settings.workoutScheduleStartDate.isNullOrBlank())
    }
    var showDatePicker by remember { mutableStateOf(false) }

    val previewAnchorDow = if (useExactDate && !selectedModeDate.isNullOrBlank()) {
        DateUtil.dayOfWeekIndex(selectedModeDate!!)
    } else {
        selectedDow
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Workout Start Day") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Choose which day or date is Day 1. All 7 days will automatically line up in order.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    "Start by weekday (repeats weekly)",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (0..6).forEach { dow ->
                        FilterChip(
                            selected = !useExactDate && selectedDow == dow,
                            onClick = {
                                useExactDate = false
                                selectedDow = dow
                            },
                            label = { Text(DateUtil.weekdayShort(dow)) },
                            modifier = Modifier.testTag("workout_start_dow_$dow")
                        )
                    }
                }

                HorizontalDivider()

                Text(
                    "Or pick an exact Day 1 start date",
                    style = MaterialTheme.typography.labelLarge
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("workout_pick_start_date_button")
                ) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (!selectedModeDate.isNullOrBlank()) {
                            "Day 1 Date: ${DateUtil.formatDisplayDate(selectedModeDate!!)}"
                        } else {
                            "Choose Start Date"
                        }
                    )
                }

                // Live 7-day mapping preview
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            "Preview Schedule",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        dayPlans.forEach { plan ->
                            val dayShort = DateUtil.weekdayShort(previewAnchorDow + (plan.cycleDay - 1))
                            Text(
                                "${DateUtil.weekdayName(previewAnchorDow + (plan.cycleDay - 1))}: ${plan.label} — ${plan.title}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (settings.workoutScheduleStartDate != null || settings.workoutScheduleStartDayOfWeek != null) {
                    TextButton(
                        onClick = {
                            onClearSchedule()
                            onDismiss()
                        }
                    ) {
                        Text("Switch to Manual Cycle", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (useExactDate && !selectedModeDate.isNullOrBlank()) {
                        onSelectStartDate(selectedModeDate!!)
                    } else {
                        onSelectStartWeekday(selectedDow)
                    }
                    onDismiss()
                },
                modifier = Modifier.testTag("workout_save_start_day_button")
            ) {
                Text("Save Schedule")
            }
        }
    )

    if (showDatePicker) {
        val initialMillis = remember(selectedModeDate) {
            val iso = selectedModeDate ?: todayIso
            DateUtil.parseIso(iso, TimeZone.getTimeZone("UTC")).apply {
                set(java.util.Calendar.HOUR_OF_DAY, 12)
            }.timeInMillis
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedModeDate = DateUtil.todayIso(millis, TimeZone.getTimeZone("UTC"))
                            useExactDate = true
                        }
                        showDatePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.TaskDefinitionEntity
import com.example.data.local.TaskOccurrenceEntity
import com.example.data.model.EditScope
import com.example.data.model.RepeatType
import com.example.data.model.TaskCategory
import com.example.data.model.TaskPriority
import com.example.data.model.TaskSection
import com.example.domain.DateUtil
import com.example.ui.components.AVAILABLE_TASK_ICONS
import com.example.ui.components.NativeTimePickerDialog
import com.example.ui.components.iconForName

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorSheet(
    occurrence: TaskOccurrenceEntity?,
    selectedDate: String,
    use24Hour: Boolean,
    defaultReminderLead: Int,
    onDismiss: () -> Unit,
    onSaveNew: (TaskDefinitionEntity) -> Unit,
    onSaveEdit: (
        updated: TaskOccurrenceEntity,
        scope: EditScope,
        reminderLeadMinutes: Int,
        repeatType: String,
        repeatDaysMask: Int,
        isActive: Boolean
    ) -> Unit
) {
    val isEditing = occurrence != null
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf(occurrence?.titleSnapshot ?: "") }
    var description by remember { mutableStateOf(occurrence?.descriptionSnapshot ?: "") }
    var category by remember { mutableStateOf(occurrence?.categorySnapshot ?: TaskCategory.ROUTINE.name) }
    var section by remember { mutableStateOf(occurrence?.sectionSnapshot ?: TaskSection.EARLY_MORNING.name) }
    var iconName by remember { mutableStateOf(occurrence?.iconSnapshot ?: "check_circle") }
    var startMin by remember { mutableStateOf(occurrence?.scheduledTimeMinutes) }
    var deadlineMin by remember { mutableStateOf(occurrence?.deadlineMinutes) }
    var durationText by remember { mutableStateOf(if ((occurrence?.durationMinutes ?: 0) > 0) occurrence!!.durationMinutes.toString() else "") }
    var reminderText by remember { mutableStateOf(defaultReminderLead.toString()) }
    var priority by remember { mutableStateOf(occurrence?.prioritySnapshot ?: TaskPriority.MEDIUM.name) }
    var repeatType by remember { mutableStateOf(if (isEditing) RepeatType.DAILY.name else RepeatType.DAILY.name) }
    var daysMask by remember { mutableIntStateOf(0b1111111) }
    var isMandatory by remember { mutableStateOf(occurrence?.isMandatorySnapshot ?: false) }
    var isActive by remember { mutableStateOf(true) }
    var notes by remember { mutableStateOf(occurrence?.notes ?: "") }
    var editScope by remember { mutableStateOf(EditScope.TODAY_ONLY) }

    var showStartPicker by remember { mutableStateOf(false) }
    var showDeadlinePicker by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isEditing) "Edit Task" else "New Routine Task",
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Task name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_editor_title_input")
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (optional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Time Block", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskSection.entries.forEach { sec ->
                    FilterChip(
                        selected = section == sec.name,
                        onClick = { section = sec.name },
                        label = { Text(sec.displayName) }
                    )
                }
            }

            Text("Category", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat.name,
                        onClick = { category = cat.name; iconName = cat.defaultIcon },
                        label = { Text(cat.displayName) }
                    )
                }
            }

            Text("Icon", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AVAILABLE_TASK_ICONS.forEach { ic ->
                    val sel = iconName == ic
                    FilterChip(
                        selected = sel,
                        onClick = { iconName = ic },
                        label = {
                            Icon(iconForName(ic), contentDescription = ic)
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedCard(
                    onClick = { showStartPicker = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Start Time", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Outlined.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(DateUtil.formatTime(startMin, use24Hour), style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
                OutlinedCard(
                    onClick = { showDeadlinePicker = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Deadline", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Outlined.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text(DateUtil.formatTime(deadlineMin, use24Hour), style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it.filter { c -> c.isDigit() } },
                    label = { Text("Duration (min)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = reminderText,
                    onValueChange = { reminderText = it.filter { c -> c.isDigit() } },
                    label = { Text("Reminder lead (min)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Priority", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskPriority.entries.forEach { p ->
                    FilterChip(
                        selected = priority == p.name,
                        onClick = { priority = p.name },
                        label = { Text(p.displayName) }
                    )
                }
            }

            Text("Repeat Schedule", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RepeatType.entries.forEach { r ->
                    FilterChip(
                        selected = repeatType == r.name,
                        onClick = { repeatType = r.name },
                        label = { Text(r.displayName) }
                    )
                }
            }

            if (repeatType == RepeatType.CUSTOM_DAYS.name) {
                val labels = listOf("M", "T", "W", "T", "F", "S", "S")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    labels.forEachIndexed { idx, lbl ->
                        val bit = 1 shl idx
                        val selected = (daysMask and bit) != 0
                        FilterChip(
                            selected = selected,
                            onClick = { daysMask = daysMask xor bit },
                            label = { Text(lbl) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Mandatory core task", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = isMandatory, onCheckedChange = { isMandatory = it })
            }

            if (isEditing) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Active in routine", style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = isActive, onCheckedChange = { isActive = it })
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Personal notes") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            if (isEditing) {
                Text("Apply changes to:", style = MaterialTheme.typography.labelLarge)
                EditScope.entries.forEach { sc ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = editScope == sc, onClick = { editScope = sc })
                        Column {
                            Text(sc.displayName, style = MaterialTheme.typography.bodyMedium)
                            Text(sc.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        val trimmed = title.trim()
                        if (trimmed.isEmpty()) return@Button
                        val dur = durationText.toIntOrNull() ?: 0
                        val lead = reminderText.toIntOrNull() ?: defaultReminderLead
                        if (occurrence == null) {
                            onSaveNew(
                                TaskDefinitionEntity(
                                    title = trimmed,
                                    description = description.trim(),
                                    category = category,
                                    section = section,
                                    iconName = iconName,
                                    startTimeMinutes = startMin,
                                    deadlineMinutes = deadlineMin,
                                    durationMinutes = dur,
                                    reminderLeadMinutes = lead,
                                    priority = priority,
                                    repeatType = repeatType,
                                    repeatDaysMask = daysMask,
                                    specificDate = if (repeatType == RepeatType.SPECIFIC_DATE.name) selectedDate else null,
                                    isMandatory = isMandatory,
                                    notes = notes.trim(),
                                    sortOrder = 99,
                                    isActive = true,
                                    validFromDate = selectedDate
                                )
                            )
                        } else {
                            onSaveEdit(
                                occurrence.copy(
                                    titleSnapshot = trimmed,
                                    descriptionSnapshot = description.trim(),
                                    categorySnapshot = category,
                                    sectionSnapshot = section,
                                    iconSnapshot = iconName,
                                    scheduledTimeMinutes = startMin,
                                    deadlineMinutes = deadlineMin,
                                    durationMinutes = dur,
                                    prioritySnapshot = priority,
                                    isMandatorySnapshot = isMandatory,
                                    notes = notes.trim()
                                ),
                                editScope,
                                lead,
                                repeatType,
                                daysMask,
                                isActive
                            )
                        }
                    },
                    enabled = title.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("task_editor_save_button")
                ) {
                    Text(if (isEditing) "Save Changes" else "Add Task")
                }
            }
        }
    }

    if (showStartPicker) {
        NativeTimePickerDialog(
            title = "Start Time",
            initialMinutes = startMin,
            is24Hour = use24Hour,
            allowClear = true,
            onDismiss = { showStartPicker = false },
            onConfirm = { min -> startMin = min; showStartPicker = false }
        )
    }
    if (showDeadlinePicker) {
        NativeTimePickerDialog(
            title = "Deadline",
            initialMinutes = deadlineMin ?: startMin,
            is24Hour = use24Hour,
            allowClear = true,
            onDismiss = { showDeadlinePicker = false },
            onConfirm = { min -> deadlineMin = min; showDeadlinePicker = false }
        )
    }
}

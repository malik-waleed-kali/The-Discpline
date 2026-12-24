package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.TaskOccurrenceEntity
import com.example.data.model.DisplayTaskState
import com.example.data.model.RoutineMode
import com.example.data.model.TaskCategory
import com.example.data.model.TaskPriority
import com.example.data.model.TaskSection
import com.example.data.model.TaskStatus
import com.example.domain.DateUtil
import com.example.domain.TaskStatusEngine
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NativeTimePickerDialog
import com.example.ui.components.PriorityPill
import com.example.ui.components.StatusBadge
import com.example.ui.components.iconForName
import com.example.ui.components.statusColor
import com.example.ui.theme.DisciplineColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SlateBlue
import com.example.ui.theme.TealPrimary
import com.example.ui.viewmodel.DisciplineViewModel
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    viewModel: DisciplineViewModel,
    onOpenSettings: () -> Unit,
    onOpenFocus: (TaskOccurrenceEntity?) -> Unit,
    onOpenPlanning: () -> Unit,
    onOpenGym: () -> Unit,
    onOpenPrayers: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val settings by viewModel.settings.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val nowMin by viewModel.nowTickMinutes.collectAsState()
    val occurrences by viewModel.occurrencesForSelectedDate.collectAsState()
    val routineMode by viewModel.modeForSelectedDate.collectAsState()
    val filter by viewModel.filter.collectAsState()

    val todayIso = DateUtil.todayIso()
    val isToday = selectedDate == todayIso

    var showSearch by remember { mutableStateOf(false) }
    var showFilters by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var editingOccurrence by remember { mutableStateOf<TaskOccurrenceEntity?>(null) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var deletingOccurrence by remember { mutableStateOf<TaskOccurrenceEntity?>(null) }
    var reschedulingOccurrence by remember { mutableStateOf<TaskOccurrenceEntity?>(null) }
    var missReasonOccurrence by remember { mutableStateOf<TaskOccurrenceEntity?>(null) }

    val expandedSections = remember {
        mutableStateMapOf(
            TaskSection.EARLY_MORNING.name to true,
            TaskSection.AFTER_SCHOOL.name to true,
            TaskSection.EVENING.name to true,
            TaskSection.NIGHT.name to true
        )
    }
    val expandedTaskIds = remember { mutableStateMapOf<Long, Boolean>() }

    // Apply non-destructive routine mode filter
    val modeOccurrences = remember(occurrences, routineMode) {
        occurrences.filter { TaskStatusEngine.isVisibleInMode(it, routineMode) }
    }

    val stateMap = remember(modeOccurrences, todayIso, nowMin, settings.dayEndMinutes) {
        modeOccurrences.associate { occ ->
            occ.occurrenceId to TaskStatusEngine.computeDisplayState(occ, todayIso, nowMin, settings.dayEndMinutes)
        }
    }

    val completedCount = modeOccurrences.count { it.status == TaskStatus.COMPLETED.name }
    val totalCount = modeOccurrences.size
    val percent = if (totalCount > 0) (completedCount * 100) / totalCount else 0
    val missedCount = stateMap.values.count { it == DisplayTaskState.MISSED }
    val overdueCount = stateMap.values.count { it == DisplayTaskState.OVERDUE }
    val productiveMinutes = modeOccurrences
        .filter { it.status == TaskStatus.COMPLETED.name }
        .sumOf { it.actualDurationMinutes ?: it.durationMinutes }

    val heroPair = remember(modeOccurrences, todayIso, nowMin, settings.dayEndMinutes) {
        TaskStatusEngine.pickHeroTask(modeOccurrences, todayIso, nowMin, settings.dayEndMinutes)
    }

    val filteredOccurrences = remember(modeOccurrences, filter, stateMap) {
        modeOccurrences.filter { occ ->
            val st = stateMap[occ.occurrenceId] ?: DisplayTaskState.PENDING
            val matchQuery = filter.searchQuery.isBlank() ||
                occ.titleSnapshot.contains(filter.searchQuery, ignoreCase = true) ||
                occ.descriptionSnapshot.contains(filter.searchQuery, ignoreCase = true) ||
                occ.notes.contains(filter.searchQuery, ignoreCase = true)
            val matchStatus = filter.statusFilter == null || st == filter.statusFilter
            val matchCat = filter.categoryFilter == null || occ.categorySnapshot == filter.categoryFilter
            val matchPrio = filter.priorityFilter == null || occ.prioritySnapshot == filter.priorityFilter
            val matchMand = !filter.mandatoryOnly || occ.isMandatorySnapshot
            matchQuery && matchStatus && matchCat && matchPrio && matchMand
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("today_add_task_fab")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Add task")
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
            // 4.1 Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = DateUtil.contextualGreeting(settings.userName, nowMin),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = DateUtil.formatFullDisplayDate(selectedDate),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row {
                            IconButton(
                                onClick = { showSearch = !showSearch },
                                modifier = Modifier.testTag("today_search_button")
                            ) {
                                Icon(
                                    imageVector = if (showSearch) Icons.Outlined.Close else Icons.Outlined.Search,
                                    contentDescription = "Search tasks"
                                )
                            }
                            IconButton(
                                onClick = onOpenPlanning,
                                modifier = Modifier.testTag("today_planning_button")
                            ) {
                                Icon(Icons.Outlined.EventNote, contentDescription = "Daily planning")
                            }
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.testTag("today_settings_button")
                            ) {
                                Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                            }
                        }
                    }

                    // Date navigation bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.shiftDate(-1) },
                                modifier = Modifier.testTag("prev_date_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous day")
                            }
                            Surface(
                                onClick = { showDatePicker = true },
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(10.dp),
                                tonalElevation = 1.dp,
                                modifier = Modifier.testTag("date_picker_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.CalendarToday,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (isToday) "Today • ${DateUtil.formatDisplayDate(selectedDate)}"
                                        else DateUtil.formatDisplayDate(selectedDate),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                            IconButton(
                                onClick = { viewModel.shiftDate(1) },
                                modifier = Modifier.testTag("next_date_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next day")
                            }
                        }
                        if (!isToday) {
                            TextButton(
                                onClick = { viewModel.jumpToToday() },
                                modifier = Modifier.testTag("jump_today_button")
                            ) {
                                Icon(Icons.Outlined.Today, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Today")
                            }
                        }
                    }

                    // Live search field
                    AnimatedVisibility(visible = showSearch) {
                        OutlinedTextField(
                            value = filter.searchQuery,
                            onValueChange = { q -> viewModel.updateFilter { it.copy(searchQuery = q) } },
                            placeholder = { Text("Search tasks or notes...") },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            trailingIcon = {
                                if (filter.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.updateFilter { it.copy(searchQuery = "") } }) {
                                        Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("today_search_input")
                        )
                    }
                }
            }

            // Routine mode selector (Normal / Light / Recovery)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RoutineMode.entries.forEach { mode ->
                        FilterChip(
                            selected = routineMode == mode,
                            onClick = { viewModel.setRoutineMode(mode) },
                            label = { Text(mode.displayName) },
                            modifier = Modifier.testTag("mode_chip_${mode.name.lowercase()}")
                        )
                    }
                    FilterChip(
                        selected = showFilters,
                        onClick = { showFilters = !showFilters },
                        leadingIcon = { Icon(Icons.Outlined.FilterList, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Filters") }
                    )
                }
            }

            // Expandable compact category/priority/mandatory filters
            if (showFilters) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.medium,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Filter by Category", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = filter.categoryFilter == null,
                                    onClick = { viewModel.updateFilter { it.copy(categoryFilter = null) } },
                                    label = { Text("All") }
                                )
                                TaskCategory.entries.forEach { cat ->
                                    FilterChip(
                                        selected = filter.categoryFilter == cat.name,
                                        onClick = {
                                            viewModel.updateFilter {
                                                it.copy(categoryFilter = if (it.categoryFilter == cat.name) null else cat.name)
                                            }
                                        },
                                        label = { Text(cat.displayName) }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TaskPriority.entries.forEach { prio ->
                                    FilterChip(
                                        selected = filter.priorityFilter == prio.name,
                                        onClick = {
                                            viewModel.updateFilter {
                                                it.copy(priorityFilter = if (it.priorityFilter == prio.name) null else prio.name)
                                            }
                                        },
                                        label = { Text("${prio.displayName} priority") }
                                    )
                                }
                                FilterChip(
                                    selected = filter.mandatoryOnly,
                                    onClick = { viewModel.updateFilter { it.copy(mandatoryOnly = !it.mandatoryOnly) } },
                                    label = { Text("Mandatory only") }
                                )
                            }
                        }
                    }
                }
            }

            // 4.2 Daily Progress Card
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
                            CircularProgressRing(percent = percent, size = 78.dp, strokeWidth = 8.dp)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "$completedCount of $totalCount tasks completed",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (routineMode != RoutineMode.NORMAL) {
                                    Text(
                                        text = "${routineMode.displayName}: ${routineMode.subtitle}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    MiniStat("Productive", DateUtil.formatDurationMinutes(productiveMinutes), MaterialTheme.colorScheme.primary)
                                    MiniStat("Overdue", "$overdueCount", DisciplineColors.semantic.overdue)
                                    MiniStat("Missed", "$missedCount", DisciplineColors.semantic.missed)
                                }
                            }
                        }

                        // Tappable status filter chips
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = filter.statusFilter == null,
                                onClick = { viewModel.updateFilter { it.copy(statusFilter = null) } },
                                label = { Text("All ($totalCount)") }
                            )
                            val chips = listOf(
                                DisplayTaskState.COMPLETED to completedCount,
                                DisplayTaskState.DUE_NOW to stateMap.values.count { it == DisplayTaskState.DUE_NOW },
                                DisplayTaskState.OVERDUE to overdueCount,
                                DisplayTaskState.MISSED to missedCount,
                                DisplayTaskState.SKIPPED to stateMap.values.count { it == DisplayTaskState.SKIPPED }
                            )
                            chips.forEach { (st, cnt) ->
                                FilterChip(
                                    selected = filter.statusFilter == st,
                                    onClick = {
                                        viewModel.updateFilter {
                                            it.copy(statusFilter = if (it.statusFilter == st) null else st)
                                        }
                                    },
                                    label = { Text("${st.displayName} ($cnt)") }
                                )
                            }
                        }
                    }
                }
            }

            // 4.3 Right Now / Up Next Hero Card
            if (isToday && heroPair != null) {
                item {
                    val (heroOcc, heroState) = heroPair
                    val delta = TaskStatusEngine.formatRelativeTimeDelta(heroOcc, heroState, nowMin, settings.dayEndMinutes)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.large)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(NavyDeep, SlateBlue, TealPrimary)
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = Color(0x33FFFFFF),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (heroState == DisplayTaskState.OVERDUE) "OVERDUE • ACTION NEEDED"
                                        else if (heroState == DisplayTaskState.DUE_NOW) "RIGHT NOW"
                                        else "UP NEXT",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = delta,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                                    color = if (heroState == DisplayTaskState.OVERDUE) Color(0xFFFFD180) else Color(0xFFBFF0EA)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0x28FFFFFF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = iconForName(heroOcc.iconSnapshot),
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = heroOcc.titleSnapshot,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${DateUtil.formatTime(heroOcc.scheduledTimeMinutes, settings.use24HourFormat)} • ${heroOcc.prioritySnapshot.lowercase().replaceFirstChar { it.uppercase() }} priority",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFD5E4F0)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.setOccurrenceStatus(heroOcc, TaskStatus.COMPLETED)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = NavyDeep
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("hero_complete_button")
                                ) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Complete")
                                }
                                OutlinedButton(
                                    onClick = { reschedulingOccurrence = heroOcc },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier.testTag("hero_reschedule_button")
                                ) {
                                    Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Reschedule")
                                }
                                IconButton(
                                    onClick = { onOpenFocus(heroOcc) },
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0x28FFFFFF))
                                        .testTag("hero_focus_button")
                                ) {
                                    Icon(Icons.Outlined.Timer, contentDescription = "Start Focus Mode", tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // 4.4 Empty state or 4 collapsible sections
            if (filteredOccurrences.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.CheckCircle,
                        title = if (modeOccurrences.isEmpty()) "No tasks scheduled" else "No matching tasks",
                        subtitle = if (modeOccurrences.isEmpty()) "Tap + to add a task for this day."
                        else "Try clearing your search or status filter.",
                        action = if (filter.searchQuery.isNotEmpty() || filter.statusFilter != null || filter.categoryFilter != null) {
                            {
                                TextButton(onClick = { viewModel.updateFilter { TodayFilterState -> com.example.ui.viewmodel.TodayFilterState() } }) {
                                    Text("Clear filters")
                                }
                            }
                        } else null
                    )
                }
            } else {
                TaskSection.entries.forEach { section ->
                    val sectionItems = filteredOccurrences.filter { it.sectionSnapshot == section.name }
                    if (sectionItems.isNotEmpty()) {
                        val isExpanded = expandedSections[section.name] ?: true
                        val secDone = sectionItems.count { it.status == TaskStatus.COMPLETED.name }
                        item(key = "header_${section.name}") {
                            Surface(
                                onClick = { expandedSections[section.name] = !isExpanded },
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("section_header_${section.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = section.displayName.uppercase(),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "$secDone/${sectionItems.size}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                        contentDescription = if (isExpanded) "Collapse ${section.displayName}" else "Expand ${section.displayName}"
                                    )
                                }
                            }
                        }
                        if (isExpanded) {
                            itemsIndexed(
                                items = sectionItems,
                                key = { _, occ -> occ.occurrenceId }
                            ) { index, occ ->
                                val state = stateMap[occ.occurrenceId] ?: DisplayTaskState.PENDING
                                val expanded = expandedTaskIds[occ.occurrenceId] ?: false
                                TaskOccurrenceCard(
                                    occ = occ,
                                    displayState = state,
                                    use24Hour = settings.use24HourFormat,
                                    expanded = expanded,
                                    canMoveUp = index > 0,
                                    canMoveDown = index < sectionItems.lastIndex,
                                    onToggleExpand = { expandedTaskIds[occ.occurrenceId] = !expanded },
                                    onToggleComplete = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        val next = if (occ.status == TaskStatus.COMPLETED.name) TaskStatus.PENDING else TaskStatus.COMPLETED
                                        viewModel.setOccurrenceStatus(occ, next)
                                    },
                                    onSetStatus = { st ->
                                        if (st == TaskStatus.MISSED) missReasonOccurrence = occ
                                        else viewModel.setOccurrenceStatus(occ, st)
                                    },
                                    onEdit = { editingOccurrence = occ },
                                    onReschedule = { reschedulingOccurrence = occ },
                                    onDelete = { deletingOccurrence = occ },
                                    onFocus = { onOpenFocus(occ) },
                                    onOpenLinked = {
                                        if (occ.isGymTaskSnapshot) onOpenGym()
                                        else if (occ.linkedPrayerTypeSnapshot != null) onOpenPrayers()
                                    },
                                    onMoveUp = {
                                        val mutable = sectionItems.toMutableList()
                                        val item = mutable.removeAt(index)
                                        mutable.add(index - 1, item)
                                        viewModel.reorderSection(mutable)
                                    },
                                    onMoveDown = {
                                        val mutable = sectionItems.toMutableList()
                                        val item = mutable.removeAt(index)
                                        mutable.add(index + 1, item)
                                        viewModel.reorderSection(mutable)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = DateUtil.epochMillisFor(selectedDate, 720, TimeZone.getTimeZone("UTC"))
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { ms ->
                        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = ms }
                        val iso = DateUtil.formatIso(
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH) + 1,
                            cal.get(Calendar.DAY_OF_MONTH)
                        )
                        viewModel.selectDate(iso)
                    }
                    showDatePicker = false
                }) { Text("Open Date") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showCreateSheet) {
        TaskEditorSheet(
            occurrence = null,
            selectedDate = selectedDate,
            use24Hour = settings.use24HourFormat,
            defaultReminderLead = settings.defaultReminderLeadMinutes,
            onDismiss = { showCreateSheet = false },
            onSaveNew = { def ->
                viewModel.createTask(def, selectedDate)
                showCreateSheet = false
            },
            onSaveEdit = { _, _, _, _, _, _ -> }
        )
    }

    editingOccurrence?.let { occ ->
        TaskEditorSheet(
            occurrence = occ,
            selectedDate = selectedDate,
            use24Hour = settings.use24HourFormat,
            defaultReminderLead = settings.defaultReminderLeadMinutes,
            onDismiss = { editingOccurrence = null },
            onSaveNew = {},
            onSaveEdit = { updated, scope, lead, repeat, mask, active ->
                viewModel.saveTaskEdit(updated, scope, lead, repeat, mask, active)
                editingOccurrence = null
            }
        )
    }

    reschedulingOccurrence?.let { occ ->
        NativeTimePickerDialog(
            title = "Reschedule ${occ.titleSnapshot}",
            initialMinutes = occ.scheduledTimeMinutes ?: nowMin,
            is24Hour = settings.use24HourFormat,
            allowClear = true,
            onDismiss = { reschedulingOccurrence = null },
            onConfirm = { min ->
                val newDeadline = if (min != null && occ.durationMinutes > 0) (min + occ.durationMinutes).coerceAtMost(1439) else occ.deadlineMinutes
                viewModel.rescheduleOccurrence(occ.occurrenceId, min, newDeadline)
                reschedulingOccurrence = null
            }
        )
    }

    missReasonOccurrence?.let { occ ->
        var reason by remember { mutableStateOf(occ.missedReason ?: "") }
        AlertDialog(
            onDismissRequest = { missReasonOccurrence = null },
            title = { Text("Mark as Missed") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Optionally note why \"${occ.titleSnapshot}\" was missed so Insights can spot patterns.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Reason (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { missReasonOccurrence = null }) { Text("Cancel") }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.setOccurrenceStatus(occ, TaskStatus.MISSED, reason.takeIf { it.isNotBlank() })
                    missReasonOccurrence = null
                }) { Text("Save Missed") }
            }
        )
    }

    deletingOccurrence?.let { occ ->
        AlertDialog(
            onDismissRequest = { deletingOccurrence = null },
            title = { Text("Delete Task") },
            text = {
                Text("Are you sure you want to delete this task?\n\nChoose whether to remove only this date's occurrence or permanently delete the recurring task definition (past history remains safe).")
            },
            dismissButton = {
                TextButton(onClick = { deletingOccurrence = null }) { Text("Cancel") }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = {
                        viewModel.removeOccurrenceOnly(occ)
                        deletingOccurrence = null
                    }) { Text("Today Only") }
                    TextButton(onClick = {
                        viewModel.deleteTaskDefinition(occ)
                        deletingOccurrence = null
                    }) { Text("Delete Recurring", color = MaterialTheme.colorScheme.error) }
                }
            }
        )
    }
}

@Composable
private fun MiniStat(label: String, value: String, color: Color) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TaskOccurrenceCard(
    occ: TaskOccurrenceEntity,
    displayState: DisplayTaskState,
    use24Hour: Boolean,
    expanded: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onToggleExpand: () -> Unit,
    onToggleComplete: () -> Unit,
    onSetStatus: (TaskStatus) -> Unit,
    onEdit: () -> Unit,
    onReschedule: () -> Unit,
    onDelete: () -> Unit,
    onFocus: () -> Unit,
    onOpenLinked: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    val isDone = displayState == DisplayTaskState.COMPLETED
    val accent = statusColor(displayState)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = if (expanded) 2.dp else 0.5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleExpand() }
            .testTag("task_card_${occ.occurrenceId}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleComplete,
                    modifier = Modifier.testTag("task_toggle_${occ.occurrenceId}")
                ) {
                    Icon(
                        imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (isDone) "Mark ${occ.titleSnapshot} pending" else "Complete ${occ.titleSnapshot}",
                        tint = if (isDone) DisciplineColors.semantic.completed else accent,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = iconForName(occ.iconSnapshot),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = occ.titleSnapshot,
                            style = MaterialTheme.typography.titleMedium.copy(
                                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (occ.scheduledTimeMinutes != null) {
                            Text(
                                text = DateUtil.formatTime(occ.scheduledTimeMinutes, use24Hour),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (occ.durationMinutes > 0) {
                            Text(
                                text = DateUtil.formatDurationMinutes(occ.durationMinutes),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (occ.isAdjusted) {
                            Text(
                                text = "Adjusted",
                                style = MaterialTheme.typography.labelSmall,
                                color = DisciplineColors.semantic.dueNow
                            )
                        }
                        PriorityPill(occ.prioritySnapshot)
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    StatusBadge(displayState, compact = true)
                    if (occ.isMandatorySnapshot) {
                        Text(
                            text = "Core",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 10.dp, top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    if (occ.descriptionSnapshot.isNotBlank()) {
                        Text(occ.descriptionSnapshot, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (occ.notes.isNotBlank()) {
                        Text("Note: ${occ.notes}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (occ.missedReason != null) {
                        Text("Missed reason: ${occ.missedReason}", style = MaterialTheme.typography.bodySmall, color = DisciplineColors.semantic.missed)
                    }

                    // Quick status actions
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = occ.status == TaskStatus.COMPLETED.name,
                            onClick = { onSetStatus(TaskStatus.COMPLETED) },
                            label = { Text("Complete") }
                        )
                        FilterChip(
                            selected = occ.status == TaskStatus.SKIPPED.name,
                            onClick = { onSetStatus(TaskStatus.SKIPPED) },
                            label = { Text("Skip") }
                        )
                        FilterChip(
                            selected = occ.status == TaskStatus.MISSED.name,
                            onClick = { onSetStatus(TaskStatus.MISSED) },
                            label = { Text("Miss") }
                        )
                        FilterChip(
                            selected = occ.status == TaskStatus.PENDING.name,
                            onClick = { onSetStatus(TaskStatus.PENDING) },
                            label = { Text("Pending") }
                        )
                    }

                    // Secondary actions row (all 48dp touch targets)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row {
                            IconButton(onClick = onEdit) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit task")
                            }
                            IconButton(onClick = onReschedule) {
                                Icon(Icons.Outlined.Schedule, contentDescription = "Reschedule task")
                            }
                            IconButton(onClick = onFocus) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Focus on task")
                            }
                            if (occ.isGymTaskSnapshot) {
                                IconButton(onClick = onOpenLinked) {
                                    Icon(Icons.Outlined.FitnessCenter, contentDescription = "Open Gym Studio")
                                }
                            } else if (occ.linkedPrayerTypeSnapshot != null) {
                                IconButton(onClick = onOpenLinked) {
                                    Icon(Icons.Outlined.Mosque, contentDescription = "Open Prayer Tracker")
                                }
                            }
                        }
                        Row {
                            IconButton(onClick = onMoveUp, enabled = canMoveUp) {
                                Icon(Icons.Outlined.ArrowUpward, contentDescription = "Move up")
                            }
                            IconButton(onClick = onMoveDown, enabled = canMoveDown) {
                                Icon(Icons.Outlined.ArrowDownward, contentDescription = "Move down")
                            }
                            IconButton(onClick = onDelete) {
                                Icon(
                                    Icons.Outlined.DeleteOutline,
                                    contentDescription = "Delete task",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

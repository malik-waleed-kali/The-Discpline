package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.data.model.DisplayTaskState
import com.example.data.model.PrayerCalcMethod
import com.example.data.model.PrayerType
import com.example.data.model.TaskStatus
import com.example.domain.DateUtil
import com.example.ui.components.NativeTimePickerDialog
import com.example.ui.components.StatusBadge
import com.example.ui.theme.DisciplineColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.DisciplineViewModel

@Composable
fun PrayersScreen(
    viewModel: DisciplineViewModel
) {
    val haptics = LocalHapticFeedback.current
    val settings by viewModel.settings.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val prayers by viewModel.prayersForSelectedDate.collectAsState()
    val occurrences by viewModel.occurrencesForSelectedDate.collectAsState()
    val nowMillis by viewModel.nowTickMillis.collectAsState()

    var editingPrayerTime by remember { mutableStateOf<PrayerType?>(null) }
    var showCalcDialog by remember { mutableStateOf(false) }

    val prayerMap = remember(prayers) { prayers.associateBy { it.prayerType } }
    val fardCompleted = PrayerType.entries.filter { it.isFard }.count {
        prayerMap[it.name]?.status == TaskStatus.COMPLETED.name
    }
    val totalCompleted = PrayerType.entries.count {
        prayerMap[it.name]?.status == TaskStatus.COMPLETED.name
    }

    // Live countdown to next configured prayer
    val nowSecondsOfDay = remember(nowMillis) {
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = nowMillis }
        cal.get(java.util.Calendar.HOUR_OF_DAY) * 3600 +
            cal.get(java.util.Calendar.MINUTE) * 60 +
            cal.get(java.util.Calendar.SECOND)
    }
    val nextPrayerPair = remember(settings, nowSecondsOfDay) {
        val configured = PrayerType.entries.mapNotNull { p ->
            settings.manualPrayerTime(p)?.let { min -> p to (min * 60) }
        }.sortedBy { it.second }
        configured.firstOrNull { it.second > nowSecondsOfDay }
            ?: configured.firstOrNull()?.let { it.first to (it.second + 86400) }
    }

    val spiritualTasks = remember(occurrences) {
        occurrences.filter {
            it.categorySnapshot == "SPIRITUAL" && it.linkedPrayerTypeSnapshot == null
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Serenity Hero Banner with Next Prayer Countdown
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .clip(MaterialTheme.shapes.large)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.prayer_serenity_banner_1798045654911),
                    contentDescription = "Serene twilight geometric arch banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x330B1424), Color(0xDD0F1F38))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PRAYER TRACKER",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFBFF0EA)
                        )
                        Surface(
                            color = Color(0x33FFFFFF),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "$fardCompleted/5 Fard • $totalCompleted/6 Total",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Column {
                        if (nextPrayerPair != null) {
                            val (nextP, targetSec) = nextPrayerPair
                            val rem = (targetSec - nowSecondsOfDay).toLong().coerceAtLeast(0)
                            Text(
                                text = "Next: ${nextP.displayName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFD5E4F0)
                            )
                            Text(
                                text = DateUtil.formatCountdown(rem),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "Configured for ${DateUtil.formatTime(settings.manualPrayerTime(nextP), settings.use24HourFormat)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFB5CCE0)
                            )
                        } else {
                            Text(
                                text = "Set your prayer times",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text(
                                text = "Tap the clock icon on any prayer below or use offline calculation.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD5E4F0)
                            )
                        }
                    }
                }
            }
        }

        // Daily Prayer Score & Calculation Action
        item {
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Daily Prayer Score", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${(fardCompleted * 20)}% obligatory • Synced with Today",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = { showCalcDialog = true },
                            modifier = Modifier.testTag("prayer_calc_button")
                        ) {
                            Icon(Icons.Outlined.Calculate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Calculate")
                        }
                    }
                    LinearProgressIndicator(
                        progress = { fardCompleted / 5f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = DisciplineColors.semantic.completed,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        // Six Prayers (Tahajjud + 5 Fard)
        items(PrayerType.entries, key = { it.name }) { prayer ->
            val rec = prayerMap[prayer.name]
            val isCompleted = rec?.status == TaskStatus.COMPLETED.name
            val configuredMin = settings.manualPrayerTime(prayer) ?: rec?.scheduledTimeMinutes
            val displayState = when (rec?.status) {
                TaskStatus.COMPLETED.name -> DisplayTaskState.COMPLETED
                TaskStatus.MISSED.name -> DisplayTaskState.MISSED
                TaskStatus.SKIPPED.name -> DisplayTaskState.SKIPPED
                else -> if (nextPrayerPair?.first == prayer) DisplayTaskState.DUE_NOW else DisplayTaskState.PENDING
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium,
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prayer_card_${prayer.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            val next = if (isCompleted) TaskStatus.PENDING else TaskStatus.COMPLETED
                            viewModel.setPrayerStatus(prayer, next, selectedDate)
                        },
                        modifier = Modifier.testTag("prayer_toggle_${prayer.name.lowercase()}")
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = "Mark ${prayer.displayName} prayer",
                            tint = if (isCompleted) DisciplineColors.semantic.completed else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(prayer.displayName, style = MaterialTheme.typography.titleMedium)
                            if (prayer.isFard) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        "Fard",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            } else {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        "Optional",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (configuredMin != null) DateUtil.formatTime(configuredMin, settings.use24HourFormat)
                            else "Time not configured",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusBadge(displayState, compact = true)
                    IconButton(onClick = { editingPrayerTime = prayer }) {
                        Icon(Icons.Outlined.Schedule, contentDescription = "Configure ${prayer.displayName} time")
                    }
                }
            }
        }

        // Spiritual Habits (Quran, Wazaif, Surahs)
        if (spiritualTasks.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text("Spiritual Habits & Surahs", style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    "Personal, calm tracking synced directly with your Today routine.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(spiritualTasks, key = { it.occurrenceId }) { occ ->
                val done = occ.status == TaskStatus.COMPLETED.name
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            val next = if (done) TaskStatus.PENDING else TaskStatus.COMPLETED
                            viewModel.setOccurrenceStatus(occ, next)
                        }) {
                            Icon(
                                imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = "Toggle ${occ.titleSnapshot}",
                                tint = if (done) DisciplineColors.semantic.completed else MaterialTheme.colorScheme.outline
                            )
                        }
                        Icon(Icons.Outlined.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(occ.titleSnapshot, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        if (done) {
                            StatusBadge(DisplayTaskState.COMPLETED, compact = true)
                        }
                    }
                }
            }
        }
    }

    editingPrayerTime?.let { prayer ->
        NativeTimePickerDialog(
            title = "${prayer.displayName} Time",
            initialMinutes = settings.manualPrayerTime(prayer),
            is24Hour = settings.use24HourFormat,
            allowClear = true,
            onDismiss = { editingPrayerTime = null },
            onConfirm = { min ->
                viewModel.setPrayerTime(prayer, min)
                editingPrayerTime = null
            }
        )
    }

    if (showCalcDialog) {
        var latText by remember { mutableStateOf(if (settings.prayerLatitude != 0.0) settings.prayerLatitude.toString() else "33.6844") }
        var lngText by remember { mutableStateOf(if (settings.prayerLongitude != 0.0) settings.prayerLongitude.toString() else "73.0479") }
        var method by remember { mutableStateOf(settings.prayerCalcMethod) }
        AlertDialog(
            onDismissRequest = { showCalcDialog = false },
            title = { Text("Offline Prayer Calculator") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Calculates prayer times completely offline using solar angles. Your existing times only change when you tap Apply.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = latText,
                            onValueChange = { latText = it },
                            label = { Text("Latitude") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = lngText,
                            onValueChange = { lngText = it },
                            label = { Text("Longitude") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text("Calculation Method", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PrayerCalcMethod.entries.forEach { m ->
                            FilterChip(
                                selected = method == m,
                                onClick = { method = m },
                                label = { Text(m.displayName.take(16)) }
                            )
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showCalcDialog = false }) { Text("Cancel") }
            },
            confirmButton = {
                Button(onClick = {
                    val lat = latText.toDoubleOrNull()?.coerceIn(-66.0, 66.0) ?: return@Button
                    val lng = lngText.toDoubleOrNull()?.coerceIn(-180.0, 180.0) ?: return@Button
                    viewModel.applyOfflinePrayerCalculation(lat, lng, method)
                    showCalcDialog = false
                }) { Text("Apply Times") }
            }
        )
    }
}

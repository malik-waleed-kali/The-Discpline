package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.PrayerType
import com.example.data.model.TaskStatus
import com.example.domain.DateUtil
import com.example.ui.theme.DisciplineColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.viewmodel.DisciplineViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: DisciplineViewModel,
    onOpenDateInToday: (String) -> Unit
) {
    val monthYear by viewModel.calendarMonth.collectAsState()
    val monthOccs by viewModel.calendarMonthOccurrences.collectAsState()
    val monthPrayers by viewModel.calendarMonthPrayers.collectAsState()
    val allReviews by viewModel.allReviews.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val reviewForSelected by viewModel.reviewForSelectedDate.collectAsState()
    val sem = DisciplineColors.semantic

    val (year, month) = monthYear
    val todayIso = DateUtil.todayIso()
    var summaryDate by remember { mutableStateOf<String?>(null) }

    val occByDate = remember(monthOccs) { monthOccs.groupBy { it.scheduledDate } }
    val prayersByDate = remember(monthPrayers) { monthPrayers.groupBy { it.scheduledDate } }
    val reviewByDate = remember(allReviews) { allReviews.associateBy { it.date } }

    // Daily reflection form state synced with selected date
    var rating by remember(reviewForSelected, selectedDate) { mutableIntStateOf(reviewForSelected?.rating ?: 3) }
    var wentWell by remember(reviewForSelected, selectedDate) { mutableStateOf(reviewForSelected?.wentWell ?: "") }
    var improve by remember(reviewForSelected, selectedDate) { mutableStateOf(reviewForSelected?.improveTomorrow ?: "") }
    var notes by remember(reviewForSelected, selectedDate) { mutableStateOf(reviewForSelected?.personalNotes ?: "") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Calendar & History", style = MaterialTheme.typography.headlineMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.shiftCalendarMonth(-1) }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month")
                    }
                    IconButton(onClick = { viewModel.shiftCalendarMonth(1) }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month")
                    }
                }
            }
            Text(
                DateUtil.formatMonthYear(year, month),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Responsive 7-Column Calendar Card
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val headers = listOf("M", "T", "W", "T", "F", "S", "S")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        headers.forEach { h ->
                            Text(
                                text = h,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    val firstIso = DateUtil.formatIso(year, month, 1)
                    val leadingEmpty = DateUtil.dayOfWeekIndex(firstIso) // Mon=0
                    val daysCount = DateUtil.daysInMonth(year, month)
                    val totalCells = ((leadingEmpty + daysCount + 6) / 7) * 7

                    for (week in 0 until (totalCells / 7)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (dow in 0..6) {
                                val cellIdx = week * 7 + dow
                                val dayNum = cellIdx - leadingEmpty + 1
                                if (dayNum in 1..daysCount) {
                                    val iso = DateUtil.formatIso(year, month, dayNum)
                                    val dayOccs = occByDate[iso].orEmpty()
                                    val done = dayOccs.count { it.status == TaskStatus.COMPLETED.name }
                                    val pct = if (dayOccs.isNotEmpty()) (done * 100) / dayOccs.size else null
                                    val isToday = iso == todayIso
                                    val dotColor = when {
                                        pct == null -> Color.Transparent
                                        pct >= 80 -> sem.completed
                                        pct >= 50 -> sem.overdue
                                        else -> sem.missed
                                    }
                                    val bgColor = when {
                                        pct == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                        pct >= 80 -> sem.completed.copy(alpha = 0.16f)
                                        pct >= 50 -> sem.overdue.copy(alpha = 0.16f)
                                        else -> sem.missed.copy(alpha = 0.15f)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(bgColor)
                                            .then(
                                                if (isToday) Modifier.border(1.8.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                                                else Modifier
                                            )
                                            .clickable {
                                                viewModel.selectDate(iso)
                                                summaryDate = iso
                                            }
                                            .semantics {
                                                contentDescription = "${DateUtil.formatDisplayDate(iso)}: ${pct?.let { "$it percent complete" } ?: "no records"}"
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = dayNum.toString(),
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontFamily = MonoFontFamily,
                                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (pct != null) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(dotColor)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                }
                            }
                        }
                    }

                    // Legend
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        LegendDot(sem.completed, "80%+")
                        LegendDot(sem.overdue, "50–79%")
                        LegendDot(sem.missed, "<50%")
                    }
                }
            }
        }

        // Daily Reflection & Self-Improvement Editor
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("Daily Reflection", style = MaterialTheme.typography.titleMedium)
                            Text(
                                DateUtil.formatDisplayDate(selectedDate),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Day rating", style = MaterialTheme.typography.bodyMedium)
                        Row {
                            (1..5).forEach { star ->
                                IconButton(onClick = { rating = star }) {
                                    Icon(
                                        imageVector = if (star <= rating) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                        contentDescription = "Rate $star stars",
                                        tint = if (star <= rating) sem.gold else MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = wentWell,
                        onValueChange = { wentWell = it },
                        label = { Text("What went well?") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = improve,
                        onValueChange = { improve = it },
                        label = { Text("What should improve tomorrow?") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Personal notes (private, local only)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { viewModel.saveDailyReview(selectedDate, rating, wentWell, improve, notes) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Reflection")
                    }
                }
            }
        }
    }

    summaryDate?.let { dateIso ->
        val dayOccs = occByDate[dateIso].orEmpty()
        val done = dayOccs.count { it.status == TaskStatus.COMPLETED.name }
        val missed = dayOccs.count { it.status == TaskStatus.MISSED.name }
        val skipped = dayOccs.count { it.status == TaskStatus.SKIPPED.name }
        val pct = if (dayOccs.isNotEmpty()) (done * 100) / dayOccs.size else 0
        val fardSet = PrayerType.entries.filter { it.isFard }.map { it.name }.toSet()
        val dayPrayers = prayersByDate[dateIso].orEmpty().filter { it.prayerType in fardSet }
        val prayerDone = dayPrayers.count { it.status == TaskStatus.COMPLETED.name }
        val savedRev = reviewByDate[dateIso]

        ModalBottomSheet(
            onDismissRequest = { summaryDate = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(DateUtil.formatFullDisplayDate(dateIso), style = MaterialTheme.typography.titleLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Completion: $pct%", style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily), color = MaterialTheme.colorScheme.primary)
                    Text("Prayers: $prayerDone/5", style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily))
                }
                Text(
                    "Total: ${dayOccs.size} • Completed: $done • Missed: $missed • Skipped: $skipped",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (savedRev != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Saved Reflection (${savedRev.rating}/5)", style = MaterialTheme.typography.labelLarge)
                            if (savedRev.wentWell.isNotBlank()) Text("Went well: ${savedRev.wentWell}", style = MaterialTheme.typography.bodySmall)
                            if (savedRev.improveTomorrow.isNotBlank()) Text("Improve: ${savedRev.improveTomorrow}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Button(
                    onClick = {
                        summaryDate = null
                        onOpenDateInToday(dateIso)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Open Date in Today")
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CleanHands
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.DisplayTaskState
import com.example.ui.theme.DisciplineColors
import com.example.ui.theme.MonoFontFamily

fun iconForName(name: String): ImageVector = when (name) {
    "alarm" -> Icons.Outlined.Alarm
    "water_drop" -> Icons.Outlined.WaterDrop
    "mosque" -> Icons.Outlined.Mosque
    "menu_book" -> Icons.Outlined.MenuBook
    "local_drink" -> Icons.Outlined.LocalDrink
    "self_improvement" -> Icons.Outlined.SelfImprovement
    "clean_hands" -> Icons.Outlined.CleanHands
    "auto_awesome" -> Icons.Outlined.AutoAwesome
    "restaurant" -> Icons.Outlined.Restaurant
    "spa" -> Icons.Outlined.Spa
    "school" -> Icons.Outlined.School
    "bedtime" -> Icons.Outlined.Bedtime
    "fitness_center" -> Icons.Outlined.FitnessCenter
    "favorite" -> Icons.Outlined.FavoriteBorder
    else -> Icons.Outlined.CheckCircle
}

val AVAILABLE_TASK_ICONS = listOf(
    "check_circle", "alarm", "mosque", "menu_book", "fitness_center",
    "restaurant", "water_drop", "bedtime", "self_improvement", "school",
    "local_drink", "auto_awesome", "spa", "favorite", "clean_hands"
)

@Composable
fun statusColor(state: DisplayTaskState): Color {
    val s = DisciplineColors.semantic
    return when (state) {
        DisplayTaskState.COMPLETED -> s.completed
        DisplayTaskState.DUE_NOW -> s.dueNow
        DisplayTaskState.OVERDUE -> s.overdue
        DisplayTaskState.MISSED -> s.missed
        DisplayTaskState.SKIPPED -> s.skipped
        DisplayTaskState.UPCOMING, DisplayTaskState.PENDING -> s.pending
    }
}

fun statusIcon(state: DisplayTaskState): ImageVector = when (state) {
    DisplayTaskState.COMPLETED -> Icons.Rounded.CheckCircle
    DisplayTaskState.DUE_NOW -> Icons.Outlined.Schedule
    DisplayTaskState.OVERDUE -> Icons.Outlined.WarningAmber
    DisplayTaskState.MISSED -> Icons.Outlined.Cancel
    DisplayTaskState.SKIPPED -> Icons.Outlined.SkipNext
    DisplayTaskState.UPCOMING, DisplayTaskState.PENDING -> Icons.Outlined.Schedule
}

@Composable
fun StatusBadge(
    state: DisplayTaskState,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val color = statusColor(state)
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (compact) 6.dp else 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = statusIcon(state),
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(if (compact) 12.dp else 14.dp)
            )
            Text(
                text = state.displayName,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = color,
                maxLines = 1
            )
        }
    }
}

@Composable
fun PriorityPill(priority: String, modifier: Modifier = Modifier) {
    val color = when (priority) {
        "HIGH" -> DisciplineColors.semantic.missed
        "LOW" -> DisciplineColors.semantic.pending
        else -> DisciplineColors.semantic.overdue
    }
    val label = when (priority) {
        "HIGH" -> "High"
        "LOW" -> "Low"
        else -> "Med"
    }
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(6.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (priority == "HIGH") {
                Icon(
                    imageVector = Icons.Rounded.PriorityHigh,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(11.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                maxLines = 1
            )
        }
    }
}

@Composable
fun CircularProgressRing(
    percent: Int,
    size: Dp = 84.dp,
    strokeWidth: Dp = 9.dp,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    progressColor: Color = MaterialTheme.colorScheme.primary,
    centerTextColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (percent.coerceIn(0, 100) / 100f) * 360f,
        animationSpec = tween(durationMillis = 550),
        label = "ring_sweep"
    )
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                style = stroke
            )
        }
        Text(
            text = "$percent%",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = centerTextColor
        )
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (action != null) {
                Spacer(modifier = Modifier.height(14.dp))
                action()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NativeTimePickerDialog(
    title: String,
    initialMinutes: Int?,
    is24Hour: Boolean,
    allowClear: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (Int?) -> Unit
) {
    val initH = ((initialMinutes ?: 480) / 60).coerceIn(0, 23)
    val initM = ((initialMinutes ?: 480) % 60).coerceIn(0, 59)
    val state = rememberTimePickerState(
        initialHour = initH,
        initialMinute = initM,
        is24Hour = is24Hour
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TimePicker(state = state)
            }
        },
        dismissButton = {
            Row {
                if (allowClear && initialMinutes != null) {
                    TextButton(onClick = { onConfirm(null) }) {
                        Text("Clear")
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) {
                Text("Set Time")
            }
        }
    )
}

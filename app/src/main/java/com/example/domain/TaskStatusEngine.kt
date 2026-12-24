package com.example.domain

import com.example.data.local.TaskOccurrenceEntity
import com.example.data.model.DisplayTaskState
import com.example.data.model.RoutineMode
import com.example.data.model.TaskStatus

object TaskStatusEngine {

    /**
     * Evaluates the display state of an occurrence according to Part 3 rules:
     * 1. Completed and Skipped are immutable display states.
     * 2. Manually marked Missed stays Missed.
     * 3. For past dates, unresolved Pending tasks are treated as Missed.
     * 4. For today:
     *    - If no start time and no deadline: PENDING (or OVERDUE if past day-end cutoff).
     *    - If before start time: UPCOMING.
     *    - If at/after start time and before effective deadline: DUE_NOW.
     *    - If past effective deadline (deadline, or startTime + duration, or dayEnd): OVERDUE.
     * 5. For future dates: UPCOMING.
     */
    fun computeDisplayState(
        occurrence: TaskOccurrenceEntity,
        todayIso: String = DateUtil.todayIso(),
        nowMinutes: Int = DateUtil.currentMinutesOfDay(),
        dayEndMinutes: Int = 1410
    ): DisplayTaskState {
        return when (occurrence.status) {
            TaskStatus.COMPLETED.name -> DisplayTaskState.COMPLETED
            TaskStatus.SKIPPED.name -> DisplayTaskState.SKIPPED
            TaskStatus.MISSED.name -> DisplayTaskState.MISSED
            else -> computePendingState(occurrence, todayIso, nowMinutes, dayEndMinutes)
        }
    }

    private fun computePendingState(
        occ: TaskOccurrenceEntity,
        todayIso: String,
        nowMinutes: Int,
        dayEndMinutes: Int
    ): DisplayTaskState {
        if (occ.scheduledDate < todayIso) {
            return DisplayTaskState.MISSED
        }
        if (occ.scheduledDate > todayIso) {
            return DisplayTaskState.UPCOMING
        }

        val start = occ.scheduledTimeMinutes
        val effectiveDeadline = when {
            occ.deadlineMinutes != null -> occ.deadlineMinutes
            start != null && occ.durationMinutes > 0 -> (start + occ.durationMinutes).coerceAtMost(1439)
            else -> null
        }

        if (effectiveDeadline != null && nowMinutes > effectiveDeadline) {
            return DisplayTaskState.OVERDUE
        }
        if (start == null && nowMinutes > dayEndMinutes) {
            return DisplayTaskState.OVERDUE
        }
        if (start != null) {
            return if (nowMinutes < start) DisplayTaskState.UPCOMING else DisplayTaskState.DUE_NOW
        }
        return DisplayTaskState.PENDING
    }

    /**
     * Checks whether a stored occurrence should be transitioned from PENDING -> MISSED
     * during background/app-open sweeps. Never changes COMPLETED or SKIPPED tasks.
     */
    fun shouldAutoMarkMissed(
        occ: TaskOccurrenceEntity,
        todayIso: String,
        nowMinutes: Int,
        dayEndMinutes: Int
    ): Boolean {
        if (occ.status != TaskStatus.PENDING.name) return false
        if (occ.isDisabledForDate) return false
        if (occ.scheduledDate < todayIso) return true
        if (occ.scheduledDate == todayIso && nowMinutes >= dayEndMinutes) {
            // Only transition if past configured day-end rule
            return true
        }
        return false
    }

    /**
     * Picks the single most relevant task for the "Right Now / Up Next" hero card.
     * Never returns completed, skipped, or missed tasks.
     */
    fun pickHeroTask(
        occurrences: List<TaskOccurrenceEntity>,
        todayIso: String,
        nowMinutes: Int,
        dayEndMinutes: Int
    ): Pair<TaskOccurrenceEntity, DisplayTaskState>? {
        val active = occurrences
            .filter { !it.isDisabledForDate && it.status == TaskStatus.PENDING.name }
            .map { it to computeDisplayState(it, todayIso, nowMinutes, dayEndMinutes) }

        if (active.isEmpty()) return null

        // Priority: DUE_NOW > earliest OVERDUE > soonest timed UPCOMING > first flexible PENDING/UPCOMING
        active.filter { it.second == DisplayTaskState.DUE_NOW }
            .minByOrNull { it.first.scheduledTimeMinutes ?: it.first.sortOrderSnapshot }
            ?.let { return it }

        active.filter { it.second == DisplayTaskState.OVERDUE }
            .minByOrNull { it.first.deadlineMinutes ?: it.first.scheduledTimeMinutes ?: it.first.sortOrderSnapshot }
            ?.let { return it }

        active.filter { it.first.scheduledTimeMinutes != null && it.second == DisplayTaskState.UPCOMING }
            .minByOrNull { it.first.scheduledTimeMinutes!! }
            ?.let { return it }

        return active.minByOrNull { it.first.sortOrderSnapshot }
    }

    fun formatRelativeTimeDelta(
        occ: TaskOccurrenceEntity,
        displayState: DisplayTaskState,
        nowMinutes: Int,
        dayEndMinutes: Int
    ): String {
        return when (displayState) {
            DisplayTaskState.OVERDUE -> {
                val ref = occ.deadlineMinutes
                    ?: occ.scheduledTimeMinutes?.let { if (occ.durationMinutes > 0) it + occ.durationMinutes else it }
                    ?: dayEndMinutes
                val diff = (nowMinutes - ref).coerceAtLeast(1)
                "Overdue by ${DateUtil.formatDurationMinutes(diff)}"
            }
            DisplayTaskState.DUE_NOW -> {
                val end = occ.deadlineMinutes
                    ?: occ.scheduledTimeMinutes?.let { if (occ.durationMinutes > 0) it + occ.durationMinutes else null }
                if (end != null && end > nowMinutes) {
                    "${DateUtil.formatDurationMinutes(end - nowMinutes)} remaining"
                } else {
                    "Due now"
                }
            }
            DisplayTaskState.UPCOMING -> {
                val start = occ.scheduledTimeMinutes
                if (start != null && start > nowMinutes) {
                    "Starts in ${DateUtil.formatDurationMinutes(start - nowMinutes)}"
                } else {
                    "Upcoming"
                }
            }
            DisplayTaskState.COMPLETED -> "Completed"
            DisplayTaskState.SKIPPED -> "Skipped"
            DisplayTaskState.MISSED -> "Missed"
            DisplayTaskState.PENDING -> "Flexible timing"
        }
    }

    /**
     * Filters occurrences non-destructively for flexible routine modes.
     * Changing the mode never deletes or overwrites the underlying schedule.
     */
    fun isVisibleInMode(occ: TaskOccurrenceEntity, mode: RoutineMode): Boolean {
        return when (mode) {
            RoutineMode.NORMAL -> true
            RoutineMode.LIGHT -> occ.isMandatorySnapshot ||
                occ.linkedPrayerTypeSnapshot != null ||
                occ.prioritySnapshot == "HIGH" ||
                occ.status == TaskStatus.COMPLETED.name
            RoutineMode.RECOVERY -> occ.linkedPrayerTypeSnapshot != null ||
                occ.categorySnapshot == "SLEEP" ||
                occ.categorySnapshot == "NUTRITION" ||
                occ.categorySnapshot == "MINDFULNESS" ||
                occ.categorySnapshot == "HEALTH" ||
                occ.status == TaskStatus.COMPLETED.name
        }
    }
}

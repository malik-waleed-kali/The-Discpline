package com.example.domain

import com.example.data.local.ExerciseDefinitionEntity
import com.example.data.local.FocusSessionEntity
import com.example.data.local.HabitDefinitionEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.PrayerRecordEntity
import com.example.data.local.TaskOccurrenceEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetLogEntity
import com.example.data.model.PrayerType
import com.example.data.model.TaskStatus

data class PeriodStats(
    val periodLabel: String,
    val totalTasks: Int,
    val completedTasks: Int,
    val missedTasks: Int,
    val skippedTasks: Int,
    val pendingTasks: Int,
    val completionPercent: Int,
    val productiveMinutes: Int,
    val prayerCompleted: Int,
    val prayerTotal: Int,
    val prayerPercent: Int,
    val habitPercent: Int,
    val sectionBreakdown: List<SectionStat>,
    val mostMissedTasks: List<MissedTaskStat>,
    val dailySeries: List<DailyPoint>
)

data class SectionStat(
    val sectionName: String,
    val completed: Int,
    val total: Int,
    val percent: Int
)

data class MissedTaskStat(
    val title: String,
    val missedCount: Int,
    val totalCount: Int,
    val completionRate: Int
)

data class DailyPoint(
    val dateIso: String,
    val label: String,
    val percent: Int,
    val completed: Int,
    val total: Int
)

data class HabitSummary(
    val habit: HabitDefinitionEntity,
    val currentStreak: Int,
    val bestStreak: Int,
    val todayCompleted: Boolean,
    val todayStatus: String,
    val last7Days: List<HabitDayCell>,
    val monthlyPercent: Int
)

data class HabitDayCell(
    val dateIso: String,
    val dayLetter: String,
    val status: String, // COMPLETED, SKIPPED, PAUSED, MISSED, PENDING, UNSCHEDULED
    val isScheduled: Boolean
)

data class DisciplineObservation(
    val title: String,
    val message: String,
    val periodLabel: String
)

data class OverloadSuggestion(
    val exerciseName: String,
    val message: String,
    val suggestedWeightKg: Double?
)

data class ExerciseLastSessionSummary(
    val sessionId: Long,
    val sessionDateIso: String,
    val sets: List<WorkoutSetLogEntity>,
    val bestSet: WorkoutSetLogEntity,
    val totalVolumeKg: Double
)

data class SetProgressDelta(
    val label: String,
    val isImproved: Boolean,
    val isMatched: Boolean
)

data class ExerciseProgressRow(
    val exerciseName: String,
    val latestDateIso: String,
    val latestBestWeightKg: Double,
    val latestBestReps: Int,
    val previousDateIso: String?,
    val previousBestWeightKg: Double?,
    val previousBestReps: Int?,
    val sessionCount: Int
)

object AnalyticsEngine {

    fun computePeriodStats(
        label: String,
        occurrences: List<TaskOccurrenceEntity>,
        prayers: List<PrayerRecordEntity>,
        focusSessions: List<FocusSessionEntity>,
        habitSummaries: List<HabitSummary>,
        dateRange: List<String>
    ): PeriodStats {
        val active = occurrences.filter { !it.isDisabledForDate }
        val total = active.size
        val completed = active.count { it.status == TaskStatus.COMPLETED.name }
        val missed = active.count { it.status == TaskStatus.MISSED.name }
        val skipped = active.count { it.status == TaskStatus.SKIPPED.name }
        val pending = active.count { it.status == TaskStatus.PENDING.name }
        val percent = if (total > 0) (completed * 100) / total else 0

        val taskMinutes = active
            .filter { it.status == TaskStatus.COMPLETED.name }
            .sumOf { it.actualDurationMinutes ?: it.durationMinutes }
        val focusMinutes = focusSessions.sumOf { it.actualSeconds / 60 }
        val productiveMinutes = maxOf(taskMinutes, focusMinutes) +
            if (taskMinutes > 0 && focusMinutes > 0) focusMinutes else 0

        val fardTypes = PrayerType.entries.filter { it.isFard }.map { it.name }.toSet()
        val fardRecords = prayers.filter { it.prayerType in fardTypes }
        val prayerCompleted = fardRecords.count { it.status == TaskStatus.COMPLETED.name }
        val prayerTotal = if (fardRecords.isNotEmpty()) fardRecords.size else 0
        val prayerPercent = if (prayerTotal > 0) (prayerCompleted * 100) / prayerTotal else 0

        val habitPercent = if (habitSummaries.isNotEmpty()) {
            habitSummaries.map { it.monthlyPercent }.average().toInt()
        } else 0

        val sectionOrder = listOf("EARLY_MORNING", "AFTER_SCHOOL", "EVENING", "NIGHT")
        val sectionLabels = mapOf(
            "EARLY_MORNING" to "Early Morning",
            "AFTER_SCHOOL" to "After School",
            "EVENING" to "Evening",
            "NIGHT" to "Night"
        )
        val sectionBreakdown = sectionOrder.mapNotNull { key ->
            val list = active.filter { it.sectionSnapshot == key }
            if (list.isEmpty()) null
            else {
                val c = list.count { it.status == TaskStatus.COMPLETED.name }
                SectionStat(sectionLabels[key] ?: key, c, list.size, (c * 100) / list.size)
            }
        }

        val mostMissed = active
            .groupBy { it.titleSnapshot }
            .map { (title, list) ->
                val m = list.count { it.status == TaskStatus.MISSED.name }
                val c = list.count { it.status == TaskStatus.COMPLETED.name }
                MissedTaskStat(title, m, list.size, if (list.isNotEmpty()) (c * 100) / list.size else 0)
            }
            .filter { it.missedCount > 0 || it.completionRate < 100 }
            .sortedWith(compareByDescending<MissedTaskStat> { it.missedCount }.thenBy { it.completionRate })
            .take(5)

        val dailySeries = dateRange.map { date ->
            val list = active.filter { it.scheduledDate == date }
            val c = list.count { it.status == TaskStatus.COMPLETED.name }
            val pct = if (list.isNotEmpty()) (c * 100) / list.size else 0
            DailyPoint(date, DateUtil.dayOfWeekShort(date).take(3), pct, c, list.size)
        }

        return PeriodStats(
            periodLabel = label,
            totalTasks = total,
            completedTasks = completed,
            missedTasks = missed,
            skippedTasks = skipped,
            pendingTasks = pending,
            completionPercent = percent,
            productiveMinutes = productiveMinutes,
            prayerCompleted = prayerCompleted,
            prayerTotal = prayerTotal,
            prayerPercent = prayerPercent,
            habitPercent = habitPercent,
            sectionBreakdown = sectionBreakdown,
            mostMissedTasks = mostMissed,
            dailySeries = dailySeries
        )
    }

    /**
     * Computes streaks respecting repeat schedules, skipped, and paused days.
     * Unscheduled and paused days never break a streak.
     */
    fun computeHabitSummary(
        habit: HabitDefinitionEntity,
        logs: List<HabitLogEntity>,
        todayIso: String,
        breakOnSkipped: Boolean
    ): HabitSummary {
        val byDate = logs.filter { it.habitId == habit.id }.associateBy { it.scheduledDate }
        val isScheduled: (String) -> Boolean = { date ->
            (habit.repeatDaysMask and DateUtil.dayOfWeekBit(date)) != 0
        }

        val last7 = (6 downTo 0).map { delta ->
            val d = DateUtil.addDays(todayIso, -delta)
            val scheduled = isScheduled(d)
            val status = when {
                !scheduled -> "UNSCHEDULED"
                else -> byDate[d]?.status ?: if (d < todayIso) "MISSED" else "PENDING"
            }
            HabitDayCell(d, DateUtil.dayOfWeekLetter(d), status, scheduled)
        }

        // Compute current streak walking backward from today
        var currentStreak = 0
        for (offset in 0..365) {
            val d = DateUtil.addDays(todayIso, -offset)
            if (!isScheduled(d)) continue
            val st = byDate[d]?.status
            when (st) {
                "COMPLETED" -> currentStreak++
                "PAUSED" -> continue
                "SKIPPED" -> if (breakOnSkipped) break else continue
                null -> if (offset == 0) continue else break // don't break streak if today isn't finished yet
                else -> break
            }
        }

        // Compute best streak across recorded window
        val earliest = logs.filter { it.habitId == habit.id }.minOfOrNull { it.scheduledDate } ?: todayIso
        val range = DateUtil.dateRange(earliest, todayIso)
        var best = 0
        var run = 0
        for (d in range) {
            if (!isScheduled(d)) continue
            when (byDate[d]?.status) {
                "COMPLETED" -> {
                    run++
                    if (run > best) best = run
                }
                "PAUSED" -> Unit
                "SKIPPED" -> if (breakOnSkipped) run = 0
                else -> run = 0
            }
        }
        best = maxOf(best, currentStreak)

        // Monthly completion % over last 30 scheduled days (up to today)
        val last30 = (29 downTo 0).map { DateUtil.addDays(todayIso, -it) }.filter(isScheduled)
        val recordedDays = last30.filter { d ->
            val st = byDate[d]?.status
            st != null && st != "PAUSED" && (breakOnSkipped || st != "SKIPPED")
        }
        val completed30 = recordedDays.count { byDate[it]?.status == "COMPLETED" }
        val monthlyPercent = if (recordedDays.isNotEmpty()) (completed30 * 100) / recordedDays.size else 0

        val todayStatus = if (!isScheduled(todayIso)) "UNSCHEDULED" else byDate[todayIso]?.status ?: "PENDING"
        return HabitSummary(
            habit = habit,
            currentStreak = currentStreak,
            bestStreak = maxOf(best, 0),
            todayCompleted = todayStatus == "COMPLETED",
            todayStatus = todayStatus,
            last7Days = last7,
            monthlyPercent = monthlyPercent
        )
    }

    /**
     * Generates strictly data-driven, encouraging observations from actual saved records.
     * Never invents statistics or emits observations without sufficient data.
     */
    fun generateObservations(
        stats: PeriodStats,
        habitSummaries: List<HabitSummary>,
        workoutSessions: List<WorkoutSessionEntity>
    ): List<DisciplineObservation> {
        val list = mutableListOf<DisciplineObservation>()
        val resolvedTasks = stats.completedTasks + stats.missedTasks + stats.skippedTasks
        if (resolvedTasks < 3) {
            return listOf(
                DisciplineObservation(
                    title = "Building Your Baseline",
                    message = "Complete or log a few more routine tasks to unlock personalized insights based on your real history.",
                    periodLabel = stats.periodLabel
                )
            )
        }

        val morning = stats.sectionBreakdown.find { it.sectionName == "Early Morning" }
        if (morning != null && morning.total >= 3) {
            list.add(
                DisciplineObservation(
                    title = "Morning Consistency",
                    message = "You completed ${morning.percent}% (${morning.completed}/${morning.total}) of your Early Morning routine.",
                    periodLabel = stats.periodLabel
                )
            )
        }

        if (stats.sectionBreakdown.size >= 2) {
            val lowest = stats.sectionBreakdown.minByOrNull { it.percent }
            val highest = stats.sectionBreakdown.maxByOrNull { it.percent }
            if (lowest != null && highest != null && lowest.sectionName != highest.sectionName && lowest.total >= 2) {
                list.add(
                    DisciplineObservation(
                        title = "Strongest vs. Toughest Block",
                        message = "${highest.sectionName} leads at ${highest.percent}%. ${lowest.sectionName} has the most room to improve (${lowest.percent}%).",
                        periodLabel = stats.periodLabel
                    )
                )
            }
        }

        val bestStreakHabit = habitSummaries.maxByOrNull { it.currentStreak }
        if (bestStreakHabit != null && bestStreakHabit.currentStreak >= 2) {
            list.add(
                DisciplineObservation(
                    title = "${bestStreakHabit.habit.name} Streak",
                    message = "You maintained your ${bestStreakHabit.habit.name} habit for ${bestStreakHabit.currentStreak} consecutive scheduled days.",
                    periodLabel = "Current streak"
                )
            )
        }

        val topMissed = stats.mostMissedTasks.firstOrNull { it.missedCount >= 2 }
        if (topMissed != null) {
            list.add(
                DisciplineObservation(
                    title = "Scheduling Check-In",
                    message = "\"${topMissed.title}\" was missed ${topMissed.missedCount} times. Consider adjusting its scheduled time or switching to Light Day mode when busy.",
                    periodLabel = stats.periodLabel
                )
            )
        }

        val completedTraining = workoutSessions.count { it.isCompleted && !it.isRestDay }
        if (completedTraining > 0) {
            list.add(
                DisciplineObservation(
                    title = "Training Momentum",
                    message = "You logged $completedTraining completed training session${if (completedTraining == 1) "" else "s"} in your saved history.",
                    periodLabel = "Recent sessions"
                )
            )
        }

        if (stats.prayerTotal >= 5) {
            list.add(
                DisciplineObservation(
                    title = "Prayer Consistency",
                    message = "You completed ${stats.prayerCompleted} of ${stats.prayerTotal} tracked obligatory prayers (${stats.prayerPercent}%).",
                    periodLabel = stats.periodLabel
                )
            )
        }

        return list
    }

    /**
     * Optional progressive overload suggestion based strictly on actual previous logged sets.
     * Never increases prescribed volume automatically.
     */
    fun suggestOverload(
        exercise: ExerciseDefinitionEntity,
        recentCompletedSets: List<WorkoutSetLogEntity>,
        unitLabel: String
    ): OverloadSuggestion? {
        if (recentCompletedSets.isEmpty()) return null
        val lastSessionId = recentCompletedSets.first().sessionId
        val lastSets = recentCompletedSets.filter { it.sessionId == lastSessionId }
        if (lastSets.isEmpty()) return null

        val hitAllSets = lastSets.size >= exercise.targetSets
        val hitTopRep = lastSets.all { it.reps >= exercise.targetRepsMax }
        val maxWeight = lastSets.maxOfOrNull { it.weightKg } ?: 0.0

        return when {
            hitAllSets && hitTopRep && maxWeight > 0.0 -> {
                val increment = if (unitLabel == "lb") 2.27 else 2.5
                OverloadSuggestion(
                    exerciseName = exercise.name,
                    message = "You hit ${exercise.targetRepsMax}+ reps across all target sets last time. Optional: try a small weight increase next session.",
                    suggestedWeightKg = maxWeight + increment
                )
            }
            hitAllSets && lastSets.all { it.reps >= exercise.targetRepsMin } -> {
                OverloadSuggestion(
                    exerciseName = exercise.name,
                    message = "Solid control within ${exercise.targetRepsMin}–${exercise.targetRepsMax} reps. Optional: aim for +1 rep per set at the same weight.",
                    suggestedWeightKg = maxWeight
                )
            }
            else -> null
        }
    }

    /**
     * Finds the most recent completed training session containing [exercise].
     * Prioritizes exact exerciseId matches, then falls back to case-insensitive name matches.
     */
    fun getLastSessionSummary(
        exercise: ExerciseDefinitionEntity,
        sessions: List<WorkoutSessionEntity>,
        setLogs: List<WorkoutSetLogEntity>
    ): ExerciseLastSessionSummary? {
        val trainingSessions = sessions.filter { it.isCompleted && !it.isRestDay }.associateBy { it.id }
        if (trainingSessions.isEmpty()) return null

        val completedLogs = setLogs.filter { it.isCompleted && trainingSessions.containsKey(it.sessionId) }
        val byId = completedLogs.filter { it.exerciseId == exercise.id }
        val matched = if (byId.isNotEmpty()) byId else completedLogs.filter {
            it.exerciseNameSnapshot.equals(exercise.name, ignoreCase = true)
        }
        if (matched.isEmpty()) return null

        val latestGroup = matched
            .groupBy { it.sessionId }
            .entries
            .maxWithOrNull(
                compareBy<Map.Entry<Long, List<WorkoutSetLogEntity>>> { trainingSessions[it.key]?.scheduledDate ?: "" }
                    .thenBy { trainingSessions[it.key]?.startTimestamp ?: 0L }
            ) ?: return null

        val session = trainingSessions[latestGroup.key] ?: return null
        val sortedSets = latestGroup.value.sortedBy { it.setNumber }
        val bestSet = sortedSets.maxWithOrNull(
            compareBy<WorkoutSetLogEntity> { it.weightKg * (1.0 + it.reps / 30.0) }
                .thenBy { it.reps }
        ) ?: return null
        val totalVolume = sortedSets.sumOf { it.weightKg * it.reps }

        return ExerciseLastSessionSummary(
            sessionId = session.id,
            sessionDateIso = session.scheduledDate,
            sets = sortedSets,
            bestSet = bestSet,
            totalVolumeKg = totalVolume
        )
    }

    /** Returns a compact human-readable label comparing [sessionDateIso] to [todayIso]. */
    fun formatRelativeSessionDate(sessionDateIso: String, todayIso: String): String {
        val daysAgo = DateUtil.daysBetween(sessionDateIso, todayIso)
        return when {
            daysAgo == 0 -> "Today (${DateUtil.formatDisplayDate(sessionDateIso)})"
            daysAgo == 1 -> "Yesterday (${DateUtil.formatDisplayDate(sessionDateIso)})"
            daysAgo in 2..13 -> "${daysAgo}d ago (${DateUtil.formatDisplayDate(sessionDateIso)})"
            else -> DateUtil.formatDisplayDate(sessionDateIso)
        }
    }

    /** Compares a set's weight and reps against the previous session's corresponding set. */
    fun compareSetProgress(
        currentWeightKg: Double,
        currentReps: Int,
        previousSet: WorkoutSetLogEntity?,
        unitLabel: String
    ): SetProgressDelta? {
        if (previousSet == null || (currentWeightKg <= 0.0 && currentReps <= 0)) return null
        val displayFactor = if (unitLabel == "lb") 2.20462 else 1.0
        val wDiff = (currentWeightKg - previousSet.weightKg) * displayFactor
        val rDiff = currentReps - previousSet.reps

        val roundedW = kotlin.math.round(wDiff * 10.0) / 10.0
        val wText = if (kotlin.math.abs(roundedW) >= 0.1) {
            val formatted = if (roundedW % 1.0 == 0.0) roundedW.toInt().toString() else String.format(java.util.Locale.US, "%.1f", roundedW)
            "${if (roundedW > 0) "+" else ""}$formatted $unitLabel"
        } else null
        val rText = if (rDiff != 0) "${if (rDiff > 0) "+" else ""}$rDiff rep${if (kotlin.math.abs(rDiff) == 1) "" else "s"}" else null

        return when {
            wText == null && rText == null -> SetProgressDelta("Same as last", isImproved = false, isMatched = true)
            else -> {
                val improved = roundedW > 0.0 || (roundedW == 0.0 && rDiff > 0)
                val label = listOfNotNull(wText, rText).joinToString(", ")
                SetProgressDelta(
                    label = if (improved) "$label ↑" else "$label ↓",
                    isImproved = improved,
                    isMatched = false
                )
            }
        }
    }

    /** Builds week-over-week exercise progress rows across all completed training sessions. */
    fun buildExerciseProgressRows(
        sessions: List<WorkoutSessionEntity>,
        setLogs: List<WorkoutSetLogEntity>
    ): List<ExerciseProgressRow> {
        val trainingSessions = sessions.filter { it.isCompleted && !it.isRestDay }.associateBy { it.id }
        val completed = setLogs.filter { it.isCompleted && trainingSessions.containsKey(it.sessionId) }
        if (completed.isEmpty()) return emptyList()

        return completed
            .groupBy { it.exerciseNameSnapshot.trim() }
            .mapNotNull { (name, logs) ->
                val orderedSessions = logs
                    .groupBy { it.sessionId }
                    .entries
                    .sortedWith(
                        compareByDescending<Map.Entry<Long, List<WorkoutSetLogEntity>>> {
                            trainingSessions[it.key]?.scheduledDate ?: ""
                        }.thenByDescending {
                            trainingSessions[it.key]?.startTimestamp ?: 0L
                        }
                    )
                val latestEntry = orderedSessions.firstOrNull() ?: return@mapNotNull null
                val latestSession = trainingSessions[latestEntry.key] ?: return@mapNotNull null
                val latestBest = latestEntry.value.maxWithOrNull(
                    compareBy<WorkoutSetLogEntity> { it.weightKg * (1.0 + it.reps / 30.0) }.thenBy { it.reps }
                ) ?: return@mapNotNull null

                val prevEntry = orderedSessions.getOrNull(1)
                val prevSession = prevEntry?.let { trainingSessions[it.key] }
                val prevBest = prevEntry?.value?.maxWithOrNull(
                    compareBy<WorkoutSetLogEntity> { it.weightKg * (1.0 + it.reps / 30.0) }.thenBy { it.reps }
                )

                ExerciseProgressRow(
                    exerciseName = name,
                    latestDateIso = latestSession.scheduledDate,
                    latestBestWeightKg = latestBest.weightKg,
                    latestBestReps = latestBest.reps,
                    previousDateIso = prevSession?.scheduledDate,
                    previousBestWeightKg = prevBest?.weightKg,
                    previousBestReps = prevBest?.reps,
                    sessionCount = orderedSessions.size
                )
            }
            .sortedByDescending { it.latestDateIso }
    }
}

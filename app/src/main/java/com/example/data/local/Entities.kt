package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "task_definitions")
data class TaskDefinitionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String,
    val section: String,
    val iconName: String = "check_circle",
    val startTimeMinutes: Int? = null,
    val deadlineMinutes: Int? = null,
    val durationMinutes: Int = 0,
    val reminderLeadMinutes: Int = 10,
    val priority: String = "MEDIUM",
    val repeatType: String = "DAILY",
    val repeatDaysMask: Int = 0b1111111, // Mon=bit0 .. Sun=bit6
    val specificDate: String? = null,
    val isMandatory: Boolean = false,
    val notes: String = "",
    val sortOrder: Int = 0,
    val isActive: Boolean = true,
    val validFromDate: String = "2020-01-01",
    val validUntilDate: String? = null,
    val linkedPrayerType: String? = null,
    val isGymTask: Boolean = false,
    val isDefaultSeeded: Boolean = false
)

@Entity(
    tableName = "task_occurrences",
    indices = [
        Index(value = ["taskId", "scheduledDate"], unique = true),
        Index(value = ["scheduledDate"])
    ]
)
data class TaskOccurrenceEntity(
    @PrimaryKey(autoGenerate = true) val occurrenceId: Long = 0,
    val taskId: Long,
    val scheduledDate: String,
    val scheduledTimeMinutes: Int? = null,
    val deadlineMinutes: Int? = null,
    val durationMinutes: Int = 0,
    val titleSnapshot: String,
    val descriptionSnapshot: String = "",
    val categorySnapshot: String,
    val sectionSnapshot: String,
    val iconSnapshot: String,
    val prioritySnapshot: String,
    val isMandatorySnapshot: Boolean,
    val linkedPrayerTypeSnapshot: String? = null,
    val isGymTaskSnapshot: Boolean = false,
    val status: String = "PENDING",
    val completionTimestamp: Long? = null,
    val statusChangedAt: Long? = null,
    val actualDurationMinutes: Int? = null,
    val notes: String = "",
    val missedReason: String? = null,
    val isAdjusted: Boolean = false,
    val isDisabledForDate: Boolean = false,
    val sortOrderSnapshot: Int = 0
)

@Entity(
    tableName = "prayer_records",
    indices = [
        Index(value = ["prayerType", "scheduledDate"], unique = true),
        Index(value = ["scheduledDate"])
    ]
)
data class PrayerRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val prayerType: String,
    val scheduledDate: String,
    val scheduledTimeMinutes: Int? = null,
    val status: String = "PENDING",
    val completionTimestamp: Long? = null,
    val notes: String = ""
)

@Entity(tableName = "daily_reviews")
data class DailyReviewEntity(
    @PrimaryKey val date: String,
    val rating: Int = 3,
    val wentWell: String = "",
    val improveTomorrow: String = "",
    val personalNotes: String = "",
    val completedCountSnapshot: Int = 0,
    val totalCountSnapshot: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_mode_overrides")
data class DailyModeOverrideEntity(
    @PrimaryKey val date: String,
    val mode: String = "NORMAL",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "workout_day_plans")
data class WorkoutDayPlanEntity(
    @PrimaryKey val cycleDay: Int,
    val label: String,
    val title: String,
    val isRestDay: Boolean,
    val recoveryChecklistText: String = "",
    val isConfiguredByUser: Boolean = false
)

@Entity(
    tableName = "exercise_definitions",
    indices = [Index(value = ["cycleDay"])]
)
data class ExerciseDefinitionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cycleDay: Int,
    val name: String,
    val muscleGroup: String,
    val targetSets: Int,
    val targetRepsMin: Int,
    val targetRepsMax: Int,
    val restSeconds: Int = 90,
    val instructions: String = "",
    val sortOrder: Int = 0
)

@Entity(
    tableName = "workout_sessions",
    indices = [Index(value = ["scheduledDate"])]
)
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cycleDay: Int,
    val dayTitleSnapshot: String,
    val scheduledDate: String,
    val startTimestamp: Long,
    val endTimestamp: Long? = null,
    val durationMinutes: Int = 0,
    val notes: String = "",
    val isCompleted: Boolean = false,
    val isRestDay: Boolean = false,
    val completedRecoveryItemsText: String = ""
)

@Entity(
    tableName = "workout_set_logs",
    indices = [Index(value = ["sessionId"]), Index(value = ["exerciseId"])]
)
data class WorkoutSetLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseId: Long,
    val exerciseNameSnapshot: String,
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int,
    val isCompleted: Boolean = false,
    val isPersonalRecord: Boolean = false,
    val loggedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "water_logs",
    indices = [Index(value = ["scheduledDate"])]
)
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scheduledDate: String,
    val amountMl: Int,
    val loggedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "protein_logs",
    indices = [Index(value = ["scheduledDate"])]
)
data class ProteinLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scheduledDate: String,
    val foodName: String,
    val grams: Int,
    val loggedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "body_weight_logs",
    indices = [Index(value = ["scheduledDate"])]
)
data class BodyWeightLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scheduledDate: String,
    val weightKg: Double,
    val note: String = "",
    val loggedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "habit_definitions")
data class HabitDefinitionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconName: String = "check_circle",
    val linkedMetric: String? = null, // QURAN, PRAYERS, GYM, MEDITATION, WATER, SLEEP, or null for custom
    val repeatDaysMask: Int = 0b1111111,
    val isCustom: Boolean = false,
    val isActive: Boolean = true,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "habit_logs",
    indices = [Index(value = ["habitId", "scheduledDate"], unique = true)]
)
data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val scheduledDate: String,
    val status: String = "PENDING", // PENDING, COMPLETED, SKIPPED, PAUSED, MISSED
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "focus_sessions",
    indices = [Index(value = ["scheduledDate"])]
)
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long? = null,
    val taskTitleSnapshot: String,
    val scheduledDate: String,
    val mode: String = "CUSTOM", // CUSTOM or POMODORO
    val plannedMinutes: Int,
    val actualSeconds: Int,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "weekly_reports")
data class WeeklyReportEntity(
    @PrimaryKey val weekStartDate: String,
    val weekEndDate: String,
    val overallPercent: Int,
    val strongestDay: String,
    val weakestDay: String,
    val mostConsistentHabit: String,
    val mostMissedTask: String,
    val prayerPercent: Int,
    val workoutCount: Int,
    val suggestionsText: String,
    val generatedAt: Long = System.currentTimeMillis()
)

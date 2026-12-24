package com.example.domain

import com.example.data.local.BodyWeightLogEntity
import com.example.data.local.DailyReviewEntity
import com.example.data.local.ExerciseDefinitionEntity
import com.example.data.local.FocusSessionEntity
import com.example.data.local.HabitDefinitionEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.PrayerRecordEntity
import com.example.data.local.ProteinLogEntity
import com.example.data.local.TaskDefinitionEntity
import com.example.data.local.TaskOccurrenceEntity
import com.example.data.local.WaterLogEntity
import com.example.data.local.WeeklyReportEntity
import com.example.data.local.WorkoutDayPlanEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetLogEntity
import com.example.data.model.PrayerCalcMethod
import com.example.data.model.ThemeMode
import com.example.data.model.UserSettings
import com.example.data.model.WeightUnit
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

data class BackupPayload(
    val schemaVersion: Int = CURRENT_VERSION,
    val exportedAt: Long = System.currentTimeMillis(),
    val appName: String = "Personal Discipline Assistant",
    val settings: BackupSettings? = null,
    val taskDefinitions: List<TaskDefinitionEntity> = emptyList(),
    val taskOccurrences: List<TaskOccurrenceEntity> = emptyList(),
    val prayerRecords: List<PrayerRecordEntity> = emptyList(),
    val dailyReviews: List<DailyReviewEntity> = emptyList(),
    val workoutDayPlans: List<WorkoutDayPlanEntity> = emptyList(),
    val exercises: List<ExerciseDefinitionEntity> = emptyList(),
    val workoutSessions: List<WorkoutSessionEntity> = emptyList(),
    val workoutSetLogs: List<WorkoutSetLogEntity> = emptyList(),
    val waterLogs: List<WaterLogEntity> = emptyList(),
    val proteinLogs: List<ProteinLogEntity> = emptyList(),
    val bodyWeightLogs: List<BodyWeightLogEntity> = emptyList(),
    val habits: List<HabitDefinitionEntity> = emptyList(),
    val habitLogs: List<HabitLogEntity> = emptyList(),
    val focusSessions: List<FocusSessionEntity> = emptyList(),
    val weeklyReports: List<WeeklyReportEntity> = emptyList()
) {
    companion object {
        const val CURRENT_VERSION = 1
    }
}

data class BackupSettings(
    val userName: String,
    val themeMode: String,
    val use24HourFormat: Boolean,
    val dayStartMinutes: Int,
    val dayEndMinutes: Int,
    val waterTargetMl: Int,
    val proteinTargetGrams: Int,
    val activeWorkoutCycleDay: Int,
    val workoutScheduleStartDate: String? = null,
    val workoutScheduleStartDayOfWeek: Int? = null,
    val weightUnit: String,
    val prayerCalcMethod: String,
    val prayerTahajjudTime: Int?,
    val prayerFajrTime: Int?,
    val prayerZuhrTime: Int?,
    val prayerAsrTime: Int?,
    val prayerMaghribTime: Int?,
    val prayerIshaTime: Int?
)

data class BackupPreview(
    val payload: BackupPayload,
    val taskDefCount: Int,
    val occurrenceCount: Int,
    val prayerCount: Int,
    val workoutCount: Int,
    val reviewCount: Int,
    val habitCount: Int,
    val duplicateTaskCount: Int
)

sealed class BackupParseResult {
    data class Valid(val preview: BackupPreview) : BackupParseResult()
    data class Invalid(val error: String) : BackupParseResult()
}

data class LegacyBackupPayload(
    val version: Int = 1,
    val tasks: List<LegacyTaskJson> = emptyList(),
    val records: List<LegacyRecordJson> = emptyList(),
    val settings: LegacySettingsJson? = null
)

data class LegacyTaskJson(
    val id: Long,
    val title: String,
    val description: String = "",
    val category: String = "PERSONAL",
    val priority: String = "MEDIUM",
    val startTime: String? = null,
    val deadline: String? = null,
    val durationMinutes: Int = 0,
    val repeatType: String = "DAILY",
    val sortOrder: Int = 0
)

data class LegacyRecordJson(
    val taskId: Long,
    val date: String,
    val status: String = "PENDING",
    val completedAt: Long = 0L
)

data class LegacySettingsJson(
    val userName: String = "",
    val is24HourFormat: Boolean = false,
    val fajrTime: String? = null,
    val zuhrTime: String? = null,
    val asrTime: String? = null,
    val maghribTime: String? = null,
    val ishaTime: String? = null
)

object BackupManager {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(BackupPayload::class.java).indent("  ")
    private val legacyAdapter = moshi.adapter(LegacyBackupPayload::class.java)

    fun exportToJson(payload: BackupPayload): String = adapter.toJson(payload)

    fun settingsToBackup(s: UserSettings): BackupSettings = BackupSettings(
        userName = s.userName,
        themeMode = s.themeMode.name,
        use24HourFormat = s.use24HourFormat,
        dayStartMinutes = s.dayStartMinutes,
        dayEndMinutes = s.dayEndMinutes,
        waterTargetMl = s.waterTargetMl,
        proteinTargetGrams = s.proteinTargetGrams,
        activeWorkoutCycleDay = s.activeWorkoutCycleDay,
        workoutScheduleStartDate = s.workoutScheduleStartDate,
        workoutScheduleStartDayOfWeek = s.workoutScheduleStartDayOfWeek,
        weightUnit = s.weightUnit.name,
        prayerCalcMethod = s.prayerCalcMethod.name,
        prayerTahajjudTime = s.prayerTahajjudTime,
        prayerFajrTime = s.prayerFajrTime,
        prayerZuhrTime = s.prayerZuhrTime,
        prayerAsrTime = s.prayerAsrTime,
        prayerMaghribTime = s.prayerMaghribTime,
        prayerIshaTime = s.prayerIshaTime
    )

    fun applyBackupSettings(existing: UserSettings, b: BackupSettings): UserSettings = existing.copy(
        userName = b.userName,
        themeMode = runCatching { ThemeMode.valueOf(b.themeMode) }.getOrDefault(existing.themeMode),
        use24HourFormat = b.use24HourFormat,
        dayStartMinutes = b.dayStartMinutes,
        dayEndMinutes = b.dayEndMinutes,
        waterTargetMl = b.waterTargetMl.coerceAtLeast(250),
        proteinTargetGrams = b.proteinTargetGrams.coerceAtLeast(10),
        activeWorkoutCycleDay = b.activeWorkoutCycleDay.coerceIn(1, 7),
        workoutScheduleStartDate = b.workoutScheduleStartDate,
        workoutScheduleStartDayOfWeek = b.workoutScheduleStartDayOfWeek?.coerceIn(0, 6),
        weightUnit = runCatching { WeightUnit.valueOf(b.weightUnit) }.getOrDefault(existing.weightUnit),
        prayerCalcMethod = runCatching { PrayerCalcMethod.valueOf(b.prayerCalcMethod) }.getOrDefault(existing.prayerCalcMethod),
        prayerTahajjudTime = b.prayerTahajjudTime,
        prayerFajrTime = b.prayerFajrTime,
        prayerZuhrTime = b.prayerZuhrTime,
        prayerAsrTime = b.prayerAsrTime,
        prayerMaghribTime = b.prayerMaghribTime,
        prayerIshaTime = b.prayerIshaTime
    )

    fun validateAndPreview(
        json: String,
        existingTaskTitles: Set<String>
    ): BackupParseResult {
        if (json.isBlank()) {
            return BackupParseResult.Invalid("Backup data is empty.")
        }
        return try {
            val payload = if (json.contains("\"tasks\"") && !json.contains("\"taskDefinitions\"")) {
                val legacy = legacyAdapter.fromJson(json)
                    ?: return BackupParseResult.Invalid("Could not parse routine JSON.")
                convertLegacy(legacy)
            } else {
                adapter.fromJson(json)
                    ?: return BackupParseResult.Invalid("Could not parse backup file.")
            }
            if (payload.schemaVersion < 1 || payload.schemaVersion > BackupPayload.CURRENT_VERSION) {
                return BackupParseResult.Invalid("Unsupported backup schema version: ${payload.schemaVersion}.")
            }
            val duplicateCount = payload.taskDefinitions.count { it.title in existingTaskTitles }
            BackupParseResult.Valid(
                BackupPreview(
                    payload = payload,
                    taskDefCount = payload.taskDefinitions.size,
                    occurrenceCount = payload.taskOccurrences.size,
                    prayerCount = payload.prayerRecords.size,
                    workoutCount = payload.workoutSessions.size,
                    reviewCount = payload.dailyReviews.size,
                    habitCount = payload.habits.size,
                    duplicateTaskCount = duplicateCount
                )
            )
        } catch (e: Exception) {
            BackupParseResult.Invalid("Corrupt or invalid JSON backup: ${e.message ?: "unknown format"}")
        }
    }

    private fun parseTimeHHmm(time: String?): Int? {
        if (time.isNullOrBlank()) return null
        val parts = time.split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        return (h * 60 + m).coerceIn(0, 1439)
    }

    private fun convertLegacy(legacy: LegacyBackupPayload): BackupPayload {
        val defs = legacy.tasks.map { t ->
            val startMin = parseTimeHHmm(t.startTime)
            val deadlineMin = parseTimeHHmm(t.deadline)
            val section = when {
                startMin == null -> "EARLY_MORNING"
                startMin < 720 -> "EARLY_MORNING"
                startMin < 1020 -> "AFTER_SCHOOL"
                startMin < 1245 -> "EVENING"
                else -> "NIGHT"
            }
            val category = when (t.category.uppercase()) {
                "PRAYER", "QURAN_ISLAMIC" -> "SPIRITUAL"
                "MENTAL_WELLNESS" -> "MINDFULNESS"
                "PERSONAL" -> "ROUTINE"
                else -> t.category.uppercase()
            }
            val linkedPrayer = when {
                t.title.contains("Tahajjud", ignoreCase = true) -> "TAHAJJUD"
                t.title.equals("Fajr Prayer", ignoreCase = true) -> "FAJR"
                t.title.equals("Zuhr Prayer", ignoreCase = true) -> "ZUHR"
                t.title.startsWith("Asr Prayer", ignoreCase = true) -> "ASR"
                t.title.equals("Maghrib Prayer", ignoreCase = true) -> "MAGHRIB"
                t.title.equals("Isha Prayer", ignoreCase = true) -> "ISHA"
                else -> null
            }
            val icon = when {
                linkedPrayer != null -> "mosque"
                t.title.contains("Quran", ignoreCase = true) || t.title.contains("Surah", ignoreCase = true) -> "menu_book"
                t.title.contains("Wazaif", ignoreCase = true) || t.title.contains("wazifa", ignoreCase = true) -> "auto_awesome"
                t.title.contains("Wake Up", ignoreCase = true) -> "alarm"
                t.title.contains("Sleep", ignoreCase = true) -> "bedtime"
                t.title.contains("Gym Workout", ignoreCase = true) -> "fitness_center"
                t.title.contains("Shake", ignoreCase = true) -> "local_drink"
                t.title.contains("Water", ignoreCase = true) -> "water_drop"
                t.title.contains("Meditation", ignoreCase = true) -> "self_improvement"
                t.title.contains("School", ignoreCase = true) -> "school"
                t.category.equals("NUTRITION", ignoreCase = true) -> "restaurant"
                else -> "check_circle"
            }
            TaskDefinitionEntity(
                id = t.id,
                title = t.title,
                description = t.description,
                category = category,
                section = section,
                iconName = icon,
                startTimeMinutes = startMin,
                deadlineMinutes = deadlineMin,
                durationMinutes = t.durationMinutes,
                priority = t.priority.uppercase(),
                repeatType = t.repeatType.uppercase(),
                isMandatory = t.priority.equals("HIGH", ignoreCase = true),
                sortOrder = t.sortOrder,
                validFromDate = "2026-01-01",
                linkedPrayerType = linkedPrayer,
                isGymTask = t.title.equals("Gym Workout", ignoreCase = true),
                isDefaultSeeded = true
            )
        }
        val defMap = defs.associateBy { it.id }
        val occurrences = legacy.records.mapNotNull { r ->
            val def = defMap[r.taskId] ?: return@mapNotNull null
            val ts = r.completedAt.takeIf { it > 0L }
            TaskOccurrenceEntity(
                taskId = def.id,
                scheduledDate = r.date,
                scheduledTimeMinutes = def.startTimeMinutes,
                deadlineMinutes = def.deadlineMinutes,
                durationMinutes = def.durationMinutes,
                titleSnapshot = def.title,
                descriptionSnapshot = def.description,
                categorySnapshot = def.category,
                sectionSnapshot = def.section,
                iconSnapshot = def.iconName,
                prioritySnapshot = def.priority,
                isMandatorySnapshot = def.isMandatory,
                linkedPrayerTypeSnapshot = def.linkedPrayerType,
                isGymTaskSnapshot = def.isGymTask,
                status = r.status.uppercase(),
                completionTimestamp = if (r.status.equals("COMPLETED", ignoreCase = true)) ts else null,
                statusChangedAt = ts,
                sortOrderSnapshot = def.sortOrder
            )
        }
        val prayerRecords = legacy.records.mapNotNull { r ->
            val def = defMap[r.taskId] ?: return@mapNotNull null
            val pType = def.linkedPrayerType ?: return@mapNotNull null
            val ts = r.completedAt.takeIf { it > 0L }
            PrayerRecordEntity(
                prayerType = pType,
                scheduledDate = r.date,
                scheduledTimeMinutes = def.startTimeMinutes,
                status = r.status.uppercase(),
                completionTimestamp = if (r.status.equals("COMPLETED", ignoreCase = true)) ts else null
            )
        }
        val settings = legacy.settings?.let { s ->
            BackupSettings(
                userName = s.userName,
                themeMode = "SYSTEM",
                use24HourFormat = s.is24HourFormat,
                dayStartMinutes = 210,
                dayEndMinutes = 1410,
                waterTargetMl = 2500,
                proteinTargetGrams = 120,
                activeWorkoutCycleDay = 1,
                weightUnit = "KG",
                prayerCalcMethod = "KARACHI",
                prayerTahajjudTime = defs.find { it.linkedPrayerType == "TAHAJJUD" }?.startTimeMinutes,
                prayerFajrTime = parseTimeHHmm(s.fajrTime),
                prayerZuhrTime = parseTimeHHmm(s.zuhrTime),
                prayerAsrTime = parseTimeHHmm(s.asrTime),
                prayerMaghribTime = parseTimeHHmm(s.maghribTime),
                prayerIshaTime = parseTimeHHmm(s.ishaTime)
            )
        }
        return BackupPayload(
            schemaVersion = BackupPayload.CURRENT_VERSION,
            settings = settings,
            taskDefinitions = defs,
            taskOccurrences = occurrences,
            prayerRecords = prayerRecords
        )
    }
}

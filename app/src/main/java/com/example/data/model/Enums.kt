package com.example.data.model

enum class TaskSection(val displayName: String, val sortOrder: Int) {
    EARLY_MORNING("Early Morning", 0),
    AFTER_SCHOOL("After School", 1),
    EVENING("Evening", 2),
    NIGHT("Night", 3)
}

enum class TaskCategory(val displayName: String, val defaultIcon: String) {
    SPIRITUAL("Spiritual", "mosque"),
    HEALTH("Health", "favorite"),
    FITNESS("Fitness", "fitness_center"),
    NUTRITION("Nutrition", "restaurant"),
    SCHOOL("School", "school"),
    SLEEP("Sleep", "bedtime"),
    MINDFULNESS("Mindfulness", "self_improvement"),
    ROUTINE("Routine", "check_circle")
}

enum class TaskStatus(val displayName: String) {
    PENDING("Pending"),
    COMPLETED("Completed"),
    SKIPPED("Skipped"),
    MISSED("Missed")
}

enum class DisplayTaskState(val displayName: String) {
    UPCOMING("Upcoming"),
    DUE_NOW("Due Now"),
    OVERDUE("Overdue"),
    PENDING("Pending"),
    COMPLETED("Completed"),
    SKIPPED("Skipped"),
    MISSED("Missed")
}

enum class TaskPriority(val displayName: String, val weight: Int) {
    HIGH("High", 3),
    MEDIUM("Medium", 2),
    LOW("Low", 1)
}

enum class RepeatType(val displayName: String) {
    DAILY("Every Day"),
    WEEKDAYS("Weekdays"),
    SPECIFIC_DATE("One-Time"),
    CUSTOM_DAYS("Custom Days")
}

enum class RoutineMode(val displayName: String, val subtitle: String) {
    NORMAL("Normal Day", "Complete standard routine"),
    LIGHT("Light Day", "Focus on essential tasks"),
    RECOVERY("Recovery Day", "Prioritize rest & core habits")
}

enum class ThemeMode(val displayName: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("Follow System")
}

enum class PrayerType(val displayName: String, val isFard: Boolean, val sortOrder: Int) {
    TAHAJJUD("Tahajjud", false, 0),
    FAJR("Fajr", true, 1),
    ZUHR("Zuhr", true, 2),
    ASR("Asr", true, 3),
    MAGHRIB("Maghrib", true, 4),
    ISHA("Isha", true, 5)
}

enum class WeightUnit(val label: String) {
    KG("kg"),
    LB("lb")
}

enum class PrayerCalcMethod(val displayName: String, val fajrAngle: Double, val ishaAngle: Double, val ishaMinutesAfterMaghrib: Int? = null) {
    MWL("Muslim World League", 18.0, 17.0),
    ISNA("ISNA (North America)", 15.0, 15.0),
    KARACHI("Univ. of Islamic Sciences, Karachi", 18.0, 18.0),
    UMM_AL_QURA("Umm al-Qura", 18.5, 0.0, 90),
    EGYPT("Egyptian General Authority", 19.5, 17.5)
}

enum class EditScope(val displayName: String, val description: String) {
    TODAY_ONLY("Only today's occurrence", "Adjust this date without changing your routine"),
    TODAY_AND_FUTURE("Today & future occurrences", "Keep past history intact, update from this date forward"),
    WHOLE_DEFINITION("Recurring task definition", "Apply changes to the master routine task")
}

data class UserSettings(
    val userName: String = "",
    val onboardingCompleted: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val use24HourFormat: Boolean = false,
    val dayStartMinutes: Int = 210, // 3:30 AM
    val dayEndMinutes: Int = 1410, // 11:30 PM
    val defaultReminderLeadMinutes: Int = 10,
    val waterTargetMl: Int = 2500,
    val proteinTargetGrams: Int = 120,
    val activeWorkoutCycleDay: Int = 1,
    val workoutScheduleStartDate: String? = null, // ISO YYYY-MM-DD anchor for Day 1
    val workoutScheduleStartDayOfWeek: Int? = null, // 0=Mon..6=Sun anchor for Day 1
    val weightUnit: WeightUnit = WeightUnit.KG,
    val taskRemindersEnabled: Boolean = true,
    val overdueRemindersEnabled: Boolean = true,
    val prayerRemindersEnabled: Boolean = true,
    val workoutRemindersEnabled: Boolean = true,
    val dailyBriefingEnabled: Boolean = true,
    val dailyBriefingMinutes: Int = 270, // 4:30 AM
    val reflectionReminderEnabled: Boolean = true,
    val reflectionReminderMinutes: Int = 1230, // 8:30 PM
    val notificationSound: Boolean = true,
    val notificationVibration: Boolean = true,
    val snoozeDurationMinutes: Int = 10,
    val appLockEnabled: Boolean = false,
    val streakBreakOnSkipped: Boolean = false,
    val prayerCalcEnabled: Boolean = false,
    val prayerCalcMethod: PrayerCalcMethod = PrayerCalcMethod.KARACHI,
    val prayerLatitude: Double = 0.0,
    val prayerLongitude: Double = 0.0,
    val prayerTahajjudTime: Int? = null,
    val prayerFajrTime: Int? = null,
    val prayerZuhrTime: Int? = null,
    val prayerAsrTime: Int? = null,
    val prayerMaghribTime: Int? = null,
    val prayerIshaTime: Int? = null
) {
    fun manualPrayerTime(prayer: PrayerType): Int? = when (prayer) {
        PrayerType.TAHAJJUD -> prayerTahajjudTime
        PrayerType.FAJR -> prayerFajrTime
        PrayerType.ZUHR -> prayerZuhrTime
        PrayerType.ASR -> prayerAsrTime
        PrayerType.MAGHRIB -> prayerMaghribTime
        PrayerType.ISHA -> prayerIshaTime
    }
}

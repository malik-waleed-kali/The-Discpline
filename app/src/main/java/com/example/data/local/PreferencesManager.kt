package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.PrayerCalcMethod
import com.example.data.model.PrayerType
import com.example.data.model.ThemeMode
import com.example.data.model.UserSettings
import com.example.data.model.WeightUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "discipline_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_24H = booleanPreferencesKey("use_24h")
        val DAY_START = intPreferencesKey("day_start_min")
        val DAY_END = intPreferencesKey("day_end_min")
        val REMINDER_LEAD = intPreferencesKey("reminder_lead_min")
        val WATER_TARGET = intPreferencesKey("water_target_ml")
        val PROTEIN_TARGET = intPreferencesKey("protein_target_g")
        val WORKOUT_CYCLE_DAY = intPreferencesKey("workout_cycle_day")
        val WORKOUT_START_DATE = stringPreferencesKey("workout_start_date")
        val WORKOUT_START_DOW = intPreferencesKey("workout_start_dow")
        val WEIGHT_UNIT = stringPreferencesKey("weight_unit")
        val TASK_REMINDERS = booleanPreferencesKey("task_reminders")
        val OVERDUE_REMINDERS = booleanPreferencesKey("overdue_reminders")
        val PRAYER_REMINDERS = booleanPreferencesKey("prayer_reminders")
        val WORKOUT_REMINDERS = booleanPreferencesKey("workout_reminders")
        val DAILY_BRIEFING = booleanPreferencesKey("daily_briefing")
        val DAILY_BRIEFING_MIN = intPreferencesKey("daily_briefing_min")
        val REFLECTION_REMINDER = booleanPreferencesKey("reflection_reminder")
        val REFLECTION_REMINDER_MIN = intPreferencesKey("reflection_reminder_min")
        val NOTIF_SOUND = booleanPreferencesKey("notif_sound")
        val NOTIF_VIBRATION = booleanPreferencesKey("notif_vibration")
        val SNOOZE_MIN = intPreferencesKey("snooze_min")
        val APP_LOCK = booleanPreferencesKey("app_lock")
        val STREAK_BREAK_SKIPPED = booleanPreferencesKey("streak_break_skipped")
        val PRAYER_CALC_ENABLED = booleanPreferencesKey("prayer_calc_enabled")
        val PRAYER_CALC_METHOD = stringPreferencesKey("prayer_calc_method")
        val PRAYER_LAT = doublePreferencesKey("prayer_lat")
        val PRAYER_LNG = doublePreferencesKey("prayer_lng")
        val PRAYER_TAHAJJUD = intPreferencesKey("prayer_tahajjud_min")
        val PRAYER_FAJR = intPreferencesKey("prayer_fajr_min")
        val PRAYER_ZUHR = intPreferencesKey("prayer_zuhr_min")
        val PRAYER_ASR = intPreferencesKey("prayer_asr_min")
        val PRAYER_MAGHRIB = intPreferencesKey("prayer_maghrib_min")
        val PRAYER_ISHA = intPreferencesKey("prayer_isha_min")
        val USER_JSON_SEED_APPLIED = stringPreferencesKey("user_json_seed_applied")
        val USER_WORKOUT_SEED_APPLIED = stringPreferencesKey("user_workout_seed_applied")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { p ->
        UserSettings(
            userName = p[Keys.USER_NAME] ?: "MALIK WALEED",
            onboardingCompleted = p[Keys.ONBOARDING_COMPLETED] ?: true,
            themeMode = runCatching { ThemeMode.valueOf(p[Keys.THEME_MODE] ?: "SYSTEM") }.getOrDefault(ThemeMode.SYSTEM),
            use24HourFormat = p[Keys.USE_24H] ?: false,
            dayStartMinutes = p[Keys.DAY_START] ?: 210,
            dayEndMinutes = p[Keys.DAY_END] ?: 1410,
            defaultReminderLeadMinutes = p[Keys.REMINDER_LEAD] ?: 10,
            waterTargetMl = p[Keys.WATER_TARGET] ?: 2500,
            proteinTargetGrams = p[Keys.PROTEIN_TARGET] ?: 120,
            activeWorkoutCycleDay = (p[Keys.WORKOUT_CYCLE_DAY] ?: 1).coerceIn(1, 7),
            workoutScheduleStartDate = p[Keys.WORKOUT_START_DATE],
            workoutScheduleStartDayOfWeek = p[Keys.WORKOUT_START_DOW],
            weightUnit = runCatching { WeightUnit.valueOf(p[Keys.WEIGHT_UNIT] ?: "KG") }.getOrDefault(WeightUnit.KG),
            taskRemindersEnabled = p[Keys.TASK_REMINDERS] ?: true,
            overdueRemindersEnabled = p[Keys.OVERDUE_REMINDERS] ?: true,
            prayerRemindersEnabled = p[Keys.PRAYER_REMINDERS] ?: true,
            workoutRemindersEnabled = p[Keys.WORKOUT_REMINDERS] ?: true,
            dailyBriefingEnabled = p[Keys.DAILY_BRIEFING] ?: true,
            dailyBriefingMinutes = p[Keys.DAILY_BRIEFING_MIN] ?: 270,
            reflectionReminderEnabled = p[Keys.REFLECTION_REMINDER] ?: true,
            reflectionReminderMinutes = p[Keys.REFLECTION_REMINDER_MIN] ?: 1230,
            notificationSound = p[Keys.NOTIF_SOUND] ?: true,
            notificationVibration = p[Keys.NOTIF_VIBRATION] ?: true,
            snoozeDurationMinutes = p[Keys.SNOOZE_MIN] ?: 10,
            appLockEnabled = p[Keys.APP_LOCK] ?: false,
            streakBreakOnSkipped = p[Keys.STREAK_BREAK_SKIPPED] ?: false,
            prayerCalcEnabled = p[Keys.PRAYER_CALC_ENABLED] ?: false,
            prayerCalcMethod = runCatching { PrayerCalcMethod.valueOf(p[Keys.PRAYER_CALC_METHOD] ?: "KARACHI") }.getOrDefault(PrayerCalcMethod.KARACHI),
            prayerLatitude = p[Keys.PRAYER_LAT] ?: 0.0,
            prayerLongitude = p[Keys.PRAYER_LNG] ?: 0.0,
            prayerTahajjudTime = p[Keys.PRAYER_TAHAJJUD] ?: 270,
            prayerFajrTime = p[Keys.PRAYER_FAJR] ?: 330,
            prayerZuhrTime = p[Keys.PRAYER_ZUHR] ?: 810,
            prayerAsrTime = p[Keys.PRAYER_ASR] ?: 1020,
            prayerMaghribTime = p[Keys.PRAYER_MAGHRIB] ?: 1170,
            prayerIshaTime = p[Keys.PRAYER_ISHA] ?: 1245
        )
    }

    suspend fun getSettingsOnce(): UserSettings = settingsFlow.first()

    suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
        context.dataStore.edit { p ->
            val current = UserSettings(
                userName = p[Keys.USER_NAME] ?: "",
                onboardingCompleted = p[Keys.ONBOARDING_COMPLETED] ?: false,
                themeMode = runCatching { ThemeMode.valueOf(p[Keys.THEME_MODE] ?: "SYSTEM") }.getOrDefault(ThemeMode.SYSTEM),
                use24HourFormat = p[Keys.USE_24H] ?: false,
                dayStartMinutes = p[Keys.DAY_START] ?: 210,
                dayEndMinutes = p[Keys.DAY_END] ?: 1410,
                defaultReminderLeadMinutes = p[Keys.REMINDER_LEAD] ?: 10,
                waterTargetMl = p[Keys.WATER_TARGET] ?: 2500,
                proteinTargetGrams = p[Keys.PROTEIN_TARGET] ?: 120,
                activeWorkoutCycleDay = (p[Keys.WORKOUT_CYCLE_DAY] ?: 1).coerceIn(1, 7),
                workoutScheduleStartDate = p[Keys.WORKOUT_START_DATE],
                workoutScheduleStartDayOfWeek = p[Keys.WORKOUT_START_DOW],
                weightUnit = runCatching { WeightUnit.valueOf(p[Keys.WEIGHT_UNIT] ?: "KG") }.getOrDefault(WeightUnit.KG),
                taskRemindersEnabled = p[Keys.TASK_REMINDERS] ?: true,
                overdueRemindersEnabled = p[Keys.OVERDUE_REMINDERS] ?: true,
                prayerRemindersEnabled = p[Keys.PRAYER_REMINDERS] ?: true,
                workoutRemindersEnabled = p[Keys.WORKOUT_REMINDERS] ?: true,
                dailyBriefingEnabled = p[Keys.DAILY_BRIEFING] ?: true,
                dailyBriefingMinutes = p[Keys.DAILY_BRIEFING_MIN] ?: 270,
                reflectionReminderEnabled = p[Keys.REFLECTION_REMINDER] ?: true,
                reflectionReminderMinutes = p[Keys.REFLECTION_REMINDER_MIN] ?: 1230,
                notificationSound = p[Keys.NOTIF_SOUND] ?: true,
                notificationVibration = p[Keys.NOTIF_VIBRATION] ?: true,
                snoozeDurationMinutes = p[Keys.SNOOZE_MIN] ?: 10,
                appLockEnabled = p[Keys.APP_LOCK] ?: false,
                streakBreakOnSkipped = p[Keys.STREAK_BREAK_SKIPPED] ?: false,
                prayerCalcEnabled = p[Keys.PRAYER_CALC_ENABLED] ?: false,
                prayerCalcMethod = runCatching { PrayerCalcMethod.valueOf(p[Keys.PRAYER_CALC_METHOD] ?: "KARACHI") }.getOrDefault(PrayerCalcMethod.KARACHI),
                prayerLatitude = p[Keys.PRAYER_LAT] ?: 0.0,
                prayerLongitude = p[Keys.PRAYER_LNG] ?: 0.0,
                prayerTahajjudTime = p[Keys.PRAYER_TAHAJJUD],
                prayerFajrTime = p[Keys.PRAYER_FAJR],
                prayerZuhrTime = p[Keys.PRAYER_ZUHR],
                prayerAsrTime = p[Keys.PRAYER_ASR],
                prayerMaghribTime = p[Keys.PRAYER_MAGHRIB],
                prayerIshaTime = p[Keys.PRAYER_ISHA]
            )
            val next = transform(current)
            p[Keys.USER_NAME] = next.userName
            p[Keys.ONBOARDING_COMPLETED] = next.onboardingCompleted
            p[Keys.THEME_MODE] = next.themeMode.name
            p[Keys.USE_24H] = next.use24HourFormat
            p[Keys.DAY_START] = next.dayStartMinutes
            p[Keys.DAY_END] = next.dayEndMinutes
            p[Keys.REMINDER_LEAD] = next.defaultReminderLeadMinutes
            p[Keys.WATER_TARGET] = next.waterTargetMl
            p[Keys.PROTEIN_TARGET] = next.proteinTargetGrams
            p[Keys.WORKOUT_CYCLE_DAY] = next.activeWorkoutCycleDay.coerceIn(1, 7)
            if (next.workoutScheduleStartDate.isNullOrBlank()) p.remove(Keys.WORKOUT_START_DATE)
            else p[Keys.WORKOUT_START_DATE] = next.workoutScheduleStartDate
            setOrRemove(p, Keys.WORKOUT_START_DOW, next.workoutScheduleStartDayOfWeek?.coerceIn(0, 6))
            p[Keys.WEIGHT_UNIT] = next.weightUnit.name
            p[Keys.TASK_REMINDERS] = next.taskRemindersEnabled
            p[Keys.OVERDUE_REMINDERS] = next.overdueRemindersEnabled
            p[Keys.PRAYER_REMINDERS] = next.prayerRemindersEnabled
            p[Keys.WORKOUT_REMINDERS] = next.workoutRemindersEnabled
            p[Keys.DAILY_BRIEFING] = next.dailyBriefingEnabled
            p[Keys.DAILY_BRIEFING_MIN] = next.dailyBriefingMinutes
            p[Keys.REFLECTION_REMINDER] = next.reflectionReminderEnabled
            p[Keys.REFLECTION_REMINDER_MIN] = next.reflectionReminderMinutes
            p[Keys.NOTIF_SOUND] = next.notificationSound
            p[Keys.NOTIF_VIBRATION] = next.notificationVibration
            p[Keys.SNOOZE_MIN] = next.snoozeDurationMinutes
            p[Keys.APP_LOCK] = next.appLockEnabled
            p[Keys.STREAK_BREAK_SKIPPED] = next.streakBreakOnSkipped
            p[Keys.PRAYER_CALC_ENABLED] = next.prayerCalcEnabled
            p[Keys.PRAYER_CALC_METHOD] = next.prayerCalcMethod.name
            p[Keys.PRAYER_LAT] = next.prayerLatitude
            p[Keys.PRAYER_LNG] = next.prayerLongitude
            setOrRemove(p, Keys.PRAYER_TAHAJJUD, next.prayerTahajjudTime)
            setOrRemove(p, Keys.PRAYER_FAJR, next.prayerFajrTime)
            setOrRemove(p, Keys.PRAYER_ZUHR, next.prayerZuhrTime)
            setOrRemove(p, Keys.PRAYER_ASR, next.prayerAsrTime)
            setOrRemove(p, Keys.PRAYER_MAGHRIB, next.prayerMaghribTime)
            setOrRemove(p, Keys.PRAYER_ISHA, next.prayerIshaTime)
        }
    }

    suspend fun setPrayerTime(prayer: PrayerType, minutes: Int?) {
        updateSettings { s ->
            when (prayer) {
                PrayerType.TAHAJJUD -> s.copy(prayerTahajjudTime = minutes)
                PrayerType.FAJR -> s.copy(prayerFajrTime = minutes)
                PrayerType.ZUHR -> s.copy(prayerZuhrTime = minutes)
                PrayerType.ASR -> s.copy(prayerAsrTime = minutes)
                PrayerType.MAGHRIB -> s.copy(prayerMaghribTime = minutes)
                PrayerType.ISHA -> s.copy(prayerIshaTime = minutes)
            }
        }
    }

    suspend fun getAppliedUserJsonSeed(): String? =
        context.dataStore.data.first()[Keys.USER_JSON_SEED_APPLIED]

    suspend fun markUserJsonSeedApplied(versionKey: String) {
        context.dataStore.edit { p ->
            p[Keys.USER_JSON_SEED_APPLIED] = versionKey
        }
    }

    suspend fun getAppliedUserWorkoutSeed(): String? =
        context.dataStore.data.first()[Keys.USER_WORKOUT_SEED_APPLIED]

    suspend fun markUserWorkoutSeedApplied(versionKey: String) {
        context.dataStore.edit { p ->
            p[Keys.USER_WORKOUT_SEED_APPLIED] = versionKey
        }
    }

    private fun setOrRemove(p: androidx.datastore.preferences.core.MutablePreferences, key: Preferences.Key<Int>, value: Int?) {
        if (value == null) p.remove(key) else p[key] = value
    }
}

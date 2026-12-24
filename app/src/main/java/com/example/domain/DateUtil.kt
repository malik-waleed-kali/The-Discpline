package com.example.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object DateUtil {
    private fun isoFormatter(tz: TimeZone = TimeZone.getDefault()): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }

    fun todayIso(nowMillis: Long = System.currentTimeMillis(), tz: TimeZone = TimeZone.getDefault()): String {
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
        return formatIso(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
    }

    fun formatIso(year: Int, month1to12: Int, day: Int): String {
        return "%04d-%02d-%02d".format(Locale.US, year, month1to12, day)
    }

    fun parseIso(dateIso: String, tz: TimeZone = TimeZone.getDefault()): Calendar {
        val parts = dateIso.split("-")
        val cal = Calendar.getInstance(tz)
        cal.clear()
        if (parts.size == 3) {
            cal.set(
                parts[0].toIntOrNull() ?: 2026,
                (parts[1].toIntOrNull() ?: 1) - 1,
                parts[2].toIntOrNull() ?: 1,
                0, 0, 0
            )
        }
        return cal
    }

    fun addDays(dateIso: String, days: Int, tz: TimeZone = TimeZone.getDefault()): String {
        val cal = parseIso(dateIso, tz)
        cal.add(Calendar.DAY_OF_MONTH, days)
        return formatIso(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
    }

    fun addMonths(year: Int, month1to12: Int, delta: Int): Pair<Int, Int> {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, month1to12 - 1, 1)
            add(Calendar.MONTH, delta)
        }
        return cal.get(Calendar.YEAR) to (cal.get(Calendar.MONTH) + 1)
    }

    fun daysInMonth(year: Int, month1to12: Int): Int {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, month1to12 - 1, 1)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    /** Returns 0 = Monday .. 6 = Sunday to match repeatDaysMask bits */
    fun dayOfWeekIndex(dateIso: String, tz: TimeZone = TimeZone.getDefault()): Int {
        val cal = parseIso(dateIso, tz)
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }

    fun dayOfWeekBit(dateIso: String, tz: TimeZone = TimeZone.getDefault()): Int =
        1 shl dayOfWeekIndex(dateIso, tz)

    fun dayOfWeekShort(dateIso: String): String {
        val cal = parseIso(dateIso)
        return SimpleDateFormat("EEE", Locale.getDefault()).format(cal.time)
    }

    fun dayOfWeekLetter(dateIso: String): String =
        dayOfWeekShort(dateIso).take(1).uppercase(Locale.getDefault())

    fun weekStartIso(dateIso: String): String {
        val idx = dayOfWeekIndex(dateIso) // Mon = 0
        return addDays(dateIso, -idx)
    }

    /** Returns signed whole-day difference (toIso - fromIso), DST-safe via UTC noon. */
    fun daysBetween(fromIso: String, toIso: String): Int {
        val utc = TimeZone.getTimeZone("UTC")
        val a = parseIso(fromIso, utc).apply { set(Calendar.HOUR_OF_DAY, 12) }
        val b = parseIso(toIso, utc).apply { set(Calendar.HOUR_OF_DAY, 12) }
        val diffMs = b.timeInMillis - a.timeInMillis
        return (diffMs / 86_400_000L).toInt()
    }

    private val WEEKDAY_NAMES = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    private val WEEKDAY_SHORTS = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    fun weekdayName(index0MonTo6Sun: Int): String =
        WEEKDAY_NAMES.getOrElse(((index0MonTo6Sun % 7) + 7) % 7) { "Monday" }

    fun weekdayShort(index0MonTo6Sun: Int): String =
        WEEKDAY_SHORTS.getOrElse(((index0MonTo6Sun % 7) + 7) % 7) { "Mon" }

    /**
     * Computes which cycle day (1..7) corresponds to [targetDateIso] given either
     * an exact [startDateIso] (Day 1 date) or a recurring [startDayOfWeek] (0=Mon..6=Sun).
     */
    fun computeWorkoutCycleDay(
        targetDateIso: String,
        startDateIso: String?,
        startDayOfWeek: Int?
    ): Int? {
        return when {
            !startDateIso.isNullOrBlank() -> {
                val diff = daysBetween(startDateIso, targetDateIso)
                ((diff % 7) + 7) % 7 + 1
            }
            startDayOfWeek != null -> {
                val dow = dayOfWeekIndex(targetDateIso)
                ((dow - startDayOfWeek) % 7 + 7) % 7 + 1
            }
            else -> null
        }
    }

    /** Returns the short weekday label (e.g. "Mon") assigned to [cycleDay] (1..7). */
    fun scheduledWeekdayShortForCycleDay(
        cycleDay: Int,
        startDateIso: String?,
        startDayOfWeek: Int?
    ): String? {
        val anchorDow = when {
            !startDateIso.isNullOrBlank() -> dayOfWeekIndex(startDateIso)
            startDayOfWeek != null -> startDayOfWeek
            else -> return null
        }
        return weekdayShort(anchorDow + (cycleDay - 1))
    }

    fun dateRange(startIso: String, endIso: String): List<String> {
        if (startIso > endIso) return emptyList()
        val result = mutableListOf<String>()
        var cur = startIso
        var guard = 0
        while (cur <= endIso && guard < 400) {
            result.add(cur)
            cur = addDays(cur, 1)
            guard++
        }
        return result
    }

    fun currentMinutesOfDay(nowMillis: Long = System.currentTimeMillis(), tz: TimeZone = TimeZone.getDefault()): Int {
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun formatTime(minutesOfDay: Int?, use24Hour: Boolean): String {
        if (minutesOfDay == null) return "Flexible"
        val norm = ((minutesOfDay % 1440) + 1440) % 1440
        val h = norm / 60
        val m = norm % 60
        return if (use24Hour) {
            "%02d:%02d".format(Locale.US, h, m)
        } else {
            val suffix = if (h < 12) "AM" else "PM"
            val h12 = when {
                h == 0 -> 12
                h > 12 -> h - 12
                else -> h
            }
            "%d:%02d %s".format(Locale.US, h12, m, suffix)
        }
    }

    fun formatDisplayDate(dateIso: String): String {
        val cal = parseIso(dateIso)
        return SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(cal.time)
    }

    fun formatFullDisplayDate(dateIso: String): String {
        val cal = parseIso(dateIso)
        return SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(cal.time)
    }

    fun formatMonthYear(year: Int, month1to12: Int): String {
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, month1to12 - 1, 1)
        }
        return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
    }

    fun formatDurationMinutes(minutes: Int): String {
        if (minutes <= 0) return "0m"
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
    }

    fun formatCountdown(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val h = safe / 3600
        val m = (safe % 3600) / 60
        val s = safe % 60
        return if (h > 0) {
            "%02d:%02d:%02d".format(Locale.US, h, m, s)
        } else {
            "%02d:%02d".format(Locale.US, m, s)
        }
    }

    fun epochMillisFor(dateIso: String, minutesOfDay: Int, tz: TimeZone = TimeZone.getDefault()): Long {
        val cal = parseIso(dateIso, tz)
        val norm = ((minutesOfDay % 1440) + 1440) % 1440
        cal.set(Calendar.HOUR_OF_DAY, norm / 60)
        cal.set(Calendar.MINUTE, norm % 60)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun contextualGreeting(userName: String, nowMinutes: Int = currentMinutesOfDay()): String {
        val prefix = when (nowMinutes) {
            in 210..719 -> "Good morning"
            in 720..1019 -> "Good afternoon"
            in 1020..1259 -> "Good evening"
            else -> "Peaceful night"
        }
        val clean = userName.trim()
        return if (clean.isEmpty()) prefix else "$prefix, $clean"
    }

    fun isTaskScheduledForDate(
        repeatType: String,
        repeatDaysMask: Int,
        specificDate: String?,
        validFromDate: String,
        validUntilDate: String?,
        isActive: Boolean,
        targetDate: String
    ): Boolean {
        if (!isActive) return false
        if (targetDate < validFromDate) return false
        if (validUntilDate != null && targetDate > validUntilDate) return false
        return when (repeatType) {
            "DAILY" -> true
            "WEEKDAYS" -> dayOfWeekIndex(targetDate) in 0..4
            "SPECIFIC_DATE" -> specificDate == targetDate
            "CUSTOM_DAYS" -> (repeatDaysMask and dayOfWeekBit(targetDate)) != 0
            else -> true
        }
    }
}

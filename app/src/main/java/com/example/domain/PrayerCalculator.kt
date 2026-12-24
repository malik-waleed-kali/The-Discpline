package com.example.domain

import com.example.data.model.PrayerCalcMethod
import com.example.data.model.PrayerType
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

/**
 * Offline astronomical prayer time estimator.
 * Never silently overwrites user-configured manual times — only returns calculated values
 * when the user explicitly opts in and applies them.
 */
object PrayerCalculator {
    private fun deg2rad(d: Double) = d * PI / 180.0
    private fun rad2deg(r: Double) = r * 180.0 / PI
    private fun fixAngle(a: Double): Double = a - 360.0 * floor(a / 360.0)
    private fun fixHour(a: Double): Double = a - 24.0 * floor(a / 24.0)

    fun calculate(
        dateIso: String,
        latitude: Double,
        longitude: Double,
        method: PrayerCalcMethod,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Map<PrayerType, Int> {
        val cal = DateUtil.parseIso(dateIso, timeZone)
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val tzOffsetHours = timeZone.getOffset(cal.timeInMillis) / 3600000.0

        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)
        val (decl, eqTime) = sunPosition(jd)

        val dhuhrHours = fixHour(12.0 + tzOffsetHours - longitude / 15.0 - eqTime)
        val fajrOffset = sunAngleTime(method.fajrAngle, decl, latitude)
        val sunsetOffset = sunAngleTime(0.833, decl, latitude)
        val asrOffset = asrAngleTime(1.0, decl, latitude)

        val fajrH = dhuhrHours - fajrOffset
        val zuhrH = dhuhrHours + 2.0 / 60.0
        val asrH = dhuhrHours + asrOffset
        val maghribH = dhuhrHours + sunsetOffset
        val ishaH = if (method.ishaMinutesAfterMaghrib != null) {
            maghribH + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            dhuhrHours + sunAngleTime(method.ishaAngle, decl, latitude)
        }
        // Last third of the night approximation for Tahajjud
        val nightDuration = fixHour(fajrH + 24.0 - maghribH)
        val tahajjudH = fixHour(fajrH - (nightDuration / 3.0))

        return mapOf(
            PrayerType.TAHAJJUD to toMinutes(tahajjudH),
            PrayerType.FAJR to toMinutes(fajrH),
            PrayerType.ZUHR to toMinutes(zuhrH),
            PrayerType.ASR to toMinutes(asrH),
            PrayerType.MAGHRIB to toMinutes(maghribH),
            PrayerType.ISHA to toMinutes(ishaH)
        )
    }

    private fun toMinutes(hours: Double): Int {
        val norm = fixHour(hours)
        return (norm * 60.0).roundToInt().coerceIn(0, 1439)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(deg2rad(g)) + 0.020 * sin(deg2rad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = rad2deg(atan2(cos(deg2rad(e)) * sin(deg2rad(l)), cos(deg2rad(l)))) / 15.0
        val eqTime = q / 15.0 - fixHour(ra)
        val decl = rad2deg(asin(sin(deg2rad(e)) * sin(deg2rad(l))))
        return decl to eqTime
    }

    private fun sunAngleTime(angle: Double, decl: Double, lat: Double): Double {
        val num = -sin(deg2rad(angle)) - sin(deg2rad(decl)) * sin(deg2rad(lat))
        val den = cos(deg2rad(decl)) * cos(deg2rad(lat))
        val ratio = (num / den).coerceIn(-1.0, 1.0)
        return rad2deg(acos(ratio)) / 15.0
    }

    private fun asrAngleTime(shadowFactor: Double, decl: Double, lat: Double): Double {
        val angle = -rad2deg(atan(1.0 / (shadowFactor + tan(deg2rad(kotlin.math.abs(lat - decl))))))
        return sunAngleTime(angle, decl, lat)
    }
}

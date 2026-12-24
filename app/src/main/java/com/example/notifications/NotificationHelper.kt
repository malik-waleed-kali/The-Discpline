package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.TaskOccurrenceEntity
import com.example.data.model.PrayerType
import com.example.data.model.UserSettings
import com.example.domain.DateUtil

object NotificationHelper {
    const val CHANNEL_TASKS = "discipline_tasks"
    const val CHANNEL_PRAYERS = "discipline_prayers"
    const val CHANNEL_REFLECTION = "discipline_reflection"
    const val CHANNEL_FOCUS = "discipline_focus"

    const val ACTION_MARK_DONE = "com.aistudio.discipline.ACTION_MARK_DONE"
    const val ACTION_SNOOZE = "com.aistudio.discipline.ACTION_SNOOZE"
    const val ACTION_FIRE_REMINDER = "com.aistudio.discipline.ACTION_FIRE_REMINDER"

    const val EXTRA_OCCURRENCE_ID = "extra_occurrence_id"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_CHANNEL = "extra_channel"
    const val EXTRA_NOTIF_ID = "extra_notif_id"
    const val EXTRA_NAV_TARGET = "nav_target"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            val channels = listOf(
                NotificationChannel(CHANNEL_TASKS, "Task Reminders", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Scheduled routine tasks, upcoming and overdue reminders"
                },
                NotificationChannel(CHANNEL_PRAYERS, "Prayer Reminders", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Reminders for daily prayers"
                },
                NotificationChannel(CHANNEL_REFLECTION, "Daily Briefing & Reflection", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Morning briefing and evening reflection reminders"
                },
                NotificationChannel(CHANNEL_FOCUS, "Focus & Rest Timer", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Alerts when focus or workout rest timers complete"
                }
            )
            channels.forEach { nm.createNotificationChannel(it) }
        }
    }

    fun showNotification(
        context: Context,
        notifId: Int,
        channelId: String,
        title: String,
        body: String,
        occurrenceId: Long = -1L,
        navTarget: String = "today",
        withSound: Boolean = true,
        withVibration: Boolean = true
    ) {
        createChannels(context)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAV_TARGET, navTarget)
        }
        val openPending = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(openPending)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        if (!withSound) builder.setSilent(true)
        if (!withVibration) builder.setVibrate(longArrayOf(0L))

        if (occurrenceId > 0L) {
            val doneIntent = Intent(context, ReminderReceiver::class.java).apply {
                action = ACTION_MARK_DONE
                putExtra(EXTRA_OCCURRENCE_ID, occurrenceId)
                putExtra(EXTRA_NOTIF_ID, notifId)
            }
            val donePending = PendingIntent.getBroadcast(
                context,
                notifId + 10000,
                doneIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val snoozeIntent = Intent(context, ReminderReceiver::class.java).apply {
                action = ACTION_SNOOZE
                putExtra(EXTRA_OCCURRENCE_ID, occurrenceId)
                putExtra(EXTRA_NOTIF_ID, notifId)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_BODY, body)
                putExtra(EXTRA_CHANNEL, channelId)
            }
            val snoozePending = PendingIntent.getBroadcast(
                context,
                notifId + 20000,
                snoozeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "Mark Done", donePending)
            builder.addAction(0, "Snooze 10m", snoozePending)
        }

        runCatching { nm.notify(notifId, builder.build()) }
    }

    fun cancelOccurrenceNotification(context: Context, occurrenceId: Long) {
        val notifId = occurrenceNotifId(occurrenceId)
        val nm = context.getSystemService(NotificationManager::class.java)
        nm?.cancel(notifId)
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_FIRE_REMINDER
        }
        val pi = PendingIntent.getBroadcast(
            context,
            notifId,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) am.cancel(pi)
    }

    fun scheduleOccurrenceReminder(
        context: Context,
        occ: TaskOccurrenceEntity,
        leadMinutes: Int,
        settings: UserSettings
    ) {
        val notifId = occurrenceNotifId(occ.occurrenceId)
        cancelOccurrenceNotification(context, occ.occurrenceId)

        if (occ.status != "PENDING" || occ.isDisabledForDate) return
        val isPrayer = occ.linkedPrayerTypeSnapshot != null
        val enabled = when {
            isPrayer -> settings.prayerRemindersEnabled
            occ.isGymTaskSnapshot -> settings.workoutRemindersEnabled
            else -> settings.taskRemindersEnabled
        }
        if (!enabled) return
        val startMin = occ.scheduledTimeMinutes ?: return

        val triggerMin = (startMin - leadMinutes).coerceAtLeast(0)
        val triggerMs = DateUtil.epochMillisFor(occ.scheduledDate, triggerMin)
        if (triggerMs <= System.currentTimeMillis() + 5_000L) return

        val channel = if (isPrayer) CHANNEL_PRAYERS else CHANNEL_TASKS
        val body = if (leadMinutes > 0) {
            "Starts in $leadMinutes min (${DateUtil.formatTime(startMin, settings.use24HourFormat)})"
        } else {
            "Scheduled now (${DateUtil.formatTime(startMin, settings.use24HourFormat)})"
        }
        scheduleExactOrInexact(
            context = context,
            requestCode = notifId,
            triggerMs = triggerMs,
            channelId = channel,
            title = occ.titleSnapshot,
            body = body,
            occurrenceId = occ.occurrenceId,
            navTarget = if (isPrayer) "prayers" else if (occ.isGymTaskSnapshot) "gym" else "today"
        )
    }

    fun scheduleDailyReminders(context: Context, settings: UserSettings) {
        val today = DateUtil.todayIso()
        val nowMs = System.currentTimeMillis()

        // Daily briefing
        val briefingId = 90001
        if (settings.dailyBriefingEnabled) {
            var targetMs = DateUtil.epochMillisFor(today, settings.dailyBriefingMinutes)
            if (targetMs <= nowMs) {
                targetMs = DateUtil.epochMillisFor(DateUtil.addDays(today, 1), settings.dailyBriefingMinutes)
            }
            scheduleExactOrInexact(
                context, briefingId, targetMs, CHANNEL_REFLECTION,
                "Daily Discipline Briefing",
                "Review your routine for today and start strong.",
                -1L, "today"
            )
        } else {
            cancelRequestCode(context, briefingId)
        }

        // Reflection reminder
        val reflectionId = 90002
        if (settings.reflectionReminderEnabled) {
            var targetMs = DateUtil.epochMillisFor(today, settings.reflectionReminderMinutes)
            if (targetMs <= nowMs) {
                targetMs = DateUtil.epochMillisFor(DateUtil.addDays(today, 1), settings.reflectionReminderMinutes)
            }
            scheduleExactOrInexact(
                context, reflectionId, targetMs, CHANNEL_REFLECTION,
                "Evening Reflection",
                "Take two minutes to reflect on today and plan tomorrow.",
                -1L, "calendar"
            )
        } else {
            cancelRequestCode(context, reflectionId)
        }

        // Manual Prayer reminders
        PrayerType.entries.forEachIndexed { idx, prayer ->
            val reqCode = 91000 + idx
            val min = settings.manualPrayerTime(prayer)
            if (settings.prayerRemindersEnabled && min != null) {
                var targetMs = DateUtil.epochMillisFor(today, min)
                if (targetMs <= nowMs) {
                    targetMs = DateUtil.epochMillisFor(DateUtil.addDays(today, 1), min)
                }
                scheduleExactOrInexact(
                    context, reqCode, targetMs, CHANNEL_PRAYERS,
                    "${prayer.displayName} Prayer",
                    "Time for ${prayer.displayName} (${DateUtil.formatTime(min, settings.use24HourFormat)})",
                    -1L, "prayers"
                )
            } else {
                cancelRequestCode(context, reqCode)
            }
        }
    }

    fun scheduleSnooze(
        context: Context,
        notifId: Int,
        occurrenceId: Long,
        title: String,
        body: String,
        channelId: String,
        minutes: Int
    ) {
        val triggerMs = System.currentTimeMillis() + minutes * 60_000L
        scheduleExactOrInexact(context, notifId, triggerMs, channelId, title, "Snoozed • $body", occurrenceId, "today")
    }

    private fun scheduleExactOrInexact(
        context: Context,
        requestCode: Int,
        triggerMs: Long,
        channelId: String,
        title: String,
        body: String,
        occurrenceId: Long,
        navTarget: String
    ) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_FIRE_REMINDER
            putExtra(EXTRA_NOTIF_ID, requestCode)
            putExtra(EXTRA_CHANNEL, channelId)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_OCCURRENCE_ID, occurrenceId)
            putExtra(EXTRA_NAV_TARGET, navTarget)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi)
        }
    }

    private fun cancelRequestCode(context: Context, requestCode: Int) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_FIRE_REMINDER
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) am.cancel(pi)
    }

    fun occurrenceNotifId(occurrenceId: Long): Int = (20000 + (occurrenceId % 50000)).toInt()
}

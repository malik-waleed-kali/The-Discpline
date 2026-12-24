package com.example.notifications

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.DisciplineApplication
import com.example.data.model.TaskStatus
import com.example.domain.DateUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val app = context.applicationContext as? DisciplineApplication ?: run {
            pendingResult.finish()
            return
        }
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = app.preferencesManager.getSettingsOnce()
                when (intent.action) {
                    NotificationHelper.ACTION_FIRE_REMINDER -> {
                        val notifId = intent.getIntExtra(NotificationHelper.EXTRA_NOTIF_ID, 1001)
                        val title = intent.getStringExtra(NotificationHelper.EXTRA_TITLE) ?: "Discipline Reminder"
                        val body = intent.getStringExtra(NotificationHelper.EXTRA_BODY) ?: "Time for your scheduled task."
                        val channel = intent.getStringExtra(NotificationHelper.EXTRA_CHANNEL) ?: NotificationHelper.CHANNEL_TASKS
                        val occId = intent.getLongExtra(NotificationHelper.EXTRA_OCCURRENCE_ID, -1L)
                        val nav = intent.getStringExtra(NotificationHelper.EXTRA_NAV_TARGET) ?: "today"
                        NotificationHelper.showNotification(
                            context, notifId, channel, title, body, occId, nav,
                            settings.notificationSound, settings.notificationVibration
                        )
                    }
                    NotificationHelper.ACTION_MARK_DONE -> {
                        val occId = intent.getLongExtra(NotificationHelper.EXTRA_OCCURRENCE_ID, -1L)
                        val notifId = intent.getIntExtra(NotificationHelper.EXTRA_NOTIF_ID, -1)
                        if (occId > 0L) {
                            app.repository.setOccurrenceStatus(occId, TaskStatus.COMPLETED)
                        }
                        if (notifId > 0) {
                            context.getSystemService(NotificationManager::class.java)?.cancel(notifId)
                        }
                    }
                    NotificationHelper.ACTION_SNOOZE -> {
                        val occId = intent.getLongExtra(NotificationHelper.EXTRA_OCCURRENCE_ID, -1L)
                        val notifId = intent.getIntExtra(NotificationHelper.EXTRA_NOTIF_ID, 1001)
                        val title = intent.getStringExtra(NotificationHelper.EXTRA_TITLE) ?: "Task Reminder"
                        val body = intent.getStringExtra(NotificationHelper.EXTRA_BODY) ?: ""
                        val channel = intent.getStringExtra(NotificationHelper.EXTRA_CHANNEL) ?: NotificationHelper.CHANNEL_TASKS
                        context.getSystemService(NotificationManager::class.java)?.cancel(notifId)
                        NotificationHelper.scheduleSnooze(
                            context, notifId, occId, title, body, channel, settings.snoozeDurationMinutes
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val pendingResult = goAsync()
            val app = context.applicationContext as? DisciplineApplication ?: run {
                pendingResult.finish()
                return
            }
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val today = DateUtil.todayIso()
                    app.repository.ensureDateInitialized(today)
                    app.repository.runOverdueSweep()
                    app.repository.rescheduleAllNotifications()
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}

class OverdueCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as? DisciplineApplication ?: return Result.success()
        val today = DateUtil.todayIso()
        app.repository.ensureDateInitialized(today)
        app.repository.runOverdueSweep()
        app.repository.refreshWidget()
        return Result.success()
    }
}

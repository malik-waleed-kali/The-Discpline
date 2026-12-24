package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.example.DisciplineApplication
import com.example.MainActivity
import com.example.R
import com.example.data.model.PrayerType
import com.example.data.model.TaskStatus
import com.example.domain.DateUtil
import com.example.domain.TaskStatusEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DisciplineWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateWidgets(context, appWidgetManager, appWidgetIds)
            } finally {
                pending.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH -> {
                val manager = AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(ComponentName(context, DisciplineWidgetProvider::class.java))
                if (ids.isNotEmpty()) {
                    val pending = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            updateWidgets(context, manager, ids)
                        } finally {
                            pending.finish()
                        }
                    }
                }
            }
            ACTION_COMPLETE_NEXT -> {
                val occId = intent.getLongExtra(EXTRA_NEXT_OCC_ID, -1L)
                val pending = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val app = context.applicationContext as? DisciplineApplication
                        if (app != null && occId > 0L) {
                            app.repository.setOccurrenceStatus(occId, TaskStatus.COMPLETED)
                        }
                        val manager = AppWidgetManager.getInstance(context)
                        val ids = manager.getAppWidgetIds(ComponentName(context, DisciplineWidgetProvider::class.java))
                        updateWidgets(context, manager, ids)
                    } finally {
                        pending.finish()
                    }
                }
            }
        }
    }

    private suspend fun updateWidgets(
        context: Context,
        manager: AppWidgetManager,
        ids: IntArray
    ) {
        val app = context.applicationContext as? DisciplineApplication ?: return
        val today = DateUtil.todayIso()
        val nowMin = DateUtil.currentMinutesOfDay()
        app.repository.ensureDateInitialized(today)
        val settings = app.preferencesManager.getSettingsOnce()
        val occs = app.database.taskDao().getAllOccurrencesForDateOnce(today).filter { !it.isDisabledForDate }
        val completed = occs.count { it.status == TaskStatus.COMPLETED.name }
        val total = occs.size
        val pct = if (total > 0) (completed * 100) / total else 0
        val hero = TaskStatusEngine.pickHeroTask(occs, today, nowMin, settings.dayEndMinutes)?.first

        val nextPrayer = PrayerType.entries
            .mapNotNull { p -> settings.manualPrayerTime(p)?.let { p to it } }
            .filter { it.second >= nowMin }
            .minByOrNull { it.second }

        val prayerText = if (nextPrayer != null) {
            "Next Prayer: ${nextPrayer.first.displayName} • ${DateUtil.formatTime(nextPrayer.second, settings.use24HourFormat)}"
        } else {
            "Tap to configure prayer times"
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_discipline)
            views.setOnClickPendingIntent(R.id.widget_root, openPending)
            views.setTextViewText(R.id.widget_date, DateUtil.formatDisplayDate(today))
            views.setTextViewText(R.id.widget_progress_text, "$completed/$total ($pct%)")
            views.setProgressBar(R.id.widget_progress_bar, 100, pct, false)
            views.setTextViewText(R.id.widget_next_prayer, prayerText)

            if (hero != null) {
                views.setTextViewText(R.id.widget_next_label, "UP NEXT")
                views.setTextViewText(R.id.widget_next_task, hero.titleSnapshot)
                views.setViewVisibility(R.id.widget_btn_complete, View.VISIBLE)
                val completeIntent = Intent(context, DisciplineWidgetProvider::class.java).apply {
                    action = ACTION_COMPLETE_NEXT
                    putExtra(EXTRA_NEXT_OCC_ID, hero.occurrenceId)
                }
                val completePending = PendingIntent.getBroadcast(
                    context, id + 3000, completeIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_btn_complete, completePending)
            } else {
                views.setTextViewText(R.id.widget_next_label, "ALL SET")
                views.setTextViewText(R.id.widget_next_task, "All tasks complete!")
                views.setViewVisibility(R.id.widget_btn_complete, View.GONE)
            }
            manager.updateAppWidget(id, views)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.aistudio.discipline.WIDGET_REFRESH"
        const val ACTION_COMPLETE_NEXT = "com.aistudio.discipline.WIDGET_COMPLETE_NEXT"
        const val EXTRA_NEXT_OCC_ID = "extra_next_occ_id"

        fun triggerRefresh(context: Context) {
            val intent = Intent(context, DisciplineWidgetProvider::class.java).apply {
                action = ACTION_REFRESH
            }
            context.sendBroadcast(intent)
        }
    }
}

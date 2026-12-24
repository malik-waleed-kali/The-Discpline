package com.example

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.repository.DisciplineRepository
import com.example.notifications.NotificationHelper
import com.example.notifications.OverdueCheckWorker
import java.util.concurrent.TimeUnit

class DisciplineApplication : Application() {
    lateinit var database: AppDatabase
        private set
    lateinit var preferencesManager: PreferencesManager
        private set
    lateinit var repository: DisciplineRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        preferencesManager = PreferencesManager(this)
        repository = DisciplineRepository(this, database, preferencesManager)
        NotificationHelper.createChannels(this)

        runCatching {
            val sweepRequest = PeriodicWorkRequestBuilder<OverdueCheckWorker>(1, TimeUnit.HOURS)
                .build()
            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "overdue_sweep_worker",
                ExistingPeriodicWorkPolicy.KEEP,
                sweepRequest
            )
        }
    }
}

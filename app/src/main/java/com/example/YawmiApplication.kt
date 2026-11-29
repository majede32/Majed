package com.example

import android.app.Application
import com.example.data.YawmiRepository
import com.example.data.local.DailyProgressSqliteStore
import com.example.data.local.SettingsDataStore
import com.example.notifications.QuietReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class YawmiApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val progressStore: DailyProgressSqliteStore by lazy { DailyProgressSqliteStore(this) }
    val settingsDataStore: SettingsDataStore by lazy { SettingsDataStore(this) }
    val repository: YawmiRepository by lazy {
        YawmiRepository(
            store = progressStore,
            settingsDataStore = settingsDataStore
        )
    }

    override fun onCreate() {
        super.onCreate()
        QuietReminderScheduler.createNotificationChannel(this)
        appScope.launch {
            val settings = settingsDataStore.settingsFlow.first()
            if (settings.notificationsEnabled) {
                QuietReminderScheduler.rescheduleReminders(this@YawmiApplication, settings)
            }
        }
    }
}

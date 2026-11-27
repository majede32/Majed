package com.example

import android.app.Application
import com.example.data.YawmiRepository
import com.example.data.local.DailyProgressSqliteStore
import com.example.data.local.SettingsDataStore
import com.example.notifications.QuietReminderScheduler

class YawmiApplication : Application() {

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
    }
}

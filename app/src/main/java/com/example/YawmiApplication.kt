package com.example

import android.app.Application
import com.example.data.YawmiRepository
import com.example.data.local.SettingsDataStore
import com.example.data.local.YawmiDatabase
import com.example.notifications.QuietReminderScheduler

class YawmiApplication : Application() {

    val database: YawmiDatabase by lazy { YawmiDatabase.getInstance(this) }
    val settingsDataStore: SettingsDataStore by lazy { SettingsDataStore(this) }
    val repository: YawmiRepository by lazy {
        YawmiRepository(
            dao = database.dailyProgressDao(),
            settingsDataStore = settingsDataStore
        )
    }

    override fun onCreate() {
        super.onCreate()
        QuietReminderScheduler.createNotificationChannel(this)
    }
}

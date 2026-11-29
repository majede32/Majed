package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.yawmiDataStore: DataStore<Preferences> by preferencesDataStore(name = "yawmi_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val CITY_ID = stringPreferencesKey("city_id")
        val USE_DEVICE_LOCATION = booleanPreferencesKey("use_device_location")
        val CUSTOM_LAT = doublePreferencesKey("custom_lat")
        val CUSTOM_LON = doublePreferencesKey("custom_lon")
        val CUSTOM_LOC_NAME = stringPreferencesKey("custom_loc_name")
        val WORK_START_HOUR = intPreferencesKey("work_start_hour")
        val WORK_START_MIN = intPreferencesKey("work_start_min")
        val WORK_END_HOUR = intPreferencesKey("work_end_hour")
        val WORK_END_MIN = intPreferencesKey("work_end_min")
        val REST_DAYS = stringSetPreferencesKey("rest_days")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val MUTE_DURING_WORK = booleanPreferencesKey("mute_during_work")
        val MORNING_REMINDER = booleanPreferencesKey("morning_reminder")
        val PRAYER_REMINDER = booleanPreferencesKey("prayer_reminder")
        val EVENING_MUHASABAH = booleanPreferencesKey("evening_muhasabah")
    }

    val settingsFlow: Flow<UserSettings> = context.yawmiDataStore.data.map(::prefsToSettings)

    private fun prefsToSettings(prefs: Preferences): UserSettings {
        val restDayStrings = prefs[Keys.REST_DAYS]
        val restDays = restDayStrings?.mapNotNull { it.toIntOrNull() }?.toSet() ?: setOf(1, 7)

        return UserSettings(
            cityId = prefs[Keys.CITY_ID] ?: "tunis",
            useDeviceLocation = prefs[Keys.USE_DEVICE_LOCATION] ?: false,
            customLatitude = prefs[Keys.CUSTOM_LAT],
            customLongitude = prefs[Keys.CUSTOM_LON],
            customLocationName = prefs[Keys.CUSTOM_LOC_NAME],
            workStartHour = prefs[Keys.WORK_START_HOUR] ?: 9,
            workStartMinute = prefs[Keys.WORK_START_MIN] ?: 0,
            workEndHour = prefs[Keys.WORK_END_HOUR] ?: 17,
            workEndMinute = prefs[Keys.WORK_END_MIN] ?: 0,
            restDays = restDays,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: false,
            muteDuringWork = prefs[Keys.MUTE_DURING_WORK] ?: false,
            morningReminderEnabled = prefs[Keys.MORNING_REMINDER] ?: true,
            prayerReminderEnabled = prefs[Keys.PRAYER_REMINDER] ?: true,
            eveningMuhasabahEnabled = prefs[Keys.EVENING_MUHASABAH] ?: true
        )
    }

    suspend fun selectCity(cityId: String): UserSettings {
        val updatedPrefs = context.yawmiDataStore.edit { prefs ->
            prefs[Keys.CITY_ID] = cityId
            prefs[Keys.USE_DEVICE_LOCATION] = false
        }
        return prefsToSettings(updatedPrefs)
    }

    suspend fun setDeviceCoordinates(lat: Double, lon: Double, label: String): UserSettings {
        val updatedPrefs = context.yawmiDataStore.edit { prefs ->
            prefs[Keys.USE_DEVICE_LOCATION] = true
            prefs[Keys.CUSTOM_LAT] = lat
            prefs[Keys.CUSTOM_LON] = lon
            prefs[Keys.CUSTOM_LOC_NAME] = label
        }
        return prefsToSettings(updatedPrefs)
    }

    suspend fun updateWorkHours(
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int
    ): UserSettings {
        val updatedPrefs = context.yawmiDataStore.edit { prefs ->
            prefs[Keys.WORK_START_HOUR] = startHour
            prefs[Keys.WORK_START_MIN] = startMinute
            prefs[Keys.WORK_END_HOUR] = endHour
            prefs[Keys.WORK_END_MIN] = endMinute
        }
        return prefsToSettings(updatedPrefs)
    }

    suspend fun toggleRestDay(dayOfWeek: Int): UserSettings {
        val updatedPrefs = context.yawmiDataStore.edit { prefs ->
            val current = prefs[Keys.REST_DAYS]?.mapNotNull { it.toIntOrNull() }?.toMutableSet()
                ?: mutableSetOf(1, 7)
            if (current.contains(dayOfWeek)) {
                current.remove(dayOfWeek)
            } else {
                current.add(dayOfWeek)
            }
            prefs[Keys.REST_DAYS] = current.map { it.toString() }.toSet()
        }
        return prefsToSettings(updatedPrefs)
    }

    suspend fun updateNotificationSettings(
        notificationsEnabled: Boolean? = null,
        muteDuringWork: Boolean? = null,
        morningReminder: Boolean? = null,
        prayerReminder: Boolean? = null,
        eveningMuhasabah: Boolean? = null
    ): UserSettings {
        val updatedPrefs = context.yawmiDataStore.edit { prefs ->
            notificationsEnabled?.let { prefs[Keys.NOTIFICATIONS_ENABLED] = it }
            muteDuringWork?.let { prefs[Keys.MUTE_DURING_WORK] = it }
            morningReminder?.let { prefs[Keys.MORNING_REMINDER] = it }
            prayerReminder?.let { prefs[Keys.PRAYER_REMINDER] = it }
            eveningMuhasabah?.let { prefs[Keys.EVENING_MUHASABAH] = it }
        }
        return prefsToSettings(updatedPrefs)
    }
}

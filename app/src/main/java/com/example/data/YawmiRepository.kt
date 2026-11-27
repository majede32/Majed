package com.example.data

import com.example.data.local.DailyProgressEntity
import com.example.data.local.DailyProgressSqliteStore
import com.example.data.local.SettingsDataStore
import com.example.domain.DailyPrayerTimes
import com.example.domain.PrayerTimesCalculator
import com.example.domain.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class YawmiRepository(
    private val store: DailyProgressSqliteStore,
    private val settingsDataStore: SettingsDataStore
) {
    private val writeMutex = Mutex()
    val settingsFlow: Flow<UserSettings> = settingsDataStore.settingsFlow

    fun todayIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Calendar.getInstance().time)
    }

    fun observeTodayProgress(): Flow<DailyProgressEntity?> = store.observeDay(todayIso())

    fun observeRecentDays(): Flow<List<DailyProgressEntity>> = store.observeRecentDays()

    suspend fun toggleProgramItem(itemId: String) = writeMutex.withLock {
        val dateIso = todayIso()
        val current = store.getDayOnce(dateIso) ?: DailyProgressEntity(dateIso = dateIso)
        val set = current.completedSet().toMutableSet()
        if (set.contains(itemId)) {
            set.remove(itemId)
        } else {
            set.add(itemId)
        }
        store.upsert(
            current.copy(
                completedItemIds = set.joinToString(","),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveDailyGoal(goalText: String) = writeMutex.withLock {
        val dateIso = todayIso()
        val current = store.getDayOnce(dateIso) ?: DailyProgressEntity(dateIso = dateIso)
        store.upsert(
            current.copy(
                dailyGoalText = goalText.trim(),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun setTodayRestDayOverride(isRestDay: Boolean) = writeMutex.withLock {
        val dateIso = todayIso()
        val current = store.getDayOnce(dateIso) ?: DailyProgressEntity(dateIso = dateIso)
        store.upsert(
            current.copy(
                isRestDayOverride = isRestDay,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveMuhasabah(
        goodMoment: String,
        improveMoment: String,
        sincereWorkChecked: Boolean,
        noInjusticeChecked: Boolean,
        istighfarCount: Int
    ) = writeMutex.withLock {
        val dateIso = todayIso()
        val current = store.getDayOnce(dateIso) ?: DailyProgressEntity(dateIso = dateIso)
        val completed = current.completedSet().toMutableSet()
        if (goodMoment.isNotBlank() || sincereWorkChecked || istighfarCount > 0) {
            completed.add("nightly_muhasabah")
        }
        store.upsert(
            current.copy(
                completedItemIds = completed.joinToString(","),
                goodMomentText = goodMoment.trim(),
                improveMomentText = improveMoment.trim(),
                sincereWorkChecked = sincereWorkChecked,
                noInjusticeChecked = noInjusticeChecked,
                istighfarCount = istighfarCount,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    fun calculateTodayPrayers(settings: UserSettings): DailyPrayerTimes {
        val cal = Calendar.getInstance()
        return if (settings.useDeviceLocation && settings.customLatitude != null && settings.customLongitude != null) {
            PrayerTimesCalculator.calculateForCalendar(
                calendar = cal,
                latitude = settings.customLatitude,
                longitude = settings.customLongitude,
                locationLabel = settings.customLocationName ?: "موقعي في تونس"
            )
        } else {
            val city = PrayerTimesCalculator.cityById(settings.cityId)
            PrayerTimesCalculator.calculateForCalendar(
                calendar = cal,
                latitude = city.latitude,
                longitude = city.longitude,
                locationLabel = city.arabicName
            )
        }
    }

    suspend fun selectCity(cityId: String) = settingsDataStore.selectCity(cityId)

    suspend fun setDeviceCoordinates(lat: Double, lon: Double, label: String) =
        settingsDataStore.setDeviceCoordinates(lat, lon, label)

    suspend fun updateWorkHours(startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) =
        settingsDataStore.updateWorkHours(startHour, startMinute, endHour, endMinute)

    suspend fun toggleRestDay(dayOfWeek: Int) = settingsDataStore.toggleRestDay(dayOfWeek)

    suspend fun updateNotificationSettings(
        notificationsEnabled: Boolean? = null,
        muteDuringWork: Boolean? = null,
        morningReminder: Boolean? = null,
        prayerReminder: Boolean? = null,
        eveningMuhasabah: Boolean? = null
    ) = settingsDataStore.updateNotificationSettings(
        notificationsEnabled, muteDuringWork, morningReminder, prayerReminder, eveningMuhasabah
    )
}

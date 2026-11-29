package com.example.data

import com.example.data.local.DailyProgressEntity
import com.example.data.local.DailyProgressSqliteStore
import com.example.data.local.SettingsDataStore
import com.example.domain.DailyPrayerTimes
import com.example.domain.PrayerTimesCalculator
import com.example.domain.UserSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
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

    fun todayIso(calendar: Calendar = Calendar.getInstance()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(calendar.time)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeTodayProgress(
        dateIsoFlow: Flow<String> = flowOf(todayIso())
    ): Flow<DailyProgressEntity?> =
        dateIsoFlow.distinctUntilChanged().flatMapLatest { dateIso ->
            store.observeDay(dateIso)
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeTodayDhikrCounts(
        dateIsoFlow: Flow<String> = flowOf(todayIso())
    ): Flow<Map<String, Int>> =
        dateIsoFlow.distinctUntilChanged().flatMapLatest { dateIso ->
            store.observeDhikrCounts(dateIso)
        }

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

    suspend fun incrementDhikr(dhikrId: String, target: Int) = writeMutex.withLock {
        val dateIso = todayIso()
        val current = store.getDhikrCountOnce(dateIso, dhikrId)
        if (current < target) {
            store.upsertDhikrCount(
                dateIso = dateIso,
                dhikrId = dhikrId,
                count = current + 1
            )
        }
    }

    suspend fun resetDhikr(dhikrId: String) = writeMutex.withLock {
        val dateIso = todayIso()
        store.upsertDhikrCount(
            dateIso = dateIso,
            dhikrId = dhikrId,
            count = 0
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

    fun calculateTodayPrayers(
        settings: UserSettings,
        calendar: Calendar = Calendar.getInstance()
    ): DailyPrayerTimes {
        return if (settings.useDeviceLocation && settings.customLatitude != null && settings.customLongitude != null) {
            PrayerTimesCalculator.calculateForCalendar(
                calendar = calendar,
                latitude = settings.customLatitude,
                longitude = settings.customLongitude,
                locationLabel = settings.customLocationName ?: "موقعي في تونس"
            )
        } else {
            val city = PrayerTimesCalculator.cityById(settings.cityId)
            PrayerTimesCalculator.calculateForCalendar(
                calendar = calendar,
                latitude = city.latitude,
                longitude = city.longitude,
                locationLabel = city.arabicName
            )
        }
    }

    suspend fun selectCity(cityId: String): UserSettings = settingsDataStore.selectCity(cityId)

    suspend fun setDeviceCoordinates(lat: Double, lon: Double, label: String): UserSettings =
        settingsDataStore.setDeviceCoordinates(lat, lon, label)

    suspend fun updateWorkHours(
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int
    ): UserSettings = settingsDataStore.updateWorkHours(startHour, startMinute, endHour, endMinute)

    suspend fun toggleRestDay(dayOfWeek: Int): UserSettings = settingsDataStore.toggleRestDay(dayOfWeek)

    suspend fun updateNotificationSettings(
        notificationsEnabled: Boolean? = null,
        muteDuringWork: Boolean? = null,
        morningReminder: Boolean? = null,
        prayerReminder: Boolean? = null,
        eveningMuhasabah: Boolean? = null
    ): UserSettings = settingsDataStore.updateNotificationSettings(
        notificationsEnabled, muteDuringWork, morningReminder, prayerReminder, eveningMuhasabah
    )
}

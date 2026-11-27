package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.YawmiRepository
import com.example.data.local.DailyProgressSqliteStore
import com.example.data.local.SettingsDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class YawmiRepositoryAndStoreTest {

    private lateinit var store: DailyProgressSqliteStore
    private lateinit var repository: YawmiRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("yawmi_maa_allah.db")
        store = DailyProgressSqliteStore(context)
        repository = YawmiRepository(store, SettingsDataStore(context))
    }

    @Test
    fun toggleProgramItemPersistsAndUnchecksCleanly() = runBlocking {
        withTimeout(10_000L) {
            repository.toggleProgramItem("morning_adhkar")
            val afterAdd = store.getDayOnce(repository.todayIso())
            assertNotNull(afterAdd)
            assertTrue(afterAdd!!.completedSet().contains("morning_adhkar"))

            repository.toggleProgramItem("morning_adhkar")
            val afterRemove = store.getDayOnce(repository.todayIso())
            assertFalse(afterRemove!!.completedSet().contains("morning_adhkar"))
        }
    }

    @Test
    fun saveDailyGoalAndRestDayOverridePersist() = runBlocking {
        withTimeout(10_000L) {
            repository.saveDailyGoal("  إتقان التقرير الشهري  ")
            repository.setTodayRestDayOverride(true)

            val saved = store.getDayOnce(repository.todayIso())
            assertNotNull(saved)
            assertEquals("إتقان التقرير الشهري", saved!!.dailyGoalText)
            assertEquals(true, saved.isRestDayOverride)
        }
    }

    @Test
    fun saveMuhasabahStoresReflectionAndCompletesNightlyCheck() = runBlocking {
        withTimeout(10_000L) {
            repository.saveMuhasabah(
                goodMoment = "ضبط النفس أثناء نقاش العمل",
                improveMoment = "التبكير لأذكار الصباح",
                sincereWorkChecked = true,
                noInjusticeChecked = true,
                istighfarCount = 12
            )

            val saved = store.getDayOnce(repository.todayIso())
            assertNotNull(saved)
            assertEquals("ضبط النفس أثناء نقاش العمل", saved!!.goodMomentText)
            assertEquals("التبكير لأذكار الصباح", saved.improveMomentText)
            assertTrue(saved.sincereWorkChecked)
            assertTrue(saved.noInjusticeChecked)
            assertEquals(12, saved.istighfarCount)
            assertTrue(saved.completedSet().contains("nightly_muhasabah"))
        }
    }

    @Test
    fun selectCityUpdatesPrayerTimesLabel() = runBlocking {
        withTimeout(10_000L) {
            repository.selectCity("kairouan")
            val settings = repository.settingsFlow.first { it.cityId == "kairouan" }
            val prayers = repository.calculateTodayPrayers(settings)

            assertEquals("kairouan", settings.cityId)
            assertEquals("القيروان", prayers.locationLabel)
        }
    }
}

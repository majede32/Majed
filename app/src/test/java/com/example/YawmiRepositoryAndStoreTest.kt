package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import com.example.data.YawmiRepository
import com.example.data.local.DailyProgressEntity
import com.example.data.local.DailyProgressSqliteStore
import com.example.data.local.SettingsDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class YawmiRepositoryAndStoreTest {

    private lateinit var context: Context
    private lateinit var store: DailyProgressSqliteStore
    private lateinit var repository: YawmiRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        context.deleteDatabase(DailyProgressSqliteStore.DB_NAME)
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
            val updated = repository.selectCity("kairouan")
            val prayers = repository.calculateTodayPrayers(updated)

            assertEquals("kairouan", updated.cityId)
            assertEquals("القيروان", prayers.locationLabel)
        }
    }

    @Test
    fun dhikrCountsPersistAcrossStoreInstances() = runBlocking {
        withTimeout(10_000L) {
            repository.incrementDhikr("m_hasbi_allah", target = 7)
            repository.incrementDhikr("m_hasbi_allah", target = 7)

            val reopenedStore = DailyProgressSqliteStore(context)
            val persisted = reopenedStore.observeDhikrCounts(repository.todayIso()).first()
            assertEquals(2, persisted["m_hasbi_allah"])

            reopenedStore.close()
        }
    }

    @Test
    fun observeTodayProgressRollsOverWhenDateChanges() = runBlocking {
        withTimeout(10_000L) {
            store.upsert(DailyProgressEntity(dateIso = "2026-11-29", dailyGoalText = "هدف الأمس"))
            store.upsert(DailyProgressEntity(dateIso = "2026-11-30", dailyGoalText = "هدف اليوم الجديد"))

            val dateFlow = MutableStateFlow("2026-11-29")
            val progressFlow = repository.observeTodayProgress(dateFlow)

            assertEquals("هدف الأمس", progressFlow.first()?.dailyGoalText)

            dateFlow.value = "2026-11-30"
            assertEquals("هدف اليوم الجديد", progressFlow.first { it?.dateIso == "2026-11-30" }?.dailyGoalText)

            dateFlow.value = "2026-12-01"
            assertNull(progressFlow.first { it == null })
        }
    }

    @Test
    fun onUpgradeFromV1ToV2PreservesDailyProgressAndCreatesDhikrTable() = runBlocking {
        withTimeout(10_000L) {
            store.close()
            context.deleteDatabase(DailyProgressSqliteStore.DB_NAME)

            val dbFile = context.getDatabasePath(DailyProgressSqliteStore.DB_NAME)
            dbFile.parentFile?.mkdirs()
            val v1Db = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
            v1Db.execSQL(
                """
                CREATE TABLE daily_progress (
                    dateIso TEXT PRIMARY KEY,
                    completedItemIds TEXT NOT NULL DEFAULT '',
                    dailyGoalText TEXT NOT NULL DEFAULT '',
                    isRestDayOverride INTEGER,
                    goodMomentText TEXT NOT NULL DEFAULT '',
                    improveMomentText TEXT NOT NULL DEFAULT '',
                    sincereWorkChecked INTEGER NOT NULL DEFAULT 0,
                    noInjusticeChecked INTEGER NOT NULL DEFAULT 0,
                    istighfarCount INTEGER NOT NULL DEFAULT 0,
                    updatedAtMillis INTEGER NOT NULL DEFAULT 0
                )
                """.trimIndent()
            )
            v1Db.execSQL(
                "INSERT INTO daily_progress (dateIso, dailyGoalText) VALUES ('2026-11-28', 'محفوظ قبل التحديث')"
            )
            v1Db.version = 1
            v1Db.close()

            val upgradedStore = DailyProgressSqliteStore(context)
            val existing = upgradedStore.getDayOnce("2026-11-28")
            assertNotNull(existing)
            assertEquals("محفوظ قبل التحديث", existing!!.dailyGoalText)

            upgradedStore.upsertDhikrCount("2026-11-28", "m_subhan", 3)
            assertEquals(3, upgradedStore.getDhikrCountOnce("2026-11-28", "m_subhan"))
            upgradedStore.close()
        }
    }
}

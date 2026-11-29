package com.example.data.local

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class DailyProgressSqliteStore(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    private val changeSignal = MutableStateFlow(0L)

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(CREATE_DAILY_TABLE_SQL)
        db.execSQL(CREATE_DHIKR_TABLE_SQL)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL(CREATE_DHIKR_TABLE_SQL)
        }
    }

    fun observeDay(dateIso: String): Flow<DailyProgressEntity?> =
        changeSignal.map { queryDaySync(dateIso) }.flowOn(Dispatchers.IO)

    fun observeRecentDays(): Flow<List<DailyProgressEntity>> =
        changeSignal.map { queryRecentDaysSync() }.flowOn(Dispatchers.IO)

    fun observeDhikrCounts(dateIso: String): Flow<Map<String, Int>> =
        changeSignal.map { queryDhikrCountsSync(dateIso) }.flowOn(Dispatchers.IO)

    suspend fun getDayOnce(dateIso: String): DailyProgressEntity? = withContext(Dispatchers.IO) {
        queryDaySync(dateIso)
    }

    suspend fun getDhikrCountOnce(dateIso: String, dhikrId: String): Int = withContext(Dispatchers.IO) {
        readableDatabase.rawQuery(
            "SELECT count FROM $DHIKR_TABLE_NAME WHERE dateIso = ? AND dhikrId = ? LIMIT 1",
            arrayOf(dateIso, dhikrId)
        ).use { cursor ->
            if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    suspend fun upsert(entity: DailyProgressEntity) = withContext(Dispatchers.IO) {
        val values = ContentValues().apply {
            put("dateIso", entity.dateIso)
            put("completedItemIds", entity.completedItemIds)
            put("dailyGoalText", entity.dailyGoalText)
            if (entity.isRestDayOverride == null) {
                putNull("isRestDayOverride")
            } else {
                put("isRestDayOverride", if (entity.isRestDayOverride) 1 else 0)
            }
            put("goodMomentText", entity.goodMomentText)
            put("improveMomentText", entity.improveMomentText)
            put("sincereWorkChecked", if (entity.sincereWorkChecked) 1 else 0)
            put("noInjusticeChecked", if (entity.noInjusticeChecked) 1 else 0)
            put("istighfarCount", entity.istighfarCount)
            put("updatedAtMillis", entity.updatedAtMillis)
        }
        writableDatabase.insertWithOnConflict(
            TABLE_NAME,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
        changeSignal.value += 1
    }

    suspend fun upsertDhikrCount(
        dateIso: String,
        dhikrId: String,
        count: Int,
        updatedAtMillis: Long = System.currentTimeMillis()
    ) = withContext(Dispatchers.IO) {
        val values = ContentValues().apply {
            put("dateIso", dateIso)
            put("dhikrId", dhikrId)
            put("count", count.coerceAtLeast(0))
            put("updatedAtMillis", updatedAtMillis)
        }
        writableDatabase.insertWithOnConflict(
            DHIKR_TABLE_NAME,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
        changeSignal.value += 1
    }

    private fun queryDaySync(dateIso: String): DailyProgressEntity? {
        readableDatabase.rawQuery(
            "SELECT * FROM $TABLE_NAME WHERE dateIso = ? LIMIT 1",
            arrayOf(dateIso)
        ).use { cursor ->
            return if (cursor.moveToFirst()) readRow(cursor) else null
        }
    }

    private fun queryRecentDaysSync(): List<DailyProgressEntity> {
        val list = mutableListOf<DailyProgressEntity>()
        readableDatabase.rawQuery(
            "SELECT * FROM $TABLE_NAME ORDER BY dateIso DESC LIMIT 14",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                list.add(readRow(cursor))
            }
        }
        return list
    }

    private fun queryDhikrCountsSync(dateIso: String): Map<String, Int> {
        val counts = mutableMapOf<String, Int>()
        readableDatabase.rawQuery(
            "SELECT dhikrId, count FROM $DHIKR_TABLE_NAME WHERE dateIso = ?",
            arrayOf(dateIso)
        ).use { cursor ->
            while (cursor.moveToNext()) {
                counts[cursor.getString(0)] = cursor.getInt(1)
            }
        }
        return counts
    }

    private fun readRow(cursor: Cursor): DailyProgressEntity {
        val restIdx = cursor.getColumnIndexOrThrow("isRestDayOverride")
        val restOverride = if (cursor.isNull(restIdx)) null else cursor.getInt(restIdx) == 1
        return DailyProgressEntity(
            dateIso = cursor.getString(cursor.getColumnIndexOrThrow("dateIso")),
            completedItemIds = cursor.getString(cursor.getColumnIndexOrThrow("completedItemIds")),
            dailyGoalText = cursor.getString(cursor.getColumnIndexOrThrow("dailyGoalText")),
            isRestDayOverride = restOverride,
            goodMomentText = cursor.getString(cursor.getColumnIndexOrThrow("goodMomentText")),
            improveMomentText = cursor.getString(cursor.getColumnIndexOrThrow("improveMomentText")),
            sincereWorkChecked = cursor.getInt(cursor.getColumnIndexOrThrow("sincereWorkChecked")) == 1,
            noInjusticeChecked = cursor.getInt(cursor.getColumnIndexOrThrow("noInjusticeChecked")) == 1,
            istighfarCount = cursor.getInt(cursor.getColumnIndexOrThrow("istighfarCount")),
            updatedAtMillis = cursor.getLong(cursor.getColumnIndexOrThrow("updatedAtMillis"))
        )
    }

    companion object {
        const val DB_NAME = "yawmi_maa_allah.db"
        const val DB_VERSION = 2
        const val TABLE_NAME = "daily_progress"
        const val DHIKR_TABLE_NAME = "dhikr_progress"

        private val CREATE_DAILY_TABLE_SQL = """
            CREATE TABLE IF NOT EXISTS $TABLE_NAME (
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

        private val CREATE_DHIKR_TABLE_SQL = """
            CREATE TABLE IF NOT EXISTS $DHIKR_TABLE_NAME (
                dateIso TEXT NOT NULL,
                dhikrId TEXT NOT NULL,
                count INTEGER NOT NULL DEFAULT 0,
                updatedAtMillis INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY (dateIso, dhikrId)
            )
        """.trimIndent()
    }
}

package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyProgressDao {
    @Query("SELECT * FROM daily_progress WHERE dateIso = :dateIso LIMIT 1")
    fun observeDay(dateIso: String): Flow<DailyProgressEntity?>

    @Query("SELECT * FROM daily_progress WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getDayOnce(dateIso: String): DailyProgressEntity?

    @Query("SELECT * FROM daily_progress ORDER BY dateIso DESC LIMIT 14")
    fun observeRecentDays(): Flow<List<DailyProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyProgressEntity)
}

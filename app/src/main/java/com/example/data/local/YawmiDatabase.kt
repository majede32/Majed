package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [DailyProgressEntity::class],
    version = 1,
    exportSchema = false
)
abstract class YawmiDatabase : RoomDatabase() {
    abstract fun dailyProgressDao(): DailyProgressDao

    companion object {
        @Volatile
        private var INSTANCE: YawmiDatabase? = null

        fun getInstance(context: Context): YawmiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    YawmiDatabase::class.java,
                    "yawmi_maa_allah.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

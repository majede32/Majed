package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_progress")
data class DailyProgressEntity(
    @PrimaryKey val dateIso: String,
    val completedItemIds: String = "",
    val dailyGoalText: String = "",
    val isRestDayOverride: Boolean? = null,
    val goodMomentText: String = "",
    val improveMomentText: String = "",
    val sincereWorkChecked: Boolean = false,
    val noInjusticeChecked: Boolean = false,
    val istighfarCount: Int = 0,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    fun completedSet(): Set<String> =
        if (completedItemIds.isBlank()) emptySet()
        else completedItemIds.split(",").filter { it.isNotBlank() }.toSet()
}

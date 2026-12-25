package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TileStatus {
    PENDING,
    SAVED,
    MISSED
}

@Entity(tableName = "savings_tiles")
data class SavingsTileEntity(
    @PrimaryKey val dayNumber: Int,
    val status: String = TileStatus.PENDING.name,
    val savedDateEpochDay: Long? = null,
    val updatedAtMillis: Long = 0L
) {
    val tileStatus: TileStatus
        get() = runCatching { TileStatus.valueOf(status) }.getOrDefault(TileStatus.PENDING)
}

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val iconKey: String = "check",
    val createdEpochDay: Long,
    val isActive: Boolean = true
)

@Entity(
    tableName = "routine_logs",
    primaryKeys = ["routineId", "epochDay"]
)
data class RoutineLogEntity(
    val routineId: Long,
    val epochDay: Long,
    val completed: Boolean
)

@Entity(tableName = "dreams")
data class DreamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val targetAmount: Long,
    val iconKey: String = "sparkles",
    val imageUri: String? = null,
    val isActive: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

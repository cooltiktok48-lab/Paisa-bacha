package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingsTileDao {
    @Query("SELECT * FROM savings_tiles ORDER BY dayNumber ASC")
    fun observeAllTiles(): Flow<List<SavingsTileEntity>>

    @Query("SELECT COUNT(*) FROM savings_tiles")
    suspend fun getCount(): Int

    @Query("SELECT * FROM savings_tiles WHERE dayNumber = :dayNumber LIMIT 1")
    suspend fun getTile(dayNumber: Int): SavingsTileEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(tiles: List<SavingsTileEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTile(tile: SavingsTileEntity)

    @Query("UPDATE savings_tiles SET status = :status, savedDateEpochDay = :savedDateEpochDay, updatedAtMillis = :updatedAtMillis WHERE dayNumber = :dayNumber")
    suspend fun updateTileStatus(
        dayNumber: Int,
        status: String,
        savedDateEpochDay: Long?,
        updatedAtMillis: Long
    )
}

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routines WHERE isActive = 1 ORDER BY id ASC")
    fun observeActiveRoutines(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines ORDER BY id ASC")
    fun observeAllRoutines(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routine_logs ORDER BY epochDay DESC")
    fun observeAllLogs(): Flow<List<RoutineLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: RoutineEntity): Long

    @Query("UPDATE routines SET isActive = 0 WHERE id = :id")
    suspend fun archiveRoutine(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: RoutineLogEntity)
}

@Dao
interface DreamDao {
    @Query("SELECT * FROM dreams ORDER BY isActive DESC, createdAtMillis DESC")
    fun observeAllDreams(): Flow<List<DreamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDream(dream: DreamEntity): Long

    @Query("UPDATE dreams SET isActive = CASE WHEN id = :dreamId THEN 1 ELSE 0 END")
    suspend fun setActiveDream(dreamId: Long)

    @Query("DELETE FROM dreams WHERE id = :dreamId")
    suspend fun deleteDream(dreamId: Long)

    @Query("SELECT COUNT(*) FROM dreams")
    suspend fun getDreamCount(): Int
}

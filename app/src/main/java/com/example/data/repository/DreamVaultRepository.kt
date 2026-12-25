package com.example.data.repository

import com.example.data.local.DreamDao
import com.example.data.local.DreamEntity
import com.example.data.local.DreamVaultDatabase
import com.example.data.local.RoutineDao
import com.example.data.local.RoutineEntity
import com.example.data.local.RoutineLogEntity
import com.example.data.local.SavingsTileDao
import com.example.data.local.SavingsTileEntity
import com.example.data.local.TileStatus
import com.example.util.DateUtils
import kotlinx.coroutines.flow.Flow

sealed interface QuickSaveOutcome {
    data class Saved(val dayNumber: Int) : QuickSaveOutcome
    data class AlreadySaved(val requestedDay: Int, val suggestedDay: Int?) : QuickSaveOutcome
    data object InvalidAmount : QuickSaveOutcome
}

class DreamVaultRepository(
    private val savingsTileDao: SavingsTileDao,
    private val routineDao: RoutineDao,
    private val dreamDao: DreamDao
) {
    constructor(db: DreamVaultDatabase) : this(
        savingsTileDao = db.savingsTileDao(),
        routineDao = db.routineDao(),
        dreamDao = db.dreamDao()
    )

    val tilesFlow: Flow<List<SavingsTileEntity>> = savingsTileDao.observeAllTiles()
    val activeRoutinesFlow: Flow<List<RoutineEntity>> = routineDao.observeActiveRoutines()
    val allRoutinesFlow: Flow<List<RoutineEntity>> = routineDao.observeAllRoutines()
    val routineLogsFlow: Flow<List<RoutineLogEntity>> = routineDao.observeAllLogs()
    val dreamsFlow: Flow<List<DreamEntity>> = dreamDao.observeAllDreams()

    suspend fun ensureSeeded() {
        if (savingsTileDao.getCount() < 365) {
            val initialTiles = (1..365).map { day ->
                SavingsTileEntity(
                    dayNumber = day,
                    status = TileStatus.PENDING.name,
                    savedDateEpochDay = null,
                    updatedAtMillis = 0L
                )
            }
            savingsTileDao.insertAllIgnore(initialTiles)
        }
    }

    suspend fun setTileStatus(
        dayNumber: Int,
        status: TileStatus,
        savedDateEpochDay: Long? = null
    ) {
        if (dayNumber !in 1..365) return
        val resolvedDate = when (status) {
            TileStatus.SAVED -> savedDateEpochDay ?: DateUtils.todayEpochDay()
            TileStatus.PENDING, TileStatus.MISSED -> null
        }
        savingsTileDao.updateTileStatus(
            dayNumber = dayNumber,
            status = status.name,
            savedDateEpochDay = resolvedDate,
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    suspend fun quickSaveAmount(amount: Int, allTiles: List<SavingsTileEntity>): QuickSaveOutcome {
        if (amount !in 1..365) return QuickSaveOutcome.InvalidAmount
        val target = allTiles.firstOrNull { it.dayNumber == amount }
            ?: savingsTileDao.getTile(amount)
            ?: return QuickSaveOutcome.InvalidAmount

        return if (target.tileStatus == TileStatus.SAVED) {
            val nearestPending = allTiles
                .filter { it.tileStatus != TileStatus.SAVED }
                .minByOrNull { kotlin.math.abs(it.dayNumber - amount) }
                ?.dayNumber
            QuickSaveOutcome.AlreadySaved(amount, nearestPending)
        } else {
            setTileStatus(amount, TileStatus.SAVED, DateUtils.todayEpochDay())
            QuickSaveOutcome.Saved(amount)
        }
    }

    suspend fun addRoutine(title: String, iconKey: String): Long {
        val clean = title.trim()
        if (clean.isEmpty()) return -1L
        return routineDao.insertRoutine(
            RoutineEntity(
                title = clean,
                iconKey = iconKey,
                createdEpochDay = DateUtils.todayEpochDay(),
                isActive = true
            )
        )
    }

    suspend fun archiveRoutine(routineId: Long) {
        routineDao.archiveRoutine(routineId)
    }

    suspend fun setRoutineCompleted(routineId: Long, epochDay: Long, completed: Boolean) {
        routineDao.upsertLog(
            RoutineLogEntity(
                routineId = routineId,
                epochDay = epochDay,
                completed = completed
            )
        )
    }

    suspend fun addDream(
        name: String,
        targetAmount: Long,
        iconKey: String,
        imageUri: String?,
        makeActive: Boolean
    ): Long {
        val clean = name.trim()
        if (clean.isEmpty() || targetAmount <= 0L) return -1L
        val existingCount = dreamDao.getDreamCount()
        val shouldActivate = makeActive || existingCount == 0
        val newId = dreamDao.insertDream(
            DreamEntity(
                name = clean,
                targetAmount = targetAmount,
                iconKey = iconKey,
                imageUri = imageUri,
                isActive = shouldActivate,
                createdAtMillis = System.currentTimeMillis()
            )
        )
        if (shouldActivate && newId > 0L) {
            dreamDao.setActiveDream(newId)
        }
        return newId
    }

    suspend fun setActiveDream(dreamId: Long) {
        dreamDao.setActiveDream(dreamId)
    }

    suspend fun deleteDream(dreamId: Long) {
        dreamDao.deleteDream(dreamId)
    }
}

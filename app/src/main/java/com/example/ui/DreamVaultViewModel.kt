package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DreamEntity
import com.example.data.local.DreamVaultDatabase
import com.example.data.local.RoutineEntity
import com.example.data.local.RoutineLogEntity
import com.example.data.local.SavingsTileEntity
import com.example.data.local.TileStatus
import com.example.data.preferences.ReminderMode
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.DreamVaultRepository
import com.example.data.repository.QuickSaveOutcome
import com.example.notifications.NotificationHelper
import com.example.notifications.ReminderEngine
import com.example.notifications.ReminderMessage
import com.example.notifications.ReminderScheduler
import com.example.util.DateUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class GridFilter {
    ALL,
    SAVED,
    PENDING,
    MISSED
}

enum class RoutineDayStatus {
    ALL_COMPLETED,
    PARTIAL,
    MISSED
}

data class TodayRoutineItem(
    val routine: RoutineEntity,
    val completedToday: Boolean
)

data class RoutineHistoryDay(
    val epochDay: Long,
    val completedCount: Int,
    val totalCount: Int,
    val status: RoutineDayStatus,
    val completedTitles: List<String>,
    val missedTitles: List<String>
)

data class DreamProgressItem(
    val dream: DreamEntity,
    val currentSaved: Long,
    val progressFraction: Float,
    val remainingAmount: Long,
    val isUnlocked: Boolean
)

data class DreamVaultUiState(
    val isLoaded: Boolean = false,
    val tiles: List<SavingsTileEntity> = emptyList(),
    val totalSaved: Long = 0L,
    val totalGoal: Long = 66_795L,
    val progressFraction: Float = 0f,
    val completedDaysCount: Int = 0,
    val remainingDaysCount: Int = 365,
    val missedDaysCount: Int = 0,
    val currentStreak: Int = 0,
    val currentChallengeDay: Int = 1,
    val todayRecommendedTile: Int = 1,
    val hasSavedToday: Boolean = false,
    val todaySavedAmount: Long = 0L,
    val isPastDeadline: Boolean = false,
    val showDeadlineBanner: Boolean = false,
    val activeBannerMessage: ReminderMessage? = null,
    val simulatedPopupMessage: ReminderMessage? = null,
    val preferences: UserPreferences = UserPreferences(),
    val todayRoutines: List<TodayRoutineItem> = emptyList(),
    val routineHistory: List<RoutineHistoryDay> = emptyList(),
    val dreams: List<DreamProgressItem> = emptyList(),
    val activeDream: DreamProgressItem? = null
)

sealed interface UiFeedbackEvent {
    data class ToastMessage(val message: String) : UiFeedbackEvent
    data class QuickSaveResult(val outcome: QuickSaveOutcome) : UiFeedbackEvent
}

class DreamVaultViewModel(application: Application) : AndroidViewModel(application) {

    private val database = DreamVaultDatabase.getInstance(application)
    private val repository = DreamVaultRepository(database)
    private val preferencesRepository = UserPreferencesRepository(application)

    private val simulatedPopupFlow = MutableStateFlow<ReminderMessage?>(null)
    private val _events = MutableSharedFlow<UiFeedbackEvent>()
    val events: SharedFlow<UiFeedbackEvent> = _events.asSharedFlow()

    private val seedCounter = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            preferencesRepository.ensureChallengeStartInitialized()
            NotificationHelper.ensureChannel(application)
        }
    }

    val uiState: StateFlow<DreamVaultUiState> = combine(
        repository.tilesFlow,
        repository.activeRoutinesFlow,
        repository.allRoutinesFlow,
        repository.routineLogsFlow,
        repository.dreamsFlow,
        preferencesRepository.preferencesFlow,
        simulatedPopupFlow,
        seedCounter
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val tiles = values[0] as List<SavingsTileEntity>
        @Suppress("UNCHECKED_CAST")
        val activeRoutines = values[1] as List<RoutineEntity>
        @Suppress("UNCHECKED_CAST")
        val allRoutines = values[2] as List<RoutineEntity>
        @Suppress("UNCHECKED_CAST")
        val routineLogs = values[3] as List<RoutineLogEntity>
        @Suppress("UNCHECKED_CAST")
        val dreams = values[4] as List<DreamEntity>
        val prefs = values[5] as UserPreferences
        val simulatedPopup = values[6] as ReminderMessage?
        val seed = values[7] as Int

        buildUiState(
            tiles = tiles,
            activeRoutines = activeRoutines,
            allRoutines = allRoutines,
            routineLogs = routineLogs,
            dreams = dreams,
            prefs = prefs,
            simulatedPopup = simulatedPopup,
            seed = seed
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DreamVaultUiState()
    )

    private fun buildUiState(
        tiles: List<SavingsTileEntity>,
        activeRoutines: List<RoutineEntity>,
        allRoutines: List<RoutineEntity>,
        routineLogs: List<RoutineLogEntity>,
        dreams: List<DreamEntity>,
        prefs: UserPreferences,
        simulatedPopup: ReminderMessage?,
        seed: Int
    ): DreamVaultUiState {
        val today = DateUtils.todayEpochDay()
        val savedTiles = tiles.filter { it.tileStatus == TileStatus.SAVED }
        val missedTiles = tiles.filter { it.tileStatus == TileStatus.MISSED }

        val totalSaved = savedTiles.sumOf { it.dayNumber.toLong() }
        val totalGoal = 66_795L
        val progressFraction = (totalSaved.toFloat() / totalGoal.toFloat()).coerceIn(0f, 1f)
        val completedCount = savedTiles.size
        val remainingCount = (365 - completedCount).coerceAtLeast(0)

        val savedDates = savedTiles.mapNotNull { it.savedDateEpochDay }.toSet()
        val hasSavedToday = today in savedDates
        val todaySavedAmount = savedTiles
            .filter { it.savedDateEpochDay == today }
            .sumOf { it.dayNumber.toLong() }

        val streak = calculateStreak(savedDates, today)
        val challengeDay = ((today - prefs.challengeStartEpochDay).toInt() + 1).coerceIn(1, 365)

        val challengeTile = tiles.firstOrNull { it.dayNumber == challengeDay }
        val todayRecommendedTile = if (challengeTile != null && challengeTile.tileStatus != TileStatus.SAVED) {
            challengeDay
        } else {
            tiles.firstOrNull { it.tileStatus != TileStatus.SAVED }?.dayNumber ?: challengeDay
        }

        val (nowHour, nowMinute) = DateUtils.currentHourAndMinute()
        val isPastDeadline = nowHour > prefs.deadlineHour ||
            (nowHour == prefs.deadlineHour && nowMinute >= prefs.deadlineMinute)

        val dreamItems = dreams.map { dream ->
            val target = dream.targetAmount.coerceAtLeast(1L)
            val fraction = (totalSaved.toFloat() / target.toFloat()).coerceIn(0f, 1f)
            val remaining = (dream.targetAmount - totalSaved).coerceAtLeast(0L)
            DreamProgressItem(
                dream = dream,
                currentSaved = totalSaved,
                progressFraction = fraction,
                remainingAmount = remaining,
                isUnlocked = totalSaved >= dream.targetAmount
            )
        }
        val activeDream = dreamItems.firstOrNull { it.dream.isActive } ?: dreamItems.firstOrNull()

        val showBanner = !hasSavedToday && isPastDeadline && prefs.dismissedBannerEpochDay != today
        val bannerMessage = if (showBanner) {
            ReminderEngine.buildMessage(
                mode = prefs.reminderMode,
                dreamName = activeDream?.dream?.name,
                deadlineHour = prefs.deadlineHour,
                deadlineMinute = prefs.deadlineMinute,
                seedIndex = today.toInt() + seed
            )
        } else {
            null
        }

        val todayLogsByRoutine = routineLogs
            .filter { it.epochDay == today }
            .associateBy { it.routineId }

        val todayRoutineItems = activeRoutines.map { routine ->
            TodayRoutineItem(
                routine = routine,
                completedToday = todayLogsByRoutine[routine.id]?.completed == true
            )
        }

        val historyDays = buildRoutineHistory(
            activeRoutines = activeRoutines,
            allRoutines = allRoutines,
            logs = routineLogs,
            today = today
        )

        return DreamVaultUiState(
            isLoaded = tiles.isNotEmpty(),
            tiles = tiles,
            totalSaved = totalSaved,
            totalGoal = totalGoal,
            progressFraction = progressFraction,
            completedDaysCount = completedCount,
            remainingDaysCount = remainingCount,
            missedDaysCount = missedTiles.size,
            currentStreak = streak,
            currentChallengeDay = challengeDay,
            todayRecommendedTile = todayRecommendedTile,
            hasSavedToday = hasSavedToday,
            todaySavedAmount = todaySavedAmount,
            isPastDeadline = isPastDeadline,
            showDeadlineBanner = showBanner,
            activeBannerMessage = bannerMessage,
            simulatedPopupMessage = simulatedPopup,
            preferences = prefs,
            todayRoutines = todayRoutineItems,
            routineHistory = historyDays,
            dreams = dreamItems,
            activeDream = activeDream
        )
    }

    private fun calculateStreak(savedDates: Set<Long>, today: Long): Int {
        if (savedDates.isEmpty()) return 0
        var cursor = if (today in savedDates) today else today - 1
        var streak = 0
        while (cursor in savedDates) {
            streak++
            cursor--
        }
        return streak
    }

    private fun buildRoutineHistory(
        activeRoutines: List<RoutineEntity>,
        allRoutines: List<RoutineEntity>,
        logs: List<RoutineLogEntity>,
        today: Long
    ): List<RoutineHistoryDay> {
        if (allRoutines.isEmpty() && logs.isEmpty()) return emptyList()

        val logsByDay = logs.groupBy { it.epochDay }
        val routineMap = allRoutines.associateBy { it.id }

        val minDayCandidates = buildList {
            logs.minOfOrNull { it.epochDay }?.let { add(it) }
            activeRoutines.minOfOrNull { it.createdEpochDay }?.let { add(it) }
        }
        val earliestDay = (minDayCandidates.minOrNull() ?: today).coerceAtLeast(today - 60)

        val result = mutableListOf<RoutineHistoryDay>()
        for (day in today downTo earliestDay) {
            val dayLogs = logsByDay[day].orEmpty()
            val expectedRoutines = allRoutines.filter { routine ->
                (routine.isActive && routine.createdEpochDay <= day) ||
                    dayLogs.any { it.routineId == routine.id }
            }
            if (expectedRoutines.isEmpty()) continue

            val completedSet = dayLogs.filter { it.completed }.map { it.routineId }.toSet()
            val completedTitles = expectedRoutines
                .filter { it.id in completedSet }
                .map { routineMap[it.id]?.title ?: it.title }
            val missedTitles = expectedRoutines
                .filter { it.id !in completedSet }
                .map { routineMap[it.id]?.title ?: it.title }

            val total = expectedRoutines.size
            val done = completedTitles.size
            val status = when {
                done >= total -> RoutineDayStatus.ALL_COMPLETED
                done > 0 -> RoutineDayStatus.PARTIAL
                else -> RoutineDayStatus.MISSED
            }

            result.add(
                RoutineHistoryDay(
                    epochDay = day,
                    completedCount = done,
                    totalCount = total,
                    status = status,
                    completedTitles = completedTitles,
                    missedTitles = missedTitles
                )
            )
        }
        return result
    }

    fun updateTileStatus(dayNumber: Int, status: TileStatus) {
        viewModelScope.launch {
            repository.setTileStatus(dayNumber, status)
            val msg = when (status) {
                TileStatus.SAVED -> "Tile ₹$dayNumber locked into DreamVault!"
                TileStatus.MISSED -> "Tile ₹$dayNumber marked as missed"
                TileStatus.PENDING -> "Tile ₹$dayNumber reset to pending"
            }
            _events.emit(UiFeedbackEvent.ToastMessage(msg))
        }
    }

    fun quickSaveAmount(amount: Int) {
        viewModelScope.launch {
            val outcome = repository.quickSaveAmount(amount, uiState.value.tiles)
            _events.emit(UiFeedbackEvent.QuickSaveResult(outcome))
        }
    }

    fun addRoutine(title: String, iconKey: String) {
        viewModelScope.launch {
            repository.addRoutine(title, iconKey)
        }
    }

    fun archiveRoutine(routineId: Long) {
        viewModelScope.launch {
            repository.archiveRoutine(routineId)
        }
    }

    fun toggleRoutineToday(routineId: Long, completed: Boolean) {
        viewModelScope.launch {
            repository.setRoutineCompleted(routineId, DateUtils.todayEpochDay(), completed)
        }
    }

    fun addDream(
        name: String,
        targetAmount: Long,
        iconKey: String,
        imageUri: String?,
        makeActive: Boolean
    ) {
        viewModelScope.launch {
            repository.addDream(name, targetAmount, iconKey, imageUri, makeActive)
        }
    }

    fun setActiveDream(dreamId: Long) {
        viewModelScope.launch {
            repository.setActiveDream(dreamId)
        }
    }

    fun deleteDream(dreamId: Long) {
        viewModelScope.launch {
            repository.deleteDream(dreamId)
        }
    }

    fun setDeadlineTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            preferencesRepository.setDeadlineTime(hour, minute)
            ReminderScheduler.scheduleDailyReminder(
                context = getApplication(),
                hour = hour,
                minute = minute,
                enabled = uiState.value.preferences.notificationsEnabled
            )
            _events.emit(
                UiFeedbackEvent.ToastMessage(
                    "Daily deadline updated to ${DateUtils.formatTime12Hour(hour, minute)}"
                )
            )
        }
    }

    fun setReminderMode(mode: ReminderMode) {
        viewModelScope.launch {
            preferencesRepository.setReminderMode(mode)
            seedCounter.value += 1
        }
    }

    fun setChallengeDayNumber(dayNumber: Int) {
        viewModelScope.launch {
            preferencesRepository.setChallengeDayNumber(dayNumber)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNotificationsEnabled(enabled)
            val prefs = uiState.value.preferences
            ReminderScheduler.scheduleDailyReminder(
                context = getApplication(),
                hour = prefs.deadlineHour,
                minute = prefs.deadlineMinute,
                enabled = enabled
            )
        }
    }

    fun dismissBannerForToday() {
        viewModelScope.launch {
            preferencesRepository.dismissBannerForToday()
        }
    }

    fun simulateDeadlineReminder(sendSystemNotification: Boolean = true) {
        val state = uiState.value
        seedCounter.value += 1
        val message = ReminderEngine.buildMessage(
            mode = state.preferences.reminderMode,
            dreamName = state.activeDream?.dream?.name,
            deadlineHour = state.preferences.deadlineHour,
            deadlineMinute = state.preferences.deadlineMinute,
            seedIndex = seedCounter.value
        )
        simulatedPopupFlow.value = message

        if (sendSystemNotification) {
            val sent = NotificationHelper.showReminderNotification(
                context = getApplication(),
                title = message.headline,
                body = message.body
            )
            if (!sent) {
                viewModelScope.launch {
                    _events.emit(
                        UiFeedbackEvent.ToastMessage(
                            "Showing in-app alert (enable notification permission for system tray alerts)"
                        )
                    )
                }
            }
        }
    }

    fun dismissSimulatedPopup() {
        simulatedPopupFlow.value = null
    }
}

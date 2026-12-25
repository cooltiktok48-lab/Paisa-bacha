package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dreamVaultDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "dreamvault_prefs"
)

enum class ReminderMode {
    SAVAGE_DESI,
    CHILL
}

data class UserPreferences(
    val deadlineHour: Int = 14,
    val deadlineMinute: Int = 0,
    val reminderMode: ReminderMode = ReminderMode.SAVAGE_DESI,
    val challengeStartEpochDay: Long = DateUtils.todayEpochDay(),
    val notificationsEnabled: Boolean = true,
    val dismissedBannerEpochDay: Long = -1L
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DEADLINE_HOUR = intPreferencesKey("deadline_hour")
        val DEADLINE_MINUTE = intPreferencesKey("deadline_minute")
        val REMINDER_MODE = stringPreferencesKey("reminder_mode")
        val CHALLENGE_START_EPOCH_DAY = longPreferencesKey("challenge_start_epoch_day")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DISMISSED_BANNER_EPOCH_DAY = longPreferencesKey("dismissed_banner_epoch_day")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dreamVaultDataStore.data.map { prefs ->
        val mode = prefs[Keys.REMINDER_MODE]?.let {
            runCatching { ReminderMode.valueOf(it) }.getOrNull()
        } ?: ReminderMode.SAVAGE_DESI

        UserPreferences(
            deadlineHour = prefs[Keys.DEADLINE_HOUR] ?: 14,
            deadlineMinute = prefs[Keys.DEADLINE_MINUTE] ?: 0,
            reminderMode = mode,
            challengeStartEpochDay = prefs[Keys.CHALLENGE_START_EPOCH_DAY] ?: DateUtils.todayEpochDay(),
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            dismissedBannerEpochDay = prefs[Keys.DISMISSED_BANNER_EPOCH_DAY] ?: -1L
        )
    }

    suspend fun ensureChallengeStartInitialized() {
        context.dreamVaultDataStore.edit { prefs ->
            if (prefs[Keys.CHALLENGE_START_EPOCH_DAY] == null) {
                prefs[Keys.CHALLENGE_START_EPOCH_DAY] = DateUtils.todayEpochDay()
            }
        }
    }

    suspend fun setDeadlineTime(hour: Int, minute: Int) {
        context.dreamVaultDataStore.edit { prefs ->
            prefs[Keys.DEADLINE_HOUR] = hour
            prefs[Keys.DEADLINE_MINUTE] = minute
        }
    }

    suspend fun setReminderMode(mode: ReminderMode) {
        context.dreamVaultDataStore.edit { prefs ->
            prefs[Keys.REMINDER_MODE] = mode.name
        }
    }

    suspend fun setChallengeDayNumber(dayNumber: Int) {
        val clamped = dayNumber.coerceIn(1, 365)
        val newStartEpochDay = DateUtils.todayEpochDay() - (clamped - 1)
        context.dreamVaultDataStore.edit { prefs ->
            prefs[Keys.CHALLENGE_START_EPOCH_DAY] = newStartEpochDay
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dreamVaultDataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun dismissBannerForToday() {
        context.dreamVaultDataStore.edit { prefs ->
            prefs[Keys.DISMISSED_BANNER_EPOCH_DAY] = DateUtils.todayEpochDay()
        }
    }
}

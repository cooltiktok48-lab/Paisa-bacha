package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {
    private val displayDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
    private val shortDateFormat = SimpleDateFormat("dd MMM", Locale.ENGLISH)
    private val dayOfWeekFormat = SimpleDateFormat("EEE", Locale.ENGLISH)

    fun todayEpochDay(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        // Offset by timezone so local midnight maps cleanly to a unique epoch day integer
        val localMillis = cal.timeInMillis + cal.timeZone.getOffset(cal.timeInMillis)
        return TimeUnit.MILLISECONDS.toDays(localMillis)
    }

    fun currentHourAndMinute(): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.HOUR_OF_DAY) to cal.get(Calendar.MINUTE)
    }

    fun epochDayToCalendar(epochDay: Long): Calendar {
        val cal = Calendar.getInstance()
        cal.set(1970, Calendar.JANUARY, 1, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.DAY_OF_YEAR, epochDay.toInt())
        return cal
    }

    fun formatEpochDay(epochDay: Long): String {
        val cal = epochDayToCalendar(epochDay)
        return displayDateFormat.format(cal.time)
    }

    fun formatShortEpochDay(epochDay: Long): String {
        val cal = epochDayToCalendar(epochDay)
        return shortDateFormat.format(cal.time)
    }

    fun formatDayOfWeek(epochDay: Long): String {
        val cal = epochDayToCalendar(epochDay)
        return dayOfWeekFormat.format(cal.time)
    }

    fun formatTime12Hour(hour24: Int, minute: Int): String {
        val amPm = if (hour24 < 12) "AM" else "PM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.ENGLISH, "%d:%02d %s", hour12, minute, amPm)
    }
}

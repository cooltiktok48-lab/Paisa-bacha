package com.example

import com.example.data.preferences.ReminderMode
import com.example.notifications.ReminderEngine
import com.example.util.DateUtils
import com.example.util.InrFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DreamVaultUnitTest {

    @Test
    fun `indian rupee formatting uses proper comma grouping`() {
        assertEquals("₹0", InrFormatter.format(0))
        assertEquals("₹350", InrFormatter.format(350))
        assertEquals("₹1,450", InrFormatter.format(1450))
        assertEquals("₹66,795", InrFormatter.format(66795))
        assertEquals("₹1,00,000", InrFormatter.format(100000))
        assertEquals("₹12,34,567", InrFormatter.format(1234567))
    }

    @Test
    fun `365 day sum equals 66795`() {
        val total = (1..365).sum()
        assertEquals(66_795, total)
    }

    @Test
    fun `reminder engine includes active dream name in savage and chill modes`() {
        val savage = ReminderEngine.buildMessage(
            mode = ReminderMode.SAVAGE_DESI,
            dreamName = "iPhone 17 Pro",
            deadlineHour = 14,
            deadlineMinute = 0,
            seedIndex = 0
        )
        assertTrue(savage.body.contains("iPhone 17 Pro"))

        val chill = ReminderEngine.buildMessage(
            mode = ReminderMode.CHILL,
            dreamName = "Setup Upgrade",
            deadlineHour = 14,
            deadlineMinute = 0,
            seedIndex = 0
        )
        assertTrue(chill.body.contains("Setup Upgrade"))
    }

    @Test
    fun `time formatting renders 12 hour am pm`() {
        assertEquals("2:00 PM", DateUtils.formatTime12Hour(14, 0))
        assertEquals("9:30 AM", DateUtils.formatTime12Hour(9, 30))
        assertEquals("12:05 PM", DateUtils.formatTime12Hour(12, 5))
    }
}

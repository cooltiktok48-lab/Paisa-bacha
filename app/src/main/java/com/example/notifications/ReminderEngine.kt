package com.example.notifications

import com.example.data.preferences.ReminderMode
import com.example.util.DateUtils

data class ReminderMessage(
    val headline: String,
    val body: String
)

object ReminderEngine {
    fun buildMessage(
        mode: ReminderMode,
        dreamName: String?,
        deadlineHour: Int,
        deadlineMinute: Int,
        seedIndex: Int = 0
    ): ReminderMessage {
        val resolvedDream = dreamName?.takeIf { it.isNotBlank() } ?: "apna Dream Goal"
        val formattedTime = DateUtils.formatTime12Hour(deadlineHour, deadlineMinute)
        val hour12 = when {
            deadlineHour == 0 -> 12
            deadlineHour > 12 -> deadlineHour - 12
            else -> deadlineHour
        }

        return when (mode) {
            ReminderMode.SAVAGE_DESI -> {
                val options = listOf(
                    ReminderMessage(
                        headline = "Savage Desi Alert 🔥",
                        body = "Bhai paisa jama kar, $resolvedDream nahi lena?"
                    ),
                    ReminderMessage(
                        headline = "$hour12 Baj Gaye! ⏰",
                        body = "$hour12 baj gaye! $resolvedDream ke liye aukaat banani hai toh aaj ka ₹ amount daal."
                    ),
                    ReminderMessage(
                        headline = "Aaj Ki Entry Zero Hai!",
                        body = "Sapne bade hain par aaj ki entry zero hai. $resolvedDream ke liye jaldi save kar!"
                    ),
                    ReminderMessage(
                        headline = "Vault Khali Pada Hai 👀",
                        body = "Reel scroll karne se $resolvedDream nahi aayega bhai. Aaj ka tile cut kar!"
                    )
                )
                options[Math.abs(seedIndex) % options.size]
            }

            ReminderMode.CHILL -> {
                val calmDream = dreamName?.takeIf { it.isNotBlank() } ?: "your dream goal"
                val options = listOf(
                    ReminderMessage(
                        headline = "Gentle Vault Check-In",
                        body = "Your $formattedTime reminder is here. Ready to log a saving tile toward $calmDream?"
                    ),
                    ReminderMessage(
                        headline = "Keep Momentum Flowing",
                        body = "Even a small tile today brings $calmDream one step closer and protects your streak."
                    ),
                    ReminderMessage(
                        headline = "Daily Mindful Save",
                        body = "Take 10 seconds to drop today's amount into DreamVault for $calmDream."
                    )
                )
                options[Math.abs(seedIndex) % options.size]
            }
        }
    }
}

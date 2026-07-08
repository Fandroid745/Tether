package com.tether.app.core.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.Clipboard
import kotlinx.datetime.*
import kotlinx.datetime.format.*

expect fun isMobilePlatform(): Boolean

fun parseRssDateStringToMillis(dateStr: String): Long {
    return try {
        val format =
            DateTimeComponents.Format {
                byUnicodePattern("EEE, dd MMM yyyy HH:mm:ss Z")
            }
        val components = DateTimeComponents.parse(dateStr.trim(), format)
        components.toInstantUsingOffset().toEpochMilliseconds()
    } catch (e: Exception) {
        try {
            val format2 =
                DateTimeComponents.Format {
                    byUnicodePattern("EEE, d MMM yyyy HH:mm:ss Z")
                }
            val components2 = DateTimeComponents.parse(dateStr.trim(), format2)
            components2.toInstantUsingOffset().toEpochMilliseconds()
        } catch (e2: Exception) {
            try {
                val format3 =
                    DateTimeComponents.Format {
                        byUnicodePattern("EEE, dd MMM yyyy HH:mm:ss z")
                    }
                val components3 = DateTimeComponents.parse(dateStr.trim(), format3)
                components3.toInstantUsingOffset().toEpochMilliseconds()
            } catch (e3: Exception) {
                try {
                    val format4 =
                        DateTimeComponents.Format {
                            byUnicodePattern("EEE, d MMM yyyy HH:mm:ss z")
                        }
                    val components4 = DateTimeComponents.parse(dateStr.trim(), format4)
                    components4.toInstantUsingOffset().toEpochMilliseconds()
                } catch (e4: Exception) {
                    try {
                        Instant.parse(dateStr.trim()).toEpochMilliseconds()
                    } catch (e5: Exception) {
                        Clock.System.now().toEpochMilliseconds()
                    }
                }
            }
        }
    }
}

fun formatMillisToDateString(millis: Long): String {
    return try {
        val instant = Instant.fromEpochMilliseconds(millis)
        val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())

        val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val month = monthNames[localDateTime.monthNumber - 1]

        val day = localDateTime.dayOfMonth.toString().padStart(2, '0')
        val year = localDateTime.year.toString()

        var hour = localDateTime.hour
        val amPm = if (hour >= 12) "PM" else "AM"
        if (hour > 12) hour -= 12
        if (hour == 0) hour = 12
        val hourStr = hour.toString().padStart(2, '0')
        val minuteStr = localDateTime.minute.toString().padStart(2, '0')

        "$month $day, $year • $hourStr:$minuteStr $amPm"
    } catch (e: Exception) {
        ""
    }
}

@Composable
expect fun SystemBackHandler(
    enabled: Boolean = true,
    onBack: () -> Unit,
)

expect suspend fun Clipboard.setTextKmp(text: String)

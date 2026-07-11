/*
 *
 *  *  Copyright (c) 2026 Dhanush Sugganahalli <dhanush41230@gmail.com>
 *  *
 *  *  This program is free software; you can redistribute it and/or modify it under
 *  *  the terms of the GNU General Public License as published by the Free Software
 *  *  Foundation; either version 3 of the License, or (at your option) any later
 *  *  version.
 *  *
 *  *  This program is distributed in the hope that it will be useful, but WITHOUT ANY
 *  *  WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A
 *  *  PARTICULAR PURPOSE. See the GNU General Public License for more details.
 *  *
 *  *  You should have received a copy of the GNU General Public License along with
 *  *  this program.  If not, see <http://www.gnu.org/licenses/>.
 *
 */

@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.tether.app.core.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ClipboardManager
import kotlinx.datetime.*
import kotlinx.datetime.format.*
import kotlin.time.Clock
import kotlin.time.Instant

expect fun isMobilePlatform(): Boolean

fun parseRssDateStringToMillis(dateStr: String): Long {
    try {
        return Instant.parse(dateStr).toEpochMilliseconds()
    } catch (e: Exception) {}

    try {
        val noWeekDay = if (dateStr.contains(",")) dateStr.substringAfter(",").trim() else dateStr.trim()
        val parts = noWeekDay.replace(Regex("\\s+"), " ").split(" ")
        if (parts.size >= 4) {
            val day = parts[0].toInt()
            val monthStr = parts[1].lowercase()
            val month = when {
                monthStr.startsWith("jan") -> 1
                monthStr.startsWith("feb") -> 2
                monthStr.startsWith("mar") -> 3
                monthStr.startsWith("apr") -> 4
                monthStr.startsWith("may") -> 5
                monthStr.startsWith("jun") -> 6
                monthStr.startsWith("jul") -> 7
                monthStr.startsWith("aug") -> 8
                monthStr.startsWith("sep") -> 9
                monthStr.startsWith("oct") -> 10
                monthStr.startsWith("nov") -> 11
                monthStr.startsWith("dec") -> 12
                else -> 1
            }
            val year = parts[2].toInt()
            val timeParts = parts[3].split(":")
            val hour = timeParts[0].toInt()
            val minute = timeParts[1].toInt()
            val second = if (timeParts.size > 2) timeParts[2].toInt() else 0
            
            val offsetStr = if (parts.size > 4) parts[4] else "+0000"
            
            val isoString = "${year.toString().padStart(4, '0')}-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}T${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}:${second.toString().padStart(2, '0')}Z"
            
            var millis = Instant.parse(isoString).toEpochMilliseconds()
            
            if (offsetStr.length >= 5 && (offsetStr.startsWith("+") || offsetStr.startsWith("-"))) {
                val sign = if (offsetStr.startsWith("+")) -1 else 1
                val hours = offsetStr.substring(1, 3).toIntOrNull() ?: 0
                val mins = offsetStr.substring(3, 5).toIntOrNull() ?: 0
                millis += sign * (hours * 3600000L + mins * 60000L)
            } else {
                when (offsetStr) {
                    "EST" -> millis += 5 * 3600000L
                    "EDT" -> millis += 4 * 3600000L
                    "CST" -> millis += 6 * 3600000L
                    "CDT" -> millis += 5 * 3600000L
                    "MST" -> millis += 7 * 3600000L
                    "MDT" -> millis += 6 * 3600000L
                    "PST" -> millis += 8 * 3600000L
                    "PDT" -> millis += 7 * 3600000L
                }
            }
            return millis
        }
    } catch (e: Exception) {}
    
    return Clock.System.now().toEpochMilliseconds()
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

expect suspend fun ClipboardManager.setTextKmp(text: String)

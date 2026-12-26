package com.samkit.costcircle.core.utils

import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.char
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

// Input: "2025-12-24T15:30:00Z" (ISO format) -> Output: Pair("24", "DEC")
fun parseDateString(dateString: String?): Pair<String, String> {
    if (dateString.isNullOrBlank()) return Pair("--", "---")
    return try {
        // Keep the offset that came with the string (same as ZonedDateTime.parse)
        val date = DateTimeComponents.Formats.ISO_DATE_TIME_OFFSET.parse(dateString).toLocalDateTime()
        Pair(date.day.toString(), MonthNames.ENGLISH_ABBREVIATED.names[date.month.ordinal].uppercase())
    } catch (e: Exception) {
        Pair("??", "???")
    }
}

// "MMM dd • h:mm a" in the device time zone, e.g. "Dec 24 • 9:00 PM"
private val transactionFormat = LocalDateTime.Format {
    monthName(MonthNames.ENGLISH_ABBREVIATED); char(' '); day(); chars(" • ")
    amPmHour(padding = kotlinx.datetime.format.Padding.NONE); char(':'); minute(); char(' '); amPmMarker("AM", "PM")
}

fun formatTransactionDate(isoDate: String): String =
    try {
        Instant.parse(isoDate).toLocalDateTime(TimeZone.currentSystemDefault()).format(transactionFormat)
    } catch (e: Exception) {
        isoDate.take(10)
    }

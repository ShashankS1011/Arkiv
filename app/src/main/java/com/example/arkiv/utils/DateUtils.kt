package com.example.arkiv.utils

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object DateUtils {

    fun formatWaybackTimestamp(rawTimestamp: String?): String {
        if (rawTimestamp.isNullOrBlank()) return "Unknown Date"
        return try {
            val utcTz = TimeZone.getTimeZone("UTC")
            val inputFormat = SimpleDateFormat("yyyyMMddHHmmss", Locale.US).apply {
                timeZone = utcTz
            }
            val outputFormat = SimpleDateFormat("MMM d, yyyy 'at' HH:mm 'UTC'", Locale.US).apply {
                timeZone = utcTz
            }
            val date = inputFormat.parse(rawTimestamp)
            if (date != null) {
                outputFormat.format(date)
            } else if (rawTimestamp.length >= 8) {
                val shortFormat = SimpleDateFormat("yyyyMMdd", Locale.US).apply { timeZone = utcTz }
                val shortOutput = SimpleDateFormat("MMM d, yyyy", Locale.US).apply { timeZone = utcTz }
                val d = shortFormat.parse(rawTimestamp.substring(0, 8))
                if (d != null) shortOutput.format(d) else rawTimestamp
            } else {
                rawTimestamp
            }
        } catch (_: Exception) {
            rawTimestamp
        }
    }

    fun formatCompactNumber(number: Long): String {
        return when {
            number >= 1_000_000_000 -> String.format(Locale.US, "%.1fB", number / 1_000_000_000.0)
            number >= 1_000_000 -> String.format(Locale.US, "%.1fM", number / 1_000_000.0)
            number >= 1_000 -> String.format(Locale.US, "%.1fK", number / 1_000.0)
            else -> number.toString()
        }
    }
}

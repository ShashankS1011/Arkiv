package com.example.arkiv.utils

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object DateUtils {

    fun formatWaybackTimestamp(rawTimestamp: String?): String {
        if (rawTimestamp.isNullOrBlank()) return "Unknown Date"
        return try {
            val utcTz = TimeZone.getTimeZone("UTC")
            if (rawTimestamp.length == 14) {
                val inputFormat = SimpleDateFormat("yyyyMMddHHmmss", Locale.US).apply {
                    timeZone = utcTz
                }
                val outputFormat = SimpleDateFormat("MMM d, yyyy 'at' HH:mm 'UTC'", Locale.US).apply {
                    timeZone = utcTz
                }
                val date = inputFormat.parse(rawTimestamp)
                if (date != null) return outputFormat.format(date)
            }
            if (rawTimestamp.length >= 8) {
                val shortFormat = SimpleDateFormat("yyyyMMdd", Locale.US).apply { timeZone = utcTz }
                val shortOutput = SimpleDateFormat("MMM d, yyyy", Locale.US).apply { timeZone = utcTz }
                val d = shortFormat.parse(rawTimestamp.substring(0, 8))
                if (d != null) return shortOutput.format(d)
            }
            rawTimestamp
        } catch (_: Exception) {
            rawTimestamp
        }
    }

    fun formatItemDate(rawDate: String?): String? {
        if (rawDate.isNullOrBlank()) return null
        return try {
            val utcTz = TimeZone.getTimeZone("UTC")
            if (rawDate.length == 4) return rawDate // e.g. "1969"
            if (rawDate.contains("T")) {
                val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply { timeZone = utcTz }
                val outFormat = SimpleDateFormat("MMMM d, yyyy", Locale.US).apply { timeZone = utcTz }
                val parsed = isoFormat.parse(rawDate)
                if (parsed != null) return outFormat.format(parsed)
            }
            if (rawDate.length >= 10 && rawDate.contains("-")) {
                val dashFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = utcTz }
                val outFormat = SimpleDateFormat("MMMM d, yyyy", Locale.US).apply { timeZone = utcTz }
                val parsed = dashFormat.parse(rawDate.substring(0, 10))
                if (parsed != null) return outFormat.format(parsed)
            }
            rawDate
        } catch (_: Exception) {
            rawDate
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

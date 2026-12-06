package com.example.arkiv.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TodayInHistoryHelper {

    fun getTodayMonthDay(): String {
        val format = SimpleDateFormat("MM-dd", Locale.US)
        return format.format(Date())
    }

    fun buildTodayInHistoryQuery(): String {
        val monthDay = getTodayMonthDay()
        return "date:*-${monthDay}*"
    }
}

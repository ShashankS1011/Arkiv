package com.example.arkiv

import com.example.arkiv.utils.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DateUtilsTest {

    @Test
    fun testFormatWaybackTimestamp_validFullTimestamp() {
        val raw = "20210515123000"
        val formatted = DateUtils.formatWaybackTimestamp(raw)
        assertEquals("May 15, 2021 at 12:30 UTC", formatted)
    }

    @Test
    fun testFormatWaybackTimestamp_shortDateOnly() {
        val raw = "19990101"
        val formatted = DateUtils.formatWaybackTimestamp(raw)
        assertEquals("Jan 1, 1999", formatted)
    }

    @Test
    fun testFormatWaybackTimestamp_nullOrBlank() {
        assertEquals("Unknown Date", DateUtils.formatWaybackTimestamp(null))
        assertEquals("Unknown Date", DateUtils.formatWaybackTimestamp(""))
    }

    @Test
    fun testFormatItemDate_yearOnly() {
        assertEquals("1969", DateUtils.formatItemDate("1969"))
    }

    @Test
    fun testFormatItemDate_isoString() {
        val raw = "1969-07-20T20:17:00Z"
        val formatted = DateUtils.formatItemDate(raw)
        assertEquals("July 20, 1969", formatted)
    }

    @Test
    fun testFormatItemDate_nullOrBlank() {
        assertNull(DateUtils.formatItemDate(null))
        assertNull(DateUtils.formatItemDate(""))
    }

    @Test
    fun testFormatCompactNumber() {
        assertEquals("500", DateUtils.formatCompactNumber(500L))
        assertEquals("1.5K", DateUtils.formatCompactNumber(1500L))
        assertEquals("2.4M", DateUtils.formatCompactNumber(2_400_000L))
        assertEquals("1.0B", DateUtils.formatCompactNumber(1_000_000_000L))
    }
}

package com.example.arkiv

import com.example.arkiv.utils.BarcodeScannerHelper
import org.junit.Assert.assertEquals
import org.junit.Test

class Phase16HelpersTest {

    @Test
    fun testBarcodeScannerIsbnQueryFormatting() {
        val raw = "978-0-385-53322-5"
        val formatted = BarcodeScannerHelper.formatIsbnQuery(raw)
        assertEquals("isbn:9780385533225", formatted)
    }

    @Test
    fun testBarcodeScannerIsbnQueryWithSpaces() {
        val raw = " 978 0 123 45678 9 "
        val formatted = BarcodeScannerHelper.formatIsbnQuery(raw)
        assertEquals("isbn:9780123456789", formatted)
    }
}

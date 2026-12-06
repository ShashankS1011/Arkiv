package com.example.arkiv

import com.example.arkiv.utils.AiSummarizerHelper
import com.example.arkiv.utils.TodayInHistoryHelper
import com.example.arkiv.utils.WaybackTimelineCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase17ModulesTest {

    @Test
    fun testAiSummarizerSentenceExtraction() {
        val raw = "First sentence. Second sentence. Third sentence. Fourth sentence."
        val summary = AiSummarizerHelper.generateSummary(raw, maxSentences = 2)
        assertTrue(summary.contains("First sentence."))
        assertTrue(summary.contains("Second sentence."))
        assertTrue(!summary.contains("Third sentence."))
    }

    @Test
    fun testTodayInHistoryQuery() {
        val query = TodayInHistoryHelper.buildTodayInHistoryQuery()
        assertTrue(query.startsWith("date:*-"))
    }

    @Test
    fun testWaybackTimelineDensityCalculation() {
        val timestamps = listOf("20010101120000", "20010505120000", "20150909120000")
        val densities = WaybackTimelineCalculator.calculateYearDensities(timestamps)
        val y2001 = densities.first { it.year == 2001 }
        val y2015 = densities.first { it.year == 2015 }
        val y2020 = densities.first { it.year == 2020 }

        assertEquals(2, y2001.snapshotCount)
        assertEquals(1, y2015.snapshotCount)
        assertEquals(0, y2020.snapshotCount)
    }
}

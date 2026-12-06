package com.example.arkiv.utils

data class YearDensity(val year: Int, val snapshotCount: Int)

object WaybackTimelineCalculator {

    fun calculateYearDensities(timestamps: List<String>): List<YearDensity> {
        val countMap = mutableMapOf<Int, Int>()
        timestamps.forEach { ts ->
            if (ts.length >= 4) {
                val year = ts.substring(0, 4).toIntOrNull()
                if (year != null && year in 1996..2026) {
                    countMap[year] = (countMap[year] ?: 0) + 1
                }
            }
        }
        return (1996..2026).map { y ->
            YearDensity(year = y, snapshotCount = countMap[y] ?: 0)
        }
    }
}

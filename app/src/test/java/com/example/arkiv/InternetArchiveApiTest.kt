package com.example.arkiv

import com.example.arkiv.data.model.ArchiveItemDoc
import com.example.arkiv.data.model.FileMetadata
import com.example.arkiv.data.model.SearchResponse
import com.example.arkiv.data.model.WaybackResponse
import com.example.arkiv.utils.DateUtils
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InternetArchiveApiTest {

    private val gson = Gson()

    @Test
    fun testSearchResponseParsing() {
        val json = """
            {
              "responseHeader": { "status": 0, "QTime": 15 },
              "response": {
                "numFound": 100,
                "start": 0,
                "docs": [
                  {
                    "identifier": "apollo-11-flight-plan",
                    "title": "Apollo 11 Flight Plan",
                    "creator": ["NASA", "NASA History Office"],
                    "mediatype": "texts",
                    "year": "1969",
                    "downloads": 5420
                  }
                ]
              }
            }
        """.trimIndent()

        val response = gson.fromJson(json, SearchResponse::class.java)

        assertNotNull(response)
        assertEquals(0, response.responseHeader?.status)
        assertEquals(100, response.response?.numFound)
        assertEquals(1, response.response?.docs?.size)

        val doc = response.response?.docs?.first()
        assertNotNull(doc)
        assertEquals("apollo-11-flight-plan", doc?.identifier)
        assertEquals("Apollo 11 Flight Plan", doc?.title)
        assertEquals("NASA, NASA History Office", doc?.creator)
        assertEquals("https://archive.org/services/img/apollo-11-flight-plan", doc?.thumbnailUrl)
        assertEquals("https://archive.org/details/apollo-11-flight-plan", doc?.archiveUrl)
    }

    @Test
    fun testArchiveItemDocSingleStringFields() {
        val json = """
            {
              "identifier": "single-creator-doc",
              "title": "Single Creator Document",
              "creator": "NASA History Division",
              "mediatype": "texts"
            }
        """.trimIndent()

        val doc = gson.fromJson(json, ArchiveItemDoc::class.java)

        assertNotNull(doc)
        assertEquals("single-creator-doc", doc.identifier)
        assertEquals("Single Creator Document", doc.title)
        assertEquals("NASA History Division", doc.creator)
    }

    @Test
    fun testWaybackResponseParsing() {
        val json = """
            {
              "url": "http://example.com",
              "archived_snapshots": {
                "closest": {
                  "status": "200",
                  "available": true,
                  "url": "http://web.archive.org/web/20060101000000/http://example.com",
                  "timestamp": "20060101000000"
                }
              }
            }
        """.trimIndent()

        val wayback = gson.fromJson(json, WaybackResponse::class.java)

        assertNotNull(wayback)
        assertEquals("http://example.com", wayback.url)

        val closest = wayback.archivedSnapshots?.closest
        assertNotNull(closest)
        assertEquals("200", closest?.status)
        assertTrue(closest?.available == true)
        assertEquals("20060101000000", closest?.timestamp)
    }

    @Test
    fun testDateUtilsFormatting() {
        val formattedTimestamp = DateUtils.formatWaybackTimestamp("20060101120000")
        assertEquals("Jan 1, 2006 at 12:00 UTC", formattedTimestamp)

        assertEquals("July 16, 1969", DateUtils.formatItemDate("1969-07-16"))
        assertEquals("1969", DateUtils.formatItemDate("1969"))

        assertEquals("1.2M", DateUtils.formatCompactNumber(1_200_000L))
        assertEquals("450.0K", DateUtils.formatCompactNumber(450_000L))
    }

    @Test
    fun testFileMetadataDownloadUrlAndFormatting() {
        val file = FileMetadata(
            name = "flight_plan.pdf",
            format = "Text PDF",
            size = "15728640"
        )

        assertEquals("https://archive.org/download/apollo11/flight_plan.pdf", file.getDownloadUrl("apollo11"))
        assertEquals("15.00 MB", file.formattedSize)
    }
}

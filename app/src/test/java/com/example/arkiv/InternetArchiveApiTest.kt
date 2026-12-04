package com.example.arkiv

import com.example.arkiv.data.model.ArchiveItemDoc
import com.example.arkiv.data.model.FileMetadata
import com.example.arkiv.data.model.SearchResponse
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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

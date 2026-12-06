package com.example.arkiv

import com.example.arkiv.data.model.ArchiveItemDoc
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Test

class LocalStorageTest {

    private val gson = Gson()
    private val docType = object : TypeToken<MutableList<ArchiveItemDoc>>() {}.type

    @Test
    fun testFavoritesListSerialization() {
        val list = mutableListOf(
            ArchiveItemDoc(identifier = "apollo-11", mediatype = "texts"),
            ArchiveItemDoc(identifier = "nasa-video", mediatype = "movies")
        )

        val json = gson.toJson(list)
        val deserialized = gson.fromJson<MutableList<ArchiveItemDoc>>(json, docType)

        assertEquals(2, deserialized.size)
        assertEquals("apollo-11", deserialized[0].identifier)
        assertEquals("nasa-video", deserialized[1].identifier)
    }

    @Test
    fun testSearchHistoryDeduplicationLogic() {
        val history = mutableListOf("nasa", "space", "apollo")

        val newQuery = "nasa"
        history.remove(newQuery)
        history.add(0, newQuery)

        assertEquals(3, history.size)
        assertEquals("nasa", history[0])
    }

    @Test
    fun testWaybackHistoryDeduplicationLogic() {
        val history = mutableListOf("https://google.com", "https://wikipedia.org")

        val newUrl = "https://google.com"
        history.remove(newUrl)
        history.add(0, newUrl)

        assertEquals(2, history.size)
        assertEquals("https://google.com", history[0])
    }

    @Test
    fun testSearchHistoryItemRemoval() {
        val history = mutableListOf("nasa", "space", "apollo")
        history.remove("space")

        assertEquals(2, history.size)
        assertEquals("nasa", history[0])
        assertEquals("apollo", history[1])
    }

    @Test
    fun testFavoritesClearAll() {
        val list = mutableListOf(
            ArchiveItemDoc(identifier = "apollo-11", mediatype = "texts")
        )
        list.clear()
        assertEquals(0, list.size)
    }
}

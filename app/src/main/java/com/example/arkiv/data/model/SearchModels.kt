package com.example.arkiv.data.model

import androidx.annotation.Keep
import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

/**
 * Advanced Search API response wrapper from Internet Archive (https://archive.org/advancedsearch.php)
 */
@Keep
data class SearchResponse(
    @SerializedName("responseHeader")
    val responseHeader: SearchResponseHeader? = null,
    @SerializedName("response")
    val response: SearchResponseBody? = null
)

@Keep
data class SearchResponseHeader(
    @SerializedName("status")
    val status: Int = 0,
    @SerializedName("QTime")
    val qTime: Int = 0
)

@Keep
data class SearchResponseBody(
    @SerializedName("numFound")
    val numFound: Int = 0,
    @SerializedName("start")
    val start: Int = 0,
    @SerializedName("docs")
    val docs: List<ArchiveItemDoc> = emptyList()
)

/**
 * Individual item returned by the Search API.
 */
@Keep
data class ArchiveItemDoc(
    @SerializedName("identifier")
    val identifier: String = "",
    @SerializedName("title")
    val rawTitle: JsonElement? = null,
    @SerializedName("creator")
    val rawCreator: JsonElement? = null,
    @SerializedName("mediatype")
    val mediatype: String? = null,
    @SerializedName("year")
    val year: String? = null,
    @SerializedName("date")
    val date: String? = null,
    @SerializedName("description")
    val rawDescription: JsonElement? = null,
    @SerializedName("downloads")
    val downloads: Long = 0,
    @SerializedName("collection")
    val rawCollection: JsonElement? = null,
    @SerializedName("format")
    val rawFormat: JsonElement? = null
) {
    /**
     * Helper to safely extract String even if Internet Archive returns JSON Array or String.
     */
    val title: String
        get() = parseJsonElementAsString(rawTitle) ?: identifier

    val creator: String?
        get() = parseJsonElementAsString(rawCreator)

    val description: String?
        get() = parseJsonElementAsString(rawDescription)

    /**
     * Direct link to item's thumbnail image
     */
    val thumbnailUrl: String
        get() = "https://archive.org/services/img/$identifier"

    /**
     * Direct link to item's page on archive.org
     */
    val archiveUrl: String
        get() = "https://archive.org/details/$identifier"

    private fun parseJsonElementAsString(element: JsonElement?): String? {
        if (element == null || element.isJsonNull) return null
        return if (element.isJsonArray) {
            val array = element.asJsonArray
            if (array.size() > 0) array.map { it.asString }.joinToString(", ") else null
        } else if (element.isJsonPrimitive) {
            element.asString
        } else {
            element.toString()
        }
    }
}

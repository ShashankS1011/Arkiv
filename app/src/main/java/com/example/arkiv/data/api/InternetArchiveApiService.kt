package com.example.arkiv.data.api

import com.example.arkiv.data.model.ItemMetadataResponse
import com.example.arkiv.data.model.ItemViewsResponse
import com.example.arkiv.data.model.SearchResponse
import com.example.arkiv.data.model.WaybackResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit interface for Internet Archive APIs (archive.org)
 */
interface InternetArchiveApiService {

    /**
     * Advanced Search API
     * https://archive.org/advancedsearch.php?q={query}&fl[]=identifier,title,creator,mediatype,year,downloads&rows=50&output=json
     */
    @GET("advancedsearch.php")
    suspend fun search(
        @Query("q") query: String,
        @Query("fl[]") fields: List<String> = listOf(
            "identifier", "title", "creator", "mediatype", "year", "date", "downloads", "description", "collection"
        ),
        @Query("rows") rows: Int = 50,
        @Query("page") page: Int = 1,
        @Query("sort[]") sort: List<String>? = null,
        @Query("output") output: String = "json"
    ): Response<SearchResponse>

    /**
     * Item Metadata API (Read)
     * https://archive.org/metadata/{identifier}
     */
    @GET("metadata/{identifier}")
    suspend fun getItemMetadata(
        @Path("identifier") identifier: String
    ): Response<ItemMetadataResponse>

    /**
     * Wayback Machine Availability API
     * https://archive.org/wayback/available?url={url}
     */
    @GET("wayback/available")
    suspend fun getWaybackAvailability(
        @Query("url") targetUrl: String
    ): Response<WaybackResponse>

    /**
     * Views Data Service API
     * https://archive.org/services/views/v1/archive/{identifier}
     */
    @GET("services/views/v1/archive/{identifier}")
    suspend fun getItemViews(
        @Path("identifier") identifier: String
    ): Response<ItemViewsResponse>

    /**
     * Wayback Machine Save Page Now API
     * https://web.archive.org/save/{url}
     */
    @retrofit2.http.POST("https://web.archive.org/save/{url}")
    suspend fun savePageNow(
        @Path("url") url: String
    ): Response<okhttp3.ResponseBody>
}

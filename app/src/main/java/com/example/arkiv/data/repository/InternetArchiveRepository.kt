package com.example.arkiv.data.repository

import com.example.arkiv.data.api.InternetArchiveApiService
import com.example.arkiv.data.api.RetrofitClient
import com.example.arkiv.data.model.ArchiveItemDoc
import com.example.arkiv.data.model.ItemMetadataResponse
import com.example.arkiv.data.model.ItemViewsResponse
import com.example.arkiv.data.model.WaybackResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InternetArchiveRepository(
    private val apiService: InternetArchiveApiService = RetrofitClient.apiService
) {

    /**
     * Search for items on Internet Archive matching [query].
     */
    suspend fun searchItems(
        query: String,
        page: Int = 1,
        rows: Int = 50,
        sort: String? = null
    ): Result<List<ArchiveItemDoc>> = withContext(Dispatchers.IO) {
        try {
            val sortList = sort?.let { listOf(it) }
            val response = apiService.search(
                query = query,
                page = page,
                rows = rows,
                sort = sortList
            )
            if (response.isSuccessful) {
                val docs = response.body()?.response?.docs ?: emptyList()
                Result.success(docs)
            } else {
                Result.failure(Exception("HTTP Error ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(mapException(e))
        }
    }

    /**
     * Get metadata and file listings for a specific item identifier.
     */
    suspend fun getItemMetadata(identifier: String): Result<ItemMetadataResponse> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getItemMetadata(identifier)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("HTTP Error ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(mapException(e))
        }
    }

    /**
     * Check Wayback Machine snapshot availability for a given website URL.
     */
    suspend fun getWaybackAvailability(url: String): Result<WaybackResponse> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getWaybackAvailability(url)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("HTTP Error ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(mapException(e))
        }
    }

    /**
     * Get view/download stats for a specific item identifier.
     */
    suspend fun getItemViews(identifier: String): Result<ItemViewsResponse> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getItemViews(identifier)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("HTTP Error ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(mapException(e))
        }
    }

    /**
     * Submit a webpage URL to Wayback Machine Save Page Now service.
     */
    suspend fun savePageNow(url: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.savePageNow(url)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Save Page Error ${response.code()}: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(mapException(e))
        }
    }

    private fun mapException(e: Exception): Exception {
        return when (e) {
            is java.net.UnknownHostException -> Exception("No internet connection. Please check your network and try again.")
            is java.net.SocketTimeoutException -> Exception("Server connection timed out. Please try again.")
            else -> e
        }
    }
}

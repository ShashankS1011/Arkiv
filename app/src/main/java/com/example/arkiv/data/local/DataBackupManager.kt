package com.example.arkiv.data.local

import com.example.arkiv.data.model.ArchiveItemDoc
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class BackupPayload(
    val exportTimestampMs: Long,
    val favorites: List<ArchiveItemDoc>,
    val searchHistory: List<String>
)

class DataBackupManager(
    private val favoritesManager: FavoritesManager,
    private val searchHistoryManager: SearchHistoryManager
) {

    private val gson = Gson()

    fun createBackupJson(): String {
        val payload = BackupPayload(
            exportTimestampMs = System.currentTimeMillis(),
            favorites = favoritesManager.getFavorites(),
            searchHistory = searchHistoryManager.getHistory()
        )
        return gson.toJson(payload)
    }

    fun restoreBackupJson(json: String): Boolean {
        return try {
            val payload = gson.fromJson(json, BackupPayload::class.java) ?: return false
            payload.favorites.forEach { doc ->
                if (!favoritesManager.isFavorite(doc.identifier)) {
                    favoritesManager.toggleFavorite(doc)
                }
            }
            payload.searchHistory.forEach { query ->
                searchHistoryManager.addQuery(query)
            }
            true
        } catch (_: Exception) {
            false
        }
    }
}

package com.example.arkiv.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.arkiv.data.model.ArchiveItemDoc
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class FavoritesManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("arkiv_favorites_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val type = object : TypeToken<MutableList<ArchiveItemDoc>>() {}.type

    @Synchronized
    fun getFavorites(): List<ArchiveItemDoc> {
        val json = prefs.getString("favorite_items", null) ?: return emptyList()
        return try {
            gson.fromJson<MutableList<ArchiveItemDoc>>(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun isFavorite(identifier: String): Boolean {
        return getFavorites().any { it.identifier == identifier }
    }

    @Synchronized
    fun toggleFavorite(doc: ArchiveItemDoc): Boolean {
        val currentList = getFavorites().toMutableList()
        val index = currentList.indexOfFirst { it.identifier == doc.identifier }
        val isNowFavorite: Boolean

        if (index >= 0) {
            currentList.removeAt(index)
            isNowFavorite = false
        } else {
            currentList.add(0, doc)
            isNowFavorite = true
        }

        prefs.edit().putString("favorite_items", gson.toJson(currentList)).apply()
        return isNowFavorite
    }

    @Synchronized
    fun clearFavorites() {
        prefs.edit().remove("favorite_items").apply()
    }
}

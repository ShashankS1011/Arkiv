package com.example.arkiv.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SearchHistoryManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("arkiv_search_history_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val type = object : TypeToken<MutableList<String>>() {}.type

    @Synchronized
    fun getHistory(): List<String> {
        val json = prefs.getString("history_queries", null) ?: return emptyList()
        return try {
            gson.fromJson<MutableList<String>>(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun addQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        val currentList = getHistory().toMutableList()
        currentList.remove(trimmed)
        currentList.add(0, trimmed)
        if (currentList.size > 20) {
            currentList.removeAt(currentList.lastIndex)
        }
        prefs.edit { putString("history_queries", gson.toJson(currentList)) }
    }

    @Synchronized
    fun removeQuery(query: String) {
        val trimmed = query.trim()
        val currentList = getHistory().toMutableList()
        if (currentList.remove(trimmed)) {
            prefs.edit { putString("history_queries", gson.toJson(currentList)) }
        }
    }

    @Synchronized
    fun clearHistory() {
        prefs.edit { remove("history_queries") }
    }
}

package com.example.arkiv.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class WaybackHistoryManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("arkiv_wayback_history_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val type = object : TypeToken<MutableList<String>>() {}.type

    @Synchronized
    fun getHistory(): List<String> {
        val json = prefs.getString("wayback_history", null) ?: return emptyList()
        return try {
            gson.fromJson<MutableList<String>>(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun addUrl(url: String) {
        val trimmed = url.trim().replace("https://", "").replace("http://", "").trimEnd('/')
        if (trimmed.isBlank()) return
        val currentList = getHistory().toMutableList()
        currentList.remove(trimmed)
        currentList.add(0, trimmed)
        if (currentList.size > 15) {
            currentList.removeAt(currentList.lastIndex)
        }
        prefs.edit { putString("wayback_history", gson.toJson(currentList)) }
    }

    @Synchronized
    fun clearHistory() {
        prefs.edit { remove("wayback_history") }
    }
}

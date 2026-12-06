package com.example.arkiv.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit

class ThemeManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("arkiv_theme_prefs", Context.MODE_PRIVATE)

    fun getSavedNightMode(): Int {
        return prefs.getInt("night_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
    }

    fun applySavedTheme() {
        val mode = getSavedNightMode()
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun toggleTheme(currentNightMode: Int): Int {
        val newMode = if (currentNightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
            AppCompatDelegate.MODE_NIGHT_NO
        } else {
            AppCompatDelegate.MODE_NIGHT_YES
        }
        prefs.edit { putInt("night_mode", newMode) }
        AppCompatDelegate.setDefaultNightMode(newMode)
        return newMode
    }

    fun isDynamicColorSupported(): Boolean {
        return android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
    }
}

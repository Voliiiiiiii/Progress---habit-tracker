package com.progr3ss.habittracker.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate

class ThemeManager(context: Context) {

    // Kept apart from the auth prefs so logging out does not reset the theme
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "progr3ss_theme_prefs"
        private const val KEY_DARK_MODE = "dark_mode"
    }

    // Follows the system setting until the user picks one
    fun applySavedTheme() {
        val mode = when {
            !prefs.contains(KEY_DARK_MODE) -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            prefs.getBoolean(KEY_DARK_MODE, false) -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_NO
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
        applySavedTheme()
    }
}

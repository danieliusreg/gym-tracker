package com.example.sporto_programele.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.appcompat.app.AppCompatDelegate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode(val key: String) {
    System("system"), Light("light"), Dark("dark");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: System
    }
}

/**
 * Small user settings. Stored in the same SharedPreferences file the original app used
 * for portfolio entries, so nothing existing is moved or lost.
 * The app language is stored separately by AppCompat (autoStoreLocales).
 */
class SettingsRepository(private val prefs: SharedPreferences) {

    constructor(context: Context) : this(context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE))

    private val _weeklyGoal = MutableStateFlow(prefs.getInt(KEY_WEEKLY_GOAL, DEFAULT_WEEKLY_GOAL).coerceIn(MIN_GOAL, MAX_GOAL))
    val weeklyGoal: StateFlow<Int> = _weeklyGoal.asStateFlow()

    private val _themeMode = MutableStateFlow(ThemeMode.fromKey(prefs.getString(KEY_THEME, null)))
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _userName = MutableStateFlow(prefs.getString(KEY_USER_NAME, "").orEmpty())
    val userName: StateFlow<String> = _userName.asStateFlow()

    fun setWeeklyGoal(goal: Int) {
        val value = goal.coerceIn(MIN_GOAL, MAX_GOAL)
        prefs.edit { putInt(KEY_WEEKLY_GOAL, value) }
        _weeklyGoal.value = value
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit { putString(KEY_THEME, mode.key) }
        _themeMode.value = mode
        applyThemeMode(mode)
    }

    fun setUserName(name: String) {
        val value = name.trim().take(MAX_NAME_LENGTH)
        prefs.edit { putString(KEY_USER_NAME, value) }
        _userName.value = value
    }

    /** Applies the saved theme to AppCompat so the window and Compose agree on light/dark. */
    fun applySavedThemeMode() = applyThemeMode(_themeMode.value)

    private fun applyThemeMode(mode: ThemeMode) {
        AppCompatDelegate.setDefaultNightMode(
            when (mode) {
                ThemeMode.System -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                ThemeMode.Light -> AppCompatDelegate.MODE_NIGHT_NO
                ThemeMode.Dark -> AppCompatDelegate.MODE_NIGHT_YES
            }
        )
    }

    companion object {
        const val PREFS_NAME = "gym_tracker_prefs"
        const val KEY_WEEKLY_GOAL = "weekly_goal"
        const val KEY_THEME = "theme_mode"
        const val KEY_USER_NAME = "user_name"
        const val DEFAULT_WEEKLY_GOAL = 3
        const val MIN_GOAL = 1
        const val MAX_GOAL = 7
        const val MAX_NAME_LENGTH = 30
    }
}

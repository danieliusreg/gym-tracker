package com.example.sporto_programele.ui.profile

import androidx.lifecycle.ViewModel
import com.example.sporto_programele.AppContainer
import com.example.sporto_programele.data.ThemeMode

class ProfileViewModel(container: AppContainer) : ViewModel() {
    private val settings = container.settings

    val weeklyGoal = settings.weeklyGoal
    val themeMode = settings.themeMode
    val userName = settings.userName

    fun setWeeklyGoal(goal: Int) = settings.setWeeklyGoal(goal)
    fun setThemeMode(mode: ThemeMode) = settings.setThemeMode(mode)
    fun setUserName(name: String) = settings.setUserName(name)
}

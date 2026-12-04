package com.example.sporto_programele.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sporto_programele.AppContainer
import com.example.sporto_programele.domain.WeekStats
import com.example.sporto_programele.domain.Weeks
import com.example.sporto_programele.domain.Workout
import com.example.sporto_programele.domain.minuteClock
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val loading: Boolean = true,
    val userName: String = "",
    val goal: Int = 3,
    val week: WeekStats = WeekStats(0, 0, 0.0, emptySet()),
    val todayIndex: Int = 0,
    val lastWorkout: Workout? = null,
    val totalWorkouts: Int = 0,
    val streak: Int = 0,
    val activeWorkout: Workout? = null
)

class HomeViewModel(container: AppContainer) : ViewModel() {
    private val workouts = container.workouts

    val state: StateFlow<HomeUiState> = combine(
        workouts.finishedWorkouts,
        workouts.activeWorkout,
        container.settings.weeklyGoal,
        container.settings.userName,
        minuteClock()
    ) { finished, active, goal, name, now ->
        HomeUiState(
            loading = false,
            userName = name,
            goal = goal,
            week = Weeks.currentWeek(finished, now),
            todayIndex = Weeks.dayOfWeekIndex(now),
            lastWorkout = finished.firstOrNull(),
            totalWorkouts = finished.size,
            streak = Weeks.streak(finished, now),
            activeWorkout = active
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun startWorkout(onStarted: () -> Unit) {
        viewModelScope.launch {
            workouts.startWorkout()
            onStarted()
        }
    }
}

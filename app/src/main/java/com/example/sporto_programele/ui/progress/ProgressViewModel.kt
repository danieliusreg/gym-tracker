package com.example.sporto_programele.ui.progress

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

data class ProgressUiState(
    val loading: Boolean = true,
    val goal: Int = 3,
    val currentWeek: WeekStats = WeekStats(0, 0, 0.0, emptySet()),
    val todayIndex: Int = 0,
    val weeks: List<WeekStats> = emptyList(),
    val history: List<Workout> = emptyList()
)

class ProgressViewModel(container: AppContainer) : ViewModel() {
    val state: StateFlow<ProgressUiState> = combine(
        container.workouts.finishedWorkouts,
        container.settings.weeklyGoal,
        minuteClock()
    ) { finished, goal, now ->
        val weeks = Weeks.lastWeeks(finished, CHART_WEEKS, now)
        ProgressUiState(
            loading = false,
            goal = goal,
            currentWeek = weeks.last(),
            todayIndex = Weeks.dayOfWeekIndex(now),
            weeks = weeks,
            history = finished
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgressUiState())

    companion object {
        const val CHART_WEEKS = 8
    }
}

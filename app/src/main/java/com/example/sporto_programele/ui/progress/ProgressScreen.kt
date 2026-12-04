package com.example.sporto_programele.ui.progress

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sporto_programele.R
import com.example.sporto_programele.domain.WeekStats
import com.example.sporto_programele.ui.components.Dates
import com.example.sporto_programele.ui.components.EmptyState
import com.example.sporto_programele.ui.components.MaxContentWidth
import com.example.sporto_programele.ui.components.PreviewData
import com.example.sporto_programele.ui.components.ScreenHeader
import com.example.sporto_programele.ui.components.SectionTitle
import com.example.sporto_programele.ui.components.WeekSummaryCard
import com.example.sporto_programele.ui.components.WorkoutSummaryCard
import com.example.sporto_programele.ui.components.appViewModel
import com.example.sporto_programele.ui.components.currentLocale
import com.example.sporto_programele.ui.theme.GymTrackerTheme
import com.example.sporto_programele.ui.theme.Spacing

@Composable
fun ProgressRoute(onOpenWorkout: (Long) -> Unit) {
    val vm = appViewModel { ProgressViewModel(it) }
    val state by vm.state.collectAsStateWithLifecycle()
    ProgressScreen(state, onOpenWorkout)
}

@Composable
fun ProgressScreen(state: ProgressUiState, onOpenWorkout: (Long) -> Unit) {
    val locale = currentLocale()
    // History grouped by month, newest first.
    val byMonth = state.history.groupBy { Dates.month(it.startedAt, locale) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = MaxContentWidth)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = Spacing.lg, end = Spacing.lg, bottom = Spacing.xl)
        ) {
            item { ScreenHeader(title = stringResource(R.string.progress_title)) }
            if (state.loading) return@LazyColumn

            item {
                WeekSummaryCard(week = state.currentWeek, goal = state.goal, todayIndex = state.todayIndex)
                Spacer(Modifier.height(Spacing.md))
                WeeklyChartCard(weeks = state.weeks)
            }

            item { SectionTitle(stringResource(R.string.history)) }

            if (state.history.isEmpty()) {
                item {
                    EmptyState(
                        icon = R.drawable.ic_history,
                        title = stringResource(R.string.history_empty_title),
                        body = stringResource(R.string.history_empty_body)
                    )
                }
            }

            byMonth.forEach { (month, workouts) ->
                item(key = "month-$month") {
                    Text(
                        month.replaceFirstChar { it.titlecase(locale) },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = Spacing.md, bottom = Spacing.sm)
                            .semantics { heading() }
                    )
                }
                items(workouts, key = { it.id }) { workout ->
                    WorkoutSummaryCard(
                        workout = workout,
                        onClick = { onOpenWorkout(workout.id) },
                        modifier = Modifier
                            .padding(bottom = Spacing.sm)
                            .animateItem()
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 380, heightDp = 900)
@Composable
private fun ProgressPreview() {
    val weeks = listOf(2, 3, 1, 0, 3, 4, 2, 2).mapIndexed { i, n ->
        WeekStats(1_760_000_000_000L + i * 604_800_000L, n, n * 5200.0, (0 until n).toSet())
    }
    GymTrackerTheme {
        ProgressScreen(
            ProgressUiState(
                loading = false,
                goal = 3,
                currentWeek = weeks.last(),
                todayIndex = 3,
                weeks = weeks,
                history = listOf(PreviewData.workout)
            ),
            onOpenWorkout = {}
        )
    }
}

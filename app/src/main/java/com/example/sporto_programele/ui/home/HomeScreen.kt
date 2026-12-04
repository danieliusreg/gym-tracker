package com.example.sporto_programele.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sporto_programele.R
import com.example.sporto_programele.domain.Format
import com.example.sporto_programele.domain.Workout
import com.example.sporto_programele.ui.components.AppCard
import com.example.sporto_programele.ui.components.ContentColumn
import com.example.sporto_programele.ui.components.Dates
import com.example.sporto_programele.ui.components.EmptyState
import com.example.sporto_programele.ui.components.PrimaryButton
import com.example.sporto_programele.ui.components.ScreenHeader
import com.example.sporto_programele.ui.components.SectionTitle
import com.example.sporto_programele.ui.components.StatTile
import com.example.sporto_programele.ui.components.WeekSummaryCard
import com.example.sporto_programele.ui.components.WorkoutSummaryCard
import com.example.sporto_programele.ui.components.PreviewData
import com.example.sporto_programele.ui.components.appViewModel
import com.example.sporto_programele.ui.components.currentLocale
import com.example.sporto_programele.ui.components.rememberNow
import com.example.sporto_programele.domain.WeekStats
import com.example.sporto_programele.ui.theme.GymTrackerTheme
import com.example.sporto_programele.ui.theme.Spacing
import com.example.sporto_programele.ui.theme.tabular

@Composable
fun HomeRoute(
    onOpenWorkoutTab: () -> Unit,
    onOpenWorkout: (Long) -> Unit,
    onOpenProgress: () -> Unit
) {
    val vm = appViewModel { HomeViewModel(it) }
    val state by vm.state.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        onStartWorkout = { vm.startWorkout(onOpenWorkoutTab) },
        onResumeWorkout = onOpenWorkoutTab,
        onOpenWorkout = onOpenWorkout,
        onOpenProgress = onOpenProgress
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onStartWorkout: () -> Unit,
    onResumeWorkout: () -> Unit,
    onOpenWorkout: (Long) -> Unit,
    onOpenProgress: () -> Unit
) {
    val locale = currentLocale()
    val greeting = if (state.userName.isNotBlank()) {
        stringResource(R.string.greeting_name, state.userName)
    } else stringResource(R.string.greeting)

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ContentColumn {
            ScreenHeader(
                title = greeting,
                overline = Dates.fullDay(System.currentTimeMillis(), locale).replaceFirstChar { it.titlecase(locale) }
            )

            if (state.loading) return@ContentColumn

            WeekSummaryCard(week = state.week, goal = state.goal, todayIndex = state.todayIndex)
            Spacer(Modifier.height(Spacing.md))

            val active = state.activeWorkout
            if (active != null) {
                ActiveWorkoutBanner(active, onResume = onResumeWorkout)
            } else {
                PrimaryButton(
                    text = stringResource(R.string.start_workout),
                    onClick = onStartWorkout,
                    icon = R.drawable.ic_play,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            val last = state.lastWorkout
            if (last == null) {
                if (active == null) {
                    EmptyState(
                        icon = R.drawable.ic_fitness,
                        title = stringResource(R.string.home_empty_title),
                        body = stringResource(R.string.home_empty_body)
                    )
                }
            } else {
                Spacer(Modifier.height(Spacing.md))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    StatTile(
                        label = stringResource(R.string.stat_week_volume),
                        value = Format.volume(state.week.volume, locale),
                        unit = stringResource(R.string.kg),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = stringResource(R.string.stat_total_workouts),
                        value = state.totalWorkouts.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = stringResource(R.string.stat_streak),
                        value = state.streak.toString(),
                        unit = pluralStringResource(R.plurals.weeks_count, state.streak, state.streak)
                            .substringAfter(' '),
                        modifier = Modifier.weight(1f)
                    )
                }

                SectionTitle(stringResource(R.string.last_workout)) {
                    TextButton(onClick = onOpenProgress) { Text(stringResource(R.string.see_all)) }
                }
                WorkoutSummaryCard(workout = last, onClick = { onOpenWorkout(last.id) }, showExercises = true)
            }
            Spacer(Modifier.height(Spacing.xl))
        }
    }
}

@Composable
private fun ActiveWorkoutBanner(workout: Workout, onResume: () -> Unit) {
    val now = rememberNow()
    AppCard(
        onClick = onResume,
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.workout_in_progress),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    Format.duration(workout.durationMillis(now)),
                    style = MaterialTheme.typography.bodyMedium.tabular(),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            PrimaryButton(text = stringResource(R.string.continue_workout), onClick = onResume)
        }
    }
}

@Preview(showBackground = true, widthDp = 380, heightDp = 800)
@Composable
private fun HomeEmptyPreview() {
    GymTrackerTheme {
        HomeScreen(HomeUiState(loading = false), {}, {}, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 380, heightDp = 800)
@Composable
private fun HomeFilledPreview() {
    GymTrackerTheme(darkTheme = true) {
        HomeScreen(
            HomeUiState(
                loading = false,
                userName = "Danielius",
                goal = 3,
                week = WeekStats(0, 2, 12450.0, setOf(0, 2)),
                todayIndex = 3,
                lastWorkout = PreviewData.workout,
                totalWorkouts = 14,
                streak = 5
            ),
            {}, {}, {}, {}
        )
    }
}

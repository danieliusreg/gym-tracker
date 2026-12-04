package com.example.sporto_programele.ui.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.sporto_programele.AppContainer
import com.example.sporto_programele.R
import com.example.sporto_programele.domain.Format
import com.example.sporto_programele.domain.Workout
import com.example.sporto_programele.domain.WorkoutExercise
import com.example.sporto_programele.ui.components.AppCard
import com.example.sporto_programele.ui.components.ConfirmDialog
import com.example.sporto_programele.ui.components.Dates
import com.example.sporto_programele.ui.components.MaxContentWidth
import com.example.sporto_programele.ui.components.SecondaryTopBar
import com.example.sporto_programele.ui.components.StatTile
import com.example.sporto_programele.ui.components.appViewModel
import com.example.sporto_programele.ui.components.currentLocale
import com.example.sporto_programele.ui.theme.Spacing
import com.example.sporto_programele.ui.theme.tabular
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DetailState {
    data object Loading : DetailState
    data object Missing : DetailState
    data class Loaded(val workout: Workout) : DetailState
}

class WorkoutDetailViewModel(container: AppContainer, private val workoutId: Long) : ViewModel() {
    private val repo = container.workouts

    val state: StateFlow<DetailState> = repo.workout(workoutId)
        .map { if (it == null) DetailState.Missing else DetailState.Loaded(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailState.Loading)

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repo.deleteWorkout(workoutId)
            onDeleted()
        }
    }
}

@Composable
fun WorkoutDetailRoute(workoutId: Long, onBack: () -> Unit, onDeleted: () -> Unit) {
    val vm = appViewModel(key = "workout-$workoutId") { WorkoutDetailViewModel(it, workoutId) }
    val state by vm.state.collectAsStateWithLifecycle()
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val locale = currentLocale()
    val is24h = android.text.format.DateFormat.is24HourFormat(LocalContext.current)

    val loaded = state as? DetailState.Loaded
    Column(modifier = Modifier.fillMaxSize()) {
        SecondaryTopBar(
            title = loaded?.workout?.let { Dates.shortDay(it.startedAt, locale).replaceFirstChar { c -> c.titlecase(locale) } } ?: "",
            onBack = onBack,
            actions = {
                if (loaded != null) {
                    IconButton(onClick = { confirmDelete = true }) {
                        Icon(painterResource(R.drawable.ic_delete), contentDescription = stringResource(R.string.delete_workout))
                    }
                }
            }
        )
        when (val s = state) {
            DetailState.Loading -> Unit
            DetailState.Missing -> Text(
                stringResource(R.string.workout_not_found),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(Spacing.xl)
            )
            is DetailState.Loaded -> WorkoutDetailContent(s.workout, is24h)
        }
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.delete_workout_title),
            text = stringResource(R.string.delete_workout_body),
            confirmLabel = stringResource(R.string.delete),
            destructive = true,
            onConfirm = { confirmDelete = false; vm.delete(onDeleted) },
            onDismiss = { confirmDelete = false }
        )
    }
}

@Composable
private fun WorkoutDetailContent(workout: Workout, is24h: Boolean) {
    val locale = currentLocale()
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = MaxContentWidth).fillMaxSize(),
            contentPadding = PaddingValues(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            item {
                Text(
                    Dates.time(workout.startedAt, locale, is24h) + " – " + Dates.time(workout.finishedAt ?: workout.startedAt, locale, is24h),
                    style = MaterialTheme.typography.bodyMedium.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(Spacing.md))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    StatTile(
                        label = stringResource(R.string.duration),
                        value = Format.minutes(workout.durationMillis()).toString(),
                        unit = "min",
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = stringResource(R.string.sets),
                        value = workout.completedSets.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = stringResource(R.string.total_volume),
                        value = Format.volume(workout.volume, locale),
                        unit = stringResource(R.string.kg),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            items(workout.exercises, key = { it.id }) { exercise -> ExerciseDetailCard(exercise) }
        }
    }
}

@Composable
private fun ExerciseDetailCard(exercise: WorkoutExercise) {
    val locale = currentLocale()
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(exercise.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text(
                stringResource(R.string.unit_kg, Format.volume(exercise.volume, locale)),
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(Spacing.sm))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        exercise.sets.forEachIndexed { index, set ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${index + 1}",
                    style = MaterialTheme.typography.bodyMedium.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(32.dp)
                )
                Text(
                    stringResource(R.string.set_line, Format.weight(set.weightKg ?: 0.0, locale), set.reps ?: 0),
                    style = MaterialTheme.typography.bodyLarge.tabular(),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    stringResource(R.string.unit_kg, Format.volume(set.volume, locale)),
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

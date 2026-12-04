package com.example.sporto_programele.ui.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sporto_programele.R
import com.example.sporto_programele.domain.Format
import com.example.sporto_programele.domain.Workout
import com.example.sporto_programele.domain.WorkoutExercise
import com.example.sporto_programele.domain.WorkoutSet
import com.example.sporto_programele.ui.components.ConfirmDialog
import com.example.sporto_programele.ui.components.EmptyState
import com.example.sporto_programele.ui.components.LocalSnackbarHost
import com.example.sporto_programele.ui.components.MaxContentWidth
import com.example.sporto_programele.ui.components.PreviewData
import com.example.sporto_programele.ui.components.PrimaryButton
import com.example.sporto_programele.ui.components.SecondaryButton
import com.example.sporto_programele.ui.components.appViewModel
import com.example.sporto_programele.ui.components.currentLocale
import com.example.sporto_programele.ui.components.exercisesText
import com.example.sporto_programele.ui.components.rememberNow
import com.example.sporto_programele.ui.components.setsText
import com.example.sporto_programele.ui.theme.GymTrackerTheme
import com.example.sporto_programele.ui.theme.Spacing
import com.example.sporto_programele.ui.theme.tabular
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult
import kotlinx.coroutines.launch

@Composable
fun WorkoutRoute(onFinished: () -> Unit) {
    val vm = appViewModel { WorkoutViewModel(it) }
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = LocalSnackbarHost.current
    val scope = rememberCoroutineScope()
    val removedText = stringResource(R.string.exercise_removed)
    val undoText = stringResource(R.string.undo)

    WorkoutScreen(
        state = state,
        actions = WorkoutActions(
            onStart = vm::start,
            onAddExercise = vm::addExercise,
            onRenameExercise = vm::renameExercise,
            onRemoveExercise = { exercise ->
                vm.removeExercise(exercise.id)
                scope.launch {
                    val result = snackbar.showSnackbar(removedText, undoText, duration = SnackbarDuration.Short)
                    if (result == SnackbarResult.ActionPerformed) vm.restoreExercise(exercise)
                }
            },
            onAddSet = vm::addSet,
            onUpdateSet = vm::updateSet,
            onDeleteSet = vm::deleteSet,
            onFinish = { vm.finish(onFinished) },
            onDiscard = vm::discard
        )
    )
}

class WorkoutActions(
    val onStart: () -> Unit = {},
    val onAddExercise: (String) -> Unit = {},
    val onRenameExercise: (Long, String) -> Unit = { _, _ -> },
    val onRemoveExercise: (WorkoutExercise) -> Unit = {},
    val onAddSet: (Long) -> Unit = {},
    val onUpdateSet: (Long, Double?, Int?, Boolean) -> Unit = { _, _, _, _ -> },
    val onDeleteSet: (Long) -> Unit = {},
    val onFinish: () -> Unit = {},
    val onDiscard: () -> Unit = {}
)

@Composable
fun WorkoutScreen(state: WorkoutUiState, actions: WorkoutActions) {
    if (state.loading) return
    val active = state.active
    if (active == null) {
        WorkoutStart(onStart = actions.onStart)
    } else {
        ActiveWorkout(workout = active, state = state, actions = actions)
    }
}

@Composable
private fun WorkoutStart(onStart: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        EmptyState(
            icon = R.drawable.ic_fitness,
            title = stringResource(R.string.workout_start_title),
            body = stringResource(R.string.workout_start_body),
            modifier = Modifier.widthIn(max = 420.dp)
        ) {
            PrimaryButton(
                text = stringResource(R.string.start_workout),
                onClick = onStart,
                icon = R.drawable.ic_play
            )
        }
    }
}

@Composable
private fun ActiveWorkout(workout: Workout, state: WorkoutUiState, actions: WorkoutActions) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showFinishDialog by rememberSaveable { mutableStateOf(false) }
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }
    var renameTarget by rememberSaveable { mutableStateOf<Long?>(null) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = MaxContentWidth)
                .fillMaxSize()
        ) {
            WorkoutHeader(workout = workout, onFinish = { showFinishDialog = true })
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding(),
                contentPadding = PaddingValues(start = Spacing.lg, end = Spacing.lg, top = Spacing.lg, bottom = Spacing.xxl),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                if (workout.exercises.isEmpty()) {
                    item {
                        Text(
                            stringResource(R.string.workout_empty_exercises),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = Spacing.sm)
                        )
                    }
                }
                items(workout.exercises, key = { it.id }) { exercise ->
                    ExerciseCard(
                        exercise = exercise,
                        previous = state.previous[exercise.name.lowercase()].orEmpty(),
                        actions = actions,
                        onRename = { renameTarget = exercise.id },
                        modifier = Modifier.animateItem()
                    )
                }
                item {
                    SecondaryButton(
                        text = stringResource(R.string.add_exercise),
                        onClick = { showAddDialog = true },
                        icon = R.drawable.ic_add,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    TextButton(
                        onClick = { showDiscardDialog = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.discard_workout)) }
                }
            }
        }
    }

    if (showAddDialog) {
        ExerciseNameDialog(
            title = stringResource(R.string.add_exercise),
            confirmLabel = stringResource(R.string.add_exercise),
            initial = "",
            suggestions = state.exerciseNames.filter { name ->
                workout.exercises.none { it.name.equals(name, ignoreCase = true) }
            },
            onConfirm = { actions.onAddExercise(it); showAddDialog = false },
            onDismiss = { showAddDialog = false }
        )
    }

    renameTarget?.let { id ->
        val exercise = workout.exercises.firstOrNull { it.id == id }
        if (exercise == null) {
            renameTarget = null
        } else {
            ExerciseNameDialog(
                title = stringResource(R.string.rename_exercise),
                confirmLabel = stringResource(R.string.save),
                initial = exercise.name,
                suggestions = emptyList(),
                onConfirm = { actions.onRenameExercise(id, it); renameTarget = null },
                onDismiss = { renameTarget = null }
            )
        }
    }

    if (showFinishDialog) {
        FinishDialog(
            workout = workout,
            onConfirm = { showFinishDialog = false; actions.onFinish() },
            onDismiss = { showFinishDialog = false }
        )
    }

    if (showDiscardDialog) {
        ConfirmDialog(
            title = stringResource(R.string.discard_workout_title),
            text = stringResource(R.string.discard_workout_body),
            confirmLabel = stringResource(R.string.discard),
            dismissLabel = stringResource(R.string.keep_training),
            destructive = true,
            onConfirm = { showDiscardDialog = false; actions.onDiscard() },
            onDismiss = { showDiscardDialog = false }
        )
    }
}

@Composable
private fun WorkoutHeader(workout: Workout, onFinish: () -> Unit) {
    val now = rememberNow()
    val locale = currentLocale()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Spacing.lg, end = Spacing.lg, top = Spacing.lg, bottom = Spacing.md)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.workout_title),
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(Spacing.md))
            PrimaryButton(text = stringResource(R.string.finish), onClick = onFinish)
        }
        Spacer(Modifier.height(Spacing.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            HeaderMetric(stringResource(R.string.elapsed_time), Format.duration(workout.durationMillis(now)), Modifier.weight(1f))
            HeaderMetric(stringResource(R.string.volume), stringResource(R.string.unit_kg, Format.volume(workout.volume, locale)), Modifier.weight(1f))
            HeaderMetric(stringResource(R.string.sets), "${workout.completedSets}/${workout.totalSets}", Modifier.weight(1f))
        }
    }
}

@Composable
private fun HeaderMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(value, style = MaterialTheme.typography.titleSmall.tabular(), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun FinishDialog(workout: Workout, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    if (!workout.canFinish) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.finish_nothing_title)) },
            text = { Text(stringResource(R.string.finish_nothing_body)) },
            confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.ok)) } }
        )
        return
    }
    val locale = currentLocale()
    val incomplete = workout.totalSets - workout.completedSets
    val summary = stringResource(
        R.string.finish_workout_summary,
        stringResource(R.string.minutes_short, Format.minutes(workout.durationMillis())),
        setsText(workout.completedSets),
        Format.volume(workout.volume, locale)
    )
    val text = buildString {
        append(exercisesText(workout.exercises.count { it.completedSets > 0 }))
        append(" · ")
        append(summary)
        if (incomplete > 0) {
            append("\n\n")
            append(pluralStringResource(R.plurals.incomplete_sets_warning, incomplete, incomplete))
        }
    }
    ConfirmDialog(
        title = stringResource(R.string.finish_workout_title),
        text = text,
        confirmLabel = stringResource(R.string.finish),
        dismissLabel = stringResource(R.string.keep_training),
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

@Preview(showBackground = true, widthDp = 380, heightDp = 800)
@Composable
private fun ActiveWorkoutPreview() {
    GymTrackerTheme(darkTheme = true) {
        WorkoutScreen(
            WorkoutUiState(
                loading = false,
                active = PreviewData.activeWorkout,
                previous = mapOf("squat" to listOf(WorkoutSet(1, 0, 95.0, 5, true)))
            ),
            WorkoutActions()
        )
    }
}

@Preview(showBackground = true, widthDp = 380, heightDp = 700)
@Composable
private fun WorkoutStartPreview() {
    GymTrackerTheme {
        WorkoutScreen(WorkoutUiState(loading = false), WorkoutActions())
    }
}

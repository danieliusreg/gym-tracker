package com.example.sporto_programele.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.sporto_programele.R
import com.example.sporto_programele.domain.Format
import com.example.sporto_programele.domain.Workout
import com.example.sporto_programele.domain.WorkoutExercise
import com.example.sporto_programele.ui.theme.Spacing
import com.example.sporto_programele.ui.theme.tabular

/** "45 min · 4 exercises · 8 450 kg" */
@Composable
fun workoutMetaLine(workout: Workout): String {
    val locale = currentLocale()
    return listOf(
        stringResource(R.string.minutes_short, Format.minutes(workout.durationMillis())),
        exercisesText(workout.exercises.size),
        stringResource(R.string.unit_kg, Format.volume(workout.volume, locale))
    ).joinToString(" · ")
}

/** "3 × 80 kg" style summary of an exercise's sets, or the best set when weights differ. */
@Composable
fun exerciseSetSummary(exercise: WorkoutExercise): String {
    val locale = currentLocale()
    val done = exercise.sets.filter { it.completed && it.weightKg != null && it.reps != null }
    if (done.isEmpty()) return setsText(exercise.sets.size)
    val first = done.first()
    val same = done.all { it.weightKg == first.weightKg && it.reps == first.reps }
    return if (same) {
        "${done.size} × " + stringResource(R.string.set_line, Format.weight(first.weightKg!!, locale), first.reps!!)
    } else {
        val best = done.maxBy { it.weightKg!! }
        setsText(done.size) + " · " + stringResource(R.string.set_line, Format.weight(best.weightKg!!, locale), best.reps!!)
    }
}

/** Card for a finished workout, used on Home and in the history list. */
@Composable
fun WorkoutSummaryCard(
    workout: Workout,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showExercises: Boolean = false
) {
    val locale = currentLocale()
    AppCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    Dates.shortDay(workout.startedAt, locale).replaceFirstChar { it.titlecase(locale) },
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    workoutMetaLine(workout),
                    style = MaterialTheme.typography.bodyMedium.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
        if (showExercises && workout.exercises.isNotEmpty()) {
            Spacer(Modifier.height(Spacing.md))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(Spacing.sm))
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                workout.exercises.take(4).forEach { exercise ->
                    Row {
                        Text(
                            exercise.name,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.size(Spacing.sm))
                        Text(
                            exerciseSetSummary(exercise),
                            style = MaterialTheme.typography.bodyMedium.tabular(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (workout.exercises.size > 4) {
                    Text(
                        "+${workout.exercises.size - 4}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

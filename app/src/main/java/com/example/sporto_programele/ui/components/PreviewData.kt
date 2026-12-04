package com.example.sporto_programele.ui.components

import com.example.sporto_programele.domain.Workout
import com.example.sporto_programele.domain.WorkoutExercise
import com.example.sporto_programele.domain.WorkoutSet

/** Sample data for @Preview functions and screenshot tests. */
object PreviewData {
    private const val START = 1_764_900_000_000L

    private fun sets(vararg s: Pair<Double, Int>, completed: Boolean = true) =
        s.mapIndexed { i, (w, r) -> WorkoutSet(i.toLong() + 1, i, w, r, completed) }

    val workout = Workout(
        id = 1,
        startedAt = START,
        finishedAt = START + 52 * 60_000,
        exercises = listOf(
            WorkoutExercise(1, "Squat", 0, sets(100.0 to 5, 100.0 to 5, 100.0 to 5)),
            WorkoutExercise(2, "Bench press", 1, sets(80.0 to 8, 80.0 to 8, 75.0 to 10)),
            WorkoutExercise(3, "Barbell row", 2, sets(70.0 to 10, 70.0 to 10)),
            WorkoutExercise(4, "Pull-up", 3, sets(0.0 to 10, 0.0 to 8))
        )
    )

    val activeWorkout = Workout(
        id = 2,
        startedAt = START,
        finishedAt = null,
        exercises = listOf(
            WorkoutExercise(5, "Squat", 0, listOf(
                WorkoutSet(10, 0, 100.0, 5, true),
                WorkoutSet(11, 1, 100.0, 5, true),
                WorkoutSet(12, 2, 100.0, 5, false)
            )),
            WorkoutExercise(6, "Overhead press", 1, listOf(
                WorkoutSet(13, 0, null, null, false)
            ))
        )
    )
}

package com.example.sporto_programele.domain

import com.example.sporto_programele.ui.workout.WorkoutViewModel
import org.junit.Assert.assertEquals
import org.junit.Test

class PreviousSetsTest {

    private fun workout(id: Long, start: Long, name: String, weight: Double, completed: Boolean = true) = Workout(
        id, start, start + 1,
        listOf(WorkoutExercise(id, name, 0, listOf(WorkoutSet(id, 0, weight, 5, completed))))
    )

    @Test
    fun usesNewestWorkoutAndIgnoresCase() {
        // finishedWorkouts are ordered newest first
        val history = listOf(workout(2, 2_000, "squat", 95.0), workout(1, 1_000, "Squat", 90.0))
        val previous = WorkoutViewModel.previousSets(history)
        assertEquals(95.0, previous.getValue("squat").single().weightKg!!, 0.0)
    }

    @Test
    fun onlyCompletedSetsAreShownAsPrevious() {
        val previous = WorkoutViewModel.previousSets(listOf(workout(1, 1_000, "Row", 60.0, completed = false)))
        assertEquals(0, previous.getValue("row").size)
    }
}

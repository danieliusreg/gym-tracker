package com.example.sporto_programele.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VolumeTest {

    @Test
    fun setVolumeIsWeightTimesReps() {
        assertEquals(800.0, setVolume(80.0, 10), 0.0)
        assertEquals(225.0, setVolume(22.5, 10), 0.0)
        assertEquals(0.0, setVolume(0.0, 12), 0.0)
    }

    @Test
    fun onlyCompletedSetsCountTowardsVolume() {
        val exercise = WorkoutExercise(
            1, "Bench press", 0, listOf(
                WorkoutSet(1, 0, 80.0, 10, completed = true),
                WorkoutSet(2, 1, 80.0, 10, completed = true),
                WorkoutSet(3, 2, 80.0, 10, completed = true),
                WorkoutSet(4, 3, 80.0, 10, completed = false),
                WorkoutSet(5, 4, null, null, completed = false)
            )
        )
        // Same result as the original 80 kg × 10 reps × 3 sets test.
        assertEquals(2400.0, exercise.volume, 0.0)
        assertEquals(3, exercise.completedSets)
    }

    @Test
    fun workoutTotalsAddUpExercises() {
        val workout = Workout(
            1, 0L, null, listOf(
                WorkoutExercise(1, "A", 0, listOf(WorkoutSet(1, 0, 100.0, 5, true))),
                WorkoutExercise(2, "B", 1, listOf(WorkoutSet(2, 0, 50.0, 10, true), WorkoutSet(3, 1, 50.0, 10, false)))
            )
        )
        assertEquals(1000.0, workout.volume, 0.0)
        assertEquals(2, workout.completedSets)
        assertEquals(3, workout.totalSets)
        assertTrue(workout.canFinish)
        assertFalse(workout.copy(exercises = emptyList()).canFinish)
    }
}

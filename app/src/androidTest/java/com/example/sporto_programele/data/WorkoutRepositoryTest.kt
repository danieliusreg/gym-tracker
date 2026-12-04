package com.example.sporto_programele.data

import android.content.Context
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.sporto_programele.data.db.GymDatabase
import com.example.sporto_programele.ui.workout.WorkoutViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class WorkoutRepositoryTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var db: GymDatabase
    private lateinit var repo: WorkoutRepository

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(context, GymDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = WorkoutRepository(db)
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun onlyOneActiveWorkoutExists() = runTest {
        val first = repo.startWorkout(now = 1_000)
        val second = repo.startWorkout(now = 2_000)
        assertEquals(first, second)
    }

    @Test
    fun newSetCopiesPreviousValues() = runTest {
        val workoutId = repo.startWorkout()
        val exerciseId = repo.addExercise(workoutId, "Squat")
        val firstSet = repo.activeWorkout.first()!!.exercises.single().sets.single()
        repo.updateSet(firstSet.id, 100.0, 5, completed = true)
        repo.addSet(exerciseId)

        val sets = repo.activeWorkout.first()!!.exercises.single().sets
        assertEquals(2, sets.size)
        assertEquals(100.0, sets[1].weightKg!!, 0.0)
        assertEquals(5, sets[1].reps)
        assertFalse(sets[1].completed)
    }

    @Test
    fun finishingRequiresACompletedSet() = runTest {
        val workoutId = repo.startWorkout()
        repo.addExercise(workoutId, "Squat")
        assertFalse(repo.finishWorkout(workoutId))
        assertNotNull(repo.activeWorkout.first())
    }

    @Test
    fun finishingKeepsOnlyCompletedSetsAndCalculatesVolume() = runTest {
        val workoutId = repo.startWorkout(now = 1_000)
        val squat = repo.addExercise(workoutId, "Squat")
        repo.addExercise(workoutId, "Plank") // never completed -> removed
        repo.addSet(squat)
        repo.addSet(squat)
        val sets = repo.activeWorkout.first()!!.exercises.first().sets
        repo.updateSet(sets[0].id, 80.0, 10, true)
        repo.updateSet(sets[1].id, 80.0, 10, true)
        repo.updateSet(sets[2].id, 80.0, 10, false)

        assertTrue(repo.finishWorkout(workoutId, now = 5_000))

        assertNull(repo.activeWorkout.first())
        val saved = repo.finishedWorkouts.first().single()
        assertEquals(5_000L, saved.finishedAt)
        assertEquals(listOf("Squat"), saved.exercises.map { it.name })
        assertEquals(2, saved.completedSets)
        assertEquals(1600.0, saved.volume, 0.0)
    }

    @Test
    fun removedExerciseCanBeRestored() = runTest {
        val workoutId = repo.startWorkout()
        val id = repo.addExercise(workoutId, "Row")
        val exercise = repo.activeWorkout.first()!!.exercises.single()
        repo.deleteExercise(id)
        assertTrue(repo.activeWorkout.first()!!.exercises.isEmpty())

        repo.restoreExercise(workoutId, exercise)
        assertEquals("Row", repo.activeWorkout.first()!!.exercises.single().name)
    }

    @Test
    fun deletingAWorkoutRemovesItsExercisesAndSets() = runTest {
        val workoutId = repo.startWorkout()
        repo.addExercise(workoutId, "Deadlift")
        repo.deleteWorkout(workoutId)
        assertNull(repo.activeWorkout.first())
        assertNull(db.workoutDao().getWorkout(workoutId))
    }

    @Test
    fun previousSetsUseTheMostRecentWorkout() = runTest {
        suspend fun logSquat(start: Long, weight: Double) {
            val w = repo.startWorkout(now = start)
            repo.addExercise(w, "Squat")
            val set = repo.activeWorkout.first()!!.exercises.single().sets.single()
            repo.updateSet(set.id, weight, 5, true)
            repo.finishWorkout(w, now = start + 1)
        }
        logSquat(1_000, 90.0)
        logSquat(2_000, 95.0)

        val previous = WorkoutViewModel.previousSets(repo.finishedWorkouts.first())
        assertEquals(95.0, previous.getValue("squat").single().weightKg!!, 0.0)
        assertEquals(listOf("Squat"), repo.exerciseNames.first())
    }
}

/** Simulates closing the app: data written to the on-disk database is read back by a new instance. */
@RunWith(AndroidJUnit4::class)
class PersistenceTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun workoutsSurviveReopeningTheDatabase() = runTest {
        val name = "persistence_test.db"
        context.deleteDatabase(name)
        fun open() = Room.databaseBuilder(context, GymDatabase::class.java, name).build()
        val first = open()
        val repo = WorkoutRepository(first)
        val id = repo.startWorkout(now = 1_000)
        repo.addExercise(id, "Bench press")
        val set = repo.activeWorkout.first()!!.exercises.single().sets.single()
        repo.updateSet(set.id, 60.0, 8, true)
        repo.finishWorkout(id, now = 2_000)
        // An unfinished workout must also be restored after a restart.
        val active = repo.startWorkout(now = 3_000)
        repo.addExercise(active, "Squat")
        first.close()

        val second = open()
        val reopened = WorkoutRepository(second)
        val history = reopened.finishedWorkouts.first()
        assertEquals(1, history.size)
        assertEquals(480.0, history.single().volume, 0.0)
        assertEquals("Squat", reopened.activeWorkout.first()!!.exercises.single().name)
        second.close()
        context.deleteDatabase(name)
    }
}

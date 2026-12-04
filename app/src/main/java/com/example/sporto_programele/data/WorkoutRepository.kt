package com.example.sporto_programele.data

import androidx.room.withTransaction
import com.example.sporto_programele.data.db.ExerciseEntity
import com.example.sporto_programele.data.db.GymDatabase
import com.example.sporto_programele.data.db.SetEntity
import com.example.sporto_programele.data.db.WorkoutEntity
import com.example.sporto_programele.data.db.WorkoutWithExercises
import com.example.sporto_programele.domain.Workout
import com.example.sporto_programele.domain.WorkoutExercise
import com.example.sporto_programele.domain.WorkoutSet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Single entry point for workout data. Every change is written to the database immediately. */
class WorkoutRepository(private val db: GymDatabase) {

    private val dao = db.workoutDao()

    val activeWorkout: Flow<Workout?> = dao.observeActive().map { it?.toDomain() }
    val finishedWorkouts: Flow<List<Workout>> = dao.observeFinished().map { list -> list.map { it.toDomain() } }
    val exerciseNames: Flow<List<String>> = dao.observeExerciseNames()

    fun workout(id: Long): Flow<Workout?> = dao.observeWorkout(id).map { it?.toDomain() }

    /** Returns the running workout, or starts a new one. There is never more than one. */
    suspend fun startWorkout(now: Long = System.currentTimeMillis()): Long = db.withTransaction {
        dao.activeWorkoutId() ?: dao.insertWorkout(WorkoutEntity(startedAt = now))
    }

    /** Adds an exercise with one empty set. */
    suspend fun addExercise(workoutId: Long, name: String): Long = db.withTransaction {
        val position = dao.maxExercisePosition(workoutId) + 1
        val id = dao.insertExercise(ExerciseEntity(workoutId = workoutId, name = name, position = position))
        dao.insertSet(SetEntity(exerciseId = id, position = 0, weightKg = null, reps = null))
        id
    }

    /** Adds a set that copies the previous set's weight and reps, so repeated sets are one tap. */
    suspend fun addSet(exerciseId: Long) = db.withTransaction {
        val last = dao.lastSet(exerciseId)
        dao.insertSet(
            SetEntity(
                exerciseId = exerciseId,
                position = (last?.position ?: -1) + 1,
                weightKg = last?.weightKg,
                reps = last?.reps
            )
        )
    }

    suspend fun updateSet(setId: Long, weightKg: Double?, reps: Int?, completed: Boolean) =
        dao.updateSet(setId, weightKg, reps, completed)

    suspend fun deleteSet(setId: Long) = dao.deleteSet(setId)

    suspend fun renameExercise(exerciseId: Long, name: String) = dao.renameExercise(exerciseId, name)

    suspend fun deleteExercise(exerciseId: Long) = dao.deleteExercise(exerciseId)

    /** Puts a removed exercise back (used by "Undo"). */
    suspend fun restoreExercise(workoutId: Long, exercise: WorkoutExercise) = db.withTransaction {
        val id = dao.insertExercise(
            ExerciseEntity(workoutId = workoutId, name = exercise.name, position = exercise.position)
        )
        dao.insertSets(exercise.sets.map {
            SetEntity(
                exerciseId = id,
                position = it.position,
                weightKg = it.weightKg,
                reps = it.reps,
                completed = it.completed
            )
        })
    }

    /**
     * Finishes the workout. Sets that were not marked as done are removed, together with
     * exercises that end up empty, so history only contains what was actually performed.
     * Returns false (and changes nothing) when no set is completed.
     */
    suspend fun finishWorkout(workoutId: Long, now: Long = System.currentTimeMillis()): Boolean =
        db.withTransaction {
            val workout = dao.getWorkout(workoutId)?.toDomain() ?: return@withTransaction false
            if (!workout.canFinish) return@withTransaction false
            dao.deleteIncompleteSets(workoutId)
            dao.deleteEmptyExercises(workoutId)
            dao.setFinished(workoutId, now)
            true
        }

    /** Deletes a workout with all its exercises and sets (cascade). */
    suspend fun deleteWorkout(workoutId: Long) = dao.deleteWorkout(workoutId)
}

internal fun WorkoutWithExercises.toDomain(): Workout = Workout(
    id = workout.id,
    startedAt = workout.startedAt,
    finishedAt = workout.finishedAt,
    exercises = exercises
        .sortedBy { it.exercise.position }
        .map { e ->
            WorkoutExercise(
                id = e.exercise.id,
                name = e.exercise.name,
                position = e.exercise.position,
                sets = e.sets.sortedBy { it.position }.map { s ->
                    WorkoutSet(
                        id = s.id,
                        position = s.position,
                        weightKg = s.weightKg,
                        reps = s.reps,
                        completed = s.completed
                    )
                }
            )
        }
)

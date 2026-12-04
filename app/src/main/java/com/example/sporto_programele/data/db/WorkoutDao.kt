package com.example.sporto_programele.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    @Transaction
    @Query("SELECT * FROM workouts WHERE finishedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    fun observeActive(): Flow<WorkoutWithExercises?>

    @Transaction
    @Query("SELECT * FROM workouts WHERE finishedAt IS NOT NULL ORDER BY startedAt DESC")
    fun observeFinished(): Flow<List<WorkoutWithExercises>>

    @Transaction
    @Query("SELECT * FROM workouts WHERE id = :id")
    fun observeWorkout(id: Long): Flow<WorkoutWithExercises?>

    @Transaction
    @Query("SELECT * FROM workouts WHERE id = :id")
    suspend fun getWorkout(id: Long): WorkoutWithExercises?

    @Query("SELECT id FROM workouts WHERE finishedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    suspend fun activeWorkoutId(): Long?

    /** Exercise names from finished workouts, most recently used first. */
    @Query(
        """
        SELECT e.name FROM exercises e
        JOIN workouts w ON w.id = e.workoutId
        WHERE w.finishedAt IS NOT NULL
        GROUP BY e.name COLLATE NOCASE
        ORDER BY MAX(w.startedAt) DESC
        LIMIT 40
        """
    )
    fun observeExerciseNames(): Flow<List<String>>

    @Insert
    suspend fun insertWorkout(workout: WorkoutEntity): Long

    @Insert
    suspend fun insertExercise(exercise: ExerciseEntity): Long

    @Insert
    suspend fun insertSet(set: SetEntity): Long

    @Insert
    suspend fun insertSets(sets: List<SetEntity>)

    @Query("SELECT * FROM sets WHERE exerciseId = :exerciseId ORDER BY position DESC LIMIT 1")
    suspend fun lastSet(exerciseId: Long): SetEntity?

    @Query("SELECT COALESCE(MAX(position), -1) FROM exercises WHERE workoutId = :workoutId")
    suspend fun maxExercisePosition(workoutId: Long): Int

    @Query("UPDATE exercises SET name = :name WHERE id = :id")
    suspend fun renameExercise(id: Long, name: String)

    @Query("DELETE FROM exercises WHERE id = :id")
    suspend fun deleteExercise(id: Long)

    @Query("UPDATE sets SET weightKg = :weightKg, reps = :reps, completed = :completed WHERE id = :id")
    suspend fun updateSet(id: Long, weightKg: Double?, reps: Int?, completed: Boolean)

    @Query("DELETE FROM sets WHERE id = :id")
    suspend fun deleteSet(id: Long)

    @Query("UPDATE workouts SET finishedAt = :finishedAt WHERE id = :id")
    suspend fun setFinished(id: Long, finishedAt: Long)

    @Query("DELETE FROM workouts WHERE id = :id")
    suspend fun deleteWorkout(id: Long)

    @Query(
        """
        DELETE FROM sets WHERE completed = 0
        AND exerciseId IN (SELECT id FROM exercises WHERE workoutId = :workoutId)
        """
    )
    suspend fun deleteIncompleteSets(workoutId: Long)

    @Query(
        """
        DELETE FROM exercises WHERE workoutId = :workoutId
        AND id NOT IN (SELECT exerciseId FROM sets)
        """
    )
    suspend fun deleteEmptyExercises(workoutId: Long)
}

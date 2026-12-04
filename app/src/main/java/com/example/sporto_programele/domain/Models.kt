package com.example.sporto_programele.domain

/** One logged set. Weight and reps stay null until the user fills them in. */
data class WorkoutSet(
    val id: Long,
    val position: Int,
    val weightKg: Double?,
    val reps: Int?,
    val completed: Boolean
) {
    /** Only completed sets count towards volume. */
    val volume: Double
        get() = if (completed && weightKg != null && reps != null) setVolume(weightKg, reps) else 0.0
}

data class WorkoutExercise(
    val id: Long,
    val name: String,
    val position: Int,
    val sets: List<WorkoutSet>
) {
    val volume: Double get() = sets.sumOf { it.volume }
    val completedSets: Int get() = sets.count { it.completed }
}

data class Workout(
    val id: Long,
    val startedAt: Long,
    val finishedAt: Long?,
    val exercises: List<WorkoutExercise>
) {
    val volume: Double get() = exercises.sumOf { it.volume }
    val completedSets: Int get() = exercises.sumOf { it.completedSets }
    val totalSets: Int get() = exercises.sumOf { it.sets.size }
    val isFinished: Boolean get() = finishedAt != null
    val canFinish: Boolean get() = completedSets > 0

    fun durationMillis(now: Long = System.currentTimeMillis()): Long =
        ((finishedAt ?: now) - startedAt).coerceAtLeast(0)
}

/** Volume of a single set: weight × reps. */
fun setVolume(weightKg: Double, reps: Int): Double = weightKg * reps

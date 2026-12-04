package com.example.sporto_programele.ui.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sporto_programele.AppContainer
import com.example.sporto_programele.domain.Workout
import com.example.sporto_programele.domain.WorkoutExercise
import com.example.sporto_programele.domain.WorkoutSet
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WorkoutUiState(
    val loading: Boolean = true,
    val active: Workout? = null,
    /** Sets from the most recent finished workout, keyed by lower-case exercise name. */
    val previous: Map<String, List<WorkoutSet>> = emptyMap(),
    val exerciseNames: List<String> = emptyList()
)

class WorkoutViewModel(container: AppContainer) : ViewModel() {
    private val repo = container.workouts

    val state: StateFlow<WorkoutUiState> = combine(
        repo.activeWorkout,
        repo.finishedWorkouts,
        repo.exerciseNames
    ) { active, finished, names ->
        WorkoutUiState(
            loading = false,
            active = active,
            previous = previousSets(finished),
            exerciseNames = names
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WorkoutUiState())

    fun start() = launch { repo.startWorkout() }

    fun addExercise(name: String) {
        val id = state.value.active?.id ?: return
        launch { repo.addExercise(id, name) }
    }

    fun renameExercise(exerciseId: Long, name: String) = launch { repo.renameExercise(exerciseId, name) }

    fun removeExercise(exerciseId: Long) = launch { repo.deleteExercise(exerciseId) }

    fun restoreExercise(exercise: WorkoutExercise) {
        val id = state.value.active?.id ?: return
        launch { repo.restoreExercise(id, exercise) }
    }

    fun addSet(exerciseId: Long) = launch { repo.addSet(exerciseId) }

    fun updateSet(setId: Long, weightKg: Double?, reps: Int?, completed: Boolean) =
        launch { repo.updateSet(setId, weightKg, reps, completed) }

    fun deleteSet(setId: Long) = launch { repo.deleteSet(setId) }

    fun finish(onFinished: () -> Unit) {
        val id = state.value.active?.id ?: return
        viewModelScope.launch {
            if (repo.finishWorkout(id)) onFinished()
        }
    }

    fun discard() {
        val id = state.value.active?.id ?: return
        launch { repo.deleteWorkout(id) }
    }

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }

    companion object {
        fun previousSets(finished: List<Workout>): Map<String, List<WorkoutSet>> {
            val result = mutableMapOf<String, List<WorkoutSet>>()
            // finished is newest first, so the first match is the most recent one.
            for (workout in finished) {
                for (exercise in workout.exercises) {
                    val key = exercise.name.lowercase()
                    if (key !in result) result[key] = exercise.sets.filter { it.completed }
                }
            }
            return result
        }
    }
}

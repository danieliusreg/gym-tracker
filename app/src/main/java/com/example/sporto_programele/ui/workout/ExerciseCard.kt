package com.example.sporto_programele.ui.workout

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.sporto_programele.R
import com.example.sporto_programele.domain.Format
import com.example.sporto_programele.domain.InputError
import com.example.sporto_programele.domain.InputRules
import com.example.sporto_programele.domain.WorkoutExercise
import com.example.sporto_programele.domain.WorkoutSet
import com.example.sporto_programele.ui.components.AppCard
import com.example.sporto_programele.ui.components.currentLocale
import com.example.sporto_programele.ui.theme.Spacing
import com.example.sporto_programele.ui.theme.tabular

private val SetColumnWidth = 44.dp
private val CheckColumnWidth = 48.dp

@Composable
fun ExerciseCard(
    exercise: WorkoutExercise,
    previous: List<WorkoutSet>,
    actions: WorkoutActions,
    onRename: () -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = currentLocale()
    var menuOpen by remember { mutableStateOf(false) }

    AppCard(modifier = modifier, contentPadding = PaddingValues(start = Spacing.lg, end = Spacing.xs, top = Spacing.sm, bottom = Spacing.sm)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f).padding(vertical = Spacing.xs)) {
                Text(
                    exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (previous.isNotEmpty()) {
                    val text = previous.take(4).joinToString(", ") {
                        "${Format.weight(it.weightKg ?: 0.0, locale)}×${it.reps ?: 0}"
                    }
                    Text(
                        stringResource(R.string.previous_performance, text),
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(painterResource(R.drawable.ic_more_vert), contentDescription = stringResource(R.string.more_options))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.rename_exercise)) },
                        leadingIcon = { Icon(painterResource(R.drawable.ic_edit), null) },
                        onClick = { menuOpen = false; onRename() }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.remove_exercise), color = MaterialTheme.colorScheme.error) },
                        leadingIcon = { Icon(painterResource(R.drawable.ic_delete), null, tint = MaterialTheme.colorScheme.error) },
                        onClick = { menuOpen = false; actions.onRemoveExercise(exercise) }
                    )
                }
            }
        }

        if (exercise.sets.isNotEmpty()) {
            Spacer(Modifier.height(Spacing.xs))
            SetHeaderRow()
        }
        exercise.sets.forEachIndexed { index, set ->
            androidx.compose.runtime.key(set.id) {
                SetRow(
                    set = set,
                    number = index + 1,
                    previous = previous.getOrNull(index),
                    onUpdate = { w, r, c -> actions.onUpdateSet(set.id, w, r, c) },
                    onDelete = { actions.onDeleteSet(set.id) }
                )
            }
        }
        TextButton(onClick = { actions.onAddSet(exercise.id) }) {
            Icon(painterResource(R.drawable.ic_add), contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(Spacing.xs))
            Text(stringResource(R.string.add_set_description))
        }
    }
}

@Composable
private fun SetHeaderRow() {
    val style = MaterialTheme.typography.labelSmall
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier.fillMaxWidth().padding(end = Spacing.md - Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        Text(stringResource(R.string.column_set), style = style, color = color, textAlign = TextAlign.Center, modifier = Modifier.width(SetColumnWidth))
        Text(stringResource(R.string.column_kg), style = style, color = color, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        Text(stringResource(R.string.column_reps), style = style, color = color, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(CheckColumnWidth))
    }
}

@Composable
private fun SetRow(
    set: WorkoutSet,
    number: Int,
    previous: WorkoutSet?,
    onUpdate: (Double?, Int?, Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val locale = currentLocale()
    val focusManager = LocalFocusManager.current

    var weightText by rememberSaveable(set.id) { mutableStateOf(set.weightKg?.let { Format.weight(it, locale) } ?: "") }
    var repsText by rememberSaveable(set.id) { mutableStateOf(set.reps?.toString() ?: "") }
    var missingValues by rememberSaveable(set.id) { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var weightFocused by remember { mutableStateOf(false) }
    var repsFocused by remember { mutableStateOf(false) }

    // Keep the fields in sync when the stored value changes from elsewhere (e.g. a set
    // completed with last time's values). While a field is being edited, the text the user
    // typed wins, so a slower database update can never overwrite fresh input.
    LaunchedEffect(set.weightKg, weightFocused) {
        if (!weightFocused && InputRules.parseWeight(weightText).value != set.weightKg) {
            weightText = set.weightKg?.let { Format.weight(it, locale) } ?: ""
        }
    }
    LaunchedEffect(set.reps, repsFocused) {
        if (!repsFocused && InputRules.parseReps(repsText).value != set.reps) {
            repsText = set.reps?.toString() ?: ""
        }
    }

    val weight = InputRules.parseWeight(weightText)
    val reps = InputRules.parseReps(repsText)

    fun save(newWeightText: String, newRepsText: String) {
        missingValues = false
        val w = InputRules.parseWeight(newWeightText)
        val r = InputRules.parseReps(newRepsText)
        val newWeight = if (w.isValid) w.value else set.weightKg
        val newReps = if (r.isValid) r.value else set.reps
        val stillDone = set.completed && w.isValid && r.isValid && newWeight != null && newReps != null
        // Always write: comparing with `set` could skip a write while an older value is still in flight.
        onUpdate(newWeight, newReps, stillDone)
    }

    fun toggle() {
        if (set.completed) {
            onUpdate(set.weightKg, set.reps, false)
            return
        }
        val w = weight.value ?: previous?.weightKg
        val r = reps.value ?: previous?.reps
        if (weight.isValid && reps.isValid && w != null && r != null) {
            missingValues = false
            focusManager.clearFocus()
            onUpdate(w, r, true)
        } else {
            missingValues = true
        }
    }

    val rowColor by animateColorAsState(
        if (set.completed) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent,
        label = "setRow"
    )

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = Spacing.xs)
                .background(rowColor, MaterialTheme.shapes.small)
                .padding(vertical = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            Box {
                Surface(
                    onClick = { menuOpen = true },
                    shape = MaterialTheme.shapes.small,
                    color = Color.Transparent,
                    modifier = Modifier.width(SetColumnWidth).height(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            "$number",
                            style = MaterialTheme.typography.titleSmall.tabular(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.delete_set)) },
                        leadingIcon = { Icon(painterResource(R.drawable.ic_delete), null) },
                        onClick = { menuOpen = false; onDelete() }
                    )
                }
            }
            NumberField(
                value = weightText,
                onValueChange = {
                    weightText = InputRules.filterWeightInput(it)
                    save(weightText, repsText)
                },
                placeholder = previous?.weightKg?.let { Format.weight(it, locale) } ?: "0",
                isError = !weight.isValid,
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next,
                onImeAction = { focusManager.moveFocus(FocusDirection.Next) },
                description = stringResource(R.string.set_number, number) + ", " + stringResource(R.string.column_kg),
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { weightFocused = it.isFocused }
            )
            NumberField(
                value = repsText,
                onValueChange = {
                    repsText = InputRules.filterRepsInput(it)
                    save(weightText, repsText)
                },
                placeholder = previous?.reps?.toString() ?: "0",
                isError = !reps.isValid,
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
                onImeAction = { focusManager.clearFocus() },
                description = stringResource(R.string.set_number, number) + ", " + stringResource(R.string.column_reps),
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { repsFocused = it.isFocused }
            )
            CheckButton(checked = set.completed, number = number, onClick = ::toggle)
        }

        val error = when {
            weight.error == InputError.TooLarge -> R.string.error_weight_too_large
            weight.error == InputError.TooManyDecimals -> R.string.error_weight_decimals
            weight.error != null -> R.string.error_weight_invalid
            reps.error == InputError.TooSmall -> R.string.error_reps_too_small
            reps.error == InputError.TooLarge -> R.string.error_reps_too_large
            reps.error != null -> R.string.error_reps_invalid
            missingValues -> R.string.error_set_values
            else -> null
        }
        if (error != null) {
            Text(
                stringResource(error),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = SetColumnWidth + Spacing.sm, bottom = Spacing.xs)
            )
        }
    }
}

@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isError: Boolean,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    onImeAction: () -> Unit,
    description: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val textStyle = MaterialTheme.typography.titleMedium.tabular().copy(
        color = colors.onSurface,
        textAlign = TextAlign.Center
    )
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = textStyle,
        cursorBrush = SolidColor(colors.primary),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(onAny = { onImeAction() }),
        modifier = modifier
            .height(44.dp)
            .semantics { contentDescription = description },
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(colors.surfaceVariant, MaterialTheme.shapes.small)
                    .then(
                        if (isError) Modifier.border(BorderStroke(1.5.dp, colors.error), MaterialTheme.shapes.small)
                        else Modifier
                    )
                    .padding(horizontal = Spacing.sm),
                contentAlignment = Alignment.Center
            ) {
                if (value.isEmpty()) {
                    Text(placeholder, style = textStyle.copy(color = colors.onSurfaceVariant.copy(alpha = 0.55f)))
                }
                inner()
            }
        }
    )
}

@Composable
private fun CheckButton(checked: Boolean, number: Int, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val background by animateColorAsState(if (checked) colors.primary else colors.surfaceVariant, label = "check")
    val description = if (checked) stringResource(R.string.mark_set_not_done, number)
    else stringResource(R.string.mark_set_done, number)
    IconButton(onClick = onClick, modifier = Modifier.size(CheckColumnWidth)) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(background, MaterialTheme.shapes.small),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(R.drawable.ic_check),
                contentDescription = description,
                tint = if (checked) colors.onPrimary else colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseNameDialog(
    title: String,
    confirmLabel: String,
    initial: String,
    suggestions: List<String>,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var field by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(initial, TextRange(initial.length)))
    }
    var showError by rememberSaveable { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    fun submit(name: String) {
        val normalized = InputRules.normalizeName(name)
        if (normalized.isEmpty()) showError = true else onConfirm(normalized)
    }

    val typed = field.text.trim()
    val filtered = suggestions
        .filter { typed.isEmpty() || it.contains(typed, ignoreCase = true) }
        .filterNot { it.equals(typed, ignoreCase = true) }
        .take(8)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = field,
                    onValueChange = {
                        field = it.copy(text = it.text.take(InputRules.MAX_NAME_LENGTH))
                        showError = false
                    },
                    label = { Text(stringResource(R.string.exercise_name)) },
                    placeholder = { Text(stringResource(R.string.exercise_name_hint)) },
                    singleLine = true,
                    isError = showError,
                    supportingText = if (showError) {
                        { Text(stringResource(R.string.error_name_required)) }
                    } else null,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { submit(field.text) }),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focus)
                )
                if (filtered.isNotEmpty()) {
                    Spacer(Modifier.height(Spacing.md))
                    Text(
                        stringResource(R.string.recent_exercises),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        filtered.forEach { name ->
                            SuggestionChip(
                                onClick = { submit(name) },
                                label = { Text(name) },
                                shape = MaterialTheme.shapes.small
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { submit(field.text) }) { Text(confirmLabel) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}

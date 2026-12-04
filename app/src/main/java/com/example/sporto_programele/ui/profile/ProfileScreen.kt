package com.example.sporto_programele.ui.profile

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.sporto_programele.R
import com.example.sporto_programele.data.SettingsRepository
import com.example.sporto_programele.data.ThemeMode
import com.example.sporto_programele.ui.components.AppCard
import com.example.sporto_programele.ui.components.ContentColumn
import com.example.sporto_programele.ui.components.Links
import com.example.sporto_programele.ui.components.ScreenHeader
import com.example.sporto_programele.ui.components.SectionTitle
import com.example.sporto_programele.ui.components.SettingsRow
import com.example.sporto_programele.ui.components.appViewModel
import com.example.sporto_programele.ui.components.currentLocale
import com.example.sporto_programele.ui.components.openUrl
import com.example.sporto_programele.ui.theme.GymTrackerTheme
import com.example.sporto_programele.ui.theme.Spacing
import com.example.sporto_programele.ui.theme.tabular

@Composable
fun ProfileRoute(
    onOpenBusinessCard: () -> Unit,
    onOpenPortfolio: () -> Unit,
    onOpenContacts: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val vm = appViewModel { ProfileViewModel(it) }
    val goal by vm.weeklyGoal.collectAsStateWithLifecycle()
    val theme by vm.themeMode.collectAsStateWithLifecycle()
    val name by vm.userName.collectAsStateWithLifecycle()
    ProfileScreen(
        name = name,
        goal = goal,
        theme = theme,
        onNameChange = vm::setUserName,
        onGoalChange = vm::setWeeklyGoal,
        onThemeChange = vm::setThemeMode,
        onOpenBusinessCard = onOpenBusinessCard,
        onOpenPortfolio = onOpenPortfolio,
        onOpenContacts = onOpenContacts,
        onOpenAbout = onOpenAbout
    )
}

@Composable
fun ProfileScreen(
    name: String,
    goal: Int,
    theme: ThemeMode,
    onNameChange: (String) -> Unit,
    onGoalChange: (Int) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onOpenBusinessCard: () -> Unit,
    onOpenPortfolio: () -> Unit,
    onOpenContacts: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val context = LocalContext.current
    val photo = rememberProfilePhoto()
    var editName by rememberSaveable { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ContentColumn {
            ScreenHeader(title = stringResource(R.string.profile_title))

            // Photo and name
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(photo = photo.photo, size = 72.dp)
                    Spacer(Modifier.width(Spacing.lg))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            name.ifBlank { stringResource(R.string.name_not_set) },
                            style = MaterialTheme.typography.titleLarge,
                            color = if (name.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                        )
                        TextButton(
                            onClick = { editName = true },
                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = Spacing.sm)
                        ) { Text(stringResource(R.string.edit_name)) }
                    }
                }
                Spacer(Modifier.height(Spacing.md))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    TextButton(onClick = photo.takePhoto) {
                        Icon(painterResource(R.drawable.ic_photo_camera), null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(Spacing.sm))
                        Text(stringResource(if (photo.photo == null) R.string.take_photo else R.string.change_photo))
                    }
                    if (photo.photo != null) {
                        TextButton(onClick = photo.deletePhoto) { Text(stringResource(R.string.delete_photo)) }
                    }
                }
            }

            SectionTitle(stringResource(R.string.weekly_goal))
            GoalStepper(goal = goal, onGoalChange = onGoalChange)

            SectionTitle(stringResource(R.string.settings))
            AppCard {
                Text(stringResource(R.string.theme), style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(Spacing.sm))
                ThemeSelector(theme, onThemeChange)
                Spacer(Modifier.height(Spacing.lg))
                Text(stringResource(R.string.language), style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(Spacing.sm))
                LanguageSelector()
            }

            SectionTitle(stringResource(R.string.about_section))
            AppCard(contentPadding = PaddingValues(vertical = Spacing.xs)) {
                SettingsRow(R.drawable.ic_badge, stringResource(R.string.business_card), onOpenBusinessCard)
                RowDivider()
                SettingsRow(R.drawable.ic_work, stringResource(R.string.portfolio), onOpenPortfolio)
                RowDivider()
                SettingsRow(R.drawable.ic_mail, stringResource(R.string.contacts), onOpenContacts)
                RowDivider()
                SettingsRow(
                    R.drawable.ic_shield,
                    stringResource(R.string.privacy_policy),
                    onClick = { context.openUrl(Links.PRIVACY_POLICY) },
                    trailingIcon = R.drawable.ic_open_in_new
                )
                RowDivider()
                SettingsRow(R.drawable.ic_info, stringResource(R.string.about_app), onOpenAbout)
            }
            Spacer(Modifier.height(Spacing.xl))
        }
    }

    if (editName) {
        NameDialog(
            initial = name,
            onSave = { onNameChange(it); editName = false },
            onDismiss = { editName = false }
        )
    }
}

@Composable
private fun RowDivider() = HorizontalDivider(
    color = MaterialTheme.colorScheme.outlineVariant,
    modifier = Modifier.padding(start = 54.dp)
)

@Composable
private fun GoalStepper(goal: Int, onGoalChange: (Int) -> Unit) {
    val description = pluralStringResource(R.plurals.workouts_per_week, goal, goal)
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(
                onClick = { onGoalChange(goal - 1) },
                enabled = goal > SettingsRepository.MIN_GOAL,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(painterResource(R.drawable.ic_remove), contentDescription = stringResource(R.string.decrease_goal))
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .semantics(mergeDescendants = true) { contentDescription = description },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("$goal", style = MaterialTheme.typography.displaySmall.tabular())
                Text(
                    description.substringAfter(' '),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalIconButton(
                onClick = { onGoalChange(goal + 1) },
                enabled = goal < SettingsRepository.MAX_GOAL,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(painterResource(R.drawable.ic_add), contentDescription = stringResource(R.string.increase_goal))
            }
        }
    }
}

@Composable
private fun ThemeSelector(theme: ThemeMode, onThemeChange: (ThemeMode) -> Unit) {
    val options = listOf(
        ThemeMode.System to R.string.theme_system,
        ThemeMode.Light to R.string.theme_light,
        ThemeMode.Dark to R.string.theme_dark
    )
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, (mode, label) ->
            SegmentedButton(
                selected = theme == mode,
                onClick = { if (theme != mode) onThemeChange(mode) },
                shape = SegmentedButtonDefaults.itemShape(index, options.size, MaterialTheme.shapes.small),
                icon = {}
            ) { Text(stringResource(label), maxLines = 1) }
        }
    }
}

/** LT / EN. AppCompat stores the choice itself (autoStoreLocales). */
@Composable
private fun LanguageSelector() {
    val inPreview = LocalInspectionMode.current
    // values/ is Lithuanian and values-en/ English: any other system language falls back to LT.
    val current = if (currentLocale().language == "en") "en" else "lt"
    val options = listOf("lt" to R.string.lithuanian, "en" to R.string.english)
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, (tag, label) ->
            SegmentedButton(
                selected = current == tag,
                onClick = {
                    if (!inPreview && current != tag) {
                        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
                    }
                },
                shape = SegmentedButtonDefaults.itemShape(index, options.size, MaterialTheme.shapes.small),
                icon = {}
            ) { Text(stringResource(label)) }
        }
    }
}

@Composable
private fun NameDialog(initial: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.edit_name)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.take(SettingsRepository.MAX_NAME_LENGTH) },
                label = { Text(stringResource(R.string.your_name_label)) },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { onSave(text) })
            )
        },
        confirmButton = { TextButton(onClick = { onSave(text) }) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}

@Preview(showBackground = true, widthDp = 380, heightDp = 1000)
@Composable
private fun ProfilePreview() {
    GymTrackerTheme {
        ProfileScreen("Danielius", 3, ThemeMode.System, {}, {}, {}, {}, {}, {}, {})
    }
}

package com.example.sporto_programele.ui.profile

import androidx.core.net.toUri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import com.example.sporto_programele.AppContainer
import com.example.sporto_programele.R
import com.example.sporto_programele.data.PortfolioProject
import com.example.sporto_programele.ui.components.AppCard
import com.example.sporto_programele.ui.components.ConfirmDialog
import com.example.sporto_programele.ui.components.Links
import com.example.sporto_programele.ui.components.PrimaryButton
import com.example.sporto_programele.ui.components.SecondaryButton
import com.example.sporto_programele.ui.components.SectionTitle
import com.example.sporto_programele.ui.components.appViewModel
import com.example.sporto_programele.ui.components.openUrl
import com.example.sporto_programele.ui.theme.Spacing

class PortfolioViewModel(container: AppContainer) : ViewModel() {
    private val repo = container.portfolio
    val projects = repo.projects
    fun add(project: PortfolioProject) = repo.add(project)
    fun remove(project: PortfolioProject) = repo.remove(project)
}

private fun isWebLink(text: String, httpsOnly: Boolean): Boolean {
    val ok = if (httpsOnly) text.startsWith("https://") else text.startsWith("https://") || text.startsWith("http://")
    return ok && text.toUri().host != null
}

@Composable
fun PortfolioScreen(onBack: () -> Unit) {
    val vm = appViewModel { PortfolioViewModel(it) }
    val projects by vm.projects.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var formOpen by rememberSaveable { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<PortfolioProject?>(null) }

    SecondaryScreen(title = stringResource(R.string.portfolio), onBack = onBack) {
        Text(
            stringResource(R.string.portfolio_intro),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = Spacing.sm, bottom = Spacing.lg)
        )
        SecondaryButton(
            text = stringResource(R.string.portfolio_website),
            onClick = { context.openUrl(Links.PORTFOLIO) },
            icon = R.drawable.ic_open_in_new,
            modifier = Modifier.fillMaxWidth()
        )

        SectionTitle(stringResource(R.string.saved_projects))
        if (projects.isEmpty()) {
            Text(
                stringResource(R.string.no_projects),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            projects.forEach { project ->
                ProjectCard(
                    project = project,
                    onOpen = { context.openUrl(project.link) },
                    onDelete = { pendingDelete = project }
                )
            }
        }

        Spacer(Modifier.height(Spacing.lg))
        AnimatedVisibility(visible = !formOpen) {
            PrimaryButton(
                text = stringResource(R.string.add_project),
                onClick = { formOpen = true },
                icon = R.drawable.ic_add,
                modifier = Modifier.fillMaxWidth()
            )
        }
        AnimatedVisibility(visible = formOpen) {
            ProjectForm(
                onSave = { vm.add(it); formOpen = false },
                onCancel = { formOpen = false }
            )
        }
    }

    pendingDelete?.let { project ->
        ConfirmDialog(
            title = stringResource(R.string.delete_project_title),
            text = project.title,
            confirmLabel = stringResource(R.string.delete),
            destructive = true,
            onConfirm = { vm.remove(project); pendingDelete = null },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun ProjectCard(project: PortfolioProject, onOpen: () -> Unit, onDelete: () -> Unit) {
    AppCard {
        if (project.imageUrl.isNotEmpty()) {
            ProjectImage(project.imageUrl)
            Spacer(Modifier.height(Spacing.md))
        }
        Text(project.title, style = MaterialTheme.typography.titleMedium)
        if (project.description.isNotEmpty()) {
            Spacer(Modifier.height(Spacing.xs))
            Text(
                project.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            if (project.link.isNotEmpty()) {
                TextButton(onClick = onOpen) { Text(stringResource(R.string.open)) }
            }
            TextButton(onClick = onDelete) {
                Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

/** Image from the internet via Coil, with a retry button when loading fails. */
@Composable
private fun ProjectImage(url: String) {
    val context = LocalContext.current
    var attempt by remember(url) { mutableIntStateOf(0) }
    val request = remember(context, url, attempt) {
        ImageRequest.Builder(context)
            .data(url)
            .memoryCacheKey("${url}_attempt_$attempt")
            .build()
    }
    SubcomposeAsyncImage(
        model = request,
        contentDescription = stringResource(R.string.project_image),
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(MaterialTheme.shapes.small),
        loading = {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        },
        error = {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(stringResource(R.string.image_load_error), style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = { attempt++ }) { Text(stringResource(R.string.retry_image)) }
            }
        }
    )
}

@Composable
private fun ProjectForm(onSave: (PortfolioProject) -> Unit, onCancel: () -> Unit) {
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var link by rememberSaveable { mutableStateOf("") }
    var image by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }

    val titleError = submitted && title.isBlank()
    val descriptionError = submitted && description.isBlank()
    val linkError = link.isNotBlank() && submitted && !isWebLink(link.trim(), httpsOnly = false)
    val imageError = image.isNotBlank() && submitted && !isWebLink(image.trim(), httpsOnly = true)

    AppCard {
        Text(stringResource(R.string.add_project), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(Spacing.md))
        FormField(
            value = title, onValueChange = { title = it.take(80) },
            label = stringResource(R.string.project_name),
            error = if (titleError) stringResource(R.string.error_required) else null,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next)
        )
        FormField(
            value = description, onValueChange = { description = it.take(500) },
            label = stringResource(R.string.project_description),
            error = if (descriptionError) stringResource(R.string.error_required) else null,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            singleLine = false
        )
        FormField(
            value = link, onValueChange = { link = it.trim().take(300) },
            label = stringResource(R.string.project_link),
            error = if (linkError) stringResource(R.string.error_link) else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next)
        )
        FormField(
            value = image, onValueChange = { image = it.trim().take(300) },
            label = stringResource(R.string.project_image_link),
            error = if (imageError) stringResource(R.string.error_image_link) else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.fillMaxWidth()) {
            SecondaryButton(stringResource(R.string.cancel), onClick = onCancel, modifier = Modifier.weight(1f))
            PrimaryButton(
                text = stringResource(R.string.save),
                modifier = Modifier.weight(1f),
                onClick = {
                    submitted = true
                    val linkOk = link.isBlank() || isWebLink(link.trim(), httpsOnly = false)
                    val imageOk = image.isBlank() || isWebLink(image.trim(), httpsOnly = true)
                    if (title.isNotBlank() && description.isNotBlank() && linkOk && imageOk) {
                        onSave(PortfolioProject(title.trim(), description.trim(), link.trim(), image.trim()))
                    }
                }
            )
        }
    }
}

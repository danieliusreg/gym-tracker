package com.example.sporto_programele.ui.profile

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sporto_programele.R
import com.example.sporto_programele.ui.components.AppCard
import com.example.sporto_programele.ui.components.ContentColumn
import com.example.sporto_programele.ui.components.Links
import com.example.sporto_programele.ui.components.PrimaryButton
import com.example.sporto_programele.ui.components.SecondaryButton
import com.example.sporto_programele.ui.components.SecondaryTopBar
import com.example.sporto_programele.ui.components.SettingsRow
import com.example.sporto_programele.ui.components.openUrl
import com.example.sporto_programele.ui.theme.GymTrackerTheme
import com.example.sporto_programele.ui.theme.Spacing

/** Secondary screen frame: top bar with back arrow plus scrollable, width-limited content. */
@Composable
fun SecondaryScreen(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        SecondaryTopBar(title = title, onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            ContentColumn {
                content()
                Spacer(Modifier.height(Spacing.xl))
            }
        }
    }
}

@Composable
fun BusinessCardScreen(onBack: () -> Unit, onOpenContacts: () -> Unit) {
    val context = LocalContext.current
    SecondaryScreen(title = stringResource(R.string.my_business_card), onBack = onBack) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(Spacing.lg))
            Image(
                painter = painterResource(R.drawable.mano_nuotrauka),
                contentDescription = Links.AUTHOR_NAME,
                contentScale = ContentScale.Crop,
                alignment = Alignment.BottomCenter,
                colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }),
                modifier = Modifier
                    .size(128.dp)
                    .clip(CircleShape)
            )
            Spacer(Modifier.height(Spacing.lg))
            Text(Links.AUTHOR_NAME, style = MaterialTheme.typography.headlineSmall)
            Text(
                stringResource(R.string.multimedia_student),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(Spacing.xl))
        AppCard(contentPadding = PaddingValues(vertical = Spacing.xs)) {
            SettingsRow(
                icon = R.drawable.ic_mail,
                title = Links.EMAIL,
                subtitle = stringResource(R.string.email),
                onClick = { context.sendEmail(Links.EMAIL, "", "") },
                trailingIcon = R.drawable.ic_open_in_new
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingsRow(
                icon = R.drawable.ic_badge,
                title = "MKDf-23/2",
                subtitle = stringResource(R.string.author_university),
                onClick = null,
                trailingIcon = null
            )
        }
        Spacer(Modifier.height(Spacing.lg))
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            PrimaryButton(
                text = stringResource(R.string.contact_me),
                onClick = onOpenContacts,
                icon = R.drawable.ic_mail,
                modifier = Modifier.fillMaxWidth()
            )
            SecondaryButton(
                text = stringResource(R.string.view_cv),
                onClick = { context.openUrl(Links.CV) },
                icon = R.drawable.ic_description,
                modifier = Modifier.fillMaxWidth()
            )
            SecondaryButton(
                text = stringResource(R.string.portfolio_website),
                onClick = { context.openUrl(Links.PORTFOLIO) },
                icon = R.drawable.ic_open_in_new,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** Opens the user's email app with a pre-filled message. */
private fun android.content.Context.sendEmail(to: String, subject: String, body: String) {
    val query = if (subject.isNotEmpty() || body.isNotEmpty()) {
        "?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}"
    } else ""
    val uri = "mailto:$to$query".toUri()
    try {
        startActivity(Intent(Intent.ACTION_SENDTO, uri))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, getString(R.string.no_email_app), Toast.LENGTH_LONG).show()
    }
}

@Composable
fun ContactsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var question by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }

    val nameError = submitted && name.isBlank()
    val emailError = submitted && !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val questionError = submitted && question.isBlank()

    val subject = stringResource(R.string.email_subject)
    val nameLine = stringResource(R.string.email_name_line, name.trim())
    val emailLine = stringResource(R.string.email_sender_line, email.trim())
    val questionLine = stringResource(R.string.email_question_line)

    SecondaryScreen(title = stringResource(R.string.contact_title), onBack = onBack) {
        Text(
            stringResource(R.string.contact_intro),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = Spacing.sm, bottom = Spacing.lg)
        )
        FormField(
            value = name,
            onValueChange = { name = it.take(60) },
            label = stringResource(R.string.your_name),
            error = if (nameError) stringResource(R.string.error_required) else null,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next)
        )
        FormField(
            value = email,
            onValueChange = { email = it.take(100) },
            label = stringResource(R.string.your_email),
            error = if (emailError) stringResource(R.string.error_email) else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
        )
        FormField(
            value = question,
            onValueChange = { question = it.take(2000) },
            label = stringResource(R.string.your_question),
            error = if (questionError) stringResource(R.string.error_required) else null,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            singleLine = false
        )
        Spacer(Modifier.height(Spacing.md))
        PrimaryButton(
            text = stringResource(R.string.open_email),
            icon = R.drawable.ic_mail,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                submitted = true
                val valid = name.isNotBlank() && question.isNotBlank() &&
                    Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
                if (valid) {
                    context.sendEmail(
                        Links.EMAIL,
                        subject,
                        "$nameLine\n$emailLine\n\n$questionLine\n${question.trim()}"
                    )
                }
            }
        )
    }
}

@Composable
fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = { if (error != null) Text(error) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 4,
        keyboardOptions = keyboardOptions,
        shape = MaterialTheme.shapes.small,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val version = remember(context) {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
        } catch (_: Exception) {
            ""
        }
    }
    SecondaryScreen(title = stringResource(R.string.about_app), onBack = onBack) {
        Spacer(Modifier.height(Spacing.lg))
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall)
        Text(
            stringResource(R.string.version, version),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(Spacing.lg))
        Text(stringResource(R.string.about_description), style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(Spacing.xl))
        AppCard {
            Text(
                stringResource(R.string.author),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Spacing.xs))
            Text(Links.AUTHOR_NAME, style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.author_group), style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(R.string.author_university),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(Spacing.md))
        AppCard(contentPadding = PaddingValues(vertical = Spacing.xs)) {
            SettingsRow(
                R.drawable.ic_shield,
                stringResource(R.string.privacy_policy),
                onClick = { context.openUrl(Links.PRIVACY_POLICY) },
                trailingIcon = R.drawable.ic_open_in_new
            )
        }
        Spacer(Modifier.height(Spacing.lg))
        Text(
            stringResource(R.string.built_with),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true, widthDp = 380, heightDp = 800)
@Composable
private fun BusinessCardPreview() {
    GymTrackerTheme(darkTheme = true) { BusinessCardScreen({}, {}) }
}

@Preview(showBackground = true, widthDp = 380, heightDp = 800)
@Composable
private fun ContactsPreview() {
    GymTrackerTheme { ContactsScreen {} }
}

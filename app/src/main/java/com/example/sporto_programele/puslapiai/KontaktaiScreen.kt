package com.example.sporto_programele.puslapiai

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sporto_programele.R
import com.example.sporto_programele.ui.theme.Sporto_ProgrameleTheme

@Composable
fun KontaktaiScreen() {
    val context = LocalContext.current
    var vardas by rememberSaveable { mutableStateOf("") }
    var elPastas by rememberSaveable { mutableStateOf("") }
    var klausimas by rememberSaveable { mutableStateOf("") }
    var rodytiKlaida by rememberSaveable { mutableStateOf(false) }

    // Laiško tekstus skaitome pagal šiuo metu pasirinktą kalbą.
    val laiskoTema = stringResource(R.string.email_subject)
    val vardoEilute = stringResource(R.string.email_name_line, vardas)
    val pastoEilute = stringResource(R.string.email_sender_line, elPastas)
    val klausimoEilute = stringResource(R.string.email_question_line)
    val nerastaPastoProgrameles = stringResource(R.string.no_email_app)

    val siusti = {
        if (vardas.isNotBlank() &&
            Patterns.EMAIL_ADDRESS.matcher(elPastas.trim()).matches() &&
            klausimas.isNotBlank()
        ) {
            rodytiKlaida = false
            val zinute = "$vardoEilute\n$pastoEilute\n\n$klausimoEilute\n$klausimas"

            // nurodo gaveja kam nori siusti laiska
            // encode paruosia teksta saugiam naudojomui url
            val mailto = Uri.parse(
                "mailto:danieliusreg@gmail.com" +
                        "?subject=${Uri.encode(laiskoTema)}" +
                        "&body=${Uri.encode(zinute)}"
            )
            // bando atidaryti elpasta (intent)
            try {
                context.startActivity(Intent(Intent.ACTION_SENDTO, mailto))
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(context, nerastaPastoProgrameles,
                    Toast.LENGTH_LONG).show()
            }
        } else {
            rodytiKlaida = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val horizontalus = maxWidth > maxHeight

        if (horizontalus) {
            // Horizontaliai: kaireje paaiskinimas, desineje forma
            Row(
                modifier = Modifier.fillMaxSize().padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) { KontaktaiAntraste() }
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    KontaktaiForma(
                        vardas, { vardas = it },
                        elPastas, { elPastas = it },
                        klausimas, { klausimas = it },
                        rodytiKlaida, siusti
                    )
                }
            }
        } else {
            // Vertikaliai: antraste ir forma viena po kitos
            Column(
                modifier = Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                KontaktaiAntraste()
                KontaktaiForma(
                    vardas, { vardas = it },
                    elPastas, { elPastas = it },
                    klausimas, { klausimas = it },
                    rodytiKlaida, siusti
                )
            }
        }
    }
}

@Composable
private fun KontaktaiAntraste() {
    Text(stringResource(R.string.contact_me), fontSize = 24.sp,
        fontWeight = FontWeight.Bold)
    Text(stringResource(R.string.contact_intro),
        modifier = Modifier.padding(top = 10.dp))
}

@Composable
private fun KontaktaiForma(
    vardas: String,
    onVardasChange: (String) -> Unit,
    elPastas: String,
    onElPastasChange: (String) -> Unit,
    klausimas: String,
    onKlausimasChange: (String) -> Unit,
    rodytiKlaida: Boolean,
    siusti: () -> Unit
) {
    OutlinedTextField(
        value = vardas, onValueChange = onVardasChange,
        label = { Text(stringResource(R.string.your_name)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(top = 15.dp)
    )
    OutlinedTextField(
        value = elPastas, onValueChange = onElPastasChange,
        label = { Text(stringResource(R.string.your_email)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
    )
    OutlinedTextField(
        value = klausimas, onValueChange = onKlausimasChange,
        label = { Text(stringResource(R.string.your_question)) },
        minLines = 3,
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
    )
    Button(onClick = siusti, modifier = Modifier.fillMaxWidth().padding(top = 20.dp)) {
        Text(stringResource(R.string.open_email))
    }
    if (rodytiKlaida) {
        Text(stringResource(R.string.invalid_contact), color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(top = 10.dp))
    }
}

@Preview(name = "Vertikaliai", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
fun KontaktaiScreenPreview() {
    Sporto_ProgrameleTheme { KontaktaiScreen() }
}

@Preview(name = "Horizontaliai", showBackground = true, widthDp = 760, heightDp = 360)
@Composable
fun KontaktaiScreenHorizontalPreview() {
    Sporto_ProgrameleTheme { KontaktaiScreen() }
}

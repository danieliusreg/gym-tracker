
package com.example.sporto_programele.puslapiai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.sporto_programele.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sporto_programele.modeliai.Exercise
import com.example.sporto_programele.ui.theme.Sporto_ProgrameleTheme

fun skaiciuotiApimti(
    svoris: Int,
    pakartojimai: Int,
    serijos: Int
): Int {
    return svoris * pakartojimai * serijos
}

@Composable
fun WorkoutScreen(
    modifier: Modifier = Modifier,
    baigtiTreniruote: (List<Exercise>) -> Unit
) {
    var pratimas by remember { mutableStateOf("") }
    var svoris by remember { mutableStateOf("") }
    var pakartojimai by remember { mutableStateOf("") }
    var serijos by remember { mutableStateOf("") }
    var apimtisRodoma by remember { mutableStateOf<Int?>(null) }
    var rodytiKlaida by remember { mutableStateOf(false) }

    // Rodomas tekstas kiekvieną kartą parenkamas pagal pasirinktą kalbą
    val rezultatas = when {
        rodytiKlaida -> stringResource(R.string.invalid_exercise)
        apimtisRodoma != null -> stringResource(R.string.exercise_volume, apimtisRodoma!!)
        else -> ""
    }

    val pratimai = remember {
        mutableStateListOf<Exercise>()
    }

    // Pratimo pridėjimo funkcija
    val pridetiPratima = {
        val svorisSkaicius = svoris.toIntOrNull()
        val pakartojimaiSkaicius = pakartojimai.toIntOrNull()
        val serijosSkaicius = serijos.toIntOrNull()

        if (
            pratimas.isNotBlank() &&
            svorisSkaicius != null && svorisSkaicius > 0 &&
            pakartojimaiSkaicius != null && pakartojimaiSkaicius > 0 &&
            serijosSkaicius != null && serijosSkaicius > 0
        ) {
            val apimtis = skaiciuotiApimti(
                svorisSkaicius,
                pakartojimaiSkaicius,
                serijosSkaicius
            )

            val naujasPratimas = Exercise(
                pavadinimas = pratimas,
                svoris = svorisSkaicius,
                pakartojimai = pakartojimaiSkaicius,
                serijos = serijosSkaicius,
                apimtis = apimtis
            )

            pratimai.add(naujasPratimas)

            pratimas = ""
            svoris = ""
            pakartojimai = ""
            serijos = ""

            apimtisRodoma = apimtis
            rodytiKlaida = false
        } else {
            apimtisRodoma = null
            rodytiKlaida = true
        }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val horizontalus = maxWidth > maxHeight

        if (horizontalus) {
            // Telefonas pasuktas horizontaliai
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    PratimoIvedimas(
                        pratimas = pratimas,
                        onPratimasChange = { pratimas = it },
                        svoris = svoris,
                        onSvorisChange = { svoris = it },
                        pakartojimai = pakartojimai,
                        onPakartojimaiChange = { pakartojimai = it },
                        serijos = serijos,
                        onSerijosChange = { serijos = it },
                        rezultatas = rezultatas,
                        pridetiPratima = pridetiPratima
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    PratimuSarasas(
                        pratimai = pratimai,
                        baigtiTreniruote = {
                            baigtiTreniruote(pratimai.toList())
                        }
                    )
                }
            }
        } else {
            // Telefonas laikomas vertikaliai
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                PratimoIvedimas(
                    pratimas = pratimas,
                    onPratimasChange = { pratimas = it },
                    svoris = svoris,
                    onSvorisChange = { svoris = it },
                    pakartojimai = pakartojimai,
                    onPakartojimaiChange = { pakartojimai = it },
                    serijos = serijos,
                    onSerijosChange = { serijos = it },
                    rezultatas = rezultatas,
                    pridetiPratima = pridetiPratima
                )

                Spacer(modifier = Modifier.height(20.dp))

                PratimuSarasas(
                    pratimai = pratimai,
                    baigtiTreniruote = {
                        baigtiTreniruote(pratimai.toList())
                    }
                )
            }
        }
    }
}

@Composable
fun PratimoIvedimas(
    pratimas: String,
    onPratimasChange: (String) -> Unit,
    svoris: String,
    onSvorisChange: (String) -> Unit,
    pakartojimai: String,
    onPakartojimaiChange: (String) -> Unit,
    serijos: String,
    onSerijosChange: (String) -> Unit,
    rezultatas: String,
    pridetiPratima: () -> Unit
) {
    Column {
        Text(
            text = stringResource(R.string.workout),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = stringResource(R.string.add_completed_exercise),
            modifier = Modifier.padding(top = 10.dp)
        )

        OutlinedTextField(
            value = pratimas,
            onValueChange = onPratimasChange,
            label = { Text(stringResource(R.string.exercise_name)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp)
        )

        OutlinedTextField(
            value = svoris,
            onValueChange = onSvorisChange,
            label = { Text(stringResource(R.string.weight_kg)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
        )

        OutlinedTextField(
            value = pakartojimai,
            onValueChange = onPakartojimaiChange,
            label = { Text(stringResource(R.string.repetitions)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
        )

        OutlinedTextField(
            value = serijos,
            onValueChange = onSerijosChange,
            label = { Text(stringResource(R.string.sets)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
        )

        Button(
            onClick = pridetiPratima,
            modifier = Modifier.padding(top = 20.dp)
        ) {
            Text(stringResource(R.string.add_exercise))
        }

        Text(
            text = rezultatas,
            modifier = Modifier.padding(top = 15.dp)
        )
    }
}

@Composable
fun PratimuSarasas(
    pratimai: MutableList<Exercise>,
    baigtiTreniruote: () -> Unit
) {
    Column {
        Text(
            text = stringResource(R.string.added_exercises),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 10.dp)
        )

        for (item in pratimai) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(15.dp)
                ) {
                    Text(
                        text = item.pavadinimas,
                        fontWeight = FontWeight.Bold
                    )

                    Checkbox(
                        checked = item.atliktas,
                        onCheckedChange = { pazymetas ->
                            val indeksas = pratimai.indexOf(item)

                            if (indeksas >= 0) {
                                pratimai[indeksas] = item.copy(
                                    atliktas = pazymetas
                                )
                            }
                        }
                    )

                    Text(
                        text = "${item.svoris} kg × " +
                                "${item.pakartojimai} × ${item.serijos}"
                    )

                    Text(
                        text = stringResource(R.string.exercise_volume, item.apimtis)
                    )
                }
            }
        }

        Button(
            onClick = baigtiTreniruote,
            enabled = pratimai.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp)
        ) {
            Text(stringResource(R.string.finish_workout))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WorkoutScreenPreview() {
    Sporto_ProgrameleTheme {
        WorkoutScreen(
            baigtiTreniruote = {}
        )
    }
}

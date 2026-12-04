
package com.example.sporto_programele.puslapiai

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sporto_programele.R
import com.example.sporto_programele.modeliai.Workout
import com.example.sporto_programele.ui.theme.Sporto_ProgrameleTheme

@Composable
fun ProgressScreen(
    modifier: Modifier = Modifier,
    atliktosTreniruotes: Int,
    savaitesTikslas: Int,
    treniruotes: List<Workout>
) {
    val progresas =
        (atliktosTreniruotes.toFloat() / savaitesTikslas)
            .coerceIn(0f, 1f)

    val procentai = (progresas * 100).toInt()

    var atidarytaTreniruote by remember {
        mutableStateOf<Int?>(null)
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val horizontalus = maxWidth > maxHeight

        if (horizontalus) {
            // Horizontalus telefono režimas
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
                    ProgresoInformacija(
                        atliktosTreniruotes = atliktosTreniruotes,
                        savaitesTikslas = savaitesTikslas,
                        progresas = progresas,
                        procentai = procentai
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    TreniruociuIstorija(
                        treniruotes = treniruotes,
                        atidarytaTreniruote = atidarytaTreniruote,
                        onTreniruoteClick = { numeris ->
                            atidarytaTreniruote =
                                if (atidarytaTreniruote == numeris) {
                                    null
                                } else {
                                    numeris
                                }
                        }
                    )
                }
            }
        } else {
            // Vertikalus telefono režimas
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                item {
                    ProgresoInformacija(
                        atliktosTreniruotes = atliktosTreniruotes,
                        savaitesTikslas = savaitesTikslas,
                        progresas = progresas,
                        procentai = procentai
                    )

                    Text(
                        text = stringResource(R.string.workout_history),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 25.dp)
                    )
                }

                items(treniruotes) { treniruote ->
                    TreniruotesIstorijosKortele(
                        treniruote = treniruote,
                        atidaryta = atidarytaTreniruote == treniruote.numeris,
                        onClick = {
                            atidarytaTreniruote =
                                if (atidarytaTreniruote == treniruote.numeris) {
                                    null
                                } else {
                                    treniruote.numeris
                                }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ProgresoInformacija(
    atliktosTreniruotes: Int,
    savaitesTikslas: Int,
    progresas: Float,
    procentai: Int
) {
    Column {
        Text(
            text = stringResource(R.string.my_progress),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp)
        ) {
            Column(
                modifier = Modifier.padding(15.dp)
            ) {
                Text(
                    text = stringResource(R.string.weekly_progress),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = stringResource(R.string.done_of_goal, atliktosTreniruotes, savaitesTikslas),
                    modifier = Modifier.padding(top = 10.dp)
                )

                LinearProgressIndicator(
                    progress = { progresas },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 15.dp)
                )

                Text(
                    text = "$procentai%",
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 15.dp)
        ) {
            Column(
                modifier = Modifier.padding(15.dp)
            ) {
                Text(
                    text = stringResource(R.string.statistics),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = stringResource(R.string.completed_workouts, atliktosTreniruotes),
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
        }
    }
}

@Composable
fun TreniruociuIstorija(
    treniruotes: List<Workout>,
    atidarytaTreniruote: Int?,
    onTreniruoteClick: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = stringResource(R.string.workout_history),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        items(treniruotes) { treniruote ->
            TreniruotesIstorijosKortele(
                treniruote = treniruote,
                atidaryta = atidarytaTreniruote == treniruote.numeris,
                onClick = {
                    onTreniruoteClick(treniruote.numeris)
                }
            )
        }
    }
}

@Composable
fun TreniruotesIstorijosKortele(
    treniruote: Workout,
    atidaryta: Boolean,
    onClick: () -> Unit
) {
    val bendraApimtis = treniruote.pratimai.sumOf {
        it.apimtis
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(15.dp)
        ) {
            Text(
                text = stringResource(R.string.workout_number, treniruote.numeris),
                fontWeight = FontWeight.Bold
            )

            Text(
                text = stringResource(R.string.exercises_count, treniruote.pratimai.size),
                modifier = Modifier.padding(top = 5.dp)
            )

            Text(
                text = stringResource(R.string.total_volume, bendraApimtis),
                modifier = Modifier.padding(top = 5.dp)
            )

            AnimatedVisibility(
                visible = atidaryta
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.exercises),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 15.dp)
                    )

                    for (pratimas in treniruote.pratimai) {
                        Text(
                            text = pratimas.pavadinimas,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 10.dp)
                        )

                        Text(
                            text = "${pratimas.svoris} kg × " +
                                    "${pratimas.pakartojimai} × " +
                                    "${pratimas.serijos}"
                        )

                        Text(
                            text = stringResource(R.string.total_volume, pratimas.apimtis)
                        )

                        if (pratimas.atliktas) {
                            Text(stringResource(R.string.completed))
                        } else {
                            Text(stringResource(R.string.not_completed))
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProgressScreenPreview() {
    Sporto_ProgrameleTheme {
        ProgressScreen(
            atliktosTreniruotes = 2,
            savaitesTikslas = 5,
            treniruotes = emptyList()
        )
    }
}

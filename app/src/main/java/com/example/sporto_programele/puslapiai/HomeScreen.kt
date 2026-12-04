
package com.example.sporto_programele.puslapiai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.sporto_programele.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sporto_programele.ui.theme.Sporto_ProgrameleTheme

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    atliktosTreniruotes: Int,
    savaitesTikslas: Int,
    pradetiTreniruote: () -> Unit,
    atidarytiProgresa: () -> Unit,
    atidarytiProfili: () -> Unit
) {
    val progresas =
        (atliktosTreniruotes.toFloat() / savaitesTikslas)
            .coerceIn(0f, 1f)

    val procentai = (progresas * 100).toInt()

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val horizontalus = maxWidth > maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(if (horizontalus) 10.dp else 20.dp)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.hello),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                TextButton(
                    onClick = atidarytiProfili
                ) {
                    Text(stringResource(R.string.profile))
                }
            }

            if (horizontalus) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    Box(
                        modifier = Modifier.weight(1f)
                    ) {
                        TreniruotesKortele(
                            pradetiTreniruote = pradetiTreniruote
                        )
                    }

                    Box(
                        modifier = Modifier.weight(1f)
                    ) {
                        ProgresoKortele(
                            atliktosTreniruotes = atliktosTreniruotes,
                            savaitesTikslas = savaitesTikslas,
                            progresas = progresas,
                            procentai = procentai,
                            atidarytiProgresa = atidarytiProgresa
                        )
                    }
                }

            } else {

                TreniruotesKortele(
                    pradetiTreniruote = pradetiTreniruote
                )

                Spacer(modifier = Modifier.height(25.dp))

                ProgresoKortele(
                    atliktosTreniruotes = atliktosTreniruotes,
                    savaitesTikslas = savaitesTikslas,
                    progresas = progresas,
                    procentai = procentai,
                    atidarytiProgresa = atidarytiProgresa
                )
            }
        }
    }
}

@Composable
fun TreniruotesKortele(
    pradetiTreniruote: () -> Unit
) {
    Column {
        Text(
            text = stringResource(R.string.workout),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(stringResource(R.string.ready_to_workout))

                Button(
                    onClick = pradetiTreniruote,
                    modifier = Modifier.padding(top = 15.dp)
                ) {
                    Text(stringResource(R.string.start_new_workout))
                }
            }
        }
    }
}

@Composable
fun ProgresoKortele(
    atliktosTreniruotes: Int,
    savaitesTikslas: Int,
    progresas: Float,
    procentai: Int,
    atidarytiProgresa: () -> Unit
) {
    Column {
        Text(
            text = stringResource(R.string.weekly_progress),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.done_of_goal, atliktosTreniruotes, savaitesTikslas),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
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

                Button(
                    onClick = atidarytiProgresa,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 15.dp)
                ) {
                    Text(stringResource(R.string.view_progress))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    Sporto_ProgrameleTheme {
        HomeScreen(
            atliktosTreniruotes = 2,
            savaitesTikslas = 5,
            pradetiTreniruote = {},
            atidarytiProgresa = {},
            atidarytiProfili = {}
        )
    }
}

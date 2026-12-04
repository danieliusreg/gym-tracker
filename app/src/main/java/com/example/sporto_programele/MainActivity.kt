package com.example.sporto_programele

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.sporto_programele.puslapiai.HomeScreen
import com.example.sporto_programele.puslapiai.WorkoutScreen
import com.example.sporto_programele.ui.theme.Sporto_ProgrameleTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.IconButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.unit.sp
import com.example.sporto_programele.modeliai.Workout
import com.example.sporto_programele.puslapiai.ProfileScreen
import com.example.sporto_programele.puslapiai.ProgressScreen
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.sporto_programele.puslapiai.VizitineScreen
import com.example.sporto_programele.puslapiai.KontaktaiScreen
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.LocalUriHandler

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            Sporto_ProgrameleTheme {
                SportoProgrameleApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SportoProgrameleApp() {

    val navController = rememberNavController()

    // Privatumo politikos nuorodos atidarymas
    val uriHandler = LocalUriHandler.current

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val dabartinisEkranas = navBackStackEntry?.destination?.route

    val treniruotes = remember {
        mutableStateListOf<Workout>()
    }

    var atliktosTreniruotes by remember {
        mutableStateOf(0)
    }

    var savaitesTikslas by remember {
        mutableStateOf(5)
    }

    var menuAtidarytas by remember {
        mutableStateOf(false)
    }

    var autoriusAtidarytas by remember {
        mutableStateOf(false)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Gym Tracker",
                        fontWeight = FontWeight.Bold
                    )
                },

                navigationIcon = {

                    if (dabartinisEkranas != "home") {

                        IconButton(
                            onClick = {
                                navController.popBackStack()
                            }
                        ) {
                            Text(
                                text = "←",
                                fontSize = 24.sp
                            )
                        }
                    }
                },

                actions = {
                    IconButton(
                        onClick = {
                            menuAtidarytas = true
                        }
                    ) {
                        Text("⋮")
                    }

                    DropdownMenu(
                        expanded = menuAtidarytas,
                        onDismissRequest = {
                            menuAtidarytas = false
                        }
                    ) {

                        DropdownMenuItem(
                            text = {
                                Text(stringResource(R.string.author))
                            },
                            onClick = {
                                menuAtidarytas = false
                                autoriusAtidarytas = true
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text(stringResource(R.string.business_card))
                            },
                            onClick = {
                                menuAtidarytas = false
                                navController.navigate("vizitine")
                            }
                        )

                        // Privatumo politika
                        DropdownMenuItem(
                            text = {
                                Text("Privatumo politika / Privacy Policy")
                            },
                            onClick = {
                                menuAtidarytas = false
                                uriHandler.openUri(
                                    "https://danieliusreg.github.io/gymtracker-privacy/"
                                )
                            }
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF2196F3)
                )
            )
        }

    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {

            composable("home") {
                HomeScreen(
                    atliktosTreniruotes = atliktosTreniruotes,
                    savaitesTikslas = savaitesTikslas,
                    pradetiTreniruote = {
                        navController.navigate("workout")
                    },
                    atidarytiProgresa = {
                        navController.navigate("progress")
                    },
                    atidarytiProfili = {
                        navController.navigate("profile")
                    }
                )
            }

            composable("workout") {
                WorkoutScreen(
                    baigtiTreniruote = { pratimai ->

                        val naujaTreniruote = Workout(
                            numeris = treniruotes.size + 1,
                            pratimai = pratimai
                        )

                        treniruotes.add(naujaTreniruote)

                        atliktosTreniruotes++

                        navController.popBackStack()
                    }
                )
            }

            composable("progress") {
                ProgressScreen(
                    atliktosTreniruotes = atliktosTreniruotes,
                    savaitesTikslas = savaitesTikslas,
                    treniruotes = treniruotes
                )
            }

            composable("profile") {
                ProfileScreen(
                    savaitesTikslas = savaitesTikslas,
                    pakeistiTiksla = { naujasTikslas ->
                        savaitesTikslas = naujasTikslas
                    }
                )
            }

            composable("vizitine") {
                VizitineScreen(
                    atidarytiKontaktus = {
                        navController.navigate("kontaktai")
                    }
                )
            }

            composable("kontaktai") {
                KontaktaiScreen()
            }
        }
    }

    if (autoriusAtidarytas) {

        AlertDialog(
            onDismissRequest = {
                autoriusAtidarytas = false
            },

            title = {
                Text(stringResource(R.string.author))
            },

            text = {
                Text(
                    "Danielius Regesas\n" +
                            stringResource(R.string.author_group)
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        autoriusAtidarytas = false
                    }
                ) {
                    Text(stringResource(R.string.ok))
                }
            }
        )
    }
}
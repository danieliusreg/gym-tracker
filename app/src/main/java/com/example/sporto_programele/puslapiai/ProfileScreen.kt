package com.example.sporto_programele.puslapiai

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import java.io.File
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import android.net.Uri
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import com.example.sporto_programele.R
import com.example.sporto_programele.ui.theme.Sporto_ProgrameleTheme
import org.json.JSONArray
import org.json.JSONObject

// Vienas portfolio projektas
private data class Projektas(
    val pavadinimas: String,
    val aprasymas: String,
    val nuoroda: String,
    val paveikslelioNuoroda: String = ""
)

// Nuskaitome projektus is telefono atminties
private fun nuskaitytiProjektus(prefs: SharedPreferences?): List<Projektas> {
    if (prefs == null) return emptyList()
    val tekstas = prefs.getString("portfolio_json", null)

    if (tekstas != null) {
        return try {
            val masyvas = JSONArray(tekstas)
            buildList {
                for (i in 0 until masyvas.length()) {
                    val objektas = masyvas.getJSONObject(i)
                    add(Projektas(
                        pavadinimas = objektas.optString("pavadinimas"),
                        aprasymas = objektas.optString("aprasymas"),
                        nuoroda = objektas.optString("nuoroda"),
                        paveikslelioNuoroda = objektas.optString("paveikslelioNuoroda")
                    ))
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    return emptyList()
}

// Issaugome visus projektus kaip JSON teksta
private fun issaugotiProjektus(prefs: SharedPreferences?, projektai: List<Projektas>) {
    if (prefs == null) return
    val masyvas = JSONArray()
    for (projektas in projektai) {
        masyvas.put(JSONObject().apply {
            put("pavadinimas", projektas.pavadinimas)
            put("aprasymas", projektas.aprasymas)
            put("nuoroda", projektas.nuoroda)
            put("paveikslelioNuoroda", projektas.paveikslelioNuoroda)
        })
    }
    prefs.edit().putString("portfolio_json", masyvas.toString()).apply()
}

// Nuskaitome profilio nuotrauka is programeles atminties.
private fun nuskaitytiNuotrauka(failas: File): ImageBitmap? {
    if (!failas.exists()) return null
    return try {
        BitmapFactory.decodeFile(failas.absolutePath)?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    savaitesTikslas: Int,
    pakeistiTiksla: (Int) -> Unit
) {
    val context = LocalContext.current
    val perziura = LocalInspectionMode.current

    // Kalba besikeiciantys tekstai gaunami Composable viduje.
    val fotoIssaugojimoKlaida = stringResource(R.string.photo_save_error)
    val kamerosKlaida = stringResource(R.string.camera_unavailable)
    val fotoTrynimoKlaida = stringResource(R.string.photo_delete_error)

    // nurodo nuotrauka issaugoma vidineje telefono atmintyje (lieka isjungus programele).
    val nuotraukosFailas = remember(context) {
        File(context.filesDir, "profilio_nuotrauka.jpg")
    }
    var nuotraukosVersija by remember { mutableIntStateOf(0) }
    val nuotrauka = remember(nuotraukosFailas, nuotraukosVersija, perziura) {
        if (perziura) null else nuskaitytiNuotrauka(nuotraukosFailas)
    }

    // TakePicturePreview atidaro telefono kameros programele naudojant Intent
    // Ji grazina nedidele nuotrauka, kurios uztenka profilio ikonai
    val kamera = if (perziura) null else {
        //paruose nuotrauka
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
            if (bitmap != null) {
                val issaugota = try {
                    context.openFileOutput("profilio_nuotrauka.jpg", Context.MODE_PRIVATE)
                        .use { srautas -> bitmap.compress(Bitmap.CompressFormat.JPEG, 90, srautas) }
                } catch (_: Exception) {
                    false
                }
                if (issaugota) {
                    nuotraukosVersija++
                } else {
                    Toast.makeText(context, fotoIssaugojimoKlaida,
                        Toast.LENGTH_LONG).show()
                }
            }
        }
    }
    val fotografuoti: () -> Unit = {
        try {
            kamera?.launch(null)
        } catch (_: Exception) {
            Toast.makeText(context, kamerosKlaida,
                Toast.LENGTH_LONG).show()
        }
    }
    val trintiNuotrauka: () -> Unit = {
        if (nuotraukosFailas.delete()) {
            nuotraukosVersija++
        } else {
            Toast.makeText(context, fotoTrynimoKlaida,
                Toast.LENGTH_LONG).show()
        }
    }

    //saugyklos pavadinimas
    val prefs = remember(context, perziura) {
        if (perziura) null
        else context.getSharedPreferences("gym_tracker_prefs", Context.MODE_PRIVATE)
    }

    var pavadinimas by rememberSaveable { mutableStateOf("") }
    var aprasymas by rememberSaveable { mutableStateOf("") }
    var nuoroda by rememberSaveable { mutableStateOf("") }
    var paveikslelioNuoroda by rememberSaveable { mutableStateOf("") }
    var rodytiKlaida by rememberSaveable { mutableStateOf(false) }

    val projektai = remember(prefs) {
        mutableStateListOf<Projektas>().apply {
            addAll(nuskaitytiProjektus(prefs))
        }
    }

    // Paspaudus "Prideti projekta"
    val pridetiProjekta = {
        val vardas = pavadinimas.trim()
        val tekstas = aprasymas.trim()
        val linkas = nuoroda.trim()
        val paveikslelioLinkas = paveikslelioNuoroda.trim()
        val tinkamaNuoroda = linkas.isEmpty() ||
                ((linkas.startsWith("https://") || linkas.startsWith("http://")) &&
                        Uri.parse(linkas).host != null)

        val tinkamasPaveikslelioLinkas = paveikslelioLinkas.isEmpty() ||
                (paveikslelioLinkas.startsWith("https://") &&
                        Uri.parse(paveikslelioLinkas).host != null)

        if (vardas.isNotEmpty() && tekstas.isNotEmpty() &&
            tinkamaNuoroda && tinkamasPaveikslelioLinkas) {
            projektai.add(Projektas(vardas, tekstas, linkas, paveikslelioLinkas))
            issaugotiProjektus(prefs, projektai)
            pavadinimas = ""
            aprasymas = ""
            nuoroda = ""
            paveikslelioNuoroda = ""
            rodytiKlaida = false
        } else {
            rodytiKlaida = true
        }
    }

    val trintiProjekta: (Projektas) -> Unit = { projektas ->
        projektai.remove(projektas)
        issaugotiProjektus(prefs, projektai)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val horizontalus = maxWidth > maxHeight

        if (horizontalus) {
            // Horizontaliai: kaireje tikslas ir kalba, desineje portfolio
            Row(
                modifier = Modifier.fillMaxSize().padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(stringResource(R.string.profile), fontSize = 24.sp,
                        fontWeight = FontWeight.Bold)
                    ProfilioNuotraukosKortele(nuotrauka, fotografuoti, trintiNuotrauka)
                    KalbosKortele()
                    SavaitesTikslasKortele(savaitesTikslas, pakeistiTiksla)
                }
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    PortfolioKortele(
                        pavadinimas, { pavadinimas = it },
                        aprasymas, { aprasymas = it },
                        nuoroda, { nuoroda = it },
                        paveikslelioNuoroda, { paveikslelioNuoroda = it },
                        rodytiKlaida, projektai, pridetiProjekta, trintiProjekta
                    )
                }
            }
        } else {
            // Vertikaliai: visi elementai vienas po kito
            Column(
                modifier = Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(stringResource(R.string.profile), fontSize = 24.sp,
                    fontWeight = FontWeight.Bold)
                ProfilioNuotraukosKortele(nuotrauka, fotografuoti, trintiNuotrauka)
                KalbosKortele()
                SavaitesTikslasKortele(savaitesTikslas, pakeistiTiksla)
                PortfolioKortele(
                    pavadinimas, { pavadinimas = it },
                    aprasymas, { aprasymas = it },
                    nuoroda, { nuoroda = it },
                    paveikslelioNuoroda, { paveikslelioNuoroda = it },
                    rodytiKlaida, projektai, pridetiProjekta, trintiProjekta
                )
            }
        }
    }
}

// Profilyje rodome nuotrauka arba zmogaus piktograma.
@Composable
private fun ProfilioNuotraukosKortele(
    nuotrauka: ImageBitmap?,
    fotografuoti: () -> Unit,
    trintiNuotrauka: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().padding(top = 15.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(stringResource(R.string.profile_photo), fontSize = 18.sp,
                fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier.size(130.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (nuotrauka != null) {
                    Image(
                        bitmap = nuotrauka,
                        contentDescription = stringResource(R.string.profile_photo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text("👤", fontSize = 60.sp)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(onClick = fotografuoti) {
                Text(stringResource(R.string.take_photo))
            }
            if (nuotrauka != null) {
                TextButton(onClick = trintiNuotrauka) {
                    Text(stringResource(R.string.delete_photo))
                }
            }
        }
    }
}

// Kortele su jau turetu savaites tikslo Slider
@Composable
private fun SavaitesTikslasKortele(
    savaitesTikslas: Int,
    pakeistiTiksla: (Int) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().padding(top = 15.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(R.string.weekly_workout_goal), fontSize = 18.sp,
                fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.workouts_per_week, savaitesTikslas),
                modifier = Modifier.padding(top = 10.dp))
            Slider(
                value = savaitesTikslas.toFloat(),
                onValueChange = { pakeistiTiksla(it.toInt()) },
                valueRange = 1f..7f,
                steps = 5,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
            )
        }
    }
}

// Kortele su portfolio pridejimu, issaugojimu ir trynimu
@Composable
private fun PortfolioKortele(
    pavadinimas: String,
    onPavadinimasChange: (String) -> Unit,
    aprasymas: String,
    onAprasymasChange: (String) -> Unit,
    nuoroda: String,
    onNuorodaChange: (String) -> Unit,
    paveikslelioNuoroda: String,
    onPaveikslelioNuorodaChange: (String) -> Unit,
    rodytiKlaida: Boolean,
    projektai: List<Projektas>,
    pridetiProjekta: () -> Unit,
    trintiProjekta: (Projektas) -> Unit
) {
    val context = LocalContext.current
    Card(modifier = Modifier.fillMaxWidth().padding(top = 15.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(R.string.my_portfolio), fontSize = 18.sp,
                fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = pavadinimas, onValueChange = onPavadinimasChange,
                label = { Text(stringResource(R.string.project_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
            )
            OutlinedTextField(
                value = aprasymas, onValueChange = onAprasymasChange,
                label = { Text(stringResource(R.string.project_description)) },
                minLines = 2,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
            )
            OutlinedTextField(
                value = nuoroda, onValueChange = onNuorodaChange,
                label = { Text(stringResource(R.string.project_link)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
            )

            OutlinedTextField(
                value = paveikslelioNuoroda,
                onValueChange = onPaveikslelioNuorodaChange,
                label = { Text(stringResource(R.string.project_image_link)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
            )

            Button(
                onClick = pridetiProjekta,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
            ) {
                Text(stringResource(R.string.add_project))
            }

            if (rodytiKlaida) {
                Text(stringResource(R.string.project_error), color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 10.dp))
            }

            Text(stringResource(R.string.saved_projects), fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 20.dp))
            if (projektai.isEmpty()) {
                Text(stringResource(R.string.no_projects),
                    modifier = Modifier.padding(top = 10.dp))
            }
            for (projektas in projektai) {
                Card(modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(projektas.pavadinimas, fontWeight = FontWeight.Bold)
                        if (projektas.aprasymas.isNotEmpty()) {
                            Text(projektas.aprasymas, modifier = Modifier.padding(top = 5.dp))
                        }
                        if (projektas.paveikslelioNuoroda.isNotEmpty()) {
                            PortfolioPaveikslelis(projektas.paveikslelioNuoroda)
                        }
                        Row {
                            if (projektas.nuoroda.isNotEmpty()) {
                                TextButton(onClick = {
                                    context.startActivity(Intent(
                                        Intent.ACTION_VIEW, Uri.parse(projektas.nuoroda)
                                    ))
                                }) { Text(stringResource(R.string.open)) }
                            }
                            TextButton(onClick = { trintiProjekta(projektas) }) {
                                Text(stringResource(R.string.delete))
                            }
                        }
                    }
                }
            }
        }
    }
}

// Coil internetu ikelia portfelio paveiksleli.
// Jeigu nepavyksta, rodoma klaida ir galima bandyti dar karta.
@Composable
private fun PortfolioPaveikslelis(paveikslelioNuoroda: String) {
    val context = LocalContext.current
    var bandymas by remember(paveikslelioNuoroda) { mutableIntStateOf(0) }

    // Keičiant 'bandymas' sukuriama nauja uzklausa, kad pavyktu bandyti dar karta.
    val uzklausa = remember(context, paveikslelioNuoroda, bandymas) {
        ImageRequest.Builder(context)
            //koki norim ikelti
            .data(paveikslelioNuoroda)
            //nustato rakta kuris sudarytas is paveikslelio ir bandymo
            .memoryCacheKey("${paveikslelioNuoroda}_bandymas_$bandymas")
            .build()
    }

    //coil
    SubcomposeAsyncImage(
        model = uzklausa,
        contentDescription = stringResource(R.string.project_image),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxWidth().height(170.dp).padding(top = 10.dp),
        loading = {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        },
        error = {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(stringResource(R.string.image_load_error))
                TextButton(onClick = { bandymas++ }) {
                    Text(stringResource(R.string.retry_image))
                }
            }
        }
    )
}

// Kalbos keitimas; AppCompat pats issaugo pasirinkta kalba
@Composable
private fun KalbosKortele() {
    val perziura = LocalInspectionMode.current
    Card(modifier = Modifier.fillMaxWidth().padding(top = 15.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(R.string.language), fontSize = 18.sp,
                fontWeight = FontWeight.Bold)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 10.dp)
            ) {
                OutlinedButton(onClick = {
                    if (!perziura) AppCompatDelegate.setApplicationLocales(
                        LocaleListCompat.forLanguageTags("lt")
                    )
                }) { Text(stringResource(R.string.lithuanian)) }
                OutlinedButton(onClick = {
                    if (!perziura) AppCompatDelegate.setApplicationLocales(
                        LocaleListCompat.forLanguageTags("en")
                    )
                }) { Text(stringResource(R.string.english)) }
            }
        }
    }
}

@Preview(name = "Vertikaliai", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
fun ProfileScreenPreview() {
    Sporto_ProgrameleTheme {
        ProfileScreen(savaitesTikslas = 5, pakeistiTiksla = {})
    }
}

@Preview(name = "Horizontaliai", showBackground = true, widthDp = 760, heightDp = 660)
@Composable
fun ProfileScreenHorizontalPreview() {
    Sporto_ProgrameleTheme {
        ProfileScreen(savaitesTikslas = 5, pakeistiTiksla = {})
    }
}

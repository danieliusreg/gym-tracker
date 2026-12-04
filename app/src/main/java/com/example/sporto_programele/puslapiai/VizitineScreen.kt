package com.example.sporto_programele.puslapiai

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sporto_programele.R
import com.example.sporto_programele.ui.theme.Sporto_ProgrameleTheme

@Composable
fun VizitineScreen(atidarytiKontaktus: () -> Unit = {}) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val horizontalus = maxWidth > maxHeight

        if (horizontalus) {
            // Horizontaliai: kaireje nuotrauka, desineje kontaktai ir mygtukai
            Row(
                modifier = Modifier.fillMaxSize().padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) { VizitinesAsmuo() }

                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) { VizitinesKontaktai(atidarytiKontaktus) }
            }
        } else {
            // Vertikaliai: viskas viename slenkamame stulpelyje
            Column(
                modifier = Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                VizitinesAsmuo()
                Spacer(modifier = Modifier.height(20.dp))
                VizitinesKontaktai(atidarytiKontaktus)
            }
        }
    }
}

@Composable
private fun VizitinesAsmuo() {
    Text(stringResource(R.string.my_business_card), fontSize = 24.sp,
        fontWeight = FontWeight.Bold)
    Spacer(modifier = Modifier.height(20.dp))

    // Juodai balta tavo nuotrauka, zemiau esanti kadro dalis
    Image(
        painter = painterResource(R.drawable.mano_nuotrauka),
        contentDescription = "Danielius Regesas",
        contentScale = ContentScale.Crop,
        alignment = Alignment.BottomCenter,
        colorFilter = ColorFilter.colorMatrix(
            ColorMatrix().apply { setToSaturation(0f) }
        ),
        modifier = Modifier.size(140.dp).clip(CircleShape)
    )
    Spacer(modifier = Modifier.height(15.dp))
    Text("Danielius Regesas", fontSize = 22.sp, fontWeight = FontWeight.Bold)
    Text(stringResource(R.string.multimedia_student))
}

@Composable
private fun VizitinesKontaktai(atidarytiKontaktus: () -> Unit) {
    val context = LocalContext.current
    val elPastas = "danieliusreg@gmail.com"

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(R.string.contacts), fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.email_address, elPastas))
            Text(stringResource(R.string.author_group))
        }
    }
    Spacer(modifier = Modifier.height(15.dp))
    Button(
        onClick = {
            context.startActivity(Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://danieliusregesas.vercel.app/pdf/CV_Danielius_Regesas.pdf")
            ))
        },
        modifier = Modifier.fillMaxWidth()
    ) { Text(stringResource(R.string.view_cv)) }

    Spacer(modifier = Modifier.height(10.dp))
    Button(
        onClick = {
            context.startActivity(Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://danieliusregesas.vercel.app")
            ))
        },
        modifier = Modifier.fillMaxWidth()
    ) { Text(stringResource(R.string.my_portfolio)) }

    Spacer(modifier = Modifier.height(10.dp))
    Button(onClick = atidarytiKontaktus, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.contact_me))
    }
}

@Preview(name = "Vertikaliai", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
fun VizitineScreenPreview() {
    Sporto_ProgrameleTheme { VizitineScreen() }
}

@Preview(name = "Horizontaliai", showBackground = true, widthDp = 760, heightDp = 360)
@Composable
fun VizitineScreenHorizontalPreview() {
    Sporto_ProgrameleTheme { VizitineScreen() }
}

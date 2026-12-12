
package com.example.decibelsafe

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.decibelsafe.ui.theme.DecibelSafeTheme

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.M)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            DecibelSafeTheme {
                DecibelSafeApp()
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.M)
@Composable
fun DecibelSafeApp() {

    val page = rememberSaveable { mutableStateOf("mesure") }

    Scaffold { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(onClick = { page.value = "mesure" }) {
                    Text("Mesure")
                }

                Button(onClick = { page.value = "historique" }) {
                    Text("Historique")
                }
            }

            if (page.value == "mesure") {
                MesureRoute()
            } else {
                HistoriqueScreen()
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.M)
@Composable
fun MesureRoute(viewModel: MesureViewModel = viewModel()) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MesureScreen(
        seuil = uiState.seuil,
        onSeuilChange = { viewModel.changerSeuil(it) }
    )
}

@RequiresApi(Build.VERSION_CODES.M)
@Composable
fun MesureScreen(
    seuil: Int,
    onSeuilChange: (Int) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "DecibelSafe",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Surveille le bruit autour de toi")

        Text("Niveau sonore actuel")

        Text(
            text = "-- dB",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text("Mesure non démarrée")

        AutorisationMicro()

        Text(
            text = "Seuil d'alerte : $seuil dB",
            style = MaterialTheme.typography.titleLarge
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Button(
                onClick = {
                    if (seuil > 30) {
                        onSeuilChange(seuil - 5)
                    }
                }
            ) {
                Text("- 5 dB")
            }

            Button(
                onClick = {
                    if (seuil < 100) {
                        onSeuilChange(seuil + 5)
                    }
                }
            ) {
                Text("+ 5 dB")
            }
        }

        Text("Une alerte sera affichée si le seuil est dépassé.")
    }
}

@RequiresApi(Build.VERSION_CODES.M)
@Composable
fun AutorisationMicro() {

    val contexte = LocalContext.current

    val microAutorise = remember {
        mutableStateOf(
            contexte.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED
        )
    }

    val demandeMicro = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        microAutorise.value = it
    }

    if (microAutorise.value) {
        Text("Microphone autorisé")
    } else {
        Button(
            onClick = {
                demandeMicro.launch(Manifest.permission.RECORD_AUDIO)
            }
        ) {
            Text("Autoriser le microphone")
        }
    }
}

@RequiresApi(Build.VERSION_CODES.M)
@Preview(showBackground = true)
@Composable
fun MesureScreenPreview() {
    DecibelSafeTheme {
        MesureScreen(
            seuil = 60,
            onSeuilChange = {}
        )
    }
}

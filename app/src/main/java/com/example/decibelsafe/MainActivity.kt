
package com.example.decibelsafe

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.decibelsafe.ui.theme.DecibelSafeTheme
import java.io.File
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.log10
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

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

@Composable
fun DecibelSafeApp() {

    val navController = rememberNavController()

    val historiqueViewModel: HistoriqueViewModel = viewModel()
    val mesureViewModel: MesureViewModel = viewModel()

    Scaffold { innerPadding ->

        Column(modifier = Modifier.padding(innerPadding)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                Button(
                    onClick = {
                        navController.popBackStack("mesure", false)
                    }
                ) {
                    Text("Mesure")
                }

                Button(
                    onClick = {
                        navController.navigate("historique") {
                            launchSingleTop = true
                        }
                    }
                ) {
                    Text("Historique")
                }
            }

            NavHost(
                navController = navController,
                startDestination = "mesure"
            ) {

                composable("mesure") {
                    MesureRoute(
                        onMesureTerminee = { niveau ->
                            historiqueViewModel.ajouterMesure(niveau)
                        },
                        viewModel = mesureViewModel
                    )
                }

                composable("historique") {
                    HistoriqueScreen(historiqueViewModel)
                }
            }
        }
    }
}

@Composable
fun MesureRoute(
    onMesureTerminee: (Int) -> Unit,
    viewModel: MesureViewModel = viewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MesureScreen(
        seuil = uiState.seuil,
        onSeuilChange = { viewModel.changerSeuil(it) },
        onMesureTerminee = onMesureTerminee
    )
}

@Composable
fun MesureScreen(
    seuil: Int,
    onSeuilChange: (Int) -> Unit,
    onMesureTerminee: (Int) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "DecibelSafe",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Surveille le bruit autour de toi")

        AutorisationMicro(seuil, onMesureTerminee)

        Text(
            text = "Seuil d'alerte (relatif) : $seuil",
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
                Text("- 5")
            }

            Button(
                onClick = {
                    if (seuil < 100) {
                        onSeuilChange(seuil + 5)
                    }
                }
            ) {
                Text("+ 5")
            }
        }

        Text("Une alerte sera envoyée si le seuil est dépassé.")
    }
}

@Composable
fun AutorisationMicro(
    seuil: Int,
    onMesureTerminee: (Int) -> Unit
) {

    val contexte = LocalContext.current
    val scope = rememberCoroutineScope()
    val seuilActuel by rememberUpdatedState(seuil)

    val microAutorise = remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                contexte,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val enCours = remember { mutableStateOf(false) }
    val niveau = remember { mutableStateOf(0) }
    val niveauMaximum = remember { mutableStateOf(0) }
    val erreur = remember { mutableStateOf(false) }
    val statutAlerte = remember { mutableStateOf("") }

    val demandeMicro = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        microAutorise.value = it
    }

    LaunchedEffect(enCours.value) {

        if (enCours.value) {

            val fichier = File(contexte.cacheDir, "mesure.3gp")
            val micro = MediaRecorder()
            var demarre = false
            var alerteEnvoyee = false

            try {

                micro.setAudioSource(MediaRecorder.AudioSource.MIC)
                micro.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                micro.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                micro.setOutputFile(fichier.absolutePath)

                micro.prepare()
                micro.start()
                demarre = true

                while (true) {

                    delay(500)

                    val amplitude = micro.maxAmplitude

                    niveau.value = if (amplitude > 0) {
                        (20 * log10(amplitude.toDouble())).toInt()
                    } else {
                        0
                    }

                    niveauMaximum.value = maxOf(
                        niveauMaximum.value,
                        niveau.value
                    )

                    if (niveau.value > seuilActuel && !alerteEnvoyee) {

                        alerteEnvoyee = true
                        val mesure = niveau.value

                        scope.launch {

                            try {

                                envoyerAlerte(mesure)
                                statutAlerte.value = "Alerte envoyée !"

                            } catch (e: Exception) {

                                if (e is CancellationException) throw e

                                statutAlerte.value = "Échec de l'envoi"
                            }
                        }
                    }
                }

            } catch (e: Exception) {

                if (e is CancellationException) throw e

                erreur.value = true
                enCours.value = false

            } finally {

                if (demarre) {
                    try {
                        micro.stop()
                    } catch (e: RuntimeException) {
                    }
                }

                micro.release()
                fichier.delete()
            }
        }
    }

    Text("Niveau sonore relatif")

    Text(
        text = if (enCours.value) "${niveau.value} dB relatifs" else "--",
        style = MaterialTheme.typography.displayLarge,
        color = MaterialTheme.colorScheme.primary
    )

    Text(
        if (enCours.value) "Mesure en cours" else "Mesure non démarrée"
    )

    if (enCours.value && niveau.value > seuil) {

        Text(
            text = "Bruit trop élevé !",
            color = MaterialTheme.colorScheme.error
        )
    }

    if (microAutorise.value) {

        Button(
            onClick = {

                if (enCours.value) {

                    onMesureTerminee(niveauMaximum.value)
                    enCours.value = false

                } else {

                    erreur.value = false
                    statutAlerte.value = ""
                    niveau.value = 0
                    niveauMaximum.value = 0
                    enCours.value = true
                }
            }
        ) {
            Text(if (enCours.value) "Arrêter" else "Démarrer")
        }

    } else {

        Button(
            onClick = {
                demandeMicro.launch(Manifest.permission.RECORD_AUDIO)
            }
        ) {
            Text("Autoriser le microphone")
        }
    }

    if (erreur.value) {
        Text("Impossible d'utiliser le microphone")
    }

    if (statutAlerte.value.isNotEmpty()) {
        Text(statutAlerte.value)
    }
}

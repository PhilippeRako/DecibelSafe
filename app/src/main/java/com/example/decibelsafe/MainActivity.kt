
package com.example.decibelsafe

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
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

        // Le canal organise les notifications de bruit dans les réglages Android.
        creerCanalAlerte(this)

        setContent {
            DecibelSafeTheme {
                DecibelSafeApp()
            }
        }
    }
}

@Composable
fun DecibelSafeApp() {

    val navigation = rememberNavController()

    val mesureViewModel: MesureViewModel = viewModel()
    val historiqueViewModel: HistoriqueViewModel = viewModel()

    val uiState = mesureViewModel.uiState.collectAsStateWithLifecycle().value

    Scaffold { padding ->

        Column(modifier = Modifier.padding(padding)) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        navigation.popBackStack("mesure", false)
                    }
                ) {
                    Text("Mesure")
                }

                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        navigation.navigate("historique") {
                            launchSingleTop = true
                        }
                    }
                ) {
                    Text("Historique")
                }
            }

            NavHost(
                navController = navigation,
                startDestination = "mesure"
            ) {

                composable("mesure") {

                    MesureScreen(
                        seuil = uiState.seuil,

                        changerSeuil = { valeur ->
                            mesureViewModel.changerSeuil(valeur)
                        },

                        enregistrer = { valeur ->
                            historiqueViewModel.ajouterMesure(valeur)
                        }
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
fun MesureScreen(
    seuil: Int,
    changerSeuil: (Int) -> Unit,
    enregistrer: (Int) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            "DecibelSafe",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Surveille le bruit autour de toi")

        // Cette carte rassemble les informations les plus importantes de la mesure.
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MesurerBruit(seuil, enregistrer)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Seuil d'alerte : $seuil dB relatifs")

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { changerSeuil(seuil - 5) },
                        enabled = seuil > 30
                    ) {
                        Text("- 5")
                    }

                    Button(
                        onClick = { changerSeuil(seuil + 5) },
                        enabled = seuil < 100
                    ) {
                        Text("+ 5")
                    }
                }

                Text("Une alerte est envoyée si le seuil est dépassé.")
            }
        }
    }
}

@Composable
fun MesurerBruit(
    seuil: Int,
    enregistrer: (Int) -> Unit
) {

    val contexte = LocalContext.current
    val scope = rememberCoroutineScope()
    val seuilActuel = rememberUpdatedState(seuil)

    val autorise = remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                contexte,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val notificationsAutorisees = remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(
                        contexte,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val enCours = remember { mutableStateOf(false) }
    val niveau = remember { mutableStateOf(0) }
    val maximum = remember { mutableStateOf(0) }
    val statut = remember { mutableStateOf("") }

    val demanderMicro = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { accord ->
        autorise.value = accord
    }

    val demanderNotifications = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { accord ->
        notificationsAutorisees.value = accord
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

                    maximum.value = maxOf(
                        maximum.value,
                        niveau.value
                    )

                    if (niveau.value > seuilActuel.value && !alerteEnvoyee) {

                        alerteEnvoyee = true

                        val mesure = niveau.value

                        // Cette notification apparaît directement sur le téléphone.
                        afficherAlerteLocale(contexte, mesure)
                        statut.value = "Envoi de l'alerte..."

                        scope.launch {

                            try {

                                envoyerAlerte(mesure)

                                statut.value = "Alerte acceptée par ntfy !"

                            } catch (e: Exception) {

                                if (e is CancellationException) {
                                    throw e
                                }

                                statut.value = "Erreur d'envoi : ${e.message}"
                            }
                        }
                    }
                }

            } catch (e: Exception) {

                if (e is CancellationException) {
                    throw e
                }

                statut.value = "Microphone indisponible"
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
        text = if (enCours.value) {
            "${niveau.value} dB relatifs"
        } else {
            "--"
        },
        style = MaterialTheme.typography.displayMedium
    )

    if (maximum.value > 0) {
        Text("Maximum atteint : ${maximum.value} dB relatifs")
    }

    if (enCours.value && niveau.value > seuil) {

        Text(
            "Bruit trop élevé !",
            color = MaterialTheme.colorScheme.error
        )
    }

    if (!autorise.value) {

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                demanderMicro.launch(
                    Manifest.permission.RECORD_AUDIO
                )
            }
        ) {
            Text("Autoriser le microphone")
        }

    } else {

        Button(
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (enCours.value) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
            ),
            onClick = {

                if (enCours.value) {

                    enregistrer(maximum.value)
                    enCours.value = false

                } else {

                    // Android 13 et plus demandent l'accord avant d'afficher des notifications.
                    if (!notificationsAutorisees.value) {
                        demanderNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }

                    niveau.value = 0
                    maximum.value = 0
                    statut.value = ""
                    enCours.value = true
                }
            }
        ) {
            Text(if (enCours.value) "Arrêter" else "Démarrer")
        }
    }

    if (statut.value.isNotEmpty()) {
        Text(statut.value)
    }
}

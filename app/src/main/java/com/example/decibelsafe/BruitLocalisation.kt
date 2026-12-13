package com.example.decibelsafe

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

@Composable
fun BruitLocalisation(
    message: String,
    onPositionTrouvee: (Double, Double) -> Unit
) {

    val contexte = LocalContext.current

    val autorise = remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                contexte,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val information = remember { mutableStateOf("") }

    val demandePosition = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        autorise.value = it
        if (!it) {
            information.value = "Localisation refusée"
        }
    }

    Column {

        Text("Bruit mesuré près de vous")

        if (autorise.value) {

            Button(
                onClick = {
                    if (ContextCompat.checkSelfPermission(
                            contexte,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {

                        information.value = "Recherche de votre position..."

                        try {
                            val localisation =
                                LocationServices.getFusedLocationProviderClient(contexte)

                            localisation.getCurrentLocation(
                                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                                null
                            ).addOnSuccessListener { position ->

                                if (position != null) {
                                    information.value = "Position trouvée"
                                    onPositionTrouvee(
                                        position.latitude,
                                        position.longitude
                                    )
                                } else {
                                    information.value = "Position indisponible"
                                }

                            }.addOnFailureListener {
                                information.value = "Impossible de vous localiser"
                            }

                        } catch (e: Exception) {
                            information.value = "Erreur de localisation"
                        }
                    }
                }
            ) {
                Text("Chercher le bruit près de moi")
            }

        } else {

            Button(
                onClick = {
                    demandePosition.launch(
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                }
            ) {
                Text("Autoriser la localisation")
            }
        }

        if (information.value.isNotEmpty()) {
            Text(information.value)
        }

        Text(message)
    }
}

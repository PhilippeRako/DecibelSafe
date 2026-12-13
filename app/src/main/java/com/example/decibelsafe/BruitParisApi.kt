
package com.example.decibelsafe

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

@Composable
fun BruitParisApi() {

    val message = remember {
        mutableStateOf("Chargement des données de Paris...")
    }

    LaunchedEffect(Unit) {
        try {
            val reponse = withContext(Dispatchers.IO) {
                val connexion = URL(
                    "https://opendata.paris.fr/api/explore/v2.1/catalog/datasets/bruit-evolution-de-l-indice-du-bruit-mesure-sur-des-stations-parisiennes/records?limit=1"
                ).openConnection()

                connexion.connectTimeout = 10000
                connexion.readTimeout = 10000

                connexion.getInputStream().bufferedReader().use {
                    it.readText()
                }
            }

            val donnees = JSONObject(reponse)
            val total = donnees.getInt("total_count")

            message.value = "API Paris Data : $total données disponibles"

        } catch (e: Exception) {
            message.value = "Impossible de charger les données de Paris"
        }
    }

    Text(message.value)
}

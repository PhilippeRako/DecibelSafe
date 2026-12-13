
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
                val url = URL(
                    "https://opendata.paris.fr/api/explore/v2.1/catalog/datasets/bruit-evolution-de-l-indice-du-bruit-mesure-sur-des-stations-parisiennes/records?limit=1&where=lden_bruit_routier_auteuil%20is%20not%20null%20and%20ln_bruit_routier_auteuil%20is%20not%20null&order_by=annee%20desc"
                )

                val connexion = url.openConnection()
                connexion.connectTimeout = 10000
                connexion.readTimeout = 10000

                connexion.getInputStream().bufferedReader().use {
                    it.readText()
                }
            }

            val donnees = JSONObject(reponse)
            val resultats = donnees.getJSONArray("results")

            if (resultats.length() > 0) {
                val mesure = resultats.getJSONObject(0)

                val annee = mesure.getString("annee").take(4)
                val jour = mesure.getDouble("lden_bruit_routier_auteuil")
                val nuit = mesure.getDouble("ln_bruit_routier_auteuil")

                message.value = "Bruit routier à Paris - Auteuil ($annee)\n" +
                        "Indice 24 h (Lden) : $jour dB(A)\n" +
                        "Nuit (Ln) : $nuit dB(A)"
            } else {
                message.value = "Aucune donnée disponible"
            }

        } catch (e: Exception) {
            message.value = "Impossible de charger les données de Paris"
        }
    }

    Text(message.value)
}


package com.example.decibelsafe

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.URL

suspend fun recupererBruitProche(
    latitude: Double,
    longitude: Double
): String {

    return withContext(Dispatchers.IO) {

        val url = URL(
            "https://api.opensensemap.org/boxes?near=$longitude,$latitude&maxDistance=30000"
        )

        val connexion = url.openConnection()
        connexion.connectTimeout = 10000
        connexion.readTimeout = 10000

        val reponse = connexion.getInputStream().bufferedReader().use {
            it.readText()
        }

        val stations = JSONArray(reponse)
        var resultat = "Aucun capteur de bruit disponible dans un rayon de 30 km."

        for (i in 0 until stations.length()) {

            val station = stations.getJSONObject(i)
            val capteurs = station.optJSONArray("sensors") ?: continue

            for (j in 0 until capteurs.length()) {

                val capteur = capteurs.getJSONObject(j)
                val titre = capteur.optString("title").lowercase()
                val unite = capteur.optString("unit")

                val estCapteurBruit =
                    titre.contains("noise") ||
                            titre.contains("bruit") ||
                            titre.contains("sound") ||
                            titre.contains("schall") ||
                            titre.contains("lautst") ||
                            unite.lowercase().contains("db")

                if (estCapteurBruit) {

                    val mesure = capteur.optJSONObject("lastMeasurement")
                        ?: continue

                    val valeur = mesure.optString("value")

                    if (valeur.toDoubleOrNull() != null) {

                        val nom = station.optString("name", "Station")
                        val date = mesure.optString("createdAt").take(10)
                        val dateAffichee = if (date.isEmpty()) {
                            "non précisée"
                        } else {
                            date
                        }

                        resultat = "Station : $nom\n" +
                                "Dernière mesure : $valeur $unite\n" +
                                "Date : $dateAffichee\n" +
                                "Source : openSenseMap"

                        return@withContext resultat
                    }
                }
            }
        }

        resultat
    }
}


package com.example.decibelsafe

import android.location.Location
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

        var distanceMin = Float.MAX_VALUE
        var resultat = "Aucun capteur de bruit disponible à proximité."

        for (i in 0 until stations.length()) {

            val station = stations.getJSONObject(i)

            val position = station.optJSONObject("currentLocation")
                ?.optJSONArray("coordinates") ?: continue

            if (position.length() < 2) continue

            val distances = FloatArray(1)

            Location.distanceBetween(
                latitude,
                longitude,
                position.getDouble(1),
                position.getDouble(0),
                distances
            )

            val capteurs = station.optJSONArray("sensors") ?: continue

            for (j in 0 until capteurs.length()) {

                val capteur = capteurs.getJSONObject(j)
                val unite = capteur.optString("unit")

                if (!unite.lowercase().contains("db")) continue

                val mesure = capteur.optJSONObject("lastMeasurement")
                    ?: continue

                val valeur = mesure.optString("value")

                if (valeur.toDoubleOrNull() == null) continue

                if (distances[0] < distanceMin) {

                    distanceMin = distances[0]

                    val nom = station.optString("name", "Station")
                    val date = mesure.optString("createdAt").take(10)
                    val km = "%.1f".format(distanceMin / 1000)

                    resultat = "Station : $nom\n" +
                            "Distance : $km km\n" +
                            "Niveau : $valeur $unite\n" +
                            "Date : $date\n" +
                            "Source : openSenseMap"
                }
            }
        }

        resultat
    }
}

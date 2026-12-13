
package com.example.decibelsafe

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

suspend fun recupererDonneesParis(): String {

    return withContext(Dispatchers.IO) {

        val connexion = URL(
            "https://opendata.paris.fr/api/explore/v2.1/catalog/datasets/bruit-evolution-de-l-indice-du-bruit-mesure-sur-des-stations-parisiennes/records?limit=1&where=lden_bruit_routier_auteuil%20is%20not%20null%20and%20ln_bruit_routier_auteuil%20is%20not%20null&order_by=annee%20desc"
        ).openConnection()

        connexion.connectTimeout = 10000
        connexion.readTimeout = 10000

        val reponse = connexion.getInputStream().bufferedReader().use {
            it.readText()
        }

        val donnees = JSONObject(reponse)
        val resultats = donnees.getJSONArray("results")

        if (resultats.length() == 0) {
            "Aucune donnée disponible"
        } else {
            val mesure = resultats.getJSONObject(0)

            val annee = mesure.getString("annee").take(4)
            val jour = mesure.getDouble("lden_bruit_routier_auteuil")
            val nuit = mesure.getDouble("ln_bruit_routier_auteuil")

            "Bruit routier Paris - Auteuil ($annee)\n" +
                    "Indice 24 h : $jour dB(A)\n" +
                    "Nuit : $nuit dB(A)"
        }
    }
}

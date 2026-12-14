
package com.example.decibelsafe

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

suspend fun envoyerAlerte(niveau: Int) {
    withContext(Dispatchers.IO) {

        val connexion = URL(
            "https://ntfy.sh/decibelsafe-alert-9a7f2e65c84b"
        ).openConnection() as HttpURLConnection

        try {
            connexion.requestMethod = "POST"
            connexion.doOutput = true
            connexion.connectTimeout = 10000
            connexion.readTimeout = 10000

            connexion.outputStream.use {
                it.write(
                    "Alerte DecibelSafe : $niveau dB relatifs"
                        .toByteArray(Charsets.UTF_8)
                )
            }

            val code = connexion.responseCode

            if (code !in 200..299) {
                throw Exception("Erreur HTTP $code")
            }

        } finally {
            connexion.disconnect()
        }
    }
}

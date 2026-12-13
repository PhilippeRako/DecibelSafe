package com.example.decibelsafe

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MesureEnregistree(
    val date: String,
    val niveau: Int
)

sealed class HistoriqueContent {
    data object Loading : HistoriqueContent()
    data object Empty : HistoriqueContent()
    data class Error(val message: String) : HistoriqueContent()
    data class Success(val mesures: List<MesureEnregistree>) : HistoriqueContent()
}

data class HistoriqueUiState(
    val content: HistoriqueContent = HistoriqueContent.Empty
)

// AndroidViewModel reçoit l'application : cela permet d'utiliser le stockage local Android.
class HistoriqueViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(HistoriqueUiState())

    val uiState: StateFlow<HistoriqueUiState> = _uiState.asStateFlow()

    // SharedPreferences garde de petites données même après la fermeture de l'application.
    private val preferences = application.getSharedPreferences(
        "historique_mesures",
        Context.MODE_PRIVATE
    )

    init {
        // Dès la création du ViewModel, on lit les anciennes mesures sauvegardées.
        chargerHistorique()
    }

    fun ajouterMesure(niveau: Int) {
        // Cette date sera affichée à côté du niveau dans l'écran Historique.
        val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

        // Le format simple choisi est : date;niveau.
        val nouvelleLigne = "$date;$niveau"

        try {
            val ancienContenu = preferences.getString(CLE_MESURES, "").orEmpty()

            // La nouvelle mesure est placée en premier pour apparaître en haut de la liste.
            val nouveauContenu = if (ancienContenu.isEmpty()) {
                nouvelleLigne
            } else {
                "$nouvelleLigne\n$ancienContenu"
            }

            // Une ligne contient une date et un niveau, séparés par un point-virgule.
            preferences.edit().putString(CLE_MESURES, nouveauContenu).apply()

            // On relit les données pour mettre l'écran à jour immédiatement.
            chargerHistorique()
        } catch (e: Exception) {
            _uiState.value = HistoriqueUiState(
                HistoriqueContent.Error("Impossible d'enregistrer la mesure")
            )
        }
    }

    private fun chargerHistorique() {
        // L'écran peut afficher "Chargement..." pendant la lecture des données.
        _uiState.value = HistoriqueUiState(HistoriqueContent.Loading)

        try {
            val contenu = preferences.getString(CLE_MESURES, "").orEmpty()

            // On transforme chaque ligne sauvegardée en objet MesureEnregistree.
            val mesures = contenu.lineSequence()
                .filter { it.isNotBlank() }
                .mapNotNull { ligne ->
                    val morceaux = ligne.split(";")

                    if (morceaux.size == 2) {
                        val niveau = morceaux[1].toIntOrNull()

                        if (niveau != null) {
                            MesureEnregistree(date = morceaux[0], niveau = niveau)
                        } else {
                            null
                        }
                    } else {
                        null
                    }
                }
                .toList()

            _uiState.value = if (mesures.isEmpty()) {
                // Aucune ligne sauvegardée : l'écran affiche le message vide.
                HistoriqueUiState(HistoriqueContent.Empty)
            } else {
                // Il y a des mesures : l'écran reçoit la liste à afficher.
                HistoriqueUiState(HistoriqueContent.Success(mesures))
            }
        } catch (e: Exception) {
            _uiState.value = HistoriqueUiState(
                HistoriqueContent.Error("Impossible de charger l'historique")
            )
        }
    }

    private companion object {
        // Cette clé est le nom utilisé pour retrouver les mesures dans SharedPreferences.
        const val CLE_MESURES = "mesures"
    }
}

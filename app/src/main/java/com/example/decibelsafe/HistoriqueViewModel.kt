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
import java.util.TimeZone

data class MesureEnregistree(
    val date: String,
    val niveau: Int
)

sealed class HistoriqueContent {
    object Loading : HistoriqueContent()
    object Empty : HistoriqueContent()
    data class Error(val message: String) : HistoriqueContent()
    data class Success(val mesures: List<MesureEnregistree>) : HistoriqueContent()
}

data class HistoriqueUiState(
    val content: HistoriqueContent = HistoriqueContent.Empty
)

class HistoriqueViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = application.getSharedPreferences(
        "historique_mesures",
        Context.MODE_PRIVATE
    )

    private val _uiState = MutableStateFlow(HistoriqueUiState())
    val uiState: StateFlow<HistoriqueUiState> = _uiState.asStateFlow()

    init {
        chargerHistorique()
    }

    fun ajouterMesure(niveau: Int) {

        val format = SimpleDateFormat(
            "EEEE d MMMM yyyy 'à' HH:mm",
            Locale.FRANCE
        )

        format.timeZone = TimeZone.getTimeZone("Europe/Paris")

        val date = format.format(Date())
        val anciennes = preferences.getString("mesures", "").orEmpty()

        preferences.edit()
            .putString("mesures", "$date;$niveau\n$anciennes")
            .apply()

        chargerHistorique()
    }

    fun chargerHistorique() {

        try {
            val lignes = preferences.getString("mesures", "").orEmpty()

            val mesures = lignes.lineSequence().mapNotNull { ligne ->

                val parties = ligne.split(";")
                val niveau = parties.getOrNull(1)?.toIntOrNull()

                if (niveau == null) null
                else MesureEnregistree(parties[0], niveau)

            }.toList()

            val contenu = if (mesures.isEmpty()) {
                HistoriqueContent.Empty
            } else {
                HistoriqueContent.Success(mesures)
            }

            _uiState.value = HistoriqueUiState(contenu)

        } catch (e: Exception) {
            _uiState.value = HistoriqueUiState(
                HistoriqueContent.Error("Erreur de lecture")
            )
        }
    }
}

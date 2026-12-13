
package com.example.decibelsafe

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.coroutines.cancellation.CancellationException

data class MesureUiState(
    val seuil: Int = 60,
    val messageParis: String = "Chargement des données de Paris..."
)

class MesureViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MesureUiState())

    val uiState: StateFlow<MesureUiState> = _uiState.asStateFlow()

    fun changerSeuil(nouveauSeuil: Int) {
        if (nouveauSeuil in 30..100) {
            _uiState.update {
                it.copy(seuil = nouveauSeuil)
            }
        }
    }

    suspend fun chargerDonneesParis() {
        try {
            val message = recupererDonneesParis()

            _uiState.update {
                it.copy(messageParis = message)
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }

            _uiState.update {
                it.copy(messageParis = "Impossible de charger les données de Paris")
            }
        }
    }
}

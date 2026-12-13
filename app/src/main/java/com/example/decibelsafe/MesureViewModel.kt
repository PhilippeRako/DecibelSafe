
package com.example.decibelsafe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

data class MesureUiState(
    val seuil: Int = 60,
    val messageBruit: String = "Cherchez les mesures disponibles près de vous."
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

    fun chercherBruit(latitude: Double, longitude: Double) {

        viewModelScope.launch {

            _uiState.update {
                it.copy(messageBruit = "Recherche des données sonores...")
            }

            try {
                val resultat = recupererBruitProche(latitude, longitude)

                _uiState.update {
                    it.copy(messageBruit = resultat)
                }

            } catch (e: Exception) {

                if (e is CancellationException) {
                    throw e
                }

                _uiState.update {
                    it.copy(messageBruit = "Impossible de récupérer les données sonores")
                }
            }
        }
    }
}

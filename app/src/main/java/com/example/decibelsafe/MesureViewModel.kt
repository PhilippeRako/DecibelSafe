
package com.example.decibelsafe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

sealed class BruitContent {
    object Attente : BruitContent()
    object Loading : BruitContent()
    data class Success(val message: String) : BruitContent()
    object Empty : BruitContent()
    object Error : BruitContent()
}

data class MesureUiState(
    val seuil: Int = 60,
    val bruit: BruitContent = BruitContent.Attente
) {

    val messageBruit: String
        get() = when (val etat = bruit) {
            is BruitContent.Attente ->
                "Cherchez les mesures disponibles près de vous."

            is BruitContent.Loading ->
                "Recherche des données sonores..."

            is BruitContent.Success ->
                etat.message

            is BruitContent.Empty ->
                "Aucun capteur de bruit disponible dans un rayon de 30 km."

            is BruitContent.Error ->
                "Impossible de récupérer les données sonores."
        }
}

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
                it.copy(bruit = BruitContent.Loading)
            }

            try {

                val resultat = recupererBruitProche(latitude, longitude)

                if (resultat == null) {

                    _uiState.update {
                        it.copy(bruit = BruitContent.Empty)
                    }

                } else {

                    _uiState.update {
                        it.copy(bruit = BruitContent.Success(resultat))
                    }
                }

            } catch (e: Exception) {

                if (e is CancellationException) {
                    throw e
                }

                _uiState.update {
                    it.copy(bruit = BruitContent.Error)
                }
            }
        }
    }
}

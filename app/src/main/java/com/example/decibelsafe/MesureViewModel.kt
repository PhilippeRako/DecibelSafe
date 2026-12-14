
package com.example.decibelsafe

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MesureUiState(
    val seuil: Int = 60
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
}

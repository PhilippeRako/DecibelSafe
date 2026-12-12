package com.example.decibelsafe

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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

class HistoriqueViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HistoriqueUiState())

    val uiState: StateFlow<HistoriqueUiState> = _uiState.asStateFlow()
}

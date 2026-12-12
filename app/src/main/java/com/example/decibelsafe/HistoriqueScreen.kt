
package com.example.decibelsafe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.decibelsafe.ui.theme.DecibelSafeTheme

@Composable
fun HistoriqueScreen(viewModel: HistoriqueViewModel = viewModel()) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HistoriqueAffichage(uiState)
}

@Composable
fun HistoriqueAffichage(uiState: HistoriqueUiState) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Historique",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Retrouve tes anciennes mesures sonores")

        when (val content = uiState.content) {

            HistoriqueContent.Loading -> {
                Text("Chargement...")
            }

            HistoriqueContent.Empty -> {
                Text("Aucune mesure enregistrée pour le moment")
            }

            is HistoriqueContent.Error -> {
                Text(content.message)
            }

            is HistoriqueContent.Success -> {
                content.mesures.forEach { mesure ->
                    Text("${mesure.date} : ${mesure.niveau} dB")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HistoriqueScreenPreview() {
    DecibelSafeTheme {
        HistoriqueAffichage(HistoriqueUiState())
    }
}

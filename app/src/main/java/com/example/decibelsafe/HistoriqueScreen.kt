
package com.example.decibelsafe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun HistoriqueScreen(
    viewModel: HistoriqueViewModel = viewModel()
) {

    val etat = viewModel.uiState.collectAsStateWithLifecycle().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "Historique des mesures",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Niveau maximum enregistré à chaque mesure")

        when (val contenu = etat.content) {

            HistoriqueContent.Loading -> Text("Chargement...")

            HistoriqueContent.Empty -> Text("Aucune mesure enregistrée")

            is HistoriqueContent.Error -> Text(contenu.message)

            is HistoriqueContent.Success -> {

                contenu.mesures.forEach { mesure ->

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        tonalElevation = 2.dp
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                mesure.date,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                "Maximum : ${mesure.niveau} dB relatifs",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

package com.example.decibelsafe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.decibelsafe.ui.theme.DecibelSafeTheme

@Composable
fun HistoriqueScreen(modifier: Modifier = Modifier) {

    Column(
        modifier = modifier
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

        Text("Aucune mesure enregistrée pour le moment")

    }
}

@Preview(showBackground = true)
@Composable
fun HistoriqueScreenPreview() {
    DecibelSafeTheme {
        HistoriqueScreen()
    }
}

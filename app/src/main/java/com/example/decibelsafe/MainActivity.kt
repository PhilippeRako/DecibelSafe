
package com.example.decibelsafe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.decibelsafe.ui.theme.DecibelSafeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            DecibelSafeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MesureScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun MesureScreen(modifier: Modifier = Modifier) {

    val seuil = remember { mutableStateOf(60) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "DecibelSafe",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Surveille le bruit autour de toi")

        Text("Niveau sonore actuel")

        Text(
            text = "-- dB",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text("Mesure non démarrée")

        Text(
            text = "Seuil d'alerte : ${seuil.value} dB",
            style = MaterialTheme.typography.titleLarge
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Button(
                onClick = {
                    if (seuil.value > 30) {
                        seuil.value -= 5
                    }
                }
            ) {
                Text("- 5 dB")
            }

            Button(
                onClick = {
                    if (seuil.value < 100) {
                        seuil.value += 5
                    }
                }
            ) {
                Text("+ 5 dB")
            }
        }

        Text("Une alerte sera affichée si le seuil est dépassé.")
    }
}

@Preview(showBackground = true)
@Composable
fun MesureScreenPreview() {
    DecibelSafeTheme {
        MesureScreen()
    }
}

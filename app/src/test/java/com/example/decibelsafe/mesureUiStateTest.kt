package com.example.decibelsafe

import org.junit.Assert.assertEquals
import org.junit.Test

class MesureUiStateTest {

    @Test
    fun testEtatInitial() {
        val etat = MesureUiState()

        assertEquals(60, etat.seuil)
        assertEquals(
            "Cherchez les mesures disponibles près de vous.",
            etat.messageBruit
        )
    }

    @Test
    fun testChargement() {
        val etat = MesureUiState(
            bruit = BruitContent.Loading
        )

        assertEquals(
            "Recherche des données sonores...",
            etat.messageBruit
        )
    }

    @Test
    fun testSucces() {
        val etat = MesureUiState(
            bruit = BruitContent.Success("Mesure : 65 dB")
        )

        assertEquals(
            "Mesure : 65 dB",
            etat.messageBruit
        )
    }

    @Test
    fun testAucuneDonnee() {
        val etat = MesureUiState(
            bruit = BruitContent.Empty
        )

        assertEquals(
            "Aucun capteur de bruit disponible dans un rayon de 30 km.",
            etat.messageBruit
        )
    }

    @Test
    fun testErreur() {
        val etat = MesureUiState(
            bruit = BruitContent.Error
        )

        assertEquals(
            "Impossible de récupérer les données sonores.",
            etat.messageBruit
        )
    }
}

package com.example.decibelsafe

import org.junit.Assert.assertEquals
import org.junit.Test

class MesureViewModelTest {

    @Test
    fun testSeuilInitial() {
        val viewModel = MesureViewModel()

        assertEquals(60, viewModel.uiState.value.seuil)
    }

    @Test
    fun testChangementSeuil() {
        val viewModel = MesureViewModel()

        viewModel.changerSeuil(75)

        assertEquals(75, viewModel.uiState.value.seuil)
    }

    @Test
    fun testSeuilInvalide() {
        val viewModel = MesureViewModel()

        viewModel.changerSeuil(150)

        assertEquals(60, viewModel.uiState.value.seuil)
    }
}

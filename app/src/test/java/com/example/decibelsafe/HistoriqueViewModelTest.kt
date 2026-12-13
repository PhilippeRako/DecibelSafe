
package com.example.decibelsafe

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class HistoriqueViewModelTest {

    @Test
    fun testAjoutMesure() {

        val application = RuntimeEnvironment.getApplication()

        val preferences = application.getSharedPreferences(
            "historique_mesures",
            Context.MODE_PRIVATE
        )

        preferences.edit().clear().commit()

        val viewModel = HistoriqueViewModel(application)

        viewModel.ajouterMesure(65)

        val resultat = viewModel.uiState.value.content as HistoriqueContent.Success

        assertEquals(65, resultat.mesures.first().niveau)
    }
}

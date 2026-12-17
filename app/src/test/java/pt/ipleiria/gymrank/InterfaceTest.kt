package pt.ipleiria.gymrank

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import pt.ipleiria.gymrank.data.Perfil
import pt.ipleiria.gymrank.engine.Sex
import pt.ipleiria.gymrank.ui.Destaque
import pt.ipleiria.gymrank.ui.EcraCalculadora
import pt.ipleiria.gymrank.ui.EcraOnboarding
import pt.ipleiria.gymrank.ui.EcraRanks
import pt.ipleiria.gymrank.ui.GymRankTheme

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class InterfaceTest {

    @get:Rule
    val regra = createComposeRule()

    private val perfil = Perfil(idade = 24, pesoKg = 80.0, alturaCm = 178.0, sexo = Sex.MASCULINO)

    @Test
    fun oOnboardingPedeOsDadosEPermiteComecar() {
        var guardado: Perfil? = null
        regra.setContent {
            GymRankTheme { EcraOnboarding { guardado = it } }
        }
        regra.onNodeWithText("GymRank").assertIsDisplayed()
        regra.onNodeWithText("IDADE").assertIsDisplayed()
        regra.onNodeWithText("PESO").assertIsDisplayed()
        regra.onNodeWithText("Começar").performScrollTo().performClick()
        org.junit.Assert.assertNotNull(guardado)
        org.junit.Assert.assertTrue(guardado!!.completo)
    }

    @Test
    fun aCalculadoraMostraORankEDizQuandoNaoGuarda() {
        regra.setContent {
            GymRankTheme { EcraCalculadora(perfil = perfil, series = emptyList(), inicial = "bench-press", guardar = {}, onGuardado = {}) }
        }
        regra.onNodeWithText("Calcular").performScrollTo().performClick()
        regra.onNodeWithText("RANK CALCULADO").performScrollTo().assertIsDisplayed()
        regra.onNodeWithText("Só calculado. O rank não foi guardado.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun aCalculadoraGuardaQuandoOInterruptorEstaLigado() {
        val guardadas = ArrayList<pt.ipleiria.gymrank.data.Serie>()
        regra.setContent {
            GymRankTheme { EcraCalculadora(perfil = perfil, series = emptyList(), inicial = "bench-press", guardar = { guardadas.add(it) }, onGuardado = {}) }
        }
        regra.onNodeWithTag("interruptorGuardar").performScrollTo().performClick()
        regra.onNodeWithText("Calcular").performScrollTo().performClick()
        org.junit.Assert.assertEquals(1, guardadas.size)
        org.junit.Assert.assertEquals("bench-press", guardadas.first().exercicioId)
    }

    @Test
    fun oEcraDosRanksMostraOsOitoNiveis() {
        regra.setContent {
            GymRankTheme { EcraRanks(onVoltar = {}) }
        }
        listOf("Bronze", "Prata", "Ouro", "Platina", "Diamante", "Campeão", "Titã", "Olympia").forEach { nome ->
            regra.onNodeWithText(nome).performScrollTo().assertIsDisplayed()
        }
    }
}

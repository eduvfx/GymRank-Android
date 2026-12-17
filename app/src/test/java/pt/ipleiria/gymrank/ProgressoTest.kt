package pt.ipleiria.gymrank

import org.junit.Assert.assertEquals
import org.junit.Test
import pt.ipleiria.gymrank.data.Progresso
import pt.ipleiria.gymrank.data.Serie

class ProgressoTest {

    private fun serie(diasAtras: Int): Serie {
        val dia = System.currentTimeMillis() - diasAtras * 86400000L
        return Serie("bench-press", 80.0, 5, dia)
    }

    @Test
    fun lpVaiDeZeroANoventaENove() {
        assertEquals(0, Progresso.lp(0.0))
        assertEquals(50, Progresso.lp(0.5))
        assertEquals(99, Progresso.lp(0.999))
        assertEquals(99, Progresso.lp(1.0))
    }

    @Test
    fun streakContaDiasSeguidos() {
        val series = listOf(serie(0), serie(1), serie(2))
        assertEquals(3, Progresso.streak(series))
    }

    @Test
    fun tresDiasSemTreinarQuebramAStreak() {
        val series = listOf(serie(3), serie(4), serie(5))
        assertEquals(0, Progresso.streak(series))
    }

    @Test
    fun streakContaSoAUltimaSequencia() {
        val series = listOf(serie(0), serie(1), serie(4), serie(5))
        assertEquals(2, Progresso.streak(series))
    }

    @Test
    fun doisTreinosNoMesmoDiaContamComoUm() {
        val series = listOf(serie(0), serie(0), serie(1))
        assertEquals(2, Progresso.diasComTreino(series).size)
        assertEquals(2, Progresso.streak(series))
    }
}

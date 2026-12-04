package pt.ipleiria.gymrank

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pt.ipleiria.gymrank.engine.Rank
import pt.ipleiria.gymrank.engine.RankEngine
import pt.ipleiria.gymrank.engine.RankPosition
import pt.ipleiria.gymrank.engine.Sex
import pt.ipleiria.gymrank.engine.StandardsData

class RankEngineTest {

    private val bench = StandardsData.porId("bench-press")!!
    private val limiares = RankEngine.limiares(bench, Sex.MASCULINO, 80.0, 24)

    @Test
    fun epleyDeUmaRepeticaoDevolveOPeso() {
        assertEquals(100.0, RankEngine.umRM(100.0, 1), 0.001)
    }

    @Test
    fun epleySobeComAsRepeticoes() {
        assertEquals(116.7, RankEngine.umRM(100.0, 5), 0.05)
        assertTrue(RankEngine.umRM(100.0, 8) > RankEngine.umRM(100.0, 5))
    }

    @Test
    fun escadaTemVinteEDoisNiveis() {
        assertEquals(RankPosition.TOTAL, limiares.cuts.size)
    }

    @Test
    fun limitesSaoCrescentes() {
        for (i in 1 until limiares.cuts.size) {
            assertTrue("corte $i devia crescer", limiares.cuts[i] > limiares.cuts[i - 1])
        }
    }

    @Test
    fun bronzeEhONivelMaisBaixo() {
        assertEquals(Rank.BRONZE, limiares.posicao(1.0).rank)
    }

    @Test
    fun olympiaExigeOLimiarDeElite() {
        val entrada = limiares.olympiaEntry
        assertTrue(limiares.posicao(entrada + 1).isOlympia)
        assertTrue(!limiares.posicao(entrada - 1).isOlympia)
    }

    @Test
    fun pontosDoOlympiaNuncaSaoNegativos() {
        assertTrue(limiares.pontosOlympia(limiares.olympiaEntry * 2) >= 1000)
    }

    @Test
    fun maisPesoNuncaDesceORank() {
        var anterior = 0
        for (kg in 0..300 step 5) {
            val posicao = limiares.posicao(kg.toDouble())
            assertTrue(posicao.index >= anterior)
            anterior = posicao.index
        }
    }

    @Test
    fun fatorDeIdadeSegueABandaDeclarada() {
        assertEquals(0.95, RankEngine.fatorIdade(20), 0.001)
        assertEquals(1.00, RankEngine.fatorIdade(30), 0.001)
        assertEquals(0.78, RankEngine.fatorIdade(60), 0.001)
    }

    @Test
    fun pesoMaiorExigeMaisCarga() {
        val leve = RankEngine.limiares(bench, Sex.MASCULINO, 60.0, 24)
        val pesado = RankEngine.limiares(bench, Sex.MASCULINO, 100.0, 24)
        assertTrue(pesado.cuts[10] > leve.cuts[10])
    }

    @Test
    fun mulherTemLimiaresMaisBaixosNoSupino() {
        val homem = RankEngine.limiares(bench, Sex.MASCULINO, 72.0, 24)
        val mulher = RankEngine.limiares(bench, Sex.FEMININO, 68.0, 24)
        assertTrue(mulher.cuts[12] < homem.cuts[12])
    }

    @Test
    fun faltaParaProximoEhPositiva() {
        val falta = limiares.kilosParaProximo(limiares.cuts[3] + 1)
        assertNotNull(falta)
        assertTrue(falta!!.second >= 0)
    }

    @Test
    fun posicaoPorPontuacaoAcimaDeVinteEUmOlympia() {
        assertEquals(Rank.OLYMPIA, RankEngine.posicaoPorPontuacao(21.5).rank)
        assertEquals(Rank.BRONZE, RankEngine.posicaoPorPontuacao(0.2).rank)
    }

    @Test
    fun percentilDesceComOProgresso() {
        val inicioDoNivel = RankEngine.percentil(RankPosition.de(12), 0.0)
        val fimDoNivel = RankEngine.percentil(RankPosition.de(12), 1.0)
        assertEquals(25.051, inicioDoNivel, 0.001)
        assertTrue("dentro do nível o top% tem de descer", fimDoNivel < inicioDoNivel)
        assertEquals(100.0, RankEngine.percentil(RankPosition.de(0), 0.0), 0.001)
    }

    @Test
    fun todosOsExerciciosTemCincoLimiares() {
        for (entry in StandardsData.todos) {
            assertEquals(5, entry.male.size)
            assertEquals(5, entry.female.size)
            assertTrue(entry.exp > 0)
        }
    }

    @Test
    fun pesoCorporalEntraNaCargaTotal() {
        val pull = StandardsData.todos.first { it.id == "pull-ups" }
        assertEquals(1.0, pull.fracao, 0.001)
        val total = RankEngine.cargaTotal(adicional = 10.0, corporal = 80.0, fracao = pull.fracao)
        assertEquals(90.0, total, 0.1)
        val limiares = RankEngine.limiares(pull, Sex.MASCULINO, 80.0, 30)
        val cinco = limiares.posicao(RankEngine.umRM(total, 5))
        val quinze = limiares.posicao(RankEngine.umRM(total, 15))
        assertTrue(quinze.index > cinco.index)
    }

    @Test
    fun pullUpsSoComPesoCorporalNaoFicaNoBronze() {
        val pull = StandardsData.todos.first { it.id == "pull-ups" }
        val total = RankEngine.cargaTotal(adicional = 0.0, corporal = 80.0, fracao = pull.fracao)
        val limiares = RankEngine.limiares(pull, Sex.MASCULINO, 80.0, 30)
        val posicao = limiares.posicao(RankEngine.umRM(total, 12))
        assertTrue(posicao.index >= 6)
    }

}

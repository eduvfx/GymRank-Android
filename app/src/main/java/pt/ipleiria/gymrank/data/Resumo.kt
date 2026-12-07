package pt.ipleiria.gymrank.data

import pt.ipleiria.gymrank.engine.BodyPart
import pt.ipleiria.gymrank.engine.Muscle
import pt.ipleiria.gymrank.engine.RankEngine
import pt.ipleiria.gymrank.engine.RankPosition
import pt.ipleiria.gymrank.engine.RankThresholds
import pt.ipleiria.gymrank.engine.StandardsData
import kotlin.math.roundToInt
import pt.ipleiria.gymrank.engine.StandardEntry

class RankExercicio(
    val exercicio: StandardEntry,
    val melhorUmRM: Double,
    val posicao: RankPosition,
    val progresso: Double,
    val limiares: RankThresholds,
    val ultimaData: Long?,
    val pontuacaoFixa: Double? = null,
) {
    val pontosOlympia: Int
        get() = if (posicao.isOlympia) limiares.pontosOlympia(melhorUmRM) else 0

    val lp: Int
        get() = if (posicao.isOlympia) limiares.lpOlympia(melhorUmRM)
                else minOf(99, maxOf(0, (progresso * 100).roundToInt()))

    val pontuacao: Double
        get() = pontuacaoFixa ?: if (posicao.isOlympia) 21 + lp / 99.0 else posicao.index + progresso

    val faltaParaProximo: Pair<RankPosition, Double>?
        get() = limiares.kilosParaProximo(melhorUmRM)
}

class RankMusculo(val musculo: Muscle, val pontuacao: Double?, val lpMedio: Int? = null) {
    val posicao: RankPosition? get() = pontuacao?.let { RankEngine.posicaoPorPontuacao(it) }
    val progresso: Double get() = pontuacao?.let { RankEngine.progressoPorPontuacao(it) } ?: 0.0
    val pontosOlympia: Int? get() = RankEngine.pontosAgregados(pontuacao)

    val lp: Int? get() = pontuacao?.let { s ->
        if (s >= 21) ((s - 21) * 99).roundToInt()
        else minOf(99, (RankEngine.progressoPorPontuacao(s) * 100).roundToInt())
    }
    val temDados: Boolean get() = pontuacao != null
}

class RankParte(val parte: BodyPart, val pontuacao: Double?, val lpMedio: Int? = null) {
    val posicao: RankPosition? get() = pontuacao?.let { RankEngine.posicaoPorPontuacao(it) }
    val progresso: Double get() = pontuacao?.let { RankEngine.progressoPorPontuacao(it) } ?: 0.0
    val pontosOlympia: Int? get() = RankEngine.pontosAgregados(pontuacao)

    val lp: Int? get() = pontuacao?.let { s ->
        if (s >= 21) ((s - 21) * 99).roundToInt()
        else minOf(99, (RankEngine.progressoPorPontuacao(s) * 100).roundToInt())
    }
    val temDados: Boolean get() = pontuacao != null
}

class Resumo(
    val perfil: Perfil,
    val exercicios: List<RankExercicio>,
    val musculos: List<RankMusculo>,
    val partes: List<RankParte>,
    val geral: Double?,
) {
    val posicaoGeral: RankPosition? get() = geral?.let { RankEngine.posicaoPorPontuacao(it) }
    val progressoGeral: Double get() = geral?.let { RankEngine.progressoPorPontuacao(it) } ?: 0.0
    val pontosGerais: Int? get() = RankEngine.pontosAgregados(geral)

    val lpGeral: Int? get() = geral?.let { g ->
        if (g >= 21) ((g - 21) * 99).roundToInt()
        else minOf(99, (RankEngine.progressoPorPontuacao(g) * 100).roundToInt())
    }

    fun porParte(parte: BodyPart): List<RankExercicio> =
        exercicios.filter { it.exercicio.parte == parte }.sortedByDescending { it.melhorUmRM }

    fun porId(id: String): RankExercicio? = exercicios.firstOrNull { it.exercicio.id == id }

    fun porMusculo(musculo: Muscle): RankMusculo? = musculos.firstOrNull { it.musculo == musculo }

    fun exerciciosDoMusculo(musculo: Muscle): List<RankExercicio> =
        exercicios.filter { it.exercicio.musculo == musculo }.sortedByDescending { it.melhorUmRM }

    companion object {
        fun calcular(perfil: Perfil, series: List<Serie>): Resumo {
            val ranks = ArrayList<RankExercicio>()
            for (entry in StandardsData.todos) {
                val minhas = series.filter { it.exercicioId == entry.id }
                if (minhas.isEmpty()) continue
                val acrescimo = perfil.pesoKg * entry.fracao
                val melhor = minhas.maxOf { RankEngine.umRM(it.pesoKg + acrescimo, it.reps) }
                val limiares = RankEngine.limiares(entry, perfil.sexo, perfil.pesoKg, perfil.idade)
                if (limiares.isEmpty) continue
                val guardada = minhas.filter { it.pontuacao != null }
                    .maxByOrNull { RankEngine.umRM(it.pesoKg + acrescimo, it.reps) }?.pontuacao
                val posicao = guardada?.let { RankEngine.posicaoPorPontuacao(it) } ?: limiares.posicao(melhor)
                val progresso = guardada?.let { RankEngine.progressoPorPontuacao(it) }
                    ?: limiares.progresso(melhor, posicao)
                ranks.add(
                    RankExercicio(
                        exercicio = entry,
                        melhorUmRM = melhor,
                        posicao = posicao,
                        progresso = progresso,
                        limiares = limiares,
                        ultimaData = minhas.maxOf { it.data },
                        pontuacaoFixa = guardada,
                    )
                )
            }

            val musculos = Muscle.entries.map { musculo ->
                val meus = ranks.filter { it.exercicio.musculo == musculo }
                val lps = meus.mapNotNull { it.lp }
                RankMusculo(
                    musculo,
                    RankEngine.media(meus.map { it.pontuacao }),
                    if (lps.isEmpty()) null else lps.average().roundToInt(),
                )
            }

            val partes = BodyPart.entries.filter { it != BodyPart.OUTROS }.map { parte ->
                val pontos = musculos.filter { it.musculo.grupo == parte }.mapNotNull { it.pontuacao }
                val meusRanks = musculos.filter { it.musculo.grupo == parte }
                val lpsParte = meusRanks.mapNotNull { it.lpMedio }
                RankParte(
                    parte,
                    RankEngine.media(pontos),
                    if (lpsParte.isEmpty()) null else lpsParte.average().roundToInt(),
                )
            }

            val geral = RankEngine.media(partes.mapNotNull { it.pontuacao })
            return Resumo(perfil, ranks, musculos, partes, geral)
        }
    }
}

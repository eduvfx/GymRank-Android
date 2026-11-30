package pt.ipleiria.gymrank.data

import pt.ipleiria.gymrank.engine.BodyPart
import pt.ipleiria.gymrank.engine.RankEngine
import pt.ipleiria.gymrank.engine.RankPosition
import pt.ipleiria.gymrank.engine.RankThresholds
import pt.ipleiria.gymrank.engine.StandardsData
import pt.ipleiria.gymrank.engine.StandardEntry

class RankExercicio(
    val exercicio: StandardEntry,
    val melhorUmRM: Double,
    val posicao: RankPosition,
    val progresso: Double,
    val limiares: RankThresholds,
    val ultimaData: Long?,
) {
    val pontosOlympia: Int
        get() = if (posicao.isOlympia) limiares.pontosOlympia(melhorUmRM) else 0

    val pontuacao: Double
        get() = if (posicao.isOlympia) 21 + maxOf(0, pontosOlympia - 1000) / 1000.0
        else posicao.index + progresso

    val faltaParaProximo: Pair<RankPosition, Double>?
        get() = limiares.kilosParaProximo(melhorUmRM)
}

class RankParte(val parte: BodyPart, val pontuacao: Double?) {
    val posicao: RankPosition? get() = pontuacao?.let { RankEngine.posicaoPorPontuacao(it) }
    val progresso: Double get() = pontuacao?.let { RankEngine.progressoPorPontuacao(it) } ?: 0.0
    val pontosOlympia: Int? get() = RankEngine.pontosAgregados(pontuacao)
    val temDados: Boolean get() = pontuacao != null
}

class Resumo(
    val perfil: Perfil,
    val exercicios: List<RankExercicio>,
    val partes: List<RankParte>,
    val geral: Double?,
) {
    val posicaoGeral: RankPosition? get() = geral?.let { RankEngine.posicaoPorPontuacao(it) }
    val progressoGeral: Double get() = geral?.let { RankEngine.progressoPorPontuacao(it) } ?: 0.0
    val pontosGerais: Int? get() = RankEngine.pontosAgregados(geral)

    fun porParte(parte: BodyPart): List<RankExercicio> =
        exercicios.filter { it.exercicio.parte == parte }.sortedByDescending { it.melhorUmRM }

    fun porId(id: String): RankExercicio? = exercicios.firstOrNull { it.exercicio.id == id }

    companion object {
        fun calcular(perfil: Perfil, series: List<Serie>): Resumo {
            val ranks = ArrayList<RankExercicio>()
            for (entry in StandardsData.todos) {
                val minhas = series.filter { it.exercicioId == entry.id }
                if (minhas.isEmpty()) continue
                val melhor = minhas.maxOf { RankEngine.umRM(it.pesoKg, it.reps) }
                val limiares = RankEngine.limiares(entry, perfil.sexo, perfil.pesoKg, perfil.idade)
                if (limiares.isEmpty) continue
                val posicao = limiares.posicao(melhor)
                ranks.add(
                    RankExercicio(
                        exercicio = entry,
                        melhorUmRM = melhor,
                        posicao = posicao,
                        progresso = limiares.progresso(melhor, posicao),
                        limiares = limiares,
                        ultimaData = minhas.maxOf { it.data },
                    )
                )
            }

            val partes = BodyPart.entries.map { parte ->
                val pontos = ranks.filter { it.exercicio.parte == parte }.map { it.pontuacao }
                RankParte(parte, RankEngine.media(pontos))
            }

            val geral = RankEngine.media(partes.mapNotNull { it.pontuacao })
            return Resumo(perfil, ranks, partes, geral)
        }
    }
}

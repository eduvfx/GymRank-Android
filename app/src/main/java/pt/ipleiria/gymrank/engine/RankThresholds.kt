package pt.ipleiria.gymrank.engine

import kotlin.math.ln
import kotlin.math.round
import kotlin.math.roundToInt

class RankThresholds(val cuts: DoubleArray) {

    val isEmpty: Boolean get() = cuts.size != RankPosition.TOTAL

    val olympiaEntry: Double get() = cuts.lastOrNull() ?: 0.0

    fun posicao(umRM: Double): RankPosition {
        if (isEmpty) return RankPosition(Rank.BRONZE, 1)
        var indice = 0
        cuts.forEachIndexed { i, corte -> if (umRM >= corte) indice = i }
        return RankPosition.de(indice)
    }

    fun progresso(umRM: Double, posicao: RankPosition): Double {
        if (isEmpty || posicao.isOlympia || posicao.index >= cuts.size - 1) return 0.0
        val baixo = cuts[posicao.index]
        val alto = cuts[posicao.index + 1]
        if (alto <= baixo) return 1.0
        return ((umRM - baixo) / (alto - baixo)).coerceIn(0.0, 1.0)
    }

    fun lpOlympia(umRM: Double): Int {
        if (olympiaEntry <= 0 || umRM <= olympiaEntry) return 0
        val razao = umRM / olympiaEntry
        return minOf(999, (99 * (ln(razao) / ln(2.0))).roundToInt())
    }

    fun pontosOlympia(umRM: Double): Int {
        if (olympiaEntry <= 0) return 0
        return maxOf(1000, (umRM / olympiaEntry * 1000).toInt())
    }

    fun pontuacao(umRM: Double): Double {
        val p = posicao(umRM)
        if (p.isOlympia) {
            val pontos = pontosOlympia(umRM).toDouble()
            return 21 + maxOf(0.0, (pontos - 1000) / 1000)
        }
        return p.index + progresso(umRM, p)
    }

    fun kilosParaProximo(umRM: Double): Pair<RankPosition, Double>? {
        val p = posicao(umRM)
        val seguinte = p.proximo ?: return null
        if (seguinte.index >= cuts.size) return null
        val falta = round((cuts[seguinte.index] - umRM) * 10) / 10
        return seguinte to maxOf(0.0, falta)
    }

    fun pontosParaProximoMarco(umRM: Double): Int {
        val pontos = pontosOlympia(umRM)
        val marco = (pontos / 1000 + 1) * 1000
        return marco - pontos
    }
}

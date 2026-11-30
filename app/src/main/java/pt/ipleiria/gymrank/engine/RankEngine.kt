package pt.ipleiria.gymrank.engine

import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.round

object RankEngine {

    fun fatorIdade(idade: Int): Double = when {
        idade < 18 -> 0.90
        idade in 18..24 -> 0.95
        idade in 25..34 -> 1.00
        idade in 35..44 -> 0.95
        idade in 45..54 -> 0.88
        idade in 55..64 -> 0.78
        else -> 0.65
    }

    fun fatorPeso(pesoKg: Double, sexo: Sex, exp: Double): Double {
        val referencia = if (sexo == Sex.MASCULINO) StandardsData.PESO_REFERENCIA_MASCULINO
        else StandardsData.PESO_REFERENCIA_FEMININO
        if (pesoKg <= 0 || referencia <= 0) return 1.0
        return (pesoKg / referencia).pow(exp)
    }

    fun fronteiras(entry: StandardEntry, sexo: Sex, pesoKg: Double, idade: Int): DoubleArray? {
        var base = if (sexo == Sex.MASCULINO) entry.male else entry.female
        if (base.any { it <= 0 }) base = entry.male
        if (base.size != 5 || base.any { it <= 0 }) return null
        val raw = doubleArrayOf(
            0.0, base[0], base[1], (base[1] + base[2]) / 2,
            base[2], (base[2] + base[3]) / 2, base[3], base[4]
        )
        val fator = fatorPeso(pesoKg, sexo, entry.exp) * fatorIdade(idade)
        return DoubleArray(raw.size) { round(raw[it] * fator * 10) / 10 }
    }

    fun limiares(entry: StandardEntry, sexo: Sex, pesoKg: Double, idade: Int): RankThresholds {
        val bounds = fronteiras(entry, sexo, pesoKg, idade) ?: return RankThresholds(DoubleArray(0))
        val cuts = ArrayList<Double>(RankPosition.TOTAL)
        for (rank in 0 until 7) {
            val baixo = bounds[rank]
            val alto = bounds[rank + 1]
            val passo = (alto - baixo) / 3
            for (divisao in 0 until 3) {
                cuts.add(round((baixo + passo * divisao) * 10) / 10)
            }
        }
        cuts.add(bounds[7])
        return RankThresholds(cuts.toDoubleArray())
    }

    fun umRM(pesoKg: Double, reps: Int): Double {
        if (reps <= 0) return 0.0
        if (reps == 1) return pesoKg
        return round(pesoKg * (1 + reps / 30.0) * 10) / 10
    }

    fun media(valores: List<Double>): Double? =
        if (valores.isEmpty()) null else valores.sum() / valores.size

    fun posicaoPorPontuacao(pontuacao: Double): RankPosition =
        if (pontuacao >= 21) RankPosition(Rank.OLYMPIA, 1)
        else RankPosition.de(floor(maxOf(0.0, pontuacao)).toInt())

    fun progressoPorPontuacao(pontuacao: Double): Double =
        if (pontuacao >= 21) 0.0 else (pontuacao - floor(pontuacao)).coerceIn(0.0, 1.0)

    fun pontosAgregados(pontuacao: Double?): Int? {
        if (pontuacao == null || pontuacao < 21) return null
        return (1000 + (pontuacao - 21) * 1000).toInt()
    }

    private val ancoras = listOf(
        0 to 0.0, 3 to 5.0, 6 to 20.0, 9 to 35.0, 12 to 50.0, 15 to 65.0, 18 to 80.0, 21 to 95.0
    )

    fun percentil(posicao: RankPosition, progresso: Double): Int {
        val valor = posicao.index + progresso.coerceIn(0.0, 1.0)
        if (posicao.isOlympia) return minOf(99, 95 + (4 * progresso.coerceIn(0.0, 1.0)).toInt())
        val seguinte = ancoras.firstOrNull { it.first > valor } ?: return 95
        val anterior = ancoras.last { it.first <= valor }
        val passo = (seguinte.first - anterior.first).toDouble()
        val fracao = if (passo > 0) (valor - anterior.first) / passo else 0.0
        val total = anterior.second + fracao * (seguinte.second - anterior.second)
        return round(total).toInt().coerceIn(0, 99)
    }
}

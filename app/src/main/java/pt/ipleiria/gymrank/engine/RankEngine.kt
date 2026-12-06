package pt.ipleiria.gymrank.engine

import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.round

object RankEngine {

    const val DESCONTO_RANKS = 0.9266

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
            base[2] + (base[3] - base[2]) * 0.69, base[3], (base[3] + base[4]) / 2, base[4]
        )
        val fator = fatorPeso(pesoKg, sexo, entry.exp) * fatorIdade(idade) * DESCONTO_RANKS
        val acrescimo = pesoKg * entry.fracao
        return DoubleArray(raw.size) { round((raw[it] * fator + acrescimo) * 10) / 10 }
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

    fun cargaTotal(adicional: Double, corporal: Double, fracao: Double): Double =
        maxOf(0.0, adicional) + maxOf(0.0, corporal) * maxOf(0.0, fracao)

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

        val distribuicao = listOf(
        100.000, 97.722, 95.881,
        93.035, 88.748, 82.850,
        75.325, 66.217, 56.694,
        47.464, 38.535, 31.165,
        25.051, 17.980, 12.760,
        8.877, 4.613, 2.417,
        1.203, 0.410, 0.120,
        0.038,
    )

    fun percentil(posicao: RankPosition, progresso: Double): Double {
        val indice = posicao.index.coerceIn(0, distribuicao.size - 1)
        val atual = distribuicao[indice]
        if (indice + 1 >= distribuicao.size) return atual
        val seguinte = distribuicao[indice + 1]
        val fracao = progresso.coerceIn(0.0, 1.0)
        return atual + (seguinte - atual) * fracao
    }

    fun percentilTexto(valor: Double): String = when {
        valor >= 10 -> "%.0f".format(valor)
        valor >= 1 -> "%.1f".format(valor)
        else -> "%.2f".format(valor)
    }
}

object Estimados {
    val slugs = setOf(
        "incline-iso-lateral-press",
        "single-leg-extension",
        "single-leg-lying-curl",
        "single-leg-seated-curl",
        "cable-wrist-curl",
    )

    fun contem(slug: String) = slug in slugs
}

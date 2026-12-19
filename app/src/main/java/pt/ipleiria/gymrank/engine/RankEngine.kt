package pt.ipleiria.gymrank.engine

import pt.ipleiria.gymrank.data.Perfil

import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.round

object RankEngine {

    const val DESCONTO_RANKS = 0.9226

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

    fun nota(entry: StandardEntry, perfil: Perfil, pesoKg: Double, reps: Int): Double? {
        val lim = limiares(entry, perfil.sexo, perfil.pesoKg, perfil.idade)
        if (lim.isEmpty) return null
        val um = umRM(pesoKg + perfil.pesoKg * entry.fracao, reps)
        val pos = lim.posicao(um)
        return if (pos.isOlympia) 21 + lim.lpOlympia(um) / 99.0 else pos.index + lim.progresso(um, pos)
}

}
object Estimados {
    val slugs = setOf(
        "incline-iso-lateral-press",
        "single-leg-extension",
        "single-leg-lying-curl",
        "single-leg-seated-curl",
        "cable-wrist-curl",
        "cable-reverse-wrist-curl",
        "low-cable-crossover",
        "hack-squat-calf-raise",
        "neutral-grip-lat-pulldown",
        "machine-hammer-curl",
        "neutral-grip-machine-row",
        "cable-forearm-supination",
        "cable-forearm-pronation",
    )

    fun contem(slug: String) = slug in slugs
}

object PostoMundial {
    private val tabelas: Map<String, Pair<List<Pair<Double, Double>>, List<Pair<Double, Double>>>> = mapOf(
        "bench-press" to (
            listOf(1.0 to 2345849.0, 1.1 to 2207292.0, 1.2 to 2026135.0, 1.3 to 1800394.0,
                   1.4 to 1545741.0, 1.5 to 1279403.0, 1.6 to 1013397.0, 1.7 to 775294.0,
                   1.8 to 573622.0, 1.9 to 414262.0, 2.0 to 296721.0, 2.1 to 206606.0,
                   2.2 to 144919.0, 2.4 to 70987.0) to
            listOf(1.2 to 1409.0, 1.4 to 1084.0, 1.6 to 705.0, 1.8 to 399.0,
                   2.0 to 224.0, 2.2 to 118.0, 2.4 to 60.0, 2.6 to 15.0, 2.8 to 4.0)
        ),
        "squat" to (
            listOf(1.0 to 791655.0, 1.2 to 779358.0, 1.4 to 755057.0, 1.6 to 710241.0,
                   1.8 to 635722.0, 2.0 to 527424.0, 2.2 to 393112.0, 2.4 to 259919.0,
                   2.6 to 151388.0, 2.8 to 77603.0, 3.0 to 35151.0, 3.2 to 14120.0) to
            listOf(1.0 to 1024.0, 1.2 to 1017.0, 1.4 to 1002.0, 1.6 to 974.0,
                   1.8 to 921.0, 2.0 to 807.0, 2.2 to 642.0, 2.4 to 440.0,
                   2.6 to 272.0, 2.8 to 146.0, 3.0 to 82.0, 3.2 to 37.0)
        ),
        "deadlift" to (
            listOf(1.0 to 949375.0, 1.2 to 943701.0, 1.4 to 931798.0, 1.6 to 908718.0,
                   1.8 to 866579.0, 2.0 to 797324.0, 2.2 to 693575.0, 2.4 to 560083.0,
                   2.6 to 410668.0, 2.8 to 272799.0, 3.0 to 164098.0, 3.2 to 88198.0) to
            listOf(1.0 to 1176.0, 1.2 to 1172.0, 1.4 to 1167.0, 1.6 to 1159.0,
                   1.8 to 1145.0, 2.0 to 1099.0, 2.2 to 999.0, 2.4 to 869.0,
                   2.6 to 686.0, 2.8 to 487.0, 3.0 to 300.0, 3.2 to 183.0)
        ),
    )

    fun tem(chave: String) = tabelas.containsKey(chave)

    private fun interpolar(tabela: List<Pair<Double, Double>>, razao: Double): Double {
        if (tabela.isEmpty()) return 0.0
        if (razao <= tabela.first().first) return tabela.first().second
        if (razao >= tabela.last().first) {
            val (rx, ry) = tabela.last()
            val (px, py) = tabela[tabela.size - 2]
            val declive = (ln(ry) - ln(py)) / (rx - px)
            return maxOf(1.0, exp(ln(ry) + declive * (razao - rx)))
        }
        for (i in 0 until tabela.size - 1) {
            val (x0, y0) = tabela[i]
            val (x1, y1) = tabela[i + 1]
            if (razao in x0..x1) {
                val t = (razao - x0) / (x1 - x0)
                return exp(ln(y0) + t * (ln(y1) - ln(y0)))
            }
        }
        return tabela.last().second
    }

    fun posto(chave: String, umRM: Double, pesoKg: Double): Pair<Int, Int>? {
        val tabela = tabelas[chave] ?: return null
        if (pesoKg <= 0 || umRM <= 0) return null
        val razao = umRM / pesoKg
        return interpolar(tabela.second, razao).roundToInt() to interpolar(tabela.first, razao).roundToInt()
    }


}

package pt.ipleiria.gymrank.data

import pt.ipleiria.gymrank.engine.Rank
import java.util.Calendar

data class EvolucaoDia(val dia: Long, val pontuacao: Double)

data class ContagemRank(val rank: Rank, val quantidade: Int)

object Progresso {

    fun lp(progresso: Double): Int = (progresso * 100).toInt().coerceIn(0, 99)

    fun diasComTreino(series: List<Serie>): Set<Long> {
        val calendario = Calendar.getInstance()
        return series.map { serie ->
            calendario.timeInMillis = serie.data
            calendario.set(Calendar.HOUR_OF_DAY, 0)
            calendario.set(Calendar.MINUTE, 0)
            calendario.set(Calendar.SECOND, 0)
            calendario.set(Calendar.MILLISECOND, 0)
            calendario.timeInMillis
        }.toSet()
    }

    private fun diaDe(momento: Long): Long {
        val calendario = Calendar.getInstance()
        calendario.timeInMillis = momento
        calendario.set(Calendar.HOUR_OF_DAY, 0)
        calendario.set(Calendar.MINUTE, 0)
        calendario.set(Calendar.SECOND, 0)
        calendario.set(Calendar.MILLISECOND, 0)
        return calendario.timeInMillis
    }

    fun streak(series: List<Serie>): Int {
        val dias = diasComTreino(series).sorted()
        val ultimo = dias.lastOrNull() ?: return 0
        val hoje = diaDe(System.currentTimeMillis())
        val desdeUltimo = ((hoje - ultimo) / 86400000L).toInt()
        if (desdeUltimo >= 3) return 0

        var corrente = 1
        var anterior = ultimo
        for (dia in dias.dropLast(1).reversed()) {
            val salto = ((anterior - dia) / 86400000L).toInt()
            if (salto == 1) {
                corrente += 1
                anterior = dia
            } else {
                break
            }
        }
        return corrente
    }

    fun treinouHoje(series: List<Serie>): Boolean =
        diasComTreino(series).contains(diaDe(System.currentTimeMillis()))

    fun evolucao(perfil: Perfil, series: List<Serie>): List<EvolucaoDia> {
        val dias = diasComTreino(series).sorted()
        if (dias.isEmpty()) return emptyList()
        val resultado = ArrayList<EvolucaoDia>()
        val acumuladas = ArrayList<Serie>()
        for (dia in dias) {
            acumuladas.addAll(series.filter { diaDe(it.data) == dia })
            val resumo = Resumo.calcular(perfil, acumuladas.toList())
            resumo.geral?.let { resultado.add(EvolucaoDia(dia, it)) }
        }
        return resultado
    }

    fun contagemPorRank(resumo: Resumo): List<ContagemRank> =
        Rank.entries.map { rank ->
            ContagemRank(rank, resumo.exercicios.count { it.posicao.rank == rank })
        }
}

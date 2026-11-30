package pt.ipleiria.gymrank.engine

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class RankPosition(val rank: Rank, val division: Int) : Comparable<RankPosition> {

    val index: Int
        get() = if (rank == Rank.OLYMPIA) TOTAL - 1 else rank.ordinal * 3 + (division - 1)

    val nome: String
        get() = if (rank == Rank.OLYMPIA) "Olympia" else "${rank.titulo} $division"

    val isOlympia: Boolean get() = rank == Rank.OLYMPIA

    val cor: Color get() = rank.cor

    override fun compareTo(other: RankPosition): Int = index.compareTo(other.index)

    val proximo: RankPosition?
        get() = if (index + 1 < TOTAL) de(index + 1) else null

    companion object {
        const val TOTAL = 22

        fun de(index: Int): RankPosition {
            val i = index.coerceIn(0, TOTAL - 1)
            if (i >= 21) return RankPosition(Rank.OLYMPIA, 1)
            return RankPosition(Rank.entries[i / 3], i % 3 + 1)
        }
    }
}

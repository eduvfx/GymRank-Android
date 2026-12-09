package pt.ipleiria.gymrank.data

data class SessaoAtiva(
    val rotinaId: String,
    val nome: String,
    val inicio: Long,
    val descansoTotal: Int = 90,
    val descansoFim: Long = 0L,
    val registos: List<Serie> = emptyList(),
    val extras: List<String> = emptyList(),
    val removidos: List<String> = emptyList(),
) {
    fun descansoRestante(agora: Long = System.currentTimeMillis()): Int =
        if (descansoFim <= agora) 0 else ((descansoFim - agora) / 1000).toInt() + 1

    fun decorrido(agora: Long = System.currentTimeMillis()): Int =
        ((agora - inicio) / 1000).toInt().coerceAtLeast(0)
}

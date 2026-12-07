package pt.ipleiria.gymrank.data

import pt.ipleiria.gymrank.engine.Sex

data class Perfil(
    val idade: Int,
    val pesoKg: Double,
    val alturaCm: Double,
    val sexo: Sex,
    val descansoSegundos: Int = 90,
) {
    val completo: Boolean get() = idade > 0 && pesoKg > 0
}

data class Serie(
    val exercicioId: String,
    val pesoKg: Double,
    val reps: Int,
    val data: Long,
    val pontuacao: Double? = null,
)

data class AlvoExercicio(
    val id: String,
    val series: Int = 3,
    val reps: Int = 8,
)

data class Rotina(
    val id: String,
    val nome: String,
    val alvos: List<AlvoExercicio> = emptyList(),
) {
    val exercicios: List<String> get() = alvos.map { it.id }
    val totalSeries: Int get() = alvos.sumOf { it.series }
    fun alvo(id: String): AlvoExercicio = alvos.firstOrNull { it.id == id } ?: AlvoExercicio(id)
}

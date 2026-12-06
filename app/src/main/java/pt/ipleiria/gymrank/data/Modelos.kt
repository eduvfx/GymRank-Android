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

data class Rotina(
    val id: String,
    val nome: String,
    val exercicios: List<String> = emptyList(),
)

package pt.ipleiria.gymrank.data

import pt.ipleiria.gymrank.engine.StandardEntry
import pt.ipleiria.gymrank.engine.StandardsData

object Foto {

    private val sinonimos = mapOf(
        "bench" to listOf("bench-press", "dumbbell-bench-press", "incline-bench-press"),
        "barbell" to listOf("bench-press", "barbell-curl", "deadlift", "squat"),
        "dumbbell" to listOf("dumbbell-curl", "dumbbell-bench-press", "dumbbell-shoulder-press"),
        "cable" to listOf("seated-cable-row", "tricep-pushdown", "lat-pulldown"),
        "machine" to listOf("sled-leg-press", "leg-extension", "machine-calf-raise", "lat-pulldown"),
        "leg" to listOf("sled-leg-press", "leg-extension", "lying-leg-curl", "squat", "front-squat"),
        "arm" to listOf("barbell-curl", "dumbbell-curl", "hammer-curl"),
        "curl" to listOf("barbell-curl", "dumbbell-curl", "hammer-curl"),
        "row" to listOf("bent-over-row", "seated-cable-row"),
        "pulldown" to listOf("lat-pulldown"),
        "press" to listOf("bench-press", "shoulder-press", "sled-leg-press"),
        "squat" to listOf("squat", "front-squat"),
        "deadlift" to listOf("deadlift", "romanian-deadlift"),
        "calf" to listOf("machine-calf-raise"),
        "shoulder" to listOf("shoulder-press", "dumbbell-lateral-raise"),
        "chest" to listOf("bench-press", "dumbbell-bench-press", "incline-bench-press"),
        "fitness" to listOf("bench-press", "squat", "deadlift"),
        "gym" to listOf("bench-press", "lat-pulldown", "sled-leg-press"),
        "chest press" to listOf("chest-press"),
        "pec" to listOf("pec-deck", "chest-press"),
        "pectoral" to listOf("pec-deck", "chest-press", "cable-crossover"),
        "butterfly" to listOf("pec-deck"),
        "leg press" to listOf("sled-leg-press", "horizontal-leg-press"),
        "hack" to listOf("hack-squat"),
        "extension" to listOf("leg-extension"),
        "curl" to listOf("barbell-curl", "dumbbell-curl", "hammer-curl", "lying-leg-curl"),
    )

    fun sugerir(etiquetas: List<String>, maximo: Int = 3): List<StandardEntry> {
        val pontos = HashMap<String, Int>()
        etiquetas.forEach { etiqueta ->
            val texto = etiqueta.lowercase()
            sinonimos.forEach { (chave, ids) ->
                if (texto.contains(chave)) {
                    ids.forEach { id -> pontos[id] = (pontos[id] ?: 0) + 2 }
                }
            }
            StandardsData.todos.forEach { entry ->
                val nome = entry.nome.lowercase()
                val palavras = nome.split(" ").filter { it.length > 3 }
                val acertos = palavras.count { texto.contains(it) }
                if (acertos > 0) pontos[entry.id] = (pontos[entry.id] ?: 0) + acertos * 3
            }
        }
        if (pontos.isEmpty()) return StandardsData.todos.take(maximo)
        return pontos.entries
            .sortedByDescending { it.value }
            .mapNotNull { StandardsData.porId(it.key) }
            .take(maximo)
    }
}

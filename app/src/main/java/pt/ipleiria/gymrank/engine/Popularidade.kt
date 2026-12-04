package pt.ipleiria.gymrank.engine

object Popularidade {
    private val ordem = listOf(
        "bench-press",
        "lat-pulldown",
        "barbell-curl",
        "dumbbell-curl",
        "shoulder-press",
        "bent-over-row",
        "tricep-pushdown",
        "romanian-deadlift",
        "incline-bench-press",
        "dumbbell-bench-press",
        "leg-extension",
        "seated-cable-row",
        "dumbbell-shoulder-press",
        "dumbbell-lateral-raise",
        "hammer-curl",
        "lying-leg-curl",
        "sled-leg-press",
        "machine-calf-raise",
        "hip-thrust",
        "front-squat",
        "squat",
        "cable-crunch",
        "russian-twist",
        "reverse-fly",
        "barbell-shrug",
        "lying-tricep-extension",
        "abductor-machine",
        "adductor-machine",
        "pec-deck",
        "t-bar-row",
        "preacher-curl",
        "skull-crusher",
        "hack-squat",
        "machine-shoulder-press",
        "face-pull",
        "seated-leg-curl",
        "bulgarian-split-squat",
        "arnold-press",
        "pendlay-row",
        "chest-supported-row",
        "close-grip-bench-press",
        "sumo-deadlift",
    )

    private val posicao = ordem.withIndex().associate { it.value to it.index }

    fun ordenar(todos: List<StandardEntry>): List<StandardEntry> =
        todos.sortedBy { posicao[it.id] ?: Int.MAX_VALUE }
}

package pt.ipleiria.gymrank.engine

object Popularidade {
    private val ordem = listOf(
        "bench-press", "squat", "deadlift", "shoulder-press",
        "dumbbell-bench-press", "dumbbell-curl", "sled-leg-press", "barbell-curl",
        "incline-bench-press", "bent-over-row", "pendlay-row", "front-squat",
        "hex-bar-deadlift", "hip-thrust", "romanian-deadlift", "sumo-deadlift",
        "clean-and-jerk", "ez-bar-curl", "lying-tricep-extension", "skull-crusher",
        "close-grip-bench-press", "snatch", "preacher-curl", "seated-shoulder-press",
        "barbell-shrug", "t-bar-row", "push-press", "smith-machine-bench-press",
        "decline-bench-press", "cable-crunch", "russian-twist", "dumbbell-shoulder-press",
        "arnold-press", "dumbbell-lateral-raise", "dumbbell-row", "hammer-curl",
        "bulgarian-split-squat", "goblet-squat", "dumbbell-fly", "face-pull",
        "pec-deck", "reverse-fly", "leg-extension", "horizontal-leg-press",
        "chest-press", "hack-squat", "machine-shoulder-press", "machine-chest-fly",
        "seated-leg-curl", "lying-leg-curl", "machine-calf-raise", "abductor-machine",
        "adductor-machine", "lat-pulldown", "tricep-pushdown", "seated-cable-row",
        "chest-supported-row",
    )

    private val posicao = ordem.withIndex().associate { it.value to it.index }

    fun ordenar(todos: List<StandardEntry>): List<StandardEntry> =
        todos.sortedBy { posicao[it.id] ?: Int.MAX_VALUE }
}

package pt.ipleiria.gymrank.engine

object Popularidade {
    private val ordem = listOf(
        "bench-press", "floor-press", "squat", "box-squat",
        "overhead-squat", "smith-machine-squat", "walking-lunge", "zercher-squat",
        "deadlift", "back-extension", "shoulder-press", "pull-ups",
        "dumbbell-bench-press", "dumbbell-curl", "concentration-curl", "incline-dumbbell-curl",
        "sled-leg-press", "single-leg-press", "barbell-curl", "cable-curl",
        "spider-curl", "incline-bench-press", "incline-dumbbell-fly", "bent-over-row",
        "pendlay-row", "front-squat", "hex-bar-deadlift", "hip-thrust",
        "cable-pull-through", "reverse-lunge", "romanian-deadlift", "good-morning",
        "sumo-deadlift", "clean-and-jerk", "ez-bar-curl", "lying-tricep-extension",
        "dumbbell-tricep-extension", "skull-crusher", "close-grip-bench-press", "snatch",
        "preacher-curl", "seated-shoulder-press", "barbell-shrug", "machine-shrug",
        "t-bar-row", "push-press", "smith-machine-bench-press", "decline-bench-press",
        "dips", "chin-ups", "cable-crunch", "russian-twist",
        "dumbbell-shoulder-press", "arnold-press", "front-raise", "dumbbell-lateral-raise",
        "cable-lateral-raise", "upright-row", "dumbbell-row", "hammer-curl",
        "reverse-curl", "wrist-curl", "zottman-curl", "bulgarian-split-squat",
        "goblet-squat", "dumbbell-fly", "cable-crossover", "face-pull",
        "pec-deck", "reverse-fly", "dumbbell-shrug", "leg-extension",
        "chest-press", "hack-squat", "machine-shoulder-press", "seated-leg-curl",
        "lying-leg-curl", "machine-calf-raise", "seated-calf-raise", "abductor-machine",
        "adductor-machine", "lat-pulldown", "close-grip-lat-pulldown", "dumbbell-pullover",
        "straight-arm-pulldown", "tricep-pushdown", "cable-kickback", "seated-cable-row",
        "chest-supported-row",
    )

    private val posicao = ordem.withIndex().associate { it.value to it.index }

    fun ordenar(todos: List<StandardEntry>): List<StandardEntry> =
        todos.sortedBy { posicao[it.id] ?: Int.MAX_VALUE }
}

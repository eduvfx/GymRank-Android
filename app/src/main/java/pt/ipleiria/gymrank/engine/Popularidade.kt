package pt.ipleiria.gymrank.engine

object Popularidade {
    private val ordem = listOf(
        "bench-press", "floor-press", "squat", "box-squat",
        "overhead-squat", "paused-squat", "smith-machine-squat", "sumo-squat",
        "walking-lunge", "zercher-squat", "deadlift", "back-extension",
        "deficit-deadlift", "rack-pull", "shoulder-press", "behind-the-neck-press",
        "pull-ups", "dumbbell-bench-press", "dumbbell-curl", "concentration-curl",
        "incline-dumbbell-curl", "seated-dumbbell-curl", "sled-leg-press", "single-leg-press",
        "barbell-curl", "cable-curl", "cheat-curl", "spider-curl",
        "strict-curl", "incline-bench-press", "incline-dumbbell-fly", "incline-dumbbell-press",
        "bent-over-row", "pendlay-row", "reverse-grip-bent-over-row", "front-squat",
        "hex-bar-deadlift", "hip-thrust", "cable-pull-through", "glute-kickback",
        "reverse-lunge", "romanian-deadlift", "good-morning", "stiff-leg-deadlift",
        "sumo-deadlift", "clean-and-jerk", "ez-bar-curl", "lying-tricep-extension",
        "dumbbell-tricep-extension", "overhead-cable-tricep-extension", "skull-crusher", "close-grip-bench-press",
        "snatch", "preacher-curl", "seated-shoulder-press", "barbell-shrug",
        "machine-shrug", "t-bar-row", "push-press", "smith-machine-bench-press",
        "decline-bench-press", "dips", "chin-ups", "cable-crunch",
        "russian-twist", "dumbbell-shoulder-press", "arnold-press", "front-raise",
        "dumbbell-lateral-raise", "cable-lateral-raise", "upright-row", "cable-upright-row",
        "dumbbell-row", "hammer-curl", "cable-hammer-curl", "reverse-curl",
        "wrist-curl", "zottman-curl", "bulgarian-split-squat", "goblet-squat",
        "dumbbell-fly", "cable-crossover", "face-pull", "pec-deck",
        "reverse-fly", "dumbbell-shrug", "machine-reverse-fly", "rear-delt-fly",
        "leg-extension", "chest-press", "hack-squat", "machine-shoulder-press",
        "seated-leg-curl", "lying-leg-curl", "machine-calf-raise", "leg-press-calf-raise",
        "seated-calf-raise", "abductor-machine", "adductor-machine", "lat-pulldown",
        "close-grip-lat-pulldown", "dumbbell-pullover", "reverse-grip-lat-pulldown", "straight-arm-pulldown",
        "barbell-pullover", "tricep-pushdown", "cable-kickback", "seated-cable-row",
        "cable-row", "chest-supported-row",
    )

    private val posicao = ordem.withIndex().associate { it.value to it.index }

    fun ordenar(todos: List<StandardEntry>): List<StandardEntry> =
        todos.sortedBy { posicao[it.id] ?: Int.MAX_VALUE }
}

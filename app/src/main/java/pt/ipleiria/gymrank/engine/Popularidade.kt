package pt.ipleiria.gymrank.engine

object Popularidade {
    private val ordem = listOf(
        "bench-press", "floor-press", "spoto-press", "wide-grip-bench-press",
        "squat", "barbell-lunge", "box-squat", "overhead-squat",
        "paused-squat", "smith-machine-squat", "split-squat", "sumo-squat",
        "thruster", "walking-lunge", "zercher-squat", "deadlift",
        "dumbbell-split-squat", "back-extension", "deficit-deadlift", "dumbbell-deadlift",
        "dumbbell-snatch", "hang-clean", "hang-power-clean", "hang-snatch",
        "muscle-snatch", "rack-pull", "machine-back-extension", "shoulder-press",
        "behind-the-neck-press", "dumbbell-clean-and-press", "landmine-press", "one-arm-landmine-press",
        "push-jerk", "split-jerk", "pull-ups", "dumbbell-bench-press",
        "dumbbell-curl", "concentration-curl", "incline-dumbbell-curl", "seated-dumbbell-curl",
        "sled-leg-press", "single-leg-press", "barbell-curl", "cable-curl",
        "cheat-curl", "machine-bicep-curl", "spider-curl", "strict-curl",
        "incline-dumbbell-bench-press", "incline-bench-press", "incline-dumbbell-fly", "incline-dumbbell-press",
        "bent-over-row", "bench-pull", "dumbbell-bench-pull", "pendlay-row",
        "renegade-row", "reverse-grip-bent-over-row", "front-squat", "dumbbell-front-squat",
        "hex-bar-deadlift", "hip-thrust", "barbell-glute-bridge", "cable-pull-through",
        "glute-kickback", "reverse-lunge", "romanian-deadlift", "dumbbell-romanian-deadlift",
        "good-morning", "single-leg-romanian-deadlift", "stiff-leg-deadlift", "power-clean",
        "military-press", "sumo-deadlift", "clean-and-jerk", "ez-bar-curl",
        "lying-tricep-extension", "dumbbell-tricep-extension", "overhead-cable-tricep-extension", "seated-dumbbell-tricep-extension",
        "skull-crusher", "close-grip-bench-press", "snatch", "preacher-curl",
        "one-arm-dumbbell-preacher-curl", "seated-shoulder-press", "barbell-shrug", "behind-the-back-barbell-shrug",
        "machine-shrug", "t-bar-row", "clean", "push-press",
        "dumbbell-push-press", "smith-machine-bench-press", "decline-bench-press", "dips",
        "seated-dip-machine", "chin-ups", "cable-crunch", "russian-twist",
        "dumbbell-side-bend", "machine-seated-crunch", "dumbbell-shoulder-press", "arnold-press",
        "front-raise", "dumbbell-lateral-raise", "barbell-front-raise", "cable-lateral-raise",
        "upright-row", "cable-upright-row", "dumbbell-row", "dumbbell-upright-row",
        "hammer-curl", "cable-hammer-curl", "incline-hammer-curl", "reverse-curl",
        "wrist-curl", "zottman-curl", "dumbbell-wrist-curl", "seated-dumbbell-shoulder-press",
        "dumbbell-bulgarian-split-squat", "bulgarian-split-squat", "goblet-squat", "dumbbell-fly",
        "cable-crossover", "face-pull", "pec-deck", "reverse-fly",
        "cable-external-rotation", "cable-reverse-fly", "dumbbell-face-pull", "dumbbell-shrug",
        "machine-reverse-fly", "rear-delt-fly", "leg-extension", "horizontal-leg-press",
        "chest-press", "hack-squat", "machine-shoulder-press", "seated-leg-curl",
        "lying-leg-curl", "machine-calf-raise", "barbell-calf-raise", "donkey-calf-raise",
        "dumbbell-calf-raise", "leg-press-calf-raise", "seated-calf-raise", "standing-calf-raise",
        "abductor-machine", "adductor-machine", "lat-pulldown", "close-grip-lat-pulldown",
        "dumbbell-pullover", "one-arm-lat-pulldown", "reverse-grip-lat-pulldown", "straight-arm-pulldown",
        "barbell-pullover", "tricep-pushdown", "bent-arm-barbell-pullover", "cable-kickback",
        "tricep-kickback", "seated-cable-row", "cable-row", "chest-supported-row",
        "one-arm-seated-cable-row",
    )

    private val posicao = ordem.withIndex().associate { it.value to it.index }

    fun ordenar(todos: List<StandardEntry>): List<StandardEntry> =
        todos.sortedBy { posicao[it.id] ?: Int.MAX_VALUE }
}

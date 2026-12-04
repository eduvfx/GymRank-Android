package pt.ipleiria.gymrank.engine

data class StandardEntry(
    val id: String,
    val nome: String,
    val parte: BodyPart,
    val musculo: Muscle,
    val exp: Double,
    val male: DoubleArray,
    val female: DoubleArray,
)

object StandardsData {
    const val PESO_REFERENCIA_MASCULINO = 72.0
    const val PESO_REFERENCIA_FEMININO = 68.0

    val todos: List<StandardEntry> = listOf(
        StandardEntry("bench-press", "Bench Press", BodyPart.CHEST, Muscle.LOWER_CHEST, 0.222, doubleArrayOf(49.0, 70.0, 96.0, 127.0, 160.0), doubleArrayOf(19.0, 33.0, 51.0, 72.0, 97.0)),
        StandardEntry("dumbbell-bench-press", "Dumbbell Bench Press", BodyPart.CHEST, Muscle.LOWER_CHEST, 0.225, doubleArrayOf(17.0, 26.0, 38.0, 53.0, 69.0), doubleArrayOf(7.0, 13.0, 20.0, 30.0, 40.0)),
        StandardEntry("incline-bench-press", "Incline Bench Press", BodyPart.CHEST, Muscle.UPPER_CHEST, 0.235, doubleArrayOf(43.0, 63.0, 86.0, 114.0, 144.0), doubleArrayOf(15.0, 27.0, 43.0, 63.0, 85.0)),
        StandardEntry("pec-deck", "Pec Deck", BodyPart.CHEST, Muscle.LOWER_CHEST, 0.225, doubleArrayOf(37.0, 58.0, 85.0, 118.0, 154.0), doubleArrayOf(13.0, 24.0, 40.0, 59.0, 80.0)),
        StandardEntry("barbell-shrug", "Barbell Shrug", BodyPart.BACK, Muscle.TRAPS, 0.917, doubleArrayOf(76.0, 107.0, 146.0, 192.0, 240.0), doubleArrayOf(39.0, 60.0, 86.0, 118.0, 152.0)),
        StandardEntry("bent-over-row", "Bent Over Row", BodyPart.BACK, Muscle.LATS, 0.994, doubleArrayOf(43.0, 62.0, 87.0, 116.0, 147.0), doubleArrayOf(24.0, 34.0, 48.0, 64.0, 82.0)),
        StandardEntry("chest-supported-row", "Chest Supported Row", BodyPart.BACK, Muscle.UPPER_BACK, 0.196, doubleArrayOf(12.0, 22.0, 35.0, 52.0, 71.0), doubleArrayOf(7.0, 13.0, 21.0, 31.0, 42.0)),
        StandardEntry("deadlift", "Deadlift", BodyPart.BACK, Muscle.LOWER_BACK, 0.917, doubleArrayOf(80.0, 113.0, 154.0, 202.0, 253.0), doubleArrayOf(41.0, 63.0, 91.0, 124.0, 160.0)),
        StandardEntry("lat-pulldown", "Lat Pulldown", BodyPart.BACK, Muscle.LATS, 0.696, doubleArrayOf(42.0, 60.0, 82.0, 107.0, 134.0), doubleArrayOf(23.0, 34.0, 47.0, 63.0, 80.0)),
        StandardEntry("pendlay-row", "Pendlay Row", BodyPart.BACK, Muscle.LATS, 0.994, doubleArrayOf(49.0, 68.0, 92.0, 119.0, 148.0), doubleArrayOf(26.0, 38.0, 53.0, 70.0, 89.0)),
        StandardEntry("seated-cable-row", "Seated Cable Row", BodyPart.BACK, Muscle.UPPER_BACK, 0.196, doubleArrayOf(41.0, 60.0, 84.0, 112.0, 142.0), doubleArrayOf(22.0, 33.0, 48.0, 65.0, 84.0)),
        StandardEntry("t-bar-row", "T-Bar Row", BodyPart.BACK, Muscle.UPPER_BACK, 0.994, doubleArrayOf(33.0, 54.0, 81.0, 113.0, 148.0), doubleArrayOf(15.0, 28.0, 44.0, 65.0, 88.0)),
        StandardEntry("arnold-press", "Arnold Press", BodyPart.SHOULDERS, Muscle.FRONT_DELT, 0.237, doubleArrayOf(9.0, 16.0, 24.0, 34.0, 45.0), doubleArrayOf(6.0, 9.0, 12.0, 17.0, 22.0)),
        StandardEntry("dumbbell-lateral-raise", "Dumbbell Lateral Raise", BodyPart.SHOULDERS, Muscle.SIDE_DELT, 0.219, doubleArrayOf(4.0, 9.0, 16.0, 24.0, 34.0), doubleArrayOf(2.0, 5.0, 9.0, 13.0, 19.0)),
        StandardEntry("dumbbell-shoulder-press", "Dumbbell Shoulder Press", BodyPart.SHOULDERS, Muscle.FRONT_DELT, 0.237, doubleArrayOf(13.0, 21.0, 30.0, 42.0, 55.0), doubleArrayOf(7.0, 12.0, 17.0, 23.0, 31.0)),
        StandardEntry("face-pull", "Face Pull", BodyPart.SHOULDERS, Muscle.REAR_DELT, 0.219, doubleArrayOf(14.0, 27.0, 45.0, 68.0, 95.0), doubleArrayOf(11.0, 20.0, 33.0, 49.0, 68.0)),
        StandardEntry("machine-shoulder-press", "Machine Shoulder Press", BodyPart.SHOULDERS, Muscle.FRONT_DELT, 0.224, doubleArrayOf(25.0, 45.0, 73.0, 108.0, 148.0), doubleArrayOf(8.0, 18.0, 31.0, 49.0, 70.0)),
        StandardEntry("reverse-fly", "Reverse Fly", BodyPart.SHOULDERS, Muscle.REAR_DELT, 0.219, doubleArrayOf(2.0, 5.0, 9.0, 13.0, 19.0), doubleArrayOf(1.0, 3.0, 5.0, 7.0, 10.0)),
        StandardEntry("shoulder-press", "Shoulder Press", BodyPart.SHOULDERS, Muscle.FRONT_DELT, 0.224, doubleArrayOf(29.0, 44.0, 62.0, 84.0, 107.0), doubleArrayOf(16.0, 24.0, 34.0, 47.0, 59.0)),
        StandardEntry("barbell-curl", "Barbell Curl", BodyPart.ARMS, Muscle.BICEPS, 0.202, doubleArrayOf(19.0, 30.0, 45.0, 62.0, 82.0), doubleArrayOf(11.0, 17.0, 25.0, 34.0, 46.0)),
        StandardEntry("close-grip-bench-press", "Close Grip Bench Press", BodyPart.ARMS, Muscle.TRICEPS, 0.222, doubleArrayOf(49.0, 69.0, 93.0, 122.0, 152.0), doubleArrayOf(21.0, 34.0, 50.0, 70.0, 92.0)),
        StandardEntry("dumbbell-curl", "Dumbbell Curl", BodyPart.ARMS, Muscle.BICEPS, 0.198, doubleArrayOf(7.0, 13.0, 21.0, 31.0, 42.0), doubleArrayOf(4.0, 7.0, 12.0, 18.0, 25.0)),
        StandardEntry("hammer-curl", "Hammer Curl", BodyPart.ARMS, Muscle.FOREARM, 0.234, doubleArrayOf(9.0, 15.0, 23.0, 32.0, 43.0), doubleArrayOf(5.0, 8.0, 12.0, 18.0, 23.0)),
        StandardEntry("lying-tricep-extension", "Lying Tricep Extension", BodyPart.ARMS, Muscle.TRICEPS, 1.199, doubleArrayOf(15.0, 27.0, 43.0, 63.0, 86.0), doubleArrayOf(7.0, 13.0, 21.0, 31.0, 42.0)),
        StandardEntry("preacher-curl", "Preacher Curl", BodyPart.ARMS, Muscle.BICEPS, 0.202, doubleArrayOf(18.0, 29.0, 43.0, 60.0, 79.0), doubleArrayOf(9.0, 16.0, 25.0, 37.0, 50.0)),
        StandardEntry("skull-crusher", "Skull Crusher", BodyPart.ARMS, Muscle.TRICEPS, 1.199, doubleArrayOf(17.0, 28.0, 42.0, 59.0, 78.0), doubleArrayOf(7.0, 13.0, 21.0, 31.0, 42.0)),
        StandardEntry("tricep-pushdown", "Tricep Pushdown", BodyPart.ARMS, Muscle.TRICEPS, 0.904, doubleArrayOf(19.0, 34.0, 54.0, 79.0, 107.0), doubleArrayOf(9.0, 18.0, 30.0, 45.0, 62.0)),
        StandardEntry("abductor-machine", "Abductor Machine", BodyPart.LEGS, Muscle.ABDUCTORS, 0.6, doubleArrayOf(43.0, 68.0, 99.0, 137.0, 179.0), doubleArrayOf(24.0, 38.0, 55.0, 76.0, 100.0)),
        StandardEntry("adductor-machine", "Adductor Machine", BodyPart.LEGS, Muscle.ADDUCTORS, 0.6, doubleArrayOf(49.0, 78.0, 114.0, 158.0, 206.0), doubleArrayOf(28.0, 44.0, 63.0, 87.0, 115.0)),
        StandardEntry("bulgarian-split-squat", "Bulgarian Split Squat", BodyPart.LEGS, Muscle.QUADS, 0.221, doubleArrayOf(17.0, 36.0, 65.0, 102.0, 144.0), doubleArrayOf(10.0, 21.0, 36.0, 56.0, 79.0)),
        StandardEntry("front-squat", "Front Squat", BodyPart.LEGS, Muscle.QUADS, 0.6, doubleArrayOf(54.0, 77.0, 105.0, 137.0, 172.0), doubleArrayOf(30.0, 43.0, 58.0, 76.0, 96.0)),
        StandardEntry("hack-squat", "Hack Squat", BodyPart.LEGS, Muscle.QUADS, 0.221, doubleArrayOf(58.0, 99.0, 152.0, 217.0, 289.0), doubleArrayOf(26.0, 53.0, 92.0, 142.0, 200.0)),
        StandardEntry("hip-thrust", "Hip Thrust", BodyPart.LEGS, Muscle.GLUTES, 0.283, doubleArrayOf(45.0, 85.0, 140.0, 208.0, 286.0), doubleArrayOf(25.0, 47.0, 78.0, 116.0, 159.0)),
        StandardEntry("leg-extension", "Leg Extension", BodyPart.LEGS, Muscle.QUADS, 0.6, doubleArrayOf(43.0, 68.0, 99.0, 137.0, 179.0), doubleArrayOf(24.0, 38.0, 55.0, 76.0, 100.0)),
        StandardEntry("lying-leg-curl", "Lying Leg Curl", BodyPart.LEGS, Muscle.HAMSTRINGS, 0.6, doubleArrayOf(26.0, 43.0, 63.0, 89.0, 116.0), doubleArrayOf(14.0, 24.0, 35.0, 49.0, 64.0)),
        StandardEntry("machine-calf-raise", "Machine Calf Raise", BodyPart.LEGS, Muscle.CALVES, 0.211, doubleArrayOf(43.0, 82.0, 137.0, 205.0, 284.0), doubleArrayOf(24.0, 46.0, 76.0, 114.0, 158.0)),
        StandardEntry("romanian-deadlift", "Romanian Deadlift", BodyPart.LEGS, Muscle.HAMSTRINGS, 0.6, doubleArrayOf(58.0, 87.0, 122.0, 164.0, 210.0), doubleArrayOf(31.0, 48.0, 68.0, 93.0, 120.0)),
        StandardEntry("seated-leg-curl", "Seated Leg Curl", BodyPart.LEGS, Muscle.HAMSTRINGS, 0.6, doubleArrayOf(35.0, 55.0, 80.0, 110.0, 143.0), doubleArrayOf(20.0, 32.0, 49.0, 69.0, 92.0)),
        StandardEntry("sled-leg-press", "Sled Leg Press", BodyPart.LEGS, Muscle.QUADS, 0.6, doubleArrayOf(96.0, 153.0, 227.0, 316.0, 414.0), doubleArrayOf(53.0, 85.0, 126.0, 176.0, 230.0)),
        StandardEntry("squat", "Squat", BodyPart.LEGS, Muscle.QUADS, 0.221, doubleArrayOf(66.0, 95.0, 131.0, 173.0, 219.0), doubleArrayOf(32.0, 51.0, 76.0, 105.0, 137.0)),
        StandardEntry("sumo-deadlift", "Sumo Deadlift", BodyPart.LEGS, Muscle.GLUTES, 0.917, doubleArrayOf(90.0, 125.0, 168.0, 217.0, 269.0), doubleArrayOf(48.0, 69.0, 95.0, 125.0, 158.0)),
        StandardEntry("cable-crunch", "Cable Crunch", BodyPart.CORE, Muscle.ABS, 0.904, doubleArrayOf(28.0, 51.0, 81.0, 118.0, 160.0), doubleArrayOf(14.0, 27.0, 45.0, 68.0, 93.0)),
        StandardEntry("russian-twist", "Russian Twist", BodyPart.CORE, Muscle.OBLIQUES, 0.198, doubleArrayOf(4.0, 8.0, 13.0, 19.0, 25.0), doubleArrayOf(2.0, 4.0, 7.0, 11.0, 15.0)),
    )

    fun porId(id: String): StandardEntry? = todos.firstOrNull { it.id == id }
}

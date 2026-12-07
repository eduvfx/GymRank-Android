package pt.ipleiria.gymrank.engine

import androidx.compose.ui.graphics.Color
import pt.ipleiria.gymrank.R
import pt.ipleiria.gymrank.ui.Textos

enum class Sex { MASCULINO, FEMININO }

enum class BodyPart(val slug: String, private val pt: String) {
    CHEST("chest", "Peito"),
    BACK("back", "Costas"),
    SHOULDERS("shoulders", "Ombros"),
    ARMS("arms", "Braços"),
    LEGS("legs", "Pernas"),
    CORE("core", "Abdominais"),
    OUTROS("outros", "Outros");

    val titulo: String
        get() = Textos.t(
            pt,
            when (this) {
                CHEST -> "Chest"
                BACK -> "Back"
                SHOULDERS -> "Shoulders"
                ARMS -> "Arms"
                LEGS -> "Legs"
                CORE -> "Core"
                OUTROS -> "Other"
            },
        )

    val icone: Int
        get() = when (this) {
            CHEST -> R.drawable.parte_chest
            BACK -> R.drawable.parte_back
            SHOULDERS -> R.drawable.parte_shoulders
            ARMS -> R.drawable.parte_arms
            LEGS -> R.drawable.parte_legs
            CORE -> R.drawable.parte_core
            OUTROS -> R.drawable.parte_outros
        }

    companion object {
        fun porSlug(slug: String): BodyPart = entries.firstOrNull { it.slug == slug } ?: CHEST
    }
}


enum class Muscle(val grupo: BodyPart, private val pt: String) {
    UPPER_CHEST(BodyPart.CHEST, "Peito superior"),
    LOWER_CHEST(BodyPart.CHEST, "Peito inferior"),
    TRAPS(BodyPart.BACK, "Trapézios"),
    LATS(BodyPart.BACK, "Dorsal"),
    UPPER_BACK(BodyPart.BACK, "Costas superior"),
    LOWER_BACK(BodyPart.BACK, "Lombar"),
    REAR_DELT(BodyPart.SHOULDERS, "Deltoide posterior"),
    FRONT_DELT(BodyPart.SHOULDERS, "Deltoide anterior"),
    SIDE_DELT(BodyPart.SHOULDERS, "Deltoide lateral"),
    BICEPS(BodyPart.ARMS, "Bíceps"),
    TRICEPS(BodyPart.ARMS, "Tríceps"),
    FOREARM(BodyPart.ARMS, "Antebraço"),
    ABS(BodyPart.CORE, "Abdominais"),
    OBLIQUES(BodyPart.CORE, "Oblíquos"),
    QUADS(BodyPart.LEGS, "Quadricípetes"),
    HAMSTRINGS(BodyPart.LEGS, "Isquiotibiais"),
    ADDUCTORS(BodyPart.LEGS, "Adutores"),
    ABDUCTORS(BodyPart.LEGS, "Abdutores"),
    CALVES(BodyPart.LEGS, "Gémeos"),
    GLUTES(BodyPart.LEGS, "Glúteos"),
    OUTROS(BodyPart.OUTROS, "Outros");

    val titulo: String
        get() = Textos.t(
            pt,
            when (this) {
                UPPER_CHEST -> "Upper chest"
                LOWER_CHEST -> "Lower chest"
                TRAPS -> "Traps"
                LATS -> "Lats"
                UPPER_BACK -> "Upper back"
                LOWER_BACK -> "Lower back"
                REAR_DELT -> "Rear delts"
                FRONT_DELT -> "Front delts"
                SIDE_DELT -> "Side delts"
                BICEPS -> "Biceps"
                TRICEPS -> "Triceps"
                FOREARM -> "Forearms"
                ABS -> "Abs"
                OBLIQUES -> "Obliques"
                QUADS -> "Quads"
                HAMSTRINGS -> "Hamstrings"
                ADDUCTORS -> "Adductors"
                ABDUCTORS -> "Abductors"
                CALVES -> "Calves"
                GLUTES -> "Glutes"
                OUTROS -> "Other"
            },
        )

    companion object {
        fun doGrupo(grupo: BodyPart): List<Muscle> = entries.filter { it.grupo == grupo }
    }
}

enum class Rank(val titulo: String, val chave: String, val hex: String, val percentil: String) {
    BRONZE("Bronze", "bronze", "CD7F32", "abaixo de 5%"),
    PRATA("Prata", "prata", "BFC7CE", "mais forte que 5%"),
    OURO("Ouro", "ouro", "F5C518", "mais forte que 20%"),
    PLATINA("Platina", "platina", "8FE3E8", "mais forte que 35%"),
    DIAMANTE("Diamante", "diamante", "6C8FE6", "mais forte que 50%"),
    CAMPEAO("Campeão", "campeao", "CC6BE8", "mais forte que 65%"),
    TITA("Titã", "tita", "E23B4E", "mais forte que 80%"),
    OLYMPIA("Olympia", "olympia", "F2F4F8", "mais forte que 95% — sem tecto");

    val cor: Color get() = Color(0xFF000000L or hex.toLong(16))

    val divisoes: Int get() = if (this == OLYMPIA) 1 else 3

    val icone: Int
        get() = when (this) {
            BRONZE -> R.drawable.rank_bronze
            PRATA -> R.drawable.rank_prata
            OURO -> R.drawable.rank_ouro
            PLATINA -> R.drawable.rank_platina
            DIAMANTE -> R.drawable.rank_diamante
            CAMPEAO -> R.drawable.rank_campeao
            TITA -> R.drawable.rank_tita
            OLYMPIA -> R.drawable.rank_olympia
        }
}

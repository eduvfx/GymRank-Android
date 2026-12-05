package pt.ipleiria.gymrank.engine

import androidx.compose.ui.graphics.Color
import pt.ipleiria.gymrank.R

enum class Sex { MASCULINO, FEMININO }

enum class BodyPart(val slug: String, val titulo: String) {
    CHEST("chest", "Peito"),
    BACK("back", "Costas"),
    SHOULDERS("shoulders", "Ombros"),
    ARMS("arms", "Braços"),
    LEGS("legs", "Pernas"),
    CORE("core", "Abdominais");

    val icone: Int
        get() = when (this) {
            CHEST -> R.drawable.parte_chest
            BACK -> R.drawable.parte_back
            SHOULDERS -> R.drawable.parte_shoulders
            ARMS -> R.drawable.parte_arms
            LEGS -> R.drawable.parte_legs
            CORE -> R.drawable.parte_core
        }

    companion object {
        fun porSlug(slug: String): BodyPart = entries.firstOrNull { it.slug == slug } ?: CHEST
    }
}


enum class Muscle(val grupo: BodyPart, val titulo: String) {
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
    GLUTES(BodyPart.LEGS, "Glúteos");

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

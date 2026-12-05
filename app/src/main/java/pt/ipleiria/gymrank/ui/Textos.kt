package pt.ipleiria.gymrank.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object Textos {
    var ingles by mutableStateOf(false)

    fun t(pt: String, en: String): String = if (ingles) en else pt
}

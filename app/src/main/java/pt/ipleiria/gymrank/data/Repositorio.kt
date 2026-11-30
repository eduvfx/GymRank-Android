package pt.ipleiria.gymrank.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import pt.ipleiria.gymrank.engine.Sex

class Repositorio(contexto: Context) {

    private val prefs = contexto.getSharedPreferences("gymrank", Context.MODE_PRIVATE)

    fun perfil(): Perfil? {
        val bruto = prefs.getString("perfil", null) ?: return null
        val obj = JSONObject(bruto)
        return Perfil(
            idade = obj.optInt("idade", 0),
            pesoKg = obj.optDouble("peso", 0.0),
            alturaCm = obj.optDouble("altura", 0.0),
            sexo = if (obj.optString("sexo") == "FEMININO") Sex.FEMININO else Sex.MASCULINO,
            descansoSegundos = obj.optInt("descanso", 90),
        )
    }

    fun guardarPerfil(perfil: Perfil) {
        val obj = JSONObject()
            .put("idade", perfil.idade)
            .put("peso", perfil.pesoKg)
            .put("altura", perfil.alturaCm)
            .put("sexo", perfil.sexo.name)
            .put("descanso", perfil.descansoSegundos)
        prefs.edit().putString("perfil", obj.toString()).apply()
    }

    fun series(): List<Serie> {
        val bruto = prefs.getString("series", null) ?: return emptyList()
        val lista = JSONArray(bruto)
        return (0 until lista.length()).map { i ->
            val obj = lista.getJSONObject(i)
            Serie(
                exercicioId = obj.getString("exercicio"),
                pesoKg = obj.getDouble("peso"),
                reps = obj.getInt("reps"),
                data = obj.getLong("data"),
            )
        }
    }

    fun adicionarSerie(serie: Serie) {
        val lista = JSONArray()
        series().forEach { s ->
            lista.put(
                JSONObject()
                    .put("exercicio", s.exercicioId)
                    .put("peso", s.pesoKg)
                    .put("reps", s.reps)
                    .put("data", s.data)
            )
        }
        lista.put(
            JSONObject()
                .put("exercicio", serie.exercicioId)
                .put("peso", serie.pesoKg)
                .put("reps", serie.reps)
                .put("data", serie.data)
        )
        prefs.edit().putString("series", lista.toString()).apply()
    }
}

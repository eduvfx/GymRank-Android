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

    fun guardarSeries(series: List<Serie>) {
        val lista = JSONArray()
        series.forEach { s ->
            lista.put(
                JSONObject()
                    .put("exercicio", s.exercicioId)
                    .put("peso", s.pesoKg)
                    .put("reps", s.reps)
                    .put("data", s.data)
            )
        }
        prefs.edit().putString("series", lista.toString()).apply()
    }

    fun adicionarSerie(serie: Serie) {
        guardarSeries(series() + serie)
    }

    fun adicionarSeries(novas: List<Serie>) {
        guardarSeries(series() + novas)
    }

    fun rotinas(): List<Rotina> {
        val bruto = prefs.getString("rotinas", null) ?: return emptyList()
        val lista = JSONArray(bruto)
        return (0 until lista.length()).map { i ->
            val obj = lista.getJSONObject(i)
            val exercicios = obj.optJSONArray("exercicios") ?: JSONArray()
            Rotina(
                id = obj.getString("id"),
                nome = obj.optString("nome", "Rotina"),
                exercicios = (0 until exercicios.length()).map { exercicios.getString(it) },
            )
        }
    }

    fun guardarRotinas(rotinas: List<Rotina>) {
        val lista = JSONArray()
        rotinas.forEach { r ->
            val ex = JSONArray()
            r.exercicios.forEach { ex.put(it) }
            lista.put(JSONObject().put("id", r.id).put("nome", r.nome).put("exercicios", ex))
        }
        prefs.edit().putString("rotinas", lista.toString()).apply()
    }

    fun apagarSeriesDoExercicio(id: String) {
        guardarSeries(series().filterNot { it.exercicioId == id })
    }

    fun apagarTudo() {
        prefs.edit().clear().apply()
    }
}

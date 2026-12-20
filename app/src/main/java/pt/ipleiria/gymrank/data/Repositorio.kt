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
                pontuacao = if (obj.has("pontuacao")) obj.getDouble("pontuacao") else null,
                numero = if (obj.has("numero")) obj.getInt("numero") else 1,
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
                    .put("numero", s.numero)
                    .apply { if (s.pontuacao != null) put("pontuacao", s.pontuacao) }
            )
        }
        prefs.edit().putString("series", lista.toString()).apply()
    }

    fun migrarPontuacoes() {
        val todas = series()
        if (todas.none { it.pontuacao == null }) return
        guardarSeries(todas.map { comPontuacao(it) })
    }

    fun substituirSerie(antiga: Serie, nova: Serie): List<Serie> {
        val limite = pt.ipleiria.gymrank.engine.RankEngine.umRM(nova.pesoKg, nova.reps)
        val resultado = ArrayList<Serie>()
        var posta = false
        series().forEach { serie ->
            val mesmaMarca = serie.exercicioId == antiga.exercicioId &&
                Math.abs(serie.pesoKg - antiga.pesoKg) < 0.001 && serie.reps == antiga.reps
            val mesmaEntrada = serie.data == antiga.data && serie.exercicioId == antiga.exercicioId
            val substitui = mesmaMarca || mesmaEntrada
            val maisForte = !substitui && serie.exercicioId == antiga.exercicioId &&
                pt.ipleiria.gymrank.engine.RankEngine.umRM(serie.pesoKg, serie.reps) >= limite
            if (substitui) {
                if (!posta) {
                    resultado.add(comPontuacao(nova.copy(pontuacao = null, data = serie.data)))
                    posta = true
                }
            } else if (!maisForte) {
                resultado.add(serie)
            }
        }
        if (!posta) resultado.add(comPontuacao(nova.copy(pontuacao = null)))
        guardarSeries(resultado)
        return resultado
    }

    fun adicionarSerie(serie: Serie) {
        guardarSeries(series() + comPontuacao(serie))
    }

    fun comPontuacao(serie: Serie): Serie {
        if (serie.pontuacao != null) return serie
        val entry = pt.ipleiria.gymrank.engine.StandardsData.porId(serie.exercicioId) ?: return serie
        val p = perfil() ?: return serie
        val nota = pt.ipleiria.gymrank.engine.RankEngine.nota(entry, p, serie.pesoKg, serie.reps) ?: return serie
        return serie.copy(pontuacao = nota)
    }

    fun adicionarSeries(novas: List<Serie>) {
        guardarSeries(series() + novas.map { comPontuacao(it) })
    }

    fun rotinas(): List<Rotina> {
        val bruto = prefs.getString("rotinas", null) ?: return emptyList()
        val lista = JSONArray(bruto)
        return (0 until lista.length()).map { i ->
            val obj = lista.getJSONObject(i)
            val alvos = obj.optJSONArray("alvos")
            val exercicios = obj.optJSONArray("exercicios") ?: JSONArray()
            val listaAlvos = if (alvos != null) {
                (0 until alvos.length()).map { i ->
                    val a = alvos.getJSONObject(i)
                    val kg = a.optJSONArray("kg")
                    val rp = a.optJSONArray("repsSerie")
                    AlvoExercicio(
                        a.getString("id"),
                        a.optInt("series", 2),
                        a.optInt("reps", 10),
                        if (kg == null) emptyList() else (0 until kg.length()).map { kg.getString(it) },
                        if (rp == null) emptyList() else (0 until rp.length()).map { rp.getString(it) },
                    )
                }
            } else {
                (0 until exercicios.length()).map { AlvoExercicio(exercicios.getString(it)) }
            }
            Rotina(
                id = obj.getString("id"),
                nome = obj.optString("nome", "Rotina"),
                alvos = listaAlvos,
            )
        }
    }

    fun guardarRotinas(rotinas: List<Rotina>) {
        val lista = JSONArray()
        rotinas.forEach { r ->
            val ex = JSONArray()
            r.alvos.forEach { alvo ->
                val kg = JSONArray()
                alvo.kgPorSerie.forEach { kg.put(it) }
                val rp = JSONArray()
                alvo.repsPorSerie.forEach { rp.put(it) }
                ex.put(
                    JSONObject()
                        .put("id", alvo.id)
                        .put("series", alvo.series)
                        .put("reps", alvo.reps)
                        .put("kg", kg)
                        .put("repsSerie", rp),
                )
            }
            lista.put(JSONObject().put("id", r.id).put("nome", r.nome).put("alvos", ex))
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

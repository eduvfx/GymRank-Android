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
        val todas = series().map { serie ->
            val mesmaMarca = serie.exercicioId == antiga.exercicioId &&
                Math.abs(serie.pesoKg - antiga.pesoKg) < 0.001 && serie.reps == antiga.reps
            val mesmaEntrada = serie.data == antiga.data && serie.exercicioId == antiga.exercicioId
            if (mesmaMarca || mesmaEntrada) {
                comPontuacao(nova.copy(pontuacao = null, data = serie.data))
            } else serie
        }
        guardarSeries(todas)
        return todas
    }

    fun recalcularTudo(): Int {
        val perfilActual = perfil() ?: return 0
        val todas = series()
        val novas = todas.map { serie ->
            val entry = pt.ipleiria.gymrank.engine.StandardsData.porId(serie.exercicioId)
            if (entry == null) return@map serie
            val lim = pt.ipleiria.gymrank.engine.RankEngine.limiares(entry, perfilActual.sexo, perfilActual.pesoKg, perfilActual.idade)
            if (lim.isEmpty) return@map serie
            val um = pt.ipleiria.gymrank.engine.RankEngine.umRM(serie.pesoKg + perfilActual.pesoKg * entry.fracao, serie.reps)
            val pos = lim.posicao(um)
            val nota = if (pos.isOlympia) 21 + lim.lpOlympia(um) / 99.0 else pos.index + lim.progresso(um, pos)
            serie.copy(pontuacao = nota)
        }
        guardarSeries(novas)
        return novas.size
    }

    fun adicionarSerie(serie: Serie) {
        guardarSeries(series() + comPontuacao(serie))
    }

    fun comPontuacao(serie: Serie): Serie {
        if (serie.pontuacao != null) return serie
        val entry = pt.ipleiria.gymrank.engine.StandardsData.porId(serie.exercicioId) ?: return serie
        val p = perfil() ?: return serie
        val lim = pt.ipleiria.gymrank.engine.RankEngine.limiares(entry, p.sexo, p.pesoKg, p.idade)
        if (lim.isEmpty) return serie
        val um = pt.ipleiria.gymrank.engine.RankEngine.umRM(serie.pesoKg + p.pesoKg * entry.fracao, serie.reps)
        val pos = lim.posicao(um)
        val nota = if (pos.isOlympia) 21 + lim.lpOlympia(um) / 99.0 else pos.index + lim.progresso(um, pos)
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

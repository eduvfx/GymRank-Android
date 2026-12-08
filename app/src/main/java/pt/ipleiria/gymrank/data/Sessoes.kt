package pt.ipleiria.gymrank.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class Sessoes(context: Context) {

    private val prefs = context.getSharedPreferences("gymrank_sessao", Context.MODE_PRIVATE)

    fun actual(): SessaoAtiva? {
        val bruto = prefs.getString("activa", null) ?: return null
        return try {
            val obj = JSONObject(bruto)
            val lista = obj.optJSONArray("registos") ?: JSONArray()
            SessaoAtiva(
                rotinaId = obj.getString("rotina"),
                nome = obj.optString("nome", "Treino"),
                inicio = obj.getLong("inicio"),
                descansoTotal = obj.optInt("descansoTotal", 90),
                descansoFim = obj.optLong("descansoFim", 0L),
                registos = (0 until lista.length()).map { i ->
                    val s = lista.getJSONObject(i)
                    Serie(
                        exercicioId = s.getString("exercicio"),
                        pesoKg = s.getDouble("peso"),
                        reps = s.getInt("reps"),
                        data = s.getLong("data"),
                        pontuacao = if (s.has("pontuacao")) s.getDouble("pontuacao") else null,
                        rotinaId = s.optString("rotina", ""),
                    )
                },
            )
        } catch (erro: Exception) {
            null
        }
    }

    fun guardar(sessao: SessaoAtiva) {
        val lista = JSONArray()
        sessao.registos.forEach { s ->
            lista.put(
                JSONObject()
                    .put("exercicio", s.exercicioId)
                    .put("peso", s.pesoKg)
                    .put("reps", s.reps)
                    .put("data", s.data)
                    .put("rotina", s.rotinaId)
                    .apply { if (s.pontuacao != null) put("pontuacao", s.pontuacao) },
            )
        }
        val obj = JSONObject()
            .put("rotina", sessao.rotinaId)
            .put("nome", sessao.nome)
            .put("inicio", sessao.inicio)
            .put("descansoTotal", sessao.descansoTotal)
            .put("descansoFim", sessao.descansoFim)
            .put("registos", lista)
        prefs.edit().putString("activa", obj.toString()).apply()
    }

    fun limpar() {
        prefs.edit().remove("activa").apply()
    }
}

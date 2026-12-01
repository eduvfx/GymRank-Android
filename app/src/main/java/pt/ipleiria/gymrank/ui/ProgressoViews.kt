package pt.ipleiria.gymrank.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.ipleiria.gymrank.data.EvolucaoDia
import pt.ipleiria.gymrank.data.RankParte
import pt.ipleiria.gymrank.engine.BodyPart

@Composable
fun CorpoPorRank(partes: List<RankParte>, altura: Int = 190) {
    val cores = BodyPart.entries.associateWith { parte ->
        partes.firstOrNull { it.parte == parte }?.posicao?.cor ?: Linha
    }
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Canvas(modifier = Modifier.size(96.dp, altura.dp)) { desenharCorpo(this, false, cores) }
        Canvas(modifier = Modifier.size(96.dp, altura.dp)) { desenharCorpo(this, true, cores) }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        BodyPart.entries.forEach { parte ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(cores[parte] ?: Linha))
                Text(parte.titulo, color = Suave, fontSize = 8.sp)
            }
        }
    }
}

private fun desenharCorpo(
    escopo: androidx.compose.ui.graphics.drawscope.DrawScope,
    costas: Boolean,
    cores: Map<BodyPart, Color>,
) {
    val l = escopo.size.width
    val a = escopo.size.height
    val base = Color(0xFF232B3A)

    fun caixa(x: Float, y: Float, w: Float, h: Float, r: Float, cor: Color) {
        escopo.drawRoundRect(
            color = cor,
            topLeft = Offset(x * l, y * a),
            size = Size(w * l, h * a),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(r * l),
        )
    }

    caixa(0.40f, 0.02f, 0.20f, 0.13f, 0.09f, base)
    caixa(0.44f, 0.14f, 0.12f, 0.05f, 0.02f, base)
    caixa(0.30f, 0.19f, 0.40f, 0.34f, 0.10f, base)
    caixa(0.16f, 0.21f, 0.12f, 0.30f, 0.06f, base)
    caixa(0.72f, 0.21f, 0.12f, 0.30f, 0.06f, base)
    caixa(0.33f, 0.53f, 0.14f, 0.28f, 0.07f, base)
    caixa(0.53f, 0.53f, 0.14f, 0.28f, 0.07f, base)
    caixa(0.35f, 0.80f, 0.11f, 0.17f, 0.05f, base)
    caixa(0.54f, 0.80f, 0.11f, 0.17f, 0.05f, base)

    if (!costas) {
        caixa(0.17f, 0.20f, 0.11f, 0.09f, 0.05f, cores[BodyPart.SHOULDERS] ?: Linha)
        caixa(0.72f, 0.20f, 0.11f, 0.09f, 0.05f, cores[BodyPart.SHOULDERS] ?: Linha)
        caixa(0.31f, 0.22f, 0.38f, 0.14f, 0.06f, cores[BodyPart.CHEST] ?: Linha)
        caixa(0.34f, 0.37f, 0.32f, 0.15f, 0.04f, cores[BodyPart.CORE] ?: Linha)
    } else {
        caixa(0.28f, 0.20f, 0.44f, 0.20f, 0.08f, cores[BodyPart.BACK] ?: Linha)
        caixa(0.34f, 0.40f, 0.32f, 0.12f, 0.04f, cores[BodyPart.BACK] ?: Linha)
        caixa(0.17f, 0.20f, 0.11f, 0.09f, 0.05f, cores[BodyPart.SHOULDERS] ?: Linha)
        caixa(0.72f, 0.20f, 0.11f, 0.09f, 0.05f, cores[BodyPart.SHOULDERS] ?: Linha)
    }

    caixa(0.17f, 0.30f, 0.10f, 0.20f, 0.05f, cores[BodyPart.ARMS] ?: Linha)
    caixa(0.73f, 0.30f, 0.10f, 0.20f, 0.05f, cores[BodyPart.ARMS] ?: Linha)
    caixa(0.33f, 0.54f, 0.13f, 0.24f, 0.06f, cores[BodyPart.LEGS] ?: Linha)
    caixa(0.54f, 0.54f, 0.13f, 0.24f, 0.06f, cores[BodyPart.LEGS] ?: Linha)
    caixa(0.35f, 0.81f, 0.10f, 0.15f, 0.05f, cores[BodyPart.CALVES] ?: Linha)
    caixa(0.55f, 0.81f, 0.10f, 0.15f, 0.05f, cores[BodyPart.CALVES] ?: Linha)
}

@Composable
fun CartaoStreak(dias: Int) {
    val laranja = Color(0xFFFF7A3C)
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(laranja.copy(alpha = if (dias > 0) 0.18f else 0.06f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("🔥", fontSize = 14.sp)
        Text("$dias", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
        Text(if (dias == 1) "dia" else "dias", color = Suave, fontSize = 9.sp)
    }
}

@Composable
fun GraficoEvolucao(pontos: List<EvolucaoDia>) {
    if (pontos.size < 2) {
        Text("Regista treinos em dias diferentes para veres a evolução.", color = Suave, fontSize = 11.sp)
        return
    }
    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
        val maximo = 22f
        val passoX = if (pontos.size > 1) size.width / (pontos.size - 1) else size.width
        val caminho = Path()
        pontos.forEachIndexed { indice, ponto ->
            val x = passoX * indice
            val y = size.height - (ponto.pontuacao.toFloat() / maximo) * size.height
            if (indice == 0) caminho.moveTo(x, y) else caminho.lineTo(x, y)
        }
        drawPath(caminho, color = Destaque, style = Stroke(width = 3f))
        drawLine(color = Linha, start = Offset(0f, size.height), end = Offset(size.width, size.height), strokeWidth = 1f)
    }
}

@Composable
fun GraficoRanks(contagens: List<pt.ipleiria.gymrank.data.ContagemRank>) {
    val total = contagens.sumOf { it.quantidade }
    if (total == 0) {
        Text("Classifica exercícios para veres a distribuição.", color = Suave, fontSize = 11.sp)
        return
    }
    Box(contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(170.dp)) {
            var inicio = -90f
            val lado = size.minDimension
            val canto = Offset((size.width - lado) / 2f, (size.height - lado) / 2f)
            contagens.filter { it.quantidade > 0 }.forEach { item ->
                val varrimento = 360f * item.quantidade / total
                drawArc(
                    color = item.rank.cor,
                    startAngle = inicio,
                    sweepAngle = varrimento - 2f,
                    useCenter = true,
                    topLeft = canto,
                    size = Size(lado, lado),
                )
                inicio += varrimento
            }
            drawCircle(color = Fundo, radius = lado * 0.22f)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$total", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
            Text("exercícios", color = Suave, fontSize = 8.sp)
        }
    }
}

@Composable
fun Calendario(dias: Set<Long>) {
    val calendario = java.util.Calendar.getInstance()
    val mes = calendario.get(java.util.Calendar.MONTH)
    val ano = calendario.get(java.util.Calendar.YEAR)
    val primeiro = java.util.Calendar.getInstance().apply {
        set(ano, mes, 1)
    }
    val deslocamento = (primeiro.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7
    val totalDias = primeiro.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)

    val celulas = ArrayList<Int?>()
    repeat(deslocamento) { celulas.add(null) }
    for (dia in 1..totalDias) celulas.add(dia)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row {
            listOf("S", "T", "Q", "Q", "S", "S", "D").forEach { letra ->
                Text(letra, color = Suave, fontSize = 9.sp, modifier = Modifier.weight(1f))
            }
        }
        celulas.chunked(7).forEach { semana ->
            Row {
                semana.forEach { dia ->
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        if (dia == null) {
                            Box(modifier = Modifier.size(22.dp))
                        } else {
                            val data = java.util.Calendar.getInstance().apply {
                                set(ano, mes, dia, 0, 0, 0)
                                set(java.util.Calendar.MILLISECOND, 0)
                            }
                            val treinou = dias.contains(data.timeInMillis)
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(if (treinou) Destaque else Color.Transparent),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "$dia",
                                    color = if (treinou) Color.White else Suave,
                                    fontSize = 10.sp,
                                    fontWeight = if (treinou) FontWeight.Black else FontWeight.Normal,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

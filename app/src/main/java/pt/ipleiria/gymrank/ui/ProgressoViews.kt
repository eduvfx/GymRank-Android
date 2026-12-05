package pt.ipleiria.gymrank.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.width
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.ipleiria.gymrank.data.EvolucaoDia
import pt.ipleiria.gymrank.data.RankMusculo
import pt.ipleiria.gymrank.engine.Muscle
import pt.ipleiria.gymrank.data.RankParte
import pt.ipleiria.gymrank.engine.BodyPart

@Composable
fun CorpoPorRank(musculos: List<RankMusculo>, altura: Int = 230) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(altura.dp),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = pt.ipleiria.gymrank.R.drawable.corpo2_base),
            contentDescription = null,
            modifier = Modifier.fillMaxHeight(),
            contentScale = ContentScale.Fit,
        )
        Muscle.entries.filter { musculo -> musculos.any { it.musculo == musculo && it.posicao != null } }
            .forEach { musculo ->
            val posicao = musculos.firstOrNull { it.musculo == musculo }?.posicao
            val cor = posicao?.cor ?: Color(0xFF56617A)
            val cristal = posicao?.isOlympia == true
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .then(
                        if (cristal) Modifier.drawWithContent {
                            drawContent()
                            drawRect(
                                brush = Brush.linearGradient(
                                    listOf(Color.White, Color(0xFFBBD2FF), Color(0xFF9A6BFF), Color(0xFFE9F1FF), Color.White),
                                ),
                                blendMode = BlendMode.SrcIn,
                            )
                        } else Modifier,
                    ),
            ) {
                Image(
                    painter = painterResource(id = drawableDoMusculo(musculo)),
                    contentDescription = null,
                    modifier = Modifier.fillMaxHeight(),
                    contentScale = ContentScale.Fit,
                    colorFilter = if (cristal) ColorFilter.tint(Color.White)
                    else ColorFilter.colorMatrix(
                        ColorMatrix().apply { setToScale(cor.red, cor.green, cor.blue, 1f) },
                    ),
                )
            }
        }
    }
}

private fun drawableDoMusculo(musculo: Muscle): Int {
    val nome = "corpo2_" + musculo.name.lowercase()
    return try {
        pt.ipleiria.gymrank.R.drawable::class.java.getField(nome).getInt(null)
    } catch (erro: Exception) {
        pt.ipleiria.gymrank.R.drawable.corpo2_base
    }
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
    val locale = java.util.Locale("pt", "PT")
    val formatterMes = java.time.format.DateTimeFormatter.ofPattern("LLLL yyyy", locale)
    val formatterChip = java.time.format.DateTimeFormatter.ofPattern("MMM", locale)

    val hoje = java.time.LocalDate.now()
    val diasTreino = dias.map { instante ->
        java.time.Instant.ofEpochMilli(instante).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
    }.toSet()

    val primeiroTreino = diasTreino.minOrNull()
    val meses = remember(primeiroTreino, hoje) {
        val lista = ArrayList<java.time.YearMonth>()
        var cursor = (primeiroTreino?.let { java.time.YearMonth.from(it) } ?: java.time.YearMonth.from(hoje))
        val limite = java.time.YearMonth.from(hoje)
        while (!cursor.isAfter(limite)) {
            lista.add(cursor)
            cursor = cursor.plusMonths(1)
        }
        if (lista.isEmpty()) lista.add(limite)
        lista
    }

    var actual by remember(primeiroTreino) {
        mutableStateOf(java.time.YearMonth.from(hoje))
    }

    val treinosDoMes = diasTreino.filter { java.time.YearMonth.from(it) == actual }.toSet()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "‹",
                color = if (meses.any { it.isBefore(actual) }) Destaque else Suave.copy(alpha = 0.4f),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(enabled = meses.any { it.isBefore(actual) }) {
                        actual = meses.lastOrNull { it.isBefore(actual) } ?: actual
                    }
                    .padding(horizontal = 10.dp, vertical = 2.dp),
            )
            Text(
                actual.format(formatterMes).replaceFirstChar { it.uppercase() },
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
            )
            Text(
                "›",
                color = if (meses.any { it.isAfter(actual) }) Destaque else Suave.copy(alpha = 0.4f),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(enabled = meses.any { it.isAfter(actual) }) {
                        actual = meses.firstOrNull { it.isAfter(actual) } ?: actual
                    }
                    .padding(horizontal = 10.dp, vertical = 2.dp),
            )
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            meses.takeLast(12).forEach { mes ->
                val temTreino = diasTreino.any { java.time.YearMonth.from(it) == mes }
                val escolhido = mes == actual
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (escolhido) Destaque else Cartao2)
                        .clickable { actual = mes }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        mes.format(formatterChip).replaceFirstChar { it.uppercase() }.trimEnd('.'),
                        color = if (escolhido) Color.White else Suave,
                        fontSize = 11.sp,
                        fontWeight = if (escolhido) FontWeight.Bold else FontWeight.Normal,
                    )
                    if (temTreino) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(if (escolhido) Color.White else Destaque),
                        )
                    }
                }
            }
        }

        Row {
            listOf("S", "T", "Q", "Q", "S", "S", "D").forEach { letra ->
                Text(
                    letra,
                    color = Suave,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        val primeiro = actual.atDay(1)
        val deslocamento = (primeiro.dayOfWeek.value + 6) % 7
        val totalDias = actual.lengthOfMonth()
        val celulas = ArrayList<java.time.LocalDate?>()
        repeat(deslocamento) { celulas.add(null) }
        (1..totalDias).forEach { celulas.add(actual.atDay(it)) }
        while (celulas.size % 7 != 0) celulas.add(null)

        celulas.chunked(7).forEach { semana ->
            Row {
                semana.forEach { dia ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (dia != null) {
                            val treinou = dia in treinosDoMes
                            val hojeMesmo = dia == hoje
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            treinou -> Destaque
                                            hojeMesmo -> Cartao2
                                            else -> Color.Transparent
                                        }
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "${dia.dayOfMonth}",
                                    color = when {
                                        treinou -> Color.White
                                        hojeMesmo -> Destaque
                                        else -> Suave
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = if (treinou || hojeMesmo) FontWeight.Black else FontWeight.Normal,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

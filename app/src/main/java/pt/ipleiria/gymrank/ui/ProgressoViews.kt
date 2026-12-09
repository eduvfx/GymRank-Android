package pt.ipleiria.gymrank.ui

import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.LaunchedEffect
import pt.ipleiria.gymrank.engine.StandardsData
import pt.ipleiria.gymrank.data.Perfil
import kotlin.math.roundToInt
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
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
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.ipleiria.gymrank.data.Serie
import pt.ipleiria.gymrank.data.EvolucaoDia
import pt.ipleiria.gymrank.data.RankMusculo
import pt.ipleiria.gymrank.engine.RankEngine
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
                val cristal = posicao?.isOlympia == true
                if (cristal) {
                    Image(
                        painter = painterResource(id = drawableDoMusculoOlympia(musculo)),
                        contentDescription = null,
                        modifier = Modifier.fillMaxHeight(),
                        contentScale = ContentScale.Fit,
                    )
                } else {
                    Image(
                        painter = painterResource(id = drawableDoMusculo(musculo)),
                        contentDescription = null,
                        modifier = Modifier.fillMaxHeight(),
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(posicao?.cor ?: Color(0xFF56617A)),
                    )
                }
            }
    }
}

private fun drawableDoMusculoOlympia(musculo: Muscle): Int {
    val nome = "corpo2_" + musculo.name.lowercase() + "_olympia"
    return try {
        pt.ipleiria.gymrank.R.drawable::class.java.getField(nome).getInt(null)
    } catch (erro: Exception) {
        drawableDoMusculo(musculo)
    }
}

internal fun drawableDoMusculo(musculo: Muscle): Int {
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

private fun abreviaturaNivel(nivel: Int): String {
    val nomes = listOf("B", "P", "O", "PL", "D", "C", "T")
    if (nivel >= 21) return "OL"
    return nomes[nivel / 3] + ((nivel % 3) + 1)
}

@Composable
fun GraficoEvolucao(pontos: List<EvolucaoDia>) {
    if (pontos.size < 2) {
        Text(Textos.t("Regista treinos em dias diferentes para veres a evolução.", "Log workouts on different days to see the trend."), color = Suave, fontSize = 11.sp)
        return
    }
    val prefs = androidx.compose.ui.platform.LocalContext.current.getSharedPreferences("gymrank", android.content.Context.MODE_PRIVATE)
    var periodo by remember { mutableStateOf(prefs.getString("trend", "1M") ?: "1M") }
    var escolhido by remember { mutableStateOf<EvolucaoDia?>(null) }
    val agora = System.currentTimeMillis()
    val corte = when (periodo) {
        "1S" -> agora - 7L * 86_400_000
        "1M" -> agora - 30L * 86_400_000
        "6M" -> agora - 182L * 86_400_000
        else -> agora - 365L * 86_400_000
    }
    val filtrados = pontos.filter { it.dia >= corte }.ifEmpty { pontos.takeLast(2) }
    LaunchedEffect(filtrados) { escolhido = filtrados.lastOrNull() }

    val minimo = ((filtrados.minOf { it.pontuacao }) - 0.8).coerceAtLeast(-0.5)
    val maximo = ((filtrados.maxOf { it.pontuacao }) + 0.8).coerceAtMost(21.2)
    val intervalo = (maximo - minimo).coerceAtLeast(0.8)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("1S" to "1 sem", "1M" to "1 mês", "6M" to "6 meses", "1A" to "1 ano").forEach { (chave, rotulo) ->
                val activo = periodo == chave
                Text(
                    rotulo,
                    color = if (activo) Color.White else Suave,
                    fontSize = 10.sp,
                    fontWeight = if (activo) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (activo) Destaque.copy(alpha = 0.22f) else Cartao2)
                        .clickable {
                            periodo = chave
                            prefs.edit().putString("trend", chave).apply()
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.height(170.dp).width(22.dp)) {
                for (nivel in 0..21) {
                    if (nivel < minimo || nivel > maximo) continue
                    val fraccao = ((nivel - minimo) / intervalo).toFloat()
                    Text(
                        abreviaturaNivel(nivel),
                        color = Suave.copy(alpha = 0.8f),
                        fontSize = 6.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.offset(y = (170.dp * (1f - fraccao)) - 6.dp),
                    )
                }
            }
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(170.dp)
                    .padding(start = 4.dp)
                    .pointerInput(filtrados) {
                        detectTapGestures { ponto ->
                            if (filtrados.isNotEmpty()) {
                                val passoX = size.width.toFloat() / maxOf(1, filtrados.size - 1)
                                val indice = (ponto.x / passoX).roundToInt().coerceIn(0, filtrados.lastIndex)
                                escolhido = filtrados[indice]
                            }
                        }
                    },
            ) {
                val passo = size.height / intervalo.toFloat()
                for (nivel in 0..21) {
                    if (nivel < minimo || nivel > maximo) continue
                    val y = size.height - ((nivel - minimo) * passo).toFloat()
                    drawLine(
                        color = if (nivel % 3 == 0) Linha.copy(alpha = 0.5f) else Linha.copy(alpha = 0.2f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 0.8f,
                    )
                }
                val passoX = if (filtrados.size > 1) size.width / (filtrados.size - 1) else size.width
                val caminho = Path()
                filtrados.forEachIndexed { indice, ponto ->
                    val x = passoX * indice
                    val y = size.height - ((ponto.pontuacao - minimo) * passo).toFloat()
                    if (indice == 0) caminho.moveTo(x, y) else caminho.lineTo(x, y)
                }
                drawPath(caminho, color = Destaque, style = Stroke(width = 3f))
                filtrados.forEachIndexed { indice, ponto ->
                    val x = passoX * indice
                    val y = size.height - ((ponto.pontuacao - minimo) * passo).toFloat()
                    val raio = if (escolhido == ponto) 6.5f else 3.6f
                    drawCircle(color = Destaque, radius = raio, center = Offset(x, y))
                }
                escolhido?.let { marcado ->
                    val indice = filtrados.indexOf(marcado)
                    if (indice >= 0) {
                        val x = if (filtrados.size > 1) size.width / (filtrados.size - 1) * indice else 0f
                        val y = size.height - ((marcado.pontuacao - minimo) * passo).toFloat()
                        drawCircle(color = Destaque, radius = 4.5f, center = Offset(x, y))
                    }
                }
            }
        }

        escolhido?.let { marcado ->
            val posicao = RankEngine.posicaoPorPontuacao(marcado.pontuacao)
            val percentil = RankEngine.percentil(posicao, RankEngine.progressoPorPontuacao(marcado.pontuacao))
            Text(
                "${posicao.nome} · top ${RankEngine.percentilTexto(percentil)}%",
                color = posicao.cor,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun GraficoRanks(contagens: List<pt.ipleiria.gymrank.data.ContagemRank>) {
    val total = contagens.sumOf { it.quantidade }
    if (total == 0) {
        Text(Textos.t("Classifica exercícios para veres a distribuição.", "Rank exercises to see the distribution."), color = Suave, fontSize = 11.sp)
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
fun Calendario(
    dias: Set<Long>,
    series: List<Serie> = emptyList(),
    nomeDo: (String) -> String = { it },
    perfil: Perfil? = null,
) {
    var diaAberto by remember { mutableStateOf<java.time.LocalDate?>(null) }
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
                                    )
                                    .clickable(enabled = treinou) { diaAberto = dia },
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

    val aberto = diaAberto
    if (aberto != null) {
        val inicio = aberto.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        val fim = inicio + 86_400_000L
        val doDia = series.filter { it.data in inicio until fim }.sortedBy { it.data }
        Dialog(onDismissRequest = { diaAberto = null }) {
            Column(
                modifier = Modifier
                    .fillMaxHeight(0.75f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Fundo)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    aberto.format(java.time.format.DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", java.util.Locale("pt", "PT"))),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                )
                if (doDia.isEmpty()) {
                    Legenda("Não há séries guardadas neste dia.")
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                    doDia.forEach { registo ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(11.dp))
                                .background(Cartao)
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            imagemDoExercicio(registo.exercicioId)?.let { recurso ->
                                Image(painter = painterResource(id = recurso), contentDescription = null,
                                    modifier = Modifier.size(40.dp))
                            }
                            Column(Modifier.weight(1f)) {
                                Text(nomeDo(registo.exercicioId), color = Color.White,
                                    fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Legenda("${kgCurto(registo.pesoKg)} kg × ${registo.reps} reps")
                                perfil?.let { p ->
                                    StandardsData.porId(registo.exercicioId)?.let { entry ->
                                        val lim = RankEngine.limiares(entry, p.sexo, p.pesoKg, p.idade)
                                        val pos = lim.posicao(registo.pesoKg * (1 + registo.reps / 30.0))
                                        Text(pos.nome, color = pos.cor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    }
                }
            }
        }
    }
}

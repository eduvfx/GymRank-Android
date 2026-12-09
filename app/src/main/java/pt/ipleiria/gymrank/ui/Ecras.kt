package pt.ipleiria.gymrank.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.foundation.layout.width

import pt.ipleiria.gymrank.engine.PostoMundial
import pt.ipleiria.gymrank.engine.Estimados
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.AlertDialog
import pt.ipleiria.gymrank.engine.Popularidade
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.ipleiria.gymrank.R
import pt.ipleiria.gymrank.data.Perfil
import pt.ipleiria.gymrank.data.Progresso
import pt.ipleiria.gymrank.data.RankExercicio
import pt.ipleiria.gymrank.data.Resumo
import pt.ipleiria.gymrank.data.Serie
import pt.ipleiria.gymrank.engine.BodyPart
import pt.ipleiria.gymrank.engine.Muscle
import pt.ipleiria.gymrank.engine.Rank
import pt.ipleiria.gymrank.engine.RankEngine
import pt.ipleiria.gymrank.engine.RankPosition
import pt.ipleiria.gymrank.engine.Sex
import pt.ipleiria.gymrank.engine.StandardEntry
import pt.ipleiria.gymrank.engine.StandardsData
import kotlin.math.roundToInt

@Composable
fun EcraOnboarding(guardar: (Perfil) -> Unit) {
    var idade by rememberSaveable { mutableStateOf("24") }
    var peso by rememberSaveable { mutableStateOf("80") }
    var altura by rememberSaveable { mutableStateOf("178") }
    var feminino by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("GymRank", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black)
        Legenda("O rank é calculado a partir da idade, do peso e do sexo — os mesmos factores que as tabelas da Strength Level usam.")
        GymCard {
            TituloSeccao("Idade")
            OutlinedTextField(
                value = idade,
                onValueChange = { idade = it.filter { c -> c.isDigit() }.take(3) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                label = { Text("anos") },
            )
        }
        GymCard {
            TituloSeccao("Peso")
            OutlinedTextField(
                value = peso,
                onValueChange = { peso = it.filter { c -> c.isDigit() || c == '.' } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                label = { Text("kg") },
            )
        }
        GymCard {
            TituloSeccao("Altura")
            OutlinedTextField(
                value = altura,
                onValueChange = { altura = it.filter { c -> c.isDigit() } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                label = { Text("cm") },
            )
        }
        GymCard {
            TituloSeccao("Sexo")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                EscolhaTexto("Masculino", !feminino) { feminino = false }
                EscolhaTexto("Feminino", feminino) { feminino = true }
            }
        }
        Button(
            onClick = {
                guardar(
                    Perfil(
                        idade = idade.toIntOrNull() ?: 0,
                        pesoKg = peso.toDoubleOrNull() ?: 0.0,
                        alturaCm = altura.toDoubleOrNull() ?: 0.0,
                        sexo = if (feminino) Sex.FEMININO else Sex.MASCULINO,
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Destaque),
        ) {
            Text(Textos.t("Começar", "Start"), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EscolhaTexto(texto: String, activo: Boolean, acao: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (activo) Destaque.copy(alpha = 0.18f) else Cartao2)
            .border(1.dp, if (activo) Destaque else Linha, RoundedCornerShape(12.dp))
            .clickable { acao() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(texto, color = if (activo) Destaque else Suave, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun EcraPainel(
    resumo: Resumo,
    series: List<Serie>,
    onParte: (BodyPart) -> Unit,
    onParteMusculo: (BodyPart, Muscle) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Painel", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
            CartaoStreak(Progresso.streak(series))
        }

        GymCard {
            TituloSeccao("Rank geral do corpo")
            resumo.posicaoGeral?.let { posicao ->
                Text(
                    "Top ${RankEngine.percentilTexto(RankEngine.percentil(posicao, resumo.progressoGeral))}% dos utilizadores",
                    color = Suave,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                resumo.posicaoGeral?.let { RankIcone(it.rank, 44) }
                Text(
                    resumo.posicaoGeral?.nome ?: "Sem registos",
                    color = resumo.posicaoGeral?.cor ?: Suave,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                )
                resumo.posicaoGeral?.let { posicao ->
                    Text(
                        if (posicao.isOlympia) "${resumo.lpGeral ?: 0} LP"
                        else "${Progresso.lp(resumo.progressoGeral)} LP",
                        color = posicao.cor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
                Spacer(Modifier.weight(1f))
                if (resumo.pontosGerais != null) {
                    Text("∞ ${resumo.lpGeral ?: 0} LP", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Linha),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(resumo.progressoGeral.toFloat().coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(resumo.posicaoGeral?.cor ?: Destaque),
                )
            }
        }

        GymCard {
            TituloSeccao(Textos.t("Corpo por rank", "Body by rank"))
            CorpoPorRank(resumo.musculos)
        }

        GymCard {
            TituloSeccao(Textos.t("Evolução do rank geral", "Overall rank trend"))
            GraficoEvolucao(Progresso.evolucao(resumo.perfil, series))
        }

        TituloSeccao("Rank por parte do corpo")

        var abertos by rememberSaveable { mutableStateOf(setOf<String>()) }

        BodyPart.entries.filter { it != BodyPart.OUTROS }.forEach { parte ->
            val info = resumo.partes.first { it.parte == parte }
            val aberto = abertos.contains(parte.name)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Cartao)
                        .clickable {
                            abertos = if (aberto) abertos - parte.name else abertos + parte.name
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Image(
                        painter = painterResource(id = parte.icone),
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                    )
                    Column(Modifier.weight(1f)) {
                        Text(parte.titulo, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                    if (info.posicao != null) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            RankBadge(info.posicao!!, compacto = true)
                            Text(
                                if (info.posicao!!.isOlympia) "${info.lpMedio ?: info.lp ?: 0} LP"
                                else "${Progresso.lp(info.progresso)} LP",
                                color = info.posicao!!.cor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                            )
                        }
                    } else {
                        Text("—", color = Suave)
                    }
                    val angulo by animateFloatAsState(if (aberto) 180f else 0f, label = "seta")
                    Image(
                        painter = painterResource(id = pt.ipleiria.gymrank.R.drawable.seta_acordeao),
                        contentDescription = null,
                        modifier = Modifier
                            .size(11.dp)
                            .rotate(angulo),
                    )
                }

                if (aberto) {
                    Muscle.doGrupo(parte).forEach { musculo ->
                        val item = resumo.porMusculo(musculo)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(Cartao2)
                                .clickable { onParteMusculo(parte, musculo) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Image(
                                painter = painterResource(id = drawableDoMusculoIcone(musculo)),
                                contentDescription = null,
                                modifier = Modifier.size(34.dp),
                            )
                            Text(musculo.titulo, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            if (item?.posicao != null) {
                                val pos = item.posicao!!
                                RankBadge(pos, compacto = true)
                                Text(
                                    (if (pos.isOlympia) (item.lpMedio ?: item.lp ?: 0) else Progresso.lp(item.progresso)).toString() + " LP",
                                    style = estiloDoRank(pos.cor, pos.isOlympia),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                )
                            } else {
                                Text("sem registos", color = Suave, fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EcraParte(
    resumo: Resumo,
    parte: BodyPart,
    series: List<Serie>,
    musculo: Muscle? = null,
    onExercicio: (String) -> Unit,
    onVoltar: () -> Unit,
) {
    val itens = if (musculo == null) resumo.porParte(parte) else resumo.exerciciosDoMusculo(musculo)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TextButton(onClick = onVoltar) { Text("‹  Painel", color = Destaque) }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Image(
                painter = painterResource(id = musculo?.let { drawableDoMusculoIcone(it) } ?: parte.icone),
                contentDescription = null,
                modifier = Modifier.size(44.dp),
            )
            Text(musculo?.titulo ?: parte.titulo, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
        }
        if (itens.isEmpty()) {
            GymCard {
                Legenda(
                    if (musculo == null) "Ainda sem registos neste grupo. Usa a calculadora de rank."
                    else "Ainda sem registos neste músculo. Usa a calculadora de rank.",
                )
            }
        }
        itens.forEach { item ->
            val ultima = series.filter { it.exercicioId == item.exercicio.id }
                .maxByOrNull { RankEngine.umRM(it.pesoKg, it.reps) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Cartao)
                    .clickable { onExercicio(item.exercicio.id) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                imagemDoExercicio(item.exercicio.id)?.let { recurso ->
                    Image(
                        painter = painterResource(id = recurso),
                        contentDescription = item.exercicio.nome,
                        modifier = Modifier.size(56.dp),
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(item.exercicio.nome, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Legenda(
                        if (ultima != null) "${kgCurto(ultima.pesoKg)} kg × ${ultima.reps} reps"
                        else Textos.t("sem registos", "no records")
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RankBadge(item.posicao, compacto = true)
                    Text(
                        if (item.posicao.isOlympia) "${item.lp} LP"
                        else "${Progresso.lp(item.progresso)} LP",
                        color = item.posicao.cor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
            }
        }
    }
}

@Composable
fun EcraExercicio(
    resumo: Resumo,
    id: String,
    rotuloVolta: String = "",
    onVoltar: () -> Unit,
    onApagar: () -> Unit = {},
    series: List<pt.ipleiria.gymrank.data.Serie> = emptyList(),
    onEditarSerie: (pt.ipleiria.gymrank.data.Serie, pt.ipleiria.gymrank.data.Serie) -> Unit = { _, _ -> },
) {
    var confirmarApagar by remember { mutableStateOf(false) }
    var aEditar by remember { mutableStateOf(false) }
    val melhor = remember(series, id) {
        series.filter { it.exercicioId == id }.maxByOrNull { RankEngine.umRM(it.pesoKg, it.reps) }
    }
    val entry = StandardsData.porId(id) ?: return
    val item = resumo.porId(id)
    val limiares = item?.limiares ?: RankEngine.limiares(entry, resumo.perfil.sexo, resumo.perfil.pesoKg, resumo.perfil.idade)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TextButton(onClick = onVoltar) { Text("‹  " + rotuloVolta.ifEmpty { entry.parte.titulo }, color = Destaque) }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(entry.nome, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
        }

        if (aEditar && melhor != null) {
            var kg by remember { mutableStateOf(("%.1f".format(melhor.pesoKg)).removeSuffix(".0")) }
            var reps by remember { mutableStateOf(melhor.reps.toString()) }
            AlertDialog(
                onDismissRequest = { aEditar = false },
                containerColor = Cartao,
                title = { Text(Textos.t("Editar o recorde", "Edit record"), color = Color.White) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = kg,
                            onValueChange = { kg = it.replace(',', '.') },
                            label = { Text("kg") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        )
                        OutlinedTextField(
                            value = reps,
                            onValueChange = { reps = it.filter { c -> c.isDigit() }.take(3) },
                            label = { Text("reps") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        )
                        Text(
                            Textos.t("O rank e o LP são recalculados com os valores novos.",
                                     "Rank and LP are recalculated with the new values."),
                            color = Suave,
                            fontSize = 11.sp,
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val peso = kg.replace(",", ".").toDoubleOrNull()
                        val repet = reps.toIntOrNull()
                        if (peso != null && repet != null && repet > 0) {
                            onEditarSerie(melhor, melhor.copy(pesoKg = peso, reps = repet))
                        }
                        aEditar = false
                    }) { Text(Textos.t("Guardar", "Save"), color = Destaque) }
                },
                dismissButton = {
                    TextButton(onClick = { aEditar = false }) { Text(Textos.t("Cancelar", "Cancel"), color = Suave) }
                },
            )
        }

        if (confirmarApagar) {
            AlertDialog(
                onDismissRequest = { confirmarApagar = false },
                title = { Text("Apagar registo?", color = Color.White) },
                text = {
                    Text(
                        "Todos os registos de ${entry.nome} são apagados e o rank volta a vazio.",
                        color = Color(0xFFC9D0DE),
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        confirmarApagar = false
                        onApagar()
                    }) { Text("Apagar", color = Color(0xFFFF6B6B)) }
                },
                dismissButton = {
                    TextButton(onClick = { confirmarApagar = false }) { Text("Cancelar", color = Destaque) }
                },
            )
        }

        GymCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TituloSeccao(entry.musculo.titulo)
                Spacer(Modifier.weight(1f))
                if (item != null && melhor != null) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = Textos.t("Editar o recorde", "Edit record"),
                        tint = Suave,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { aEditar = true },
                    )
                    Spacer(Modifier.width(12.dp))
                }
                if (item != null) {
                    Image(
                        painter = painterResource(id = pt.ipleiria.gymrank.R.drawable.lixo),
                        contentDescription = "Apagar o meu rank",
                        modifier = Modifier
                            .size(26.dp)
                            .clickable { confirmarApagar = true },
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    item?.posicao?.nome ?: Textos.t("Sem registos", "No records"),
                    style = estiloDoRank(item?.posicao?.cor ?: Suave, item?.posicao?.isOlympia == true),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                )
                item?.posicao?.let { pos ->
                    val lp = if (pos.isOlympia) (item.lp ?: 0) else Progresso.lp(item.progresso)
                    Text(
                        "$lp LP",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(pos.cor.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            if (item != null) {
                val meuMelhor = melhor ?: series.filter { it.exercicioId == id }
                    .maxByOrNull { RankEngine.umRM(it.pesoKg, it.reps) }
                if (meuMelhor != null) {
                    Legenda("${kgCurto(meuMelhor.pesoKg)} kg × ${meuMelhor.reps} reps")
                }
                val posto = if (item.posicao.isOlympia && PostoMundial.tem(entry.id))
                    PostoMundial.posto(entry.id, item.melhorUmRM, resumo.perfil.pesoKg) else null
                Legenda(
                    when {
                        posto != null -> "#${posto.first} " + Textos.t("em Portugal", "in Portugal") +
                            " · #${posto.second} " + Textos.t("no mundo", "in the world")
                        item.posicao.isOlympia -> "${item.lp} LP · " + Textos.t("no top ", "in the top ") +
                            "${RankEngine.percentilTexto(RankEngine.percentil(item.posicao, item.progresso))}%"
                        else -> Textos.t("no top ", "in the top ") +
                            "${RankEngine.percentilTexto(RankEngine.percentil(item.posicao, item.progresso))}%"
                    },
                )
            }
        }

        imagemDoExercicio(id)?.let { recurso ->
            Image(
                painter = painterResource(id = recurso),
                contentDescription = entry.nome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(14.dp)),
            )
        }

        TituloSeccao("Escada de 22 níveis")
        for (indice in 0 until RankPosition.TOTAL) {
            val posicao = RankPosition.de(indice)
            val actual = item?.posicao == posicao
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (actual) posicao.cor.copy(alpha = 0.12f) else Cartao)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RankIcone(posicao.rank, if (actual) 26 else 20)
                Text(
                    posicao.nome,
                    color = if (actual) posicao.cor else Color.White,
                    fontSize = 12.sp,
                    fontWeight = if (actual) FontWeight.Black else FontWeight.Normal,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    if (!limiares.isEmpty && indice < limiares.cuts.size) {
                        val paraDez = (limiares.cuts[indice] / (1 + 10.0 / 30)).let { Math.round(it).toDouble() }
                        if (paraDez <= 0.0) "—" else "${kgCurto(paraDez)} kg × 10"
                    } else "—",
                    color = if (actual) posicao.cor else Suave,
                    fontSize = 11.sp,
                )
            }
        }
    }
}

internal fun drawableDoMusculoIcone(musculo: Muscle): Int {
    val nome = "musculo_" + musculo.name.lowercase()
    return try {
        pt.ipleiria.gymrank.R.drawable::class.java.getField(nome).getInt(null)
    } catch (erro: Exception) {
        pt.ipleiria.gymrank.R.drawable.parte_chest
    }
}

private val cacheImagens = HashMap<String, Int?>()

internal fun imagemDoExercicio(id: String): Int? {
    if (cacheImagens.containsKey(id)) return cacheImagens[id]
    val recurso = procurarImagem(id)
    cacheImagens[id] = recurso
    return recurso
}

private fun procurarImagem(id: String): Int? {
    val nome = "ex_" + id.replace("-", "_") + "_inicio"
    return try {
        val campo = R.drawable::class.java.getField(nome)
        campo.getInt(null)
    } catch (erro: Exception) {
        R.drawable.ex_sem_foto
    }
}

data class CalculoLocal(val id: String, val peso: Double, val reps: Int, val umRM: Double)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcraCalculadora(
    perfil: Perfil,
    series: List<Serie>,
    inicial: String?,
    guardar: (Serie) -> Unit,
    onGuardado: () -> Unit,
    onExercicio: (String) -> Unit = {},
) {
    val catalogo = remember { Popularidade.ordenar(StandardsData.todos) }
    var escolhido by rememberSaveable { mutableStateOf(inicial ?: catalogo.first().id) }
    var peso by rememberSaveable { mutableDoubleStateOf(60.0) }
    var reps by rememberSaveable { mutableIntStateOf(5) }
    var pesoTexto by rememberSaveable { mutableStateOf("%.1f".format(peso)) }
    var repsTexto by rememberSaveable { mutableStateOf(reps.toString()) }
    var guardarRank by rememberSaveable { mutableStateOf(false) }
    var calculado by rememberSaveable { mutableStateOf(false) }
    var mensagem by rememberSaveable { mutableStateOf<String?>(null) }
    var aberto by remember { mutableStateOf(false) }
    val calculosLocais = remember { androidx.compose.runtime.mutableStateListOf<CalculoLocal>() }

    val entry = catalogo.first { it.id == escolhido }
    val acrescimo = perfil.pesoKg * entry.fracao
    val umRM = RankEngine.umRM(peso + acrescimo, reps)
    val limiares = RankEngine.limiares(entry, perfil.sexo, perfil.pesoKg, perfil.idade)
    val posicao = limiares.posicao(umRM)

    if (aberto) {
        EcraSelecaoExercicio(
            catalogo = catalogo,
            escolhido = escolhido,
            onEscolher = { id ->
                escolhido = id
                aberto = false
                calculado = false
            },
            onVoltar = { aberto = false },
            rankDo = { e ->
                val soma = perfil.pesoKg * e.fracao
                val melhor = series.filter { it.exercicioId == e.id }.maxOfOrNull { RankEngine.umRM(it.pesoKg + soma, it.reps) }
                if (melhor == null) null else {
                    val lim = RankEngine.limiares(e, perfil.sexo, perfil.pesoKg, perfil.idade)
                    if (lim.isEmpty) null else {
                        val posicao = lim.posicao(melhor)
                        posicao to lim.progresso(melhor, posicao)
                    }
                }
            },
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Calculadora de rank", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
        GymCard {
            TituloSeccao("Exercício")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Cartao2)
                    .clickable { aberto = true }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                imagemDoExercicio(entry.id)?.let { recurso ->
                    Image(
                        painter = painterResource(id = recurso),
                        contentDescription = entry.nome,
                        modifier = Modifier.size(56.dp),
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(entry.nome, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Image(
                            painter = painterResource(id = drawableDoMusculoIcone(entry.musculo)),
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                        )
                        Legenda(entry.musculo.titulo)
                    }
                }
                Text("⌄", color = Suave)
            }
        }

        GymCard {
            TituloSeccao(if (entry.fracao > 0) "Peso adicional" else "Peso levantado")
            OutlinedTextField(
                value = pesoTexto,
                onValueChange = { novo ->
                    pesoTexto = novo.filter { c -> c.isDigit() || c == '.' || c == ',' }
                    pesoTexto.replace(",", ".").toDoubleOrNull()?.let {
                        peso = it.coerceIn(0.0, 500.0)
                        calculado = false
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                suffix = { Text("kg") },
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Black),
                modifier = Modifier.fillMaxWidth().height(52.dp),
            )
        }

        GymCard {
            TituloSeccao("Repetições")
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = repsTexto,
                    onValueChange = { novo ->
                        repsTexto = novo.filter { c -> c.isDigit() }.take(2)
                        repsTexto.toIntOrNull()?.let {
                            reps = it.coerceIn(1, 30)
                            calculado = false
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Black),
                    modifier = Modifier.weight(1f).height(52.dp),
                )
                BotaoRedondo("−") {
                    if (reps > 1) { reps -= 1; repsTexto = reps.toString(); calculado = false }
                }
                BotaoRedondo("+") {
                    if (reps < 30) { reps += 1; repsTexto = reps.toString(); calculado = false }
                }
            }
        }

        GymCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (guardarRank) Destaque.copy(alpha = 0.16f) else Cartao2)
                    .border(1.dp, if (guardarRank) Destaque else Linha, RoundedCornerShape(12.dp))
                    .clickable { guardarRank = !guardarRank }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Guardar rank", color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(
                    if (guardarRank) "Ligado" else "Desligado",
                    color = if (guardarRank) Destaque else Suave,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.size(8.dp))
                Switch(
                    checked = guardarRank,
                    onCheckedChange = { guardarRank = it },
                    modifier = Modifier.testTag("interruptorGuardar"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Destaque,
                        uncheckedThumbColor = Color(0xFFB9C4D8),
                        uncheckedTrackColor = Color(0xFF2B3446),
                        uncheckedBorderColor = Color(0xFF3E4A63),
                    ),
                )
            }
            Button(
                onClick = {
                    calculado = true
                    calculosLocais.add(0, CalculoLocal(entry.id, peso, reps, umRM))
                    if (calculosLocais.size > 20) calculosLocais.removeAt(calculosLocais.lastIndex)
                    if (guardarRank) {
                        val melhorExistente = series
                            .filter { it.exercicioId == entry.id }
                            .maxOfOrNull { RankEngine.umRM(it.pesoKg + acrescimo, it.reps) }
                        if (melhorExistente != null && melhorExistente >= umRM - 0.05) {
                            mensagem = Textos.t("Já tens um registo igual ou melhor. Não substituí nada.", "You already have an equal or better record. Nothing was replaced.")
                        } else {
                            guardar(Serie(entry.id, peso, reps, System.currentTimeMillis()))
                            mensagem = "Rank guardado. Já conta para o histórico e para o rank desta parte do corpo."
                            onGuardado()
                        }
                    } else {
                        mensagem = "Só calculado. O rank não foi guardado."
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Destaque),
            ) { Text("Calcular", fontWeight = FontWeight.Bold) }
            mensagem?.let { Legenda(it) }
        }

        if (calculado) {
            GymCard {
                TituloSeccao("Rank calculado")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${"%.1f".format(umRM)} kg", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.weight(1f))
                    RankBadge(posicao)
                }
                if (posicao.isOlympia) {
                    Legenda("${limiares.lpOlympia(umRM)} LP no Olympia — a escada continua acima de 99.")
                } else {
                    limiares.kilosParaProximo(umRM)?.let { (seguinte, falta) ->
                        Legenda("Faltam ${"%.1f".format(falta)} kg para ${seguinte.nome}.")
                    }
                }
                Legenda(Textos.t("O rank tem em conta o peso e as repetições.", "Rank takes weight and reps into account."))
            }
        }

        if (calculosLocais.isNotEmpty()) {
            TituloSeccao("Cálculos desta sessão")
            calculosLocais.take(10).forEach { calculo ->
                val local = StandardsData.porId(calculo.id)
                if (local != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Cartao.copy(alpha = 0.6f))
                            .padding(9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        imagemDoExercicio(local.id)?.let { recurso ->
                            Image(painter = painterResource(id = recurso), contentDescription = null,
                                modifier = Modifier.size(44.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Text(local.nome, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Legenda("${kgCurto(calculo.peso)} kg × ${calculo.reps} reps · " + Textos.t("não guardado", "not saved"))
                        }
                        val lim = RankEngine.limiares(local, perfil.sexo, perfil.pesoKg, perfil.idade)
                        if (!lim.isEmpty) RankBadge(lim.posicao(calculo.umRM), compacto = true)
                    }
                }
            }
        }

        val daPagina = series.filter { it.rotinaId.isEmpty() }.sortedByDescending { it.data }
        if (daPagina.isNotEmpty()) {
            TituloSeccao("Histórico dos cálculos")
            daPagina.take(20).forEach { registo ->
                val entry = StandardsData.porId(registo.exercicioId)
                if (entry != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Cartao)
                            .clickable { onExercicio(entry.id) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        imagemDoExercicio(entry.id)?.let { recurso ->
                            Image(
                                painter = painterResource(id = recurso),
                                contentDescription = entry.nome,
                                modifier = Modifier.size(48.dp),
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(entry.nome, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Legenda("${kgCurto(registo.pesoKg)} kg × ${registo.reps} reps")
                        }
                        val limiares = RankEngine.limiares(entry, perfil.sexo, perfil.pesoKg, perfil.idade)
                        RankBadge(limiares.posicao(RankEngine.umRM(registo.pesoKg + perfil.pesoKg * entry.fracao, registo.reps)), compacto = true)
                    }
                }
            }
        }
    }
}

@Composable
private fun BotaoRedondo(texto: String, acao: () -> Unit) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Cartao2)
            .border(1.dp, Linha, CircleShape)
            .clickable { acao() },
        contentAlignment = Alignment.Center,
    ) {
        Text(texto, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun EcraHistorico(resumo: Resumo, series: List<Serie>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(Textos.t("Histórico", "History"), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
        if (series.isEmpty()) {
            GymCard { Legenda("Sem séries registadas. Usa a calculadora de rank com o interruptor ligado.") }
        } else {
            series.sortedByDescending { it.data }.forEach { serie ->
                val entry = StandardsData.porId(serie.exercicioId) ?: return@forEach
                GymCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        imagemDoExercicio(serie.exercicioId)?.let { recurso ->
                            Image(
                                painter = painterResource(id = recurso),
                                contentDescription = entry.nome,
                                modifier = Modifier.size(54.dp),
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(entry.nome, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Legenda("${kgCurto(serie.pesoKg)} kg × ${serie.reps} reps")
                        }
                        val posicao = resumo.porId(serie.exercicioId)?.posicao
                        if (posicao != null) {
                            RankBadge(posicao, compacto = true)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EcraRanks(onVoltar: () -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TextButton(onClick = onVoltar) { Text("‹  Perfil", color = Destaque) }
        Text("Ranks e conquistas", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
        Legenda("Sete ranks com três divisões e o Olympia aberto, por pontos infinitos.")
        Rank.entries.forEach { rank ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Cartao)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                RankIcone(rank, 30)
                Column(Modifier.weight(1f)) {
                    Text(rank.titulo, color = rank.cor, fontWeight = FontWeight.Bold)
                    Legenda(rank.percentil)
                }
                if (rank == Rank.OLYMPIA) {
                    Text("∞ LP", color = rank.cor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..3).forEach { divisao ->
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(rank.cor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("$divisao", color = rank.cor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
internal fun EcraSelecaoExercicio(
    catalogo: List<StandardEntry>,
    escolhido: String,
    onEscolher: (String) -> Unit,
    onVoltar: () -> Unit,
    rankDo: (StandardEntry) -> Pair<RankPosition, Double>? = { null },
    multiplos: List<String> = emptyList(),
    onAlternar: ((String) -> Unit)? = null,
    onConcluir: (() -> Unit)? = null,
) {
    var procura by rememberSaveable { mutableStateOf("") }
    var musculosFiltrados by rememberSaveable { mutableStateOf(setOf<String>()) }

    val filtrados = catalogo.filter { entry ->
        (musculosFiltrados.isEmpty() || entry.musculo.name in musculosFiltrados) &&
            (procura.isBlank() || entry.nome.contains(procura, ignoreCase = true))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("‹", color = Destaque, fontSize = 22.sp, modifier = Modifier.clickable { onVoltar() })
            Text(
                if (onAlternar == null) Textos.t("Escolher exercício", "Choose exercise")
                else Textos.t("Adicionar exercícios (${multiplos.size})", "Add exercises (${multiplos.size})"),
                color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black,
                modifier = Modifier.weight(1f),
            )
            if (onConcluir != null) {
                TextButton(onClick = onConcluir) { Text(Textos.t("Concluir", "Done"), color = Destaque, fontWeight = FontWeight.Bold) }
            }
        }

        OutlinedTextField(
            value = procura,
            onValueChange = { procura = it },
            placeholder = { Text(Textos.t("Procurar exercício", "Search exercise")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        FiltroMusculoBarra(
            selecionados = musculosFiltrados,
            onMudar = { musculosFiltrados = it },
            contar = { escolha -> catalogo.count { escolha.isEmpty() || it.musculo.name in escolha } },
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtrados) { entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Cartao)
                        .clickable { if (onAlternar != null) onAlternar(entry.id) else onEscolher(entry.id) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    imagemDoExercicio(entry.id)?.let { recurso ->
                        Image(
                            painter = painterResource(id = recurso),
                            contentDescription = entry.nome,
                            modifier = Modifier.size(56.dp),
                        )
                    }
                    if (onAlternar != null && multiplos.contains(entry.id)) {
                        Text("✓", color = Destaque, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            entry.nome,
                            color = if (onAlternar != null && multiplos.contains(entry.id)) Destaque else Color.White,
                            fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = drawableDoMusculoIcone(entry.musculo)),
                                contentDescription = entry.musculo.titulo,
                                modifier = Modifier.size(13.dp),
                            )
                            Legenda("  " + entry.musculo.titulo)
                        }
                    }
                    rankDo(entry)?.let { (posicao, progresso) ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            RankBadge(posicao, compacto = true)
                            Text(
                                if (posicao.isOlympia) "∞" else "${Progresso.lp(progresso)} LP",
                                color = posicao.cor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                            )
                        }
                    }
                    if (entry.id == escolhido) Text("✓", color = Destaque)
                }
            }
        }
    }
}

@Composable
internal fun chipFiltro(texto: String, ativo: Boolean, acao: () -> Unit) {
    Text(
        texto,
        color = if (ativo) Color.White else Suave,
        fontSize = 11.sp,
        fontWeight = if (ativo) FontWeight.Bold else FontWeight.Normal,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (ativo) Destaque else Cartao)
            .clickable { acao() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

fun kgCurto(v: Double): String = if (v % 1.0 == 0.0) v.toInt().toString() else "%.1f".format(v)

internal fun imagemDoExercicioMini(id: String): Int? {
    val nome = "ex_t_" + id.replace('-', '_') + "_inicio"
    return try {
        pt.ipleiria.gymrank.R.drawable::class.java.getField(nome).getInt(null)
    } catch (erro: Exception) {
        imagemDoExercicio(id)
    }
}

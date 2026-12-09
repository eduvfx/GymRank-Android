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

fun kgCurto(v: Double): String = if (v % 1.0 == 0.0) v.toInt().toString() else "%.1f".format(v)

internal fun imagemDoExercicioMini(id: String): Int? {
    val nome = "ex_t_" + id.replace('-', '_') + "_inicio"
    return try {
        pt.ipleiria.gymrank.R.drawable::class.java.getField(nome).getInt(null)
    } catch (erro: Exception) {
        imagemDoExercicio(id)
    }
}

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
                    Text(
                        "${kgCurto(peso)} kg × $reps",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                    )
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

package pt.ipleiria.gymrank.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import pt.ipleiria.gymrank.data.AlvoExercicio
import pt.ipleiria.gymrank.data.Perfil
import pt.ipleiria.gymrank.data.Progresso
import pt.ipleiria.gymrank.engine.Muscle
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.graphics.ColorFilter
import pt.ipleiria.gymrank.data.RankExercicio
import pt.ipleiria.gymrank.data.Resumo
import pt.ipleiria.gymrank.data.Rotina
import pt.ipleiria.gymrank.data.Serie
import pt.ipleiria.gymrank.engine.Rank
import pt.ipleiria.gymrank.engine.RankEngine
import pt.ipleiria.gymrank.engine.RankPosition
import pt.ipleiria.gymrank.engine.Sex
import pt.ipleiria.gymrank.engine.Popularidade
import pt.ipleiria.gymrank.engine.StandardsData
import java.util.UUID


@Composable
fun EcraRotinas(
    rotinas: List<Rotina>,
    onNova: () -> Unit,
    onAbrir: (String) -> Unit,
    onApagar: (String) -> Unit,
    onDuplicar: (Rotina) -> Unit = {},
    pontuacao: (String) -> Double = { 0.0 },
    onOrdenar: (List<Rotina>) -> Unit = {},
    onComecar: (Rotina) -> Unit = {},
    onEditar: (Rotina) -> Unit = {},
) {
    var aApagar by remember { mutableStateOf<Rotina?>(null) }

    aApagar?.let { alvo ->
        AlertDialog(
            onDismissRequest = { aApagar = null },
            title = { Text(Textos.t("Apagar este workout?", "Delete this workout?"), color = Color.White) },
            text = { Text(Textos.t("O workout e os registos associados desaparecem.", "The workout and its records are removed."), color = Color(0xFFC9D0DE)) },
            confirmButton = {
                TextButton(onClick = { onApagar(alvo.id); aApagar = null }) {
                    Text(Textos.t("Apagar", "Delete"), color = Color(0xFFFF6B6B))
                }
            },
            dismissButton = {
                TextButton(onClick = { aApagar = null }) { Text(Textos.t("Cancelar", "Cancel"), color = Destaque) }
            },
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            Textos.t("Workouts", "Workouts"),
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .border(1.dp, Suave.copy(alpha = 0.45f), RoundedCornerShape(50))
                    .clickable { onNova() }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    "＋  " + Textos.t("Novo workout", "New routine"),
                    color = Color.White,
                    fontSize = 13.sp,
                )
            }
        }

        if (rotinas.isEmpty()) {
            GymCard { Legenda(Textos.t("Ainda não tens workouts. Cria um com os exercícios que costumas fazer.", "No workouts yet. Create one with the exercises you usually do.")) }
        }

        rotinas.forEach { rotina ->
            var menu by remember { mutableStateOf(false) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Cartao)
                    .clickable { onAbrir(rotina.id) }
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            rotina.nome,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Legenda(
                            "${rotina.alvos.size} " + Textos.t("exercícios", "exercises") +
                                " · ${rotina.totalSeries} " + Textos.t("séries", "sets"),
                        )
                    }
                    Row(Modifier.padding(end = 2.dp)) {
                        rotina.exercicios.take(3).forEachIndexed { indice, id ->
                            imagemDoExercicioMini(id)?.let { recurso ->
                                Image(
                                    painter = painterResource(id = recurso),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .offset(x = (-14 * indice).dp)
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, Cartao, CircleShape),
                                )
                            }
                        }
                    }
                    Box {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { menu = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("⋮", color = Suave, fontSize = 20.sp)
                        }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(
                                text = { Text(Textos.t("Editar", "Edit")) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Edit, contentDescription = null, tint = Color.White)
                                },
                                onClick = { menu = false; onEditar(rotina) },
                            )
                            DropdownMenuItem(
                                text = { Text(Textos.t("Duplicar", "Duplicate")) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = Color.White)
                                },
                                onClick = { menu = false; onDuplicar(rotina) },
                            )
                            DropdownMenuItem(
                                text = { Text(Textos.t("Apagar", "Delete"), color = Color(0xFFFF6B6B)) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Delete, contentDescription = null, tint = Color(0xFFFF6B6B))
                                },
                                onClick = { menu = false; aApagar = rotina },
                            )
                        }
                    }
                }
                Button(
                    onClick = { onComecar(rotina) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Destaque),
                ) {
                    Text(
                        Textos.t("COMEÇAR", "START") + "  ▶",
                        color = Color(0xFF0B0E14),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                    )
                }
            }
        }

        if (rotinas.isNotEmpty()) {
            TextButton(
                onClick = {
                    onOrdenar(rotinas.map { r -> r.copy(alvos = r.alvos.sortedBy { pontuacao(it.id) }) })
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    Textos.t("Ordenar exercícios por rank", "Sort exercises by rank"),
                    color = Suave,
                    fontSize = 13.sp,
                )
            }
        }
    }
}

@Composable
fun EcraRotinaDetalhe(
    rotina: Rotina,
    resumo: Resumo,
    series: List<Serie>,
    onExercicio: (String) -> Unit = {},
    onGuardar: (Rotina) -> Unit,
    onComecar: () -> Unit,
    onVoltar: () -> Unit,
) {
    var nome by rememberSaveable(rotina.id) { mutableStateOf(rotina.nome) }
    val escolhidos = remember(rotina.id) { mutableStateListOf<AlvoExercicio>().apply { addAll(rotina.alvos) } }
    val recordes = remember(series, rotina.id) { recordesPorExercicio(series, rotina.exercicios.toSet()) }

    var aEscolher by remember { mutableStateOf(false) }
    var aReordenar by remember { mutableStateOf(false) }
    var musculosFiltrados by remember { mutableStateOf(setOf<String>()) }

    if (aReordenar) {
        EcraReordenarExercicios(
            iniciais = escolhidos.toList(),
            onGuardar = { novos ->
                escolhidos.clear()
                escolhidos.addAll(novos)
                aReordenar = false
            },
            onFechar = { aReordenar = false },
        )
        return
    }

    if (aEscolher) {
        EcraSelecaoExercicio(
            catalogo = Popularidade.ordenar(StandardsData.todos),
            escolhido = "",
            onEscolher = {},
            onVoltar = { aEscolher = false },
            rankDo = { e ->
                resumo.porId(e.id)?.let { r -> r.posicao to r.progresso }
            },
            multiplos = escolhidos.map { it.id },
            onAlternar = { id ->
                val existente = escolhidos.firstOrNull { it.id == id }
                if (existente != null) escolhidos.remove(existente) else escolhidos.add(AlvoExercicio(id))
            },
            onConcluir = { aEscolher = false },
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "‹",
                color = Color.White,
                fontSize = 24.sp,
                modifier = Modifier
                    .clickable { onVoltar() }
                    .padding(end = 10.dp),
            )
            Text(
                Textos.t("Workout", "Workout"),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Text(
                "✓",
                color = Destaque,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable {
                        onGuardar(Rotina(rotina.id, nome.ifBlank { "Rotina" }, escolhidos.toList()))
                    }
                    .padding(start = 8.dp),
            )
        }
        GymCard {
            TituloSeccao(Textos.t("Nome da rotina", "Workout name"))
            OutlinedTextField(
                value = nome,
                onValueChange = { nome = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
        GymCard {
            TituloSeccao(Textos.t("Exercícios (${escolhidos.size})", "Exercises (${escolhidos.size})"))
            escolhidos.forEachIndexed { indice, alvo ->
                val entry = StandardsData.porId(alvo.id) ?: return@forEachIndexed
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onExercicio(alvo.id) },
                    ) {
                        imagemDoExercicioMini(entry.id)?.let { recurso ->
                            Image(
                                painter = painterResource(id = recurso),
                                contentDescription = entry.nome,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                            )
                        }
                        Spacer(Modifier.size(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                entry.nome,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            linhaDeRecorde(recordes[alvo.id], resumo.porId(alvo.id))
                        }
                        var menu by remember(alvo.id) { mutableStateOf(false) }
                        Box {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { menu = true },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("⋮", color = Suave, fontSize = 18.sp)
                            }
                            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                DropdownMenuItem(
                                    text = { Text(Textos.t("Reordenar", "Reorder")) },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.SwapVert, contentDescription = null, tint = Color.White)
                                    },
                                    onClick = { menu = false; aReordenar = true },
                                )
                                DropdownMenuItem(
                                    text = { Text(Textos.t("Remover", "Remove"), color = Color(0xFFFF6B6B)) },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.Delete, contentDescription = null, tint = Color(0xFFFF6B6B))
                                    },
                                    onClick = { menu = false; escolhidos.remove(alvo) },
                                )
                            }
                        }
                    }
                    val anteriores = anterioresDoExercicio(series, alvo.id, rotina.id, alvo.series)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            Textos.t("SÉRIE", "SET"),
                            color = Suave,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(34.dp),
                        )
                        Text(
                            Textos.t("ANTERIOR", "PREV"),
                            color = Suave,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1.1f),
                        )
                        Text(
                            "KG",
                            color = Suave,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            "REPS",
                            color = Suave,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(38.dp))
                    }
                    for (serie in 0 until alvo.series) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(34.dp)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF0F1420))
                                    .border(1.dp, Color(0xFF2A3345), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("${serie + 1}", color = Color.White, fontSize = 13.sp)
                            }
                            Spacer(Modifier.width(6.dp))
                            val anterior = anteriores.getOrNull(serie)
                            Box(
                                modifier = Modifier
                                    .weight(1.1f)
                                    .height(36.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    if (anterior == null) "—"
                                    else ("%.1f".format(anterior.pesoKg)).removeSuffix(".0") + " × " + anterior.reps,
                                    color = Suave,
                                    fontSize = 12.sp,
                                )
                            }
                            CampoNumero(
                                valor = alvo.kg(serie),
                                dica = "—",
                                modifier = Modifier.weight(1f),
                                onMudar = { texto ->
                                    val lista = alvo.kgPorSerie.toMutableList()
                                    while (lista.size <= serie) lista.add("")
                                    lista[serie] = texto
                                    escolhidos[indice] = alvo.copy(kgPorSerie = lista)
                                },
                            )
                            Spacer(Modifier.width(8.dp))
                            CampoNumero(
                                valor = alvo.repsDaSerie(serie),
                                dica = "${alvo.reps}",
                                modifier = Modifier.weight(1f),
                                onMudar = { texto ->
                                    val lista = alvo.repsPorSerie.toMutableList()
                                    while (lista.size <= serie) lista.add("")
                                    lista[serie] = texto
                                    escolhidos[indice] = alvo.copy(repsPorSerie = lista)
                                },
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE5484D))
                                    .clickable {
                                        escolhidos[indice] = alvo.copy(
                                            series = (alvo.series - 1).coerceAtLeast(1),
                                        )
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("−", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text(
                        "＋ " + Textos.t("ADICIONAR SÉRIE", "ADD SET"),
                        color = Destaque,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .clickable {
                                val lista = alvo.kgPorSerie.toMutableList()
                                while (lista.size < alvo.series) lista.add("")
                                escolhidos[indice] = alvo.copy(
                                    series = (alvo.series + 1).coerceAtMost(10),
                                    kgPorSerie = lista,
                                )
                            },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { aEscolher = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Destaque),
                ) {
                    Text(
                        "＋  " + Textos.t("Exercício", "Exercise"),
                        color = Color(0xFF0B0E14),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

    }
}

@Composable
private fun EscolherExercicioTreino(jaEscolhidos: Set<String>, onEscolher: (String) -> Unit) {
    var procura by remember { mutableStateOf("") }
    val todos = remember {
        StandardsData.todos.filter { it.id !in jaEscolhidos }.sortedBy { it.nome }
    }
    val filtrados = remember(procura) {
        if (procura.isBlank()) todos
        else todos.filter { it.nome.contains(procura, ignoreCase = true) }
    }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            Textos.t("Adicionar exercício", "Add exercise"),
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(10.dp))
        BasicTextField(
            value = procura,
            onValueChange = { procura = it },
            singleLine = true,
            textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
            cursorBrush = androidx.compose.ui.graphics.SolidColor(Destaque),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF1B2130))
                .padding(12.dp),
            decorationBox = { interno ->
                if (procura.isEmpty()) Text(Textos.t("Procurar", "Search"), color = Suave, fontSize = 14.sp)
                interno()
            },
        )
        Spacer(Modifier.height(10.dp))
        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(filtrados.size) { indice ->
                val entry = filtrados[indice]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1B2130))
                        .clickable { onEscolher(entry.id) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    imagemDoExercicioMini(entry.id)?.let { recurso ->
                        Image(
                            painter = painterResource(id = recurso),
                            contentDescription = entry.nome,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)),
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(entry.nome, color = Color.White, fontSize = 14.sp)
                }
            }
        }
    }
}

private fun comNota(serie: Serie, perfil: Perfil): Serie {
    val entry = StandardsData.porId(serie.exercicioId) ?: return serie
    val lim = RankEngine.limiares(entry, perfil.sexo, perfil.pesoKg, perfil.idade)
    if (lim.isEmpty) return serie
    val um = RankEngine.umRM(serie.pesoKg + perfil.pesoKg * entry.fracao, serie.reps)
    val pos = lim.posicao(um)
    val nota = if (pos.isOlympia) 21 + lim.lpOlympia(um) / 99.0 else pos.index + lim.progresso(um, pos)
    return serie.copy(pontuacao = nota)
}

@Composable
private fun RelogioTreino(inicio: Long, fimDescanso: Long, modifier: Modifier = Modifier) {
    var agora by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(fimDescanso) {
        while (true) {
            agora = System.currentTimeMillis()
            delay(1000)
        }
    }
    val descanso = maxOf(0, ((fimDescanso - agora) / 1000).toInt())
    val segundos = maxOf(0, ((agora - inicio) / 1000).toInt())
    val mostrado = if (descanso > 0) descanso else segundos
    Text(
        String.format("%02d:%02d", mostrado / 60, mostrado % 60),
        color = if (descanso > 0) Destaque else Color.White,
        fontSize = 26.sp,
        fontWeight = FontWeight.Medium,
        modifier = modifier,
        textAlign = TextAlign.Center,
    )
}

@Composable
fun EcraTreinoAtivo(
    rotina: Rotina,
    perfil: Perfil? = null,
    inicio: Long = System.currentTimeMillis(),
    descansoFim: Long = 0L,
    registosIniciais: List<Serie> = emptyList(),
    extras: List<String> = emptyList(),
    removidos: List<String> = emptyList(),
    onRemoverSerie: (String, Int) -> Unit = { _, _ -> },
    onAdicionarExercicio: (String) -> Unit = {},
    onRemoverExercicio: (String) -> Unit = {},
    descansoSegundos: Int,
    resumo: Resumo,
    seriesAnteriores: List<Serie>,
    onSerie: (Serie) -> Unit = {},
    onDescanso: (Long) -> Unit = {},
    onSubmeter: (List<Serie>) -> Unit,
    onVoltar: () -> Unit,
) {
    var fimDescanso by remember { mutableLongStateOf(descansoFim) }
    LaunchedEffect(descansoFim) { if (descansoFim > 0L) fimDescanso = descansoFim }
    val registos = remember { mutableStateListOf<Serie>().apply { addAll(registosIniciais) } }
    var aEscolherExercicio by remember { mutableStateOf(false) }
    var aRemoverExercicio by remember { mutableStateOf<String?>(null) }
    var seriesExtras by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    val alvos = remember(rotina, extras, removidos) {
        rotina.alvos.filter { it.id !in removidos } +
            extras.filter { id -> id !in rotina.exercicios && id !in removidos }
                .mapNotNull { id -> StandardsData.porId(id)?.let { AlvoExercicio(id, 2, 10) } }
    }
    var resumoFinal by remember { mutableStateOf<List<EntradaResumo>?>(null) }
    var ganhoGeralFinal by remember { mutableIntStateOf(0) }
    var aCancelar by remember { mutableStateOf(false) }
    val recordes = remember(seriesAnteriores, rotina.id) {
        recordesPorExercicio(seriesAnteriores, rotina.exercicios.toSet())
    }


    if (aEscolherExercicio) {
        EcraSelecaoExercicio(
            catalogo = StandardsData.todos.filter { entrada -> alvos.none { it.id == entrada.id } },
            escolhido = "",
            onEscolher = { id ->
                onAdicionarExercicio(id)
                aEscolherExercicio = false
            },
            onVoltar = { aEscolherExercicio = false },
        )
        return
    }

    if (resumoFinal != null) {
        ResumoTreino(
            entradas = resumoFinal.orEmpty(),
            resumo = resumo,
            ganhoGeral = ganhoGeralFinal,
            onContinuar = onVoltar,
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .size(26.dp)
                    .clickable { onVoltar() },
            )
            Spacer(Modifier.width(10.dp))
            RelogioTreino(inicio = inicio, fimDescanso = fimDescanso, modifier = Modifier.weight(1f))
            Text(
                "✓",
                color = Destaque,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable {
                        resumoFinal = calcularResumo(alvos.toList(), registos.toList(), resumo)
                        ganhoGeralFinal = perfil?.let { p ->
                            val antes = pt.ipleiria.gymrank.data.Resumo.calcular(p, seriesAnteriores.map { comNota(it, p) }).geral
                            val depois = pt.ipleiria.gymrank.data.Resumo.calcular(
                                p,
                                (seriesAnteriores + registos.toList()).map { comNota(it, p) },
                            ).geral
                            if (depois != null && antes != null) Math.max(0, Math.round((depois - antes) * 100).toInt()) else 0
                        } ?: 0
                        onSubmeter(registos.toList())
                    }
                    .padding(start = 8.dp, end = 4.dp),
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            alvos.forEach { alvo ->
                val entry = StandardsData.porId(alvo.id) ?: return@forEach
                val expandido = true
                val doExercicio = registos.filter { it.exercicioId == alvo.id }
                val anterior = recordes[alvo.id]

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Cartao)
        
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        imagemDoExercicioMini(alvo.id)?.let { recurso ->
                            Image(
                                painter = painterResource(id = recurso),
                                contentDescription = entry.nome,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(entry.nome, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                            linhaDeRecorde(anterior, resumo.porId(alvo.id))
                        }
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = null,
                            tint = Color(0xFFFF6B6B),
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { aRemoverExercicio = alvo.id },
                        )
                    }

                    if (expandido) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                Textos.t("SÉRIE", "SET"),
                                color = Suave,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(0.6f),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                Textos.t("ANTERIOR", "PREV"),
                                color = Suave,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "KG",
                                color = Suave,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "REPS",
                                color = Suave,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(38.dp))
                        }
                        val totalSeries = alvo.series + (seriesExtras[alvo.id] ?: 0)
                        for (numero in 1..totalSeries) {
                            val registada = doExercicio.firstOrNull { it.numero == numero }
                            val feito = registada != null
                            LinhaSerieTreino(
                                numero = numero,
                                anterior = anterior?.first
                                    ?.takeIf { numero == 1 }
                                    ?.let { ("%.1f".format(it.pesoKg)).removeSuffix(".0") + " × " + it.reps },
                                kg = registada?.let {
                                    ("%.1f".format(it.pesoKg)).removeSuffix(".0")
                                } ?: "",
                                reps = registada?.reps?.toString() ?: alvo.repsDaSerie(numero - 1),
                                feito = feito,
                                onRegistar = { kg, reps ->
                                    val peso = kg.toDoubleOrNull() ?: 0.0
                                    if (feito) {
                                        val indice = registos.indexOfLast { it.exercicioId == alvo.id && it.numero == numero }
                                        if (indice >= 0) registos.removeAt(indice)
                                        onRemoverSerie(alvo.id, numero)
                                    } else if (peso > 0 && reps > 0) {
                                        val nova = Serie(
                                            exercicioId = alvo.id,
                                            pesoKg = peso,
                                            reps = reps,
                                            data = System.currentTimeMillis(),
                                            rotinaId = rotina.id,
                                            numero = numero,
                                        )
                                        registos.add(nova)
                                        onSerie(nova)
                                        fimDescanso = System.currentTimeMillis() + descansoSegundos * 1000L
                                        onDescanso(fimDescanso)
                                    }
                                },
                            )
                        }
                        Text(
                            "＋ " + Textos.t("ADICIONAR SÉRIE", "ADD SET"),
                            color = Destaque,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Cartao)
                                .clickable {
                                    seriesExtras = seriesExtras + (alvo.id to ((seriesExtras[alvo.id] ?: 0) + 1))
                                }
                                .padding(vertical = 10.dp),
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "＋ " + Textos.t("Adicionar exercício", "Add exercise"),
                color = Destaque,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Cartao)
                    .clickable { aEscolherExercicio = true }
                    .padding(vertical = 14.dp),
            )
            Spacer(Modifier.height(16.dp))
        }
    }

    aRemoverExercicio?.let { id ->
        AlertDialog(
            onDismissRequest = { aRemoverExercicio = null },
            containerColor = Cartao,
            title = { Text(Textos.t("Apagar exercício?", "Remove exercise?"), color = Color.White) },
            text = {
                Text(
                    Textos.t("Sai deste treino e as séries dele são apagadas.", "It leaves this workout and its sets are deleted."),
                    color = Suave,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRemoverExercicio(id)
                    aRemoverExercicio = null
                }) { Text(Textos.t("Apagar", "Delete"), color = Color(0xFFFF6B6B)) }
            },
            dismissButton = {
                TextButton(onClick = { aRemoverExercicio = null }) { Text(Textos.t("Voltar", "Back"), color = Destaque) }
            },
        )
    }
    if (aCancelar) {
        AlertDialog(
            onDismissRequest = { aCancelar = false },
            title = { Text(Textos.t("Cancelar o treino?", "Cancel this workout?"), color = Color.White) },
            text = {
                Text(
                    Textos.t(
                        "As séries que registaste neste treino perdem-se.",
                        "The sets you logged in this workout will be lost.",
                    ),
                    color = Color(0xFFC9D0DE),
                )
            },
            confirmButton = {
                TextButton(onClick = { aCancelar = false; onVoltar() }) {
                    Text(Textos.t("Cancelar treino", "Cancel workout"), color = Color(0xFFFF6B6B))
                }
            },
            dismissButton = {
                TextButton(onClick = { aCancelar = false }) { Text(Textos.t("Continuar", "Keep going"), color = Destaque) }
            },
        )
    }
}

@Composable
private fun LinhaSerieTreino(
    numero: Int,
    anterior: String?,
    kg: String,
    reps: String,
    feito: Boolean,
    onRegistar: (String, Int) -> Unit,
) {
    var peso by remember { mutableStateOf(kg) }
    var repet by remember { mutableStateOf(reps) }
    val focos = androidx.compose.ui.platform.LocalFocusManager.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (feito) Color(0xFF14301F) else Color.Transparent)
            .padding(horizontal = 2.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(0.6f)
                .height(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (feito) Color(0xFF1D4A2C) else Color(0xFF1B2130)),
            contentAlignment = Alignment.Center,
        ) {
            Text("$numero", color = if (feito) Color(0xFF4ADE80) else Color.White, fontSize = 14.sp)
        }
        Spacer(Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF1B2130)),
            contentAlignment = Alignment.Center,
        ) {
            Text(anterior ?: "—", color = Suave, fontSize = 13.sp)
        }
        Spacer(Modifier.width(6.dp))
        CampoNumero(
            valor = peso,
            dica = "—",
            modifier = Modifier.weight(1f),
            onMudar = { peso = it },
        )
        Spacer(Modifier.width(6.dp))
        CampoNumero(
            valor = repet,
            dica = "10",
            modifier = Modifier.weight(1f),
            onMudar = { repet = it },
        )
        Spacer(Modifier.width(6.dp))
        Text(
            "✓",
            color = if (feito) Color(0xFF4ADE80) else Suave,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clickable {
                    focos.clearFocus()
                    onRegistar(peso, repet.toIntOrNull() ?: 0)
                }
                .padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

data class EntradaResumo(
    val nome: String,
    val exercicioId: String,
    val lpGanho: Int,
    val posicao: RankPosition,
    val subiuRank: Boolean,
    val progresso: Float = 0f,
    val lpTotal: Int = 0,
    val novo: Boolean = false,
)

private fun calcularResumo(
    alvos: List<AlvoExercicio>,
    registos: List<Serie>,
    resumo: Resumo,
): List<EntradaResumo> {
    return alvos.mapNotNull { alvo ->
        val entry = StandardsData.porId(alvo.id) ?: return@mapNotNull null
        val meus = registos.filter { it.exercicioId == alvo.id }
        if (meus.isEmpty()) return@mapNotNull null
        val item = resumo.porId(alvo.id)
        val limiares = item?.limiares
            ?: RankEngine.limiares(entry, resumo.perfil.sexo, resumo.perfil.pesoKg, resumo.perfil.idade)
        val melhor = meus.maxByOrNull { RankEngine.umRM(it.pesoKg, it.reps) }
        val umRM = melhor?.let { RankEngine.umRM(it.pesoKg, it.reps) }
        val novaPosicao = if (limiares != null && umRM != null) limiares.posicao(umRM) else item?.posicao
        val progressoAntes = item?.progresso ?: 0.0
        val progressoDepois = if (limiares != null && umRM != null && novaPosicao != null) {
            limiares.progresso(umRM, novaPosicao)
        } else progressoAntes
        val pontosAntes = item?.posicao?.let { it.index + item.progresso } ?: 0.0
        val pontosDepois = when {
            novaPosicao == null -> pontosAntes
            novaPosicao.isOlympia -> 21.0
            else -> novaPosicao.index + progressoDepois
        }
        val diferenca = pontosDepois - pontosAntes
        val ganho = Math.round(diferenca * 100).toInt().coerceAtLeast(0)
        val fraccao = if (novaPosicao?.isOlympia == true) 1f else (pontosDepois % 1.0).toFloat()
        EntradaResumo(
            nome = entry.nome,
            exercicioId = alvo.id,
            lpGanho = ganho,
            posicao = novaPosicao ?: item?.posicao ?: RankPosition(Rank.BRONZE, 1),
            subiuRank = item != null && novaPosicao != null && novaPosicao.index > item.posicao.index,
            progresso = if (diferenca > 0) fraccao else 0f,
            lpTotal = if (limiares.isEmpty || umRM == null) 0
            else if (novaPosicao?.isOlympia == true) limiares.lpOlympia(umRM)
            else Math.round(progressoDepois * 99).toInt(),
            novo = item == null,
        )
    }
}

@Composable
private fun BarraAnimada(progresso: Float, cor: Color) {
    var alvo by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(progresso) {
        delay(120)
        alvo = progresso.coerceIn(0f, 1f)
    }
    val valor by animateFloatAsState(
        targetValue = alvo,
        animationSpec = tween(durationMillis = 800, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "barraExercicio",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(Linha),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(valor)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(cor),
        )
    }
}

@Composable
private fun ResumoTreino(
    entradas: List<EntradaResumo>,
    resumo: Resumo,
    ganhoGeral: Int,
    onContinuar: () -> Unit,
) {
    val ganho = ganhoGeral
    val lpAtual = resumo.lpGeral ?: 0
    var alvoGlobal by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(lpAtual) {
        delay(80)
        alvoGlobal = (lpAtual / 99f).coerceIn(0f, 1f)
    }
    val progresso by animateFloatAsState(
        targetValue = alvoGlobal,
        animationSpec = tween(durationMillis = 900, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        label = "barraGlobal",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            Textos.t("Treino concluído", "Workout done"),
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            val geral = resumo.geral
            val posicaoGeral = geral?.let { RankEngine.posicaoPorPontuacao(it) }
            val corGeral = posicaoGeral?.cor ?: Suave
            if (posicaoGeral != null) {
                RankBadge(posicao = posicaoGeral, compacto = false)
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        (resumo.lpGeral ?: 0).toString() + " LP",
                        color = corGeral,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "+" + ganho,
                        color = Suave,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 2.dp),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Linha),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progresso.coerceIn(0f, 1f))
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(corGeral),
                    )
                }
            }
        }

        entradas.forEach { entrada ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Cartao)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                imagemDoExercicioMini(entrada.exercicioId)?.let { recurso ->
                    Image(
                        painter = painterResource(id = recurso),
                        contentDescription = entrada.nome,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp)),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(entrada.nome, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RankBadge(posicao = entrada.posicao, compacto = true)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            entrada.lpTotal.toString() + " LP",
                            color = entrada.posicao.cor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        if (!entrada.novo) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "+" + entrada.lpGanho,
                                color = Suave,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    BarraAnimada(progresso = entrada.progresso, cor = entrada.posicao.cor)
                }
            }
        }

        Button(
            onClick = onContinuar,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Destaque),
        ) {
            Text(
                Textos.t("CONTINUAR", "CONTINUE"),
                color = Color(0xFF0B0E14),
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
            )
        }
    }
}


@Composable
fun CorpoDoWorkout(musculos: Set<Muscle>, altura: Int = 210) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(altura.dp),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = pt.ipleiria.gymrank.R.drawable.corpo2t_base),
            contentDescription = null,
            modifier = Modifier.fillMaxHeight(),
            contentScale = ContentScale.Fit,
        )
        musculos.forEach { musculo ->
            Image(
                painter = painterResource(id = drawableDoMusculoFino(musculo)),
                contentDescription = null,
                modifier = Modifier.fillMaxHeight(),
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(Destaque),
            )
        }
    }
}

@Composable
fun EcraWorkoutDetalhe(
    rotina: Rotina,
    series: List<Serie>,
    resumo: Resumo,
    onComecar: () -> Unit,
    onEditar: () -> Unit,
    onApagar: () -> Unit,
    onVoltar: () -> Unit,
    onExercicio: (String) -> Unit = {},
) {
    var menu by remember { mutableStateOf(false) }
    var aApagar by remember { mutableStateOf(false) }
    val musculos = remember(rotina.id) {
        rotina.alvos.mapNotNull { StandardsData.porId(it.id)?.musculo }.toSet()
    }
    val recordes = remember(series) { recordesPorExercicio(series) }
    val anteriores = remember(series, rotina.id) {
        rotina.alvos.associate { it.id to anterioresDoExercicio(series, it.id, rotina.id, it.series) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "‹",
                        color = Color.White,
                        fontSize = 24.sp,
                        modifier = Modifier
                            .clickable { onVoltar() }
                            .padding(end = 10.dp),
                    )
                    Text(
                        rotina.nome,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Box {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { menu = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("⋮", color = Suave, fontSize = 20.sp)
                        }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(
                                text = { Text(Textos.t("Editar", "Edit")) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Edit, contentDescription = null, tint = Color.White)
                                },
                                onClick = { menu = false; onEditar() },
                            )
                            DropdownMenuItem(
                                text = { Text(Textos.t("Apagar", "Delete"), color = Color(0xFFFF6B6B)) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Delete, contentDescription = null, tint = Color(0xFFFF6B6B))
                                },
                                onClick = { menu = false; aApagar = true },
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    Textos.t("Visão geral", "Overview"),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Cartao)
                        .padding(vertical = 6.dp),
                ) {
                    if (musculos.isEmpty()) {
                        PaddingBox { Legenda(Textos.t("Adiciona exercícios para ver os músculos.", "Add exercises to see the muscles.")) }
                    } else {
                        CorpoDoWorkout(musculos, altura = 190)
                    }
                }
            }
            item {
                Text(
                    Textos.t("Conteúdo do workout", "Workout content"),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            items(rotina.alvos, key = { it.id }) { alvo ->
                val entry = StandardsData.porId(alvo.id)
                if (entry != null) {
                    val anterioresDoAlvo = anteriores[alvo.id].orEmpty()
                    GymCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onExercicio(alvo.id) },
                        ) {
                            imagemDoExercicioMini(alvo.id)?.let { recurso ->
                                Image(
                                    painter = painterResource(id = recurso),
                                    contentDescription = entry.nome,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                )
                            }
                            Spacer(Modifier.size(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(entry.nome, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                linhaDeRecorde(recordes[alvo.id], resumo.porId(alvo.id))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                Textos.t("SÉRIE", "SET"),
                                color = Suave,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                Textos.t("ANTERIOR", "PREV"),
                                color = Suave,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "KG",
                                color = Suave,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1.1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "REPS",
                                color = Suave,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1.1f),
                            )
                        }
                        for (indice in 0 until alvo.series) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "${indice + 1}",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    anterioresDoAlvo.getOrNull(indice)?.let {
                                        ("%.1f".format(it.pesoKg)).removeSuffix(".0") + " × " + it.reps
                                    } ?: "—",
                                    color = Suave,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f),
                                )
                                CaixaVazia()
                                Spacer(Modifier.size(8.dp))
                                CaixaVazia()
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Fundo)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Button(
                onClick = onComecar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Destaque),
            ) {
                Text(
                    Textos.t("COMEÇAR TREINO", "START ROUTINE") + "  ▶",
                    color = Color(0xFF0B0E14),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                )
            }
        }
    }

    if (aApagar) {
        AlertDialog(
            onDismissRequest = { aApagar = false },
            title = { Text(Textos.t("Apagar este workout?", "Delete this workout?"), color = Color.White) },
            text = {
                Text(
                    Textos.t("O workout e os registos associados desaparecem.", "The workout and its records are removed."),
                    color = Color(0xFFC9D0DE),
                )
            },
            confirmButton = {
                TextButton(onClick = { aApagar = false; onApagar() }) {
                    Text(Textos.t("Apagar", "Delete"), color = Color(0xFFFF6B6B))
                }
            },
            dismissButton = {
                TextButton(onClick = { aApagar = false }) { Text(Textos.t("Cancelar", "Cancel"), color = Destaque) }
            },
        )
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.CaixaVazia() {
    Box(
        modifier = Modifier
            .weight(1.1f)
            .height(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0F1420))
            .border(1.dp, Color(0xFF2A3345), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text("–", color = Suave, fontSize = 12.sp)
    }
}

@Composable
private fun Contador(
    rotulo: String,
    valor: Int,
    minimo: Int,
    maximo: Int,
    onMudar: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0F1420))
            .border(1.dp, Color(0xFF2A3345), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            rotulo,
            color = Suave,
            fontSize = 11.sp,
            modifier = Modifier.weight(1f),
        )
        Text(
            "−",
            color = if (valor > minimo) Destaque else Suave,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clickable { if (valor > minimo) onMudar(valor - 1) }
                .padding(horizontal = 8.dp),
        )
        Text("$valor", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text(
            "+",
            color = if (valor < maximo) Destaque else Suave,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clickable { if (valor < maximo) onMudar(valor + 1) }
                .padding(horizontal = 8.dp),
        )
    }
}

private fun drawableDoMusculoFino(musculo: Muscle): Int {
    return try {
        pt.ipleiria.gymrank.R.drawable::class.java
            .getField("corpo2t_" + musculo.name.lowercase())
            .getInt(null)
    } catch (erro: Exception) {
        pt.ipleiria.gymrank.R.drawable.corpo2t_base
    }
}

@Composable
fun EcraReordenarExercicios(
    iniciais: List<AlvoExercicio>,
    onGuardar: (List<AlvoExercicio>) -> Unit,
    onFechar: () -> Unit,
) {
    val lista = remember { mutableStateListOf<AlvoExercicio>().apply { addAll(iniciais) } }
    var indiceArrastado by remember { mutableStateOf<Int?>(null) }
    var deslocamento by remember { mutableFloatStateOf(0f) }
    val densidade = LocalDensity.current
    val alturaLinha = with(densidade) { 76.dp.toPx() }

    val alvo = indiceArrastado?.let { origem ->
        (origem + Math.round(deslocamento / alturaLinha)).coerceIn(0, lista.lastIndex)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onFechar() },
                contentAlignment = Alignment.Center,
            ) {
                Text("✕", color = Color.White, fontSize = 18.sp)
            }
            Spacer(Modifier.width(14.dp))
            Text(
                Textos.t("Reordenar exercícios", "Reorder Exercises"),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Text(
                "✓",
                color = Destaque,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable { onGuardar(lista.toList()) }
                    .padding(start = 8.dp),
            )
        }

        Spacer(Modifier.height(18.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            lista.forEachIndexed { indice, alvoItem ->
                val entry = StandardsData.porId(alvoItem.id)
                val arrastado = indiceArrastado == indice
                val desvio = when {
                    indiceArrastado == null -> 0f
                    arrastado -> deslocamento
                    indiceArrastado!! < indice && indice <= (alvo ?: indice) -> -alturaLinha
                    indiceArrastado!! > indice && indice >= (alvo ?: indice) -> alturaLinha
                    else -> 0f
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .offset(y = with(densidade) { desvio.toDp() })
                        .zIndex(if (arrastado) 1f else 0f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (arrastado) Cartao2 else Cartao)
                        .height(66.dp)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    imagemDoExercicioMini(alvoItem.id)?.let { recurso ->
                        Image(
                            painter = painterResource(id = recurso),
                            contentDescription = entry?.nome,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                    }
                    Spacer(Modifier.size(12.dp))
                    Text(
                        entry?.nome ?: alvoItem.id,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .pointerInput(indice) {
                                detectDragGestures(
                                    onDragStart = {
                                        indiceArrastado = indice
                                        deslocamento = 0f
                                    },
                                    onDragEnd = {
                                        val origem = indiceArrastado
                                        val destino = alvo
                                        if (origem != null && destino != null && origem != destino) {
                                            val item = lista.removeAt(origem)
                                            lista.add(destino, item)
                                        }
                                        indiceArrastado = null
                                        deslocamento = 0f
                                    },
                                    onDragCancel = {
                                        indiceArrastado = null
                                        deslocamento = 0f
                                    },
                                ) { mudanca, arrasto ->
                                    mudanca.consume()
                                    deslocamento += arrasto.y
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            repeat(3) {
                                Box(
                                    modifier = Modifier
                                        .width(18.dp)
                                        .height(2.dp)
                                        .background(Suave),
                                )
                            }
                        }
                    }
                }
            }
        }

    }
}

@Composable
private fun CampoNumero(
    valor: String,
    dica: String,
    modifier: Modifier = Modifier,
    onMudar: (String) -> Unit,
) {
    var campo by remember {
        mutableStateOf(TextFieldValue(valor, TextRange(valor.length, valor.length)))
    }
    LaunchedEffect(valor) {
        if (valor != campo.text) {
            campo = TextFieldValue(valor, TextRange(valor.length, valor.length))
        }
    }
    BasicTextField(
        value = campo,
        onValueChange = { novo ->
            val limpo = novo.copy(text = novo.text.replace(',', '.'))
            campo = limpo
            onMudar(limpo.text)
        },
        singleLine = true,
        textStyle = TextStyle(color = Color.White, fontSize = 15.sp, textAlign = TextAlign.Center),
        cursorBrush = androidx.compose.ui.graphics.SolidColor(Destaque),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier.onFocusChanged { estado ->
            if (estado.isFocused && campo.selection != TextRange(campo.text.length, campo.text.length)) {
                campo = campo.copy(selection = TextRange(campo.text.length, campo.text.length))
            }
        },
        decorationBox = { interno ->
            Box(
                modifier = Modifier
                    .height(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0F1420))
                    .border(1.dp, Color(0xFF2A3345), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (campo.text.isEmpty()) {
                    Text(dica, color = Suave, fontSize = 13.sp)
                }
                interno()
            }
        },
    )
}

internal fun anterioresDoExercicio(
    series: List<Serie>,
    exercicioId: String,
    rotinaId: String,
    total: Int,
): List<Serie> {
    val deste = series.filter { it.exercicioId == exercicioId && it.rotinaId == rotinaId }
    val base = if (deste.isNotEmpty()) deste else series.filter { it.exercicioId == exercicioId }
    if (base.isEmpty()) return emptyList()
    val ultima = base.maxOf { it.data }
    val doDia = base.filter { mesmoDia(it.data, ultima) }.sortedBy { it.data }
    return doDia.takeLast(kotlin.math.max(1, total))
}

internal fun recordesPorExercicio(
    series: List<Serie>,
    ids: Set<String>? = null,
): Map<String, Pair<Serie, Double>> =
    series.asSequence().filter { ids == null || it.exercicioId in ids }.groupBy { it.exercicioId }.mapValues { (_, lista) ->
        val melhor = lista.maxByOrNull { RankEngine.umRM(it.pesoKg, it.reps) }
        melhor?.let { it to RankEngine.umRM(it.pesoKg, it.reps) }
    }.filterValues { it != null }.mapValues { it.value!! }

internal fun recordeDoExercicio(series: List<Serie>, exercicioId: String): Pair<Serie, Double>? {
    val minhas = series.filter { it.exercicioId == exercicioId }
    val melhor = minhas.maxByOrNull { RankEngine.umRM(it.pesoKg, it.reps) } ?: return null
    return melhor to RankEngine.umRM(melhor.pesoKg, melhor.reps)
}

private fun mesmoDia(a: Long, b: Long): Boolean {
    val ca = java.util.Calendar.getInstance().apply { timeInMillis = a }
    val cb = java.util.Calendar.getInstance().apply { timeInMillis = b }
    return ca.get(java.util.Calendar.YEAR) == cb.get(java.util.Calendar.YEAR) &&
        ca.get(java.util.Calendar.DAY_OF_YEAR) == cb.get(java.util.Calendar.DAY_OF_YEAR)
}

@Composable
private fun PaddingBox(conteudo: @Composable () -> Unit) {
    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        conteudo()
    }
}

@Composable
private fun linhaDeRecorde(recorde: Pair<Serie, Double>?, item: RankExercicio?) {
    if (recorde == null) return
    val (serie, umRM) = recorde
    val posicao = item?.posicao
    val rank = item?.lp?.let { lp -> posicao?.nome + " · " + lp + " LP" }
    val estilo = when {
        posicao == null -> TextStyle(color = Color(0xFFF0B429))
        posicao.isOlympia -> TextStyle(
            brush = Brush.linearGradient(
                listOf(Color(0xFFB2A0FF), Color(0xFF6C8FE6), Color(0xFFF2F4F8)),
            ),
        )
        else -> TextStyle(color = posicao.cor)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (posicao != null) {
            Image(
                painter = painterResource(id = posicao.rank.icone),
                contentDescription = null,
                modifier = Modifier
                    .size(12.dp)
                    .padding(end = 4.dp),
                colorFilter = ColorFilter.tint(
                    if (posicao.isOlympia) Color(0xFFB2A0FF) else posicao.cor,
                ),
            )
        }
        Text(
            ("%.1f".format(serie.pesoKg)).removeSuffix(".0") + " × " + serie.reps +
                "  ·  " + ("%.1f".format(umRM)).removeSuffix(".0") + " kg",
            style = estilo,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
        )
        if (rank != null) {
            Text(
                "   " + rank,
                style = estilo,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun EcraPerfil(
    perfil: Perfil,
    series: List<Serie>,
    onGuardar: (Perfil) -> Unit,
) {
    var peso by rememberSaveable { mutableStateOf("%.1f".format(perfil.pesoKg)) }
    var idade by rememberSaveable { mutableStateOf(perfil.idade.toString()) }
    var altura by rememberSaveable { mutableStateOf(perfil.alturaCm.toInt().toString()) }
    var descanso by rememberSaveable { mutableIntStateOf(perfil.descansoSegundos) }
    val contexto = androidx.compose.ui.platform.LocalContext.current
    var feminino by rememberSaveable { mutableStateOf(perfil.sexo == Sex.FEMININO) }
    var guardado by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Perfil", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)

        GymCard {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    TituloSeccao("Idade")
                    OutlinedTextField(
                        value = idade,
                        onValueChange = { idade = it.filter { c -> c.isDigit() } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Column(Modifier.weight(1f)) {
                    TituloSeccao("Peso")
                    OutlinedTextField(
                        value = peso,
                        onValueChange = { peso = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Column(Modifier.weight(1f)) {
                    TituloSeccao("Altura")
                    OutlinedTextField(
                        value = altura,
                        onValueChange = { altura = it.filter { c -> c.isDigit() } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                chip("Masculino", !feminino) { feminino = false }
                chip("Feminino", feminino) { feminino = true }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Legenda(Textos.t("Idioma", "Language"))
                }
                chip("PT", !Textos.ingles) {
                    Textos.ingles = false
                    contexto.getSharedPreferences("gymrank", android.content.Context.MODE_PRIVATE)
                        .edit().putBoolean("ingles", false).apply()
                }
                chip("EN", Textos.ingles) {
                    Textos.ingles = true
                    contexto.getSharedPreferences("gymrank", android.content.Context.MODE_PRIVATE)
                        .edit().putBoolean("ingles", true).apply()
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Legenda("Descanso entre exercícios")
                    Legenda("tempo de pausa entre séries")
                }
                BotaoDescanso("−") { descanso = (descanso - 15).coerceAtLeast(15) }
                Text("$descanso s", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center, modifier = Modifier.width(48.dp))
                BotaoDescanso("+") { descanso = (descanso + 15).coerceAtMost(180) }
            }
        }

        Button(
            onClick = {
                guardado = true
                onGuardar(
                    Perfil(
                        idade = idade.toIntOrNull() ?: perfil.idade,
                        pesoKg = peso.toDoubleOrNull() ?: perfil.pesoKg,
                        alturaCm = altura.toDoubleOrNull() ?: perfil.alturaCm,
                        sexo = if (feminino) Sex.FEMININO else Sex.MASCULINO,
                        descansoSegundos = descanso,
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Destaque),
        ) { Text(Textos.t("Guardar alterações", "Save changes"), fontWeight = FontWeight.Bold) }

        GymCard {
            TituloSeccao("Dias de treino")
            Calendario(
                dias = Progresso.diasComTreino(series),
                series = series,
                nomeDo = { id -> StandardsData.porId(id)?.nome ?: id },
                perfil = perfil,
            )
        }



        if (guardado) {
            Text(Textos.t("Perfil actualizado com sucesso.", "Profile updated."), color = Destaque, fontSize = 12.sp)
        }

        Text(
            "Ilustrações: RepDB (repdb.dev) · Ranks: Strength Level (2026)",
            color = Suave.copy(alpha = 0.75f),
            fontSize = 9.sp,
        )
    }
}

@Composable
private fun BotaoDescanso(simbolo: String, acao: () -> Unit) {
    Text(
        simbolo,
        color = Destaque,
        fontSize = 14.sp,
        fontWeight = FontWeight.Black,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(Cartao2)
            .border(1.dp, Linha, CircleShape)
            .clickable { acao() }
            .wrapContentSize(Alignment.Center),
    )
}

@Composable
private fun chip(texto: String, ativo: Boolean, acao: () -> Unit) {
    Text(
        texto,
        color = if (ativo) Destaque else Suave,
        fontSize = 12.sp,
        fontWeight = if (ativo) FontWeight.Bold else FontWeight.Normal,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (ativo) Destaque.copy(alpha = 0.18f) else Cartao2)
            .clickable { acao() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
    )
}

fun novaRotina(): Rotina = Rotina(UUID.randomUUID().toString(), "Nova rotina")

@Composable
fun BarraSessao(
    sessao: pt.ipleiria.gymrank.data.SessaoAtiva,
    onAbrir: () -> Unit,
    onTerminar: () -> Unit,
) {
    var agora by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var aCancelar by remember { mutableStateOf(false) }
    LaunchedEffect(sessao.descansoFim) {
        while (true) {
            agora = System.currentTimeMillis()
            delay(1000)
        }
    }
    val decorrido = sessao.decorrido(agora)
    val descanso = sessao.descansoRestante(agora)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Cartao2)
            .clickable { onAbrir() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            Textos.t("Sessão em curso", "Current session"),
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.width(10.dp))
        Text(
            "%02d:%02d".format(decorrido / 60, decorrido % 60),
            color = Destaque,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
        if (descanso > 0) {
            Spacer(Modifier.width(8.dp))
            Text(
                "⏱ %ds".format(descanso),
                color = Color(0xFFF0B429),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Color(0x22FF6B6B))
                .clickable { aCancelar = true },
            contentAlignment = Alignment.Center,
        ) {
            Text("✕", color = Color(0xFFFF6B6B), fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }

    if (aCancelar) {
        AlertDialog(
            onDismissRequest = { aCancelar = false },
            containerColor = Cartao,
            title = { Text(Textos.t("Cancelar o treino?", "Cancel this workout?"), color = Color.White) },
            text = {
                Text(
                    Textos.t("Perdes o que está registado nesta sessão.", "You lose everything recorded in this session."),
                    color = Suave,
                )
            },
            confirmButton = {
                TextButton(onClick = { aCancelar = false; onTerminar() }) {
                    Text(Textos.t("Cancelar treino", "Cancel workout"), color = Color(0xFFFF6B6B))
                }
            },
            dismissButton = {
                TextButton(onClick = { aCancelar = false }) { Text(Textos.t("Voltar", "Back"), color = Destaque) }
            },
        )
    }
}

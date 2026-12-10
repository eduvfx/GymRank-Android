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

        rotinas.sortedBy { it.nome.lowercase() }.forEach { rotina ->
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

fun novaRotina(): Rotina = Rotina(UUID.randomUUID().toString(), "Nova rotina")

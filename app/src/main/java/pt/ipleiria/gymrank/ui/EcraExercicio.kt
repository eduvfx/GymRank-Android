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

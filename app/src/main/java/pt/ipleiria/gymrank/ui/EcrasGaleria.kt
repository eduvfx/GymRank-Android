package pt.ipleiria.gymrank.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.ipleiria.gymrank.data.Progresso
import pt.ipleiria.gymrank.data.Resumo
import pt.ipleiria.gymrank.engine.BodyPart
import pt.ipleiria.gymrank.engine.Popularidade
import pt.ipleiria.gymrank.engine.StandardsData

@Composable
fun EcraGaleria(resumo: Resumo, onVoltar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("‹", color = Destaque, fontSize = 22.sp, modifier = Modifier.clickable { onVoltar() })
            Text("Galeria de ranks", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
        }

        GymCard {
            TituloSeccao("Distribuição dos teus ranks")
            GraficoRanks(Progresso.contagemPorRank(resumo))
        }

        TituloSeccao("Galeria (${resumo.exercicios.size})")
        if (resumo.exercicios.isEmpty()) {
            GymCard { Legenda(Textos.t("Ainda não tens exercícios classificados.", "You have no ranked exercises yet.")) }
        }
        resumo.exercicios.sortedByDescending { it.pontuacao }.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(13.dp))
                    .background(Cartao)
                    .border(1.dp, Linha, RoundedCornerShape(13.dp))
                    .padding(10.dp),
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
                    Text(item.exercicio.nome, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Legenda(
                        if (item.posicao.isOlympia) "${item.lp} LP"
                        else "${Progresso.lp(item.progresso)} LP"
                    )
                }
                RankBadge(item.posicao, compacto = true)
            }
        }
    }
}

@Composable
fun EcraCatalogo(resumo: Resumo, onExercicio: (String) -> Unit) {
    var procura by remember { mutableStateOf("") }
    var musculosFiltrados by remember { mutableStateOf(setOf<String>()) }
    val todos = remember { Popularidade.ordenar(StandardsData.todos) }
    val filtrados = remember(todos, musculosFiltrados, procura) { todos.filter { entry ->
        (musculosFiltrados.isEmpty() || entry.musculo.name in musculosFiltrados) &&
            (procura.isBlank() || entry.nome.contains(procura, ignoreCase = true))
    } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
        Text(Textos.t("Exercícios", "Exercises"), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
        }
        item {
        OutlinedTextField(
            value = procura,
            onValueChange = { procura = it },
            placeholder = { Text(Textos.t("Procurar exercício", "Search exercise")) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            modifier = Modifier.fillMaxWidth(),
        )
        }

        item {
        FiltroMusculoBarra(
            selecionados = musculosFiltrados,
            onMudar = { musculosFiltrados = it },
            contar = { escolha ->
                todos.count { escolha.isEmpty() || it.musculo.name in escolha }
            },
        )
        }

        items(filtrados, key = { it.id }) { entry ->
                    val item = resumo.porId(entry.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Cartao)
                            .border(1.dp, Linha, RoundedCornerShape(12.dp))
                            .clickable { onExercicio(entry.id) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        imagemDoExercicio(entry.id)?.let { recurso ->
                            Image(
                                painter = painterResource(id = recurso),
                                contentDescription = entry.nome,
                                modifier = Modifier.size(52.dp),
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(entry.nome, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = drawableDoMusculoIcone(entry.musculo)),
                                    contentDescription = entry.musculo.name,
                                    modifier = Modifier.size(13.dp),
                                )
                                Legenda("  " + entry.musculo.titulo)
                            }
                        }
                        if (item != null) {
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
}

package pt.ipleiria.gymrank.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pt.ipleiria.gymrank.engine.BodyPart
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import pt.ipleiria.gymrank.engine.Muscle
import androidx.compose.foundation.Image

@Composable
fun FiltroMusculoBarra(
    selecionados: Set<String>,
    onMudar: (Set<String>) -> Unit,
    contar: (Set<String>) -> Int,
) {
    var abrir by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(11.dp))
            .background(Cartao)
            .clickable { abrir = true }
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("☰", color = if (selecionados.isEmpty()) Suave else Destaque, fontSize = 14.sp)
        Text(
            if (selecionados.isEmpty()) "Filtrar por músculo"
            else "${selecionados.size} músculo" + if (selecionados.size > 1) "s" else "",
            color = if (selecionados.isEmpty()) Suave else Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        Text("›", color = Suave, fontSize = 16.sp)
    }

        if (selecionados.isNotEmpty()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                selecionados.mapNotNull { chave -> Muscle.entries.firstOrNull { it.name == chave } }
                    .sortedBy { it.titulo }
                    .forEach { musculo ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Destaque.copy(alpha = 0.18f))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Image(
                                painter = painterResource(id = drawableDoMusculoIcone(musculo)),
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(musculo.titulo, color = Color.White, fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold)
                            Text(
                                "✕",
                                color = Suave,
                                fontSize = 8.sp,
                                modifier = Modifier.clickable { onMudar(selecionados - musculo.name) },
                            )
                        }
                    }
            }
        }
    }

    if (!abrir) return

    var rascunho by remember { mutableStateOf(selecionados) }

    Dialog(onDismissRequest = { abrir = false }) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(Fundo)
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Grupo muscular",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Text("✕", color = Suave, fontSize = 16.sp, modifier = Modifier.clickable { abrir = false })
            }
            Spacer(Modifier.height(10.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.heightIn(max = 420.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BodyPart.entries.forEach { grupo ->
                    val doGrupo = Muscle.doGrupo(grupo)
                    if (doGrupo.isNotEmpty()) {
                        item(span = { GridItemSpan(2) }) { TituloSeccao(grupo.titulo) }
                    }
                    items(doGrupo) { musculo ->
                    val ativo = musculo.name in rascunho
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (ativo) Destaque.copy(alpha = 0.28f) else Cartao)
                            .clickable {
                                rascunho = if (ativo) rascunho - musculo.name else rascunho + musculo.name
                            }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Image(
                            painter = painterResource(id = drawableDoMusculoIcone(musculo)),
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                        )
                        Text(
                            musculo.titulo,
                            color = if (ativo) Color.White else Color(0xFFC9D0DE),
                            fontSize = 12.sp,
                            maxLines = 2,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "MOSTRAR ${contar(rascunho)} RESULTADOS",
                color = Color.Black,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Destaque)
                    .clickable {
                        onMudar(rascunho)
                        abrir = false
                    }
                    .padding(vertical = 14.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "LIMPAR FILTROS",
                color = if (rascunho.isEmpty()) Suave else Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Cartao)
                    .clickable { rascunho = emptySet() }
                    .padding(vertical = 13.dp),
            )
        }
    }
}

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
internal fun androidx.compose.foundation.layout.RowScope.CaixaVazia() {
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
internal fun drawableDoMusculoFino(musculo: Muscle): Int {
    return try {
        pt.ipleiria.gymrank.R.drawable::class.java
            .getField("corpo2t_" + musculo.name.lowercase())
            .getInt(null)
    } catch (erro: Exception) {
        pt.ipleiria.gymrank.R.drawable.corpo2t_base
    }
}

@Composable
internal fun CampoNumero(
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

private fun mesmoDia(a: Long, b: Long): Boolean {
    val ca = java.util.Calendar.getInstance().apply { timeInMillis = a }
    val cb = java.util.Calendar.getInstance().apply { timeInMillis = b }
    return ca.get(java.util.Calendar.YEAR) == cb.get(java.util.Calendar.YEAR) &&
        ca.get(java.util.Calendar.DAY_OF_YEAR) == cb.get(java.util.Calendar.DAY_OF_YEAR)
}

@Composable
internal fun PaddingBox(conteudo: @Composable () -> Unit) {
    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        conteudo()
    }
}

@Composable
internal fun DialogoCancelarTreino(aberto: Boolean, onFechar: () -> Unit, onConfirmar: () -> Unit) {
    if (!aberto) return
    AlertDialog(
        onDismissRequest = onFechar,
        containerColor = Cartao,
        title = { Text(Textos.t("Cancelar o treino?", "Cancel this workout?"), color = Color.White) },
        text = {
            Text(
                Textos.t("As séries registadas nesta sessão perdem-se.", "The sets logged in this session are lost."),
                color = Suave,
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirmar) {
                Text(Textos.t("Cancelar treino", "Cancel workout"), color = Color(0xFFFF6B6B))
            }
        },
        dismissButton = {
            TextButton(onClick = onFechar) { Text(Textos.t("Voltar", "Back"), color = Destaque) }
        },
    )
}

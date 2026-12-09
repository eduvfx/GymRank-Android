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

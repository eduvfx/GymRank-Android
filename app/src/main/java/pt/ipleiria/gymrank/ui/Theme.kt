package pt.ipleiria.gymrank.ui

import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.ipleiria.gymrank.engine.Rank
import pt.ipleiria.gymrank.engine.RankPosition

val Fundo = Color(0xFF0B0E14)
val Cartao = Color(0xFF161B26)
val Cartao2 = Color(0xFF1D2432)
val Linha = Color(0xFF2A3345)
val Suave = Color(0xFF93A0B5)
val Destaque = Color(0xFF4C8DFF)

private val esquema = darkColorScheme(
    primary = Destaque,
    onPrimary = Color.White,
    background = Fundo,
    onBackground = Color.White,
    surface = Cartao,
    onSurface = Color.White,
    surfaceVariant = Cartao2,
    outline = Linha,
)

@Composable
fun GymRankTheme(conteudo: @Composable () -> Unit) {
    MaterialTheme(colorScheme = esquema) {
        Surface(color = Fundo, modifier = Modifier.fillMaxWidth()) {
            conteudo()
        }
    }
}

@Composable
fun GymCard(modifier: Modifier = Modifier, conteudo: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Cartao)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = conteudo,
    )
}

@Composable
fun TituloSeccao(texto: String) {
    Text(
        texto.uppercase(),
        color = Suave,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.2.sp,
    )
}

@Composable
fun RankIcone(rank: Rank, tamanho: Int = 34) {
    Box(
        modifier = Modifier
            .size(tamanho.dp)
            .clip(CircleShape)
            .background(
                if (rank == Rank.OLYMPIA) Brush.linearGradient(
                    listOf(Color(0xFFFFFFFF), Color(0xFFDBE7FF), Color(0xFFB2A0FF), Color(0xFFE8EEFF), Color(0xFFFFFFFF))
                ) else Brush.linearGradient(listOf(rank.cor.copy(alpha = 0.20f), rank.cor.copy(alpha = 0.12f)))
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = rank.icone),
            contentDescription = null,
            modifier = Modifier.size((tamanho * 0.58f).dp),
            colorFilter = ColorFilter.tint(if (rank == Rank.OLYMPIA) Color(0xFF2B3350) else rank.cor),
        )
    }
}

@Composable
fun RankBadge(posicao: RankPosition, compacto: Boolean = false) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (posicao.isOlympia) Brush.linearGradient(
                    listOf(Color(0x33FFFFFF), Color(0x22C7ADFF))
                ) else Brush.linearGradient(listOf(posicao.cor.copy(alpha = 0.16f), posicao.cor.copy(alpha = 0.10f)))
            )
            .padding(horizontal = if (compacto) 8.dp else 11.dp, vertical = if (compacto) 3.dp else 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Image(
            painter = painterResource(id = posicao.rank.icone),
            contentDescription = null,
            modifier = Modifier.size(if (compacto) 10.dp else 12.dp),
            colorFilter = ColorFilter.tint(if (posicao.isOlympia) Color(0xFFE6EDFF) else posicao.cor),
        )
        Text(
            posicao.nome.uppercase(),
            style = estiloDoRank(posicao.cor, posicao.isOlympia),
            fontSize = if (compacto) 9.sp else 11.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.4.sp,
        )
    }
}

@Composable
fun Legenda(texto: String) {
    Text(texto, color = Suave, fontSize = 11.sp)
}

fun estiloDoRank(cor: Color, olympia: Boolean): TextStyle =
    if (olympia) TextStyle(
        brush = Brush.linearGradient(
            listOf(Color(0xFFFFFFFF), Color(0xFFDBE7FF), Color(0xFFB2A0FF), Color(0xFFE8EEFF), Color(0xFFFFFFFF))
        )
    ) else TextStyle(color = cor)

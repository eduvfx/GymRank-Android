package pt.ipleiria.gymrank.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import pt.ipleiria.gymrank.data.Perfil
import pt.ipleiria.gymrank.data.Repositorio
import pt.ipleiria.gymrank.data.Resumo
import pt.ipleiria.gymrank.engine.BodyPart

private sealed class Destino {
    data object Painel : Destino()
    data class Parte(val parte: BodyPart) : Destino()
    data class Exercicio(val id: String) : Destino()
}

@Composable
fun GymRankApp() {
    val contexto = LocalContext.current
    val repositorio = remember { Repositorio(contexto) }
    var perfil by remember { mutableStateOf(repositorio.perfil()) }
    var series by remember { mutableStateOf(repositorio.series()) }
    var separador by remember { mutableIntStateOf(0) }
    var destino by remember { mutableStateOf<Destino>(Destino.Painel) }
    var idCalculadora by remember { mutableStateOf<String?>(null) }

    val actual = perfil
    if (actual == null || !actual.completo) {
        EcraOnboarding { novo ->
            repositorio.guardarPerfil(novo)
            perfil = novo
        }
        return
    }

    val resumo = Resumo.calcular(actual, series)

    Scaffold(
        containerColor = Fundo,
        bottomBar = {
            NavigationBar(containerColor = Cartao) {
                val itens = listOf("Painel", "Calcular", "Histórico", "Ranks")
                itens.forEachIndexed { indice, rotulo ->
                    NavigationBarItem(
                        selected = separador == indice,
                        onClick = {
                            separador = indice
                            destino = Destino.Painel
                        },
                        icon = {
                            Text(
                                rotulo,
                                fontSize = androidx.compose.ui.unit.TextUnit.Unspecified,
                                fontWeight = if (separador == indice) FontWeight.Bold else FontWeight.Normal,
                            )
                        },
                        label = { Text(rotulo) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedTextColor = Destaque,
                            unselectedTextColor = Suave,
                            indicatorColor = Destaque.copy(alpha = 0.14f),
                        ),
                    )
                }
            }
        },
    ) { espaco ->
        Box(modifier = Modifier.fillMaxSize().padding(espaco)) {
            when (separador) {
                0 -> when (val d = destino) {
                    is Destino.Painel -> EcraPainel(resumo) { parte -> destino = Destino.Parte(parte) }
                    is Destino.Parte -> EcraParte(
                        resumo = resumo,
                        parte = d.parte,
                        onExercicio = { id -> destino = Destino.Exercicio(id) },
                        onVoltar = { destino = Destino.Painel },
                    )
                    is Destino.Exercicio -> EcraExercicio(
                        resumo = resumo,
                        id = d.id,
                        onCalcular = { id ->
                            idCalculadora = id
                            separador = 1
                            destino = Destino.Painel
                        },
                        onVoltar = { destino = Destino.Parte(parteDoExercicio(d.id)) },
                    )
                }
                1 -> CalculadoraComAviso(
                    perfil = actual,
                    inicial = idCalculadora,
                    aoGuardar = { serie ->
                        repositorio.adicionarSerie(serie)
                        series = repositorio.series()
                    },
                )
                2 -> EcraHistorico(resumo, series)
                else -> EcraRanks()
            }
        }
    }
}

@Composable
private fun CalculadoraComAviso(
    perfil: Perfil,
    inicial: String?,
    aoGuardar: (pt.ipleiria.gymrank.data.Serie) -> Unit,
) {
    EcraCalculadora(perfil = perfil, inicial = inicial, guardar = aoGuardar, onGuardado = {})
}

private fun parteDoExercicio(id: String): BodyPart =
    pt.ipleiria.gymrank.engine.StandardsData.porId(id)?.parte ?: BodyPart.CHEST

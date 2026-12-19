package pt.ipleiria.gymrank.ui

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import pt.ipleiria.gymrank.R

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import pt.ipleiria.gymrank.data.Perfil
import pt.ipleiria.gymrank.data.Repositorio
import pt.ipleiria.gymrank.data.Resumo
import pt.ipleiria.gymrank.data.Rotina
import pt.ipleiria.gymrank.engine.BodyPart
import pt.ipleiria.gymrank.engine.Muscle
import pt.ipleiria.gymrank.engine.StandardsData

private sealed class Destino {
    data object Nenhum : Destino()
    data class Parte(val parte: BodyPart, val musculo: Muscle? = null) : Destino()
    data class Exercicio(val id: String, val volta: Destino? = null) : Destino()
    data class RotinaDetalhe(val rotina: Rotina, val volta: Destino? = null) : Destino()
    data class VerRotina(val rotina: Rotina) : Destino()
    data class Treino(val rotina: Rotina) : Destino()
    data class EscolherExercicioTreino(val rotina: Rotina) : Destino()
    data object Ranks : Destino()
    data object Galeria : Destino()
}

fun textoTab(indice: Int): String = when (indice) {
    0 -> Textos.t("Workouts", "Workouts")
    1 -> Textos.t("Ranks", "Ranks")
    2 -> Textos.t("Calcular", "Calculate")
    3 -> Textos.t("Exercícios", "Exercises")
    else -> Textos.t("Perfil", "Profile")
}

@Composable
fun GymRankApp() {
    val contexto = LocalContext.current
    val repositorio = remember { Repositorio(contexto) }
    var perfil by remember { mutableStateOf(repositorio.perfil()) }
    var series by remember { mutableStateOf(repositorio.series()) }
    var rotinas by remember { mutableStateOf(repositorio.rotinas()) }
    var separador by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { repositorio.migrarPontuacoes() }
    var destino by remember { mutableStateOf<Destino>(Destino.Nenhum) }
    var idCalculadora by remember { mutableStateOf<String?>(null) }
    val sessoes = remember { pt.ipleiria.gymrank.data.Sessoes(contexto) }
    var sessao by remember { mutableStateOf(sessoes.actual()) }

    fun comecarTreino(rotina: Rotina) {
        val nova = pt.ipleiria.gymrank.data.SessaoAtiva(
            rotinaId = rotina.id,
            nome = rotina.nome,
            inicio = System.currentTimeMillis(),
            descansoTotal = perfil?.descansoSegundos ?: 90,
        )
        sessoes.guardar(nova)
        sessao = nova
        pt.ipleiria.gymrank.TreinoService.arrancar(contexto)
        destino = Destino.Treino(rotina)
    }

    fun encerrarSessao() {
        sessoes.limpar()
        sessao = null
        pt.ipleiria.gymrank.TreinoService.parar(contexto)
    }

    val actual = perfil
    if (actual == null || !actual.completo) {
        EcraOnboarding { novo ->
            repositorio.guardarPerfil(novo)
            perfil = novo
        }
        return
    }

    val resumo = remember(actual, series) { Resumo.calcular(actual, series) }

    LaunchedEffect(pt.ipleiria.gymrank.Estado.abrirTreino, sessao) {
        if (pt.ipleiria.gymrank.Estado.abrirTreino) {
            pt.ipleiria.gymrank.Estado.abrirTreino = false
            val activa = sessao
            if (activa != null) {
                rotinas.firstOrNull { it.id == activa.rotinaId }?.let { destino = Destino.Treino(it) }
            }
        }
    }

    Scaffold(
        containerColor = Fundo,
        bottomBar = {
            Column {
            val aberta = sessao
            if (aberta != null && destino !is Destino.Treino) {
                BarraSessao(
                    sessao = aberta,
                    onAbrir = {
                        rotinas.firstOrNull { it.id == aberta.rotinaId }?.let {
                            separador = 0
                            destino = Destino.Treino(it)
                        }
                    },
                    onTerminar = { encerrarSessao() },
                )
            }
            NavigationBar(containerColor = Cartao) {
                listOf(
                    Textos.t("Workouts", "Workouts") to R.drawable.ic_rotinas,
                    Textos.t("Ranks", "Ranks") to R.drawable.ic_painel,
                    Textos.t("Calcular", "Calculate") to R.drawable.ic_calcular,
                    Textos.t("Exercícios", "Exercises") to R.drawable.ic_exercicios,
                    Textos.t("Perfil", "Profile") to R.drawable.ic_perfil,
                ).forEachIndexed { indice, (rotulo, icone) ->
                    NavigationBarItem(
                        selected = separador == indice,
                        onClick = {
                            separador = indice
                            destino = Destino.Nenhum
                        },
                        icon = {
                            if (rotulo == textoTab(1)) {
                                Text(
                                    "★",
                                    color = if (separador == indice) Destaque else Suave,
                                    fontSize = 20.sp,
                                )
                            } else {
                                Icon(
                                    painter = painterResource(id = icone),
                                    contentDescription = rotulo,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                        },
                        label = { Text(rotulo, fontSize = androidx.compose.ui.unit.TextUnit.Unspecified) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedTextColor = Destaque,
                            unselectedTextColor = Suave,
                            indicatorColor = Destaque.copy(alpha = 0.14f),
                        ),
                    )
                }
            }
            }
        },
    ) { espaco ->
        Box(modifier = Modifier.fillMaxSize().padding(espaco)) {
            AnimatedContent(
                targetState = separador to destino,
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 14 }) togetherWith
                        (fadeOut(tween(120)) + slideOutHorizontally(tween(120)) { -it / 14 })
                },
                label = "paginas",
            ) { par ->
                val separadorActual = par.first
                when (separadorActual) {
                    1 -> when (val d = destino) {
                        is Destino.Parte -> EcraParte(
                            resumo = resumo,
                            parte = d.parte,
                            series = series,
                            musculo = d.musculo,
                            onExercicio = { id -> destino = Destino.Exercicio(id, d) },
                            onVoltar = { destino = Destino.Nenhum },
                        )
                        is Destino.Exercicio -> EcraExercicio(
                            rotuloVolta = (d.volta as? Destino.Parte)?.let { p -> p.musculo?.titulo ?: p.parte.titulo } ?: "",
                            resumo = resumo,
                            id = d.id,
                            onVoltar = { destino = d.volta ?: Destino.Parte(parteDoExercicio(d.id)) },
                            onApagar = {
                                repositorio.apagarSeriesDoExercicio(d.id)
                                series = repositorio.series()
                                destino = d.volta ?: Destino.Parte(parteDoExercicio(d.id))
                            },
                            series = series,
                            onEditarSerie = { antiga, nova ->
                                repositorio.substituirSerie(antiga, nova)
                                series = repositorio.series()
                            },
                        )
                        else -> EcraPainel(
                            resumo = resumo,
                            series = series,
                            onParte = { parte -> destino = Destino.Parte(parte) },
                            onParteMusculo = { parte, musculo -> destino = Destino.Parte(parte, musculo) },
                        )
                    }
                    0 -> when (val d = destino) {
                        is Destino.VerRotina -> EcraWorkoutDetalhe(
                            rotina = d.rotina,
                            series = series,
                            resumo = resumo,
                            onComecar = { comecarTreino(d.rotina) },
                            onEditar = { destino = Destino.RotinaDetalhe(d.rotina, Destino.VerRotina(d.rotina)) },
                            onExercicio = { id -> destino = Destino.Exercicio(id, d) },
                            onApagar = {
                                rotinas = rotinas.filter { it.id != d.rotina.id }
                                repositorio.guardarRotinas(rotinas)
                                destino = Destino.Nenhum
                            },
                            onVoltar = { destino = Destino.Nenhum },
                        )
                        is Destino.RotinaDetalhe -> EcraRotinaDetalhe(
                            rotina = d.rotina,
                            resumo = resumo,
                            series = series,
                            onGuardar = { actualizada ->
                                rotinas = rotinas.filter { it.id != actualizada.id } + actualizada
                                repositorio.guardarRotinas(rotinas)
                                destino = Destino.Nenhum
                            },
                            onComecar = { comecarTreino(d.rotina) },
                            onVoltar = { destino = d.volta ?: Destino.Nenhum },
                            onExercicio = { id -> destino = Destino.Exercicio(id, d) },
                        )
                        is Destino.Exercicio -> EcraExercicio(
                            rotuloVolta = "",
                            resumo = resumo,
                            id = d.id,
                            onVoltar = { destino = d.volta ?: Destino.Nenhum },
                            onApagar = {
                                repositorio.apagarSeriesDoExercicio(d.id)
                                series = repositorio.series()
                                destino = d.volta ?: Destino.Nenhum
                            },
                            series = series,
                            onEditarSerie = { antiga, nova ->
                                repositorio.substituirSerie(antiga, nova)
                                series = repositorio.series()
                            },
                        )
                        is Destino.EscolherExercicioTreino -> EcraSelecaoExercicio(
                            catalogo = pt.ipleiria.gymrank.engine.StandardsData.todos.filter { entry ->
                                entry.id !in d.rotina.exercicios &&
                                    entry.id !in sessao?.extras.orEmpty() &&
                                    entry.id !in sessao?.removidos.orEmpty()
                            },
                            escolhido = "",
                            onEscolher = { id ->
                                sessao?.let { activa ->
                                    val actualizada = activa.copy(extras = activa.extras + id)
                                    sessoes.guardar(actualizada)
                                    sessao = actualizada
                                }
                                destino = Destino.Treino(d.rotina)
                            },
                            onVoltar = { destino = Destino.Treino(d.rotina) },
                        )
                        is Destino.Treino -> EcraTreinoAtivo(
                            rotina = d.rotina,
                            perfil = actual,
                            inicio = sessao?.inicio ?: System.currentTimeMillis(),
                            descansoFim = sessao?.descansoFim ?: 0L,
                            registosIniciais = sessao?.registos.orEmpty(),
                            extras = sessao?.extras.orEmpty(),
                            removidos = sessao?.removidos.orEmpty(),
                            onAdicionarExercicio = { id ->
                                sessao?.let { activa ->
                                    val actualizada = activa.copy(extras = activa.extras + id)
                                    sessoes.guardar(actualizada)
                                    sessao = actualizada
                                }
                            },
                            onPedirExercicio = { destino = Destino.EscolherExercicioTreino(d.rotina) },
                            onRemoverExercicio = { id ->
                                sessao?.let { activa ->
                                    val actualizada = activa.copy(
                                        removidos = activa.removidos + id,
                                        registos = activa.registos.filterNot { it.exercicioId == id },
                                    )
                                    sessoes.guardar(actualizada)
                                    sessao = actualizada
                                }
                            },
                            onRemoverSerie = { id, numero ->
                                sessao?.let { activa ->
                                    val indice = activa.registos.indexOfLast { it.exercicioId == id && it.numero == numero }
                                    if (indice >= 0) {
                                        val actualizada = activa.copy(
                                            registos = activa.registos.filterIndexed { i, _ -> i != indice },
                                        )
                                        sessoes.guardar(actualizada)
                                        sessao = actualizada
                                    }
                                }
                            },
                            descansoSegundos = actual.descansoSegundos,
                            resumo = resumo,
                            seriesAnteriores = series,
                            onSerie = { nova ->
                                val activa = sessao ?: pt.ipleiria.gymrank.data.SessaoAtiva(
                                    rotinaId = d.rotina.id,
                                    nome = d.rotina.nome,
                                    inicio = System.currentTimeMillis(),
                                    descansoTotal = perfil?.descansoSegundos ?: 90,
                                )
                                val actualizada = activa.copy(registos = activa.registos + nova)
                                sessoes.guardar(actualizada)
                                sessao = actualizada
                            },
                            onDescanso = { fim ->
                                sessao?.let { activa ->
                                    val actualizada = activa.copy(descansoFim = fim)
                                    sessoes.guardar(actualizada)
                                    sessao = actualizada
                                }
                            },
                            onSubmeter = { novas ->
                                repositorio.adicionarSeries(novas)
                                series = repositorio.series()
                                encerrarSessao()
                            },
                            onVoltar = {
                                destino = Destino.Nenhum
                            },
                        )
                        else -> EcraRotinas(
                            rotinas = rotinas,
                            onNova = { destino = Destino.RotinaDetalhe(novaRotina()) },
                            onAbrir = { id -> rotinas.firstOrNull { it.id == id }?.let { destino = Destino.VerRotina(it) } },
                            onApagar = { id ->
                                rotinas = rotinas.filter { it.id != id }
                                repositorio.guardarRotinas(rotinas)
                            },
                            pontuacao = { id -> resumo.porId(id)?.pontuacao ?: 0.0 },
                            onComecar = { r -> comecarTreino(r) },
                            onEditar = { r -> destino = Destino.RotinaDetalhe(r) },
                            onOrdenar = { novas ->
                                rotinas = novas
                                repositorio.guardarRotinas(rotinas)
                            },
                            onDuplicar = { original ->
                                rotinas = rotinas + Rotina(
                                    java.util.UUID.randomUUID().toString(),
                                    original.nome + Textos.t(" (cópia)", " (copy)"),
                                    original.alvos,
                                )
                                repositorio.guardarRotinas(rotinas)
                            },
                        )
                    }
                    2 -> EcraCalculadora(
                        perfil = actual,
                        series = series,
                        inicial = idCalculadora,
                        guardar = { serie ->
                            repositorio.adicionarSerie(serie)
                            series = repositorio.series()
                        },
                        onGuardado = {},
                        onExercicio = { id ->
                            separador = 1
                            destino = Destino.Exercicio(id, destino)
                        },
                    )
                    3 -> when (val d = destino) {
                        is Destino.Exercicio -> EcraExercicio(
                            rotuloVolta = (d.volta as? Destino.Parte)?.let { p -> p.musculo?.titulo ?: p.parte.titulo } ?: "",
                            resumo = resumo,
                            id = d.id,
                            onVoltar = { destino = Destino.Nenhum },
                            onApagar = {
                                repositorio.apagarSeriesDoExercicio(d.id)
                                series = repositorio.series()
                                destino = Destino.Nenhum
                            },
                            series = series,
                            onEditarSerie = { antiga, nova ->
                                repositorio.substituirSerie(antiga, nova)
                                series = repositorio.series()
                            },
                        )
                        else -> EcraCatalogo(resumo) { id -> destino = Destino.Exercicio(id) }
                    }
                    else -> when (destino) {
                        is Destino.Ranks -> EcraRanks(onVoltar = { destino = Destino.Nenhum })
                        is Destino.Galeria -> EcraGaleria(resumo, onVoltar = { destino = Destino.Nenhum })
                        else -> EcraPerfil(
                            perfil = actual,
                            series = series,
                            onGuardar = { novo ->
                                repositorio.guardarPerfil(novo)
                                perfil = novo
                            },
                        )
                    }
                }
            }
        }
    }
}

private fun parteDoExercicio(id: String): BodyPart = StandardsData.porId(id)?.parte ?: BodyPart.CHEST

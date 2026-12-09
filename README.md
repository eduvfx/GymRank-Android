# GymRank (Android)

Aplicação Android de registo de treinos com ranks. Kotlin + Jetpack Compose, 263 exercícios e um
motor de ranks que coloca cada marca numa escada de 22 níveis.

Projeto individual de **Desenvolvimento para Dispositivos Móveis** — MEI, ESTG/IPLeiria, 2026/2027.
Autor: Eduardo Gomes — 2026165029.

Versão iOS equivalente: https://github.com/eduvfx/GymRank

---

## O que é

O GymRank responde a uma pergunta simples: quão forte sou eu neste exercício? Em vez de mostrar só
quilogramas, coloca cada marca numa escada de Bronze 3 a Olympia, construída a partir das tabelas de
força do Strength Level e ajustada ao peso corporal, ao sexo e à idade.

Funciona sem rede: catálogo e tabelas vão dentro da app.

## Funcionalidades

- **Perfil** com idade, peso, altura, sexo e descanso entre séries (30–180 s). Interface PT/EN.
- **Workouts** — criar, editar, duplicar, reordenar e apagar. Seletor com pesquisa, filtro por músculo
  e o rank actual em cada exercício.
- **Treino em tempo real** — uma linha por série, marcação e desmarcação, linha verde quando concluída,
  cronómetro que sobrevive a minimizar, descanso com notificação permanente e som no fim.
- **Resumo do treino** — rank e LP por exercício, LP total e ganho do rank geral, com barras animadas.
- **Ranks** — por exercício, por músculo (20) e por parte do corpo (6), com bodygraph e percentis.
- **Calculadora** — calcula o rank sem guardar, ou guarda no histórico da própria página.
- **Progresso** — gráfico do rank geral por período, calendário e evolução por exercício.

## Motor de ranks

- 1RM estimado por Epley: `peso × (1 + reps / 30)`.
- Cinco âncoras por exercício (beginner a elite), para homem e mulher, ajustadas ao peso corporal.
- Escada de 22 níveis: 7 ranks × 3 divisões + Olympia (sem tecto).
- LP de 0 a 99 dentro de cada divisão; no Olympia cresce sem limite.
- Rank geral: média dos músculos com registo.

## Construir

Requisitos: JDK 21 (o JBR do Android Studio serve) e SDK Android instalado.

```bash
JAVA_HOME="C:/Program Files/Android/Android Studio/jbr" ./gradlew :app:assembleDebug
```

O APK fica em `app/build/outputs/apk/debug/app-debug.apk`.

Testes:

```bash
JAVA_HOME="C:/Program Files/Android/Android Studio/jbr" ./gradlew :app:testDebugUnitTest
```

São **26 testes**: motor de ranks, sessão de treino, progresso e repositório.

## Estrutura

```
app/src/main/java/pt/ipleiria/gymrank/
├── App.kt                      navegação e estado
├── MainActivity.kt             entrada da app
├── TreinoService.kt            serviço em primeiro plano com a notificação do treino
├── engine/
│   ├── RankEngine.kt           escada, limiares, LP, percentis, Epley
│   ├── StandardsData.kt        catálogo gerado (263 entradas, offline)
│   ├── Popularidade.kt         ordem da lista de exercícios
│   └── PostoMundial.kt         percentis de supino (OpenPowerlifting)
├── data/
│   ├── Modelos.kt              perfil, rotina, série, sessão
│   ├── Repositorio.kt          persistência em JSON
│   ├── Resumo.kt               agregação por exercício, músculo, parte e geral
│   └── Sessao.kt               sessão activa
└── ui/
    ├── EcrasWorkouts.kt        lista de workouts, detalhe, página do workout, reorder
    ├── EcraTreinoAtivo.kt      treino em tempo real, resumo e barra da sessão
    ├── Comuns.kt               corpo, campos numéricos, tabelas e diálogo de cancelamento
    ├── Ecras.kt                onboarding, painel, ranks e seletor de exercícios
    ├── EcraCalculadora.kt      calculadora e histórico
    ├── EcraExercicio.kt        ficha do exercício e página de músculo
    ├── EcraPerfil.kt           perfil
    ├── ProgressoViews.kt       gráficos, calendário e galeria
    ├── EcrasFiltro.kt          filtro por músculo
    ├── EcrasGaleria.kt         galeria de recordes
    └── Theme.kt                cores, tipografia e badges de rank
```

## Dados

- **Strength Level** — tabelas de força por exercício, sexo e peso corporal.
- **OpenPowerlifting** — distribuição real de marcas de supino, âncora do topo da escala.
- **Liftoff** — comparação entre variantes do mesmo exercício, para os que não têm tabela própria
  (cable wrist curl, hack squat calf raise, low cable crossover, neutral grip lat pulldown, single leg
  extension e curls, incline iso-lateral press).

Os exercícios derivados estão marcados no campo `fonte` de `Tools/standards.json`, com a relação
aplicada (por exemplo `hack squat calf raise = sled press calf raise × 1,10`).

## Créditos

- Ilustrações dos exercícios: RepDB (repdb.dev) e imagens públicas do Strength Level.
- Ícones de músculos e partes do corpo: pack *Muscles*, de Siwat V, via Flaticon, com cores alteradas
  para a paleta da aplicação.
- Paleta: `#0B0E14` de fundo, `#161B26` de cartão, `#4C8DFF` de destaque.

## Limitações conhecidas

- 23 exercícios não têm fotografia na fonte e mostram um marcador no lugar da imagem.
- Os exercícios derivados usam a tabela do exercício equivalente; a relação está documentada em `fonte`.
- As notificações de serviço em primeiro plano podem ser deslizadas em algumas versões de Android;
  a app volta a mostrá-la no segundo seguinte.

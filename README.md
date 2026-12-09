# GymRank (Android)

Versão Android do GymRank, a aplicação de registo de treinos com ranks. Kotlin + Jetpack Compose,
com o mesmo motor de ranks e o mesmo catálogo de **263 exercícios** da versão iOS.

Projeto individual de **Desenvolvimento para Dispositivos Móveis** — MEI, ESTG/IPLeiria, 2026/2027.
Autor: Eduardo Gomes — 2026165029.

Versão iOS equivalente: https://github.com/eduvfx/GymRank

---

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

```bash
JAVA_HOME="C:/Program Files/Android/Android Studio/jbr" ./gradlew :app:assembleDebug
```

O APK fica em `app/build/outputs/apk/debug/app-debug.apk`.

Testes:

```bash
JAVA_HOME="C:/Program Files/Android/Android Studio/jbr" ./gradlew :app:testDebugUnitTest
```

São 26 testes: motor de ranks, sessão, progresso e repositório.

## Dados

Tabelas de força do Strength Level, distribuição de supino do OpenPowerlifting e comparações entre
variantes de exercício do Liftoff. Os exercícios derivados estão marcados no campo `fonte` de
`Tools/standards.json` do repositório iOS.

## Estrutura

```
app/src/main/java/pt/ipleiria/gymrank/
├── engine/     RankEngine, StandardsData, Popularidade, PostoMundial
├── data/       modelos, repositório (JSON em SharedPreferences), resumo
├── ui/         ecrãs Compose, temas e ícones
└── TreinoService.kt   serviço de primeiro plano com a notificação do treino
```

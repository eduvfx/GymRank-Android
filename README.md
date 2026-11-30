# GymRank (Android)

Versao Android da aplicacao de ranks de ginastica GymRank, com o mesmo motor de ranks,
os mesmos 23 exercicios e os mesmos ecras da versao iOS.

## O que faz

- pede idade, peso, altura e sexo;
- calcula o 1RM (Epley) e a posicao numa escada de 22 niveis (7 ranks x 3 divisoes + Olympia aberto);
- calculadora de rank com interruptor "Guardar rank";
- rank por exercicio, por parte do corpo (7) e rank geral;
- historico das series guardadas.

## Construir

```
./gradlew :app:assembleDebug
```

O APK fica em `app/build/outputs/apk/debug/app-debug.apk`.

## Creditos

- Icones das partes do corpo: pack "Muscles" de Siwat V, via Flaticon (gratuito com atribuicao).
- Icones dos ranks: Lucide (ISC).
- Ilustracoes dos exercicios: open-exercise-illustrations (CC0).
- Limiares de forca: Strength Level, edicao 2026.

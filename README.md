# BiS — Treino em Casa

App Android nativo (Kotlin + Jetpack Compose + Material 3) para o plano de 12 semanas
do Miqueias: ficar trincado em 3 meses, perder gordura (especialmente visceral),
ganhar fortalecimento e resistência física — em casa, só com halteres, 4 dias por semana.

> **Aviso:** app de organização de treino e bem-estar geral. Não diagnostica,
> não prescreve tratamento, não substitui profissional de saúde ou de educação física.
> Se sentir dor no peito, tontura, desmaio ou dor aguda, pare e procure atendimento.

## O que o app faz

| Aba | O que tem |
|---|---|
| **Hoje** | Treino do dia (seg A, ter B, qui C, sex D), aquecimento, exercícios com séries/reps/PSE/descanso, dica de técnica e substituto, volta à calma. Quarta, sábado e domingo mostram descanso. |
| **Plano** | As 12 semanas: 1–4 base, 5–8 progressão, 9–11 intensidade, 12 deload. |
| **Treino** | Execução: marcar série feita, registrar a carga real do halter (kg), reps feitas, PSE 1–10 por série e anotação da sessão. Ao concluir, salva no celular (Room) e grava a sessão no Health Connect. |
| **Progresso** | Peso e cintura (registro manual), treinos concluídos (x/48), gráfico simples de peso e dados do relógio (passos, sono, peso, FC) quando sincronizados. |
| **Ajustes** | Status do Health Connect, pedido de permissões, passo a passo Samsung Health → Health Connect e reinício do plano. |

### Plano embutido (editável)

O plano está em `app/src/main/java/com/miqueias/bis/data/PlanData.kt`
(catálogo de exercícios) e `app/src/main/java/com/miqueias/bis/model/Plan.kt`.

- **A (seg):** Peito, ombros e tríceps · **B (ter):** Costas e bíceps ·
  **C (qui):** Pernas e core · **D (sex):** Corpo inteiro + resistência.
- **Sem treino no sábado** (dia de guarda) e sem treino na quarta (descanso).
  Domingo 9h–11h é Data Science — também descanso.
- Mesmo grupo muscular só volta com intensidade após 48 h.
- **Nenhuma carga em kg é prescrita e não há teste de 1RM.** O app mostra
  faixas de reps e PSE / reps em reserva (ex.: 8–12 reps, PSE 7–8, 1–2 de reserva).
  Progressão: quando fizer todas as séries e reps com folga, suba um pouco a
  carga no próximo treino e anote a carga real que usou.
- Para editar o plano, altere `PlanData.kt` (exercícios, séries, blocos) e recompile.

## Requisitos

- Android Studio Hedgehog ou mais recente (recomendado: Ladybug+), com Android SDK.
- JDK 17 (Temurin ou o JDK embutido do Android Studio).
- Celular Android com API 28+ (Android 9+). Testado como alvo: Poco X8 Pro.
- Para o sync: app **Health Connect** instalado/atualizado (Google Play) e
  Samsung Health no celular + Galaxy Watch 6 pareado.

## Como abrir no Android Studio

1. Abra o Android Studio → **Open** → escolha esta pasta (`app-android-bis`).
2. Aguarde a sincronização do Gradle (primeira vez baixa dependências — precisa de internet).
3. Se pedir SDK, instale **Android 14 (API 34)** e **Build-Tools 34.0.0** no SDK Manager.
4. Rode em um celular com depuração USB ou no emulador (API 34).

## Como compilar e instalar o APK

### Pelo GitHub Actions (sem Android Studio)

1. No GitHub, crie um repositório novo e vazio (ex.: `bis-treino`), sem README inicial.
2. Suba o conteúdo desta pasta para ele — pela web, em **Add file → Upload files**, enviando o `bis-android-github.zip` descompactado, ou por `git` na linha de comando.
3. Abra a aba **Actions** do repositório → **Build APK (BiS)** → **Run workflow** (ou faça um push na branch `main`, que dispara sozinho).
4. Quando terminar (verde), abra a execução, baixe o artefato **bis-debug-apk** e instale o `app-debug.apk` no celular.
5. O workflow já está em `.github/workflows/build-apk.yml` e usa Gradle 8.7 instalado no CI — não usa `./gradlew`, porque o projeto não traz o `gradle-wrapper.jar`.

### No Android Studio (mais simples)

1. Menu **Build → Build App Bundle(s) / APK(s) → Build APK(s)** (ou `Build APK` em debug).
2. Quando terminar, clique em **locate** e copie o APK para o celular.
3. No celular, toque no APK para instalar (permita instalar de fonte desconhecida, se pedir).

### Pela linha de comando

```bash
cd app-android-bis
export ANDROID_HOME=$HOME/Android/Sdk   # ou o caminho do seu SDK
export JAVA_HOME=/caminho/do/jdk-17
./gradlew assembleDebug
# APK em: app/build/outputs/apk/debug/app-debug.apk
```

Para instalar no celular conectado via USB / ADB:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Health Connect — como conceder as permissões

O app pede: leitura de **frequência cardíaca, passos, sono e peso** e
**leitura/escrita de sessões de exercício**. Ao concluir um treino, ele grava
uma `ExerciseSession` (`STRENGTH_TRAINING`) com duração e título no Health Connect.

1. No app, vá em **Ajustes → Conceder permissões do Health Connect**.
2. Aceite todas as permissões pedidas.
3. Volte em **Progresso → Atualizar dados do relógio**.

Se o botão estiver indisponível, instale/atualize o **Health Connect** pela Play Store.

## Como ligar Samsung Health → Health Connect

Não há SDK público do Samsung Health para escrita — por isso o sync usa o
Health Connect como ponte:

1. No celular, abra o **Samsung Health → Configurações → Health Connect** e
   ative a partilha de dados (passos, sono, frequência cardíaca, peso e exercícios).
2. No **Galaxy Watch 6**, confirme que o Samsung Health está sincronizando com o celular.
3. Neste app (BiS), conceda as permissões do Health Connect (passo acima).
4. Aguarde alguns minutos e confira em **Progresso**.

Enquanto não houver dados, o painel mostra **“sem dados sincronizados”** —
o app nunca inventa valores de peso, sono, passos ou FC.

## Dados guardados

- **No celular (Room, `bis.db`):** treinos concluídos, séries (carga/reps/PSE),
  medidas de peso e cintura e anotações. Nada disso sai do celular por conta do app.
- **No Health Connect:** só a sessão de exercício concluída (tipo, início, fim, título).
- **Preferências (DataStore):** data de início das 12 semanas.

## Limitações conhecidas

- O sync é **via Health Connect**. O app não lê o Samsung Health diretamente
  e não controla o relógio: se o Samsung Health não partilhar com o Health Connect,
  os dados do Watch 6 não aparecem.
- O Health Connect pode demorar alguns minutos para refletir dados novos do relógio.
- O app não importa treinos antigos do Samsung Health: só passa a registrar
  os treinos concluídos nele a partir da instalação.
- Não há backup em nuvem: os logs ficam no celular. Faça backup do aparelho
  normalmente pelo Android.
- O plano é genérico para uma pessoa sem dor/lesão/condição limitante, só com
  halteres, em casa. Ajuste as cargas ao seu nível real e, se surgir dor,
  pare o exercício e procure um profissional.

## Estrutura do projeto

```
app-android-bis/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/miqueias/bis/
│       │   ├── MainActivity.kt            # Navegação (Hoje / Plano / Progresso / Ajustes + Treino)
│       │   ├── model/Plan.kt              # Tipos do plano
│       │   ├── data/PlanData.kt           # Catálogo de exercícios + plano de 12 semanas
│       │   ├── data/Prefs.kt              # DataStore — início do plano
│       │   ├── data/local/AppDatabase.kt  # Room — treinos, séries e medidas
│       │   ├── data/health/HealthConnectManager.kt
│       │   ├── ui/MainViewModel.kt        # Estado do app
│       │   ├── ui/theme/Theme.kt
│       │   └── ui/screens/                # Today, Plan, Workout, Progress, Settings
│       └── res/                           # Tema, strings, ícone
├── build.gradle.kts / settings.gradle.kts / gradle.properties
└── README.md
```

Versões: Kotlin 1.9.24, AGP 8.7.3, Gradle 8.11.1, compileSdk/targetSdk 35,
minSdk 28, Compose BOM 2024.09.00, Room 2.6.1, DataStore 1.1.1,
Health Connect Client 1.1.0-alpha11, Navigation Compose 2.7.7.

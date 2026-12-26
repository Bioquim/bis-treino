# Anilha

App Android nativo (Kotlin + Jetpack Compose + Material 3) do ciclo de 12 semanas
do Miqueias: 28/12/2026 a 21/03/2027, sessão inaugural em 27/12/2026.
Força na academia e em casa (halteres), corrida curta na esteira (terça) e
corrida longa na beira-rio (domingo, fim da tarde). Sábado é descanso.
Metas: 85 → 79–81 kg, 5 km contínuos na semana 8, +20–30% nas cargas
principais por progressão dupla, aderência ≥ 85%.

Sucessor do BiS: mesmo pacote (`com.miqueias.bis`), instala por cima e mantém
o histórico (Room, migração 2 → 3 cria só a tabela de corridas).

> **Aviso:** app de organização de treino e bem-estar geral. Não diagnostica,
> não prescreve tratamento, não substitui profissional de saúde ou de educação física.
> Se sentir dor no peito, tontura, desmaio ou dor aguda, pare e procure atendimento.

## O que o app faz

| Aba | O que tem |
|---|---|
| **Hoje** | Sessão do dia com um toque para começar; sábado mostra descanso. Progresso do ciclo, aderência, peso e Health Connect. |
| **Treino** | Sessões de força da semana (A empurrar, B pernas, C puxar, D corpo inteiro) e catálogo de exercícios. |
| **Corrida** | Meta do dia, progressão até os 5 km, registro manual e histórico. |
| **Progresso** | Peso/cintura, sessões, km de corrida, recordes e dados do relógio via Health Connect. |
| **Plano** | As 12 semanas em 4 blocos (Base, Construção, Intensificação, Descarga e teste), aparência e ajustes de sincronização. |
| **Análise** | Análise de vídeo de treino 100% no aparelho (MediaPipe). |

Widgets na tela inicial (Glance): treino de hoje, sequência/aderência,
peso/meta e próxima corrida, com toque abrindo direto na tela certa.

Health Connect é a ponte de saúde (Galaxy Watch 6 via Samsung Health e
Google Health/Fitbit quando sincronizam): lê passos, sono, FC, peso e
sessões; grava sessão de força/corrida e peso. O Premium do Google Health
não libera API nem escores para terceiros.

## Análise de vídeo de treino (nova)

Na aba **Análise**, o app analisa um vídeo curto do exercício e devolve uma
nota por repetição — sem servidor, sem conta e sem enviar o vídeo para lado
nenhum. O vídeo é processado no próprio telemóvel com o modelo oficial
MediaPipe Pose Landmarker Lite (`app/src/main/assets/pose_landmarker_lite.task`,
5,6 MB), que acompanha os 33 pontos do corpo em cada quadro.

**Como usar:** escolha o exercício → grave o vídeo seguindo as instruções da
tela (de lado, corpo inteiro, câmara parada, boa luz, até 30 s) → escolha o
vídeo da galeria → toque em **Analisar vídeo** → veja o relatório → toque em
**Salvar análise** para guardar no histórico da mesma tela.

**Exercícios suportados nesta v1 (só os do catálogo real do plano):**
Desenvolvimento com halteres e Agachamento goblet. Os outros exercícios ainda
não têm análise — o app diz isso na tela, em vez de inventar uma nota.

**Como a nota é calculada (rubrica aberta, em `analysis/RepScoring.kt`):**
cada repetição começa com 100 pontos e perde pontos conforme 4 critérios —
descida abaixo de 1,0 s (a descida rápida demais perde 8; abaixo de 0,7 s,
perde 12), extensão do cotovelo/joelho abaixo de 170° no topo (perde 10;
abaixo de 160°, perde 15), inclinação do tronco acima de 15° (perde 8; acima
de 25°, perde 12) e diferença acima de 10° entre os lados esquerdo e direito
(perde 5; acima de 15°, perde 8). A nota média é a média das repetições.
Veredicto: média ≥ 80 sem penalização grave = "Técnica sólida e repetível";
≥ 65 = "Boa base, com ajustes a fazer"; abaixo disso = "Precisa de ajustes
antes de subir a carga". O relatório mostra ainda o que estava certo e até 3
correções, por ordem dos pontos perdidos.

**Limites honestos:** a deteção depende de luz, enquadramento e roupa (roupa
muito larga confunde o modelo); o vídeo é analisado a ~10 quadros por segundo,
por isso os tempos têm resolução de 0,1 s; só 1 pessoa por vídeo; vídeos com
mais de 30 s são rejeitados. Quando o corpo não é detetado em quadros
suficientes, ou nenhuma repetição completa é encontrada, a análise sai como
**inconclusiva, sem nota** — o app nunca inventa valores. E é um segundo olhar
sobre a técnica, não um diagnóstico: **não substitui um profissional de
educação física**. Se sentir dor, pare o exercício e procure um profissional.

**Dados guardados:** as análises salvas ficam no celular (Room, tabela
`video_analyses`, base v2 com migração 1→2 que preserva os logs antigos).
O vídeo em si não é guardado pelo app — fica só na galeria.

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
  medidas de peso e cintura, anotações e análises de vídeo guardadas. Nada disso sai do celular por conta do app.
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
│       │   ├── analysis/                  # Análise de vídeo no aparelho
│       │   │   ├── RepScoring.kt          # Ângulos, repetições, rubrica (puro Kotlin, sem Android)
│       │   │   └── VideoPoseAnalyzer.kt   # Quadros + MediaPipe Pose Landmarker (modo VIDEO)
│       │   ├── model/Plan.kt              # Tipos do plano
│       │   ├── data/PlanData.kt           # Catálogo de exercícios + plano de 12 semanas
│       │   ├── data/Prefs.kt              # DataStore — início do plano
│       │   ├── data/local/AppDatabase.kt  # Room — treinos, séries e medidas
│       │   ├── data/health/HealthConnectManager.kt
│       │   ├── ui/MainViewModel.kt        # Estado do app
│       │   ├── ui/theme/Theme.kt
│       │   └── ui/screens/                # Today, Plan, Workout, Progress, Settings, VideoAnalysis
│       └── res/                           # Tema, strings, ícone
├── build.gradle.kts / settings.gradle.kts / gradle.properties
└── README.md
```

Versões: Kotlin 1.9.24, AGP 8.7.3, Gradle 8.11.1, compileSdk/targetSdk 35,
minSdk 28, Compose BOM 2024.09.00, Room 2.6.1, DataStore 1.1.1,
Health Connect Client 1.1.0-alpha11, Navigation Compose 2.7.7,
MediaPipe tasks-vision 0.10.35 (modelo Pose Landmarker Lite embutido em assets/).

# Relatório de build — BiS, Treino em Casa

Data: 04/12/2026. Autor: Muse (subagente de build).

## Resultado resumido

- **Projeto Android completo: entregue.** Abre no Android Studio; estrutura, código,
  plano de 12 semanas, Room, DataStore e Health Connect implementados (ver README).
- **APK: NÃO gerado nesta VM.** A compilação foi tentada duas vezes e falhou antes
  de começar, por um bloqueio da própria VM — não por erro no código do projeto.
  Nada foi fingido: não existe nenhum arquivo `.apk` neste projeto.

## O que foi instalado nesta VM (persistente, em `~/workspace/android-toolchain/`)

| Item | Versão / caminho |
|---|---|
| Temurin JDK 17 | `jdk/` — `17.0.21.1+2`, verificado com `java -version` |
| Android cmdline-tools | `sdk/cmdline-tools/latest/` |
| Android SDK platform 34 | `sdk/platforms/android-34/` (`platform-34-ext7_r03.zip`, baixado por curl) |
| Build-Tools 34.0.0 | `sdk/build-tools/34.0.0/` |
| Platform-tools (adb) | `sdk/platform-tools/` |
| Gradle 8.7 | `gradle-8.7/bin/gradle` |
| Script de build | `build-bis.sh` (usa o JDK e o SDK acima; proxy via variáveis de ambiente, sem gravar credencial) |
| Logs | `build-bis.log`, `sdkmanager.log`, `license.log` |

## Tentativas de compilação

### 1. `sdkmanager` — falhou no proxy da VM

```
Exception in thread "main" java.util.NoSuchElementException
    at java.base/java.util.StringTokenizer.nextToken(StringTokenizer.java:347)
    at java.base/sun.net.www.protocol.http.HttpURLConnection.doTunneling0(...)
```
O `sdkmanager` (Java) não conseguiu atravessar o proxy de saída da VM.
Contorno aplicado: os pacotes do SDK foram baixados diretamente por `curl`
(que funciona através do proxy) e extraídos nas pastas certas — verificado com
`ls sdk/platforms/android-34/android.jar sdk/build-tools/34.0.0/aapt2 sdk/platform-tools/adb`
→ `SDK_FILES_OK`.

### 2. `./gradlew assembleDebug` / `gradle assembleDebug` — falhou no handshake do daemon

Duas tentativas (com daemon e com `--no-daemon`):

```
FAILURE: Build failed with an exception.
* What went wrong:
Could not receive a message from the daemon.
Caused by: org.gradle.internal.remote.internal.MessageIOException:
    Could not read message from '/127.0.0.1:35823'.
Caused by: java.lang.IllegalArgumentException: Unexpected type tag 109 found.
```

### 3. Diagnóstico — causa raiz confirmada

Um teste mínimo em Java (servidor + cliente no mesmo processo, `127.0.0.1`,
sem nenhuma propriedade de proxy) devolveu bytes errados. Lendo a resposta
completa, o interceptor respondeu textualmente:

```
muse: Other TCP connections is turned off for this assistant. To allow it, ask
the user to open Muse settings -> Permissions -> Direct network protocols and
switch other_tcp from Deny to Ask.
```

Ou seja: **a VM bloqueia conexões TCP diretas (inclusive `127.0.0.1`, que o
Gradle usa para falar com o próprio daemon)**. O byte `109` do erro é o `m`
de `muse:`. O mesmo teste em Python funcionou — o bloqueio atinge os processos
Java/JVM. Sem o daemon, o Gradle não compila.

## O que falta para gerar o APK

**Opção A (recomendada) — no computador do Miqueias, no Android Studio:**

1. Abra o Android Studio → **Open** → esta pasta (`app-android-bis`).
2. Instale o SDK API 34 pelo SDK Manager, se pedir.
3. **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
4. O APK sai em `app/build/outputs/apk/debug/app-debug.apk`.

**Opção B — nesta VM, depois de liberar a permissão (SÓ no app web, não no app Android):**

1. O usuário abre o Muse **no navegador, em muse.ai** (no computador ou no navegador do celular) → **Settings → Permissions → Direct network protocols**
   e muda `other_tcp` de **Deny** para **Ask** (conforme a mensagem do bloqueio). Essa tela não existe no app Android — conferido em 04/12/2026 no print do Miqueias e em `~/docs/client-surfaces.md`: no Android, Permissões só tem padrões de conector e de web, Conectores e Espaços/tarefas.
2. Rodar novamente: `~/workspace/android-toolchain/build-bis.sh`
   (o script já deixa JDK, SDK e Gradle prontos; o log vai para
   `~/workspace/android-toolchain/build-bis.log`).
3. O APK sai em `app/build/outputs/apk/debug/app-debug.apk`.

## Atualização 04/12/2026, 23:26 — permissão liberada, build ainda falhou

- Miqueias liberou no app web (muse.ai, print conferido): **Other TCP connections = ligado (Ask)**. Os outros protocolos continuam desligados.
- Rodei o build de novo duas vezes (`build-bis.sh` e `gradle assembleDebug --no-daemon`, com daemon parado e pasta `daemon` limpa): mesmo erro nas duas, agora sem a mensagem `muse:`:
  ```
  FAILURE: Build failed with an exception.
  The first result from the daemon was empty. The daemon process may have died or a non-daemon process is reusing the same port.
  ```
- Teste mínimo em Java (servidor + cliente em `127.0.0.1`, sem proxy) também falhou: o cliente leu `-1` (EOF imediato), ou seja, a conexão local ainda é interceptada/consumida mesmo com `other_tcp` em Ask. Conclusão: liberar a permissão não desbloqueou o Gradle nesta VM.
- **Nova rota preparada — build na nuvem (GitHub Actions):** arquivo `.github/workflows/build-apk.yml` já está no projeto. Basta subir o projeto para um repositório no GitHub, ir em Actions → Build APK (BiS) → Run workflow, e baixar o artefato `bis-debug-apk` com o `app-debug.apk`. Não precisa de Android Studio nem da permissão `other_tcp`.

## Verificações estáticas feitas no projeto (sem compilar)

- Todos os arquivos Kotlin com chaves/parênteses balanceados.
- Todos os IDs de exercício usados no plano existem no catálogo
  (`ExerciseCatalog`): nenhum ID órfão.
- Plano gerado cobre as semanas 1–12, 4 treinos/semana (A/B/C/D).
- Nenhuma carga em kg prescrita; nenhuma referência a 1RM, barra, máquinas
  ou academia no código do plano.

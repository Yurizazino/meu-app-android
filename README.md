# ARENA+ — Android nativo (Kotlin + Jetpack Compose)

Projeto-base pronto para subir no GitHub e compilar o APK automaticamente.

## O que já vem pronto
- App nativo em Kotlin com Jetpack Compose e Material 3
- 3 telas com navegação inferior: Início, Sobre e Configurações
- Tela inicial com contador de exemplo (para provar que o app funciona)
- Nome do app: **ARENA+** | Pacote: `com.exemplo.meuapp`
- Workflow do GitHub Actions que gera o APK a cada push na branch `main` (e tambem manualmente, em Actions > Build APK > Run workflow)
- Gera APK de debug e APK de release em cada build; os dois ficam em Artifacts

## Como subir no GitHub (passo a passo)
1. No GitHub, crie um repositório novo e vazio (sem README, sem .gitignore).
2. Suba todos os arquivos desta pasta para ele (pode arrastar no site do GitHub ou usar o Git).
3. Vá em **Actions** no repositório e aguarde o workflow `Build APK` terminar.
4. Clique no workflow concluído, baixe o arquivo em **Artifacts** (`arena-plus-debug-apk` ou `arena-plus-release-apk`) e instale o APK no Android.

## Fluxo automatico (daqui para frente)
1. A IA altera o codigo do app.
2. As alteracoes sao enviadas para a branch `main` do GitHub.
3. O GitHub Actions detecta o push, prepara o projeto, instala as dependencias e compila.
4. O APK de debug e o APK de release sao gerados e ficam em **Artifacts**.

Para gerar novamente sem novo push: **Actions > Build APK > Run workflow**.

## Assinatura de release
O build de release usa o keystore dos Secrets do GitHub quando configurado (`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`). Sem esses secrets, ele usa a assinatura de debug para teste. Com um keystore estavel salvo, as versoes futuras instalam como atualizacao da anterior, preservando os dados do usuario.

> Para trocar o nome do app, edite `app/src/main/res/values/strings.xml`.
> Para trocar o pacote, troque `com.exemplo.meuapp` em `app/build.gradle.kts`,
> no `AndroidManifest.xml` e no nome da pasta do código-fonte.

## Como abrir no Android Studio
1. Abra o Android Studio e escolha **Open**.
2. Selecione esta pasta do projeto.
3. Aguarde a sincronização do Gradle e clique em **Run**.

Requisitos: Android Studio Hedgehog ou mais recente, JDK 17, Android SDK 34.

## Próximo passo
Me diga o que o app precisa fazer e as telas principais — eu adapto
este projeto-base com as funções do ARENA+, já no mesmo formato pronto para o GitHub.

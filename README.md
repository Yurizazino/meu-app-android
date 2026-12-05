# ARENA+ — Android nativo (Kotlin + Jetpack Compose)

Aplicativo de esportes e transmissões ao vivo, com identidade preto e roxo elétrico.

Nome do app: **ARENA+** | Pacote: `com.exemplo.meuapp`

## O que o app tem
- Navegação inferior: Início, Esportes, Ao vivo, Canais, Favoritos, Minha conta
- Tela inicial com logo, busca, categorias, destaque ao vivo, Ao vivo agora, Próximos eventos, Em destaque, Continue assistindo, Canais esportivos e Eventos populares
- Categorias: Futebol, UFC / MMA, Basquete, NFL, Fórmula 1, Tênis, Vôlei, Outros — cada uma com sua própria página
- Página do evento com player de vídeo (VideoView, HLS) e eventos relacionados
- Canais: ARENA+ Futebol, ARENA+ Fight, ARENA+ Basquete, ARENA+ F1, ARENA+ Tênis
- Favoritos (eventos, canais e categorias) e histórico, guardados no aparelho
- Importação de IPTV: playlist M3U/M3U8 por URL e provedor Xtream (servidor + usuário + senha). Use apenas listas e provedores que você tem autorização para acessar. As senhas ficam guardadas no aparelho e são exibidas apenas como ••••. Não há listas pirateadas nem credenciais de terceiros no app.
- Painel administrativo em Minha conta > Área do administrador, protegido por PIN. **PIN padrão: 1234** — altere-o dentro do painel. O painel permite criar/editar/excluir eventos e canais, definir categoria, data/hora, status, destaque, canal e URL de transmissão, e reordenar os destaques (subir/descer).
- Paleta: roxo #8B00FF, roxo secundário #6500CC, preto #08080D, card #14141D, branco #FFFFFF, cinza #A5A5B5

## Streams de exemplo
As transmissões de exemplo são streams de teste públicos, rotulados como tal no app:
- https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8
- https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_hevc/master.m3u8

## Limitações desta versão
- Sem backend e sem banco de dados em servidor: eventos, canais, favoritos, histórico, provedores e o PIN do administrador ficam apenas no aparelho (SharedPreferences). A proteção do painel administrativo é local; não é verificação no servidor.
- Sem login de usuário.
- O player usa VideoView (HLS); se uma transmissão estiver indisponível, o app mostra uma mensagem clara em vez de quebrar a página.

## Workflow do GitHub Actions (build do APK)
- Gera APK de debug e APK de release a cada push na branch `main` (e também manualmente, em Actions > Build APK > Run workflow)
- Os dois APKs ficam em Artifacts

## Fluxo automático (daqui para frente)
1. A IA altera o código do app.
2. As alterações são enviadas para a branch `main` do GitHub.
3. O GitHub Actions detecta o push, prepara o projeto, instala as dependências e compila.
4. O APK de debug e o APK de release são gerados e ficam em **Artifacts**.

Para gerar novamente sem novo push: **Actions > Build APK > Run workflow**.

## Assinatura de release
O build de release usa o keystore dos Secrets do GitHub quando configurado (`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`). Sem esses secrets, ele usa a assinatura de debug para teste. Com um keystore estável salvo, as versões futuras instalam como atualização da anterior, preservando os dados do usuário.

> Para trocar o nome do app, edite `app/src/main/res/values/strings.xml`.
> Para trocar o pacote, troque `com.exemplo.meuapp` em `app/build.gradle.kts`,
> no `AndroidManifest.xml` e no nome da pasta do código-fonte.

## Como abrir no Android Studio
1. Abra o Android Studio e escolha **Open**.
2. Selecione esta pasta do projeto.
3. Aguarde a sincronização do Gradle e clique em **Run**.

Requisitos: Android Studio Hedgehog ou mais recente, JDK 17, Android SDK 34.

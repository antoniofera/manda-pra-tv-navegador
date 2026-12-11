# Manda pra TV — Navegador (Android)

**A ideia total, agora do jeito certo:** um navegador de verdade,
dentro do próprio aplicativo, com uma aba de funções para mandar
para a TV — sem copiar link, sem converter link à mão, sem abrir
página separada para pesquisar.

Você abre o app, ele já abre no YouTube, você navega, pesquisa,
abre o vídeo **dentro do app**, e toca em **Extrair** ou em
**Enviar pra TV**. O aplicativo pega a página aberta, extrai os
formatos, captura os links de vídeo e manda para a Apple TV 3.

## Como fica a tela

* **Em cima: o navegador** — barra de endereço, voltar, WebView.
  Começa no YouTube. Dá para pesquisar ali mesmo, abrir qualquer
  site de vídeo, navegar normalmente.
* **Embaixo: a aba de funções, sempre visível:**
  * **Extrair** — pega a URL da página aberta, pede os formatos
    ao servidor (yt-dlp) e mostra as qualidades (720p, 480p…)
    para você escolher. Não precisa colar link em outro lugar.
  * **Enviar pra TV** — extrai e já manda a melhor qualidade.
  * **Capturar** — procura links `.m3u8` / `.mp4` no HTML da
    página aberta e mostra a lista; toque num link para enviar.
    Também aproveita links de vídeo que o navegador já viu
    passando na rede.
  * **Fila** — mostra a fila atual.
  * **Controle** — play, pause, parar, voltar e avançar 15 s.
  * **Buscar TV** — procura a Apple TV na rede.

## Como funciona por dentro (sem Termux, sem PC)

* A parte de cima é **Kotlin nativo + WebView** (`MainActivity.kt`).
* A parte de baixo chama o **servidor Flask do script v10**,
  que roda **dentro do APK**, em `http://127.0.0.1:8080`,
  via **Chaquopy** (Python 3.11 embutido no APK).
* O Kotlin não baixa vídeo nem fala AirPlay: ele pede ao Flask
  para extrair (`/formats`), capturar (`/sniff`) e enviar
  (`/play`). O Flask faz o proxy HLS, o yt-dlp e o AirPlay 1.
* **pyatv é opcional nesta versão.** Se o Chaquopy não instalar
  o pyatv, o app continua: o modo principal (AirPlay 1 direto)
  usa só a biblioteca padrão do Python e funciona só com o IP
  da TV. Nesse caso, o botão Buscar TV não acha a TV sozinho —
  use o IP dela (o Flask aceita IP sem scan).

## Como gerar o APK pelo GitHub

1. Crie um repositório **novo e vazio** no GitHub.
   **Não use o repositório do projeto Buildozer (v1/v2)** — este
   é um projeto diferente, Android nativo. Pode ser um repo novo.
2. Envie **todo o conteúdo deste ZIP** para esse repositório.
3. Abra **Actions** e rode o workflow **Build APK**
   (ele roda sozinho a cada push).
4. Aguarde o build. O primeiro leva de 15 a 30 min.
5. Em **Artifacts**, baixe `manda-pra-tv-navegador-apk`.
6. Instale no celular (permita “instalar apps desconhecidos”)
   e abra o app. Celular e Apple TV no mesmo Wi-Fi.

> APK de **debug**, para instalar direto no celular.
> Não é para a Play Store sem assinar com sua chave.

## Arquivos do projeto

| Arquivo | O que é |
|---|---|
| `app/src/main/java/org/mandapratv/MainActivity.kt` | O navegador + a aba de funções |
| `app/src/main/java/org/mandapratv/TvApi.kt` | Chamadas HTTP ao Flask local (127.0.0.1:8080) |
| `app/src/main/res/layout/activity_main.xml` | Tela: WebView em cima, botões embaixo |
| `app/src/main/python/servidor.py` | Sobe o Flask dentro do APK |
| `app/src/main/python/manda_pra_tv.py` | Script v10 adaptado (pyatv opcional, IP sem scan) |
| `app/build.gradle.kts` | AGP, Kotlin, Chaquopy, pip (flask, yt-dlp, pyatv) |
| `build.gradle.kts` / `settings.gradle.kts` | Versões travadas do projeto |
| `.github/workflows/build-apk.yml` | VM Ubuntu, JDK 17, Python 3.11, Gradle 8.7, build |

## Versões travadas (não subir uma sozinha)

| Peça | Versão |
|---|---|
| Gradle | **8.7** |
| Android Gradle Plugin | **8.5.2** |
| Kotlin | **2.0.20** |
| JDK | **17** |
| Chaquopy | **15.0.1** (suporta AGP 8.1 a 8.5) |
| Python (dentro do APK) | **3.11** |
| Android API / minSdk | **33 / 24** |

Gradle 9 / AGP 9 quebra o plugin Kotlin antigo (erro
`BaseExtension` da v2). Não crie `blank.yml` nem force outra
versão de Gradle.

## Limitações honestas

* **Remux (ffmpeg):** continua sem funcionar no APK — o
  `ffmpeg` não é empacotado. Use proxy ou direto.
* **YouTube:** o WebView abre o YouTube normal, mas o yt-dlp
  às vezes pede runtime JS (node), que não existe no Android.
  Se um vídeo não mostrar formatos, use **Capturar** — ele
  pega o link `.m3u8` direto da página.
* **pyatv:** é a dependência mais frágil. Se o build falhar
  só nela, comente a linha `install("pyatv")` no
  `app/build.gradle.kts` e use o IP da TV. O resto funciona.
* **Login no YouTube / sites com login:** o WebView guarda
  cookies normais, mas vídeos restritos/privados podem não
  extrair sem login — aí é limitação do yt-dlp, não do app.

## Se o build falhar

Leia o final do log em **Actions**. Os erros mais prováveis:
`Couldn't find Python 3.11` (o workflow já instala o Python
3.11 — confira se você não trocou o workflow), falha no pip
do pyatv (veja acima), ou versão de Gradle trocada.
Me mande o trecho final do log que eu ajusto.

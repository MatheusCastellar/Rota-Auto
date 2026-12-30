# Rota Auto

**Android Auto no painel Tripper Dash de motos Royal Enfield compatíveis.**

Português (Brasil) · [English](README.md)

**[Baixar o APK](https://github.com/MatheusCastellar/Rota-Auto/releases/latest)**

## Prévia funcionando e simulador do painel

Capturas feitas no celular com o **Rota Auto 0.1.54** em inglês. Toque nas imagens para ampliar.

<table>
  <tr><th>Prévia no celular</th><th>Simulador do painel</th></tr>
  <tr>
    <td><a href="docs/images/app-connect-live.png"><img src="docs/images/app-connect-live.png" width="290" alt="Prévia no celular"></a></td>
    <td><a href="docs/images/app-customization-live.png"><img src="docs/images/app-customization-live.png" width="290" alt="Simulador do painel"></a></td>
  </tr>
</table>

Feito por **Matheus Castellar**. Projeto gratuito, da comunidade e sem fins lucrativos, desenvolvido para motociclistas, sem exigir conta no Rota Auto. Versão atual do código: **0.1.55**.

O Rota Auto recebe o vídeo do Android Auto no celular e o transmite pela rede Wi-Fi da moto para o Tripper Dash. Mapas e aplicativos de mídia compatíveis funcionam pelo Android Auto. O Rota Auto cuida da conexão, da adaptação da imagem e dos comandos da moto. Este é o projeto principal com Android Auto, não um aplicativo independente do SDK do Google Maps.

## Disponível em quatro idiomas

**🇧🇷 Português (Brasil) · 🇺🇸 🇬🇧 English · 🇪🇸 Español · 🇮🇳 हिन्दी (Hindi)**

Escolha o idioma do aplicativo pelo **botão de bandeira ao lado de Ajustes**. A documentação do projeto está disponível em português e inglês.

<a href="docs/images/app-languages-live.png"><img src="docs/images/app-languages-live.png" width="260" alt="Seletor de idiomas do Rota Auto: português brasileiro, inglês, espanhol e hindi"></a>

## Na moto

Fotos reais do Rota Auto funcionando em uma Guerrilla 450. A **logo Guerrilla, o widget de informações e o enquadramento são personalizações opcionais**, não a aparência padrão.

<table>
  <tr><th>Spotify</th><th>Mapa e música juntos</th></tr>
  <tr>
    <td><a href="docs/images/dashboard-spotify.jpg"><img src="docs/images/dashboard-spotify.jpg" height="360" alt="Spotify no Tripper Dash, com logo Guerrilla e widget de informações opcionais"></a></td>
    <td><a href="docs/images/dashboard-maps-music.jpg"><img src="docs/images/dashboard-maps-music.jpg" height="360" alt="Tela dividida do Android Auto com Google Maps e Spotify na moto"></a></td>
  </tr>
</table>

## Conexão com a moto

Use **Desconectar** para manter o Android Auto funcionando no celular ou **Parar tudo** para encerrar as duas conexões. O ícone de Wi-Fi permite escolher outra moto.

Em **Ajustes → Conexão com a moto**, escolha **Padrão** ou **Personalizável**. No Padrão, o intervalo se adapta à disponibilidade do Wi-Fi e à resposta do painel. No Personalizável, a mesma pausa de 2 a 32 segundos vale para novas tentativas de Wi-Fi e autenticação. O Android pode levar mais tempo para concluir cada pedido de Wi-Fi. O app continua tentando reconectar à moto salva e autenticar o painel até conseguir ou ser interrompido. A opção **Esqueci ligado** encerra os dois serviços após 2 a 30 minutos sem detectar a rede da moto. A contagem zera se a rede reaparecer, mesmo sem conexão. Os limites de busca do Android podem atrasar a detecção.

<table>
  <tr><th>Ajustes</th><th>Reconexão e desligamento automático</th><th>FPS e taxa de transmissão</th></tr>
  <tr>
    <td><a href="docs/images/app-settings.png"><img src="docs/images/app-settings.png" width="240" alt="Ajustes"></a></td>
    <td><a href="docs/images/app-connection.png"><img src="docs/images/app-connection.png" width="240" alt="Reconexão e desligamento automático"></a></td>
    <td><a href="docs/images/app-video.png"><img src="docs/images/app-video.png" width="240" alt="FPS e taxa de transmissão"></a></td>
  </tr>
</table>

## Comandos do guidão

Configure os botões do mapa e da música separadamente. Ao trocar de perfil, você pode exibir o círculo de comandos com seus atalhos. Os nomes e as ações abaixo são exemplos personalizados.

<table>
  <tr><th>Perfis e modos</th><th>Ações dos botões</th><th>Círculo de comandos</th></tr>
  <tr>
    <td><a href="docs/images/app-menu-settings.png"><img src="docs/images/app-menu-settings.png" width="240" alt="Perfis e modos"></a></td>
    <td><a href="docs/images/app-controls.png"><img src="docs/images/app-controls.png" width="240" alt="Ações dos botões"></a></td>
    <td><a href="docs/images/app-command-preview.png"><img src="docs/images/app-command-preview.png" width="240" alt="Círculo de comandos"></a></td>
  </tr>
</table>

## Personalização do painel

O simulador mostra as mudanças enquanto você ajusta a imagem. A logo e o widget de informações do celular são opcionais.

<table>
  <tr><th>Imagem e enquadramento</th><th>Logo da moto</th><th>Informações do celular</th></tr>
  <tr>
    <td><a href="docs/images/app-geometry-live.png"><img src="docs/images/app-geometry-live.png" width="240" alt="Imagem e enquadramento"></a></td>
    <td><a href="docs/images/app-logo-live.png"><img src="docs/images/app-logo-live.png" width="240" alt="Logo da moto"></a></td>
    <td><a href="docs/images/app-widget-live.png"><img src="docs/images/app-widget-live.png" width="240" alt="Informações do celular"></a></td>
  </tr>
</table>

<details>
<summary>Barra do Android Auto</summary>

<a href="docs/images/app-taskbar.png"><img src="docs/images/app-taskbar.png" width="280" alt="Barra do Android Auto"></a>

</details>

## Atualizações

Abra **Ajustes → Atualizações** para verificar, baixar e instalar releases deste repositório. A busca automática vem ligada e acontece ao abrir o aplicativo, no máximo uma vez a cada seis horas. Pode ser desativada. O download começa quando você solicita. O Android pede permissão para instalar pelo Rota Auto e confirmação da instalação. O atualizador verifica a integridade do APK, o pacote, a versão mais nova e a mesma assinatura antes de instalar. Suas configurações são mantidas.

## Recursos


- Busca e reconexão ao Wi-Fi da moto, com prévia interativa no celular.
- Ajustes de FPS, taxa de vídeo, enquadramento, barra de tarefas e simulador do painel.
- Logo da moto e widget de data, hora, bateria e rede móvel opcionais, com ajustes de posição.
- Três perfis de comandos personalizáveis, entradas separadas de mapa/mídia e menu circular opcional com três perfis.
- Atalhos de aplicativos, assistente de voz, controles de música e letreiro da faixa em reprodução.
- Manobras e distâncias quando informadas pelo Android Auto; círculo nativo de navegação opcional.
- Modo dia/noite do mapa e importação/exportação das configurações.
- Interface em português brasileiro, inglês, espanhol e hindi.

O áudio pode continuar no celular ou no intercomunicador conectado. O comportamento disponível depende do celular, da versão do Android Auto, dos aplicativos instalados e do firmware do painel.

## Requisitos e primeiros passos

- Android **10 ou superior**, com Android Auto instalado e funcionando.
- **Tripper Dash com Wi-Fi** compatível. O Tripper antigo, que usa apenas Bluetooth, é outro dispositivo.
- Instale o Rota Auto e conceda as permissões necessárias aos recursos que utilizar.

1. Abra as configurações do Android Auto no celular. Toque dez vezes em **Versão** para liberar o menu de desenvolvedor do Android Auto.
2. No menu (⋮) da tela principal das configurações do Android Auto, escolha **Iniciar servidor da unidade principal**.
3. Abra o Rota Auto, toque em **Ligar Android Auto** e conecte à rede `RE_` da moto. Para uma moto já selecionada, use **Reconectar Moto**.
4. Defina a rota pelo Google Maps ou outro navegador compatível. Ajuste os comandos e a imagem nas configurações do Rota Auto.

Os nomes dos menus podem variar conforme idioma e versão. A opção do servidor fica no **Android Auto**, não nas opções de depuração USB do Android. A conexão Wi-Fi com a moto não exige cabo USB. Alguns celulares se comportam de forma diferente ao bloquear a tela; o tutorial do aplicativo explica a alternativa de ativar a depuração USB nos aparelhos afetados, mas isso não é necessário em todos os modelos.

## Limitações conhecidas

- É um receptor **não oficial**, sem certificação do Google ou da Royal Enfield. Atualizações podem alterar a compatibilidade.
- Ocultar o círculo nativo de navegação pode impedir o envio de alguns comandos do mapa pelo painel. Não é apenas uma mudança visual.
- Atraso e fluidez dependem da codificação, do Wi-Fi e do processamento do painel. O padrão de fábrica recomendado é **12 fps com meta variável de 200 kb/s**. As configurações já salvas são preservadas.
- Alguns atalhos para abrir aplicativos dependem do layout do Android Auto. Nem todos os aplicativos oferecem o mesmo comportamento.
- Confira funcionamento com tela apagada, intercomunicador e reconexão no seu conjunto de celular e moto. Faça configurações e testes com a moto parada.

## Compilar o projeto

Abra esta pasta no Android Studio, instale o **Android SDK 36** e selecione um **JDK 17 ou superior** compatível com o Gradle. O projeto inclui o Gradle wrapper 9.4.1 e usa Android Gradle Plugin 9.2.1.

Configure o caminho do SDK pelo Android Studio ou em um arquivo local `local.properties`, que não deve ser publicado. Execute:

```sh
./gradlew testDebugUnitTest assembleDebug
```

No Windows, use `gradlew.bat`. O APK de depuração fica em `app/build/outputs/apk/debug/`. As chaves de assinatura de distribuição não estão incluídas; um APK assinado com outra chave não pode atualizar uma instalação assinada pelo autor.

## Contribuições e privacidade

Relate problemas nas Issues do GitHub, indicando versões do Rota Auto/Android, modelo do painel e como reproduzir. Antes de publicar registros ou imagens, remova localização, nomes de redes, dados de contas e outras informações pessoais. Não publique chaves de API ou de assinatura.

O código inclui um **certificado e uma chave públicos de interoperabilidade do receptor**, herdados do Open Headunit (`res/raw/cert` e `res/raw/privkey`). São arquivos de referência do protocolo, não credenciais privadas de assinatura do autor. APKs originais da Royal Enfield, firmwares, credenciais extraídas e diagnósticos pessoais não fazem parte deste repositório.

## Licença e créditos

Distribuído sob **GNU AGPL v3**; consulte [LICENSE](LICENSE). As atribuições e licenças dos componentes estão em [NOTICE](NOTICE) e [licenses/](licenses/).

Agradecimentos a [OpenDash](https://github.com/Nukeio/open-dash), [NorthStar](https://github.com/adityadasika21/NorthStar), [better-dash](https://github.com/norbertFeron/better-dash), [Open Headunit](https://github.com/andreknieriem/open-headunit), [WayFindR Dash Bridge](https://github.com/1857rebels/WayFindR-Dash-Bridge), [REau, de murkiriel](https://github.com/murkiriel/reau) e [Bootstrap Icons](https://github.com/twbs/icons). O NOTICE informa revisões, autores e quais componentes foram aproveitados.

Royal Enfield, logos dos modelos, Android Auto, Google Maps, WhatsApp e YouTube pertencem aos respectivos titulares. A licença do código não concede direitos sobre essas marcas. O projeto não é afiliado nem endossado por essas empresas.

[Grupo de testes no WhatsApp](https://chat.whatsapp.com/C5hLBC3MRAWK0Avu2F1eXS) · [Canal do Matheus no YouTube](https://www.youtube.com/@Castellar450)

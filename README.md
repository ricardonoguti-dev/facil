# Fácil

Um launcher Android em português, criado para tornar mais simples o acesso às funções usadas no dia a dia: ligações, WhatsApp, pessoas favoritas, câmera e fotos. A tela usa textos e botões grandes e mantém o pedido de ajuda em destaque.

O projeto está em desenvolvimento. Foi instalado em um Motorola One Hyper e também executado em um emulador Android; as funções de telefone e SMS precisam ser verificadas no aparelho e com a operadora em que serão usadas.

## Imagens

As capturas foram feitas em um emulador com contatos fictícios. Os aplicativos disponíveis na gaveta variam conforme o aparelho.

| Tela inicial | Gaveta de aplicativos |
|:---:|:---:|
| <img src="docs/images/tela-inicial.png" alt="Tela inicial do Fácil com atalhos, contatos fictícios e botão de ajuda" width="300"> | <img src="docs/images/gaveta-aplicativos.png" alt="Gaveta com pesquisa e ícones dos aplicativos instalados" width="300"> |

## O que o aplicativo faz

- **Tela inicial:** mostra horário, data, porcentagem de bateria e um alerta para carregar quando o nível fica abaixo de 40%.
- **Som do toque:** oferece as opções Mudo, Médio e Alto. As teclas de volume, enquanto o Fácil está aberto, controlam o toque. O Android pode limitar alterações conforme o modo Não Perturbe e o aparelho.
- **Telefone e WhatsApp:** atalhos em destaque para o discador e para o WhatsApp instalado. Se o WhatsApp comum não estiver disponível, o atalho abre a página do aplicativo na loja.
- **Pessoas favoritas:** até quatro contatos, escolhidos pelo seletor do Android. Toque em um favorito para abrir o discador com o número preenchido. Em **Editar contatos**, é possível adicionar, trocar e remover contatos e escolher o primeiro como contato principal.
- **Outros aplicativos:** gaveta com ícones, nomes e pesquisa dos aplicativos disponíveis no perfil atual.
- **Câmera, Fotos e Contatos:** atalhos para as funções do Android. Fotos abre o seletor de imagens do sistema.
- **Pedido de ajuda:** ao segurar o botão por dois segundos, o aplicativo solicita o envio de um SMS aos favoritos e abre o discador com o número do contato principal. A ligação ainda precisa ser confirmada no discador.

## Pedido de ajuda: configuração e limites

1. Em **Editar contatos**, adicione os destinatários e escolha o contato principal. Todos os favoritos configurados são destinatários do SMS.
2. No primeiro pedido, conceda a permissão de SMS quando o Android solicitar. Se ela for negada, o Fácil ainda tenta abrir o discador para o contato principal.
3. Segure **Preciso de ajuda** por dois segundos. A mensagem é: “Preciso de ajuda. Por favor, me ligue agora.”
4. Confirme a ligação no aplicativo de telefone.

O envio depende do aparelho, de um chip ativo, da configuração de SMS, do sinal e da operadora. O Fácil recebe o resultado informado pelo sistema e apresenta avisos; esse resultado não garante que a mensagem foi entregue ou lida. A seleção do chip em aparelhos com mais de um SIM pode depender da configuração do Android. Verifique o fluxo em condições reais antes de depender dele. O Fácil não substitui serviços de emergência.

## Volume durante ligações

Antes de abrir o discador pelo Telefone, por um favorito ou pelo pedido de ajuda, o Fácil tenta configurar o volume de voz no máximo. O resultado depende do aparelho e do Android. A configuração não garante volume máximo em chamadas recebidas ou iniciadas fora do Fácil, nem impede que o volume seja alterado durante uma chamada.

## Instalação e uso

**Requisitos:** Android 10 ou posterior. O aplicativo foi desenvolvido com Kotlin e Jetpack Compose, usando JDK 17, Android SDK e Gradle Wrapper incluído no projeto.

### Android Studio

1. Clone o repositório e abra a pasta no Android Studio.
2. Instale os componentes de SDK solicitados e sincronize o Gradle.
3. Escolha um aparelho ou emulador e execute o módulo `app`.

### Linha de comando

```bash
git clone https://github.com/ricardonoguti-dev/facil.git
cd facil
./gradlew assembleDebug
```

O APK de depuração será gerado em `app/build/outputs/apk/debug/app-debug.apk`. Para instalá-lo em um dispositivo conectado e autorizado:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Quando houver mais de um dispositivo conectado, escolha o destino com `adb -s SERIAL install -r ...`. Para distribuir uma versão final, gere um pacote assinado com sua própria chave de lançamento.

### Definir como tela inicial

Depois de instalar, selecione **Fácil** como aplicativo de início nas configurações de aplicativos padrão do Android. Os nomes dos menus variam entre fabricantes. Para voltar ao launcher anterior, escolha-o na mesma configuração. O botão **Voltar** na tela inicial do Fácil mantém o launcher aberto; ele continua fechando telas internas, como a gaveta de aplicativos.

## Permissões e dados

| Permissão | Finalidade |
| --- | --- |
| `SEND_SMS` | Enviar o pedido de ajuda após autorização no Android. |
| `MODIFY_AUDIO_SETTINGS` | Ajustar o toque e solicitar o volume de voz no discador. |

Os favoritos escolhidos são armazenados localmente no aplicativo. A seleção usa o seletor de contatos do Android. O projeto não implementa conta, serviço próprio de nuvem, rastreamento ou acesso remoto. A gaveta consulta os aplicativos que o Android permite listar no perfil atual.

## Organização do projeto

```text
app/src/main/java/br/com/facil/launcher/MainActivity.kt  Tela, ações e lógica atual
app/src/main/AndroidManifest.xml                         Launcher e permissões
app/build.gradle.kts                                     Configuração Android
assets e capturas em docs/images/                         Imagens deste README
```

## Desenvolvimento e contribuições

Abra uma issue para relatar problemas ou propor melhorias. Ao enviar uma contribuição, descreva o cenário, o aparelho e a versão do Android, e verifique especialmente a legibilidade, o botão Voltar e o fluxo de contatos. Use dados fictícios em capturas e testes.

## Licença

Este projeto é disponibilizado sob a licença MIT. Consulte [LICENSE](LICENSE).

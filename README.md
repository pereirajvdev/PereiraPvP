# PereiraPVP

Mod de cliente para Minecraft 1.21.4 com Fabric, escrito em Java 21. Reúne um HUD de informações e teclas, câmera FreeLook, limitador/contador de CPS, sprint automático e envio de mensagens rápidas configuráveis.

## Visão geral

O PereiraPVP carrega configurações locais durante a inicialização do cliente e registra eventos Fabric para atualizar os recursos por tick, renderizar o HUD e redefinir estados ao entrar ou sair de um mundo/servidor. A interface de configuração permite ajustar o HUD, recursos de PvP, mensagens e posições sem editar arquivos manualmente.

É um mod exclusivamente client-side: o manifesto declara `environment: client`. As mensagens rápidas e o Auto Log são enviados pela conexão normal do jogador para o servidor; sua aceitação depende das regras do servidor.

## Funcionalidades

- **HUD de teclas:** exibe movimento, pulo, ataque e uso de item. Os elementos podem ser posicionados e configurados individualmente.
- **Informações de HUD:** coordenadas, direção cardeal, FPS, distância ao jogador próximo, alcance do último ataque contra outro jogador e botão de ataque independente. A distância próxima só considera jogadores cujas hitboxes intersectam uma área de 6 blocos ao redor do jogador; sem alvo próximo, mostra zero.
- **CPS e limitador:** conta cliques esquerdo/direito numa janela móvel de um segundo. Quando habilitado, limita cada botão pelo intervalo mínimo correspondente ao máximo configurado (1–100 CPS; padrão 15). O valor do contador pode ser exibido conforme `cpsType` (`ALWAYS`, `ON_CLICK` ou `NEVER`).
- **FreeLook:** enquanto a tecla configurada estiver pressionada, move uma câmera em terceira pessoa ao redor do jogador sem alterar a direção para a qual ele olha. A câmera fica a 5 blocos do jogador e restaura a perspectiva anterior ao soltar a tecla. Padrão: `B`.
- **Sprint automático:** inicia sprint enquanto a tecla de avançar está pressionada, sem tela aberta, sem estar usando item ou montado, e com comida acima de 6 (ou habilidade de voar). O jogo interrompe o sprint ao soltar avançar.
- **Hitboxes:** alterna a visualização de hitboxes pela tela de configuração; começa desativada e não persiste entre sessões.
- **Mensagens rápidas:** associa texto a uma tecla; um pressionamento envia o texto uma vez. Se começar com `/`, o texto é enviado como comando; caso contrário, como mensagem de chat. Não dispara enquanto outra tela estiver aberta.
- **Auto Log:** opção na página de mensagens para enviar o texto configurado uma vez por conexão, se não estiver vazio. O conteúdo é enviado ao servidor como chat/comando seguindo a mesma regra da barra inicial `/`.
- **Predefinições:** aplica um conjunto de opções vanilla de PvP ou visual/desempenho, salvando as opções do Minecraft.
- **Aparência e posicionamento:** cores, sombra de texto, modo arco-íris, fundos, layouts predefinidos à esquerda/centro e editor para arrastar componentes do HUD.

## Tecnologias utilizadas

| Tecnologia | Uso |
|---|---|
| Java 21 | Código do mod e alvo de compilação |
| Minecraft 1.21.4 | Jogo-alvo |
| Fabric Loader 0.16.9 | Carregamento do mod (manifesto requer `>=0.16.7`) |
| Fabric API 0.111.0+1.21.4 | Eventos de cliente, renderização HUD, keybindings e conexões |
| Fabric Loom 1.8-SNAPSHOT | Plugin Gradle para desenvolvimento Fabric |
| TOML4J 0.7.2 | Leitura e escrita dos arquivos TOML; incluída no artefato do mod |
| Gradle Wrapper 8.10.2 | Build reproduzível pelo wrapper do projeto |
| SpongePowered Mixin | Integração nos pontos de câmera, renderização e entrada do Minecraft |

As dependências Minecraft, Fabric e bibliotecas de desenvolvimento são declaradas em `build.gradle` e `gradle.properties`.

## Estrutura do projeto

```text
.
├── build.gradle
├── gradle.properties
├── settings.gradle
├── gradlew / gradlew.bat
├── gradle/
│   ├── wrapper/                  # Wrapper Gradle 8.10.2
│   └── gradle-daemon-jvm.properties
└── src/main/
    ├── java/com/pereirapvp/pvp/
    │   ├── PereiraPvpClient.java           # Inicialização client-side e eventos
    │   ├── ClientFeatureController.java       # Keybindings e atualização por tick
    │   ├── LocalChatNotifier.java # Mensagens somente locais no chat
    │   ├── configmenu/            # Menu, páginas e predefinições vanilla
    │   ├── cps/                   # Contagem e limitação de cliques
    │   ├── freelook/              # Estado e movimento da câmera FreeLook
    │   ├── hitbox/                # Alternância de hitboxes
    │   ├── keystrokes/            # HUD, editor de posição, componentes e config
    │   ├── message/               # Mensagens rápidas e Auto Log
    │   ├── mixins/                # Integrações com métodos do Minecraft
    │   ├── sprint/                # Sprint automático
    │   └── util/                  # Escrita atômica e cópia de TOML inválido
    └── resources/
        ├── fabric.mod.json
        └── pereirapvp.pvp.mixins.json
```

`build/`, `.gradle/`, `run/`, `bin/`, `.idea/` e `.vscode/` são diretórios locais/gerados ou de IDE, não fontes necessárias para instalar o mod. O repositório não contém uma suíte de testes declarada.

## Requisitos

- Java/JDK 21. O build define `--release 21`; Minecraft 1.21.4 também requer Java 21.
- Minecraft Java Edition 1.21.4.
- Fabric Loader compatível com 0.16.7 ou superior e Fabric API para Minecraft 1.21.4.
- Acesso à rede na primeira execução do Gradle para baixar as dependências, caso não estejam em cache.

## Instalação e build

Para obter o projeto, clone o repositório e entre no diretório:

```bash
git clone <URL_DO_REPOSITORIO>
cd PereiraPvP
```

A URL remota não está definida nos arquivos analisados. Use o JDK 21 e o wrapper incluído; não é necessário instalar Gradle globalmente.

No Windows PowerShell:

```powershell
./gradlew.bat build
```

No Linux/macOS:

```bash
./gradlew build
```

O JAR resultante é gerado em `build/libs/`. Para usar, copie o JAR de mod para a pasta `mods` de uma instalação Minecraft 1.21.4 com Fabric Loader e Fabric API. O nome exato do arquivo depende das propriedades atuais de versão do projeto.

Para abrir o cliente de desenvolvimento configurado pelo Loom:

```powershell
./gradlew.bat runClient
```

```bash
./gradlew runClient
```

## Como utilizar

O projeto não define uma aplicação CLI nem argumentos de linha de comando próprios. Sua interface é dentro do Minecraft.

1. Inicie Minecraft 1.21.4 com Fabric e o mod instalado.
2. Abra **Opções → Controles → Atribuições de teclas** e procure a categoria PereiraPVP. Os binds para abrir configuração e editor de posição iniciam sem tecla atribuída (`UNKNOWN`); atribua teclas antes de usar.
3. Abra a configuração e use os botões `<` e `>` para percorrer as três páginas: configuração, aparência/posição e mensagens.
4. Na página de configuração, ajuste opções como HUD, CPS, sprint e tecla FreeLook. A tecla FreeLook padrão é `B`.
5. Na página de mensagens, adicione uma linha, escolha a tecla e informe o texto. Feche a tela para salvar as mensagens editadas.

Exemplo de associação: uma tecla configurada com `GG` envia `GG` no chat do servidor; uma tecla configurada com `/spawn` envia o comando `spawn`. Esses exemplos ilustram a regra implementada, mas o resultado do comando depende do servidor. As entradas aceitam até 256 caracteres.

As opções de predefinição são acionadas pela interface: **Apply PvP Configs** desativa bobbing, efeitos de FOV/dano, câmera suave, auto-jump e sombras de entidades. **Apply Visual Configs** reduz distâncias e efeitos, escolhe gráficos rápidos, desativa VSync e define limite de 260 FPS, entre outros ajustes. Ambas salvam as opções vanilla; os valores substituídos são os definidos em `OptionPresets.java`.

## Arquitetura e funcionamento interno

1. `PereiraPvpClient.onInitializeClient()` carrega `KeystrokesConfig` e `QuickMessagesConfig`, registra `ClientFeatureController`, o callback de ataques, o renderizador HUD e callbacks de tick/conexão.
2. `ClientFeatureController` registra os dois keybindings de interface e, no fim de cada tick, abre telas quando solicitadas. Também processa Auto Log, mensagens rápidas, FreeLook, sprint, hitboxes e atualização dos dados do HUD.
3. `KeystrokeOverlay` implementa `HudRenderCallback` e desenha o bloco principal e os componentes independentes. `KeystrokeRows` monta as linhas; componentes em `keystrokes/components` desenham teclas, números e textos. Dados mais lentos são calculados/armazenados para exibição.
4. `PlayerAttackCallbackRegistrar` registra ataques para atualizar o alcance do último ataque contra outro jogador. `MixinMinecraft` e `MixinGameRenderer` participam do fluxo de FreeLook; `MixinCamera` aplica pose e orientação da câmera, e `MixinMouseHandler` impede que o movimento do mouse gire o jogador enquanto o modo está ativo.
5. A limitação e a contagem são separadas por botão em `ClickRateController`/`ClickLimiter`; os mixins interceptam as ações de ataque e uso para permitir ou descartar cliques.
6. Ao entrar ou sair de mundo/servidor, `PereiraPvpClient` limpa o estado de sessão do Auto Log, contadores CPS, valores temporários do HUD e FreeLook.

`AtomicConfigFile` grava TOML por arquivo temporário no mesmo diretório e substituição atômica (com fallback quando o sistema de arquivos não suporta movimento atômico). Se a configuração não puder ser analisada, é usada a configuração padrão e a origem inválida é copiada com sufixo `.corrupt` quando possível.

## Configurações

Os caminhos abaixo são relativos ao diretório `config` do perfil Minecraft usado:

| Arquivo | Conteúdo |
|---|---|
| `config/Keystrokes.toml` | Opções do HUD, posições, cores, CPS, sprint, FreeLook e Auto Log. Criado no primeiro uso se ainda não existir. |
| `config/pereirapvp/quick_messages.toml` | Lista `quick_messages`, contendo pares de código de tecla GLFW e texto. Criado ao salvar mensagens pela interface. |

A interface grava a configuração principal ao fechar e também salva alterações em pontos específicos. Mensagens rápidas são substituídas e gravadas ao confirmar as edições/fechar ou trocar a página. `maxCPS` é limitado ao intervalo 1–100 ao carregar. Chaves TOML ausentes mantêm valores padrão.

A senha/texto de Auto Log é armazenada em texto simples no arquivo local `Keystrokes.toml`; não compartilhe esse arquivo se ele contiver credenciais. O código não define variáveis de ambiente para configuração.

Os keybindings de interface são configurados pela tela vanilla de controles. A tecla FreeLook é configurada pelo menu do mod e aceita teclado ou botão do mouse.

## Tratamento de erros e logs

O logger do mod tem o nome `pereirapvp`; mensagens de falha de leitura, gravação e backup são emitidas no log do cliente Minecraft/Gradle. Não há arquivo de log próprio do mod.

- TOML principal inválido: registra erro, tenta guardar uma cópia `.corrupt`, usa padrões e continua.
- TOML de mensagens inválido: registra erro, tenta guardar cópia `.corrupt` e inicia sem mensagens rápidas carregadas.
- Falha de gravação: registra erro; a escrita temporária evita substituir o arquivo anterior antes de o conteúdo novo estar pronto.
- Arquivos temporários de gravação usam sufixo `.tmp` e são excluídos após a tentativa de substituição.

## Solução de problemas

| Sintoma | Causa provável e ação |
|---|---|
| Mod não aparece ou falha ao carregar | Confirme Minecraft 1.21.4, Java 21, Fabric Loader compatível e Fabric API instalada. Consulte o log do launcher. |
| Teclas de configuração/posição não abrem as telas | Os dois binds começam sem tecla. Atribua-os em **Opções → Controles**. |
| Configuração volta aos padrões | Verifique o log por erro de parse e procure `Keystrokes.toml.corrupt` no diretório `config`. Corrija/remova o TOML inválido e reinicie. |
| Mensagens rápidas não carregam | Verifique `config/pereirapvp/quick_messages.toml` e o log; um parse inválido faz o arquivo ser copiado com sufixo `.corrupt`. |
| Clique parece ser ignorado | Se o limitador estiver habilitado, o intervalo configurado pode descartar cliques abaixo do limite. Ajuste/desative-o no menu. |
| FreeLook não ativa | Verifique se está habilitado, se a tecla está atribuída e se nenhuma tela está aberta. O modo funciona por pressionamento mantido. |
| Alterações manuais de configuração não aparecem | Feche o jogo antes de editar os arquivos e reinicie para recarregar; as configurações são carregadas durante a inicialização e mantidas em memória. |

## Limitações e observações

- Mod client-side; não instala nem configura plugins no servidor.
- Mensagens e Auto Log usam a conexão normal do jogador e estão sujeitos às regras e permissões do servidor.
- Auto Log tenta enviar o texto não vazio uma vez por conexão; o mod não valida o significado do comando ou resposta do servidor.
- Hitbox é temporário e começa desligado. Estados de sessão do HUD, CPS, mensagens e câmera são limpos na troca de conexão.
- Há somente manifestos de mixin para cliente; a compatibilidade com outros mods que alteram os mesmos métodos não está especificada.
- `build.gradle` inclui uma tarefa para empacotar `LICENSE`, mas não há arquivo `LICENSE` no conteúdo do projeto analisado. O manifesto declara licença MIT; o texto/arquivo de licença e a autoria além do campo `Pereira` não puderam ser verificados aqui.

## Desenvolvimento e manutenção

O projeto usa Gradle Wrapper e Fabric Loom. Os fontes estão em `src/main/java`, recursos em `src/main/resources`. Para desenvolver, use Java 21, execute `runClient` e gere o JAR com `build` conforme os comandos acima. Não há tarefas ou framework de testes definidos no código/configuração analisados; portanto não há comando de teste confirmado neste README.

Para adicionar ou alterar comportamento, identifique primeiro o módulo responsável (`keystrokes`, `cps`, `freelook`, `message`, `sprint` ou `hitbox`), conecte eventos/keybindings em `ClientFeatureController` ou inicialização em `PereiraPvpClient` quando necessário e atualize a interface/configuração se a opção precisar ser persistida. Recursos que interceptam métodos do Minecraft devem também refletir as declarações em `pereirapvp.pvp.mixins.json`.

## Licença e autoria

`fabric.mod.json` identifica o projeto como **MIT** e lista **Pereira** como autor. O arquivo de texto da licença não está presente no checkout analisado, portanto os termos completos não puderam ser confirmados a partir dos arquivos disponíveis.

<img src="docs/jolven.svg" width="100" alt="Ícone do Jolven">

# Jolven

Transforme a tela inicial do Android em uma biblioteca de jogos. Reúna ROMs e jogos instalados, escolha capas, aplique traduções em cópias e retome uma partida com o controle na mão. Você pode usar o Jolven só como emulador ou escolhê-lo como launcher e navegador padrão, de forma independente.

**[Baixar APK de teste](https://github.com/zonaro/Jolven/releases/latest/download/Jolven.apk)** · [Downloads e Obtainium](https://zonaro.github.io/Jolven/#downloads) · [Ocean](https://github.com/zonaro/Jolven/releases/latest/download/Ocean.json) · [Orbit](https://github.com/zonaro/Jolven/releases/latest/download/Orbit.zip) · [Relatar problema](https://github.com/zonaro/Jolven/issues)

[Manual no site](https://zonaro.github.io/Jolven/manual.html) · [Instalação](#instalação) · [Biblioteca](#biblioteca) · [Capas e dados](#capas-e-dados) · [Navegador](#navegador) · [Patches](#patches) · [Arquivos](#arquivos) · [Partidas](#partidas) · [Multijogador](#multijogador) · [Compilação](#compilação)

## Instalação

| Requisito | O que conferir |
| --- | --- |
| Android | 7.0 Nougat ou superior, API mínima 24. Celulares, tablets, portáteis Android e Android TV. |
| Processador e sistema | O APK padrão inclui ARM64 e x86_64. Um processador de 64 bits com Android de 32 bits exige outra compilação. |
| Memória e vídeo | Cada núcleo tem seus próprios requisitos. Versão mínima do app não garante desempenho em jogos 3D, compatibilidade com Vulkan ou suporte a todos os consoles. |
| Identificação | Jolven · `br.com.redclaw.jolven` · variante de teste Free Dynamic. |
| Conteúdo | Use suas próprias ROMs, BIOS e arquivos de sistema. Alguns núcleos precisam de internet no primeiro uso. |

1. Baixe o APK em Releases ou adicione o repositório https://github.com/zonaro/Jolven ao Obtainium.
2. Abra o APK. Se solicitado, autorize a instalação dessa fonte no Android. Esta é uma compilação de desenvolvimento.
3. Escolha a pasta que contém seus jogos e permita o acesso. Aguarde a indexação das subpastas. A estrutura por console ajuda a resolver extensões ambíguas.
4. Abra um jogo. Se o núcleo pedir uma BIOS, confira a seção de BIOS nas configurações, coloque o arquivo correspondente na biblioteca e atualize o índice.

**Migração.** Uma instalação com outro identificador tem dados privados separados. Exporte seus saves no app anterior, mantenha uma cópia fora da pasta do aplicativo e importe no Jolven. Verifique as partidas antes de desinstalar a versão antiga. Permissões e credenciais precisam ser configuradas novamente.

## Biblioteca

### Tela inicial e Android TV

- Para usar o botão Início, abra as configurações de aplicativos padrão do Android e escolha **Jolven** como app de início. Para desfazer, selecione o launcher anterior. Alguns fabricantes e TVs restringem essa troca.
- **Android** mostra os jogos instalados identificados pelo sistema. **Apps** abre a gaveta dos aplicativos com atividade inicializável visível. Um jogo categorizado incorretamente pode aparecer apenas na gaveta.
- Pesquise por título, marque favoritos e abra jogos recentes. A biblioteca é compartilhada entre as interfaces. Na TV, mantenha o botão de seleção pressionado sobre o jogo para abrir seus detalhes. Alguns sites e seletores de documentos funcionam melhor com mouse ou teclado.
- No carrossel, use o direcional para navegar, **A** para abrir, **B** para voltar, **X** para favorito, **Y** para jogo surpresa, **Start** para configurações e **Select** para pesquisa ou menu contextual. Na lista de consoles, pressione ↑ para alcançar a barra de ferramentas.

### Aparência

Em **Configurações → Interface**, toque para alternar e volte ao início. **Default** prioriza a biblioteca, **Artflix** destaca as artes, **PS5** usa uma faixa de jogos e **PS3** organiza a navegação em eixos. Os nomes dos temas indicam o visual. Não significam emulação desses consoles.

**Cor do Jolven** alterna entre violeta, azul, esmeralda, rosa e sistema. A opção de sistema usa as cores dinâmicas no Android 12+ e recorre ao violeta em versões anteriores. Nos carrosséis, use **Paleta** para alternar entre Jolven, claro, escuro, noite, console e retrô. O efeito varia conforme o tema. Escolha um fundo por console e personalize a arte de cada jogo nos detalhes. Mantenha o acesso ao arquivo de fundo.

| Identidade visual | Cor |
| --- | --- |
| Gradiente do símbolo J na Tela | `#7C3AED` → `#8B5CF6` |
| Contraste e áreas selecionadas | `#6D28D9` |
| Destaques sobre fundo escuro | `#A78BFA` |
| Texto suave e detalhes | `#C4B5FD` |

A escolha de cor altera a interface. O ícone instalado conserva a identidade padrão e oferece uma camada monocromática para launchers compatíveis com ícones temáticos.

### Plataformas

| Família | Sistemas disponíveis no catálogo |
| --- | --- |
| Nintendo | NES, SNES, Nintendo 64, GameCube, Wii, Game Boy, Game Boy Color, Game Boy Advance, DS e 3DS |
| Sega | Master System, Mega Drive / Genesis, Sega CD, Game Gear, Saturn e Dreamcast |
| Sony | PlayStation, PlayStation 2 e PSP |
| Atari | 2600, 7800 e Lynx |
| Outros consoles | PC Engine, Neo Geo Pocket e Color, WonderSwan e Color |
| Arcade | FinalBurn Neo e MAME 2003 Plus |
| Outros ambientes | DOS, J2ME, TIC-80 e PICO-8 |
| Android | Execução nativa dos jogos instalados |

A disponibilidade depende da arquitetura, do núcleo e do formato. Em arcade, confira a versão do conjunto de ROMs. Para discos com várias faixas, preserve os arquivos auxiliares e os nomes referenciados. Em **Detalhes**, escolha o núcleo quando houver mais de uma opção. Estados rápidos de núcleos diferentes podem ser incompatíveis.

## Capas e dados

Abra **Configurações → Fontes de jogos e capas** ou **Detalhes → Fontes**. Cadastre apenas as fontes que pretende usar. Não publique credenciais em capturas de tela ou relatórios.

| Fonte | Credencial | Uso |
| --- | --- | --- |
| IGDB | Client ID e Client Secret da aplicação Twitch | Busca de títulos, dados, capas e imagens |
| TheGamesDB | API key | Dados de catálogo e artes disponíveis |
| SteamGridDB | API key | Capas alternativas |
| SteamDB | Nenhuma | Abre a pesquisa no navegador. Não fornece as capas via API. |
| RetroAchievements | Usuário e Web API key para consulta, token de login para jogar | Progresso da conta e conquistas em jogos compatíveis |

1. Abra **Detalhes → Buscar dados**. A pesquisa começa com o nome do jogo. **Nome da ROM** refaz a consulta com o nome limpo do arquivo.
2. Para corrigir uma correspondência, edite **Jogo ou ROM** e toque em **Buscar**. Retire abreviações, região ou versão e confira o resultado antes de aplicar.
3. Compare os dados e as imagens retornadas. A disponibilidade de capas, descrições e capturas varia conforme a fonte. Em **Editar**, revise o título, a descrição e os demais campos importados. O título é obrigatório.
4. Use **Capa na web** para pesquisar imagens. Mantenha a imagem pressionada e confirme a prévia. Você pode desfazer a troca antes de **Salvar**. A edição altera a ficha local, preservando o arquivo da ROM.

## Navegador

Abra **Web**. Em **⋮ → Definir como navegador padrão**, escolha o Jolven no Android. Links da web externos usam HTTP ou HTTPS e o app tenta abrir HTTP em HTTPS. Sites exclusivamente HTTP podem falhar. Mantenha o Android System WebView atualizado.

- Abra e feche abas, avance, volte, recarregue, localize texto, compartilhe páginas, consulte o histórico e gerencie favoritos. Em links, mantenha pressionado para abrir em outra aba, baixar ou compartilhar.
- Alterne a versão móvel e a versão para computador, controle JavaScript e cookies de terceiros. Bloqueá-los pode impedir logins e downloads.
- Quando o WebView oferece múltiplos perfis, **Pessoal**, **Jogos** e **Trabalho** separam cookies, dados de sites, histórico, favoritos e downloads. Trocar de perfil fecha abas. Limpar dados preserva favoritos e arquivos baixados.

### Automações de imagens e downloads

| Ação | Resultado |
| --- | --- |
| Segurar uma imagem → Definir como papel de parede | Confira a prévia e confirme a alteração no dispositivo. |
| Aplicar como capa de jogo | Escolha o jogo da biblioteca e confirme a imagem. |
| Aplicar como plano de fundo de jogo | Personalize a ficha e os temas que apresentam fundos. |
| Salvar imagem | Escolha um destino para guardar uma cópia. |
| Confirmar download | O app guarda o arquivo no perfil e oferece análise de ROMs ou patches compatíveis. |
| Downloads → Analisar e importar | Repita a análise sem baixar novamente. Também é possível exportar ou excluir o arquivo. |
| Importar arquivo local | Use o mesmo fluxo para arquivos que já estão no aparelho. |

As ações de imagem aceitam links diretos HTTPS e imagens embutidas em base64 de até 12 MiB e 48 megapixels. Canvas, URLs blob e páginas que capturam o toque podem impedir a seleção. Mantenha o navegador aberto durante transferências.

**Arquivos compactados.** O importador lê ZIP, 7z, TAR, TAR.GZ, TAR.XZ, TAR.BZ2, GZip, XZ e BZip2. Limite de 512 MiB por download ou entrada. Selecione um item por vez. Arquivos protegidos por senha e extração recursiva não são suportados.

**Destino.** O app cruza a extensão com o catálogo. Quando há mais de um console possível, você decide o destino. Confirme a cópia para a pasta do sistema na raiz da biblioteca. Se faltar acesso de escrita, escolha a raiz novamente. Para outro destino, use **Salvar como**. Atualize a biblioteca se o jogo não aparecer.

## Patches

Para aplicar uma tradução, por exemplo, baixe o patch ou abra o arquivo local, selecione a entrada do arquivo compactado e confirme a ROM base **descompactada**. Confira plataforma e revisão. O Jolven grava o resultado em um novo arquivo e mantém a ROM original.

| Formato | Como escolher a base |
| --- | --- |
| BPS1 e UPS1 | Busca por tamanho e CRC quando o provedor informa o tamanho. Valida os CRCs da origem, do patch e do resultado. |
| IPS | Escolha manualmente a ROM indicada pelo autor. O formato não identifica de modo confiável a revisão correta. |
| XDelta, XDelta3, VCD e VCDIFF | Escolha manual. Validação Adler-32 quando presente. Tabela padrão, seções sem compressão ou LZMA2. Sem DJW ou tabelas personalizadas. |

Limites de **12 MiB por patch** e **32 MiB por ROM base**. Se o CRC divergir, confira região, revisão e presença de cabeçalho. Não renomeie a extensão para forçar outro formato. Guarde um backup dos saves e teste a cópia separadamente.

## Arquivos

Em **Arquivos → Locais**, abra uma pasta, armazenamento USB ou provedor do Android. Use **Aba B** ou os dois painéis para preparar o destino. Toque em um item para abrir o menu e segure para seleção múltipla.

- **Permissões.** Em **Configurações → Acesso a todos os arquivos** ou **Arquivos → Acesso total**, autorize o acesso ao armazenamento compartilhado. No Android 11+ isso abre o acesso especial. No Android 7 a 10 são usadas permissões de armazenamento. Os dados privados de outros apps permanecem protegidos. Para limitar o acesso, use o seletor de pastas.
- **Organização.** Crie pastas e textos, copie, mova, compartilhe, renomeie em lote e consulte propriedades. Verifique prévias antes de confirmar. Exclusões são permanentes. Cancelar uma operação não desfaz itens já concluídos.
- **Mais.** Favorite pastas, busque nas subpastas, mostre arquivos ocultos, consulte espaço por extensão e encontre duplicados por SHA-256. Confira as cópias antes de excluir.
- **Ferramentas.** Crie e extraia ZIP em pastas novas, com até 10 mil entradas, 512 MiB por entrada e 2 GiB no total. O editor UTF-8 salva cópias de entradas de até 512 KiB. O visualizador hexadecimal mostra o primeiro KiB.
- **Google Drive.** Na variante Free, use **Locais → Importar do Drive** com o provedor instalado e **Salvar como** para exportar. Na variante Play, a conta de sincronização também pode exportar cópias dos saves privados. Isso requer configurar a autenticação para o pacote e assinatura usados.
- **SMB 2/3.** Informe servidor e caminho no formato `compartilhamento/subpasta`. Explore o NAS, copie arquivos ou adicione à biblioteca. Mantenha o servidor disponível durante a indexação. No Android 8+, núcleos compatíveis leem arquivos virtuais. Os demais usam cache local.
- **WebDAV.** Conecte o servidor, navegue pelas pastas, salve uma cópia, analise ROMs e patches ou envie arquivos da pasta local sem substituir os existentes.

## Partidas

**Controles.** Ajuste posição, escala, opacidade e fundo dos botões. Na configuração de entrada, selecione o controle físico e mapeie os botões. L2 e R2 incluem suporte aos eixos de gatilho. Alguns dispositivos enviam L2 como freio. Inclinação e múltiplos controles dependem do sistema emulado.

**Skins.** Na aparência dos controles, importe um [preset JSON](docs/skins/ocean.json), confira a prévia e aplique. Exporte as cores para reutilizar. Para variar por layout, desative o compartilhamento. **Overlay ZIP** aceita um CFG e imagens PNG com botões digitais, combinações e áreas direcionais. Selecione a página adequada à orientação. Limites de 12 MiB compactados e 20 MiB expandidos. **Remover overlay** restaura os controles nativos.

**Vídeo e saves.** Nos núcleos compatíveis, configure filtros LCD/CRT, modo HD, gravação automática, retomada e estados rápidos. Diferencie o save interno do jogo de uma captura de estado do núcleo. Use a exportação e importação de saves para backups e configure uma pasta ou serviço compatível para sincronizar. Evite jogar simultaneamente no mesmo save em dois dispositivos.

**Retrocesso e códigos.** O menu móvel permite retrocesso opcional e um código por sessão local, conforme o núcleo. O histórico registra uma amostra por segundo até 30 amostras ou 16 MiB. Retroceda até cinco amostras por vez. Restauração e códigos são bloqueados em partidas de rede.

**Vulkan e conquistas.** Consulte o progresso em **Detalhes → Conquistas**. Para desbloquear durante a partida, obtenha o token de login e ative a opção de conquistas no motor Alpha. Vulkan também é experimental. O motor alternativo aceita toque e controle físico e grava a memória do cartucho. Desative as duas opções para voltar ao motor padrão com estados rápidos, netplay e Link Cable.

## Multijogador

| Modalidade | Como usar |
| --- | --- |
| Mesmo aparelho | Conecte controles e atribua jogadores em um jogo compatível. |
| Rede local | Use a mesma versão do app, núcleo e ROM. Crie uma sala no menu de pausa e entre no segundo dispositivo por descoberta ou IP. Use uma rede de confiança. |
| Internet | O endereço padrão https://jolven.redclaw.com.br/relay depende da ativação do serviço. Configure um [servidor TLS de confiança](relay/README.md). Informe o mesmo domínio e porta nos dois aparelhos. Envie o código de convite em privado. Ele expira em 180 segundos. |
| Link Cable GB/GBC | Escolha TGB Dual nos detalhes. Use a mesma ROM ou escolha uma segunda ROM descompactada. Alterne P1/P2 ou conecte dois controles. A dupla possui save separado. |
| Link Cable em LAN | Abra as duas ROMs na mesma ordem nos dois aparelhos. Em pausa, escolha Link Cable e rede local. Use descoberta ou IPv4 do anfitrião na porta TCP 55435. |

A rede local não cifra o tráfego. Não exponha a porta LAN à internet. A sala pela internet usa um retransmissor privado, sem serviço público incluído. O servidor pode ler o tráfego e o convidado recebe o estado da partida. Use somente com pessoas de confiança.

### Quem grava a partida no Link Cable?

Na LAN, o anfitrião joga como P1 e grava o save. O convidado controla P2 e recebe o estado inicial. Para voltar a salvar sua própria partida, saia do jogo e abra uma sessão local. Cada aparelho precisa das ROMs. A rede não envia esses arquivos.

## Ajuda e diagnóstico

Abra **Configurações → Manual do Jolven** no celular ou na TV para consultar esta versão sem conexão. Os links externos exigem internet. No site, digite uma palavra como “tradução” ou “BIOS” para filtrar capítulos. Limpe a busca para recuperar o índice completo.

### Antes de atualizar ou trocar de aparelho

1. Salve dentro do jogo, feche a partida e exporte os saves para uma pasta fora do app. Copie também suas ROMs, BIOS e skins separadamente.
2. No destino, instale o Jolven, conceda acesso à biblioteca e selecione o mesmo núcleo. Importe o backup.
3. Abra o jogo pelo início e carregue a partida pelo menu do próprio jogo. Confira o progresso antes de apagar qualquer cópia. Se houver sincronização, evite que uma pasta vazia substitua os arquivos antigos.

### Problemas frequentes

| Sintoma | O que verificar primeiro |
| --- | --- |
| APK não instala | Confira versão do Android, arquitetura do sistema e assinatura da instalação anterior. Preserve os saves antes de remover o app. |
| Jogo ausente | Verifique se o seletor ainda dá acesso à pasta, se o NAS está conectado e se o formato pertence ao console escolhido. Atualize o índice. |
| Jogo fecha ao abrir | Teste a ROM original, confira a BIOS e tente o motor padrão com HD desativado. |
| Tradução falha | Compare revisão e região com as instruções do patch. Extraia a ROM base e confira os limites em Patches. |
| Controle desalinhado | Confira a página do overlay e a orientação. Remova o overlay para testar o layout nativo. |
| Sala não aparece | Confira a rede, o isolamento de clientes do Wi-Fi e o IP local. Para Link Cable, confira também a ordem das ROMs. |
| Progresso sumiu | Confira o núcleo e se abriu a versão traduzida ou a original. Preserve os arquivos atuais antes de importar um backup. |

Para [relatar um problema](https://github.com/zonaro/Jolven/issues), informe versão do app e do Android, aparelho, núcleo, formato do arquivo e passos para reproduzir. Remova tokens, chaves, endereços privados e códigos de convite. Não anexe ROMs nem BIOS.

## Compilação

Use JDK 17, Android SDK, NDK 26.1.10909125 e CMake 3.22.1. Reserve espaço para os submódulos e as bibliotecas nativas. A automação de [build Android](.github/workflows/android-home.yml) lista as etapas e verifica o pacote, o nome e as duas arquiteturas.

```sh
git clone --recursive https://github.com/zonaro/Jolven.git
cd Jolven
bash scripts/build-jolven.sh
```

O APK fica em `dist/Jolven-debug.apk`. Para uma instalação pública, use uma assinatura de produção própria e valide em dispositivo real.

Para atualizar o manual, edite o README a partir de Instalação, execute `python3 scripts/manual.py` com Pandoc 3 e inclua o HTML gerado no commit. O site e o APK compartilham esse arquivo.

## Créditos, origens e licenças

- [Lemuroid](https://github.com/Swordfish90/Lemuroid), de Swordfish90 e colaboradores, é a base do projeto. Emulação com Libretro, LibretroDroid e os respectivos núcleos. Código derivado sob GPLv3, respeitadas as licenças de cada componente.
- [Cartridge](https://github.com/soujoaomoraes/Cartridge) contribuiu com interfaces, temas, controles, sistemas e partidas em rede. Veja [notas da integração](CARTRIDGE.md) e [netplay](NETPLAY.md).
- [AlphaLemuroid](https://github.com/BetterCallShiv/AlphaLemuroid) e [LibretroDroid de BetterCallShiv](https://github.com/BetterCallShiv/LibretroDroid) para IPS e motor alternativo.
- [PlayRetro](https://github.com/branches78/PlayRetro) para armazenamento de rede e [lemuroid-sync](https://github.com/sybenx/lemuroid-sync) para sincronização por pasta.
- [Mopivo](https://github.com/zonaro/Mopivo) e [Feather Browser](https://github.com/aanneion/feather_browser) como referências de navegação. [RomPatcher.js](https://github.com/marcrobledo/RomPatcher.js) como referência de formatos.
- [FileExplorer](https://github.com/SysAdminDoc/FileExplorer) para ferramentas de arquivos e renomeação, sob MIT. Consulte os avisos de licença distribuídos nos módulos, incluindo J2ME Loader e os núcleos externos.

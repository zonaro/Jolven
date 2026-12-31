# Link Cable, Android TV e skins

## Game Boy e Game Boy Color

1. Nos detalhes do jogo, selecione o núcleo TGB Dual. Escolha a segunda ROM descompactada ou mantenha a mesma para os dois jogadores.
2. No mesmo aparelho, alterne o controle de toque em P1/P2 ou use dois controles físicos. A dupla usa um save separado.
3. Em dois aparelhos, abra as mesmas ROMs na mesma ordem e na mesma versão do app. No menu de pausa abra Link Cable · LAN. Crie a partida no primeiro aparelho e entre no segundo pela descoberta local ou pelo IP do anfitrião (TCP 55435). A TV oferece entrada por IPv4.
4. O anfitrião controla P1 e grava o save. O convidado controla P2 e recebe o estado inicial do anfitrião. A sessão não transfere arquivos de ROM. O convidado precisa sair do jogo para voltar a gravar saves próprios.

Use uma rede privada de confiança. O protocolo local não autentica usuários nem cifra o tráfego. A identificação da dupla serve apenas para recusar ROMs incompatíveis. Não exponha a porta à internet. Não há retransmissor público.

## Android TV

Use a seção de configurações da tela inicial para abrir a biblioteca completa, apps, jogos Android, navegador e explorador. Mantenha o botão de seleção pressionado no jogo para abrir os detalhes. Alguns sites e provedores de documentos exigem teclado ou mouse.

## Skins

Abra a aparência dos controles. Importe um [preset JSON](skins/ocean.json), confira as cores e toque em Aplicar. Para aplicar por layout, desative a aparência compartilhada no editor da partida. Use Exportar para guardar uma cópia.

O formato v1 aceita até 16 KiB de JSON UTF-8. As cores base e accent precisam ser distintas e seguir #RRGGBB. A escala normalizada varia entre 0 e 1 (75% a 150%), a opacidade entre 0,1 e 1. O campo transparentBackground é booleano. O formato não inclui imagens ou geometria de outros emuladores.

## Partida pela internet

O netplay de dois jogadores aceita [servidor TLS privado](../relay/README.md). O modo Link Cable LAN continua local.

## Controles gráficos

Em Aparência dos controles → Overlay ZIP, abra o arquivo sem descompactar, escolha uma página e aplique. Use Remover overlay para restaurar os controles nativos. Cada ZIP deve ter um CFG e imagens PNG. São aceitos botões digitais, combinações, áreas direcionais e regiões radiais ou retangulares. O suporte é parcial para o formato de overlays do RetroArch. Limites de 12 MiB compactados e 20 MiB descompactados.

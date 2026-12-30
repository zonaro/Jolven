# Navegador e importação

No Lemuroid Default ou no Cartridge, abra Web. Em ⋮ → Definir como navegador padrão, o Android solicita a escolha de navegador. A seleção de tela inicial é independente. URLs externas são aceitas apenas pelos esquemas http e https. Links HTTP são promovidos a HTTPS.

A implementação usa Android System WebView. A referência funcional para abas, favoritos, histórico e perfis foi [Feather Browser](https://github.com/aanneion/feather_browser). Em aparelhos com MULTI_PROFILE, Pessoal, Jogos e Trabalho separam cookies, dados de sites, downloads, histórico e favoritos. Trocar de perfil fecha as abas. Limpar dados preserva downloads e favoritos.

## Imagens

Mantenha pressionada uma imagem para aplicar ao papel de parede, à capa ou ao fundo de um jogo. Confira a prévia e o jogo antes de confirmar. O fundo é exibido na ficha do jogo e nos três temas do Cartridge. Ações disponíveis para imagens diretas HTTPS ou data:image em base64, até 12 MiB e 48 megapixels. Canvas, blob e páginas que interceptam o toque podem impedir a seleção.

## ROMs e patches

Downloads exigem confirmação e ficam no armazenamento privado do perfil. Mantenha o navegador aberto durante a transferência. O menu Downloads permite analisar novamente, exportar ou excluir. Também é possível importar um arquivo local.

- Limite de 512 MiB por download ou entrada. ZIP, 7z, TAR, TAR.GZ, TAR.XZ, TAR.BZ2, GZip, XZ e BZip2. Escolha um item por vez. Sem extração recursiva ou arquivos com senha.
- O app usa as extensões de GameSystem. Escolha o console se houver mais de uma possibilidade. A importação cria uma cópia na pasta do sistema sob a raiz da biblioteca. Se faltar permissão de escrita, selecione a raiz. Para destinos fora da biblioteca use Salvar como.
- IPS via [AlphaLemuroid](https://github.com/BetterCallShiv/AlphaLemuroid). BPS1, UPS1 e VCDIFF implementados em Kotlin com [RomPatcher.js](https://github.com/marcrobledo/RomPatcher.js) como referência. VCDIFF usa a tabela padrão e suporta seções sem compressão ou LZMA2. Sem DJW ou tabelas personalizadas.
- Limites do importador de patches de 12 MiB por patch e 32 MiB por ROM base. Use uma ROM descompactada. BPS e UPS conferem os CRCs do patch, da origem e do resultado. A busca automática usa tamanho e CRC quando o provedor informa o tamanho. Em IPS e VCDIFF escolha a ROM manualmente. VCDIFF verifica Adler-32 quando presente. O resultado é um novo arquivo, sem substituição automática. Se o app não reconhecer a extensão, use Salvar como.

## Verificação em dispositivo

1. Testar um link externo após definir o navegador padrão, voltar, avançar, abrir e fechar abas, selecionar arquivos e alternar perfis.
2. Conferir as três ações em imagem simples e imagem com link. Cancelar a prévia e verificar que nada mudou.
3. Baixar um ZIP de teste com duas plataformas. Conferir a escolha de entrada, plataforma, nome duplicado, permissão negada e reindexação.
4. Verificar as cópias com ROMs de teste, incluindo CRC errado e arquivos truncados. Confirmar que a ROM e os saves originais permanecem intactos.

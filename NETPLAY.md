# Partidas locais

Integração do [Cartridge](https://github.com/soujoaomoraes/Cartridge/tree/d8bdda74f710ae3a804c19c071fa869d86febc79/cartridge-libretrodroid), GPL-3.0. No menu de um jogo compatível, selecione jogar com amigos. Use a mesma versão, núcleo e ROM nos dispositivos. Crie a sala em um deles e entre pelo outro via descoberta ou endereço IP. Use apenas em uma rede local de confiança. O convidado não deve gravar por cima de seus saves.

Para compilar localmente, instale JDK 17, SDK Android e NDK. Execute bash cartridge-libretrodroid/compilar.sh antes do Gradle. O script compila o LibretroDroid fixado em ff29deb257cf835d20a44676f1c84c374778e855 com o patch LAN e publica a dependência no Maven local. O GitHub Actions automatiza esta etapa. Não há inicialização automática da sala via propriedades de depuração.

## Descoberta de porta do Jolven

O cliente consulta `GET https://jolven.redclaw.com.br/relay` sem redirecionamento. Responda com HTTP 200 e texto simples contendo somente `55436` (ou a porta TCP escolhida). O cliente conecta por TLS diretamente a jolven.redclaw.com.br nessa porta, usando o protocolo LR1. É necessário DNS direto ou proxy TCP com certificado válido. A URL HTTPS não transporta as partidas. Para outro servidor informe domínio:porta no app.

# Jolven • salas privadas

Use um servidor de confiança com Python 3.11+, DNS e certificado TLS válido para o domínio.

```sh
python3 server.py --bind 0.0.0.0 --cert /etc/jolven/fullchain.pem --key /etc/jolven/privkey.pem
```

Permita TCP 55436 no servidor. Restrinja os clientes por firewall se possível. Não é preciso abrir portas no celular. Em ambos os aparelhos, use a mesma ROM, núcleo e versão. No menu de pausa, escolha a partida pela internet e informe o mesmo domínio e porta. O anfitrião gera um código para o convidado. Envie-o por canal privado em até 180 segundos. O servidor vê o tráfego e o convidado recebe o estado do jogo. Não há criptografia ponta a ponta nem servidor público incluído.

Teste local em diretório separado, sem usar a chave de produção

```sh
openssl req -x509 -newkey rsa:2048 -nodes -keyout test.key -out test.pem -days 1 -subj /CN=localhost -addext subjectAltName=DNS:localhost,IP:127.0.0.1
python3 -m unittest test_server
```

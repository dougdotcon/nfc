# Montagem v0.1

- ESP32 DevKit clássico (ESP32-WROOM-32), módulo PN532 com seleção SPI, etiqueta NTAG213 descartável própria, jumpers e cabo USB. Não compre antes de conferir pinagem e tensão do módulo específico.
- O PN532 é legado; para produto novo avalie PN7160. Este protótipo não tem PCB, caixa, bateria ou certificação.

Desligue alimentação antes de conectar. Confira se o breakout aceita alimentação/lógica 3,3 V; não aplique 5 V aos GPIOs. Selecione SPI no módulo conforme manual do fabricante.

| ESP32 | PN532 (SPI) |
|---|---|
| 3V3 (se suportado) | VCC |
| GND | GND |
| GPIO18 | SCK |
| GPIO19 | MISO |
| GPIO23 | MOSI |
| GPIO5 | SS/CS |

Use uma etiqueta NTAG213 descartável de sua propriedade, em ambiente de laboratório. A página de usuário 4 deve conter bytes ASCII DNB1 (44 4E 42 31), gravados com ferramenta de desenvolvimento NTAG em outro leitor NFC. Isso é um marcador de teste bruto, não NDEF. Não use etiquetas que tenham conteúdo a preservar. Não use cartões bancários, crachás ou bilhetes. A leitura só classifica o marcador e não transmite identificadores. Não é autenticação.

Instale PlatformIO, execute pio run e pio run -t upload dentro de firmware/. Abra monitor serial em 115200. Aproxime a etiqueta de teste. O cliente mostra marker quando lida, idle quando não reconhecida, fault quando o controlador falha na inicialização. Teste com uma etiqueta própria sem o marcador como controle negativo. Nenhuma operação de escrita é exposta pelo firmware.

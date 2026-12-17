# Estudo de viabilidade — DNB v0.1

Data: 2026-12-16. Revisão narrativa de literatura e documentação pública, não revisão sistemática nem artigo revisado por pares. Não foram coletados dados experimentais. Questão: um telefone sem NFC pode consumir um evento de proximidade NFC por BLE? Sim em princípio, desde que exista uma interface RF NFC externa. A hipótese de pagamento com Bluetooth puro é rejeitada para terminais NFC convencionais.

## Física e camadas

NFC opera em 13,56 MHz e depende de acoplamento magnético em campo próximo. BLE opera na faixa de 2,4 GHz, usa outro PHY e outra pilha de protocolos. A razão de frequências é aproximadamente 177. Alterar bytes de um pacote BLE não altera a interface RF do rádio. O adaptador deve terminar o protocolo NFC localmente e expor eventos de aplicação via GATT. NDEF é um formato de dados, não uma camada física. Connection Handover usa NFC para negociar outro portador; não faz BLE emitir NFC.

## Literatura e estado da arte

- Gomez, Oller, Paradells (2012). Overview and Evaluation of Bluetooth Low Energy. Sensors 12, 11734–11753. https://doi.org/10.3390/s120911734 — dependência de parâmetros de conexão, energia e latência; números históricos não representam automaticamente ESP32 atual.
- Tosi et al. (2017). Performance Evaluation of Bluetooth Low Energy: A Systematic Review. Sensors 17, 2898. https://doi.org/10.3390/s17122898 — heterogeneidade dos experimentos e limites de desempenho; motiva testes com múltiplos intervalos e distâncias.
- The Survey on Near Field Communication (2015). https://pubmed.ncbi.nlm.nih.gov/26057043/ — perspectiva de hardware, padrões, aplicações e segurança.
- NFC Forum specifications: https://nfc-forum.org/build/specifications/ — papéis, protocolos e formatos; ISO/IEC 14443 e 18092 são referências relevantes.
- Android HCE: https://developer.android.com/develop/connectivity/nfc/hce — roteamento de emulação depende da infraestrutura NFC do aparelho. Um serviço GATT não se registra como controlador NFC do sistema.
- Android BLE permissions: https://developer.android.com/develop/connectivity/bluetooth/bt-permissions — permissões específicas de scan e conexão a partir do Android 12.
- NXP PN532: https://www.nxp.com/products/rfid-nfc/nfc-hf/nfc-readers/nfc-integrated-solution:PN5321A3HN — controlador legado, não recomendado para novos designs.
- NXP PN7160: https://www.nxp.com/products/PN7160 — candidato para geração seguinte; exige novo driver e avaliação RF.
- EMVCo Mobile: https://www.emvco.com/emv-technologies/mobile/ ; wearable approval: https://www.emvco.com/processes/wearable-level-1-approval-process/ ; tokenisation: https://www.emvco.com/emv-technologies/payment-tokenisation/ — requisitos de interoperabilidade e credenciais de pagamento provisionadas por parceiros autorizados.

## Projetos relacionados

| Projeto | Uso na análise | Limitação |
|---|---|---|
| https://github.com/whywilson/ESP32-PN532 | precedente BLE + PN532 | não demonstra carteira certificada |
| https://github.com/skjolber/external-nfc-api | abstração Android para leitores externos | API de aplicação não equivale à carteira do sistema |
| https://github.com/entur/android-nfc-lib | integração de leitores | não prova pagamento como consumidor |
| https://github.com/adafruit/Adafruit-PN532 | biblioteca SPI/I2C | biblioteca não é certificação EMV |

Não copiamos código desses projetos; o firmware utiliza a biblioteca Adafruit como dependência. A integração de um periférico de eventos NFC é conhecida; não alegamos novidade científica ou patenteabilidade.

## Hipóteses falsificáveis

H1: marcador público em etiqueta própria pode ser detectado e comunicado a telefone BLE sem NFC. H2: latência ponta a ponta depende da leitura RF, agendamento BLE e período de consulta do app. H3: proximidade NFC não implica autenticação da etiqueta nem confidencialidade BLE. H4: uma arquitetura autônoma de pagamento exigiria produto distinto, credenciais e aprovação do ecossistema; não se infere H4 de H1.

Modelo: T_total = T_poll_RF + T_read_RF + T_wait_app + T_GATT + T_render. Para polling com período P e chegada uniforme, E[T_wait_app] ≈ P/2; isto é uma aproximação teórica, não resultado medido. Para bateria, autonomia ideal (h) = capacidade (mAh)/corrente média (mA); medir corrente real e eficiência do regulador antes de estimar autonomia comercial.

## Decisões

PN532 + ESP32 clássico por simplicidade do laboratório; SPI para interface local; leitura de marcador de quatro bytes em etiqueta NTAG própria; status GATT somente leitura, sem comandos de RF remotos. Sem PAN, APDU, UID exportado, emulação ou provisionamento financeiro. Android nativo simples e cliente Python independente. Uma futura solução financeira precisa de avaliação formal com emissor, laboratório e parceiros, não de adaptação deste protocolo público.

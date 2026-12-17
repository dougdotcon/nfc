# Douvras NFC Bridge

![Stage](https://img.shields.io/badge/stage-laboratory%20prototype-orange) ![License](https://img.shields.io/badge/license-MIT-blue) ![Protocol](https://img.shields.io/badge/protocol-DNB%20v1-teal) ![CI](https://github.com/dougdotcon/nfc/actions/workflows/ci.yml/badge.svg)

Ponte experimental entre uma etiqueta NFC de laboratório e um smartphone sem NFC, via BLE. O firmware detecta exclusivamente um marcador público de demonstração DNB1 e comunica um estado compacto ao aplicativo. Não é carteira digital, leitor bancário, emulador de cartão nem adaptador transparente do sistema Android.

```mermaid
flowchart LR
  T[Etiqueta de teste] -->|13.56 MHz| N[PN532]
  N -->|SPI| E[ESP32]
  E -->|BLE GATT: estado público| A[Android / Python]
```

## Comece aqui
1. Sem hardware: `python -m unittest discover -s tests -v` e `python -m client.demo` (Python 3.10+).
2. Hardware: [montagem e firmware](docs/HARDWARE.md). Compile com `cd firmware && pio run`; carregue com `pio run -t upload`.
3. Cliente PC: `python -m pip install -r requirements.txt` e `python -m client.ble_client`.
4. Android: abra android/ no Android Studio, sincronize Gradle e compile app. Android 12+ com BLE, sem exigir NFC. APK não incluído.

## Documentação
- [Estudo técnico e referências](docs/RESEARCH.md)
- [Hardware e procedimento](docs/HARDWARE.md)
- [Protocolo](docs/PROTOCOL.md)
- [Plano experimental e critérios](docs/EXPERIMENTS.md)
- [Segurança e evolução comercial](docs/SECURITY.md)
- [Resultados dos testes](docs/TEST_RESULTS.txt)

## Estado da entrega
Simulador e testes Python executáveis. Firmware e Android são código inicial, não validados por compilação neste ambiente nem em hardware real. Nenhuma medição de RF, bateria ou pagamento foi realizada. BLE transporta somente status público; não há integração com Android NFC/HCE ou Google Wallet. O marcador não autentica uma etiqueta e não deve controlar acesso, dinheiro ou ativos.

Android: JDK 17, Android SDK 35 e Gradle 8.9 (ou gere um wrapper compatível localmente). O cliente Android consulta sob demanda; o cliente Python usa polling. O aplicativo não exige permissão NFC. A CI cobre apenas protocolo Python.

## Licença
MIT. Dependências de terceiros mantêm suas próprias licenças. Projeto de laboratório, sem garantia.

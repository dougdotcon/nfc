# DNB/1 — status GATT

Service UUID `7565a000-90a8-4d53-9730-6b28d7f01001`; characteristic read-only `7565a001-90a8-4d53-9730-6b28d7f01001`. Nome anunciado DouvrasBridge. O cliente deve selecionar um periférico de laboratório conhecido; nome e UUID não autenticam o dispositivo.

Payload exatamente 8 bytes: byte 0 versão (1), byte 1 estado (0 idle, 1 marker, 2 fault), bytes 2–5 contador uint32 little endian, bytes 6–7 reservados zero. Contador incrementa em transição de estado e reinicia a cada reboot. Não é contador de transações. Consultas são snapshots e podem perder transições rápidas. O pacote cabe no MTU padrão. Nenhuma escrita, comandos arbitrários ou dados de cartão. Não há pareamento obrigatório neste POC, porque o status é público, mas não deve ser usado como sinal confiável de identidade ou autorização.

# Protocolo experimental pré-definido

Nenhum resultado físico coletado. Controle positivo: etiqueta DNB1 própria; negativo: etiqueta própria sem marcador e ausência de etiqueta. Testar 100 apresentações de cada classe, em ordem aleatória; registrar condição, hora monotônica e estado observado. H1: meta de sensibilidade e especificidade >= 95% em posição nominal e distância de 0–10 mm; reportar proporções com IC Wilson 95%. Repetir em 10, 20, 30 mm e diferentes orientações (sem extrapolar a outros módulos).

Latência: medir tempo entre apresentação registrada por vídeo sincronizado ou acionamento de gabarito e estado renderizado, com consultas em 250, 500, 1000 ms, 100 repetições por configuração, p50/p95/p99 e falhas. Meta exploratória p95 < 1 s com polling 250 ms; não é garantia de pagamento. Variar BLE 0,5/2/5 m; registrar aparelho/OS/versão firmware, obstruções e interferência. Medir energia com medidor USB ou instrumentação de corrente em idle/leitura/conexão. Testar reconexão após desligamento, perda de BLE, resposta malformada e reinício.

CSV sugerido: run_id,condition,distance_mm,angle_deg,ble_distance_m,poll_ms,expected_state,observed_state,latency_ms,outcome. Não registrar UID ou conteúdo de cartão. Publicar dados brutos anonimizados e scripts de análise depois da coleta.

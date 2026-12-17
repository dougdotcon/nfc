# Segurança e roadmap

MVP de bancada: estado público; sem controle de acesso, autenticação de usuário, segredos ou transações. UUID/nome BLE e marcador não provam identidade. Periféricos impostores podem anunciar o mesmo serviço; observadores podem ler o estado; desconexões e snapshots podem perder eventos. Não use para dinheiro, fechaduras ou identidade. Para um produto geral: avaliar BLE Secure Connections, consentimento explícito, identidade vinculada ao dispositivo, atualização assinada, proteção de chaves e testes independentes. Nenhum desses controles é implementado aqui.

## Roadmap
- v0.1: simulador e protocolo; montagem e teste físico pendentes.
- v0.2: confiabilidade e energia; BLE autenticado; migração de controlador avaliada.
- v0.3: PCB, proteção elétrica, ergonomia, conformidade RF e homologação aplicável (no Brasil, verificar Anatel).
- Linha de pagamento separada: avaliar parceria com emissor/token service provider e fornecedor de wearable com credenciais oficiais; plano de avaliação EMVCo e bandeiras conforme modelo. Não transportar credenciais, não redirecionar APDUs bancários, não simular carteira real. Um wearable autorizado pode ter a própria interface NFC e usar BLE para funções auxiliares. Nenhum pagamento foi demonstrado nem está habilitado neste repositório.

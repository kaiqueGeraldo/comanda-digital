# CD-010 — Homologação local do v1

**No-Go para piloto.** Execução local em 30/12/2026, base Git 0ad5733 com alterações locais. Intel Core i7-13620H, Windows, PowerShell 7.7, Java 21, Node 24.18, Docker Desktop 29.6.2, PostgreSQL 17 Alpine com pg_dump 17.11, Chromium Playwright. Dados sintéticos, UUIDs aleatórios, duas lojas alpha e beta, fuso America/Manaus, relógio PostgreSQL e tempos monotônicos. Os ensaios compartilharam recursos físicos com outras suítes. Não extrapolar as latências para a loja.

## Fichas de defeito

| Ficha | Reprodução e esperado | Observado na base | Causa e correção | Repetição e risco |
|---|---|---|---|---|
| CD10-D1 | scripts/probe.mjs inicia PORT 8282 e espera a sonda saudável | HTTP 200 na porta publicada, Docker ainda em starting | O bash sondava sempre 8180. Ler PORT com fallback 8180 no Dockerfile | healthy em 8282. A plataforma ainda precisa rotear a porta correta |
| CD10-D2 | Abrir stream por ticket, ler heartbeat e executar docker stop --time 45. Saída antes de 30 s | 33.153 ms | A remoção em PreDestroy vem depois da espera por requisições async. Drenar em ContextClosedEvent e impedir ativação de reserva durante a drenagem | 1.989 ms na primeira repetição e 1.624 ms na seguinte. O aviso em trânsito pode se perder. Reconciliar por REST |
| CD10-D3 | Pausar o contêiner do PG17. Exigir 503 antes do timeout de 4 s e leitura autenticada após retorno | 5.593 ms incluindo unpause. A primeira repetição mediu 4.058 ms também incluindo unpause. Esses números são limites superiores, sem atribuir o total à API | A aquisição limitada não limitava select 1 em conexão emprestada. Usar isValid(1) e validation-timeout de 1 s no pool. Cronometrar somente até a resposta HTTP | 503 em 3.094 ms e leitura autenticada após retorno. Validar descarte de conexões em rede lenta no plano real |

A primeira execução do laboratório falhou por APP_ORIGIN ausente no orquestrador. O ensaio passou a usar a origem local do Compose. A remoção das duas variáveis do processo npm exigiu trocar compose exec/restart por docker exec/restart nos IDs do projeto efêmero. Os segredos voltam ao processo pai para o teardown.

## Execuções locais

- Maven Wrapper clean verify terminou com 171 testes, zero falhas e um opt-in de volume. A rodada adicional de HomologationTest e EventRegistryTest após ampliar as disputas e cotas passou em 11/11. O ReportingLoadTest separado com reports.load=true passou em 853,3 s.
- O ranking anual com size=100 mediu 32.897 ms na página inicial (3 consultas) e 14.139 ms no OFFSET 50.000 (2 consultas). Inclui EXPLAIN ANALYZE e execução da rota MockMvc sob contenção. Não equivale à latência de uma requisição isolada. Os tetos de SELECTs passaram. A série fria e dez aquecidas e o orçamento HTTP em staging continuam pendentes.
- Frontend com lint, tipos e build aprovados. Vitest passou em 124/124, incluindo dois ciclos de contingência a cada 5 s e parada após desmontagem.
- A regressão Playwright inicialmente excedeu 90 s esperando SSE após reinício sob carga. Separada a espera do HTTP 200 (até 180 s) da reconexão. A repetição passou em 9,0 min incluindo setup, teclado e impressão simulada. O teste integrado inicial chegou aos sinais e falhou esperando o outro dispositivo reconectar em 15 s, abaixo do recuo máximo do cliente. A repetição com até 45 s por estação passou em 7,1 min, TERM 3.610 ms e KILL 983 ms.

### Concorrência e caixa

| Prova | Resultado observado |
|---|---|
| Três rodadas simultâneas | Por loja e rodada, 12 comandas, 24 avanços, 12 pagamentos e seis resumos. Sobreposição comum de 1.885, 1.283 e 1.218 ms. Saldo por rodada de R$ 72,00 por loja. Delta de deadlocks zero |
| Abertura e duas transferências | Ordem direta e inversa observadas via pg_blocking_pids. Barreiras de 416 e 401 ms, uma ocupação e conservação da origem perdedora |
| Fechamento e pagamento | Barreiras de 1.814 e 348 ms. SHIFT_CLOSED ou RECONCILIATION_CHANGED conforme o vencedor. Quatro linhas para o único turno fechado |
| Produção e ajustes | AdjustmentTest cobre solicitação versus avanço, entrega, decisão e pagamento. RegisterTest cobre movimento versus fechamento, configurações e lote. A cobertura existente de cada ordem deve ser distinguida da prova específica de progresso bilateral |
| Progresso bilateral | Raiz retida em A e depois em B. Outra raiz na mesma loja aceita envio e a outra loja conclui envio, preparo e pagamento antes da soltura |
| Espera superior a 7 s | 503, sem lote ou chave persistidos. Repetição autorizada e replay geraram um lote |
| Cotas | Limites reduzidos e padrão de tickets 8/256/4096 e streams 6/64/256, rejeição 429 em +1, recuperação por revogação e testes de expiração. Fila, bytes e writers ainda não medidos em saturação conjunta |

O corte dedicado usa o banco como barreira. scripts/cut.mjs passou nas duas lojas às 14:27 em Manaus, com 29/12/2026, 30/12/2026 e WEEK nos cinco relatórios. A suíte determinística cobre dezembro/janeiro. O diário do cenário completo espera R$ 67,00 e R$ 85,80 de vendas, R$ 97,00 e R$ 55,80 aplicados, produtos líquidos de R$ 145,00 e diferença em dinheiro de −R$ 0,80. O depósito de R$ 20,00 e a retirada de R$ 15,00 pertencem a dias distintos no ensaio de corte.

### Perda de resposta

Cada célula corresponde ao POST real via BFF. O teste segura a resposta em memória, verifica a reserva por conexão independente e interrompe a entrega. A barreira de rollback usa SHARE em audit_event somente no volume descartável. A repetição usa o mesmo corpo, alvo e chave.

| Operação | Imediata | Recarga | Rollback |
|---|---|---|---|
| SEND_BATCH | OK | OK | OK |
| TRANSFER_TABLE | OK | OK | OK |
| REQUEST_CANCELLATION | OK | OK | OK |
| DECIDE_CANCELLATION | OK | OK | OK |
| CONFIRM_PAYMENT | OK | OK | OK |
| OPEN_SHIFT | OK | OK | OK |
| REGISTER_MOVEMENT DEPOSIT | OK | OK | OK |
| REGISTER_MOVEMENT WITHDRAWAL | OK | OK | OK |
| CLOSE_SHIFT | OK | OK | OK |

A primeira matriz usou fetch na aba. Na versão final, a fixture prepara uma intenção pendente válida no sessionStorage da estação. Os dois envios seguintes usam o botão Verificar da aplicação com a mesma chave. A criação inicial dessa intenção pelos formulários só tem prova parcial na regressão. A repetição passou em 4,9 min com TERM em 4.912 ms e KILL em 636 ms. O teste de rede corta apenas SSE, passa por offline e suprime heartbeats e mudanças no EventSource após o primeiro heartbeat. Essa última prova simula silêncio no consumidor JS. Não mede buffering de um proxy real. O rascunho fica na mesma aba durante os sinais.

### Interrupção do processo e do banco

Em scripts/interruption.mjs a primeira tentativa expirou ao consultar o endereço anterior ao reinício. O Docker publicava a porta do contêiner em uma porta livre no host. A API estava saudável no Docker. O teste passou a resolver o endereço a cada partida. Com dois streams abertos, o SIGKILL após commit voltou a 200 em 15.494 ms. Com a escrita de auditoria bloqueada e pg_blocking_pids observado, voltou em 14.289 ms. O pagamento anterior permaneceu único. Não houve reserva nem comanda parcial do novo pedido e o replay autorizado manteve um efeito. A parada do banco resultou em 503 e a primeira prontidão após docker start levou 181 ms. As duas lojas concluíram o turno. Esses tempos começam após o comando de partida. O teste com escrita bloqueada é separado da prova de rascunho em navegador.

Antes do empacotamento, a consulta Docker retornou zero contêiner, rede e volume com os prefixos dos projetos descartáveis. git diff --name-only não listou migrations. O diretório contém somente V1–V8. O inventário da CI usa SHA-256 dos blobs Git da base. Na cópia Windows, V2 e V6 têm finais de linha mistos e foram mantidos sem edição.

## Recuperação

Primeira rodada completa em UTC. RPO é o intervalo entre o início da captura e o incidente. RTO inclui provisionamento, recusa de um byte adulterado, restore, comparação, API, autenticação e continuação até fechamento. O tempo de captura inclui a referência consistente e pg_dump. Uma amostra por modo não permite estimar p95.

| Modo | T0 / T1 / T2 (UTC) | Bytes | Captura | RPO | RTO | Perda |
|---|---|---:|---:|---:|---:|---|
| Operação | 18:10:18.084 / 18:10:41.639 / 18:11:40.589 | 152455 | 23,541 s | 23,557 s | 58,951 s | Um suprimento de R$ 1,00 |
| Parada | 18:15:26.247 / 18:15:52.177 / 18:18:45.088 | 152610 | 25,906 s | 25,930 s | 172,914 s | Nenhuma escrita |

As duas primeiras tentativas divergiram na comparação do catálogo. A reprodução sem dados isolou o CHECK ck_option_kind. O PG17 redistribui casts sobre literais de arrays na restauração. Reinterpretar os CHECKs em tabelas temporárias nas duas pontas eliminou a diferença de representação nas 512 linhas do controle vazio. Os nomes, flags e definições dos dois CHECKs de pagamento também são verificados diretamente.

Flyway progressivo 4 → 7 → 8. Pagamentos e terminais legados preservados. Conferência das quatro constraints NOT VALID, controles negativos por SQLSTATE, constraint e função, rollback das sondas, restauração em instância template0, API sem ADMIN, novo segredo, recusa dos tokens anteriores de ADMIN e seis contas por loja, novo login, replay do PIX de R$ 30,00 sem nova reserva, auditoria ou parcela. Conferência de cinco relatórios pela API. O manifesto precisa de custódia independente. Os modos nativo e gerenciado e o transporte cifrado de produção precisam de validação no ambiente contratado.

### Repetição com comparação em fluxo

A versão final ordena por chave primária, verifica contagens por tenant, colunas, CHECKs reinterpretados, índices, funções, triggers, proprietários de tabelas e sequências e calcula SHA-256 incremental. Os controles SQL são revertidos e a comparação é refeita. As perdas são calculadas pela diferença da quantidade e do valor de movimentos. Depois da decisão pendente, a comanda sem consumo é encerrada explicitamente.

| Modo | T0 / T1 / T2 (UTC) | Bytes | Captura | RPO | RTO | Perda |
|---|---|---:|---:|---:|---:|---|
| Operação | 18:25:32.421 / 18:25:51.016 / 18:27:42.929 | 152462 | 18,203 s | 18,595 s | 111,914 s | 1 movimento de R$ 1,00 |
| Parada | 18:30:48.227 / 18:31:01.519 / 18:32:19.433 | 152429 | 13,016 s | 13,293 s | 77,914 s | Zero |

O relógio T0 é coletado antes de enviar o comando de exportação, portanto inclui o trânsito até o servidor. A parada planejada tem RPO temporal positivo e perda efetiva zero. O primeiro pagamento das duas lojas já estava recuperável. A coleta local inclui a cópia em disco, sem simular obtenção remota.

## Sigilo e decisão

A última repetição de probe.mjs confirmou UID 10001, sonda saudável, pausa com 503 em 3.109 ms, TERM em 2.960 ms e zero marcador proibido no stdout da API. O teste Spring não detectou os marcadores de observação, sessão e segredo no cenário de timeout e repetição. A prova não cobre todos os coletores externos. Nenhum dump, HAR, token ou log bruto acompanha a revisão.

| Responsável | Evidência ainda necessária para Go |
|---|---|
| Engenharia | Candidato imutável em CI, teste de borda e TLS, visibilidade e expurgo em todos os logs, SSE por mais de 30 min, cliente lento sob pressão, conexões e memória, drenagem com escrita em voo no SIGTERM, prazos do BFF, carga anual no plano alvo e medição sem instrumentação |
| Operadores e gestor | Android, iOS, tablet, ruído, Wi-Fi/4G, acessibilidade, bobina real 80 mm e A4, conferência do caixa, aprovação dos limites de perda e tempo de retorno |
| Engenharia e gestor | Definir custodiante, retenção, cópia externa, periodicidade, RPO/RTO toleráveis e assinar o checklist do §7. Sem valores presumidos |

O relatório não autoriza produção ou piloto.

# CD-010 · Backup privado no Railway e recuperação pelo R2

**Opção 1 · 01/01/2027 · Implementação local, sem provisionamento.** O [serviço e o procedimento de recuperação](../../ops/backup/README.md) usam uma cópia completa por hora, todos os dias, inclusive sem atividade. O cron não consulta LSN nem executa compare.sql. Bloquear o piloto até restaurar uma cópia real de staging obtida do R2 e demonstrar que os limites aceitos pela operação são atendidos.

## Diagnóstico anterior ao serviço · 31/12/2026

| Pergunta | Resultado e evidência |
|---|---|
| O Actions toca no banco de uma loja? | No [workflow do candidato](../../.github/workflows/ci.yml) há apenas push e pull request. O job dr-backup-restore executa [testar-dr.ps1](../../scripts/testar-dr.ps1). [lab.mjs](../../scripts/lab.mjs) gera projeto e credenciais efêmeras. [dr.mjs](../../scripts/dr.mjs) aponta para db na rede Compose, usa outra instância PG17, copia localmente, adultera um byte, restaura, compara e remove o diretório temporário. [Compose](../../docker-compose.yml) publica a API em loopback. Não publica a porta do PG. |
| O que fica depois? | Resultados de teste. [backup-banco.ps1](../../scripts/backup-banco.ps1) produz database.dump custom e manifest.json com SHA-256 em diretório informado. [restaurar-banco.ps1](../../scripts/restaurar-banco.ps1) confere identidade declarada, integridade e destino vazio e usa transação única. Fora da prova, cabe ao operador proteger e transferir os arquivos. Não há cron, envio R2, criptografia de arquivo nem alerta externo nesses scripts. |
| O que existe nos provedores? | Nas duas conexões Railway consultadas, a mesma lista de cinco projetos, sem Comanda identificado. Na equipe Vercel conectada, sete projetos, sem Comanda identificado. Não há confirmação de serviço, volume, backup nativo ou bucket do Comanda. Não foram auditadas contas não conectadas, conteúdo do R2 ou entregas de alertas. |
| Como funciona no English Teacher Hub? | [README, seção Backup diário](https://github.com/kaiqueGeraldo/english-teacher-hub/blob/4295fa2fe8da4066ee287e26c9712db27803861c/README.md#backup-diário-e-restauração) e [implementação](https://github.com/kaiqueGeraldo/english-teacher-hub/blob/4295fa2fe8da4066ee287e26c9712db27803861c/ops/backup/backup.py). O inventário mostra postgres-backup-r2, Postgres e teacher-hub-api. A consulta de proxies TCP do Postgres retornou zero. A captura recebida mostra cron às 06h UTC e última execução bem-sucedida. |
| O que esse sucesso prova? | Conforme o código de referência, o cron limita o host à rede interna, usa PG17, GnuPG AES-256, upload HTTPS, download, comparação de hashes, decifragem e leitura por pg_restore com saída para /dev/null. O README prevê Healthchecks.io, falha e ausência com tolerância de 30 min. Ler o arquivo não comprova que uma instância restaurada aceita login e pagamentos. Não houve restauração do Teacher Hub nesta análise. |

## Estratégia aprovada · Railway + Cloudflare R2

**Manter o Actions somente com dados sintéticos.** O runner hospedado comum não tem rota direta para o DNS privado do Railway. Abrir um proxy TCP para viabilizar o dump seria desnecessário. Um runner privado ou túnel também exigiria gestão de acesso e segredos. A opção mais simples aqui é executar a tarefa curta dentro do mesmo projeto e ambiente do banco.

```text
GitHub Actions → Compose / Testcontainers descartáveis → descarte
Railway, ambiente da loja
  API única ──────┐
  cron dedicado ──┴── PostgreSQL 17 privado + volume
       │
       ├── HTTPS → R2 privado externo, cópia cifrada e manifesto protegido
       └── sinal sem dados → monitor independente de falha e ausência
R2 → executor de recuperação autorizado → PG17 isolado → API de prova
```

O cron é um consumidor de backup, sem endpoint público e sem função de atender pedidos. Não é uma segunda réplica da API. [Rede privada do Railway](https://docs.railway.com/networking/private-networking) e [cron](https://docs.railway.com/cron-jobs). Uma execução que não encerra pode fazer o próximo disparo ser ignorado. O agendamento é UTC e pode sofrer atraso.

**Backup dentro do Railway tem dois sentidos.** No Teacher Hub está confirmado o serviço que executa o dump. A existência do serviço não comprova snapshots do volume. Proponho habilitar e testar também [backups nativos do volume](https://docs.railway.com/volumes/backups) se disponíveis no plano, restaurando em um serviço novo. São úteis para retorno rápido, mas a restauração fica vinculada ao mesmo projeto e ambiente. Manter a cópia externa em outra conta de custódia. Registrar o custo e a decisão sobre a camada nativa.

## Preparação B01 e execução B02–B08 após autorização

Preencher B01 em P02, sem criar recursos. Executar B02–B08 somente em staging sintético após P03. B01 a B08 vinculam-se à [folha de execução](CD-010-evidencias.csv). Engenharia é responsável técnica. Gestor aprova risco financeiro e janela de indisponibilidade. Registrar o que for aceito antes de aplicar em produção.

- [ ] **B01 · Dimensionar.** Gestor informa perda tolerável em minutos, quantidade e valor máximo de pagamentos sem registro, RTO até operação verificada, retenção, responsável pelo plantão, orçamento e cofre alternativo. Registrar a previsão inicial. Medir consumo e validar a previsão em C01–C03 após autorização. Evidência — decisão datada e tabela de limites. Sem acordo, No-Go.
- [ ] **B02 · Isolar.** Engenharia prepara um serviço cron por ambiente, sem domínio ou proxy, reinício NEVER, processo finito, usuário sem root, PG17 e espaço efêmero privado. Usar DNS interno específico e confirmar identidade do servidor e banco antes do dump. Papel mínimo capaz de ler todas as tabelas de todos os tenants e sequências. Sem JWT ou ADMIN. Evidência — topologia sem valores, versão e prova de que conexão pública ou certificado incorreto é recusado.
- [ ] **B03 · Adaptar o cliente.** Reaproveitar o contrato do Comanda em imagem com PowerShell 7 e clientes 17 nativos, sem Docker aninhado. Fornecer PGPASSFILE temporário 0600, apagar em finally. [postgres.ps1](../../scripts/postgres.ps1) limpa PG* no processo filho. Configurar explicitamente CA, verificação do host e timeout no cliente antes de aprovar a imagem. O Teacher Hub usa require. Para o Comanda preferir [verify-full](https://www.postgresql.org/docs/17/libpq-ssl.html) com nome coberto e CA confiável. Validar também JDBC. Se o certificado não servir, corrigir a cadeia ou a infraestrutura antes de liberar. Evidência — testes de conexão válida e recusada, sem URI ou senha.
- [ ] **B04 · Custodiar.** Criar bucket R2 privado exclusivo por ambiente, sem acesso público, credencial restrita ao bucket e identidade separada para recuperação. Cifrar antes do upload, inclusive manifesto. Proteger a autenticidade do manifesto por assinatura ou registro imutável sob controle independente. Guardar a chave de recuperação e versões anteriores fora do Railway e do R2. Testar recuperação por segundo custodiante. Evidência — matriz de acesso, acesso anônimo negado, recuperação com chave correta e recusa com chave errada.
- [ ] **B05 · Produzir e recuperar.** Abrir transação de leitura REPEATABLE READ, exportar snapshot, registrar T0 e manter aberta só durante a captura consistente. Gerar dump completo e manifesto, verificar inventário e SHA-256, fechar transação. Enviar apenas material cifrado com chave de objeto única por ambiente, data UTC e execução. Baixar, conferir integridade, decifrar em área isolada, validar manifesto e percorrer o arquivo. Só então emitir sucesso. Recusar byte alterado e par dump/manifesto trocado. Evidência — ID opaco, horários, bytes, duração, etapa, resultado e limpeza.
- [ ] **B06 · Reter e alertar.** Configurar [Bucket Lock](https://developers.cloudflare.com/r2/buckets/bucket-locks/) e [expiração](https://developers.cloudflare.com/r2/buckets/object-lifecycles/) coerentes com B01. Testar em prefixo sintético bloqueio de exclusão e ciclo de expiração. Definir prazo menor que o intervalo, garantir encerramento e alertar fora do Railway em falha, atraso, execução ausente e cópia validada envelhecida. Simular erro de upload e ausência de sinal. Confirmar recebimento pelo plantão, escalonamento e recuperação. URL de monitor é segredo. Evidência — duas execuções agendadas válidas, falha, falta e recuperação com horários, sem payload.
- [ ] **B07 · Restaurar de verdade.** Obter do R2 a última cópia válida sem depender do disco de origem. Usar PG17 novo a partir de template0, compatibilidade de locale, extensões e papéis, sem tráfego. Executar restore com parada no primeiro erro. Usar -Managed só com revisão de concessões e ownership. Comparar com referência sintética da mesma visão, histórico Flyway V1–V8, quatro CHECKs NOT VALID, funções, FKs, triggers, contagens e centavos. Subir uma API isolada sem ADMIN, novo JWT_SECRET, negar tokens antigos, autenticar de novo, repetir PIX pré-captura sem duplicar, fechar e conferir cinco relatórios. Testar no banco recuperado a leitura e escrita via BFF isolado. Evidência — relatório sanitizado nos dois modos abaixo. Nunca executar os controles destrutivos em banco de loja.
- [ ] **B08 · Operar e retornar.** Executar restauração nativa em serviço novo se a camada foi adotada. Definir qual caminho usar por incidente, testar indisponibilidade do ambiente de origem com acesso independente ao R2 e ao cofre. Cronometrar a recuperação pelo substituto do plantonista. Registrar periodicidade de novas provas e repetir após mudança de versão, permissões ou chaves. Evidência — procedimento assinado, contato, custo medido e decisão da camada nativa.

## Como decidir a frequência

### Folha de decisão B01

| Campo | Valor a preencher antes da prova |
|---|---|
| Loja, fuso, horário de pico e aprovador | ___ |
| Perda máxima desde o último ponto recuperável | ___ min · ___ pagamentos · R$ ___ |
| RTO máximo e parada planejada máxima | ___ min · ___ min |
| Intervalo, horário UTC e tolerância do alerta | 60 min · 0 * * * * · ___ |
| Retenção total e período protegido contra exclusão | ___ dias · ___ dias |
| Custodiante da chave, substituto, plantão e escalonamento | ___ |
| Teto da rodada e limite mensal do backup (USD), bruto ou líquido | ___ · ___ · ___ |
| Periodicidade do teste e próxima data | ___ |
| Backup nativo do volume e motivo da decisão | ___ |

Registrar por modo em B07 os valores medidos ao lado dos limites. Uma execução que ultrapasse qualquer limite exige revisão e nova prova. Não preencher campos desconhecidos com zero.

O horário do Teacher Hub equivale a um intervalo nominal de 24 h. Se o último dump válido for de ontem, pagamentos de todo o turno seguinte podem faltar. **Não assumir que uma cópia diária atende ao caixa.** Considerar intervalo, duração até validação e atraso do agendador. Exemplo para discussão, sem SLA definido — intervalo de 15 min mais 4 min até validação e 2 min de atraso já pode expor 21 min. Uma execução perdida amplia a janela. Monitorar a idade de T0 da última cópia recuperável, inclusive durante o expediente. Com risco incompatível com dumps, avaliar recuperação pontual com WAL ou serviço gerenciado e repetir a prova antes do piloto.

O dump completo cresce com o volume de dados. Cada ciclo lê a base e transfere o artefato para envio e conferência. Medir impacto em I/O, pool, espaço e duração da visão MVCC durante o pico. Não manter a transação aberta durante upload. Se não couber na janela, rever a estratégia em vez de sobrepor execuções.

## Medição em staging

Usar C01–C03 do [roteiro](CD-010-plano-staging-loja.md) e anexar à [folha](CD-010-evidencias.csv) uma cópia preenchida desta tabela por tentativa. Registrar fonte e janela de cada métrica. Guardar apenas valores agregados e IDs opacos.

| Medida | Referência sem cron | Ciclo com cron |
|---|---|---|
| ID, cenário, UTC início/fim, tamanho da base em bytes | ___ | ___ |
| Horário previsto, T0, fim da captura, fim da validação, resultado | — | ___ |
| Bytes do dump, do pacote cifrado e de saída faturável Railway | — | ___ |
| Cron em vCPU-min, GB-min de RAM e pico de disco temporário | — | ___ |
| Banco em vCPU-min, GB-min, I/O, locks e saída faturável | ___ | ___ |
| Pagamento p95 em ms, erros, limites S10/S11 respeitados | ___ | ___ |
| R2 em bytes armazenados, operações A/B, leituras de validação | ___ | ___ |
| USD da janela, custos ainda estimados e motivo | ___ | ___ |

Se o painel só mostrar valores agregados, isolar a janela e conciliar o lote após atualização da cobrança. Marcar rateios como estimativas. Não preencher lacunas com zero. Comparar janelas equivalentes e evitar contar duas vezes o tráfego já incluído no painel.

### Cálculo C03 em USD

1. Separar o gasto efetivo do ensaio, inclusive restaurações e falhas induzidas, do custo recorrente. Consultar [tarifas Railway](https://docs.railway.com/pricing/plans) e [R2 Standard](https://developers.cloudflare.com/r2/pricing/) na data da rodada. Anotar unidades e conversões.
2. Contar execuções mensais por cenário e pela base inteira. Em 30 dias, prever 720 disparos horários, inclusive na madrugada e em repouso. Somar tentativas e cópias extraordinárias separadamente. Não há disparo automático por fechamento. Confirmar em B07 o risco financeiro e o RPO com atraso, falha e duração da validação. Se o limite for ultrapassado, manter No-Go e reavaliar a frequência.
3. Railway por ciclo = vCPU-min × tarifa de CPU + GB-min × tarifa de RAM + GB de saída × tarifa de rede + consumo incremental do banco frente ao controle. Multiplicar pelo número de ciclos de cada tipo e somar os subtotais. Destacar snapshots opcionais, monitoramento e provas periódicas separadamente.
4. R2 mensal = GB-mês médios retidos × tarifa de armazenamento + operações A e B nas unidades tarifadas. Considerar manifesto, sobreposição das retenções, tempo até expiração e releituras. Distinguir bytes guardados de bytes transferidos no mês.
5. Apresentar o bruto sem descontos e o incremento por provedor pela diferença entre fatura projetada com e sem backup, respeitando os créditos do workspace e franquias compartilhadas da conta. Simular também o mês sem saldo disponível. Registrar em C03 o total da rodada, os dois totais mensais, o limite de B01, a margem e o aceite datado. Reavaliar quando o volume ou o calendário mudar.

## Registro obrigatório de recuperação

| Modo | Preparação | Prova exigida |
|---|---|---|
| Incidente | Confirmar uma intenção antes de T0 e outra depois. Simular indisponibilidade em T1 com cópia externa íntegra já acessível. | Recuperar até T2. Demonstrar a primeira inteira e a posterior ausente, incluindo auditoria e reserva. Identificar quantidade e valor perdidos por loja e conciliar com comprovantes. |
| Parada planejada | Suspender escritas, confirmar fim de transações e capturar T0. Registrar também o início da parada. | Recuperar sem perder nenhuma escrita confirmada. Medir indisponibilidade desde o bloqueio até T2 além do RTO. |

RPO observado = T1 − T0 da última cópia íntegra disponível. RTO observado = T2 − T1 até autenticação, leitura, escrita, reconciliação e autorização de retorno. Usar UTC e cronômetro monotônico. Não usar o fim do upload como T0. Em produção, uma cópia retroativa exige manter tráfego fechado, preservar a base afetada, reconciliar confirmações e revogações, rotacionar JWT_SECRET e exigir login novo. Nunca repetir cobrança pela simples ausência da chave no banco recuperado.

# Revisão externa da implementação CD-005 · backend v2

Atue como revisor técnico independente e responda em pt-BR. Reavalie em especial as ressalvas da primeira revisão. No backend, verifique falhas antes e depois de comprometer a resposta, uso de Clock, CORS e as duas ordens de admissão e revogação. No frontend, verifique os GET em T=0 e T=5 s, o estado ao voltar à aba, a região acessível, o som recusado e a troca de URL sem expor tickets. Compare a implementação entregue em 29/12/2026 com os doze critérios do CD-005, o contrato do CD-004 e os sete ajustes incorporados. Este é o volume de backend. Consulte o volume complementar para conferir a outra ponta do contrato.

Verifique autenticação, CORS, expiração, atomicidade das reservas, interleavings com revogação, ASYNC e ERROR, escrita não bloqueante, isolamento entre unidades, eventos após commit, custo das consultas e vazamentos nos logs. Revise filas e tarefas após desconexão, inclusive sob pressão TCP.

Decisões fechadas incluem uma réplica online, PostgreSQL como fonte de verdade, sem migrations novas, sem outbox, sem histórico SSE e sem Kafka. O navegador obtém o ticket pelo BFF e assina diretamente no Spring. Um sinal invalida leituras e nunca confirma comandos. Preserve os limites dos próximos slices.

Questões em aberto incluem o custo da reconciliação de ativos, memória e limites no Railway, buffering, idle timeout, proteção dos logs de borda e recuperação em rede móvel. Distinga evidência local de homologação de produção. Procure também casos de teste que passariam com a implementação incorreta.

Entregue achados em ordem de gravidade com arquivo, símbolo ou trecho, evidência reproduzível, impacto, recomendação e teste de regressão. Dê um parecer por critério aplicável e conclua com aprovação, aprovação com ressalvas ou reprovação. Indique explicitamente lacunas de prova e bloqueadores de piloto.

---

## AGENTS.md

~~~~~~md
# Comanda Digital

Sistema web para atendimento em restaurantes. Cada unidade é um tenant. Para decisões vigentes, consulte [arquitetura](docs/ARCHITECTURE.md), [domínio](docs/DOMAIN_AND_RULES.md) e [roadmap](docs/SLICES.md).

## Revisão externa

- Em cada entrega para revisão de arquitetura, especificação, implementação ou análise técnica, gerar um Markdown consolidado em `docs/reviews/` e fornecer o link direto no chat. Usar nome descritivo com o slice ou tema e distinguir novas versões.
- Abrir o arquivo com um prompt em pt-BR pronto para a outra IA. Indicar objetivo, escopo, decisões fechadas, questões em aberto e formato da resposta. Solicitar achados por gravidade, evidências, impacto, recomendações e parecer.
- Separar o prompt do material com uma linha horizontal. Preservar o texto original dos documentos incluídos e verificar a integridade. Não incluir outros pacotes de revisão na consolidação. Os arquivos em `docs/reviews/` representam o material da data da entrega.

## Limites de trabalho

- Implementação autorizada apenas para a [especificação CD-005](docs/slices/CD-005.md). Não criar ADRs ou specs futuras nesta etapa.
- Ao implementar, trabalhar no slice autorizado, incluindo testes e atualização dos documentos afetados. Registrar decisões em aberto sem transformá-las em requisitos.
- V1 em réplica única, online. Fora do escopo estão outbox, worker de publicação, Kafka, operação totalmente offline, desconto manual, cortesia, integração fiscal, TEF e drivers de impressão.

## Padrões

- Seguir o [Design System](docs/DESIGN_SYSTEM.md) nas telas novas e nas alterações de interface. Reutilizar os tokens e componentes de `comanda-digital-frontend/src/components/ui/`.
- Java 21, Spring Boot 4, Maven Wrapper, Spring Security, JPA, Flyway e PostgreSQL 17 em `comanda-digital-backend`. Next.js 16 App Router, TypeScript, Tailwind CSS 4 e npm em `comanda-digital-frontend`.
- Reaproveitar do `english-teacher-hub` o padrão de `iniciar.ps1`, Compose com healthcheck, Dockerfile multi-stage sem root, CI, BFF com cookie HttpOnly e validação de origem, DTOs record validados, erros centralizados, diálogo acessível, confirmação e toast. Adaptar portas, segredos, identidade e permissões ao novo projeto.
- Código, identificadores, tabelas, colunas, enums e API em inglês. UI, mensagens de erro ao usuário, documentação e rotas de navegador em pt-BR. Exemplo de separação entre `/salao` e `/api/orders`.
- Organizar por módulo de negócio. Manter CRUD simples. Isolar precificação, transições, concorrência e liquidação. Justificar abstrações pelo problema que resolvem.
- Migrations futuras incrementais e imutáveis, Hibernate em `validate`. Validar tenant e permissão no servidor. Nunca registrar credenciais, tokens ou tickets. Não versionar arquivos de ambiente reais.

## Verificação

- Testar cálculos e transições com testes unitários. Usar PostgreSQL real via Testcontainers para isolamento, constraints, concorrência e idempotência. Cobrir acessos negados e tentativas entre lojas.
- Usar Vitest para componentes e Playwright para jornadas por perfil. Conferir foco, teclado e uso móvel. Executar build e testes pertinentes e informar falhas ou verificações pendentes.
- Revisar planos de consulta, volume de dados, N+1 e duração dos locks. Preservar snapshots, histórico e autoria em cada alteração.

~~~~~~

## README.md

~~~~~~md
# Comanda Digital

O [CD-005](docs/slices/CD-005.md) conecta salão, cozinha e caixa via SSE em uma réplica. O [CD-004](docs/slices/CD-004.md) permite atender mesas e balcão, preparar pedidos e registrar um pagamento integral manual de demonstração. O [CD-003](docs/slices/CD-003.md) permite configurar uma loja e administrar equipe, mesas e cardápio simples. Preserva a administração global de unidades do [CD-002](docs/slices/CD-002.md) e a autenticação do [CD-001](docs/slices/CD-001.md). A aplicação local usa Docker Desktop com Compose v2, PowerShell e Node.js 24 com npm. As portas 3100 e 8180 devem estar livres. PostgreSQL 17 fica na rede interna do Compose.

## Primeiro acesso

Na raiz, copie o modelo uma vez e preencha o arquivo local antes da partida.

```powershell
Copy-Item .env.example .env
notepad .env
.\iniciar.ps1
```

Use valores independentes e aleatórios para `DB_PASSWORD` e `JWT_SECRET`. Para gerar cada um, execute `node -p "require('node:crypto').randomBytes(32).toString('hex')"` em um terminal privado. Preencha `ADMIN_EMAIL` e `ADMIN_PASSWORD` no primeiro início. Use senha temporária com pelo menos oito caracteres e no máximo 72 bytes UTF-8. No .env, use aspas simples para preservar caracteres como $ e #. Não compartilhe o arquivo nem a saída de docker compose config.

Acesse [Entrar](http://localhost:3100/login) usando exatamente localhost para a origem coincidir. Troque a senha, faça novo login e confira o perfil. A saída encerra todas as sessões da conta. Se a API estiver fora do ar, o BFF apaga o cookie e avisa que a revogação não foi confirmada.

Depois da troca obrigatória, o ADMIN entra em `/admin`. Em **Gerenciar unidades**, cadastre a unidade com fuso regional e o primeiro proprietário. Entregue a senha temporária ao titular fora do sistema. Não há envio automático. Desativar a unidade invalida todas as sessões da equipe. Reativar exige novo login e preserva contas individualmente inativas.

O proprietário troca a senha e entra novamente em `/gestao`. Em **Configurações da loja**, ajuste preferências e horário de corte. Em **Equipe**, cadastre a gerência e a equipe operacional. O gerente pode consultar configurações e administrar apenas garçons, operadores de caixa e cozinha. Os dois perfis podem cadastrar mesas e criar uma categoria ativa antes de incluir um produto em **Cardápio**. Use preço em reais, por exemplo 12,50. O garçom entra em `/salao`, a cozinha em `/cozinha` e o caixa em `/caixa`. `/inicio` redireciona conforme o perfil. Proprietário e gerente acessam as três áreas pela gestão.

O Flyway aplica as migrations até a V4 na partida. A V4 adiciona comandas, lotes, itens, pagamentos e reservas de idempotência sem criar consumo retroativo. Em bases V1 o nome cadastral é preservado, o de exibição recebe o nome sem espaços nas pontas e o slug recebe `unit-<uuid>`. O fuso inicial é `America/Sao_Paulo`. Os horários de criação e edição refletem a migração, pois os originais são desconhecidos. Confira os fusos antes da operação. A V3 inicia a revisão de cadastro das contas em zero e preserva os dados da V2, inclusive a versão de autenticação. Não há criação retroativa de proprietários ou eventos.

Depois do provisionamento, remova os valores ADMIN do arquivo e recrie o serviço pelo script. O ADMIN existente é preservado. A mudança de DB_PASSWORD no arquivo não altera a senha de um volume existente. A rotação de JWT_SECRET invalida tokens anteriores.

```powershell
.\iniciar.ps1 -SomenteBackend
Invoke-WebRequest http://localhost:8180/health
docker compose down
```

Para encerrar o Next.js use Ctrl+C. O comando down acima mantém os dados. O script completo executa `npm ci` quando falta `node_modules`. Para atualizar dependências após mudanças no lockfile ou recuperar uma instalação incompleta, use `.\iniciar.ps1 -Reinstalar`. O script define API_URL e APP_ORIGIN durante a execução do Next e restaura os valores anteriores ao sair. Para rodar o frontend em separado, copie o modelo do frontend para .env.local no mesmo diretório. Em produção configure APP_ORIGIN com a origem HTTPS exata da aplicação, sem barra final, no Spring e no Next. No servidor Next configure API_URL para REST e PUBLIC_API_URL para a origem pública HTTPS do Spring. No desenvolvimento local o fallback para API_URL exige ambas as origens em loopback. A validação independe de NODE_ENV. O cookie Secure é obrigatório nesse modo.

## Tempo real do CD-005

Use uma réplica. O BFF troca o cookie HttpOnly por um ticket opaco, consumido uma única vez no Spring. O registro guarda SHA-256 e permissões, sem JWT. A validade termina em 30 s ou na expiração da sessão, o que ocorrer primeiro. Não registre a query de assinatura, o corpo de emissão nem cabeçalhos de autenticação em proxy, APM, HAR ou traces.

A publicação ocorre após commit. Os avisos contêm referências e invalidam projeções. Reabrir o canal recupera o estado via REST, sem repetir avisos ou toques perdidos. A expiração individual e a revogação encerram o canal. Na ausência de rede não há confirmação local de envio nem de pagamento. O Caixa bloqueia a confirmação assim que recebe uma invalidação e exige nova conferência se os dados mudarem.

Os limites Spring `events.tickets.account/tenant/total` são 8, 256 e 4096. Para `events.streams.account/tenant/total` são 6, 64 e 256. A saída usa `events.frames=16`, `events.bytes=8192` e `events.writers=32`. O teto bruto das filas é 32 MiB, fora buffers, objetos e sockets. O WriteListener aguarda disponibilidade do transporte sem ocupar escritor. O prazo de cinco segundos começa quando a saída perde disponibilidade. O timeout global do REST permanece inalterado.

### Verificação local em 29/12/2026

| Comando | Resultado |
| --- | --- |
| `mvnw.cmd clean verify` | BUILD SUCCESS, 86 testes, zero falhas, erros ou ignorados. JDK 25.0.4 com release 21, Tomcat real e PostgreSQL 17.11 em Testcontainers |
| `npm run lint` | Saída 0, sem avisos ou erros |
| `npm run typecheck` | Saída 0, sem erros |
| `npm test` | 75 testes aprovados em 10 arquivos |
| `npm run build` | Next.js 16.5.3, build de produção aprovado |
| `.\testar-e2e.ps1` | 1 jornada aprovada (3.0m) em Chromium com next start, Compose descartável e API Java 21. Regressões em 360, 820 e 1280 px |

**Evidências.** EventTest, EventRegistryTest e OrderingTest cobrem emissão, disputa de ticket, escopo por loja e perfil, consumo de lotes mistos, barreira de commit, rollback, replay, expiração e revogação. O teste lockedAdmission cobre as duas ordens de revogação e admissão para logout, senha, equipe e unidade. A edição isolada do nome preserva a assinatura e a alteração de e-mail a encerra. Falha de abertura antes de comprometer a resposta libera a reserva e retorna 503. A saturação por unidade e processo usa limites reduzidos no teste do registro. A prova TCP enviou 19 quadros de carga até observar contrapressão e mediu 5012 ms até a remoção. Houve zero escritores ocupados na amostra de espera, entrega a um cliente rápido, fila esvaziada e fim da leitura no socket bruto. Heap usado na JVM de testes naquele instante, 77743416 bytes. A primeira disputa observada sobre a conta levou 144 ms até a fila de locks e 28 ms após a liberação.

Em Vitest, events.test.tsx e bff.test.ts cobrem relógio, coalescência, bloqueio em T=0, backoff, heartbeat, aba oculta, áudio, origem e Retry-After. As falhas em 0, 1 e 3 s geram apenas a reconciliação inicial e a primeira consulta de contingência em 5 s. Em Playwright, session.spec.ts e ordering.ts exercitam WAITER, KITCHEN e CASHIER simultâneos. A jornada confere a mesa de R$ 30, o badge de prontos, a confirmação obsoleta, o rascunho durante edição remota, um pulso no lote misto e nenhum retroativo. O teste exige zero GET periódicos em 15 s conectado, corta só o stream, observa dois ciclos de 5 s, restaura o canal com outra URL de assinatura, reinicia a API e confere o balcão pago na fila. A negativa após desativação deve aparecer em até 2 s. A conta do KDS fica 35 s sem novas tentativas após a negativa.

### Custo medido

| Operação | Tamanho | Leituras SQL | Tempo local (ms) | Bytes JSON |
| --- | ---: | ---: | ---: | ---: |
| /orders | 1 | 3 | 62,276 | 270 |
| /orders | 100 | 3 | 65,603 | 22151 |
| /kitchen/items | 1 | 3 | 87,381 | 460 |
| /kitchen/items | 100 | 3 | 96,541 | 41151 |
| /kitchen/items?destination=BAR | 1 | 3 | 76,259 | 460 |
| /kitchen/items?destination=BAR | 100 | 3 | 88,965 | 41151 |
| batch | 1 | 8 | 151,018 | — |
| batch | 50 | 8 | 250,784 | — |

Com uma e seis assinaturas da cozinha, o envio de duas linhas fez 8 e 8 leituras. Do início do comando até a leitura dos avisos foram 282,855 e 118,897 ms respectivamente. O registro distribui em O(conexões da unidade) sem consulta por destinatário. Nos planos EXPLAIN ANALYZE da fila sobre 10 mil itens, o tempo foi 24,974 ms sem filtro e 21,550 ms com BAR. A contagem exata e os joins podem crescer com o histórico.

A releitura completa do Caixa custa uma página por grupo de 100 ativos, com pelo menos uma requisição. Para 100 ativos, a resposta de 22151 bytes equivale a 265812 bytes por minuto em contingência estável, sem headers, compressão, detalhe ou tentativas adicionais. É uma projeção a partir da amostra. Paginação por offset não fornece snapshot entre páginas.

A CI [CD-005](https://github.com/kaiqueGeraldo/comanda-digital/actions/workflows/ci.yml) repete as verificações em ubuntu-latest com Java 21 e Node.js 24. Antes do piloto, seguir o [checklist do CD-005](docs/slices/CD-005.md). Permanecem pendentes a validação da borda Vercel/Railway, RSS e heap sob carga de produção, queda silenciosa em rede móvel e a homologação em dispositivos reais. As amostras locais não definem SLA.

## Atendimento de demonstração do CD-004

Em gestão, cadastre a mesa 01, uma categoria ativa, Café a R$ 6,00 destinado ao Bar e Sanduíche a R$ 18,00 destinado à Cozinha. Use perfis de navegador separados para testar sessões distintas.

1. No salão, confirme a abertura da mesa 01. Adicione dois cafés e um sanduíche, confira o total estimado e confirme o envio. A conta aberta com consumo aceita novos lotes até a solicitação da conta. Para desistir de uma abertura vazia, use **Encerrar sem consumo** e informe o motivo.
2. No caixa, confira o subtotal de R$ 30,00. O caixa comum aguarda a produção. Na cozinha, inicie e marque como prontas as duas linhas. A fila é relida ao conectar e receber mudanças. Use **Ativar som** para ouvir um pulso por lote compatível. O destaque **Novo** dura dez segundos. Em contingência a aba visível consulta a cada cinco segundos. **Atualizar** força a leitura.
3. Confirme o recebimento integral no caixa e confira o comprovante. A mesa fica livre. Registre as entregas em **Prontos** pelo número da comanda. Só gerente e proprietário podem liberar uma mesa com preparo pendente mediante confirmação e motivo.
4. Repita no balcão com a senha B12. Quite antes de preparar e confira a permanência na fila. A senha pode se repetir. Use o número de nove dígitos para distinguir os atendimentos.

O pagamento é manual e exclusivo da demonstração com dados descartáveis. Não há turno, taxa, parcial, troco, impressão ou recebimento pelo garçom. A preferência de recebimento e o percentual cadastrados não interferem. A migração de histórico real sem turno e a retenção dos resultados de idempotência permanecem em aberto.

**Recuperação na mesma aba.** Após uma falha de rede, use **Verificar envio** ou **Verificar pagamento** na tela de origem. O cliente conserva a intenção original e impede outro comando nessa tela até a resolução. Não duplique o lançamento em outra aba. Rascunhos ficam separados por conta, unidade e comanda. A recarga consulta os produtos disponíveis em lote. Preços alterados exigem reconfirmação e itens indisponíveis precisam ser removidos ou substituídos. Uma disputa de revisão preserva o rascunho para novo envio explícito. Sair limpa os dados locais da aba. Fechar a aba ou perder o armazenamento pode impedir a recuperação da chave. A operação depende de conexão.

### Evidências de aceite do CD-004

| Critério | Onde conferir |
| --- | --- |
| 01 | AdministrationTest.migrationAndConstraints e OrderingTest.databaseInvariants cobrem V3 populada, V4, integridade composta e proteção do histórico. A jornada reinicia a API com Hibernate em validate |
| 02–03 | OrderingTest.permissionsAndIsolation, strictAndSnapshots, counterAndPaymentContract, operations.test.ts e a matriz de 15 pares por perfil em tests/e2e/ordering.ts |
| 04–05 | tableLifecycle, emptyAndOverride, serialization, catalogRaces, canonicalReplayAndLimit, strictAndSnapshots, BatchesTest e ProductionTest |
| 06–07 | concurrentReplayAndConflicts, oppositeRacesAndRevokedReplay, serialization e tableLifecycle verificam disputas com pg_blocking_pids, revisão, replay e autoria |
| 08–10 | tableLifecycle, counterAndPaymentContract, emptyAndOverride, contentionAndProgress, oppositeRacesAndRevokedReplay e PaymentPolicyTest cobrem mesa, balcão e concorrência com pagamento |
| 11 | rollbackAndRetry injeta falhas após lote, exceção, pagamento, fechamento e ao salvar a resposta. databaseInvariants testa escritas SQL diretas |
| 12 | live.test.tsx, workstation.test.tsx, operations.test.ts e Playwright verificam polling, isolamento, revisão do carrinho, 403 inicial, foco, alteração de preço e perda de resposta após commit |
| 13 | OrderingTest.plans usa PostgreSQL 17 com pg_stat_statements e EXPLAIN ANALYZE. StoreFixture.queue coordena transações independentes e observa bloqueios no banco |

### Resultados locais do CD-004 em 28/12/2026

JDK 21.0.13.1, Spring Boot 4.0.10, PostgreSQL 17.11 em Testcontainers, Node.js 24, Next.js 16.5.3 e Chromium. O workflow CD-004 executa as verificações no GitHub Actions em push e pull request.

| Comando | Resultado |
| --- | --- |
| `mvnw.cmd clean verify` | BUILD SUCCESS em 5 min 51 s. 56 testes, 0 falhas, 0 erros, 0 ignorados. Inclui 16 integrações de OrderingTest |
| `npm run lint` | Saída 0 |
| `npm run typecheck` | Saída 0 |
| `npm test` | 58/58 em 9 arquivos Vitest, 51,50 s |
| `npm run build` | Saída 0. 9/9 páginas estáticas geradas, rotas operacionais dinâmicas e proxy compilado |
| `.\testar-e2e.ps1` | 1/1 no Chromium. Caso em 34,2 s, suíte em 43,7 s. Reinício confirmado e volume temporário removido |

As primeiras execuções revelaram duas expectativas antigas sobre a versão do schema e um timeout de renderização no novo teste de rascunho. A regressão agora valida a etapa V3 populada antes da V4. O Vitest usa até três workers e o teste aguarda a renderização por até quatro segundos. A jornada ampliada tem limite de cinco minutos.

### Custo das operações

Medição local da primeira entrega do CD-004. Os valores variam entre execuções. A massa de uma unidade tem 10.000 comandas, 9.900 fechadas, 10.000 lotes e 10.000 itens, dos quais 100 pendentes e 9.900 entregues. A consulta de envio acrescenta uma comanda e dois lotes de um produto. Os tempos incluem MockMvc e autenticação, sem o tempo de rede ou do BFF. Os bytes correspondem ao JSON reserializado no teste. As leituras incluem a sessão e excluem INSERT, UPDATE e comandos de controle.

| Operação | Tamanhos | Leituras por requisição | Tempo em ms | Bytes da página |
| --- | --- | --- | --- | --- |
| Caixa ativo | 1 / 100 | 3 / 3 | 22,090 / 20,968 | 270 / 22.151 |
| Fila completa | 1 / 100 | 3 / 3 | 20,154 / 28,641 | 460 / 41.151 |
| Fila do bar | 1 / 100 | 3 / 3 | 22,019 / 28,565 | 460 / 41.151 |
| Envio de lote | 1 / 50 | 8 / 8 | 60,456 / 86,051 | — |

Os planos de `EXPLAIN (ANALYZE, BUFFERS)` do núcleo da fila sem filtro e com BAR duraram 4,003 e 3,020 ms. O PostgreSQL usou o índice parcial production_queue para os 100 itens, hash join com varredura sequencial dos 10.000 lotes, busca por customer_order_pkey e ordenação por envio e item. A projeção medida omite a mesa e parte das colunas do cartão. Os planos completos são impressos por OrderingTest.plans. O índice reduz os itens lidos e aumenta o custo dos avanços. Ainda existe custo proporcional ao histórico de lotes neste plano. Reavaliar com distribuição real antes de adicionar outro índice.

Uma coleção visível faz até 12 consultas HTTP periódicas por minuto em regime estável, além de abertura, retomada e comandos. Na amostra isso representa 36 leituras SQL por minuto para a lista. O detalhe selecionado acrescenta até 12 consultas HTTP por minuto, com duas leituras de negócio e autenticação por requisição. O caixa pagina antes de agregar. A contagem exata pode percorrer O(N) e a ordenação da fila pode custar O(F log F) para F itens. No envio há três leituras de catálogo em conjunto e escrita JDBC em lote com uma linha por item. O subtotal percorre M itens. Na mesa a ordenação dos locks pode custar O(M log M).

Nas 28 disputas instrumentadas por StoreFixture.queue em OrderingTest, o bloqueio deliberado ficou mantido por 16 a 117 ms entre o disparo e a observação dos dois bloqueados. Os dois comandos terminaram entre 7 e 70 ms depois da liberação. Na disputa do caixa com o último avanço de produção os pares foram 55/22 e 63/38 ms. Os intervalos medem a barreira e a conclusão dos comandos, sem isolar o tempo interno de cada lock. O limite local de espera por lock é de 7 s nos comandos operacionais. A prova de balcão completa o pagamento enquanto a cozinha ainda está bloqueada no item. Estes tempos não representam metas em produção.

<details>
<summary>Planos da fila completa e da fila do bar, com UUID da unidade de teste omitido</summary>

~~~text
Limit  (cost=548.86..549.11 rows=100 width=65) (actual time=3.785..3.806 rows=100 loops=1)
  Buffers: shared hit=430
  ->  Sort  (cost=548.86..549.15 rows=116 width=65) (actual time=3.783..3.793 rows=100 loops=1)
        Sort Key: b.sent_at, i.id
        Sort Method: quicksort  Memory: 38kB
        Buffers: shared hit=430
        ->  Nested Loop  (cost=198.05..544.88 rows=116 width=65) (actual time=0.175..3.679 rows=100 loops=1)
              Buffers: shared hit=430
              ->  Hash Join  (cost=197.77..498.04 rows=116 width=85) (actual time=0.150..3.050 rows=100 loops=1)
                    Hash Cond: (b.id = i.batch_id)
                    Buffers: shared hit=130
                    ->  Seq Scan on order_batch b  (cost=0.00..249.11 rows=10000 width=56) (actual time=0.016..1.643 rows=10000 loops=1)
                          Filter: (tenant_id = '<tenant>'::uuid)
                          Rows Removed by Filter: 9
                          Buffers: shared hit=124
                    ->  Hash  (cost=196.32..196.32 rows=116 width=77) (actual time=0.112..0.113 rows=100 loops=1)
                          Buckets: 1024  Batches: 1  Memory Usage: 19kB
                          Buffers: shared hit=6
                          ->  Index Scan using production_queue on order_item i  (cost=0.27..196.32 rows=116 width=77) (actual time=0.024..0.062 rows=100 loops=1)
                                Index Cond: (tenant_id = '<tenant>'::uuid)
                                Buffers: shared hit=6
              ->  Index Scan using customer_order_pkey on customer_order o  (cost=0.29..0.40 rows=1 width=44) (actual time=0.005..0.005 rows=1 loops=100)
                    Index Cond: (id = b.order_id)
                    Filter: (tenant_id = '<tenant>'::uuid)
                    Buffers: shared hit=300
Planning:
  Buffers: shared hit=12
Planning Time: 0.842 ms
Execution Time: 4.003 ms
Limit  (cost=549.15..549.40 rows=100 width=65) (actual time=2.832..2.852 rows=100 loops=1)
  Buffers: shared hit=430
  ->  Sort  (cost=549.15..549.44 rows=116 width=65) (actual time=2.831..2.840 rows=100 loops=1)
        Sort Key: b.sent_at, i.id
        Sort Method: quicksort  Memory: 38kB
        Buffers: shared hit=430
        ->  Nested Loop  (cost=198.34..545.17 rows=116 width=65) (actual time=0.176..2.770 rows=100 loops=1)
              Buffers: shared hit=430
              ->  Hash Join  (cost=198.06..498.33 rows=116 width=85) (actual time=0.155..2.440 rows=100 loops=1)
                    Hash Cond: (b.id = i.batch_id)
                    Buffers: shared hit=130
                    ->  Seq Scan on order_batch b  (cost=0.00..249.11 rows=10000 width=56) (actual time=0.014..1.223 rows=10000 loops=1)
                          Filter: (tenant_id = '<tenant>'::uuid)
                          Rows Removed by Filter: 9
                          Buffers: shared hit=124
                    ->  Hash  (cost=196.61..196.61 rows=116 width=77) (actual time=0.119..0.120 rows=100 loops=1)
                          Buckets: 1024  Batches: 1  Memory Usage: 19kB
                          Buffers: shared hit=6
                          ->  Index Scan using production_queue on order_item i  (cost=0.27..196.61 rows=116 width=77) (actual time=0.046..0.076 rows=100 loops=1)
                                Index Cond: ((tenant_id = '<tenant>'::uuid) AND (destination_snapshot = 'BAR'::text))
                                Buffers: shared hit=6
              ->  Index Scan using customer_order_pkey on customer_order o  (cost=0.29..0.40 rows=1 width=44) (actual time=0.003..0.003 rows=1 loops=100)
                    Index Cond: (id = b.order_id)
                    Filter: (tenant_id = '<tenant>'::uuid)
                    Buffers: shared hit=300
Planning:
  Buffers: shared hit=12
Planning Time: 1.120 ms
Execution Time: 3.020 ms
~~~

</details>

## Verificação

Use JDK 21 em JAVA_HOME e Docker em execução. Use PowerShell 7 na raiz para a jornada isolada. O teste de produção escolhe portas livres para a API e o Next.js. O modo de desenvolvimento ainda requer a porta 3100.

```powershell
Set-Location comanda-digital-backend
.\mvnw.cmd clean verify
Set-Location ..\comanda-digital-frontend
npm ci
npm run lint
npm run typecheck
npm test
npm run build
npx playwright install chromium --only-shell
Set-Location ..
.\testar-e2e.ps1
```

O teste cria um projeto Compose com nome aleatório, reinicia a API, valida uma conta única, executa a jornada contra o Next de produção e remove o volume exclusivo do teste. O workflow em .github/workflows/ci.yml executa as mesmas etapas sem deploy.

Para validar também a partida completa no Windows, execute `.\testar-e2e.ps1 -Desenvolvimento` na raiz com as portas livres e o Chromium do Playwright instalado. Esse modo chama `iniciar.ps1` sem parâmetros e testa o Next em desenvolvimento. Consulte `dev-e2e.log` e `dev-e2e-error.log` se a inicialização falhar. A jornada confere o atributo Secure em produção e sua ausência no HTTP local de desenvolvimento.

| Aceite CD-001 | Evidência reproduzível |
| --- | --- |
| 01–02 | iniciar.ps1, testar-e2e.ps1 e SessionTest. Sem .env nem variáveis externas, a partida deve falhar antes de criar serviços |
| 03, 05, 06 | session.spec.ts em 360 px e SessionTest.lifecycle |
| 04, 07 | SessionTest.lifecycle e isolation, com PostgreSQL real e rota de teste negada |
| 08 | bff.test.ts, incluindo saída sem confirmação |
| 09 | form.test.tsx, PasswordsTest e session.spec.ts |
| 10 | Workflow em push e pull request |

### Cobertura do CD-002

| Aceite | Evidência reproduzível |
| --- | --- |
| 01–03 | AdministrationTest, ApiFixture e SessionTest cobrem Flyway, constraints, identidade, isolamento e recurso restrito aos testes |
| 04–05 | AdministrationTest e session.spec.ts verificam RBAC, troca obrigatória, desativação e revogação permanente |
| 06–09 | AdministrationTest, ErrorsTest, TransitionTest e PasswordsTest verificam corridas, validação, rollback e sigilo |
| 10–11 | bff.test.ts, access.test.ts, editor.test.ts, form.test.tsx e session.spec.ts verificam contratos, navegação e formulários em Chromium a 360 e 1280 px |
| 12 | AdministrationTest.plansAndIsolationOfLocks emite contagens e EXPLAIN ANALYZE. O workflow CD-002 executa a sequência completa |

### Cobertura do CD-003

| Aceite | Evidência reproduzível |
| --- | --- |
| 01 | AdministrationTest.migrationAndConstraints compara dados em V2 e V3. StoreTest verifica constraints e rollback da criação com preço |
| 02–05 | StoreTest cobre os 22 pares, isolamento A↔B, preferências, política de equipe e revogação. PasswordsTest e StorePolicyTest cobrem limites e papéis |
| 06–09 | StoreTest verifica ciclo dos cadastros, 17 ações, concorrência observada por pg_blocking_pids, falhas da auditoria e disputa com comandos de sessão e ADMIN |
| 10–11 | store.test.ts, management.test.tsx, access.test.ts, bff.test.ts e session.spec.ts com store.ts cobrem BFF, proxy, conversão, formulários e jornada com seis perfis nas cinco páginas, em 360 e 1280 px |
| 12 | StoreTest.plansAndProgress usa pg_stat_statements e EXPLAIN ANALYZE. O workflow CD-003 roda em push e pull request |

### Medição histórica do CD-003 em 28/12/2026

**79 testes executados e 79 aprovados** com JDK 21, Node.js 24, Docker Desktop e Chromium. Contagem por caso de teste, sem contar novamente as iterações por papel, rota ou largura.

| Etapa | Resultado |
| --- | --- |
| `mvnw clean verify` | 37/37 em 8 classes, 0 falhas, 0 erros e 0 ignorados |
| `npm run lint` e `npm run typecheck` | Ambos com saída 0 |
| `npm test` | 41/41 em 6 arquivos Vitest |
| `npm run build` | Saída 0, 6/6 páginas estáticas geradas e cinco rotas de gestão dinâmicas |
| `.\testar-e2e.ps1` | 1/1 em 37,9 s, incluindo status HTTP 403 nas cinco páginas e limpeza do ambiente isolado |

A [CI remota](https://github.com/kaiqueGeraldo/comanda-digital/actions/runs/52326611419) aprovou a base `d6c33be`. Os resultados acima são do patch local, com seis novos testes Java e dois do Vitest.

O PostgreSQL 17.11 registrou **3 consultas** por requisição com páginas de 1 e 100 itens nas quatro coleções. A amostra usou 102 contas, 100 mesas, 101 categorias e 10.000 produtos com uma variação cada. As consultas correspondem à sessão, contagem e página. Filtrar produtos por categoria acrescenta uma validação de escopo.

| Consulta de produtos | Plano observado | Tempo de execução |
| --- | --- | ---: |
| Primeiros 100 | Index Scan em product_page e joins indexados | 0,563 ms |
| 100 após OFFSET 9.900 | Hash joins e ordenação de 10.000 linhas | 34,174 ms |
| Contagem | Hash joins e agregação | 10,048 ms |

A primeira página aproveita o índice em unidade, nome e ID. Contagem exata pode custar O(N) e a ordenação da página profunda O(N log N). Os índices de ordenação aumentam o custo de escrita. Reavaliar paginação por cursor se o uso de páginas profundas crescer.

Nas cinco disputas por revisão, a fila com dois comandos ficou observável após 29 a 52 ms e os dois terminaram entre 21 e 34 ms depois da liberação. Em outra prova, uma edição independente em A e um cadastro em B terminaram em 55 ms no total enquanto uma mesa de A permanecia bloqueada. São amostras locais com bloqueio deliberado, sem garantia de latência em produção.

## Decisões de implementação

O JWT dura **12 horas** por padrão, sem renovação, para cobrir turnos de pizzaria que atravessam a meia-noite. A duração conta a partir do login. Configure `JWT_TTL_HOURS` com um inteiro positivo para novos tokens. Uma validade maior prolonga a exposição de uma sessão esquecida até a revogação ou expiração. `JWT_SECRET` exige pelo menos 32 bytes UTF-8 sem espaços nas pontas.

A consulta por chave primária traz a unidade no mesmo acesso. A busca de login usa e-mail normalizado único. Ambos os caminhos usam índices B-tree, com custo de busca O(log n) e quantidade constante de consultas. O hash BCrypt de custo 11 roda antes da escrita. Tanto a troca quanto a saída exigem conta ativa, versão atual e unidade ativa quando aplicável. A saída altera somente a versão. O PostgreSQL aceita uma única escrita por versão e a sessão perdedora recebe 401. A versão por conta simplifica a revogação e impede sair de um único dispositivo de forma independente.

A escrita administrativa usa JDBC e TransactionTemplate para controlar o lock por unidade, retornar a linha atualizada e traduzir somente as duas violações únicas conhecidas após rollback. A autenticação continua via JPA com Hibernate em validate. O cadastro é atômico com configurações, proprietário e auditoria. Edições e mudanças de situação usam version e 409. Em timeout recarregue a lista antes de decidir se deve repetir. A desativação incrementa auth_version em lote, com custo proporcional às contas atingidas e locks até o commit.

O BFF limita comandos JSON de atendimento a 128 KiB e mantém 16 KiB nos demais comandos, valida campos e encaminha o texto original ao Jackson. A loja usa revisão da raiz, com revisão interna da variação para mudanças de preço. O cadastro de produto e preço é atômico pela API. A ausência de FK inversa permite produto sem preço via escrita SQL direta. A conta inicial depende de uma única réplica. Antes de mudar esse modelo, rever a concorrência do provisionamento.

~~~~~~

## docs/ARCHITECTURE.md

~~~~~~md
# Arquitetura

Monólito modular em uma réplica. PostgreSQL é a fonte de verdade. Transações locais mantêm as invariantes de [domínio](DOMAIN_AND_RULES.md) sem coordenação distribuída.

## Limites dos oito módulos

| Módulo | Responsabilidade |
| --- | --- |
| `identity` | Conta, credenciais, autenticação e autorização |
| `tenant` | Administração global de unidades, criação do proprietário com identity, equipe e configurações |
| `catalog` | Produtos, composições, preços e disponibilidade |
| `ordering` | Mesas, balcão, comandas, transferências, lotes, snapshots e cancelamentos |
| `kitchen` | Projeção da fila e comandos de preparo sobre os itens de ordering |
| `billing` | Taxa, pagamentos, liquidação e turnos de caixa |
| `reporting` | Projeções, histórico e agregações por período operacional |
| `audit` | Registro de autoria e decisões na transação de negócio |

`shared` é um pacote técnico mínimo, sem entidades de negócio. Comandos usam serviços do módulo responsável. Evitar escrita direta em repositórios alheios. Por exemplo, billing coordena pagamento e encerramento via ordering na mesma transação. A cozinha consulta os itens originais, sem segunda cópia do pedido.

## Identidade e isolamento

- Banco e schema compartilhados. `user_account.tenant_id` nulo se e somente se o perfil for `ADMIN`. Conta operacional vinculada a uma única unidade. O administrador global gerencia unidades e cria o primeiro OWNER, sem acesso às operações, relatórios ou streams de loja.
- `tenant_id` obrigatório em dados comerciais. Chave única `(tenant_id, id)` nos pais e FKs compostas nos filhos, por exemplo `(tenant_id, order_id)` de payment para customer_order. Para mesa opcional, validar também a correspondência com `service_type`. Escopar unicidades locais por unidade.
- Toda leitura, escrita, projeção e assinatura usa o tenant autenticado, inclusive buscas por ID. FKs evitam vínculos cruzados, mas não filtram leituras. Recurso de outra unidade retorna 404. Rotas administrativas identificam explicitamente a unidade administrada.
- Navegador → BFF Next.js → Spring Security. Cookie JWT HttpOnly, SameSite=Lax, Path=/ e Secure em produção. BFF valida origem exata em mutações, permite apenas rotas e métodos conhecidos, monta o Bearer no servidor e desabilita cache privado compartilhado. Nunca devolver JWT ao JavaScript.
- Validar assinatura, expiração, identidade, papel, vínculo, conta e unidade ativos e `auth_version` a cada requisição. Incrementar a versão em troca/redefinição de senha, mudança de perfil ou desativação da conta. Desativar unidade invalida também as sessões de sua equipe. Reativação não restaura tokens antigos. Uma leitura indexada por requisição permite revogação sem cache defasado.
- Negar por padrão. BFF e UI orientam a navegação. Spring aplica RBAC e políticas contextuais em cada comando. O contrato de sessão inicial está em [CD-001](slices/CD-001.md).

## Tempo real em réplica única a partir do CD-005

1. O navegador autenticado solicita `POST /api/events/tickets` ao BFF. O BFF repassa o Bearer para `POST /events/tickets` no Spring. A resposta contém apenas um ticket opaco de uso único e validade curta, sem cache.
2. O backend mantém em memória ticket, vencimento, conta, tenant, versão e canais permitidos. Consumir atomicamente em `GET /events/stream?ticket=…` diretamente no Railway via `EventSource`. Revalidar autorização. Rejeitar expiração e replay. Usar HTTPS, origem explícita no CORS e ocultar a query nos logs de acesso. O JWT nunca vai na URL.
3. Registrar Servlet Async por unidade e permissão com WriteListener não bloqueante. A fila é limitada por conexão e o prazo sem progresso é de cinco segundos, independente do timeout REST. Remover em erro, conclusão e timeout. Encerrar streams na expiração da sessão, revogação ou desativação. Limpar tickets vencidos. Manter sinal periódico de conexão e limitar filas de clientes lentos.
4. Publicar eventos internos na transação. `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)` envia avisos aos emissores autorizados após confirmação. Rollback não gera aviso. Falha de envio não desfaz a venda. Não há outbox, worker ou polling de publicação no banco.
5. O KDS carrega a fila via REST ao iniciar, inclusive se o stream demorar. Ao abrir o canal, reconciliar novamente e reaplicar a consulta se chegarem avisos durante a leitura. Usar IDs e revisões para descartar duplicatas e respostas antigas. Salão e caixa também atualizam suas projeções.
6. Em erro, fechar o EventSource antigo para impedir tentativa automática com ticket consumido. Reconectar automaticamente com espera progressiva, novo ticket e nova reconciliação. Mostrar desconexão e consultar a fila periodicamente por REST durante a contingência. Em sessão inválida, interromper tentativas e pedir login.

Um processo pode cair entre commit e aviso. Reconciliação recupera o estado, sem garantia de replay de cada alerta. Aumentar o número de réplicas exige rever a distribuição de eventos e o consumo único dos tickets.

## Escritas e leituras

No [CD-004](slices/CD-004.md), `proxy.ts` verifica a sessão antes do streaming em gestão, salão, cozinha e caixa. Desde o [CD-005](slices/CD-005.md), as projeções operacionais usam polling a cada cinco segundos na aba visível somente durante a contingência. Cada página também valida a sessão no servidor, com uma segunda consulta para não confiar em identidade fornecida pelo navegador. A API aplica a autorização definitiva. O BFF valida o contrato de entrada e preserva o texto JSON até o Jackson decidir duplicatas e tipos numéricos.

Nos cadastros da loja, o lock compartilhado da unidade permite edições independentes e espera pela desativação administrativa. Em seguida, `identity` estabiliza ator e eventual conta alvo por UUID. A revisão de cadastro é distinta de `auth_version`. Produto protege preço e demais campos com uma única revisão pública. A criação atômica pelo catálogo garante a presença da variação. A FK direta e a unicidade impedem órfãos e duplicatas, mas SQL externo poderia criar produto sem variação.

- Índice único parcial por `(tenant_id, table_id)` para TABLE em OPEN ou CLOSING. Abrir sob lock da mesa. Transferir com locks das mesas em ordem de ID, depois da comanda, revalidando origem e destino. Confirmar mudança, histórico e auditoria juntos.
- Serializar envio, cancelamento e pagamento por comanda, nunca por restaurante. Quando aplicável, adquirir primeiro o turno, depois a comanda e por fim os itens em ordem estável. Fechar turno sob o mesmo lock dos recebimentos. Usar revisão e transição condicional para preparo e edição de cadastro. Conflito de estado retorna 409.
- Uma `Idempotency-Key` por intenção de envio, transferência, decisão ou pagamento. BFF preserva a chave. Unicidade por tenant, autor, operação e chave. Incluir alvo e conteúdo na impressão digital da requisição. Reservar chave e persistir resultado com a operação na mesma transação. Repetição autorizada idêntica retorna o resultado original, conteúdo diferente retorna 409, rollback permite repetir. Revalidar autorização antes do replay.
- No CD-004, estabilizar unidade e ator, reservar a intenção, travar a mesa quando aplicável e depois a comanda. O envio dispensa mesa e lê conjuntos de produtos, categorias e variações nessa ordem. O caixa trava itens de mesa por UUID para conferir pendências. No balcão o subtotal é imutável sob a raiz e o caixa não espera pelo preparo. Não há turno nesta demonstração.
- Buscar preços em lote, montar projeções de mesas e fila sem N+1 e paginar históricos. Indexar por tenant e filtros de estado/data. Agregar pagamentos e itens separadamente antes de combinar totais.

## Execução e deploy

Localmente, `iniciar.ps1` prepara API e PostgreSQL via Docker Compose e inicia Next.js pelo npm. Em produção, frontend e BFF na Vercel, API em contêiner no Railway e PostgreSQL em rede privada. Apenas o stream longo vai diretamente do navegador à API. Validar CORS, expiração, buffering e reconexão no ambiente real antes do piloto. Segredos por ambiente. CI executa testes e builds antes de qualquer publicação.

~~~~~~

## docs/DOMAIN_AND_RULES.md

~~~~~~md
# Domínio e regras do v1

## Limite operacional do CD-004

Na [demonstração](slices/CD-004.md), garçom, gerente e proprietário podem encerrar sem consumo, com motivo auditado e sem pagamentos. Solicitar conta exige consumo. Caixa, gerente e proprietário recebem somente o valor integral, sem turno ou taxa. A preferência de recebimento pelo garçom ainda não libera pagamento. A fila continua disponível após a quitação. No [CD-005](slices/CD-005.md), avisos após commit atualizam as leituras e a consulta periódica fica como contingência. As demais regras deste documento descrevem também etapas posteriores do v1.

## Unidade e acesso

Cada `tenant` representa uma unidade com nome de exibição, situação e fuso horário. `tenant_settings` guarda percentual padrão de serviço, `pizza_pricing_rule` (HIGHEST_PRICE), `allowWaiterCloseOrder` (false na API, `allow_waiter_close_order` no banco) e `business_day_start` (05:00).

Contas individuais por funcionário, uma unidade por conta operacional e conta KITCHEN dedicada ao KDS. Registrar o usuário real mesmo quando outro garçom abriu a mesa.

| Perfil | Acesso |
| --- | --- |
| ADMIN | `/admin`, resumo de unidades cadastradas e ativas, cadastro, edição, ativação, desativação e OWNER inicial. Sem operação de loja |
| OWNER | `/gestao`, equipe, configurações sensíveis, cardápio, mesas, cancelamentos, relatórios e operação de caixa |
| MANAGER | `/gestao`, equipe operacional (WAITER, CASHIER, KITCHEN), cardápio, mesas, cancelamentos, caixa e relatórios |
| WAITER | `/salao` mobile, qualquer mesa, lançamentos, transferências, solicitação de cancelamento, entrega e pré-conta. Receber e fechar somente com `allowWaiterCloseOrder` habilitado |
| CASHIER | `/caixa`, comandas ativas, consumo ao vivo, recebimento e conferência de turno |
| KITCHEN | `/cozinha`, fila, filtros e preparo, sem informações financeiras |

Somente OWNER cria ou edita MANAGER e altera configurações sensíveis, inclusive autorização de recebimento pelo garçom. A restrição vale também para troca de perfil e desativação.

Em [gestão](slices/CD-003.md), MANAGER lê as preferências e consulta apenas os três perfis operacionais. OWNER consulta toda a equipe. Nenhum deles modifica proprietários ou a própria conta pela gestão. Alterar e-mail, perfil ou desativar revoga as sessões do alvo uma vez por comando. Reativar preserva a troca de senha pendente e exige novo login.

## Cardápio e precificação

Mesas e categorias reservam suas identificações na unidade, inclusive inativas. Produtos reservam o nome na categoria. A comparação ignora caixa e distingue 01 de 1. Um produto simples custa de R$ 0,01 a R$ 999.999.999.999,99. Desativar a categoria suspende a disponibilidade dos produtos sem alterar seus cadastros. Criar, mudar o vínculo ou reativar exige categoria ativa.

`category` agrupa `product`. Produto SIMPLE tem uma variação padrão única em `product_variant`. O destino de preparo é KITCHEN ou BAR. Produto PIZZA associa tamanhos, sabores e opções disponíveis.

| Estrutura | Regra |
| --- | --- |
| `pizza_size` | Tamanho configurável e `max_flavors` positivo |
| `pizza_flavor_price` | Um preço por unidade, sabor e tamanho |
| `addon_option` | Tipo CRUST ou ADDON. Preço fixo para produto convencional |
| `pizza_option_price` | Um preço por `(tenant_id, option_id, pizza_size_id)` para borda ou adicional de pizza |

Validar vínculos com o produto e unidade. Ausência de preço para o tamanho torna a opção indisponível. Zero explícito indica gratuidade. Não usar preço de outro tamanho como fallback.

De 1 a `max_flavors` sabores distintos em frações iguais, mistura livre entre categorias. Até uma borda e adicionais sobre a pizza inteira. HIGHEST_PRICE usa o maior preço dos sabores no tamanho escolhido. AVERAGE_PRICE usa a média aritmética. Somar borda e adicionais do tamanho uma vez por pizza, fora da média. Exemplo com sabores de R$ 50 e R$ 60, borda de R$ 8 e adicional de R$ 4 resulta em R$ 72 pelo maior ou R$ 67 pela média.

Servidor recalcula no envio. Usar BigDecimal, precisão intermediária e arredondamento único do preço unitário em centavos antes de multiplicar pela quantidade. Mudança de preço durante a montagem exige reconfirmação. Congelar em `order_item`, `order_item_flavor` e `order_item_addon` nomes, tamanho, frações, preços, quantidades, regra, destino, observações, valor unitário e total original no envio confirmado. Editar ou desativar o catálogo preserva consumo e histórico.

## Atendimento e estados

`dining_table` representa a mesa física com identificação única por unidade, capacidade e indicador de atividade. `customer_order` é uma sessão de consumo, com autor, horários, revisão e `service_type` obrigatório.

| Tipo | Identificação | Liquidação |
| --- | --- | --- |
| TABLE | `table_id` obrigatório. Uma comanda ativa por mesa por índice único parcial | Bloquear fechamento com produção pendente ou em andamento. Apenas OWNER ou MANAGER pode liberar explicitamente com motivo e auditoria |
| COUNTER | `table_id` nulo. Exigir identificador/nome do cliente ou senha de retirada | Pode quitar antes do preparo ou da retirada |

- **Mesa**. Estado derivado FREE sem comanda ativa, OCCUPIED com OPEN e CLOSING com CLOSING. Abrir apenas em mesa livre e ativa. Impedir desativação durante consumo. Transferir OPEN para mesa livre da mesma unidade atomicamente, registrar `table_transfer` e atualizar KDS. Preservar origem e histórico.
- **Comanda**. OPEN → CLOSING ao solicitar conta ou iniciar recebimento, inclusive antecipado. CLOSING → OPEN somente sem pagamentos. Pagamento parcial mantém CLOSING. Quitação leva a CLOSED e libera mesa quando aplicável. OPEN ou CLOSING → CANCELLED apenas sem recebimentos e sem consumo válido, com autoria e motivo. Estados finais impedem novos lançamentos financeiros.
- **Lote e item**. Cada envio cria `order_batch` com um ou mais `order_item`, quantidade positiva, autor e instante. Progresso do lote deriva dos itens por destino. Produção PENDING → IN_PROGRESS → READY → DELIVERED. Ação em lote respeita as transições individuais. Garçom pode registrar entrega.
- **Fila**. Selecionar itens pela produção e quantidade válida independentemente do estado financeiro da comanda. COUNTER pago pode estar CLOSED com item IN_PROGRESS. O item continua visível e aceita avanço até READY, quando sai do preparo e pode aguardar retirada até DELIVERED. A mesma independência protege TABLE encerrada por exceção. Exibir identificação do atendimento, destino, tempo, quantidade, composição, observações e alertas visuais/sonoros. Filtros Todos, Cozinha e Bar.
- **Conexão**. Manter rascunho local separado por conta, unidade e comanda, indicador de conexão e chave estável para reenvio. Apenas confirmação do servidor indica envio ou pagamento. Operação totalmente offline fora do v1.

## Cancelamento por quantidade

O eixo de cancelamento é independente da produção. NONE sem solicitação. Cada `cancellation_request` registra item, quantidade, motivo, autor e hora. REQUESTED → APPROVED ou REJECTED por OWNER/MANAGER com decisão auditada. Preservar todas as solicitações, inclusive após rejeição.

- Serializar por item. Solicitar apenas quantidade ainda válida. Exibir CANCELAMENTO SOLICITADO imediatamente no KDS, identificar a quantidade afetada e pausar seu avanço. Rejeição preserva o estágio de produção. Enquanto pendente, manter cobrança e bloquear liquidação.
- Aprovação reduz apenas a quantidade válida. Cancelar 1 de 3 refrigerantes a R$ 6 mantém o lançamento original de R$ 18 e deixa 2 unidades e R$ 12 de consumo. Não retirar da fila as unidades restantes. Quantidade válida zero encerra a produção afetada.
- Permitir solicitação em READY. Em DELIVERED, somente exceção motivada e auditada por OWNER/MANAGER. Se já houver pagamento, exigir tratamento financeiro autorizado antes de reduzir o consumo. O fluxo de correção pós-quitação precisa ser definido antes de liberar essa operação.

## Conta, impressão e recebimentos

Subtotal soma quantidades válidas aos preços congelados. Serviço opcional no fechamento sobre o subtotal, com percentual da loja. Congelar a escolha e o valor no primeiro pagamento. Sem desconto manual ou cortesia. Divisão por N positivo distribui o resto em centavos, sem subcomandas.

Cada `payment` guarda comanda, turno, operador, método, instante, estado, valor recebido, valor aplicado e troco. Permitir parciais e combinação de CASH, PIX, CREDIT_CARD e DEBIT_CARD. Apenas CASH admite troco. Aplicado = recebido menos troco, positivo e limitado ao saldo. Saldo = subtotal + serviço − pagamentos confirmados aplicados. Conferir impedimentos antes de aceitar a parcela final e encerrar na mesma transação. V1 com confirmação manual, sem TEF ou emissão fiscal.

Pré-conta e conferência usam `window.print()` e `@media print` para bobina térmica de 80 mm e A4. Ocultar controles e listar itens, quantidades, sabores, adicionais, subtotal, serviço, pagamentos, troco e saldo. Sem driver nativo.

## Turno e dia operacional

- `cash_register_shift` abre em OPEN com unidade, operador responsável, horário e fundo de troco. Em CD-007, cada novo `payment` exige `shift_id` do turno ativo da mesma unidade, inclusive quando registrado pelo garçom. Guardar o recebedor separadamente do responsável pelo turno.
- `cash_register_movement` registra suprimento (DEPOSIT) ou sangria (WITHDRAWAL), valor positivo, motivo, autor, horário e auditoria.
- Na conferência, calcular o esperado por meio. Dinheiro esperado = fundo + recebimentos em dinheiro líquidos de troco + suprimentos − sangrias. Nos demais meios, somar valores confirmados aplicados por método. Não deduzir troco duas vezes.
- Operador informa o contado. Preservar em `shift_reconciliation` por turno e meio o esperado, contado e diferença (contado − esperado). Positiva indica sobra, negativa indica falta. Gravar conferência e transição OPEN → CLOSED atomicamente. Impedir lançamentos concorrentes após fechamento e edição do resultado.
- Calcular a data operacional no fuso da unidade. Antes de `business_day_start` usar o dia civil anterior. Às 04:59 de 1º de janeiro, com corte às 05:00, o movimento pertence a 31 de dezembro. Às 05:00 começa 1º de janeiro. Preservar a data atribuída para não reclassificar histórico ao mudar a configuração.
- Usar essa data em dia, semana, mês e ano. Agrupar turnos pela abertura operacional e movimentos pelo instante próprio. Se um turno cruzar o corte, conferir o turno inteiro e separar movimentos no relatório diário. Distinguir vendas por fechamento de recebimentos por confirmação. Exibir meios, produtos mais vendidos, comandas e cancelamentos.

## Auditoria

`audit_event` registra unidade quando aplicável, ator, papel, instante, ação, alvo, correlação, motivo e alterações relevantes. Histórico somente de acréscimo na mesma transação. Cobrir acessos administrativos sensíveis, alterações de preço, abertura, lançamentos, transferências, solicitação e decisão de cancelamento, exceções, recebimentos, movimentos e fechamento. Nunca apagar item enviado ou pagamento confirmado.

~~~~~~

## docs/SLICES.md

~~~~~~md
# Roadmap de entregas verticais

Cada etapa inclui UI, API, persistência e testes aplicáveis ao fluxo. Detalhar apenas o próximo slice autorizado. Consultar [arquitetura](ARCHITECTURE.md) e [regras](DOMAIN_AND_RULES.md).

| Slice | Resultado verificável |
| --- | --- |
| [CD-001](slices/CD-001.md) | Ambiente local e CI. Entrar, trocar senha inicial, acessar área protegida e sair com sessão revogada |
| [CD-002](slices/CD-002.md) | ADMIN cadastra unidade e OWNER, acompanha resumo e desativa unidade. Duas lojas operam isoladas |
| [CD-003](slices/CD-003.md) | OWNER configura loja, equipe, mesas e produtos simples. MANAGER administra a equipe operacional com restrições |
| [**CD-004**](slices/CD-004.md) | **Primeira demonstração ponta a ponta**. Abrir TABLE ou COUNTER, lançar produto simples com snapshot e idempotência, acompanhar KDS por consulta periódica e quitar com um pagamento manual. Demonstrar balcão pago antes do preparo e liberação da mesa após preparo |
| [CD-005](slices/CD-005.md) | Eventos após commit, SSE direto por ticket, filtros, alertas, reconexão e contingência em três dispositivos |
| CD-006 | Montar pizza com tamanhos, sabores, políticas de preço, borda e adicionais por tamanho. Conferir composição no KDS e consumo |
| CD-007 | Caixa com turno, fundo, sangria, suprimento, conferência imutável, taxa, divisão, pagamentos mistos, troco, permissão do garçom e impressão 80 mm/A4 |
| CD-008 | Transferir mesa, cancelar quantidades, pausar preparo, aprovar ou rejeitar, auditar exceções e validar bloqueios financeiros |
| CD-009 | Conferir vendas, recebimentos, turnos, produtos e histórico por período operacional, inclusive após meia-noite |
| CD-010 | Homologar turno realista com concorrência, isolamento, queda de rede, recuperação, backup/restauração e testes em dispositivos da loja |

## Limite da demonstração

CD-004 usa dados de demonstração e pagamento único sem turno. Não exige abrir caixa, inventar turno ou implementar conferência. CD-007 introduz o vínculo obrigatório ao turno ativo antes do piloto. Recriar os dados descartáveis da demonstração em ambiente de teste para validar o vínculo. Se houver registros a preservar, definir sua transição antes de impor a constraint, sem fabricar históricos.

A emissão de alertas após commit começa em CD-005. A autoria e a auditoria de cada ação entram junto com o respectivo fluxo.

~~~~~~

## docs/DESIGN_SYSTEM.md

~~~~~~md
# Design System da Comanda Digital

Base visual do [CD-004](slices/CD-004.md). O contexto determina o layout. A equipe identifica mesa, pedido, valor e próxima ação com o mínimo de navegação. A autorização continua no servidor.

## Identidade e contraste

Plus Jakarta Sans variável via `next/font/google` em `src/app/layout.tsx`. O build baixa a fonte para hospedá-la no próprio aplicativo. Usar algarismos tabulares, reais formatados em pt-BR e o identificador da mesa exatamente como cadastrado. O número da comanda deve acompanhar o atendimento, inclusive depois da quitação.

Os tokens CSS estão em `src/app/style.css`. Usar as variáveis diretamente ou com utilitários Tailwind 4. O arquivo `shell.css` organiza administração e gestão. `operations/operations.css` define o comportamento das estações e o tema local da cozinha.

| Uso | Tokens | Cores |
| --- | --- | --- |
| Fundo, superfície e borda | `--canvas`, `--surface`, `--border` | #F8FAFC, #FFFFFF, #E2E8F0 |
| Texto principal, apoio e ícones | `--ink`, `--secondary`, `--muted` | #0F172A, #475569, #64748B |
| Ação, hover e seleção | `--primary`, `--hover`, `--tint` | #DC2626, #B91C1C, #FEF2F2 |
| Livre, ativo, pronto e entregue | `--success`, `--success-bg` | #065F46, #D1FAE5 |
| Fechando, em preparo e pendências | `--warning`, `--warning-bg` | #92400E, #FEF3C7 |
| Ocupada e aberta | `--info`, `--info-bg` | #3730A3, #E0E7FF |
| Cozinha | Fundo, cartão, borda, texto e bloco de observação | #09090B, #18181B, #27272A, #FFFFFF, #FDE68A |

O vermelho da ação com branco tem contraste de aproximadamente 4,83:1. Para textos comuns manter pelo menos 4,5:1. Usar texto de apoio mais escuro em fundos cinza. Combinar cor e rótulo para indicar estado. Erros usam vermelho escuro sobre fundo claro. Situações inativas usam cinza. Ícones Lucide de 20 px acompanham o texto ou recebem nome acessível no controle.

## Geometria e navegação

- Usar 4 a 8 px entre elementos associados, 12 a 16 px entre controles e cartões, 20 a 28 px entre grupos. Reservar pelo menos 44 × 44 px por ação. Usar títulos de 26 a 32 px nas páginas de gestão, 18 a 20 px nos painéis e corpo de 14 a 16 px. Inputs com 16 px. Raios de 10 a 16 px, com sombras leves nas superfícies.
- Autenticação centralizada em até 440 px. A marca combina a panela e o nome do produto. A ação de revelar senha preserva o foco e muda de nome ao alternar.
- Gestão, administração e caixa usam `Shell` em `src/components/shell.tsx`. A partir de 1024 px, reservar 256 px para a barra lateral. Abaixo disso, usar o menu em diálogo lateral. Limitar links ao perfil. `Shortcuts` separa cadastros de operação. Tabelas viram cartões até 800 px e mantêm identificação e ações por registro.
- No salão, manter cabeçalho e navegação fora da área rolável. Duas colunas de mesas em 360 px, três em tablet e quatro em tela larga. A partir de 1024 px, dividir a tela quando houver comanda selecionada. Em telas menores, usar Voltar para retornar à lista. Permitir rolagem horizontal apenas dentro das faixas de filtros e categorias.
- Na comanda aberta, iniciar no cardápio. Manter busca, categorias e sacola ao alcance durante a rolagem. O ajuste rápido altera a primeira linha do produto. A ação + obs cria outra linha, editável na sacola. Na aba Comanda, mostrar o consumo confirmado e as ações compatíveis com o estado.
- Caixa com painéis roláveis independentes a partir de 768 px. Exigir escolha de pagamento por rádio e confirmação do valor exato. Mostrar exceção apenas ao gestor autorizado quando aplicável.
- Cozinha em tela escura, com identificação, destino, tempo, observações e estágio. Usar produto de 28 px e botão de pelo menos 60 px. Manter dados financeiros fora do KDS.

## Componentes de interface

| Componente em `src/components/ui/` | Aplicação |
| --- | --- |
| `Brand` | Marca do login e da barra lateral |
| `Button` | Ação primária. O padrão é `type="button"`. Declarar `type="submit"` nos formulários |
| `Badge` | Estado semântico por `state` com rótulo em português |
| `Card` | Artigo com borda, raio e sombra. Se toda a área for interativa, aplicar a classe `card` a um botão ou link |
| `Modal` | Diálogo nativo rotulado. Usar `variant="sheet"` para a sacola e `variant="drawer"` para navegação. Montar ao abrir, desmontar ao dispensar e manter o acionador disponível |
| `Input` e `Select` | Controles nativos com atributos HTML e estilos compartilhados. Associar rótulo e erro ao campo e focar o primeiro inválido |
| `Toast` | Sucesso com `role="status"` após resposta definitiva. O chamador controla a duração |
| `EmptyState` | Ausência de registros ou instrução de seleção |
| `SyncStatus` | Um indicador por estação com horário, estado textual acessível e atualização manual |

## Dados e verificação

No [CD-005](slices/CD-005.md), as projeções operacionais reconciliam via REST ao abrir o SSE e ao receber sinais relevantes. Consultar a cada cinco segundos em aba visível apenas em contingência. Na cozinha, oferecer som opcional por gesto explícito e marcar chegadas ao vivo com borda e texto Novo por dez segundos. Usar uma leitura em voo por visão, descartar respostas antigas e preservar foco e edição. O horário agregado usa a leitura válida mais antiga entre as visões operacionais carregadas. Erros locais oferecem nova tentativa. Reservar foco automático para erros de comando e pendências. Nunca anunciar toda a lista a cada ciclo.

O catálogo carrega produtos e categorias em páginas de 100 ao abrir e atualizar. Agrupar por categoria em memória custa O(P + C) para P produtos e C categorias. A busca local evita uma requisição por tecla. A sacola revalida até 50 IDs distintos em uma consulta. O caixa carrega todas as páginas de ativos para buscar localmente. Esse custo cresce com o volume ativo a cada ciclo e a paginação pode mudar entre leituras. Medir o volume antes de ampliar o uso.

Conferir em 360, 820 e 1280 px com textos extensos, teclado, Escape e retorno de foco. Exercitar rede interrompida, reconfirmação de preço, mudança de revisão e retomada após recarga. Preservar o bloqueio de confirmação desatualizada. Executar lint, tipos, Vitest, build e a jornada Playwright do repositório.

~~~~~~

## docs/slices/CD-004.md

~~~~~~md
# CD-004 — Primeiro atendimento ponta a ponta

**Estado — aprovada com ressalvas incorporadas. Implementação disponível para revisão.** Base de referência em [AGENTS.md](../../AGENTS.md), [arquitetura](../ARCHITECTURE.md), [domínio](../DOMAIN_AND_RULES.md), [roadmap](../SLICES.md) e [CD-003](CD-003.md), concluído com patch e CI verde conforme informado pela equipe.

**Demonstração.** Na mesa 01, um garçom envia dois cafés de R$ 6,00 ao bar e um sanduíche de R$ 18,00 à cozinha. O caixa vê R$ 30,00 e só consegue quitar normalmente quando o último item fica pronto. A mesa fica livre no commit. No balcão, a senha B12 paga antes do preparo. Mesmo com outra comanda aberta, a equipe encontra, prepara e entrega o pedido certo sem ver preços no KDS.

## Entregas e responsabilidades

| Responsável | Entrega e limite |
| --- | --- |
| Next.js 16 | Destinos, proteção antes do streaming, BFF explícito, salão, fila de produção e caixa. Manter gestão e administração |
| `identity` e `tenant` | Reutilizar autenticação, verificação de unidade e estabilização do ator do CD-003. Sem novas permissões configuráveis |
| `catalog` | Projeção de venda e leitura em lote de produtos simples, categorias e variações padrão sob lock. Fonte do preço vigente |
| `ordering` | Mesas, balcão, ciclo da comanda, lote, cálculo e congelamento dos itens, entrega, transições condicionais de item e proteção da mesa em gestão |
| `kitchen` | Consulta projetada dos itens originais, filtros e política de preparo. Solicita a transição a ordering |
| `billing` | Coordena validação do saldo, confirmação manual, pagamento e fechamento via serviço de ordering na mesma transação |
| `audit` e infraestrutura técnica | Audit grava os eventos. Compartilhar somente o mecanismo de reserva e replay. Cada comando define sua operação, permissão e resposta pública |

Sem escrita em repositório de outro módulo. Usar serviços concretos e projeções específicas. Não introduzir cópia da fila, motor genérico de estados ou saldo materializado.

## Sessão, navegação e acesso

Aplicar ao login, retorno, recarga e cancelamento da troca opcional. `/inicio` passa a ser apenas redirecionamento pelo perfil autenticado, inclusive a partir de `/`. Nunca redirecionar de volta para `/inicio`. Manter prioridade de `mustChangePassword` para `/alterar-senha`, novo login após troca e fluxo de saída do CD-003.

| Perfil | Destino | Páginas operacionais permitidas |
| --- | --- | --- |
| WAITER | /salao | /salao |
| KITCHEN | /cozinha | /cozinha |
| CASHIER | /caixa | /caixa |
| OWNER, MANAGER | /gestao | As três, com links no painel e retorno à gestão |
| ADMIN | /admin | Nenhuma |

Separar a função de destino da matriz de acesso em `src/session.ts`, `src/access.ts` e `src/proxy.ts`. Ampliar o matcher de gestão às três rotas e descendentes. Consultar `/auth/me` antes do streaming. Sem cookie ou 401, ir ao login. Em indisponibilidade, 503 recuperável sem apagar sessão. Para papel negado, HTTP **403 na resposta inicial**, HTML mínimo “Acesso negado” e link ao destino permitido, sem conteúdo privado. Revalidar no servidor da página e ao retornar pelo histórico. Manter bloqueios de gestão e regras administrativas do CD-003. Ocultar links não substitui autorização.

Para os contratos abaixo, **S** inclui WAITER, **K** inclui KITCHEN e **C** inclui CASHIER. OWNER e MANAGER integram os três grupos e são os únicos em **G**. Grupos combinados significam união. ADMIN recebe 403 em todos os pares operacionais. Qualquer garçom local pode atender uma comanda aberta por outro. O ator é sempre o usuário da ação.

## Persistência em V4

Aplicar `V4__ordering_and_basic_checkout.sql` incremental em PostgreSQL 17, Hibernate em `validate`. Manter V1–V3 e dados existentes. Sem seed ou eventos retroativos. Nas cinco tabelas novas usar `id uuid` PK de servidor, `tenant_id uuid NOT NULL` FK para tenant, UNIQUE `(tenant_id, id)`. Todas as referências locais abaixo usam FK composta iniciada por tenant_id, inclusive autores para user_account. Sem cascata de exclusão. Campos obrigatórios salvo exceções explícitas. Instantes timestamptz do servidor, revisões `version bigint` inicialmente zero com CHECK não negativo, enums textuais com CHECK fechado.

### customer_order

- `service_type` TABLE ou COUNTER. CHECK com ramos explícitos de nulidade. TABLE exige `table_id` FK para dining_table e `customer_label` nulo. COUNTER exige table_id nulo e customer_label não nulo, de 1 a 80 caracteres não vazio após aparar. Nomes e senhas podem se repetir. Para distinguir atendimentos, usar `number` de nove dígitos gerado aleatoriamente pelo servidor, UNIQUE `(tenant_id, number)`, exposto como string. Em colisão local gerar outro número antes de concluir a abertura, com tentativas limitadas e rollback com 503 se esgotadas. Acesso por UUID e tenant, nunca pelo número isolado.
- `status` OPEN, CLOSING, CLOSED ou CANCELLED, `version`, `opened_by`, `opened_at`. CHECK exige `closed_by` e `closed_at` somente nos dois estados finais, ambos presentes nesses estados, fechamento não anterior à abertura. `cancellation_reason` preenchido somente e obrigatoriamente em CANCELLED. Autor e instante das demais decisões no histórico de auditoria.
- Índice único parcial `uq_active_table_order` com `UNIQUE (tenant_id, table_id) WHERE service_type = 'TABLE' AND status IN ('OPEN', 'CLOSING')`. Nenhum campo de ocupação em dining_table. Usar label atual da mesa junto ao número da comanda, inclusive após renomeação e reutilização.

### order_batch e order_item

- Lote com `order_id` FK para customer_order, `sent_by`, `sent_at`. Um envio cria um lote e 1–50 linhas atomicamente. Serviço garante ao menos uma linha. Sem status de lote persistido. Derivar progresso por destino.
- Item com `batch_id` FK para order_batch. Chegar à comanda pelo lote, sem segunda referência divergente. `product_id` FK para product e `product_variant_id` da variação padrão. Para impedir par incoerente inclusive dentro da loja, acrescentar UNIQUE `(tenant_id, product_id, id)` a product_variant e referenciar essa tripla com `(tenant_id, product_id, product_variant_id)`. Custo de um índice adicional em troca da integridade do par.
- Snapshot imutável com os dois IDs, `product_name_snapshot varchar(150)` preenchido, `unit_price_snapshot numeric(14,2)` na faixa V3, `quantity integer` de 1 a 999, `total_price_snapshot numeric(17,2)` igual ao unitário vezes quantidade por CHECK, `destination_snapshot` KITCHEN ou BAR e `notes varchar(250)` opcional, nulo se omitido. Mesmo produto pode ocupar linhas distintas. Nenhuma releitura do catálogo para exibir, produzir ou cobrar consumo enviado.
- Parte mutável restrita a `version`, `production_status` e pares opcionais `started_at/started_by`, `ready_at/ready_by`, `delivered_at/delivered_by`. CHECK por estágio exige exatamente os pares já alcançados em ordem cronológica. PENDING começa sem pares, com tempo contado de sent_at. Serviço garante início ≥ envio. Preservar autores anteriores. Sem edição ou exclusão de lançamento. Bloquear no banco alteração dos campos congelados e exclusão de itens, lotes e pagamentos, bem como edição de lotes e pagamentos.
- Hoje quantidade válida = original. CD-008 poderá derivá-la das decisões por item sem sobrescrever quantidade, total original ou estágio. CD-006 poderá anexar snapshots de composição por item e rever a regra da variação padrão em migration própria. Nenhuma coluna especulativa, JSON de opções ou estado de cancelamento na produção agora.

### payment e idempotency_record

- Payment com `order_id` FK para customer_order, UNIQUE `(tenant_id, order_id)`, `received_by`, `confirmed_at`, `method` CASH, PIX, CREDIT_CARD ou DEBIT_CARD, `status` somente CONFIRMED. Valores numeric(20,2) com CHECK de `received_amount = applied_amount` positivo e finito e `change_amount = 0.00`. Serviço exige igualdade ao subtotal sob lock. Rejeitar lote cujo subtotal acumulado excederia 999999999999999999.99 antes de gravar. Não truncar nem arredondar para caber.
- Omitir `shift_id` na V4. Somente demonstração com dados descartáveis. CD-007 deverá substituir a unicidade por comanda e as restrições de valor incompatíveis, introduzir FK composta obrigatória ao turno ativo para novos pagamentos e validar em base de teste recriada. Se houver histórico real, decidir sua transição antes de impor obrigatoriedade. Nunca fabricar turno.
- Idempotency_record com `actor_id`, `operation` (nome estável do comando), `idempotency_key uuid`, UNIQUE `(tenant_id, actor_id, operation, idempotency_key)`, `request_hash` SHA-256 de 32 bytes, `created_at`, `response_status` e `response_body jsonb`. Os dois últimos nulos juntos apenas durante reserva, ou 200/201 com objeto público completo. Serviço impede commit incompleto. Sem expiração automática neste slice.

### Decisões de implementação

- Abertura com `INSERT INTO customer_order (...) VALUES (...) ON CONFLICT (tenant_id, number) DO NOTHING RETURNING ...`. Repetir apenas se não retornar linha. A colisão de mesa exige rollback.
- Em order_batch e payment usar `BEFORE UPDATE OR DELETE OR TRUNCATE FOR EACH STATEMENT`. Em order_item usar `BEFORE DELETE OR TRUNCATE FOR EACH STATEMENT` e `BEFORE UPDATE FOR EACH ROW` protegendo id, tenant_id, batch_id, product_id, product_variant_id, product_name_snapshot, unit_price_snapshot, quantity, total_price_snapshot, destination_snapshot e notes.
- Instantes operacionais com `clock_timestamp()`. Fechamento e avanços usam `GREATEST(clock_timestamp(), instante_anterior)`. Nomear as restrições provisórias de pagamento uq_payment_single_order, ck_payment_v4_exact_amount e ck_payment_v4_zero_change.

## Estados e regras

| Origem | Ação e condição | Resultado |
| --- | --- | --- |
| Sem comanda | S abre mesa ativa livre ou identifica balcão | OPEN |
| OPEN | S ou C solicita conta | CLOSING, sem novos lotes. Vazia retorna 409 INVALID_TRANSITION |
| CLOSING | S ou C reabre sem pagamento | OPEN |
| OPEN | S envia lote válido | OPEN, revisão incrementada |
| OPEN ou CLOSING | S encerra vazia com motivo, sem itens nem pagamentos | CANCELLED |
| OPEN ou CLOSING | C confirma valor integral positivo e passa pelas regras de produção | CLOSED. Se OPEN, iniciar CLOSING e concluir no mesmo comando atômico |
| CLOSED ou CANCELLED | Qualquer novo comando financeiro, lote ou mudança da comanda | 409, sem alteração |

Uma revisão da comanda por comando efetivo, inclusive quitação direta. Falha mantém estado e revisão anteriores. Ação explícita de solicitar conta nunca cobra. Sem recebimento parcial. Mesa ativa sem comanda ativa é FREE, com OPEN é OCCUPIED e com CLOSING é CLOSING. Fechamento ou cancelamento libera imediatamente. Mesa inativa não aparece no salão.

**Preço.** Consultar em lote todos os IDs distintos, validar SIMPLE, produto e categoria ativos e variação padrão única. Recalcular em BigDecimal exato a partir da variação. Comparar cada `expectedUnitPrice` em centavos. Uma divergência rejeita o lote inteiro com 409 PRICE_CHANGED. Recarregar os preços e exigir reconfirmação. Nunca aceitar total do cliente. Subtotal é a soma dos totais originais, zero na vazia. Alterar nome, preço, destino, atividade ou categoria depois do envio não afeta o snapshot.

**Produção.** K avança uma linha inteira PENDING → IN_PROGRESS → READY. S registra READY → DELIVERED. Sem saltos, regressão ou edição de quantidade. Cada avanço incrementa apenas a revisão do item. Fila de preparo seleciona PENDING e IN_PROGRESS, lista de entrega seleciona READY. DELIVERED sai de ambas. Independem do status financeiro, da atividade atual do catálogo e da mesa. Não filtrar pela lista de comandas ativas.

**Quitação.** COUNTER permite pagar em qualquer estágio. TABLE aceita READY e DELIVERED. Havendo PENDING ou IN_PROGRESS, bloquear, exceto quando G confirma explicitamente no próprio pagamento com motivo e auditoria. Não persistir autorização reutilizável. Recusar exceção sem necessidade ou para balcão. Nenhuma quitação marca entrega, retira item pendente da fila ou muda sua revisão. `allowWaiterCloseOrder` e percentual configurado não produzem efeito.

## Contratos Spring e BFF

Prefixar os caminhos Spring com `/api` no navegador. Listas fechadas de campos. UUID canônico, instantes UTC ISO 8601, versões inteiras não negativas seguras em JavaScript, dinheiro como string decimal canônica com ponto e duas casas, sem sinal, expoente ou zeros inteiros redundantes. Faixa do catálogo para unitários e do pagamento para recebimento. Textos em pontos de código, sem controles, espaços externos ou apenas espaços. Motivos com 1–250 caracteres. Campos opcionais de entrada devem ser omitidos quando ausentes.

### Consultas GET, sucesso 200

Coleções aceitam somente os filtros indicados e `page`, `size` do CD-003 (padrões 0 e 20, limites 0–21474836 e 1–100). Retornar `items, page, size, totalElements` do mesmo escopo. Filtro omitido inclui todos os valores permitidos. Ordenação ascendente, desempate pelo ID da linha. Paginação pode mudar entre leituras.

Definir identificação comum com `orderId, number, serviceType, tableLabel, customerLabel`, nulo no identificador inaplicável. Resumo acrescenta `status, version, openedAt, subtotal`. Cartão de produção inclui apenas identificação comum e `batchId, itemId, productName, quantity, destination, notes, sentAt, startedAt, readyAt, productionStatus, version` do item, com ausências nulas. Nunca incluir preço, subtotal, pagamento ou estado financeiro no cartão, inclusive no JSON, HTML e erros de cozinha.

| Caminho | Grupo | Filtros e resposta |
| --- | --- | --- |
| `/orders/tables` | S | `state` FREE, OCCUPIED ou CLOSING. Mesas ativas por label com tableId, label, capacity, state, orderId e number, últimos dois nulos se livre |
| `/orders/categories` | S | Categorias ativas por nome com id, name |
| `/orders/products` | S | `categoryId` opcional local. Filtro opcional `ids` com 1–50 UUIDs canônicos distintos separados por vírgula, inválidos ou repetidos retornam 400. Consultar em uma instrução e omitir inativos, ausentes ou externos. Somente disponíveis por nome com id, categoryId, name, destination, price |
| `/orders` | S, C | `serviceType` TABLE ou COUNTER e `status` OPEN ou CLOSING opcionais. Resumos ativos por openedAt |
| `/orders/{orderId}` | S, C | Sem query. Resumo inclusive final com items por sentAt, batchId e itemId. Cada linha traz batchId, sentAt, itemId, productName, quantity, notes, destination, unitPrice, totalPrice, productionStatus e version do item |
| `/kitchen/items` | K | `destination` KITCHEN ou BAR. Cartões em preparo por sentAt, itemId |
| `/orders/ready-items` | S | Cartões prontos por readyAt, itemId, inclusive após pagamento |

### Comandos

Todos os POST abaixo exigem **Idempotency-Key** única no cabeçalho, UUID canônico 8-4-4-4-12 em ambas as camadas, v4 gerado pelo cliente por intenção. O nome da operação identifica a rota lógica, independente do ID. `version` é da comanda salvo nas duas últimas linhas. Resposta de estado contém `orderId, number, status, version` resultantes.

| Método e caminho | Grupo e operação | Corpo JSON | Sucesso |
| --- | --- | --- | --- |
| POST `/orders` | S · OPEN_ORDER | serviceType e exatamente tableId para TABLE ou customerLabel para COUNTER | 201 estado |
| POST `/orders/{orderId}/batches` | S · SEND_BATCH | version e items com 1–50 objetos de productId, quantity inteira 1–999, expectedUnitPrice e notes opcional | 201 estado mais batchId, sentAt, subtotal e itemIds na ordem enviada |
| POST `/orders/{orderId}/closing` | S, C · REQUEST_BILL | version | 200 estado |
| POST `/orders/{orderId}/reopen` | S, C · REOPEN_ORDER | version | 200 estado |
| POST `/orders/{orderId}/cancel` | S · CANCEL_EMPTY_ORDER | version, reason | 200 estado |
| POST `/orders/{orderId}/payments` | C · CONFIRM_PAYMENT | version, method, receivedAmount. Somente G pode acrescentar overridePendingProduction=true junto com overrideReason | 201 estado mais paymentId, paymentStatus, method, receivedAmount, appliedAmount, changeAmount, confirmedAt |
| POST `/kitchen/items/{itemId}/advance` | K · ADVANCE_ITEM | version, productionStatus de destino IN_PROGRESS ou READY | 200 itemId, productionStatus, version, changedAt |
| POST `/orders/items/{itemId}/deliver` | S · DELIVER_ITEM | version | 200 itemId, productionStatus, version, changedAt |

No BFF e no Spring aceitar somente ausência dos dois campos de exceção ou overridePendingProduction estritamente true com overrideReason válido de 1–250 caracteres. Outras combinações, inclusive false, retornam 400 VALIDATION_ERROR. Par válido para CASHIER implica 403 FORBIDDEN antes de consultar comanda ou reserva.

**Retroação sobre CD-003.** PATCH `/store/tables/{id}/status` mantém G, active, version, resposta, auditoria e ausência de chave. Ao desativar, depois de validar revisão e transição sob lock exclusivo de dining_table, consultar em nova instrução se há OPEN ou CLOSING local. Se houver, 409 TABLE_IN_USE mesmo vazia, sem alterar cadastro. Mostrar “Encerre a comanda antes de desativar a mesa.” Não expor gestão ao garçom.

### Fronteira e falhas

- Spring Security nega por padrão e verifica sessão, troca pendente e papel da rota antes de resolver o corpo. Tenant, autor e correlação derivados no servidor. BFF permite somente pares publicados, reconstrói rota e query, exige origem exata APP_ORIGIN em escrita, monta Bearer de cd_session HttpOnly, SameSite=Lax, Path=/ e Secure em produção. Ignorar identidade e autorização fornecidas pelo navegador. Ampliar o cliente de backend para repassar **somente** a chave validada como cabeçalho adicional nos POST previstos, sem regenerar ou aceitar múltiplos valores.
- Nas duas camadas validar JSON estrito, mídia, tamanho (até 128 KiB UTF-8 nos novos comandos), campos, tipos, limites, enums e query sem repetições. Sem nulos, valores extras, tenantId, preço autoritativo, campos de auditoria ou coerções. BFF encaminha texto original após validação observável. Spring arbitra duplicatas, tokens residuais e inteiros lexicais com StrictJson e records validados. Sem proxy genérico ou redirects de upstream. Caminho inválido 404, método indevido 405.
- Projetar saídas por operação, `Cache-Control: private, no-store` também em erros. Envelope `code, message` em pt-BR para a mensagem, `fields` opcional só com campos públicos. Manter códigos do CD-003 para 400 VALIDATION_ERROR (inclusive chave ausente ou inválida), 415, 401, 403, 404, 500 e 503. Corpo excessivo 413 PAYLOAD_TOO_LARGE. Limpar cookie somente em 401 de sessão. Nunca expor detalhes internos.
- Com entrada válida e permissão da rota, toda busca por alvo, referência ou filtro é local. Ausente ou de outra unidade resulta em 404 NOT_FOUND indistinguível. Verificar permissão contextual antes de revelar conflito ou replay (403 FORBIDDEN para CASHIER tentando override). Em intenção inédita validar existência das referências, revisão, transição, disponibilidade, preço e limites aplicáveis. Com chave já usada, aplicar a regra de replay abaixo antes das precondições mutáveis.

| 409 | Condição e recuperação |
| --- | --- |
| IDEMPOTENCY_CONFLICT | Mesma chave e operação com alvo ou conteúdo diferente. Não repetir automaticamente |
| STALE_VERSION, INVALID_TRANSITION | Revisão vencida ou estado incompatível com revisão atual, inclusive cancelar com consumo. Reconsultar |
| TABLE_INACTIVE, TABLE_IN_USE | Mesa indisponível ou já vinculada. Atualizar mapa |
| PRODUCT_UNAVAILABLE, PRICE_CHANGED | Inativo, variação ausente ou preço divergente. Atualizar carrinho e reconfirmar |
| ORDER_LIMIT_EXCEEDED, AMOUNT_MISMATCH | Limite monetário excedido ou recebido diferente do subtotal positivo. Corrigir antes de confirmar |
| PRODUCTION_PENDING, OVERRIDE_NOT_APPLICABLE | Mesa com produção incompleta sem exceção ou exceção inaplicável. Recarregar produção |

## Transação, idempotência e auditoria

Uma transação local curta em READ COMMITTED por comando. Validar forma e calcular impressão digital antes dos locks. Nenhuma chamada externa, espera humana ou polling na transação. Seguir esta ordem global, pulando recursos dispensáveis, sem promoção de lock ou retorno a uma etapa anterior.

1. `tenant FOR SHARE` ativo → `user_account FOR SHARE` do ator. Revalidar expiração, vínculo, papel, atividade, pendência e auth_version após espera e antes do replay. Preservar ordem de contas por UUID do CD-003. Revogação vencedora impede escrita e replay. Reautenticação válida da mesma conta exige permissão atual, inclusive para exceção.
2. Reservar **uma** chave antes dos locks de negócio, com inserção que ignora somente conflito da unicidade de idempotência. Hash de JSON canônico determinístico, sem concatenação por delimitadores, sobre operação, alvo canônico (coleção na abertura, UUID do caminho nos demais casos) e DTO validado serializado em ordem fixa de campos, UUIDs normalizados e arrays na ordem recebida, incluindo revisão, preços esperados, observações e motivo. Não incluir token ou correlação. Se houver disputa, aguardar definição. Após commit alheio, ler registro em nova instrução, comparar hash e devolver status HTTP e corpo originais se autorizado e idêntico, mesmo após avanço de revisão ou fechamento. Divergência dá 409. Após rollback alheio, adquirir a reserva e executar normalmente. Sem segundo evento ou recálculo em replay. Não entregar resultado incompleto.
3. `dining_table FOR UPDATE` para abrir TABLE, desativar ou mudar estado da comanda de mesa, inclusive quitar e cancelar. Para alvo por comanda, descobrir table_id por leitura local sem lock e reconferir vínculo ao travar a comanda. Na abertura reler atividade e consultar ocupação após obter a mesa. Índice parcial como segunda defesa. Traduzir colisão de uq_active_table_order após rollback em TABLE_IN_USE. COUNTER dispensa mesa.
4. `customer_order FOR UPDATE` para todo comando sobre comanda existente, inclusive envio. Envio não precisa da mesa e nunca tenta travá-la depois. Abertura insere nova raiz. Conferir versão após espera. Serializar subtotal, inserção de lotes e pagamento pela raiz. Cancelamento vazio verifica inexistência de linhas e pagamentos. Não usar só a leitura prévia do caixa.
5. No envio, travar em conjuntos `product FOR SHARE` → `category FOR SHARE` → `product_variant FOR SHARE`, cada conjunto por UUID crescente, sem intercalar produtos e categorias. Reler vínculos e preço estabilizados conforme CD-003. Em quitação de COUNTER somar snapshots por SELECT sem travar itens sob o lock da comanda. Na de TABLE, estabilizar os `order_item` da comanda em ordem de UUID com FOR UPDATE somente dos itens, recalcular total e pendências depois da espera. Para preparo e entrega basta o lock do próprio item. Atualização condicional por tenant, ID, revisão e origem esperada, sem voltar à comanda. Zero linhas exige distinguir ausência, revisão vencida e transição inválida.
6. Persistir mudanças, eventos e resposta da reserva antes do commit. Emitir sucesso só depois. Falha em qualquer etapa desfaz tudo, inclusive a reserva. Conflito conhecido da unicidade de pagamento protege contra segunda quitação, 409 INVALID_TRANSITION. Não mapear erro SQL desconhecido como duplicata. Timeout de lock ou deadlock abortado implica rollback, 503 recuperável e repetição com a mesma chave.

A ordem evita ciclos entre os fluxos descritos. Em particular, quem espera pela mesa ainda não detém a comanda e quem avança produção nunca espera pelo caixa. Duas chaves para o mesmo comando não garantem replay entre si. Revisão e unicidades protegem a mesma raiz. Aberturas independentes de balcão com rótulos iguais são legítimas.

**Auditoria.** Reutilizar audit_event somente de acréscimo, com tenant, ator real, papel congelado, instante, ação, tipo e UUID alvo, correlação de servidor e motivo apenas nas decisões motivadas. Uma ação por mudança explícita, mais uma pela exceção quando houver. Quitação direta registra o estado inicial e final sem evento separado de solicitação.

| Alvo | Eventos e conteúdo permitido em changes |
| --- | --- |
| CUSTOMER_ORDER | ORDER_OPENED, BILL_REQUESTED, ORDER_REOPENED, EMPTY_ORDER_CANCELLED e ORDER_CLOSED. Tipo de atendimento, mesa se houver, estado e revisão antes/depois quando aplicáveis. Motivo obrigatório no cancelamento |
| ORDER_BATCH | BATCH_SENT com orderId, contagem de linhas, total do lote e revisões da comanda |
| ORDER_ITEM | ITEM_STARTED, ITEM_READY, ITEM_DELIVERED com batchId, estágio e revisão anterior e nova |
| CUSTOMER_ORDER | CLOSING_OVERRIDDEN com motivo obrigatório, IDs dos itens pendentes e correlação do pagamento |
| PAYMENT | PAYMENT_CONFIRMED com orderId, método e os três valores, correlacionado ao fechamento |

Sem evento em consulta, recusa, replay ou rollback. Preservar TABLE_DEACTIVATED na desativação efetiva. Não registrar nome do cliente, notas, corpos, chaves, hashes, credenciais, tickets, cookies ou tokens em logs ou auditoria. Motivo fica no campo próprio de auditoria, fora de logs.

## Experiência em pt-BR

- **Conta nas três telas.** Nome da unidade, nome do usuário, perfil traduzido, “Alterar senha”, “Sair” com confirmação e aviso de pendências locais e “← Voltar à gestão” para G.
- **Revisão do carrinho.** Usar ids em /orders/products após PRICE_CHANGED e na restauração de rascunhos. Em STALE_VERSION de SEND_BATCH preservar linhas não enviadas, recarregar comanda e pedir revisão antes de enviar com versão atual e nova chave.
- **Salão, primeiro em 360 px.** Mapa em cartões ou lista com “Todas”, “Livres”, “Ocupadas”, “Fechando” e aba “Balcão”. Abrir mesa livre com confirmação ou informar “Nome ou senha de retirada”. Exibir número da comanda, situação, consumo e ações permitidas. Selecionar categoria e produto, ajustar quantidade e observação por linha, revisar total estimado, enviar e solicitar conta ou reabrir. Listas paginadas precisam alcançar a última opção. Para S, “Encerrar sem consumo” com identificação, motivo e confirmação em ambos os tipos.
- **Carrinho recuperável.** Guardar em armazenamento local da aba que sobreviva à recarga (sessionStorage), separado por conta, unidade e comanda autenticadas. Salvar somente linhas, nomes de produtos, preços vistos, observações e revisão. Antes do POST guardar a intenção de envio congelada com chave, alvo e corpo. Distinguir rascunho, “Aguardando confirmação” e “Enviado”. Recuperar após recarga apenas para a mesma identidade autorizada. Remover rascunho confirmado ou descartado e limpar dados locais no logout explícito. Avisar sobre pendências antes de sair ou fechar a aba. Não persistir credenciais. Se armazenamento falhar, avisar antes do envio sobre perda de recuperação.
- **Rede e disputa.** Mostrar conexão e hora da última leitura válida. Em todo POST persistir na aba a intenção pendente por conta, unidade e operação antes de enviar, impedir clique duplo e manter a mesma intenção enquanto o resultado for incerto, inclusive abertura e pagamento. Permitir “Verificar envio” ou “Verificar pagamento” repetindo exatamente a requisição original. Limpar a intenção após resposta definitiva. Disponibilizar pendências mesmo que a comanda tenha saído da lista ativa. Sem confirmação otimista nem fila de envio offline. Após erro definitivo de preço, preservar linhas, buscar novamente os produtos, mostrar preço anterior, atual e novo total, pedir confirmação explícita e usar nova chave. Indisponível exige remover ou substituir. Em STALE_VERSION recarregar e revisar sem mesclar ou reenviar automaticamente. Atualizar projeções após sucesso ou replay, sem aplicar resposta antiga sobre leitura mais nova.
- **Cozinha.** Cartões de alto contraste com texto grande, identificação e número, destino, tempo decorrido desde envio, quantidade, produto e observações em destaque. Filtros “Todos”, “Cozinha” e “Bar”. Mostrar “Iniciar preparo” ou “Marcar como pronto”. Área “Prontos” no salão permite “Marcar como entregue” inclusive para balcão pago e mesa liberada. Em conflito atualizar a linha e informar a mudança.
- **Atualização.** Carregar ao abrir, consultar a cada 5 s enquanto visível e ao retomar, com botão “Atualizar”. Aplicar ao KDS, prontos, ocupação e caixa ativo, preservando edição local. Uma consulta em voo por visão, descartar respostas ultrapassadas por filtro, página ou comando. Exibir “Última atualização”, indicar falha mantendo dados sinalizados como desatualizados e oferecer nova tentativa. Parar em 401/403 ou desmontagem. Sem alertas de eventos.
- **Caixa.** Lista de mesas e balcões ativos e detalhe lado a lado em tablet/desktop quando couber, em coluna a 360 px. Mostrar linhas, quantidades, unitários, totais, produção, subtotal e valor exato somente leitura. Seleção explícita entre “Dinheiro”, “Pix”, “Cartão de crédito” e “Cartão de débito”. Confirmar identificação, método e valor recebido manualmente. Sem pré-selecionar exceção. Mostrar pendências de mesa e apenas para G oferecer “Fechar com preparo pendente” com motivo. Em mudança durante a confirmação, exigir revisão. Após sucesso mostrar comprovante em tela com valor e método, retirar da lista e atualizar ocupação.
- **Acessibilidade.** Sem rolagem horizontal, textos longos quebráveis, ações de pelo menos 44 × 44 px, estados por texto além da cor. Formatar reais sem ponto flutuante. Cobrir carregamento, vazio e erro. Diálogos rotulados com teclado, foco inicial, contenção, Escape antes de enviar e retorno ao acionador. Focar primeiro erro associado. Anunciar sucesso por toast acessível só após confirmação. Polling não rouba foco nem anuncia toda a lista a cada ciclo.

## Consultas e contenção

- Projetar mesas por LEFT JOIN com a comanda ativa e filtros no banco. Para caixa, paginar comandas antes de agregar linhas da página, sem multiplicar valores por joins com pagamentos. Detalhe e subtotal devem corresponder à mesma revisão, por consulta única ou snapshot consistente de leitura. Nunca somar apenas linhas da página visível. Usar joins compostos até o atendimento na fila, sem hidratar entidades por linha.
- Avaliar índices por tenant em customer_order (opened_at, id) parcial para ativos, order_batch (order_id, sent_at, id), order_item (batch_id, id) e parciais de produção por destino e de prontos por ready_at, id. sent_at pertence ao lote. Medir ordenação da fila entre lotes, inclusive sem filtro, antes de adicionar índices. Verificar planos com muitos pedidos fechados e poucos itens ainda em preparo. Índices de produção aumentam custo de cada avanço.
- Contagem exata e filtro residual podem percorrer O(N) linhas locais. Para F itens na fila, ordenação completa pode custar O(F log F). Detalhe e quitação percorrem M itens, com até O(M log M) para ordenar locks. Envio processa L linhas, ordena D produtos distintos em O(D log D) e pode ler M itens para validar o limite. Medir esperas do caixa sobre preparo e da desativação de unidade sobre os comandos. Sem lock exclusivo por restaurante.
- Orçamento por coleção além de autenticação e validação do filtro, uma consulta de página, uma contagem e no máximo uma agregação em lote. Detalhe em até duas consultas. Envio busca produtos, categorias e variações em três leituras de conjuntos, com inserções agrupadas. Medir custo do polling por tela visível e tamanho de respostas. Sem consulta por item.

## Critérios de aceite da implementação

Usar PostgreSQL 17 real via Testcontainers com Flyway, Hibernate e Spring Security. Coordenar corridas com transações independentes e barreiras observáveis, verificar commit em terceira conexão e repetir nas duas ordens relevantes. Não usar sleeps como prova de concorrência.

| ID | Prova e resultado esperado |
| --- | --- |
| 01 | Migrar do zero e de V3 populada, reiniciar com validate e preservar equipe, catálogo e auditoria. SQL direto rejeita tenant nulo, referências cruzadas inclusive autor e par produto/variação incoerente, tipo/mesa/rótulo incompatíveis, duas ativas na mesma mesa, snapshots alterados, estágio sem instantes, total inválido e segundo pagamento |
| 02 | Parametrizar todos os pares em Spring e BFF para os seis perfis. Confirmar 401, troca pendente, 403 por grupo e por override, 404 A↔B em IDs e filtros com chave nova, isolamento de listas, contagens e replay. ADMIN sem operação e WAITER sem pagamento mesmo com configuração ligada. Manter gestão protegida |
| 03 | Testar origem, mídia, excesso de tamanho, chave ausente, duplicada ou inválida, JSON residual, duplicatas inclusive nas linhas, preço numérico ou escala extra, revisão fracionária, tenant e total injetados, query repetida, cookies, no-store, erros sanitizados e preservação da chave pelo BFF |
| 04 | Duas aberturas TABLE com chaves diferentes dão um 201 e um 409. Abertura contra desativação nunca deixa mesa inativa ocupada. PATCH falha em OPEN e CLOSING, funciona após liberação. Conferir mapa, solicitação, bloqueio de lote, reabertura e cancelamento motivado por S nos dois tipos (CLOSING vazio apenas como estado defensivo). Negar cancelamento com consumo |
| 05 | Enviar 1 e 50 linhas, produtos repetidos com notas distintas e destinos diferentes. Rejeitar 0 e 51 linhas, quantidades 0 e 1000. Testar 0.01, preço máximo × 999, limite acumulado e centavos exatos. Disputar envio com edição de preço e desativação de produto ou categoria. Ou snapshot anterior íntegro ou recusa integral. Confirmar novo preço e preservar histórico após edição |
| 06 | Para cada POST repetir em paralelo e após perda de resposta, inclusive depois de fechar. Mesmo status, IDs e corpo, um único efeito. Mesma chave com outro alvo, ordem de linhas, revisão, valor ou motivo dá 409. Verificar independência por ator, operação e loja. Forçar rollback e reutilizar chave. Revogar sessão durante espera e retirar privilégio de exceção antes de replay. Nenhuma resposta protegida indevida |
| 07 | Dois operadores no mesmo estágio geram um sucesso e um 409. Testar saltos, regressões e entrega duplicada. Conferir filtro, ordenação, instante e autor reais, ausência de informação financeira no KDS em rede e tela. READY sai da fila e aparece em Prontos, DELIVERED desaparece |
| 08 | Executar demonstração da mesa de R$ 30,00. Recusar em PENDING e IN_PROGRESS. Quitar em READY sem exigir entrega. Repetir com exceção de G, rejeitar motivo vazio e exceção desnecessária. Reocupar a mesa e concluir itens antigos pelo número correto. Conferir liberação imediata e eventos correlacionados |
| 09 | Abrir dois balcões B12. Quitar um antes do preparo, verificar CLOSED fora do caixa e ainda presente no KDS. Avançar até entrega sem afetar o outro. Testar quatro métodos, valor menor, maior, zero, vazio, sem taxa com preferência ativa e troco sempre zero |
| 10 | Disputar pagamento com outro pagamento de chave distinta, envio, reabertura e último avanço a READY. Nunca cobrar subtotal antigo após lote vencedor, aceitar lote após fechamento ou duplicar receita. Disputar cancelamento vazio com envio. Verificar progresso de comandas independentes, inclusive em outra loja, e ausência de ciclos nas corridas |
| 11 | Falhar auditoria após lote, exceção e pagamento e falhar persistência do resultado. Conferir rollback de revisão, ocupação, itens, pagamento, eventos e reserva. Validar histórico imutável, atores distintos, motivos e ausência de segredos em logs e auditoria |
| 12 | Vitest e Playwright em 360 px, tablet e desktop com sessões distintas. Conferir destinos e /inicio, status HTTP inicial antes do streaming, teclado e foco, restauração isolada de rascunho, perda de resposta, reconfirmação, resposta obsoleta do polling, falha e recuperação, atualização manual e automática em até um ciclo mais latência normal |
| 13 | Comparar 1 e 100 registros por página e 1 e 50 linhas por envio sem N+1. Registrar volumes, planos EXPLAIN ANALYZE, contagens, latências, duração e espera dos locks. Executar unitários de cálculo, políticas e transições, integrações, regressões CD-001 a CD-003 com novos destinos, lint, tipos, builds e CI |

## Decisões em aberto e limites

A retenção de resultados de idempotência além da demonstração e a transição de eventuais pagamentos históricos sem turno continuam abertas. Nenhuma rotina de expurgo ou migração histórica neste slice.

- CD-005 fica com eventos após commit, SSE, tickets, alertas e reconexão. Sem WebSocket.
- CD-006 fica com pizzas, tamanhos, sabores, bordas e adicionais.
- CD-007 fica com cash_register_shift, fundo, sangria, suprimento, conferência, serviço de 10% ou outro percentual, divisão por pessoas, parciais, mistos, troco, recebimento pelo garçom e impressão 80 mm/A4.
- CD-008 fica com transferência de mesa e cancelamento de itens enviados. CD-009 fica com dashboard financeiro e relatórios por dia operacional.
- Réplica única online. Sem outbox, worker de publicação, Kafka, operação totalmente offline, desconto manual, cortesia, integração fiscal, TEF ou drivers de impressão.

~~~~~~

## docs/slices/CD-005.md

~~~~~~md
# CD-005 — Tempo real em réplica única via SSE

**Aprovada com ressalvas incorporadas. Implementação autorizada.** A base é o [CD-004](CD-004.md) com o [Design System](../DESIGN_SYSTEM.md) em 1604ac2. Aplicam-se [AGENTS.md](../../AGENTS.md), [arquitetura](../ARCHITECTURE.md), [domínio](../DOMAIN_AND_RULES.md) e [roadmap](../SLICES.md). Os critérios orientam a verificação.

**Resultado esperado.** Em três dispositivos, o garçom envia um lote, a cozinha percebe a chegada e o caixa acompanha o consumo sem atualização manual. Se o canal cair, a operação continua via REST enquanto houver rede. PostgreSQL permanece a fonte de verdade. Um sinal invalida uma leitura. Só a resposta definitiva do comando ou de seu replay confirma envio ou pagamento.

## Responsabilidades

| Fronteira | Responsabilidade no CD-005 |
| --- | --- |
| Next.js e BFF | Emitir pedido autenticado de ticket, resolver endereço público em execução e manter REST no BFF. Coordenar um stream por estação montada na aba, compartilhado pelas visões |
| identity | Reutilizar Security, Tokens e a expiração verificada da conta. Autorizar emissão e consumo, derivar canais, sinalizar revogação de conta |
| tenant | Sinalizar desativação da unidade e acionar identity nas alterações de equipe que invalidam sessões |
| ordering | Emitir mudanças efetivas de mesa, comanda, lote e item, inclusive entrega e fechamento coordenado por billing |
| kitchen | Manter filtros e transições sobre os itens originais. Definir projeção permitida para preparo, sem emitir novamente a transição de ordering |
| billing | Emitir confirmação do pagamento na mesma transação do fechamento |
| Infraestrutura técnica em shared | Registro local de tickets e conexões, entrega SSE, limites, expiração e limpeza. Receber referências imutáveis e permissões já decididas pelos módulos |
| catalog, audit e reporting | Sem novas responsabilidades. Preservar snapshots e auditoria transacional. Não usar registros de auditoria como mensagens |

Sem nova entidade de negócio, dependência entre repositórios ou mudança nas permissões de comandos. Gestão produz sinais de mesa e revogações, sem assinar stream em /gestao.

## Fronteira HTTP

### Emissão

1. Navegador envia `POST /api/events/tickets` sem corpo, query ou chave de idempotência. BFF aceita apenas Origin único e exatamente igual a `APP_ORIGIN` (esquema, host e porta). Ausente, null ou diferente resulta em 403 INVALID_ORIGIN. Ler somente a sessão de `cd_session` HttpOnly, SameSite=Lax, Path=/, Secure em produção. Nunca aceitar Bearer do navegador como substituto.
2. BFF chama `POST /events/tickets` em `API_URL` com Bearer montado no servidor, sem corpo, repasse de cookies, redirects ou CORS público. Spring autentica como nas demais rotas. Sessão ausente, expirada ou revogada dá 401 INVALID_SESSION. Conta autenticada com mustChangePassword=true recebe 403 PASSWORD_CHANGE_REQUIRED antes de conferir perfil. ADMIN sem pendência recebe 403 FORBIDDEN. Somente OWNER, MANAGER, WAITER, CASHIER e KITCHEN ativos com unidade ativa recebem ticket.
3. Spring retorna **201** com exatamente `{ ticket, expiresAt }`. Gerar 32 bytes por gerador criptograficamente seguro, base64url canônico sem padding (43 caracteres), opaco e distinto por emissão. Inserção atômica sem sobrescrever em colisão. Guardar em memória pelo resumo SHA-256 do ticket, com actorId, tenantId, role, authVersion, jwtExpiresAt, canais e expiresAt. Vencimento UTC ISO 8601 no menor entre agora + 30 s e o exp verificado do JWT. Não guardar o JWT.
4. BFF valida a resposta e devolve **201** com exatamente `{ ticket, streamUrl, expiresAt }`. streamUrl é URL absoluta terminada em `/events/stream`, sem query. Resolver no servidor a cada requisição por `PUBLIC_API_URL`, origem HTTPS pública configurada, sem credenciais, caminho extra, query ou fragmento. Independentemente de NODE_ENV, inclusive em next start, admitir HTTP só em localhost, 127.0.0.1 ou [::1]. Somente na ausência de PUBLIC_API_URL permitir fallback se APP_ORIGIN e API_URL forem ambas loopback. Nos demais casos de ausência ou configuração inválida responder 503 UNAVAILABLE antes da emissão. Nunca inferir do Host, de parâmetros ou de `NEXT_PUBLIC_*`.

Nos dois POST rejeitar corpo inclusive JSON vazio e query com 400 VALIDATION_ERROR. Aplicar `Cache-Control: private, no-store` em sucessos e erros das três rotas. Preservar envelope code e message em pt-BR para a mensagem, 404 para rota desconhecida, 405 para método indevido e 503 para indisponibilidade. No BFF mapear 429 EVENT_LIMIT_REACHED e repassar Retry-After inteiro positivo validado preservando cd_session. Somente 401 de sessão no BFF limpa cookie. Não cachear nem persistir no cliente. Cada tentativa de reconexão solicita uma emissão independente.

### Assinatura direta

- Criar EventSource com `streamUrl` e um único parâmetro `ticket` codificado, withCredentials=false. Nenhum endpoint de stream no Next.js. Em Spring Security isolar exatamente `GET /events/stream` do filtro Bearer, manter negação por padrão e tratar redispatch assíncrono apenas da requisição já admitida. Nenhum cookie, JWT ou cabeçalho alternativo autentica esse GET.
- Exigir Origin igual a APP_ORIGIN antes de consumir. Recusar origem ausente, null, múltipla ou divergente com 403 sem permitir leitura cross-origin. Somente nesse caminho permitir CORS para GET, `Access-Control-Allow-Origin` com a origem exata e `Vary: Origin`, inclusive em erros para origem válida. Sem wildcard, Access-Control-Allow-Credentials ou cabeçalhos customizados necessários. Eventual preflight apenas verifica GET para essa origem, sem consumir ou assinar.
- Rejeitar parâmetros extras ou duplicados com 400. Ticket ausente, malformado, desconhecido, vencido, já usado ou revogado dá o mesmo 401 INVALID_SESSION. Remover atomicamente a entrada antes de revalidar. Um único vencedor inclusive em requisições simultâneas. Falha posterior também queima o ticket.
- Revalidar no banco conta e unidade ativas, vínculo, papel, auth_version, ausência de troca obrigatória e canais atuais. Conferir relógio do servidor contra ambos os vencimentos após esperas. Divergência dá 401 antes de montar a resposta SSE. Falha de banco dá 503. O prazo do ticket vale só até a admissão.
- Sucesso **200** com `Content-Type: text/event-stream`, `Cache-Control: private, no-store` e `X-Accel-Buffering: no`. UTF-8, cada quadro termina em linha em branco, flush imediato. Enviar `event: heartbeat` com `data: {}` ao abrir e a cada 15 s, observável pelo JS. Sinais de negócio usam `event: change` e uma linha data com JSON. Sem histórico, campo SSE id, cursor ou retomada por Last-Event-ID. Após iniciar a resposta, encerrar em falha sem anexar JSON de erro.
- Nunca registrar query string, URL completa do stream, ticket, resumo, cookie ou token. Usar somente caminho, status, duração e motivo categórico em aplicação, servidor HTTP, proxy, APM e evidências de teste. Suprimir captura de corpos de emissão, exceções com URL, traces e HAR sensíveis. Erros nunca ecoam entrada. Bloquear piloto se a borda não puder ocultar a query.

## Publicação e autorização

Publicar eventos internos imutáveis dentro da transação de negócio após mudança efetiva. Usar `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)` sem fallback fora de transação. Nenhum aviso em leitura, recusa, rollback ou replay idempotente. O listener seleciona destinatários locais e enfileira sem bloquear em rede, acessar entidades lazy ou consultar o banco por destinatário. Isolar falhas por conexão e conter exceções de entrega para preservar a resposta e o resultado idempotente já confirmados.

**Canais derivados no servidor.** S = salão, K = preparo, C = caixa. Primeiro restringir por tenantId interno do comando, depois pela interseção com os canais do ticket. Nunca aceitar tenant, perfil, filtro ou canais na assinatura.

| Perfil | S | K | C |
| --- | --- | --- | --- |
| OWNER e MANAGER | sim | sim | sim |
| WAITER | sim | — | — |
| KITCHEN | — | sim | — |
| CASHIER | — | — | sim |
| ADMIN | — | — | — |

Uma entrega por conexão e eventId mesmo com vários canais. OWNER e MANAGER recebem a união por perfil porque o POST é vazio. Em /cozinha processar apenas sinais K e consultar só a fila mesmo para gestores. Nenhum sinal leva valores financeiros. A exclusão de **tipos** financeiros para o perfil KITCHEN ocorre no servidor.

Cada change contém exatamente `eventId` (UUID novo por sinal), `type`, `occurredAt` (instante UTC ISO 8601 da mudança) e os campos abaixo. IDs de recursos são UUIDs. Não enviar tenantId, ator, cliente, rótulo, observações, preços, totais, método, paymentId, motivo ou situação financeira. Usar DTOs de saída com lista fechada.

| type | Canais | Campos adicionais | Leituras afetadas |
| --- | --- | --- | --- |
| ORDER_OPENED | S, C | orderId | Mapa, balcões e ativos |
| ORDER_BATCH_SENT | S, K, C | orderId, batchId, items | Consumo, listas de comandas e fila |
| ITEM_STARTED | S, K, C | orderId, itemId, destination | Consumo e fila |
| ITEM_READY | S, K, C | orderId, itemId, destination | Consumo, fila e Prontos |
| ITEM_DELIVERED | S, C | orderId, itemId, destination | Consumo e Prontos |
| BILL_REQUESTED, ORDER_REOPENED | S, C | orderId | Mapa, listas e consumo |
| EMPTY_ORDER_CANCELLED | S, C | orderId | Mapa, listas e consumo |
| PAYMENT_CONFIRMED | C | orderId | Ativos e consumo |
| ORDER_CLOSED | S, C | orderId | Mapa, listas e consumo |
| TABLE_CREATED, TABLE_ACTIVATED, TABLE_DEACTIVATED, TABLE_UPDATED | S | tableId | Mapa quando mudar a projeção de mesas ativas |
| TABLE_LABEL_CHANGED | S, C | tableId | Mapa se ativa, listas, consumo e Prontos |
| QUEUE_LABEL_CHANGED | K | Nenhum | Reler identificação na fila de preparo |

items traz apenas pares itemId e destination (KITCHEN ou BAR do snapshot), 1–50 por lote, uma referência por linha independentemente da quantidade. O evento de transporte ORDER_BATCH_SENT corresponde à auditoria BATCH_SENT sem alterar seu nome. Quitação sempre produz PAYMENT_CONFIRMED e ORDER_CLOSED distintos no mesmo commit, inclusive com exceção, sem BILL_REQUESTED implícito. Nunca remover produção ou prontos por pagamento.

Para renomeação emitir TABLE_LABEL_CHANGED em vez de TABLE_UPDATED mesmo se também mudar capacidade. Emitir também QUEUE_LABEL_CHANGED com eventId próprio, sem referência à mesa, somente se houver item local PENDING ou IN_PROGRESS associado, verificado em uma consulta de existência na transação. Um lote concorrente também invalida a fila. Uma mesa livre ou inativa pode identificar produção antiga após fechamento excepcional. Por isso o sinal para K invalida apenas identificação na fila, sem transmitir ocupação, status ou dados de gestão. Como os cartões não trazem tableId, reler a página sem tentar correlacionar pelo rótulo. Ativação e desativação isoladas ficam fora de K.

## Admissão, revogação e recursos

**Corrida entre abertura e revogação.** Na emissão e no consumo usar transação curta na ordem do CD-004, tenant FOR SHARE e depois conta FOR SHARE, relendo a identidade estabilizada. Publicar o ticket no registro ou reservar conexão em estado pendente antes de liberar esses locks. Compensar em rollback. Nenhum byte ou envio à conexão pendente. Depois do commit da admissão, ativar somente se a mesma entrada ainda estiver presente, válida e não revogada. Se removida antes da ativação, responder 401. Não reinserir em callback tardio. Se a revogação vencer os locks, a releitura já recusa. Se perder, encontra inclusive as reservas pendentes. Não manter transação durante o stream nem entrar no banco segurando o registro local.

**Revogação síncrona após commit**, prioritária e independente da fila de entrega. Mover logout e change-password para transações de identity com publicação interna apenas se updated == 1. No logout, troca/redefinição de senha, alteração efetiva de papel ou e-mail ou desativação da conta, invalidar tickets e todas as conexões da conta com versão anterior à recém-gravada. Não atingir login novo por callback atrasado. Na desativação de unidade invalidar todas as sessões anteriores da loja, inclusive pendentes. Capturar sob lock exclusivo da unidade a geração local de conexões a invalidar (marco monotônico de registros já admitidos), aplicar o corte só após commit. Reativação não revive credenciais e o corte não atinge novas admissões. Rollback preserva as conexões.

Ao atingir jwtExpiresAt executar encerramento agendado individual, sem esperar heartbeat ou timeout. Conferir também antes de cada envio. Marcar inativa, remover dos índices, descartar fila e iniciar fechamento imediatamente. Nenhum novo envio após o corte. Bytes já entregues ao transporte não podem ser recolhidos. Não depender da leitura de um último evento pelo navegador.

**Valores iniciais propostos para validação**, configuráveis e finitos.

| Recurso | Limite e reação |
| --- | --- |
| Tickets vivos | 8 por conta, 256 por unidade, 4096 no processo. Limpeza a cada 5 s e verificação no acesso |
| Conexões, incluindo reservas | 6 por conta, 64 por unidade, 256 globais. Conferir e reservar atomicamente. Excesso de tickets ou conexões dá 429 EVENT_LIMIT_REACHED antes da admissão, Retry-After de 5 s quando observável |
| Saída | Até 16 quadros de até 8 KiB por conexão, um escritor serial por conexão, até 32 escritas simultâneas no processo, no máximo uma tarefa por conexão. Fila cheia, rejeição ou escrita bloqueada por 5 s encerra o cliente afetado |
| Duração | Timeout assíncrono de até 30 min ou expiração do JWT, o que vier antes. Rotação normal usa novo ticket. Cancelar tarefas e liberar referências em toda saída |

Usar Servlet Async e WriteListener não bloqueante, com prazo de 5 s sem progresso e teste TCP bruto. Preservar timeout REST global ≥ 10 s. Tratar ASYNC e ERROR em Security e Errors sem JSON após commit do stream. Limitar também escrita no transporte e testar socket que não lê. Um temporizador que apenas chama complete enquanto send está bloqueado não prova liberação. Desregistrar sem esperar pelo escritor, limitar recursos em encerramento até liberação real e tratar callbacks de erro, timeout, conclusão e desconexão de modo idempotente pelo ID único da conexão. Não decrementar contadores duas vezes nem remover a sucessora.

Índices locais por ticket, unidade e conta permitem consumo O(1) médio, distribuição O(conexões da loja) e revogação proporcional às entradas afetadas. Varredura O(tickets vivos e vencidos ainda registrados), sem reter chaves vazias. O teto bruto das filas é 32 MiB sem contar objetos, buffers e sockets. Medir heap e ajustar limites ao contêiner antes do piloto. Não há polling de publicação, leitura por heartbeat ou lock exclusivo de loja para distribuir.

## Cliente e reconciliação

Evoluir `src/operations/live.tsx` e `workstation.tsx`. Separar o estado da conexão compartilhada da validade de cada leitura em useView. O intervalo de 5 s do CD-004 e do Design System passa a ser contingência para visões operacionais visíveis. Catálogo e revalidação do carrinho mantêm os gatilhos próprios. Não incrementar o epoch global de toda a estação a cada sinal.

| Estado | Comportamento |
| --- | --- |
| Conectando | Iniciar REST e emissão em paralelo ao montar. Renderizar assim que houver dados. Manter contingência enquanto aguarda, com prazo de 10 s por tentativa de emissão ou abertura |
| Conectado | Em open invalidar todas as visões operacionais ativas, inclusive se a primeira leitura estiver em voo. Suspender o intervalo de 5 s. Exigir heartbeat inicial em até 10 s e depois no máximo 35 s de silêncio entre heartbeats |
| Reconectando | Em error, prazo excedido ou quadro inválido chamar close imediatamente, neutralizar callbacks antigos e descartar ticket. Reconciliar via REST imediatamente na primeira falha ou na queda de um canal conectado. Enquanto a aba estiver visível, manter o ciclo de 5 s sem leituras extras por falhas sucessivas de reconexão. Uma tentativa de cada vez, sempre com novo ticket após 1, 2, 4, 8, 16 e depois 30 s, com variação aleatória de até 20% e teto de 30 s. Respeitar Retry-After observável. Reiniciar a progressão após heartbeat e reconciliação válidos |
| Desconectado | Sem rede ou após três falhas consecutivas, manter contingência e tentativas limitadas em frequência. Ao recuperar rede antecipar uma tentativa se não houver outra em curso |
| Acesso interrompido | Em 401 ou 403 observável na emissão ou leitura da estação, fechar canal, cancelar imediatamente timers, tentativas e leituras, ignorar respostas tardias e bloquear ações. Orientar login, troca obrigatória ou acesso negado conforme código. Retomar apenas em contexto autorizado novo |

O [evento de erro de EventSource](https://developer.mozilla.org/en-US/docs/Web/API/EventSource/error_event) é genérico. Não inferir HTTP 401/403 de onerror nem tentar inspecionar a mesma URL com fetch. A leitura imediata pelo BFF distingue sessão revogada de perda do stream. Ticket expirado com sessão ainda válida permite nova emissão. Um 403 contextual de comando, como exceção negada no caixa, conserva o tratamento do CD-004.

- Ao ocultar a aba, pausar consultas e reconexões, fechar o canal e invalidar a geração. Ao voltar à visibilidade, exibir “Conectando”, reconciliar imediatamente e abrir com novo ticket. Em desmontagem, pagehide ou troca de identidade, abortar leituras e emissão, fechar a instância e remover listeners, timers e áudio. Revalidar sessão ao voltar pelo histórico. Não duplicar conexões em remontagem.
- Para cada visão, agregar invalidações por até 150 ms desde a primeira. Manter uma leitura em voo e uma indicação de nova leitura pendente. Se open ou change chegar durante a consulta, inclusive entre páginas, repetir ao terminar. Não declarar o resultado intermediário atualizado. Descartar respostas de filtro, página, seleção, identidade, geração ou comando ultrapassados. Nunca regredir revisões conhecidas da mesma comanda ou item. Mudança de produção incrementa apenas o item. Não ordenar comandos por occurredAt.
- Atualizar detalhe só para o orderId selecionado ou mudança de identificação relevante. Consultar apenas visões montadas, carregar as demais ao abri-las. Corrigir página vazia após remoção. Em listas completas de ativos preservar páginas de 100, descartar ciclo parcial com falha, detectar IDs repetidos ou totais inconsistentes e reagendar leitura. Paginação não oferece snapshot entre páginas. Não fazer GET por cartão.
- Falha REST preserva últimos dados sinalizados como desatualizados, desabilita confirmação insegura e oferece nova tentativa. Repetir apenas a leitura pendente com espera progressiva limitada a 30 s mesmo com SSE saudável. Encerrar ao recuperar. Atualização manual, retorno à aba e sucesso de comando continuam válidos sem evento. Heartbeat nunca dispara REST nem altera horário dos dados.
- Uma queda entre commit e entrega pode perder avisos. Reconexão, retorno e atualização manual recuperam o estado atual. Sem replay nem garantia de ouvir cada alerta. Em falha de distribuição detectada, encerrar streams afetados para forçar reconciliação.

### Interface das estações

**Comum.** Manter um único SyncStatus na topbar, estado textual acessível, “Atualizar” e horário da leitura válida mais antiga das visões operacionais carregadas. Distinguir erro de leitura da saúde do canal. Manter a região de status como irmã do botão de atualização. Anunciar somente mudanças relevantes, sem repetir a lista ou cada tentativa. Reutilizar Button, Badge, Card, Modal, Toast e tokens locais. Contraste de texto comum ≥ 4,5:1, controles ≥ 44 × 44 px, foco visível e teclado. Preservar nó focado por ID estável. Se removido, oferecer próximo controle lógico sem deslocar edição em outro painel.

**Cozinha.** Tema escuro de alto contraste, produto de 28 px, ação de preparo de pelo menos 60 px. Na topbar, botão alternável com aria-pressed, “Ativar som” e “Som ativo”. Iniciar desligado. Criar ou retomar AudioContext só por gesto explícito, sinalizar falha ou suspensão sem prometer som ativo. Sintetizar pulso curto com oscilador e ganho da Web Audio API, sem arquivo externo. Permitir desligar e liberar recursos.

Para ORDER_BATCH_SENT inédito na aba visível, filtrar items pelo destino atual (Todos, Cozinha ou Bar). Um toque por lote compatível com som ativo, inclusive se os novos cartões estiverem em outra página. Indicar quantidade nova em região de status discreta. Marcar por itemId os cartões correspondentes ainda na fila com borda e texto “Novo” por 10 s da chegada, sem flash, salto de página ou foco. Respeitar redução de movimento. Guardar até 512 eventIds recentes por estação por até 2 min, descartar marcações vencidas e limpar destaques ao mudar filtro. Nunca tocar por carga inicial, paginação, troca de filtro, heartbeat, reconciliação, avanço, duplicata recente ou recuperação por polling. O filtro também restringe a consulta /kitchen/items. Não esconder item pago ainda em preparo.

**Salão.** Atualizar /orders/tables, balcões, consumo aberto e /orders/ready-items. Manter GET /orders/ready-items?size=1 inclusive no detalhe, reutilizando a lista na aba Prontos. Invalidar em open, reconexão, ITEM_READY e ITEM_DELIVERED. Usar totalElements no badge “Prontos” da barra inferior mesmo em outra aba do salão. Manter grade em duas, três ou quatro colunas conforme Design System. Preservar busca, seleção, rolagem, cursor, observação, sheet aberto, linhas, preços vistos e intenção congelada por conta, unidade e comanda. Se revisão ou estado inviabilizar envio, informar e exigir revisão sem descartar o rascunho, migrá-lo para nova ocupação ou reenviar.

**Caixa.** Reconciliar /orders e /orders/{orderId} preservando busca e seleção por UUID. Durante confirmação, invalidar imediatamente a leitura afetada e bloquear Confirmar sincronamente em T=0 ms antes da agregação de 150 ms e enquanto pendente. Comparar com o snapshot congelado, inclusive revisão dos itens, pendências, estado e valor. Manter outdated se mudou, ficou indisponível ou saiu dos ativos. Exigir retorno e nova confirmação em mudança efetiva. Não substituir silenciosamente valor, método ou motivo. Manter “Verificar pagamento” se resultado incerto, inclusive após ORDER_CLOSED.

## Ambiente e checklist antes do piloto

Validar APP_ORIGIN no boot do Spring como http(s)://host[:port] sem barra final, caminho ou wildcard. Injetar no Compose e ApiFixture.java e definir a origem **antes** de subir o Compose, inclusive em iniciar.ps1 -SomenteBackend, e passá-la igualmente a Spring e Next. Manter bind local 127.0.0.1, healthcheck e segredos atuais. No iniciar.ps1 padrão usar http://localhost:3100 e API_URL em http://127.0.0.1 na CD_API_PORT ou 8180. No testar-e2e.ps1 alinhar com playwright.config.ts, APP_ORIGIN em http://localhost na CD_WEB_PORT efêmera (3100 em desenvolvimento), API_URL na CD_API_PORT sorteada. Isolar PUBLIC_API_URL herdada e restaurar ambiente ao fim. Mesmo build deve funcionar em duas execuções com portas diferentes.

- [ ] Medir idle timeout do proxy Railway, RSS e heap sob carga e recuperação após queda silenciosa de rede móvel.
- [ ] Vercel e Railway com APP_ORIGIN exata do frontend HTTPS. Vercel com API_URL servidor e PUBLIC_API_URL pública HTTPS do Railway. Confirmar em rede apenas o stream direto, sem redirect, origem de preview não autorizada e política connect-src compatível se presente.
- [ ] Uma réplica efetiva inclusive na troca de versão. Testar perda de memória no reinício. Sem afinidade presumida entre instâncias. Conferir limites do contêiner e duração real de conexões.
- [ ] Observar no navegador os headers, primeiro heartbeat e três seguintes espaçados, sem buffering em lote. Confirmar change antes do próximo heartbeat e recusa de origem adversa. Verificar ausência de query e segredos em todos os registros com evidência sanitizada.
- [ ] Interromper apenas SSE, confirmar polling, novo ticket, reconciliação e silêncio do polling após retorno. Exercitar logout remoto e expiração. Registrar tempos, versão, ambiente e resultado antes de liberar piloto.

## Critérios de aceite da implementação

Usar PostgreSQL 17 via Testcontainers, Flyway V1–V4 e Hibernate validate. Testar streaming em servidor HTTP real, com relógio controlado para prazos e barreiras para corridas. Observar banco em conexão independente, quadros e contadores sem armazenar URLs sensíveis.

| ID | Prova objetiva |
| --- | --- |
| 01 | Parametrizar os seis perfis e troca obrigatória no BFF e Spring. Verificar 201, 400, 401, 403, 405, 429, 503, origem, cookie, ausência de corpo/query, contrato fechado, no-store e configuração inválida. Nenhum JWT no JS |
| 02 | Disputar o mesmo ticket em dois GET simultâneos, exatamente um 200 e um 401. Testar limite exato de 30 s, JWT mais curto, duplicação, replay, reinício, vínculo, papel e versão obsoletos. Conferir CORS em sucesso e erro, origem recusada sem consumo, ausência de stream em recusa e sanitização |
| 03 | Exercitar cada linha do catálogo em duas unidades e todos os perfis. Verificar tipos, campos exatos e cardinalidade, inclusive lote misto de 50 linhas, gestor sem duplicação, renomeação, balcão pago e mesa reutilizada. Zero eventos de outra loja ou financeiros para KITCHEN. Usar sinal permitido subsequente como barreira de observação |
| 04 | Segurar commit, provar ausência de envio antecipado e visibilidade após commit. Forçar rollback de auditoria e idempotência, repetir comando e simular falha de escrita SSE. Sem aviso em rollback ou replay, uma cobrança e resposta original preservada |
| 05 | Disputar emissão e admissão com cada revogação nas duas ordens, inclusive intervalo entre reserva e ativação. Conferir fechamento iniciado no callback após commit, antes de heartbeat, sem envio posterior. Testar rollback, login novo, reativação, expiração individual e outra loja intacta |
| 06 | Saturar cada cota, bloquear consumidor real, desconectar durante envio, simular timeout e callbacks duplicados. Verificar limpeza de vencidos, contadores e tarefas voltando à base, sem impedir cliente rápido ou comando. Medir heap, fila, escritores ocupados e tempo de fechamento |
| 07 | Vitest com relógio controlado e EventSource instrumentado. Provar close antes de nova emissão, uma tentativa por vez, progressão, silêncio de heartbeat, aba oculta, retorno, parada em 401/403 e desmontagem. Injetar rajada dentro de 150 ms e sinal durante leitura. Uma consulta agregada e uma repetição pendente por visão, sem resposta antiga aplicada |
| 08 | Playwright com **três contextos simultâneos** WAITER, KITCHEN e CASHIER na mesma loja. Com canais saudáveis e sem ação manual, abrir mesa 01, enviar dois cafés de R$ 6 e um sanduíche de R$ 18, observar lote e R$ 30, iniciar, aprontar, conferir badge, entregar, solicitar conta, pagar e verificar liberação. Em rede local estável cada mudança aparece em até 3 s do sucesso. Em 15 s ociosos sem falha, zero GET periódicos das projeções |
| 09 | Nos mesmos contextos cortar somente o canal da cozinha mantendo REST. Observar pelo menos dois ciclos de 5 s e pedido novo em até um ciclo mais latência REST. Restaurar, comprovar ticket distinto, releitura pós-open e fim do intervalo. Derrubar API, recuperar e conferir balcão quitado ainda na fila, sem toque retroativo |
| 10 | Com stream ativo e outro contexto autorizado, desativar a conta do KDS. Observar fechamento em até 2 s em rede local, negativa no BFF e nenhuma nova tentativa ou polling por 35 s após negativa. Repetir para unidade com ADMIN, comprovando isolamento de outra loja e recusa do ticket pendente |
| 11 | Em 360, 820 e 1280 px testar teclado, Escape, foco, contraste, textos extensos e topbar única. Conferir áudio real após gesto e contagem de pulsos por filtro, som bloqueado, duplicatas e destaque textual. Alterar consumo remoto com sacola em edição e modal de pagamento aberto. Preservar rascunho e impedir confirmação obsoleta |
| 12 | Comparar 1 e 100 registros por página, 1 e 50 linhas por lote e múltiplas abas. Registrar consultas, planos EXPLAIN ANALYZE, latências e espera de locks. Preservar orçamento do CD-004 sem N+1. Medir custo de reler todas as páginas de ativos e tráfego em contingência. Executar regressões CD-001–004, Maven Wrapper, lint, tipos, Vitest, builds, Playwright e CI |

## Limites e questões em aberto

Réplica única online. Sem migration Flyway, outbox, worker de publicação, Redis, Kafka, WebSocket, operação totalmente offline ou persistência de eventos. Sem pizzas, tamanhos, sabores, bordas ou adicionais (CD-006), turnos, taxa, parciais, troco, impressão ou recebimento pelo garçom (CD-007), transferência ou cancelamento de item enviado (CD-008), relatórios (CD-009), desconto manual, cortesia, integração fiscal, TEF ou drivers.

Ficam para validação o dimensionamento por loja e memória disponível, os tempos de transporte na infraestrutura real e a suficiência de alertas apenas para chegadas observadas ao vivo. Os números propostos são referências para ensaio, sem promessa de SLA de produção. Aumentar réplicas exige rever consumo único, distribuição e revogação antes de escalar.

~~~~~~

## .github/workflows/ci.yml

~~~~~~yml
name: CD-005
on: [push, pull_request]
permissions:
  contents: read

jobs:
  verify:
    runs-on: ubuntu-latest
    timeout-minutes: 25
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
          cache: maven
      - name: API e PostgreSQL via Testcontainers
        working-directory: comanda-digital-backend
        run: sh mvnw -B clean verify
      - uses: actions/setup-node@v4
        with:
          node-version: '24'
          cache: npm
          cache-dependency-path: comanda-digital-frontend/package-lock.json
      - name: Verificar frontend
        working-directory: comanda-digital-frontend
        run: |
          npm ci
          npm run lint
          npm run typecheck
          npm test
          npm run build
          npx playwright install --with-deps chromium --only-shell
      - name: Ambiente descartável, reinício e jornadas em celular, tablet e desktop
        shell: pwsh
        run: ./testar-e2e.ps1

~~~~~~

## docker-compose.yml

~~~~~~yml
services:
  db:
    image: postgres:17-alpine
    environment:
      POSTGRES_DB: comanda
      POSTGRES_USER: comanda
      POSTGRES_PASSWORD: ${DB_PASSWORD:?Defina DB_PASSWORD}
    volumes:
      - data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD", "pg_isready", "-U", "comanda", "-d", "comanda"]
      interval: 3s
      timeout: 3s
      retries: 20
  api:
    build: ./comanda-digital-backend
    depends_on:
      db:
        condition: service_healthy
    ports:
      - "127.0.0.1:${CD_API_PORT:-8180}:8180"
    environment:
      APP_ORIGIN: ${APP_ORIGIN:-http://localhost:3100}
      DB_URL: jdbc:postgresql://db:5432/comanda
      DB_USER: comanda
      DB_PASSWORD: ${DB_PASSWORD:?Defina DB_PASSWORD}
      JWT_SECRET: ${JWT_SECRET:?Defina JWT_SECRET}
      JWT_TTL_HOURS: ${JWT_TTL_HOURS:-12}
      ADMIN_EMAIL: ${ADMIN_EMAIL:-}
      ADMIN_PASSWORD: ${ADMIN_PASSWORD:-}
volumes:
  data:

~~~~~~

## iniciar.ps1

~~~~~~ps1
#Requires -Version 5.1
param([switch]$SomenteBackend, [switch]$Reinstalar)
$ErrorActionPreference = 'Stop'
$previous = @{}
$apiPort = if ($env:CD_API_PORT) { [int]$env:CD_API_PORT } else { 8180 }
Push-Location $PSScriptRoot
try {
    $previous['APP_ORIGIN'] = $env:APP_ORIGIN
    $previous['PUBLIC_API_URL'] = $env:PUBLIC_API_URL
    $env:PUBLIC_API_URL = $null
    $env:APP_ORIGIN = if ($SomenteBackend -and $env:CD_WEB_PORT) { "http://localhost:$env:CD_WEB_PORT" } else { 'http://localhost:3100' }
    if (!$SomenteBackend) {
        if (!(Get-Command npm.cmd -ErrorAction SilentlyContinue)) { throw 'Instale Node.js 24 com npm.' }
        $probe = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Any, 3100)
        try {
            if ([Net.Sockets.Socket]::OSSupportsIPv6) {
                $probe = [Net.Sockets.TcpListener]::new([Net.IPAddress]::IPv6Any, 3100)
                $probe.Server.DualMode = $true
            }
            $probe.ExclusiveAddressUse = $true
            $probe.Start()
        } catch { throw 'Porta 3100 indisponivel. Libere a porta ou use -SomenteBackend.' }
        finally { $probe.Stop() }
    }
    if (!(Get-Command docker -ErrorAction SilentlyContinue)) { throw 'Instale o Docker Desktop.' }
    if (!(Test-Path .env) -and (!$env:DB_PASSWORD -or !$env:JWT_SECRET)) {
        throw 'Copie .env.example para .env e configure DB_PASSWORD, JWT_SECRET e o primeiro ADMIN.'
    }
    $configuration = docker compose config --format json
    if ($LASTEXITCODE) { throw 'Confira o Docker Compose e as variaveis em .env.' }
    $settings = (($configuration -join "`n") | ConvertFrom-Json).services.api.environment
    if ($settings.JWT_SECRET -cne $settings.JWT_SECRET.Trim() -or [Text.Encoding]::UTF8.GetByteCount($settings.JWT_SECRET) -lt 32) {
        throw 'JWT_SECRET requer pelo menos 32 bytes UTF-8 e nao aceita espacos nas pontas.'
    }
    $hours = 0
    if (![int]::TryParse($settings.JWT_TTL_HOURS, [ref]$hours) -or $hours -le 0) {
        throw 'Defina JWT_TTL_HOURS como um numero inteiro positivo.'
    }
    if (!$settings.DB_PASSWORD.Trim()) { throw 'Defina DB_PASSWORD.' }
    if ($settings.ADMIN_PASSWORD -and ($settings.ADMIN_PASSWORD.Length -lt 8 -or [Text.Encoding]::UTF8.GetByteCount($settings.ADMIN_PASSWORD) -gt 72)) {
        throw 'ADMIN_PASSWORD requer pelo menos 8 caracteres e no maximo 72 bytes.'
    }
    docker info --format '{{.ServerVersion}}'
    if ($LASTEXITCODE) { throw 'Inicie o Docker Desktop e confira o acesso ao motor.' }
    docker compose up -d --build --wait --wait-timeout 180
    if ($LASTEXITCODE) {
        throw "Banco ou API indisponivel. Confira porta $apiPort, DB_PASSWORD, JWT_SECRET (32 bytes) e ADMIN_EMAIL e ADMIN_PASSWORD no primeiro acesso. Consulte docker compose logs api."
    }
    Write-Host "API pronta em http://localhost:$apiPort/health"
    if (!$SomenteBackend) {
        Set-Location comanda-digital-frontend
        # As credenciais da API nao devem chegar aos processos do npm e do Next.
        foreach ($key in 'DB_PASSWORD','ADMIN_PASSWORD','ADMIN_EMAIL','JWT_SECRET','API_URL') {
            $previous[$key] = [Environment]::GetEnvironmentVariable($key)
            [Environment]::SetEnvironmentVariable($key, $null)
        }
        $env:API_URL = "http://127.0.0.1:$apiPort"
        if ($Reinstalar -or !(Test-Path -LiteralPath node_modules -PathType Container)) {
            npm.cmd ci
            if ($LASTEXITCODE) { throw 'Falha ao instalar dependencias do frontend.' }
        }
        Write-Host 'Acesse http://localhost:3100/login'
        npm.cmd run dev
        if ($LASTEXITCODE) { throw 'Falha no Next.js. Confira a porta 3100 e a versao do Node.js.' }
    }
} finally {
    foreach ($key in $previous.Keys) {
        if ($null -eq $previous[$key]) { Remove-Item -LiteralPath "Env:$key" -ErrorAction SilentlyContinue }
        else { [Environment]::SetEnvironmentVariable($key, $previous[$key]) }
    }
    Pop-Location
}

~~~~~~

## testar-e2e.ps1

~~~~~~ps1
#Requires -Version 7.0
param([switch]$Desenvolvimento)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
$keys = 'DB_PASSWORD','JWT_SECRET','ADMIN_EMAIL','ADMIN_PASSWORD','COMPOSE_PROJECT_NAME','CD_E2E_DEV','CD_API_PORT','CD_WEB_PORT','APP_ORIGIN','PUBLIC_API_URL'
$server = $null
$previous = @{}
foreach ($key in $keys) { $previous[$key] = [Environment]::GetEnvironmentVariable($key) }
$project = 'cd002-test-' + [guid]::NewGuid().ToString('N')
try {
    $env:COMPOSE_PROJECT_NAME = $project
    $api = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback, 0)
    $web = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback, 0)
    try {
        $api.Start()
        $web.Start()
        $env:CD_API_PORT = $api.LocalEndpoint.Port
        $env:CD_WEB_PORT = if ($Desenvolvimento) { 3100 } else { $web.LocalEndpoint.Port }
    } finally {
        $api.Stop()
        $web.Stop()
    }
    $env:APP_ORIGIN = "http://localhost:$env:CD_WEB_PORT"
    $env:PUBLIC_API_URL = $null
    $env:DB_PASSWORD = [guid]::NewGuid().ToString('N')
    $env:JWT_SECRET = [guid]::NewGuid().ToString('N')
    $env:ADMIN_EMAIL = 'admin@example.test'
    $env:ADMIN_PASSWORD = [guid]::NewGuid().ToString('N')
    $env:CD_E2E_DEV = if ($Desenvolvimento) { '1' } else { '0' }
    if ($Desenvolvimento) {
        if (!$IsWindows) { throw 'O modo de desenvolvimento usa npm.cmd e requer Windows.' }
        $server = Start-Process -FilePath "$PSHOME/pwsh.exe" -ArgumentList '-NoProfile','-File','./iniciar.ps1' `
            -WorkingDirectory $PSScriptRoot -WindowStyle Hidden -PassThru `
            -RedirectStandardOutput "$PSScriptRoot/dev-e2e.log" -RedirectStandardError "$PSScriptRoot/dev-e2e-error.log"
        $deadline = [datetime]::UtcNow.AddMinutes(12)
        $ready = $false
        do {
            if ($server.HasExited) { throw 'Falha no iniciar.ps1. Consulte dev-e2e-error.log.' }
            if ([datetime]::UtcNow -gt $deadline) { throw 'Tempo excedido aguardando o Next.js.' }
            Start-Sleep -Seconds 2
            if (!(Select-String -Quiet -Path "$PSScriptRoot/dev-e2e.log" -SimpleMatch 'Acesse http://localhost:3100/login')) { continue }
            try { $ready = (Invoke-WebRequest http://localhost:3100/login -TimeoutSec 30).StatusCode -eq 200 }
            catch { $ready = $false }
        } until ($ready)
    } else {
        & ./iniciar.ps1 -SomenteBackend
    }
    docker compose restart api
    if ($LASTEXITCODE) { throw 'Falha ao reiniciar a API.' }
    docker compose up -d --wait --wait-timeout 180
    if ($LASTEXITCODE) { throw 'Falha na retomada da API.' }
    $count = docker compose exec -T db psql -U comanda -Atc 'select count(*) from user_account'
    if ($count -ne '1') { throw 'Provisionamento incorreto.' }
    Set-Location comanda-digital-frontend
    npm run test:e2e
    if ($LASTEXITCODE) { throw 'Falha no Playwright.' }
} finally {
    if ($server -and !$server.HasExited) {
        # Inclui os processos de npm.cmd, Next e Turbopack no Windows.
        taskkill.exe /PID $server.Id /T /F | Out-Null
        $null = $server.WaitForExit(10000)
    }
    Set-Location $PSScriptRoot
    docker compose -p $project down --volumes

    foreach ($key in $previous.Keys) {
        if ($null -eq $previous[$key]) { Remove-Item -LiteralPath "Env:$key" -ErrorAction SilentlyContinue }
        else { [Environment]::SetEnvironmentVariable($key, $previous[$key]) }
    }
    Pop-Location
}
if ($Desenvolvimento -and (Get-NetTCPConnection -LocalPort 3100 -State Listen -ErrorAction SilentlyContinue)) {
    throw 'A porta 3100 continua ocupada depois da jornada de desenvolvimento.'
}

~~~~~~

## comanda-digital-backend/pom.xml

~~~~~~xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.0.10</version>
    <relativePath/>
  </parent>
  <groupId>br.com.comanda</groupId>
  <artifactId>comanda-digital</artifactId>
  <version>0.1.0</version>
  <properties>
    <java.version>21</java.version>
  </properties>
  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-flyway</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-webmvc-test</artifactId>
      <scope>test</scope>
    </dependency>
    <dependency>
      <groupId>org.flywaydb</groupId>
      <artifactId>flyway-database-postgresql</artifactId>
    </dependency>
    <dependency>
      <groupId>org.postgresql</groupId>
      <artifactId>postgresql</artifactId>
    </dependency>
    <dependency>
      <groupId>com.auth0</groupId>
      <artifactId>java-jwt</artifactId>
      <version>4.4.0</version>
    </dependency>
    <dependency>
      <groupId>org.testcontainers</groupId>
      <artifactId>testcontainers-postgresql</artifactId>
      <scope>test</scope>
    </dependency>
  </dependencies>
  <build>
    <plugins>
      <plugin>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-maven-plugin</artifactId>
      </plugin>
    </plugins>
  </build>
</project>

~~~~~~

## comanda-digital-backend/Dockerfile

~~~~~~comanda-digital-backend/Dockerfile
FROM eclipse-temurin:21-jdk AS build
WORKDIR /build
COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY src src
RUN --mount=type=cache,target=/root/.m2 sh mvnw -B -Dmaven.test.skip=true package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/*.jar api.jar
USER 10001:10001
EXPOSE 8180
HEALTHCHECK --interval=5s --timeout=4s --start-period=60s --retries=12 \
  CMD ["bash","-ec","exec 3<>/dev/tcp/127.0.0.1/8180; printf 'GET /health HTTP/1.0\\r\\nHost: localhost\\r\\n\\r\\n' >&3; read -r protocol status rest <&3; test \"$status\" = 200"]
ENTRYPOINT ["java","-jar","api.jar"]

~~~~~~

## comanda-digital-backend/src/main/resources/application.properties

~~~~~~properties
server.port=${PORT:8180}
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.hikari.connection-timeout=2500
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.open-in-view=false
spring.jpa.properties.hibernate.log_slow_query=0
logging.level.org.hibernate.orm.jdbc.error=OFF
logging.level.org.hibernate.engine.jdbc.spi.SqlExceptionHelper=OFF
spring.flyway.validate-migration-naming=true
spring.mvc.log-request-details=false
server.error.include-message=never
server.error.include-stacktrace=never

~~~~~~

## comanda-digital-backend/src/main/resources/db/migration/V1__identity.sql

~~~~~~sql
CREATE TABLE tenant (
    id uuid PRIMARY KEY,
    name varchar(150) NOT NULL CHECK (btrim(name) <> ''),
    active boolean NOT NULL
);

CREATE TABLE user_account (
    id uuid PRIMARY KEY,
    tenant_id uuid REFERENCES tenant(id),
    name varchar(150) NOT NULL CHECK (btrim(name) <> ''),
    email varchar(254) NOT NULL UNIQUE CHECK (email = lower(btrim(email)) AND email <> ''),
    password_hash varchar(60) NOT NULL,
    role varchar(16) NOT NULL CHECK (role IN ('ADMIN','OWNER','MANAGER','WAITER','CASHIER','KITCHEN')),
    active boolean NOT NULL,
    must_change_password boolean NOT NULL,
    auth_version bigint NOT NULL DEFAULT 0 CHECK (auth_version >= 0),
    CHECK ((role = 'ADMIN') = (tenant_id IS NULL))
);

CREATE INDEX account_by_tenant ON user_account(tenant_id);

~~~~~~

## comanda-digital-backend/src/main/resources/db/migration/V2__tenant_administration.sql

~~~~~~sql
ALTER TABLE tenant
    ADD COLUMN display_name varchar(150),
    ADD COLUMN slug varchar(63),
    ADD COLUMN timezone varchar(100),
    ADD COLUMN created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN updated_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN version bigint NOT NULL DEFAULT 0 CHECK (version >= 0);

UPDATE tenant SET display_name = btrim(name), slug = 'unit-' || id, timezone = 'America/Sao_Paulo';

ALTER TABLE tenant
    ALTER COLUMN display_name SET NOT NULL,
    ALTER COLUMN slug SET NOT NULL,
    ALTER COLUMN timezone SET NOT NULL,
    ADD CHECK (display_name = btrim(display_name) AND display_name <> ''),
    ADD CHECK (btrim(timezone) <> ''),
    ADD CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    ADD CONSTRAINT uq_tenant_slug UNIQUE (slug);
CREATE INDEX tenant_page ON tenant(created_at DESC, id ASC);

ALTER TABLE user_account RENAME CONSTRAINT user_account_email_key TO uq_account_email;
ALTER TABLE user_account ADD UNIQUE (tenant_id, id);

CREATE TABLE tenant_settings (
    tenant_id uuid PRIMARY KEY REFERENCES tenant(id),
    service_fee_percentage numeric(5,2) NOT NULL DEFAULT 10.00 CHECK (service_fee_percentage BETWEEN 0 AND 100),
    pizza_pricing_rule varchar(20) NOT NULL DEFAULT 'HIGHEST_PRICE'
        CHECK (pizza_pricing_rule IN ('HIGHEST_PRICE','AVERAGE_PRICE')),
    allow_waiter_close_order boolean NOT NULL DEFAULT false,
    business_day_start time NOT NULL DEFAULT '05:00',
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0)
);
INSERT INTO tenant_settings (tenant_id) SELECT id FROM tenant;

CREATE TABLE audit_event (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    actor_id uuid NOT NULL REFERENCES user_account(id),
    actor_role varchar(16) NOT NULL CHECK (actor_role IN ('ADMIN','OWNER','MANAGER','WAITER','CASHIER','KITCHEN')),
    occurred_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    action varchar(64) NOT NULL,
    target_type varchar(64) NOT NULL,
    target_id uuid NOT NULL,
    correlation_id uuid NOT NULL,
    reason text,
    changes jsonb NOT NULL CHECK (jsonb_typeof(changes) = 'object')
);
CREATE INDEX audit_history ON audit_event(tenant_id, occurred_at, id);
CREATE INDEX audit_correlation ON audit_event(correlation_id);

CREATE FUNCTION reject_audit_mutation() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'Audit history is append only';
END;
$$;
CREATE TRIGGER audit_append_only BEFORE UPDATE OR DELETE OR TRUNCATE ON audit_event
    FOR EACH STATEMENT EXECUTE FUNCTION reject_audit_mutation();

~~~~~~

## comanda-digital-backend/src/main/resources/db/migration/V3__store_management.sql

~~~~~~sql
ALTER TABLE user_account ADD COLUMN version bigint NOT NULL DEFAULT 0 CHECK (version >= 0);
CREATE INDEX team_page ON user_account (tenant_id, name, id);

CREATE TABLE dining_table (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    label varchar(50) NOT NULL CHECK (btrim(label) <> ''),
    capacity integer NOT NULL CHECK (capacity > 0),
    active boolean NOT NULL DEFAULT true,
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
    created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (tenant_id, id)
);
CREATE UNIQUE INDEX uq_table_label ON dining_table (tenant_id, lower(label));
CREATE INDEX dining_table_page ON dining_table (tenant_id, label, id);

CREATE TABLE category (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    name varchar(150) NOT NULL CHECK (btrim(name) <> ''),
    active boolean NOT NULL DEFAULT true,
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
    created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (tenant_id, id)
);
CREATE UNIQUE INDEX uq_category_name ON category (tenant_id, lower(name));
CREATE INDEX category_page ON category (tenant_id, name, id);

CREATE TABLE product (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    category_id uuid NOT NULL,
    name varchar(150) NOT NULL CHECK (btrim(name) <> ''),
    type varchar(16) NOT NULL CHECK (type = 'SIMPLE'),
    destination varchar(16) NOT NULL CHECK (destination IN ('BAR','KITCHEN')),
    FOREIGN KEY (tenant_id, category_id) REFERENCES category(tenant_id, id),
    active boolean NOT NULL DEFAULT true,
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
    created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (tenant_id, id)
);
CREATE UNIQUE INDEX uq_product_name ON product (tenant_id, category_id, lower(name));
CREATE INDEX product_page ON product (tenant_id, name, id);

CREATE TABLE product_variant (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    product_id uuid NOT NULL,
    price numeric(14,2) NOT NULL CHECK (price BETWEEN 0.01 AND 999999999999.99),
    FOREIGN KEY (tenant_id, product_id) REFERENCES product(tenant_id, id),
    UNIQUE (tenant_id, product_id),
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
    created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (tenant_id, id)
);

~~~~~~

## comanda-digital-backend/src/main/resources/db/migration/V4__ordering_and_basic_checkout.sql

~~~~~~sql
ALTER TABLE product_variant ADD UNIQUE (tenant_id,product_id,id);

CREATE TABLE customer_order (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    UNIQUE (tenant_id,id),
    number varchar(9) NOT NULL CHECK (number ~ '^[0-9]{9}$'),
    UNIQUE (tenant_id,number),
    service_type text NOT NULL,
    table_id uuid,
    FOREIGN KEY (tenant_id,table_id) REFERENCES dining_table(tenant_id,id),
    customer_label varchar(80),
    CHECK ((service_type='TABLE' AND table_id IS NOT NULL AND customer_label IS NULL)
        OR (service_type='COUNTER' AND table_id IS NULL AND customer_label IS NOT NULL AND btrim(customer_label)<>'')),
    status text NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN','CLOSING','CLOSED','CANCELLED')),
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
    opened_by uuid NOT NULL,
    FOREIGN KEY (tenant_id,opened_by) REFERENCES user_account(tenant_id,id),
    opened_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    closed_by uuid,
    FOREIGN KEY (tenant_id,closed_by) REFERENCES user_account(tenant_id,id),
    closed_at timestamptz,
    CHECK ((status IN ('CLOSED','CANCELLED')) = (closed_by IS NOT NULL)),
    CHECK ((closed_by IS NULL) = (closed_at IS NULL)),
    CHECK (closed_at >= opened_at),
    cancellation_reason varchar(250),
    CHECK ((status='CANCELLED') = (cancellation_reason IS NOT NULL) AND btrim(coalesce(cancellation_reason,'-'))<>'')
);
CREATE UNIQUE INDEX uq_active_table_order ON customer_order(tenant_id,table_id)
    WHERE service_type='TABLE' AND status IN ('OPEN','CLOSING');
CREATE INDEX active_order_page ON customer_order(tenant_id,opened_at,id) WHERE status IN ('OPEN','CLOSING');

CREATE TABLE order_batch (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    UNIQUE (tenant_id,id),
    order_id uuid NOT NULL,
    FOREIGN KEY (tenant_id,order_id) REFERENCES customer_order(tenant_id,id),
    sent_by uuid NOT NULL,
    FOREIGN KEY (tenant_id,sent_by) REFERENCES user_account(tenant_id,id),
    sent_at timestamptz NOT NULL DEFAULT clock_timestamp()
);
CREATE INDEX order_batches ON order_batch(tenant_id,order_id,sent_at,id);

CREATE TABLE order_item (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    UNIQUE (tenant_id,id),
    batch_id uuid NOT NULL,
    FOREIGN KEY (tenant_id,batch_id) REFERENCES order_batch(tenant_id,id),
    product_id uuid NOT NULL,
    FOREIGN KEY (tenant_id,product_id) REFERENCES product(tenant_id,id),
    product_variant_id uuid NOT NULL,
    FOREIGN KEY (tenant_id,product_id,product_variant_id) REFERENCES product_variant(tenant_id,product_id,id),
    product_name_snapshot varchar(150) NOT NULL CHECK (btrim(product_name_snapshot)<>''),
    unit_price_snapshot numeric(14,2) NOT NULL CHECK (unit_price_snapshot BETWEEN 0.01 AND 999999999999.99),
    quantity integer NOT NULL CHECK (quantity BETWEEN 1 AND 999),
    total_price_snapshot numeric(17,2) NOT NULL CHECK (total_price_snapshot=unit_price_snapshot*quantity),
    destination_snapshot text NOT NULL CHECK (destination_snapshot IN ('KITCHEN','BAR')),
    notes varchar(250) CHECK (btrim(notes)<>''),
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
    production_status text NOT NULL DEFAULT 'PENDING' CHECK (production_status IN ('PENDING','IN_PROGRESS','READY','DELIVERED')),
    started_at timestamptz,
    started_by uuid,
    FOREIGN KEY (tenant_id,started_by) REFERENCES user_account(tenant_id,id),
    CHECK ((started_at IS NULL) = (started_by IS NULL)),
    CHECK ((started_at IS NOT NULL) = (production_status <>'PENDING')),
    ready_at timestamptz,
    ready_by uuid,
    FOREIGN KEY (tenant_id,ready_by) REFERENCES user_account(tenant_id,id),
    CHECK ((ready_at IS NULL) = (ready_by IS NULL)),
    CHECK ((ready_at IS NOT NULL) = (production_status IN ('READY','DELIVERED'))),
    delivered_at timestamptz,
    delivered_by uuid,
    FOREIGN KEY (tenant_id,delivered_by) REFERENCES user_account(tenant_id,id),
    CHECK ((delivered_at IS NULL) = (delivered_by IS NULL)),
    CHECK ((delivered_at IS NOT NULL) = (production_status ='DELIVERED')),
    CHECK (ready_at >= started_at AND delivered_at >= ready_at)
);
CREATE INDEX batch_items ON order_item(tenant_id,batch_id,id);
CREATE INDEX production_queue ON order_item(tenant_id,destination_snapshot,batch_id,id)
    WHERE production_status IN ('PENDING','IN_PROGRESS');
CREATE INDEX ready_queue ON order_item(tenant_id,ready_at,id) WHERE production_status='READY';

CREATE TABLE payment (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    UNIQUE (tenant_id,id),
    order_id uuid NOT NULL,
    FOREIGN KEY (tenant_id,order_id) REFERENCES customer_order(tenant_id,id),
    CONSTRAINT uq_payment_single_order UNIQUE (tenant_id,order_id),
    received_by uuid NOT NULL,
    FOREIGN KEY (tenant_id,received_by) REFERENCES user_account(tenant_id,id),
    confirmed_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    method text NOT NULL CHECK (method IN ('CASH','PIX','CREDIT_CARD','DEBIT_CARD')),
    status text NOT NULL DEFAULT 'CONFIRMED' CHECK (status='CONFIRMED'),
    received_amount numeric(20,2) NOT NULL CHECK (received_amount BETWEEN 0.01 AND 999999999999999999.99),
    applied_amount numeric(20,2) NOT NULL,
    change_amount numeric(20,2) NOT NULL DEFAULT 0,
    CONSTRAINT ck_payment_v4_exact_amount CHECK (received_amount=applied_amount),
    CONSTRAINT ck_payment_v4_zero_change CHECK (change_amount=0)
);

CREATE TABLE idempotency_record (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    UNIQUE (tenant_id,id),
    actor_id uuid NOT NULL,
    FOREIGN KEY (tenant_id,actor_id) REFERENCES user_account(tenant_id,id),
    operation varchar(64) NOT NULL,
    idempotency_key uuid NOT NULL,
    UNIQUE (tenant_id,actor_id,operation,idempotency_key),
    request_hash bytea NOT NULL CHECK (octet_length(request_hash)=32),
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    response_status integer,
    response_body jsonb,
    CHECK ((response_status IS NULL AND response_body IS NULL) OR
        (response_status IS NOT NULL AND response_status IN (200,201)
         AND response_body IS NOT NULL AND jsonb_typeof(response_body)='object'))
);

CREATE FUNCTION protect_order_history() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_LEVEL='ROW' THEN
        IF ROW(OLD.id,OLD.tenant_id,OLD.batch_id,OLD.product_id,OLD.product_variant_id,OLD.product_name_snapshot,OLD.unit_price_snapshot,OLD.quantity,OLD.total_price_snapshot,OLD.destination_snapshot,OLD.notes)
            IS NOT DISTINCT FROM ROW(NEW.id,NEW.tenant_id,NEW.batch_id,NEW.product_id,NEW.product_variant_id,NEW.product_name_snapshot,NEW.unit_price_snapshot,NEW.quantity,NEW.total_price_snapshot,NEW.destination_snapshot,NEW.notes) THEN
            RETURN NEW;
        END IF;
    END IF;
    RAISE EXCEPTION 'Immutable order history';
END;
$$;
CREATE TRIGGER freeze_batch BEFORE UPDATE OR DELETE OR TRUNCATE ON order_batch
    FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();
CREATE TRIGGER freeze_payment BEFORE UPDATE OR DELETE OR TRUNCATE ON payment
    FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();
CREATE TRIGGER keep_item BEFORE DELETE OR TRUNCATE ON order_item
    FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();
CREATE TRIGGER freeze_snapshot BEFORE UPDATE ON order_item
    FOR EACH ROW EXECUTE FUNCTION protect_order_history();

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/Application.java

~~~~~~java
package br.com.comanda;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(exclude = org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration.class)
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/audit/Audit.java

~~~~~~java
package br.com.comanda.audit;

import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public record Audit(JdbcTemplate jdbc, ObjectMapper mapper) {
    public record Command(UUID actor, String role, UUID correlation) {}

    public void tenant(Command command, UUID target, String action, Map<String, ?> changes) {
        record(command, target, "TENANT", target, action, changes);
    }

    public void record(Command command, UUID tenant, String type, UUID target, String action, Map<String, ?> changes) {
        record(command,tenant,type,target,action,changes,null);
    }

    public void record(Command command, UUID tenant, String type, UUID target, String action, Map<String, ?> changes, String reason) {
        jdbc.update("""
            insert into audit_event (id,tenant_id,actor_id,actor_role,action,target_type,target_id,correlation_id,changes,reason)
            values (?,?,?,?,?,?,?,?,?::jsonb,?)
            """, UUID.randomUUID(), tenant, command.actor(), command.role(), action, type, target,
                command.correlation(), mapper.writeValueAsString(changes), reason);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/billing/Payments.java

~~~~~~java
package br.com.comanda.billing;

import br.com.comanda.identity.Account;
import br.com.comanda.ordering.*;
import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.StoreInput;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
record Payments(Commands commands,Orders orders) {
    record Payment(Long version,String method,String receivedAmount,Boolean overridePendingProduction,String overrideReason) {
        void validate(String role) {
            Commands.revision(version);
            if (method==null || !method.matches("CASH|PIX|CREDIT_CARD|DEBIT_CARD")) throw ApiFailure.invalid("method");
            if (receivedAmount==null || !receivedAmount.matches("(0|[1-9][0-9]{0,17})[.][0-9]{2}"))
                throw ApiFailure.invalid("receivedAmount");
            if (overridePendingProduction!=null || overrideReason!=null) {
                if (!Boolean.TRUE.equals(overridePendingProduction) || overrideReason==null)
                    throw ApiFailure.invalid("overrideReason");
                StoreInput.text(overrideReason,"overrideReason",250);
                if (!role.equals("OWNER") && !role.equals("MANAGER")) throw ApiFailure.denied();
            }
        }
    }

    @PostMapping(value="/orders/{id}/payments",consumes="application/json")
    Object pay(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var request=commands.keys().read(http,Payment.class);
        var payment=request.body();
        payment.validate(actor.role());
        UUID target=StoreInput.uuid(id);
        return commands.run(actor,"CONFIRM_PAYMENT",target,request,201,c->confirm(c,target,payment));
    }

    private Object confirm(Commands.Context ctx,UUID target,Payment payment) {
        var order=orders.lock(ctx,target,payment.version,true);
        UUID tenant=ctx.tenant(), id=UUID.randomUUID();
        var db=orders.db();
        List<UUID> pending=new ArrayList<>();
        BigDecimal subtotal;
        if (order.table()==null) {
            subtotal=orders.subtotal(tenant,target);
        } else {
            var values=db.query("""
                    select i.id,i.production_status,i.total_price_snapshot from order_item i
                    join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                    where b.tenant_id=? and b.order_id=? order by i.id for update of i
                    """,(rs,n)->{
                if (Set.of("PENDING","IN_PROGRESS").contains(rs.getString(2))) pending.add(rs.getObject(1,UUID.class));
                return rs.getBigDecimal(3);
            },tenant,target);
            subtotal=values.stream().reduce(BigDecimal.ZERO,BigDecimal::add);
        }
        if (subtotal.signum()==0 || subtotal.compareTo(new BigDecimal(payment.receivedAmount))!=0)
            throw new ApiFailure(409,"AMOUNT_MISMATCH","Confira o valor integral da comanda.");
        if (payment.overrideReason!=null && pending.isEmpty())
            throw new ApiFailure(409,"OVERRIDE_NOT_APPLICABLE","Não há exceção aplicável.");
        if (!pending.isEmpty() && payment.overrideReason==null)
            throw new ApiFailure(409,"PRODUCTION_PENDING","Aguarde o preparo dos itens da mesa.");
        var at=db.queryForObject("""
                insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount)
                values (?,?,?,?,?,?,?) returning confirmed_at
                """,Timestamp.class,id,tenant,target,ctx.actor(),payment.method,subtotal,subtotal).toInstant();
        if (!pending.isEmpty()) orders.audit().record(ctx.audit(),tenant,"CUSTOMER_ORDER",target,"CLOSING_OVERRIDDEN",
                Map.of("pendingItemIds",pending),payment.overrideReason);
        var amounts=Map.of("method",payment.method,"receivedAmount",payment.receivedAmount,
                "appliedAmount",payment.receivedAmount,"changeAmount","0.00");
        var changes=new HashMap<String,Object>(amounts);
        changes.put("orderId",target);
        orders.events().publishEvent(br.com.comanda.shared.Signal.order(tenant,"PAYMENT_CONFIRMED",target));
        orders.audit().record(ctx.audit(),tenant,"PAYMENT",id,"PAYMENT_CONFIRMED",changes);
        var result=orders.close(ctx,order);
        result.putAll(amounts);
        result.putAll(Map.of("paymentId",id,"confirmedAt",at,"paymentStatus","CONFIRMED"));
        return result;
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/catalog/Categories.java

~~~~~~java
package br.com.comanda.catalog;

import br.com.comanda.tenant.*;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/categories")
class Categories extends StoreCollection<Categories.Create,Categories.Update> {
    record Create(@NotNull String name) {}
    record Update(@NotNull String name, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) implements Edit {}

    Categories(StoreCommands commands) {
        super(commands,"category","r.name,r.created_at as \"createdAt\",r.updated_at as \"updatedAt\"",
                "","name","CATEGORY","name","active","version");
    }

    protected void validateCreate(Create input) { text(input.name,"name",150); }
    protected void validateUpdate(Update input) { text(input.name,"name",150); }

    protected void insert(UUID tenant, UUID id, Create input, String ignored) {
        commands.jdbc().update("insert into category (tenant_id,id,name) values (?,?,?)",
                tenant,id,input.name);
    }

    protected boolean unchanged(Update input, Map<String,Object> row) {
        return input.name.equals(row.get("name"));
    }

    protected void update(UUID tenant, UUID id, Update input, Map<String,Object> current) {
        commands.jdbc().update("""
                update category set name=?,version=version+1,updated_at=clock_timestamp()
                where tenant_id=? and id=?
                """,input.name,tenant,id);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/catalog/Menu.java

~~~~~~java
package br.com.comanda.catalog;

import br.com.comanda.identity.Account;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.StoreInput;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

@RestController
record Menu(NamedParameterJdbcTemplate db) {
    @GetMapping("/orders/categories")
    Object categories(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        return Listing.parse(db,actor.tenantId(),query).list("select id,name ","from category where tenant_id=:tenant and active","name,id");
    }

    @GetMapping("/orders/products")
    Object products(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        if (query.containsKey("ids") && !query.containsKey("size")) {
            query=new LinkedMultiValueMap<>(query);
            query.set("size","50");
        }
        var page=Listing.parse(db,actor.tenantId(),query,"categoryId","ids");
        var params=page.params();
        if (params.containsKey("categoryId"))
            params.put("categoryId",StoreInput.uuid((String)params.get("categoryId"),"categoryId"));
        if (params.containsKey("ids")) {
            var ids=new HashSet<UUID>();
            for (String id:params.get("ids").toString().split(",",-1))
                if (!ids.add(StoreInput.uuid(id,"ids")) || ids.size()>50) throw ApiFailure.invalid("ids");
            params.put("ids",ids);
        }
        String select="""
                select p.id,p.category_id as "categoryId",p.name,p.destination,cast(v.price as text) as price
                """;
        String from="""
                from product p join category c on c.tenant_id=p.tenant_id and c.id=p.category_id
                join product_variant v on v.tenant_id=p.tenant_id and v.product_id=p.id
                where p.tenant_id=:tenant and p.type='SIMPLE' and p.active and c.active
                """;
        if (params.containsKey("categoryId")) {
            if (db.queryForList("select id from category where tenant_id=:tenant and id=:categoryId",params).isEmpty())
                throw ApiFailure.missing();
            from+=" and p.category_id=:categoryId";
        }
        if (!params.containsKey("ids")) return page.list(select,from,"p.name,p.id");
        var rows=page.rows(select+from+" and p.id in (:ids) order by p.name,p.id");
        return page.page(rows.stream().skip((int)params.get("offset")).limit(page.size()).toList(),rows.size());
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/catalog/Products.java

~~~~~~java
package br.com.comanda.catalog;

import br.com.comanda.tenant.*;
import br.com.comanda.shared.ApiFailure;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/products")
class Products extends StoreCollection<Products.Create,Products.Update> {
    record Create(@NotNull String categoryId, @NotNull String name, @NotNull @Pattern(regexp="BAR|KITCHEN") String destination,
                  @NotNull String price) {}
    record Update(@NotNull String categoryId, @NotNull String name, @NotNull @Pattern(regexp="BAR|KITCHEN") String destination,
                  @NotNull String price, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) implements Edit {}

    Products(StoreCommands commands) {
        super(commands,"product","""
                r.name,r.type,r.destination,r.created_at as "createdAt",r.updated_at as "updatedAt",
                c.id as "categoryId",c.name as "categoryName",c.active as "categoryActive",
                v.price::text as price,(r.active and c.active) as available
                ""","""
                join category c on (c.tenant_id,c.id)=(r.tenant_id,r.category_id)
                join product_variant v on (v.tenant_id,v.product_id)=(r.tenant_id,r.id)
                ""","name","PRODUCT","categoryId","name","type","destination","price","active","version");
    }

    protected void validateCategory(UUID tenant, UUID category) {
        if (commands.jdbc().queryForList("select id from category where tenant_id=? and id=?",
                UUID.class,tenant,category).isEmpty()) throw ApiFailure.missing();
    }

    private Map<String,Object> lock(UUID tenant, UUID category) {
        return commands.jdbc().queryForList("select name,active from category where tenant_id=? and id=? for share",
                tenant,category).stream().findFirst().orElseThrow(ApiFailure::missing);
    }

    private void requireActive(Object active) {
        if (!Boolean.TRUE.equals(active))
            throw new ApiFailure(409,"CATEGORY_INACTIVE","Escolha uma categoria ativa.");
    }

    private static void validate(String name, String price, String categoryId) {
        text(name,"name",150);
        decimal(price,false);
        uuid(categoryId,"categoryId");
    }

    protected void validateCreate(Create input) { validate(input.name,input.price,input.categoryId); }
    protected void validateUpdate(Update input) { validate(input.name,input.price,input.categoryId); }

    protected void insert(UUID tenant, UUID id, Create input, String ignored) {
        UUID category=UUID.fromString(input.categoryId);
        requireActive(lock(tenant,category).get("active"));
        commands.jdbc().update("""
                insert into product (tenant_id,id,category_id,name,type,destination) values (?,?,?,?,'SIMPLE',?)
                """,tenant,id,category,input.name,input.destination);
        commands.jdbc().update("insert into product_variant (tenant_id,id,product_id,price) values (?,?,?,?)",
                tenant,UUID.randomUUID(),id,new BigDecimal(input.price));
    }

    protected void references(UUID tenant, Update input, Map<String,Object> row, Boolean active) {
        UUID category=input==null ? (UUID)row.get("categoryId") : UUID.fromString(input.categoryId);
        var target=lock(tenant,category);
        if (category.equals(row.get("categoryId"))) {
            row.put("categoryName",target.get("name"));
            row.put("categoryActive",target.get("active"));
            row.put("available",(boolean)row.get("active") && (boolean)target.get("active"));
        } else {
            StoreCommands.check((long)row.get("version"),input.version);
            requireActive(target.get("active"));
        }
    }

    protected void transition(UUID tenant, UUID id, boolean active, Map<String,Object> current) {
        if (active) requireActive(current.get("categoryActive"));
        super.transition(tenant,id,active,current);
    }

    protected boolean unchanged(Update input, Map<String,Object> row) {
        return input.name.equals(row.get("name")) && input.price.equals(row.get("price"))
                && input.destination.equals(row.get("destination")) && input.categoryId.equalsIgnoreCase(row.get("categoryId").toString());
    }

    protected void update(UUID tenant, UUID id, Update input, Map<String,Object> row) {
        commands.jdbc().update("""
                update product set name=?,category_id=?,destination=?,version=version+1,updated_at=clock_timestamp()
                where tenant_id=? and id=?
                """,input.name,UUID.fromString(input.categoryId),input.destination,tenant,id);
        if (!input.price.equals(row.get("price")))
            commands.jdbc().update("""
                    update product_variant set price=?,version=version+1,updated_at=clock_timestamp()
                    where tenant_id=? and product_id=?
                    """,new BigDecimal(input.price),tenant,id);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/catalog/Sales.java

~~~~~~java
package br.com.comanda.catalog;

import br.com.comanda.shared.ApiFailure;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public record Sales(NamedParameterJdbcTemplate db) {
    public record Product(String name,String destination,UUID variant,BigDecimal price) {}

    public Map<UUID,Product> lock(UUID tenant,Set<UUID> ids) {
        var params=Map.of("tenant",tenant,"ids",ids);
        var rows=db.queryForList("""
                select id,category_id,name,destination,active,type from product
                where tenant_id=:tenant and id in (:ids) order by id for share
                """,params);
        if (rows.size()!=ids.size()) throw ApiFailure.missing();
        var categories=new HashSet<UUID>();
        for (var row:rows) {
            if (!Boolean.TRUE.equals(row.get("active")) || !"SIMPLE".equals(row.get("type"))) throw unavailable();
            categories.add((UUID)row.get("category_id"));
        }
        if (db.queryForList("""
                select id from category where tenant_id=:tenant and id in (:categories) and active order by id for share
                """,Map.of("tenant",tenant,"categories",categories)).size()!=categories.size()) throw unavailable();
        var variants=new HashMap<UUID,Map<String,Object>>();
        db.queryForList("""
                select id,product_id,price from product_variant
                where tenant_id=:tenant and product_id in (:ids) order by id for share
                """,params).forEach(row->variants.put((UUID)row.get("product_id"),row));
        var products=new HashMap<UUID,Product>();
        for (var row:rows) {
            UUID id=(UUID)row.get("id");
            var variant=variants.get(id);
            if (variant==null) throw unavailable();
            products.put(id,new Product((String)row.get("name"),(String)row.get("destination"),
                    (UUID)variant.get("id"),(BigDecimal)variant.get("price")));
        }
        return products;
    }

    private static ApiFailure unavailable() {
        return new ApiFailure(409,"PRODUCT_UNAVAILABLE","Produto indisponível. Revise a seleção.");
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Account.java

~~~~~~java
package br.com.comanda.identity;

import br.com.comanda.tenant.Tenant;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "user_account")
public class Account {
    @Id UUID id;
    String name;
    String email;
    String passwordHash;
    String role;
    boolean active;
    boolean mustChangePassword;
    long authVersion;
    long version;
    @ManyToOne(fetch = FetchType.LAZY) Tenant tenant;

    @Transient java.time.Instant expiresAt;
    public void checkExpiry() {
        if (expiresAt == null || !expiresAt.isAfter(java.time.Instant.now()))
            throw br.com.comanda.shared.ApiFailure.revoked();
    }

    public UUID id() { return id; }
    public UUID tenantId() { return tenant.id(); }
    public String role() { return role; }

    boolean enabled() {
        return active && (tenant == null || tenant.active());
    }

    Identity identity() {
        return new Identity(id, name, email, role, tenant == null ? null : tenant.id(), tenant == null ? null : tenant.displayName(), mustChangePassword);
    }
}

record Identity(UUID id, String name, String email, String role, UUID tenantId, String tenantName, boolean mustChangePassword) {}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Accounts.java

~~~~~~java
package br.com.comanda.identity;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.transaction.annotation.Transactional;

interface Accounts extends JpaRepository<Account, UUID> {
    @EntityGraph(attributePaths = "tenant")
    Optional<Account> findByEmail(String email);

    @Override
    @EntityGraph(attributePaths = "tenant")
    Optional<Account> findById(UUID id);

    boolean existsByRole(String role);

    @Transactional
    @Modifying
    @Query("""
        update Account a set a.authVersion = a.authVersion + 1,
          a.passwordHash = :hash, a.mustChangePassword = false
        where a.id = :id and a.authVersion = :version and a.active = true
          and (a.tenant is null or exists (select 1 from Tenant t where t = a.tenant and t.active = true))
        """)
    int rotatePassword(UUID id, long version, String hash);

    @Transactional
    @Modifying
    @Query("""
        update Account a set a.authVersion = a.authVersion + 1
        where a.id = :id and a.authVersion = :version and a.active = true
          and (a.tenant is null or exists (select 1 from Tenant t where t = a.tenant and t.active = true))
        """)
    int revokeSession(UUID id, long version);
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/AuthController.java

~~~~~~java
package br.com.comanda.identity;

import br.com.comanda.shared.Errors;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
class AuthController {
    private final SessionChanges sessions;
    private final Accounts accounts;
    private final Tokens tokens;
    private final PasswordEncoder encoder;
    private final String fallback;

    AuthController(Accounts accounts, Tokens tokens, PasswordEncoder encoder, SessionChanges sessions) {
        this.sessions = sessions;
        this.accounts = accounts;
        this.tokens = tokens;
        this.encoder = encoder;
        fallback = encoder.encode(UUID.randomUUID().toString());
    }

    record Login(@Email @NotBlank @Size(max = 254) String email, @NotBlank String password) {
        Login { email = Passwords.normalize(email); }
    }

    record Change(@NotBlank String currentPassword, @NotBlank String newPassword) {}

    @PostMapping("/login")
    ResponseEntity<?> login(@Valid @RequestBody Login input) {
        Account account = accounts.findByEmail(input.email()).orElse(null);
        if (!Passwords.valid(input.password())
                || !encoder.matches(input.password(), account == null ? fallback : account.passwordHash)
                || account == null || !account.enabled()) {
            return ResponseEntity.status(401).body(new Errors.Problem("INVALID_CREDENTIALS", "E-mail ou senha inválidos.", null));
        }
        return ResponseEntity.ok(tokens.issue(account));
    }

    @GetMapping("/me")
    Identity me(@AuthenticationPrincipal Account account) {
        return account.identity();
    }

    @PostMapping("/change-password")
    ResponseEntity<?> change(@AuthenticationPrincipal Account account, @Valid @RequestBody Change input) {
        if (!Passwords.valid(input.currentPassword()) || !encoder.matches(input.currentPassword(), account.passwordHash)) {
            return Errors.validation(Map.of("currentPassword", "Senha atual incorreta."));
        }
        if (!Passwords.valid(input.newPassword()) || input.newPassword().equals(input.currentPassword())) {
            return Errors.validation(Map.of("newPassword", "Use uma senha diferente, com pelo menos 8 caracteres e até 72 bytes."));
        }
        return mutationResult(sessions.revoke(account, encoder.encode(input.newPassword())));
    }

    @PostMapping("/logout")
    ResponseEntity<?> logout(@AuthenticationPrincipal Account account, @RequestBody(required = false) byte[] body) {
        if (body != null && body.length != 0) return Errors.validation(null);
        return mutationResult(sessions.revoke(account,null));
    }

    private ResponseEntity<?> mutationResult(int updated) {
        if (updated != 1) {
            return ResponseEntity.status(401).body(Errors.INVALID);
        }
        return ResponseEntity.noContent().build();
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Bootstrap.java

~~~~~~java
package br.com.comanda.identity;

import jakarta.validation.Validator;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
record Bootstrap(Accounts accounts, PasswordEncoder encoder, Environment env, Validator validator)
        implements ApplicationRunner {
    record Address(@NotBlank @Email @Size(max = 254) String email) {}

    @Override
    public void run(ApplicationArguments args) {
        if (accounts.existsByRole("ADMIN")) return;
        String email = Passwords.normalize(env.getProperty("ADMIN_EMAIL"));
        String password = env.getProperty("ADMIN_PASSWORD");
        if (!validator.validate(new Address(email)).isEmpty() || !Passwords.valid(password)
                || accounts.findByEmail(email).isPresent()) {
            throw new IllegalStateException("Verifique ADMIN_EMAIL e ADMIN_PASSWORD para o primeiro acesso.");
        }
        Account admin = new Account();
        admin.id = UUID.randomUUID();
        admin.name = "Administrador";
        admin.email = email;
        admin.passwordHash = encoder.encode(password);
        admin.active = true;
        admin.mustChangePassword = true;
        admin.role = "ADMIN";
        accounts.save(admin);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/EventController.java

~~~~~~java
package br.com.comanda.identity;

import br.com.comanda.shared.*;
import br.com.comanda.shared.EventRegistry.*;
import br.com.comanda.shared.Signal.Channel;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

@RestController
record EventController(EventRegistry registry, JdbcTemplate jdbc, TransactionTemplate tx, TeamAccounts accounts) {
    private static Set<Channel> channels(String role) {
        return switch(role) {
            case "MANAGER","OWNER" -> Set.of(Channel.values());
            case "WAITER" -> Set.of(Channel.S);
            case "KITCHEN" -> Set.of(Channel.K);
            case "CASHIER" -> Set.of(Channel.C);
            default -> throw ApiFailure.denied();
        };
    }

    private void lock(Access access) {
        jdbc.execute("set local lock_timeout='7s'");
        if (jdbc.queryForList("select id from tenant where id=? and active for share",UUID.class,access.tenant()).isEmpty()
                || !channels(access.role()).equals(access.channels())) throw ApiFailure.revoked();
        accounts.lockActive(access.tenant(),access.actor(),access.role(),access.version());
    }

    @PostMapping("/events/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    Ticket issue(@AuthenticationPrincipal Account user, HttpServletRequest req) throws IOException {
        if (req.getQueryString()!=null || req.getContentLengthLong()>0 || req.getInputStream().read()!=-1
                || req.getHeader("Idempotency-Key")!=null) throw ApiFailure.invalid("request");
        var access=new Access(user.tenantId(),user.id,user.role,user.authVersion,user.expiresAt,channels(user.role));
        return tx.execute(status->{
            lock(access);
            return registry.issue(access);
        });
    }

    @GetMapping("/events/stream")
    void stream(HttpServletRequest request,HttpServletResponse response) {
        var query=request.getQueryString();
        if (query==null || query.isEmpty()) throw ApiFailure.revoked();
        if (query.equals("ticket")) throw ApiFailure.revoked();
        if (!query.startsWith("ticket=") || query.contains("&")) throw ApiFailure.invalid("query");
        var entry=registry.consume(query.substring(7));
        tx.executeWithoutResult(status->{
            lock(entry.access());
            registry.reserve(entry);
        });
        registry.activate(entry,request,response);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/OwnerAccounts.java

~~~~~~java
package br.com.comanda.identity;

import jakarta.validation.constraints.*;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public record OwnerAccounts(JdbcTemplate jdbc, PasswordEncoder encoder) {
    public record Input(@NotBlank String name, @NotBlank @Email @Size(max=254) String email,
                        @NotNull String temporaryPassword) {
        public Input { email = Passwords.normalize(email); }
        @Override public String toString() { return "OwnerInput"; }
    }

    public boolean valid(Input owner) {
        return Passwords.valid(owner.temporaryPassword());
    }

    public String hash(Input owner) {
        return encoder.encode(owner.temporaryPassword());
    }

    public UUID create(UUID tenant, Input owner, String hash) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
            insert into user_account (id,tenant_id,name,email,password_hash,role,active,must_change_password)
            values (?,?,?,?,?,'OWNER',true,true)
            """, id, tenant, owner.name(), owner.email(), hash);
        return id;
    }

    public int revokeAll(UUID tenant) {
        return jdbc.update("update user_account set auth_version=auth_version+1 where tenant_id=?", tenant);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Passwords.java

~~~~~~java
package br.com.comanda.identity;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

final class Passwords {
    static boolean valid(String value) {
        return value != null && !value.isBlank() && value.codePointCount(0, value.length()) >= 8
                && StandardCharsets.UTF_8.newEncoder().canEncode(value)
                && value.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    static String normalize(String email) {
        return email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Security.java

~~~~~~java
package br.com.comanda.identity;

import br.com.comanda.shared.Errors;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

@Configuration
class Security {
    private static final String UUID_PATH="[a-fA-F0-9]{8}(?:-[a-fA-F0-9]{4}){3}-[a-fA-F0-9]{12}";
    private static final java.util.regex.Pattern ORDER_PATH=java.util.regex.Pattern.compile(
            "/orders(?:/(?:tables|categories|products|ready-items|"+UUID_PATH+"(?:/(?:closing|reopen|cancel|batches|payments))?|items/"+
            UUID_PATH+"/deliver))?|/kitchen/items(?:/"+UUID_PATH+"/advance)?");

    private static Errors.Problem operationPath(HttpServletRequest request) {
        String path=request.getRequestURI();
        if (!ORDER_PATH.matcher(path).matches()) return new Errors.Problem("NOT_FOUND","Rota desconhecida.",null);
        boolean collection=path.equals("/orders");
        boolean command=path.matches(".*/(closing|reopen|cancel|batches|payments|advance|deliver)");
        if (request.getMethod().equals("GET") && !command || request.getMethod().equals("POST") && (collection||command))
            return null;
        return new Errors.Problem("METHOD_NOT_ALLOWED","Método não permitido.",null);
    }

    @Bean
    BCryptPasswordEncoder encoder() {
        return new BCryptPasswordEncoder(11);
    }

    @Bean
    SecurityFilterChain chain(HttpSecurity http, Tokens tokens, ObjectMapper mapper,
            @org.springframework.beans.factory.annotation.Value("${APP_ORIGIN}") String origin) throws Exception {
        validateOrigin(origin);
        // O GET do stream usa ticket e origem exata. A sessão das demais rotas protegidas usa Bearer.
        return http.csrf(c -> c.disable()).logout(c -> c.disable()).requestCache(c -> c.disable())
                .sessionManagement(c -> c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Tomcat inclui /error em resposta já comprometida após falha de I/O.
                .addFilterBefore((request,response,chain) -> {
                    var type=request.getDispatcherType();
                    if ((type==DispatcherType.ASYNC || type==DispatcherType.ERROR || type==DispatcherType.INCLUDE)
                            && (Boolean.TRUE.equals(request.getAttribute("admittedStream")) ||
                                response.isCommitted() && "/events/stream".equals(request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI))))
                        return;
                    chain.doFilter(request,response);
                },AnonymousAuthenticationFilter.class)
                .addFilterBefore(new Bearer(tokens, mapper, origin), AnonymousAuthenticationFilter.class)
                .authorizeHttpRequests(c -> c
                        .requestMatchers(HttpMethod.GET,"/events/stream").permitAll()
                        .requestMatchers(HttpMethod.POST,"/events/tickets").hasAnyRole("OWNER","MANAGER","KITCHEN","WAITER","CASHIER")
                        .requestMatchers(HttpMethod.GET, "/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/auth/me").authenticated()
                        .requestMatchers(HttpMethod.POST, "/auth/change-password", "/auth/logout").authenticated()
                        .requestMatchers(HttpMethod.GET, "/admin/summary", "/admin/tenants").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/admin/tenants").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/admin/tenants/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/admin/tenants/{id}/status").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/store/settings").hasRole("OWNER")
                        .requestMatchers(HttpMethod.GET, "/store/settings", "/store/{resource:team|tables|categories|products}",
                                "/store/{resource:team|tables|categories|products}/{id}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.POST, "/store/{resource:team|tables|categories|products}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.PUT, "/store/{resource:team|tables|categories|products}/{id}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.PATCH, "/store/{resource:team|tables|categories|products}/{id}/status").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.GET,"/orders/tables","/orders/categories","/orders/products","/orders/ready-items")
                            .hasAnyRole("OWNER","MANAGER","WAITER")
                        .requestMatchers(HttpMethod.GET,"/orders","/orders/{id:[a-fA-F0-9-]+}")
                            .hasAnyRole("OWNER","MANAGER","WAITER","CASHIER")
                        .requestMatchers(HttpMethod.POST,"/orders","/orders/{id}/batches","/orders/{id}/cancel","/orders/items/{id}/deliver")
                            .hasAnyRole("OWNER","MANAGER","WAITER")
                        .requestMatchers(HttpMethod.POST,"/orders/{id}/closing","/orders/{id}/reopen")
                            .hasAnyRole("OWNER","MANAGER","WAITER","CASHIER")
                        .requestMatchers(HttpMethod.POST,"/orders/{id}/payments").hasAnyRole("OWNER","MANAGER","CASHIER")
                        .requestMatchers(HttpMethod.GET,"/kitchen/items").hasAnyRole("OWNER","MANAGER","KITCHEN")
                        .requestMatchers(HttpMethod.POST,"/kitchen/items/{id}/advance").hasAnyRole("OWNER","MANAGER","KITCHEN")
                        .anyRequest().denyAll())
                .exceptionHandling(c -> c
                        .authenticationEntryPoint((req, res, ex) -> Errors.write(res, 401, Errors.INVALID, mapper))
                        .accessDeniedHandler((req, res, ex) -> Errors.write(res, 403,
                                new Errors.Problem("FORBIDDEN", "Acesso negado.", null), mapper)))
                .build();
    }

    static void validateOrigin(String origin) {
        try {
            var uri=java.net.URI.create(origin);
            if (List.of("http","https").contains(uri.getScheme()) && uri.getHost()!=null &&
                    uri.getRawUserInfo()==null && uri.getPort()!=0 && uri.getPort()<=65535 &&
                    !origin.endsWith(":") && origin.equals(uri.getScheme()+"://"+uri.getRawAuthority())) return;
        } catch (RuntimeException ignored) {}
        throw new IllegalArgumentException("APP_ORIGIN inválida");
    }

    static class Bearer extends OncePerRequestFilter {
        private final Tokens tokens;
        private final ObjectMapper mapper;

        private final String origin;

        Bearer(Tokens tokens, ObjectMapper mapper, String origin) {
            this.origin=origin;
            this.tokens = tokens;
            this.mapper = mapper;
        }

        @Override
        protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
                throws ServletException, IOException {
            String path = req.getRequestURI();
            if (path.startsWith("/events/")) {
                res.setHeader("Cache-Control","private, no-store");
                boolean stream=path.equals("/events/stream");
                if (!stream && !path.equals("/events/tickets")) {
                    Errors.write(res,404,new Errors.Problem("NOT_FOUND","Rota desconhecida.",null),mapper);
                    return;
                }
                boolean preflight=stream && req.getMethod().equals("OPTIONS");
                if (!preflight && !req.getMethod().equals(stream?"GET":"POST")) {
                    Errors.write(res,405,new Errors.Problem("METHOD_NOT_ALLOWED","Método não permitido.",null),mapper);
                    return;
                }
                if (stream) {
                    res.addHeader("Vary","Origin");
                    if (!java.util.Collections.list(req.getHeaders("Origin")).equals(List.of(origin)) ||
                            preflight && !"GET".equals(req.getHeader("Access-Control-Request-Method"))) {
                        Errors.write(res,403,new Errors.Problem("FORBIDDEN","Origem inválida.",null),mapper);
                        return;
                    }
                    res.setHeader("Access-Control-Allow-Origin",origin);
                    if (preflight) {
                        res.setHeader("Access-Control-Allow-Methods","GET");
                        res.setStatus(204);
                    } else chain.doFilter(req,res);
                    return;
                }
            }
            if (path.startsWith("/store/") || path.startsWith("/orders") || path.startsWith("/kitchen/")) res.setHeader("Cache-Control", "private, no-store");
            if (!path.equals("/auth/login") && !path.equals("/health")) {
                Account account;
                try {
                    account = tokens.authenticate(req.getHeader("Authorization"));
                } catch (RuntimeException ex) {
                    var failure = Errors.serverFailure(ex);
                    Errors.write(res, failure.getStatusCode().value(), failure.getBody(), mapper);
                    return;
                }
                if (account != null) {
                    if (account.mustChangePassword && !List.of("/auth/me", "/auth/logout", "/auth/change-password").contains(path)) {
                        Errors.write(res, 403, new Errors.Problem("PASSWORD_CHANGE_REQUIRED", "Altere sua senha.", null), mapper);
                        return;
                    }
                    if (path.equals("/orders") || path.startsWith("/orders/") || path.startsWith("/kitchen/")) {
                        var error=operationPath(req);
                        if (error!=null) {
                            Errors.write(res,error.code().equals("NOT_FOUND")?404:405,error,mapper);
                            return;
                        }
                    }
                    SecurityContextHolder.getContext().setAuthentication(
                            UsernamePasswordAuthenticationToken.authenticated(account, null,
                                    List.of(new SimpleGrantedAuthority("ROLE_" + account.role))));
                }
            }
            chain.doFilter(req, res);
        }
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/SessionChanges.java

~~~~~~java
package br.com.comanda.identity;

import br.com.comanda.shared.EventRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;

@Service
class SessionChanges {
    private final Accounts accounts;
    private final ApplicationEventPublisher events;

    SessionChanges(Accounts accounts, ApplicationEventPublisher events) {
        this.accounts = accounts;
        this.events = events;
    }

    @Transactional
    public int revoke(Account actor, String newHash) {
        int updated = newHash == null ? accounts.revokeSession(actor.id, actor.authVersion)
                : accounts.rotatePassword(actor.id, actor.authVersion, newHash);
        if (updated == 1) events.publishEvent(new EventRegistry.AccountCut(actor.id, actor.authVersion + 1));
        return updated;
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/TeamAccounts.java

~~~~~~java
package br.com.comanda.identity;

import br.com.comanda.shared.ApiFailure;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public record TeamAccounts(JdbcTemplate jdbc, PasswordEncoder encoder, org.springframework.context.ApplicationEventPublisher events) {
    public static String normalize(String email) { return Passwords.normalize(email); }

    public static void validatePassword(String value) {
        if (!Passwords.valid(value)) throw ApiFailure.invalid("temporaryPassword");
    }

    public String hash(String value) {
        return encoder.encode(value);
    }

    public void lock(Account actor, UUID target) {
        // Ordem de bytes do PostgreSQL, não a comparação de longs com sinal de UUID.
        boolean first = target != null && target.toString().compareTo(actor.id.toString()) < 0;
        boolean found = !first || lockTarget(actor.tenantId(),target);
        lockActive(actor.tenantId(),actor.id,actor.role,actor.authVersion);
        if (!first && target != null && !target.equals(actor.id)) found = lockTarget(actor.tenantId(),target);
        if (!found) throw ApiFailure.missing();
    }

    void lockActive(UUID tenant, UUID id, String role, long version) {
        if (jdbc.queryForList("""
                select id from user_account where tenant_id=? and id=? and active and not must_change_password
                and role=? and auth_version=? for share
                """, UUID.class, tenant,id,role,version).isEmpty())
            throw ApiFailure.revoked();
    }

    private boolean lockTarget(UUID tenant, UUID id) {
        return !jdbc.queryForList("select id from user_account where tenant_id=? and id=? for update",
                UUID.class,tenant,id).isEmpty();
    }

    public void create(UUID tenant, UUID id, String name, String email, String role, String hash) {
        jdbc.update("""
                insert into user_account (tenant_id,id,name,email,role,password_hash,active,must_change_password)
                values (?,?,?,?,?,?,true,true)
                """,tenant,id,name,email,role,hash);
    }

    public void edit(UUID tenant, UUID id, String name, String email, String role) {
        long version=jdbc.queryForObject("""
                update user_account set name=?, email=?, role=?, version=version+1,
                auth_version=auth_version+case when email<>? or role<>? then 1 else 0 end
                where tenant_id=? and id=? returning auth_version
                """,Long.class,name,email,role,email,role,tenant,id);
        events.publishEvent(new br.com.comanda.shared.EventRegistry.AccountCut(id,version));
    }

    public void status(UUID tenant, UUID id, boolean active) {
        long version=jdbc.queryForObject("""
                update user_account set active=?, version=version+1, auth_version=auth_version+?
                where tenant_id=? and id=? returning auth_version
                """,Long.class,active,active?0:1,tenant,id);
        events.publishEvent(new br.com.comanda.shared.EventRegistry.AccountCut(id,version));
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Tokens.java

~~~~~~java
package br.com.comanda.identity;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class Tokens {
    private final Algorithm algorithm;
    private final Accounts accounts;
    private final Duration ttl;

    Tokens(@Value("${JWT_SECRET:}") String secret, @Value("${JWT_TTL_HOURS:12}") int hours, Accounts accounts) {
        if (!secret.equals(secret.strip()) || secret.strip().getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("JWT_SECRET requer pelo menos 32 bytes UTF-8 e não aceita espaços nas pontas.");
        }
        if (hours <= 0) throw new IllegalStateException("JWT_TTL_HOURS deve ser positivo.");
        ttl = Duration.ofHours(hours);
        algorithm = Algorithm.HMAC256(secret);
        this.accounts = accounts;
    }

    record LoginResult(Identity identity, String token, long expiresAt) {}

    LoginResult issue(Account account) {
        Identity identity = account.identity();
        Instant expiry = Instant.now().plus(ttl);
        String token = JWT.create().withJWTId(UUID.randomUUID().toString())
                .withIssuer("comanda-digital").withSubject(account.id.toString())
                .withClaim("role", account.role)
                .withClaim("tenant_id", Objects.toString(identity.tenantId(), "global"))
                .withClaim("auth_version", account.authVersion)
                .withExpiresAt(expiry).sign(algorithm);
        return new LoginResult(identity, token, expiry.getEpochSecond());
    }

    Account authenticate(String bearer) {
        if (bearer == null || !bearer.startsWith("Bearer ")) return null;
        try {
            var jwt = JWT.require(algorithm).withIssuer("comanda-digital").withClaimPresence("exp")
                    .build().verify(bearer.substring(7));
            if (jwt.getSubject() == null || jwt.getExpiresAt() == null) return null;
            return accounts.findById(UUID.fromString(jwt.getSubject()))
                    .filter(Account::enabled)
                    .filter(a -> a.role.equals(jwt.getClaim("role").asString()))
                    .filter(a -> Objects.toString(a.identity().tenantId(), "global").equals(jwt.getClaim("tenant_id").asString()))
                    .filter(a -> Objects.equals(a.authVersion, jwt.getClaim("auth_version").asLong()))
                    .map(a -> { a.expiresAt = jwt.getExpiresAtAsInstant(); return a; })
                    .orElse(null);
        } catch (JWTVerificationException | IllegalArgumentException e) {
            return null;
        }
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/kitchen/Kitchen.java

~~~~~~java
package br.com.comanda.kitchen;

import br.com.comanda.identity.Account;
import br.com.comanda.ordering.*;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.StoreInput;
import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

@RestController
record Kitchen(Commands commands,Items items,NamedParameterJdbcTemplate db) {
    record Advance(Long version,String productionStatus) {}

    @PostMapping(value="/kitchen/items/{id}/advance",consumes="application/json")
    Object advance(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var request=commands.keys().read(http,Advance.class);
        UUID target=StoreInput.uuid(id);
        var body=request.body();
        Commands.revision(body.version);
        var step=switch(body.productionStatus) {
            case "IN_PROGRESS" -> Items.Step.START;
            case "READY" -> Items.Step.READY;
            case null, default -> throw ApiFailure.invalid("productionStatus");
        };
        return commands.run(actor,"ADVANCE_ITEM",target,request,200,c->items.advance(c,target,body.version,step));
    }

    @GetMapping("/kitchen/items")
    Object queue(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        var page=Listing.parse(db,actor.tenantId(),query,"destination");
        return cards(page,"i.production_status in ('PENDING','IN_PROGRESS')"+
                page.filter("destination","BAR|KITCHEN","i.destination_snapshot"),"b.sent_at,i.id");
    }

    @GetMapping("/orders/ready-items")
    Object ready(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        return cards(Listing.parse(db,actor.tenantId(),query),"i.production_status='READY'","i.ready_at,i.id");
    }

    private Object cards(Listing page,String filter,String order) {
        return page.list("""
                select o.id as "orderId",o.number,o.service_type as "serviceType",t.label as "tableLabel",
                o.customer_label as "customerLabel",b.id as "batchId",i.id as "itemId",i.product_name_snapshot as "productName",
                i.quantity,i.destination_snapshot as destination,i.notes,b.sent_at as "sentAt",i.started_at as "startedAt",
                i.ready_at as "readyAt",i.production_status as "productionStatus",i.version
                ""","""
                from order_item i join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                join customer_order o on o.tenant_id=b.tenant_id and o.id=b.order_id
                left join dining_table t on t.tenant_id=o.tenant_id and t.id=o.table_id
                where i.tenant_id=:tenant and
                """+filter,order);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Batches.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.catalog.Sales;
import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.StoreInput;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
record Batches(Orders orders, Sales sales) {
    record Line(UUID productId,Integer quantity,String expectedUnitPrice,String notes) {}
    record Batch(Long version,List<Line> items) {
        void validate() {
            Commands.revision(version);
            if (items==null || items.isEmpty() || items.size()>50) throw ApiFailure.invalid("items");
            for (var line:items) {
                if (line.productId==null || line.quantity==null || line.quantity<1 || line.quantity>999 ||
                        line.expectedUnitPrice==null) throw ApiFailure.invalid("items");
                StoreInput.decimal(line.expectedUnitPrice,false);
                if (line.notes!=null) StoreInput.text(line.notes,"notes",250);
            }
        }
    }

    static BigDecimal total(Line line,BigDecimal price) {
        if (!price.toPlainString().equals(line.expectedUnitPrice))
            throw new ApiFailure(409,"PRICE_CHANGED","O preço mudou. Revise os valores.");
        return price.multiply(BigDecimal.valueOf(line.quantity));
    }

    static BigDecimal accumulate(BigDecimal subtotal,BigDecimal batch) {
        var sum=subtotal.add(batch);
        if (sum.compareTo(new BigDecimal("999999999999999999.99"))>0)
            throw new ApiFailure(409,"ORDER_LIMIT_EXCEEDED","Limite da comanda excedido.");
        return sum;
    }

    Object send(Commands.Context ctx,UUID target,Batch batch) {
        UUID tenant=ctx.tenant(), id=UUID.randomUUID();
        var order=orders.lock(ctx,target,batch.version,false);
        if (!order.status().equals("OPEN")) throw Commands.invalidState();
        var products=sales.lock(tenant,batch.items.stream().map(Line::productId).collect(Collectors.toSet()));
        var lines=new ArrayList<br.com.comanda.shared.Signal.Line>();
        var ids=new ArrayList<UUID>();
        var rows=new ArrayList<Object[]>();
        var amount=BigDecimal.ZERO;
        for (var line:batch.items) {
            var product=products.get(line.productId);
            var value=total(line,product.price());
            amount=amount.add(value);
            UUID item=UUID.randomUUID();
            ids.add(item);
            lines.add(new br.com.comanda.shared.Signal.Line(item,product.destination()));
            rows.add(new Object[]{tenant,item,id,line.productId,product.variant(),product.name(),product.price(),
                    line.quantity,value,product.destination(),line.notes});
        }
        var subtotal=accumulate(orders.subtotal(tenant,target),amount);
        var db=orders.db();
        var sent=db.queryForObject("""
                insert into order_batch(tenant_id,id,order_id,sent_by) values (?,?,?,?) returning sent_at
                """,Timestamp.class,tenant,id,target,ctx.actor()).toInstant();
        db.batchUpdate("""
                insert into order_item(tenant_id,id,batch_id,product_id,product_variant_id,product_name_snapshot,
                  unit_price_snapshot,quantity,total_price_snapshot,destination_snapshot,notes)
                values (?,?,?,?,?,?,?,?,?,?,?)
                """,rows);
        db.update("update customer_order set version=version+1 where tenant_id=? and id=?",tenant,target);
        orders.audit().record(ctx.audit(),tenant,"ORDER_BATCH",id,"BATCH_SENT",Map.of("orderId",target,
                "lineCount",rows.size(),"total",amount.toPlainString(),"version",Map.of("before",batch.version,"after",batch.version+1)));
        orders.events().publishEvent(br.com.comanda.shared.Signal.batch(tenant,target,id,sent,lines));
        var result=order.state("OPEN",batch.version+1);
        result.putAll(Map.of("batchId",id,"itemIds",ids,"sentAt",sent,"subtotal",subtotal.toPlainString()));
        return result;
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Commands.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.audit.Audit;
import br.com.comanda.identity.Account;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.StoreCommands;
import java.util.*;
import java.util.function.Function;
import org.postgresql.util.PSQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public record Commands(StoreCommands store, Idempotency keys) {
    public record Context(UUID tenant, Audit.Command audit) {
        public UUID actor() { return audit.actor(); }
    }

    public Object run(Account actor,String operation,UUID target,Idempotency.Request<?> request,int status,
                      Function<Context,?> work) {
        var reservation=keys.prepare(actor.tenantId(),actor.id(),operation,target,request);
        var ctx=new Context(actor.tenantId(),new Audit.Command(actor.id(),actor.role(),UUID.randomUUID()));
        try {
            return store.write(actor,null,() -> {
                actor.checkExpiry();
                return keys.execute(reservation,actor::checkExpiry,status,() -> work.apply(ctx));
            },true);
        } catch (DataIntegrityViolationException e) {
            if (e.getMostSpecificCause() instanceof PSQLException pg && "23505".equals(pg.getSQLState())
                    && pg.getServerErrorMessage()!=null) {
                String name=pg.getServerErrorMessage().getConstraint();
                if ("uq_active_table_order".equals(name)) throw Orders.alreadyOpen();
                if ("uq_payment_single_order".equals(name)) throw invalidState();
            }
            throw e;
        }
    }

    public static void revision(Long value) {
        if (value==null || value<0 || value>9007199254740991L) throw ApiFailure.invalid("version");
    }

    public static ApiFailure invalidState() {
        return new ApiFailure(409,"INVALID_TRANSITION","A situação atual não permite esta ação.");
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Items.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.audit.Audit;
import br.com.comanda.identity.Account;
import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.*;
import jakarta.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public record Items(Commands commands,JdbcTemplate db,Audit audit,org.springframework.context.ApplicationEventPublisher events) {
    public enum Step {
        START("PENDING","IN_PROGRESS","started","b.sent_at","ITEM_STARTED"),
        READY("IN_PROGRESS","READY","ready","i.started_at","ITEM_READY"),
        DELIVER("READY","DELIVERED","delivered","i.ready_at","ITEM_DELIVERED");

        final String from,to,column,previous,event;
        Step(String from,String to,String column,String previous,String event) {
            this.from=from; this.to=to; this.column=column; this.previous=previous; this.event=event;
        }
    }

    @PostMapping(value="/orders/items/{id}/deliver",consumes="application/json")
    Object deliver(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var request=commands.keys().read(http,OrderController.Revision.class);
        UUID target=StoreInput.uuid(id);
        Commands.revision(request.body().version());
        return commands.run(actor,"DELIVER_ITEM",target,request,200,c->advance(c,target,request.body().version(),Step.DELIVER));
    }

    public Object advance(Commands.Context ctx,UUID id,long version,Step step) {
        var rows=db.queryForList("""
                update order_item i set production_status=?,version=version+1,
                %1$s_by=?,%1$s_at=greatest(clock_timestamp(),%2$s)
                from order_batch b where b.id=i.batch_id and b.tenant_id=i.tenant_id
                and i.tenant_id=? and i.id=? and i.version=? and i.production_status=?
                returning b.order_id,i.destination_snapshot,i.batch_id,i.%1$s_at as changed
                """.formatted(step.column,step.previous),step.to,ctx.actor(),ctx.tenant(),id,version,step.from);
        if (rows.isEmpty()) {
            long current=db.queryForList("select version from order_item where tenant_id=? and id=?",
                    Long.class,ctx.tenant(),id).stream().findFirst().orElseThrow(ApiFailure::missing);
            StoreCommands.check(current,version);
            throw Commands.invalidState();
        }
        var row=rows.getFirst();
        events.publishEvent(br.com.comanda.shared.Signal.item(ctx.tenant(),step.event,(UUID)row.get("order_id"),
                id,(String)row.get("destination_snapshot"),((Timestamp)row.get("changed")).toInstant()));
        audit.record(ctx.audit(),ctx.tenant(),"ORDER_ITEM",id,step.event,Map.of("batchId",row.get("batch_id"),
                "productionStatus",Map.of("before",step.from,"after",step.to),"version",Map.of("before",version,"after",version+1)));
        return Map.of("itemId",id,"productionStatus",step.to,"version",version+1,"changedAt",((Timestamp)row.get("changed")).toInstant());
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/OrderController.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.identity.Account;
import br.com.comanda.shared.ApiFailure;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping(value="/orders",consumes="application/json")
record OrderController(Commands commands,Orders orders,Batches batches) {
    record Open(String serviceType, UUID tableId, String customerLabel) {}
    public record Revision(Long version) {}
    record Cancel(Long version,String reason) {}

    @PostMapping
    Object open(@AuthenticationPrincipal Account actor,HttpServletRequest http) {
        var request=commands.keys().read(http,Open.class);
        var body=request.body();
        if ("TABLE".equals(body.serviceType) && body.tableId!=null && body.customerLabel==null ||
                "COUNTER".equals(body.serviceType) && body.tableId==null && body.customerLabel!=null) {
            if (body.customerLabel!=null) text(body.customerLabel,"customerLabel",80);
            return commands.run(actor,"OPEN_ORDER",null,request,201,c->orders.open(c,body.tableId,body.customerLabel));
        }
        throw ApiFailure.invalid("serviceType");
    }

    @PostMapping("/{id}/batches")
    Object send(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        UUID target=uuid(id);
        var request=commands.keys().read(http,Batches.Batch.class);
        request.body().validate();
        return commands.run(actor,"SEND_BATCH",target,request,201,c->batches.send(c,target,request.body()));
    }

    @PostMapping("/{id}/{action:closing|reopen}")
    Object change(@AuthenticationPrincipal Account actor,@PathVariable String id,@PathVariable String action,HttpServletRequest http) {
        UUID target=uuid(id);
        var request=commands.keys().read(http,Revision.class);
        Commands.revision(request.body().version);
        boolean closing=action.equals("closing");
        return commands.run(actor,closing?"REQUEST_BILL":"REOPEN_ORDER",target,request,200,
                c->orders.change(c,orders.lock(c,target,request.body().version,true),closing?"CLOSING":"OPEN",null));
    }

    @PostMapping("/{id}/cancel")
    Object cancel(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        UUID target=uuid(id);
        var request=commands.keys().read(http,Cancel.class);
        var body=request.body();
        Commands.revision(body.version);
        if (body.reason==null) throw ApiFailure.invalid("reason");
        text(body.reason,"reason",250);
        return commands.run(actor,"CANCEL_EMPTY_ORDER",target,request,200,
                c->orders.change(c,orders.lock(c,target,body.version,true),"CANCELLED",body.reason));
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/OrderViews.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.identity.Account;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.StoreInput;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.*;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

@RestController
class OrderViews {
    private final NamedParameterJdbcTemplate db;
    OrderViews(NamedParameterJdbcTemplate db) { this.db=db; }

    @GetMapping("/orders/tables")
    Object tables(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        var page=Listing.parse(db,actor.tenantId(),query,"state");
        String state="case when o.id is null then 'FREE' when o.status='OPEN' then 'OCCUPIED' else 'CLOSING' end";
        return page.list("select t.id as \"tableId\",t.label,t.capacity,o.id as \"orderId\",o.number,"+state+" as state ","""
                from dining_table t left join customer_order o on t.tenant_id=o.tenant_id and t.id=o.table_id
                and o.service_type='TABLE' and o.status in ('OPEN','CLOSING') where t.tenant_id=:tenant and t.active
                """+page.filter("state","FREE|OCCUPIED|CLOSING",state),"t.label,t.id");
    }

    private static final String SUMMARY="""
            select o.id as "orderId",o.number,o.status,o.version,o.opened_at as "openedAt",
            o.service_type as "serviceType",t.label as "tableLabel",o.customer_label as "customerLabel"
            """;
    private static final String TABLE=" left join dining_table t on t.tenant_id=o.tenant_id and t.id=o.table_id ";

    @GetMapping("/orders")
    Object list(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        var page=Listing.parse(db,actor.tenantId(),query,"serviceType","status");
        String from=" from customer_order where tenant_id=:tenant and status in ('OPEN','CLOSING')"+
                page.filter("serviceType","TABLE|COUNTER","service_type")+page.filter("status","OPEN|CLOSING","status");
        return page.result("with orders as materialized (select *"+from+
                " order by opened_at,id limit :size offset :offset) "+SUMMARY+"""
                ,cast(coalesce(sum(i.total_price_snapshot),0.00) as text) as subtotal from orders o
                """+TABLE+"""
                left join order_batch b on b.tenant_id=o.tenant_id and b.order_id=o.id
                left join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                group by o.id,o.number,o.status,o.version,o.opened_at,o.service_type,t.label,o.customer_label
                order by o.opened_at,o.id
                """,from);
    }

    @GetMapping("/orders/{id}")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object detail(@AuthenticationPrincipal Account actor,@PathVariable String id,@RequestParam MultiValueMap<String,String> query) {
        StoreInput.noQuery(query);
        var page=Listing.parse(db,actor.tenantId(),query);
        page.params().put("id",StoreInput.uuid(id));
        var order=page.rows(SUMMARY+" from customer_order o"+TABLE+"where o.tenant_id=:tenant and o.id=:id")
                .stream().findFirst().orElseThrow(ApiFailure::missing);
        var rows=page.rows("""
                select b.id as "batchId",b.sent_at as "sentAt",i.id as "itemId",i.product_name_snapshot as "productName",
                i.quantity,i.notes,i.destination_snapshot as destination,cast(i.unit_price_snapshot as text) as "unitPrice",
                cast(i.total_price_snapshot as text) as "totalPrice",i.production_status as "productionStatus",i.version
                from order_batch b join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                where b.tenant_id=:tenant and b.order_id=:id order by b.sent_at,b.id,i.id
                """);
        order.put("items",rows);
        order.put("subtotal",rows.stream().map(row->new BigDecimal((String)row.get("totalPrice")))
                .reduce(new BigDecimal("0.00"),BigDecimal::add).toPlainString());
        return order;
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Orders.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.audit.Audit;
import br.com.comanda.ordering.Commands.Context;
import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.StoreCommands;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public record Orders(JdbcTemplate db, Audit audit, org.springframework.context.ApplicationEventPublisher events) {
    public record Order(UUID id,String number,UUID table,String status,long version) {
        public String type() { return table==null?"COUNTER":"TABLE"; }
        public Map<String,Object> state(String next,long revision) {
            return new HashMap<>(Map.of("orderId",id,"number",number,"status",next,"version",revision));
        }
    }

    static ApiFailure alreadyOpen() {
        return new ApiFailure(409,"TABLE_IN_USE","Esta mesa já possui uma comanda aberta.");
    }

    static boolean hasActiveOrder(JdbcTemplate db,UUID tenant,UUID table) {
        return db.queryForObject("""
                select exists(select from customer_order where tenant_id=? and table_id=?
                and service_type='TABLE' and status in ('OPEN','CLOSING'))
                """,Boolean.class,tenant,table);
    }

    private boolean lockTable(UUID tenant,UUID table) {
        return db.queryForList("select active from dining_table where tenant_id=? and id=? for update",
                Boolean.class,tenant,table).stream().findFirst().orElseThrow(ApiFailure::missing);
    }

    Object open(Context ctx,UUID table,String label) {
        if (table!=null) {
            if (!lockTable(ctx.tenant(),table)) throw new ApiFailure(409,"TABLE_INACTIVE","Mesa inativa.");
            if (hasActiveOrder(db,ctx.tenant(),table)) throw alreadyOpen();
        }
        UUID id=UUID.randomUUID();
        for (int attempt=0;attempt<8;attempt++) {
            String number=String.valueOf(ThreadLocalRandom.current().nextInt(100000000,1000000000));
            Order order=new Order(id,number,table,"OPEN",0);
            if (!db.queryForList("""
                    insert into customer_order(id,tenant_id,number,service_type,table_id,customer_label,opened_by)
                    values (?,?,?,?,?,?,?) on conflict (tenant_id,number) do nothing returning id
                    """,UUID.class,id,ctx.tenant(),number,order.type(),table,label,ctx.actor()).isEmpty()) {
                event(ctx,order,"OPEN","ORDER_OPENED",null);
                return order.state("OPEN",0);
            }
        }
        throw new ApiFailure(503,"UNAVAILABLE","Tente novamente.");
    }

    public Order lock(Context ctx,UUID id,long version,boolean includeTable) {
        UUID table=null;
        if (includeTable) {
            var rows=db.queryForList("select table_id from customer_order where tenant_id=? and id=?",UUID.class,ctx.tenant(),id);
            if (rows.isEmpty()) throw ApiFailure.missing();
            table=rows.getFirst();
            if (table!=null) lockTable(ctx.tenant(),table);
        }
        Order order=db.query("""
                select number,table_id,status,version from customer_order where tenant_id=? and id=? for update
                """,(rs,n)->new Order(id,rs.getString(1),rs.getObject(2,UUID.class),rs.getString(3),rs.getLong(4)),
                ctx.tenant(),id).stream().findFirst().orElseThrow(ApiFailure::missing);
        if (includeTable && !Objects.equals(order.table,table)) throw Commands.invalidState();
        StoreCommands.check(order.version,version);
        if (!List.of("OPEN","CLOSING").contains(order.status)) throw Commands.invalidState();
        return order;
    }

    public BigDecimal subtotal(UUID tenant, UUID order) {
        return db.queryForObject("""
                select coalesce(sum(i.total_price_snapshot),0.00) from order_batch b
                join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                where b.tenant_id=? and b.order_id=?
                """,BigDecimal.class,tenant,order);
    }

    Object change(Context ctx,Order order,String next,String reason) {
        if (next.equals(order.status)) throw Commands.invalidState();
        if ("CLOSING".equals(next) && subtotal(ctx.tenant(),order.id).signum()==0) throw Commands.invalidState();
        if ("CANCELLED".equals(next) && subtotal(ctx.tenant(),order.id).signum()!=0) throw Commands.invalidState();
        if (db.queryForObject("select exists(select from payment where tenant_id=? and order_id=?)",
                Boolean.class,ctx.tenant(),order.id)) throw Commands.invalidState();
        return transition(ctx,order,next,reason);
    }

    public Map<String,Object> close(Context ctx,Order order) {
        if ("OPEN".equals(order.status))
            db.update("update customer_order set status='CLOSING' where tenant_id=? and id=?",ctx.tenant(),order.id);
        return transition(ctx,order,"CLOSED",null);
    }

    private Map<String,Object> transition(Context ctx,Order order,String next,String reason) {
        boolean end=next.equals("CLOSED") || next.equals("CANCELLED");
        db.update("""
                update customer_order set status=?,version=version+1,cancellation_reason=?,closed_by=?,
                closed_at=case when ? then greatest(clock_timestamp(),opened_at) end where tenant_id=? and id=?
                """,next,reason,end?ctx.actor():null,end,ctx.tenant(),order.id);
        event(ctx,order,next,switch(next) {
            case "OPEN" -> "ORDER_REOPENED";
            case "CLOSING" -> "BILL_REQUESTED";
            case "CANCELLED" -> "EMPTY_ORDER_CANCELLED";
            case "CLOSED" -> "ORDER_CLOSED";
            default -> throw new IllegalStateException();
        },reason);
        return order.state(next,order.version+1);
    }

    private void event(Context ctx,Order order,String next,String action,String reason) {
        var changes=new HashMap<String,Object>();
        changes.put("serviceType",order.type());
        if (order.table!=null) changes.put("tableId",order.table);
        boolean opening="ORDER_OPENED".equals(action);
        changes.put("status",opening?next:Map.of("before",order.status,"after",next));
        changes.put("version",opening?0:Map.of("before",order.version,"after",order.version+1));
        events.publishEvent(br.com.comanda.shared.Signal.order(ctx.tenant(),action,order.id));
        audit.record(ctx.audit(),ctx.tenant(),"CUSTOMER_ORDER",order.id,action,changes,reason);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Tables.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.*;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/tables")
class Tables extends StoreCollection<Tables.Create,Tables.Update> {
    record Create(@NotNull String label, @NotNull @Positive Integer capacity) {}
    record Update(@NotNull String label, @NotNull @Positive Integer capacity, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) implements Edit {}

    private final org.springframework.context.ApplicationEventPublisher events;

    Tables(StoreCommands commands, org.springframework.context.ApplicationEventPublisher events) {
        super(commands,"dining_table","r.label,r.capacity,r.created_at as \"createdAt\",r.updated_at as \"updatedAt\"",
                "","label","TABLE","label","capacity","active","version");
        this.events=events;
    }

    protected void validateCreate(Create input) { text(input.label,"label",50); }
    protected void validateUpdate(Update input) { text(input.label,"label",50); }

    protected void transition(UUID tenant, UUID id, boolean active, Map<String,Object> current) {
        if (!active && Orders.hasActiveOrder(commands.jdbc(),tenant,id))
            throw new ApiFailure(409,"TABLE_IN_USE","Encerre a comanda antes de desativar a mesa.");
        super.transition(tenant,id,active,current);
        signal(tenant,active?"TABLE_ACTIVATED":"TABLE_DEACTIVATED",id);
    }

    protected void insert(UUID tenant, UUID id, Create input, String ignored) {
        commands.jdbc().update("insert into dining_table (tenant_id,id,label,capacity) values (?,?,?,?)",
                tenant,id,input.label,input.capacity);
        signal(tenant,"TABLE_CREATED",id);
    }

    protected boolean unchanged(Update input, Map<String,Object> row) {
        return input.label.equals(row.get("label")) && input.capacity.equals(row.get("capacity"));
    }

    protected void update(UUID tenant, UUID id, Update input, Map<String,Object> current) {
        commands.jdbc().update("""
                update dining_table set label=?,capacity=?,version=version+1,updated_at=clock_timestamp()
                where tenant_id=? and id=?
                """,input.label,input.capacity,tenant,id);
        if (!input.label.equals(current.get("label"))) {
            signal(tenant,"TABLE_LABEL_CHANGED",id);
            if (commands.jdbc().queryForObject("""
                    select exists(select 1 from customer_order o
                    join order_batch b on b.tenant_id=o.tenant_id and b.order_id=o.id
                    join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                    where o.tenant_id=? and o.table_id=? and i.production_status in ('PENDING','IN_PROGRESS'))
                    """,Boolean.class,tenant,id)) signal(tenant,"QUEUE_LABEL_CHANGED",null);
        } else if (Boolean.TRUE.equals(current.get("active"))) signal(tenant,"TABLE_UPDATED",id);
    }

    private void signal(UUID tenant,String type,UUID id) {
        events.publishEvent(br.com.comanda.shared.Signal.table(tenant,type,id));
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/ApiFailure.java

~~~~~~java
package br.com.comanda.shared;

import java.util.Map;

public final class ApiFailure extends RuntimeException {
    final int status;
    final Errors.Problem problem;

    public ApiFailure(int status, String code, String message) {
        this(status, new Errors.Problem(code, message, null));
    }

    private ApiFailure(int status, Errors.Problem problem) {
        this.status = status;
        this.problem = problem;
    }

    public static ApiFailure invalid(String field) {
        return new ApiFailure(400, new Errors.Problem("VALIDATION_ERROR", "Confira os dados informados.",
                Map.of(field, "Confira este campo.")));
    }

    public static ApiFailure missing() { return new ApiFailure(404,"NOT_FOUND","Cadastro não encontrado."); }
    public static ApiFailure denied() { return new ApiFailure(403,"FORBIDDEN","Acesso negado."); }
    public static ApiFailure revoked() { return new ApiFailure(401, Errors.INVALID); }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/Errors.java

~~~~~~java
package br.com.comanda.shared;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import tools.jackson.databind.ObjectMapper;

@RestControllerAdvice
public class Errors {
    private static final Logger log = LoggerFactory.getLogger(Errors.class);
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Problem(String code, String message, Map<String, String> fields) {}

    public static final Problem INVALID = new Problem("INVALID_SESSION", "Sessão inválida. Entre novamente.", null);
    public static final Problem UNAVAILABLE = new Problem("UNAVAILABLE", "Serviço indisponível. Tente novamente.", null);

    public static void write(HttpServletResponse response, int status, Problem problem, ObjectMapper mapper) throws IOException {
        if (response.isCommitted()) return;
        response.setStatus(status);
        response.setContentType("application/json");
        response.setHeader("Cache-Control", "private, no-store");
        mapper.writeValue(response.getOutputStream(), problem);
    }

    public static ResponseEntity<Problem> validation(Map<String, String> fields) {
        return ResponseEntity.badRequest().body(new Problem("VALIDATION_ERROR", "Confira os dados informados.", fields));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Problem> invalid(MethodArgumentNotValidException ex) {
        var fields = new LinkedHashMap<String, String>();
        ex.getBindingResult().getFieldErrors().forEach(e -> fields.put(e.getField(), "Confira este campo."));
        return validation(fields);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<Problem> malformed() {
        return validation(null);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<Problem> unsupported() {
        return ResponseEntity.status(415).body(new Problem("UNSUPPORTED_MEDIA_TYPE", "Envie os dados em JSON.", null));
    }

    @ExceptionHandler(ApiFailure.class)
    ResponseEntity<Problem> rejected(ApiFailure ex) {
        if (ex.status==429) return ResponseEntity.status(429).header("Retry-After","5").body(ex.problem);
        return ResponseEntity.status(ex.status).body(ex.problem);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Problem> failure(Exception ex, jakarta.servlet.http.HttpServletRequest request, HttpServletResponse response) {
        if (response.isCommitted() || Boolean.TRUE.equals(request.getAttribute("admittedStream")) &&
                (request.getDispatcherType()==jakarta.servlet.DispatcherType.ASYNC ||
                 request.getDispatcherType()==jakarta.servlet.DispatcherType.ERROR)) return null;
        return serverFailure(ex);
    }

    public static ResponseEntity<Problem> serverFailure(Exception ex) {
        // A mensagem e a cadeia de causas podem conter parâmetros da requisição ou do SQL.
        log.error("Falha no servidor ({})", ex.getClass().getName());
        if (ex instanceof DataAccessException || ex instanceof CannotCreateTransactionException) {
            return ResponseEntity.status(503).body(UNAVAILABLE);
        }
        return ResponseEntity.status(500).body(new Problem("INTERNAL_ERROR", "Erro interno. Tente novamente.", null));
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/EventRegistry.java

~~~~~~java
package br.com.comanda.shared;

import jakarta.annotation.PreDestroy;
import jakarta.servlet.http.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import org.springframework.core.env.Environment;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.*;
import org.springframework.transaction.support.*;
import tools.jackson.databind.ObjectMapper;

@Component
public class EventRegistry {
    public record Access(UUID tenant, UUID actor, String role, long version, Instant expiry, Set<Signal.Channel> channels) {}
    public record AccountCut(UUID actor, long version) {}
    record TenantCut(UUID tenant, long generation) {}
    public record Ticket(String ticket, Instant expiresAt) {
        @Override public String toString() { return "Ticket"; }
    }
    public record Reservation(Access access, Instant deadline, long generation) {}

    private static class Index {
        final Map<UUID,Set<Reservation>> tenants=new HashMap<>(), accounts=new HashMap<>();
        final int accountLimit, tenantLimit, totalLimit;
        int size;

        Index(int account, int tenant, int total) {
            accountLimit=account;
            tenantLimit=tenant;
            totalLimit=total;
        }

        void add(Reservation entry) {
            var user=entry.access;
            if (size>=totalLimit || tenants.getOrDefault(user.tenant,Set.of()).size()>=tenantLimit ||
                    accounts.getOrDefault(user.actor,Set.of()).size()>=accountLimit)
                throw new ApiFailure(429,"EVENT_LIMIT_REACHED","Limite de conexões ou tickets atingido.");
            tenants.computeIfAbsent(user.tenant,k->new HashSet<>()).add(entry);
            accounts.computeIfAbsent(user.actor,k->new HashSet<>()).add(entry);
            size++;
        }

        void remove(Reservation entry) {
            var group=accounts.get(entry.access.actor);
            if (group==null || !group.remove(entry)) return;
            if (group.isEmpty()) accounts.remove(entry.access.actor);
            group=tenants.get(entry.access.tenant);
            group.remove(entry);
            if (group.isEmpty()) tenants.remove(entry.access.tenant);
            size--;
        }
    }

    private final Clock time;
    private final SecureRandom random=new SecureRandom();
    private final Index tickets, streams;
    private final Map<String,Reservation> hashes=new HashMap<>();
    private final Map<Reservation,String> keys=new HashMap<>();
    private final Map<Reservation,EventStream> active=new HashMap<>();
    private final ScheduledThreadPoolExecutor clock=new ScheduledThreadPoolExecutor(2);
    private final ExecutorService writers;
    private final int frames, bytes;
    private final ObjectMapper mapper;
    private final ApplicationEventPublisher events;
    private long generation;

    static int limit(Environment env,String key,int value) {
        int n=env.getProperty("events."+key,Integer.class,value);
        if (n<1) throw new IllegalArgumentException(key);
        return n;
    }

    @org.springframework.beans.factory.annotation.Autowired
    EventRegistry(ObjectMapper mapper, ApplicationEventPublisher events,Environment env) {
        this(mapper,events,env,Clock.systemUTC());
    }

    EventRegistry(ObjectMapper mapper, ApplicationEventPublisher events,Environment env, Clock time) {
        this.time=time;
        this.mapper=mapper;
        this.events=events;
        tickets=new Index(limit(env,"tickets.account",8),limit(env,"tickets.tenant",256),limit(env,"tickets.total",4096));
        streams=new Index(limit(env,"streams.account",6),limit(env,"streams.tenant",64),limit(env,"streams.total",256));
        frames=limit(env,"frames",16);
        bytes=limit(env,"bytes",8192);
        int threads=limit(env,"writers",32);
        writers=new ThreadPoolExecutor(threads,threads,30,TimeUnit.SECONDS,new ArrayBlockingQueue<>(streams.totalLimit));
        clock.setRemoveOnCancelPolicy(true);
        clock.scheduleWithFixedDelay(this::clean,5,5,TimeUnit.SECONDS);
    }

    private static String digest(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.US_ASCII)));
        } catch (NoSuchAlgorithmException impossible) { throw new IllegalStateException(); }
    }

    synchronized void clean() {
        var now=time.instant();
        keys.keySet().stream().filter(e->!now.isBefore(e.deadline)).toList().forEach(this::remove);
    }

    private void compensate(Reservation entry) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCompletion(int status) {
                if (status!=STATUS_COMMITTED) remove(entry);
            }
        });
    }

    public synchronized Ticket issue(Access access) {
        var now=time.instant();
        if (!now.isBefore(access.expiry)) throw ApiFailure.revoked();
        var entry=new Reservation(access,Collections.min(List.of(access.expiry,now.plusSeconds(30))),++generation);
        byte[] value=new byte[32];
        String token, key;
        do {
            random.nextBytes(value);
            token=Base64.getUrlEncoder().withoutPadding().encodeToString(value);
            key=digest(token);
        } while (hashes.containsKey(key));
        tickets.add(entry);
        keys.put(entry,key);
        hashes.put(key,entry);
        compensate(entry);
        return new Ticket(token,entry.deadline);
    }

    public synchronized Reservation consume(String token) {
        if (token==null || !token.matches("[A-Za-z0-9_-]{43}")) throw ApiFailure.revoked();
        var entry=hashes.get(digest(token));
        if (entry==null) throw ApiFailure.revoked();
        remove(entry);
        if (!time.instant().isBefore(entry.deadline)) throw ApiFailure.revoked();
        return entry;
    }

    public synchronized void reserve(Reservation entry) {
        if (!time.instant().isBefore(entry.deadline)) throw ApiFailure.revoked();
        streams.add(entry);
        compensate(entry);
    }

    public synchronized void activate(Reservation entry, HttpServletRequest request, HttpServletResponse response) {
        if (!streams.accounts.getOrDefault(entry.access.actor,Set.of()).contains(entry) ||
                !time.instant().isBefore(entry.deadline)) {
            remove(entry);
            throw ApiFailure.revoked();
        }
        var stream=new EventStream(clock,writers,frames,time,entry.access.expiry,()->remove(entry));
        active.put(entry,stream);
        try { stream.start(request,response); }
        catch (Exception failure) {
            boolean committed=response.isCommitted();
            remove(entry);
            if (!committed) {
                request.removeAttribute("admittedStream");
                response.setContentType("application/json");
                throw new ApiFailure(503,"UNAVAILABLE","Serviço indisponível. Tente novamente.");
            }
        }
    }

    private synchronized void remove(Reservation entry) {
        var key=keys.remove(entry);
        if (key!=null) {
            hashes.remove(key);
            tickets.remove(entry);
        } else {
            streams.remove(entry);
            var stream=active.remove(entry);
            if (stream!=null) stream.close();
        }
    }

    public synchronized void revokeTenantAfterCommit(UUID tenant) {
        events.publishEvent(new TenantCut(tenant,generation));
    }

    @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT)
    public synchronized void revoke(AccountCut cut) {
        for (var index:List.of(tickets,streams))
            List.copyOf(index.accounts.getOrDefault(cut.actor,Set.of())).stream()
                    .filter(e->e.access.version<cut.version).forEach(this::remove);
    }

    @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT)
    public synchronized void revoke(TenantCut cut) {
        for (var index:List.of(tickets,streams))
            List.copyOf(index.tenants.getOrDefault(cut.tenant,Set.of())).stream()
                    .filter(e->e.generation<=cut.generation).forEach(this::remove);
    }

    @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT)
    public void deliver(Signal signal) {
        List<EventStream> targets;
        synchronized (this) {
            targets=streams.tenants.getOrDefault(signal.tenant(),Set.of()).stream()
                    .filter(e->!Collections.disjoint(e.access.channels,signal.channels()))
                    .map(active::get).filter(Objects::nonNull).toList();
        }
        if (targets.isEmpty()) return;
        byte[] frame;
        try {
            frame=("event: change\ndata: "+mapper.writeValueAsString(signal.change())+"\n\n").getBytes(StandardCharsets.UTF_8);
            if (frame.length>bytes) throw new IllegalStateException();
        } catch (RuntimeException failure) {
            targets.forEach(EventStream::stop);
            return;
        }
        for (var target:targets) {
            try { target.offer(frame); }
            catch (RuntimeException failure) { target.stop(); }
        }
    }

    @PreDestroy synchronized void shutdown() {
        List.copyOf(active.keySet()).forEach(this::remove);
        writers.shutdownNow();
        clock.shutdown();
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/EventStream.java

~~~~~~java
package br.com.comanda.shared;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.concurrent.*;

final class EventStream implements WriteListener, AsyncListener {
    private static final byte[] HEARTBEAT="event: heartbeat\ndata: {}\n\n".getBytes(StandardCharsets.UTF_8);
    private final ScheduledExecutorService clock;
    private final Executor writers;
    private final ArrayBlockingQueue<byte[]> queue;
    private final Clock time;
    private final Instant expiry;
    private final Runnable unregister;
    private AsyncContext context;
    private ServletOutputStream output;
    private ScheduledFuture<?> heartbeat, deadline, stalled;
    private boolean closed, ready, writing;

    EventStream(ScheduledExecutorService clock, Executor writers, int frames, Clock time, Instant expiry, Runnable unregister) {
        this.clock=clock;
        this.writers=writers;
        queue=new ArrayBlockingQueue<>(frames);
        this.time=time;
        this.expiry=expiry;
        this.unregister=unregister;
    }

    void start(HttpServletRequest request,HttpServletResponse response) throws IOException {
        response.setContentType("text/event-stream");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("X-Accel-Buffering","no");
        request.setAttribute("admittedStream",true);
        context=request.startAsync();
        context.setTimeout(1800000);
        context.addListener(this);
        output=context.getResponse().getOutputStream();
        queue.add(HEARTBEAT);
        heartbeat=clock.scheduleAtFixedRate(()->offer(HEARTBEAT),15,15,TimeUnit.SECONDS);
        deadline=clock.schedule(this::stop,Duration.between(time.instant(),expiry).toNanos(),TimeUnit.NANOSECONDS);
        output.setWriteListener(this);
    }

    void offer(byte[] frame) {
        synchronized (this) {
            if (closed) return;
            if (queue.offer(frame)) {
                schedule();
                return;
            }
        }
        stop();
    }

    private void schedule() {
        if (writing || !ready || closed || queue.isEmpty()) return;
        writing=true;
        try { writers.execute(this::drain); }
        catch (RejectedExecutionException rejected) { clock.execute(this::stop); }
    }

    @Override public synchronized void onWritePossible() {
        if (stalled!=null) stalled.cancel(false);
        ready=true;
        schedule();
    }

    private void drain() {
        try {
            while (true) {
                synchronized (this) {
                    if (closed) return;
                    if (!time.instant().isBefore(expiry)) break;
                    // Verificar também depois do último flush, mesmo sem próximo quadro.
                    if (!output.isReady()) {
                        ready=writing=false;
                        stalled=clock.schedule(this::stop,5,TimeUnit.SECONDS);
                        return;
                    }
                    var frame=queue.poll();
                    if (frame==null) {
                        writing=false;
                        return;
                    }
                    output.write(frame);
                    output.flush();
                }
            }
        } catch (IOException | RuntimeException disconnected) {
            // Nunca registrar a URL da requisição.
        }
        stop();
    }

    void stop() { unregister.run(); }

    synchronized void close() {
        closed=true;
        queue.clear();
        if (heartbeat!=null) heartbeat.cancel(false);
        if (deadline!=null) deadline.cancel(false);
        if (stalled!=null) stalled.cancel(false);
        if (context!=null) clock.execute(()->{
            try { context.complete(); } catch (IllegalStateException alreadyComplete) { }
        });
    }

    @Override public void onError(Throwable failure) { stop(); }
    private void abort(AsyncEvent event) {
        stop();
        try { event.getAsyncContext().complete(); } catch (IllegalStateException alreadyComplete) { }
    }

    @Override public void onError(AsyncEvent event) { abort(event); }
    @Override public void onTimeout(AsyncEvent event) { abort(event); }
    @Override public void onComplete(AsyncEvent event) { stop(); }
    @Override public void onStartAsync(AsyncEvent event) {}
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/Health.java

~~~~~~java
package br.com.comanda.shared;

import org.springframework.boot.availability.ApplicationAvailability;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
record Health(ApplicationAvailability availability, JdbcTemplate jdbc) {
    @GetMapping("/health")
    ResponseEntity<Void> health() {
        if (availability.getReadinessState() != ReadinessState.ACCEPTING_TRAFFIC) {
            return ResponseEntity.status(503).build();
        }
        jdbc.queryForObject("select 1", Integer.class);
        return ResponseEntity.ok().build();
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/Idempotency.java

~~~~~~java
package br.com.comanda.shared;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.security.*;
import java.util.*;
import java.util.function.Supplier;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.*;

@Service
public record Idempotency(JdbcTemplate jdbc, ObjectMapper mapper) {
    public record Request<T>(UUID key, T body) {}
    public record Reservation(UUID tenant, UUID actor, String operation, UUID key, byte[] hash) {}

    public <T> Request<T> read(HttpServletRequest http, Class<T> type) {
        if (http.getContentType()==null || !http.getContentType().matches("(?i)application/json(?:\\s*;\\s*charset=utf-8)?"))
            throw new ApiFailure(415,"UNSUPPORTED_MEDIA_TYPE","Envie os dados em JSON.");
        var headers = Collections.list(http.getHeaders("Idempotency-Key"));
        if (headers.size()!=1 || !headers.getFirst().matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}")
                || http.getQueryString()!=null || !http.getParameterMap().isEmpty()) throw ApiFailure.invalid("request");
        try {
            int limit=128*1024;
            byte[] bytes=http.getInputStream().readNBytes(limit+1);
            if (bytes.length>limit) throw new ApiFailure(413,"PAYLOAD_TOO_LARGE","Envie menos dados.");
            var raw=java.nio.charset.StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString();
            JsonNode tree=mapper.readTree(raw);
            if (!tree.isObject()) throw ApiFailure.invalid("request");
            validate(tree);
            return new Request<>(UUID.fromString(headers.getFirst()),mapper.treeToValue(tree,type));
        } catch (IOException | tools.jackson.core.JacksonException | IllegalArgumentException ex) {
            throw ApiFailure.invalid("request");
        }
    }

    private static void validate(JsonNode node) {
        if (node.isFloatingPointNumber()) throw ApiFailure.invalid("request");
        if (node.isNull()) throw ApiFailure.invalid("request");
        if (node.isObject()) {
            for (var entry:node.properties()) {
                if (entry.getKey().endsWith("Id") && (!entry.getValue().isString() ||
                        !entry.getValue().asString().matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}")))
                    throw ApiFailure.invalid("id");
                validate(entry.getValue());
            }
        } else if (node.isArray()) node.forEach(Idempotency::validate);
    }

    // Somente records tipados, com ordem de componentes fixa e UUIDs normalizados.
    private record Payload(String operation, UUID target, Object body) {}
    public Reservation prepare(UUID tenant, UUID actor, String operation, UUID target, Request<?> request) {
        try {
            byte[] bytes=mapper.writeValueAsBytes(new Payload(operation,target,request.body()));
            return new Reservation(tenant,actor,operation,request.key(),MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    public ResponseEntity<JsonNode> execute(Reservation r, Runnable authorize, int status, Supplier<?> work) {
        UUID id=UUID.randomUUID();
        int inserted=jdbc.update("""
                insert into idempotency_record(id,tenant_id,actor_id,operation,idempotency_key,request_hash)
                values (?,?,?,?,?,?) on conflict (tenant_id,actor_id,operation,idempotency_key) do nothing
                """,id,r.tenant,r.actor,r.operation,r.key,r.hash);
        authorize.run();
        if (inserted==0) {
            var row=jdbc.queryForMap("""
                    select request_hash,response_status,response_body::text from idempotency_record
                    where tenant_id=? and actor_id=? and operation=? and idempotency_key=?
                    """,r.tenant,r.actor,r.operation,r.key);
            if (!Arrays.equals(r.hash,(byte[])row.get("request_hash")))
                throw new ApiFailure(409,"IDEMPOTENCY_CONFLICT","Esta chave já foi usada para outra ação.");
            return ResponseEntity.status((int)row.get("response_status")).body(mapper.readTree((String)row.get("response_body")));
        }
        String json=mapper.writeValueAsString(Objects.requireNonNull(work.get()));
        if (jdbc.update("update idempotency_record set response_status=?,response_body=?::jsonb where tenant_id=? and id=?",
                status,json,r.tenant,id)!=1) throw new IllegalStateException();
        return ResponseEntity.status(status).body(mapper.readTree(json));
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/Listing.java

~~~~~~java
package br.com.comanda.shared;

import java.sql.Timestamp;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.util.MultiValueMap;

public record Listing(NamedParameterJdbcTemplate db,Map<String,Object> params,int page,int size) {
    public static Listing parse(NamedParameterJdbcTemplate db,UUID tenant,MultiValueMap<String,String> query,String... filters) {
        var params=new HashMap<String,Object>();
        params.put("tenant",tenant);
        int page=0,size=20;
        for (var entry:query.entrySet()) {
            var key=entry.getKey();
            var values=entry.getValue();
            if (values.size()!=1 || values.getFirst()==null) throw ApiFailure.invalid("query");
            String value=values.getFirst();
            if (key.equals("page") || key.equals("size")) {
                if (!value.matches("[0-9]{1,8}")) throw ApiFailure.invalid(key);
                if (key.equals("page")) page=Integer.parseInt(value);
                else size=Integer.parseInt(value);
            } else if (List.of(filters).contains(key)) params.put(key,value);
            else throw ApiFailure.invalid("query");
        }
        if (size<1 || size>100 || page>21474836) throw ApiFailure.invalid("query");
        params.put("size",size);
        params.put("offset",size*page);
        return new Listing(db,params,page,size);
    }

    public String filter(String name,String allowed,String expression) {
        if (!params.containsKey(name)) return "";
        if (!params.get(name).toString().matches(allowed)) throw ApiFailure.invalid(name);
        return " and "+expression+"=:"+name;
    }

    public Object list(String select,String from,String order) {
        return result(select+from+" order by "+order+" limit :size offset :offset",from);
    }

    public Object result(String sql,String from) {
        var total=db.queryForObject("select count(*) "+from,params,Long.class);
        return page(rows(sql),total);
    }

    public Object page(List<?> items,long total) {
        return Map.of("page",page,"size",size,"items",items,"totalElements",total);
    }

    public List<Map<String,Object>> rows(String sql) {
        var rows=db.queryForList(sql,params);
        rows.forEach(row->row.replaceAll((k,v)->v instanceof Timestamp t?t.toInstant():v));
        return rows;
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/Signal.java

~~~~~~java
package br.com.comanda.shared;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.*;

public record Signal(UUID tenant, Set<Channel> channels, Change change) {
    public enum Channel { S, K, C }
    public record Line(UUID itemId, String destination) {}
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Change(UUID eventId, String type, Instant occurredAt, UUID orderId, UUID batchId,
                         List<Line> items, UUID itemId, String destination, UUID tableId) {}

    public static Signal order(UUID tenant, String type, UUID order) {
        return new Signal(tenant, type.equals("PAYMENT_CONFIRMED") ? Set.of(Channel.C) : Set.of(Channel.S,Channel.C),
                new Change(UUID.randomUUID(),type,Instant.now(),order,null,null,null,null,null));
    }

    public static Signal batch(UUID tenant, UUID order, UUID batch, Instant sent, List<Line> items) {
        return new Signal(tenant,Set.of(Channel.values()),new Change(UUID.randomUUID(),"ORDER_BATCH_SENT",
                sent,order,batch,List.copyOf(items),null,null,null));
    }

    public static Signal item(UUID tenant, String type, UUID order, UUID item, String destination, Instant changed) {
        return new Signal(tenant,type.equals("ITEM_DELIVERED") ? Set.of(Channel.S,Channel.C) : Set.of(Channel.values()),
                new Change(UUID.randomUUID(),type,changed,order,null,null,item,destination,null));
    }

    public static Signal table(UUID tenant, String type, UUID table) {
        var channels = switch (type) {
            case "QUEUE_LABEL_CHANGED" -> Set.of(Channel.K);
            case "TABLE_LABEL_CHANGED" -> Set.of(Channel.S,Channel.C);
            default -> Set.of(Channel.S);
        };
        return new Signal(tenant,channels,new Change(UUID.randomUUID(),type,Instant.now(),null,null,null,null,null,table));
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/StrictJson.java

~~~~~~java
package br.com.comanda.shared;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.cfg.*;
import tools.jackson.databind.type.LogicalType;

@Configuration
class StrictJson {
    @Bean
    JsonMapperBuilderCustomizer strictTypes() {
        return builder -> builder.enable(tools.jackson.core.StreamReadFeature.STRICT_DUPLICATE_DETECTION)
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                        DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .withCoercionConfig(LogicalType.Textual, config -> reject(config,
                        CoercionInputShape.Boolean, CoercionInputShape.Integer, CoercionInputShape.Float))
                .withCoercionConfig(LogicalType.Integer, config -> reject(config,
                        CoercionInputShape.String, CoercionInputShape.EmptyString, CoercionInputShape.Float))
                .withCoercionConfig(LogicalType.Boolean, config -> reject(config,
                        CoercionInputShape.String, CoercionInputShape.EmptyString, CoercionInputShape.Integer));
    }

    private static void reject(MutableCoercionConfig config, CoercionInputShape... shapes) {
        for (var shape : shapes) config.setCoercion(shape, CoercionAction.Fail);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/Failure.java

~~~~~~java
package br.com.comanda.tenant;

import java.util.Map;

final class Failure extends RuntimeException {
    final int status;
    final Map<String,?> problem;

    Failure(int status, String code, String message) {
        this.status = status;
        problem = Map.of("code", code, "message", message);
    }

    private Failure(String field) {
        status = 400;
        problem = Map.of("code", "VALIDATION_ERROR", "message", "Confira os dados informados.",
                "fields", Map.of(field, "Confira este campo."));
    }

    static Failure invalid(String field) { return new Failure(field); }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/Settings.java

~~~~~~java
package br.com.comanda.tenant;

import br.com.comanda.identity.Account;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalTime;
import java.util.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/settings")
record Settings(StoreCommands commands) {
    record Update(@NotNull String serviceFeePercentage, @NotNull @Pattern(regexp="HIGHEST_PRICE|AVERAGE_PRICE") String pizzaPricingRule,
                  @NotNull Boolean allowWaiterCloseOrder, @NotNull @Pattern(regexp="([01][0-9]|2[0-3]):[0-5][0-9]") String businessDayStart,
                  @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) {}

    private Map<String,Object> read(UUID tenant, boolean lock) {
        return commands.jdbc().queryForMap("""
                select t.display_name as "displayName",t.timezone,s.service_fee_percentage::text as "serviceFeePercentage",
                s.pizza_pricing_rule as "pizzaPricingRule",s.allow_waiter_close_order as "allowWaiterCloseOrder",
                to_char(s.business_day_start,'HH24:MI') as "businessDayStart",s.version
                from tenant_settings s join tenant t on t.id=s.tenant_id where s.tenant_id=?
                """+(lock?" for update of s":""),tenant);
    }

    @GetMapping
    Object get(@AuthenticationPrincipal Account actor, @RequestParam Map<String,String> query) {
        noQuery(query);
        return read(actor.tenantId(),false);
    }

    @PutMapping(consumes="application/json")
    Object save(@AuthenticationPrincipal Account actor, @Valid @RequestBody Update input, @RequestParam Map<String,String> query) {
        noQuery(query);
        var fee=decimal(input.serviceFeePercentage,true);
        UUID tenant=actor.tenantId();
        return commands.write(actor,null,() -> {
            var row=read(tenant,true);
            StoreCommands.check((long)row.get("version"),input.version);
            if (input.serviceFeePercentage.equals(row.get("serviceFeePercentage"))
                    && input.pizzaPricingRule.equals(row.get("pizzaPricingRule"))
                    && input.businessDayStart.equals(row.get("businessDayStart"))
                    && input.allowWaiterCloseOrder.equals(row.get("allowWaiterCloseOrder"))) return row;
            commands.jdbc().update("""
                    update tenant_settings set service_fee_percentage=?,pizza_pricing_rule=?,allow_waiter_close_order=?,
                    business_day_start=?,version=version+1 where tenant_id=?
                    """,fee,input.pizzaPricingRule,input.allowWaiterCloseOrder,LocalTime.parse(input.businessDayStart),tenant);
            var after=read(tenant,false);
            commands.event(actor,"TENANT_SETTINGS",tenant,"SETTINGS_UPDATED",row,after,
                    "serviceFeePercentage","pizzaPricingRule","allowWaiterCloseOrder","businessDayStart","version");
            return after;
        });
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/StoreCollection.java

~~~~~~java
package br.com.comanda.tenant;

import br.com.comanda.identity.Account;
import br.com.comanda.shared.ApiFailure;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.sql.Timestamp;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

// Cada módulo fornece apenas SQL constante e as regras de alteração da sua raiz.
public abstract class StoreCollection<C,E extends StoreCollection.Edit> {
    public interface Edit { Long version(); }
    public record Status(@NotNull Boolean active, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) {}
    public record Page(List<Map<String,Object>> items, int page, int size, long totalElements) {}

    protected final StoreCommands commands;
    private final String table, projection, joins, order, action;
    private final String[] fields;

    protected StoreCollection(StoreCommands commands, String table, String projection, String joins,
                              String order, String action, String... fields) {
        this.commands=commands;
        this.table=table;
        this.projection="select r.id,r.active,r.version," + projection;
        this.joins=" from " + table + " r " + joins + " where r.tenant_id=?";
        this.order=order;
        this.action=action;
        this.fields=fields;
    }

    protected abstract void validateCreate(C input);
    protected abstract void validateUpdate(E input);
    protected abstract void insert(UUID tenant, UUID id, C input, String hash);
    protected abstract void update(UUID tenant, UUID id, E input, Map<String,Object> current);
    protected abstract boolean unchanged(E input, Map<String,Object> current);
    protected String prepare(Account actor, C input) { return null; }
    protected String scope(Account actor) { return ""; }
    protected void visible(Account actor, Map<String,Object> row) {}
    protected void authorize(Account actor, Map<String,Object> row, E input) {}
    protected void references(UUID tenant, E input, Map<String,Object> row, Boolean active) {}
    protected void validateCategory(UUID tenant, UUID category) { throw ApiFailure.invalid("categoryId"); }
    protected UUID accountTarget(UUID id) { return null; }

    protected void transition(UUID tenant, UUID id, boolean active, Map<String,Object> current) {
        commands.jdbc().update("update "+table+" set active=?,version=version+1,updated_at=clock_timestamp() where tenant_id=? and id=?",
                active,tenant,id);
    }

    private static int number(String value, int min, int max) {
        if (!value.matches("[0-9]{1,8}")) throw ApiFailure.invalid("query");
        int result=Integer.parseInt(value);
        if (result<min || result>max) throw ApiFailure.invalid("query");
        return result;
    }

    private List<Map<String,Object>> rows(String sql, Object... args) {
        var rows=commands.jdbc().queryForList(projection+sql,args);
        rows.forEach(row -> row.replaceAll((key,value) -> value instanceof Timestamp t ? t.toInstant() : value));
        return rows;
    }

    private Map<String,Object> read(UUID tenant, UUID id) {
        return rows(joins+" and r.id=?",tenant,id).stream().findFirst().orElseThrow(ApiFailure::missing);
    }

    @GetMapping
    public Page list(@AuthenticationPrincipal Account actor, @RequestParam MultiValueMap<String,String> query) {
        var args=new ArrayList<Object>();
        args.add(actor.tenantId());
        String sql=joins+scope(actor);
        int page=0, size=20;
        UUID category=null;
        for (var entry: query.entrySet()) {
            String value=entry.getValue().getFirst();
            if (entry.getValue().size()!=1 || value==null) throw ApiFailure.invalid("query");
            switch (entry.getKey()) {
                case "page" -> page=number(value,0,21474836);
                case "size" -> size=number(value,1,100);
                case "active" -> {
                    if (!value.matches("true|false")) throw ApiFailure.invalid("active");
                    sql+=" and r.active=?";
                    args.add(Boolean.valueOf(value));
                }
                case "categoryId" -> category=uuid(value,"categoryId");
                default -> throw ApiFailure.invalid("query");
            }
        }
        if (category!=null) {
            validateCategory(actor.tenantId(),category);
            sql+=" and r.category_id=?";
            args.add(category);
        }
        long total=commands.jdbc().queryForObject("select count(*)"+sql,Long.class,args.toArray());
        args.add(size);
        args.add(page*size);
        return new Page(rows(sql+" order by r."+order+",r.id limit ? offset ?",args.toArray()),page,size,total);
    }

    @GetMapping("/{id}")
    public Object detail(@AuthenticationPrincipal Account actor, @PathVariable String id, @RequestParam Map<String,String> query) {
        noQuery(query);
        var row=read(actor.tenantId(),uuid(id));
        visible(actor,row);
        return row;
    }

    @PostMapping(consumes="application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public Object create(@AuthenticationPrincipal Account actor, @RequestBody @Valid C input, @RequestParam Map<String,String> query) {
        noQuery(query);
        validateCreate(input);
        String hash=prepare(actor,input);
        return commands.write(actor,null,() -> {
            UUID id=UUID.randomUUID();
            insert(actor.tenantId(),id,input,hash);
            return result(actor,id,"CREATED",Map.of());
        });
    }

    @PutMapping(value="/{id}",consumes="application/json")
    public Object edit(@AuthenticationPrincipal Account actor, @PathVariable String id, @RequestBody @Valid E input,
                       @RequestParam Map<String,String> query) {
        noQuery(query);
        validateUpdate(input);
        return change(actor,uuid(id),input.version(),input,null);
    }

    @PatchMapping(value="/{id}/status",consumes="application/json")
    public Object status(@AuthenticationPrincipal Account actor, @PathVariable String id, @RequestBody @Valid Status input,
                         @RequestParam Map<String,String> query) {
        noQuery(query);
        return change(actor,uuid(id),input.version(),null,input.active());
    }

    private Object change(Account actor, UUID id, long version, E input, Boolean active) {
        UUID tenant=actor.tenantId();
        UUID account=accountTarget(id);
        return commands.write(actor,account,() -> {
            if (account==null && commands.jdbc().queryForList("select id from "+table+" where tenant_id=? and id=? for update",
                    UUID.class,tenant,id).isEmpty()) throw ApiFailure.missing();
            var current=read(tenant,id);
            authorize(actor,current,input);
            references(tenant,input,current,active);
            StoreCommands.check((long)current.get("version"),version);
            if (active!=null) {
                if (active.equals(current.get("active")))
                    throw new ApiFailure(409,"INVALID_TRANSITION","Cadastro já está nessa situação.");
                transition(tenant,id,active,current);
                return result(actor,id,active?"ACTIVATED":"DEACTIVATED",current);
            }
            if (unchanged(input,current)) return current;
            update(tenant,id,input,current);
            return result(actor,id,"UPDATED",current);
        });
    }

    private Object result(Account actor, UUID id, String suffix, Map<String,Object> previous) {
        var row=read(actor.tenantId(),id);
        commands.event(actor,table.toUpperCase(Locale.ROOT),id,action+"_"+suffix,previous,row,fields);
        return row;
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/StoreCommands.java

~~~~~~java
package br.com.comanda.tenant;

import br.com.comanda.audit.Audit;
import br.com.comanda.identity.Account;
import br.com.comanda.identity.TeamAccounts;
import br.com.comanda.shared.ApiFailure;
import java.util.*;
import java.util.function.Supplier;
import org.postgresql.util.PSQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public record StoreCommands(JdbcTemplate jdbc, TransactionTemplate tx, TeamAccounts accounts, Audit audit) {
    private static final Map<String,String> CONFLICTS = Map.of("uq_account_email","ACCOUNT_CONFLICT",
            "uq_table_label","TABLE_CONFLICT","uq_category_name","CATEGORY_CONFLICT","uq_product_name","PRODUCT_CONFLICT");

    public <T> T write(Account actor, UUID accountTarget, Supplier<T> work) {
        return write(actor,accountTarget,work,false);
    }

    public <T> T write(Account actor, UUID accountTarget, Supplier<T> work, boolean boundLockWait) {
        try {
            return tx.execute(ignore -> {
                if (boundLockWait) jdbc.execute("set local lock_timeout='7s'");
                if (jdbc.queryForList("select id from tenant where id=? and active for share",
                        UUID.class,actor.tenantId()).isEmpty()) throw ApiFailure.revoked();
                accounts.lock(actor,accountTarget);
                return work.get();
            });
        } catch (DataIntegrityViolationException ex) {
            if (ex.getMostSpecificCause() instanceof PSQLException pg && "23505".equals(pg.getSQLState())
                    && pg.getServerErrorMessage()!=null && pg.getServerErrorMessage().getConstraint()!=null) {
                String code = CONFLICTS.get(pg.getServerErrorMessage().getConstraint());
                if (code!=null) throw new ApiFailure(409,code,"Não foi possível usar esses dados. Revise o cadastro.");
            }
            throw ex;
        }
    }

    public static void check(long actual, long expected) {
        if (actual!=expected) throw new ApiFailure(409,"STALE_VERSION",
                "Outra pessoa alterou este cadastro. Recarregue os dados para continuar.");
    }

    public void event(Account actor, String type, UUID id, String action, Map<String,Object> before,
                      Map<String,Object> after, String... fields) {
        var changes = new HashMap<String,Object>();
        for (String field : fields) {
            Object value = Objects.requireNonNull(after.get(field));
            if (value.equals(before.get(field))) continue;
            if (type.equals("USER_ACCOUNT") && (field.equals("email") || field.equals("name"))) {
                if (!before.isEmpty()) changes.put(field+"Changed",true);
            } else {
                changes.put(field, before.isEmpty() ? value : Map.of("before",before.get(field),"after",value));
            }
        }
        audit.record(new Audit.Command(actor.id(),actor.role(),UUID.randomUUID()),actor.tenantId(),type,id,action,changes);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/StoreInput.java

~~~~~~java
package br.com.comanda.tenant;

import br.com.comanda.shared.ApiFailure;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class StoreInput {
    private StoreInput() {}

    public static UUID uuid(String input) {
        return uuid(input,"id");
    }

    public static UUID uuid(String input, String field) {
        if (!input.matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}")) throw ApiFailure.invalid(field);
        return UUID.fromString(input);
    }

    public static void noQuery(Map<String,?> query) {
        if (!query.isEmpty()) throw ApiFailure.invalid("query");
    }

    public static void text(String value, String field, int limit) {
        if (value.isEmpty() || value.codePointCount(0,value.length())>limit || !value.equals(value.strip())
                || Character.isSpaceChar(value.codePointAt(0)) || Character.isSpaceChar(value.codePointBefore(value.length()))
                || value.codePoints().anyMatch(Character::isISOControl) || !StandardCharsets.UTF_8.newEncoder().canEncode(value))
            throw ApiFailure.invalid(field);
    }

    public static BigDecimal decimal(String value, boolean fee) {
        if (value.matches("(0|[1-9][0-9]{0,11})[.][0-9]{2}")) {
            var amount = new BigDecimal(value);
            if (fee ? amount.compareTo(BigDecimal.valueOf(100))<=0 : amount.signum()>0) return amount;
        }
        throw ApiFailure.invalid(fee?"serviceFeePercentage":"price");
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/Team.java

~~~~~~java
package br.com.comanda.tenant;

import br.com.comanda.identity.Account;
import br.com.comanda.identity.TeamAccounts;
import br.com.comanda.shared.ApiFailure;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/team")
class Team extends StoreCollection<Team.Create,Team.Update> {
    private final TeamAccounts accounts;
    private static final String ROLES="ADMIN|OWNER|MANAGER|WAITER|CASHIER|KITCHEN";

    record Create(@NotNull String name, @NotBlank @Email @Size(max=254) String email,
                  @NotNull @Pattern(regexp=ROLES) String role, @NotNull String temporaryPassword) {
        Create { email=TeamAccounts.normalize(email); }
        @Override public String toString() { return "Create"; }
    }
    record Update(@NotNull String name, @NotBlank @Email @Size(max=254) String email,
                  @NotNull @Pattern(regexp=ROLES) String role, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) implements Edit {
        Update { email=TeamAccounts.normalize(email); }
    }

    Team(StoreCommands commands, TeamAccounts accounts) {
        super(commands,"user_account","r.name,r.email,r.role","","name","TEAM_MEMBER","name","email","role","active","version");
        this.accounts=accounts;
    }

    static boolean allowed(String actor, String role) {
        return switch (role) {
            case "WAITER","KITCHEN","CASHIER" -> actor.equals("OWNER") || actor.equals("MANAGER");
            case "MANAGER" -> actor.equals("OWNER");
            default -> false;
        };
    }

    protected UUID accountTarget(UUID id) { return id; }

    protected String scope(Account actor) {
        return actor.role().equals("OWNER") ? "" : " and r.role in ('WAITER','CASHIER','KITCHEN')";
    }

    protected void visible(Account actor, Map<String,Object> row) {
        if (!actor.role().equals("OWNER") && !allowed(actor.role(),(String)row.get("role"))) throw ApiFailure.denied();
    }

    protected void authorize(Account actor, Map<String,Object> row, Update input) {
        if (actor.id().equals(row.get("id")) || !allowed(actor.role(),(String)row.get("role"))
                || input!=null && !allowed(actor.role(),input.role)) throw ApiFailure.denied();
    }

    protected void validateCreate(Create input) {
        text(input.name,"name",150);
        TeamAccounts.validatePassword(input.temporaryPassword);
    }

    protected void validateUpdate(Update input) { text(input.name,"name",150); }

    protected String prepare(Account actor, Create input) {
        if (!allowed(actor.role(),input.role)) throw ApiFailure.denied();
        return accounts.hash(input.temporaryPassword);
    }

    protected void insert(UUID tenant, UUID id, Create input, String hash) {
        accounts.create(tenant,id,input.name,input.email,input.role,hash);
    }

    protected boolean unchanged(Update input, Map<String,Object> row) {
        return input.name.equals(row.get("name")) && input.email.equals(row.get("email")) && input.role.equals(row.get("role"));
    }

    protected void update(UUID tenant, UUID id, Update input, Map<String,Object> current) {
        accounts.edit(tenant,id,input.name,input.email,input.role);
    }

    protected void transition(UUID tenant, UUID id, boolean active, Map<String,Object> current) {
        accounts.status(tenant,id,active);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/Tenant.java

~~~~~~java
package br.com.comanda.tenant;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.util.UUID;

@Entity
public class Tenant {
    @Id private UUID id;
    private String name;
    private String displayName;
    private String slug;
    private String timezone;
    private java.time.Instant createdAt;
    private java.time.Instant updatedAt;
    private long version;

    public String displayName() { return displayName; }
    private boolean active;

    public UUID id() { return id; }
    public boolean active() { return active; }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/TenantController.java

~~~~~~java
package br.com.comanda.tenant;

import br.com.comanda.identity.Account;
import br.com.comanda.identity.OwnerAccounts.Input;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import br.com.comanda.audit.Audit.Command;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequestMapping("/admin")
record TenantController(TenantService service) {
    private Command command(Account actor) {
        return new Command(actor.id(), actor.role(), UUID.randomUUID());
    }

    record Create(@NotNull String name, @NotNull String displayName, @NotNull String slug,
                  @NotNull String timezone, @NotNull @Valid Input owner) {}
    record Edit(@NotNull String name, @NotNull String displayName, @NotNull String slug,
                @NotNull String timezone, @NotNull @PositiveOrZero Long version) {}
    record Status(@NotNull Boolean active, @NotNull @PositiveOrZero Long version) {}

    private UUID id(String value) {
        if (!value.matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}")) throw Failure.invalid("id");
        return UUID.fromString(value);
    }

    private int number(MultiValueMap<String,String> query, String key, int fallback, int min, int max) {
        if (!query.containsKey(key)) return fallback;
        String value = query.getFirst(key);
        if (query.get(key).size() != 1 || value == null || !value.matches("[0-9]{1,8}")) throw Failure.invalid(key);
        int number = Integer.parseInt(value);
        if (number < min || number > max) throw Failure.invalid(key);
        return number;
    }

    private void noQuery(Map<String,?> query) {
        if (!query.isEmpty()) throw Failure.invalid("query");
    }

    @GetMapping("/summary")
    Object summary(@RequestParam MultiValueMap<String,String> query) {
        noQuery(query);
        return service.summary();
    }

    @GetMapping("/tenants")
    Object list(@RequestParam MultiValueMap<String,String> query) {
        if (!Set.of("page","size").containsAll(query.keySet())) throw Failure.invalid("query");
        return service.list(number(query,"page",0,0,Integer.MAX_VALUE / 100), number(query,"size",20,1,100));
    }

    @PostMapping("/tenants")
    ResponseEntity<?> create(@AuthenticationPrincipal Account actor, @Valid @RequestBody Create body,
                             @RequestParam MultiValueMap<String,String> query) {
        noQuery(query);
        TenantDetails.validateName(body.owner.name(), "owner.name");
        var details = new TenantDetails(body.name, body.displayName, body.slug, body.timezone);
        return ResponseEntity.status(201).body(service.create(command(actor), details, body.owner));
    }

    @PutMapping("/tenants/{id}")
    Object edit(@AuthenticationPrincipal Account actor, @PathVariable String id, @Valid @RequestBody Edit body,
                @RequestParam MultiValueMap<String,String> query) {
        noQuery(query);
        return service.edit(command(actor), id(id), body.version,
                new TenantDetails(body.name, body.displayName, body.slug, body.timezone));
    }

    @PatchMapping("/tenants/{id}/status")
    Object status(@AuthenticationPrincipal Account actor, @PathVariable String id, @Valid @RequestBody Status body,
                  @RequestParam MultiValueMap<String,String> query) {
        noQuery(query);
        return service.status(command(actor), id(id), body.version, body.active);
    }

    @ExceptionHandler(Failure.class)
    ResponseEntity<?> failure(Failure failure) {
        return ResponseEntity.status(failure.status).body(failure.problem);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/TenantDetails.java

~~~~~~java
package br.com.comanda.tenant;

import java.time.ZoneId;
import java.util.Locale;
import java.util.Set;

record TenantDetails(String name, String displayName, String slug, String timezone) {
    private static final Set<String> ZONES = ZoneId.getAvailableZoneIds();

    TenantDetails {
        validateName(name, "name");
        validateName(displayName, "displayName");
        slug = slug.strip().toLowerCase(Locale.ROOT);
        if (slug.length() > 63 || !slug.matches("[a-z0-9]+(-[a-z0-9]+)*")) throw Failure.invalid("slug");
        if (timezone.length() > 100 || !timezone.contains("/") || timezone.startsWith("Etc/")
                || timezone.startsWith("SystemV/") || !ZONES.contains(timezone)) throw Failure.invalid("timezone");
    }

    static void validateName(String value, String field) {
        if (!value.matches("(?U)\\S(?:.*\\S)?") || value.codePointCount(0, value.length()) > 150
                || value.codePoints().anyMatch(c -> Character.isISOControl(c) || Character.getType(c) == Character.SURROGATE))
            throw Failure.invalid(field);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/TenantService.java

~~~~~~java
package br.com.comanda.tenant;

import br.com.comanda.audit.Audit;
import br.com.comanda.audit.Audit.Command;
import br.com.comanda.identity.OwnerAccounts;
import java.time.Instant;
import java.util.*;
import java.util.function.Supplier;
import org.postgresql.util.PSQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
record TenantService(JdbcTemplate jdbc, TransactionTemplate tx, OwnerAccounts owners, Audit audit, br.com.comanda.shared.EventRegistry registry) {
    record View(UUID id, String name, String displayName, String slug, String timezone, boolean active,
                long version, Instant createdAt, Instant updatedAt) {
        Map<String,String> fields() {
            return Map.of("name",name,"displayName",displayName,"slug",slug,"timezone",timezone);
        }
        void check(long expected) {
            if (version != expected) throw new Failure(409, "STALE_VERSION",
                    "A unidade foi alterada. Recarregue os dados para continuar.");
        }
        void transition(boolean next) {
            if (active == next) throw new Failure(409,"INVALID_TRANSITION","A unidade já está nessa situação.");
        }
    }

    private static final String COLUMNS = "id,name,display_name,slug,timezone,active,version,created_at,updated_at";
    private static final RowMapper<View> ROW = (rs, index) -> new View(rs.getObject("id",UUID.class),
            rs.getString("name"),rs.getString("display_name"),rs.getString("slug"),rs.getString("timezone"),
            rs.getBoolean("active"),rs.getLong("version"),rs.getTimestamp("created_at").toInstant(),
            rs.getTimestamp("updated_at").toInstant());

    Map<String,Long> summary() {
        return jdbc.queryForObject("""
                select count(*), count(*) filter(where active), count(*) filter(where not active) from tenant
                """, (rs,i) -> Map.of("totalTenants",rs.getLong(1),"activeTenants",rs.getLong(2),
                        "inactiveTenants",rs.getLong(3)));
    }

    record Page(List<View> items, int page, int size, long totalElements) {}

    Page list(int page, int size) {
        var items = jdbc.query("select " + COLUMNS + " from tenant order by created_at desc,id limit ? offset ?",
                ROW, size, page * size);
        return new Page(items, page, size, jdbc.queryForObject("select count(*) from tenant", Long.class));
    }

    private View write(Supplier<View> work) {
        try {
            return tx.execute(ignore -> work.get());
        } catch (DataIntegrityViolationException ex) {
            if (ex.getMostSpecificCause() instanceof PSQLException pg && "23505".equals(pg.getSQLState())
                    && pg.getServerErrorMessage() != null) {
                String constraint = pg.getServerErrorMessage().getConstraint();
                if ("uq_tenant_slug".equals(constraint) || "uq_account_email".equals(constraint))
                    throw new Failure(409,"TENANT_CONFLICT","Não foi possível usar esses dados. Revise o cadastro.");
            }
            throw ex;
        }
    }

    View create(Command actor, TenantDetails d, OwnerAccounts.Input owner) {
        if (!owners.valid(owner)) throw Failure.invalid("owner.temporaryPassword");
        String hash = owners.hash(owner);
        return write(() -> {
            UUID id = UUID.randomUUID();
            var created = jdbc.queryForObject("""
                    insert into tenant (id,name,display_name,slug,timezone,active)
                    values (?,?,?,?,?,true) returning
                    """ + COLUMNS, ROW, id,d.name(),d.displayName(),d.slug(),d.timezone());
            var settings = jdbc.queryForObject("""
                    insert into tenant_settings (tenant_id) values (?) returning
                    service_fee_percentage,pizza_pricing_rule,allow_waiter_close_order,business_day_start,version
                    """, (rs,i) -> Map.of("serviceFeePercentage",rs.getBigDecimal(1),"pizzaPricingRule",rs.getString(2),
                    "allowWaiterCloseOrder",rs.getBoolean(3),"businessDayStart",rs.getString(4),"version",rs.getLong(5)), id);
            UUID account = owners.create(id,owner,hash);
            var initial = new HashMap<String,Object>(created.fields());
            initial.put("active",true);
            initial.put("version",created.version);
            initial.put("settings",settings);
            audit.tenant(actor,id,"TENANT_CREATED",initial);
            audit.tenant(actor,id,"INITIAL_OWNER_CREATED",Map.of("accountId",account,"role","OWNER"));
            return created;
        });
    }

    private View lock(UUID id, long version) {
        var row = jdbc.query("select " + COLUMNS + " from tenant where id=? for update", ROW,id)
                .stream().findFirst().orElseThrow(() -> new Failure(404,"TENANT_NOT_FOUND","Unidade não encontrada."));
        row.check(version);
        return row;
    }

    private Map<String,Object> changes(View before, View after) {
        var changes = new HashMap<String,Object>();
        changes.put("version", Map.of("before",before.version,"after",after.version));
        return changes;
    }

    View edit(Command actor, UUID id, long version, TenantDetails d) {
        return write(() -> {
            View old = lock(id,version);
            if (old.name.equals(d.name()) && old.displayName.equals(d.displayName())
                    && old.slug.equals(d.slug()) && old.timezone.equals(d.timezone())) return old;
            View next = jdbc.queryForObject("""
                    update tenant set name=?,display_name=?,slug=?,timezone=?,version=version+1,updated_at=clock_timestamp()
                    where id=? returning
                    """ + COLUMNS,ROW,d.name(),d.displayName(),d.slug(),d.timezone(),id);
            var changes = changes(old,next);
            var previous = old.fields();
            next.fields().forEach((key,value) -> {
                if (!value.equals(previous.get(key))) changes.put(key, Map.of("before",previous.get(key),"after",value));
            });
            audit.tenant(actor,id,"TENANT_UPDATED",changes);
            return next;
        });
    }

    View status(Command actor, UUID id, long version, boolean active) {
        return write(() -> {
            View old = lock(id,version);
            old.transition(active);
            View next = jdbc.queryForObject("""
                    update tenant set active=?,version=version+1,updated_at=clock_timestamp() where id=? returning
                    """ + COLUMNS,ROW,active,id);
            var changes = changes(old,next);
            changes.put("active",Map.of("before",old.active,"after",active));
            if (!active) {
                changes.put("affectedAccounts",owners.revokeAll(id));
                registry.revokeTenantAfterCommit(id);
            }
            audit.tenant(actor,id,active ? "TENANT_ACTIVATED" : "TENANT_DEACTIVATED",changes);
            return next;
        });
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/ApiFixture.java

~~~~~~java
package br.com.comanda.identity;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import javax.sql.DataSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcPrint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.*;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
@ExtendWith(OutputCaptureExtension.class)
@Import({ApiFixture.Probe.class,ApiFixture.ProbeSecurity.class})
abstract class ApiFixture {
    static final PostgreSQLContainer db = new PostgreSQLContainer("postgres:17-alpine").withCommand("postgres", "-c", "shared_preload_libraries=pg_stat_statements");
    static final String secret = UUID.randomUUID().toString();
    static final String first = UUID.randomUUID().toString();
    static final String email = "admin@example.test";

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry r) {
        db.start();
        r.add("APP_ORIGIN", () -> "http://localhost:3100");
        r.add("DB_URL", db::getJdbcUrl);
        r.add("DB_USER", db::getUsername);
        r.add("DB_PASSWORD", db::getPassword);
        r.add("JWT_SECRET", () -> secret);
        r.add("ADMIN_EMAIL", () -> email);
        r.add("ADMIN_PASSWORD", () -> first);
    }

    @org.springframework.boot.test.context.TestConfiguration
    static class ProbeSecurity {
        @org.springframework.context.annotation.Bean
        @org.springframework.core.annotation.Order(1)
        org.springframework.security.web.SecurityFilterChain scoped(
                org.springframework.security.config.annotation.web.builders.HttpSecurity http,
                Tokens tokens, ObjectMapper mapper) throws Exception {
            return http.securityMatcher("/scoped/**")
                    .addFilterBefore(new Security.Bearer(tokens,mapper,"http://localhost:3100"),
                            org.springframework.security.web.authentication.AnonymousAuthenticationFilter.class)
                    .authorizeHttpRequests(c -> c.anyRequest().hasRole("OWNER")).build();
        }
    }

    @RestController
    static class Probe {
        @GetMapping("/scoped/{id}")
        org.springframework.http.ResponseEntity<Void> scoped(@PathVariable UUID id,
                @org.springframework.security.core.annotation.AuthenticationPrincipal Account account) {
            return org.springframework.http.ResponseEntity.status(account.tenant.id().equals(id)?200:404).build();
        }
        @GetMapping("/probe") String resource() { return "privado"; }
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate sql;
    @Autowired Accounts accounts;
    @Autowired Bootstrap bootstrap;
    @Autowired PasswordEncoder encoder;
    @Autowired DataSource dataSource;

    String login(String address, String password, int status) throws Exception {
        var result = mvc.perform(post("/auth/login").contentType("application/json")
                .content(json.writeValueAsString(Map.of("email", address, "password", password))))
                .andExpect(status().is(status)).andReturn().getResponse();
        var body = json.readTree(result.getContentAsByteArray());
        if (status == 401) {
            assertEquals("INVALID_CREDENTIALS", body.get("code").asString());
            return body.get("message").asString();
        }
        var current = accounts.findByEmail(Passwords.normalize(address)).orElseThrow().identity();
        assertTrue(body.get("identity").has("tenantName"));
        assertEquals(json.valueToTree(current),body.get("identity"));
        return "Bearer " + body.get("token").asString();
    }

    void change(String token, String current, String next, int status) throws Exception {
        mvc.perform(post("/auth/change-password").header("Authorization", token).contentType("application/json")
                .content(json.writeValueAsString(Map.of("currentPassword", current, "newPassword", next))))
                .andExpect(status().is(status));
    }

    void refused(String token) throws Exception {
        mvc.perform(get("/auth/me").header("Authorization", token)).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_SESSION"));
    }

}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/StoreFixture.java

~~~~~~java
package br.com.comanda.identity;

import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpMethod;
import tools.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

abstract class StoreFixture extends ApiFixture {
    @Autowired Tokens tokens;
    UUID a,b,ownerId,managerId;
    String owner,manager,other;
    final String password=UUID.randomUUID().toString();
    static final String TEAM="/store/team", TABLE="/store/tables", CAT="/store/categories",
            PRODUCT="/store/products", SETTINGS="/store/settings";
    static final List<String> ROOTS=List.of(TEAM,TABLE,CAT,PRODUCT);

    UUID store() {
        UUID id=UUID.randomUUID();
        sql.update("insert into tenant(id,name,display_name,slug,active,timezone) values (?,'A','Loja',?,true,'America/Manaus')",id,id.toString());
        sql.update("insert into tenant_settings(tenant_id) values (?)",id);
        return id;
    }

    UUID account(UUID tenant,String role) {
        UUID id=UUID.randomUUID();
        sql.update("""
                insert into user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password)
                values (?,?, 'Ana',?, 'unused',?,true,false)
                """,id,tenant,id+"@example.test",role);
        return id;
    }

    String token(UUID id) {
        return "Bearer "+tokens.issue(accounts.findById(id).orElseThrow()).token();
    }

    @BeforeEach void setup() {
        a=store();
        b=store();
        owner=token(ownerId=account(a,"OWNER"));
        manager=token(managerId=account(a,"MANAGER"));
        other=token(account(b,"OWNER"));
    }

    JsonNode call(String method,String path,String bearer,Object body,int expected) throws Exception {
        var req=request(HttpMethod.valueOf(method),path).header("X-Tenant-Id",b);
        if (bearer!=null) req.header("Authorization",bearer);
        if (body!=null) req.contentType("application/json").content(body instanceof String s?s:json.writeValueAsString(body));
        var result=mvc.perform(req).andReturn().getResponse();
        assertEquals(expected,result.getStatus(),method+" "+path);
        String text=result.getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        assertFalse(text.contains(password)||text.contains("passwordHash")||text.contains("authVersion"));
        return json.readTree(text);
    }

    JsonNode read(String path) throws Exception { return call("GET",path,owner,null,200); }
    String add(String path,Object data) throws Exception {
        return call("POST",path,owner,data,201).get("id").asString();
    }
    Map<String,Object> state(boolean active,int version) { return Map.of("version",version,"active",active); }
    Map<String,Object> settings(String fee,String time,int version) {
        return Map.of("serviceFeePercentage",fee,"pizzaPricingRule",version==0?"AVERAGE_PRICE":"HIGHEST_PRICE",
                "businessDayStart",time,"allowWaiterCloseOrder",version==0,"version",version);
    }
    Map<String,Object> product(String category,String price) {
        return new HashMap<>(Map.of("categoryId",category,"name","Suco","destination","BAR","price",price));
    }
    Map<String,Object> member(String email,String role) {
        return new HashMap<>(Map.of("name","Ana","role",role,"email",email,"temporaryPassword",password));
    }

    void waiting(int count) {
        long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(12);
        while (sql.queryForObject("""
                select count(*) from pg_stat_activity where datname=current_database()
                and wait_event_type='Lock' and cardinality(pg_blocking_pids(pid))>0
                """,Integer.class)<count) {
            if (System.nanoTime()>deadline) fail("Fila de locks não observada");
        }
    }

    void queue(String table, UUID id, Callable<?> first, Callable<?> second) throws Exception {
        try (var pool=Executors.newVirtualThreadPerTaskExecutor();var connection=dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try (var statement=connection.prepareStatement("select 1 from "+table+" where "+
                    (table.equals("tenant_settings")?"tenant_id":"id")+"=? for update")) {
                statement.setObject(1,id);
                assertTrue(statement.executeQuery().next());
                long start=System.nanoTime();
                var one=pool.submit(first);
                waiting(1);
                var two=pool.submit(second);
                waiting(2);
                long release=System.nanoTime();
                connection.rollback();
                one.get(10,TimeUnit.SECONDS);
                two.get(10,TimeUnit.SECONDS);
                System.out.printf("%s %s queue_ms=%d finish_ms=%d%n",getClass().getSimpleName(),table,(release-start)/1000000,(System.nanoTime()-release)/1000000);
            }
        }
    }

}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/OrderingFixture.java

~~~~~~java
package br.com.comanda.identity;

import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.dao.DataAccessException;
import tools.jackson.databind.JsonNode;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

abstract class OrderingFixture extends StoreFixture {
    String table,cat,coffee,food,waiter,kitchen,cashier;
    UUID waiterId;
    static final String ROOT="/orders";
    static final Map<String,String> COUNTER=Map.of("serviceType","COUNTER","customerLabel","B12");

    @BeforeEach void menu() throws Exception {
        table=add(TABLE,Map.of("label","01","capacity",4));
        cat=add(CAT,Map.of("name","Menu"));
        coffee=add(PRODUCT,Map.of("categoryId",cat,"name","Café","price","6.00","destination","BAR"));
        food=add(PRODUCT,Map.of("categoryId",cat,"name","Sanduíche","price","18.00","destination","KITCHEN"));
        waiter=token(waiterId=account(a,"WAITER"));
        kitchen=token(account(a,"KITCHEN"));
        cashier=token(account(a,"CASHIER"));
    }

    JsonNode send(String actor,String path,Object body,int expected) throws Exception {
        return send(actor,path,body,expected,UUID.randomUUID());
    }

    JsonNode send(String actor,String path,Object body,int expected,UUID key) throws Exception {
        var request=post(path).header("Authorization",actor).contentType("application/json")
                .content(body instanceof String s?s:json.writeValueAsString(body));
        if (key!=null) request.header("Idempotency-Key",key);
        var res=mvc.perform(request).andReturn().getResponse();
        var value=json.readTree(res.getContentAsByteArray());
        assertEquals(expected,res.getStatus(),path+" "+value.path("code").asString(""));
        assertTrue(res.getHeader("Cache-Control").contains("no-store"));
        return value;
    }

    Map<String,String> seated() { return Map.of("serviceType","TABLE","tableId",table); }
    String open(boolean seated) throws Exception {
        return ROOT+"/"+send(waiter,ROOT,seated?seated():COUNTER,201).get("orderId").asString();
    }
    Map<String,Object> rev(int v) { return Map.of("version",v); }
    Object line(String id,String price,int quantity) { return Map.of("productId",id,"quantity",quantity,"expectedUnitPrice",price); }
    Object batch(int v) { return Map.of("items",List.of(line(coffee,"6.00",2),line(food,"18.00",1)),"version",v); }
    Object pay(int v) { return Map.of("version",v,"method","PIX","receivedAmount","30.00"); }
    Object override(int v) { return Map.of("version",v,"method","PIX","receivedAmount","30.00","overridePendingProduction",true,"overrideReason","Viagem"); }
    String advance(String item) { return "/kitchen/items/"+item+"/advance"; }
    Object stage(int version) { return Map.of("version",version,"productionStatus",version==0?"IN_PROGRESS":"READY"); }
    String code(JsonNode response) { return response.get("code").asString(); }
    UUID id(String order) { return UUID.fromString(order.substring(ROOT.length()+1)); }
    int count(String table) { return sql.queryForObject("select count(*) from "+table+" where tenant_id=?",Integer.class,a); }

}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/OrderingTest.java

~~~~~~java
package br.com.comanda.identity;

import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.dao.DataAccessException;
import tools.jackson.databind.JsonNode;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

class OrderingTest extends OrderingFixture {
    @Test void tableLifecycle() throws Exception {
        String order=open(true);
        assertEquals("INVALID_TRANSITION",code(send(waiter,order+"/closing",rev(0),409)));
        var opening=send(waiter,ROOT,seated(),409);
        assertEquals("TABLE_IN_USE",code(opening));
        assertEquals("Esta mesa já possui uma comanda aberta.",opening.get("message").asString());
        var disabling=call("PATCH",TABLE+"/"+table+"/status",owner,state(false,0),409);
        assertEquals("TABLE_IN_USE",code(disabling));
        assertEquals("Encerre a comanda antes de desativar a mesa.",disabling.get("message").asString());
        assertEquals(1,read(ROOT+"/tables?state=OCCUPIED").get("totalElements").asInt());
        var result=send(waiter,order+"/batches",batch(0),201);
        assertEquals("30.00",result.get("subtotal").asString());
        assertEquals("30.00",read(ROOT).get("items").get(0).get("subtotal").asString());
        send(waiter,order+"/cancel",Map.of("version",1,"reason","Erro"),409);
        send(cashier,order+"/closing",rev(1),200);
        call("PATCH",TABLE+"/"+table+"/status",manager,state(false,0),409);
        send(waiter,order+"/batches",batch(2),409);
        send(waiter,order+"/reopen",rev(2),200);
        assertEquals("PRODUCTION_PENDING",code(send(cashier,order+"/payments",pay(3),409)));
        for (String dest:List.of("KITCHEN","BAR")) {
            var cards=call("GET","/kitchen/items?destination="+dest,kitchen,null,200);
            assertEquals(1,cards.get("items").size());
            assertFalse(cards.toString().matches("(?is).*(price|subtotal|payment|closed|open).*"));
            String item=cards.get("items").get(0).get("itemId").asString();
            send(kitchen,advance(item),Map.of("version",0,"productionStatus","READY"),409);
            send(kitchen,advance(item),stage(0),200);
            send(cashier,order+"/payments",pay(3),409);
            send(kitchen,advance(item),stage(1),200);
        }
        assertEquals(0,read("/kitchen/items").get("totalElements").asInt());
        send(manager,order+"/payments",override(3),409);
        send(cashier,order+"/payments",pay(3),201);
        assertEquals(1,read(ROOT+"/tables?state=FREE").get("items").size());
        call("PATCH",TABLE+"/"+table+"/status",manager,state(false,0),200);
        assertEquals(0,read(ROOT+"/tables").get("items").size());
        var ready=read(ROOT+"/ready-items").get("items");
        assertEquals(2,ready.size());
        for (var row:ready) {
            String path="/orders/items/"+row.get("itemId").asString()+"/deliver";
            send(waiter,path,rev(2),200);
            send(waiter,path,rev(2),409);
        }
        assertEquals(0,read(ROOT+"/ready-items").get("items").size());
        assertEquals(2,count("order_item"));
        assertEquals(2,sql.queryForObject("select count(*) from order_item where tenant_id=? and delivered_by=? and ready_by=started_by",
                Integer.class,a,waiterId));
    }

    @Test void emptyAndOverride() throws Exception {
        for (boolean seated:List.of(true,false)) for (boolean closing:List.of(true,false)) {
            String order=open(seated);
            if (closing) sql.update("update customer_order set status='CLOSING' where id=?",id(order));
            send(waiter,order+"/cancel",Map.of("version",0,"reason","Engano"),200);
        }
        assertEquals(4,sql.queryForObject("select count(*) from audit_event where actor_id=? and reason='Engano' and actor_role='WAITER'",Integer.class,waiterId));
        String order=open(true);
        send(waiter,order+"/batches",batch(0),201);
        UUID key=UUID.randomUUID();
        send(cashier,ROOT+"/"+UUID.randomUUID()+"/payments",override(1),403,key);
        send(manager,order+"/payments",override(1),201,key);
        assertEquals(3,sql.queryForObject("""
                select count(*) from audit_event where correlation_id=(select correlation_id from audit_event
                where tenant_id=? and action='CLOSING_OVERRIDDEN' and reason='Viagem')
                """,Integer.class,a));
        sql.update("update user_account set role='CASHIER',auth_version=auth_version+1 where id=?",managerId);
        send(token(managerId),order+"/payments",override(1),403,key);
        String next=open(true);
        assertNotEquals(read(order).get("number"),read(next).get("number"));
        for(var item:read("/kitchen/items").get("items")) {
            assertEquals(read(order).get("number"),item.get("number"));
            send(kitchen,advance(item.get("itemId").asString()),stage(0),200);
        }
    }

    @Test void counterAndPaymentContract() throws Exception {
        String second=open(false);
        send(cashier,second+"/payments",pay(0),409);
        for(String method:List.of("CASH","PIX","CREDIT_CARD","DEBIT_CARD")) {
            String order=open(false);
            String path=order+"/payments";
            send(waiter,order+"/batches",batch(0),201);
            for(String amount:List.of("29.99","30.01","0.00"))
                send(cashier,path,Map.of("version",1,"method",method,"receivedAmount",amount),409);
            for(String extra:List.of("\"overrideReason\":\"a\"","\"overridePendingProduction\":false",
                    "\"overridePendingProduction\":true","\"overridePendingProduction\":true,\"overrideReason\":\"\"",
                    "\"overridePendingProduction\":null","\"overridePendingProduction\":false,\"overrideReason\":\"a\""))
                send(cashier,path,json.writeValueAsString(pay(1)).replace("{","{"+extra+","),400);
            send(owner,path,override(1),409);
            var result=send(cashier,path,Map.of("version",1,"method",method,"receivedAmount","30.00"),201);
            assertEquals("0.00",result.get("changeAmount").asString());
            assertEquals("CLOSED",read(order).get("status").asString());
        }
        assertEquals(8,read("/kitchen/items").get("totalElements").asInt());
        assertEquals(1,read(ROOT).get("totalElements").asInt());
        assertEquals("OPEN",read(second).get("status").asString());
    }

    @Test void strictAndSnapshots() throws Exception {
        String order=open(false),path=order+"/batches";
        String raw=json.writeValueAsString(batch(0));
        for(String bad:List.of(raw+"{}",raw.replace("\"version\":0","\"version\":0.0"),
                raw.replace("\"quantity\":2","\"quantity\":2,\"quantity\":1"),
                raw.replace("\"6.00\"","6"),raw.replace("6.00","6.000"),raw.replace("{","{\"total\":1,"),
                raw.replace("{","{\"tenantId\":1,"))) send(waiter,path,bad,400);
        call("GET",ROOT+"/bad-id",owner,null,404);
        call("GET",path,owner,null,405);
        for (String key:List.of("x","1-2-3-4-5",UUID.randomUUID()+","+UUID.randomUUID())) {
            int status=mvc.perform(post(path).header("Authorization",owner).header("Idempotency-Key",key)
                    .contentType("application/json").content(raw)).andReturn().getResponse().getStatus();
            assertEquals(400,status);
        }
        for (String media:List.of("text/plain","application/json;charset=iso-8859-1")) {
            int status=mvc.perform(post(path).header("Authorization",owner).header("Idempotency-Key",UUID.randomUUID())
                    .contentType(media).content(raw)).andReturn().getResponse().getStatus();
            assertEquals(415,status);
        }
        send(waiter,path,raw,400,null);
        send(waiter,path," ".repeat(131073),413);
        call("GET",ROOT+"/products?ids="+coffee+","+coffee,owner,null,400);
        call("GET",ROOT+"/products?ids="+coffee+"&ids="+food,owner,null,400);
        call("GET",ROOT+"/products?ids=bad",owner,null,400);
        call("GET",ROOT+"/products?ids="+String.join(",",java.util.stream.Stream.generate(()->UUID.randomUUID().toString()).limit(51).toList()),owner,null,400);
        assertEquals(1,read(ROOT+"/products?ids="+coffee+","+UUID.randomUUID()).get("totalElements").asInt());
        assertEquals(0,call("GET",ROOT+"/products?ids="+coffee,other,null,200).get("totalElements").asInt());
        for(int q:List.of(0,1000)) send(waiter,path,Map.of("version",0,"items",List.of(line(food,"18.00",q))),400);
        for(int n:List.of(0,51)) send(waiter,path,Map.of("version",0,"items",Collections.nCopies(n,line(food,"18.00",1))),400);
        send(waiter,path,batch(0),201);
        var edit=product(cat,"0.01");
        edit.put("version",0);
        call("PUT",PRODUCT+"/"+coffee,owner,edit,200);
        assertEquals("PRICE_CHANGED",code(send(waiter,path,batch(1),409)));
        send(waiter,path,Map.of("version",1,"items",Collections.nCopies(50,line(coffee,"0.01",999))),201);
        call("PATCH",CAT+"/"+cat+"/status",owner,state(false,0),200);
        assertEquals("PRODUCT_UNAVAILABLE",code(send(waiter,path,batch(2),409)));
        assertEquals(0,read(ROOT+"/products?ids="+coffee).get("totalElements").asInt());
        assertEquals("529.50",read(order).get("subtotal").asString());
        assertEquals(1,sql.queryForObject("""
                select count(*) from order_item where tenant_id=? and product_name_snapshot='Café'
                and unit_price_snapshot=6 and destination_snapshot='BAR'
                """,Integer.class,a));
    }

    @Test void productFilterDefaultsAndValidationOrder() throws Exception {
        var ids=new HashSet<>(List.of(coffee,food));
        for (int i=0;i<23;i++)
            ids.add(add(PRODUCT,Map.of("name","Extra "+i,"categoryId",cat,"destination","BAR","price","1.00")));
        String products=ROOT+"/products?";
        String filter="ids="+String.join(",",ids);
        var result=read(products+filter);
        assertEquals(50,result.get("size").asInt());
        assertEquals(25,result.get("items").size());
        var returned=new HashSet<String>();
        for (var row:result.get("items")) returned.add(row.get("id").asString());
        assertEquals(ids,returned);
        assertEquals(5,read(products+filter+"&size=20&page=1").get("items").size());
        assertEquals(20,read(ROOT+"/products").get("items").size());

        String foreign="categoryId="+call("POST",CAT,other,Map.of("name","Menu"),201).get("id").asString();
        call("GET",products+foreign+"&"+filter,waiter,null,404);
        String excessive=String.join(",",java.util.stream.Stream.generate(()->UUID.randomUUID().toString()).limit(51).toList());
        for (String bad:List.of("invalido",coffee+","+coffee.toUpperCase(Locale.ROOT),excessive)) {
            for (String query:List.of(foreign+"&ids="+bad,"ids="+bad+"&"+foreign)) {
                var failure=call("GET",products+query,waiter,null,400);
                assertEquals("VALIDATION_ERROR",code(failure));
                assertTrue(failure.path("fields").has("ids"));
            }
        }
        assertTrue(call("GET",products+"categoryId=invalido",waiter,null,400).path("fields").has("categoryId"));
    }

    @Test void operationalAuditExcludesPrivateData(CapturedOutput output) throws Exception {
        String label="Cliente-"+UUID.randomUUID(), notes="Nota-"+UUID.randomUUID();
        UUID openKey=UUID.randomUUID(), batchKey=UUID.randomUUID();
        var input=Map.of("serviceType","COUNTER","customerLabel",label);
        String order=ROOT+"/"+send(waiter,ROOT,input,201,openKey).get("orderId").asString();
        var line=Map.of("productId",coffee,"quantity",5,"expectedUnitPrice","6.00","notes",notes);
        var batch=Map.of("version",0,"items",List.of(line));
        var sent=send(waiter,order+"/batches",batch,201,batchKey);
        send(waiter,order+"/batches",batch,201,batchKey);
        String item=sent.get("itemIds").get(0).asString();
        send(waiter,order+"/closing",rev(1),200);
        send(waiter,order+"/reopen",rev(2),200);
        send(cashier,order+"/payments",pay(3),201);
        send(kitchen,advance(item),stage(0),200);
        send(kitchen,advance(item),stage(1),200);
        send(waiter,ROOT+"/items/"+item+"/deliver",rev(2),200);
        send(waiter,open(false)+"/cancel",Map.of("version",0,"reason","Engano"),200);
        String seated=open(true);
        send(waiter,seated+"/batches",batch(0),201);
        send(manager,seated+"/payments",override(1),201);

        var actions=sql.queryForList("select action from audit_event where tenant_id=?",String.class,a);
        assertTrue(actions.containsAll(List.of("ORDER_OPENED","BATCH_SENT","BILL_REQUESTED","ORDER_REOPENED",
                "ORDER_CLOSED","PAYMENT_CONFIRMED","ITEM_STARTED","ITEM_READY","ITEM_DELIVERED",
                "EMPTY_ORDER_CANCELLED","CLOSING_OVERRIDDEN")));
        assertEquals(2,Collections.frequency(actions,"BATCH_SENT"));
        String history=String.join("\n",sql.queryForList(
                "select to_jsonb(e)::text from audit_event e where tenant_id=?",String.class,a));
        String logs=output.getAll();
        for (String value:List.of("customerLabel","notes","Idempotency-Key",label,notes,openKey.toString(),batchKey.toString(),
                waiter.substring(7),cashier.substring(7),kitchen.substring(7),manager.substring(7),owner.substring(7))) {
            assertFalse(history.contains(value),"Dados privados na auditoria");
            assertFalse(logs.contains(value),"Dados privados nos logs");
        }
    }

    @Test void permissionsAndIsolation() throws Exception {
        String order=open(true);
        String item=send(waiter,order+"/batches",batch(0),201).get("itemIds").get(0).asString();
        assertEquals(1,sql.update("update tenant_settings set allow_waiter_close_order=true where tenant_id=?",a));
        assertEquals("FORBIDDEN",code(send(waiter,order+"/payments",pay(1),403)));
        UUID pending=account(a,"OWNER");
        sql.update("update user_account set must_change_password=true where id=?",pending);
        var admin=accounts.findByEmail(email).orElseThrow();
        sql.update("update user_account set must_change_password=false where id=?",admin.id);
        try {
            String forced=token(pending);
            for (String actor:List.of(token(admin.id),owner,manager,waiter,kitchen,cashier)) {
                boolean g=actor.equals(owner)||actor.equals(manager);
                boolean s=g||actor.equals(waiter), k=g||actor.equals(kitchen), c=g||actor.equals(cashier);
                var gets=Map.of(ROOT,s||c,order,s||c,ROOT+"/tables",s,ROOT+"/categories",s,ROOT+"/products",s,
                        ROOT+"/ready-items",s,"/kitchen/items",k);
                var posts=Map.of(ROOT,s,order+"/batches",s,order+"/cancel",s,order+"/closing",s||c,order+"/reopen",s||c,
                        order+"/payments",c,advance(item),k,ROOT+"/items/"+item+"/deliver",s);
                for (var routes:List.of(gets,posts)) for (var entry:routes.entrySet()) {
                    String method=routes==gets?"GET":"POST",path=entry.getKey();
                    call(method,path,null,null,401);
                    assertEquals("PASSWORD_CHANGE_REQUIRED",code(call(method,path,forced,null,403)));
                    call(method,path,actor,routes==gets?null:"{}",entry.getValue()?(routes==gets?200:400):403);
                }
            }
        } finally {
            sql.update("update user_account set must_change_password=? where id=?",admin.mustChangePassword,admin.id);
        }
        call("GET",order,other,null,404);
        call("GET",ROOT+"/products?categoryId="+cat,other,null,404);
        send(other,ROOT,seated(),404);
        send(other,advance(item),stage(0),404);
        send(other,order+"/payments",pay(1),404);
        assertEquals(0,call("GET","/kitchen/items",other,null,200).get("totalElements").asInt());
        String foreign=ROOT+"/"+send(other,ROOT,COUNTER,201).get("orderId").asString();
        send(other,foreign+"/batches",batch(0),404);
        send(owner,foreign+"/closing",rev(0),404);
    }

    @Test void databaseInvariants() throws Exception {
        String order=open(true);
        send(waiter,order+"/batches",batch(0),201);
        send(manager,order+"/payments",override(1),201);
        String scope=" where tenant_id='"+a+"'";
        for(String statement:List.of("update order_item set notes='x'"+scope,"update order_item set production_status='READY'"+scope,
                "update order_batch set sent_at=clock_timestamp() where false","delete from order_item where false",
                "truncate payment","delete from payment where false","update payment set method='CASH' where false",
                "update customer_order set tenant_id=null"+scope,"update customer_order set table_id=null"+scope,
                "update customer_order set opened_by='"+account(b,"OWNER")+"'"+scope,
                "insert into payment select gen_random_uuid(),tenant_id,order_id,received_by,confirmed_at,method,status,received_amount,applied_amount,change_amount from payment"+scope,
                "insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,unit_price_snapshot,quantity,total_price_snapshot,destination_snapshot) select gen_random_uuid(),tenant_id,batch_id,'"+food+"',product_variant_id,'x',1,1,1,'BAR' from order_item"+scope+" and product_id='"+coffee+"'",
                "insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,unit_price_snapshot,quantity,total_price_snapshot,destination_snapshot) select gen_random_uuid(),tenant_id,batch_id,product_id,product_variant_id,'x',1,1,2,'BAR' from order_item"+scope))
            assertThrows(DataAccessException.class,()->sql.execute(statement));
        open(true);
        assertThrows(DataAccessException.class,()->sql.update("""
                insert into customer_order(id,tenant_id,number,service_type,table_id,opened_by)
                values(gen_random_uuid(),?,'000000001','TABLE',?,?)
                """,a,UUID.fromString(table),ownerId));
    }

    JsonNode twice(String actor,String path,Object body,int status) throws Exception {
        UUID key=UUID.randomUUID();
        var first=new java.util.concurrent.atomic.AtomicReference<JsonNode>();
        var second=new java.util.concurrent.atomic.AtomicReference<JsonNode>();
        queue("tenant",a,()->first.getAndSet(send(actor,path,body,status,key)),()->second.getAndSet(send(actor,path,body,status,key)));
        assertEquals(first.get(),second.get());
        assertEquals(first.get(),send(actor,path,body,status,key));
        return first.get();
    }

    @Test @Timeout(90) void concurrentReplayAndConflicts() throws Exception {
        String order=ROOT+"/"+twice(waiter,ROOT,COUNTER,201).get("orderId").asString();
        String item=twice(waiter,order+"/batches",batch(0),201).get("itemIds").get(0).asString();
        twice(cashier,order+"/closing",rev(1),200);
        twice(waiter,order+"/reopen",rev(2),200);
        twice(cashier,order+"/payments",pay(3),201);
        twice(kitchen,advance(item),stage(0),200);
        twice(kitchen,advance(item),stage(1),200);
        twice(waiter,ROOT+"/items/"+item+"/deliver",rev(2),200);
        twice(waiter,open(true)+"/cancel",Map.of("version",0,"reason","Erro"),200);
        assertEquals(1,count("payment"));
        assertEquals(1,count("order_batch"));
        UUID key=UUID.randomUUID();
        var receipt=send(owner,ROOT,COUNTER,201,key);
        send(owner,ROOT,seated(),409,key);
        String path=ROOT+"/"+receipt.get("orderId").asString();
        send(owner,path+"/batches",batch(0),201,key);
        send(owner,path+"/batches",batch(1),409,key);
        send(owner,path+"/batches",Map.of("version",0,"items",List.of(line(food,"18.00",1),line(coffee,"6.00",2))),409,key);
        send(owner,order+"/batches",batch(0),409,key);
        send(owner,path+"/payments",pay(1),201,key);
        assertEquals(receipt,send(owner,ROOT,COUNTER,201,key));
        send(manager,ROOT,COUNTER,201,key);
        send(other,ROOT,COUNTER,201,key);
    }

    @Test @Timeout(90) void serialization() throws Exception {
        queue("dining_table",UUID.fromString(table),()->send(waiter,ROOT,seated(),201),()->send(owner,ROOT,seated(),409));
        String order=ROOT+"/"+read(ROOT).get("items").get(0).get("orderId").asString();
        queue("customer_order",id(order),()->send(waiter,order+"/batches",batch(0),201),
                ()->send(manager,order+"/cancel",Map.of("version",0,"reason","x"),409));
        String item=read(order).get("items").get(0).get("itemId").asString();
        queue("order_item",UUID.fromString(item),()->send(kitchen,advance(item),stage(0),200),
                ()->send(manager,advance(item),stage(0),409));
        queue("dining_table",UUID.fromString(table),()->send(manager,order+"/payments",override(1),201),
                ()->send(owner,order+"/payments",override(1),409));
        queue("dining_table",UUID.fromString(table),()->call("PATCH",TABLE+"/"+table+"/status",owner,state(false,0),200),
                ()->send(waiter,ROOT,seated(),409));
        String counter=open(false);
        send(waiter,counter+"/batches",batch(0),201);
        queue("customer_order",id(counter),()->send(waiter,counter+"/batches",batch(1),201),
                ()->send(cashier,counter+"/payments",pay(1),409));
        assertEquals("60.00",read(counter).get("subtotal").asString());
        assertEquals(1,count("payment"));
        queue("user_account",waiterId,()->sql.update("update user_account set auth_version=auth_version+1 where id=?",waiterId),
                ()->send(waiter,ROOT,COUNTER,401));
    }

    @Test void rollbackAndRetry() throws Exception {
        String order=open(true);
        for (String action:List.of("BATCH_SENT","CLOSING_OVERRIDDEN","PAYMENT_CONFIRMED","ORDER_CLOSED","result")) {
            boolean batch=action.equals("BATCH_SENT");
            String target=action.equals("result")?"idempotency_record":"audit_event";
            String condition=action.equals("result")?"response_status is null":"action<>'"+action+"'";
            int events=count("audit_event"),records=count("idempotency_record");
            UUID key=UUID.randomUUID();
            sql.execute("alter table "+target+" add constraint force_failure check ("+condition+") not valid");
            try {
                send(manager,order+(batch?"/batches":"/payments"),batch?batch(0):override(1),503,key);
            } finally {
                sql.execute("alter table "+target+" drop constraint force_failure");
            }
            assertEquals(events,count("audit_event"));
            assertEquals(records,count("idempotency_record"));
            assertEquals(0,count("payment"));
            assertEquals(batch?0:2,count("order_item"));
            assertEquals("OPEN",read(order).get("status").asString());
            if (batch) send(manager,order+"/batches",batch(0),201,key);
            if (action.equals("result")) send(manager,order+"/payments",override(1),201,key);
        }
    }

    @Test @Timeout(90) void contentionAndProgress() throws Exception {
        String order=open(false);
        String first=send(waiter,order+"/batches",batch(0),201).get("itemIds").get(0).asString();
        try (var pool=Executors.newVirtualThreadPerTaskExecutor();var connection=dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try(var statement=connection.prepareStatement("select id from order_item where id=? for update")) {
                statement.setObject(1,UUID.fromString(first));
                assertTrue(statement.executeQuery().next());
                try {
                    var blocked=pool.submit(()->send(kitchen,advance(first),stage(0),200));
                    waiting(1);
                    var payment=pool.submit(()->send(cashier,order+"/payments",pay(1),201));
                    payment.get(5,TimeUnit.SECONDS);
                    send(other,ROOT,COUNTER,201);
                    assertFalse(blocked.isDone());
                    connection.rollback();
                    blocked.get(5,TimeUnit.SECONDS);
                } finally { connection.rollback(); }
            }
        }
        String seated=open(true);
        String item=send(waiter,seated+"/batches",Map.of("version",0,"items",List.of(line(coffee,"6.00",5))),201)
                .get("itemIds").get(0).asString();
        send(kitchen,advance(item),stage(0),200);
        queue("order_item",UUID.fromString(item),()->send(kitchen,advance(item),stage(1),200),
                ()->send(cashier,seated+"/payments",pay(1),201));
        String next=open(false);
        send(owner,next+"/batches",batch(0),201);
        send(owner,next+"/closing",rev(1),200);
        queue("customer_order",id(next),()->send(waiter,next+"/reopen",rev(2),200),
                ()->send(cashier,next+"/payments",pay(2),409));
        queue("customer_order",id(next),()->send(cashier,next+"/payments",pay(3),201),
                ()->send(waiter,next+"/batches",batch(3),409));
        String empty=open(false);
        queue("customer_order",id(empty),()->send(owner,empty+"/cancel",Map.of("version",0,"reason","x"),200),
                ()->send(waiter,empty+"/batches",batch(0),409));
    }

    @Test @Timeout(90) void catalogRaces() throws Exception {
        String order=open(false);
        var edit=product(cat,"5.99");
        edit.put("version",0);
        queue("product",UUID.fromString(coffee),()->send(waiter,order+"/batches",batch(0),201),
                ()->call("PUT",PRODUCT+"/"+coffee,owner,edit,200));
        edit.put("version",1);
        edit.put("price","5.98");
        queue("product",UUID.fromString(coffee),()->call("PUT",PRODUCT+"/"+coffee,owner,edit,200),
                ()->send(waiter,order+"/batches",batch(1),409));
        queue("category",UUID.fromString(cat),()->call("PATCH",CAT+"/"+cat+"/status",manager,state(false,0),200),
                ()->send(waiter,order+"/batches",batch(1),409));
        call("PATCH",CAT+"/"+cat+"/status",manager,state(true,1),200);
        queue("product",UUID.fromString(food),()->call("PATCH",PRODUCT+"/"+food+"/status",owner,state(false,0),200),
                ()->send(waiter,order+"/batches",batch(1),409));
        assertEquals("30.00",read(order).get("subtotal").asString());
        assertEquals(1,count("order_batch"));
    }

    int reads() {
        return sql.queryForObject("""
                select sum(calls) from pg_stat_statements where (query ilike 'select %' or query ilike 'with orders%')
                and query not like '%pg_stat_statements%'
                """,Integer.class);
    }

    @Test @Timeout(90) void oppositeRacesAndRevokedReplay() throws Exception {
        queue("dining_table",UUID.fromString(table),()->send(waiter,ROOT,seated(),201),
                ()->call("PATCH",TABLE+"/"+table+"/status",manager,state(false,0),409));
        String order=ROOT+"/"+read(ROOT).get("items").get(0).get("orderId").asString();
        var items=List.of(Map.of("productId",coffee,"expectedUnitPrice","6.00","quantity",2,"notes","Sem açúcar"),
                Map.of("productId",coffee,"expectedUnitPrice","6.00","quantity",3,"notes","Com leite"));
        var result=send(waiter,order+"/batches",Map.of("version",0,"items",items),201);
        String last=result.get("itemIds").get(1).asString();
        for (var item:result.get("itemIds")) send(kitchen,advance(item.asString()),stage(0),200);
        send(kitchen,advance(result.get("itemIds").get(0).asString()),stage(1),200);
        queue("order_item",UUID.fromString(last),()->send(cashier,order+"/payments",pay(1),409),
                ()->send(kitchen,advance(last),stage(1),200));
        send(waiter,order+"/closing",rev(1),200);
        queue("dining_table",UUID.fromString(table),()->send(cashier,order+"/payments",pay(2),201),
                ()->send(waiter,order+"/reopen",rev(2),409));
        UUID key=UUID.randomUUID();
        send(waiter,ROOT,COUNTER,201,key);
        queue("user_account",waiterId,()->sql.update("update user_account set auth_version=auth_version+1 where id=?",waiterId),
                ()->send(waiter,ROOT,COUNTER,401,key));
        assertEquals(1,count("payment"));
        assertEquals(2,count("customer_order"));
    }

    @Test void canonicalReplayAndLimit() throws Exception {
        var key=UUID.randomUUID();
        var result=send(owner,ROOT,seated(),201,key);
        assertEquals(result,send(owner,ROOT,"{\"tableId\":\""+table.toUpperCase(Locale.ROOT)+"\",\"serviceType\":\"TABLE\"}",201,key));
        String order=ROOT+"/"+result.get("orderId").asString();
        sql.update("""
                insert into order_batch(id,tenant_id,order_id,sent_by) values(gen_random_uuid(),?,?,?)
                """,a,id(order),ownerId);
        sql.update("""
                insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,quantity,
                unit_price_snapshot,total_price_snapshot,destination_snapshot)
                select gen_random_uuid(),b.tenant_id,b.id,v.product_id,v.id,'X',999,999999999999.99,
                999999999999.99*999,'BAR' from order_batch b join product_variant v on v.tenant_id=b.tenant_id
                cross join generate_series(1,1001) where b.tenant_id=? and v.product_id=?
                """,a,UUID.fromString(coffee));
        sql.update("update product_variant set price=999999999999.99 where tenant_id=? and product_id=?",a,UUID.fromString(coffee));
        assertEquals("ORDER_LIMIT_EXCEEDED",code(send(owner,order+"/batches",
                Map.of("version",0,"items",List.of(line(coffee,"999999999999.99",999))),409)));
        assertEquals(1,count("order_batch"));
        assertEquals(1001,count("order_item"));
    }

    @Test @Timeout(120) void plans() throws Exception {
        sql.execute("create extension if not exists pg_stat_statements");
        sql.update("""
                insert into customer_order(id,tenant_id,number,service_type,customer_label,opened_by,status,closed_by,closed_at)
                select gen_random_uuid(),?,lpad(n::text,9,'0'),'COUNTER','B',?,
                case when n<=100 then 'OPEN' else 'CLOSED' end,case when n>100 then cast(? as uuid) end,
                case when n>100 then clock_timestamp()+interval '1 minute' end from generate_series(1,10000) n
                """,a,ownerId,ownerId);
        sql.update("""
                insert into order_batch(id,tenant_id,order_id,sent_by)
                select gen_random_uuid(),tenant_id,id,? from customer_order where tenant_id=?
                """,ownerId,a);
        sql.update("""
                insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,quantity,
                unit_price_snapshot,total_price_snapshot,destination_snapshot,production_status,started_by,started_at,ready_by,ready_at,
                delivered_by,delivered_at)
                select gen_random_uuid(),b.tenant_id,b.id,v.product_id,v.id,'Café',1,6,6,'BAR',
                case when done then 'DELIVERED' else 'PENDING' end,
                case when done then b.sent_by end,case when done then b.sent_at end,
                case when done then b.sent_by end,case when done then b.sent_at end,
                case when done then b.sent_by end,case when done then b.sent_at end
                from (select *,row_number() over(order by id)>100 as done from order_batch where tenant_id=?) b
                join product_variant v on v.tenant_id=b.tenant_id and v.product_id=?
                """,a,UUID.fromString(coffee));
        sql.execute("analyze customer_order; analyze order_batch; analyze order_item");
        for(String url:List.of(ROOT,"/kitchen/items","/kitchen/items?destination=BAR")) for(int n:List.of(1,100)) {
            sql.execute("select pg_stat_statements_reset()");
            long start=System.nanoTime();
            var result=read(url+(url.contains("?")?"&":"?")+"size="+n);
            long elapsed=System.nanoTime()-start;
            int calls=reads();
            System.out.printf("CD004 %s n=%d reads=%d us=%d bytes=%d%n",url,n,calls,elapsed/1000,json.writeValueAsBytes(result).length);
            assertEquals(n,result.get("items").size());
            assertEquals(3,calls);
        }
        String queue="""
                select i.id,b.sent_at,o.number,o.customer_label,i.quantity,i.notes,i.product_name_snapshot,i.version
                from order_item i join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                join customer_order o on o.tenant_id=b.tenant_id and o.id=b.order_id
                where i.tenant_id=? and i.production_status in ('PENDING','IN_PROGRESS')
                """;
        for(String condition:List.of(""," and i.destination_snapshot='BAR'"))
            sql.queryForList("explain (analyze,buffers) "+queue+condition+" order by b.sent_at,i.id limit 100",String.class,a)
                    .forEach(row->System.out.println("CD004 PLAN "+row));
        String order=open(false);
        int version=0, baseline=0;
        for (int n:List.of(1,50)) {
            sql.execute("select pg_stat_statements_reset()");
            long start=System.nanoTime();
            send(waiter,order+"/batches",Map.of("version",version++,"items",Collections.nCopies(n,line(coffee,"6.00",1))),201);
            long elapsed=System.nanoTime()-start;
            int calls=reads();
            System.out.printf("CD004 batch n=%d reads=%d us=%d%n",n,calls,elapsed/1000);
            if (n==1) baseline=calls;
            else assertEquals(baseline,calls);
        }
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/EventTest.java

~~~~~~java
package br.com.comanda.identity;

import br.com.comanda.shared.*;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.support.TransactionTemplate;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
@Timeout(45)
class EventTest extends OrderingFixture {
    @Value("${local.server.port}") int port;
    @Autowired TransactionTemplate tx;
    @Autowired ApplicationEventPublisher events;
    @Autowired EventRegistry registry;
    static final String ORIGIN="http://localhost:3100";
    final HttpClient client=HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();

    @AfterEach void cleanup() {
        client.shutdownNow();
    }

    HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+"/events/"+path)).timeout(Duration.ofSeconds(8));
    }

    String ticket(String actor,int status) throws Exception {
        var result=client.send(request("tickets").header("Authorization",actor)
                .POST(HttpRequest.BodyPublishers.noBody()).build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(status,result.statusCode());
        assertTrue(result.headers().firstValue("cache-control").orElseThrow().contains("no-store"));
        if (status==429) assertEquals("5",result.headers().firstValue("Retry-After").orElseThrow());
        if (status!=201) return "";
        var body=json.readTree(result.body());
        assertEquals(2,body.size());
        assertTrue(body.get("ticket").asString().matches("[\\w-]{43}"));
        assertTrue(Instant.parse(body.get("expiresAt").asString()).isBefore(Instant.now().plusSeconds(31)));
        return body.get("ticket").asString();
    }

    HttpResponse<InputStream> get(String key,String origin) throws Exception {
        var result=client.send(request("stream?ticket="+key).header("Origin",origin).build(),HttpResponse.BodyHandlers.ofInputStream());
        assertEquals(origin.equals(ORIGIN)?Optional.of(ORIGIN):Optional.empty(),
                result.headers().firstValue("Access-Control-Allow-Origin"));
        assertTrue(result.headers().firstValue("Access-Control-Allow-Credentials").isEmpty());
        return result;
    }

    BufferedReader openStream(String actor) throws Exception {
        var response=get(ticket(actor,201),ORIGIN);
        assertEquals(200,response.statusCode());
        assertEquals("no",response.headers().firstValue("X-Accel-Buffering").orElseThrow());
        var reader=new BufferedReader(new InputStreamReader(response.body()));
        assertEquals("event: heartbeat",reader.readLine());
        assertEquals("data: {}",reader.readLine());
        assertEquals("",reader.readLine());
        return reader;
    }

    void expect(BufferedReader reader,String... types) throws Exception {
        for (String type:types) {
            assertEquals("event: change",reader.readLine());
            var change=json.readTree(reader.readLine().substring(6));
            assertEquals(type,change.get("type").asString());
            assertEquals("",reader.readLine());
            var fields=new HashSet<>(Set.of("eventId","occurredAt","type"));
            if (type.startsWith("TABLE_")) fields.add("tableId");
            else if (!type.equals("QUEUE_LABEL_CHANGED")) fields.add("orderId");
            if (type.startsWith("ITEM_")) fields.addAll(Set.of("itemId","destination"));
            if (type.equals("ORDER_BATCH_SENT")) {
                fields.addAll(Set.of("items","batchId"));
                for (var line:change.get("items")) assertEquals(Set.of("itemId","destination"),line.propertyNames());
            }
            assertEquals(fields,change.propertyNames());
        }
    }

    @Test void contractAndShortJwt() throws Exception {
        for (String bad:List.of("*","https://*.example.test","https://u@host","https://host/","https://host?x","http://host:70000"))
            assertThrows(IllegalArgumentException.class,()->Security.validateOrigin(bad));
        Security.validateOrigin("http://[::1]:3100");
        for(String suffix:List.of("tickets?x","tickets")) {
            var body=suffix.equals("tickets")?HttpRequest.BodyPublishers.ofString("{}"):HttpRequest.BodyPublishers.noBody();
            var res=client.send(request(suffix).header("Authorization",owner).POST(body).build(),HttpResponse.BodyHandlers.discarding());
            assertEquals(400,res.statusCode());
        }
        var keyed=request("tickets").header("Authorization",owner).header("Idempotency-Key",UUID.randomUUID().toString())
                .POST(HttpRequest.BodyPublishers.noBody()).build();
        assertEquals(400,client.send(keyed,HttpResponse.BodyHandlers.discarding()).statusCode());
        assertEquals(405,client.send(request("tickets").build(),HttpResponse.BodyHandlers.discarding()).statusCode());
        assertEquals(401,client.send(request("tickets").POST(HttpRequest.BodyPublishers.noBody()).build(),HttpResponse.BodyHandlers.discarding()).statusCode());
        var user=accounts.findById(waiterId).orElseThrow();
        Instant exp=Instant.now().plusSeconds(3).truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
        var signed=com.auth0.jwt.JWT.create().withIssuer("comanda-digital").withSubject(waiterId.toString())
                .withClaim("role","WAITER").withClaim("tenant_id",a.toString()).withClaim("auth_version",user.authVersion)
                .withExpiresAt(exp).sign(com.auth0.jwt.algorithms.Algorithm.HMAC256(secret));
        var stream=openStream("Bearer "+signed);
        assertNull(stream.readLine());
        assertTrue(Math.abs(Duration.between(exp,Instant.now()).toMillis())<1000);
        sql.update("update user_account set must_change_password=true where id=?",waiterId);
        var denied=client.send(request("tickets").header("Authorization",waiter)
                .POST(HttpRequest.BodyPublishers.noBody()).build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(403,denied.statusCode());
        assertEquals("PASSWORD_CHANGE_REQUIRED",json.readTree(denied.body()).get("code").asString());
    }

    @Test void commitBarrierAndFailedPayments() throws Exception {
        var stream=openStream(owner);
        var release=new CountDownLatch(1);
        var staged=new CountDownLatch(1);
        try (var pool=Executors.newVirtualThreadPerTaskExecutor()) {
            var writer=pool.submit(()->tx.executeWithoutResult(status->{
                events.publishEvent(Signal.order(a,"ORDER_OPENED",UUID.randomUUID()));
                staged.countDown();
                try { release.await(3,TimeUnit.SECONDS); }
                catch(InterruptedException ex) { throw new IllegalStateException(ex); }
            }));
            assertTrue(staged.await(3,TimeUnit.SECONDS));
            try { assertFalse(stream.ready()); } finally { release.countDown(); }
            writer.get();
        }
        expect(stream,"ORDER_OPENED");
        var path=open(true);
        send(waiter,path+"/batches",batch(0),201);
        UUID key=UUID.randomUUID();
        for(String table:List.of("audit_event","idempotency_record")) {
            String check=table.equals("audit_event")?"action<>'ORDER_CLOSED'":"response_status is null";
            sql.execute("alter table "+table+" add constraint reject_event check ("+check+") not valid");
            try { send(manager,path+"/payments",override(1),503,key); }
            finally { sql.execute("alter table "+table+" drop constraint reject_event"); }
        }
        var paid=send(manager,path+"/payments",override(1),201,key);
        assertEquals(paid,send(manager,path+"/payments",override(1),201,key));
        assertEquals(1,count("payment"));
        open(true);
        expect(stream,"ORDER_OPENED","ORDER_BATCH_SENT","PAYMENT_CONFIRMED","ORDER_CLOSED","ORDER_OPENED");
    }

    @Test void admissionBehindRevocation() throws Exception {
        String key=ticket(waiter,201);
        queue("user_account",waiterId,()->call("POST","/auth/logout",waiter,null,204),()->{
            assertEquals(401,get(key,ORIGIN).statusCode());
            return null;
        });
        var fresh=token(waiterId);
        var stream=openStream(fresh);
        tx.executeWithoutResult(status->{
            events.publishEvent(new EventRegistry.AccountCut(waiterId,100));
            status.setRollbackOnly();
        });
        send(fresh,ROOT,COUNTER,201);
        expect(stream,"ORDER_OPENED");
        call("PUT",TEAM+"/"+waiterId,owner,Map.of("email","changed@example.test","name","Ana","role","CASHIER","version",0),200);
        closed(stream);
    }


    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
            "logout,true,false","password,true,false","team,true,false","tenant,true,false",
            "logout,false,false","password,false,false","team,false,false","tenant,false,false",
            "logout,true,true","password,true,true","team,true,true","tenant,true,true",
            "logout,false,true","password,false,true","team,false,true","tenant,false,true"})
    void lockedAdmission(String action,boolean issue,boolean admissionFirst) throws Exception {
        var live=openStream(waiter);
        var isolated=openStream(other);
        var key=ticket(waiter,201);
        var admin=accounts.findByEmail(email).orElseThrow();
        if (action.equals("tenant")) sql.update("update user_account set must_change_password=false where id=?",admin.id);
        if (action.equals("password")) sql.update("update user_account set password_hash=? where id=?",encoder.encode(password),waiterId);
        Callable<Void> revoke=()->{
            switch (action) {
                case "logout" -> call("POST","/auth/logout",waiter,null,204);
                case "password" -> change(waiter,password,password+"x",204);
                case "team" -> call("PATCH",TEAM+"/"+waiterId+"/status",owner,state(false,0),200);
                case "tenant" -> call("PATCH","/admin/tenants/"+a+"/status",token(admin.id),state(false,0),200);
                default -> fail();
            }
            return null;
        };
        try {
            boolean unit=action.equals("tenant");
            String table=unit?"tenant":"user_account";
            UUID target=unit?a:waiterId;
            if (admissionFirst) {
                // Uma segunda trava compatível mantém a revogação na fila até a ativação HTTP.
                try (var pool=Executors.newVirtualThreadPerTaskExecutor(); var gate=dataSource.getConnection()) {
                    gate.setAutoCommit(false);
                    try (var lock=gate.prepareStatement("select id from "+table+" where id=? for share")) {
                        lock.setObject(1,target);
                        assertTrue(lock.executeQuery().next());
                    }
                    var issued=issue?ticket(waiter,201):null;
                    var admitted=issue?null:openStream(waiter);
                    var cut=pool.submit(revoke);
                    try { waiting(1); } finally { gate.rollback(); }
                    cut.get(10,TimeUnit.SECONDS);
                    if (issue) assertEquals(401,get(issued,ORIGIN).statusCode());
                    else closed(admitted);
                }
            } else {
                queue(table,target,revoke,()->{
                    if (issue) ticket(waiter,401);
                    else assertEquals(401,get(key,ORIGIN).statusCode());
                    return null;
                });
            }
            closed(live);
            assertEquals(401,get(key,ORIGIN).statusCode());
            call("POST",TABLE,other,Map.of("label","97","capacity",2),201);
            expect(isolated,"TABLE_CREATED");
            if(unit) {
                call("PATCH","/admin/tenants/"+a+"/status",token(admin.id),state(true,1),200);
                ticket(waiter,401);
                openStream(token(waiterId));
            }
        } finally {
            if(action.equals("tenant")) sql.update("update user_account set must_change_password=? where id=?",
                    admin.mustChangePassword,admin.id);
        }
    }

    @Test void queryBudgetWithSubscribers() throws Exception {
        sql.execute("create extension if not exists pg_stat_statements");
        var path=open(false);
        var readers=new ArrayList<BufferedReader>();
        for(int n:List.of(1,6)) {
            while (readers.size()<n) readers.add(openStream(kitchen));
            sql.execute("select pg_stat_statements_reset()");
            long start=System.nanoTime();
            send(waiter,path+"/batches",batch(n==1?0:1),201);
            for(var reader:readers) expect(reader,"ORDER_BATCH_SENT");
            long elapsed=(System.nanoTime()-start)/1000;
            int calls=sql.queryForObject("""
                    select sum(calls) from pg_stat_statements where query ilike 'select %'
                    and query not like '%pg_stat_statements%'
                    """,Integer.class);
            System.out.printf("CD005 streams=%d batch_reads=%d delivery_us=%d%n",n,calls,elapsed);
            assertEquals(8,calls);
        }
    }

    void preflight(String key,String origin,String method,int status) throws Exception {
        var options=request("stream?ticket="+key).header("Origin",origin)
                .header("Access-Control-Request-Method",method).method("OPTIONS",HttpRequest.BodyPublishers.noBody());
        var result=client.send(options.build(),HttpResponse.BodyHandlers.discarding());
        assertEquals(status,result.statusCode());
        if (status==204) {
            assertEquals(ORIGIN,result.headers().firstValue("Access-Control-Allow-Origin").orElseThrow());
            assertEquals("GET",result.headers().firstValue("Access-Control-Allow-Methods").orElseThrow());
        } else assertTrue(result.headers().firstValue("Access-Control-Allow-Origin").isEmpty());
    }

    @Test void raceAndCors(CapturedOutput logs) throws Exception {
        String key=ticket(owner,201);
        preflight(key,ORIGIN,"GET",204);
        preflight(key,"https://example.test","GET",403);
        preflight(key,ORIGIN,"POST",403);
        assertEquals(403,client.send(request("stream?ticket="+key).build(),HttpResponse.BodyHandlers.discarding()).statusCode());
        assertEquals(401,client.send(request("stream").header("Origin",ORIGIN).build(),HttpResponse.BodyHandlers.discarding()).statusCode());
        assertEquals(403,get(key,"https://example.test").statusCode());
        assertEquals(400,get(key+"&ticket=x",ORIGIN).statusCode());
        try (var pool=Executors.newVirtualThreadPerTaskExecutor()) {
            var start=new CyclicBarrier(2);
            Callable<Integer> attempt=()->{
                start.await();
                var result=get(key,ORIGIN);
                result.body().close();
                return result.statusCode();
            };
            var one=pool.submit(attempt);
            var two=pool.submit(attempt);
            assertEquals(Set.of(200,401),Set.of(one.get(),two.get()));
        }
        assertEquals(401,get(key,ORIGIN).statusCode());
        assertFalse(logs.getAll().contains(key));
        for(int i=0;i<8;i++) ticket(manager,201);
        ticket(manager,429);
        for(int i=0;i<6;i++) openStream(cashier);
        assertEquals(429,get(ticket(cashier,201),ORIGIN).statusCode());
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(booleans={false,true})
    void catalogAndRollback(boolean reverse) throws Exception {
        if (reverse) {
            var old=a;
            a=b;
            b=old;
            var temp=owner;
            owner=other;
            other=temp;
            manager=token(account(a,"MANAGER"));
            menu();
        }
        var s=openStream(waiter);
        var k=openStream(kitchen);
        var c=openStream(cashier);
        var all=openStream(manager);
        var isolated=openStream(other);
        tx.executeWithoutResult(status->{
            events.publishEvent(Signal.order(a,"ORDER_OPENED",UUID.randomUUID()));
            status.setRollbackOnly();
        });
        String path=open(true);
        var key=UUID.randomUUID();
        var result=send(waiter,path+"/batches",batch(0),201,key);
        assertEquals(result,send(waiter,path+"/batches",batch(0),201,key));
        call("PUT",TABLE+"/"+table,owner,Map.of("label","02","capacity",3,"version",0),200);
        send(waiter,path+"/closing",rev(1),200);
        send(waiter,path+"/reopen",rev(2),200);
        send(manager,path+"/payments",override(3),201);
        String item=result.get("itemIds").get(0).asString();
        send(kitchen,advance(item),stage(0),200);
        send(kitchen,advance(item),stage(1),200);
        send(waiter,"/orders/items/"+item+"/deliver",rev(2),200);
        call("PATCH",TABLE+"/"+table+"/status",owner,state(false,1),200);
        call("PATCH",TABLE+"/"+table+"/status",owner,state(true,2),200);
        call("PUT",TABLE+"/"+table,owner,Map.of("label","02","capacity",5,"version",3),200);
        String empty=open(true);
        send(waiter,empty+"/cancel",Map.of("version",0,"reason","Erro"),200);
        add(TABLE,Map.of("label","03","capacity",2));
        call("POST",TABLE,other,Map.of("label","99","capacity",2),201);
        expect(isolated,"TABLE_CREATED");
        expect(s,"ORDER_OPENED","ORDER_BATCH_SENT","TABLE_LABEL_CHANGED","BILL_REQUESTED","ORDER_REOPENED",
                "ORDER_CLOSED","ITEM_STARTED","ITEM_READY","ITEM_DELIVERED","TABLE_DEACTIVATED","TABLE_ACTIVATED",
                "TABLE_UPDATED","ORDER_OPENED","EMPTY_ORDER_CANCELLED","TABLE_CREATED");
        expect(k,"ORDER_BATCH_SENT","QUEUE_LABEL_CHANGED","ITEM_STARTED","ITEM_READY");
        expect(c,"ORDER_OPENED","ORDER_BATCH_SENT","TABLE_LABEL_CHANGED","BILL_REQUESTED","ORDER_REOPENED",
                "PAYMENT_CONFIRMED","ORDER_CLOSED","ITEM_STARTED","ITEM_READY","ITEM_DELIVERED","ORDER_OPENED","EMPTY_ORDER_CANCELLED");
        expect(all,"ORDER_OPENED","ORDER_BATCH_SENT","TABLE_LABEL_CHANGED","QUEUE_LABEL_CHANGED","BILL_REQUESTED","ORDER_REOPENED",
                "PAYMENT_CONFIRMED","ORDER_CLOSED","ITEM_STARTED","ITEM_READY","ITEM_DELIVERED","TABLE_DEACTIVATED",
                "TABLE_ACTIVATED","TABLE_UPDATED","ORDER_OPENED","EMPTY_ORDER_CANCELLED","TABLE_CREATED");
    }

    void closed(BufferedReader reader) throws Exception {
        assertNull(CompletableFuture.supplyAsync(()->{
            try { return reader.readLine(); } catch(IOException ex) { throw new UncheckedIOException(ex); }
        }).get(2,TimeUnit.SECONDS));
    }

    @Test void mixedBatchAndDisconnectedPeer(CapturedOutput output) throws Exception {
        var reader=openStream(manager);
        var disconnected=openStream(kitchen);
        disconnected.close();
        String path=open(false);
        var lines=java.util.stream.IntStream.range(0,50)
                .mapToObj(i->i%2==0?line(food,"18.00",3):line(coffee,"6.00",2)).toList();
        send(waiter,path+"/batches",Map.of("version",0,"items",lines),201);
        expect(reader,"ORDER_OPENED");
        assertEquals("event: change",reader.readLine());
        var batch=json.readTree(reader.readLine().substring(6));
        assertEquals("ORDER_BATCH_SENT",batch.get("type").asString());
        assertEquals(50,batch.get("items").size());
        assertEquals("",reader.readLine());
        var ids=new HashSet<String>();
        for (int i=0;i<50;i++) {
            var line=batch.get("items").get(i);
            assertEquals(i%2==0?"KITCHEN":"BAR",line.get("destination").asString());
            assertTrue(ids.add(line.get("itemId").asString()));
        }
        var payment=Map.of("version",1,"method","PIX","receivedAmount","1650.00");
        var key=UUID.randomUUID();
        var paid=send(cashier,path+"/payments",payment,201,key);
        assertEquals(paid,send(cashier,path+"/payments",payment,201,key));
        expect(reader,"PAYMENT_CONFIRMED","ORDER_CLOSED");
        send(kitchen,advance(batch.get("items").get(0).get("itemId").asString()),stage(0),200);
        expect(reader,"ITEM_STARTED");
        assertEquals(1,count("payment"));
        assertFalse(output.getAll().contains("AuthorizationDeniedException"));
    }

    @Test void stalledTcpClient() throws Exception {
        try (var socket=new Socket()) {
            socket.setReceiveBufferSize(1024);
            socket.connect(new InetSocketAddress("127.0.0.1",port));
            socket.setSoTimeout(2500);
            var key=ticket(kitchen,201);
            socket.getOutputStream().write(("GET /events/stream?ticket="+key+" HTTP/1.1\r\nHost: localhost:"+port+
                    "\r\nOrigin: "+ORIGIN+"\r\nConnection: close\r\n\r\n").getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            var lines=java.util.stream.IntStream.range(0,50).mapToObj(i->new Signal.Line(UUID.randomUUID(),"BAR")).toList();
            var batch=Signal.batch(a,UUID.randomUUID(),UUID.randomUUID(),Instant.now(),lines);
            var active=(Map<?,?>)org.springframework.test.util.ReflectionTestUtils.getField(registry,"active");
            Object target=null;
            for(int i=0;i<200 && target==null;i++) {
                Thread.sleep(10);
                synchronized(registry) {
                    for (var entry:active.entrySet())
                        if (((EventRegistry.Reservation)entry.getKey()).access().tenant().equals(a)) target=entry.getValue();
                }
            }
            assertNotNull(target);
            boolean stalled=false;
            int sent=0;
            for (;sent<5000 && !stalled;sent++) {
                registry.deliver(batch);
                Thread.sleep(2);
                synchronized(target) {
                    var task=(Future<?>)org.springframework.test.util.ReflectionTestUtils.getField(target,"stalled");
                    stalled=task!=null && !task.isDone();
                }
            }
            assertTrue(stalled);
            long start=System.nanoTime();
            var pool=(ThreadPoolExecutor)org.springframework.test.util.ReflectionTestUtils.getField(registry,"writers");
            assertEquals(0,pool.getActiveCount());
            var fast=openStream(owner);
            open(false);
            expect(fast,"ORDER_OPENED");
            while (System.nanoTime()-start<TimeUnit.SECONDS.toNanos(7)) {
                synchronized(registry) { if (!active.containsValue(target)) break; }
                Thread.sleep(20);
            }
            long elapsed=TimeUnit.NANOSECONDS.toMillis(System.nanoTime()-start);
            System.out.println("SSE frames="+sent+" stall_ms="+elapsed+" heap_bytes="+
                    java.lang.management.ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed());
            assertEquals(0,((Queue<?>)org.springframework.test.util.ReflectionTestUtils.getField(target,"queue")).size());
            assertTrue(elapsed>=4800 && elapsed<6200);
            socket.getInputStream().transferTo(OutputStream.nullOutputStream());
        }
    }

    @Test void revocations() throws Exception {
        var stream=openStream(owner);
        var pending=ticket(owner,201);
        call("POST","/auth/logout",owner,null,204);
        closed(stream);
        assertEquals(401,get(pending,ORIGIN).statusCode());
        sql.update("update user_account set password_hash=? where id=?",encoder.encode(password),ownerId);
        owner=token(ownerId);
        stream=openStream(owner);
        change(owner,password,password+"a",204);
        closed(stream);
        stream=openStream(waiter);
        owner=token(ownerId);
        var member=TEAM+"/"+waiterId;
        call("PUT",member,owner,Map.of("name","Bia","role","WAITER","email",waiterId+"@example.test","version",0),200);
        open(false);
        expect(stream,"ORDER_OPENED");
        call("PUT",member,owner,Map.of("name","Bia","role","WAITER","email",UUID.randomUUID()+"@example.test","version",1),200);
        closed(stream);
        stream=openStream(token(waiterId));
        call("PATCH",member+"/status",owner,state(false,2),200);
        closed(stream);
        stream=openStream(manager);
        pending=ticket(manager,201);
        var admin=accounts.findByEmail(email).orElseThrow().id;
        boolean original=accounts.findById(admin).orElseThrow().mustChangePassword;
        sql.update("update user_account set must_change_password=false where id=?",admin);
        try {
        ticket(token(admin),403);
        call("PATCH","/admin/tenants/"+a+"/status",token(admin),state(false,0),200);
        } finally { sql.update("update user_account set must_change_password=? where id=?",original,admin); }
        closed(stream);
        assertEquals(401,get(pending,ORIGIN).statusCode());
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/SessionTest.java

~~~~~~java
package br.com.comanda.identity;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SessionTest extends ApiFixture {
    @Test void lifecycle(CapturedOutput output) throws Exception {
        mvc.perform(get("/health")).andExpect(status().isOk());
        var admin = accounts.findByEmail(email).orElseThrow();
        String old = login(" ADMIN@example.test ", first, 200);
        mvc.perform(get("/probe").header("Authorization", old)).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("PASSWORD_CHANGE_REQUIRED"));
        mvc.perform(get("/auth/me").header("Authorization", old)).andExpect(jsonPath("$.tenantId").value(org.hamcrest.Matchers.nullValue()))
                .andExpect(jsonPath("$.mustChangePassword").value(true));
        refused(old + "x");
        refused("Bearer " + JWT.create().withIssuer("comanda-digital").withSubject(admin.id.toString())
                .withClaim("role", "ADMIN").withClaim("tenant_id", "global").withClaim("auth_version", 0L)
                .withExpiresAt(Instant.now().minusSeconds(60)).sign(Algorithm.HMAC256(secret)));
        String next = UUID.randomUUID().toString();
        change(old, next, first, 400);
        change(old, first, "curta", 400);
        change(old, first, first, 400);
        change(old, first, "é".repeat(37), 400);
        var same = accounts.findByEmail(email).orElseThrow();
        assertEquals(admin.passwordHash, same.passwordHash);
        assertEquals(0, same.authVersion);
        change(old, first, next, 204);
        refused(old);
        assertEquals(0, accounts.rotatePassword(admin.id, 0, admin.passwordHash));
        bootstrap.run(null);
        assertEquals(1, sql.queryForObject("select count(*) from user_account where role='ADMIN'", Integer.class));
        login(email, first, 401);
        String token = login(email, next, 200);
        mvc.perform(get("/probe").header("Authorization", token)).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        String other = login(email, next, 200);
        assertNotEquals(token, other);
        mvc.perform(post("/auth/logout").header("Authorization", token)).andExpect(status().isNoContent());
        refused(other);
        refused(token);
        assertEquals(2, accounts.findByEmail(email).orElseThrow().authVersion);
        for (String sensitive : List.of(first, next, secret, admin.passwordHash, token.substring(7), old.substring(7))) {
            assertFalse(output.getAll().contains(sensitive), "Dado sensível no log");
        }
    }

    @Test void invalidInput(CapturedOutput output) throws Exception {
        mvc.perform(post("/auth/login").contentType("text/plain").content(first))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.code").value("UNSUPPORTED_MEDIA_TYPE"));
        assertFalse(output.getAll().contains(first));
        mvc.perform(post("/auth/login").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fields.email").exists()).andExpect(jsonPath("$.fields.password").exists());
        mvc.perform(get("/auth/me")).andExpect(status().isUnauthorized());
    }

    private Account pendingOwner() {
        UUID tenant = UUID.randomUUID(), id = UUID.randomUUID();
        sql.update("insert into tenant (id,name,active,display_name,slug,timezone) values (?, 'Unidade', true,'Unidade',gen_random_uuid()::text,'America/Manaus')", tenant);
        sql.update("insert into user_account (id,tenant_id,name,email,password_hash,role,active,must_change_password,auth_version) values (?, ?, 'Teste', ?, ?, 'OWNER', true, true, 0)",
                id, tenant, id + "@example.test", encoder.encode(first));
        return accounts.findById(id).orElseThrow();
    }

    @Test void disabledTenantPreventsBothWrites() {
        var owner = pendingOwner();
        sql.update("update tenant set active=false where id=?", owner.tenant.id());
        assertEquals(0, accounts.rotatePassword(owner.id, 0, encoder.encode(UUID.randomUUID().toString())));
        assertEquals(0, accounts.revokeSession(owner.id, 0));
        var current = accounts.findById(owner.id).orElseThrow();
        assertEquals(owner.passwordHash, current.passwordHash);
        assertTrue(current.mustChangePassword);
        assertEquals(0, current.authVersion);
    }

    @Test void signedClaimsMustMatch() throws Exception {
        var owner = pendingOwner();
        String tenant = owner.tenant.id().toString();
        refused(signed(owner, "MANAGER", tenant));
        refused(signed(owner, owner.role, UUID.randomUUID().toString()));
        mvc.perform(get("/auth/me").header("Authorization", signed(owner, owner.role, tenant)))
                .andExpect(status().isOk());
    }

    String signed(Account account, String role, String tenant) {
        return "Bearer " + JWT.create().withIssuer("comanda-digital").withSubject(account.id.toString())
                .withClaim("role", role).withClaim("tenant_id", tenant).withClaim("auth_version", account.authVersion)
                .withExpiresAt(Instant.now().plusSeconds(60)).sign(Algorithm.HMAC256(secret));
    }

    @Test @Timeout(45)
    void passwordChangeAndLogoutCompeteForTheSameVersion() throws Exception {
        var owner = pendingOwner();
        String token = login(owner.email, first, 200);
        String next = UUID.randomUUID().toString();
        String body = json.writeValueAsString(Map.of("currentPassword", first, "newPassword", next));

        // O lock de teste libera as escritas só depois que ambas passaram pela autenticação.
        try (var pool = Executors.newFixedThreadPool(2); var blocker = dataSource.getConnection()) {
            blocker.setAutoCommit(false);
            try (var lock = blocker.prepareStatement("select id from user_account where id=? for update")) {
                lock.setObject(1, owner.id);
                try (var rows = lock.executeQuery()) { assertTrue(rows.next()); }
            }
            var change = pool.submit(() -> mvc.perform(post("/auth/change-password")
                    .header("Authorization", token).contentType("application/json").content(body))
                    .andReturn().getResponse().getStatus());
            var logout = pool.submit(() -> mvc.perform(post("/auth/logout").header("Authorization", token))
                    .andReturn().getResponse().getStatus());
            try {
                long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
                while (sql.queryForObject("""
                        select count(*) from pg_stat_activity where datname=current_database()
                        and wait_event_type='Lock' and query ilike '%update user_account%'
                        """, Integer.class) < 2) {
                    if (System.nanoTime() >= deadline) fail("As duas escritas não chegaram ao lock do PostgreSQL");
                    Thread.sleep(25);
                }
            } finally {
                blocker.rollback();
            }
            int changed = change.get(10, TimeUnit.SECONDS);
            int revoked = logout.get(10, TimeUnit.SECONDS);
            assertEquals(List.of(204, 401), List.of(changed, revoked).stream().sorted().toList());
            var current = accounts.findById(owner.id).orElseThrow();
            assertEquals(1, current.authVersion);
            assertEquals(revoked == 204, current.mustChangePassword);
            if (revoked == 204) assertEquals(owner.passwordHash, current.passwordHash);
            else assertTrue(encoder.matches(next, current.passwordHash));
        }
        refused(token);
    }

    @Test void isolation() throws Exception {
        UUID a = UUID.randomUUID(), b = UUID.randomUUID();
        sql.update("insert into tenant (id,name,active,display_name,slug,timezone) values (?, 'A', true,'A','a','America/Manaus'), (?, 'B', true,'B','b','America/Manaus')", a, b);
        String hash = encoder.encode(first);
        String insert = "insert into user_account (id,tenant_id,name,email,password_hash,role,active,must_change_password,auth_version) values (?, ?, 'Teste', ?, ?, ?, true, false, 0)";
        assertThrows(DataIntegrityViolationException.class, () -> sql.update(insert, UUID.randomUUID(), a, "x", hash, "ADMIN"));
        assertThrows(DataIntegrityViolationException.class, () -> sql.update(insert, UUID.randomUUID(), null, "x", hash, "OWNER"));
        for (String role : List.of("OWNER", "MANAGER", "WAITER", "CASHIER", "KITCHEN")) {
            String address = role.toLowerCase(Locale.ROOT) + "@example.test";
            UUID id = UUID.randomUUID();
            UUID tenant = role.equals("KITCHEN") ? b : a;
            sql.update(insert, id, tenant, address, hash, role);
            String token = login(address, first, 200);
            mvc.perform(get("/auth/me").param("tenantId", (tenant == a ? b : a).toString())
                    .header("Authorization", token)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id.toString())).andExpect(jsonPath("$.role").value(role))
                    .andExpect(jsonPath("$.tenantId").value(tenant.toString())).andExpect(jsonPath("$.passwordHash").doesNotExist());
            mvc.perform(get("/probe").header("Authorization", token)).andExpect(status().isForbidden());
            if (tenant == b) sql.update("update tenant set active=false where id=?", b);
            else sql.update("update user_account set active=false where id=?", id);
            refused(token);
        }
        String generic = login("unknown@example.test", first, 401);
        assertEquals(generic, login(email, "incorrect", 401));
        assertEquals(generic, login("owner@example.test", first, 401));
        assertEquals(generic, login("kitchen@example.test", first, 401));
        assertEquals(4, sql.queryForObject("select count(*) from flyway_schema_history where success", Integer.class));
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/ErrorsTest.java

~~~~~~java
package br.com.comanda.identity;

import br.com.comanda.shared.Errors;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(OutputCaptureExtension.class)
class ErrorsTest {
    @Test void separatesFailuresWithoutLoggingExceptionMessages(CapturedOutput output) {
        String sensitive = UUID.randomUUID().toString();
        var unavailable = Errors.serverFailure(new DataAccessResourceFailureException(sensitive));
        var integrity = Errors.serverFailure(new org.springframework.dao.DataIntegrityViolationException(sensitive));
        assertFalse(integrity.getBody().toString().contains(sensitive));
        var internal = Errors.serverFailure(new IllegalStateException(sensitive));
        assertEquals(503, unavailable.getStatusCode().value());
        assertEquals("UNAVAILABLE", unavailable.getBody().code());
        assertEquals(500, internal.getStatusCode().value());
        assertEquals("INTERNAL_ERROR", internal.getBody().code());
        assertTrue(output.getAll().contains("ERROR"));
        assertTrue(output.getAll().contains("IllegalStateException"));
        assertFalse(output.getAll().contains(sensitive));
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/shared/EventRegistryTest.java

~~~~~~java
package br.com.comanda.shared;

import br.com.comanda.shared.EventRegistry.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.transaction.support.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EventRegistryTest {
    private final Instant now=Instant.parse("2026-01-01T00:00:00Z");
    private final Clock clock=mock(Clock.class);
    private final UUID tenant=UUID.randomUUID(), actor=UUID.randomUUID();
    private EventRegistry registry;

    @BeforeEach void start() {
        when(clock.instant()).thenReturn(now);
        var env=new MockEnvironment();
        for (String name:List.of("tickets","streams")) {
            env.setProperty("events."+name+".account","1");
            env.setProperty("events."+name+".tenant","2");
            env.setProperty("events."+name+".total","3");
        }
        registry=new EventRegistry(null,e->{},env,clock);
        TransactionSynchronizationManager.initSynchronization();
    }

    @AfterEach void finish() {
        TransactionSynchronizationManager.clearSynchronization();
        registry.shutdown();
    }

    Access access(UUID store, UUID id, int seconds) {
        return new Access(store,id,"WAITER",2,now.plusSeconds(seconds),Set.of(Signal.Channel.S));
    }

    @Test void failedStartReleasesReservationBeforeCommit() {
        var user=access(tenant,actor,60);
        var entry=registry.consume(registry.issue(user).ticket());
        registry.reserve(entry);
        var request=new org.springframework.mock.web.MockHttpServletRequest();
        request.setAsyncSupported(false);
        var response=new org.springframework.mock.web.MockHttpServletResponse();
        var failure=assertThrows(ApiFailure.class,()->registry.activate(entry,request,response));
        assertEquals(503,failure.status);
        assertEquals("UNAVAILABLE",failure.problem.code());
        assertFalse(response.isCommitted());
        assertNull(request.getAttribute("admittedStream"));
        assertEquals(401,assertThrows(ApiFailure.class,()->registry.activate(entry,request,response)).status);
        registry.reserve(registry.consume(registry.issue(user).ticket()));
    }

    @Test void exactDeadlinesAndSweep() {
        var user=access(tenant,actor,60);
        var ticket=registry.issue(user);
        assertEquals(now.plusSeconds(30),ticket.expiresAt());
        when(clock.instant()).thenReturn(now.plusSeconds(30));
        assertThrows(ApiFailure.class,()->registry.consume(ticket.ticket()));
        var shortTicket=registry.issue(access(tenant,actor,31));
        assertEquals(now.plusSeconds(31),shortTicket.expiresAt());
        when(clock.instant()).thenReturn(now.plusSeconds(31));
        registry.clean();
        assertDoesNotThrow(()->registry.issue(user));
    }

    @Test void quotasAndRollback() {
        var one=access(tenant,actor,60);
        var two=access(tenant,UUID.randomUUID(),60);
        var sameTenant=access(tenant,UUID.randomUUID(),60);
        var third=access(UUID.randomUUID(),UUID.randomUUID(),60);
        var fourth=access(UUID.randomUUID(),UUID.randomUUID(),60);
        for(boolean reserve:List.of(false,true)) {
            java.util.function.Consumer<Access> add=user->{
                var ticket=registry.issue(user);
                if (reserve) registry.reserve(registry.consume(ticket.ticket()));
            };
            add.accept(one);
            assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(one)).status);
            add.accept(two);
            assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(sameTenant)).status);
            add.accept(third);
            assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(fourth)).status);
            TransactionSynchronizationManager.getSynchronizations()
                    .forEach(sync->sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
        }
    }

    @Test void pendingRevocationCannotReinsertOrRemoveSuccessor() {
        var user=access(tenant,actor,60);
        var entry=registry.consume(registry.issue(user).ticket());
        registry.reserve(entry);
        registry.revoke(new AccountCut(actor,3));
        assertEquals(401,assertThrows(ApiFailure.class,()->registry.activate(entry,null,null)).status);
        var next=registry.issue(new Access(tenant,actor,"WAITER",3,user.expiry(),user.channels()));
        registry.revoke(new TenantCut(tenant,entry.generation()));
        registry.revoke(new AccountCut(actor,3));
        assertEquals(3,registry.consume(next.ticket()).access().version());
    }
}

~~~~~~

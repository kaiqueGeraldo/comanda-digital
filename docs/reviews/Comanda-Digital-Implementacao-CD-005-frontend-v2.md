# Revisão externa da implementação CD-005 · frontend v2

Atue como revisor técnico independente e responda em pt-BR. Reavalie em especial as ressalvas da primeira revisão. No backend, verifique falhas antes e depois de comprometer a resposta, uso de Clock, CORS e as duas ordens de admissão e revogação. No frontend, verifique os GET em T=0 e T=5 s, o estado ao voltar à aba, a região acessível, o som recusado e a troca de URL sem expor tickets. Compare a implementação entregue em 29/12/2026 com os doze critérios do CD-005, o contrato do CD-004 e os sete ajustes incorporados. Este é o volume de frontend. Consulte o volume complementar para conferir a outra ponta do contrato.

Confira validação do endereço público em execução, respostas do BFF, concorrência entre leituras, suspensão do polling, reconexão, áudio e acessibilidade. Tente demonstrar uma confirmação obsoleta em T=0, perda de rascunho, alerta duplicado ou vazamento de credenciais. Revise as medições nos três contextos Playwright.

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

## comanda-digital-frontend/package.json

~~~~~~json
{
  "name": "comanda-digital-frontend",
  "private": true,
  "type": "module",
  "scripts": {
    "dev": "next dev -p 3100",
    "start": "next start -p 3100",
    "build": "next build",
    "lint": "eslint .",
    "typecheck": "tsc --noEmit",
    "test": "vitest run",
    "test:e2e": "playwright test"
  },
  "dependencies": {
    "lucide-react": "^1.96.0",
    "next": "^16.1.6",
    "react": "^19.2.3",
    "react-dom": "^19.2.3"
  },
  "devDependencies": {
    "@playwright/test": "^1.57.0",
    "@tailwindcss/postcss": "^4",
    "@testing-library/dom": "^10",
    "@testing-library/react": "^16.3.0",
    "@testing-library/user-event": "^14",
    "@types/node": "^22",
    "@types/react": "^19",
    "@types/react-dom": "^19",
    "eslint": "^9",
    "eslint-config-next": "^16",
    "jsdom": "^31.3.0",
    "tailwindcss": "^4",
    "typescript": "^5",
    "vitest": "^4"
  }
}

~~~~~~

## comanda-digital-frontend/playwright.config.ts

~~~~~~ts
import { defineConfig } from "@playwright/test";
const port = Number(process.env.CD_WEB_PORT ?? 3100);
const baseURL = "http://localhost:" + port;
export default defineConfig({
  testDir: "tests/e2e",
  timeout: 480000,
  expect: { timeout: 15000 },
  use: { baseURL, viewport: { width: 360, height: 740 } },
  webServer: process.env.CD_E2E_DEV === "1" ? undefined : {
    command: "npx --no-install next start -p " + port,
    url: baseURL + "/login",
    env: { API_URL: "http://127.0.0.1:" + (process.env.CD_API_PORT ?? "8180"), APP_ORIGIN: baseURL },
    reuseExistingServer: false,
  },
});

~~~~~~

## comanda-digital-frontend/vitest.config.ts

~~~~~~ts
import { defineConfig } from "vitest/config";
export default defineConfig({ test: { include: ["tests/**/*.test.ts*"], maxWorkers: 3 } });

~~~~~~

## comanda-digital-frontend/next.config.ts

~~~~~~ts
import type { NextConfig } from "next";

// O repositório mantém suas instruções na raiz.
const config: NextConfig = {
  agentRules: false,
  experimental: { agentUpgrade: false },
};

export default config;

~~~~~~

## comanda-digital-frontend/src/session.ts

~~~~~~ts
export const cookieName = "cd_session";
export type Identity = {
  id: string;
  name: string;
  email: string;
  role: "ADMIN" | "OWNER" | "MANAGER" | "WAITER" | "CASHIER" | "KITCHEN";
  tenantId: string | null;
  tenantName: string | null;
  mustChangePassword: boolean;
};

export function destination(user: Identity) {
  return user.mustChangePassword ? "/alterar-senha" : user.role === "ADMIN" ? "/admin"
    : user.role === "OWNER" || user.role === "MANAGER" ? "/gestao" :
    user.role === "WAITER" ? "/salao" : user.role === "KITCHEN" ? "/cozinha" : "/caixa";
}

export function permitted(user: Identity, area: string) {
  if (user.mustChangePassword) return false;
  if (["OWNER","MANAGER"].includes(user.role)) return ["gestao","salao","cozinha","caixa"].includes(area);
  return destination(user) === "/"+area;
}

export function identity({ id, name, email, role, tenantId, tenantName, mustChangePassword }: Identity): Identity {
  return { id, name, email, role, tenantId, tenantName, mustChangePassword };
}

export function backend(method: string, path: string, token?: string, body?: string, key?: string) {
  const base = process.env.API_URL?.replace(/\/+$/, "");
  return fetch(base + path, {
    method,
    headers: {
      ...(token ? { Authorization: "Bearer " + token } : {}),
      ...(key ? { "Idempotency-Key":key } : {}),
      ...(body ? { "Content-Type": "application/json" } : {}),
    },
    body,
    cache: "no-store",
    redirect: "error",
    signal: AbortSignal.timeout(10000),
  });
}

~~~~~~

## comanda-digital-frontend/src/proxy.ts

~~~~~~ts
import { NextRequest, NextResponse } from "next/server";
import { backend, cookieName, destination, permitted, identity } from "./session";

export const config = { matcher: ["/gestao/:path*", "/salao/:path*", "/cozinha/:path*", "/caixa/:path*"] };

function notice(status: number, title: string, href: string, label: string) {
  return new NextResponse(`<!doctype html><html lang="pt-BR"><meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${title}</title><main><h1>${title}</h1><a style="display:inline-block;padding:16px" href="${href}">${label}</a></main></html>`,
    { status, headers: { "Content-Type":"text/html; charset=utf-8", "Cache-Control":"private, no-store" } });
}

export async function proxy(req: NextRequest) {
  const redirect = (path: string) => NextResponse.redirect(new URL(path,req.url),
    {headers:{"Cache-Control":"private, no-store"}});
  const retry = () => notice(503,"Serviço indisponível","","Tentar novamente");
  const token = req.cookies.get(cookieName)?.value;
  if (!token) return redirect("/login");
  try {
    const response = await backend("GET","/auth/me",token);
    if (response.status === 401) return redirect("/login");
    if (!response.ok) return retry();
    const user = identity(await response.json());
    if (typeof user.mustChangePassword !== "boolean" ||
        !["OWNER","MANAGER","ADMIN","WAITER","KITCHEN","CASHIER"].includes(user.role)) return retry();
    if (user.mustChangePassword) return redirect("/alterar-senha");
    const target = destination(user);
    if (!permitted(user,req.nextUrl.pathname.split("/")[1])) return notice(403,"Acesso negado",target,"Voltar ao início");
    return NextResponse.next();
  } catch {
    return retry();
  }
}

~~~~~~

## comanda-digital-frontend/src/access.ts

~~~~~~ts
import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import { backend, cookieName, destination, permitted, identity } from "./session";

export async function access(page: "login" | "change" | "home" | "admin" | "gestao" | "salao" | "cozinha" | "caixa") {
  const token = (await cookies()).get(cookieName)?.value;
  const response = token ? await backend("GET", "/auth/me", token).catch(() => null) : null;
  if (!token || response?.status === 401) {
    if (page !== "login") redirect("/login");
    return null;
  }
  if (!response?.ok) return null;
  const user = await response.json().then(identity).catch(() => null);
  if (!user) return null;
  if (page === "change") return user;
  const target = destination(user);
  if (!permitted(user,page)) redirect(target);
  return user;
}

~~~~~~

## comanda-digital-frontend/src/contracts.ts

~~~~~~ts
export type Tenant = {
  id: string; name: string; displayName: string; slug: string; timezone: string;
  active: boolean; version: number; createdAt: string; updatedAt: string;
};
export type Page = { items: Tenant[]; page: number; size: number; totalElements: number };
export type Summary = { totalTenants: number; activeTenants: number; inactiveTenants: number };

export function tenant({ id, name, displayName, slug, timezone, active, version, createdAt, updatedAt }: Tenant) {
  return { id, name, displayName, slug, timezone, active, version, createdAt, updatedAt };
}

export function summary({ totalTenants, activeTenants, inactiveTenants }: Summary) {
  if (![totalTenants, activeTenants, inactiveTenants].every(Number.isSafeInteger)) throw new Error();
  return { totalTenants, activeTenants, inactiveTenants };
}

export function list({ items, page, size, totalElements }: Page) {
  return { items: items.map(tenant), page, size, totalElements };
}

export const uuid = "[0-9a-fA-F]{8}(?:-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}";
const unit = new RegExp("^/admin/tenants/(" + uuid + ")(/status)?$");
const routes = new Map([
  ["/auth/me", ["GET"]], ["/auth/login", ["POST"]], ["/auth/logout", ["POST"]],
  ["/auth/change-password", ["POST"]], ["/admin/summary", ["GET"]], ["/admin/tenants", ["GET","POST"]],
]);

export function allowed(path: string) {
  const match = unit.exec(path);
  return match ? [match[2] ? "PATCH" : "PUT"] : routes.get(path);
}

export function pagination(params: URLSearchParams) {
  const query = new URLSearchParams();
  for (const [key, value] of params) {
    if (query.has(key) || !/^[0-9]{1,8}$/.test(value)) return null;
    const n = Number(value);
    if (key === "page" ? n > 21474836 : key !== "size" || n < 1 || n > 100) return null;
    query.set(key, String(n));
  }
  return query.size ? "?" + query.toString() : "";
}

type Data = Record<string, unknown>;
function shape(data: unknown, keys: string[], other: string[] = []): data is Data {
  return !!data && typeof data === "object" && !Array.isArray(data)
    && Object.keys(data).length === keys.length + other.length
    && keys.every(key => typeof (data as Data)[key] === "string")
    && other.every(key => Object.hasOwn(data, key));
}

export function payload(path: string, method: string, data: unknown) {
  if (path === "/auth/login") return shape(data, ["email","password"]) ? { email:data.email, password:data.password } : null;
  if (path === "/auth/change-password") return shape(data, ["currentPassword","newPassword"])
    ? { currentPassword:data.currentPassword, newPassword:data.newPassword } : null;

  const keys = ["name","displayName","slug","timezone"];
  if (method === "POST") {
    if (!shape(data, keys, ["owner"]) || !shape(data.owner, ["name","email","temporaryPassword"])) return null;
    const { name, displayName, slug, timezone, owner } = data;
    return { name, displayName, slug, timezone,
      owner: { name:owner.name, email:owner.email, temporaryPassword:owner.temporaryPassword } };
  }
  const patch = method === "PATCH";
  if (!shape(data, patch ? [] : keys, patch ? ["active","version"] : ["version"])) return null;
  const { name, displayName, slug, timezone, version, active } = data;
  if (typeof version !== "number" || !Number.isSafeInteger(version) || version < 0) return null;
  if (patch) return typeof active === "boolean" ? { active, version } : null;
  return { name, displayName, slug, timezone, version };
}

~~~~~~

## comanda-digital-frontend/src/store-contracts.ts

~~~~~~ts
import { pagination, uuid } from "./contracts";

export type Resource = "team" | "tables" | "categories" | "products" | "settings";
const pattern = new RegExp("^/store/(team|tables|categories|products)(?:/("+uuid+")(/status)?)?$");
const identifier = new RegExp("^"+uuid+"$");
export function storeRoute(path: string) {
  if (path === "/store/settings") return { resource:"settings" as const, collection:false, methods:["GET","PUT"] };
  const match = pattern.exec(path);
  if (!match) return;
  return { resource:match[1] as Resource, collection:!match[2],
    methods:match[3] ? ["PATCH"] : match[2] ? ["GET","PUT"] : ["GET","POST"] };
}

export function storeQuery(resource: Resource, params: URLSearchParams) {
  const query = new URLSearchParams(params);
  for (const field of ["active","categoryId"]) {
    const values = query.getAll(field);
    if (!values.length) continue;
    if (values.length !== 1 || (field === "active" ? !/^(true|false)$/.test(values[0])
      : resource !== "products" || !identifier.test(values[0]))) return null;
    query.delete(field);
  }
  return pagination(query) === null ? null : params.size ? "?"+params.toString() : "";
}

type Rule = (value: unknown) => boolean;
type Rules = Record<string, Rule>;
const string: Rule = v => typeof v === "string";
const bool: Rule = v => typeof v === "boolean";
const integer: Rule = v => typeof v === "number" && Number.isSafeInteger(v) && v >= 0;
const id: Rule = v => typeof v === "string" && identifier.test(v);
const matches = (regex: RegExp): Rule => v => typeof v === "string" && regex.test(v);
const status = { active:bool, version:integer };
const fields: Record<Resource,Rules> = {
  team:{ name:string, email:string, role:matches(/^(ADMIN|OWNER|MANAGER|WAITER|CASHIER|KITCHEN)$/) },
  tables:{ label:string, capacity:v => integer(v) && Number(v)>0 && Number(v)<=2147483647 },
  categories:{ name:string },
  products:{ name:string, categoryId:id, destination:matches(/^(BAR|KITCHEN)$/),
    price:matches(/^(?!0\.00$)(0|[1-9]\d{0,11})\.\d{2}$/) },
  settings:{ serviceFeePercentage:matches(/^(100\.00|(0|[1-9]\d?)\.\d{2})$/),
    pizzaPricingRule:matches(/^(HIGHEST_PRICE|AVERAGE_PRICE)$/), allowWaiterCloseOrder:bool,
    businessDayStart:matches(/^([01]\d|2[0-3]):[0-5]\d$/) },
};

export function project(data: unknown, rules: Rules) {
  if (!data || typeof data !== "object" || Array.isArray(data)) throw new Error();
  const row = data as Record<string, unknown>;
  return Object.fromEntries(Object.entries(rules).map(([key,test]) => {
    if (!Object.hasOwn(row,key) || !test(row[key])) throw new Error();
    return [key,row[key]];
  }));
}

export function validStoreBody(resource: Resource, method: string, data: unknown) {
  const rules: Rules = method === "PATCH" ? status : { ...fields[resource],
    ...(method === "PUT" ? { version:integer } : resource === "team" ? { temporaryPassword:string } : {}) };
  const projected = project(data,rules);
  return Object.keys(data as object).length === Object.keys(projected).length;
}

export async function validatedBody(request: Request, validate: (data:unknown) => boolean, limit=16384, excess=()=>{}) {
  if (Number(request.headers.get("content-length")) > limit) excess();
  if (Number(request.headers.get("content-length")) > limit || !request.body) return null;
  const reader = request.body.getReader();
  const decoder = new TextDecoder("utf-8",{fatal:true});
  let bytes = 0, raw = "";
  try {
    for (;;) {
      const {value,done} = await reader.read();
      if (done) break;
      bytes += value.byteLength;
      if (bytes > limit) { excess(); await reader.cancel(); return null; }
      raw += decoder.decode(value,{stream:true});
    }
    raw += decoder.decode();
    // Jackson decide duplicatas e forma lexical dos inteiros sem reserialização.
    return validate(JSON.parse(raw)) ? raw : null;
  } catch { return null; }
  finally { reader.releaseLock(); }
}

export function storeResult(resource: Resource, list: boolean, data: unknown) {
  if (resource === "settings") return project(data,{...fields.settings,displayName:string,timezone:string,version:integer});
  const rules: Rules = { id,...status,...fields[resource] };
  if (resource !== "team") Object.assign(rules,{createdAt:string,updatedAt:string});
  if (resource === "products") Object.assign(rules,{categoryName:string,categoryActive:bool,available:bool,type:matches(/^SIMPLE$/)});
  if (!list) return project(data,rules);
  const {items,page,size,totalElements} = project(data,{items:Array.isArray,page:integer,size:integer,totalElements:integer});
  if (!Array.isArray(items) || Number(size)<1 || Number(size)>100 || items.length>Number(size)) throw new Error();
  return {items:items.map(row => project(row,rules)),page,size,totalElements};
}

~~~~~~

## comanda-digital-frontend/src/operation-contracts.ts

~~~~~~ts
import { pagination, uuid } from "./contracts";
import { project } from "./store-contracts";

type Rule = (value:unknown)=>boolean;
type Rules = Record<string,Rule>;
export const canonical = new RegExp("^"+uuid+"$");
const matches = (pattern:RegExp):Rule => v=>typeof v==="string" && pattern.test(v);
const id=matches(canonical);
const integer:Rule=v=>Number.isSafeInteger(v) && Number(v)>=0;
const string:Rule=v=>typeof v==="string";
const text=(max:number):Rule=>v=>typeof v==="string" && v.length>0 && v.trim()===v &&
  [...v].length<=max && !/[\p{Cc}\p{Cs}]/u.test(v);
const nullable=(rule:Rule):Rule=>v=>v===null || rule(v);
const money=matches(/^(0|[1-9]\d{0,17})\.\d{2}$/);
const price=matches(/^(?!0\.00$)(0|[1-9]\d{0,11})\.\d{2}$/);
const method=matches(/^(CASH|PIX|CREDIT_CARD|DEBIT_CARD)$/);
const destination=matches(/^(KITCHEN|BAR)$/);
const productionStatus=matches(/^(PENDING|IN_PROGRESS|READY|DELIVERED)$/);
const serviceType=matches(/^(TABLE|COUNTER)$/);
const state=matches(/^(FREE|OCCUPIED|CLOSING)$/);
const status=matches(/^(OPEN|CLOSING|CLOSED|CANCELLED)$/);
const version=integer;
const exact=(data:unknown,rules:Rules)=>Object.keys(project(data,rules)).length===Object.keys(data as object).length;
const ids:Rule=v=>{
  if(typeof v!=="string") return false;
  const list=v.toLowerCase().split(",");
  return list.length<=50 && list.every(id) && new Set(list).size===list.length;
};
const filters:Record<string,Rules>={
  tables:{state}, categories:{}, products:{categoryId:id,ids}, orders:{serviceType,status:matches(/^(OPEN|CLOSING)$/)},
  kitchen:{destination}, "ready-items":{},
};
const collections=new Map([["/orders","orders"],["/orders/products","products"],["/orders/categories","categories"],
  ["/orders/tables","tables"],["/orders/ready-items","ready-items"],["/kitchen/items","kitchen"]]);
const order=new RegExp("^/orders/"+uuid+"(?:/(closing|reopen|cancel|batches|payments))?$");
export function operation(path:string,verb:string) {
  const collection=collections.get(path);
  if(collection==="orders" && verb==="POST") return {name:"open",methods:["POST"]};
  if(collection) return {name:collection,methods:["GET"]};
  const match=order.exec(path);
  if(match) return match[1]?{name:match[1],methods:["POST"]}:{name:"detail",methods:["GET"]};
  if(new RegExp("^/orders/items/"+uuid+"/deliver$").test(path)) return {name:"deliver",methods:["POST"]};
  if(new RegExp("^/kitchen/items/"+uuid+"/advance$").test(path)) return {name:"advance",methods:["POST"]};
}

export function operationQuery(name:string,params:URLSearchParams) {
  if(!params.size) return "";
  if(!filters[name]) return null;
  const rest=new URLSearchParams(params);
  for(const [key,rule] of Object.entries(filters[name])) {
    if(rest.has(key) && (rest.getAll(key).length!==1 || !rule(rest.get(key)))) return null;
    rest.delete(key);
  }
  return pagination(rest)===null?null:"?"+params.toString();
}

function line(row:unknown) {
  const rules:Rules={productId:id,quantity:v=>integer(v)&&Number(v)>=1&&Number(v)<=999,expectedUnitPrice:price};
  if(Object.hasOwn(row as object,"notes")) rules.notes=text(250);
  return exact(row,rules);
}

export function operationBody(name:string,input:unknown) {
  const data=input as Record<string,unknown>;
  switch(name) {
    case "open":return data.serviceType==="TABLE"?exact(data,{serviceType,tableId:id}):exact(data,{serviceType,customerLabel:text(80)});
    case "batches":return exact(data,{version,items:v=>Array.isArray(v)&&v.length>=1&&v.length<=50&&v.every(line)});
    case "cancel":return exact(data,{version,reason:text(250)});
    case "payments":{
      const rules:Rules={version,method,receivedAmount:money};
      if("overrideReason" in data || "overridePendingProduction" in data)
        Object.assign(rules,{overrideReason:text(250),overridePendingProduction:(v:unknown)=>v===true});
      return exact(data,rules);
    }
    case "advance":return exact(data,{version,productionStatus:matches(/^(IN_PROGRESS|READY)$/)});
    case "deliver":case "closing":case "reopen":return exact(data,{version});
    default:return false;
  }
}

const orderState={orderId:id,number:matches(/^\d{9}$/),version,status};
const identity={orderId:id,number:orderState.number,serviceType,tableLabel:nullable(string),customerLabel:nullable(string)};
const summary={...identity,status,version,openedAt:string,subtotal:money};
const item={batchId:id,itemId:id,productName:string,quantity:integer,notes:nullable(string),sentAt:string,destination,productionStatus,version};
const card={...identity,...item,startedAt:nullable(string),readyAt:nullable(string)};
const changed={itemId:id,version,productionStatus,changedAt:string};
const outputs:Record<string,Rules>={
  orders:summary,tables:{tableId:id,label:string,capacity:integer,state,orderId:nullable(id),number:nullable(orderState.number)},
  products:{id,categoryId:id,name:string,destination,price},categories:{id,name:string},kitchen:card,"ready-items":card,
  open:orderState,closing:orderState,cancel:orderState,reopen:orderState,advance:changed,deliver:changed,
  batches:{...orderState,batchId:id,sentAt:string,subtotal:money,itemIds:v=>Array.isArray(v)&&v.every(id)},
  payments:{...orderState,paymentId:id,paymentStatus:matches(/^CONFIRMED$/),method,receivedAmount:money,
    appliedAmount:money,changeAmount:money,confirmedAt:string},
};
export function operationResult(name:string,data:unknown,http:number) {
  if(http!==(["open","batches","payments"].includes(name)?201:200)) throw new Error();
  if(name!=="detail"&&!filters[name]) return project(data,outputs[name]);
  const result=project(data,{...(name==="detail"?summary:{page:integer,size:integer,totalElements:integer}),items:Array.isArray});
  if(!Array.isArray(result.items)) throw new Error();
  const rules=name==="detail"?{...item,unitPrice:price,totalPrice:money}:outputs[name];
  return {...result,items:result.items.map(row=>project(row,rules))};
}

~~~~~~

## comanda-digital-frontend/src/app/api/[...path]/route.ts

~~~~~~ts
import { NextRequest, NextResponse } from "next/server";
import { storeRoute, storeQuery, validStoreBody, validatedBody, storeResult } from "../../../store-contracts";
import { backend, cookieName, identity } from "../../../session";
import { allowed, list, pagination, payload, summary, tenant } from "../../../contracts";

import { canonical, operation, operationQuery, operationResult, operationBody } from "../../../operation-contracts";

const headers = { "Cache-Control": "private, no-store" };
const problem = (status: number, code: string, message: string, fields?: Record<string, string>) =>
  NextResponse.json({ code, message, fields }, { status, headers });

function cookie(response: NextResponse, value = "", expiresAt = 0) {
  response.cookies.set(cookieName, value, {
    httpOnly: true, secure: process.env.NODE_ENV === "production",
    sameSite: "lax", path: "/", expires: new Date(expiresAt * 1000),
  });
  return response;
}

const messages = new Map([
  ["EVENT_LIMIT_REACHED","Limite de conexões ou tickets atingido."],
  ["PAYLOAD_TOO_LARGE","Envie menos dados."],["IDEMPOTENCY_CONFLICT","Chave já usada em outra ação."],
  ["TABLE_INACTIVE","Mesa inativa."],
  ["PRICE_CHANGED","O preço mudou. Revise o carrinho."],["PRODUCT_UNAVAILABLE","Remova ou substitua o produto indisponível."],
  ["AMOUNT_MISMATCH","Confira o valor integral."],["ORDER_LIMIT_EXCEEDED","Limite da comanda excedido."],
  ["PRODUCTION_PENDING","Aguarde o preparo."],["OVERRIDE_NOT_APPLICABLE","Exceção não aplicável."],
  ["CATEGORY_INACTIVE","Escolha uma categoria ativa."], ["NOT_FOUND","Cadastro não encontrado."],
  ["ACCOUNT_CONFLICT","Não foi possível usar esses dados. Revise o cadastro."],
  ["TABLE_CONFLICT","Essa identificação já está em uso."],
  ["CATEGORY_CONFLICT","Esse nome de categoria já está em uso."],
  ["PRODUCT_CONFLICT","Esse nome de produto já está em uso nesta categoria."],
  ["UNSUPPORTED_MEDIA_TYPE", "Envie os dados em JSON."],
  ["FORBIDDEN","Acesso negado."], ["PASSWORD_CHANGE_REQUIRED","Altere sua senha."],
  ["TENANT_NOT_FOUND","Unidade não encontrada."], ["TENANT_CONFLICT","Não foi possível usar esses dados. Revise o cadastro."],
  ["INVALID_TRANSITION","A unidade já está nessa situação."],
  ["STALE_VERSION","A unidade foi alterada. Recarregue os dados para continuar."],
  ["VALIDATION_ERROR","Confira os dados informados."], ["INVALID_CREDENTIALS","E-mail ou senha inválidos."],
]);

async function failure(response: Response, store: boolean, operational: boolean, tableConflict?: string) {
  if (response.status === 500) return problem(500, "INTERNAL_ERROR", "Erro interno. Tente novamente.");
  if (response.status >= 500) throw new Error();
  const { code, fields } = await response.json();
  const message = operational && code === "STALE_VERSION" ? "Outra pessoa fez uma alteração. Revise os dados antes de continuar."
    : operational && code === "INVALID_TRANSITION" ? "A situação atual não permite esta ação."
    : code === "TABLE_IN_USE" ? tableConflict
    : store && code === "STALE_VERSION" ? "Outra pessoa alterou este cadastro. Recarregue os dados para continuar."
    : store && code === "INVALID_TRANSITION" ? "Cadastro já está nessa situação." : messages.get(code);
  if (!message) throw new Error();
  const safe = fields && Object.fromEntries(Object.keys(fields)
    .filter(key => /^(items|notes|quantity|productId|expectedUnitPrice|tableId|customerLabel|serviceType|reason|method|receivedAmount|overrideReason|overridePendingProduction|productionStatus|ids|id|page|size|version|active|role|temporaryPassword|label|capacity|categoryId|destination|price|serviceFeePercentage|pizzaPricingRule|allowWaiterCloseOrder|businessDayStart|email|password|currentPassword|newPassword|name|displayName|slug|timezone|owner\.(name|email|temporaryPassword))$/.test(key))
    .map(key => [key, key === "currentPassword" ? "Confira a senha atual." : "Confira este campo."]));
  const result = problem(response.status, code, message, safe);
  const retry = response.headers.get("Retry-After");
  if (response.status === 429 && code === "EVENT_LIMIT_REACHED" && retry &&
      /^[1-9]\d*$/.test(retry) && Number.isSafeInteger(Number(retry)))
    result.headers.set("Retry-After", retry);
  return result;
}

async function hasLogoutBody(body: ReadableStream<Uint8Array>) {
  const reader = body.getReader();
  try {
    for (;;) {
      const {done,value} = await reader.read();
      if (done) return false;
      if (value.byteLength) {
        await reader.cancel();
        return true;
      }
    }
  } catch {
    return true;
  } finally {
    reader.releaseLock();
  }
}

function streamEndpoint() {
  const local = (url: URL) => ["localhost", "127.0.0.1", "[::1]"].includes(url.hostname);
  function origin(value?: string) {
    if (!value || !/^https?:\/\/[^\s/@?#\\]+$/.test(value) || value.endsWith(":") || value.includes("*")) throw new Error();
    const url = new URL(value);
    if (local(url) && !/^https?:\/\/(?:localhost|127\.0\.0\.1|\[::1\])(?::\d+)?$/i.test(value)) throw new Error();
    if (url.port === "0" || (url.protocol !== "https:" && !local(url))) throw new Error();
    return url;
  }
  const configured = process.env.PUBLIC_API_URL;
  const api = origin(configured === undefined ? process.env.API_URL : configured);
  if (configured === undefined && (!local(api) || !local(origin(process.env.APP_ORIGIN)))) throw new Error();
  return api.origin + "/events/stream";
}

async function route(req: NextRequest) {
  const path = req.nextUrl.pathname.slice(4);
  const method = req.method;
  const store = storeRoute(path);
  const op = operation(path,method);
  const ticket = path === "/events/tickets";
  const methods = ticket ? ["POST"] : op?.methods ?? store?.methods ?? allowed(path);
  if (!methods) return problem(404, "NOT_FOUND", "Rota desconhecida.");
  if (!methods.includes(method)) return problem(405, "METHOD_NOT_ALLOWED", "Método não permitido.");
  const origin = process.env.APP_ORIGIN;
  if (method !== "GET" && (!origin || req.headers.get("origin") !== origin))
    return problem(403, "INVALID_ORIGIN", "Origem inválida.");

  const login = path === "/auth/login";
  const logout = path === "/auth/logout";
  const token = login ? undefined : req.cookies.get(cookieName)?.value;
  const invalid = () => cookie(problem(401, "INVALID_SESSION", "Sessão inválida. Entre novamente."));
  const unconfirmed = () => cookie(problem(503, "LOGOUT_UNCONFIRMED",
    "Sessão local removida. Não foi possível confirmar a saída nos outros dispositivos."));
  if (!login && !token) return logout ? unconfirmed() : invalid();

  const bad = () => problem(400, "VALIDATION_ERROR", "Dados inválidos.");
  const params = req.nextUrl.searchParams;
  const query = op ? operationQuery(op.name,params) : store?.collection && method === "GET" ? storeQuery(store.resource,params)
    : path === "/admin/tenants" && method === "GET" ? pagination(params) : "";
  if (query === null || ((store || path.startsWith("/admin/")) && !query && params.size)) return bad();
  const key = op && method==="POST" ? req.headers.get("Idempotency-Key") ?? "" : undefined;
  if (key!==undefined && !canonical.test(key)) return bad();
  let body;
  if (ticket && (req.nextUrl.search || req.headers.has("Idempotency-Key"))) return bad();
  if ((ticket || logout) && req.body && await hasLogoutBody(req.body)) return bad();
  if (method !== "GET" && !logout && !ticket) {
    if (!/^application\/json(?:\s*;\s*charset=utf-8)?$/i.test(req.headers.get("content-type") ?? ""))
      return problem(415,"UNSUPPORTED_MEDIA_TYPE","Envie os dados em JSON.");
    let large=false;
    const raw = await validatedBody(req,data => op ? operationBody(op.name,data)
      : store ? validStoreBody(store.resource,method,data) : !!payload(path,method,data),
      op ? 128*1024 : 16384,()=>{large=true;});
    if (large && op) return problem(413,"PAYLOAD_TOO_LARGE","Envie menos dados.");
    if (!raw) return bad();
    body = raw;
  }

  try {
    const streamUrl = ticket ? streamEndpoint() : undefined;
    const response = await backend(method, path + query, token, body, key);
    if (logout && response.status !== 204) return unconfirmed();
    if (response.status === 401 && !login) return invalid();
    if (!response.ok) {
      const tableConflict = op?.name==="open" ? "Esta mesa já possui uma comanda aberta."
        : store?.resource==="tables" && method==="PATCH" ? "Encerre a comanda antes de desativar a mesa." : undefined;
      return await failure(response,!!store,!!op,tableConflict);
    }
    if (logout || path === "/auth/change-password") {
      if (response.status !== 204) throw new Error();
      return cookie(new NextResponse(null, { status: 204, headers }));
    }
    const data = await response.json();
    if (ticket) {
      if (response.status !== 201 || Object.keys(data).length !== 2 || typeof data.ticket !== "string" ||
          !/^[A-Za-z0-9_-]{42}[AEIMQUYcgkosw048]$/.test(data.ticket) || typeof data.expiresAt !== "string" ||
          !/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d{1,9})?Z$/.test(data.expiresAt) ||
          !(Date.parse(data.expiresAt) > Date.now())) throw new Error();
      return NextResponse.json({ ticket: data.ticket, expiresAt: data.expiresAt, streamUrl }, { status:201, headers });
    }
    if (op) return NextResponse.json(operationResult(op.name,data,response.status),{headers,status:response.status});
    if (store) {
      if (response.status !== (method === "POST" ? 201 : 200)) throw new Error();
      return NextResponse.json(storeResult(store.resource,store.collection && method === "GET",data),
        {headers,status:response.status});
    }
    if (path === "/auth/me") return NextResponse.json(identity(data), { headers });
    if (login) {
      if (!data.token || !(data.expiresAt > Date.now() / 1000)) throw new Error();
      return cookie(NextResponse.json(identity(data.identity), { headers }), data.token, data.expiresAt);
    }
    const result = path === "/admin/summary" ? summary(data) : method === "GET" ? list(data) : tenant(data);
    return NextResponse.json(result, { headers, status:response.status });
  } catch {
    return logout ? unconfirmed() : problem(503, "UNAVAILABLE", "Serviço indisponível. Tente novamente.");
  }
}

export { route as GET, route as POST, route as HEAD, route as PUT, route as DELETE, route as PATCH, route as OPTIONS };

~~~~~~

## comanda-digital-frontend/src/app/style.css

~~~~~~css
@import "tailwindcss";

:root {
  --canvas:#f8fafc; --surface:#fff; --border:#e2e8f0; --ink:#0f172a;
  --muted:#64748b; --secondary:#475569;
  --primary:#dc2626; --hover:#b91c1c; --tint:#fef2f2;
  --success:#065f46; --success-bg:#d1fae5;
  --warning:#92400e; --warning-bg:#fef3c7;
  --info:#3730a3; --info-bg:#e0e7ff;
  --shadow:0 2px 5px #0f172a06,0 1px 2px #0f172a05;
}
@layer base {
  body {background:var(--canvas);color:var(--ink);font-size:15px;font-variant-numeric:tabular-nums;overflow-wrap:anywhere}
  h1,h2,h3,.brand {font-weight:800;line-height:1.22;letter-spacing:-.035em}
  h1 {font-size:clamp(1.65rem,3vw,2rem)}
  h2 {font-size:1.25rem}
  h3 {font-size:1.125rem}
  svg {flex:none;width:20px;height:20px}
  button,a {display:inline-flex;gap:8px;align-items:center;justify-content:center;min-height:44px;min-width:44px;cursor:pointer;font-size:14px;font-weight:700;color:var(--hover);border-radius:12px;transition:background-color .15s,border-color .15s}
  button {padding:8px 12px}
  button:hover,a:hover {background:var(--tint)}
  :focus-visible {outline:3px solid #0284c7;outline-offset:-3px}
  :disabled {opacity:.55;cursor:not-allowed}
  label,legend,dd {font-weight:650;font-size:14px}
  label {display:block}
  label input,label select,.field {margin-top:6px}
  input,select {font-size:16px;font-weight:500;width:100%;min-width:0;border-radius:11px;padding:11px 12px;border:1px solid #cbd5e1;background:var(--surface);min-height:46px}
  input::placeholder {color:var(--muted)}
  input[type=checkbox],input[type=radio] {width:20px;height:20px;min-height:0;margin:0;accent-color:var(--primary);flex:none}
  fieldset,form,div {min-width:0}
  [aria-invalid=true] {border-color:var(--primary)}
  dialog {margin:auto;width:min(460px,calc(100% - 28px));max-height:90dvh;background:var(--surface);color:var(--ink);border-radius:20px;padding:24px;box-shadow:0 24px 80px #02061730;overscroll-behavior:contain}
  dialog::backdrop {background:#02061785;backdrop-filter:blur(3px)}
  dialog h2 {margin-block:8px}
  dialog>form,dialog>.actions {margin-top:18px}
  body:has(dialog[open]) {overflow:hidden}
}
.primary,.brand span {background:var(--primary);color:white}
.primary {padding:12px 18px;box-shadow:var(--shadow)}
.primary:hover {background:var(--hover)}
.brand,.brand span,.row,.toolbar,.actions,nav[aria-label="Paginação"],.profile,.unit,.check,.mobile-bar {display:flex;align-items:center;gap:10px}
.brand {font-size:18px;white-space:nowrap}
.brand span {justify-content:center;border-radius:12px;width:38px;height:38px}
.brand svg {width:24px;height:24px}
.row,.toolbar {justify-content:space-between}
.actions {justify-content:flex-end}
.actions,.toolbar {flex-wrap:wrap}
.card,.auth section,.totals>div,.settings,.workspace table {background:var(--surface);border:1px solid var(--border);border-radius:16px;box-shadow:var(--shadow);padding:18px}
.stack,.editor fieldset,.editor form {display:grid;grid-template-columns:minmax(0,1fr);gap:16px}
.subtitle,.editor fieldset p,dt,.empty,.shortcuts p,.profile p {color:var(--secondary)}
.subtitle {margin:7px 0 24px}
.empty {display:grid;justify-items:center;align-content:center;text-align:center;padding:40px 16px;gap:12px}
.empty svg,.receipt svg {width:36px;height:36px}
.error,[role=alert] {font-size:14px;color:var(--hover);background:var(--tint);border-radius:10px;padding:10px}
[role=status],.pending {background:var(--success-bg);color:var(--success);padding:12px;border-radius:12px;margin-bottom:12px}
.toast {width:fit-content;max-width:100%;margin:4px auto;font-weight:700}
.badge {display:inline-flex;align-items:center;gap:6px;border-radius:24px;font-weight:700;font-size:12px;padding:5px 10px;background:#f1f5f9;color:#475569}
.badge:before {content:"";background:currentColor;border-radius:50%;width:6px;height:6px;flex:none}
:is([data-state=ACTIVE],[data-state=FREE],[data-state=READY],[data-state=DELIVERED]) {background:var(--success-bg);color:var(--success)}
:is([data-state=IN_PROGRESS],[data-state=CLOSING]),.pending {background:var(--warning-bg);color:var(--warning)}
:is([data-state=OPEN],[data-state=OCCUPIED]) {background:var(--info-bg);color:var(--info)}
.auth {min-height:100svh;display:grid;justify-items:center;align-content:center;gap:28px;padding:16px}
.auth .brand {font-size:23px}
.auth section {width:min(440px,100%);padding:clamp(22px,6vw,38px);box-shadow:0 16px 48px #0f172a0a;border-radius:22px}
.auth .exit {display:flex;margin:12px auto 0}
.field {position:relative}
.field>svg,.reveal {position:absolute;color:var(--muted);top:50%;transform:translateY(-50%)}
.field>svg {left:14px;pointer-events:none}
.field input {padding-inline:44px}
.reveal {right:2px}
.editor {width:min(560px,calc(100% - 28px))}
.editor legend {margin:10px 0}
.sheet {width:min(560px,100%);max-width:100%;padding:16px}
@media(max-width:639px){
  .sheet {margin:auto 0 0;border-radius:20px 20px 0 0;padding-bottom:max(16px,env(safe-area-inset-bottom))}
}
@media(min-width:640px){
  .sheet {margin:0 0 0 auto;height:100dvh;max-height:none;border-radius:0;padding:24px}
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/history.tsx

~~~~~~tsx
"use client";
import { useEffect } from "react";

export function HistoryGuard() {
  useEffect(() => {
    function restore(event: PageTransitionEvent) {
      if (event.persisted) location.reload();
    }
    window.addEventListener("pageshow",restore);
    return () => window.removeEventListener("pageshow",restore);
  },[]);
  return null;
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/model.ts

~~~~~~ts
import type { Resource } from "../../store-contracts";

export type Row = { version:number; id?:string; active?:boolean; name?:string; label?:string;
  role?:string; email?:string; capacity?:number; categoryId?:string; categoryName?:string; categoryActive?:boolean;
  price?:string; destination?:string; displayName?:string; timezone?:string; serviceFeePercentage?:string;
  allowWaiterCloseOrder?:boolean; businessDayStart?:string; pizzaPricingRule?:string };
export type Page = { items:Row[]; totalElements:number; page:number; size:number };
export type Action = { resource:Resource; row?:Row; status?:boolean };

export const names = { team:"integrante", categories:"categoria", products:"produto", tables:"mesa", settings:"configurações" };
export const roles: Record<string,string> = { OWNER:"Proprietário",MANAGER:"Gerente",WAITER:"Garçom",KITCHEN:"Cozinha",CASHIER:"Caixa" };
export const rules: Record<string,string> = { HIGHEST_PRICE:"Maior preço", AVERAGE_PRICE:"Preço médio" };
export const destinations: Record<string,string> = { KITCHEN:"Cozinha", BAR:"Bar" };

export function decimal(input: string) {
  if (!/^(?:[0-9]+|[0-9]{1,3}(?:\.[0-9]{3})+)(?:,[0-9]{1,2})?$/.test(input)) return null;
  const [whole,fraction=""] = input.split(",");
  return whole.replaceAll(".","").replace(/^0+(?=\d)/,"")+"."+fraction.padEnd(2,"0");
}

export function localized(value?: string) {
  if (!value) return "";
  const [whole,fraction] = value.split(".");
  return whole.replace(/\B(?=(\d{3})+(?!\d))/g,".")+","+fraction;
}

~~~~~~

## comanda-digital-frontend/src/components/ui/index.tsx

~~~~~~tsx
import { CookingPot, Inbox, RefreshCw } from "lucide-react";
import type { ComponentProps, ReactNode } from "react";

export function Brand() {
  return (
    <div className="brand">
      <span>
        <CookingPot size={23} />
      </span>
      Comanda Digital
    </div>
  );
}
export function Button({ className = "", type = "button", ...props }: ComponentProps<"button">) {
  return <button type={type} className={"primary " + className} {...props} />;
}
export function Input(props: ComponentProps<"input">) {
  return <input {...props} />;
}
export function Select(props: ComponentProps<"select">) {
  return <select {...props} />;
}
export function Badge({ state, children }: { state: string; children: ReactNode }) {
  return (
    <span className="badge" data-state={state}>
      {children}
    </span>
  );
}
export function Card({ className = "", ...props }: ComponentProps<"article">) {
  return <article className={"card " + className} {...props} />;
}
export function EmptyState({ children = "Nenhum resultado." }: { children?: ReactNode }) {
  return (
    <div className="empty">
      <Inbox />
      <p>{children}</p>
    </div>
  );
}
export function Toast({ children }: { children: ReactNode }) {
  return (
    <p className="toast" role="status">
      {children}
    </p>
  );
}
export function SyncStatus({ time, failed, refresh, channel = "Conectado" }: { channel?: string; time?: number; failed: boolean; refresh: () => void }) {
  const status = failed
    ? channel + " · Dados desatualizados"
    : time
      ? channel + " · Última atualização " + new Date(time).toLocaleTimeString("pt-BR")
      : channel + " · Carregando…";
  return (
    <div className="sync-group">
      <button
        className="sync"
        title={status}
        onClick={refresh}
        aria-label={(failed ? "Tentar novamente" : "Atualizar") + " · " + status}
      >
        <span data-sync={failed || channel === "Desconectado" ? "failed" : time && channel === "Conectado" ? "ok" : "loading"} />
        <RefreshCw size={17} />
        <small>{channel}<br/>{failed ? "Repetir" : time ? new Date(time).toLocaleTimeString("pt-BR") : "…"}</small>
      </button>
      <span className="sr-only" role="status">{channel}{failed && " · Dados desatualizados"}</span>
    </div>
  );
}

~~~~~~

## comanda-digital-frontend/src/components/ui/modal.tsx

~~~~~~tsx
"use client";
import { useLayoutEffect, useId, useRef, type ReactNode } from "react";
import { X } from "lucide-react";

export function Modal({
  title,
  children,
  dismiss,
  variant = "",
  closeButton = false,
}: {
  title: string;
  children: ReactNode;
  dismiss: () => void;
  variant?: "sheet" | "drawer" | "";
  closeButton?: boolean;
}) {
  const ref = useRef<HTMLDialogElement>(null);
  const id = useId();
  useLayoutEffect(() => {
    const dialog = ref.current!;
    dialog.showModal();
    return () => dialog.close();
  }, []);
  return (
    <dialog
      ref={ref}
      aria-labelledby={id}
      className={variant}
      onCancel={(e) => {
        e.preventDefault();
        dismiss();
      }}
    >
      <div className="row">
        <h2 id={id}>{title}</h2>
        {closeButton && (
          <button type="button" aria-label="Fechar" onClick={dismiss}>
            <X />
          </button>
        )}
      </div>
      {children}
    </dialog>
  );
}

~~~~~~

## comanda-digital-frontend/src/components/shell.tsx

~~~~~~tsx
"use client";

import { useState, type ReactNode } from "react";
import {
  ArrowUpRight,
  BookOpen,
  Building2,
  ChefHat,
  CircleUserRound,
  Grid2X2,
  KeyRound,
  LayoutDashboard,
  Menu,
  Settings,
  Store,
  Users,
  Wallet,
  Utensils,
  type LucideIcon,
} from "lucide-react";
import { Logout } from "../components";
import { roles } from "../app/gestao/model";
import { Brand } from "./ui";
import { Modal } from "./ui/modal";

type Account = { name: string; role: string; tenantName?: string | null };
type Link = [string, string, LucideIcon, string?];
const management: Link[] = [
  ["/gestao", "Visão geral", LayoutDashboard],
  ["/gestao/cardapio", "Cardápio", BookOpen, "Organize categorias, preços e destinos de preparo."],
  ["/gestao/mesas", "Mesas", Grid2X2, "Cadastre mesas e defina a capacidade de cada uma."],
  ["/gestao/equipe", "Equipe", Users, "Gerencie os acessos e perfis da equipe."],
  ["/gestao/configuracoes", "Configurações", Settings, "Consulte as preferências e os horários da unidade."],
];
const operation: Link[] = [
  ["/salao", "Salão", Utensils, "Atenda mesas e balcão e acompanhe as entregas."],
  ["/cozinha", "Cozinha", ChefHat, "Veja a fila e atualize o preparo de cada item."],
  ["/caixa", "Caixa", Wallet, "Confira o consumo e registre pagamentos."],
];
const admin: Link[] = [
  ["/admin", "Visão geral", LayoutDashboard],
  ["/admin/empresas", "Unidades", Building2],
];

export function Shortcuts() {
  function cards(title: string, links: Link[]) {
    return (
      <nav aria-label={title}>
        <h2>{title}</h2>
        <div className="shortcuts">
          {links.map(([href, name, Icon, description]) => (
            <a key={href} href={href} className="card">
              <div className="row">
                <span>
                  <Icon />
                </span>
                <ArrowUpRight />
              </div>
              <strong>{name}</strong>
              <p>{description}</p>
            </a>
          ))}
        </div>
      </nav>
    );
  }
  return (
    <>
      {cards("Gestão da loja", management.slice(1))}
      {cards("Acessar operação", operation)}
    </>
  );
}

function Profile({ user }: { user: Account }) {
  return (
    <footer>
      <div className="profile">
        <CircleUserRound />
        <div>
          <strong>{user.name}</strong>
          <p>{roles[user.role] ?? "Administrador global"}</p>
        </div>
      </div>
      <a href="/alterar-senha">
        <KeyRound />
        Alterar senha
      </a>
      <Logout />
    </footer>
  );
}

export function AccountMenu({ user }: { user: Account }) {
  const [open, setOpen] = useState(false);
  return (
    <>
      <button aria-label="Minha conta" onClick={() => setOpen(true)}>
        <CircleUserRound />
      </button>
      {open && (
        <Modal title="Minha conta" dismiss={() => setOpen(false)} closeButton>
          {["OWNER", "MANAGER"].includes(user.role) && <a href="/gestao">← Voltar à gestão</a>}
          <Profile user={user} />
        </Modal>
      )}
    </>
  );
}

export function Shell({ user, path, children }: { user: Account; path: string; children: ReactNode }) {
  const [open, setOpen] = useState(false);
  const global = user.role === "ADMIN";
  const unit = user.tenantName ?? "Administração";
  const group = (title: string, links: Link[]) => (
    <nav aria-label={title}>
      <h3>{title}</h3>
      {links.map(([href, label, Icon]) => (
        <a key={href} href={href} aria-current={path === href ? "page" : undefined}>
          <Icon />
          {label}
        </a>
      ))}
    </nav>
  );
  const content = (
    <div className="sidebar">
      <div className="unit">
        <Store />
        {unit}
      </div>
      {global ? (
        group("Administração", admin)
      ) : (
        <>
          {user.role !== "CASHIER" && group("Gestão", management)}
          {group("Operação", user.role === "CASHIER" ? operation.slice(2) : operation)}
        </>
      )}
      <Profile user={user} />
    </div>
  );
  return (
    <div className="shell">
      <aside>
        <Brand />
        {content}
      </aside>
      <div className="mobile-bar">
        <button aria-label="Abrir menu" onClick={() => setOpen(true)}>
          <Menu />
        </button>
        <strong>{unit}</strong>
      </div>
      {open && (
        <Modal title="Comanda Digital" variant="drawer" closeButton dismiss={() => setOpen(false)}>
          {content}
        </Modal>
      )}
      <div className="workspace">{children}</div>
    </div>
  );
}

~~~~~~

## comanda-digital-frontend/tests/bff.test.ts

~~~~~~ts
import { NextRequest } from "next/server";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { GET, POST } from "../src/app/api/[...path]/route";

const origin = "http://localhost:3100";
const fetchApi = vi.fn();
const identity = { id: "1", name: "Ana", email: "a@example.test", tenantId: null, tenantName: null, role: "ADMIN", mustChangePassword: true };

function request(path: string, method = "POST", source = origin, cookie = "", payload?: object) {
  const route = method === "GET" ? GET : POST;
  return route(new NextRequest(origin + "/api/" + path, {
    method, headers: { ...(source ? { origin: source } : {}), cookie, Authorization: "Bearer browser", "Content-Type":"application/json" },
    body: method === "GET" ? undefined : JSON.stringify(payload ?? (path === "auth/logout" ? undefined
      : { email: identity.email, password: "test-only" })),
  }));
}

beforeEach(() => {
  vi.stubEnv("API_URL", "http://api");
  vi.stubEnv("APP_ORIGIN", origin);
  vi.stubGlobal("fetch", fetchApi.mockReset());
});
afterEach(() => { vi.unstubAllGlobals(); vi.unstubAllEnvs(); });

it("nega origem, rota, método e ausência de cookie antes da API", async () => {
  for (const path of ["auth/login","auth/change-password","auth/logout"]) {
    for (const source of ["", origin + ".example", "null"]) {
      expect((await request(path, "POST", source)).status).toBe(403);
    }
  }
  expect((await request("health", "GET")).status).toBe(404);
  expect((await request("auth/me", "POST")).status).toBe(405);
  expect((await request("auth/me", "GET")).status).toBe(401);
  expect(fetchApi).not.toHaveBeenCalled();
});

it("filtra os dois sentidos e protege o cookie em produção", async () => {
  vi.stubEnv("NODE_ENV", "production");
  const expiresAt = Math.floor(Date.now()/1000) + 300;
  fetchApi.mockResolvedValue(Response.json({ identity: { ...identity, hash: "private" }, token: "private", expiresAt }));
  const res = await request("auth/login");
  expect(await res.json()).toEqual(identity);
  expect(res.headers.get("cache-control")).toContain("no-store");
  expect(res.cookies.get("cd_session")).toMatchObject({ httpOnly: true, secure: true, path: "/", sameSite: "lax",
    expires: new Date(expiresAt*1000) });
  const options = fetchApi.mock.calls[0][1];
  expect(options.headers.Authorization).toBeUndefined();
  expect(JSON.parse(options.body)).not.toHaveProperty("tenantId");
});

it("usa apenas o bearer do cookie e limpa na falha da saída", async () => {
  fetchApi.mockRejectedValue(new Error("private"));
  const res = await request("auth/logout", "POST", origin, "cd_session=server");
  expect(fetchApi.mock.calls[0][1].headers.Authorization).toBe("Bearer server");
  expect(res.cookies.get("cd_session")?.value).toBe("");
  expect(res.status).toBe(503);
  expect(await res.text()).not.toContain("private");
});

it("descarta cookie vencido e não encaminha query", async () => {
  fetchApi.mockResolvedValue(new Response(null, { status:401 }));
  const res = await request("auth/me?tenantId=other", "GET", "", "cd_session=old");
  expect(fetchApi.mock.calls[0][0]).toBe("http://api/auth/me");
  expect(res.status).toBe(401);
  expect(res.cookies.get("cd_session")?.value).toBe("");
});

it.each([204, 401])("troca de senha filtra a entrada e expira o cookie em %i", async status => {
  fetchApi.mockResolvedValue(new Response(null, { status }));
  const passwords = { currentPassword: "current", newPassword: "replacement" };
  const res = await request("auth/change-password", "POST", origin, "cd_session=server",
    passwords);
  const [url, options] = fetchApi.mock.calls[0];
  expect(url).toBe("http://api/auth/change-password");
  expect(options.headers.Authorization).toBe("Bearer server");
  expect(JSON.parse(options.body)).toEqual(passwords);
  expect(res.status).toBe(status);
  expect(res.cookies.get("cd_session")).toMatchObject({ value: "", expires: new Date(0) });
  if (status === 401) expect((await res.json()).code).toBe("INVALID_SESSION");
  else expect(await res.text()).toBe("");
});

it("saída confirmada expira o cookie e não envia payload", async () => {
  fetchApi.mockResolvedValue(new Response(null, { status: 204 }));
  const res = await request("auth/logout", "POST", origin, "cd_session=server");
  expect(res.status).toBe(204);
  expect(res.cookies.get("cd_session")).toMatchObject({ value: "", expires: new Date(0) });
  expect(fetchApi.mock.calls[0][1].body).toBeUndefined();
});

it.each(["http://api/", "http://api///"])("normaliza %s e entrega somente a identidade sem cache", async base => {
  vi.stubEnv("API_URL", base);
  fetchApi.mockResolvedValue(Response.json({ ...identity, token: "private", passwordHash: "private" }));
  const res = await request("auth/me", "GET", "", "cd_session=server");
  expect(fetchApi.mock.calls[0][0]).toBe("http://api/auth/me");
  expect(fetchApi.mock.calls[0][1]).toMatchObject({ method: "GET", cache: "no-store" });
  expect(res.status).toBe(200);
  expect(res.headers.get("cache-control")).toContain("no-store");
  expect(await res.json()).toEqual(identity);
});

it("preserva erro interno sem expor detalhes da API", async () => {
  fetchApi.mockResolvedValue(new Response("private", { status: 500 }));
  const res = await request("auth/me", "GET", "", "cd_session=server");
  expect(res.status).toBe(500);
  expect(await res.json()).toEqual({ code: "INTERNAL_ERROR", message: "Erro interno. Tente novamente." });
});

const id = "01234567-1234-1234-1234-123456789abc";
const endpoint = "admin/tenants/" + id;
const session = "cd_session=server";

it("preserva o 415 da API com a mensagem pública de formato inválido", async () => {
  fetchApi.mockResolvedValueOnce(Response.json({ code:"UNSUPPORTED_MEDIA_TYPE", message:"private" }, { status:415 }));
  const response = await request("auth/login");
  expect(response.status).toBe(415);
  expect(await response.json()).toEqual({ code:"UNSUPPORTED_MEDIA_TYPE", message:"Envie os dados em JSON." });
});

it("consulta o resumo por GET e projeta somente os totais", async () => {
  const totals = { totalTenants:3, activeTenants:2, inactiveTenants:1 };
  fetchApi.mockResolvedValueOnce(Response.json({ ...totals, internal:"private" }));
  const response = await request("admin/summary", "GET", "", session);
  expect(response.status).toBe(200);
  expect(await response.json()).toEqual(totals);
  expect(fetchApi).toHaveBeenCalledWith("http://api/admin/summary", expect.objectContaining({ method:"GET" }));
});

it("rejeita parâmetros extras no resumo antes de chamar a API", async () => {
  const response = await request("admin/summary?page=0", "GET", "", session);
  expect(response.status).toBe(400);
  expect((await response.json()).code).toBe("VALIDATION_ERROR");
  expect(fetchApi).not.toHaveBeenCalled();
});

it("rejeita corpo não vazio na saída sem encerrar a sessão", async () => {
  const response = await request("auth/logout", "POST", origin, session, { role:"ADMIN" });
  expect(response.status).toBe(400);
  expect((await response.json()).code).toBe("VALIDATION_ERROR");
  expect(response.cookies.get("cd_session")).toBeUndefined();
  expect(fetchApi).not.toHaveBeenCalled();
});

const details = { name:"Teste",displayName:"Teste",slug:"teste",timezone:"America/Manaus" };
const owner = { name:"Ana", email:"a@example.test", temporaryPassword:"sentinel-password" };
const unit = { ...details,id,active:true,version:0,createdAt:"now",updatedAt:"now" };
const mutations = [
  ["POST","admin/tenants",{...details,owner}],
  ["PUT",endpoint,{...details,version:0}],
  ["PATCH",endpoint+"/status",{active:false,version:0}],
] as const;

it("reconstrói cada comando, exige origem exata e projeta campos públicos", async () => {
  for (const [method,path,body] of mutations) {
    for (const source of ["", origin+".evil"])
      expect((await request(path,method,source,session,body)).status).toBe(403);
    expect((await request(path,method,origin,session,{...body,role:"ADMIN"})).status).toBe(400);
    expect((await request(path,"DELETE",origin,session)).status).toBe(405);
    expect(fetchApi).not.toHaveBeenCalled();
    fetchApi.mockResolvedValueOnce(Response.json({...unit,owner,token:"private"},{status:method==="POST"?201:200}));
    const response = await request(path,method,origin,session,body);
    expect(await response.json()).toEqual(unit);
    expect(response.headers.get("cache-control")).toBe("private, no-store");
    const [url,options] = fetchApi.mock.calls[0];
    expect(url).toEqual("http://api/"+path);
    expect(options).toMatchObject({method,redirect:"error",cache:"no-store"});
    expect(options.headers).toEqual({Authorization:"Bearer server","Content-Type":"application/json"});
    expect(JSON.stringify(JSON.parse(options.body)) === JSON.stringify(body)).toBe(true);
    fetchApi.mockReset();
  }
});

it("recusa segmentos ambíguos, coerções e paginação inválida sem chamar a API", async () => {
  for (const key of ["1-2-3-4-5",id+"%2f",id+"%2E",id+"x",id+"/other"])
    expect((await request("admin/tenants/"+key,"PUT",origin,session)).status).toBe(404);
  for (const query of ["size=1&size=1","tenantId=x","page=21474837","size=101","size=0","page=1.5"])
    expect((await request("admin/tenants?"+query,"GET",origin,session)).status).toBe(400);
  for (const data of [{active:"false",version:0},{active:false,version:"0"},{active:0,version:0},{version:1}])
    expect((await request(endpoint+"/status","PATCH",origin,session,data)).status).toBe(400);
  for (const data of [{...details,owner:{...owner,role:"ADMIN"}},{...details,name:1,owner}])
    expect((await request("admin/tenants","POST",origin,session,data)).status).toBe(400);
  expect((await request("auth/login","POST",origin,"",{email:"a",password:"b",role:"x"})).status).toBe(400);
  expect(fetchApi).not.toHaveBeenCalled();
});

it("pagina, preserva sessão em conflitos e não ecoa detalhes nem os registra", async () => {
  const log = vi.spyOn(console,"error");
  try {
    fetchApi.mockResolvedValueOnce(Response.json({items:[{...unit,owner}],page:1,size:1,totalElements:2,token:"private"}));
    const result = await request("admin/tenants?page=1&size=1","GET",origin,session);
    expect(await result.json()).toEqual({items:[unit],page:1,size:1,totalElements:2});
    expect(fetchApi.mock.calls[0][0]).toBe("http://api/admin/tenants?page=1&size=1");
    for (const [status,code] of [[403,"FORBIDDEN"],[409,"TENANT_CONFLICT"],[503,"UNAVAILABLE"]] as const) {
      fetchApi.mockResolvedValueOnce(Response.json({code,message:owner.temporaryPassword},{status}));
      const response = await request("admin/tenants","POST",origin,session,{...details,owner});
      expect(response.status).toBe(status);
      expect(response.headers.get("cache-control")).toContain("no-store");
      expect(response.cookies.get("cd_session")).toBeUndefined();
      expect((await response.text()).includes(owner.temporaryPassword)).toBe(false);
    }
    expect(log).not.toHaveBeenCalled();
  } finally { log.mockRestore(); }
});

it("valida a origem pública em execução antes de emitir e preserva cookie e Retry-After", async()=>{
  vi.stubEnv("NODE_ENV","production");
  vi.stubEnv("API_URL","http://127.0.0.1:8180");
  vi.stubEnv("PUBLIC_API_URL",undefined);
  const issue=(source=origin,body?:string,query="")=>POST(new NextRequest(origin+"/api/events/tickets"+query,{
    method:"POST",body,headers:{...(source?{origin:source}:{}),cookie:"cd_session=session"},
  }));
  for(const source of ["","null",origin+", "+origin]){
    const res=await issue(source);
    expect(res.status).toBe(403);
    expect((await res.json()).code).toBe("INVALID_ORIGIN");
  }
  expect((await issue(origin,"{}")).status).toBe(400);
  expect((await issue(origin,undefined,"?extra")).status).toBe(400);
  const external="https://web.example.test";
  vi.stubEnv("APP_ORIGIN",external);
  for(const url of [undefined,"","http://api.example.test","https://u@api","https://api/path","https://api?x","https://api#x"]){
    vi.stubEnv("PUBLIC_API_URL",url);
    expect((await issue(external)).status).toBe(503);
  }
  expect(fetchApi).not.toHaveBeenCalled();
  vi.stubEnv("APP_ORIGIN",origin);
  for(const url of [undefined,"http://[::1]:8100","https://api.example.test"]){
    vi.stubEnv("PUBLIC_API_URL",url);
    const data={ticket:"A".repeat(43),expiresAt:new Date(Date.now()+30000).toISOString()};
    fetchApi.mockResolvedValueOnce(Response.json(data,{status:201}));
    const response=await issue();
    expect(response.status).toBe(201);
    expect(await response.json()).toEqual({...data,streamUrl:(url??"http://127.0.0.1:8180")+"/events/stream"});
    expect(response.headers.get("cache-control")).toContain("no-store");
  }
  for(const value of ["5","0","-3","bad"]){
    fetchApi.mockResolvedValueOnce(Response.json({code:"EVENT_LIMIT_REACHED"},{status:429,headers:{"Retry-After":value}}));
    const res=await issue();
    expect(res.status).toBe(429);
    expect(res.headers.get("Retry-After")).toBe(value==="5"?"5":null);
    expect(res.headers.has("set-cookie")).toBe(false);
  }
});

~~~~~~

## comanda-digital-frontend/tests/events.test.tsx

~~~~~~tsx
// @vitest-environment jsdom
import {act,cleanup,fireEvent,render,screen} from "@testing-library/react";
import {beforeEach,afterEach,it,expect,vi} from "vitest";
import {Workstation} from "../src/operations/workstation";
import type {Identity} from "../src/session";

const id=crypto.randomUUID();
const user:Identity={id,name:"Ana",email:"a@example.test",role:"CASHIER",tenantId:id,tenantName:"Loja",mustChangePassword:false};
const item={itemId:id,destination:"BAR",productionStatus:"READY",version:1,sentAt:new Date().toISOString(),unitPrice:"6.00",totalPrice:"6.00"};
const summary={orderId:id,serviceType:"TABLE",tableLabel:"01",status:"OPEN",version:1,number:"123456789",subtotal:"6.00"};
const paths:string[]=[];
let reject=0;
let version=1;
let block:Promise<void>|undefined;
const sources:Source[]=[];
class Source extends EventTarget {
  onopen?:()=>void;
  onerror?:()=>void;
  close=vi.fn();
  constructor(readonly url:string) {super();sources.push(this);}
  open(){this.onopen?.();this.dispatchEvent(new MessageEvent("heartbeat",{data:"{}"}));}
  signal(type="ITEM_READY",eventId=crypto.randomUUID()){
    this.dispatchEvent(new MessageEvent("change",{data:JSON.stringify({
      type,eventId,occurredAt:new Date().toISOString(),orderId:id,itemId:id,destination:"BAR",batchId:id,items:[item],
    })}));
  }
}
const tick=(ms=0)=>act(()=>vi.advanceTimersByTimeAsync(ms));
beforeEach(()=>{
  vi.useFakeTimers();
  vi.spyOn(Math,"random").mockReturnValue(0.5);
  HTMLDialogElement.prototype.showModal=function(){this.open=true;};
  HTMLDialogElement.prototype.close=function(){this.open=false;};
  vi.stubGlobal("EventSource",Source);
  vi.stubGlobal("fetch",async(path:string)=>{
    paths.push(path);
    if(path.endsWith("/tickets")) return reject?new Response(null,{status:reject}):
      Response.json({ticket:crypto.randomUUID(),streamUrl:"https://api.example.test/events/stream"},{status:201});
    if(block) await block;
    if(path.endsWith(id)) return Response.json({...summary,version,items:[item]});
    return Response.json({items:path.startsWith("/api/kitchen")?[item]:path.startsWith("/api/orders?")?[summary]:[],
      page:0,size:100,totalElements:1});
  });
});
afterEach(()=>{
  cleanup();vi.useRealTimers();vi.restoreAllMocks();vi.unstubAllGlobals();
  paths.length=sources.length=reject=0;version=1;block=undefined;
});

it("bloqueia em T=0, agrega 150 ms e descarta a leitura em voo",async()=>{
  render(<Workstation user={user} area="caixa"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  fireEvent.click(screen.getByText(/Mesa 01/));
  await tick();
  fireEvent.click(screen.getByLabelText("Pix"));
  fireEvent.click(screen.getByText("Receber pagamento"));
  const confirm=screen.getByText("Confirmar");
  expect(confirm.matches(":disabled")).toBe(false);
  paths.length=0;
  act(()=>sources[0].signal());
  expect(confirm.matches(":disabled")).toBe(true);
  await tick(100);
  act(()=>sources[0].signal());
  await tick(49);
  expect(paths).toHaveLength(0);
  let release!:()=>void;
  block=new Promise(resolve=>{release=resolve;});
  await tick(1);
  expect(paths).toHaveLength(1);
  act(()=>sources[0].signal());
  version++;
  release();
  await tick();
  expect(paths).toEqual(Array(2).fill("/api/orders/"+id));
  expect(confirm.matches(":disabled")).toBe(true);
});

it("suspende o polling, troca ticket com backoff e pausa em aba oculta",async()=>{
  render(<Workstation user={{...user,role:"WAITER"}} area="salao"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  paths.length=0;
  await tick(15000);
  expect(paths).toEqual([]);
  act(()=>sources[0].signal());
  await tick(150);
  expect(paths).toEqual(["/api/orders/ready-items?size=1"]);
  for(const delay of [1000,2000,4000,8000,16000,30000]){
    const n=sources.length;
    act(()=>sources[n-1].onerror?.());
    expect(sources[n-1].close).toHaveBeenCalledOnce();
    await tick(delay-1);
    expect(sources).toHaveLength(n);
    await tick(1);
    expect(sources).toHaveLength(n+1);
    expect(sources[n].url!==sources[n-1].url).toBe(true);
  }
  const hidden=vi.spyOn(document,"hidden","get").mockReturnValue(true);
  fireEvent(document,new Event("visibilitychange"));
  paths.length=0;
  await tick(45000);
  expect(paths).toEqual([]);
  hidden.mockReturnValue(false);
  fireEvent(document,new Event("visibilitychange"));
  await tick();
  expect(screen.getByRole("status").textContent).toBe("Conectando");
  expect(paths).toContain("/api/events/tickets");
});

it.each([401,403])("interrompe todas as leituras após %i",async(status)=>{
  reject=status;
  render(<Workstation user={user} area="caixa"/>);
  await tick();
  paths.length=0;
  await tick(60000);
  expect(paths).toEqual([]);
  expect(screen.getByRole("alert")).toBeTruthy();
});

it("emite um pulso por lote compatível e expira o destaque sem mover a página",async()=>{
  const start=vi.fn(),close=vi.fn(async()=>{});
  vi.stubGlobal("AudioContext",class {
    state="running";close=close;
    async resume(){}
    createOscillator(){return {frequency:{value:0},connect:vi.fn(),start,stop:vi.fn()};}
    createGain(){return {gain:{setValueAtTime:vi.fn(),exponentialRampToValueAtTime:vi.fn()},connect:vi.fn()};}
  });
  render(<Workstation user={{...user,role:"KITCHEN"}} area="cozinha"/>);
  await tick();
  act(()=>sources[0].open());
  fireEvent.click(screen.getByText("Ativar som"));
  await tick();
  expect(start).not.toHaveBeenCalled();
  fireEvent.click(screen.getByRole("button",{name:"Cozinha"}));
  act(()=>sources[0].signal("ORDER_BATCH_SENT"));
  expect(start).not.toHaveBeenCalled();
  fireEvent.click(screen.getByRole("button",{name:"Bar"}));
  act(()=>{sources[0].signal("ORDER_BATCH_SENT",id);sources[0].signal("ORDER_BATCH_SENT",id);});
  await tick();
  expect(start).toHaveBeenCalledOnce();
  expect(screen.getByText("Novo")).toBeTruthy();
  await tick(10000);
  expect(screen.queryByText("Novo")).toBeNull();
  fireEvent.click(screen.getByText("Som ativo"));
  expect(close).toHaveBeenCalledOnce();
});

it("respeita Retry-After mesmo em online, expira heartbeat e ignora callbacks antigos",async()=>{
  const api=globalThis.fetch;
  let limited=true;
  vi.stubGlobal("fetch",async(path:string,opts?:RequestInit)=>{
    if(limited && path.endsWith("/tickets")){
      limited=false;
      return new Response(null,{status:429,headers:{"Retry-After":"7"}});
    }
    return api(path,opts);
  });
  render(<Workstation user={user} area="caixa"/>);
  await tick(2000);
  fireEvent(window,new Event("online"));
  await tick(4999);
  expect(sources).toHaveLength(0);
  await tick(1);
  expect(sources).toHaveLength(1);
  act(()=>sources[0].onopen?.());
  await tick(10000);
  expect(sources[0].close).toHaveBeenCalledOnce();
  await tick(2000);
  act(()=>sources[1].open());
  await tick();
  paths.length=0;
  act(()=>sources[0].onerror?.());
  await tick(34999);
  expect(paths).toEqual([]);
  await tick(1);
  expect(sources[1].close).toHaveBeenCalledOnce();
  expect(paths).toHaveLength(1);
});

it.each([401,403])("para ao receber %i na leitura mesmo com canal saudável",async(status)=>{
  const api=globalThis.fetch;
  let denied=false;
  vi.stubGlobal("fetch",(path:string,opts?:RequestInit)=> denied ? Promise.resolve(Response.json({}, {status})) : api(path,opts));
  render(<Workstation user={user} area="caixa"/>);
  await tick();
  denied=true;
  act(()=>sources[0].open());
  await tick();
  expect(sources[0].close).toHaveBeenCalledOnce();
  paths.length=0;
  await tick(60000);
  expect(paths).toEqual([]);
  expect(screen.getByRole("alert")).toBeTruthy();
});

it("rejeita páginas inconsistentes e tenta só a leitura com falha",async()=>{
  const api=globalThis.fetch;
  let cycles=0;
  vi.stubGlobal("fetch",(path:string,opts?:RequestInit)=>{
    if(!path.includes("/orders?")) return api(path,opts);
    const page=Number(new URL(path,"https://example.test").searchParams.get("page"));
    if(!page) cycles++;
    const row=page && cycles>2 ? {...summary,orderId:crypto.randomUUID(),tableLabel:"02"} : summary;
    return Promise.resolve(Response.json({page,size:1,totalElements:2,items:[row]}));
  });
  render(<Workstation user={user} area="caixa"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  expect(screen.getByRole("alert")).toBeTruthy();
  expect(screen.queryByText(/Mesa 01/)).toBeNull();
  await tick(2000);
  expect(screen.getByText(/Mesa 02/)).toBeTruthy();
  expect(cycles).toBe(3);
  expect(sources).toHaveLength(1);
});

it("reconcilia na queda e só no ciclo de 5 s durante as falhas em 1 e 3 s",async()=>{
  render(<Workstation user={{...user,role:"KITCHEN"}} area="cozinha"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  const status=screen.getByText("Conectado",{selector:'[role="status"]'});
  expect(status.closest("button")).toBeNull();
  expect(status.parentElement?.querySelectorAll("button")).toHaveLength(1);
  paths.length=0;
  const reads=()=>paths.filter(path=>path.startsWith("/api/kitchen/items"));
  for (const [index,delay] of [0,1000,2000].entries()) {
    await tick(delay);
    act(()=>sources[index].onerror?.());
    await tick();
    expect(reads()).toHaveLength(1);
  }
  await tick(1999);
  expect(reads()).toHaveLength(1);
  await tick(1);
  expect(reads()).toHaveLength(2);
});

it("volta da aba oculta em Conectando até a abertura da nova assinatura",async()=>{
  render(<Workstation user={user} area="caixa"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  const status=screen.getByRole("status");
  expect(status.textContent).toBe("Conectado");
  const hidden=vi.spyOn(document,"hidden","get").mockReturnValue(true);
  fireEvent(document,new Event("visibilitychange"));
  hidden.mockReturnValue(false);
  fireEvent(document,new Event("visibilitychange"));
  await tick();
  expect(status.textContent).toBe("Conectando");
  act(()=>sources[1].open());
  await tick();
  expect(status.textContent).toBe("Conectado");
});

it("libera o áudio e mantém o botão desligado quando resume é recusado",async()=>{
  const close=vi.fn(async()=>{});
  vi.stubGlobal("AudioContext",class {
    close=close;
    async resume(){throw new Error("Som bloqueado");}
  });
  render(<Workstation user={{...user,role:"KITCHEN"}} area="cozinha"/>);
  await tick();
  const button=screen.getByRole("button",{name:"Ativar som"});
  fireEvent.click(button);
  await tick();
  expect(screen.getByText("Som indisponível")).toBeTruthy();
  expect(button.getAttribute("aria-pressed")).toBe("false");
  expect(close).toHaveBeenCalledOnce();
});

it("fecha imediatamente ao receber change com JSON malformado",async()=>{
  render(<Workstation user={user} area="caixa"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  act(()=>{sources[0].dispatchEvent(new MessageEvent("change",{data:"{"}));});
  expect(sources[0].close).toHaveBeenCalledOnce();
  expect(sources).toHaveLength(1);
  await tick(1000);
  expect(sources).toHaveLength(2);
});

~~~~~~

## comanda-digital-frontend/tests/live.test.tsx

~~~~~~tsx
// @vitest-environment jsdom
import { act, cleanup, renderHook, waitFor } from "@testing-library/react";
import { afterEach, expect, it, vi } from "vitest";
import { useView } from "../src/operations/live";

afterEach(()=>{cleanup();vi.useRealTimers();vi.unstubAllGlobals();});

it("descarta leitura obsoleta e mantém os dados durante falha até a atualização manual",async()=>{
  let finish!:(response:Response)=>void;
  const api=vi.fn().mockImplementationOnce(()=>new Promise(resolve=>{finish=resolve;}))
    .mockResolvedValueOnce(Response.json("novo")).mockRejectedValueOnce(new Error()).mockResolvedValueOnce(Response.json("recuperado"));
  vi.stubGlobal("fetch",api);
  const {result,rerender}=renderHook(url=>useView<string>(url,1),{initialProps:"/old"});
  rerender("/new");
  await waitFor(()=>expect(result.current.data).toBe("novo"));
  await act(async()=>finish(Response.json("obsoleto")));
  expect(result.current.data).toBe("novo");
  act(()=>result.current.refresh());
  await waitFor(()=>expect(result.current.fresh).toBe(false));
  expect(result.current.data).toBe("novo");
  act(()=>result.current.refresh());
  await waitFor(()=>expect(result.current.data).toBe("recuperado"));
});

it("consulta a cada cinco segundos e interrompe em 403",async()=>{
  vi.useFakeTimers();
  const api=vi.fn().mockResolvedValueOnce(Response.json("ok")).mockResolvedValueOnce(new Response(null,{status:403}));
  vi.stubGlobal("fetch",api);
  renderHook(()=>useView("/orders",0));
  await act(()=>vi.advanceTimersByTimeAsync(4999));
  expect(api).toHaveBeenCalledTimes(1);
  await act(()=>vi.advanceTimersByTimeAsync(10001));
  expect(api).toHaveBeenCalledTimes(2);
});

it("reúne o catálogo por páginas de 100 sem consulta por categoria",async()=>{
  const api=vi.fn(async(url:string)=>{
    const page=Number(new URL(url,"http://localhost").searchParams.get("page"));
    return Response.json({page,size:100,totalElements:101,items:page?[100]:Array.from({length:100},(_,i)=>i)});
  });
  vi.stubGlobal("fetch",api);
  const {result}=renderHook(()=>useView<{items:number[]}>("/orders/products",0,false,true));
  await waitFor(()=>expect(result.current.data?.items).toHaveLength(101));
  expect(result.current.data?.items[100]).toBe(100);
  expect(api.mock.calls.map(([url])=>url)).toEqual(["/api/orders/products?size=100&page=0","/api/orders/products?size=100&page=1"]);
});

~~~~~~

## comanda-digital-frontend/tests/operations.test.ts

~~~~~~ts
import { afterEach,beforeEach,it,vi,expect } from "vitest";
import { NextRequest } from "next/server";
import { POST } from "../src/app/api/[...path]/route";
import { operationResult } from "../src/operation-contracts";
import { estimate } from "../src/operations/model";
import { proxy } from "../src/proxy";

const api=vi.fn(), origin="http://localhost:3100", id="550e8400-e29b-41d4-a716-446655440000";
const root="/orders/"+id;
const payment={method:"CASH",receivedAmount:"12.00",version:0};
const batch={version:0,items:[{productId:id,quantity:1,expectedUnitPrice:"12.00"}]};
beforeEach(()=>{
  vi.stubEnv("API_URL","http://api");
  vi.stubEnv("APP_ORIGIN",origin);
  vi.stubGlobal("fetch",api.mockReset());
});
afterEach(()=>{vi.unstubAllGlobals();vi.unstubAllEnvs();});
function request(path:string,body?:string,key=id,source=origin,type="application/json",method=body?"POST":"GET") {
  return POST(new NextRequest(origin+"/api"+path,{method,body,headers:{origin:source,cookie:"cd_session=test",
    Authorization:"Bearer forged","X-Tenant-Id":id,"Content-Type":type,...(key?{"Idempotency-Key":key}:{})}}));
}

it("distingue a abertura da desativação de uma mesa ocupada",async()=>{
  api.mockImplementation(async()=>Response.json({code:"TABLE_IN_USE",message:"interno"},{status:409}));
  const open=await request("/orders",JSON.stringify({serviceType:"TABLE",tableId:id}));
  const disable=await request("/store/tables/"+id+"/status",JSON.stringify({active:false,version:0}),id,origin,"application/json","PATCH");
  expect(open.status).toBe(409);
  expect(disable.status).toBe(409);
  expect(await open.json()).toEqual({code:"TABLE_IN_USE",message:"Esta mesa já possui uma comanda aberta."});
  expect(await disable.json()).toEqual({code:"TABLE_IN_USE",message:"Encerre a comanda antes de desativar a mesa."});
});

it("valida chave, mídia, tamanho, origem, rota e filtros antes do upstream",async()=>{
  const body=JSON.stringify(batch), path=root+"/batches";
  for(const key of ["",id+","+id,"1-1-1-1-1",id+"a"]) expect((await request(path,body,key)).status).toBe(400);
  expect((await request(path,body,id,"")).status).toBe(403);
  expect((await request(path,body,id,origin,"text/plain")).status).toBe(415);
  expect((await request(path,body+" ".repeat(131072))).status).toBe(413);
  expect((await request(path)).status).toBe(405);
  expect((await request(path+"%2f",body)).status).toBe(404);
  for(const query of ["ids=","ids="+id+","+id.toUpperCase(),"ids=invalid","page=0&page=1","tenantId="+id,
    "ids="+Array.from({length:51},()=>crypto.randomUUID()).join(",")])
    expect((await request("/orders/products?"+query)).status).toBe(400);
  for(const extra of [{overrideReason:"x"},{overridePendingProduction:true},{overridePendingProduction:false},
    {overrideReason:"x",overridePendingProduction:false},{overrideReason:" ",overridePendingProduction:true},
    {overrideReason:null,overridePendingProduction:true},{tenantId:id},{version:0.1},{receivedAmount:12},{receivedAmount:"12.000"}])
    expect((await request(root+"/payments",JSON.stringify({...payment,...extra}))).status).toBe(400);
  expect(api).not.toHaveBeenCalled();
});

it("preserva texto, inclusive duplicatas decididas pelo Spring, e encaminha somente a chave e os cabeçalhos do servidor",async()=>{
  const body=JSON.stringify(batch).replace('"quantity":1','"quantity":1,"quantity":2').padEnd(131072);
  api.mockResolvedValueOnce(Response.json({code:"VALIDATION_ERROR",message:"private",fields:{secret:"private"}},{status:400}));
  const result=await request(root+"/batches",body);
  expect(result.status).toBe(400);
  expect(result.headers.get("Cache-Control")).toContain("no-store");
  expect(result.headers.has("set-cookie")).toBe(false);
  expect(await result.text()).not.toMatch(/private|secret/);
  expect(api.mock.calls[0][1].body).toBe(body);
  expect(api.mock.calls[0][1].headers).toEqual({"Idempotency-Key":id,Authorization:"Bearer test","Content-Type":"application/json"});
});

it("projeta o cartão sem campos financeiros e soma centavos acima do limite seguro de number",()=>{
  const row={orderId:id,serviceType:"TABLE",tableLabel:"1",customerLabel:null,number:"123456789",batchId:id,itemId:id,
    productName:"Pão",quantity:1,notes:null,sentAt:"2026",startedAt:null,readyAt:null,destination:"BAR",productionStatus:"PENDING",
    version:0,price:"6.00",subtotal:"6.00",payment:"PIX",status:"OPEN"};
  expect(JSON.stringify(operationResult("kitchen",{items:[row],page:0,size:1,totalElements:1},200))).not.toMatch(/price|subtotal|PIX|OPEN/);
  expect(estimate([{productId:id,quantity:999,name:"A",expectedUnitPrice:"999999999999.99"}])).toBe("R$ 998.999.999.999.990,01");
});

it.each(["ADMIN","OWNER","MANAGER","WAITER","KITCHEN","CASHIER"])("proxy verifica %s antes do streaming",async role=>{
  for(const [page,who] of Object.entries({gestao:"",salao:"WAITER",cozinha:"KITCHEN",caixa:"CASHIER"})) {
    api.mockResolvedValueOnce(Response.json({role,mustChangePassword:false}));
    const result=await proxy(new NextRequest(origin+"/"+page+"/sub",{headers:{cookie:"cd_session=test"}}));
    expect(result.status).toBe(["OWNER","MANAGER",who].includes(role)?200:403);
    if(result.status===403){
      expect(result.headers.get("cache-control")).toBe("private, no-store");
      expect(await result.text()).toContain("Acesso negado");
    }
  }
});

~~~~~~

## comanda-digital-frontend/tests/workstation.test.tsx

~~~~~~tsx
// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { Workstation } from "../src/operations/workstation";
import { Cart } from "../src/operations/cart";
import { estimate } from "../src/operations/model";
import type { Identity } from "../src/session";

const id="550e8400-e29b-41d4-a716-446655440000";
const user:Identity={id,name:"Ana",email:"ana@test.local",role:"WAITER",tenantId:id,tenantName:"Loja",mustChangePassword:false};
const draft="cd4:"+id+":"+id+":draft:"+id;
const line={productId:id,expectedUnitPrice:"6.00",name:"Café",quantity:2,notes:"Sem açúcar"};
const page=(items:unknown[])=>Response.json({items,size:20,page:0,totalElements:items.length});

beforeEach(()=>{
  HTMLDialogElement.prototype.showModal=function(){this.open=true;};
  HTMLDialogElement.prototype.close=function(){this.open=false;this.dispatchEvent(new Event("close"));};
  sessionStorage.setItem(draft,JSON.stringify({version:0,lines:[line]}));
});
afterEach(()=>{cleanup();sessionStorage.clear();vi.unstubAllGlobals();});

async function submit() {
  if(!screen.queryByText("Enviar pedido"))fireEvent.click(await screen.findByText(/Ver carrinho/));
  await waitFor(()=>expect((screen.getByText("Enviar pedido") as HTMLButtonElement).disabled).toBe(false),{timeout:4000});
  fireEvent.click(screen.getByText("Enviar pedido"));
  await screen.findByRole("dialog");
  fireEvent.click(screen.getByText("Confirmar"));
}

it("limita a quantidade na aba e ignora valores negativos em rascunhos antigos",async()=>{
  vi.stubGlobal("fetch",async()=>page([{id,price:"6.00",name:"Café",destination:"BAR"}]));
  render(<Cart storage={draft} version={0} epoch={0} act={vi.fn()} disabled={false} changed={vi.fn()}/>);
  fireEvent.click(screen.getByText(/Ver carrinho/));
  const input=screen.getByLabelText("Quantidade");
  fireEvent.change(input,{target:{value:"-1"}});
  await screen.findByText("Total estimado R$ 0,00");
  expect(JSON.parse(sessionStorage.getItem(draft)!).lines[0].quantity).toBe(0);
  expect(estimate([{...line,quantity:-1,expectedUnitPrice:"0.05"}])).toBe("R$ 0,00");
  fireEvent.change(input,{target:{value:"1000"}});
  expect(JSON.parse(sessionStorage.getItem(draft)!).lines[0].quantity).toBe(999);
});

it("foca a confirmação pendente quando a rede falha no envio do lote",async()=>{
  const api=vi.fn(async(url:string,options:RequestInit)=>{
    if(options.method==="POST") throw new TypeError("Sem conexão");
    if(url.endsWith("/orders/"+id)) return Response.json({orderId:id,number:"123456789",tableLabel:"01",
      serviceType:"TABLE",status:"OPEN",subtotal:"0.00",version:0,items:[]});
    if(url.includes("/products?")) return page([{id,price:"6.00",name:"Café",destination:"BAR"}]);
    return page([]);
  });
  vi.stubGlobal("fetch",api);
  render(<Workstation area="salao" user={user}/>);
  await submit();
  await screen.findByText(/Resultado incerto/);
  expect(api).toHaveBeenCalledWith("/api/orders/"+id+"/batches",expect.objectContaining({method:"POST"}));
  const pending=screen.getByText("Aguardando confirmação").parentElement;
  await waitFor(()=>expect(document.activeElement).toBe(pending));
  expect(pending?.contains(screen.getByText("Verificar envio"))).toBe(true);
});

it("preserva o rascunho na disputa, usa nova revisão e nova chave apenas depois de revisar",async()=>{
  let version=0;
  const sent:{key:string;body:string}[]=[];
  const api=vi.fn(async(url:string,options:RequestInit)=>{
    if(options.method==="POST") {
      sent.push({key:new Headers(options.headers).get("Idempotency-Key")!,body:String(options.body)});
      version++;
      return version===1?Response.json({code:"STALE_VERSION",message:"Revise"},{status:409}):Response.json({orderId:id},{status:201});
    }
    if(url.endsWith("/orders/"+id)) return Response.json({orderId:id,number:"123456789",tableLabel:"01",serviceType:"TABLE",
      status:"OPEN",subtotal:"0.00",version,items:[]});
    if(url.includes("/products?")) return page([{id,price:"6.00",name:"Café",destination:"BAR"}]);
    return page([]);
  });
  vi.stubGlobal("fetch",api);
  expect(Object.keys(sessionStorage)).toContain(draft);
  render(<Workstation area="salao" user={user}/>);
  await submit();
  const alert=await screen.findByText("Revise");
  await waitFor(()=>expect(document.activeElement).toBe(alert));
  fireEvent.click(screen.getByText(/Ver carrinho/));
  await screen.findByText(/A comanda mudou. Revise/);
  expect(screen.getByText("Enviar pedido").matches(":disabled")).toBe(true);
  fireEvent.click(screen.getByText("Revisei a comanda"));
  expect(sent).toHaveLength(1);
  expect((screen.getByLabelText("Observação") as HTMLInputElement).value).toBe(line.notes);
  expect(JSON.parse(sessionStorage.getItem(draft)!).lines).toEqual([line]);
  await submit();
  await screen.findByText("Enviado");
  expect(sent[0].key).not.toEqual(sent[1].key);
  expect(JSON.parse(sent[1].body)).toEqual({...JSON.parse(sent[0].body),version:1});
  expect(sessionStorage.getItem(draft)).toBeNull();
  expect(api.mock.calls.some(([url])=>url.includes("ids="+id))).toBe(true);
});

it("revalida 25 produtos em uma consulta e reconfirma o preço do último",async()=>{
  const lines=Array.from({length:25},()=>({...line,productId:crypto.randomUUID()}));
  sessionStorage.setItem(draft,JSON.stringify({version:0,lines}));
  const queries:URLSearchParams[]=[];
  vi.stubGlobal("fetch",async(url:string)=>{
    const query=new URL(url,"http://localhost").searchParams;
    if(!query.has("ids")) return page([]);
    queries.push(query);
    const items=lines.map(({productId},i)=>({id:productId,price:i===24?"7.00":"6.00"}));
    return Response.json({items,page:0,size:50,totalElements:items.length});
  });
  render(<Cart storage={draft} version={0} epoch={0} act={vi.fn()} disabled={false} changed={vi.fn()}/>);
  fireEvent.click(screen.getByText(/Ver carrinho/));
  await screen.findByText("Novo total R$ 302,00");
  expect(queries).toHaveLength(1);
  expect(queries[0].get("size")).toBe("50");
  expect(queries[0].get("ids")?.split(",")).toEqual(lines.map(l=>l.productId));
  expect(screen.queryByText(/Indisponível/)).toBeNull();
  fireEvent.click(screen.getByText("Confirmar novos preços"));
  expect((screen.getByText("Enviar pedido") as HTMLButtonElement).disabled).toBe(false);
  expect(JSON.parse(sessionStorage.getItem(draft)!).lines[24].expectedUnitPrice).toBe("7.00");
});

it("não restaura dados de outro usuário e avisa antes de limpar a aba",async()=>{
  const api=vi.fn(async()=>page([]));
  vi.stubGlobal("fetch",api);
  render(<Workstation area="salao" user={{...user,id:"other"}}/>);
  await screen.findByText("Nenhum resultado.");
  expect(screen.queryByText(/Retomar rascunho/)).toBeNull();
  expect(screen.queryByLabelText("Observação")).toBeNull();
  fireEvent.click(screen.getByLabelText("Minha conta"));
  fireEvent.click(screen.getByText("Sair"));
  await screen.findByText(/pendências locais/);
  expect(api.mock.calls).toHaveLength(2);
  expect(api.mock.calls.map(call=>(call as unknown[])[0])).toEqual(["/api/orders/tables?page=0","/api/orders/ready-items?size=1"]);
});

it("preserva o foco da busca ao atualizar e bloqueia a confirmação que ficou obsoleta",async()=>{
  let version=0;
  const api=vi.fn(async(url:string,options:RequestInit)=>{
    if(options.method==="POST") throw new Error("Envio inesperado");
    if(url.endsWith("/orders/"+id)) return Response.json({orderId:id,number:"123456789",tableLabel:"01",
      serviceType:"TABLE",status:"OPEN",subtotal:"0.00",version,items:[]});
    if(url.includes("ids=")) return page([{id,price:"6.00",name:"Café",destination:"BAR"}]);
    return page([]);
  });
  vi.stubGlobal("fetch",api);
  render(<Workstation area="salao" user={user}/>);
  const search=await screen.findByRole("searchbox");
  search.focus();
  fireEvent.change(search,{target:{value:"café"}});
  fireEvent(document,new Event("visibilitychange"));
  await waitFor(()=>expect(api.mock.calls.filter(([path])=>path.endsWith("/orders/"+id)).length).toBeGreaterThan(1));
  expect(document.activeElement).toBe(search);
  expect((search as HTMLInputElement).value).toBe("café");
  fireEvent.click(screen.getByText(/Ver carrinho/));
  await waitFor(()=>expect(screen.getByText("Enviar pedido").matches(":disabled")).toBe(false));
  fireEvent.click(screen.getByText("Enviar pedido"));
  const confirm=screen.getByText("Confirmar");
  expect(confirm.matches(":disabled")).toBe(false);
  version++;
  fireEvent(document,new Event("visibilitychange"));
  await screen.findByText(/A comanda mudou. Volte/);
  expect(confirm.matches(":disabled")).toBe(true);
  fireEvent.click(confirm);
  expect(api.mock.calls.some(([,options])=>options.method==="POST")).toBe(false);
  expect(JSON.parse(sessionStorage.getItem(draft)!).lines).toEqual([line]);
});

~~~~~~

## comanda-digital-frontend/src/operations/alerts.tsx

~~~~~~tsx
import { useContext, useEffect, useRef, useState } from "react";
import { ChannelContext, type Change } from "./channel";
import { Button } from "../components/ui";

export function useAlerts(kitchen: boolean, filter: string) {
  const channel = useContext(ChannelContext);
  const audio = useRef<AudioContext | null>(null);
  const [enabled, enable] = useState(false);
  const [error, warn] = useState("");
  const [marks, mark] = useState(new Map<string,number>());

  function release() {
    const context = audio.current;
    audio.current = null;
    if (context) {
      context.onstatechange = null;
      void context.close().catch(()=>{});
    }
  }

  async function toggle() {
    warn("");
    if (enabled) {
      release();
      enable(false);
      return;
    }
    try {
      const context = audio.current ??= new AudioContext();
      context.onstatechange = () => {
        if (audio.current !== context) return;
        enable(context.state === "running");
        warn(context.state === "running" ? "" : "Som suspenso");
      };
      await context.resume();
      if (audio.current !== context) return;
      if (context.state !== "running") throw new Error();
      enable(true);
    } catch {
      release();
      enable(false);
      warn("Som indisponível");
    }
  }

  useEffect(()=>{
    if (!kitchen || !channel) return;
    const timers = new Set<number>();
    function arrived(change?: Change) {
      if (change?.type !== "ORDER_BATCH_SENT") return;
      const lines = change.items?.filter(row => !filter || row.destination === filter);
      if (!lines?.length) return;
      const until = Date.now()+10000;
      mark(previous => {
        const next = new Map(previous);
        for (const row of lines) next.set(row.itemId, until);
        return next;
      });
      const timer = window.setTimeout(()=>{
        mark(previous => new Map([...previous].filter(([,expiry])=>expiry>Date.now())));
        timers.delete(timer);
      },10000);
      timers.add(timer);
      const context = audio.current;
      if (context?.state !== "running") return;
      try {
        const oscillator = context.createOscillator();
        const gain = context.createGain();
        oscillator.frequency.value = 760;
        gain.gain.setValueAtTime(0.08,context.currentTime);
        gain.gain.exponentialRampToValueAtTime(0.001,context.currentTime+0.15);
        oscillator.connect(gain);
        gain.connect(context.destination);
        oscillator.start();
        oscillator.stop(context.currentTime+0.16);
      } catch {
        release();
        enable(false);
        warn("Som indisponível");
      }
    }
    channel.listeners.add(arrived);
    return ()=>{
      channel.listeners.delete(arrived);
      timers.forEach(id=>clearTimeout(id));
    };
  },[channel,filter,kitchen]);
  useEffect(()=>{
    window.addEventListener("pagehide",release);
    return ()=>{
      release();
      window.removeEventListener("pagehide",release);
    };
  },[]);
  return {marks, clear:()=>mark(new Map()), control:(
    <>
      <Button aria-pressed={enabled} onClick={toggle}>{enabled ? "Som ativo" : "Ativar som"}</Button>
      <small className="sound-status" role="status">{error || (marks.size ? "Novos itens · "+marks.size : "")}</small>
    </>
  )};
}

~~~~~~

## comanda-digital-frontend/src/operations/cart.tsx

~~~~~~tsx
import { useState } from "react";
import { useView } from "./live";
import { estimate, money, restore, save, type Line, type Page, type Product } from "./model";
import { Minus, Plus, ShoppingBag, Trash2 } from "lucide-react";
import { Modal } from "../components/ui/modal";
import { Menu } from "./menu";
import type { Act } from "./workstation";

type Draft = { lines: Line[]; version: number };

export function Cart({
  storage,
  version,
  epoch,
  act,
  disabled,
  changed,
  showMenu = true,
  blocked = false,
  closed = false,
}: {
  showMenu?: boolean;
  blocked?: boolean;
  closed?: boolean;
  storage: string;
  version: number;
  epoch: number;
  act: Act;
  disabled: boolean;
  changed: (ok: boolean) => void;
}) {
  const [draft, setDraft] = useState<Draft>(() => restore<Draft>(storage) ?? { lines: [], version });
  const [expanded, expand] = useState(false);
  const { lines } = draft;
  const ids = [...new Set(lines.map((line) => line.productId))].join(",");
  const current = useView<Page<Product>>(ids ? "/orders/products?size=50&ids=" + ids : "", epoch, false);
  const products = new Map(current.data?.items.map((p) => [p.id, p]));
  const unavailable = lines.some((line) => !products.has(line.productId));
  const review = lines.map((line) => ({
    ...line,
    expectedUnitPrice: products.get(line.productId)?.price ?? line.expectedUnitPrice,
  }));
  const priceChange = review.some((line, i) => line.expectedUnitPrice !== lines[i].expectedUnitPrice);
  const update = (next: Line[], revision = draft.version) => {
    const value = { version: revision, lines: next };
    setDraft(value);
    changed(save(storage, next.length ? value : undefined));
  };
  const edit = (index: number, patch: Partial<Line>) =>
    update(lines.map((line, i) => (i === index ? { ...line, ...patch } : line)));
  const count = lines.reduce((sum, line) => sum + line.quantity, 0);
  const remove = (i: number) => update(lines.filter((_, j) => i !== j));
  const warning = closed ? "Comanda sem novos lançamentos" : current.error
    ? "Verifique a conexão"
    : current.fresh && unavailable
      ? "Item indisponível"
      : current.fresh && priceChange
        ? "Preço alterado"
        : draft.version !== version
          ? "Revise a comanda"
          : "";
  return (
    <>
      {showMenu && (
        <Menu
          epoch={epoch}
          disabled={disabled}
          lines={lines}
          adjust={(i, quantity) => (quantity < 1 ? remove(i) : edit(i, { quantity }))}
          add={(p, note) => {
            update(
              [...lines, { productId: p.id, name: p.name, expectedUnitPrice: p.price, quantity: 1 }],
              lines.length ? draft.version : version,
            );
            if (note) expand(true);
          }}
        />
      )}
      {!!lines.length && (
        <>
          <button className="primary bag" onClick={() => expand(true)}>
            <ShoppingBag />
            <span>
              Ver carrinho · {count} {count === 1 ? "item" : "itens"}
              {warning && <small>{warning}</small>}
            </span>
            <strong>{estimate(lines)}</strong>
          </button>
          {expanded && (
            <Modal
              title={"Carrinho · " + lines.length + "/50"}
              variant="sheet"
              closeButton
              dismiss={() => expand(false)}
            >
              {current.notice}
              <form
                onSubmit={(event) => {
                  event.preventDefault();
                  if (blocked || draft.version !== version || priceChange || unavailable || !current.fresh) return;
                  const items = lines.map(({ productId, quantity, expectedUnitPrice, notes }) => ({
                    productId,
                    quantity,
                    expectedUnitPrice,
                    ...(notes?.trim() ? { notes: notes.trim() } : {}),
                  }));
                  expand(false);
                  act("batches", { version, items }, "Enviar " + items.length + " linha(s) · " + estimate(lines));
                }}
              >
                <fieldset disabled={disabled} className="stack">
                  {lines.map((line, i) => (
                    <div className="card" key={i}>
                      <strong>
                        {line.name} · {money(line.expectedUnitPrice)}
                      </strong>
                      {current.fresh &&
                        (!products.has(line.productId) ? (
                          <p className="error">Indisponível. Remova ou substitua.</p>
                        ) : (
                          review[i].expectedUnitPrice !== line.expectedUnitPrice && (
                            <p className="error">→ Preço atual {money(review[i].expectedUnitPrice)}</p>
                          )
                        ))}
                      <div className="step">
                        <button
                          type="button"
                          aria-label="Diminuir quantidade"
                          disabled={line.quantity <= 1}
                          onClick={() => edit(i, { quantity: line.quantity - 1 })}
                        >
                          <Minus />
                        </button>
                        <input
                          aria-label="Quantidade"
                          type="number"
                          required
                          min={1}
                          max={999}
                          step={1}
                          value={line.quantity || ""}
                          onChange={(e) =>
                            edit(i, {
                              quantity: Math.max(0, Math.min(999, Math.trunc(Number(e.target.value)) || 0)),
                            })
                          }
                        />
                        <button
                          type="button"
                          aria-label="Aumentar quantidade"
                          disabled={line.quantity >= 999}
                          onClick={() => edit(i, { quantity: line.quantity + 1 })}
                        >
                          <Plus />
                        </button>
                      </div>
                      <label>
                        Observação
                        <input
                          maxLength={250}
                          value={line.notes ?? ""}
                          onChange={(e) => edit(i, { notes: e.target.value })}
                        />
                      </label>
                      <button
                        type="button"
                        onClick={() => {
                          remove(i);
                          if (lines.length === 1) expand(false);
                        }}
                      >
                        <Trash2 />
                        Remover
                      </button>
                    </div>
                  ))}
                  <strong>Total estimado {estimate(lines)}</strong>
                  {current.fresh && !unavailable && priceChange && (
                    <div>
                      <p>Novo total {estimate(review)}</p>
                      <button type="button" onClick={() => update(review, version)}>
                        Confirmar novos preços
                      </button>
                    </div>
                  )}
                  {closed ? <p>Rascunho preservado. Esta comanda não aceita novos lançamentos.</p> :
                    draft.version !== version && <>
                      <p>A comanda mudou. Revise o rascunho antes do envio.</p>
                      <button type="button" disabled={blocked} onClick={()=>update(lines,version)}>Revisei a comanda</button>
                    </>}
                  <button className="primary" disabled={blocked || draft.version !== version || !current.fresh || priceChange || unavailable}>
                    Enviar pedido
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      expand(false);
                      update([]);
                    }}
                  >
                    Descartar rascunho
                  </button>
                </fieldset>
              </form>
            </Modal>
          )}
        </>
      )}
    </>
  );
}

~~~~~~

## comanda-digital-frontend/src/operations/channel.ts

~~~~~~ts
import { flushSync } from "react-dom";
import { createContext } from "react";
import { canonical } from "../operation-contracts";

type Line = { itemId: string; destination: string };
export type Change = Partial<Line> & {
  type: string; eventId: string; occurredAt: string; orderId?: string; items?: Line[];
};
type Listener = (change?: Change) => void;
const orders = ["ORDER_OPENED","BILL_REQUESTED","ORDER_REOPENED","EMPTY_ORDER_CANCELLED","ORDER_CLOSED"];
const tables = ["TABLE_CREATED","TABLE_ACTIVATED","TABLE_DEACTIVATED","TABLE_UPDATED","TABLE_LABEL_CHANGED"];
const items = ["ITEM_STARTED","ITEM_READY","ITEM_DELIVERED"];

function parse(raw: string): Change {
  const data = JSON.parse(raw);
  const line = (l: Line) => canonical.test(l.itemId) && ["BAR","KITCHEN"].includes(l.destination);
  const type = data.type;
  const valid = tables.includes(type) ? canonical.test(data.tableId)
    : type === "QUEUE_LABEL_CHANGED" || (canonical.test(data.orderId) && (
      orders.includes(type) || type === "PAYMENT_CONFIRMED" || (items.includes(type) && line(data)) ||
      (type === "ORDER_BATCH_SENT" && canonical.test(data.batchId) && Array.isArray(data.items) &&
       data.items.length > 0 && data.items.length <= 50 && data.items.every(line))));
  if (!valid || !canonical.test(data.eventId) || !Number.isFinite(Date.parse(data.occurredAt))) throw new Error();
  return data;
}

export function affects(path: string, change: Change) {
  const { type, orderId } = change;
  if (path.startsWith("/kitchen/")) {
    const filter = new URLSearchParams(path.split("?")[1]).get("destination");
    return type === "QUEUE_LABEL_CHANGED" ||
      (type === "ORDER_BATCH_SENT" && change.items?.some(l => !filter || l.destination === filter)) ||
      (["ITEM_STARTED","ITEM_READY"].includes(type) && (!filter || filter === change.destination));
  }
  if (path.startsWith("/orders/ready-items"))
    return ["ITEM_READY","ITEM_DELIVERED"].includes(type) || (type === "TABLE_LABEL_CHANGED" && !path.endsWith("?size=1"));
  if (path.startsWith("/orders/tables")) return tables.includes(type) || orders.includes(type);
  if (type === "TABLE_LABEL_CHANGED") return true;
  if (path.split("?")[0] === "/orders") return orders.includes(type) || ["ORDER_BATCH_SENT","PAYMENT_CONFIRMED"].includes(type);
  return !!orderId && path === "/orders/" + orderId;
}

export const ChannelContext = createContext<Channel | null>(null);

export class Channel {
  listeners = new Set<Listener>();
  pending = new Set<Listener>();
  cancellations = new Set<() => void>();
  connected = false;
  denied = false;
  private seen = new Map<string, number>();
  private heartbeat = false;
  private failures = 0;
  private cancel = () => {};
  private status?: (message: string) => void;

  reconciled(listener: Listener) {
    this.pending.delete(listener);
    if (this.heartbeat && !this.pending.size) this.failures = 0;
  }

  deny(status: number, code?: string) {
    this.denied = true;
    this.cancel();
    this.cancellations.forEach(stop => stop());
    this.status?.(status === 401 ? "Sessão inválida. Entre novamente." :
      code === "PASSWORD_CHANGE_REQUIRED" ? "Altere sua senha." : "Acesso negado.");
  }

  start(update: (message: string) => void) {
    this.status = update;
    let generation = 0;
    let source: EventSource | undefined;
    let controller: AbortController | undefined;
    let timer: number | undefined;
    let retryAt = 0;
    let paused = document.hidden;
    const invalidate = (change?: Change) => this.listeners.forEach(fn => fn(change));
    const cancel = () => {
      generation++;
      clearTimeout(timer);
      this.connected = this.heartbeat = false;
      controller?.abort();
      controller = undefined;
      source?.close();
      source = undefined;
    };
    this.cancel = cancel;
    const fail = (minimum = 0) => {
      const wasConnected = this.connected;
      const firstFailure = this.failures === 0;
      cancel();
      const delay = Math.min(30000, (2 ** Math.min(5,this.failures++)) * 1000 * (0.8 + Math.random()*0.4));
      update(this.failures >= 3 || !navigator.onLine ? "Desconectado" : "Reconectando");
      if (wasConnected || firstFailure) invalidate();
      retryAt = Date.now()+minimum;
      timer = window.setTimeout(connect, Math.min(2147483647,Math.max(delay,minimum)));
    };
    async function issue(bus: Channel) {
      if (paused || bus.denied || source || controller || typeof EventSource === "undefined") return;
      if (Date.now()<retryAt) {
        clearTimeout(timer);
        timer=window.setTimeout(connect,Math.min(2147483647,retryAt-Date.now()));
        return;
      }
      const current = ++generation;
      const watch = (ms: number) => {
        clearTimeout(timer);
        timer = window.setTimeout(() => fail(), ms);
      };
      controller = new AbortController();
      watch(10000);
      try {
        const response = await fetch("/api/events/tickets", {method:"POST", cache:"no-store", signal:controller.signal});
        if (generation !== current) return;
        if (response.status === 401 || response.status === 403) {
          const error = await response.json().catch(()=>null);
          if (generation === current) bus.deny(response.status,error?.code);
          return;
        }
        if (response.status !== 201) return fail(Number(response.headers.get("Retry-After") || 0)*1000);
        retryAt = 0;
        const {ticket,streamUrl} = await response.json();
        if (generation !== current) return;
        const url = new URL(streamUrl);
        url.searchParams.set("ticket",ticket);
        watch(10000);
        source = new EventSource(url.href,{withCredentials:false});
        source.onerror = () => { if (generation === current) fail(); };
        source.onopen = () => {
          if (generation !== current) return;
          bus.connected = true;
          update("Conectado");
          watch(10000);
          invalidate();
        };
        source.addEventListener("heartbeat",e=>{
          if (generation !== current) return;
          if (e.data !== "{}") return fail();
          watch(35000);
          bus.heartbeat = true;
          if (!bus.pending.size) bus.failures = 0;
        });
        source.addEventListener("change",e=>{
          if (generation !== current || document.hidden) return;
          try {
            const change = parse(e.data);
            const now = Date.now();
            for (const [key, at] of bus.seen) if (at <= now-120000) bus.seen.delete(key);
            if (bus.seen.has(change.eventId)) return;
            if (bus.seen.size >= 512) bus.seen.delete(bus.seen.keys().next().value!);
            bus.seen.set(change.eventId, now);
            flushSync(()=>invalidate(change));
          } catch { fail(); }
        });
      } catch { if (generation === current) fail(); }
    }
    const connect = () => void issue(this);
    const hide = () => {
      paused = true;
      cancel();
      this.cancellations.forEach(stop => stop());
    };
    const visibility = () => {
      if (this.denied) return;
      if (document.hidden) hide();
      else {
        paused = false;
        update("Conectando");
        invalidate();
        connect();
      }
    };
    const offline = () => { if (!paused && !this.denied) fail(); };
    document.addEventListener("visibilitychange",visibility);
    window.addEventListener("pagehide",hide);
    window.addEventListener("online",connect);
    window.addEventListener("offline",offline);
    connect();
    return () => {
      hide();
      document.removeEventListener("visibilitychange",visibility);
      window.removeEventListener("pagehide",hide);
      window.removeEventListener("online",connect);
      window.removeEventListener("offline",offline);
    };
  }
}

~~~~~~

## comanda-digital-frontend/src/operations/detail.tsx

~~~~~~tsx
import { useState } from "react";
import { Banknote, CreditCard, QrCode, Wallet } from "lucide-react";
import { Badge, EmptyState } from "../components/ui";
import { Modal } from "../components/ui/modal";
import { Tabs } from "./live";
import { Cart } from "./cart";
import { identify, labels, methods, money, type Detail } from "./model";
import type { Act } from "./workstation";

export function Consumption({
  order,
  checkout,
  manager,
  disabled,
  fresh,
  act,
  storage,
  epoch,
  changed,
}: {
  order: Detail;
  checkout: boolean;
  manager: boolean;
  disabled: boolean;
  fresh: boolean;
  act: Act;
  storage: string;
  epoch: number;
  changed: (ok: boolean) => void;
}) {
  const [tab, setTab] = useState("menu");
  const [cancel, setCancel] = useState(false);
  const [method, setMethod] = useState("");
  const [override, setOverride] = useState(false);
  const [reason, setReason] = useState("");
  const pending =
    order.serviceType === "TABLE" &&
    order.items.some((i) => ["PENDING", "IN_PROGRESS"].includes(i.productionStatus));
  const open = order.status === "OPEN";
  const version = order.version;
  const empty = !order.items.length;
  const active = open || order.status === "CLOSING";
  const menu = !checkout && open && tab === "menu";
  return (
    <>
      <div className="row order-title">
        <h2>{identify(order)}</h2>
        <Badge state={order.status}>{labels[order.status]}</Badge>
      </div>
      <strong>Subtotal {money(order.subtotal)}</strong>
      {!checkout && open && <Tabs value={tab} change={setTab} options={{ menu: "Cardápio", order: "Comanda" }} />}
      {!menu && (
        <div className="scroll">
          {empty ? (
            <EmptyState>Sem consumo</EmptyState>
          ) : (
            order.items.map((item) => (
              <div key={item.itemId} className="entry">
                <strong>
                  {item.quantity} × {item.productName}
                </strong>{" "}
                · {item.destination === "BAR" ? "Bar" : "Cozinha"}{" "}
                <Badge state={item.productionStatus}>{labels[item.productionStatus]}</Badge>
                {item.notes && <p>{item.notes}</p>}
                <p>
                  {money(item.unitPrice)} cada · {money(item.totalPrice)}
                </p>
              </div>
            ))
          )}

          {active && (
            <fieldset disabled={disabled || !fresh} className="stack">
              {!empty && (
                <button
                  onClick={() =>
                    act(open ? "closing" : "reopen", { version }, open ? "Solicitar conta" : "Reabrir comanda")
                  }
                >
                  {open ? "Solicitar conta" : "Reabrir comanda"}
                </button>
              )}
              {!checkout && empty && (
                <>
                  <button onClick={() => setCancel(true)}>Encerrar sem consumo</button>
                  {cancel && (
                    <Modal title={"Encerrar sem consumo · " + identify(order)} dismiss={() => setCancel(false)}>
                      <form
                        onSubmit={(e) => {
                          e.preventDefault();
                          setCancel(false);
                          act(
                            "cancel",
                            { version, reason: reason.trim() },
                            "Encerrar sem consumo · " + reason.trim(),
                          );
                        }}
                      >
                        <label>
                          Motivo do encerramento
                          <input
                            required
                            pattern=".*\S.*"
                            maxLength={250}
                            value={reason}
                            onChange={(e) => setReason(e.target.value)}
                          />
                        </label>
                        <div className="actions">
                          <button type="button" onClick={() => setCancel(false)}>
                            Voltar
                          </button>
                          <button className="primary">Continuar</button>
                        </div>
                      </form>
                    </Modal>
                  )}
                </>
              )}
              {checkout && !empty && (
                <form
                  className="stack"
                  onSubmit={(e) => {
                    e.preventDefault();
                    act(
                      "payments",
                      {
                        version,
                        method,
                        receivedAmount: order.subtotal,
                        ...(pending && override
                          ? { overridePendingProduction: true, overrideReason: reason.trim() }
                          : {}),
                      },
                      "Confirmar recebimento manual de " +
                        money(order.subtotal) +
                        " · " +
                        methods[method] +
                        (pending ? " · " + reason.trim() : ""),
                    );
                  }}
                >
                  <label>
                    Valor exato
                    <input readOnly value={money(order.subtotal)} />
                  </label>
                  <fieldset>
                    <legend>Forma de pagamento</legend>
                    <div className="methods">
                      {Object.entries(methods).map(([key, name], i) => {
                        const Icon = [Banknote, QrCode, CreditCard, Wallet][i];
                        return (
                          <label key={key}>
                            <input
                              type="radio"
                              name="method"
                              required
                              checked={method === key}
                              onChange={() => setMethod(key)}
                            />
                            <Icon />
                            {name}
                          </label>
                        );
                      })}
                    </div>
                  </fieldset>
                  {pending && <p>Há itens com preparo pendente.</p>}
                  {pending && manager && (
                    <>
                      <label className="check">
                        <input
                          type="checkbox"
                          checked={override}
                          onChange={(e) => setOverride(e.target.checked)}
                        />
                        Fechar com preparo pendente
                      </label>
                      {override && (
                        <label>
                          Motivo da exceção
                          <input
                            required
                            pattern=".*\S.*"
                            maxLength={250}
                            value={reason}
                            onChange={(e) => setReason(e.target.value)}
                          />
                        </label>
                      )}
                    </>
                  )}
                  <button className="primary" disabled={pending && (!manager || !override)}>
                    Receber pagamento
                  </button>
                </form>
              )}
            </fieldset>
          )}
        </div>
      )}
      {!checkout && <Cart showMenu={menu} blocked={!open || !fresh} closed={!open}
        {...{ storage, version, epoch, act, disabled, changed }} />}
    </>
  );
}

~~~~~~

## comanda-digital-frontend/src/operations/live.tsx

~~~~~~tsx
import { useContext, useEffect, useRef, useState } from "react";
import type { Page } from "./model";
import { affects, ChannelContext, type Change } from "./channel";

type Snapshot<T> = { url: string; data?: T; time?: number; error?: string; denied?: boolean; epoch: number; pending?: boolean };
type Row = { orderId?: string; itemId?: string; version?: number; items?: Row[] };

function revisions(rows: Row[], known: Map<string,number>) {
  const next = new Map<string,number>();
  for (const row of rows) {
    const id = row.itemId ?? row.orderId;
    if (!id || row.version === undefined) continue;
    if ((known.get(id) ?? -1) > row.version) throw new Error();
    next.set(id,row.version);
  }
  return next;
}

export function useView<T>(url: string, epoch: number, live = true, allPages = false) {
  const channel = useContext(ChannelContext);
  const [view, setView] = useState<Snapshot<T>>();
  const [retry, setRetry] = useState(0);
  const known = useRef(new Map<string,number>());
  useEffect(() => {
    if (!url || channel?.denied) return;
    let active = true, running = false, pending = false, failures = 0;
    let controller = new AbortController();
    let batching = false;
    let timer: number | undefined;
    let poll: number | undefined;
    function stop() {
      clearTimeout(timer);
      clearInterval(poll);
      timer = poll = undefined;
      controller.abort();
      running = pending = false;
    }
    function schedulePoll() {
      if (!live || channel?.connected) {
        clearInterval(poll);
        poll = undefined;
        return;
      }
      if (poll === undefined) poll = window.setInterval(() => {
        if (!running && timer === undefined) void read();
      },5000);
    }
    function invalidate(change?: Change) {
      if (!active || channel?.denied || (change && !affects(url,change))) return;
      if (controller.signal.aborted) controller = new AbortController();
      channel?.pending.add(invalidate);
      setView(prev => prev?.url === url ? {...prev,pending:true} : prev);
      if (!change) schedulePoll();
      if (running) { pending = true; return; }
      if (change && batching) return;
      clearTimeout(timer);
      timer = undefined;
      batching = !!change;
      if (change) timer = window.setTimeout(read,150);
      else void read();
    }
    async function read() {
      batching = false;
      timer = undefined;
      if (!active || running || document.hidden || channel?.denied) return;
      running = true;
      const {signal} = controller;
      try {
        const items: Row[] = [];
        const ids = new Set<string>();
        let total: number | undefined;
        for (let page = 0; active; page++) {
          const path = allPages ? url + (url.includes("?") ? "&" : "?") + "size=100&page=" + page : url;
          const response = await fetch("/api" + path, {
            cache: "no-store",
            signal: AbortSignal.any([signal, AbortSignal.timeout(12000)]),
          });
          if (signal.aborted) return;
          if ([401,403].includes(response.status)) {
            const error = await response.json().catch(()=>null);
            if (signal.aborted) return;
            channel?.deny(response.status,error?.code);
            active = false;
            stop();
            setView({ url, epoch, denied:true, error:"Sessão ou acesso inválido." });
            return;
          }
          if (!response.ok) throw new Error();
          const result = await response.json();
          if (signal.aborted || pending) return;
          if (allPages) {
            const batch = result as Page<Row>;
            if (total !== undefined && total !== batch.totalElements) throw new Error();
            total = batch.totalElements;
            for (const row of batch.items) {
              if (row.orderId && ids.has(row.orderId)) throw new Error();
              if (row.orderId) ids.add(row.orderId);
              items.push(row);
            }
            if (items.length < total && batch.items.length === batch.size) continue;
            if (items.length !== total) throw new Error();
            batch.items = items;
          }
          if (live) known.current = revisions([result,...(result.items ?? [])],known.current);
          failures = 0;
          setView({url, data:result, epoch, time:Date.now()});
          channel?.reconciled(invalidate);
          break;
        }
      } catch {
        if (!signal.aborted && !pending) {
          setView(previous => ({
            ...(previous?.url === url ? previous : {}), url, epoch,
            error:"Sem conexão ou leitura indisponível. Dados desatualizados.",
          }));
          timer = window.setTimeout(read, Math.min(channel?.connected ? 30000 : 5000,1000*2**Math.min(failures++,5)));
        }
      } finally {
        if (!signal.aborted) {
          running = false;
          if (pending) { pending = false; void read(); }
        }
      }
    }
    const visible = () => {
      if (document.hidden) stop();
      else if (!channel || !live) invalidate();
    };
    if (live) channel?.listeners.add(invalidate);
    channel?.cancellations.add(stop);
    document.addEventListener("visibilitychange",visible);
    if (!document.hidden) {
      schedulePoll();
      void read();
    }
    return () => {
      active = false;
      stop();
      channel?.listeners.delete(invalidate);
      channel?.pending.delete(invalidate);
      channel?.cancellations.delete(stop);
      document.removeEventListener("visibilitychange",visible);
    };
  }, [url,epoch,live,retry,allPages,channel]);
  const current = view?.url === url ? view : undefined;
  const refresh = () => setRetry((n) => n + 1);
  const notice = current?.denied ? (
    <p role="alert">
      {current.error} <a href="/login">Entrar novamente</a>
    </p>
  ) : current?.error ? (
    <p role="alert">
      {current.error} <button onClick={refresh}>Tentar novamente</button>
    </p>
  ) : !current?.data && url ? (
    <p>Carregando…</p>
  ) : null;
  return {
    data: current?.data,
    notice,
    refresh,
    error: current?.error,
    fresh: current?.epoch === epoch && !current.error && !current.pending,
    time: current?.time,
  };
}

export function Tabs({
  options,
  value,
  change,
}: {
  options: Record<string, string>;
  value: string;
  change: (next: string) => void;
}) {
  return (
    <div className="tabs">
      {Object.entries(options).map(([id, label]) => (
        <button key={id} aria-pressed={value === id} onClick={() => change(id)}>
          {label}
        </button>
      ))}
    </div>
  );
}

~~~~~~

## comanda-digital-frontend/src/operations/menu.tsx

~~~~~~tsx
import { useEffect, useMemo, useRef, useState } from "react";
import { Minus, Plus, Search } from "lucide-react";
import { EmptyState, Input } from "../components/ui";
import { destinations } from "../app/gestao/model";
import { useView } from "./live";
import { money, type Page, type Product, type Line } from "./model";

type Category = { id: string; name: string };

export function Menu({
  epoch,
  disabled,
  lines,
  add,
  adjust,
}: {
  epoch: number;
  disabled: boolean;
  lines: Line[];
  add: (product: Product, note: boolean) => void;
  adjust: (index: number, quantity: number) => void;
}) {
  const [query, search] = useState("");
  const [active, highlight] = useState("");
  const categories = useView<Page<Category>>("/orders/categories", epoch, false, true);
  const products = useView<Page<Product>>("/orders/products", epoch, false, true);
  const indices = new Map<string, number>();
  lines.forEach((line, index) => {
    if (!indices.has(line.productId)) indices.set(line.productId, index);
  });
  const term = query.trim().toLocaleLowerCase("pt-BR");
  const groups = useMemo(() => {
    const result = new Map<string, Product[]>();
    for (const product of products.data?.items ?? []) {
      if (!product.name.toLocaleLowerCase("pt-BR").includes(term)) continue;
      if (!result.has(product.categoryId)) result.set(product.categoryId, []);
      result.get(product.categoryId)!.push(product);
    }
    return result;
  }, [products.data, term]);
  const visible = categories.data?.items.filter((c) => groups.has(c.id)) ?? [];
  const list = useRef<HTMLDivElement>(null);
  const bar = useRef<HTMLDivElement>(null);
  useEffect(() => {
    const root = list.current!;
    function track() {
      const top = root.getBoundingClientRect().top + 6;
      const sections = root.children;
      let low = 0,
        high = sections.length;
      while (low < high) {
        const mid = Math.floor((low + high) / 2);
        if (sections[mid].getBoundingClientRect().top <= top) low = mid + 1;
        else high = mid;
      }
      let current = sections[Math.max(0, low - 1)];
      if (root.scrollTop > 0 && root.scrollTop + root.clientHeight >= root.scrollHeight - 1)
        current = sections[sections.length - 1];
      highlight(current?.id ?? "");
    }
    track();
    root.addEventListener("scroll", track);
    return () => root.removeEventListener("scroll", track);
  }, [query, categories.data, products.data]);
  useEffect(() => {
    bar.current?.querySelector('[aria-pressed="true"]')?.scrollIntoView?.({ block: "nearest", inline: "nearest" });
  }, [active]);
  return (
    <>
      <div className="field">
        <Search />
        <Input
          type="search"
          aria-label="Buscar no cardápio"
          placeholder="Buscar no cardápio..."
          value={query}
          onChange={(e) => {
            search(e.target.value);
            list.current!.scrollTop = 0;
          }}
        />
      </div>
      <div className="tabs categories" ref={bar}>
        {visible.map((c) => (
          <button
            key={c.id}
            aria-pressed={active === c.id}
            onClick={() =>
              document
                .getElementById(c.id)
                ?.scrollIntoView({
                  behavior: matchMedia("(prefers-reduced-motion: reduce)").matches ? "instant" : "smooth",
                  block: "start",
                })
            }
          >
            {c.name}
          </button>
        ))}
      </div>
      <div className="scroll" ref={list}>
        {categories.notice}
        {products.notice}
        {categories.fresh && products.fresh && !visible.length && <EmptyState />}
        {visible.map((c) => (
          <section key={c.id} id={c.id}>
            <h3>{c.name}</h3>
            {groups.get(c.id)!.map((p) => {
              const i = indices.get(p.id);
              const quantity = i === undefined ? 0 : lines[i].quantity;
              return (
                <div className="product row" key={p.id}>
                  <div>
                    <strong>{p.name}</strong>
                    <p>
                      <small>{destinations[p.destination]}</small> {money(p.price)}
                    </p>
                  </div>
                  <div className="quick">
                    <div className="step">
                      {i !== undefined && (
                        <>
                          <button
                            disabled={disabled}
                            aria-label={"Diminuir " + p.name}
                            onClick={() => adjust(i, quantity - 1)}
                          >
                            <Minus />
                          </button>
                          {quantity}
                        </>
                      )}
                      <button
                        aria-label={"Adicionar " + p.name}
                        disabled={disabled || quantity >= 999 || (i === undefined && lines.length >= 50)}
                        onClick={() => (i === undefined ? add(p, false) : adjust(i, quantity + 1))}
                      >
                        <Plus />
                      </button>
                    </div>
                    {i !== undefined && (
                      <button disabled={disabled || lines.length >= 50} onClick={() => add(p, true)}>
                        + obs
                      </button>
                    )}
                  </div>
                </div>
              );
            })}
          </section>
        ))}
      </div>
    </>
  );
}

~~~~~~

## comanda-digital-frontend/src/operations/model.ts

~~~~~~ts
import { localized } from "../app/gestao/model";

export type Area="salao"|"cozinha"|"caixa";
export type Page<T>={items:T[];page:number;size:number;totalElements:number};
export type Ticket={orderId:string;number:string;tableLabel:string|null;customerLabel:string|null;serviceType:string};
type Item={itemId:string;productName:string;quantity:number;notes:string|null;sentAt:string;
  destination:string;productionStatus:string;version:number};
export type Card=Ticket & Item;
export type Summary=Ticket & {subtotal:string;status:string;version:number};
export type Detail=Summary & {items:(Item & {unitPrice:string;totalPrice:string})[]};
export type Table={tableId:string;label:string;capacity:number;state:string;orderId:string|null;number:string|null};
export type Product={id:string;categoryId:string;name:string;price:string;destination:string};
export type Line={productId:string;name:string;expectedUnitPrice:string;quantity:number;notes?:string};
export type Intent={key:string;path:string;body:string};
export type Receipt={number:string;receivedAmount:string;method:string;confirmedAt:string};
export const methods:Record<string,string>={CASH:"Dinheiro",PIX:"Pix",CREDIT_CARD:"Cartão de crédito",DEBIT_CARD:"Cartão de débito"};
export const labels:Record<string,string>={OPEN:"Aberta",CLOSING:"Fechando",CLOSED:"Paga",CANCELLED:"Encerrada",
  PENDING:"Na fila",IN_PROGRESS:"Em preparo",READY:"Pronto",DELIVERED:"Entregue",FREE:"Livre",OCCUPIED:"Ocupada"};
export const identify=(order:Ticket)=>(order.tableLabel?"Mesa "+order.tableLabel:"Balcão · "+order.customerLabel)+" · Nº "+order.number;
export const money=(value:string)=>"R$ "+localized(value);
export function estimate(lines:Line[]) {
  const cents=lines.reduce((sum,line)=>sum+(line.quantity>0
    ? BigInt(line.expectedUnitPrice.replace(".",""))*BigInt(line.quantity)
    : BigInt(0)),BigInt(0));
  const value=String(cents).padStart(3,"0");
  return money(value.slice(0,-2)+"."+value.slice(-2));
}

export function save(key:string,value?:unknown) {
  try {
    if (value===undefined) sessionStorage.removeItem(key);
    else sessionStorage.setItem(key,JSON.stringify(value));
    return true;
  } catch { return false; }
}

export function restore<T>(key:string):T|undefined {
  try { return JSON.parse(sessionStorage.getItem(key)??"null")??undefined; }
  catch { return undefined; }
}

export function localKeys(prefix:string) {
  try { return Object.keys(sessionStorage).filter(key=>key.startsWith(prefix)); }
  catch { return []; }
}

~~~~~~

## comanda-digital-frontend/src/operations/operations.css

~~~~~~css
.workspace:has(.ops) {padding:0}
.ops,.detail {display:flex;flex-direction:column;height:100dvh;min-height:0}
.top,.floor-nav,.tabs,.step,.tables small,.methods label {display:flex;align-items:center;gap:6px}
.top,.floor-nav {background:var(--surface);padding:6px 12px;border-bottom:1px solid var(--border)}
.top h1 {font-size:20px;margin-right:12px}
.top button {color:var(--ink)}
.sync-group {display:flex;margin-left:auto;flex:none}
.top [role=status] {margin:0;padding:0;background:transparent;color:inherit}
.top>.sound-status {color:var(--secondary);max-width:13ch;line-height:1.25}
.top>.sound-status:empty {display:none}
.cozinha .top>.tabs {order:1}
@media(min-width:1024px){.cozinha .top>.tabs {order:0}}
.sync [data-sync] {width:9px;height:9px;border-radius:50%;background:var(--muted)}
.sync [data-sync=ok] {background:#059669}
.sync [data-sync=failed] {background:#ef4444}
.floor-nav {order:1;border-top:1px solid var(--border);padding-bottom:max(6px,env(safe-area-inset-bottom))}
.floor-nav button {flex:1;flex-direction:column;gap:3px;position:relative;color:var(--secondary);font-size:12px}
.floor-nav b {position:absolute;top:0;left:58%;border-radius:16px;color:white;background:var(--primary);padding:1px 6px}
.floor-nav [aria-pressed=true],.tabs [aria-pressed=true],.methods label:has(:checked) {background:var(--tint);color:var(--hover);border-color:var(--primary)}
.tabs {overflow:auto;scrollbar-width:thin;flex:none}
.tabs button {border:1px solid var(--border);border-radius:24px;background:var(--surface);color:var(--ink);flex:none;padding:8px 14px}
.split {display:grid;grid-template-columns:minmax(0,1fr);grid-template-rows:minmax(0,1fr);min-height:0;flex:1}
.scroll {overflow-y:auto;overscroll-behavior:contain;min-height:0;flex:1}
.listing,.detail {padding:12px}
.listing>*+* {margin-top:12px}
.tables,.tickets,.methods {display:grid;gap:10px;grid-template-columns:repeat(2,minmax(0,1fr))}
.tables button,.listing .summary {width:100%;text-align:left;align-items:start;flex-direction:column;color:var(--ink);padding:14px;gap:10px}
.tables strong {font-size:19px;max-width:100%}
.tables small,.product small {color:var(--secondary);font-weight:600;font-size:12px}
.tables svg {width:16px}
.listing button.card:is(:hover,[aria-pressed=true]) {border-color:var(--primary);background:var(--tint)}
.summary>* {width:100%;flex-wrap:wrap}
.selected .listing,.selected .floor-nav,.caixa .split>.empty,.caixa .split:has(.receipt) .listing {display:none}
.detail {background:var(--surface);gap:8px;height:auto;border-left:1px solid var(--border);padding-bottom:max(12px,env(safe-area-inset-bottom))}
.detail .back {align-self:start;padding:0}
.detail>strong {font-size:18px;letter-spacing:-.03em}
.order-title .badge {flex:none}
.detail>.field {margin-top:0;flex:none}
.detail>.scroll {min-height:100px}
.detail {overflow-y:auto}
.detail .bag {position:sticky;bottom:0}
.ops .check {min-height:44px}
.caixa .entry p {color:var(--secondary)}
.caixa .entry strong {font-size:16px}
.ops .pending {margin:4px 12px}
.ops .pending button {color:var(--warning);background:white}
.cozinha [role=alert] {color:#fecaca}
.cozinha .pending button {color:#78350f}
.ops .summary strong,.tables strong {overflow-wrap:anywhere}
.cozinha .top>.tabs {max-width:100%}
.detail .order-title {max-height:15dvh;overflow:auto;flex:none}
.order-title h2 {font-size:18px}
.detail>.tabs:not(.categories) {background:var(--canvas);padding:3px;border-radius:12px}
.detail>.tabs:not(.categories) button {flex:1;border-radius:10px;border:none}
.categories button {max-width:80%}
.detail section h3 {margin:12px 0}
.product,.entry {padding:12px 0;border-bottom:1px solid var(--border)}
.product p {font-weight:700;margin-top:5px}
.product small {background:var(--canvas);padding:4px 6px;border-radius:6px}
.quick {flex:none;text-align:right}
.step {background:var(--tint);border-radius:14px;width:fit-content;font-weight:700}
.step input {max-width:86px;text-align:center}
.sheet .step {margin:12px 0}
.bag {justify-content:space-between;flex:none}
.bag small {display:block}
.entry {margin-bottom:12px}
.methods label {border:1px solid var(--border);border-radius:14px;padding:12px;flex-wrap:wrap;cursor:pointer}
.receipt {align-self:center;text-align:center;margin:14px}
.receipt>* {margin:12px auto}
.receipt svg {color:var(--success)}
.tickets {grid-template-columns:repeat(auto-fill,minmax(min(100%,330px),1fr));gap:16px}
.tickets .production {display:flex;flex-direction:column;gap:16px;overflow:hidden;padding:20px}
.production .row {background:var(--success-bg);color:var(--success);margin:-20px -20px 0;padding:14px 20px}
.production p {background:var(--warning-bg);color:var(--warning);border-radius:10px;padding:14px;font-weight:750}
.production .primary {margin-top:auto}
.cozinha {--canvas:#09090b;--surface:#18181b;--border:#27272a;--ink:#fff;--secondary:#e4e4e7;--tint:#3f3f46;--hover:white;background:var(--canvas);color:white}
.cozinha .top {flex-wrap:wrap}
.cozinha .tabs [aria-pressed=true],.cozinha .primary {background:white;color:#09090b;border-color:white}
.cozinha .production {font-size:20px}
.cozinha .production.new {border-color:#fde68a;box-shadow:inset 0 0 0 2px #fde68a}
.cozinha .production h3 {font-size:28px}
.cozinha .production p {background:#fde68a;color:#422006}
.cozinha .production button {font-size:19px;min-height:60px}
.PENDING .row {background:#3f3f46;color:white}
.IN_PROGRESS .row {background:#fbbf24;color:#18181b}
.IN_PROGRESS .primary {background:#6ee7b7;color:#022c22}
@media(max-width:767px){
  .top h1:not(.caixa h1) {display:none}
  .cozinha .tabs {order:1;width:100%}
  .salao .listing>.tabs button {font-size:13px;padding-inline:9px}
  .sync {padding-inline:6px}
  .sync small {font-size:11px}
  .salao .detail {padding-top:4px;gap:5px}
  .salao .detail .field {margin-top:0}
  .salao .detail .categories:empty {display:none}
  .ops .toast {font-size:13px;padding:6px 12px}
}
@media(max-width:1023px){.caixa {height:calc(100dvh - 60px)}}
@media(min-width:768px){
  .listing,.detail {padding:20px}
  .tables {grid-template-columns:repeat(3,minmax(0,1fr));gap:16px}
  .caixa .split {grid-template-columns:minmax(0,2fr) minmax(0,3fr)}
  .caixa .split>.listing,.caixa .split:has(.receipt) .listing {display:block}
  .caixa .split>.empty {display:grid}
}
@media(min-width:1024px){
  .floor-nav,.selected .floor-nav {display:flex;order:0;justify-content:center}
  .floor-nav button {flex:0 1 155px;flex-direction:row;font-size:15px}
  .floor-nav b {position:static}
  .tables {grid-template-columns:repeat(4,minmax(0,1fr))}
  .salao.selected .split {grid-template-columns:minmax(0,2fr) minmax(0,3fr)}
  .salao.selected .listing {display:block}
  .salao.selected .tables {grid-template-columns:repeat(auto-fit,minmax(150px,1fr))}
  .detail {padding-inline:28px}
}

~~~~~~

## comanda-digital-frontend/src/operations/workstation.tsx

~~~~~~tsx
"use client";

import { useEffect, useLayoutEffect, useMemo, useRef, useState } from "react";
import type { Identity } from "../session";
import { canonical, operation, operationBody } from "../operation-contracts";
import { ArrowLeft, BellRing, CircleCheck, Grid2X2, Plus, Store, Users } from "lucide-react";
import { AccountMenu, Shell } from "../components/shell";
import { Badge, Button, Card, EmptyState, SyncStatus, Toast } from "../components/ui";
import { Modal } from "../components/ui/modal";
import { HistoryGuard } from "../app/gestao/history";
import { destinations } from "../app/gestao/model";
import { Channel, ChannelContext } from "./channel";
import { useAlerts } from "./alerts";
import { Tabs, useView } from "./live";
import { Consumption } from "./detail";
import {
  identify,
  labels,
  localKeys,
  methods,
  money,
  restore,
  save,
  type Area,
  type Card as TicketCard,
  type Page,
  type Detail,
  type Intent,
  type Receipt,
  type Summary,
  type Table,
} from "./model";

const titles = { salao: "Salão", cozinha: "Cozinha", caixa: "Caixa" };
export type Act = (action: string, body: object, title: string) => void;
type Confirmation = { path: string; body: object; title: string; snapshot?: string };

export function Workstation({ area, user }: { area: Area; user: Identity }) {
  return <Connected key={[area,user.id,user.tenantId,user.role].join(":")} area={area} user={user} />;
}

function Connected({area,user}: {area: Area; user: Identity}) {
  const [channel] = useState(()=>new Channel());
  const [status,setStatus] = useState("Conectando");
  useEffect(()=>channel.start(setStatus),[channel]);
  if (channel.denied) return <p role="alert">{status} <a href={status.startsWith("Altere") ? "/alterar-senha" : "/login"}>Continuar</a></p>;
  return <ChannelContext.Provider value={channel}>
    <Station area={area} user={user} status={status}/>
  </ChannelContext.Provider>;
}

function Station({area,user,status}: {area: Area; user: Identity; status: string}) {
  const manager = user.role === "OWNER" || user.role === "MANAGER";
  const prefix = "cd4:" + user.tenantId + ":" + user.id + ":";
  const drafts = prefix + "draft:";
  const slot = prefix + "intent:" + area + ":";
  const [hydrated, setHydrated] = useState(false);
  const [selected, select] = useState("");
  const [epoch, refresh] = useState(0);
  const [cartGeneration, resetCart] = useState(0);
  const [pending, setPending] = useState<Intent>();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [unsafe, setUnsafe] = useState(false);
  const [saved, setSaved] = useState<string[]>([]);
  const [receipt, setReceipt] = useState<Receipt>();
  const [confirmation, confirm] = useState<Confirmation>();
  const [tab, setTab] = useState("tables");
  const [search, setSearch] = useState("");
  const [counter, setCounter] = useState(false);
  const [page, setPage] = useState(0);
  const errorRef = useRef<HTMLParagraphElement>(null);
  const pendingRef = useRef<HTMLDivElement>(null);
  const lock = useRef(false);
  const [filter, setFilter] = useState("");
  const [customer, setCustomer] = useState("");
  const kitchen = area === "cozinha",
    checkout = area === "caixa",
    ready = tab === "ready";
  const alerts = useAlerts(kitchen,filter);
  const detail = useView<Detail>(selected ? "/orders/" + selected : "", epoch);
  const disabled = !!pending || busy || !hydrated;
  const snapshot = useMemo(() => JSON.stringify(detail.data), [detail.data]);
  useEffect(() => {
    if (!success) return;
    const timer = window.setTimeout(() => setSuccess(""), 5000);
    return () => clearTimeout(timer);
  }, [success]);
  function changed(ok: boolean) {
    if (!ok) setUnsafe(true);
    setSaved(localKeys(drafts));
  }
  useEffect(() => {
    const recover = () => {
      const key = localKeys(slot)[0];
      const pending = key ? restore<Intent>(key) : undefined;
      const keys = localKeys(drafts);
      setSaved(keys);
      setPending(pending);
      if (area === "salao") {
        const target = pending?.path.split("/")[2] ?? keys[0]?.slice(drafts.length);
        if (target && canonical.test(target)) select(target);
      }
      setHydrated(true);
    };
    const timer = setTimeout(recover, 0);
    return () => clearTimeout(timer);
  }, [area, drafts, slot]);
  useEffect(() => {
    function warn(e: BeforeUnloadEvent) {
      if (localKeys(prefix).length || unsafe) {
        e.preventDefault();
        e.returnValue = true;
      }
    }
    window.addEventListener("beforeunload", warn);
    return () => window.removeEventListener("beforeunload", warn);
  }, [prefix, unsafe]);

  useEffect(() => {
    if (busy) return;
    const target = pending ? pendingRef.current : errorRef.current;
    target?.focus({ preventScroll: true });
    target?.scrollIntoView?.({ block: "nearest" });
  }, [busy, error, pending]);

  function choose(id: string) {
    select(id);
    setReceipt(undefined);
    setSuccess("");
    setError("");
  }

  async function execute(intent: Intent) {
    if (lock.current) return;
    const { path, key, body } = intent;
    const op = operation(path, "POST");
    try {
      if (!op?.methods.includes("POST") || !canonical.test(key) || !operationBody(op.name, JSON.parse(body)))
        throw new Error();
    } catch {
      setError("Confira os dados da operação.");
      return;
    }
    const storage = slot + op.name;
    lock.current = true;
    setSuccess("");
    setError("");
    if (!save(storage, intent)) {
      setUnsafe(true);
      if (!window.confirm("Sem armazenamento. Não será possível recuperar o envio após recarregar. Continuar?")) {
        lock.current = false;
        return;
      }
    }
    setPending(intent);
    setBusy(true);
    try {
      const response = await fetch("/api" + path, {
        method: "POST",
        headers: { "Content-Type": "application/json", "Idempotency-Key": key },
        body,
        signal: AbortSignal.timeout(15000),
      });
      if (response.status >= 500) throw new Error();
      const data = await response.json();
      if (response.status === 401) {
        window.location.replace("/login");
        return;
      }
      if (!save(storage)) setUnsafe(true);
      setPending(undefined);
      refresh((n) => n + 1);
      const target = path.split("/")[2];
      if (!response.ok) {
        if (op.name === "batches") select(target);
        setError(data.message);
        return;
      }
      setSuccess(
        op.name === "batches" ? "Enviado" : op.name === "payments" ? "Pagamento confirmado" : "Ação confirmada",
      );
      if (op.name === "batches") {
        changed(save(drafts + target));
        resetCart((n) => n + 1);
      }
      if (op.name === "open") {
        select(data.orderId);
        setCustomer("");
      }
      if (op.name === "payments") {
        setReceipt(data);
        select("");
      }
      if (op.name === "cancel") select("");
    } catch {
      setError("Resultado incerto. Verifique com a mesma chave antes de continuar.");
    } finally {
      lock.current = false;
      setBusy(false);
    }
  }

  function submit(path: string, body: object) {
    if (!disabled) void execute({ path, body: JSON.stringify(body), key: crypto.randomUUID() });
  }

  const act: Act = (action, body, title) => {
    if (detail.data)
      confirm({
        path: "/orders/" + selected + "/" + action,
        body,
        title: title + " · " + identify(detail.data),
        snapshot,
      });
  };
  const tables = area === "salao" && tab === "tables";
  const list = useView<Page<Table>>(
    tables ? "/orders/tables?page=" + page + (filter ? "&state=" + filter : "") : "",
    epoch,
  );
  const orders = useView<Page<Summary>>(
    checkout ? "/orders" : tab === "counter" ? "/orders?serviceType=COUNTER" : "",
    epoch,
    true,
    true,
  );
  const queue = useView<Page<TicketCard>>(
    kitchen
      ? "/kitchen/items?page=" + page + (filter ? "&destination=" + filter : "")
      : checkout
        ? ""
        : ready ? "/orders/ready-items?page=" + page : "/orders/ready-items?size=1",
    epoch,
  );
  const changedSnapshot = !!confirmation?.snapshot && (confirmation.snapshot !== snapshot || !!detail.error ||
    (checkout && (!!orders.error || !orders.data?.items.some(row=>row.orderId===selected))));
  const [rejected, reject] = useState<Confirmation>();
  if (changedSnapshot && rejected !== confirmation) reject(confirmation);
  const stale = changedSnapshot || (!!confirmation && rejected === confirmation);
  const outdated = !!confirmation?.snapshot && (stale || !detail.fresh || (checkout && !orders.fresh));
  const views = [list, orders, queue, detail];
  const times = views.flatMap((view) => (view.time ? [view.time] : []));
  const term = search.trim().toLowerCase();
  const rows = orders.data?.items.filter(
    (row) =>
      (!checkout || !filter || row.serviceType === filter) &&
      (!term || identify(row).toLowerCase().includes(term)),
  );
  const paged = tables ? list.data : queue.data;
  function changeFilter(next: string) {
    alerts.clear();
    setPage(0);
    setFilter(next);
  }
  useEffect(()=>{
    if ((tables || ready || kitchen) && page && paged && !paged.items.length) {
      const timer = setTimeout(()=>setPage(Math.max(0,Math.ceil(paged.totalElements/paged.size)-1)),0);
      return ()=>clearTimeout(timer);
    }
  },[tables,ready,kitchen,page,paged]);
  const listing = useRef<HTMLDivElement>(null);
  const previousFocus = useRef<{node:Element; index:number} | null>(null);
  useLayoutEffect(()=>{
    const panel = listing.current;
    const previous = previousFocus.current;
    if (!panel || !previous || previous.node.isConnected || document.activeElement !== document.body) return;
    const controls = panel.querySelectorAll<HTMLButtonElement>(".card:is(button), .production button");
    const target = controls[Math.min(previous.index,controls.length-1)] ?? panel.closest(".ops")?.querySelector<HTMLButtonElement>(".sync");
    target?.focus({preventScroll:true});
    previousFocus.current = null;
  });
  const content = (
    <div className={"ops " + area + (selected ? " selected" : "")}>
      <HistoryGuard />
      <header className="top">
        <h1>{titles[area]}</h1>
        {!checkout && <strong>{user.tenantName}</strong>}
        {kitchen && (
          <Tabs value={filter} change={changeFilter} options={{ "": "Todos", KITCHEN: "Cozinha", BAR: "Bar" }} />
        )}
        {kitchen && alerts.control}
        <SyncStatus
          channel={status}
          time={times.length ? Math.min(...times) : undefined}
          failed={views.some((v) => !!v.error)}
          refresh={() => refresh((n) => n + 1)}
        />
        {!checkout && <AccountMenu user={user} />}
      </header>
      {unsafe && <p role="alert">Armazenamento indisponível. Não feche esta aba.</p>}
      {error && (
        <p ref={errorRef} tabIndex={-1} role="alert" className="error">
          {error}
        </p>
      )}
      {success && <Toast>{success}</Toast>}
      {pending && (
        <div ref={pendingRef} tabIndex={-1} className="row pending">
          <strong>Aguardando confirmação</strong>
          <button disabled={busy} onClick={() => execute(pending)}>
            {pending.path.endsWith("/payments") ? "Verificar pagamento" : "Verificar envio"}
          </button>
        </div>
      )}
      {area === "salao" && (
        <nav className="floor-nav" aria-label="Atendimento">
          {(
            [
              ["tables", "Mesas", Grid2X2],
              ["counter", "Balcão", Store],
              ["ready", "Prontos", BellRing],
            ] as const
          ).map(([id, name, Icon]) => (
            <button
              key={id}
              aria-pressed={tab === id}
              aria-label={name}
              onClick={() => {
                setTab(id);
                changeFilter("");
                choose("");
              }}
            >
              <Icon />
              {name}
              {id === "ready" && !!queue.data?.totalElements && <b>{queue.data.totalElements}</b>}
            </button>
          ))}
        </nav>
      )}
      <div className="split">
        <div className="listing scroll" ref={listing} onFocus={event=>{
          const controls = event.currentTarget.querySelectorAll(".card:is(button), .production button");
          const index = Array.from(controls).indexOf(event.target);
          previousFocus.current = index < 0 ? null : {node:event.target,index};
        }}>
          {tables && (
            <Tabs
              value={filter}
              change={changeFilter}
              options={{ "": "Todas", FREE: "Livres", OCCUPIED: "Ocupadas", CLOSING: "Fechando" }}
            />
          )}
          {checkout && (
            <>
              <Tabs
                value={filter}
                change={changeFilter}
                options={{ "": "Todas", TABLE: "Mesas", COUNTER: "Balcão" }}
              />
              <input
                type="search"
                aria-label="Buscar comandas"
                placeholder="Mesa, nome ou nº da comanda"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
              />
            </>
          )}
          {tab === "counter" && (
            <Button disabled={disabled} onClick={() => setCounter(true)}>
              <Plus />
              Novo balcão
            </Button>
          )}
          {counter && (
            <Modal title="Novo balcão" dismiss={() => setCounter(false)} closeButton>
              <form
                className="stack"
                onSubmit={(e) => {
                  e.preventDefault();
                  confirm({
                    path: "/orders",
                    body: { serviceType: "COUNTER", customerLabel: customer.trim() },
                    title: "Abrir balcão · " + customer.trim(),
                  });
                }}
              >
                <label>
                  Nome ou senha de retirada
                  <input
                    required
                    pattern=".*\S.*"
                    maxLength={80}
                    value={customer}
                    onChange={(e) => setCustomer(e.target.value)}
                  />
                </label>
                <button disabled={disabled} className="primary">
                  Abrir balcão
                </button>
              </form>
            </Modal>
          )}
          {area === "salao" &&
            saved.map(
              (key, i) =>
                key !== drafts + selected && (
                  <button
                    key={key}
                    onClick={() => {
                      setTab("tables");
                      changeFilter("");
                      choose(key.slice(drafts.length));
                    }}
                  >
                    Retomar rascunho {i + 1}
                  </button>
                ),
            )}
          {list.notice}
          {orders.notice}
          {queue.notice}
          {tables &&
            list.data &&
            (!list.data.items.length ? (
              <EmptyState />
            ) : (
              <div className="tables">
                {list.data.items.map((row) => (
                  <button
                    className="card"
                    key={row.tableId}
                    disabled={disabled && !row.orderId}
                    aria-pressed={selected === row.orderId}
                    onClick={() =>
                      row.orderId
                        ? choose(row.orderId)
                        : confirm({
                            path: "/orders",
                            title: "Abrir mesa " + row.label,
                            body: { serviceType: "TABLE", tableId: row.tableId },
                          })
                    }
                  >
                    <strong>Mesa {row.label}</strong>
                    <Badge state={row.state}>{labels[row.state]}</Badge>
                    <small>
                      {row.number ? (
                        "Nº " + row.number
                      ) : (
                        <>
                          <Users />
                          {row.capacity} lugares
                        </>
                      )}
                    </small>
                  </button>
                ))}
              </div>
            ))}
          {rows &&
            (!rows.length ? (
              <EmptyState />
            ) : (
              rows.map((row) => (
                <button
                  className="card summary"
                  key={row.orderId}
                  aria-pressed={selected === row.orderId}
                  onClick={() => choose(row.orderId)}
                >
                  <strong>{identify(row)}</strong>
                  <span className="row">
                    <Badge state={row.status}>{labels[row.status]}</Badge>
                    {money(row.subtotal)}
                  </span>
                </button>
              ))
            ))}
          {(kitchen || ready) &&
            queue.data &&
            (!queue.data.items.length ? (
              <EmptyState />
            ) : (
              <div className="tickets">
                {queue.data.items.map((row) => {
                  const start = row.productionStatus === "PENDING";
                  return (
                    <Card key={row.itemId} className={"production " + row.productionStatus + (alerts.marks.has(row.itemId) ? " new" : "")}>
                      {alerts.marks.has(row.itemId) && <strong>Novo</strong>}
                      <div className="row">
                        {destinations[row.destination]} ·{" "}
                        {Math.max(0, Math.floor((queue.time! - Date.parse(row.sentAt)) / 60000))} min
                        <strong>{labels[row.productionStatus]}</strong>
                      </div>
                      <strong>{identify(row)}</strong>
                      <h3>
                        {row.quantity} × {row.productName}
                      </h3>
                      {row.notes && <p>{row.notes}</p>}
                      <Button
                        disabled={disabled}
                        onClick={() =>
                          ready
                            ? submit("/orders/items/" + row.itemId + "/deliver", { version: row.version })
                            : submit("/kitchen/items/" + row.itemId + "/advance", {
                                version: row.version,
                                productionStatus: start ? "IN_PROGRESS" : "READY",
                              })
                        }
                      >
                        {ready ? "Marcar como entregue" : start ? "Iniciar preparo" : "Marcar como pronto"}
                      </Button>
                    </Card>
                  );
                })}
              </div>
            ))}
          {(tables || ready || kitchen) && paged && (page > 0 || paged.totalElements > paged.size) && (
            <nav aria-label="Paginação">
              <button disabled={!page} onClick={() => setPage(page - 1)}>
                Anterior
              </button>
              Página {page + 1}
              <button disabled={(page + 1) * paged.size >= paged.totalElements} onClick={() => setPage(page + 1)}>
                Próxima
              </button>
            </nav>
          )}
        </div>
        {selected ? (
          <div className="detail">
            <button className="back" onClick={() => choose("")}>
              <ArrowLeft />
              Voltar
            </button>
            {detail.notice}
            {detail.data && (
              <Consumption
                key={selected + ":" + cartGeneration}
                order={detail.data}
                checkout={checkout}
                manager={manager}
                disabled={disabled}
                fresh={detail.fresh}
                act={act}
                storage={drafts + selected}
                epoch={epoch}
                changed={changed}
              />
            )}
          </div>
        ) : receipt ? (
          <Card className="receipt">
            <CircleCheck />
            <h2>Comprovante · Nº {receipt.number}</h2>
            <strong>
              {methods[receipt.method]} · {money(receipt.receivedAmount)}
            </strong>
            <p>{new Date(receipt.confirmedAt).toLocaleString("pt-BR")}</p>
            <button onClick={() => setReceipt(undefined)}>Voltar</button>
          </Card>
        ) : (
          checkout && <EmptyState>Selecione uma comanda para conferir o consumo.</EmptyState>
        )}
      </div>
      {confirmation && (
        <Modal title={confirmation.title} dismiss={() => confirm(undefined)}>
          {outdated && <p role="alert">{stale ? "A comanda mudou. Volte e confira os dados." : "Conferindo a comanda…"}</p>}
          <div className="actions">
            <button onClick={() => confirm(undefined)}>Voltar</button>
            <Button
              disabled={disabled || outdated}
              onClick={() => {
                confirm(undefined);
                setCounter(false);
                submit(confirmation.path, confirmation.body);
              }}
            >
              Confirmar
            </Button>
          </div>
        </Modal>
      )}
    </div>
  );
  return checkout ? (
    <Shell user={user} path="/caixa">
      {content}
    </Shell>
  ) : (
    content
  );
}

~~~~~~

## comanda-digital-frontend/tests/e2e/ordering.ts

~~~~~~ts
import { test, expect, type Page, type Browser, type APIRequestContext } from "@playwright/test";
import { execFileSync } from "node:child_process";
import { randomUUID } from "node:crypto";

export async function matrix(api:APIRequestContext,origin:string,role:string) {
  const id=randomUUID(), order="/orders/"+id;
  const s="s",k="k",c="c",both="sc";
  const scope:Record<string,string>={manager:"sck",owner:"sck",waiter:s,kitchen:k,cashier:c,admin:""};
  const routes:[string,string,object?][]=[
    ["/orders",both],[order,both],["/orders/products",s],["/orders/categories",s],["/orders/tables",s],
    ["/orders/ready-items",s],["/kitchen/items",k],["/orders",s,{serviceType:"TABLE",tableId:id}],
    [order+"/closing",both,{version:0}],[order+"/reopen",both,{version:0}],[order+"/cancel",s,{version:0,reason:"Teste"}],
    [order+"/batches",s,{version:0,items:[{productId:id,quantity:1,expectedUnitPrice:"1.00"}]}],
    [order+"/payments",c,{version:0,receivedAmount:"1.00",method:"PIX"}],
    ["/orders/items/"+id+"/deliver",s,{version:2}],["/kitchen/items/"+id+"/advance",k,{version:0,productionStatus:"READY"}],
  ];
  for(const [url,group,data] of routes) {
    const res=await api.fetch("/api"+url,{method:data?"POST":"GET",data,headers:{Origin:origin,"Idempotency-Key":randomUUID()}});
    expect(res.status(),role+" "+url).toBe([...group].some(g=>scope[role].includes(g))?data||url===order?404:200:403);
    expect(res.headers()["cache-control"]).toContain("no-store");
  }
}

export async function ordering(browser:Browser,origin:string,password:string,owner:APIRequestContext) {
  const headers={Origin:origin};
  const session=async(role:string,width:number)=>{
    const context=await browser.newContext({baseURL:origin,viewport:{width,height:880}});
    expect((await context.request.post("/api/auth/login",{headers,data:{email:role+"@example.test",password}})).status()).toBe(200);
    const page=await context.newPage();
    if (role==="kitchen") await page.addInitScript(()=>{
      let pulses=0;
      const start=OscillatorNode.prototype.start;
      OscillatorNode.prototype.start=function(when?:number) {
        start.call(this,when);
        pulses++;
      };
      Object.assign(window,{pulses:()=>pulses});
      const Native=EventSource;
      let last="", beforeCut="", blocked=false, interrupt:(()=>void)|undefined;
      window.EventSource=class extends Native {
        constructor(url:string|URL,options?:EventSourceInit) {
          super(url,options);
          interrupt=()=>{this.close();this.dispatchEvent(new Event("error"));};
          last=String(url);
          if(blocked) {
            this.close();
            queueMicrotask(()=>this.dispatchEvent(new Event("error")));
          }
        }
      };
      Object.assign(window,{
        cut:()=>{beforeCut=last;blocked=true;interrupt?.();},
        resumeChannel:()=>{blocked=false;window.dispatchEvent(new Event("online"));},
        replacedChannel:()=>!!beforeCut && !!last && last!==beforeCut,
      });
    });
    await page.goto("/inicio");
    return page;
  };
  for(const label of ["01","02","03","04"]){
    expect((await owner.post("/api/store/tables",{headers,data:{label,capacity:4}})).status()).toBe(201);
  }
  const floor=await session("waiter",360), kitchen=await session("kitchen",820), till=await session("cashier",1280);
  const click=(page:Page,name:string)=>page.getByRole("button",{name,exact:true}).click();
  const confirm=(page:Page)=>page.locator("dialog[open]").filter({hasText:"Confirmar"}).getByRole("button",{name:"Confirmar",exact:true}).click();
  const fits=async(page:Page)=>expect(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth &&
    Array.from(document.querySelectorAll("dialog[open],.scroll")).every(el=>el.scrollWidth<=el.clientWidth))).toBe(true);
  const capture=async(page:Page,name:string)=>{
    await fits(page);
    await page.screenshot({path:test.info().outputPath(name+".png")});
  };
  const first=floor.getByRole("button",{name:/Mesa 01.*Livre/});
  await expect(first).toBeVisible();
  await capture(floor,"mesas");
  expect(await floor.locator(".listing .tabs").evaluate(el=>el.scrollWidth<=el.clientWidth)).toBe(true);
  await first.click();
  await confirm(floor);
  await click(floor,"Comanda");
  const close=floor.getByRole("button",{name:"Encerrar sem consumo"});
  await close.click();
  const reason=floor.getByLabel("Motivo do encerramento");
  await expect(reason).toBeFocused();
  await floor.keyboard.press("Escape");
  await expect(close).toBeFocused();
  await close.click();
  await reason.fill("Cliente mudou de mesa");
  await click(floor,"Continuar");
  await confirm(floor);
  await expect(first).toBeVisible();
  const cart=floor.getByRole("button",{name:/Ver carrinho/});
  await click(floor,"Balcão");
  await click(floor,"Novo balcão");
  await floor.getByLabel("Nome ou senha de retirada").fill("B12");
  await click(floor,"Abrir balcão");
  await expect(floor.getByRole("dialog").getByText("Voltar")).toBeFocused();
  await floor.keyboard.press("Escape");
  await expect(floor.getByRole("button",{name:"Abrir balcão"})).toBeFocused();
  await click(floor,"Abrir balcão");
  await confirm(floor);
  const search=floor.getByRole("searchbox",{name:"Buscar no cardápio"});
  await search.fill("café");
  await expect(floor.getByRole("button",{name:/Suco/})).toHaveCount(0);
  await search.fill("su");
  await floor.getByRole("button",{name:/Suco/}).click();
  await capture(floor,"cardapio");
  await cart.click();
  await floor.keyboard.press("Escape");
  await expect(cart).toBeFocused();
  await cart.click();
  await floor.getByLabel("Observação").fill("Sem gelo");
  await capture(floor,"carrinho");
  await floor.reload();
  await cart.click();
  await expect(floor.getByLabel("Observação")).toHaveValue("Sem gelo");
  await fits(floor);
  const p=(await (await owner.get("/api/store/products")).json()).items[0];
  expect((await owner.put("/api/store/products/"+p.id,{headers,data:{
    version:p.version,categoryId:p.categoryId,name:p.name,destination:p.destination,price:"13.50",
  }})).status()).toBe(200);
  await click(floor,"Enviar pedido");
  await confirm(floor);
  await cart.click();
  await expect(floor.getByText(/Novo total/)).toContainText("13,50");
  await click(floor,"Confirmar novos preços");
  await floor.route("**/batches",async route=>{
    const result=await route.fetch();
    expect(result.status()).toBe(201);
    await route.abort();
  },{times:1});
  await click(floor,"Enviar pedido");
  await confirm(floor);
  await expect(floor.getByText(/Resultado incerto/)).toBeVisible();
  await floor.reload();
  await click(floor,"Verificar envio");
  await expect(floor.getByText("Enviado",{exact:true})).toBeVisible();
  await expect(kitchen.getByText("Sem gelo")).toBeVisible();
  await expect(kitchen.locator("body")).not.toContainText(/R\$|subtotal/i);
  await capture(kitchen,"cozinha");
  await click(till,"Balcão");
  await till.getByRole("searchbox").fill("B12");
  await till.getByRole("button",{name:/B12.*13,50/}).click();
  await till.getByRole("radio",{name:"Pix"}).check();
  for(const width of [360,820,1280]){
    await till.setViewportSize({width,height:800});
    await capture(till,"caixa-"+width);
  }
  await click(till,"Receber pagamento");
  await till.route("**/payments",async route=>{await route.fetch();await route.abort();},{times:1});
  await confirm(till);
  await expect(till.getByText(/Resultado incerto/)).toBeVisible();
  await till.reload();
  await click(till,"Verificar pagamento");
  await expect(till.getByText(/Comprovante/)).toBeVisible();
  await expect(till.getByText(/Pix · R/)).toBeVisible();
  await click(kitchen,"Iniciar preparo");
  await click(kitchen,"Marcar como pronto");
  await click(floor,"Voltar");
  await click(floor,"Prontos");
  await click(floor,"Marcar como entregue");
  await expect(floor.getByText("Nenhum resultado.")).toBeVisible();
  const pages=[floor,kitchen,till];
  let reads=0, kitchenReads=0, attempts=0;
  const readTimes:number[]=[];
  for(const page of pages) {
    await expect(page.locator(".sync")).toHaveText(/Conectado/);
    page.on("request",r=>{
      const path=new URL(r.url()).pathname;
      if(page===kitchen && path==="/api/events/tickets") attempts++;
      if(r.method()==="GET" && /^\/api\/(orders|kitchen)/.test(path)) {
        reads++;
        if(page===kitchen) { kitchenReads++; readTimes.push(Date.now()); }
      }
    });
  }
  await floor.waitForTimeout(600);
  reads=0;
  await floor.waitForTimeout(15000);
  expect(reads).toBe(0);

  for(const [name,price,destination] of [["Café","6.00","BAR"],["Sanduíche","18.00","KITCHEN"]])
    expect((await owner.post("/api/store/products",{headers,data:{name,price,destination,categoryId:p.categoryId}})).status()).toBe(201);
  await click(till,"Voltar");
  await click(till,"Todas");
  await till.getByRole("searchbox").fill("");
  await click(floor,"Mesas");
  await first.click();
  await confirm(floor);
  const fast={timeout:3000};
  await expect(till.locator(".summary").filter({hasText:"Mesa 01"})).toBeVisible(fast);
  await click(kitchen,"Ativar som");
  await expect(kitchen.getByText("Som ativo")).toBeVisible();
  await click(floor,"Adicionar Café");
  await click(floor,"Adicionar Café");
  await click(floor,"Adicionar Sanduíche");
  await cart.click();
  await click(floor,"Enviar pedido");
  await confirm(floor);
  await expect(kitchen.locator(".production.new")).toHaveCount(2,fast);
  await expect(till.locator(".summary")).toContainText("30,00",fast);
  expect(await kitchen.evaluate(()=>Reflect.get(window,"pulses")())).toBe(1);
  for(const width of [360,820,1280]) {
    await kitchen.setViewportSize({width,height:880});
    await capture(kitchen,"cozinha-ao-vivo-"+width);
    await expect(kitchen.locator(".top .sync")).toHaveCount(1);
  }
  await till.locator(".summary").click();
  await till.getByRole("radio",{name:"Pix"}).check();
  await click(floor,"Voltar");
  for (const n of [1,2]) {
    await kitchen.getByRole("button",{name:"Iniciar preparo"}).first().click();
    await click(kitchen,"Marcar como pronto");
    await expect(floor.locator(".floor-nav b")).toHaveText(String(n),fast);
  }
  await click(floor,"Prontos");
  await floor.getByRole("button",{name:"Marcar como entregue"}).first().click();
  await expect(floor.getByRole("button",{name:"Marcar como entregue"})).toHaveCount(1,fast);
  await click(floor,"Marcar como entregue");
  await expect(floor.getByRole("button",{name:"Marcar como entregue"})).toHaveCount(0,fast);
  await click(floor,"Mesas");
  await floor.getByRole("button",{name:/Mesa 01.*Ocupada/}).click();
  await click(floor,"Comanda");
  await click(till,"Receber pagamento");
  await click(floor,"Solicitar conta");
  await confirm(floor);
  const modal=till.getByRole("dialog");
  await expect(modal.getByText("Confirmar",{exact:true})).toBeDisabled(fast);
  await expect(modal.getByText(/A comanda mudou/)).toBeVisible(fast);
  await till.keyboard.press("Escape");
  await expect(till.getByText("Reabrir comanda")).toBeVisible(fast);
  await click(floor,"Voltar");
  await click(till,"Receber pagamento");
  await confirm(till);
  await expect(first).toBeVisible(fast);

  const command=async(path:string,data:object)=>{
    const result=await owner.post("/api/orders"+path,{headers:{...headers,"Idempotency-Key":randomUUID()},data});
    expect(result.status()).toBe(201);
    return result.json();
  };
  const counter=await command("",{serviceType:"COUNTER",customerLabel:"SSE-05"});
  await click(floor,"Balcão");
  await floor.getByRole("button",{name:/SSE-05/}).click();
  await click(floor,"Adicionar Suco");
  await cart.click();
  const notes=floor.getByLabel("Observação");
  await notes.fill("Sem gelo");
  await notes.press("ArrowLeft");
  readTimes.length=0;
  kitchenReads=0;
  await kitchen.evaluate(()=>Reflect.get(window,"cut")());
  await command("/"+counter.orderId+"/batches",{version:0,items:[{productId:p.id,quantity:1,expectedUnitPrice:"13.50"}]});
  await expect(floor.getByText("Revisei a comanda")).toBeVisible(fast);
  await expect(notes).toBeFocused();
  expect(await notes.evaluate(el=>(el as HTMLInputElement).selectionStart)).toBe(7);
  await command("/"+counter.orderId+"/payments",{version:1,method:"PIX",receivedAmount:"13.50"});
  await expect(floor.getByText(/Rascunho preservado/)).toBeVisible(fast);
  await expect(notes).toHaveValue("Sem gelo");
  await expect(floor.getByText("Enviar pedido")).toBeDisabled();
  await click(floor,"Descartar rascunho");
  await expect(kitchen.getByText(/SSE-05/)).toBeVisible({timeout:6200});
  await expect(kitchen.locator(".production.new")).toHaveCount(0);
  await expect.poll(()=>kitchenReads,{timeout:12500}).toBeGreaterThanOrEqual(3);
  for (const n of [1,2]) expect(readTimes[n]-readTimes[n-1]).toBeGreaterThanOrEqual(4500);
  const beforeResume=kitchenReads;
  await kitchen.evaluate(()=>Reflect.get(window,"resumeChannel")());
  await expect(kitchen.locator(".sync")).toHaveText(/Conectado/,fast);
  expect(await kitchen.evaluate(()=>Reflect.get(window,"replacedChannel")())).toBe(true);
  await expect.poll(()=>kitchenReads,fast).toBeGreaterThan(beforeResume);
  await kitchen.waitForTimeout(500);
  kitchenReads=0;
  await kitchen.waitForTimeout(5500);
  expect(kitchenReads).toBe(0);
  if (!/^cd002-test-[a-f0-9]{32}$/.test(process.env.COMPOSE_PROJECT_NAME ?? "")) throw new Error("Exige Compose descartável");
  execFileSync("docker",["compose","restart","api"],{stdio:"ignore"});
  await expect(kitchen.locator(".sync")).not.toHaveText(/Conectado/);
  await expect(kitchen.locator(".sync")).toHaveText(/Conectado/,{timeout:90000});
  await expect(kitchen.getByText(/SSE-05/)).toBeVisible();
  await expect(kitchen.locator(".production.new")).toHaveCount(0);
  expect(await kitchen.evaluate(()=>Reflect.get(window,"pulses")())).toBe(1);
  const team=await (await owner.get("/api/store/team")).json();
  const cook=team.items.find((row:{role:string})=>row.role==="KITCHEN");
  expect((await owner.patch("/api/store/team/"+cook.id+"/status",{headers,data:{active:false,version:cook.version}})).status()).toBe(200);
  await expect(kitchen.getByText(/Sessão inválida/)).toBeVisible({timeout:2000});
  await kitchen.waitForTimeout(300);
  const stopped=kitchenReads+attempts;
  await kitchen.waitForTimeout(35000);
  expect(kitchenReads+attempts).toBe(stopped);
  for(const page of pages) {
    await fits(page);
    await page.context().close();
  }
}

~~~~~~

## comanda-digital-frontend/tests/e2e/session.spec.ts

~~~~~~ts
import { test, expect } from "@playwright/test";
import { execFileSync } from "node:child_process";
import type { APIRequestContext } from "@playwright/test";
import { randomUUID } from "node:crypto";
import { ordering, matrix } from "./ordering";
import { checkPages, deniedStore, manage } from "./store";

async function deniedCommands(api: APIRequestContext, origin:string, id:string, status:number) {
  const details = { name:"Loja", displayName:"Loja", timezone:"America/Manaus", slug:"loja" };
  const owner = { name:"Teste", email:"test@example.test", temporaryPassword:randomUUID() };
  const root = "/api/admin/tenants";
  const requests: [string,string,object?][] = [
    ["GET","/api/admin/summary"],["GET",root],["POST",root,{...details,owner}],
  ];
  for (const key of [id,randomUUID()]) {
    requests.push(["PUT",root+"/"+key,{...details,version:1}],
      ["PATCH",root+"/"+key+"/status",{active:false,version:1}]);
  }
  for (const [method,url,data] of requests) {
    const response = await api.fetch(url,{method,data,headers:{Origin:origin}});
    expect(response.status()).toBe(status);
    if (status === 403) expect((await response.json()).code).toBe("FORBIDDEN");
  }
}

test("sessões, gestão, atendimento, preparo e pagamento em 360, 820 e 1280 px", async ({ page, context, browser, baseURL }) => {
  const email = process.env.ADMIN_EMAIL!;
  const first = process.env.ADMIN_PASSWORD!;
  const next = randomUUID();
  await page.goto("/inicio");
  await expect(page).toHaveURL(/\/login$/);
  await page.screenshot({path:test.info().outputPath("login.png")});
  await deniedCommands(context.request,baseURL!,randomUUID(),401);
  await deniedStore(context.request,baseURL!,401);
  const denied = await context.request.post("/api/auth/login", {
    headers: { Origin: "https://example.invalid" }, data: {},
  });
  expect(denied.status()).toBe(403);
  expect((await denied.json()).code).toBe("INVALID_ORIGIN");
  const login = async (password: string) => {
    await page.getByLabel("E-mail").fill(email);
    await page.keyboard.press("Tab");
    await page.keyboard.type(password);
    await page.keyboard.press("Enter");
  };
  await login("incorreta");
  await expect(page.locator("form").getByRole("alert")).toContainText("inválidos");
  await login(first);
  await expect(page).toHaveURL(/alterar-senha$/);
  await deniedStore(context.request,baseURL!,403,"PASSWORD_CHANGE_REQUIRED");
  await page.goto("/gestao");
  await expect(page).toHaveURL(/alterar-senha$/);
  const pending = await context.request.get("/api/admin/summary");
  expect(pending.status()).toBe(403);
  expect((await pending.json()).code).toBe("PASSWORD_CHANGE_REQUIRED");
  const back = page.getByRole("link", { name: "Voltar ao início" });
  await expect(back).toHaveCount(0);
  const cookie = (await context.cookies()).find(c => c.name === "cd_session");
  expect(cookie?.httpOnly && cookie.path === "/" && cookie.sameSite === "Lax").toBe(true);
  expect(cookie?.secure).toBe(process.env.CD_E2E_DEV !== "1");
  await page.goto("/inicio");
  await expect(page).toHaveURL(/alterar-senha$/);
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true);
  await page.getByLabel("Senha atual", { exact: true }).fill(first);
  const field = page.getByLabel("Nova senha", { exact: true });
  await field.fill("curta");
  await field.press("Enter");
  await expect(page.locator("form").getByRole("alert")).toBeVisible();
  await expect(field).toBeFocused();
  await field.fill(next);
  await field.press("Enter");
  await expect(page.getByRole("status")).toContainText("Senha alterada");
  expect((await context.cookies()).some(c => c.name === "cd_session")).toBe(false);
  await login(first);
  await expect(page.locator("form").getByRole("alert")).toContainText("inválidos");
  await login(next);
  await expect(page).toHaveURL(/admin$/);
  await page.reload();
  await page.getByRole("button",{name:"Abrir menu"}).click();
  await expect(page.getByText("Administrador global").filter({visible:true})).toBeVisible();
  await page.getByRole("link", { name: "Alterar senha" }).click();
  await expect(back).toBeVisible();
  expect(await back.evaluate(link => link.getBoundingClientRect().height)).toBeGreaterThanOrEqual(44);
  await back.click();
  await expect(page).toHaveURL(/admin$/);
  await expect(page.locator(".totals dd")).toHaveText(["0","0","0"]);
  await deniedStore(context.request,baseURL!,403);
  for (const width of [360, 1280]) {
    await page.setViewportSize({ width, height:800 });
    await checkPages(page,403,"/admin");
    await page.goto("/admin");
    const display = "Unidade " + width;
    const owner = "owner" + width + "@example.test";
    const temporary = randomUUID();
    const fresh = randomUUID();
    const fits = async () => expect(await page.evaluate(() =>
      document.documentElement.scrollWidth <= innerWidth &&
      Array.from(document.querySelectorAll("dialog[open]")).every(d => d.scrollWidth <= d.clientWidth))).toBe(true);

    await page.getByText("Gerenciar unidades").click();
    const add = page.getByRole("button", { name:"Cadastrar unidade" });
    await add.click();
    const dialog = page.getByRole("dialog");
    await expect(dialog.getByLabel("Nome cadastral")).toBeFocused();
    const password = dialog.getByLabel("Senha temporária");
    await expect(password).toHaveAttribute("autocomplete","new-password");
    await password.fill(temporary);
    await page.keyboard.press("Escape");
    await expect(add).toBeFocused();
    await add.click();
    expect((await password.inputValue()).length).toBe(0);
    await dialog.getByLabel("Nome cadastral").fill("Loja " + "A".repeat(145));
    await dialog.getByLabel("Nome de exibição").fill(display);
    await dialog.getByLabel("Slug").fill("!");
    await dialog.getByLabel("Nome do proprietário").fill("Ana");
    await dialog.getByLabel("E-mail do proprietário").fill(owner);
    await password.fill(temporary);
    await fits();
    await dialog.getByText("Salvar").click();
    await expect(dialog.getByLabel("Slug")).toBeFocused();
    await dialog.getByLabel("Nome cadastral").fill(" Loja");
    await dialog.getByText("Salvar").click();
    await expect(dialog.getByLabel("Nome cadastral")).toBeFocused();
    await dialog.getByLabel("Nome cadastral").fill("Loja " + "A".repeat(145));
    await dialog.getByLabel("Slug").fill("loja-" + width);
    await dialog.getByText("Salvar").click();
    await expect(page.getByText("Unidade cadastrada.")).toBeVisible();
    const row = page.locator("tbody tr").filter({ hasText: display });
    await row.getByText("Editar").click();
    await expect(password).toHaveCount(0);
    await dialog.getByLabel("Nome de exibição").fill(display + " Sul");
    await dialog.getByText("Salvar").click();
    await expect(row).toContainText(display + " Sul");
    await fits();

    const store = await browser.newContext({baseURL,viewport:{width,height:800}});
    const local = await store.newPage();
    await local.goto("/admin");
    const enter = async (value:string) => {
      await local.getByLabel("E-mail").fill(owner);
      await local.getByLabel("Senha",{exact:true}).fill(value);
      await local.getByRole("button",{name:"Entrar"}).click();
    };
    await enter(temporary);
    await expect(local).toHaveURL(/alterar-senha$/);
    await local.goto("/admin/empresas");
    await expect(local).toHaveURL(/alterar-senha$/);
    await local.getByLabel("Senha atual",{exact:true}).fill(temporary);
    await local.getByLabel("Nova senha",{exact:true}).fill(fresh);
    await local.getByText("Salvar nova senha").click();
    await expect(local.getByRole("status")).toContainText("Senha alterada");
    await enter(fresh);
    await expect(local).toHaveURL(/gestao$/);
    await local.goto("/admin");
    await expect(local).toHaveURL(/gestao$/);
    await expect(local.getByText(display + " Sul").filter({visible:true})).toBeVisible();
    await local.screenshot({path:test.info().outputPath("gestao-"+width+".png")});
    await expect(local.locator("body")).not.toContainText(/[a-f0-9]{8}-[a-f0-9]{4}-/i);
    const { tenantId } = await (await store.request.get("/api/auth/me")).json();
    await deniedCommands(store.request,baseURL!,tenantId,403);
    await checkPages(local,200);
    await manage(local,baseURL!,width);
    if (width === 360) {
      // Somente no volume efêmero do script. O hash permanece no PostgreSQL.
      if (!/^cd002-test-[a-f0-9]{32}$/.test(process.env.COMPOSE_PROJECT_NAME ?? "")) throw new Error("Exige Compose de teste");
      execFileSync("docker",["compose","exec","-T","db","psql","-U","comanda","-v","ON_ERROR_STOP=1"], {
        input: "insert into user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password) " +
          "select gen_random_uuid(),tenant_id,r,lower(r)||'@example.test',password_hash,r,true,false " +
          "from user_account cross join unnest(array['MANAGER','WAITER','KITCHEN','CASHIER']) as roles(r) " +
          "where email='owner360@example.test';",
      });
      await matrix(context.request,baseURL!,"admin");
      await matrix(store.request,baseURL!,"owner");
      for (const role of ["manager","waiter","kitchen","cashier"]) {
        const profile = await browser.newContext({baseURL});
        const login = await profile.request.post("/api/auth/login",{
          headers:{Origin:baseURL!},data:{email:role+"@example.test",password:fresh},
        });
        expect(login.status()).toBe(200);
        await deniedCommands(profile.request,baseURL!,tenantId,403);
        await matrix(profile.request,baseURL!,role);
        const client = await profile.newPage();
        for (const [area,allowed] of Object.entries({salao:"waiter",cozinha:"kitchen",caixa:"cashier"})) {
          const result=await client.goto("/"+area);
          expect(result?.status()).toBe(role==="manager"||role===allowed?200:403);
        }
        await client.goto("/admin/empresas");
        await expect(client).toHaveURL(role==="manager"?/gestao$/:role==="waiter"?/salao$/:role==="kitchen"?/cozinha$/:/caixa$/);
        await expect(client.getByText(display+" Sul").filter({visible:true})).toBeVisible();
        if (role!=="manager") await deniedStore(profile.request,baseURL!,403);
        for (const viewport of [360,820,1280]) {
          await client.setViewportSize({width:viewport,height:800});
          await checkPages(client,role==="manager"?200:403,role==="waiter"?"/salao":role==="kitchen"?"/cozinha":"/caixa");
        }
        if (role==="manager") {
          await client.goto("/gestao/configuracoes");
          await expect(client.getByText(/Somente o proprietário/)).toBeVisible();
          await expect(client.getByText("Editar configurações")).toHaveCount(0);
        }
        await profile.close();
      }
      await ordering(browser,baseURL!,fresh,store.request);
    }
    const station=width===360 ? await store.newPage() : undefined;
    if(station) {
      await station.goto("/salao");
      await expect(station.locator(".sync")).toHaveText(/Conectado/);
    }
    const disable = row.getByText("Desativar");
    await disable.click();
    await expect(dialog).toContainText("Todos perderão");
    await dialog.getByText("Cancelar").click();
    await expect(disable).toBeFocused();
    await disable.click();
    await dialog.getByText("Confirmar").click();
    await expect(row.getByText("Inativa")).toBeVisible();
    if(station) {
      await expect(station.getByText(/Sessão inválida/)).toBeVisible({timeout:2000});
      await station.close();
    }
    if(width<1024) await page.getByRole("button",{name:"Abrir menu"}).click();
    await page.getByRole("link",{name:"Visão geral"}).click();
    await expect(page.locator(".totals div").filter({hasText:"Inativas"}).locator("dd")).toHaveText("1");
    await page.getByText("Gerenciar unidades").click();
    await row.getByText("Ativar",{exact:true}).click();
    await dialog.getByText("Confirmar").click();
    await expect(row.getByText("Ativa",{exact:true})).toBeVisible();
    await local.reload();
    await expect(local).toHaveURL(/login$/);
    await store.close();
    if(width<1024) await page.getByRole("button",{name:"Abrir menu"}).click();
    await page.getByRole("link",{name:"Visão geral"}).click();
    await expect(page.locator(".totals div").filter({hasText:"Inativas"}).locator("dd")).toHaveText("0");
  }
  const other = await browser.newContext({ baseURL });
  const session = await other.request.post("/api/auth/login", { headers: { Origin: baseURL! }, data: { email, password: next } });
  expect(session.status()).toBe(200);
  expect(Object.keys(await session.json()).sort()).toEqual(
    ["email","id","mustChangePassword","name","role","tenantId","tenantName"]);
  expect((await other.request.get("/api/auth/me")).status()).toBe(200);
  await page.getByRole("button", { name: "Sair" }).click();
  await page.keyboard.press("Escape");
  await expect(page.getByRole("dialog")).not.toBeVisible();
  await page.getByRole("button", { name: "Sair" }).click();
  await page.getByText("Confirmar saída").click();
  await expect(page).toHaveURL(/login$/);
  expect((await context.cookies()).some(c => c.name === "cd_session")).toBe(false);
  await page.goto("/inicio");
  await expect(page).toHaveURL(/\/login$/);
  expect((await other.request.get("/api/auth/me")).status()).toBe(401);
  await other.close();
});

~~~~~~

## comanda-digital-frontend/tests/e2e/store.ts

~~~~~~ts
import { expect, type APIRequestContext, type Page } from "@playwright/test";
import { randomUUID } from "node:crypto";

export async function checkPages(page:Page,status:number,href?:string) {
  for (const suffix of ["","/equipe","/configuracoes","/cardapio","/mesas"]) {
    const result = await page.goto("/gestao"+suffix);
    expect(result?.status()).toBe(status);
    if (status===403) {
      expect(result?.headers()["cache-control"]).toContain("no-store");
      await expect(page.getByText("Acesso negado")).toBeVisible();
      await expect(page.getByRole("link")).toHaveAttribute("href",href!);
      await expect(page.locator("body")).not.toContainText(/Unidade|@example/);
    }
    await fits(page);
  }
}

export async function deniedStore(api:APIRequestContext,origin:string,status:number,code="FORBIDDEN") {
  const settings={serviceFeePercentage:"10.00",businessDayStart:"05:00",pizzaPricingRule:"HIGHEST_PRICE",
    allowWaiterCloseOrder:false,version:0};
  const requests:[string,string,object?][]=[["GET","settings"],["PUT","settings",settings]];
  for (const [root,input] of Object.entries({
    team:{name:"Ana",role:"WAITER",email:"ana@example.test"},tables:{label:"A",capacity:2},
    products:{categoryId:randomUUID(),name:"Suco",price:"1.00",destination:"BAR"},categories:{name:"Bebidas"},
  })) {
    const path=root+"/"+randomUUID();
    requests.push(["GET",root],["GET",path],["POST",root,root==="team"?{...input,temporaryPassword:randomUUID()}:input],
      ["PUT",path,{...input,version:0}],["PATCH",path+"/status",{version:0,active:false}]);
  }
  expect(requests).toHaveLength(22);
  for (const [method,path,data] of requests) {
    const result=await api.fetch("/api/store/"+path,{method,data,headers:{Origin:origin}});
    expect(result.status(),path).toBe(status);
    if (status===403) expect((await result.json()).code).toBe(code);
  }
}

async function fits(page:Page) {
  expect(await page.evaluate(() => document.documentElement.scrollWidth<=innerWidth &&
    Array.from(document.querySelectorAll("dialog[open]")).every(d=>d.scrollWidth<=d.clientWidth))).toBe(true);
}

export async function manage(page:Page,origin:string,width:number) {
  const dialog=page.getByRole("dialog");
  const button=(name:string)=>page.getByRole("button",{name,exact:true});
  const save=async()=>{
    await button("Salvar").click();
    await expect(dialog).toHaveCount(0);
    await expect(page.getByText("Dados salvos.")).toBeVisible();
  };
  const add=button("Cadastrar mesa");
  await add.click();
  await expect(dialog.getByLabel("Identificação")).toBeFocused();
  await page.keyboard.press("Escape");
  await expect(add).toBeFocused();
  await add.click();
  await dialog.getByLabel("Identificação").fill("A".repeat(50));
  await dialog.getByLabel("Capacidade").fill("4");
  await save();
  await expect(page.getByText("A".repeat(50))).toBeVisible();
  await fits(page);
  await button("Editar").click();
  const api=page.context().request;
  const table=(await (await api.get("/api/store/tables")).json()).items[0];
  const headers={Origin:origin};
  const url="/api/store/tables/"+table.id;
  for (const data of ['{"label":"X","capacity":1,"version":0.0}','{"label":"X","label":"Y","capacity":1,"version":0}']) {
    expect((await api.put(url,{data,headers:{...headers,"Content-Type":"application/json"}})).status()).toBe(400);
  }
  expect((await api.put(url,{headers,data:{label:"B",capacity:4,version:0}})).status()).toBe(200);
  await button("Salvar").click();
  await expect(dialog.getByRole("alert")).toContainText("Outra pessoa");
  await button("Recarregar dados").click();
  await expect(page.getByText("B",{exact:true})).toBeVisible();
  await button("Desativar").click();
  await button("Confirmar").click();
  await expect(page.getByText("Inativo",{exact:true})).toBeVisible();
  if(width<1024){
    const menu=button("Abrir menu");
    await menu.click();
    await expect(dialog.getByRole("button",{name:"Fechar"})).toBeFocused();
    await page.keyboard.press("Escape");
    await expect(menu).toBeFocused();
    await menu.click();
  }
  await page.getByRole("link",{name:"Visão geral"}).click();
  await page.getByRole("navigation",{name:"Gestão da loja"}).getByRole("link",{name:/Configurações/}).click();
  await button("Editar configurações").click();
  await dialog.getByLabel("Taxa de serviço (%)").fill("12,5");
  await save();
  await expect(page.getByText("12,50%")).toBeVisible();
  await page.goto("/gestao/cardapio");
  await button("Cadastrar categoria").click();
  await dialog.getByLabel("Nome").fill("Bebidas");
  await save();
  await button("Cadastrar produto").click();
  await dialog.getByLabel("Nome").fill("Suco");
  await dialog.getByLabel("Categoria").selectOption({label:"Bebidas"});
  await dialog.getByLabel("Preço (R$)").fill("12,501");
  await button("Salvar").click();
  await expect(dialog.getByLabel("Preço (R$)")).toBeFocused();
  await dialog.getByLabel("Preço (R$)").fill("12,50");
  await fits(page);
  await save();
  await expect(page.getByText("R$ 12,50")).toBeVisible();
  await fits(page);
  await page.goto("/gestao/equipe");
  await button("Cadastrar integrante").click();
  await dialog.getByLabel("Nome").fill("Maria");
  await dialog.getByLabel("E-mail").fill("maria"+width+"@example.test");
  await dialog.getByLabel("Perfil").selectOption("MANAGER");
  const initial=randomUUID();
  await dialog.getByLabel("Senha temporária").fill(initial);
  await save();
  await expect(page.getByRole("rowheader",{name:"Maria",exact:true})).toBeVisible();
  const profile=await page.context().browser()!.newContext({baseURL:origin,viewport:{width,height:800}});
  const email="maria"+width+"@example.test";
  const fresh=randomUUID();
  const login=async(password:string)=>profile.request.post("/api/auth/login",{headers,data:{email,password}});
  expect((await login(initial)).status()).toBe(200);
  const client=await profile.newPage();
  await client.goto("/gestao/equipe");
  await expect(client).toHaveURL(/alterar-senha$/);
  await client.getByLabel("Senha atual",{exact:true}).fill(initial);
  await client.getByLabel("Nova senha",{exact:true}).fill(fresh);
  await client.getByText("Salvar nova senha").click();
  await expect(client.getByRole("status")).toContainText("Senha alterada");
  expect((await login(fresh)).status()).toBe(200);
  await client.goto("/inicio");
  await expect(client).toHaveURL(/gestao$/);
  const settings=await (await profile.request.get("/api/store/settings")).json();
  const {serviceFeePercentage,pizzaPricingRule,allowWaiterCloseOrder,businessDayStart,version}=settings;
  expect((await profile.request.put("/api/store/settings",{headers,data:{
    serviceFeePercentage,pizzaPricingRule,allowWaiterCloseOrder,businessDayStart,version,
  }})).status()).toBe(403);
  await client.goto("/gestao/equipe");
  await expect(client.getByText("Nenhum cadastro nesta página.")).toBeVisible();
  await fits(page);
  await button("Editar").click();
  await dialog.getByLabel("Perfil").selectOption("WAITER");
  await button("Salvar").click();
  await expect(dialog).toContainText("encerrará todas as sessões");
  await button("Confirmar").click();
  await expect(page.getByText("Garçom")).toBeVisible();
  expect((await profile.request.get("/api/auth/me")).status()).toBe(401);
  await profile.close();
  let attempts=0;
  await page.route("**/api/store/team",async route=>{attempts++; await route.abort();});
  await button("Cadastrar integrante").click();
  await dialog.getByLabel("Nome").fill("José");
  await dialog.getByLabel("E-mail").fill("j@example.test");
  await dialog.getByLabel("Senha temporária").fill(randomUUID());
  await button("Salvar").click();
  await expect(dialog.getByRole("alert")).toContainText("Resultado incerto");
  expect((await dialog.getByLabel("Senha temporária").inputValue()).length).toBe(0);
  await button("Recarregar dados").click();
  expect(attempts).toBe(1);
  await page.goto("/gestao");
}

~~~~~~

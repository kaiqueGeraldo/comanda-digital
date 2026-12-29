# Revisão independente da implementação CD-006 · backend v2

Atue como revisor técnico independente e responda em pt-BR. Avalie a entrega local de 29/12/2026 contra os 13 critérios da especificação CD-006 e suas ressalvas incorporadas. Reavalie o patch da segunda versão. No backend confira a precedência do erro 400 sobre a consulta de referências e as corridas envolvendo a criação de uma célula e a troca de regra entre vendas. No frontend confira campos de erro acessíveis, paginação da grade com revisão atualizada, conflito de edição e limites de quantidade. Este volume reúne o backend. Consulte o volume complementar para cruzar contratos. Revise a migração de V4 populada, as constraints, a estabilidade da serialização por tipo de linha, a ordem de locks, a consistência da grade, o escopo por unidade, o cálculo em BigDecimal e os snapshots. Verifique o orçamento de consultas, o replay e a publicação após commit.

Decisões fechadas incluem uma réplica online, PostgreSQL como fonte de verdade, SIMPLE sem adicionais, pizza com frações iguais, regra congelada por envio, grade parcial e SSE apenas como invalidação. Não antecipe os slices de caixa, cancelamento e relatórios.

Permanecem abertas a dimensão real das grades, a necessidade de paginação operacional, a janela da migração e a retenção da idempotência. Diferencie evidências locais de homologação em produção. Procure falhas de concorrência, casos não exercitados e testes que passariam com comportamento incorreto.

Ordene os achados por gravidade. Para cada um indique arquivo, símbolo, evidência reproduzível, impacto, recomendação e teste de regressão. Dê um parecer por critério aplicável, explicite lacunas de prova e conclua com aprovação, aprovação com ressalvas ou reprovação.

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

- Implementação autorizada apenas para a [especificação CD-006](docs/slices/CD-006.md). Não criar ADRs ou specs futuras nesta etapa.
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

O [CD-006](docs/slices/CD-006.md) acrescenta pizzas configuráveis ao cardápio e ao atendimento. O [CD-005](docs/slices/CD-005.md) conecta salão, cozinha e caixa via SSE em uma réplica. O [CD-004](docs/slices/CD-004.md) permite atender mesas e balcão, preparar pedidos e registrar um pagamento integral manual de demonstração. O [CD-003](docs/slices/CD-003.md) permite configurar uma loja e administrar equipe, mesas e cardápio simples. Preserva a administração global de unidades do [CD-002](docs/slices/CD-002.md) e a autenticação do [CD-001](docs/slices/CD-001.md). A aplicação local usa Docker Desktop com Compose v2, PowerShell e Node.js 24 com npm. As portas 3100 e 8180 devem estar livres. PostgreSQL 17 fica na rede interna do Compose.

## Pizzas no CD-006

Em **Gestão → Cardápio**, cadastre uma pizza e abra **Configurar pizza**. Inclua o tamanho Grande com pelo menos dois sabores. Cadastre Calabresa por R$ 50,00 e Portuguesa por R$ 60,00, borda Catupiry por R$ 8,00 e Bacon por R$ 4,00. A grade exibe até três tamanhos por página. Campo vazio indica indisponibilidade. Uma opção com valor zero é grátis.

Em **Salão**, abra a mesa 01 e adicione dois cafés de R$ 6,00. Monte a pizza com os dois sabores, a borda e o adicional e informe quantidade 2. Com **Maior preço**, confira R$ 72,00 por pizza, R$ 144,00 na linha e R$ 156,00 no caixa. O KDS recebe um cartão por linha. A troca para **Preço médio** afeta novos envios, que passam a custar R$ 67,00 por pizza. Em perda de resposta, use **Verificar envio** para reapresentar a intenção salva com a mesma chave.

Aplique a V5 com a réplica parada. A ampliação de colunas e o preenchimento de linhas antigas exigem uma janela de manutenção. Dimensione duração, espaço e locks em cópia da base real antes de implantar. A regra e o preço são conferidos novamente no servidor. Não há integração fiscal, turno, impressão ou pagamentos parciais nesta entrega.

### Evidências locais do CD-006 em 29/12/2026

208 casos aprovados no total, contando a jornada Playwright uma vez. Os resultados das demais seções registram execuções históricas dos slices anteriores.

| Verificação | Resultado |
| --- | --- |
| `mvnw.cmd clean verify` | BUILD SUCCESS em 5 min 53 s. 116 testes, 0 falhas, 0 erros e 0 ignorados. JDK 25.0.4 com release 21 e PostgreSQL 17.11 via Testcontainers |
| `npm run build` | Next.js 16.5.3, compilação de produção e geração de 9/9 páginas estáticas |
| `npm run lint` e `npm run typecheck` | Ambos concluídos com código 0 |
| `npm test` | 91 testes aprovados em 12 arquivos Vitest, 47,56 s |
| `.\testar-e2e.ps1` | 1 jornada Playwright aprovada em 3,4 min com WAITER, KITCHEN e CASHIER simultâneos. Gestão em 360 e 1280 px, montador e KDS em 360, 820 e 1280 px |

**Medições da execução de referência de PizzaTest.dense** com pg_stat_statements, incluindo a autenticação e as leituras fixas do fluxo. Os bytes são do JSON de resposta da configuração e do corpo de entrada do envio. Os tempos de MockMvc incluem processamento da aplicação local. São amostras individuais com outras suítes em execução.

| Operação | Volume | SELECTs | Tempo em µs | Bytes |
| --- | ---: | ---: | ---: | ---: |
| Configuração | 1 pizza | 5 | 51.766 | 41.936 |
| Configuração | 50 pizzas | 5 | 845.270 | 2.094.587 |
| Envio | 1 linha | 14 | 104.244 | 1.486 |
| Envio | 50 linhas | 14 | 1.289.238 | 73.173 |

Cada pizza da amostra tem 4 tamanhos, 100 sabores e 21 opções, com 24.200 células ativas nas 50 grades. Cada linha enviada incluiu 4 sabores, borda, 20 adicionais e 250 caracteres de observação. A gestão leu 1 e 100 sabores em 5 SELECTs por requisição. O heap total em uso na JVM após serialização foi de 77.086.216 e 128.396.856 bytes nas leituras de 1 e 50 pizzas. Essas medidas incluem outras alocações da JVM. A contagem constante de consultas ainda deixa custo de tráfego proporcional à grade e de escrita proporcional aos componentes.

No EXPLAIN ANALYZE com BUFFERS, a página de 100 sabores usou Index Only Scan em pizza_flavor_page, 23 blocos em cache e 0,139 ms. As 400 células ativas usaram Bitmap Index Scan em active_flavor_prices, 9 blocos em cache no plano e 0,239 ms. Os índices aceleram leituras por produto e acrescentam manutenção em cada edição. Nas duas disputas pela regra de preço, a barreira observou a fila por pg_blocking_pids após 126 e 62 ms. Os comandos terminaram 122 e 52 ms depois da liberação, respectivamente. Esses tempos incluem o agendamento das tarefas e não isolam o tempo exato de retenção do lock.

**Cobertura e limites.** AdministrationTest migra duas unidades, quatro estados de comanda, 24 itens nos quatro estágios, pagamentos, auditorias e reservas. Compara os checksums V1–V4 e o histórico e repete a migration sem nova execução. PizzaTest testa separadamente a reapresentação de reservas geradas com os records do contrato anterior, rejeições por composição, grade parcial, consistência de snapshots, falhas após filhos e na gravação da resposta, além de corridas observáveis. Java e Vitest consomem os mesmos oito vetores em [pizza.csv](comanda-digital-backend/src/test/resources/pizza.csv). Os testes são amostrais. As disputas cobrem os dois vencedores para categoria, produto, tamanho, sabor, opção, preço, criação e remoção de célula e máximo de sabores. A V5 levou 690 ms na base pequena de migração. O dimensionamento da janela de DDL em escala de produção permanece em aberto.

**Ressalvas da revisão.** PizzaTest verifica que erros de formato precedem a busca do produto e a verificação da versão. Uma linha SIMPLE com configuração de pizza inválida recebe 400 antes da consulta de tamanhos. A corrida de criação usa uma célula inédita no segundo tamanho. Se a venda chega primeiro, o lote falha por indisponibilidade e a chave pode ser reutilizada após a criação. Na disputa de três transações, o primeiro envio congela o maior preço e a alteração de regra invalida a expectativa da segunda comanda. A reconfirmação pelo preço médio preserva os totais de R$ 156,00 e R$ 146,00 nas respectivas comandas. O Vitest de PizzaManagement verifica quatro tamanhos em duas páginas, bloqueio da paginação durante edição pendente, revisão após salvar, limpeza explícita, foco no preço inválido, ausência de alerta vazio e preservação dos dados em conflito.

| Critérios | Evidências e alcance |
| --- | --- |
| 01–02 | AdministrationTest.migrationAndConstraints, PizzaTest.legacyReplay, shapeAndGradeIntegrity e everySnapshotIsFrozen. A integridade relacional não substitui a conferência de completude da composição no serviço |
| 03–04 | PizzaTest.partialAndIsolation, StoreTest, store.test.ts, pizza.test.ts e a matriz HTTP de store.ts. Ausência de preço difere de uma opção gratuita |
| 05–06 | PizzaPricingTest e pizza.test.ts verificam média e limites em centavos. BatchesTest cobre o teto da comanda. PizzaTest envia lotes mistos e a carga máxima de componentes por pizza |
| 07–09 | PizzaTest, OrderingTest e EventTest usam barreiras de banco, reservas, rollback e replay. A validação do SSE reutiliza as provas de eventos do CD-005 |
| 10–12 | PizzaTest.mixedAndFrozen, operations.test.ts, workstation.test.tsx e a jornada Playwright com três contextos. Os perfis operacionais conferem a mesa de R$ 156,00 e o balcão quitado antes do preparo |
| 13 | PizzaTest.dense, OrderingTest.plans e StoreTest com PostgreSQL 17, pg_stat_statements e EXPLAIN (ANALYZE, BUFFERS). Cada largura de tela e cada passo da jornada integram o mesmo caso Playwright |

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

O Flyway aplica as migrations até a V5 na partida. A V5 adiciona o catálogo de pizzas e preserva os itens anteriores como SIMPLE. A V4 adiciona comandas, lotes, itens, pagamentos e reservas de idempotência sem criar consumo retroativo. Em bases V1 o nome cadastral é preservado, o de exibição recebe o nome sem espaços nas pontas e o slug recebe `unit-<uuid>`. O fuso inicial é `America/Sao_Paulo`. Os horários de criação e edição refletem a migração, pois os originais são desconhecidos. Confira os fusos antes da operação. A V3 inicia a revisão de cadastro das contas em zero e preserva os dados da V2, inclusive a versão de autenticação. Não há criação retroativa de proprietários ou eventos.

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

## docs/slices/CD-006.md

~~~~~~md
# CD-006 — Pizzas e produtos configuráveis

**Aprovada com ressalvas incorporadas. Implementação autorizada.**

**Demonstração.** Na mesa 01, enviar no mesmo lote dois cafés de R$ 6,00 para o bar e duas pizzas grandes para a cozinha. Cada pizza leva metade Calabresa (R$ 50,00), metade Portuguesa (R$ 60,00), borda de R$ 8,00 e bacon de R$ 4,00. Pelo maior preço, o caixa vê R$ 72,00 por pizza, R$ 144,00 na linha e R$ 156,00 na comanda. A cozinha recebe um cartão para as duas pizzas. Alterar a loja para preço médio mantém esse consumo. Uma nova pizza igual custa R$ 67,00.

Base em [AGENTS.md](../../AGENTS.md), [arquitetura](../ARCHITECTURE.md), [domínio](../DOMAIN_AND_RULES.md), [roadmap](../SLICES.md), [Design System](../DESIGN_SYSTEM.md), [gestão](CD-003.md), [atendimento](CD-004.md) e [tempo real](CD-005.md). Base local consultada em `cbaa6a2`. As extensões abaixo substituem as premissas de produto exclusivamente simples, variação universal e preço unitário limitado ao preço de um componente. Permanecem os fluxos, permissões e contratos anteriores nos demais pontos.

## Responsabilidades

| Módulo | Decisão |
| --- | --- |
| identity e tenant | Estabilizar unidade e ator. Tenant oferece leitura da regra de pizza na transação chamadora. Só OWNER altera preferências |
| catalog | Gerir catálogo, montar projeções de venda e resolver conjuntos de IDs sob lock. Isolar em função pura a validação da composição e o cálculo com preços e regra explícitos. Devolver composição valorada imutável |
| ordering | Coordenar envio, conferir expectativa, subtotal e revisão, persistir lote e snapshots, projetar consumo e Prontos, manter transições e autoria |
| kitchen | Consultar itens de ordering e sua composição operacional, aplicar filtro e pedir avanço da linha inteira |
| billing | Manter pagamento integral pelo subtotal dos itens congelados, com as condições de mesa e balcão vigentes |
| audit e shared | Registrar mudanças na transação. Preservar infraestrutura de idempotência, erros, StrictJson e sinais pós-commit |
| Next.js e BFF | Validar contratos por operação, montar estimativas, proteger rascunhos e reconciliar as estações |

Usar serviços dos módulos, sem escrita em repositório alheio, segunda fila, motor genérico de configuráveis ou dependência de reporting.

## Persistência na V5

A migration `V5__pizza_catalog_and_snapshots.sql` transacional no PostgreSQL 17. V1–V4 imutáveis, Hibernate em `validate`. Migrar com a réplica parada, medir duração, espaço de reescrita e bloqueios de DDL em cópia populada. Sem recriar dados, emitir eventos retroativos, reprecificar ou mudar revisões, instantes e autores anteriores. Preservar também pagamentos, auditorias e resultados de idempotência.

Todas as novas tabelas exigem `tenant_id uuid NOT NULL` referenciando tenant. Toda referência local começa por tenant_id, sem cascata de exclusão. Pais com `id uuid` PK gerado pelo servidor e UNIQUE (tenant_id, id). Colunas obrigatórias salvo nulidade explícita. Nenhum DELETE físico ou TRUNCATE pelos fluxos de catálogo. Desativação reversível conserva IDs e vínculos.

Remover os CHECKs anônimos de product.type e order_item.unit_price_snapshot pelas constraints específicas geradas na V3 e V4. Nomear todas as novas constraints. Em order_item_addon exigir CHECK (option_kind_snapshot <> 'CRUST' OR position = 1).

### Catálogo

- Substituir o CHECK da V3 em `product.type` por SIMPLE ou PIZZA. Impedir troca após INSERT por trigger de coluna com comparação nula segura. Preservar nome reservado por categoria, destino KITCHEN ou BAR e política de categoria ativa do CD-003. Criar SIMPLE e sua única variação atomicamente. PIZZA nasce sem variação e pode ficar em configuração.
- Garantir o tipo no banco com UNIQUE (tenant_id, id, type) em product e FK para essa chave. Em product_variant acrescentar discriminador obrigatório fixado por CHECK e default SIMPLE, inclusive no legado. Nas três raízes de pizza usar discriminador fixado em PIZZA. Em order_item usar item_type. Manter as unicidades e FKs da V4. A presença da variação SIMPLE continua responsabilidade da criação transacional.
- As três raízes têm `product_id` imutável, UNIQUE (tenant_id, product_id, id), `name varchar(150)`, `active boolean` inicial true, `version bigint` inicial 0 não negativa, `created_at` e `updated_at` timestamptz de servidor. Nomes de 1–150 pontos de código, sem controles ou espaços externos, CHECK de preenchimento. Índices únicos funcionais abaixo incluem inativos, preservam acentos e ignoram caixa.

| Raiz | Campos e chave de nome |
| --- | --- |
| pizza_size | max_flavors integer de 1 a 4 por CHECK. (tenant_id, product_id, lower(name)) |
| pizza_flavor | (tenant_id, product_id, lower(name)) |
| addon_option | kind imutável CRUST ou ADDON por CHECK. (tenant_id, product_id, kind, lower(name)). O vínculo direto permite evoluir a restrição de tipo em outro slice |

| Grade | PK | price NUMERIC(14,2) por CHECK inclusivo |
| --- | --- | --- |
| pizza_flavor_price | (tenant_id, flavor_id, pizza_size_id) | 0.01 a 999999999999.99 |
| pizza_option_price | (tenant_id, option_id, pizza_size_id) | 0.00 a 999999999999.99 |

Em cada grade incluir product_id. Duas FKs triplas (tenant_id, product_id, ID do componente ou tamanho) para as respectivas raízes impedem cruzar produtos da mesma loja. O preço pertence à revisão do sabor ou opção. Usar `active` também na célula. Ausente ou inativa significa indisponível. Limpar uma célula existente a desativa, preservando o último valor. Preencher cria ou reativa. Zero explícito oferece uma opção gratuita. Jamais buscar preço de outro tamanho. Desativar uma raiz não escreve nas células ou descendentes.

### Item e composição histórica

1. Na V5 ampliar `unit_price_snapshot` para NUMERIC(16,2) e `total_price_snapshot` para NUMERIC(19,2). Substituir o teto unitário universal da V4 pelos limites por tipo abaixo. Preservar quantidade 1–999 e CHECK de total igual a unitário × quantidade. Os 22 termos possíveis são uma base, uma borda e 20 adicionais. Para M = 999999999999.99, 22M = 21999999999999.78. O produto por 999 exige até 17 dígitos inteiros. Manter NUMERIC(20,2) para pagamento. Alinhar validação Spring, projeções, BFF e carrinho a essas faixas.
2. Tornar `product_variant_id` anulável. Adicionar `item_type varchar(16)`, `pizza_size_id uuid`, `size_name_snapshot varchar(150)`, `pricing_rule_snapshot varchar(20)`, `base_price_snapshot numeric(14,2)`, `addons_price_snapshot numeric(16,2)` e contagens inteiras `flavor_count`, `option_count`. Preencher somente as novas colunas das linhas antigas como SIMPLE conforme a tabela, enquanto a proteção V4 ainda compara os campos antigos. Depois impor NOT NULL exceto nas referências e textos condicionais. Exigir item_type explícito em novas escritas.
3. CHECKs com ramos fechados e testes explícitos de presença para evitar aprovação por UNKNOWN. Base entre 0.01 e M. Sempre `unit_price_snapshot = base_price_snapshot + addons_price_snapshot`. Preservar FK tripla da variação e criar (tenant_id, product_id, pizza_size_id) para pizza_size. O tipo do item deve bater com o produto.

| item_type | Variação, tamanho e regra | Valores e contagens |
| --- | --- | --- |
| SIMPLE | Variação presente. ID e nome de tamanho e regra nulos | Base igual ao unitário original, extras 0.00, ambas as contagens zero |
| PIZZA | Variação nula. ID e nome preenchido de tamanho e regra HIGHEST_PRICE ou AVERAGE_PRICE obrigatórios | Extras de 0.00 a option_count × M, unitário positivo até 22M, flavor_count 1–4, option_count 0–21 incluindo borda |

**Filhos somente de acréscimo.** Cada tabela tem order_item_id, product_id e PK (tenant_id, order_item_id, ID do componente). FK tripla ao componente do produto. Guardar posição inteira `position` única por (tenant_id, order_item_id, position) em cada tabela, começando em 1 na ordem confirmada, borda primeiro entre opções.

| Tabela | Dados congelados e validação |
| --- | --- |
| order_item_flavor | flavor_id, flavor_name_snapshot varchar(150) preenchido, flavor_price_snapshot numeric(14,2) na faixa do sabor, fraction_numerator inteiro igual a 1, fraction_denominator inteiro de 1 a 4 |
| order_item_addon | option_id, option_kind_snapshot CRUST ou ADDON, option_name_snapshot varchar(150) preenchido, option_price_snapshot numeric(14,2) na faixa da opção, option_count inteiro de 1 a 21. Índice único parcial (tenant_id, order_item_id) para CRUST |

Para cada filho usar FK (tenant_id, product_id, order_item_id, contagem) para UNIQUE correspondente de order_item (tenant_id, product_id, id, contagem). No sabor o denominador referencia flavor_count. Na opção usar option_count. CHECK de position entre 1 e a respectiva contagem. Isso impede anexar composição a SIMPLE, trocar produto ou inserir mais componentes em um histórico completo. O custo são dois índices no pai. O serviço insere exatamente todas as posições, valida kind, limite de ADDON, frações e somas no mesmo comando. As FKs isoladas não provam completude de uma inserção arbitrária por SQL.

Atualizar `protect_order_history()` antes do commit. No UPDATE por linha de order_item comparar todos os campos congelados antigos e novos, inclusive contagens e nulos, com IS NOT DISTINCT FROM. Só podem variar version, production_status e os pares started_at e started_by, ready_at e ready_by, delivered_at e delivered_by, preservando estágios e autores anteriores pelo comando condicional. Manter keep_item, freeze_snapshot e bloqueios de lote e pagamento. Aplicar `BEFORE UPDATE OR DELETE OR TRUNCATE FOR EACH STATEMENT` em order_item_flavor e order_item_addon inclusive para comandos que não atingiriam linhas.

## Disponibilidade e preço

Uma pizza aparece para venda se produto e categoria estão ativos e existe tamanho ativo com pelo menos um sabor ativo com preço ativo naquele tamanho. Expor somente esses tamanhos e, em cada um, sabores e opções ativos com preço ativo do próprio produto e unidade. Borda e adicionais não condicionam a venda. SIMPLE mantém a variação padrão e a disponibilidade anteriores.

Para cada linha de pizza selecionar tamanho elegível e N sabores distintos, 1 ≤ N ≤ max_flavors. Cada sabor ocupa 1/N, inclusive 1/1. Mistura livre. Permitir no máximo uma CRUST e até 20 ADDON distintos, todos daquele tamanho e sobre a pizza inteira. Os tetos limitam a leitura do cartão e o volume por lote. Validar IDs e tipos antes de calcular. Nunca deduplicar escolhas inválidas em silêncio.

| Etapa no servidor com BigDecimal | Resultado |
| --- | --- |
| HIGHEST_PRICE | Base = maior preço integral dos sabores selecionados |
| AVERAGE_PRICE | Base = soma exata dos preços integrais dividida por N diretamente com escala 2 e HALF_UP. Único arredondamento. Não arredondar parcelas ou usar frações decimais aproximadas |
| Extras | Preço da borda se presente mais soma dos adicionais, cada opção uma vez, fora da média |
| Unitário e linha | Base + extras, depois unitário × quantidade. Congelar os quatro resultados. Somar totais de linha uma vez |

Como os extras são centavos inteiros não negativos, arredondar a base equivale a arredondar o unitário. No navegador usar centavos BigInt. Para soma S e N positivos, média em centavos pela divisão inteira de (2S + N) por (2N). Nunca usar ponto flutuante. Com 10,00 e 10,01 a média fecha em 10,01. Com borda 0,00, extra 2,00 e quantidade 3, o total é 36,03. Com 10,00, 10,00 e 10,01 a base é 10,00.

Recalcular inclusive SIMPLE. Comparar cada unitário com expectedUnitPrice. Para PIZZA comparar também a regra vista com a regra vigente sob lock. Divergência em qualquer um dá 409 PRICE_CHANGED, inclusive troca de regra com unitário coincidente. Com mesma regra e mesmo unitário, mudanças internas sem efeito no preço final usam a composição vigente dos IDs confirmados. Se uma escolha perdeu elegibilidade, recusar antes da comparação. Somar em precisão arbitrária ao subtotal integral sob lock da comanda. Aceitar até 999999999999999999.99 inclusive, acima disso 409 ORDER_LIMIT_EXCEEDED. Qualquer erro rejeita o lote inteiro.

## Contratos Spring e BFF

Caminhos do Spring abaixo, com prefixo `/api` no navegador. G = OWNER e MANAGER. S = G e WAITER. K = G e KITCHEN. C = G e CASHIER. ADMIN sem acesso. Manter proteção antes do streaming e na página, autenticação e autorização por rota no Spring antes de resolver o corpo, troca obrigatória prioritária e escopo da unidade autenticada em toda consulta, contagem, lock e escrita. Nunca aceitar tenant, autor ou papel do cliente.

- BFF com lista fechada de métodos, caminhos, queries, cabeçalhos e projeções. Exigir Origin único igual a APP_ORIGIN em mutações, usar cd_session HttpOnly, SameSite=Lax, Path=/ e Secure em produção. Bearer só no servidor. Sem redirects. `Cache-Control: private, no-store` em sucesso e erro. Limpar cookie somente em 401 de sessão.
- JSON estrito nas duas camadas. BFF valida forma observável e encaminha texto original. Spring usa StrictJson e records validados, inclusive dentro de listas. Recusar duplicatas de chaves, campos extras, nulos, tokens residuais, coerções, enum ordinal, inteiro fracionário, query repetida ou não prevista. Campo opcional ausente é omitido na entrada. UUID canônico 8-4-4-4-12 inclusive em arrays, normalizar antes de testar duplicidade. Booleanos JSON, revisões inteiras seguras não negativas, instantes UTC ISO 8601. Dinheiro em string decimal canônica com ponto, duas casas, sem sinal, expoente ou zeros redundantes. Validar faixa antes de gravar.
- Limites UTF-8 de 16 KiB para gestão de catálogo e 128 KiB para envio. Aplicar em ambas as camadas. Envelope `code, message` com mensagem pt-BR e fields opcional restrito a campos públicos, inclusive novos nomes. 400 VALIDATION_ERROR, 413 PAYLOAD_TOO_LARGE, 415 UNSUPPORTED_MEDIA_TYPE, 401 INVALID_SESSION, 403 FORBIDDEN, PASSWORD_CHANGE_REQUIRED ou INVALID_ORIGIN, 404 NOT_FOUND, 405 no BFF para método indevido, 500 INTERNAL_ERROR, 503 UNAVAILABLE. Não ecoar valores inválidos. Preservar erros conhecidos dos slices anteriores.
- Alvo ou referência inexistente, externo ou fora do produto indicado resulta em 404 indistinguível em comandos inéditos e detalhes. Coleções por IDs omitem ausentes e indisponíveis. Validar revisão antes de aplicar alteração ou declarar operação redundante. Em envio inédito, validar comanda local, revisão e OPEN antes de resolver catálogo. Para catálogo resolvido, tipo de linha ou kind incompatível dá 400, componente local inativo, preço ausente ou máximo do tamanho reduzido dá 409 PRODUCT_UNAVAILABLE. Depois conferir preço e limite.

### Gestão da loja

G acessa todas as coleções abaixo. `GET /store/settings` permanece para G e `PUT /store/settings` só para OWNER, com o corpo integral e version do CD-003. A regra passa a valer para novos envios.

| Coleção R | POST | PUT em R/{id} além de version | Projeção adicional |
| --- | --- | --- | --- |
| /store/products | categoryId, name, destination e type. SIMPLE exige price e aceita omissão de type como no CD-003. PIZZA proíbe price | categoryId, name, destination e price somente e obrigatoriamente em SIMPLE. Proibir type | categoryId, categoryName, categoryActive, name, type, destination, available e price somente em SIMPLE |
| /store/products/{productId}/sizes | name, maxFlavors | name, maxFlavors | productId, name, maxFlavors |
| /store/products/{productId}/flavors | name, prices | name, prices | productId, name, prices |
| /store/products/{productId}/options | name, kind, prices | name, prices. Proibir kind | productId, name, kind, prices |

- `GET R` 200 com items, page, size, totalElements. `GET R/{id}` 200 inclusive inativos. `POST R` 201 ativo versão zero. `PUT R/{id}` 200. `PATCH R/{id}/status` exige somente active e version, 200. Respostas individuais e linhas incluem id, active, version, createdAt, updatedAt da raiz e projeção indicada. Sem DELETE. Filhos só sob produto PIZZA local, inclusive inativo para preparação do cadastro. Nenhuma alteração em filho reativa pai.
- Apenas listas admitem page (0–21474836, padrão 0), size (1–100, padrão 20), active opcional e categoryId local apenas em produtos. Ordenar name, id crescentes. Carregar todas as páginas necessárias. Em produto, available considera a composição vendável e pode mudar sem mudar product.version. Consultar com LEFT JOIN de variação e teste de existência, sem eliminar pizzas incompletas na gestão.
- `prices` na resposta é a grade esparsa completa de células ativas, em ordem de sizeId, cada uma com sizeId e price, inclusive para tamanhos temporariamente inativos. Na escrita é uma lista de até 100 células distintas **alteradas** por comando. Cada entrada traz sizeId e exatamente price ou `unavailable: true`, este último só no PUT. Na criação [] permite preparar cadastro. No PUT [] mantém a grade. Ausência de um tamanho no comando preserva seu preço. A UI envia indisponibilidade explícita ao apagar um preço. Editar por páginas de até 100 tamanhos, salvar antes de mudar de página se houver pendências e usar a revisão devolvida. Isso evita apagar preços de páginas não vistas.
- No PUT de produto o BFF aceita price opcional com formato validado e proíbe type. O Spring exige price em SIMPLE e proíbe em PIZZA (400 VALIDATION_ERROR). Incluir SIZE_CONFLICT, FLAVOR_CONFLICT e OPTION_CONFLICT em messages e os novos campos públicos em fields. Listas e detalhes de sabores e opções usam @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ).
- Validar todo sizeId inclusive em unavailable (404 se externo ou inexistente). Comparar e auditar o valor efetivo active ? price : null. Reativar com mesmo preço registra null → preço. Limpar célula ausente ou inativa não altera versão nem gera evento por si só.
- PUT substitui campos escalares e aplica o conjunto de mudanças de preço atomicamente. A versão do sabor ou opção protege a grade inteira. Cada comando efetivo incrementa apenas a revisão da raiz editada uma vez e atualiza updated_at. Revisão antiga dá 409 STALE_VERSION mesmo em PUT idêntico. PUT idêntico atual dá 200 sem escrita. PATCH redundante atual dá 409 INVALID_TRANSITION. Duplicata local dá 409 PRODUCT_CONFLICT, SIZE_CONFLICT, FLAVOR_CONFLICT ou OPTION_CONFLICT pela constraint conhecida. Manter CATEGORY_INACTIVE na criação, mudança de categoria ou reativação do produto. Sem chave no CRUD, em timeout recarregar antes de decidir repetir.

### Catálogo operacional e envio

**GET /orders/products** (S, 200). Manter paginação, categoryId e ids do CD-004, até 50 UUIDs distintos separados por vírgula, e a ordem name, id. Retornar id, categoryId, name, destination, type. SIMPLE inclui price. PIZZA omite price e o próprio type indica “Montar pizza”. Nunca exibir preço zero fictício.

**GET /orders/pizzas?ids=…** (S, 200). Consulta em lote sem paginação. Somente ids obrigatório de 1–50 produtos distintos no formato acima. Para montar usar um ID. Para restaurar ou revisar usar uma chamada com todos os IDs de pizza do carrinho. Omitir SIMPLE e pizzas não vendáveis, inclusive IDs de outra unidade. Devolver somente `pizzaPricingRule, items` em um snapshot de leitura consistente. Sem expor as demais preferências.

| Objeto | Campos exatos |
| --- | --- |
| items[] por name, productId | productId, name, destination, sizes, flavors, options |
| sizes[] | sizeId, name, maxFlavors |
| flavors[] | flavorId, name, prices |
| options[] | optionId, kind, name, prices |
| prices[] por sizeId | sizeId, price |

Rejeitar ausência de ids ou query extra com 400. Ordenar tamanhos, sabores e opções por nome e respectivo ID. Arrays vazios para opções ausentes. Aplicar disponibilidade no servidor. A leitura orienta a estimativa e não reserva preços.

**POST /orders/{orderId}/batches** (S, SEND_BATCH). Sem query. Uma única Idempotency-Key UUID gerada v4 por intenção, validada e preservada pelo BFF. Objeto `version, items` com 1–50 linhas totais em ordem, inclusive produtos repetidos. Cada linha contém productId, quantity inteira 1–999, expectedUnitPrice positivo e notes opcional de 1–250 pontos de código conforme CD-004.

| Variante | Extensão fechada da linha |
| --- | --- |
| SIMPLE | Nenhum outro campo. Teto M. Preservar a entrada antiga |
| PIZZA | Objeto obrigatório `pizza` com sizeId, flavorIds (1–4), addonIds (0–20, inclusive []), expectedPricingRule (HIGHEST_PRICE ou AVERAGE_PRICE) e crustId opcional. Teto unitário 22M |

A presença de pizza discrimina o formato. Confrontar com product.type. Em Idempotency.validate aplicar a regex canônica de UUID a cada elemento de flavorIds e addonIds. Exigir IDs distintos em cada array e crustId fora de addonIds. Rejeitar frações, preços de componentes, totais, destino, situação e snapshots enviados pelo cliente. O servidor deriva tudo dos registros estabilizados. 201 com orderId, number, status, version, batchId, sentAt, subtotal e itemIds na ordem recebida, uma revisão nova da comanda, um lote, uma linha PENDING por entrada e seus filhos, sem expandir por quantidade.

### Leitura de itens confirmados

Preservar campos, filtros, paginação, desempates e estados do CD-004. Acrescentar `itemType` a cada item. SIMPLE omite pizza. PIZZA inclui `pizza` conforme a projeção abaixo. Usar só snapshots para composição, nomes, preços e destino. Manter ordem por position.

| GET 200 | Conteúdo de pizza |
| --- | --- |
| /kitchen/items (K) e /orders/ready-items (S) | sizeName, flavors com name, fractionNumerator, fractionDenominator e options com kind, name. Arrays obrigatórios. Nada mais |
| /orders/{orderId} (S ou C) | Mesma composição acrescida de pricingRule, basePrice, addonsPrice e price em cada sabor e opção. Manter unitPrice e totalPrice na linha e subtotal no detalhe |

Cartão operacional externo limitado a orderId, number, serviceType, tableLabel, customerLabel, batchId, itemId, productName, quantity, destination, notes, sentAt, startedAt, readyAt, productionStatus, version e a extensão acima. DTO e projeção SQL próprios. Nenhum preço, regra, subtotal, pagamento ou estado financeiro, nem mesmo nulo, em cartões, respostas aninhadas, erros ou renderização de KDS e Prontos, inclusive para G. Recusar resposta incompatível no BFF. A leitura de consumo no salão é separada.

## Transação, concorrência e eventos

### Ordem global

Uma transação curta READ COMMITTED por comando, sem rede ou interação humana. Validar forma e preparar hash antes dos locks. Pular etapas dispensáveis. Adquirir cada conjunto inteiro em UUID crescente na ordem do PostgreSQL, somente nas tabelas indicadas. Nunca promover lock ou voltar para etapa anterior. Usar consultas novas após espera e revalidar os valores estabilizados.

1. tenant FOR SHARE ativo → user_account FOR SHARE do ator. Preservar ordem por UUID de contas do CD-003. Conferir atividade, papel, vínculo, auth_version, troca pendente e validade. Revogação vencedora impede escrita e replay.
2. Reserva de idempotência quando aplicável → dining_table FOR UPDATE somente nos fluxos de mesa já previstos → customer_order FOR UPDATE para envio e demais comandos da comanda. Envio dispensa mesa e compara revisão e estado após a espera.
3. tenant_settings FOR SHARE uma vez se houver pizza no envio. PUT /store/settings toma FOR UPDATE diretamente nessa etapa, verifica version e não busca produto ou comanda. Envio só de SIMPLE dispensa preferências.
4. product → category → product_variant → pizza_size → pizza_flavor → addon_option → pizza_flavor_price → pizza_option_price. Envio toma FOR SHARE dos conjuntos pertinentes, variações apenas para SIMPLE. Buscar categorias pelos vínculos sob lock. Ordenar grades pela PK composta. Validar todos os pares selecionados, inclusive ausências. Não intercalar conjuntos por linha.
5. Itens existentes nos fluxos de caixa e preparo mantêm a disciplina do CD-004. TABLE em quitação estabiliza itens por UUID. COUNTER soma sob a raiz sem lock de preparo. Avanço e entrega só travam o item e conferem revisão e estágio, sem voltar à comanda ou ao catálogo.
6. Gravar efeitos, auditoria, sinal interno e resultado da reserva na mesma transação. Sucesso só após commit. Falha inclusive de auditoria ou persistência da resposta desfaz tudo. Timeout de lock ou deadlock abortado dá 503 após rollback. Intenção de envio incerta conserva a chave.

**Escritores de catálogo.** Toda mutação de uma pizza existente, inclusive criação de filho, edição de célula e mudança de situação, trava primeiro o respectivo product FOR UPDATE. Depois, se necessária, categoria FOR SHARE, tamanhos referenciados FOR SHARE ou tamanho editado FOR UPDATE, raiz de sabor ou opção editada FOR UPDATE e células em ordem de chave. Travar diretamente no modo final. Comparar version da raiz alvo. Criar produto novo exige categoria FOR SHARE antes da inserção, sem buscar produto existente para travá-lo depois. Edição de SIMPLE mantém produto → categoria → variação. Comando de categoria trava só sua raiz após unidade e ator, sem visitar produtos para escrita.

**Por que a ordem funciona.** Uma venda estabiliza todos os produtos antes de ler filhos em nova instrução. Mesmo uma célula ausente fica protegida contra criação concorrente pelo protocolo do pai. Um editor por pizza reduz paralelismo entre gestores, mas permite vendas compartilhadas e edições de outros produtos. Configurações e categorias nunca aguardam quem já as espera. Escritores não buscam a comanda. As leituras compartilhadas da unidade não serializam lojas nem comandas. Se a edição confirmar primeiro, recalcular com o estado novo ou recusar. Se o envio vencer, a edição espera e o histórico anterior permanece íntegro. Validar a ordem também nos acessos implícitos por FKs e nos testes de disputa.

### Replay, auditoria e SSE

- Manter UNIQUE por tenant, ator, operação SEND_BATCH e chave. SHA-256 do JSON canônico em UTF-8 com operation, target e body tipado, ordem fixa, UUIDs normalizados, versão, linhas, quantidade, expectativa, notas e composição completa, inclusive regra vista e ausência de borda. Preservar ordem de linhas, sabores e adicionais, pois define a apresentação. Mudança de ordem é outra intenção. Nunca incluir dados consultados, credenciais ou correlação.
- **Compatibilidade V4.** Para cada linha SIMPLE inclusive em lote misto manter exatamente os bytes de serialização de Idempotency.Payload e Batches.Line anteriores, inclusive tratamento de notes ausente. Não introduzir um campo pizza nulo na impressão antiga. Fixar vetor de teste produzido pela versão anterior e usar o formato legado nessa ramificação. Para cada linha PIZZA fixar a extensão após os campos comuns e a ordem interna sizeId, flavorIds, crustId, addonIds, expectedPricingRule, com ausências internas serializadas como null apenas no hash.
- Após disputa de reserva, reler em nova instrução e rever autorização e expiração antes do replay. Mesmo hash devolve status e corpo originais antes de revisar estado ou catálogo, inclusive após fechamento e desativação. Outro hash dá 409 IDEMPOTENCY_CONFLICT. Rollback libera a chave. Sem segunda escrita, auditoria, sinal ou recálculo em replay.
- Em audit_event registrar unidade, ator real, papel, instante, correlação de servidor, alvo e ID. Manter PRODUCT_CREATED, PRODUCT_UPDATED, PRODUCT_ACTIVATED e PRODUCT_DEACTIVATED sem preço fictício. Usar prefixos PIZZA_SIZE, PIZZA_FLAVOR e ADDON_OPTION para os respectivos alvos e mesmos sufixos de ação. Um evento por mutação efetiva. Na criação guardar estado inicial permitido e versão zero. Em edição guardar revisões e diferenças before/after de nome, categoria, destino, tipo, kind, situação, maxFlavors e productId conforme aplicável. Incluir nas mudanças de grade somente sizeId e preço anterior/novo por célula alterada, null para indisponibilidade, distinguindo 0.00. Manter SETTINGS_UPDATED do CD-003 e BATCH_SENT do CD-004 com orderId, lineCount, total e revisões no último.
- Sem auditoria em leitura, PUT sem mudança, recusa, replay ou rollback. Nunca serializar entidade inteira ou registrar corpos, observações, cliente, chaves, credenciais, hashes, cookies, tokens ou tickets em auditoria, logs ou evidências.
- Publicar um ORDER_BATCH_SENT por lote efetivo via listener AFTER_COMMIT do CD-005, somente na unidade e canais S, K e C autorizados. Campos exatos eventId, type, occurredAt, orderId, batchId e items com apenas itemId e destination por linha. Sem composição, preço ou regra. Nenhum sinal em rollback ou replay. Falha de distribuição não desfaz venda. Manter sinais de avanço, entrega e pagamento. Sem novo evento de catálogo.

## Consultas e custo

- Preservar orçamento do CD-004 para listagens simples. Em gestão paginar raízes antes de carregar grades, até uma consulta de página, uma contagem e uma leitura em lote de preços, além de autenticação e verificação do pai. Garantir mesma visão de versão e preços. No catálogo de venda usar EXISTS por produto, sem multiplicar linhas. Carregar páginas de 100 e manter busca local.
- Configuração em até quatro consultas de conjunto (regra, produtos com tamanhos, sabores com preços, opções com preços) em transação de leitura REPEATABLE READ. Custo de montagem e tráfego O(P + T + G) para P produtos, T tamanhos e G células elegíveis retornadas. Limitar IDs não limita a grade. Medir bytes, memória e latência com 50 grades densas. Evitar produto cartesiano entre sabores e opções.
- Envio com até oito leituras de conjuntos de catálogo da etapa 4 e uma de preferências, além dos custos fixos de sessão, reserva, comanda e subtotal. Filtrar pelos pares solicitados, não por todas as combinações de dois conjuntos de IDs. Com D chaves distintas, L linhas, E componentes e H itens históricos da comanda, estimar O(D log D) para ordenar chaves e O(L + E + H) para resolver com mapas e somar, além das buscas indexadas. Até 200 sabores e 1.050 opções por lote. Inserir em lotes por tabela. Não consultar por componente.
- Fila e Prontos em até três consultas cada, detalhe em até duas. Selecionar primeiro a página de itens, agregar separadamente os dois conjuntos filhos por tenant e item e juntar uma linha por item, ou trazer filhos em uma leitura conjunta com discriminador. Usar snapshot consistente para múltiplas leituras. Custo adicional linear nos filhos retornados sobre paginação e ordenação existentes. Calcular subtotal exclusivamente dos itens. Proibir join plano entre as duas coleções e SUM DISTINCT de valores monetários, que perderia linhas de igual valor.
- Reaproveitar chaves dos filhos por item e das grades por componente. Avaliar índice parcial de células ativas por (tenant_id, product_id, pizza_size_id) e índices de paginação por produto com EXPLAIN (ANALYZE, BUFFERS). Registrar cardinalidade, escrita adicional, espera e tempo de retenção de locks. Medir também caixa com muitos fechados e poucos ativos, recarga em contingência e concorrência com alteração da regra.

## Experiência em pt-BR

Reutilizar tokens, Plus Jakarta Sans, algarismos tabulares, Shell, Button, Badge, Card, Modal, Input, Select, EmptyState, Toast e SyncStatus. Reais em pt-BR, textos longos quebráveis, contraste comum ≥ 4,5:1, alvos ≥ 44 × 44 px, inputs de 16 px, status com texto além da cor. Em 360, 820 e 1280 px impedir rolagem horizontal da página. Manter exceção das faixas de filtros e categorias. Tratar carregamento, vazio e erro com nova tentativa.

### /gestao/cardapio

1. Oferecer “Simples” ou “Pizza” na criação. Mostrar preço único só em Simples. Após salvar, exibir tipo fixo, categoria, destino, situação e ação “Configurar pizza”. Distinguir “Categoria inativa” e “Cadastre um tamanho e um sabor com preço para começar a vender”. Mostrar disponibilidade após cada mudança.
2. Organizar “Tamanhos”, “Sabores” e “Bordas e adicionais”. Permitir cadastrar, editar, ativar e desativar com confirmação nominal. Tamanho inclui “Máximo de sabores” de 1 a 4. Opção escolhe tipo ao criar. Em desktop, tabela de preços por tamanho com colunas agrupadas conforme o espaço e navegação até a última. Até 800 px, cartões com campos em coluna rotulados pelo tamanho. Marcar inativos e diferenciar suspensão de exclusão do preço.
3. Orientar “Deixe em branco para indisponível” e, para opções, “0,00 é grátis”. Converter por string como no CD-003, aceitar 12, 12,5 e 1.234,50, rejeitar agrupamento inválido, sinal, escala extra e zero em sabor. Exibir alterações antes de salvar. Bloquear envio duplo, focar primeiro erro associado. Em STALE_VERSION preservar edição para comparação e oferecer recarga explícita. Em /gestao/configuracoes explicar que “Maior preço” e “Preço médio” afetam novos envios. MANAGER apenas consulta.

### /salao e sacola

- Manter busca, categorias, navegação e ajuste rápido de SIMPLE. Tocar em “Montar pizza” abre Modal `variant="sheet"` rotulado com o produto, em coluna a 360 px, conteúdo rolável e rodapé de ação visível sem cobrir campos ou foco. Carregar a configuração atual. Se indisponível, explicar e oferecer atualizar. Descartar resposta tardia de outro produto ou abertura.
- Escolher tamanho por rádio. Mostrar busca local de sabores, preços inteiros naquele tamanho, seleção por checkbox e contador “2 de 4 sabores”. Atualizar frações de todos os selecionados a cada escolha, “Inteira”, ½, ⅓ ou ¼ com texto acessível equivalente. Manter selecionados visíveis mesmo sob busca. Ao atingir o máximo, permitir desmarcar e explicar o limite. Ao trocar tamanho com escolhas, pedir confirmação para limpar sabores, borda e extras, mantendo quantidade e observação.
- Rádio “Sem borda” inicial, opções de borda e checkboxes de adicionais com preço ou “Grátis”. Indicar aplicação à pizza inteira. Quantidade 1–999 e observação até 250 caracteres. Mostrar regra traduzida, unitário e total estimado ao vivo. Habilitar “Adicionar ao carrinho” apenas com composição válida. Cada montagem gera linha própria. Nunca aplicar o ajuste rápido de uma pizza à primeira composição do produto.
- Na sacola exibir por linha nome, tamanho, frações, borda, adicionais, quantidade, observação, unitário e total. Permitir alterar quantidade e observação, remover ou substituir por nova montagem. Guardar rascunho em sessionStorage por conta, unidade e UUID da comanda. Incluir IDs, nomes vistos, composição, regra vista, expectativa e revisão, sem a grade inteira. Validar formato ao restaurar e aceitar linhas antigas de SIMPLE. Limpar no descarte, confirmação ou logout explícito. Avisar antes da saída com pendência e se o armazenamento falhar.
- Restaurar rascunho editável e tratar PRICE_CHANGED ou PRODUCT_UNAVAILABLE relendo comanda e consultando /orders/products por ids para simples e /orders/pizzas por ids para pizzas, uma chamada por conjunto não vazio. Bloquear envio durante a revisão. Exibir antes e depois de composição, regra, preço e total. Exigir reconfirmação explícita das mudanças. Se a quantidade de sabores excede o máximo vigente, marcar indisponível. Ao confirmar atualizar expectedPricingRule inclusive com unitário igual. Escolha indisponível exige remover ou remontar. Em STALE_VERSION recarregar e revisar. Nunca migrar linhas para nova ocupação, mesclar automaticamente ou reenviar após erro definitivo. Nova intenção usa nova chave.
- Antes do POST persistir separadamente a intenção congelada com alvo, corpo e chave. Em perda de resposta ou resultado incerto, inclusive após recarga, priorizar “Verificar envio” com exatamente a mesma requisição, mesmo fora dos ativos. Não editar nem reprecificar essa intenção. Só sucesso definitivo ou replay confirma envio e limpa a sacola correspondente. Reconciliar sem regredir revisões.
- Diálogos com foco inicial, contenção, teclado, Escape antes de enviar e retorno ao acionador. Anunciar falhas e sucesso definitivo sem reler toda a lista. Atualizações do CD-005 preservam sheet, filtro, foco, cursor e edição. Sinal ou heartbeat nunca confirma envio. Manter reconciliação em open e mudança pertinente, uma leitura por visão em voo, descarte de respostas antigas e intervalo de 5 s apenas em contingência visível.

### /cozinha, Prontos e /caixa

**Cartão de preparo e entrega.** Destacar “2 × Pizza da casa · Grande” em 28 px. Mostrar uma linha por sabor, por exemplo “½ Calabresa” e “½ Portuguesa”, depois “+ Borda Catupiry” e “+ Bacon extra”, inclusive escolhas gratuitas, sem valores. Destacar cada sabor e a borda e agrupar ADDON em formato compacto de alto contraste. Observação em bloco âmbar com texto escuro. Conservar identificação da mesa ou balcão, número, destino, tempo e estágio. KDS escuro de alto contraste, botão de pelo menos 60 px, filtros Todos, Cozinha e Bar, “Novo” por 10 s e som opcional por gesto, um toque por lote compatível conforme CD-005.

**Fluxo.** PENDING → IN_PROGRESS → READY no KDS, READY → DELIVERED em Prontos. Avançar a linha inteira, incrementar somente version do item. Preservar badge de Prontos e fila mesmo após quitação de balcão ou liberação excepcional da mesa. Manter um SyncStatus por estação.

**Consumo.** No salão e no caixa exibir composição congelada por linha, quantidade, unitário, total e subtotal, inclusive após edição do catálogo. Preservar pagamento manual integral e restrições de preparo do CD-004. Em invalidação relevante bloquear imediatamente a confirmação, antes da agregação de sinais. Mudança de revisão, itens, pendência, estado ou total exige nova conferência. Manter “Verificar pagamento” em resultado incerto.

## Critérios de aceite da implementação

PostgreSQL 17 real com Testcontainers, Flyway, Hibernate validate e Spring Security. Corridas em conexões independentes com barreiras e espera observável, ambas as ordens de vitória e verificação em terceira conexão. Não usar sleeps como prova. Resultados abaixo são condições de aceite a verificar.

| ID | Prova e resultado exigido |
| --- | --- |
| 01 | Instalar do zero e atualizar V4 populada com duas unidades, SIMPLE, comandas em todos os estados, itens em todos os estágios, pagamentos, auditoria e reservas confirmadas. Reiniciar. Comparar checksums V1–V4, IDs, valores, contagens, revisões, autores e instantes. Repetir envio antigo com e sem notes e obter o 201 original sem novo efeito |
| 02 | SQL direto rejeita tenant nulo, FKs entre lojas e entre produtos da mesma loja, troca de tipo, variação em PIZZA, filhos em SIMPLE, repetição de chave inclusive inativa, limites e nulidades inválidos, soma divergente, posição extra, denominador incorreto ou segunda borda. Tentar alterar cada coluna protegida, excluir e truncar históricos. Verificar avanços válidos e autores preservados |
| 03 | Exercitar todos os pares alterados no Spring e BFF com seis papéis, sessão inválida, troca pendente e IDs A↔B em rota, filtro, grade e lote. Verificar 403, 404 ou omissão em coleções conforme contrato, sem vazamento em totais. Testar Origin, headers forjados, cookie, no-store, mídia, limites em bytes, duplicatas aninhadas, UUIDs em arrays, campos extras, nulos, coerção, escala e falha de upstream |
| 04 | G cria, edita, desativa e reativa cada raiz. MANAGER não altera regra. Testar tamanho 1 e 4, rejeitar 0 e 5. Distinguir nome repetido por caixa, mesmo nome em outro kind ou produto, grade parcial com segunda página preservada, célula limpa, reativação, opção gratuita e sabor zero inválido. Categoria suspensa preserva filhos. Sem sabor elegível, pizza some da venda |
| 05 | Unitários Java e Vitest com mesmos vetores. Reproduzir 72,00 e 67,00, empate, meio centavo, terços nos dois sentidos, quartos, 1 sabor, 20 adicionais, borda e extra grátis, M e 22M × 999. Conferir base + extras, total e soma de linhas iguais. No limite acumulado aceitar o valor exato e rejeitar um centavo acima sem estouro intermediário |
| 06 | Enviar 1 e 50 linhas mistas com repetições, notas e destinos distintos. Rejeitar 0 e 51, quantidade 0 e 1000, sabor ausente, repetido ou acima do máximo, segunda borda, kind invertido, 21 adicionais, preço somente em outro tamanho e configuração em SIMPLE. Uma linha inválida deixa zero efeitos no lote inteiro |
| 07 | Disputar envio com alteração de regra inclusive com mesmo unitário, preço, remoção ou criação de célula, mudança de máximo e suspensão de categoria, produto, tamanho, sabor ou opção. Conferir estado serial íntegro ou erro previsto. Enviar produtos em ordens opostas em comandas distintas. Disputar fechamento e envio. Sem deadlock, lançamento após fechamento ou cobrança de subtotal antigo |
| 08 | Dois gestores mudam a mesma versão de cada raiz, inclusive grade contra situação. Um sucesso, um STALE_VERSION e um evento. Testar PUT idêntico, PATCH redundante e rollback de auditoria. Medir progresso de outra pizza e outra loja. Revogação vencedora bloqueia comando e replay |
| 09 | Repetir chave em paralelo, após perda de resposta e após mudança do catálogo e quitação. Mesmo resultado, um lote, um BATCH_SENT e um ORDER_BATCH_SENT somente após commit. Alterar isoladamente alvo, revisão, tamanho, sabor, ordem, borda, adicional, regra vista, preço ou nota dá IDEMPOTENCY_CONFLICT. Forçar falha após filhos e na gravação da resposta, confirmar rollback total e reutilização da chave |
| 10 | Renomear, reprecificar e desativar catálogo após envio. Conferir snapshots em consumo, KDS e Prontos até entrega. Inspecionar chaves recursivamente no Spring, BFF, HTML e quadros SSE para garantir ausência de campos financeiros operacionais. Checar isolamento, filtros, uma referência por linha dentro do único quadro do lote, auditoria por mudança e ausência de segredos |
| 11 | Playwright em 360, 820 e 1280 px com textos longos, teclado, foco, Escape e retorno. Cobrir gestão, montagem com troca de tamanho, busca, frações, edição, remoção, rascunho por identidade, recarga e reconfirmação, falha de armazenamento, resposta perdida e verificação com a mesma chave. Sinal remoto preserva edição e bloqueia confirmação obsoleta no caixa imediatamente |
| 12 | Três contextos WAITER, KITCHEN e CASHIER executam a demonstração. Conferir R$ 156,00, bloqueio de mesa pendente, preparo, Prontos, entrega e pagamento. Repetir com COUNTER quitado antes de iniciar. Mudanças em até 3 s em rede local estável, zero consultas periódicas em 15 s saudáveis, dois ciclos de 5 s com SSE interrompido e reconciliação sem toque retroativo |
| 13 | Comparar contagens SQL para 1 e 100 registros, 1 e 50 linhas, grade esparsa e densa, inclusive 50 pizzas completas com 250 caracteres por nota. Respeitar orçamentos sem N+1. Registrar planos, volumes, latência, memória, bytes, duração e espera de locks. Executar regressões CD-001–005, Maven Wrapper, lint, tipos, Vitest, builds, Playwright e CI |

## Limites e questões em aberto

- Apenas PIZZA configurável. Sem adicionais em SIMPLE, frações desiguais, extras por metade, matriz doce/salgado ou variações artificiais.
- CD-007 mantém turno, fundo, sangria, suprimento, conferência, taxa de serviço inclusive 10%, divisão por pessoas, pagamentos parciais ou mistos, troco, pagamento pelo garçom e impressão 80 mm/A4. CD-008 mantém transferência e cancelamento de item enviado. CD-009 mantém relatórios.
- V1 online em réplica única. Sem outbox, worker de publicação, Kafka, operação totalmente offline, desconto manual, cortesia, integração fiscal, TEF ou drivers de impressão.
- Ficam em aberto o volume real das grades que justificaria paginar a configuração de venda e a janela de manutenção necessária para ampliar as colunas em bases grandes. Medir antes de definir novos limites ou SLA. A retenção de idempotência e a transição de pagamentos históricos sem turno continuam pendentes, sem expurgo nem criação de turno nesta etapa.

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

Nos cadastros da loja, o lock compartilhado da unidade permite edições independentes e espera pela desativação administrativa. Em seguida, `identity` estabiliza ator e eventual conta alvo por UUID. A revisão de cadastro é distinta de `auth_version`. No produto SIMPLE, uma revisão pública protege o preço e os demais campos. A criação atômica pelo catálogo garante a presença da variação. A FK direta e a unicidade impedem órfãos e duplicatas, mas SQL externo poderia criar produto sem variação.

- Índice único parcial por `(tenant_id, table_id)` para TABLE em OPEN ou CLOSING. Abrir sob lock da mesa. Transferir com locks das mesas em ordem de ID, depois da comanda, revalidando origem e destino. Confirmar mudança, histórico e auditoria juntos.
- Serializar envio, cancelamento e pagamento por comanda, nunca por restaurante. Quando aplicável, adquirir primeiro o turno, depois a comanda e por fim os itens em ordem estável. Fechar turno sob o mesmo lock dos recebimentos. Usar revisão e transição condicional para preparo e edição de cadastro. Conflito de estado retorna 409.
- Uma `Idempotency-Key` por intenção de envio, transferência, decisão ou pagamento. BFF preserva a chave. Unicidade por tenant, autor, operação e chave. Incluir alvo e conteúdo na impressão digital da requisição. Reservar chave e persistir resultado com a operação na mesma transação. Repetição autorizada idêntica retorna o resultado original, conteúdo diferente retorna 409, rollback permite repetir. Revalidar autorização antes do replay.
- No CD-004, estabilizar unidade e ator, reservar a intenção, travar a mesa quando aplicável e depois a comanda. O envio dispensa mesa e lê conjuntos de produtos, categorias e variações nessa ordem. O caixa trava itens de mesa por UUID para conferir pendências. No balcão o subtotal é imutável sob a raiz e o caixa não espera pelo preparo. Não há turno nesta demonstração.
- Buscar preços em lote, montar projeções de mesas e fila sem N+1 e paginar históricos. Indexar por tenant e filtros de estado/data. Agregar pagamentos e itens separadamente antes de combinar totais.

### Catálogo de pizzas no CD-006

A [V5](../comanda-digital-backend/src/main/resources/db/migration/V5__pizza_catalog_and_snapshots.sql) amplia os valores de itens e congela tamanho, regra, parcelas e contagens. Chaves compostas restringem componentes à unidade e ao produto. O serviço garante a completude dos filhos na transação. A fila e Prontos agregam sabores e opções separadamente, sem selecionar preços. O consumo inclui os valores congelados e soma somente as linhas da comanda.

Em envios com pizza, depois da comanda, ler a regra com lock compartilhado. Depois estabilizar produtos, categorias, variações, tamanhos, sabores, opções e os pares de preço selecionados, por conjunto em ordem de chave. O gestor trava primeiro o produto em modo exclusivo. Esse custo serializa alterações na mesma pizza e protege a criação de células ausentes. Outras pizzas permanecem independentes. A leitura para montagem e as grades da gestão usam REPEATABLE READ. A montagem não reserva o preço.

A configuração normalizada exige quatro leituras além da autenticação e cresce com as células elegíveis. O limite de 50 produtos não limita os bytes da resposta. As estimativas no navegador usam centavos inteiros. A autoridade para disponibilidade, cálculo e limite acumulado permanece em Spring. O SSE não recebe a composição. Detalhes e critérios em [CD-006](slices/CD-006.md).

## Execução e deploy

Localmente, `iniciar.ps1` prepara API e PostgreSQL via Docker Compose e inicia Next.js pelo npm. Em produção, frontend e BFF na Vercel, API em contêiner no Railway e PostgreSQL em rede privada. Apenas o stream longo vai diretamente do navegador à API. Validar CORS, expiração, buffering e reconexão no ambiente real antes do piloto. Segredos por ambiente. CI executa testes e builds antes de qualquer publicação.

~~~~~~

## docs/DOMAIN_AND_RULES.md

~~~~~~md
# Domínio e regras do v1

## Limite operacional até o CD-006

Na [demonstração](slices/CD-004.md), garçom, gerente e proprietário podem encerrar sem consumo, com motivo auditado e sem pagamentos. Solicitar conta exige consumo. Caixa, gerente e proprietário recebem somente o valor integral, sem turno ou taxa. A preferência de recebimento pelo garçom ainda não libera pagamento. A fila continua disponível após a quitação. No [CD-005](slices/CD-005.md), avisos após commit atualizam as leituras e a consulta periódica fica como contingência. O [CD-006](slices/CD-006.md) permite enviar pizzas e itens simples no mesmo lote. As demais regras deste documento descrevem também etapas posteriores do v1.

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
| `pizza_size` | Tamanho configurável e `max_flavors` de 1 a 4 |
| `pizza_flavor_price` | Um preço por unidade, sabor e tamanho |
| `addon_option` | Tipo imutável CRUST ou ADDON, somente para PIZZA |
| `pizza_option_price` | Um preço por `(tenant_id, option_id, pizza_size_id)` para borda ou adicional de pizza |

Cada sabor ou opção controla sua grade pela própria revisão. Um preço omitido no PUT permanece intacto. Limpar a célula preserva o último valor inativo. Uma pizza ativa exige categoria ativa e ao menos um tamanho ativo com sabor ativo e preço disponível para entrar na venda. Validar vínculos com o produto e unidade. Ausência de preço para o tamanho torna a opção indisponível. Zero explícito indica gratuidade. Não usar preço de outro tamanho como fallback.

De 1 a `max_flavors` sabores distintos em frações iguais, mistura livre entre categorias. Até uma borda e 20 adicionais distintos sobre a pizza inteira. HIGHEST_PRICE usa o maior preço dos sabores no tamanho escolhido. AVERAGE_PRICE divide a soma exata por N e arredonda uma vez em centavos com HALF_UP. Somar borda e adicionais do tamanho uma vez por pizza, fora da média. Exemplo com sabores de R$ 50 e R$ 60, borda de R$ 8 e adicional de R$ 4 resulta em R$ 72 pelo maior ou R$ 67 pela média.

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
| [CD-006](slices/CD-006.md) | Montar pizza com tamanhos, sabores, políticas de preço, borda e adicionais por tamanho. Conferir composição no KDS e consumo |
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
- Na comanda aberta, iniciar no cardápio. Manter busca, categorias e sacola ao alcance durante a rolagem. O ajuste rápido altera a primeira linha de um produto simples. Para pizza, abrir o montador em sheet com rodapé visível, seleção por tamanho e frações iguais. Cada montagem cria uma linha independente. A ação + obs cria outra linha, editável na sacola. Na aba Comanda, mostrar o consumo confirmado e as ações compatíveis com o estado.
- Caixa com painéis roláveis independentes a partir de 768 px. Exigir escolha de pagamento por rádio e confirmação do valor exato. Mostrar exceção apenas ao gestor autorizado quando aplicável.
- Cozinha em tela escura, com identificação, destino, tempo, observações e estágio. Usar produto de 28 px e botão de pelo menos 60 px. Manter dados financeiros fora do KDS e de Prontos. Exibir uma linha por sabor com a fração, borda destacada e adicionais agrupados com quebra de linha.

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

O catálogo carrega produtos e categorias em páginas de 100 ao abrir e atualizar. Agrupar por categoria em memória custa O(P + C) para P produtos e C categorias. A busca local evita uma requisição por tecla. A sacola revalida até 50 linhas com uma consulta por tipo de produto presente. O caixa carrega todas as páginas de ativos para buscar localmente. Esse custo cresce com o volume ativo a cada ciclo e a paginação pode mudar entre leituras. Medir o volume antes de ampliar o uso.

Conferir em 360, 820 e 1280 px com textos extensos, teclado, Escape e retorno de foco. Exercitar rede interrompida, reconfirmação de preço, mudança de revisão e retomada após recarga. Preservar o bloqueio de confirmação desatualizada. Executar lint, tipos, Vitest, build e a jornada Playwright do repositório.

~~~~~~

## .github/workflows/ci.yml

~~~~~~yml
name: CD-006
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

## comanda-digital-backend/src/test/resources/pizza.csv

~~~~~~csv
HIGHEST_PRICE,50.00 60.00,8.00 4.00,2,72.00,144.00
AVERAGE_PRICE,50.00 60.00,8.00 4.00,1,67.00,67.00
AVERAGE_PRICE,10.00 10.01,0.00 2.00,3,12.01,36.03
AVERAGE_PRICE,10.00 10.00 10.01,,1,10.00,10.00
AVERAGE_PRICE,10.00 10.01 10.01,,1,10.01,10.01
AVERAGE_PRICE,1.00 1.00 1.01 1.01,,1,1.01,1.01
HIGHEST_PRICE,1.00 1.00,0.00,1,1.00,1.00
HIGHEST_PRICE,999999999999.99,999999999999.99 999999999999.99 999999999999.99 999999999999.99 999999999999.99 999999999999.99 999999999999.99 999999999999.99 999999999999.99 999999999999.99 999999999999.99 999999999999.99 999999999999.99 999999999999.99 999999999999.99 999999999999.99 999999999999.99 999999999999.99 999999999999.99 999999999999.99 999999999999.99,999,21999999999999.78,21977999999999780.22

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

## comanda-digital-backend/src/main/java/br/com/comanda/catalog/CatalogBody.java

~~~~~~java
package br.com.comanda.catalog;

import br.com.comanda.shared.*;
import java.io.*;
import java.lang.reflect.Type;
import org.springframework.core.MethodParameter;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;
import tools.jackson.databind.ObjectMapper;

@ControllerAdvice(basePackageClasses=Products.class)
class CatalogBody extends RequestBodyAdviceAdapter {
    private final ObjectMapper mapper;
    CatalogBody(ObjectMapper mapper) { this.mapper=mapper; }

    public boolean supports(MethodParameter p, Type type, Class<? extends HttpMessageConverter<?>> converter) {
        return true;
    }

    public HttpInputMessage beforeBodyRead(HttpInputMessage input, MethodParameter p, Type type,
                                           Class<? extends HttpMessageConverter<?>> converter) throws IOException {
        byte[] bytes=input.getBody().readNBytes(16385);
        if (bytes.length>16384) throw new ApiFailure(413,"PAYLOAD_TOO_LARGE","Envie menos dados.");
        try {
            var raw=java.nio.charset.StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes));
            Idempotency.validate(mapper.readTree(raw.toString()));
        } catch (tools.jackson.core.JacksonException | java.nio.charset.CharacterCodingException e) {
            throw ApiFailure.invalid("request");
        }
        return new HttpInputMessage() {
            public HttpHeaders getHeaders() { return input.getHeaders(); }
            public InputStream getBody() { return new ByteArrayInputStream(bytes); }
        };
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
                select p.id,p.category_id as "categoryId",p.name,p.type,p.destination,cast(v.price as text) as price
                """;
        String from="""
                from product p join category c on c.tenant_id=p.tenant_id and c.id=p.category_id
                left join product_variant v on v.tenant_id=p.tenant_id and v.product_id=p.id
                where p.tenant_id=:tenant and p.active and c.active and (v.id is not null or exists (
                    select 1 from pizza_size s join pizza_flavor_price g on g.tenant_id=s.tenant_id and g.pizza_size_id=s.id
                    join pizza_flavor f on f.tenant_id=g.tenant_id and f.id=g.flavor_id
                    where s.tenant_id=p.tenant_id and s.product_id=p.id and s.active and f.active and g.active))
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

## comanda-digital-backend/src/main/java/br/com/comanda/catalog/PizzaManagement.java

~~~~~~java
package br.com.comanda.catalog;

import br.com.comanda.audit.Audit;
import br.com.comanda.identity.Account;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.*;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.*;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/products/{product}/{resource:sizes|flavors|options}")
class PizzaManagement {
    private final StoreCommands commands;
    private final NamedParameterJdbcTemplate db;
    PizzaManagement(StoreCommands commands,NamedParameterJdbcTemplate db) {
        this.commands=commands;
        this.db=db;
    }

    enum Root {
        SIZE("pizza_size",",max_flavors as \"maxFlavors\""),
        FLAVOR("pizza_flavor",""), OPTION("addon_option",",kind");
        final String table,extra,key,grid;
        Root(String table,String extra) {
            this.table=table;
            this.extra=extra;
            key=name().toLowerCase(Locale.ROOT);
            grid="pizza_"+key+"_price";
        }
    }
    record Cell(String sizeId,String price,Boolean unavailable) {}
    record Input(String name,Integer maxFlavors,String kind,List<Cell> prices,Long version) {
        Map<UUID,String> validate(Root root,boolean create) {
            if (name==null || create!=(version==null) || !create && (version<0 || version>9007199254740991L))
                throw ApiFailure.invalid("request");
            text(name,"name",150);
            if ((root==Root.SIZE)!=(maxFlavors!=null) || maxFlavors!=null && (maxFlavors<1 || maxFlavors>4))
                throw ApiFailure.invalid("maxFlavors");
            if ((root==Root.OPTION && create)!=(kind!=null) || kind!=null && !kind.matches("CRUST|ADDON"))
                throw ApiFailure.invalid("kind");
            var changes=new TreeMap<UUID,String>(Comparator.comparing(UUID::toString));
            if ((root==Root.SIZE)!=(prices==null) || prices!=null && prices.size()>100) throw ApiFailure.invalid("prices");
            if (prices!=null) for (var cell:prices) {
                if (cell.sizeId==null || (cell.price==null)==(cell.unavailable==null)
                        || cell.unavailable!=null && (create || !cell.unavailable)) throw ApiFailure.invalid("prices");
                UUID size=uuid(cell.sizeId,"sizeId");
                if (changes.containsKey(size)) throw ApiFailure.invalid("prices");
                if (cell.price!=null && !(root==Root.OPTION && cell.price.equals("0.00"))) decimal(cell.price,false);
                changes.put(size,cell.price);
            }
            return changes;
        }
    }

    record Scope(Root root,UUID tenant,UUID product) {
        Map<String,Object> params() { return new HashMap<>(Map.of("tenant",tenant,"product",product)); }
    }
    private static Scope scope(Account actor,Map<String,String> path) {
        UUID product=uuid(path.get("product"));
        return new Scope(Root.valueOf(path.get("resource").replaceFirst("s$","").toUpperCase(Locale.ROOT)),actor.tenantId(),product);
    }

    private void requireParent(Scope scope,boolean lock) {
        if (db.queryForList("select id from product where tenant_id=:tenant and id=:product and type='PIZZA'"+
                (lock?" for update":""),scope.params()).isEmpty()) throw ApiFailure.missing();
    }
    private static final String WHERE=" where tenant_id=:tenant and product_id=:product";
    private String select(Root root) {
        return """
                select id,name,active,version,product_id as "productId",created_at as "createdAt",updated_at as "updatedAt"
                """+root.extra+" from "+root.table+WHERE;
    }
    record Price(UUID sizeId,String price) {}
    private void prices(Scope s,List<Map<String,Object>> rows) {
        if (s.root==Root.SIZE || rows.isEmpty()) return;
        var byId=new HashMap<UUID,List<Price>>();
        for (var row:rows) {
            var list=new ArrayList<Price>();
            byId.put((UUID)row.get("id"),list);
            row.put("prices",list);
        }
        var params=s.params();
        params.put("ids",byId.keySet());
        String key=s.root.key+"_id";
        for (var row:db.queryForList("select "+key+",pizza_size_id,cast(price as text) as price from "+s.root.grid+
                WHERE+" and active and "+key+" in (:ids) order by pizza_size_id",params))
            byId.get(row.get(key)).add(new Price((UUID)row.get("pizza_size_id"),(String)row.get("price")));
    }
    private Map<String,Object> one(Scope s,UUID id,boolean lock) {
        var params=s.params();
        params.put("id",id);
        var rows=new Listing(db,params,0,1).rows(select(s.root)+" and id=:id"+(lock?" for update":""));
        if (rows.isEmpty()) throw ApiFailure.missing();
        prices(s,rows);
        return rows.getFirst();
    }

    @GetMapping
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object list(@AuthenticationPrincipal Account actor,@PathVariable Map<String,String> path,
                       @RequestParam MultiValueMap<String,String> query) {
        var page=Listing.parse(db,actor.tenantId(),query,"active");
        var s=scope(actor,path);
        requireParent(s,false);
        page.params().put("product",s.product);
        String filter=page.filter("active","true|false","cast(active as text)");
        var rows=page.rows(select(s.root)+filter+" order by name,id limit :size offset :offset");
        prices(s,rows);
        return page.page(rows,db.queryForObject("select count(*) from "+s.root.table+WHERE+filter,page.params(),Long.class));
    }
    @GetMapping("/{id}")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object detail(@AuthenticationPrincipal Account actor,@PathVariable Map<String,String> path,
                         @RequestParam Map<String,String> query) {
        noQuery(query);
        var s=scope(actor,path);
        UUID id=uuid(path.get("id"));
        requireParent(s,false);
        return one(s,id,false);
    }

    @PostMapping(consumes="application/json")
    @ResponseStatus(HttpStatus.CREATED)
    Object create(@AuthenticationPrincipal Account actor,@PathVariable Map<String,String> path,
                  @RequestParam Map<String,String> query,@RequestBody Input input) {
        noQuery(query);
        return save(actor,path,input,null);
    }
    @PutMapping(value="/{id}",consumes="application/json")
    Object edit(@AuthenticationPrincipal Account actor,@PathVariable Map<String,String> path,
                @RequestParam Map<String,String> query,@RequestBody Input input) {
        noQuery(query);
        return save(actor,path,input,null);
    }
    @PatchMapping(value="/{id}/status",consumes="application/json")
    Object status(@AuthenticationPrincipal Account actor,@PathVariable Map<String,String> path,
                  @RequestParam Map<String,String> query,@RequestBody @Valid StoreCollection.Status status) {
        noQuery(query);
        return save(actor,path,null,status);
    }

    private Object save(Account actor,Map<String,String> path,Input input,StoreCollection.Status status) {
        boolean create=!path.containsKey("id");
        UUID id=create?UUID.randomUUID():uuid(path.get("id"));
        var s=scope(actor,path);
        Root root=s.root;
        var cells=input==null?new HashMap<UUID,String>():input.validate(root,create);
        return commands.write(actor,null,()->{
            requireParent(s,true);
            var p=s.params();
            p.put("id",id);
            if (!cells.isEmpty()) {
                p.put("sizes",cells.keySet());
                if (db.queryForList("select id from pizza_size"+WHERE+" and id in (:sizes) order by id for share",p)
                        .size()!=cells.size()) throw ApiFailure.missing();
            }
            Map<String,Object> before=create?Map.of():one(s,id,true);
            if (!create) StoreCommands.check((Long)before.get("version"),status==null?input.version:status.version());
            var old=new HashMap<UUID,String>();
            if (before.get("prices") instanceof List<?> prices)
                for (var value:prices) { var price=(Price)value; old.put(price.sizeId,price.price); }
            cells.entrySet().removeIf(e->Objects.equals(old.get(e.getKey()),e.getValue()));
            String action;
            String update="update "+root.table+" set version=version+1,updated_at=clock_timestamp(),";
            if (status!=null) {
                if (status.active().equals(before.get("active")))
                    throw new ApiFailure(409,"INVALID_TRANSITION","Cadastro já está nessa situação.");
                p.put("active",status.active());
                db.update(update+"active=:active"+WHERE+" and id=:id",p);
                action=status.active()?"ACTIVATED":"DEACTIVATED";
            } else {
                p.put("name",input.name);
                p.put("max",input.maxFlavors);
                p.put("kind",input.kind);
                if (create) {
                    String extra=switch(root) { case SIZE -> ",max_flavors"; case OPTION -> ",kind"; default -> ""; };
                    String value=switch(root) { case SIZE -> ",:max"; case OPTION -> ",:kind"; default -> ""; };
                    db.update("insert into "+root.table+"(tenant_id,product_id,id,name"+extra+
                            ") values (:tenant,:product,:id,:name"+value+")",p);
                    action="CREATED";
                } else {
                    if (cells.isEmpty() && input.name.equals(before.get("name")) &&
                            Objects.equals(input.maxFlavors,before.get("maxFlavors"))) return before;
                    db.update(update+"name=:name"+(root==Root.SIZE?",max_flavors=:max":"")+WHERE+" and id=:id",p);
                    action="UPDATED";
                }
            }
            var diff=new LinkedHashMap<String,Object>();
            if (!cells.isEmpty()) apply(s,id,cells,old,diff);
            var after=one(s,id,false);
            for (String field:List.of("productId","name","kind","maxFlavors","version","active"))
                if (!Objects.equals(before.get(field),after.get(field)))
                    diff.put(field,create?after.get(field):Map.of("before",before.get(field),"after",after.get(field)));
            String type=root.table.toUpperCase(Locale.ROOT);
            commands.audit().record(new Audit.Command(actor.id(),actor.role(),UUID.randomUUID()),s.tenant,type,id,type+"_"+action,diff);
            return after;
        });
    }
    record Change(UUID sizeId,String before,String after) {}
    private void apply(Scope s,UUID id,Map<UUID,String> cells,Map<UUID,String> old,Map<String,Object> diff) {
        var changes=new ArrayList<Change>();
        var rows=new ArrayList<Object[]>();
        cells.forEach((size,value)->{
            changes.add(new Change(size,old.get(size),value));
            rows.add(new Object[]{s.tenant,s.product,id,size,new BigDecimal(value==null?old.get(size):value),value!=null});
        });
        diff.put("prices",changes);
        String key=s.root.key+"_id";
        commands.jdbc().batchUpdate("insert into "+s.root.grid+"(tenant_id,product_id,"+key+
                ",pizza_size_id,price,active) values (?,?,?,?,?,?) on conflict (tenant_id,"+key+
                ",pizza_size_id) do update set active=excluded.active,price=excluded.price",rows);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/catalog/PizzaMenu.java

~~~~~~java
package br.com.comanda.catalog;

import br.com.comanda.identity.Account;
import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.*;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

@RestController
class PizzaMenu {
    private final NamedParameterJdbcTemplate db;
    private final PizzaRule rules;
    PizzaMenu(NamedParameterJdbcTemplate db,PizzaRule rules) { this.db=db; this.rules=rules; }

    record Size(UUID sizeId,String name,int maxFlavors) {}
    record Price(UUID sizeId,String price) {}
    record Flavor(UUID flavorId,String name,List<Price> prices) {}
    record Option(UUID optionId,String kind,String name,List<Price> prices) {}
    record Pizza(UUID productId,String name,String destination,List<Size> sizes,List<Flavor> flavors,List<Option> options) {}

    @GetMapping("/orders/pizzas")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object menu(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        if (query.size()!=1 || !query.containsKey("ids") || query.get("ids").size()!=1) throw ApiFailure.invalid("ids");
        var ids=new HashSet<UUID>();
        for (String value:query.getFirst("ids").split(",",-1))
            if (!ids.add(StoreInput.uuid(value,"ids")) || ids.size()>50) throw ApiFailure.invalid("ids");
        var params=new HashMap<String,Object>();
        params.put("tenant",actor.tenantId());
        params.put("ids",ids);
        String rule=rules.read(actor.tenantId(),false);
        var products=new LinkedHashMap<UUID,Pizza>();
        var sizes=new HashSet<UUID>();
        for (var row:db.queryForList("""
                select p.id,p.name,p.destination,s.id as size,s.name as label,s.max_flavors
                from product p join category c on c.tenant_id=p.tenant_id and c.id=p.category_id
                join pizza_size s on s.tenant_id=p.tenant_id and s.product_id=p.id
                where p.tenant_id=:tenant and p.id in (:ids) and p.active and c.active and s.active
                  and exists (select 1 from pizza_flavor_price g join pizza_flavor f
                    on f.tenant_id=g.tenant_id and f.id=g.flavor_id
                    where g.tenant_id=s.tenant_id and g.product_id=p.id and g.pizza_size_id=s.id and f.active and g.active)
                order by p.name,p.id,s.name,s.id
                """,params)) {
            var product=products.computeIfAbsent((UUID)row.get("id"),id->new Pizza(id,(String)row.get("name"),
                    (String)row.get("destination"),new ArrayList<>(),new ArrayList<>(),new ArrayList<>()));
            UUID size=(UUID)row.get("size");
            sizes.add(size);
            product.sizes.add(new Size(size,(String)row.get("label"),(int)row.get("max_flavors")));
        }
        if (!sizes.isEmpty()) {
            params.put("sizes",sizes.toArray(UUID[]::new));
            components(params,products,true);
            components(params,products,false);
        }
        return Map.of("pizzaPricingRule",rule,"items",products.values());
    }

    private void components(Map<String,Object> params,Map<UUID,Pizza> products,boolean flavors) {
        String key=flavors?"flavor":"option";
        String root=flavors?"pizza_flavor":"addon_option";
        var prices=new HashMap<UUID,List<Price>>();
        db.query("""
                select r.product_id,r.id,r.name,%s g.pizza_size_id,g.price
                from %s r join pizza_%s_price g on g.tenant_id=r.tenant_id and g.%s_id=r.id
                where r.tenant_id=:tenant and r.product_id in (:ids) and g.pizza_size_id=any(:sizes)
                  and r.active and g.active order by r.name,r.id,g.pizza_size_id
                """.formatted(flavors?"":"r.kind,",root,key,key),params,rs->{
            var product=products.get(rs.getObject("product_id",UUID.class));
            UUID id=rs.getObject("id",UUID.class);
            var list=prices.get(id);
            if (list==null) {
                list=new ArrayList<>();
                prices.put(id,list);
                if (flavors) product.flavors.add(new Flavor(id,rs.getString("name"),list));
                else product.options.add(new Option(id,rs.getString("kind"),rs.getString("name"),list));
            }
            list.add(new Price(rs.getObject("pizza_size_id",UUID.class),rs.getString("price")));
        });
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/catalog/PizzaPricing.java

~~~~~~java
package br.com.comanda.catalog;

import br.com.comanda.shared.ApiFailure;
import java.math.*;
import java.util.*;

public final class PizzaPricing {
    private PizzaPricing() {}
    @com.fasterxml.jackson.annotation.JsonPropertyOrder({"sizeId","flavorIds","crustId","addonIds","expectedPricingRule"})
    public record Choice(UUID sizeId,List<UUID> flavorIds,UUID crustId,List<UUID> addonIds,String expectedPricingRule) {
        public void validate() {
            if (sizeId==null || flavorIds==null || flavorIds.isEmpty() || flavorIds.size()>4 ||
                    addonIds==null || addonIds.size()>20 || new HashSet<>(flavorIds).size()!=flavorIds.size() ||
                    new HashSet<>(addonIds).size()!=addonIds.size() || crustId!=null && addonIds.contains(crustId) ||
                    expectedPricingRule==null || !expectedPricingRule.matches("HIGHEST_PRICE|AVERAGE_PRICE"))
                throw ApiFailure.invalid("pizza");
        }
        List<UUID> options() {
            var ids=new ArrayList<UUID>();
            if (crustId!=null) ids.add(crustId);
            ids.addAll(addonIds);
            return ids;
        }
    }
    public record Part(UUID id,String name,String kind,BigDecimal price) {}
    public record Quote(String sizeName,String rule,List<Part> flavors,List<Part> options,BigDecimal base,BigDecimal extras) {
        public BigDecimal unit() { return base.add(extras); }
    }
    public static Quote calculate(String sizeName,int max,String rule,List<Part> flavors,List<Part> options) {
        if (flavors.isEmpty() || flavors.size()>max) throw Sales.unavailable();
        var prices=flavors.stream().map(Part::price);
        var base=switch(rule) {
            case "HIGHEST_PRICE" -> prices.max(BigDecimal::compareTo).orElseThrow();
            case "AVERAGE_PRICE" -> prices.reduce(BigDecimal.ZERO,BigDecimal::add)
                    .divide(BigDecimal.valueOf(flavors.size()),2,RoundingMode.HALF_UP);
            default -> throw new IllegalArgumentException();
        };
        var extras=options.stream().map(Part::price).reduce(new BigDecimal("0.00"),BigDecimal::add);
        return new Quote(sizeName,rule,List.copyOf(flavors),List.copyOf(options),base,extras);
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
                  String price, @Pattern(regexp="SIMPLE|PIZZA") String type) {}
    record Update(@NotNull String categoryId, @NotNull String name, @NotNull @Pattern(regexp="BAR|KITCHEN") String destination,
                  String price, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) implements Edit {}

    Products(StoreCommands commands) {
        super(commands,"product","""
                r.name,r.type,r.destination,r.created_at as "createdAt",r.updated_at as "updatedAt",
                c.id as "categoryId",c.name as "categoryName",c.active as "categoryActive",
                v.price::text as price,(r.active and c.active and (v.id is not null or exists (
                    select 1 from pizza_size s join pizza_flavor_price g on g.tenant_id=s.tenant_id and g.pizza_size_id=s.id
                    join pizza_flavor f on f.tenant_id=g.tenant_id and f.id=g.flavor_id
                    where s.tenant_id=r.tenant_id and s.product_id=r.id and s.active and f.active and g.active))) as available
                ""","""
                join category c on (c.tenant_id,c.id)=(r.tenant_id,r.category_id)
                left join product_variant v on (v.tenant_id,v.product_id)=(r.tenant_id,r.id)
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
        if (price!=null) decimal(price,false);
        uuid(categoryId,"categoryId");
    }

    protected void validateCreate(Create input) {
        if ("PIZZA".equals(input.type)!=(input.price==null)) throw ApiFailure.invalid("price");
        validate(input.name,input.price,input.categoryId); }
    protected void validateUpdate(Update input) { validate(input.name,input.price,input.categoryId); }

    protected void insert(UUID tenant, UUID id, Create input, String ignored) {
        UUID category=UUID.fromString(input.categoryId);
        requireActive(lock(tenant,category).get("active"));
        commands.jdbc().update("""
                insert into product (tenant_id,id,category_id,name,type,destination) values (?,?,?,?,?,?)
                """,tenant,id,category,input.name,input.type==null?"SIMPLE":input.type,input.destination);
        if (input.price==null) return;
        commands.jdbc().update("insert into product_variant (tenant_id,id,product_id,price) values (?,?,?,?)",
                tenant,UUID.randomUUID(),id,new BigDecimal(input.price));
    }

    protected void references(UUID tenant, Update input, Map<String,Object> row, Boolean active) {
        if (input!=null && "PIZZA".equals(row.get("type"))!=(input.price==null)) throw ApiFailure.invalid("price");
        UUID category=input==null ? (UUID)row.get("categoryId") : UUID.fromString(input.categoryId);
        var target=lock(tenant,category);
        if (category.equals(row.get("categoryId"))) {
            row.put("categoryName",target.get("name"));
            row.put("categoryActive",target.get("active"));
            if (!(boolean)target.get("active")) row.put("available",false);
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
        return input.name.equals(row.get("name")) && Objects.equals(input.price,row.get("price"))
                && input.destination.equals(row.get("destination")) && input.categoryId.equalsIgnoreCase(row.get("categoryId").toString());
    }

    protected void update(UUID tenant, UUID id, Update input, Map<String,Object> row) {
        commands.jdbc().update("""
                update product set name=?,category_id=?,destination=?,version=version+1,updated_at=clock_timestamp()
                where tenant_id=? and id=?
                """,input.name,UUID.fromString(input.categoryId),input.destination,tenant,id);
        if (!Objects.equals(input.price,row.get("price")))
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
import br.com.comanda.catalog.PizzaPricing.*;
import br.com.comanda.tenant.PizzaRule;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public record Sales(NamedParameterJdbcTemplate db,PizzaRule rules) {
    public record Product(String name,String destination,UUID variant,BigDecimal price) {}

    public record Request(UUID productId,Choice pizza) {}
    public record Resolved(Product product,Quote quote) {}
    private record Pair(UUID part,UUID size) {}

    public List<Resolved> lock(UUID tenant,List<Request> requests) {
        var ids=new HashSet<UUID>();
        var sizes=new HashSet<UUID>();
        var flavors=new HashSet<UUID>();
        var options=new HashSet<UUID>();
        var flavorCells=new HashSet<Pair>();
        var optionCells=new HashSet<Pair>();
        for (var request:requests) {
            ids.add(request.productId);
            var pizza=request.pizza;
            if (pizza==null) continue;
            sizes.add(pizza.sizeId());
            flavors.addAll(pizza.flavorIds());
            options.addAll(pizza.options());
            pizza.flavorIds().forEach(id->flavorCells.add(new Pair(id,pizza.sizeId())));
            pizza.options().forEach(id->optionCells.add(new Pair(id,pizza.sizeId())));
        }
        String rule=sizes.isEmpty()?null:rules.read(tenant,true);
        var params=Map.of("tenant",tenant,"ids",ids);
        var rows=db.queryForList("""
                select id,category_id,name,destination,active,type from product
                where tenant_id=:tenant and id in (:ids) order by id for share
                """,params);
        if (rows.size()!=ids.size()) throw ApiFailure.missing();
        var categories=new HashSet<UUID>();
        for (var row:rows) {
            if (!Boolean.TRUE.equals(row.get("active"))) throw unavailable();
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
            if (variant==null) {
                if ("SIMPLE".equals(row.get("type"))) throw unavailable();
                products.put(id,new Product((String)row.get("name"),(String)row.get("destination"),null,null));
                continue;
            }
            products.put(id,new Product((String)row.get("name"),(String)row.get("destination"),
                    (UUID)variant.get("id"),(BigDecimal)variant.get("price")));
        }
        for (var request:requests) {
            var product=products.get(request.productId);
            if ((request.pizza==null)!=(product.variant!=null)) throw ApiFailure.invalid("pizza");
        }
        var sizeRows=roots(tenant,"pizza_size",sizes);
        var flavorRows=roots(tenant,"pizza_flavor",flavors);
        var optionRows=roots(tenant,"addon_option",options);
        var flavorPrices=prices(tenant,"flavor",flavorCells);
        var optionPrices=prices(tenant,"option",optionCells);
        var result=new ArrayList<Resolved>();
        for (var request:requests) {
            var product=products.get(request.productId);
            var choice=request.pizza;
            if (choice==null) {
                result.add(new Resolved(product,null));
                continue;
            }
            var size=local(sizeRows.get(choice.sizeId()),request.productId);
            var selected=choice.flavorIds().stream().map(id->part(request,id,null,flavorRows,flavorPrices)).toList();
            var extras=choice.options().stream().map(id->part(request,id,id.equals(choice.crustId())?"CRUST":"ADDON",
                    optionRows,optionPrices)).toList();
            result.add(new Resolved(product,PizzaPricing.calculate((String)size.get("name"),(int)size.get("max_flavors"),
                    rule,selected,extras)));
        }
        return result;
    }

    private Map<UUID,Map<String,Object>> roots(UUID tenant,String table,Set<UUID> ids) {
        var result=new HashMap<UUID,Map<String,Object>>();
        if (!ids.isEmpty()) db.queryForList("select * from "+table+
                " where tenant_id=:tenant and id in (:ids) order by id for share",Map.of("tenant",tenant,"ids",ids))
                .forEach(row->result.put((UUID)row.get("id"),row));
        if (ids.size()!=result.size()) throw ApiFailure.missing();
        return result;
    }

    private Map<Pair,BigDecimal> prices(UUID tenant,String key,Set<Pair> pairs) {
        var result=new HashMap<Pair,BigDecimal>();
        if (pairs.isEmpty()) return result;
        var values=pairs.stream().map(p->new Object[]{p.part,p.size}).toList();
        for (var row:db.queryForList("select "+key+"_id as part,pizza_size_id,price,active from pizza_"+key+
                "_price where tenant_id=:tenant and ("+key+"_id,pizza_size_id) in (:pairs) order by 1,2 for share",
                Map.of("tenant",tenant,"pairs",values)))
            if ((boolean)row.get("active"))
                result.put(new Pair((UUID)row.get("part"),(UUID)row.get("pizza_size_id")),(BigDecimal)row.get("price"));
        return result;
    }

    private static Map<String,Object> local(Map<String,Object> row,UUID product) {
        if (!product.equals(row.get("product_id"))) throw ApiFailure.missing();
        if (!(boolean)row.get("active")) throw unavailable();
        return row;
    }

    private static Part part(Request request,UUID id,String kind,Map<UUID,Map<String,Object>> rows,Map<Pair,BigDecimal> prices) {
        var row=local(rows.get(id),request.productId);
        if (!Objects.equals(kind,row.get("kind"))) throw ApiFailure.invalid("kind");
        var price=prices.get(new Pair(id,request.pizza.sizeId()));
        if (price==null) throw unavailable();
        return new Part(id,(String)row.get("name"),kind,price);
    }

    static ApiFailure unavailable() {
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
            "/orders(?:/(?:tables|categories|products|pizzas|ready-items|"+UUID_PATH+"(?:/(?:closing|reopen|cancel|batches|payments))?|items/"+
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
                        .requestMatchers(HttpMethod.GET,"/store/products/{product}/{child:sizes|flavors|options}",
                                "/store/products/{product}/{child:sizes|flavors|options}/{id}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.POST,"/store/products/{product}/{child:sizes|flavors|options}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.PUT,"/store/products/{product}/{child:sizes|flavors|options}/{id}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.PATCH,"/store/products/{product}/{child:sizes|flavors|options}/{id}/status").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.PUT, "/store/settings").hasRole("OWNER")
                        .requestMatchers(HttpMethod.GET, "/store/settings", "/store/{resource:team|tables|categories|products}",
                                "/store/{resource:team|tables|categories|products}/{id}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.POST, "/store/{resource:team|tables|categories|products}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.PUT, "/store/{resource:team|tables|categories|products}/{id}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.PATCH, "/store/{resource:team|tables|categories|products}/{id}/status").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.GET,"/orders/tables","/orders/categories","/orders/products","/orders/pizzas","/orders/ready-items")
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
record Kitchen(Commands commands,Items items,NamedParameterJdbcTemplate db,tools.jackson.databind.ObjectMapper mapper) {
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
        String select="""
                select o.id as "orderId",o.number,o.service_type as "serviceType",t.label as "tableLabel",
                o.customer_label as "customerLabel",b.id as "batchId",i.id as "itemId",i.product_name_snapshot as "productName",
                i.item_type as "itemType",
                case when i.item_type='PIZZA' then cast(json_build_object('sizeName',i.size_name_snapshot,
                    'flavors',(select json_agg(json_build_object('name',f.flavor_name_snapshot,
                        'fractionNumerator',f.fraction_numerator,'fractionDenominator',f.fraction_denominator)
                        order by f.position) from order_item_flavor f where f.tenant_id=i.tenant_id and f.order_item_id=i.id),
                    'options',coalesce((select json_agg(json_build_object('kind',a.option_kind_snapshot,'name',a.option_name_snapshot)
                        order by a.position) from order_item_addon a where a.tenant_id=i.tenant_id and a.order_item_id=i.id),'[]'))
                    as text) end as pizza,
                i.quantity,i.destination_snapshot as destination,i.notes,b.sent_at as "sentAt",i.started_at as "startedAt",
                i.ready_at as "readyAt",i.production_status as "productionStatus",i.version
                """;
        String from="""
                from order_item i join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                join customer_order o on o.tenant_id=b.tenant_id and o.id=b.order_id
                left join dining_table t on t.tenant_id=o.tenant_id and t.id=o.table_id
                where i.tenant_id=:tenant and
                """+filter;
        var rows=page.rows(select+from+" order by "+order+" limit :size offset :offset");
        rows.forEach(row->row.computeIfPresent("pizza",(k,v)->mapper.readTree((String)v)));
        rows.forEach(row->row.remove("pizza",null));
        return page.page(rows,db.queryForObject("select count(*) "+from,page.params(),Long.class));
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
import br.com.comanda.catalog.PizzaPricing.Choice;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.stereotype.Service;

@Service
record Batches(Orders orders, Sales sales) {
    record Line(UUID productId,Integer quantity,String expectedUnitPrice,String notes,
                @JsonInclude(JsonInclude.Include.NON_NULL) Choice pizza) {
        Line(UUID id,Integer quantity,String price,String notes) { this(id,quantity,price,notes,null); }
    }
    record Batch(Long version,List<Line> items) {
        void validate() {
            Commands.revision(version);
            if (items==null || items.isEmpty() || items.size()>50) throw ApiFailure.invalid("items");
            for (var line:items) {
                if (line.productId==null || line.quantity==null || line.quantity<1 || line.quantity>999 ||
                        line.expectedUnitPrice==null) throw ApiFailure.invalid("items");
                if (line.pizza==null) StoreInput.decimal(line.expectedUnitPrice,false);
                else {
                    line.pizza.validate();
                    if (!line.expectedUnitPrice.matches("(0|[1-9][0-9]{0,13})[.][0-9]{2}") ||
                            line.expectedUnitPrice.equals("0.00") ||
                            new BigDecimal(line.expectedUnitPrice).compareTo(new BigDecimal("21999999999999.78"))>0)
                        throw ApiFailure.invalid("expectedUnitPrice");
                }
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
        var products=sales.lock(tenant,batch.items.stream().map(l->new Sales.Request(l.productId,l.pizza)).toList());
        var lines=new ArrayList<br.com.comanda.shared.Signal.Line>();
        var ids=new ArrayList<UUID>();
        var rows=new ArrayList<Object[]>();
        var flavors=new ArrayList<Object[]>();
        var options=new ArrayList<Object[]>();
        var amount=BigDecimal.ZERO;
        for (var line:batch.items) {
            var resolved=products.get(ids.size());
            var product=resolved.product();
            var pizza=resolved.quote();
            var price=pizza==null?product.price():pizza.unit();
            if (pizza!=null && !pizza.rule().equals(line.pizza.expectedPricingRule()))
                throw new ApiFailure(409,"PRICE_CHANGED","A regra mudou. Confira a pizza.");
            var value=total(line,price);
            amount=amount.add(value);
            UUID item=UUID.randomUUID();
            ids.add(item);
            lines.add(new br.com.comanda.shared.Signal.Line(item,product.destination()));
            rows.add(new Object[]{tenant,item,id,line.productId,product.variant(),product.name(),price,
                    line.quantity,value,product.destination(),line.notes,pizza==null?"SIMPLE":"PIZZA",
                    pizza==null?null:line.pizza.sizeId(),pizza==null?null:pizza.sizeName(),pizza==null?null:pizza.rule(),
                    pizza==null?price:pizza.base(),pizza==null?BigDecimal.ZERO:pizza.extras(),
                    pizza==null?0:pizza.flavors().size(),pizza==null?0:pizza.options().size()});
            if (pizza!=null) {
                int position=0;
                for (var part:pizza.flavors()) flavors.add(new Object[]{tenant,item,line.productId,part.id(),part.name(),
                        part.price(),pizza.flavors().size(),++position});
                position=0;
                for (var part:pizza.options()) options.add(new Object[]{tenant,item,line.productId,part.id(),part.name(),
                        part.price(),part.kind(),pizza.options().size(),++position});
            }
        }
        var subtotal=accumulate(orders.subtotal(tenant,target),amount);
        var db=orders.db();
        var sent=db.queryForObject("""
                insert into order_batch(tenant_id,id,order_id,sent_by) values (?,?,?,?) returning sent_at
                """,Timestamp.class,tenant,id,target,ctx.actor()).toInstant();
        db.batchUpdate("""
                insert into order_item(tenant_id,id,batch_id,product_id,product_variant_id,product_name_snapshot,
                  unit_price_snapshot,quantity,total_price_snapshot,destination_snapshot,notes,item_type,
                  pizza_size_id,size_name_snapshot,pricing_rule_snapshot,base_price_snapshot,addons_price_snapshot,flavor_count,option_count)
                values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
                """,rows);
        if (!flavors.isEmpty()) db.batchUpdate("""
                insert into order_item_flavor(tenant_id,order_item_id,product_id,flavor_id,flavor_name_snapshot,
                  flavor_price_snapshot,fraction_numerator,fraction_denominator,position) values (?,?,?,?,?,?,1,?,?)
                """,flavors);
        if (!options.isEmpty()) db.batchUpdate("""
                insert into order_item_addon(tenant_id,order_item_id,product_id,option_id,option_name_snapshot,
                  option_price_snapshot,option_kind_snapshot,option_count,position) values (?,?,?,?,?,?,?,?,?)
                """,options);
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
    private final tools.jackson.databind.ObjectMapper mapper;
    OrderViews(NamedParameterJdbcTemplate db,tools.jackson.databind.ObjectMapper mapper) { this.db=db; this.mapper=mapper; }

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
                i.item_type as "itemType",
                case when i.item_type='PIZZA' then cast(json_build_object('sizeName',i.size_name_snapshot,
                    'pricingRule',i.pricing_rule_snapshot,'basePrice',cast(i.base_price_snapshot as text),
                    'addonsPrice',cast(i.addons_price_snapshot as text),
                    'flavors',(select json_agg(json_build_object('name',f.flavor_name_snapshot,
                        'fractionNumerator',f.fraction_numerator,'fractionDenominator',f.fraction_denominator,'price',cast(f.flavor_price_snapshot as text))
                        order by f.position) from order_item_flavor f where f.tenant_id=i.tenant_id and f.order_item_id=i.id),
                    'options',coalesce((select json_agg(json_build_object('kind',a.option_kind_snapshot,'name',a.option_name_snapshot,'price',cast(a.option_price_snapshot as text))
                        order by a.position) from order_item_addon a where a.tenant_id=i.tenant_id and a.order_item_id=i.id),'[]'))
                    as text) end as pizza,
                i.quantity,i.notes,i.destination_snapshot as destination,cast(i.unit_price_snapshot as text) as "unitPrice",
                cast(i.total_price_snapshot as text) as "totalPrice",i.production_status as "productionStatus",i.version
                from order_batch b join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                where b.tenant_id=:tenant and b.order_id=:id order by b.sent_at,b.id,i.id
                """);
        rows.forEach(row->row.computeIfPresent("pizza",(k,v)->mapper.readTree((String)v)));
        rows.forEach(row->row.remove("pizza",null));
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

    public static void validate(JsonNode node) {
        if (node.isFloatingPointNumber()) throw ApiFailure.invalid("request");
        if (node.isNull()) throw ApiFailure.invalid("request");
        if (node.isObject()) {
            for (var entry:node.properties()) {
                if (entry.getKey().endsWith("Id") && (!entry.getValue().isString() ||
                        !entry.getValue().asString().matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}")))
                    throw ApiFailure.invalid(entry.getKey());
                if (entry.getKey().endsWith("Ids")) {
                    if (!entry.getValue().isArray()) throw ApiFailure.invalid(entry.getKey());
                    for (var id:entry.getValue())
                        if (!id.isString() || !id.asString().matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}"))
                            throw ApiFailure.invalid(entry.getKey());
                }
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
        rows.forEach(row->{ if ("PIZZA".equals(row.get("type"))) row.remove("price"); });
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

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/PizzaRule.java

~~~~~~java
package br.com.comanda.tenant;

import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public record PizzaRule(JdbcTemplate db) {
    public String read(UUID tenant,boolean lock) {
        return db.queryForObject("select pizza_pricing_rule from tenant_settings where tenant_id=?"+
                (lock?" for share":""),String.class,tenant);
    }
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
        rows.forEach(row -> { if ("PIZZA".equals(row.get("type"))) row.remove("price"); });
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
            "uq_table_label","TABLE_CONFLICT","uq_category_name","CATEGORY_CONFLICT","uq_product_name","PRODUCT_CONFLICT",
            "uq_size_name","SIZE_CONFLICT","uq_flavor_name","FLAVOR_CONFLICT","uq_option_name","OPTION_CONFLICT");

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
            if (!after.containsKey(field)) continue;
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

## comanda-digital-backend/src/main/resources/db/migration/V5__pizza_catalog_and_snapshots.sql

~~~~~~sql
ALTER TABLE product
    DROP CONSTRAINT product_type_check,
    ADD CONSTRAINT ck_product_type CHECK (type IN ('SIMPLE','PIZZA')),
    ADD CONSTRAINT uq_product_type UNIQUE (tenant_id,id,type);
ALTER TABLE product_variant
    ADD COLUMN product_type varchar(16) NOT NULL DEFAULT 'SIMPLE' CONSTRAINT ck_variant_simple CHECK (product_type='SIMPLE'),
    ADD CONSTRAINT fk_variant_simple FOREIGN KEY (tenant_id,product_id,product_type) REFERENCES product(tenant_id,id,type);

CREATE FUNCTION reject_catalog_move() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'Immutable catalog key';
END;
$$;
CREATE TRIGGER freeze_product_type BEFORE UPDATE OF type ON product
    FOR EACH ROW WHEN (OLD.type IS DISTINCT FROM NEW.type) EXECUTE FUNCTION reject_catalog_move();

CREATE TABLE pizza_size (
    id uuid CONSTRAINT pk_pizza_size PRIMARY KEY,
    tenant_id uuid NOT NULL CONSTRAINT fk_pizza_size_tenant REFERENCES tenant(id),
    product_id uuid NOT NULL,
    product_type varchar(16) NOT NULL DEFAULT 'PIZZA' CONSTRAINT ck_pizza_size_type CHECK (product_type='PIZZA'),
    name varchar(150) NOT NULL CONSTRAINT ck_pizza_size_name CHECK (btrim(name)<>''),
    max_flavors integer NOT NULL CONSTRAINT ck_size_max CHECK (max_flavors BETWEEN 1 AND 4),
    active boolean NOT NULL DEFAULT true,
    version bigint NOT NULL DEFAULT 0 CONSTRAINT ck_pizza_size_version CHECK (version>=0),
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    updated_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    CONSTRAINT uq_pizza_size_tenant UNIQUE (tenant_id,id),
    CONSTRAINT uq_pizza_size_product UNIQUE (tenant_id,product_id,id),
    CONSTRAINT fk_pizza_size_product FOREIGN KEY (tenant_id,product_id,product_type) REFERENCES product(tenant_id,id,type)
);
CREATE UNIQUE INDEX uq_size_name ON pizza_size(tenant_id,product_id,lower(name));
CREATE INDEX pizza_size_page ON pizza_size(tenant_id,product_id,name,id);
CREATE TRIGGER freeze_pizza_size BEFORE UPDATE ON pizza_size
    FOR EACH ROW WHEN (OLD.product_id IS DISTINCT FROM NEW.product_id)
    EXECUTE FUNCTION reject_catalog_move();

CREATE TABLE pizza_flavor (
    id uuid CONSTRAINT pk_pizza_flavor PRIMARY KEY,
    tenant_id uuid NOT NULL CONSTRAINT fk_pizza_flavor_tenant REFERENCES tenant(id),
    product_id uuid NOT NULL,
    product_type varchar(16) NOT NULL DEFAULT 'PIZZA' CONSTRAINT ck_pizza_flavor_type CHECK (product_type='PIZZA'),
    name varchar(150) NOT NULL CONSTRAINT ck_pizza_flavor_name CHECK (btrim(name)<>''),
    active boolean NOT NULL DEFAULT true,
    version bigint NOT NULL DEFAULT 0 CONSTRAINT ck_pizza_flavor_version CHECK (version>=0),
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    updated_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    CONSTRAINT uq_pizza_flavor_tenant UNIQUE (tenant_id,id),
    CONSTRAINT uq_pizza_flavor_product UNIQUE (tenant_id,product_id,id),
    CONSTRAINT fk_pizza_flavor_product FOREIGN KEY (tenant_id,product_id,product_type) REFERENCES product(tenant_id,id,type)
);
CREATE UNIQUE INDEX uq_flavor_name ON pizza_flavor(tenant_id,product_id,lower(name));
CREATE INDEX pizza_flavor_page ON pizza_flavor(tenant_id,product_id,name,id);
CREATE TRIGGER freeze_pizza_flavor BEFORE UPDATE ON pizza_flavor
    FOR EACH ROW WHEN (OLD.product_id IS DISTINCT FROM NEW.product_id)
    EXECUTE FUNCTION reject_catalog_move();

CREATE TABLE pizza_flavor_price (
    tenant_id uuid NOT NULL CONSTRAINT fk_flavor_price_tenant REFERENCES tenant(id),
    product_id uuid NOT NULL,
    flavor_id uuid NOT NULL,
    pizza_size_id uuid NOT NULL,
    active boolean NOT NULL DEFAULT true,
    price numeric(14,2) NOT NULL CONSTRAINT ck_flavor_price CHECK (price BETWEEN 0.01 AND 999999999999.99),
    CONSTRAINT pk_flavor_price PRIMARY KEY (tenant_id,flavor_id,pizza_size_id),
    CONSTRAINT fk_flavor_price_root FOREIGN KEY (tenant_id,product_id,flavor_id) REFERENCES pizza_flavor(tenant_id,product_id,id),
    CONSTRAINT fk_flavor_price_size FOREIGN KEY (tenant_id,product_id,pizza_size_id) REFERENCES pizza_size(tenant_id,product_id,id)
);
CREATE INDEX active_flavor_prices ON pizza_flavor_price(tenant_id,product_id,pizza_size_id) WHERE active;

CREATE TABLE addon_option (
    id uuid CONSTRAINT pk_addon_option PRIMARY KEY,
    tenant_id uuid NOT NULL CONSTRAINT fk_addon_option_tenant REFERENCES tenant(id),
    product_id uuid NOT NULL,
    product_type varchar(16) NOT NULL DEFAULT 'PIZZA' CONSTRAINT ck_addon_option_type CHECK (product_type='PIZZA'),
    name varchar(150) NOT NULL CONSTRAINT ck_addon_option_name CHECK (btrim(name)<>''),
    kind varchar(8) NOT NULL CONSTRAINT ck_option_kind CHECK (kind IN ('CRUST','ADDON')),
    active boolean NOT NULL DEFAULT true,
    version bigint NOT NULL DEFAULT 0 CONSTRAINT ck_addon_option_version CHECK (version>=0),
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    updated_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    CONSTRAINT uq_addon_option_tenant UNIQUE (tenant_id,id),
    CONSTRAINT uq_addon_option_product UNIQUE (tenant_id,product_id,id),
    CONSTRAINT fk_addon_option_product FOREIGN KEY (tenant_id,product_id,product_type) REFERENCES product(tenant_id,id,type)
);
CREATE UNIQUE INDEX uq_option_name ON addon_option(tenant_id,product_id,kind,lower(name));
CREATE INDEX addon_option_page ON addon_option(tenant_id,product_id,name,id);
CREATE TRIGGER freeze_addon_option BEFORE UPDATE ON addon_option
    FOR EACH ROW WHEN (OLD.product_id IS DISTINCT FROM NEW.product_id OR OLD.kind IS DISTINCT FROM NEW.kind)
    EXECUTE FUNCTION reject_catalog_move();

CREATE TABLE pizza_option_price (
    tenant_id uuid NOT NULL CONSTRAINT fk_option_price_tenant REFERENCES tenant(id),
    product_id uuid NOT NULL,
    option_id uuid NOT NULL,
    pizza_size_id uuid NOT NULL,
    active boolean NOT NULL DEFAULT true,
    price numeric(14,2) NOT NULL CONSTRAINT ck_option_price CHECK (price BETWEEN 0 AND 999999999999.99),
    CONSTRAINT pk_option_price PRIMARY KEY (tenant_id,option_id,pizza_size_id),
    CONSTRAINT fk_option_price_root FOREIGN KEY (tenant_id,product_id,option_id) REFERENCES addon_option(tenant_id,product_id,id),
    CONSTRAINT fk_option_price_size FOREIGN KEY (tenant_id,product_id,pizza_size_id) REFERENCES pizza_size(tenant_id,product_id,id)
);
CREATE INDEX active_option_prices ON pizza_option_price(tenant_id,product_id,pizza_size_id) WHERE active;

ALTER TABLE order_item
    DROP CONSTRAINT order_item_unit_price_snapshot_check,
    ALTER COLUMN unit_price_snapshot TYPE numeric(16,2),
    ALTER COLUMN total_price_snapshot TYPE numeric(19,2),
    ALTER COLUMN product_variant_id DROP NOT NULL,
    ADD COLUMN item_type varchar(16),
    ADD COLUMN pizza_size_id uuid,
    ADD COLUMN size_name_snapshot varchar(150),
    ADD COLUMN pricing_rule_snapshot varchar(20),
    ADD COLUMN base_price_snapshot numeric(14,2),
    ADD COLUMN addons_price_snapshot numeric(16,2),
    ADD COLUMN flavor_count integer,
    ADD COLUMN option_count integer;

UPDATE order_item SET item_type='SIMPLE',base_price_snapshot=unit_price_snapshot,
    addons_price_snapshot=0,flavor_count=0,option_count=0;

ALTER TABLE order_item
    ALTER COLUMN item_type SET NOT NULL,
    ALTER COLUMN base_price_snapshot SET NOT NULL,
    ALTER COLUMN addons_price_snapshot SET NOT NULL,
    ALTER COLUMN flavor_count SET NOT NULL,
    ALTER COLUMN option_count SET NOT NULL,
    ADD CONSTRAINT fk_item_type FOREIGN KEY (tenant_id,product_id,item_type) REFERENCES product(tenant_id,id,type),
    ADD CONSTRAINT fk_item_size FOREIGN KEY (tenant_id,product_id,pizza_size_id) REFERENCES pizza_size(tenant_id,product_id,id),
    ADD CONSTRAINT uq_item_flavors UNIQUE (tenant_id,product_id,id,flavor_count),
    ADD CONSTRAINT uq_item_options UNIQUE (tenant_id,product_id,id,option_count),
    ADD CONSTRAINT ck_item_sum CHECK (base_price_snapshot BETWEEN 0.01 AND 999999999999.99
        AND unit_price_snapshot=base_price_snapshot+addons_price_snapshot),
    ADD CONSTRAINT ck_item_shape CHECK (
        (item_type='SIMPLE' AND product_variant_id IS NOT NULL AND pizza_size_id IS NULL
         AND size_name_snapshot IS NULL AND pricing_rule_snapshot IS NULL
         AND addons_price_snapshot=0 AND flavor_count=0 AND option_count=0)
        OR (item_type='PIZZA' AND product_variant_id IS NULL AND pizza_size_id IS NOT NULL
         AND size_name_snapshot IS NOT NULL AND btrim(size_name_snapshot)<>''
         AND pricing_rule_snapshot IS NOT NULL AND pricing_rule_snapshot IN ('HIGHEST_PRICE','AVERAGE_PRICE')
         AND flavor_count BETWEEN 1 AND 4 AND option_count BETWEEN 0 AND 21
         AND addons_price_snapshot BETWEEN 0 AND option_count*999999999999.99
         AND unit_price_snapshot BETWEEN 0.01 AND 21999999999999.78));

CREATE OR REPLACE FUNCTION protect_order_history() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_LEVEL='ROW' THEN
        IF ROW(OLD.id,OLD.tenant_id,OLD.batch_id,OLD.product_id,OLD.product_variant_id,OLD.product_name_snapshot,OLD.unit_price_snapshot,OLD.quantity,OLD.total_price_snapshot,OLD.destination_snapshot,OLD.notes,OLD.item_type,OLD.pizza_size_id,OLD.size_name_snapshot,OLD.pricing_rule_snapshot,OLD.base_price_snapshot,OLD.addons_price_snapshot,OLD.flavor_count,OLD.option_count)
            IS NOT DISTINCT FROM ROW(NEW.id,NEW.tenant_id,NEW.batch_id,NEW.product_id,NEW.product_variant_id,NEW.product_name_snapshot,NEW.unit_price_snapshot,NEW.quantity,NEW.total_price_snapshot,NEW.destination_snapshot,NEW.notes,NEW.item_type,NEW.pizza_size_id,NEW.size_name_snapshot,NEW.pricing_rule_snapshot,NEW.base_price_snapshot,NEW.addons_price_snapshot,NEW.flavor_count,NEW.option_count) THEN
            RETURN NEW;
        END IF;
    END IF;
    RAISE EXCEPTION 'Immutable order history';
END;
$$;

CREATE TABLE order_item_flavor (
    tenant_id uuid NOT NULL CONSTRAINT fk_order_item_flavor_tenant REFERENCES tenant(id),
    order_item_id uuid NOT NULL,
    product_id uuid NOT NULL,
    flavor_id uuid NOT NULL,
    flavor_name_snapshot varchar(150) NOT NULL CONSTRAINT ck_order_item_flavor_name CHECK (btrim(flavor_name_snapshot)<>''),
    flavor_price_snapshot numeric(14,2) NOT NULL CONSTRAINT ck_order_item_flavor_price CHECK (flavor_price_snapshot BETWEEN 0.01 AND 999999999999.99),
    fraction_numerator integer NOT NULL CONSTRAINT ck_numerator CHECK (fraction_numerator=1),
    fraction_denominator integer NOT NULL CONSTRAINT ck_order_item_flavor_count CHECK (fraction_denominator BETWEEN 1 AND 4),
    position integer NOT NULL CONSTRAINT ck_order_item_flavor_position CHECK (position BETWEEN 1 AND fraction_denominator),
    CONSTRAINT pk_order_item_flavor PRIMARY KEY (tenant_id,order_item_id,flavor_id),
    CONSTRAINT uq_order_item_flavor_position UNIQUE (tenant_id,order_item_id,position),
    CONSTRAINT fk_order_item_flavor_component FOREIGN KEY (tenant_id,product_id,flavor_id) REFERENCES pizza_flavor(tenant_id,product_id,id),
    CONSTRAINT fk_order_item_flavor_item FOREIGN KEY (tenant_id,product_id,order_item_id,fraction_denominator) REFERENCES order_item(tenant_id,product_id,id,flavor_count)
);
CREATE TRIGGER freeze_order_item_flavor BEFORE UPDATE OR DELETE OR TRUNCATE ON order_item_flavor
    FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();

CREATE TABLE order_item_addon (
    tenant_id uuid NOT NULL CONSTRAINT fk_order_item_addon_tenant REFERENCES tenant(id),
    order_item_id uuid NOT NULL,
    product_id uuid NOT NULL,
    option_id uuid NOT NULL,
    option_name_snapshot varchar(150) NOT NULL CONSTRAINT ck_order_item_addon_name CHECK (btrim(option_name_snapshot)<>''),
    option_price_snapshot numeric(14,2) NOT NULL CONSTRAINT ck_order_item_addon_price CHECK (option_price_snapshot BETWEEN 0 AND 999999999999.99),
    option_kind_snapshot varchar(8) NOT NULL CONSTRAINT ck_item_kind CHECK (option_kind_snapshot IN ('CRUST','ADDON')),
    option_count integer NOT NULL CONSTRAINT ck_order_item_addon_count CHECK (option_count BETWEEN 1 AND 21),
    position integer NOT NULL CONSTRAINT ck_order_item_addon_position CHECK (position BETWEEN 1 AND option_count),
    CONSTRAINT ck_crust_first CHECK (option_kind_snapshot <> 'CRUST' OR position = 1),
    CONSTRAINT pk_order_item_addon PRIMARY KEY (tenant_id,order_item_id,option_id),
    CONSTRAINT uq_order_item_addon_position UNIQUE (tenant_id,order_item_id,position),
    CONSTRAINT fk_order_item_addon_component FOREIGN KEY (tenant_id,product_id,option_id) REFERENCES addon_option(tenant_id,product_id,id),
    CONSTRAINT fk_order_item_addon_item FOREIGN KEY (tenant_id,product_id,order_item_id,option_count) REFERENCES order_item(tenant_id,product_id,id,option_count)
);
CREATE TRIGGER freeze_order_item_addon BEFORE UPDATE OR DELETE OR TRUNCATE ON order_item_addon
    FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();
CREATE UNIQUE INDEX single_crust ON order_item_addon(tenant_id,order_item_id) WHERE option_kind_snapshot='CRUST';

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/AdministrationTest.java

~~~~~~java
package br.com.comanda.identity;

import java.util.*;
import java.util.concurrent.*;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AdministrationTest extends ApiFixture {
    static final String ROOT = "/admin/tenants";
    static final String SUMMARY = "/admin/summary";
    static final String temporary = UUID.randomUUID().toString();
    static final String permanent = UUID.randomUUID().toString();
    @Autowired Tokens tokens;
    String admin;
    UUID actor;

    @BeforeEach void prepare() {
        var global = accounts.findByEmail(email).orElseThrow();
        actor = global.id;
        sql.update("update user_account set must_change_password=false where id=?",actor);
        admin = token(actor);
    }

    @AfterEach void restore() {
        sql.update("update user_account set must_change_password=true where id=?",actor);
    }

    String token(UUID id) {
        return "Bearer " + tokens.issue(accounts.findById(id).orElseThrow()).token();
    }

    Map<String,Object> details(String slug) {
        return new HashMap<>(Map.of("name","Restaurante","displayName","Loja "+slug.strip(),"slug",slug,"timezone","America/Manaus"));
    }

    Map<String,Object> create(String slug, String address) {
        var data = details(slug);
        data.put("owner",Map.of("name","Ana","email",address,"temporaryPassword",temporary));
        return data;
    }

    MockHttpServletRequestBuilder requestFor(String method, String path, String token, Object body) {
        var request = request(HttpMethod.valueOf(method),path);
        if (token != null) request.header("Authorization",token);
        if (body != null) request.contentType("application/json").content(json.writeValueAsString(body));
        return request;
    }

    JsonNode call(String method,String path,String token,Object body,int expected) throws Exception {
        var result = mvc.perform(requestFor(method,path,token,body)).andReturn().getResponse();
        assertEquals(expected,result.getStatus(),method+" "+path);
        String text = result.getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        assertFalse(text.contains(temporary) || text.contains("$2a$") || text.contains(admin.substring(7)));
        return json.readTree(text);
    }

    UUID add(String slug) throws Exception {
        var result = call("POST",ROOT,admin,create(slug,slug+"@example.test"),201);
        assertEquals(9,result.size());
        assertEquals(result.get("createdAt"),result.get("updatedAt"));
        assertEquals(0,result.get("version").asLong());
        return UUID.fromString(result.get("id").asString());
    }

    Map<String,Object> status(boolean active,long version) {
        return Map.of("active",active,"version",version);
    }

    int count(String table) {
        return sql.queryForObject("select count(*) from "+table,Integer.class);
    }

    void totals(int total,int active) throws Exception {
        var result = call("GET",SUMMARY,admin,null,200);
        assertEquals(total,result.get("totalTenants").asInt());
        assertEquals(active,result.get("activeTenants").asInt());
        assertEquals(total-active,result.get("inactiveTenants").asInt());
    }

    @Test @Order(1) void lifecycleAndIsolation(CapturedOutput logs) throws Exception {
        int initial = count("tenant");
        int live = count("tenant where active");
        totals(initial,live);
        var me = call("GET","/auth/me",admin,null,200);
        assertTrue(me.get("tenantName").isNull() && me.get("tenantId").isNull());
        UUID a = add("alpha"), b = add("beta");
        totals(initial+2,live+2);
        for (String slug : List.of("alpha","beta")) {
            var owner = accounts.findByEmail(slug+"@example.test").orElseThrow();
            assertTrue(owner.active && owner.mustChangePassword && owner.authVersion==0);
            assertTrue(encoder.matches(temporary,owner.passwordHash));
            UUID id = owner.tenant.id();
            assertEquals(1,sql.queryForObject("select count(distinct correlation_id) from audit_event where tenant_id=?",Integer.class,id));
            assertEquals(2,sql.queryForObject("""
                    select count(*) from audit_event where tenant_id=? and actor_id=? and actor_role='ADMIN'
                    and target_id=tenant_id and target_type='TENANT' and occurred_at<=clock_timestamp() and reason is null
                    and (action='TENANT_CREATED' and changes->>'active'='true' or action='INITIAL_OWNER_CREATED'
                    and changes=jsonb_build_object('accountId',?::uuid,'role','OWNER'))
                    """,Integer.class,id,actor,owner.id));
            String old = login(owner.email,temporary,200);
            assertEquals("PASSWORD_CHANGE_REQUIRED",call("GET",SUMMARY,old,null,403).get("code").asString());
            change(old,temporary,permanent,204);
            refused(old);
            String session = login(owner.email,permanent,200);
            var identity = call("GET","/auth/me?tenantId="+(id.equals(a)?b:a),session,null,200);
            assertEquals(id.toString(),identity.get("tenantId").asString());
            assertEquals("Loja "+slug.strip(),identity.get("tenantName").asString());
            assertFalse(logs.getAll().contains(owner.passwordHash));
        }
        String other = login("beta@example.test",permanent,200);
        String session = login("alpha@example.test",permanent,200);
        String second = login("alpha@example.test",permanent,200);
        var edit = details("alpha");
        edit.put("version",0);
        String path = ROOT+"/"+a;
        assertEquals("TENANT_CONFLICT",
                call("PUT",path,admin,with(edit,"slug","beta"),409).get("code").asString());
        call("PUT",path,admin,edit,200);
        edit.put("displayName","Nova");
        call("PUT",path,admin,edit,200);
        assertEquals("Nova",call("GET","/auth/me",session,null,200).get("tenantName").asString());
        assertEquals("STALE_VERSION",call("PUT",path,admin,edit,409).get("code").asString());
        UUID pending = UUID.randomUUID(), disabled = UUID.randomUUID();
        for (UUID id : List.of(pending,disabled)) {
            sql.update("""
                    insert into user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password)
                    values (?,?,'Equipe',?,?,'WAITER',?,true)
                    """,id,a,id+"@example.test",encoder.encode(temporary),id.equals(pending));
        }
        String waiting = login(pending+"@example.test",temporary,200);
        String endpoint = path+"/status";
        assertEquals("INVALID_TRANSITION",call("PATCH",endpoint,admin,status(true,1),409).get("code").asString());
        call("PATCH",endpoint,admin,status(false,1),200);
        totals(initial+2,live+1);
        login("alpha@example.test",permanent,401);
        call("PATCH",endpoint,admin,status(true,2),200);
        totals(initial+2,live+2);
        for (String old : List.of(session,second,waiting)) {
            refused(old);
            change(old,permanent,temporary,401);
            call("POST","/auth/logout",old,null,401);
        }
        login("alpha@example.test",permanent,200);
        login(disabled+"@example.test",temporary,401);
        assertEquals(2,accounts.findByEmail("alpha@example.test").orElseThrow().authVersion);
        for (UUID id : List.of(pending,disabled)) assertEquals(1,accounts.findById(id).orElseThrow().authVersion);
        call("GET","/auth/me",other,null,200);
        assertEquals(3,sql.queryForObject("""
                select count(*) from audit_event where tenant_id=? and (
                action='TENANT_UPDATED' and changes='{"version":{"before":0,"after":1},"displayName":{"before":"Loja alpha","after":"Nova"}}'
                or action='TENANT_DEACTIVATED' and changes->>'affectedAccounts'='3' and changes#>>'{active,after}'='false'
                or action='TENANT_ACTIVATED' and changes#>>'{version,after}'='3')
                """,Integer.class,a));
        String audit = sql.queryForObject("select json_agg(e)::text from audit_event e",String.class);
        for (String value : List.of(temporary,permanent,session.substring(7),"$2a$","@example.test"))
            assertFalse(audit.contains(value) || logs.getAll().contains(value));
    }

    @Test void migrationAndConstraints() {
        var flyway = Flyway.configure().dataSource(dataSource).schemas("legacy").target("1").load();
        flyway.migrate();
        sql.update("insert into legacy.tenant select gen_random_uuid(),' Loja ',flag from (values(true),(false)) v(flag)");
        Flyway.configure().dataSource(dataSource).schemas("legacy").target("2").load().migrate();
        sql.update("""
                insert into legacy.user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password,auth_version)
                select gen_random_uuid(),id,'Ana',slug||'@legacy.test','old','OWNER',active,false,7 from legacy.tenant
                """);
        sql.update("update legacy.tenant_settings set service_fee_percentage=17.25,version=4");
        sql.update("""
                insert into legacy.audit_event(id,tenant_id,actor_id,actor_role,action,target_type,target_id,correlation_id,changes)
                select gen_random_uuid(),tenant_id,id,role,'TEST','TENANT',tenant_id,gen_random_uuid(),'{}' from legacy.user_account
                """);
        String snapshot = """
                select to_jsonb(t),to_jsonb(s),to_jsonb(a),to_jsonb(u)-'version'
                from legacy.tenant t join legacy.tenant_settings s on s.tenant_id=t.id
                join legacy.user_account u on u.tenant_id=t.id join legacy.audit_event a on a.actor_id=u.id order by t.id
                """;
        var before=sql.queryForList(snapshot);
        Flyway.configure().dataSource(dataSource).schemas("legacy").target("3").load().migrate();
        sql.execute("""
                insert into legacy.category(id,tenant_id,name) select gen_random_uuid(),id,'Bebidas' from legacy.tenant;
                insert into legacy.product(id,tenant_id,category_id,name,type,destination)
                select gen_random_uuid(),tenant_id,id,'Café','SIMPLE','BAR' from legacy.category;
                insert into legacy.product_variant(id,tenant_id,product_id,price)
                select gen_random_uuid(),tenant_id,id,6 from legacy.product
                """);
        String menu="select to_jsonb(p) as product,to_jsonb(v)-'product_type' as variant from legacy.product p join legacy.product_variant v on v.product_id=p.id order by p.id";
        var catalog=sql.queryForList(menu);
        var upgrade = Flyway.configure().dataSource(dataSource).schemas("legacy").load();
        Flyway.configure().dataSource(dataSource).schemas("legacy").target("4").load().migrate();
        sql.execute("""
                insert into legacy.customer_order(id,tenant_id,number,service_type,customer_label,status,opened_by,
                    closed_by,closed_at,cancellation_reason)
                select gen_random_uuid(),tenant_id,lpad(n::text,9,'0'),'COUNTER','Cliente',state,id,
                    case when n>=3 then id end,case when n>=3 then clock_timestamp()+interval '1 minute' end,
                    case when n=4 then 'Desistiu' end
                from legacy.user_account cross join (values(1,'OPEN'),(2,'CLOSING'),(3,'CLOSED'),(4,'CANCELLED')) s(n,state);
                insert into legacy.order_batch(id,tenant_id,order_id,sent_by)
                select gen_random_uuid(),tenant_id,id,opened_by from legacy.customer_order where status<>'CANCELLED';
                insert into legacy.order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,
                    quantity,unit_price_snapshot,total_price_snapshot,destination_snapshot,production_status,version,
                    started_at,started_by,ready_at,ready_by,delivered_at,delivered_by)
                select gen_random_uuid(),b.tenant_id,b.id,v.product_id,v.id,'Café',2,6,12,'BAR',state,n,
                    case when n>0 then sent_at end,case when n>0 then sent_by end,
                    case when n>1 then sent_at end,case when n>1 then sent_by end,
                    case when n>2 then sent_at end,case when n>2 then sent_by end
                from legacy.order_batch b join legacy.product_variant v using(tenant_id)
                cross join (values(0,'PENDING'),(1,'IN_PROGRESS'),(2,'READY'),(3,'DELIVERED')) s(n,state);
                insert into legacy.payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount)
                select gen_random_uuid(),tenant_id,id,opened_by,'PIX',48,48 from legacy.customer_order where status='CLOSED';
                insert into legacy.idempotency_record(id,tenant_id,actor_id,operation,idempotency_key,request_hash,response_status,response_body)
                select gen_random_uuid(),tenant_id,sent_by,'SEND_BATCH',gen_random_uuid(),sha256(id::text::bytea),201,
                    jsonb_build_object('batchId',id) from legacy.order_batch
                """);
        String history="""
                select to_jsonb(o) as orders,to_jsonb(b) as batches,to_jsonb(p) as payment,to_jsonb(r) as reservation,
                  to_jsonb(i)-array['item_type','pizza_size_id','size_name_snapshot','pricing_rule_snapshot',
                    'base_price_snapshot','addons_price_snapshot','flavor_count','option_count'] as item
                from legacy.customer_order o left join legacy.order_batch b on b.order_id=o.id
                left join legacy.order_item i on i.batch_id=b.id left join legacy.payment p on p.order_id=o.id
                left join legacy.idempotency_record r on r.response_body->>'batchId'=b.id::text order by o.id,i.id
                """;
        var frozen=sql.queryForList(history);
        var checksums=sql.queryForList("select version,checksum from legacy.flyway_schema_history where version is not null order by version");
        assertEquals(1,upgrade.migrate().migrationsExecuted);
        assertEquals(checksums,sql.queryForList("select version,checksum from legacy.flyway_schema_history where version<>'5' order by version"));
        assertEquals(frozen,sql.queryForList(history));
        assertEquals(24,count("legacy.order_item where item_type='SIMPLE' and base_price_snapshot=6 and addons_price_snapshot=0"));
        assertEquals(0,upgrade.migrate().migrationsExecuted);
        assertEquals(before,sql.queryForList(snapshot));
        assertEquals(catalog,sql.queryForList(menu));
        assertEquals(2,count("legacy.user_account where version=0"));
        sql.update("update legacy.tenant_settings set service_fee_percentage=10,version=0");
        assertEquals(2,count("""
                legacy.tenant t join legacy.tenant_settings s on t.id=s.tenant_id
                where t.slug='unit-'||t.id and display_name='Loja' and t.name=' Loja ' and timezone='America/Sao_Paulo'
                and t.version=0 and s.version=0 and service_fee_percentage=10 and not allow_waiter_close_order
                and business_day_start='05:00' and pizza_pricing_rule='HIGHEST_PRICE'
                """));
        for (String statement : List.of("insert into legacy.tenant_settings(tenant_id) select id from legacy.tenant",
                "insert into legacy.tenant_settings(tenant_id) values(gen_random_uuid())",
                "update legacy.tenant_settings set service_fee_percentage=101",
                "update legacy.tenant_settings set pizza_pricing_rule='OTHER'",
                "update legacy.tenant set slug='same'","update legacy.tenant set version=-1",
                "update audit_event set action='INVALID' where false","delete from audit_event where false","truncate audit_event"))
            assertThrows(DataAccessException.class,()->sql.execute(statement));
    }

    @Test void validationAndRollback(CapturedOutput logs) throws Exception {
        UUID rollback = add("rollback");
        int tenants=count("tenant"), users=count("user_account"), events=count("audit_event"), settings=count("tenant_settings");
        var data = create("new-store","new@example.test");
        for (String zone : List.of("EST","Etc/UTC","SystemV/EST5","Unknown/Zone","+03:00"))
            call("POST",ROOT,admin,with(data,"timezone",zone),400);
        for (String key : List.of("name","displayName","slug","role","active"))
            call("POST",ROOT,admin,with(data,key," invalid! "),400);
        call("POST",ROOT,admin,with(data,"name",123),400);
        for (String password : List.of("short"," ".repeat(12),"á".repeat(37)))
            call("POST",ROOT,admin,with(data,"owner",Map.of("email",email,"name","Ana","temporaryPassword",password)),400);
        call("POST",ROOT,admin,with(data,"owner",Map.of("email",email,"name","Ana","temporaryPassword",temporary,"role","ADMIN")),400);
        for (String q : List.of("page=21474837","size=0","size=101","size=1&size=2","scope=a","page=-1"))
            call("GET",ROOT+"?"+q,admin,null,400);
        String missing = ROOT+"/"+UUID.randomUUID()+"/status";
        call("PATCH",missing,admin,status(false,0),404);
        call("PATCH",ROOT+"/1-1-1-1-1/status",admin,status(false,0),400);
        for (var body : List.of(Map.of("active",false),Map.of("version",0),Map.of("version",0,"active","false"),
                Map.of("version","0","active",true),Map.of("version",0.4,"active",true),status(true,-1)))
            assertEquals("VALIDATION_ERROR",call("PATCH",missing,admin,body,400).get("code").asString());
        assertEquals("TENANT_CONFLICT",call("POST",ROOT,admin,create("admin-collision"," ADMIN@example.test "),409).get("code").asString());
        sql.execute("""
                create function fail_event() returns trigger language plpgsql as $$
                begin if new.action in ('INITIAL_OWNER_CREATED','TENANT_DEACTIVATED') then
                    raise exception 'sentinel-error' using errcode='23514'; end if; return new; end; $$;
                create trigger inject_failure before insert on audit_event for each row execute function fail_event()
                """);
        try {
            call("POST",ROOT,admin,data,503);
            call("PATCH",ROOT+"/"+rollback+"/status",admin,status(false,0),503);
            var owner = accounts.findByEmail("rollback@example.test").orElseThrow();
            assertTrue(owner.enabled());
            assertEquals(0,owner.authVersion);
            assertEquals(0L,sql.queryForObject("select version from tenant where id=?",Long.class,rollback));
        } finally {
            sql.execute("drop trigger inject_failure on audit_event");
        }
        assertEquals(tenants,count("tenant"));
        assertEquals(users,count("user_account"));
        assertEquals(settings,count("tenant_settings"));
        assertEquals(events,count("audit_event"));
        assertFalse(logs.getAll().contains("sentinel-error") || logs.getAll().contains(temporary));
    }

    Map<String,Object> with(Map<String,Object> input,String key,Object value) {
        var copy = new HashMap<>(input);
        copy.put(key,value);
        return copy;
    }

    @Test void independentSessionsAndScopedProbe() throws Exception {
        UUID a=add("scope-a"), b=add("scope-b");
        sql.update("update user_account set must_change_password=false where tenant_id in (?,?)",a,b);
        for (UUID id : List.of(a,b)) {
            UUID other = id.equals(a)?b:a;
            String address = (id.equals(a)?"scope-a":"scope-b")+"@example.test";
            String peer = token(sql.queryForObject("select id from user_account where tenant_id=?",UUID.class,other));
            String session = login(address,temporary,200);
            for (UUID target : List.of(id,other)) {
                var response = mvc.perform(get("/scoped/"+target).header("Authorization",session)
                        .header("X-Tenant-Id",other).param("tenantId",other.toString())).andReturn().getResponse();
                assertEquals(target.equals(id)?200:404,response.getStatus());
            }
            change(session,temporary,permanent,204);
            call("GET","/auth/me",peer,null,200);
            call("POST","/auth/logout",login(address,permanent,200),null,204);
            call("GET","/auth/me",peer,null,200);
        }
    }

    @Test void permissions() throws Exception {
        UUID id = add("permissions");
        UUID user = accounts.findByEmail("permissions@example.test").orElseThrow().id;
        int events = count("audit_event");
        List<String[]> routes = List.of(new String[]{"GET",SUMMARY},new String[]{"GET",ROOT},new String[]{"POST",ROOT},
                new String[]{"PUT",ROOT+"/"+id},new String[]{"PATCH",ROOT+"/"+id+"/status"},
                new String[]{"PUT",ROOT+"/"+UUID.randomUUID()},new String[]{"PATCH",ROOT+"/"+UUID.randomUUID()+"/status"});
        for (String[] route : routes) call(route[0],route[1],null,null,401);
        sql.update("update user_account set must_change_password=true where id=?",actor);
        for (String[] route : routes)
            assertEquals("PASSWORD_CHANGE_REQUIRED",call(route[0],route[1],admin,null,403).get("code").asString());
        sql.update("update user_account set must_change_password=false where id=?",actor);
        for (String role : List.of("OWNER","MANAGER","WAITER","KITCHEN","CASHIER")) {
            sql.update("update user_account set role=?,must_change_password=false where id=?",role,user);
            String bearer = token(user);
            for (String[] route : routes)
                assertEquals("FORBIDDEN",call(route[0],route[1],bearer,null,403).get("code").asString());
        }
        call("GET",ROOT+"/"+id,admin,null,403);
        call("DELETE",ROOT+"/"+id,admin,null,403);
        assertEquals(events,count("audit_event"));
    }

    int send(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request).andReturn().getResponse().getStatus();
    }

    void compete(MockHttpServletRequestBuilder left,MockHttpServletRequestBuilder right,int success) throws Exception {
        var barrier = new CyclicBarrier(2);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = pool.submit(() -> { barrier.await(5,TimeUnit.SECONDS); return send(left); });
            var b = pool.submit(() -> { barrier.await(5,TimeUnit.SECONDS); return send(right); });
            assertEquals(List.of(success,409),List.of(a.get(),b.get()).stream().sorted().toList());
        }
    }

    @Test @Timeout(60) void concurrentCommands() throws Exception {
        int before=count("tenant"), users=count("user_account"), settings=count("tenant_settings"), events=count("audit_event");
        compete(requestFor("POST",ROOT,admin,create("race","one@example.test")),
                requestFor("POST",ROOT,admin,create(" RACE ","two@example.test")),201);
        compete(requestFor("POST",ROOT,admin,create("race-a"," Same@example.test ")),
                requestFor("POST",ROOT,admin,create("race-b","same@example.test")),201);
        assertEquals(before+2,count("tenant"));
        assertEquals(users+2,count("user_account"));
        assertEquals(settings+2,count("tenant_settings"));
        assertEquals(events+4,count("audit_event"));
        for (boolean both : List.of(true,false)) {
            UUID id = add("parallel-"+both);
            String path=ROOT+"/"+id;
            var patch=requestFor("PATCH",path+"/status",admin,status(false,0));
            var edit=with(details("changed"),"version",0);
            compete(patch,both ? requestFor("PATCH",path+"/status",admin,status(false,0))
                    : requestFor("PUT",path,admin,edit),200);
            assertEquals(3,sql.queryForObject("select count(*) from audit_event where tenant_id=?",Integer.class,id));
            assertEquals(1L,sql.queryForObject("select version from tenant where id=?",Long.class,id));
            assertEquals(1,count("tenant t join user_account u on u.tenant_id=t.id where t.id='"+id+
                    "' and u.auth_version=case when t.active then 0 else 1 end"));
        }
    }

    void waiting(int n) throws Exception {
        long deadline = System.nanoTime()+TimeUnit.SECONDS.toNanos(20);
        while (count("pg_stat_activity where datname=current_database() and wait_event_type='Lock' and query ilike '%update user_account%'")<n) {
            if (System.nanoTime()>deadline) fail("Escrita não chegou ao lock");
            Thread.sleep(20);
        }
    }

    @Test @Timeout(120) void sessionWritesInBothOrders() throws Exception {
        for (boolean rotate : List.of(true,false)) for (boolean first : List.of(true,false)) {
            String slug="session-"+rotate+"-"+first;
            UUID id=add(slug);
            var owner=accounts.findByEmail(slug+"@example.test").orElseThrow();
            var session=requestFor("POST",rotate?"/auth/change-password":"/auth/logout",token(owner.id),
                    rotate ? Map.of("currentPassword",temporary,"newPassword",permanent) : null);
            var deactivate=requestFor("PATCH",ROOT+"/"+id+"/status",admin,status(false,0));
            try (var pool=Executors.newFixedThreadPool(2); var blocker=dataSource.getConnection()) {
                blocker.setAutoCommit(false);
                try (var stmt=blocker.prepareStatement("select id from user_account where id=? for update")) {
                    stmt.setObject(1,owner.id);
                    stmt.execute();
                }
                try {
                    var a=pool.submit(() -> send(first?session:deactivate));
                    waiting(1);
                    var b=pool.submit(() -> send(first?deactivate:session));
                    waiting(2);
                    blocker.rollback();
                    assertEquals(first?204:200,a.get());
                    assertEquals(first?200:401,b.get());
                } finally { blocker.rollback(); }
            }
            assertEquals(first?2:1,accounts.findById(owner.id).orElseThrow().authVersion);
        }
    }

    @Test @Order(Integer.MAX_VALUE) @Timeout(60) void plansAndIsolationOfLocks() throws Exception {
        UUID a=add("volume-a"), b=add("volume-b");
        sql.execute("create extension if not exists pg_stat_statements");
        sql.update("""
                insert into tenant(id,name,active,display_name,slug,timezone)
                select gen_random_uuid(),'Volume',true,'Volume','volume-'||i,'America/Manaus' from generate_series(1,10000) i
                """);
        sql.update("insert into tenant_settings(tenant_id) select id from tenant where slug ~ '^volume-[0-9]+$'");
        sql.update("""
                insert into user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password)
                select gen_random_uuid(),?,'Volume',i||'@load.test','unused','WAITER',true,false from generate_series(1,999) i
                """,a);
        sql.execute("analyze tenant; analyze user_account");
        for (int size : List.of(1,100)) {
            sql.execute("select pg_stat_statements_reset()");
            var result=call("GET",ROOT+"?size="+size,admin,null,200);
            assertEquals(size,result.get("items").size());
            int reads=sql.queryForObject("""
                    select sum(calls) from pg_stat_statements where query ilike 'select %'
                    and query not like '%pg_stat_statements%'
                    """,Integer.class);
            System.out.println("CD002 size="+size+" reads="+reads);
            assertEquals(3,reads);
        }
        assertEquals(0,call("GET",ROOT+"?page=21474836&size=100",admin,null,200).get("items").size());
        System.out.println("CD002 tenants="+count("tenant")+" accounts="+count("user_account"));
        for (String query : List.of("select count(*), count(*) filter(where active), count(*) filter(where not active) from tenant",
                "select * from tenant order by created_at desc,id limit 100 offset 0",
                "select count(*) from tenant","update user_account set auth_version=auth_version+1 where tenant_id='"+a+"'"))
            sql.queryForList("explain (analyze,buffers) "+query,String.class).forEach(line -> System.out.println("PLAN "+line));
        try (var pool=Executors.newSingleThreadExecutor(); var blocker=dataSource.getConnection()) {
            blocker.setAutoCommit(false);
            try (var stmt=blocker.prepareStatement("select id from tenant where id=? for update")) {
                stmt.setObject(1,a);
                stmt.execute();
                long start=System.nanoTime();
                var write=pool.submit(() -> call("PATCH",ROOT+"/"+b+"/status",admin,status(false,0),200));
                write.get(5,TimeUnit.SECONDS);
                System.out.println("CD002 B with A locked ms="+TimeUnit.NANOSECONDS.toMillis(System.nanoTime()-start));
            } finally { blocker.rollback(); }
        }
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
                insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,item_type,base_price_snapshot,addons_price_snapshot,flavor_count,option_count,quantity,
                unit_price_snapshot,total_price_snapshot,destination_snapshot)
                select gen_random_uuid(),b.tenant_id,b.id,v.product_id,v.id,'X','SIMPLE',999999999999.99,0,0,0,999,999999999999.99,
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
                insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,item_type,base_price_snapshot,addons_price_snapshot,flavor_count,option_count,quantity,
                unit_price_snapshot,total_price_snapshot,destination_snapshot,production_status,started_by,started_at,ready_by,ready_at,
                delivered_by,delivered_at)
                select gen_random_uuid(),b.tenant_id,b.id,v.product_id,v.id,'Café','SIMPLE',6,0,0,0,1,6,6,'BAR',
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

## comanda-digital-backend/src/test/java/br/com/comanda/identity/PizzaTest.java

~~~~~~java
package br.com.comanda.identity;

import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.dao.DataAccessException;
import static org.junit.jupiter.api.Assertions.*;

class PizzaTest extends OrderingFixture {
    String pizza,root,size,first,second,crust,extra,menu;
    Object price(String price) { return Map.of("sizeId",size,"price",price); }
    Object flavor(String name,Object... prices) { return Map.of("name",name,"prices",List.of(prices)); }
    @BeforeEach void catalog() throws Exception {
        pizza=add(PRODUCT,Map.of("categoryId",cat,"type","PIZZA","destination","KITCHEN","name","Pizza"));
        root=PRODUCT+"/"+pizza;
        size=add(root+"/sizes",Map.of("name","Grande","maxFlavors",4));
        first=add(root+"/flavors",flavor("Calabresa",price("50.00")));
        second=add(root+"/flavors",flavor("Portuguesa",price("60.00")));
        crust=add(root+"/options",Map.of("name","Catupiry","kind","CRUST","prices",List.of(price("8.00"))));
        extra=add(root+"/options",Map.of("name","Bacon","kind","ADDON","prices",List.of(price("4.00"))));
        menu="/orders/pizzas?ids="+pizza;
    }
    Object mixed(String rule,String unit) {
        var choice=Map.of("sizeId",size,"flavorIds",List.of(first,second),"crustId",crust,
                "addonIds",List.of(extra),"expectedPricingRule",rule);
        return Map.of("version",0,"items",List.of(line(coffee,"6.00",2),
                Map.of("productId",pizza,"quantity",2,"pizza",choice,"expectedUnitPrice",unit,"notes","Sem cebola")));
    }
    record OldLine(UUID productId,Integer quantity,String expectedUnitPrice,String notes) {}
    record OldBatch(Long version,List<OldLine> items) {}
    record OldPayload(String operation,UUID target,Object body) {}

    @Test void legacyReplay() throws Exception {
        var order=open(false);
        var target=id(order);
        for (String note:Arrays.asList(null,"Sem açúcar")) {
            var key=UUID.randomUUID();
            var old=new OldPayload("SEND_BATCH",target,new OldBatch(0L,List.of(new OldLine(UUID.fromString(coffee),1,"6.00",note))));
            var hash=java.security.MessageDigest.getInstance("SHA-256").digest(json.writeValueAsBytes(old));
            var response=Map.of("orderId",target.toString(),"subtotal","6.00","version",1);
            sql.update("""
                    insert into idempotency_record(id,tenant_id,actor_id,operation,idempotency_key,request_hash,response_status,response_body)
                    values(gen_random_uuid(),?,?,'SEND_BATCH',?,?,201,?::jsonb)
                    """,a,waiterId,key,hash,json.writeValueAsString(response));
            var item=new HashMap<String,Object>(Map.of("productId",coffee,"quantity",1,"expectedUnitPrice","6.00"));
            if (note!=null) item.put("notes",note);
            assertEquals(json.readTree(json.writeValueAsString(response)),send(waiter,order+"/batches",
                    Map.of("version",0,"items",List.of(item)),201,key));
        }
        assertEquals(0,count("order_batch"));
    }

    @Test void mixedAndFrozen() throws Exception {
        var order=open(true);
        var body=mixed("HIGHEST_PRICE","72.00");
        var key=UUID.randomUUID();
        var result=send(waiter,order+"/batches",body,201,key);
        assertEquals("156.00",result.get("subtotal").asString());
        call("PUT",SETTINGS,owner,settings("0.00","05:00",0),200);
        assertEquals(result,send(waiter,order+"/batches",body,201,key));
        assertEquals("IDEMPOTENCY_CONFLICT",code(send(waiter,order+"/batches",mixed("AVERAGE_PRICE","67.00"),409,key)));
        var next=open(false);
        assertEquals("PRICE_CHANGED",code(send(waiter,next+"/batches",body,409)));
        assertEquals("146.00",send(waiter,next+"/batches",mixed("AVERAGE_PRICE","67.00"),201).get("subtotal").asString());
        call("PATCH",root+"/flavors/"+first+"/status",manager,state(false,0),200);
        var detail=read(order).toString();
        assertTrue(detail.contains("Calabresa")&&detail.contains("144.00")&&detail.contains("HIGHEST_PRICE"));
        var cards=call("GET","/kitchen/items",kitchen,null,200).toString();
        assertTrue(cards.contains("Bacon")&&!cards.toLowerCase().contains("price")&&!cards.contains("pricingRule"));
        var item=result.get("itemIds").get(1).asString();
        send(kitchen,advance(item),stage(0),200);
        send(kitchen,advance(item),stage(1),200);
        assertTrue(read("/orders/ready-items").toString().contains("Calabresa"));
        send(waiter,"/orders/items/"+item+"/deliver",rev(2),200);
        for (String statement:List.of("update order_item set flavor_count=1","update order_item set size_name_snapshot='A'",
                "delete from order_item_flavor","update order_item_addon set position=2","truncate order_item_addon",
                "update product set type='SIMPLE' where id='"+pizza+"'"))
            assertThrows(DataAccessException.class,()->sql.execute(statement));
    }
    @Test void partialAndIsolation() throws Exception {
        assertEquals(2,read(menu).get("items").get(0).get("flavors").size());
        assertEquals(0,call("GET",menu,other,null,200).get("items").size());
        call("GET",menu+"&size=1",waiter,null,400);
        call("GET","/orders/pizzas",waiter,null,400);
        call("GET",menu,cashier,null,403);
        call("GET",root+"/options",waiter,null,403);
        call("GET",root+"/options",other,null,404);
        String path=root+"/flavors/"+first;
        var edit=new HashMap<String,Object>(Map.of("name","Calabresa","version",0));
        edit.put("prices",List.of(Map.of("sizeId",UUID.randomUUID(),"unavailable",true)));
        call("PUT",path,owner,edit,404);
        edit.put("prices",List.of(Map.of("sizeId",size,"unavailable",true)));
        call("PUT",path,owner,edit,200);
        edit.put("version",1);
        int events=count("audit_event");
        assertEquals(1,call("PUT",path,manager,edit,200).get("version").asInt());
        assertEquals(events,count("audit_event"));
        edit.put("prices",List.of(price("50.00")));
        assertEquals(2,call("PUT",path,manager,edit,200).get("version").asInt());
        assertEquals(events+1,count("audit_event"));
        call("PUT",path,owner,edit,409);
        call("POST",root+"/flavors",owner,flavor("calabresa"),409);
        call("POST",root+"/flavors",owner,flavor("Zero",price("0.00")),400);
        call("POST",root+"/options",owner,Map.of("kind","ADDON","name","Molho","prices",List.of(price("0.00"))),201);
        var order=open(false);
        var text=json.writeValueAsString(mixed("HIGHEST_PRICE","72.00"));
        for (String id:List.of(first,extra)) send(waiter,order+"/batches",text.replace(id,"1-2-3-4-5"),400);
        send(waiter,order+"/batches",text.replace(first,second),400);
        send(waiter,order+"/batches",text.replace(extra,crust),400);
        send(waiter,order+"/batches",text.replace(first,UUID.randomUUID().toString()),404);
        assertEquals(0,count("order_batch"));
    }
    @Test void rollbackAfterChildrenAndParallelReplay() throws Exception {
        String path=open(false)+"/batches";
        var body=mixed("HIGHEST_PRICE","72.00");
        UUID key=UUID.randomUUID();
        int audit=count("audit_event"),records=count("idempotency_record");
        for (String target:List.of("audit_event","idempotency_record")) {
            String condition=target.equals("audit_event")?"action<>'BATCH_SENT'":"response_status is null";
            sql.execute("alter table "+target+" add constraint reject_pizza check ("+condition+") not valid");
            try { send(waiter,path,body,503,key); }
            finally { sql.execute("alter table "+target+" drop constraint reject_pizza"); }
            for (String table:List.of("order_batch","order_item","order_item_flavor","order_item_addon")) assertEquals(0,count(table));
            assertEquals(records,count("idempotency_record"));
            assertEquals(audit,count("audit_event"));
        }
        queue("product",UUID.fromString(pizza),()->send(waiter,path,body,201,key),()->send(waiter,path,body,201,key));
        assertEquals(1,count("order_batch"));
        assertEquals(2,count("order_item_flavor"));
        assertEquals(audit+1,count("audit_event"));
        var raw=json.writeValueAsString(body);
        for (String value:List.of(first,second,size,crust,extra,"Sem cebola","72.00","HIGHEST_PRICE"))
            assertEquals("IDEMPOTENCY_CONFLICT",code(send(waiter,path,raw.replace(value,switch(value) {
                case "Sem cebola" -> "Sem sal";
                case "72.00" -> "73.00";
                case "HIGHEST_PRICE" -> "AVERAGE_PRICE";
                default -> UUID.randomUUID().toString();
            }),409,key)));
        send(waiter,path,raw.replace(first,"temp").replace(second,first).replace("temp",second),409,key);
        queue("user_account",waiterId,()->sql.update("update user_account set auth_version=auth_version+1 where id=?",waiterId),
                ()->send(waiter,path,body,401,key));
    }

    @Test void shapeAndGradeIntegrity() throws Exception {
        var product=Map.of("name","Massa","destination","BAR","categoryId",cat,"version",0);
        call("PUT",PRODUCT+"/"+coffee,manager,product,400);
        var withPrice=new HashMap<String,Object>(product);
        withPrice.put("price","1.00");
        call("PUT",root,owner,withPrice,400);
        assertFalse(call("PUT",root,owner,product,200).has("price"));
        for (int limit:List.of(0,5))
            call("POST",root+"/sizes",manager,Map.of("name","A","maxFlavors",limit),400);
        var sibling=add(PRODUCT,Map.of("name","Outra","categoryId",cat,"destination","KITCHEN","type","PIZZA"));
        var otherSize=add(PRODUCT+"/"+sibling+"/sizes",Map.of("name","Grande","maxFlavors",1));
        call("POST",root+"/flavors",owner,flavor("B",Map.of("sizeId",otherSize,"price","1.00")),404);
        call("POST",root+"/flavors",owner,"{\"name\":\"B\",\"prices\":[{\"price\":null}]}",400);
        call("POST",root+"/flavors",owner," ".repeat(16385)+"{}",413);
        for (String statement:List.of(
                "update pizza_size set tenant_id=null where id='"+size+"'",
                "update pizza_size set product_id='"+sibling+"' where id='"+size+"'",
                "update addon_option set kind='ADDON' where id='"+crust+"'",
                "update pizza_flavor_price set pizza_size_id='"+otherSize+"' where flavor_id='"+first+"'",
                "update pizza_flavor_price set price=0 where flavor_id='"+first+"'",
                "insert into product_variant(id,tenant_id,product_id,price) values(gen_random_uuid(),'"+a+"','"+pizza+"',1)"))
            assertThrows(DataAccessException.class,()->sql.execute(statement));
        var order=open(false);
        var raw=json.writeValueAsString(mixed("HIGHEST_PRICE","72.00"));
        send(waiter,order+"/batches",raw.replace(size,otherSize),404);
        send(waiter,order+"/batches",raw.replace(pizza,coffee),400);
        send(waiter,order+"/batches",raw.replace(crust,"temp").replace(extra,crust).replace("temp",extra),400);
        assertEquals(0,count("order_batch"));
    }

    @Test void everySnapshotIsFrozen() throws Exception {
        send(waiter,open(false)+"/batches",mixed("HIGHEST_PRICE","72.00"),201);
        for (String assignment:List.of("item_type='SIMPLE'","pizza_size_id=null","size_name_snapshot='X'",
                "pricing_rule_snapshot='AVERAGE_PRICE'","base_price_snapshot=59,addons_price_snapshot=13",
                "flavor_count=3","option_count=3","product_name_snapshot='X'","notes=null","destination_snapshot='BAR'",
                "unit_price_snapshot=70,total_price_snapshot=140,addons_price_snapshot=10")) {
            assertThrows(DataAccessException.class,()->sql.update("update order_item set "+assignment+
                    " where tenant_id=? and item_type='PIZZA'",a));
        }
        for (String table:List.of("order_item_flavor","order_item_addon"))
            for (String statement:List.of("truncate "+table,"delete from "+table+" where false",
                    "update "+table+" set position=2 where false"))
                assertThrows(DataAccessException.class,()->sql.execute(statement));
    }

    @Test void sameUnitDifferentRuleAndMaximum() throws Exception {
        var path=open(false)+"/batches";
        var body=json.writeValueAsString(mixed("HIGHEST_PRICE","72.00")).replace("\""+first+"\",","");
        call("PUT",SETTINGS,owner,settings("0.00","05:00",0),200);
        assertEquals("PRICE_CHANGED",code(send(waiter,path,body,409)));
        send(waiter,path,body.replace("HIGHEST_PRICE","AVERAGE_PRICE"),201);
        var next=open(false)+"/batches";
        queue("product",UUID.fromString(pizza),()->call("PUT",root+"/sizes/"+size,manager,
                Map.of("name","Grande","maxFlavors",1,"version",0),200),
                ()->send(waiter,next,mixed("AVERAGE_PRICE","67.00"),409));
        assertEquals("PRODUCT_UNAVAILABLE",code(send(waiter,next,mixed("AVERAGE_PRICE","67.00"),409)));
    }

    private int reads() {
        return sql.queryForObject("""
                select sum(calls) from pg_stat_statements where query ilike 'select %'
                and query not like '%pg_stat_statements%'
                """,Integer.class);
    }

    @Test void dense() throws Exception {
        sql.execute("create extension if not exists pg_stat_statements");
        sql.update("""
                insert into product(tenant_id,id,category_id,name,type,destination)
                select ?,gen_random_uuid(),?,'Pizza '||n,'PIZZA','KITCHEN' from generate_series(1,50) n
                """,a,UUID.fromString(cat));
        for (String part:List.of("pizza_size","pizza_flavor","addon_option")) {
            boolean sizeRoot=part.equals("pizza_size"), option=part.equals("addon_option");
            sql.update("insert into "+part+"(tenant_id,id,product_id,name"+(sizeRoot?",max_flavors":option?",kind":"")+
                    ") select tenant_id,gen_random_uuid(),id,'Nome '||n"+(sizeRoot?",4":option?",case when n=1 then 'CRUST' else 'ADDON' end":"")+
                    " from product cross join generate_series(1,"+(sizeRoot?4:option?21:100)+") n where tenant_id=? and name like 'Pizza %'",a);
            if (!sizeRoot) {
                String key=option?"option":"flavor";
                sql.update("insert into pizza_"+key+"_price(tenant_id,product_id,"+key+"_id,pizza_size_id,price) "+
                        "select s.tenant_id,s.product_id,c.id,s.id,1 from pizza_size s join "+part+
                        " c using(tenant_id,product_id) where s.tenant_id=? and s.name like 'Nome %'",a);
            }
        }
        sql.execute("analyze pizza_size; analyze pizza_flavor_price; analyze pizza_option_price");
        var ids=sql.queryForList("select id from product where tenant_id=? and name like 'Pizza %'",String.class,a);
        var items=new ArrayList<Object>();
        int previous=0;
        for (int n:List.of(1,50)) {
            sql.execute("select pg_stat_statements_reset()");
            long start=System.nanoTime();
            var result=read("/orders/pizzas?ids="+String.join(",",ids.subList(0,n)));
            int calls=reads();
            assertEquals(5,calls);
            assertEquals(n,result.get("items").size());
            System.out.printf("CD006 grid n=%d reads=%d us=%d bytes=%d heap=%d%n",n,calls,(System.nanoTime()-start)/1000,
                    json.writeValueAsBytes(result).length,Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory());
            items.clear();
            for (var product:result.get("items")) {
                var flavors=new ArrayList<String>();
                for (var flavor:product.get("flavors")) if (flavors.size()<4) flavors.add(flavor.get("flavorId").asString());
                var options=new ArrayList<String>();
                String crustId="";
                for (var option:product.get("options")) {
                    if (option.get("kind").asString().equals("CRUST")) crustId=option.get("optionId").asString();
                    else options.add(option.get("optionId").asString());
                }
                items.add(Map.of("productId",product.get("productId").asString(),"quantity",1,"expectedUnitPrice","22.00",
                        "notes","A".repeat(250),"pizza",Map.of("sizeId",product.get("sizes").get(0).get("sizeId").asString(),
                        "flavorIds",flavors,"addonIds",options,"crustId",crustId,"expectedPricingRule","HIGHEST_PRICE")));
            }
            var order=open(false);
            var body=Map.of("version",0,"items",items);
            sql.execute("select pg_stat_statements_reset()");
            start=System.nanoTime();
            var sent=send(waiter,order+"/batches",body,201);
            calls=reads();
            System.out.printf("CD006 batch n=%d reads=%d us=%d bytes=%d%n",n,calls,(System.nanoTime()-start)/1000,json.writeValueAsBytes(body).length);
            assertEquals(n*22+".00",sent.get("subtotal").asString());
            if (n==1) previous=calls;
            else assertEquals(previous,calls);
        }
        for (int n:List.of(1,100)) {
            sql.execute("select pg_stat_statements_reset()");
            var page=read(PRODUCT+"/"+ids.getFirst()+"/flavors?size="+n);
            int calls=reads();
            assertEquals(n,page.get("items").size());
            assertEquals(5,calls);
            System.out.printf("CD006 management n=%d reads=%d%n",n,calls);
        }
        for (String query:List.of("select id from pizza_flavor where tenant_id=? and product_id=? order by name,id limit 100",
                "select pizza_size_id from pizza_flavor_price where tenant_id=? and product_id=? and active"))
            sql.queryForList("explain (analyze,buffers) "+query,String.class,a,UUID.fromString(ids.getFirst()))
                    .forEach(line->System.out.println("CD006 PLAN "+line));
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings={"category","product","size","flavor","option","price","remove","max"})
    void bothWinners(String change) throws Exception {
        var path=switch(change) {
            case "category" -> CAT+"/"+cat;
            case "product" -> root;
            case "size","max" -> root+"/sizes/"+size;
            case "option" -> root+"/options/"+extra;
            default -> root+"/flavors/"+second;
        };
        boolean category=change.equals("category");
        String lock=category?"category":"product";
        UUID target=UUID.fromString(category?cat:pizza);
        var sale=mixed("HIGHEST_PRICE","72.00");
        String firstOrder=open(false), secondOrder=open(false);
        for (int pass=0;pass<2;pass++) {
            int version=pass*2;
            boolean saleFirst=pass==0;
            String order=saleFirst?firstOrder:secondOrder;
            java.util.concurrent.Callable<?> edit=()->changeCatalog(path,change,version,false);
            java.util.concurrent.Callable<?> send=()->send(waiter,order+"/batches",sale,saleFirst?201:409);
            queue(lock,target,saleFirst?send:edit,saleFirst?edit:send);
            assertEquals("156.00",read(firstOrder).get("subtotal").asString());
            assertEquals("0.00",read(secondOrder).get("subtotal").asString());
            assertEquals(1,count("order_batch"));
            changeCatalog(path,change,version+1,true);
        }
        if (change.equals("remove")) {
            changeCatalog(path,change,4,false);
            queue(lock,target,()->changeCatalog(path,change,5,true),()->send(waiter,secondOrder+"/batches",sale,201));
            assertEquals(2,count("order_batch"));
        }
    }

    private Object changeCatalog(String path,String change,int version,boolean restore) throws Exception {
        if (change.equals("max")) return call("PUT",path,manager,Map.of("name","Grande","maxFlavors",restore?4:1,"version",version),200);
        if (change.equals("price")||change.equals("remove")) {
            Object cell=!restore&&change.equals("remove")?Map.of("sizeId",size,"unavailable",true):price(restore?"60.00":"65.00");
            return call("PUT",path,manager,Map.of("name","Portuguesa","prices",List.of(cell),"version",version),200);
        }
        return call("PATCH",path+"/status",manager,state(restore,version),200);
    }

    @Test void managersAndAudit() throws Exception {
        for (String path:List.of(root,root+"/sizes/"+size,root+"/flavors/"+first,root+"/options/"+extra)) {
            var edit=new HashMap<String,Object>(Map.of("version",0,"name","Editado"));
            if (path.equals(root)) edit.putAll(Map.of("categoryId",cat,"destination","KITCHEN"));
            else if (path.contains("sizes")) edit.put("maxFlavors",2);
            else edit.put("prices",List.of(price("9.00")));
            int events=count("audit_event");
            queue("product",UUID.fromString(pizza),()->call("PUT",path,manager,edit,200),
                    ()->call("PATCH",path+"/status",owner,state(false,0),409));
            assertEquals(events+1,count("audit_event"));
            edit.put("version",1);
            call("PUT",path,manager,edit,200);
            call("PATCH",path+"/status",manager,state(true,1),409);
            assertEquals(events+1,count("audit_event"));
        }
    }

    @Test void validationBeforeParentVersionAndComponents() throws Exception {
        String foreignCategory=call("POST",CAT,other,Map.of("name","Outra loja"),201).get("id").asString();
        String foreign=call("POST",PRODUCT,other,Map.of("categoryId",foreignCategory,"type","PIZZA",
                "destination","KITCHEN","name","Outra pizza"),201).get("id").asString();
        for (String product:List.of(foreign,coffee)) {
            String path=PRODUCT+"/"+product+"/sizes";
            for (var body:List.of(Map.of("name","   ","maxFlavors",5),Map.of("name","Grande","maxFlavors",5)))
                assertEquals("VALIDATION_ERROR",code(call("POST",path,owner,body,400)));
        }
        String path=root+"/flavors/"+first;
        call("PATCH",path+"/status",owner,state(false,0),200);
        assertEquals("VALIDATION_ERROR",code(call("PUT",path,owner,Map.of("name","   ","version",0,"prices",List.of()),400)));
        var invalid=json.writeValueAsString(mixed("HIGHEST_PRICE","72.00")).replace(pizza,coffee).replace(size,UUID.randomUUID().toString());
        assertEquals("VALIDATION_ERROR",code(send(waiter,open(false)+"/batches",invalid,400)));
        assertEquals(0,count("order_batch"));
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(booleans={true,false})
    void newCellAgainstSale(boolean saleFirst) throws Exception {
        String small=add(root+"/sizes",Map.of("name","Pequena","maxFlavors",1));
        var cell=Map.of("sizeId",small,"price","35.00");
        var edit=Map.of("name","Calabresa","version",0,"prices",List.of(cell));
        var choice=Map.of("sizeId",small,"flavorIds",List.of(first),"addonIds",List.of(),"expectedPricingRule","HIGHEST_PRICE");
        var item=Map.of("productId",pizza,"quantity",1,"expectedUnitPrice","35.00","pizza",choice);
        var body=Map.of("version",0,"items",List.of(item));
        String order=open(false),path=root+"/flavors/"+first;
        UUID key=UUID.randomUUID();
        java.util.concurrent.Callable<?> insert=()->call("PUT",path,manager,edit,200);
        java.util.concurrent.Callable<?> sale=()->{
            var response=send(waiter,order+"/batches",body,saleFirst?409:201,key);
            if (saleFirst) assertEquals("PRODUCT_UNAVAILABLE",code(response));
            return response;
        };
        queue("product",UUID.fromString(pizza),saleFirst?sale:insert,saleFirst?insert:sale);
        assertEquals(saleFirst?0:1,count("order_batch"));
        assertEquals(2,read(path).get("prices").size());
        assertEquals("35.00",send(waiter,order+"/batches",body,201,key).get("subtotal").asString());
        assertEquals(1,count("order_item_flavor"));
        assertTrue(read(order).toString().contains("Pequena"));
    }

    @Test void ruleChangeBetweenSalesOnDifferentOrders() throws Exception {
        String before=open(false),after=open(false);
        var old=mixed("HIGHEST_PRICE","72.00");
        queue("tenant_settings",a,
                ()->send(waiter,before+"/batches",old,201),
                ()->call("PUT",SETTINGS,owner,settings("0.00","05:00",0),200),
                ()->assertPriceChanged(after,old));
        assertEquals("0.00",read(after).get("subtotal").asString());
        send(waiter,after+"/batches",mixed("AVERAGE_PRICE","67.00"),201);
        var frozen=read(before);
        assertEquals("156.00",frozen.get("subtotal").asString());
        assertTrue(frozen.toString().contains("HIGHEST_PRICE"));
        var current=read(after);
        assertEquals("146.00",current.get("subtotal").asString());
        assertTrue(current.toString().contains("AVERAGE_PRICE"));
        assertEquals(2,count("order_batch"));
    }

    private String assertPriceChanged(String order,Object body) throws Exception {
        String error=code(send(waiter,order+"/batches",body,409));
        assertEquals("PRICE_CHANGED",error);
        return error;
    }

    @Test void writers() throws Exception {
        var order=open(false);
        queue("tenant_settings",a,()->call("PUT",SETTINGS,owner,settings("0.00","05:00",0),200),
                ()->send(waiter,order+"/batches",mixed("HIGHEST_PRICE","72.00"),409));
        queue("product",UUID.fromString(pizza),()->send(waiter,order+"/batches",mixed("AVERAGE_PRICE","67.00"),201),
                ()->call("PATCH",root+"/sizes/"+size+"/status",manager,state(false,0),200));
        assertEquals(0,read(menu).get("items").size());
        queue("product",UUID.fromString(pizza),()->call("PATCH",root+"/options/"+extra+"/status",manager,state(false,0),200),
                ()->call("PATCH",root+"/options/"+extra+"/status",owner,state(false,0),409));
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
        assertEquals(5, sql.queryForObject("select count(*) from flyway_schema_history where success", Integer.class));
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

    void queue(String table, UUID id, Callable<?>... tasks) throws Exception {
        try (var pool=Executors.newVirtualThreadPerTaskExecutor();var connection=dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try (var statement=connection.prepareStatement("select 1 from "+table+" where "+
                    (table.equals("tenant_settings")?"tenant_id":"id")+"=? for update")) {
                statement.setObject(1,id);
                assertTrue(statement.executeQuery().next());
                long start=System.nanoTime();
                var futures=new ArrayList<Future<?>>();
                for (var task:tasks) {
                    futures.add(pool.submit(task));
                    waiting(futures.size());
                }
                long release=System.nanoTime();
                connection.rollback();
                for (var future:futures) future.get(10,TimeUnit.SECONDS);
                System.out.printf("%s %s queue_ms=%d finish_ms=%d%n",getClass().getSimpleName(),table,(release-start)/1000000,(System.nanoTime()-release)/1000000);
            }
        }
    }

}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/ordering/BatchesTest.java

~~~~~~java
package br.com.comanda.ordering;

import java.math.BigDecimal;
import java.util.UUID;
import br.com.comanda.shared.ApiFailure;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BatchesTest {
    @Test void exactCentsAndLimit() {
        for (String price:new String[]{"0.01","999999999999.99"}) {
            var line=new Batches.Line(UUID.randomUUID(),999,price,null);
            assertEquals(new BigDecimal(price).multiply(BigDecimal.valueOf(999)),Batches.total(line,new BigDecimal(price)));
            assertThrows(ApiFailure.class,()->Batches.total(line,BigDecimal.TEN));
        }
        var max=new BigDecimal("999999999999999999.99");
        assertEquals(max,Batches.accumulate(max.subtract(BigDecimal.ONE),BigDecimal.ONE));
        assertThrows(ApiFailure.class,()->Batches.accumulate(max,new BigDecimal("0.01")));
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/ordering/PizzaPricingTest.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.catalog.PizzaPricing;
import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import static org.junit.jupiter.api.Assertions.*;

class PizzaPricingTest {
    private List<PizzaPricing.Part> parts(String prices) {
        return prices==null?List.of():Arrays.stream(prices.split(" ")).map(p->
                new PizzaPricing.Part(UUID.randomUUID(),"A",null,new BigDecimal(p))).toList();
    }
    @ParameterizedTest @CsvFileSource(resources="/pizza.csv")
    void exact(String rule,String flavors,String options,int quantity,String unit,String total) {
        var quote=PizzaPricing.calculate("G",4,rule,parts(flavors),parts(options));
        assertEquals(unit,quote.unit().toPlainString());
        assertEquals(total,quote.unit().multiply(BigDecimal.valueOf(quantity)).toPlainString());
    }
}

~~~~~~

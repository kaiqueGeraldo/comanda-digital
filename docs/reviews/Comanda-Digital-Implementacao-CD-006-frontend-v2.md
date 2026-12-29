# Revisão independente da implementação CD-006 · frontend v2

Atue como revisor técnico independente e responda em pt-BR. Avalie a entrega local de 29/12/2026 contra os 13 critérios da especificação CD-006 e suas ressalvas incorporadas. Reavalie o patch da segunda versão. No backend confira a precedência do erro 400 sobre a consulta de referências e as corridas envolvendo a criação de uma célula e a troca de regra entre vendas. No frontend confira campos de erro acessíveis, paginação da grade com revisão atualizada, conflito de edição e limites de quantidade. Este volume reúne o frontend. Consulte o volume complementar para cruzar contratos. Revise o contrato e a filtragem do BFF, a gestão em telas estreitas e largas, a aritmética BigInt, a revisão de preço, regra e tamanho, o isolamento de rascunhos, as intenções congeladas e a recuperação após perda da resposta. Verifique teclado, foco, composição no KDS e no caixa, reconciliação e ausência de dados financeiros em Prontos e na cozinha.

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

## comanda-digital-frontend/src/app/alterar-senha/page.tsx

~~~~~~tsx
import { Brand } from "../../components/ui";
import { Retry } from "../../retry";
import { destination } from "../../session";
import { access } from "../../access";
import { SessionForm, Logout } from "../../components";
export default async function Change() {
  const user = await access("change");
  if (!user) return <Retry />;
  return (
    <div className="auth">
      <Brand />
      <section>
        <SessionForm change requiredChange={user?.mustChangePassword} />
        {!user?.mustChangePassword && <a href={destination(user)}>Voltar ao início</a>}
        <Logout />
      </section>
    </div>
  );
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
  ["SIZE_CONFLICT","Esse tamanho já existe."],["FLAVOR_CONFLICT","Esse sabor já existe."],
  ["OPTION_CONFLICT","Essa opção já existe."],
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
    .filter(key => /^(type|pizza|sizeId|flavorIds|addonIds|expectedPricingRule|crustId|maxFlavors|kind|prices|unavailable|optionId|flavorId|items|notes|quantity|productId|expectedUnitPrice|tableId|customerLabel|serviceType|reason|method|receivedAmount|overrideReason|overridePendingProduction|productionStatus|ids|id|page|size|version|active|role|temporaryPassword|label|capacity|categoryId|destination|price|serviceFeePercentage|pizzaPricingRule|allowWaiterCloseOrder|businessDayStart|email|password|currentPassword|newPassword|name|displayName|slug|timezone|owner\.(name|email|temporaryPassword))$/.test(key))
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
    if (large && (op || store)) return problem(413,"PAYLOAD_TOO_LARGE","Envie menos dados.");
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

## comanda-digital-frontend/src/app/caixa/page.tsx

~~~~~~tsx
import { access } from "../../access";
import { Retry } from "../../retry";
import { Workstation } from "../../operations/workstation";

export default async function Page() {
  const user=await access("caixa");
  return user?<Workstation area="caixa" user={user}/>:<Retry/>;
}

~~~~~~

## comanda-digital-frontend/src/app/cozinha/page.tsx

~~~~~~tsx
import { access } from "../../access";
import { Retry } from "../../retry";
import { Workstation } from "../../operations/workstation";

export default async function Page() {
  const user=await access("cozinha");
  return user?<Workstation area="cozinha" user={user}/>:<Retry/>;
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/cardapio/page.tsx

~~~~~~tsx
import { Panel } from "../panel";

export const dynamic = "force-dynamic";

export default function Page() {
  return <Panel area="cardapio" />;
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/configuracoes/page.tsx

~~~~~~tsx
import { Panel } from "../panel";

export const dynamic = "force-dynamic";

export default function Page() {
  return <Panel area="configuracoes" />;
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/editor.tsx

~~~~~~tsx
"use client";

import { type FormEvent, useEffect, useId, useRef, useState } from "react";
import { Submit } from "../../components";
import { type Action, type Page, type Row, decimal, localized, names, roles, rules, destinations } from "./model";
import { Pager, useStore } from "./pagination";

type Failure = {code:string; message:string; fields?:Record<string,string>};

function CategoryPicker({row,error}:{row?:Row; error?:string}) {
  const [page,setPage] = useState(0);
  const [choice,choose] = useState({id:row?.categoryId,name:row?.categoryName});
  const {data,notice} = useStore<Page>("categories?active=true&page="+page,0);
  return <div>
    <label htmlFor="categoryId">Categoria</label>
    <select name="categoryId" id="categoryId" value={choice.id ?? ""} aria-invalid={!!error}
      aria-describedby={error?"categoryId-error":undefined} onChange={event => {
        const selected = event.target.selectedOptions[0];
        choose({id:selected.value,name:selected.text});
      }}>
      <option value="">Escolha uma categoria</option>
      {choice.id && !data?.items.some(c => c.id===choice.id) && <option value={choice.id}>{choice.name}</option>}
      {data?.items.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
    </select>
    {error && <p className="error" id="categoryId-error">{error}</p>}
    {notice}
    {data && !data.totalElements && <p>Crie ou reative uma categoria para cadastrar produtos.</p>}
    {data && data.totalElements>data.size && <Pager data={data} setPage={setPage} />}
  </div>;
}

export function Editor({action,owner,finish}:{action:Action; owner:boolean; finish:(message?:string)=>void}) {
  const {resource,row,status} = action;
  const [type,chooseType]=useState(row?.type??"SIMPLE");
  const dialog = useRef<HTMLDialogElement>(null);
  const titleId = useId();
  const pending = useRef(false);
  const [busy,setBusy] = useState(false);
  const [failure,fail] = useState<Failure>();
  const [confirm,ask] = useState(false);
  const reload = failure && ["STALE_VERSION","UNCERTAIN","NOT_FOUND","INVALID_TRANSITION","CATEGORY_INACTIVE"].includes(failure.code);
  const verb = status ? row?.active ? "Desativar" : "Ativar" : row ? "Editar" : "Cadastrar";
  const target = row?.name ?? row?.label;

  useEffect(() => {
    const modal = dialog.current!;
    modal.showModal();
    return () => modal.close();
  },[]);
  useEffect(() => {
    const modal = dialog.current!;
    if (busy) return;
    if (failure) (modal.querySelector<HTMLElement>('[aria-invalid="true"]') ?? modal.querySelector<HTMLElement>('[role="alert"]'))?.focus();
    else if (confirm) modal.querySelector<HTMLElement>('[data-confirm]')?.focus();
  },[failure,busy,confirm]);

  function forget() {
    const password = dialog.current?.querySelector<HTMLInputElement>('input[type="password"]');
    if (password) password.value="";
  }
  function close(message?:string) {
    forget();
    dialog.current?.close();
    finish(message);
  }

  async function submit(event:FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (pending.current || reload) return;
    const form = event.currentTarget;
    const values = Object.fromEntries(new FormData(form));
    const body: Record<string,unknown> = status ? {active:!row!.active} : {...values};
    if (row) body.version=row.version;
    const fields:Record<string,string> = {};
    for (const [key,value] of Object.entries(values)) {
      const text = String(value);
      if (!text.trim()) fields[key]="Preencha este campo.";
      if (key === "price" || key === "serviceFeePercentage") {
        const amount = decimal(text);
        if (!amount || (key==="price" ? amount==="0.00" || amount.length>15 :
          amount.length>6 || (amount.length===6 && amount!=="100.00")))
          fields[key]=key==="price"?"Informe um preço positivo com até duas casas decimais.":"Informe de 0 a 100 com até duas casas decimais.";
        body[key]=amount;
      }
      if (key==="capacity") {
        if (!/^\d+$/.test(text) || Number(text)<1 || Number(text)>2147483647) fields[key]="Use um inteiro positivo até 2147483647.";
        body[key]=Number(text);
      }
    }
    if (resource==="settings") body.allowWaiterCloseOrder=values.allowWaiterCloseOrder==="true";
    if (Object.keys(fields).length) {
      forget();
      fail({code:"VALIDATION_ERROR",message:"Confira os dados informados.",fields});
      return;
    }
    if (!status && resource==="team" && row && !confirm &&
        (row.role!==values.role || row.email!==String(values.email).trim().toLowerCase())) {
      fail(undefined);
      ask(true);
      return;
    }
    pending.current=true;
    setBusy(true);
    fail(undefined);
    try {
      const path="/api/store/"+resource+(row?.id?"/"+row.id:"")+(status?"/status":"");
      const response=await fetch(path,{method:status?"PATCH":row?"PUT":"POST",
        headers:{"Content-Type":"application/json"},body:JSON.stringify(body)});
      if (response.status===401) return location.replace("/login");
      if (response.status===403) return location.reload();
      if (response.ok) return close(status?"Situação atualizada.":"Dados salvos.");
      if (response.status>=500) throw new Error();
      fail(await response.json());
    } catch {
      fail({code:"UNCERTAIN",message:"Resultado incerto. Recarregue os dados antes de tentar novamente."});
    } finally {
      forget();
      pending.current=false;
      setBusy(false);
      ask(false);
    }
  }

  function field(name:string,label:string,value?:string|number,options?:Record<string,string>) {
    const error=failure?.fields?.[name];
    const props={name,id:name,defaultValue:value,required:true,"aria-invalid":!!error,"aria-describedby":error?name+"-error":undefined};
    const password=name==="temporaryPassword";
    return <div>
      <label htmlFor={name}>{label}</label>
      {options ? <select {...props}>{Object.entries(options).map(([key,title]) => <option key={key} value={key}>{title}</option>)}</select> :
        <input {...props} type={password?"password":name==="email"?"email":name==="businessDayStart"?"time":"text"}
          inputMode={name==="capacity"?"numeric":["price","serviceFeePercentage"].includes(name)?"decimal":undefined}
          autoComplete={password?"new-password":"off"} />}
      {error && <p id={name+"-error"} className="error">{error}</p>}
    </div>;
  }

  return <dialog className="editor" ref={dialog} aria-labelledby={titleId} onCancel={event => {
    event.preventDefault();
    if (!pending.current) close(reload?"":undefined);
  }}>
    <h2 id={titleId}>{verb} {names[resource]}</h2>
    <form noValidate onSubmit={submit}>
      {status ? <p>{verb} <strong>{target}</strong>?
        {resource==="categories" && row?.active && " Os produtos desta categoria ficarão indisponíveis."}
        {resource==="team" && row?.active && " Todas as sessões desta pessoa serão encerradas."}</p> :
        <div className={confirm?"hidden":""}>
        <fieldset disabled={busy || reload}>
          {resource==="settings" ? <>
            {field("serviceFeePercentage","Taxa de serviço (%)",localized(row?.serviceFeePercentage))}
            {field("pizzaPricingRule","Preço da pizza",row?.pizzaPricingRule,rules)}
            {field("allowWaiterCloseOrder","Permitir que o garçom receba e feche a comanda",String(row?.allowWaiterCloseOrder),{false:"Não",true:"Sim"})}
            {field("businessDayStart","Início do dia operacional",row?.businessDayStart)}
          </> : resource==="tables" ? <>
            {field("label","Identificação",row?.label)}
            {field("capacity","Capacidade",row?.capacity)}
          </> : field("name","Nome",row?.name)}
          {resource==="team" && <>
            {field("email","E-mail",row?.email)}
            {field("role","Perfil",row?.role ?? "WAITER",Object.fromEntries(Object.entries(roles).filter(([key]) =>
              key!=="OWNER" && (key!=="MANAGER" || owner))))}
            {!row && <>{field("temporaryPassword","Senha temporária")}
              <p>Use pelo menos 8 caracteres e até 72 bytes. Entregue a senha fora do sistema. A troca será obrigatória no primeiro acesso.</p></>}
          </>}
          {resource==="products" && <>
            <CategoryPicker row={row} error={failure?.fields?.categoryId} />
            {field("destination","Destino",row?.destination,destinations)}
            {row?<p>{type==="PIZZA"?"Pizza":"Simples"}</p>:<label>Tipo<select name="type" value={type} onChange={e=>chooseType(e.target.value)}>
              <option value="SIMPLE">Simples</option><option value="PIZZA">Pizza</option></select></label>}
            {type==="SIMPLE"&&field("price","Preço (R$)",localized(row?.price))}
          </>}
        </fieldset>
        </div>}
      {confirm && <p tabIndex={-1} data-confirm>Alterar o perfil ou e-mail de {target} encerrará todas as sessões dessa pessoa.</p>}
      {failure && <p role="alert" tabIndex={-1} className="error">{failure.message}</p>}
      <div className="actions">
        {reload ? <button type="button" onClick={() => close("")}>Recarregar dados</button> : <>
          <button type="button" disabled={busy} onClick={() => close()}>Cancelar</button>
          <Submit busy={busy}>{status || confirm?"Confirmar":"Salvar"}</Submit>
        </>}
      </div>
    </form>
  </dialog>;
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/equipe/page.tsx

~~~~~~tsx
import { Panel } from "../panel";

export const dynamic = "force-dynamic";

export default function Page() {
  return <Panel area="equipe" />;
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

## comanda-digital-frontend/src/app/gestao/management.tsx

~~~~~~tsx
"use client";

import { Badge, Toast, Select, EmptyState } from "../../components/ui";
import { Plus } from "lucide-react";
import { useState } from "react";
import type { Resource } from "../../store-contracts";
import { type Action, type Page, type Row, roles, names, rules, destinations, localized } from "./model";
import { Pager, useStore } from "./pagination";
import { PizzaManagement } from "./pizza-management";
import { Editor } from "./editor";

type Open = (action: Action) => void;

export function Management({ area, owner }: {area:string; owner:boolean}) {
  const [action,open] = useState<Action>();
  const [revision,refresh] = useState(0);
  const [toast,announce] = useState("");
  const props = {owner,revision,open:(next:Action) => { announce(""); open(next); }};
  return <>
    {toast && <Toast>{toast}</Toast>}
    {area === "configuracoes" ? <Settings {...props} /> : area === "cardapio" ? <>
      <h2>Categorias</h2><Collection {...props} resource="categories" />
      <h2>Produtos</h2><Collection {...props} resource="products" />
    </> : <Collection {...props} resource={area === "equipe" ? "team" : "tables"} />}
    {action && <Editor action={action} owner={owner} finish={message => {
      open(undefined);
      if (message !== undefined) { announce(message); refresh(revision+1); }
    }} />}
  </>;
}

type Props = { revision:number; owner:boolean; open:Open };

function Settings({revision,owner,open}: Props) {
  const {data:row,notice} = useStore<Row>("settings",revision);
  if (!row) return notice;
  return <>
    <p className="subtitle">Maior preço e Preço médio afetam apenas novos envios de pizza.</p>
    <div className="actions">{owner ? <button className="primary" onClick={() => open({resource:"settings",row})}>Editar configurações</button> :
      <p className="subtitle">Somente o proprietário pode editar as configurações.</p>}</div>
    <dl className="settings">
      <dt>Unidade</dt><dd>{row.displayName}</dd>
      <dt>Fuso horário</dt><dd>{row.timezone}</dd>
      <dt>Taxa de serviço (%)</dt><dd>{localized(row.serviceFeePercentage)}%</dd>
      <dt>Preço da pizza</dt><dd>{rules[row.pizzaPricingRule!]}</dd>
      <dt>Permitir que o garçom receba e feche a comanda</dt><dd>{row.allowWaiterCloseOrder?"Sim":"Não"}</dd>
      <dt>Início do dia operacional</dt><dd>{row.businessDayStart}</dd>
    </dl>

  </>;
}

const columns = {
  team:["E-mail","Perfil"], tables:["Capacidade"], categories:[], products:["Categoria","Preço","Destino"],
};
const listTitles = {team:"Equipe",tables:"Mesas",categories:"Categorias",products:"Produtos"};

function Collection({resource,revision,open}: Props & {resource:Exclude<Resource,"settings">}) {
  const [pizza,configure]=useState<Row>();
  const [changes,update]=useState(0);
  const [page,setPage] = useState(0);
  const [filter,setFilter] = useState("");
  const {data,notice} = useStore<Page>(resource+"?page="+page+(filter?"&active="+filter:""),revision+changes);
  const headers = columns[resource];
  return <>
    {pizza&&<PizzaManagement product={pizza} close={()=>{configure(undefined);update(changes+1);}}/>}
    <div className="toolbar">
      <button className="primary" onClick={() => open({resource})}><Plus/>Cadastrar {names[resource]}</button>
      <label>Situação <Select value={filter} onChange={e => {setFilter(e.target.value);setPage(0);}}>
        <option value="">Todas</option><option value="true">Ativos</option><option value="false">Inativos</option>
      </Select></label>
    </div>
    {notice}
    {data && <>
      {!data.items.length ? <EmptyState>Nenhum cadastro nesta página.</EmptyState> :
        <table aria-label={listTitles[resource]}><thead><tr>
          <th>{resource === "tables" ? "Identificação" : "Nome"}</th>
          {headers.map(title => <th key={title}>{title}</th>)}<th>Situação</th><th>Ações</th>
        </tr></thead><tbody>{data.items.map(row => {
          const values = resource === "team" ? [row.email,roles[row.role!]] : resource === "tables" ? [row.capacity] :
            resource === "products" ? [row.categoryName,row.type==="PIZZA"?"Pizza":"R$ "+localized(row.price),destinations[row.destination!]] : [];
          return <tr key={row.id}>
            <th scope="row">{row.label ?? row.name}
              {row.type==="PIZZA"&&row.active&&row.categoryActive&&!row.available&&<p>Cadastre um tamanho e um sabor com preço para começar a vender</p>}</th>
            {values.map((value,i) => <td key={headers[i]} data-label={headers[i]}>{value}</td>)}
            <td><Badge state={row.active?"ACTIVE":"INACTIVE"}>{row.active?"Ativo":"Inativo"}</Badge>
              {row.active && row.categoryActive === false && <p>Indisponível por categoria inativa</p>}</td>
            <td>{row.role !== "OWNER" && <div className="actions">
              {row.type==="PIZZA"&&<button onClick={()=>configure(row)}>Configurar pizza</button>}
              <button onClick={() => open({resource,row})}>Editar</button>
              <button onClick={() => open({resource,row,status:true})}>{row.active?"Desativar":"Ativar"}</button>
            </div>}</td>
          </tr>;
        })}</tbody></table>}
      <Pager data={data} setPage={setPage} />
    </>}
  </>;
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/mesas/page.tsx

~~~~~~tsx
import { Panel } from "../panel";

export const dynamic = "force-dynamic";

export default function Page() {
  return <Panel area="mesas" />;
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/model.ts

~~~~~~ts
import type { Resource } from "../../store-contracts";

export type Row = { version:number; id?:string; active?:boolean; name?:string; label?:string;
  role?:string; email?:string; capacity?:number; categoryId?:string; categoryName?:string; categoryActive?:boolean;
  type?:string;available?:boolean;kind?:string;maxFlavors?:number;prices?:{sizeId:string;price:string}[];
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

## comanda-digital-frontend/src/app/gestao/page.tsx

~~~~~~tsx
import { Panel } from "./panel";

export const dynamic = "force-dynamic";

export default function Page() {
  return <Panel />;
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/pagination.tsx

~~~~~~tsx
"use client";
import { useEffect, useState } from "react";
import type { Page } from "./model";

export function useStore<T>(path: string, revision: number, enabled=true) {
  const [result,setResult] = useState<{ key:string; data?:T }>();
  const [retry,setRetry] = useState(0);
  const key = path+"#"+revision+"-"+retry;
  useEffect(() => {
    if(!enabled) return;
    const controller = new AbortController();
    async function load() {
      try {
        const response = await fetch("/api/store/"+path,{cache:"no-store",signal:controller.signal});
        if (response.status === 401) return location.replace("/login");
        if (response.status === 403) return location.reload();
        if (!response.ok) throw new Error();
        const data = await response.json();
        if (!controller.signal.aborted) setResult({key,data});
      } catch {
        if (!controller.signal.aborted) setResult({key});
      }
    }
    void load();
    return () => controller.abort();
  },[path,key,enabled]);
  const data = result?.key === key ? result.data : undefined;
  const notice = result?.key !== key ? <p role="status">Carregando…</p> : !data ?
    <div role="alert">Não foi possível carregar os dados. <button type="button" onClick={() => setRetry(retry+1)}>Tentar novamente</button></div> : null;
  return {data,notice};
}

export function Pager({data,setPage}:{data:Page; setPage:(n:number)=>void}) {
  return <div className="actions">
    <button type="button" disabled={!data.page} onClick={() => setPage(data.page-1)}>Anterior</button>
    <span>Página {data.page+1} · {data.totalElements} no total</span>
    <button type="button" disabled={(data.page+1)*data.size>=data.totalElements} onClick={() => setPage(data.page+1)}>Próxima</button>
  </div>;
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/panel.tsx

~~~~~~tsx
import { access } from "../../access";
import { Retry } from "../../retry";
import { Shell, Shortcuts } from "../../components/shell";
import { Management } from "./management";
import { HistoryGuard } from "./history";

const areas = {
  configuracoes: "Configurações da loja",
  equipe: "Equipe",
  mesas: "Mesas",
  cardapio: "Cardápio",
};

export async function Panel({ area }: { area?: keyof typeof areas }) {
  const user = await access("gestao");
  if (!user) return <Retry />;
  const owner = user.role === "OWNER";
  const descriptions = {
    configuracoes: "Confira as regras da unidade e o início do dia operacional.",
    equipe: "Organize os perfis e acessos da equipe.",
    mesas: "Defina a identificação e a capacidade das mesas.",
    cardapio: "Organize as categorias e os produtos oferecidos na loja.",
  };
  return (
    <Shell
      user={{ name: user.name, role: user.role, tenantName: user.tenantName }}
      path={area ? "/gestao/" + area : "/gestao"}
    >
      <HistoryGuard />
      <h1>{area ? areas[area] : "Visão geral"}</h1>
      <p className="subtitle">
        {area ? descriptions[area] : "Olá, " + user.name + ". Escolha uma área para começar."}
      </p>
      {area ? <Management area={area} owner={owner} /> : <Shortcuts />}
    </Shell>
  );
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/pizza-management.tsx

~~~~~~tsx
import { useId, useRef, useState, type FormEvent } from "react";
import { Button, Input, Select, EmptyState, Badge, Toast } from "../../components/ui";
import { Modal } from "../../components/ui/modal";
import { Pager, useStore } from "./pagination";
import { decimal, localized, type Row, type Page } from "./model";

const tabs={sizes:"Tamanhos",flavors:"Sabores",options:"Bordas e adicionais"};
const singular={sizes:"tamanho",flavors:"sabor",options:"opção"};
type Section=keyof typeof tabs;
type Edit={row?:Row;status?:boolean};
export function PizzaManagement({product,close}:{product:Row;close:()=>void}){
  const [section,select]=useState<Section>("sizes");
  const [page,go]=useState(0);
  const [revision,refresh]=useState(0);
  const [edit,open]=useState<Edit>();
  const [message,announce]=useState("");
  const base="products/"+product.id;
  const {data,notice}=useStore<Page>(base+"/"+section+"?page="+page,revision);
  const parent=useStore<Row>(base,revision);
  return <Modal title={product.name!} dismiss={close} closeButton variant="sheet">
    <div className="stack">
      {parent.notice}
      {parent.data&&<p>{parent.data.available?"Disponível para venda":!parent.data.categoryActive?"Categoria inativa":
        !parent.data.active?"Produto inativo":"Cadastre um tamanho e um sabor com preço para começar a vender"}</p>}
      <div className="actions">{(Object.keys(tabs) as Section[]).map(key=>
        <button key={key} aria-pressed={section===key} className={key===section?"primary":""}
          onClick={()=>{select(key);go(0);announce("");}}>{tabs[key]}</button>)}</div>
      {message&&<Toast>{message}</Toast>}
      <Button onClick={()=>open({})}>Cadastrar {singular[section]}</Button>
      {notice}
      {data&&!data.items.length&&<EmptyState>Nenhum cadastro nesta página.</EmptyState>}
      {data?.items.map(row=><article className="card" key={row.id}>
        <strong>{row.name}</strong> <Badge state={row.active?"ACTIVE":"INACTIVE"}>{row.active?"Ativo":"Inativo"}</Badge>
        <p>{section==="sizes"?"Máximo de sabores · "+row.maxFlavors:
          (section==="options"?(row.kind==="CRUST"?"Borda · ":"Adicional · "):"")+row.prices!.length+" preço(s)"}</p>
        <div className="actions"><button onClick={()=>open({row})}>Editar</button>
          <button onClick={()=>open({row,status:true})}>{row.active?"Desativar":"Ativar"}</button></div>
      </article>)}
      {data&&<Pager data={data} setPage={go}/>}
    </div>
    {edit&&<ComponentEditor {...edit} section={section} base={base} finish={message=>{
      open(undefined);
      if(message!==undefined){refresh(revision+1);announce(message);}
    }}/>}
  </Modal>;
}

function ComponentEditor({row,status,section,base,finish}:Edit&{section:Section;base:string;finish:(message?:string)=>void}){
  const [busy,setBusy]=useState(false);
  const lock=useRef(false);
  const errorId=useId();
  const [error,fail]=useState("");
  const [reload,stale]=useState(false);
  const [page,go]=useState(0);
  const [current,setCurrent]=useState(row);
  const [values,set]=useState<Record<string,string>>({});
  const [saved,mark]=useState(false);
  const [name,rename]=useState(row?.name??"");
  const grid=!status&&section!=="sizes";
  const sizes=useStore<Page>(base+"/sizes?size=3&page="+page,0,grid);
  const original=new Map(current?.prices?.map(c=>[c.sizeId,c.price]));
  const changed=Object.entries(values).filter(([id,v])=>(v?decimal(v):undefined)!==original.get(id));
  const dirty=changed.length>0||name!==(current?.name??"");
  const verb=status?row?.active?"Desativar":"Ativar":current?"Editar":"Cadastrar";
  const close=()=>{if(!lock.current)finish(current!==row||reload?"":undefined);};
  async function submit(event:FormEvent<HTMLFormElement>){
    event.preventDefault();
    if(lock.current||reload) return;
    const form=event.currentTarget;
    const fields=new FormData(form);
    const body:Record<string,unknown>=status?{active:!row!.active}:{name};
    if(current) body.version=current.version;
    if(!status&&section==="sizes") body.maxFlavors=Number(fields.get("maxFlavors"));
    if(!status&&section==="options"&&!current) body.kind=fields.get("kind");
    if(grid){
      const prices=[];
      for(const [sizeId,value] of changed){
        const price=decimal(value);
        if(value&&(!price||price.length>15||section==="flavors"&&price==="0.00")){
          const field=form.elements.namedItem(sizeId) as HTMLInputElement;
          field.setAttribute("aria-invalid","true");
          field.focus();
          fail("Confira o preço. Use até duas casas decimais e valor positivo para sabores.");
          return;
        }
        prices.push(value?{sizeId,price}:{sizeId,unavailable:true});
      }
      body.prices=prices;
    }
    lock.current=true;setBusy(true);fail("");
    try{
      const response=await fetch("/api/store/"+base+"/"+section+(current?"/"+current.id:"")+(status?"/status":""),{
        method:status?"PATCH":current?"PUT":"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify(body)});
      if(response.status===401) return location.replace("/login");
      if(response.status===403) return location.reload();
      if(response.status>=500) throw new Error();
      const data=await response.json();
      if(!response.ok){fail(data.message);stale(["STALE_VERSION","NOT_FOUND"].includes(data.code));return;}
      if(grid&&sizes.data!.totalElements>sizes.data!.size){
        setCurrent(data);set({});mark(true);
      }else finish("Cadastro atualizado.");
    }catch{fail("Resultado incerto. Recarregue os dados.");stale(true);}
    finally{lock.current=false;setBusy(false);}
  }
  return <Modal title={verb+" "+singular[section]} dismiss={close}>
    <form onSubmit={submit} className="stack">
      <fieldset disabled={busy||reload} className="stack">
        {status?<p>{verb} <strong>{row?.name}</strong>?</p>:<>
          <label>Nome<Input required maxLength={150} pattern="\S(.*\S)?" title="Use um nome sem espaços no início ou no fim." value={name} onChange={e=>rename(e.target.value)}/></label>
          {section==="sizes"&&<label>Máximo de sabores<Select name="maxFlavors" defaultValue={row?.maxFlavors??1}>
            {[1,2,3,4].map(n=><option key={n}>{n}</option>)}</Select></label>}
          {section==="options"&&!current&&<label>Tipo<Select name="kind"><option value="CRUST">Borda</option>
            <option value="ADDON">Adicional</option></Select></label>}
          {grid&&<>
            <p>Deixe em branco para indisponível. {section==="options"&&"0,00 é grátis."} Desativar um tamanho preserva o preço.</p>
            {sizes.notice}
            {sizes.data&&<>
              {!sizes.data.items.length&&<p>Sem tamanhos cadastrados.</p>}
              <table className="price-grid"><thead><tr>{sizes.data.items.map(s=><th key={s.id}>{s.name}{!s.active&&" (inativo)"}</th>)}</tr></thead>
                <tbody><tr>{sizes.data.items.map(s=>{
                  const id=s.id!,before=localized(original.get(id)),value=values[id]??before;
                  return <td key={id} data-label={s.name+(s.active?"":" (inativo)")}>
                    <Input name={id} aria-label={"Preço · "+s.name} inputMode="decimal" value={value} aria-describedby={error ? errorId : undefined}
                      onChange={e=>{e.target.removeAttribute("aria-invalid");set({...values,[id]:e.target.value});mark(false);}}/>
                    {before!==value&&<small>{before||"Indisponível"} → {value||"Indisponível"}</small>}
                  </td>;
                })}</tr></tbody></table>
              {sizes.data.totalElements>sizes.data.size&&<>
                {dirty&&<p>Salve antes de mudar de página.</p>}
                <fieldset disabled={dirty}><Pager data={sizes.data} setPage={go}/></fieldset>
              </>}
            </>}
          </>}
        </>}
      </fieldset>
      {saved&&<Toast>Preços salvos.</Toast>}
      {error && <p id={errorId} role="alert" className="error">{error}</p>}
      <div className="actions"><button type="button" disabled={busy} onClick={close}>{reload?"Recarregar dados":saved?"Concluir":"Cancelar"}</button>
        {!reload&&<Button type="submit" disabled={busy||grid&&!sizes.data}>{status?"Confirmar":"Salvar"}</Button>}</div>
    </form>
  </Modal>;
}

~~~~~~

## comanda-digital-frontend/src/app/inicio/page.tsx

~~~~~~tsx
import { Retry } from "../../retry";
import { access } from "../../access";

export default async function Home() {
  await access("home");
  return <Retry />;
}

~~~~~~

## comanda-digital-frontend/src/app/layout.tsx

~~~~~~tsx
import "./shell.css";
import "../operations/operations.css";
import "./style.css";
import { Plus_Jakarta_Sans } from "next/font/google";
import type { ReactNode } from "react";

const jakarta = Plus_Jakarta_Sans({ subsets: ["latin"], display: "swap" });
export const metadata = { title: "Comanda Digital" };

export default function Layout({ children }: { children: ReactNode }) {
  return (
    <html lang="pt-BR">
      <body className={jakarta.className}>
        <main>{children}</main>
      </body>
    </html>
  );
}

~~~~~~

## comanda-digital-frontend/src/app/login/page.tsx

~~~~~~tsx
import { Brand } from "../../components/ui";
import { access } from "../../access";
import { SessionForm } from "../../components";
export default async function Login({ searchParams }: { searchParams: Promise<{ aviso?: string }> }) {
  await access("login");
  const { aviso } = await searchParams;
  return (
    <div className="auth">
      <Brand />
      <section>
        <SessionForm
          notice={
            aviso === "senha"
              ? "Senha alterada. Entre com a nova senha."
              : aviso === "saida"
                ? "Sessão local removida. Não foi possível confirmar a saída nos outros dispositivos."
                : undefined
          }
        />
      </section>
    </div>
  );
}

~~~~~~

## comanda-digital-frontend/src/app/page.tsx

~~~~~~tsx
export { default } from "./inicio/page";

~~~~~~

## comanda-digital-frontend/src/app/salao/page.tsx

~~~~~~tsx
import { access } from "../../access";
import { Retry } from "../../retry";
import { Workstation } from "../../operations/workstation";

export default async function Page() {
  const user=await access("salao");
  return user?<Workstation area="salao" user={user}/>:<Retry/>;
}

~~~~~~

## comanda-digital-frontend/src/app/shell.css

~~~~~~css
.shell aside {display:none}
.workspace {padding:clamp(16px,3vw,48px)}
.mobile-bar {background:var(--surface);padding:6px 12px;border-bottom:1px solid var(--border);height:60px}
.mobile-bar strong,.top>strong {white-space:nowrap;text-overflow:ellipsis;overflow:hidden}
.drawer {margin:0 auto 0 0;height:100dvh;max-height:100dvh;width:min(312px,90%);border-radius:0;padding:16px}
.sidebar {display:flex;flex-direction:column;gap:20px;flex:1}
.sidebar nav,.sidebar footer,dialog footer {display:grid;gap:4px}
.sidebar h3 {font-size:11px;letter-spacing:.1em;text-transform:uppercase;color:var(--secondary);margin:0 12px 6px}
.unit,.profile {background:var(--canvas);padding:12px;border-radius:12px;font-size:14px;font-weight:650}
.sidebar a,footer a,footer .exit {justify-content:start;padding:10px 12px;color:var(--secondary);width:100%}
.sidebar a[aria-current],.sidebar a:hover,footer .exit {background:var(--tint);color:var(--hover)}
footer .exit {background:transparent}
.sidebar footer {margin-top:auto;padding-top:16px;border-top:1px solid var(--border)}
.profile p {font-size:12px;font-weight:500}
.profile>svg {width:28px;height:28px}
.workspace>h2,.workspace nav>h2 {margin:28px 0 14px}
.shortcuts,.totals {display:grid;gap:16px;grid-template-columns:repeat(auto-fit,minmax(min(100%,210px),1fr))}
.shortcuts a {display:block;color:var(--ink);padding:22px}
.shortcuts a:hover {border-color:var(--primary);box-shadow:0 8px 24px #0f172a0a}
.shortcuts .row {color:var(--muted);margin-bottom:22px}
.shortcuts span {display:grid;place-items:center;width:44px;height:44px;border-radius:14px;background:var(--tint);color:var(--primary)}
.shortcuts strong {font-size:17px}
.shortcuts p {font-size:14px;font-weight:500;margin-top:6px}
.totals dd {font-size:36px}
.totals div:nth-child(2) dd {color:var(--success)}
.toolbar {margin-bottom:18px}
.toolbar select {width:auto;margin:0 0 0 6px}
.toolbar button {order:1}
.toolbar .subtitle {margin-bottom:0}
.settings {margin-top:16px}
.settings dd {font-size:16px;padding-bottom:16px}
.workspace table {width:100%;table-layout:fixed;text-align:left;border-collapse:separate;border-spacing:0;padding:0;overflow:hidden;font-size:14px}
.workspace th,.workspace td {padding:14px 10px;border-bottom:1px solid var(--border)}
.workspace thead {background:#f1f5f9;color:var(--secondary);font-size:13px}
.workspace th:last-child {width:198px;text-align:right;padding-right:22px}
.workspace td button:first-child {color:var(--ink);border:1px solid var(--border)}
nav[aria-label="Paginação"] {justify-content:center;margin-top:12px;font-size:14px}
@media(max-width:800px){
  .shell .workspace table,.workspace tbody,.workspace tr,.workspace td,.workspace th {display:block;width:100%;border:0;padding:0;background:transparent;box-shadow:none}
  .workspace thead {position:absolute;clip-path:inset(50%);height:1px;width:1px;overflow:hidden}
  .workspace tr {padding:16px;border:1px solid var(--border);border-radius:16px;margin-bottom:12px;background:var(--surface)}
  .workspace td,.workspace th {padding:5px 0}
  .workspace td[data-label]::before {content:attr(data-label) " · ";color:var(--secondary)}
}
@media(min-width:1024px){
  .shell aside {position:fixed;inset:0 auto 0 0;width:256px;background:var(--surface);border-right:1px solid var(--border);display:flex;flex-direction:column;padding:24px 16px;gap:24px;overflow:auto}
  .workspace {margin-left:256px}
  .mobile-bar.mobile-bar {display:none}
}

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

.price-grid {table-layout:fixed;width:100%;overflow-wrap:anywhere}
.price-grid td,.price-grid th {padding:6px}
dialog {overflow-wrap:anywhere}

.workspace .price-grid th:last-child {width:auto;text-align:left;padding-right:10px}
.pizza-builder fieldset {min-inline-size:0}
.pizza-builder label span {min-width:0}

~~~~~~

## comanda-digital-frontend/src/components.tsx

~~~~~~tsx
"use client";

import { Eye, EyeOff, LockKeyhole, Mail, LogOut } from "lucide-react";
import { Button, Input } from "./components/ui";
import { FormEvent, ReactNode, useId, useRef, useState } from "react";

import { localKeys, save } from "./operations/model";
import { destination } from "./session";

type Problem = { message: string; fields?: Record<string,string> };

export function Field({ name, label, error }: { name: string; label: string; error?: string }) {
  const [visible, setVisible] = useState(false);
  const password = name !== "email";
  return <div>
    <label htmlFor={name}>{label}</label>
    <div className="field">
      {password?<LockKeyhole/>:<Mail/>}
      <Input id={name} name={name} required type={!password ? "email" : visible ? "text" : "password"}
        autoComplete={!password ? "username" : name === "newPassword" ? "new-password" : "current-password"}
        aria-invalid={!!error} aria-describedby={error ? name + "-error" : undefined} />
      {password && <button type="button" className="reveal" aria-label={(visible ? "Ocultar " : "Mostrar ") + label.toLowerCase()}
        onClick={() => setVisible(!visible)}>{visible ? <EyeOff/> : <Eye/>}</button>}
    </div>
    {error && <p className="error" id={name + "-error"}>{error}</p>}
  </div>;
}

export function Submit({ busy, children }: { busy: boolean; children: ReactNode }) {
  return <Button type="submit" disabled={busy} aria-busy={busy}>{busy ? "Aguarde…" : children}</Button>;
}

export function SessionForm({ change = false, requiredChange, notice }: {
  change?: boolean; requiredChange?: boolean; notice?: string;
}) {
  const [problem, setProblem] = useState<Problem>();
  const [busy, setBusy] = useState(false);
  const lock = useRef(false);
  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (lock.current) return;
    const form = event.currentTarget;
    const body = Object.fromEntries(new FormData(form));
    lock.current = true;
    setBusy(true);
    setProblem(undefined);
    try {
      const response = await fetch(change ? "/api/auth/change-password" : "/api/auth/login", {
        method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body),
      });
      if (response.ok || (change && response.status === 401)) {
        window.location.replace(change ? (response.ok ? "/login?aviso=senha" : "/login")
          : destination(await response.json()));
        return;
      }
      const failure: Problem = await response.json();
      setProblem(failure);
      requestAnimationFrame(() => {
        const inputs = Array.from(form.querySelectorAll("input"));
        (inputs.find(input => failure.fields?.[input.name]) ?? inputs[0])?.focus();
      });
    } catch {
      setProblem({ message: "Sem conexão. Tente novamente." });
    }
    lock.current = false;
    setBusy(false);
  }
  return <>
    <h1>{change ? "Alterar senha" : "Entrar"}</h1>
    <p className="subtitle">{change ? (requiredChange ? "Para continuar, substitua sua senha temporária. " : "") +
      "Use pelo menos 8 caracteres e até 72 bytes." : "Use o e-mail e a senha da sua conta."}</p>
    {notice && <p role="status">{notice}</p>}
    <form method="post" className="grid gap-5" onSubmit={submit} noValidate>
      {change ? <Field name="currentPassword" label="Senha atual" error={problem?.fields?.currentPassword} />
        : <Field name="email" label="E-mail" error={problem?.fields?.email} />}
      {change ? <Field name="newPassword" label="Nova senha" error={problem?.fields?.newPassword} />
        : <Field name="password" label="Senha" error={problem?.fields?.password} />}
      {problem && <p className="error" role="alert">{problem.message}</p>}
      <Submit busy={busy}>{change ? "Salvar nova senha" : "Entrar"}</Submit>
    </form>
  </>;
}

export function Logout() {
  const dialog = useRef<HTMLDialogElement>(null);
  const titleId = useId();
  const lock = useRef(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState(false);
  const [pending,setPending]=useState(false);
  async function logout() {
    if (lock.current) return;
    lock.current = true;
    setError(false);
    setBusy(true);
    try {
      const response = await fetch("/api/auth/logout", { method: "POST" });
      if (response.status === 204 || response.status === 503) {
        localKeys("cd4:").forEach(key=>save(key));
        window.location.replace(response.ok ? "/login" : "/login?aviso=saida");
        return;
      }
    } catch { /* Sem resposta do BFF, o navegador ainda pode ter o cookie. */ }
    setError(true);
    lock.current = false;
    setBusy(false);
  }
  return <>
    <button className="exit" onClick={() => {setPending(localKeys("cd4:").length>0);dialog.current?.showModal();}}><LogOut/>Sair</button>
    <dialog ref={dialog} aria-labelledby={titleId} onCancel={e => { if (busy) e.preventDefault(); }}>
      <h2 id={titleId}>Sair de todos os dispositivos?</h2>
      {pending && <p>Há pendências locais. Sair apaga os rascunhos e as confirmações pendentes desta aba.</p>}
      {error && <p role="alert" className="error">Não foi possível sair. Tente novamente.</p>}
      <div className="flex gap-5 mt-5">
        <button disabled={busy} onClick={() => dialog.current?.close()}>Cancelar</button>
        <button disabled={busy} aria-busy={busy} className="primary" onClick={logout}>
          {busy ? "Aguarde…" : "Confirmar saída"}
        </button>
      </div>
    </dialog>
  </>;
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
const collections=new Map([["/orders/pizzas","pizzas"],["/orders","orders"],["/orders/products","products"],["/orders/categories","categories"],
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
  if(name==="pizzas") return params.size===1&&ids(params.get("ids"))?"?"+params.toString():null;
  if(!params.size) return "";
  if(!filters[name]) return null;
  const rest=new URLSearchParams(params);
  for(const [key,rule] of Object.entries(filters[name])) {
    if(rest.has(key) && (rest.getAll(key).length!==1 || !rule(rest.get(key)))) return null;
    rest.delete(key);
  }
  return pagination(rest)===null?null:"?"+params.toString();
}

const rule=matches(/^(HIGHEST_PRICE|AVERAGE_PRICE)$/);
const kind=matches(/^(CRUST|ADDON)$/);
const component=matches(/^(0|[1-9]\d{0,11})\.\d{2}$/);
const unit:Rule=v=>typeof v==="string"&&/^(?!0\.00$)(0|[1-9]\d{0,13})\.\d{2}$/.test(v)
  && BigInt(v.replace(".",""))<=BigInt("2199999999999978");
const array=(rules:Rules):Rule=>v=>Array.isArray(v)&&v.every(row=>exact(row,rules));
const max:Rule=v=>integer(v)&&Number(v)>=1&&Number(v)<=4;
const configuration={pizzaPricingRule:rule,items:array({productId:id,name:string,destination,
  sizes:array({sizeId:id,name:string,maxFlavors:max}),
  flavors:array({flavorId:id,name:string,prices:array({sizeId:id,price})}),
  options:array({optionId:id,name:string,kind,prices:array({sizeId:id,price:component})})})};
const distinct=(min:number,limit:number):Rule=>v=>Array.isArray(v)&&v.length>=min&&v.length<=limit&&v.every(id)
  &&new Set(v.map(value=>value.toLowerCase())).size===v.length;
const selection:Rule=v=>{
  const rules:Rules={sizeId:id,flavorIds:distinct(1,4),addonIds:distinct(0,20),expectedPricingRule:rule};
  const pizza=v as {addonIds:string[];crustId?:string};
  if(Object.hasOwn(pizza,"crustId")) rules.crustId=id;
  return exact(v,rules)&&!pizza.addonIds.some(a=>a.toLowerCase()===pizza.crustId?.toLowerCase());
};
function composition(detail:boolean):Rule {
  const fields:Rules={sizeName:string,
    flavors:array({name:string,fractionNumerator:v=>v===1,fractionDenominator:max,...(detail?{price}:{})}),
    options:array({name:string,kind,...(detail?{price:component}:{})})};
  if(detail) Object.assign(fields,{pricingRule:rule,basePrice:price,addonsPrice:money});
  return v=>exact(v,fields);
}

function line(row:unknown) {
  const rules:Rules={productId:id,quantity:v=>integer(v)&&Number(v)>=1&&Number(v)<=999,expectedUnitPrice:price};
  if(Object.hasOwn(row as object,"pizza")) Object.assign(rules,{pizza:selection,expectedUnitPrice:unit});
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
  if(name==="pizzas"){
    if(!exact(data,configuration)) throw new Error();
    return data;
  }
  if(name!=="detail"&&!filters[name]) return project(data,outputs[name]);
  const result=project(data,{...(name==="detail"?summary:{page:integer,size:integer,totalElements:integer}),items:Array.isArray});
  if(!Array.isArray(result.items)) throw new Error();
  const rules=name==="detail"?{...item,unitPrice:price,totalPrice:money}:outputs[name];
  return {...result,items:result.items.map(row=>{
    const shape:Rules={...rules};
    if(name==="products"){
      shape.type=matches(/^(SIMPLE|PIZZA)$/);
      if(row.type==="PIZZA") delete shape.price;
    }
    if(["detail","ready-items","kitchen"].includes(name)){
      shape.itemType=matches(/^(SIMPLE|PIZZA)$/);
      if(row.itemType==="PIZZA"){
        shape.pizza=composition(name==="detail");
        if(name==="detail") shape.unitPrice=unit;
      }
    }
    if(["detail","ready-items","kitchen","products"].includes(name)&&!exact(row,shape)) throw new Error();
    return project(row,shape);
  })};
}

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

import { Ingredients, PizzaSheet } from "./pizza-sheet";
import { assemble, type PizzaMenu } from "./pizza";
import { operationBody } from "../operation-contracts";

function payload({productId,quantity,expectedUnitPrice,notes,pizza}:Line){
  return {productId,quantity,expectedUnitPrice,...(notes?.trim()?{notes:notes.trim()}:{}),...(pizza?{pizza}:{})};
}
function recover(key:string) {
  try {
    const draft=restore<Draft>(key);
    if(!draft||!Array.isArray(draft.lines)||!operationBody("batches",{version:draft.version,items:draft.lines.map(line=>payload(line.quantity===0?{...line,quantity:1}:line))})) return;
    for(const line of draft.lines){
      if(typeof line.name!=="string"||line.notes!==undefined&&typeof line.notes!=="string") return;
      if(!line.pizza){if(line.composition||Object.hasOwn(line,"pizza")) return;continue;}
      const c=line.composition;
      if(!c||typeof c.sizeName!=="string"||c.pricingRule!==line.pizza.expectedPricingRule||
         !Array.isArray(c.flavors)||!Array.isArray(c.options)||c.flavors.length!==line.pizza.flavorIds.length||
         !c.flavors.every(f=>f.fractionDenominator===c.flavors.length)||
         c.options.length!==line.pizza.addonIds.length+Number(!!line.pizza.crustId)||
         !c.options.every((o,i)=>o.kind===(i===0&&line.pizza!.crustId?"CRUST":"ADDON"))||
         ![...c.flavors,...c.options].every(p=>typeof p.name==="string"&&typeof p.price==="string"&&/^(0|[1-9]\d{0,11})\.\d{2}$/.test(p.price))) return;
    }
    return draft;
  } catch { return; }
}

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
  const [draft, setDraft] = useState<Draft>(() => recover(storage) ?? { lines: [], version });
  const [expanded, expand] = useState(false);
  const { lines } = draft;
  const [builder,build]=useState<{id:string;name:string;index?:number}>();
  const ids = [...new Set(lines.filter(l=>!l.pizza).map(l=>l.productId))].join(",");
  const pizzaIds=[...new Set(lines.filter(l=>l.pizza).map(l=>l.productId))].join(",");
  const current = useView<Page<Product>>(ids&&!disabled ? "/orders/products?size=50&ids=" + ids : "", epoch, false);
  const pizzas=useView<PizzaMenu>(pizzaIds&&!disabled?"/orders/pizzas?ids="+pizzaIds:"",epoch,false);
  const fresh=(!ids||current.fresh)&&(!pizzaIds||pizzas.fresh);
  const products = new Map(current.data?.items.map((p) => [p.id, p]));
  const configs=new Map(pizzas.data?.items.map(p=>[p.productId,p]));
  const resolved=lines.map(line=>{
    if(!line.pizza){
      const p=products.get(line.productId);
      return p?.price?{...line,name:p.name,expectedUnitPrice:p.price}:undefined;
    }
    const p=configs.get(line.productId);
    return p&&assemble(p,{...line.pizza,expectedPricingRule:pizzas.data!.pizzaPricingRule},line.quantity,line.notes);
  });
  const unavailable=resolved.some(l=>!l);
  const review=resolved.map((l,i)=>l??lines[i]);
  const different=review.map((line,i)=>line.expectedUnitPrice!==lines[i].expectedUnitPrice||line.name!==lines[i].name||
    JSON.stringify(line.composition)!==JSON.stringify(lines[i].composition));
  const priceChange=different.some(Boolean);
  const update = (next: Line[], revision = draft.version) => {
    const value = { version: revision, lines: next };
    setDraft(value);
    changed(save(storage, next.length ? value : undefined));
  };
  const edit = (index: number, patch: Partial<Line>) =>
    update(lines.map((line, i) => (i === index ? { ...line, ...patch } : line)));
  const count = lines.reduce((sum, line) => sum + line.quantity, 0);
  const remove = (i: number) => update(lines.filter((_, j) => i !== j));
  const warning = closed ? "Comanda sem novos lançamentos" : current.error || pizzas.error
    ? "Verifique a conexão"
    : fresh && unavailable
      ? "Item indisponível"
      : fresh && priceChange
        ? "Preço alterado"
        : draft.version !== version
          ? "Revise a comanda"
          : "";
  return (
    <>
      {builder&&<PizzaSheet {...builder} initial={builder.index===undefined?undefined:lines[builder.index]}
        close={()=>build(undefined)} save={line=>{
          if(disabled) return;
          if(builder.index===undefined) update([...lines,line],lines.length?draft.version:version);
          else update(lines.map((old,i)=>i===builder.index?line:old));
          build(undefined);
        }}/>}
      {showMenu && (
        <Menu
          epoch={epoch}
          disabled={disabled}
          lines={lines}
          mount={p=>build(p)}
          adjust={(i, quantity) => (quantity < 1 ? remove(i) : edit(i, { quantity }))}
          add={(p, note) => {
            update(
              [...lines, { productId: p.id, name: p.name, expectedUnitPrice: p.price!, quantity: 1 }],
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
              {current.notice}{pizzas.notice}
              <form
                onSubmit={(event) => {
                  event.preventDefault();
                  if (blocked || draft.version !== version || priceChange || unavailable || !fresh) return;
                  const items = lines.map(payload);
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
                      {line.composition&&<>
                        <Ingredients pizza={line.composition} financial/>
                        <strong>Total {estimate([line])}</strong>
                        <button type="button" onClick={()=>build({id:line.productId,name:line.name,index:i})}>Remontar pizza</button>
                      </>}
                      {fresh &&
                        (!resolved[i] ? (
                          <p className="error">Indisponível. Remova ou substitua.</p>
                        ) : (
                          different[i] && (
                            <div className="error">→ Preço atual {money(review[i].expectedUnitPrice)} · {review[i].name}
                              {review[i].composition&&<><Ingredients pizza={review[i].composition} financial/>Total {estimate([review[i]])}</>}
                            </div>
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
                  {fresh && !unavailable && priceChange && (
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
                  <button className="primary" disabled={blocked || draft.version !== version || !fresh || priceChange || unavailable}>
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
import { Ingredients } from "./pizza-sheet";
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
                {item.pizza&&<Ingredients pizza={item.pizza} financial/>}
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
  mount,
  adjust,
}: {
  epoch: number;
  disabled: boolean;
  lines: Line[];
  add: (product: Product, note: boolean) => void;
  mount: (p:Product)=>void;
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
                      <small>{destinations[p.destination]}</small> {p.price&&money(p.price)}
                    </p>
                  </div>
                  {p.type==="PIZZA"?<button disabled={disabled||lines.length>=50} onClick={()=>mount(p)}>Montar pizza</button>:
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
                  </div>}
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
type Item={itemType:string;pizza?:import("./pizza").Composition;itemId:string;productName:string;quantity:number;notes:string|null;sentAt:string;
  destination:string;productionStatus:string;version:number};
export type Card=Ticket & Item;
export type Summary=Ticket & {subtotal:string;status:string;version:number};
export type Detail=Summary & {items:(Item & {unitPrice:string;totalPrice:string})[]};
export type Table={tableId:string;label:string;capacity:number;state:string;orderId:string|null;number:string|null};
export type Product={id:string;categoryId:string;name:string;type:"SIMPLE"|"PIZZA";price?:string;destination:string};
export type Line={pizza?:import("./pizza").Choice;composition?:import("./pizza").Composition;productId:string;name:string;expectedUnitPrice:string;quantity:number;notes?:string};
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

.pizza-builder {display:flex;flex-direction:column;min-height:0;max-height:65dvh;gap:16px}
.pizza-scroll {overflow:auto;overscroll-behavior:contain;padding:4px;scroll-padding:12px}
.pizza-builder legend {font-weight:800;font-size:18px;padding-block:10px}
.pizza-builder fieldset label {display:flex;align-items:center;gap:10px;min-height:52px;padding:10px;border-bottom:1px solid var(--border);overflow-wrap:anywhere}
.pizza-builder label:has(:checked) {background:var(--tint);border-radius:10px}
.pizza-builder small {margin-left:auto;font-weight:700}
.pizza-builder footer {border-top:1px solid var(--border);padding-top:12px}
.ingredients {display:grid;gap:6px;overflow-wrap:anywhere;margin-block:8px}
.production .ingredients {font-size:22px;font-weight:750}
.production .ingredients small {font-size:17px;line-height:1.5;color:inherit}
.production .ingredients strong {color:var(--warning)}
.cozinha .ingredients strong {color:#fde68a}
.production h3 {font-size:28px}

~~~~~~

## comanda-digital-frontend/src/operations/pizza-sheet.tsx

~~~~~~tsx
import { useState } from "react";
import { Modal } from "../components/ui/modal";
import { Button, Input } from "../components/ui";
import { rules } from "../app/gestao/model";
import { useView } from "./live";
import { assemble, atSize, fraction, type Composition, type PizzaMenu } from "./pizza";
import { estimate, money, type Line } from "./model";

export function Ingredients({pizza,financial=false}:{pizza:Composition;financial?:boolean}) {
  const crust=pizza.options.find(o=>o.kind==="CRUST");
  const extras=pizza.options.filter(o=>o.kind==="ADDON");
  const label=(part:{name:string;price?:string})=>part.name+(financial&&part.price?" · "+money(part.price):"");
  return <div className="ingredients">
    {financial&&<strong>{pizza.sizeName} · {rules[pizza.pricingRule!]}</strong>}
    {pizza.flavors.map((part,i)=><div key={i}>{fraction[part.fractionDenominator]} {label(part)}</div>)}
    {crust&&<strong>+ Borda {label(crust)}</strong>}
    {!!extras.length&&<small>{extras.map(o=>"+ "+label(o)).join(" · ")}</small>}
    {financial&&pizza.basePrice&&<small>Base {money(pizza.basePrice)} · Extras {money(pizza.addonsPrice!)}</small>}
  </div>;
}

function toggle(ids:string[],id:string) {
  return ids.includes(id)?ids.filter(value=>value!==id):[...ids,id];
}
export function PizzaSheet({id,name,close,save,initial}:{id:string;name:string;close:()=>void;save:(line:Line)=>void;initial?:Line}) {
  const view=useView<PizzaMenu>("/orders/pizzas?ids="+id,0,false);
  const product=view.data?.items[0];
  const [sizeId,size]=useState("");
  const [flavorIds,flavors]=useState<string[]>([]);
  const [addonIds,addons]=useState<string[]>([]);
  const [crustId,crust]=useState("");
  const [term,search]=useState("");
  const [quantity,count]=useState(initial?.quantity??1);
  const [notes,note]=useState(initial?.notes??"");
  const expectedPricingRule=view.data?.pizzaPricingRule??"";
  const line=product&&assemble(product,{sizeId,flavorIds,addonIds,...(crustId?{crustId}:{}),expectedPricingRule},quantity,notes);
  const current=product&&atSize(product,sizeId);
  const n=flavorIds.length;
  const full=n===current?.size?.maxFlavors;
  return <Modal title={name} variant="sheet" closeButton dismiss={close}>
    {view.notice}
    {view.fresh&&!product&&<p>Pizza indisponível. <button onClick={view.refresh}>Atualizar</button></p>}
    {product&&<form className="pizza-builder" onSubmit={e=>{
      e.preventDefault();
      if(line&&view.fresh) save(line);
    }}>
      <div className="pizza-scroll stack">
        <fieldset><legend>Tamanho</legend>
          {product.sizes.map(s=><label key={s.sizeId}>
            <input type="radio" name="size" checked={sizeId===s.sizeId} onChange={()=>{
              if((n||crustId||addonIds.length)&&!window.confirm("Trocar o tamanho e limpar sabores, borda e adicionais?")) return;
              size(s.sizeId); flavors([]); crust(""); addons([]); search("");
            }}/>{s.name} · até {s.maxFlavors} {s.maxFlavors===1?"sabor":"sabores"}
          </label>)}
        </fieldset>
        {current?.size&&<>
          <fieldset><legend aria-live="polite">{n} de {current.size.maxFlavors} sabores</legend>
            <Input type="search" aria-label="Buscar sabores" placeholder="Buscar sabores" value={term} onChange={e=>search(e.target.value)}/>
            {full&&<p>Limite atingido. Desmarque um sabor para trocar.</p>}
            {current.flavors.map(f=>{
              const checked=flavorIds.includes(f.flavorId);
              if(!checked&&!f.name.toLowerCase().includes(term.trim().toLowerCase())) return null;
              return <label key={f.flavorId}>
                <input type="checkbox" checked={checked} disabled={!checked&&full} onChange={()=>flavors(toggle(flavorIds,f.flavorId))}/>
                <span>{checked&&<><b aria-hidden="true">{fraction[n]} </b><span className="sr-only">{n===1?"Inteira":"1 de "+n+" partes"} </span></>}{f.name}</span>
                <small>{money(f.price)}</small>
              </label>;
            })}
          </fieldset>
          <fieldset><legend>Borda e adicionais para a pizza inteira</legend>
            <label><input type="radio" name="crust" checked={!crustId} onChange={()=>crust("")}/>Sem borda</label>
            {["CRUST","ADDON"].map(kind=>current.options.filter(o=>o.kind===kind).map(o=>{
              const border=kind==="CRUST",checked=border?crustId===o.optionId:addonIds.includes(o.optionId);
              return <label key={o.optionId}>
                <input type={border?"radio":"checkbox"} name={border?"crust":undefined} checked={checked}
                  disabled={!border&&!checked&&addonIds.length>=20}
                  onChange={()=>border?crust(o.optionId):addons(toggle(addonIds,o.optionId))}/>
                <span>{border?"Borda ":""}{o.name}</span><small>{o.price==="0.00"?"Grátis":money(o.price)}</small>
              </label>;
            }))}
          </fieldset>
          <label>Quantidade<Input type="number" required min={1} max={999} value={quantity||""} onChange={e=>count(Math.max(0, Math.min(999, Math.trunc(Number(e.target.value)) || 0)))}/></label>
          <label>Observação<Input maxLength={250} value={notes} onChange={e=>note(e.target.value)}/></label>
        </>}
      </div>
      <footer className="stack">
        <strong aria-live="polite">{rules[expectedPricingRule]}{line&&Number.isInteger(quantity)&&quantity>0&&quantity<=999&&
          " · "+money(line.expectedUnitPrice)+" cada · "+estimate([line])}</strong>
        <Button type="submit" disabled={!view.fresh||!line||!Number.isInteger(quantity)||quantity<1||quantity>999}>
          {initial?"Substituir pizza":"Adicionar ao carrinho"}
        </Button>
      </footer>
    </form>}
  </Modal>;
}

~~~~~~

## comanda-digital-frontend/src/operations/pizza.ts

~~~~~~ts
import type { Line } from "./model";

export type Choice={sizeId:string;flavorIds:string[];crustId?:string;addonIds:string[];expectedPricingRule:string};
type Prices={name:string;prices:{sizeId:string;price:string}[]};
export type Configuration={productId:string;name:string;destination:string;
  sizes:{sizeId:string;name:string;maxFlavors:number}[];
  flavors:(Prices & {flavorId:string})[];
  options:(Prices & {optionId:string;kind:string})[]};
export type PizzaMenu={pizzaPricingRule:string;items:Configuration[]};
export type Composition={sizeName:string;pricingRule?:string;basePrice?:string;addonsPrice?:string;
  flavors:{name:string;fractionDenominator:number;price?:string}[];
  options:{name:string;kind:string;price?:string}[]};

export const fraction=["","Inteira","½","⅓","¼"];
const cents=(price:string)=>BigInt(price.replace(".",""));
export function quote(rule:string,flavors:string[],extras:string[]) {
  const n=BigInt(flavors.length), two=BigInt(2), values=flavors.map(cents);
  const sum=values.reduce((a,b)=>a+b);
  const base=rule==="HIGHEST_PRICE"?values.reduce((a,b)=>a>b?a:b):(two*sum+n)/(two*n);
  const unit=extras.reduce((a,b)=>a+cents(b),base).toString().padStart(3,"0");
  return unit.slice(0,-2)+"."+unit.slice(-2);
}

export function atSize(product:Configuration,sizeId:string) {
  const priced=<T extends Prices>(parts:T[])=>parts.flatMap(part=>{
    const cell=part.prices.find(p=>p.sizeId===sizeId);
    return cell?[{...part,price:cell.price}]:[];
  });
  return {size:product.sizes.find(s=>s.sizeId===sizeId),
    flavors:priced(product.flavors),options:priced(product.options)};
}
export function assemble(product:Configuration,choice:Choice,quantity:number,notes?:string):Line|undefined {
  const {size,flavors,options}=atSize(product,choice.sizeId);
  const n=choice.flavorIds.length;
  if (!size||!n||n>size.maxFlavors||choice.addonIds.length>20) return;
  const selected=choice.flavorIds.flatMap(id=>flavors.filter(f=>f.flavorId===id));
  const extras=[...(choice.crustId?[choice.crustId]:[]),...choice.addonIds];
  const toppings=extras.flatMap(id=>options.filter(o=>o.optionId===id&&o.kind===(id===choice.crustId?"CRUST":"ADDON")));
  if(selected.length!==n||extras.length!==toppings.length) return;
  return {name:product.name,productId:product.productId,quantity,notes,pizza:choice,
    expectedUnitPrice:quote(choice.expectedPricingRule,selected.map(f=>f.price),toppings.map(o=>o.price)),
    composition:{sizeName:size.name,pricingRule:choice.expectedPricingRule,
      flavors:selected.map(({name,price})=>({name,price,fractionDenominator:n})),
      options:toppings.map(({name,price,kind})=>({name,price,kind}))}};
}

~~~~~~

## comanda-digital-frontend/src/operations/workstation.tsx

~~~~~~tsx
"use client";

import { Ingredients } from "./pizza-sheet";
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
                        {row.quantity} × {row.productName}{row.pizza&&" · "+row.pizza.sizeName}
                      </h3>
                      {row.pizza&&<Ingredients pizza={row.pizza}/>}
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

## comanda-digital-frontend/src/retry.tsx

~~~~~~tsx
"use client";

export function Retry() {
  return <>
    <p role="alert">Serviço indisponível. Não foi possível carregar os dados.</p>
    <button onClick={() => location.reload()}>Tentar novamente</button>
  </>;
}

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

## comanda-digital-frontend/src/store-contracts.ts

~~~~~~ts
import { pagination, uuid } from "./contracts";

export type Resource = "team" | "tables" | "categories" | "products" | "settings";
type CatalogResource=Resource|"sizes"|"flavors"|"options";
const child=new RegExp("^/store/products/"+uuid+"/(sizes|flavors|options)(?:/("+uuid+")(/status)?)?$");
const pattern = new RegExp("^/store/(team|tables|categories|products)(?:/("+uuid+")(/status)?)?$");
const identifier = new RegExp("^"+uuid+"$");
export function storeRoute(path: string) {
  if (path === "/store/settings") return { resource:"settings" as const, collection:false, methods:["GET","PUT"] };
  const match = child.exec(path) ?? pattern.exec(path);
  if (!match) return;
  return { resource:match[1] as CatalogResource, collection:!match[2],
    methods:match[3] ? ["PATCH"] : match[2] ? ["GET","PUT"] : ["GET","POST"] };
}

export function storeQuery(resource: CatalogResource, params: URLSearchParams) {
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
const fields: Record<CatalogResource,Rules> = {
  sizes:{ name:string,maxFlavors:v=>integer(v)&&Number(v)>=1&&Number(v)<=4 },
  flavors:{ name:string,prices:Array.isArray },
  options:{ name:string,prices:Array.isArray,kind:matches(/^(CRUST|ADDON)$/) },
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

function grid(resource:CatalogResource,method:string):Rule {
  return values=>{
    const sizes=new Set<string>();
    return Array.isArray(values)&&(method==="GET"||values.length<=100)&&values.every(cell=>{
      if(!cell||typeof cell!=="object"||Object.keys(cell).length!==2||!id(cell.sizeId)) return false;
      const key=cell.sizeId.toLowerCase();
      if(sizes.has(key)) return false;
      sizes.add(key);
      return method==="PUT"&&cell.unavailable===true ||
        fields.products.price(cell.price) || resource==="options"&&cell.price==="0.00";
    });
  };
}

export function validStoreBody(resource: CatalogResource, method: string, data: unknown) {
  const rules: Rules = method === "PATCH" ? status : { ...fields[resource],
    ...(method === "PUT" ? { version:integer } : resource === "team" ? { temporaryPassword:string } : {}) };
  const row=data as Record<string,unknown>;
  if(method!=="PATCH"){
    if(resource==="products"){
      if(method==="POST" && Object.hasOwn(row,"type")) rules.type=matches(/^(SIMPLE|PIZZA)$/);
      if(method==="PUT"?!Object.hasOwn(row,"price"):row.type==="PIZZA") delete rules.price;
    }
    if(resource==="options"&&method==="PUT") delete rules.kind;
    if("prices" in rules) rules.prices=grid(resource,method);
  }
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

export function storeResult(resource: CatalogResource, list: boolean, data: unknown) {
  if (resource === "settings") return project(data,{...fields.settings,displayName:string,timezone:string,version:integer});
  const rules: Rules = { id,...status,...fields[resource] };
  if (resource !== "team") Object.assign(rules,{createdAt:string,updatedAt:string});
  if (resource === "products") Object.assign(rules,{categoryName:string,categoryActive:bool,available:bool,type:matches(/^(SIMPLE|PIZZA)$/)});
  if (["sizes","flavors","options"].includes(resource)) rules.productId=id;
  if ("prices" in rules) rules.prices=grid(resource,"GET");
  function result(row:unknown){
    const shape={...rules};
    if(resource==="products"&&(row as {type:string}).type==="PIZZA"){
      if(Object.hasOwn(row as object,"price")) throw new Error();
      delete shape.price;
    }
    return project(row,shape);
  }
  if (!list) return result(data);
  const {items,page,size,totalElements} = project(data,{items:Array.isArray,page:integer,size:integer,totalElements:integer});
  if (!Array.isArray(items) || Number(size)<1 || Number(size)>100 || items.length>Number(size)) throw new Error();
  return {items:items.map(result),page,size,totalElements};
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
    ["/orders",both],[order,both],["/orders/products",s],["/orders/pizzas?ids="+id,s],["/orders/categories",s],["/orders/tables",s],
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
  const p=(await (await owner.get("/api/store/products")).json()).items.find((row:{name:string})=>row.name==="Suco");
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
  async function create(path:string,data:object){
    const response=await owner.post("/api/store/products"+path,{headers,data});
    expect(response.status()).toBe(201);
    return (await response.json()).id as string;
  }
  const pizza=await create("",{name:"Pizza da casa",type:"PIZZA",destination:"KITCHEN",categoryId:p.categoryId});
  const sizeId=await create("/"+pizza+"/sizes",{name:"Grande",maxFlavors:4});
  const small=await create("/"+pizza+"/sizes",{name:"Pequena",maxFlavors:1});
  const part=async(name:string,price:string,kind?:string)=>create("/"+pizza+(kind?"/options":"/flavors"),
    {name,...(kind?{kind}:{}),prices:[{sizeId,price},...(name==="Calabresa"?[{sizeId:small,price:"35.00"}]:[])]});
  const flavorIds=[await part("Calabresa","50.00"),await part("Portuguesa","60.00")];
  const crustId=await part("Catupiry","8.00","CRUST"),addonIds=[await part("Bacon","4.00","ADDON")];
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
  const mount=floor.getByRole("button",{name:"Montar pizza"});
  await mount.click();
  await floor.keyboard.press("Escape");
  await expect(mount).toBeFocused();
  await mount.click();
  await floor.getByRole("radio",{name:/Grande/}).check();
  await floor.getByRole("checkbox",{name:/Calabresa/}).check();
  floor.once("dialog",dialog=>dialog.accept());
  await floor.getByRole("radio",{name:/Pequena/}).check();
  await expect(floor.getByRole("checkbox",{name:/Calabresa/})).not.toBeChecked();
  await floor.getByRole("radio",{name:/Grande/}).check();
  await floor.getByRole("checkbox",{name:/Calabresa/}).check();
  await floor.getByLabel("Buscar sabores").fill("Portu");
  await floor.getByRole("checkbox",{name:/Portuguesa/}).check();
  await floor.getByRole("radio",{name:/Catupiry/}).check();
  await floor.getByRole("checkbox",{name:/Bacon/}).check();
  await floor.getByLabel("Quantidade").fill("2");
  await expect(floor.getByRole("dialog")).toContainText("144,00");
  for (const width of [1280,820,360]) {
    await floor.setViewportSize({width,height:880});
    await capture(floor,"pizza-"+width);
  }
  await click(floor,"Adicionar ao carrinho");
  await floor.reload();
  await expect(cart).toContainText("156,00");
  await cart.click();
  await click(floor,"Enviar pedido");
  await confirm(floor);
  await expect(kitchen.locator(".production.new")).toHaveCount(2,fast);
  await expect(till.locator(".summary")).toContainText("156,00",fast);
  await expect(kitchen.locator(".production").filter({hasText:"Calabresa"})).toContainText("½ Portuguesa");
  await expect(kitchen.locator("body")).not.toContainText(/R\$|subtotal/i);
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
  await command("/"+counter.orderId+"/batches",{version:0,items:[{productId:pizza,quantity:1,expectedUnitPrice:"72.00",
    pizza:{sizeId,flavorIds,crustId,addonIds,expectedPricingRule:"HIGHEST_PRICE"}}]});
  await expect(floor.getByText("Revisei a comanda")).toBeVisible(fast);
  await expect(notes).toBeFocused();
  expect(await notes.evaluate(el=>(el as HTMLInputElement).selectionStart)).toBe(7);
  await command("/"+counter.orderId+"/payments",{version:1,method:"PIX",receivedAmount:"72.00"});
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
  for(const [collection,data] of Object.entries({sizes:{name:"M",maxFlavors:2},flavors:{name:"A",prices:[]},options:{name:"B",prices:[]}})){
    const root="products/"+randomUUID()+"/"+collection, path=root+"/"+randomUUID();
    requests.push(["GET",root],["GET",path],["POST",root,collection==="options"?{...data,kind:"ADDON"}:data],
      ["PUT",path,{...data,version:0}],["PATCH",path+"/status",{version:0,active:false}]);
  }
  expect(requests).toHaveLength(37);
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
  await button("Cadastrar produto").click();
  await dialog.getByLabel("Nome").fill("ZZ Pizza especial");
  await dialog.getByLabel("Categoria").selectOption({label:"Bebidas"});
  await dialog.getByLabel("Tipo").selectOption("PIZZA");
  await expect(dialog.getByLabel("Preço (R$)")).toHaveCount(0);
  await save();
  await button("Configurar pizza").click();
  await button("Cadastrar tamanho").click();
  const editor=page.locator("dialog[open] dialog[open]");
  await editor.getByLabel("Nome").fill("Família");
  await editor.getByLabel("Máximo de sabores").selectOption("4");
  await editor.getByRole("button",{name:"Salvar"}).click();
  await expect(editor).toHaveCount(0);
  await button("Sabores").click();
  await button("Cadastrar sabor").click();
  await editor.getByLabel("Nome").fill("Marguerita");
  await editor.getByLabel("Preço · Família").fill("42,5");
  await fits(page);
  await editor.getByRole("button",{name:"Salvar"}).click();
  await expect(editor).toHaveCount(0);
  await expect(dialog.getByText("Disponível para venda")).toBeVisible();
  await button("Bordas e adicionais").click();
  await button("Cadastrar opção").click();
  await editor.getByLabel("Nome").fill("Orégano");
  await editor.getByLabel("Tipo").selectOption("ADDON");
  await editor.getByLabel("Preço · Família").fill("0");
  await editor.getByRole("button",{name:"Salvar"}).click();
  await expect(editor).toHaveCount(0);
  await expect(dialog.getByText("Orégano")).toBeVisible();
  await fits(page);
  await page.keyboard.press("Escape");
  await expect(dialog).toHaveCount(0);
  await page.getByRole("row").filter({hasText:"ZZ Pizza especial"}).getByRole("button",{name:"Desativar"}).click();
  await button("Confirmar").click();
  await expect(dialog).toHaveCount(0);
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

## comanda-digital-frontend/tests/management.test.tsx

~~~~~~tsx
// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, beforeEach, it, vi, expect } from "vitest";
import { Editor } from "../src/app/gestao/editor";
import { Management } from "../src/app/gestao/management";

beforeEach(()=>{
  HTMLDialogElement.prototype.showModal=function(){this.open=true;};
  HTMLDialogElement.prototype.close=function(){this.open=false;};
});
afterEach(()=>{cleanup();vi.unstubAllGlobals();});

it("mantém a seleção de categoria da segunda página e converte o preço",async()=>{
  const api=vi.fn()
    .mockResolvedValueOnce(Response.json({items:[{id:"a",name:"Primeira"}],page:0,size:1,totalElements:2}))
    .mockResolvedValueOnce(Response.json({items:[{id:"b",name:"Segunda"}],page:1,size:1,totalElements:2}))
    .mockResolvedValueOnce(Response.json({},{status:201}));
  vi.stubGlobal("fetch",api);
  const finish=vi.fn();
  render(<Editor owner action={{resource:"products"}} finish={finish} />);
  fireEvent.click(await screen.findByText("Próxima"));
  await screen.findByText("Segunda");
  fireEvent.change(screen.getByLabelText("Categoria"),{target:{value:"b"}});
  fireEvent.change(screen.getByLabelText("Nome"),{target:{value:"Café"}});
  fireEvent.change(screen.getByLabelText("Preço (R$)"),{target:{value:"1.234,50"}});
  fireEvent.click(screen.getByText("Salvar"));
  await waitFor(()=>expect(finish).toHaveBeenCalledOnce());
  expect(JSON.parse(api.mock.lastCall?.[1].body)).toEqual({type:"SIMPLE",categoryId:"b",name:"Café",price:"1234.50",destination:"KITCHEN"});
});

it("mantém o gerente em leitura e recupera a consulta após falha",async()=>{
  vi.stubGlobal("fetch",vi.fn().mockRejectedValueOnce(new Error()).mockResolvedValueOnce(Response.json({
    displayName:"Loja",timezone:"America/Manaus",serviceFeePercentage:"10.00",businessDayStart:"05:00",
    pizzaPricingRule:"HIGHEST_PRICE",allowWaiterCloseOrder:false,version:0,
  })));
  render(<Management area="configuracoes" owner={false} />);
  fireEvent.click(await screen.findByText("Tentar novamente"));
  await screen.findByText("05:00");
  expect(screen.queryByRole("button")).toBeNull();
});

it("limita opções, bloqueia duplo envio e descarta a senha após timeout",async()=>{
  const pending=Promise.withResolvers<Response>();
  const api=vi.fn(()=>pending.promise);
  vi.stubGlobal("fetch",api);
  render(<Editor owner={false} action={{resource:"team"}} finish={vi.fn()} />);
  const dialog=screen.getByRole("dialog",{name:"Cadastrar integrante"});
  expect(dialog.getAttribute("aria-labelledby")).toBe(screen.getByRole("heading").id);
  expect(screen.queryByText("Gerente")).toBeNull();
  const password=screen.getByLabelText("Senha temporária") as HTMLInputElement;
  fireEvent.change(password,{target:{value:"sentinel"}});
  fireEvent.change(screen.getByLabelText("Nome"),{target:{value:"Ana"}});
  fireEvent.change(screen.getByLabelText("E-mail"),{target:{value:"a@example.test"}});
  fireEvent.click(screen.getByText("Salvar"));
  for (const field of dialog.querySelectorAll("input,select")) expect(field.matches(":disabled")).toBe(true);
  fireEvent.submit(password.form!);
  pending.reject(new Error());
  const reload=await screen.findByText("Recarregar dados");
  expect(reload.matches(":disabled")).toBe(false);
  expect(password.matches(":disabled")).toBe(true);
  expect(api).toHaveBeenCalledOnce();
  expect(password.value.length).toBe(0);
  expect(screen.queryByText("Salvar")).toBeNull();
});

it("expõe o estado por texto e mantém a ação na linha certa",async()=>{
  vi.stubGlobal("fetch",async()=>Response.json({items:[{label:"01",capacity:4,id:"1",active:true}],page:0,size:20,totalElements:1}));
  render(<Management area="mesas" owner/>);
  const row=(await screen.findByRole("rowheader",{name:"01"})).closest("tr");
  expect(row?.textContent).toContain("Ativo");
  expect(row?.textContent).toContain("Desativar");
  expect(row?.textContent).not.toMatch(/Livre|Ocupada/);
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

it("rejeita cartão com campos financeiros e soma centavos acima do limite seguro de number",()=>{
  const row={orderId:id,serviceType:"TABLE",tableLabel:"1",customerLabel:null,number:"123456789",batchId:id,itemId:id,
    itemType:"SIMPLE",productName:"Pão",quantity:1,notes:null,sentAt:"2026",startedAt:null,readyAt:null,destination:"BAR",productionStatus:"PENDING",
    version:0,price:"6.00",subtotal:"6.00",payment:"PIX",status:"OPEN"};
  expect(()=>operationResult("kitchen",{items:[row],page:0,size:1,totalElements:1},200)).toThrow();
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

## comanda-digital-frontend/tests/pizza-management.test.tsx

~~~~~~tsx
// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import { afterEach, expect, it, vi } from "vitest";
import { PizzaManagement } from "../src/app/gestao/pizza-management";

afterEach(()=>{
  cleanup();
  vi.unstubAllGlobals();
});

it("salva só as células alteradas, preserva a revisão entre páginas e mantém a edição em conflito",async()=>{
  HTMLDialogElement.prototype.showModal=function(){this.open=true;};
  HTMLDialogElement.prototype.close=function(){this.open=false;};
  const product={id:"pizza",name:"Pizza",version:1,active:true,categoryActive:true,available:true};
  const sizes=["P","M","G","Família"].map((name,i)=>({id:"s"+i,name,active:true}));
  const flavor={id:"f",name:"Calabresa",active:true,version:4,
    prices:[{sizeId:"s0",price:"30.00"},{sizeId:"s3",price:"70.00"}]};
  const puts:unknown[]=[];
  vi.stubGlobal("fetch",async(path:string,init:RequestInit)=>{
    const {pathname,searchParams}=new URL(path,"http://localhost");
    if(pathname.endsWith("/pizza")) return Response.json(product);
    if(pathname.endsWith("/sizes")){
      const page=Number(searchParams.get("page"));
      const size=Number(searchParams.get("size")??20);
      return Response.json({items:sizes.slice(page*size,(page+1)*size),size,page,totalElements:4});
    }
    if(pathname.endsWith("/flavors")) return Response.json({items:[flavor],totalElements:1,page:0,size:20});
    if(pathname==="/api/store/products/pizza/flavors/f"&&init.method==="PUT"){
      puts.push(JSON.parse(String(init.body)));
      if(puts.length===3) return Response.json({code:"STALE_VERSION",message:"Outra pessoa alterou este cadastro."},{status:409});
      const prices=[{sizeId:"s0",price:"32.50"}];
      if(puts.length===1) prices.push(flavor.prices[1]);
      return Response.json({...flavor,prices,version:4+puts.length});
    }
    throw new Error("Requisição inesperada");
  });
  render(<PizzaManagement product={product} close={vi.fn()}/>);
  fireEvent.click(screen.getByText("Sabores"));
  await screen.findByText("Calabresa");
  fireEvent.click(screen.getByText("Editar"));
  const editor=within(screen.getByRole("dialog",{name:"Editar sabor"}));
  const small=await editor.findByLabelText<HTMLInputElement>("Preço · P");
  expect(editor.queryByRole("alert")).toBeNull();
  expect(small.hasAttribute("aria-describedby")).toBe(false);
  expect(editor.getAllByLabelText(/^Preço ·/)).toHaveLength(3);
  const next=editor.getByText("Próxima");
  const save=()=>fireEvent.click(editor.getByText("Salvar"));
  fireEvent.change(small,{target:{value:"32,50"}});
  expect(editor.getByText(/Salve antes de mudar de página/)).toBeTruthy();
  expect(next.matches(":disabled")).toBe(true);
  save();
  await waitFor(()=>expect(next.matches(":disabled")).toBe(false));
  expect(puts).toEqual([{name:"Calabresa",version:4,prices:[{sizeId:"s0",price:"32.50"}]}]);
  fireEvent.click(next);
  const family=await editor.findByLabelText<HTMLInputElement>("Preço · Família");
  expect(family.value).toBe("70,00");
  expect(editor.getAllByLabelText(/^Preço ·/)).toHaveLength(1);
  fireEvent.change(family,{target:{value:""}});
  save();
  await waitFor(()=>expect(editor.getByText("Anterior").matches(":disabled")).toBe(false));
  expect(puts[1]).toEqual({name:"Calabresa",version:5,prices:[{sizeId:"s3",unavailable:true}]});
  fireEvent.change(family,{target:{value:"0,00"}});
  save();
  const error=editor.getByRole("alert");
  expect(error.textContent).toContain("valor positivo");
  expect(family.getAttribute("aria-describedby")).toBe(error.id);
  expect(document.activeElement).toBe(family);
  expect(puts).toHaveLength(2);
  fireEvent.change(family,{target:{value:"65,90"}});
  save();
  await editor.findByText("Outra pessoa alterou este cadastro.");
  expect(puts[2]).toEqual({name:"Calabresa",version:6,prices:[{sizeId:"s3",price:"65.90"}]});
  expect(family.value).toBe("65,90");
  expect(family.matches(":disabled")).toBe(true);
  expect(editor.getByText("Recarregar dados")).toBeTruthy();
});

~~~~~~

## comanda-digital-frontend/tests/pizza.test.ts

~~~~~~ts
import { readFileSync } from "node:fs";
import { expect,it } from "vitest";
import { assemble,quote } from "../src/operations/pizza";
import { operationBody,operationQuery,operationResult } from "../src/operation-contracts";
import { validatedBody,validStoreBody,storeRoute } from "../src/store-contracts";

const cases=readFileSync("../comanda-digital-backend/src/test/resources/pizza.csv","utf8").trim().split(/\r?\n/);
it.each(cases)("centavos exatos %s",row=>{
  const [rule,flavors,extras,count,unit,total]=row.split(",");
  const value=quote(rule,flavors.split(" "),extras?extras.split(" "):[]);
  expect(value).toBe(unit);
  expect(BigInt(value.replace(".",""))*BigInt(count)).toBe(BigInt(total.replace(".","")));
});
const id=crypto.randomUUID(),other=crypto.randomUUID();
const choice={sizeId:id,flavorIds:[id,other],addonIds:[],expectedPricingRule:"AVERAGE_PRICE"};
it("revisa a regra mesmo em empate e bloqueia o novo limite",()=>{
  const product={productId:id,name:"Pizza",destination:"KITCHEN",sizes:[{sizeId:id,name:"M",maxFlavors:2}],
    flavors:[id,other].map(flavorId=>({flavorId,name:"A",prices:[{sizeId:id,price:"1.00"}]})),options:[]};
  expect(assemble(product,choice,1)?.pizza?.expectedPricingRule).toBe("AVERAGE_PRICE");
  product.sizes[0].maxFlavors=1;
  expect(assemble(product,choice,1)).toBeUndefined();
});
it("fecha a consulta de configuração e a seleção",async()=>{
  for(const query of ["","page=1","ids="+id+"&size=1","ids="+id+"&ids="+other])
    expect(operationQuery("pizzas",new URLSearchParams(query))).toBeNull();
  const batch=(pizza:object)=>operationBody("batches",{version:0,items:[{productId:id,quantity:999,expectedUnitPrice:"21999999999999.78",pizza}]});
  expect(batch(choice)).toBe(true);
  for(const extra of [{addonIds:["1-2-3-4-5"]},{flavorIds:[id,id.toUpperCase()]},{addonIds:[other],crustId:other},{fractions:[]}])
    expect(await validatedBody(new Request("http://localhost",{method:"POST",body:JSON.stringify({...choice,...extra})}),
      data=>batch(data as object))).toBeNull();
});
it("permite preço opcional no PUT e grade parcial tipada",()=>{
  const edit={version:0,categoryId:id,name:"Pizza",destination:"BAR"};
  expect(validStoreBody("products","PUT",edit)).toBe(true);
  expect(validStoreBody("products","PUT",{...edit,type:"SIMPLE",price:"1.00"})).toBe(false);
  expect(storeRoute("/store/products/"+id+"/flavors/"+other+"/status")?.methods).toEqual(["PATCH"]);
  expect(validStoreBody("flavors","PUT",{version:1,name:"A",prices:[{sizeId:id,unavailable:true}]})).toBe(true);
  expect(()=>validStoreBody("flavors","POST",{name:"A",prices:[{sizeId:id,price:"0.00"}]})).toThrow();
});
it("rejeita valores aninhados no KDS e em Prontos",()=>{
  const flavor={name:"A",fractionNumerator:1,fractionDenominator:1};
  const row={orderId:id,serviceType:"TABLE",tableLabel:"1",customerLabel:null,number:"123456789",batchId:id,itemId:id,
    itemType:"PIZZA",productName:"Pizza",quantity:1,notes:null,sentAt:"2026",startedAt:null,readyAt:null,
    destination:"BAR",productionStatus:"PENDING",version:0,pizza:{sizeName:"G",flavors:[flavor],options:[]}};
  const data={items:[row],page:0,size:1,totalElements:1};
  for(const name of ["kitchen","ready-items"]) {
    expect(operationResult(name,data,200)).toEqual(data);
    expect(()=>operationResult(name,{...data,items:[{...row,pizza:{...row.pizza,flavors:[{...flavor,price:"1.00"}]}}]},200)).toThrow();
  }
});

~~~~~~

## comanda-digital-frontend/tests/store.test.ts

~~~~~~ts
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { NextRequest } from "next/server";
import { POST } from "../src/app/api/[...path]/route";
import { decimal, localized } from "../src/app/gestao/model";
import { proxy } from "../src/proxy";

const origin="http://localhost:3100";
const id="12345678-1111-2222-3333-123456789abc";
const api=vi.fn();
beforeEach(()=>{
  vi.stubEnv("API_URL","http://api");
  vi.stubEnv("APP_ORIGIN",origin);
  vi.stubGlobal("fetch",api.mockReset());
});
afterEach(()=>{vi.unstubAllGlobals();vi.unstubAllEnvs();});

function request(path:string,method="GET",body?:string,source=origin,type="application/json") {
  return POST(new NextRequest(origin+"/api/store/"+path,{method,body,
    headers:{origin:source,cookie:"cd_session=server","Content-Type":type,Authorization:"Bearer ignored","X-Tenant-Id":id}}));
}

it("encaminha a categoria e a situação juntas na lista de produtos",async()=>{
  const path="products?categoryId="+id+"&active=true";
  api.mockResolvedValueOnce(Response.json({items:[],page:0,size:20,totalElements:0}));
  expect((await request(path)).status).toBe(200);
  expect(api).toHaveBeenCalledWith("http://api/store/"+path,expect.objectContaining({method:"GET"}));
});

it("interrompe a leitura do logout no primeiro byte e preserva a sessão",async()=>{
  const cancel=vi.fn();
  const pull=vi.fn((controller:ReadableStreamDefaultController<Uint8Array>)=>{
    if (pull.mock.calls.length>1) throw new Error("Leitura além do primeiro byte");
    controller.enqueue(Uint8Array.of(32));
  });
  const options={method:"POST",headers:{origin,cookie:"cd_session=server"},duplex:"half" as const,
    body:new ReadableStream({pull,cancel},{highWaterMark:0})};
  const req=new NextRequest(origin+"/api/auth/logout",options);
  const buffer=vi.spyOn(req,"text");
  const result=await POST(req);
  expect(result.status).toBe(400);
  expect(buffer).not.toHaveBeenCalled();
  expect(pull).toHaveBeenCalledOnce();
  expect(cancel).toHaveBeenCalledOnce();
  expect(result.headers.has("set-cookie")).toBe(false);
  expect(api).not.toHaveBeenCalled();
});

it("converte decimais localizados sem ponto flutuante",()=>{
  for (const [input,expected] of Object.entries({"12":"12.00","12,5":"12.50","12,50":"12.50",
    "1.234,50":"1234.50","0000,01":"0.01","999.999.999.999,99":"999999999999.99"})) {
    expect(decimal(input)).toBe(expected);
    expect(decimal(localized(expected))).toBe(expected);
  }
  for (const value of ["","1,234","1.23","12,500"," 12","-1","1e2","1.23.456","1,","1.234,555"])
    expect(decimal(value)).toBeNull();
});

it("nega localmente rota, mídia, tamanho, método, origem e contratos inválidos",async()=>{
  for (const method of ["POST","PUT","PATCH"]) for (const source of ["",origin+".example"]) {
    const path=method==="POST"?"tables":"tables/"+id+(method==="PATCH"?"/status":"");
    expect((await request(path,method,"{}",source)).status).toBe(403);
  }
  for (const path of ["team/"+id+"%2Fstatus","team/"+id+"%2E","settings/x","orders","products/1","tables/"+id+"/other"])
    expect((await request(path)).status).toBe(404);
  for (const path of ["tables?active=True","products?categoryId=123","team?page=0&page=1","settings?tenantId=x","categories?size=101"])
    expect((await request(path)).status).toBe(400);
  expect((await request("categories","DELETE")).status).toBe(405);
  expect((await request("categories","POST","{}",origin,"text/plain")).status).toBe(415);
  for (const body of ['{"name":null}','{"name":"C","tenantId":"X"}','{"name":"C"}{}',"[]"])
    expect((await request("categories","POST",body)).status).toBe(400);
  expect((await request("categories","POST",JSON.stringify({name:"A".repeat(16385)}))).status).toBe(413);
  for (const version of [-1,"1",false,null,1.2,Number.MAX_SAFE_INTEGER+1])
    expect((await request("tables/"+id+"/status","PATCH",JSON.stringify({version,active:true}))).status).toBe(400);
  expect(api).not.toHaveBeenCalled();
});

it("preserva os tokens originais e limita os campos e erros",async()=>{
  const raw='{"version":1.0, "active":false,"active":true}';
  for (const code of ["CATEGORY_INACTIVE","ACCOUNT_CONFLICT","TABLE_CONFLICT","CATEGORY_CONFLICT","PRODUCT_CONFLICT","NOT_FOUND","STALE_VERSION"]) {
    const status=code==="NOT_FOUND"?404:409;
    api.mockResolvedValueOnce(Response.json({code,message:"private",fields:{price:"private",token:"private"}},{status}));
    const response=await request("tables/"+id+"/status","PATCH",raw);
    expect(response.status).toBe(status);
    expect(response.headers.get("cache-control")).toBe("private, no-store");
    expect(response.headers.has("set-cookie")).toBe(false);
    const body=await response.json();
    expect(body.code).toBe(code);
    expect(body.fields).toEqual({price:"Confira este campo."});
    expect(body.message).not.toContain("private");
    expect(api.mock.lastCall?.[1]).toMatchObject({body:raw,method:"PATCH",redirect:"error",
      headers:{Authorization:"Bearer server","Content-Type":"application/json"}});
    expect(api.mock.lastCall?.[1].headers).not.toHaveProperty("X-Tenant-Id");
  }
});

it("projeta detalhes e listas, trata upstream incompatível sem apagar cookie",async()=>{
  const row={id,name:"Ana",email:"a@example.test",role:"OWNER",active:true,version:1};
  const privateRow={...row,hash:"private"};
  api.mockResolvedValueOnce(Response.json(privateRow))
    .mockResolvedValueOnce(Response.json({items:[privateRow],page:0,size:1,totalElements:1}))
    .mockResolvedValueOnce(Response.json({name:"private"})).mockRejectedValueOnce(new Error());
  expect(await (await request("team/"+id)).json()).toEqual(row);
  expect((await (await request("team?size=1")).json()).items).toEqual([row]);
  for (let i=0;i<2;i++) {
    const result=await request("team/"+id);
    expect(result.status).toBe(503);
    expect(result.headers.has("set-cookie")).toBe(false);
  }
});

it("proxy distingue expiração, troca obrigatória, timeout e negação antes do streaming",async()=>{
  const req=new NextRequest(origin+"/gestao",{headers:{cookie:"cd_session=test"}});
  api.mockResolvedValueOnce(new Response(null,{status:401}))
    .mockResolvedValueOnce(Response.json({role:"ADMIN",mustChangePassword:true}))
    .mockRejectedValueOnce(new Error()).mockResolvedValueOnce(new Response(null,{status:503}))
    .mockResolvedValueOnce(Response.json({role:"ADMIN",name:"private",mustChangePassword:false}));
  expect((await proxy(req)).headers.get("location")).toBe(origin+"/login");
  expect((await proxy(req)).headers.get("location")).toBe(origin+"/alterar-senha");
  for (let i=0;i<2;i++) {
    const retry=await proxy(req);
    expect(retry.status).toBe(503);
    expect(retry.headers.get("cache-control")).toBe("private, no-store");
    expect(retry.headers.has("set-cookie")).toBe(false);
    expect(await retry.text()).toContain("Tentar novamente");
  }
  const denied=await proxy(req);
  expect(denied.status).toBe(403);
  expect(denied.headers.get("cache-control")).toBe("private, no-store");
  expect(await denied.text()).not.toContain("private");
});

~~~~~~

## comanda-digital-frontend/tests/workstation.test.tsx

~~~~~~tsx
// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { Workstation } from "../src/operations/workstation";
import { assemble } from "../src/operations/pizza";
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

function pizzaDraft(){
  const flavorIds=[crypto.randomUUID(),crypto.randomUUID()];
  const product={productId:id,name:"Pizza",destination:"KITCHEN",sizes:[{sizeId:id,name:"M",maxFlavors:2}],
    flavors:flavorIds.map((flavorId,i)=>({flavorId,name:"Sabor "+i,prices:[{sizeId:id,price:"12.00"}]})),options:[]};
  const pizza=assemble(product,{sizeId:id,flavorIds,addonIds:[],expectedPricingRule:"HIGHEST_PRICE"},2,"Sem sal")!;
  sessionStorage.setItem(draft,JSON.stringify({version:0,lines:[pizza]}));
  return product;
}

it("reconfirma a regra no rascunho mesmo sem alteração do preço",async()=>{
  const product=pizzaDraft();
  const api=vi.fn(async()=>Response.json({pizzaPricingRule:"AVERAGE_PRICE",items:[product]}));
  vi.stubGlobal("fetch",api);
  const send=vi.fn();
  render(<Cart storage={draft} version={0} epoch={0} act={send} disabled={false} showMenu={false} changed={vi.fn()}/>);
  fireEvent.click(screen.getByText(/Ver carrinho/));
  const confirm=await screen.findByText("Confirmar novos preços");
  expect(screen.getByText("Enviar pedido").matches(":disabled")).toBe(true);
  fireEvent.click(confirm);
  expect(JSON.parse(sessionStorage.getItem(draft)!).lines[0].pizza.expectedPricingRule).toBe("AVERAGE_PRICE");
  fireEvent.click(screen.getByText("Enviar pedido"));
  expect(send.mock.calls[0][1].items[0]).toEqual({productId:id,quantity:2,notes:"Sem sal",expectedUnitPrice:"12.00",
    pizza:{sizeId:id,flavorIds:product.flavors.map(f=>f.flavorId),addonIds:[],expectedPricingRule:"AVERAGE_PRICE"}});
  expect(api).toHaveBeenCalledOnce();
});

it("bloqueia pizza restaurada com máximo menor e permite remover",async()=>{
  const product=pizzaDraft();
  product.sizes[0].maxFlavors=1;
  vi.stubGlobal("fetch",async()=>Response.json({pizzaPricingRule:"HIGHEST_PRICE",items:[product]}));
  render(<Cart storage={draft} version={0} epoch={0} act={vi.fn()} disabled={false} showMenu={false} changed={vi.fn()}/>);
  fireEvent.click(screen.getByText(/Ver carrinho/));
  await screen.findByText("Indisponível. Remova ou substitua.");
  expect(screen.getByText("Enviar pedido").matches(":disabled")).toBe(true);
  fireEvent.click(screen.getByText("Remover"));
  expect(sessionStorage.getItem(draft)).toBeNull();
});

it("preserva a intenção de pizza após falha sem reprecificar o envio incerto",async()=>{
  pizzaDraft();
  const pizza=JSON.parse(sessionStorage.getItem(draft)!).lines[0].pizza;
  const body=JSON.stringify({version:0,items:[{productId:id,pizza,quantity:2,expectedUnitPrice:"12.00"}]});
  const key=crypto.randomUUID();
  const api=vi.fn(async(url:string,init:RequestInit)=>{
    if(init.method==="POST") throw new Error();
    if(url.endsWith("/orders/"+id)) return Response.json({orderId:id,number:"123456789",tableLabel:"01",
      serviceType:"TABLE",status:"OPEN",subtotal:"0.00",version:0,items:[]});
    return page([]);
  });
  vi.stubGlobal("fetch",api);
  const slot="cd4:"+id+":"+id+":intent:salao:batches";
  sessionStorage.setItem(slot,JSON.stringify({key,path:"/orders/"+id+"/batches",body}));
  render(<Workstation area="salao" user={user}/>);
  fireEvent.click(await screen.findByText("Verificar envio"));
  await screen.findByText(/Resultado incerto/);
  expect(api.mock.calls.some(([url])=>url.includes("/orders/pizzas"))).toBe(false);
  expect(api.mock.calls.find(([,init])=>init.method==="POST")?.[1]).toMatchObject({body,headers:{"Idempotency-Key":key}});
  expect(sessionStorage.getItem(slot)).not.toBeNull();
});

~~~~~~

## comanda-digital-frontend/vitest.config.ts

~~~~~~ts
import { defineConfig } from "vitest/config";
export default defineConfig({ test: { include: ["tests/**/*.test.ts*"], maxWorkers: 3 } });

~~~~~~

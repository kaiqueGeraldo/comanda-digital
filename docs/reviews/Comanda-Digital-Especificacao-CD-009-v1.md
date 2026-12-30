# Prompt para revisão externa da especificação CD-009 · v1 · 30/12/2026

Atue como Tech Lead independente de Java 21, Spring Boot 4, PostgreSQL 17 e Next.js 16. Responda em pt-BR. Avalie se o CD-009 sobre a base local 2c1045f está pronto para implementação. O pedido desta rodada autoriza somente especificação e consolidado, apesar do limite anterior preservado em AGENTS.md. Não implemente código ou migrations.

## Escopo e decisões fechadas

Revise o dashboard e os relatórios por dia, semana ISO, mês e ano operacionais. Considere fixos o isolamento por unidade, acesso exclusivo de OWNER e MANAGER aos relatórios, V1–V7 imutáveis, preservação do legado, réplica única online, precisão decimal, separação de vendas, recebimentos, decisões e conferência integral, apenas GET sem SSE na nova área e impressão local. Respeite as exclusões do slice e o limite do CD-010.

## Questões para investigação

1. Tente refutar a estratégia NOT VALID em instalação vazia e atualização populada. Confira INSERT de exceção, UPDATE de pendência antiga, proteção dos terminais e abatimento de aprovações sem dia. Os avisos explicam a cobertura?
2. Compare a ordem proposta com os fontes anexos. Procure ciclos com edição de preferências, quitação, preparo, decisão, replay e fechamento de turno. Identifique o instante e os locks de cada leitura, inclusive no corte dentro da transação.
3. Refaça as contas com parcelas iguais, pizza, decisões sucessivas, corte alterado, ano novo e turno atravessando o corte. Verifique cardinalidade, limites numéricos, paginação, seletividade e orçamento de SQL. Separe o que exige EXPLAIN e medição futura.
4. Examine RBAC, projeções, cache, erros, navegação, acessibilidade e impressão. Avalie se categoria atual e último nome vendido são claros e se as questões abertas de histórico, volume e contenção bloqueiam implementação.

## Formato da resposta

Apresente parecer de aprovar, aprovar com ressalvas ou revisar antes de implementar. Ordene achados por gravidade crítica, alta, média ou baixa. Para cada um informe ID, fonte e seção ou método, evidência, cenário reproduzível, impacto, recomendação mínima e teste de aceite. Diferencie falha demonstrada de hipótese. Termine com riscos residuais e questões abertas. Declare explicitamente se não houver bloqueios. Não presuma testes executados.

---

## Fonte integral — docs/slices/CD-009.md

SHA-256 eae050e7fae8365c7a61297acfab8030259e12bcd3f3e71f3cd97c004e30ced7 · 32756 bytes

# CD-009 — Dashboard financeiro e relatórios por período operacional

**Especificação v1 para revisão · base local `2c1045f` após CD-008.** Apenas planejamento. A migration, os comandos, as leituras, a interface e os testes abaixo são trabalho futuro.

**Resultado verificável.** Às 02:00 de 01/01, com corte às 05:00, a gestão abre “Hoje” e vê 31/12. Uma parcela aplicada antes do corte e a quitação depois aparecem em dias diferentes. A venda inteira pertence ao fechamento. A conferência preserva o turno completo. A pessoa consegue explicar cada diferença sem somar vendas e recebimentos.

## Responsabilidades

| Fronteira | Responsabilidade |
| --- | --- |
| identity e tenant | Revalidar sessão e unidade. Tenant fornece fuso e corte na transação chamadora e uma função pura de data operacional compartilhada com billing, ordering e reporting |
| ordering | Registrar o dia do encerramento e da decisão, manter autoria, quantidades válidas e detalhe da comanda |
| billing | Preservar a classificação V6 de parcelas, turnos e movimentos. Coordenar a quitação e fornecer a conferência existente |
| catalog | Fornecer vínculo de categoria atual. A venda mantém preço, tipo e nome do lançamento |
| reporting | Projetar diretamente em SQL parametrizado os fatos da loja, sem repositórios de escrita, entidades lazy ou chamadas HTTP internas. Definir intervalos, agrupamentos e DTOs de leitura |
| audit | Preservar os eventos transacionais dos comandos. Sem evento para consulta ou impressão |
| Next.js | Proteger página, restringir o BFF, formatar valores, navegar e imprimir detalhes sob demanda |

Aplicam-se [arquitetura](../ARCHITECTURE.md), [domínio](../DOMAIN_AND_RULES.md), [roadmap](../SLICES.md), [Design System](../DESIGN_SYSTEM.md) e os contratos de [gestão](CD-003.md), [pizza](CD-006.md), [caixa](CD-007.md) e [ajustes](CD-008.md).

## Persistência e transição para V8

Planejar `V8__operational_reporting.sql` transacional em PostgreSQL 17 com réplica parada. V1–V7 imutáveis, Hibernate em `validate`. Medir duração, bloqueios DDL, espaço e WAL em cópia populada. Reiniciar só com escritores compatíveis. Sem cubo, materialização, limpeza física, mudança de revisão, auditoria retroativa ou alteração de snapshots.

Adicionar duas colunas `date` anuláveis sem default. Usar as equivalências abaixo como CHECKs nomeados `NOT VALID`, com teste adicional de finitude para datas presentes. Assim o banco cobra cada INSERT e UPDATE novo, sem varrer e rejeitar terminais antigos. Não executar VALIDATE sobre o legado incompatível.

| Tabela | Constraint e equivalência | Fonte |
| --- | --- | --- |
| customer_order | `ck_order_closed_day` · `(status IN ('CLOSED','CANCELLED')) = (closed_operational_date IS NOT NULL)` | closed_at |
| cancellation_request | `ck_request_decided_day` · `(status IN ('APPROVED','REJECTED')) = (decided_operational_date IS NOT NULL)` | decided_at |

- Substituir os corpos via CREATE OR REPLACE, preservando assinaturas, triggers e proteções de histórico. A V6 já recusa **todo** UPDATE com OLD terminal em `guard_service()` via `freeze_service` BEFORE UPDATE. Conservar essa recusa, inclusive NULL → data no legado, e a comparação nula segura do trio de serviço congelado. Rejeitar mudança de data já presente e exigir atribuição apenas na transição ativa → terminal. INSERT continua coberto pelo CHECK, a aplicação abre em OPEN.
- A V7 usa `cancellation_transition` BEFORE INSERT OR UPDATE. Em `guard_cancellation()` manter INSERT REQUESTED sem data ou exceção entregue já APPROVED com data. Em UPDATE permitir exclusivamente REQUESTED sem data → APPROVED/REJECTED com data, preservando a comparação original dos campos imutáveis e o erro 23514. Recusar toda atualização posterior. Manter os CHECKs de versão, motivo, autoria e igualdade dos instantes da exceção.
- Os guards protegem presença, transição e imutabilidade. O serviço calcula a data correta sob os locks abaixo. Não consultar configurações dentro de triggers, nem prometer validar conversão de fuso contra SQL externo arbitrário.
- Não desligar triggers nem executar backfill. O fuso e o corte efetivos de cada evento passado não são recuperáveis com segurança. OPEN/CLOSING e REQUESTED anteriores seguem nulos até sua própria transição. Preservar inclusive parcelas anteriores à V6 sem turno/data e os CHECKs NOT VALID da V6.

**Cobertura.** Cada eixo filtra exclusivamente sua coluna congelada. NULL fica fora de intervalos, totais, denominadores, ranking e páginas daquele eixo. O resumo retorna quatro indicadores globais da unidade por EXISTS, independentes do período, para CLOSED, CANCELLED, CONFIRMED e decisões finais sem dia. Exibir aviso persistente “Há histórico sem data operacional” com os grupos afetados e explicar a exclusão, inclusive em período vazio. Sem atribuir valor, quantidade ou data a um período desconhecido. Detalhes existentes por ID e histórico de ajustes permanecem acessíveis sob suas permissões. Uma parcela V6 datada conta mesmo se a comanda pré-V8 não tiver dia. Uma aprovação V7 sem dia continua reduzindo o consumo de comanda encerrada após V8.

## Relógio, transações e ordem de locks

Extrair de `Settlement.day` a regra comum. Para o instante persistido t, converter com ZoneId de `tenant.timezone`. Usar a data civil local menos um dia civil se e somente se a hora local for anterior a `tenant_settings.business_day_start`. No corte já vale o dia novo. Partir sempre do instante, inclusive em lacunas e repetições de hora. Não subtrair 24 h, truncar UTC ou depender do fuso da JVM, sessão SQL ou navegador.

Uma escrita continua READ COMMITTED em `Commands.run` e `StoreCommands.write`. Ordem global com etapas dispensáveis omitidas, sem promoção ou retorno. Unidade ativa FOR SHARE → ator revalidado FOR SHARE → reserva de idempotência → turno → mesa(s) → raiz da comanda → preferências → itens → solicitação. Conjuntos em ordem de UUID do PostgreSQL. O lock inicial na unidade estabiliza timezone contra `TenantService` FOR UPDATE. Ler fuso e corte juntos pelo tenant autenticado com `FOR SHARE OF s` apenas em tenant_settings s no ponto das preferências. Reutilizar a leitura de `Register.settings` no pagamento e expor em tenant uma leitura restrita equivalente para ordering, sem dependência de controller.

| Caminho observado e mudança | Instante definitivo e persistência |
| --- | --- |
| `Payments.confirm` já trava turno SHARE, chama `Orders.acquire(...,true)` com mesa quando houver, revalida o vínculo, lê `Register.settings` e só depois trava itens na quitação de mesa. Passar o calendário lido para `Orders.settle` sem nova leitura | Manter confirmed_at de Register.now e seu dia. Na quitação obter uma única vez greatest(clock_timestamp(), opened_at da comanda, confirmed_at). Derivar desse resultado closed_at e closed_operational_date no mesmo UPDATE. Mesmo na última parcela os dois dias podem divergir. Parcial em CLOSING deixa ambos nulos |
| `OrderController` → `Orders.lock(...,true)` → change → `Orders.transition`. Em CANCELLED adquirir preferência após raiz, mantendo verificações de consumo zero e ausência de pagamentos. Sem turno ou lock de item | Usar greatest(clock_timestamp(), opened_at) uma vez para o par de encerramento. OPEN e CLOSING mantêm NULL. CLOSED financeiro continua exclusivo da quitação |
| `Adjustments.lock` hoje faz acquire(...,false) e logo trava o item. Separar os passos. Para decisão ou pedido com deliveredException=true inserir leitura compartilhada **após raiz e antes do item**. Na decisão travar depois a solicitação e revalidar cadeia, versões, saldo e estado. Pedido comum dispensa preferência | Decisão usa greatest(clock_timestamp(), requested_at) uma vez, inclusive REJECTED. Exceção usa um único clock_timestamp() para requested_at e decided_at já no INSERT APPROVED. Derivar decided_operational_date do mesmo instante. REQUESTED fica sem data |

Capturar o instante final no banco depois das esperas e validações, por projeção escalar incluindo os limites temporais necessários, e vincular o mesmo valor com precisão do PostgreSQL e o LocalDate ao DML. Até uma consulta extra de calendário e uma de instante por comando, independentes dos itens. Congelar no commit da transação que grava o fato. Preservar contratos, assinaturas de intenção, auditoria, revisão, releitura após espera e sinais pós-commit. Rollback desfaz tudo. Replay devolve resultado original sem recalcular datas. O replay de WAITER ainda verifica a preferência e termina ali.

A edição de preferências em Settings.save trava s para UPDATE e não busca raiz ou item. O envio de pizza segue raiz → preferência → catálogo. Preparo termina no item, transferência trava o par de mesas antes da raiz e fechamento de turno dispensa a raiz. Assim nenhum novo caminho segura item enquanto espera preferência. A espera por edição pode prolongar o lock de raiz e atrasar pagamento da mesma comanda. Medir espera, manter timeout e rollback com 503 recuperável, sem rede sob lock. Relatórios não tomam locks de linha.

## Período e medidas

No primeiro SELECT de cada relatório ler `clock_timestamp()` uma vez, fuso e corte da loja no mesmo snapshot, sem FOR SHARE. Esse instante é queriedAt, a regra anterior produz today. A âncora é date ou today quando omitida. Usar calendário ISO e intervalo **[startDate, endDateExclusive)** diretamente sobre colunas date, inclusive para contagens.

| period | Início | Fim exclusivo |
| --- | --- | --- |
| DAY | Âncora | Dia seguinte |
| WEEK | Segunda da semana da âncora | Segunda seguinte, mesmo em outro ano |
| MONTH | Primeiro dia do mês | Primeiro dia do próximo mês |
| YEAR | 1º de janeiro do ano civil | 1º de janeiro seguinte |

Semana inclui domingo. Não filtrar por número de semana isolado. Aceitar períodos futuros vazios e anos bissextos. Horários civis exibidos são referência pela configuração vigente. Depois de mudança de fuso/corte ou em transição de horário local, o conjunto de fatos classificados pode divergir dessa janela nominal. Nunca reconstruir a seleção pelos horários exibidos.

### Vendas e histórico

Para cada item i, A(i) é a soma de quantity de **todas** as solicitações APPROVED dele, inclusive exceções, independentemente da data de decisão. V(i) = quantity − A(i). R(i) = unit_price_snapshot × V(i). Exigir 0 ≤ V(i) ≤ quantity. Ausência de aprovações vale zero. Preservar valor original no detalhe. Não somar filhos de pizza, sabores, bordas ou adicionais nem refazer preços.

Por raiz o, S(o) = soma de R(i) dos seus lotes, F(o) = service_fee_amount_snapshot, T(o) = S(o) + F(o). CLOSED datada exige serviço congelado, inclusive zero. CANCELLED sem consumo e sem pagamento tem S, F e T iguais a zero, com serviço ausente tratado como zero. Manter raízes sem lote. Inconsistência de invariantes financeiras falha com erro interno sem retornar parciais.

Somente CLOSED por closed_operational_date entra em vendas. N = quantidade de raízes = TABLE + COUNTER. Somar S, F e T uma vez por raiz. Ticket médio = soma de T dividida por N, escala 2 HALF_UP, ou "0.00" se N = 0. Histórico usa a mesma data, inclui também CANCELLED e aplica seus filtros só à própria lista.

### Recebimentos, movimentos e turnos

Selecionar payment CONFIRMED pela própria operational_date inclusive em comanda ainda CLOSING. Contar parcelas e somar applied_amount por método. O recebido líquido é a soma dos quatro aplicados. Troco já foi abatido. Somar separadamente amount positivo por tipo DEPOSIT e WITHDRAWAL pela operational_date de cash_register_movement. Fundo, movimentos e diferenças não compõem vendas ou recebimentos.

Selecionar turnos OPEN e CLOSED pela operational_date da abertura. Para cada shift_id da página somar todas as parcelas confirmadas e todos os movimentos do turno, sem recorte adicional de dia. Responsável é quem abriu. Em OPEN mostrar valores parciais e nenhuma diferença. Em CLOSED ler as quatro linhas imutáveis de shift_reconciliation. Esperado em dinheiro = fundo + aplicado em CASH + suprimentos − sangrias, nos demais meios = aplicado. Diferença = contado − esperado, positiva “Sobra”, negativa “Falta”, zero “Conferido”. Não compensar diferenças entre meios.

### Produtos e cancelamentos

- Ranking usa só itens com V > 0 das CLOSED selecionadas. Uma linha por product_id da unidade, somando V e R, sem serviço. Usar item_type e product_name_snapshot do último lançamento válido selecionado por sent_at do lote e id do item decrescentes. Agregar tamanhos e renomeações do mesmo produto. Produtos homônimos distintos ficam separados. Exibir “Categoria atual” por product.category_id → category.name, inclusive inativos. V4/V5 não congelam categoria. Mudanças de cadastro podem mudar esse rótulo, preservando os valores. Receita do ranking completo = subtotal de vendas.
- Selecionar decisões APPROVED e REJECTED por decided_operational_date mesmo se a comanda estiver ativa ou encerrar em outro período. Para APPROVED contar decisões e itens distintos por order_item_id separadamente, somar unidades solicitadas e unit_price_snapshot × quantity da solicitação. Contar como exceções as decisões com delivered_exception verdadeiro, já incluídas nas aprovações. REJECTED só conta rejeições e aparece com valor cancelado zero. REQUESTED fica fora. Não inferir exceção pelo estágio atual. Contagem de itens distintos não é aditiva entre dias.
- Contar separadamente comandas CANCELLED por closed_operational_date, inclusive sem itens. Consultá-las pelo filtro de comandas. Não criar decisão sintética ou subtrair cancelamentos novamente das vendas.

Usar NUMERIC sem estreitar somas, BigDecimal exato e inteiros sem perda. Somente o ticket arredonda valores financeiros. Conjuntos vazios retornam zeros e listas vazias.

## Contratos Spring e BFF

Somente GET nas cinco rotas abaixo, com prefixo `/api` no navegador. Sem corpo, escrita, reserva ou exigência de Idempotency-Key. Não encaminhar essa chave. BFF usa somente cd_session HttpOnly e Bearer montado no servidor. Aplicar `Cache-Control: private, no-store` inclusive a erros, página e respostas intermediárias. Sem cache de dados no Next.js ou armazenamento persistente no cliente.

- G = OWNER e MANAGER. Proteger explicitamente os cinco GET em Security.java, incluir /reports no tratamento de cache e caminhos/métodos, negar por padrão. BFF verifica /auth/me antes de validar a query e Spring revalida independentemente sessão, versão, papel, conta e unidade ativos. ADMIN, WAITER, CASHIER e KITCHEN recebem 403 FORBIDDEN inclusive com query inválida em rota publicada. Aplicar o mesmo bloqueio na página com `proxy.ts` antes do streaming e segunda validação no servidor. Sem sessão, API 401 INVALID_SESSION e página → /login. Troca obrigatória tem precedência, 403 PASSWORD_CHANGE_REQUIRED e página → /alterar-senha.
- Usar somente tenant autenticado em cada consulta, subconsulta, EXISTS, contagem, CTE e junção por chave composta. Nunca aceitar escopo do cliente. Detalhes externos continuam 404 NOT_FOUND. Não ampliar nem restringir perfis das APIs anteriores.
- Ambas as camadas validam parâmetros decodificados uma vez, inclusive multiplicidade antes de converter em mapa. Recusar nomes extras, pares vazios, repetidos mesmo iguais, valores em branco, caixa incorreta, listas, encoding inválido e coerções. period opcional padrão DAY, enum exato da tabela. date opcional em dez caracteres ASCII YYYY-MM-DD com calendário estrito, sem hora, anos 0001–9999. Rejeitar intervalos cujo início ou fim exclusivo não caiba nesses quatro dígitos.
- Somente listas admitem page e size opcionais, decimais ASCII sem sinal, padrões 0 e 20, limites 0–21474836 e 1–100. Offset = page × size em inteiro longo. Página além do fim devolve items vazio e total correto. Somente orders admite status CLOSED ou CANCELLED e serviceType TABLE ou COUNTER, opcionais e cumulativos. Ausência inclui ambos.
- Erro fechado com code, message pt-BR e fields opcional restrito a nomes públicos. 400 VALIDATION_ERROR para entrada inválida, 404 NOT_FOUND para rota ausente, 405 para método indevido, 500 INTERNAL_ERROR para falha interna e 503 UNAVAILABLE para indisponibilidade ou upstream incompatível. BFF projeta recursivamente só campos contratados, rejeita resposta fora do esquema. Sem eco de entradas, stack, motivo, cliente, corpos, tokens, cookies, tickets ou valores sensíveis em logs.

### Projeções fechadas de sucesso 200

Todos os campos obrigatórios. `?` indica valor anulável com chave presente. IDs são UUIDs canônicos internos, number é string de nove dígitos, nomes e identificações são texto. Instantes UTC ISO 8601, datas ISO locais, timezone IANA, businessDayStart HH:mm. Valores monetários em strings decimais com ponto e duas casas, sem expoente, sinal negativo só em esperado de dinheiro e diferenças. Contagens, quantidades e paginação em inteiros JSON não negativos seguros, sem truncamento ou conversão silenciosa. Flags booleanas. Usar centavos BigInt na UI para aritmética monetária.

`Context` = period, date (âncora resolvida), today, startDate, endDateExclusive, queriedAt, timezone, businessDayStart. Cada lista devolve exatamente context, items, page, size, totalElements após filtros e antes da paginação. Ordem indicada abaixo, desempate por UUID na ordem do banco.

| GET Spring | Resposta | Ordem da lista |
| --- | --- | --- |
| /reports/summary | context, sales, receipts, movements, cancellations, undated | Sem paginação |
| /reports/products | Lista de ProductRow | revenue DESC, validQuantity DESC, productId ASC |
| /reports/shifts | Lista de ShiftRow | operationalDate DESC, openedAt DESC, shiftId DESC |
| /reports/orders | Lista de OrderRow | closedOperationalDate DESC, closedAt DESC, orderId DESC |
| /reports/cancellations | Lista de DecisionRow | decidedOperationalDate DESC, decidedAt DESC, requestId DESC |

| Objeto | Campos exatos |
| --- | --- |
| sales | closedCount, tableCount, counterCount, subtotal, serviceFeeAmount, total, averageTicket |
| receipts | paymentCount, appliedAmount, methods (lista de Method) |
| Method | method, paymentCount, appliedAmount |
| movements | depositAmount, withdrawalAmount |
| cancellations | approvedCount, distinctItemCount, cancelledQuantity, cancelledAmount, deliveredExceptionCount, rejectedCount, cancelledOrderCount |
| undated | hasClosedOrders, hasCancelledOrders, hasConfirmedPayments, hasDecisions |
| ProductRow | productId, productName, itemType (SIMPLE ou PIZZA), currentCategoryName, validQuantity, revenue |
| ShiftRow | shiftId, operationalDate, status (OPEN ou CLOSED), openedAt, openedByName, closedAt?, closedByName?, openingFloat, methods (lista de Method), movements, reconciliation (lista de Line) |
| Line | method, expectedAmount, countedAmount, differenceAmount |
| OrderRow | orderId, number, serviceType, tableLabel?, customerLabel?, closedOperationalDate, closedAt, status, subtotal, serviceFeeAmount, total |
| DecisionRow | requestId, orderId, number, productName, quantity, status (APPROVED ou REJECTED), deliveredException, cancelledAmount, requestedAt, requestedByName, decidedOperationalDate, decidedAt, decidedByName |

methods sempre contém CASH, PIX, CREDIT_CARD e DEBIT_CARD nessa ordem, inclusive zeros. reconciliation segue a mesma ordem quando fechado, vazia em OPEN com ambos os campos de fechamento nulos. TABLE traz somente tableLabel preenchido (rótulo atual da mesa final), COUNTER somente customerLabel. Autores por nome atual inclusive inativos. DecisionRow usa nome congelado do item. Sem motivos nas listas. Os dois detalhes usam os contratos existentes, sem query ou adaptações de permissão.

## Consultas, volume e índices

Cada GET de reporting usa `@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)` no serviço público chamado via proxy Spring. Materializar DTOs dentro da transação, sem lazy loading posterior. Sem lock pessimista. Tetos de SELECTs de negócio por requisição, incluindo contexto. Somar uma leitura de autenticação do Spring e, via BFF, uma de /auth/me. Proxy e página validam sessão separadamente na navegação. Sem GET de detalhe por linha.

| GET | Teto | Decomposição |
| --- | ---: | --- |
| summary | 6 | Contexto, vendas e contagem CANCELLED, parcelas por meio, movimentos por tipo, decisões, quatro EXISTS de legado em uma instrução |
| products | 3 | Contexto, contagem de produtos válidos agrupados, página agregada com nome escolhido por janela e categoria em lote |
| shifts | 6 | Contexto, contagem, página de raízes com autores, parcelas agrupadas por turno/meio, movimentos por turno/tipo, linhas de conferência. Últimas três limitadas ao conjunto de IDs da página |
| orders | 4 | Contexto, contagem, raízes da página com mesa, subtotais em lote pelos IDs selecionados |
| cancellations | 3 | Contexto, contagem, página de decisões com item, lote, raiz e autores pelas FKs compostas |

1. Limitar raízes pelo tenant e intervalo antes de expandir lotes. Para os itens selecionados agregar APPROVED por tenant e item sem filtro temporal. LEFT JOIN de no máximo um resultado por item e COALESCE zero. Agregar por comanda antes de associar serviço e contar por tipo. Para produtos agrupar antes de paginar. Para decisões partir da solicitação, sem expandir outros itens da mesma comanda.
2. Proibidos joins diretos de order_item com payment ou de payment com cash_register_movement, inclusive para conferência. Nunca usar SUM(DISTINCT ...). Valores iguais são fatos distintos. Montar turnos com mapas por ID e meio em O(size × 4) após agregação. Pular leituras de filhos de página vazia.
3. Com índices seletivos e agregação por hash em memória, trabalho esperado proporcional às raízes, itens, aprovações associadas, parcelas, movimentos e decisões lidos, além das buscas indexadas. Ranking de P produtos pode custar O(P log P) e a janela de nomes até O(I log I) para I itens. Contagem de produtos pode repetir a agregação. OFFSET profundo percorre linhas descartadas. Turnos longos exigem todos os seus lançamentos. Orçamento constante de consultas não limita linhas, memória, spill ou duração do snapshot. Manter transação curta e medir antes de otimizar.

### B-trees propostas na V8

| Tabela | Chaves na ordem, predicado quando parcial | Trade-off |
| --- | --- | --- |
| customer_order | (tenant_id, closed_operational_date DESC, closed_at DESC, id DESC) WHERE status IN ('CLOSED','CANCELLED') | Localiza período e ordena histórico. Uma entrada ao encerrar. Filtros de tipo/status residuais |
| payment | (tenant_id, operational_date, method) | Uma entrada por parcela. Favorece faixa e agrupamento, mantém acesso por turno separado |
| cash_register_shift | (tenant_id, operational_date DESC, opened_at DESC, id DESC) | Pagina abertura sem depender da data de fechamento. Custo adicional na abertura |
| cash_register_movement | (tenant_id, operational_date, type) | Uma entrada por movimento, útil para dias seletivos |
| cancellation_request | (tenant_id, decided_operational_date DESC, status, decided_at DESC, id DESC) WHERE status IN ('APPROVED','REJECTED') | Entrada na decisão ou exceção. Status antes do instante pode exigir sort ao combinar estados |

Manter os predicados parciais explícitos nas consultas, inclusive com filtros opcionais. Índices incluem chaves nulas elegíveis para os EXISTS. Reutilizar order_batches, batch_items, cancellation_by_item, shift_payments, shift_movements e PK de shift_reconciliation. Sem índices por combinação de filtros ou INCLUDE amplo. Comparar seletividade por dia e ano, custo de escrita, tamanho e impacto em locks. Em períodos amplos uma varredura sequencial pode ser adequada.

## Experiência em /gestao/relatorios

- “Relatórios” em Shell e Shortcuts apenas para G. Página com título, nome da loja, botão “Atualizar”, hora da consulta no fuso da loja, fuso e início do dia. Sem SSE, ticket, polling ou atualização automática em segundo plano. Abrir em Dia sem date. “Hoje” omite date no resumo para resolver novamente no servidor. Atualizar recalcula Hoje nesse modo e mantém a âncora em consulta explícita.
- Controles “Dia”, “Semana”, “Mês”, “Ano”, “Anterior”, “Hoje”, “Próxima” e Input de data rotulado. Mudar granularidade mantém âncora. Avançar ou recuar a partir do início do período por uma unidade civil, desabilitando saídas do domínio. Mostrar datas inclusivas e referência local, por exemplo “Dia operacional 29/12/2026 · 05:00 de 29/12 até 04:59 de 30/12” com precisão de minuto. Informar “Horários pelo corte atual. Datas operacionais preservadas.” Incluir anos na virada.
- Buscar resumo e depois somente seção ativa com a âncora resolvida explícita. Uma leitura em voo por visão. Descartar respostas antigas por geração, seção, filtros e página. Zerar páginas ao mudar período e ao atualizar, reiniciar a lista ao mudar filtros. Cada GET tem snapshot próprio. Mostrar horário do resumo e da lista, sem prometer atomicidade entre requisições. Se intervalo, fuso ou corte divergirem, suspender combinação e pedir atualização. Não confundir falha com zero. Em erro local oferecer “Tentar novamente”, marcar dados anteriores como desatualizados só no mesmo contexto e bloquear impressão obsoleta. Limpar dados ao perder acesso.
- Cards separados “Vendas fechadas” e “Recebimentos confirmados”, com base de cada data, comandas por tipo, subtotal, serviço, total, ticket e parcelas. Distribuição por Dinheiro, Pix, Crédito e Débito com contagem, aplicado e participação sobre aplicado total. Se zero, barras vazias e 0%. Barras decorativas com equivalentes textuais. Suprimentos e sangrias em bloco próprio. Explicar que vendas podem ter parcelas de outros dias. Manter aviso de cobertura visível também nas listas.
- Seções navegáveis por teclado “Produtos mais vendidos”, “Turnos”, “Comandas” e “Cancelamentos”. Paginação com posição, total e botões nomeados. Expor critério do ranking e categoria atual. Sinalizar “Turno inteiro por abertura”, valores parciais, responsável e diferenças por meio com texto e sinal. Filtros de situação e atendimento nas comandas. Resumo de cancelamentos junto às decisões, link “Ver comandas canceladas” aplica CANCELLED e limpa tipo. Indicar exceções entregues e autores por nome. EmptyState específico para ausência de resultados.
- Abrir Modal somente leitura sob demanda via GET `/api/orders/{orderId}` com número, identificação, itens originais e válidos, composições, transferências com rótulos históricos, cancelamentos, serviço, parcelas, troco e saldo. Sem ações operacionais. “Imprimir pré-conta” não fiscal, com situação inclusive cancelada, sem motivos internos. Para turno CLOSED, “Ver conferência” via GET `/api/cash-register/shifts/{shiftId}`, conferir estado e quatro linhas antes de imprimir. Usar Print do CD-007, verificação da comanda antes de imprimir, cópia isolada, A4 ou bobina 80 mm, window.print() por gesto explícito e restauração do foco. Nunca imprimir o dashboard junto.
- Reusar tokens, Plus Jakarta Sans, algarismos tabulares, reais pt-BR, Button, Badge, Card, Modal, Input, Select e EmptyState. Contraste textual ≥ 4,5:1, estado com texto, alvos ≥ 44 × 44 px, inputs de 16 px, foco visível, Escape e retorno ao acionador. Status conciso acessível, erros associados aos campos. Tabelas semânticas com cabeçalhos e células multilinha, cartões até 800 px. Em 820 px agrupar colunas relacionadas. Sem rolagem horizontal em 360, 820 ou 1280 px mesmo com nomes e valores extensos. Nenhum UUID visível.

## Critérios de aceite da implementação futura

| ID | Prova e resultado exigido |
| --- | --- |
| 01 | PostgreSQL 17 Testcontainers, Flyway vazio e V7 populada, reinício e Hibernate validate. Verificar checksums V1–V7, triggers ativos, constraints não validadas, dados, auditoria e replays intactos. SQL direto recusa data em ativo, terminal novo sem data, data infinita, alteração de terminal antigo ou novo e mudança de serviço congelado |
| 02 | Migrar fechamento pré-V6, fechamento com parcela V6, decisão V7 e comanda ativa com aprovação antiga. Conferir flags isoladas por loja, exclusão de cada eixo sem dia e inclusão da parcela datada. Encerrar a ativa na V8 e comprovar abatimento antigo. Decidir pendência V7 e inserir exceção direta com dia |
| 03 | Unitários de relógio com fusos diferentes, hora repetida e lacuna, 02:00, 04:59:59.999999 e 05:00 no corte 05:00, corte 00:00, fevereiro bissexto e semana de 28/12/2026 a 03/01/2027. Alterar corte e fuso sem mover fatos. Forçar confirmação antes e fechamento após corte no mesmo pagamento |
| 04 | Em 31/12 abrir turno com R$ 20. Comanda TABLE de 3 × R$ 6, aprovar 1, serviço de 10% sobre R$ 12. Às 02:00 de 01/01 aplicar Pix R$ 5 e suprir R$ 3. Às 05:00 receber R$ 10 em dinheiro, aplicar R$ 8,20, devolver R$ 1,80 e sangrar R$ 2. Dia 31 tem venda zero, Pix 5 e suprimento 3. Dia 1 tem venda 13,20, serviço 1,20, ticket 13,20, ranking 2 unidades e 12, dinheiro 8,20 e sangria 2. Turno só no dia 31 com esperado em dinheiro 29,20 e Pix 5. Contado 29 e Pix 6 produz falta 0,20 e sobra 1 |
| 05 | Combinar TABLE, COUNTER pago com preparo pendente, OPEN, CLOSING parcial, CANCELLED vazia e zerada, pizza com vários filhos, homônimos, renomeação e categoria inativa. Duas aprovações no mesmo item, rejeição, pendência e exceção entregue. Provar contagens distintas, cancelamento fora da janela, receita total igual ao subtotal e ausência de multiplicação com parcelas e movimentos iguais. Ticket de 10,01 para duas comandas = 5,01. Vazio = "0.00". Testar valores acima de centavos seguros em JS |
| 06 | Duas conexões independentes com barreiras e espera observável nas duas ordens, terceira verifica commit. Disputar edição de corte/fuso com quitação, encerramento vazio, decisão e exceção. Cruzar pagamento com decisão, preparo, transferência e fechamento de turno. Sem inversão ou deadlock. Testar rollback, timeout, replay após mudança de corte e snapshot estável durante commit entre contagem e página |
| 07 | Spring, BFF e navegação direta para os seis perfis, sessão expirada/revogada, troca obrigatória, loja inativa, HTTP inicial 403 antes de streaming, sem vazamento A↔B em totais, flags, nomes, detalhes ou contagens. Conferir no-store, recusa de métodos, ausência de escrita e resposta incompatível 503. Testar 2026-02-30, 2025-02-29, extras, duplicatas codificadas, limites, enums, filtros cruzados, empates e página vazia |
| 08 | Medir SQL com páginas de 1 e 100 e conjunto vazio. Capturar EXPLAIN (ANALYZE, BUFFERS) em base sintética após ANALYZE, duas lojas assimétricas, ≥ 18 meses e 100 mil comandas fechadas, vários lotes, parcelas múltiplas, aprovações parciais, movimentos e turnos cruzando meia-noite e corte. Comparar dia, mês, ano, primeira página e OFFSET profundo, contagens e EXISTS com e sem legado. Registrar linhas estimadas/reais, loops, buffers, sorts em disco, tempos, tamanho dos índices e espera dos escritores. Investigar regressões, confirmar tetos e ausência de N+1 |
| 09 | Vitest e Playwright validam navegação, Hoje resolvido no servidor, atualização manual, troca rápida com respostas invertidas, falha e retomada, aviso de legado, foco, teclado, contraste, rótulos, ausência de SSE e overflow nas três larguras. Conferir pré-conta e conferência nas duas mídias, sem controles ou motivos. Executar testes e build do backend, lint, tipos, testes, build e jornadas do frontend |

## Limites e questões em aberto

V1 online em réplica única. Sem exportação CSV/Excel/PDF no servidor, envio por e-mail ou WhatsApp, gráficos pesados de terceiros, SSE nesta página, DRE, fluxo de fornecedores, CMV, estoque, comissões, estorno, desconto manual, cortesia, fiscal, TEF, drivers, outbox, worker, Kafka ou operação offline. Sem execução do ensaio de homologação, backup ou restauração do CD-010.

Permanecem para validação com dados reais o custo de ranking anual, paginação profunda e contenção na preferência. Sem SLA presumido. A necessidade de preservar categoria histórica para lançamentos futuros fica aberta, sem ampliar a V8 ou reconstruir o passado.


## Fonte integral — AGENTS.md

SHA-256 58e50a1705413f7c5d86dfaf00b035dfdffb81b3e6c7411fe4c85edc9bbfec6b · 3427 bytes

# Comanda Digital

Sistema web para atendimento em restaurantes. Cada unidade é um tenant. Para decisões vigentes, consulte [arquitetura](docs/ARCHITECTURE.md), [domínio](docs/DOMAIN_AND_RULES.md) e [roadmap](docs/SLICES.md).

## Revisão externa

- Em cada entrega para revisão de arquitetura, especificação, implementação ou análise técnica, gerar um Markdown consolidado em `docs/reviews/` e fornecer o link direto no chat. Usar nome descritivo com o slice ou tema e distinguir novas versões.
- Abrir o arquivo com um prompt em pt-BR pronto para a outra IA. Indicar objetivo, escopo, decisões fechadas, questões em aberto e formato da resposta. Solicitar achados por gravidade, evidências, impacto, recomendações e parecer.
- Separar o prompt do material com uma linha horizontal. Preservar o texto original dos documentos incluídos e verificar a integridade. Não incluir outros pacotes de revisão na consolidação. Os arquivos em `docs/reviews/` representam o material da data da entrega.

## Limites de trabalho

- Implementação autorizada apenas para a [especificação CD-008](docs/slices/CD-008.md). Não criar ADRs ou specs futuras nesta etapa.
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


## Fonte integral — docs/DESIGN_SYSTEM.md

SHA-256 a193a467aee1fff640c7be14b3a307909c350c4f31d634cd8804c2cc18ce3cc5 · 7283 bytes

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
- Caixa com painéis roláveis independentes a partir de 768 px. Exigir escolha do serviço na primeira parcela, meio por rádio e confirmação do recebido, aplicado, troco e saldo. Mostrar exceção apenas ao gestor autorizado quando aplicável. No salão, reutilizar o recebimento em sheet. Isolar a cópia de impressão em página nomeada A4 ou térmica, sem controles.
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

## Cancelamentos e transferência

No [CD-008](slices/CD-008.md), sinalizar a pausa com texto em alto contraste e quantidade solicitada. Na cozinha e em Prontos, impedir o avanço da linha inteira até a leitura atualizada. No consumo, distinguir quantidade e valor originais dos válidos, inclusive após cancelamento total. Mostrar autoria por nome. A pré-conta omite motivos internos. O painel de gestão mantém Pendentes e Histórico em cartões e mostra a conexão no cabeçalho.

## Dados e verificação

No [CD-005](slices/CD-005.md), as projeções operacionais reconciliam via REST ao abrir o SSE e ao receber sinais relevantes. Consultar a cada cinco segundos em aba visível apenas em contingência. Na cozinha, oferecer som opcional por gesto explícito e marcar chegadas ao vivo com borda e texto Novo por dez segundos. Usar uma leitura em voo por visão, descartar respostas antigas e preservar foco e edição. O horário agregado usa a leitura válida mais antiga entre as visões operacionais carregadas. Erros locais oferecem nova tentativa. Reservar foco automático para erros de comando e pendências. Nunca anunciar toda a lista a cada ciclo.

O catálogo carrega produtos e categorias em páginas de 100 ao abrir e atualizar. Agrupar por categoria em memória custa O(P + C) para P produtos e C categorias. A busca local evita uma requisição por tecla. A sacola revalida até 50 linhas com uma consulta por tipo de produto presente. O caixa carrega todas as páginas de ativos para buscar localmente. Esse custo cresce com o volume ativo a cada ciclo e a paginação pode mudar entre leituras. Medir o volume antes de ampliar o uso.

Conferir em 360, 820 e 1280 px com textos extensos, teclado, Escape e retorno de foco. Exercitar rede interrompida, reconfirmação de preço, mudança de revisão e retomada após recarga. Preservar o bloqueio de confirmação desatualizada. Executar lint, tipos, Vitest, build e a jornada Playwright do repositório.


## Fonte integral — docs/ARCHITECTURE.md

SHA-256 12f499e3882c2352063ea27a51583e6fae0d0d4a2fa2436470457a4b30081d1d · 12568 bytes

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

### Caixa e liquidação no CD-007

A [V6](../comanda-digital-backend/src/main/resources/db/migration/V6__cash_register_and_settlement.sql) exige turno e data nas novas parcelas. Antes de alterar a estrutura, verifica a quitação integral das comandas fechadas anteriores. A conferência é imutável e um trigger diferido verifica a quantidade de meios no commit.

Depois da unidade, ator e reserva, billing estabiliza o turno com SHARE para receber ou UPDATE para movimentar e encerrar. Ordering adquire mesa e raiz nessa ordem. A preferência é estabilizada após a raiz e antes dos itens, travados apenas na quitação de mesa. O replay do garçom segue direto da reserva à preferência e termina ali. O fechamento agrega em novas instruções após a espera e dispensa a raiz das comandas. A abertura disputa a unicidade parcial por loja. A ordem evita a inversão com o envio de pizzas. Uma quitação aguardando preparo pode atrasar o encerramento do turno.

Até o CD-007 o detalhe combina quatro consultas em REPEATABLE READ. O saldo deriva das linhas e parcelas, sem contador compartilhado no turno. Essa escolha permite pagamentos de comandas distintas em paralelo, com custo acumulado quadrático no número de parcelas se a mesma comanda receber muitas vezes. A conferência percorre os lançamentos de um turno. Medir contenção antes de introduzir totais materializados. Sinais financeiros pós-commit invalidam as leituras autorizadas sem transportar valores. Consultar [CD-007](slices/CD-007.md).

### Transferência e cancelamento no [CD-008](slices/CD-008.md)

A transferência adquire o par de mesas informado na ordem do PostgreSQL e depois a raiz. Se o vínculo mudou, a operação termina em conflito. Abrir a origem novamente só é possível após commit. Solicitar e decidir travam a raiz, o item e, na decisão, a solicitação. Avanço e entrega travam apenas o item. Reler em nova instrução após a espera impede usar o snapshot anterior ao lock.

A V7 guarda movimentos com rótulos históricos e uma única pendência por item. A autorização e a soma válida dependem dos serviços transacionais. As projeções agregam decisões por item com LATERAL e unem autores pelo par de unidade e ID. O detalhe usa seis consultas em REPEATABLE READ. A fila filtra zerados antes da paginação, por isso a contagem ainda percorre candidatos históricos. O painel pagina antes de buscar a composição dos itens distintos.

Somente /gestao/cancelamentos assina SSE na gestão. Um aviso invalida imediatamente a confirmação e a ação operacional afetadas. A reconciliação por REST mantém o limite de 150 ms para agrupar avisos e a contingência visível de cinco segundos. O aviso da cozinha sobre mudança de identificação não inclui o ID da mesa.

## Execução e deploy

Localmente, `iniciar.ps1` prepara API e PostgreSQL via Docker Compose e inicia Next.js pelo npm. Em produção, frontend e BFF na Vercel, API em contêiner no Railway e PostgreSQL em rede privada. Apenas o stream longo vai diretamente do navegador à API. Validar CORS, expiração, buffering e reconexão no ambiente real antes do piloto. Segredos por ambiente. CI executa testes e builds antes de qualquer publicação.


## Fonte integral — docs/DOMAIN_AND_RULES.md

SHA-256 8d94d4b33b5308e8a1078d9747f27522e4e24c1a9922e47313b21f3ef47cb1b0 · 12401 bytes

# Domínio e regras do v1

## Limite operacional até o CD-008

No [CD-008](slices/CD-008.md), a troca de mesa conserva a comanda e a sacola. Cancelamentos em mesa ou balcão exigem comanda aberta ou fechando, sem recebimentos. Toda pendência suspende inclusive a primeira parcela e o recebimento com exceção de preparo.

O [CD-007](slices/CD-007.md) substitui a quitação da demonstração. Toda parcela nova exige turno aberto. O primeiro recebimento congela a escolha e o percentual do serviço. O garçom autorizado pelo proprietário pode receber no salão, sem operar o turno ou justificar exceção de preparo. O histórico anterior permanece sem turno e fora da conferência.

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

- Serializar pela comanda e depois pelo item. Solicitar apenas quantidade ainda válida. Exibir CANCELAMENTO SOLICITADO imediatamente no KDS, identificar a quantidade afetada e pausar seu avanço. Rejeição preserva o estágio de produção. Enquanto pendente, manter cobrança e bloquear liquidação.
- Aprovação reduz apenas a quantidade válida. Cancelar 1 de 3 refrigerantes a R$ 6 mantém o lançamento original de R$ 18 e deixa 2 unidades e R$ 12 de consumo. Não retirar da fila as unidades restantes. Quantidade válida zero encerra a produção afetada.
- Permitir solicitação em READY. Em DELIVERED, somente exceção motivada e auditada por OWNER/MANAGER. A exceção nasce aprovada. Bloquear solicitação, decisão e exceção após qualquer pagamento confirmado, inclusive parcial. O v1 não oferece estorno.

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


## Fonte integral — docs/SLICES.md

SHA-256 6c66e09a3706564d0019310a353c68b94f1ba0e4100c19c7d8384112e8b67dc8 · 2338 bytes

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
| [CD-007](slices/CD-007.md) | Caixa com turno, fundo, sangria, suprimento, conferência imutável, taxa, divisão, pagamentos mistos, troco, permissão do garçom e impressão 80 mm/A4 |
| [CD-008](slices/CD-008.md) | Transferir mesa, cancelar quantidades, pausar preparo, aprovar ou rejeitar, auditar exceções e validar bloqueios financeiros |
| CD-009 | Conferir vendas, recebimentos, turnos, produtos e histórico por período operacional, inclusive após meia-noite |
| CD-010 | Homologar turno realista com concorrência, isolamento, queda de rede, recuperação, backup/restauração e testes em dispositivos da loja |

## Limite da demonstração

O pagamento único sem turno do CD-004 permanece identificável no histórico. A V6 do CD-007 verifica a correspondência com o subtotal e exige turno e data operacional nos pagamentos novos. As conferências excluem os pagamentos anteriores à V6.

A emissão de alertas após commit começa em CD-005. A autoria e a auditoria de cada ação entram junto com o respectivo fluxo.


## Fonte integral — docs/slices/CD-003.md

SHA-256 85f3bb8a9260980096f0be3daa7317b06bac21021ca6f44b517910fc457e0c7d · 29109 bytes

# CD-003 — Configuração da loja, equipe, mesas e cardápio simples

**Estado — aprovada com ressalvas incorporadas. Implementação disponível para revisão.**

**Resultado verificável** — o proprietário entra em uma unidade criada no CD-002, ajusta suas preferências, cadastra uma gerente e confere que ela consegue preparar equipe, mesas e cardápio sem ampliar os próprios privilégios. Outra unidade pode usar a mesma identificação de mesa e os mesmos nomes de produtos sem compartilhar dados.

Referências em [AGENTS.md](../../AGENTS.md), [arquitetura](../ARCHITECTURE.md), [domínio](../DOMAIN_AND_RULES.md), [roadmap](../SLICES.md) e [CD-002](CD-002.md).

## Entregas e responsabilidades

1. Painel protegido e quatro páginas de gestão, com navegação por perfil, BFF Next.js e autorização no Spring. Preservar login, troca de senha, saída e administração global.
2. `tenant` coordena configurações e política de equipe. `identity` mantém contas, credenciais e revogação, inclusive as escritas em lote do CD-002. Expor operações internas escopadas, sem entregar repositórios de contas a outros módulos.
3. `ordering` mantém apenas mesas físicas. `catalog` mantém categorias e produtos simples com preço da variação. `audit` grava o evento na transação do comando.
4. Na implementação, prever V3, testes, evidências de custo e atualização dos documentos afetados. Mover `Errors`, `StrictJson` e `Health` de `identity` para `shared` em mudança mecânica isolada, antes de replicar dependências entre módulos. Manter ali somente envelope e tratamento técnico de falhas, configuração JSON e liveness. Políticas, exceções específicas, JWT e filtros continuam nos módulos. Verificar descoberta de beans, advice, testes e contrato de `GET /health`. Validar no primeiro commit isolado.

## Sessão, páginas e permissões

Aplicar a decisão no login, SSR, recarga, links de retorno e cancelamento da troca opcional. Sem cookie ou com 401, ir a `/login`. Em indisponibilidade, permitir nova tentativa sem revelar dados ou apagar a sessão. Com `mustChangePassword`, priorizar `/alterar-senha` para qualquer papel. Só permitir identidade própria, troca e saída. Troca concluída exige novo login.

| Papel liberado | Destino e acesso direto |
| --- | --- |
| ADMIN | `/admin`, inclusive ao abrir `/inicio`. Mantém as páginas administrativas. Qualquer página de gestão devolve HTTP 403 |
| OWNER, MANAGER | `/gestao` após login ou tentativa de abrir `/inicio` ou páginas administrativas. Podem abrir diretamente as quatro subpáginas |
| WAITER, CASHIER, KITCHEN | `/inicio`, inclusive ao tentar páginas administrativas. Qualquer página de gestão devolve HTTP 403 |

Em `/gestao` e subpáginas, usar `src/proxy.ts` do Next.js 16 com `/auth/me`, HTML mínimo sem dados privados, `Cache-Control: private, no-store` e estado recuperável em timeout/503. Decidir antes de enviar HTML privado ou iniciar streaming. Para papel negado, responder 403 com “Acesso negado” e link ao destino permitido. Testar o status da resposta HTTP inicial. Ocultar links ou redirecionar sozinho não satisfaz o bloqueio. Revalidar ao navegar entre páginas, inclusive pelo histórico.

| Operação na própria unidade | OWNER | MANAGER |
| --- | --- | --- |
| Ver painel e configurações | Sim | Sim |
| Alterar qualquer uma das quatro configurações | Sim | 403 |
| Listar e consultar equipe, inclusive inativos | Todos da loja | Somente WAITER, CASHIER e KITCHEN |
| Criar, editar, ativar, desativar ou trocar papel entre os três operacionais | Sim | Sim |
| Criar, editar, ativar ou desativar MANAGER, promover operacional a MANAGER ou rebaixar MANAGER a operacional | Sim | 403 |
| Criar OWNER, promover a OWNER ou modificar qualquer OWNER, inclusive o próprio | 403 | 403 |
| Gerir mesas, categorias e produtos simples, inclusive situação e preço | Sim | Sim |

Política fechada sobre papel **atual e pretendido**, mesmo em contas inativas. MANAGER consultando diretamente um OWNER ou MANAGER local recebe 403. Ninguém edita a própria conta por esta API. A troca de senha pessoal continua em `/auth`. Sem transição de ou para OWNER, duas operações concorrentes tampouco podem remover o último ativo. Preservar múltiplos proprietários legados e não criar um para corrigir dados históricos. Nenhuma atribuição de ADMIN. GET /store/team/{self} retorna 200 para OWNER e 403 para MANAGER. Após autorização da rota e validação, aplicar 404 → 403 contextual → STALE_VERSION → INVALID_TRANSITION/CATEGORY_INACTIVE.

Na API, ADMIN e os três operacionais recebem 403 em todos os pares de gestão, inclusive leituras. OWNER e MANAGER seguem sem acesso administrativo. Primeiro verificar sessão, troca pendente e permissão da rota. Em rota permitida, localizar alvo e referências sempre por unidade autenticada e ID. Com entrada válida, ID de B em A equivale a ausente (404), inclusive conta privilegiada, categoria referenciada e filtro por categoria. Aplicar a política contextual local antes de revelar revisão ou estado. Não consultar globalmente para distinguir ausência de outra loja.

## Persistência para V3

Aplicar `V3__store_management.sql` incremental no PostgreSQL 17. Não editar V1/V2. Hibernate em `validate`. Nenhum cadastro fictício, alteração de sessão ou evento retroativo. Testar instalação vazia, atualização da V2 com dados e reinício.

| Registro | Estrutura e invariantes |
| --- | --- |
| `tenant`, `tenant_settings` | Reutilizar V2. `display_name` e `timezone` somente leitura na loja. Nome, nome de exibição, slug, fuso e situação continuam na administração global. Atualizar só os quatro campos de preferências e `tenant_settings.version`, sem tocar em `tenant.version` |
| `user_account` | Adicionar `version bigint NOT NULL DEFAULT 0` com CHECK não negativo, inclusive nas existentes. Preservar e-mail único global normalizado, flags, hash, papel, vínculo, UNIQUE local e `auth_version`. ADMIN continua a única exceção ao vínculo obrigatório |
| `dining_table` | `label varchar(50)`, `capacity integer` com CHECK positivo. Índice único funcional `uq_table_label` em `(tenant_id, lower(label))`, inclusive inativas |
| `category` | `name varchar(150)`. Índice único funcional `uq_category_name` em `(tenant_id, lower(name))` |
| `product` | `category_id uuid`, `name varchar(150)`, `type varchar(16)` limitado a SIMPLE e `destination varchar(16)` limitado a KITCHEN ou BAR. FK `(tenant_id, category_id)` para `category(tenant_id, id)`. Índice único funcional `uq_product_name` em `(tenant_id, category_id, lower(name))` |
| `product_variant` | `product_id uuid`, `price numeric(14,2)` com CHECK de 0.01 a 999999999999.99. FK `(tenant_id, product_id)` para `product(tenant_id, id)`. UNIQUE `(tenant_id, product_id)`. A única linha é a padrão, com version bigint não negativa inicialmente zero incrementada na mudança de preço, sem seletor, situação ou precondição independente |

Nas quatro tabelas novas, todas as colunas são obrigatórias. Usar `id uuid` PK gerado no servidor, `tenant_id uuid NOT NULL` FK para `tenant.id`, UNIQUE `(tenant_id, id)` e instantes `created_at`, `updated_at` em timestamptz. Nas três raízes, `active boolean` inicialmente true e `version bigint` inicialmente zero com CHECK não negativo. Sem exclusão em cascata. A FK simples de autor de `audit_event` continua compatível com ADMIN global.

**Exatamente uma variação.** Inserir produto e variação atomicamente e testar rollback. A FK direta impede órfãos e a UNIQUE impede segunda variação. Sem FK inversa circular para facilitar CD-006. SQL direto pode deixar produto sem preço.

Textos de cadastro sem controles, vazios ou espaços externos, com limites em pontos de código e CHECK de preenchimento no banco. Para identificação e nomes do catálogo usar lower, ignorando caixa e preservando acentos, sem reaproveitar chaves reservadas por inativos. “01” e “1” são mesas distintas. E-mail segue normalização própria.

**Ciclo de vida.** O D do CRUD é a desativação reversível. Sem DELETE físico. Categoria inativa mantém vínculos e preços. Disponibilidade efetiva de produto é `product.active && category.active`. Desativar categoria não altera filhos nem suas versões. Reativá-la só torna disponíveis produtos individualmente ativos. Exigir categoria ativa ao criar, mover para outra categoria ou reativar produto. Permitir corrigir dados e desativar mantendo o vínculo atual mesmo com categoria inativa. Não modelar ocupação da mesa.

## Contratos Spring e BFF

No navegador prefixar cada caminho Spring com `/api`. JSON com nomes em inglês. Sem `tenantId` de entrada, inclusive na URL. As tabelas abaixo definem listas fechadas de campos obrigatórios. Usar UUID canônico 8-4-4-4-12, booleanos JSON e revisão inteira não negativa representável com segurança em JavaScript. Instantes ISO 8601 em UTC.

### Configurações

| Método e caminho | Entrada | Sucesso |
| --- | --- | --- |
| GET `/store/settings` | Sem parâmetros | 200 com `displayName`, `timezone`, os quatro campos abaixo e `version` das configurações |
| PUT `/store/settings` | Quatro campos completos e `version` | 200 com a mesma projeção atualizada |

| Campo | Contrato | Padrão V2 |
| --- | --- | --- |
| `serviceFeePercentage` | Decimal de 0.00 a 100.00 | `"10.00"` |
| `pizzaPricingRule` | HIGHEST_PRICE ou AVERAGE_PRICE | HIGHEST_PRICE |
| `allowWaiterCloseOrder` | Booleano | false |
| `businessDayStart` | Hora local exata HH:mm, 00:00 a 23:59 | `"05:00"` |

Para percentual e preço usar **strings decimais canônicas** com parte inteira sem zeros redundantes, ponto e exatamente dois dígitos fracionários. Exemplo de preço válido `"12.50"`. Rejeitar número JSON, vírgula, expoente, sinal, espaços, escala extra ou valor fora da faixa antes de persistir. Usar BigDecimal, sem arredondamento implícito nem conversão intermediária por ponto flutuante. A UI usa função pura de strings pt-BR, aceita 12, 12,5, 12,50 e 1.234,50 e rejeita mais de duas casas sem parseFloat, toFixed ou arredondamento. Hora sempre HH:mm sem segundos. Preservar valores existentes em vez de reaplicar padrões na leitura. Essas preferências não acionam cálculos, recebimentos nem reclassificação de histórico.

### Coleções

Cada linha define uma base `R`. A leitura de um item devolve exatamente os campos comuns `id`, `active`, `version` mais a projeção indicada. Para mesas, categorias e produtos incluir também `createdAt` e `updatedAt` da raiz.

| R | Campos do POST | Campos do PUT além de version | Projeção adicional |
| --- | --- | --- | --- |
| `/store/team` | `name`, `email`, `role`, `temporaryPassword` | `name`, `email`, `role` | `name`, `email`, `role` |
| `/store/tables` | `label`, `capacity` | `label`, `capacity` | `label`, `capacity` |
| `/store/categories` | `name` | `name` | `name` |
| `/store/products` | `categoryId`, `name`, `destination`, `price` | `categoryId`, `name`, `destination`, `price` | `categoryId`, `categoryName`, `categoryActive`, `name`, `type`, `destination`, `price`, `available` |

| Método e caminho relativo | Semântica |
| --- | --- |
| GET R | 200 com `items`, `page`, `size`, `totalElements` após escopo, permissões e filtros. Mesma projeção do detalhe em cada item |
| GET R/{id} | 200 com o item, inclusive inativo |
| POST R | 201 com o item ativo criado na revisão zero |
| PUT R/{id} | Substituição dos campos editáveis completos com `version` lida. 200 com o item |
| PATCH R/{id}/status | Somente `active` de destino e `version` lida. 200 com o item |

Somente GET de coleção admite query. `page` de 0 a 21474836 (padrão 0), `size` de 1 a 100 (padrão 20), inteiros decimais sem sinal. `active` opcional literal true ou false filtra a situação própria. Produtos admitem ainda `categoryId` opcional. Sem filtros incluir ativos e inativos. Ordenar mesas por `label ASC, id ASC` e demais listas por `name ASC, id ASC`, página além do fim vazia. A paginação não congela resultados entre requisições. Capacidade de 1 a 2147483647. Tipo SIMPLE definido pelo servidor. Preço vem sempre da variação, inclusive na listagem.

Equipe segue o CD-002 para nome (1–150), e-mail normalizado por `Passwords.normalize` (até 254, validação do login) e `Passwords.valid` (mínimo 8 pontos de código, UTF-8 válido, até 72 bytes, não só espaços, sem aparar). Gerar BCrypt antes dos locks de escrita. Criar conta ativa com `must_change_password=true` e `auth_version=0`. Sem redefinição de senha na edição. Nunca retornar senha, hash, versão de autenticação ou token nesses contratos.

### Fronteira e falhas

- Spring Security permite apenas os pares publicados, nega por padrão e verifica o papel da rota antes de resolver o corpo. A identidade válida exige assinatura, expiração, conta, papel, vínculo, unidade ativa e versão de autenticação atuais. Autor, unidade e correlação nunca vêm do corpo.
- BFF reconstrói método, caminho, query e valida DTO por operação. Sem proxy genérico. Rota desconhecida, UUID de caminho inválido, separador codificado ou sufixo indevido recebem 404 local. Método não permitido recebe 405. Toda escrita exige origem exata `APP_ORIGIN` (403 INVALID_ORIGIN se ausente ou divergente). Sem seguir redirects. Usar só `cd_session` HttpOnly, SameSite=Lax, Path=/ e Secure em produção para montar Bearer no servidor. Ignorar headers de autorização, papel e escopo do navegador.
- BFF e Spring validam independentemente. Exigir objeto JSON único nos comandos, sem chaves desconhecidas ou duplicadas, tokens finais, nulos, ausências, enums ordinais, booleanos textuais ou coerções numéricas. Rejeitar inclusive `tenantId`, `authVersion`, `mustChangePassword`, `type` e `active` fora do PATCH. O BFF valida tamanho, mídia, origem, rota, método, campos e tipos com JSON.parse e encaminha o texto original. Spring arbitra duplicatas com STRICT_DUPLICATE_DETECTION em StrictJson e tokens como 1.0 sem perda lexical. Usar records validados com tipos anuláveis na entrada Spring. Recusar query inesperada ou repetida. Entrada inválida no BFF não chega ao Spring. Testar RBAC via BFF com contratos válidos.
- Atualizar messages e fields para todos os códigos e campos públicos da tabela. Projetar respostas por operação, inclusive erros com `code`, `message` em pt-BR e `fields` opcional limitado aos campos públicos. Nunca ecoar valores ou detalhes internos. `Cache-Control: private, no-store` inclusive em falhas. Limpar cookie em 401 de sessão, preservar em 403, 404, 409 e falhas transitórias.

| HTTP | Código e condição |
| --- | --- |
| 400 / 415 | VALIDATION_ERROR para contrato inválido, UNSUPPORTED_MEDIA_TYPE para mídia de escrita diferente de JSON |
| 401 / 403 | INVALID_SESSION para sessão ausente, expirada ou revogada. FORBIDDEN para permissão negada, PASSWORD_CHANGE_REQUIRED para troca pendente e INVALID_ORIGIN no BFF |
| 404 | NOT_FOUND para recurso inexistente ou fora do escopo, sem distinguir os casos |
| 409 | STALE_VERSION para revisão vencida, INVALID_TRANSITION para situação já aplicada com revisão atual, CATEGORY_INACTIVE para vínculo ou ativação incompatível |
| 409 | ACCOUNT_CONFLICT para `uq_account_email`, sem confirmar existência, unidade ou titular. TABLE_CONFLICT, CATEGORY_CONFLICT e PRODUCT_CONFLICT para as respectivas unicidades locais |
| 500 / 503 | INTERNAL_ERROR para falha interna, UNAVAILABLE para indisponibilidade ou resposta de upstream incompatível |

## Transações, concorrência e revogação

Uma transação local curta por comando. A revisão enviada é a precondição otimista. Usar locks de linha para estabilizar permissões e dependências durante a gravação. Sem chamadas externas, hashing ou interação humana sob lock.

1. Obter lock compartilhado da unidade ativa antes das contas, compatível com outros gestores e conflitante com a desativação do CD-002. Reler sob lock a conta do ator e confrontar papel, vínculo, pendência e `auth_version` com a autenticação original. Se revogada enquanto aguardava, retornar 401. Não aproveitar entidade em cache anterior ao lock.
2. Em equipe, adquirir contas de ator e alvo na ordem crescente de UUID, compartilhado para ator e exclusivo para alvo, sem promover lock. Bloquear uma só vez em caso de autoalvo e negar a edição. Filtrar pelo tenant já na consulta. Reavaliar papéis sob lock. Nos demais comandos manter o ator estável e bloquear a raiz alterada. Para produto existente seguir produto → categoria de destino sob lock compartilhado → variação. Para cadastro estabilizar a categoria antes da inserção. Comando de categoria nunca percorre produtos. Uma desativação posterior pode tornar o produto indisponível.
3. Comparar a revisão da raiz depois da espera e antes de decidir se houve mudança. Revisão antiga sempre resulta em 409 para alvo autorizado, mesmo com dados iguais. PUT idêntico normalizado com revisão atual devolve 200 sem escrita ou evento. PATCH redundante devolve 409. Cada mudança efetiva incrementa uma vez a revisão e atualiza `updated_at` onde existir. Preço e demais campos compartilham `product.version`. Manter o ID da variação e atualizar seu instante se o preço mudar. A versão de produto não cobre o nome ou situação da categoria, lidos por join.
4. Toda mudança efetiva de papel ou desativação de conta soma 1 a `auth_version` no banco. Fazer o mesmo para troca efetiva de e-mail de login. Se dois motivos ocorrerem no mesmo PUT, somar uma vez. Alterar só nome ou reativar não altera a versão de autenticação. Nunca restaurar sessões antigas nem limpar troca pendente. Troca de senha, saída e desativação global mantêm a aritmética e condições do CD-002 sem alterar `user_account.version`. Atualizar somente colunas do comando para não sobrescrever hash, flags ou incrementos concorrentes.
5. Confirmar escrita e auditoria juntas. Se a desativação global vencer, nenhum comando pendente daquela sessão pode criar conta ou alterar a loja. Se o cadastro vencer, a revogação em lote também alcança a conta nova. Conflitos conhecidos de unicidade são traduzidos pelo nome estruturado da constraint após rollback. Falha desconhecida não vira duplicidade.

Sem `Idempotency-Key` para este CRUD. Unicidade limita criações repetidas enquanto a chave estiver ocupada. Não garante replay após renomeação. Em timeout, tratar resultado como incerto, recarregar antes de nova tentativa e nunca reenviar automaticamente.

### Auditoria

Ampliar o serviço de `audit` que hoje grava alvo TENANT para distinguir unidade e alvo, preservando os eventos administrativos. Em `audit_event`, preencher unidade autenticada, ator real da mesma loja, papel no instante do comando, instante, ação, tipo e UUID alvo, correlação gerada pelo servidor e motivo nulo. Um evento por comando efetivo, inclusive edição conjunta de preço e nome. Manter bloqueios de UPDATE, DELETE e TRUNCATE.

| Alvo | Ações | Lista permitida de dados de negócio em `changes` |
| --- | --- | --- |
| TENANT_SETTINGS, ID da unidade | SETTINGS_UPDATED | Os quatro campos editáveis |
| USER_ACCOUNT, ID da conta | TEAM_MEMBER_CREATED, TEAM_MEMBER_UPDATED, TEAM_MEMBER_ACTIVATED, TEAM_MEMBER_DEACTIVATED | Papel, situação e indicadores de alteração de nome e e-mail, sem os valores pessoais |
| DINING_TABLE, ID da mesa | TABLE_CREATED, TABLE_UPDATED, TABLE_ACTIVATED, TABLE_DEACTIVATED | Identificação, capacidade e situação |
| CATEGORY, ID da categoria | CATEGORY_CREATED, CATEGORY_UPDATED, CATEGORY_ACTIVATED, CATEGORY_DEACTIVATED | Nome e situação |
| PRODUCT, ID do produto | PRODUCT_CREATED, PRODUCT_UPDATED, PRODUCT_ACTIVATED, PRODUCT_DEACTIVATED | Categoria, nome, tipo, destino, preço da variação e situação |

TEAM_MEMBER_CREATED contém apenas role, active e version. TEAM_MEMBER_UPDATED contém version e, se alterado, role (pares before/after), além de nameChanged e emailChanged somente quando verdadeiros. Na criação registrar estado inicial permitido e revisão zero. Em mudanças registrar antes e depois apenas do que mudou, mais revisões anterior e nova. Para nome e e-mail da equipe usar só os indicadores. GET, recusa, rollback e PUT sem mudança não geram evento. Nunca serializar entidade ou DTO completo. Excluir credenciais, tokens, tickets, hashes, cookies, corpos, parâmetros SQL e detalhes de colisão de logs, exceções públicas, auditoria e artefatos de teste.

### Custo e contenção

Usar projeções paginadas, uma consulta de dados e no máximo uma contagem por lista, além de autenticação e eventual validação única do filtro. Aplicar o mesmo escopo à contagem. Produtos juntam categoria e variação pelas chaves compostas, sem busca por linha. Reaproveitar índices únicos por unidade e ID. Avaliar `(tenant_id, category_id, id)` para produtos e `(tenant_id, active, id)` conforme seletividade. Índices extras encarecem cada escrita.

Com índice compatível, a página percorre aproximadamente O(log N + deslocamento + tamanho) para N registros locais, podendo ler mais sob filtros residuais. Contagem exata pode custar O(N). Uma edição toca quantidade constante de registros, sem atualização em massa de produtos. Medir espera e duração dos locks, inclusive bloqueio do ADMIN pela leitura compartilhada da unidade. Evitar lock exclusivo de loja para CRUD comum.

## Experiência em pt-BR

- **/gestao** — “Gestão da loja”, nome da unidade, pessoa e papel traduzido, links para as quatro áreas, “Alterar senha” e “Sair” com confirmação. Em cada área oferecer retorno ao painel. Sem UUID visível ou indicadores financeiros.
- **/gestao/configuracoes** — “Configurações da loja”, nome de exibição e fuso informativos. “Taxa de serviço (%)”, “Preço da pizza” com “Maior preço” e “Preço médio”, “Permitir que o garçom receba e feche a comanda” e “Início do dia operacional”. Explicar que os fluxos correspondentes chegam depois. MANAGER vê valores em texto e aviso de edição exclusiva do proprietário, sem botão de salvar.
- **/gestao/equipe** — “Equipe”, nome, e-mail, perfil e situação. Restringir opções e ações à matriz. Senha temporária mascarada somente no cadastro, autocomplete new-password, aviso de troca obrigatória e entrega fora da aplicação. Descartar ao encerrar, cancelar ou falhar. Confirmar mudança de perfil, e-mail e desativação informando efeito sobre sessões.
- **/gestao/mesas** — “Mesas”, identificação, capacidade e situação cadastral. Oferecer cadastrar, editar, ativar e desativar, sem “Livre” ou “Ocupada”.
- **/gestao/cardapio** — “Categorias” e “Produtos”. Sem categoria ativa, orientar a criar ou reativar uma. Seletor paginado alcança categorias além da primeira página. Mostrar preço em reais, destino “Cozinha” ou “Bar” e situação do produto, distinguindo “Indisponível por categoria inativa”. Explicar efeito ao confirmar desativação de categoria.
- Listas com paginação, filtro de situação, carregamento, vazio e erro recuperável. Desktop com tabelas. Em 360 px usar cartões, campos em coluna, quebra de textos longos, alvos de toque de pelo menos 44 × 44 px e nenhuma rolagem horizontal. Diálogos rotulados, confirmação com nome do alvo para mudanças de situação, foco contido e visível, Escape antes do envio e retorno ao acionador. Associar erros aos campos e focar o primeiro inválido.
- Impedir duplo envio, anunciar sucesso por toast acessível só após confirmação e atualizar a projeção afetada. Em STALE_VERSION mostrar “Outra pessoa alterou este cadastro. Recarregue os dados para continuar.” Oferecer recarga explícita sem sobrescrever a alteração concorrente.

## Critérios de aceite

Usar PostgreSQL 17 real via Testcontainers, Flyway, Hibernate e Spring Security ativos. Nas corridas, coordenar duas transações independentes com espera observável e conferir o resultado em uma terceira. Não depender de sleeps.

| ID | Cenário e resultado esperado |
| --- | --- |
| 01 | Migrar do zero e de V2 populada, reiniciar e validar schema. Preservar configurações, contas, sessões elegíveis e auditoria. Via SQL rejeitar tenant nulo, FKs cruzadas, chave local repetida, capacidade não positiva, enums inválidos, preço fora da faixa, segunda variação, órfã. Testar atomicidade da criação pela API |
| 02 | Parametrizar os 22 pares de API pelo Spring direto e BFF. Sem sessão 401, troca pendente 403 específico, ADMIN e três operacionais 403. OWNER e MANAGER recebem 404 simétrico A↔B nos IDs, referências e filtros válidos de rotas permitidas. Listas e totais não revelam B. Headers forjados não mudam o escopo |
| 03 | Ler padrões, salvar 0.00 e 100.00, ambas as regras, booleanos e 00:00/23:59 como OWNER. Rejeitar 100.01, 24:00, segundos, enum desconhecido e edição de displayName. MANAGER lê e recebe 403 no PUT. Preservar revisão cadastral de tenant e refletir renomeação administrativa na próxima leitura |
| 04 | OWNER cria MANAGER que troca senha e entra novamente. MANAGER cria os três operacionais e alterna seus papéis. Negar todas as mutações envolvendo MANAGER por MANAGER, inclusive promoção via PUT e reativação. Negar autoedição, atribuição de ADMIN e qualquer alteração de OWNER, inclusive com dois proprietários. Conferir listas, detalhes e contagens restritos |
| 05 | Testar limites Unicode de senha e disputa por e-mail equivalente entre lojas. Um 201 e um 409 genérico. Usar dois tokens por alvo. Após mudança de papel, e-mail ou desativação, ambos falham com 401 mesmo após reativação. Verificar incremento único, renovação pelo login e controle em B |
| 06 | Criar, listar, detalhar, editar, desativar e reativar mesa, categoria e produto. Mesma chave local em B funciona. Em A, duplicata inclusive inativa gera 409. Testar preço 0.01, máximo, zero e excesso de escala. Editar preço mantém ID da variação. Desativar categoria preserva versões e flags dos filhos. Validar criação, mudança de categoria e reativação bloqueadas, depois restaurar disponibilidade seletiva |
| 07 | Para cada raiz disputar dois comandos efetivos na mesma versão, inclusive preço contra situação. Um sucesso, um 409 STALE_VERSION e um evento. Verificar PUT idêntico, PATCH redundante e revisão vencida. Concorrer criação com desativação de categoria nas duas ordens, sem produto disponível sob categoria inativa |
| 08 | Intercalar revogação do gestor com comando em espera, promoção do alvo com edição por MANAGER e desativação global com cadastro. Confirmar revalidação sob lock e ambas as ordens. Concorrer alteração de papel com troca de senha e saída. Nenhum incremento perdido, hash restaurado ou privilégio indevido |
| 09 | Forçar falha de auditoria após revogação e após escrita de preço. Nenhum efeito parcial. Inspecionar eventos de todas as ações, diferenças, papel congelado e proteção de histórico. Usar sentinelas sem imprimi-las para verificar ausência de segredos em logs, respostas e auditoria |
| 10 | Testar contratos nas duas camadas com chaves extras, duplicadas, nulos, tipos trocados, versão fracionária ou negativa, enum numérico, escala incorreta, query repetida e JSON residual. No BFF provar rejeição local dos contratos observáveis e encaminhamento bruto dos casos lexicais, origem em cada mutação, métodos, caminhos codificados, projeções, cookie, no-store e falha de upstream |
| 11 | Vitest e Playwright em desktop e 360 px cobrem seis perfis, cinco páginas protegidas com status HTTP, login e troca prioritária, navegação direta e retorno, criação e edição, confirmações, teclado, foco, nomes longos, conflito e timeout sem reenvio. Atualizar expectativas do CD-002 para OWNER e MANAGER e manter regressão administrativa |
| 12 | Comparar páginas de 1 e 100 itens sem aumento de consultas. Registrar volumes, planos com EXPLAIN ANALYZE, tempos de página profunda, contagem e espera por locks. Demonstrar progresso de B com A bloqueada e de duas edições independentes em A. Executar unitários de políticas e validações, integrações, regressão CD-001/002, lint, tipos, builds e CI antes do aceite |

## Ponto em aberto

O canal de entrega de senha temporária continua aberto para implantação.

## Fora do slice

Sem gestão de proprietários, recuperação de senha pela equipe, exclusão física, comanda, lançamento, balcão, mesa em uso, KDS, eventos SSE, pizza, tamanhos, sabores, bordas, adicionais, pagamentos, turnos, impressão ou relatórios financeiros. CD-004 introduz atendimento e impedimento de desativar mesa em consumo. CD-006 trata composição. Permanecem os limites de réplica única online, sem outbox, worker, Kafka, operação totalmente offline, desconto manual, cortesia, integração fiscal, TEF ou drivers.


## Fonte integral — docs/slices/CD-006.md

SHA-256 5cbf4b1bf9f34823dda18d8251948698db07de191e56c8dcbd9072765ec27894 · 44687 bytes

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


## Fonte integral — docs/slices/CD-007.md

SHA-256 bd0e0ea03433d078122a8cb1fb54722683ada3cb5799e285042acde7ebb53c96 · 49831 bytes

# CD-007 — Caixa, turno, pagamentos e impressão

**v2 aprovada para implementação · 29/12/2026.** Valem [arquitetura](../ARCHITECTURE.md), [domínio](../DOMAIN_AND_RULES.md), [roadmap](../SLICES.md), [Design System](../DESIGN_SYSTEM.md) e [CD-003](CD-003.md) a [CD-006](CD-006.md). Substituem-se as restrições da demonstração de pagamento único, integral, sem turno, serviço ou troco e a proibição incondicional de recebimento pelo garçom.

**Jornada de referência.** Abrir com R$ 100,00. Na mesa 01, os cafés e pizzas do CD-006 somam R$ 156,00. Com serviço de 10%, o total é R$ 171,60. Enquanto a pizza está em preparo, o garçom autorizado recebe R$ 60,00 em Pix. A mesa fica “Fechando”. Após o preparo, o caixa recebe R$ 120,00 em dinheiro, aplica R$ 111,60 e devolve R$ 8,40. A mesa fica livre. Com suprimento de R$ 20,00 e sangria de R$ 50,00, espera-se R$ 181,60 em dinheiro. Contar R$ 180,00 registra falta de R$ 1,60. Pix contado de R$ 60,00 e os dois cartões zerados fecham sem diferença.

## Responsabilidades

| Fronteira | Responsabilidade |
| --- | --- |
| identity e tenant | Estabilizar unidade, ator, sessão e preferências. Somente OWNER altera configurações. Oferecer leituras restritas na transação chamadora |
| billing | Coordenar turno, movimentos, conferência, projeção financeira e recebimento manual. Isolar funções puras de taxa, saldo, troco, data operacional e conferência |
| ordering | Travar mesa, comanda e itens, projetar consumo congelado, persistir a decisão de serviço e transicionar a raiz sob coordenação de billing. Manter número, autoria e revisões |
| catalog e kitchen | Preservar composição histórica e fluxo de produção. Nenhuma reprecificação, entrega automática ou dependência de caixa para avançar preparo |
| audit e shared | Auditar na transação. Reutilizar reserva, erros, validação e distribuição de sinais. Política de negócio permanece no módulo responsável |
| Next.js e BFF | Proteger páginas e contratos, compartilhar formulário de recebimento, simular divisão por função pura, reconciliar projeções e imprimir pelo navegador |

Usar serviços dos módulos na mesma transação local. Substituir o acesso direto de `Payments.confirm` a `orders.db()` por operações de ordering para consumo e transição e acesso próprio de billing para pagamentos. Sem saldo materializado, fila duplicada ou dependência de reporting.

## Persistência e transição

Planejar `V6__cash_register_and_settlement.sql` transacional em PostgreSQL 17, com réplica parada e Hibernate em `validate`. Manter V1–V5 imutáveis. Nomear constraints novas. Medir espaço, bloqueios e tempo dos índices e validações em cópia populada. Conferir backup restaurável antes da troca. Falha de migração reverte a transação. Após novas parcelas, a aplicação antiga é incompatível com o banco. Não voltar apenas o binário.

Toda tabela nova tem `tenant_id uuid NOT NULL` FK para tenant. Raízes e movimentos têm `id uuid` PK de servidor e UNIQUE (tenant_id, id). Toda referência local usa FK (tenant_id, coluna) → (tenant_id, id), inclusive autores para user_account. Sem cascata, DELETE físico ou TRUNCATE. Campos obrigatórios salvo indicação explícita, instantes timestamptz, datas date, enums textuais fechados por CHECK. Na V6 usar BETWEEN com limites finitos explícitos para cada coluna monetária contra NaN e infinitos. Validar também difference_amount antes da persistência com 409 ORDER_LIMIT_EXCEEDED em excesso. Seja M = 999999999999999999.99, teto de numeric(20,2).

### Turno e conferência

- **cash_register_shift** guarda status OPEN ou CLOSED, opened_by, opened_at, opening_float numeric(20,2) entre zero e M, operational_date, closed_by e closed_at anuláveis e version bigint não negativa. Inserir OPEN com versão 0 e ambos os campos de fechamento nulos. CLOSED exige ambos presentes e closed_at ≥ opened_at. Índice único parcial `uq_open_shift` em (tenant_id) WHERE status = 'OPEN'. Trigger por linha permite apenas INSERT inicial e UPDATE de OPEN para CLOSED com preenchimento do par, versão +1 e demais campos intactos. Bloquear UPDATE de CLOSED, DELETE e TRUNCATE. A versão protege somente a transição de fechamento.
- **cash_register_movement** guarda shift_id, type DEPOSIT ou WITHDRAWAL, amount numeric(20,2) entre 0.01 e M, reason varchar(250) preenchido, created_by, occurred_at e operational_date. Preservar motivo e autor mesmo que a conta seja desativada.
- **shift_reconciliation** tem PK (tenant_id, shift_id, method), method em CASH, PIX, CREDIT_CARD, DEBIT_CARD. expected_amount e difference_amount assinados, counted_amount ≥ 0. Para contagens usar numeric(30,2) e para esperado e diferença numeric(31,2), com CHECK de diferença igual a contado menos esperado. Somar com precisão arbitrária, validar faixa antes de persistir. Esses campos acomodam somas superiores a M. Conferir também escala e limites antes da conversão SQL.
- Movimentos e conferências recebem trigger `BEFORE UPDATE OR DELETE OR TRUNCATE FOR EACH STATEMENT`, inclusive sem linhas atingidas. Para INSERT nessas tabelas e em payment, exigir turno local OPEN por guarda no banco que relê o pai no modo do comando (SHARE para pagamento, UPDATE nos demais), já adquirido pelo serviço. Nunca promover lock. Para conferência inserir as quatro linhas **antes** da transição. Uma verificação diferida ao commit para turnos alterados e conferências inseridas exige zero linhas em OPEN e quatro em CLOSED. PK e domínio garantem cobertura dos meios. Não travar novamente outros turnos nessa verificação. O serviço responde pelos cálculos e pela autorização.

### Comanda, pagamento e legado

1. Antes da mudança, verificar por tenant e comanda a correspondência entre CLOSED e um pagamento CONFIRMED integral da V4/V5 pelo subtotal de snapshots. Conferir ausência em OPEN, CLOSING e CANCELLED. Havendo inconsistência, interromper com diagnóstico restrito e investigar. Não inferir correções.
2. Em customer_order acrescentar `service_fee_applied boolean`, `service_fee_percentage_snapshot numeric(5,2)` e `service_fee_amount_snapshot numeric(20,2)`. CHECK com presença explícita dos três ou ausência dos três. Quando presentes exigir CLOSING ou CLOSED, percentual 0.00–100.00, valor 0.00–M e zero quando dispensada. Trigger com comparação nula segura impede alterar ou limpar o trio congelado e voltar a OPEN ou cancelar após recebimento. Proteger também as encerradas antigas contra preenchimento posterior. Na primeira parcela nova preencher o trio na mesma transação do pagamento, inclusive quando o serviço for dispensado ou zero. Antes dela, inclusive após solicitar conta, tudo nulo.
3. Em payment remover **somente** `uq_payment_single_order`, `ck_payment_v4_exact_amount` e `ck_payment_v4_zero_change`, retirando o tratamento obsoleto da unicidade em Commands. Preservar `freeze_payment`, valores numeric(20,2), received_amount de 0.01 a M, status CONFIRMED, métodos, autores e FKs anteriores. Acrescentar `shift_id uuid` com FK composta e `operational_date date`, ambos sem default. Aplicar separadamente `CHECK (shift_id IS NOT NULL) NOT VALID` e `CHECK (operational_date IS NOT NULL) NOT VALID`. Exigir ainda nulidade conjunta, applied_amount > 0, change_amount ≥ 0, applied_amount = received_amount − change_amount e (method = 'CASH' OR change_amount = 0). Restringir explicitamente ambos os valores a M.
4. **Exceção histórica identificável.** NOT VALID dispensa a varredura inicial desses dois CHECKs, mas exige cumprimento em cada nova linha. Não executar VALIDATE nesses CHECKs enquanto houver legado. Não atualizar pagamentos, inventar turno, data, percentual ou decisão do operador. Conservar o trio nulo nas CLOSED antigas. Reconhecer legado apenas pelo pagamento confirmado sem turno e sem data. No detalhe histórico, taxa efetiva zero pela regra anterior, escolha e percentual desconhecidos. Incluir no pago da comanda e excluir de toda conferência de turno. Não confundir com uma comanda ainda sem pagamento. Preservar auditoria, reservas, instantes, autores, snapshots e revisões.
5. Para novas escritas o serviço, sob lock da raiz, garante correspondência entre trio e primeira parcela, soma aplicada limitada ao total e quitação única. Uma FK isolada não garante isso. Impedir gravação fora desse fluxo pela aplicação. Não retirar a proteção de histórico durante a migração. Testar também as invariantes que dependem do serviço.

## Regras de cálculo e estado

**Dia operacional.** Usar um único instante persistido por fato (opened_at, occurred_at ou confirmed_at), obtido no servidor com clock_timestamp() após esperas e validações, usando GREATEST(clock_timestamp(), shift.opened_at) para movimento, pagamento e encerramento do turno e GREATEST(clock_timestamp(), order.opened_at, confirmed_at) no fechamento da comanda antes de derivar datas. Com tenant.timezone e tenant_settings.business_day_start estabilizados, converter o instante para data e hora locais. Se a hora for estritamente anterior ao corte, subtrair um dia civil da data local. Não subtrair 24 horas do instante. Em 01/01 às 04:59 com corte 05:00, atribuir 31/12. Às 05:00 atribuir 01/01. Partir do instante inclusive em horas repetidas. Congelar cada data independentemente. Mudanças de corte ou fuso só atingem fatos futuros. Fechar pelo shift_id inteiro, mesmo cruzando o corte.

**Recebimento.** Usar BigDecimal sem ponto flutuante e centavos BigInt na interface. Somar total_price_snapshot uma vez por linha de todos os lotes, incluindo SIMPLE e PIZZA. A quantidade já compõe a linha. Proibir comanda vazia, estado final e saldo não positivo.

1. Na primeira parcela, inclusive saindo de OPEN, comparar expectedServiceFeePercentage com o percentual atual sob lock, mesmo se a escolha for “Sem serviço” ou o arredondamento coincidir. Divergência gera 409 SERVICE_FEE_CHANGED. Se aplicado, calcular subtotal × percentual ÷ 100, arredondando uma única vez com HALF_UP em duas casas. R$ 0,05 a 10% gera R$ 0,01. Se dispensado, guardar o percentual vigente e valor zero. Falha do comando não congela nada.
2. Total = subtotal + serviço. Preservar o teto M do subtotal do CD-006. O total e o saldo calculados podem chegar a 2M, portanto admitir 19 dígitos inteiros nas projeções de total, pago e saldo. Cada recebimento continua limitado a M. Para 2M são necessárias pelo menos duas parcelas. Jamais truncar ou reduzir a taxa para caber.
3. Pago = soma de applied_amount CONFIRMED da comanda em **todos** os turnos, zero no conjunto vazio. Saldo anterior = total − pago. Exigir recebido positivo. Em CASH aplicar o menor entre recebido e saldo anterior e devolver a diferença como troco. Em Pix e cartões aplicar exatamente o recebido, rejeitando excesso com 409 AMOUNT_EXCEEDED. Saldo posterior = saldo anterior − aplicado. Uma requisição confirma um meio. Misturar meios exige confirmações independentes, com nova leitura e chave por parcela. Uma falha posterior preserva as anteriores.
4. Saldo posterior positivo leva OPEN ou CLOSING a CLOSING. Incrementar a revisão **uma vez por pagamento**, mesmo sem mudança de estado. Não aceitar novo lote, reabertura ou cancelamento após qualquer pagamento. Solicitar conta e reabrir sem pagamento continuam como no CD-004. Saldo zero leva a CLOSED no mesmo commit, com closed_by do recebedor, instante não anterior à confirmação e liberação imediata da mesa. Transição direta a partir de OPEN passa logicamente por CLOSING sem revisão extra ou solicitação fictícia.
5. Nas parcelas seguintes usar apenas o trio congelado, mesmo se o percentual da loja mudar. Proibir reenviar a escolha ou expectativa. O operador não pode renegociar a taxa.

| Atendimento | Parcial | Quitação |
| --- | --- | --- |
| TABLE | Permitir inclusive PENDING e IN_PROGRESS, sem travar itens e sem exceção | Estabilizar itens. READY e DELIVERED permitem fechar. Com PENDING ou IN_PROGRESS exigir exceção explícita e motivada de OWNER ou MANAGER no próprio comando |
| COUNTER | Permitir em qualquer estágio | Permitir antes de preparar ou retirar, sem exceção |

Uma exceção desnecessária, inclusive se o último item ficou pronto durante a espera, invalida a intenção. Nunca converter quitação bloqueada em parcial automática. Preservar fila, Prontos, autores e revisões dos itens após pagamento.

**Divisão informativa.** Dividir o saldo restante da projeção escolhida, incluindo serviço simulado antes do primeiro pagamento. Indicar a base e recalcular após cada parcela. Para B centavos e N inteiro ≥ 1, q = piso(B/N), r = B mod N. As primeiras r pessoas recebem q+1 centavos e as demais q. R$ 100,00 por três resulta em R$ 33,34 + R$ 33,33 + R$ 33,33. Para R$ 0,02 por três, a última cota é zero e não gera pagamento. Exibir grupos por intervalo de pessoas para N grande, com no máximo dois grupos, sem alocar N objetos. Validar N como inteiro decimal positivo por string e BigInt. Sem rateio persistido, marcação de pessoa paga ou alteração de estado.

**Conferência.** Por tenant e turno, agregar separadamente pagamentos confirmados por meio e movimentos por tipo. Ausência vale zero. Dinheiro esperado = fundo + soma aplicada em CASH + suprimentos − sangrias. Nos outros meios, esperado = soma aplicada no meio. Nunca subtrair troco outra vez. Diferença = contado − esperado, com sobra positiva e falta negativa. Permitir diferença e destacar esperado negativo, sem criar limite de sangria implícito. Exigir quatro contagens explícitas inclusive zeros. Fechar mesmo com comandas ativas. Outra parcela só entra em novo turno aberto, sem transportar saldo de gaveta ou reatribuir recebimentos.

## Contratos Spring e BFF

Usar os caminhos Spring abaixo com prefixo `/api` no navegador. G = OWNER e MANAGER, C = G e CASHIER, S = G e WAITER. ADMIN e KITCHEN recebem 403 em todos os pares financeiros. Manter páginas e destinos do CD-004, com verificação antes do streaming e na página. WAITER continua restrito a /salao, sem acesso à gestão ou ao caixa. Qualquer C da unidade pode operar o turno, inclusive se outro operador o abriu.

### Projeções fechadas

Todos os campos abaixo são obrigatórios salvo indicação de omissão. Para entradas aplicar os limites da persistência, inclusive openingFloat de 0.00 a M, amount e receivedAmount novos de 0.01 a M e contagens não negativas. IDs de recursos e autores são UUIDs. Instantes UTC ISO 8601 e datas YYYY-MM-DD. Versões inteiras de 0 a 9007199254740991. Dinheiro e percentuais em strings decimais canônicas, ponto e duas casas, sem espaços, expoente ou zeros redundantes. Sinal menos apenas para esperado ou diferença negativos, sem zero negativo. Contagens até 28 dígitos inteiros, esperados e diferenças até 29. Motivos de 1–250 pontos de código sem controles, espaços externos ou só espaços.

| Nome local | Campos JSON exatos |
| --- | --- |
| Shift | shiftId, status, openedBy, openedAt, openingFloat, operationalDate, closedBy, closedAt, version. Par final nulo em OPEN |
| Movement | movementId, shiftId, type, amount, reason, createdBy, occurredAt, operationalDate |
| Totals | paymentCount, movementCount, depositAmount, withdrawalAmount, cashAppliedAmount, expectedAmounts. Contadores inteiros não negativos seguros, somas brutas decimais não negativas de até 29 dígitos inteiros |
| Amounts | Objeto de quatro chaves exatas CASH, PIX, CREDIT_CARD, DEBIT_CARD com strings monetárias. No BFF e Spring separar ExpectedAmounts (29 dígitos inteiros, negativo apenas CASH, vedado -0.00) e CountedAmounts (28 dígitos inteiros, todos não negativos) |
| Report | shift, totals, reconciliation. Shift e Totals acima. reconciliation é [] em OPEN e contém em CLOSED quatro objetos com method, expectedAmount, countedAmount, differenceAmount na ordem de Amounts |
| Payment | paymentId, shiftId, operationalDate, receivedBy, confirmedAt, paymentStatus (CONFIRMED), method, receivedAmount, appliedAmount, changeAmount. Somente no histórico pré-V6 shiftId e operationalDate são nulos |
| Balance | subtotal, serviceFeeApplied, serviceFeePercentage, serviceFeeAmount, total, paidAmount, remainingBalance |
| Receipt | orderId, number, status, version da comanda, mais todos os campos de Payment e Balance no mesmo nível, imediatamente após a parcela |

Em Report fechado usar os quatro esperados, contados e diferenças persistidos. Para decompor o dinheiro e mostrar contagens usar exclusivamente os lançamentos imutáveis daquele turno. Não recalcular com parâmetros atuais. A identificação visual da loja vem da sessão atual. A imutabilidade cobre os fatos financeiros, sem congelar a marca.

### Leituras GET, sem query, sucesso 200

| Caminho | Grupo | Resposta |
| --- | --- | --- |
| `/cash-register/shifts/current` | C | Objeto com shift (Shift ou null) e lastClosedShiftId (UUID ou null, último por closed_at e id decrescentes). Permite reabrir a última conferência após recarga |
| `/cash-register/shifts/{shiftId}` | C | Report do turno local, prévia em OPEN e conferência definitiva em CLOSED |
| `/orders/{orderId}` | S ou C | Detalhe completo CD-004/CD-006 inclusive finais, acrescido de Balance sem repetir subtotal, payments, activeShiftId e canReceive |

No detalhe manter orderId, number de nove dígitos, serviceType, tableLabel, customerLabel, status, version, openedAt, subtotal e items com a projeção de consumo e ordenação originais. payments inclui todos os Payment por confirmedAt e paymentId crescentes, inclusive após fechamento. Não inferir sequência financeira pela ordem de UUID em empates. activeShiftId é o UUID vigente ou null, sempre null para WAITER com allowWaiterCloseOrder=false. canReceive indica perfil autorizado pela preferência atual, turno aberto, comanda ativa e saldo positivo. A possibilidade de **quitar** depende ainda de preparo. WAITER lê a pré-conta mesmo com preferência desligada, sem fundo, movimentos, contagens ou acesso aos endpoints de turno. Não alterar GET /orders paginado nem enviar histórico por cartão. Identificar o valor da lista como “Subtotal”.

| Situação do detalhe | serviceFeeApplied | serviceFeePercentage | serviceFeeAmount e total |
| --- | --- | --- | --- |
| CANCELLED | null | null | 0.00 e 0.00 |
| Ativa sem pagamento | null | Vigente | 0.00 e subtotal. Antes da escolha mostrar “Serviço a definir”. Simular localmente com percentual retornado, sem escrever |
| Com parcela V6 | Booleano congelado | Congelado | Valor congelado e subtotal mais esse valor |
| Quitada pré-V6 | null | null | 0.00 e subtotal. Identificar “Pagamento anterior ao controle de turnos” |

Aplicar a mesma fórmula de saldo em todos os casos. Não simular serviço em estado final. Em Receipt sempre devolver o trio definido. O histórico de pagamentos pertence ao consumo, nunca aos DTOs de produção.

### Comandos POST, sem query

| Caminho | Grupo e operação | Corpo exato | Sucesso |
| --- | --- | --- | --- |
| `/cash-register/shifts` | C · OPEN_SHIFT | openingFloat | 201 Shift |
| `/cash-register/shifts/{shiftId}/movements` | C · REGISTER_MOVEMENT | type, amount, reason | 201 Movement |
| `/cash-register/shifts/{shiftId}/close` | C · CLOSE_SHIFT | version, expectedTotals (Totals da prévia), countedAmounts (Amounts) | 200 Report fechado |
| `/orders/{orderId}/payments` | C ou WAITER autorizado · CONFIRM_PAYMENT | version da comanda, shiftId, method, receivedAmount e extensões abaixo | 201 Receipt |

- **Primeira parcela** exige o par applyServiceFee booleano e expectedServiceFeePercentage entre 0.00 e 100.00. Parcelas posteriores omitem ambos. Par incompleto é 400. Com revisão atual, ausência na primeira ou presença após congelamento dá 409 SERVICE_FEE_DECISION_REQUIRED ou SERVICE_FEE_FROZEN, respectivamente. Uma revisão antiga tem precedência sobre esses dois erros. Sem valor de taxa autoritativo na entrada.
- **Exceção** aceita somente o par overridePendingProduction literalmente true e overrideReason válido, ou ausência dos dois. Forma inválida dá 400. Par válido de CASHIER ou WAITER dá 403 inclusive em replay, antes da reserva. G recebe 409 OVERRIDE_NOT_APPLICABLE em parcial, balcão ou sem pendência. Em quitação de mesa pendente sem exceção válida, 409 PRODUCTION_PENDING quando o par estiver ausente.
- Exigir shiftId explícito no pagamento novo para não deslocar uma intenção ao turno sucessor. UUID inexistente ou externo em rota ou corpo resulta em 404 NOT_FOUND indistinguível para intenção nova autorizada. Turno indicado encerrado dá 409 SHIFT_CLOSED inclusive se outro já abriu. Sem turno ativo, a leitura retorna null e a UI bloqueia o envio. Usar SHIFT_CLOSED como conflito único para turno local encerrado, mesmo sem sucessor. O formato anterior sem shiftId tem tratamento exclusivo abaixo.
- Em CLOSE_SHIFT priorizar 409 SHIFT_CLOSED em CLOSED e 409 STALE_VERSION com versão errada em OPEN. No fechamento comparar a versão e **todos** os campos de expectedTotals com a nova agregação após a espera. Mudança de valor ou contagem dá 409 RECONCILIATION_CHANGED. Manter contagens digitadas para revisão explícita. Só o servidor calcula o esperado persistido. Os contadores detectam até suprimento e sangria que se compensam. Uma movimentação não depende da revisão de outra, mas exige turno OPEN.
- **Compatibilidade de replay.** Reconhecer o corpo exato V4/V5 (version, method, receivedAmount e par de exceção opcional) apenas para procurar resultado existente de CONFIRM_PAYMENT, sob RBAC original e atual de C e privilégio de exceção. Manter a validação lexical antiga inclusive para 0.00, que nunca foi confirmado. Mesmo hash legado devolve 201 original com orderId, number, status, version, paymentId, paymentStatus, method, receivedAmount, appliedAmount, changeAmount, confirmedAt. Nunca executar pagamento novo com esse corpo. Sem reserva anterior, desfazer a tentativa e responder 409 PAYMENT_CONTEXT_REQUIRED, orientando atualizar a estação. WAITER sem shiftId recebe 403 FORBIDDEN. Antes do hash revalidar a operação e o corpo recebido. WAITER com allowWaiterCloseOrder=false e CASHIER ou WAITER enviando overridePendingProduction=true recebem 403. Ex-gestor agora CASHIER repetindo chave de exceção com corpo divergente sem override recebe 409 IDEMPOTENCY_CONFLICT sem recibo, consulta a audit_event ou mudança de idempotency_record. BFF aceita a projeção antiga apenas nesse ramo. Não transformar automaticamente a intenção antiga em nova.

### Fronteira e falhas

Spring Security nega por padrão e verifica sessão, troca obrigatória e perfil da rota antes do corpo. Derivar tenant, autor e correlação no servidor. BFF com lista fechada de métodos, caminhos, cabeçalhos e projeções recursivas. Usar apenas cd_session HttpOnly, SameSite=Lax, Path=/ e Secure em produção, Bearer no servidor e Origin único igual a APP_ORIGIN para mutações. Ignorar identidade forjada, sem redirects. Distinguir o literal current de UUID. Cache-Control private, no-store inclusive em erros. Limpar cookie somente em 401 de sessão.

Exigir em cada POST uma única Idempotency-Key UUID canônica, gerada v4 por intenção e preservada pelo BFF. JSON até 128 KiB UTF-8 nas duas camadas. Validar UUID 8-4-4-4-12, tipos, escala, faixas, enums e objetos aninhados fechados. Rejeitar nulos de entrada, desconhecidos, duplicatas, campos ausentes, coerções, query, tokens residuais e versões fracionárias. BFF valida o observável e encaminha texto original. Spring decide duplicatas e representação lexical com StrictJson e records validados.

Manter envelope code, message em pt-BR e fields opcional limitado a campos públicos. Atualizar mensagens, campos e projeções do BFF. Preservar 400 VALIDATION_ERROR (inclusive zero em parcela nova ou movimento), 401 INVALID_SESSION, 403 FORBIDDEN, PASSWORD_CHANGE_REQUIRED e INVALID_ORIGIN, 404 NOT_FOUND, 405 para método indevido no BFF, 413 PAYLOAD_TOO_LARGE, 415 UNSUPPORTED_MEDIA_TYPE, 500 INTERNAL_ERROR e 503 UNAVAILABLE inclusive resposta incompatível. Não ecoar valores ou exceções.

Demais conflitos 409 incluem SHIFT_ALREADY_OPEN pela unicidade conhecida, STALE_VERSION por revisão vencida, INVALID_TRANSITION por estado incompatível, comanda vazia, saldo esgotado ou reabertura com parcela, ORDER_LIMIT_EXCEEDED por resultado fora da faixa e IDEMPOTENCY_CONFLICT por mudança da intenção. Após autorização e replay, resolver referências locais, estado do turno, versão da raiz, transição, decisão de taxa, valor e preparo, nessa ordem. Reconsultar e exigir nova confirmação em conflito definitivo.

## Concorrência e idempotência

Uma transação curta READ COMMITTED por comando, sem rede, impressão ou interação humana. Validar forma e preparar a impressão digital antes dos locks. Adquirir no modo final, pulando etapas dispensáveis. Não promover locks nem voltar para buscar recursos anteriores. Restringir por tenant desde a primeira leitura, inclusive joins, FKs e locks.

1. **tenant FOR SHARE → user_account do ator FOR SHARE.** Reler unidade ativa, fuso, vínculo, conta, papel, auth_version, troca pendente e expiração. Preservar ordem de contas por UUID do CD-003. Revalidar validade após esperas e antes de responder ou concluir. Revogação vencedora impede escrita e replay.
2. **idempotency_record.** Reservar uma chave pela UNIQUE (tenant_id, actor_id, operation, idempotency_key). Após disputa, em nova instrução ler resultado confirmado ou assumir a reserva se houve rollback. Para replay de pagamento do WAITER, ir diretamente a tenant_settings FOR SHARE, revalidar a preferência e terminar sem adquirir turno ou comanda. Não expor nem conflito de hash a quem perdeu a permissão.
3. **cash_register_shift.** Por ID, FOR SHARE em pagamento e FOR UPDATE em movimento ou fechamento. Ler status depois da espera, manter até commit. Abertura não tem pai existente para travar. Ler preferências na etapa 5 e inserir nova raiz com unicidade parcial, sem tentar travar o turno concorrente. Se a inserção disputar a chave, só poderá aguardar outra abertura ou a saída de OPEN, que não precisa de preferências para concluir o fechamento. Traduzir apenas a colisão nomeada após rollback.
4. **dining_table FOR UPDATE → customer_order FOR UPDATE.** No pagamento TABLE descobrir mesa sem lock por consulta local, depois reconferir vínculo sob lock da raiz. COUNTER dispensa mesa. Serializar todas as parcelas, envios e reaberturas pela comanda. Separar em ordering a aquisição da raiz da emissão de erros de revisão e estado atualmente juntas em Orders.lock.
5. **tenant_settings FOR SHARE.** Uma leitura em abertura, movimento e todo pagamento novo, inclusive após congelamento, para corte operacional, permissão e percentual quando aplicável. No WAITER novo adiar erros de existência, estado e revisão até validar a preferência sob esse lock. Se algum alvo faltar, pular os locks inviáveis e seguir até a autorização antes de responder. Se false, 403 FORBIDDEN e rollback da reserva. Nunca instalar a leitura de preferências incondicionalmente no callback anterior ao trabalho de Idempotency.execute. Isso inverteria a ordem com a comanda. Distinguir expressamente o caminho terminal de replay do comando novo.
6. **order_item FOR UPDATE** apenas em quitação TABLE. Após travar a raiz, somar consumo e pagamentos em consultas independentes e classificar a parcela. Para a final de mesa, travar somente as linhas de item por UUID crescente do PostgreSQL, reler produção e conferir soma após espera. A raiz impede novos lotes. Avanço e entrega travam apenas o próprio item após as etapas comuns. Nunca aguardam comanda, turno ou preferências.
7. Gravar efeitos, auditoria e resultado da intenção na transação. Persistir pagamento com received_by do ator real, mesmo quando distinto do responsável pelo turno. No fechamento, após obter FOR UPDATE do turno, usar **nova instrução** para agregar os lançamentos já confirmados. Não combinar o lock e a soma em um único snapshot anterior à espera. Gravar quatro linhas e fechar atomicamente. Nenhum pagamento ou movimento posterior pode entrar. Em falha reverter inclusive reserva e sinais. Timeout de lock ou vítima de deadlock implica rollback e 503 recuperável com a mesma chave.

### Verificação da ordem na base consultada

| Caminho | Ordem observada e consequência para a proposta |
| --- | --- |
| StoreCommands.write e Settings.save, PUT /store/settings | Unidade e ator, depois FOR UPDATE OF s somente em tenant_settings. Atualiza a linha e audita. Não pede turno, mesa, comanda, item ou catálogo. Se o PUT vencer, o novo pagamento lê a preferência atual. Se perder, espera a decisão já estabilizada |
| Batches e Sales.lock, SEND_BATCH | Reserva → comanda sem mesa → PizzaRule.read compartilhada se houver pizza → produtos, categorias, variações, tamanhos, sabores, opções e grades por conjuntos ordenados. Não retorna ao turno ou à mesa. SIMPLE dispensa settings. Pagamento e envio disputam primeiro a mesma raiz e só depois leem preferências |
| Fechamento, movimento e preparo | Fechamento não busca comandas ou itens. Movimento não busca comanda. Preparo não busca a raiz. Pagamentos de comandas distintas compartilham o turno sem incrementar sua versão. Uma espera longa por preparo pode atrasar o fechamento |

Assim, nos caminhos descritos não há dependência inversa que complete um ciclo. Os locks de FK dos novos lançamentos recaem em pais já estabilizados ou inseridos na própria transação. A abertura cria um ID novo e a verificação diferida não percorre outras raízes. Esta é uma análise de ordem. A prova em PostgreSQL com barreiras, inclusive índices únicos, triggers e FKs implícitas, integra o aceite.

### Impressão digital e recuperação

Preservar SHA-256 do JSON UTF-8 canônico de Idempotency.Payload com operation, target (null para abertura, UUID do caminho nos demais) e body tipado. Ordem fixa dos campos conforme tabelas, no pagamento acrescentar após os campos comuns applyServiceFee, expectedServiceFeePercentage, overridePendingProduction e overrideReason, opcionais ausentes como null apenas na serialização interna nova. Normalizar UUIDs e ordenar chaves dos quatro meios na ordem publicada. Incluir versão, turno, valores, escolha, expectativas e motivos enviados. Nunca incluir estado consultado ou credenciais. No ramo legado usar exatamente a serialização original de Payments.Payment, inclusive ordem e nulidades, sem anexar novos campos. Fixar vetores anteriores e preservar SEND_BATCH.

Repetição autorizada idêntica devolve status e corpo públicos originais antes das precondições mutáveis, inclusive após fechamento, troca de turno ou mudança de taxa. Conteúdo ou alvo diferente dá 409. Sem commit de reserva incompleta, expurgo, recálculo ou novo efeito no replay. Chaves distintas representam intenções distintas. A revisão impede dupla aplicação da mesma versão da comanda, mas movimentos iguais com chaves distintas são legítimos. A UI precisa recuperar a chave original.

## Auditoria e sincronização

**Auditoria transacional.** Em audit_event preservar tenant, ator real, papel congelado, instante, correlação do comando, ação, tipo e UUID do alvo. Motivo no campo próprio apenas para movimento e exceção. Manter histórico somente de acréscimo.

| Alvo e ação | Dados autorizados em changes |
| --- | --- |
| CASH_REGISTER_SHIFT · SHIFT_OPENED | Fundo, data operacional, estado e versão inicial |
| CASH_REGISTER_MOVEMENT · CASH_DEPOSITED ou CASH_WITHDRAWN | shiftId, tipo, valor e data operacional |
| PAYMENT · PAYMENT_CONFIRMED | orderId, shiftId, data operacional, método, recebido, aplicado, troco, trio de serviço, saldo posterior e estado e revisão da comanda antes/depois |
| CUSTOMER_ORDER · CLOSING_OVERRIDDEN e ORDER_CLOSED | Na exceção, IDs pendentes e paymentId. No fechamento, tipo, mesa quando houver, estado e revisão antes/depois. Mesma correlação do pagamento |
| CASH_REGISTER_SHIFT · SHIFT_CLOSED | Estado e versão antes/depois, quatro meios com esperado, contado e diferença, correlacionados às linhas imutáveis |

Uma ação por fato efetivo. Parcial não emite ORDER_CLOSED. Manter SETTINGS_UPDATED e decisões explícitas anteriores. Sem auditoria de consulta, impressão local, recusa, rollback ou replay. Não registrar corpos, dados do cliente, observações, chaves, hashes, cookies, tokens, credenciais ou tickets em logs, auditoria ou evidências. Não copiar motivos para logs.

**SSE do CD-005.** Publicar sinais internos imutáveis na transação, distribuir somente AFTER_COMMIT por tenant e canais autorizados. Um quadro por eventId e conexão autorizada. Cada change traz somente eventId, type, occurredAt e a referência indicada. Alterar explicitamente a seleção atual de Signal.order que restringe PAYMENT_CONFIRMED a C. Atualizar validadores e roteamento do cliente em conjunto.

| Tipo | Canais e campo adicional | Invalidar |
| --- | --- | --- |
| PAYMENT_CONFIRMED, em cada parcela | S e C, orderId | Mapa, balcões, ativos, detalhe selecionado e prévia aberta da conferência. Necessário mesmo em CLOSING → CLOSING |
| ORDER_CLOSED, somente na quitação | S e C, orderId | Ocupação, listas e consumo. Sinal distinto no mesmo commit, sem BILL_REQUESTED implícito |
| SHIFT_OPENED e SHIFT_CLOSED | S e C, nenhum | Turno atual, conferência montada e detalhe com autorização de recebimento. Reler o turno anterior pelo ID selecionado para mostrar o fechamento |
| SHIFT_MOVEMENT_RECORDED | C, nenhum | Prévia da conferência |
| CHECKOUT_SETTINGS_CHANGED | S e C, nenhum | Detalhe e confirmação ao alterar percentual ou allowWaiterCloseOrder efetivamente em PUT. Não emitir por alteração exclusiva de corte ou regra de pizza |

Não transmitir método, valor, saldo, status, preferência, turno, paymentId, motivo, ator ou composição. KITCHEN não recebe nenhum desses tipos, inclusive após reconexão. Gestores em /cozinha processam somente K. Preservar isolamento financeiro de KDS e Prontos em rede, erros, HTML e tela. Sem sinais em recusa, rollback ou replay. Falha de entrega não desfaz o commit.

Manter um stream por estação, REST imediato e em open, ticket novo na reconexão, invalidação síncrona antes de agregar por até 150 ms, uma leitura em voo por visão e repetição pendente se houver sinal durante a leitura. Descartar respostas antigas por geração, seleção e revisão. Não ordenar por relógio. Reler também após sucesso, replay, retorno à aba e atualização manual. Polling a cada 5 s só em contingência visível. Heartbeat não consulta dados. Distinguir 403 contextual do comando (recarregar permissão) de perda de sessão ou acesso à estação (interromper conforme CD-005).

## Experiência em pt-BR

Reutilizar tokens, Plus Jakarta Sans, numerais tabulares, Button, Badge, Card, Modal, Input, Select, EmptyState, Toast e um SyncStatus por estação. Dinheiro em reais por conversão de strings, aceitar 12, 12,5 e 1.234,50, recusar agrupamento inválido ou terceira casa. Inputs de 16 px, alvos ≥ 44 × 44 px, contraste comum ≥ 4,5:1, texto além da cor, quebra de nomes longos. Sem rolagem horizontal da página. Diálogo rotulado com foco contido, Escape antes de enviar e retorno ao acionador ou próximo controle lógico. Associar erros e focar o primeiro inválido. Tratar carregamento, vazio e falha com nova tentativa. Anunciar sucesso definitivo por toast.

### /caixa

1. Manter Shell, busca por identificação e número, painéis independentes a partir de 768 px e navegação em coluna no celular. Card “Caixa fechado” com “Abrir turno”, fundo explícito inclusive zero e acesso à última conferência. Sem turno, continuar consultando e imprimindo pré-contas. Com turno, mostrar abertura, data operacional, fundo, “Suprimento”, “Sangria” e “Conferir e fechar”. Confirmar tipo, valor e motivo antes de registrar movimento.
2. Conferência mostra fundo, dinheiro líquido, suprimentos e sangrias, depois esperado, contado e diferença por meio. Em até 800 px usar cartões. Contagens inicialmente em branco. Explicitar “Falta”, “Sobra” ou “Sem diferença”. Confirmar encerramento irreversível do turno com todos os valores revisados. Se outra estação lançou algo, bloquear imediatamente, preservar digitação e mostrar o que mudou antes de reconfirmar. Após sucesso, mostrar Report fechado somente leitura com “Imprimir conferência de turno”, inclusive se outro turno iniciar.
3. No detalhe, número, mesa ou balcão, consumo e composição congelados, produção, subtotal, “Com serviço” ou “Sem serviço” por escolha explícita antes da primeira parcela, percentual e valor, total, pagamentos confirmados com hora, meio, recebido, aplicado e troco, pago e **Saldo restante** em destaque. Depois da primeira parcela, serviço somente leitura. Oferecer “Dividir saldo” e “Imprimir pré-conta”. Nunca alterar cobrança ao imprimir.
4. Selecionar por rádio “Dinheiro”, “Pix”, “Cartão de crédito” ou “Cartão de débito”. Informar “Valor recebido”, mostrar aplicado, troco e saldo após a operação. Recusar excesso fora de dinheiro. Confirmar identificação, situação do turno, serviço, método e valores exatos da parcela. Diferenciar “Registrar parcial” de “Quitar comanda”. Exibir “Fechar com preparo pendente” desmarcado e motivo somente a G em quitação TABLE com pendência. Após parcial manter seleção e limpar entrada confirmada. Após quitação mostrar recibo em tela com troco e atualizar mapa e ativos.

### /salao e gestão

Na aba “Comanda”, permitir consultar, dividir e “Imprimir pré-conta” independentemente de turno e permissão. Simular serviço antes do primeiro pagamento indicando estimativa, sem congelar pela impressão. Oferecer “Receber” somente com canReceive. Reutilizar o formulário em sheet com rodapé visível em 360 px. WAITER não tem exceção de preparo, controles de turno ou conferência. Informar “Aguarde o preparo para quitar” sem bloquear parcial válida. Ocultar reabertura após pagamento. Preservar sacola e identidade da ocupação anterior. Em /gestao/configuracoes explicar efeito do percentual no primeiro pagamento, da autorização nas próximas operações e do corte nos novos fatos. MANAGER continua somente leitura.

**Concorrência na tela.** Congelar o contexto da confirmação. Bloquear Confirmar imediatamente na invalidação pertinente, inclusive mudança de turno, preferência, revisão de item ou saldo. Comparar dados após a releitura. Em mudança efetiva exigir nova revisão, sem trocar silenciosamente meio, valor, motivo ou contagens. Preservar foco e cursor. Não usar versão do turno como indicador de pagamentos novos. Manter “Atualizar” e horário da leitura válida mais antiga.

**Resultado incerto.** Antes de cada POST guardar em sessionStorage por unidade, conta, operação e intenção o alvo, corpo e chave congelados. Avisar sobre falha de armazenamento e risco de perder recuperação. Impedir clique duplo e nova tentativa concorrente da mesma ação. Em timeout, perda de resposta ou falha ambígua oferecer “Verificar pagamento”, “Verificar abertura”, “Verificar movimento” ou “Verificar fechamento” com a mesma requisição, inclusive após recarga e saída da lista ativa. Nunca substituir o turno na intenção. SSE não confirma a operação. Se a permissão foi revogada e o replay negado, orientar conferência autorizada antes de nova cobrança, sem afirmar que a anterior falhou. Limpar após resultado definitivo ou saída explícita com aviso. Sem envio automático offline.

### Impressão 80 mm e A4

- Selecionar “Bobina 80 mm” ou “A4” antes de chamar window.print() por ação explícita. Montar um único documento de impressão fora do diálogo, a partir de uma leitura coerente e atual. Aguardar conteúdo e fontes. Congelar a cópia durante o diálogo e restaurar foco e tela ao sair, inclusive ao cancelar. Se a leitura estiver inválida, atualizar e revisar antes de imprimir. Impressão não confirma recebimento nem fechamento.
- Em @media print ocultar Shell, sidebar, navegação, controles, modais, fundos, overlays e toast. Remover alturas fixas, sticky e overflow que recortem conteúdo. Preto sobre branco, valores alinhados, cabeçalhos repetíveis em A4, evitar quebra dentro de linhas curtas e manter totais agrupados. Permitir quebra de blocos maiores que a página. Aplicar folha dinâmica por formato antes de window.print(), A4 retrato com 12 mm somente para A4 e tamanho automático com margem de 4 mm na bobina. Nunca fixar A4 globalmente. Na bobina usar fluxo vertical, área útil inicial de 72 mm centralizada limitada à largura disponível e papel de 80 mm selecionado no diálogo do sistema. Orientar ajuste de margens e cabeçalhos do navegador. Não prometer seleção automática de impressora, corte ou altura contínua universal.
- **Pré-conta** com estabelecimento, instante de emissão, “Pré-conta · Não fiscal”, mesa ou identificação de balcão e número. Listar quantidade, produto, tamanho, frações e sabores, borda, adicionais inclusive gratuitos, observação, unitário e total de linha. Não somar componentes novamente. Subtotal, serviço com percentual e indicação de simulado, dispensado ou confirmado, total, parcelas por horário e método, recebido, aplicado, troco, pago, saldo e divisão solicitada com base e N. Usar tratamento próprio do legado. Não imprimir IDs internos.
- **Conferência de turno** definitiva com estabelecimento, data operacional, instantes de abertura e fechamento, fundo, aplicado em dinheiro, totais de suprimento e sangria, quatro meios com esperado, contado e diferença assinada e legenda de falta ou sobra. Exibir emissão separada do fechamento. Reimprimir pelo turno selecionado sem consultar o turno atual para compor valores.

## Consultas e contenção

- Indexar payment por (tenant_id, order_id, confirmed_at, id) para substituir o acesso perdido com a UNIQUE e por (tenant_id, shift_id, method) para a conferência. Indexar cash_register_movement por (tenant_id, shift_id, type). Reaproveitar PK da conferência e índice parcial de OPEN. Avaliar índice parcial de encerrados por tenant, closed_at e id decrescentes para a última conferência. Medir custo adicional de escrita antes de incluir colunas de cobertura.
- GET de detalhe em até quatro consultas de conjunto além da autenticação, com snapshot REPEATABLE READ somente leitura. Preservar duas do consumo, uma de pagamentos e uma de contexto. GET atual em até duas e Report em até quatro, com mesma consistência. Não juntar pagamentos diretamente com itens, sabores, adicionais ou movimentos. Não usar SUM DISTINCT. Paginar ativos antes de agregar, sem GET por cartão. Manter orçamento e contingência do CD-006.
- Para I itens, F componentes e P parcelas, detalhe linear no volume retornado além da ordenação. Pagamento percorre O(I + P), com até O(I log I) para ordenar locks na quitação de mesa. Muitas parcelas na mesma comanda podem acumular O(P²) de leitura. Medir antes de introduzir saldo derivado persistido. Conferência percorre O(recebimentos + movimentos do turno) com quatro grupos fixos, sob exclusão no fechamento. O histórico integral favorece impressão consistente e aumenta bytes e memória em comandas extensas.
- Medir com EXPLAIN (ANALYZE, BUFFERS), contagem SQL, latência, bytes, memória, espera e retenção de locks. Comparar 1 e 100 ativos, 1 e 50 linhas de pizza, 1 e 100 parcelas e turnos com 10 e 10.000 lançamentos. Registrar impacto de pagamentos concorrentes, contingência e fechamento sobre a mesma loja e progresso independente em outra.

## Critérios de aceite da implementação

Testar funções puras em Java e Vitest conforme a camada. Usar PostgreSQL 17 real via Testcontainers com Flyway, Hibernate validate e Spring Security. Coordenar disputas por barreiras, observar esperas nas duas ordens relevantes e verificar o commit em terceira conexão. Nenhum sleep como prova.

| ID | Prova e resultado exigido |
| --- | --- |
| 01 | Migrar do zero, de V4 via V5 e de V5 populada com duas lojas. Reiniciar, comparar checksums V1–V5, IDs, autores, versões, históricos, reservas e valores. Legado sem turno preservado, detalhe correto e nenhuma inclusão em conferência. Base incoerente interrompe a migração |
| 02 | SQL direto rejeita vínculos cruzados inclusive autores, nulos novos, NaN, excesso, troco em cartão ou Pix, fórmula divergente, trio incompleto ou alterado, turno fechado recebendo lançamento, conferência incompleta, duplicada ou em OPEN, UPDATE, DELETE e TRUNCATE proibidos. Duas parcelas válidas na mesma comanda funcionam |
| 03 | Parametrizar pares Spring e BFF nos seis perfis, troca obrigatória, sessão revogada, IDs A↔B, origem, cookie, métodos, tamanho, query, chave repetida, duplicatas aninhadas, coerções, escalas, campos extras, contagens ausentes, headers forjados e resposta incompatível. Verificar 401, 403, 404, no-store e erros sanitizados |
| 04 | Duas aberturas com chaves distintas geram um 201 e um SHIFT_ALREADY_OPEN. Testar fundo zero, movimento sem motivo, turno vazio, esperado negativo, sobra, falta e igualdade. Reproduzir a jornada de R$ 171,60, quatro linhas exatas, reimpressão idêntica nos valores e segunda tentativa de fechamento recusada |
| 05 | Testar 0%, 10%, 100%, meio centavo, dispensa, M, 2M, parcela de 0.01, zero inválido, troco e excesso nos três meios sem troco. Dividir 100,00 por três, N=1, N maior que os centavos, zero e fração inválidos. Provar soma e diferença máxima de um centavo |
| 06 | Receber a partir de OPEN e CLOSING, repetir parcial em CLOSING, misturar quatro meios e operadores em dois turnos. Uma revisão por parcela. Impedir reabertura, lote e cancelamento. Variar corte e fuso antes e depois de 04:59/05:00, virada de ano e hora repetida. Datas antigas intactas, conferência integral por turno |
| 07 | TABLE em PENDING e IN_PROGRESS aceita parcial, bloqueia final comum e libera somente com exceção válida de G. Testar último READY concorrente, exceção sem necessidade, motivo vazio, balcão pago antes do preparo, reocupação da mesa e entrega posterior pelo número correto |
| 08 | Concorrer pagamento com PUT de taxa inclusive quando o arredondamento coincide, revogação de WAITER, SEND_BATCH simples e com pizza, reabertura e outra parcela. Um vencedor por revisão, taxa congelada preservada, sem ciclo. WAITER desautorizado recebe 403 inclusive em replay, sem override nem acesso a turno. Conferir received_by |
| 09 | Disputar pagamentos independentes, movimentos e fechamento. Se lançamento vencer, prévia antiga falha inclusive com movimentos compensados. Se fechamento vencer, lançamento falha sem migrar para sucessor. Provar paralelismo de pagamentos distintos e ausência de deadlock com settings, preparo e FKs |
| 10 | Repetir cada POST em paralelo e após perda de resposta, mudança de turno e fechamento. Conferir resposta original, um efeito, conflitos por alteração isolada de alvo ou campo e replay V4/V5 com e sem exceção. Corpo antigo inédito nunca grava. Falhar auditoria, última linha da conferência e persistência da resposta. Rollback total e chave reutilizável |
| 11 | Verificar eventos exatos, correlação, ausência de segredos e sinais somente após commit. Parcial gera um PAYMENT_CONFIRMED, final também ORDER_CLOSED. Gestor sem duplicação, outra loja e KITCHEN sem sinais financeiros. Inspecionar DTOs aninhados, HTML, erros e quadros com barreira de evento permitido |
| 12 | Vitest e Playwright com WAITER, CASHIER, KITCHEN e gestor em contextos distintos. Em 360, 820 e 1280 px verificar teclado, foco, contraste, erro, recarga, intenção incerta, troca de turno e bloqueio imediato de confirmação antiga. Em rede local estável atualizar em até 3 s, zero GET periódicos em 15 s saudáveis e dois ciclos de 5 s em contingência |
| 13 | Conferir pré-conta e conferência nos dois formatos em mídia print e prévia/PDF, com pizza extensa, várias páginas, troco, divisão e valores grandes. Sem cortes laterais, controles ou linhas omitidas. Cancelar impressão preserva foco e dados. Alterar catálogo e abrir novo turno sem alterar fatos impressos anteriores |
| 14 | Registrar planos e medições dos volumes definidos, sem crescimento de consultas por linha. Executar regressões CD-001–006 ajustando premissas substituídas, Maven Wrapper, lint, tipos, Vitest, builds, Playwright e CI antes do aceite |

## Limites e questões em aberto

Ficam para validação a largura útil e as margens dos equipamentos reais, o volume de parcelas e lançamentos que justificaria rever os orçamentos e a retenção de resultados de idempotência. Sem expurgo automático ou promessa de SLA. A proposta permite sangria acima do esperado com destaque da divergência. Uma política de bloqueio exigiria coordenar saldo de gaveta e movimentos e fica para decisão de produto.

Sem transferência de mesa ou cancelamento de itens enviados (CD-008), dashboard financeiro ou agregações por período (CD-009). Sem estorno, desconto manual, cortesia, subcomandas persistidas, TEF, NF-e/NFC-e, integração fiscal ou drivers nativos. V1 online em réplica única, sem outbox, worker de publicação, Kafka ou operação totalmente offline.


## Fonte integral — docs/slices/CD-008.md

SHA-256 dc7d876e792f0478955cee7927d177a939bb8d66fbfe82d49c535bbf4562875d · 40943 bytes

# CD-008 — Transferência de mesa e cancelamento por quantidade

**v2 aprovada para implementação com CD8-01 a CD8-06.** Base local `0a15e21`. Este documento define mudanças sobre CD-004 a CD-007. Os contratos não mencionados continuam vigentes.

**Jornada de referência.** Transferir a comanda da mesa 01 para 12 com uma sacola local e três refrigerantes de R$ 6,00 em preparo. Solicitar a retirada de um. A cozinha pausa a linha inteira, o caixa mostra R$ 18,00 e suspende o recebimento. Após aprovação, preparar dois, cobrar R$ 12,00 antes do serviço e preservar o lançamento de R$ 18,00. Repetir com rejeição e conferir três unidades no estágio anterior.

## Responsabilidades

| Fronteira | Entrega |
| --- | --- |
| identity e tenant | Validar conta, versão de autenticação, papel e unidade ativos em cada acesso. Estabilizar o ator real nas escritas |
| ordering | Transferir a raiz, registrar e decidir solicitações, derivar quantidades, subtotais e impedimentos, guardar histórico e proteger avanço e entrega em Items |
| kitchen | Projetar a fila dos itens de ordering e delegar avanço com a mesma guarda. Sem fila persistida paralela |
| billing | Coordenar turno, autorização, saldo e pagamento na mesma transação com os serviços de ordering. Sem escrita em repositório alheio |
| audit e shared | Autoria e correlação transacionais, reserva e replay, erros públicos, sinais após commit |
| Next.js e BFF | Contratos fechados, navegação por perfil, confirmação, recuperação de intenção, reconciliação e impressão |

G = OWNER e MANAGER. S = G + WAITER, K = G + KITCHEN, C = G + CASHIER. Qualquer S local atende comandas de colegas. ADMIN sem operação ou stream. Sem mudanças de catálogo ou reporting.

## Persistência

Aplicar `V7__transfers_and_cancellations.sql`. Flyway incremental sobre PostgreSQL 17, V1–V6 imutáveis, Hibernate em validate. Nenhum recálculo, preenchimento ou descarte de linhas anteriores. Histórico vazio implica zero cancelado. Preservar triggers V5/V6, inclusive `protect_order_history()` e congelamento do serviço.

Ambas as tabelas têm id uuid PK gerado no servidor, tenant_id uuid NOT NULL REFERENCES tenant(id) e UNIQUE (tenant_id, id). Demais IDs e autores uuid, instantes timestamptz finitos obtidos no banco após as esperas. Tudo NOT NULL salvo indicação. Cada referência local X → P significa FOREIGN KEY (tenant_id, X) REFERENCES P(tenant_id, id), imediata, sem cascata. Todo autor referencia user_account, inclusive decided_by quando presente. Sem DELETE físico ou TRUNCATE.

### table_transfer

- order_id → customer_order, from_table_id e to_table_id → dining_table, CHECK (from_table_id <> to_table_id), transferred_by, transferred_at. Guardar também from_label e to_label varchar(50) não brancos lidos sob lock para sobreviver a renomeações. reason varchar(250) nullable. A origem, o destino e o ator já explicam a movimentação usual, por isso o motivo é opcional.
- Guardar order_version bigint positiva após a troca, UNIQUE (tenant_id, order_id, order_version). Ordenar por essa revisão mesmo com relógio regressivo. Trigger imutável BEFORE UPDATE OR DELETE OR TRUNCATE FOR EACH STATEMENT.

### cancellation_request

order_item_id → order_item. A cadeia composta imutável item → order_batch → customer_order determina uma única comanda. Não duplicar order_id. Resolver e conferir a cadeia inteira pelo tenant em toda mutação. quantity integer CHECK entre 1 e 999, reason varchar(250), status text, delivered_exception boolean, requested_by, requested_at, decided_by e decided_at anuláveis, decision_reason varchar(250) anulável, version bigint. Para todos os motivos presentes exigir 1–250 caracteres, rejeitar brancos no serviço e CHECK estrito da V6 (<> '' AND !~ '^[[:space:]]|[[:space:]]$|[[:cntrl:]]') em table_transfer.reason, cancellation_request.reason e cancellation_request.decision_reason quando presentes.

CHECK disjuntivo fechado com presença e ausência explícitas, inclusive IS NOT NULL antes de comparações anuláveis. Em qualquer decisão exigir decided_at >= requested_at, usando o maior entre o instante atual e requested_at.

| status | delivered_exception | version | decided_by e decided_at | decision_reason |
| --- | --- | --- | --- | --- |
| REQUESTED | false | 0 | ambos nulos | null |
| APPROVED | false | 1 | ambos presentes | null |
| REJECTED | false | 1 | ambos presentes | obrigatório |
| APPROVED | true | 1 | iguais ao autor e instante do pedido, presentes | null |

Trigger BEFORE INSERT OR UPDATE por linha. Inserção aceita apenas REQUESTED ou a exceção já aprovada. UPDATE exige OLD REQUESTED e NEW APPROVED ou REJECTED, versão 0 → 1. Comparar com IS DISTINCT FROM todos os campos fora de status, decided_by, decided_at, decision_reason e version, inclusive exceção e chaves. Rejeitar reescrita terminal mesmo idêntica. Bloquear DELETE e TRUNCATE por trigger BEFORE por instrução.

Índice único parcial `uq_pending_cancellation` em (tenant_id, order_item_id) WHERE status = 'REQUESTED'. Indexar também (tenant_id, order_item_id, status) para somas e histórico, (tenant_id, requested_at, id) parcial de pendentes e (tenant_id, decided_at, id) parcial de terminais. Usar predicados compatíveis nas consultas.

## Invariantes e comandos

Para cada item, cancelled_quantity é a soma apenas de APPROVED, com zero na ausência. valid_quantity = quantity − cancelled_quantity. requested_quantity é a quantidade do único REQUESTED ou zero. Exigir sempre 0 ≤ cancelled_quantity ≤ quantity e 0 ≤ requested_quantity ≤ valid_quantity. O serviço recalcula após travar o item e testa também o resultado pretendido antes de gravar. Na aprovação normal substituir a reserva pela baixa uma única vez. Violação prévia implica abortar e sinalizar erro interno, nunca truncar a soma.

O índice garante exclusividade da pendência. O limite acumulado, a correspondência com o estágio, as permissões e a exclusão mútua com pagamento dependem do protocolo transacional do serviço. CHECK de linha não valida somas concorrentes. Evitar trigger que volte de solicitação a item ou raiz em ordem inversa. Escritas SQL avulsas podem violar essas regras e ficam fora dos caminhos suportados.

### Transferir mesa

S em TABLE OPEN, inclusive com cancelamento pendente. Conferir mesa atual, revisão e rótulos vistos. Exigir destino ativo distinto e FREE, sem TABLE OPEN ou CLOSING. Atualizar table_id e version na raiz e inserir histórico, auditoria e sinal interno juntos. A origem fica FREE no commit e pode ser reutilizada. Destino OCCUPIED. Nenhuma escrita de estado em dining_table. Manter UUID, número, lotes, produção, pendências, autoria e rascunhos por unidade, conta e orderId. Histórico mostra os rótulos de cada troca, cartões mostram o atual.

### Solicitar e decidir

1. Para TABLE e COUNTER exigir OPEN ou CLOSING sem qualquer payment CONFIRMED. Aplicar na solicitação, na exceção e novamente na decisão. Um parcial basta para impedir cancelamento. Os caminhos válidos nunca deixam uma pendência em comanda paga ou final.
2. S solicita de 1 até validQuantity em PENDING, IN_PROGRESS ou READY, com motivo. Havendo REQUESTED, bloquear nova solicitação e pausar **toda a linha**, inclusive unidades não solicitadas. Outros itens continuam. ADVANCE_ITEM e DELIVER_ITEM falham enquanto pausada.
3. G decide a quantidade inteira solicitada uma vez. Pode decidir o próprio pedido, sem impor segundo gestor no turno. REJECT exige justificativa para o solicitante, retoma o estado anterior sem mexer na cobrança. APPROVE reduz a quantidade válida. Nova solicitação após decisão exige nova intenção e saldo de unidades.
4. DELIVERED exige G, confirmação explícita de exceção e motivo. No mesmo REQUEST_CANCELLATION inserir APPROVED com delivered_exception=true. Uma decisão gerencial basta porque não há preparo a pausar. Perde-se revisão por outro operador, compensada por confirmação nominal e registro de autor, quantidade e motivo. Nunca converter automaticamente um pedido comum em exceção quando a entrega vence a corrida.
5. Preservar quantity, unit_price_snapshot, total_price_snapshot, composição, production_status e todos os marcos e autores de produção durante cancelamentos. Quantidade positiva mantém o estágio e a posição na fila correspondente. Zero remove de KDS e Prontos, impede avanço, entrega e novo pedido e exclui a linha das pendências de produção, inclusive do override. Preservar a linha no consumo histórico. Não sintetizar DELIVERED.

| Efeito confirmado | customer_order.version | order_item.version | cancellation_request.version |
| --- | --- | --- | --- |
| TRANSFER_TABLE | +1 | igual | igual |
| REQUEST_CANCELLATION normal | +1 | +1 | nasce 0 |
| DECIDE_CANCELLATION, qualquer resultado | +1 | +1 | 0 → 1 |
| REQUEST_CANCELLATION excepcional | +1 | +1 | nasce 1 |
| ADVANCE_ITEM ou DELIVER_ITEM | igual | +1 | igual |

Cada incremento ocorre uma vez por comando efetivo. Recusa, rollback e replay não incrementam. Invalidar a raiz mesmo na pausa e retomada impede confirmar pagamento antigo após uma rejeição. A revisão do item protege o preparo em voo. O custo é reconfirmar também intenções sobre outros itens da mesma comanda.

### Consumo, conta e pagamento

Definir uma projeção comum em ordering. validTotalPrice = unit_price_snapshot × validQuantity em BigDecimal exato, subtotal = soma dos valores válidos uma vez por item, vazio = 0.00. Pizza usa o unitário completo congelado. Preservar totalPrice original e nunca somar filhos, reprecificar ou arredondar componentes novamente.

- Substituir a soma original em OrderViews (lista e detalhe), Orders.subtotal, Orders.pending, transições, resposta e limite de SEND_BATCH, cálculo de billing e impressão. SEND_BATCH em OPEN pode coexistir com pendência. Testar subtotal válido ainda cobrado + lote ≤ 999999999999999999.99, senão 409 ORDER_LIMIT_EXCEEDED. A soma histórica bruta pode ultrapassar esse teto.
- REQUEST_BILL permite OPEN com subtotal positivo mesmo pausada, sem liquidar. REOPEN_ORDER segue CD-004 sem pagamento. Zerar não altera automaticamente OPEN ou CLOSING. Sem consumo válido e sem pagamento permitir CANCEL_EMPTY_ORDER por S com motivo, inclusive de CLOSING, liberando a mesa. Recusar pedido de conta e recebimento a zero. Todas as unidades têm preço positivo.
- CONFIRM_PAYMENT, inclusive parcial, COUNTER, garçom autorizado e exceção de preparo, verifica pendência em **qualquer** linha sob raiz antes de calcular a parcela ou congelar serviço. Bloqueio absoluto mesmo que a linha esteja READY. Após liberação manter CD-007, inclusive turno, preferência, expectativa de taxa, HALF_UP no serviço sobre subtotal válido, trio congelado na primeira parcela, total até 2M com M igual ao teto do subtotal, saldo menos aplicado, troco e conferência. Sem alteração retroativa.
- Na quitação TABLE, conferir novamente a soma válida e considerar exclusivamente PENDING e IN_PROGRESS com validQuantity > 0 para PRODUCTION_PENDING e IDs auditados na exceção G. Manter OVERRIDE_NOT_APPLICABLE se desnecessária. Balcão pago e mesa quitada por exceção continuam na fila pelas unidades válidas independentemente do estado financeiro.

## Contratos Spring e BFF

Caminhos Spring abaixo. No Next.js acrescentar /api. Incluir /cancellations nos filtros de private, no-store e 404/405 de Security.java. Spring Security nega por padrão, valida sessão, troca obrigatória e papel da rota antes do corpo. Tenant, conta e correlação do servidor. BFF com cd_session HttpOnly, SameSite=Lax, Path=/ e Secure em produção, Bearer somente no servidor, Origin único e exatamente APP_ORIGIN nas mutações. Permitir só métodos, rotas, parâmetros, cabeçalhos e projeções declarados. Sem redirecionamento upstream. Cache-Control: private, no-store inclusive em erros. Limpar cookie apenas em 401 de sessão.

POST sem query, um Idempotency-Key UUID v4 variante RFC em formato 8-4-4-4-12. Verificar versão e variante explicitamente nas duas camadas para as novas operações, pois Idempotency.read atual só confere formato. Manter compatibilidade das antigas. application/json UTF-8, até 128 KiB reais em ambas, inclusive sem Content-Length. Objeto fechado, sem nulos de entrada, campos extras, duplicatas, coerção, frações, expoentes ou tokens residuais. BFF valida o observável e encaminha texto original. Spring arbitra sintaxe, duplicatas e léxico com StrictJson e records validados.

IDs UUID canônicos, revisões inteiras 0–9007199254740991, quantity inteira 1–999, enums exatos, booleano literal. Motivos sem controles, rejeitar espaços externos no Spring e BFF com 400 VALIDATION_ERROR (somente a UI chama .trim() antes do envio), validar 1–250 pontos de código, calcular hash e persistir. Rótulos esperados exatos, 1–50 caracteres. Instantes UTC ISO 8601, valores strings decimais não negativas com duas casas, number string de nove dígitos. Campos obrigatórios salvo ? na entrada. Na resposta manter chaves anuláveis com null.

### Comandos e respostas exatas

| POST | Acesso e operação | Corpo na ordem canônica | Resposta |
| --- | --- | --- | --- |
| /orders/{orderId}/transfers | S · TRANSFER_TABLE | version, fromTableId, toTableId, expectedFromLabel, expectedToLabel, reason? | 201 Transfer |
| /orders/items/{itemId}/cancellations | S · REQUEST_CANCELLATION | orderId, orderVersion, itemVersion, quantity, reason, deliveredException | 201 Result |
| /cancellations/{requestId}/decision | G · DECIDE_CANCELLATION | orderId, itemId, orderVersion, itemVersion, version, decision, decisionReason? | 200 Result |

version de transferência é da comanda, de decisão é da solicitação. deliveredException=true exige G antes da reserva e do replay. Exigir true somente para DELIVERED, false nos demais. decision = APPROVE sem decisionReason ou REJECT com decisionReason. Decidir por requestId e conferir itemId e orderId, jamais escolher a pendência atual por aproximação.

| Projeção | Campos exatos |
| --- | --- |
| Transfer | transferId, orderId, orderVersion, fromTableId, fromLabel, toTableId, toLabel, transferredBy, transferredByName, transferredAt, reason anulável |
| Request | requestId, itemId, quantity, reason, status, deliveredException, requestedBy, requestedByName, requestedAt, decidedBy, decidedByName, decidedAt, decisionReason, version, com nulidades da V7 |
| Result | orderId, orderVersion, itemVersion, validQuantity, cancelledQuantity, request (Request) |
| Pending | quantity |
| PanelRow | orderId, number, serviceType, tableLabel, customerLabel, orderVersion, itemVersion, productName, itemType, pizza (operacional sem preços como em KDS e Prontos, omitida em SIMPLE), notes anulável, productionStatus, quantity, validQuantity, cancelledQuantity, request (Request) |

Preservar UUIDs para auditoria e nunca exibi-los na UI. Resolver nomes string (decidedByName anulável) na mesma consulta com JOIN para autor e LEFT JOIN para decisor em user_account por (tenant_id, id), inclusive OWNER visto por MANAGER, WAITER ou CASHIER e contas desativadas. Hidratar composição apenas dos itens da página em conjunto. Em Result e Transfer devolver revisões resultantes. Em PanelRow usar identificação atual com rótulo inaplicável nulo, quantity original, estágio e revisões atuais. O histórico da decisão reside em Request.

### GET 200

- G em /cancellations, query bucket=PENDING ou bucket=HISTORY (padrão PENDING), page e size. PENDING apenas REQUESTED por requestedAt, requestId crescentes. HISTORY apenas APPROVED e REJECTED, inclusive exceções, por decidedAt e requestId decrescentes. Envelope items de PanelRow, page, size, totalElements. Padrões 0 e 20, limites 0–21474836 e 1–100. Recusar filtros extras e repetidos. Sem GET por cartão.
- /orders/tables?state=FREE de S mantém somente mesas ativas paginadas. /orders de S ou C mantém filtros e resumo CD-004, com subtotal válido e **hasPendingCancellation** booleano da comanda.
- /orders/{orderId} de S ou C mantém detalhe integral CD-007 sem query, inclusive finais. Acrescentar tableId (null em COUNTER), hasPendingCancellation, transfers de Transfer por orderVersion crescente e cancellations de Request por requestedAt, requestId crescentes, ambos arrays completos inclusive vazios. Cada linha mantém dados CD-006 e acrescenta validTotalPrice e a extensão abaixo. canReceive exige também ausência de pendência. Antes do primeiro pagamento conservar serviço a definir, total igual ao subtotal e simulação local. Manter regras especiais de CANCELLED e legado.
- Extensão obrigatória por item de consumo, /kitchen/items (K) e /orders/ready-items (S) — validQuantity e cancelledQuantity inteiras 0–999, pendingCancellation null ou Pending com 1..validQuantity. quantity continua original. No consumo, associar histórico por itemId. A fila mostra PENDING e IN_PROGRESS, Prontos apenas READY, ambos com validQuantity positiva antes de contar e paginar, mesmo pausados. Preservar filtros, ordenação e composição operacional CD-006.
- Em cartões operacionais admitir **somente** a projeção fechada do CD-006 mais essa extensão. Usar SQL e DTO próprios sem selecionar preços, regras comerciais, pagamentos, situação financeira, histórico, motivos ou autores, inclusive para G. Validar recursivamente no BFF, inclusive composição e consistência das quantidades. Nenhum desses dados em HTML, erros ou stream de KITCHEN.

### Falhas e precedência

Envelope code, message em pt-BR e fields opcional de campos públicos. Preservar 400 VALIDATION_ERROR (inclusive mesma mesa, decisão malformada), 401 INVALID_SESSION, 403 FORBIDDEN, INVALID_ORIGIN ou PASSWORD_CHANGE_REQUIRED, 404 NOT_FOUND (inclusive alvo externo ou cadeia divergente), 405 método indevido no BFF, 413 PAYLOAD_TOO_LARGE, 415 UNSUPPORTED_MEDIA_TYPE, 500 INTERNAL_ERROR e 503 UNAVAILABLE inclusive projeção incompatível. Nunca ecoar entradas ou exceções.

Após autorização, entrada, reserva e eventual replay, em comando novo conferir escopo e aplicar as regras abaixo. Conflitos são 409 salvo indicação.

1. Transferência fora de TABLE OPEN dá INVALID_TRANSITION. Origem alterada durante a aquisição dá INVALID_TRANSITION. Revisão ou identificação vista divergente dá STALE_VERSION. Destino inativo dá TABLE_INACTIVE, ocupado dá TABLE_IN_USE.
2. REQUEST_CANCELLATION trava customer_order e order_item e valida a cadeia (404) antes das regras de estágio. WAITER sobre DELIVERED recebe 403 FORBIDDEN mesmo enviando false. Estado final dá INVALID_TRANSITION. Pagamento confirmado em ativa dá ORDER_HAS_PAYMENTS. Decisão sobre terminal ou exceção incompatível com estágio dá INVALID_TRANSITION. Nova solicitação sobre pendência dá CANCELLATION_PENDING.
3. Em avanço, entrega e pagamento autorizado com turno válido, priorizar CANCELLATION_PENDING sobre revisão defasada e override de produção. Depois da pausa, zero válido dá INVALID_TRANSITION em produção. Para as demais guardas aplicar STALE_VERSION antes de executar a transição e INVALID_TRANSITION para estágio ou consumo incompatível, inclusive quantidade acima da válida. Manter erros de turno e autorização CD-007. Reler e exigir confirmação renovada em conflito.

## Concorrência e ausência de ciclos

Uma transação curta READ COMMITTED por comando. Ordem comum tenant FOR SHARE ativo → user_account do ator FOR SHARE revalidado → reserva única em idempotency_record quando aplicável. Gestão de equipe mantém contas em ordem de UUID. A seguir, pular recursos dispensáveis sem voltar. UPDATE e SHARE abaixo indicam locks de linha. Usar ORDER BY id do PostgreSQL em conjuntos, nunca a ordenação assinada de UUID do Java.

| Caminho | Depois da reserva |
| --- | --- |
| TRANSFER_TABLE | Sem leitura preliminar, travar diretamente {fromTableId, toTableId} do corpo em dining_table por tenant_id ORDER BY id FOR UPDATE (duas linhas ou 404 NOT_FOUND), depois customer_order FOR UPDATE (ausente 404 NOT_FOUND) |
| REQUEST_CANCELLATION e DECIDE_CANCELLATION | customer_order UPDATE → order_item UPDATE da cadeia → na decisão, cancellation_request UPDATE por ID. Exceção segue a mesma ordem sem terceira linha existente |
| ADVANCE_ITEM e DELIVER_ITEM | Apenas order_item FOR UPDATE como lock de negócio |
| OPEN_ORDER e gestão de mesa | Mesa UPDATE antes de inserir TABLE ou conferir ocupação para desativar. COUNTER dispensa mesa |
| Conta, reabertura e encerramento vazio | Mesa se aplicável → raiz UPDATE |
| CONFIRM_PAYMENT | Turno SHARE → mesa se aplicável → raiz UPDATE → tenant_settings SHARE → somente na quitação TABLE itens UPDATE em UUID crescente |
| SEND_BATCH | Raiz UPDATE sem mesa → preferência SHARE se pizza → produtos, categorias, variações, tamanhos, sabores, opções e grades na ordem estável CD-006 → novos filhos |
| Movimento e fechamento de turno | Turno UPDATE, sem mesa, raiz ou item. Abertura disputa unicidade de turno, sem adquirir comanda |

**Leituras após espera.** Usar nova instrução após o lock para observar commits concorrentes. Na transferência validar TABLE OPEN e table_id = fromTableId (409 INVALID_TRANSITION sem terceira mesa), depois version, expectedFromLabel e expectedToLabel (409 STALE_VERSION) e toTable.active (409 TABLE_INACTIVE). Conferir ocupação do destino (409 TABLE_IN_USE) por EXISTS sem travar outra raiz. Não chamar Orders.acquire com includeTable=true depois de travar o par se isso puder descobrir terceira mesa. Nos demais fluxos que usam Orders.acquire(..., true), manter a comparação entre table_id preliminar e o travado. Se mudou, abortar integralmente com INVALID_TRANSITION, sem tentar travar a nova mesa sob raiz. Se houve ida e volta, a revisão detecta. Envio e cancelamento dispensam mesa e validam revisão. Nenhuma tentativa interna inversa.

**Pausa e cobrança.** Em Items.advance substituir a dependência exclusiva do UPDATE condicional atual por lock explícito seguido de nova consulta de pendência e soma. Manter atualização condicional por estágio e revisão. Não confiar em subconsulta no mesmo snapshot que esperou. Avanço vencedor muda versão e impede pedido antigo. Solicitação vencedora pausa inclusive entrega. Após rejeição um avanço enviado antes da pausa fica obsoleto. Em cancelamento conferir pagamentos após raiz e reler estágio, pedidos e somas após item. Em Payments.confirm, após autorização e estabilização do turno e raiz, consultar pendências antes de validar versão da parcela. Se pagamento vence, o cancelamento vê parcela ou estado final. Se aprovação vence, a parcela antiga fica obsoleta. Pagamento não precisa travar solicitações. Para quitação travar itens por ID em consulta sem GROUP BY e projetar quantidades em nova instrução sob os locks. Não manter locks durante rede, SSE, impressão ou confirmação humana.

**Prova para os caminhos da aplicação.** Uma espera circular precisaria de retorno a recurso anterior ou inversão entre pares do mesmo nível.

- A reserva concorrente espera antes dos recursos de negócio e seu titular não pede outra chave. Replay termina ali, salvo preferência do garçom no pagamento, sem retorno. Desativação espera a unidade antes das contas. Edição de preferência não adquire outros recursos depois dela. Catálogo não volta à venda. Fechamento de turno não pede raiz. Preparo encerra no item. Decisão encerra na solicitação. A raiz serializa pagamentos, envios, transferências e cancelamentos da mesma comanda.
- Duas transferências com interseção seguem a mesma ordem total, inclusive A→B contra B→A. Nenhuma troca de ocupantes é permitida. Abertura, troca e liberação disputam a mesa antes de alterar a associação. Assim, quando a unicidade parcial uq_active_table_order é verificada, o escritor da mesma vaga já terminou ou é a própria transação. Atualizações apenas de versão não mudam a chave ou a participação no índice. A unicidade de REQUESTED é disputada sob o mesmo item. Mapear 23505 apenas pelos índices conhecidos para TABLE_IN_USE e CANCELLATION_PENDING após rollback.
- Os KEY SHARE implícitos das FKs novas recaem em unidade e ator já estabilizados, nas duas mesas e raiz já próprias na transferência (inclusive FK da atualização de table_id), ou no item já travado na solicitação. Na decisão apenas o novo autor muda entre as FKs. Não rebuscar solicitante sob lock. Incrementos isolados de versão preservam vínculos e chaves referenciadas. Produção altera apenas estágio, versão, instante e autor já protegido. Pagamento referencia turno, raiz e ator estabilizados. Lote usa raiz, catálogo estabilizado e filhos próprios. Triggers de histórico não buscam pais adicionais. Auditoria não trava alvo de negócio. Assim nenhuma dessas dependências fecha o caminho de volta.
- A prova cobre esse protocolo e pressupõe IDs novos distintos. SQL externo, DDL e futuros escritores exigem nova análise. Esperas longas ainda podem reter mesa e turno. Medir com transações reais no aceite.

## Idempotência, autoria e tempo real

**Intenção.** Reutilizar Commands.run e Idempotency.Payload. SHA-256 dos bytes JSON UTF-8 compactos do record na ordem operation, target (único UUID do caminho), body tipado na ordem da tabela, UUIDs em minúsculas, números inteiros decimais, motivos validados sem alteração no servidor e opcionais omitidos representados internamente por null. Incluir todos os IDs, expectativas, versões, quantidade, modo e decisão enviados. Excluir identidade, chave, correlação e dados relidos. Fixar vetores sem mudar os hashes e respostas antigos.

UNIQUE (tenant_id, actor_id, operation, idempotency_key). Reservar com ON CONFLICT DO NOTHING. Após espera revalidar expiração e papel inclusive exigência G do modo excepcional e da decisão. Reler resultado em nova instrução. Hash divergente dá 409 IDEMPOTENCY_CONFLICT sem devolver dados. Uma intenção excepcional reapresentada como comum não acessa a resposta anterior. Mesmo hash autorizado retorna status e corpo originais antes das condições mutáveis, inclusive depois de entrega, decisão ou fechamento. Não derivar permissão de replay normal do estágio atual. Gravar resposta pública completa na mesma transação, sem reserva incompleta, segundo sinal ou auditoria duplicada. Qualquer falha anterior ao commit desfaz tudo e libera a chave.

**Auditoria.** audit_event inclui tenant, ator, papel, instante, ação, alvo e correlação do servidor. Usar reason próprio para motivo, nunca duplicá-lo em changes. Uma ocorrência por fato.

| Ação e alvo | changes permitidos | reason |
| --- | --- | --- |
| TABLE_TRANSFERRED · CUSTOMER_ORDER | transferId, fromTableId, toTableId, versão anterior e nova | opcional |
| CANCELLATION_REQUESTED · CANCELLATION_REQUEST | orderId, itemId, quantity, estágio, deliveredException=false, status resultante, revisões da raiz e item antes/depois | pedido |
| CANCELLATION_APPROVED ou CANCELLATION_REJECTED · CANCELLATION_REQUEST | mesmos IDs, quantidade, estágio, deliveredException, transição de status e versão da solicitação, revisões da raiz e item e validQuantity antes/depois | rejeição ou exceção obrigatória, aprovação comum null |

Exceção direta gera só CANCELLATION_APPROVED, sem REQUESTED fictício, com criação em APPROVED versão 1. Sem auditoria de consulta, recusa ou replay. Restringir motivos aos registros e respostas autorizados. Não registrar corpos, observações, motivos, credenciais, tickets ou tokens em logs, telemetria e mensagens de erro.

**SSE.** Publicar internamente na transação e distribuir somente AFTER_COMMIT por tenant, uma vez por eventId e conexão, mesmo para G. Cada change contém exatamente eventId, type, occurredAt e as referências da tabela. Ajustar simultaneamente validadores e assinaturas do cliente. Falha de distribuição não desfaz a operação.

| type | Canais | Referências | Invalidar quando montado |
| --- | --- | --- | --- |
| TABLE_TRANSFERRED | S, C | orderId | Mapa, destinos livres, ativos, consumo, painel e Prontos |
| QUEUE_LABEL_CHANGED | K | nenhuma | Toda fila se houver PENDING ou IN_PROGRESS válido na comanda transferida, inclusive pausado |
| CANCELLATION_REQUESTED, CANCELLATION_APPROVED, CANCELLATION_REJECTED | S, K, C | orderId, itemId, destination | Consumo, ativos, recebimento, pré-conta, painel, fila e Prontos conforme perfil |

Aplicar o mesmo filtro de quantidade ao aviso de renomeação de Tables. Painel também relê em mudanças de rótulo, estágio e revisão da raiz por outros comandos. Nunca incluir quantidade, decisão textual livre, dados do cliente, preço, autor ou informação financeira em change. Não tocar som de chegada nem marcar Novo em transferência, retomada ou decisão.

**T=0 ms é o tratamento local do aviso**, sem garantia de latência a partir do commit. Antes de debounce, renderização ou await, marcar visão afetada inválida e travar também o manipulador de submissão por referência síncrona. Para CANCELLATION_REQUESTED pausar cartão identificado de imediato. Mostrar “Cancelamento solicitado · consultando quantidade” até o GET autoritativo. Em qualquer mudança relevante bloquear confirmação aberta, inclusive pagamento no salão, avanço, entrega e decisão. Não confiar na ordem dos sinais nem liberar após resolver só uma entre várias pendências.

/gestao/cancelamentos é a primeira e única subpágina de gestão com Channel SSE e SyncStatus, substituindo a restrição CD-005 só nessa rota. Aplicar contingência a cada 5 s e bloqueio em T=0 ms na confirmação de decisão. Em affects() invalidar /cancellations para CANCELLATION_REQUESTED, CANCELLATION_APPROVED, CANCELLATION_REJECTED, TABLE_TRANSFERRED, TABLE_LABEL_CHANGED, ORDER_BATCH_SENT, BILL_REQUESTED, ORDER_REOPENED, EMPTY_ORDER_CANCELLED, PAYMENT_CONFIRMED, ORDER_CLOSED, ITEM_STARTED, ITEM_READY e ITEM_DELIVERED. No KDS limpar o marcador otimista “Cancelamento solicitado · consultando quantidade” assim que GET /kitchen/items autoritativo concluir sem nova invalidação pendente.

Manter CD-005, um stream por estação, ticket novo na reconexão, REST inicial e pós-open, invalidações agrupadas por até 150 ms, uma leitura em voo por visão e outra se invalidada durante a leitura. Descartar gerações antigas, corrigir página vazia e preservar foco. Comparar contexto congelado com leitura completa atual. Mudança exige nova revisão humana. Em erro manter bloqueio da confirmação invalidada, oferecer Atualizar e reconciliar no retorno à aba. Polling de 5 s apenas em contingência visível. Sem garantia de replay de sinal perdido. Autoridade final no servidor mesmo com desconexão ou POST já enviado.

## Consultas e custo

- Restringir por tenant em toda junção. Agrupar solicitações por tenant e item antes de juntar a linhas. Separar agregações de sabores, adicionais e pagamentos. Compartilhar a fórmula entre consultas e comandos sem carregar entidades por cartão. Em /orders paginar raízes antes de somar. Em KDS e Prontos filtrar elegibilidade antes de LIMIT e de totalElements, carregar composição apenas da página.
- Orçamentos além da autenticação e controle transacional, em REPEATABLE READ somente leitura nas projeções de múltiplas instruções. Até duas consultas por lista de mesas, ativos ou painel (página e contagem), três para fila ou Prontos, seis para detalhe (quatro do CD-007 mais dois históricos). Para o painel paginar solicitações antes de hidratar itens e agregar por IDs distintos. No detalhe usar mapas por itemId. Sem consulta adicional por solicitação ou lote. Transferência consulta existência na fila em conjunto. Cada guarda de pendência ou soma usa número constante de instruções, sem loop de locks por linha.
- Com I itens candidatos, R solicitações respectivas, F componentes, P parcelas e T transferências, montagem linear O(I + R + F + P + T) em volume lido com agrupamento por chave. Ordenação sem índice pode custar O(n log n). Contagem exata, filtros, OFFSET e agregação da fila podem percorrer mais que uma página. Históricos completos por comanda aumentam bytes e memória. Recalcular após cada uma de R decisões no mesmo item pode custar O(R²) acumulado. Medir antes de materializar saldos.
- Conferir EXPLAIN (ANALYZE, BUFFERS) em base de teste com rejeições repetidas, várias páginas, muitos zerados, pizza completa e múltiplas parcelas. Verificar índices V4–V7 por tenant, lote, pagamento e solicitação, contagem SQL, bytes, p95 e duração de locks sob disputa. Evitar varrer histórico de outras comandas para consultar uma só.

## Experiência em pt-BR

Seguir DESIGN_SYSTEM.md. Plus Jakarta Sans, tokens semânticos, números tabulares, reais pt-BR, rótulos exatos e número da comanda sempre visível. Reusar Shell, Button, Badge, Card, Modal, Input, Select, Toast, EmptyState e SyncStatus. Alvos ≥ 44 × 44 px, texto comum ≥ 4,5:1, estado também textual, diálogo rotulado com foco contido, Escape e retorno ao acionador ou próximo cartão se removido. Erro junto ao campo e foco no primeiro inválido. Anunciar apenas a mudança relevante.

- **/salao, 360 px primeiro.** Duas colunas de mesas e Voltar no detalhe. Na aba Comanda, “Transferir mesa” apenas TABLE OPEN. Listar páginas de destinos ativos livres. Confirmar “Transferir comanda 123456789 da mesa 01 para a mesa 12?” com motivo opcional. Preservar sacola, busca e seleção pelo orderId. Atualizar revisão somente após reler e revisar a intenção.
- **Consumo.** Mostrar original, válida, cancelada, valor original e cobrado inclusive se zero, histórico de movimentos e decisões com horários e motivos. “Cancelar item” em linha elegível de ativa sem pagamento. Seletor de 1 até validQuantity, motivo obrigatório e confirmação com produto, quantidade, mesa ou balcão e número. Badge “Cancelamento solicitado” com quantidade. Para DELIVERED somente G vê “Cancelar entregue por exceção”, com alerta de efeito imediato e confirmação distinta. Permitir a G no detalhe do caixa também.
- **/cozinha e Prontos.** KDS escuro, produto de 28 px e ação de 60 px. Faixa de alto contraste “CANCELAMENTO SOLICITADO” e “1 de 3 unidades válidas”, avanço ou entrega desabilitado por toda a pausa. Após aprovação destacar quantidade restante e cancelada ou remover cartão zerado. Rejeição retoma sem reiniciar cronômetro. Manter observação e composição legíveis, zero valores financeiros nas duas projeções.
- **/gestao/cancelamentos.** Link de gestão e atalho no consumo e caixa só G. proxy.ts barra WAITER, CASHIER, KITCHEN e ADMIN com HTTP 403 antes de streaming, inclusive acesso direto e recarga. Revalidar na página e API. Abas “Pendentes” e “Histórico”, paginação, contexto da comanda, item, quantidades, autoria, motivo, horários e estágio. Abrir detalhe por orderId. Confirmar “Aprovar” ou “Rejeitar” com quantidade e efeito, exigir motivo na rejeição. Cartões até 800 px.
- **/caixa e pré-conta.** Mostrar suspensão por qualquer pendência e desabilitar recebimento inclusive com exceção de produção. Recalcular saldo, serviço simulado e divisão em centavos sobre a projeção válida. Pré-conta disponível com aviso de solicitação ainda cobrada. Em 80 mm e A4 imprimir por linha original, cancelada, válida, pendente, unitário, valor original e válido, inclusive cancelamento total, composição e resumo das decisões com quantidade e data, sem motivos internos. Manter subtotal, serviço, pagamentos, troco, saldo e identificação CD-007. Atualizar antes de window.print(), bloquear cópia defasada e ocultar controles. Uma cópia já impressa exige reimpressão.
- **Recuperação.** Congelar corpo, chave e alvo antes do POST em sessionStorage segregado por unidade, conta, operação e intenção. Avisar falha de armazenamento. Impedir envio duplo. Em resposta incerta oferecer “Verificar transferência”, “Verificar solicitação” ou “Verificar decisão” com a mesma intenção inclusive após recarga ou saída da lista. SSE não comprova sucesso. Limpar após resultado definitivo ou saída explícita com aviso. Sem reenvio automático offline.

## Critérios de aceite da implementação

| ID | Prova objetiva |
| --- | --- |
| 01 | PostgreSQL 17 Testcontainers do zero e V6 populada com legado, pizzas e turno. Checar checksums V1–V6, validate, snapshots, históricos vazios, subtotais e replay anteriores intactos |
| 02 | SQL direto recusa FK externa inclusive por autor, tenant nulo, origem igual, motivo branco, 0/1000, estados e nulidades inválidos, data invertida, segunda pendência, mutação original ou terminal, DELETE e TRUNCATE. Confirmar nova pendência após decisão |
| 03 | Parametrizar seis perfis, duas lojas, todos os pares Spring/BFF, URLs diretas, perfil revogado, Origin, chave não v4, UUID, duplicatas, extras, 128 KiB e +1 byte, projeção malformada e no-store. Provar 403 antes do primeiro byte da página protegida |
| 04 | Transferir com sacola, fila pausada e Prontos. Reutilizar origem, renomear mesas e provar histórico. Recusar balcão, finais, CLOSING, destino externo, igual, inativo, ocupado e rótulo desatualizado |
| 05 | Unitários e integração com 1, 3 e 999 unidades SIMPLE e PIZZA. Rejeitar, aprovar parcialmente e zerar em etapas. Conferir revisões exatas, preservação de estágios e snapshots, retirada das filas, subtotal e teto após novo envio |
| 06 | Em READY pausar entrega. Em DELIVERED negar WAITER e modo implícito, aceitar G motivado uma vez. Testar OPEN e CLOSING, subtotal zero, encerramento vazio, impossibilidade de cobrar e de pedir conta sem consumo |
| 07 | Duas pendências em itens diferentes impedem primeira parcela até a última decisão, inclusive COUNTER e override G. Após parcial negar cancelamento. Conferir taxa, divisão, troco, pagamento misto, trio congelado, turno e recusa em finais. Quitar TABLE com pendência de produção apenas zerada |
| 08 | Com barreiras e conexões distintas disputar destino comum, A→B contra B→A, abrir, desativar, renomear, enviar pizza, pedir conta e pagar durante troca. Forçar mudança entre leitura inicial de Orders.acquire e lock. Garantir rollback do perdedor, sem terceira mesa travada ou dupla ocupação |
| 09 | Forçar ambas as ordens de pedido × avanço, entrega e pagamento, decisões opostas, dois pedidos, rejeição × avanço antigo, aprovação × quitação e fechamento de turno concorrente. Verificar estados, FKs e índices reais, espera limitada no teste, nenhum 40P01 e nenhuma baixa duplicada |
| 10 | Para cada POST testar paralelo com mesma chave, perda de resposta, replay após fechamento, revogação, alteração de cada campo e alvo. Injetar falha de auditoria e gravação de resposta. Um efeito no sucesso, rollback completo e chave reutilizável na falha |
| 11 | Segurar commit e inspecionar sinais exatos por canal e loja, sem duplicar G. Zero aviso antes de commit, em rollback e replay. Conferir auditoria, ausência de motivos em logs e isolamento de KDS e Prontos no SQL, HTTP, HTML e SSE |
| 12 | Vitest com relógio parado em T=0 ms, confirmação aberta e GET anterior em voo. Disparar SSE e tentar confirmar por clique e Enter antes dos 150 ms. Zero POST, inclusive após resposta velha. Repetir com falha REST, recarga, duas pendências e reconexão |
| 13 | Playwright em contextos WAITER, KITCHEN, CASHIER e G, 360/820/1280 px, jornada de referência, teclado, foco, textos extensos e impressão 80 mm/A4 sem cortes. Rede local estável atualiza em até 3 s, sem GET periódico em 15 s saudáveis, dois ciclos de 5 s em contingência e reconciliação ao retornar |
| 14 | Comparar 1 e 100 registros e carga histórica elevada. Anexar planos, medições de espera e contagens dentro dos orçamentos sem N+1. Executar testes e build via Maven Wrapper, lint, tipos, Vitest, build Next e Playwright |

## Limites e questões em aberto

V1 online em réplica única. Sem split de mesa, edição de item enviado, cancelamento após qualquer pagamento confirmado, estorno, crédito, desconto manual, cortesia, relatórios agregados, gráficos ou fechamento por período operacional do CD-009. Sem outbox, worker, Kafka, operação totalmente offline, TEF, fiscal ou drivers nativos.

Ficam para medição o volume de históricos por comanda que justificaria paginação dedicada e o custo das somas sob contenção. A política futura de retenção de idempotência continua aberta. Nenhuma dessas questões autoriza expurgo ou ampliação deste slice.


## Fonte integral — comanda-digital-backend/src/main/resources/db/migration/V4__ordering_and_basic_checkout.sql

SHA-256 0e24eb1455e31c800754341d94326f6504a0e3b13fc2ca749e335d7cc5b6a728 · 7473 bytes

~~~sql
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

~~~

## Fonte integral — comanda-digital-backend/src/main/resources/db/migration/V5__pizza_catalog_and_snapshots.sql

SHA-256 129d2ebbdf00ed289d2d80eff237e0b61db568da7d63cc20237a33a2aac0bbbd · 12917 bytes

~~~sql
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

~~~

## Fonte integral — comanda-digital-backend/src/main/resources/db/migration/V6__cash_register_and_settlement.sql

SHA-256 2eb8829e64de1f7bf0c8b8648c49a08713b115044b6883c17dfe78aea33eb720 · 8444 bytes

~~~sql
DO $$
BEGIN
 IF EXISTS (
    SELECT FROM customer_order o
    LEFT JOIN payment p ON (p.tenant_id,p.order_id)=(o.tenant_id,o.id)
    LEFT JOIN (
        SELECT b.tenant_id,b.order_id,sum(i.total_price_snapshot) subtotal
        FROM order_batch b JOIN order_item i ON (i.tenant_id,i.batch_id)=(b.tenant_id,b.id)
        GROUP BY b.tenant_id,b.order_id
    ) lines ON (lines.tenant_id,lines.order_id)=(o.tenant_id,o.id)
    WHERE (o.status='CLOSED')<>(p.id IS NOT NULL)
       OR p.id IS NOT NULL AND (p.status<>'CONFIRMED' OR p.applied_amount IS DISTINCT FROM lines.subtotal)
 ) THEN RAISE EXCEPTION 'Inconsistent legacy settlement'; END IF;
END $$;

CREATE TABLE cash_register_shift (
 id uuid PRIMARY KEY, tenant_id uuid NOT NULL REFERENCES tenant(id),
 UNIQUE(tenant_id,id),
 status text NOT NULL DEFAULT 'OPEN', version bigint NOT NULL DEFAULT 0,
 opened_by uuid NOT NULL, opened_at timestamptz NOT NULL, operational_date date NOT NULL,
 opening_float numeric(20,2) NOT NULL,
 closed_by uuid, closed_at timestamptz,
 CONSTRAINT fk_shift_opener FOREIGN KEY(tenant_id,opened_by) REFERENCES user_account(tenant_id,id),
 CONSTRAINT fk_shift_closer FOREIGN KEY(tenant_id,closed_by) REFERENCES user_account(tenant_id,id),
 CONSTRAINT ck_float CHECK(opening_float BETWEEN 0 AND 999999999999999999.99),
 CONSTRAINT ck_shift_state CHECK (
    status='OPEN' AND version=0 AND closed_by IS NULL AND closed_at IS NULL OR
    status='CLOSED' AND version=1 AND closed_by IS NOT NULL AND closed_at IS NOT NULL AND closed_at>=opened_at)
);
CREATE UNIQUE INDEX uq_open_shift ON cash_register_shift(tenant_id) WHERE status='OPEN';
CREATE INDEX latest_shift ON cash_register_shift(tenant_id,closed_at DESC,id DESC) WHERE status='CLOSED';

CREATE TABLE cash_register_movement (
 id uuid PRIMARY KEY, tenant_id uuid NOT NULL REFERENCES tenant(id), UNIQUE(tenant_id,id),
 shift_id uuid NOT NULL, created_by uuid NOT NULL, occurred_at timestamptz NOT NULL, operational_date date NOT NULL,
 type text NOT NULL, amount numeric(20,2) NOT NULL, reason varchar(250) NOT NULL,
 CONSTRAINT fk_movement_actor FOREIGN KEY(tenant_id,created_by) REFERENCES user_account(tenant_id,id),
 CONSTRAINT fk_movement_shift FOREIGN KEY(tenant_id,shift_id) REFERENCES cash_register_shift(tenant_id,id),
 CONSTRAINT ck_movement_type CHECK(type IN ('DEPOSIT','WITHDRAWAL')),
 CONSTRAINT ck_movement_reason CHECK(reason<>'' AND reason !~ '^[[:space:]]|[[:space:]]$|[[:cntrl:]]'),
 CONSTRAINT ck_movement_amount CHECK(amount BETWEEN 0.01 AND 999999999999999999.99)
);
CREATE INDEX shift_movements ON cash_register_movement(tenant_id,shift_id,type);

CREATE TABLE shift_reconciliation (
 tenant_id uuid NOT NULL REFERENCES tenant(id), shift_id uuid NOT NULL, method text NOT NULL,
 PRIMARY KEY(tenant_id,shift_id,method),
 expected_amount numeric(31,2) NOT NULL, counted_amount numeric(30,2) NOT NULL, difference_amount numeric(31,2) NOT NULL,
 CONSTRAINT fk_reconciliation_shift FOREIGN KEY(tenant_id,shift_id) REFERENCES cash_register_shift(tenant_id,id),
 CONSTRAINT ck_reconciliation_method CHECK(method IN ('CASH','PIX','CREDIT_CARD','DEBIT_CARD')),
 CONSTRAINT ck_counted CHECK(counted_amount BETWEEN 0 AND 9999999999999999999999999999.99),
 CONSTRAINT ck_expected CHECK(expected_amount BETWEEN -99999999999999999999999999999.99 AND 99999999999999999999999999999.99 AND (method='CASH' OR expected_amount>=0)),
 CONSTRAINT ck_difference CHECK(difference_amount BETWEEN -99999999999999999999999999999.99 AND 99999999999999999999999999999.99
    AND difference_amount=counted_amount-expected_amount)
);

ALTER TABLE customer_order ADD service_fee_applied boolean,
 ADD service_fee_percentage_snapshot numeric(5,2), ADD service_fee_amount_snapshot numeric(20,2),
 ADD CONSTRAINT ck_service CHECK (
    num_nonnulls(service_fee_applied,service_fee_percentage_snapshot,service_fee_amount_snapshot)=0 OR
    num_nonnulls(service_fee_applied,service_fee_percentage_snapshot,service_fee_amount_snapshot)=3
    AND status IN ('CLOSING','CLOSED') AND service_fee_percentage_snapshot BETWEEN 0 AND 100
    AND service_fee_amount_snapshot BETWEEN 0 AND 999999999999999999.99
    AND (service_fee_applied OR service_fee_amount_snapshot=0));

ALTER TABLE payment DROP CONSTRAINT uq_payment_single_order, DROP CONSTRAINT ck_payment_v4_exact_amount,
 DROP CONSTRAINT ck_payment_v4_zero_change, ADD shift_id uuid, ADD operational_date date,
 ADD CONSTRAINT fk_payment_shift FOREIGN KEY(tenant_id,shift_id) REFERENCES cash_register_shift(tenant_id,id),
 ADD CONSTRAINT ck_payment_shift CHECK(shift_id IS NOT NULL) NOT VALID,
 ADD CONSTRAINT ck_payment_date CHECK(operational_date IS NOT NULL) NOT VALID,
 ADD CONSTRAINT ck_payment_context CHECK((shift_id IS NULL)=(operational_date IS NULL)),
 ADD CONSTRAINT ck_payment_amounts CHECK(received_amount BETWEEN 0.01 AND 999999999999999999.99
 AND applied_amount BETWEEN 0.01 AND 999999999999999999.99 AND change_amount BETWEEN 0 AND 999999999999999999.99
 AND applied_amount=received_amount-change_amount AND (method='CASH' OR change_amount=0));
CREATE INDEX order_payments ON payment(tenant_id,order_id,confirmed_at,id);
CREATE INDEX shift_payments ON payment(tenant_id,shift_id,method);

CREATE FUNCTION guard_service() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 IF OLD.status IN ('CANCELLED','CLOSED') OR OLD.service_fee_applied IS NOT NULL AND
    (NEW.service_fee_applied,NEW.service_fee_percentage_snapshot,NEW.service_fee_amount_snapshot)
    IS DISTINCT FROM (OLD.service_fee_applied,OLD.service_fee_percentage_snapshot,OLD.service_fee_amount_snapshot)
 THEN RAISE EXCEPTION 'Frozen settlement'; END IF;
 RETURN NEW;
END $$;
CREATE TRIGGER freeze_service BEFORE UPDATE ON customer_order FOR EACH ROW EXECUTE FUNCTION guard_service();

CREATE FUNCTION guard_shift() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 IF TG_OP='INSERT' THEN
    IF NEW.status='OPEN' THEN RETURN NEW; END IF;
 ELSIF TG_OP='UPDATE' AND OLD.status='OPEN' AND NEW.status='CLOSED' AND
    (NEW.id,NEW.tenant_id,NEW.opened_at,NEW.opened_by,NEW.operational_date,NEW.opening_float)
    IS NOT DISTINCT FROM (OLD.id,OLD.tenant_id,OLD.opened_at,OLD.opened_by,OLD.operational_date,OLD.opening_float)
 THEN RETURN NEW;
 END IF;
 RAISE EXCEPTION 'Invalid shift transition';
END $$;
CREATE TRIGGER shift_transition BEFORE INSERT OR UPDATE ON cash_register_shift FOR EACH ROW EXECUTE FUNCTION guard_shift();
CREATE TRIGGER keep_shift BEFORE DELETE OR TRUNCATE ON cash_register_shift FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();
CREATE TRIGGER freeze_movement BEFORE UPDATE OR DELETE OR TRUNCATE ON cash_register_movement FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();
CREATE TRIGGER freeze_reconciliation BEFORE UPDATE OR DELETE OR TRUNCATE ON shift_reconciliation FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();

CREATE FUNCTION require_open_shift() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 IF TG_TABLE_NAME='payment' THEN
    PERFORM FROM cash_register_shift WHERE tenant_id=NEW.tenant_id AND id=NEW.shift_id AND status='OPEN' FOR SHARE;
 ELSE
    PERFORM FROM cash_register_shift WHERE tenant_id=NEW.tenant_id AND id=NEW.shift_id AND status='OPEN' FOR UPDATE;
 END IF;
 IF NOT FOUND THEN RAISE EXCEPTION 'Open shift required'; END IF;
 RETURN NEW;
END $$;
CREATE TRIGGER check_open BEFORE INSERT ON payment FOR EACH ROW EXECUTE FUNCTION require_open_shift();
CREATE TRIGGER check_open BEFORE INSERT ON cash_register_movement FOR EACH ROW EXECUTE FUNCTION require_open_shift();
CREATE TRIGGER check_open BEFORE INSERT ON shift_reconciliation FOR EACH ROW EXECUTE FUNCTION require_open_shift();

CREATE FUNCTION check_reconciliation() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE target uuid;
BEGIN
 IF TG_TABLE_NAME='shift_reconciliation' THEN target:=NEW.shift_id; ELSE target:=NEW.id; END IF;
 IF (SELECT count(*) FROM shift_reconciliation WHERE tenant_id=NEW.tenant_id AND shift_id=target)
    <> (SELECT CASE WHEN status='OPEN' THEN 0 ELSE 4 END FROM cash_register_shift WHERE tenant_id=NEW.tenant_id AND id=target)
 THEN RAISE EXCEPTION 'Incomplete reconciliation'; END IF;
 RETURN NULL;
END $$;
CREATE CONSTRAINT TRIGGER check_shift AFTER INSERT OR UPDATE ON cash_register_shift DEFERRABLE INITIALLY DEFERRED
 FOR EACH ROW EXECUTE FUNCTION check_reconciliation();
CREATE CONSTRAINT TRIGGER check_lines AFTER INSERT ON shift_reconciliation DEFERRABLE INITIALLY DEFERRED
 FOR EACH ROW EXECUTE FUNCTION check_reconciliation();

~~~

## Fonte integral — comanda-digital-backend/src/main/resources/db/migration/V7__transfers_and_cancellations.sql

SHA-256 66aa23b3f1d188ab1a658a9d34b07d4aa8516be0d5fcc07d8cba7c0fd713b4f8 · 3933 bytes

~~~sql
CREATE TABLE table_transfer (
 id uuid PRIMARY KEY, tenant_id uuid NOT NULL REFERENCES tenant(id), UNIQUE(tenant_id,id),
 order_id uuid NOT NULL, order_version bigint NOT NULL CHECK(order_version>0),
 UNIQUE(tenant_id,order_id,order_version),
 from_table_id uuid NOT NULL, to_table_id uuid NOT NULL CHECK(to_table_id<>from_table_id),
 from_label varchar(50) NOT NULL CHECK(from_label ~ '[^[:space:]]'),
 to_label varchar(50) NOT NULL CHECK(to_label ~ '[^[:space:]]'),
 transferred_by uuid NOT NULL, transferred_at timestamptz NOT NULL CHECK(isfinite(transferred_at)),
 reason varchar(250) CHECK(reason <> '' AND reason !~ '^[[:space:]]|[[:space:]]$|[[:cntrl:]]'),
 FOREIGN KEY(tenant_id,order_id) REFERENCES customer_order(tenant_id,id),
 FOREIGN KEY(tenant_id,from_table_id) REFERENCES dining_table(tenant_id,id),
 FOREIGN KEY(tenant_id,to_table_id) REFERENCES dining_table(tenant_id,id),
 FOREIGN KEY(tenant_id,transferred_by) REFERENCES user_account(tenant_id,id)
);
CREATE TRIGGER freeze_transfer BEFORE UPDATE OR DELETE OR TRUNCATE ON table_transfer
 FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();

CREATE TABLE cancellation_request (
 id uuid PRIMARY KEY, tenant_id uuid NOT NULL REFERENCES tenant(id), UNIQUE(tenant_id,id),
 order_item_id uuid NOT NULL, quantity integer NOT NULL CHECK(quantity BETWEEN 1 AND 999),
 reason varchar(250) NOT NULL CHECK(reason <> '' AND reason !~ '^[[:space:]]|[[:space:]]$|[[:cntrl:]]'),
 status text NOT NULL, delivered_exception boolean NOT NULL,
 requested_by uuid NOT NULL, requested_at timestamptz NOT NULL CHECK(isfinite(requested_at)),
 decided_by uuid, decided_at timestamptz CHECK(isfinite(decided_at) AND decided_at>=requested_at),
 decision_reason varchar(250) CHECK(decision_reason <> '' AND decision_reason !~ '^[[:space:]]|[[:space:]]$|[[:cntrl:]]'),
 version bigint NOT NULL,
 FOREIGN KEY(tenant_id,order_item_id) REFERENCES order_item(tenant_id,id),
 FOREIGN KEY(tenant_id,requested_by) REFERENCES user_account(tenant_id,id),
 FOREIGN KEY(tenant_id,decided_by) REFERENCES user_account(tenant_id,id),
 CHECK (
   (status='REQUESTED' AND NOT delivered_exception AND version=0 AND decided_by IS NULL
      AND decided_at IS NULL AND decision_reason IS NULL)
   OR (version=1 AND decided_by IS NOT NULL AND decided_at IS NOT NULL AND (
      (status='REJECTED' AND NOT delivered_exception AND decision_reason IS NOT NULL)
      OR (status='APPROVED' AND decision_reason IS NULL AND
          (NOT delivered_exception OR (requested_by=decided_by AND requested_at=decided_at)))))
 )
);
CREATE UNIQUE INDEX uq_pending_cancellation ON cancellation_request(tenant_id,order_item_id) WHERE status='REQUESTED';
CREATE INDEX cancellation_by_item ON cancellation_request(tenant_id,order_item_id,status);
CREATE INDEX cancellation_pending ON cancellation_request(tenant_id,requested_at,id) WHERE status='REQUESTED';
CREATE INDEX cancellation_history ON cancellation_request(tenant_id,decided_at,id) WHERE status IN ('APPROVED','REJECTED');

CREATE FUNCTION guard_cancellation() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 IF TG_OP='INSERT' THEN
   IF NEW.status='REQUESTED' OR NEW.delivered_exception THEN RETURN NEW; END IF;
 ELSIF OLD.status='REQUESTED' AND NEW.status IN ('APPROVED','REJECTED')
   AND (OLD.id,OLD.tenant_id,OLD.order_item_id,OLD.quantity,OLD.reason,OLD.delivered_exception,OLD.requested_by,OLD.requested_at)
    IS NOT DISTINCT FROM
       (NEW.id,NEW.tenant_id,NEW.order_item_id,NEW.quantity,NEW.reason,NEW.delivered_exception,NEW.requested_by,NEW.requested_at)
 THEN RETURN NEW;
 END IF;
 RAISE EXCEPTION 'Invalid cancellation transition' USING ERRCODE='23514';
END $$;
CREATE TRIGGER cancellation_transition BEFORE INSERT OR UPDATE ON cancellation_request
 FOR EACH ROW EXECUTE FUNCTION guard_cancellation();
CREATE TRIGGER keep_cancellation BEFORE DELETE OR TRUNCATE ON cancellation_request
 FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();

~~~

## Fonte integral — comanda-digital-backend/src/main/java/br/com/comanda/tenant/StoreCommands.java

SHA-256 b4e183bf7dddac5c8fa12c5ea7c4490e2ddf637092a96ab83beb2d997ec7ad39 · 3315 bytes

~~~java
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

~~~

## Fonte integral — comanda-digital-backend/src/main/java/br/com/comanda/tenant/Settings.java

SHA-256 987d2967ebc62e71e4f6bbf6cb42f04e7fccf82e08cc054b349f9757f07e0f87 · 3436 bytes

~~~java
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
record Settings(StoreCommands commands,org.springframework.context.ApplicationEventPublisher events) {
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
            if (!input.serviceFeePercentage.equals(row.get("serviceFeePercentage"))
                    || !input.allowWaiterCloseOrder.equals(row.get("allowWaiterCloseOrder")))
                events.publishEvent(br.com.comanda.shared.Signal.order(tenant,"CHECKOUT_SETTINGS_CHANGED",null));
            return after;
        });
    }
}

~~~

## Fonte integral — comanda-digital-backend/src/main/java/br/com/comanda/tenant/TenantService.java

SHA-256 a1b6c58fd23ac07fa6a644e516c57ad23b77a6a96a4ef03fe88082d51be643da · 7168 bytes

~~~java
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

~~~

## Fonte integral — comanda-digital-backend/src/main/java/br/com/comanda/ordering/Commands.java

SHA-256 e04620e36b2d89101e94ed791b4deaffc2ff1137fe8cb740a28bd43ace8c5ab6 · 2382 bytes

~~~java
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
        return run(actor,operation,target,request,status,work,()->{});
    }

    public Object run(Account actor,String operation,UUID target,Idempotency.Request<?> request,int status,
                      Function<Context,?> work,Runnable replay) {
        var reservation=keys.prepare(actor.tenantId(),actor.id(),operation,target,request);
        var ctx=new Context(actor.tenantId(),new Audit.Command(actor.id(),actor.role(),UUID.randomUUID()));
        try {
            return store.write(actor,null,() -> {
                actor.checkExpiry();
                return keys.execute(reservation,actor::checkExpiry,status,() -> work.apply(ctx),replay);
            },true);
        } catch (DataIntegrityViolationException e) {
            if (e.getMostSpecificCause() instanceof PSQLException pg && "23505".equals(pg.getSQLState())
                    && pg.getServerErrorMessage()!=null) {
                String name=pg.getServerErrorMessage().getConstraint();
                if ("uq_pending_cancellation".equals(name)) throw Quantities.paused();
                if ("uq_active_table_order".equals(name)) throw Orders.alreadyOpen();
                if ("uq_open_shift".equals(name)) throw new ApiFailure(409,"SHIFT_ALREADY_OPEN","Já existe um turno aberto.");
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

~~~

## Fonte integral — comanda-digital-backend/src/main/java/br/com/comanda/ordering/OrderController.java

SHA-256 51b78e41374cac59508bcccef2998e8c2ed092a8f8e6230d615524e7d4a301ca · 2934 bytes

~~~java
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

~~~

## Fonte integral — comanda-digital-backend/src/main/java/br/com/comanda/ordering/Orders.java

SHA-256 bf5958e5148462571bf300be7bf2b24cc47c4ce4df3f4ad5273a60f41b991b14 · 8864 bytes

~~~java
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
        return validate(acquire(ctx,id,includeTable),version);
    }

    public Order acquire(Context ctx,UUID id,boolean includeTable) {
        UUID table=null;
        if (includeTable) {
            var rows=db.queryForList("select table_id from customer_order where tenant_id=? and id=?",UUID.class,ctx.tenant(),id);
            if (rows.isEmpty()) return null;
            table=rows.getFirst();
            if (table!=null) lockTable(ctx.tenant(),table);
        }
        Order order=db.query("""
                select number,table_id,status,version from customer_order where tenant_id=? and id=? for update
                """,(rs,n)->new Order(id,rs.getString(1),rs.getObject(2,UUID.class),rs.getString(3),rs.getLong(4)),
                ctx.tenant(),id).stream().findFirst().orElseThrow(ApiFailure::missing);
        if (includeTable && !Objects.equals(order.table,table)) throw Commands.invalidState();
        return order;
    }

    public Order validate(Order order,long version) {
        if (order==null) throw ApiFailure.missing();
        StoreCommands.check(order.version,version);
        if (!List.of("OPEN","CLOSING").contains(order.status)) throw Commands.invalidState();
        return order;
    }

    public BigDecimal subtotal(UUID tenant, UUID order) {
        return db.queryForObject("""
                select coalesce(sum(i.unit_price_snapshot*q.valid),0.00) from order_batch b
                join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                """+Quantities.JOIN+" where b.tenant_id=? and b.order_id=?",BigDecimal.class,tenant,order);
    }

    Object change(Context ctx,Order order,String next,String reason) {
        if (next.equals(order.status)) throw Commands.invalidState();
        if ("CLOSING".equals(next) && subtotal(ctx.tenant(),order.id).signum()==0) throw Commands.invalidState();
        if ("CANCELLED".equals(next) && subtotal(ctx.tenant(),order.id).signum()!=0) throw Commands.invalidState();
        if (db.queryForObject("select exists(select from payment where tenant_id=? and order_id=?)",
                Boolean.class,ctx.tenant(),order.id)) throw Commands.invalidState();
        return transition(ctx,order,next,reason);
    }

    public record ServiceFee(boolean applied,BigDecimal percentage,BigDecimal amount) {}

    public ServiceFee fee(Context ctx,UUID order) {
        return db.query("""
                select service_fee_applied,service_fee_percentage_snapshot,service_fee_amount_snapshot
                from customer_order where tenant_id=? and id=? and service_fee_applied is not null
                """,(rs,n)->new ServiceFee(rs.getBoolean(1),rs.getBigDecimal(2),rs.getBigDecimal(3)),
                ctx.tenant(),order).stream().findFirst().orElse(null);
    }

    public List<UUID> pending(Context ctx,UUID order,BigDecimal subtotal) {
        List<UUID> pending=new ArrayList<>();
        db.queryForList("""
                select i.id from order_item i join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                where b.tenant_id=? and b.order_id=? order by i.id for update of i
                """,UUID.class,ctx.tenant(),order);
        var values=db.query("""
                select i.id,i.production_status,i.unit_price_snapshot*q.valid from order_item i
                join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                """+Quantities.JOIN+" where b.tenant_id=? and b.order_id=? and q.valid>0",(rs,n)->{
            if (Set.of("PENDING","IN_PROGRESS").contains(rs.getString(2))) pending.add(rs.getObject(1,UUID.class));
            return rs.getBigDecimal(3);
        },ctx.tenant(),order);
        if (values.stream().reduce(BigDecimal.ZERO,BigDecimal::add).compareTo(subtotal)!=0) throw Commands.invalidState();
        return pending;
    }

    public Map<String,Object> settle(Context ctx,Order order,ServiceFee fee,boolean end,java.sql.Timestamp at) {
        String next=end?"CLOSED":"CLOSING";
        db.update("""
                update customer_order set status=?,version=version+1,service_fee_applied=?,
                service_fee_percentage_snapshot=?,service_fee_amount_snapshot=?,closed_by=?,
                closed_at=case when ? then greatest(clock_timestamp(),opened_at,?) end where tenant_id=? and id=?
                """,next,fee.applied,fee.percentage,fee.amount,end?ctx.actor():null,end,at,ctx.tenant(),order.id);
        if (end) event(ctx,order,next,"ORDER_CLOSED",null);
        return order.state(next,order.version+1);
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

~~~

## Fonte integral — comanda-digital-backend/src/main/java/br/com/comanda/ordering/Adjustments.java

SHA-256 61911ea9e3df2653e614cc9998941533542ebf9a4f5d41f0b7a72700f856aa65 · 12015 bytes

~~~java
package br.com.comanda.ordering;

import br.com.comanda.identity.Account;
import br.com.comanda.ordering.Commands.Context;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.*;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
record Adjustments(Commands commands,Orders orders,JdbcTemplate db,History history) {
    record Transfer(Long version,UUID fromTableId,UUID toTableId,String expectedFromLabel,String expectedToLabel,String reason) {}
    record Request(UUID orderId,Long orderVersion,Long itemVersion,Integer quantity,String reason,Boolean deliveredException) {}
    record Decision(UUID orderId,UUID itemId,Long orderVersion,Long itemVersion,Long version,String decision,String decisionReason) {}

    private <T> Idempotency.Request<T> read(HttpServletRequest http,Class<T> type) {
        var input=commands.keys().read(http,type);
        if (input.key().version()!=4 || input.key().variant()!=2) throw ApiFailure.invalid("request");
        return input;
    }

    @PostMapping(value="/orders/{id}/transfers",consumes="application/json")
    Object transfer(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var input=read(http,Transfer.class);
        var t=input.body();
        var target=StoreInput.uuid(id);
        Commands.revision(t.version);
        if (t.fromTableId==null || t.toTableId==null || t.fromTableId.equals(t.toTableId)
                || t.expectedFromLabel==null || t.expectedToLabel==null) throw ApiFailure.invalid("request");
        StoreInput.text(t.expectedFromLabel,"expectedFromLabel",50);
        StoreInput.text(t.expectedToLabel,"expectedToLabel",50);
        if (t.reason!=null) StoreInput.text(t.reason,"reason",250);
        return commands.run(actor,"TRANSFER_TABLE",target,input,201,c->move(c,target,t));
    }

    private Object move(Context c,UUID target,Transfer t) {
        UUID tenant=c.tenant(),id=UUID.randomUUID();
        record Table(UUID id,String label,boolean active) {}
        var pair=db.query("""
                select id,label,active from dining_table where tenant_id=? and id in (?,?) order by id for update
                """,(rs,n)->new Table(rs.getObject(1,UUID.class),rs.getString(2),rs.getBoolean(3)),
                tenant,t.fromTableId,t.toTableId);
        if (pair.size()!=2) throw ApiFailure.missing();
        var from=pair.getFirst().id.equals(t.fromTableId)?pair.getFirst():pair.getLast();
        var to=pair.getFirst()==from?pair.getLast():pair.getFirst();
        var order=orders.acquire(c,target,false);
        if (!from.id.equals(order.table()) || !"OPEN".equals(order.status())) throw Commands.invalidState();
        StoreCommands.check(order.version(),t.version);
        if (!from.label.equals(t.expectedFromLabel) || !to.label.equals(t.expectedToLabel))
            throw new ApiFailure(409,"STALE_VERSION","Confira os nomes das mesas novamente.");
        if (!to.active) throw new ApiFailure(409,"TABLE_INACTIVE","Mesa inativa.");
        if (Orders.hasActiveOrder(db,tenant,to.id)) throw Orders.alreadyOpen();
        db.update("update customer_order set table_id=?,version=version+1 where tenant_id=? and id=?",to.id,tenant,target);
        db.update("""
                insert into table_transfer(id,tenant_id,order_id,order_version,from_table_id,to_table_id,
                from_label,to_label,transferred_by,transferred_at,reason) values (?,?,?,?,?,?,?,?,?,clock_timestamp(),?)
                """,id,tenant,target,t.version+1,from.id,to.id,from.label,to.label,c.actor(),t.reason);
        orders.audit().record(c.audit(),tenant,"CUSTOMER_ORDER",target,"TABLE_TRANSFERRED",
                Map.of("transferId",id,"fromTableId",from.id,"toTableId",to.id,"version",increment(t.version)),t.reason);
        orders.events().publishEvent(Signal.order(tenant,"TABLE_TRANSFERRED",target));
        if (db.queryForObject("""
                select exists(select from order_batch b join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                """+Quantities.JOIN+" where b.tenant_id=? and b.order_id=? and q.valid>0 and i.production_status in ('PENDING','IN_PROGRESS'))",
                Boolean.class,tenant,target))
            orders.events().publishEvent(Signal.table(tenant,"QUEUE_LABEL_CHANGED",null));
        return history.entry(tenant,id,true);
    }

    @PostMapping(value="/orders/items/{id}/cancellations",consumes="application/json")
    Object request(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var input=read(http,Request.class);
        var r=input.body();
        var item=StoreInput.uuid(id);
        Commands.revision(r.orderVersion);
        Commands.revision(r.itemVersion);
        if (r.orderId==null || r.deliveredException==null || r.quantity==null || r.quantity<1 || r.quantity>999
                || r.reason==null) throw ApiFailure.invalid("request");
        StoreInput.text(r.reason,"reason",250);
        if (r.deliveredException && actor.role().equals("WAITER")) throw ApiFailure.denied();
        return commands.run(actor,"REQUEST_CANCELLATION",item,input,201,c->{
            var line=lock(c,r.orderId,item);
            if (line.delivered() && actor.role().equals("WAITER")) throw ApiFailure.denied();
            eligible(c,line);
            if (line.delivered()!=r.deliveredException) throw Commands.invalidState();
            var balance=Quantities.read(db,c.tenant(),item);
            if (balance.requested()>0) throw Quantities.paused();
            line.check(r.orderVersion,r.itemVersion);
            if (r.quantity>balance.valid()) throw Commands.invalidState();
            UUID request=UUID.randomUUID();
            String status=r.deliveredException?"APPROVED":"REQUESTED";
            db.update("""
                    insert into cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
                    requested_by,requested_at,decided_by,decided_at,version)
                    select ?,?,?,?,?,?,?,?,at_time,?,case when ? then at_time end,?
                    from (select clock_timestamp() at_time) stamp
                    """,request,c.tenant(),item,r.quantity,r.reason,status,r.deliveredException,c.actor(),
                    r.deliveredException?c.actor():null,r.deliveredException,r.deliveredException?1:0);
            return finish(c,line,balance,request,r.quantity,status,r.reason);
        });
    }

    @PostMapping(value="/cancellations/{id}/decision",consumes="application/json")
    Object decide(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var input=read(http,Decision.class);
        var d=input.body();
        var target=StoreInput.uuid(id);
        Commands.revision(d.orderVersion);
        Commands.revision(d.itemVersion);
        Commands.revision(d.version);
        if (d.orderId==null || d.itemId==null || d.decision==null || !d.decision.matches("APPROVE|REJECT")
                || d.decision.equals("REJECT")!=(d.decisionReason!=null)) throw ApiFailure.invalid("decision");
        if (d.decisionReason!=null) StoreInput.text(d.decisionReason,"decisionReason",250);
        return commands.run(actor,"DECIDE_CANCELLATION",target,input,200,c->{
            var line=lock(c,d.orderId,d.itemId);
            var row=db.queryForList("""
                    select quantity,status,version from cancellation_request where tenant_id=? and order_item_id=? and id=? for update
                    """,c.tenant(),d.itemId,target).stream().findFirst().orElseThrow(ApiFailure::missing);
            eligible(c,line);
            if (!"REQUESTED".equals(row.get("status")) || line.delivered()) throw Commands.invalidState();
            line.check(d.orderVersion,d.itemVersion);
            StoreCommands.check((long)row.get("version"),d.version);
            var balance=Quantities.read(db,c.tenant(),d.itemId);
            if (balance.requested()!=(int)row.get("quantity")) throw new IllegalStateException();
            String status=d.decision.equals("APPROVE")?"APPROVED":"REJECTED";
            db.update("""
                    update cancellation_request set status=?,decided_by=?,decision_reason=?,
                    decided_at=greatest(clock_timestamp(),requested_at),version=1 where tenant_id=? and id=?
                    """,status,c.actor(),d.decisionReason,c.tenant(),target);
            return finish(c,line,balance,target,balance.requested(),status,d.decisionReason);
        });
    }

    private record Line(Orders.Order order,UUID item,String stage,String destination,long version) {
        boolean delivered() { return stage.equals("DELIVERED"); }
        void check(long root,long revision) {
            StoreCommands.check(order.version(),root);
            StoreCommands.check(version,revision);
        }
    }

    private Line lock(Context c,UUID root,UUID item) {
        var order=orders.acquire(c,root,false);
        return db.query("""
                select i.production_status,i.destination_snapshot,i.version from order_item i
                join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                where i.tenant_id=? and i.id=? and b.order_id=? for update of i
                """,(rs,n)->new Line(order,item,rs.getString(1),rs.getString(2),rs.getLong(3)),
                c.tenant(),item,root).stream().findFirst().orElseThrow(ApiFailure::missing);
    }

    private void eligible(Context c,Line line) {
        if (!Set.of("OPEN","CLOSING").contains(line.order.status())) throw Commands.invalidState();
        if (db.queryForObject("select exists(select from payment where tenant_id=? and order_id=? and status='CONFIRMED')",
                Boolean.class,c.tenant(),line.order.id()))
            throw new ApiFailure(409,"ORDER_HAS_PAYMENTS","Já há pagamento confirmado nesta comanda.");
    }

    private static Map<String,Long> increment(long before) { return Map.of("before",before,"after",before+1); }

    private Object finish(Context c,Line line,Quantities before,UUID request,int quantity,String status,String reason) {
        var after=new Quantities(before.original(),before.cancelled()+("APPROVED".equals(status)?quantity:0),
                "REQUESTED".equals(status)?quantity:0);
        UUID tenant=c.tenant(),root=line.order.id();
        db.update("update customer_order set version=version+1 where tenant_id=? and id=?",tenant,root);
        db.update("update order_item set version=version+1 where tenant_id=? and id=?",tenant,line.item);
        String action="CANCELLATION_"+status;
        var changes=new HashMap<String,Object>(Map.of("orderId",root,"itemId",line.item,"quantity",quantity,
                "productionStatus",line.stage,"deliveredException",line.delivered(),"status",status,
                "orderVersion",increment(line.order.version()),"itemVersion",increment(line.version)));
        if (!status.equals("REQUESTED")) {
            changes.put("validQuantity",Map.of("before",before.valid(),"after",after.valid()));
            changes.put("version",line.delivered()?1:increment(0));
            if (!line.delivered()) changes.put("status",Map.of("before","REQUESTED","after",status));
        }
        orders.audit().record(c.audit(),tenant,"CANCELLATION_REQUEST",request,action,changes,reason);
        var row=history.entry(tenant,request,false);
        orders.events().publishEvent(Signal.item(tenant,action,root,line.item,line.destination,
                (Instant)row.get(status.equals("REQUESTED")?"requestedAt":"decidedAt")));
        return Map.of("orderId",root,"orderVersion",line.order.version()+1,"itemVersion",line.version+1,
                "validQuantity",after.valid(),"cancelledQuantity",after.cancelled(),"request",row);
    }
}

~~~

## Fonte integral — comanda-digital-backend/src/main/java/br/com/comanda/ordering/Quantities.java

SHA-256 388c55d670173046a217933ca1cbec23bf653a21d6231d36f6fe18d8184b5dfc · 3305 bytes

~~~java
package br.com.comanda.ordering;

import br.com.comanda.shared.ApiFailure;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;

public record Quantities(int original,int cancelled,int requested) {
    public Quantities {
        if (cancelled<0 || cancelled>original || requested<0 || requested>original-cancelled)
            throw new IllegalStateException("Invalid cancellation balance");
    }

    public int valid() { return original-cancelled; }

    public static ApiFailure paused() {
        return new ApiFailure(409,"CANCELLATION_PENDING","Aguarde a decisão do cancelamento.");
    }

    // Uma linha por item, mesmo quando ainda não há histórico.
    public static final String PIZZA="""
                i.item_type as "itemType",
                case when i.item_type='PIZZA' then cast(json_build_object('sizeName',i.size_name_snapshot,
                    'flavors',(select json_agg(json_build_object('name',f.flavor_name_snapshot,
                        'fractionNumerator',f.fraction_numerator,'fractionDenominator',f.fraction_denominator)
                        order by f.position) from order_item_flavor f where f.tenant_id=i.tenant_id and f.order_item_id=i.id),
                    'options',coalesce((select json_agg(json_build_object('kind',a.option_kind_snapshot,'name',a.option_name_snapshot)
                        order by a.position) from order_item_addon a where a.tenant_id=i.tenant_id and a.order_item_id=i.id),'[]'))
                    as text) end as pizza,
                """;
    public static final String JOIN="""
            cross join lateral (
              select coalesce(sum(r.quantity) filter(where r.status='APPROVED'),0)::integer cancelled,
                     coalesce(max(r.quantity) filter(where r.status='REQUESTED'),0) requested
              from cancellation_request r where r.tenant_id=i.tenant_id and r.order_item_id=i.id
              and r.status in ('APPROVED','REQUESTED')
            ) c
            cross join lateral (select i.quantity-c.cancelled as valid) q
            """;
    public static final String FIELDS="""
            q.valid as "validQuantity",c.cancelled as "cancelledQuantity",c.requested,
            """;

    public static void project(Map<String,Object> row) {
        var quantities=new Quantities((int)row.get("quantity"),(int)row.get("cancelledQuantity"),(int)row.remove("requested"));
        row.put("pendingCancellation",quantities.requested==0?null:Map.of("quantity",quantities.requested));
    }

    static Quantities read(JdbcTemplate db,UUID tenant,UUID item) {
        return db.queryForObject("select i.quantity,c.cancelled,c.requested from order_item i "+JOIN+
                " where i.tenant_id=? and i.id=?",(rs,n)->new Quantities(rs.getInt(1),rs.getInt(2),rs.getInt(3)),tenant,item);
    }

    public static void requireUnpaused(JdbcTemplate db,UUID tenant,UUID order) {
        if (db.queryForObject("""
                select exists(select from order_batch b join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                join cancellation_request r on r.tenant_id=i.tenant_id and r.order_item_id=i.id
                where b.tenant_id=? and b.order_id=? and r.status='REQUESTED')
                """,Boolean.class,tenant,order)) throw paused();
    }
}

~~~

## Fonte integral — comanda-digital-backend/src/main/java/br/com/comanda/ordering/OrderViews.java

SHA-256 feea9be9eeb3bd1996e42dc08992d28a8347a375feb46695cec3acadb016af32 · 6327 bytes

~~~java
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
public class OrderViews {
    private final NamedParameterJdbcTemplate db;
    private final tools.jackson.databind.ObjectMapper mapper;
    OrderViews(NamedParameterJdbcTemplate db,tools.jackson.databind.ObjectMapper mapper) { this.db=db; this.mapper=mapper; }

    @GetMapping("/orders/tables")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object tables(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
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
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object list(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        var page=Listing.parse(db,actor.tenantId(),query,"serviceType","status");
        String from=" from customer_order where tenant_id=:tenant and status in ('OPEN','CLOSING')"+
                page.filter("serviceType","TABLE|COUNTER","service_type")+page.filter("status","OPEN|CLOSING","status");
        return page.result("with orders as materialized (select *"+from+
                " order by opened_at,id limit :size offset :offset) "+SUMMARY+"""
                ,cast(coalesce(sum(i.unit_price_snapshot*q.valid),0.00) as text) as subtotal,bool_or(c.requested>0) as "hasPendingCancellation" from orders o
                """+TABLE+"""
                left join order_batch b on b.tenant_id=o.tenant_id and b.order_id=o.id
                left join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                """+Quantities.JOIN+"""
                group by o.id,o.number,o.status,o.version,o.opened_at,o.service_type,t.label,o.customer_label
                order by o.opened_at,o.id
                """,from);
    }

    public Map<String,Object> consumption(Account actor,String id,MultiValueMap<String,String> query) {
        StoreInput.noQuery(query);
        var page=Listing.parse(db,actor.tenantId(),query);
        page.params().put("id",StoreInput.uuid(id));
        var order=page.rows(SUMMARY+",o.table_id as \"tableId\",o.service_fee_applied as \"serviceFeeApplied\",cast(o.service_fee_percentage_snapshot as text) as \"serviceFeePercentage\",cast(coalesce(o.service_fee_amount_snapshot,0.00) as text) as \"serviceFeeAmount\" from customer_order o"+TABLE+"where o.tenant_id=:tenant and o.id=:id")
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
                """+Quantities.FIELDS+"""
                cast(i.unit_price_snapshot*q.valid as text) as "validTotalPrice",i.quantity,i.notes,i.destination_snapshot as destination,cast(i.unit_price_snapshot as text) as "unitPrice",
                cast(i.total_price_snapshot as text) as "totalPrice",i.production_status as "productionStatus",i.version
                from order_batch b join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                """+Quantities.JOIN+"""
                where b.tenant_id=:tenant and b.order_id=:id order by b.sent_at,b.id,i.id
                """);
        rows.forEach(row->row.computeIfPresent("pizza",(k,v)->mapper.readTree((String)v)));
        rows.forEach(row->row.remove("pizza",null));
        rows.forEach(Quantities::project);
        order.put("hasPendingCancellation",rows.stream().anyMatch(r->r.get("pendingCancellation")!=null));
        History.attach(page,order);
        order.put("items",rows);
        order.put("subtotal",rows.stream().map(row->new BigDecimal((String)row.get("validTotalPrice")))
                .reduce(new BigDecimal("0.00"),BigDecimal::add).toPlainString());
        return order;
    }
}

~~~

## Fonte integral — comanda-digital-backend/src/main/java/br/com/comanda/billing/Payments.java

SHA-256 9f993dd745765294db7a49bd54c9bd661ca0ebacdbefd78e38de358a63a3ef1d · 7505 bytes

~~~java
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
record Payments(Commands commands,Orders orders,Register register,org.springframework.jdbc.core.JdbcTemplate db,
                br.com.comanda.audit.Audit audit,org.springframework.context.ApplicationEventPublisher events) {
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

    record Installment(Long version,UUID shiftId,String method,String receivedAmount,Boolean applyServiceFee,
                       String expectedServiceFeePercentage,Boolean overridePendingProduction,String overrideReason) {}

    @PostMapping(value="/orders/{id}/payments",consumes="application/json")
    Object pay(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var request=commands.keys().read(http,Installment.class);
        var p=request.body();
        var legacy=new Payment(p.version,p.method,p.receivedAmount,p.overridePendingProduction,p.overrideReason);
        legacy.validate(actor.role());
        UUID target=StoreInput.uuid(id);
        if ((p.applyServiceFee==null)!=(p.expectedServiceFeePercentage==null)) throw ApiFailure.invalid("applyServiceFee");
        if (p.shiftId==null) {
            if (p.applyServiceFee!=null) throw ApiFailure.invalid("shiftId");
            if (actor.role().equals("WAITER")) throw ApiFailure.denied();
            return commands.run(actor,"CONFIRM_PAYMENT",target,new br.com.comanda.shared.Idempotency.Request<>(request.key(),legacy),
                    201,c->{throw new ApiFailure(409,"PAYMENT_CONTEXT_REQUIRED","Atualize a estação para receber.");});
        }
        if ("0.00".equals(p.receivedAmount)) throw ApiFailure.invalid("receivedAmount");
        if (p.applyServiceFee!=null) StoreInput.decimal(p.expectedServiceFeePercentage,true);
        return commands.run(actor,"CONFIRM_PAYMENT",target,request,201,c->confirm(c,target,p,actor),()->{
            if (actor.role().equals("WAITER")) register.settings(actor.tenantId()).authorize(actor);
        });
    }

    private Object confirm(Commands.Context ctx,UUID target,Installment p,Account actor) {
        UUID tenant=ctx.tenant(),id=UUID.randomUUID();
        var shift=register.find(tenant,p.shiftId," for share");
        var order=shift==null?null:orders.acquire(ctx,target,true);
        var settings=register.settings(tenant);
        settings.authorize(actor);
        if (shift==null || order==null) throw ApiFailure.missing();
        shift.requireOpen();
        Quantities.requireUnpaused(db,tenant,target);
        orders.validate(order,p.version);
        var subtotal=orders.subtotal(tenant,target);
        if (subtotal.signum()==0) throw Commands.invalidState();
        var fee=orders.fee(ctx,target);
        if (fee==null) {
            if (p.applyServiceFee==null) throw new ApiFailure(409,"SERVICE_FEE_DECISION_REQUIRED","Escolha o serviço.");
            if (settings.rate().compareTo(new BigDecimal(p.expectedServiceFeePercentage))!=0)
                throw new ApiFailure(409,"SERVICE_FEE_CHANGED","O percentual de serviço mudou.");
            fee=new Orders.ServiceFee(p.applyServiceFee,settings.rate(),
                    p.applyServiceFee?Settlement.fee(subtotal,settings.rate()):Settlement.ZERO);
        } else if (p.applyServiceFee!=null) throw new ApiFailure(409,"SERVICE_FEE_FROZEN","Serviço já definido.");
        var total=subtotal.add(fee.amount());
        var paid=db.queryForObject("""
                select coalesce(sum(applied_amount),0.00) from payment where tenant_id=? and order_id=? and status='CONFIRMED'
                """,BigDecimal.class,tenant,target);
        var received=new BigDecimal(p.receivedAmount);
        var portion=Settlement.split(total.subtract(paid),received,p.method);
        boolean end=portion.balance().signum()==0;
        var pending=end && order.table()!=null?orders.pending(ctx,target,subtotal):List.<UUID>of();
        if (p.overrideReason!=null && pending.isEmpty())
            throw new ApiFailure(409,"OVERRIDE_NOT_APPLICABLE","Não há exceção aplicável.");
        if (!pending.isEmpty() && p.overrideReason==null)
            throw new ApiFailure(409,"PRODUCTION_PENDING","Aguarde o preparo dos itens da mesa.");
        var at=register.now(shift);
        var date=settings.date(at);
        db.update("""
                insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount,
                change_amount,shift_id,confirmed_at,operational_date) values (?,?,?,?,?,?,?,?,?,?,?)
                """,id,tenant,target,ctx.actor(),p.method,received,portion.applied(),portion.change(),p.shiftId,at,date);
        if (!pending.isEmpty()) audit.record(ctx.audit(),tenant,"CUSTOMER_ORDER",target,"CLOSING_OVERRIDDEN",
                Map.of("pendingItemIds",pending,"paymentId",id),p.overrideReason);
        var changes=new HashMap<String,Object>();
        changes.putAll(Map.of("orderId",target,"shiftId",p.shiftId,"operationalDate",date,"method",p.method,
                "receivedAmount",p.receivedAmount,"appliedAmount",portion.applied().toPlainString(),
                "changeAmount",portion.change().toPlainString(),"remainingBalance",portion.balance().toPlainString()));
        changes.putAll(Map.of("serviceFeeApplied",fee.applied(),"serviceFeePercentage",fee.percentage().toPlainString(),
                "serviceFeeAmount",fee.amount().toPlainString()));
        var result=order.state(end?"CLOSED":"CLOSING",order.version()+1);
        result.putAll(changes);
        changes.put("status",Map.of("before",order.status(),"after",result.get("status")));
        changes.put("version",Map.of("before",order.version(),"after",result.get("version")));
        audit.record(ctx.audit(),tenant,"PAYMENT",id,"PAYMENT_CONFIRMED",changes);
        events.publishEvent(br.com.comanda.shared.Signal.order(tenant,"PAYMENT_CONFIRMED",target));
        orders.settle(ctx,order,fee,end,at);
        result.putAll(Map.of("paymentId",id,"confirmedAt",at.toInstant(),"paymentStatus","CONFIRMED",
                "receivedBy",ctx.actor(),"subtotal",subtotal.toPlainString(),"total",total.toPlainString(),
                "paidAmount",paid.add(portion.applied()).toPlainString()));
        return result;
    }
}

~~~

## Fonte integral — comanda-digital-backend/src/main/java/br/com/comanda/billing/Register.java

SHA-256 cd8c452e7b3b32d2557ee97d75baef258dd9185f746c1c8915fe0515aedf6e41 · 13682 bytes

~~~java
package br.com.comanda.billing;

import br.com.comanda.audit.Audit;
import br.com.comanda.identity.Account;
import br.com.comanda.ordering.Commands;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.*;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.*;
import org.springframework.web.bind.annotation.*;
import static br.com.comanda.billing.Settlement.*;

@RestController
@RequestMapping("/cash-register/shifts")
class Register {
    private final JdbcTemplate db;
    private final Commands commands;
    private final Audit audit;
    private final ApplicationEventPublisher events;

    Register(JdbcTemplate db,Commands commands,Audit audit,ApplicationEventPublisher events) {
        this.db=db;
        this.commands=commands;
        this.audit=audit;
        this.events=events;
    }

    record Settings(ZoneId zone,LocalTime cut,boolean waiter,BigDecimal rate) {
        LocalDate date(Timestamp at) { return day(at.toInstant(),zone,cut); }
        void authorize(Account actor) {
            if ("WAITER".equals(actor.role()) && !waiter) throw ApiFailure.denied();
        }
    }

    Settings settings(UUID tenant) {
        return db.queryForObject("""
                select timezone,business_day_start,allow_waiter_close_order,service_fee_percentage
                from tenant_settings s join tenant t on t.id=s.tenant_id where tenant_id=? for share of s
                """,(r,n)->new Settings(ZoneId.of(r.getString(1)),r.getObject(2,LocalTime.class),
                r.getBoolean(3),r.getBigDecimal(4)),tenant);
    }

    record Shift(UUID shiftId,String status,UUID openedBy,Instant openedAt,String openingFloat,LocalDate operationalDate,
                 UUID closedBy,Instant closedAt,long version) {
        void requireOpen() {
            if (!status.equals("OPEN")) throw new ApiFailure(409,"SHIFT_CLOSED","Turno encerrado.");
        }
    }
    record Current(Shift shift,UUID lastClosedShiftId) {}
    record Open(String openingFloat) {}
    record Move(String type,String amount,String reason) {}
    record ExpectedAmounts(String CASH,String PIX,String CREDIT_CARD,String DEBIT_CARD) {
        void validate() {
            amount("expectedTotals",CASH,29,true);
            amount("expectedTotals",PIX,29,false);
            amount("expectedTotals",CREDIT_CARD,29,false);
            amount("expectedTotals",DEBIT_CARD,29,false);
        }
        List<String> values() { return List.of(CASH,PIX,CREDIT_CARD,DEBIT_CARD); }
    }
    record CountedAmounts(String CASH,String PIX,String CREDIT_CARD,String DEBIT_CARD) {
        List<String> values() {
            for (var v:Arrays.asList(CASH,PIX,CREDIT_CARD,DEBIT_CARD)) amount("countedAmounts",v,28,false);
            return List.of(CASH,PIX,CREDIT_CARD,DEBIT_CARD);
        }
    }
    record Totals(Long paymentCount,Long movementCount,String depositAmount,String withdrawalAmount,
                  String cashAppliedAmount,ExpectedAmounts expectedAmounts) {
        void validate() {
            Commands.revision(paymentCount);
            Commands.revision(movementCount);
            amount("expectedTotals",depositAmount,29,false);
            amount("expectedTotals",withdrawalAmount,29,false);
            amount("expectedTotals",cashAppliedAmount,29,false);
            if (expectedAmounts==null) throw ApiFailure.invalid("expectedTotals");
            expectedAmounts.validate();
        }
    }
    record Close(Long version,Totals expectedTotals,CountedAmounts countedAmounts) {}
    record Line(String method,String expectedAmount,String countedAmount,String differenceAmount) {}
    record Report(Shift shift,Totals totals,List<Line> reconciliation) {}
    static final List<String> METHODS=List.of("CASH","PIX","CREDIT_CARD","DEBIT_CARD");

    Shift find(UUID tenant,UUID id,String lock) {
        String sql="select * from cash_register_shift where tenant_id=? and "+(id==null?"status='OPEN'":"id=?")+lock;
        return db.query(sql,(r,n)->new Shift(r.getObject("id",UUID.class),r.getString("status"),
                r.getObject("opened_by",UUID.class),r.getTimestamp("opened_at").toInstant(),r.getString("opening_float"),
                r.getObject("operational_date",LocalDate.class),r.getObject("closed_by",UUID.class),
                Optional.ofNullable(r.getTimestamp("closed_at")).map(Timestamp::toInstant).orElse(null),r.getLong("version")),
                id==null?new Object[]{tenant}:new Object[]{tenant,id}).stream().findFirst().orElse(null);
    }

    private Shift require(UUID tenant,UUID id,String lock) {
        var shift=find(tenant,id,lock);
        if (shift==null) throw ApiFailure.missing();
        return shift;
    }

    Timestamp now(Shift shift) {
        return db.queryForObject("select greatest(clock_timestamp(),?::timestamptz)",Timestamp.class,
                shift==null?null:Timestamp.from(shift.openedAt));
    }

    @GetMapping("/current")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Current current(@AuthenticationPrincipal Account actor,HttpServletRequest http) {
        if (http.getQueryString()!=null) throw ApiFailure.invalid("query");
        return new Current(find(actor.tenantId(),null,""),db.queryForList("""
                select id from cash_register_shift where tenant_id=? and status='CLOSED'
                order by closed_at desc,id desc limit 1
                """,UUID.class,actor.tenantId()).stream().findFirst().orElse(null));
    }

    @GetMapping("/{id}")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Report report(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        if (http.getQueryString()!=null) throw ApiFailure.invalid("query");
        UUID tenant=actor.tenantId(),target=StoreInput.uuid(id);
        var shift=require(tenant,target,"");
        var lines=db.query("""
                select method,expected_amount,counted_amount,difference_amount from shift_reconciliation
                where tenant_id=? and shift_id=? order by array_position(array['CASH','PIX','CREDIT_CARD','DEBIT_CARD'],method)
                """,(r,n)->new Line(r.getString(1),r.getString(2),r.getString(3),r.getString(4)),tenant,target);
        return new Report(shift,totals(tenant,shift,lines),lines);
    }

    private Totals totals(UUID tenant,Shift shift,List<Line> lines) {
        var sums=new HashMap<String,BigDecimal>();
        long payments=db.query("""
                select method,count(*),sum(applied_amount) from payment where tenant_id=? and shift_id=?
                and status='CONFIRMED' group by method
                """,(r,n)->{ sums.put(r.getString(1),r.getBigDecimal(3)); return r.getLong(2); },
                tenant,shift.shiftId).stream().mapToLong(Long::longValue).sum();
        long movements=db.query("""
                select type,count(*),sum(amount) from cash_register_movement where tenant_id=? and shift_id=? group by type
                """,(r,n)->{ sums.put(r.getString(1),r.getBigDecimal(3)); return r.getLong(2); },
                tenant,shift.shiftId).stream().mapToLong(Long::longValue).sum();
        var cash=sums.getOrDefault("CASH",ZERO);
        var deposit=sums.getOrDefault("DEPOSIT",ZERO);
        var withdrawal=sums.getOrDefault("WITHDRAWAL",ZERO);
        var expected=lines.isEmpty()?new ExpectedAmounts(
                checked(new BigDecimal(shift.openingFloat).add(cash).add(deposit).subtract(withdrawal)),
                checked(sums.getOrDefault("PIX",ZERO)),checked(sums.getOrDefault("CREDIT_CARD",ZERO)),
                checked(sums.getOrDefault("DEBIT_CARD",ZERO))):
                new ExpectedAmounts(lines.get(0).expectedAmount,lines.get(1).expectedAmount,
                        lines.get(2).expectedAmount,lines.get(3).expectedAmount);
        return new Totals(payments,movements,checked(deposit),checked(withdrawal),checked(cash),expected);
    }

    @PostMapping(consumes="application/json")
    Object open(@AuthenticationPrincipal Account actor,HttpServletRequest http) {
        var request=commands.keys().read(http,Open.class);
        var opening=amount("openingFloat",request.body().openingFloat,18,false);
        return commands.run(actor,"OPEN_SHIFT",null,request,201,c->{
            var settings=settings(c.tenant());
            var at=now(null);
            var date=settings.date(at);
            var id=UUID.randomUUID();
            db.update("""
                    insert into cash_register_shift(id,tenant_id,opened_by,opened_at,opening_float,operational_date)
                    values(?,?,?,?,?,?)
                    """,id,c.tenant(),c.actor(),at,opening,date);
            audit.record(c.audit(),c.tenant(),"CASH_REGISTER_SHIFT",id,"SHIFT_OPENED",
                    Map.of("openingFloat",opening.toPlainString(),"operationalDate",date,"status","OPEN","version",0));
            events.publishEvent(Signal.order(c.tenant(),"SHIFT_OPENED",null));
            return require(c.tenant(),id,"");
        });
    }

    @PostMapping(value="/{id}/movements",consumes="application/json")
    Object move(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var request=commands.keys().read(http,Move.class);
        var move=request.body();
        var value=amount("amount",move.amount,18,false);
        if (value.signum()==0) throw ApiFailure.invalid("amount");
        if (move.type==null || !move.type.matches("DEPOSIT|WITHDRAWAL") || move.reason==null)
            throw ApiFailure.invalid("request");
        StoreInput.text(move.reason,"reason",250);
        UUID target=StoreInput.uuid(id);
        return commands.run(actor,"REGISTER_MOVEMENT",target,request,201,c->{
            var shift=require(c.tenant(),target," for update");
            shift.requireOpen();
            var settings=settings(c.tenant());
            var at=now(shift);
            var date=settings.date(at);
            var movement=UUID.randomUUID();
            db.update("""
                    insert into cash_register_movement(id,tenant_id,shift_id,type,amount,reason,created_by,occurred_at,operational_date)
                    values(?,?,?,?,?,?,?,?,?)
                    """,movement,c.tenant(),target,move.type,value,move.reason,c.actor(),at,date);
            var changes=new HashMap<String,Object>(Map.of("shiftId",target,"type",move.type,"amount",move.amount,"operationalDate",date));
            audit.record(c.audit(),c.tenant(),"CASH_REGISTER_MOVEMENT",movement,
                    move.type.equals("DEPOSIT")?"CASH_DEPOSITED":"CASH_WITHDRAWN",changes,move.reason);
            events.publishEvent(Signal.order(c.tenant(),"SHIFT_MOVEMENT_RECORDED",null));
            changes.putAll(Map.of("movementId",movement,"reason",move.reason,"createdBy",c.actor(),"occurredAt",at.toInstant()));
            return changes;
        });
    }

    @PostMapping(value="/{id}/close",consumes="application/json")
    Object close(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var request=commands.keys().read(http,Close.class);
        var close=request.body();
        Commands.revision(close.version);
        if (close.expectedTotals==null || close.countedAmounts==null) throw ApiFailure.invalid("request");
        close.expectedTotals.validate();
        var counts=close.countedAmounts.values();
        UUID target=StoreInput.uuid(id);
        return commands.run(actor,"CLOSE_SHIFT",target,request,200,c->{
            var shift=require(c.tenant(),target," for update");
            shift.requireOpen();
            StoreCommands.check(shift.version,close.version);
            var totals=totals(c.tenant(),shift,List.of());
            if (!totals.equals(close.expectedTotals))
                throw new ApiFailure(409,"RECONCILIATION_CHANGED","Os lançamentos mudaram. Revise a conferência.");
            var expected=totals.expectedAmounts.values();
            var lines=new ArrayList<Line>();
            for (int i=0;i<4;i++) {
                var difference=new BigDecimal(counts.get(i)).subtract(new BigDecimal(expected.get(i)));
                lines.add(new Line(METHODS.get(i),expected.get(i),counts.get(i),checked(difference)));
            }
            db.batchUpdate("""
                    insert into shift_reconciliation(tenant_id,shift_id,method,expected_amount,counted_amount,difference_amount)
                    values(?,?,?,?,?,?)
                    """,lines.stream().map(l->new Object[]{c.tenant(),target,l.method,new BigDecimal(l.expectedAmount),
                    new BigDecimal(l.countedAmount),new BigDecimal(l.differenceAmount)}).toList());
            db.update("""
                    update cash_register_shift set status='CLOSED',version=version+1,closed_by=?,
                    closed_at=greatest(clock_timestamp(),opened_at) where tenant_id=? and id=?
                    """,c.actor(),c.tenant(),target);
            audit.record(c.audit(),c.tenant(),"CASH_REGISTER_SHIFT",target,"SHIFT_CLOSED",
                    Map.of("status",Map.of("before","OPEN","after","CLOSED"),"version",Map.of("before",0,"after",1),"reconciliation",lines));
            events.publishEvent(Signal.order(c.tenant(),"SHIFT_CLOSED",null));
            return new Report(require(c.tenant(),target,""),totals,lines);
        });
    }
}

~~~

## Fonte integral — comanda-digital-backend/src/main/java/br/com/comanda/billing/Settlement.java

SHA-256 5700db9a4aa4e85c06984d0b0439937ec63970c947276119ab9daf9c54d5632f · 1650 bytes

~~~java
package br.com.comanda.billing;

import br.com.comanda.shared.ApiFailure;
import java.math.*;
import java.time.*;

final class Settlement {
    static final BigDecimal ZERO=new BigDecimal("0.00");

    static BigDecimal amount(String field,String text,int digits,boolean signed) {
        if (text==null || text.equals("-0.00") || !text.matches((signed?"-?":"")+"(0|[1-9][0-9]{0,"+(digits-1)+"})[.][0-9]{2}"))
            throw ApiFailure.invalid(field);
        return new BigDecimal(text);
    }

    static String checked(BigDecimal value) {
        if (value.scale()!=2 || value.precision()>31)
            throw new ApiFailure(409,"ORDER_LIMIT_EXCEEDED","Valor fora do limite.");
        return value.toPlainString();
    }

    static LocalDate day(Instant at,ZoneId zone,LocalTime cut) {
        var local=at.atZone(zone);
        return local.toLocalDate().minusDays(local.toLocalTime().isBefore(cut)?1:0);
    }

    static BigDecimal fee(BigDecimal subtotal,BigDecimal rate) {
        return subtotal.multiply(rate).movePointLeft(2).setScale(2,RoundingMode.HALF_UP);
    }

    record Portion(BigDecimal applied,BigDecimal change,BigDecimal balance) {}
    static Portion split(BigDecimal balance,BigDecimal received,String method) {
        if (balance.signum()<=0 || received.signum()<=0) throw br.com.comanda.ordering.Commands.invalidState();
        if (!method.equals("CASH") && received.compareTo(balance)>0)
            throw new ApiFailure(409,"AMOUNT_EXCEEDED","O valor supera o saldo.");
        var applied=received.min(balance);
        return new Portion(applied,received.subtract(applied),balance.subtract(applied));
    }
}

~~~

## Fonte integral — comanda-digital-backend/src/main/java/br/com/comanda/identity/Security.java

SHA-256 4e53de187466de1985d1549d1f644ee9532949781c5a5ff97ed2a6fad48169de · 12877 bytes

~~~java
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
            "/orders(?:/(?:tables|categories|products|pizzas|ready-items|"+UUID_PATH+"(?:/(?:closing|reopen|cancel|batches|payments|transfers))?|items/"+
            UUID_PATH+"/(?:deliver|cancellations)))?|/cancellations(?:/"+UUID_PATH+"/decision)?|/kitchen/items(?:/"+UUID_PATH+"/advance)?");

    private static Errors.Problem operationPath(HttpServletRequest request) {
        String path=request.getRequestURI();
        if (!ORDER_PATH.matcher(path).matches()) return new Errors.Problem("NOT_FOUND","Rota desconhecida.",null);
        boolean collection=path.equals("/orders");
        boolean command=!path.equals("/cancellations") && path.matches(".*/(closing|reopen|cancel|batches|payments|advance|deliver|transfers|cancellations|decision)");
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
                        .requestMatchers(HttpMethod.GET,"/cancellations").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.POST,"/cancellations/{id}/decision").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.GET,"/orders/tables","/orders/categories","/orders/products","/orders/pizzas","/orders/ready-items")
                            .hasAnyRole("OWNER","MANAGER","WAITER")
                        .requestMatchers(HttpMethod.GET,"/orders","/orders/{id:[a-fA-F0-9-]+}")
                            .hasAnyRole("OWNER","MANAGER","WAITER","CASHIER")
                        .requestMatchers(HttpMethod.POST,"/orders","/orders/{id}/batches","/orders/{id}/cancel","/orders/items/{id}/deliver","/orders/{id}/transfers","/orders/items/{id}/cancellations")
                            .hasAnyRole("OWNER","MANAGER","WAITER")
                        .requestMatchers(HttpMethod.POST,"/orders/{id}/closing","/orders/{id}/reopen")
                            .hasAnyRole("OWNER","MANAGER","WAITER","CASHIER")
                        .requestMatchers(HttpMethod.POST,"/orders/{id}/payments").hasAnyRole("OWNER","MANAGER","CASHIER","WAITER")
                        .requestMatchers(HttpMethod.GET,"/cash-register/shifts/{id}").hasAnyRole("OWNER","MANAGER","CASHIER")
                        .requestMatchers(HttpMethod.POST,"/cash-register/shifts","/cash-register/shifts/{id}/movements",
                                "/cash-register/shifts/{id}/close").hasAnyRole("OWNER","MANAGER","CASHIER")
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
            if (path.startsWith("/cash-register/") || path.startsWith("/store/") || path.startsWith("/orders") || path.startsWith("/kitchen/") || path.startsWith("/cancellations")) res.setHeader("Cache-Control", "private, no-store");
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
                    if (path.equals("/orders") || path.startsWith("/orders/") || path.startsWith("/kitchen/") || path.startsWith("/cancellations")) {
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

~~~

## Fonte integral — comanda-digital-frontend/src/proxy.ts

SHA-256 58499d2227bd22cc4a5ebd1ab83e0c5c83de504891401f6a9051e91d97ea0122 · 1771 bytes

~~~ts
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

~~~

## Fonte integral — comanda-digital-frontend/src/operations/print.tsx

SHA-256 87727081dca4f3376bb0090d6dda551b7391534c364e177e612ea39f0cc9bfbe · 2059 bytes

~~~tsx
import { createRoot } from "react-dom/client";
import { flushSync } from "react-dom";
import type { Detail } from "./model";
import { useRef,useState,type ReactNode } from "react";
import { Button,Select } from "../components/ui";

export function Print({title,store,fresh,children,verify}:{verify?:Detail;title:string;store:string;fresh:boolean;children:ReactNode}) {
  const [error,warn]=useState("");
  const printing=useRef(false);
  const [format,setFormat]=useState("thermal-80mm");
  async function print(trigger:HTMLButtonElement) {
    if(printing.current) return;
    printing.current=true;
    warn("");
    try {
      await document.fonts?.ready;
      if(verify) {
        const res=await fetch("/api/orders/"+verify.orderId,{cache:"no-store",signal:AbortSignal.timeout(12000)});
        if(!res.ok||JSON.stringify(await res.json())!==JSON.stringify(verify)) throw new Error();
      }
      if(!trigger.isConnected || trigger.disabled) return;
      const copy=document.createElement("div");
      copy.className="paper "+format;
      document.body.append(copy);
      const root=createRoot(copy);
      flushSync(()=>root.render(<><h1>{store}</h1><h2>{title}{title==="Pré-conta"?" · Não fiscal":""}</h2>
        <time>Emissão · {new Date().toLocaleString("pt-BR")}</time>{children}</>));
      try { window.print(); }
      finally { root.unmount(); copy.remove(); trigger.focus({preventScroll:true}); }
    } catch { warn("Atualize e confira a comanda antes de imprimir."); }
    finally { printing.current=false; }
  }
  return <>
    {error&&<p role="alert">{error}</p>}
    <div className="row">
      <Select aria-label="Formato de impressão" value={format} onChange={e=>setFormat(e.target.value)}>
        <option value="thermal-80mm">Bobina 80 mm</option><option value="a4-doc">A4</option>
      </Select>
      <Button disabled={!fresh} onClick={e=>print(e.currentTarget)}>Imprimir {title.toLowerCase()}</Button>
    </div>
    <small>Confira papel e margens no diálogo e desative os cabeçalhos do navegador.</small>
  </>;
}

~~~

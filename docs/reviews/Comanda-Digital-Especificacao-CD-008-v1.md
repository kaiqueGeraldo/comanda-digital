# Prompt para revisão externa da especificação CD-008 · v1 · 29/12/2026

Atue como Tech Lead independente de Java 21, Spring Boot 4, PostgreSQL 17 e Next.js 16. Responda em pt-BR. Avalie se a proposta CD-008 está pronta para implementação sobre CD-007, base local 0a15e21. A autorização desta rodada abrange exclusivamente a especificação CD-008 e este pacote. O limite anterior de AGENTS.md permanece reproduzido como contexto. Não implemente código, migrations ou slices futuros.

## Escopo e decisões fechadas

Revise transferência integral de TABLE OPEN, cancelamento por quantidade sem sobrescrever snapshots, pausa da linha inteira, decisão gerencial, exceção direta motivada em DELIVERED, bloqueio de toda parcela durante pendência e impedimento de cancelamento após pagamento. Considere fixos o tenant por unidade, os perfis, a réplica única online, V1–V6 imutáveis, o histórico preservado, o SSE pós-commit e a ausência de estorno, split e relatórios. As mudanças explícitas de CD-008 prevalecem sobre a descrição das etapas anteriores. Questione a consistência e os riscos das escolhas propostas sem ampliar o produto.

## Pontos de investigação

1. Tente refutar a ordem de locks com interleavings concretos, inclusive FKs, índices parciais, origem desatualizada, READ COMMITTED, preparo, preferências, turno e replay. Confira quais garantias dependem do serviço.
2. Refaça as contas com rejeições, aprovações sucessivas, duas pendências, pizza, subtotal zero, teto, taxa e pagamento parcial. Procure divergências entre DTO, impressão, caixa e filas.
3. Verifique contratos, revisões, RBAC, isolamento, autorização de replay, exposição de motivos, reconciliação e bloqueio no instante do aviso. Examine acessibilidade, consultas e testes de aceitação.
4. Avalie as questões abertas de volume, contenção e retenção. Separe decisões realmente bloqueantes de medições futuras. Indique evidências ausentes que dependam da implementação ou de testes reais.

## Formato da resposta

Comece pelo parecer **aprovar**, **aprovar com ressalvas** ou **revisar antes de implementar**. Ordene os achados por gravidade crítica, alta, média ou baixa. Para cada um informe ID, arquivo e seção, evidência textual, cenário reproduzível, impacto, recomendação mínima e teste que comprova a correção. Distinga falha demonstrada de hipótese. Termine com riscos residuais e questões abertas. Se não houver bloqueios, declare isso explicitamente. Não presuma execução de testes.

---

## Fonte integral — docs/slices/CD-008.md

SHA-256 87066547352d35e810480d9b938d06a84285ba2c7ace49d053c8e7bb9b73d351 · 39188 bytes

# CD-008 — Transferência de mesa e cancelamento por quantidade

**v1 em revisão. Apenas especificação.** Base local `0a15e21`. Este documento define mudanças sobre CD-004 a CD-007. Os contratos não mencionados continuam vigentes. A implementação e a execução da V7 aguardam autorização.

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

## Persistência planejada

Somente na implementação criar `V7__transfers_and_cancellations.sql`. Flyway incremental sobre PostgreSQL 17, V1–V6 imutáveis, Hibernate em validate. Nenhum recálculo, preenchimento ou descarte de linhas anteriores. Histórico vazio implica zero cancelado. Preservar triggers V5/V6, inclusive `protect_order_history()` e congelamento do serviço.

Ambas as tabelas têm id uuid PK gerado no servidor, tenant_id uuid NOT NULL REFERENCES tenant(id) e UNIQUE (tenant_id, id). Demais IDs e autores uuid, instantes timestamptz finitos obtidos no banco após as esperas. Tudo NOT NULL salvo indicação. Cada referência local X → P significa FOREIGN KEY (tenant_id, X) REFERENCES P(tenant_id, id), imediata, sem cascata. Todo autor referencia user_account, inclusive decided_by quando presente. Sem DELETE físico ou TRUNCATE.

### table_transfer

- order_id → customer_order, from_table_id e to_table_id → dining_table, CHECK (from_table_id <> to_table_id), transferred_by, transferred_at. Guardar também from_label e to_label varchar(50) não brancos lidos sob lock para sobreviver a renomeações. reason varchar(250) nullable. A origem, o destino e o ator já explicam a movimentação usual, por isso o motivo é opcional.
- Guardar order_version bigint positiva após a troca, UNIQUE (tenant_id, order_id, order_version). Ordenar por essa revisão mesmo com relógio regressivo. Trigger imutável BEFORE UPDATE OR DELETE OR TRUNCATE FOR EACH STATEMENT.

### cancellation_request

order_item_id → order_item. A cadeia composta imutável item → order_batch → customer_order determina uma única comanda. Não duplicar order_id. Resolver e conferir a cadeia inteira pelo tenant em toda mutação. quantity integer CHECK entre 1 e 999, reason varchar(250), status text, delivered_exception boolean, requested_by, requested_at, decided_by e decided_at anuláveis, decision_reason varchar(250) anulável, version bigint. Para todos os motivos presentes exigir 1–250 caracteres, rejeitar brancos no serviço e CHECK de texto não branco no banco.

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

Caminhos Spring abaixo. No Next.js acrescentar /api. Spring Security nega por padrão, valida sessão, troca obrigatória e papel da rota antes do corpo. Tenant, conta e correlação do servidor. BFF com cd_session HttpOnly, SameSite=Lax, Path=/ e Secure em produção, Bearer somente no servidor, Origin único e exatamente APP_ORIGIN nas mutações. Permitir só métodos, rotas, parâmetros, cabeçalhos e projeções declarados. Sem redirecionamento upstream. Cache-Control: private, no-store inclusive em erros. Limpar cookie apenas em 401 de sessão.

POST sem query, um Idempotency-Key UUID v4 variante RFC em formato 8-4-4-4-12. Verificar versão e variante explicitamente nas duas camadas para as novas operações, pois Idempotency.read atual só confere formato. Manter compatibilidade das antigas. application/json UTF-8, até 128 KiB reais em ambas, inclusive sem Content-Length. Objeto fechado, sem nulos de entrada, campos extras, duplicatas, coerção, frações, expoentes ou tokens residuais. BFF valida o observável e encaminha texto original. Spring arbitra sintaxe, duplicatas e léxico com StrictJson e records validados.

IDs UUID canônicos, revisões inteiras 0–9007199254740991, quantity inteira 1–999, enums exatos, booleano literal. Motivos sem controles, remover espaços externos antes de validar 1–250 pontos de código, calcular hash e persistir. Rótulos esperados exatos, 1–50 caracteres. Instantes UTC ISO 8601, valores strings decimais não negativas com duas casas, number string de nove dígitos. Campos obrigatórios salvo ? na entrada. Na resposta manter chaves anuláveis com null.

### Comandos e respostas exatas

| POST | Acesso e operação | Corpo na ordem canônica | Resposta |
| --- | --- | --- | --- |
| /orders/{orderId}/transfers | S · TRANSFER_TABLE | version, fromTableId, toTableId, expectedFromLabel, expectedToLabel, reason? | 201 Transfer |
| /orders/items/{itemId}/cancellations | S · REQUEST_CANCELLATION | orderId, orderVersion, itemVersion, quantity, reason, deliveredException | 201 Result |
| /cancellations/{requestId}/decision | G · DECIDE_CANCELLATION | orderId, itemId, orderVersion, itemVersion, version, decision, decisionReason? | 200 Result |

version de transferência é da comanda, de decisão é da solicitação. deliveredException=true exige G antes da reserva e do replay. Exigir true somente para DELIVERED, false nos demais. decision = APPROVE sem decisionReason ou REJECT com decisionReason. Decidir por requestId e conferir itemId e orderId, jamais escolher a pendência atual por aproximação.

| Projeção | Campos exatos |
| --- | --- |
| Transfer | transferId, orderId, orderVersion, fromTableId, fromLabel, toTableId, toLabel, transferredBy, transferredAt, reason anulável |
| Request | requestId, itemId, quantity, reason, status, deliveredException, requestedBy, requestedAt, decidedBy, decidedAt, decisionReason, version, com nulidades da V7 |
| Result | orderId, orderVersion, itemVersion, validQuantity, cancelledQuantity, request (Request) |
| Pending | quantity |
| PanelRow | orderId, number, serviceType, tableLabel, customerLabel, orderVersion, itemVersion, productName, productionStatus, quantity, validQuantity, cancelledQuantity, request (Request) |

Autores são UUIDs. Em Result e Transfer devolver revisões resultantes. Em PanelRow usar identificação atual com rótulo inaplicável nulo, quantity original, estágio e revisões atuais. O histórico da decisão reside em Request.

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
2. WAITER sobre DELIVERED recebe 403 FORBIDDEN mesmo enviando false. Estado final dá INVALID_TRANSITION. Pagamento confirmado em ativa dá ORDER_HAS_PAYMENTS. Decisão sobre terminal ou exceção incompatível com estágio dá INVALID_TRANSITION. Nova solicitação sobre pendência dá CANCELLATION_PENDING.
3. Em avanço, entrega e pagamento autorizado com turno válido, priorizar CANCELLATION_PENDING sobre revisão defasada e override de produção. Depois da pausa, zero válido dá INVALID_TRANSITION em produção. Para as demais guardas aplicar STALE_VERSION antes de executar a transição e INVALID_TRANSITION para estágio ou consumo incompatível, inclusive quantidade acima da válida. Manter erros de turno e autorização CD-007. Reler e exigir confirmação renovada em conflito.

## Concorrência e ausência de ciclos

Uma transação curta READ COMMITTED por comando. Ordem comum tenant FOR SHARE ativo → user_account do ator FOR SHARE revalidado → reserva única em idempotency_record quando aplicável. Gestão de equipe mantém contas em ordem de UUID. A seguir, pular recursos dispensáveis sem voltar. UPDATE e SHARE abaixo indicam locks de linha. Usar ORDER BY id do PostgreSQL em conjuntos, nunca a ordenação assinada de UUID do Java.

| Caminho | Depois da reserva |
| --- | --- |
| TRANSFER_TABLE | Ler origem sem lock pela unidade e comanda. Travar as duas dining_table em UUID crescente FOR UPDATE, depois customer_order FOR UPDATE |
| REQUEST_CANCELLATION e DECIDE_CANCELLATION | customer_order UPDATE → order_item UPDATE da cadeia → na decisão, cancellation_request UPDATE por ID. Exceção segue a mesma ordem sem terceira linha existente |
| ADVANCE_ITEM e DELIVER_ITEM | Apenas order_item FOR UPDATE como lock de negócio |
| OPEN_ORDER e gestão de mesa | Mesa UPDATE antes de inserir TABLE ou conferir ocupação para desativar. COUNTER dispensa mesa |
| Conta, reabertura e encerramento vazio | Mesa se aplicável → raiz UPDATE |
| CONFIRM_PAYMENT | Turno SHARE → mesa se aplicável → raiz UPDATE → tenant_settings SHARE → somente na quitação TABLE itens UPDATE em UUID crescente |
| SEND_BATCH | Raiz UPDATE sem mesa → preferência SHARE se pizza → produtos, categorias, variações, tamanhos, sabores, opções e grades na ordem estável CD-006 → novos filhos |
| Movimento e fechamento de turno | Turno UPDATE, sem mesa, raiz ou item. Abertura disputa unicidade de turno, sem adquirir comanda |

**Leituras após espera.** Usar nova instrução após o lock para observar commits concorrentes. Na transferência comparar novamente origem lida, fromTableId, rótulos, revisão e estado sob raiz. Conferir ocupação do destino por EXISTS sem travar outra raiz. Não chamar Orders.acquire com includeTable=true depois de travar o par se isso puder descobrir terceira mesa. Nos demais fluxos que usam Orders.acquire(..., true), manter a comparação entre table_id preliminar e o travado. Se mudou, abortar integralmente com INVALID_TRANSITION, sem tentar travar a nova mesa sob raiz. Se houve ida e volta, a revisão detecta. Envio e cancelamento dispensam mesa e validam revisão. Nenhuma tentativa interna inversa.

**Pausa e cobrança.** Em Items.advance substituir a dependência exclusiva do UPDATE condicional atual por lock explícito seguido de nova consulta de pendência e soma. Manter atualização condicional por estágio e revisão. Não confiar em subconsulta no mesmo snapshot que esperou. Avanço vencedor muda versão e impede pedido antigo. Solicitação vencedora pausa inclusive entrega. Após rejeição um avanço enviado antes da pausa fica obsoleto. Em cancelamento conferir pagamentos após raiz e reler estágio, pedidos e somas após item. Em Payments.confirm, após autorização e estabilização do turno e raiz, consultar pendências antes de validar versão da parcela. Se pagamento vence, o cancelamento vê parcela ou estado final. Se aprovação vence, a parcela antiga fica obsoleta. Pagamento não precisa travar solicitações. Para quitação travar itens por ID em consulta sem GROUP BY e projetar quantidades em nova instrução sob os locks. Não manter locks durante rede, SSE, impressão ou confirmação humana.

**Prova para os caminhos da aplicação.** Uma espera circular precisaria de retorno a recurso anterior ou inversão entre pares do mesmo nível.

- A reserva concorrente espera antes dos recursos de negócio e seu titular não pede outra chave. Replay termina ali, salvo preferência do garçom no pagamento, sem retorno. Desativação espera a unidade antes das contas. Edição de preferência não adquire outros recursos depois dela. Catálogo não volta à venda. Fechamento de turno não pede raiz. Preparo encerra no item. Decisão encerra na solicitação. A raiz serializa pagamentos, envios, transferências e cancelamentos da mesma comanda.
- Duas transferências com interseção seguem a mesma ordem total, inclusive A→B contra B→A. Nenhuma troca de ocupantes é permitida. Abertura, troca e liberação disputam a mesa antes de alterar a associação. Assim, quando a unicidade parcial uq_active_table_order é verificada, o escritor da mesma vaga já terminou ou é a própria transação. Atualizações apenas de versão não mudam a chave ou a participação no índice. A unicidade de REQUESTED é disputada sob o mesmo item. Mapear 23505 apenas pelos índices conhecidos para TABLE_IN_USE e CANCELLATION_PENDING após rollback.
- Os KEY SHARE implícitos das FKs novas recaem em unidade e ator já estabilizados, nas duas mesas e raiz já próprias na transferência (inclusive FK da atualização de table_id), ou no item já travado na solicitação. Na decisão apenas o novo autor muda entre as FKs. Não rebuscar solicitante sob lock. Incrementos isolados de versão preservam vínculos e chaves referenciadas. Produção altera apenas estágio, versão, instante e autor já protegido. Pagamento referencia turno, raiz e ator estabilizados. Lote usa raiz, catálogo estabilizado e filhos próprios. Triggers de histórico não buscam pais adicionais. Auditoria não trava alvo de negócio. Assim nenhuma dessas dependências fecha o caminho de volta.
- A prova cobre esse protocolo e pressupõe IDs novos distintos. SQL externo, DDL e futuros escritores exigem nova análise. Esperas longas ainda podem reter mesa e turno. Medir com transações reais no aceite.

## Idempotência, autoria e tempo real

**Intenção.** Reutilizar Commands.run e Idempotency.Payload. SHA-256 dos bytes JSON UTF-8 compactos do record na ordem operation, target (único UUID do caminho), body tipado na ordem da tabela, UUIDs em minúsculas, números inteiros decimais, motivos normalizados e opcionais omitidos representados internamente por null. Incluir todos os IDs, expectativas, versões, quantidade, modo e decisão enviados. Excluir identidade, chave, correlação e dados relidos. Fixar vetores sem mudar os hashes e respostas antigos.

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

## Critérios de aceite da implementação futura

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


---

## Fonte integral — AGENTS.md

SHA-256 53ce3247375ea821f3e49c4d92d15b85a7b4b579fcde67addcb8b6de85913b54 · 3427 bytes

# Comanda Digital

Sistema web para atendimento em restaurantes. Cada unidade é um tenant. Para decisões vigentes, consulte [arquitetura](docs/ARCHITECTURE.md), [domínio](docs/DOMAIN_AND_RULES.md) e [roadmap](docs/SLICES.md).

## Revisão externa

- Em cada entrega para revisão de arquitetura, especificação, implementação ou análise técnica, gerar um Markdown consolidado em `docs/reviews/` e fornecer o link direto no chat. Usar nome descritivo com o slice ou tema e distinguir novas versões.
- Abrir o arquivo com um prompt em pt-BR pronto para a outra IA. Indicar objetivo, escopo, decisões fechadas, questões em aberto e formato da resposta. Solicitar achados por gravidade, evidências, impacto, recomendações e parecer.
- Separar o prompt do material com uma linha horizontal. Preservar o texto original dos documentos incluídos e verificar a integridade. Não incluir outros pacotes de revisão na consolidação. Os arquivos em `docs/reviews/` representam o material da data da entrega.

## Limites de trabalho

- Implementação autorizada apenas para a [especificação CD-007](docs/slices/CD-007.md). Não criar ADRs ou specs futuras nesta etapa.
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


---

## Fonte integral — docs/DESIGN_SYSTEM.md

SHA-256 6cd3d53ce90885d3ff829d76d1bb5de4540a13b3db6a90868f9fcb088f7ee146 · 6795 bytes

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

## Dados e verificação

No [CD-005](slices/CD-005.md), as projeções operacionais reconciliam via REST ao abrir o SSE e ao receber sinais relevantes. Consultar a cada cinco segundos em aba visível apenas em contingência. Na cozinha, oferecer som opcional por gesto explícito e marcar chegadas ao vivo com borda e texto Novo por dez segundos. Usar uma leitura em voo por visão, descartar respostas antigas e preservar foco e edição. O horário agregado usa a leitura válida mais antiga entre as visões operacionais carregadas. Erros locais oferecem nova tentativa. Reservar foco automático para erros de comando e pendências. Nunca anunciar toda a lista a cada ciclo.

O catálogo carrega produtos e categorias em páginas de 100 ao abrir e atualizar. Agrupar por categoria em memória custa O(P + C) para P produtos e C categorias. A busca local evita uma requisição por tecla. A sacola revalida até 50 linhas com uma consulta por tipo de produto presente. O caixa carrega todas as páginas de ativos para buscar localmente. Esse custo cresce com o volume ativo a cada ciclo e a paginação pode mudar entre leituras. Medir o volume antes de ampliar o uso.

Conferir em 360, 820 e 1280 px com textos extensos, teclado, Escape e retorno de foco. Exercitar rede interrompida, reconfirmação de preço, mudança de revisão e retomada após recarga. Preservar o bloqueio de confirmação desatualizada. Executar lint, tipos, Vitest, build e a jornada Playwright do repositório.


---

## Fonte integral — docs/ARCHITECTURE.md

SHA-256 5719febc00412176a3fe2746fb45cd4f6fbd31dd53230e16ab40a24a6559bea5 · 11287 bytes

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

O detalhe combina quatro consultas em REPEATABLE READ. O saldo deriva das linhas e parcelas, sem contador compartilhado no turno. Essa escolha permite pagamentos de comandas distintas em paralelo, com custo acumulado quadrático no número de parcelas se a mesma comanda receber muitas vezes. A conferência percorre os lançamentos de um turno. Medir contenção antes de introduzir totais materializados. Sinais financeiros pós-commit invalidam as leituras autorizadas sem transportar valores. Consultar [CD-007](slices/CD-007.md).

## Execução e deploy

Localmente, `iniciar.ps1` prepara API e PostgreSQL via Docker Compose e inicia Next.js pelo npm. Em produção, frontend e BFF na Vercel, API em contêiner no Railway e PostgreSQL em rede privada. Apenas o stream longo vai diretamente do navegador à API. Validar CORS, expiração, buffering e reconexão no ambiente real antes do piloto. Segredos por ambiente. CI executa testes e builds antes de qualquer publicação.


---

## Fonte integral — docs/DOMAIN_AND_RULES.md

SHA-256 9b0e1604703d7ae640b2450dddcde16576741e05789ae292b3165658c700aee1 · 12147 bytes

# Domínio e regras do v1

## Limite operacional até o CD-007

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


---

## Fonte integral — docs/SLICES.md

SHA-256 fc5f11d3c5eb2ca60b5d7997b72b8b891c6477489c814230c97e01edb18ed156 · 2318 bytes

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
| CD-008 | Transferir mesa, cancelar quantidades, pausar preparo, aprovar ou rejeitar, auditar exceções e validar bloqueios financeiros |
| CD-009 | Conferir vendas, recebimentos, turnos, produtos e histórico por período operacional, inclusive após meia-noite |
| CD-010 | Homologar turno realista com concorrência, isolamento, queda de rede, recuperação, backup/restauração e testes em dispositivos da loja |

## Limite da demonstração

O pagamento único sem turno do CD-004 permanece identificável no histórico. A V6 do CD-007 verifica a correspondência com o subtotal e exige turno e data operacional nos pagamentos novos. As conferências excluem os pagamentos anteriores à V6.

A emissão de alertas após commit começa em CD-005. A autoria e a auditoria de cada ação entram junto com o respectivo fluxo.


---

## Fonte integral — docs/slices/CD-004.md

SHA-256 d782a2c7629e1e07a3e56315dedcc1f8b043e4ebf7e3db1f7a18a01e6101eb15 · 37841 bytes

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


---

## Fonte integral — docs/slices/CD-005.md

SHA-256 1799b488fa84f5b5c1b37c018fdd40b85d596978abbcc4da66f169b0eee95228 · 29838 bytes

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


---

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


---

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


---

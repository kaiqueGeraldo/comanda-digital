# Revisão externa da especificação CD-004 — v1

Atue como revisor técnico independente. Avalie se a primeira demonstração ponta a ponta da Comanda Digital está pronta para implementação. Examine a proposta CD-004 à luz dos cinco documentos de referência. A autorização pontual do usuário permite especificar CD-004 e consolidar esta revisão apesar do limite anterior em AGENTS.md. Não implemente, não escreva migration ou ADR e não detalhe slices posteriores.

**Decisões fechadas.** Monólito modular online em réplica única, PostgreSQL 17, unidade como tenant, ADMIN sem operação, catálogo simples do CD-003, preços congelados no envio, produção sobre os itens originais, polling, auditoria atômica, idempotência persistida e um pagamento manual integral sem turno. Balcão admite quitação antecipada. Mesa com preparo incompleto exige exceção explícita e motivada de OWNER ou MANAGER. Preservar os limites do roadmap. O usuário informa CI verde para CD-003 com patch. Os critérios do CD-004 são futuros.

**Questões em aberto.** Os perfis de encerramento vazio, solicitação de conta e reabertura são adequados? A recuperação por aba e os limites propostos atendem à demonstração? Examine a retenção de replay e a evolução do pagamento sem turno sem antecipar implementação. Procure contraexemplos de cobrança duplicada, preço desatualizado, inversão de locks com CD-003, vazamento entre lojas ou para KITCHEN, perda de pedido após quitação e reutilização da mesa. Verifique viabilidade das constraints, custo do polling, acessibilidade em 360 px, 403 antes do streaming e suficiência das provas de concorrência.

**Resposta em pt-BR.** Ordene os achados por gravidade crítica, alta, média e baixa. Para cada achado indique arquivo e seção, evidência textual, cenário concreto, impacto, recomendação mínima e teste de aceite. Distinga defeitos bloqueantes, decisões de produto e riscos residuais. Declare lacunas de evidência e encerre com parecer de aprovação, aprovação com ressalvas ou revisão necessária. Não presuma testes executados nem exija funcionalidades adiadas.

Material de 28/12/2026. Os seis arquivos seguem integralmente, com caminhos relativos à origem.

---

## Arquivo original — docs/slices/CD-004.md

# CD-004 — Primeiro atendimento ponta a ponta

**Estado — proposta para revisão, somente especificação.** A autorização pontual cobre este documento e seu pacote de revisão. Implementação e migration dependem de autorização posterior. Base de referência em [AGENTS.md](../../AGENTS.md), [arquitetura](../ARCHITECTURE.md), [domínio](../DOMAIN_AND_RULES.md), [roadmap](../SLICES.md) e [CD-003](CD-003.md), concluído com patch e CI verde conforme informado pela equipe.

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

## Persistência prevista em V4

Planejar `V4__ordering_and_basic_checkout.sql` incremental em PostgreSQL 17, Hibernate em `validate`. Manter V1–V3 e dados existentes. Sem seed ou eventos retroativos. Nas cinco tabelas novas usar `id uuid` PK de servidor, `tenant_id uuid NOT NULL` FK para tenant, UNIQUE `(tenant_id, id)`. Todas as referências locais abaixo usam FK composta iniciada por tenant_id, inclusive autores para user_account. Sem cascata de exclusão. Campos obrigatórios salvo exceções explícitas. Instantes timestamptz do servidor, revisões `version bigint` inicialmente zero com CHECK não negativo, enums textuais com CHECK fechado.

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

## Estados e regras

| Origem | Ação e condição | Resultado |
| --- | --- | --- |
| Sem comanda | S abre mesa ativa livre ou identifica balcão | OPEN |
| OPEN | S ou C solicita conta | CLOSING, sem novos lotes. Permitir mesmo vazia |
| CLOSING | S ou C reabre sem pagamento | OPEN |
| OPEN | S envia lote válido | OPEN, revisão incrementada |
| OPEN ou CLOSING | G encerra vazia com motivo, sem itens nem pagamentos | CANCELLED |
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
| `/orders/products` | S | `categoryId` opcional local. Somente disponíveis por nome com id, categoryId, name, destination, price |
| `/orders` | S, C | `serviceType` TABLE ou COUNTER e `status` OPEN ou CLOSING opcionais. Resumos ativos por openedAt |
| `/orders/{orderId}` | S, C | Sem query. Resumo inclusive final com items por sentAt, batchId e itemId. Cada linha traz batchId, sentAt, itemId, productName, quantity, notes, destination, unitPrice, totalPrice, productionStatus e version do item |
| `/kitchen/items` | K | `destination` KITCHEN ou BAR. Cartões em preparo por sentAt, itemId |
| `/orders/ready-items` | S | Cartões prontos por readyAt, itemId, inclusive após pagamento |

### Comandos

Todos os POST abaixo exigem **Idempotency-Key** única no cabeçalho, UUID v4 canônico gerado pelo cliente por intenção. O nome da operação identifica a rota lógica, independente do ID. `version` é da comanda salvo nas duas últimas linhas. Resposta de estado contém `orderId, number, status, version` resultantes.

| Método e caminho | Grupo e operação | Corpo JSON | Sucesso |
| --- | --- | --- | --- |
| POST `/orders` | S · OPEN_ORDER | serviceType e exatamente tableId para TABLE ou customerLabel para COUNTER | 201 estado |
| POST `/orders/{orderId}/batches` | S · SEND_BATCH | version e items com 1–50 objetos de productId, quantity inteira 1–999, expectedUnitPrice e notes opcional | 201 estado mais batchId, sentAt, subtotal e itemIds na ordem enviada |
| POST `/orders/{orderId}/closing` | S, C · REQUEST_BILL | version | 200 estado |
| POST `/orders/{orderId}/reopen` | S, C · REOPEN_ORDER | version | 200 estado |
| POST `/orders/{orderId}/cancel` | G · CANCEL_EMPTY_ORDER | version, reason | 200 estado |
| POST `/orders/{orderId}/payments` | C · CONFIRM_PAYMENT | version, method, receivedAmount. Somente G pode acrescentar overridePendingProduction=true junto com overrideReason | 201 estado mais paymentId, paymentStatus, method, receivedAmount, appliedAmount, changeAmount, confirmedAt |
| POST `/kitchen/items/{itemId}/advance` | K · ADVANCE_ITEM | version, productionStatus de destino IN_PROGRESS ou READY | 200 itemId, productionStatus, version, changedAt |
| POST `/orders/items/{itemId}/deliver` | S · DELIVER_ITEM | version | 200 itemId, productionStatus, version, changedAt |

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
2. Reservar **uma** chave antes dos locks de negócio, com inserção que ignora somente conflito da unicidade de idempotência. Hash sobre operação, alvo canônico (coleção na abertura, UUID do caminho nos demais casos) e DTO validado serializado em ordem fixa de campos, UUIDs normalizados e arrays na ordem recebida, incluindo revisão, preços esperados, observações e motivo. Não incluir token ou correlação. Se houver disputa, aguardar definição. Após commit alheio, ler registro em nova instrução, comparar hash e devolver status HTTP e corpo originais se autorizado e idêntico, mesmo após avanço de revisão ou fechamento. Divergência dá 409. Após rollback alheio, adquirir a reserva e executar normalmente. Sem segundo evento ou recálculo em replay. Não entregar resultado incompleto.
3. `dining_table FOR UPDATE` para abrir TABLE, desativar ou mudar estado da comanda de mesa, inclusive quitar e cancelar. Para alvo por comanda, descobrir table_id por leitura local sem lock e reconferir vínculo ao travar a comanda. Na abertura reler atividade e consultar ocupação após obter a mesa. Índice parcial como segunda defesa. Traduzir colisão de uq_active_table_order após rollback em TABLE_IN_USE. COUNTER dispensa mesa.
4. `customer_order FOR UPDATE` para todo comando sobre comanda existente, inclusive envio. Envio não precisa da mesa e nunca tenta travá-la depois. Abertura insere nova raiz. Conferir versão após espera. Serializar subtotal, inserção de lotes e pagamento pela raiz. Cancelamento vazio verifica inexistência de linhas e pagamentos. Não usar só a leitura prévia do caixa.
5. No envio, travar em conjuntos `product FOR SHARE` → `category FOR SHARE` → `product_variant FOR SHARE`, cada conjunto por UUID crescente, sem intercalar produtos e categorias. Reler vínculos e preço estabilizados conforme CD-003. Em quitação, estabilizar os `order_item` da comanda em ordem de UUID com FOR UPDATE somente dos itens, recalcular total e pendências depois da espera. Para preparo e entrega basta o lock do próprio item. Atualização condicional por tenant, ID, revisão e origem esperada, sem voltar à comanda. Zero linhas exige distinguir ausência, revisão vencida e transição inválida.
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

- **Salão, primeiro em 360 px.** Mapa em cartões ou lista com “Todas”, “Livres”, “Ocupadas”, “Fechando” e aba “Balcão”. Abrir mesa livre com confirmação ou informar “Nome ou senha de retirada”. Exibir número da comanda, situação, consumo e ações permitidas. Selecionar categoria e produto, ajustar quantidade e observação por linha, revisar total estimado, enviar e solicitar conta ou reabrir. Listas paginadas precisam alcançar a última opção. Para G, “Encerrar sem consumo” com identificação, motivo e confirmação em ambos os tipos.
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

## Critérios de aceite para a implementação futura

Usar PostgreSQL 17 real via Testcontainers com Flyway, Hibernate e Spring Security. Coordenar corridas com transações independentes e barreiras observáveis, verificar commit em terceira conexão e repetir nas duas ordens relevantes. Não usar sleeps como prova de concorrência.

| ID | Prova e resultado esperado |
| --- | --- |
| 01 | Migrar do zero e de V3 populada, reiniciar com validate e preservar equipe, catálogo e auditoria. SQL direto rejeita tenant nulo, referências cruzadas inclusive autor e par produto/variação incoerente, tipo/mesa/rótulo incompatíveis, duas ativas na mesma mesa, snapshots alterados, estágio sem instantes, total inválido e segundo pagamento |
| 02 | Parametrizar todos os pares em Spring e BFF para os seis perfis. Confirmar 401, troca pendente, 403 por grupo e por override, 404 A↔B em IDs e filtros com chave nova, isolamento de listas, contagens e replay. ADMIN sem operação e WAITER sem pagamento mesmo com configuração ligada. Manter gestão protegida |
| 03 | Testar origem, mídia, excesso de tamanho, chave ausente, duplicada ou inválida, JSON residual, duplicatas inclusive nas linhas, preço numérico ou escala extra, revisão fracionária, tenant e total injetados, query repetida, cookies, no-store, erros sanitizados e preservação da chave pelo BFF |
| 04 | Duas aberturas TABLE com chaves diferentes dão um 201 e um 409. Abertura contra desativação nunca deixa mesa inativa ocupada. PATCH falha em OPEN e CLOSING, funciona após liberação. Conferir mapa, solicitação, bloqueio de lote, reabertura e cancelamento motivado por G nos dois estados e tipos. Negar cancelamento com consumo |
| 05 | Enviar 1 e 50 linhas, produtos repetidos com notas distintas e destinos diferentes. Rejeitar 0 e 51 linhas, quantidades 0 e 1000. Testar 0.01, preço máximo × 999, limite acumulado e centavos exatos. Disputar envio com edição de preço e desativação de produto ou categoria. Ou snapshot anterior íntegro ou recusa integral. Confirmar novo preço e preservar histórico após edição |
| 06 | Para cada POST repetir em paralelo e após perda de resposta, inclusive depois de fechar. Mesmo status, IDs e corpo, um único efeito. Mesma chave com outro alvo, ordem de linhas, revisão, valor ou motivo dá 409. Verificar independência por ator, operação e loja. Forçar rollback e reutilizar chave. Revogar sessão durante espera e retirar privilégio de exceção antes de replay. Nenhuma resposta protegida indevida |
| 07 | Dois operadores no mesmo estágio geram um sucesso e um 409. Testar saltos, regressões e entrega duplicada. Conferir filtro, ordenação, instante e autor reais, ausência de informação financeira no KDS em rede e tela. READY sai da fila e aparece em Prontos, DELIVERED desaparece |
| 08 | Executar demonstração da mesa de R$ 30,00. Recusar em PENDING e IN_PROGRESS. Quitar em READY sem exigir entrega. Repetir com exceção de G, rejeitar motivo vazio e exceção desnecessária. Reocupar a mesa e concluir itens antigos pelo número correto. Conferir liberação imediata e eventos correlacionados |
| 09 | Abrir dois balcões B12. Quitar um antes do preparo, verificar CLOSED fora do caixa e ainda presente no KDS. Avançar até entrega sem afetar o outro. Testar quatro métodos, valor menor, maior, zero, vazio, sem taxa com preferência ativa e troco sempre zero |
| 10 | Disputar pagamento com outro pagamento de chave distinta, envio, reabertura e último avanço a READY. Nunca cobrar subtotal antigo após lote vencedor, aceitar lote após fechamento ou duplicar receita. Disputar cancelamento vazio com envio. Verificar progresso de comandas independentes, inclusive em outra loja, e ausência de ciclos nas corridas |
| 11 | Falhar auditoria após lote, exceção e pagamento e falhar persistência do resultado. Conferir rollback de revisão, ocupação, itens, pagamento, eventos e reserva. Validar histórico imutável, atores distintos, motivos e ausência de segredos em logs e auditoria |
| 12 | Vitest e Playwright em 360 px, tablet e desktop com sessões distintas. Conferir destinos e /inicio, status HTTP inicial antes do streaming, teclado e foco, restauração isolada de rascunho, perda de resposta, reconfirmação, resposta obsoleta do polling, falha e recuperação, atualização manual e automática em até um ciclo mais latência normal |
| 13 | Comparar 1 e 100 registros por página e 1 e 50 linhas por envio sem N+1. Registrar volumes, planos EXPLAIN ANALYZE, contagens, latências, duração e espera dos locks. Executar unitários de cálculo, políticas e transições, integrações, regressões CD-001 a CD-003 com novos destinos, lint, tipos, builds e CI |

## Decisões para revisão e limites

Propostas de produto a validar antes da implementação incluem restringir encerramento vazio a OWNER e MANAGER, permitir solicitar conta e reabrir nos grupos S e C, limites de lote e recuperação do rascunho somente na aba. A retenção de resultados de idempotência além da demonstração e a transição de eventuais pagamentos históricos sem turno continuam abertas. Nenhuma rotina de expurgo ou migração histórica neste slice.

- CD-005 fica com eventos após commit, SSE, tickets, alertas e reconexão. Sem WebSocket.
- CD-006 fica com pizzas, tamanhos, sabores, bordas e adicionais.
- CD-007 fica com cash_register_shift, fundo, sangria, suprimento, conferência, serviço de 10% ou outro percentual, divisão por pessoas, parciais, mistos, troco, recebimento pelo garçom e impressão 80 mm/A4.
- CD-008 fica com transferência de mesa e cancelamento de itens enviados. CD-009 fica com dashboard financeiro e relatórios por dia operacional.
- Réplica única online. Sem outbox, worker de publicação, Kafka, operação totalmente offline, desconto manual, cortesia, integração fiscal, TEF ou drivers de impressão.


## Arquivo original — AGENTS.md

# Comanda Digital

Sistema web para atendimento em restaurantes. Cada unidade é um tenant. Para decisões vigentes, consulte [arquitetura](docs/ARCHITECTURE.md), [domínio](docs/DOMAIN_AND_RULES.md) e [roadmap](docs/SLICES.md).

## Revisão externa

- Em cada entrega para revisão de arquitetura, especificação, implementação ou análise técnica, gerar um Markdown consolidado em `docs/reviews/` e fornecer o link direto no chat. Usar nome descritivo com o slice ou tema e distinguir novas versões.
- Abrir o arquivo com um prompt em pt-BR pronto para a outra IA. Indicar objetivo, escopo, decisões fechadas, questões em aberto e formato da resposta. Solicitar achados por gravidade, evidências, impacto, recomendações e parecer.
- Separar o prompt do material com uma linha horizontal. Preservar o texto original dos documentos incluídos e verificar a integridade. Não incluir outros pacotes de revisão na consolidação. Os arquivos em `docs/reviews/` representam o material da data da entrega.

## Limites de trabalho

- Implementação autorizada apenas para a [especificação CD-003](docs/slices/CD-003.md). Não criar ADRs ou specs futuras nesta etapa.
- Ao implementar, trabalhar no slice autorizado, incluindo testes e atualização dos documentos afetados. Registrar decisões em aberto sem transformá-las em requisitos.
- V1 em réplica única, online. Fora do escopo estão outbox, worker de publicação, Kafka, operação totalmente offline, desconto manual, cortesia, integração fiscal, TEF e drivers de impressão.

## Padrões

- Java 21, Spring Boot 4, Maven Wrapper, Spring Security, JPA, Flyway e PostgreSQL 17 em `comanda-digital-backend`. Next.js 16 App Router, TypeScript, Tailwind CSS 4 e npm em `comanda-digital-frontend`.
- Reaproveitar do `english-teacher-hub` o padrão de `iniciar.ps1`, Compose com healthcheck, Dockerfile multi-stage sem root, CI, BFF com cookie HttpOnly e validação de origem, DTOs record validados, erros centralizados, diálogo acessível, confirmação e toast. Adaptar portas, segredos, identidade e permissões ao novo projeto.
- Código, identificadores, tabelas, colunas, enums e API em inglês. UI, mensagens de erro ao usuário, documentação e rotas de navegador em pt-BR. Exemplo de separação entre `/salao` e `/api/orders`.
- Organizar por módulo de negócio. Manter CRUD simples. Isolar precificação, transições, concorrência e liquidação. Justificar abstrações pelo problema que resolvem.
- Migrations futuras incrementais e imutáveis, Hibernate em `validate`. Validar tenant e permissão no servidor. Nunca registrar credenciais, tokens ou tickets. Não versionar arquivos de ambiente reais.

## Verificação

- Testar cálculos e transições com testes unitários. Usar PostgreSQL real via Testcontainers para isolamento, constraints, concorrência e idempotência. Cobrir acessos negados e tentativas entre lojas.
- Usar Vitest para componentes e Playwright para jornadas por perfil. Conferir foco, teclado e uso móvel. Executar build e testes pertinentes e informar falhas ou verificações pendentes.
- Revisar planos de consulta, volume de dados, N+1 e duração dos locks. Preservar snapshots, histórico e autoria em cada alteração.


## Arquivo original — docs/ARCHITECTURE.md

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

## Tempo real em réplica única

1. O navegador autenticado solicita `POST /api/events/tickets` ao BFF. O BFF repassa o Bearer para `POST /events/tickets` no Spring. A resposta contém apenas um ticket opaco de uso único e validade curta, sem cache.
2. O backend mantém em memória ticket, vencimento, conta, tenant, versão e canais permitidos. Consumir atomicamente em `GET /events/stream?ticket=…` diretamente no Railway via `EventSource`. Revalidar autorização. Rejeitar expiração e replay. Usar HTTPS, origem explícita no CORS e ocultar a query nos logs de acesso. O JWT nunca vai na URL.
3. Registrar `SseEmitter` por unidade e permissão. Remover em erro, conclusão e timeout. Encerrar streams na expiração da sessão, revogação ou desativação. Limpar tickets vencidos. Manter sinal periódico de conexão e limitar filas de clientes lentos.
4. Publicar eventos internos na transação. `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)` envia avisos aos emissores autorizados após confirmação. Rollback não gera aviso. Falha de envio não desfaz a venda. Não há outbox, worker ou polling de publicação no banco.
5. O KDS carrega a fila via REST ao iniciar, inclusive se o stream demorar. Ao abrir o canal, reconciliar novamente e reaplicar a consulta se chegarem avisos durante a leitura. Usar IDs e revisões para descartar duplicatas e respostas antigas. Salão e caixa também atualizam suas projeções.
6. Em erro, fechar o EventSource antigo para impedir tentativa automática com ticket consumido. Reconectar automaticamente com espera progressiva, novo ticket e nova reconciliação. Mostrar desconexão e consultar a fila periodicamente por REST durante a contingência. Em sessão inválida, interromper tentativas e pedir login.

Um processo pode cair entre commit e aviso. Reconciliação recupera o estado, sem garantia de replay de cada alerta. Aumentar o número de réplicas exige rever a distribuição de eventos e o consumo único dos tickets.

## Escritas e leituras

No [CD-003](slices/CD-003.md), `proxy.ts` verifica a sessão antes do streaming em gestão. Cada página também valida a sessão no servidor, com uma segunda consulta para não confiar em identidade fornecida pelo navegador. A API aplica a autorização definitiva. O BFF valida o contrato de entrada e preserva o texto JSON até o Jackson decidir duplicatas e tipos numéricos.

Nos cadastros da loja, o lock compartilhado da unidade permite edições independentes e espera pela desativação administrativa. Em seguida, `identity` estabiliza ator e eventual conta alvo por UUID. A revisão de cadastro é distinta de `auth_version`. Produto protege preço e demais campos com uma única revisão pública. A criação atômica pelo catálogo garante a presença da variação. A FK direta e a unicidade impedem órfãos e duplicatas, mas SQL externo poderia criar produto sem variação.

- Índice único parcial por `(tenant_id, table_id)` para TABLE em OPEN ou CLOSING. Abrir sob lock da mesa. Transferir com locks das mesas em ordem de ID, depois da comanda, revalidando origem e destino. Confirmar mudança, histórico e auditoria juntos.
- Serializar envio, cancelamento e pagamento por comanda, nunca por restaurante. Quando aplicável, adquirir primeiro o turno, depois a comanda e por fim os itens em ordem estável. Fechar turno sob o mesmo lock dos recebimentos. Usar revisão e transição condicional para preparo e edição de cadastro. Conflito de estado retorna 409.
- Uma `Idempotency-Key` por intenção de envio, transferência, decisão ou pagamento. BFF preserva a chave. Unicidade por tenant, autor, operação e chave. Incluir alvo e conteúdo na impressão digital da requisição. Reservar chave e persistir resultado com a operação na mesma transação. Repetição autorizada idêntica retorna o resultado original, conteúdo diferente retorna 409, rollback permite repetir. Revalidar autorização antes do replay.
- Buscar preços em lote, montar projeções de mesas e fila sem N+1 e paginar históricos. Indexar por tenant e filtros de estado/data. Agregar pagamentos e itens separadamente antes de combinar totais.

## Execução e deploy

Localmente, `iniciar.ps1` prepara API e PostgreSQL via Docker Compose e inicia Next.js pelo npm. Em produção, frontend e BFF na Vercel, API em contêiner no Railway e PostgreSQL em rede privada. Apenas o stream longo vai diretamente do navegador à API. Validar CORS, expiração, buffering e reconexão no ambiente real antes do piloto. Segredos por ambiente. CI executa testes e builds antes de qualquer publicação.


## Arquivo original — docs/DOMAIN_AND_RULES.md

# Domínio e regras do v1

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


## Arquivo original — docs/SLICES.md

# Roadmap de entregas verticais

Cada etapa inclui UI, API, persistência e testes aplicáveis ao fluxo. Detalhar apenas o próximo slice autorizado. Consultar [arquitetura](ARCHITECTURE.md) e [regras](DOMAIN_AND_RULES.md).

| Slice | Resultado verificável |
| --- | --- |
| [CD-001](slices/CD-001.md) | Ambiente local e CI. Entrar, trocar senha inicial, acessar área protegida e sair com sessão revogada |
| [CD-002](slices/CD-002.md) | ADMIN cadastra unidade e OWNER, acompanha resumo e desativa unidade. Duas lojas operam isoladas |
| [CD-003](slices/CD-003.md) | OWNER configura loja, equipe, mesas e produtos simples. MANAGER administra a equipe operacional com restrições |
| **CD-004** | **Primeira demonstração ponta a ponta**. Abrir TABLE ou COUNTER, lançar produto simples com snapshot e idempotência, acompanhar KDS por consulta periódica e quitar com um pagamento manual. Demonstrar balcão pago antes do preparo e liberação da mesa após preparo |
| CD-005 | Eventos após commit, SSE direto por ticket, filtros, alertas, reconexão e contingência em três dispositivos |
| CD-006 | Montar pizza com tamanhos, sabores, políticas de preço, borda e adicionais por tamanho. Conferir composição no KDS e consumo |
| CD-007 | Caixa com turno, fundo, sangria, suprimento, conferência imutável, taxa, divisão, pagamentos mistos, troco, permissão do garçom e impressão 80 mm/A4 |
| CD-008 | Transferir mesa, cancelar quantidades, pausar preparo, aprovar ou rejeitar, auditar exceções e validar bloqueios financeiros |
| CD-009 | Conferir vendas, recebimentos, turnos, produtos e histórico por período operacional, inclusive após meia-noite |
| CD-010 | Homologar turno realista com concorrência, isolamento, queda de rede, recuperação, backup/restauração e testes em dispositivos da loja |

## Limite da demonstração

CD-004 usa dados de demonstração e pagamento único sem turno. Não exige abrir caixa, inventar turno ou implementar conferência. CD-007 introduz o vínculo obrigatório ao turno ativo antes do piloto. Recriar os dados descartáveis da demonstração em ambiente de teste para validar o vínculo. Se houver registros a preservar, definir sua transição antes de impor a constraint, sem fabricar históricos.

A emissão de alertas após commit começa em CD-005. A autoria e a auditoria de cada ação entram junto com o respectivo fluxo.


## Arquivo original — docs/slices/CD-003.md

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

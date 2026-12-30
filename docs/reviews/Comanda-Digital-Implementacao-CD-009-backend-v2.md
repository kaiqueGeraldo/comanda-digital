# Revisão externa do CD-009 · backend · v2 · 30/12/2026

Revise em pt-BR a implementação de relatórios operacionais como líder técnico. Confronte esta camada com a especificação v2, os ajustes CD9-01 a CD9-06 e os critérios 01 a 09 aplicáveis. Distinga falha reproduzível, risco de operação e lacuna de prova.

Revise a V8 com dados anteriores, o calendário e a ordem dos locks, inclusive FKs, limites do relógio, rollback e replay. Confira isolamento, autorização e validação bruta, ausência de duplicação financeira, filtros, paginação, SQL e custo dos planos. Reavalie o achado de desempenho em products, verificando o retorno antecipado após contagem, a escolha por DISTINCT ON após LIMIT, empates, leituras temporárias, sorts e impacto do JIT anual. Confira também HH:mm.

Estão fechados o acesso exclusivo de OWNER e MANAGER, o isolamento por unidade, a separação entre vendas e recebimentos, datas congeladas sem reconstrução do legado, conferência por turno inteiro e consulta manual em réplica única online. Ficam fora exportação no servidor, SSE na página e CD-010. Permanecem em aberto o custo com dados reais, a contenção das preferências, a categoria histórica futura e a homologação de impressoras.

Ordene os achados por gravidade. Para cada um indique arquivo, trecho, evidência, reprodução, impacto, recomendação e teste de regressão. Relacione provas ausentes aos critérios e conclua com parecer de aprovação, aprovação com ressalvas ou bloqueio.

---

## Inventário SHA-256 dos originais com quebras de linha LF

- AGENTS.md — 15c0d8645844854ce78637fd11dcef133bbf77591f3213e89d9e21ea198bd334
- docs/slices/CD-009.md — 6ef310b31edd88865e80e82023bdf5a34a32aed813fe635b488a58faf5e928e8
- docs/slices/CD-009-medicoes.md — 1918da11a436a61f0014a5e11585943a4b933c1b88fbda77f9b0e3c337d35021
- docs/ARCHITECTURE.md — 13fb062d1b2050f4ea44cba5cc30480dc589feb01b1b572ce0fb978841a93feb
- docs/DOMAIN_AND_RULES.md — 8bf38d3b7666af692df10d5455c4a45607ee073e23e797c781e782518be2e272
- docs/SLICES.md — 01db0a9495bdb0631bb1d1fcb58a532d8d70d86860b83b855c8d9dba397b9475
- docs/DESIGN_SYSTEM.md — 0bd1c70348312658135c5e8e55af3957b34d7089c01e086463af466adf7e113d
- README.md — ad78c7fccfd3af7ef0ba40a616856fa8e32b48c38be9a55abce61438f36b4178
- .github/workflows/ci.yml — c89d9524695357977f28acf53da1cdac8b91a700d82d3539ac204f1c7cf7c041
- comanda-digital-backend/pom.xml — 40f158d1124b8baec287967e4ccfb199b8d853ba7c679397558b38356c9d8185
- comanda-digital-backend/src/main/java/br/com/comanda/reporting/ReportController.java — 236e694e4bf647252d2ed1f3aabc26d97ea376699eb411f9b4751b7acaa896c7
- comanda-digital-backend/src/main/java/br/com/comanda/reporting/ReportQuery.java — 2925a2950eee15954148d591242383d435b87b89f57bf0f5fc845ca4d6ae94f2
- comanda-digital-backend/src/main/java/br/com/comanda/reporting/Reports.java — 673431b3243fc89f4688d91e3673ae7ed2d19dd32992e64b3a9ac0f11e0f8b8e
- comanda-digital-backend/src/main/java/br/com/comanda/reporting/ReportSnapshot.java — 7b0963c12c6acb9debeb3c20ebc183d3f0b193f647da950f2103e682fd882eed
- comanda-digital-backend/src/main/resources/db/migration/V1__identity.sql — e3e3ba93c909aad874c6b44b2bf60f96f27335f3239c667288dca54ef381af83
- comanda-digital-backend/src/main/resources/db/migration/V2__tenant_administration.sql — b457556ac70ab4bcbf96c1446121ba3e2b1f5d23ca60f5cd5f0834eb412b5d97
- comanda-digital-backend/src/main/resources/db/migration/V3__store_management.sql — 6b604ae936fbc37ce828144c2c2655ecdf18df7c74633922fdf441ee4c7aa26b
- comanda-digital-backend/src/main/resources/db/migration/V4__ordering_and_basic_checkout.sql — 0e24eb1455e31c800754341d94326f6504a0e3b13fc2ca749e335d7cc5b6a728
- comanda-digital-backend/src/main/resources/db/migration/V5__pizza_catalog_and_snapshots.sql — 129d2ebbdf00ed289d2d80eff237e0b61db568da7d63cc20237a33a2aac0bbbd
- comanda-digital-backend/src/main/resources/db/migration/V6__cash_register_and_settlement.sql — 011ad33fa881329b82c7b60541cef5d5d153246659fc728fc7df531fdfca8a31
- comanda-digital-backend/src/main/resources/db/migration/V7__transfers_and_cancellations.sql — 66aa23b3f1d188ab1a658a9d34b07d4aa8516be0d5fcc07d8cba7c0fd713b4f8
- comanda-digital-backend/src/main/resources/db/migration/V8__operational_reporting.sql — 9f4a1504d76118bd880915242fb04d3cae8e49c151a179cc9237744bdd33b09a
- comanda-digital-backend/src/main/java/br/com/comanda/tenant/BusinessCalendar.java — 2afc0bad9c20b14484ee3695854c963e2834f9453acaeb8aebc820201ee81574
- comanda-digital-backend/src/main/java/br/com/comanda/tenant/CalendarService.java — b1bc69cf2050048580695d1c0b3600778f72af6f054b1c22007c5b2cdf308fbe
- comanda-digital-backend/src/main/java/br/com/comanda/tenant/Settings.java — 1072dfeedde303387163ff23412f51ee06ac6d84aee008b35173f26aaa9b2313
- comanda-digital-backend/src/main/java/br/com/comanda/tenant/StoreCommands.java — b4e183bf7dddac5c8fa12c5ea7c4490e2ddf637092a96ab83beb2d997ec7ad39
- comanda-digital-backend/src/main/java/br/com/comanda/tenant/TenantService.java — 6acb139a79354a1ee550181fba6c86f99fb91b656cfb5001ead82adaee25c1a6
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/Commands.java — e04620e36b2d89101e94ed791b4deaffc2ff1137fe8cb740a28bd43ace8c5ab6
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/OrderController.java — 51b78e41374cac59508bcccef2998e8c2ed092a8f8e6230d615524e7d4a301ca
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/Orders.java — 85aa1e529053bb026271ecfa5442666b8e953482c06610e2024950d19bc0b5fd
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/Adjustments.java — a8a25aaad55efa4429ecbbccfe65bfd32666ec795eb9be75edae8cd5112b4940
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/Quantities.java — 388c55d670173046a217933ca1cbec23bf653a21d6231d36f6fe18d8184b5dfc
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/History.java — 4e721f1373e8026bafab60aff75e207fe6f4333df0ae548a317a99b442aab61f
- comanda-digital-backend/src/main/java/br/com/comanda/billing/Payments.java — 84bf76f71c958a4c74e360dcc6c9b997d740e537597fafcba6cbdd126ab05fbb
- comanda-digital-backend/src/main/java/br/com/comanda/billing/Register.java — 66c74009e5c3a5f3f34e5cb0a7bb2f21756f805ad28199ac4003dd525b10f40b
- comanda-digital-backend/src/main/java/br/com/comanda/billing/Settlement.java — ffcf25184ef52ce39706662c188c82e9f34b615765a34cd4824725b6d196118e
- comanda-digital-backend/src/main/java/br/com/comanda/identity/Security.java — 8a4df42282355bfc9622033922a1af7e36b5210146d4104b09f0d7bd203410f8
- comanda-digital-backend/src/main/java/br/com/comanda/identity/Tokens.java — 53aafa7aec938eca50b60e2b8fcb59958ae10f39450048f9c214012c2318c77d
- comanda-digital-backend/src/main/java/br/com/comanda/shared/Errors.java — 0061ec76e0a3a1ba2515b8cf7606e769b12c6e0f0985dd870b958812f1bf9416
- comanda-digital-backend/src/main/java/br/com/comanda/shared/ApiFailure.java — 098adb04bdd4f028beb926ef200adb66d89aba9d28e44df68686cec113c3fc5c
- comanda-digital-backend/src/test/java/br/com/comanda/reporting/CalendarTest.java — 93a3f5c8a2898d71a8d048ab37bf1446385928a6681b4f18417d93d718a73de2
- comanda-digital-backend/src/test/java/br/com/comanda/identity/ReportingTest.java — c6ddb7bed9156e031f5eb6e0e62b2f47338db5f96c8241d062e4d6ac03504fad
- comanda-digital-backend/src/test/java/br/com/comanda/identity/ReportingLoadTest.java — e6ce44b1c39f70584562595fc7b28aa8abbbd74dcb1135ca852c986ebe9ca204
- comanda-digital-backend/src/test/java/br/com/comanda/identity/AdjustmentTest.java — 3daee0a2ae83f574af75fe0db171ba1c6ab08c26980023df212002b83ed2adeb
- comanda-digital-backend/src/test/java/br/com/comanda/identity/AdministrationTest.java — fe8464c1feb679f2c3666e9ebbc10f2bb9a5edddf624abc516f056e1d859e280
- comanda-digital-backend/src/test/java/br/com/comanda/identity/RegisterTest.java — 0b4b7db28261858fa249d99490a9338364e275963a949fffc45df3436f012f13
- comanda-digital-backend/src/test/java/br/com/comanda/identity/OrderingTest.java — 6803fa2f3c3e95894003aacf140ce0815cdec22218e768ba9654cfed2b2c8c24
- comanda-digital-backend/src/test/java/br/com/comanda/identity/PizzaTest.java — aabb4be0f7eed0819295606d9d7f589660c8872dd62e204cd2ca713df619775c
- comanda-digital-backend/src/test/java/br/com/comanda/identity/SessionTest.java — 5b714ace8ae23976d39dd77e3c509d71929a0f693492619dcc94fc609cd01ee1
- comanda-digital-backend/src/test/java/br/com/comanda/billing/SettlementTest.java — 9c056724515b67cd5b2ba5b58ed252a93e72626d1fdbc88bb2845ca668db1e85
- comanda-digital-backend/src/test/java/br/com/comanda/identity/ApiFixture.java — 3786d4ac6c311959c97d54051ba8aea430f9068afffee4a1ff0f0e7c26aa141e
- comanda-digital-backend/src/test/java/br/com/comanda/identity/StoreFixture.java — 4524c0b981f08e939e9cf2914d774c7300098d9ba868e10ed7e316bdd39ab6a9
- comanda-digital-backend/src/test/java/br/com/comanda/identity/OrderingFixture.java — e038029d1dbb56336431ffe47449c1681c9befe0743d2a37464c4fc535c742c7

## AGENTS.md

``````md
# Comanda Digital

Sistema web para atendimento em restaurantes. Cada unidade é um tenant. Para decisões vigentes, consulte [arquitetura](docs/ARCHITECTURE.md), [domínio](docs/DOMAIN_AND_RULES.md) e [roadmap](docs/SLICES.md).

## Revisão externa

- Em cada entrega para revisão de arquitetura, especificação, implementação ou análise técnica, gerar um Markdown consolidado em `docs/reviews/` e fornecer o link direto no chat. Usar nome descritivo com o slice ou tema e distinguir novas versões.
- Abrir o arquivo com um prompt em pt-BR pronto para a outra IA. Indicar objetivo, escopo, decisões fechadas, questões em aberto e formato da resposta. Solicitar achados por gravidade, evidências, impacto, recomendações e parecer.
- Separar o prompt do material com uma linha horizontal. Preservar o texto original dos documentos incluídos e verificar a integridade. Não incluir outros pacotes de revisão na consolidação. Os arquivos em `docs/reviews/` representam o material da data da entrega.

## Limites de trabalho

- Implementação autorizada apenas para a [especificação CD-009](docs/slices/CD-009.md). Não criar ADRs ou specs futuras nesta etapa.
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

``````

## docs/slices/CD-009.md

``````md
# CD-009 — Dashboard financeiro e relatórios por período operacional

**Especificação v2 aprovada com ajustes · base local `2c1045f` após CD-008.** Implementação autorizada.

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
| products | 3 | Contexto, contagem de produtos válidos agrupados, página agregada com nome escolhido após paginação e categoria em lote. Apenas 2 SELECTs quando a contagem exclui a página |
| shifts | 6 | Contexto, contagem, página de raízes com autores, parcelas agrupadas por turno/meio, movimentos por turno/tipo, linhas de conferência. Últimas três limitadas ao conjunto de IDs da página |
| orders | 4 | Contexto, contagem, raízes da página com mesa, subtotais em lote pelos IDs selecionados |
| cancellations | 3 | Contexto, contagem, página de decisões com item, lote, raiz e autores pelas FKs compostas |

1. Limitar raízes pelo tenant e intervalo antes de expandir lotes. Para os itens selecionados agregar APPROVED por tenant e item sem filtro temporal. LEFT JOIN de no máximo um resultado por item e COALESCE zero. Agregar por comanda antes de associar serviço e contar por tipo. Para produtos agrupar antes de paginar. Para decisões partir da solicitação, sem expandir outros itens da mesma comanda.
2. Proibidos joins diretos de order_item com payment ou de payment com cash_register_movement, inclusive para conferência. Nunca usar SUM(DISTINCT ...). Valores iguais são fatos distintos. Montar turnos com mapas por ID e meio em O(size × 4) após agregação. Pular leituras de filhos de página vazia.
3. Com índices seletivos e agregação por hash em memória, trabalho esperado proporcional às raízes, itens, aprovações associadas, parcelas, movimentos e decisões lidos, além das buscas indexadas. Ranking de P produtos pode custar O(P log P) mais a busca do último lançamento por produto da página. Contagem de produtos pode repetir a agregação. OFFSET profundo percorre linhas descartadas. Turnos longos exigem todos os seus lançamentos. Orçamento constante de consultas não limita linhas, memória, spill ou duração do snapshot. Manter transação curta e medir antes de otimizar.

### B-trees propostas na V8

| Tabela | Chaves na ordem, predicado quando parcial | Trade-off |
| --- | --- | --- |
| customer_order | (tenant_id, closed_operational_date DESC, closed_at DESC, id DESC) WHERE status IN ('CLOSED','CANCELLED') | Localiza período e ordena histórico. Uma entrada ao encerrar. Filtros de tipo/status residuais |
| payment | (tenant_id, operational_date, method) | Uma entrada por parcela. Favorece faixa e agrupamento, mantém acesso por turno separado |
| cash_register_shift | (tenant_id, operational_date DESC, opened_at DESC, id DESC) | Pagina abertura sem depender da data de fechamento. Custo adicional na abertura |
| cash_register_movement | (tenant_id, operational_date, type) | Uma entrada por movimento, útil para dias seletivos |
| cancellation_request | (tenant_id, decided_operational_date DESC, decided_at DESC, id DESC) WHERE status IN ('APPROVED','REJECTED') | Entrada na decisão ou exceção. Permite Index Scan ordenado, mantendo NULLS FIRST para EXISTS |

Manter os predicados parciais explícitos nas consultas, inclusive com filtros opcionais. Índices incluem chaves nulas elegíveis para os EXISTS. Reutilizar order_batches, batch_items, cancellation_by_item, shift_payments, shift_movements e PK de shift_reconciliation. Sem índices por combinação de filtros ou INCLUDE amplo. Comparar seletividade por dia e ano, custo de escrita, tamanho e impacto em locks. Em períodos amplos uma varredura sequencial pode ser adequada.

## Experiência em /gestao/relatorios

- “Relatórios” em Shell e Shortcuts apenas para G. Página com título, nome da loja, botão “Atualizar”, hora da consulta no fuso da loja, fuso e início do dia. Sem SSE, ticket, polling ou atualização automática em segundo plano. Abrir em Dia sem date. “Hoje” omite date no resumo para resolver novamente no servidor. Atualizar recalcula Hoje nesse modo e mantém a âncora em consulta explícita.
- Controles “Dia”, “Semana”, “Mês”, “Ano”, “Anterior”, “Hoje”, “Próxima” e Input de data rotulado. Mudar granularidade mantém âncora. Avançar ou recuar a partir do início do período por uma unidade civil, desabilitando saídas do domínio. Mostrar datas inclusivas e referência local, por exemplo “Dia operacional 29/12/2026 · 05:00 de 29/12 até 04:59 de 30/12” com precisão de minuto. Informar “Horários pelo corte atual. Datas operacionais preservadas.” Incluir anos na virada.
- Buscar resumo e depois somente seção ativa com a âncora resolvida explícita. Uma leitura em voo por visão. Descartar respostas antigas por geração, seção, filtros e página. Zerar páginas ao mudar período e ao atualizar, reiniciar a lista ao mudar filtros. Cada GET tem snapshot próprio. Mostrar horário do resumo e da lista, sem prometer atomicidade entre requisições. Se intervalo, fuso ou corte divergirem, suspender combinação e pedir atualização. Não confundir falha com zero. Em erro local oferecer “Tentar novamente”, marcar dados anteriores como desatualizados só no mesmo contexto e bloquear impressão obsoleta. Limpar dados ao perder acesso.
- Cards separados “Vendas fechadas” e “Recebimentos confirmados”, com base de cada data, comandas por tipo, subtotal, serviço, total, ticket e parcelas. Distribuição por Dinheiro, Pix, Crédito e Débito com contagem, aplicado e participação sobre aplicado total. Se zero, barras vazias e 0%. Barras decorativas com equivalentes textuais. Suprimentos e sangrias em bloco próprio. Explicar que vendas podem ter parcelas de outros dias. Manter aviso de cobertura visível também nas listas.
- Seções navegáveis por teclado “Produtos mais vendidos”, “Turnos”, “Comandas” e “Cancelamentos”. Paginação com posição, total e botões nomeados. Expor critério do ranking e categoria atual. Sinalizar “Turno inteiro por abertura”, valores parciais, responsável e diferenças por meio com texto e sinal. Filtros de situação e atendimento nas comandas. Resumo de cancelamentos junto às decisões, link “Ver comandas canceladas” aplica CANCELLED e limpa tipo. Indicar exceções entregues e autores por nome. EmptyState específico para ausência de resultados.
- Abrir Modal somente leitura sob demanda via GET `/api/orders/{orderId}` com número, identificação, itens originais e válidos, composições, transferências com rótulos históricos, cancelamentos, serviço, parcelas, troco e saldo. Sem ações operacionais. “Imprimir pré-conta” não fiscal, com situação inclusive cancelada, sem motivos internos. Para turno CLOSED, “Ver conferência” via GET `/api/cash-register/shifts/{shiftId}`, conferir estado e quatro linhas antes de imprimir. Usar Print do CD-007, verificação da comanda antes de imprimir, cópia isolada, A4 ou bobina 80 mm, window.print() por gesto explícito e restauração do foco. Nunca imprimir o dashboard junto.
- Reusar tokens, Plus Jakarta Sans, algarismos tabulares, reais pt-BR, Button, Badge, Card, Modal, Input, Select e EmptyState. Contraste textual ≥ 4,5:1, estado com texto, alvos ≥ 44 × 44 px, inputs de 16 px, foco visível, Escape e retorno ao acionador. Status conciso acessível, erros associados aos campos. Tabelas semânticas com cabeçalhos e células multilinha, cartões até 800 px. Em 820 px agrupar colunas relacionadas. Sem rolagem horizontal em 360, 820 ou 1280 px mesmo com nomes e valores extensos. Nenhum UUID visível.

## Critérios de aceite da implementação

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

## Ajustes vinculantes da revisão externa

1. **`Print` em comandas históricas vs. `activeShiftId` (`CD9-01`):**
   - Em `comanda-digital-frontend/src/operations/print.tsx`, quando `verify.status` for terminal (`CLOSED` ou `CANCELLED`), desconsidere campos voláteis de contexto de caixa (`activeShiftId` e `canReceive`) ao comparar o `GET /api/orders/{id}` com `verify`, evitando bloquear a impressão de pré-contas históricas sempre que um turno abrir ou fechar no caixa (mantendo a verificação de `tableLabel` e de todos os dados da comanda). No modal de detalhe em `/gestao/relatorios`, ofereça botão **"Atualizar"** caso ocorra divergência ou erro.
2. **Folha de impressão compartilhada (`CD9-02`):**
   - Extraia as regras de `.paper`, `@page a4-doc`, `@page thermal-80mm` e `@media print` de `operations.css` para um CSS compartilhado (ex.: `src/operations/print.css` importado por `print.tsx`), garantindo que `Print` oculte `Shell`/dashboard e imprima isoladamente em `/gestao/relatorios` sem vazar layout de `.ops` para a gestão.
3. **Ordem de colunas do índice de `cancellation_request` na `V8` (`CD9-03`):**
   - Altere o índice parcial de `cancellation_request` na `V8` para `(tenant_id, decided_operational_date DESC, decided_at DESC, id DESC) WHERE status IN ('APPROVED','REJECTED')` (sem `status` no meio), permitindo `Index Scan` ordenado na paginação de `/reports/cancellations` e mantendo `NULLS FIRST` para os `EXISTS` de legado.
4. **Contrato decimal de somas agregadas e pré-check `/auth/me` no BFF (`CD9-04`):**
   - Para `/api/reports/*`, use regex decimal canônico sem teto de 18 dígitos para somas agregadas (`/^(0|[1-9]\d*)\.\d{2}$/` e `/^(?!-0\.00$)-?(0|[1-9]\d*)\.\d{2}$/` para esperados em dinheiro e diferenças).
   - No pré-check `/auth/me` do BFF para `/api/reports/*` (antes de validar query): `401` limpa cookie `cd_session` e responde `401 INVALID_SESSION`; falha/non-200 responde `503 UNAVAILABLE` preservando cookie; `mustChangePassword: true` responde `403 PASSWORD_CHANGE_REQUIRED`; papel fora de `OWNER|MANAGER` responde `403 FORBIDDEN`.
5. **Rótulo de janela em corte `00:00` e validação de query bruta (`CD9-05`):**
   - Calcule o fim da janela nominal exibida subtraindo 1 minuto de `(endDateExclusive, businessDayStart)` — exibindo `23:59` do último dia inclusivo quando `businessDayStart = "00:00"`.
   - Valide a query string bruta (`req.nextUrl.search` no BFF e `HttpServletRequest.getQueryString()` no Spring) nos endpoints `/reports/*` para rejeitar segmentos vazios (`&&`, `&` final), chaves sem `=` e percent-encoding inválido com `400 VALIDATION_ERROR`.
6. **Paginação antes da resolução do último nome em `/reports/products` (`CD9-06`):**
   - Na consulta da página de `/reports/products`, agregue `(product_id, validQuantity, revenue)` e aplique `ORDER BY ... LIMIT :size OFFSET :offset` em uma CTE primeiro, resolvendo `product_name_snapshot`/`item_type` do último lançamento válido (`DISTINCT ON (product_id)` em uma passagem pelos itens válidos dos produtos da página, ordenados por `product_id, sent_at DESC, id DESC`) e `category.name` apenas para os produtos da página. Se a contagem for zero ou o deslocamento atingir o total, devolva a página vazia sem a terceira consulta. Esse ajuste da revisão de implementação substitui a busca LATERAL por produto.

``````

## docs/slices/CD-009-medicoes.md

``````md
# CD-009 — Medições locais de 30/12/2026

## Método e limites

PostgreSQL 17.11 em Testcontainers sobre Docker Desktop, Java 21, Spring Boot 4 e MockMvc. Em `comanda-digital-backend`, executar `.\mvnw.cmd test "-Dtest=ReportingLoadTest" "-Dreports.load=true"`. O teste separado de volume grava os planos em `target/report-plans-final.log`. Um novo clean remove o arquivo. O teste intercepta as consultas parametrizadas reais de reporting e executa EXPLAIN (ANALYZE, BUFFERS) antes de cada leitura, na mesma transação. Cada instrução roda duas vezes no ensaio. Os tempos abaixo vêm só do EXPLAIN. Não representam latência HTTP, p95 ou SLA. Houve outras tarefas concorrentes na máquina.

A unidade principal tem 100.200 comandas pagas distribuídas por 600 dias desde 01/01/2025, 167 por dia. São 200.400 lotes com um item cada, 102 produtos, 100.200 aprovações parciais, 200.400 parcelas iguais, 600 turnos de 20h a 06h com suprimento após o corte e uma conferência inicial da fixture. A segunda loja tem uma comanda cancelada. A carga usa SQL sintético para exercitar cardinalidade. Os fluxos de produção, exceções e autorização são verificados separadamente. ANALYZE entre etapas evita planejar o preenchimento com tabelas recém-criadas sem estatísticas. Novo ANALYZE antes das leituras. Âncora em 10/06/2025, vazio em 10/06/2030. A contagem SQL inclui o calendário. Acrescentar uma autenticação Spring e, via BFF, o pré-check de sessão.

## Nova medição após a revisão

O clean verify levou 4 min 40 s. Dos 168 testes Java, 167 passaram nessa etapa e o ReportingLoadTest passou na execução separada. Lint, checagem de tipos, 123 testes Vitest em 15 arquivos, build do Next.js e uma jornada Playwright no Chromium (3,6 minutos) passaram.

O ranking anual de 100 produtos passou de 6.024,062 para 4.853,234 ms (19,4% de redução). A consulta da página passou de 145.900 para 2.425 blocos temporários lidos. Com OFFSET 50.000, o ranking terminou em duas consultas. O tempo caiu de 4.143,395 para 2.313,909 ms com tamanho 1 e de 4.017,002 para 2.841,610 ms com tamanho 100.

| Recorte | Rota | Tamanho | SQL | Tempos por SQL (ms) | Soma (ms) | temp read | temp written |
|---|---|---:|---:|---|---:|---:|---:|
| Dia | products | 1 | 3 | 0,035 · 4,302 · 4,988 | 9,325 | 0 | 0 |
| Dia | products | 100 | 3 | 0,035 · 4,174 · 5,441 | 9,650 | 0 | 0 |
| Mês | products | 1 | 3 | 0,040 · 106,814 · 109,142 | 215,996 | 0 | 0 |
| Mês | products | 100 | 3 | 0,035 · 105,497 · 106,340 | 211,872 | 0 | 0 |
| Ano | products | 1 | 3 | 0,054 · 1.556,468 · 2.332,588 | 3.889,110 | 1459 | 1459 |
| Ano | products | 100 | 3 | 0,039 · 1.474,367 · 3.378,828 | 4.853,234 | 2425 | 2427 |
| Vazio | products | 1 | 2 | 0,092 · 0,371 | 0,463 | 0 | 0 |
| Vazio | products | 100 | 2 | 0,116 · 0,487 | 0,603 | 0 | 0 |
| Profunda | products | 1 | 2 | 0,059 · 2.313,850 | 2.313,909 | 333 | 333 |
| Profunda | products | 100 | 2 | 0,089 · 2.841,521 | 2.841,610 | 333 | 333 |

Os tempos seguem a ordem calendário, contagem e página. As colunas de blocos somam os contadores da raiz de cada plano, sem duplicar os nós filhos. Quando o período está vazio ou o deslocamento atinge o total, a contagem encerra a consulta.

No primeiro teste com DISTINCT ON em subconsulta, a varredura de itens para os nomes já ocorria uma vez, mas o nó Unique ainda rodava 100 vezes (53.215 blocos temporários lidos). Materializar last_item limitou esse resultado a 100 linhas. No plano final do ano com tamanho 100, a CTE lines teve uma passagem para agrupar e outra para escolher os nomes, com 121.910 linhas em cada. Unique entregou 100 linhas em uma execução. A página caiu de 4.564,423 para 3.378,828 ms e leu 98,3% menos blocos temporários. A ordenação externa usou 7.728 kB e as escritas temporárias subiram de 1.459 para 2.427 blocos. O JIT da página consumiu 3.136,515 ms.

A contagem ainda depende do volume anual. Na página profunda de tamanho 100, a consulta da página que escrevia 1.458 blocos foi eliminada. A contagem, antes sem temporários, leu e escreveu 333 blocos nesta execução. A variação entre amostras impede atribuir toda a diferença de tempo à mudança de SQL.

## Ensaio inicial, antes das correções

As seções abaixo preservam a referência usada na revisão externa. Os tempos, planos e contagens de testes desta parte são anteriores ao patch.

### Interpretação

- Dia com 167 vendas estimou 166 no Index Scan de report_orders. No ano, a leitura sequencial estimou 60.898 e encontrou 60.955 raízes em uma passagem. O agrupamento das linhas preservou a cardinalidade. O sort externo usou 5.976 kB. Na consulta de vendas anual, 1.870,943 ms vieram de JIT.
- O ranking anual com size 100 somou 6.024,062 ms. A contagem repete a seleção. A consulta da página agrupou 102 produtos e limitou a 100 antes de escolher os nomes. O plano percorreu a CTE de itens 100 vezes, estimando 398 linhas por produto e retornando 1.196 em média. Houve 145.900 blocos temporários lidos e 1.459 escritos na página. O JIT consumiu 1.800,108 ms na contagem e 2.672,844 ms na página. A agregação de aprovações usou o índice por item em 121.910 loops em cada SQL. O número de chamadas da aplicação fica constante, mas o trabalho do LATERAL pode chegar a O(itens × tamanho da página). Antes de ampliar a carga, comparar em ambiente representativo planos com JIT desligado localmente e uma seleção em lote dos últimos itens restrita aos IDs já paginados. Não houve ajuste global de memória ou JIT.
- Decisões do dia usaram report_decisions na ordem da página, 164 estimadas e 100 lidas até o limite. No OFFSET 50.000 anual o índice percorreu 50.100 entradas para entregar 100. A página passou de 6,126 a 30,563 ms. Turnos e produtos têm menos de 50.000 grupos, portanto o mesmo deslocamento devolveu página vazia. Turnos e comandas sem raízes dispensaram a hidratação dos filhos.
- O resumo anual sem legado usou quatro buscas indexadas em 0,249 ms e 11 buffers compartilhados em cache. No schema pequeno migrado da V7 com os quatro grupos sem dia, a mesma forma de consulta levou 0,135 ms, com quatro buffers em cache e uma linha estimada e retornada em um loop. Os volumes distintos impedem atribuir a diferença apenas ao legado. O teste de evolução preserva checksums, snapshots, reservas e auditoria e confirma que a parcela V6 permanece em recebimentos. Uma aprovação V7 reduz a venda de 48 para 42 mesmo sem integrar decisões do período.
- No ensaio isolado de 16 disputas de edição contra quitação, encerramento vazio, decisão e exceção nas duas ordens, a fila observada via pg_blocking_pids levou 52–173 ms em preferências e 35–56 ms na unidade. Da liberação da barreira até ambas as respostas foram 43–99 ms e 50–76 ms, respectivamente. São tempos da barreira e dos comandos, sem instrumentação individual de cada lock. O teste de timeout mantém a preferência bloqueada por mais de 7 s e reutiliza a chave após rollback.
- A execução de migração na base pequena durante o ensaio levou 154 ms e a diferença entre posições WAL foi 37.800 bytes, incluindo a atividade do cluster no intervalo. Não extrapolar a janela DDL para produção. Os 100 mil fechamentos foram gerados após a V8. A duração de bloqueio exclusivo em uma cópia real ainda precisa de aferição.

| Índice da unidade de teste no schema public | Bytes |
|---|---:|
| report_orders | 9.355.264 |
| report_payments | 1.654.784 |
| report_shifts | 106.496 |
| report_movements | 49.152 |
| report_decisions | 9.330.688 |

Os índices cobram manutenção em cada escrita elegível. O total em disco depende da distribuição, da compressão de chaves repetidas e da ordem de inserção. A amostra de vendas usa balcão e Pix para volume. Os testes funcionais incluem mesa, pizza, nomes repetidos, alterações de cadastro, troco, cancelamentos, mudança de dia e turno e mais de um meio.

### Verificação funcional e visual

- Maven Wrapper com Java 21 concluiu clean verify em 3 min 31 s. Dos 168 testes descobertos, 167 passaram e o ensaio optativo de volume foi executado e aprovado separadamente. Sem falhas ou erros finais. O teste de contagem por pg_stat_statements confirmou os tetos com uma leitura adicional de autenticação. Na última execução a V8 levou 165 ms, com delta WAL de 34.464 bytes. A consulta de legado na base pequena levou 0,051 ms. As variações entre execuções não constituem uma distribuição estatística.

- No cenário de virada de ano, as parcelas de 5,00 em Pix e 8,20 aplicados em dinheiro ficaram em dias distintos. As duas unidades de 6,00 e o serviço de 1,20 ficaram no segundo dia. A conferência do primeiro dia preservou a falta de 0,20 e a sobra de 1,00. O teste injeta os instantes e dias no PostgreSQL. Em teste separado, uma abertura no futuro força o limite inferior de GREATEST e faz o encerramento cair em dia posterior à confirmação. A fronteira exata de 05h é testada na função pura.
- O teste de snapshot bloqueia a tabela de mesas na hidratação da página, observa a espera, confirma o encerramento de uma comanda de balcão em outra conexão e libera a página. A primeira resposta conserva contagem e lista vazias. A seguinte vê a comanda.
- Lint, TypeScript, 117 testes Vitest e build do Next.js aprovados. A jornada Chromium com Compose isolado passou em 4,1 minutos na segunda execução. A matriz exerceu seis perfis, as quatro seções em 360, 820 e 1280 px, ausência de requisições de eventos na página, Escape, retorno de foco, mídia de impressão e PDF pelo navegador para as duas cópias em A4 e 80 mm. A verificação de PDF mede geração e tamanho e confere o conteúdo no DOM em mídia print. Não houve inspeção de papel físico nem auditoria visual página por página do PDF.
- Aferição de contraste por luminância relativa dos tokens CSS. Branco sobre ação primária atingiu 4,83 para 1, ação selecionada sobre fundo de destaque 5,91, texto secundário sobre superfície 7,58 e aviso sobre fundo de alerta 6,37. A amostra de cores não substitui auditoria de tecnologia assistiva.

### Execuções por cenário

Cada tempo em ms é o Execution Time de uma instrução em ordem de execução. O primeiro é o contexto. Nas listas o segundo é a contagem, seguida da página e dos filhos. No resumo seguem vendas, parcelas, decisões, indicadores de legado e movimentos. Profunda usa OFFSET 50.000 e o mesmo ano. O resumo repetido não usa OFFSET.

| Recorte | Rota | Tamanho | SQL | Tempos por SQL (ms) | Soma (ms) |
|---|---|---:|---:|---|---:|
| Dia | summary | — | 6 | 0.071 · 29.535 · 0.711 · 5.057 · 0.871 · 0.288 | 36.533 |
| Dia | products | 1 | 3 | 0.066 · 15.887 · 11.651 | 27.604 |
| Dia | products | 100 | 3 | 0.07 · 18.631 · 14.62 | 33.321 |
| Dia | orders | 1 | 4 | 0.068 · 0.695 · 0.152 · 0.593 | 1.508 |
| Dia | orders | 100 | 4 | 0.052 · 0.433 · 0.951 · 12.98 | 14.416 |
| Dia | shifts | 1 | 6 | 0.087 · 0.292 · 0.359 · 0.558 · 0.694 · 0.115 | 2.105 |
| Dia | shifts | 100 | 6 | 0.081 · 0.222 · 0.436 · 0.683 · 0.191 · 0.174 | 1.787 |
| Dia | cancellations | 1 | 3 | 0.108 · 0.803 · 1.036 | 1.947 |
| Dia | cancellations | 100 | 3 | 0.113 · 0.707 · 9.306 | 10.126 |
| Mês | summary | — | 6 | 0.095 · 617.654 · 19.085 · 105.698 · 0.362 · 0.293 | 743.187 |
| Mês | products | 1 | 3 | 0.072 · 213.839 · 231.889 | 445.800 |
| Mês | products | 100 | 3 | 0.068 · 248.216 · 445.076 | 693.360 |
| Mês | orders | 1 | 4 | 0.089 · 3.814 · 0.428 · 0.868 | 5.199 |
| Mês | orders | 100 | 4 | 0.091 · 3.742 · 0.771 · 10.043 | 14.647 |
| Mês | shifts | 1 | 6 | 0.072 · 0.418 · 0.46 · 0.538 · 0.234 · 0.162 | 1.884 |
| Mês | shifts | 100 | 6 | 0.078 · 0.332 · 1.029 · 18.901 · 0.447 · 0.518 | 21.305 |
| Mês | cancellations | 1 | 3 | 0.073 · 4.114 · 1.458 | 5.645 |
| Mês | cancellations | 100 | 3 | 0.112 · 4.601 · 14.815 | 19.528 |
| Ano | summary | — | 6 | 0.134 · 4651.531 · 107.305 · 388.551 · 0.249 · 0.318 | 5148.088 |
| Ano | products | 1 | 3 | 0.133 · 2298.228 · 2708.256 | 5006.617 |
| Ano | products | 100 | 3 | 0.171 · 1459.468 · 4564.423 | 6024.062 |
| Ano | orders | 1 | 4 | 0.065 · 46.671 · 0.301 · 0.969 | 48.006 |
| Ano | orders | 100 | 4 | 0.044 · 42.357 · 0.718 · 10.679 | 53.798 |
| Ano | shifts | 1 | 6 | 0.059 · 0.599 · 0.461 · 0.276 · 0.148 · 0.209 | 1.752 |
| Ano | shifts | 100 | 6 | 0.064 · 0.198 · 0.481 · 24.441 · 0.451 · 0.702 | 26.337 |
| Ano | cancellations | 1 | 3 | 0.044 · 37.143 · 0.543 | 37.730 |
| Ano | cancellations | 100 | 3 | 0.049 · 43.326 · 6.126 | 49.501 |
| Vazio | summary | — | 6 | 0.044 · 0.271 · 0.103 · 0.182 · 0.268 · 0.13 | 0.998 |
| Vazio | products | 1 | 3 | 0.046 · 0.192 · 0.332 | 0.570 |
| Vazio | products | 100 | 3 | 0.055 · 0.174 · 0.27 | 0.499 |
| Vazio | orders | 1 | 3 | 0.044 · 0.114 · 0.1 | 0.258 |
| Vazio | orders | 100 | 3 | 0.044 · 0.114 · 0.104 | 0.262 |
| Vazio | shifts | 1 | 3 | 0.041 · 0.16 · 0.078 | 0.279 |
| Vazio | shifts | 100 | 3 | 0.038 · 0.2 · 0.078 | 0.316 |
| Vazio | cancellations | 1 | 3 | 0.047 · 0.185 · 0.265 | 0.497 |
| Vazio | cancellations | 100 | 3 | 0.063 · 0.183 · 0.302 | 0.548 |
| Profunda | summary | — | 6 | 0.051 · 2634.087 · 80.927 · 295.866 · 0.24 · 0.187 | 3011.358 |
| Profunda | products | 1 | 3 | 0.041 · 1468.721 · 2674.633 | 4143.395 |
| Profunda | products | 100 | 3 | 0.044 · 1430.076 · 2586.882 | 4017.002 |
| Profunda | orders | 1 | 4 | 0.048 · 28.163 · 25.91 · 0.355 | 54.476 |
| Profunda | orders | 100 | 4 | 0.038 · 28.059 · 26.438 · 3.16 | 57.695 |
| Profunda | shifts | 1 | 3 | 0.041 · 0.296 · 0.347 | 0.684 |
| Profunda | shifts | 100 | 3 | 0.032 · 0.114 · 0.328 | 0.474 |
| Profunda | cancellations | 1 | 3 | 0.032 · 29.873 · 28.38 | 58.285 |
| Profunda | cancellations | 100 | 3 | 0.048 · 27.268 · 30.563 | 57.879 |

### Planos selecionados

Amostras com tamanho 100 ou resumo. Linhas estimadas e reais e loops são do nó raiz. Buffers incluem filhos. Disk soma os tamanhos de sorts externos informados pelo plano, em kB, sem incluir arquivos temporários de hash ou de CTE.

| Recorte | Rota e posição SQL | Estimadas | Reais | Loops | Buffers | Disk |
|---|---|---:|---:|---:|---|---:|
| Dia | summary 2 | 1 | 1 | 1 | hit=2073 read=1439 written=961 | 0 |
| Dia | summary 3 | 1 | 1 | 1 | hit=9 | 0 |
| Dia | summary 4 | 1 | 1 | 1 | hit=681 read=159 written=72 | 0 |
| Dia | summary 5 | 1 | 1 | 1 | hit=9 read=2 written=2 | 0 |
| Dia | summary 6 | 1 | 1 | 1 | hit=1 read=2 written=2 | 0 |
| Dia | products 2 | 1 | 1 | 1 | hit=3512 | 0 |
| Dia | products 3 | 1 | 17 | 1 | hit=3600 read=15 | 0 |
| Dia | orders 2 | 1 | 1 | 1 | hit=172 | 0 |
| Dia | orders 3 | 100 | 100 | 1 | hit=106 | 0 |
| Dia | orders 4 | 200 | 100 | 1 | hit=2367 | 0 |
| Dia | shifts 2 | 1 | 1 | 1 | hit=3 | 0 |
| Dia | shifts 3 | 1 | 1 | 1 | hit=6 | 0 |
| Dia | shifts 4 | 1 | 1 | 1 | hit=10 | 0 |
| Dia | shifts 5 | 1 | 1 | 1 | hit=3 | 0 |
| Dia | shifts 6 | 4 | 4 | 1 | hit=3 | 0 |
| Dia | cancellations 2 | 1 | 1 | 1 | hit=172 | 0 |
| Dia | cancellations 3 | 39 | 100 | 1 | hit=1121 read=188 | 0 |
| Mês | summary 2 | 1 | 1 | 1 | hit=72825 read=5129 written=3785 | 0 |
| Mês | summary 3 | 1 | 1 | 1 | hit=9 read=187 | 0 |
| Mês | summary 4 | 1 | 1 | 1 | hit=939 read=4161 written=94 | 0 |
| Mês | summary 5 | 1 | 1 | 1 | hit=11 | 0 |
| Mês | summary 6 | 1 | 1 | 1 | hit=3 read=1 | 0 |
| Mês | products 2 | 1 | 1 | 1 | hit=78010 | 0 |
| Mês | products 3 | 1 | 100 | 1 | hit=78541 read=63 | 0 |
| Mês | orders 2 | 1 | 1 | 1 | hit=329 | 0 |
| Mês | orders 3 | 100 | 100 | 1 | hit=106 | 0 |
| Mês | orders 4 | 200 | 100 | 1 | hit=2279 read=85 | 0 |
| Mês | shifts 2 | 1 | 1 | 1 | hit=5 | 0 |
| Mês | shifts 3 | 19 | 30 | 1 | hit=8 | 0 |
| Mês | shifts 4 | 600 | 30 | 1 | hit=255 read=13 | 0 |
| Mês | shifts 5 | 30 | 30 | 1 | hit=4 read=6 | 0 |
| Mês | shifts 6 | 120 | 120 | 1 | hit=31 | 0 |
| Mês | cancellations 2 | 1 | 1 | 1 | hit=329 | 0 |
| Mês | cancellations 3 | 39 | 100 | 1 | hit=1067 read=242 | 0 |
| Ano | summary 2 | 1 | 1 | 1 | hit=429387 read=6566 written=1113, temp read=3854 written=3856 | 5976 |
| Ano | summary 3 | 1 | 1 | 1 | hit=564 read=3096 written=1253 | 0 |
| Ano | summary 4 | 1 | 1 | 1 | hit=2081 read=4712 written=529, temp read=359 written=360 | 2872 |
| Ano | summary 5 | 1 | 1 | 1 | hit=11 | 0 |
| Ano | summary 6 | 1 | 1 | 1 | hit=10 | 0 |
| Ano | products 2 | 1 | 1 | 1 | hit=432414 read=3671 | 0 |
| Ano | products 3 | 1 | 100 | 1 | hit=433099 read=3573, temp read=145900 written=1459 | 0 |
| Ano | orders 2 | 1 | 1 | 1 | hit=2132 | 0 |
| Ano | orders 3 | 100 | 100 | 1 | hit=105 read=1 | 0 |
| Ano | orders 4 | 200 | 100 | 1 | hit=2095 read=270 | 0 |
| Ano | shifts 2 | 1 | 1 | 1 | hit=20 | 0 |
| Ano | shifts 3 | 62 | 100 | 1 | hit=16 read=2 | 0 |
| Ano | shifts 4 | 600 | 100 | 1 | hit=761 read=90 | 0 |
| Ano | shifts 5 | 100 | 100 | 1 | hit=10 | 0 |
| Ano | shifts 6 | 400 | 400 | 1 | hit=3 read=22 | 0 |
| Ano | cancellations 2 | 1 | 1 | 1 | hit=2132 | 0 |
| Ano | cancellations 3 | 39 | 100 | 1 | hit=995 read=314 | 0 |
| Profunda | summary 2 | 1 | 1 | 1 | hit=432744 read=3209, temp read=3854 written=3856 | 5976 |
| Profunda | summary 3 | 1 | 1 | 1 | hit=3660 | 0 |
| Profunda | summary 4 | 1 | 1 | 1 | hit=3648 read=3145, temp read=359 written=360 | 2872 |
| Profunda | summary 5 | 1 | 1 | 1 | hit=11 | 0 |
| Profunda | summary 6 | 1 | 1 | 1 | hit=10 | 0 |
| Profunda | products 2 | 1 | 1 | 1 | hit=433264 read=2821 | 0 |
| Profunda | products 3 | 1 | 0 | 1 | hit=434772 read=1309, temp written=1458 | 0 |
| Profunda | orders 2 | 1 | 1 | 1 | hit=2132 | 0 |
| Profunda | orders 3 | 100 | 100 | 1 | hit=50664 | 0 |
| Profunda | orders 4 | 200 | 100 | 1 | hit=1970 read=87 | 0 |
| Profunda | shifts 2 | 1 | 1 | 1 | hit=20 | 0 |
| Profunda | shifts 3 | 1 | 0 | 1 | hit=20 | 0 |
| Profunda | cancellations 2 | 1 | 1 | 1 | hit=2132 | 0 |
| Profunda | cancellations 3 | 39 | 100 | 1 | hit=51580 read=289 written=174 | 0 |

``````

## docs/ARCHITECTURE.md

``````md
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

### Relatórios por dia operacional no [CD-009](slices/CD-009.md)

O serviço de calendário em tenant lê as preferências sob SHARE depois da raiz e antes do item. A unidade já está protegida contra troca de fuso. Billing passa o calendário à quitação sem nova leitura. Ordering consulta o relógio do PostgreSQL após as esperas, aplica os limites de abertura, confirmação ou solicitação e grava instante e dia juntos. A preferência pode prolongar a retenção da raiz. A reserva é revertida se a espera exceder o limite do comando.

A V8 adiciona dois dias anuláveis com CHECK NOT VALID e cinco índices. Os guards preservam terminais antigos. Aplicar com a réplica parada e reiniciar com API e BFF compatíveis. Cada GET de reporting tem snapshot próprio em REPEATABLE READ somente leitura. Resumo, produtos, turnos, comandas e decisões usam até 6, 3, 6, 4 e 3 SELECTs de negócio respectivamente. Somam-se autenticação e pré-checagem no BFF. A lista de produtos agrupa antes de paginar e busca o último nome apenas para os produtos selecionados. A contagem encerra a leitura de produtos em duas consultas se a página estiver vazia. Para páginas com resultados, DISTINCT ON escolhe os últimos itens em conjunto. A CTE last_item materializa no máximo 100 resultados para evitar que o join percorra a ordenação inteira a cada produto. O custo de ordenar os candidatos e de descartar linhas em OFFSET profundo está nas [medições](slices/CD-009-medicoes.md).

O navegador solicita o resumo e a seção ativa em sequência, sem stream ou polling. O proxy protege a navegação antes do streaming. O BFF verifica o perfil antes de interpretar a query, descarta campos não contratados e preserva o cookie em indisponibilidade. O Spring repete a autorização e obtém o tenant da sessão.

## Execução e deploy

Localmente, `iniciar.ps1` prepara API e PostgreSQL via Docker Compose e inicia Next.js pelo npm. Em produção, frontend e BFF na Vercel, API em contêiner no Railway e PostgreSQL em rede privada. Apenas o stream longo vai diretamente do navegador à API. Validar CORS, expiração, buffering e reconexão no ambiente real antes do piloto. Segredos por ambiente. CI executa testes e builds antes de qualquer publicação.

``````

## docs/DOMAIN_AND_RULES.md

``````md
# Domínio e regras do v1

## Limite operacional até o CD-009

No [CD-009](slices/CD-009.md), gerente e proprietário consultam a própria unidade em Gestão → Relatórios. O dia muda no minuto de corte local. Semana começa na segunda-feira e pode atravessar o ano. Cada fato conserva a data operacional atribuída na gravação, inclusive quando o fuso ou o corte mudam.

- A venda pertence ao encerramento pago. O ticket médio usa o total com serviço por comanda paga, arredondado ao centavo por HALF_UP. O ranking usa a receita sem serviço e a quantidade líquida de todas as aprovações, inclusive anteriores à V8. O nome vem do último lançamento válido do período e a categoria é a atual.
- Cada recebimento pertence à confirmação e usa o valor aplicado após troco. Suprimentos e sangrias pertencem ao dia de cada movimento. O turno aparece pela abertura com todos os lançamentos. Conferir cada meio separadamente.
- Aprovações, exceções e rejeições pertencem ao dia da decisão. Comandas canceladas pertencem ao encerramento e ficam separadas das decisões. Um item aprovado em dois dias conta uma vez no intervalo conjunto.
- Cada grupo sem data fica fora dos totais e das listas daquele eixo. O aviso cobre a unidade inteira. Uma parcela datada continua visível mesmo quando falta o dia da venda. Ver [cenários medidos](slices/CD-009-medicoes.md).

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

``````

## docs/SLICES.md

``````md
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
| [CD-009](slices/CD-009.md) | Conferir vendas, recebimentos, turnos, produtos e histórico por período operacional, inclusive após meia-noite. [Medições locais](slices/CD-009-medicoes.md) |
| CD-010 | Homologar turno realista com concorrência, isolamento, queda de rede, recuperação, backup/restauração e testes em dispositivos da loja |

## Limite da demonstração

O pagamento único sem turno do CD-004 permanece identificável no histórico. A V6 do CD-007 verifica a correspondência com o subtotal e exige turno e data operacional nos pagamentos novos. As conferências excluem os pagamentos anteriores à V6.

A emissão de alertas após commit começa em CD-005. A autoria e a auditoria de cada ação entram junto com o respectivo fluxo.

``````

## docs/DESIGN_SYSTEM.md

``````md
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

## Relatórios

Em [Gestão → Relatórios](slices/CD-009.md), mostrar o dia operacional e a janela nominal da loja. Separar vendas, recebimentos e movimentos. Cada barra decorativa acompanha valor, contagem e percentual por escrito. Exibir o aviso de legado mesmo sem resultados. Manter os horários do resumo e da lista visíveis e pedir nova consulta se o calendário divergir.

Quando uma atualização falha, manter apenas os dados da mesma consulta, identificá-los como desatualizados e bloquear os detalhes e a impressão até a recuperação. Usar o fuso da unidade no histórico de cancelamentos e na conferência. A pré-conta inclui as observações dos itens e a situação do serviço congelado, sem motivos internos.

A tabela agrupa dados relacionados e vira cartões até 800 px. Os detalhes abrem em diálogo de leitura com retorno de foco. A folha compartilhada `operations/print.css` isola a cópia temporária em A4 ou 80 mm. Uma mudança de turno permite imprimir comanda terminal se todos os dados da comanda, inclusive o rótulo da mesa, continuam iguais. A [verificação local](slices/CD-009-medicoes.md) cobre 360, 820 e 1280 px.

## Dados e verificação

No [CD-005](slices/CD-005.md), as projeções operacionais reconciliam via REST ao abrir o SSE e ao receber sinais relevantes. Consultar a cada cinco segundos em aba visível apenas em contingência. Na cozinha, oferecer som opcional por gesto explícito e marcar chegadas ao vivo com borda e texto Novo por dez segundos. Usar uma leitura em voo por visão, descartar respostas antigas e preservar foco e edição. O horário agregado usa a leitura válida mais antiga entre as visões operacionais carregadas. Erros locais oferecem nova tentativa. Reservar foco automático para erros de comando e pendências. Nunca anunciar toda a lista a cada ciclo.

O catálogo carrega produtos e categorias em páginas de 100 ao abrir e atualizar. Agrupar por categoria em memória custa O(P + C) para P produtos e C categorias. A busca local evita uma requisição por tecla. A sacola revalida até 50 linhas com uma consulta por tipo de produto presente. O caixa carrega todas as páginas de ativos para buscar localmente. Esse custo cresce com o volume ativo a cada ciclo e a paginação pode mudar entre leituras. Medir o volume antes de ampliar o uso.

Conferir em 360, 820 e 1280 px com textos extensos, teclado, Escape e retorno de foco. Exercitar rede interrompida, reconfirmação de preço, mudança de revisão e retomada após recarga. Preservar o bloqueio de confirmação desatualizada. Executar lint, tipos, Vitest, build e a jornada Playwright do repositório.

``````

## README.md

``````md
# Comanda Digital

## Relatórios do [CD-009](docs/slices/CD-009.md)

Entre como proprietário ou gerente e abra **Gestão → Relatórios**. Hoje usa o fuso e o corte da unidade. Selecione Dia, Semana, Mês ou Ano e use Atualizar para consultar novamente. As vendas seguem o fechamento, os recebimentos seguem cada parcela e os turnos mostram toda a conferência pela abertura. Nas abas Comandas e Turnos, abra o detalhe para imprimir em A4 ou bobina de 80 mm.

A V8 mantém o histórico sem recalcular datas desconhecidas. Pare a réplica durante a migração e publique a API e o BFF correspondentes. O aviso de cobertura identifica os grupos excluídos. Consulte as [medições e limites da validação local](docs/slices/CD-009-medicoes.md). A CI CD-009 executa as verificações usuais. O ensaio de volume é separado e usa PostgreSQL descartável. Na base de 100.200 comandas, medimos a soma dos tempos de execução do EXPLAIN, sem latência HTTP. O ranking anual de 100 produtos passou de 6.024,062 para 4.853,234 ms (19,4% de redução). A consulta da página passou de 145.900 para 2.425 blocos temporários lidos. Com OFFSET 50.000, o ranking terminou em duas consultas. O tempo caiu de 4.143,395 para 2.313,909 ms com tamanho 1 e de 4.017,002 para 2.841,610 ms com tamanho 100.

O clean verify levou 4 min 40 s. Dos 168 testes Java, 167 passaram nessa etapa e o ReportingLoadTest passou na execução separada. Lint, checagem de tipos, 123 testes Vitest em 15 arquivos, build do Next.js e uma jornada Playwright no Chromium (3,6 minutos) passaram. A impressão física e a janela de bloqueio da migração em escala real seguem em aberto.

## Transferências e cancelamentos do [CD-008](docs/slices/CD-008.md)

Em **Salão → Comanda → Transferir mesa**, escolha uma mesa livre e confirme os dois rótulos. A origem fica livre ao confirmar a transação. A busca, a seleção e a sacola acompanham a comanda. Revise o rascunho antes de enviá-lo com a nova versão.

Use **Cancelar item** para solicitar uma quantidade e informar o motivo. A cozinha ou a lista de Prontos pausa toda a linha. O recebimento fica suspenso e o valor solicitado permanece na pré-conta. Em **Gestão → Cancelamentos**, gerente ou proprietário pode aprovar ou justificar a rejeição. A aprovação reduz apenas a quantidade válida. A rejeição retoma a produção no mesmo estágio. Para itens entregues, **Cancelar entregue por exceção** tem efeito imediato e exige gestão. Uma parcela confirmada impede qualquer cancelamento.

Se faltar a resposta, use **Verificar transferência**, **Verificar solicitação** ou **Verificar decisão** na mesma aba. A aplicação consulta o resultado repetindo a intenção original. Sair da conta apaga as intenções e os rascunhos locais. Após alteração, confira e reimprima a pré-conta.

**Atualização.** A V7 acrescenta duas tabelas, sem alterar V1–V6 ou recalcular vendas antigas. Publique API e BFF compatíveis juntos. Após a primeira solicitação, o binário anterior não conhece pausas nem quantidades canceladas e pode cobrar além do consumo válido. Valide a restauração do backup antes da atualização.

### Verificação local após a revisão em 30/12/2026

| Verificação | Resultado |
| --- | --- |
| Maven Wrapper · clean verify | 157 testes aprovados em 2 min 11 s, sem falhas, erros ou ignorados. JDK 25.0.4 com release 21 e PostgreSQL 17 via Testcontainers |
| npm run lint e npm run typecheck | Código 0 em ambos, sem diagnósticos |
| npm test | Vitest com 110 testes em 14 arquivos, todos aprovados em 19,99 s |
| npm run build | Next.js 16.5.3, compilação em 1,551 s, verificação de tipos em 3,9 s |
| .\testar-e2e.ps1 | Uma jornada Playwright aprovada em 2,8 min, Compose descartável removido |

O Chromium verificou as permissões em seis perfis e a jornada com garçom, cozinha, caixa e gerente em contextos separados. Exercitou a troca 01 → 12, a manutenção da busca e da sacola, a pausa de três unidades, a rejeição e uma nova solicitação aprovada. O caixa passou de R$ 18,00 para R$ 12,00. O painel foi conferido em 360, 820 e 1280 px. A cópia em mídia print e PDF de 80 mm e A4 inclui as quantidades e a decisão, sem o motivo interno. A suíte também cobre 15 s sem leitura periódica em conexão saudável e dois ciclos de contingência.

**Regressões da revisão.** O BFF mantém o HTTP 409 TABLE_IN_USE quando o destino já está ocupado. A estação pode encerrar a intenção e pedir outra mesa. O caixa identifica comandas encerradas sem consumo mesmo quando o percentual de serviço é nulo. A confirmação de turno revalida a leitura de forma síncrona e o detalhe no painel omite o atalho para a própria página.

Os testes exercitam cancelamento parcial e total de pizza com adicional, preservação do preço original e ambas as ordens de disputa entre transferência e envio. A decisão que vence o pagamento invalida a parcela enquanto o fechamento aguarda o turno. A auditoria separa os motivos das alterações e os testes procuram valores sentinela nos logs. KDS e Prontos são inspecionados recursivamente. A barreira SSE cobre rejeição, aprovação e transferência sem aviso de cozinha quando todas as quantidades válidas são zero.

### Custo e concorrência

[Planos e medições do PostgreSQL 17](docs/slices/CD-008-medicoes.md) em base sintética com 1.100 itens, 1.000 zerados e 100 pendentes. Cada coluna mostra p95 de 20 GETs locais por MockMvc e tamanho do JSON. Os três endpoints usaram três consultas por leitura nos dois tamanhos, incluindo uma de autenticação.

| Visão | 1 registro | 100 registros |
| --- | --- | --- |
| Cozinha | 30,18 ms · 559 B | 41,11 ms · 51.051 B |
| Pendentes | 22,84 ms · 754 B | 30,51 ms · 70.551 B |
| Histórico | 23,38 ms · 814 B | 31,67 ms · 76.452 B |

O detalhe passou de quatro para seis consultas de negócio com os dois históricos. Com autenticação foram sete, inclusive com 100 parcelas. O relatório de turno manteve cinco. O painel pagina antes de buscar a composição por IDs distintos. A contagem da fila ainda examinou 1.100 candidatos e consultou o índice cancellation_by_item 1.100 vezes dentro da mesma instrução (4,689 ms). Os planos de seleção de IDs usaram varredura sequencial com ordenação em Pendentes (0,283 ms) e leitura reversa de cancellation_history no Histórico (0,145 ms). Medir a distribuição real de itens zerados antes de decidir por um saldo materializado, que exigiria manter outro estado a cada aprovação.

Em AdjustmentTest, as barreiras de mesa observadas por pg_blocking_pids levaram 50–317 ms para formar fila e 17–172 ms da liberação até a conclusão. As barreiras de item levaram 35–45 ms e 17–36 ms. A suíte cobre transferências opostas, mudança de origem durante aquisição, abertura, desativação, renomeação, pizza, conta, pagamento, decisão concorrente, entrega e preparo. A espera é induzida em teste. Esses números não estimam a latência de uma loja.

**Limites da evidência.** As verificações locais cobrem cenários dos critérios 01–14. Os planos isolam trechos de seleção e contagem. A amostra não mede carga sustentada, memória de históricos extensos ou todas as combinações possíveis de concorrência. Impressoras físicas, prévia nativa e paginação de documentos longos aguardam homologação. O workflow CD-008 repetia as verificações no GitHub Actions a cada push e pull request.

## Caixa e recebimentos do [CD-007](docs/slices/CD-007.md)

Em **Caixa**, abra um turno com fundo explícito, inclusive zero. Consulte o consumo e imprima a pré-conta mesmo sem turno. Na primeira parcela escolha o serviço e informe meio e valor. O percentual e a escolha ficam congelados. Cada parcela usa uma chave própria. Em dinheiro, devolva o troco exibido. Para dividir o saldo, informe o número de pessoas. A divisão é apenas uma simulação.

O proprietário habilita o recebimento pelo garçom em **Gestão → Configurações**. No salão use **Comanda → Receber**. Uma parcial deixa a mesa fechando. Para quitar com preparo pendente, somente gerente ou proprietário podem justificar a exceção. O balcão aceita pagamento antes do preparo. Em perda de resposta use **Verificar pagamento**, **Verificar abertura**, **Verificar movimento** ou **Verificar fechamento** na mesma aba. Se a permissão mudou, peça conferência antes de repetir uma cobrança.

Em **Conferir e fechar**, preencha os quatro meios, incluindo zeros. Dinheiro esperado soma fundo, aplicado em dinheiro e suprimentos e desconta sangrias. O troco já foi descontado. Uma mudança exige revisar novamente os lançamentos. Acesse **Última conferência** para reimprimir. Na bobina selecione papel de 80 mm no sistema e confira margens e cabeçalhos.

**Migração.** Pare a réplica e valide uma restauração de backup antes da V6. A verificação de integridade interrompe a migração em caso de divergência. Pagamentos antigos permanecem sem turno nem data operacional e fora da conferência. Preserve os dois CHECKs NOT VALID enquanto houver legado. Após o primeiro recebimento novo, voltar só o binário é incompatível.

### Evidências locais do CD-007 em 29/12/2026

| Verificação | Resultado |
| --- | --- |
| `mvnw.cmd clean verify` | BUILD SUCCESS em 5 min 41 s. 134 testes, 0 falhas, 0 erros e 0 ignorados. JDK 25.0.4 com release 21 e PostgreSQL 17.11 via Testcontainers |
| `npm run lint` | ESLint concluído com código 0, sem diagnósticos |
| `npm run typecheck` | TypeScript concluído com código 0, sem diagnósticos |
| `npm test` | 100 testes aprovados em 14 arquivos Vitest, 75,31 s |
| `npm run build` | Next.js 16.5.3 com Turbopack. Compilação em 6,0 s, geração de 9 páginas estáticas e rotas dinâmicas concluída |
| `.\testar-e2e.ps1` | Playwright em produção local, 1 jornada aprovada em 3,5 min (3,4 min de teste), código 0. Compose descartável removido com o volume |

**Navegador.** A matriz verifica as cinco rotas de turno em seis perfis. Cada perfil autorizado abre e fecha um turno vazio antes da jornada operacional. A jornada cobre 360, 820 e 1280 px, recuperação de pagamento após perda de resposta, parcial pelo garçom, quitação pelo gestor com troco, alteração concorrente por suprimento e preservação dos valores contados. O teste intercepta window.print, conserva uma cópia do documento e usa mídia print e PDF no Chromium para pré-conta e conferência em A4 e 80 mm. Verifica foco, presença do conteúdo e largura. A prévia nativa do sistema e a paginação de documentos extensos não foram inspecionadas manualmente.

**Banco.** AdministrationTest preserva os dados de duas lojas em V4 → V5 → V6, interrompe a migração com quitação inconsistente e repete a partida. RegisterTest reproduz o total de R$ 171,60, troco de R$ 8,40, esperado de R$ 181,60 e falta de R$ 1,60. Exercita quatro meios em dois turnos, revogação, reservas legadas e restrições SQL. OrderingTest cobre a perda de privilégio de exceção e a concorrência com lotes. EventTest verifica a separação dos canais com uma barreira de lote permitido na cozinha.

**Medições locais após o patch de revisão.** RegisterTest.plans usou pg_stat_statements para medir cada GET, incluindo a autenticação. O detalhe da comanda e o relatório de turno fizeram 5 SELECTs cada, tanto sem lançamentos quanto com 100 parcelas e 10.000 movimentos. Os testes exigem contagem constante e teto de 5. As consultas de consumo, pagamentos, contexto e movimentos permanecem separadas.

Após ANALYZE nas duas tabelas, EXPLAIN (ANALYZE, BUFFERS) mostrou varredura sequencial e ordenação em memória para 100 parcelas (79 estimadas, 38 kB, 3 blocos em cache, 0,196 ms). Para 10.000 movimentos foram 9.997 linhas estimadas, varredura sequencial e HashAggregate (24 kB, 154 blocos em cache, 6,099 ms). Os filtros selecionaram grande parte da base sintética. O plano não justifica remover os índices usados em consultas mais seletivas. Reavaliar em uma base com muitos turnos por loja.

As barreiras com pg_blocking_pids mediram o tempo até formar a fila e o intervalo entre liberação e conclusão, em milissegundos. A disputa de abertura levou 80/88, a de preferências 125/56 e as duas ordens de movimento e fechamento 56/40 e 55/72. As três disputas pela comanda, incluindo envio de pizza, levaram 106/80, 130/150 e 259/123. São amostras de espera induzida. Outra prova reteve a primeira comanda enquanto o pagamento da segunda confirmou no mesmo turno.

**Regressões da revisão.** RegisterTest cobre o detalhe pré-V6 sem inclusão no turno, parcial de mesa pendente pelo garçom, rejeição de exceção em parcial e imutabilidade do serviço. A simulação de legado e o isolamento do CHECK de turno usam DDL com rollback restrita ao Testcontainers. Movimentos compensados invalidam a prévia. Falhas forçadas na auditoria e no resultado do fechamento revertem a conferência e liberam a chave. No salão, o 403 definitivo da verificação limpa a intenção e mantém o aviso para conferir antes de cobrar. A sangria abre sem dados do suprimento cancelado. A impressão permite quebra entre parcelas.

**Limites da verificação.** A suíte cobre cenários representativos dos critérios 01–14. Ainda faltam uma matriz exaustiva de falhas e interleavings, comparação completa de memória, bytes e latências com dados de operação, validação da janela de migração e homologação de impressoras físicas. Os resultados desta seção são locais. O workflow CD-007 executa as verificações remotas a cada push e pull request.

Os resultados abaixo dos slices anteriores descrevem as versões da época. As regras de pagamento do CD-007 incorporam a suspensão por pendência do CD-008.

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

O Flyway aplica as migrations até a V8 na partida. A V7 preserva as linhas enviadas e cria os históricos de transferência e cancelamento. A V6 cria os turnos e preserva a quitação anterior. A V5 adiciona o catálogo de pizzas e preserva os itens anteriores como SIMPLE. A V4 adiciona comandas, lotes, itens, pagamentos e reservas de idempotência sem criar consumo retroativo. Em bases V1 o nome cadastral é preservado, o de exibição recebe o nome sem espaços nas pontas e o slug recebe `unit-<uuid>`. O fuso inicial é `America/Sao_Paulo`. Os horários de criação e edição refletem a migração, pois os originais são desconhecidos. Confira os fusos antes da operação. A V3 inicia a revisão de cadastro das contas em zero e preserva os dados da V2, inclusive a versão de autenticação. Não há criação retroativa de proprietários ou eventos.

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

Para repetir a demonstração com o CD-007, abra o turno antes de receber e escolha **Sem serviço** para conservar os valores do exemplo.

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

``````

## .github/workflows/ci.yml

``````yml
name: CD-009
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

``````

## comanda-digital-backend/pom.xml

``````xml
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

``````

## comanda-digital-backend/src/main/java/br/com/comanda/reporting/ReportController.java

``````java
package br.com.comanda.reporting;

import br.com.comanda.identity.Account;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
record ReportController(Reports reports) {
    @GetMapping("/reports/{view:summary|products|orders|shifts|cancellations}")
    Object read(@AuthenticationPrincipal Account account,@PathVariable String view,HttpServletRequest request) {
        if (request.getContentLengthLong()>0 || request.getHeader("Transfer-Encoding")!=null) throw ReportQuery.invalid();
        return reports.read(account.tenantId(),view,ReportQuery.parse(view,request.getQueryString()));
    }
}

``````

## comanda-digital-backend/src/main/java/br/com/comanda/reporting/ReportQuery.java

``````java
package br.com.comanda.reporting;

import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.BusinessCalendar;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

record ReportQuery(String period,LocalDate date,int page,int size,String status,String serviceType) {
    private static final DateTimeFormatter CUT=DateTimeFormatter.ofPattern("HH:mm",Locale.ROOT);

    record Context(String period,LocalDate date,LocalDate today,LocalDate startDate,LocalDate endDateExclusive,
                   Instant queriedAt,String timezone,String businessDayStart) {}

    static ApiFailure invalid() {
        return new ApiFailure(400,"VALIDATION_ERROR","Confira os parâmetros do relatório.");
    }

    static ReportQuery parse(String view,String raw) {
        var allowed=new HashSet<>(Set.of("date","period"));
        if (!view.equals("summary")) allowed.addAll(Set.of("page","size"));
        if (view.equals("orders")) allowed.addAll(Set.of("status","serviceType"));
        var values=new HashMap<String,String>();
        try {
            if (raw!=null) for (String pair:raw.split("&",-1)) {
                String[] parts=pair.split("=",2);
                if (parts.length!=2) throw invalid();
                String key=URLDecoder.decode(parts[0],StandardCharsets.UTF_8);
                String value=URLDecoder.decode(parts[1],StandardCharsets.UTF_8);
                if (!allowed.remove(key) || value.isBlank()) throw invalid();
                values.put(key,value);
            }
            String period=values.getOrDefault("period","DAY"),date=values.get("date");
            String status=values.get("status"),service=values.get("serviceType");
            if (!period.matches("DAY|WEEK|MONTH|YEAR") || date!=null && !date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")
                    || status!=null && !status.matches("CLOSED|CANCELLED") || service!=null && !service.matches("TABLE|COUNTER"))
                throw invalid();
            return new ReportQuery(period,date==null?null:LocalDate.parse(date),
                    number(values.getOrDefault("page","0"),0,21474836),
                    number(values.getOrDefault("size","20"),1,100),status,service);
        } catch (IllegalArgumentException | DateTimeException ex) { throw invalid(); }
    }

    private static int number(String text,int min,int max) {
        if (!text.matches("[0-9]+")) throw invalid();
        int n=Integer.parseInt(text);
        if (n<min || n>max) throw invalid();
        return n;
    }

    Context context(Instant at,BusinessCalendar calendar) {
        LocalDate today=calendar.day(at),anchor=date==null?today:date;
        LocalDate start=switch(period) {
            case "WEEK" -> anchor.with(DayOfWeek.MONDAY);
            case "MONTH" -> anchor.withDayOfMonth(1);
            case "YEAR" -> anchor.withDayOfYear(1);
            default -> anchor;
        };
        LocalDate end=switch(period) {
            case "WEEK" -> start.plusWeeks(1);
            case "MONTH" -> start.plusMonths(1);
            case "YEAR" -> start.plusYears(1);
            default -> start.plusDays(1);
        };
        if (start.getYear()<1 || end.getYear()>9999) throw invalid();
        return new Context(period,anchor,today,start,end,at,calendar.zone().getId(),calendar.cut().format(CUT));
    }
}

``````

## comanda-digital-backend/src/main/java/br/com/comanda/reporting/Reports.java

``````java
package br.com.comanda.reporting;

import br.com.comanda.tenant.BusinessCalendar;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
public class Reports {
    private final NamedParameterJdbcTemplate db;

    public Reports(NamedParameterJdbcTemplate db) { this.db=db; }

    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object read(UUID tenant,String view,ReportQuery query) {
        var context=db.queryForObject("""
                select clock_timestamp(),timezone,business_day_start from tenant t
                join tenant_settings s on s.tenant_id=t.id where t.id=:tenant
                """,Map.of("tenant",tenant),(rs,n)->query.context(rs.getTimestamp(1).toInstant(),
                new BusinessCalendar(ZoneId.of(rs.getString(2)),rs.getObject(3,LocalTime.class))));
        var report=new ReportSnapshot(db,tenant,context,query);
        return switch(view) {
            case "summary" -> report.summary();
            case "products" -> report.products();
            case "orders" -> report.orders();
            case "shifts" -> report.shifts();
            case "cancellations" -> report.decisions();
            default -> throw ReportQuery.invalid();
        };
    }
}

``````

## comanda-digital-backend/src/main/java/br/com/comanda/reporting/ReportSnapshot.java

``````java
package br.com.comanda.reporting;

import java.math.*;
import java.sql.Timestamp;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

final class ReportSnapshot {
    private static final List<String> METHODS=List.of("CASH","PIX","CREDIT_CARD","DEBIT_CARD");
    private static final String ORDERS="""
            from customer_order o where o.tenant_id=:tenant and o.status in ('CLOSED','CANCELLED')
            and o.closed_operational_date>=:start and o.closed_operational_date<:end
            """;
    private static final String DECISIONS="""
            from cancellation_request r where r.tenant_id=:tenant and r.status in ('APPROVED','REJECTED')
            and r.decided_operational_date>=:start and r.decided_operational_date<:end
            """;
    private static final String SHIFTS="""
            from cash_register_shift where tenant_id=:tenant and operational_date>=:start and operational_date<:end
            """;
    private static final String LIMIT=" limit :size offset :offset ";
    private static final String LINES="""
            select b.order_id,i.tenant_id,i.id,i.product_id,b.sent_at,
                   i.unit_price_snapshot,i.quantity-a.qty as valid
            from roots o join order_batch b on b.tenant_id=o.tenant_id and b.order_id=o.id
            join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
            left join lateral (
              select coalesce(sum(r.quantity),0) qty from cancellation_request r
              where r.tenant_id=i.tenant_id and r.order_item_id=i.id and r.status='APPROVED'
            ) a on true
            """;
    private static final String SUBTOTALS="""
            select order_id,sum(unit_price_snapshot*valid) subtotal,bool_or(valid<0) invalid_quantity from lines group by order_id
            """;
    private static final String RANGE=" tenant_id=:tenant and operational_date>=:start and operational_date<:end ";
    private final NamedParameterJdbcTemplate db;
    private final ReportQuery.Context context;
    private final ReportQuery query;
    private final Map<String,Object> params=new HashMap<>();

    ReportSnapshot(NamedParameterJdbcTemplate db,UUID tenant,ReportQuery.Context context,ReportQuery query) {
        this.db=db;
        this.context=context;
        this.query=query;
        params.put("tenant",tenant);
        params.put("start",context.startDate());
        params.put("end",context.endDateExclusive());
        params.put("size",query.size());
        params.put("offset",(long)query.page()*query.size());
    }

    private static long count(long n) {
        if (n<0 || n>9007199254740991L) throw new ArithmeticException();
        return n;
    }

    private static String money(BigDecimal amount) { return amount.setScale(2).toPlainString(); }

    static String ticket(BigDecimal total,long orders) {
        return orders==0?"0.00":money(total.divide(BigDecimal.valueOf(orders),2,RoundingMode.HALF_UP));
    }

    private long total(String sql) { return count(db.queryForObject(sql,params,Long.class)); }

    private Map<String,Object> page(long total,List<?> items) {
        return Map.of("context",context,"page",query.page(),"size",query.size(),"totalElements",total,"items",items);
    }

    private List<Map<String,Object>> rows(String sql) {
        var rows=db.queryForList(sql,params);
        for (var row:rows) row.replaceAll((key,value)->switch(value) {
            case BigDecimal amount -> money(amount);
            case Timestamp at -> at.toInstant();
            case java.sql.Date date -> date.toLocalDate();
            case Long n -> count(n);
            case null, default -> value;
        });
        return rows;
    }

    Object summary() {
        var sales=db.queryForMap("with roots as (select * "+ORDERS+"), lines as ("+LINES+"), amounts as ("+SUBTOTALS+"""
                )
                select count(*) filter(where status='CLOSED') n,
                  count(*) filter(where status='CLOSED' and service_type='TABLE') tables,
                  count(*) filter(where status='CANCELLED') cancelled,
                  coalesce(sum(subtotal),0) subtotal,coalesce(sum(service_fee_amount_snapshot),0) fee,
                  bool_or(invalid_quantity or status='CLOSED' and service_fee_amount_snapshot is null or
                    status='CANCELLED' and (coalesce(subtotal,0)<>0 or coalesce(service_fee_amount_snapshot,0)<>0)) invalid
                from roots left join amounts on order_id=id
                """,params);
        if (Boolean.TRUE.equals(sales.get("invalid"))) throw new IllegalStateException();
        long n=count((long)sales.get("n")),tables=(long)sales.get("tables");
        BigDecimal subtotal=(BigDecimal)sales.get("subtotal"),fee=(BigDecimal)sales.get("fee"),sum=subtotal.add(fee);
        var methods=methods(payments(false),null);
        var cancelled=rows("with decisions as (select * "+DECISIONS+"""
                )
                select count(*) filter(where status='APPROVED') "approvedCount",
                  count(distinct order_item_id) filter(where status='APPROVED') "distinctItemCount",
                  coalesce(sum(r.quantity) filter(where status='APPROVED'),0) "cancelledQuantity",
                  coalesce(sum(r.quantity*i.unit_price_snapshot) filter(where status='APPROVED'),0) "cancelledAmount",
                  count(*) filter(where delivered_exception) "deliveredExceptionCount",
                  count(*) filter(where status='REJECTED') "rejectedCount"
                from decisions r join order_item i on i.tenant_id=r.tenant_id and i.id=r.order_item_id
                """).getFirst();
        cancelled.put("cancelledOrderCount",count((long)sales.get("cancelled")));
        var undated=db.queryForMap("""
                select exists(select from customer_order where tenant_id=:tenant and status='CLOSED'
                    and closed_operational_date is null) "hasClosedOrders",
                  exists(select from customer_order where tenant_id=:tenant and status='CANCELLED'
                    and closed_operational_date is null) "hasCancelledOrders",
                  exists(select from payment where tenant_id=:tenant and status='CONFIRMED'
                    and operational_date is null) "hasConfirmedPayments",
                  exists(select from cancellation_request where tenant_id=:tenant and status in ('APPROVED','REJECTED')
                    and decided_operational_date is null) "hasDecisions"
                """,params);
        return Map.of("context",context,"undated",undated,"cancellations",cancelled,
                "sales",Map.of("closedCount",n,"tableCount",tables,"counterCount",n-tables,"subtotal",money(subtotal),
                        "serviceFeeAmount",money(fee),"total",money(sum),"averageTicket",ticket(sum,n)),
                "receipts",Map.of("methods",methods,"paymentCount",count(methods.stream().mapToLong(Method::paymentCount).sum()),
                        "appliedAmount",money(methods.stream().map(m->new BigDecimal(m.appliedAmount)).reduce(BigDecimal.ZERO,BigDecimal::add))),
                "movements",movements(false).getOrDefault(null,EMPTY));
    }

    Object products() {
        String base="with roots as (select tenant_id,id "+ORDERS+" and status='CLOSED'), lines as ("+LINES+") ";
        long total=total(base+"select case when bool_or(valid<0) then -1 else count(distinct product_id) filter(where valid>0) end from lines");
        if (total==0 || (long)query.page()*query.size()>=total) return page(total,List.of());
        var items=rows(base+"""
                , ranked as materialized (
                  select tenant_id,product_id,sum(valid)::bigint units,sum(unit_price_snapshot*valid) revenue
                  from lines where valid>0 group by tenant_id,product_id
                  order by revenue desc,units desc,product_id limit :size offset :offset
                ), last_item as materialized (
                  select distinct on (l.product_id) l.tenant_id,l.product_id,l.id
                  from lines l join ranked page on page.tenant_id=l.tenant_id and page.product_id=l.product_id
                  where l.valid>0
                  order by l.product_id,l.sent_at desc,l.id desc
                )
                select p.id "productId",snapshot.product_name_snapshot "productName",snapshot.item_type "itemType",
                       c.name "currentCategoryName",r.units "validQuantity",r.revenue
                from ranked r join product p on p.tenant_id=r.tenant_id and p.id=r.product_id
                join category c on c.tenant_id=p.tenant_id and c.id=p.category_id
                join last_item on last_item.tenant_id=r.tenant_id and last_item.product_id=r.product_id
                join order_item snapshot on snapshot.tenant_id=r.tenant_id and snapshot.id=last_item.id
                order by revenue desc,units desc,r.product_id
                """);
        return page(total,items);
    }

    Object decisions() {
        long total=total("select count(*) "+DECISIONS);
        return page(total,rows("with decisions as (select * "+DECISIONS+
                " order by decided_operational_date desc,decided_at desc,id desc"+LIMIT+"""
                )
                select r.id "requestId",o.id "orderId",o.number,i.product_name_snapshot "productName",r.quantity,r.status,
                  r.delivered_exception "deliveredException",
                  case when r.status='APPROVED' then i.unit_price_snapshot*r.quantity else 0.00 end "cancelledAmount",
                  r.requested_at "requestedAt",a.name "requestedByName",r.decided_operational_date "decidedOperationalDate",
                  r.decided_at "decidedAt",d.name "decidedByName"
                from decisions r join order_item i on i.tenant_id=r.tenant_id and i.id=r.order_item_id
                join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                join customer_order o on o.tenant_id=b.tenant_id and o.id=b.order_id
                join user_account a on a.tenant_id=r.tenant_id and a.id=r.requested_by
                join user_account d on d.tenant_id=r.tenant_id and d.id=r.decided_by
                order by r.decided_operational_date desc,r.decided_at desc,r.id desc
                """));
    }

    private void ids(List<Map<String,Object>> items,String key) {
        var ids=items.stream().map(row->(UUID)row.get(key)).toList();
        params.put("ids",ids);
    }

    Object orders() {
        String filter=ORDERS;
        if (query.status()!=null) { filter+=" and o.status=:status"; params.put("status",query.status()); }
        if (query.serviceType()!=null) { filter+=" and o.service_type=:type"; params.put("type",query.serviceType()); }
        long total=total("select count(*) "+filter);
        var items=rows("with roots as (select * "+filter+" order by closed_operational_date desc,closed_at desc,id desc"+LIMIT+"""
                )
                select o.id "orderId",o.number,o.service_type "serviceType",t.label "tableLabel",o.customer_label "customerLabel",
                  o.closed_operational_date "closedOperationalDate",o.closed_at "closedAt",o.status,
                  o.service_fee_amount_snapshot "serviceFeeAmount"
                from roots o left join dining_table t on t.tenant_id=o.tenant_id and t.id=o.table_id
                order by o.closed_operational_date desc,o.closed_at desc,o.id desc
                """);
        if (!items.isEmpty()) {
            ids(items,"orderId");
            Map<UUID,BigDecimal> amounts=new HashMap<>();
            db.query("with roots as (select tenant_id,id from customer_order where tenant_id=:tenant and id in (:ids)), lines as ("
                    +LINES+") "+SUBTOTALS,params,rs->{
                if (rs.getBoolean("invalid_quantity")) throw new IllegalStateException();
                amounts.put(rs.getObject(1,UUID.class),rs.getBigDecimal(2));
            });
            for (var item:items) {
                var amount=amounts.getOrDefault(item.get("orderId"),BigDecimal.ZERO);
                if ("CANCELLED".equals(item.get("status"))) {
                    item.putIfAbsent("serviceFeeAmount","0.00");
                    if (amount.signum()!=0 || !"0.00".equals(item.get("serviceFeeAmount"))) throw new IllegalStateException();
                }
                item.put("subtotal",money(amount));
                item.put("total",money(amount.add(new BigDecimal((String)item.get("serviceFeeAmount")))));
            }
        }
        return page(total,items);
    }

    private record Method(String method,long paymentCount,String appliedAmount) {}
    private record Movements(String depositAmount,String withdrawalAmount) {}
    private static final Movements EMPTY=new Movements("0.00","0.00");
    private static final String BY_SHIFT=" tenant_id=:tenant and shift_id in (:ids) ";

    private Map<UUID,Map<String,Method>> payments(boolean shifts) {
        Map<UUID,Map<String,Method>> result=new HashMap<>();
        db.query("select "+(shifts?"shift_id":"cast(null as uuid)")+",method,count(*),sum(applied_amount) from payment where "
                +(shifts?BY_SHIFT:RANGE)+" and status='CONFIRMED' group by 1,2",params,rs->{
            String method=rs.getString(2);
            result.computeIfAbsent(rs.getObject(1,UUID.class),k->new HashMap<>())
                    .put(method,new Method(method,count(rs.getLong(3)),money(rs.getBigDecimal(4))));
        });
        return result;
    }

    private List<Method> methods(Map<UUID,Map<String,Method>> all,UUID id) {
        var byMethod=all.getOrDefault(id,Map.of());
        return METHODS.stream().map(m->byMethod.getOrDefault(m,new Method(m,0,"0.00"))).toList();
    }

    private Map<UUID,Movements> movements(boolean shifts) {
        Map<UUID,Movements> result=new HashMap<>();
        db.query("select "+(shifts?"shift_id":"cast(null as uuid)")+"""
                ,coalesce(sum(amount) filter(where type='DEPOSIT'),0),coalesce(sum(amount) filter(where type='WITHDRAWAL'),0)
                from cash_register_movement where
                """+(shifts?BY_SHIFT:RANGE)+" group by 1",params,rs->{
            result.put(rs.getObject(1,UUID.class),new Movements(money(rs.getBigDecimal(2)),money(rs.getBigDecimal(3))));
        });
        return result;
    }

    Object shifts() {
        long total=total("select count(*) "+SHIFTS);
        var items=rows("with shifts as (select * "+SHIFTS+" order by operational_date desc,opened_at desc,id desc"+LIMIT+"""
                )
                select s.id "shiftId",s.operational_date "operationalDate",s.status,s.opened_at "openedAt",
                       a.name "openedByName",s.closed_at "closedAt",c.name "closedByName",s.opening_float "openingFloat"
                from shifts s join user_account a on a.tenant_id=s.tenant_id and a.id=s.opened_by
                left join user_account c on c.tenant_id=s.tenant_id and c.id=s.closed_by
                order by s.operational_date desc,s.opened_at desc,s.id desc
                """);
        if (!items.isEmpty()) {
            ids(items,"shiftId");
            var payments=payments(true);
            var movements=movements(true);
            Map<UUID,List<Map<String,Object>>> lines=new HashMap<>();
            for (var line:rows("""
                    select shift_id,method,expected_amount "expectedAmount",counted_amount "countedAmount",
                           difference_amount "differenceAmount" from shift_reconciliation where
                    """+BY_SHIFT)) {
                lines.computeIfAbsent((UUID)line.remove("shift_id"),k->new ArrayList<>()).add(line);
            }
            for (var item:items) {
                UUID id=(UUID)item.get("shiftId");
                var reconciliation=lines.getOrDefault(id,new ArrayList<>());
                reconciliation.sort(Comparator.comparingInt(l->METHODS.indexOf(l.get("method"))));
                if (reconciliation.size()!=("OPEN".equals(item.get("status"))?0:4)) throw new IllegalStateException();
                item.put("methods",methods(payments,id));
                item.put("movements",movements.getOrDefault(id,EMPTY));
                item.put("reconciliation",reconciliation);
            }
        }
        return page(total,items);
    }
}

``````

## comanda-digital-backend/src/main/resources/db/migration/V1__identity.sql

``````sql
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

``````

## comanda-digital-backend/src/main/resources/db/migration/V2__tenant_administration.sql

``````sql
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

``````

## comanda-digital-backend/src/main/resources/db/migration/V3__store_management.sql

``````sql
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

``````

## comanda-digital-backend/src/main/resources/db/migration/V4__ordering_and_basic_checkout.sql

``````sql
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

``````

## comanda-digital-backend/src/main/resources/db/migration/V5__pizza_catalog_and_snapshots.sql

``````sql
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

``````

## comanda-digital-backend/src/main/resources/db/migration/V6__cash_register_and_settlement.sql

``````sql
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

``````

## comanda-digital-backend/src/main/resources/db/migration/V7__transfers_and_cancellations.sql

``````sql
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

``````

## comanda-digital-backend/src/main/resources/db/migration/V8__operational_reporting.sql

``````sql
ALTER TABLE customer_order ADD COLUMN closed_operational_date date,
 ADD CONSTRAINT ck_order_closed_day CHECK (
 (status IN ('CLOSED','CANCELLED')) = (closed_operational_date IS NOT NULL)
 AND isfinite(closed_operational_date)) NOT VALID;

ALTER TABLE cancellation_request ADD COLUMN decided_operational_date date,
 ADD CONSTRAINT ck_request_decided_day CHECK (
 (status IN ('APPROVED','REJECTED')) = (decided_operational_date IS NOT NULL)
 AND isfinite(decided_operational_date)) NOT VALID;

CREATE OR REPLACE FUNCTION guard_service() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 IF OLD.closed_operational_date IS NOT NULL OR OLD.status IN ('CANCELLED','CLOSED') OR OLD.service_fee_applied IS NOT NULL AND
    (NEW.service_fee_applied,NEW.service_fee_percentage_snapshot,NEW.service_fee_amount_snapshot)
    IS DISTINCT FROM (OLD.service_fee_applied,OLD.service_fee_percentage_snapshot,OLD.service_fee_amount_snapshot)
 THEN RAISE EXCEPTION 'Frozen settlement'; END IF;
 RETURN NEW;
END $$;

CREATE OR REPLACE FUNCTION guard_cancellation() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 IF TG_OP='INSERT' THEN
   IF (NEW.status='REQUESTED' AND NEW.decided_operational_date IS NULL) OR
      (NEW.delivered_exception AND NEW.status='APPROVED' AND NEW.decided_operational_date IS NOT NULL) THEN RETURN NEW; END IF;
 ELSIF OLD.decided_operational_date IS NULL AND NEW.decided_operational_date IS NOT NULL
   AND OLD.status='REQUESTED' AND NEW.status IN ('APPROVED','REJECTED')
   AND (OLD.id,OLD.tenant_id,OLD.order_item_id,OLD.quantity,OLD.reason,OLD.delivered_exception,OLD.requested_by,OLD.requested_at)
    IS NOT DISTINCT FROM
       (NEW.id,NEW.tenant_id,NEW.order_item_id,NEW.quantity,NEW.reason,NEW.delivered_exception,NEW.requested_by,NEW.requested_at)
 THEN RETURN NEW;
 END IF;
 RAISE EXCEPTION 'Invalid cancellation transition' USING ERRCODE='23514';
END $$;

CREATE INDEX report_orders ON customer_order(tenant_id,closed_operational_date DESC,closed_at DESC,id DESC)
 WHERE status IN ('CLOSED','CANCELLED');
CREATE INDEX report_payments ON payment(tenant_id,operational_date,method);
CREATE INDEX report_shifts ON cash_register_shift(tenant_id,operational_date DESC,opened_at DESC,id DESC);
CREATE INDEX report_movements ON cash_register_movement(tenant_id,operational_date,type);
CREATE INDEX report_decisions ON cancellation_request(tenant_id,decided_operational_date DESC,decided_at DESC,id DESC)
 WHERE status IN ('APPROVED','REJECTED');

``````

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/BusinessCalendar.java

``````java
package br.com.comanda.tenant;

import java.time.*;

public record BusinessCalendar(ZoneId zone, LocalTime cut) {
    public LocalDate day(Instant at) {
        var local=at.atZone(zone);
        return local.toLocalDate().minusDays(local.toLocalTime().isBefore(cut)?1:0);
    }
}

``````

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/CalendarService.java

``````java
package br.com.comanda.tenant;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public record CalendarService(JdbcTemplate db) {
    public record Preferences(BusinessCalendar calendar,boolean waiter,BigDecimal rate) {}

    // A unidade já está estável. Esta leitura bloqueia apenas a preferência.
    public Preferences preferences(UUID tenant) {
        return db.queryForObject("""
                select timezone,business_day_start,allow_waiter_close_order,service_fee_percentage
                from tenant_settings s join tenant t on t.id=s.tenant_id where s.tenant_id=? for share of s
                """,(rs,n)->new Preferences(new BusinessCalendar(ZoneId.of(rs.getString(1)),rs.getObject(2,LocalTime.class)),
                rs.getBoolean(3),rs.getBigDecimal(4)),tenant);
    }

    public BusinessCalendar lock(UUID tenant) { return preferences(tenant).calendar(); }
}

``````

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/Settings.java

``````java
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

``````

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/StoreCommands.java

``````java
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

``````

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/TenantService.java

``````java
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

``````

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Commands.java

``````java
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

``````

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/OrderController.java

``````java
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

``````

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Orders.java

``````java
package br.com.comanda.ordering;

import br.com.comanda.audit.Audit;
import br.com.comanda.ordering.Commands.Context;
import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.StoreCommands;
import br.com.comanda.tenant.BusinessCalendar;
import br.com.comanda.tenant.CalendarService;
import java.sql.Timestamp;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public record Orders(JdbcTemplate db, Audit audit, CalendarService calendars, org.springframework.context.ApplicationEventPublisher events) {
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

    public Map<String,Object> settle(Context ctx,Order order,ServiceFee fee,boolean end,Timestamp at,BusinessCalendar calendar) {
        Timestamp closed=end?closingTime(ctx,order,at):null;
        String next=end?"CLOSED":"CLOSING";
        db.update("""
                update customer_order set status=?,version=version+1,service_fee_applied=?,
                service_fee_percentage_snapshot=?,service_fee_amount_snapshot=?,closed_by=?,
                closed_at=?,closed_operational_date=? where tenant_id=? and id=?
                """,next,fee.applied,fee.percentage,fee.amount,end?ctx.actor():null,closed,
                end?calendar.day(closed.toInstant()):null,ctx.tenant(),order.id);
        if (end) event(ctx,order,next,"ORDER_CLOSED",null);
        return order.state(next,order.version+1);
    }

    private Timestamp closingTime(Context ctx,Order order,Timestamp confirmation) {
        return db.queryForObject("""
                select greatest(clock_timestamp(),opened_at,cast(? as timestamptz))
                from customer_order where tenant_id=? and id=?
                """,Timestamp.class,confirmation,ctx.tenant(),order.id);
    }

    private Map<String,Object> transition(Context ctx,Order order,String next,String reason) {
        boolean end=next.equals("CLOSED") || next.equals("CANCELLED");
        var calendar=end?calendars.lock(ctx.tenant()):null;
        Timestamp closed=end?closingTime(ctx,order,null):null;
        db.update("""
                update customer_order set status=?,version=version+1,cancellation_reason=?,closed_by=?,
                closed_at=?,closed_operational_date=? where tenant_id=? and id=?
                """,next,reason,end?ctx.actor():null,closed,end?calendar.day(closed.toInstant()):null,ctx.tenant(),order.id);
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

``````

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Adjustments.java

``````java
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
            var order=orders.acquire(c,r.orderId,false);
            var calendar=r.deliveredException?orders.calendars().lock(c.tenant()):null;
            var line=lockItem(c,order,item);
            if (line.delivered() && actor.role().equals("WAITER")) throw ApiFailure.denied();
            eligible(c,line);
            if (line.delivered()!=r.deliveredException) throw Commands.invalidState();
            var balance=Quantities.read(db,c.tenant(),item);
            if (balance.requested()>0) throw Quantities.paused();
            line.check(r.orderVersion,r.itemVersion);
            if (r.quantity>balance.valid()) throw Commands.invalidState();
            UUID request=UUID.randomUUID();
            String status=r.deliveredException?"APPROVED":"REQUESTED";
            var at=db.queryForObject("select clock_timestamp()",java.sql.Timestamp.class);
            db.update("""
                    insert into cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
                    requested_by,requested_at,decided_by,decided_at,version,decided_operational_date)
                    values (?,?,?,?,?,?,?,?,?,?,?,?,?)
                    """,request,c.tenant(),item,r.quantity,r.reason,status,r.deliveredException,c.actor(),
                    at,r.deliveredException?c.actor():null,r.deliveredException?at:null,r.deliveredException?1:0,
                    r.deliveredException?calendar.day(at.toInstant()):null);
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
            var order=orders.acquire(c,d.orderId,false);
            var calendar=orders.calendars().lock(c.tenant());
            var line=lockItem(c,order,d.itemId);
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
            var at=db.queryForObject("""
                    select greatest(clock_timestamp(),requested_at) from cancellation_request where tenant_id=? and id=?
                    """,java.sql.Timestamp.class,c.tenant(),target);
            db.update("""
                    update cancellation_request set status=?,decided_by=?,decision_reason=?,
                    decided_at=?,decided_operational_date=?,version=1 where tenant_id=? and id=?
                    """,status,c.actor(),d.decisionReason,at,calendar.day(at.toInstant()),c.tenant(),target);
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

    private Line lockItem(Context c,Orders.Order order,UUID item) {
        return db.query("""
                select i.production_status,i.destination_snapshot,i.version from order_item i
                join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                where i.tenant_id=? and i.id=? and b.order_id=? for update of i
                """,(rs,n)->new Line(order,item,rs.getString(1),rs.getString(2),rs.getLong(3)),
                c.tenant(),item,order.id()).stream().findFirst().orElseThrow(ApiFailure::missing);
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

``````

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Quantities.java

``````java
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

``````

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/History.java

``````java
package br.com.comanda.ordering;

import br.com.comanda.identity.Account;
import br.com.comanda.shared.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.*;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

@RestController
class History {
    private final NamedParameterJdbcTemplate db;
    private final tools.jackson.databind.ObjectMapper mapper;

    History(NamedParameterJdbcTemplate db,tools.jackson.databind.ObjectMapper mapper) {
        this.db=db;
        this.mapper=mapper;
    }

    private static final String TRANSFER="""
            select h.id as "transferId",h.order_id as "orderId",h.order_version as "orderVersion",
            h.from_table_id as "fromTableId",h.to_table_id as "toTableId",h.from_label as "fromLabel",
            h.to_label as "toLabel",h.transferred_by as "transferredBy",a.name as "transferredByName",
            h.transferred_at as "transferredAt",h.reason from table_transfer h
            join user_account a on a.tenant_id=h.tenant_id and a.id=h.transferred_by where h.tenant_id=:tenant
            """;
    private static final String REQUEST="""
            select r.id as "requestId",r.order_item_id as "itemId",r.quantity,r.reason,r.status,
            r.delivered_exception as "deliveredException",r.requested_by as "requestedBy",a.name as "requestedByName",
            r.requested_at as "requestedAt",r.decided_by as "decidedBy",d.name as "decidedByName",
            r.decided_at as "decidedAt",r.decision_reason as "decisionReason",r.version
            """;
    private static final String AUTHORS="""
            join user_account a on a.tenant_id=r.tenant_id and a.id=r.requested_by
            left join user_account d on d.tenant_id=r.tenant_id and d.id=r.decided_by
            """;
    private static final String CHAIN="""
            join order_item i on i.tenant_id=r.tenant_id and i.id=r.order_item_id
            join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
            """;

    static void attach(Listing page,Map<String,Object> order) {
        order.put("transfers",page.rows(TRANSFER+" and h.order_id=:id order by h.order_version"));
        order.put("cancellations",page.rows(REQUEST+" from cancellation_request r "+AUTHORS+CHAIN+
                " where r.tenant_id=:tenant and b.order_id=:id order by r.requested_at,r.id"));
    }

    Map<String,Object> entry(UUID tenant,UUID id,boolean transfer) {
        return new Listing(db,Map.of("tenant",tenant,"id",id),0,1).rows(transfer?TRANSFER+" and h.id=:id":
                REQUEST+" from cancellation_request r "+AUTHORS+" where r.tenant_id=:tenant and r.id=:id").getFirst();
    }

    @GetMapping("/cancellations")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object panel(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        var page=Listing.parse(db,actor.tenantId(),query,"bucket");
        boolean pending=switch((String)page.params().getOrDefault("bucket","PENDING")) {
            case "PENDING" -> true;
            case "HISTORY" -> false;
            default -> throw ApiFailure.invalid("bucket");
        };
        String from=" from cancellation_request r where r.tenant_id=:tenant and "+
                (pending?"r.status='REQUESTED'":"r.status in ('APPROVED','REJECTED')");
        String order=pending?" order by r.requested_at,r.id":" order by r.decided_at desc,r.id desc";
        var rows=page.rows("with entries as materialized (select r.*"+from+order+" limit :size offset :offset), "+"""
                lines as materialized (
                  select i.tenant_id,i.id,b.order_id,i.version,i.product_name_snapshot,i.production_status,i.notes,
                  """+Quantities.PIZZA+"""
                  i.quantity,q.valid,c.cancelled
                  from (select distinct tenant_id,order_item_id from entries) r
                  """+CHAIN+Quantities.JOIN+") "+REQUEST+"""
                ,o.id as "orderId",o.number,o.service_type as "serviceType",t.label as "tableLabel",
                o.customer_label as "customerLabel",o.version as "orderVersion",i.version as "itemVersion",
                i.product_name_snapshot as "productName",i.production_status as "productionStatus",i.notes,
                i."itemType",i.pizza,i.quantity as original,i.valid as "validQuantity",i.cancelled as "cancelledQuantity"
                from entries r
                """+AUTHORS+"""
                join lines i on i.tenant_id=r.tenant_id and i.id=r.order_item_id
                join customer_order o on o.tenant_id=i.tenant_id and o.id=i.order_id
                left join dining_table t on t.tenant_id=o.tenant_id and t.id=o.table_id
                """+order);
        for (var row:rows) {
            var request=new LinkedHashMap<String,Object>();
            for (var key:List.of("requestId","itemId","quantity","reason","status","deliveredException","requestedBy",
                    "requestedByName","requestedAt","decidedBy","decidedByName","decidedAt","decisionReason","version"))
                request.put(key,row.remove(key));
            row.put("request",request);
            row.put("quantity",row.remove("original"));
            row.remove("pizza",null);
            row.computeIfPresent("pizza",(k,v)->mapper.readTree((String)v));
        }
        return page.page(rows,db.queryForObject("select count(*)"+from,page.params(),Long.class));
    }
}

``````

## comanda-digital-backend/src/main/java/br/com/comanda/billing/Payments.java

``````java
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
        orders.settle(ctx,order,fee,end,at,settings.calendar());
        result.putAll(Map.of("paymentId",id,"confirmedAt",at.toInstant(),"paymentStatus","CONFIRMED",
                "receivedBy",ctx.actor(),"subtotal",subtotal.toPlainString(),"total",total.toPlainString(),
                "paidAmount",paid.add(portion.applied()).toPlainString()));
        return result;
    }
}

``````

## comanda-digital-backend/src/main/java/br/com/comanda/billing/Register.java

``````java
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
    private final CalendarService calendars;
    private final Commands commands;
    private final Audit audit;
    private final ApplicationEventPublisher events;

    Register(CalendarService calendars,JdbcTemplate db,Commands commands,Audit audit,ApplicationEventPublisher events) {
        this.db=db;
        this.calendars=calendars;
        this.commands=commands;
        this.audit=audit;
        this.events=events;
    }

    record Settings(BusinessCalendar calendar,boolean waiter,BigDecimal rate) {
        LocalDate date(Timestamp at) { return calendar.day(at.toInstant()); }
        void authorize(Account actor) {
            if ("WAITER".equals(actor.role()) && !waiter) throw ApiFailure.denied();
        }
    }

    Settings settings(UUID tenant) {
        var p=calendars.preferences(tenant);
        return new Settings(p.calendar(),p.waiter(),p.rate());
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

``````

## comanda-digital-backend/src/main/java/br/com/comanda/billing/Settlement.java

``````java
package br.com.comanda.billing;

import br.com.comanda.shared.ApiFailure;
import java.math.*;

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

``````

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Security.java

``````java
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
                        .requestMatchers(HttpMethod.GET,REPORTS).hasAnyRole("OWNER","MANAGER")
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

    private static final String[] REPORTS={"/reports/summary","/reports/products","/reports/orders",
            "/reports/shifts","/reports/cancellations"};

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
            boolean report=path.equals("/reports") || path.startsWith("/reports/");
            if (report || path.startsWith("/cash-register/") || path.startsWith("/store/") || path.startsWith("/orders") || path.startsWith("/kitchen/") || path.startsWith("/cancellations")) res.setHeader("Cache-Control", "private, no-store");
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
                    if (report && (!List.of(REPORTS).contains(path) || !req.getMethod().equals("GET"))) {
                        boolean known=List.of(REPORTS).contains(path);
                        Errors.write(res,known?405:404,known?
                                new Errors.Problem("METHOD_NOT_ALLOWED","Método não permitido.",null):
                                new Errors.Problem("NOT_FOUND","Rota desconhecida.",null),mapper);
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

``````

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Tokens.java

``````java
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

``````

## comanda-digital-backend/src/main/java/br/com/comanda/shared/Errors.java

``````java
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

``````

## comanda-digital-backend/src/main/java/br/com/comanda/shared/ApiFailure.java

``````java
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

``````

## comanda-digital-backend/src/test/java/br/com/comanda/reporting/CalendarTest.java

``````java
package br.com.comanda.reporting;

import br.com.comanda.tenant.BusinessCalendar;
import br.com.comanda.shared.ApiFailure;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CalendarTest {
    @Test void boundaries() {
        var calendar=new BusinessCalendar(ZoneId.of("America/New_York"),LocalTime.of(5,0));
        for (String time:List.of("07:00:00","09:59:59.999999"))
            assertEquals("2026-12-31",calendar.day(Instant.parse("2027-01-01T"+time+"Z")).toString());
        var at=Instant.parse("2027-01-01T10:00:00Z");
        assertEquals("2027-01-01",calendar.day(at).toString());
        var week=ReportQuery.parse("summary","period=WEEK").context(at,calendar);
        assertEquals("05:00",week.businessDayStart());
        assertEquals("05:03",ReportQuery.parse("summary",null)
                .context(at,new BusinessCalendar(calendar.zone(),LocalTime.of(5,3,10))).businessDayStart());
        assertEquals("2026-12-28",week.startDate().toString());
        assertEquals("2027-01-04",week.endDateExclusive().toString());
        var midnight=new BusinessCalendar(ZoneOffset.UTC,LocalTime.MIDNIGHT);
        assertEquals("2024-02-29",midnight.day(Instant.parse("2024-02-29T00:00:00Z")).toString());
        var dst=new BusinessCalendar(calendar.zone(),LocalTime.of(2,30));
        for (String time:List.of("05:30","06:30"))
            assertEquals("2026-10-31",dst.day(Instant.parse("2026-11-01T"+time+":00Z")).toString());
        assertEquals("2026-03-08",dst.day(Instant.parse("2026-03-08T07:00:00Z")).toString());
        assertEquals("5.01",ReportSnapshot.ticket(new BigDecimal("10.01"),2));
        assertEquals("0.00",ReportSnapshot.ticket(BigDecimal.ZERO,0));
        assertEquals("9007199254740993.01",ReportSnapshot.ticket(new BigDecimal("9007199254740993.01"),1));
        for(String raw:List.of("date=2026-02-30","date=2025-02-29","date=9999-12-31","date=0000-01-01",
                "period=DAY&","period=DAY&&page=0","page","%70age=1&page=1","page=-1","size=101",
                "period=%ZX","page=21474837","status=OPEN","tenantId=x","serviceType=table"))
            assertThrows(ApiFailure.class,()->ReportQuery.parse("orders",raw).context(at,calendar),raw);
    }
}

``````

## comanda-digital-backend/src/test/java/br/com/comanda/identity/ReportingTest.java

``````java
package br.com.comanda.identity;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessException;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

class ReportingTest extends OrderingFixture {
    @Test void accessAndFilters() throws Exception {
        var root=open(false);
        send(owner,root+"/batches",batch(0),201);
        send(cashier,root+"/payments",pay(1),201);
        var empty=open(false);
        send(owner,empty+"/cancel",Map.of("version",0,"reason","Duplicada"),200);
        for(String view:List.of("summary","products","orders","shifts","cancellations")) {
            String path="/reports/"+view;
            for(String forbidden:List.of(waiter,cashier,kitchen))
                assertEquals("FORBIDDEN",code(call("GET",path+"?invalid=true",forbidden,null,403)));
            call("GET",path,null,null,401);
            call("POST",path,owner,null,405);
            call("GET",path+"?date=2025-02-29",manager,null,400);
            call("GET",path+"?period=DAY&period=DAY",owner,null,400);
            call("GET",path+"?tenantId="+b,manager,null,400);
            var response=mvc.perform(get(path).header("Authorization",manager)).andReturn().getResponse();
            assertEquals(200,response.getStatus(),path);
            assertTrue(response.getHeader("Cache-Control").contains("no-store"));
            var isolated=call("GET",path,other,null,200);
            if (!view.equals("summary")) {
                assertEquals(0,isolated.get("totalElements").asInt());
                assertTrue(read(path+"?page=21474836&size=100").get("items").isEmpty());
            } else assertEquals("0.00",isolated.at("/sales/total").asString());
        }
        call("GET","/reports/unknown",owner,null,404);
        call("GET","/reports/summary?page=0",owner,null,400);
        call("GET","/reports/products?serviceType=TABLE",owner,null,400);
        assertEquals("30.00",read("/reports/summary").at("/sales/total").asString());
        assertEquals("18.00",read("/reports/products?size=1").at("/items/0/revenue").asString());
        assertEquals("30.00",read("/reports/shifts").at("/items/0/methods/1/appliedAmount").asString());
        assertEquals(1,read("/reports/orders?status=CANCELLED&serviceType=COUNTER").get("totalElements").asInt());
        assertEquals(2,read("/reports/orders?page=5").get("totalElements").asInt());
        assertThrows(DataAccessException.class,()->sql.update("update customer_order set closed_operational_date=current_date where id=?",id(root)));
        var active=id(open(false));
        for(String assignment:List.of("closed_operational_date=current_date",
                "status='CLOSED',closed_by=opened_by,closed_at=now()",
                "status='CLOSED',closed_by=opened_by,closed_at=now(),closed_operational_date='infinity'"))
            assertThrows(DataAccessException.class,()->sql.update("update customer_order set "+assignment+" where id=?",active));
    }

    @Test void acrossCut() throws Exception {
        sql.update("update tenant_settings set business_day_start='05:00' where tenant_id=?",a);
        var order=id(open(true));
        sql.update("update customer_order set opened_at='2026-12-31 20:00-04' where id=?",order);
        sql.update("""
                insert into order_batch(id,tenant_id,order_id,sent_by,sent_at)
                values(?,?,?,?,'2026-12-31 21:00-04')
                """,order,a,order,ownerId);
        sql.update("""
                insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,
                    unit_price_snapshot,quantity,total_price_snapshot,destination_snapshot,item_type,base_price_snapshot,
                    addons_price_snapshot,flavor_count,option_count)
                select ?,tenant_id,?,product_id,id,'Café',6,3,18,'BAR','SIMPLE',6,0,0,0 from product_variant where product_id=?
                """,order,order,UUID.fromString(coffee));
        sql.update("""
                insert into cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
                  requested_by,requested_at,version) values (?,?,?,1,'Erro','REQUESTED',false,?,'2026-12-31 22:00-04',0)
                """,order,a,order,ownerId);
        String decide="update cancellation_request set status='APPROVED',version=1,decided_by=requested_by,decided_at=requested_at";
        assertThrows(DataAccessException.class,()->sql.update(decide+" where id=?",order));
        assertThrows(DataAccessException.class,()->sql.update(decide+",decided_operational_date='infinity' where id=?",order));
        sql.update(decide+",decided_operational_date='2026-12-31' where id=?",order);
        assertThrows(DataAccessException.class,()->sql.update("update cancellation_request set decided_operational_date=current_date where id=?",order));
        sql.update("""
                update customer_order set status='CLOSED',service_fee_applied=true,service_fee_percentage_snapshot=10,
                service_fee_amount_snapshot=1.20,closed_by=opened_by,closed_at='2027-01-01 05:00-04',
                closed_operational_date='2027-01-01' where id=?
                """,order);
        closeShift(shift);
        sql.update("""
                insert into cash_register_shift(id,tenant_id,opened_by,opened_at,operational_date,opening_float)
                values(?,?,?,'2026-12-31 19:00-04','2026-12-31',20)
                """,order,a,managerId);
        sql.update("""
                insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount,change_amount,shift_id,confirmed_at,operational_date)
                select gen_random_uuid(),tenant_id,id,opened_by,m,r,v,r-v,id,t::timestamptz,d::date from customer_order
                cross join (values ('PIX',5,5,'2027-01-01 02:00-04','2026-12-31'),('CASH',10,8.20,'2027-01-01 05:00-04','2027-01-01')) x(m,r,v,t,d)
                where id=?
                """,order);
        sql.update("""
                insert into cash_register_movement select gen_random_uuid(),tenant_id,shift_id,received_by,confirmed_at,operational_date,
                case when method='PIX' then 'DEPOSIT' else 'WITHDRAWAL' end,case when method='PIX' then 3 else 2 end,'Teste'
                from payment where order_id=?
                """,order);
        closeShift(order);
        var first=read("/reports/summary?date=2026-12-31");
        var next=read("/reports/summary?date=2027-01-01");
        assertEquals("0.00",first.at("/sales/total").asString());
        assertEquals("5.00",first.at("/receipts/appliedAmount").asString());
        assertEquals("3.00",first.at("/movements/depositAmount").asString());
        assertEquals("13.20",next.at("/sales/averageTicket").asString());
        assertEquals("1.20",next.at("/sales/serviceFeeAmount").asString());
        assertEquals("8.20",next.at("/receipts/appliedAmount").asString());
        assertEquals("2.00",next.at("/movements/withdrawalAmount").asString());
        var ranking=read("/reports/products?date=2027-01-01").at("/items/0");
        assertEquals("12.00",ranking.get("revenue").asString());
        assertEquals(2,ranking.get("validQuantity").asInt());
        var lines=read("/reports/shifts?date=2026-12-31").at("/items/0/reconciliation");
        assertEquals("-0.20",lines.at("/0/differenceAmount").asString());
        assertEquals("1.00",lines.at("/1/differenceAmount").asString());
        assertEquals("6.00",read("/reports/cancellations?date=2026-12-31").at("/items/0/cancelledAmount").asString());
    }

    void closeShift(UUID target) {
        sql.execute("""
                do $$ declare s cash_register_shift; begin
                select * into s from cash_register_shift where id='%s';
                insert into shift_reconciliation select s.tenant_id,s.id,m,e,c,c-e
                from (values ('CASH',29.20,29),('PIX',5,6),('CREDIT_CARD',0,0),('DEBIT_CARD',0,0)) x(m,e,c);
                update cash_register_shift set status='CLOSED',version=1,closed_by=opened_by,closed_at=opened_at+interval '11 hours' where id=s.id;
                end $$;
                """.formatted(target));
    }

    @Test void countAndPageShareSnapshot() throws Exception {
        String root=open(false);
        try(var blocker=dataSource.getConnection();var pool=java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()){
            blocker.setAutoCommit(false);
            try(var statement=blocker.createStatement()){
                // A contagem usa só customer_order. A página também lê dining_table.
                statement.execute("lock table dining_table in access exclusive mode");
                var future=pool.submit(()->read("/reports/orders"));
                try {
                    waiting(1);
                    assertTrue(sql.queryForObject("""
                            select exists(select from pg_stat_activity where wait_event_type='Lock'
                            and query like '%join dining_table%' and cardinality(pg_blocking_pids(pid))>0)
                            """,Boolean.class));
                    send(owner,root+"/cancel",Map.of("version",0,"reason","Duplicada"),200);
                } finally { blocker.rollback(); }
                var page=future.get(10,java.util.concurrent.TimeUnit.SECONDS);
                assertEquals(0,page.get("totalElements").asInt());
                assertTrue(page.get("items").isEmpty());
                assertEquals(1,read("/reports/orders").get("totalElements").asInt());
            }
        }
    }

    @Test void timeoutRollsBackReservation() throws Exception {
        String root=open(false);
        var key=UUID.randomUUID();
        var body=Map.of("version",0,"reason","Duplicada");
        try(var blocker=dataSource.getConnection()){
            blocker.setAutoCommit(false);
            try(var statement=blocker.prepareStatement("select 1 from tenant_settings where tenant_id=? for update")){
                statement.setObject(1,a);
                assertTrue(statement.executeQuery().next());
                send(owner,root+"/cancel",body,503,key);
            } finally {blocker.rollback();}
        }
        assertEquals("OPEN",read(root).get("status").asString());
        send(owner,root+"/cancel",body,200,key);
        assertEquals(1,read("/reports/summary").at("/cancellations/cancelledOrderCount").asInt());
    }

    @Test void confirmationAndSettlementUseIndependentInstants() throws Exception {
        var root=open(false);
        send(waiter,root+"/batches",batch(0),201);
        // Simula relógio do servidor recuado. A abertura limita o instante do fechamento.
        sql.update("update customer_order set opened_at=clock_timestamp()+interval '2 days' where id=?",id(root));
        send(cashier,root+"/payments",pay(1),201);
        assertEquals(2,sql.queryForObject("""
                select closed_operational_date-p.operational_date from customer_order o
                join payment p on p.tenant_id=o.tenant_id and p.order_id=o.id where o.id=? and closed_at=opened_at
                """,Integer.class,id(root)));
    }

    @Test void rawQueryAndRevocation() throws Exception {
        for(String raw:List.of("page=1&","page=1&&size=2","page","page=%","page=%ff","page=0&%70age=1",
                "period=day","size=101","page=21474837","serviceType=TABLE,COUNTER","date=9999-12-31")){
            var response=mvc.perform(get("/reports/orders").header("Authorization",owner)
                    .with(request->{request.setQueryString(raw);return request;})).andReturn().getResponse();
            assertEquals(400,response.getStatus(),raw);
            assertEquals("VALIDATION_ERROR",code(json.readTree(response.getContentAsByteArray())));
            assertTrue(response.getHeader("Cache-Control").contains("no-store"));
        }
        sql.update("update user_account set must_change_password=true where id=?",managerId);
        assertEquals("PASSWORD_CHANGE_REQUIRED",code(call("GET","/reports/orders?bad=1",manager,null,403)));
        sql.update("update user_account set auth_version=auth_version+1 where id=?",managerId);
        call("GET","/reports/orders",manager,null,401);
        sql.update("update tenant set active=false where id=?",a);
        call("GET","/reports/orders",owner,null,401);
    }

    @Test void sqlBudgetsIncludeOneAuthentication() throws Exception {
        var root=open(false);
        send(waiter,root+"/batches",batch(0),201);
        send(cashier,root+"/payments",pay(1),201);
        sql.execute("create extension if not exists pg_stat_statements");
        var budgets=Map.of("summary",6,"orders",4,"products",3,"shifts",6,"cancellations",3);
        for (String view:budgets.keySet()) for(int size:List.of(1,100)) for(boolean empty:List.of(true,false)) {
            String query=empty?"date=2030-01-01":"period=YEAR";
            if (!view.equals("summary")) query+="&size="+size;
            sql.execute("select pg_stat_statements_reset()");
            read("/reports/"+view+"?"+query);
            int calls=sql.queryForObject("""
                    select sum(calls) from pg_stat_statements where (query ilike 'select %' or query ilike 'with %')
                    and query not ilike '%pg_stat_statements%'
                    """,Integer.class);
            int skipped=empty?switch(view){case "orders","products" -> 1;case "shifts" -> 3;default -> 0;}:0;
            assertEquals(budgets.get(view)+1-skipped,calls,view+" "+query);
        }
    }
}

``````

## comanda-digital-backend/src/test/java/br/com/comanda/identity/ReportingLoadTest.java

``````java
package br.com.comanda.identity;

import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.*;
import org.springframework.jdbc.core.namedparam.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named="reports.load",matches="true")
@Import(ReportingLoadTest.Capture.class)
class ReportingLoadTest extends OrderingFixture {
    static final List<String> plans=new ArrayList<>();

    @org.springframework.boot.test.context.TestConfiguration
    static class Capture {
        @Bean @Primary NamedParameterJdbcTemplate measured(JdbcTemplate jdbc) {
            return new NamedParameterJdbcTemplate(jdbc) {
                @Override protected PreparedStatementCreator getPreparedStatementCreator(String query,SqlParameterSource args) {
                    var explain=super.getPreparedStatementCreator("explain (analyze,buffers) "+query,args);
                    plans.add(String.join("\n",jdbc.query(explain,(rs,n)->rs.getString(1))));
                    return super.getPreparedStatementCreator(query,args);
                }
            };
        }
    }

    @Test void volume() throws Exception {
        var small=account(b,"OWNER");
        sql.execute("""
                set local timezone='America/Manaus';
                do $$ declare t uuid:='%s'; actor uuid:='%s'; s uuid:='%s'; d date; begin
                insert into shift_reconciliation select t,s,m,n,n,0 from (values ('CASH',100),('PIX',0),('CREDIT_CARD',0),('DEBIT_CARD',0)) x(m,n);
                update cash_register_shift set status='CLOSED',version=1,closed_at=opened_at,closed_by=actor where id=s;
                insert into product(id,tenant_id,category_id,name,type,destination)
                  select gen_random_uuid(),t,'%s','Item '||n,'SIMPLE','BAR' from generate_series(1,100) n;
                insert into product_variant(id,tenant_id,product_id,price)
                  select gen_random_uuid(),t,id,6 from product where tenant_id=t and name like 'Item %%';
                insert into customer_order(id,tenant_id,number,service_type,customer_label,status,opened_by,opened_at,
                  closed_by,closed_at,closed_operational_date,service_fee_applied,service_fee_percentage_snapshot,service_fee_amount_snapshot)
                  select gen_random_uuid(),t,lpad(n::text,9,'0'),'COUNTER','Teste','CLOSED',actor,
                    business_date+time '21:00',actor,business_date+1+time '02:00',business_date,false,10,0
                  from (select n,date '2025-01-01'+(n%%600) business_date from generate_series(1,100200) n) x;
                analyze customer_order;
                insert into order_batch select gen_random_uuid(),t,id,actor,opened_at+n*interval '1 hour'
                  from customer_order cross join generate_series(1,2) n where tenant_id=t;
                analyze order_batch;
                analyze product_variant;
                insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,
                    unit_price_snapshot,quantity,total_price_snapshot,destination_snapshot,item_type,base_price_snapshot,
                    addons_price_snapshot,flavor_count,option_count)
                  select gen_random_uuid(),t,b.id,p.product_id,p.id,'Item',6,2,12,'BAR','SIMPLE',6,0,0,0
                  from (select id,row_number() over () n from order_batch where tenant_id=t) b
                  join (select id,product_id,row_number() over () n from product_variant where tenant_id=t) p on p.n=(b.n%%102)+1;
                analyze order_item;
                insert into cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
                  requested_by,requested_at,decided_by,decided_at,version,decided_operational_date)
                  select gen_random_uuid(),t,i.id,1,'Erro','APPROVED',true,actor,b.sent_at,actor,b.sent_at,1,o.closed_operational_date
                  from order_item i join order_batch b on i.batch_id=b.id join customer_order o on o.id=b.order_id
                  where o.tenant_id=t and b.sent_at=o.opened_at+interval '1 hour';
                for n in 0..599 loop
                  d:=date '2025-01-01'+n;
                  s:=gen_random_uuid();
                  insert into cash_register_shift(id,tenant_id,opened_by,opened_at,operational_date,opening_float)
                    values(s,t,actor,d+time '20:00',d,20);
                  insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount,change_amount,shift_id,confirmed_at,operational_date)
                    select gen_random_uuid(),t,id,actor,'PIX',9,9,0,s,closed_at,d from customer_order cross join generate_series(1,2)
                    where tenant_id=t and status in ('CLOSED','CANCELLED') and closed_operational_date=d;
                  insert into cash_register_movement values(gen_random_uuid(),t,s,actor,d+1+time '05:30',d+1,'DEPOSIT',3,'Teste');
                  insert into shift_reconciliation select t,s,m,v,v,0 from (values ('CASH',23),('PIX',3006),('CREDIT_CARD',0),('DEBIT_CARD',0)) x(m,v);
                  update cash_register_shift set status='CLOSED',version=1,closed_at=d+1+time '06:00',closed_by=actor where id=s;
                end loop;
                insert into customer_order(id,tenant_id,number,service_type,customer_label,status,opened_by,closed_by,closed_at,closed_operational_date,cancellation_reason)
                  values(gen_random_uuid(),'%s','000000001','COUNTER','Outra','CANCELLED','%s','%s',clock_timestamp()+interval '1 minute',current_date,'Erro');
                end $$;
                """.formatted(a,ownerId,shift,cat,b,small,small));
        sql.execute("analyze");
        var output=Path.of("target/report-plans-final.log");
        Files.writeString(output,sql.queryForList("select relname,pg_relation_size(oid) bytes from pg_class where relname like 'report_%'").toString());
        for (String range:List.of("DAY","MONTH","YEAR","EMPTY","DEEP")) {
            for(String view:List.of("summary","products","orders","shifts","cancellations")) {
                for(int size:List.of(1,100)) {
                    if (view.equals("summary") && size==100) continue;
                    String path="/reports/"+view+"?date="+(range.equals("EMPTY")?"2030":"2025")+"-06-10&period="+
                            (range.equals("DEEP")||range.equals("EMPTY")?"YEAR":range);
                    if (!view.equals("summary")) path+="&size="+size+"&page="+(range.equals("DEEP")?50000/size:0);
                    plans.clear();
                    long start=System.nanoTime();
                    var response=read(path);
                    String result="\n"+path+" "+plans.size()+" SQL "+(System.nanoTime()-start)/1000000+" ms including explain\n";
                    Files.writeString(output,result+String.join("\n",plans),StandardOpenOption.APPEND);
                    if (view.equals("products")) assertEquals(response.get("items").isEmpty()?2:3,plans.size(),result);
                    assertTrue(!plans.isEmpty()&&plans.size()<=switch(view) {
                        case "products","cancellations" -> 3;
                        case "orders" -> 4;
                        default -> 6;
                    },result);
                }
            }
        }
    }
}

``````

## comanda-digital-backend/src/test/java/br/com/comanda/identity/AdjustmentTest.java

``````java
package br.com.comanda.identity;

import br.com.comanda.ordering.Quantities;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.boot.test.system.CapturedOutput;
import java.util.concurrent.Callable;
import org.junit.jupiter.api.*;
import org.springframework.dao.DataAccessException;
import tools.jackson.databind.JsonNode;
import static org.junit.jupiter.api.Assertions.*;

class AdjustmentTest extends OrderingFixture {
    String line(String order,int quantity) throws Exception {
        return send(waiter,order+"/batches",Map.of("version",0,"items",List.of(line(coffee,"6.00",quantity))),201)
                .get("itemIds").get(0).asString();
    }
    String cancel(String item) { return ROOT+"/items/"+item+"/cancellations"; }
    Map<String,Object> request(String order,int version,int itemVersion,int quantity) {
        return new HashMap<>(Map.of("orderId",id(order),"orderVersion",version,"itemVersion",itemVersion,
                "reason","Erro de digitação","quantity",quantity,"deliveredException",false));
    }
    Map<String,Object> decision(String order,String item,int version,int itemVersion,boolean approve) {
        var d=new HashMap<String,Object>(Map.of("orderId",id(order),"itemId",item,"orderVersion",version,
                "itemVersion",itemVersion,"version",0,"decision",approve?"APPROVE":"REJECT"));
        if (!approve) d.put("decisionReason","Manter");
        return d;
    }
    String path(JsonNode result) {
        return "/cancellations/"+result.get("request").get("requestId").asString()+"/decision";
    }
    Map<String,Object> move(String from,String to,String label,String next,int v) {
        return Map.of("version",v,"fromTableId",from,"toTableId",to,"expectedFromLabel",label,"expectedToLabel",next);
    }
    String destination() throws Exception { return add(TABLE,Map.of("label","12","capacity",4)); }

    private Object pizzaBatch() throws Exception {
        String product=add(PRODUCT,Map.of("categoryId",cat,"type","PIZZA","destination","KITCHEN","name","Pizza"));
        String root=PRODUCT+"/"+product;
        String size=add(root+"/sizes",Map.of("name","Grande","maxFlavors",2));
        String flavor=add(root+"/flavors",Map.of("name","Calabresa","prices",List.of(Map.of("sizeId",size,"price","50.00"))));
        String addon=add(root+"/options",Map.of("name","Bacon","kind","ADDON","prices",List.of(Map.of("sizeId",size,"price","4.00"))));
        var choice=Map.of("sizeId",size,"flavorIds",List.of(flavor),"addonIds",List.of(addon),"expectedPricingRule","HIGHEST_PRICE");
        return Map.of("version",0,"items",List.of(Map.of("productId",product,"quantity",3,"pizza",choice,
                "expectedUnitPrice","54.00","notes","Sem cebola")));
    }

    private void assertOperational(JsonNode node) {
        if (node.isObject()) {
            for (String field:node.propertyNames()) {
                assertFalse(field.matches("(?i).*(price|pricing|subtotal|total|payment|amount|balance|fee|reason|author|actor|by|byName|userId|cost|discount).*"),field);
                assertOperational(node.get(field));
            }
        } else if (node.isArray()) node.forEach(this::assertOperational);
    }

    @Test void pizzaBatchWinsTransferAndKeepsSnapshotsAfterTwoApprovals() throws Exception {
        String order=open(true),to=destination();
        var batch=pizzaBatch();
        queue("customer_order",id(order),()->send(manager,order+"/batches",batch,201),
                ()->send(waiter,order+"/transfers",move(table,to,"01","12",0),409));
        assertEquals(0,count("table_transfer"));
        var original=read(order).get("items").get(0);
        var unit=new BigDecimal(original.get("unitPrice").asString());
        assertEquals(new BigDecimal("54.00"),unit);
        String item=original.get("itemId").asString();
        for(int n=1;n<=2;n++) {
            int version=2*n-1;
            var result=send(waiter,cancel(item),request(order,version,version-1,n),201);
            var panel=read("/cancellations").get("items").get(0);
            assertEquals("PIZZA",panel.get("itemType").asString());
            assertEquals("Sem cebola",panel.get("notes").asString());
            var pizza=panel.get("pizza");
            assertEquals("Calabresa",pizza.get("flavors").get(0).get("name").asString());
            assertEquals("Bacon",pizza.get("options").get(0).get("name").asString());
            assertOperational(pizza);
            var card=read("/kitchen/items").get("items").get(0);
            assertOperational(card);
            assertEquals(pizza,card.get("pizza"));
            send(manager,path(result),decision(order,item,version+1,version,true),200);
            var detail=read(order);
            var line=detail.get("items").get(0);
            int remaining=n==1?2:0;
            assertEquals(remaining,line.get("validQuantity").asInt());
            assertEquals(original.get("pizza"),line.get("pizza"));
            assertEquals("162.00",line.get("totalPrice").asString());
            assertEquals(unit.multiply(BigDecimal.valueOf(remaining)).toPlainString(),line.get("validTotalPrice").asString());
            assertEquals(line.get("validTotalPrice"),detail.get("subtotal"));
        }
        assertEquals(0,read("/kitchen/items").get("totalElements").asInt());
    }

    @Test void decisionInvalidatesWaitingPaymentBeforeShiftCloses() throws Exception {
        String order=open(false),item=line(order,3);
        var pending=send(waiter,cancel(item),request(order,1,0,1),201);
        String register="/cash-register/shifts/"+shift;
        var totals=read(register).get("totals");
        var close=Map.of("version",0,"expectedTotals",totals,"countedAmounts",totals.get("expectedAmounts"));
        // A parcela retém SHARE no turno enquanto espera a raiz atrás da decisão.
        queue("customer_order",id(order),
                ()->send(manager,path(pending),decision(order,item,2,1,true),200),
                ()->{ assertEquals("STALE_VERSION",code(send(cashier,order+"/payments",installment(2,"PIX","18.00"),409))); return null; },
                ()->send(owner,register+"/close",close,200));
        assertEquals(0,count("payment"));
        assertEquals("12.00",read(order).get("subtotal").asString());
        assertEquals("CLOSED",read(register).get("shift").get("status").asString());
        assertEquals("SHIFT_CLOSED",code(send(cashier,order+"/payments",installment(3,"PIX","12.00"),409)));
    }

    @Test void auditAndOperationalPrivacy(CapturedOutput output) throws Exception {
        String order=open(true),to=destination();
        String item=send(waiter,order+"/batches",pizzaBatch(),201).get("itemIds").get(0).asString();
        String transferReason="move-"+UUID.randomUUID(),reason="request-"+UUID.randomUUID(),refusal="reject-"+UUID.randomUUID();
        var transfer=new HashMap<>(move(table,to,"01","12",1));
        transfer.put("reason",transferReason);
        send(owner,order+"/transfers",transfer,201);
        var body=request(order,2,0,1);
        body.put("reason",reason);
        var pending=send(waiter,cancel(item),body,201);
        assertOperational(call("GET","/kitchen/items",kitchen,null,200).get("items").get(0));
        var rejection=decision(order,item,3,1,false);
        rejection.put("decisionReason",refusal);
        send(manager,path(pending),rejection,200);
        send(kitchen,advance(item),Map.of("version",2,"productionStatus","IN_PROGRESS"),200);
        send(kitchen,advance(item),stage(3),200);
        body=request(order,4,4,1);
        body.put("reason",reason);
        pending=send(waiter,cancel(item),body,201);
        var ready=call("GET",ROOT+"/ready-items",waiter,null,200).get("items").get(0);
        assertOperational(ready);
        assertEquals(1,ready.get("pendingCancellation").get("quantity").asInt());
        send(manager,path(pending),decision(order,item,5,5,true),200);
        var rows=sql.queryForList("""
                select action,reason,changes::text as changes from audit_event where tenant_id=?
                and action in ('TABLE_TRANSFERRED','CANCELLATION_REQUESTED','CANCELLATION_REJECTED','CANCELLATION_APPROVED')
                """,a);
        var actions=rows.stream().map(r->r.get("action")).toList();
        assertEquals(5,actions.size());
        assertEquals(2,Collections.frequency(actions,"CANCELLATION_REQUESTED"));
        assertTrue(actions.containsAll(List.of("TABLE_TRANSFERRED","CANCELLATION_REJECTED","CANCELLATION_APPROVED")));
        for(var row:rows) {
            String expected=switch((String)row.get("action")) {
                case "TABLE_TRANSFERRED" -> transferReason;
                case "CANCELLATION_REQUESTED" -> reason;
                case "CANCELLATION_REJECTED" -> refusal;
                default -> null;
            };
            assertEquals(expected,row.get("reason"));
            String changes=(String)row.get("changes");
            assertFalse(changes.toLowerCase(Locale.ROOT).contains("reason"));
            for(String value:List.of(reason,refusal,transferReason)) {
                assertFalse(changes.contains(value));
                assertFalse(output.getAll().contains(value));
            }
        }
    }

    @Test void historicalLoad() throws Exception {
        String order=open(false);
        sql.execute("create extension if not exists pg_stat_statements");
        for(int n=0;n<22;n++) send(waiter,order+"/batches",Map.of("version",n,
                "items",Collections.nCopies(50,line(coffee,"6.00",1))),201);
        sql.update("""
                insert into cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
                  requested_by,requested_at,version)
                select gen_random_uuid(),tenant_id,id,1,'Erro','REQUESTED',false,?,now(),0 from order_item where tenant_id=?
                """,managerId,a);
        sql.update("""
                update cancellation_request set status='APPROVED',version=1,decided_by=?,decided_at=clock_timestamp(),decided_operational_date=current_date
                where tenant_id=? and id in (select id from cancellation_request where tenant_id=? limit 1000)
                """,managerId,a,a);
        sql.execute("analyze cancellation_request");
        sql.execute("analyze order_item");
        for(String route:List.of("/kitchen/items","/cancellations","/cancellations?bucket=HISTORY")) {
            for(int size:List.of(1,100)) {
                String url=route+(route.contains("?")?"&":"?")+"size="+size;
                sql.execute("select pg_stat_statements_reset()");
                var page=read(url);
                assertEquals(size,page.get("items").size());
                int calls=sql.queryForObject("""
                        select sum(calls) from pg_stat_statements where (query ilike 'select %' or query ilike 'with %')
                        and query not ilike '%pg_stat_statements%'
                        """,Integer.class);
                assertEquals(3,calls);
                long[] times=new long[20];
                for(int i=0;i<times.length;i++) {
                    long start=System.nanoTime();
                    read(url);
                    times[i]=(System.nanoTime()-start)/1000;
                }
                Arrays.sort(times);
                System.out.printf("CD008 %s calls=%d bytes=%d p95_us=%d%n",url,calls,json.writeValueAsBytes(page).length,times[18]);
            }
        }
        for (String query:List.of("select count(*) from order_item i "+Quantities.JOIN+
                " where i.tenant_id=? and i.production_status in ('PENDING','IN_PROGRESS') and q.valid>0",
                "select id from cancellation_request where tenant_id=? and status='REQUESTED' order by requested_at,id limit 100",
                "select id from cancellation_request where tenant_id=? and status in ('APPROVED','REJECTED') order by decided_at desc,id desc limit 100")) {
            System.out.println("CD008 plan "+query.replace('\n',' '));
            sql.queryForList("explain (analyze,buffers) "+query,String.class,a)
                    .forEach(s->System.out.println("CD008 "+s.replace(a.toString(),"<tenant>")));
        }
    }

    @Test void reference() throws Exception {
        String order=open(true),item=line(order,3),to=destination();
        var key=UUID.randomUUID();
        var transfer=move(table,to,"01","12",1);
        send(kitchen,order+"/transfers",transfer,403);
        send(other,order+"/transfers",transfer,404);
        send(waiter,order+"/transfers",move(table,table,"01","01",1),400);
        send(waiter,order+"/transfers",move(table,to,"X","12",1),409);
        var moved=send(owner,order+"/transfers",transfer,201,key);
        assertEquals("Ana",moved.get("transferredByName").asString());
        open(true);
        send(kitchen,advance(item),stage(0),200);
        var body=request(order,2,1,1);
        var result=send(waiter,cancel(item),body,201,key);
        assertEquals("CANCELLATION_PENDING",code(send(kitchen,advance(item),stage(1),409)));
        assertEquals("CANCELLATION_PENDING",code(send(manager,order+"/payments",override(2),409)));
        var card=read("/kitchen/items").get("items").get(0);
        assertEquals("12",card.get("tableLabel").asString());
        assertEquals(1,card.get("pendingCancellation").get("quantity").asInt());
        assertEquals("18.00",read(order).get("subtotal").asString());
        assertFalse(read(order).get("canReceive").asBoolean());
        var panel=read("/cancellations").get("items").get(0);
        assertEquals(result.get("request"),panel.get("request"));
        assertFalse(panel.has("pizza"));
        var approve=decision(order,item,3,2,true);
        var approved=send(manager,path(result),approve,200,key);
        assertEquals(2,approved.get("validQuantity").asInt());
        assertEquals("12.00",read(ROOT).get("items").get(0).get("subtotal").asString());
        send(kitchen,advance(item),stage(3),200);
        send(cashier,order+"/payments",installment(4,"PIX","12.00"),201);
        assertEquals(result,send(waiter,cancel(item),body,201,key));
        assertEquals(approved,send(manager,path(result),approve,200,key));
        assertEquals(moved,send(owner,order+"/transfers",transfer,201,key));
        sql.update("update user_account set active=false where id=?",ownerId);
        var detail=call("GET",order,cashier,null,200);
        assertEquals(moved,detail.get("transfers").get(0));
        assertEquals("18.00",detail.get("items").get(0).get("totalPrice").asString());
        assertEquals("12.00",detail.get("subtotal").asString());
        assertEquals(1,count("cancellation_request"));
        assertEquals(1,count("table_transfer"));
    }

    @Test void validationAndHistory() throws Exception {
        String order=open(false),item=line(order,999),path=cancel(item);
        var body=request(order,1,0,998);
        for (String role:List.of(cashier,kitchen)) send(role,path,body,403);
        for (String role:List.of(cashier,kitchen,waiter)) call("GET","/cancellations",role,null,403);
        for (String suffix:List.of("?bucket=x","?page=0&page=1","?size=101","?extra=x"))
            call("GET","/cancellations"+suffix,manager,null,400);
        send(other,path,body,404);
        send(waiter,path,body,400,new UUID(0,0));
        for (String reason:List.of(" x","x ","x\ny","x".repeat(251))) {
            var bad=new HashMap<>(body);
            bad.put("reason",reason);
            send(waiter,path,bad,400);
        }
        var result=send(owner,path,body,201);
        send(waiter,path,body,409);
        String insert="""
                insert into cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
                  requested_by,requested_at,version) values(gen_random_uuid(),?,?,?,?,'REQUESTED',false,?,now(),0)
                """;
        assertThrows(DataAccessException.class,()->sql.update(insert,a,UUID.fromString(item),1,"x",managerId));
        for (String assignment:List.of("quantity=1","reason='Novo'","requested_at=clock_timestamp()","status='APPROVED'",
                "status='REJECTED',version=1,decided_at=now(),decided_by=requested_by",
                "status='APPROVED',version=1,decided_at=requested_at-interval '1 day',decided_by=requested_by"))
            assertThrows(DataAccessException.class,()->sql.update("update cancellation_request set "+assignment+" where tenant_id=?",a));
        send(manager,path(result),decision(order,item,2,1,false),200);
        for (int n:List.of(0,1000))
            assertThrows(DataAccessException.class,()->sql.update(insert,a,UUID.fromString(item),n,"x",managerId));
        for (String reason:List.of(""," x","x ","x\ny"))
            assertThrows(DataAccessException.class,()->sql.update(insert,a,UUID.fromString(item),1,reason,managerId));
        UUID alien=account(b,"OWNER");
        assertThrows(DataAccessException.class,()->sql.update(insert,a,UUID.fromString(item),1,"x",alien));
        for (String statement:List.of("update cancellation_request set status=status","update table_transfer set reason=null",
                "delete from table_transfer","truncate table_transfer","delete from cancellation_request","truncate cancellation_request"))
            assertThrows(DataAccessException.class,()->sql.execute(statement));
        for(int n=0;n<2;n++) {
            int v=3+n*2;
            var r=send(waiter,path,request(order,v,v-1,n==0?998:1),201);
            send(manager,path(r),decision(order,item,v+1,v,true),200);
        }
        assertEquals(0,read("/kitchen/items").get("totalElements").asInt());
        assertEquals(3,read("/cancellations?bucket=HISTORY").get("totalElements").asInt());
        send(waiter,order+"/closing",rev(7),409);
        send(cashier,order+"/payments",pay(7),409);
        send(waiter,order+"/cancel",Map.of("version",7,"reason","Sem consumo"),200);
    }

    @Test void transferRaces() throws Exception {
        String order=open(true),to=destination(),path=order+"/transfers";
        var body=move(table,to,"01","12",0);
        String second=ROOT+"/"+send(owner,ROOT,Map.of("serviceType","TABLE","tableId",to),201).get("orderId").asString();
        queue("dining_table",UUID.fromString(Collections.min(List.of(table,to))),
                ()->send(owner,path,body,409),()->send(waiter,second+"/transfers",move(to,table,"12","01",0),409));
        send(owner,second+"/cancel",Map.of("version",0,"reason","Livre"),200);
        queue("dining_table",UUID.fromString(table),()->send(waiter,path,body,201),
                ()->assertTransition(send(owner,order+"/cancel",Map.of("version",0,"reason","Corrida"),409)));
        assertEquals(1,count("table_transfer"));
        assertEquals(to,read(order).get("tableId").asString());
    }

    String assertTransition(JsonNode error) {
        assertEquals("INVALID_TRANSITION",code(error));
        return code(error);
    }

    @Test void twoReservationsAndClosing() throws Exception {
        String order=open(true);
        var ids=send(waiter,order+"/batches",batch(0),201).get("itemIds");
        String first=ids.get(0).asString(),second=ids.get(1).asString();
        var r1=send(waiter,cancel(first),request(order,1,0,2),201);
        var r2=send(waiter,cancel(second),request(order,2,0,1),201);
        send(waiter,order+"/closing",rev(3),200);
        for(int v=4;v<=5;v++) {
            assertEquals("CANCELLATION_PENDING",code(send(manager,order+"/payments",override(v),409)));
            send(owner,path(v==4?r1:r2),decision(order,v==4?first:second,v,1,true),200);
        }
        assertEquals("CLOSING",read(order).get("status").asString());
        assertEquals("0.00",read(order).get("subtotal").asString());
        send(manager,order+"/cancel",Map.of("version",6,"reason","Sem consumo"),200);
        open(true);
    }

    @Test void destinationAndImmutableLabels() throws Exception {
        String order=open(true),to=destination(),from=add(TABLE,Map.of("label","11","capacity",2));
        String otherOrder=ROOT+"/"+send(manager,ROOT,Map.of("serviceType","TABLE","tableId",from),201).get("orderId").asString();
        queue("dining_table",UUID.fromString(to),
                ()->send(waiter,order+"/transfers",move(table,to,"01","12",0),201),
                ()->send(manager,otherOrder+"/transfers",move(from,to,"11","12",0),409));
        call("PUT",TABLE+"/"+to,manager,Map.of("label","13","capacity",4,"version",0),200);
        var detail=read(order);
        assertEquals("13",detail.get("tableLabel").asString());
        assertEquals("12",detail.get("transfers").get(0).get("toLabel").asString());
        call("PATCH",TABLE+"/"+table+"/status",manager,state(false,0),200);
        assertEquals("TABLE_INACTIVE",code(send(waiter,order+"/transfers",move(to,table,"13","01",1),409)));
        String counter=open(false);
        assertTransition(send(waiter,counter+"/transfers",move(from,to,"11","13",0),409));
    }

    @Test void concurrentRequestsAndOldAdvance() throws Exception {
        String order=open(false),item=line(order,3);
        var body=request(order,1,0,1);
        queue("customer_order",id(order),()->send(waiter,cancel(item),body,201),()->send(manager,cancel(item),body,409));
        var row=read("/cancellations").get("items").get(0);
        queue("order_item",UUID.fromString(item),()->send(manager,path(row),decision(order,item,2,1,false),200),
                ()->send(kitchen,advance(item),stage(0),409));
        send(kitchen,advance(item),Map.of("version",2,"productionStatus","IN_PROGRESS"),200);
        var r=send(waiter,cancel(item),request(order,3,3,1),201);
        queue("customer_order",id(order),()->send(manager,path(r),decision(order,item,4,4,true),200),
                ()->send(cashier,order+"/payments",installment(4,"PIX","12.00"),409));
        assertEquals(0,count("payment"));
    }

    @Test void transferAgainstTableWriters() throws Exception {
        String order=open(true),to=destination();
        var command=move(table,to,"01","12",0);
        queue("dining_table",UUID.fromString(to),
                ()->send(waiter,order+"/transfers",command,201),
                ()->send(manager,ROOT,Map.of("serviceType","TABLE","tableId",to),409),
                ()->call("PATCH",TABLE+"/"+to+"/status",owner,state(false,0),409),
                ()->call("PUT",TABLE+"/"+to,manager,Map.of("version",0,"label","13","capacity",4),200));
        assertEquals("13",read(order).get("tableLabel").asString());
        assertEquals(1,count("customer_order"));
    }

    @Test void transferAgainstCheckoutAndBill() throws Exception {
        String order=open(true),to=destination();
        send(waiter,order+"/batches",batch(0),201);
        queue("dining_table",UUID.fromString(table),
                ()->send(waiter,order+"/transfers",move(table,to,"01","12",1),201),
                ()->assertTransition(send(cashier,order+"/closing",rev(1),409)),
                ()->assertTransition(send(manager,order+"/payments",override(1),409)));
        assertEquals(0,count("payment"));
        assertEquals("OPEN",read(order).get("status").asString());
    }

    @Test void zeroedPreparationIsNotAnOverride() throws Exception {
        String order=open(true);
        var items=send(waiter,order+"/batches",batch(0),201).get("itemIds");
        String first=items.get(0).asString(),second=items.get(1).asString();
        var r=send(waiter,cancel(first),request(order,1,0,2),201);
        send(manager,path(r),decision(order,first,2,1,true),200);
        send(kitchen,advance(second),stage(0),200);
        send(kitchen,advance(second),stage(1),200);
        send(cashier,order+"/payments",installment(3,"PIX","18.00"),201);
        assertEquals(0,sql.queryForObject("select count(*) from audit_event where tenant_id=? and action='CLOSING_OVERRIDDEN'",Integer.class,a));
        assertEquals("CLOSED",read(order).get("status").asString());
    }

    @Test void productionRaces() throws Exception {
        for (boolean ready:List.of(false,true)) for (boolean pauseFirst:List.of(false,true)) {
            String order=open(false),item=line(order,3);
            if (ready) {
                send(kitchen,advance(item),stage(0),200);
                send(kitchen,advance(item),stage(1),200);
            }
            int version=ready?2:0;
            Callable<?> pause=()->send(waiter,cancel(item),request(order,1,version,1),
                    pauseFirst?201:ready?403:409);
            Callable<?> progress=()->ready?send(waiter,ROOT+"/items/"+item+"/deliver",rev(2),pauseFirst?409:200)
                    :send(kitchen,advance(item),stage(0),pauseFirst?409:200);
            queue("order_item",UUID.fromString(item),pauseFirst?pause:progress,pauseFirst?progress:pause);
            if (!pauseFirst&&ready) {
                var exceptional=request(order,1,3,2);
                send(manager,cancel(item),exceptional,409);
                exceptional.put("deliveredException",true);
                send(waiter,cancel(item),exceptional,403);
                var approved=send(manager,cancel(item),exceptional,201);
                assertEquals(1,approved.get("validQuantity").asInt());
                send(cashier,order+"/payments",installment(2,"PIX","6.00"),201);
                send(waiter,cancel(item),request(order,1,3,1),403);
            }
        }
    }

    @Test void paymentAndDecisionRaces() throws Exception {
        for(boolean first:List.of(false,true)) {
            String order=open(false),item=line(order,3);
            Callable<?> pause=()->send(waiter,cancel(item),request(order,1,0,1),first?201:409);
            Callable<?> payment=()->send(cashier,order+"/payments",installment(1,"PIX","1.00"),first?409:201);
            queue("customer_order",id(order),first?pause:payment,first?payment:pause);
            if (!first) {
                assertEquals("ORDER_HAS_PAYMENTS",code(send(manager,cancel(item),request(order,2,0,1),409)));
                continue;
            }
            String path="/cancellations/"+read("/cancellations").get("items").get(0).get("request").get("requestId").asString()+"/decision";
            queue("customer_order",id(order),()->send(manager,path,decision(order,item,2,1,true),200),
                    ()->send(owner,path,decision(order,item,2,1,false),409));
            assertEquals("12.00",read(order).get("subtotal").asString());
        }
    }

    @Test void intentIncludesTargetAndEveryField() throws Exception {
        String order=open(true),item=line(order,3),to=destination();
        var transfer=move(table,to,"01","12",1);
        var original=sendAndVary(order+"/transfers",transfer,201);
        assertEquals(2,original.get("orderVersion").asInt());
        var result=sendAndVary(cancel(item),request(order,2,0,1),201);
        var rejection=decision(order,item,3,1,false);
        sendAndVary(path(result),rejection,200);
        sql.update("update user_account set active=false,auth_version=auth_version+1 where id=?",managerId);
        send(manager,order+"/transfers",transfer,401,replayKeys.get(order+"/transfers"));
        send(manager,cancel(item),request(order,2,0,1),401,replayKeys.get(cancel(item)));
        send(manager,path(result),rejection,401,replayKeys.get(path(result)));
        assertEquals(1,count("table_transfer"));
        assertEquals(1,count("cancellation_request"));
    }

    private final Map<String,UUID> replayKeys=new HashMap<>();

    JsonNode sendAndVary(String path,Map<String,Object> body,int status) throws Exception {
        UUID key=UUID.randomUUID();
        replayKeys.put(path,key);
        var original=send(manager,path,body,status,key);
        var fields=new HashSet<>(body.keySet());
        if (path.endsWith("/transfers")) fields.add("reason");
        for (String field:fields) {
            var changed=new HashMap<>(body);
            if (field.equals("decision")) {
                changed.put("decision","APPROVE");
                changed.remove("decisionReason");
            } else if (field.endsWith("Id")) changed.put(field,UUID.randomUUID());
            else if (field.equals("deliveredException")) changed.put(field,true);
            else if (body.get(field) instanceof Integer value) changed.put(field,value+1);
            else changed.put(field,"Outro");
            assertEquals("IDEMPOTENCY_CONFLICT",code(send(manager,path,changed,409,key)),field);
        }
        String otherPath=path.replaceFirst("[a-f0-9-]{36}",UUID.randomUUID().toString());
        assertEquals("IDEMPOTENCY_CONFLICT",code(send(manager,otherPath,body,409,key)));
        assertEquals(original,send(manager,path,body,status,key));
        return original;
    }

    @Test void rollbackAndReplay() throws Exception {
        String order=open(true),item=line(order,1),to=destination();
        retry(order+"/transfers",move(table,to,"01","12",1),201);
        retry(cancel(item),request(order,2,0,1),201);
        var row=read("/cancellations").get("items").get(0);
        retry(path(row),decision(order,item,3,1,true),200);
        assertEquals(4,read(order).get("version").asInt());
    }

    void retry(String path,Object body,int status) throws Exception {
        var key=UUID.randomUUID();
        for (String table:List.of("audit_event","idempotency_record")) {
            int events=count("audit_event"),keys=count("idempotency_record");
            String check=table.equals("audit_event")?"false":"response_status is null";
            sql.execute("alter table "+table+" add constraint fail_write check ("+check+") not valid");
            try { send(manager,path,body,503,key); }
            finally { sql.execute("alter table "+table+" drop constraint fail_write"); }
            assertEquals(events,count("audit_event"));
            assertEquals(keys,count("idempotency_record"));
        }
        queue("user_account",managerId,()->send(manager,path,body,status,key),()->send(manager,path,body,status,key));
        send(manager,path,body,status,key);
    }

    @Test void reportingByProductAndDecision() throws Exception {
        String pizza=open(false);
        send(waiter,pizza+"/batches",pizzaBatch(),201);
        String item=read(pizza).at("/items/0/itemId").asString();
        for(int n=0;n<3;n++) {
            var request=send(waiter,cancel(item),request(pizza,1+2*n,2*n,1),201);
            send(manager,path(request),decision(pizza,item,2+2*n,1+2*n,n!=2),200);
        }
        send(cashier,pizza+"/payments",installment(7,"PIX","27.00"),201);
        var second=installment(8,"PIX","27.00");
        second.remove("applyServiceFee");
        second.remove("expectedServiceFeePercentage");
        send(cashier,pizza+"/payments",second,201);
        String otherCategory=add(CAT,Map.of("name","Outra"));
        String same=add(PRODUCT,Map.of("categoryId",otherCategory,"name","Café","price","6.00","destination","BAR"));
        String tableOrder=open(true);
        line(tableOrder,2);
        sql.update("update product set name='Café novo' where id=?",UUID.fromString(coffee));
        send(waiter,tableOrder+"/batches",Map.of("version",1,"items",List.of(line(coffee,"6.00",1),line(same,"6.00",1))),201);
        var payment=installment(2,"CASH","24.00");
        payment.putAll(Map.of("overridePendingProduction",true,"overrideReason","Viagem"));
        send(manager,tableOrder+"/payments",payment,201);
        sql.update("update category set active=false,name='Desativada' where id=?",UUID.fromString(otherCategory));
        String partial=open(false);
        line(partial,2);
        send(cashier,partial+"/payments",installment(1,"PIX","6.00"),201);
        String active=open(false),paused=line(active,1);
        send(waiter,cancel(paused),request(active,1,0,1),201);
        String empty=open(false);
        send(waiter,empty+"/cancel",Map.of("version",0,"reason","Erro"),200);
        String zero=open(false),delivered=line(zero,1);
        send(kitchen,advance(delivered),stage(0),200);
        send(kitchen,advance(delivered),stage(1),200);
        send(waiter,ROOT+"/items/"+delivered+"/deliver",rev(2),200);
        var exception=request(zero,1,3,1);
        exception.put("deliveredException",true);
        send(manager,cancel(delivered),exception,201);
        send(manager,zero+"/cancel",Map.of("version",2,"reason","Sem consumo"),200);
        for(int i=0;i<2;i++) send(cashier,"/cash-register/shifts/"+shift+"/movements",
                Map.of("type","DEPOSIT","amount","5.00","reason","Troco"),201);
        var report=read("/reports/summary");
        assertEquals("78.00",report.at("/sales/subtotal").asString());
        assertEquals(1,report.at("/sales/tableCount").asInt());
        assertEquals(1,report.at("/sales/counterCount").asInt());
        assertEquals("84.00",report.at("/receipts/appliedAmount").asString());
        assertEquals("10.00",report.at("/movements/depositAmount").asString());
        var totals=report.get("cancellations");
        assertEquals(3,totals.get("approvedCount").asInt());
        assertEquals(2,totals.get("distinctItemCount").asInt());
        assertEquals(1,totals.get("deliveredExceptionCount").asInt());
        assertEquals(1,totals.get("rejectedCount").asInt());
        assertEquals(2,totals.get("cancelledOrderCount").asInt());
        assertEquals(4,read("/reports/cancellations").get("totalElements").asInt());
        var products=read("/reports/products").get("items");
        assertEquals(3,products.size());
        assertEquals("PIZZA",products.at("/0/itemType").asString());
        assertEquals("Café novo",products.at("/1/productName").asString());
        assertEquals("Desativada",products.at("/2/currentCategoryName").asString());
        BigDecimal sum=BigDecimal.ZERO;
        for(var row:products) sum=sum.add(new BigDecimal(row.get("revenue").asString()));
        assertEquals("78.00",sum.toPlainString());
    }

    @Test void calendarWritersSerializeBothWays() throws Exception {
        var global=accounts.findByEmail(email).orElseThrow().id;
        sql.update("update user_account set must_change_password=false where id=?",global);
        try {
            var admin=token(global);
            call("GET","/reports/summary?invalid=1",admin,null,403);
            for(boolean zone:List.of(false,true)) {
                int version=0;
                for(boolean editFirst:List.of(true,false)) for(String command:List.of("payment","empty","decision","exception")) {
                    String order=open(false);
                    var key=UUID.randomUUID();
                    Callable<?> write;
                    if (command.equals("empty")) {
                        write=()->send(owner,order+"/cancel",Map.of("version",0,"reason","Erro"),200,key);
                    } else {
                        String item=line(order,2);
                        if (command.equals("payment")) {
                            write=()->send(cashier,order+"/payments",installment(1,"PIX","12.00"),201,key);
                        } else if (command.equals("decision")) {
                            var request=send(waiter,cancel(item),request(order,1,0,1),201);
                            write=()->send(manager,path(request),decision(order,item,2,1,false),200,key);
                        } else {
                            send(kitchen,advance(item),stage(0),200);
                            send(kitchen,advance(item),stage(1),200);
                            send(waiter,ROOT+"/items/"+item+"/deliver",rev(2),200);
                            var request=request(order,1,3,1);
                            request.put("deliveredException",true);
                            write=()->send(manager,cancel(item),request,201,key);
                        }
                    }
                    int v=version++;
                    String timezone=v%2==0?"America/Sao_Paulo":"America/Manaus";
                    Callable<?> edit=zone?()->call("PUT","/admin/tenants/"+a,admin,Map.of("name","Restaurante",
                            "displayName","Loja","slug","loja-"+a,"timezone",timezone,"version",v),200):
                            ()->call("PUT",SETTINGS,owner,settings("10.00",v%2==0?"23:59":"00:00",v),200);
                    queue(zone?"tenant":"tenant_settings",a,editFirst?edit:write,editFirst?write:edit);
                    String sqlDay=command.equals("payment")||command.equals("empty")?
                        "select closed_operational_date from customer_order where id=?":
                        "select decided_operational_date from cancellation_request r join order_item i on i.id=r.order_item_id join order_batch b on b.id=i.batch_id where b.order_id=?";
                    var frozen=sql.queryForObject(sqlDay,java.time.LocalDate.class,id(order));
                    assertNotNull(frozen);
                    write.call();
                    assertEquals(frozen,sql.queryForObject(sqlDay,java.time.LocalDate.class,id(order)));
                }
            }
        } finally {
            sql.update("update user_account set must_change_password=true where id=?",global);
        }
    }
}

``````

## comanda-digital-backend/src/test/java/br/com/comanda/identity/AdministrationTest.java

``````java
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

    @Autowired org.springframework.transaction.support.TransactionTemplate tx;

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
                select to_jsonb(o)-array['closed_operational_date','service_fee_applied','service_fee_percentage_snapshot','service_fee_amount_snapshot'] as orders,to_jsonb(b) as batches,to_jsonb(p)-array['shift_id','operational_date'] as payment,to_jsonb(r) as reservation,
                  to_jsonb(i)-array['item_type','pizza_size_id','size_name_snapshot','pricing_rule_snapshot',
                    'base_price_snapshot','addons_price_snapshot','flavor_count','option_count'] as item
                from legacy.customer_order o left join legacy.order_batch b on b.order_id=o.id
                left join legacy.order_item i on i.batch_id=b.id left join legacy.payment p on p.order_id=o.id
                left join legacy.idempotency_record r on r.response_body->>'batchId'=b.id::text order by o.id,i.id
                """;
        var frozen=sql.queryForList(history);
        var checksums=sql.queryForList("select version,checksum from legacy.flyway_schema_history where version is not null order by version");
        Flyway.configure().dataSource(dataSource).schemas("legacy").target("5").load().migrate();
        assertEquals(frozen,sql.queryForList(history));
        sql.update("update legacy.customer_order set status='CLOSED',closed_by=opened_by,closed_at=opened_at where number='000000001'");
        assertThrows(org.flywaydb.core.api.FlywayException.class,upgrade::migrate);
        sql.update("update legacy.customer_order set status='OPEN',closed_by=null,closed_at=null where number='000000001'");
        Flyway.configure().dataSource(dataSource).schemas("legacy").target("6").load().migrate();
        var v6=sql.queryForList("select version,checksum from legacy.flyway_schema_history where version is not null order by version");
        sql.update("""
                insert into legacy.cash_register_shift(id,tenant_id,opened_by,opened_at,operational_date,opening_float)
                select gen_random_uuid(),tenant_id,id,now(),current_date,0 from legacy.user_account
                """);
        assertEquals(frozen,sql.queryForList(history));
        tx.executeWithoutResult(state->{
            sql.execute("set local search_path=legacy");
            sql.execute("""
                    insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount,shift_id,operational_date)
                    select gen_random_uuid(),o.tenant_id,o.id,o.opened_by,'PIX',48,48,s.id,current_date
                    from customer_order o join cash_register_shift s on s.tenant_id=o.tenant_id where o.status='CLOSING';
                    update customer_order set status='CLOSED',closed_at=clock_timestamp(),closed_by=opened_by,
                    service_fee_applied=false,service_fee_percentage_snapshot=10,service_fee_amount_snapshot=0 where status='CLOSING'
                    """);
        });
        var beforeV8=sql.queryForList(history);
        Flyway.configure().dataSource(dataSource).schemas("legacy").target("7").load().migrate();
        var v7=sql.queryForList("select version,checksum from legacy.flyway_schema_history where version is not null order by version");
        sql.update("""
                insert into legacy.cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
                    requested_by,requested_at,decided_by,decided_at,version)
                select gen_random_uuid(),b.tenant_id,i.id,1,'Erro','APPROVED',true,b.sent_by,b.sent_at,b.sent_by,b.sent_at,1
                from legacy.order_item i join legacy.order_batch b on b.id=i.batch_id join legacy.customer_order o on b.order_id=o.id
                where o.status='OPEN' and i.production_status='DELIVERED'
                """);
        sql.update("""
                insert into legacy.cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
                    requested_by,requested_at,version)
                select gen_random_uuid(),b.tenant_id,i.id,1,'Erro','REQUESTED',false,b.sent_by,b.sent_at,0
                from legacy.order_item i join legacy.order_batch b on b.id=i.batch_id join legacy.customer_order o on b.order_id=o.id
                where o.status='OPEN' and i.production_status='PENDING'
                """);
        long ddl=System.nanoTime();
        var lsn=sql.queryForObject("select pg_current_wal_insert_lsn()::text",String.class);
        assertEquals(1,upgrade.migrate().migrationsExecuted);
        System.out.println("V8 ms="+(System.nanoTime()-ddl)/1000000+" WAL="+sql.queryForObject(
                "select pg_wal_lsn_diff(pg_current_wal_insert_lsn(),?::pg_lsn)",Long.class,lsn));
        upgrade.validate();
        assertEquals(v6,sql.queryForList("select version,checksum from legacy.flyway_schema_history where version<'7' order by version"));
        assertEquals(2,count("legacy.cash_register_shift"));
        assertEquals(0,count("legacy.table_transfer"));
        assertEquals(4,count("legacy.cancellation_request where decided_operational_date is null"));
        assertEquals(v7,sql.queryForList("select version,checksum from legacy.flyway_schema_history where version<'8' order by version"));
        assertThrows(org.springframework.dao.DataAccessException.class,()->sql.update("update legacy.customer_order set closed_operational_date=current_date where status='CLOSED'"));
        assertThrows(org.springframework.dao.DataAccessException.class,()->sql.update("update legacy.cancellation_request set decided_operational_date=current_date"));
        assertEquals(checksums,sql.queryForList("select version,checksum from legacy.flyway_schema_history where version not in ('5','6','7','8') order by version"));
        assertEquals(beforeV8,sql.queryForList(history));
        assertEquals(24,count("legacy.order_item where item_type='SIMPLE' and base_price_snapshot=6 and addons_price_snapshot=0"));
        assertEquals(0,upgrade.migrate().migrationsExecuted);
        assertEquals(before,sql.queryForList(snapshot));
        assertEquals(catalog,sql.queryForList(menu));
        assertEquals(2,count("legacy.user_account where version=0"));
        tx.executeWithoutResult(state->{
            sql.execute("set local search_path=legacy");
            var actor=sql.queryForObject("select id from user_account where active",UUID.class);
            var tenant=sql.queryForObject("select tenant_id from user_account where active",UUID.class);
            try {
                var bearer=token(actor);
                var day=sql.queryForObject("select current_date::text",String.class);
                String path="/reports/summary?date="+day;
                var initial=call("GET",path,bearer,null,200);
                var plan=sql.queryForList("""
                        explain (analyze,buffers) select
                        exists(select from customer_order where tenant_id=? and status='CLOSED' and closed_operational_date is null),
                        exists(select from customer_order where tenant_id=? and status='CANCELLED' and closed_operational_date is null),
                        exists(select from payment where tenant_id=? and operational_date is null and status='CONFIRMED'),
                        exists(select from cancellation_request where tenant_id=? and status in ('APPROVED','REJECTED') and decided_operational_date is null)
                        """,String.class,tenant,tenant,tenant,tenant);
                System.out.println("V8 legacy "+plan.getFirst()+" "+plan.get(1)+" "+plan.getLast());
                for(String flag:List.of("hasClosedOrders","hasCancelledOrders","hasConfirmedPayments","hasDecisions"))
                    assertTrue(initial.get("undated").get(flag).asBoolean());
                assertEquals("48.00",initial.at("/receipts/appliedAmount").asString());
                assertEquals("0.00",initial.at("/sales/total").asString());
                assertEquals(0,initial.at("/cancellations/approvedCount").asInt());
                sql.update("""
                        update cancellation_request set status='REJECTED',decision_reason='Manter',version=1,
                        decided_at=clock_timestamp(),decided_by=requested_by,decided_operational_date=current_date
                        where status='REQUESTED' and tenant_id=?
                        """,tenant);
                sql.update("""
                        update customer_order set status='CLOSED',closed_by=opened_by,closed_at=clock_timestamp(),
                        closed_operational_date=current_date,service_fee_applied=false,service_fee_percentage_snapshot=10,
                        service_fee_amount_snapshot=0 where status='OPEN' and tenant_id=?
                        """,tenant);
                var after=call("GET",path,bearer,null,200);
                assertEquals("42.00",after.at("/sales/subtotal").asString());
                assertEquals(1,after.at("/cancellations/rejectedCount").asInt());
            } catch(Exception ex) {throw new AssertionError(ex);}
        });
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

``````

## comanda-digital-backend/src/test/java/br/com/comanda/identity/RegisterTest.java

``````java
package br.com.comanda.identity;

import java.util.*;
import java.util.concurrent.*;
import org.postgresql.util.PSQLException;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataAccessException;
import static org.junit.jupiter.api.Assertions.*;

class RegisterTest extends OrderingFixture {
    static final String ROOT_SHIFT="/cash-register/shifts";
    String path() { return ROOT_SHIFT+"/"+shift; }
    Object counts(String cash,String pix) {
        return Map.of("CASH",cash,"PIX",pix,"CREDIT_CARD","0.00","DEBIT_CARD","0.00");
    }
    Object close(Object totals) {
        return Map.of("version",0,"expectedTotals",totals,"countedAmounts",counts("180.00","60.00"));
    }

    @Test void reconciliationAndReplay() throws Exception {
        var order=open(false);
        send(waiter,order+"/batches",Map.of("version",0,"items",List.of(line(coffee,"6.00",26))),201);
        var first=installment(1,"PIX","60.00");
        first.put("applyServiceFee",true);
        assertTrue(call("GET",order,waiter,null,200).get("activeShiftId").isNull());
        send(waiter,order+"/payments",first,403);
        sql.update("update tenant_settings set allow_waiter_close_order=true where tenant_id=?",a);
        UUID key=UUID.randomUUID();
        var partial=send(waiter,order+"/payments",first,201,key);
        assertEquals("111.60",partial.get("remainingBalance").asString());
        assertEquals(waiterId.toString(),partial.get("receivedBy").asString());
        send(waiter,order+"/reopen",rev(2),409);
        sql.update("update tenant_settings set allow_waiter_close_order=false,service_fee_percentage=0 where tenant_id=?",a);
        send(waiter,order+"/payments",first,403,key);
        var cash=Map.of("method","CASH","receivedAmount","120.00","shiftId",shift,"version",2);
        var receipt=send(cashier,order+"/payments",cash,201,key);
        assertEquals("8.40",receipt.get("changeAmount").asString());
        assertEquals("171.60",read(order).get("paidAmount").asString());
        var stale=close(read(path()).get("totals"));
        for (String type:List.of("DEPOSIT","WITHDRAWAL")) {
            var move=Map.of("type",type,"amount",type.equals("DEPOSIT")?"20.00":"50.00","reason","Reserva");
            var movement=send(cashier,path()+"/movements",move,201,key);
            assertEquals(movement,send(cashier,path()+"/movements",move,201,key));
            key=UUID.randomUUID();
        }
        assertEquals("RECONCILIATION_CHANGED",code(send(owner,path()+"/close",stale,409)));
        var totals=read(path()).get("totals");
        assertEquals("181.60",totals.get("expectedAmounts").get("CASH").asString());
        var report=send(owner,path()+"/close",close(totals),200,key);
        assertEquals(report,send(owner,path()+"/close",close(totals),200,key));
        assertEquals(report,read(path()));
        assertEquals("-1.60",report.get("reconciliation").get(0).get("differenceAmount").asString());
        assertEquals("SHIFT_CLOSED",code(send(owner,path()+"/close",close(totals),409)));
        var opening=Map.of("openingFloat","0.00");
        var next=send(owner,ROOT_SHIFT,opening,201,key);
        assertEquals(next,send(owner,ROOT_SHIFT,opening,201,key));
        assertEquals("SHIFT_ALREADY_OPEN",code(send(cashier,ROOT_SHIFT,opening,409)));
        assertEquals(report,read(path()));
    }

    @Test void guards() throws Exception {
        for (String token:List.of(waiter,kitchen)) call("GET",path(),token,null,403);
        call("GET",path(),other,null,404);
        var invalidFloat=assertThrows(DataAccessException.class,()->sql.update("""
                insert into cash_register_shift(id,tenant_id,opened_by,opened_at,operational_date,opening_float)
                values(gen_random_uuid(),?,?,now(),current_date,'NaN')
                """,a,ownerId));
        assertConstraint(invalidFloat,"ck_float");
        var invalidCount=assertThrows(DataAccessException.class,()->sql.update("""
                insert into shift_reconciliation values(?,?,'CASH',0,'NaN','NaN')
                """,a,shift));
        assertConstraint(invalidCount,"ck_counted");
        for (var bad:List.of("NaN","Infinity","-Infinity","0")) assertThrows(DataAccessException.class,()->sql.update("""
                insert into cash_register_movement(id,tenant_id,shift_id,created_by,amount,type,reason,occurred_at,operational_date)
                values(gen_random_uuid(),?,?,?,?::numeric, 'DEPOSIT','Teste',now(),current_date)
                """,a,shift,managerId,bad));
        assertThrows(DataAccessException.class,()->sql.update("update cash_register_shift set status='CLOSED',closed_by=opened_by,closed_at=opened_at,version=1 where id=?",shift));
        assertThrows(DataAccessException.class,()->sql.update("insert into shift_reconciliation values(?,?,'CASH',0,0,0)",a,shift));
        for (var table:List.of("shift_reconciliation","cash_register_movement","cash_register_shift")) {
            assertThrows(DataAccessException.class,()->sql.execute("delete from "+table+" where false"));
            assertThrows(DataAccessException.class,()->sql.execute("truncate "+table+" cascade"));
        }
    }

    private void assertConstraint(DataAccessException error,String name) {
        var pg=assertInstanceOf(PSQLException.class,error.getMostSpecificCause());
        assertEquals("23514",pg.getSQLState());
        assertEquals(name,pg.getServerErrorMessage().getConstraint());
    }

    private static final String LEGACY_PAYMENT="""
            insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount)
            values(gen_random_uuid(),?,?,?,'PIX',30,30)
            """;

    // DDL restrita à transação de teste, revertida pelo Spring. A guarda de turno
    // executaria antes dos CHECKs e ocultaria a restrição sob teste.
    @Test @Transactional void newPaymentRequiresShift() throws Exception {
        String order=open(false);
        sql.execute("alter table payment disable trigger check_open");
        sql.execute("alter table payment drop constraint ck_payment_date");
        assertConstraint(assertThrows(DataAccessException.class,
                ()->sql.update(LEGACY_PAYMENT,a,id(order),ownerId)),"ck_payment_shift");
    }

    @Test @Transactional void historicalPaymentOutsideShift() throws Exception {
        String order=open(false);
        send(waiter,order+"/batches",batch(0),201);
        sql.execute("alter table payment disable trigger check_open");
        sql.execute("alter table payment drop constraint ck_payment_date, drop constraint ck_payment_shift");
        sql.execute("alter table customer_order drop constraint ck_order_closed_day");
        sql.update(LEGACY_PAYMENT,a,id(order),ownerId);
        sql.update("update customer_order set status='CLOSED',closed_by=?,closed_at=clock_timestamp() where id=?",ownerId,id(order));
        var detail=read(order);
        var summary=read("/reports/summary");
        assertTrue(summary.at("/undated/hasClosedOrders").asBoolean());
        assertTrue(summary.at("/undated/hasConfirmedPayments").asBoolean());
        assertEquals("0.00",summary.at("/receipts/appliedAmount").asString());
        assertFalse(call("GET","/reports/summary",other,null,200).at("/undated/hasClosedOrders").asBoolean());
        var payment=detail.get("payments").get(0);
        assertTrue(payment.get("shiftId").isNull());
        assertTrue(payment.get("operationalDate").isNull());
        assertTrue(detail.get("serviceFeeApplied").isNull());
        assertTrue(detail.get("serviceFeePercentage").isNull());
        assertEquals("30.00",detail.get("paidAmount").asString());
        assertEquals("0.00",detail.get("remainingBalance").asString());
        var totals=read(path()).get("totals");
        assertEquals(0,totals.get("paymentCount").asInt());
        assertEquals("0.00",totals.get("expectedAmounts").get("PIX").asString());
    }

    @Test void pendingTableAllowsPartialWithoutOverride() throws Exception {
        String order=open(true);
        send(waiter,order+"/batches",batch(0),201);
        sql.update("update tenant_settings set allow_waiter_close_order=true where tenant_id=?",a);
        var partial=installment(1,"PIX","10.00");
        partial.putAll(Map.of("overridePendingProduction",true,"overrideReason","Viagem"));
        for (String actor:List.of(owner,manager))
            assertEquals("OVERRIDE_NOT_APPLICABLE",code(send(actor,order+"/payments",partial,409)));
        var result=send(waiter,order+"/payments",installment(1,"PIX","10.00"),201);
        assertEquals("CLOSING",result.get("status").asString());
        assertEquals("20.00",result.get("remainingBalance").asString());
        assertThrows(DataAccessException.class,()->sql.update(
                "update customer_order set service_fee_applied=true where id=?",id(order)));
    }

    @Test void publicValidationFields() throws Exception {
        assertTrue(send(owner,ROOT_SHIFT,Map.of("openingFloat","-1.00"),400).get("fields").has("openingFloat"));
        assertTrue(send(owner,path()+"/movements",Map.of("type","DEPOSIT","amount","0.00","reason","Teste"),400)
                .get("fields").has("amount"));
        var totals=json.readTree(read(path()).get("totals").toString()).deepCopy();
        var bad=Map.of("version",0,"expectedTotals",totals,"countedAmounts",counts("-0.00","0.00"));
        assertTrue(send(owner,path()+"/close",bad,400).get("fields").has("countedAmounts"));
        var invalid=totals.toString().replace("\"100.00\"","\"-0.00\"");
        assertTrue(send(owner,path()+"/close",close(json.readTree(invalid)),400).get("fields").has("expectedTotals"));
    }

    @Test void competingOpenings() throws Exception {
        send(owner,path()+"/close",close(read(path()).get("totals")),200);
        var outcomes=new ConcurrentLinkedQueue<String>();
        Callable<Void> openShift=()->{
            var request=org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(ROOT_SHIFT)
                    .header("Authorization",cashier).header("Idempotency-Key",UUID.randomUUID())
                    .contentType("application/json").content("{\"openingFloat\":\"0.00\"}");
            var response=mvc.perform(request).andReturn().getResponse();
            var body=json.readTree(response.getContentAsByteArray());
            outcomes.add(response.getStatus()+" "+(response.getStatus()==201?body.get("status").asString():code(body)));
            return null;
        };
        queue("tenant",a,openShift,openShift);
        assertEquals(List.of("201 OPEN","409 SHIFT_ALREADY_OPEN"),outcomes.stream().sorted().toList());
    }

    @Test void independentPaymentsShareShift() throws Exception {
        String first=open(false),second=open(false);
        for(String order:List.of(first,second)) send(waiter,order+"/batches",batch(0),201);
        try(var pool=Executors.newVirtualThreadPerTaskExecutor();var gate=dataSource.getConnection()) {
            gate.setAutoCommit(false);
            try(var lock=gate.prepareStatement("select id from customer_order where id=? for update")) {
                lock.setObject(1,id(first));
                assertTrue(lock.executeQuery().next());
                var blocked=pool.submit(()->send(cashier,first+"/payments",pay(1),201));
                try {
                    waiting(1);
                    pool.submit(()->send(manager,second+"/payments",pay(1),201)).get(5,TimeUnit.SECONDS);
                    assertFalse(blocked.isDone());
                    assertEquals(1,count("payment"));
                } finally { gate.rollback(); }
                blocked.get(5,TimeUnit.SECONDS);
            }
        }
        assertEquals(2,read(path()).get("totals").get("paymentCount").asInt());
    }

    @Test void compensatedMovementsAndRollback() throws Exception {
        var before=read(path()).get("totals");
        for(String type:List.of("DEPOSIT","WITHDRAWAL"))
            send(cashier,path()+"/movements",Map.of("type",type,"amount","10.00","reason","Teste"),201);
        var totals=read(path()).get("totals");
        assertEquals(before.get("expectedAmounts"),totals.get("expectedAmounts"));
        assertEquals("RECONCILIATION_CHANGED",code(send(owner,path()+"/close",close(before),409)));
        var key=UUID.randomUUID();
        int records=count("idempotency_record"),events=count("audit_event");
        for(String table:List.of("audit_event","idempotency_record")) {
            var check=table.equals("audit_event")?"action<>'SHIFT_CLOSED'":"response_status is null";
            sql.execute("alter table "+table+" add constraint reject_close check ("+check+") not valid");
            try { send(owner,path()+"/close",close(totals),503,key); }
            finally { sql.execute("alter table "+table+" drop constraint reject_close"); }
            assertEquals("OPEN",read(path()).get("shift").get("status").asString());
            assertEquals(0,count("shift_reconciliation"));
            assertEquals(records,count("idempotency_record"));
            assertEquals(events,count("audit_event"));
        }
        send(owner,path()+"/close",close(totals),200,key);
        assertEquals(4,count("shift_reconciliation"));
    }

    @Test void pizzaAndPaymentRace() throws Exception {
        String product=add(PRODUCT,Map.of("categoryId",cat,"type","PIZZA","destination","KITCHEN","name","Pizza"));
        String size=add(PRODUCT+"/"+product+"/sizes",Map.of("name","Grande","maxFlavors",1));
        String flavor=add(PRODUCT+"/"+product+"/flavors",Map.of("name","Calabresa",
                "prices",List.of(Map.of("sizeId",size,"price","50.00"))));
        var choice=Map.of("sizeId",size,"flavorIds",List.of(flavor),"addonIds",List.of(),"expectedPricingRule","HIGHEST_PRICE");
        var pizza=Map.of("version",1,"items",List.of(Map.of("productId",product,"quantity",1,
                "expectedUnitPrice","50.00","pizza",choice)));
        for(boolean batchWins:List.of(true,false)) {
            String order=open(false);
            send(waiter,order+"/batches",batch(0),201);
            Callable<?> batch=()->send(waiter,order+"/batches",pizza,batchWins?201:409);
            Callable<?> payment=()->send(cashier,order+"/payments",pay(1),batchWins?409:201);
            queue("customer_order",id(order),batchWins?batch:payment,batchWins?payment:batch);
            var detail=read(order);
            assertEquals(batchWins?"80.00":"30.00",detail.get("subtotal").asString());
            assertEquals(batchWins?"OPEN":"CLOSED",detail.get("status").asString());
        }
    }

    @Test void settingsAndBatchLocks() throws Exception {
        String order=open(false);
        send(waiter,order+"/batches",batch(0),201);
        queue("tenant_settings",a,()->call("PUT",SETTINGS,owner,settings("11.00","05:00",0),200),
                ()->send(cashier,order+"/payments",pay(1),409));
        var body=pay(1);
        body.put("expectedServiceFeePercentage","11.00");
        queue("customer_order",id(order),()->send(cashier,order+"/payments",body,201),
                ()->send(waiter,order+"/batches",batch(1),409));
        assertEquals("CLOSED",read(order).get("status").asString());
    }

    @Test void legacyOnlyReplays() throws Exception {
        String order=open(false);
        for(boolean override:List.of(true,false)) {
            var body=new LinkedHashMap<String,Object>();
            body.put("version",1);
            body.put("method","PIX");
            body.put("receivedAmount","30.00");
            if (override) {
                body.put("overridePendingProduction",true);
                body.put("overrideReason","Viagem");
            }
            var key=UUID.randomUUID();
            assertEquals("PAYMENT_CONTEXT_REQUIRED",code(send(manager,order+"/payments",body,409,key)));
            var original=new LinkedHashMap<>(body);
            if (!override) {
                original.put("overridePendingProduction",null);
                original.put("overrideReason",null);
            }
            String payload="{\"operation\":\"CONFIRM_PAYMENT\",\"target\":\""+id(order)+"\",\"body\":"+json.writeValueAsString(original)+"}";
            sql.update("""
                    insert into idempotency_record(id,tenant_id,actor_id,operation,idempotency_key,request_hash,response_status,response_body)
                    values(gen_random_uuid(),?,?,'CONFIRM_PAYMENT',?,sha256(convert_to(?,'UTF8')),201,'{"status":"CLOSED"}')
                    """,a,managerId,key,payload);
            assertEquals("CLOSED",send(manager,order+"/payments",body,201,key).get("status").asString());
        }
        assertEquals(0,count("payment"));
    }

    @Test void shiftSerialization() throws Exception {
        var movement=Map.of("type","WITHDRAWAL","amount","110.00","reason","Retirada");
        var before=close(read(path()).get("totals"));
        queue("cash_register_shift",shift,()->send(cashier,path()+"/movements",movement,201),
                ()->send(manager,path()+"/close",before,409));
        var after=read(path()).get("totals");
        assertEquals("-10.00",after.get("expectedAmounts").get("CASH").asString());
        queue("cash_register_shift",shift,()->send(owner,path()+"/close",close(after),200),
                ()->send(cashier,path()+"/movements",movement,409));
        assertEquals(4,count("shift_reconciliation"));
        assertEquals(1,count("cash_register_movement"));
    }

    @Test void fourMethodsAcrossShifts() throws Exception {
        var order=open(false);
        send(waiter,order+"/batches",batch(0),201);
        String path=order+"/payments";
        var first=installment(1,"CREDIT_CARD","0.01");
        send(cashier,path,first,201);
        assertEquals("SERVICE_FEE_FROZEN",code(send(owner,path,pay(2),409)));
        var oldShift=shift;
        var initial=read(path()).get("totals");
        send(owner,path()+"/close",close(initial),200);
        shift=UUID.fromString(send(manager,ROOT_SHIFT,Map.of("openingFloat","0.00"),201).get("shiftId").asString());
        assertEquals("SHIFT_CLOSED",code(send(owner,path,Map.of("version",2,"shiftId",oldShift,
                "method","CASH","receivedAmount","1.00"),409)));
        int v=2;
        for(String method:List.of("DEBIT_CARD","PIX","CASH")) {
            var result=send(manager,path,Map.of("version",v,"method",method,"shiftId",shift,
                    "receivedAmount",method.equals("CASH")?"30.00":"1.00"),201);
            assertEquals(++v,result.get("version").asInt());
        }
        assertEquals(4,read(order).get("payments").size());
        assertEquals("CLOSED",read(order).get("status").asString());
        assertEquals("27.99",read(path()).get("totals").get("cashAppliedAmount").asString());
        assertThrows(DataAccessException.class,()->sql.update("update customer_order set status='OPEN',closed_by=null,closed_at=null where id=?",id(order)));
    }

    private int selectCount(String route) throws Exception {
        sql.execute("select pg_stat_statements_reset()");
        read(route);
        int count=sql.queryForObject("""
                select sum(calls) from pg_stat_statements where query ilike 'select %'
                and query not ilike '%pg_stat_statements%'
                """,Integer.class);
        System.out.printf("CD007 %s selects=%d%n",route.startsWith(ROOT_SHIFT)?"report":"detail",count);
        assertTrue(count>0 && count<=(route.startsWith(ROOT_SHIFT)?5:7));
        return count;
    }

    @Test void plans() throws Exception {
        String order=open(false);
        send(waiter,order+"/batches",batch(0),201);
        sql.execute("create extension if not exists pg_stat_statements");
        int detailQueries=selectCount(order),reportQueries=selectCount(path());
        sql.update("""
                insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount,shift_id,operational_date)
                select gen_random_uuid(),?,?,?,'PIX',0.01,0.01,?,current_date from generate_series(1,100)
                """,a,id(order),managerId,shift);
        sql.update("""
                insert into cash_register_movement(id,tenant_id,shift_id,created_by,amount,type,reason,occurred_at,operational_date)
                select gen_random_uuid(),?,?,?,1,'DEPOSIT','Teste',now(),current_date from generate_series(1,10000)
                """,a,shift,managerId);
        sql.execute("analyze payment");
        sql.execute("analyze cash_register_movement");
        assertEquals(detailQueries,selectCount(order));
        assertEquals(reportQueries,selectCount(path()));
        for (String query:List.of("select * from payment where tenant_id=? and order_id=? order by confirmed_at,id",
                "select type,count(*),sum(amount) from cash_register_movement where tenant_id=? and shift_id=? group by type")) {
            var plan=sql.queryForList("explain (analyze,buffers) "+query,String.class,a,query.contains("payment")?id(order):shift);
            plan.stream().filter(l->!l.contains("Cond:")&&!l.contains("Filter:")).forEach(l->System.out.println("CD007 "+l));
        }
        assertEquals(100,read(order).get("payments").size());
        assertEquals(10000,read(path()).get("totals").get("movementCount").asInt());
    }
}

``````

## comanda-digital-backend/src/test/java/br/com/comanda/identity/OrderingTest.java

``````java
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
        assertEquals("IDEMPOTENCY_CONFLICT",code(send(token(managerId),order+"/payments",pay(1),409,key)));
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
            var result=send(cashier,path,installment(1,method,"30.00"),201);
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
        assertEquals("PRODUCTION_PENDING",code(send(waiter,order+"/payments",pay(1),409)));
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
                        order+"/payments",s||c,advance(item),k,ROOT+"/items/"+item+"/deliver",s);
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
        var item=sql.queryForObject("select id from order_item where tenant_id=? limit 1",UUID.class,a);
        var result2=send(owner,ROOT+"/items/"+item+"/cancellations",Map.of("orderId",id(order),
                "orderVersion",0,"itemVersion",0,"quantity",999,"reason","Erro","deliveredException",false),201);
        send(manager,"/cancellations/"+result2.get("request").get("requestId").asString()+"/decision",
                Map.of("orderId",id(order),"itemId",item,"orderVersion",1,"itemVersion",1,"version",0,"decision","APPROVE"),200);
        var next=send(owner,order+"/batches",Map.of("version",2,"items",List.of(line(coffee,"999999999999.99",999))),201);
        assertEquals("999998999999990000.01",next.get("subtotal").asString());
    }

    @Test @Timeout(120) void plans() throws Exception {
        sql.execute("create extension if not exists pg_stat_statements");
        sql.update("""
                insert into customer_order(id,tenant_id,number,service_type,customer_label,opened_by,status,closed_by,closed_at,
                    closed_operational_date,service_fee_applied,service_fee_percentage_snapshot,service_fee_amount_snapshot)
                select gen_random_uuid(),?,lpad(n::text,9,'0'),'COUNTER','B',?,
                case when n<=100 then 'OPEN' else 'CLOSED' end,case when n>100 then cast(? as uuid) end,
                case when n>100 then clock_timestamp()+interval '1 minute' end,case when n>100 then current_date end,
                case when n>100 then false end,case when n>100 then 0 end,case when n>100 then 0 end
                from generate_series(1,10000) n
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

``````

## comanda-digital-backend/src/test/java/br/com/comanda/identity/PizzaTest.java

``````java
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
    @Test void populatedV6() throws Exception {
        var order=open(true);
        send(waiter,order+"/batches",mixed("HIGHEST_PRICE","72.00"),201);
        org.flywaydb.core.Flyway.configure().dataSource(dataSource).schemas("pizza6").target("6").load().migrate();
        sql.update("insert into pizza6.tenant select * from public.tenant where id=?",a);
        for(String name:List.of("tenant_settings","user_account","dining_table","category","product","product_variant",
                "pizza_size","pizza_flavor","pizza_flavor_price","addon_option","pizza_option_price","customer_order",
                "order_batch","order_item","order_item_flavor","order_item_addon","cash_register_shift","idempotency_record"))
            if (name.equals("customer_order")) {
                sql.update("""
                        insert into pizza6.customer_order(id,tenant_id,number,service_type,table_id,customer_label,status,
                            version,opened_by,opened_at,closed_by,closed_at,cancellation_reason,service_fee_applied,
                            service_fee_percentage_snapshot,service_fee_amount_snapshot)
                        select id,tenant_id,number,service_type,table_id,customer_label,status,version,opened_by,opened_at,
                            closed_by,closed_at,cancellation_reason,service_fee_applied,service_fee_percentage_snapshot,
                            service_fee_amount_snapshot from public.customer_order where tenant_id=?
                        """,a);
            } else sql.update("insert into pizza6."+name+" select * from public."+name+" where tenant_id=?",a);
        String snapshot="""
                select (select jsonb_agg(to_jsonb(i) order by id) from pizza6.order_item i) lines,
                (select jsonb_agg(to_jsonb(r) order by id) from pizza6.idempotency_record r) replay,
                (select sum(unit_price_snapshot*quantity) from pizza6.order_item) subtotal,
                (select count(*) from pizza6.cash_register_shift) shifts
                """;
        var before=sql.queryForMap(snapshot);
        var migration=org.flywaydb.core.Flyway.configure().dataSource(dataSource).schemas("pizza6").load();
        assertEquals(2,migration.migrate().migrationsExecuted);
        migration.validate();
        assertEquals(before,sql.queryForMap(snapshot));
        assertEquals("156.00",before.get("subtotal").toString());
    }

    @Test void transferVersusPizza() throws Exception {
        String order=open(true),to=add(TABLE,Map.of("label","12","capacity",4));
        queue("customer_order",id(order),
                ()->send(waiter,order+"/transfers",Map.of("version",0,"fromTableId",table,"toTableId",to,
                        "expectedFromLabel","01","expectedToLabel","12"),201),
                ()->send(manager,order+"/batches",mixed("HIGHEST_PRICE","72.00"),409));
        assertEquals(0,count("order_batch"));
    }

    @Test void cancellationComposition() throws Exception {
        var order=open(false);
        send(waiter,order+"/batches",mixed("HIGHEST_PRICE","72.00"),201);
        var item=read("/kitchen/items?destination=KITCHEN").get("items").get(0);
        var itemId=item.get("itemId").asString();
        var result=send(waiter,ROOT+"/items/"+itemId+"/cancellations",Map.of("orderId",id(order),
                "orderVersion",1,"itemVersion",0,"quantity",1,"deliveredException",false,"reason","Duplicado"),201);
        var row=read("/cancellations").get("items").get(0);
        assertEquals(item.get("pizza"),row.get("pizza"));
        assertEquals("Sem cebola",row.get("notes").asString());
        assertFalse(row.toString().toLowerCase().contains("price"));
        send(manager,"/cancellations/"+result.get("request").get("requestId").asString()+"/decision",
                Map.of("orderId",id(order),"itemId",itemId,"orderVersion",2,"itemVersion",1,"version",0,"decision","APPROVE"),200);
        assertEquals("84.00",read(order).get("subtotal").asString());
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

``````

## comanda-digital-backend/src/test/java/br/com/comanda/identity/SessionTest.java

``````java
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
        assertEquals(8, sql.queryForObject("select count(*) from flyway_schema_history where success", Integer.class));
    }
}

``````

## comanda-digital-backend/src/test/java/br/com/comanda/billing/SettlementTest.java

``````java
package br.com.comanda.billing;

import br.com.comanda.tenant.BusinessCalendar;
import java.math.BigDecimal;
import java.time.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static br.com.comanda.billing.Settlement.*;

class SettlementTest {
    @Test void dates() {
        var zone=ZoneId.of("America/New_York");
        var calendar=new BusinessCalendar(zone,LocalTime.of(5,0));
        assertEquals(LocalDate.of(2025,12,31),calendar.day(Instant.parse("2026-01-01T09:59:00Z")));
        assertEquals(LocalDate.of(2026,1,1),calendar.day(Instant.parse("2026-01-01T10:00:00Z")));
        for (int h:new int[]{5,6}) assertEquals(LocalDate.of(2026,10,31),
                calendar.day(Instant.parse("2026-11-01T0"+h+":30:00Z")));
    }
    @Test void portions() {
        var max=new BigDecimal("999999999999999999.99");
        assertEquals(ZERO,fee(max,ZERO));
        assertEquals("0.01",fee(new BigDecimal("0.05"),BigDecimal.TEN).toPlainString());
        assertEquals(max,split(max.add(fee(max,new BigDecimal("100"))),max,"PIX").balance());
        assertEquals("0.01",split(new BigDecimal("0.01"),new BigDecimal("0.02"),"CASH").change().toPlainString());
        for (String method:new String[]{"DEBIT_CARD","CREDIT_CARD","PIX"})
            assertThrows(br.com.comanda.shared.ApiFailure.class,()->split(BigDecimal.ONE,BigDecimal.TEN,method));
        assertThrows(br.com.comanda.shared.ApiFailure.class,()->checked(BigDecimal.TEN.pow(29).setScale(2)));
    }
}

``````

## comanda-digital-backend/src/test/java/br/com/comanda/identity/ApiFixture.java

``````java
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

``````

## comanda-digital-backend/src/test/java/br/com/comanda/identity/StoreFixture.java

``````java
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

``````

## comanda-digital-backend/src/test/java/br/com/comanda/identity/OrderingFixture.java

``````java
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
    UUID shift;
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
        shift=UUID.randomUUID();
        sql.update("""
                insert into cash_register_shift(id,tenant_id,opened_by,opened_at,opening_float,operational_date)
                values(?,?,?,clock_timestamp(),100,current_date)
                """,shift,a,managerId);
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
    Map<String,Object> pay(int v) { return installment(v,"PIX","30.00"); }
    Map<String,Object> installment(int v,String method,String value) {
        return new HashMap<>(Map.of("version",v,"method",method,"receivedAmount",value,
                "shiftId",shift,"applyServiceFee",false,"expectedServiceFeePercentage","10.00"));
    }
    Object override(int v) {
        var payment=pay(v);
        payment.putAll(Map.of("overridePendingProduction",true,"overrideReason","Viagem"));
        return payment;
    }
    String advance(String item) { return "/kitchen/items/"+item+"/advance"; }
    Object stage(int version) { return Map.of("version",version,"productionStatus",version==0?"IN_PROGRESS":"READY"); }
    String code(JsonNode response) { return response.get("code").asString(); }
    UUID id(String order) { return UUID.fromString(order.substring(ROOT.length()+1)); }
    int count(String table) { return sql.queryForObject("select count(*) from "+table+" where tenant_id=?",Integer.class,a); }

}

``````

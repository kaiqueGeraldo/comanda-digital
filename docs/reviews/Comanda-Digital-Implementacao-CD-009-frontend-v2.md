# Revisão externa do CD-009 · frontend · v2 · 30/12/2026

Revise em pt-BR a implementação de relatórios operacionais como líder técnico. Confronte esta camada com a especificação v2, os ajustes CD9-01 a CD9-06 e os critérios 01 a 09 aplicáveis. Distinga falha reproduzível, risco de operação e lacuna de prova.

Revise o proxy, o pré-check de sessão, a validação da query bruta e as projeções recursivas. Confira limites do calendário, aritmética em centavos, estados de erro, respostas invertidas, isolamento de perfis, teclado, telas estreitas e a cópia isolada para impressão. Reavalie observações, serviço e fuso na tela e no papel, preservação de dados por URL após 503 e bloqueio de impressão até recuperação.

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
- comanda-digital-frontend/package.json — ecfec6f9eb05d15f4b6a8593ff6a92b2342b87c352de0f5dc213622cab13d884
- comanda-digital-frontend/src/app/gestao/relatorios/calendar.ts — af89ac61e2ae338912c68ed5fa0e5935d13470e96dd307450633f63c2bf826c6
- comanda-digital-frontend/src/app/gestao/relatorios/dashboard.tsx — 0560f11caee063dee65a876109ad3a500b6f9b69bd033a5b61f98e96976a5829
- comanda-digital-frontend/src/app/gestao/relatorios/detail.tsx — 42ce1154e3ead50b28bd4e59cffa3fed02ada8be213c53c1de7153bfdd75da16
- comanda-digital-frontend/src/app/gestao/relatorios/page.tsx — be814463ea5643be9d2520035ccac3e3fac668aee64535fe5b643b9358cb1003
- comanda-digital-frontend/src/app/gestao/relatorios/read.ts — 132a4d1bc682f0f6543e7cf115ee38e84bba1c00aa871b85b93819bbffab29d7
- comanda-digital-frontend/src/app/gestao/relatorios/reports.css — 2f9d5477de6a105be7836777e746e2468f882b3d524290db68579a54b1193ad8
- comanda-digital-frontend/src/report-contracts.ts — 82a6432ab155ab50b82a0d736e226175bc1626c025e8272a08968cefa4664495
- comanda-digital-frontend/src/app/api/[...path]/route.ts — 7712c6c205b98fdf798c4b08231ba106dfd3affe3f00aa5fe393dc9ff8869fbb
- comanda-digital-frontend/src/proxy.ts — e94d5d503867bd3633c52e94495681e5dee434bd3e1fd0ae83e7cbd6cc794485
- comanda-digital-frontend/src/access.ts — 9f240f37f0cbb4e34144288f130a9da4072b24c50c9121ee8712f639a057a442
- comanda-digital-frontend/src/session.ts — 9d53e4559516b1d742964d84945107b12af2c050e7e6563701eb218031e3963c
- comanda-digital-frontend/src/operation-contracts.ts — 88dd93c6f8d9f1b6ce128f035fc7676e2cb4350c0e2e63afe8c25e8de842f22a
- comanda-digital-frontend/src/store-contracts.ts — c33152c94650c138e0491be8a5d04d8450e150e87ba536ba3c4280eab6da9d01
- comanda-digital-frontend/src/contracts.ts — ba1d65886014263f1daf98b05e4bd45af86878f3471adeefdafddff1e7644d97
- comanda-digital-frontend/src/components/shell.tsx — 65db71e87a81ce2fcb9b50794923a9b572370788e52248436838334978789c1e
- comanda-digital-frontend/src/components/ui/index.tsx — 5b1b3bdbbffa31cae66a8cce57612ff901ee2a25c6ebff7fd98b889c42494653
- comanda-digital-frontend/src/components/ui/modal.tsx — fe68348e465b87cecade4575cbadd5b372e18e6542561103d5ae96a5639a8bbb
- comanda-digital-frontend/src/app/gestao/panel.tsx — 981959e640a642f67d57204f8573565d375f3fdb7993533bd711cab349cc3462
- comanda-digital-frontend/src/app/gestao/model.ts — da4921615e25155536e82eebac0ff2a74e1ef4d395e3addd6fb85f0d43019ba7
- comanda-digital-frontend/src/app/gestao/history.tsx — 457d4280fb6dd3822727d724f46b3703724ff3759d996c5b7887fdf7092e61ea
- comanda-digital-frontend/src/app/layout.tsx — 1df5afc616865f07e275385ad58a812cb33e4eb1dbf718351b053083ef41e98e
- comanda-digital-frontend/src/app/style.css — e02027a493943afa80d12eb4fc1baa07bcf6374dad3573364544e5574b969888
- comanda-digital-frontend/src/app/shell.css — ed68c7a89f589a796563672fef3f514e1173c8afa4412f0cb101267760e2dd5a
- comanda-digital-frontend/src/operations/model.ts — d070bcfea682b28698acc9d65728308922879e8ab3c8f59da70463e65c1ce6b2
- comanda-digital-frontend/src/operations/print.tsx — e37d185f29f728c8e5cf9e07886f78de4811907e6771cc0deda2f5315a7efa83
- comanda-digital-frontend/src/operations/print.css — d0747b73ce7c2f0e06ee8e19d1203093b4d699b6c92471baf28f0a63dda18544
- comanda-digital-frontend/src/operations/operations.css — 561744cc27a3bccb63062573970eaa654fd900412ab1c5099d5f90d247d9f35d
- comanda-digital-frontend/src/operations/checkout.tsx — 162e65abf7ae20de51c988735d19a3044b7debb17788408bb8e42e1ecec62fdf
- comanda-digital-frontend/src/operations/adjustments.tsx — 6657410a4bf276ed69e8093a86358adea21d1c93c915496097d447b29900ca90
- comanda-digital-frontend/src/operations/register.tsx — 223c31db88fdf8ff7d234cc9242a92a35b67f1a149e2fc4805f36706f96d4be3
- comanda-digital-frontend/src/operations/settlement.ts — b2c47119a529059bb7d42e82b49e45fec6be8cf0d7a1f6108010d9e7ff68a507
- comanda-digital-frontend/src/operations/pizza-sheet.tsx — d57608422c3fe71d509799d5a922b3a4dded1ac95101977267dcc33a0b1ec1a2
- comanda-digital-frontend/tests/reports.test.tsx — bc4723e70362f705b4b6845425fbc375fe8ff7a744fb5dbe739b0731aa1a2b9f
- comanda-digital-frontend/tests/bff.test.ts — a3e6820060af2d18b6c6828a3938bde929f62a057b2f06a4c91cf103766aca50
- comanda-digital-frontend/tests/e2e/session.spec.ts — 23d6a966cb4d50f07072f9da56a298a603841136bcb4eabcdeb1eac8e2a237f0
- comanda-digital-frontend/tests/e2e/ordering.ts — e5ecb0a42a5d74efc9727798f13bc32c859074a6903f9f4c03348956540a1161
- comanda-digital-frontend/playwright.config.ts — 108b82724d3b781aae856e76e44428cae560e6ee4c3312f5e62ee5c6bc77d233
- testar-e2e.ps1 — 9937804c90e3778d0968d97e0944c99dea9a8aca5614717d0c339e2d9e791586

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

## comanda-digital-frontend/package.json

``````json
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

``````

## comanda-digital-frontend/src/app/gestao/relatorios/calendar.ts

``````ts
import type {Context} from "../../../report-contracts";
import {cents} from "../../../operations/settlement";

export const periods={DAY:"Dia",WEEK:"Semana",MONTH:"Mês",YEAR:"Ano"};
export const display=(date:string)=>date.split("-").reverse().join("/");
export const time=(at:string,zone:string)=>new Date(at).toLocaleString("pt-BR",{timeZone:zone});
export function step(date:string,period:string,n:number){
  const d=new Date(date);
  if(period==="YEAR") d.setUTCFullYear(d.getUTCFullYear()+n);
  else if(period==="MONTH") d.setUTCMonth(d.getUTCMonth()+n);
  else d.setUTCDate(d.getUTCDate()+n*(period==="WEEK"?7:1));
  return d.getUTCFullYear()<1||d.getUTCFullYear()>9999?"":d.toISOString().slice(0,10);
}
export function windowLabel(c:Context){
  const last=step(c.endDateExclusive,"DAY",-1);
  const end=new Date(c.endDateExclusive+"T"+c.businessDayStart+":00Z");
  end.setUTCMinutes(end.getUTCMinutes()-1);
  const iso=end.toISOString();
  return (last===c.startDate?"Dia operacional "+display(last):display(c.startDate)+" a "+display(last))+
    " · "+c.businessDayStart+" de "+display(c.startDate)+" até "+iso.slice(11,16)+" de "+display(iso.slice(0,10));
}
export function percentage(value:string,total:string){
  const sum=cents(total);
  return sum?Number((cents(value)*1000n+sum/2n)/sum)/10:0;
}
export function compatible(a:Context,b:Context){
  return a.period===b.period&&a.date===b.date&&a.startDate===b.startDate&&a.endDateExclusive===b.endDateExclusive&&
    a.timezone===b.timezone&&a.businessDayStart===b.businessDayStart;
}

export function available(date:string,unit:string){
  const start=unit==="YEAR"?date.slice(0,4)+"-01-01":unit==="MONTH"?date.slice(0,7)+"-01":
    unit==="WEEK"?step(date,"DAY",-((new Date(date).getUTCDay()+6)%7)):date;
  return !!step(start,unit,1);
}

``````

## comanda-digital-frontend/src/app/gestao/relatorios/dashboard.tsx

``````tsx
"use client";

import {useState,type ReactNode} from "react";
import {RefreshCw} from "lucide-react";
import {Badge,Button,Card,EmptyState,Input,Select} from "../../../components/ui";
import {identify,labels,methods,money} from "../../../operations/model";
import {cents} from "../../../operations/settlement";
import type {Summary,Page} from "../../../report-contracts";
import {available,compatible,display,percentage,periods,step,time,windowLabel} from "./calendar";
import {DetailModal,type Target} from "./detail";
import {useRead} from "./read";

const sections={products:"Produtos mais vendidos",shifts:"Turnos",orders:"Comandas",cancellations:"Cancelamentos"};
type Section=keyof typeof sections;
const headings={
  products:["Produto","Categoria atual","Unidades válidas","Receita"],
  shifts:["Abertura e responsável","Movimentações","Parcelas e aplicado","Conferência"],
  orders:["Comanda","Fechamento","Consumo e serviço","Total"],
  cancellations:["Comanda e produto","Solicitação","Decisão","Valor cancelado"],
};
const coverage={hasClosedOrders:"vendas",hasCancelledOrders:"comandas canceladas",hasConfirmedPayments:"recebimentos",hasDecisions:"decisões"};

function Overview({summary}:{summary:Summary}){
  const {sales:s,receipts:r,movements:m,undated}=summary;
  const missing=Object.keys(coverage).filter(k=>undated[k as keyof typeof coverage]).map(k=>coverage[k as keyof typeof coverage]);
  return <>
    {missing.length>0&&<div className="coverage"><strong>Há histórico sem data operacional</strong>
      <p>Registros sem dia ficam fora dos períodos nos seguintes grupos — {missing.join(", ")}.</p></div>}
    <div className="report-grid">
      <Card><h2>Vendas fechadas</h2><p>Por data de fechamento</p>
        <strong className="amount">{money(s.total)}</strong>
        <p>{s.closedCount} comandas · {s.tableCount} mesa · {s.counterCount} balcão</p>
        <dl>{[["Subtotal",s.subtotal],["Serviço",s.serviceFeeAmount],["Ticket médio",s.averageTicket]].map(([name,value])=>
          <div key={name} className="row"><dt>{name}</dt><dd>{money(value)}</dd></div>)}</dl>
        <p>Uma venda pode incluir parcelas de outros dias. Compare os totais sem somá-los.</p>
      </Card>
      <Card><h2>Recebimentos confirmados</h2><p>Por confirmação · {r.paymentCount} parcelas</p>
        <strong className="amount">{money(r.appliedAmount)}</strong>
        {r.methods.map(m=>{
          const share=percentage(m.appliedAmount,r.appliedAmount);
          return <div key={m.method}><div className="row"><span>{methods[m.method]} ({m.paymentCount})</span>
            <strong>{money(m.appliedAmount)} · {share.toLocaleString("pt-BR")}%</strong></div>
            <div className="bar" aria-hidden><div style={{width:share+"%"}}/></div></div>;
        })}
      </Card>
    </div>
    <Card className="row"><h2>Movimentações</h2><strong>Suprimentos {money(m.depositAmount)}</strong>
      <strong>Sangrias {money(m.withdrawalAmount)}</strong></Card>
  </>;
}

function Results({data,section,open,blocked}:{blocked:boolean;data:Page;section:Section;open:(target:Target)=>void}){
  const zone=data.context.timezone;
  const detail=(id:string)=><button disabled={blocked} onClick={()=>open({id,shift:false})}>Ver comanda</button>;
  function cells(row:Page["items"][number]):[string,ReactNode[]] {
    if("productId" in row) return [row.productId,[<><strong>{row.productName}</strong><p>{row.itemType==="PIZZA"?"Pizza":"Simples"}</p></>,
      row.currentCategoryName,row.validQuantity,money(row.revenue)]];
    if("requestId" in row) return [row.requestId,[<>Nº {row.number}<p>{row.quantity} × {row.productName}</p></>,
      <>{row.requestedByName}<p>{time(row.requestedAt,zone)}</p></>,
      <><Badge state={row.status}>{labels[row.status]}</Badge>{row.deliveredException&&<strong> Exceção entregue</strong>}
        <p>{row.decidedByName} · {time(row.decidedAt,zone)}</p>Dia {display(row.decidedOperationalDate)}</>,
      <>{money(row.cancelledAmount)}{detail(row.orderId)}</>]];
    if("orderId" in row) return [row.orderId,[<><strong>{identify(row)}</strong><p><Badge state={row.status}>{row.status==="CLOSED"?"Paga":"Cancelada"}</Badge></p></>,
      <>Dia {display(row.closedOperationalDate)}<p>{time(row.closedAt,zone)}</p></>,
      <>Subtotal {money(row.subtotal)}<p>Serviço {money(row.serviceFeeAmount)}</p></>,<>{money(row.total)}{detail(row.orderId)}</>]];
    return [row.shiftId,[<><strong>Dia {display(row.operationalDate)}</strong><p>{row.openedByName} · {time(row.openedAt,zone)}</p>
      {row.closedAt?<p>Fechado por {row.closedByName} · {time(row.closedAt,zone)}</p>:<Badge state="OPEN">Aberto · parcial</Badge>}</>,
      <>Fundo {money(row.openingFloat)}<p>Suprimentos {money(row.movements.depositAmount)}</p>Sangrias {money(row.movements.withdrawalAmount)}</>,
      row.methods.map(m=><p key={m.method}>{methods[m.method]} ({m.paymentCount}) · {money(m.appliedAmount)}</p>),
      row.status==="OPEN"?"Em andamento":<>{row.reconciliation.map(l=>{
        const delta=cents(l.differenceAmount);
        return <p key={l.method}>{methods[l.method]} · {delta===0n?"Conferido":(delta>0n?"Sobra +":"Falta ")+money(l.differenceAmount)}</p>;
      })}<button disabled={blocked} onClick={()=>open({id:row.shiftId,shift:true})}>Ver conferência</button></>]];
  }
  const headers=headings[section];
  return <>
    <p>Lista consultada em {time(data.context.queriedAt,zone)}</p>
    {!data.items.length?<EmptyState>{sections[section]} · Nenhum resultado neste período e filtros.</EmptyState>:
      <table className="card" aria-label={sections[section]}>
        <thead><tr>{headers.map(h=><th key={h} scope="col">{h}</th>)}</tr></thead>
        <tbody>{data.items.map(row=>{
          const [id,values]=cells(row);
          return <tr key={id}>{values.map((value,i)=><td key={headers[i]} data-label={headers[i]}>{value}</td>)}</tr>;
        })}</tbody>
      </table>}
  </>;
}

export function Dashboard({store}:{store:string}){
  const [period,setPeriod]=useState("DAY"),[date,setDate]=useState("");
  const [section,select]=useState<Section>("products"),[page,setPage]=useState(0);
  const [status,setStatus]=useState(""),[service,setService]=useState("");
  const [generation,refresh]=useState(0),[retry,repeat]=useState(0);
  const [target,open]=useState<Target>();
  const [denied,revoke]=useState(false);
  const summary=useRead<Summary>("reports/summary?period="+period+(date?"&date="+date:""),generation);
  const data=summary?.data,c=data?.context;
  const filters=section==="orders"?(status?"&status="+status:"")+(service?"&serviceType="+service:""):"";
  const list=useRead<Page>(c?"reports/"+section+"?period="+period+"&date="+c.date+"&page="+page+filters:"",generation+retry,undefined,summary?.error);
  const blocked=!!(summary?.error||list?.error);
  const rows=list?.data;
  const mismatch=c&&rows&&(!compatible(c,rows.context)||rows.page!==page);
  const prev=c?step(c.startDate,period,-1):"",next=c?step(c.startDate,period,1):"";
  function update(anchor=date,unit=period){
    setDate(anchor);setPeriod(unit);setPage(0);refresh(generation+1);open(undefined);
  }
  function change(tab:Section){if(section!==tab||page!==0)repeat(retry+1);select(tab);setPage(0);}
  if(denied||summary?.denied||list?.denied) return <p role="alert">Acesso encerrado.</p>;
  return <section className="reports" aria-label="Relatórios">
    <header className="row"><div><h1>Relatórios</h1><p>{store}</p></div>
      <Button onClick={()=>update()}><RefreshCw/>Atualizar</Button></header>
    <Card>
      <div className="controls">
        {Object.entries(periods).map(([unit,name])=><button key={unit} aria-pressed={unit===period}
          disabled={!!c&&!available(c.date,unit)} onClick={()=>update(c?.date??date,unit)}>{name}</button>)}
        <label>Data<Input type="date" min="0001-01-01" max={period==="YEAR"?"9998-12-31":period==="MONTH"?"9999-11-30":period==="WEEK"?"9999-12-26":"9999-12-30"} value={date||c?.date||""}
          onChange={e=>{if(e.target.value&&e.target.validity.valid)update(e.target.value);}}/></label>
      </div>
      <div className="controls"><button disabled={!prev} onClick={()=>update(prev)}>Anterior</button>
        <button onClick={()=>update("")}>Hoje</button>
        <button disabled={!next||!step(next,period,1)} onClick={()=>update(next)}>Próxima</button></div>
      {c&&<><strong>{windowLabel(c)}</strong><p>Resumo consultado em {time(c.queriedAt,c.timezone)} · {c.timezone} · Início às {c.businessDayStart}</p>
        <p>Horários pelo corte atual. Datas operacionais preservadas.</p></>}
    </Card>
    <p role="status">{!summary?"Consultando resumo…":data&&!summary.error&&!list?"Consultando lista…":""}</p>
    {summary?.error&&<div role="alert">Não foi possível consultar o período. {data&&"Dados desatualizados. "}<button onClick={()=>update()}>Tentar novamente</button></div>}
    {data&&c&&<>
      <Overview summary={data}/>
      <nav aria-label="Seções do relatório" className="controls">{Object.entries(sections).map(([key,name])=>
        <button key={key} disabled={summary?.error} aria-pressed={section===key} onClick={()=>change(key as Section)}>{name}</button>)}</nav>
      {section==="products"&&<p>Por receita sem serviço, depois por unidades válidas. Nome do último lançamento válido e categoria atual.</p>}
      {section==="shifts"&&<p>Turno inteiro por abertura · inclui lançamentos de outros dias.</p>}
      {section==="orders"&&<div className="controls"><label>Situação<Select disabled={summary?.error} value={status} onChange={e=>{setStatus(e.target.value);setPage(0);repeat(retry+1);}}>
        <option value="">Todas</option><option value="CLOSED">Pagas</option><option value="CANCELLED">Canceladas</option></Select></label>
        <label>Atendimento<Select disabled={summary?.error} value={service} onChange={e=>{setService(e.target.value);setPage(0);repeat(retry+1);}}>
          <option value="">Todos</option><option value="TABLE">Mesa</option><option value="COUNTER">Balcão</option></Select></label></div>}
      {section==="cancellations"&&<Card>
        <h2>Cancelamentos por decisão</h2>
        <p>{data.cancellations.approvedCount} aprovações · {data.cancellations.deliveredExceptionCount} exceções entregues · {data.cancellations.rejectedCount} rejeições</p>
        <strong>{data.cancellations.distinctItemCount} itens distintos · {data.cancellations.cancelledQuantity} unidades · {money(data.cancellations.cancelledAmount)}</strong>
        <p>{data.cancellations.cancelledOrderCount} comandas canceladas por encerramento</p>
        <button disabled={summary?.error} onClick={()=>{setStatus("CANCELLED");setService("");change("orders");}}>Ver comandas canceladas</button>
      </Card>}
      {!summary?.error&&list?.error&&<div role="alert">Erro na lista. {rows&&"Dados desatualizados. "}<button onClick={()=>repeat(retry+1)}>Tentar novamente</button></div>}
      {mismatch?<p role="alert">O período ou a configuração mudou. Atualize o relatório.</p>:rows&&<>
        <Results blocked={blocked} data={rows} section={section} open={open}/>
        <nav aria-label="Paginação"><button aria-label="Página anterior" disabled={summary?.error||!page} onClick={()=>{setPage(page-1);repeat(retry+1);}}>Anterior</button>
          <span>Página {page+1} de {Math.max(1,Math.ceil(rows.totalElements/rows.size))} · {rows.totalElements} registros</span>
          <button aria-label="Próxima página" disabled={summary?.error||(page+1)*rows.size>=rows.totalElements||page>=21474836} onClick={()=>{setPage(page+1);repeat(retry+1);}}>Próxima</button></nav>
        {target&&!blocked&&<DetailModal target={target} denied={()=>revoke(true)} store={store} zone={c.timezone} dismiss={()=>open(undefined)}/>}
      </>}
    </>}
  </section>;
}

``````

## comanda-digital-frontend/src/app/gestao/relatorios/detail.tsx

``````tsx
import {serviceDescription} from "../../../operations/settlement";
import {useState} from "react";
import {Modal} from "../../../components/ui/modal";
import {type Detail,identify,methods,money} from "../../../operations/model";
import {Print} from "../../../operations/print";
import {History} from "../../../operations/adjustments";
import {Ingredients} from "../../../operations/pizza-sheet";
import {Reconciliation,type Report} from "../../../operations/register";
import {time} from "./calendar";
import {useRead} from "./read";

export type Target={id:string;shift:boolean};
export function DetailModal({target,store,zone,dismiss,denied}:{denied:()=>void;target:Target;store:string;zone:string;dismiss:()=>void}){
  const [version,refresh]=useState(0);
  const result=useRead<Detail|Report>((target.shift?"cash-register/shifts/":"orders/")+target.id,version,denied);
  const data=result?.data;
  const valid=!result?.error&&data&&(target.shift?"shift" in data&&data.shift.shiftId===target.id&&data.shift.status==="CLOSED"&&
    data.reconciliation.length===4&&Object.keys(methods).every(key=>data.reconciliation.some(l=>l.method===key)):
    "orderId" in data&&data.orderId===target.id);
  return <Modal title={target.shift?"Conferência de turno":"Detalhe da comanda"} dismiss={dismiss} closeButton>
    <div className="stack report-detail">
      <button onClick={()=>refresh(version+1)}>Atualizar</button>
      {!result?<p role="status">Consultando…</p>:!valid?<p role="alert">Não foi possível conferir os dados. Atualize o detalhe.</p>:
        "shift" in data?<Reconciliation zone={zone} report={data} store={store} disabled fresh confirm={()=>{}}/>:
        <OrderDetail denied={denied} order={data} zone={zone} store={store}/>}
    </div>
  </Modal>;
}

function OrderDetail({order,zone,store,denied}:{denied:()=>void;order:Detail;zone:string;store:string}){
  const history=Map.groupBy(order.cancellations,r=>r.itemId);
  const content=(print:boolean)=><section className="financial">
    <h3>{identify(order)} · {order.status==="CLOSED"?"Paga":order.status==="CANCELLED"?"Cancelada":order.status==="OPEN"?"Aberta":"Fechando"}</h3>
    {order.transfers.map(t=><p key={t.transferId}>Mesa {t.fromLabel} → {t.toLabel} · {t.transferredByName} · {time(t.transferredAt,zone)}</p>)}
    {order.items.map(i=><article key={i.itemId}>
      <strong>{i.quantity} × {i.productName} · {money(i.unitPrice)} cada</strong>
      {i.notes&&<p>{i.notes}</p>}
      {i.pizza&&<Ingredients pizza={i.pizza} financial/>}
      <p>Original {money(i.totalPrice)} · Cancelada {i.cancelledQuantity} · Válida {i.validQuantity} · {money(i.validTotalPrice)}</p>
      {history.get(i.itemId)?.map(r=><History key={r.requestId} entry={r} print={print} zone={zone}/>)}
    </article>)}
    <p>Subtotal {money(order.subtotal)}</p>
    <p>{serviceDescription(order)} · {money(order.serviceFeeAmount??"0.00")}</p>
    <strong>Total {money(order.total)}</strong>
    {order.payments.map(p=><p key={p.paymentId}>{time(p.confirmedAt,zone)} · {methods[p.method]} · Recebido {money(p.receivedAmount)} · Aplicado {money(p.appliedAmount)} · Troco {money(p.changeAmount)}</p>)}
    <p>Pago {money(order.paidAmount)} · Saldo {money(order.remainingBalance)}</p>
  </section>;
  return <>{content(false)}<Print title="Pré-conta" denied={denied} verify={order} store={store} fresh>{content(true)}</Print></>;
}

``````

## comanda-digital-frontend/src/app/gestao/relatorios/page.tsx

``````tsx
import {HistoryGuard} from "../history";
import {access} from "../../../access";
import {Retry} from "../../../retry";
import {Shell} from "../../../components/shell";
import {Dashboard} from "./dashboard";
import "./reports.css";

export default async function Page(){
  const user=await access("gestao");
  return user?<Shell user={{name:user.name,role:user.role,tenantName:user.tenantName}} path="/gestao/relatorios"><HistoryGuard/><Dashboard store={user.tenantName??""}/></Shell>:<Retry/>;
}

``````

## comanda-digital-frontend/src/app/gestao/relatorios/read.ts

``````ts
import {useEffect,useEffectEvent,useState} from "react";

type Result<T>={url:string;generation:number;data?:T;error?:boolean;denied?:boolean};
export function useRead<T>(url:string,generation:number,denied?:()=>void,paused=false){
  const onDenied=useEffectEvent(()=>denied?.());
  const [result,set]=useState<Result<T>>();
  useEffect(()=>{
    if(!url||paused) return;
    const controller=new AbortController();
    const signal=AbortSignal.any([controller.signal,AbortSignal.timeout(15000)]);
    const key={url,generation};
    fetch("/api/"+url,{cache:"no-store",signal}).then(async response=>{
      if(controller.signal.aborted) return;
      if(response.status===401||response.status===403){
        set({...key,denied:true});
        onDenied();
        window.location.replace("/inicio");
        return;
      }
      if(response.status!==200) throw new Error();
      const data=await response.json();
      if(!controller.signal.aborted) set({...key,data});
    }).catch(()=>{if(!controller.signal.aborted)set(prev=>({...key,error:true,data:prev?.url===url?prev.data:undefined}));});
    return ()=>controller.abort();
  },[url,generation,paused]);
  return result?.url===url&&(paused||result.generation===generation)?result:undefined;
}

``````

## comanda-digital-frontend/src/app/gestao/relatorios/reports.css

``````css
.reports {display:grid;gap:18px;grid-template-columns:minmax(0,1fr)}
.reports .card:not(table),.report-detail section {display:grid;gap:12px;align-content:start;min-width:0}
.reports .card.row {display:flex;align-items:center}
.reports p,.reports dt {color:var(--secondary);font-size:14px}
.reports [role=status]:empty {display:none}
.reports .row,.reports nav,.report-detail .row {flex-wrap:wrap}
.reports .controls {display:flex;align-items:center;gap:8px;flex-wrap:wrap}
.reports .controls label {max-width:100%;min-width:0}
.reports .controls button {background:var(--surface);border:1px solid var(--border);color:var(--secondary)}
.reports .controls button[aria-pressed=true],.reports .controls button:hover {background:var(--tint);border-color:var(--primary);color:var(--hover)}
.reports .coverage {background:var(--warning-bg);color:var(--warning);padding:16px;border-radius:12px}
.reports .coverage p {color:inherit}
.reports .amount {font-size:clamp(22px,2.4vw,32px);letter-spacing:-.03em}
.report-grid {display:grid;grid-template-columns:repeat(auto-fit,minmax(min(100%,330px),1fr));gap:16px}
.report-grid dl .row {padding:10px 0;border-bottom:1px solid var(--border)}
.report-grid dd {font-size:16px}
.report-grid .bar {height:6px;border-radius:6px;background:var(--border);margin-top:6px}
.report-grid .bar div {height:100%;border-radius:inherit;background:var(--info)}
.reports td {vertical-align:top}
.reports td button {display:flex;margin-top:6px}
.reports th:last-child {text-align:left}
.report-detail article {border-block:1px solid var(--border);padding:12px 0}
.report-detail select {width:auto;max-width:100%}
@media(max-width:800px){.reports tr {display:block}.reports td {display:block}.reports .controls {gap:6px}.reports .controls button {padding-inline:9px}}

``````

## comanda-digital-frontend/src/report-contracts.ts

``````ts
import {canonical} from "./operation-contracts";

type Reader<T>=(value:unknown)=>T;
function requireValid(ok:unknown):asserts ok { if(!ok) throw new Error("Invalid report"); }
function object<S extends Record<string,Reader<unknown>>>(shape:S) {
  return (value:unknown)=>{
    requireValid(value && typeof value==="object" && !Array.isArray(value));
    return Object.fromEntries(Object.entries(shape).map(([k,parse])=>[k,parse((value as Record<string,unknown>)[k])])) as {[K in keyof S]:ReturnType<S[K]>};
  };
}
function array<T>(read:Reader<T>) {
  return (v:unknown)=>{requireValid(Array.isArray(v));return v.map(read);};
}
const nullable=<T,>(read:Reader<T>)=>(v:unknown)=>v===null?null:read(v);
const string=(v:unknown)=>{requireValid(typeof v==="string"&&v.trim());return v;};
const matches=(pattern:RegExp)=>(v:unknown)=>{const s=string(v);requireValid(pattern.test(s));return s;};
const integer=(v:unknown)=>{requireValid(typeof v==="number"&&Number.isSafeInteger(v)&&v>=0);return v;};
const flag=(v:unknown)=>{requireValid(typeof v==="boolean");return v;};
const amount=matches(/^(0|[1-9]\d*)\.\d{2}$/);
const signed=matches(/^(?!-0\.00$)-?(0|[1-9]\d*)\.\d{2}$/);
const id=matches(canonical), number=matches(/^\d{9}$/);
const day=(v:unknown)=>{
  const s=matches(/^(?!0000)\d{4}-\d\d-\d\d$/)(v);
  requireValid(new Date(s).toISOString().slice(0,10)===s);
  return s;
};
const instant=(v:unknown)=>{
  const s=matches(/^\d{4}-\d\d-\d\dT(?:[01]\d|2[0-3]):[0-5]\d:[0-5]\d(?:\.\d{1,9})?Z$/)(v);
  day(s.slice(0,10));return s;
};
const timezone=(v:unknown)=>{const s=string(v);requireValid(s.includes("/"));new Intl.DateTimeFormat("pt-BR",{timeZone:s});return s;};
const period=matches(/^(DAY|WEEK|MONTH|YEAR)$/);
const status=matches(/^(CLOSED|CANCELLED)$/),serviceType=matches(/^(TABLE|COUNTER)$/);
const readContext=object({period,date:day,today:day,startDate:day,endDateExclusive:day,queriedAt:instant,timezone,
  businessDayStart:matches(/^(?:[01]\d|2[0-3]):[0-5]\d$/)});
const context=(v:unknown)=>{
  const c=readContext(v);
  requireValid(c.startDate<=c.date&&c.date<c.endDateExclusive);
  return c;
};
const names=["CASH","PIX","CREDIT_CARD","DEBIT_CARD"];
function ordered<T extends {method:string}>(read:Reader<T>) {
  return (v:unknown)=>{
    const items=array(read)(v);
    requireValid(items.length===4&&items.every((m,i)=>m.method===names[i]));
    return items;
  };
}
const methods=ordered(object({method:string,paymentCount:integer,appliedAmount:amount}));
const movements=object({depositAmount:amount,withdrawalAmount:amount});
const summary=object({context,
  sales:object({closedCount:integer,tableCount:integer,counterCount:integer,subtotal:amount,serviceFeeAmount:amount,total:amount,averageTicket:amount}),
  receipts:object({paymentCount:integer,appliedAmount:amount,methods}),movements,
  cancellations:object({approvedCount:integer,distinctItemCount:integer,cancelledQuantity:integer,cancelledAmount:amount,
    deliveredExceptionCount:integer,rejectedCount:integer,cancelledOrderCount:integer}),
  undated:object({hasClosedOrders:flag,hasCancelledOrders:flag,hasConfirmedPayments:flag,hasDecisions:flag})});
const product=object({productId:id,productName:string,itemType:matches(/^(SIMPLE|PIZZA)$/),currentCategoryName:string,validQuantity:integer,revenue:amount});
const order=(v:unknown)=>{
  const row=object({orderId:id,number,serviceType,tableLabel:nullable(string),customerLabel:nullable(string),
    closedOperationalDate:day,closedAt:instant,status,subtotal:amount,serviceFeeAmount:amount,total:amount})(v);
  requireValid((row.serviceType==="TABLE")===(row.tableLabel!==null)&&(row.customerLabel===null)===(row.tableLabel!==null));
  return row;
};
const decision=object({requestId:id,orderId:id,number,productName:string,quantity:integer,status:matches(/^(APPROVED|REJECTED)$/),
  deliveredException:flag,cancelledAmount:amount,requestedAt:instant,requestedByName:string,decidedOperationalDate:day,decidedAt:instant,decidedByName:string});
const line=object({method:string,expectedAmount:signed,countedAmount:amount,differenceAmount:signed});
const shift=(v:unknown)=>{
  const row=object({shiftId:id,operationalDate:day,status:matches(/^(OPEN|CLOSED)$/),openedAt:instant,openedByName:string,
    closedAt:nullable(instant),closedByName:nullable(string),openingFloat:amount,methods,movements,reconciliation:array(line)})(v);
  const closed=row.status==="CLOSED";
  requireValid(closed===(row.closedAt!==null)&&closed===(row.closedByName!==null));
  if(closed) ordered(line)(row.reconciliation).slice(1).forEach(l=>amount(l.expectedAmount));
  else requireValid(!row.reconciliation.length);
  return row;
};
function list<T>(read:Reader<T>) {
  return (v:unknown)=>{
    const page=object({context,items:array(read),page:integer,size:integer,totalElements:integer})(v);
    requireValid(page.size>=1&&page.size<=100&&page.page<=21474836&&page.items.length<=page.size);
    return page;
  };
}
export const reports={summary,products:list(product),orders:list(order),cancellations:list(decision),shifts:list(shift)};
export type View=keyof typeof reports;
export type Summary=ReturnType<typeof summary>;
export type Page=ReturnType<(typeof reports)[Exclude<View,"summary">]>;
export type Context=Summary["context"];

export function reportQuery(view:View,search:string) {
  const rules=new Map<string,Reader<unknown>>([["period",period],["date",day]]);
  if(view!=="summary") {
    rules.set("size",v=>requireValid(/^\d+$/.test(string(v))&&Number(v)>=1&&Number(v)<=100));
    rules.set("page",v=>requireValid(/^\d+$/.test(string(v))&&Number(v)<=21474836));
  }
  if(view==="orders"){rules.set("status",status);rules.set("serviceType",serviceType);}
  const params=new URLSearchParams();
  try {
    if(search) for(const pair of search.slice(1).split("&")) {
      const parts=pair.split("=").map(decodeURIComponent);
      requireValid(parts.length===2);
      const [key,value]=parts;
      const rule=rules.get(key);
      requireValid(rule);
      rule(value); rules.delete(key); params.set(key,value);
    }
    const date=params.get("date"),p=params.get("period");
    if(date&&date.startsWith("9999-")){
      requireValid(p!=="YEAR"&&!(p==="MONTH"&&date.startsWith("9999-12"))&&
        (p==="WEEK"?date<"9999-12-27":date!=="9999-12-31"));
    }
    return params.size?"?"+params:"";
  } catch {return null;}
}

``````

## comanda-digital-frontend/src/app/api/[...path]/route.ts

``````ts
import {reports,reportQuery,type View} from "../../../report-contracts";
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
  ["SHIFT_ALREADY_OPEN","Já existe um turno aberto."],["SHIFT_CLOSED","Turno encerrado."],
  ["SERVICE_FEE_CHANGED","Percentual alterado. Revise o serviço."],["SERVICE_FEE_FROZEN","Serviço já definido."],
  ["SERVICE_FEE_DECISION_REQUIRED","Escolha o serviço."],["AMOUNT_EXCEEDED","O valor supera o saldo."],
  ["RECONCILIATION_CHANGED","Lançamentos alterados. Revise a conferência."],
  ["PAYMENT_CONTEXT_REQUIRED","Atualize a estação antes de receber."],["ORDER_LIMIT_EXCEEDED","Limite da comanda excedido."],
  ["CANCELLATION_PENDING","Aguarde a decisão do cancelamento."],["ORDER_HAS_PAYMENTS","Já há pagamento confirmado nesta comanda."],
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
    .filter(key => /^(bucket|decisionReason|decision|expectedFromLabel|expectedToLabel|deliveredException|orderVersion|itemVersion|fromTableId|toTableId|openingFloat|amount|expectedTotals|countedAmounts|shiftId|applyServiceFee|expectedServiceFeePercentage|type|pizza|sizeId|flavorIds|addonIds|expectedPricingRule|crustId|maxFlavors|kind|prices|unavailable|optionId|flavorId|items|notes|quantity|productId|expectedUnitPrice|tableId|customerLabel|serviceType|reason|method|receivedAmount|overrideReason|overridePendingProduction|productionStatus|ids|id|page|size|version|active|role|temporaryPassword|label|capacity|categoryId|destination|price|serviceFeePercentage|pizzaPricingRule|allowWaiterCloseOrder|businessDayStart|email|password|currentPassword|newPassword|name|displayName|slug|timezone|owner\.(name|email|temporaryPassword))$/.test(key))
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
  const view=path.slice(9) as View;
  const report=path.startsWith("/reports/")&&Object.hasOwn(reports,view);
  const methods = report ? ["GET"] : ticket ? ["POST"] : op?.methods ?? store?.methods ?? allowed(path);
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
  if(report) {
    try {
      const me=await backend("GET","/auth/me",token);
      if(me.status===401) return invalid();
      if(me.status!==200) throw new Error();
      const user=identity(await me.json());
      if(user.mustChangePassword===true) return problem(403,"PASSWORD_CHANGE_REQUIRED","Altere sua senha.");
      if(user.mustChangePassword!==false||typeof user.role!=="string") throw new Error();
      if(!["OWNER","MANAGER"].includes(user.role)) return problem(403,"FORBIDDEN","Acesso negado.");
      const query=reportQuery(view,req.nextUrl.search);
      if(query===null||req.body) return bad();
      const result=await backend("GET",path+query,token);
      if(result.status===401) return invalid();
      if(!result.ok) {
        if(result.status===500) return problem(500,"INTERNAL_ERROR","Erro interno. Tente novamente.");
        const {code}=await result.json();
        const allowed=result.status===400?["VALIDATION_ERROR"]:result.status===403?["PASSWORD_CHANGE_REQUIRED","FORBIDDEN"]:
          result.status===404?["NOT_FOUND"]:[];
        if(!allowed.includes(code)) throw new Error();
        return problem(result.status,code,messages.get(code)!);
      }
      if(result.status!==200) throw new Error();
      return NextResponse.json(reports[view](await result.json()),{headers});
    } catch {return problem(503,"UNAVAILABLE","Serviço indisponível. Tente novamente.");}
  }
  const params = req.nextUrl.searchParams;
  const query = op ? operationQuery(op.name,params) : store?.collection && method === "GET" ? storeQuery(store.resource,params)
    : path === "/admin/tenants" && method === "GET" ? pagination(params) : "";
  if (query === null || ((store || path.startsWith("/admin/")) && !query && params.size)) return bad();
  const key = op && method==="POST" ? req.headers.get("Idempotency-Key") ?? "" : undefined;
  if (key!==undefined && (!canonical.test(key) || (op && ["request","decision","transfers"].includes(op.name) && !/^[a-f0-9-]{14}4...-[89ab]/i.test(key)))) return bad();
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
      const tableConflict = (op?.name==="open" || op?.name==="transfers") ? "Esta mesa já possui uma comanda aberta."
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
    if (op) return NextResponse.json(operationResult(op.name,data,response.status,op.name==='payments' && !('shiftId' in JSON.parse(body!))),{headers,status:response.status});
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

``````

## comanda-digital-frontend/src/proxy.ts

``````ts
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
    const next=NextResponse.next();
    if(req.nextUrl.pathname==="/gestao/relatorios") next.headers.set("Cache-Control","private, no-store");
    return next;
  } catch {
    return retry();
  }
}

``````

## comanda-digital-frontend/src/access.ts

``````ts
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

``````

## comanda-digital-frontend/src/session.ts

``````ts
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

``````

## comanda-digital-frontend/src/operation-contracts.ts

``````ts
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
  cancellations:{bucket:matches(/^(PENDING|HISTORY)$/)}, kitchen:{destination}, "ready-items":{},
};
const collections=new Map([["/cancellations","cancellations"],["/orders/pizzas","pizzas"],["/orders","orders"],["/orders/products","products"],["/orders/categories","categories"],
  ["/orders/tables","tables"],["/orders/ready-items","ready-items"],["/kitchen/items","kitchen"]]);
const order=new RegExp("^/orders/"+uuid+"(?:/(closing|reopen|cancel|batches|payments|transfers))?$");
export function operation(path:string,verb:string) {
  if(path==="/cash-register/shifts") return {name:"openShift",methods:["POST"]};
  if(path==="/cash-register/shifts/current") return {name:"current",methods:["GET"]};
  if(new RegExp("^/orders/items/"+uuid+"/cancellations$").test(path)) return {name:"request",methods:["POST"]};
  if(new RegExp("^/cancellations/"+uuid+"/decision$").test(path)) return {name:"decision",methods:["POST"]};
  const shift=new RegExp("^/cash-register/shifts/"+uuid+"(?:/(movements|close))?$").exec(path);
  if(shift) return shift[1]?{name:shift[1],methods:["POST"]}:{name:"report",methods:["GET"]};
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

const positive:Rule=v=>money(v)&&v!=="0.00";
const rate=matches(/^(?:(?:0|[1-9]\d?)\.\d{2}|100\.00)$/);
const bool:Rule=v=>typeof v==="boolean";
const date=matches(/^\d{4}-\d{2}-\d{2}$/);
const instant=matches(/^\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d(?:\.\d{1,9})?Z$/);
const large=matches(/^(0|[1-9]\d{0,18})\.\d{2}$/);
const counted=matches(/^(0|[1-9]\d{0,27})\.\d{2}$/);
const gross=matches(/^(0|[1-9]\d{0,28})\.\d{2}$/);
const signed=matches(/^(?!-0\.00$)-?(0|[1-9]\d{0,28})\.\d{2}$/);
const expectedAmounts:Rule=v=>exact(v,{CASH:signed,PIX:gross,CREDIT_CARD:gross,DEBIT_CARD:gross});
const countedAmounts:Rule=v=>exact(v,{CASH:counted,PIX:counted,CREDIT_CARD:counted,DEBIT_CARD:counted});
const totals:Rule=v=>exact(v,{paymentCount:integer,movementCount:integer,depositAmount:gross,withdrawalAmount:gross,
  cashAppliedAmount:gross,expectedAmounts});
const movement={type:matches(/^(DEPOSIT|WITHDRAWAL)$/),amount:positive,reason:text(250)};
const shift=(closed:boolean):Rule=>v=>exact(v,{shiftId:id,status:s=>s===(closed?"CLOSED":"OPEN"),openedBy:id,
  openedAt:instant,openingFloat:money,operationalDate:date,closedBy:closed?id:x=>x===null,closedAt:closed?instant:x=>x===null,version});
const report=(closed:boolean):Rule=>v=>exact(v,{shift:shift(closed),totals,reconciliation:rows=>Array.isArray(rows)&&
  rows.length===(closed?4:0)&&rows.every((row,i)=>exact(row,{method:m=>m===["CASH","PIX","CREDIT_CARD","DEBIT_CARD"][i],
    expectedAmount:i===0?signed:gross,countedAmount:counted,differenceAmount:signed}))});
const payment={paymentId:id,paymentStatus:matches(/^CONFIRMED$/),method,receivedAmount:positive,appliedAmount:positive,
  changeAmount:money,confirmedAt:instant,receivedBy:id,shiftId:id,operationalDate:date};
const balance={serviceFeeApplied:bool,serviceFeePercentage:rate,serviceFeeAmount:money,total:large,paidAmount:large,remainingBalance:large};
const financial={...balance,serviceFeeApplied:nullable(bool),serviceFeePercentage:nullable(rate),activeShiftId:nullable(id),canReceive:bool,
  payments:(v:unknown)=>Array.isArray(v)&&v.every(p=>exact(p,p.shiftId===null?
    {...payment,shiftId:x=>x===null,operationalDate:x=>x===null}:payment))};

export function operationBody(name:string,input:unknown) {
  const data=input as Record<string,unknown>;
  switch(name) {
    case "transfers":return exact(data,{version,fromTableId:id,toTableId:id,expectedFromLabel:text(50),expectedToLabel:text(50),
      ...("reason" in data?{reason:text(250)}:{})})&&String(data.fromTableId).toLowerCase()!==String(data.toTableId).toLowerCase();
    case "request":return exact(data,{orderId:id,orderVersion:version,itemVersion:version,quantity,reason:text(250),deliveredException:bool});
    case "decision":return exact(data,{orderId:id,itemId:id,orderVersion:version,itemVersion:version,version,
      decision:matches(/^(APPROVE|REJECT)$/),...(data.decision==="REJECT"?{decisionReason:text(250)}:{})});
    case "openShift":return exact(data,{openingFloat:money});
    case "movements":return exact(data,movement);
    case "close":return exact(data,{version,expectedTotals:totals,countedAmounts});
    case "open":return data.serviceType==="TABLE"?exact(data,{serviceType,tableId:id}):exact(data,{serviceType,customerLabel:text(80)});
    case "batches":return exact(data,{version,items:v=>Array.isArray(v)&&v.length>=1&&v.length<=50&&v.every(line)});
    case "cancel":return exact(data,{version,reason:text(250)});
    case "payments":{
      const rules:Rules={version,method,receivedAmount:money};
      if("shiftId" in data) {
        Object.assign(rules,{shiftId:id,receivedAmount:positive});
        if("applyServiceFee" in data || "expectedServiceFeePercentage" in data)
          Object.assign(rules,{applyServiceFee:bool,expectedServiceFeePercentage:rate});
      }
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
const quantity:Rule=v=>integer(v)&&Number(v)>0&&Number(v)<=999;
const count:Rule=v=>integer(v)&&Number(v)<=999;
const quantities={quantity,validQuantity:count,cancelledQuantity:count};
const transfer={transferId:id,orderId:id,orderVersion:version,fromTableId:id,toTableId:id,fromLabel:text(50),toLabel:text(50),
  transferredBy:id,transferredByName:text(150),transferredAt:instant,reason:nullable(text(250))};
const nil:Rule=v=>v===null;
const request:Rule=v=>{
  const r=v as Record<string,unknown>;
  const pending=r.status==="REQUESTED", rejected=r.status==="REJECTED";
  return exact(v,{requestId:id,itemId:id,quantity,reason:text(250),status:matches(/^(REQUESTED|APPROVED|REJECTED)$/),
    requestedBy:id,requestedByName:text(150),requestedAt:instant,deliveredException:bool,
    decidedBy:pending?nil:id,decidedByName:pending?nil:text(150),decidedAt:pending?nil:instant,
    decisionReason:rejected?text(250):nil,version:x=>x===(pending?0:1)})&&
    (!r.deliveredException||(r.status==="APPROVED"&&r.decidedBy===r.requestedBy&&r.decidedAt===r.requestedAt));
};
const resultRules={orderId:id,orderVersion:version,itemVersion:version,validQuantity:count,cancelledQuantity:count,request};
const summary={...identity,hasPendingCancellation:bool,status,version,openedAt:string,subtotal:money};
const detail={...summary,...financial,tableId:nullable(id),transfers:array(transfer),cancellations:(v:unknown)=>Array.isArray(v)&&v.every(request)};
const item={batchId:id,itemId:id,productName:string,...quantities,pendingCancellation:nullable(v=>exact(v,{quantity})),notes:nullable(string),sentAt:string,destination,productionStatus,version};
const card={...identity,...item,startedAt:nullable(string),readyAt:nullable(string)};
const changed={itemId:id,version,productionStatus,changedAt:string};
const outputs:Record<string,Rules>={
  cancellations:{...identity,...quantities,productName:string,notes:nullable(string),productionStatus,orderVersion:version,itemVersion:version,request},
  orders:summary,tables:{tableId:id,label:string,capacity:integer,state,orderId:nullable(id),number:nullable(orderState.number)},
  products:{id,categoryId:id,name:string,destination,price},categories:{id,name:string},kitchen:card,"ready-items":card,
  open:orderState,closing:orderState,cancel:orderState,reopen:orderState,advance:changed,deliver:changed,
  batches:{...orderState,batchId:id,sentAt:string,subtotal:money,itemIds:v=>Array.isArray(v)&&v.every(id)},
  payments:{...orderState,paymentId:id,paymentStatus:matches(/^CONFIRMED$/),method,receivedAmount:money,
    appliedAmount:money,changeAmount:money,confirmedAt:string},
};
export function operationResult(name:string,data:unknown,http:number,legacy=false) {
  if(http!==(["transfers","request","open","batches","payments","openShift","movements"].includes(name)?201:200)) throw new Error();
  const commands:Record<string,Rule>={
    transfers:v=>exact(v,transfer),request:v=>exact(v,resultRules),decision:v=>exact(v,resultRules),
    openShift:shift(false),current:v=>exact(v,{shift:nullable(shift(false)),lastClosedShiftId:nullable(id)}),
    report:v=>report((v as {shift:{status:string}}).shift.status==="CLOSED")(v),close:report(true),
    movements:v=>exact(v,{...movement,movementId:id,shiftId:id,createdBy:id,occurredAt:instant,operationalDate:date}),
    payments:v=>exact(v,legacy?outputs.payments:{...orderState,...payment,...balance,subtotal:money}),
  };
  if(commands[name]) {
    if(!commands[name](data)) throw new Error();
    return data;
  }
  if(name==="detail"&&!exact(data,{...detail,items:Array.isArray})) throw new Error();
  if(name==="pizzas"){
    if(!exact(data,configuration)) throw new Error();
    return data;
  }
  if(name!=="detail"&&!filters[name]) return project(data,outputs[name]);
  const envelope={...(name==="detail"?detail:{page:integer,size:integer,totalElements:integer}),items:Array.isArray};
  if(["cancellations","kitchen","ready-items","orders"].includes(name)&&!exact(data,envelope)) throw new Error();
  const result=project(data,envelope);
  if(!Array.isArray(result.items)) throw new Error();
  const rules=name==="detail"?{...item,validTotalPrice:money,unitPrice:price,totalPrice:money}:outputs[name];
  const rows=result.items.map(row=>{
    const shape:Rules={...rules};
    if(name==="products"){
      shape.type=matches(/^(SIMPLE|PIZZA)$/);
      if(row.type==="PIZZA") delete shape.price;
    }
    if(["detail","ready-items","kitchen","cancellations"].includes(name)){
      if(row.validQuantity+row.cancelledQuantity!==row.quantity || row.pendingCancellation?.quantity>row.validQuantity ||
        (["ready-items","kitchen"].includes(name)&&!row.validQuantity) ||
        (name==="cancellations"&&row.request.status==="REQUESTED"&&row.request.quantity>row.validQuantity)) throw new Error();
      shape.itemType=matches(/^(SIMPLE|PIZZA)$/);
      if(row.itemType==="PIZZA"){
        shape.pizza=composition(name==="detail");
        if(name==="detail") shape.unitPrice=unit;
      }
    }
    if(["detail","ready-items","kitchen","cancellations","orders","products"].includes(name)&&!exact(row,shape)) throw new Error();
    return project(row,shape);
  });
  if(name==="detail"){
    const cents=(value:unknown)=>BigInt(String(value).replace(".",""));
    let subtotal=0n;
    for(const row of rows){
      const total=cents(row.unitPrice)*BigInt(Number(row.validQuantity));
      if(total!==cents(row.validTotalPrice)||cents(row.unitPrice)*BigInt(Number(row.quantity))!==cents(row.totalPrice)) throw new Error();
      subtotal+=total;
    }
    const pending=rows.some(row=>!!row.pendingCancellation);
    if(subtotal!==cents(result.subtotal)||pending!==result.hasPendingCancellation||(pending&&result.canReceive)||
      (result.serviceType==="TABLE")!==(result.tableId!==null)) throw new Error();
  }
  return {...result,items:rows};
}

``````

## comanda-digital-frontend/src/store-contracts.ts

``````ts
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

``````

## comanda-digital-frontend/src/contracts.ts

``````ts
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

``````

## comanda-digital-frontend/src/components/shell.tsx

``````tsx
"use client";

import { useState, type ReactNode } from "react";
import {
  ChartColumn,
  CircleX,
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
  ["/gestao/relatorios", "Relatórios", ChartColumn, "Confira vendas, recebimentos e turnos por período."],
  ["/gestao/cancelamentos", "Cancelamentos", CircleX, "Revise solicitações e consulte decisões."],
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
          {["OWNER","MANAGER"].includes(user.role) && group("Gestão", management)}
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

``````

## comanda-digital-frontend/src/components/ui/index.tsx

``````tsx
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

``````

## comanda-digital-frontend/src/components/ui/modal.tsx

``````tsx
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

``````

## comanda-digital-frontend/src/app/gestao/panel.tsx

``````tsx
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

``````

## comanda-digital-frontend/src/app/gestao/model.ts

``````ts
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

``````

## comanda-digital-frontend/src/app/gestao/history.tsx

``````tsx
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

``````

## comanda-digital-frontend/src/app/layout.tsx

``````tsx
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

``````

## comanda-digital-frontend/src/app/style.css

``````css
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

``````

## comanda-digital-frontend/src/app/shell.css

``````css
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

``````

## comanda-digital-frontend/src/operations/model.ts

``````ts
import { localized } from "../app/gestao/model";

export type Area="salao"|"cozinha"|"caixa"|"cancelamentos";
export type Page<T>={items:T[];page:number;size:number;totalElements:number};
export type Ticket={orderId:string;number:string;tableLabel:string|null;customerLabel:string|null;serviceType:string};
export type Cancellation={requestId:string;itemId:string;quantity:number;reason:string;status:string;deliveredException:boolean;
  requestedByName:string;requestedAt:string;decidedByName:string|null;decidedAt:string|null;decisionReason:string|null;version:number};
type Transfer={transferId:string;fromLabel:string;toLabel:string;transferredByName:string;transferredAt:string;reason:string|null};
type Quantities={validQuantity:number;cancelledQuantity:number;quantity:number};
export type PanelRow=Ticket & Quantities & {request:Cancellation;itemVersion:number;orderVersion:number;productName:string;
  productionStatus:string;notes:string|null;pizza?:import("./pizza").Composition};
type Item=Quantities & {pendingCancellation:{quantity:number}|null;itemType:string;pizza?:import("./pizza").Composition;itemId:string;productName:string;quantity:number;notes:string|null;sentAt:string;
  destination:string;productionStatus:string;version:number};
export type Card=Ticket & Item;
export type Summary=Ticket & {hasPendingCancellation:boolean;subtotal:string;status:string;version:number};
export type Detail=Summary & {tableId:string|null;transfers:Transfer[];cancellations:Cancellation[];serviceFeeApplied:boolean|null;serviceFeePercentage:string|null;serviceFeeAmount:string;total:string;paidAmount:string;remainingBalance:string;canReceive:boolean;activeShiftId:string|null;payments:Payment[];items:(Item & {unitPrice:string;validTotalPrice:string;totalPrice:string})[]};
export type Table={tableId:string;label:string;capacity:number;state:string;orderId:string|null;number:string|null};
export type Product={id:string;categoryId:string;name:string;type:"SIMPLE"|"PIZZA";price?:string;destination:string};
export type Line={pizza?:import("./pizza").Choice;composition?:import("./pizza").Composition;productId:string;name:string;expectedUnitPrice:string;quantity:number;notes?:string};
export type Intent={key:string;path:string;body:string};
export type Receipt=Payment & {number:string};
export type Payment={paymentId:string;shiftId:string|null;changeAmount:string;appliedAmount:string;receivedAmount:string;method:string;confirmedAt:string};
export const methods:Record<string,string>={CASH:"Dinheiro",PIX:"Pix",CREDIT_CARD:"Cartão de crédito",DEBIT_CARD:"Cartão de débito"};
export const labels:Record<string,string>={REQUESTED:"Solicitado",APPROVED:"Aprovado",REJECTED:"Rejeitado",OPEN:"Aberta",CLOSING:"Fechando",CLOSED:"Paga",CANCELLED:"Encerrada",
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

``````

## comanda-digital-frontend/src/operations/print.tsx

``````tsx
import "./print.css";
import { createRoot } from "react-dom/client";
import { flushSync } from "react-dom";
import type { Detail } from "./model";
import { useRef,useState,type ReactNode } from "react";
import { Button,Select } from "../components/ui";

export function Print({title,store,fresh,children,verify,denied}:{denied?:()=>void;verify?:Detail;title:string;store:string;fresh:boolean;children:ReactNode}) {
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
        if(denied&&(res.status===401||res.status===403)){
          denied();
          window.location.replace("/inicio");
          return;
        }
        const terminal=["CLOSED","CANCELLED"].includes(verify.status);
        const snapshot=(value:Detail)=>JSON.stringify(terminal?{...value,activeShiftId:undefined,canReceive:undefined}:value);
        if(!res.ok||snapshot(await res.json())!==snapshot(verify)) throw new Error();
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

``````

## comanda-digital-frontend/src/operations/print.css

``````css
.paper {display:none}
@media print {
  @page a4-doc {size:A4 portrait;margin:12mm}
  @page thermal-80mm {size:auto;margin:4mm}
  html,body,body:has(dialog[open]) {display:block!important;overflow:visible!important;height:auto!important;margin:0!important;background:white!important}
  body>*:not(.paper),dialog,dialog::backdrop {display:none!important}
  .paper {display:block;font:11pt/1.4 sans-serif;font-variant-numeric:tabular-nums;overflow-wrap:anywhere}
  .paper,.paper * {color:black!important;background:white!important;box-shadow:none!important;overflow:visible!important;height:auto!important}
  .paper.a4-doc {page:a4-doc}
  .paper.thermal-80mm {page:thermal-80mm;width:min(100%,72mm);margin:auto;font-size:10pt}
  .paper h1,.paper h2,.paper h3,.paper .financial>strong:last-of-type {font-size:1.15em;margin:6px 0}
  .paper article {padding:6px 0;border-bottom:1px dashed black;break-inside:avoid}
  .paper .entry,.paper p,.paper strong {break-inside:avoid}
  .paper .financial {text-align:right}
}

``````

## comanda-digital-frontend/src/operations/operations.css

``````css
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

.salao .split:has(.receipt) .listing {display:none}
.checkout .financial {padding:14px;background:var(--canvas);border-radius:12px}
.checkout .financial>strong {display:block}
.checkout .financial p {color:var(--secondary)}
.register {margin-bottom:16px;overflow-wrap:anywhere}
.register .row,.checkout .row {flex-wrap:wrap}
.checkout {margin-block:16px}
.financial {font-variant-numeric:tabular-nums;overflow-wrap:anywhere}
.financial p {margin-block:6px}
.financial>strong:last-of-type {display:block;font-size:20px}
.sheet:has(.pay-action) {display:flex;flex-direction:column}
.sheet .pay-action {position:sticky;bottom:0}

.pause {display:block;padding:12px;background:var(--warning-bg);color:var(--warning);font-weight:800;border-radius:10px}
.cozinha .production .pause {background:#fde68a;color:#18181b}
.review-link {display:inline-flex;align-items:center;min-height:44px;padding:0 12px;text-decoration:underline}
.requests {display:grid;gap:16px;grid-template-columns:minmax(0,1fr)}
.request {padding:16px;overflow-wrap:anywhere}
.request h2 {font-size:20px}
.cancelamentos .top h1 {display:block}
.request .row,.cancelamentos .top {flex-wrap:wrap}
.request-history {border-left:3px solid var(--border);padding:8px 12px;margin-block:8px;overflow-wrap:anywhere}
@media(min-width:801px){.requests {grid-template-columns:repeat(auto-fit,minmax(340px,1fr))}}
.cancelamentos.selected .listing {display:none}
.cancelamentos.selected .detail .back {display:flex}

``````

## comanda-digital-frontend/src/operations/checkout.tsx

``````tsx
import { useState } from "react";
import { Button,Input } from "../components/ui";
import { Modal } from "../components/ui/modal";
import { identify,methods,money,type Detail } from "./model";
import { cents,decimal,divide,fee,inputAmount,serviceDescription } from "./settlement";
import { History } from "./adjustments";
import { Print } from "./print";
import { Ingredients } from "./pizza-sheet";
import type { Act } from "./workstation";

export function Checkout({order,store,manager,checkout,act,fresh,disabled}:{
  order:Detail;store:string;manager:boolean;checkout:boolean;act:Act;fresh:boolean;disabled:boolean;
}) {
  const [sheet,show]=useState(false);
  const [choice,choose]=useState("");
  const [method,setMethod]=useState("");
  const [value,setValue]=useState("");
  const [override,allow]=useState(false);
  const [reason,setReason]=useState("");
  const [people,setPeople]=useState("");
  const [divideOpen,toggle]=useState(false);
  const history=Map.groupBy(order.cancellations??[],r=>r.itemId);
  const active=["OPEN","CLOSING"].includes(order.status);
  const first=active && order.serviceFeeApplied==null;
  const rate=order.serviceFeePercentage??"0.00";
  const applied=first?choice==="yes":order.serviceFeeApplied;
  const service=first?(applied?fee(cents(order.subtotal),rate):0n):cents(order.serviceFeeAmount??"0.00");
  const total=cents(order.subtotal)+service;
  const balance=total-cents(order.paidAmount??"0.00");
  const received=inputAmount(value);
  const amount=cents(received??"0.00");
  const excess=amount>balance;
  const invalid=excess && method!=="CASH";
  const change=excess?amount-balance:0n;
  const end=amount>=balance;
  const pending=order.serviceType==="TABLE" && order.items.some(i=>i.validQuantity!==0&&["PENDING","IN_PROGRESS"].includes(i.productionStatus));
  const exception=end && pending && manager && override;
  const groups=divide(balance,people);
  const action=end?"Quitar comanda":"Registrar parcial";
  const description=serviceDescription(order,choice);
  const summary=<section className="financial">
    <p>Subtotal {money(order.subtotal)}</p>
    <p>{description} · {money(decimal(service))}</p>
    <strong>Total {money(decimal(total))}</strong>
    {order.payments?.map(p=><p key={p.paymentId}>{new Date(p.confirmedAt).toLocaleString("pt-BR")} · {methods[p.method]} ·
      Recebido {money(p.receivedAmount)} · Aplicado {money(p.appliedAmount)} · Troco {money(p.changeAmount)}</p>)}
    <p>Pago {money(order.paidAmount??"0.00")}</p>
    <strong>Saldo restante {money(decimal(balance))}</strong>
    {divideOpen && groups.length>0 && <div>Divisão de {money(decimal(balance))} por {people}
      {groups.map(g=><p key={String(g.from)}>Pessoa {String(g.from)}{g.to>g.from?" a "+g.to:""} · {money(decimal(g.value))} cada</p>)}
    </div>}
  </section>;
  const choiceFields=first&&<fieldset className="methods"><legend>Serviço · {rate.replace(".",",")}%</legend>
    {["yes","no"].map(v=><label key={v}><input type="radio" name="fee" required checked={choice===v}
      onChange={()=>choose(v)}/>{v==="yes"?"Com serviço":"Sem serviço"}</label>)}</fieldset>;
  const form=<form className="stack" onSubmit={e=>{
    e.preventDefault();
    if(!received||invalid||!amount||!fresh||disabled||!order.canReceive||!method||(first&&!choice)||
      (end&&pending&&(!exception||!reason.trim()))) return;
    show(false);
    act("payments",{version:order.version,shiftId:order.activeShiftId,method,receivedAmount:received,
      ...(first?{applyServiceFee:applied,expectedServiceFeePercentage:rate}:{}),
      ...(exception?{overridePendingProduction:true,overrideReason:reason.trim()}: {})},
      [action,"Turno aberto",description,methods[method],"Recebido "+money(received),
        "Aplicado "+money(decimal(amount-change)),"Troco "+money(decimal(change)),
        "Saldo após "+money(decimal(balance-amount+change)),exception?reason.trim():""].filter(Boolean).join(" · "));
  }}>
    <fieldset><legend>Forma de pagamento</legend><div className="methods">
      {Object.entries(methods).map(([key,label])=><label key={key}><input type="radio" name="method" required
        checked={method===key} onChange={()=>setMethod(key)}/>{label}</label>)}
    </div></fieldset>
    <label>Valor recebido<Input required inputMode="decimal" aria-invalid={!!value&&(!received||!amount||invalid)} value={value} aria-describedby="portion"
      onChange={e=>setValue(e.target.value)}/></label>
    <p id="portion">{invalid?"Só dinheiro permite troco.":!received||!amount?"Informe um valor positivo em reais.":
      "Aplicado "+money(decimal(amount-change))+" · Troco "+money(decimal(change))+" · Saldo após "+money(decimal(balance-amount+change))}</p>
    {pending && <p>Aguarde o preparo para quitar.</p>}
    {pending&&end&&manager&&<>
      <label className="check"><input type="checkbox" checked={override} onChange={e=>allow(e.target.checked)}/>Fechar com preparo pendente</label>
      {override&&<label>Motivo da exceção<Input required pattern=".*\S.*" maxLength={250} value={reason} onChange={e=>setReason(e.target.value)}/></label>}
    </>}
    <Button className="pay-action" type="submit" disabled={disabled||!fresh||invalid||!amount||(first&&!choice)||(end&&pending&&!exception)}>{action}</Button>
  </form>;
  return <div className="stack checkout">
    {!sheet&&order.subtotal!=="0.00"&&choiceFields}
    {(!sheet||!order.canReceive)&&summary}
    <button onClick={()=>toggle(!divideOpen)}>Dividir saldo</button>
    {divideOpen&&<label>Pessoas<Input inputMode="numeric" value={people} onChange={e=>setPeople(e.target.value)}/>
      {!groups.length&&"Informe um número inteiro positivo."}</label>}
    <Print verify={order} title="Pré-conta" store={store} fresh={fresh}>
      <h3>{identify(order)}</h3>
      {order.hasPendingCancellation&&<p>Cancelamento solicitado · unidades pendentes ainda cobradas</p>}
      {order.items.map(i=><article key={i.itemId}><b>{i.quantity} × {i.productName}</b>
        {i.pizza&&<Ingredients pizza={i.pizza} financial/>}
        {i.notes&&<p>{i.notes}</p>}<p>{money(i.unitPrice)} cada · Original {i.quantity} · {money(i.totalPrice)}</p>
        <p>Cancelada {i.cancelledQuantity} · Válida {i.validQuantity} · Pendente {i.pendingCancellation?.quantity??0} · Cobrado {money(i.validTotalPrice??i.totalPrice)}</p>
        {history.get(i.itemId)?.map(r=><History key={r.requestId} entry={r} print/>)}</article>)}
      {summary}
    </Print>
    {order.canReceive&&!order.hasPendingCancellation&&(checkout?form:<>
      <Button onClick={()=>show(true)}>Receber</Button>
      {sheet&&<Modal title={"Receber · "+identify(order)} dismiss={()=>show(false)} variant="sheet" closeButton>
        <div className="scroll stack">{choiceFields}{summary}{form}</div>
      </Modal>}
    </>)}
  </div>;
}

``````

## comanda-digital-frontend/src/operations/adjustments.tsx

``````tsx
import { useState } from "react";
import { Button,Card,EmptyState,Input,Select } from "../components/ui";
import { Modal } from "../components/ui/modal";
import { Ingredients } from "./pizza-sheet";
import { identify,labels,type Cancellation,type Detail,type Page,type PanelRow,type Table } from "./model";
import type { Act } from "./workstation";
import type { useView } from "./live";

export type Destinations={
  page?:number;
  setPage:(page?:number)=>void;
  free:ReturnType<typeof useView<Page<Table>>>;
};

export function Transfer({order,targets,act,disabled}:{order:Detail;targets:Destinations;act:Act;disabled:boolean}) {
  const {page,setPage,free}=targets;
  const [reason,setReason]=useState("");
  return <>
    <Button disabled={disabled} onClick={()=>{setReason("");setPage(0);}}>Transferir mesa</Button>
    {page!==undefined&&<Modal title={"Transferir mesa · "+identify(order)} dismiss={()=>setPage()} closeButton>
      <div className="scroll stack">
        <label>Motivo opcional<Input maxLength={250} value={reason} onChange={e=>setReason(e.target.value)}/></label>
        {free.notice}
        {free.data&&<>
          {!free.data.items.length&&<EmptyState>Nenhuma mesa livre</EmptyState>}
          {free.data.items.map(t=><button key={t.tableId} className="card" disabled={disabled||!free.fresh}
            onClick={()=>act("transfers",{version:order.version,fromTableId:order.tableId,toTableId:t.tableId,
              expectedFromLabel:order.tableLabel,expectedToLabel:t.label,...(reason.trim()?{reason:reason.trim()}:{})},
              "Transferir comanda "+order.number+" da mesa "+order.tableLabel+" para a mesa "+t.label+"?")}>
            Mesa {t.label} · {t.capacity} lugares
          </button>)}
          <div className="row">
            <button disabled={!page} onClick={()=>setPage(page-1)}>Anterior</button>
            <button disabled={(page+1)*free.data.size>=free.data.totalElements} onClick={()=>setPage(page+1)}>Próxima</button>
          </div>
        </>}
      </div>
    </Modal>}
  </>;
}

export function History({entry:r,print=false,zone}:{entry:Cancellation;print?:boolean;zone?:string}) {
  const date=(value:string)=>new Date(value).toLocaleString("pt-BR",{timeZone:zone});
  if(print) return r.decidedAt?<p>{labels[r.status]} · {r.quantity} un. · {date(r.decidedAt)}</p>:null;
  return <div className="request-history">
    <b>{labels[r.status]} · {r.quantity} un. {r.deliveredException&&" · Exceção após entrega"}</b>
    <p>{r.requestedByName} · {date(r.requestedAt)} · {r.reason}</p>
    {r.decidedAt&&<p>Decisão de {r.decidedByName} · {date(r.decidedAt)} {r.decisionReason&&" · "+r.decisionReason}</p>}
  </div>;
}

export function CancelItem({order,item,act,disabled}:{order:Detail;item:Detail["items"][number];act:Act;disabled:boolean}) {
  const [open,show]=useState(false);
  const exception=item.productionStatus==="DELIVERED";
  const title=exception?"Cancelar entregue por exceção":"Cancelar item";
  return <>
    <button disabled={disabled} onClick={()=>show(true)}>{title}</button>
    {open&&<Modal title={title+" · "+identify(order)} dismiss={()=>show(false)} closeButton>
      <form className="stack" onSubmit={e=>{
        e.preventDefault();
        const data=new FormData(e.currentTarget);
        const quantity=Number(data.get("quantity"));
        const reason=String(data.get("reason")).trim();
        if(!reason||disabled) return;
        show(false);
        act("/orders/items/"+item.itemId+"/cancellations",{orderId:order.orderId,orderVersion:order.version,
          itemVersion:item.version,quantity,reason,deliveredException:exception},
          (exception?"Cancelar imediatamente por exceção":"Solicitar cancelamento de")+" "+quantity+" × "+item.productName+" · "+reason);
      }}>
        <strong>{item.productName}</strong>
        {item.pizza&&<Ingredients pizza={item.pizza}/>}
        {item.notes&&<p>{item.notes}</p>}
        <p>{exception?"A confirmação reduz a cobrança imediatamente.":"A linha inteira ficará pausada até a decisão."}</p>
        <label>Quantidade<Select name="quantity">{Array.from({length:item.validQuantity},(_,i)=>
          <option key={i} value={i+1}>{i+1}</option>)}</Select></label>
        <label>Motivo do cancelamento<Input name="reason" required pattern=".*\S.*" maxLength={250}/></label>
        <Button type="submit" disabled={disabled}>Continuar</Button>
      </form>
    </Modal>}
  </>;
}

function Decision({row,disabled,decide}:{row:PanelRow;disabled:boolean;decide:Act}) {
  const [reject,show]=useState(false);
  const r=row.request;
  function review(reason?:string) {
    show(false);
    decide("/cancellations/"+r.requestId+"/decision",{orderId:row.orderId,itemId:r.itemId,orderVersion:row.orderVersion,
      itemVersion:row.itemVersion,version:r.version,decision:reason?"REJECT":"APPROVE",...(reason?{decisionReason:reason}:{})},
      (reason?"Rejeitar":"Aprovar")+" cancelamento de "+r.quantity+" × "+row.productName+" · "+identify(row)+
      (reason?" · Manter cobrança · "+reason:" · Restarão "+(row.validQuantity-r.quantity)+" unidades válidas"));
  }
  return <>
    <Button disabled={disabled} onClick={()=>review()}>Aprovar</Button>
    <button disabled={disabled} onClick={()=>show(true)}>Rejeitar</button>
    {reject&&<Modal title={"Rejeitar · "+identify(row)} dismiss={()=>show(false)} closeButton>
      <form className="stack" onSubmit={e=>{
        e.preventDefault();
        const reason=String(new FormData(e.currentTarget).get("reason")).trim();
        if(reason&&!disabled) review(reason);
      }}>
        <label>Motivo da rejeição<Input name="reason" required pattern=".*\S.*" maxLength={250}/></label>
        <Button type="submit" disabled={disabled}>Continuar</Button>
      </form>
    </Modal>}
  </>;
}

export function Requests({rows,disabled,open,decide}:{rows:PanelRow[];disabled:boolean;open:(id:string)=>void;decide:Act}) {
  if(!rows.length) return <EmptyState>Nenhuma solicitação</EmptyState>;
  return <div className="requests">{rows.map(row=><Card key={row.request.requestId} className="request stack">
    <strong>{identify(row)}</strong>
    <h2>{row.productName} · {labels[row.productionStatus]}</h2>
    {row.pizza&&<Ingredients pizza={row.pizza}/>}
    {row.notes&&<p>{row.notes}</p>}
    <p>Original {row.quantity} · Válida {row.validQuantity} · Cancelada {row.cancelledQuantity}</p>
    <History entry={row.request}/>
    <div className="row">
      {row.request.status==="REQUESTED"&&<Decision {...{row,disabled,decide}}/>}
      <button onClick={()=>open(row.orderId)}>Abrir comanda</button>
    </div>
  </Card>)}</div>;
}

``````

## comanda-digital-frontend/src/operations/register.tsx

``````tsx
import { useState } from "react";
import { Button,Card,Input } from "../components/ui";
import { Modal } from "../components/ui/modal";
import { methods,money } from "./model";
import { cents,decimal,inputAmount } from "./settlement";
import { Print } from "./print";

export const shifts="/cash-register/shifts";
type Shift={shiftId:string;status:string;version:number;openingFloat:string;openedAt:string;closedAt:string;operationalDate:string};
export type Current={shift:Shift|null;lastClosedShiftId:string|null};
export type Report={shift:Shift;totals:{expectedAmounts:Record<string,string>;paymentCount:number;movementCount:number;
  cashAppliedAmount:string;depositAmount:string;withdrawalAmount:string};
  reconciliation:{method:string;countedAmount:string;differenceAmount:string}[]};
type Confirm=(path:string,body:object,title:string)=>void;

function difference(value:string) {
  const n=cents(value);
  return n===0n?"Sem diferença":(n>0n?"Sobra +":"Falta ")+money(value);
}

export function Register({current,select,confirm,disabled}:{current:Current;select:(id:string)=>void;confirm:Confirm;disabled:boolean}) {
  const [type,setType]=useState("");
  const [value,setValue]=useState("");
  const [reason,setReason]=useState("");
  function resetMovement(next:string) {
    setValue("");
    setReason("");
    setType(next);
  }
  const shift=current.shift;
  const amount=inputAmount(value);
  const title=type==="DEPOSIT"?"Suprimento":type==="WITHDRAWAL"?"Sangria":"Abrir turno";
  return <Card className="stack register">
    {shift?<><strong>Turno aberto · {shift.operationalDate}</strong>
      <p>{new Date(shift.openedAt).toLocaleString("pt-BR")} · Fundo {money(shift.openingFloat)}</p>
      <div className="row"><button onClick={()=>resetMovement("DEPOSIT")}>Suprimento</button>
        <button onClick={()=>resetMovement("WITHDRAWAL")}>Sangria</button></div>
      <Button onClick={()=>select(shift.shiftId)}>Conferir e fechar</Button></>:
      <><strong>Caixa fechado</strong><Button onClick={()=>resetMovement("OPEN")}>Abrir turno</Button></>}
    {current.lastClosedShiftId&&<button onClick={()=>select(current.lastClosedShiftId!)}>Última conferência</button>}
    {type&&<Modal title={title} dismiss={()=>resetMovement("")} closeButton>
      <form className="stack" onSubmit={e=>{
        e.preventDefault();
        if(!amount||disabled) return;
        setType("");
        if(shift) confirm(shifts+"/"+shift.shiftId+"/movements",{type,amount,reason:reason.trim()},title+" · "+money(amount)+" · "+reason.trim());
        else confirm(shifts,{openingFloat:amount},"Abrir turno com fundo de "+money(amount));
      }}>
        <label>{shift?"Valor":"Fundo de troco"}<Input required inputMode="decimal" value={value} onChange={e=>setValue(e.target.value)}/></label>
        {!!value&&(!amount||!!shift&&amount==="0.00")&&<p role="alert">Confira o valor em reais. Movimentos exigem valor positivo.</p>}
        {shift&&<label>Motivo<Input required maxLength={250} pattern=".*\S.*" value={reason} onChange={e=>setReason(e.target.value)}/></label>}
        <Button type="submit" disabled={disabled||!amount||!!shift&&amount==="0.00"}>Revisar</Button>
      </form>
    </Modal>}
  </Card>;
}

export function Reconciliation({report,store,confirm,disabled,fresh,zone}:{
  zone?:string;
  report:Report;store:string;confirm:Confirm;disabled:boolean;fresh:boolean;
}) {
  const [inputs,setInputs]=useState<Record<string,string>>({});
  const {shift,totals}=report;
  const [previous,setPrevious]=useState(totals);
  const changed=JSON.stringify(previous)!==JSON.stringify(totals);
  const closed=shift.status==="CLOSED";
  const counts=Object.fromEntries(Object.keys(methods).map(k=>[k,inputAmount(inputs[k]??"",28)]));
  const rows=Object.entries(methods).map(([key,label])=>{
    const expected=totals.expectedAmounts[key];
    const saved=report.reconciliation.find(l=>l.method===key);
    const counted=saved?.countedAmount??counts[key];
    const delta=saved?.differenceAmount??(counted?decimal(cents(counted)-cents(expected)):undefined);
    return {label,key,expected,counted,delta};
  });
  const content=<section className="financial">
    <h3>Dia operacional · {shift.operationalDate}</h3>
    <p>Abertura {new Date(shift.openedAt).toLocaleString("pt-BR",{timeZone:zone})}</p>
    {closed&&<p>Fechamento {new Date(shift.closedAt).toLocaleString("pt-BR",{timeZone:zone})}</p>}
    <p>Fundo {money(shift.openingFloat)} · Dinheiro aplicado {money(totals.cashAppliedAmount)}</p>
    <p>Suprimentos {money(totals.depositAmount)} · Sangrias {money(totals.withdrawalAmount)}</p>
    <p>{totals.paymentCount} pagamentos · {totals.movementCount} movimentos</p>
    {rows.map(({label,key,expected,counted,delta})=><article key={key} className="entry">
      <strong>{label} · Esperado {money(expected)}</strong>
      {expected.startsWith("-")&&<p>⚠ Dinheiro esperado negativo</p>}
      {closed?<p>Contado {money(counted!)}</p>:<label>Contado em {label}
        <Input required inputMode="decimal" aria-invalid={!!inputs[key]&&!counted} value={inputs[key]??""} onChange={e=>setInputs({...inputs,[key]:e.target.value})}/></label>}
      {!closed&&!!inputs[key]&&!counted&&<p role="alert">Informe um valor não negativo com até duas casas decimais.</p>}
      {delta&&<p>{difference(delta)}</p>}
    </article>)}
  </section>;
  return <div className="stack">
    {changed&&!closed&&<div role="alert">Lançamentos alterados. Antes, {previous.paymentCount} pagamentos e {previous.movementCount} movimentos.
      {rows.map(r=>previous.expectedAmounts[r.key]!==r.expected&&<p key={r.key}>{r.label} de {money(previous.expectedAmounts[r.key])} para {money(r.expected)}</p>)}
      <button disabled={!fresh} onClick={()=>setPrevious(totals)}>Revisei os lançamentos</button></div>}
    {content}
    {closed?<Print title="Conferência de turno" store={store} fresh={fresh}>{content}</Print>:
      <Button disabled={disabled||!fresh||changed||Object.values(counts).some(v=>!v)} onClick={()=>confirm(shifts+"/"+shift.shiftId+"/close",
        {version:shift.version,expectedTotals:totals,countedAmounts:counts},"Encerrar turno definitivamente? "+
          rows.map(r=>r.label+" · Esperado "+money(r.expected)+" · Contado "+money(r.counted!)+" · "+difference(r.delta!)).join(" / "))}>Fechar turno</Button>}
  </div>;
}

``````

## comanda-digital-frontend/src/operations/settlement.ts

``````ts
import type {Detail} from "./model";

export function serviceDescription(order:Detail,choice=""){
  if(order.status==="CANCELLED") return "Comanda encerrada sem consumo";
  if(order.serviceFeePercentage===null) return "Pagamento anterior ao controle de turnos";
  const simulation=["OPEN","CLOSING"].includes(order.status)&&order.serviceFeeApplied==null;
  const applied=simulation?choice==="yes":order.serviceFeeApplied;
  const label=simulation&&!choice?"Serviço a definir":applied?"Com serviço":"Serviço dispensado";
  return label+" · "+order.serviceFeePercentage.replace(".",",")+"%"+(simulation?" (simulação)":"");
}

export const cents=(s:string)=>BigInt(s.replace(".",""));
export function decimal(n:bigint) {
  const s=(n<0n?-n:n).toString().padStart(3,"0");
  return (n<0n?"-":"")+s.slice(0,-2)+"."+s.slice(-2);
}
export function inputAmount(s:string,digits=18) {
  if(!/^(?:\d+|[1-9]\d{0,2}(?:\.\d{3})+)(?:,\d{1,2})?$/.test(s)) return;
  const [whole,fraction=""]=s.replaceAll(".","").split(",");
  const normalized=whole.replace(/^0+(?=\d)/,"");
  if(normalized.length<=digits) return normalized+"."+fraction.padEnd(2,"0");
}
export const fee=(subtotal:bigint,rate:string)=>(subtotal*cents(rate)+5000n)/10000n;
export function divide(balance:bigint,people:string) {
  if(!/^[1-9]\d*$/.test(people)) return [];
  const n=BigInt(people), q=balance/n,r=balance%n;
  return [...(r?[{from:1n,to:r,value:q+1n}]:[]),{from:r+1n,to:n,value:q}];
}

``````

## comanda-digital-frontend/src/operations/pizza-sheet.tsx

``````tsx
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

``````

## comanda-digital-frontend/tests/reports.test.tsx

``````tsx
// @vitest-environment jsdom
import {DetailModal} from "../src/app/gestao/relatorios/detail";
import {act,cleanup,fireEvent,render,screen,waitFor} from "@testing-library/react";
import {afterEach,it,expect,vi} from "vitest";
import {Dashboard} from "../src/app/gestao/relatorios/dashboard";
import {percentage,step,windowLabel} from "../src/app/gestao/relatorios/calendar";
import {reportQuery,reports} from "../src/report-contracts";
import {Print} from "../src/operations/print";
import type {Detail} from "../src/operations/model";

const context={period:"DAY",date:"2026-12-31",today:"2026-12-31",startDate:"2026-12-31",endDateExclusive:"2027-01-01",
  timezone:"America/Manaus",businessDayStart:"05:00",queriedAt:"2027-01-01T06:00:00Z"};
const summary={context,sales:{closedCount:0,tableCount:0,counterCount:0,subtotal:"0.00",serviceFeeAmount:"0.00",total:"0.00",averageTicket:"0.00"},
  receipts:{paymentCount:0,appliedAmount:"0.00",methods:["CASH","PIX","CREDIT_CARD","DEBIT_CARD"].map(method=>({method,paymentCount:0,appliedAmount:"0.00"}))},
  movements:{depositAmount:"0.00",withdrawalAmount:"0.00"},undated:{hasDecisions:true,hasClosedOrders:false,hasCancelledOrders:false,hasConfirmedPayments:false},
  cancellations:{approvedCount:0,rejectedCount:0,distinctItemCount:0,deliveredExceptionCount:0,cancelledOrderCount:0,cancelledAmount:"0.00",cancelledQuantity:0}};
const page={context,items:[],totalElements:0,page:0,size:20};
afterEach(()=>{cleanup();vi.unstubAllGlobals();});

it("valida mês, ano e corte sem usar o fuso do navegador",()=>{
  expect(step("2026-12-28","WEEK",1)).toBe("2027-01-04");
  expect(step("2024-03-01","DAY",-1)).toBe("2024-02-29");
  expect(windowLabel(context)).toContain("04:59 de 01/01/2027");
  expect(windowLabel({...context,businessDayStart:"00:00"})).toContain("23:59 de 31/12/2026");
  expect(percentage("9007199254740993.01","18014398509481986.02")).toBe(50);
  expect(percentage("0.00","0.00")).toBe(0);
  for(const raw of ["date=2026-02-30","date=2025-02-29","date=9999-12-31","period=DAY&","size=1&&page=0","page","%70age=1&page=1",
    "period=%","size=0","page=21474837","status=OPEN","tenantId=x","period=week","date=0000-01-01"])
    expect(reportQuery("orders","?"+raw)).toBeNull();
  expect(reportQuery("orders","?size=100&page=21474836")).toBe("?size=100&page=21474836");
  expect(reportQuery("summary","?page=0")).toBeNull();
  expect(reportQuery("products","?serviceType=TABLE")).toBeNull();
});

it("projeta apenas o contrato e aceita somas sem teto de 18 dígitos",()=>{
  const total="123456789012345678901234567890.01";
  const data=reports.summary({...summary,secret:true,sales:{...summary.sales,total,secret:true}});
  expect(data.sales.total).toBe(total);
  expect(JSON.stringify(data)).not.toContain("secret");
  for(const value of ["1e3","-0.00","0.0","01.00",2]) expect(()=>reports.summary({...summary,sales:{...summary.sales,total:value}})).toThrow();
  expect(()=>reports.summary({...summary,receipts:{...summary.receipts,methods:[]}})).toThrow();
});

it("descarta resposta invertida, resolve Hoje e mantém cobertura na retomada",async()=>{
  let release!:(r:Response)=>void;
  const fetch=vi.fn().mockImplementationOnce(()=>new Promise<Response>(r=>{release=r;}))
    .mockResolvedValueOnce(Response.json(summary)).mockResolvedValueOnce(new Response(null,{status:503}))
    .mockResolvedValueOnce(Response.json(page)).mockResolvedValueOnce(Response.json({...page,context:{...context,timezone:"UTC"}}));
  vi.stubGlobal("fetch",fetch);
  render(<Dashboard store="Loja"/>);
  fireEvent.click(screen.getByText("Hoje"));
  await screen.findByText("Tentar novamente");
  expect(fetch.mock.calls[1][0]).toBe("/api/reports/summary?period=DAY");
  expect(fetch.mock.calls[2][0]).toContain("date=2026-12-31");
  await act(async()=>release(Response.json({...summary,context:{...context,date:"2001-01-01"}})));
  expect((screen.getByLabelText("Data") as HTMLInputElement).value).toBe(context.date);
  fireEvent.click(screen.getByText("Tentar novamente"));
  await screen.findByText(/Nenhum resultado/);
  expect(screen.getByText("Há histórico sem data operacional")).toBeTruthy();
  fireEvent.click(screen.getByText("Turnos"));
  await screen.findByText(/configuração mudou/);
  expect(screen.queryByText(/Nenhum resultado/)).toBeNull();
});

it("troca de turno não bloqueia impressão histórica mas mudança da mesa bloqueia",async()=>{
  const verify={status:"CLOSED",orderId:crypto.randomUUID(),tableLabel:"01",activeShiftId:null,canReceive:false} as Detail;
  const changed={...verify,activeShiftId:crypto.randomUUID(),canReceive:true};
  vi.stubGlobal("fetch",vi.fn().mockResolvedValueOnce(Response.json(changed)).mockResolvedValueOnce(Response.json({...changed,tableLabel:"02"})));
  const print=vi.fn();
  vi.stubGlobal("print",print);
  render(<Print title="Pré-conta" store="Loja" fresh verify={verify}>Teste</Print>);
  fireEvent.click(screen.getByText("Imprimir pré-conta"));
  await waitFor(()=>expect(print).toHaveBeenCalledOnce());
  fireEvent.click(screen.getByText("Imprimir pré-conta"));
  await screen.findByRole("alert");
  expect(print).toHaveBeenCalledOnce();
});

it("navega por semana e abre somente comandas canceladas sem manter filtro de atendimento",async()=>{
  const fetch=vi.fn(async(url:string)=>{
    const path=new URL(url,"http://localhost");
    const date=path.searchParams.get("date")??context.today;
    const week=path.searchParams.get("period")==="WEEK";
    const window={...context,date,...(week?{period:"WEEK",startDate:"2026-12-28",endDateExclusive:"2027-01-04"}:{})};
    return Response.json({...(/summary$/.test(path.pathname)?summary:page),context:window});
  });
  vi.stubGlobal("fetch",fetch);
  render(<Dashboard store="Loja"/>);
  await screen.findByText(/Nenhum resultado/);
  fireEvent.click(screen.getByText("Semana"));
  await screen.findByText(/28.12.2026 a 03.01.2027/);
  expect(fetch.mock.calls.some(([url])=>url.endsWith("summary?period=WEEK&date=2026-12-31"))).toBe(true);
  fireEvent.click(screen.getByText("Comandas"));
  fireEvent.change(screen.getByLabelText("Atendimento"),{target:{value:"TABLE"}});
  await waitFor(()=>expect(fetch.mock.calls.at(-1)?.[0]).toContain("serviceType=TABLE"));
  fireEvent.click(screen.getByText("Cancelamentos"));
  fireEvent.click(screen.getByText("Ver comandas canceladas"));
  await screen.findByText(/Nenhum resultado/);
  expect(fetch.mock.calls.at(-1)?.[0]).toBe("/api/reports/orders?period=WEEK&date=2026-12-31&page=0&status=CANCELLED");
  fireEvent.click(screen.getByText("Hoje"));
  await screen.findByText(/Nenhum resultado/);
  expect(fetch.mock.calls.at(-2)?.[0]).toBe("/api/reports/summary?period=WEEK");
});

it("desabilita a impressão quando uma comanda ativa troca de turno",async()=>{
  const verify={status:"OPEN",orderId:crypto.randomUUID(),activeShiftId:null,canReceive:false} as Detail;
  vi.stubGlobal("fetch",vi.fn().mockResolvedValue(Response.json({...verify,activeShiftId:crypto.randomUUID()})));
  const print=vi.fn();
  vi.stubGlobal("print",print);
  render(<Print title="Pré-conta" store="Loja" fresh verify={verify}>Teste</Print>);
  fireEvent.click(screen.getByText("Imprimir pré-conta"));
  await screen.findByRole("alert");
  expect(print).not.toHaveBeenCalled();
});

const closedOrder={
  orderId:crypto.randomUUID(),serviceType:"COUNTER",customerLabel:"Almoço",number:"123456789",
  status:"CLOSED",tableLabel:null,closedOperationalDate:context.date,closedAt:context.queriedAt,
  subtotal:"10.00",serviceFeeAmount:"1.00",total:"11.00",
};
it.each([
  ["CLOSED","10.00",true,"Com serviço · 10,00%"],
  ["CLOSED","10.00",false,"Serviço dispensado · 10,00%"],
  ["CLOSED",null,null,"Pagamento anterior ao controle de turnos"],
  ["CANCELLED",null,null,"Comanda encerrada sem consumo"],
] as const)("mostra observação e serviço na tela e na impressão de %s (%s, %s)",async(status,rate,applied,description)=>{
  HTMLDialogElement.prototype.showModal=function(){this.open=true;};
  HTMLDialogElement.prototype.close=function(){this.open=false;};
  const order={...closedOrder,status,serviceFeePercentage:rate,serviceFeeApplied:applied,serviceFeeAmount:applied?"1.00":"0.00",
    transfers:[],payments:[],paidAmount:"0.00",remainingBalance:"0.00",
    cancellations:[{itemId:"line",requestId:"request",quantity:1,status:"APPROVED",reason:"Motivo interno",
      requestedAt:context.queriedAt,decidedAt:context.queriedAt,requestedByName:"Ana",decidedByName:"Bia"}],
    items:[{itemId:"line",productName:"Pizza",notes:"Sem cebola",quantity:2,validQuantity:1,cancelledQuantity:1,
      unitPrice:"10.00",totalPrice:"20.00",validTotalPrice:"10.00"}]};
  vi.stubGlobal("fetch",vi.fn(async()=>Response.json(order)));
  const print=vi.fn(()=>document.querySelector(".paper")?.textContent);
  vi.stubGlobal("print",print);
  render(<DetailModal target={{id:order.orderId,shift:false}} zone={context.timezone} store="Loja" dismiss={vi.fn()} denied={vi.fn()}/>);
  await screen.findByText("Sem cebola");
  const dialog=screen.getByRole("dialog");
  expect(dialog.textContent).toContain(description);
  expect(dialog.textContent).toContain("02:00:00");
  fireEvent.click(screen.getByText("Imprimir pré-conta"));
  await waitFor(()=>expect(print).toHaveBeenCalledOnce());
  const copy=print.mock.results[0].value;
  expect(copy).toContain(description);
  expect(copy).toContain("Sem cebola");
  expect(copy).toContain("02:00:00");
  expect(copy).not.toContain("Motivo interno");
  fireEvent.click(screen.getByText("Atualizar"));
  await screen.findByText("Sem cebola");
});

it.each(["summary","orders"])("preserva só o mesmo contexto e bloqueia detalhe após 503 em %s",async(view)=>{
  let fail="";
  const fetch=vi.fn(async(url:string)=>{
    const path=new URL(url,"http://localhost").pathname;
    if(fail&&path.endsWith(fail))return new Response(null,{status:503});
    return Response.json(path.endsWith("summary")?summary:path.endsWith("orders")?
      {...page,items:[closedOrder],totalElements:1}:page);
  });
  vi.stubGlobal("fetch",fetch);
  render(<Dashboard store="Loja"/>);
  fireEvent.click(await screen.findByText("Comandas"));
  await screen.findByText("Ver comanda");
  fail=view;
  fireEvent.click(screen.getByText("Atualizar"));
  expect((await screen.findByRole("alert")).textContent).toContain("Dados desatualizados");
  expect(screen.getByText("Vendas fechadas")).toBeTruthy();
  expect(screen.getByText(/Almoço/)).toBeTruthy();
  const detail=screen.getByText("Ver comanda");
  expect(detail.matches(":disabled")).toBe(true);
  fireEvent.click(detail);
  expect(screen.queryByRole("dialog")).toBeNull();
  expect(screen.queryByText("Imprimir pré-conta")).toBeNull();
  fail="";
  fireEvent.click(screen.getByText("Tentar novamente"));
  expect((await screen.findByText("Ver comanda")).matches(":disabled")).toBe(false);
  fail="summary";
  fireEvent.click(screen.getByText("Semana"));
  await screen.findByRole("alert");
  expect(screen.queryByText("Vendas fechadas")).toBeNull();
  expect(screen.queryByText(/Almoço/)).toBeNull();
  expect(screen.queryByText(/desatualizados/)).toBeNull();
});

``````

## comanda-digital-frontend/tests/bff.test.ts

``````ts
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

it("relatórios verificam a sessão antes da query e preservam cookie na indisponibilidade",async()=>{
  const get=(query="page=0&")=>request("reports/products?"+query,"GET",origin,"cd_session=server");
  for(const [status,expected] of [[401,401],[500,503],[204,503]]){
    fetchApi.mockResolvedValueOnce(new Response(null,{status}));
    const res=await get();
    expect(res.status).toBe(expected);
    expect(res.cookies.has("cd_session")).toBe(expected===401);
    expect(res.headers.get("cache-control")).toContain("no-store");
  }
  for(const role of ["ADMIN","WAITER","CASHIER","KITCHEN","MANAGER","OWNER"]){
    fetchApi.mockResolvedValueOnce(Response.json({...identity,role,mustChangePassword:false}));
    expect((await get()).status).toBe(["MANAGER","OWNER"].includes(role)?400:403);
  }
  fetchApi.mockResolvedValueOnce(Response.json(identity));
  expect((await (await get()).json()).code).toBe("PASSWORD_CHANGE_REQUIRED");
  fetchApi.mockResolvedValueOnce(Response.json({...identity,role:"OWNER",mustChangePassword:false}))
    .mockResolvedValueOnce(Response.json({items:[]}));
  expect((await get("page=0")).status).toBe(503);
  expect(fetchApi.mock.calls.at(-1)?.[1].headers).toEqual({Authorization:"Bearer server"});
  expect((await request("reports/orders","POST")).status).toBe(405);
  expect((await request("reports/unknown","GET")).status).toBe(404);
});

``````

## comanda-digital-frontend/tests/e2e/session.spec.ts

``````ts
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
      expect((await context.request.get("/gestao/cancelamentos")).status()).toBe(403);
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
        for (const [area,allowed] of Object.entries({salao:"waiter",cozinha:"kitchen",caixa:"cashier","gestao/cancelamentos":"manager"})) {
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

``````

## comanda-digital-frontend/tests/e2e/ordering.ts

``````ts
import { test, expect, type Page, type Browser, type APIRequestContext } from "@playwright/test";
import { execFileSync } from "node:child_process";
import { randomUUID } from "node:crypto";

export async function matrix(api:APIRequestContext,origin:string,role:string) {
  const id=randomUUID(), order="/orders/"+id;
  const s="s",k="k",c="c",both="sc";
  const shifts="/cash-register/shifts",shift=shifts+"/"+id;
  const zero="0.00",amounts={CASH:zero,PIX:zero,CREDIT_CARD:zero,DEBIT_CARD:zero};
  const expectedTotals={paymentCount:0,movementCount:0,depositAmount:zero,withdrawalAmount:zero,
    cashAppliedAmount:zero,expectedAmounts:amounts};
  const close={version:0,expectedTotals,countedAmounts:amounts};
  const scope:Record<string,string>={manager:"sckg",owner:"sckg",waiter:s,kitchen:k,cashier:c,admin:""};
  const routes:[string,string,object?][]=[
    ["/reports/summary","g"],["/reports/products","g"],["/reports/shifts","g"],["/reports/orders","g"],["/reports/cancellations","g"],
    ["/cancellations","g"],[order+"/transfers",s,{version:0,fromTableId:id,toTableId:randomUUID(),expectedFromLabel:"01",expectedToLabel:"12"}],
    ["/orders/items/"+id+"/cancellations",s,{orderId:id,orderVersion:0,itemVersion:0,quantity:1,reason:"Teste",deliveredException:false}],
    ["/cancellations/"+id+"/decision","g",{orderId:id,itemId:id,orderVersion:0,itemVersion:0,version:0,decision:"APPROVE"}],
    ["/orders",both],[order,both],["/orders/products",s],["/orders/pizzas?ids="+id,s],["/orders/categories",s],["/orders/tables",s],
    ["/orders/ready-items",s],["/kitchen/items",k],["/orders",s,{serviceType:"TABLE",tableId:id}],
    [order+"/closing",both,{version:0}],[order+"/reopen",both,{version:0}],[order+"/cancel",s,{version:0,reason:"Teste"}],
    [order+"/batches",s,{version:0,items:[{productId:id,quantity:1,expectedUnitPrice:"1.00"}]}],
    [shifts+"/current",c],[shift,c],[shifts,c,{openingFloat:zero}],
    [shift+"/movements",c,{type:"DEPOSIT",amount:"1.00",reason:"Reserva"}],[shift+"/close",c,close],
    [order+"/payments",c,{version:0,receivedAmount:"1.00",method:"PIX",shiftId:id}],
    ["/orders/items/"+id+"/deliver",s,{version:2}],["/kitchen/items/"+id+"/advance",k,{version:0,productionStatus:"READY"}],
  ];
  expect((await api.get("/gestao/relatorios")).status()).toBe(scope[role].includes("g")?200:403);
  for(const [url,group,data] of routes) {
    const res=await api.fetch("/api"+url,{method:data?"POST":"GET",data,headers:{Origin:origin,"Idempotency-Key":randomUUID()}});
    const allowed=[...group].some(g=>scope[role].includes(g));
    const success=url===shifts?201:data||url===order||url===shift?404:200;
    expect(res.status(),role+" "+url).toBe(allowed?success:403);
    expect(res.headers()["cache-control"]).toContain("no-store");
    if(allowed&&url===shifts) {
      const {shiftId}=await res.json();
      const closed=await api.post("/api"+shifts+"/"+shiftId+"/close",{
        data:close,headers:{Origin:origin,"Idempotency-Key":randomUUID()}});
      expect(closed.status(),role+" fecha o turno da matriz").toBe(200);
    }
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
  for(const page of [till,floor,kitchen]) page.setDefaultTimeout(20000);
  const click=(page:Page,name:string)=>page.getByRole("button",{name,exact:true}).click();
  const confirm=(page:Page)=>page.locator("dialog[open]").filter({hasText:"Confirmar"}).getByRole("button",{name:"Confirmar",exact:true}).click();
  const fits=async(page:Page)=>expect(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth &&
    Array.from(document.querySelectorAll("dialog[open],.scroll")).every(el=>el.scrollWidth<=el.clientWidth))).toBe(true);
  const capture=async(page:Page,name:string)=>{
    await fits(page);
    await page.screenshot({path:test.info().outputPath(name+".png")});
  };
  await click(till,"Abrir turno");
  await till.getByLabel("Fundo de troco").fill("100");
  await click(till,"Revisar");
  await confirm(till);
  await expect(till.getByText(/Turno aberto/)).toBeVisible();
  const {shift:{shiftId}}=await (await owner.get("/api/cash-register/shifts/current")).json();
  const {serviceFeePercentage}=await (await owner.get("/api/store/settings")).json();
  const printBoth=async(title:string,adjusted=false,device=till)=>{
    console.log("CD-007 · impressão de "+title);
    for(const format of ["thermal-80mm","a4-doc"]) {
      await device.getByLabel("Formato de impressão").selectOption(format);
      await device.evaluate(()=>{
        window.print=()=>{
          const paper=document.querySelector(".paper")!.cloneNode(true);
          document.body.appendChild(paper);
        };
      });
      const button=device.getByRole("button",{name:"Imprimir "+title});
      await button.click();
      await expect(button).toBeFocused();
      await device.emulateMedia({media:"print"});
      const paper=device.locator(".paper."+format);
      await expect(paper).toBeVisible();
      await expect(paper).toContainText(title,{ignoreCase:true});
      if(adjusted){
        await expect(paper).toContainText("Cancelada 1");
        await expect(paper).toContainText("Aprovado");
        await expect(paper).not.toContainText("Motivo interno");
      }
      await expect(device.locator(".top")).toBeHidden();
      await expect(device.locator(".reports")).toBeHidden();
      await expect(paper.locator("button,select,input")).toHaveCount(0);
      await expect(paper).not.toContainText("Motivo interno");
      expect(await paper.evaluate(el=>el.scrollWidth<=el.clientWidth)).toBe(true);
      const pdf=await device.pdf({preferCSSPageSize:true,...(format==="thermal-80mm"?{width:"80mm",height:"250mm"}:{format:"A4"})});
      expect(pdf.byteLength).toBeGreaterThan(1000);
      await device.evaluate(()=>document.querySelector(".paper")!.remove());
      await device.emulateMedia({media:"screen"});
    }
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
  await till.getByLabel("Sem serviço").check();
  await till.getByLabel("Valor recebido").fill("13,50");
  for(const width of [360,820,1280]){
    await till.setViewportSize({width,height:800});
    await capture(till,"caixa-"+width);
  }
  await click(till,"Quitar comanda");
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
      if(r.method()==="GET" && /^\/api\/(orders|kitchen|cash-register)/.test(path)) {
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
  await till.getByLabel("Sem serviço").check();
  await till.getByLabel("Valor recebido").fill("156");
  await click(till,"Dividir saldo");
  await till.getByLabel("Pessoas").fill("3");
  await printBoth("pré-conta");
  await expect(till.getByLabel("Valor recebido")).toHaveValue("156");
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
  await click(till,"Quitar comanda");
  await click(floor,"Solicitar conta");
  await confirm(floor);
  const modal=till.getByRole("dialog");
  await expect(modal.getByText("Confirmar",{exact:true})).toBeDisabled(fast);
  await expect(modal.getByText(/A comanda mudou/)).toBeVisible(fast);
  await till.keyboard.press("Escape");
  await expect(till.getByText("Reabrir comanda")).toBeVisible(fast);
  await click(floor,"Voltar");
  await click(till,"Quitar comanda");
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
  await command("/"+counter.orderId+"/payments",{version:1,method:"PIX",receivedAmount:"72.00",shiftId,applyServiceFee:false,expectedServiceFeePercentage:serviceFeePercentage});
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
  await click(till,"Voltar");
  const manager=await session("manager",360);
  manager.setDefaultTimeout(20000);
  console.log("CD-008 · transferência, pausa, retomada e decisão");
  await manager.goto("/gestao/cancelamentos");
  await expect(manager.locator(".sync")).toHaveText(/Conectado/);
  await floor.goto("/salao");
  const tableId=(await (await owner.get("/api/orders/tables?state=FREE")).json()).items.find((t:{label:string})=>t.label==="01").tableId;
  expect((await owner.post("/api/store/tables",{headers,data:{label:"12",capacity:4}})).status()).toBe(201);
  const drink=await owner.post("/api/store/products",{headers,data:{name:"Refrigerante",categoryId:p.categoryId,price:"6.00",destination:"BAR"}});
  expect(drink.status()).toBe(201);
  const opened=await command("",{serviceType:"TABLE",tableId});
  await command("/"+opened.orderId+"/batches",{version:0,items:[{productId:(await drink.json()).id,quantity:3,expectedUnitPrice:"6.00"}]});
  const ticket=kitchen.locator(".production").filter({hasText:"Refrigerante"});
  await ticket.getByText("Iniciar preparo").click();
  await floor.getByRole("button",{name:/Mesa 01.*Ocupada/}).click();
  await search.fill("Suco");
  await click(floor,"Adicionar Suco");
  await click(floor,"Comanda");
  await click(floor,"Transferir mesa");
  await floor.getByRole("dialog").getByText(/Mesa 12/).click();
  await confirm(floor);
  await expect(ticket).toContainText("Mesa 12",fast);
  await click(floor,"Cardápio");
  await expect(search).toHaveValue("Suco");
  await expect(cart).toContainText("13,50");
  await cart.click();
  await click(floor,"Descartar rascunho");
  await click(floor,"Comanda");
  await till.goto("/caixa");
  await till.locator(".summary").filter({hasText:"Mesa 12"}).click();
  for(const reject of [true,false]){
    await click(floor,"Cancelar item");
    await floor.getByLabel("Motivo do cancelamento").fill("Motivo interno "+ "A".repeat(220));
    await click(floor,"Continuar");
    await confirm(floor);
    await expect(ticket).toContainText("CANCELAMENTO SOLICITADO",fast);
    await expect(ticket.getByText("Marcar como pronto")).toBeDisabled();
    await expect(till.getByText(/Recebimento suspenso/)).toBeVisible(fast);
    await expect(till.locator(".financial")).toContainText("18,00");
    await expect(manager.locator(".request")).toContainText("Refrigerante",fast);
    for(const width of [360,820,1280]){
      await manager.setViewportSize({width,height:880});
      await fits(manager);
    }
    if(reject){
      await click(manager,"Rejeitar");
      await manager.getByLabel("Motivo da rejeição").fill("Revisar");
      await click(manager,"Continuar");
    }else await click(manager,"Aprovar");
    await confirm(manager);
    await expect(ticket.getByText("Marcar como pronto")).toBeEnabled(fast);
    await expect(ticket).toContainText(reject?"3 ×":"2 ×");
  }
  await click(manager,"Histórico");
  await expect(manager.locator(".request")).toHaveCount(2);
  await expect(till.locator(".financial")).toContainText("12,00",fast);
  await printBoth("pré-conta",true);
  await ticket.getByText("Marcar como pronto").click();
  await till.getByLabel("Sem serviço").check();
  await till.getByLabel("Pix",{exact:true}).check();
  await till.getByLabel("Valor recebido").fill("12");
  await click(till,"Quitar comanda");
  await confirm(till);
  await expect(till.getByText(/Comprovante/)).toBeVisible();
  await click(till,"Voltar");
  console.log("CD-007 · recebimento misto");
  await manager.goto("/caixa");
  const settings=await (await owner.get("/api/store/settings")).json();
  const {pizzaPricingRule,businessDayStart,version}=settings;
  expect((await owner.put("/api/store/settings",{headers,data:{pizzaPricingRule,businessDayStart,version,
    serviceFeePercentage:"10.00",allowWaiterCloseOrder:true}})).status()).toBe(200);
  const mixed=await command("",{serviceType:"COUNTER",customerLabel:"Misto"});
  await command("/"+mixed.orderId+"/batches",{version:0,items:[{productId:pizza,quantity:1,expectedUnitPrice:"72.00",
    pizza:{sizeId,flavorIds,crustId,addonIds,expectedPricingRule:"HIGHEST_PRICE"}}]});
  await floor.goto("/salao");
  await click(floor,"Balcão");
  await floor.getByRole("button",{name:/Misto/}).click({timeout:15000});
  await click(floor,"Comanda");
  await click(floor,"Receber");
  const sheet=floor.getByRole("dialog");
  await sheet.getByLabel("Com serviço").check();
  await sheet.getByLabel("Pix").check();
  await sheet.getByLabel("Valor recebido").fill("60");
  await expect(sheet.getByText(/Sangria|Fechar com preparo/)).toHaveCount(0);
  await fits(floor);
  await click(floor,"Registrar parcial");
  await confirm(floor);
  await expect(floor.getByText(/Saldo restante.*19,20/)).toBeVisible();
  await expect(kitchen.locator("body")).not.toContainText(/R\$|subtotal|serviço/i);
  for(const width of [360,820,1280]){
    await manager.setViewportSize({width,height:880});
    await expect(manager.getByText(/Turno aberto/)).toBeVisible();
    await fits(manager);
  }
  await manager.getByRole("button",{name:/Misto/}).click({timeout:15000});
  await manager.getByLabel("Dinheiro",{exact:true}).check();
  await manager.getByLabel("Valor recebido").fill("20");
  await click(manager,"Quitar comanda");
  await confirm(manager);
  await expect(manager.getByText(/Troco R\$ 0,80/)).toBeVisible();
  await click(manager,"Voltar");
  await click(till,"Conferir e fechar");
  console.log("CD-007 · conferência concorrente");
  await expect(till.getByLabel(/Contado em/)).toHaveCount(4);
  for(const field of await till.getByLabel(/Contado em/).all()) await field.fill("0");
  await click(manager,"Suprimento");
  await manager.getByLabel("Valor",{exact:true}).fill("20");
  await manager.getByLabel("Motivo",{exact:true}).fill("Reserva");
  await click(manager,"Revisar");
  await confirm(manager);
  await expect(till.getByText(/Lançamentos alterados/)).toBeVisible(fast);
  await expect(till.getByLabel("Contado em Dinheiro")).toHaveValue("0");
  await click(till,"Revisei os lançamentos");
  await manager.context().close();
  await click(till,"Fechar turno");
  await confirm(till);
  await expect(till.getByRole("button",{name:"Imprimir conferência de turno"})).toBeVisible();
  await printBoth("conferência de turno");
  await till.keyboard.press("Escape");
  const reports=await session("manager",360);
  const connections:string[]=[];
  await reports.goto("about:blank");
  reports.on("request",r=>{if(r.url().includes("/events/"))connections.push(r.resourceType());});
  await reports.goto("/gestao/relatorios");
  await expect(reports.getByText("Vendas fechadas")).toBeVisible();
  for(const width of [360,820,1280]){
    await reports.setViewportSize({width,height:880});
    for(const tab of ["Produtos mais vendidos","Cancelamentos","Turnos","Comandas"]){
      await click(reports,tab);
      await expect(reports.getByText(/Lista consultada em/)).toBeVisible();
      await fits(reports);
    }
  }
  for(const [tab,button,title] of [["Comandas","Ver comanda","pré-conta"],["Turnos","Ver conferência","conferência de turno"]]){
    await click(reports,tab);
    const trigger=reports.getByRole("button",{name:button,exact:true}).first();
    await trigger.focus();
    await reports.keyboard.press("Enter");
    await expect(reports.getByLabel("Formato de impressão")).toBeVisible();
    await printBoth(title,false,reports);
    await reports.keyboard.press("Escape");
    await expect(trigger).toBeFocused();
  }
  expect(connections).toEqual([]);
  await reports.context().close();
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

``````

## comanda-digital-frontend/playwright.config.ts

``````ts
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

``````

## testar-e2e.ps1

``````ps1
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

``````

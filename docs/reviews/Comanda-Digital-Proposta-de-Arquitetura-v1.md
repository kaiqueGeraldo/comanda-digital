# Prompt de revisão externa — Proposta histórica v1

Atue como arquiteto de software sênior e Product Engineer. Analise em pt-BR a proposta original abaixo como registro histórico da descoberta do Comanda Digital. Ela antecede as decisões consolidadas do CD-001. Não presuma que as recomendações tenham sido aprovadas ou implementadas.

Avalie a viabilidade do primeiro piloto em uma pizzaria. Examine isolamento entre lojas, concorrência no salão e no caixa, precificação, cancelamentos, falhas de rede e recuperação da fila de cozinha. Identifique regras ambíguas, custos operacionais e complexidade que poderia ser adiada. Considere os impactos sobre a sequência das entregas.

Apresente um parecer breve e ordene os achados por gravidade. Para cada um, cite a seção, descreva um cenário concreto, o impacto, a recomendação e seus custos. Separe decisões de produto das técnicas. Encerre com as perguntas prioritárias para o estabelecimento. Não gere código nem migrations.

---

# Comanda Digital — Proposta de arquitetura v1

**Fase:** descoberta, análise e definição de arquitetura.  
**Status:** proposta para revisão técnica e de produto.

Inspecionei o projeto local `english-teacher-hub`, incluindo backend, frontend, autenticação, migrations, componentes, scripts de inicialização e infraestrutura de deploy.

O diretório `comanda-digital` está vazio e ainda não possui um repositório Git inicializado. Nenhum arquivo foi criado ou alterado.

Minha recomendação é começar com um **monólito modular, PostgreSQL como fonte de verdade e comunicação em tempo real via SSE**, priorizando a confiabilidade das operações durante o atendimento.

O maior desafio deste produto será garantir consistência entre salão, cozinha e caixa, principalmente quando houver operações simultâneas, falhas de conexão e pagamentos parciais.

---

# 1. Análise do projeto de referência

## 1.1. O que encontrei no `english-teacher-hub`

Referência inspecionada no commit `61474fd`.

| Camada | Implementação atual | Decisão |
|---|---|---|
| Backend | Java 21 + Spring Boot 4 | Reaproveitar |
| Persistência | PostgreSQL 17 + JPA | Reaproveitar |
| Migrations | Flyway + Hibernate Validate | Reaproveitar |
| Frontend | Next.js 16 + TypeScript | Reaproveitar |
| Estilização | Tailwind CSS 4 | Reaproveitar |
| Autenticação | JWT + Spring Security + BCrypt | Adaptar |
| Sessão | Cookie HttpOnly via BFF | Reaproveitar |
| Autorização | ADMIN e PROFESSOR | Redesenhar |
| Multi-tenancy | Isolamento por `professor_id` | Redesenhar |
| Concorrência | Lock pessimista e revisão | Adaptar |
| Infraestrutura | Docker Compose + Railway + Vercel | Adaptar |
| Testes | Integração, Vitest e Playwright | Reaproveitar |
| Inicialização | `iniciar.ps1` | Reaproveitar |

## 1.2. Backend

O projeto atual utiliza uma organização predominantemente por camadas.

```text
api/
├── controller/
├── domain/
├── infra/
│   ├── erro/
│   └── security/
├── service/
└── ApiApplication.java
```

Essa organização funciona bem para o tamanho do Teacher Hub. No Comanda Digital, teremos mais domínios independentes e regras transacionais.

Recomendo organizar primeiro por **módulo de negócio**, mantendo as camadas internamente.

```text
comandadigital/
├── identity/
├── platform/
├── establishment/
├── catalog/
├── diningroom/
├── ordering/
├── kitchen/
├── billing/
├── reporting/
├── audit/
└── shared/
```

Estrutura interna de um módulo, quando sua complexidade justificar:

```text
ordering/
├── api/
│   ├── controller/
│   └── dto/
├── application/
├── domain/
└── infrastructure/
```

Evitaria criar interfaces, factories e abstrações para cada operação CRUD. A complexidade adicional deve estar concentrada nas regras que realmente precisam dela, como precificação, cancelamento e liquidação.

## 1.3. Autenticação e segurança

Inspecionei especialmente:

- [SecurityConfig.java](C:/Users/Aluga.com/Documents/Projetos/pessoal/english-teacher-hub/english-teacher-hub-backend/src/main/java/com/englishteacherhub/api/infra/security/SecurityConfig.java)
- [BearerFilter.java](C:/Users/Aluga.com/Documents/Projetos/pessoal/english-teacher-hub/english-teacher-hub-backend/src/main/java/com/englishteacherhub/api/infra/security/BearerFilter.java)
- [DadosConta.java](C:/Users/Aluga.com/Documents/Projetos/pessoal/english-teacher-hub/english-teacher-hub-backend/src/main/java/com/englishteacherhub/api/domain/professor/DadosConta.java)
- [backend.ts](C:/Users/Aluga.com/Documents/Projetos/pessoal/english-teacher-hub/english-teacher-hub-frontend/src/lib/backend.ts)

### Reaproveitar

- JWT validado pelo Spring Security.
- BCrypt com fator de custo 12 como referência inicial.
- Cookie `HttpOnly`, `SameSite=Lax` e `Secure` em produção.
- BFF do Next.js encaminhando o Bearer Token.
- Validação de origem nas mutações.
- Lista explícita de rotas e métodos permitidos.
- Negação de acesso por padrão.
- Troca obrigatória de senha inicial.
- Consulta do estado atual da conta durante a autenticação.

### Alterar

No Teacher Hub, o professor é simultaneamente usuário e proprietário dos dados.

Na pizzaria, precisamos separar explicitamente três conceitos:

| Conceito | Responsabilidade |
|---|---|
| `Tenant` | Unidade comercial e proprietária dos dados |
| `User` | Identidade autenticada |
| `Role` | Permissões operacionais |

Também incluiria uma versão de autenticação, `auth_version`, para invalidar tokens antigos após redefinição de senha, alteração de permissões ou desativação.

O Teacher Hub possui uma limitação conhecida em que a reativação de uma conta pode voltar a aceitar um JWT ainda válido. Não carregaria esse comportamento para um sistema que registra pagamentos.

## 1.4. Migrations, DTOs e tratamento de erros

A migration [V7__contas_e_isolamento.sql](C:/Users/Aluga.com/Documents/Projetos/pessoal/english-teacher-hub/english-teacher-hub-backend/src/main/resources/db/migration/V7__contas_e_isolamento.sql) é uma boa referência de integridade multi-tenant com chaves compostas.

Reaproveitaria:

- Flyway com migrations incrementais e imutáveis.
- UUIDs.
- Constraints de banco protegendo invariantes.
- DTOs com Java Records e Bean Validation.
- `@RestControllerAdvice`.
- Contrato de erro padronizado com `codigo`, `mensagem` e `campos`.
- Ocultação de dados sensíveis em representações de objetos.

Acrescentaria códigos de erro específicos do domínio.

| HTTP | Código de negócio |
|---|---|
| 409 | `MESA_JA_OCUPADA` |
| 409 | `COMANDA_DESATUALIZADA` |
| 409 | `ITEM_EM_CANCELAMENTO` |
| 409 | `PAGAMENTO_EXCEDE_SALDO` |
| 409 | `IDEMPOTENCY_KEY_REUTILIZADA` |
| 422 | `COMBINACAO_SABORES_INVALIDA` |
| 403 | `FECHAMENTO_NAO_PERMITIDO` |
| 404 | `RECURSO_NAO_ENCONTRADO` |

Recursos pertencentes a outro tenant devem responder como inexistentes ao usuário da loja.

## 1.5. Frontend

A estrutura atual é uma boa base.

```text
src/
├── app/
├── components/
├── hooks/
├── lib/
├── screens/
├── services/
├── types/
└── proxy.ts
```

Reaproveitaria principalmente:

- [Modal.tsx](C:/Users/Aluga.com/Documents/Projetos/pessoal/english-teacher-hub/english-teacher-hub-frontend/src/components/Modal.tsx)
- `ConfirmModalProvider`
- `Toast`
- `CampoTexto`
- `AreaPrivada`
- Controle de sessão e origem.
- Estratégia de testes de componentes.

O modal existente já utiliza `dialog` nativo, controle de foco e bloqueio de scroll.

Para este produto, acrescentaria uma organização por funcionalidades.

```text
src/
├── app/
├── components/
│   └── ui/
├── features/
│   ├── auth/
│   ├── tables/
│   ├── orders/
│   ├── catalog/
│   ├── kitchen/
│   ├── payments/
│   └── reports/
├── hooks/
├── lib/
├── services/
└── types/
```

**Não reutilizaria integralmente o layout visual.** O Teacher Hub é predominantemente administrativo. O Comanda Digital terá interfaces operacionais com necessidades bastante diferentes.

## 1.6. Infraestrutura

Manteria a convenção dos projetos irmãos.

```text
comanda-digital/
├── .github/
├── docs/
├── comanda-digital-backend/
│   ├── src/
│   ├── Dockerfile
│   ├── docker-compose.yml
│   ├── railway.toml
│   └── pom.xml
├── comanda-digital-frontend/
│   ├── src/
│   ├── tests/
│   ├── package.json
│   └── vercel.json
├── iniciar.ps1
├── AGENTS.md
└── README.md
```

- Backend e PostgreSQL via Docker Compose.
- Frontend local via npm.
- Inicialização assistida pelo PowerShell.
- Dockerfile multi-stage e usuário sem privilégios.
- CI com build, testes e integração.
- Railway e Vercel como candidatos iniciais de deploy.

A comunicação SSE precisará de uma validação específica nesse ambiente antes de consolidarmos a topologia de produção.

---

# 2. Arquitetura proposta

## 2.1. Visão geral

```mermaid
flowchart TB
    A[Admin] --> WEB
    O[Dono / Gerente] --> WEB
    W[Garçom] --> WEB
    K[Cozinha / Bar] --> WEB
    C[Caixa] --> WEB

    WEB[Next.js + BFF]

    WEB -->|HTTP REST| API
    WEB <-->|Stream SSE / reconexão| RT

    subgraph BACKEND[Spring Boot — Monólito modular]
        API[API]
        AUTH[Identidade e acesso]
        CAT[Cardápio]
        ORD[Mesas e comandas]
        KIT[Cozinha]
        PAY[Pagamentos]
        REP[Relatórios]
        RT[Eventos em tempo real]

        API --> AUTH
        API --> CAT
        API --> ORD
        API --> KIT
        API --> PAY
        API --> REP
        ORD --> RT
        KIT --> RT
        PAY --> RT
    end

    BACKEND --> DB[(PostgreSQL)]
```

## 2.2. Decisões principais

| Decisão | Recomendação | Trade-off |
|---|---|---|
| Arquitetura | Monólito modular | Deploy único, exige disciplina entre módulos |
| Banco | PostgreSQL compartilhado | Menor custo, exige isolamento rigoroso |
| Comunicação | REST + SSE | Simplicidade, exige tratamento de reconexão |
| Autenticação | JWT + BFF | Proteção do token, salto adicional de rede |
| Consistência | Transações ACID | Contenção localizada nas operações concorrentes |
| Eventos | Outbox transacional | Mais uma tabela e um processo de publicação |
| Relatórios | Consultas SQL agregadas | Custo crescente conforme histórico |
| ORM | Spring Data JPA | Necessidade de controlar consultas geradas |

### O que evitar inicialmente

- Microsserviços.
- Kafka.
- Redis obrigatório.
- Event Sourcing.
- CQRS com bancos separados.
- Kubernetes.
- Banco independente por restaurante.
- Framework próprio de autorização.

A comunicação entre cozinha, comandas e pagamentos possui forte dependência de consistência. Separar esses domínios fisicamente agora aumentaria a quantidade de problemas distribuídos antes de existir uma necessidade de escala.

---

# 3. Modelagem de domínio

## 3.1. Contextos e responsabilidades

| Módulo | Responsabilidade |
|---|---|
| `identity` | Login, credenciais, usuários e sessões |
| `platform` | Administração global de tenants |
| `establishment` | Configurações e equipe da unidade |
| `catalog` | Produtos, tamanhos, sabores e adicionais |
| `diningroom` | Mesas físicas e transferências |
| `ordering` | Comandas, lotes e itens |
| `kitchen` | Fila de produção e acompanhamento |
| `billing` | Taxas, pagamentos e fechamento |
| `reporting` | Indicadores e histórico financeiro |
| `audit` | Rastreabilidade de operações |

**Comanda será o agregado central da operação.**

O KDS utilizará os itens enviados da própria comanda, com uma projeção de leitura apropriada. Evitaria duplicar todo o pedido em uma segunda estrutura persistente de cozinha.

## 3.2. Diagrama de entidades

```mermaid
erDiagram
    TENANT ||--|| TENANT_SETTINGS : configura
    TENANT ||--o{ USER_ACCOUNT : possui
    TENANT ||--o{ DINING_TABLE : possui
    TENANT ||--o{ CATEGORY : possui

    CATEGORY ||--o{ PRODUCT : agrupa
    PRODUCT ||--o{ PRODUCT_VARIANT : oferece
    PRODUCT ||--o{ PRODUCT_OPTION_GROUP : permite
    OPTION_GROUP ||--o{ PRODUCT_OPTION_GROUP : vincula
    OPTION_GROUP ||--o{ ADDON_OPTION : contem

    PIZZA_SIZE ||--o{ PIZZA_FLAVOR_PRICE : precifica
    PIZZA_FLAVOR ||--o{ PIZZA_FLAVOR_PRICE : possui

    DINING_TABLE ||--o{ CUSTOMER_ORDER : recebe
    CUSTOMER_ORDER ||--o{ TABLE_TRANSFER : registra
    CUSTOMER_ORDER ||--o{ ORDER_BATCH : possui
    ORDER_BATCH ||--|{ ORDER_ITEM : contem

    ORDER_ITEM ||--o{ ORDER_ITEM_FLAVOR : combina
    ORDER_ITEM ||--o{ ORDER_ITEM_ADDON : inclui
    ORDER_ITEM ||--o{ CANCELLATION_REQUEST : solicita

    CUSTOMER_ORDER ||--o{ PAYMENT : recebe
    USER_ACCOUNT ||--o{ PAYMENT : registra
    USER_ACCOUNT ||--o{ AUDIT_EVENT : executa
```

Diagrama conceitual. Algumas relações de configuração e identificação do tenant foram omitidas para facilitar a leitura.

---

## 3.3. Tenant e usuários

### `tenant`

| Campo | Descrição |
|---|---|
| `id` | UUID |
| `name` | Nome administrativo |
| `display_name` | Nome exibido |
| `slug` | Identificador público da unidade |
| `active` | Unidade ativa |
| `timezone` | Fuso horário |
| `created_at` | Cadastro |
| `updated_at` | Última alteração |

### `tenant_settings`

| Campo | Padrão |
|---|---|
| `service_fee_percentage` | 10% |
| `pizza_pricing_rule` | `HIGHEST_PRICE` |
| `allow_waiter_close_order` | `false` |
| `business_day_start` | A definir |
| `version` | Controle de revisão |

### `user_account`

| Campo | Descrição |
|---|---|
| `id` | UUID |
| `tenant_id` | Nulo exclusivamente para ADMIN |
| `name` | Nome |
| `email` ou `login` | Identificação de acesso |
| `password_hash` | Credencial protegida |
| `role` | Perfil |
| `active` | Situação |
| `must_change_password` | Troca inicial |
| `auth_version` | Revogação de sessões |

### Decisão para o v1

Um usuário operacional pertence a uma unidade e possui um perfil principal.

Isso simplifica a autorização, mas limita um proprietário que administra várias unidades com a mesma identidade. Caso esse cenário já esteja previsto comercialmente, vale introduzir `user_membership` desde o início.

Evitaria criar agora uma estrutura completa de grupos empresariais, franquias e permissões customizadas.

---

# 4. Estratégia multi-tenant

Recomendo **shared database + shared schema + tenant_id**.

Cada unidade será integralmente isolada no nível da aplicação e da integridade relacional.

## 4.1. Regras obrigatórias de isolamento

1. Obter o tenant pelo contexto autenticado.
2. Nunca aceitar o `tenant_id` informado pelo cliente como autoridade operacional.
3. Todas as entidades comerciais possuem `tenant_id NOT NULL`.
4. Todas as consultas operacionais devem ser restritas ao tenant.
5. Relacionamentos comerciais utilizam chaves estrangeiras compostas.
6. ADMIN utiliza exclusivamente serviços administrativos.
7. Eventos SSE são segregados por tenant e permissão.
8. Cache, quando existir, também será segregado.

Exemplo conceitual de integridade:

```text
customer_order
    (tenant_id, table_id)
            ↓
dining_table
    (tenant_id, id)
```

Mesmo que exista uma falha de validação no serviço, o PostgreSQL impede que uma comanda seja associada a uma mesa de outra loja.

### PostgreSQL Row-Level Security

Consideraria RLS como defesa adicional, principalmente antes da abertura comercial do SaaS.

O benefício é reduzir o risco de exposição causada por consultas sem filtro. O custo envolve configuração correta do contexto transacional, pool de conexões, usuários de banco e tarefas administrativas.

Para o piloto, priorizaria as chaves compostas, o escopo obrigatório nos repositórios e testes de isolamento. Avaliaria RLS em uma etapa dedicada antes da expansão para restaurantes independentes.

---

# 5. Cardápio e modelagem de pizzas

Esse é um dos pontos em que uma modelagem excessivamente genérica pode prejudicar o projeto.

## 5.1. Produtos convencionais

```text
Categoria: Bebidas
└── Produto: Coca-Cola
    ├── Lata 350 ml       R$ 6,00
    ├── Garrafa 600 ml    R$ 9,00
    └── Garrafa 2 L      R$ 15,00
```

Entidades:

- `category`
- `product`
- `product_variant`
- `option_group`
- `addon_option`
- `product_option_group`

Todo produto vendável possui uma variação, mesmo que seja uma variação padrão única.

Isso evita condicionais espalhadas pelo sistema para produtos com e sem tamanho.

### Tipos de produto

| Tipo | Comportamento |
|---|---|
| `SIMPLE` | Produto convencional |
| `PIZZA` | Produto com composição de sabores |

Destino de preparo independente do tipo:

- `KITCHEN`
- `BAR`

## 5.2. Pizza como configuração especializada

Não cadastraria cada combinação como um produto diferente.

Com 30 sabores, só as combinações de dois sabores distintos já representam 435 possibilidades por tamanho.

Em vez disso:

```text
Pizza
├── Tamanho
├── Sabores selecionados
├── Borda
├── Adicionais
└── Observações
```

### `pizza_size`

| Tamanho | Máximo de sabores |
|---|---:|
| Pequena | 1 |
| Média | 2 |
| Grande | 3 |
| Família | 4 |

Esses valores são configuráveis por loja.

### `pizza_flavor_price`

| Sabor | P | M | G | Família |
|---|---:|---:|---:|---:|
| Muçarela | 30 | 40 | 50 | 65 |
| Calabresa | 32 | 42 | 55 | 70 |
| Portuguesa | 35 | 48 | 60 | 78 |
| Camarão | 45 | 60 | 80 | 100 |

Ausência de preço para determinado tamanho significa indisponibilidade daquela combinação.

Os tamanhos, sabores e grupos de adicionais devem estar vinculados à configuração da pizza correspondente.

## 5.3. Estratégias de precificação

Considere uma pizza grande com:

- Calabresa — R$ 55,00.
- Portuguesa — R$ 60,00.
- Camarão — R$ 80,00.
- Borda de catupiry — R$ 10,00.

| Regra | Cálculo | Total |
|---|---|---:|
| Maior valor | 80 + 10 | R$ 90,00 |
| Média | (55 + 60 + 80) ÷ 3 + 10 | R$ 75,00 |

Recomendo implementar uma política de precificação especializada com duas estratégias iniciais.

- `HIGHEST_PRICE`
- `AVERAGE_PRICE`

Complexidade de cálculo **O(s + a)**, sendo `s` a quantidade de sabores e `a` a quantidade de adicionais.

A consulta deve buscar os preços selecionados em lote. Consultar individualmente cada sabor ou adicional criaria um problema de N+1 desnecessário.

### Regras sugeridas para o MVP

- Frações iguais entre sabores.
- Proibir sabores duplicados.
- Uma borda por pizza.
- Adicionais aplicados à pizza inteira.
- Cantos ou frações personalizadas ficam fora do MVP.
- Arredondamento monetário somente ao consolidar o preço unitário.
- Precificação sempre executada pelo backend.

---

# 6. Snapshot financeiro

**Este é um invariante obrigatório do sistema.**

A referência ao produto original serve para identificação e rastreabilidade. O valor cobrado deve ser preservado no item.

## 6.1. Estrutura de `order_item`

| Campo | Finalidade |
|---|---|
| `product_id` | Referência histórica |
| `product_name_snapshot` | Nome vendido |
| `variant_name_snapshot` | Tamanho ou variação |
| `quantity` | Quantidade |
| `base_price_snapshot` | Preço base |
| `addons_price_snapshot` | Adicionais |
| `unit_price_snapshot` | Valor unitário final |
| `total_price_snapshot` | Total do item |
| `pricing_rule_snapshot` | Estratégia aplicada |
| `destination_snapshot` | Destino de preparo |
| `notes` | Observações |
| `created_by` | Responsável |
| `sent_at` | Momento de envio |

Complementado por:

- `order_item_flavor`, com nome, preço e fração congelados.
- `order_item_addon`, com nome, quantidade e preço congelados.

### Exemplo

Uma pizza foi lançada por R$ 90,00 às 19h.

Às 20h, o gerente altera o preço do camarão.

| Operação | Comportamento |
|---|---|
| Consultar comanda existente | R$ 90,00 |
| Fechar a conta existente | R$ 90,00 |
| Consultar histórico | R$ 90,00 |
| Pedir outra pizza | Preço atualizado |

O congelamento acontece **no envio confirmado ao servidor**.

Se o preço mudar durante a montagem do pedido, recomendo informar o novo valor ao garçom e exigir reconfirmação antes do envio.

### Representação monetária

- Java `BigDecimal`.
- PostgreSQL `NUMERIC(14,2)` para valores consolidados.
- Precisão intermediária maior para médias e percentuais.
- Política centralizada de arredondamento.
- Formato monetário decimal explícito na API.

---

# 7. Mesas, comandas e lotes

## 7.1. Mesa física — `dining_table`

- Identificador.
- Tenant.
- Número ou identificação textual.
- Capacidade.
- Ativa/inativa.

A identificação deve ser única por unidade.

## 7.2. Comanda — `customer_order`

- Identificador.
- Número de atendimento.
- Mesa atual.
- Mesa de origem.
- Status.
- Responsável pela abertura.
- Responsável pelo fechamento.
- Datas de abertura e fechamento.
- Revisão.
- Resumo financeiro consolidado.

Escolheria `customer_order` como nome físico para evitar conflitos com `ORDER` em SQL.

## 7.3. Lote — `order_batch`

Cada envio confirmado pelo garçom cria um lote.

```text
Mesa 07
└── Comanda 184
    ├── Lote 1 — 19:30
    │   ├── 2 Coca-Colas
    │   └── 1 Pizza Grande
    ├── Lote 2 — 20:05
    │   └── 1 Porção de batata
    └── Lote 3 — 20:20
        └── 1 Água
```

O lote pode conter itens destinados ao bar e à cozinha simultaneamente.

O KDS agrupa os itens conforme destino, preservando o identificador do lote original.

### Decisão importante

O status de produção pertence ao **item**.

O lote tem seu progresso derivado dos itens. Dessa forma, uma bebida pronta não fica aguardando a pizza para ser considerada pronta.

---

# 8. Máquinas de estado

## 8.1. Mesa

Recomendo derivar o estado operacional da mesa a partir da comanda ativa.

```mermaid
stateDiagram-v2
    [*] --> LIVRE
    LIVRE --> OCUPADA: Abrir comanda
    OCUPADA --> FECHANDO: Solicitar conta
    FECHANDO --> OCUPADA: Retomar consumo
    FECHANDO --> LIVRE: Quitar conta
    OCUPADA --> LIVRE: Transferir ou cancelar comanda
```

| Estado | Condição |
|---|---|
| `LIVRE` | Nenhuma comanda ativa |
| `OCUPADA` | Comanda aberta |
| `FECHANDO` | Comanda em fechamento |

A situação administrativa `active` é independente.

Evitaria persistir simultaneamente `table.status` e `order.status`, pois isso cria duas fontes de verdade para a mesma informação.

## 8.2. Comanda

```mermaid
stateDiagram-v2
    [*] --> ABERTA
    ABERTA --> EM_FECHAMENTO: Solicitar conta
    EM_FECHAMENTO --> ABERTA: Retomar consumo sem pagamento
    EM_FECHAMENTO --> EM_FECHAMENTO: Pagamento parcial
    EM_FECHAMENTO --> FECHADA: Saldo quitado
    ABERTA --> CANCELADA: Cancelamento autorizado
    EM_FECHAMENTO --> CANCELADA: Sem pagamentos e sem consumo válido
    FECHADA --> [*]
    CANCELADA --> [*]
```

### Invariantes propostos

- Uma mesa possui no máximo uma comanda ativa.
- Comanda fechada é imutável.
- Comanda em fechamento não aceita novos pedidos.
- Retomada de consumo somente antes do primeiro pagamento.
- Pagamentos parciais permanecem em `EM_FECHAMENTO`.
- Cancelamentos pendentes impedem a liquidação.
- Comanda sem saldo válido deve ter fluxo próprio de cancelamento ou encerramento zerado.

## 8.3. Item de comanda

```mermaid
stateDiagram-v2
    [*] --> PENDENTE
    PENDENTE --> EM_PREPARO
    EM_PREPARO --> PRONTO
    PRONTO --> ENTREGUE

    PENDENTE --> CANCELAMENTO_SOLICITADO
    EM_PREPARO --> CANCELAMENTO_SOLICITADO
    PRONTO --> CANCELAMENTO_SOLICITADO

    CANCELAMENTO_SOLICITADO --> CANCELADO: Aprovado
    CANCELAMENTO_SOLICITADO --> PENDENTE: Rejeitado, origem pendente
    CANCELAMENTO_SOLICITADO --> EM_PREPARO: Rejeitado, origem preparo
    CANCELAMENTO_SOLICITADO --> PRONTO: Rejeitado, origem pronto

    CANCELADO --> [*]
    ENTREGUE --> [*]
```

### Recomendo separar produção de cancelamento internamente

Embora a interface apresente `CANCELAMENTO_SOLICITADO`, a persistência deve separar os dois eixos.

| Estado de produção | Estado do cancelamento |
|---|---|
| `PENDING` | `NONE` |
| `IN_PROGRESS` | `REQUESTED` |
| `READY` | `APPROVED` |
| `DELIVERED` | `REJECTED` |

São conjuntos independentes, com combinações válidas controladas pelo domínio.

Isso permite rejeitar um cancelamento preservando exatamente o estágio anterior de preparo.

### Fluxo de cancelamento

1. Garçom informa o motivo.
2. Backend registra a solicitação.
3. KDS recebe alerta imediato.
4. Avanço da produção é bloqueado.
5. Gerente aprova ou rejeita.
6. Sistema atualiza cozinha, salão e caixa.
7. Decisão fica registrada na auditoria.

Um item solicitado para cancelamento continua compondo o valor da conta até a aprovação.

---

# 9. Concorrência e idempotência

## 9.1. Dois garçons abrindo a mesma mesa

O banco deve garantir essa regra independentemente do comportamento da interface.

Usaria um índice único parcial conceitualmente equivalente a:

```text
UNIQUE (tenant_id, table_id)

Para comandas nos estados:
    ABERTA
    EM_FECHAMENTO
```

Resultado esperado:

| Garçom A | Garçom B |
|---|---|
| Abre mesa 10 | Tenta abrir mesa 10 |
| Sucesso | HTTP 409 |
| Comanda criada | Interface atualiza a ocupação |

A verificação prévia da disponibilidade melhora a experiência, mas a constraint é a garantia definitiva.

## 9.2. Transferência de mesa

Uma única transação deve:

1. Bloquear os registros das mesas envolvidas em ordem determinística.
2. Bloquear e revalidar a comanda.
3. Conferir disponibilidade e situação da mesa de destino.
4. Atualizar a associação.
5. Registrar histórico da transferência.
6. Registrar auditoria e evento.
7. Efetivar a transação.

A ordem determinística de aquisição dos locks reduz o risco de deadlocks.

A cozinha deve receber a nova identificação da mesa imediatamente.

## 9.3. Envio duplicado

Cenário real:

```text
Garçom envia pedido
        ↓
Servidor grava o pedido
        ↓
Wi-Fi cai antes da resposta
        ↓
Garçom tenta novamente
```

A proteção será feita com `Idempotency-Key`.

O frontend gera uma chave por ação lógica e a reutiliza até obter um resultado definitivo.

O backend persiste:

| Campo | Finalidade |
|---|---|
| `tenant_id` | Escopo |
| `user_id` | Autor |
| `operation` | Tipo de ação |
| `idempotency_key` | Identificador |
| `request_hash` | Identificação do conteúdo |
| `resource_id` | Recurso criado |
| `response` | Resultado original |
| `created_at` | Controle temporal |

A reserva da chave e a gravação da operação devem participar da mesma transação.

| Situação | Resultado |
|---|---|
| Chave inédita | Executa |
| Mesma chave e conteúdo | Retorna resultado original |
| Mesma chave e conteúdo diferente | HTTP 409 |
| Duas requisições simultâneas | Apenas uma efetivação |
| Transação desfeita | Permite nova tentativa |

Aplicaria também a pagamentos, transferências e decisões de cancelamento.

**Debounce e botão desabilitado são apenas proteções de interface.**

## 9.4. Estratégia de locks

| Operação | Estratégia |
|---|---|
| Atualizar produto | Optimistic locking |
| Editar configurações | Optimistic locking |
| Abrir mesa | Lock da mesa + índice único |
| Enviar lote | Lock curto da comanda |
| Transferir mesa | Lock ordenado das mesas e comanda |
| Avançar preparo | Atualização condicional por estado/revisão |
| Registrar pagamento | Lock pessimista da comanda |
| Aprovar cancelamento | Lock da comanda e do item |

O Teacher Hub serializa alterações de agenda por professor. Aplicar uma trava equivalente por restaurante criaria um gargalo desnecessário.

A granularidade correta aqui é a operação sobre a mesa, comanda ou item afetado.

---

# 10. Pagamentos e fechamento

## 10.1. Modelo financeiro

```text
Subtotal dos itens válidos
+ Taxa de serviço aplicada
- Descontos autorizados, futuramente
= Total devido

Total devido
- Pagamentos confirmados
= Saldo restante
```

### Exemplo

| Descrição | Valor |
|---|---:|
| Pizza | R$ 90,00 |
| Bebidas | R$ 30,00 |
| Subtotal | R$ 120,00 |
| Serviço 10% | R$ 12,00 |
| **Total** | **R$ 132,00** |

Pagamentos:

| Meio | Recebido | Apropriado | Troco |
|---|---:|---:|---:|
| Pix | R$ 50,00 | R$ 50,00 | — |
| Crédito | R$ 50,00 | R$ 50,00 | — |
| Dinheiro | R$ 50,00 | R$ 32,00 | R$ 18,00 |
| **Total** | **R$ 150,00** | **R$ 132,00** | **R$ 18,00** |

O faturamento é R$ 132,00. O valor entregue em dinheiro precisa ser distinguido do valor efetivamente apropriado.

## 10.2. `payment`

- Comanda.
- Tenant.
- Forma de pagamento.
- Valor apropriado.
- Valor recebido.
- Troco.
- Status.
- Responsável.
- Momento da operação.
- Identificador de idempotência.
- Origem manual ou integração futura.

### Formas iniciais

- `CASH`
- `PIX`
- `CREDIT_CARD`
- `DEBIT_CARD`

### Estados previstos

- `PENDING`
- `CONFIRMED`
- `VOIDED`
- `REFUNDED`

No MVP manual, o registro nasce confirmado. Os demais estados devem ser implementados conforme os fluxos forem incorporados.

## 10.3. Regras críticas

- Apenas dinheiro permite troco.
- Nenhum valor apropriado pode superar o saldo.
- Fechamento automático na mesma transação que confirma a quitação.
- Taxa de serviço congelada no primeiro pagamento.
- Item pendente de cancelamento impede pagamento.
- Alteração posterior de valores exige fluxo de correção autorizado.
- Pagamentos confirmados nunca são apagados fisicamente.

## 10.4. Divisão por pessoas

Dividir R$ 100,00 entre três pessoas:

| Pessoa | Valor |
|---|---:|
| 1 | R$ 33,34 |
| 2 | R$ 33,33 |
| 3 | R$ 33,33 |

O algoritmo deve distribuir os centavos restantes deterministicamente.

Sugiro que o MVP tenha apenas uma **calculadora de divisão**. Criar subcomandas por pessoa, identificar consumidores e dividir itens individualmente constitui uma funcionalidade maior.

## 10.5. Evolução futura

Manter a confirmação de pagamento desacoplada do provedor.

```text
Billing
├── PaymentService
├── SettlementPolicy
└── PaymentProvider
    ├── Manual
    ├── Pix futuro
    └── TEF futuro
```

Implementaria apenas o fluxo manual agora. A integração futura deverá tratar confirmações assíncronas, reconciliação e idempotência de webhooks.

---

# 11. Tempo real — SSE vs. WebSocket

## 11.1. Comparação

| Critério | SSE | WebSocket |
|---|---|---|
| Comunicação | Servidor → Cliente | Bidirecional |
| Envio de comandos | REST | Canal próprio ou REST |
| Reconexão | Suporte nativo do EventSource | Implementação adicional |
| Complexidade | Menor | Maior |
| Spring Boot | `SseEmitter` | WebSocket/STOMP |
| Necessidade do produto | Atende | Atende |
| Infraestrutura | Stream HTTP persistente | Conexão bidirecional persistente |

**Recomendação: SSE + REST.**

O garçom envia pedidos por REST. A cozinha recebe eventos. Quando altera um status, executa uma nova operação REST.

Não identifico uma necessidade inicial de um protocolo bidirecional permanente.

## 11.2. Eventos

| Evento | Consumidores |
|---|---|
| `TABLE_OPENED` | Salão e caixa |
| `ORDER_BATCH_SENT` | Cozinha e caixa |
| `ITEM_STARTED` | Salão e caixa |
| `ITEM_READY` | Salão |
| `TABLE_TRANSFERRED` | Cozinha, salão e caixa |
| `CANCELLATION_REQUESTED` | Cozinha e gerência |
| `CANCELLATION_RESOLVED` | Cozinha, salão e caixa |
| `CHECK_REQUESTED` | Caixa |
| `PAYMENT_CONFIRMED` | Caixa e salão autorizado |
| `ORDER_CLOSED` | Salão e caixa |

Eventos devem conter somente os dados necessários para cada perfil.

## 11.3. Confiabilidade

```mermaid
sequenceDiagram
    participant W as Garçom
    participant API as Spring Boot
    participant DB as PostgreSQL
    participant E as Publicador
    participant K as KDS

    W->>API: Enviar lote + chave
    API->>DB: Gravar itens, auditoria e outbox
    DB-->>API: Commit
    API-->>W: Pedido confirmado
    E->>DB: Buscar eventos pendentes
    E-->>K: SSE com identificação do evento
    K->>API: Sincronizar fila quando necessário
    API-->>K: Estado atualizado
```

Recomendo uma outbox transacional enxuta no PostgreSQL.

Isso evita perder a intenção de publicação se a aplicação cair imediatamente após gravar um pedido.

O consumidor precisa tolerar eventos duplicados e conseguir recuperar o estado atual pelo endpoint de consulta.

### Comportamento esperado do KDS

- Carregar a fila atual ao abrir.
- Manter stream ativo.
- Identificar desconexões.
- Reconectar automaticamente.
- Reconciliar a fila após reconexão.
- Deduplicar eventos.
- Sinalizar conexão indisponível.
- Possuir polling de contingência.
- Disponibilizar ativação explícita do alerta sonoro.

### Atenção ao BFF existente

O Teacher Hub possui um proxy que consome respostas JSON e utiliza timeout de 12 segundos.

Esse código precisa de uma rota específica para SSE que preserve o stream, a autenticação, a reconexão e o isolamento.

Antes de fechar o deploy, faria uma prova de conceito validando:

- Persistência da conexão.
- Buffering do proxy.
- Limites de duração da hospedagem.
- Reconexão.
- Expiração da sessão.
- Desativação de funcionário durante uma conexão aberta.

Caso o BFF hospedado na Vercel não ofereça desempenho adequado nesse cenário, a alternativa será servir o canal de eventos por uma infraestrutura persistente com autenticação apropriada.

Começaria com uma réplica da API. Múltiplas réplicas exigirão distribuição dos eventos entre instâncias.

---

# 12. RBAC e organização das telas

## 12.1. Matriz de permissões proposta

| Operação | ADMIN | OWNER | MANAGER | WAITER | CASHIER | KITCHEN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|
| Gerenciar tenants | ✅ | — | — | — | — | — |
| Criar proprietário | ✅ | — | — | — | — | — |
| Configurar loja | — | ✅ | ✅ | — | — | — |
| Gerenciar equipe | — | ✅ | ✅* | — | — | — |
| Gerenciar cardápio | — | ✅ | ✅ | — | — | — |
| Gerenciar mesas | — | ✅ | ✅ | — | — | — |
| Abrir comanda | — | ✅ | ✅ | ✅ | — | — |
| Lançar pedidos | — | ✅ | ✅ | ✅ | — | — |
| Transferir mesa | — | ✅ | ✅ | ✅ | — | — |
| Solicitar cancelamento | — | ✅ | ✅ | ✅ | — | — |
| Aprovar cancelamento | — | ✅ | ✅ | — | — | — |
| Operar KDS | — | ✅ | ✅ | — | — | ✅ |
| Solicitar conta | — | ✅ | ✅ | ✅ | ✅ | — |
| Registrar pagamento | — | ✅ | ✅ | ⚙️ | ✅ | — |
| Dashboard financeiro | — | ✅ | ✅ | — | — | — |

⚙️ Conforme `allowWaiterCloseOrder`.

\* Recomendo restringir o gerente ao gerenciamento de funcionários operacionais, reservando ao OWNER a criação de outros gerentes e mudanças de privilégios sensíveis. Essa é uma decisão pendente de aprovação.

As permissões devem ser aplicadas no backend. O frontend utiliza essas mesmas capacidades para orientar a navegação.

## 12.2. Rotas propostas

| Rota | Tela |
|---|---|
| `/login` | Autenticação |
| `/alterar-senha` | Primeiro acesso |
| `/admin` | Resumo da plataforma |
| `/admin/empresas` | Gestão de unidades |
| `/gestao` | Dashboard |
| `/gestao/configuracoes` | Configurações da loja |
| `/gestao/equipe` | Funcionários |
| `/gestao/cardapio` | Produtos e categorias |
| `/gestao/mesas` | Cadastro físico |
| `/gestao/cancelamentos` | Aprovações |
| `/gestao/historico` | Histórico de comandas |
| `/salao` | Mapa de mesas |
| `/salao/comandas/[id]` | Consumo |
| `/salao/comandas/[id]/pedido` | Montagem de pedido |
| `/salao/comandas/[id]/conta` | Prévia da conta |
| `/cozinha` | KDS |
| `/caixa` | Mesas e comandas ativas |
| `/caixa/comandas/[id]` | Recebimento |

## 12.3. Experiência por dispositivo

### Garçom — Mobile First

```text
┌──────────────────────────┐
│ Pizzaria         João  ● │
│                          │
│ Todas  Livres  Ocupadas  │
│                          │
│ ┌──────┐ ┌──────┐ ┌────┐│
│ │  01  │ │  02  │ │ 03 ││
│ │Livre │ │Ocup. │ │Conta││
│ └──────┘ └──────┘ └────┘│
│                          │
│ ┌──────┐ ┌──────┐ ┌────┐│
│ │  04  │ │  05  │ │ 06 ││
│ └──────┘ └──────┘ └────┘│
│                          │
│  Mesas   Prontos  Perfil │
└──────────────────────────┘
```

Prioridades:

- Ações principais próximas ao polegar.
- Categorias de acesso rápido.
- Carrinho persistente durante a montagem.
- Botão de envio fixo.
- Feedback inequívoco de envio confirmado.
- Pouca digitação.
- Estado de conexão visível.
- Recuperação de rascunho após falha.

### Cozinha — KDS

```text
┌─────────────────────────────────────────────────────┐
│ TODOS     COZINHA     BAR              Conectado ● │
├────────────────┬────────────────┬───────────────────┤
│ MESA 07        │ MESA 12        │ MESA 03           │
│ 08:32          │ 05:10          │ 02:41             │
│                │                │                   │
│ 1x PIZZA G     │ 2x X-BACON    │ 1x BATATA         │
│ ½ CALABRESA    │                │                   │
│ ½ PORTUGUESA   │ SEM CEBOLA     │ CANCELAMENTO      │
│ + CATUPIRY     │                │ SOLICITADO        │
│                │                │                   │
│ [INICIAR]      │ [PRONTO]       │ [AGUARDANDO]      │
└────────────────┴────────────────┴───────────────────┘
```

- Alto contraste.
- Tipografia grande.
- Ordenação por tempo.
- Alertas visuais e sonoros.
- Cancelamentos com prioridade.
- Informação por texto e ícone, além das cores.

### Caixa — Desktop e tablet

Visão dividida em três regiões:

1. Mesas e comandas.
2. Detalhamento do consumo.
3. Liquidação, taxa, divisão e pagamentos.

Evitaria uma sequência extensa de modais para receber pagamentos.

---

# 13. Dashboard financeiro

## 13.1. Indicadores

- Vendas brutas.
- Taxa de serviço.
- Total recebido.
- Quantidade de comandas fechadas.
- Ticket médio.
- Vendas por forma de pagamento.
- Produtos mais vendidos.
- Sabores mais vendidos.
- Quantidade e valor de cancelamentos.
- Histórico de comandas.

Períodos:

- Dia.
- Semana.
- Mês.
- Ano.
- Intervalo personalizado, posteriormente.

## 13.2. Regra fundamental de competência

Precisamos distinguir duas métricas.

| Métrica | Referência temporal |
|---|---|
| Venda concluída | Momento de fechamento da comanda |
| Recebimento | Momento de confirmação do pagamento |

Uma comanda pode receber um pagamento às 23h58 e ser encerrada às 00h10.

O relatório precisa apresentar esses conceitos de maneira explícita para permitir conciliação.

Também recomendo trabalhar com **dia operacional configurável**. Uma pizzaria que encerra às 02h pode querer contabilizar as vendas da madrugada no movimento da noite anterior.

## 13.3. Performance

Índices iniciais orientados às consultas:

| Entidade | Índice sugerido |
|---|---|
| Comandas | Tenant + status + abertura |
| Comandas fechadas | Tenant + fechamento |
| Itens KDS | Tenant + destino + status + envio |
| Pagamentos | Tenant + confirmação + forma |
| Cancelamentos | Tenant + status + criação |
| Auditoria | Tenant + entidade + data |

Recomendo projeções específicas para leitura e agregações executadas pelo PostgreSQL.

Evitar:

- Carregar todas as comandas para somar em Java.
- Uma consulta adicional para cada mesa.
- Uma consulta adicional para cada item do KDS.
- Juntar diretamente itens e pagamentos antes de agregar, multiplicando os valores.

O mapa de mesas deve exigir uma quantidade constante de consultas, independentemente da quantidade de mesas. O processamento e a transferência ainda serão proporcionais ao número de resultados.

---

# 14. Auditoria

Criaria uma estrutura transversal de auditoria append-only.

### `audit_event`

- Identificador.
- Tenant, quando operacional.
- Usuário responsável.
- Perfil no momento da ação.
- Tipo da ação.
- Entidade afetada.
- Identificador da entidade.
- Dados anteriores e posteriores relevantes.
- Motivo.
- Data e hora.
- Identificador de correlação.

Eventos essenciais:

- Criação e desativação de usuários.
- Mudanças de permissões.
- Alterações de preços.
- Abertura de comanda.
- Envio de pedido.
- Transferência.
- Solicitação e resolução de cancelamento.
- Pagamento.
- Estorno.
- Fechamento.

A auditoria deve ser registrada na mesma transação da ação correspondente e preservar apenas informações necessárias, sem credenciais ou tokens.

---

# 15. Lacunas e decisões de negócio

Aqui estão os principais pontos que considero necessários para fechar a especificação.

## 15.1. Operação do salão

| Questão | Recomendação para o MVP |
|---|---|
| Dois grupos na mesma mesa? | Uma comanda ativa por mesa |
| Unir duas mesas ocupadas? | Fora do MVP |
| Dividir uma comanda em duas? | Fora do MVP |
| Transferir parte dos itens? | Fora do MVP |
| Outro garçom pode atender a mesa? | Sim, registrando cada autor |
| Transferir durante fechamento? | Bloquear |
| Mesa aberta sem consumo? | Permitir encerramento auditado |
| Desativar mesa ocupada? | Bloquear |
| Voltar a pedir após solicitar conta? | Permitir antes de pagamentos |
| Rascunho reserva a mesa? | Somente a abertura confirmada reserva |

## 15.2. Cozinha e cancelamentos

| Questão | Recomendação |
|---|---|
| Item já pronto pode ser cancelado? | Sim, com aprovação e motivo |
| Item entregue pode ser cancelado? | Apenas correção gerencial excepcional |
| Cancelar 1 de 3 unidades? | Suportar cancelamento parcial |
| Gerente pode aprovar a própria solicitação? | Evitar, com exceção auditada para OWNER |
| Cancelamento rejeitado? | Retomar estado anterior |
| Garçom pode editar pedido enviado? | Cancelar e lançar novamente |
| Bar precisa de usuário próprio? | Utilizar KITCHEN com filtro |
| Cozinha pode visualizar preços? | Não há necessidade |
| Comanda pode fechar com item em preparo? | Bloquear por padrão e avaliar exceção |

**Cancelamento parcial merece atenção especial.** Uma linha com três refrigerantes precisa permitir o cancelamento de apenas uma unidade sem perder o histórico original ou alterar retroativamente o preço.

## 15.3. Pizzas

| Questão | Recomendação |
|---|---|
| Misturar sabores doces e salgados? | Configuração de compatibilidade |
| Misturar tradicionais e premium? | Permitir conforme grupo |
| Adicional aplicado somente a metade? | Fora do MVP |
| Frações diferentes, como 2/3 e 1/3? | Fora do MVP |
| Borda com preço por tamanho? | Suportar |
| Remover ingrediente altera preço? | Apenas observação no MVP |
| Produto esgotado durante atendimento? | Bloquear novos envios |
| Produto desativado já vendido? | Preservar snapshot |

## 15.4. Financeiro

| Questão | Recomendação |
|---|---|
| Desconto manual? | Fora do primeiro piloto |
| Cortesia? | Fluxo gerencial futuro |
| Reabrir comanda fechada? | Evitar, utilizar correção auditada |
| Pagamento registrado incorretamente? | Estorno manual autorizado |
| Cancelar após pagamento parcial? | Exigir correção financeira prévia |
| Alterar taxa após pagamento? | Bloquear |
| Troco em Pix ou cartão? | Não permitir |
| Garçom pode receber qualquer mesa? | Definir escopo da permissão |
| Taxa entra no faturamento de produtos? | Exibir separadamente |

## 15.5. Lacuna relevante — controle de caixa

Existe uma diferença entre **receber uma comanda** e **gerenciar o caixa da loja**.

O escopo apresentado cobre o primeiro, mas ainda não define:

- Abertura de turno.
- Fundo de troco.
- Sangrias.
- Suprimentos.
- Fechamento de caixa.
- Conferência de dinheiro.
- Divergências.
- Responsável pelo turno.

Não incluiria um módulo financeiro completo no primeiro MVP. Entretanto, validaria com a pizzaria se a conferência de caixa é indispensável para substituir o processo atual.

Essa resposta pode alterar a prioridade das entregas.

## 15.6. Lacuna crítica — internet indisponível

O sistema proposto depende de conectividade entre os dispositivos e o servidor.

Para o MVP:

- Rascunho local recuperável.
- Reenvio idempotente.
- Indicador de desconexão.
- Reconexão e ressincronização.
- Nenhum pedido exibido como enviado sem confirmação.
- Nenhum pagamento confirmado exclusivamente no dispositivo.

Operação totalmente offline exigiria uma arquitetura adicional de sincronização ou servidor local.

**Essa é uma decisão de produto que precisa ser validada com a pizzaria antes do piloto.**

---

# 16. Plano de execução em Vertical Slices

Minha proposta é antecipar o primeiro fluxo completo de atendimento e evoluir a complexidade sobre uma base funcional.

## Visão geral

| Slice | Entrega | Prioridade |
|---|---|---|
| CD-001 | Fundação técnica e autenticação | P0 |
| CD-002 | Administração e isolamento de unidades | P0 |
| CD-003 | Configuração operacional da loja | P0 |
| CD-004 | Primeiro atendimento ponta a ponta | P0 |
| CD-005 | KDS em tempo real | P0 |
| CD-006 | Pizzas e produtos configuráveis | P0 |
| CD-007 | Pagamentos completos | P0 |
| CD-008 | Cancelamentos e transferências | P0 |
| CD-009 | Dashboard e histórico | P1 |
| CD-010 | Robustez e piloto operacional | P0 |
| CD-011 | Evolução comercial | P2 |

## CD-001 — Fundação técnica

**Objetivo:** conseguir executar o sistema e autenticar um usuário.

Entregas:

- Estrutura dos projetos.
- Docker Compose.
- PostgreSQL.
- Flyway.
- Script PowerShell.
- JWT e BFF.
- Login, logout e troca de senha.
- Tratamento de erros.
- CI inicial.
- Componentes fundamentais.

**Aceite:** ambiente configurável do zero e usuário autenticado com acesso restrito por perfil.

## CD-002 — Administração de unidades

**Objetivo:** cadastrar restaurantes independentes.

Entregas:

- ADMIN.
- Cadastro de tenant.
- Criação do OWNER inicial.
- Ativação e desativação.
- Resumo de unidades.
- Isolamento por tenant.
- Testes cruzados entre lojas.

**Aceite:** duas pizzarias conseguem operar com dados isolados, e o administrador global não acessa o salão.

## CD-003 — Configuração operacional

**Objetivo:** deixar uma unidade pronta para atendimento.

Entregas:

- Dados e configurações da loja.
- Equipe.
- Mesas.
- Categorias.
- Produtos simples.
- Variações.
- Destinos de preparo.

**Aceite:** proprietário consegue configurar uma loja sem intervenção técnica.

## CD-004 — Primeiro atendimento ponta a ponta

**Objetivo:** validar o núcleo do produto o mais cedo possível.

```text
Garçom abre mesa
        ↓
Adiciona bebida e lanche
        ↓
Envia pedido
        ↓
Cozinha visualiza
        ↓
Marca como pronto
        ↓
Caixa registra pagamento simples
        ↓
Mesa liberada
```

Entregas:

- Mapa de mesas mobile.
- Abertura de comanda.
- Carrinho.
- Envio idempotente.
- Snapshot.
- KDS básico com atualização periódica.
- Pagamento único.
- Fechamento automático.

**Primeiro marco demonstrável ao estabelecimento.**

## CD-005 — Tempo real

- Prova de conceito do deploy SSE.
- Outbox.
- Eventos de cozinha, salão e caixa.
- Alerta sonoro.
- Filtros por destino.
- Reconexão.
- Recuperação de fila.
- Testes de desconexão.

**Aceite:** três dispositivos conseguem acompanhar o mesmo atendimento sem atualização manual.

## CD-006 — Pizzas

- Tamanhos.
- Sabores.
- Compatibilidade.
- Preços por tamanho.
- Bordas.
- Adicionais.
- Maior valor e média.
- Montagem mobile.
- Snapshot completo.
- Exibição especializada no KDS.

**Aceite:** a pizzaria consegue cadastrar e vender suas combinações reais.

## CD-007 — Caixa completo

- Solicitação de conta.
- Taxa opcional.
- Divisão igualitária.
- Pagamentos parciais.
- Múltiplas formas.
- Troco.
- Permissão de fechamento do garçom.
- Correção de pagamento autorizada antes da liquidação.
- Testes concorrentes.

**Aceite:** nenhuma combinação válida de pagamentos permite cobrança duplicada ou fechamento com saldo pendente.

## CD-008 — Exceções operacionais

- Transferência de mesa.
- Cancelamento integral e parcial de itens.
- Aprovação e rejeição.
- Pausa no KDS.
- Retomada de consumo.
- Histórico de decisões.
- Auditoria.

**Aceite:** erros operacionais comuns podem ser resolvidos sem alteração manual no banco.

## CD-009 — Gestão e indicadores

- Dashboard.
- Resumos por período.
- Formas de pagamento.
- Ticket médio.
- Produtos mais vendidos.
- Histórico paginado.
- Cancelamentos.
- Conciliação entre vendas e recebimentos.

## CD-010 — Preparação do piloto

- Testes de carga e concorrência.
- Testes em celulares reais.
- Validação em tablet e monitor.
- Wi-Fi instável.
- Recuperação após reinício.
- Backup e teste de restauração.
- Observabilidade.
- Revisão de isolamento.
- Simulação de um turno completo.
- Homologação com funcionários.

**Marco de liberação para operação real.**

## CD-011 — Backlog posterior

- Controle de turno de caixa.
- Impressão térmica.
- Integração Pix.
- TEF.
- Integração fiscal.
- Estoque e ficha técnica.
- Combos.
- Promoções.
- QR Code nas mesas.
- Autoatendimento.
- Delivery e retirada.
- Múltiplas unidades por proprietário.
- Assinaturas SaaS.

---

# 17. Estratégia de testes

Cada slice deverá incluir testes proporcionais ao risco da funcionalidade.

| Camada | Cobertura |
|---|---|
| Unitários | Precificação, arredondamento, estados e permissões |
| Integração PostgreSQL | Constraints, locks e isolamento |
| API | Autorização, validação e contratos |
| Componentes | Carrinho, pizza, modais e pagamentos |
| E2E | Fluxos completos por perfil |
| Concorrência | Operações simultâneas e repetidas |
| Resiliência | Queda de conexão, reconexão e retries |

Utilizaria Testcontainers com PostgreSQL real nos testes de integração que dependem de comportamento específico do banco.

### Cenários críticos obrigatórios

| Cenário | Resultado esperado |
|---|---|
| 20 tentativas de abertura da mesma mesa | Uma comanda |
| 10 envios com a mesma chave | Um lote |
| Dois caixas tentando quitar o mesmo saldo | Uma liquidação válida |
| Cancelamento e preparo simultâneos | Estado consistente |
| Transferência para mesa ocupada | Operação rejeitada integralmente |
| Alteração de preço após envio | Snapshot preservado |
| Consulta de outro tenant | Acesso bloqueado |
| ADMIN tentando operar mesa | Acesso bloqueado |
| Desconexão do KDS | Fila recuperada |
| Divisão de R$ 100 por três | Total exato de R$ 100 |
| Evento repetido | Nenhum pedido duplicado |

---

# 18. Decisões que precisamos fechar antes das specs

Estas são as perguntas que eu levaria para a primeira reunião de arquitetura e produto, em ordem de impacto.

| # | Decisão | Minha recomendação |
|---|---|---|
| 1 | A pizzaria precisa funcionar sem internet? | Online com recuperação de falhas no MVP |
| 2 | Um proprietário administrará várias unidades? | Uma unidade por conta inicialmente |
| 3 | Haverá mais de uma comanda por mesa? | Não |
| 4 | Qualquer garçom pode atender qualquer mesa? | Sim |
| 5 | MANAGER pode cadastrar outros gerentes? | Somente OWNER |
| 6 | Haverá venda direta no balcão, sem mesa? | Validar antes da modelagem definitiva |
| 7 | Permitir cancelamento de item entregue? | Exceção gerencial auditada |
| 8 | Haverá controle de abertura e fechamento do caixa? | Validar necessidade para o piloto |
| 9 | Pizza permite misturar sabores doces e salgados? | Grupos de compatibilidade |
| 10 | Adicionais podem ser aplicados a uma fração? | Adiar |
| 11 | Qual o horário de encerramento do dia operacional? | Configurável por unidade |
| 12 | Precisamos imprimir pedidos ou pré-contas? | Validar equipamentos do estabelecimento |
| 13 | É necessário desconto ou cortesia no lançamento? | Adiar até definir autorização e auditoria |
| 14 | Pode fechar conta com pedido ainda em preparo? | Bloquear por padrão |
| 15 | Funcionários utilizarão contas individuais? | Sim, inclusive para rastreabilidade |

A venda de balcão merece atenção especial. Uma lanchonete pode ter uma parcela significativa dos pedidos sem associação a uma mesa. Se esse for o caso, devemos introduzir o conceito de tipo de atendimento desde a modelagem inicial.

---

# 19. Estrutura futura da documentação

Após a revisão conjunta, sugiro consolidarmos as decisões nos seguintes documentos, antes da implementação.

```text
docs/
├── 01-visao-do-produto.md
├── 02-arquitetura.md
├── 03-modelagem-de-dominio.md
├── 04-modelagem-de-dados.md
├── 05-regras-de-negocio.md
├── 06-maquinas-de-estado.md
├── 07-seguranca-e-multi-tenancy.md
├── 08-contratos-de-api.md
├── 09-tempo-real.md
├── 10-experiencia-e-interfaces.md
├── 11-estrategia-de-testes.md
├── 12-infraestrutura.md
├── decisions/
│   └── ADRs
└── slices/
    ├── CD-001/
    ├── CD-002/
    └── ...
```

Cada slice deverá possuir escopo, dependências, regras aplicáveis, critérios de aceite, cenários de teste e definição de conclusão.

---

# Parecer final de arquitetura

A stack escolhida é adequada para o produto, e o `english-teacher-hub` oferece uma base reutilizável especialmente em autenticação, BFF, infraestrutura e convenções de desenvolvimento.

Minha proposta consolidada é:

| Área | Decisão recomendada |
|---|---|
| Backend | Java 21 + Spring Boot 4 |
| Frontend | Next.js 16 + TypeScript + Tailwind 4 |
| Banco | PostgreSQL 17 |
| Arquitetura | Monólito modular por domínio |
| Multi-tenancy | Shared schema + tenant_id + FKs compostas |
| Autenticação | JWT + BFF + revogação por versão |
| Tempo real | SSE + REST + outbox |
| Concorrência | Constraints + locks granulares + revisão |
| Financeiro | Snapshot imutável + pagamentos independentes |
| Auditoria | Histórico append-only |
| Entrega | Vertical slices com fluxo completo antecipado |

**O principal objetivo do primeiro MVP deve ser conseguir realizar um atendimento completo, confiável e rastreável em três dispositivos simultâneos, desde a abertura da mesa até a quitação da conta.**

As decisões sobre operação offline, vendas de balcão, controle de caixa e múltiplas unidades são as que mais podem alterar a arquitetura apresentada. Eu as resolveria antes de congelar o modelo de dados.

Esta análise permanece exclusivamente como proposta para revisão. Nenhum código de aplicação, migration, arquivo de especificação ou documentação foi gerado no repositório.
# Prompt de revisão externa — CD-001

Atue como arquiteto de software sênior e Tech Lead. Avalie em pt-BR se a especificação CD-001 está pronta para implementação. Use apenas o material abaixo. Ele reúne, em ordem, AGENTS.md, ARCHITECTURE.md, DOMAIN_AND_RULES.md, SLICES.md e CD-001.md. A cópia de AGENTS.md antecede a organização dos arquivos de revisão em docs/reviews/. Os links relativos foram preservados.

1. Compare a especificação com os limites do roadmap. Identifique contradições, dependências ausentes e requisitos antecipados de outros slices. Não gere código nem migrations.
2. Revise o isolamento de unidades, o ADMIN sem loja, a troca obrigatória de senha, a revogação por auth_version, o BFF e a inicialização do primeiro ADMIN. Procure falhas de consistência e cenários de concorrência.
3. Avalie os custos e benefícios de e-mail único global, logout em todos os dispositivos e novo login após troca de senha. Indique quais decisões precisam de confirmação.
4. Confira se os dez critérios são observáveis e suficientes. Sugira testes para lacunas concretas. Respeite o monólito de réplica única e o SSE direto por ticket sem outbox. Considere funcionalidades futuras apenas quando afetarem a fundação.

Comece com um parecer de prontidão. Para cada achado, informe gravidade, documento e seção, cenário, impacto, correção mínima e como verificar. Separe bloqueios do CD-001 de sugestões futuras. Diferencie fatos de hipóteses e não presuma que testes já foram executados. Termine com uma lista curta de decisões para devolver à equipe.

---

# Comanda Digital

Sistema web para atendimento em restaurantes. Cada unidade é um tenant. A proposta v1 na raiz é material histórico. Para decisões vigentes, consulte [arquitetura](docs/ARCHITECTURE.md), [domínio](docs/DOMAIN_AND_RULES.md) e [roadmap](docs/SLICES.md).

## Limites de trabalho

- A etapa atual cobre documentação e revisão da [especificação CD-001](docs/slices/CD-001.md). Aguarde autorização para implementar. Não criar código de aplicação, migrations, scaffolding, ADRs ou specs futuras nesta etapa.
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

- Índice único parcial por `(tenant_id, table_id)` para TABLE em OPEN ou CLOSING. Abrir sob lock da mesa. Transferir com locks das mesas em ordem de ID, depois da comanda, revalidando origem e destino. Confirmar mudança, histórico e auditoria juntos.
- Serializar envio, cancelamento e pagamento por comanda, nunca por restaurante. Quando aplicável, adquirir primeiro o turno, depois a comanda e por fim os itens em ordem estável. Fechar turno sob o mesmo lock dos recebimentos. Usar revisão e transição condicional para preparo e edição de cadastro. Conflito de estado retorna 409.
- Uma `Idempotency-Key` por intenção de envio, transferência, decisão ou pagamento. BFF preserva a chave. Unicidade por tenant, autor, operação e chave. Incluir alvo e conteúdo na impressão digital da requisição. Reservar chave e persistir resultado com a operação na mesma transação. Repetição autorizada idêntica retorna o resultado original, conteúdo diferente retorna 409, rollback permite repetir. Revalidar autorização antes do replay.
- Buscar preços em lote, montar projeções de mesas e fila sem N+1 e paginar históricos. Indexar por tenant e filtros de estado/data. Agregar pagamentos e itens separadamente antes de combinar totais.

## Execução e deploy

Localmente, `iniciar.ps1` prepara API e PostgreSQL via Docker Compose e inicia Next.js pelo npm. Em produção, frontend e BFF na Vercel, API em contêiner no Railway e PostgreSQL em rede privada. Apenas o stream longo vai diretamente do navegador à API. Validar CORS, expiração, buffering e reconexão no ambiente real antes do piloto. Segredos por ambiente. CI executa testes e builds antes de qualquer publicação.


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

## Cardápio e precificação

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


# Roadmap de entregas verticais

Cada etapa inclui UI, API, persistência e testes aplicáveis ao fluxo. Detalhar apenas o próximo slice autorizado. Consultar [arquitetura](ARCHITECTURE.md) e [regras](DOMAIN_AND_RULES.md).

| Slice | Resultado verificável |
| --- | --- |
| [CD-001](slices/CD-001.md) | Ambiente local e CI. Entrar, trocar senha inicial, acessar área protegida e sair com sessão revogada |
| CD-002 | ADMIN cadastra unidade e OWNER, acompanha resumo e desativa unidade. Duas lojas operam isoladas |
| CD-003 | OWNER configura loja, equipe, mesas e produtos simples. MANAGER administra a equipe operacional com restrições |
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


# CD-001 — Fundação e sessão autenticada

**Estado** — especificação para revisão. A implementação depende de autorização posterior.

**Resultado** — a partir de um clone limpo, iniciar o ambiente, entrar com conta individual, trocar a senha temporária, consultar a própria identidade em área protegida e sair. Demonstrar que sessão revogada e acesso indevido são recusados pelo backend.

## Entregas previstas

1. **Ambiente**. Diretórios separados para backend e frontend conforme [AGENTS.md](../../AGENTS.md). Maven Wrapper, lockfile npm, exemplos de ambiente sem segredos, Dockerfile multi-stage sem root e Compose para API e PostgreSQL 17 com volume e healthchecks. `iniciar.ps1` verifica Docker e configuração, aguarda banco e API saudáveis e inicia Next.js via npm. Oferecer `-SomenteBackend`. Falhar com diagnóstico em pt-BR se faltar variável ou serviço. Reiniciar sem recriar contas nem perder dados.
2. **Base persistente mínima**. Na implementação futura, Flyway inicia apenas identidade e vínculo de unidade. Hibernate valida o schema. Sem migrations nesta etapa documental.
3. **Identidade**. Spring Security com negação por padrão, BCrypt, JWT assinado com expiração e versão de autenticação. BFF Next.js com cookie protegido e validação de origem. Testar os seis perfis sem implementar seus fluxos comerciais.
4. **Interface**. `/login`, `/alterar-senha` e `/inicio` como destino protegido provisório comum. Exibir nome, papel, unidade quando aplicável e ação de saída. Componentes mínimos de formulário, senha, botão com estado de envio, erro por campo e feedback acessível. Teclado, foco visível e tela estreita. Sem painel fictício por perfil.
5. **Qualidade**. CI para build e testes Java, PostgreSQL real, lint, tipos, testes de componentes, build Next.js e jornada Playwright. Sem deploy automático.

## Dados mínimos e provisionamento

| Registro | Campos e invariantes |
| --- | --- |
| `tenant` | `id` UUID, `name` e `active`. Apenas o necessário para autenticação e isolamento inicial |
| `user_account` | `id` UUID, `tenant_id`, `name`, `email`, `password_hash`, `role`, `active`, `must_change_password` e `auth_version` não negativa |

Papéis aceitos ADMIN, OWNER, MANAGER, WAITER, CASHIER e KITCHEN. Restrição no banco exige ADMIN sem unidade e todos os demais com FK obrigatória para uma unidade. Proposta para login sem seletor de loja é e-mail único global ignorando caixa, com espaços externos removidos. Nenhum cadastro público.

Primeiro ADMIN por provisionamento explícito e idempotente com credenciais externas, senha temporária e troca obrigatória. Não redefinir silenciosamente uma conta existente. Em teste, preparar duas unidades, contas operacionais, uma inativa e uma unidade desativada. Fixtures restritas a teste. CD-002 assume cadastro real de unidades e proprietários.

## Contrato de sessão

O navegador chama `/api` seguido do caminho abaixo. O BFF encaminha somente os pares de método e caminho permitidos. O healthcheck é direto na API para a infraestrutura.

| Método e caminho Spring | Entrada e sucesso | Acesso |
| --- | --- | --- |
| GET `/health` | 200 se pronto, 503 se indisponível, sem detalhes internos | Público |
| POST `/auth/login` | `email`, `password`. 200 com identidade e cookie emitido pelo BFF | Público com validação de origem |
| GET `/auth/me` | 200 com identidade atual | Autenticado |
| POST `/auth/change-password` | `currentPassword`, `newPassword`. 204, limpar cookie e voltar ao login | Autenticado, inclusive em troca obrigatória |
| POST `/auth/logout` | 204, invalidar versão da conta e limpar cookie | Sessão atual. Remover também cookie local vencido |

Identidade pública da sessão contém `id`, `name`, `email`, `role`, `tenantId` e `mustChangePassword`. ADMIN recebe `tenantId` nulo. Login entrega o JWT apenas ao BFF, que o remove da resposta pública. Cookie de sessão HttpOnly, SameSite=Lax, Path=/ e Secure em produção, validade limitada à do token. Respostas privadas sem cache. Nenhum token em URL, armazenamento web ou logs.

- BFF confere origem exata em todas as mutações, inclusive login e logout. Recusar origem ausente ou divergente. Não propagar Authorization ou escopo arbitrário enviado pelo navegador. Spring valida o Bearer e consulta identidade atual em toda requisição protegida.
- Credenciais inválidas, conta ou unidade inativa retornam a mesma mensagem genérica. Validar assinatura, expiração, papel, vínculo e versão. Redirecionar sessão inválida a `/login` sem ciclo.
- Enquanto `mustChangePassword` estiver ativo, permitir na sessão apenas consulta da identidade, troca e saída. Redirecionar a navegação protegida para `/alterar-senha`. Conferir senha atual, validar nova senha e rejeitar reutilização da atual. Proposta inicial de mínimo de 8 caracteres, respeitando o limite em bytes do BCrypt sem truncamento.
- Troca bem-sucedida grava novo hash, remove a pendência e incrementa `auth_version` atomicamente. Exigir novo login. Para este slice, logout incrementa a versão e encerra todas as sessões da conta. Se o backend não confirmar a revogação, limpar o cookie local e informar a limitação. Sem refresh token.
- DTOs validados e erros centralizados com `codigo` em inglês, `mensagem` em pt-BR e `campos` opcional. Exemplos HTTP 400 VALIDATION_ERROR, 401 INVALID_CREDENTIALS ou INVALID_SESSION, 403 PASSWORD_CHANGE_REQUIRED ou INVALID_ORIGIN. Não expor hash, stack trace, JWT ou existência de e-mail.

## Critérios de aceite

| ID | Cenário e resultado observável | Verificação |
| --- | --- | --- |
| 01 | Clone limpo com configuração válida sobe via script. Reinício preserva dados e não duplica ADMIN. Ausência de segredo obrigatório impede partida com diagnóstico seguro | Smoke local |
| 02 | Banco vazio recebe a base mínima, reinício não reaplica versões e Hibernate valida. ADMIN com tenant e funcionário sem tenant são recusados | Integração PostgreSQL |
| 03 | Login válido retorna somente identidade ao navegador. Cookie tem os atributos previstos. Recarregar `/inicio` mantém sessão válida | API e Playwright |
| 04 | Senha incorreta, conta inexistente, usuário inativo e unidade desativada produzem 401 genérico. Token adulterado, vencido ou com versão antiga não autentica | Integração |
| 05 | Primeiro acesso força troca. URL direta não contorna a pendência. Senha atual incorreta e nova inválida preservam hash e versão | API e Playwright |
| 06 | Após troca, token anterior e senha antiga falham. Nova senha permite entrar em `/inicio`. Sair invalida também o token de outra sessão da conta | Integração e Playwright |
| 07 | Cada perfil recebe somente sua identidade. ADMIN não herda vínculo de loja. Tentativa de escolher outra unidade no cliente não muda a identidade. Rota não autorizada é negada | Integração com duas unidades e recurso protegido exclusivo de teste |
| 08 | BFF bloqueia origem inválida, método e caminho fora da lista. Sem cookie não há acesso privado. Respostas e logs não revelam credenciais | Testes de contrato |
| 09 | Formulários em pt-BR exibem erros, impedem envio repetido durante espera e funcionam por teclado e em viewport móvel | Vitest e Playwright |
| 10 | CI executa os builds e testes previstos sem segredos de produção. Falha de teste reprova a execução | Pipeline |

## Fora do slice

Sem gestão de unidades, CRUD de equipe, telas operacionais por perfil, catálogo, pedidos, pagamentos, turnos, relatórios, auditoria comercial, ticket SSE, KDS, impressão ou deploy de produção. As regras desses fluxos estão no [domínio](../DOMAIN_AND_RULES.md) e sua sequência no [roadmap](../SLICES.md).

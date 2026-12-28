# Prompt para revisão externa do CD-002

Atue como revisor técnico independente de um monólito modular Java 21, Spring Boot 4, PostgreSQL 17 e Next.js 16. Avalie se a especificação CD-002 está pronta para orientar uma implementação verificável. Use o último documento como proposta e os cinco anteriores como referência. O CD-001 já foi aprovado com CI verde segundo o responsável. A autorização atual permite apenas especificar o CD-002 e consolidar esta revisão, sem implementar. Não solicite alterações em pacotes históricos.

Examine cadastro de unidade com OWNER, edição, mudança de situação, resumo, sessão, segurança, experiência responsiva e testes. Não projete equipe, gestão da loja, operação, KDS ou SSE. Estão fechados os quatro padrões de configuração, a separação de perfis, tenantName nulo para ADMIN, a criação atômica, a trilha somente de acréscimo na transação e o incremento de auth_version de todas as contas da unidade ao desativar. Reativar jamais recupera sessões anteriores.

Questione o preenchimento de dados legados, a entrega da senha temporária, a revisão de cadastro, o uso de conflito em vez de replay nas transições e a proteção da auditoria. Há lacunas de isolamento, concorrência, validação de origem, exposição de segredos ou desempenho? Os testes propostos conseguiriam detectar uma regressão? Distinga hipóteses de defeitos demonstráveis e preserve o escopo. Não gere código nem migrations.

Responda em pt-BR. Ordene achados por gravidade (crítica, alta, média, baixa). Para cada um, cite arquivo e seção, evidência, cenário, impacto, recomendação mínima e teste de comprovação. Separe decisões pendentes de bloqueios. Finalize com parecer de aprovação, aprovação com ressalvas ou solicitação de ajustes e justifique. Se não encontrar bloqueios, declare isso e indique riscos residuais.

---

# Material consolidado — 28/12/2026 · v1

Base do repositório em 4947185 e proposta local CD-002. Os conteúdos abaixo são reproduções integrais dos arquivos na data da revisão. Caminhos relativos internos pertencem aos originais.

## Arquivo — AGENTS.md

# Comanda Digital

Sistema web para atendimento em restaurantes. Cada unidade é um tenant. Para decisões vigentes, consulte [arquitetura](docs/ARCHITECTURE.md), [domínio](docs/DOMAIN_AND_RULES.md) e [roadmap](docs/SLICES.md).

## Revisão externa

- Em cada entrega para revisão de arquitetura, especificação, implementação ou análise técnica, gerar um Markdown consolidado em `docs/reviews/` e fornecer o link direto no chat. Usar nome descritivo com o slice ou tema e distinguir novas versões.
- Abrir o arquivo com um prompt em pt-BR pronto para a outra IA. Indicar objetivo, escopo, decisões fechadas, questões em aberto e formato da resposta. Solicitar achados por gravidade, evidências, impacto, recomendações e parecer.
- Separar o prompt do material com uma linha horizontal. Preservar o texto original dos documentos incluídos e verificar a integridade. Não incluir outros pacotes de revisão na consolidação. Os arquivos em `docs/reviews/` representam o material da data da entrega.

## Limites de trabalho

- Implementação autorizada apenas para a [especificação CD-001](docs/slices/CD-001.md). Não criar ADRs ou specs futuras nesta etapa.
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


## Arquivo — docs/ARCHITECTURE.md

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


## Arquivo — docs/DOMAIN_AND_RULES.md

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


## Arquivo — docs/SLICES.md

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


## Arquivo — docs/slices/CD-001.md

# CD-001 — Fundação e sessão autenticada

**Estado** — implementado para revisão. Consulte as [instruções de execução e verificação](../../README.md).

**Resultado** — a partir de um clone limpo, iniciar o ambiente, entrar com conta individual, trocar a senha temporária, consultar a própria identidade em área protegida e sair. Demonstrar que sessão revogada e acesso indevido são recusados pelo backend.

## Entregas previstas

1. **Ambiente**. Diretórios separados para backend e frontend conforme [AGENTS.md](../../AGENTS.md). Maven Wrapper, lockfile npm, exemplos de ambiente sem segredos, Dockerfile multi-stage sem root e Compose para API e PostgreSQL 17 com volume e healthchecks. `iniciar.ps1` verifica Docker e configuração, aguarda banco e API saudáveis e inicia Next.js via npm. Oferecer `-SomenteBackend`. Falhar com diagnóstico em pt-BR se faltar variável ou serviço. Reiniciar sem recriar contas nem perder dados.
2. **Base persistente mínima**. Flyway inicia apenas identidade e vínculo de unidade. Hibernate valida o schema.
3. **Identidade**. Spring Security com negação por padrão, BCrypt, JWT assinado com expiração e versão de autenticação. BFF Next.js com cookie protegido e validação de origem. Testar os seis perfis sem implementar seus fluxos comerciais.
4. **Interface**. `/login`, `/alterar-senha` e `/inicio` como destino protegido provisório comum. Exibir nome, papel, unidade quando aplicável e ação de saída. Componentes mínimos de formulário, senha, botão com estado de envio, erro por campo e feedback acessível. Teclado, foco visível e tela estreita. Sem painel fictício por perfil.
5. **Qualidade**. CI para build e testes Java, PostgreSQL real, lint, tipos, testes de componentes, build Next.js e jornada Playwright. Sem deploy automático.

## Dados mínimos e provisionamento

| Registro | Campos e invariantes |
| --- | --- |
| `tenant` | `id` UUID, `name` e `active`. Apenas o necessário para autenticação e isolamento inicial |
| `user_account` | `id` UUID, `tenant_id`, `name`, `email`, `password_hash`, `role`, `active`, `must_change_password` e `auth_version` não negativa |

Papéis aceitos ADMIN, OWNER, MANAGER, WAITER, CASHIER e KITCHEN. Restrição no banco exige ADMIN sem unidade e todos os demais com FK obrigatória para uma unidade. O login usa e-mail único global ignorando caixa, com espaços externos removidos. Nenhum cadastro público.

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
- Enquanto `mustChangePassword` estiver ativo, permitir na sessão apenas consulta da identidade, troca e saída. Redirecionar a navegação protegida para `/alterar-senha`. Conferir senha atual, validar nova senha e rejeitar reutilização da atual. Mínimo de 8 caracteres e máximo de 72 bytes em UTF-8, sem truncamento pelo BCrypt.
- Troca bem-sucedida grava novo hash, remove a pendência e incrementa `auth_version` atomicamente. Exigir novo login. Para este slice, logout incrementa a versão e encerra todas as sessões da conta. Se o backend não confirmar a revogação, limpar o cookie local e informar a limitação. Sem refresh token.
- DTOs validados e erros centralizados com `code` em inglês, `message` em pt-BR e `fields` opcional. Exemplos HTTP 400 VALIDATION_ERROR, 401 INVALID_CREDENTIALS ou INVALID_SESSION, 403 PASSWORD_CHANGE_REQUIRED ou INVALID_ORIGIN. Não expor hash, stack trace, JWT ou existência de e-mail.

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


## Arquivo — docs/slices/CD-002.md

# CD-002 — Administração de unidades e primeiro OWNER

**Estado** — proposta para revisão. Esta entrega é exclusivamente documental. A aprovação do [CD-001](CD-001.md) é a base da proposta. Implementação e migration dependem de autorização posterior.

**Resultado** — o ADMIN cadastra uma unidade pronta para o primeiro acesso do proprietário, acompanha os totais e controla a situação da unidade. Dois proprietários usam sessões independentes. Depois de desativar e reativar uma unidade, nenhuma sessão anterior dela volta a funcionar.

Referências de escopo e invariantes em [AGENTS.md](../../AGENTS.md), [arquitetura](../ARCHITECTURE.md), [domínio](../DOMAIN_AND_RULES.md) e [roadmap](../SLICES.md). A solicitação atual autoriza a especificação do CD-002 e seu pacote de revisão. Os limites anteriores de implementação continuam vigentes.

## Entregas previstas

1. Evolução incremental da base PostgreSQL 17, inclusive para instalações com dados da V1, configurações iniciais e trilha administrativa.
2. No módulo `tenant`, resumo, listagem, cadastro com proprietário, edição cadastral e transições de situação. O módulo coordena a transação local. `identity` mantém a política de credenciais, cria o OWNER e revoga sessões em lote. `audit` registra os eventos na mesma transação. Cada módulo escreve pelos próprios serviços.
3. Identidade com nome da unidade, autorização no Spring, contratos explícitos no BFF e navegação por perfil. Preservar provisionamento do ADMIN e fluxos de troca e saída do CD-001.
4. Duas páginas administrativas em pt-BR, adaptação de `/inicio`, testes automatizados e atualização das instruções de uso na implementação.

## Persistência proposta

Próxima migration Flyway `V2__tenant_administration.sql`. Preservar `V1__identity.sql` imutável e Hibernate em `validate`. Usar UUIDs gerados pelo servidor, instantes `timestamptz` e revisões `bigint` não negativas, inicialmente zero. Campos novos obrigatórios salvo indicação em contrário.

| Registro | Colunas e invariantes |
| --- | --- |
| `tenant` | Preservar `id`, `name` (150) e `active`. Adicionar `display_name varchar(150)`, `slug varchar(63)` único global, `timezone varchar(100)`, `created_at`, `updated_at` e `version`. Textos não vazios, formato canônico do slug também no banco. Criação com ambos os instantes iguais. Atualizar somente `updated_at` e a revisão além dos campos efetivamente alterados |
| `tenant_settings` | `tenant_id` PK e FK para `tenant.id`, `service_fee_percentage numeric(5,2)` padrão 10.00 entre 0 e 100, `pizza_pricing_rule varchar(20)` padrão HIGHEST_PRICE com domínio HIGHEST_PRICE ou AVERAGE_PRICE, `allow_waiter_close_order boolean` padrão false, `business_day_start time without time zone` padrão 05:00 e `version` própria. Uma linha por unidade, sem edição neste slice |
| `user_account` | Manter PK, FK, e-mail único global normalizado, regras de papel, vínculo e versão. Acrescentar UNIQUE `(tenant_id, id)` para referências compostas locais. A PK global continua identificando o ADMIN sem unidade. Nenhuma unicidade de OWNER por loja |
| `audit_event` | `id` UUID PK, `tenant_id` FK da unidade alvo obrigatória neste fluxo, `actor_id` FK para `user_account.id`, `actor_role` textual congelado, `occurred_at`, `action`, `target_type`, `target_id` UUID, `correlation_id` UUID, `reason` textual opcional e `changes jsonb` com campos permitidos por ação. Sem exclusão em cascata. Índices por `(tenant_id, occurred_at, id)` e `correlation_id` |

O ator ADMIN é global. Uma FK composta com a unidade alvo rejeitaria esse ator legítimo. Usar a FK simples para o autor, verificar o perfil na aplicação e identificar separadamente a unidade afetada. O alvo dos eventos deste slice é sempre TENANT, com `target_id = tenant_id`. O vínculo local do OWNER decorre da criação pela identidade na mesma transação. A chave composta das contas prepara FKs locais futuras. Ela acrescenta custo de escrita e pode tornar redundante `account_by_tenant`. Avaliar os planos antes de remover qualquer índice.

### Transição de dados

1. Adicionar as colunas, preencher as linhas existentes e então exigir obrigatoriedade e unicidade. Preservar IDs, nomes, situação, hashes, versões de autenticação e vínculos. Para cada linha legada, copiar `name` em `display_name`, usar `unit-` seguido do UUID completo em minúsculas como slug e propor `America/Sao_Paulo` como fuso de transição. Confirmar o fuso antes de migrar dados reais.
2. Usar o instante da migração para os dois timestamps legados, documentando que a data original é desconhecida. Inserir configurações padrão inclusive para inativas. Não criar proprietários fictícios nem atribuir eventos históricos a um ADMIN.
3. A PK das configurações impede duplicatas. A existência é garantida pelo preenchimento da V2 e pelo cadastro transacional. Conferir ausência de unidades sem configurações. Atualizar as inserções posicionais de `SessionTest` para nomear colunas e preparar os dados obrigatórios.
4. Tratar a trilha como somente de acréscimo. Rejeitar UPDATE, DELETE e TRUNCATE no banco, inclusive operações em lote, por permissões de execução separadas do proprietário ou por gatilhos de bloqueio quando o usuário de aplicação também executar Flyway. Testar com o usuário real da aplicação. Não há garantia contra administrador do banco que altere o schema.

## Sessão e navegação

Em `POST /auth/login`, Spring mantém `token`, `expiresAt` e `identity` no envelope privado. Em `GET /auth/me`, retorna diretamente a identidade. O BFF expõe nos dois casos somente `id`, `name`, `email`, `role`, `tenantId`, **`tenantName`** e `mustChangePassword`. Para ADMIN, os dois campos da unidade são nulos explícitos. Para os demais, são o UUID vinculado e o `display_name` atual. Carregar a unidade junto com a conta como em `Accounts`. Não congelar o nome no JWT. Após edição, a próxima consulta já reflete o novo nome.

Ordem de decisão no login, recarga, acesso direto e retorno da troca opcional de senha por cancelamento ou link de volta.

1. Sem sessão válida, ir para `/login`. Não redirecionar em ciclo nem tratar indisponibilidade como autorização.
2. Com troca obrigatória, ir para `/alterar-senha`, inclusive ADMIN. Só consultar a própria identidade, trocar senha ou sair. Troca concluída revoga a versão, limpa cookie e exige novo login.
3. ADMIN liberado entra em `/admin`, inclusive ao tentar `/inicio`. Pode abrir `/admin/empresas` diretamente. OWNER, MANAGER, WAITER, CASHIER e KITCHEN entram em `/inicio`, inclusive se tentarem abrir páginas administrativas. Evitar renderizar conteúdo administrativo antes da verificação.
4. Em `/inicio`, mostrar nome da pessoa, perfil traduzido e nome de exibição da unidade, sem UUID. Manter troca opcional e saída confirmada nos dois ambientes. Redirecionamentos de páginas não substituem os erros HTTP das APIs.

## Contratos administrativos

O navegador usa o prefixo `/api` antes de cada caminho Spring da tabela. JSON em inglês. `{id}` representa um único UUID canônico da unidade. Estes são os únicos pares novos admitidos.

| Método e caminho Spring | Entrada | Sucesso |
| --- | --- | --- |
| GET `/admin/summary` | Sem parâmetros | 200 com `totalTenants`, `activeTenants`, `inactiveTenants`, inclusive zeros |
| GET `/admin/tenants` | `page` inteiro a partir de 0, padrão 0, e `size` de 1 a 100, padrão 20 | 200 com `items`, `page`, `size`, `totalElements`. Ordenar por `createdAt` decrescente e desempatar por `id` crescente. Página além do fim retorna lista vazia |
| POST `/admin/tenants` | `name`, `displayName`, `slug`, `timezone` e objeto `owner` com `name`, `email`, `temporaryPassword` | 201 com a unidade ativa criada |
| PUT `/admin/tenants/{id}` | Os quatro campos cadastrais completos e `version` lida | 200 com a unidade revisada |
| PATCH `/admin/tenants/{id}/status` | `active` booleano de destino e `version` lida | 200 com a unidade revisada |

Cada unidade retornada contém exatamente `id`, `name`, `displayName`, `slug`, `timezone`, `active`, `version`, `createdAt` e `updatedAt` (instantes ISO 8601 em UTC). A lista basta para editar. Nenhuma resposta administrativa inclui conta, senha ou configurações sensíveis.

### Validação e falhas

- Validar DTOs record no Spring. Nomes sem espaços externos, 1 a 150 caracteres, sem controles. Slug após remoção de espaços externos e conversão para minúsculas com locale neutro, de 1 a 63 caracteres, padrão `^[a-z0-9]+(-[a-z0-9]+)*$`. Reservado também por inativas. Fuso explícito existente na base de zonas regionais IANA da JVM, até 100 caracteres, por exemplo `America/Manaus`. Recusar offsets avulsos e zonas desconhecidas.
- Validar e-mail como no login após `Passwords.normalize`, obrigatório até 254 caracteres. Proposta de senha temporária informada pelo ADMIN em campo mascarado, sem geração ou devolução pelo servidor. Aplicar `Passwords.valid` sem aparar a senha, não vazia nem só espaços, mínimo de 8 pontos de código, UTF-8 válido e até 72 bytes. BCrypt do CD-001. Descartar o valor do formulário ao concluir ou cancelar. Entrega ao titular fora da aplicação.
- Recusar campos administrativos extras, tipos incorretos, versão negativa, JSON inválido e parâmetros inesperados ou repetidos. Nunca aceitar papel, unidade de vínculo, autor, hash, flags de conta ou configurações do cliente. A situação só entra no PATCH.
- Usar `code`, `message` em pt-BR e `fields` opcional por caminho, como `owner.temporaryPassword`. 400 VALIDATION_ERROR sem eco de valores, 401 INVALID_SESSION, 403 FORBIDDEN, PASSWORD_CHANGE_REQUIRED ou INVALID_ORIGIN, 404 TENANT_NOT_FOUND para ADMIN com UUID inexistente. 409 TENANT_CONFLICT para colisão de slug ou e-mail com mensagem genérica sem confirmar existência de conta. 409 STALE_VERSION para revisão vencida e 409 INVALID_TRANSITION para situação já aplicada com revisão atual. 500 INTERNAL_ERROR e 503 UNAVAILABLE sem detalhes internos. Manter erros de login e saída do CD-001.

### Fronteira BFF e Spring

- Autorizar exclusivamente `ROLE_ADMIN` em `/admin/**` no Spring, antes de buscar unidade ou validar corpo, restringindo aos métodos e caminhos publicados e mantendo negação por padrão. Revalidar sessão, pendência e permissão no servidor. Mesmo com UUID inexistente, conta de loja autenticada recebe 403. ADMIN não ganha acesso operacional.
- Preservar a lista de sessão do CD-001. No BFF substituir a inferência de método baseada em `/auth/me` pelo método explícito permitido. Reconstruir caminho, parâmetros da lista e DTOs por operação, sem proxy de prefixo. Recusar rota desconhecida ou segmento inválido com 404, método não listado com 405 e entrada inválida com 400, sem encaminhar. Não aceitar sufixos nem separadores codificados como parte de UUID.
- Exigir origem exatamente igual a `APP_ORIGIN` em toda mutação, inclusive PUT e PATCH. Cookie `cd_session` HttpOnly, SameSite=Lax, Path=/, Secure em produção. Bearer montado no servidor exclusivamente do cookie. Descartar Authorization, escopo e identidade enviados em headers pelo cliente. Sem seguir redirects do upstream. Respostas privadas, inclusive erros, com `Cache-Control: private, no-store`. Projetar respostas por contrato. Limpar cookie em 401 de sessão, preservar em 403 e 409.

## Transações, concorrência e auditoria

**Cadastro.** Validar e calcular BCrypt antes de manter locks de escrita. Dentro de uma transação inserir unidade ativa, configurações, conta ativa OWNER com `tenant_id` recém-criado, `must_change_password=true` e `auth_version=0`, e os dois eventos correspondentes. Não reutilizar conta existente. Constraints únicas arbitram disputas simultâneas. Mapear apenas colisões conhecidas para 409 após rollback. Falha em qualquer etapa, inclusive no segundo evento, desfaz tudo.

**Edição e situação.** Bloquear a linha da unidade por PK para escrita, conferir existência e versão após obter o lock e manter a transação curta. Edição permitida inclusive em inativas. Se os dados normalizados forem idênticos com versão atual, devolver 200 sem escrita nem evento. A cada mutação efetiva incrementar `tenant.version` uma vez e atualizar o instante. Não alterar a revisão das configurações. Duas escritas com a mesma versão e mudanças efetivas não podem ambas vencer.

**Desativação.** Na transição ativa → inativa, atualizar a unidade e pedir a `identity` um único UPDATE aritmético de `auth_version = auth_version + 1` por `tenant_id`, **incluindo contas inativas e com troca pendente**, antes de confirmar a transação com a auditoria. Preservar flags individuais. Ordem de locks de unidade antes das contas. Não carregar a coleção nem reutilizar entidades desatualizadas após atualização em lote. Ativação apenas muda a situação, revisão e instante da unidade e registra o evento. Nunca reduzir versões ou habilitar contas individuais.

**Corridas com sessão.** Preservar as escritas condicionais do CD-001 por conta, versão observada e situação ativa. Se troca ou saída vencer primeiro, a desativação soma sobre a versão já atualizada. Se perder, a escrita com versão antiga afeta zero linhas e retorna 401. Login iniciado antes do bloqueio pode terminar com um token da revisão antiga, que já será recusado na próxima validação. Nunca associar uma verificação de senha antiga a uma versão relida mais nova. A garantia vale para validações posteriores ao commit, sem cancelar respostas já em trânsito. Na inatividade, login genérico 401. Após reativação, só novo login de conta elegível funciona.

**Repetição.** Para este CRUD propõe-se usar unicidade no cadastro e revisão com estado de destino explícito nas alterações. Repetir a mesma criação ou reaplicar uma transição com revisão antiga resulta em 409 sem novo efeito. Não há replay de resposta com `Idempotency-Key`. Após timeout, avisar que o resultado é incerto e recarregar a lista antes de nova tentativa. Nunca repetir automaticamente o POST com senha.

| Ação | Alterações permitidas em `changes` |
| --- | --- |
| TENANT_CREATED | Estado inicial dos quatro campos básicos, situação, revisão e padrões das configurações |
| INITIAL_OWNER_CREATED | Somente ID da conta criada e papel OWNER |
| TENANT_UPDATED | Valores anteriores e novos apenas dos campos básicos alterados e revisão anterior e nova |
| TENANT_DEACTIVATED | Situação e revisão antes e depois, quantidade de contas atingidas |
| TENANT_ACTIVATED | Situação e revisão antes e depois |

Gerar uma correlação no servidor por comando, compartilhada no cadastro. Ator e papel vêm da sessão autenticada. Motivo nulo neste contrato. Registrar eventos de sucesso antes do commit, sem transação independente ou tarefa assíncrona. Consultas agregadas e listagem cadastral não expõem credenciais nem geram eventos de mutação. Proibir serialização integral de DTOs ou entidades na auditoria. Excluir senhas, hashes, JWTs, cookies, headers de autenticação e corpos de request de logs do Spring, BFF, SQL com parâmetros, exceções e artefatos de teste. Erros de unicidade não devem expor valores do banco.

**Custo.** Calcular os três totais numa agregação única sobre as unidades, O(T) para T unidades, com uma visão consistente. Listar por projeção sem join de equipe, índice proposto em `(created_at DESC, id ASC)`, consulta paginada e no máximo uma contagem adicional, sem N+1. OFFSET cresce com a profundidade e a contagem exata pode varrer T linhas. Desativar exige O(U) escritas para U contas da unidade e mantém seus locks até o commit. Medir em base representativa planos, linhas, duração e espera com duas unidades. Evitar locks globais e chamadas externas durante a transação.

## Experiência em pt-BR

- **`/admin`** — título “Resumo de unidades”, totais “Cadastradas”, “Ativas” e “Inativas”, link “Gerenciar unidades”, identificação do administrador, troca de senha e saída. Sem gráficos. Diferenciar carregamento, zero confirmado e falha com nova tentativa.
- **`/admin/empresas`** — “Unidades”, retorno ao resumo, “Cadastrar unidade”, lista paginada com nome de exibição, nome cadastral, slug, fuso, situação por texto e ações “Editar” e “Ativar” ou “Desativar”. Estado vazio com acesso ao cadastro. Atualizar lista e renovar resumo ao voltar, sem cache obsoleto.
- Formulário de cadastro com grupo “Unidade” e grupo “Primeiro proprietário” com nome, e-mail, senha temporária e aviso de troca obrigatória. Oferecer seleção de fuso com identificador visível. Na edição exibir somente dados básicos. Confirmar mudanças de situação pelo nome da unidade. Ao desativar, explicar que todos perderão acesso e precisarão entrar novamente após reativação.
- Desktop com tabela e totais em linha. Em 360 px, cartões empilhados, campos em coluna e ações de toque de ao menos 44 px sem rolagem horizontal. Tratar nomes longos. Diálogo rotulado, foco contido, Escape para cancelar antes do envio e retorno ao acionador. Teclado, foco visível, rótulos persistentes e erros associados ao campo, foco no primeiro inválido. Bloquear duplo envio em andamento. Anunciar sucesso somente após confirmação. Em conflito de versão, informar “A unidade foi alterada. Recarregue os dados para continuar.” e permitir recarga sem sobrescrever mudanças alheias.

## Critérios de aceite

Integrações de persistência, segurança e concorrência usam PostgreSQL 17 real via Testcontainers com Flyway e Spring Security ativos. Nas corridas, usar transações independentes, sincronização controlada e leitura final em nova transação.

| ID | Verificação e resultado observável |
| --- | --- |
| 01 | Migrar banco vazio e banco na V1 com nomes repetidos, ativas e inativas. Reiniciar sem reaplicar. Hibernate valida. Cada unidade tem um slug distinto e uma configuração com os quatro padrões e versão zero. Rejeitar duplicatas, vínculo inválido e configuração fora do domínio |
| 02 | ADMIN cria A e B com OWNERs distintos. Cada 201 corresponde a uma unidade, uma configuração, um OWNER com hash verificável e dois eventos correlacionados. Primeiro login força troca e novo login. Resumo passa de 0/0/0 para 2/2/0, 2/1/1 ao desativar A e 2/2/0 ao reativar |
| 03 | Em sessões independentes verificar login e me com nome e ID corretos, ambos nulos para ADMIN. Forjar escopo de B em headers e parâmetros de A não muda a identidade. Trocar senha e sair em A preserva B e vice-versa. Em recurso exclusivo de teste por ID, acesso próprio funciona e cruzado retorna 404 nos dois sentidos. Não publicar rota operacional |
| 04 | Parametrizar todos os pares administrativos com OWNER, MANAGER, WAITER, CASHIER e KITCHEN, incluindo alvos existentes e ausentes. Spring direto e via BFF com origem válida retornam 403 sem efeitos. Sem sessão, 401. ADMIN com troca pendente recebe 403 PASSWORD_CHANGE_REQUIRED. Conferir negação por padrão de caminho não publicado no Spring |
| 05 | Emitir vários JWTs por conta em A, incluir conta pendente e manter conta inativa como controle. Desativar A eleva todas as versões de A exatamente uma vez sem alterar B ou ADMIN. Login bloqueado durante inatividade. Reativar e repetir todos os tokens ainda não expirados em me, troca e saída, sempre 401. Novo login elegível funciona, inativa continua bloqueada e JWT de B segue válido |
| 06 | Concorrer cadastros com mesmo slug e, separadamente, e-mails equivalentes por caixa e espaços. Em cada disputa um 201 e um 409, sem órfãos. Rejeitar senha curta, só espaços, acima de 72 bytes, slug e fuso inválidos e injeção de papel. Cobrir em unitários os limites Unicode de Passwords e as transições |
| 07 | Editar nome de exibição com sessão de loja aberta altera me sem novo login. Concorrer edição e desativação, depois duas desativações com mesma versão. Em cada corrida uma alteração e um 409, sem duplicar eventos ou incrementos. Exercitar troca e saída contra desativação nas duas ordens e verificar versões monotônicas |
| 08 | Forçar falha da auditoria no segundo evento do cadastro e após revogação em lote. Nenhuma linha parcial, versão ou situação alterada sobrevive. Conferir autor, alvo, horário, correlação e diferenças de cada ação. UPDATE, DELETE e TRUNCATE de auditoria falham |
| 09 | Usar sentinelas de teste e inspecionar logs capturados de API e BFF, linhas completas de auditoria e respostas públicas em sucesso, validação, conflito e falha interna. Ausência de senhas, hashes e tokens, exceto transporte previsto de sessão no cookie e envelope privado. Não imprimir sentinelas nas asserções |
| 10 | Contratos do BFF cobrem método real encaminhado, paginação, allowlist, rejeição local de caminhos e métodos indevidos, origem ausente ou divergente em cada mutação, cookie, headers descartados, projeção e no-store. Verificar 404, 405, 400, 403 e falha de upstream sem vazamento |
| 11 | Vitest e Playwright em desktop e móvel cobrem destinos por papel, troca obrigatória prioritária, links de volta, cadastro, edição, confirmação e cancelamento, foco, erros, espera e saída. Atualizar expectativas de `session.spec.ts` para ADMIN em `/admin` e chave `tenantName`. Validar ausência de UUID visível em `/inicio` |
| 12 | Comparar páginas de 1 e 100 registros sem crescimento da quantidade de consultas. Registrar planos e tempos da agregação, paginação e revogação com volumes informados, demonstrar acesso simultâneo a B durante bloqueio de A. Executar regressão do CD-001, testes, lint, tipos, builds e CI do CD-002 antes do aceite de implementação |

## Decisões para revisão

Os padrões das configurações, o vínculo, a criação atômica, o RBAC, a auditoria transacional e a revogação definitiva estão fechados. Os pontos abaixo são propostas ou questões em aberto, sem ampliar os requisitos aprovados.

- Confirmar fuso legado e convenção de slug. O UUID evita colisões em nomes repetidos, mas produz um identificador pouco amigável até a edição.
- Confirmar senha informada pelo ADMIN e definir o canal seguro de entrega ao titular antes do uso real. A opção evita exibição de um segredo gerado em resposta, mas o ADMIN conhece a senha inicial. Não pressupõe e-mail automático.
- Validar a revisão própria do cadastro e o tratamento de repetição por conflito. Isso evita sobrescrita e duplicidade, mas exige reconciliação manual se a resposta se perder. Confirmar se a política de chaves de decisões da arquitetura deve abranger também mudança de situação administrativa.
- Confirmar o mecanismo de proteção da auditoria conforme os privilégios da implantação e se alguma leitura cadastral é classificada como acesso sensível. Não introduzir consulta pública de auditoria.

## Fora do slice

Sem gestão de equipe, troca ou redefinição de OWNER pelo ADMIN, edição das configurações da loja, exclusão de unidade, telas de `/gestao`, mesas, cardápio, comandas, KDS, SSE, caixa, impressão, relatórios ou analytics globais. Sem novos privilégios de loja para ADMIN. Permanecem os limites do v1 em réplica única e online definidos em AGENTS.md. Nenhum ADR, especificação posterior, código de aplicação ou migration integra esta entrega documental.


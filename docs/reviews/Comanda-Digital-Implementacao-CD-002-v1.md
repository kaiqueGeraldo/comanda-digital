# Revisão externa da implementação CD-002 · Comanda Digital

Atue como tech lead independente. Responda em pt-BR. Avalie se a implementação está pronta para aceite nos 12 critérios do CD-002 e se preserva o CD-001. Confira os documentos, o código e os testes. Diferencie problemas comprovados de riscos e de hipóteses que exigem execução.

## Escopo e decisões fechadas

Revise a migração de V1 para V2 em PostgreSQL 17, o cadastro atômico de unidade, configurações e primeiro OWNER, as sessões e a autorização exclusiva do ADMIN, as APIs, o BFF, as duas páginas administrativas e a identidade de loja. Não amplie para equipe, configurações editáveis ou operação de restaurante.

Considere fechados o legado com America/Sao_Paulo e unit-<uuid>, a senha temporária informada pelo ADMIN e descartada pelo formulário, a troca obrigatória, a revisão com 409 sem Idempotency-Key e a revogação de todas as contas na desativação. A auditoria na transação é somente de acréscimo, com gatilhos por instrução, sem eventos de GET. A versão atual do CD-002 prevalece sobre os destinos provisórios do CD-001.

## Pontos de atenção e questões abertas

- Verifique os limites de cada módulo e a ordem de locks. Procure evidências de escritas parciais, tokens restaurados, perda de atualização, N+1 ou consultas que cresçam com o tamanho da página.
- Confira validações de tipos, chaves e identificadores nas duas camadas, tratamento de colisões por constraint, proteção dos segredos e semântica de indisponibilidade no SSR. Avalie a navegação por perfil, foco, retorno do diálogo, conflito de versão e uso em 360 px.
- O canal de entrega da senha ao titular permanece aberto para implantação. Indique se há algum risco que impeça o aceite agora. Diferencie medições locais de garantias para outras distribuições de dados e privilégios de banco.
- Identifique lacunas de cobertura ou de reprodutibilidade. Não presuma execução remota da CI.

## Formato da resposta

Abra com o parecer **aprovado**, **aprovado com ressalvas** ou **bloqueado**. Ordene achados por gravidade. Para cada achado indique o critério afetado, arquivo e trecho, cenário reproduzível, impacto, recomendação mínima e teste de regressão. Em seguida entregue uma matriz dos 12 critérios com evidências e pendências. Encerre separando correções obrigatórias e sugestões opcionais. Se não encontrar bloqueios, declare isso explicitamente.

---

# Material de referência · 28/12/2026

O inventário inclui os documentos vigentes, fontes, migrations, testes, configuração de execução e workflow. O conteúdo de cada arquivo foi inserido sem edição entre delimitadores. Os hashes SHA-256 correspondem aos bytes locais na data da entrega. Não fazem parte do pacote os demais pacotes de revisão, arquivos de ambiente, dependências, lockfile npm, binários, wrappers ou logs brutos.

## AGENTS.md

SHA-256 3A75E99F11FA7050863D78E05D07EDA6956C46C33C3618F1C4A51D0093D89AA6

~~~~~~
# Comanda Digital

Sistema web para atendimento em restaurantes. Cada unidade é um tenant. Para decisões vigentes, consulte [arquitetura](docs/ARCHITECTURE.md), [domínio](docs/DOMAIN_AND_RULES.md) e [roadmap](docs/SLICES.md).

## Revisão externa

- Em cada entrega para revisão de arquitetura, especificação, implementação ou análise técnica, gerar um Markdown consolidado em `docs/reviews/` e fornecer o link direto no chat. Usar nome descritivo com o slice ou tema e distinguir novas versões.
- Abrir o arquivo com um prompt em pt-BR pronto para a outra IA. Indicar objetivo, escopo, decisões fechadas, questões em aberto e formato da resposta. Solicitar achados por gravidade, evidências, impacto, recomendações e parecer.
- Separar o prompt do material com uma linha horizontal. Preservar o texto original dos documentos incluídos e verificar a integridade. Não incluir outros pacotes de revisão na consolidação. Os arquivos em `docs/reviews/` representam o material da data da entrega.

## Limites de trabalho

- Implementação autorizada apenas para a [especificação CD-002](docs/slices/CD-002.md). Não criar ADRs ou specs futuras nesta etapa.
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

~~~~~~

## docs/ARCHITECTURE.md

SHA-256 25D16209C4B83B9D3A2939265C5C2C9597CCA5BAD6B5746EC3CE12AE85F42B19

~~~~~~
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

~~~~~~

## docs/DOMAIN_AND_RULES.md

SHA-256 85C80FAB01D84F8E0C67FCCB9E17836EF131C5C98CA894542CFE7ACBEE9849C8

~~~~~~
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

~~~~~~

## docs/SLICES.md

SHA-256 31D78945ED0781EF5872CE24C29EA1A7C764FE4224BB252B6EF90A66DC11BEC0

~~~~~~
# Roadmap de entregas verticais

Cada etapa inclui UI, API, persistência e testes aplicáveis ao fluxo. Detalhar apenas o próximo slice autorizado. Consultar [arquitetura](ARCHITECTURE.md) e [regras](DOMAIN_AND_RULES.md).

| Slice | Resultado verificável |
| --- | --- |
| [CD-001](slices/CD-001.md) | Ambiente local e CI. Entrar, trocar senha inicial, acessar área protegida e sair com sessão revogada |
| [CD-002](slices/CD-002.md) | ADMIN cadastra unidade e OWNER, acompanha resumo e desativa unidade. Duas lojas operam isoladas |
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

~~~~~~

## docs/slices/CD-001.md

SHA-256 9A9B0D61AB7EAAA5D3492CB8749F2E630303D625B1A0BB1ED0C221D63595E2AD

~~~~~~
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

~~~~~~

## docs/slices/CD-002.md

SHA-256 DEEDB4CD436DC3B4DA9C1D96844BA11A375BD9261390AE90C1EC812F96D97E38

~~~~~~
# CD-002 — Administração de unidades e primeiro OWNER

**Estado** — aprovada com ressalvas incorporadas. Implementação sobre o CD-001 disponível para revisão.

**Resultado** — o ADMIN cadastra uma unidade pronta para o primeiro acesso do proprietário, acompanha os totais e controla a situação da unidade. Dois proprietários usam sessões independentes. Depois de desativar e reativar uma unidade, nenhuma sessão anterior dela volta a funcionar.

Referências de escopo e invariantes em [AGENTS.md](../../AGENTS.md), [arquitetura](../ARCHITECTURE.md), [domínio](../DOMAIN_AND_RULES.md) e [roadmap](../SLICES.md).

## Entregas previstas

1. Evolução incremental da base PostgreSQL 17, inclusive para instalações com dados da V1, configurações iniciais e trilha administrativa.
2. No módulo `tenant`, resumo, listagem, cadastro com proprietário, edição cadastral e transições de situação. O módulo coordena a transação local. `identity` mantém a política de credenciais, cria o OWNER e revoga sessões em lote. `audit` registra os eventos na mesma transação. Cada módulo escreve pelos próprios serviços.
3. Identidade com nome da unidade, autorização no Spring, contratos explícitos no BFF e navegação por perfil. Preservar provisionamento do ADMIN e fluxos de troca e saída do CD-001.
4. Duas páginas administrativas em pt-BR, adaptação de `/inicio`, testes automatizados e atualização das instruções de uso na implementação.

## Persistência

Próxima migration Flyway `V2__tenant_administration.sql`. Preservar `V1__identity.sql` imutável e Hibernate em `validate`. Usar UUIDs gerados pelo servidor, instantes `timestamptz` e revisões `bigint` não negativas, inicialmente zero. Campos novos obrigatórios salvo indicação em contrário.

| Registro | Colunas e invariantes |
| --- | --- |
| `tenant` | Preservar `id`, `name` (150) e `active`. Adicionar `display_name varchar(150)`, `slug varchar(63)` único global, `timezone varchar(100)`, `created_at`, `updated_at` e `version`. Textos não vazios, formato canônico do slug também no banco. Criação com ambos os instantes iguais. Atualizar somente `updated_at` e a revisão além dos campos efetivamente alterados |
| `tenant_settings` | `tenant_id` PK e FK para `tenant.id`, `service_fee_percentage numeric(5,2)` padrão 10.00 entre 0 e 100, `pizza_pricing_rule varchar(20)` padrão HIGHEST_PRICE com domínio HIGHEST_PRICE ou AVERAGE_PRICE, `allow_waiter_close_order boolean` padrão false, `business_day_start time without time zone` padrão 05:00 e `version` própria. Uma linha por unidade, sem edição neste slice |
| `user_account` | Manter PK, FK, e-mail único global normalizado, regras de papel, vínculo e versão. Acrescentar UNIQUE `(tenant_id, id)` para referências compostas locais. A PK global continua identificando o ADMIN sem unidade. Nenhuma unicidade de OWNER por loja |
| `audit_event` | `id` UUID PK, `tenant_id` FK da unidade alvo obrigatória neste fluxo, `actor_id` FK para `user_account.id`, `actor_role` textual congelado, `occurred_at`, `action`, `target_type`, `target_id` UUID, `correlation_id` UUID, `reason` textual opcional e `changes jsonb` com campos permitidos por ação. Sem exclusão em cascata. Índices por `(tenant_id, occurred_at, id)` e `correlation_id` |

O ator ADMIN é global. Uma FK composta com a unidade alvo rejeitaria esse ator legítimo. Usar a FK simples para o autor, verificar o perfil na aplicação e identificar separadamente a unidade afetada. O alvo dos eventos deste slice é sempre TENANT, com `target_id = tenant_id`. O vínculo local do OWNER decorre da criação pela identidade na mesma transação. A chave composta das contas prepara FKs locais futuras. Ela acrescenta custo de escrita e pode tornar redundante `account_by_tenant`. Avaliar os planos antes de remover qualquer índice.

### Transição de dados

1. Adicionar as colunas, preencher as linhas existentes e então exigir obrigatoriedade e unicidade. Preservar IDs, nomes, situação, hashes, versões de autenticação e vínculos. Para cada linha legada, copiar `btrim(name)` em `display_name`, usar `unit-` seguido do UUID completo em minúsculas como slug e usar `America/Sao_Paulo` como fuso de transição.
2. Usar o instante da migração para os dois timestamps legados, documentando que a data original é desconhecida. Inserir configurações padrão inclusive para inativas. Não criar proprietários fictícios nem atribuir eventos históricos a um ADMIN.
3. A PK das configurações impede duplicatas. A existência é garantida pelo preenchimento da V2 e pelo cadastro transacional. Conferir ausência de unidades sem configurações. Atualizar as inserções posicionais de `SessionTest` para nomear colunas e preparar os dados obrigatórios.
4. Tratar a trilha como somente de acréscimo. Rejeitar UPDATE, DELETE e TRUNCATE no banco, inclusive operações em lote, por gatilhos BEFORE por instrução, inclusive BEFORE TRUNCATE. Testar com o usuário real da aplicação. Não há garantia contra administrador do banco que altere o schema.

## Sessão e navegação

Em `POST /auth/login`, Spring mantém `token`, `expiresAt` e `identity` no envelope privado. Em `GET /auth/me`, retorna diretamente a identidade. O BFF expõe nos dois casos somente `id`, `name`, `email`, `role`, `tenantId`, **`tenantName`** e `mustChangePassword`. Para ADMIN, os dois campos da unidade são nulos explícitos. Para os demais, são o UUID vinculado e o `display_name` atual. Carregar a unidade junto com a conta como em `Accounts`. Não congelar o nome no JWT. Após edição, a próxima consulta já reflete o novo nome.

Ordem de decisão no login, recarga, acesso direto e retorno da troca opcional de senha por cancelamento ou link de volta.

1. No SSR, ir para `/login` somente sem cookie ou em 401. Em timeout, 503 ou outra falha mostrar nova tentativa sem dados privados nem encerrar a sessão. Ler dinamicamente sem cache, inclusive ao voltar ao resumo. Não redirecionar em ciclo nem tratar indisponibilidade como autorização.
2. Com troca obrigatória, ir para `/alterar-senha`, inclusive ADMIN. Só consultar a própria identidade, trocar senha ou sair. Troca concluída revoga a versão, limpa cookie e exige novo login.
3. ADMIN liberado entra em `/admin`, inclusive ao tentar `/inicio`. Pode abrir `/admin/empresas` diretamente. OWNER, MANAGER, WAITER, CASHIER e KITCHEN entram em `/inicio`, inclusive se tentarem abrir páginas administrativas. Evitar renderizar conteúdo administrativo antes da verificação.
4. Em `/inicio`, mostrar nome da pessoa, perfil traduzido e nome de exibição da unidade, sem UUID. Manter troca opcional e saída confirmada nos dois ambientes. Redirecionamentos de páginas não substituem os erros HTTP das APIs.

## Contratos administrativos

O navegador usa o prefixo `/api` antes de cada caminho Spring da tabela. JSON em inglês. `{id}` representa um único UUID canônico 8-4-4-4-12 da unidade validado em ambas as camadas (BFF rejeita %2F e %2E). Estes são os únicos pares novos admitidos.

| Método e caminho Spring | Entrada | Sucesso |
| --- | --- | --- |
| GET `/admin/summary` | Sem parâmetros | 200 com `totalTenants`, `activeTenants`, `inactiveTenants`, inclusive zeros |
| GET `/admin/tenants` | `page` inteiro de 0 a 21474836 para evitar overflow de OFFSET, padrão 0, e `size` de 1 a 100, padrão 20 | 200 com `items`, `page`, `size`, `totalElements`. Ordenar por `createdAt` decrescente e desempatar por `id` crescente. Página além do fim retorna lista vazia |
| POST `/admin/tenants` | `name`, `displayName`, `slug`, `timezone` e objeto `owner` com `name`, `email`, `temporaryPassword` | 201 com a unidade ativa criada |
| PUT `/admin/tenants/{id}` | Os quatro campos cadastrais completos e `version` lida | 200 com a unidade revisada |
| PATCH `/admin/tenants/{id}/status` | `active` booleano de destino e `version` lida | 200 com a unidade revisada |

Cada unidade retornada contém exatamente `id`, `name`, `displayName`, `slug`, `timezone`, `active`, `version`, `createdAt` e `updatedAt` (instantes ISO 8601 em UTC). A lista basta para editar. Nenhuma resposta administrativa inclui conta, senha ou configurações sensíveis.

### Validação e falhas

- Validar DTOs record no Spring. Nomes sem espaços externos (rejeitar com 400), 1 a 150 caracteres, sem controles. Slug após remoção de espaços externos e conversão para minúsculas com locale neutro, de 1 a 63 caracteres, padrão `^[a-z0-9]+(-[a-z0-9]+)*$`. Reservado também por inativas. Fuso explícito existente na base de zonas regionais IANA da JVM, até 100 caracteres, por exemplo `America/Manaus`. Exigir Area/Local, excluindo Etc/, SystemV/, abreviações avulsas, offsets e zonas desconhecidas.
- Validar e-mail como no login após `Passwords.normalize`, obrigatório até 254 caracteres. Senha temporária informada pelo ADMIN em campo mascarado, sem geração ou devolução pelo servidor. Aplicar `Passwords.valid` sem aparar a senha, não vazia nem só espaços, mínimo de 8 pontos de código, UTF-8 válido e até 72 bytes. BCrypt do CD-001. Usar autoComplete="new-password" e descartar o valor do formulário ao concluir ou cancelar. Entrega ao titular fora da aplicação.
- BFF e Spring rejeitam com 400 VALIDATION_ERROR chaves não declaradas inclusive aninhadas e coerções frouxas. Usar Boolean e Long com @NotNull no Spring. Recusar campos administrativos extras, tipos incorretos, versão negativa, JSON inválido e parâmetros inesperados ou repetidos. Nunca aceitar papel, unidade de vínculo, autor, hash, flags de conta ou configurações do cliente. A situação só entra no PATCH.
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

**Repetição.** Para este CRUD usar unicidade no cadastro e revisão com estado de destino explícito nas alterações. Repetir a mesma criação ou reaplicar uma transição com revisão antiga resulta em 409 sem novo efeito. Não há replay de resposta com `Idempotency-Key`. Após timeout, avisar que o resultado é incerto e recarregar a lista antes de nova tentativa. Nunca repetir automaticamente o POST com senha.

| Ação | Alterações permitidas em `changes` |
| --- | --- |
| TENANT_CREATED | Estado inicial dos quatro campos básicos, situação, revisão e padrões das configurações |
| INITIAL_OWNER_CREATED | Somente ID da conta criada e papel OWNER |
| TENANT_UPDATED | Valores anteriores e novos apenas dos campos básicos alterados e revisão anterior e nova |
| TENANT_DEACTIVATED | Situação e revisão antes e depois, quantidade de contas atingidas |
| TENANT_ACTIVATED | Situação e revisão antes e depois |

Gerar uma correlação no servidor por comando, compartilhada no cadastro. Ator e papel vêm da sessão autenticada. Motivo nulo neste contrato. Registrar eventos de sucesso antes do commit, sem transação independente ou tarefa assíncrona. Consultas agregadas e listagem cadastral não expõem credenciais nem geram eventos de mutação. Proibir serialização integral de DTOs ou entidades na auditoria. Excluir senhas, hashes, JWTs, cookies, headers de autenticação e corpos de request de logs do Spring, BFF, SQL com parâmetros, exceções e artefatos de teste. Erros de unicidade não devem expor valores do banco.

**Custo.** Calcular os três totais numa agregação única sobre as unidades, O(T) para T unidades, com uma visão consistente. Listar por projeção sem join de equipe, índice em `(created_at DESC, id ASC)`, consulta paginada e no máximo uma contagem adicional, sem N+1. OFFSET cresce com a profundidade e a contagem exata pode varrer T linhas. Desativar exige O(U) escritas para U contas da unidade e mantém seus locks até o commit. Medir em base representativa planos, linhas, duração e espera com duas unidades. Evitar locks globais e chamadas externas durante a transação.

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

## Evidências locais de implementação

Em 28/12/2026, o teste `AdministrationTest.plansAndIsolationOfLocks` usou PostgreSQL 17 em Testcontainers com 10.007 unidades e 1.009 contas. A consulta a `pg_stat_statements` mediu três leituras para páginas de 1 e de 100 registros, incluindo uma de autenticação, uma de listagem e uma de contagem. A consulta de resumo é independente.

| Operação | Plano observado com EXPLAIN ANALYZE | Tempo de execução |
| --- | --- | --- |
| Resumo | Seq Scan de 10.007 linhas e Aggregate | 3,598 ms |
| Primeira página de 100 | Index Scan em tenant_page e Limit | 0,458 ms |
| Contagem exata | Seq Scan de 10.007 linhas e Aggregate | 3,160 ms |
| Incremento de auth_version | Seq Scan com 1.000 linhas atingidas e 9 descartadas | 36,709 ms |

O banco escolheu varredura sequencial para a unidade com quase todas as contas. Foi mantido `account_by_tenant` para distribuições mais seletivas. A transição de B via MockMvc terminou em 62 ms enquanto outra conexão mantinha A bloqueada. As corridas de sessão usam a fila de locks observada em `pg_stat_activity` para controlar a ordem. Os números são amostras locais com dados sintéticos e buffers aquecidos. Não representam percentis de produção. O custo de OFFSET profundo e da contagem exata permanece.

As instruções e a matriz de testes estão no [README](../../README.md). O workflow CD-002 depende de push ou pull request para execução remota.

## Decisões fechadas

A V2 nomeia as constraints uq_tenant_slug e uq_account_email. Mapear conflitos pelo nome estruturado, sem analisar texto SQL. Em audit_event exigir tenant_id NOT NULL, CHECK de actor_role nos seis perfis e CHECK de jsonb_typeof(changes) = 'object'. Bloquear UPDATE, DELETE e TRUNCATE por instrução. GET não gera auditoria.

Fuso e slug legados seguem a transição acima. O ADMIN informa a senha temporária sem e-mail automático. O canal de entrega ao titular permanece aberto para implantação. Usar version e 409 sem Idempotency-Key neste slice.

## Fora do slice

Sem gestão de equipe, troca ou redefinição de OWNER pelo ADMIN, edição das configurações da loja, exclusão de unidade, telas de `/gestao`, mesas, cardápio, comandas, KDS, SSE, caixa, impressão, relatórios ou analytics globais. Sem novos privilégios de loja para ADMIN. Permanecem os limites do v1 em réplica única e online definidos em AGENTS.md.

~~~~~~

## README.md

SHA-256 5A491C319FD11375974893AF433E6FEEEA2468A32C9A62A33BBFFB22A28C48B2

~~~~~~
# Comanda Digital

O [CD-002](docs/slices/CD-002.md) acrescenta a administração global de unidades e o primeiro proprietário à autenticação do [CD-001](docs/slices/CD-001.md). A aplicação local usa Docker Desktop com Compose v2, PowerShell e Node.js 24 com npm. As portas 3100 e 8180 devem estar livres. PostgreSQL 17 fica na rede interna do Compose.

## Primeiro acesso

Na raiz, copie o modelo uma vez e preencha o arquivo local antes da partida.

```powershell
Copy-Item .env.example .env
notepad .env
.\iniciar.ps1
```

Use valores independentes e aleatórios para `DB_PASSWORD` e `JWT_SECRET`. Para gerar cada um, execute `node -p "require('node:crypto').randomBytes(32).toString('hex')"` em um terminal privado. Preencha `ADMIN_EMAIL` e `ADMIN_PASSWORD` no primeiro início. Use senha temporária com pelo menos oito caracteres e no máximo 72 bytes UTF-8. No .env, use aspas simples para preservar caracteres como $ e #. Não compartilhe o arquivo nem a saída de docker compose config.

Acesse [Entrar](http://localhost:3100/login) usando exatamente localhost para a origem coincidir. Troque a senha, faça novo login e confira o perfil. A saída encerra todas as sessões da conta. Se a API estiver fora do ar, o BFF apaga o cookie e avisa que a revogação não foi confirmada.

Depois da troca obrigatória, o ADMIN entra em `/admin`. Em **Gerenciar unidades**, cadastre a unidade com fuso regional e o primeiro proprietário. Entregue a senha temporária ao titular fora do sistema. Não há envio automático. O proprietário troca a senha, entra novamente e vê a unidade em `/inicio`. Desativar a unidade invalida todas as sessões da equipe. Reativar exige novo login e preserva contas individualmente inativas.

O Flyway aplica a V2 na partida. Em bases V1 o nome cadastral é preservado, o de exibição recebe o nome sem espaços nas pontas e o slug recebe `unit-<uuid>`. O fuso inicial é `America/Sao_Paulo`. Os horários de criação e edição refletem a migração, pois os originais são desconhecidos. Confira os fusos antes da operação. Não há criação retroativa de proprietários ou eventos.

Depois do provisionamento, remova os valores ADMIN do arquivo e recrie o serviço pelo script. O ADMIN existente é preservado. A mudança de DB_PASSWORD no arquivo não altera a senha de um volume existente. A rotação de JWT_SECRET invalida tokens anteriores.

```powershell
.\iniciar.ps1 -SomenteBackend
Invoke-WebRequest http://localhost:8180/health
docker compose down
```

Para encerrar o Next.js use Ctrl+C. O comando down acima mantém os dados. O script completo executa `npm ci` quando falta `node_modules`. Para atualizar dependências após mudanças no lockfile ou recuperar uma instalação incompleta, use `.\iniciar.ps1 -Reinstalar`. O script define API_URL e APP_ORIGIN durante a execução do Next e restaura os valores anteriores ao sair. Para rodar o frontend em separado, copie o modelo do frontend para .env.local no mesmo diretório. Em produção configure as duas URLs no servidor e use HTTPS. O cookie Secure é obrigatório nesse modo.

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

## Decisões de implementação

O JWT dura **12 horas** por padrão, sem renovação, para cobrir turnos de pizzaria que atravessam a meia-noite. A duração conta a partir do login. Configure `JWT_TTL_HOURS` com um inteiro positivo para novos tokens. Uma validade maior prolonga a exposição de uma sessão esquecida até a revogação ou expiração. `JWT_SECRET` exige pelo menos 32 bytes UTF-8 sem espaços nas pontas.

A consulta por chave primária traz a unidade no mesmo acesso. A busca de login usa e-mail normalizado único. Ambos os caminhos usam índices B-tree, com custo de busca O(log n) e quantidade constante de consultas. O hash BCrypt de custo 11 roda antes da escrita. Tanto a troca quanto a saída exigem conta ativa, versão atual e unidade ativa quando aplicável. A saída altera somente a versão. O PostgreSQL aceita uma única escrita por versão e a sessão perdedora recebe 401. A versão por conta simplifica a revogação e impede sair de um único dispositivo de forma independente.

A escrita administrativa usa JDBC e TransactionTemplate para controlar o lock por unidade, retornar a linha atualizada e traduzir somente as duas violações únicas conhecidas após rollback. A autenticação continua via JPA com Hibernate em validate. O cadastro é atômico com configurações, proprietário e auditoria. Edições e mudanças de situação usam version e 409. Em timeout recarregue a lista antes de decidir se deve repetir. A desativação incrementa auth_version em lote, com custo proporcional às contas atingidas e locks até o commit.

A tela operacional mostra apenas o nome da unidade. A gestão de equipe permanece fora do slice. A conta inicial depende de uma única réplica. Antes de mudar esse modelo, rever a concorrência do provisionamento.

~~~~~~

## docker-compose.yml

SHA-256 446AD1DE9EFC573EB5659DBCE1DFEB96B253FF5896AA598F07FE4597F3412A40

~~~~~~
services:
  db:
    image: postgres:17-alpine
    environment:
      POSTGRES_DB: comanda
      POSTGRES_USER: comanda
      POSTGRES_PASSWORD: ${DB_PASSWORD:?Defina DB_PASSWORD}
    volumes:
      - data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD", "pg_isready", "-U", "comanda", "-d", "comanda"]
      interval: 3s
      timeout: 3s
      retries: 20
  api:
    build: ./comanda-digital-backend
    depends_on:
      db:
        condition: service_healthy
    ports:
      - "127.0.0.1:${CD_API_PORT:-8180}:8180"
    environment:
      DB_URL: jdbc:postgresql://db:5432/comanda
      DB_USER: comanda
      DB_PASSWORD: ${DB_PASSWORD:?Defina DB_PASSWORD}
      JWT_SECRET: ${JWT_SECRET:?Defina JWT_SECRET}
      JWT_TTL_HOURS: ${JWT_TTL_HOURS:-12}
      ADMIN_EMAIL: ${ADMIN_EMAIL:-}
      ADMIN_PASSWORD: ${ADMIN_PASSWORD:-}
volumes:
  data:

~~~~~~

## iniciar.ps1

SHA-256 FF06F9420215A7C258B6261F3715C4FB568A444CAF4D3B510BA98240DA662A97

~~~~~~
#Requires -Version 5.1
param([switch]$SomenteBackend, [switch]$Reinstalar)
$ErrorActionPreference = 'Stop'
$previous = @{}
$apiPort = if ($env:CD_API_PORT) { [int]$env:CD_API_PORT } else { 8180 }
Push-Location $PSScriptRoot
try {
    if (!$SomenteBackend) {
        if (!(Get-Command npm.cmd -ErrorAction SilentlyContinue)) { throw 'Instale Node.js 24 com npm.' }
        $probe = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Any, 3100)
        try {
            if ([Net.Sockets.Socket]::OSSupportsIPv6) {
                $probe = [Net.Sockets.TcpListener]::new([Net.IPAddress]::IPv6Any, 3100)
                $probe.Server.DualMode = $true
            }
            $probe.ExclusiveAddressUse = $true
            $probe.Start()
        } catch { throw 'Porta 3100 indisponivel. Libere a porta ou use -SomenteBackend.' }
        finally { $probe.Stop() }
    }
    if (!(Get-Command docker -ErrorAction SilentlyContinue)) { throw 'Instale o Docker Desktop.' }
    if (!(Test-Path .env) -and (!$env:DB_PASSWORD -or !$env:JWT_SECRET)) {
        throw 'Copie .env.example para .env e configure DB_PASSWORD, JWT_SECRET e o primeiro ADMIN.'
    }
    $configuration = docker compose config --format json
    if ($LASTEXITCODE) { throw 'Confira o Docker Compose e as variaveis em .env.' }
    $settings = (($configuration -join "`n") | ConvertFrom-Json).services.api.environment
    if ($settings.JWT_SECRET -cne $settings.JWT_SECRET.Trim() -or [Text.Encoding]::UTF8.GetByteCount($settings.JWT_SECRET) -lt 32) {
        throw 'JWT_SECRET requer pelo menos 32 bytes UTF-8 e nao aceita espacos nas pontas.'
    }
    $hours = 0
    if (![int]::TryParse($settings.JWT_TTL_HOURS, [ref]$hours) -or $hours -le 0) {
        throw 'Defina JWT_TTL_HOURS como um numero inteiro positivo.'
    }
    if (!$settings.DB_PASSWORD.Trim()) { throw 'Defina DB_PASSWORD.' }
    if ($settings.ADMIN_PASSWORD -and ($settings.ADMIN_PASSWORD.Length -lt 8 -or [Text.Encoding]::UTF8.GetByteCount($settings.ADMIN_PASSWORD) -gt 72)) {
        throw 'ADMIN_PASSWORD requer pelo menos 8 caracteres e no maximo 72 bytes.'
    }
    docker info --format '{{.ServerVersion}}'
    if ($LASTEXITCODE) { throw 'Inicie o Docker Desktop e confira o acesso ao motor.' }
    docker compose up -d --build --wait --wait-timeout 180
    if ($LASTEXITCODE) {
        throw 'Banco ou API indisponivel. Confira porta 8180, DB_PASSWORD, JWT_SECRET (32 bytes) e ADMIN_EMAIL e ADMIN_PASSWORD no primeiro acesso. Consulte docker compose logs api.'
    }
    Write-Host "API pronta em http://localhost:$apiPort/health"
    if (!$SomenteBackend) {
        Set-Location comanda-digital-frontend
        # As credenciais da API nao devem chegar aos processos do npm e do Next.
        foreach ($key in 'DB_PASSWORD','ADMIN_PASSWORD','ADMIN_EMAIL','JWT_SECRET','API_URL','APP_ORIGIN') {
            $previous[$key] = [Environment]::GetEnvironmentVariable($key)
            [Environment]::SetEnvironmentVariable($key, $null)
        }
        $env:API_URL = "http://127.0.0.1:$apiPort"
        $env:APP_ORIGIN = 'http://localhost:3100'
        if ($Reinstalar -or !(Test-Path -LiteralPath node_modules -PathType Container)) {
            npm.cmd ci
            if ($LASTEXITCODE) { throw 'Falha ao instalar dependencias do frontend.' }
        }
        Write-Host 'Acesse http://localhost:3100/login'
        npm.cmd run dev
        if ($LASTEXITCODE) { throw 'Falha no Next.js. Confira a porta 3100 e a versao do Node.js.' }
    }
} finally {
    foreach ($key in $previous.Keys) { [Environment]::SetEnvironmentVariable($key, $previous[$key]) }
    Pop-Location
}

~~~~~~

## testar-e2e.ps1

SHA-256 4BD722D46F5C7B022C46937396EA94C96FEB65567B426D7D6E2ADBEA83D9C66E

~~~~~~
#Requires -Version 7.0
param([switch]$Desenvolvimento)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
$keys = 'DB_PASSWORD','JWT_SECRET','ADMIN_EMAIL','ADMIN_PASSWORD','COMPOSE_PROJECT_NAME','CD_E2E_DEV','CD_API_PORT','CD_WEB_PORT'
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
    foreach ($key in $keys) { [Environment]::SetEnvironmentVariable($key, $previous[$key]) }
    Pop-Location
}
if ($Desenvolvimento -and (Get-NetTCPConnection -LocalPort 3100 -State Listen -ErrorAction SilentlyContinue)) {
    throw 'A porta 3100 continua ocupada depois da jornada de desenvolvimento.'
}

~~~~~~

## .github/workflows/ci.yml

SHA-256 3C799CE52440D44EB76B8B28B183DA4B08D10C60B145697AB4F3A78676F361B2

~~~~~~
name: CD-002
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
      - name: Ambiente descartável, reinício e jornadas desktop e móvel
        shell: pwsh
        run: ./testar-e2e.ps1

~~~~~~

## comanda-digital-backend/Dockerfile

SHA-256 C4C61033CB32E0E1C9E3BB6BAF7C9DFC63F1E8B5A781E0805FF7049F59DC3570

~~~~~~
FROM eclipse-temurin:21-jdk AS build
WORKDIR /build
COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY src src
RUN --mount=type=cache,target=/root/.m2 sh mvnw -B -Dmaven.test.skip=true package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/*.jar api.jar
USER 10001:10001
EXPOSE 8180
HEALTHCHECK --interval=5s --timeout=4s --start-period=60s --retries=12 \
  CMD ["bash","-ec","exec 3<>/dev/tcp/127.0.0.1/8180; printf 'GET /health HTTP/1.0\\r\\nHost: localhost\\r\\n\\r\\n' >&3; read -r protocol status rest <&3; test \"$status\" = 200"]
ENTRYPOINT ["java","-jar","api.jar"]

~~~~~~

## comanda-digital-backend/pom.xml

SHA-256 40F158D1124B8BAEC287967E4CCFB199B8D853BA7C679397558B38356C9D8185

~~~~~~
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

## comanda-digital-frontend/package.json

SHA-256 C4FA59D4ED61729F5B9FB671838E97F3DF9B32D21C737F9376AFABB36BCB6A0C

~~~~~~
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

## comanda-digital-backend/src/main/java/br/com/comanda/Application.java

SHA-256 A4310821BE9AA43BB79FB9E0C0B5EECB2687E46F3315969C7858BCD7DBA31A99

~~~~~~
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

SHA-256 357C6CFF4AC888D79E0B70F7339FB1C20FCCAF99F3BB80A488E49B9709B3E689

~~~~~~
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
        jdbc.update("""
            insert into audit_event (id,tenant_id,actor_id,actor_role,action,target_type,target_id,correlation_id,changes)
            values (?,?,?,?,?,'TENANT',?,?,?::jsonb)
            """, UUID.randomUUID(), target, command.actor(), command.role(), action, target,
                command.correlation(), mapper.writeValueAsString(changes));
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Account.java

SHA-256 DE7B44FD4C2CE95A4B89B178EE377DE50704A73CA262D592DD4DB07F76FE1903

~~~~~~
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
    @ManyToOne(fetch = FetchType.LAZY) Tenant tenant;

    public UUID id() { return id; }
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

SHA-256 F068A8994D4523ED65D9D307E20A18AA3AB3F2B853636E34756A90F3B8126A3D

~~~~~~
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

## comanda-digital-backend/src/main/java/br/com/comanda/identity/AuthController.java

SHA-256 ACEF62EEB0740688396F321522A581DF38763F25D4DDC3303EB7CE1B5CE571E3

~~~~~~
package br.com.comanda.identity;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
class AuthController {
    private final Accounts accounts;
    private final Tokens tokens;
    private final PasswordEncoder encoder;
    private final String fallback;

    AuthController(Accounts accounts, Tokens tokens, PasswordEncoder encoder) {
        this.accounts = accounts;
        this.tokens = tokens;
        this.encoder = encoder;
        fallback = encoder.encode(UUID.randomUUID().toString());
    }

    record Login(@Email @NotBlank @Size(max = 254) String email, @NotBlank String password) {
        Login { email = Passwords.normalize(email); }
    }

    record Change(@NotBlank String currentPassword, @NotBlank String newPassword) {}

    @PostMapping("/login")
    ResponseEntity<?> login(@Valid @RequestBody Login input) {
        Account account = accounts.findByEmail(input.email()).orElse(null);
        if (!Passwords.valid(input.password())
                || !encoder.matches(input.password(), account == null ? fallback : account.passwordHash)
                || account == null || !account.enabled()) {
            return ResponseEntity.status(401).body(new Errors.Problem("INVALID_CREDENTIALS", "E-mail ou senha inválidos.", null));
        }
        return ResponseEntity.ok(tokens.issue(account));
    }

    @GetMapping("/me")
    Identity me(@AuthenticationPrincipal Account account) {
        return account.identity();
    }

    @PostMapping("/change-password")
    ResponseEntity<?> change(@AuthenticationPrincipal Account account, @Valid @RequestBody Change input) {
        if (!Passwords.valid(input.currentPassword()) || !encoder.matches(input.currentPassword(), account.passwordHash)) {
            return Errors.validation(Map.of("currentPassword", "Senha atual incorreta."));
        }
        if (!Passwords.valid(input.newPassword()) || input.newPassword().equals(input.currentPassword())) {
            return Errors.validation(Map.of("newPassword", "Use uma senha diferente, com pelo menos 8 caracteres e até 72 bytes."));
        }
        return mutationResult(accounts.rotatePassword(account.id, account.authVersion, encoder.encode(input.newPassword())));
    }

    @PostMapping("/logout")
    ResponseEntity<?> logout(@AuthenticationPrincipal Account account, @RequestBody(required = false) byte[] body) {
        if (body != null && body.length != 0) return Errors.validation(null);
        return mutationResult(accounts.revokeSession(account.id, account.authVersion));
    }

    private ResponseEntity<?> mutationResult(int updated) {
        if (updated != 1) {
            return ResponseEntity.status(401).body(Errors.INVALID);
        }
        return ResponseEntity.noContent().build();
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Bootstrap.java

SHA-256 83F7BF5E9F876423747AFD2D29A7E07CA2279F70CAAC56F27B8BE0AF08312F8F

~~~~~~
package br.com.comanda.identity;

import jakarta.validation.Validator;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
record Bootstrap(Accounts accounts, PasswordEncoder encoder, Environment env, Validator validator)
        implements ApplicationRunner {
    record Address(@NotBlank @Email @Size(max = 254) String email) {}

    @Override
    public void run(ApplicationArguments args) {
        if (accounts.existsByRole("ADMIN")) return;
        String email = Passwords.normalize(env.getProperty("ADMIN_EMAIL"));
        String password = env.getProperty("ADMIN_PASSWORD");
        if (!validator.validate(new Address(email)).isEmpty() || !Passwords.valid(password)
                || accounts.findByEmail(email).isPresent()) {
            throw new IllegalStateException("Verifique ADMIN_EMAIL e ADMIN_PASSWORD para o primeiro acesso.");
        }
        Account admin = new Account();
        admin.id = UUID.randomUUID();
        admin.name = "Administrador";
        admin.email = email;
        admin.passwordHash = encoder.encode(password);
        admin.active = true;
        admin.mustChangePassword = true;
        admin.role = "ADMIN";
        accounts.save(admin);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Errors.java

SHA-256 9D42352FFB5F2C3D243C4FC7CC87F1BA4AE6DD762468F351A590BEA829196155

~~~~~~
package br.com.comanda.identity;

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
class Errors {
    private static final Logger log = LoggerFactory.getLogger(Errors.class);
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record Problem(String code, String message, Map<String, String> fields) {}

    static final Problem INVALID = new Problem("INVALID_SESSION", "Sessão inválida. Entre novamente.", null);
    static final Problem UNAVAILABLE = new Problem("UNAVAILABLE", "Serviço indisponível. Tente novamente.", null);

    static void write(HttpServletResponse response, int status, Problem problem, ObjectMapper mapper) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setHeader("Cache-Control", "no-store");
        mapper.writeValue(response.getOutputStream(), problem);
    }

    static ResponseEntity<Problem> validation(Map<String, String> fields) {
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

    @ExceptionHandler(Exception.class)
    ResponseEntity<Problem> failure(Exception ex) {
        return serverFailure(ex);
    }

    static ResponseEntity<Problem> serverFailure(Exception ex) {
        // A mensagem e a cadeia de causas podem conter parâmetros da requisição ou do SQL.
        log.error("Falha no servidor ({})", ex.getClass().getName());
        if (ex instanceof DataAccessException || ex instanceof CannotCreateTransactionException) {
            return ResponseEntity.status(503).body(UNAVAILABLE);
        }
        return ResponseEntity.status(500).body(new Problem("INTERNAL_ERROR", "Erro interno. Tente novamente.", null));
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Health.java

SHA-256 64BECCEBD124A160F4A6541C643D0337A24DEDE92EF4644057B29F8C1F716139

~~~~~~
package br.com.comanda.identity;

import org.springframework.boot.availability.ApplicationAvailability;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
record Health(ApplicationAvailability availability, JdbcTemplate jdbc) {
    @GetMapping("/health")
    ResponseEntity<Void> health() {
        if (availability.getReadinessState() != ReadinessState.ACCEPTING_TRAFFIC) {
            return ResponseEntity.status(503).build();
        }
        jdbc.queryForObject("select 1", Integer.class);
        return ResponseEntity.ok().build();
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/OwnerAccounts.java

SHA-256 8CAE4AE90BE888CA94DED0A27CD765A3DB9DE2BF4EE7A3F372B9F7D667C76C6E

~~~~~~
package br.com.comanda.identity;

import jakarta.validation.constraints.*;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public record OwnerAccounts(JdbcTemplate jdbc, PasswordEncoder encoder) {
    public record Input(@NotBlank String name, @NotBlank @Email @Size(max=254) String email,
                        @NotNull String temporaryPassword) {
        public Input { email = Passwords.normalize(email); }
        @Override public String toString() { return "OwnerInput"; }
    }

    public boolean valid(Input owner) {
        return Passwords.valid(owner.temporaryPassword());
    }

    public String hash(Input owner) {
        return encoder.encode(owner.temporaryPassword());
    }

    public UUID create(UUID tenant, Input owner, String hash) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
            insert into user_account (id,tenant_id,name,email,password_hash,role,active,must_change_password)
            values (?,?,?,?,?,'OWNER',true,true)
            """, id, tenant, owner.name(), owner.email(), hash);
        return id;
    }

    public int revokeAll(UUID tenant) {
        return jdbc.update("update user_account set auth_version=auth_version+1 where tenant_id=?", tenant);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Passwords.java

SHA-256 CF591DC0FF656251C2EA36E1E69EA077E04A2888ECCCE93D360F909C6C75BC21

~~~~~~
package br.com.comanda.identity;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

final class Passwords {
    static boolean valid(String value) {
        return value != null && !value.isBlank() && value.codePointCount(0, value.length()) >= 8
                && StandardCharsets.UTF_8.newEncoder().canEncode(value)
                && value.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    static String normalize(String email) {
        return email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Security.java

SHA-256 631DDC67E915958A0424EB22BE19BE0EF8902E18FDEB3D1907C2A6581C961A54

~~~~~~
package br.com.comanda.identity;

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
    @Bean
    BCryptPasswordEncoder encoder() {
        return new BCryptPasswordEncoder(11);
    }

    @Bean
    SecurityFilterChain chain(HttpSecurity http, Tokens tokens, ObjectMapper mapper) throws Exception {
        // A API aceita apenas Bearer. A validação de origem do cookie ocorre no BFF.
        return http.csrf(c -> c.disable()).logout(c -> c.disable()).requestCache(c -> c.disable())
                .sessionManagement(c -> c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(new Bearer(tokens, mapper), AnonymousAuthenticationFilter.class)
                .authorizeHttpRequests(c -> c
                        .requestMatchers(HttpMethod.GET, "/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/auth/me").authenticated()
                        .requestMatchers(HttpMethod.POST, "/auth/change-password", "/auth/logout").authenticated()
                        .requestMatchers(HttpMethod.GET, "/admin/summary", "/admin/tenants").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/admin/tenants").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/admin/tenants/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/admin/tenants/{id}/status").hasRole("ADMIN")
                        .anyRequest().denyAll())
                .exceptionHandling(c -> c
                        .authenticationEntryPoint((req, res, ex) -> Errors.write(res, 401, Errors.INVALID, mapper))
                        .accessDeniedHandler((req, res, ex) -> Errors.write(res, 403,
                                new Errors.Problem("FORBIDDEN", "Acesso negado.", null), mapper)))
                .build();
    }

    static class Bearer extends OncePerRequestFilter {
        private final Tokens tokens;
        private final ObjectMapper mapper;

        Bearer(Tokens tokens, ObjectMapper mapper) {
            this.tokens = tokens;
            this.mapper = mapper;
        }

        @Override
        protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
                throws ServletException, IOException {
            String path = req.getRequestURI();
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

## comanda-digital-backend/src/main/java/br/com/comanda/identity/StrictJson.java

SHA-256 3B72B661BCD5B818A7DF3C3DE13570B4CC46E61DD9C00954C9B5E27D50311753

~~~~~~
package br.com.comanda.identity;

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
        return builder -> builder.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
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

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Tokens.java

SHA-256 1896F1B2D3C64D4BC554A673416331ADCCEF4F0455A52110B90A9C5AF8FCD44C

~~~~~~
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
                    .orElse(null);
        } catch (JWTVerificationException | IllegalArgumentException e) {
            return null;
        }
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/Failure.java

SHA-256 FCC6E6FD686352341C6CF1AA1C6395B487D02E6319DEF92609F06D5DDAE0ED10

~~~~~~
package br.com.comanda.tenant;

import java.util.Map;

final class Failure extends RuntimeException {
    final int status;
    final Map<String,?> problem;

    Failure(int status, String code, String message) {
        this.status = status;
        problem = Map.of("code", code, "message", message);
    }

    private Failure(String field) {
        status = 400;
        problem = Map.of("code", "VALIDATION_ERROR", "message", "Confira os dados informados.",
                "fields", Map.of(field, "Confira este campo."));
    }

    static Failure invalid(String field) { return new Failure(field); }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/Tenant.java

SHA-256 5C6A9FF5C0931152F2D5C12F23A5A92D4096D525D4F8544A0F55881304B92A6C

~~~~~~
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

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/TenantController.java

SHA-256 FC609021EF6343554B3F396E67BE06FA82C6F5E73428F71CE7114713D0E7AC61

~~~~~~
package br.com.comanda.tenant;

import br.com.comanda.identity.Account;
import br.com.comanda.identity.OwnerAccounts.Input;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import br.com.comanda.audit.Audit.Command;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequestMapping("/admin")
record TenantController(TenantService service) {
    private Command command(Account actor) {
        return new Command(actor.id(), actor.role(), UUID.randomUUID());
    }

    record Create(@NotNull String name, @NotNull String displayName, @NotNull String slug,
                  @NotNull String timezone, @NotNull @Valid Input owner) {}
    record Edit(@NotNull String name, @NotNull String displayName, @NotNull String slug,
                @NotNull String timezone, @NotNull @PositiveOrZero Long version) {}
    record Status(@NotNull Boolean active, @NotNull @PositiveOrZero Long version) {}

    private UUID id(String value) {
        if (!value.matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}")) throw Failure.invalid("id");
        return UUID.fromString(value);
    }

    private int number(MultiValueMap<String,String> query, String key, int fallback, int min, int max) {
        if (!query.containsKey(key)) return fallback;
        String value = query.getFirst(key);
        if (query.get(key).size() != 1 || value == null || !value.matches("[0-9]{1,8}")) throw Failure.invalid(key);
        int number = Integer.parseInt(value);
        if (number < min || number > max) throw Failure.invalid(key);
        return number;
    }

    private void noQuery(Map<String,?> query) {
        if (!query.isEmpty()) throw Failure.invalid("query");
    }

    @GetMapping("/summary")
    Object summary(@RequestParam MultiValueMap<String,String> query) {
        noQuery(query);
        return service.summary();
    }

    @GetMapping("/tenants")
    Object list(@RequestParam MultiValueMap<String,String> query) {
        if (!Set.of("page","size").containsAll(query.keySet())) throw Failure.invalid("query");
        return service.list(number(query,"page",0,0,Integer.MAX_VALUE / 100), number(query,"size",20,1,100));
    }

    @PostMapping("/tenants")
    ResponseEntity<?> create(@AuthenticationPrincipal Account actor, @Valid @RequestBody Create body,
                             @RequestParam MultiValueMap<String,String> query) {
        noQuery(query);
        TenantDetails.validateName(body.owner.name(), "owner.name");
        var details = new TenantDetails(body.name, body.displayName, body.slug, body.timezone);
        return ResponseEntity.status(201).body(service.create(command(actor), details, body.owner));
    }

    @PutMapping("/tenants/{id}")
    Object edit(@AuthenticationPrincipal Account actor, @PathVariable String id, @Valid @RequestBody Edit body,
                @RequestParam MultiValueMap<String,String> query) {
        noQuery(query);
        return service.edit(command(actor), id(id), body.version,
                new TenantDetails(body.name, body.displayName, body.slug, body.timezone));
    }

    @PatchMapping("/tenants/{id}/status")
    Object status(@AuthenticationPrincipal Account actor, @PathVariable String id, @Valid @RequestBody Status body,
                  @RequestParam MultiValueMap<String,String> query) {
        noQuery(query);
        return service.status(command(actor), id(id), body.version, body.active);
    }

    @ExceptionHandler(Failure.class)
    ResponseEntity<?> failure(Failure failure) {
        return ResponseEntity.status(failure.status).body(failure.problem);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/TenantDetails.java

SHA-256 D1DD2E81DB25031BB4E6D340CC340D055E291EDB528500D6041CCF1AD303E29D

~~~~~~
package br.com.comanda.tenant;

import java.time.ZoneId;
import java.util.Locale;
import java.util.Set;

record TenantDetails(String name, String displayName, String slug, String timezone) {
    private static final Set<String> ZONES = ZoneId.getAvailableZoneIds();

    TenantDetails {
        validateName(name, "name");
        validateName(displayName, "displayName");
        slug = slug.strip().toLowerCase(Locale.ROOT);
        if (slug.length() > 63 || !slug.matches("[a-z0-9]+(-[a-z0-9]+)*")) throw Failure.invalid("slug");
        if (timezone.length() > 100 || !timezone.contains("/") || timezone.startsWith("Etc/")
                || timezone.startsWith("SystemV/") || !ZONES.contains(timezone)) throw Failure.invalid("timezone");
    }

    static void validateName(String value, String field) {
        if (!value.matches("(?U)\\S(?:.*\\S)?") || value.codePointCount(0, value.length()) > 150
                || value.codePoints().anyMatch(c -> Character.isISOControl(c) || Character.getType(c) == Character.SURROGATE))
            throw Failure.invalid(field);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/TenantService.java

SHA-256 3809B8B279515065BC38DD70CB5F5FB6B8B38BA1B7BC7EC0E2AA8763D8DAFE9E

~~~~~~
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
record TenantService(JdbcTemplate jdbc, TransactionTemplate tx, OwnerAccounts owners, Audit audit) {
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
            if (!active) changes.put("affectedAccounts",owners.revokeAll(id));
            audit.tenant(actor,id,active ? "TENANT_ACTIVATED" : "TENANT_DEACTIVATED",changes);
            return next;
        });
    }
}

~~~~~~

## comanda-digital-backend/src/main/resources/application.properties

SHA-256 A62DECD60FE77CD48AB4C98E6309E2563FECF72621849193646083A65AACFF15

~~~~~~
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

SHA-256 E3E3BA93C909AAD874C6B44B2BF60F96F27335F3239C667288DCA54EF381AF83

~~~~~~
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

SHA-256 D3CDA37D6F77B06C06D306864B01DCE592606AB20DDFF29513504143C3E2EE17

~~~~~~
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

## comanda-digital-backend/src/test/java/br/com/comanda/identity/AdministrationTest.java

SHA-256 EC08FB6A3200F1972D3AABB6E287389A702877193DBA6F309E82DF8A07E964FF

~~~~~~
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
        var upgrade = Flyway.configure().dataSource(dataSource).schemas("legacy").load();
        assertEquals(1,upgrade.migrate().migrationsExecuted);
        assertEquals(0,upgrade.migrate().migrationsExecuted);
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

    @Test @Timeout(60) void plansAndIsolationOfLocks() throws Exception {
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

SHA-256 6B4001882EEA5EBF04E212A101DCD1F59387D7762487B607749D1B4F21978543

~~~~~~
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
                    .addFilterBefore(new Security.Bearer(tokens,mapper),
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

## comanda-digital-backend/src/test/java/br/com/comanda/identity/ErrorsTest.java

SHA-256 C0F2DFDFB388594523AC5CA1F83C86C2D1C7CBCFC6766FDFB8DD514B98CC4F6F

~~~~~~
package br.com.comanda.identity;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(OutputCaptureExtension.class)
class ErrorsTest {
    @Test void separatesFailuresWithoutLoggingExceptionMessages(CapturedOutput output) {
        String sensitive = UUID.randomUUID().toString();
        var unavailable = Errors.serverFailure(new DataAccessResourceFailureException(sensitive));
        var integrity = Errors.serverFailure(new org.springframework.dao.DataIntegrityViolationException(sensitive));
        assertFalse(integrity.getBody().toString().contains(sensitive));
        var internal = Errors.serverFailure(new IllegalStateException(sensitive));
        assertEquals(503, unavailable.getStatusCode().value());
        assertEquals("UNAVAILABLE", unavailable.getBody().code());
        assertEquals(500, internal.getStatusCode().value());
        assertEquals("INTERNAL_ERROR", internal.getBody().code());
        assertTrue(output.getAll().contains("ERROR"));
        assertTrue(output.getAll().contains("IllegalStateException"));
        assertFalse(output.getAll().contains(sensitive));
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/PasswordsTest.java

SHA-256 80C52BF23EE30A8A0050FA3ABF26845EBC958B79695DDE49AB5BC82BB29CD204

~~~~~~
package br.com.comanda.identity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordsTest {
    @Test void bcryptLimits() {
        assertTrue(Passwords.valid("😀".repeat(18)));
        assertFalse(Passwords.valid("😀".repeat(19)));
        assertFalse(Passwords.valid("abcdefgh" + Character.MIN_HIGH_SURROGATE));
        assertTrue(Passwords.valid("á".repeat(36)));
        assertFalse(Passwords.valid("á".repeat(36) + "a"));
        assertFalse(Passwords.valid("😀".repeat(7)));
        assertFalse(Passwords.valid(" ".repeat(10)));
        assertEquals("a@b.test", Passwords.normalize(" A@B.test "));
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/SessionTest.java

SHA-256 689221C5BEB6A2F15BC0231CE339DE3384E259A959A28CA62EEEAF7F3B447505

~~~~~~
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
        assertEquals(2, sql.queryForObject("select count(*) from flyway_schema_history where success", Integer.class));
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/TokensTest.java

SHA-256 587ABBFBB0E4FEAD8BE9F0F1F6144964CFC86F9531ADF97CD6815BEF1E11536F

~~~~~~
package br.com.comanda.identity;

import com.auth0.jwt.JWT;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TokensTest {
    @Test void validatesUtf8BytesAndWhitespace() {
        String key = "é".repeat(16);
        for (String invalid : new String[]{"x".repeat(31), " " + key, key + " ", key + "\t"}) {
            assertThrows(IllegalStateException.class, () -> new Tokens(invalid, 12, null));
        }
        assertDoesNotThrow(() -> new Tokens(key, 12, null));
        assertThrows(IllegalStateException.class, () -> new Tokens(key, 0, null));
    }

    @Test void expiryUsesConfiguredHours() {
        var tokens = new Tokens(UUID.randomUUID().toString(), 3, null);
        var admin = new Account();
        admin.id = UUID.randomUUID();
        admin.role = "ADMIN";
        long start = Instant.now().getEpochSecond();
        var result = tokens.issue(admin);
        assertEquals(result.expiresAt(), JWT.decode(result.token()).getExpiresAtAsInstant().getEpochSecond());
        assertTrue(result.expiresAt() >= start + 10800);
        assertTrue(result.expiresAt() <= Instant.now().getEpochSecond() + 10800);
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/tenant/TransitionTest.java

SHA-256 0DB3695DD3A26F050A3ABD0EC6D45FB0A44CAE26B9D3F396EBA8A14E6DEF1B69

~~~~~~
package br.com.comanda.tenant;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransitionTest {
    @Test void requiresCurrentVersionAndOppositeState() {
        for (boolean active : new boolean[]{true,false}) {
            var row = new TenantService.View(null,null,null,null,null,active,2,null,null);
            row.check(2);
            row.transition(!active);
            assertEquals("STALE_VERSION", assertThrows(Failure.class, () -> row.check(1)).problem.get("code"));
            assertEquals("INVALID_TRANSITION", assertThrows(Failure.class, () -> row.transition(active)).problem.get("code"));
        }
    }
}

~~~~~~

## comanda-digital-frontend/eslint.config.mjs

SHA-256 83031129EF6EF0B5A4C97BFB664D38A5936E1E23F8ABF3633B1E0039723743F1

~~~~~~
import next from "eslint-config-next/core-web-vitals";
import typescript from "eslint-config-next/typescript";
const config = [...next, ...typescript, { ignores: [".next/**","next-env.d.ts","test-results/**"] }];
export default config;

~~~~~~

## comanda-digital-frontend/next.config.ts

SHA-256 6810FE3A04B36CC7B64DB08D79E910944734EBCCE6AAF57EDB59941D64CCDCB3

~~~~~~
import type { NextConfig } from "next";

// O repositório mantém suas instruções na raiz.
const config: NextConfig = {
  agentRules: false,
  experimental: { agentUpgrade: false },
};

export default config;

~~~~~~

## comanda-digital-frontend/playwright.config.ts

SHA-256 7F7DA5EFBD461C69EE64FF046F2045CDB1D6E95F0415F1130E6DFF8731A43828

~~~~~~
import { defineConfig } from "@playwright/test";
const port = Number(process.env.CD_WEB_PORT ?? 3100);
const baseURL = "http://localhost:" + port;
export default defineConfig({
  testDir: "tests/e2e",
  timeout: 180000,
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

## comanda-digital-frontend/postcss.config.mjs

SHA-256 B783348D5618047D0F37E12ACD15C5A2C5F02809D8711E0764C9CEA52750346C

~~~~~~
const config = { plugins: { "@tailwindcss/postcss": {} } };
export default config;

~~~~~~

## comanda-digital-frontend/src/access.ts

SHA-256 CA7A0F735BFF42F864FFD5D5E8610D6AC8A9B6C956550A1F6FF9C8E604EDC9E4

~~~~~~
import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import { backend, cookieName, destination, identity } from "./session";

export async function access(page: "login" | "change" | "home" | "admin") {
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
  if (target !== (page === "home" ? "/inicio" : "/" + page)) redirect(target);
  return user;
}

~~~~~~

## comanda-digital-frontend/src/app/admin/dashboard.tsx

SHA-256 6B491871A9316B58FCFB27C6C4672EB54B0E9657D5DAD691B8F775F30F724C76

~~~~~~
"use client";

import { useEffect, useRef, useState } from "react";
import { Logout } from "../../components";
import type { Page, Summary, Tenant } from "../../contracts";
import { Editor, type Operation } from "./editor";

function Totals({ data }: { data: Summary }) {
  return <dl className="totals">
    <div><dt>Cadastradas</dt><dd>{data.totalTenants}</dd></div>
    <div><dt>Ativas</dt><dd>{data.activeTenants}</dd></div>
    <div><dt>Inativas</dt><dd>{data.inactiveTenants}</dd></div>
  </dl>;
}

function Units({ data, open, go }: {
  data: Page; open: (action: Operation) => void; go: (page: number) => void;
}) {
  const actions = (unit: Tenant) => <>
    <button onClick={() => open({ type:"edit", unit })}>Editar</button>
    <button onClick={() => open({ type:"status", unit })}>{unit.active ? "Desativar" : "Ativar"}</button>
  </>;
  if (!data.totalElements) return <p>Nenhuma unidade cadastrada. Use “Cadastrar unidade” para começar.</p>;
  return <>
    <table aria-label="Unidades cadastradas">
      <thead><tr><th>Unidade</th><th>Slug</th><th>Fuso horário</th><th>Situação</th><th>Ações</th></tr></thead>
      <tbody>{data.items.map(unit => <tr key={unit.id}>
        <th scope="row"><strong>{unit.displayName}</strong><br />{unit.name}</th>
        <td data-label="Slug">{unit.slug}</td>
        <td data-label="Fuso">{unit.timezone}</td>
        <td><span className={unit.active ? "live" : "inactive"}>{unit.active ? "Ativa" : "Inativa"}</span></td>
        <td><div className="actions">{actions(unit)}</div></td>
      </tr>)}</tbody>
    </table>
    <nav aria-label="Paginação">
      <button disabled={!data.page} onClick={() => go(data.page - 1)}>Anterior</button>
      Página {data.page + 1} de {Math.ceil(data.totalElements / data.size)}
      <button disabled={(data.page+1)*data.size >= data.totalElements} onClick={() => go(data.page + 1)}>Próxima</button>
    </nav>
  </>;
}

export function Dashboard({ name, companies = false }: { name: string; companies?: boolean }) {
  const [data, setData] = useState<Summary | Page | null>();
  const [page, setPage] = useState(0);
  const [revision, setRevision] = useState(0);
  const [operation, open] = useState<Operation>();
  const [notice, notify] = useState("");
  const heading = useRef<HTMLHeadingElement>(null);
  useEffect(() => {
    const controller = new AbortController();
    const path = companies ? "/api/admin/tenants?page=" + page : "/api/admin/summary";
    fetch(path, { cache:"no-store", signal:controller.signal }).then(async response => {
      if (response.status === 401) return location.replace("/login");
      if (response.status === 403) return location.reload();
      if (!response.ok) throw new Error();
      const result = await response.json();
      if (!controller.signal.aborted) setData(result);
    }).catch(() => { if (!controller.signal.aborted) setData(null); });
    function restore(event: PageTransitionEvent) {
      if (event.persisted) location.reload();
    }
    window.addEventListener("pageshow", restore);
    return () => {
      controller.abort();
      window.removeEventListener("pageshow", restore);
    };
  }, [companies, page, revision]);

  function reload(index: number, message = "") {
    open(undefined);
    setData(undefined);
    notify(message);
    setPage(index);
    setRevision(value => value + 1);
    heading.current?.focus();
  }

  return <div className="admin">
    <nav aria-label="Conta"><span>{name} · <strong>Administrador global</strong></span>
      <div className="actions"><a href="/alterar-senha">Alterar senha</a><Logout /></div>
    </nav>
    {companies && <a href="/admin">← Voltar ao resumo</a>}
    <div className="toolbar">
      <h1 ref={heading} tabIndex={-1}>{companies ? "Unidades" : "Resumo de unidades"}</h1>
      {companies ? <button className="primary" disabled={!data} onClick={() => open({type:"create"})}>Cadastrar unidade</button>
        : <a className="primary" href="/admin/empresas">Gerenciar unidades</a>}
    </div>
    {notice && <p role="status">{notice}</p>}
    {data === undefined ? <p role="status">Carregando…</p> : !data ? <>
      <p role="alert">Não foi possível carregar os dados.</p>
      <button onClick={() => reload(page)}>Tentar novamente</button>
    </> : "items" in data ? <Units data={data} open={open} go={reload} /> : <Totals data={data} />}
    {operation && <Editor action={operation} cancel={() => open(undefined)}
      refresh={message => reload(operation.type === "create" ? 0 : page, message)} />}
  </div>;
}

~~~~~~

## comanda-digital-frontend/src/app/admin/editor.tsx

SHA-256 698175C00DD62E558DDEE19497DDDEA07FDF35CF6A8D1FCECDFBFBE47939B3FA

~~~~~~
"use client";

import { type FormEvent, useEffect, useRef, useState } from "react";
import type { Tenant } from "../../contracts";
import { Submit } from "../../components";

export type Operation = { type:"create"; unit?: undefined } | { type:"edit" | "status"; unit: Tenant };
type Problem = { code:string; message:string; fields?:Record<string,string> };
const zones = Intl.supportedValuesOf("timeZone").filter(zone => zone.includes("/"));

export function Editor({ action, cancel, refresh }: {
  action: Operation; cancel: () => void; refresh: (message?:string) => void;
}) {
  const dialog = useRef<HTMLDialogElement>(null);
  const lock = useRef(false);
  const [busy, setBusy] = useState(false);
  const [failure, setFailure] = useState<Problem>();
  const { type, unit } = action;
  const status = type === "status";
  const verb = status ? unit.active ? "Desativar" : "Ativar" : type === "create" ? "Cadastrar" : "Editar";
  const reload = failure && ["STALE_VERSION","INVALID_TRANSITION","UNCERTAIN","TENANT_NOT_FOUND"].includes(failure.code);

  useEffect(() => {
    const element = dialog.current!;
    element.showModal();
    return () => element.close();
  }, []);

  useEffect(() => {
    if (busy || !failure) return;
    const root = dialog.current!;
    const inputs = Array.from(root.querySelectorAll<HTMLInputElement>("input:enabled"));
    const invalid = inputs.find(input => failure.fields?.[input.name]);
    (invalid ?? root.querySelector<HTMLElement>('[role="alert"]'))?.focus();
  }, [failure, busy]);

  function clearPassword() {
    const password = dialog.current?.querySelector<HTMLInputElement>('input[type="password"]');
    if (password) password.value = "";
  }
  function close() {
    if (lock.current) return;
    clearPassword();
    dialog.current?.close();
    if (reload) refresh();
    else cancel();
  }
  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (lock.current || reload) return;
    const form = event.currentTarget;
    const fields = Object.fromEntries(new FormData(form));
    const details = { name:fields.name, displayName:fields.displayName, slug:fields.slug, timezone:fields.timezone };
    const body = status ? { active:!unit.active, version:unit.version }
      : unit ? { ...details, version:unit.version }
      : { ...details, owner:{ name:fields["owner.name"], email:fields["owner.email"],
          temporaryPassword:fields["owner.temporaryPassword"] } };
    lock.current = true;
    setBusy(true);
    setFailure(undefined);
    try {
      const response = await fetch("/api/admin/tenants" + (unit ? "/" + unit.id : "") + (status ? "/status" : ""), {
        method:status ? "PATCH" : unit ? "PUT" : "POST",
        headers:{ "Content-Type":"application/json" }, body:JSON.stringify(body),
      });
      if (response.status === 401) return location.replace("/login");
      if (response.status === 403) return location.reload();
      if (response.ok) {
        clearPassword();
        dialog.current?.close();
        refresh(status ? unit.active ? "Unidade desativada." : "Unidade ativada."
          : unit ? "Unidade atualizada." : "Unidade cadastrada.");
        return;
      }
      if (response.status >= 500) throw new Error();
      const problem: Problem = await response.json();
      setFailure(problem);
    } catch {
      clearPassword();
      setFailure({code:"UNCERTAIN",message:"Resultado incerto. Recarregue os dados antes de tentar novamente."});
    } finally {
      lock.current = false;
      setBusy(false);
    }
  }

  function field(name:string, label:string, value = "", kind = "text") {
    const error = failure?.fields?.[name];
    return <div>
      <label htmlFor={name}>{label}</label>
      <input id={name} name={name} type={kind} defaultValue={value} required
        list={name === "timezone" ? "zones" : undefined}
        autoComplete={kind === "password" ? "new-password" : "off"}
        aria-invalid={!!error} aria-describedby={error ? name+"-error" : undefined} />
      {error && <p className="error" id={name+"-error"}>{error}</p>}
    </div>;
  }

  return <dialog ref={dialog} className="editor" aria-labelledby="title"
    onCancel={e => { e.preventDefault(); close(); }}>
    <h2 id="title">{verb} unidade</h2>
    <form method="post" noValidate onSubmit={submit}>
      {status ? <p>{verb} <strong>{unit.displayName}</strong>?
        {unit.active && " Todos perderão o acesso e precisarão entrar novamente após a reativação."}</p> : <>
        <fieldset disabled={busy || reload}>
          <legend>Unidade</legend>
          {field("name","Nome cadastral",unit?.name)}
          {field("displayName","Nome de exibição",unit?.displayName)}
          {field("slug","Slug",unit?.slug)}
          {field("timezone","Fuso horário",unit?.timezone ?? "America/Sao_Paulo")}
          <datalist id="zones">{zones.map(zone => <option key={zone} value={zone} />)}</datalist>
        </fieldset>
        {!unit && <fieldset disabled={busy || reload}>
          <legend>Primeiro proprietário</legend>
          {field("owner.name","Nome do proprietário")}
          {field("owner.email","E-mail do proprietário","","email")}
          {field("owner.temporaryPassword","Senha temporária","","password")}
          <p>Use pelo menos 8 caracteres e até 72 bytes. A troca será obrigatória no primeiro acesso.</p>
        </fieldset>}
      </>}
      {failure && <p className="error" role="alert" tabIndex={-1}>{failure.message}</p>}
      <div className="actions">
        {reload ? <button type="button" className="primary" onClick={close}>Recarregar dados</button> : <>
          <button type="button" disabled={busy} onClick={close}>Cancelar</button>
          <Submit busy={busy}>{status ? "Confirmar" : "Salvar"}</Submit>
        </>}
      </div>
    </form>
  </dialog>;
}

~~~~~~

## comanda-digital-frontend/src/app/admin/empresas/page.tsx

SHA-256 D62AF8BA16DE928C2DB2E42643DFA265DAAF42C2AF9EE8CF9A2E2B30F8CA1443

~~~~~~
import { access } from "../../../access";
import { Retry } from "../../../retry";
import { Dashboard } from "../dashboard";

export const dynamic = "force-dynamic";

export default async function Companies() {
  const user = await access("admin");
  return user ? <Dashboard name={user.name} companies /> : <Retry />;
}

~~~~~~

## comanda-digital-frontend/src/app/admin/page.tsx

SHA-256 3CC67AEAA39C107CAFBBD2446D27C3462DF58FD6F3E76C2ADB400B75634BA0D3

~~~~~~
import { access } from "../../access";
import { Retry } from "../../retry";
import { Dashboard } from "./dashboard";

export const dynamic = "force-dynamic";

export default async function Admin() {
  const user = await access("admin");
  return user ? <Dashboard name={user.name} /> : <Retry />;
}

~~~~~~

## comanda-digital-frontend/src/app/alterar-senha/page.tsx

SHA-256 2510D84E53239BE92190033582FA8E1941D40335859FA33597196462CD322E4A

~~~~~~
import { Retry } from "../../retry";
import { destination } from "../../session";
import { access } from "../../access";
import { SessionForm, Logout } from "../../components";
export default async function Change() {
  const user = await access("change");
  if (!user) return <Retry />;
  return <>
    <SessionForm change requiredChange={user?.mustChangePassword} />
    {!user?.mustChangePassword && <a href={destination(user)}>Voltar ao início</a>}
    <Logout />
  </>;
}

~~~~~~

## comanda-digital-frontend/src/app/api/[...path]/route.ts

SHA-256 3B8D3246E665BEC8668D2ACBB0ED7404FA4A1CCB837764CD3D124B58BDEDF3CE

~~~~~~
import { NextRequest, NextResponse } from "next/server";
import { backend, cookieName, identity } from "../../../session";
import { allowed, list, pagination, payload, summary, tenant } from "../../../contracts";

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
  ["FORBIDDEN","Acesso negado."], ["PASSWORD_CHANGE_REQUIRED","Altere sua senha."],
  ["TENANT_NOT_FOUND","Unidade não encontrada."], ["TENANT_CONFLICT","Não foi possível usar esses dados. Revise o cadastro."],
  ["INVALID_TRANSITION","A unidade já está nessa situação."],
  ["STALE_VERSION","A unidade foi alterada. Recarregue os dados para continuar."],
  ["VALIDATION_ERROR","Confira os dados informados."], ["INVALID_CREDENTIALS","E-mail ou senha inválidos."],
]);

async function failure(response: Response) {
  if (response.status === 500) return problem(500, "INTERNAL_ERROR", "Erro interno. Tente novamente.");
  if (response.status >= 500) throw new Error();
  const { code, fields } = await response.json();
  const message = messages.get(code);
  if (!message) throw new Error();
  const safe = fields && Object.fromEntries(Object.keys(fields)
    .filter(key => /^(email|password|currentPassword|newPassword|name|displayName|slug|timezone|owner\.(name|email|temporaryPassword))$/.test(key))
    .map(key => [key, key === "currentPassword" ? "Confira a senha atual." : "Confira este campo."]));
  return problem(response.status, code, message, safe);
}

async function route(req: NextRequest) {
  const path = req.nextUrl.pathname.slice(4);
  const method = req.method;
  const methods = allowed(path);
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
  const query = path === "/admin/tenants" && method === "GET" ? pagination(params) : "";
  if (query === null || (path.startsWith("/admin/") && !query && params.size)) return bad();
  let body;
  if (logout && req.body && (await req.text()).length) return bad();
  if (method !== "GET" && !logout) {
    const data = payload(path, method, await req.json().catch(() => null));
    if (!data) return bad();
    body = data;
  }

  try {
    const response = await backend(method, path + query, token, body);
    if (logout && response.status !== 204) return unconfirmed();
    if (response.status === 401 && !login) return invalid();
    if (!response.ok) return await failure(response);
    if (logout || path === "/auth/change-password") {
      if (response.status !== 204) throw new Error();
      return cookie(new NextResponse(null, { status: 204, headers }));
    }
    const data = await response.json();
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

## comanda-digital-frontend/src/app/inicio/page.tsx

SHA-256 1BCFC30ABCCA281F0ACA5FC8C0D92B8B47C6F3E6108FABC37155B14DD8F9D925

~~~~~~
import { Retry } from "../../retry";
import { access } from "../../access";
import { Logout } from "../../components";
import Link from "next/link";

const roles = { ADMIN: "Administrador global", OWNER: "Proprietário", MANAGER: "Gerente",
  WAITER: "Garçom", CASHIER: "Caixa", KITCHEN: "Cozinha" };

export default async function Home() {
  const user = await access("home");
  if (!user) return <Retry />;
  return <>
    <h1>Olá, {user.name}</h1>
    <dl className="my-7 grid gap-2">
      <dt>E-mail</dt><dd>{user.email}</dd>
      <dt>Perfil</dt><dd>{roles[user.role]}</dd>
      {user.tenantId && <><dt>Unidade</dt><dd>{user.tenantName}</dd></>}
    </dl>
    <Link href="/alterar-senha">Alterar senha</Link>
    <Logout />
  </>;
}

~~~~~~

## comanda-digital-frontend/src/app/layout.tsx

SHA-256 95618C2393549E7F789854C3A6293D539B831E5A17C7D6493C7B5C11B77A73A5

~~~~~~
import "./style.css";
import type { ReactNode } from "react";

export const metadata = { title: "Comanda Digital" };

export default function Layout({ children }: { children: ReactNode }) {
  return <html lang="pt-BR"><body>
    <main>
      <header>
        <svg width="40" height="40" viewBox="0 0 40 40" aria-hidden="true">
          <rect width="40" height="40" rx="12" fill="#b63b1e"/>
          <path d="M7 26h26M10 23a10 10 0 0 1 20 0ZM18 10h4" fill="none" stroke="#fff" strokeWidth="2.3" strokeLinecap="round"/>
        </svg>
        Comanda Digital
      </header>
      <section>{children}</section>
    </main>
  </body></html>;
}

~~~~~~

## comanda-digital-frontend/src/app/login/page.tsx

SHA-256 64ED55CE8B0256F6EAD164BC53357BC17BF96C1EA2EF00FD6BA1BB8AFED8B22C

~~~~~~
import { access } from "../../access";
import { SessionForm } from "../../components";
export default async function Login({ searchParams }: { searchParams: Promise<{ aviso?: string }> }) {
  await access("login");
  const { aviso } = await searchParams;
  return <SessionForm notice={aviso === "senha" ? "Senha alterada. Entre com a nova senha." :
    aviso === "saida" ? "Sessão local removida. Não foi possível confirmar a saída nos outros dispositivos." : undefined} />;
}

~~~~~~

## comanda-digital-frontend/src/app/page.tsx

SHA-256 9120CEFADFBC48084CE95E95D1A59AFD1519020AA4AF91EF7C98AAF475059E74

~~~~~~
import { redirect } from "next/navigation";
export default function Page() { redirect("/inicio"); }

~~~~~~

## comanda-digital-frontend/src/app/style.css

SHA-256 4227C7EFE15D344C2384D26C5841D9ECB9B026664CCB95345DF5D8D176AA223C

~~~~~~
@import "tailwindcss";

body { color:#27241f; background:#f6f3ec; font-family:Arial,sans-serif; }
main { display:grid; place-content:center; min-height:100svh; padding:24px 16px; }
header { display:flex; align-items:center; justify-content:center; gap:12px; font-size:21px; font-weight:700; letter-spacing:-.6px; margin-bottom:26px; }
section, dialog { background:white; padding:clamp(22px,5vw,40px); border:1px solid #dedbd3; border-radius:20px; box-shadow:0 14px 40px #5634180a; width:min(440px,100%); overflow-wrap:anywhere; }
section { width:min(440px,calc(100vw - 32px)); }
dialog { margin:auto; width:min(420px,calc(100vw - 32px)); }
dialog::backdrop { background:#201e1999; }
h1,h2 { font-weight:700; font-size:2rem; line-height:1.2; letter-spacing:-.04em; }
h2 { font-size:1.4rem; }
.subtitle,dt { color:#645f56; margin:8px 0 26px; }
dt { margin:8px 0 0; font-size:14px; }
dd,label { font-weight:600; }
label { display:block; font-size:14px; margin-bottom:7px; }
input { width:100%; padding:12px; border:1px solid #948f85; border-radius:9px; }
input:not([name=email]) { padding-right:84px; }
button,a { cursor:pointer; font-weight:600; color:#a9371a; min-height:44px; }
a { display:inline-flex; align-items:center; }
.reveal { position:absolute; right:0; padding:0 14px; top:0; height:100%; font-size:14px; }
.primary { background:#ac361b; color:white; padding:12px 16px; border-radius:9px; }
.primary:hover { background:#882813; }
.exit { display:block; margin:18px auto 0; }
:focus-visible { outline:3px solid #176598; outline-offset:3px; }
:disabled { opacity:.65; cursor:wait; }
.error { color:#a01919; font-size:14px; margin-top:6px; }
[aria-invalid=true] { border-color:#a01919; }
[role=status] { margin-bottom:20px; background:#f3f1e8; padding:12px; border-radius:8px; }

section:has(.admin) { width:min(1100px,calc(100vw - 32px)); }
main:has(.admin) { align-content:start; padding-top:clamp(24px,6vh,72px); }
.admin nav,.toolbar,.actions { display:flex; align-items:center; justify-content:space-between; flex-wrap:wrap; gap:8px 20px; }
.admin nav:first-child { border-bottom:1px solid #e5e1d8; padding-bottom:14px; margin-bottom:12px; color:#645f56; }
.admin .exit { margin:0; }
.admin button { min-width:44px; }
.toolbar { margin:20px 0 28px; }
.totals { display:grid; gap:16px; grid-template-columns:repeat(3,1fr); }
.totals div { background:#f6f3ec; border-radius:14px; padding:18px 24px; }
.totals dt { margin:0; font-size:1rem; }
.totals dd { font-size:2.5rem; font-variant-numeric:tabular-nums; }
.totals div:nth-child(2),.live { background:#e4f3ea; color:#19573c; }
.live,.inactive { padding:6px 10px; border-radius:20px; font-weight:600; font-size:.9rem; }
.inactive { color:#655344; background:#f3eee7; }
.admin table { text-align:left; width:100%; table-layout:fixed; margin-bottom:12px; }
.admin td,.admin th { padding:14px 8px; border-bottom:1px solid #e5e1d8; }
.admin tbody th { font-weight:400; }
.admin thead { background:#f6f3ec; }
.admin th:last-child { width:190px; }
.editor { width:min(560px,calc(100vw - 32px)); max-height:90svh; }
.editor fieldset,.editor form { display:grid; gap:16px; min-width:0; grid-template-columns:minmax(0,1fr); }
.editor form { margin-top:20px; }
.editor legend { font-weight:bold; margin:8px 0 12px; }
.editor input { padding:12px; min-width:0; }
.editor fieldset p { font-size:.9rem; color:#645f56; }
.editor .actions { justify-content:flex-end; }
@media (max-width:800px) {
  .totals { grid-template-columns:1fr; }
  .admin table,.admin tbody,.admin tr,.admin td,.admin th { display:block; width:100%; }
  .admin thead { position:absolute; clip-path:inset(50%); height:1px; width:1px; overflow:hidden; }
  .admin tr { padding:14px; border:1px solid #dedbd3; border-radius:14px; margin-bottom:14px; }
  .admin td,.admin th { padding:6px 0; border:none; }
  .admin td[data-label]::before { content:attr(data-label) " · "; color:#645f56; }
}

~~~~~~

## comanda-digital-frontend/src/components.tsx

SHA-256 15D5023F38E3DA933343A1AED73928604BC033C191F1B873C0FC25735A62310D

~~~~~~
"use client";

import { FormEvent, ReactNode, useId, useRef, useState } from "react";

import { destination } from "./session";

type Problem = { message: string; fields?: Record<string,string> };

export function Field({ name, label, error }: { name: string; label: string; error?: string }) {
  const [visible, setVisible] = useState(false);
  const password = name !== "email";
  return <div>
    <label htmlFor={name}>{label}</label>
    <div className="relative">
      <input id={name} name={name} required type={!password ? "email" : visible ? "text" : "password"}
        autoComplete={!password ? "username" : name === "newPassword" ? "new-password" : "current-password"}
        aria-invalid={!!error} aria-describedby={error ? name + "-error" : undefined} />
      {password && <button type="button" className="reveal" aria-label={(visible ? "Ocultar " : "Mostrar ") + label.toLowerCase()}
        onClick={() => setVisible(!visible)}>{visible ? "Ocultar" : "Mostrar"}</button>}
    </div>
    {error && <p className="error" id={name + "-error"}>{error}</p>}
  </div>;
}

export function Submit({ busy, children }: { busy: boolean; children: ReactNode }) {
  return <button className="primary" disabled={busy} aria-busy={busy}>{busy ? "Aguarde…" : children}</button>;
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
  async function logout() {
    if (lock.current) return;
    lock.current = true;
    setError(false);
    setBusy(true);
    try {
      const response = await fetch("/api/auth/logout", { method: "POST" });
      if (response.status === 204 || response.status === 503) {
        window.location.replace(response.ok ? "/login" : "/login?aviso=saida");
        return;
      }
    } catch { /* Sem resposta do BFF, o navegador ainda pode ter o cookie. */ }
    setError(true);
    lock.current = false;
    setBusy(false);
  }
  return <>
    <button className="exit" onClick={() => dialog.current?.showModal()}>Sair</button>
    <dialog ref={dialog} aria-labelledby={titleId} onCancel={e => { if (busy) e.preventDefault(); }}>
      <h2 id={titleId}>Sair de todos os dispositivos?</h2>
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

## comanda-digital-frontend/src/contracts.ts

SHA-256 7A7F81B728767048067D29D69B30A0568B13210FD0CDB24F5494E2FA05A1BB9B

~~~~~~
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

const uuid = "[0-9a-fA-F]{8}(?:-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}";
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

## comanda-digital-frontend/src/retry.tsx

SHA-256 F83EF62A0AB54FF3D37CC881238F4F9547E1F2AB0E45C7710D71A11E42648FC6

~~~~~~
"use client";

export function Retry() {
  return <>
    <p role="alert">Serviço indisponível. Não foi possível carregar os dados.</p>
    <button onClick={() => location.reload()}>Tentar novamente</button>
  </>;
}

~~~~~~

## comanda-digital-frontend/src/session.ts

SHA-256 2C0A110332F802DDE7019E1C6F4058238E70683B0913EFAFEB6CD56A000EF6BF

~~~~~~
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
  return user.mustChangePassword ? "/alterar-senha" : user.role === "ADMIN" ? "/admin" : "/inicio";
}

export function identity({ id, name, email, role, tenantId, tenantName, mustChangePassword }: Identity): Identity {
  return { id, name, email, role, tenantId, tenantName, mustChangePassword };
}

export function backend(method: string, path: string, token?: string, body?: object) {
  const base = process.env.API_URL?.replace(/\/+$/, "");
  return fetch(base + path, {
    method,
    headers: {
      ...(token ? { Authorization: "Bearer " + token } : {}),
      ...(body ? { "Content-Type": "application/json" } : {}),
    },
    body: body && JSON.stringify(body),
    cache: "no-store",
    redirect: "error",
    signal: AbortSignal.timeout(10000),
  });
}

~~~~~~

## comanda-digital-frontend/tests/access.test.ts

SHA-256 93A32195CEE1D06282961C94814BB6AE5B4D7DC8502A92029310CEE7A2AE0203

~~~~~~
import { afterEach, expect, it, vi } from "vitest";
import { access } from "../src/access";
import { destination, type Identity } from "../src/session";

const cookie = vi.hoisted(() => vi.fn());
vi.mock("next/headers", () => ({ cookies:async () => ({ get:cookie }) }));
vi.mock("next/navigation", () => ({ redirect:(url:string) => { throw new Error(url); } }));
afterEach(() => { vi.unstubAllGlobals(); cookie.mockReset(); });

it("preserva a sessão em falha do SSR e redireciona apenas sem cookie ou em 401", async () => {
  const api = vi.fn();
  vi.stubGlobal("fetch",api);
  await expect(access("admin")).rejects.toThrow("/login");
  expect(api).not.toHaveBeenCalled();
  cookie.mockReturnValue({value:"test"});
  api.mockResolvedValueOnce(new Response(null,{status:401}));
  await expect(access("admin")).rejects.toThrow("/login");
  api.mockResolvedValueOnce(new Response(null,{status:503})).mockRejectedValueOnce(new Error("timeout"));
  expect(await access("admin")).toBeNull();
  expect(await access("admin")).toBeNull();
  expect(api.mock.calls.every(([,options]) => options.cache === "no-store")).toBe(true);
});

it.each(["ADMIN","OWNER","WAITER","MANAGER","KITCHEN","CASHIER"] as const)("destino de %s e prioridade da troca",async role => {
  cookie.mockReturnValue({value:"test"});
  const user: Identity = {role,id:"1",name:"Ana",email:"test@example.test",tenantName:null,tenantId:null,mustChangePassword:false};
  const target = role === "ADMIN" ? "/admin" : "/inicio";
  expect(destination(user)).toBe(target);
  vi.stubGlobal("fetch",async () => Response.json(user));
  await expect(access(role==="ADMIN"?"home":"admin")).rejects.toThrow(target);
  expect(await access("change")).toEqual(user);
  user.mustChangePassword = true;
  await expect(access("admin")).rejects.toThrow("/alterar-senha");
});

~~~~~~

## comanda-digital-frontend/tests/bff.test.ts

SHA-256 DE511ABD1FE8F6621F5EB2B6186022B741524CE8CCA07F2AF71EE40518E391DA

~~~~~~
import { NextRequest } from "next/server";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { GET, POST } from "../src/app/api/[...path]/route";

const origin = "http://localhost:3100";
const fetchApi = vi.fn();
const identity = { id: "1", name: "Ana", email: "a@example.test", tenantId: null, tenantName: null, role: "ADMIN", mustChangePassword: true };

function request(path: string, method = "POST", source = origin, cookie = "", payload?: object) {
  const route = method === "GET" ? GET : POST;
  return route(new NextRequest(origin + "/api/" + path, {
    method, headers: { ...(source ? { origin: source } : {}), cookie, Authorization: "Bearer browser" },
    body: method !== "GET" && path !== "auth/logout" ? JSON.stringify(payload ?? { email: identity.email, password: "test-only" }) : undefined,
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
      expect(response.cookies.get("cd_session")).toBeUndefined();
      expect((await response.text()).includes(owner.temporaryPassword)).toBe(false);
    }
    expect(log).not.toHaveBeenCalled();
  } finally { log.mockRestore(); }
});

~~~~~~

## comanda-digital-frontend/tests/e2e/session.spec.ts

SHA-256 7CBD8DBB2C9905C9850DDEC5959D8C6C005F8685BDDDF4158E666E24C9C63423

~~~~~~
import { test, expect } from "@playwright/test";
import { execFileSync } from "node:child_process";
import type { APIRequestContext } from "@playwright/test";
import { randomUUID } from "node:crypto";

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

test("sessões, administração de unidades e isolamento em 360 px e desktop", async ({ page, context, browser, baseURL }) => {
  const email = process.env.ADMIN_EMAIL!;
  const first = process.env.ADMIN_PASSWORD!;
  const next = randomUUID();
  await page.goto("/inicio");
  await expect(page).toHaveURL(/\/login$/);
  await deniedCommands(context.request,baseURL!,randomUUID(),401);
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
  await expect(page.getByText("Administrador global")).toBeVisible();
  await page.getByRole("link", { name: "Alterar senha" }).click();
  await expect(back).toBeVisible();
  expect(await back.evaluate(link => link.getBoundingClientRect().height)).toBeGreaterThanOrEqual(44);
  await back.click();
  await expect(page).toHaveURL(/admin$/);
  await expect(page.locator(".totals dd")).toHaveText(["0","0","0"]);
  for (const width of [360, 1280]) {
    await page.setViewportSize({ width, height:800 });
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
    await expect(local).toHaveURL(/inicio$/);
    await local.goto("/admin");
    await expect(local).toHaveURL(/inicio$/);
    await expect(local.getByText(display + " Sul")).toBeVisible();
    await expect(local.locator("body")).not.toContainText(/[a-f0-9]{8}-[a-f0-9]{4}-/i);
    const { tenantId } = await (await store.request.get("/api/auth/me")).json();
    await deniedCommands(store.request,baseURL!,tenantId,403);
    if (width === 360) {
      // Somente no volume efêmero do script. O hash permanece no PostgreSQL.
      if (!/^cd002-test-[a-f0-9]{32}$/.test(process.env.COMPOSE_PROJECT_NAME ?? "")) throw new Error("Exige Compose de teste");
      execFileSync("docker",["compose","exec","-T","db","psql","-U","comanda","-v","ON_ERROR_STOP=1"], {
        input: "insert into user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password) " +
          "select gen_random_uuid(),tenant_id,r,lower(r)||'@example.test',password_hash,r,true,false " +
          "from user_account cross join unnest(array['MANAGER','WAITER','KITCHEN','CASHIER']) as roles(r) " +
          "where email='owner360@example.test';",
      });
      for (const role of ["manager","waiter","kitchen","cashier"]) {
        const profile = await browser.newContext({baseURL});
        const login = await profile.request.post("/api/auth/login",{
          headers:{Origin:baseURL!},data:{email:role+"@example.test",password:fresh},
        });
        expect(login.status()).toBe(200);
        await deniedCommands(profile.request,baseURL!,tenantId,403);
        const client = await profile.newPage();
        await client.goto("/admin/empresas");
        await expect(client).toHaveURL(/inicio$/);
        await expect(client.getByText(display+" Sul")).toBeVisible();
        await profile.close();
      }
    }
    const disable = row.getByText("Desativar");
    await disable.click();
    await expect(dialog).toContainText("Todos perderão");
    await dialog.getByText("Cancelar").click();
    await expect(disable).toBeFocused();
    await disable.click();
    await dialog.getByText("Confirmar").click();
    await expect(row.getByText("Inativa")).toBeVisible();
    await page.getByText("Voltar ao resumo").click();
    await expect(page.locator(".totals div").filter({hasText:"Inativas"}).locator("dd")).toHaveText("1");
    await page.getByText("Gerenciar unidades").click();
    await row.getByText("Ativar",{exact:true}).click();
    await dialog.getByText("Confirmar").click();
    await expect(row.getByText("Ativa",{exact:true})).toBeVisible();
    await local.reload();
    await expect(local).toHaveURL(/login$/);
    await store.close();
    await page.getByText("Voltar ao resumo").click();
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

## comanda-digital-frontend/tests/editor.test.tsx

SHA-256 71E73AC2DD4F54E87B6CC999403C9E80C57884E93833A06319D2F91F57D79293

~~~~~~
// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, beforeEach, it, vi, expect } from "vitest";
import { Editor } from "../src/app/admin/editor";

beforeEach(() => {
  HTMLDialogElement.prototype.showModal = function() { this.open = true; };
  HTMLDialogElement.prototype.close = function() { this.open = false; };
});
afterEach(() => { cleanup(); vi.unstubAllGlobals(); });

it("bloqueia envio duplo, limpa senha em falha incerta e exige recarga", async () => {
  const pending = Promise.withResolvers<Response>();
  const send = vi.fn(() => pending.promise);
  vi.stubGlobal("fetch",send);
  const refresh = vi.fn();
  render(<Editor action={{type:"create"}} refresh={refresh} cancel={vi.fn()} />);
  const password = screen.getByLabelText("Senha temporária") as HTMLInputElement;
  fireEvent.change(password,{target:{value:"sentinel"}});
  fireEvent.click(screen.getByText("Salvar"));
  fireEvent.submit(password.form!);
  expect(send).toHaveBeenCalledTimes(1);
  pending.reject(new Error("timeout"));
  await screen.findByRole("alert");
  expect(password.value.length).toBe(0);
  fireEvent.click(screen.getByText("Recarregar dados"));
  expect(refresh).toHaveBeenCalledOnce();
});

it("associa erro aninhado, foca o primeiro inválido e impede sobrescrita em conflito", async () => {
  const api = vi.fn().mockResolvedValueOnce(Response.json({code:"VALIDATION_ERROR",message:"Confira",
    fields:{"owner.email":"E-mail inválido"}},{status:400}))
    .mockResolvedValueOnce(Response.json({code:"STALE_VERSION",message:"Recarregue"},{status:409}));
  vi.stubGlobal("fetch",api);
  render(<Editor action={{type:"create"}} refresh={vi.fn()} cancel={vi.fn()} />);
  fireEvent.click(screen.getByText("Salvar"));
  const email = screen.getByLabelText("E-mail do proprietário");
  await waitFor(() => expect(document.activeElement).toBe(email));
  expect(email.getAttribute("aria-describedby")).toBe(screen.getByText("E-mail inválido").id);
  fireEvent.click(screen.getByText("Salvar"));
  await screen.findByText("Recarregar dados");
  expect(screen.queryByText("Salvar")).toBeNull();
});

~~~~~~

## comanda-digital-frontend/tests/form.test.tsx

SHA-256 F522CAABF172E866ACBAE2B68FD43B38D697E69F06909534840181BF9A7625B7

~~~~~~
// @vitest-environment jsdom
import { render, screen, fireEvent, cleanup, waitFor, act } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { it, expect, vi, afterEach } from "vitest";
import { Logout, SessionForm } from "../src/components";

afterEach(() => { cleanup(); vi.unstubAllGlobals(); });

it("impede envio duplicado e associa o erro ao campo", async () => {
  const pending = Promise.withResolvers<Response>();
  const send = vi.fn(() => pending.promise);
  vi.stubGlobal("fetch", send);
  render(<SessionForm change />);
  const submit = screen.getByText("Salvar nova senha") as HTMLButtonElement;
  expect(submit.form?.method).toBe("post");
  fireEvent.click(submit);
  fireEvent.submit(submit.form!);
  expect(submit.disabled).toBe(true);
  expect(send).toHaveBeenCalledTimes(1);
  pending.resolve(Response.json({ code:"VALIDATION_ERROR", message:"Confira", fields:{ newPassword:"Senha curta" } }, {status:400}));
  expect((await screen.findByRole("alert")).textContent).toBe("Confira");
  expect(screen.getByLabelText("Nova senha").getAttribute("aria-describedby")).toBe(screen.getByText("Senha curta").id);
});

it("alterna visibilidade pelo teclado", async () => {
  const user = userEvent.setup();
  render(<SessionForm />);
  await user.tab();
  expect(document.activeElement).toBe(screen.getByLabelText("E-mail"));
  await user.tab();
  await user.tab();
  await user.keyboard("{Enter}");
  expect(screen.getByLabelText("Senha").getAttribute("type")).toBe("text");
});

it("foca o primeiro campo inválido na ordem da tela", async () => {
  vi.stubGlobal("fetch", vi.fn().mockResolvedValue(Response.json({
    code: "VALIDATION_ERROR", message: "Confira", fields: { password: "Informe a senha", email: "Informe o e-mail" },
  }, { status: 400 })));
  render(<SessionForm />);
  fireEvent.click(screen.getByRole("button", { name: "Entrar" }));
  await screen.findByRole("alert");
  await waitFor(() => expect(document.activeElement).toBe(screen.getByLabelText("E-mail")));
});

it("bloqueia duas confirmações de saída e libera nova tentativa após falha", async () => {
  const pending = Promise.withResolvers<Response>();
  const send = vi.fn(() => pending.promise);
  vi.stubGlobal("fetch", send);
  const { container } = render(<Logout />);
  // O jsdom não implementa showModal. O Playwright cobre o diálogo nativo.
  const dialog = container.querySelector("dialog")!;
  dialog.showModal = () => { dialog.open = true; };
  fireEvent.click(screen.getByText("Sair"));
  expect(screen.getByRole("dialog", { name: "Sair de todos os dispositivos?" })).toBe(dialog);
  const confirm = screen.getByRole("button", { name: "Confirmar saída" });
  act(() => { confirm.click(); confirm.click(); });
  expect(send).toHaveBeenCalledTimes(1);
  expect(confirm.getAttribute("aria-busy")).toBe("true");
  expect(confirm.textContent).toBe("Aguarde…");
  pending.reject(new Error("offline"));
  await screen.findByRole("alert");
  expect(confirm.getAttribute("aria-busy")).toBe("false");
  expect(confirm.hasAttribute("disabled")).toBe(false);
});

~~~~~~

## comanda-digital-frontend/tsconfig.json

SHA-256 73B93FA2340E92A1ECC1F4EB66D245DD37E6B28A2A5D848395096BB76C5FD1B0

~~~~~~
{
  "compilerOptions": {
    "target": "ES2022",
    "lib": [
      "dom",
      "dom.iterable",
      "esnext"
    ],
    "strict": true,
    "skipLibCheck": true,
    "noEmit": true,
    "esModuleInterop": true,
    "module": "esnext",
    "moduleResolution": "bundler",
    "isolatedModules": true,
    "jsx": "react-jsx",
    "incremental": true,
    "plugins": [
      {
        "name": "next"
      }
    ],
    "paths": {
      "@/*": [
        "./src/*"
      ]
    },
    "allowJs": true,
    "resolveJsonModule": true
  },
  "include": [
    "next-env.d.ts",
    "**/*.ts",
    "**/*.tsx",
    ".next/types/**/*.ts",
    ".next/dev/types/**/*.ts"
  ],
  "exclude": [
    "node_modules"
  ]
}

~~~~~~

## comanda-digital-frontend/vitest.config.ts

SHA-256 E3F1FF77EBB8715F3FA5CCE0168E329FF9FBE1AAEB534CB96BE7D77A395EB27A

~~~~~~
import { defineConfig } from "vitest/config";
export default defineConfig({ test: { include: ["tests/**/*.test.ts*"] } });

~~~~~~


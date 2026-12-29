# Prompt para revisão externa · CD-004 · Design System e UX · v1

Revise em pt-BR a rodada de interface do Comanda Digital. Avalie a usabilidade do atendimento em 360 px, o caixa em tablet e desktop, a legibilidade da cozinha e a consistência da gestão. Procure regressões funcionais, perda de foco, ações duplicadas, problemas de isolamento de rascunhos e estados desatualizados. Analise os testes e o custo de renderização e de consultas.

Decisões fechadas incluem o escopo exclusivo de frontend, APIs, BFF, proxy e backend preservados, réplica única online, consulta periódica de cinco segundos e regras do CD-004. A entrega usa Plus Jakarta Sans, vermelho como primária e tema escuro dedicado à cozinha. Não proponha antecipar outros slices.

Questões abertas incluem a aprovação visual em celular real, a legibilidade a distância na cozinha e o custo da busca local em unidades com muitos atendimentos. Distinga observações comprovadas de hipóteses. Indique testes adicionais úteis.

Responda com achados por gravidade, caminho e evidência, impacto, reprodução e recomendação concreta. Finalize com riscos residuais e parecer de aprovação, aprovação com ressalvas ou bloqueio.

---

# Material consolidado

Esta versão contém os documentos de referência e os arquivos de frontend modificados ou criados, incluindo testes. Os documentos de domínio descrevem também fases posteriores. O escopo de implementação continua restrito ao CD-004.

## Verificação local

- Lint, typecheck e build de produção concluídos sem erros.
- Vitest com 61 testes aprovados em nove arquivos. Maven clean verify com Java 21 e Testcontainers com 56 testes aprovados, sem falhas ou pulos.
- Playwright pelo testar-e2e.ps1 com Compose isolado. Jornada aprovada em 360, 820 e 1280 px em 49,6 s, incluindo o fluxo de encerramento vazio, perda de resposta de lote e pagamento, preço atualizado, foco e validações de acesso.
- As larguras foram simuladas no Chromium. Aprovação visual em aparelho físico e em ambiente real de cozinha permanece aberta.

## AGENTS.md

~~~~~md
# Comanda Digital

Sistema web para atendimento em restaurantes. Cada unidade é um tenant. Para decisões vigentes, consulte [arquitetura](docs/ARCHITECTURE.md), [domínio](docs/DOMAIN_AND_RULES.md) e [roadmap](docs/SLICES.md).

## Revisão externa

- Em cada entrega para revisão de arquitetura, especificação, implementação ou análise técnica, gerar um Markdown consolidado em `docs/reviews/` e fornecer o link direto no chat. Usar nome descritivo com o slice ou tema e distinguir novas versões.
- Abrir o arquivo com um prompt em pt-BR pronto para a outra IA. Indicar objetivo, escopo, decisões fechadas, questões em aberto e formato da resposta. Solicitar achados por gravidade, evidências, impacto, recomendações e parecer.
- Separar o prompt do material com uma linha horizontal. Preservar o texto original dos documentos incluídos e verificar a integridade. Não incluir outros pacotes de revisão na consolidação. Os arquivos em `docs/reviews/` representam o material da data da entrega.

## Limites de trabalho

- Implementação autorizada apenas para a [especificação CD-004](docs/slices/CD-004.md). Não criar ADRs ou specs futuras nesta etapa.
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

~~~~~

## docs/DESIGN_SYSTEM.md

~~~~~md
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
- Na comanda aberta, iniciar no cardápio. Manter busca, categorias e sacola ao alcance durante a rolagem. O ajuste rápido altera a primeira linha do produto. A ação + obs cria outra linha, editável na sacola. Na aba Comanda, mostrar o consumo confirmado e as ações compatíveis com o estado.
- Caixa com painéis roláveis independentes a partir de 768 px. Exigir escolha de pagamento por rádio e confirmação do valor exato. Mostrar exceção apenas ao gestor autorizado quando aplicável.
- Cozinha em tela escura, com identificação, destino, tempo, observações e estágio. Usar produto de 28 px e botão de pelo menos 60 px. Manter dados financeiros fora do KDS.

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

As projeções operacionais consultam a API a cada cinco segundos em aba visível. Usar uma leitura em voo por visão, descartar respostas antigas e preservar foco e edição. O horário agregado usa a leitura válida mais antiga entre as visões operacionais carregadas. Erros locais oferecem nova tentativa. Reservar foco automático para erros de comando e pendências. Nunca anunciar toda a lista a cada ciclo.

O catálogo carrega produtos e categorias em páginas de 100 ao abrir e atualizar. Agrupar por categoria em memória custa O(P + C) para P produtos e C categorias. A busca local evita uma requisição por tecla. A sacola revalida até 50 IDs distintos em uma consulta. O caixa carrega todas as páginas de ativos para buscar localmente. Esse custo cresce com o volume ativo a cada ciclo e a paginação pode mudar entre leituras. Medir o volume antes de ampliar o uso.

Conferir em 360, 820 e 1280 px com textos extensos, teclado, Escape e retorno de foco. Exercitar rede interrompida, reconfirmação de preço, mudança de revisão e retomada após recarga. Preservar o bloqueio de confirmação desatualizada. Executar lint, tipos, Vitest, build e a jornada Playwright do repositório.

~~~~~

## docs/ARCHITECTURE.md

~~~~~md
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
3. Registrar `SseEmitter` por unidade e permissão. Remover em erro, conclusão e timeout. Encerrar streams na expiração da sessão, revogação ou desativação. Limpar tickets vencidos. Manter sinal periódico de conexão e limitar filas de clientes lentos.
4. Publicar eventos internos na transação. `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)` envia avisos aos emissores autorizados após confirmação. Rollback não gera aviso. Falha de envio não desfaz a venda. Não há outbox, worker ou polling de publicação no banco.
5. O KDS carrega a fila via REST ao iniciar, inclusive se o stream demorar. Ao abrir o canal, reconciliar novamente e reaplicar a consulta se chegarem avisos durante a leitura. Usar IDs e revisões para descartar duplicatas e respostas antigas. Salão e caixa também atualizam suas projeções.
6. Em erro, fechar o EventSource antigo para impedir tentativa automática com ticket consumido. Reconectar automaticamente com espera progressiva, novo ticket e nova reconciliação. Mostrar desconexão e consultar a fila periodicamente por REST durante a contingência. Em sessão inválida, interromper tentativas e pedir login.

Um processo pode cair entre commit e aviso. Reconciliação recupera o estado, sem garantia de replay de cada alerta. Aumentar o número de réplicas exige rever a distribuição de eventos e o consumo único dos tickets.

## Escritas e leituras

No [CD-004](slices/CD-004.md), `proxy.ts` verifica a sessão antes do streaming em gestão, salão, cozinha e caixa. Enquanto o CD-005 não chega, as projeções operacionais usam polling a cada cinco segundos na aba visível. Cada página também valida a sessão no servidor, com uma segunda consulta para não confiar em identidade fornecida pelo navegador. A API aplica a autorização definitiva. O BFF valida o contrato de entrada e preserva o texto JSON até o Jackson decidir duplicatas e tipos numéricos.

Nos cadastros da loja, o lock compartilhado da unidade permite edições independentes e espera pela desativação administrativa. Em seguida, `identity` estabiliza ator e eventual conta alvo por UUID. A revisão de cadastro é distinta de `auth_version`. Produto protege preço e demais campos com uma única revisão pública. A criação atômica pelo catálogo garante a presença da variação. A FK direta e a unicidade impedem órfãos e duplicatas, mas SQL externo poderia criar produto sem variação.

- Índice único parcial por `(tenant_id, table_id)` para TABLE em OPEN ou CLOSING. Abrir sob lock da mesa. Transferir com locks das mesas em ordem de ID, depois da comanda, revalidando origem e destino. Confirmar mudança, histórico e auditoria juntos.
- Serializar envio, cancelamento e pagamento por comanda, nunca por restaurante. Quando aplicável, adquirir primeiro o turno, depois a comanda e por fim os itens em ordem estável. Fechar turno sob o mesmo lock dos recebimentos. Usar revisão e transição condicional para preparo e edição de cadastro. Conflito de estado retorna 409.
- Uma `Idempotency-Key` por intenção de envio, transferência, decisão ou pagamento. BFF preserva a chave. Unicidade por tenant, autor, operação e chave. Incluir alvo e conteúdo na impressão digital da requisição. Reservar chave e persistir resultado com a operação na mesma transação. Repetição autorizada idêntica retorna o resultado original, conteúdo diferente retorna 409, rollback permite repetir. Revalidar autorização antes do replay.
- No CD-004, estabilizar unidade e ator, reservar a intenção, travar a mesa quando aplicável e depois a comanda. O envio dispensa mesa e lê conjuntos de produtos, categorias e variações nessa ordem. O caixa trava itens de mesa por UUID para conferir pendências. No balcão o subtotal é imutável sob a raiz e o caixa não espera pelo preparo. Não há turno nesta demonstração.
- Buscar preços em lote, montar projeções de mesas e fila sem N+1 e paginar históricos. Indexar por tenant e filtros de estado/data. Agregar pagamentos e itens separadamente antes de combinar totais.

## Execução e deploy

Localmente, `iniciar.ps1` prepara API e PostgreSQL via Docker Compose e inicia Next.js pelo npm. Em produção, frontend e BFF na Vercel, API em contêiner no Railway e PostgreSQL em rede privada. Apenas o stream longo vai diretamente do navegador à API. Validar CORS, expiração, buffering e reconexão no ambiente real antes do piloto. Segredos por ambiente. CI executa testes e builds antes de qualquer publicação.

~~~~~

## docs/DOMAIN_AND_RULES.md

~~~~~md
# Domínio e regras do v1

## Limite operacional do CD-004

Na [demonstração](slices/CD-004.md), garçom, gerente e proprietário podem encerrar sem consumo, com motivo auditado e sem pagamentos. Solicitar conta exige consumo. Caixa, gerente e proprietário recebem somente o valor integral, sem turno ou taxa. A preferência de recebimento pelo garçom ainda não libera pagamento. A fila usa consulta periódica e continua disponível após a quitação. As demais regras deste documento descrevem também etapas posteriores do v1.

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

~~~~~

## docs/slices/CD-003.md

~~~~~md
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

~~~~~

## docs/slices/CD-004.md

~~~~~md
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

~~~~~

## comanda-digital-frontend/package-lock.json

~~~~~json
{
  "name": "comanda-digital-frontend",
  "lockfileVersion": 3,
  "requires": true,
  "packages": {
    "": {
      "name": "comanda-digital-frontend",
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
    },
    "node_modules/@alloc/quick-lru": {
      "version": "5.3.0",
      "resolved": "https://registry.npmjs.org/@alloc/quick-lru/-/quick-lru-5.3.0.tgz",
      "integrity": "sha512-U4+70Pc5ZS9osnCBCE5Jha/ciHM+Yp+CNMNC/7HvYbNRk1Ldd+f7qO65W5qfhu/TCv+/ozljlXXe9Nj8419DMA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=10"
      },
      "funding": {
        "url": "https://github.com/sponsors/sindresorhus"
      }
    },
    "node_modules/@babel/code-frame": {
      "version": "7.29.20",
      "resolved": "https://registry.npmjs.org/@babel/code-frame/-/code-frame-7.29.20.tgz",
      "integrity": "sha512-ftjFDL2cqMzvvK/x59SijatQjZM4E3T3bPdE7SyLerjEKvoVwQ6KZHGNqadPM75GWCIWNf6oH5HhF+0zP1bVIA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@babel/helper-validator-identifier": "^7.29.20",
        "js-tokens": "^4.0.0",
        "picocolors": "^1.1.1"
      },
      "engines": {
        "node": ">=6.9.0"
      }
    },
    "node_modules/@babel/compat-data": {
      "version": "7.29.17",
      "resolved": "https://registry.npmjs.org/@babel/compat-data/-/compat-data-7.29.17.tgz",
      "integrity": "sha512-pC/HCNB1loXYCLB9S7FDieWKJiXH8LJTUGFvVAm+7hWUKBjL07EcvVITNH9KlXdS/TTSbChZHZCYx/yag6LbRw==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=6.9.0"
      }
    },
    "node_modules/@babel/core": {
      "version": "7.29.21",
      "resolved": "https://registry.npmjs.org/@babel/core/-/core-7.29.21.tgz",
      "integrity": "sha512-WD4kaNmOSQGaxkOK22xRSuTBuiMmzUkyikrdDB7chb6WGJjhK+WGoKDWzZYMP7cq7/NLKLhRILEjkS04CgDSxg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@babel/code-frame": "^7.29.20",
        "@babel/generator": "^7.29.21",
        "@babel/helper-compilation-targets": "^7.29.17",
        "@babel/helper-module-transforms": "^7.29.20",
        "@babel/helpers": "^7.29.20",
        "@babel/parser": "^7.29.21",
        "@babel/template": "^7.29.17",
        "@babel/traverse": "^7.29.20",
        "@babel/types": "^7.29.20",
        "@jridgewell/remapping": "^2.3.5",
        "convert-source-map": "^2.0.0",
        "debug": "^4.1.0",
        "gensync": "^1.0.0-beta.2",
        "json5": "^2.2.3",
        "semver": "^6.3.1"
      },
      "engines": {
        "node": ">=6.9.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/babel"
      }
    },
    "node_modules/@babel/generator": {
      "version": "7.29.21",
      "resolved": "https://registry.npmjs.org/@babel/generator/-/generator-7.29.21.tgz",
      "integrity": "sha512-XTvECOgxeSxxAn7QIbxC9yVz/FfQ1V3OTu/KXvPMT3oueG3BOHToGVlvRRt2FYV+dXiecxQ5Cc+MbcbQ8QKaBw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@babel/parser": "^7.29.21",
        "@babel/types": "^7.29.20",
        "@jridgewell/gen-mapping": "^0.3.12",
        "@jridgewell/trace-mapping": "^0.3.28",
        "jsesc": "^3.0.2"
      },
      "engines": {
        "node": ">=6.9.0"
      }
    },
    "node_modules/@babel/helper-compilation-targets": {
      "version": "7.29.17",
      "resolved": "https://registry.npmjs.org/@babel/helper-compilation-targets/-/helper-compilation-targets-7.29.17.tgz",
      "integrity": "sha512-6uFqkZstBw0lSRaEr/7HNuqURHubX4BvnN0FbbIBNFa5/nUcKLp5AFubCcUlbik9mI/Ztsz3mdjjpqoF3dVqrA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@babel/compat-data": "^7.29.17",
        "@babel/helper-validator-option": "^7.29.17",
        "browserslist": "^4.24.0",
        "lru-cache": "^5.1.1",
        "semver": "^6.3.1"
      },
      "engines": {
        "node": ">=6.9.0"
      }
    },
    "node_modules/@babel/helper-globals": {
      "version": "7.29.17",
      "resolved": "https://registry.npmjs.org/@babel/helper-globals/-/helper-globals-7.29.17.tgz",
      "integrity": "sha512-SeQUwFlH8hH1vjUmBFeqwxt6Nsjp01MKEZOtZPJ86lpA4GBdb/o0dShjC+Awf7v74/+84KIL1RiJ4TOJj6gU+A==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=6.9.0"
      }
    },
    "node_modules/@babel/helper-module-imports": {
      "version": "7.29.17",
      "resolved": "https://registry.npmjs.org/@babel/helper-module-imports/-/helper-module-imports-7.29.17.tgz",
      "integrity": "sha512-bLxkfvUEHeWShbadKTm7EfDCkosXZh6PjWEa9bYiCuob24c0nm388ara2Hz6KisGaXe+XCsi6VyfJNSJjeUUwg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@babel/traverse": "^7.29.17",
        "@babel/types": "^7.29.17"
      },
      "engines": {
        "node": ">=6.9.0"
      }
    },
    "node_modules/@babel/helper-module-transforms": {
      "version": "7.29.20",
      "resolved": "https://registry.npmjs.org/@babel/helper-module-transforms/-/helper-module-transforms-7.29.20.tgz",
      "integrity": "sha512-rKaxCI9DAri2gcz+ha+Ck14stgOhrMtJ6GDbh5I2J21YjaR6pjlRG3hCrTmXk0NVmcDJXH0OYQgPanW3k9SI9A==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@babel/helper-module-imports": "^7.29.17",
        "@babel/helper-validator-identifier": "^7.29.20",
        "@babel/traverse": "^7.29.20"
      },
      "engines": {
        "node": ">=6.9.0"
      },
      "peerDependencies": {
        "@babel/core": "^7.0.0"
      }
    },
    "node_modules/@babel/helper-string-parser": {
      "version": "7.29.20",
      "resolved": "https://registry.npmjs.org/@babel/helper-string-parser/-/helper-string-parser-7.29.20.tgz",
      "integrity": "sha512-sPRQqeKNPZPktD7DhGmytVyH0Ay2SSAMww5db18ElaHSYjeQAJU6sDteBQSNRK9lJyOMPReVD5AzsFDAE2vhew==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=6.9.0"
      }
    },
    "node_modules/@babel/helper-validator-identifier": {
      "version": "7.29.20",
      "resolved": "https://registry.npmjs.org/@babel/helper-validator-identifier/-/helper-validator-identifier-7.29.20.tgz",
      "integrity": "sha512-k1kpe/n+l8pQW3pgxjRZQbnesfk1DSQpVV7pQ98VEe0EtK4LD79cFg576z6epzA/5WsKv5Gm866TD2tkH2+kvA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=6.9.0"
      }
    },
    "node_modules/@babel/helper-validator-option": {
      "version": "7.29.17",
      "resolved": "https://registry.npmjs.org/@babel/helper-validator-option/-/helper-validator-option-7.29.17.tgz",
      "integrity": "sha512-Pr+bjfbd4TYVax16KyHVyElTnid5nbWQWQvA/dPlESoKVZ8B4eTAUhoqug/mtD9hWAEgIQIOyvjUBMI9HjdrGw==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=6.9.0"
      }
    },
    "node_modules/@babel/helpers": {
      "version": "7.29.20",
      "resolved": "https://registry.npmjs.org/@babel/helpers/-/helpers-7.29.20.tgz",
      "integrity": "sha512-4XQ2h72x+yjcaUL1YSrHhd/OOzR5AKC6eIVS1goz1/4oGAMzRAyAiHPUKzHPmia/HWVna43J4IC148e6jEMIUg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@babel/template": "^7.29.17",
        "@babel/types": "^7.29.20"
      },
      "engines": {
        "node": ">=6.9.0"
      }
    },
    "node_modules/@babel/parser": {
      "version": "7.29.21",
      "resolved": "https://registry.npmjs.org/@babel/parser/-/parser-7.29.21.tgz",
      "integrity": "sha512-PBD4t1z/yythmTKxpfqMBzoILri96GfWiGk/oB9N6D9dRdX+8MRgv7SWuS2JKGMgqzPv8OmCRjQndxa0y9km7Q==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@babel/types": "^7.29.20"
      },
      "bin": {
        "parser": "bin/babel-parser.js"
      },
      "engines": {
        "node": ">=6.0.0"
      }
    },
    "node_modules/@babel/runtime": {
      "version": "7.29.20",
      "resolved": "https://registry.npmjs.org/@babel/runtime/-/runtime-7.29.20.tgz",
      "integrity": "sha512-Q7uQeXR2XfuvErVZpkPQR71QDIuQ7jNCDgERD8JWLWyREcNj3MGHnt8DMstJPlCnwx5SwNcDsg7ZB/5GqcW+LQ==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=6.9.0"
      }
    },
    "node_modules/@babel/template": {
      "version": "7.29.17",
      "resolved": "https://registry.npmjs.org/@babel/template/-/template-7.29.17.tgz",
      "integrity": "sha512-D4nOLKOzIBwn7/Z78h3UPEwzFObmPVTukBJ9+63BijgMVeLj6mQ77FJb6YCZ4QBo6VjAk/yj4QnpKusTcBy6vA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@babel/code-frame": "^7.29.17",
        "@babel/parser": "^7.29.17",
        "@babel/types": "^7.29.17"
      },
      "engines": {
        "node": ">=6.9.0"
      }
    },
    "node_modules/@babel/traverse": {
      "version": "7.29.20",
      "resolved": "https://registry.npmjs.org/@babel/traverse/-/traverse-7.29.20.tgz",
      "integrity": "sha512-yJWBUn9KwtMmRXwyAd0fSntKcxke1Mre5zP58Img03DpZnp1Rz/w4OFAn0y/7Jz3EaaonB8ENwe68URV8d8Rhg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@babel/code-frame": "^7.29.20",
        "@babel/generator": "^7.29.20",
        "@babel/helper-globals": "^7.29.17",
        "@babel/parser": "^7.29.20",
        "@babel/template": "^7.29.17",
        "@babel/types": "^7.29.20",
        "debug": "^4.3.1"
      },
      "engines": {
        "node": ">=6.9.0"
      }
    },
    "node_modules/@babel/types": {
      "version": "7.29.20",
      "resolved": "https://registry.npmjs.org/@babel/types/-/types-7.29.20.tgz",
      "integrity": "sha512-Ba/6lOf3owPUZdMZL2e28M8VRCJ9MTC8Kni0sIdTAneihvp+frPRIuVDBMktmpx2Wpk74ZH7OYQ+SZq+KN58Kg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@babel/helper-string-parser": "^7.29.20",
        "@babel/helper-validator-identifier": "^7.29.20"
      },
      "engines": {
        "node": ">=6.9.0"
      }
    },
    "node_modules/@emnapi/runtime": {
      "version": "1.11.3",
      "resolved": "https://registry.npmjs.org/@emnapi/runtime/-/runtime-1.11.3.tgz",
      "integrity": "sha512-Xz4Tpyki7XyrpbUK1jR1AhdAdaXyhhY4lZ3neLodmhpuWfy2PAQN5B46sAiU4liOXGLkHypn/qU+jvfWSCYYLA==",
      "license": "MIT",
      "optional": true,
      "dependencies": {
        "tslib": "^2.4.0"
      }
    },
    "node_modules/@eslint-community/eslint-utils": {
      "version": "4.10.1",
      "resolved": "https://registry.npmjs.org/@eslint-community/eslint-utils/-/eslint-utils-4.10.1.tgz",
      "integrity": "sha512-cuadcxVFE8sDK6iWJbs8Sn0av2Nrh2QSGQhVlBW9AaAHqHwjWsZHT8LJ4hFGPh7ASBV2deFdM7H/DPjulmh8rg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "eslint-visitor-keys": "^3.4.3"
      },
      "engines": {
        "node": "^12.22.0 || ^14.17.0 || >=16.0.0"
      },
      "funding": {
        "url": "https://opencollective.com/eslint"
      },
      "peerDependencies": {
        "eslint": "^6.0.0 || ^7.0.0 || >=8.0.0"
      }
    },
    "node_modules/@eslint-community/eslint-utils/node_modules/eslint-visitor-keys": {
      "version": "3.4.3",
      "resolved": "https://registry.npmjs.org/eslint-visitor-keys/-/eslint-visitor-keys-3.4.3.tgz",
      "integrity": "sha512-wpc+LXeiyiisxPlEkUzU6svyS1frIO3Mgxj1fdy7Pm8Ygzguax2N3Fa/D/ag1WqbOprdI+uY6wMUl8/a2G+iag==",
      "dev": true,
      "license": "Apache-2.0",
      "engines": {
        "node": "^12.22.0 || ^14.17.0 || >=16.0.0"
      },
      "funding": {
        "url": "https://opencollective.com/eslint"
      }
    },
    "node_modules/@eslint-community/regexpp": {
      "version": "4.12.4",
      "resolved": "https://registry.npmjs.org/@eslint-community/regexpp/-/regexpp-4.12.4.tgz",
      "integrity": "sha512-1qH3WeISXHFS8P3QI0lntHlMrlfTh1OarxlRbPNDEkSCqoyXC3apBE7MDyRKOL8HpuW48aQtff30wvEFww/4ww==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": "^12.0.0 || ^14.0.0 || >=16.0.0"
      }
    },
    "node_modules/@eslint/config-array": {
      "version": "0.21.2",
      "resolved": "https://registry.npmjs.org/@eslint/config-array/-/config-array-0.21.2.tgz",
      "integrity": "sha512-nJl2KGTlrf9GjLimgIru+V/mzgSK0ABCDQRvxw5BjURL7WfH5uoWmizbH7QB6MmnMBd8cIC9uceWnezL1VZWWw==",
      "dev": true,
      "license": "Apache-2.0",
      "dependencies": {
        "@eslint/object-schema": "^2.1.7",
        "debug": "^4.3.1",
        "minimatch": "^3.1.5"
      },
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      }
    },
    "node_modules/@eslint/config-helpers": {
      "version": "0.4.2",
      "resolved": "https://registry.npmjs.org/@eslint/config-helpers/-/config-helpers-0.4.2.tgz",
      "integrity": "sha512-gBrxN88gOIf3R7ja5K9slwNayVcZgK6SOUORm2uBzTeIEfeVaIhOpCtTox3P6R7o2jLFwLFTLnC7kU/RGcYEgw==",
      "dev": true,
      "license": "Apache-2.0",
      "dependencies": {
        "@eslint/core": "^0.17.0"
      },
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      }
    },
    "node_modules/@eslint/core": {
      "version": "0.17.0",
      "resolved": "https://registry.npmjs.org/@eslint/core/-/core-0.17.0.tgz",
      "integrity": "sha512-yL/sLrpmtDaFEiUj1osRP4TI2MDz1AddJL+jZ7KSqvBuliN4xqYY54IfdN8qD8Toa6g1iloph1fxQNkjOxrrpQ==",
      "dev": true,
      "license": "Apache-2.0",
      "dependencies": {
        "@types/json-schema": "^7.0.15"
      },
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      }
    },
    "node_modules/@eslint/eslintrc": {
      "version": "3.3.7",
      "resolved": "https://registry.npmjs.org/@eslint/eslintrc/-/eslintrc-3.3.7.tgz",
      "integrity": "sha512-F42g89Qd5oAWtp0k0nnSrjziAKza7w8SVT4mStc18LZMaRb4J1HQAHLCalEtDCxrTuksx7NU9qsmeLwpOfPqWw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "ajv": "^6.14.0",
        "debug": "^4.3.2",
        "espree": "^10.0.1",
        "globals": "^14.0.0",
        "ignore": "^5.2.0",
        "import-fresh": "^3.2.1",
        "js-yaml": "^4.3.2",
        "minimatch": "^3.1.5",
        "strip-json-comments": "^3.1.1"
      },
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      },
      "funding": {
        "url": "https://opencollective.com/eslint"
      }
    },
    "node_modules/@eslint/js": {
      "version": "9.39.5",
      "resolved": "https://registry.npmjs.org/@eslint/js/-/js-9.39.5.tgz",
      "integrity": "sha512-QywQuszQh77pIXCsq998c8hbhSTI/azTty1Z6N53dmAudKHhy573j3yvRLsX2BSp8YpLtoCEG8E9DJe+8zUh4A==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      },
      "funding": {
        "url": "https://eslint.org/donate"
      }
    },
    "node_modules/@eslint/object-schema": {
      "version": "2.1.7",
      "resolved": "https://registry.npmjs.org/@eslint/object-schema/-/object-schema-2.1.7.tgz",
      "integrity": "sha512-VtAOaymWVfZcmZbp6E2mympDIHvyjXs/12LqWYjVw6qjrfF+VK+fyG33kChz3nnK+SU5/NeHOqrTEHS8sXO3OA==",
      "dev": true,
      "license": "Apache-2.0",
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      }
    },
    "node_modules/@eslint/plugin-kit": {
      "version": "0.4.1",
      "resolved": "https://registry.npmjs.org/@eslint/plugin-kit/-/plugin-kit-0.4.1.tgz",
      "integrity": "sha512-43/qtrDUokr7LJqoF2c3+RInu/t4zfrpYdoSDfYyhg52rwLV6TnOvdG4fXm7IkSB3wErkcmJS9iEhjVtOSEjjA==",
      "dev": true,
      "license": "Apache-2.0",
      "dependencies": {
        "@eslint/core": "^0.17.0",
        "levn": "^0.4.1"
      },
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      }
    },
    "node_modules/@exodus/bytes": {
      "version": "1.16.0",
      "resolved": "https://registry.npmjs.org/@exodus/bytes/-/bytes-1.16.0.tgz",
      "integrity": "sha512-IcpW84uEn3N7ETtNZMlxKhfl6Pec8rUNGOTBtWbK1FKhJxIFAptZyVrvVRVBimAJxJCgc3PxepxkdWWG4DVzfA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": "^20.19.0 || ^22.12.0 || >=24.0.0"
      },
      "peerDependencies": {
        "@noble/hashes": "^1.8.0 || ^2.0.0"
      },
      "peerDependenciesMeta": {
        "@noble/hashes": {
          "optional": true
        }
      }
    },
    "node_modules/@humanfs/core": {
      "version": "0.19.2",
      "resolved": "https://registry.npmjs.org/@humanfs/core/-/core-0.19.2.tgz",
      "integrity": "sha512-UhXNm+CFMWcbChXywFwkmhqjs3PRCmcSa/hfBgLIb7oQ5HNb1wS0icWsGtSAUNgefHeI+eBrA8I1fxmbHsGdvA==",
      "dev": true,
      "license": "Apache-2.0",
      "dependencies": {
        "@humanfs/types": "^0.15.0"
      },
      "engines": {
        "node": ">=18.18.0"
      }
    },
    "node_modules/@humanfs/node": {
      "version": "0.16.8",
      "resolved": "https://registry.npmjs.org/@humanfs/node/-/node-0.16.8.tgz",
      "integrity": "sha512-gE1eQNZ3R++kTzFUpdGlpmy8kDZD/MLyHqDwqjkVQI0JMdI1D51sy1H958PNXYkM2rAac7e5/CnIKZrHtPh3BQ==",
      "dev": true,
      "license": "Apache-2.0",
      "dependencies": {
        "@humanfs/core": "^0.19.2",
        "@humanfs/types": "^0.15.0",
        "@humanwhocodes/retry": "^0.4.0"
      },
      "engines": {
        "node": ">=18.18.0"
      }
    },
    "node_modules/@humanfs/types": {
      "version": "0.15.0",
      "resolved": "https://registry.npmjs.org/@humanfs/types/-/types-0.15.0.tgz",
      "integrity": "sha512-ZZ1w0aoQkwuUuC7Yf+7sdeaNfqQiiLcSRbfI08oAxqLtpXQr9AIVX7Ay7HLDuiLYAaFPu8oBYNq/QIi9URHJ3Q==",
      "dev": true,
      "license": "Apache-2.0",
      "engines": {
        "node": ">=18.18.0"
      }
    },
    "node_modules/@humanwhocodes/module-importer": {
      "version": "1.0.1",
      "resolved": "https://registry.npmjs.org/@humanwhocodes/module-importer/-/module-importer-1.0.1.tgz",
      "integrity": "sha512-bxveV4V8v5Yb4ncFTT3rPSgZBOpCkjfK0y4oVVVJwIuDVBRMDXrPyXRL988i5ap9m9bnyEEjWfm5WkBmtffLfA==",
      "dev": true,
      "license": "Apache-2.0",
      "engines": {
        "node": ">=12.22"
      },
      "funding": {
        "type": "github",
        "url": "https://github.com/sponsors/nzakas"
      }
    },
    "node_modules/@humanwhocodes/retry": {
      "version": "0.4.3",
      "resolved": "https://registry.npmjs.org/@humanwhocodes/retry/-/retry-0.4.3.tgz",
      "integrity": "sha512-bV0Tgo9K4hfPCek+aMAn81RppFKv2ySDQeMoSZuvTASywNTnVJCArCZE2FWqpvIatKu7VMRLWlR1EazvVhDyhQ==",
      "dev": true,
      "license": "Apache-2.0",
      "engines": {
        "node": ">=18.18"
      },
      "funding": {
        "type": "github",
        "url": "https://github.com/sponsors/nzakas"
      }
    },
    "node_modules/@img/colour": {
      "version": "1.1.0",
      "resolved": "https://registry.npmjs.org/@img/colour/-/colour-1.1.0.tgz",
      "integrity": "sha512-Td76q7j57o/tLVdgS746cYARfSyxk8iEfRxewL9h4OMzYhbW4TAcppl0mT4eyqXddh6L/jwoM75mo7ixa/pCeQ==",
      "license": "MIT",
      "optional": true,
      "engines": {
        "node": ">=18"
      }
    },
    "node_modules/@img/sharp-darwin-arm64": {
      "version": "0.35.6",
      "resolved": "https://registry.npmjs.org/@img/sharp-darwin-arm64/-/sharp-darwin-arm64-0.35.6.tgz",
      "integrity": "sha512-KYADSb7k/uEBsH4qROTt7d3Kyw/6EhJ7U3cfAnS3lNLahelMWpLkCNkkYQEcC0fvo2B5v4zbRS+iNvcARKS57A==",
      "cpu": [
        "arm64"
      ],
      "license": "Apache-2.0",
      "optional": true,
      "os": [
        "darwin"
      ],
      "engines": {
        "node": ">=20.9.0"
      },
      "funding": {
        "url": "https://opencollective.com/libvips"
      },
      "optionalDependencies": {
        "@img/sharp-libvips-darwin-arm64": "1.3.5"
      }
    },
    "node_modules/@img/sharp-darwin-x64": {
      "version": "0.35.6",
      "resolved": "https://registry.npmjs.org/@img/sharp-darwin-x64/-/sharp-darwin-x64-0.35.6.tgz",
      "integrity": "sha512-JmPryNzWaIMVgJp0wtGH9Cnzg2y9iZBCh0ZpydpjX81GrrJ6TV5fdZ2iqY/41dzXZNi7zUfNCrOEO/gyxb9WzA==",
      "cpu": [
        "x64"
      ],
      "license": "Apache-2.0",
      "optional": true,
      "os": [
        "darwin"
      ],
      "engines": {
        "node": ">=20.9.0"
      },
      "funding": {
        "url": "https://opencollective.com/libvips"
      },
      "optionalDependencies": {
        "@img/sharp-libvips-darwin-x64": "1.3.5"
      }
    },
    "node_modules/@img/sharp-freebsd-wasm32": {
      "version": "0.35.6",
      "resolved": "https://registry.npmjs.org/@img/sharp-freebsd-wasm32/-/sharp-freebsd-wasm32-0.35.6.tgz",
      "integrity": "sha512-LJKJXPzEEodPm/sxojGM3Hyw+ZRLEyiGWb7kbFSKp45Myu5z6Nz8AtXvPxRPYLqrovf57fVx2vMJjp8QpyK1kw==",
      "license": "Apache-2.0",
      "optional": true,
      "os": [
        "freebsd"
      ],
      "dependencies": {
        "@img/sharp-wasm32": "0.35.6"
      },
      "engines": {
        "node": ">=20.9.0"
      },
      "funding": {
        "url": "https://opencollective.com/libvips"
      }
    },
    "node_modules/@img/sharp-libvips-darwin-arm64": {
      "version": "1.3.5",
      "resolved": "https://registry.npmjs.org/@img/sharp-libvips-darwin-arm64/-/sharp-libvips-darwin-arm64-1.3.5.tgz",
      "integrity": "sha512-MJiGpG6czDeMzK6UdnrrCLYJEouGtLtsqiZZK8MOk0i+GPuKQ+lcpt7Hdi28h5Q0PLGpgTSm1AdWtAxSn6CD+A==",
      "cpu": [
        "arm64"
      ],
      "license": "LGPL-3.0-or-later",
      "optional": true,
      "os": [
        "darwin"
      ],
      "funding": {
        "url": "https://opencollective.com/libvips"
      }
    },
    "node_modules/@img/sharp-libvips-darwin-x64": {
      "version": "1.3.5",
      "resolved": "https://registry.npmjs.org/@img/sharp-libvips-darwin-x64/-/sharp-libvips-darwin-x64-1.3.5.tgz",
      "integrity": "sha512-jFJxbGYWkY2heVwjNBMGq0C3p/iXO185mnTXXHmMsSU++/gUJRKRaeyEkNXAMq4/G5S+0wgI9cgJi6uPI+N1xw==",
      "cpu": [
        "x64"
      ],
      "license": "LGPL-3.0-or-later",
      "optional": true,
      "os": [
        "darwin"
      ],
      "funding": {
        "url": "https://opencollective.com/libvips"
      }
    },
    "node_modules/@img/sharp-libvips-linux-arm": {
      "version": "1.3.5",
      "resolved": "https://registry.npmjs.org/@img/sharp-libvips-linux-arm/-/sharp-libvips-linux-arm-1.3.5.tgz",
      "integrity": "sha512-rxz62CIW3nu8nVQtjNzLsxU3I590vF3KyD5WIlGAxkFRAF8SRgCxuwJDxMUDFoRXDohHFuBO9l3KNOBY4FfPzQ==",
      "cpu": [
        "arm"
      ],
      "libc": [
        "glibc"
      ],
      "license": "LGPL-3.0-or-later",
      "optional": true,
      "os": [
        "linux"
      ],
      "funding": {
        "url": "https://opencollective.com/libvips"
      }
    },
    "node_modules/@img/sharp-libvips-linux-arm64": {
      "version": "1.3.5",
      "resolved": "https://registry.npmjs.org/@img/sharp-libvips-linux-arm64/-/sharp-libvips-linux-arm64-1.3.5.tgz",
      "integrity": "sha512-uobFASVW42cKPBb+Vzk/ISzq9POzJ2BurZFvZqamTctzBxcAHc8mOBg3m+kxywHoDaOFziZeTg6uCcMv3s3vkA==",
      "cpu": [
        "arm64"
      ],
      "libc": [
        "glibc"
      ],
      "license": "LGPL-3.0-or-later",
      "optional": true,
      "os": [
        "linux"
      ],
      "funding": {
        "url": "https://opencollective.com/libvips"
      }
    },
    "node_modules/@img/sharp-libvips-linux-ppc64": {
      "version": "1.3.5",
      "resolved": "https://registry.npmjs.org/@img/sharp-libvips-linux-ppc64/-/sharp-libvips-linux-ppc64-1.3.5.tgz",
      "integrity": "sha512-GGNQrxW1GlzSrAYU1s0e6Uf8w24xefGnqxdeC5nebMq/3vG5zhn1nejvUOEmCP97K2W8OnE3jkz+mJiYZonR9g==",
      "cpu": [
        "ppc64"
      ],
      "libc": [
        "glibc"
      ],
      "license": "LGPL-3.0-or-later",
      "optional": true,
      "os": [
        "linux"
      ],
      "funding": {
        "url": "https://opencollective.com/libvips"
      }
    },
    "node_modules/@img/sharp-libvips-linux-riscv64": {
      "version": "1.3.5",
      "resolved": "https://registry.npmjs.org/@img/sharp-libvips-linux-riscv64/-/sharp-libvips-linux-riscv64-1.3.5.tgz",
      "integrity": "sha512-GPkVkpYZ0SUIntq4rVW5rdw9MDYCMHnRk4rk7jUb9kyBHaK4hZIyzaco5c4scbcOrihrx00ju2moYIVwaQb76g==",
      "cpu": [
        "riscv64"
      ],
      "libc": [
        "glibc"
      ],
      "license": "LGPL-3.0-or-later",
      "optional": true,
      "os": [
        "linux"
      ],
      "funding": {
        "url": "https://opencollective.com/libvips"
      }
    },
    "node_modules/@img/sharp-libvips-linux-s390x": {
      "version": "1.3.5",
      "resolved": "https://registry.npmjs.org/@img/sharp-libvips-linux-s390x/-/sharp-libvips-linux-s390x-1.3.5.tgz",
      "integrity": "sha512-euEyiYAiYzQsQaMiD2ozdHIhv6z7zpQAQ/+DF4U+rK+WX5O/HOtoUG4gzE9RDG3SnH14fjmb0doIETOmSXIXnQ==",
      "cpu": [
        "s390x"
      ],
      "libc": [
        "glibc"
      ],
      "license": "LGPL-3.0-or-later",
      "optional": true,
      "os": [
        "linux"
      ],
      "funding": {
        "url": "https://opencollective.com/libvips"
      }
    },
    "node_modules/@img/sharp-libvips-linux-x64": {
      "version": "1.3.5",
      "resolved": "https://registry.npmjs.org/@img/sharp-libvips-linux-x64/-/sharp-libvips-linux-x64-1.3.5.tgz",
      "integrity": "sha512-3VGDsRGFGVidz6AIeLWYxNlo6yZizVkEr0O3dgex6rsNHtCm6jgIj6bseSfOamn8Nq/Hcw6JZ9TxTT5ASjy+Sg==",
      "cpu": [
        "x64"
      ],
      "libc": [
        "glibc"
      ],
      "license": "LGPL-3.0-or-later",
      "optional": true,
      "os": [
        "linux"
      ],
      "funding": {
        "url": "https://opencollective.com/libvips"
      }
    },
    "node_modules/@img/sharp-libvips-linuxmusl-arm64": {
      "version": "1.3.5",
      "resolved": "https://registry.npmjs.org/@img/sharp-libvips-linuxmusl-arm64/-/sharp-libvips-linuxmusl-arm64-1.3.5.tgz",
      "integrity": "sha512-9HL8D3phclHet2O7tYDc2iCvXWwK53K2Aq8vAhyRP0sGlaaPkNrjPSIHB0Zv70OV/k2XEOfM/R/TOQZf5YqTuA==",
      "cpu": [
        "arm64"
      ],
      "libc": [
        "musl"
      ],
      "license": "LGPL-3.0-or-later",
      "optional": true,
      "os": [
        "linux"
      ],
      "funding": {
        "url": "https://opencollective.com/libvips"
      }
    },
    "node_modules/@img/sharp-libvips-linuxmusl-x64": {
      "version": "1.3.5",
      "resolved": "https://registry.npmjs.org/@img/sharp-libvips-linuxmusl-x64/-/sharp-libvips-linuxmusl-x64-1.3.5.tgz",
      "integrity": "sha512-jqKulDPZucLJvnGhItA8h48eIiV8NbN5pPhYfv2KOYAA7JhuKSLIyrkhXcSoOpeTGpp6M9ALEPWR3WSD1lWTFg==",
      "cpu": [
        "x64"
      ],
      "libc": [
        "musl"
      ],
      "license": "LGPL-3.0-or-later",
      "optional": true,
      "os": [
        "linux"
      ],
      "funding": {
        "url": "https://opencollective.com/libvips"
      }
    },
    "node_modules/@img/sharp-linux-arm": {
      "version": "0.35.6",
      "resolved": "https://registry.npmjs.org/@img/sharp-linux-arm/-/sharp-linux-arm-0.35.6.tgz",
      "integrity": "sha512-Bt+upJ9wz8U77LRFAX+Js8m4YV77rSJzQaproiujWp+iuGixrb5K7fiB45r4z6Ggr2bNKtwOTAAYz/QwfLtGjw==",
      "cpu": [
        "arm"
      ],
      "libc": [
        "glibc"
      ],
      "license": "Apache-2.0",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">=20.9.0"
      },
      "funding": {
        "url": "https://opencollective.com/libvips"
      },
      "optionalDependencies": {
        "@img/sharp-libvips-linux-arm": "1.3.5"
      }
    },
    "node_modules/@img/sharp-linux-arm64": {
      "version": "0.35.6",
      "resolved": "https://registry.npmjs.org/@img/sharp-linux-arm64/-/sharp-linux-arm64-0.35.6.tgz",
      "integrity": "sha512-XcdFuf3VFqBnbe6GzK2HJVrm4qxZFjvVt7MUO3+kIY2vVVt92/6RgnFlyYPr2jIMMYh2L0u3y6Cu51W+vlDeXg==",
      "cpu": [
        "arm64"
      ],
      "libc": [
        "glibc"
      ],
      "license": "Apache-2.0",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">=20.9.0"
      },
      "funding": {
        "url": "https://opencollective.com/libvips"
      },
      "optionalDependencies": {
        "@img/sharp-libvips-linux-arm64": "1.3.5"
      }
    },
    "node_modules/@img/sharp-linux-ppc64": {
      "version": "0.35.6",
      "resolved": "https://registry.npmjs.org/@img/sharp-linux-ppc64/-/sharp-linux-ppc64-0.35.6.tgz",
      "integrity": "sha512-kjOL3DyNNtMZp/yMMNjak5F0LrAB0tdkI23mq5vLBqKBbT/z4+Xm3BIt588j/1OIuj2/zT37B6HuuL65KLDUJQ==",
      "cpu": [
        "ppc64"
      ],
      "libc": [
        "glibc"
      ],
      "license": "Apache-2.0",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">=20.9.0"
      },
      "funding": {
        "url": "https://opencollective.com/libvips"
      },
      "optionalDependencies": {
        "@img/sharp-libvips-linux-ppc64": "1.3.5"
      }
    },
    "node_modules/@img/sharp-linux-riscv64": {
      "version": "0.35.6",
      "resolved": "https://registry.npmjs.org/@img/sharp-linux-riscv64/-/sharp-linux-riscv64-0.35.6.tgz",
      "integrity": "sha512-Py3xmzx9Kdfon125Y8mhUxty+8HT002EZvXpO/5ChlBUssL7/wTsdioqe90ssgcKUacBIY6XPWDCNy3ga3vO7g==",
      "cpu": [
        "riscv64"
      ],
      "libc": [
        "glibc"
      ],
      "license": "Apache-2.0",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">=20.9.0"
      },
      "funding": {
        "url": "https://opencollective.com/libvips"
      },
      "optionalDependencies": {
        "@img/sharp-libvips-linux-riscv64": "1.3.5"
      }
    },
    "node_modules/@img/sharp-linux-s390x": {
      "version": "0.35.6",
      "resolved": "https://registry.npmjs.org/@img/sharp-linux-s390x/-/sharp-linux-s390x-0.35.6.tgz",
      "integrity": "sha512-zaUowlVkx7BNhLh4FwTiR3rPK24BzgdS31V2FBdYZPVPqCjevlWj+UyoEvAjUEsaVAIBBWvJ3ykExLgMAIz/rQ==",
      "cpu": [
        "s390x"
      ],
      "libc": [
        "glibc"
      ],
      "license": "Apache-2.0",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">=20.9.0"
      },
      "funding": {
        "url": "https://opencollective.com/libvips"
      },
      "optionalDependencies": {
        "@img/sharp-libvips-linux-s390x": "1.3.5"
      }
    },
    "node_modules/@img/sharp-linux-x64": {
      "version": "0.35.6",
      "resolved": "https://registry.npmjs.org/@img/sharp-linux-x64/-/sharp-linux-x64-0.35.6.tgz",
      "integrity": "sha512-z3/TzV7HWy04uyYKJwZPoUIbiKeFhDZCfDbnSs8QidcXNT+EIWm5TqveYCRqcpN3prdZsG4rp58ImdPZXmeKQQ==",
      "cpu": [
        "x64"
      ],
      "libc": [
        "glibc"
      ],
      "license": "Apache-2.0",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">=20.9.0"
      },
      "funding": {
        "url": "https://opencollective.com/libvips"
      },
      "optionalDependencies": {
        "@img/sharp-libvips-linux-x64": "1.3.5"
      }
    },
    "node_modules/@img/sharp-linuxmusl-arm64": {
      "version": "0.35.6",
      "resolved": "https://registry.npmjs.org/@img/sharp-linuxmusl-arm64/-/sharp-linuxmusl-arm64-0.35.6.tgz",
      "integrity": "sha512-1Zm1Fls7MArY5PYUDb9NXjm12oKCmhMoT0gd2u+gIzzXURtEe00Z7iBOYmgHmeSOk2vnQt1mQ73wvnRoWLT5Ag==",
      "cpu": [
        "arm64"
      ],
      "libc": [
        "musl"
      ],
      "license": "Apache-2.0",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">=20.9.0"
      },
      "funding": {
        "url": "https://opencollective.com/libvips"
      },
      "optionalDependencies": {
        "@img/sharp-libvips-linuxmusl-arm64": "1.3.5"
      }
    },
    "node_modules/@img/sharp-linuxmusl-x64": {
      "version": "0.35.6",
      "resolved": "https://registry.npmjs.org/@img/sharp-linuxmusl-x64/-/sharp-linuxmusl-x64-0.35.6.tgz",
      "integrity": "sha512-PW4giS1EckJ9xRssMaqByoapbipIlHqeisneFxzyMfe6DzWm7l0n7P/6pYXisNKVG0YCLpGi2O7SHlap0qn7Fg==",
      "cpu": [
        "x64"
      ],
      "libc": [
        "musl"
      ],
      "license": "Apache-2.0",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">=20.9.0"
      },
      "funding": {
        "url": "https://opencollective.com/libvips"
      },
      "optionalDependencies": {
        "@img/sharp-libvips-linuxmusl-x64": "1.3.5"
      }
    },
    "node_modules/@img/sharp-wasm32": {
      "version": "0.35.6",
      "resolved": "https://registry.npmjs.org/@img/sharp-wasm32/-/sharp-wasm32-0.35.6.tgz",
      "integrity": "sha512-rHnklXQRJbyqcbSXK6mKSep9M9XM70xtiYQfwmlgzlWDgXutzvDXRL8Si2lYleuypW1VENqZoupsiKJEaS0kjg==",
      "license": "Apache-2.0 AND LGPL-3.0-or-later AND MIT",
      "optional": true,
      "dependencies": {
        "@emnapi/runtime": "^1.11.3"
      },
      "engines": {
        "node": ">=20.9.0"
      },
      "funding": {
        "url": "https://opencollective.com/libvips"
      }
    },
    "node_modules/@img/sharp-webcontainers-wasm32": {
      "version": "0.35.6",
      "resolved": "https://registry.npmjs.org/@img/sharp-webcontainers-wasm32/-/sharp-webcontainers-wasm32-0.35.6.tgz",
      "integrity": "sha512-N7Bw58M1wpNGLdW7i0PQ79Mrp9btFePJEee68kD1ucxBcMbEwbQHGrzClqDZ1S7eNDK5LuSqs661VwW9LilAlA==",
      "cpu": [
        "wasm32"
      ],
      "license": "Apache-2.0",
      "optional": true,
      "dependencies": {
        "@img/sharp-wasm32": "0.35.6"
      },
      "engines": {
        "node": ">=20.9.0"
      },
      "funding": {
        "url": "https://opencollective.com/libvips"
      }
    },
    "node_modules/@img/sharp-win32-arm64": {
      "version": "0.35.6",
      "resolved": "https://registry.npmjs.org/@img/sharp-win32-arm64/-/sharp-win32-arm64-0.35.6.tgz",
      "integrity": "sha512-KpzGhqW+gri4DQI2qWNSWFluXyX6Ads+9I+zAvfTzBJGPV77M8fx7pNSrt/U9LiYpgQwLFxINl0QpKckYD5h3A==",
      "cpu": [
        "arm64"
      ],
      "license": "Apache-2.0 AND LGPL-3.0-or-later",
      "optional": true,
      "os": [
        "win32"
      ],
      "engines": {
        "node": ">=20.9.0"
      },
      "funding": {
        "url": "https://opencollective.com/libvips"
      }
    },
    "node_modules/@img/sharp-win32-ia32": {
      "version": "0.35.6",
      "resolved": "https://registry.npmjs.org/@img/sharp-win32-ia32/-/sharp-win32-ia32-0.35.6.tgz",
      "integrity": "sha512-c/6yly6sQDY0C4f95WJ798K6pkzVETMrxCoWeaZAS7G/GKdQAgJXZZ410KhTle0xsmVYn1APJgiuSERRIgX4FQ==",
      "cpu": [
        "ia32"
      ],
      "license": "Apache-2.0 AND LGPL-3.0-or-later",
      "optional": true,
      "os": [
        "win32"
      ],
      "engines": {
        "node": "^20.9.0"
      },
      "funding": {
        "url": "https://opencollective.com/libvips"
      }
    },
    "node_modules/@img/sharp-win32-x64": {
      "version": "0.35.6",
      "resolved": "https://registry.npmjs.org/@img/sharp-win32-x64/-/sharp-win32-x64-0.35.6.tgz",
      "integrity": "sha512-EUgDbmorr4LYwGXHxhioVad3HkCu3kFVuuDzIQqEKrk6XwOCxXEIgqQchMdZpzfb1rnWLa/jDlC2ZLU5hz6zNQ==",
      "cpu": [
        "x64"
      ],
      "license": "Apache-2.0 AND LGPL-3.0-or-later",
      "optional": true,
      "os": [
        "win32"
      ],
      "engines": {
        "node": ">=20.9.0"
      },
      "funding": {
        "url": "https://opencollective.com/libvips"
      }
    },
    "node_modules/@isaacs/nonrecursive-glob-match": {
      "version": "1.1.13",
      "resolved": "https://registry.npmjs.org/@isaacs/nonrecursive-glob-match/-/nonrecursive-glob-match-1.1.13.tgz",
      "integrity": "sha512-ap2HdFYRGVOtvlEWco4U6rroKG8eFIjVCZPggbCBzctGQ/b/U6AFpfYiQazEkpo7aHxf6e7rJjjuRttbcgCylQ==",
      "dev": true,
      "license": "BlueOak-1.0.0"
    },
    "node_modules/@jridgewell/gen-mapping": {
      "version": "0.3.13",
      "resolved": "https://registry.npmjs.org/@jridgewell/gen-mapping/-/gen-mapping-0.3.13.tgz",
      "integrity": "sha512-2kkt/7niJ6MgEPxF0bYdQ6etZaA+fQvDcLKckhy1yIQOzaoKjBBjSj63/aLVjYE3qhRt5dvM+uUyfCg6UKCBbA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@jridgewell/sourcemap-codec": "^1.5.0",
        "@jridgewell/trace-mapping": "^0.3.24"
      }
    },
    "node_modules/@jridgewell/remapping": {
      "version": "2.3.5",
      "resolved": "https://registry.npmjs.org/@jridgewell/remapping/-/remapping-2.3.5.tgz",
      "integrity": "sha512-LI9u/+laYG4Ds1TDKSJW2YPrIlcVYOwi2fUC6xB43lueCjgxV4lffOCZCtYFiH6TNOX+tQKXx97T4IKHbhyHEQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@jridgewell/gen-mapping": "^0.3.5",
        "@jridgewell/trace-mapping": "^0.3.24"
      }
    },
    "node_modules/@jridgewell/resolve-uri": {
      "version": "3.1.3",
      "resolved": "https://registry.npmjs.org/@jridgewell/resolve-uri/-/resolve-uri-3.1.3.tgz",
      "integrity": "sha512-lhTtjtoEArWBjismtfS761S9Hlyn+nIZqOZVYoZ1Xn82PMNMVnk+jj/NhC4fAXGTs7ydONcJiR5vyQBTMDu27g==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=6.0.0"
      }
    },
    "node_modules/@jridgewell/sourcemap-codec": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/@jridgewell/sourcemap-codec/-/sourcemap-codec-1.6.0.tgz",
      "integrity": "sha512-T7jf+5zgsZHwNJ4lvQ7/aezbyk0nNX+zJVWpmHA7VYsEx7a7qr5Rg5IbtJFqkgze5Y2sruq1RUY8Q837Od7iFw==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/@jridgewell/trace-mapping": {
      "version": "0.3.31",
      "resolved": "https://registry.npmjs.org/@jridgewell/trace-mapping/-/trace-mapping-0.3.31.tgz",
      "integrity": "sha512-zzNR+SdQSDJzc8joaeP8QQoCQr8NuYx2dIIytl1QeBEZHJ9uW6hebsrYgbz8hJwUQao3TWCMtmfV8Nu1twOLAw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@jridgewell/resolve-uri": "^3.1.0",
        "@jridgewell/sourcemap-codec": "^1.4.14"
      }
    },
    "node_modules/@next/env": {
      "version": "16.5.3",
      "resolved": "https://registry.npmjs.org/@next/env/-/env-16.5.3.tgz",
      "integrity": "sha512-nbG6LWUHzmaOmclRdHMWDlSUXqnCcYGlnDjSWCWt5YeuKNsRec3GQaBuG6mdK1lDYPnGTm6eurl7qbI4rwadwA==",
      "license": "MIT"
    },
    "node_modules/@next/eslint-plugin-next": {
      "version": "16.5.3",
      "resolved": "https://registry.npmjs.org/@next/eslint-plugin-next/-/eslint-plugin-next-16.5.3.tgz",
      "integrity": "sha512-n4h3UnNTOGCuab2o9msLmXKU/mWU8dkUeNzsVdq0tgRBgY3vvhR1W01vE3TfUkqvZdDnLQPd9WW4WjVgGRiqpw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@eslint-community/eslint-utils": "4.9.1",
        "fast-glob": "3.3.1"
      }
    },
    "node_modules/@next/eslint-plugin-next/node_modules/@eslint-community/eslint-utils": {
      "version": "4.9.1",
      "resolved": "https://registry.npmjs.org/@eslint-community/eslint-utils/-/eslint-utils-4.9.1.tgz",
      "integrity": "sha512-phrYmNiYppR7znFEdqgfWHXR6NCkZEK7hwWDHZUjit/2/U0r6XvkDl0SYnoM51Hq7FhCGdLDT6zxCCOY1hexsQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "eslint-visitor-keys": "^3.4.3"
      },
      "engines": {
        "node": "^12.22.0 || ^14.17.0 || >=16.0.0"
      },
      "funding": {
        "url": "https://opencollective.com/eslint"
      },
      "peerDependencies": {
        "eslint": "^6.0.0 || ^7.0.0 || >=8.0.0"
      }
    },
    "node_modules/@next/eslint-plugin-next/node_modules/eslint-visitor-keys": {
      "version": "3.4.3",
      "resolved": "https://registry.npmjs.org/eslint-visitor-keys/-/eslint-visitor-keys-3.4.3.tgz",
      "integrity": "sha512-wpc+LXeiyiisxPlEkUzU6svyS1frIO3Mgxj1fdy7Pm8Ygzguax2N3Fa/D/ag1WqbOprdI+uY6wMUl8/a2G+iag==",
      "dev": true,
      "license": "Apache-2.0",
      "engines": {
        "node": "^12.22.0 || ^14.17.0 || >=16.0.0"
      },
      "funding": {
        "url": "https://opencollective.com/eslint"
      }
    },
    "node_modules/@next/safe-image-optimization": {
      "version": "0.0.5",
      "resolved": "https://registry.npmjs.org/@next/safe-image-optimization/-/safe-image-optimization-0.0.5.tgz",
      "integrity": "sha512-KlYlGEYo8Jc80n00QN9d2UALO5V92sk8/b7iR1/AFgVEtmU+gXK5OWCSBIt+a3+jUPe4clOXEi8LaQuXVKEbLw==",
      "license": "MIT",
      "engines": {
        "node": ">= 20.9.0"
      },
      "optionalDependencies": {
        "@next/safe-image-optimization-darwin-arm64": "0.0.5",
        "@next/safe-image-optimization-darwin-x64": "0.0.5",
        "@next/safe-image-optimization-freebsd-wasm": "0.0.5",
        "@next/safe-image-optimization-linux-arm64-gnu": "0.0.5",
        "@next/safe-image-optimization-linux-arm64-musl": "0.0.5",
        "@next/safe-image-optimization-linux-riscv64-gnu": "0.0.5",
        "@next/safe-image-optimization-linux-x64-gnu": "0.0.5",
        "@next/safe-image-optimization-linux-x64-musl": "0.0.5",
        "@next/safe-image-optimization-webcontainers-wasm": "0.0.5",
        "@next/safe-image-optimization-win32-arm64-msvc": "0.0.5",
        "@next/safe-image-optimization-win32-x64-msvc": "0.0.5"
      },
      "peerDependencies": {
        "@next/safe-image-optimization-wasm32": "0.0.5"
      },
      "peerDependenciesMeta": {
        "@next/safe-image-optimization-wasm32": {
          "optional": true
        }
      }
    },
    "node_modules/@next/safe-image-optimization-darwin-arm64": {
      "version": "0.0.5",
      "resolved": "https://registry.npmjs.org/@next/safe-image-optimization-darwin-arm64/-/safe-image-optimization-darwin-arm64-0.0.5.tgz",
      "integrity": "sha512-eLmNqQUXb15/Rxdax/VJAgumutFqlSs5pcWYFYv/34UXaI9uTaguhBcPCkSlJWzrpmtLhDWR/iF86efmmcglJA==",
      "cpu": [
        "arm64"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "darwin"
      ]
    },
    "node_modules/@next/safe-image-optimization-darwin-x64": {
      "version": "0.0.5",
      "resolved": "https://registry.npmjs.org/@next/safe-image-optimization-darwin-x64/-/safe-image-optimization-darwin-x64-0.0.5.tgz",
      "integrity": "sha512-SpqHyvCK+jtk3M+59OVW03TMhBzTiCIUBsXyRljwywbY55TaihFHeh0LbIxEx4jICQ/bSP/WtaD4CzBjYqU8Jg==",
      "cpu": [
        "x64"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "darwin"
      ]
    },
    "node_modules/@next/safe-image-optimization-freebsd-wasm": {
      "version": "0.0.5",
      "resolved": "https://registry.npmjs.org/@next/safe-image-optimization-freebsd-wasm/-/safe-image-optimization-freebsd-wasm-0.0.5.tgz",
      "integrity": "sha512-S/xpJgpT896h4810OAeeuktMUvpYZkufyZNmtJt1IqJ//0a/nRrDjS8gN2UZZqkdiZ26mGYQCxBj8TpObcDzHg==",
      "license": "MIT",
      "optional": true,
      "os": [
        "freebsd"
      ]
    },
    "node_modules/@next/safe-image-optimization-linux-arm64-gnu": {
      "version": "0.0.5",
      "resolved": "https://registry.npmjs.org/@next/safe-image-optimization-linux-arm64-gnu/-/safe-image-optimization-linux-arm64-gnu-0.0.5.tgz",
      "integrity": "sha512-pZYheG6IhQq12VBIdLtUAtbq1yPNzNQEYfqZJXqtQ1+P19rejv44Wxrtfe3JaAciOo+UTXeM+rS9FICrwWJ7/w==",
      "cpu": [
        "arm64"
      ],
      "libc": [
        "glibc"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ]
    },
    "node_modules/@next/safe-image-optimization-linux-arm64-musl": {
      "version": "0.0.5",
      "resolved": "https://registry.npmjs.org/@next/safe-image-optimization-linux-arm64-musl/-/safe-image-optimization-linux-arm64-musl-0.0.5.tgz",
      "integrity": "sha512-g2lSdTmpnU2ULugbJtNhzhV669YSpPY6byzu7YV/7qV03jbqagfH8P4YimUAsh19WXNqggSYbdR1UlQ//z1n1Q==",
      "cpu": [
        "arm64"
      ],
      "libc": [
        "musl"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ]
    },
    "node_modules/@next/safe-image-optimization-linux-riscv64-gnu": {
      "version": "0.0.5",
      "resolved": "https://registry.npmjs.org/@next/safe-image-optimization-linux-riscv64-gnu/-/safe-image-optimization-linux-riscv64-gnu-0.0.5.tgz",
      "integrity": "sha512-N1R6Dznkh17P0YMNCBQ51L92wEsiDP9aN8XyscAl0oCV7wUopTKLK48FY7WQRNh24jwmOOUDW7IN+QL5ULN8TA==",
      "cpu": [
        "riscv64"
      ],
      "libc": [
        "glibc"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ]
    },
    "node_modules/@next/safe-image-optimization-linux-x64-gnu": {
      "version": "0.0.5",
      "resolved": "https://registry.npmjs.org/@next/safe-image-optimization-linux-x64-gnu/-/safe-image-optimization-linux-x64-gnu-0.0.5.tgz",
      "integrity": "sha512-rxBGESBTQdfisRmo+FgeQCVlPW5MQNLG3A6SSRsXNvQKO7K94jeVcauKNC/q1XVLbLxESBIyCEl8Gn766IqZiw==",
      "cpu": [
        "x64"
      ],
      "libc": [
        "glibc"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ]
    },
    "node_modules/@next/safe-image-optimization-linux-x64-musl": {
      "version": "0.0.5",
      "resolved": "https://registry.npmjs.org/@next/safe-image-optimization-linux-x64-musl/-/safe-image-optimization-linux-x64-musl-0.0.5.tgz",
      "integrity": "sha512-KEi4amkdIZWcjhs8p1oadtcyYMJFczwgmv3yuwoCFevOf1X2Xz0nkM1zu6HFnwOUQMqnzpMaDccxBkGovbPqtg==",
      "cpu": [
        "x64"
      ],
      "libc": [
        "musl"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ]
    },
    "node_modules/@next/safe-image-optimization-webcontainers-wasm": {
      "version": "0.0.5",
      "resolved": "https://registry.npmjs.org/@next/safe-image-optimization-webcontainers-wasm/-/safe-image-optimization-webcontainers-wasm-0.0.5.tgz",
      "integrity": "sha512-IhmSJ+5fTIVQW8bWqtviIQo43RZuiVmoJaCOB86Bi2tRrov1GdrFOvA9dboUJXy4sgCy38wxt2Ea0aLWLhG1+w==",
      "cpu": [
        "wasm32"
      ],
      "license": "MIT",
      "optional": true
    },
    "node_modules/@next/safe-image-optimization-win32-arm64-msvc": {
      "version": "0.0.5",
      "resolved": "https://registry.npmjs.org/@next/safe-image-optimization-win32-arm64-msvc/-/safe-image-optimization-win32-arm64-msvc-0.0.5.tgz",
      "integrity": "sha512-P1NN2LzIXhZ79/F5VP+BURACSoqF7UnGT9Xm8fGFg4SHFRjxA3kT0czdEPkSkYOnNtpcUc5G4gkONBV9nTT4kQ==",
      "cpu": [
        "arm64"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "win32"
      ]
    },
    "node_modules/@next/safe-image-optimization-win32-x64-msvc": {
      "version": "0.0.5",
      "resolved": "https://registry.npmjs.org/@next/safe-image-optimization-win32-x64-msvc/-/safe-image-optimization-win32-x64-msvc-0.0.5.tgz",
      "integrity": "sha512-TgGf3u/dnGZnnHd+BPBnZC80Uj7qt5ZGVF8sH2yc5+qTPZZERnqAhLW2/r6KTCdf/E0dIJWmka7KYOtyF5zqjw==",
      "cpu": [
        "x64"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "win32"
      ]
    },
    "node_modules/@next/swc-darwin-arm64": {
      "version": "16.5.3",
      "resolved": "https://registry.npmjs.org/@next/swc-darwin-arm64/-/swc-darwin-arm64-16.5.3.tgz",
      "integrity": "sha512-xo53+fVGnnL/jeFeLj0UvT9b1DV7g7MMok5prtyeyfZTITRXwEJCTZbD1i1GMB/imHrhgdRHoPyo7fZKxmIb4w==",
      "cpu": [
        "arm64"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "darwin"
      ],
      "engines": {
        "node": ">= 10"
      }
    },
    "node_modules/@next/swc-darwin-x64": {
      "version": "16.5.3",
      "resolved": "https://registry.npmjs.org/@next/swc-darwin-x64/-/swc-darwin-x64-16.5.3.tgz",
      "integrity": "sha512-UvvF2wy1pJ/wWflVN5JyfGv2LZjJis9DkubPA3sEtEs6VQ6iYYycmCo4E90BluPY18QVm6cBgRShrpMAKpzzkA==",
      "cpu": [
        "x64"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "darwin"
      ],
      "engines": {
        "node": ">= 10"
      }
    },
    "node_modules/@next/swc-linux-arm64-gnu": {
      "version": "16.5.3",
      "resolved": "https://registry.npmjs.org/@next/swc-linux-arm64-gnu/-/swc-linux-arm64-gnu-16.5.3.tgz",
      "integrity": "sha512-WkT2WuWhFtTstXYxzg+v3tHkZb/+9ju4+ymnkUfcVGEFq7/gMFHTkgytLeirT8H9F3sHPvruCqIvrjfDoK2zTg==",
      "cpu": [
        "arm64"
      ],
      "libc": [
        "glibc"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">= 10"
      }
    },
    "node_modules/@next/swc-linux-arm64-musl": {
      "version": "16.5.3",
      "resolved": "https://registry.npmjs.org/@next/swc-linux-arm64-musl/-/swc-linux-arm64-musl-16.5.3.tgz",
      "integrity": "sha512-SE6N1V+VNpyubI5A0ubBsFs2KLqyUoGLWdR79Wbm5K1xyzOO/37LbYREyQ+8DZtkZajTqDd0trj/9WMV7NNb7g==",
      "cpu": [
        "arm64"
      ],
      "libc": [
        "musl"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">= 10"
      }
    },
    "node_modules/@next/swc-linux-x64-gnu": {
      "version": "16.5.3",
      "resolved": "https://registry.npmjs.org/@next/swc-linux-x64-gnu/-/swc-linux-x64-gnu-16.5.3.tgz",
      "integrity": "sha512-a4NaZ57dpkNJdm82l+tzHht5LzPuM5zlHQ1dQfBAP2WMNSREJc9DGI34QHCHuKb6i5CrrvtG0nyaeTTdZoMLMA==",
      "cpu": [
        "x64"
      ],
      "libc": [
        "glibc"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">= 10"
      }
    },
    "node_modules/@next/swc-linux-x64-musl": {
      "version": "16.5.3",
      "resolved": "https://registry.npmjs.org/@next/swc-linux-x64-musl/-/swc-linux-x64-musl-16.5.3.tgz",
      "integrity": "sha512-fTRp3ylpYTflgPS0mK5JI0zQVpux2wO8plcuXA/NUb1QsvfGejG4uQREWtiGLwYePQy12UL/QbtUEUXPEbCC1Q==",
      "cpu": [
        "x64"
      ],
      "libc": [
        "musl"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">= 10"
      }
    },
    "node_modules/@next/swc-win32-arm64-msvc": {
      "version": "16.5.3",
      "resolved": "https://registry.npmjs.org/@next/swc-win32-arm64-msvc/-/swc-win32-arm64-msvc-16.5.3.tgz",
      "integrity": "sha512-zcyCKbHd5ICLWYVSxZlbexmkMsnMk0p+1n7/ZU2YiVOQ1A/hYBuxcJJxNBzb+DyTn09hxSpFiO7psgbBT0dxNg==",
      "cpu": [
        "arm64"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "win32"
      ],
      "engines": {
        "node": ">= 10"
      }
    },
    "node_modules/@next/swc-win32-x64-msvc": {
      "version": "16.5.3",
      "resolved": "https://registry.npmjs.org/@next/swc-win32-x64-msvc/-/swc-win32-x64-msvc-16.5.3.tgz",
      "integrity": "sha512-TwnpMTU8jLdN/bPCQpCebVV/8piHpVtp8hbKWoowMWNJnclFgWAgO9kfdqiFTes8E7CofNZSgOL6rgHh8NodUA==",
      "cpu": [
        "x64"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "win32"
      ],
      "engines": {
        "node": ">= 10"
      }
    },
    "node_modules/@nodelib/fs.scandir": {
      "version": "2.1.5",
      "resolved": "https://registry.npmjs.org/@nodelib/fs.scandir/-/fs.scandir-2.1.5.tgz",
      "integrity": "sha512-vq24Bq3ym5HEQm2NKCr3yXDwjc7vTsEThRDnkp2DK9p1uqLR+DHurm/NOTo0KG7HYHU7eppKZj3MyqYuMBf62g==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@nodelib/fs.stat": "2.0.5",
        "run-parallel": "^1.1.9"
      },
      "engines": {
        "node": ">= 8"
      }
    },
    "node_modules/@nodelib/fs.stat": {
      "version": "2.0.5",
      "resolved": "https://registry.npmjs.org/@nodelib/fs.stat/-/fs.stat-2.0.5.tgz",
      "integrity": "sha512-RkhPPp2zrqDAQA/2jNhnztcPAlv64XdhIp7a7454A5ovI7Bukxgt7MX7udwAu3zg1DcpPU0rz3VV1SeaqvY4+A==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 8"
      }
    },
    "node_modules/@nodelib/fs.walk": {
      "version": "1.2.8",
      "resolved": "https://registry.npmjs.org/@nodelib/fs.walk/-/fs.walk-1.2.8.tgz",
      "integrity": "sha512-oGB+UxlgWcgQkgwo8GcEGwemoTFt3FIO9ababBmaGwXIoBKZ+GTy0pP185beGg7Llih/NSHSV2XAs1lnznocSg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@nodelib/fs.scandir": "2.1.5",
        "fastq": "^1.6.0"
      },
      "engines": {
        "node": ">= 8"
      }
    },
    "node_modules/@nolyfill/is-core-module": {
      "version": "1.0.39",
      "resolved": "https://registry.npmjs.org/@nolyfill/is-core-module/-/is-core-module-1.0.39.tgz",
      "integrity": "sha512-nn5ozdjYQpUCZlWGuxcJY/KpxkWQs4DcbMCmKojjyrYDEAGy4Ce19NN4v5MduafTwJlbKc99UA8YhSVqq9yPZA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=12.4.0"
      }
    },
    "node_modules/@oxc-project/types": {
      "version": "0.164.0",
      "resolved": "https://registry.npmjs.org/@oxc-project/types/-/types-0.164.0.tgz",
      "integrity": "sha512-1JjEcP70HexWwqyVcprAljkmeuPuX455ayiUrqnbXEt3NeN/N0+qxCkln3Gywccyd625TfmrqY3nwoLyKO6r6g==",
      "dev": true,
      "license": "MIT",
      "funding": {
        "url": "https://github.com/sponsors/oxc-project"
      }
    },
    "node_modules/@playwright/test": {
      "version": "1.66.1",
      "resolved": "https://registry.npmjs.org/@playwright/test/-/test-1.66.1.tgz",
      "integrity": "sha512-JDVkFvGJAOGyod8pCw6ts/Xz/IWaL0zo9VFLMRwZhrHocq2jEohmLJo1urZBTISHj2OGodaJX9y+O5Jpi85TgA==",
      "devOptional": true,
      "license": "Apache-2.0",
      "dependencies": {
        "playwright": "1.66.1"
      },
      "bin": {
        "playwright": "cli.js"
      },
      "engines": {
        "node": ">=20"
      }
    },
    "node_modules/@rolldown/binding-android-arm-eabi": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/@rolldown/binding-android-arm-eabi/-/binding-android-arm-eabi-1.6.0.tgz",
      "integrity": "sha512-YMjMgmqf/nk+tzo2uKPmggduG4Ep9PU55Q9neFpo1b22ptLEl0+Ojww4pPh9uFaI7En7ylfX/RUh9WU6RBGq6w==",
      "cpu": [
        "arm"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "android"
      ],
      "engines": {
        "node": "^20.19.0 || >=22.12.0"
      }
    },
    "node_modules/@rolldown/binding-android-arm64": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/@rolldown/binding-android-arm64/-/binding-android-arm64-1.6.0.tgz",
      "integrity": "sha512-Arp/Q73KCgnKzor/mYxJe7+Ev3d6aO+hdkK18DdILNRANJ+13MuE5GW6b1msPa56Glselr+WIIMIgvWswbGuMg==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "android"
      ],
      "engines": {
        "node": "^20.19.0 || >=22.12.0"
      }
    },
    "node_modules/@rolldown/binding-darwin-arm64": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/@rolldown/binding-darwin-arm64/-/binding-darwin-arm64-1.6.0.tgz",
      "integrity": "sha512-kUcrlr6013TFzjkM4tcZfPFRERTn2RsGgrOjdxCCPrp1Qnx1DXN3fwAQDAtfO7i2KzpzcnVc90YSeI3/8KHGhQ==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "darwin"
      ],
      "engines": {
        "node": "^20.19.0 || >=22.12.0"
      }
    },
    "node_modules/@rolldown/binding-darwin-x64": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/@rolldown/binding-darwin-x64/-/binding-darwin-x64-1.6.0.tgz",
      "integrity": "sha512-3yNPT2FTwiEBdkevHdXKtP8a0Q6voIUrSQFPEoljKSPJYEUZybGKkWM1sOxbkpC7MxGKEfx7QjIZN0Fjd1KQWA==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "darwin"
      ],
      "engines": {
        "node": "^20.19.0 || >=22.12.0"
      }
    },
    "node_modules/@rolldown/binding-freebsd-x64": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/@rolldown/binding-freebsd-x64/-/binding-freebsd-x64-1.6.0.tgz",
      "integrity": "sha512-76kz89+iJAc5BsCB9/l1+uD0/OcTAEs2sfYD5chqZzYI8Ndpt8omRYrh5PkXfx7ZGtdLj/0QAPOSvMEKiTnVYA==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "freebsd"
      ],
      "engines": {
        "node": "^20.19.0 || >=22.12.0"
      }
    },
    "node_modules/@rolldown/binding-linux-arm-gnueabihf": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/@rolldown/binding-linux-arm-gnueabihf/-/binding-linux-arm-gnueabihf-1.6.0.tgz",
      "integrity": "sha512-8cKhSRoBx+lZlsSC2wLmxFYRZTdhFL9i2nbmX7X87yV3q0684LJuV/BGLXfegeLq5UDY4I4aaEiMkx3hRaZhlw==",
      "cpu": [
        "arm"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": "^20.19.0 || >=22.12.0"
      }
    },
    "node_modules/@rolldown/binding-linux-arm64-gnu": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/@rolldown/binding-linux-arm64-gnu/-/binding-linux-arm64-gnu-1.6.0.tgz",
      "integrity": "sha512-UqQU5+Sb1Pz69Owl0aOWPFy0d1n3HAKM5aVATw2nH3IpoZkfMi96p5vJRtjJxEPfPRaA3v5Kdku1ExbeM7lG0A==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "libc": [
        "glibc"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": "^20.19.0 || >=22.12.0"
      }
    },
    "node_modules/@rolldown/binding-linux-arm64-musl": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/@rolldown/binding-linux-arm64-musl/-/binding-linux-arm64-musl-1.6.0.tgz",
      "integrity": "sha512-i1FzHA/zY03Ri01exOVOjfDEGn2agbJFWcVjUdr13dGHfoLk6L4O/sN/3eyBBhtFJkPamKYols5Z2fIFk7GonA==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "libc": [
        "musl"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": "^20.19.0 || >=22.12.0"
      }
    },
    "node_modules/@rolldown/binding-linux-ppc64-gnu": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/@rolldown/binding-linux-ppc64-gnu/-/binding-linux-ppc64-gnu-1.6.0.tgz",
      "integrity": "sha512-2Yj9aJhXZUXjg832eLgdqx1MFqsLWLC0285bJOPDk8xywNaDMqUo+hDhglwDA0/sj25U0RzB7wGZBxbHGWKxug==",
      "cpu": [
        "ppc64"
      ],
      "dev": true,
      "libc": [
        "glibc"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": "^20.19.0 || >=22.12.0"
      }
    },
    "node_modules/@rolldown/binding-linux-s390x-gnu": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/@rolldown/binding-linux-s390x-gnu/-/binding-linux-s390x-gnu-1.6.0.tgz",
      "integrity": "sha512-t3ULUwmiMOnCY/g7FlqGJMbjiNZ0L0JcwD9LKQfo+UOVgC2EYStbptS7E0CkyquNAv1RuVISfLgjkLyNo9KIlw==",
      "cpu": [
        "s390x"
      ],
      "dev": true,
      "libc": [
        "glibc"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": "^20.19.0 || >=22.12.0"
      }
    },
    "node_modules/@rolldown/binding-linux-x64-gnu": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/@rolldown/binding-linux-x64-gnu/-/binding-linux-x64-gnu-1.6.0.tgz",
      "integrity": "sha512-Y9Re7e4aVfA/lfgVMbbMb9+D2d4kZzqnIz1EpfM38anIuz2fE1TkJt+143oXY7qvOk+lyVBxljBXWaWRdUZlCg==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "libc": [
        "glibc"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": "^20.19.0 || >=22.12.0"
      }
    },
    "node_modules/@rolldown/binding-linux-x64-musl": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/@rolldown/binding-linux-x64-musl/-/binding-linux-x64-musl-1.6.0.tgz",
      "integrity": "sha512-OxehJv+vK1JmD950aDJ60SdunzRWgXs3CEu0L7TSObEN9KLfK6ivszN2t7U+Yyd5oFK7ltkkfd3IAdio5triJw==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "libc": [
        "musl"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": "^20.19.0 || >=22.12.0"
      }
    },
    "node_modules/@rolldown/binding-openharmony-arm64": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/@rolldown/binding-openharmony-arm64/-/binding-openharmony-arm64-1.6.0.tgz",
      "integrity": "sha512-RaxEZO6i52uiwpySyPtHtt+5piyxCGuK+3wKiR79rYpEa8S0/4ckQ4589m8yhRZuRWuZo8JsmfhT/LDF8GbLCA==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "openharmony"
      ],
      "engines": {
        "node": "^20.19.0 || >=22.12.0"
      }
    },
    "node_modules/@rolldown/binding-wasm32-wasi": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/@rolldown/binding-wasm32-wasi/-/binding-wasm32-wasi-1.6.0.tgz",
      "integrity": "sha512-YNbCfRtylAMEQkflmrQoUXmkmJ1lURu/Fm7SWHw3Pb3ZRhnFiOc4Ma+57/qHGF2tiQfOW/3J7gUk6xHpzw1Maw==",
      "cpu": [
        "wasm32"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "dependencies": {
        "@oxc-project/types": "0.164.0"
      },
      "engines": {
        "node": "^20.19.0 || ^22.13.0 || >=23.5.0"
      }
    },
    "node_modules/@rolldown/binding-win32-arm64-msvc": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/@rolldown/binding-win32-arm64-msvc/-/binding-win32-arm64-msvc-1.6.0.tgz",
      "integrity": "sha512-8sFFBSzh/1HOH31mK2lvjVKsWB/nWS8SpxV/WmaJEsvhr2xQ4umPknatY2vDVPlq/L8om65dGZyRDlnz5gwD1Q==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "win32"
      ],
      "engines": {
        "node": "^20.19.0 || >=22.12.0"
      }
    },
    "node_modules/@rolldown/binding-win32-x64-msvc": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/@rolldown/binding-win32-x64-msvc/-/binding-win32-x64-msvc-1.6.0.tgz",
      "integrity": "sha512-LQWydeQypYkdXkFeOVqhzvqajAsiVGaUdwOSa4lojwYv17SNCpelIPhLeTiZt3suqe8SEk1toilbAw77g3pRAw==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "win32"
      ],
      "engines": {
        "node": "^20.19.0 || >=22.12.0"
      }
    },
    "node_modules/@rolldown/pluginutils": {
      "version": "1.1.2",
      "resolved": "https://registry.npmjs.org/@rolldown/pluginutils/-/pluginutils-1.1.2.tgz",
      "integrity": "sha512-9r1cDtD0TxNBF9lVoW3Xj29xy+K+6581w4SN++wpqCDp+PG7i6hL1iU6H3pxy0ULkApALahn4s8uvN/AsKAIWA==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/@rtsao/scc": {
      "version": "1.1.0",
      "resolved": "https://registry.npmjs.org/@rtsao/scc/-/scc-1.1.0.tgz",
      "integrity": "sha512-zt6OdqaDoOnJ1ZYsCYGt9YmWzDXl4vQdKTyJev62gFhRGKdx7mcT54V9KIjg+d2wi9EXsPvAPKe7i7WjfVWB8g==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/@standard-schema/spec": {
      "version": "1.1.0",
      "resolved": "https://registry.npmjs.org/@standard-schema/spec/-/spec-1.1.0.tgz",
      "integrity": "sha512-l2aFy5jALhniG5HgqrD6jXLi/rUWrKvqN/qJx6yoJsgKhblVd+iqqU4RCXavm/jPityDo5TCvKMnpjKnOriy0w==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/@swc/helpers": {
      "version": "0.5.24",
      "resolved": "https://registry.npmjs.org/@swc/helpers/-/helpers-0.5.24.tgz",
      "integrity": "sha512-6tcXo4kA8HgGO7AVmawB57RYi/piBPYVHVcO6dXjX+SZw8GoHmi262sp4v2Ha2kNP9Cx84qei27yT+fjS1lxgg==",
      "license": "Apache-2.0"
    },
    "node_modules/@tailwindcss/node": {
      "version": "4.3.5",
      "resolved": "https://registry.npmjs.org/@tailwindcss/node/-/node-4.3.5.tgz",
      "integrity": "sha512-yT53FzV4ke0cr/BguDxhWMpm5MJu1O2muzk+tKw6lKHjODAsYArBbWwFbJiaksfzFv1tpkO9QHGzmfs1hJT66g==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@jridgewell/remapping": "^2.3.5",
        "enhanced-resolve": "^5.24.5",
        "jiti": "^2.7.0",
        "lightningcss": "1.33.0",
        "magic-string": "^1.1.0",
        "source-map-js": "^1.2.1",
        "tailwindcss": "4.3.5"
      }
    },
    "node_modules/@tailwindcss/oxide": {
      "version": "4.3.5",
      "resolved": "https://registry.npmjs.org/@tailwindcss/oxide/-/oxide-4.3.5.tgz",
      "integrity": "sha512-PynqGLZsZvwM9tqD/CUxkOIfyd6K5elZ2MooauzJryP/UqXYgi3yYbtt3N0Xe+MHV/eFKPFQCEfIKAqlAS1CBg==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 20"
      },
      "optionalDependencies": {
        "@tailwindcss/oxide-android-arm64": "4.3.5",
        "@tailwindcss/oxide-darwin-arm64": "4.3.5",
        "@tailwindcss/oxide-darwin-x64": "4.3.5",
        "@tailwindcss/oxide-freebsd-x64": "4.3.5",
        "@tailwindcss/oxide-linux-arm-gnueabihf": "4.3.5",
        "@tailwindcss/oxide-linux-arm64-gnu": "4.3.5",
        "@tailwindcss/oxide-linux-arm64-musl": "4.3.5",
        "@tailwindcss/oxide-linux-x64-gnu": "4.3.5",
        "@tailwindcss/oxide-linux-x64-musl": "4.3.5",
        "@tailwindcss/oxide-wasm32-wasi": "4.3.5",
        "@tailwindcss/oxide-win32-arm64-msvc": "4.3.5",
        "@tailwindcss/oxide-win32-x64-msvc": "4.3.5"
      }
    },
    "node_modules/@tailwindcss/oxide-android-arm64": {
      "version": "4.3.5",
      "resolved": "https://registry.npmjs.org/@tailwindcss/oxide-android-arm64/-/oxide-android-arm64-4.3.5.tgz",
      "integrity": "sha512-Se0z5xMqcSQanJD1IYmO0cGpK3iv0fp3ZsIT7xRJZ1Da5PghvNoc46zz4jIQn+aan3dV9T8AermFNN9QPmsh0Q==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "android"
      ],
      "engines": {
        "node": ">= 20"
      }
    },
    "node_modules/@tailwindcss/oxide-darwin-arm64": {
      "version": "4.3.5",
      "resolved": "https://registry.npmjs.org/@tailwindcss/oxide-darwin-arm64/-/oxide-darwin-arm64-4.3.5.tgz",
      "integrity": "sha512-UPrgTDuUbvmqGMZuCnmI3FKee/tYKzKdp00/kuB4oSGB213VYg8QTdF7lVhnPoBXq/mIfJ+ILoBFqNOboWcMwQ==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "darwin"
      ],
      "engines": {
        "node": ">= 20"
      }
    },
    "node_modules/@tailwindcss/oxide-darwin-x64": {
      "version": "4.3.5",
      "resolved": "https://registry.npmjs.org/@tailwindcss/oxide-darwin-x64/-/oxide-darwin-x64-4.3.5.tgz",
      "integrity": "sha512-E+p7HEtjI0b8D7kbbWxH067cGui6d4c79COGko9fAPVE3rwc1E7ld2HFCbaG86AOGWS5VKQYqZOaf38ya4uxTQ==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "darwin"
      ],
      "engines": {
        "node": ">= 20"
      }
    },
    "node_modules/@tailwindcss/oxide-freebsd-x64": {
      "version": "4.3.5",
      "resolved": "https://registry.npmjs.org/@tailwindcss/oxide-freebsd-x64/-/oxide-freebsd-x64-4.3.5.tgz",
      "integrity": "sha512-yWEWcWyAG7rWOcTpJTjdhQ3pcaFY2h+0bqTRfgU3G2fz87ZU3AKdvdZKhslD+kyHnjBUWKvNdRYwIYC5dI1tIg==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "freebsd"
      ],
      "engines": {
        "node": ">= 20"
      }
    },
    "node_modules/@tailwindcss/oxide-linux-arm-gnueabihf": {
      "version": "4.3.5",
      "resolved": "https://registry.npmjs.org/@tailwindcss/oxide-linux-arm-gnueabihf/-/oxide-linux-arm-gnueabihf-4.3.5.tgz",
      "integrity": "sha512-WmeVjtJhZlr+smpqcdR2kQkkn6arHIJnUIBxTO2EJcTLGY1ecVXNo2hbSn8xc0IH2aEtys936iMWKGyj0GaKnA==",
      "cpu": [
        "arm"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">= 20"
      }
    },
    "node_modules/@tailwindcss/oxide-linux-arm64-gnu": {
      "version": "4.3.5",
      "resolved": "https://registry.npmjs.org/@tailwindcss/oxide-linux-arm64-gnu/-/oxide-linux-arm64-gnu-4.3.5.tgz",
      "integrity": "sha512-DTCSyucc6ShMp1QMqV5R94Z7xlgNgUzkGmFF1rL5HH2Qjy4eSmEqy+YLGkqqYvWa4sILtgrBt1JjRKbneQtiFQ==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "libc": [
        "glibc"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">= 20"
      }
    },
    "node_modules/@tailwindcss/oxide-linux-arm64-musl": {
      "version": "4.3.5",
      "resolved": "https://registry.npmjs.org/@tailwindcss/oxide-linux-arm64-musl/-/oxide-linux-arm64-musl-4.3.5.tgz",
      "integrity": "sha512-H9lsvO4x9E4nE4Hi8h7NHHw0O/kcVSu+iOyFHNGdYzazGgDjFHZbE6S3hQ8kMcbNXSBlMdNi67LV5EVqtpaJtw==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "libc": [
        "musl"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">= 20"
      }
    },
    "node_modules/@tailwindcss/oxide-linux-x64-gnu": {
      "version": "4.3.5",
      "resolved": "https://registry.npmjs.org/@tailwindcss/oxide-linux-x64-gnu/-/oxide-linux-x64-gnu-4.3.5.tgz",
      "integrity": "sha512-4uxQvtBvPuIdl13WfUBj9xMZHH14PtHZ8OZdtLmdyDtG66sCa1t599NZT+jagkUzRtWhuul1qRZQ1nAJscXN5g==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "libc": [
        "glibc"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">= 20"
      }
    },
    "node_modules/@tailwindcss/oxide-linux-x64-musl": {
      "version": "4.3.5",
      "resolved": "https://registry.npmjs.org/@tailwindcss/oxide-linux-x64-musl/-/oxide-linux-x64-musl-4.3.5.tgz",
      "integrity": "sha512-0JQAzs7jwbA7O6+z/adU+Jk3AXwsu3npAhtr5escXS7TqEqWcaDV7qHuI+0Vy/KQRuVGnLQREcSJWYauyV3oqg==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "libc": [
        "musl"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">= 20"
      }
    },
    "node_modules/@tailwindcss/oxide-wasm32-wasi": {
      "version": "4.3.5",
      "resolved": "https://registry.npmjs.org/@tailwindcss/oxide-wasm32-wasi/-/oxide-wasm32-wasi-4.3.5.tgz",
      "integrity": "sha512-OJhFmlEfdzMr+avACdi40RPtnkW0B6hXyxL/8r+tnEHBWZji36CYRjEXrrvgBmaYsD3oEOBqwYFRKsYvzFe7Bw==",
      "bundleDependencies": [
        "@napi-rs/wasm-runtime",
        "@emnapi/core",
        "@emnapi/runtime",
        "@tybys/wasm-util",
        "@emnapi/wasi-threads",
        "tslib"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "dependencies": {
        "@emnapi/core": "^1.11.3",
        "@emnapi/runtime": "^1.11.3",
        "@emnapi/wasi-threads": "^1.2.3",
        "@napi-rs/wasm-runtime": "^1.2.2",
        "@tybys/wasm-util": "^0.10.3",
        "tslib": "^2.8.1"
      },
      "engines": {
        "node": "^20.19.0 || ^22.13.0 || >=23.5.0"
      }
    },
    "node_modules/@tailwindcss/oxide-wasm32-wasi/node_modules/@emnapi/core": {
      "version": "1.11.3",
      "dev": true,
      "inBundle": true,
      "license": "MIT",
      "optional": true,
      "dependencies": {
        "@emnapi/wasi-threads": "1.2.3",
        "tslib": "^2.4.0"
      }
    },
    "node_modules/@tailwindcss/oxide-wasm32-wasi/node_modules/@emnapi/runtime": {
      "version": "1.11.3",
      "dev": true,
      "inBundle": true,
      "license": "MIT",
      "optional": true,
      "dependencies": {
        "tslib": "^2.4.0"
      }
    },
    "node_modules/@tailwindcss/oxide-wasm32-wasi/node_modules/@emnapi/wasi-threads": {
      "version": "1.2.3",
      "dev": true,
      "inBundle": true,
      "license": "MIT",
      "optional": true,
      "dependencies": {
        "tslib": "^2.4.0"
      }
    },
    "node_modules/@tailwindcss/oxide-wasm32-wasi/node_modules/@napi-rs/wasm-runtime": {
      "version": "1.2.2",
      "dev": true,
      "inBundle": true,
      "license": "MIT",
      "optional": true,
      "dependencies": {
        "@tybys/wasm-util": "^0.10.3"
      },
      "engines": {
        "node": "^20.19.0 || ^22.13.0 || >=23.5.0"
      },
      "funding": {
        "type": "github",
        "url": "https://github.com/sponsors/Brooooooklyn"
      },
      "peerDependencies": {
        "@emnapi/core": "^1.7.1 || ^2.0.0-alpha.3",
        "@emnapi/runtime": "^1.7.1 || ^2.0.0-alpha.3"
      }
    },
    "node_modules/@tailwindcss/oxide-wasm32-wasi/node_modules/@tybys/wasm-util": {
      "version": "0.10.3",
      "dev": true,
      "inBundle": true,
      "license": "MIT",
      "optional": true,
      "dependencies": {
        "tslib": "^2.4.0"
      }
    },
    "node_modules/@tailwindcss/oxide-wasm32-wasi/node_modules/tslib": {
      "version": "2.8.1",
      "dev": true,
      "inBundle": true,
      "license": "0BSD",
      "optional": true
    },
    "node_modules/@tailwindcss/oxide-win32-arm64-msvc": {
      "version": "4.3.5",
      "resolved": "https://registry.npmjs.org/@tailwindcss/oxide-win32-arm64-msvc/-/oxide-win32-arm64-msvc-4.3.5.tgz",
      "integrity": "sha512-9o8jgthi+QE5eandnboiJT64VQfnIArfZzSTdgbhEK5aafdiu2jTW9Honi/mwYHxBZuH1vAC57IFyrh+0iK5Gg==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "win32"
      ],
      "engines": {
        "node": ">= 20"
      }
    },
    "node_modules/@tailwindcss/oxide-win32-x64-msvc": {
      "version": "4.3.5",
      "resolved": "https://registry.npmjs.org/@tailwindcss/oxide-win32-x64-msvc/-/oxide-win32-x64-msvc-4.3.5.tgz",
      "integrity": "sha512-XiKFfIy1RWe7qK4WqByxNW7Oz1/nkOy8o/BWhHminyV1PmpUd8Eedj5v2A8h2kpqeVlz6xRnwk9Fr/ZXNLcZfg==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "win32"
      ],
      "engines": {
        "node": ">= 20"
      }
    },
    "node_modules/@tailwindcss/postcss": {
      "version": "4.3.5",
      "resolved": "https://registry.npmjs.org/@tailwindcss/postcss/-/postcss-4.3.5.tgz",
      "integrity": "sha512-FAV37Tlx9wBiT/hkfgVD0Q6CWsP2oUX3lf28nrfjW8+ksILjnpuFulUqWDfNR4/ZiEHHDRBX8DUTzD1Rys687A==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@alloc/quick-lru": "^5.2.0",
        "@tailwindcss/node": "4.3.5",
        "@tailwindcss/oxide": "4.3.5",
        "postcss": "^8.5.25",
        "tailwindcss": "4.3.5"
      }
    },
    "node_modules/@testing-library/dom": {
      "version": "10.4.2",
      "resolved": "https://registry.npmjs.org/@testing-library/dom/-/dom-10.4.2.tgz",
      "integrity": "sha512-yzr2S9HyAIdhz2/6qHgbs665Q7PKVcDF05vsOlHPxG1mo36gKVesdYVeDLnXgfjJ03CrKRk08knc6+E/9m8v2Q==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@babel/code-frame": "^7.10.4",
        "@babel/runtime": "^7.12.5",
        "@types/aria-query": "^5.0.1",
        "aria-query": "5.3.0",
        "dom-accessibility-api": "^0.5.9",
        "lz-string": "^1.5.0",
        "picocolors": "1.1.1",
        "pretty-format": "^27.0.2"
      },
      "engines": {
        "node": ">=18"
      }
    },
    "node_modules/@testing-library/react": {
      "version": "16.3.3",
      "resolved": "https://registry.npmjs.org/@testing-library/react/-/react-16.3.3.tgz",
      "integrity": "sha512-Uo193NgQbPMz6lrrhtRQQFcMC6Re/ELLFbbuVL30WDlZxlpZf9/lMHTAVxPRLw1q1iu9OJmR1c2BLiENRstdBg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@babel/runtime": "^7.12.5"
      },
      "engines": {
        "node": ">=18"
      },
      "peerDependencies": {
        "@testing-library/dom": "^10.0.0",
        "@types/react": "^18.0.0 || ^19.0.0",
        "@types/react-dom": "^18.0.0 || ^19.0.0",
        "react": "^18.0.0 || ^19.0.0",
        "react-dom": "^18.0.0 || ^19.0.0"
      },
      "peerDependenciesMeta": {
        "@types/react": {
          "optional": true
        },
        "@types/react-dom": {
          "optional": true
        }
      }
    },
    "node_modules/@testing-library/user-event": {
      "version": "14.6.15",
      "resolved": "https://registry.npmjs.org/@testing-library/user-event/-/user-event-14.6.15.tgz",
      "integrity": "sha512-f4UV7aw+F+5JjUPQ+sGeNmh6DH5N0Op2RpGkNfkJszC/sWLOIwCNaicdzR0xz5cb1GXbQwz/cWPm8XBmALkcHQ==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=12",
        "npm": ">=6"
      },
      "peerDependencies": {
        "@testing-library/dom": ">=7.21.4"
      }
    },
    "node_modules/@types/aria-query": {
      "version": "5.0.4",
      "resolved": "https://registry.npmjs.org/@types/aria-query/-/aria-query-5.0.4.tgz",
      "integrity": "sha512-rfT93uj5s0PRL7EzccGMs3brplhcrghnDoV26NqKhCAS1hVo+WdNsPvE/yb6ilfr5hi2MEk6d5EWJTKdxg8jVw==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/@types/chai": {
      "version": "5.2.3",
      "resolved": "https://registry.npmjs.org/@types/chai/-/chai-5.2.3.tgz",
      "integrity": "sha512-Mw558oeA9fFbv65/y4mHtXDs9bPnFMZAL/jxdPFUpOHHIXX91mcgEHbS5Lahr+pwZFR8A7GQleRWeI6cGFC2UA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@types/deep-eql": "*",
        "assertion-error": "^2.0.1"
      }
    },
    "node_modules/@types/deep-eql": {
      "version": "4.0.2",
      "resolved": "https://registry.npmjs.org/@types/deep-eql/-/deep-eql-4.0.2.tgz",
      "integrity": "sha512-c9h9dVVMigMPc4bwTvC5dxqtqJZwQPePsWjPlpSOnojbor6pGqdk541lfA7AqFQr5pB1BRdq0juY9db81BwyFw==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/@types/estree": {
      "version": "1.0.11",
      "resolved": "https://registry.npmjs.org/@types/estree/-/estree-1.0.11.tgz",
      "integrity": "sha512-YBdNe5JcjYR0sPhJW1QIeRCmI11YhYvaRuGCs9+WCeTTb+Yhb2BE2XMe5/wAqF10FK5g3+q1PDhQABfT7aX0gg==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/@types/json-schema": {
      "version": "7.0.15",
      "resolved": "https://registry.npmjs.org/@types/json-schema/-/json-schema-7.0.15.tgz",
      "integrity": "sha512-5+fP8P8MFNC+AyZCDxrB2pkZFPGzqQWUzpSeuuVLvm8VMcorNYavBqoFcxK8bQz4Qsbn4oUEEem4wDLfcysGHA==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/@types/json5": {
      "version": "0.0.29",
      "resolved": "https://registry.npmjs.org/@types/json5/-/json5-0.0.29.tgz",
      "integrity": "sha512-dRLjCWHYg4oaA77cxO64oO+7JwCwnIzkZPdrrC71jQmQtlhM556pwKo5bUzqvZndkVbeFLIIi+9TC40JNF5hNQ==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/@types/node": {
      "version": "22.20.8",
      "resolved": "https://registry.npmjs.org/@types/node/-/node-22.20.8.tgz",
      "integrity": "sha512-HIbu2jGjtyPQptTmB/D/rtGXwdz5ZRxQ9AkMJCT/t7jNNg/+91X+pOBGV9/PC1Qt78QXrnptUfkssoDQyWgsAA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "undici-types": "~6.21.0"
      }
    },
    "node_modules/@types/react": {
      "version": "19.3.4",
      "resolved": "https://registry.npmjs.org/@types/react/-/react-19.3.4.tgz",
      "integrity": "sha512-T+yZThgNTZ3fbdj82vUZZMO8JtHd6YiHXHhd65LkIyi8wrWmc3rMXgQsFM0M7AqNqkr+A0Yvvg9+Do6MlK5GbA==",
      "devOptional": true,
      "license": "MIT",
      "dependencies": {
        "csstype": "^3.2.2"
      }
    },
    "node_modules/@types/react-dom": {
      "version": "19.3.0",
      "resolved": "https://registry.npmjs.org/@types/react-dom/-/react-dom-19.3.0.tgz",
      "integrity": "sha512-ZI7bU42mZXXKHn/qNLEw2IrbiINU7X5+vfgdixBHkCNpYWXjKgfQ/P+uyGb5CjOLB9UcnTeg3rylQtV2hym44Q==",
      "dev": true,
      "license": "MIT",
      "peerDependencies": {
        "@types/react": "^19.3.0"
      }
    },
    "node_modules/@typescript-eslint/eslint-plugin": {
      "version": "8.77.0",
      "resolved": "https://registry.npmjs.org/@typescript-eslint/eslint-plugin/-/eslint-plugin-8.77.0.tgz",
      "integrity": "sha512-qmuBlHsAtV301V38eoukXa5A61kTrAk3RCl0CDdoHryCo3z0Sq0+o8KqtYoLFSX5BtSYprI8BabtDa9CYXjyLA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@eslint-community/regexpp": "^4.12.2",
        "@typescript-eslint/scope-manager": "8.77.0",
        "@typescript-eslint/type-utils": "8.77.0",
        "@typescript-eslint/utils": "8.77.0",
        "@typescript-eslint/visitor-keys": "8.77.0",
        "ignore": "^7.0.5",
        "natural-compare": "^1.4.0",
        "ts-api-utils": "^2.5.0"
      },
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/typescript-eslint"
      },
      "peerDependencies": {
        "@typescript-eslint/parser": "^8.77.0",
        "eslint": "^8.57.0 || ^9.0.0 || ^10.0.0",
        "typescript": ">=4.8.4 <6.1.0"
      }
    },
    "node_modules/@typescript-eslint/eslint-plugin/node_modules/ignore": {
      "version": "7.0.18",
      "resolved": "https://registry.npmjs.org/ignore/-/ignore-7.0.18.tgz",
      "integrity": "sha512-bI/oTzsM5+A0ZoAToYlhqkGAsbmxf8P2umUxhZXW12h2OzBYmy5BqRITFzd7FIzbS7fK15X4t6JmyzXgzdel+g==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 4"
      }
    },
    "node_modules/@typescript-eslint/parser": {
      "version": "8.77.0",
      "resolved": "https://registry.npmjs.org/@typescript-eslint/parser/-/parser-8.77.0.tgz",
      "integrity": "sha512-9M/kEOFLgqgTYZTymcJHmv/lt7+sF5dcvgr31AJkuM3aEPVpEzm7QFa+FnzbdhEAk6ZFWbMCClMwWKVUKTuKjQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@typescript-eslint/scope-manager": "8.77.0",
        "@typescript-eslint/types": "8.77.0",
        "@typescript-eslint/typescript-estree": "8.77.0",
        "@typescript-eslint/visitor-keys": "8.77.0",
        "debug": "^4.4.3"
      },
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/typescript-eslint"
      },
      "peerDependencies": {
        "eslint": "^8.57.0 || ^9.0.0 || ^10.0.0",
        "typescript": ">=4.8.4 <6.1.0"
      }
    },
    "node_modules/@typescript-eslint/project-service": {
      "version": "8.77.0",
      "resolved": "https://registry.npmjs.org/@typescript-eslint/project-service/-/project-service-8.77.0.tgz",
      "integrity": "sha512-l12aAWXIt75NneURk/9B/QhN95eV+5Vq8uRxFIAZeaJwMZEDyMrdZCWb5ahXLigU5h4LBX6r9F2mcee45rXKnQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@typescript-eslint/tsconfig-utils": "^8.77.0",
        "@typescript-eslint/types": "^8.77.0",
        "debug": "^4.4.3"
      },
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/typescript-eslint"
      },
      "peerDependencies": {
        "typescript": ">=4.8.4 <6.1.0"
      }
    },
    "node_modules/@typescript-eslint/scope-manager": {
      "version": "8.77.0",
      "resolved": "https://registry.npmjs.org/@typescript-eslint/scope-manager/-/scope-manager-8.77.0.tgz",
      "integrity": "sha512-XwAZH/uDu+mmfxj+8RQQPVJhAKi+sXVMB2Q2GmfhlpdBgi1EgyZikbT2UpqhUBsWryOxY36euvrTygKb/hiPpg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@typescript-eslint/types": "8.77.0",
        "@typescript-eslint/visitor-keys": "8.77.0"
      },
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/typescript-eslint"
      }
    },
    "node_modules/@typescript-eslint/tsconfig-utils": {
      "version": "8.77.0",
      "resolved": "https://registry.npmjs.org/@typescript-eslint/tsconfig-utils/-/tsconfig-utils-8.77.0.tgz",
      "integrity": "sha512-0L+RQvK6DSK4OMfYilcVVbUEbNQfbNv5CNYROO/iTOZ3P2+KFP+D7aPQQIwhUovrNFQGxp4i7ZAEk7A5mmtONg==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/typescript-eslint"
      },
      "peerDependencies": {
        "typescript": ">=4.8.4 <6.1.0"
      }
    },
    "node_modules/@typescript-eslint/type-utils": {
      "version": "8.77.0",
      "resolved": "https://registry.npmjs.org/@typescript-eslint/type-utils/-/type-utils-8.77.0.tgz",
      "integrity": "sha512-tV7kDChuxjWu9DNege/2NLrr4KJyM3jm96QeOz+HVCnTxelpEDyGVezvUNMkfMM57Q6rHEIa07JxImQb2b6WNA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@typescript-eslint/types": "8.77.0",
        "@typescript-eslint/typescript-estree": "8.77.0",
        "@typescript-eslint/utils": "8.77.0",
        "debug": "^4.4.3",
        "ts-api-utils": "^2.5.0"
      },
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/typescript-eslint"
      },
      "peerDependencies": {
        "eslint": "^8.57.0 || ^9.0.0 || ^10.0.0",
        "typescript": ">=4.8.4 <6.1.0"
      }
    },
    "node_modules/@typescript-eslint/types": {
      "version": "8.77.0",
      "resolved": "https://registry.npmjs.org/@typescript-eslint/types/-/types-8.77.0.tgz",
      "integrity": "sha512-NHEz9nEsuZ/r0TdZsix3DesI3E6RYtkg/AjvomHxMQxh0/UCmLf9Ie2SJ08gxosqbygj/GHlMl//cnaIjxb8aA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/typescript-eslint"
      }
    },
    "node_modules/@typescript-eslint/typescript-estree": {
      "version": "8.77.0",
      "resolved": "https://registry.npmjs.org/@typescript-eslint/typescript-estree/-/typescript-estree-8.77.0.tgz",
      "integrity": "sha512-vzGgZBLFLQjFSP57Zb+HD1KG+xvS6XnJWJDl7EwYFuD2onhBNOLg5cXGls/MJUedEIy/+iO8OhCijFzA1TDSFw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@typescript-eslint/project-service": "8.77.0",
        "@typescript-eslint/tsconfig-utils": "8.77.0",
        "@typescript-eslint/types": "8.77.0",
        "@typescript-eslint/visitor-keys": "8.77.0",
        "debug": "^4.4.3",
        "minimatch": "^11.0.1",
        "semver": "^7.7.3",
        "tinyglobby": "^0.2.15",
        "ts-api-utils": "^2.5.0"
      },
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/typescript-eslint"
      },
      "peerDependencies": {
        "@typescript/native": "npm:typescript@>=7.1.0-dev.20261009.1 || >=7.1.0-beta <7.1.0-dev",
        "tsrs": ">=7.1.0-beta.tsrs2",
        "typescript": ">=4.8.4 <6.1.0"
      },
      "peerDependenciesMeta": {
        "@typescript/native": {
          "optional": true
        },
        "tsrs": {
          "optional": true
        }
      }
    },
    "node_modules/@typescript-eslint/typescript-estree/node_modules/balanced-match": {
      "version": "4.0.4",
      "resolved": "https://registry.npmjs.org/balanced-match/-/balanced-match-4.0.4.tgz",
      "integrity": "sha512-BLrgEcRTwX2o6gGxGOCNyMvGSp35YofuYzw9h1IMTRmKqttAZZVU67bdb9Pr2vUHA8+j3i2tJfjO6C6+4myGTA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": "18 || 20 || >=22"
      }
    },
    "node_modules/@typescript-eslint/typescript-estree/node_modules/brace-expansion": {
      "version": "5.1.6",
      "resolved": "https://registry.npmjs.org/brace-expansion/-/brace-expansion-5.1.6.tgz",
      "integrity": "sha512-5lEFQ+l0ycwynRkc7f9Cny32Pe2tmBvE2G7qtlXR+bFo270j9N0v5pUDuJQDzbzFPwVjEEijs70FMeAnv4bsSw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "balanced-match": "^4.0.2"
      },
      "engines": {
        "node": "20 || >=22"
      }
    },
    "node_modules/@typescript-eslint/typescript-estree/node_modules/minimatch": {
      "version": "11.0.28",
      "resolved": "https://registry.npmjs.org/minimatch/-/minimatch-11.0.28.tgz",
      "integrity": "sha512-jtXG/cRrI1RoEbBqbbMYLA/+rXk52vFbsbo5wW4+YnBnUwhQHbVT0/mPgdfwTlKq2m2MGRrWKELY/UomAaL0VQ==",
      "dev": true,
      "license": "BlueOak-1.0.0",
      "dependencies": {
        "@isaacs/nonrecursive-glob-match": "^1.1.13",
        "brace-expansion": "^5.1.6"
      },
      "engines": {
        "node": "20 || >=22"
      },
      "funding": {
        "url": "https://github.com/sponsors/isaacs"
      }
    },
    "node_modules/@typescript-eslint/typescript-estree/node_modules/semver": {
      "version": "7.8.6",
      "resolved": "https://registry.npmjs.org/semver/-/semver-7.8.6.tgz",
      "integrity": "sha512-9lpSSU4Mly3mrtruwLs1eLK6+gzbzqeBFwRNjIjE+9LuDpWdYctrQlQ3ej1Ilgi7gknpsTRnPoLP8DpCHqHIJw==",
      "dev": true,
      "license": "ISC",
      "bin": {
        "semver": "bin/semver.js"
      },
      "engines": {
        "node": ">=10"
      }
    },
    "node_modules/@typescript-eslint/utils": {
      "version": "8.77.0",
      "resolved": "https://registry.npmjs.org/@typescript-eslint/utils/-/utils-8.77.0.tgz",
      "integrity": "sha512-KYzsvQe0SpAbLwxQr4QgCNhOl6Vq3HvcqS73GUsZbSWS2Q+XnyQkKB3PffGvMmwZabUfGBp7BVz7xSad077IOA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@eslint-community/eslint-utils": "^4.9.1",
        "@typescript-eslint/scope-manager": "8.77.0",
        "@typescript-eslint/types": "8.77.0",
        "@typescript-eslint/typescript-estree": "8.77.0"
      },
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/typescript-eslint"
      },
      "peerDependencies": {
        "eslint": "^8.57.0 || ^9.0.0 || ^10.0.0",
        "typescript": ">=4.8.4 <6.1.0"
      }
    },
    "node_modules/@typescript-eslint/visitor-keys": {
      "version": "8.77.0",
      "resolved": "https://registry.npmjs.org/@typescript-eslint/visitor-keys/-/visitor-keys-8.77.0.tgz",
      "integrity": "sha512-e9PamQeZQ8a69fJwJ4jX18GIGFUgnax2uKBVWJlXznN7wJI8crevWDo3hKIDE5Yw9MAwlb7ICG/uV3DAq4EfsQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@typescript-eslint/types": "8.77.0",
        "eslint-visitor-keys": "^5.0.0"
      },
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/typescript-eslint"
      }
    },
    "node_modules/@typescript-eslint/visitor-keys/node_modules/eslint-visitor-keys": {
      "version": "5.0.1",
      "resolved": "https://registry.npmjs.org/eslint-visitor-keys/-/eslint-visitor-keys-5.0.1.tgz",
      "integrity": "sha512-tD40eHxA35h0PEIZNeIjkHoDR4YjjJp34biM0mDvplBe//mB+IHCqHDGV7pxF+7MklTvighcCPPZC7ynWyjdTA==",
      "dev": true,
      "license": "Apache-2.0",
      "engines": {
        "node": "^20.19.0 || ^22.13.0 || >=24"
      },
      "funding": {
        "url": "https://opencollective.com/eslint"
      }
    },
    "node_modules/@unrs/resolver-binding-android-arm-eabi": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-android-arm-eabi/-/resolver-binding-android-arm-eabi-1.13.0.tgz",
      "integrity": "sha512-60E5mvmIiW+i1E/HYeSX4iE4A8s9NJSGYPu7UM0DJght1c2tTkWwuyDyAwzsEXhKM/XbbndfnTiXdfrf27d2hw==",
      "cpu": [
        "arm"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "android"
      ]
    },
    "node_modules/@unrs/resolver-binding-android-arm64": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-android-arm64/-/resolver-binding-android-arm64-1.13.0.tgz",
      "integrity": "sha512-qlh/JR3Tuy1cJ7xtf5pR4ykvLiK6os7X7EL2+zXZbrVc/s+yB8DoFdQrCAW9/a2TOxPVbR7QVNpkPWh7UWIsEQ==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "android"
      ]
    },
    "node_modules/@unrs/resolver-binding-darwin-arm64": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-darwin-arm64/-/resolver-binding-darwin-arm64-1.13.0.tgz",
      "integrity": "sha512-yynnnnJXUC99WeD1GfvuXPKsKNfvgzGYC2eRayFnUfsHVROjqrbFOkFQLZiSx1H8+PLy5BzU8vqyPyLqbRfeBQ==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "darwin"
      ]
    },
    "node_modules/@unrs/resolver-binding-darwin-x64": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-darwin-x64/-/resolver-binding-darwin-x64-1.13.0.tgz",
      "integrity": "sha512-t8PXE0Ip9tmGyhRlfVsnEbzGM5iSvJIeNIXciUACjzpg0mmPs13fGv2x7W8sBa0S8zbIiohxKXS9fL/LXW/ERQ==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "darwin"
      ]
    },
    "node_modules/@unrs/resolver-binding-freebsd-x64": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-freebsd-x64/-/resolver-binding-freebsd-x64-1.13.0.tgz",
      "integrity": "sha512-qdtl9GDWDoDx6rhzF4RU5SJutV3lcLOiTiyqD6nBxYfEO6lAgLNukfrA+HJ2u2OiyWvV8JW5iEWD3LoONw7lYA==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "freebsd"
      ]
    },
    "node_modules/@unrs/resolver-binding-linux-arm-gnueabihf": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-linux-arm-gnueabihf/-/resolver-binding-linux-arm-gnueabihf-1.13.0.tgz",
      "integrity": "sha512-VrMUVwdrScTarsh4B6aUhTtziUavSlglo4Hi8XZ6CpAe4+j3nquY+XoP+tYkiSBDsXZ8386ne4pv4YYYBNi02w==",
      "cpu": [
        "arm"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ]
    },
    "node_modules/@unrs/resolver-binding-linux-arm-musleabihf": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-linux-arm-musleabihf/-/resolver-binding-linux-arm-musleabihf-1.13.0.tgz",
      "integrity": "sha512-zSbTVwaxiTC+zYJ9xVNTC6c+BYO/kOV/odcTI3bHuFFXa+XmjLoUkb/8UxsZeU5YF4K000m17wrXoTblNWuzOg==",
      "cpu": [
        "arm"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ]
    },
    "node_modules/@unrs/resolver-binding-linux-arm64-gnu": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-linux-arm64-gnu/-/resolver-binding-linux-arm64-gnu-1.13.0.tgz",
      "integrity": "sha512-Z/Rax87moZHsuvJ8awdfP+zrMlsCt3d7mggUPIiPe32KpeagimyzJWnZSMQoV67an9uVQghyh92Pc0VprITnYA==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "libc": [
        "glibc"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ]
    },
    "node_modules/@unrs/resolver-binding-linux-arm64-musl": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-linux-arm64-musl/-/resolver-binding-linux-arm64-musl-1.13.0.tgz",
      "integrity": "sha512-oUzXz8hNvFLNEAag8lBKJe1euiV2dmGHAR+eQ5fNpsZO0F1K7IMRb4J6pqYsd7uLMRQNPiu5A1WKUJHbFLWbbw==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "libc": [
        "musl"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ]
    },
    "node_modules/@unrs/resolver-binding-linux-loong64-gnu": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-linux-loong64-gnu/-/resolver-binding-linux-loong64-gnu-1.13.0.tgz",
      "integrity": "sha512-BxhGYvZBg0YrvNOeSEGR3eNklwXYy0mUJk7oeGJvZoQMKM68zYvbbf52+fQI3Le4X0fW276FTKIoTwjpMob80A==",
      "cpu": [
        "loong64"
      ],
      "dev": true,
      "libc": [
        "glibc"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ]
    },
    "node_modules/@unrs/resolver-binding-linux-loong64-musl": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-linux-loong64-musl/-/resolver-binding-linux-loong64-musl-1.13.0.tgz",
      "integrity": "sha512-nZcIuup9Ar3gAlqoZfX/KW6x83TMI11tLpCjldZG5M1KeY8qNUPNJJ71+sPvG8HMBpoh+ix1pAm5gkMFvcSAcQ==",
      "cpu": [
        "loong64"
      ],
      "dev": true,
      "libc": [
        "musl"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ]
    },
    "node_modules/@unrs/resolver-binding-linux-ppc64-gnu": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-linux-ppc64-gnu/-/resolver-binding-linux-ppc64-gnu-1.13.0.tgz",
      "integrity": "sha512-AG6AgdDrkRNjAPwD/cftFJGgZUWCiJX+E8vpYCDEnwFHLTHZ7ppBiU6/vyPPwrfjcPUPQCDbbxE/eZUXsx49jQ==",
      "cpu": [
        "ppc64"
      ],
      "dev": true,
      "libc": [
        "glibc"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ]
    },
    "node_modules/@unrs/resolver-binding-linux-riscv64-gnu": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-linux-riscv64-gnu/-/resolver-binding-linux-riscv64-gnu-1.13.0.tgz",
      "integrity": "sha512-6vOqYGcAmzpRWpUURWutzvpf1qJ6eOu5cfYObdtPJnzZ0+Kw4cw+ZkZJqIYEh8fPuTBwSYDL/FwlUhma1G/JVQ==",
      "cpu": [
        "riscv64"
      ],
      "dev": true,
      "libc": [
        "glibc"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ]
    },
    "node_modules/@unrs/resolver-binding-linux-riscv64-musl": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-linux-riscv64-musl/-/resolver-binding-linux-riscv64-musl-1.13.0.tgz",
      "integrity": "sha512-4HeIn0S2KVUowK0A+EweXrDvZ8CKHEfTtif0kx9vt3ORNsqcXNFFIFnHE0tizma3/Gt5OGrU2ovYNuj+D/bN4g==",
      "cpu": [
        "riscv64"
      ],
      "dev": true,
      "libc": [
        "musl"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ]
    },
    "node_modules/@unrs/resolver-binding-linux-s390x-gnu": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-linux-s390x-gnu/-/resolver-binding-linux-s390x-gnu-1.13.0.tgz",
      "integrity": "sha512-JfkvqY7NZbxyhexLE+g6Z8Hsx4utHOGaVazAVghPiBn8Upw2iERZPpKYnW1FBVU4WStv/BiIsoK/Muke0E7asA==",
      "cpu": [
        "s390x"
      ],
      "dev": true,
      "libc": [
        "glibc"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ]
    },
    "node_modules/@unrs/resolver-binding-linux-x64-gnu": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-linux-x64-gnu/-/resolver-binding-linux-x64-gnu-1.13.0.tgz",
      "integrity": "sha512-iwjLeVdZo/8v5OKAeRIC+4VQV045t1EPZr5B/AVLgUQ04IdtNthWzg6not2cNjZgH2gHpSf4fOXMmN83aLO1FA==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "libc": [
        "glibc"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ]
    },
    "node_modules/@unrs/resolver-binding-linux-x64-musl": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-linux-x64-musl/-/resolver-binding-linux-x64-musl-1.13.0.tgz",
      "integrity": "sha512-TOh1fqOjyq1OPoht3BDLd7Y+HeMJRwd5g2VNmCQclknEbjp4py5GFRmT4L/rOybF5Af8q0LT9zHs2WGkwlqtrw==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "libc": [
        "musl"
      ],
      "license": "MIT",
      "optional": true,
      "os": [
        "linux"
      ]
    },
    "node_modules/@unrs/resolver-binding-openharmony-arm64": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-openharmony-arm64/-/resolver-binding-openharmony-arm64-1.13.0.tgz",
      "integrity": "sha512-3T2MNtF2dd1yjaXCVqrsi+/3VZeksEzU1hygPzqqkBLVVjn+2iJzXEkxxCKIVFrWnpmEbazeHJp/ruYD0RUVWA==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "openharmony"
      ]
    },
    "node_modules/@unrs/resolver-binding-win32-arm64-msvc": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-win32-arm64-msvc/-/resolver-binding-win32-arm64-msvc-1.13.0.tgz",
      "integrity": "sha512-hKWfSLiN3L4cIxg0jrpyP/66AXLTcyD37jmSn//rGdOUYGlizYxTEFdJ+GZbp2NnaML3YS/A73nCysze8FaJdg==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "win32"
      ]
    },
    "node_modules/@unrs/resolver-binding-win32-ia32-msvc": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-win32-ia32-msvc/-/resolver-binding-win32-ia32-msvc-1.13.0.tgz",
      "integrity": "sha512-N4gDKkDoiyIQEcn3vTqe2ksRxUAtBvQ8c5TiT+WonSa6FHgCAY5+RggnZ134hXJoRj57JEjv4/m+i/pAKHWrTQ==",
      "cpu": [
        "ia32"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "win32"
      ]
    },
    "node_modules/@unrs/resolver-binding-win32-x64-msvc": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/@unrs/resolver-binding-win32-x64-msvc/-/resolver-binding-win32-x64-msvc-1.13.0.tgz",
      "integrity": "sha512-DpLMlAqlrk4zBVK3DiDjwKD0oq7pZNy+8BiIBRuByqb6dm5jsdoLMhIiyh/xR7+WejaW/1Ui+XgbgMNa4+zWJg==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "win32"
      ]
    },
    "node_modules/@vitest/expect": {
      "version": "4.1.12",
      "resolved": "https://registry.npmjs.org/@vitest/expect/-/expect-4.1.12.tgz",
      "integrity": "sha512-vFlTt+YEu9WBpNjdGayNmlMVzrWPi1+sv853/7t2FU7hpO5gAFBKHzQmkCq5Xjpr+evegF2994LQT3hF3mRlqQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@standard-schema/spec": "^1.1.0",
        "@types/chai": "^5.2.2",
        "@vitest/spy": "4.1.12",
        "@vitest/utils": "4.1.12",
        "chai": "^6.2.2",
        "tinyrainbow": "^3.1.0"
      },
      "funding": {
        "url": "https://opencollective.com/vitest"
      }
    },
    "node_modules/@vitest/mocker": {
      "version": "4.1.12",
      "resolved": "https://registry.npmjs.org/@vitest/mocker/-/mocker-4.1.12.tgz",
      "integrity": "sha512-fKShNpKZzupWZuY0z7egydvL0sqW4INEZBEExMBMAa6izlENEVHwoXgdaTCaBZ5fwlr4xf2o1wXC83n9RpO+NA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@vitest/spy": "4.1.12",
        "estree-walker": "^3.0.3",
        "magic-string": "^0.30.21"
      },
      "funding": {
        "url": "https://opencollective.com/vitest"
      },
      "peerDependencies": {
        "msw": "^2.4.9",
        "vite": "^6.0.0 || ^7.0.0 || ^8.0.0"
      },
      "peerDependenciesMeta": {
        "msw": {
          "optional": true
        },
        "vite": {
          "optional": true
        }
      }
    },
    "node_modules/@vitest/mocker/node_modules/magic-string": {
      "version": "0.30.21",
      "resolved": "https://registry.npmjs.org/magic-string/-/magic-string-0.30.21.tgz",
      "integrity": "sha512-vd2F4YUyEXKGcLHoq+TEyCjxueSeHnFxyyjNp80yg0XV4vUhnDer/lvvlqM/arB5bXQN5K2/3oinyCRyx8T2CQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@jridgewell/sourcemap-codec": "^1.5.5"
      }
    },
    "node_modules/@vitest/pretty-format": {
      "version": "4.1.12",
      "resolved": "https://registry.npmjs.org/@vitest/pretty-format/-/pretty-format-4.1.12.tgz",
      "integrity": "sha512-XW9O8+Mxx4VpCtkYdMJLZQQwsVryP9wk7cPKDxtXFfwSak6yRh5+2fep/Y0XF/ElBvJHq8bcYdi6aeuai0opZA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "tinyrainbow": "^3.1.0"
      },
      "funding": {
        "url": "https://opencollective.com/vitest"
      }
    },
    "node_modules/@vitest/runner": {
      "version": "4.1.12",
      "resolved": "https://registry.npmjs.org/@vitest/runner/-/runner-4.1.12.tgz",
      "integrity": "sha512-NKlVKCr5QnCe8jijdMnmkpHHU+WTqiLFR6G0pHji9uRjXK9xJl1k1nTw6F3pOOj2PDcsDt2GKQMI7wIsaT491w==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@vitest/utils": "4.1.12",
        "pathe": "^2.0.3"
      },
      "funding": {
        "url": "https://opencollective.com/vitest"
      }
    },
    "node_modules/@vitest/snapshot": {
      "version": "4.1.12",
      "resolved": "https://registry.npmjs.org/@vitest/snapshot/-/snapshot-4.1.12.tgz",
      "integrity": "sha512-ko1y1Qgb/slzQ9mr+b89Cuqud8WG1TKtsPD8r7ZUBdvVOGt85Af2HwCqHujrhwJq95hs/9RM7fcAPg57o1vlzw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@vitest/pretty-format": "4.1.12",
        "@vitest/utils": "4.1.12",
        "magic-string": "^0.30.21",
        "pathe": "^2.0.3"
      },
      "funding": {
        "url": "https://opencollective.com/vitest"
      }
    },
    "node_modules/@vitest/snapshot/node_modules/magic-string": {
      "version": "0.30.21",
      "resolved": "https://registry.npmjs.org/magic-string/-/magic-string-0.30.21.tgz",
      "integrity": "sha512-vd2F4YUyEXKGcLHoq+TEyCjxueSeHnFxyyjNp80yg0XV4vUhnDer/lvvlqM/arB5bXQN5K2/3oinyCRyx8T2CQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@jridgewell/sourcemap-codec": "^1.5.5"
      }
    },
    "node_modules/@vitest/spy": {
      "version": "4.1.12",
      "resolved": "https://registry.npmjs.org/@vitest/spy/-/spy-4.1.12.tgz",
      "integrity": "sha512-RGq9x4JNGNTZHEJxvN0oSiJjeSCExm0n2gZKKJZHY9cX5AVA6M7VJILBT3ZJ/tJ/0J9uWT7fETV9/btoi//vSg==",
      "dev": true,
      "license": "MIT",
      "funding": {
        "url": "https://opencollective.com/vitest"
      }
    },
    "node_modules/@vitest/utils": {
      "version": "4.1.12",
      "resolved": "https://registry.npmjs.org/@vitest/utils/-/utils-4.1.12.tgz",
      "integrity": "sha512-Q3awXrwOfEV+qc3WmO5ONyE0yO7Q1gQ9/oyHxGLZ/pl7N3NO/ZztqQwKLuwMkV+CA1JYSIeO3gkHnRDIo4AVaA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@vitest/pretty-format": "4.1.12",
        "convert-source-map": "^2.0.0",
        "tinyrainbow": "^3.1.0"
      },
      "funding": {
        "url": "https://opencollective.com/vitest"
      }
    },
    "node_modules/acorn": {
      "version": "8.19.2",
      "resolved": "https://registry.npmjs.org/acorn/-/acorn-8.19.2.tgz",
      "integrity": "sha512-UlXz1bm+5jr58+6wbIbp2doUeFW8j+aQzLQjdP5o3jymYJ4GzQcYgqEKrMXG+4GSaQ3UB6pF6TmtxQwLmLq6gA==",
      "dev": true,
      "license": "MIT",
      "bin": {
        "acorn": "bin/acorn"
      },
      "engines": {
        "node": ">=0.4.0"
      }
    },
    "node_modules/acorn-jsx": {
      "version": "5.3.2",
      "resolved": "https://registry.npmjs.org/acorn-jsx/-/acorn-jsx-5.3.2.tgz",
      "integrity": "sha512-rq9s+JNhf0IChjtDXxllJ7g41oZk5SlXtp0LHwyA5cejwn7vKmKp4pPri6YEePv2PU65sAsegbXtIinmDFDXgQ==",
      "dev": true,
      "license": "MIT",
      "peerDependencies": {
        "acorn": "^6.0.0 || ^7.0.0 || ^8.0.0"
      }
    },
    "node_modules/ajv": {
      "version": "6.15.1",
      "resolved": "https://registry.npmjs.org/ajv/-/ajv-6.15.1.tgz",
      "integrity": "sha512-mKs4JNcB+u0Oc33E0AWfBgLCy4SCWKhJHBgpwxem9SwAR4x7AOPWdz/3qhAOQdyNMDMgyE6TttQD7uacwzYj3w==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "fast-deep-equal": "^3.1.1",
        "fast-json-stable-stringify": "^2.0.0",
        "json-schema-traverse": "^0.4.1",
        "uri-js": "^4.2.2"
      },
      "funding": {
        "type": "github",
        "url": "https://github.com/sponsors/epoberezkin"
      }
    },
    "node_modules/ansi-regex": {
      "version": "5.0.1",
      "resolved": "https://registry.npmjs.org/ansi-regex/-/ansi-regex-5.0.1.tgz",
      "integrity": "sha512-quJQXlTSUGL2LH9SUXo8VwsY4soanhgo6LNSm84E1LBcE8s3O0wpdiRzyR9z/ZZJMlMWv37qOOb9pdJlMUEKFQ==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=8"
      }
    },
    "node_modules/ansi-styles": {
      "version": "4.3.0",
      "resolved": "https://registry.npmjs.org/ansi-styles/-/ansi-styles-4.3.0.tgz",
      "integrity": "sha512-zbB9rCJAT1rbjiVDb2hqKFHNYLxgtk8NURxZ3IZwD3F6NtxbXZQCnnSi1Lkx+IDohdPlFp222wVALIheZJQSEg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "color-convert": "^2.0.1"
      },
      "engines": {
        "node": ">=8"
      },
      "funding": {
        "url": "https://github.com/chalk/ansi-styles?sponsor=1"
      }
    },
    "node_modules/argparse": {
      "version": "2.0.1",
      "resolved": "https://registry.npmjs.org/argparse/-/argparse-2.0.1.tgz",
      "integrity": "sha512-8+9WqebbFzpX9OR+Wa6O29asIogeRMzcGtAINdpMHHyAg10f05aSFVBbcEqGf/PXw1EjAZ+q2/bEBg3DvurK3Q==",
      "dev": true,
      "license": "Python-2.0"
    },
    "node_modules/aria-query": {
      "version": "5.3.0",
      "resolved": "https://registry.npmjs.org/aria-query/-/aria-query-5.3.0.tgz",
      "integrity": "sha512-b0P0sZPKtyu8HkeRAfCq0IfURZK+SuwMjY1UXGBU27wpAiTwQAIlq56IbIO+ytk/JjS1fMR14ee5WBBfKi5J6A==",
      "dev": true,
      "license": "Apache-2.0",
      "dependencies": {
        "dequal": "^2.0.3"
      }
    },
    "node_modules/array-buffer-byte-length": {
      "version": "1.0.2",
      "resolved": "https://registry.npmjs.org/array-buffer-byte-length/-/array-buffer-byte-length-1.0.2.tgz",
      "integrity": "sha512-LHE+8BuR7RYGDKvnrmcuSq3tDcKv9OFEXQt/HpbZhY7V6h0zlUXutnAD82GiFx9rdieCMjkvtcsPqBwgUl1Iiw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.3",
        "is-array-buffer": "^3.0.5"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/array-includes": {
      "version": "3.2.1",
      "resolved": "https://registry.npmjs.org/array-includes/-/array-includes-3.2.1.tgz",
      "integrity": "sha512-3/zQwkimM59S0dY6QQ+OUw+vrmarJifYz7gSXHY831R7WyWF7rJ4xvzuEL7cj2KEczv4vCtFQNZeThPDmAo02w==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.9",
        "call-bound": "^1.0.4",
        "define-properties": "^1.2.1",
        "es-abstract": "^1.24.2",
        "es-object-atoms": "^1.1.2",
        "es-shim-unscopables": "^1.1.0",
        "is-string": "^1.1.1",
        "math-intrinsics": "^1.1.0"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/array.prototype.findlast": {
      "version": "1.2.5",
      "resolved": "https://registry.npmjs.org/array.prototype.findlast/-/array.prototype.findlast-1.2.5.tgz",
      "integrity": "sha512-CVvd6FHg1Z3POpBLxO6E6zr+rSKEQ9L6rZHAaY7lLfhKsWYUBBOuMs0e9o24oopj6H+geRCX0YJ+TJLBK2eHyQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.7",
        "define-properties": "^1.2.1",
        "es-abstract": "^1.23.2",
        "es-errors": "^1.3.0",
        "es-object-atoms": "^1.0.0",
        "es-shim-unscopables": "^1.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/array.prototype.findlastindex": {
      "version": "1.2.6",
      "resolved": "https://registry.npmjs.org/array.prototype.findlastindex/-/array.prototype.findlastindex-1.2.6.tgz",
      "integrity": "sha512-F/TKATkzseUExPlfvmwQKGITM3DGTK+vkAsCZoDc5daVygbJBnjEUCbgkAvVFsgfXfX4YIqZ/27G3k3tdXrTxQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.8",
        "call-bound": "^1.0.4",
        "define-properties": "^1.2.1",
        "es-abstract": "^1.23.9",
        "es-errors": "^1.3.0",
        "es-object-atoms": "^1.1.1",
        "es-shim-unscopables": "^1.1.0"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/array.prototype.flat": {
      "version": "1.3.3",
      "resolved": "https://registry.npmjs.org/array.prototype.flat/-/array.prototype.flat-1.3.3.tgz",
      "integrity": "sha512-rwG/ja1neyLqCuGZ5YYrznA62D4mZXg0i1cIskIUKSiqF3Cje9/wXAls9B9s1Wa2fomMsIv8czB8jZcPmxCXFg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.8",
        "define-properties": "^1.2.1",
        "es-abstract": "^1.23.5",
        "es-shim-unscopables": "^1.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/array.prototype.flatmap": {
      "version": "1.3.3",
      "resolved": "https://registry.npmjs.org/array.prototype.flatmap/-/array.prototype.flatmap-1.3.3.tgz",
      "integrity": "sha512-Y7Wt51eKJSyi80hFrJCePGGNo5ktJCslFuboqJsbf57CCPcm5zztluPlc4/aD8sWsKvlwatezpV4U1efk8kpjg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.8",
        "define-properties": "^1.2.1",
        "es-abstract": "^1.23.5",
        "es-shim-unscopables": "^1.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/array.prototype.tosorted": {
      "version": "1.1.4",
      "resolved": "https://registry.npmjs.org/array.prototype.tosorted/-/array.prototype.tosorted-1.1.4.tgz",
      "integrity": "sha512-p6Fx8B7b7ZhL/gmUsAy0D15WhvDccw3mnGNbZpi3pmeJdxtWsj2jEaI4Y6oo3XiHfzuSgPwKc04MYt6KgvC/wA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.7",
        "define-properties": "^1.2.1",
        "es-abstract": "^1.23.3",
        "es-errors": "^1.3.0",
        "es-shim-unscopables": "^1.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/arraybuffer.prototype.slice": {
      "version": "1.0.4",
      "resolved": "https://registry.npmjs.org/arraybuffer.prototype.slice/-/arraybuffer.prototype.slice-1.0.4.tgz",
      "integrity": "sha512-BNoCY6SXXPQ7gF2opIP4GBE+Xw7U+pHMYKuzjgCN3GwiaIR09UUeKfheyIry77QtrCBlC0KK0q5/TER/tYh3PQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "array-buffer-byte-length": "^1.0.1",
        "call-bind": "^1.0.8",
        "define-properties": "^1.2.1",
        "es-abstract": "^1.23.5",
        "es-errors": "^1.3.0",
        "get-intrinsic": "^1.2.6",
        "is-array-buffer": "^3.0.4"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/assertion-error": {
      "version": "2.0.1",
      "resolved": "https://registry.npmjs.org/assertion-error/-/assertion-error-2.0.1.tgz",
      "integrity": "sha512-Izi8RQcffqCeNVgFigKli1ssklIbpHnCYc6AknXGYoB6grJqyeby7jv12JUQgmTAnIDnbck1uxksT4dzN3PWBA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=12"
      }
    },
    "node_modules/ast-types-flow": {
      "version": "0.0.8",
      "resolved": "https://registry.npmjs.org/ast-types-flow/-/ast-types-flow-0.0.8.tgz",
      "integrity": "sha512-OH/2E5Fg20h2aPrbe+QL8JZQFko0YZaF+j4mnQ7BGhfavO7OpSLa8a0y9sBwomHdSbkhTS8TQNayBfnW5DwbvQ==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/async-function": {
      "version": "1.0.0",
      "resolved": "https://registry.npmjs.org/async-function/-/async-function-1.0.0.tgz",
      "integrity": "sha512-hsU18Ae8CDTR6Kgu9DYf0EbCr/a5iGL0rytQDobUcdpYOKokk8LEjVphnXkDkgpi0wYVsqrXuP0bZxJaTqdgoA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/available-typed-arrays": {
      "version": "1.0.7",
      "resolved": "https://registry.npmjs.org/available-typed-arrays/-/available-typed-arrays-1.0.7.tgz",
      "integrity": "sha512-wvUjBtSGN7+7SjNpq/9M2Tg350UZD3q62IFZLbRAR1bSMlCo1ZaeW+BJ+D090e4hIIZLBcTDWe4Mh4jvUDajzQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "possible-typed-array-names": "^1.0.0"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/axe-core": {
      "version": "4.14.1",
      "resolved": "https://registry.npmjs.org/axe-core/-/axe-core-4.14.1.tgz",
      "integrity": "sha512-FHfa+lmNjQZfJz1q8wKqIDwC6DExcHt/pkjNQb09a3NPjCKg2rhu5qb2S4r76ASyFNNtuFooJpZe37OgudVGtQ==",
      "dev": true,
      "license": "MPL-2.0",
      "engines": {
        "node": ">=4"
      }
    },
    "node_modules/axobject-query": {
      "version": "4.1.0",
      "resolved": "https://registry.npmjs.org/axobject-query/-/axobject-query-4.1.0.tgz",
      "integrity": "sha512-qIj0G9wZbMGNLjLmg1PT6v2mE9AH2zlnADJD/2tC6E00hgmhUOfEB6greHPAfLRSufHqROIUTkw6E+M3lH0PTQ==",
      "dev": true,
      "license": "Apache-2.0",
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/balanced-match": {
      "version": "1.0.2",
      "resolved": "https://registry.npmjs.org/balanced-match/-/balanced-match-1.0.2.tgz",
      "integrity": "sha512-3oSeUO0TMV67hN1AmbXsK4yaqU7tjiHlbxRDZOpH0KW9+CeX4bRAaX0Anxt0tx2MrpRpWwQaPwIlISEJhYU5Pw==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/baseline-browser-mapping": {
      "version": "2.11.46",
      "resolved": "https://registry.npmjs.org/baseline-browser-mapping/-/baseline-browser-mapping-2.11.46.tgz",
      "integrity": "sha512-Jk24mGVzPSBapc3c6BQYCfVl0utM/TSF2m45rv7N751py9N6Xyfu+gDyAXEUxxREstjLmpCgHq4ucYuQaP9BQQ==",
      "license": "Apache-2.0",
      "bin": {
        "baseline-browser-mapping": "dist/cli.cjs"
      },
      "engines": {
        "node": ">=6.0.0"
      }
    },
    "node_modules/bcp-47": {
      "version": "3.0.1",
      "resolved": "https://registry.npmjs.org/bcp-47/-/bcp-47-3.0.1.tgz",
      "integrity": "sha512-yQfnwU37ZGoP8z+g4rKCp9JtsrFWlWxI3xJXo/M47HX5YBibBzFjlYUUho7gtaOdZ+mtEqEpbJbw68nI6WoKqA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "is-alphabetical": "^2.0.0",
        "is-alphanumerical": "^2.0.0",
        "is-decimal": "^2.0.0"
      },
      "funding": {
        "type": "github",
        "url": "https://github.com/sponsors/wooorm"
      }
    },
    "node_modules/bcp-47-match": {
      "version": "3.0.0",
      "resolved": "https://registry.npmjs.org/bcp-47-match/-/bcp-47-match-3.0.0.tgz",
      "integrity": "sha512-uwPxc1+D4ARZZXFRL5PDUv4QwUXVTXM58FarV9lL0I1iOmSBqWEaRyjxYHtDAb5ine+cOmX2WxqJAz1JRQ8yyQ==",
      "dev": true,
      "license": "MIT",
      "funding": {
        "type": "github",
        "url": "https://github.com/sponsors/wooorm"
      }
    },
    "node_modules/brace-expansion": {
      "version": "1.1.22",
      "resolved": "https://registry.npmjs.org/brace-expansion/-/brace-expansion-1.1.22.tgz",
      "integrity": "sha512-CKLDTuSsN0+r1ThM0WkzzBI7dnPI6xEGfa/JnVYIK9JNBA1N1NyPwXVHor//NKD/y3sDxp764sZdLhFK7pH8XQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "balanced-match": "^1.0.0",
        "concat-map": "0.0.1"
      }
    },
    "node_modules/braces": {
      "version": "3.0.3",
      "resolved": "https://registry.npmjs.org/braces/-/braces-3.0.3.tgz",
      "integrity": "sha512-yQbXgO/OSZVD2IsiLlro+7Hf6Q18EJrKSEsdoMzKePKXct3gvD8oLcOQdIzGupr5Fj+EDe8gO/lxc1BzfMpxvA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "fill-range": "^7.1.1"
      },
      "engines": {
        "node": ">=8"
      }
    },
    "node_modules/browserslist": {
      "version": "4.30.0",
      "resolved": "https://registry.npmjs.org/browserslist/-/browserslist-4.30.0.tgz",
      "integrity": "sha512-t4ozzUM4hG9tl8A7aKwCVFmXBSbKDkYeduivsnuYQ50ZremInN4uYkxAq4AnwqLxOp03cC4cMf3Dl2VkCxOUEQ==",
      "dev": true,
      "funding": [
        {
          "type": "opencollective",
          "url": "https://opencollective.com/browserslist"
        },
        {
          "type": "tidelift",
          "url": "https://tidelift.com/funding/github/npm/browserslist"
        },
        {
          "type": "github",
          "url": "https://github.com/sponsors/ai"
        }
      ],
      "license": "MIT",
      "dependencies": {
        "baseline-browser-mapping": "^2.11.45",
        "caniuse-lite": "^1.0.30001835",
        "electron-to-chromium": "^1.5.513",
        "node-releases": "^2.0.70",
        "update-browserslist-db": "^1.4.0"
      },
      "bin": {
        "browserslist": "cli.js"
      },
      "engines": {
        "node": "^6 || ^7 || ^8 || ^9 || ^10 || ^11 || ^12 || >=13.7"
      }
    },
    "node_modules/call-bind": {
      "version": "1.0.9",
      "resolved": "https://registry.npmjs.org/call-bind/-/call-bind-1.0.9.tgz",
      "integrity": "sha512-a/hy+pNsFUTR+Iz8TCJvXudKVLAnz/DyeSUo10I5yvFDQJBFU2s9uqQpoSrJlroHUKoKqzg+epxyP9lqFdzfBQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind-apply-helpers": "^1.0.2",
        "es-define-property": "^1.0.1",
        "get-intrinsic": "^1.3.0",
        "set-function-length": "^1.2.2"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/call-bind-apply-helpers": {
      "version": "1.0.2",
      "resolved": "https://registry.npmjs.org/call-bind-apply-helpers/-/call-bind-apply-helpers-1.0.2.tgz",
      "integrity": "sha512-Sp1ablJ0ivDkSzjcaJdxEunN5/XvksFJ2sMBFfq6x0ryhQV/2b/KwFe21cMpmHtPOSij8K99/wSfoEuTObmuMQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "es-errors": "^1.3.0",
        "function-bind": "^1.1.2"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/call-bound": {
      "version": "1.0.4",
      "resolved": "https://registry.npmjs.org/call-bound/-/call-bound-1.0.4.tgz",
      "integrity": "sha512-+ys997U96po4Kx/ABpBCqhA9EuxJaQWDQg7295H4hBphv3IZg0boBKuwYpt4YXp6MZ5AmZQnU/tyMTlRpaSejg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind-apply-helpers": "^1.0.2",
        "get-intrinsic": "^1.3.0"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/callsites": {
      "version": "3.1.0",
      "resolved": "https://registry.npmjs.org/callsites/-/callsites-3.1.0.tgz",
      "integrity": "sha512-P8BjAsXvZS+VIDUI11hHCQEv74YT67YUi5JJFNWIqL235sBmjX4+qx9Muvls5ivyNENctx46xQLQ3aTuE7ssaQ==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=6"
      }
    },
    "node_modules/caniuse-lite": {
      "version": "1.0.30001835",
      "resolved": "https://registry.npmjs.org/caniuse-lite/-/caniuse-lite-1.0.30001835.tgz",
      "integrity": "sha512-IG9v1v4TDMba/t3JZ1D1z1N+t2WIkFg3OnHbYwKR0tgbFbDK86BjYKUF1tPV4AzSESzvrSEDCPHvNs6oL5oyww==",
      "funding": [
        {
          "type": "opencollective",
          "url": "https://opencollective.com/browserslist"
        },
        {
          "type": "tidelift",
          "url": "https://tidelift.com/funding/github/npm/caniuse-lite"
        },
        {
          "type": "github",
          "url": "https://github.com/sponsors/ai"
        }
      ],
      "license": "CC-BY-4.0"
    },
    "node_modules/chai": {
      "version": "6.3.0",
      "resolved": "https://registry.npmjs.org/chai/-/chai-6.3.0.tgz",
      "integrity": "sha512-XWAtwJ6OHO+tj0EKCs0Y2UamnyOxseZWltU4x2U2wh8g4AigdjwvtUjvLP2tqkA/avxHEtzxNaqGq/YGNwckKg==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=18"
      }
    },
    "node_modules/chalk": {
      "version": "4.1.2",
      "resolved": "https://registry.npmjs.org/chalk/-/chalk-4.1.2.tgz",
      "integrity": "sha512-oKnbhFyRIXpUuez8iBMmyEa4nbj4IOQyuhc/wy9kY7/WVPcwIO9VA668Pu8RkO7+0G76SLROeyw9CpQ061i4mA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "ansi-styles": "^4.1.0",
        "supports-color": "^7.1.0"
      },
      "engines": {
        "node": ">=10"
      },
      "funding": {
        "url": "https://github.com/chalk/chalk?sponsor=1"
      }
    },
    "node_modules/character-entities": {
      "version": "2.0.2",
      "resolved": "https://registry.npmjs.org/character-entities/-/character-entities-2.0.2.tgz",
      "integrity": "sha512-shx7oQ0Awen/BRIdkjkvz54PnEEI/EjwXDSIZp86/KKdbafHh1Df/RYGBhn4hbe2+uKC9FnT5UCEdyPz3ai9hQ==",
      "dev": true,
      "license": "MIT",
      "funding": {
        "type": "github",
        "url": "https://github.com/sponsors/wooorm"
      }
    },
    "node_modules/client-only": {
      "version": "0.0.1",
      "resolved": "https://registry.npmjs.org/client-only/-/client-only-0.0.1.tgz",
      "integrity": "sha512-IV3Ou0jSMzZrd3pZ48nLkT9DA7Ag1pnPzaiQhpW7c3RbcqqzvzzVu+L8gfqMp/8IM2MQtSiqaCxrrcfu8I8rMA==",
      "license": "MIT"
    },
    "node_modules/color-convert": {
      "version": "2.0.1",
      "resolved": "https://registry.npmjs.org/color-convert/-/color-convert-2.0.1.tgz",
      "integrity": "sha512-RRECPsj7iu/xb5oKYcsFHSppFNnsj/52OVTRKb4zP5onXwVF3zVmmToNcOfGC+CRDpfK/U584fMg38ZHCaElKQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "color-name": "~1.1.4"
      },
      "engines": {
        "node": ">=7.0.0"
      }
    },
    "node_modules/color-name": {
      "version": "1.1.4",
      "resolved": "https://registry.npmjs.org/color-name/-/color-name-1.1.4.tgz",
      "integrity": "sha512-dOy+3AuW3a2wNbZHIuMZpTcgjGuLU/uBL/ubcZF9OXbDo8ff4O8yVp5Bf0efS8uEoYo5q4Fx7dY9OgQGXgAsQA==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/concat-map": {
      "version": "0.0.1",
      "resolved": "https://registry.npmjs.org/concat-map/-/concat-map-0.0.1.tgz",
      "integrity": "sha512-/Srv4dswyQNBfohGpz9o6Yb3Gz3SrUDqBH5rTuhGR7ahtlbYKnVxw2bCFMRljaA7EXHaXZ8wsHdodFvbkhKmqg==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/convert-source-map": {
      "version": "2.0.0",
      "resolved": "https://registry.npmjs.org/convert-source-map/-/convert-source-map-2.0.0.tgz",
      "integrity": "sha512-Kvp459HrV2FEJ1CAsi1Ku+MY3kasH19TFykTz2xWmMeq6bk2NU3XXvfJ+Q61m0xktWwt+1HSYf3JZsTms3aRJg==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/cross-spawn": {
      "version": "7.1.2",
      "resolved": "https://registry.npmjs.org/cross-spawn/-/cross-spawn-7.1.2.tgz",
      "integrity": "sha512-8BPK2r+sKWC8sDinRwLwrFMq2lXTBBwzYYEB9LiCznfMurOi4FOvQflq3XOLGG+HPdMSVpe+k/s96+AtDEOgPg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "path-key": "^3.1.0",
        "shebang-command": "^2.0.0",
        "which": "^2.0.1"
      },
      "engines": {
        "node": ">= 8"
      }
    },
    "node_modules/csstype": {
      "version": "3.2.4",
      "resolved": "https://registry.npmjs.org/csstype/-/csstype-3.2.4.tgz",
      "integrity": "sha512-PoKaoPzQapnEoqUSnHx1u6W6ku8CVEgKsnpmmzU3m1nwkidpPBQ8V/Zq2+bWNrsOKoKLwTGdbx6xF7BXP1zLVQ==",
      "devOptional": true,
      "license": "MIT"
    },
    "node_modules/damerau-levenshtein": {
      "version": "1.0.8",
      "resolved": "https://registry.npmjs.org/damerau-levenshtein/-/damerau-levenshtein-1.0.8.tgz",
      "integrity": "sha512-sdQSFB7+llfUcQHUQO3+B8ERRj0Oa4w9POWMI/puGtuf7gFywGmkaLCElnudfTiKZV+NvHqL0ifzdrI8Ro7ESA==",
      "dev": true,
      "license": "BSD-2-Clause"
    },
    "node_modules/data-urls": {
      "version": "8.0.0",
      "resolved": "https://registry.npmjs.org/data-urls/-/data-urls-8.0.0.tgz",
      "integrity": "sha512-JQUCCK+/CAGbGGx618PlFZMXH81Jtj7t73CHv9dd/zVWvxgGT2zLFRjnKb+Ng46GIwcy+f7f88qd4duqllK+WQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "whatwg-mimetype": "^5.0.0",
        "whatwg-url": "^17.1.2"
      },
      "engines": {
        "node": "^22.14.0 || >=24.0.0"
      }
    },
    "node_modules/data-view-buffer": {
      "version": "1.0.2",
      "resolved": "https://registry.npmjs.org/data-view-buffer/-/data-view-buffer-1.0.2.tgz",
      "integrity": "sha512-EmKO5V3OLXh1rtK2wgXRansaK1/mtVdTUEiEI0W8RkvgT05kfxaH29PliLnpLP73yYO6142Q72QNa8Wx/A5CqQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.3",
        "es-errors": "^1.3.0",
        "is-data-view": "^1.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/data-view-byte-length": {
      "version": "1.0.2",
      "resolved": "https://registry.npmjs.org/data-view-byte-length/-/data-view-byte-length-1.0.2.tgz",
      "integrity": "sha512-tuhGbE6CfTM9+5ANGf+oQb72Ky/0+s3xKUpHvShfiz2RxMFgFPjsXuRLBVMtvMs15awe45SRb83D6wH4ew6wlQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.3",
        "es-errors": "^1.3.0",
        "is-data-view": "^1.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/inspect-js"
      }
    },
    "node_modules/data-view-byte-offset": {
      "version": "1.0.1",
      "resolved": "https://registry.npmjs.org/data-view-byte-offset/-/data-view-byte-offset-1.0.1.tgz",
      "integrity": "sha512-BS8PfmtDGnrgYdOonGZQdLZslWIeCGFP9tpan0hi1Co2Zr2NKADsvGYA8XxuG/4UWgJ6Cjtv+YJnB6MM69QGlQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.2",
        "es-errors": "^1.3.0",
        "is-data-view": "^1.0.1"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/debug": {
      "version": "4.4.3",
      "resolved": "https://registry.npmjs.org/debug/-/debug-4.4.3.tgz",
      "integrity": "sha512-RGwwWnwQvkVfavKVt22FGLw+xYSdzARwm0ru6DhTVA3umU5hZc28V3kO4stgYryrTlLpuvgI9GiijltAjNbcqA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "ms": "^2.1.3"
      },
      "engines": {
        "node": ">=6.0"
      },
      "peerDependenciesMeta": {
        "supports-color": {
          "optional": true
        }
      }
    },
    "node_modules/decimal.js": {
      "version": "10.6.0",
      "resolved": "https://registry.npmjs.org/decimal.js/-/decimal.js-10.6.0.tgz",
      "integrity": "sha512-YpgQiITW3JXGntzdUmyUR1V812Hn8T1YVXhCu+wO3OpS4eU9l4YdD3qjyiKdV6mvV29zapkMeD390UVEf2lkUg==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/deep-is": {
      "version": "0.1.4",
      "resolved": "https://registry.npmjs.org/deep-is/-/deep-is-0.1.4.tgz",
      "integrity": "sha512-oIPzksmTg4/MriiaYGO+okXDT7ztn/w3Eptv/+gSIdMdKsJo0u4CfYNFJPy+4SKMuCqGw2wxnA+URMg3t8a/bQ==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/define-data-property": {
      "version": "1.1.4",
      "resolved": "https://registry.npmjs.org/define-data-property/-/define-data-property-1.1.4.tgz",
      "integrity": "sha512-rBMvIzlpA8v6E+SJZoo++HAYqsLrkg7MSfIinMPFhmkorw7X+dOXVJQs+QT69zGkzMyfDnIMN2Wid1+NbL3T+A==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "es-define-property": "^1.0.0",
        "es-errors": "^1.3.0",
        "gopd": "^1.0.1"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/define-properties": {
      "version": "1.2.1",
      "resolved": "https://registry.npmjs.org/define-properties/-/define-properties-1.2.1.tgz",
      "integrity": "sha512-8QmQKqEASLd5nx0U1B1okLElbUuuttJ/AnYmRXbbbGDWh6uS208EjD4Xqq/I9wK7u0v6O08XhTWnt5XtEbR6Dg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "define-data-property": "^1.0.1",
        "has-property-descriptors": "^1.0.0",
        "object-keys": "^1.1.1"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/dequal": {
      "version": "2.0.3",
      "resolved": "https://registry.npmjs.org/dequal/-/dequal-2.0.3.tgz",
      "integrity": "sha512-0je+qPKHEMohvfRTCEo3CrPG6cAzAYgmzKyxRiYSSDkS6eGJdyVJm7WaYA5ECaAD9wLB2T4EEeymA5aFVcYXCA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=6"
      }
    },
    "node_modules/detect-libc": {
      "version": "2.1.2",
      "resolved": "https://registry.npmjs.org/detect-libc/-/detect-libc-2.1.2.tgz",
      "integrity": "sha512-Btj2BOOO83o3WyH59e8MgXsxEQVcarkUOpEYrubB0urwnN10yQ364rsiByU11nZlqWYZm05i/of7io4mzihBtQ==",
      "devOptional": true,
      "license": "Apache-2.0",
      "engines": {
        "node": ">=8"
      }
    },
    "node_modules/doctrine": {
      "version": "2.1.0",
      "resolved": "https://registry.npmjs.org/doctrine/-/doctrine-2.1.0.tgz",
      "integrity": "sha512-35mSku4ZXK0vfCuHEDAwt55dg2jNajHZ1odvF+8SSr82EsZY4QmXfuWso8oEd8zRhVObSN18aM0CjSdoBX7zIw==",
      "dev": true,
      "license": "Apache-2.0",
      "dependencies": {
        "esutils": "^2.0.2"
      },
      "engines": {
        "node": ">=0.10.0"
      }
    },
    "node_modules/dom-accessibility-api": {
      "version": "0.5.16",
      "resolved": "https://registry.npmjs.org/dom-accessibility-api/-/dom-accessibility-api-0.5.16.tgz",
      "integrity": "sha512-X7BJ2yElsnOJ30pZF4uIIDfBEVgF4XEBxL9Bxhy6dnrm5hkzqmsWHGTiHqRiITNhMyFLyAiWndIJP7Z1NTteDg==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/dunder-proto": {
      "version": "1.0.1",
      "resolved": "https://registry.npmjs.org/dunder-proto/-/dunder-proto-1.0.1.tgz",
      "integrity": "sha512-KIN/nDJBQRcXw0MLVhZE9iQHmG68qAVIBg9CqmUYjmQIhgij9U5MFvrqkUL5FbtyyzZuOeOt0zdeRe4UY7ct+A==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind-apply-helpers": "^1.0.1",
        "es-errors": "^1.3.0",
        "gopd": "^1.2.0"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/electron-to-chromium": {
      "version": "1.5.515",
      "resolved": "https://registry.npmjs.org/electron-to-chromium/-/electron-to-chromium-1.5.515.tgz",
      "integrity": "sha512-WF3ablRiaduQgpJUG2CaaZE/mE9KoJJoe7vbcZ8SgxD1eo3iSEANlgo7UOl34qFxhsFjxq+/9AISR3ySEnrdqw==",
      "dev": true,
      "license": "ISC"
    },
    "node_modules/emoji-regex": {
      "version": "9.2.2",
      "resolved": "https://registry.npmjs.org/emoji-regex/-/emoji-regex-9.2.2.tgz",
      "integrity": "sha512-L18DaJsXSUk2+42pv8mLs5jJT2hqFkFE4j21wOmgbUqsZ2hL72NsUU785g9RXgo3s0ZNgVl42TiHp3ZtOv/Vyg==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/enhanced-resolve": {
      "version": "5.27.3",
      "resolved": "https://registry.npmjs.org/enhanced-resolve/-/enhanced-resolve-5.27.3.tgz",
      "integrity": "sha512-2NjfiEb9rnQdwYRribMsOKy+XV7pCs4tMw3Irqmdfw6re4dHxGdTkrbdXH54kdkOy2SOPN191ORPDpWN4K9zQQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "graceful-fs": "^4.2.4",
        "tapable": "^2.3.3"
      },
      "engines": {
        "node": ">=10.13.0"
      }
    },
    "node_modules/entities": {
      "version": "9.0.0",
      "resolved": "https://registry.npmjs.org/entities/-/entities-9.0.0.tgz",
      "integrity": "sha512-oJFNDJg3kTPwAD1cNn2+WmUq4wFoo09npc3Ydf1D7ED4smRiWrsKnaLxykrTWgyGEcusc87P5dxlAleol9kpkg==",
      "dev": true,
      "license": "BSD-2-Clause",
      "engines": {
        "node": ">=20.19.0"
      },
      "funding": {
        "url": "https://github.com/fb55/entities?sponsor=1"
      }
    },
    "node_modules/es-abstract": {
      "version": "1.24.2",
      "resolved": "https://registry.npmjs.org/es-abstract/-/es-abstract-1.24.2.tgz",
      "integrity": "sha512-2FpH9Q5i2RRwyEP1AylXe6nYLR5OhaJTZwmlcP0dL/+JCbgg7yyEo/sEK6HeGZRf3dFpWwThaRHVApXSkW3xeg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "array-buffer-byte-length": "^1.0.2",
        "arraybuffer.prototype.slice": "^1.0.4",
        "available-typed-arrays": "^1.0.7",
        "call-bind": "^1.0.8",
        "call-bound": "^1.0.4",
        "data-view-buffer": "^1.0.2",
        "data-view-byte-length": "^1.0.2",
        "data-view-byte-offset": "^1.0.1",
        "es-define-property": "^1.0.1",
        "es-errors": "^1.3.0",
        "es-object-atoms": "^1.1.1",
        "es-set-tostringtag": "^2.1.0",
        "es-to-primitive": "^1.3.0",
        "function.prototype.name": "^1.1.8",
        "get-intrinsic": "^1.3.0",
        "get-proto": "^1.0.1",
        "get-symbol-description": "^1.1.0",
        "globalthis": "^1.0.4",
        "gopd": "^1.2.0",
        "has-property-descriptors": "^1.0.2",
        "has-proto": "^1.2.0",
        "has-symbols": "^1.1.0",
        "hasown": "^2.0.2",
        "internal-slot": "^1.1.0",
        "is-array-buffer": "^3.0.5",
        "is-callable": "^1.2.7",
        "is-data-view": "^1.0.2",
        "is-negative-zero": "^2.0.3",
        "is-regex": "^1.2.1",
        "is-set": "^2.0.3",
        "is-shared-array-buffer": "^1.0.4",
        "is-string": "^1.1.1",
        "is-typed-array": "^1.1.15",
        "is-weakref": "^1.1.1",
        "math-intrinsics": "^1.1.0",
        "object-inspect": "^1.13.4",
        "object-keys": "^1.1.1",
        "object.assign": "^4.1.7",
        "own-keys": "^1.0.1",
        "regexp.prototype.flags": "^1.5.4",
        "safe-array-concat": "^1.1.3",
        "safe-push-apply": "^1.0.0",
        "safe-regex-test": "^1.1.0",
        "set-proto": "^1.0.0",
        "stop-iteration-iterator": "^1.1.0",
        "string.prototype.trim": "^1.2.10",
        "string.prototype.trimend": "^1.0.9",
        "string.prototype.trimstart": "^1.0.8",
        "typed-array-buffer": "^1.0.3",
        "typed-array-byte-length": "^1.0.3",
        "typed-array-byte-offset": "^1.0.4",
        "typed-array-length": "^1.0.7",
        "unbox-primitive": "^1.1.0",
        "which-typed-array": "^1.1.19"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/es-abstract-get": {
      "version": "1.0.0",
      "resolved": "https://registry.npmjs.org/es-abstract-get/-/es-abstract-get-1.0.0.tgz",
      "integrity": "sha512-6PMWXpdhshVvFp+FoWYs1EvG1Nj0tvk0dZM+XcK0xMEM1czRVcP6ohqPWHy6qPagSpC8j4+p89WXlT+xXJs/fg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "es-errors": "^1.3.0",
        "es-object-atoms": "^1.1.2",
        "is-callable": "^1.2.7",
        "object-inspect": "^1.13.4"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/es-define-property": {
      "version": "1.0.1",
      "resolved": "https://registry.npmjs.org/es-define-property/-/es-define-property-1.0.1.tgz",
      "integrity": "sha512-e3nRfgfUZ4rNGL232gUgX06QNyyez04KdjFrF+LTRoOXmrOgFKDg4BCdsjW8EnT69eqdYGmRpJwiPVYNrCaW3g==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/es-errors": {
      "version": "1.3.0",
      "resolved": "https://registry.npmjs.org/es-errors/-/es-errors-1.3.0.tgz",
      "integrity": "sha512-Zf5H2Kxt2xjTvbJvP2ZWLEICxA6j+hAmMzIlypy4xcBg1vKVnx89Wy0GbS+kf5cwCVFFzdCFh2XSCFNULS6csw==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/es-iterator-helpers": {
      "version": "1.4.0",
      "resolved": "https://registry.npmjs.org/es-iterator-helpers/-/es-iterator-helpers-1.4.0.tgz",
      "integrity": "sha512-c/A0P0oxkACDc+cKWw8evLXK83oBKgn0qPOqCYT4x9uolpCIJAcYvJC9QYKNDRPsTeGyCrQ326jrvgZWdCdK5Q==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.9",
        "call-bound": "^1.0.4",
        "define-properties": "^1.2.1",
        "es-abstract": "^1.24.2",
        "es-errors": "^1.3.0",
        "es-set-tostringtag": "^2.1.0",
        "function-bind": "^1.1.2",
        "get-intrinsic": "^1.3.0",
        "globalthis": "^1.0.4",
        "gopd": "^1.2.0",
        "has-property-descriptors": "^1.0.2",
        "has-proto": "^1.2.0",
        "has-symbols": "^1.1.0",
        "internal-slot": "^1.1.0",
        "iterator.prototype": "^1.1.5",
        "math-intrinsics": "^1.1.0"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/es-module-lexer": {
      "version": "2.3.2",
      "resolved": "https://registry.npmjs.org/es-module-lexer/-/es-module-lexer-2.3.2.tgz",
      "integrity": "sha512-poHGpORABojJJucnV9KbOavETW8lBVnphkW77ER5/BQ5Fz7oXSoCNek7IH3vR5nRjdsEz926ibFYX8KtLQmdyw==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/es-object-atoms": {
      "version": "1.1.2",
      "resolved": "https://registry.npmjs.org/es-object-atoms/-/es-object-atoms-1.1.2.tgz",
      "integrity": "sha512-HWcBoN6NileqtSydK2FqHbS/LoDd2pqrnQHLyJzBj4kOp/ky2MWMN694xOfkK8/SnUsW2DH7EfyVlydKCsm1Zw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "es-errors": "^1.3.0"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/es-set-tostringtag": {
      "version": "2.1.0",
      "resolved": "https://registry.npmjs.org/es-set-tostringtag/-/es-set-tostringtag-2.1.0.tgz",
      "integrity": "sha512-j6vWzfrGVfyXxge+O0x5sh6cvxAog0a/4Rdd2K36zCMV5eJ+/+tOAngRO8cODMNWbVRdVlmGZQL2YS3yR8bIUA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "es-errors": "^1.3.0",
        "get-intrinsic": "^1.2.6",
        "has-tostringtag": "^1.0.2",
        "hasown": "^2.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/es-shim-unscopables": {
      "version": "1.1.0",
      "resolved": "https://registry.npmjs.org/es-shim-unscopables/-/es-shim-unscopables-1.1.0.tgz",
      "integrity": "sha512-d9T8ucsEhh8Bi1woXCf+TIKDIROLG5WCkxg8geBCbvk22kzwC5G2OnXVMO6FUsvQlgUUXQ2itephWDLqDzbeCw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "hasown": "^2.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/es-to-primitive": {
      "version": "1.3.4",
      "resolved": "https://registry.npmjs.org/es-to-primitive/-/es-to-primitive-1.3.4.tgz",
      "integrity": "sha512-yPDz7wqpg1/mmHLmS3tcfTfbw5f1eryXvyghYBffGdERwe+mV7ZcWzTR8LR17Kvqt3qfPurjlonmnq3MKXIOXw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "es-abstract-get": "^1.0.0",
        "es-define-property": "^1.0.1",
        "es-errors": "^1.3.0",
        "is-callable": "^1.2.7",
        "is-date-object": "^1.1.0",
        "is-symbol": "^1.1.1"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/escalade": {
      "version": "3.2.0",
      "resolved": "https://registry.npmjs.org/escalade/-/escalade-3.2.0.tgz",
      "integrity": "sha512-WUj2qlxaQtO4g6Pq5c29GTcWGDyd8itL8zTlipgECz3JesAiiOKotd8JU6otB3PACgG6xkJUyVhboMS+bje/jA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=6"
      }
    },
    "node_modules/escape-string-regexp": {
      "version": "4.0.0",
      "resolved": "https://registry.npmjs.org/escape-string-regexp/-/escape-string-regexp-4.0.0.tgz",
      "integrity": "sha512-TtpcNJ3XAzx3Gq8sWRzJaVajRs0uVxA2YAkdb1jm2YkPz4G6egUFAyA3n5vtEIZefPk5Wa4UXbKuS5fKkJWdgA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=10"
      },
      "funding": {
        "url": "https://github.com/sponsors/sindresorhus"
      }
    },
    "node_modules/eslint": {
      "version": "9.39.5",
      "resolved": "https://registry.npmjs.org/eslint/-/eslint-9.39.5.tgz",
      "integrity": "sha512-DgZS62aPLXKlnxILS/AYCoRvHaZeXceIzlXPkkGGzJWSow1aEk0lbTlxUSlyjC8jcaKxAdOnTDz+o1JFSBsyjw==",
      "deprecated": "This version is no longer supported. Please see https://eslint.org/version-support for other options.",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@eslint-community/eslint-utils": "^4.8.0",
        "@eslint-community/regexpp": "^4.12.1",
        "@eslint/config-array": "^0.21.2",
        "@eslint/config-helpers": "^0.4.2",
        "@eslint/core": "^0.17.0",
        "@eslint/eslintrc": "^3.3.6",
        "@eslint/js": "9.39.5",
        "@eslint/plugin-kit": "^0.4.1",
        "@humanfs/node": "^0.16.6",
        "@humanwhocodes/module-importer": "^1.0.1",
        "@humanwhocodes/retry": "^0.4.2",
        "@types/estree": "^1.0.6",
        "ajv": "^6.14.0",
        "chalk": "^4.0.0",
        "cross-spawn": "^7.0.6",
        "debug": "^4.3.2",
        "escape-string-regexp": "^4.0.0",
        "eslint-scope": "^8.4.0",
        "eslint-visitor-keys": "^4.2.1",
        "espree": "^10.4.0",
        "esquery": "^1.5.0",
        "esutils": "^2.0.2",
        "fast-deep-equal": "^3.1.3",
        "file-entry-cache": "^8.0.0",
        "find-up": "^5.0.0",
        "glob-parent": "^6.0.2",
        "ignore": "^5.2.0",
        "imurmurhash": "^0.1.4",
        "is-glob": "^4.0.0",
        "json-stable-stringify-without-jsonify": "^1.0.1",
        "lodash.merge": "^4.6.2",
        "minimatch": "^3.1.5",
        "natural-compare": "^1.4.0",
        "optionator": "^0.9.3"
      },
      "bin": {
        "eslint": "bin/eslint.js"
      },
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      },
      "funding": {
        "url": "https://eslint.org/donate"
      },
      "peerDependencies": {
        "jiti": "*"
      },
      "peerDependenciesMeta": {
        "jiti": {
          "optional": true
        }
      }
    },
    "node_modules/eslint-config-next": {
      "version": "16.5.3",
      "resolved": "https://registry.npmjs.org/eslint-config-next/-/eslint-config-next-16.5.3.tgz",
      "integrity": "sha512-MItL1xNBNFF9dakKh/m9JVb6vq767G7nN3YgpWSZ2zohvj6ihlXSrz94r0GUMBGuohEgyM1MxxUgDLNHM96ySA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@next/eslint-plugin-next": "16.5.3",
        "eslint-import-resolver-node": "^0.3.6",
        "eslint-import-resolver-typescript": "^3.5.2",
        "eslint-plugin-import": "^2.32.0",
        "eslint-plugin-jsx-a11y": "^6.10.0",
        "eslint-plugin-react": "^7.37.0",
        "eslint-plugin-react-hooks": "^7.1.0",
        "globals": "16.4.0",
        "typescript-eslint": "^8.56.0"
      },
      "peerDependencies": {
        "eslint": ">=9.0.0",
        "typescript": ">=4.8.4 <6.1.0"
      },
      "peerDependenciesMeta": {
        "typescript": {
          "optional": true
        }
      }
    },
    "node_modules/eslint-config-next/node_modules/globals": {
      "version": "16.4.0",
      "resolved": "https://registry.npmjs.org/globals/-/globals-16.4.0.tgz",
      "integrity": "sha512-ob/2LcVVaVGCYN+r14cnwnoDPUufjiYgSqRhiFD0Q1iI4Odora5RE8Iv1D24hAz5oMophRGkGz+yuvQmmUMnMw==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=18"
      },
      "funding": {
        "url": "https://github.com/sponsors/sindresorhus"
      }
    },
    "node_modules/eslint-import-resolver-node": {
      "version": "0.3.10",
      "resolved": "https://registry.npmjs.org/eslint-import-resolver-node/-/eslint-import-resolver-node-0.3.10.tgz",
      "integrity": "sha512-tRrKqFyCaKict5hOd244sL6EQFNycnMQnBe+j8uqGNXYzsImGbGUU4ibtoaBmv5FLwJwcFJNeg1GeVjQfbMrDQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "debug": "^3.2.7",
        "is-core-module": "^2.16.1",
        "resolve": "^2.0.0-next.6"
      }
    },
    "node_modules/eslint-import-resolver-node/node_modules/debug": {
      "version": "3.2.7",
      "resolved": "https://registry.npmjs.org/debug/-/debug-3.2.7.tgz",
      "integrity": "sha512-CFjzYYAi4ThfiQvizrFQevTTXHtnCqWfe7x1AhgEscTz6ZbLbfoLRLPugTQyBth6f8ZERVUSyWHFD/7Wu4t1XQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "ms": "^2.1.1"
      }
    },
    "node_modules/eslint-import-resolver-typescript": {
      "version": "3.10.1",
      "resolved": "https://registry.npmjs.org/eslint-import-resolver-typescript/-/eslint-import-resolver-typescript-3.10.1.tgz",
      "integrity": "sha512-A1rHYb06zjMGAxdLSkN2fXPBwuSaQ0iO5M/hdyS0Ajj1VBaRp0sPD3dn1FhME3c/JluGFbwSxyCfqdSbtQLAHQ==",
      "dev": true,
      "license": "ISC",
      "dependencies": {
        "@nolyfill/is-core-module": "1.0.39",
        "debug": "^4.4.0",
        "get-tsconfig": "^4.10.0",
        "is-bun-module": "^2.0.0",
        "stable-hash": "^0.0.5",
        "tinyglobby": "^0.2.13",
        "unrs-resolver": "^1.6.2"
      },
      "engines": {
        "node": "^14.18.0 || >=16.0.0"
      },
      "funding": {
        "url": "https://opencollective.com/eslint-import-resolver-typescript"
      },
      "peerDependencies": {
        "eslint": "*",
        "eslint-plugin-import": "*",
        "eslint-plugin-import-x": "*"
      },
      "peerDependenciesMeta": {
        "eslint-plugin-import": {
          "optional": true
        },
        "eslint-plugin-import-x": {
          "optional": true
        }
      }
    },
    "node_modules/eslint-module-utils": {
      "version": "2.14.0",
      "resolved": "https://registry.npmjs.org/eslint-module-utils/-/eslint-module-utils-2.14.0.tgz",
      "integrity": "sha512-W2WCRZ9Dqntd+2u8jJcVMV2PKulc6RdLgUUoh/yQr3uB6lo/ZOeGx11sv60/8S4QFFKNslAlWhr9u0Ef7ZW6Ig==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "debug": "^3.2.7"
      },
      "engines": {
        "node": ">=4"
      },
      "peerDependenciesMeta": {
        "eslint": {
          "optional": true
        }
      }
    },
    "node_modules/eslint-module-utils/node_modules/debug": {
      "version": "3.2.7",
      "resolved": "https://registry.npmjs.org/debug/-/debug-3.2.7.tgz",
      "integrity": "sha512-CFjzYYAi4ThfiQvizrFQevTTXHtnCqWfe7x1AhgEscTz6ZbLbfoLRLPugTQyBth6f8ZERVUSyWHFD/7Wu4t1XQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "ms": "^2.1.1"
      }
    },
    "node_modules/eslint-plugin-import": {
      "version": "2.32.0",
      "resolved": "https://registry.npmjs.org/eslint-plugin-import/-/eslint-plugin-import-2.32.0.tgz",
      "integrity": "sha512-whOE1HFo/qJDyX4SnXzP4N6zOWn79WhnCUY/iDR0mPfQZO8wcYE4JClzI2oZrhBnnMUCBCHZhO6VQyoBU95mZA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@rtsao/scc": "^1.1.0",
        "array-includes": "^3.1.9",
        "array.prototype.findlastindex": "^1.2.6",
        "array.prototype.flat": "^1.3.3",
        "array.prototype.flatmap": "^1.3.3",
        "debug": "^3.2.7",
        "doctrine": "^2.1.0",
        "eslint-import-resolver-node": "^0.3.9",
        "eslint-module-utils": "^2.12.1",
        "hasown": "^2.0.2",
        "is-core-module": "^2.16.1",
        "is-glob": "^4.0.3",
        "minimatch": "^3.1.2",
        "object.fromentries": "^2.0.8",
        "object.groupby": "^1.0.3",
        "object.values": "^1.2.1",
        "semver": "^6.3.1",
        "string.prototype.trimend": "^1.0.9",
        "tsconfig-paths": "^3.15.0"
      },
      "engines": {
        "node": ">=4"
      },
      "peerDependencies": {
        "eslint": "^2 || ^3 || ^4 || ^5 || ^6 || ^7.2.0 || ^8 || ^9"
      }
    },
    "node_modules/eslint-plugin-import/node_modules/debug": {
      "version": "3.2.7",
      "resolved": "https://registry.npmjs.org/debug/-/debug-3.2.7.tgz",
      "integrity": "sha512-CFjzYYAi4ThfiQvizrFQevTTXHtnCqWfe7x1AhgEscTz6ZbLbfoLRLPugTQyBth6f8ZERVUSyWHFD/7Wu4t1XQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "ms": "^2.1.1"
      }
    },
    "node_modules/eslint-plugin-jsx-a11y": {
      "version": "6.10.2",
      "resolved": "https://registry.npmjs.org/eslint-plugin-jsx-a11y/-/eslint-plugin-jsx-a11y-6.10.2.tgz",
      "integrity": "sha512-scB3nz4WmG75pV8+3eRUQOHZlNSUhFNq37xnpgRkCCELU3XMvXAxLk1eqWWyE22Ki4Q01Fnsw9BA3cJHDPgn2Q==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "aria-query": "^5.3.2",
        "array-includes": "^3.1.8",
        "array.prototype.flatmap": "^1.3.2",
        "ast-types-flow": "^0.0.8",
        "axe-core": "^4.10.0",
        "axobject-query": "^4.1.0",
        "damerau-levenshtein": "^1.0.8",
        "emoji-regex": "^9.2.2",
        "hasown": "^2.0.2",
        "jsx-ast-utils": "^3.3.5",
        "language-tags": "^1.0.9",
        "minimatch": "^3.1.2",
        "object.fromentries": "^2.0.8",
        "safe-regex-test": "^1.0.3",
        "string.prototype.includes": "^2.0.1"
      },
      "engines": {
        "node": ">=4.0"
      },
      "peerDependencies": {
        "eslint": "^3 || ^4 || ^5 || ^6 || ^7 || ^8 || ^9"
      }
    },
    "node_modules/eslint-plugin-jsx-a11y/node_modules/aria-query": {
      "version": "5.3.2",
      "resolved": "https://registry.npmjs.org/aria-query/-/aria-query-5.3.2.tgz",
      "integrity": "sha512-COROpnaoap1E2F000S62r6A60uHZnmlvomhfyT2DlTcrY1OrBKn2UhH7qn5wTC9zMvD0AY7csdPSNwKP+7WiQw==",
      "dev": true,
      "license": "Apache-2.0",
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/eslint-plugin-react": {
      "version": "7.37.5",
      "resolved": "https://registry.npmjs.org/eslint-plugin-react/-/eslint-plugin-react-7.37.5.tgz",
      "integrity": "sha512-Qteup0SqU15kdocexFNAJMvCJEfa2xUKNV4CC1xsVMrIIqEy3SQ/rqyxCWNzfrd3/ldy6HMlD2e0JDVpDg2qIA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "array-includes": "^3.1.8",
        "array.prototype.findlast": "^1.2.5",
        "array.prototype.flatmap": "^1.3.3",
        "array.prototype.tosorted": "^1.1.4",
        "doctrine": "^2.1.0",
        "es-iterator-helpers": "^1.2.1",
        "estraverse": "^5.3.0",
        "hasown": "^2.0.2",
        "jsx-ast-utils": "^2.4.1 || ^3.0.0",
        "minimatch": "^3.1.2",
        "object.entries": "^1.1.9",
        "object.fromentries": "^2.0.8",
        "object.values": "^1.2.1",
        "prop-types": "^15.8.1",
        "resolve": "^2.0.0-next.5",
        "semver": "^6.3.1",
        "string.prototype.matchall": "^4.0.12",
        "string.prototype.repeat": "^1.0.0"
      },
      "engines": {
        "node": ">=4"
      },
      "peerDependencies": {
        "eslint": "^3 || ^4 || ^5 || ^6 || ^7 || ^8 || ^9.7"
      }
    },
    "node_modules/eslint-plugin-react-hooks": {
      "version": "7.1.1",
      "resolved": "https://registry.npmjs.org/eslint-plugin-react-hooks/-/eslint-plugin-react-hooks-7.1.1.tgz",
      "integrity": "sha512-f2I7Gw6JbvCexzIInuSbZpfdQ44D7iqdWX01FKLvrPgqxoE7oMj8clOfto8U6vYiz4yd5oKu39rRSVOe1zRu0g==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@babel/core": "^7.24.4",
        "@babel/parser": "^7.24.4",
        "hermes-parser": "^0.25.1",
        "zod": "^3.25.0 || ^4.0.0",
        "zod-validation-error": "^3.5.0 || ^4.0.0"
      },
      "engines": {
        "node": ">=18"
      },
      "peerDependencies": {
        "eslint": "^3.0.0 || ^4.0.0 || ^5.0.0 || ^6.0.0 || ^7.0.0 || ^8.0.0-0 || ^9.0.0 || ^10.0.0"
      }
    },
    "node_modules/eslint-scope": {
      "version": "8.4.0",
      "resolved": "https://registry.npmjs.org/eslint-scope/-/eslint-scope-8.4.0.tgz",
      "integrity": "sha512-sNXOfKCn74rt8RICKMvJS7XKV/Xk9kA7DyJr8mJik3S7Cwgy3qlkkmyS2uQB3jiJg6VNdZd/pDBJu0nvG2NlTg==",
      "dev": true,
      "license": "BSD-2-Clause",
      "dependencies": {
        "esrecurse": "^4.3.0",
        "estraverse": "^5.2.0"
      },
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      },
      "funding": {
        "url": "https://opencollective.com/eslint"
      }
    },
    "node_modules/eslint-visitor-keys": {
      "version": "4.2.1",
      "resolved": "https://registry.npmjs.org/eslint-visitor-keys/-/eslint-visitor-keys-4.2.1.tgz",
      "integrity": "sha512-Uhdk5sfqcee/9H/rCOJikYz67o0a2Tw2hGRPOG2Y1R2dg7brRe1uG0yaNQDHu+TO/uQPF/5eCapvYSmHUjt7JQ==",
      "dev": true,
      "license": "Apache-2.0",
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      },
      "funding": {
        "url": "https://opencollective.com/eslint"
      }
    },
    "node_modules/espree": {
      "version": "10.4.0",
      "resolved": "https://registry.npmjs.org/espree/-/espree-10.4.0.tgz",
      "integrity": "sha512-j6PAQ2uUr79PZhBjP5C5fhl8e39FmRnOjsD5lGnWrFU8i2G776tBK7+nP8KuQUTTyAZUwfQqXAgrVH5MbH9CYQ==",
      "dev": true,
      "license": "BSD-2-Clause",
      "dependencies": {
        "acorn": "^8.15.0",
        "acorn-jsx": "^5.3.2",
        "eslint-visitor-keys": "^4.2.1"
      },
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      },
      "funding": {
        "url": "https://opencollective.com/eslint"
      }
    },
    "node_modules/esquery": {
      "version": "1.7.0",
      "resolved": "https://registry.npmjs.org/esquery/-/esquery-1.7.0.tgz",
      "integrity": "sha512-Ap6G0WQwcU/LHsvLwON1fAQX9Zp0A2Y6Y/cJBl9r/JbW90Zyg4/zbG6zzKa2OTALELarYHmKu0GhpM5EO+7T0g==",
      "dev": true,
      "license": "BSD-3-Clause",
      "dependencies": {
        "estraverse": "^5.1.0"
      },
      "engines": {
        "node": ">=0.10"
      }
    },
    "node_modules/esrecurse": {
      "version": "4.3.0",
      "resolved": "https://registry.npmjs.org/esrecurse/-/esrecurse-4.3.0.tgz",
      "integrity": "sha512-KmfKL3b6G+RXvP8N1vr3Tq1kL/oCFgn2NYXEtqP8/L3pKapUA4G8cFVaoF3SU323CD4XypR/ffioHmkti6/Tag==",
      "dev": true,
      "license": "BSD-2-Clause",
      "dependencies": {
        "estraverse": "^5.2.0"
      },
      "engines": {
        "node": ">=4.0"
      }
    },
    "node_modules/estraverse": {
      "version": "5.3.0",
      "resolved": "https://registry.npmjs.org/estraverse/-/estraverse-5.3.0.tgz",
      "integrity": "sha512-MMdARuVEQziNTeJD8DgMqmhwR11BRQ/cBP+pLtYdSTnf3MIO8fFeiINEbX36ZdNlfU/7A9f3gUw49B3oQsvwBA==",
      "dev": true,
      "license": "BSD-2-Clause",
      "engines": {
        "node": ">=4.0"
      }
    },
    "node_modules/estree-walker": {
      "version": "3.0.3",
      "resolved": "https://registry.npmjs.org/estree-walker/-/estree-walker-3.0.3.tgz",
      "integrity": "sha512-7RUKfXgSMMkzt6ZuXmqapOurLGPPfgj6l9uRZ7lRGolvk0y2yocc35LdcxKC5PQZdn2DMqioAQ2NoWcrTKmm6g==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@types/estree": "^1.0.0"
      }
    },
    "node_modules/esutils": {
      "version": "2.0.3",
      "resolved": "https://registry.npmjs.org/esutils/-/esutils-2.0.3.tgz",
      "integrity": "sha512-kVscqXk4OCp68SZ0dkgEKVi6/8ij300KBWTJq32P/dYeWTSwK41WyTxalN1eRmA5Z9UU/LX9D7FWSmV9SAYx6g==",
      "dev": true,
      "license": "BSD-2-Clause",
      "engines": {
        "node": ">=0.10.0"
      }
    },
    "node_modules/expect-type": {
      "version": "1.4.0",
      "resolved": "https://registry.npmjs.org/expect-type/-/expect-type-1.4.0.tgz",
      "integrity": "sha512-KfYbmpRm0VbLjEvVa9yGwCi9GI34xvi7A/HXYWQO65CSD2u3MczUJSuwXKFIxlGsgBQizV9q5J9NHj4VG0n+pA==",
      "dev": true,
      "license": "Apache-2.0",
      "engines": {
        "node": ">=12.0.0"
      }
    },
    "node_modules/fast-deep-equal": {
      "version": "3.1.5",
      "resolved": "https://registry.npmjs.org/fast-deep-equal/-/fast-deep-equal-3.1.5.tgz",
      "integrity": "sha512-FtbypQDYF6ec2oKHa0VSv9i/6OLyorn5YhL0q72e4VVu8Inec6UaCbRBhvEVluXXr6JO3Y/612ajh9VnS1N2wQ==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/fast-glob": {
      "version": "3.3.1",
      "resolved": "https://registry.npmjs.org/fast-glob/-/fast-glob-3.3.1.tgz",
      "integrity": "sha512-kNFPyjhh5cKjrUltxs+wFx+ZkbRaxxmZ+X0ZU31SOsxCEtP9VPgtq2teZw1DebupL5GmDaNQ6yKMMVcM41iqDg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@nodelib/fs.stat": "^2.0.2",
        "@nodelib/fs.walk": "^1.2.3",
        "glob-parent": "^5.1.2",
        "merge2": "^1.3.0",
        "micromatch": "^4.0.4"
      },
      "engines": {
        "node": ">=8.6.0"
      }
    },
    "node_modules/fast-glob/node_modules/glob-parent": {
      "version": "5.1.2",
      "resolved": "https://registry.npmjs.org/glob-parent/-/glob-parent-5.1.2.tgz",
      "integrity": "sha512-AOIgSQCepiJYwP3ARnGx+5VnTu2HBYdzbGP45eLw1vr3zB3vZLeyed1sC9hnbcOc9/SrMyM5RPQrkGz4aS9Zow==",
      "dev": true,
      "license": "ISC",
      "dependencies": {
        "is-glob": "^4.0.1"
      },
      "engines": {
        "node": ">= 6"
      }
    },
    "node_modules/fast-json-stable-stringify": {
      "version": "2.1.0",
      "resolved": "https://registry.npmjs.org/fast-json-stable-stringify/-/fast-json-stable-stringify-2.1.0.tgz",
      "integrity": "sha512-lhd/wF+Lk98HZoTCtlVraHtfh5XYijIjalXck7saUtuanSDyLMxnHhSXEDJqHxD7msR8D0uCmqlkwjCV8xvwHw==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/fast-levenshtein": {
      "version": "2.0.6",
      "resolved": "https://registry.npmjs.org/fast-levenshtein/-/fast-levenshtein-2.0.6.tgz",
      "integrity": "sha512-DCXu6Ifhqcks7TZKY3Hxp3y6qphY5SJZmrWMDrKcERSOXWQdMhU9Ig/PYrzyw/ul9jOIyh0N4M0tbC5hodg8dw==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/fastq": {
      "version": "1.20.5",
      "resolved": "https://registry.npmjs.org/fastq/-/fastq-1.20.5.tgz",
      "integrity": "sha512-+dv5giXJKX0KDuv811PTv40wzmuwvan6gane0VJdtiThfHRFUzPIKp+Q9e1kT/oanUDCgj7ppIp8X2E2JWt8KQ==",
      "dev": true,
      "license": "ISC",
      "dependencies": {
        "reusify": "^1.0.4"
      }
    },
    "node_modules/file-entry-cache": {
      "version": "8.0.0",
      "resolved": "https://registry.npmjs.org/file-entry-cache/-/file-entry-cache-8.0.0.tgz",
      "integrity": "sha512-XXTUwCvisa5oacNGRP9SfNtYBNAMi+RPwBFmblZEF7N7swHYQS6/Zfk7SRwx4D5j3CH211YNRco1DEMNVfZCnQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "flat-cache": "^4.0.0"
      },
      "engines": {
        "node": ">=16.0.0"
      }
    },
    "node_modules/fill-range": {
      "version": "7.1.1",
      "resolved": "https://registry.npmjs.org/fill-range/-/fill-range-7.1.1.tgz",
      "integrity": "sha512-YsGpe3WHLK8ZYi4tWDg2Jy3ebRz2rXowDxnld4bkQB00cc/1Zw9AWnC0i9ztDJitivtQvaI9KaLyKrc+hBW0yg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "to-regex-range": "^5.0.1"
      },
      "engines": {
        "node": ">=8"
      }
    },
    "node_modules/find-up": {
      "version": "5.0.0",
      "resolved": "https://registry.npmjs.org/find-up/-/find-up-5.0.0.tgz",
      "integrity": "sha512-78/PXT1wlLLDgTzDs7sjq9hzz0vXD+zn+7wypEe4fXQxCmdmqfGsEPQxmiCSQI3ajFV91bVSsvNtrJRiW6nGng==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "locate-path": "^6.0.0",
        "path-exists": "^4.0.0"
      },
      "engines": {
        "node": ">=10"
      },
      "funding": {
        "url": "https://github.com/sponsors/sindresorhus"
      }
    },
    "node_modules/flat-cache": {
      "version": "4.0.1",
      "resolved": "https://registry.npmjs.org/flat-cache/-/flat-cache-4.0.1.tgz",
      "integrity": "sha512-f7ccFPK3SXFHpx15UIGyRJ/FJQctuKZ0zVuN3frBo4HnK3cay9VEW0R6yPYFHC0AgqhukPzKjq22t5DmAyqGyw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "flatted": "^3.2.9",
        "keyv": "^4.5.4"
      },
      "engines": {
        "node": ">=16"
      }
    },
    "node_modules/flatted": {
      "version": "3.6.1",
      "resolved": "https://registry.npmjs.org/flatted/-/flatted-3.6.1.tgz",
      "integrity": "sha512-y+dSAAo8rcx1/R6Z3XbZkNN2bou7nx+EhemVqSpklBZdLCxJbtCG4WnuGXrDanpFht8umbN0+4BLlf8wtDoLhg==",
      "dev": true,
      "license": "ISC"
    },
    "node_modules/for-each": {
      "version": "0.3.5",
      "resolved": "https://registry.npmjs.org/for-each/-/for-each-0.3.5.tgz",
      "integrity": "sha512-dKx12eRCVIzqCxFGplyFKJMPvLEWgmNtUrpTiJIR5u97zEhRG8ySrtboPHZXx7daLxQVrl643cTzbab2tkQjxg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "is-callable": "^1.2.7"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/fsevents": {
      "version": "2.3.3",
      "resolved": "https://registry.npmjs.org/fsevents/-/fsevents-2.3.3.tgz",
      "integrity": "sha512-5xoDfX+fL7faATnagmWPpbFtwh/R77WmMMqqHGS65C3vvB0YHrgF+B1YmZ3441tMj5n63k0212XNoJwzlhffQw==",
      "dev": true,
      "hasInstallScript": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "darwin"
      ],
      "engines": {
        "node": "^8.16.0 || ^10.6.0 || >=11.0.0"
      }
    },
    "node_modules/function-bind": {
      "version": "1.1.2",
      "resolved": "https://registry.npmjs.org/function-bind/-/function-bind-1.1.2.tgz",
      "integrity": "sha512-7XHNxH7qX9xG5mIwxkhumTox/MIRNcOgDrxWsMt2pAr23WHp6MrRlN7FBSFpCpr+oVO0F744iUgR82nJMfG2SA==",
      "dev": true,
      "license": "MIT",
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/function.prototype.name": {
      "version": "1.2.0",
      "resolved": "https://registry.npmjs.org/function.prototype.name/-/function.prototype.name-1.2.0.tgz",
      "integrity": "sha512-jObKIik1P2QjPHP5nz5BaOtUlfgS0fWo8IUByNXkM+o+02sJOi94em77GwJKQSJ3gfPHdgzLNrHc1uokV4P/ew==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.9",
        "call-bound": "^1.0.4",
        "es-define-property": "^1.0.1",
        "es-errors": "^1.3.0",
        "functions-have-names": "^1.2.3",
        "has-property-descriptors": "^1.0.2",
        "hasown": "^2.0.4",
        "is-callable": "^1.2.7",
        "is-document.all": "^1.0.0"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/functions-have-names": {
      "version": "1.2.3",
      "resolved": "https://registry.npmjs.org/functions-have-names/-/functions-have-names-1.2.3.tgz",
      "integrity": "sha512-xckBUXyTIqT97tq2x2AMb+g163b5JFysYk0x4qxNFwbfQkmNZoiRHb6sPzI9/QV33WeuvVYBUIiD4NzNIyqaRQ==",
      "dev": true,
      "license": "MIT",
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/generator-function": {
      "version": "2.0.1",
      "resolved": "https://registry.npmjs.org/generator-function/-/generator-function-2.0.1.tgz",
      "integrity": "sha512-SFdFmIJi+ybC0vjlHN0ZGVGHc3lgE0DxPAT0djjVg+kjOnSqclqmj0KQ7ykTOLP6YxoqOvuAODGdcHJn+43q3g==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/gensync": {
      "version": "1.0.0-beta.2",
      "resolved": "https://registry.npmjs.org/gensync/-/gensync-1.0.0-beta.2.tgz",
      "integrity": "sha512-3hN7NaskYvMDLQY55gnW3NQ+mesEAepTqlg+VEbj7zzqEMBVNhzcGYYeqFo/TlYz6eQiFcp1HcsCZO+nGgS8zg==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=6.9.0"
      }
    },
    "node_modules/get-intrinsic": {
      "version": "1.3.0",
      "resolved": "https://registry.npmjs.org/get-intrinsic/-/get-intrinsic-1.3.0.tgz",
      "integrity": "sha512-9fSjSaos/fRIVIp+xSJlE6lfwhES7LNtKaCBIamHsjr2na1BiABJPo0mOjjz8GJDURarmCPGqaiVg5mfjb98CQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind-apply-helpers": "^1.0.2",
        "es-define-property": "^1.0.1",
        "es-errors": "^1.3.0",
        "es-object-atoms": "^1.1.1",
        "function-bind": "^1.1.2",
        "get-proto": "^1.0.1",
        "gopd": "^1.2.0",
        "has-symbols": "^1.1.0",
        "hasown": "^2.0.2",
        "math-intrinsics": "^1.1.0"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/get-proto": {
      "version": "1.0.1",
      "resolved": "https://registry.npmjs.org/get-proto/-/get-proto-1.0.1.tgz",
      "integrity": "sha512-sTSfBjoXBp89JvIKIefqw7U2CCebsc74kiY6awiGogKtoSGbgjYE/G/+l9sF3MWFPNc9IcoOC4ODfKHfxFmp0g==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "dunder-proto": "^1.0.1",
        "es-object-atoms": "^1.0.0"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/get-symbol-description": {
      "version": "1.1.0",
      "resolved": "https://registry.npmjs.org/get-symbol-description/-/get-symbol-description-1.1.0.tgz",
      "integrity": "sha512-w9UMqWwJxHNOvoNzSJ2oPF5wvYcvP7jUvYzhp67yEhTi17ZDBBC1z9pTdGuzjD+EFIqLSYRweZjqfiPzQ06Ebg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.3",
        "es-errors": "^1.3.0",
        "get-intrinsic": "^1.2.6"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/get-tsconfig": {
      "version": "4.14.8",
      "resolved": "https://registry.npmjs.org/get-tsconfig/-/get-tsconfig-4.14.8.tgz",
      "integrity": "sha512-aqQA2jGYL4N1yJe7hVWK/XqClvOfnRf5xfUU/cvML3TSVv57LBHrpJmFjnH/6WjNYY8K94nwD51VdtpSmIAfLg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "resolve-pkg-maps": "^1.0.0"
      },
      "funding": {
        "url": "https://github.com/privatenumber/get-tsconfig?sponsor=1"
      }
    },
    "node_modules/glob-parent": {
      "version": "6.0.2",
      "resolved": "https://registry.npmjs.org/glob-parent/-/glob-parent-6.0.2.tgz",
      "integrity": "sha512-XxwI8EOhVQgWp6iDL+3b0r86f4d6AX6zSU55HfB4ydCEuXLXc5FcYeOu+nnGftS4TEju/11rt4KJPTMgbfmv4A==",
      "dev": true,
      "license": "ISC",
      "dependencies": {
        "is-glob": "^4.0.3"
      },
      "engines": {
        "node": ">=10.13.0"
      }
    },
    "node_modules/globals": {
      "version": "14.0.0",
      "resolved": "https://registry.npmjs.org/globals/-/globals-14.0.0.tgz",
      "integrity": "sha512-oahGvuMGQlPw/ivIYBjVSrWAfWLBeku5tpPE2fOPLi+WHffIWbuh2tCjhyQhTBPMf5E9jDEH4FOmTYgYwbKwtQ==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=18"
      },
      "funding": {
        "url": "https://github.com/sponsors/sindresorhus"
      }
    },
    "node_modules/globalthis": {
      "version": "1.0.4",
      "resolved": "https://registry.npmjs.org/globalthis/-/globalthis-1.0.4.tgz",
      "integrity": "sha512-DpLKbNU4WylpxJykQujfCcwYWiV/Jhm50Goo0wrVILAv5jOr9d+H+UR3PhSCD2rCCEIg0uc+G+muBTwD54JhDQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "define-properties": "^1.2.1",
        "gopd": "^1.0.1"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/gopd": {
      "version": "1.2.0",
      "resolved": "https://registry.npmjs.org/gopd/-/gopd-1.2.0.tgz",
      "integrity": "sha512-ZUKRh6/kUFoAiTAtTYPZJ3hw9wNxx+BIBOijnlG9PnrJsCcSjs1wyyD6vJpaYtgnzDrKYRSqf3OO6Rfa93xsRg==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/graceful-fs": {
      "version": "4.2.12",
      "resolved": "https://registry.npmjs.org/graceful-fs/-/graceful-fs-4.2.12.tgz",
      "integrity": "sha512-iuyGF2E4oafQfPsRrG2wtY2ILupMhvtdrhzrxB+0VcjsPpSPttpfYdjnGFGsTi5MaJFjI1jOKHPQ6UTbTj9TAw==",
      "dev": true,
      "license": "BlueOak-1.0.0"
    },
    "node_modules/has-bigints": {
      "version": "1.1.0",
      "resolved": "https://registry.npmjs.org/has-bigints/-/has-bigints-1.1.0.tgz",
      "integrity": "sha512-R3pbpkcIqv2Pm3dUwgjclDRVmWpTJW2DcMzcIhEXEx1oh/CEMObMm3KLmRJOdvhM7o4uQBnwr8pzRK2sJWIqfg==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/has-flag": {
      "version": "4.0.0",
      "resolved": "https://registry.npmjs.org/has-flag/-/has-flag-4.0.0.tgz",
      "integrity": "sha512-EykJT/Q1KjTWctppgIAgfSO0tKVuZUjhgMr17kqTumMl6Afv3EISleU7qZUzoXDFTAHTDC4NOoG/ZxU3EvlMPQ==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=8"
      }
    },
    "node_modules/has-property-descriptors": {
      "version": "1.0.2",
      "resolved": "https://registry.npmjs.org/has-property-descriptors/-/has-property-descriptors-1.0.2.tgz",
      "integrity": "sha512-55JNKuIW+vq4Ke1BjOTjM2YctQIvCT7GFzHwmfZPGo5wnrgkid0YQtnAleFSqumZm4az3n2BS+erby5ipJdgrg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "es-define-property": "^1.0.0"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/has-proto": {
      "version": "1.2.0",
      "resolved": "https://registry.npmjs.org/has-proto/-/has-proto-1.2.0.tgz",
      "integrity": "sha512-KIL7eQPfHQRC8+XluaIw7BHUwwqL19bQn4hzNgdr+1wXoU0KKj6rufu47lhY7KbJR2C6T6+PfyN0Ea7wkSS+qQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "dunder-proto": "^1.0.0"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/has-symbols": {
      "version": "1.1.0",
      "resolved": "https://registry.npmjs.org/has-symbols/-/has-symbols-1.1.0.tgz",
      "integrity": "sha512-1cDNdwJ2Jaohmb3sg4OmKaMBwuC48sYni5HUw2DvsC8LjGTLK9h+eb1X6RyuOHe4hT0ULCW68iomhjUoKUqlPQ==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/has-tostringtag": {
      "version": "1.0.2",
      "resolved": "https://registry.npmjs.org/has-tostringtag/-/has-tostringtag-1.0.2.tgz",
      "integrity": "sha512-NqADB8VjPFLM2V0VvHUewwwsw0ZWBaIdgo+ieHtK3hasLz4qeCRjYcqfB6AQrBggRKppKF8L52/VqdVsO47Dlw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "has-symbols": "^1.0.3"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/hasown": {
      "version": "2.0.4",
      "resolved": "https://registry.npmjs.org/hasown/-/hasown-2.0.4.tgz",
      "integrity": "sha512-T2UbfbBEF32wiepXIsMlTW9+dDYC6wMh/t/vYA4tuOMKqWz/n3vr1NFSxQiyP+zk2mXsoMA/i/7qV6LKut1t1A==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "function-bind": "^1.1.2"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/hermes-estree": {
      "version": "0.25.1",
      "resolved": "https://registry.npmjs.org/hermes-estree/-/hermes-estree-0.25.1.tgz",
      "integrity": "sha512-0wUoCcLp+5Ev5pDW2OriHC2MJCbwLwuRx+gAqMTOkGKJJiBCLjtrvy4PWUGn6MIVefecRpzoOZ/UV6iGdOr+Cw==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/hermes-parser": {
      "version": "0.25.1",
      "resolved": "https://registry.npmjs.org/hermes-parser/-/hermes-parser-0.25.1.tgz",
      "integrity": "sha512-6pEjquH3rqaI6cYAXYPcz9MS4rY6R4ngRgrgfDshRptUZIc3lw0MCIJIGDj9++mfySOuPTHB4nrSW99BCvOPIA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "hermes-estree": "0.25.1"
      }
    },
    "node_modules/html-encoding-sniffer": {
      "version": "7.0.0",
      "resolved": "https://registry.npmjs.org/html-encoding-sniffer/-/html-encoding-sniffer-7.0.0.tgz",
      "integrity": "sha512-UikN5yr7xsCDAq87Or5or0PAlD3HJJOKVzM05az588WnpDJ4Ux7a2A53Qi6gofGg2/EtvF/H4hCi/TXfCW4Y6w==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@exodus/bytes": "^1.15.1"
      },
      "engines": {
        "node": "^22.13.0 || >=24.0.0"
      }
    },
    "node_modules/ignore": {
      "version": "5.3.2",
      "resolved": "https://registry.npmjs.org/ignore/-/ignore-5.3.2.tgz",
      "integrity": "sha512-hsBTNUqQTDwkWtcdYI2i06Y/nUBEsNEDJKjWdigLvegy8kDuJAS8uRlpkkcQpyEXL0Z/pjDy5HBmMjRCJ2gq+g==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 4"
      }
    },
    "node_modules/import-fresh": {
      "version": "3.3.1",
      "resolved": "https://registry.npmjs.org/import-fresh/-/import-fresh-3.3.1.tgz",
      "integrity": "sha512-TR3KfrTZTYLPB6jUjfx6MF9WcWrHL9su5TObK4ZkYgBdWKPOFoSoQIdEuTuR82pmtxH2spWG9h6etwfr1pLBqQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "parent-module": "^1.0.0",
        "resolve-from": "^4.0.0"
      },
      "engines": {
        "node": ">=6"
      },
      "funding": {
        "url": "https://github.com/sponsors/sindresorhus"
      }
    },
    "node_modules/imurmurhash": {
      "version": "0.1.4",
      "resolved": "https://registry.npmjs.org/imurmurhash/-/imurmurhash-0.1.4.tgz",
      "integrity": "sha512-JmXMZ6wuvDmLiHEml9ykzqO6lwFbof0GG4IkcGaENdCRDDmMVnny7s5HsIgHCbaq0w2MyPhDqkhTUgS2LU2PHA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=0.8.19"
      }
    },
    "node_modules/internal-slot": {
      "version": "1.1.0",
      "resolved": "https://registry.npmjs.org/internal-slot/-/internal-slot-1.1.0.tgz",
      "integrity": "sha512-4gd7VpWNQNB4UKKCFFVcp1AVv+FMOgs9NKzjHKusc8jTMhd5eL1NqQqOpE0KzMds804/yHlglp3uxgluOqAPLw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "es-errors": "^1.3.0",
        "hasown": "^2.0.2",
        "side-channel": "^1.1.0"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/is-alphabetical": {
      "version": "2.0.1",
      "resolved": "https://registry.npmjs.org/is-alphabetical/-/is-alphabetical-2.0.1.tgz",
      "integrity": "sha512-FWyyY60MeTNyeSRpkM2Iry0G9hpr7/9kD40mD/cGQEuilcZYS4okz8SN2Q6rLCJ8gbCt6fN+rC+6tMGS99LaxQ==",
      "dev": true,
      "license": "MIT",
      "funding": {
        "type": "github",
        "url": "https://github.com/sponsors/wooorm"
      }
    },
    "node_modules/is-alphanumerical": {
      "version": "2.0.1",
      "resolved": "https://registry.npmjs.org/is-alphanumerical/-/is-alphanumerical-2.0.1.tgz",
      "integrity": "sha512-hmbYhX/9MUMF5uh7tOXyK/n0ZvWpad5caBA17GsC6vyuCqaWliRG5K1qS9inmUhEMaOBIW7/whAnSwveW/LtZw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "is-alphabetical": "^2.0.0",
        "is-decimal": "^2.0.0"
      },
      "funding": {
        "type": "github",
        "url": "https://github.com/sponsors/wooorm"
      }
    },
    "node_modules/is-array-buffer": {
      "version": "3.0.5",
      "resolved": "https://registry.npmjs.org/is-array-buffer/-/is-array-buffer-3.0.5.tgz",
      "integrity": "sha512-DDfANUiiG2wC1qawP66qlTugJeL5HyzMpfr8lLK+jMQirGzNod0B12cFB/9q838Ru27sBwfw78/rdoU7RERz6A==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.8",
        "call-bound": "^1.0.3",
        "get-intrinsic": "^1.2.6"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-async-function": {
      "version": "2.1.1",
      "resolved": "https://registry.npmjs.org/is-async-function/-/is-async-function-2.1.1.tgz",
      "integrity": "sha512-9dgM/cZBnNvjzaMYHVoxxfPj2QXt22Ev7SuuPrs+xav0ukGB0S6d4ydZdEiM48kLx5kDV+QBPrpVnFyefL8kkQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "async-function": "^1.0.0",
        "call-bound": "^1.0.3",
        "get-proto": "^1.0.1",
        "has-tostringtag": "^1.0.2",
        "safe-regex-test": "^1.1.0"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-bigint": {
      "version": "1.1.0",
      "resolved": "https://registry.npmjs.org/is-bigint/-/is-bigint-1.1.0.tgz",
      "integrity": "sha512-n4ZT37wG78iz03xPRKJrHTdZbe3IicyucEtdRsV5yglwc3GyUfbAfpSeD0FJ41NbUNSt5wbhqfp1fS+BgnvDFQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "has-bigints": "^1.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-boolean-object": {
      "version": "1.2.2",
      "resolved": "https://registry.npmjs.org/is-boolean-object/-/is-boolean-object-1.2.2.tgz",
      "integrity": "sha512-wa56o2/ElJMYqjCjGkXri7it5FbebW5usLw/nPmCMs5DeZ7eziSYZhSmPRn0txqeW4LnAmQQU7FgqLpsEFKM4A==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.3",
        "has-tostringtag": "^1.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-bun-module": {
      "version": "2.0.0",
      "resolved": "https://registry.npmjs.org/is-bun-module/-/is-bun-module-2.0.0.tgz",
      "integrity": "sha512-gNCGbnnnnFAUGKeZ9PdbyeGYJqewpmc2aKHUEMO5nQPWU9lOmv7jcmQIv+qHD8fXW6W7qfuCwX4rY9LNRjXrkQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "semver": "^7.7.1"
      }
    },
    "node_modules/is-bun-module/node_modules/semver": {
      "version": "7.8.6",
      "resolved": "https://registry.npmjs.org/semver/-/semver-7.8.6.tgz",
      "integrity": "sha512-9lpSSU4Mly3mrtruwLs1eLK6+gzbzqeBFwRNjIjE+9LuDpWdYctrQlQ3ej1Ilgi7gknpsTRnPoLP8DpCHqHIJw==",
      "dev": true,
      "license": "ISC",
      "bin": {
        "semver": "bin/semver.js"
      },
      "engines": {
        "node": ">=10"
      }
    },
    "node_modules/is-callable": {
      "version": "1.2.7",
      "resolved": "https://registry.npmjs.org/is-callable/-/is-callable-1.2.7.tgz",
      "integrity": "sha512-1BC0BVFhS/p0qtw6enp8e+8OD0UrK0oFLztSjNzhcKA3WDuJxxAPXzPuPtKkjEY9UUoEWlX/8fgKeu2S8i9JTA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-core-module": {
      "version": "2.19.0",
      "resolved": "https://registry.npmjs.org/is-core-module/-/is-core-module-2.19.0.tgz",
      "integrity": "sha512-9RFA8t3DI4yJRmG7MC+rbUmT7pRwW+YdIUdHqSmXgsjNdFNRqqWmlZm8iVxqL6SvuGXFK+MUhGZVPa68KUbZHw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "hasown": "^2.0.4"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-data-view": {
      "version": "1.0.3",
      "resolved": "https://registry.npmjs.org/is-data-view/-/is-data-view-1.0.3.tgz",
      "integrity": "sha512-S6GyzbMh57fT6hRt6C6E9mRQFkt5GFoXjHNb1ZjP07qkaj4QqFuvPtsMDLOy94KcbqlH44x7ikUEOXuRn+c3lQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.4",
        "get-intrinsic": "^1.3.0",
        "is-typed-array": "^1.1.15"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-date-object": {
      "version": "1.1.0",
      "resolved": "https://registry.npmjs.org/is-date-object/-/is-date-object-1.1.0.tgz",
      "integrity": "sha512-PwwhEakHVKTdRNVOw+/Gyh0+MzlCl4R6qKvkhuvLtPMggI1WAHt9sOwZxQLSGpUaDnrdyDsomoRgNnCfKNSXXg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.2",
        "has-tostringtag": "^1.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-decimal": {
      "version": "2.0.1",
      "resolved": "https://registry.npmjs.org/is-decimal/-/is-decimal-2.0.1.tgz",
      "integrity": "sha512-AAB9hiomQs5DXWcRB1rqsxGUstbRroFOPPVAomNk/3XHR5JyEZChOyTWe2oayKnsSsr/kcGqF+z6yuH6HHpN0A==",
      "dev": true,
      "license": "MIT",
      "funding": {
        "type": "github",
        "url": "https://github.com/sponsors/wooorm"
      }
    },
    "node_modules/is-document.all": {
      "version": "1.0.0",
      "resolved": "https://registry.npmjs.org/is-document.all/-/is-document.all-1.0.0.tgz",
      "integrity": "sha512-+XSoyS05OdBbhFuELhgTCpFNHkpBOJqtsZfUFFpe5QTw+9Sjbh8zitxhQkYAo6wV7e1Vb8cAPvpCk9jGam/82g==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.4"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-extglob": {
      "version": "2.1.1",
      "resolved": "https://registry.npmjs.org/is-extglob/-/is-extglob-2.1.1.tgz",
      "integrity": "sha512-SbKbANkN603Vi4jEZv49LeVJMn4yGwsbzZworEoyEiutsN3nJYdbO36zfhGJ6QEDpOZIFkDtnq5JRxmvl3jsoQ==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=0.10.0"
      }
    },
    "node_modules/is-finalizationregistry": {
      "version": "1.1.1",
      "resolved": "https://registry.npmjs.org/is-finalizationregistry/-/is-finalizationregistry-1.1.1.tgz",
      "integrity": "sha512-1pC6N8qWJbWoPtEjgcL2xyhQOP491EQjeUo3qTKcmV8YSDDJrOepfG8pcC7h/QgnQHYSv0mJ3Z/ZWxmatVrysg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.3"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-generator-function": {
      "version": "1.1.2",
      "resolved": "https://registry.npmjs.org/is-generator-function/-/is-generator-function-1.1.2.tgz",
      "integrity": "sha512-upqt1SkGkODW9tsGNG5mtXTXtECizwtS2kA161M+gJPc1xdb/Ax629af6YrTwcOeQHbewrPNlE5Dx7kzvXTizA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.4",
        "generator-function": "^2.0.0",
        "get-proto": "^1.0.1",
        "has-tostringtag": "^1.0.2",
        "safe-regex-test": "^1.1.0"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-glob": {
      "version": "4.0.3",
      "resolved": "https://registry.npmjs.org/is-glob/-/is-glob-4.0.3.tgz",
      "integrity": "sha512-xelSayHH36ZgE7ZWhli7pW34hNbNl8Ojv5KVmkJD4hBdD3th8Tfk9vYasLM+mXWOZhFkgZfxhLSnrwRr4elSSg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "is-extglob": "^2.1.1"
      },
      "engines": {
        "node": ">=0.10.0"
      }
    },
    "node_modules/is-map": {
      "version": "2.0.3",
      "resolved": "https://registry.npmjs.org/is-map/-/is-map-2.0.3.tgz",
      "integrity": "sha512-1Qed0/Hr2m+YqxnM09CjA2d/i6YZNfF6R2oRAOj36eUdS6qIV/huPJNSEpKbupewFs+ZsJlxsjjPbc0/afW6Lw==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-negative-zero": {
      "version": "2.0.3",
      "resolved": "https://registry.npmjs.org/is-negative-zero/-/is-negative-zero-2.0.3.tgz",
      "integrity": "sha512-5KoIu2Ngpyek75jXodFvnafB6DJgr3u8uuK0LEZJjrU19DrMD3EVERaR8sjz8CCGgpZvxPl9SuE1GMVPFHx1mw==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-number": {
      "version": "7.0.0",
      "resolved": "https://registry.npmjs.org/is-number/-/is-number-7.0.0.tgz",
      "integrity": "sha512-41Cifkg6e8TylSpdtTpeLVMqvSBEVzTttHvERD741+pnZ8ANv0004MRL43QKPDlK9cGvNp6NZWZUBlbGXYxxng==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=0.12.0"
      }
    },
    "node_modules/is-number-object": {
      "version": "1.1.1",
      "resolved": "https://registry.npmjs.org/is-number-object/-/is-number-object-1.1.1.tgz",
      "integrity": "sha512-lZhclumE1G6VYD8VHe35wFaIif+CTy5SJIi5+3y4psDgWu4wPDoBhF8NxUOinEc7pHgiTsT6MaBb92rKhhD+Xw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.3",
        "has-tostringtag": "^1.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-potential-custom-element-name": {
      "version": "1.0.1",
      "resolved": "https://registry.npmjs.org/is-potential-custom-element-name/-/is-potential-custom-element-name-1.0.1.tgz",
      "integrity": "sha512-bCYeRA2rVibKZd+s2625gGnGF/t7DSqDs4dP7CrLA1m7jKWz6pps0LpYLJN8Q64HtmPKJ1hrN3nzPNKFEKOUiQ==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/is-regex": {
      "version": "1.2.1",
      "resolved": "https://registry.npmjs.org/is-regex/-/is-regex-1.2.1.tgz",
      "integrity": "sha512-MjYsKHO5O7mCsmRGxWcLWheFqN9DJ/2TmngvjKXihe6efViPqc274+Fx/4fYj/r03+ESvBdTXK0V6tA3rgez1g==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.2",
        "gopd": "^1.2.0",
        "has-tostringtag": "^1.0.2",
        "hasown": "^2.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-set": {
      "version": "2.0.3",
      "resolved": "https://registry.npmjs.org/is-set/-/is-set-2.0.3.tgz",
      "integrity": "sha512-iPAjerrse27/ygGLxw+EBR9agv9Y6uLeYVJMu+QNCoouJ1/1ri0mGrcWpfCqFZuzzx3WjtwxG098X+n4OuRkPg==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-shared-array-buffer": {
      "version": "1.0.4",
      "resolved": "https://registry.npmjs.org/is-shared-array-buffer/-/is-shared-array-buffer-1.0.4.tgz",
      "integrity": "sha512-ISWac8drv4ZGfwKl5slpHG9OwPNty4jOWPRIhBpxOoD+hqITiwuipOQ2bNthAzwA3B4fIjO4Nln74N0S9byq8A==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.3"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-string": {
      "version": "1.1.1",
      "resolved": "https://registry.npmjs.org/is-string/-/is-string-1.1.1.tgz",
      "integrity": "sha512-BtEeSsoaQjlSPBemMQIrY1MY0uM6vnS1g5fmufYOtnxLGUZM2178PKbhsk7Ffv58IX+ZtcvoGwccYsh0PglkAA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.3",
        "has-tostringtag": "^1.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-symbol": {
      "version": "1.1.1",
      "resolved": "https://registry.npmjs.org/is-symbol/-/is-symbol-1.1.1.tgz",
      "integrity": "sha512-9gGx6GTtCQM73BgmHQXfDmLtfjjTUDSyoxTCbp5WtoixAhfgsDirWIcVQ/IHpvI5Vgd5i/J5F7B9cN/WlVbC/w==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.2",
        "has-symbols": "^1.1.0",
        "safe-regex-test": "^1.1.0"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-typed-array": {
      "version": "1.1.15",
      "resolved": "https://registry.npmjs.org/is-typed-array/-/is-typed-array-1.1.15.tgz",
      "integrity": "sha512-p3EcsicXjit7SaskXHs1hA91QxgTw46Fv6EFKKGS5DRFLD8yKnohjF3hxoju94b/OcMZoQukzpPpBE9uLVKzgQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "which-typed-array": "^1.1.16"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-weakmap": {
      "version": "2.0.2",
      "resolved": "https://registry.npmjs.org/is-weakmap/-/is-weakmap-2.0.2.tgz",
      "integrity": "sha512-K5pXYOm9wqY1RgjpL3YTkF39tni1XajUIkawTLUo9EZEVUFga5gSQJF8nNS7ZwJQ02y+1YCNYcMh+HIf1ZqE+w==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-weakref": {
      "version": "1.1.1",
      "resolved": "https://registry.npmjs.org/is-weakref/-/is-weakref-1.1.1.tgz",
      "integrity": "sha512-6i9mGWSlqzNMEqpCp93KwRS1uUOodk2OJ6b+sq7ZPDSy2WuI5NFIxp/254TytR8ftefexkWn5xNiHUNpPOfSew==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.3"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/is-weakset": {
      "version": "2.0.4",
      "resolved": "https://registry.npmjs.org/is-weakset/-/is-weakset-2.0.4.tgz",
      "integrity": "sha512-mfcwb6IzQyOKTs84CQMrOwW4gQcaTOAWJ0zzJCl2WSPDrWk/OzDaImWFH3djXhb24g4eudZfLRozAvPGw4d9hQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.3",
        "get-intrinsic": "^1.2.6"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/isarray": {
      "version": "2.0.5",
      "resolved": "https://registry.npmjs.org/isarray/-/isarray-2.0.5.tgz",
      "integrity": "sha512-xHjhDr3cNBK0BzdUJSPXZntQUx/mwMS5Rw4A7lPJ90XGAO6ISP/ePDNuo0vhqOZU+UD5JoodwCAAoZQd3FeAKw==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/isexe": {
      "version": "2.0.0",
      "resolved": "https://registry.npmjs.org/isexe/-/isexe-2.0.0.tgz",
      "integrity": "sha512-RHxMLp9lnKHGHRng9QFhRCMbYAcVpn69smSGcq3f36xjgVVWThj4qqLbTLlq7Ssj8B+fIQ1EuCEGI2lKsyQeIw==",
      "dev": true,
      "license": "ISC"
    },
    "node_modules/iterator.prototype": {
      "version": "1.1.5",
      "resolved": "https://registry.npmjs.org/iterator.prototype/-/iterator.prototype-1.1.5.tgz",
      "integrity": "sha512-H0dkQoCa3b2VEeKQBOxFph+JAbcrQdE7KC0UkqwpLmv2EC4P41QXP+rqo9wYodACiG5/WM5s9oDApTU8utwj9g==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "define-data-property": "^1.1.4",
        "es-object-atoms": "^1.0.0",
        "get-intrinsic": "^1.2.6",
        "get-proto": "^1.0.0",
        "has-symbols": "^1.1.0",
        "set-function-name": "^2.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/jiti": {
      "version": "2.7.0",
      "resolved": "https://registry.npmjs.org/jiti/-/jiti-2.7.0.tgz",
      "integrity": "sha512-AC/7JofJvZGrrneWNaEnJeOLUx+JlGt7tNa0wZiRPT4MY1wmfKjt2+6O2p2uz2+skll8OZZmJMNqeke7kKbNgQ==",
      "dev": true,
      "license": "MIT",
      "bin": {
        "jiti": "lib/jiti-cli.mjs"
      }
    },
    "node_modules/js-tokens": {
      "version": "4.0.0",
      "resolved": "https://registry.npmjs.org/js-tokens/-/js-tokens-4.0.0.tgz",
      "integrity": "sha512-RdJUflcE3cUzKiMqQgsCu06FPu9UdIJO0beYbPhHN4k6apgJtifcoCtT9bcxOpYBtpD2kCM6Sbzg4CausW/PKQ==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/js-yaml": {
      "version": "4.3.3",
      "resolved": "https://registry.npmjs.org/js-yaml/-/js-yaml-4.3.3.tgz",
      "integrity": "sha512-Ba8qCsNXxvfnGJyExbqwstn5IFwq8XC2HkzWmJasttDy0B+wDPhZ6CfwcSpSUcgjChic8VBPQG0yumFhofT0rQ==",
      "dev": true,
      "funding": [
        {
          "type": "github",
          "url": "https://github.com/sponsors/puzrin"
        },
        {
          "type": "github",
          "url": "https://github.com/sponsors/nodeca"
        }
      ],
      "license": "MIT",
      "dependencies": {
        "argparse": "^2.0.1"
      },
      "bin": {
        "js-yaml": "bin/js-yaml.js"
      }
    },
    "node_modules/jsdom": {
      "version": "31.3.0",
      "resolved": "https://registry.npmjs.org/jsdom/-/jsdom-31.3.0.tgz",
      "integrity": "sha512-hyf2HAV7ephSEDFJmJDEgNqPb303dTULcAgSJWnbNMzSd1Rcaj/CNZ6NUKnA3b59WvlMnq4jufTJ1x9TNY1fmQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@exodus/bytes": "^1.16.0",
        "bcp-47": "^3.0.1",
        "bcp-47-match": "^3.0.0",
        "character-entities": "^2.0.2",
        "data-urls": "^8.0.0",
        "decimal.js": "^10.6.0",
        "html-encoding-sniffer": "^7.0.0",
        "is-potential-custom-element-name": "^1.0.1",
        "lru-cache": "^11.6.0",
        "parse5": "^8.1.1",
        "parse5-parser-stream": "^8.1.1",
        "saxes": "^6.0.0",
        "tough-cookie": "^6.1.1",
        "undici": "^8.14.1",
        "w3c-xmlserializer": "^6.0.0",
        "webidl-conversions": "^8.0.1",
        "whatwg-mimetype": "^5.0.0",
        "whatwg-url": "^17.3.2",
        "xml-name-validator": "^5.0.0"
      },
      "engines": {
        "node": "^22.22.2 || ^24.15.0 || >=26.0.0"
      },
      "peerDependencies": {
        "@napi-rs/canvas": "^1.0.13"
      },
      "peerDependenciesMeta": {
        "@napi-rs/canvas": {
          "optional": true
        }
      }
    },
    "node_modules/jsdom/node_modules/lru-cache": {
      "version": "11.6.8",
      "resolved": "https://registry.npmjs.org/lru-cache/-/lru-cache-11.6.8.tgz",
      "integrity": "sha512-i5hM0ZXY5JtjWdztpdosleuUR+K6aeGoSVFH/Z7lDjIqUnnBtE/2HtDUvlunLvWM1o/iGRUmjzV6mN1iDgtCyA==",
      "dev": true,
      "license": "BlueOak-1.0.0",
      "engines": {
        "node": "20 || >=22"
      }
    },
    "node_modules/jsesc": {
      "version": "3.1.0",
      "resolved": "https://registry.npmjs.org/jsesc/-/jsesc-3.1.0.tgz",
      "integrity": "sha512-/sM3dO2FOzXjKQhJuo0Q173wf2KOo8t4I8vHy6lF9poUp7bKT0/NHE8fPX23PwfhnykfqnC2xRxOnVw5XuGIaA==",
      "dev": true,
      "license": "MIT",
      "bin": {
        "jsesc": "bin/jsesc"
      },
      "engines": {
        "node": ">=6"
      }
    },
    "node_modules/json-buffer": {
      "version": "3.0.1",
      "resolved": "https://registry.npmjs.org/json-buffer/-/json-buffer-3.0.1.tgz",
      "integrity": "sha512-4bV5BfR2mqfQTJm+V5tPPdf+ZpuhiIvTuAB5g8kcrXOZpTT/QwwVRWBywX1ozr6lEuPdbHxwaJlm9G6mI2sfSQ==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/json-schema-traverse": {
      "version": "0.4.1",
      "resolved": "https://registry.npmjs.org/json-schema-traverse/-/json-schema-traverse-0.4.1.tgz",
      "integrity": "sha512-xbbCH5dCYU5T8LcEhhuh7HJ88HXuW3qsI3Y0zOZFKfZEHcpWiHU/Jxzk629Brsab/mMiHQti9wMP+845RPe3Vg==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/json-stable-stringify-without-jsonify": {
      "version": "1.0.1",
      "resolved": "https://registry.npmjs.org/json-stable-stringify-without-jsonify/-/json-stable-stringify-without-jsonify-1.0.1.tgz",
      "integrity": "sha512-Bdboy+l7tA3OGW6FjyFHWkP5LuByj1Tk33Ljyq0axyzdk9//JSi2u3fP1QSmd1KNwq6VOKYGlAu87CisVir6Pw==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/json5": {
      "version": "2.2.3",
      "resolved": "https://registry.npmjs.org/json5/-/json5-2.2.3.tgz",
      "integrity": "sha512-XmOWe7eyHYH14cLdVPoyg+GOH3rYX++KpzrylJwSW98t3Nk+U8XOl8FWKOgwtzdb8lXGf6zYwDUzeHMWfxasyg==",
      "dev": true,
      "license": "MIT",
      "bin": {
        "json5": "lib/cli.js"
      },
      "engines": {
        "node": ">=6"
      }
    },
    "node_modules/jsx-ast-utils": {
      "version": "3.3.5",
      "resolved": "https://registry.npmjs.org/jsx-ast-utils/-/jsx-ast-utils-3.3.5.tgz",
      "integrity": "sha512-ZZow9HBI5O6EPgSJLUb8n2NKgmVWTwCvHGwFuJlMjvLFqlGG6pjirPhtdsseaLZjSibD8eegzmYpUZwoIlj2cQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "array-includes": "^3.1.6",
        "array.prototype.flat": "^1.3.1",
        "object.assign": "^4.1.4",
        "object.values": "^1.1.6"
      },
      "engines": {
        "node": ">=4.0"
      }
    },
    "node_modules/keyv": {
      "version": "4.5.4",
      "resolved": "https://registry.npmjs.org/keyv/-/keyv-4.5.4.tgz",
      "integrity": "sha512-oxVHkHR/EJf2CNXnWxRLW6mg7JyCCUcG0DtEGmL2ctUo1PNTin1PUil+r/+4r5MpVgC/fn1kjsx7mjSujKqIpw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "json-buffer": "3.0.1"
      }
    },
    "node_modules/language-subtag-registry": {
      "version": "0.3.23",
      "resolved": "https://registry.npmjs.org/language-subtag-registry/-/language-subtag-registry-0.3.23.tgz",
      "integrity": "sha512-0K65Lea881pHotoGEa5gDlMxt3pctLi2RplBb7Ezh4rRdLEOtgi7n4EwK9lamnUCkKBqaeKRVebTq6BAxSkpXQ==",
      "dev": true,
      "license": "CC0-1.0"
    },
    "node_modules/language-tags": {
      "version": "1.0.9",
      "resolved": "https://registry.npmjs.org/language-tags/-/language-tags-1.0.9.tgz",
      "integrity": "sha512-MbjN408fEndfiQXbFQ1vnd+1NoLDsnQW41410oQBXiyXDMYH5z505juWa4KUE1LqxRC7DgOgZDbKLxHIwm27hA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "language-subtag-registry": "^0.3.20"
      },
      "engines": {
        "node": ">=0.10"
      }
    },
    "node_modules/levn": {
      "version": "0.4.1",
      "resolved": "https://registry.npmjs.org/levn/-/levn-0.4.1.tgz",
      "integrity": "sha512-+bT2uH4E5LGE7h/n3evcS/sQlJXCpIp6ym8OWJ5eV6+67Dsql/LaaT7qJBAt2rzfoa/5QBGBhxDix1dMt2kQKQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "prelude-ls": "^1.2.1",
        "type-check": "~0.4.0"
      },
      "engines": {
        "node": ">= 0.8.0"
      }
    },
    "node_modules/lightningcss": {
      "version": "1.33.0",
      "resolved": "https://registry.npmjs.org/lightningcss/-/lightningcss-1.33.0.tgz",
      "integrity": "sha512-WkUDrojuJs0xkgGf2udWxa3yGBRxPtxUkB79i6aCZLRgc7PM8fZe9TosfPDcvEpQZbuFASnHYmRLBLUbmLOIIA==",
      "dev": true,
      "license": "MPL-2.0",
      "dependencies": {
        "detect-libc": "^2.0.3"
      },
      "engines": {
        "node": ">= 12.0.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/parcel"
      },
      "optionalDependencies": {
        "lightningcss-android-arm64": "1.33.0",
        "lightningcss-darwin-arm64": "1.33.0",
        "lightningcss-darwin-x64": "1.33.0",
        "lightningcss-freebsd-x64": "1.33.0",
        "lightningcss-linux-arm-gnueabihf": "1.33.0",
        "lightningcss-linux-arm64-gnu": "1.33.0",
        "lightningcss-linux-arm64-musl": "1.33.0",
        "lightningcss-linux-x64-gnu": "1.33.0",
        "lightningcss-linux-x64-musl": "1.33.0",
        "lightningcss-win32-arm64-msvc": "1.33.0",
        "lightningcss-win32-x64-msvc": "1.33.0"
      }
    },
    "node_modules/lightningcss-android-arm64": {
      "version": "1.33.0",
      "resolved": "https://registry.npmjs.org/lightningcss-android-arm64/-/lightningcss-android-arm64-1.33.0.tgz",
      "integrity": "sha512-gEpRTalKdosp4Bb8qWtc2iOgE5SeIHlpS1up9bFq2wAyYhl1UdTObYiHe98zEM9SQvSoqQZ1IQD0JNpg3Ml5pg==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "license": "MPL-2.0",
      "optional": true,
      "os": [
        "android"
      ],
      "engines": {
        "node": ">= 12.0.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/parcel"
      }
    },
    "node_modules/lightningcss-darwin-arm64": {
      "version": "1.33.0",
      "resolved": "https://registry.npmjs.org/lightningcss-darwin-arm64/-/lightningcss-darwin-arm64-1.33.0.tgz",
      "integrity": "sha512-Sciaz8eenNTKn9b3t7+xr0ipTp9YxKQY4npwQ3mrRuL0BAVHBLyZxofhaKBAVtzmtRZ/zTyo0/to4B1uWG/Djg==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "license": "MPL-2.0",
      "optional": true,
      "os": [
        "darwin"
      ],
      "engines": {
        "node": ">= 12.0.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/parcel"
      }
    },
    "node_modules/lightningcss-darwin-x64": {
      "version": "1.33.0",
      "resolved": "https://registry.npmjs.org/lightningcss-darwin-x64/-/lightningcss-darwin-x64-1.33.0.tgz",
      "integrity": "sha512-Z5UPAxzrjlWNNyGy6i65cJzzvgJ5D3T6wMvs+gWpY9d7qRhANrxqAp6LhxIgZhWEw18RfJTGcRxjuLIBr+m8XQ==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "license": "MPL-2.0",
      "optional": true,
      "os": [
        "darwin"
      ],
      "engines": {
        "node": ">= 12.0.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/parcel"
      }
    },
    "node_modules/lightningcss-freebsd-x64": {
      "version": "1.33.0",
      "resolved": "https://registry.npmjs.org/lightningcss-freebsd-x64/-/lightningcss-freebsd-x64-1.33.0.tgz",
      "integrity": "sha512-QQM/Ti/hQajJwCY+RiWuCZ9sdtI/XQk7nDK5vC8kkdwixezOlDgvDx7+RT+QjK6FcFT4MpsuoBnHIo/O3StRRg==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "license": "MPL-2.0",
      "optional": true,
      "os": [
        "freebsd"
      ],
      "engines": {
        "node": ">= 12.0.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/parcel"
      }
    },
    "node_modules/lightningcss-linux-arm-gnueabihf": {
      "version": "1.33.0",
      "resolved": "https://registry.npmjs.org/lightningcss-linux-arm-gnueabihf/-/lightningcss-linux-arm-gnueabihf-1.33.0.tgz",
      "integrity": "sha512-N7FVBe6iS24MlM6R/4RBTxGhQheZGs7tiQ9U32UtF75NzP5Q7xWPRqLBCKxlRQRk3rY1jCIPLzx7WzOhuUIRLQ==",
      "cpu": [
        "arm"
      ],
      "dev": true,
      "license": "MPL-2.0",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">= 12.0.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/parcel"
      }
    },
    "node_modules/lightningcss-linux-arm64-gnu": {
      "version": "1.33.0",
      "resolved": "https://registry.npmjs.org/lightningcss-linux-arm64-gnu/-/lightningcss-linux-arm64-gnu-1.33.0.tgz",
      "integrity": "sha512-j2v/itmy4HlNxlc6voKXYgBqNi0Ng2LShg4z7GufpEgs05P+2suBVyi9I6YHq5uoVFx9ETin3eCEhLVyXGQnKg==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "libc": [
        "glibc"
      ],
      "license": "MPL-2.0",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">= 12.0.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/parcel"
      }
    },
    "node_modules/lightningcss-linux-arm64-musl": {
      "version": "1.33.0",
      "resolved": "https://registry.npmjs.org/lightningcss-linux-arm64-musl/-/lightningcss-linux-arm64-musl-1.33.0.tgz",
      "integrity": "sha512-yiO5ROMuYQgXbC60yjZU5CYSFZGKXL0HFATXt9mHJn1+zW55oCtMI9NfcVhYLMFDL7gV7oBPon/EmMMGg2OvtQ==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "libc": [
        "musl"
      ],
      "license": "MPL-2.0",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">= 12.0.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/parcel"
      }
    },
    "node_modules/lightningcss-linux-x64-gnu": {
      "version": "1.33.0",
      "resolved": "https://registry.npmjs.org/lightningcss-linux-x64-gnu/-/lightningcss-linux-x64-gnu-1.33.0.tgz",
      "integrity": "sha512-ar+Ju7LmcN0Jo4FpL4hpFybwNG9/3A/Br5KW2n2jyODg3MEZXaDYADdemoNS+BDNfMgKvylJLj4S5tyRActuAg==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "libc": [
        "glibc"
      ],
      "license": "MPL-2.0",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">= 12.0.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/parcel"
      }
    },
    "node_modules/lightningcss-linux-x64-musl": {
      "version": "1.33.0",
      "resolved": "https://registry.npmjs.org/lightningcss-linux-x64-musl/-/lightningcss-linux-x64-musl-1.33.0.tgz",
      "integrity": "sha512-RYiYbkokw0trfKqqzfF55lginwEPrD3OJDfTuJzFs1MK6iFnDenaz1fqLLtX4ITG3OktJQXOeTaw1awrBAlZPw==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "libc": [
        "musl"
      ],
      "license": "MPL-2.0",
      "optional": true,
      "os": [
        "linux"
      ],
      "engines": {
        "node": ">= 12.0.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/parcel"
      }
    },
    "node_modules/lightningcss-win32-arm64-msvc": {
      "version": "1.33.0",
      "resolved": "https://registry.npmjs.org/lightningcss-win32-arm64-msvc/-/lightningcss-win32-arm64-msvc-1.33.0.tgz",
      "integrity": "sha512-1K+MPfLSFVpphzpdbfkhlWk6wBrTObBzS2T6db10PNOZgR9GoVsAWzwNyuhUYYbTp23j+4RrncfujZ4uAzXvwA==",
      "cpu": [
        "arm64"
      ],
      "dev": true,
      "license": "MPL-2.0",
      "optional": true,
      "os": [
        "win32"
      ],
      "engines": {
        "node": ">= 12.0.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/parcel"
      }
    },
    "node_modules/lightningcss-win32-x64-msvc": {
      "version": "1.33.0",
      "resolved": "https://registry.npmjs.org/lightningcss-win32-x64-msvc/-/lightningcss-win32-x64-msvc-1.33.0.tgz",
      "integrity": "sha512-OlEICDx/Xl0FqSp4bry8zFnCvGpig3Gl4gCquvYwHuqJKEC1+n9NgDniFvqHGmMv1ZkqDJrDqKKSykTDX+ehuA==",
      "cpu": [
        "x64"
      ],
      "dev": true,
      "license": "MPL-2.0",
      "optional": true,
      "os": [
        "win32"
      ],
      "engines": {
        "node": ">= 12.0.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/parcel"
      }
    },
    "node_modules/locate-path": {
      "version": "6.0.0",
      "resolved": "https://registry.npmjs.org/locate-path/-/locate-path-6.0.0.tgz",
      "integrity": "sha512-iPZK6eYjbxRu3uB4/WZ3EsEIMJFMqAoopl3R+zuq0UjcAm/MO6KCweDgPfP3elTztoKP3KtnVHxTn2NHBSDVUw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "p-locate": "^5.0.0"
      },
      "engines": {
        "node": ">=10"
      },
      "funding": {
        "url": "https://github.com/sponsors/sindresorhus"
      }
    },
    "node_modules/lodash.merge": {
      "version": "4.6.2",
      "resolved": "https://registry.npmjs.org/lodash.merge/-/lodash.merge-4.6.2.tgz",
      "integrity": "sha512-0KpjqXRVvrYyCsX1swR/XTK0va6VQkQM6MNo7PqW77ByjAhoARA8EfrP1N4+KlKj8YS0ZUCtRT/YUuhyYDujIQ==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/loose-envify": {
      "version": "1.4.0",
      "resolved": "https://registry.npmjs.org/loose-envify/-/loose-envify-1.4.0.tgz",
      "integrity": "sha512-lyuxPGr/Wfhrlem2CL/UcnUc1zcqKAImBDzukY7Y5F/yQiNdko6+fRLevlw1HgMySw7f611UIY408EtxRSoK3Q==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "js-tokens": "^3.0.0 || ^4.0.0"
      },
      "bin": {
        "loose-envify": "cli.js"
      }
    },
    "node_modules/lru-cache": {
      "version": "5.1.1",
      "resolved": "https://registry.npmjs.org/lru-cache/-/lru-cache-5.1.1.tgz",
      "integrity": "sha512-KpNARQA3Iwv+jTA0utUVVbrh+Jlrr1Fv0e56GGzAFOXN7dk/FviaDW8LHmK52DlcH4WP2n6gI8vN1aesBFgo9w==",
      "dev": true,
      "license": "ISC",
      "dependencies": {
        "yallist": "^3.0.2"
      }
    },
    "node_modules/lucide-react": {
      "version": "1.96.0",
      "resolved": "https://registry.npmjs.org/lucide-react/-/lucide-react-1.96.0.tgz",
      "integrity": "sha512-ctA7nWIg+xWPGZZDZbvoQuwelmaE0jFLu4NDujKRCLvIH49gV7K/IC0ed+B45YeKo3Gxkd7cEnbups/9k07hhw==",
      "license": "ISC",
      "peerDependencies": {
        "@types/react": "*",
        "react": "^16.5.1 || ^17.0.0 || ^18.0.0 || ^19.0.0"
      },
      "peerDependenciesMeta": {
        "@types/react": {
          "optional": true
        }
      }
    },
    "node_modules/lz-string": {
      "version": "1.5.0",
      "resolved": "https://registry.npmjs.org/lz-string/-/lz-string-1.5.0.tgz",
      "integrity": "sha512-h5bgJWpxJNswbU7qCrV0tIKQCaS3blPDrqKWx+QxzuzL1zGUzij9XCWLrSLsJPu5t+eWA/ycetzYAO5IOMcWAQ==",
      "dev": true,
      "license": "MIT",
      "bin": {
        "lz-string": "bin/bin.js"
      }
    },
    "node_modules/magic-string": {
      "version": "1.5.3",
      "resolved": "https://registry.npmjs.org/magic-string/-/magic-string-1.5.3.tgz",
      "integrity": "sha512-0sEF9Kk18C0lziFk/Dkn8b3q4pCSNp19gNJeWY1FfjMFAjIgq/PgGCq9qzwoTRSVNRkR+lNG0lM7wnsncgmB1w==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@jridgewell/sourcemap-codec": "^1.6.0"
      }
    },
    "node_modules/math-intrinsics": {
      "version": "1.1.0",
      "resolved": "https://registry.npmjs.org/math-intrinsics/-/math-intrinsics-1.1.0.tgz",
      "integrity": "sha512-/IXtbwEk5HTPyEwyKX6hGkYXxM9nbj64B+ilVJnC/R6B0pH5G4V3b0pVbL7DBj4tkhBAppbQUlf6F6Xl9LHu1g==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/merge2": {
      "version": "1.4.1",
      "resolved": "https://registry.npmjs.org/merge2/-/merge2-1.4.1.tgz",
      "integrity": "sha512-8q7VEgMJW4J8tcfVPy8g09NcQwZdbwFEqhe/WZkoIzjn/3TGDwtOCYtXGxA3O8tPzpczCCDgv+P2P5y00ZJOOg==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 8"
      }
    },
    "node_modules/micromatch": {
      "version": "4.0.8",
      "resolved": "https://registry.npmjs.org/micromatch/-/micromatch-4.0.8.tgz",
      "integrity": "sha512-PXwfBhYu0hBCPw8Dn0E+WDYb7af3dSLVWKi3HGv84IdF4TyFoC0ysxFd0Goxw7nSv4T/PzEJQxsYsEiFCKo2BA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "braces": "^3.0.3",
        "picomatch": "^2.3.1"
      },
      "engines": {
        "node": ">=8.6"
      }
    },
    "node_modules/minimatch": {
      "version": "3.1.5",
      "resolved": "https://registry.npmjs.org/minimatch/-/minimatch-3.1.5.tgz",
      "integrity": "sha512-VgjWUsnnT6n+NUk6eZq77zeFdpW2LWDzP6zFGrCbHXiYNul5Dzqk2HHQ5uFH2DNW5Xbp8+jVzaeNt94ssEEl4w==",
      "dev": true,
      "license": "ISC",
      "dependencies": {
        "brace-expansion": "^1.1.7"
      },
      "engines": {
        "node": "*"
      }
    },
    "node_modules/minimist": {
      "version": "1.2.8",
      "resolved": "https://registry.npmjs.org/minimist/-/minimist-1.2.8.tgz",
      "integrity": "sha512-2yyAR8qBkN3YuheJanUpWC5U3bb5osDywNB8RzDVlDwDHbocAJveqqj1u8+SVD7jkWT4yvsHCpWqqWqAxb0zCA==",
      "dev": true,
      "license": "MIT",
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/ms": {
      "version": "2.1.3",
      "resolved": "https://registry.npmjs.org/ms/-/ms-2.1.3.tgz",
      "integrity": "sha512-6FlzubTLZG3J2a/NVCAleEhjzq5oxgHyaCU9yYXvcLsvoVaHJq/s5xXI6/XXP6tz7R9xAOtHnSO/tXtF3WRTlA==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/nanoid": {
      "version": "3.3.20",
      "resolved": "https://registry.npmjs.org/nanoid/-/nanoid-3.3.20.tgz",
      "integrity": "sha512-uKdg2G3GNCKQn9byYOpxbGqrT2fGO5KRt5J/8b3pok8rT6qxGWF6hxMyJiEYtAf+FVyYuD9hRaDqX5uPFYJ4ZQ==",
      "funding": [
        {
          "type": "github",
          "url": "https://github.com/sponsors/ai"
        }
      ],
      "license": "MIT",
      "bin": {
        "nanoid": "bin/nanoid.cjs"
      },
      "engines": {
        "node": "^10 || ^12 || ^13.7 || ^14 || >=15.0.1"
      }
    },
    "node_modules/napi-postinstall": {
      "version": "0.3.8",
      "resolved": "https://registry.npmjs.org/napi-postinstall/-/napi-postinstall-0.3.8.tgz",
      "integrity": "sha512-dHbDC5V1g/EI8OLEtL4Iuwbu0fgzmyykxenn2KnlsX9XdhTXL3gWnfbbP+ab+oUcgV6CFpb8QGyQt/ZXA0UXig==",
      "dev": true,
      "license": "MIT",
      "bin": {
        "napi-patch": "lib/patch.js",
        "napi-postinstall": "lib/cli.js"
      },
      "engines": {
        "node": "^12.20.0 || ^14.18.0 || >=16.0.0"
      },
      "funding": {
        "url": "https://opencollective.com/napi-postinstall"
      }
    },
    "node_modules/napi-windows-process-start-time": {
      "version": "0.1.0",
      "resolved": "https://registry.npmjs.org/napi-windows-process-start-time/-/napi-windows-process-start-time-0.1.0.tgz",
      "integrity": "sha512-zHxhzKsIFu3elch3eFw69WEUGc79DFhbc3nD/WEOzWL/pFFLZRW13EHnuO0c+0YjncE5uCaS9ICHxOBXkb6vPw==",
      "cpu": [
        "x64",
        "arm64"
      ],
      "dev": true,
      "license": "MIT",
      "optional": true,
      "os": [
        "win32"
      ],
      "engines": {
        "node": ">=20"
      }
    },
    "node_modules/natural-compare": {
      "version": "1.4.0",
      "resolved": "https://registry.npmjs.org/natural-compare/-/natural-compare-1.4.0.tgz",
      "integrity": "sha512-OWND8ei3VtNC9h7V60qff3SVobHr996CTwgxubgyQYEpg290h9J0buyECNNJexkFm5sOajh5G116RYA1c8ZMSw==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/next": {
      "version": "16.5.3",
      "resolved": "https://registry.npmjs.org/next/-/next-16.5.3.tgz",
      "integrity": "sha512-B70cRnJcU6bYtTNOp3dA2kQypTQ1hLvqUvKqK/nsuRDXOj6dMpsC3KLk2AFCE3ZAM22/9ZRRbnOkuonQN4k1tA==",
      "license": "MIT",
      "dependencies": {
        "@next/env": "16.5.3",
        "@next/safe-image-optimization": "0.0.5",
        "@swc/helpers": "0.5.24",
        "baseline-browser-mapping": "^2.9.19",
        "caniuse-lite": "^1.0.30001579",
        "postcss": "8.5.23",
        "styled-jsx": "5.1.6"
      },
      "bin": {
        "next": "dist/bin/next"
      },
      "engines": {
        "node": ">=20.9.0"
      },
      "optionalDependencies": {
        "@next/swc-darwin-arm64": "16.5.3",
        "@next/swc-darwin-x64": "16.5.3",
        "@next/swc-linux-arm64-gnu": "16.5.3",
        "@next/swc-linux-arm64-musl": "16.5.3",
        "@next/swc-linux-x64-gnu": "16.5.3",
        "@next/swc-linux-x64-musl": "16.5.3",
        "@next/swc-win32-arm64-msvc": "16.5.3",
        "@next/swc-win32-x64-msvc": "16.5.3",
        "sharp": "^0.35.6"
      },
      "peerDependencies": {
        "@opentelemetry/api": "^1.1.0",
        "@playwright/test": "^1.51.1",
        "babel-plugin-react-compiler": "*",
        "react": "^18.2.0 || 19.0.0-rc-de68d2f4-20241204 || ^19.0.0",
        "react-dom": "^18.2.0 || 19.0.0-rc-de68d2f4-20241204 || ^19.0.0",
        "sass": "^1.3.0"
      },
      "peerDependenciesMeta": {
        "@opentelemetry/api": {
          "optional": true
        },
        "@playwright/test": {
          "optional": true
        },
        "babel-plugin-react-compiler": {
          "optional": true
        },
        "sass": {
          "optional": true
        }
      }
    },
    "node_modules/next/node_modules/postcss": {
      "version": "8.5.23",
      "resolved": "https://registry.npmjs.org/postcss/-/postcss-8.5.23.tgz",
      "integrity": "sha512-g50586zr4bZmwFiTlflMu8E0bDTb5I5gertgwAKmsdUlTQIhZtunzUlD1WSzwcVWPoAVpsrA6vlfCD7oXvRwgg==",
      "funding": [
        {
          "type": "opencollective",
          "url": "https://opencollective.com/postcss/"
        },
        {
          "type": "tidelift",
          "url": "https://tidelift.com/funding/github/npm/postcss"
        },
        {
          "type": "github",
          "url": "https://github.com/sponsors/ai"
        }
      ],
      "license": "MIT",
      "dependencies": {
        "nanoid": "^3.3.16",
        "picocolors": "^1.1.1",
        "source-map-js": "^1.2.1"
      },
      "engines": {
        "node": "^10 || ^12 || >=14"
      }
    },
    "node_modules/node-exports-info": {
      "version": "1.6.2",
      "resolved": "https://registry.npmjs.org/node-exports-info/-/node-exports-info-1.6.2.tgz",
      "integrity": "sha512-kXs9Go0cah0qHVV2v389IXQLdLCeE1xfFtjOAF+iobu0OIoG1pje8At2vMHyaPMiPMnG/LWP50twML21eMcAag==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "array.prototype.flatmap": "^1.3.3",
        "es-errors": "^1.3.0",
        "object.entries": "^1.1.9",
        "semver": "^6.3.1"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/node-releases": {
      "version": "2.0.71",
      "resolved": "https://registry.npmjs.org/node-releases/-/node-releases-2.0.71.tgz",
      "integrity": "sha512-cStaBkGexA4a3nKGgUOEwSMTmRkRtj6KQGFAPpa/erYWTA72Hkc63mAP1pAC+TA96cdXdGbX5mKDojzdqRR1Kg==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=18"
      }
    },
    "node_modules/object-assign": {
      "version": "4.1.1",
      "resolved": "https://registry.npmjs.org/object-assign/-/object-assign-4.1.1.tgz",
      "integrity": "sha512-rJgTQnkUnH1sFw8yT6VSU3zD3sWmu6sZhIseY8VX+GRu3P6F7Fu+JNDoXfklElbLJSnc3FUQHVe4cU5hj+BcUg==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=0.10.0"
      }
    },
    "node_modules/object-inspect": {
      "version": "1.14.0",
      "resolved": "https://registry.npmjs.org/object-inspect/-/object-inspect-1.14.0.tgz",
      "integrity": "sha512-IVgHNlp/jwQX271+Xzoq9LZNTWXxZK+cEOrGBOBxXNbn7fapnZ+Ts6TVMgNOuAezwG2wdtnMX97tTPK6VEnuOQ==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/object-keys": {
      "version": "1.1.1",
      "resolved": "https://registry.npmjs.org/object-keys/-/object-keys-1.1.1.tgz",
      "integrity": "sha512-NuAESUOUMrlIXOfHKzD6bpPu3tYt3xvjNdRIQ+FeT0lNb4K8WR70CaDxhuNguS2XG+GjkyMwOzsN5ZktImfhLA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/object.assign": {
      "version": "4.1.7",
      "resolved": "https://registry.npmjs.org/object.assign/-/object.assign-4.1.7.tgz",
      "integrity": "sha512-nK28WOo+QIjBkDduTINE4JkF/UJJKyf2EJxvJKfblDpyg0Q+pkOHNTL0Qwy6NP6FhE/EnzV73BxxqcJaXY9anw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.8",
        "call-bound": "^1.0.3",
        "define-properties": "^1.2.1",
        "es-object-atoms": "^1.0.0",
        "has-symbols": "^1.1.0",
        "object-keys": "^1.1.1"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/object.entries": {
      "version": "1.1.9",
      "resolved": "https://registry.npmjs.org/object.entries/-/object.entries-1.1.9.tgz",
      "integrity": "sha512-8u/hfXFRBD1O0hPUjioLhoWFHRmt6tKA4/vZPyckBr18l1KE9uHrFaFaUi8MDRTpi4uak2goyPTSNJLXX2k2Hw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.8",
        "call-bound": "^1.0.4",
        "define-properties": "^1.2.1",
        "es-object-atoms": "^1.1.1"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/object.fromentries": {
      "version": "2.0.8",
      "resolved": "https://registry.npmjs.org/object.fromentries/-/object.fromentries-2.0.8.tgz",
      "integrity": "sha512-k6E21FzySsSK5a21KRADBd/NGneRegFO5pLHfdQLpRDETUNJueLXs3WCzyQ3tFRDYgbq3KHGXfTbi2bs8WQ6rQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.7",
        "define-properties": "^1.2.1",
        "es-abstract": "^1.23.2",
        "es-object-atoms": "^1.0.0"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/object.groupby": {
      "version": "1.0.3",
      "resolved": "https://registry.npmjs.org/object.groupby/-/object.groupby-1.0.3.tgz",
      "integrity": "sha512-+Lhy3TQTuzXI5hevh8sBGqbmurHbbIjAi0Z4S63nthVLmLxfbj4T54a4CfZrXIrt9iP4mVAPYMo/v99taj3wjQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.7",
        "define-properties": "^1.2.1",
        "es-abstract": "^1.23.2"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/object.values": {
      "version": "1.2.1",
      "resolved": "https://registry.npmjs.org/object.values/-/object.values-1.2.1.tgz",
      "integrity": "sha512-gXah6aZrcUxjWg2zR2MwouP2eHlCBzdV4pygudehaKXSGW4v2AsRQUK+lwwXhii6KFZcunEnmSUoYp5CXibxtA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.8",
        "call-bound": "^1.0.3",
        "define-properties": "^1.2.1",
        "es-object-atoms": "^1.0.0"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/obug": {
      "version": "2.2.1",
      "resolved": "https://registry.npmjs.org/obug/-/obug-2.2.1.tgz",
      "integrity": "sha512-XrsrhT5sybtKI6wakr2SPOlGZWWYbUXZ7a0jT8/QOeAPau+1X/bSegNe5YR75oJmEZQbKningirmGOEJCIk61Q==",
      "dev": true,
      "funding": [
        "https://github.com/sponsors/sxzz",
        "https://opencollective.com/debug"
      ],
      "license": "MIT",
      "engines": {
        "node": ">=12.20.0"
      }
    },
    "node_modules/optionator": {
      "version": "0.9.4",
      "resolved": "https://registry.npmjs.org/optionator/-/optionator-0.9.4.tgz",
      "integrity": "sha512-6IpQ7mKUxRcZNLIObR0hz7lxsapSSIYNZJwXPGeF0mTVqGKFIXj1DQcMoT22S3ROcLyY/rz0PWaWZ9ayWmad9g==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "deep-is": "^0.1.3",
        "fast-levenshtein": "^2.0.6",
        "levn": "^0.4.1",
        "prelude-ls": "^1.2.1",
        "type-check": "^0.4.0",
        "word-wrap": "^1.2.5"
      },
      "engines": {
        "node": ">= 0.8.0"
      }
    },
    "node_modules/own-keys": {
      "version": "1.0.2",
      "resolved": "https://registry.npmjs.org/own-keys/-/own-keys-1.0.2.tgz",
      "integrity": "sha512-19YVAg7T+WTrxggPukVq7DjTv6+PJ867TmhCvBsYwmbFCsZd344rq2Ld1p0wo8f8Qrrhgp82c6FJRqdXWtSEhg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.4",
        "get-intrinsic": "^1.3.0",
        "object-keys": "^1.1.1",
        "safe-push-apply": "^1.0.0"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/p-limit": {
      "version": "3.1.0",
      "resolved": "https://registry.npmjs.org/p-limit/-/p-limit-3.1.0.tgz",
      "integrity": "sha512-TYOanM3wGwNGsZN2cVTYPArw454xnXj5qmWF1bEoAc4+cU/ol7GVh7odevjp1FNHduHc3KZMcFduxU5Xc6uJRQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "yocto-queue": "^0.1.0"
      },
      "engines": {
        "node": ">=10"
      },
      "funding": {
        "url": "https://github.com/sponsors/sindresorhus"
      }
    },
    "node_modules/p-locate": {
      "version": "5.0.0",
      "resolved": "https://registry.npmjs.org/p-locate/-/p-locate-5.0.0.tgz",
      "integrity": "sha512-LaNjtRWUBY++zB5nE/NwcaoMylSPk+S+ZHNB1TzdbMJMny6dynpAGt7X/tl/QYq3TIeE6nxHppbo2LGymrG5Pw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "p-limit": "^3.0.2"
      },
      "engines": {
        "node": ">=10"
      },
      "funding": {
        "url": "https://github.com/sponsors/sindresorhus"
      }
    },
    "node_modules/parent-module": {
      "version": "1.0.1",
      "resolved": "https://registry.npmjs.org/parent-module/-/parent-module-1.0.1.tgz",
      "integrity": "sha512-GQ2EWRpQV8/o+Aw8YqtfZZPfNRWZYkbidE9k5rpl/hC3vtHHBfGm2Ifi6qWV+coDGkrUKZAxE3Lot5kcsRlh+g==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "callsites": "^3.0.0"
      },
      "engines": {
        "node": ">=6"
      }
    },
    "node_modules/parse5": {
      "version": "8.1.1",
      "resolved": "https://registry.npmjs.org/parse5/-/parse5-8.1.1.tgz",
      "integrity": "sha512-EcR/6WDcU7b2N3vQSxKALCk9lXGtUMQxXio008OEMBE0kavu/7JLfBEeFPzi43nMqVDSbEn3QCK+BMCc9zO//w==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "entities": "^9.0.0"
      },
      "funding": {
        "url": "https://github.com/inikulin/parse5?sponsor=1"
      }
    },
    "node_modules/parse5-parser-stream": {
      "version": "8.1.1",
      "resolved": "https://registry.npmjs.org/parse5-parser-stream/-/parse5-parser-stream-8.1.1.tgz",
      "integrity": "sha512-hMcVbbUJcQmP8rURWUdYrT1flRiBiBVjq/RYGguJpDUgIXSqdYKlE0CxthmdMWoSlBAuL5bUBa73g0pttSy7Hw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "parse5": "^8.1.1"
      },
      "funding": {
        "url": "https://github.com/inikulin/parse5?sponsor=1"
      }
    },
    "node_modules/path-exists": {
      "version": "4.0.0",
      "resolved": "https://registry.npmjs.org/path-exists/-/path-exists-4.0.0.tgz",
      "integrity": "sha512-ak9Qy5Q7jYb2Wwcey5Fpvg2KoAc/ZIhLSLOSBmRmygPsGwkVVt0fZa0qrtMz+m6tJTAHfZQ8FnmB4MG4LWy7/w==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=8"
      }
    },
    "node_modules/path-key": {
      "version": "3.1.1",
      "resolved": "https://registry.npmjs.org/path-key/-/path-key-3.1.1.tgz",
      "integrity": "sha512-ojmeN0qd+y0jszEtoY48r0Peq5dwMEkIlCOu6Q5f41lfkswXuKtYrhgoTpLnyIcHm24Uhqx+5Tqm2InSwLhE6Q==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=8"
      }
    },
    "node_modules/path-parse": {
      "version": "1.0.7",
      "resolved": "https://registry.npmjs.org/path-parse/-/path-parse-1.0.7.tgz",
      "integrity": "sha512-LDJzPVEEEPR+y48z93A0Ed0yXb8pAByGWo/k5YYdYgpY2/2EsOsksJrq7lOHxryrVOn1ejG6oAp8ahvOIQD8sw==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/pathe": {
      "version": "2.0.3",
      "resolved": "https://registry.npmjs.org/pathe/-/pathe-2.0.3.tgz",
      "integrity": "sha512-WUjGcAqP1gQacoQe+OBJsFA7Ld4DyXuUIjZ5cc75cLHvJ7dtNsTugphxIADwspS+AraAUePCKrSVtPLFj/F88w==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/picocolors": {
      "version": "1.1.1",
      "resolved": "https://registry.npmjs.org/picocolors/-/picocolors-1.1.1.tgz",
      "integrity": "sha512-xceH2snhtb5M9liqDsmEw56le376mTZkEX/jEb/RxNFyegNul7eNslCXP9FDj/Lcu0X8KEyMceP2ntpaHrDEVA==",
      "license": "ISC"
    },
    "node_modules/picomatch": {
      "version": "2.3.2",
      "resolved": "https://registry.npmjs.org/picomatch/-/picomatch-2.3.2.tgz",
      "integrity": "sha512-V7+vQEJ06Z+c5tSye8S+nHUfI51xoXIXjHQ99cQtKUkQqqO1kO/KCJUfZXuB47h/YBlDhah2H3hdUGXn8ie0oA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=8.6"
      },
      "funding": {
        "url": "https://github.com/sponsors/jonschlinkert"
      }
    },
    "node_modules/playwright": {
      "version": "1.66.1",
      "resolved": "https://registry.npmjs.org/playwright/-/playwright-1.66.1.tgz",
      "integrity": "sha512-dc9JMi1mUPTn0lNKkxLZQBFbFV3pU2xJjjCKx6mNi20ipII36WjWGsf+Yh/J7HrL5dxl4QtR3G892K/FLabMPw==",
      "devOptional": true,
      "license": "Apache-2.0",
      "dependencies": {
        "playwright-core": "1.66.1"
      },
      "bin": {
        "playwright": "cli.js"
      },
      "engines": {
        "node": ">=20"
      }
    },
    "node_modules/playwright-core": {
      "version": "1.66.1",
      "resolved": "https://registry.npmjs.org/playwright-core/-/playwright-core-1.66.1.tgz",
      "integrity": "sha512-lP5efAl+gYWinAxY57w9Nmrx84KG5xTxwNkMp+wygEFVXHLLjSIoVqRqW0DgJlLcTdr4qOKjyiyMb3tLHxJBAg==",
      "devOptional": true,
      "license": "Apache-2.0",
      "bin": {
        "playwright-core": "cli.js"
      },
      "engines": {
        "node": ">=20"
      }
    },
    "node_modules/possible-typed-array-names": {
      "version": "1.1.0",
      "resolved": "https://registry.npmjs.org/possible-typed-array-names/-/possible-typed-array-names-1.1.0.tgz",
      "integrity": "sha512-/+5VFTchJDoVj3bhoqi6UeymcD00DAwb1nJwamzPvHEszJ4FpF6SNNbUbOS8yI56qHzdV8eK0qEfOSiodkTdxg==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/postcss": {
      "version": "8.5.35",
      "resolved": "https://registry.npmjs.org/postcss/-/postcss-8.5.35.tgz",
      "integrity": "sha512-BcO2AITrmcLMT9E6ePMePF2b8zIO3bDQrwcojnCZFncJ0V5cdITS09TOST7mj1wm/lCCMPmwkYUX3kY5zdLifA==",
      "dev": true,
      "funding": [
        {
          "type": "opencollective",
          "url": "https://opencollective.com/postcss/"
        },
        {
          "type": "tidelift",
          "url": "https://tidelift.com/funding/github/npm/postcss"
        },
        {
          "type": "github",
          "url": "https://github.com/sponsors/ai"
        }
      ],
      "license": "MIT",
      "dependencies": {
        "nanoid": "^3.3.20",
        "picocolors": "^1.1.1",
        "source-map-js": "^1.3.0"
      },
      "engines": {
        "node": "^10 || ^12 || >=14"
      }
    },
    "node_modules/prelude-ls": {
      "version": "1.2.1",
      "resolved": "https://registry.npmjs.org/prelude-ls/-/prelude-ls-1.2.1.tgz",
      "integrity": "sha512-vkcDPrRZo1QZLbn5RLGPpg/WmIQ65qoWWhcGKf/b5eplkkarX0m9z8ppCat4mlOqUsWpyNuYgO3VRyrYHSzX5g==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 0.8.0"
      }
    },
    "node_modules/pretty-format": {
      "version": "27.5.1",
      "resolved": "https://registry.npmjs.org/pretty-format/-/pretty-format-27.5.1.tgz",
      "integrity": "sha512-Qb1gy5OrP5+zDf2Bvnzdl3jsTf1qXVMazbvCoKhtKqVs4/YK4ozX4gKQJJVyNe+cajNPn0KoC0MC3FUmaHWEmQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "ansi-regex": "^5.0.1",
        "ansi-styles": "^5.0.0",
        "react-is": "^17.0.1"
      },
      "engines": {
        "node": "^10.13.0 || ^12.13.0 || ^14.15.0 || >=15.0.0"
      }
    },
    "node_modules/pretty-format/node_modules/ansi-styles": {
      "version": "5.2.0",
      "resolved": "https://registry.npmjs.org/ansi-styles/-/ansi-styles-5.2.0.tgz",
      "integrity": "sha512-Cxwpt2SfTzTtXcfOlzGEee8O+c+MmUgGrNiBcXnuWxuFJHe6a5Hz7qwhwe5OgaSYI0IJvkLqWX1ASG+cJOkEiA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=10"
      },
      "funding": {
        "url": "https://github.com/chalk/ansi-styles?sponsor=1"
      }
    },
    "node_modules/prop-types": {
      "version": "15.8.1",
      "resolved": "https://registry.npmjs.org/prop-types/-/prop-types-15.8.1.tgz",
      "integrity": "sha512-oj87CgZICdulUohogVAR7AjlC0327U4el4L6eAvOqCeudMDVU0NThNaV+b9Df4dXgSP1gXMTnPdhfe/2qDH5cg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "loose-envify": "^1.4.0",
        "object-assign": "^4.1.1",
        "react-is": "^16.13.1"
      }
    },
    "node_modules/prop-types/node_modules/react-is": {
      "version": "16.13.1",
      "resolved": "https://registry.npmjs.org/react-is/-/react-is-16.13.1.tgz",
      "integrity": "sha512-24e6ynE2H+OKt4kqsOvNd8kBpV65zoxbA4BVsEOB3ARVWQki/DHzaUoC5KuON/BiccDaCCTZBuOcfZs70kR8bQ==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/punycode": {
      "version": "2.3.1",
      "resolved": "https://registry.npmjs.org/punycode/-/punycode-2.3.1.tgz",
      "integrity": "sha512-vYt7UD1U9Wg6138shLtLOvdAu+8DsC/ilFtEVHcH+wydcSpNE20AfSOduf6MkRFahL5FY7X1oU7nKVZFtfq8Fg==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=6"
      }
    },
    "node_modules/queue-microtask": {
      "version": "1.2.3",
      "resolved": "https://registry.npmjs.org/queue-microtask/-/queue-microtask-1.2.3.tgz",
      "integrity": "sha512-NuaNSa6flKT5JaSYQzJok04JzTL1CA6aGhv5rfLW3PgqA+M2ChpZQnAC8h8i4ZFkBS8X5RqkDBHA7r4hej3K9A==",
      "dev": true,
      "funding": [
        {
          "type": "github",
          "url": "https://github.com/sponsors/feross"
        },
        {
          "type": "patreon",
          "url": "https://www.patreon.com/feross"
        },
        {
          "type": "consulting",
          "url": "https://feross.org/support"
        }
      ],
      "license": "MIT"
    },
    "node_modules/react": {
      "version": "19.3.1",
      "resolved": "https://registry.npmjs.org/react/-/react-19.3.1.tgz",
      "integrity": "sha512-QNhWdt7nrgVWWQG58QuGsAR3jv3Hbe4mb4vz7w2csnHavciZJgda1CPNaldF6eVxv90ud3jUXpKlHL69gO38yw==",
      "license": "MIT",
      "engines": {
        "node": ">=0.10.0"
      }
    },
    "node_modules/react-dom": {
      "version": "19.3.1",
      "resolved": "https://registry.npmjs.org/react-dom/-/react-dom-19.3.1.tgz",
      "integrity": "sha512-Y0bARz53lhEC1NMCASs0/j+faB/zqt3R8hpvg1e8+61ZVJ4UL0UdC4cBbXfZMcIuhrfgeILTLe+ZeBCavQPtKQ==",
      "license": "MIT",
      "dependencies": {
        "scheduler": "^0.28.0"
      },
      "peerDependencies": {
        "react": "^19.3.1"
      }
    },
    "node_modules/react-is": {
      "version": "17.0.2",
      "resolved": "https://registry.npmjs.org/react-is/-/react-is-17.0.2.tgz",
      "integrity": "sha512-w2GsyukL62IJnlaff/nRegPQR94C/XXamvMWmSHRJ4y7Ts/4ocGRmTHvOs8PSE6pB3dWOrD/nueuU5sduBsQ4w==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/reflect.getprototypeof": {
      "version": "1.0.10",
      "resolved": "https://registry.npmjs.org/reflect.getprototypeof/-/reflect.getprototypeof-1.0.10.tgz",
      "integrity": "sha512-00o4I+DVrefhv+nX0ulyi3biSHCPDe+yLv5o/p6d/UVlirijB8E16FtfwSAi4g3tcqrQ4lRAqQSoFEZJehYEcw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.8",
        "define-properties": "^1.2.1",
        "es-abstract": "^1.23.9",
        "es-errors": "^1.3.0",
        "es-object-atoms": "^1.0.0",
        "get-intrinsic": "^1.2.7",
        "get-proto": "^1.0.1",
        "which-builtin-type": "^1.2.1"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/regexp.prototype.flags": {
      "version": "1.5.4",
      "resolved": "https://registry.npmjs.org/regexp.prototype.flags/-/regexp.prototype.flags-1.5.4.tgz",
      "integrity": "sha512-dYqgNSZbDwkaJ2ceRd9ojCGjBq+mOm9LmtXnAnEGyHhN/5R7iDW2TRw3h+o/jCFxus3P2LfWIIiwowAjANm7IA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.8",
        "define-properties": "^1.2.1",
        "es-errors": "^1.3.0",
        "get-proto": "^1.0.1",
        "gopd": "^1.2.0",
        "set-function-name": "^2.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/resolve": {
      "version": "2.0.0-next.7",
      "resolved": "https://registry.npmjs.org/resolve/-/resolve-2.0.0-next.7.tgz",
      "integrity": "sha512-tqt+NBWwyaMgw3zDsnygx4CByWjQEJHOPMdslYhppaQSJUtL/D4JO9CcBBlhPoI8lz9oJIDXkwXfhF4aWqP8xQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "es-errors": "^1.3.0",
        "is-core-module": "^2.16.2",
        "node-exports-info": "^1.6.0",
        "object-keys": "^1.1.1",
        "path-parse": "^1.0.7",
        "supports-preserve-symlinks-flag": "^1.0.0"
      },
      "bin": {
        "resolve": "bin/resolve"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/resolve-from": {
      "version": "4.0.0",
      "resolved": "https://registry.npmjs.org/resolve-from/-/resolve-from-4.0.0.tgz",
      "integrity": "sha512-pb/MYmXstAkysRFx8piNI1tGFNQIFA3vkE3Gq4EuA1dF6gHp/+vgZqsCGJapvy8N3Q+4o7FwvquPJcnZ7RYy4g==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=4"
      }
    },
    "node_modules/resolve-pkg-maps": {
      "version": "1.0.0",
      "resolved": "https://registry.npmjs.org/resolve-pkg-maps/-/resolve-pkg-maps-1.0.0.tgz",
      "integrity": "sha512-seS2Tj26TBVOC2NIc2rOe2y2ZO7efxITtLZcGSOnHHNOQ7CkiUBfw0Iw2ck6xkIhPwLhKNLS8BO+hEpngQlqzw==",
      "dev": true,
      "license": "MIT",
      "funding": {
        "url": "https://github.com/privatenumber/resolve-pkg-maps?sponsor=1"
      }
    },
    "node_modules/reusify": {
      "version": "1.1.0",
      "resolved": "https://registry.npmjs.org/reusify/-/reusify-1.1.0.tgz",
      "integrity": "sha512-g6QUff04oZpHs0eG5p83rFLhHeV00ug/Yf9nZM6fLeUrPguBTkTQOdpAWWspMh55TZfVQDPaN3NQJfbVRAxdIw==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "iojs": ">=1.0.0",
        "node": ">=0.10.0"
      }
    },
    "node_modules/rolldown": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/rolldown/-/rolldown-1.6.0.tgz",
      "integrity": "sha512-H0C5vEUKNnSf+RE2ZAx4VHMOX8taWVXwTaQTXVvluKxJyew/IBeyK+WzAIobk4CkV7RGkxb43SVnggpsk4O3MQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@oxc-project/types": "=0.164.0",
        "@rolldown/pluginutils": "^1.0.0"
      },
      "bin": {
        "rolldown": "bin/cli.mjs"
      },
      "engines": {
        "node": "^20.19.0 || >=22.12.0"
      },
      "optionalDependencies": {
        "@rolldown/binding-android-arm-eabi": "1.6.0",
        "@rolldown/binding-android-arm64": "1.6.0",
        "@rolldown/binding-darwin-arm64": "1.6.0",
        "@rolldown/binding-darwin-x64": "1.6.0",
        "@rolldown/binding-freebsd-x64": "1.6.0",
        "@rolldown/binding-linux-arm-gnueabihf": "1.6.0",
        "@rolldown/binding-linux-arm64-gnu": "1.6.0",
        "@rolldown/binding-linux-arm64-musl": "1.6.0",
        "@rolldown/binding-linux-ppc64-gnu": "1.6.0",
        "@rolldown/binding-linux-s390x-gnu": "1.6.0",
        "@rolldown/binding-linux-x64-gnu": "1.6.0",
        "@rolldown/binding-linux-x64-musl": "1.6.0",
        "@rolldown/binding-openharmony-arm64": "1.6.0",
        "@rolldown/binding-wasm32-wasi": "1.6.0",
        "@rolldown/binding-win32-arm64-msvc": "1.6.0",
        "@rolldown/binding-win32-x64-msvc": "1.6.0"
      }
    },
    "node_modules/run-parallel": {
      "version": "1.2.0",
      "resolved": "https://registry.npmjs.org/run-parallel/-/run-parallel-1.2.0.tgz",
      "integrity": "sha512-5l4VyZR86LZ/lDxZTR6jqL8AFE2S0IFLMP26AbjsLVADxHdhB/c0GUsH+y39UfCi3dzz8OlQuPmnaJOMoDHQBA==",
      "dev": true,
      "funding": [
        {
          "type": "github",
          "url": "https://github.com/sponsors/feross"
        },
        {
          "type": "patreon",
          "url": "https://www.patreon.com/feross"
        },
        {
          "type": "consulting",
          "url": "https://feross.org/support"
        }
      ],
      "license": "MIT",
      "dependencies": {
        "queue-microtask": "^1.2.2"
      }
    },
    "node_modules/safe-array-concat": {
      "version": "1.1.4",
      "resolved": "https://registry.npmjs.org/safe-array-concat/-/safe-array-concat-1.1.4.tgz",
      "integrity": "sha512-wtZlHyOje6OZTGqAoaDKxFkgRtkF9CnHAVnCHKfuj200wAgL+bSJhdsCD2l0Qx/2ekEXjPWcyKkfGb5CPboslg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.9",
        "call-bound": "^1.0.4",
        "get-intrinsic": "^1.3.0",
        "has-symbols": "^1.1.0",
        "isarray": "^2.0.5"
      },
      "engines": {
        "node": ">=0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/safe-push-apply": {
      "version": "1.0.0",
      "resolved": "https://registry.npmjs.org/safe-push-apply/-/safe-push-apply-1.0.0.tgz",
      "integrity": "sha512-iKE9w/Z7xCzUMIZqdBsp6pEQvwuEebH4vdpjcDWnyzaI6yl6O9FHvVpmGelvEHNsoY6wGblkxR6Zty/h00WiSA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "es-errors": "^1.3.0",
        "isarray": "^2.0.5"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/safe-regex-test": {
      "version": "1.1.0",
      "resolved": "https://registry.npmjs.org/safe-regex-test/-/safe-regex-test-1.1.0.tgz",
      "integrity": "sha512-x/+Cz4YrimQxQccJf5mKEbIa1NzeCRNI5Ecl/ekmlYaampdNLPalVyIcCZNNH3MvmqBugV5TMYZXv0ljslUlaw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.2",
        "es-errors": "^1.3.0",
        "is-regex": "^1.2.1"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/saxes": {
      "version": "6.0.0",
      "resolved": "https://registry.npmjs.org/saxes/-/saxes-6.0.0.tgz",
      "integrity": "sha512-xAg7SOnEhrm5zI3puOOKyy1OMcMlIJZYNJY7xLBwSze0UjhPLnWfj2GF2EpT0jmzaJKIWKHLsaSSajf35bcYnA==",
      "dev": true,
      "license": "ISC",
      "dependencies": {
        "xmlchars": "^2.2.0"
      },
      "engines": {
        "node": ">=v12.22.7"
      }
    },
    "node_modules/scheduler": {
      "version": "0.28.0",
      "resolved": "https://registry.npmjs.org/scheduler/-/scheduler-0.28.0.tgz",
      "integrity": "sha512-juorfCmIkIw8tT+p5BXSm6PJjQF/ycEYmKyzURCIt/RaZIhL+PulbQ9Yu2z1HdOJDdqDTlxA1+xKBmHXJsczAw==",
      "license": "MIT"
    },
    "node_modules/semver": {
      "version": "6.3.2",
      "resolved": "https://registry.npmjs.org/semver/-/semver-6.3.2.tgz",
      "integrity": "sha512-GYrCADwpu6yV5OAvchkQ27Z5wwMxWAEMg5NNWjyHh/5DboFFqbdbvYNIvZouQpxXyeMPoTOh0vdPYKlf0ZswdQ==",
      "dev": true,
      "license": "ISC",
      "bin": {
        "semver": "bin/semver.js"
      }
    },
    "node_modules/set-function-length": {
      "version": "1.2.2",
      "resolved": "https://registry.npmjs.org/set-function-length/-/set-function-length-1.2.2.tgz",
      "integrity": "sha512-pgRc4hJ4/sNjWCSS9AmnS40x3bNMDTknHgL5UaMBTMyJnU90EgWh1Rz+MC9eFu4BuN/UwZjKQuY/1v3rM7HMfg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "define-data-property": "^1.1.4",
        "es-errors": "^1.3.0",
        "function-bind": "^1.1.2",
        "get-intrinsic": "^1.2.4",
        "gopd": "^1.0.1",
        "has-property-descriptors": "^1.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/set-function-name": {
      "version": "2.0.2",
      "resolved": "https://registry.npmjs.org/set-function-name/-/set-function-name-2.0.2.tgz",
      "integrity": "sha512-7PGFlmtwsEADb0WYyvCMa1t+yke6daIG4Wirafur5kcf+MhUnPms1UeR0CKQdTZD81yESwMHbtn+TR+dMviakQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "define-data-property": "^1.1.4",
        "es-errors": "^1.3.0",
        "functions-have-names": "^1.2.3",
        "has-property-descriptors": "^1.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/set-proto": {
      "version": "1.0.0",
      "resolved": "https://registry.npmjs.org/set-proto/-/set-proto-1.0.0.tgz",
      "integrity": "sha512-RJRdvCo6IAnPdsvP/7m6bsQqNnn1FCBX5ZNtFL98MmFF/4xAIJTIg1YbHW5DC2W5SKZanrC6i4HsJqlajw/dZw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "dunder-proto": "^1.0.1",
        "es-errors": "^1.3.0",
        "es-object-atoms": "^1.0.0"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/sharp": {
      "version": "0.35.6",
      "resolved": "https://registry.npmjs.org/sharp/-/sharp-0.35.6.tgz",
      "integrity": "sha512-6MTx2/BiKtKIqmYG49Rovjaw9pSk/CM8w4Dy6gMCPFKw+ZpK/icwIJQnEGlkIzCR+HS4arUBzxNM6sE9CgNyeA==",
      "license": "Apache-2.0",
      "optional": true,
      "dependencies": {
        "@img/colour": "^1.1.0",
        "detect-libc": "^2.1.2",
        "semver": "^7.8.6"
      },
      "engines": {
        "node": ">=20.9.0"
      },
      "funding": {
        "url": "https://opencollective.com/libvips"
      },
      "optionalDependencies": {
        "@img/sharp-darwin-arm64": "0.35.6",
        "@img/sharp-darwin-x64": "0.35.6",
        "@img/sharp-freebsd-wasm32": "0.35.6",
        "@img/sharp-libvips-darwin-arm64": "1.3.5",
        "@img/sharp-libvips-darwin-x64": "1.3.5",
        "@img/sharp-libvips-linux-arm": "1.3.5",
        "@img/sharp-libvips-linux-arm64": "1.3.5",
        "@img/sharp-libvips-linux-ppc64": "1.3.5",
        "@img/sharp-libvips-linux-riscv64": "1.3.5",
        "@img/sharp-libvips-linux-s390x": "1.3.5",
        "@img/sharp-libvips-linux-x64": "1.3.5",
        "@img/sharp-libvips-linuxmusl-arm64": "1.3.5",
        "@img/sharp-libvips-linuxmusl-x64": "1.3.5",
        "@img/sharp-linux-arm": "0.35.6",
        "@img/sharp-linux-arm64": "0.35.6",
        "@img/sharp-linux-ppc64": "0.35.6",
        "@img/sharp-linux-riscv64": "0.35.6",
        "@img/sharp-linux-s390x": "0.35.6",
        "@img/sharp-linux-x64": "0.35.6",
        "@img/sharp-linuxmusl-arm64": "0.35.6",
        "@img/sharp-linuxmusl-x64": "0.35.6",
        "@img/sharp-webcontainers-wasm32": "0.35.6",
        "@img/sharp-win32-arm64": "0.35.6",
        "@img/sharp-win32-ia32": "0.35.6",
        "@img/sharp-win32-x64": "0.35.6"
      },
      "peerDependenciesMeta": {
        "@types/node": {
          "optional": true
        }
      }
    },
    "node_modules/sharp/node_modules/semver": {
      "version": "7.8.6",
      "resolved": "https://registry.npmjs.org/semver/-/semver-7.8.6.tgz",
      "integrity": "sha512-9lpSSU4Mly3mrtruwLs1eLK6+gzbzqeBFwRNjIjE+9LuDpWdYctrQlQ3ej1Ilgi7gknpsTRnPoLP8DpCHqHIJw==",
      "license": "ISC",
      "optional": true,
      "bin": {
        "semver": "bin/semver.js"
      },
      "engines": {
        "node": ">=10"
      }
    },
    "node_modules/shebang-command": {
      "version": "2.0.0",
      "resolved": "https://registry.npmjs.org/shebang-command/-/shebang-command-2.0.0.tgz",
      "integrity": "sha512-kHxr2zZpYtdmrN1qDjrrX/Z1rR1kG8Dx+gkpK1G4eXmvXswmcE1hTWBWYUzlraYw1/yZp6YuDY77YtvbN0dmDA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "shebang-regex": "^3.0.0"
      },
      "engines": {
        "node": ">=8"
      }
    },
    "node_modules/shebang-regex": {
      "version": "3.0.0",
      "resolved": "https://registry.npmjs.org/shebang-regex/-/shebang-regex-3.0.0.tgz",
      "integrity": "sha512-7++dFhtcx3353uBaq8DDR4NuxBetBzC7ZQOhmTQInHEd6bSrXdiEyzCvG07Z44UYdLShWUyXt5M/yhz8ekcb1A==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=8"
      }
    },
    "node_modules/side-channel": {
      "version": "1.1.1",
      "resolved": "https://registry.npmjs.org/side-channel/-/side-channel-1.1.1.tgz",
      "integrity": "sha512-6x6dK6zJdpTzF4sQeNYxwtvBzf6Eg4GtlesS94HOvTudUeyK2WXAaIfmDgsyslYrRBeFIlsi54AYsFGUuhmvrQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "es-errors": "^1.3.0",
        "object-inspect": "^1.13.4",
        "side-channel-list": "^1.0.1",
        "side-channel-map": "^1.0.1",
        "side-channel-weakmap": "^1.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/side-channel-list": {
      "version": "1.0.1",
      "resolved": "https://registry.npmjs.org/side-channel-list/-/side-channel-list-1.0.1.tgz",
      "integrity": "sha512-mjn/0bi/oUURjc5Xl7IaWi/OJJJumuoJFQJfDDyO46+hBWsfaVM65TBHq2eoZBhzl9EchxOijpkbRC8SVBQU0w==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "es-errors": "^1.3.0",
        "object-inspect": "^1.13.4"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/side-channel-map": {
      "version": "1.0.1",
      "resolved": "https://registry.npmjs.org/side-channel-map/-/side-channel-map-1.0.1.tgz",
      "integrity": "sha512-VCjCNfgMsby3tTdo02nbjtM/ewra6jPHmpThenkTYh8pG9ucZ/1P8So4u4FGBek/BjpOVsDCMoLA/iuBKIFXRA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.2",
        "es-errors": "^1.3.0",
        "get-intrinsic": "^1.2.5",
        "object-inspect": "^1.13.3"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/side-channel-weakmap": {
      "version": "1.0.2",
      "resolved": "https://registry.npmjs.org/side-channel-weakmap/-/side-channel-weakmap-1.0.2.tgz",
      "integrity": "sha512-WPS/HvHQTYnHisLo9McqBHOJk2FkHO/tlpvldyrnem4aeQp4hai3gythswg6p01oSoTl58rcpiFAjF2br2Ak2A==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.2",
        "es-errors": "^1.3.0",
        "get-intrinsic": "^1.2.5",
        "object-inspect": "^1.13.3",
        "side-channel-map": "^1.0.1"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/siginfo": {
      "version": "2.0.0",
      "resolved": "https://registry.npmjs.org/siginfo/-/siginfo-2.0.0.tgz",
      "integrity": "sha512-ybx0WO1/8bSBLEWXZvEd7gMW3Sn3JFlW3TvX1nREbDLRNQNaeNN8WK0meBwPdAaOI7TtRRRJn/Es1zhrrCHu7g==",
      "dev": true,
      "license": "ISC"
    },
    "node_modules/source-map-js": {
      "version": "1.3.0",
      "resolved": "https://registry.npmjs.org/source-map-js/-/source-map-js-1.3.0.tgz",
      "integrity": "sha512-pdUVfIWcK0kCgK831ibqkZDcL7I9zljjOu0TQFnA+fiQ6y1CYqYB7RkTOHHO45FGMg5P/Mvk/+4ToQ7gAYAL5Q==",
      "license": "BSD-3-Clause",
      "engines": {
        "node": ">=6.0.0"
      }
    },
    "node_modules/stable-hash": {
      "version": "0.0.5",
      "resolved": "https://registry.npmjs.org/stable-hash/-/stable-hash-0.0.5.tgz",
      "integrity": "sha512-+L3ccpzibovGXFK+Ap/f8LOS0ahMrHTf3xu7mMLSpEGU0EO9ucaysSylKo9eRDFNhWve/y275iPmIZ4z39a9iA==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/stackback": {
      "version": "0.0.2",
      "resolved": "https://registry.npmjs.org/stackback/-/stackback-0.0.2.tgz",
      "integrity": "sha512-1XMJE5fQo1jGH6Y/7ebnwPOBEkIEnT4QF32d5R1+VXdXveM0IBMJt8zfaxX1P3QhVwrYe+576+jkANtSS2mBbw==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/std-env": {
      "version": "4.3.0",
      "resolved": "https://registry.npmjs.org/std-env/-/std-env-4.3.0.tgz",
      "integrity": "sha512-OtU/EgQ1kIm5KwqQpBC6ZEMXrZRui11w8zgfTWp8cdO9B8OaPsbA8bTHO2P+HNo1VlUTGMVBwPhydu6poeXiag==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/stop-iteration-iterator": {
      "version": "1.1.0",
      "resolved": "https://registry.npmjs.org/stop-iteration-iterator/-/stop-iteration-iterator-1.1.0.tgz",
      "integrity": "sha512-eLoXW/DHyl62zxY4SCaIgnRhuMr6ri4juEYARS8E6sCEqzKpOiE521Ucofdx+KnDZl5xmvGYaaKCk5FEOxJCoQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "es-errors": "^1.3.0",
        "internal-slot": "^1.1.0"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/string.prototype.includes": {
      "version": "2.0.1",
      "resolved": "https://registry.npmjs.org/string.prototype.includes/-/string.prototype.includes-2.0.1.tgz",
      "integrity": "sha512-o7+c9bW6zpAdJHTtujeePODAhkuicdAryFsfVKwA+wGw89wJ4GTY484WTucM9hLtDEOpOvI+aHnzqnC5lHp4Rg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.7",
        "define-properties": "^1.2.1",
        "es-abstract": "^1.23.3"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/string.prototype.matchall": {
      "version": "4.1.0",
      "resolved": "https://registry.npmjs.org/string.prototype.matchall/-/string.prototype.matchall-4.1.0.tgz",
      "integrity": "sha512-tHNHTxInrYLCga9O9YGxWA3G9/nnzQw8UGAyqGx3Ar1pSTTzIuM4woFSq4SowkXCjJIwq5sIiQvEfRI9tCH1qQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.9",
        "call-bound": "^1.0.4",
        "define-properties": "^1.2.1",
        "es-abstract": "^1.24.2",
        "es-errors": "^1.3.0",
        "es-object-atoms": "^1.1.2",
        "get-intrinsic": "^1.3.0",
        "gopd": "^1.2.0",
        "has-symbols": "^1.1.0",
        "internal-slot": "^1.1.0",
        "regexp.prototype.flags": "^1.5.4",
        "set-function-name": "^2.0.2",
        "side-channel": "^1.1.1"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/string.prototype.repeat": {
      "version": "1.0.0",
      "resolved": "https://registry.npmjs.org/string.prototype.repeat/-/string.prototype.repeat-1.0.0.tgz",
      "integrity": "sha512-0u/TldDbKD8bFCQ/4f5+mNRrXwZ8hg2w7ZR8wa16e8z9XpePWl3eGEcUD0OXpEH/VJH/2G3gjUtR3ZOiBe2S/w==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "define-properties": "^1.1.3",
        "es-abstract": "^1.17.5"
      }
    },
    "node_modules/string.prototype.trim": {
      "version": "1.2.11",
      "resolved": "https://registry.npmjs.org/string.prototype.trim/-/string.prototype.trim-1.2.11.tgz",
      "integrity": "sha512-PwvK7BU+CMTJGYQCTZb5RWXIML92lftJLhQz1tBzgKiqGxJaMlBAa48POXaNAC2s4y8jr3EFqrkF9+44neS46w==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.9",
        "call-bound": "^1.0.4",
        "define-data-property": "^1.1.4",
        "define-properties": "^1.2.1",
        "es-abstract": "^1.24.2",
        "es-object-atoms": "^1.1.2",
        "has-property-descriptors": "^1.0.2",
        "safe-regex-test": "^1.1.0"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/string.prototype.trimend": {
      "version": "1.0.10",
      "resolved": "https://registry.npmjs.org/string.prototype.trimend/-/string.prototype.trimend-1.0.10.tgz",
      "integrity": "sha512-2+3aDAOmPTmuFwjDnmJG2ctEkQKVki7vOSqaxkv42Mowj1V6PnvuwFCRrR5lChUux1TBskPjfkeTOhqczDMxTw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.9",
        "call-bound": "^1.0.4",
        "define-properties": "^1.2.1",
        "es-object-atoms": "^1.1.2"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/string.prototype.trimstart": {
      "version": "1.0.8",
      "resolved": "https://registry.npmjs.org/string.prototype.trimstart/-/string.prototype.trimstart-1.0.8.tgz",
      "integrity": "sha512-UXSH262CSZY1tfu3G3Secr6uGLCFVPMhIqHjlgCUtCCcgihYc/xKs9djMTMUOb2j1mVSeU8EU6NWc/iQKU6Gfg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.7",
        "define-properties": "^1.2.1",
        "es-object-atoms": "^1.0.0"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/strip-bom": {
      "version": "3.0.0",
      "resolved": "https://registry.npmjs.org/strip-bom/-/strip-bom-3.0.0.tgz",
      "integrity": "sha512-vavAMRXOgBVNF6nyEEmL3DBK19iRpDcoIwW+swQ+CbGiu7lju6t+JklA1MHweoWtadgt4ISVUsXLyDq34ddcwA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=4"
      }
    },
    "node_modules/strip-json-comments": {
      "version": "3.1.1",
      "resolved": "https://registry.npmjs.org/strip-json-comments/-/strip-json-comments-3.1.1.tgz",
      "integrity": "sha512-6fPc+R4ihwqP6N/aIv2f1gMH8lOVtWQHoqC4yK6oSDVVocumAsfCqjkXnqiYMhmMwS/mEHLp7Vehlt3ql6lEig==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=8"
      },
      "funding": {
        "url": "https://github.com/sponsors/sindresorhus"
      }
    },
    "node_modules/styled-jsx": {
      "version": "5.1.6",
      "resolved": "https://registry.npmjs.org/styled-jsx/-/styled-jsx-5.1.6.tgz",
      "integrity": "sha512-qSVyDTeMotdvQYoHWLNGwRFJHC+i+ZvdBRYosOFgC+Wg1vx4frN2/RG/NA7SYqqvKNLf39P2LSRA2pu6n0XYZA==",
      "license": "MIT",
      "dependencies": {
        "client-only": "0.0.1"
      },
      "engines": {
        "node": ">= 12.0.0"
      },
      "peerDependencies": {
        "react": ">= 16.8.0 || 17.x.x || ^18.0.0-0 || ^19.0.0-0"
      },
      "peerDependenciesMeta": {
        "@babel/core": {
          "optional": true
        },
        "babel-plugin-macros": {
          "optional": true
        }
      }
    },
    "node_modules/supports-color": {
      "version": "7.2.0",
      "resolved": "https://registry.npmjs.org/supports-color/-/supports-color-7.2.0.tgz",
      "integrity": "sha512-qpCAvRl9stuOHveKsn7HncJRvv501qIacKzQlO/+Lwxc9+0q2wLyv4Dfvt80/DPn2pqOBsJdDiogXGR9+OvwRw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "has-flag": "^4.0.0"
      },
      "engines": {
        "node": ">=8"
      }
    },
    "node_modules/supports-preserve-symlinks-flag": {
      "version": "1.0.0",
      "resolved": "https://registry.npmjs.org/supports-preserve-symlinks-flag/-/supports-preserve-symlinks-flag-1.0.0.tgz",
      "integrity": "sha512-ot0WnXS9fgdkgIcePe6RHNk1WA8+muPa6cSjeR3V8K27q9BB1rTE3R1p7Hv0z1ZyAc8s6Vvv8DIyWf681MAt0w==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/tailwindcss": {
      "version": "4.3.5",
      "resolved": "https://registry.npmjs.org/tailwindcss/-/tailwindcss-4.3.5.tgz",
      "integrity": "sha512-FcQk9BuffmEHJP2G0XmB2SplU1aLTI7j07Kunk+U74Ny+XiWOtzXz9aujFZ/avntw1e2cOv/3PkgzflQ7gX2vQ==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/tapable": {
      "version": "2.3.6",
      "resolved": "https://registry.npmjs.org/tapable/-/tapable-2.3.6.tgz",
      "integrity": "sha512-PLvwBVHOkT+I3o03s88ZTNf9xid1+7kS5qGKxIXUsC8iEfpmvRYCzptLiajDcpbS8tVmMUlAFQk9NdgF1UUQWA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=6"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/webpack"
      }
    },
    "node_modules/tinybench": {
      "version": "2.9.0",
      "resolved": "https://registry.npmjs.org/tinybench/-/tinybench-2.9.0.tgz",
      "integrity": "sha512-0+DUvqWMValLmha6lr4kD8iAMK1HzV0/aKnCtWb9v9641TnP/MFb7Pc2bxoxQjTXAErryXVgUOfv2YqNllqGeg==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/tinyexec": {
      "version": "1.6.0",
      "resolved": "https://registry.npmjs.org/tinyexec/-/tinyexec-1.6.0.tgz",
      "integrity": "sha512-0NVlXz0MHQ2c6UkCEgasj3w0M8hMj3KBF1Gy35yH0yJtOowfcoRj3pei9jZYJz5a4Z4MMLL/S7/5d2Tg0fX4Cw==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=18"
      }
    },
    "node_modules/tinyglobby": {
      "version": "0.2.17",
      "resolved": "https://registry.npmjs.org/tinyglobby/-/tinyglobby-0.2.17.tgz",
      "integrity": "sha512-wXR/dYpcqKmfWpEdZjiKJOwCNFndD0DMnrW/cYjVGttEkBfVgcLFHoNrlj47mjOVic9yyNu65alsgF4NQyTa2g==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "fdir": "^6.5.0",
        "picomatch": "^4.0.4"
      },
      "engines": {
        "node": ">=12.0.0"
      },
      "funding": {
        "url": "https://github.com/sponsors/SuperchupuDev"
      }
    },
    "node_modules/tinyglobby/node_modules/fdir": {
      "version": "6.5.0",
      "resolved": "https://registry.npmjs.org/fdir/-/fdir-6.5.0.tgz",
      "integrity": "sha512-tIbYtZbucOs0BRGqPJkshJUYdL+SDH7dVM8gjy+ERp3WAUjLEFJE+02kanyHtwjWOnwrKYBiwAmM0p4kLJAnXg==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=12.0.0"
      },
      "peerDependencies": {
        "picomatch": "^3 || ^4"
      },
      "peerDependenciesMeta": {
        "picomatch": {
          "optional": true
        }
      }
    },
    "node_modules/tinyglobby/node_modules/picomatch": {
      "version": "4.0.7",
      "resolved": "https://registry.npmjs.org/picomatch/-/picomatch-4.0.7.tgz",
      "integrity": "sha512-qcJu88Q2IWqJsDD529JKMdwGm/dvInW4HvQnRwiH9JtihJvzGOscDtHE3x1pBKeUOTysQ8kVmLnJ2kJu7yhcGA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=12"
      },
      "funding": {
        "url": "https://github.com/sponsors/jonschlinkert"
      }
    },
    "node_modules/tinyrainbow": {
      "version": "3.2.1",
      "resolved": "https://registry.npmjs.org/tinyrainbow/-/tinyrainbow-3.2.1.tgz",
      "integrity": "sha512-r3yUlyWK2Y942xGPwo7OOb0Qsb6/XtFfcyZxbCbvHjhg5BsyjbWwaWIrubnOprzT22aJQo5JgC4ChRlg6AscgA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=14.0.0"
      }
    },
    "node_modules/tldts": {
      "version": "7.6.10",
      "resolved": "https://registry.npmjs.org/tldts/-/tldts-7.6.10.tgz",
      "integrity": "sha512-wtF8fVtodOhD/V/JmDIE9HrE1y6tTaLWlCQXHiJ3C7dMEMQqd6QPVMnY4zHlYaLwHZ27vrNSMkb2HAGgPobH7Q==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "tldts-core": "^7.6.10"
      },
      "bin": {
        "tldts": "bin/cli.js"
      }
    },
    "node_modules/tldts-core": {
      "version": "7.6.10",
      "resolved": "https://registry.npmjs.org/tldts-core/-/tldts-core-7.6.10.tgz",
      "integrity": "sha512-vzgx1/xfJPXPeq9CsQn1iWvAAlwRiMuy62EXUNo8Sxgb5T2BHKhSt0uFLmx0OCTIECZS5qwaRz1IdolM4UneRA==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/to-regex-range": {
      "version": "5.0.1",
      "resolved": "https://registry.npmjs.org/to-regex-range/-/to-regex-range-5.0.1.tgz",
      "integrity": "sha512-65P7iz6X5yEr1cwcgvQxbbIw7Uk3gOy5dIdtZ4rDveLqhrdJP+Li/Hx6tyK0NEb+2GCyneCMJiGqrADCSNk8sQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "is-number": "^7.0.0"
      },
      "engines": {
        "node": ">=8.0"
      }
    },
    "node_modules/tough-cookie": {
      "version": "6.1.1",
      "resolved": "https://registry.npmjs.org/tough-cookie/-/tough-cookie-6.1.1.tgz",
      "integrity": "sha512-rc1lW5ADTz0l5vDXcz/9SU9ud2n5c3eNyDHOaQjf1Qxiu6F4s/DcyCDRsRQ1E2jrgxrS9ig3WhK50nZtuoQ0Dw==",
      "dev": true,
      "license": "BSD-3-Clause",
      "dependencies": {
        "tldts": "^7.0.5"
      },
      "engines": {
        "node": ">=16"
      }
    },
    "node_modules/tr46": {
      "version": "7.0.0",
      "resolved": "https://registry.npmjs.org/tr46/-/tr46-7.0.0.tgz",
      "integrity": "sha512-BcDSDW+SIGWVOns1Zm6Yg91q9AEj7eaID0QDY9oIqJD1A8dscNwMcl9Sms2DeuWCNov1X0/oXanHGYQBSLwZsg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "punycode": "^2.3.1"
      },
      "engines": {
        "node": "^22.14.0 || >=24.0.0"
      }
    },
    "node_modules/ts-api-utils": {
      "version": "2.5.0",
      "resolved": "https://registry.npmjs.org/ts-api-utils/-/ts-api-utils-2.5.0.tgz",
      "integrity": "sha512-OJ/ibxhPlqrMM0UiNHJ/0CKQkoKF243/AEmplt3qpRgkW8VG7IfOS41h7V8TjITqdByHzrjcS/2si+y4lIh8NA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=18.12"
      },
      "peerDependencies": {
        "typescript": ">=4.8.4"
      }
    },
    "node_modules/tsconfig-paths": {
      "version": "3.15.0",
      "resolved": "https://registry.npmjs.org/tsconfig-paths/-/tsconfig-paths-3.15.0.tgz",
      "integrity": "sha512-2Ac2RgzDe/cn48GvOe3M+o82pEFewD3UPbyoUHHdKasHwJKjds4fLXWf/Ux5kATBKN20oaFGu+jbElp1pos0mg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@types/json5": "^0.0.29",
        "json5": "^1.0.2",
        "minimist": "^1.2.6",
        "strip-bom": "^3.0.0"
      }
    },
    "node_modules/tsconfig-paths/node_modules/json5": {
      "version": "1.0.2",
      "resolved": "https://registry.npmjs.org/json5/-/json5-1.0.2.tgz",
      "integrity": "sha512-g1MWMLBiz8FKi1e4w0UyVL3w+iJceWAFBAaBnnGKOpNa5f8TLktkbre1+s6oICydWAm+HRUGTmI+//xv2hvXYA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "minimist": "^1.2.0"
      },
      "bin": {
        "json5": "lib/cli.js"
      }
    },
    "node_modules/tslib": {
      "version": "2.9.1",
      "resolved": "https://registry.npmjs.org/tslib/-/tslib-2.9.1.tgz",
      "integrity": "sha512-a4Ux9VKuIMHsOS7ENbEq6hK2ZGYIT27Rtl0E4eD9KqwxhKiQeMZE/9xb3IdYwWaSOyIBQLExhQgXDTYoiCxnWA==",
      "license": "0BSD",
      "optional": true
    },
    "node_modules/type-check": {
      "version": "0.4.0",
      "resolved": "https://registry.npmjs.org/type-check/-/type-check-0.4.0.tgz",
      "integrity": "sha512-XleUoc9uwGXqjWwXaUTZAmzMcFZ5858QA2vvx1Ur5xIcixXIP+8LnFDgRplU30us6teqdlskFfu+ae4K79Ooew==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "prelude-ls": "^1.2.1"
      },
      "engines": {
        "node": ">= 0.8.0"
      }
    },
    "node_modules/typed-array-buffer": {
      "version": "1.0.3",
      "resolved": "https://registry.npmjs.org/typed-array-buffer/-/typed-array-buffer-1.0.3.tgz",
      "integrity": "sha512-nAYYwfY3qnzX30IkA6AQZjVbtK6duGontcQm1WSG1MD94YLqK0515GNApXkoxKOWMusVssAHWLh9SeaoefYFGw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.3",
        "es-errors": "^1.3.0",
        "is-typed-array": "^1.1.14"
      },
      "engines": {
        "node": ">= 0.4"
      }
    },
    "node_modules/typed-array-byte-length": {
      "version": "1.0.3",
      "resolved": "https://registry.npmjs.org/typed-array-byte-length/-/typed-array-byte-length-1.0.3.tgz",
      "integrity": "sha512-BaXgOuIxz8n8pIq3e7Atg/7s+DpiYrxn4vdot3w9KbnBhcRQq6o3xemQdIfynqSeXeDrF32x+WvfzmOjPiY9lg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.8",
        "for-each": "^0.3.3",
        "gopd": "^1.2.0",
        "has-proto": "^1.2.0",
        "is-typed-array": "^1.1.14"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/typed-array-byte-offset": {
      "version": "1.0.5",
      "resolved": "https://registry.npmjs.org/typed-array-byte-offset/-/typed-array-byte-offset-1.0.5.tgz",
      "integrity": "sha512-0FHJvLPqZ7KJzp17O13jfsAjsqazgrxBu2zEK95PmUz8lv2+GjRuxUInCr2Rk9Dms3ihN21zJ929ZO43yJ95QQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "available-typed-arrays": "^1.0.7",
        "call-bind": "^1.0.9",
        "for-each": "^0.3.5",
        "gopd": "^1.2.0",
        "is-typed-array": "^1.1.15",
        "reflect.getprototypeof": "^1.0.10"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/typed-array-length": {
      "version": "1.0.8",
      "resolved": "https://registry.npmjs.org/typed-array-length/-/typed-array-length-1.0.8.tgz",
      "integrity": "sha512-phPGCwqr2+Qo0fwniCE8e4pKnGu/yFb5nD5Y8bf0EEeiI5GklnACYA9GFy/DrAeRrKHXvHn+1SUsOWgJp6RO+g==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bind": "^1.0.9",
        "for-each": "^0.3.5",
        "gopd": "^1.2.0",
        "is-typed-array": "^1.1.15",
        "possible-typed-array-names": "^1.1.0",
        "reflect.getprototypeof": "^1.0.10"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/typescript": {
      "version": "5.9.3",
      "resolved": "https://registry.npmjs.org/typescript/-/typescript-5.9.3.tgz",
      "integrity": "sha512-jl1vZzPDinLr9eUt3J/t7V6FgNEw9QjvBPdysz9KfQDD41fQrC2Y4vKQdiaUpFT4bXlb1RHhLpp8wtm6M5TgSw==",
      "dev": true,
      "license": "Apache-2.0",
      "bin": {
        "tsc": "bin/tsc",
        "tsserver": "bin/tsserver"
      },
      "engines": {
        "node": ">=14.17"
      }
    },
    "node_modules/typescript-eslint": {
      "version": "8.77.0",
      "resolved": "https://registry.npmjs.org/typescript-eslint/-/typescript-eslint-8.77.0.tgz",
      "integrity": "sha512-OgpdWVYhYBTY3CTyfe6Wluttp/IMRrwh3SYrn8LUVhBxOfIK/1Jcdu000NXJnEhamyzYF8qCu20VOhXAiEXhng==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@typescript-eslint/eslint-plugin": "8.77.0",
        "@typescript-eslint/parser": "8.77.0",
        "@typescript-eslint/typescript-estree": "8.77.0",
        "@typescript-eslint/utils": "8.77.0"
      },
      "engines": {
        "node": "^18.18.0 || ^20.9.0 || >=21.1.0"
      },
      "funding": {
        "type": "opencollective",
        "url": "https://opencollective.com/typescript-eslint"
      },
      "peerDependencies": {
        "eslint": "^8.57.0 || ^9.0.0 || ^10.0.0",
        "typescript": ">=4.8.4 <6.1.0"
      }
    },
    "node_modules/unbox-primitive": {
      "version": "1.1.0",
      "resolved": "https://registry.npmjs.org/unbox-primitive/-/unbox-primitive-1.1.0.tgz",
      "integrity": "sha512-nWJ91DjeOkej/TA8pXQ3myruKpKEYgqvpw9lz4OPHj/NWFNluYrjbz9j01CJ8yKQd2g4jFoOkINCTW2I5LEEyw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.3",
        "has-bigints": "^1.0.2",
        "has-symbols": "^1.1.0",
        "which-boxed-primitive": "^1.1.1"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/undici": {
      "version": "8.14.1",
      "resolved": "https://registry.npmjs.org/undici/-/undici-8.14.1.tgz",
      "integrity": "sha512-mZ8eZekRw1Cv94xAigmXNwZJqvLz8VSt4w61TYkf61twqjTMog818vNzOIbnnuUeyWE5VrKQHG3607WVwRHEGQ==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=22.19.0"
      }
    },
    "node_modules/undici-types": {
      "version": "6.21.0",
      "resolved": "https://registry.npmjs.org/undici-types/-/undici-types-6.21.0.tgz",
      "integrity": "sha512-iwDZqg0QAGrg9Rav5H4n0M64c3mkR59cJ6wQp+7C4nI0gsmExaedaYLNO44eT4AtBBwjbTiGPMlt2Md0T9H9JQ==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/unrs-resolver": {
      "version": "1.13.0",
      "resolved": "https://registry.npmjs.org/unrs-resolver/-/unrs-resolver-1.13.0.tgz",
      "integrity": "sha512-mcPQo9Vm6kXd84d/WqMiYBi2CcA57QHBX/ev5PoUEb8b2oQzUvJ6xYsfseQblnCncgnVmCZGWiFwK7KkS5JZJA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "napi-postinstall": "^0.3.7"
      },
      "funding": {
        "url": "https://opencollective.com/unrs-resolver"
      },
      "optionalDependencies": {
        "@unrs/resolver-binding-android-arm-eabi": "1.13.0",
        "@unrs/resolver-binding-android-arm64": "1.13.0",
        "@unrs/resolver-binding-darwin-arm64": "1.13.0",
        "@unrs/resolver-binding-darwin-x64": "1.13.0",
        "@unrs/resolver-binding-freebsd-x64": "1.13.0",
        "@unrs/resolver-binding-linux-arm-gnueabihf": "1.13.0",
        "@unrs/resolver-binding-linux-arm-musleabihf": "1.13.0",
        "@unrs/resolver-binding-linux-arm64-gnu": "1.13.0",
        "@unrs/resolver-binding-linux-arm64-musl": "1.13.0",
        "@unrs/resolver-binding-linux-loong64-gnu": "1.13.0",
        "@unrs/resolver-binding-linux-loong64-musl": "1.13.0",
        "@unrs/resolver-binding-linux-ppc64-gnu": "1.13.0",
        "@unrs/resolver-binding-linux-riscv64-gnu": "1.13.0",
        "@unrs/resolver-binding-linux-riscv64-musl": "1.13.0",
        "@unrs/resolver-binding-linux-s390x-gnu": "1.13.0",
        "@unrs/resolver-binding-linux-x64-gnu": "1.13.0",
        "@unrs/resolver-binding-linux-x64-musl": "1.13.0",
        "@unrs/resolver-binding-openharmony-arm64": "1.13.0",
        "@unrs/resolver-binding-win32-arm64-msvc": "1.13.0",
        "@unrs/resolver-binding-win32-ia32-msvc": "1.13.0",
        "@unrs/resolver-binding-win32-x64-msvc": "1.13.0"
      }
    },
    "node_modules/update-browserslist-db": {
      "version": "1.4.1",
      "resolved": "https://registry.npmjs.org/update-browserslist-db/-/update-browserslist-db-1.4.1.tgz",
      "integrity": "sha512-6wmRjs6dnDMdO/Lez70VsBVHFnnKnhH2klppmVds65i3Pf4U93jaxLp789FgG0lJcAdED7bvxPSK5HFDvbMlzQ==",
      "dev": true,
      "funding": [
        {
          "type": "opencollective",
          "url": "https://opencollective.com/browserslist"
        },
        {
          "type": "tidelift",
          "url": "https://tidelift.com/funding/github/npm/browserslist"
        },
        {
          "type": "github",
          "url": "https://github.com/sponsors/ai"
        }
      ],
      "license": "MIT",
      "dependencies": {
        "escalade": "^3.2.0",
        "picocolors": "^1.1.1"
      },
      "bin": {
        "update-browserslist-db": "cli.js"
      },
      "peerDependencies": {
        "browserslist": ">= 4.21.0"
      }
    },
    "node_modules/uri-js": {
      "version": "4.4.1",
      "resolved": "https://registry.npmjs.org/uri-js/-/uri-js-4.4.1.tgz",
      "integrity": "sha512-7rKUyy33Q1yc98pQ1DAmLtwX109F7TIfWlW1Ydo8Wl1ii1SeHieeh0HHfPeL2fMXK6z0s8ecKs9frCuLJvndBg==",
      "dev": true,
      "license": "BSD-2-Clause",
      "dependencies": {
        "punycode": "^2.1.0"
      }
    },
    "node_modules/vite": {
      "version": "8.4.6",
      "resolved": "https://registry.npmjs.org/vite/-/vite-8.4.6.tgz",
      "integrity": "sha512-b1z0zEJbkB03Zew5iB1JBhEDjfukt/W8pSMyfe+nkXt6H5Etws8QMNrupnu2+sbvy8zwHmW7He47DrYXSgpdAw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "lightningcss": "^1.33.0",
        "picomatch": "^4.0.7",
        "postcss": "^8.5.35",
        "rolldown": "~1.6.0",
        "tinyglobby": "^0.2.17"
      },
      "bin": {
        "vite": "bin/vite.js"
      },
      "engines": {
        "node": "^20.19.0 || >=22.12.0"
      },
      "funding": {
        "url": "https://github.com/vitejs/vite?sponsor=1"
      },
      "optionalDependencies": {
        "fsevents": "~2.3.3",
        "napi-windows-process-start-time": "^0.1.0"
      },
      "peerDependencies": {
        "@types/node": "^20.19.0 || >=22.12.0",
        "@vitejs/devtools": "^0.7.1 || ^0.8.0 || ^0.9.0",
        "esbuild": "^0.27.0 || ^0.28.0",
        "jiti": ">=1.21.0",
        "less": "^4.0.0",
        "sass": "^1.70.0",
        "sass-embedded": "^1.70.0",
        "stylus": ">=0.54.8",
        "sugarss": "^5.0.0",
        "terser": "^5.16.0",
        "tsx": "^4.8.1",
        "yaml": "^2.4.2"
      },
      "peerDependenciesMeta": {
        "@types/node": {
          "optional": true
        },
        "@vitejs/devtools": {
          "optional": true
        },
        "esbuild": {
          "optional": true
        },
        "jiti": {
          "optional": true
        },
        "less": {
          "optional": true
        },
        "sass": {
          "optional": true
        },
        "sass-embedded": {
          "optional": true
        },
        "stylus": {
          "optional": true
        },
        "sugarss": {
          "optional": true
        },
        "terser": {
          "optional": true
        },
        "tsx": {
          "optional": true
        },
        "yaml": {
          "optional": true
        }
      }
    },
    "node_modules/vite/node_modules/picomatch": {
      "version": "4.0.7",
      "resolved": "https://registry.npmjs.org/picomatch/-/picomatch-4.0.7.tgz",
      "integrity": "sha512-qcJu88Q2IWqJsDD529JKMdwGm/dvInW4HvQnRwiH9JtihJvzGOscDtHE3x1pBKeUOTysQ8kVmLnJ2kJu7yhcGA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=12"
      },
      "funding": {
        "url": "https://github.com/sponsors/jonschlinkert"
      }
    },
    "node_modules/vitest": {
      "version": "4.1.12",
      "resolved": "https://registry.npmjs.org/vitest/-/vitest-4.1.12.tgz",
      "integrity": "sha512-5eWdz2yb3ajxWF3C8C4TjkXl7FGm3n2E/VlazALrQHzK7nYMSGFnCZto0bbPNl77AwkOZVLk0YnBAejUu0NiWA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@vitest/expect": "4.1.12",
        "@vitest/mocker": "4.1.12",
        "@vitest/pretty-format": "4.1.12",
        "@vitest/runner": "4.1.12",
        "@vitest/snapshot": "4.1.12",
        "@vitest/spy": "4.1.12",
        "@vitest/utils": "4.1.12",
        "es-module-lexer": "^2.0.0",
        "expect-type": "^1.3.0",
        "magic-string": "^0.30.21",
        "obug": "^2.1.1",
        "pathe": "^2.0.3",
        "picomatch": "^4.0.3",
        "std-env": "^4.0.0-rc.1",
        "tinybench": "^2.9.0",
        "tinyexec": "^1.0.2",
        "tinyglobby": "^0.2.15",
        "tinyrainbow": "^3.1.0",
        "vite": "^6.0.0 || ^7.0.0 || ^8.0.0",
        "why-is-node-running": "^2.3.0"
      },
      "bin": {
        "vitest": "vitest.mjs"
      },
      "engines": {
        "node": "^20.0.0 || ^22.0.0 || >=24.0.0"
      },
      "funding": {
        "url": "https://opencollective.com/vitest"
      },
      "peerDependencies": {
        "@edge-runtime/vm": "*",
        "@opentelemetry/api": "^1.9.0",
        "@types/node": "^20.0.0 || ^22.0.0 || >=24.0.0",
        "@vitest/browser-playwright": "4.1.12",
        "@vitest/browser-preview": "4.1.12",
        "@vitest/browser-webdriverio": "^4.1.11",
        "@vitest/coverage-istanbul": "4.1.12",
        "@vitest/coverage-v8": "4.1.12",
        "@vitest/ui": "4.1.12",
        "happy-dom": "*",
        "jsdom": "*",
        "vite": "^6.0.0 || ^7.0.0 || ^8.0.0"
      },
      "peerDependenciesMeta": {
        "@edge-runtime/vm": {
          "optional": true
        },
        "@opentelemetry/api": {
          "optional": true
        },
        "@types/node": {
          "optional": true
        },
        "@vitest/browser-playwright": {
          "optional": true
        },
        "@vitest/browser-preview": {
          "optional": true
        },
        "@vitest/browser-webdriverio": {
          "optional": true
        },
        "@vitest/coverage-istanbul": {
          "optional": true
        },
        "@vitest/coverage-v8": {
          "optional": true
        },
        "@vitest/ui": {
          "optional": true
        },
        "happy-dom": {
          "optional": true
        },
        "jsdom": {
          "optional": true
        },
        "vite": {
          "optional": false
        }
      }
    },
    "node_modules/vitest/node_modules/magic-string": {
      "version": "0.30.21",
      "resolved": "https://registry.npmjs.org/magic-string/-/magic-string-0.30.21.tgz",
      "integrity": "sha512-vd2F4YUyEXKGcLHoq+TEyCjxueSeHnFxyyjNp80yg0XV4vUhnDer/lvvlqM/arB5bXQN5K2/3oinyCRyx8T2CQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@jridgewell/sourcemap-codec": "^1.5.5"
      }
    },
    "node_modules/vitest/node_modules/picomatch": {
      "version": "4.0.7",
      "resolved": "https://registry.npmjs.org/picomatch/-/picomatch-4.0.7.tgz",
      "integrity": "sha512-qcJu88Q2IWqJsDD529JKMdwGm/dvInW4HvQnRwiH9JtihJvzGOscDtHE3x1pBKeUOTysQ8kVmLnJ2kJu7yhcGA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=12"
      },
      "funding": {
        "url": "https://github.com/sponsors/jonschlinkert"
      }
    },
    "node_modules/w3c-xmlserializer": {
      "version": "6.0.0",
      "resolved": "https://registry.npmjs.org/w3c-xmlserializer/-/w3c-xmlserializer-6.0.0.tgz",
      "integrity": "sha512-4Nsy8K5Tr6SPDH9jhKJOHf7ChDrc1zufZTVSF7x72hwuEXBqxqk9G6cK+K2NRUtB3iELRJqjXb4JPDMBjMTl2Q==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "xml-name-validator": "^5.0.0"
      },
      "engines": {
        "node": "^22.22.2 || ^24.15.0 || >=26.0.0"
      }
    },
    "node_modules/webidl-conversions": {
      "version": "8.0.1",
      "resolved": "https://registry.npmjs.org/webidl-conversions/-/webidl-conversions-8.0.1.tgz",
      "integrity": "sha512-BMhLD/Sw+GbJC21C/UgyaZX41nPt8bUTg+jWyDeg7e7YN4xOM05YPSIXceACnXVtqyEw/LMClUQMtMZ+PGGpqQ==",
      "dev": true,
      "license": "BSD-2-Clause",
      "engines": {
        "node": ">=20"
      }
    },
    "node_modules/whatwg-mimetype": {
      "version": "5.0.0",
      "resolved": "https://registry.npmjs.org/whatwg-mimetype/-/whatwg-mimetype-5.0.0.tgz",
      "integrity": "sha512-sXcNcHOC51uPGF0P/D4NVtrkjSU2fNsm9iog4ZvZJsL3rjoDAzXZhkm2MWt1y+PUdggKAYVoMAIYcs78wJ51Cw==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=20"
      }
    },
    "node_modules/whatwg-url": {
      "version": "17.3.2",
      "resolved": "https://registry.npmjs.org/whatwg-url/-/whatwg-url-17.3.2.tgz",
      "integrity": "sha512-geKklwTwLAni5atRuPoIyfEM4UnKir8/tK6UuloFwdtsZzf/7AHzqlKg0CAuY+ofhevq26WEub66RWVn9TTAAg==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "@exodus/bytes": "^1.16.0",
        "tr46": "^7.0.0",
        "webidl-conversions": "^8.0.1"
      },
      "engines": {
        "node": "^22.14.0 || >=24.0.0"
      }
    },
    "node_modules/which": {
      "version": "2.0.2",
      "resolved": "https://registry.npmjs.org/which/-/which-2.0.2.tgz",
      "integrity": "sha512-BLI3Tl1TW3Pvl70l3yq3Y64i+awpwXqsGBYWkkqMtnbXgrMD+yj7rhW0kuEDxzJaYXGjEW5ogapKNMEKNMjibA==",
      "dev": true,
      "license": "ISC",
      "dependencies": {
        "isexe": "^2.0.0"
      },
      "bin": {
        "node-which": "bin/node-which"
      },
      "engines": {
        "node": ">= 8"
      }
    },
    "node_modules/which-boxed-primitive": {
      "version": "1.1.1",
      "resolved": "https://registry.npmjs.org/which-boxed-primitive/-/which-boxed-primitive-1.1.1.tgz",
      "integrity": "sha512-TbX3mj8n0odCBFVlY8AxkqcHASw3L60jIuF8jFP78az3C2YhmGvqbHBpAjTRH2/xqYunrJ9g1jSyjCjpoWzIAA==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "is-bigint": "^1.1.0",
        "is-boolean-object": "^1.2.1",
        "is-number-object": "^1.1.1",
        "is-string": "^1.1.1",
        "is-symbol": "^1.1.1"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/which-builtin-type": {
      "version": "1.2.1",
      "resolved": "https://registry.npmjs.org/which-builtin-type/-/which-builtin-type-1.2.1.tgz",
      "integrity": "sha512-6iBczoX+kDQ7a3+YJBnh3T+KZRxM/iYNPXicqk66/Qfm1b93iu+yOImkg0zHbj5LNOcNv1TEADiZ0xa34B4q6Q==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "call-bound": "^1.0.2",
        "function.prototype.name": "^1.1.6",
        "has-tostringtag": "^1.0.2",
        "is-async-function": "^2.0.0",
        "is-date-object": "^1.1.0",
        "is-finalizationregistry": "^1.1.0",
        "is-generator-function": "^1.0.10",
        "is-regex": "^1.2.1",
        "is-weakref": "^1.0.2",
        "isarray": "^2.0.5",
        "which-boxed-primitive": "^1.1.0",
        "which-collection": "^1.0.2",
        "which-typed-array": "^1.1.16"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/which-collection": {
      "version": "1.0.2",
      "resolved": "https://registry.npmjs.org/which-collection/-/which-collection-1.0.2.tgz",
      "integrity": "sha512-K4jVyjnBdgvc86Y6BkaLZEN933SwYOuBFkdmBu9ZfkcAbdVbpITnDmjvZ/aQjRXQrv5EPkTnD1s39GiiqbngCw==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "is-map": "^2.0.3",
        "is-set": "^2.0.3",
        "is-weakmap": "^2.0.2",
        "is-weakset": "^2.0.3"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/which-typed-array": {
      "version": "1.1.24",
      "resolved": "https://registry.npmjs.org/which-typed-array/-/which-typed-array-1.1.24.tgz",
      "integrity": "sha512-wk4Mf4pR5mRP7eYuuTBCIQ9d0ud2Fv2jRLQpfgnRjbOxAFHmjKFValgTpitVKzJJS8ajnYQV2Du1SZ8j6b/EUQ==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "available-typed-arrays": "^1.0.7",
        "call-bind": "^1.0.9",
        "call-bound": "^1.0.4",
        "for-each": "^0.3.5",
        "get-proto": "^1.0.1",
        "gopd": "^1.2.0",
        "has-tostringtag": "^1.0.2"
      },
      "engines": {
        "node": ">= 0.4"
      },
      "funding": {
        "url": "https://github.com/sponsors/ljharb"
      }
    },
    "node_modules/why-is-node-running": {
      "version": "2.3.0",
      "resolved": "https://registry.npmjs.org/why-is-node-running/-/why-is-node-running-2.3.0.tgz",
      "integrity": "sha512-hUrmaWBdVDcxvYqnyh09zunKzROWjbZTiNy8dBEjkS7ehEDQibXJ7XvlmtbwuTclUiIyN+CyXQD4Vmko8fNm8w==",
      "dev": true,
      "license": "MIT",
      "dependencies": {
        "siginfo": "^2.0.0",
        "stackback": "0.0.2"
      },
      "bin": {
        "why-is-node-running": "cli.js"
      },
      "engines": {
        "node": ">=8"
      }
    },
    "node_modules/word-wrap": {
      "version": "1.2.5",
      "resolved": "https://registry.npmjs.org/word-wrap/-/word-wrap-1.2.5.tgz",
      "integrity": "sha512-BN22B5eaMMI9UMtjrGd5g5eCYPpCPDUy0FJXbYsaT5zYxjFOckS53SQDE3pWkVoWpHXVb3BrYcEN4Twa55B5cA==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=0.10.0"
      }
    },
    "node_modules/xml-name-validator": {
      "version": "5.0.0",
      "resolved": "https://registry.npmjs.org/xml-name-validator/-/xml-name-validator-5.0.0.tgz",
      "integrity": "sha512-EvGK8EJ3DhaHfbRlETOWAS5pO9MZITeauHKJyb8wyajUfQUenkIg2MvLDTZ4T/TgIcm3HU0TFBgWWboAZ30UHg==",
      "dev": true,
      "license": "Apache-2.0",
      "engines": {
        "node": ">=18"
      }
    },
    "node_modules/xmlchars": {
      "version": "2.2.0",
      "resolved": "https://registry.npmjs.org/xmlchars/-/xmlchars-2.2.0.tgz",
      "integrity": "sha512-JZnDKK8B0RCDw84FNdDAIpZK+JuJw+s7Lz8nksI7SIuU3UXJJslUthsi+uWBUYOwPFwW7W7PRLRfUKpxjtjFCw==",
      "dev": true,
      "license": "MIT"
    },
    "node_modules/yallist": {
      "version": "3.1.1",
      "resolved": "https://registry.npmjs.org/yallist/-/yallist-3.1.1.tgz",
      "integrity": "sha512-a4UGQaWPH59mOXUYnAG2ewncQS4i4F43Tv3JoAM+s2VDAmS9NsK8GpDMLrCHPksFT7h3K6TOoUNn2pb7RoXx4g==",
      "dev": true,
      "license": "ISC"
    },
    "node_modules/yocto-queue": {
      "version": "0.1.0",
      "resolved": "https://registry.npmjs.org/yocto-queue/-/yocto-queue-0.1.0.tgz",
      "integrity": "sha512-rVksvsnNCdJ/ohGc6xgPwyN8eheCxsiLM8mxuE/t/mOVqJewPuO1miLpTHQiRgTKCLexL4MeAFVagts7HmNZ2Q==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=10"
      },
      "funding": {
        "url": "https://github.com/sponsors/sindresorhus"
      }
    },
    "node_modules/zod": {
      "version": "4.6.7",
      "resolved": "https://registry.npmjs.org/zod/-/zod-4.6.7.tgz",
      "integrity": "sha512-g8W2D2kU6a8untc053fX1uVBKzM7yqAxW/3zwk83+6RyF2+SKOuV+c0wBDhUwzV1PaGapmZH+rmcUzPf+3CGwg==",
      "dev": true,
      "license": "MIT",
      "funding": {
        "url": "https://github.com/sponsors/colinhacks"
      }
    },
    "node_modules/zod-validation-error": {
      "version": "4.0.2",
      "resolved": "https://registry.npmjs.org/zod-validation-error/-/zod-validation-error-4.0.2.tgz",
      "integrity": "sha512-Q6/nZLe6jxuU80qb/4uJ4t5v2VEZ44lzQjPDhYJNztRQ4wyWc6VF3D3Kb/fAuPetZQnhS3hnajCf9CsWesghLQ==",
      "dev": true,
      "license": "MIT",
      "engines": {
        "node": ">=18.0.0"
      },
      "peerDependencies": {
        "zod": "^3.25.0 || ^4.0.0"
      }
    }
  }
}

~~~~~

## comanda-digital-frontend/package.json

~~~~~json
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

~~~~~

## comanda-digital-frontend/src/app/admin/dashboard.tsx

~~~~~tsx
"use client";

import { useEffect, useRef, useState } from "react";
import { Shell } from "../../components/shell";
import { Toast, Badge } from "../../components/ui";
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
        <td><Badge state={unit.active?"ACTIVE":"INACTIVE"}>{unit.active ? "Ativa" : "Inativa"}</Badge></td>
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

  return <Shell user={{name,role:"ADMIN"}} path={companies?"/admin/empresas":"/admin"}>
    <div className="toolbar">
      <div><h1 ref={heading} tabIndex={-1}>{companies ? "Unidades" : "Resumo de unidades"}</h1><p className="subtitle">{companies?"Gerencie os dados e o acesso das unidades.":"Acompanhe a situação das unidades cadastradas."}</p></div>
      {companies ? <button className="primary" disabled={!data} onClick={() => open({type:"create"})}>Cadastrar unidade</button>
        : <a className="primary" href="/admin/empresas">Gerenciar unidades</a>}
    </div>
    {notice && <Toast>{notice}</Toast>}
    {data === undefined ? <p role="status">Carregando…</p> : !data ? <>
      <p role="alert">Não foi possível carregar os dados.</p>
      <button onClick={() => reload(page)}>Tentar novamente</button>
    </> : "items" in data ? <Units data={data} open={open} go={reload} /> : <Totals data={data} />}
    {operation && <Editor action={operation} cancel={() => open(undefined)}
      refresh={message => reload(operation.type === "create" ? 0 : page, message)} />}
  </Shell>;
}

~~~~~

## comanda-digital-frontend/src/app/alterar-senha/page.tsx

~~~~~tsx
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

~~~~~

## comanda-digital-frontend/src/app/gestao/management.tsx

~~~~~tsx
"use client";

import { Badge, Toast, Select, EmptyState } from "../../components/ui";
import { Plus } from "lucide-react";
import { useState } from "react";
import type { Resource } from "../../store-contracts";
import { type Action, type Page, type Row, roles, names, rules, destinations, localized } from "./model";
import { Pager, useStore } from "./pagination";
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
    <p className="subtitle">As preferências serão aplicadas quando os fluxos de atendimento e caixa estiverem disponíveis.</p>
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
  const [page,setPage] = useState(0);
  const [filter,setFilter] = useState("");
  const {data,notice} = useStore<Page>(resource+"?page="+page+(filter?"&active="+filter:""),revision);
  const headers = columns[resource];
  return <>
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
            resource === "products" ? [row.categoryName,"R$ "+localized(row.price),destinations[row.destination!]] : [];
          return <tr key={row.id}>
            <th scope="row">{row.label ?? row.name}</th>
            {values.map((value,i) => <td key={headers[i]} data-label={headers[i]}>{value}</td>)}
            <td><Badge state={row.active?"ACTIVE":"INACTIVE"}>{row.active?"Ativo":"Inativo"}</Badge>
              {row.active && row.categoryActive === false && <p>Indisponível por categoria inativa</p>}</td>
            <td>{row.role !== "OWNER" && <div className="actions">
              <button onClick={() => open({resource,row})}>Editar</button>
              <button onClick={() => open({resource,row,status:true})}>{row.active?"Desativar":"Ativar"}</button>
            </div>}</td>
          </tr>;
        })}</tbody></table>}
      <Pager data={data} setPage={setPage} />
    </>}
  </>;
}

~~~~~

## comanda-digital-frontend/src/app/gestao/panel.tsx

~~~~~tsx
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

~~~~~

## comanda-digital-frontend/src/app/layout.tsx

~~~~~tsx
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

~~~~~

## comanda-digital-frontend/src/app/login/page.tsx

~~~~~tsx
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

~~~~~

## comanda-digital-frontend/src/app/style.css

~~~~~css
@import "tailwindcss";
@import "./shell.css";
@import "../operations/operations.css";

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

~~~~~

## comanda-digital-frontend/src/components.tsx

~~~~~tsx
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

~~~~~

## comanda-digital-frontend/src/operations/cart.tsx

~~~~~tsx
import { useState } from "react";
import { useView } from "./live";
import { estimate, money, restore, save, type Line, type Page, type Product } from "./model";
import { Minus, Plus, ShoppingBag, Trash2 } from "lucide-react";
import { Modal } from "../components/ui/modal";
import { Menu } from "./menu";
import type { Act } from "./workstation";

type Draft = { lines: Line[]; version: number };

export function Cart({
  storage,
  version,
  epoch,
  act,
  disabled,
  changed,
  showMenu = true,
}: {
  showMenu?: boolean;
  storage: string;
  version: number;
  epoch: number;
  act: Act;
  disabled: boolean;
  changed: (ok: boolean) => void;
}) {
  const [draft, setDraft] = useState<Draft>(() => restore<Draft>(storage) ?? { lines: [], version });
  const [expanded, expand] = useState(false);
  const { lines } = draft;
  const ids = [...new Set(lines.map((line) => line.productId))].join(",");
  const current = useView<Page<Product>>(ids ? "/orders/products?size=50&ids=" + ids : "", epoch, false);
  const products = new Map(current.data?.items.map((p) => [p.id, p]));
  const unavailable = lines.some((line) => !products.has(line.productId));
  const review = lines.map((line) => ({
    ...line,
    expectedUnitPrice: products.get(line.productId)?.price ?? line.expectedUnitPrice,
  }));
  const priceChange = review.some((line, i) => line.expectedUnitPrice !== lines[i].expectedUnitPrice);
  const update = (next: Line[], revision = draft.version) => {
    const value = { version: revision, lines: next };
    setDraft(value);
    changed(save(storage, next.length ? value : undefined));
  };
  const edit = (index: number, patch: Partial<Line>) =>
    update(lines.map((line, i) => (i === index ? { ...line, ...patch } : line)));
  const count = lines.reduce((sum, line) => sum + line.quantity, 0);
  const remove = (i: number) => update(lines.filter((_, j) => i !== j));
  const warning = current.error
    ? "Verifique a conexão"
    : current.fresh && unavailable
      ? "Item indisponível"
      : current.fresh && priceChange
        ? "Preço alterado"
        : draft.version !== version
          ? "Revise a comanda"
          : "";
  return (
    <>
      {showMenu && (
        <Menu
          epoch={epoch}
          disabled={disabled}
          lines={lines}
          adjust={(i, quantity) => (quantity < 1 ? remove(i) : edit(i, { quantity }))}
          add={(p, note) => {
            update(
              [...lines, { productId: p.id, name: p.name, expectedUnitPrice: p.price, quantity: 1 }],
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
              {current.notice}
              <form
                onSubmit={(event) => {
                  event.preventDefault();
                  const items = lines.map(({ productId, quantity, expectedUnitPrice, notes }) => ({
                    productId,
                    quantity,
                    expectedUnitPrice,
                    ...(notes?.trim() ? { notes: notes.trim() } : {}),
                  }));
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
                      {current.fresh &&
                        (!products.has(line.productId) ? (
                          <p className="error">Indisponível. Remova ou substitua.</p>
                        ) : (
                          review[i].expectedUnitPrice !== line.expectedUnitPrice && (
                            <p className="error">→ Preço atual {money(review[i].expectedUnitPrice)}</p>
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
                  {current.fresh && !unavailable && priceChange && (
                    <div>
                      <p>Novo total {estimate(review)}</p>
                      <button type="button" onClick={() => update(review, version)}>
                        Confirmar novos preços
                      </button>
                    </div>
                  )}
                  {draft.version !== version && <p>A comanda mudou. Revise o rascunho antes do envio.</p>}
                  <button className="primary" disabled={!current.fresh || priceChange || unavailable}>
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

~~~~~

## comanda-digital-frontend/src/operations/detail.tsx

~~~~~tsx
import { useState } from "react";
import { Banknote, CreditCard, QrCode, Wallet } from "lucide-react";
import { Badge, EmptyState } from "../components/ui";
import { Modal } from "../components/ui/modal";
import { Tabs } from "./live";
import { Cart } from "./cart";
import { identify, labels, methods, money, restore, save, type Detail, type Line } from "./model";
import type { Act } from "./workstation";

export function Consumption({
  order,
  checkout,
  manager,
  disabled,
  act,
  storage,
  epoch,
  changed,
}: {
  order: Detail;
  checkout: boolean;
  manager: boolean;
  disabled: boolean;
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
                {item.notes && <p>{item.notes}</p>}
                <p>
                  {money(item.unitPrice)} cada · {money(item.totalPrice)}
                </p>
              </div>
            ))
          )}

          {active && (
            <fieldset disabled={disabled} className="stack">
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
      {!checkout && open && <Cart showMenu={menu} {...{ storage, version, epoch, act, disabled, changed }} />}
      {!checkout && !open && <SavedDraft storage={storage} changed={changed} />}
    </>
  );
}

function SavedDraft({ storage, changed }: { storage: string; changed: (ok: boolean) => void }) {
  const draft = restore<{ lines: Line[] }>(storage);
  return draft ? (
    <div>
      <p>Rascunho não enviado · {draft.lines.map((l) => l.name).join(", ")}</p>
      <button onClick={() => changed(save(storage))}>Descartar rascunho</button>
    </div>
  ) : null;
}

~~~~~

## comanda-digital-frontend/src/operations/live.tsx

~~~~~tsx
import { useEffect, useState } from "react";
import type { Page } from "./model";

type Snapshot<T> = { url: string; data?: T; time?: number; error?: string; denied?: boolean; epoch: number };

export function useView<T>(url: string, epoch: number, live = true, allPages = false) {
  const [view, setView] = useState<Snapshot<T>>();
  const [retry, setRetry] = useState(0);
  useEffect(() => {
    if (!url) return;
    let active = true,
      running = false,
      stopped = false;
    const controller = new AbortController();
    async function read() {
      if (running || stopped || document.hidden) return;
      running = true;
      try {
        const items: unknown[] = [];
        for (let page = 0; active; page++) {
          const path = allPages ? url + (url.includes("?") ? "&" : "?") + "size=100&page=" + page : url;
          const response = await fetch("/api" + path, {
            cache: "no-store",
            signal: AbortSignal.any([controller.signal, AbortSignal.timeout(12000)]),
          });
          if (!active) return;
          if ([401, 403].includes(response.status)) {
            stopped = true;
            setView({ url, epoch, denied: true, error: "Sessão ou acesso inválido." });
            return;
          }
          if (!response.ok) throw new Error();
          const result = await response.json();
          if (!active) return;
          if (allPages) {
            const batch = result as Page<unknown>;
            items.push(...batch.items);
            if (batch.items.length && (page + 1) * batch.size < batch.totalElements) continue;
            batch.items = items;
          }
          setView({ url, data: result, epoch, time: Date.now() });
          break;
        }
      } catch {
        if (active)
          setView((previous) => ({
            ...(previous?.url === url ? previous : {}),
            url,
            epoch,
            error: "Sem conexão ou leitura indisponível. Dados desatualizados.",
          }));
      } finally {
        running = false;
      }
    }
    void read();
    const timer = live ? window.setInterval(read, 5000) : undefined;
    document.addEventListener("visibilitychange", read);
    return () => {
      active = false;
      controller.abort();
      clearInterval(timer);
      document.removeEventListener("visibilitychange", read);
    };
  }, [url, epoch, live, retry, allPages]);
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
    fresh: current?.epoch === epoch && !current.error,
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

~~~~~

## comanda-digital-frontend/src/operations/model.ts

~~~~~ts
import { localized } from "../app/gestao/model";

export type Area="salao"|"cozinha"|"caixa";
export type Page<T>={items:T[];page:number;size:number;totalElements:number};
export type Ticket={orderId:string;number:string;tableLabel:string|null;customerLabel:string|null;serviceType:string};
type Item={itemId:string;productName:string;quantity:number;notes:string|null;sentAt:string;
  destination:string;productionStatus:string;version:number};
export type Card=Ticket & Item;
export type Summary=Ticket & {subtotal:string;status:string;version:number};
export type Detail=Summary & {items:(Item & {unitPrice:string;totalPrice:string})[]};
export type Table={tableId:string;label:string;capacity:number;state:string;orderId:string|null;number:string|null};
export type Product={id:string;categoryId:string;name:string;price:string;destination:string};
export type Line={productId:string;name:string;expectedUnitPrice:string;quantity:number;notes?:string};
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

~~~~~

## comanda-digital-frontend/src/operations/workstation.tsx

~~~~~tsx
"use client";

import { useEffect, useMemo, useRef, useState } from "react";
import type { Identity } from "../session";
import { canonical, operation, operationBody } from "../operation-contracts";
import { ArrowLeft, BellRing, CircleCheck, Grid2X2, Plus, Store, Users } from "lucide-react";
import { AccountMenu, Shell } from "../components/shell";
import { Badge, Button, Card, EmptyState, SyncStatus, Toast } from "../components/ui";
import { Modal } from "../components/ui/modal";
import { HistoryGuard } from "../app/gestao/history";
import { destinations } from "../app/gestao/model";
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
  const detail = useView<Detail>(selected ? "/orders/" + selected : "", epoch);
  const disabled = !!pending || busy || !hydrated;
  const snapshot = useMemo(() => JSON.stringify(detail.data), [detail.data]);
  const outdated = !!confirmation?.snapshot && (!detail.fresh || confirmation.snapshot !== snapshot);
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
        : "/orders/ready-items?page=" + (ready ? page : 0),
    epoch,
  );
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
    setPage(0);
    setFilter(next);
  }
  const content = (
    <div className={"ops " + area + (selected ? " selected" : "")}>
      <HistoryGuard />
      <header className="top">
        <h1>{titles[area]}</h1>
        {!checkout && <strong>{user.tenantName}</strong>}
        {kitchen && (
          <Tabs value={filter} change={changeFilter} options={{ "": "Todos", KITCHEN: "Cozinha", BAR: "Bar" }} />
        )}
        <SyncStatus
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
        <div className="listing scroll">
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
                    <Card key={row.itemId} className={"production " + row.productionStatus}>
                      <div className="row">
                        {destinations[row.destination]} ·{" "}
                        {Math.max(0, Math.floor((queue.time! - Date.parse(row.sentAt)) / 60000))} min
                        <strong>{labels[row.productionStatus]}</strong>
                      </div>
                      <strong>{identify(row)}</strong>
                      <h3>
                        {row.quantity} × {row.productName}
                      </h3>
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
                disabled={disabled || !detail.fresh}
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
          {outdated && <p role="alert">A comanda mudou. Volte e confira os dados.</p>}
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

~~~~~

## comanda-digital-frontend/tests/access.test.ts

~~~~~ts
import { afterEach, expect, it, vi } from "vitest";
import { access } from "../src/access";
import { destination, permitted, type Identity } from "../src/session";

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
  const target = role === "ADMIN" ? "/admin" : ["OWNER","MANAGER"].includes(role) ? "/gestao" : role==="WAITER"?"/salao":role==="CASHIER"?"/caixa":"/cozinha";
  expect(destination(user)).toBe(target);
  vi.stubGlobal("fetch",async () => Response.json(user));
  await expect(access(role==="ADMIN"?"home":"admin")).rejects.toThrow(target);
  expect(await access("change")).toEqual(user);
  expect(permitted(user,target.slice(1))).toBe(true);
  user.mustChangePassword = true;
  expect(permitted(user,target.slice(1))).toBe(false);
  await expect(access("admin")).rejects.toThrow("/alterar-senha");
});

~~~~~

## comanda-digital-frontend/tests/bff.test.ts

~~~~~ts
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

~~~~~

## comanda-digital-frontend/tests/e2e/ordering.ts

~~~~~ts
import { test, expect, type Page, type Browser, type APIRequestContext } from "@playwright/test";
import { randomUUID } from "node:crypto";

export async function matrix(api:APIRequestContext,origin:string,role:string) {
  const id=randomUUID(), order="/orders/"+id;
  const s="s",k="k",c="c",both="sc";
  const scope:Record<string,string>={manager:"sck",owner:"sck",waiter:s,kitchen:k,cashier:c,admin:""};
  const routes:[string,string,object?][]=[
    ["/orders",both],[order,both],["/orders/products",s],["/orders/categories",s],["/orders/tables",s],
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
  const p=(await (await owner.get("/api/store/products")).json()).items[0];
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
  for(const page of [floor,kitchen,till]) {
    await fits(page);
    await page.context().close();
  }
}

~~~~~

## comanda-digital-frontend/tests/e2e/session.spec.ts

~~~~~ts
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
    const disable = row.getByText("Desativar");
    await disable.click();
    await expect(dialog).toContainText("Todos perderão");
    await dialog.getByText("Cancelar").click();
    await expect(disable).toBeFocused();
    await disable.click();
    await dialog.getByText("Confirmar").click();
    await expect(row.getByText("Inativa")).toBeVisible();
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

~~~~~

## comanda-digital-frontend/tests/e2e/store.ts

~~~~~ts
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
  expect(requests).toHaveLength(22);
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

~~~~~

## comanda-digital-frontend/tests/editor.test.tsx

~~~~~tsx
// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, beforeEach, it, vi, expect } from "vitest";
import { Editor } from "../src/app/admin/editor";

beforeEach(() => {
  HTMLDialogElement.prototype.showModal = function() { this.open = true; };
  HTMLDialogElement.prototype.close = function() { this.open = false; };
});
afterEach(() => { cleanup(); vi.unstubAllGlobals(); });

it("exclui Etc/ e SystemV/ das sugestões de fuso horário", async () => {
  // As sugestões são calculadas ao importar o módulo e variam conforme o ambiente.
  vi.resetModules();
  const zones = vi.spyOn(Intl, "supportedValuesOf").mockReturnValue(["America/Manaus", "Etc/UTC", "SystemV/EST5"]);
  try {
    const { Editor: ZoneEditor } = await import("../src/app/admin/editor");
    const { container } = render(<ZoneEditor action={{type:"create"}} refresh={vi.fn()} cancel={vi.fn()} />);
    expect(screen.getByRole("dialog",{name:"Cadastrar unidade"})).toBe(container.querySelector("dialog"));
    const options = container.querySelectorAll<HTMLOptionElement>("#zones option");
    expect(Array.from(options, option => option.value)).toEqual(["America/Manaus"]);
  } finally {
    zones.mockRestore();
    vi.resetModules();
  }
});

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

~~~~~

## comanda-digital-frontend/tests/form.test.tsx

~~~~~tsx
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
  expect(document.activeElement).toBe(screen.getByRole("button",{name:"Ocultar senha"}));
  await user.keyboard("{Enter}");
  expect(screen.getByLabelText("Senha").getAttribute("type")).toBe("password");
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

~~~~~

## comanda-digital-frontend/tests/live.test.tsx

~~~~~tsx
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

~~~~~

## comanda-digital-frontend/tests/management.test.tsx

~~~~~tsx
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
  expect(JSON.parse(api.mock.lastCall?.[1].body)).toEqual({categoryId:"b",name:"Café",price:"1234.50",destination:"KITCHEN"});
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

~~~~~

## comanda-digital-frontend/tests/operations.test.ts

~~~~~ts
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

it("projeta o cartão sem campos financeiros e soma centavos acima do limite seguro de number",()=>{
  const row={orderId:id,serviceType:"TABLE",tableLabel:"1",customerLabel:null,number:"123456789",batchId:id,itemId:id,
    productName:"Pão",quantity:1,notes:null,sentAt:"2026",startedAt:null,readyAt:null,destination:"BAR",productionStatus:"PENDING",
    version:0,price:"6.00",subtotal:"6.00",payment:"PIX",status:"OPEN"};
  expect(JSON.stringify(operationResult("kitchen",{items:[row],page:0,size:1,totalElements:1},200))).not.toMatch(/price|subtotal|PIX|OPEN/);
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

~~~~~

## comanda-digital-frontend/tests/store.test.ts

~~~~~ts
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
  for (const body of ['{"name":null}','{"name":"C","tenantId":"X"}','{"name":"C"}{}',"[]",JSON.stringify({name:"A".repeat(16385)})])
    expect((await request("categories","POST",body)).status).toBe(400);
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

~~~~~

## comanda-digital-frontend/tests/workstation.test.tsx

~~~~~tsx
// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { Workstation } from "../src/operations/workstation";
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
  expect(api.mock.calls.map(call=>(call as unknown[])[0])).toEqual(["/api/orders/tables?page=0","/api/orders/ready-items?page=0"]);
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

~~~~~

## comanda-digital-frontend/src/app/shell.css

~~~~~css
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

~~~~~

## comanda-digital-frontend/src/components/shell.tsx

~~~~~tsx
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

~~~~~

## comanda-digital-frontend/src/components/ui/index.tsx

~~~~~tsx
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
export function SyncStatus({ time, failed, refresh }: { time?: number; failed: boolean; refresh: () => void }) {
  const status = failed
    ? "Dados desatualizados"
    : time
      ? "Conectado · Última atualização " + new Date(time).toLocaleTimeString("pt-BR")
      : "Carregando…";
  return (
    <button
      className="sync"
      title={status}
      onClick={refresh}
      aria-label={(failed ? "Tentar novamente" : "Atualizar") + " · " + status}
    >
      <span data-sync={failed ? "failed" : time ? "ok" : "loading"} />
      <RefreshCw size={17} />
      <small>{failed ? "Repetir" : time ? new Date(time).toLocaleTimeString("pt-BR") : "…"}</small>
    </button>
  );
}

~~~~~

## comanda-digital-frontend/src/components/ui/modal.tsx

~~~~~tsx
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

~~~~~

## comanda-digital-frontend/src/operations/menu.tsx

~~~~~tsx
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
  adjust,
}: {
  epoch: number;
  disabled: boolean;
  lines: Line[];
  add: (product: Product, note: boolean) => void;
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
                      <small>{destinations[p.destination]}</small> {money(p.price)}
                    </p>
                  </div>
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
                  </div>
                </div>
              );
            })}
          </section>
        ))}
      </div>
    </>
  );
}

~~~~~

## comanda-digital-frontend/src/operations/operations.css

~~~~~css
.workspace:has(.ops) {padding:0}
.ops,.detail {display:flex;flex-direction:column;height:100dvh;min-height:0}
.top,.floor-nav,.tabs,.step,.tables small,.methods label {display:flex;align-items:center;gap:6px}
.top,.floor-nav {background:var(--surface);padding:6px 12px;border-bottom:1px solid var(--border)}
.top h1 {font-size:20px;margin-right:12px}
.top button {color:var(--ink)}
.sync {margin-left:auto;flex:none}
.sync span {width:9px;height:9px;border-radius:50%;background:var(--muted)}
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

~~~~~

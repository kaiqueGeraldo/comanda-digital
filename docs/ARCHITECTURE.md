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

Localmente, `iniciar.ps1` prepara API e PostgreSQL via Docker Compose e inicia Next.js pelo npm. O alvo é um projeto Railway com ambiente separado por estágio, quatro serviços e uma réplica da API. Next.js standalone serve UI e BFF em contêiner sem root, Spring expõe REST privado e SSE público, PostgreSQL 17 fica sem proxy público e o cron horário envia cópias cifradas ao R2. O Next recebe apenas configuração de origens e porta. APP_ORIGIN é a origem HTTPS exata da UI em Next e Spring. API_URL=http://api.railway.internal:8180 usa HTTP na [rede privada WireGuard](https://docs.railway.com/networking/private-networking) sem TLS de aplicação nesse trecho. PUBLIC_API_URL é a origem HTTPS pública do Spring, sem caminho. Apenas o stream longo vai diretamente do navegador à API. Validar CORS, expiração, buffering e reconexão no ambiente real antes do piloto. Segredos por ambiente. CI executa testes e builds antes de qualquer publicação.

### Recuperação e encerramento do CD-010

A API em réplica única drena streams no fechamento do contexto, antes da espera do servidor HTTP. A reserva de stream anterior à drenagem não autoriza um novo AsyncContext durante a parada. Encerrar o processo perde avisos transitórios. A reconciliação REST continua obrigatória. A sonda usa PORT (8180 por padrão), readiness e validação JDBC com limite de um segundo após a aquisição. A validação do pool também tem limite de um segundo. Conexões lentas podem ser descartadas durante degradação da rede.

O backup lógico do PostgreSQL 17 captura a visão MVCC, incluindo histórico Flyway, autoria e reservas idempotentes. A comparação ordenada custa ordenação por tabela e leitura integral. Monitorar retenção de versões, temporários e disco. O intervalo desde a última cópia determina a exposição a perda. Antes de reabrir após restauração, rotacionar JWT_SECRET e conciliar pagamentos com a loja. Ver [procedimento](slices/CD-010.md) e [evidências](slices/CD-010-homologacao.md).

# Revisão externa da implementação CD-003 · Comanda Digital · v1

Atue como tech lead independente e responda em pt-BR. Determine se os 12 critérios do CD-003 foram atendidos sem regressão na autenticação e na administração global. Confronte a especificação com as migrations, a implementação e os testes. Use os destinos do CD-003 quando divergirem dos slices anteriores.

## Escopo e decisões fechadas

Revise exclusivamente as configurações da unidade, a equipe, as mesas físicas e o catálogo SIMPLE. O ADMIN é global. OWNER e MANAGER acessam gestão. O gerente consulta as configurações e só administra operacionais. A solução é online, em réplica única. Não proponha antecipar atendimento, composição, cozinha, caixa ou mensageria.

A extração técnica inicial está no commit 4831ee7. Considere fechados o HTTP 403 antes do streaming via proxy, a validação de JSON bruto pelo Jackson após a filtragem no BFF, as unicidades com lower, a ordem por texto e ID e a criação transacional sem FK inversa. A versão do produto é a precondição pública do preço. A revisão interna da variação acompanha alterações de preço. A revogação é aritmética e a auditoria é transacional e imutável.

## Questões abertas

O canal de entrega de senha temporária fora da aplicação continua aberto. Verifique se a política contextual permanece correta após espera por locks, se há acessos sem escopo ou exposição de dados pessoais e se as projeções e contagens coincidem. Avalie a precedência dos erros, os contratos nas duas camadas, os riscos de escrita SQL direta e o custo das páginas profundas. Examine foco, teclado, sessão indisponível, retorno e conflito em 360 e 1280 px. Diferencie resultados locais de garantias em produção. A execução remota da CI não foi confirmada.

## Resposta solicitada

Apresente achados em ordem de gravidade, cada um com critério afetado, arquivo e trecho, evidência reproduzível, impacto, recomendação mínima e teste de regressão. Distinga falhas comprovadas, lacunas de teste e riscos. Inclua uma matriz dos 12 critérios com evidências e pendências. Conclua com parecer de aprovação, aprovação com ressalvas ou bloqueio e identifique as correções obrigatórias.

---

# Material da entrega · 28/12/2026

O README registra verificações, volumes e planos. Os 100 arquivos abaixo preservam o conteúdo local entre delimitadores. Cada SHA-256 identifica os bytes originais, sem os delimitadores. Foram excluídos outros pacotes de revisão, arquivos de ambiente, logs brutos, wrappers, lockfile npm, dependências e artefatos de build.

## AGENTS.md

SHA-256 821a87263f69ed58cbfb85f80dac990f41738def032efa960b948eee7c2dec3d

~~~~~~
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

~~~~~~

## README.md

SHA-256 27c4ee1911c5d94e246dd24a4034c4de99933c9ab97a480580f4e0cfb3a6bbde

~~~~~~
# Comanda Digital

O [CD-003](docs/slices/CD-003.md) permite configurar uma loja e administrar equipe, mesas e cardápio simples. Preserva a administração global de unidades do [CD-002](docs/slices/CD-002.md) e a autenticação do [CD-001](docs/slices/CD-001.md). A aplicação local usa Docker Desktop com Compose v2, PowerShell e Node.js 24 com npm. As portas 3100 e 8180 devem estar livres. PostgreSQL 17 fica na rede interna do Compose.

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

O proprietário troca a senha e entra novamente em `/gestao`. Em **Configurações da loja**, ajuste preferências e horário de corte. Em **Equipe**, cadastre a gerência e a equipe operacional. O gerente pode consultar configurações e administrar apenas garçons, operadores de caixa e cozinha. Os dois perfis podem cadastrar mesas e criar uma categoria ativa antes de incluir um produto em **Cardápio**. Use preço em reais, por exemplo 12,50. Os perfis operacionais entram em `/inicio`. Atendimento e recebimento ficam para outras etapas.

O Flyway aplica as migrations até a V3 na partida. Em bases V1 o nome cadastral é preservado, o de exibição recebe o nome sem espaços nas pontas e o slug recebe `unit-<uuid>`. O fuso inicial é `America/Sao_Paulo`. Os horários de criação e edição refletem a migração, pois os originais são desconhecidos. Confira os fusos antes da operação. A V3 inicia a revisão de cadastro das contas em zero e preserva os dados da V2, inclusive a versão de autenticação. Não há criação retroativa de proprietários ou eventos.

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

### Cobertura do CD-003

| Aceite | Evidência reproduzível |
| --- | --- |
| 01 | AdministrationTest.migrationAndConstraints compara dados em V2 e V3. StoreTest verifica constraints e rollback da criação com preço |
| 02–05 | StoreTest cobre os 22 pares, isolamento A↔B, preferências, política de equipe e revogação. PasswordsTest e StorePolicyTest cobrem limites e papéis |
| 06–09 | StoreTest verifica ciclo dos cadastros, 17 ações, concorrência observada por pg_blocking_pids, falhas da auditoria e disputa com comandos de sessão e ADMIN |
| 10–11 | store.test.ts, management.test.tsx, access.test.ts, bff.test.ts e session.spec.ts com store.ts cobrem BFF, proxy, conversão, formulários e jornada com seis perfis nas cinco páginas, em 360 e 1280 px |
| 12 | StoreTest.plansAndProgress usa pg_stat_statements e EXPLAIN ANALYZE. O workflow CD-003 roda em push e pull request |

### Medição local em 28/12/2026

**71 testes executados e 71 aprovados** com JDK 21, Node.js 24, Docker Desktop e Chromium. Contagem por caso de teste, sem contar novamente as iterações por papel, rota ou largura.

| Etapa | Resultado |
| --- | --- |
| `mvnw clean verify` | 31/31 em 8 classes, 0 falhas, 0 erros e 0 ignorados |
| `npm run lint` e `npm run typecheck` | Ambos com saída 0 |
| `npm test` | 39/39 em 6 arquivos Vitest |
| `npm run build` | Saída 0, 6/6 páginas estáticas geradas e cinco rotas de gestão dinâmicas |
| `.\testar-e2e.ps1` | 1/1 em 37,0 s, incluindo status HTTP 403 nas cinco páginas e limpeza do ambiente isolado |

As etapas locais passaram. A execução remota do workflow depende de push ou pull request.

O PostgreSQL 17.11 registrou **3 consultas** por requisição com páginas de 1 e 100 itens nas quatro coleções. A amostra usou 102 contas, 100 mesas, 101 categorias e 10.000 produtos com uma variação cada. As consultas correspondem à sessão, contagem e página. Filtrar produtos por categoria acrescenta uma validação de escopo.

| Consulta de produtos | Plano observado | Tempo de execução |
| --- | --- | ---: |
| Primeiros 100 | Index Scan em product_page e joins indexados | 0,963 ms |
| 100 após OFFSET 9.900 | Hash joins e ordenação de 10.000 linhas | 46,941 ms |
| Contagem | Hash joins e agregação | 13,338 ms |

A primeira página aproveita o índice em unidade, nome e ID. Contagem exata pode custar O(N) e a ordenação da página profunda O(N log N). Os índices de ordenação aumentam o custo de escrita. Reavaliar paginação por cursor se o uso de páginas profundas crescer.

Nas cinco disputas por revisão, a fila com dois comandos ficou observável após 39 a 60 ms e os dois terminaram entre 21 e 40 ms depois da liberação. Em outra prova, uma edição independente em A e um cadastro em B terminaram em 65 ms no total enquanto uma mesa de A permanecia bloqueada. São amostras locais com bloqueio deliberado, sem garantia de latência em produção.

## Decisões de implementação

O JWT dura **12 horas** por padrão, sem renovação, para cobrir turnos de pizzaria que atravessam a meia-noite. A duração conta a partir do login. Configure `JWT_TTL_HOURS` com um inteiro positivo para novos tokens. Uma validade maior prolonga a exposição de uma sessão esquecida até a revogação ou expiração. `JWT_SECRET` exige pelo menos 32 bytes UTF-8 sem espaços nas pontas.

A consulta por chave primária traz a unidade no mesmo acesso. A busca de login usa e-mail normalizado único. Ambos os caminhos usam índices B-tree, com custo de busca O(log n) e quantidade constante de consultas. O hash BCrypt de custo 11 roda antes da escrita. Tanto a troca quanto a saída exigem conta ativa, versão atual e unidade ativa quando aplicável. A saída altera somente a versão. O PostgreSQL aceita uma única escrita por versão e a sessão perdedora recebe 401. A versão por conta simplifica a revogação e impede sair de um único dispositivo de forma independente.

A escrita administrativa usa JDBC e TransactionTemplate para controlar o lock por unidade, retornar a linha atualizada e traduzir somente as duas violações únicas conhecidas após rollback. A autenticação continua via JPA com Hibernate em validate. O cadastro é atômico com configurações, proprietário e auditoria. Edições e mudanças de situação usam version e 409. Em timeout recarregue a lista antes de decidir se deve repetir. A desativação incrementa auth_version em lote, com custo proporcional às contas atingidas e locks até o commit.

O BFF limita comandos JSON a 16 KiB, valida campos e encaminha o texto original ao Jackson. A loja usa revisão da raiz, com revisão interna da variação para mudanças de preço. O cadastro de produto e preço é atômico pela API. A ausência de FK inversa permite produto sem preço via escrita SQL direta. A conta inicial depende de uma única réplica. Antes de mudar esse modelo, rever a concorrência do provisionamento.

~~~~~~

## docs/ARCHITECTURE.md

SHA-256 6946df4f8f8ade9a2af3cfec5abdb0bc249cfee5d77d320afcdd725254ab4950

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

No [CD-003](slices/CD-003.md), `proxy.ts` verifica a sessão antes do streaming em gestão. Cada página também valida a sessão no servidor, com uma segunda consulta para não confiar em identidade fornecida pelo navegador. A API aplica a autorização definitiva. O BFF valida o contrato de entrada e preserva o texto JSON até o Jackson decidir duplicatas e tipos numéricos.

Nos cadastros da loja, o lock compartilhado da unidade permite edições independentes e espera pela desativação administrativa. Em seguida, `identity` estabiliza ator e eventual conta alvo por UUID. A revisão de cadastro é distinta de `auth_version`. Produto protege preço e demais campos com uma única revisão pública. A criação atômica pelo catálogo garante a presença da variação. A FK direta e a unicidade impedem órfãos e duplicatas, mas SQL externo poderia criar produto sem variação.

- Índice único parcial por `(tenant_id, table_id)` para TABLE em OPEN ou CLOSING. Abrir sob lock da mesa. Transferir com locks das mesas em ordem de ID, depois da comanda, revalidando origem e destino. Confirmar mudança, histórico e auditoria juntos.
- Serializar envio, cancelamento e pagamento por comanda, nunca por restaurante. Quando aplicável, adquirir primeiro o turno, depois a comanda e por fim os itens em ordem estável. Fechar turno sob o mesmo lock dos recebimentos. Usar revisão e transição condicional para preparo e edição de cadastro. Conflito de estado retorna 409.
- Uma `Idempotency-Key` por intenção de envio, transferência, decisão ou pagamento. BFF preserva a chave. Unicidade por tenant, autor, operação e chave. Incluir alvo e conteúdo na impressão digital da requisição. Reservar chave e persistir resultado com a operação na mesma transação. Repetição autorizada idêntica retorna o resultado original, conteúdo diferente retorna 409, rollback permite repetir. Revalidar autorização antes do replay.
- Buscar preços em lote, montar projeções de mesas e fila sem N+1 e paginar históricos. Indexar por tenant e filtros de estado/data. Agregar pagamentos e itens separadamente antes de combinar totais.

## Execução e deploy

Localmente, `iniciar.ps1` prepara API e PostgreSQL via Docker Compose e inicia Next.js pelo npm. Em produção, frontend e BFF na Vercel, API em contêiner no Railway e PostgreSQL em rede privada. Apenas o stream longo vai diretamente do navegador à API. Validar CORS, expiração, buffering e reconexão no ambiente real antes do piloto. Segredos por ambiente. CI executa testes e builds antes de qualquer publicação.

~~~~~~

## docs/DOMAIN_AND_RULES.md

SHA-256 17229adb981c4c4c5e17c0d342215b8c73cbab7963306c0ffb6845298be71671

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

~~~~~~

## docs/SLICES.md

SHA-256 709040c04a354d6a0070bc9ff335b8a3a8b9ee4baf682a8e6b9811e4eb762786

~~~~~~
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

~~~~~~

## docs/slices/CD-003.md

SHA-256 85f3bb8a9260980096f0be3daa7317b06bac21021ca6f44b517910fc457e0c7d

~~~~~~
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

~~~~~~

## docs/slices/CD-002.md

SHA-256 deedb4cd436dc3b4da9c1d96844ba11a375bd9261390ae90c1ec812f96d97e38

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

## docs/slices/CD-001.md

SHA-256 9a9b0d61ab7eaaa5d3492cb8749f2e630303d625b1a0bb1ed0c221d63595e2ad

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

## .github/workflows/ci.yml

SHA-256 9a7b3966575dcfd0fd96cfb66397c3a3a9b291c083318989929b424403238380

~~~~~~
name: CD-003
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

## comanda-digital-backend/.dockerignore

SHA-256 6f643dfdd4c397ea332e16b0cc224a6b9683c126b3bd65af146c2ca70d30fea5

~~~~~~
*
!mvnw
!.mvn
!pom.xml
!src

~~~~~~

## comanda-digital-backend/Dockerfile

SHA-256 c4c61033cb32e0e1c9e3bb6baf7c9dfc63f1e8b5a781e0805ff7049f59dc3570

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

SHA-256 40f158d1124b8baec287967e4ccfb199b8d853ba7c679397558b38356c9d8185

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

## comanda-digital-backend/src/main/java/br/com/comanda/Application.java

SHA-256 a4310821be9aa43bb79fb9e0c0b5eecb2687e46f3315969c7858bcd7dba31a99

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

SHA-256 b036b1f16aed003f5d4e88d801fb8c41ab719ef64e522c9d5a0b58c1523aa314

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
        record(command, target, "TENANT", target, action, changes);
    }

    public void record(Command command, UUID tenant, String type, UUID target, String action, Map<String, ?> changes) {
        jdbc.update("""
            insert into audit_event (id,tenant_id,actor_id,actor_role,action,target_type,target_id,correlation_id,changes)
            values (?,?,?,?,?,?,?,?,?::jsonb)
            """, UUID.randomUUID(), tenant, command.actor(), command.role(), action, type, target,
                command.correlation(), mapper.writeValueAsString(changes));
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/catalog/Categories.java

SHA-256 60002f1f0bb108b50cba420cf6702dc342380c589461530057777030bb2447b1

~~~~~~
package br.com.comanda.catalog;

import br.com.comanda.tenant.*;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/categories")
class Categories extends StoreCollection<Categories.Create,Categories.Update> {
    record Create(@NotNull String name) {}
    record Update(@NotNull String name, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) implements Edit {}

    Categories(StoreCommands commands) {
        super(commands,"category","r.name,r.created_at as \"createdAt\",r.updated_at as \"updatedAt\"",
                "","name","CATEGORY","name","active","version");
    }

    protected void insert(UUID tenant, UUID id, Create input, String ignored) {
        text(input.name,"name",150);
        commands.jdbc().update("insert into category (tenant_id,id,name) values (?,?,?)",
                tenant,id,input.name);
    }

    protected boolean unchanged(Update input, Map<String,Object> row) {
        return input.name.equals(row.get("name"));
    }

    protected void update(UUID tenant, UUID id, Update input, Map<String,Object> current) {
        text(input.name,"name",150);
        commands.jdbc().update("""
                update category set name=?,version=version+1,updated_at=clock_timestamp()
                where tenant_id=? and id=?
                """,input.name,tenant,id);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/catalog/Products.java

SHA-256 1474c3f4249968b355c12f34fe4de99291f92dd843fb40aaf33b2b19448106a8

~~~~~~
package br.com.comanda.catalog;

import br.com.comanda.tenant.*;
import br.com.comanda.shared.ApiFailure;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/products")
class Products extends StoreCollection<Products.Create,Products.Update> {
    record Create(@NotNull String categoryId, @NotNull String name, @NotNull @Pattern(regexp="BAR|KITCHEN") String destination,
                  @NotNull String price) {}
    record Update(@NotNull String categoryId, @NotNull String name, @NotNull @Pattern(regexp="BAR|KITCHEN") String destination,
                  @NotNull String price, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) implements Edit {}

    Products(StoreCommands commands) {
        super(commands,"product","""
                r.name,r.type,r.destination,r.created_at as "createdAt",r.updated_at as "updatedAt",
                c.id as "categoryId",c.name as "categoryName",c.active as "categoryActive",
                v.price::text as price,(r.active and c.active) as available
                ""","""
                join category c on (c.tenant_id,c.id)=(r.tenant_id,r.category_id)
                join product_variant v on (v.tenant_id,v.product_id)=(r.tenant_id,r.id)
                ""","name","PRODUCT","categoryId","name","type","destination","price","active","version");
    }

    protected void validateCategory(UUID tenant, UUID category) {
        if (commands.jdbc().queryForList("select id from category where tenant_id=? and id=?",
                UUID.class,tenant,category).isEmpty()) throw ApiFailure.missing();
    }

    private Map<String,Object> lock(UUID tenant, UUID category) {
        return commands.jdbc().queryForList("select name,active from category where tenant_id=? and id=? for share",
                tenant,category).stream().findFirst().orElseThrow(ApiFailure::missing);
    }

    private void requireActive(Object active) {
        if (!Boolean.TRUE.equals(active))
            throw new ApiFailure(409,"CATEGORY_INACTIVE","Escolha uma categoria ativa.");
    }

    protected void insert(UUID tenant, UUID id, Create input, String ignored) {
        text(input.name,"name",150);
        var price=decimal(input.price,false);
        UUID category=uuid(input.categoryId);
        requireActive(lock(tenant,category).get("active"));
        commands.jdbc().update("""
                insert into product (tenant_id,id,category_id,name,type,destination) values (?,?,?,?,'SIMPLE',?)
                """,tenant,id,category,input.name,input.destination);
        commands.jdbc().update("insert into product_variant (tenant_id,id,product_id,price) values (?,?,?,?)",
                tenant,UUID.randomUUID(),id,price);
    }

    protected void references(UUID tenant, Update input, Map<String,Object> row, Boolean active) {
        UUID category=input==null ? (UUID)row.get("categoryId") : uuid(input.categoryId);
        var target=lock(tenant,category);
        if (category.equals(row.get("categoryId"))) {
            row.put("categoryName",target.get("name"));
            row.put("categoryActive",target.get("active"));
            row.put("available",(boolean)row.get("active") && (boolean)target.get("active"));
        } else {
            StoreCommands.check((long)row.get("version"),input.version);
            requireActive(target.get("active"));
        }
    }

    protected void transition(UUID tenant, UUID id, boolean active, Map<String,Object> current) {
        if (active) requireActive(current.get("categoryActive"));
        super.transition(tenant,id,active,current);
    }

    protected boolean unchanged(Update input, Map<String,Object> row) {
        return input.name.equals(row.get("name")) && input.price.equals(row.get("price"))
                && input.destination.equals(row.get("destination")) && uuid(input.categoryId).equals(row.get("categoryId"));
    }

    protected void update(UUID tenant, UUID id, Update input, Map<String,Object> row) {
        text(input.name,"name",150);
        var price=decimal(input.price,false);
        commands.jdbc().update("""
                update product set name=?,category_id=?,destination=?,version=version+1,updated_at=clock_timestamp()
                where tenant_id=? and id=?
                """,input.name,uuid(input.categoryId),input.destination,tenant,id);
        if (!input.price.equals(row.get("price")))
            commands.jdbc().update("""
                    update product_variant set price=?,version=version+1,updated_at=clock_timestamp()
                    where tenant_id=? and product_id=?
                    """,price,tenant,id);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Account.java

SHA-256 c2c8e48a401d47273efb2f1eed854d99b5c2fdc80b97419ca720488b9413d065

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
    long version;
    @ManyToOne(fetch = FetchType.LAZY) Tenant tenant;

    public UUID id() { return id; }
    public UUID tenantId() { return tenant.id(); }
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

SHA-256 f068a8994d4523ed65d9d307e20a18aa3ab3f2b853636e34756a90f3b8126a3d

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

SHA-256 768c97ae4bed0e3404fc2997df3ae14eaba31df1fe9cee97d363a7ccb1bfadbb

~~~~~~
package br.com.comanda.identity;

import br.com.comanda.shared.Errors;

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

SHA-256 83f7bf5e9f876423747afd2d29a7e07ca2279f70caac56f27b8be0af08312f8f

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

## comanda-digital-backend/src/main/java/br/com/comanda/identity/OwnerAccounts.java

SHA-256 8cae4ae90be888ca94ded0a27cd765a3db9de2bf4ee7a3f372b9f7d667c76c6e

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

SHA-256 cf591dc0ff656251c2ea36e1e69ea077e04a2888eccce93d360f909c6c75bc21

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

SHA-256 e6f791f22c11cb589e65bed459a9bf931ff3fa7ead5952f103c69c2199f6635a

~~~~~~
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
                        .requestMatchers(HttpMethod.PUT, "/store/settings").hasRole("OWNER")
                        .requestMatchers(HttpMethod.GET, "/store/settings", "/store/{resource:team|tables|categories|products}",
                                "/store/{resource:team|tables|categories|products}/{id}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.POST, "/store/{resource:team|tables|categories|products}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.PUT, "/store/{resource:team|tables|categories|products}/{id}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.PATCH, "/store/{resource:team|tables|categories|products}/{id}/status").hasAnyRole("OWNER","MANAGER")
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
            if (path.startsWith("/store/")) res.setHeader("Cache-Control", "private, no-store");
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

## comanda-digital-backend/src/main/java/br/com/comanda/identity/TeamAccounts.java

SHA-256 ab96c3583e0dd948414015aea4110c4224828bc2c71f9b08b530f9ef1749b0c7

~~~~~~
package br.com.comanda.identity;

import br.com.comanda.shared.ApiFailure;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public record TeamAccounts(JdbcTemplate jdbc, PasswordEncoder encoder) {
    public static String normalize(String email) { return Passwords.normalize(email); }

    public String hash(String value) {
        if (!Passwords.valid(value)) throw ApiFailure.invalid("temporaryPassword");
        return encoder.encode(value);
    }

    public void lock(Account actor, UUID target) {
        // Ordem de bytes do PostgreSQL, não a comparação de longs com sinal de UUID.
        boolean first = target != null && target.toString().compareTo(actor.id.toString()) < 0;
        if (first) lockTarget(actor.tenantId(),target);
        if (jdbc.queryForList("""
                select id from user_account where tenant_id=? and id=? and active and not must_change_password
                and role=? and auth_version=? for share
                """, UUID.class, actor.tenantId(),actor.id,actor.role,actor.authVersion).isEmpty())
            throw ApiFailure.revoked();
        if (!first && target != null && !target.equals(actor.id)) lockTarget(actor.tenantId(),target);
    }

    private void lockTarget(UUID tenant, UUID id) {
        if (jdbc.queryForList("select id from user_account where tenant_id=? and id=? for update",
                UUID.class,tenant,id).isEmpty()) throw ApiFailure.missing();
    }

    public void create(UUID tenant, UUID id, String name, String email, String role, String hash) {
        jdbc.update("""
                insert into user_account (tenant_id,id,name,email,role,password_hash,active,must_change_password)
                values (?,?,?,?,?,?,true,true)
                """,tenant,id,name,email,role,hash);
    }

    public void edit(UUID tenant, UUID id, String name, String email, String role) {
        jdbc.update("""
                update user_account set name=?, email=?, role=?, version=version+1,
                auth_version=auth_version+case when email<>? or role<>? then 1 else 0 end
                where tenant_id=? and id=?
                """,name,email,role,email,role,tenant,id);
    }

    public void status(UUID tenant, UUID id, boolean active) {
        jdbc.update("""
                update user_account set active=?, version=version+1, auth_version=auth_version+?
                where tenant_id=? and id=?
                """,active,active?0:1,tenant,id);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Tokens.java

SHA-256 1896f1b2d3c64d4bc554a673416331adccef4f0455a52110b90a9c5af8fcd44c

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

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Tables.java

SHA-256 e4efd0409c46d6d279266cd0ade22df0b70c0f48d2b2fad96324c4dde60deb1c

~~~~~~
package br.com.comanda.ordering;

import br.com.comanda.tenant.*;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/tables")
class Tables extends StoreCollection<Tables.Create,Tables.Update> {
    record Create(@NotNull String label, @NotNull @Positive Integer capacity) {}
    record Update(@NotNull String label, @NotNull @Positive Integer capacity, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) implements Edit {}

    Tables(StoreCommands commands) {
        super(commands,"dining_table","r.label,r.capacity,r.created_at as \"createdAt\",r.updated_at as \"updatedAt\"",
                "","label","TABLE","label","capacity","active","version");
    }

    protected void insert(UUID tenant, UUID id, Create input, String ignored) {
        text(input.label,"label",50);
        commands.jdbc().update("insert into dining_table (tenant_id,id,label,capacity) values (?,?,?,?)",
                tenant,id,input.label,input.capacity);
    }

    protected boolean unchanged(Update input, Map<String,Object> row) {
        return input.label.equals(row.get("label")) && input.capacity.equals(row.get("capacity"));
    }

    protected void update(UUID tenant, UUID id, Update input, Map<String,Object> current) {
        text(input.label,"label",50);
        commands.jdbc().update("""
                update dining_table set label=?,capacity=?,version=version+1,updated_at=clock_timestamp()
                where tenant_id=? and id=?
                """,input.label,input.capacity,tenant,id);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/ApiFailure.java

SHA-256 098adb04bdd4f028beb926ef200adb66d89aba9d28e44df68686cec113c3fc5c

~~~~~~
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

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/Errors.java

SHA-256 28d9432ab595b21cd4ba7b4dd1be0fd6387fd6267e071f83f916e17d96c19304

~~~~~~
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
        return ResponseEntity.status(ex.status).body(ex.problem);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Problem> failure(Exception ex) {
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

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/Health.java

SHA-256 e99361c19b9b3e8013d5398f729a852fc860afacf00b1d418d0287dedde40d88

~~~~~~
package br.com.comanda.shared;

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

## comanda-digital-backend/src/main/java/br/com/comanda/shared/StrictJson.java

SHA-256 3a9b631beabc9a917ab9da01142e871be2cf8d4c4ff0d19b0e24f2ad9681a17c

~~~~~~
package br.com.comanda.shared;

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
        return builder -> builder.enable(tools.jackson.core.StreamReadFeature.STRICT_DUPLICATE_DETECTION)
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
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

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/Failure.java

SHA-256 fcc6e6fd686352341c6cf1aa1c6395b487d02e6319def92609f06d5ddae0ed10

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

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/Settings.java

SHA-256 845ed29258820ff5285b5fd5e1a9eb863a67674a7ec287526be154b2cfd74b0e

~~~~~~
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
record Settings(StoreCommands commands) {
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
            return after;
        });
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/StoreCollection.java

SHA-256 df91917f2b33ecb1a3ca276c97c1f1e063b58a25cb4e2e861ff0f7ae78d728f8

~~~~~~
package br.com.comanda.tenant;

import br.com.comanda.identity.Account;
import br.com.comanda.shared.ApiFailure;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.sql.Timestamp;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

// Cada módulo fornece apenas SQL constante e as regras de alteração da sua raiz.
public abstract class StoreCollection<C,E extends StoreCollection.Edit> {
    public interface Edit { Long version(); }
    public record Status(@NotNull Boolean active, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) {}
    public record Page(List<Map<String,Object>> items, int page, int size, long totalElements) {}

    protected final StoreCommands commands;
    private final String table, projection, joins, order, action;
    private final String[] fields;

    protected StoreCollection(StoreCommands commands, String table, String projection, String joins,
                              String order, String action, String... fields) {
        this.commands=commands;
        this.table=table;
        this.projection="select r.id,r.active,r.version," + projection;
        this.joins=" from " + table + " r " + joins + " where r.tenant_id=?";
        this.order=order;
        this.action=action;
        this.fields=fields;
    }

    protected abstract void insert(UUID tenant, UUID id, C input, String hash);
    protected abstract void update(UUID tenant, UUID id, E input, Map<String,Object> current);
    protected abstract boolean unchanged(E input, Map<String,Object> current);
    protected String prepare(Account actor, C input) { return null; }
    protected String scope(Account actor) { return ""; }
    protected void visible(Account actor, Map<String,Object> row) {}
    protected void authorize(Account actor, Map<String,Object> row, E input) {}
    protected void references(UUID tenant, E input, Map<String,Object> row, Boolean active) {}
    protected void validateCategory(UUID tenant, UUID category) { throw ApiFailure.invalid("categoryId"); }
    protected UUID accountTarget(UUID id) { return null; }

    protected void transition(UUID tenant, UUID id, boolean active, Map<String,Object> current) {
        commands.jdbc().update("update "+table+" set active=?,version=version+1,updated_at=clock_timestamp() where tenant_id=? and id=?",
                active,tenant,id);
    }

    private static int number(String value, int min, int max) {
        if (!value.matches("[0-9]{1,8}")) throw ApiFailure.invalid("query");
        int result=Integer.parseInt(value);
        if (result<min || result>max) throw ApiFailure.invalid("query");
        return result;
    }

    private List<Map<String,Object>> rows(String sql, Object... args) {
        var rows=commands.jdbc().queryForList(projection+sql,args);
        rows.forEach(row -> row.replaceAll((key,value) -> value instanceof Timestamp t ? t.toInstant() : value));
        return rows;
    }

    private Map<String,Object> read(UUID tenant, UUID id) {
        return rows(joins+" and r.id=?",tenant,id).stream().findFirst().orElseThrow(ApiFailure::missing);
    }

    @GetMapping
    public Page list(@AuthenticationPrincipal Account actor, @RequestParam MultiValueMap<String,String> query) {
        var args=new ArrayList<Object>();
        args.add(actor.tenantId());
        String sql=joins+scope(actor);
        int page=0, size=20;
        for (var entry: query.entrySet()) {
            String value=entry.getValue().getFirst();
            if (entry.getValue().size()!=1 || value==null) throw ApiFailure.invalid("query");
            switch (entry.getKey()) {
                case "page" -> page=number(value,0,21474836);
                case "size" -> size=number(value,1,100);
                case "active" -> {
                    if (!value.matches("true|false")) throw ApiFailure.invalid("active");
                    sql+=" and r.active=?";
                    args.add(Boolean.valueOf(value));
                }
                case "categoryId" -> {
                    UUID category=uuid(value);
                    validateCategory(actor.tenantId(),category);
                    sql+=" and r.category_id=?";
                    args.add(category);
                }
                default -> throw ApiFailure.invalid("query");
            }
        }
        long total=commands.jdbc().queryForObject("select count(*)"+sql,Long.class,args.toArray());
        args.add(size);
        args.add(page*size);
        return new Page(rows(sql+" order by r."+order+",r.id limit ? offset ?",args.toArray()),page,size,total);
    }

    @GetMapping("/{id}")
    public Object detail(@AuthenticationPrincipal Account actor, @PathVariable String id, @RequestParam Map<String,String> query) {
        noQuery(query);
        var row=read(actor.tenantId(),uuid(id));
        visible(actor,row);
        return row;
    }

    @PostMapping(consumes="application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public Object create(@AuthenticationPrincipal Account actor, @RequestBody @Valid C input, @RequestParam Map<String,String> query) {
        noQuery(query);
        String hash=prepare(actor,input);
        return commands.write(actor,null,() -> {
            UUID id=UUID.randomUUID();
            insert(actor.tenantId(),id,input,hash);
            return result(actor,id,"CREATED",Map.of());
        });
    }

    @PutMapping(value="/{id}",consumes="application/json")
    public Object edit(@AuthenticationPrincipal Account actor, @PathVariable String id, @RequestBody @Valid E input,
                       @RequestParam Map<String,String> query) {
        noQuery(query);
        return change(actor,uuid(id),input.version(),input,null);
    }

    @PatchMapping(value="/{id}/status",consumes="application/json")
    public Object status(@AuthenticationPrincipal Account actor, @PathVariable String id, @RequestBody @Valid Status input,
                         @RequestParam Map<String,String> query) {
        noQuery(query);
        return change(actor,uuid(id),input.version(),null,input.active());
    }

    private Object change(Account actor, UUID id, long version, E input, Boolean active) {
        UUID tenant=actor.tenantId();
        UUID account=accountTarget(id);
        return commands.write(actor,account,() -> {
            if (account==null && commands.jdbc().queryForList("select id from "+table+" where tenant_id=? and id=? for update",
                    UUID.class,tenant,id).isEmpty()) throw ApiFailure.missing();
            var current=read(tenant,id);
            authorize(actor,current,input);
            references(tenant,input,current,active);
            StoreCommands.check((long)current.get("version"),version);
            if (active!=null) {
                if (active.equals(current.get("active")))
                    throw new ApiFailure(409,"INVALID_TRANSITION","Cadastro já está nessa situação.");
                transition(tenant,id,active,current);
                return result(actor,id,active?"ACTIVATED":"DEACTIVATED",current);
            }
            if (unchanged(input,current)) return current;
            update(tenant,id,input,current);
            return result(actor,id,"UPDATED",current);
        });
    }

    private Object result(Account actor, UUID id, String suffix, Map<String,Object> previous) {
        var row=read(actor.tenantId(),id);
        commands.event(actor,table.toUpperCase(Locale.ROOT),id,action+"_"+suffix,previous,row,fields);
        return row;
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/StoreCommands.java

SHA-256 c98ef2f305ce01a099acc0c637b0b731ec91d6f53011ba400635a8d379b10933

~~~~~~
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
            "uq_table_label","TABLE_CONFLICT","uq_category_name","CATEGORY_CONFLICT","uq_product_name","PRODUCT_CONFLICT");

    public <T> T write(Account actor, UUID accountTarget, Supplier<T> work) {
        try {
            return tx.execute(ignore -> {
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

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/StoreInput.java

SHA-256 01cbbae5bfbcaf823bbe4fd4cb61f9ca2033327ccaeb029d77680a0acc6abbf8

~~~~~~
package br.com.comanda.tenant;

import br.com.comanda.shared.ApiFailure;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class StoreInput {
    private StoreInput() {}

    public static UUID uuid(String input) {
        if (!input.matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}")) throw ApiFailure.invalid("id");
        return UUID.fromString(input);
    }

    public static void noQuery(Map<String,?> query) {
        if (!query.isEmpty()) throw ApiFailure.invalid("query");
    }

    public static void text(String value, String field, int limit) {
        if (value.isEmpty() || value.codePointCount(0,value.length())>limit || !value.equals(value.strip())
                || Character.isSpaceChar(value.codePointAt(0)) || Character.isSpaceChar(value.codePointBefore(value.length()))
                || value.codePoints().anyMatch(Character::isISOControl) || !StandardCharsets.UTF_8.newEncoder().canEncode(value))
            throw ApiFailure.invalid(field);
    }

    public static BigDecimal decimal(String value, boolean fee) {
        if (value.matches("(0|[1-9][0-9]{0,11})[.][0-9]{2}")) {
            var amount = new BigDecimal(value);
            if (fee ? amount.compareTo(BigDecimal.valueOf(100))<=0 : amount.signum()>0) return amount;
        }
        throw ApiFailure.invalid(fee?"serviceFeePercentage":"price");
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/Team.java

SHA-256 8c810dfd055784a7749ed9451b5142950952d7f33db207a1f75aeea451b7a170

~~~~~~
package br.com.comanda.tenant;

import br.com.comanda.identity.Account;
import br.com.comanda.identity.TeamAccounts;
import br.com.comanda.shared.ApiFailure;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/team")
class Team extends StoreCollection<Team.Create,Team.Update> {
    private final TeamAccounts accounts;
    private static final String ROLES="ADMIN|OWNER|MANAGER|WAITER|CASHIER|KITCHEN";

    record Create(@NotNull String name, @NotBlank @Email @Size(max=254) String email,
                  @NotNull @Pattern(regexp=ROLES) String role, @NotNull String temporaryPassword) {
        Create { email=TeamAccounts.normalize(email); }
        @Override public String toString() { return "Create"; }
    }
    record Update(@NotNull String name, @NotBlank @Email @Size(max=254) String email,
                  @NotNull @Pattern(regexp=ROLES) String role, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) implements Edit {
        Update { email=TeamAccounts.normalize(email); }
    }

    Team(StoreCommands commands, TeamAccounts accounts) {
        super(commands,"user_account","r.name,r.email,r.role","","name","TEAM_MEMBER","name","email","role","active","version");
        this.accounts=accounts;
    }

    static boolean allowed(String actor, String role) {
        return switch (role) {
            case "WAITER","KITCHEN","CASHIER" -> actor.equals("OWNER") || actor.equals("MANAGER");
            case "MANAGER" -> actor.equals("OWNER");
            default -> false;
        };
    }

    protected UUID accountTarget(UUID id) { return id; }

    protected String scope(Account actor) {
        return actor.role().equals("OWNER") ? "" : " and r.role in ('WAITER','CASHIER','KITCHEN')";
    }

    protected void visible(Account actor, Map<String,Object> row) {
        if (!actor.role().equals("OWNER") && !allowed(actor.role(),(String)row.get("role"))) throw ApiFailure.denied();
    }

    protected void authorize(Account actor, Map<String,Object> row, Update input) {
        if (actor.id().equals(row.get("id")) || !allowed(actor.role(),(String)row.get("role"))
                || input!=null && !allowed(actor.role(),input.role)) throw ApiFailure.denied();
    }

    protected String prepare(Account actor, Create input) {
        if (!allowed(actor.role(),input.role)) throw ApiFailure.denied();
        text(input.name,"name",150);
        return accounts.hash(input.temporaryPassword);
    }

    protected void insert(UUID tenant, UUID id, Create input, String hash) {
        accounts.create(tenant,id,input.name,input.email,input.role,hash);
    }

    protected boolean unchanged(Update input, Map<String,Object> row) {
        return input.name.equals(row.get("name")) && input.email.equals(row.get("email")) && input.role.equals(row.get("role"));
    }

    protected void update(UUID tenant, UUID id, Update input, Map<String,Object> current) {
        text(input.name,"name",150);
        accounts.edit(tenant,id,input.name,input.email,input.role);
    }

    protected void transition(UUID tenant, UUID id, boolean active, Map<String,Object> current) {
        accounts.status(tenant,id,active);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/Tenant.java

SHA-256 5c6a9ff5c0931152f2d5c12f23a5a92d4096d525d4f8544a0f55881304b92a6c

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

SHA-256 fc609021ef6343554b3f396e67be06fa82c6f5e73428f71ce7114713d0e7ac61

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

SHA-256 d1dd2e81db25031bb4e6d340cc340d055e291edb528500d6041ccf1ad303e29d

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

SHA-256 3809b8b279515065bc38dd70cb5f5fb6b8b38ba1b7bc7ec0e2aa8763d8dafe9e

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

SHA-256 a62decd60fe77cd48ab4c98e6309e2563fecf72621849193646083a65aacff15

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

SHA-256 e3e3ba93c909aad874c6b44b2bf60f96f27335f3239c667288dca54ef381af83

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

SHA-256 d3cda37d6f77b06c06d306864b01dce592606ab20ddff29513504143c3e2ee17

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

## comanda-digital-backend/src/main/resources/db/migration/V3__store_management.sql

SHA-256 6b604ae936fbc37ce828144c2c2655ecdf18df7c74633922fdf441ee4c7aa26b

~~~~~~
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

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/AdministrationTest.java

SHA-256 380112aee9c417f683c3934304967f68a54babf4fef718c54d7ed9d5163af030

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
        var upgrade = Flyway.configure().dataSource(dataSource).schemas("legacy").load();
        assertEquals(1,upgrade.migrate().migrationsExecuted);
        assertEquals(0,upgrade.migrate().migrationsExecuted);
        assertEquals(before,sql.queryForList(snapshot));
        assertEquals(2,count("legacy.user_account where version=0"));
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

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/ApiFixture.java

SHA-256 6b4001882eea5ebf04e212a101dcd1f59387d7762487b607749d1b4f21978543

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

SHA-256 e05f735376c8debc9b3998c0ca1cc71ef672c876e17032bc69a5fb2da9cc9656

~~~~~~
package br.com.comanda.identity;

import br.com.comanda.shared.Errors;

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

SHA-256 80c52bf23ee30a8a0050fa3abf26845ebc958b79695dde49ab5bc82bb29cd204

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

SHA-256 315cff2a658e0635274e8307095e3fb9301e83c4354e4dfdd26582b2d0388ba8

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
        assertEquals(3, sql.queryForObject("select count(*) from flyway_schema_history where success", Integer.class));
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/StoreTest.java

SHA-256 9c8f933a8338c01ecd95abc42fa65b3701888ab6ce566002d08ae66881436668

~~~~~~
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

class StoreTest extends ApiFixture {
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

    @Test void settingsAndStrictTokens() throws Exception {
        assertEquals("05:00",read(SETTINGS).get("businessDayStart").asString());
        assertEquals(read(SETTINGS),call("GET",SETTINGS,manager,null,200));
        call("PUT",SETTINGS,manager,settings("0.00","00:00",0),403);
        for (var body:List.of(settings("0.00","00:00",0),settings("100.00","23:59",1))) {
            var result=call("PUT",SETTINGS,owner,body,200);
            assertEquals(body.get("businessDayStart"),result.get("businessDayStart").asString());
            assertEquals(body.get("serviceFeePercentage"),result.get("serviceFeePercentage").asString());
        }
        for (var body:List.of(settings("100.01","05:00",2),settings("1.00","24:00",2),settings("1.00","05:00:00",2)))
            call("PUT",SETTINGS,owner,body,400);
        String valid=json.writeValueAsString(settings("1.00","05:00",2));
        for (String bad:List.of(valid+" {}",valid.replace("{","{\"version\":2,"),valid.replace("{","{\"displayName\":\"X\","),
                valid.replace(":2",":2.0"),valid.replace(":2",":-1"),valid.replace("\"1.00\"","1.00"),
                valid.replace("\"HIGHEST_PRICE\"","1"),valid.replace("false","\"false\""),valid.replace("false","null")))
            call("PUT",SETTINGS,owner,bad,400);
        call("GET",TABLE+"?page=0&page=0",owner,null,400);
        assertEquals(0,sql.queryForObject("select version from tenant where id=?",Integer.class,a));
        sql.update("update tenant set display_name='Nova' where id=?",a);
        assertEquals("Nova",read(SETTINGS).get("displayName").asString());
    }

    @Test void teamPermissionsAuditAndRevocation(CapturedOutput logs) throws Exception {
        read(TEAM+"/"+ownerId);
        call("GET",TEAM+"/"+managerId,manager,null,403);
        for (UUID id:List.of(managerId,ownerId,account(a,"OWNER"))) {
            call("PATCH",TEAM+"/"+id+"/status",manager,state(false,9),403);
            if (!id.equals(managerId)) call("PATCH",TEAM+"/"+id+"/status",owner,state(false,0),403);
        }
        for (String role:List.of("ADMIN","OWNER","MANAGER"))
            call("POST",TEAM,manager,member("a@example.test",role),403);
        String address=UUID.randomUUID()+"@example.test";
        String id=add(TEAM,member(address,"MANAGER"));
        String next=UUID.randomUUID().toString();
        change(login(address,password,200),password,next,204);
        String one=login(address,next,200), two=login(address,next,200);
        for (String role:List.of("WAITER","KITCHEN","CASHIER")) {
            var created=call("POST",TEAM,one,member(UUID.randomUUID()+"@example.test",role),201);
            var edit=Map.of("name","Ana","email",created.get("email").asString(),"role","MANAGER","version",0);
            call("PUT",TEAM+"/"+created.get("id").asString(),one,edit,403);
        }
        assertEquals(3,call("GET",TEAM,manager,null,200).get("totalElements").asInt());
        String updated=UUID.randomUUID()+"@example.test";
        var edit=Map.of("name","Bia","email",updated,"role","WAITER","version",0);
        call("PUT",TEAM+"/"+id,owner,edit,200);
        refused(one);
        refused(two);
        var account=accounts.findByEmail(updated).orElseThrow();
        assertEquals(2,account.authVersion);
        var actions=sql.queryForList("select changes::text from audit_event where target_id=? order by action",String.class,account.id);
        assertEquals(2,actions.size());
        assertEquals(json.valueToTree(Map.of("role","MANAGER","active",true,"version",0)),json.readTree(actions.getFirst()));
        var changes=json.readTree(actions.getLast());
        assertEquals(4,changes.size());
        assertTrue(changes.get("nameChanged").asBoolean() && changes.get("emailChanged").asBoolean());
        assertFalse(actions.toString().contains(password)||logs.getAll().contains(password));
        one=login(updated,next,200);
        two=login(updated,next,200);
        call("PATCH",TEAM+"/"+id+"/status",manager,state(false,1),200);
        call("PATCH",TEAM+"/"+id+"/status",manager,state(true,2),200);
        refused(one);
        refused(two);
    }

    @Test void catalogAndTables() throws Exception {
        var table=Map.of("label","A","capacity",2);
        String path=TABLE+"/"+add(TABLE,table);
        add(TABLE,Map.of("label","01","capacity",2));
        add(TABLE,Map.of("label","1","capacity",2));
        assertEquals("01",read(TABLE).get("items").get(0).get("label").asString());
        call("PATCH",path+"/status",manager,state(false,0),200);
        call("POST",TABLE,owner,Map.of("label","a","capacity",3),409);
        call("POST",TABLE,other,table,201);
        String cat=add(CAT,Map.of("name","Bebidas"));
        call("POST",CAT,owner,Map.of("name","bebidas"),409);
        for (String price:List.of("0.00","1.001","1000000000000.00","1,00","01.00"))
            call("POST",PRODUCT,owner,product(cat,price),400);
        String id=add(PRODUCT,product(cat,"0.01"));
        UUID key=UUID.fromString(id);
        var variant=sql.queryForObject("select id from product_variant where product_id=?",UUID.class,key);
        String item=PRODUCT+"/"+id;
        var edit=product(cat,"999999999999.99");
        edit.put("version",0);
        call("PUT",item,manager,edit,200);
        assertEquals(variant,sql.queryForObject("select id from product_variant where product_id=?",UUID.class,key));
        assertEquals("999999999999.99",read(PRODUCT+"?categoryId="+cat).get("items").get(0).get("price").asString());
        call("PATCH",CAT+"/"+cat+"/status",owner,state(false,0),200);
        assertFalse(read(item).get("available").asBoolean());
        assertTrue(read(item).get("active").asBoolean());
        call("POST",PRODUCT,owner,product(cat,"1.00"),409);
        call("PATCH",item+"/status",owner,state(false,1),200);
        assertEquals("STALE_VERSION",call("PATCH",item+"/status",owner,state(true,1),409).get("code").asString());
        assertEquals("CATEGORY_INACTIVE",call("PATCH",item+"/status",owner,state(true,2),409).get("code").asString());
        call("PATCH",CAT+"/"+cat+"/status",owner,state(true,1),200);
        assertFalse(read(item).get("available").asBoolean());
        call("PATCH",item+"/status",owner,state(true,2),200);
        assertTrue(read(item).get("available").asBoolean());
        for (String statement:List.of("update product_variant set tenant_id='"+b+"'","update product_variant set price=0",
                "update product set destination='X'","update product set type='PIZZA'","update category set tenant_id=null",
                "update dining_table set capacity=0","insert into product_variant(id,tenant_id,product_id,price) select gen_random_uuid(),tenant_id,product_id,1 from product_variant",
                "update product_variant set product_id=gen_random_uuid()"))
            assertThrows(DataAccessException.class,()->sql.execute(statement));
    }
    @Test void routeMatrixAndIsolation() throws Exception {
        var admin=accounts.findByEmail(email).orElseThrow();
        UUID pending=account(a,"OWNER");
        sql.update("update user_account set must_change_password=true where id=?",pending);
        sql.update("update user_account set must_change_password=false where id=?",admin.id);
        try {
            var denied=List.of(token(admin.id),token(account(a,"WAITER")),token(account(a,"KITCHEN")),token(account(a,"CASHIER")));
            Map<String,List<String>> routes=new LinkedHashMap<>();
            routes.put(SETTINGS,List.of("GET","PUT"));
            for (String root:ROOTS) {
                String path=root+"/"+UUID.randomUUID();
                routes.put(root,List.of("GET","POST"));
                routes.put(path,List.of("GET","PUT"));
                routes.put(path+"/status",List.of("PATCH"));
            }
            String forced=token(pending);
            for (var entry:routes.entrySet()) for (String method:entry.getValue()) {
                String path=entry.getKey();
                call(method,path,null,"{}",401);
                assertEquals("PASSWORD_CHANGE_REQUIRED",call(method,path,forced,"{}",403).get("code").asString());
                for (String bearer:denied) call(method,path,bearer,"{}",403);
            }
        } finally {
            sql.update("update user_account set must_change_password=? where id=?",admin.mustChangePassword,admin.id);
        }
        String second=token(account(b,"MANAGER"));
        for (boolean left:List.of(true,false)) {
            String local=left?owner:other;
            String foreign=left?other:owner;
            var users=List.of(local,left?manager:second);
            String cat=call("POST",CAT,foreign,Map.of("name","C"),201).get("id").asString();
            for (String actor:users) {
                call("GET",PRODUCT+"?categoryId="+cat,actor,null,404);
                call("POST",PRODUCT,actor,product(cat,"1.00"),404);
            }
            for (String root:ROOTS) {
                var input=new HashMap<String,Object>();
                switch (root) {
                    case TEAM -> input.putAll(Map.of("name","M","role","MANAGER","email","m@example.test"));
                    case TABLE -> input.putAll(Map.of("label","01","capacity",1));
                    case CAT -> input.put("name","C");
                    case PRODUCT -> input.putAll(product(cat,"1.00"));
                }
                String id=root.equals(TEAM)?account(left?b:a,"OWNER").toString():
                        root.equals(CAT)?cat:call("POST",root,foreign,input,201).get("id").asString();
                input.put("version",8);
                for (String actor:users) {
                    String path=root+"/"+id;
                    call("GET",path,actor,null,404);
                    call("PUT",path,actor,input,404);
                    call("PATCH",path+"/status",actor,state(false,8),404);
                    for (var item:call("GET",root,actor,null,200).get("items")) assertNotEquals(id,item.get("id").asString());
                }
            }
        }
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

    void queue(String table, UUID id, Callable<?> first, Callable<?> second) throws Exception {
        try (var pool=Executors.newVirtualThreadPerTaskExecutor();var connection=dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try (var statement=connection.prepareStatement("select 1 from "+table+" where "+
                    (table.equals("tenant_settings")?"tenant_id":"id")+"=? for update")) {
                statement.setObject(1,id);
                assertTrue(statement.executeQuery().next());
                long start=System.nanoTime();
                var one=pool.submit(first);
                waiting(1);
                var two=pool.submit(second);
                waiting(2);
                long release=System.nanoTime();
                connection.rollback();
                one.get(10,TimeUnit.SECONDS);
                two.get(10,TimeUnit.SECONDS);
                System.out.printf("CD003 %s queue_ms=%d finish_ms=%d%n",table,(release-start)/1000000,(System.nanoTime()-release)/1000000);
            }
        }
    }

    @Test @Timeout(60) void optimisticRaces() throws Exception {
        String cat=add(CAT,Map.of("name","C"));
        UUID staff=account(a,"WAITER");
        for (String root:List.of(TABLE,TEAM,PRODUCT,CAT,SETTINGS)) {
            String table=switch(root) {
                case TABLE -> "dining_table";
                case TEAM -> "user_account";
                case CAT -> "category";
                case PRODUCT -> "product";
                default -> "tenant_settings";
            };
            UUID id=switch(root) {
                case TABLE -> UUID.fromString(add(TABLE,Map.of("label","A","capacity",1)));
                case TEAM -> staff;
                case CAT -> UUID.fromString(cat);
                case PRODUCT -> UUID.fromString(add(PRODUCT,product(cat,"1.00")));
                default -> a;
            };
            var edit=new HashMap<String,Object>();
            switch(root) {
                case TEAM -> edit.putAll(Map.of("email",staff+"@example.test","role","WAITER","name","Bia"));
                case TABLE -> edit.putAll(Map.of("label","B","capacity",2));
                case CAT -> edit.put("name","D");
                case PRODUCT -> edit.putAll(product(cat,"2.00"));
                default -> edit.putAll(settings("0.00","00:00",0));
            }
            edit.put("version",0);
            boolean settings=root.equals(SETTINGS);
            String path=settings?root:root+"/"+id;
            String count="select count(*) from audit_event where target_id=?";
            int before=sql.queryForObject(count,Integer.class,id);
            queue(table,id,()->call("PUT",path,owner,edit,200),()->{
                var response=settings?call("PUT",path,owner,settings("1.00","01:00",0),409):
                        call("PATCH",path+"/status",manager,state(false,0),409);
                assertEquals("STALE_VERSION",response.get("code").asString());
                return null;
            });
            call("PUT",path,owner,edit,409);
            edit.put("version",1);
            assertEquals(1,call("PUT",path,owner,edit,200).get("version").asInt());
            if (!settings) assertEquals("INVALID_TRANSITION",call("PATCH",path+"/status",owner,state(true,1),409).get("code").asString());
            assertEquals(before+1,sql.queryForObject(count,Integer.class,id));
        }
    }

    @Test void categoryAndActorRaces() throws Exception {
        for (boolean first:List.of(true,false)) {
            String cat=add(CAT,Map.of("name","C"+first));
            Callable<?> create=()->call("POST",PRODUCT,manager,product(cat,"1.00"),first?201:409);
            Callable<?> deactivate=()->call("PATCH",CAT+"/"+cat+"/status",owner,state(false,0),200);
            queue("category",UUID.fromString(cat),first?create:deactivate,first?deactivate:create);
            var items=read(PRODUCT+"?categoryId="+cat).get("items");
            assertEquals(first?1:0,items.size());
            if (first) assertFalse(items.get(0).get("available").asBoolean());
        }
        UUID staff=account(a,"WAITER");
        queue("user_account",staff,()->call("PUT",TEAM+"/"+staff,owner,
                Map.of("name","Ana","email",staff+"@example.test","role","MANAGER","version",0),200),
                ()->call("PATCH",TEAM+"/"+staff+"/status",manager,state(false,0),403));
        queue("user_account",managerId,()->call("PATCH",TEAM+"/"+managerId+"/status",owner,state(false,0),200),
                ()->call("POST",TABLE,manager,Map.of("label","A","capacity",1),401));
        assertEquals(0,read(TABLE).get("totalElements").asInt());
    }

    @Test void rollbackAndEmailRace() throws Exception {
        String address=UUID.randomUUID()+"@example.test";
        try (var pool=Executors.newVirtualThreadPerTaskExecutor()) {
            var gate=new CyclicBarrier(2);
            var attempts=List.of(owner,other).stream().map(bearer->pool.submit(()->{
                gate.await();
                return mvc.perform(post(TEAM).header("Authorization",bearer).contentType("application/json")
                        .content(json.writeValueAsString(member(bearer.equals(owner)?address:" "+address.toUpperCase(Locale.ROOT)+" ","WAITER"))))
                        .andReturn().getResponse().getStatus();
            })).toList();
            assertEquals(Set.of(201,409),Set.of(attempts.getFirst().get(),attempts.getLast().get()));
        }
        String cat=add(CAT,Map.of("name","A"));
        String id=add(PRODUCT,product(cat,"1.00"));
        sql.execute("alter table audit_event add constraint fail_event check (tenant_id<>'"+a+"') not valid");
        try {
            call("PATCH",TEAM+"/"+managerId+"/status",owner,state(false,0),503);
            var edit=product(cat,"2.00");
            edit.put("version",0);
            call("PUT",PRODUCT+"/"+id,owner,edit,503);
            var create=product(cat,"2.00");
            create.put("name","Novo");
            call("POST",PRODUCT,owner,create,503);
        } finally { sql.execute("alter table audit_event drop constraint fail_event"); }
        assertEquals(1,sql.queryForObject("select count(*) from product where tenant_id=?",Integer.class,a));
        assertEquals("1.00",read(PRODUCT+"/"+id).get("price").asString());
        call("GET",SETTINGS,manager,null,200);
    }

    @Test @Timeout(90) void plansAndProgress() throws Exception {
        sql.execute("create extension if not exists pg_stat_statements");
        String cat=add(CAT,Map.of("name","C"));
        sql.update("""
                insert into product(id,tenant_id,category_id,name,type,destination)
                select gen_random_uuid(),?,?,'P'||i,'SIMPLE','BAR' from generate_series(1,10000) i
                """,a,UUID.fromString(cat));
        sql.update("""
                insert into product_variant(id,tenant_id,product_id,price)
                select gen_random_uuid(),tenant_id,id,1 from product where tenant_id=?
                """,a);
        sql.update("insert into category(id,tenant_id,name) select gen_random_uuid(),?,'C'||i from generate_series(1,100) i",a);
        sql.update("insert into dining_table(id,tenant_id,label,capacity) select gen_random_uuid(),?,'T'||i,2 from generate_series(1,100) i",a);
        sql.update("""
                insert into user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password)
                select gen_random_uuid(),?,'Team',i||'@volume.test','unused','WAITER',true,false from generate_series(1,100) i
                """,a);
        sql.execute("analyze product;analyze product_variant;analyze category");
        for (String root:ROOTS) for (int size:List.of(1,100)) {
            sql.execute("select pg_stat_statements_reset()");
            var result=read(root+"?size="+size);
            assertEquals(size,result.get("items").size());
            int calls=sql.queryForObject("""
                    select sum(calls) from pg_stat_statements where query ilike 'select %'
                    and query not like '%pg_stat_statements%'
                    """,Integer.class);
            System.out.printf("CD003 %s n=%d size=%d calls=%d%n",root,result.get("totalElements").asInt(),size,calls);
            assertEquals(3,calls);
        }
        String from="""
                from product r join category c on (c.tenant_id,c.id)=(r.tenant_id,r.category_id)
                join product_variant v on (v.tenant_id,v.product_id)=(r.tenant_id,r.id) where r.tenant_id=?
                """;
        for (String suffix:List.of(" order by r.name,r.id limit 100"," order by r.name,r.id limit 100 offset 9900","")) {
            String select=suffix.isEmpty()?"count(*) ":"r.*,c.name,c.active,v.price::text ";
            sql.queryForList("explain (analyze,buffers) select "+select+from+suffix,String.class,a)
                    .forEach(line->System.out.println("CD003 PLAN "+line));
        }
        String locked=add(TABLE,Map.of("label","A","capacity",1));
        String free=add(TABLE,Map.of("label","B","capacity",1));
        try (var pool=Executors.newVirtualThreadPerTaskExecutor();var blocker=dataSource.getConnection()) {
            blocker.setAutoCommit(false);
            try (var statement=blocker.prepareStatement("select 1 from dining_table where id=? for update")) {
                statement.setObject(1,UUID.fromString(locked));
                statement.execute();
                var blocked=pool.submit(()->call("PATCH",TABLE+"/"+locked+"/status",owner,state(false,0),200));
                waiting(1);
                long start=System.nanoTime();
                pool.submit(()->call("PATCH",TABLE+"/"+free+"/status",owner,state(false,0),200)).get(5,TimeUnit.SECONDS);
                pool.submit(()->call("POST",TABLE,other,Map.of("label","A","capacity",1),201)).get(5,TimeUnit.SECONDS);
                System.out.println("CD003 independent_ms="+(System.nanoTime()-start)/1000000);
                assertFalse(blocked.isDone());
                blocker.rollback();
                blocked.get();
            }
        }
    }
    @Test @Timeout(60) void globalAndSessionRaces() throws Exception {
        var admin=accounts.findByEmail(email).orElseThrow();
        sql.update("update user_account set must_change_password=false where id=?",admin.id);
        try {
            String global=token(admin.id);
            for (boolean createFirst:List.of(true,false)) {
                UUID tenant=store();
                String local=token(account(tenant,"OWNER"));
                String address=UUID.randomUUID()+"@example.test";
                Callable<?> create=()->call("POST",TEAM,local,member(address,"WAITER"),createFirst?201:401);
                Callable<?> disable=()->call("PATCH","/admin/tenants/"+tenant+"/status",global,state(false,0),200);
                queue("tenant",tenant,createFirst?create:disable,createFirst?disable:create);
                var added=accounts.findByEmail(address);
                assertEquals(createFirst,added.isPresent());
                added.ifPresent(user->assertEquals(1,user.authVersion));
                refused(local);
            }
        } finally {
            sql.update("update user_account set must_change_password=? where id=?",admin.mustChangePassword,admin.id);
        }
        String hash=encoder.encode(password);
        for (boolean sessionFirst:List.of(true,false)) for (boolean rotate:List.of(true,false)) {
            UUID staff=account(a,"WAITER");
            sql.update("update user_account set password_hash=? where id=?",hash,staff);
            String user=token(staff);
            String next=UUID.randomUUID().toString();
            Callable<?> session=()->{
                var req=post(rotate?"/auth/change-password":"/auth/logout").header("Authorization",user);
                if (rotate) req.contentType("application/json").content(json.writeValueAsString(
                        Map.of("currentPassword",password,"newPassword",next)));
                assertEquals(sessionFirst?204:401,mvc.perform(req).andReturn().getResponse().getStatus());
                return null;
            };
            Callable<?> promote=()->call("PUT",TEAM+"/"+staff,owner,Map.of("name","Ana","email",staff+"@example.test",
                    "role","CASHIER","version",0),200);
            queue("user_account",staff,sessionFirst?session:promote,sessionFirst?promote:session);
            var current=accounts.findById(staff).orElseThrow();
            assertEquals(sessionFirst?2:1,current.authVersion);
            assertEquals(1,current.version);
            assertEquals("CASHIER",current.role);
            assertTrue(encoder.matches(rotate && sessionFirst?next:password,current.passwordHash));
        }
    }

    @Test void allActionsAndCategoryPrecedence() throws Exception {
        String cat=add(CAT,Map.of("name","Geral"));
        String inactive=add(CAT,Map.of("name","Antiga"));
        call("PATCH",CAT+"/"+inactive+"/status",owner,state(false,0),200);
        String product=add(PRODUCT,product(cat,"1.00"));
        var move=product(inactive,"1.00");
        move.put("version",1);
        String path=PRODUCT+"/"+product;
        assertEquals("STALE_VERSION",call("PUT",path,owner,move,409).get("code").asString());
        move.put("categoryId",UUID.randomUUID().toString());
        call("PUT",path,owner,move,404);
        move.put("version",0);
        move.put("categoryId",inactive);
        assertEquals("CATEGORY_INACTIVE",call("PUT",path,owner,move,409).get("code").asString());
        move.put("categoryId",cat);
        move.put("price","2.00");
        move.put("name","SUCO");
        call("PUT",path,owner,move,200);
        String table=add(TABLE,Map.of("label","X","capacity",1));
        call("PUT",TABLE+"/"+table,owner,Map.of("label","Y","capacity",2,"version",0),200);
        call("PUT",CAT+"/"+cat,owner,Map.of("name","Bebidas","version",0),200);
        String address=UUID.randomUUID()+"@example.test";
        String staff=add(TEAM,member(address,"KITCHEN"));
        call("PUT",TEAM+"/"+staff,owner,Map.of("name","Bia","email",address,"role","KITCHEN","version",0),200);
        assertEquals(0,accounts.findByEmail(address).orElseThrow().authVersion);
        call("PUT",SETTINGS,owner,settings("0.00","00:00",0),200);
        for (String item:List.of(path,TABLE+"/"+table,CAT+"/"+cat,TEAM+"/"+staff)) {
            call("PATCH",item+"/status",owner,state(false,1),200);
            if (item.equals(path)) assertEquals("PRODUCT_CONFLICT",call("POST",PRODUCT,owner,product(cat,"1.00"),409).get("code").asString());
            call("PATCH",item+"/status",owner,state(true,2),200);
        }
        var actions=sql.queryForList("""
                select distinct action from audit_event where tenant_id=? and actor_id=? and actor_role='OWNER'
                and reason is null and jsonb_exists(changes,'version')
                """,String.class,a,ownerId);
        assertEquals(17,actions.size());
        for (String prefix:List.of("TEAM_MEMBER","TABLE","CATEGORY","PRODUCT"))
            for (String suffix:List.of("CREATED","UPDATED","ACTIVATED","DEACTIVATED"))
                assertTrue(actions.contains(prefix+"_"+suffix));
        assertTrue(actions.contains("SETTINGS_UPDATED"));
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/TokensTest.java

SHA-256 587abbfbb0e4fead8be9f0f1f6144964cfc86f9531adf97cd6815bef1e11536f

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

## comanda-digital-backend/src/test/java/br/com/comanda/tenant/StorePolicyTest.java

SHA-256 90494a9fb851b4cc2714b473895bdd1383754695cb34134ffd04fb59ef1c3800

~~~~~~
package br.com.comanda.tenant;

import br.com.comanda.shared.ApiFailure;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StorePolicyTest {
    @Test void roles() {
        for (String role:new String[]{"OWNER","ADMIN","MANAGER"}) {
            assertFalse(Team.allowed("MANAGER",role));
            assertEquals(role.equals("MANAGER"),Team.allowed("OWNER",role));
        }
        assertTrue(Team.allowed("MANAGER","KITCHEN"));
    }

    @Test void limits() {
        StoreInput.text("🍕".repeat(50),"label",50);
        assertThrows(ApiFailure.class,()->StoreInput.text("🍕".repeat(51),"label",50));
        assertThrows(ApiFailure.class,()->StoreInput.decimal("1.001",false));
        assertThrows(ApiFailure.class,()->StoreInput.decimal("0.00",false));
        assertEquals(0,StoreInput.decimal("0.00",true).signum());
        assertThrows(ApiFailure.class,()->StoreCommands.check(1,0));
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/tenant/TransitionTest.java

SHA-256 0db3695dd3a26f050a3abd0ec6d45fb0a44cae26b9d3f396eba8a14e6def1b69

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

SHA-256 83031129ef6ef0b5a4c97bfb664d38a5936e1e23f8abf3633b1e0039723743f1

~~~~~~
import next from "eslint-config-next/core-web-vitals";
import typescript from "eslint-config-next/typescript";
const config = [...next, ...typescript, { ignores: [".next/**","next-env.d.ts","test-results/**"] }];
export default config;

~~~~~~

## comanda-digital-frontend/next.config.ts

SHA-256 6810fe3a04b36cc7b64db08d79e910944734ebcce6aaf57edb59941d64ccdcb3

~~~~~~
import type { NextConfig } from "next";

// O repositório mantém suas instruções na raiz.
const config: NextConfig = {
  agentRules: false,
  experimental: { agentUpgrade: false },
};

export default config;

~~~~~~

## comanda-digital-frontend/package.json

SHA-256 c4fa59d4ed61729f5b9fb671838e97f3df9b32d21c737f9376afabb36bcb6a0c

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

## comanda-digital-frontend/playwright.config.ts

SHA-256 7f7da5efbd461c69ee64ff046f2045cdb1d6e95f0415f1130e6dff8731a43828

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

SHA-256 b783348d5618047d0f37e12acd15c5a2c5f02809d8711e0764c9cea52750346c

~~~~~~
const config = { plugins: { "@tailwindcss/postcss": {} } };
export default config;

~~~~~~

## comanda-digital-frontend/src/access.ts

SHA-256 9be87037f3155bc6dc4ee5668f4dada694a4eb0315989ee28e377f82a86831eb

~~~~~~
import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import { backend, cookieName, destination, identity } from "./session";

export async function access(page: "login" | "change" | "home" | "admin" | "gestao") {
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

SHA-256 6b491871a9316b58fcfb27c6c4672eb54b0e9657d5dad691b8f775f30f724c76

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

SHA-256 902d283c382c12370f0f5b0a86267536089c9e2654e0f425531ca55b53aa478e

~~~~~~
"use client";

import { type FormEvent, useEffect, useId, useRef, useState } from "react";
import type { Tenant } from "../../contracts";
import { Submit } from "../../components";

export type Operation = { type:"create"; unit?: undefined } | { type:"edit" | "status"; unit: Tenant };
type Problem = { code:string; message:string; fields?:Record<string,string> };
const zones = Intl.supportedValuesOf("timeZone").filter(zone =>
  zone.includes("/") && !zone.startsWith("Etc/") && !zone.startsWith("SystemV/"));

export function Editor({ action, cancel, refresh }: {
  action: Operation; cancel: () => void; refresh: (message?:string) => void;
}) {
  const dialog = useRef<HTMLDialogElement>(null);
  const titleId = useId();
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

  return <dialog ref={dialog} className="editor" aria-labelledby={titleId}
    onCancel={e => { e.preventDefault(); close(); }}>
    <h2 id={titleId}>{verb} unidade</h2>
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

SHA-256 d62af8ba16de928c2db2e42643dfa265daaf42c2af9ee8cf9a2e2b30f8ca1443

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

SHA-256 3cc67aeaa39c107cafbbd2446d27c3462df58fd6f3e76c2adb400b75634ba0d3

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

SHA-256 2510d84e53239be92190033582fa8e1941d40335859fa33597196462cd322e4a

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

SHA-256 a6b3e7ba05e461a78657f2740d6211e0b2a71d06230a7d5f6e9828c0bc6e8fad

~~~~~~
import { NextRequest, NextResponse } from "next/server";
import { storeRoute, storeQuery, validStoreBody, validatedBody, storeResult } from "../../../store-contracts";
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
  ["CATEGORY_INACTIVE","Escolha uma categoria ativa."], ["NOT_FOUND","Cadastro não encontrado."],
  ["ACCOUNT_CONFLICT","Não foi possível usar esses dados. Revise o cadastro."],
  ["TABLE_CONFLICT","Essa identificação já está em uso."],
  ["CATEGORY_CONFLICT","Esse nome de categoria já está em uso."],
  ["PRODUCT_CONFLICT","Esse nome de produto já está em uso nesta categoria."],
  ["UNSUPPORTED_MEDIA_TYPE", "Envie os dados em JSON."],
  ["FORBIDDEN","Acesso negado."], ["PASSWORD_CHANGE_REQUIRED","Altere sua senha."],
  ["TENANT_NOT_FOUND","Unidade não encontrada."], ["TENANT_CONFLICT","Não foi possível usar esses dados. Revise o cadastro."],
  ["INVALID_TRANSITION","A unidade já está nessa situação."],
  ["STALE_VERSION","A unidade foi alterada. Recarregue os dados para continuar."],
  ["VALIDATION_ERROR","Confira os dados informados."], ["INVALID_CREDENTIALS","E-mail ou senha inválidos."],
]);

async function failure(response: Response, store: boolean) {
  if (response.status === 500) return problem(500, "INTERNAL_ERROR", "Erro interno. Tente novamente.");
  if (response.status >= 500) throw new Error();
  const { code, fields } = await response.json();
  const message = store && code === "STALE_VERSION" ? "Outra pessoa alterou este cadastro. Recarregue os dados para continuar."
    : store && code === "INVALID_TRANSITION" ? "Cadastro já está nessa situação." : messages.get(code);
  if (!message) throw new Error();
  const safe = fields && Object.fromEntries(Object.keys(fields)
    .filter(key => /^(id|page|size|version|active|role|temporaryPassword|label|capacity|categoryId|destination|price|serviceFeePercentage|pizzaPricingRule|allowWaiterCloseOrder|businessDayStart|email|password|currentPassword|newPassword|name|displayName|slug|timezone|owner\.(name|email|temporaryPassword))$/.test(key))
    .map(key => [key, key === "currentPassword" ? "Confira a senha atual." : "Confira este campo."]));
  return problem(response.status, code, message, safe);
}

async function route(req: NextRequest) {
  const path = req.nextUrl.pathname.slice(4);
  const method = req.method;
  const store = storeRoute(path);
  const methods = store?.methods ?? allowed(path);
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
  const query = store?.collection && method === "GET" ? storeQuery(store.resource,params)
    : path === "/admin/tenants" && method === "GET" ? pagination(params) : "";
  if (query === null || ((store || path.startsWith("/admin/")) && !query && params.size)) return bad();
  let body;
  if (logout && req.body && (await req.text()).length) return bad();
  if (method !== "GET" && !logout) {
    if (!/^application\/json(?:\s*;\s*charset=utf-8)?$/i.test(req.headers.get("content-type") ?? ""))
      return problem(415,"UNSUPPORTED_MEDIA_TYPE","Envie os dados em JSON.");
    const raw = await validatedBody(req,data => store ? validStoreBody(store.resource,method,data) : !!payload(path,method,data));
    if (!raw) return bad();
    body = raw;
  }

  try {
    const response = await backend(method, path + query, token, body);
    if (logout && response.status !== 204) return unconfirmed();
    if (response.status === 401 && !login) return invalid();
    if (!response.ok) return await failure(response,!!store);
    if (logout || path === "/auth/change-password") {
      if (response.status !== 204) throw new Error();
      return cookie(new NextResponse(null, { status: 204, headers }));
    }
    const data = await response.json();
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

~~~~~~

## comanda-digital-frontend/src/app/gestao/cardapio/page.tsx

SHA-256 c0b83cecac3de2094a800b6b4755b4443b61cc7485824f4a5b63ce023ef55f50

~~~~~~
import { Panel } from "../panel";

export const dynamic = "force-dynamic";

export default function Page() {
  return <Panel area="cardapio" />;
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/configuracoes/page.tsx

SHA-256 c1a62d8abf7e568194ce69081f84d886d9d5525ee047c4cc866e361eacf02c8f

~~~~~~
import { Panel } from "../panel";

export const dynamic = "force-dynamic";

export default function Page() {
  return <Panel area="configuracoes" />;
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/editor.tsx

SHA-256 9e475db0557f378741b9d4581b9f983bb47a5cb42e0ac0839b7166dad6ccb3b3

~~~~~~
"use client";

import { type FormEvent, useEffect, useRef, useState } from "react";
import { Submit } from "../../components";
import { type Action, type Page, type Row, decimal, localized, names, roles, rules, destinations } from "./model";
import { Pager, useStore } from "./pagination";

type Failure = {code:string; message:string; fields?:Record<string,string>};

function CategoryPicker({row,error}:{row?:Row; error?:string}) {
  const [page,setPage] = useState(0);
  const [choice,choose] = useState({id:row?.categoryId,name:row?.categoryName});
  const {data,notice} = useStore<Page>("categories?active=true&page="+page,0);
  return <div>
    <label htmlFor="categoryId">Categoria</label>
    <select name="categoryId" id="categoryId" value={choice.id ?? ""} aria-invalid={!!error}
      aria-describedby={error?"categoryId-error":undefined} onChange={event => {
        const selected = event.target.selectedOptions[0];
        choose({id:selected.value,name:selected.text});
      }}>
      <option value="">Escolha uma categoria</option>
      {choice.id && !data?.items.some(c => c.id===choice.id) && <option value={choice.id}>{choice.name}</option>}
      {data?.items.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
    </select>
    {error && <p className="error" id="categoryId-error">{error}</p>}
    {notice}
    {data && !data.totalElements && <p>Crie ou reative uma categoria para cadastrar produtos.</p>}
    {data && data.totalElements>data.size && <Pager data={data} setPage={setPage} />}
  </div>;
}

export function Editor({action,owner,finish}:{action:Action; owner:boolean; finish:(message?:string)=>void}) {
  const {resource,row,status} = action;
  const dialog = useRef<HTMLDialogElement>(null);
  const pending = useRef(false);
  const [busy,setBusy] = useState(false);
  const [failure,fail] = useState<Failure>();
  const [confirm,ask] = useState(false);
  const reload = failure && ["STALE_VERSION","UNCERTAIN","NOT_FOUND","INVALID_TRANSITION","CATEGORY_INACTIVE"].includes(failure.code);
  const verb = status ? row?.active ? "Desativar" : "Ativar" : row ? "Editar" : "Cadastrar";
  const target = row?.name ?? row?.label;

  useEffect(() => {
    const modal = dialog.current!;
    modal.showModal();
    return () => modal.close();
  },[]);
  useEffect(() => {
    const modal = dialog.current!;
    if (busy) return;
    if (failure) (modal.querySelector<HTMLElement>('[aria-invalid="true"]') ?? modal.querySelector<HTMLElement>('[role="alert"]'))?.focus();
    else if (confirm) modal.querySelector<HTMLElement>('[data-confirm]')?.focus();
  },[failure,busy,confirm]);

  function forget() {
    const password = dialog.current?.querySelector<HTMLInputElement>('input[type="password"]');
    if (password) password.value="";
  }
  function close(message?:string) {
    forget();
    dialog.current?.close();
    finish(message);
  }

  async function submit(event:FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (pending.current || reload) return;
    const form = event.currentTarget;
    const values = Object.fromEntries(new FormData(form));
    const body: Record<string,unknown> = status ? {active:!row!.active} : {...values};
    if (row) body.version=row.version;
    const fields:Record<string,string> = {};
    for (const [key,value] of Object.entries(values)) {
      const text = String(value);
      if (!text.trim()) fields[key]="Preencha este campo.";
      if (key === "price" || key === "serviceFeePercentage") {
        const amount = decimal(text);
        if (!amount || (key==="price" ? amount==="0.00" || amount.length>15 :
          amount.length>6 || (amount.length===6 && amount!=="100.00")))
          fields[key]=key==="price"?"Informe um preço positivo com até duas casas decimais.":"Informe de 0 a 100 com até duas casas decimais.";
        body[key]=amount;
      }
      if (key==="capacity") {
        if (!/^\d+$/.test(text) || Number(text)<1 || Number(text)>2147483647) fields[key]="Use um inteiro positivo até 2147483647.";
        body[key]=Number(text);
      }
    }
    if (resource==="settings") body.allowWaiterCloseOrder=values.allowWaiterCloseOrder==="true";
    if (Object.keys(fields).length) {
      forget();
      fail({code:"VALIDATION_ERROR",message:"Confira os dados informados.",fields});
      return;
    }
    if (!status && resource==="team" && row && !confirm &&
        (row.role!==values.role || row.email!==String(values.email).trim().toLowerCase())) {
      fail(undefined);
      ask(true);
      return;
    }
    pending.current=true;
    setBusy(true);
    fail(undefined);
    try {
      const path="/api/store/"+resource+(row?.id?"/"+row.id:"")+(status?"/status":"");
      const response=await fetch(path,{method:status?"PATCH":row?"PUT":"POST",
        headers:{"Content-Type":"application/json"},body:JSON.stringify(body)});
      if (response.status===401) return location.replace("/login");
      if (response.status===403) return location.reload();
      if (response.ok) return close(status?"Situação atualizada.":"Dados salvos.");
      if (response.status>=500) throw new Error();
      fail(await response.json());
    } catch {
      fail({code:"UNCERTAIN",message:"Resultado incerto. Recarregue os dados antes de tentar novamente."});
    } finally {
      forget();
      pending.current=false;
      setBusy(false);
      ask(false);
    }
  }

  function field(name:string,label:string,value?:string|number,options?:Record<string,string>) {
    const error=failure?.fields?.[name];
    const props={name,id:name,defaultValue:value,required:true,"aria-invalid":!!error,"aria-describedby":error?name+"-error":undefined};
    const password=name==="temporaryPassword";
    return <div>
      <label htmlFor={name}>{label}</label>
      {options ? <select {...props}>{Object.entries(options).map(([key,title]) => <option key={key} value={key}>{title}</option>)}</select> :
        <input {...props} type={password?"password":name==="email"?"email":name==="businessDayStart"?"time":"text"}
          inputMode={name==="capacity"?"numeric":["price","serviceFeePercentage"].includes(name)?"decimal":undefined}
          autoComplete={password?"new-password":"off"} />}
      {error && <p id={name+"-error"} className="error">{error}</p>}
    </div>;
  }

  return <dialog className="editor" ref={dialog} aria-labelledby="editor-title" onCancel={event => {
    event.preventDefault();
    if (!pending.current) close(reload?"":undefined);
  }}>
    <h2 id="editor-title">{verb} {names[resource]}</h2>
    <form noValidate onSubmit={submit}>
      {status ? <p>{verb} <strong>{target}</strong>?
        {resource==="categories" && row?.active && " Os produtos desta categoria ficarão indisponíveis."}
        {resource==="team" && row?.active && " Todas as sessões desta pessoa serão encerradas."}</p> :
        <div className={confirm?"hidden":"grid gap-4"}>
          {resource==="settings" ? <>
            {field("serviceFeePercentage","Taxa de serviço (%)",localized(row?.serviceFeePercentage))}
            {field("pizzaPricingRule","Preço da pizza",row?.pizzaPricingRule,rules)}
            {field("allowWaiterCloseOrder","Permitir que o garçom receba e feche a comanda",String(row?.allowWaiterCloseOrder),{false:"Não",true:"Sim"})}
            {field("businessDayStart","Início do dia operacional",row?.businessDayStart)}
          </> : resource==="tables" ? <>
            {field("label","Identificação",row?.label)}
            {field("capacity","Capacidade",row?.capacity)}
          </> : field("name","Nome",row?.name)}
          {resource==="team" && <>
            {field("email","E-mail",row?.email)}
            {field("role","Perfil",row?.role ?? "WAITER",Object.fromEntries(Object.entries(roles).filter(([key]) =>
              key!=="OWNER" && (key!=="MANAGER" || owner))))}
            {!row && <>{field("temporaryPassword","Senha temporária")}
              <p>Use pelo menos 8 caracteres e até 72 bytes. Entregue a senha fora do sistema. A troca será obrigatória no primeiro acesso.</p></>}
          </>}
          {resource==="products" && <>
            <CategoryPicker row={row} error={failure?.fields?.categoryId} />
            {field("destination","Destino",row?.destination,destinations)}
            {field("price","Preço (R$)",localized(row?.price))}
          </>}
        </div>}
      {confirm && <p tabIndex={-1} data-confirm>Alterar o perfil ou e-mail de {target} encerrará todas as sessões dessa pessoa.</p>}
      {failure && <p role="alert" tabIndex={-1} className="error">{failure.message}</p>}
      <div className="actions">
        {reload ? <button type="button" onClick={() => close("")}>Recarregar dados</button> : <>
          <button type="button" disabled={busy} onClick={() => close()}>Cancelar</button>
          <Submit busy={busy}>{status || confirm?"Confirmar":"Salvar"}</Submit>
        </>}
      </div>
    </form>
  </dialog>;
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/equipe/page.tsx

SHA-256 a032bc2e280e40bcc29b2c341739aa6504ce7aceaa2380801c615243a54c4232

~~~~~~
import { Panel } from "../panel";

export const dynamic = "force-dynamic";

export default function Page() {
  return <Panel area="equipe" />;
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/history.tsx

SHA-256 457d4280fb6dd3822727d724f46b3703724ff3759d996c5b7887fdf7092e61ea

~~~~~~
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

~~~~~~

## comanda-digital-frontend/src/app/gestao/management.tsx

SHA-256 a0c034bafccbe3745ba68d757595b8ab1ccbfa2e4dda566e91c46b8d518b9a60

~~~~~~
"use client";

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
    {toast && <p role="status">{toast}</p>}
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
    <dl>
      <dt>Unidade</dt><dd>{row.displayName}</dd>
      <dt>Fuso horário</dt><dd>{row.timezone}</dd>
      <dt>Taxa de serviço (%)</dt><dd>{localized(row.serviceFeePercentage)}%</dd>
      <dt>Preço da pizza</dt><dd>{rules[row.pizzaPricingRule!]}</dd>
      <dt>Permitir que o garçom receba e feche a comanda</dt><dd>{row.allowWaiterCloseOrder?"Sim":"Não"}</dd>
      <dt>Início do dia operacional</dt><dd>{row.businessDayStart}</dd>
    </dl>
    {owner ? <button className="primary mt-6" onClick={() => open({resource:"settings",row})}>Editar configurações</button> :
      <p className="subtitle">Somente o proprietário pode editar as configurações.</p>}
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
      <button className="primary" onClick={() => open({resource})}>Cadastrar {names[resource]}</button>
      <label>Situação <select value={filter} onChange={e => {setFilter(e.target.value);setPage(0);}}>
        <option value="">Todas</option><option value="true">Ativos</option><option value="false">Inativos</option>
      </select></label>
    </div>
    {notice}
    {data && <>
      {!data.items.length ? <p>Nenhum cadastro nesta página.</p> :
        <table aria-label={listTitles[resource]}><thead><tr>
          <th>{resource === "tables" ? "Identificação" : "Nome"}</th>
          {headers.map(title => <th key={title}>{title}</th>)}<th>Situação</th><th>Ações</th>
        </tr></thead><tbody>{data.items.map(row => {
          const values = resource === "team" ? [row.email,roles[row.role!]] : resource === "tables" ? [row.capacity] :
            resource === "products" ? [row.categoryName,"R$ "+localized(row.price),destinations[row.destination!]] : [];
          return <tr key={row.id}>
            <th scope="row">{row.label ?? row.name}</th>
            {values.map((value,i) => <td key={headers[i]} data-label={headers[i]}>{value}</td>)}
            <td><span className={row.active?"live":"inactive"}>{row.active?"Ativo":"Inativo"}</span>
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

~~~~~~

## comanda-digital-frontend/src/app/gestao/mesas/page.tsx

SHA-256 af7df3d4ca1562a9c1bd94f4c2d42cbbbf816d811373ad96f6ca73519cccbe7a

~~~~~~
import { Panel } from "../panel";

export const dynamic = "force-dynamic";

export default function Page() {
  return <Panel area="mesas" />;
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/model.ts

SHA-256 9cf85555c86ca398a5e39d3d4567d37a30e408eb376f4df96328d433ed4c09c7

~~~~~~
import type { Resource } from "../../store-contracts";

export type Row = { version:number; id?:string; active?:boolean; name?:string; label?:string;
  role?:string; email?:string; capacity?:number; categoryId?:string; categoryName?:string; categoryActive?:boolean;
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

~~~~~~

## comanda-digital-frontend/src/app/gestao/page.tsx

SHA-256 4950138c9576c1fe54893b314ea86c97d40b61788fc6f4ff098743abd5846dd7

~~~~~~
import { Panel } from "./panel";

export const dynamic = "force-dynamic";

export default function Page() {
  return <Panel />;
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/pagination.tsx

SHA-256 2b3f70448350bd4874af7f3ccb0d4a5a627d9c6362b984afa37c8ad42fa49458

~~~~~~
"use client";
import { useEffect, useState } from "react";
import type { Page } from "./model";

export function useStore<T>(path: string, revision: number) {
  const [result,setResult] = useState<{ key:string; data?:T }>();
  const [retry,setRetry] = useState(0);
  const key = path+"#"+revision+"-"+retry;
  useEffect(() => {
    const controller = new AbortController();
    async function load() {
      try {
        const response = await fetch("/api/store/"+path,{cache:"no-store",signal:controller.signal});
        if (response.status === 401) return location.replace("/login");
        if (response.status === 403) return location.reload();
        if (!response.ok) throw new Error();
        const data = await response.json();
        if (!controller.signal.aborted) setResult({key,data});
      } catch {
        if (!controller.signal.aborted) setResult({key});
      }
    }
    void load();
    return () => controller.abort();
  },[path,key]);
  const data = result?.key === key ? result.data : undefined;
  const notice = result?.key !== key ? <p role="status">Carregando…</p> : !data ?
    <div role="alert">Não foi possível carregar os dados. <button type="button" onClick={() => setRetry(retry+1)}>Tentar novamente</button></div> : null;
  return {data,notice};
}

export function Pager({data,setPage}:{data:Page; setPage:(n:number)=>void}) {
  return <div className="actions">
    <button type="button" disabled={!data.page} onClick={() => setPage(data.page-1)}>Anterior</button>
    <span>Página {data.page+1} · {data.totalElements} no total</span>
    <button type="button" disabled={(data.page+1)*data.size>=data.totalElements} onClick={() => setPage(data.page+1)}>Próxima</button>
  </div>;
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/panel.tsx

SHA-256 5582c5f448341493522553ae1d646f2e3799f639e7815572fa559722d282b9af

~~~~~~
import { access } from "../../access";
import { Retry } from "../../retry";
import { Logout } from "../../components";
import { Management } from "./management";
import { HistoryGuard } from "./history";

const areas = {
  configuracoes:"Configurações da loja", equipe:"Equipe", mesas:"Mesas", cardapio:"Cardápio",
};

export async function Panel({ area }: { area?: keyof typeof areas }) {
  const user = await access("gestao");
  if (!user) return <Retry />;
  const owner = user.role === "OWNER";
  return <div className="admin store">
    <HistoryGuard />
    <nav aria-label="Conta">
      <div><strong>{user.tenantName}</strong><br />{user.name} · {owner ? "Proprietário" : "Gerente"}</div>
      <div className="actions"><a href="/alterar-senha">Alterar senha</a><Logout /></div>
    </nav>
    {area && <a href="/gestao">← Voltar à gestão</a>}
    <h1>{area ? areas[area] : "Gestão da loja"}</h1>
    {area ? <Management area={area} owner={owner} /> :
      <nav className="areas" aria-label="Gestão">{Object.entries(areas).map(([path,title]) =>
        <a key={path} href={"/gestao/"+path}>{title}<span aria-hidden>→</span></a>)}</nav>}
  </div>;
}

~~~~~~

## comanda-digital-frontend/src/app/inicio/page.tsx

SHA-256 1bcfc30abcca281f0aca5fc8c0d92b8b47c6f3e6108fabc37155b14dd8f9d925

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

SHA-256 95618c2393549e7f789854c3a6293d539b831e5a17c7d6493c7b5c11b77a73a5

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

SHA-256 64ed55ce8b0256f6ead164bc53357bc17bf96c1ea2ef00fd6ba1bb8afed8b22c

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

SHA-256 9120cefadfbc48084ce95e95d1a59afd1519020aa4af91ef7c98aaf475059e74

~~~~~~
import { redirect } from "next/navigation";
export default function Page() { redirect("/inicio"); }

~~~~~~

## comanda-digital-frontend/src/app/style.css

SHA-256 c011e577925dbeebba8c8883712179b7f0930d72a5e66588426ccb039621f633

~~~~~~
@import "tailwindcss";

.store h2 { margin-top:32px; }
.store h1 { margin:14px 0 22px; }
.store select { width:100%; max-width:100%; padding:10px; min-height:46px; border:1px solid #948f85; border-radius:9px; background:white; }
.store .toolbar select { width:auto; margin-left:6px; }
.store nav.areas { display:grid; grid-template-columns:repeat(auto-fit,minmax(min(100%,290px),1fr)); gap:14px; }
.areas a { background:#f6f3ec; padding:22px; justify-content:space-between; border-radius:12px; }
.areas a:hover { background:#efe8d9; }
.store .editor input { padding:12px; }
.store .editor form > div, .store .editor form > div > div { min-width:0; }
.store .actions button { min-width:44px; }
.store a { min-width:44px; }
.store .live,.store .inactive { display:inline-block; }
.store .actions button:disabled { cursor:default; }
.store [role=status] { margin-top:12px; }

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

SHA-256 15d5023f38e3da933343a1aed73928604bc033c191f1b873c0fc25735a62310d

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

SHA-256 c49981b505c84e37c13a01ab9d294e11693586af90ceda7566bc7d167eb6810d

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

~~~~~~

## comanda-digital-frontend/src/proxy.ts

SHA-256 c972f8b31667dbbeb3c9d80b4e45cc2bbfc68c3b3a00225d330eab56765a580e

~~~~~~
import { NextRequest, NextResponse } from "next/server";
import { backend, cookieName, destination, identity } from "./session";

export const config = { matcher: "/gestao/:path*" };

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
    if (target !== "/gestao") return notice(403,"Acesso negado",target,"Voltar ao início");
    return NextResponse.next();
  } catch {
    return retry();
  }
}

~~~~~~

## comanda-digital-frontend/src/retry.tsx

SHA-256 f83ef62a0ab54ff3d37cc881238f4f9547e1f2ab0e45c7710d71a11e42648fc6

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

SHA-256 5d9fc750a6474d12919cca31fd44f559e8b4d23e0947e33c4b137f1b4e7971d9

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
  return user.mustChangePassword ? "/alterar-senha" : user.role === "ADMIN" ? "/admin"
    : user.role === "OWNER" || user.role === "MANAGER" ? "/gestao" : "/inicio";
}

export function identity({ id, name, email, role, tenantId, tenantName, mustChangePassword }: Identity): Identity {
  return { id, name, email, role, tenantId, tenantName, mustChangePassword };
}

export function backend(method: string, path: string, token?: string, body?: string) {
  const base = process.env.API_URL?.replace(/\/+$/, "");
  return fetch(base + path, {
    method,
    headers: {
      ...(token ? { Authorization: "Bearer " + token } : {}),
      ...(body ? { "Content-Type": "application/json" } : {}),
    },
    body,
    cache: "no-store",
    redirect: "error",
    signal: AbortSignal.timeout(10000),
  });
}

~~~~~~

## comanda-digital-frontend/src/store-contracts.ts

SHA-256 ae2eb96ef6eeebaa9d117c7fce0a06d14f13c0f8389b9951be36381fbb057c63

~~~~~~
import { pagination, uuid } from "./contracts";

export type Resource = "team" | "tables" | "categories" | "products" | "settings";
const pattern = new RegExp("^/store/(team|tables|categories|products)(?:/("+uuid+")(/status)?)?$");
const identifier = new RegExp("^"+uuid+"$");
export function storeRoute(path: string) {
  if (path === "/store/settings") return { resource:"settings" as const, collection:false, methods:["GET","PUT"] };
  const match = pattern.exec(path);
  if (!match) return;
  return { resource:match[1] as Resource, collection:!match[2],
    methods:match[3] ? ["PATCH"] : match[2] ? ["GET","PUT"] : ["GET","POST"] };
}

export function storeQuery(resource: Resource, params: URLSearchParams) {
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
const fields: Record<Resource,Rules> = {
  team:{ name:string, email:string, role:matches(/^(ADMIN|OWNER|MANAGER|WAITER|CASHIER|KITCHEN)$/) },
  tables:{ label:string, capacity:v => integer(v) && Number(v)>0 && Number(v)<=2147483647 },
  categories:{ name:string },
  products:{ name:string, categoryId:id, destination:matches(/^(BAR|KITCHEN)$/),
    price:matches(/^(?!0\.00$)(0|[1-9]\d{0,11})\.\d{2}$/) },
  settings:{ serviceFeePercentage:matches(/^(100\.00|(0|[1-9]\d?)\.\d{2})$/),
    pizzaPricingRule:matches(/^(HIGHEST_PRICE|AVERAGE_PRICE)$/), allowWaiterCloseOrder:bool,
    businessDayStart:matches(/^([01]\d|2[0-3]):[0-5]\d$/) },
};

function project(data: unknown, rules: Rules) {
  if (!data || typeof data !== "object" || Array.isArray(data)) throw new Error();
  const row = data as Record<string, unknown>;
  return Object.fromEntries(Object.entries(rules).map(([key,test]) => {
    if (!Object.hasOwn(row,key) || !test(row[key])) throw new Error();
    return [key,row[key]];
  }));
}

export function validStoreBody(resource: Resource, method: string, data: unknown) {
  const rules: Rules = method === "PATCH" ? status : { ...fields[resource],
    ...(method === "PUT" ? { version:integer } : resource === "team" ? { temporaryPassword:string } : {}) };
  const projected = project(data,rules);
  return Object.keys(data as object).length === Object.keys(projected).length;
}

export async function validatedBody(request: Request, validate: (data:unknown) => boolean) {
  const limit = 16384;
  if (Number(request.headers.get("content-length")) > limit || !request.body) return null;
  const reader = request.body.getReader();
  const decoder = new TextDecoder("utf-8",{fatal:true});
  let bytes = 0, raw = "";
  try {
    for (;;) {
      const {value,done} = await reader.read();
      if (done) break;
      bytes += value.byteLength;
      if (bytes > limit) { await reader.cancel(); return null; }
      raw += decoder.decode(value,{stream:true});
    }
    raw += decoder.decode();
    // Jackson decide duplicatas e forma lexical dos inteiros sem reserialização.
    return validate(JSON.parse(raw)) ? raw : null;
  } catch { return null; }
  finally { reader.releaseLock(); }
}

export function storeResult(resource: Resource, list: boolean, data: unknown) {
  if (resource === "settings") return project(data,{...fields.settings,displayName:string,timezone:string,version:integer});
  const rules: Rules = { id,...status,...fields[resource] };
  if (resource !== "team") Object.assign(rules,{createdAt:string,updatedAt:string});
  if (resource === "products") Object.assign(rules,{categoryName:string,categoryActive:bool,available:bool,type:matches(/^SIMPLE$/)});
  if (!list) return project(data,rules);
  const {items,page,size,totalElements} = project(data,{items:Array.isArray,page:integer,size:integer,totalElements:integer});
  if (!Array.isArray(items) || Number(size)<1 || Number(size)>100 || items.length>Number(size)) throw new Error();
  return {items:items.map(row => project(row,rules)),page,size,totalElements};
}

~~~~~~

## comanda-digital-frontend/tests/access.test.ts

SHA-256 657c34152b0ef2622d9842a658c5115e5f8223fb6d2f8bb7499bf2aa1b006434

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
  const target = role === "ADMIN" ? "/admin" : ["OWNER","MANAGER"].includes(role) ? "/gestao" : "/inicio";
  expect(destination(user)).toBe(target);
  vi.stubGlobal("fetch",async () => Response.json(user));
  await expect(access(role==="ADMIN"?"home":"admin")).rejects.toThrow(target);
  expect(await access("change")).toEqual(user);
  user.mustChangePassword = true;
  await expect(access("admin")).rejects.toThrow("/alterar-senha");
});

~~~~~~

## comanda-digital-frontend/tests/bff.test.ts

SHA-256 d44336533cc690b89b2f8ab98e32036e9157d405d3a2591c2e71f22ed4e2f531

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
      expect(response.cookies.get("cd_session")).toBeUndefined();
      expect((await response.text()).includes(owner.temporaryPassword)).toBe(false);
    }
    expect(log).not.toHaveBeenCalled();
  } finally { log.mockRestore(); }
});

~~~~~~

## comanda-digital-frontend/tests/e2e/session.spec.ts

SHA-256 fcd09c068e7042731e3ce0433231c4f5501bf55fd9ebd94021c686b71dab0243

~~~~~~
import { test, expect } from "@playwright/test";
import { execFileSync } from "node:child_process";
import type { APIRequestContext } from "@playwright/test";
import { randomUUID } from "node:crypto";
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

test("sessões, administração de unidades e isolamento em 360 px e desktop", async ({ page, context, browser, baseURL }) => {
  const email = process.env.ADMIN_EMAIL!;
  const first = process.env.ADMIN_PASSWORD!;
  const next = randomUUID();
  await page.goto("/inicio");
  await expect(page).toHaveURL(/\/login$/);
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
  await expect(page.getByText("Administrador global")).toBeVisible();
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
    await expect(local.getByText(display + " Sul")).toBeVisible();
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
      for (const role of ["manager","waiter","kitchen","cashier"]) {
        const profile = await browser.newContext({baseURL});
        const login = await profile.request.post("/api/auth/login",{
          headers:{Origin:baseURL!},data:{email:role+"@example.test",password:fresh},
        });
        expect(login.status()).toBe(200);
        await deniedCommands(profile.request,baseURL!,tenantId,403);
        const client = await profile.newPage();
        await client.goto("/admin/empresas");
        await expect(client).toHaveURL(role==="manager"?/gestao$/:/inicio$/);
        await expect(client.getByText(display+" Sul")).toBeVisible();
        if (role!=="manager") await deniedStore(profile.request,baseURL!,403);
        for (const viewport of [360,1280]) {
          await client.setViewportSize({width:viewport,height:800});
          await checkPages(client,role==="manager"?200:403,"/inicio");
        }
        if (role==="manager") {
          await client.goto("/gestao/configuracoes");
          await expect(client.getByText(/Somente o proprietário/)).toBeVisible();
          await expect(client.getByText("Editar configurações")).toHaveCount(0);
        }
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

## comanda-digital-frontend/tests/e2e/store.ts

SHA-256 e1b0b9ec09919d556317f2aac345b22fe29a61b4b5aa4a06d014eda36f3c2ef1

~~~~~~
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
  await page.getByText("Voltar à gestão").click();
  await page.getByRole("link",{name:"Configurações da loja"}).click();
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

~~~~~~

## comanda-digital-frontend/tests/editor.test.tsx

SHA-256 595b7ed61ce58dba18e1e09e57111f8a1329deca6e4355d85f638425e4a36ffb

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

it("exclui Etc/ e SystemV/ das sugestões de fuso horário", async () => {
  // As sugestões são calculadas ao importar o módulo e variam conforme o ambiente.
  vi.resetModules();
  const zones = vi.spyOn(Intl, "supportedValuesOf").mockReturnValue(["America/Manaus", "Etc/UTC", "SystemV/EST5"]);
  try {
    const { Editor: ZoneEditor } = await import("../src/app/admin/editor");
    const { container } = render(<ZoneEditor action={{type:"create"}} refresh={vi.fn()} cancel={vi.fn()} />);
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

~~~~~~

## comanda-digital-frontend/tests/form.test.tsx

SHA-256 f522caabf172e866acbae2b68fd43b38d697e69f06909534840181bf9a7625b7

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

## comanda-digital-frontend/tests/management.test.tsx

SHA-256 b5e61e2e29c81b1673c36fc198ab0ce3549b7b2aea26c24f2f28ab78c828de74

~~~~~~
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
  expect(screen.queryByText("Gerente")).toBeNull();
  const password=screen.getByLabelText("Senha temporária") as HTMLInputElement;
  fireEvent.change(password,{target:{value:"sentinel"}});
  fireEvent.change(screen.getByLabelText("Nome"),{target:{value:"Ana"}});
  fireEvent.change(screen.getByLabelText("E-mail"),{target:{value:"a@example.test"}});
  fireEvent.click(screen.getByText("Salvar"));
  fireEvent.submit(password.form!);
  pending.reject(new Error());
  await screen.findByText("Recarregar dados");
  expect(api).toHaveBeenCalledOnce();
  expect(password.value.length).toBe(0);
  expect(screen.queryByText("Salvar")).toBeNull();
});

~~~~~~

## comanda-digital-frontend/tests/store.test.ts

SHA-256 9e123042a658667840d07a8092f695ebbfd99b81487ea8112317f053c63cf919

~~~~~~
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
    expect(retry.headers.has("set-cookie")).toBe(false);
    expect(await retry.text()).toContain("Tentar novamente");
  }
  const denied=await proxy(req);
  expect(denied.status).toBe(403);
  expect(await denied.text()).not.toContain("private");
});

~~~~~~

## comanda-digital-frontend/tsconfig.json

SHA-256 73b93fa2340e92a1ecc1f4eb66d245dd37e6b28a2a5d848395096bb76c5fd1b0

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

SHA-256 e3f1ff77ebb8715f3fa5cce0168e329ff9fbe1aaeb534cb96be7d77a395eb27a

~~~~~~
import { defineConfig } from "vitest/config";
export default defineConfig({ test: { include: ["tests/**/*.test.ts*"] } });

~~~~~~

## docker-compose.yml

SHA-256 446ad1de9efc573eb5659dbce1dfeb96b253ff5896aa598f07fe4597f3412a40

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

SHA-256 e2243e7a23bd327e01d6ada1fbb6f00edc35705714649eab0b0b04b8a82d192b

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
        throw "Banco ou API indisponivel. Confira porta $apiPort, DB_PASSWORD, JWT_SECRET (32 bytes) e ADMIN_EMAIL e ADMIN_PASSWORD no primeiro acesso. Consulte docker compose logs api."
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

SHA-256 4bd722d46f5c7b022c46937396ea94c96feb65567b426d7d6e2adbea83d9c66e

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

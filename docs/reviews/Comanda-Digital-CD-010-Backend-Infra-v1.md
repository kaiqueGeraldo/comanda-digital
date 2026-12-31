Revise em pt-BR a implementação CD-010, pacote Backend-Infra, na base 0ad5733 com alterações locais de 30/12/2026. Confronte o código e as evidências com a especificação. Examine isolamento, falhas e concorrência, custos de consultas, sigilo, rollback, restauração e falsos positivos de testes conforme o tema. São decisões fechadas a réplica única online, PostgreSQL 17, V1–V8 imutáveis, ausência de V9 e piloto No-Go. Permanecem em aberto os limites de RPO e RTO aceitos, as provas externas e a suficiência das medições locais. Diferencie lacuna do pacote de lacuna verificada no código. Entregue achados por gravidade com caminho, evidência, impacto e recomendação testável. Conclua com parecer sobre a etapa automatizada e indique separadamente as pendências de staging e loja.

---

## AGENTS.md

SHA-256 50E157C4C35B613DE9322DADFD32BE826A09B7BB5011FE82DAA473D10ED3AF5D

~~~~~
# Comanda Digital

Sistema web para atendimento em restaurantes. Cada unidade é um tenant. Para decisões vigentes, consulte [arquitetura](docs/ARCHITECTURE.md), [domínio](docs/DOMAIN_AND_RULES.md) e [roadmap](docs/SLICES.md).

## Revisão externa

- Em cada entrega para revisão de arquitetura, especificação, implementação ou análise técnica, gerar um Markdown consolidado em `docs/reviews/` e fornecer o link direto no chat. Usar nome descritivo com o slice ou tema e distinguir novas versões.
- Abrir o arquivo com um prompt em pt-BR pronto para a outra IA. Indicar objetivo, escopo, decisões fechadas, questões em aberto e formato da resposta. Solicitar achados por gravidade, evidências, impacto, recomendações e parecer.
- Separar o prompt do material com uma linha horizontal. Preservar o texto original dos documentos incluídos e verificar a integridade. Não incluir outros pacotes de revisão na consolidação. Os arquivos em `docs/reviews/` representam o material da data da entrega.

## Limites de trabalho

- Implementação autorizada apenas para a [especificação CD-010](docs/slices/CD-010.md). Não criar ADRs ou specs futuras nesta etapa.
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

## docs/slices/CD-010.md

SHA-256 11656C55448E98D7C9D00A915AFA3BF6BB066A8EA420C32E3A9CB6914AD71979

~~~~~
# CD-010 — Homologação do turno e recuperação do v1

**Aprovada com ressalvas incorporadas · base 0ad5733 · piloto No-Go.** Etapa automatizada autorizada. Registrar resultados em [homologação](CD-010-homologacao.md).

## 1. Objetivo e congelamento

Demonstrar que duas unidades fecham um turno com autoria, produção e centavos corretos mesmo sob disputa, interrupção e recuperação. Demonstrar separadamente até que ponto um backup permite voltar a operar. A decisão de piloto depende também da borda real e da loja.

Valem [arquitetura](../ARCHITECTURE.md), [domínio](../DOMAIN_AND_RULES.md), [design](../DESIGN_SYSTEM.md) e [roadmap](../SLICES.md). Preservar os contratos de [eventos](CD-005.md), [caixa](CD-007.md), [ajustes](CD-008.md) e [relatórios](CD-009.md). PostgreSQL 17 é a fonte de verdade. Uma réplica Spring, online. V1–V8 imutáveis byte a byte, sem V9, tabela de negócio adicional ou alteração avulsa de schema.

Criar testes, procedimentos e automação operacional. Para cada correção de aplicação ou infraestrutura exigir ficha com cenário reproduzível na base, esperado e observado, evidência sanitizada, causa, diff mínimo, risco, teste que falhava e repetição verde. Suspeita de latência ou de shutdown não autoriza ajuste preventivo. Se a correção exigir romper o congelamento, bloquear o piloto e devolver a decisão ao responsável.

Excluídos novos fluxos de negócio, desconto manual, cortesia, estorno, operação offline, múltiplas réplicas, Kafka, outbox, worker de publicação, TEF, fiscal, drivers, exportação de relatórios no servidor e deploy automático em produção.

## 2. Inspeção do estado atual

| Evidência no repositório | Consequência para a homologação |
|---|---|
| Na raiz existe `docker-compose.yml`. Não há `compose.yaml` nem Dockerfile de frontend. Compose sobe `postgres:17-alpine` com volume, pg_isready a cada 3 s e API após banco saudável, publicada em loopback. | O banco local aceita conexões antes da prova de negócio. Não extrapolar rede local para nuvem. O Next roda fora do Compose. |
| Dockerfile da API em duas etapas Temurin 21, build pula testes, JRE com UID/GID 10001 e Java em exec. Sonda HTTP por bash em 8180, intervalo 5 s, timeout 4 s, início 60 s e 12 tentativas. Spring aceita PORT variável. | Verificar UID efetivo, sinal recebido pelo processo e HTTP 200 no endereço efetivamente roteado. Se PORT mudar, a sonda fixa pode falhar. Provar a configuração da plataforma e cada sonda em uso. Na Vercel verificar runtime gerenciado, sem presumir imagem própria. |
| `Health.java` exige ACCEPTING_TRAFFIC e consulta select 1. Retorna 503 ao recusar tráfego. Falha JDBC segue tratamento de erro. Hikari espera 2,5 s por conexão. | Testar partida, perda e retorno do banco e drenagem. Nunca 200 sem acesso ao banco. Registrar código real ou indisponibilidade de conexão, tempo e volta a 200 seguida de leitura autenticada. Aquisição do pool não limita duração de SQL. |
| `application.properties` usa Hibernate validate, OSIV desligado, valida nomes Flyway e reduz detalhes MVC/JDBC. Sem prazo explícito de shutdown de fase. Compose não fixa stop_grace_period. | Validar Flyway e logs na execução. Medir encerramento sem deixar o orquestrador mascarar demora com kill. |
| `EventStream` usa AsyncContext de 30 min, WriteListener, flush, heartbeat inicial e a cada 15 s, prazo de 5 s sem progresso quando a saída não está pronta. `EventRegistry.shutdown` em @PreDestroy remove ativos, agenda complete, interrompe writers e encerra o agendador. | Verificar se Tomcat espera conexões async antes da destruição dos beans. A ordem e a conclusão do trabalho agendado precisam de prova com cliente lento. O timeout do stream não é a tolerância de parada. |
| `iniciar.ps1` valida configuração local, espera Compose até 180 s e no modo completo remove segredos do processo antes de npm dev. `testar-e2e.ps1` usa projeto descartável, portas e credenciais efêmeras, reinicia API antes do Playwright, verifica uma conta e remove volumes ao final. | Preservar essa prova de bootstrap. O reinício atual antecede o turno. Auditar herança de ambiente no npm/Next do modo de teste, inclusive webServer do Playwright, que inicia next start. Nunca reutilizar esses scripts para desligar volumes de loja. |
| `next.config.ts` trata opções do agente. `session.ts` usa API_URL, Bearer no servidor, no-store, redirect error e timeout de 10 s por fetch. O handler `src/app/api/[...path]/route.ts` controla cookie, Origin e URL pública do stream. | Medir rota completa, inclusive autenticação e chamadas sequenciais. Leituras operacionais têm 12 s no cliente, comandos e relatórios 15 s. O orçamento restante pode se esgotar mesmo com cada chamada abaixo de 10 s. |

`StoreCommands` condiciona o `lock_timeout='7s'` local ao comando e `EventController` também o configura. É por espera de lock. Pool, esperas sucessivas, SQL e transporte podem ultrapassar o BFF. Medir separadamente fila, espera observável, transação, API, BFF e navegador. Injetar espera maior que 7 s em comando limitado, conferir rollback e 503 recuperável com caminho disponível. Simular também expiração do BFF e do cliente com resposta tardia. Tratar resultado incerto conforme §4.

Nas [medições finais](CD-009-medicoes.md) o ranking anual de 100 produtos somou **4.853,234 ms** de SQL, dos quais 3.378,828 ms na página com 3.136,515 ms de JIT incluídos. O valor inicial de 6.024,062 ms precede a otimização. A amostra local não mede HTTP. Repetir no plano alvo com a massa anual de referência (60.955 raízes, 121.910 linhas), estatísticas atualizadas, página inicial e OFFSET 50.000, tamanhos 1 e 100. Comparar execução fria e dez aquecidas, isoladas e durante o turno. Coletar planos com ANALYZE e BUFFERS em cópia sintética, JIT, temporários e tempos sem instrumentação. Comparação sem JIT somente na sessão de diagnóstico.

## 3. Ensaio integrado reproduzível

### Matriz, carga e oráculo

Usar seed e relógios registrados, dados sintéticos, dois tenants com mesmos rótulos e identificadores visuais, IDs distintos e marcadores exclusivos por loja. Há **um ADMIN global** sem tenant que provisiona A e B e troca a senha inicial. Em cada uma, OWNER, MANAGER, dois WAITER individuais, CASHIER e KITCHEN com sessões independentes e senhas iniciais trocadas. OWNER configura, MANAGER decide e consulta, cozinha prepara, garçons atendem, caixa opera o turno. Exercitar negações de ADMIN em operação, ticket e relatórios, de KITCHEN em finanças, de CASHIER em decisões, de MANAGER em preferências e do garçom sem autorização.

1. No backend, usar Spring real, Testcontainers PG17 e conexões independentes. Carga proposta por loja em três rodadas com base reproduzível por rodada, dez mesas ocupadas, duas livres e dois balcões, dois garçons enviando ao menos um lote por atendimento, cozinha avançando itens, caixa recebendo e gestor consultando durante as escritas. Sincronizar início e comprovar sobreposição pelos intervalos. Contabilizar operações por papel e loja. Nenhum participante pode terminar sem progresso.
2. No Compose, manter A e B simultâneas com contextos Playwright distintos, pelo menos duas mesas e um balcão por loja, salão a 360 px, KDS a 820 px e caixa/gestão a 1280 px. Repetir trocando a loja afetada pela falha localizada. Separar massas de carga, testes de falha e cenário numérico para que os totais sejam verificáveis.
3. Manter no teste um diário independente em centavos por intenção confirmada, loja, comanda, turno, autor, meio e dia. Calcular o esperado a partir dos dados de entrada e da ordem de commit observada. Conferir banco por conexão independente, detalhe, KDS, pré-conta, conferência, API e UI. Congelar escritas nas comparações entre GETs com snapshots distintos. Proibir somar joins que multipliquem itens por parcelas.
4. Nos dois sentidos, trocar IDs reais de mesa, produto/componente, comanda, item, destino, solicitação e turno com perfil habilitado. Recurso alheio por ID deve parecer ausente (404), vínculo cruzado deve falhar sem efeito, ação proibida deve dar 403 e sessão inválida 401 conforme contrato. Comparar listas, filtros, páginas, contagens, avisos de legado, impressão, auditoria e canais com os marcadores. Sem dados ou efeitos alheios. Usar observadores SSE simultâneos e sinal local de controle em cada um. KDS e Prontos sem valores financeiros. Repetir a mesma chave em escopos independentes. Revogar conta e desativar A em prova separada, mantendo B operante e sem ressuscitar sessões na reativação.

### Turno de referência por loja

| Etapa | Ação e resultado exigido |
|---|---|
| Abertura | CASHIER abre com R$ 100,00. Recusar segunda abertura. Abrir mesas 01 e 02 e balcão identificado. |
| Envio | Na 01 enviar juntos três bebidas a R$ 6,00 para bar e pizza para cozinha com sabores de R$ 50 e R$ 60, borda de R$ 8 e adicional de R$ 4. Maior preço resulta em R$ 72. Montar outra antes de OWNER mudar para média. Recusar preço antigo, reconfirmar e enviar por R$ 67 no balcão. Validar frações, nomes, valores e regra anteriores intactos. |
| Transferência | Com produção ativa e sacola ainda não enviada, mover 01 para 03. Verificar mesma raiz, histórico, origem livre, destino ocupado, novo rótulo no KDS e rascunho intacto na mesma aba após recarga. Descartar explicitamente esse rascunho antes de liquidar. Encerrar 02 vazia com motivo. |
| Ajustes | Pedir 1 de 3 bebidas. Bloquear avanço da linha e pagamento inclusive com exceção. Rejeitar, retomar mesmo estágio, pedir novamente e aprovar uma. Produzir e entregar as duas restantes e a pizza. Negar exceção ao garçom. Gestor aprova diretamente uma bebida entregue com motivo. Restam R$ 6 mais R$ 72, com original de R$ 90 e histórico integral. |
| Balcão | Quitar R$ 67 em crédito sem serviço antes do preparo. Verificar CLOSED ainda na fila, avançar até READY e entregar. |
| Mesa e corte | Com serviço de 10%, provar recusa ao garçom antes da autorização. OWNER habilita. WAITER recebe PIX de R$ 30 antes do corte, congelando serviço de R$ 7,80. CLOSING impede reabrir e cancelar. Após o corte CASHIER recebe R$ 60 em espécie, aplica R$ 55,80, devolve R$ 4,20 e libera 03. |
| Turno | Suprir R$ 20 antes e retirar R$ 15 depois do corte com motivo. Dinheiro esperado R$ 160,80, PIX R$ 30, crédito R$ 67, débito zero. Contar R$ 160 em dinheiro e valores exatos nos demais. Fechar uma vez, quatro linhas imutáveis, diferença de −R$ 0,80 em espécie. Negar movimento e parcela nesse turno após fechar. |

Fixar fuso da loja, D antes e D+1 a partir de business_day_start. No cenário numérico concluir balcão, decisões e cancelamento vazio em D. CD10-02. Em teste rápido dedicado após o setup, posicionar o corte com pelo menos 30 s de folga pelo relógio PostgreSQL, sem alterar a preferência entre parcelas. Comparar WEEK na mesma semana ISO, senão MONTH no mesmo mês, senão YEAR no mesmo ano. Em 31/12 → 01/01 comparar apenas os dois dias separados no ensaio real. Se perder a janela, invalidar a execução. Complementar com casos determinísticos do calendário às 04:59 e 05:00, inclusive virada de ano.

Em `/gestao/relatorios` conferir `/reports/summary`, `products`, `orders`, `shifts` e `cancellations` por dia e período comum, paginando até o fim. D tem venda de R$ 67, recebimentos de R$ 97, duas aprovações incluindo a exceção, uma rejeição e uma comanda cancelada separada. D+1 tem venda de R$ 85,80 e recebimento de R$ 55,80. Turno inteiro pela abertura em D, movimentos pelos dias próprios. No conjunto, vendas e aplicados de R$ 152,80, ticket médio de R$ 76,40, produtos líquidos de R$ 145 (duas pizzas e uma bebida). Verificar B também com valores sentinela diferentes em rodada adicional para detectar troca de totais.

## 4. Disputas, falhas e retomada

### Disputas controladas

Usar barreira de banco, observar pg_blocking_pids e confirmar estado final por terceira conexão. Repetir nas duas ordens com limite externo finito por cenário. Registrar início, bloqueio observado, soltura e término. Medir duração da transação separadamente. Enquanto a raiz de A está retida, exigir conclusão de envio em outra raiz com outro ator e de ciclo envio → preparo → recebimento em B antes de soltar A, respeitando o orçamento do comando bloqueado. Repetir invertendo lojas. Não confundir contenção legítima no mesmo turno ou ator com bloqueio global.

| Disputa | Invariante depois dos dois resultados |
|---|---|
| Abertura e duas transferências ao mesmo destino | Uma ocupação ativa, histórico apenas do vencedor, sem perda de origem do perdedor. Mesas travadas por ID antes da raiz. |
| Dois envios, edição de regra e pedido de conta | Cada lote aceito aparece uma vez, snapshot coerente, revisão antiga ou preço divergente exige revisão. |
| Avanço × solicitação, decisões opostas e primeira parcela × pendência | Serialização compatível com raiz → item → solicitação. Uma decisão terminal. Nunca parcela com solicitação ainda pendente nem cancelamento criado após pagamento. |
| Dois recebimentos finais e fechamento × parcela ou movimento | Turno antes da raiz. Uma quitação, nenhuma ultrapassagem. Fechamento inclui tudo que venceu a disputa ou recusa prévia desatualizada. Escrita posterior no turno fechado falha. |

Exigir zero SQLSTATE 40P01, delta zero de deadlocks em pg_stat_database na base isolada, zero espera sem término, zero 5xx inesperado e nenhuma divergência de auditoria. Distinguir conflitos esperados por código, sem aceitar qualquer erro como vitória. Medir contagem de SQL para 1 e 100 resultados, excluindo autenticação. Tetos de SELECTs de negócio por resumo/produtos/turnos/comandas/decisões de 6/3/6/4/3. Investigar crescimento por linha em KDS, consumo e caixa. Medir páginas e bytes de ativos, custo do ranking e tempo de conferência. Recalcular saldo a cada parcela pode custar O(p²) acumulado em p parcelas, testar série longa sem introduzir cache de totais.

### Resposta perdida depois do commit

Parametrizar **SEND_BATCH, TRANSFER_TABLE, REQUEST_CANCELLATION, DECIDE_CANCELLATION, CONFIRM_PAYMENT, OPEN_SHIFT, REGISTER_MOVEMENT** (ambos os tipos) **e CLOSE_SHIFT**. Para cada linha usar uma execução com verificação imediata e outra com recarga da mesma aba.

1. Interceptar a resposta do BFF no teste. Deixar o POST real terminar, reter status e resultado apenas em memória e confirmar commit em outra conexão pela chave e efeito. Interromper a entrega ao navegador antes de qualquer byte de sucesso. Uma requisição abortada antes de chegar ao servidor não satisfaz o caso.
2. Conferir estado incerto sem sucesso por SSE, sem duplicação por clique, Enter ou retorno da rede. Preservar intenção em sessionStorage por tenant, conta e operação. Verificar pela UI mesmo após saída da lista ativa. Comparar método, alvo, conteúdo congelado e Idempotency-Key, inclusive turno original. Validar também armazenamento indisponível e aviso de risco.
3. Exigir mesmo status e resultado de negócio original, uma reserva persistida, mesmos IDs, revisões, efeitos, auditorias previstas e nenhum sinal adicional por replay. Cobrir parcela parcial e final, transferência já consumada, solicitação já decidida e turno já encerrado. Testar em paralelo a mesma chave. Conteúdo ou alvo válido divergente no mesmo escopo dá 409. Revogação impede replay e exige conferência autorizada antes de nova cobrança.
4. No contracaso abortar a transação antes do commit. Zero efeito, reserva e aviso. Repetição autorizada pela mesma chave deve funcionar uma vez.

### Rede e limites

- Interromper somente SSE mantendo REST, depois toda a rede de uma estação, depois descartar silenciosamente bytes sem FIN nem evento offline. Gerar mudanças em outra estação. Checar SyncStatus textual, primeiro heartbeat em até 10 s após abertura e detecção de silêncio após 35 s do último heartbeat. Usar relógio controlado em Vitest e timestamps reais em Playwright. Em aba visível com REST saudável e SSE indisponível observar pelo menos dois intervalos de polling de 5 s. Na queda total manter estado desatualizado, sem simular confirmação. Ocultar suspende. Relatórios permanecem manuais.
- Fechar canal antigo, observar espera progressiva com jitter até 30 s respeitando Retry-After, novo ticket a cada tentativa, reconciliação REST na abertura e ao voltar à aba. Rejeitar ticket expirado, reutilizado e de processo anterior. Sessão revogada interrompe tentativas. Após recuperação, um canal por estação, polling normal suspenso, estado igual ao banco. Injetar aviso durante GET, resposta antiga e clique antes dos 150 ms de agrupamento. Uma leitura por visão em voo, nova leitura pendente, zero POST com confirmação invalidada.
- Testar limites `events.*` no valor e em +1 por conta/unidade/global. Defaults de tickets 8/256/4096 com validade máxima de 30 s e limpeza a cada 5 s, streams 6/64/256, 16 frames por fila, 8.192 bytes por quadro de mudança e 32 writers. Provar a configuração padrão e usar limites reduzidos isolados para atingir cada dimensão sem esbarrar antes em outra. Conferir 429 na admissão excedente, liberação por expiração, erro e revogação, encerramento de leitor lento e recuperação de capacidade. Medir fila, threads e heap após ciclos. Distribuição por aviso cresce com os assinantes da unidade. Saturação global pode afetar ambas, manter REST disponível.

### Processo da API

Em execuções independentes, manter banco, BFF e abas vivos, rascunho local, parcelas e solicitações confirmadas, streams de A e B ativos, um leitor lento e uma escrita em voo. Interromper apenas a API. Marcar tempos monotônicos de sinal, recusa de tráfego, último frame, saída, nova prontidão e reconciliação.

- **SIGTERM** via docker stop --time 45 com janela de observação superior a 30 s sem kill antecipado. Exigir saída antes de 30 s e antes do limite efetivo da plataforma, sem escalada, aviso de timeout de fase, travamento, erro async tardio ou resposta misturada com JSON. Repetir com a tolerância real de parada. Se falhar, localizar a espera entre drenagem e @PreDestroy antes de propor fechamento antecipado dos streams.
- **SIGKILL** com commit já visível e, separadamente, transação aberta bloqueada. Não depender de callbacks. Após reinício com o mesmo volume, verificar ausência de sessão de banco órfã e locks residuais. Classificar a operação em voo por commit inteiro ou rollback inteiro. Resolver ambiguidade com a chave original.

Nos dois casos exigir novo processo saudável no limite local de espera de 180 s, login ainda válido ou reautenticação legítima, streams novos, restauração da sacola na mesma aba e continuação até conferência. Sem perda de commit ou duplicação. Um aviso transitório pode se perder entre commit e publicação. A leitura REST deve recuperar o fato.

## 5. Backup lógico e prova de recuperação

### Contrato da automação (CD10-04)

Três entradas operacionais separadas para gerar backup, restaurar em destino vazio e orquestrar a prova. Receber identificadores de ambiente, origem ou destino, diretório protegido e referência a credencial segregada. Restringir a prova destrutiva a recursos descartáveis criados pela execução. Recusar origem igual ao destino, identidade ambígua, destino povoado, versão incompatível, arquivo existente a sobrescrever ou manifesto inválido. Falhar com saída não zero por etapa. Limpar temporários em finally sem remover a origem nem o último backup válido.

- Usar postgres:17-alpine por padrão ou cliente nativo validado (pg_dump --version 17.x), servidor 17 e PGPASSFILE restrito. Excluir pg_stat_statements da produção e do dump. Para papel gerenciado distinto oferecer explicitamente --no-owner --no-privileges e validar concessões. Fornecer autenticação por arquivo de senha temporário protegido de acesso exclusivo, referenciado por PGPASSFILE ou segredo montado equivalente. Nada em argumentos, URL com senha, histórico, tracing, logs ou artefatos públicos. Não ecoar ambiente nem configuração Compose resolvida. Restringir e cifrar o backup em trânsito e repouso, guardar chave separada e verificar uma cópia fora do volume de origem. O dump contém hashes de senha e dados internos.
- Gerar com pg_dump em formato custom completo de uma base, sem filtro de tabela, em arquivo temporário binário. Conferir saída, tamanho, inventário via pg_restore --list e SHA-256 sobre o arquivo. Publicar atomicamente só após sucesso, com manifesto protegido independente contendo UTC do snapshot, fim, versões, build, tamanho e checksum. Revalidar após cópia e antes da leitura. Um byte alterado deve impedir a restauração. Listagem e checksum não provam que o conteúdo restaura.
- Provisionar destino PG17 isolado a partir de template0, compatível em encoding, locale, extensões e permissões. Preparar papéis e concessões necessários por canal seguro, pois o dump da base não inclui globais do cluster. Verificar proprietários e ACLs. Executar pg_restore com transação única e parada no primeiro erro, todas as seções, sem limpeza da origem, sem desabilitar triggers, sem repair, baseline ou recriação pelo Hibernate. Bloquear conexão da aplicação até terminar. Atualizar estatísticas e conferir acesso com o papel real.

### Prova DR automatizada

1. Em cada loja incluir turno fechado com quatro reconciliações e outro OPEN, movimentos, mesas e balcões, comandas OPEN, CLOSING parcial, CLOSED integral e CANCELLED, snapshots de pizza sob ambas as regras, transferência, REQUESTED em comanda sem pagamento, APPROVED e REJECTED, pagamentos, audit_event e idempotency_record. Guardar em memória intenção e resposta de parcela confirmada. Usar Flyway progressivo target=4 → 7 → 8. Incluir legado válido criado nas versões anteriores apropriadas antes da migração normal até V8, inclusive pagamento pré-V6 e terminais sem dia pré-V8.
2. Para comparar com escritas concorrentes, abrir transação de leitura REPEATABLE READ, estabelecer e exportar snapshot, mantê-la aberta durante o pg_dump com --snapshot correspondente. Computar referência na mesma visão. Confirmar uma intenção antes e outra depois da captura enquanto a origem continua ativa. A primeira entra inteira e a segunda fica inteira fora, inclusive auditoria e idempotência. Monitorar duração e espaço, pois a visão longa retém versões. Na atualização planejada interromper escritas previamente.
3. Restaurar em outra instância vazia sem reutilizar volume. Antes de iniciar tráfego comparar todas as tabelas por contagem global e por tenant quando aplicável e igualdade de todas as colunas ordenadas por chave, com representação estável de NULL, bytea, JSON, decimais e horários UTC. Fazer comparação em fluxo em ambiente protegido, publicar apenas resultado e contagens. Conferir sequências existentes contra regressão ou colisão, separadamente da visão MVCC.
4. Comparar catálogo de origem e destino por nomes e definições, incluindo FKs compostas, unicidades parciais, índices, funções, triggers habilitados, diferimento e convalidated. Subir o mesmo build Spring isolado apontando exclusivamente ao destino, sem ADMIN_EMAIL/ADMIN_PASSWORD. Exigir Flyway validando histórico bem-sucedido e checksums de V1–V8 contra as migrations originais, zero pendentes ou reaplicadas, Hibernate validate, /health 200, mesmo ADMIN e login funcional. Recusar migração ausente ou alterada. Validar novamente antes das novas escritas.
5. Executar os controles SQL abaixo no destino isolado. Depois autenticar o autor original e repetir CONFIRM_PAYMENT pré-snapshot com a mesma chave, alvo e corpo. Exigir resultado original e nenhuma diferença nas contagens. Registrar nova parcela para quitar CLOSING, decidir REQUESTED em outra comanda, concluir os demais atendimentos, fechar o turno e conferir os cinco relatórios e a tela contra diário restaurado mais deltas, por loja. Repetir negações cruzadas. Verificar ausência da escrita posterior ao snapshot antes de qualquer reconciliação humana.

### Provas SQL sem interferência da API

Usar conexões normais com triggers ativos, dados válidos em todos os outros campos, controle positivo revertido e transação independente por caso. Inspecionar SQLSTATE e nome da constraint ou origem exata da exceção, nunca aceitar erro genérico. Reverter alterações de teste. Conferir que os quatro CHECK continuam com **convalidated=false** e preservam o legado.

| Objeto | Controle negativo esperado |
|---|---|
| V6 ck_payment_date e ck_payment_shift | CD10-01. OPEN válido e operational_date NULL exige 23514 em ck_payment_context. Ambos NULL exigem rejeição por check_open. Inspecionar definição e convalidated=false de ck_payment_shift e ck_payment_date em pg_constraint. |
| V8 ck_order_closed_day e ck_request_decided_day | INSERT customer_order CLOSED e CANCELLED com NULL e infinity exige 23514 em ck_order_closed_day. cancellation_request terminal sem dia exige 23514 por guard_cancellation sem constraint. Exceção entregue aprovada com decided_operational_date infinity exige 23514 em ck_request_decided_day. |
| Integridade e imutabilidade | Tentar vínculo entre tenants, segunda ocupação ativa, pagamento em turno fechado, alteração de serviço congelado, segunda decisão e edição de conferência. Confirmar FK, índice e guards esperados. |
| check_shift e check_lines | Forçar verificação diferida ao fechar sem quatro meios e ao inserir linha em turno ainda aberto. Exigir falha de conferência incompleta. Provar commit válido pelo fechamento real da jornada. |

### Medições obrigatórias

Registrar por execução máquina, versão, volume de dados e bytes do dump, instante UTC do snapshot recuperável T0, incidente simulado T1 e liberação verificada T2. Usar relógio comum e duração monotônica. **RPO observado** = T1 − T0 para o último backup íntegro disponível no incidente, acompanhado da última confirmação recuperada e quantidade e valor dos commits ausentes. **RTO observado** = T2 − T1, incluindo provisionamento, obtenção e verificação da cópia, restore, validações, subida e prova funcional de leitura e escrita. Marcar à parte a duração do dump e a conclusão do turno. Medir também parada planejada com zero escrita após congelamento.

| Ensaio local | RPO e perdas | RTO e tempos por etapa |
|---|---|---|
| Incidente durante operação | 23,557 s, 1 suprimento de R$ 1,00 | 58,951 s até conferência, captura e cópia local em 23,541 s antes do incidente |
| Atualização com escritas suspensas | 25,930 s, nenhuma escrita perdida | 172,914 s até conferência, captura em 25,906 s antes do incidente |

Amostras locais de 30/12/2026, com outras suítes simultâneas. Ver relatório para o escopo da prova. Sem SLA inferido. Periodicidade, retenção, custodiante e perda e indisponibilidade toleráveis dependem de decisão documentada da loja antes do piloto.

## 6. Aceite técnico em CI

CD10-03. CI CD-010 em push e pull request com jobs paralelos independentes backend-verify, frontend-checks, e2e-regression, homologation-e2e e dr-backup-restore, projetos Compose exclusivos descartáveis e prazos finitos. CD10-06. Remover DB_PASSWORD e JWT_SECRET antes de npm run test:e2e. Ensaiar PORT alternativo e docker pause do banco com /health, documentando defeitos conforme §1. O timeout atual de 480 s por teste Playwright recomenda casos independentes.

| Prova obrigatória no candidato | Evidência para aprovar |
|---|---|
| Regressão e congelamento | Build e suítes verdes, diff contra base sem mudança em V1–V8 nem migration extra, fichas de defeito para cada ajuste. |
| Spring e PostgreSQL | Todas as rodadas e ordens de disputa concluídas com progresso bilateral, sem vazamento, deadlock, N+1 novo ou efeito duplicado. Contagens e tempos por cenário. |
| Vitest e Playwright/Compose | Turno, corte, matriz completa de perdas, relógios e indisponibilidade, dois modos de parada e retomada, totais exatos, teclado e impressão simulada. |
| DR isolado | Cópia corrompida recusada, destino vazio comprovado, igualdade antes da retomada, catálogo e controles negativos aprovados, replay e fechamento reconciliados. Anexar também medições locais de RPO/RTO ao aceite. |
| Sigilo e limpeza | Zero ocorrência proibida, nenhum volume temporário sobrevivente e nenhuma alteração fora dos recursos da execução. |

Guardar relatório sanitizado por SHA, data UTC, ambiente, versões, seed, cenário, tentativas, amostras, p50/p95/máximo quando houver volume, códigos, resultados e desvios. Identificar explicitamente o que rodou separado, inclusive carga anual. Teste ignorado, timeout ou nova tentativa verde sem explicar falha anterior deixa a prova pendente. CI não publica produção.

**Sigilo em todas as camadas.** Usar marcadores sintéticos distintos em autenticação, ticket, cookie, senha, observação, motivo e corpo. Exercitar sucesso, erro de validação, falha SQL, timeout, desconexão e shutdown. Examinar em ambiente restrito stdout/stderr, acessos HTTP, proxy, banco, APM, scripts, CI e coleta dos provedores. Procurar valores e formas codificadas, Authorization, Cookie/Set-Cookie, JWT, query de ticket, hashes de credenciais ou pedidos, parâmetros SQL, corpos JSON e motivos internos. Suprimir na origem antes da coleta. Não anexar dumps, HAR, traces, estado do navegador ou logs brutos. Registrar só categoria e contagem de violações. Falta de visibilidade ou impossibilidade de ocultar queries na borda bloqueia liberação. Preservar auditoria transacional protegida.

## 7. Runbook de staging e loja

Usar o mesmo candidato da CI, dados sintéticos, ambiente separado e uma réplica efetiva inclusive durante substituição. Para cada item anotar data, responsável, versão, configuração sem valores secretos, equipamento/plano, resultado, evidência sanitizada e pendência. Engenharia responde por nuvem e DR, gestor e operadores pela homologação física.

### Nuvem e configuração

- [ ] Vercel e Railway com APP_ORIGIN igual à origem HTTPS exata da UI, sem caminho ou barra final. Security.validateOrigin aceita também HTTP, portanto conferir a configuração publicada. API_URL HTTPS do BFF para a API, PUBLIC_API_URL explícita com origem HTTPS acessível pelo navegador para SSE. Fallback local não serve à nuvem. Testar mutação com Origin ausente ou diferente, recusa 403, e acesso correto após login.
- [ ] Somente backend recebe JWT_SECRET aleatório exclusivo de pelo menos 32 bytes UTF-8 sem espaços nas pontas, JWT_TTL_HOURS positivo, DB_URL e DB_USER adequados e DB_PASSWORD secreto e distinto por ambiente. Credencial de banco apenas nos consumidores necessários. Sem segredos de API no build ou runtime Next. Provisionar ADMIN_EMAIL e ADMIN_PASSWORD apenas no bootstrap, trocar senha inicial, remover ambos na plataforma e recriar processo. Provar uma conta global e login válido sem reprovisionamento.
- [ ] Conferir cd_session HttpOnly, Secure em produção, SameSite=Lax, Path=/, expiração, logout e revogação. Sem JWT no JS ou URL. Conferir TLS e identidade do destino em cada trecho, inclusive terminação e reencaminhamento pela borda, BFF → API e API → PG17 privado com certificado validado. Documentar qualquer trecho sem prova. Verificar banco sem exposição pública, UID não root da API, porta, readiness e parada do §4 no plano contratado.
- [ ] Ticket pelo BFF e EventSource direto navegador → Railway sem credenciais de cookie. Testar CORS com origem correta, ausente e host parecido, Vary Origin, no-store, expiração e uso único. Cronometrar frames no cliente por mais de 30 min, atravessando renovação do stream. Heartbeats individuais a cada 15 s sem agrupamento, mudanças visíveis antes do próximo heartbeat em rede estável. Confirmar reconciliação após queda silenciosa e troca Wi-Fi/4G em ambos os sentidos. X-Accel-Buffering isolado não comprova entrega.
- [ ] Medir CPU, heap usado após GC, RSS e limites do contêiner, reinícios, conexões e espera no pool, CPU e temporários do PG, duração e memória das funções BFF. Registrar pico e estabilização após três ciclos, sem OOM, crescimento contínuo de streams ou esgotamento do pool. Repetir a carga anual do §2 nas cinco rotas pertinentes e registrar tempos reais. Em condições saudáveis exigir cada fetch do BFF abaixo de 10 s e respostas antes dos limites de cliente e plataforma, sem timeout ou 5xx. Se exceder, investigar plano, JIT, rede e capacidade antes de alterar prazos.

### Dispositivos e papel

- [ ] Garçom em Android e iOS, navegador e largura CSS registrados, incluir 360 px. Percorrer salão → pizza → transferência → atualização de preço → envio → entrega → pagamento autorizado. Bloquear tela, retornar e trocar rede. Conferir sacola, estado textual, foco, alvos de 44 px, ausência de corte e de rolagem horizontal indevida.
- [ ] KDS em tablet e monitor na distância e iluminação reais. Identificar mesa após transferência, sabores, observações, pausa e retomada sem erro. Ativar som por gesto e confirmar chegada audível no ruído da cozinha e alerta visual com áudio bloqueado. Conferir filtros, legibilidade, ações de 60 px e nenhuma informação financeira.
- [ ] Caixa em desktop e tablet. Operador abre, recebe, confere troco, movimenta, fecha e reconsulta diferença imutável. Exercitar toque, Tab, Enter, Escape, retorno de foco e bloqueio de confirmação obsoleta. Gestor confronta relatórios com a folha.
- [ ] Imprimir fisicamente pré-conta longa e conferência nos dois formatos. Na térmica selecionar 80 mm, área útil central de 72 mm, margens iniciais de 4 mm. Em A4 retrato usar 12 mm. Desligar cabeçalhos e rodapés do navegador. Registrar impressora, navegador, escala, margens e corte efetivo. Conferir primeira e última linha, quebras, pizzas, adicionais, observações, cancelamentos, serviço, parcelas, troco, saldo e totais aplicáveis. Sem sobreposição, truncamento, duplicação, controles ou motivos internos. Exigir leitura completa após corte físico.

### Atualização e retorno

1. Responsável registra versões compatíveis e janela, comunica parada, resolve intenções incertas e confere caixa. Bloqueia entrada de tráfego e para a réplica. Confirma fim de transações e ausência de escritores.
2. Gera backup pré-deploy, verifica cópia independente e testa restauração em destino isolado. Se falhar, aborta antes de migrar e mantém a origem intacta.
3. Confere histórico, aplica somente migrations aprovadas pendentes sob exclusão, com tráfego fechado. Na base atual em V8 são zero. Se Flyway executar na partida, manter a API isolada até validar. Sobe API e BFF compatíveis, verifica saúde, login, isolamento, SSE, comanda, turno e relatórios antes de reabrir.
4. Se houver falha, interrompe escritas e preserva a base afetada para investigação. Volta apenas de binários exige compatibilidade demonstrada com schema e dados. Após escritas sob migrations novas, restaurar backup pré-deploy em banco limpo e voltar ao par anterior compatível. Nunca editar histórico Flyway nem executar downgrade improvisado.
5. Antes de liberar, identificar commits posteriores ao snapshot, inclusive cobranças externas, conciliar com operadores e comprovantes e obter aprovação do gestor sobre perdas e recuperação. Chaves posteriores podem estar ausentes. Não repetir pagamentos às cegas. Revalidar contas e revogações que possam ter retrocedido, obrigatoriamente rotacionar JWT_SECRET após restore antes de reabrir tráfego (CD10-05), provar na recuperação que 100% dos tokens anteriores são inválidos e exigir nova autenticação. Repetir controles de prontidão e registrar RPO/RTO efetivos.

## 8. Decisão do piloto e riscos residuais

**Go** somente com todas as provas técnicas na mesma versão, checklist presencial e de nuvem completo, backup recuperado e retorno ensaiado, janela de perda e tempo de recuperação aceitos pela loja, zero divergência de centavos, isolamento ou autoria e aprovação registrada por engenharia e gestor. Registrar decisão, SHA, loja, data e responsáveis. Qualquer item obrigatório falho, sem evidência ou pendente implica **No-Go**. Corrigir com ficha, repetir a prova e regressões afetadas e renovar a decisão. Suspender o piloto se esses critérios deixarem de valer.

Permanecem riscos de indisponibilidade da réplica única, perda de aviso entre commit e SSE, perda de rascunho ou intenção ao destruir armazenamento local, disputa por recursos globais, variação de JIT e latência, incompatibilidades físicas e perda de escritas posteriores ao backup lógico. Na dúvida sobre cobrança, interromper a repetição e chamar o responsável para confrontar pagamento, comanda e turno. Sem rede, interromper confirmações até reconciliar. Ficam em aberto a reprodução das medições no ambiente alvo, os limites aceitos pela operação e eventuais defeitos reproduzidos. Esta especificação não libera o piloto.

~~~~~

## docs/slices/CD-010-homologacao.md

SHA-256 C99507AB48DBBB9CC96506C66240AEB1A4E38DEDD96FECD6366160F74D86806B

~~~~~
# CD-010 — Homologação local do v1

**No-Go para piloto.** Execução local em 30/12/2026, base Git 0ad5733 com alterações locais. Intel Core i7-13620H, Windows, PowerShell 7.7, Java 21, Node 24.18, Docker Desktop 29.6.2, PostgreSQL 17 Alpine com pg_dump 17.11, Chromium Playwright. Dados sintéticos, UUIDs aleatórios, duas lojas alpha e beta, fuso America/Manaus, relógio PostgreSQL e tempos monotônicos. Os ensaios compartilharam recursos físicos com outras suítes. Não extrapolar as latências para a loja.

## Fichas de defeito

| Ficha | Reprodução e esperado | Observado na base | Causa e correção | Repetição e risco |
|---|---|---|---|---|
| CD10-D1 | scripts/probe.mjs inicia PORT 8282 e espera a sonda saudável | HTTP 200 na porta publicada, Docker ainda em starting | O bash sondava sempre 8180. Ler PORT com fallback 8180 no Dockerfile | healthy em 8282. A plataforma ainda precisa rotear a porta correta |
| CD10-D2 | Abrir stream por ticket, ler heartbeat e executar docker stop --time 45. Saída antes de 30 s | 33.153 ms | A remoção em PreDestroy vem depois da espera por requisições async. Drenar em ContextClosedEvent e impedir ativação de reserva durante a drenagem | 1.989 ms na primeira repetição e 1.624 ms na seguinte. O aviso em trânsito pode se perder. Reconciliar por REST |
| CD10-D3 | Pausar o contêiner do PG17. Exigir 503 antes do timeout de 4 s e leitura autenticada após retorno | 5.593 ms incluindo unpause. A primeira repetição mediu 4.058 ms também incluindo unpause. Esses números são limites superiores, sem atribuir o total à API | A aquisição limitada não limitava select 1 em conexão emprestada. Usar isValid(1) e validation-timeout de 1 s no pool. Cronometrar somente até a resposta HTTP | 503 em 3.094 ms e leitura autenticada após retorno. Validar descarte de conexões em rede lenta no plano real |

A primeira execução do laboratório falhou por APP_ORIGIN ausente no orquestrador. O ensaio passou a usar a origem local do Compose. A remoção das duas variáveis do processo npm exigiu trocar compose exec/restart por docker exec/restart nos IDs do projeto efêmero. Os segredos voltam ao processo pai para o teardown.

## Execuções locais

- Maven Wrapper clean verify terminou com 171 testes, zero falhas e um opt-in de volume. A rodada adicional de HomologationTest e EventRegistryTest após ampliar as disputas e cotas passou em 11/11. O ReportingLoadTest separado com reports.load=true passou em 853,3 s.
- O ranking anual com size=100 mediu 32.897 ms na página inicial (3 consultas) e 14.139 ms no OFFSET 50.000 (2 consultas). Inclui EXPLAIN ANALYZE e execução da rota MockMvc sob contenção. Não equivale à latência de uma requisição isolada. Os tetos de SELECTs passaram. A série fria e dez aquecidas e o orçamento HTTP em staging continuam pendentes.
- Frontend com lint, tipos e build aprovados. Vitest passou em 124/124, incluindo dois ciclos de contingência a cada 5 s e parada após desmontagem.
- A regressão Playwright inicialmente excedeu 90 s esperando SSE após reinício sob carga. Separada a espera do HTTP 200 (até 180 s) da reconexão. A repetição passou em 9,0 min incluindo setup, teclado e impressão simulada. O teste integrado inicial chegou aos sinais e falhou esperando o outro dispositivo reconectar em 15 s, abaixo do recuo máximo do cliente. A repetição com até 45 s por estação passou em 7,1 min, TERM 3.610 ms e KILL 983 ms.

### Concorrência e caixa

| Prova | Resultado observado |
|---|---|
| Três rodadas simultâneas | Por loja e rodada, 12 comandas, 24 avanços, 12 pagamentos e seis resumos. Sobreposição comum de 1.885, 1.283 e 1.218 ms. Saldo por rodada de R$ 72,00 por loja. Delta de deadlocks zero |
| Abertura e duas transferências | Ordem direta e inversa observadas via pg_blocking_pids. Barreiras de 416 e 401 ms, uma ocupação e conservação da origem perdedora |
| Fechamento e pagamento | Barreiras de 1.814 e 348 ms. SHIFT_CLOSED ou RECONCILIATION_CHANGED conforme o vencedor. Quatro linhas para o único turno fechado |
| Produção e ajustes | AdjustmentTest cobre solicitação versus avanço, entrega, decisão e pagamento. RegisterTest cobre movimento versus fechamento, configurações e lote. A cobertura existente de cada ordem deve ser distinguida da prova específica de progresso bilateral |
| Progresso bilateral | Raiz retida em A e depois em B. Outra raiz na mesma loja aceita envio e a outra loja conclui envio, preparo e pagamento antes da soltura |
| Espera superior a 7 s | 503, sem lote ou chave persistidos. Repetição autorizada e replay geraram um lote |
| Cotas | Limites reduzidos e padrão de tickets 8/256/4096 e streams 6/64/256, rejeição 429 em +1, recuperação por revogação e testes de expiração. Fila, bytes e writers ainda não medidos em saturação conjunta |

O corte dedicado usa o banco como barreira. scripts/cut.mjs passou nas duas lojas às 14:27 em Manaus, com 29/12/2026, 30/12/2026 e WEEK nos cinco relatórios. A suíte determinística cobre dezembro/janeiro. O diário do cenário completo espera R$ 67,00 e R$ 85,80 de vendas, R$ 97,00 e R$ 55,80 aplicados, produtos líquidos de R$ 145,00 e diferença em dinheiro de −R$ 0,80. O depósito de R$ 20,00 e a retirada de R$ 15,00 pertencem a dias distintos no ensaio de corte.

### Perda de resposta

Cada célula corresponde ao POST real via BFF. O teste segura a resposta em memória, verifica a reserva por conexão independente e interrompe a entrega. A barreira de rollback usa SHARE em audit_event somente no volume descartável. A repetição usa o mesmo corpo, alvo e chave.

| Operação | Imediata | Recarga | Rollback |
|---|---|---|---|
| SEND_BATCH | OK | OK | OK |
| TRANSFER_TABLE | OK | OK | OK |
| REQUEST_CANCELLATION | OK | OK | OK |
| DECIDE_CANCELLATION | OK | OK | OK |
| CONFIRM_PAYMENT | OK | OK | OK |
| OPEN_SHIFT | OK | OK | OK |
| REGISTER_MOVEMENT DEPOSIT | OK | OK | OK |
| REGISTER_MOVEMENT WITHDRAWAL | OK | OK | OK |
| CLOSE_SHIFT | OK | OK | OK |

A primeira matriz usou fetch na aba. Na versão final, a fixture prepara uma intenção pendente válida no sessionStorage da estação. Os dois envios seguintes usam o botão Verificar da aplicação com a mesma chave. A criação inicial dessa intenção pelos formulários só tem prova parcial na regressão. A repetição passou em 4,9 min com TERM em 4.912 ms e KILL em 636 ms. O teste de rede corta apenas SSE, passa por offline e suprime heartbeats e mudanças no EventSource após o primeiro heartbeat. Essa última prova simula silêncio no consumidor JS. Não mede buffering de um proxy real. O rascunho fica na mesma aba durante os sinais.

### Interrupção do processo e do banco

Em scripts/interruption.mjs a primeira tentativa expirou ao consultar o endereço anterior ao reinício. O Docker publicava a porta do contêiner em uma porta livre no host. A API estava saudável no Docker. O teste passou a resolver o endereço a cada partida. Com dois streams abertos, o SIGKILL após commit voltou a 200 em 15.494 ms. Com a escrita de auditoria bloqueada e pg_blocking_pids observado, voltou em 14.289 ms. O pagamento anterior permaneceu único. Não houve reserva nem comanda parcial do novo pedido e o replay autorizado manteve um efeito. A parada do banco resultou em 503 e a primeira prontidão após docker start levou 181 ms. As duas lojas concluíram o turno. Esses tempos começam após o comando de partida. O teste com escrita bloqueada é separado da prova de rascunho em navegador.

Antes do empacotamento, a consulta Docker retornou zero contêiner, rede e volume com os prefixos dos projetos descartáveis. git diff --name-only não listou migrations. O diretório contém somente V1–V8. O inventário da CI usa SHA-256 dos blobs Git da base. Na cópia Windows, V2 e V6 têm finais de linha mistos e foram mantidos sem edição.

## Recuperação

Primeira rodada completa em UTC. RPO é o intervalo entre o início da captura e o incidente. RTO inclui provisionamento, recusa de um byte adulterado, restore, comparação, API, autenticação e continuação até fechamento. O tempo de captura inclui a referência consistente e pg_dump. Uma amostra por modo não permite estimar p95.

| Modo | T0 / T1 / T2 (UTC) | Bytes | Captura | RPO | RTO | Perda |
|---|---|---:|---:|---:|---:|---|
| Operação | 18:10:18.084 / 18:10:41.639 / 18:11:40.589 | 152455 | 23,541 s | 23,557 s | 58,951 s | Um suprimento de R$ 1,00 |
| Parada | 18:15:26.247 / 18:15:52.177 / 18:18:45.088 | 152610 | 25,906 s | 25,930 s | 172,914 s | Nenhuma escrita |

As duas primeiras tentativas divergiram na comparação do catálogo. A reprodução sem dados isolou o CHECK ck_option_kind. O PG17 redistribui casts sobre literais de arrays na restauração. Reinterpretar os CHECKs em tabelas temporárias nas duas pontas eliminou a diferença de representação nas 512 linhas do controle vazio. Os nomes, flags e definições dos dois CHECKs de pagamento também são verificados diretamente.

Flyway progressivo 4 → 7 → 8. Pagamentos e terminais legados preservados. Conferência das quatro constraints NOT VALID, controles negativos por SQLSTATE, constraint e função, rollback das sondas, restauração em instância template0, API sem ADMIN, novo segredo, recusa dos tokens anteriores de ADMIN e seis contas por loja, novo login, replay do PIX de R$ 30,00 sem nova reserva, auditoria ou parcela. Conferência de cinco relatórios pela API. O manifesto precisa de custódia independente. Os modos nativo e gerenciado e o transporte cifrado de produção precisam de validação no ambiente contratado.

### Repetição com comparação em fluxo

A versão final ordena por chave primária, verifica contagens por tenant, colunas, CHECKs reinterpretados, índices, funções, triggers, proprietários de tabelas e sequências e calcula SHA-256 incremental. Os controles SQL são revertidos e a comparação é refeita. As perdas são calculadas pela diferença da quantidade e do valor de movimentos. Depois da decisão pendente, a comanda sem consumo é encerrada explicitamente.

| Modo | T0 / T1 / T2 (UTC) | Bytes | Captura | RPO | RTO | Perda |
|---|---|---:|---:|---:|---:|---|
| Operação | 18:25:32.421 / 18:25:51.016 / 18:27:42.929 | 152462 | 18,203 s | 18,595 s | 111,914 s | 1 movimento de R$ 1,00 |
| Parada | 18:30:48.227 / 18:31:01.519 / 18:32:19.433 | 152429 | 13,016 s | 13,293 s | 77,914 s | Zero |

O relógio T0 é coletado antes de enviar o comando de exportação, portanto inclui o trânsito até o servidor. A parada planejada tem RPO temporal positivo e perda efetiva zero. O primeiro pagamento das duas lojas já estava recuperável. A coleta local inclui a cópia em disco, sem simular obtenção remota.

## Sigilo e decisão

A última repetição de probe.mjs confirmou UID 10001, sonda saudável, pausa com 503 em 3.109 ms, TERM em 2.960 ms e zero marcador proibido no stdout da API. O teste Spring não detectou os marcadores de observação, sessão e segredo no cenário de timeout e repetição. A prova não cobre todos os coletores externos. Nenhum dump, HAR, token ou log bruto acompanha a revisão.

| Responsável | Evidência ainda necessária para Go |
|---|---|
| Engenharia | Candidato imutável em CI, teste de borda e TLS, visibilidade e expurgo em todos os logs, SSE por mais de 30 min, cliente lento sob pressão, conexões e memória, drenagem com escrita em voo no SIGTERM, prazos do BFF, carga anual no plano alvo e medição sem instrumentação |
| Operadores e gestor | Android, iOS, tablet, ruído, Wi-Fi/4G, acessibilidade, bobina real 80 mm e A4, conferência do caixa, aprovação dos limites de perda e tempo de retorno |
| Engenharia e gestor | Definir custodiante, retenção, cópia externa, periodicidade, RPO/RTO toleráveis e assinar o checklist do §7. Sem valores presumidos |

O relatório não autoriza produção ou piloto.

~~~~~

## docs/ARCHITECTURE.md

SHA-256 1B2C06BFB98FF7E12279F200C1D7390DB350496861263C33A067B1882D7C58FE

~~~~~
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

### Recuperação e encerramento do CD-010

A API em réplica única drena streams no fechamento do contexto, antes da espera do servidor HTTP. A reserva de stream anterior à drenagem não autoriza um novo AsyncContext durante a parada. Encerrar o processo perde avisos transitórios. A reconciliação REST continua obrigatória. A sonda usa PORT (8180 por padrão), readiness e validação JDBC com limite de um segundo após a aquisição. A validação do pool também tem limite de um segundo. Conexões lentas podem ser descartadas durante degradação da rede.

O backup lógico do PostgreSQL 17 captura a visão MVCC, incluindo histórico Flyway, autoria e reservas idempotentes. A comparação ordenada custa ordenação por tabela e leitura integral. Monitorar retenção de versões, temporários e disco. O intervalo desde a última cópia determina a exposição a perda. Antes de reabrir após restauração, rotacionar JWT_SECRET e conciliar pagamentos com a loja. Ver [procedimento](slices/CD-010.md) e [evidências](slices/CD-010-homologacao.md).

~~~~~

## .github/workflows/ci.yml

SHA-256 7A9FAE1768AB2346D1733799376EB44F922317818B7EACF1CD8B27B6D80C5294

~~~~~
name: CD-010
on: [push, pull_request]
permissions:
  contents: read

jobs:
  backend-verify:
    runs-on: ubuntu-latest
    timeout-minutes: 40
    env:
      COMPOSE_PROJECT_NAME: cd10-backend-verify-${{ github.run_id }}-${{ github.run_attempt }}
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
          cache: maven
      - working-directory: comanda-digital-backend
        run: |
          sha256sum -c ../scripts/migrations.sha256
          test "$(find src/main/resources/db/migration -type f | wc -l)" = 8
          sh mvnw -B -Dreports.load=true clean verify
  frontend-checks:
    runs-on: ubuntu-latest
    timeout-minutes: 20
    env:
      COMPOSE_PROJECT_NAME: cd10-frontend-checks-${{ github.run_id }}-${{ github.run_attempt }}
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '24'
          cache: npm
          cache-dependency-path: comanda-digital-frontend/package-lock.json
      - working-directory: comanda-digital-frontend
        run: |
          npm ci
          npm run lint
          npm run typecheck
          npm test
          npm run build
  e2e-regression:
    runs-on: ubuntu-latest
    timeout-minutes: 35
    env:
      COMPOSE_PROJECT_NAME: cd10-e2e-regression-${{ github.run_id }}-${{ github.run_attempt }}
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '24'
          cache: npm
          cache-dependency-path: comanda-digital-frontend/package-lock.json
      - working-directory: comanda-digital-frontend
        run: |
          npm ci
          npm run build
          npx playwright install --with-deps chromium --only-shell
      - shell: pwsh
        run: ./testar-e2e.ps1
  homologation-e2e:
    runs-on: ubuntu-latest
    timeout-minutes: 35
    env:
      COMPOSE_PROJECT_NAME: cd10-homologation-e2e-${{ github.run_id }}-${{ github.run_attempt }}
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '24'
          cache: npm
          cache-dependency-path: comanda-digital-frontend/package-lock.json
      - working-directory: comanda-digital-frontend
        run: |
          npm ci
          npm run build
          npx playwright install --with-deps chromium --only-shell
      - shell: pwsh
        run: ./testar-e2e.ps1 -Homologacao
      - run: node scripts/probe.mjs
      - run: node scripts/cut.mjs
      - run: node scripts/interruption.mjs
  dr-backup-restore:
    runs-on: ubuntu-latest
    timeout-minutes: 35
    env:
      COMPOSE_PROJECT_NAME: cd10-dr-backup-restore-${{ github.run_id }}-${{ github.run_attempt }}
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '24'
          cache: npm
          cache-dependency-path: comanda-digital-frontend/package-lock.json
      - shell: pwsh
        run: ./scripts/testar-dr.ps1

~~~~~

## docker-compose.yml

SHA-256 66A8FE623C32B7DF7F59486F163BD85E6C9C0EAAF952FF2249BD5908114F63FF

~~~~~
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
      APP_ORIGIN: ${APP_ORIGIN:-http://localhost:3100}
      DB_URL: jdbc:postgresql://db:5432/comanda
      DB_USER: comanda
      DB_PASSWORD: ${DB_PASSWORD:?Defina DB_PASSWORD}
      JWT_SECRET: ${JWT_SECRET:?Defina JWT_SECRET}
      JWT_TTL_HOURS: ${JWT_TTL_HOURS:-12}
      ADMIN_EMAIL: ${ADMIN_EMAIL:-}
      ADMIN_PASSWORD: ${ADMIN_PASSWORD:-}
volumes:
  data:

~~~~~

## iniciar.ps1

SHA-256 AD6E82AB83F137DFCB0A3EFFF8054E30189291F2B033519DF89A06F0C09D44EE

~~~~~
#Requires -Version 5.1
param([switch]$SomenteBackend, [switch]$Reinstalar)
$ErrorActionPreference = 'Stop'
$previous = @{}
$apiPort = if ($env:CD_API_PORT) { [int]$env:CD_API_PORT } else { 8180 }
Push-Location $PSScriptRoot
try {
    $previous['APP_ORIGIN'] = $env:APP_ORIGIN
    $previous['PUBLIC_API_URL'] = $env:PUBLIC_API_URL
    $env:PUBLIC_API_URL = $null
    $env:APP_ORIGIN = if ($SomenteBackend -and $env:CD_WEB_PORT) { "http://localhost:$env:CD_WEB_PORT" } else { 'http://localhost:3100' }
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
        foreach ($key in 'DB_PASSWORD','ADMIN_PASSWORD','ADMIN_EMAIL','JWT_SECRET','API_URL') {
            $previous[$key] = [Environment]::GetEnvironmentVariable($key)
            [Environment]::SetEnvironmentVariable($key, $null)
        }
        $env:API_URL = "http://127.0.0.1:$apiPort"
        if ($Reinstalar -or !(Test-Path -LiteralPath node_modules -PathType Container)) {
            npm.cmd ci
            if ($LASTEXITCODE) { throw 'Falha ao instalar dependencias do frontend.' }
        }
        Write-Host 'Acesse http://localhost:3100/login'
        npm.cmd run dev
        if ($LASTEXITCODE) { throw 'Falha no Next.js. Confira a porta 3100 e a versao do Node.js.' }
    }
} finally {
    foreach ($key in $previous.Keys) {
        if ($null -eq $previous[$key]) { Remove-Item -LiteralPath "Env:$key" -ErrorAction SilentlyContinue }
        else { [Environment]::SetEnvironmentVariable($key, $previous[$key]) }
    }
    Pop-Location
}

~~~~~

## comanda-digital-backend/Dockerfile

SHA-256 2E65B68C44B33B8B38983722CF91683FE3E6A5CD0D6745FCF2FBCA241ED51E0C

~~~~~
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
  CMD ["bash","-ec","exec 3<>/dev/tcp/127.0.0.1/${PORT:-8180}; printf 'GET /health HTTP/1.0\\r\\nHost: localhost\\r\\n\\r\\n' >&3; read -r protocol status rest <&3; test \"$status\" = 200"]
ENTRYPOINT ["java","-jar","api.jar"]

~~~~~

## comanda-digital-backend/src/main/resources/application.properties

SHA-256 EB1D81FD01954DC29B6F869549DACC0B61C0208346C57DC6345AA13B0C90DC50

~~~~~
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
spring.datasource.hikari.validation-timeout=1000

~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/Health.java

SHA-256 C2928A0043FCF13F33F7DC0B83011572111175C902603F0D0CD0462B79791D29

~~~~~
package br.com.comanda.shared;

import org.springframework.boot.availability.ApplicationAvailability;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.http.ResponseEntity;
import javax.sql.DataSource;
import java.sql.SQLException;
import org.springframework.web.bind.annotation.*;

@RestController
record Health(ApplicationAvailability availability, DataSource source) {
    @GetMapping("/health")
    ResponseEntity<Void> health() {
        if (availability.getReadinessState() != ReadinessState.ACCEPTING_TRAFFIC) {
            return ResponseEntity.status(503).build();
        }
        try (var connection=source.getConnection()) {
            if (connection.isValid(1)) return ResponseEntity.ok().build();
        } catch (SQLException unavailable) {
            // A sonda não deve expor detalhes do banco.
        }
        return ResponseEntity.status(503).build();
    }
}

~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/EventRegistry.java

SHA-256 0D104EBEF998D84A71AF9F00F0ACE8BD169A65C7FE60577DB34CD498A696AAEF

~~~~~
package br.com.comanda.shared;

import jakarta.annotation.PreDestroy;
import jakarta.servlet.http.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import org.springframework.core.env.Environment;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.*;
import org.springframework.transaction.support.*;
import tools.jackson.databind.ObjectMapper;

@Component
public class EventRegistry {
    public record Access(UUID tenant, UUID actor, String role, long version, Instant expiry, Set<Signal.Channel> channels) {}
    public record AccountCut(UUID actor, long version) {}
    record TenantCut(UUID tenant, long generation) {}
    public record Ticket(String ticket, Instant expiresAt) {
        @Override public String toString() { return "Ticket"; }
    }
    public record Reservation(Access access, Instant deadline, long generation) {}

    private static class Index {
        final Map<UUID,Set<Reservation>> tenants=new HashMap<>(), accounts=new HashMap<>();
        final int accountLimit, tenantLimit, totalLimit;
        int size;

        Index(int account, int tenant, int total) {
            accountLimit=account;
            tenantLimit=tenant;
            totalLimit=total;
        }

        void add(Reservation entry) {
            var user=entry.access;
            if (size>=totalLimit || tenants.getOrDefault(user.tenant,Set.of()).size()>=tenantLimit ||
                    accounts.getOrDefault(user.actor,Set.of()).size()>=accountLimit)
                throw new ApiFailure(429,"EVENT_LIMIT_REACHED","Limite de conexões ou tickets atingido.");
            tenants.computeIfAbsent(user.tenant,k->new HashSet<>()).add(entry);
            accounts.computeIfAbsent(user.actor,k->new HashSet<>()).add(entry);
            size++;
        }

        void remove(Reservation entry) {
            var group=accounts.get(entry.access.actor);
            if (group==null || !group.remove(entry)) return;
            if (group.isEmpty()) accounts.remove(entry.access.actor);
            group=tenants.get(entry.access.tenant);
            group.remove(entry);
            if (group.isEmpty()) tenants.remove(entry.access.tenant);
            size--;
        }
    }

    private final Clock time;
    private final SecureRandom random=new SecureRandom();
    private final Index tickets, streams;
    private final Map<String,Reservation> hashes=new HashMap<>();
    private final Map<Reservation,String> keys=new HashMap<>();
    private final Map<Reservation,EventStream> active=new HashMap<>();
    private final ScheduledThreadPoolExecutor clock=new ScheduledThreadPoolExecutor(2);
    private final ExecutorService writers;
    private final int frames, bytes;
    private final ObjectMapper mapper;
    private final ApplicationEventPublisher events;
    private long generation;
    private boolean draining;

    static int limit(Environment env,String key,int value) {
        int n=env.getProperty("events."+key,Integer.class,value);
        if (n<1) throw new IllegalArgumentException(key);
        return n;
    }

    @org.springframework.beans.factory.annotation.Autowired
    EventRegistry(ObjectMapper mapper, ApplicationEventPublisher events,Environment env) {
        this(mapper,events,env,Clock.systemUTC());
    }

    EventRegistry(ObjectMapper mapper, ApplicationEventPublisher events,Environment env, Clock time) {
        this.time=time;
        this.mapper=mapper;
        this.events=events;
        tickets=new Index(limit(env,"tickets.account",8),limit(env,"tickets.tenant",256),limit(env,"tickets.total",4096));
        streams=new Index(limit(env,"streams.account",6),limit(env,"streams.tenant",64),limit(env,"streams.total",256));
        frames=limit(env,"frames",16);
        bytes=limit(env,"bytes",8192);
        int threads=limit(env,"writers",32);
        writers=new ThreadPoolExecutor(threads,threads,30,TimeUnit.SECONDS,new ArrayBlockingQueue<>(streams.totalLimit));
        clock.setRemoveOnCancelPolicy(true);
        clock.scheduleWithFixedDelay(this::clean,5,5,TimeUnit.SECONDS);
    }

    private static String digest(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.US_ASCII)));
        } catch (NoSuchAlgorithmException impossible) { throw new IllegalStateException(); }
    }

    synchronized void clean() {
        var now=time.instant();
        keys.keySet().stream().filter(e->!now.isBefore(e.deadline)).toList().forEach(this::remove);
    }

    private void compensate(Reservation entry) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCompletion(int status) {
                if (status!=STATUS_COMMITTED) remove(entry);
            }
        });
    }

    public synchronized Ticket issue(Access access) {
        var now=time.instant();
        if (!now.isBefore(access.expiry)) throw ApiFailure.revoked();
        var entry=new Reservation(access,Collections.min(List.of(access.expiry,now.plusSeconds(30))),++generation);
        byte[] value=new byte[32];
        String token, key;
        do {
            random.nextBytes(value);
            token=Base64.getUrlEncoder().withoutPadding().encodeToString(value);
            key=digest(token);
        } while (hashes.containsKey(key));
        tickets.add(entry);
        keys.put(entry,key);
        hashes.put(key,entry);
        compensate(entry);
        return new Ticket(token,entry.deadline);
    }

    public synchronized Reservation consume(String token) {
        if (token==null || !token.matches("[A-Za-z0-9_-]{43}")) throw ApiFailure.revoked();
        var entry=hashes.get(digest(token));
        if (entry==null) throw ApiFailure.revoked();
        remove(entry);
        if (!time.instant().isBefore(entry.deadline)) throw ApiFailure.revoked();
        return entry;
    }

    public synchronized void reserve(Reservation entry) {
        if (!time.instant().isBefore(entry.deadline)) throw ApiFailure.revoked();
        streams.add(entry);
        compensate(entry);
    }

    public synchronized void activate(Reservation entry, HttpServletRequest request, HttpServletResponse response) {
        if (draining || !streams.accounts.getOrDefault(entry.access.actor,Set.of()).contains(entry) ||
                !time.instant().isBefore(entry.deadline)) {
            remove(entry);
            throw ApiFailure.revoked();
        }
        var stream=new EventStream(clock,writers,frames,time,entry.access.expiry,()->remove(entry));
        active.put(entry,stream);
        try { stream.start(request,response); }
        catch (Exception failure) {
            boolean committed=response.isCommitted();
            remove(entry);
            if (!committed) {
                request.removeAttribute("admittedStream");
                response.setContentType("application/json");
                throw new ApiFailure(503,"UNAVAILABLE","Serviço indisponível. Tente novamente.");
            }
        }
    }

    private synchronized void remove(Reservation entry) {
        var key=keys.remove(entry);
        if (key!=null) {
            hashes.remove(key);
            tickets.remove(entry);
        } else {
            streams.remove(entry);
            var stream=active.remove(entry);
            if (stream!=null) stream.close();
        }
    }

    public synchronized void revokeTenantAfterCommit(UUID tenant) {
        events.publishEvent(new TenantCut(tenant,generation));
    }

    @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT)
    public synchronized void revoke(AccountCut cut) {
        for (var index:List.of(tickets,streams))
            List.copyOf(index.accounts.getOrDefault(cut.actor,Set.of())).stream()
                    .filter(e->e.access.version<cut.version).forEach(this::remove);
    }

    @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT)
    public synchronized void revoke(TenantCut cut) {
        for (var index:List.of(tickets,streams))
            List.copyOf(index.tenants.getOrDefault(cut.tenant,Set.of())).stream()
                    .filter(e->e.generation<=cut.generation).forEach(this::remove);
    }

    @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT)
    public void deliver(Signal signal) {
        List<EventStream> targets;
        synchronized (this) {
            targets=streams.tenants.getOrDefault(signal.tenant(),Set.of()).stream()
                    .filter(e->!Collections.disjoint(e.access.channels,signal.channels()))
                    .map(active::get).filter(Objects::nonNull).toList();
        }
        if (targets.isEmpty()) return;
        byte[] frame;
        try {
            frame=("event: change\ndata: "+mapper.writeValueAsString(signal.change())+"\n\n").getBytes(StandardCharsets.UTF_8);
            if (frame.length>bytes) throw new IllegalStateException();
        } catch (RuntimeException failure) {
            targets.forEach(EventStream::stop);
            return;
        }
        for (var target:targets) {
            try { target.offer(frame); }
            catch (RuntimeException failure) { target.stop(); }
        }
    }

    @org.springframework.context.event.EventListener(org.springframework.context.event.ContextClosedEvent.class)
    synchronized void drain() {
        draining=true;
        List.copyOf(active.keySet()).forEach(this::remove);
    }

    @PreDestroy synchronized void shutdown() {
        List.copyOf(active.keySet()).forEach(this::remove);
        writers.shutdownNow();
        clock.shutdown();
    }
}

~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/EventStream.java

SHA-256 EC6E4B18BF9255BAD6ED6424BC79E7F2F29A9FE62A935127E12D35A4012E6E6B

~~~~~
package br.com.comanda.shared;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.concurrent.*;

final class EventStream implements WriteListener, AsyncListener {
    private static final byte[] HEARTBEAT="event: heartbeat\ndata: {}\n\n".getBytes(StandardCharsets.UTF_8);
    private final ScheduledExecutorService clock;
    private final Executor writers;
    private final ArrayBlockingQueue<byte[]> queue;
    private final Clock time;
    private final Instant expiry;
    private final Runnable unregister;
    private AsyncContext context;
    private ServletOutputStream output;
    private ScheduledFuture<?> heartbeat, deadline, stalled;
    private boolean closed, ready, writing;

    EventStream(ScheduledExecutorService clock, Executor writers, int frames, Clock time, Instant expiry, Runnable unregister) {
        this.clock=clock;
        this.writers=writers;
        queue=new ArrayBlockingQueue<>(frames);
        this.time=time;
        this.expiry=expiry;
        this.unregister=unregister;
    }

    void start(HttpServletRequest request,HttpServletResponse response) throws IOException {
        response.setContentType("text/event-stream");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("X-Accel-Buffering","no");
        request.setAttribute("admittedStream",true);
        context=request.startAsync();
        context.setTimeout(1800000);
        context.addListener(this);
        output=context.getResponse().getOutputStream();
        queue.add(HEARTBEAT);
        heartbeat=clock.scheduleAtFixedRate(()->offer(HEARTBEAT),15,15,TimeUnit.SECONDS);
        deadline=clock.schedule(this::stop,Duration.between(time.instant(),expiry).toNanos(),TimeUnit.NANOSECONDS);
        output.setWriteListener(this);
    }

    void offer(byte[] frame) {
        synchronized (this) {
            if (closed) return;
            if (queue.offer(frame)) {
                schedule();
                return;
            }
        }
        stop();
    }

    private void schedule() {
        if (writing || !ready || closed || queue.isEmpty()) return;
        writing=true;
        try { writers.execute(this::drain); }
        catch (RejectedExecutionException rejected) { clock.execute(this::stop); }
    }

    @Override public synchronized void onWritePossible() {
        if (stalled!=null) stalled.cancel(false);
        ready=true;
        schedule();
    }

    private void drain() {
        try {
            while (true) {
                synchronized (this) {
                    if (closed) return;
                    if (!time.instant().isBefore(expiry)) break;
                    // Verificar também depois do último flush, mesmo sem próximo quadro.
                    if (!output.isReady()) {
                        ready=writing=false;
                        stalled=clock.schedule(this::stop,5,TimeUnit.SECONDS);
                        return;
                    }
                    var frame=queue.poll();
                    if (frame==null) {
                        writing=false;
                        return;
                    }
                    output.write(frame);
                    output.flush();
                }
            }
        } catch (IOException | RuntimeException disconnected) {
            // Nunca registrar a URL da requisição.
        }
        stop();
    }

    void stop() { unregister.run(); }

    synchronized void close() {
        closed=true;
        queue.clear();
        if (heartbeat!=null) heartbeat.cancel(false);
        if (deadline!=null) deadline.cancel(false);
        if (stalled!=null) stalled.cancel(false);
        if (context!=null) clock.execute(()->{
            try { context.complete(); } catch (IllegalStateException alreadyComplete) { }
        });
    }

    @Override public void onError(Throwable failure) { stop(); }
    private void abort(AsyncEvent event) {
        stop();
        try { event.getAsyncContext().complete(); } catch (IllegalStateException alreadyComplete) { }
    }

    @Override public void onError(AsyncEvent event) { abort(event); }
    @Override public void onTimeout(AsyncEvent event) { abort(event); }
    @Override public void onComplete(AsyncEvent event) { stop(); }
    @Override public void onStartAsync(AsyncEvent event) {}
}

~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/OrderingFixture.java

SHA-256 C165DCABDF58D4AEE8C1F00BB9E88ACA865BA962971E6DC071889D05A15B203A

~~~~~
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
        if (!seedShift()) return;
        sql.update("""
                insert into cash_register_shift(id,tenant_id,opened_by,opened_at,opening_float,operational_date)
                values(?,?,?,clock_timestamp(),100,current_date)
                """,shift,a,managerId);
    }

    boolean seedShift() { return true; }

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

~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/HomologationTest.java

SHA-256 CEFFC266AD8646C8973049415670512259284BD792C95137B3AFBF9107EABB9B

~~~~~
package br.com.comanda.identity;

import java.util.*;
import java.util.concurrent.*;
import java.time.*;
import java.time.temporal.IsoFields;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.system.CapturedOutput;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(180)
class HomologationTest extends OrderingFixture {
    @Override boolean seedShift() { return false; }

    record Store(UUID tenant,String first,String second,String cook,String till,String supervisor,
                 UUID register,String product,List<String> tables) {}

    Store prepare(UUID tenant,String admin) throws Exception {
        String category=call("POST",CAT,admin,Map.of("name","Bebidas"),201).get("id").asString();
        String product=call("POST",PRODUCT,admin,product(category,"6.00"),201).get("id").asString();
        List<String> tables=new ArrayList<>();
        for(int i=1;i<=12;i++) tables.add(call("POST",TABLE,admin,Map.of("label","T"+i,"capacity",4),201).get("id").asString());
        String till=token(account(tenant,"CASHIER"));
        UUID register=UUID.fromString(send(till,"/cash-register/shifts",
                Map.of("openingFloat","100.00"),201).get("shiftId").asString());
        return new Store(tenant,token(account(tenant,"WAITER")),token(account(tenant,"WAITER")),
                token(account(tenant,"KITCHEN")),till,token(account(tenant,"MANAGER")),register,product,tables);
    }

    String root(Store s,int i) throws Exception {
        return ROOT+"/"+send(i%2==0?s.first:s.second,ROOT,i<10?
                Map.of("serviceType","TABLE","tableId",s.tables.get(i)):COUNTER,201).get("orderId").asString();
    }

    Object drink(Store s) { return Map.of("version",0,"items",List.of(line(s.product,"6.00",1))); }
    void cycle(Store s,String order,String actor) throws Exception {
        String item=send(actor,order+"/batches",drink(s),201).at("/itemIds/0").asString();
        send(s.cook,advance(item),stage(0),200);
        send(s.cook,advance(item),stage(1),200);
        var charge=installment(1,"PIX","6.00");
        charge.put("shiftId",s.register);
        send(s.till,order+"/payments",charge,201);
    }

    long deadlocks() {
        return sql.queryForObject("select deadlocks from pg_stat_database where datname=current_database()",Long.class);
    }

    @Test void overlappingStores() throws Exception {
        long before=deadlocks();
        var stores=List.of(prepare(a,owner),prepare(b,other));
        try(var pool=Executors.newVirtualThreadPerTaskExecutor()) {
            for(int round=1;round<=3;round++) {
                var barrier=new CyclicBarrier(6);
                var tasks=new ArrayList<Future<long[]>>();
                for(var s:stores) for(int role=0;role<3;role++) {
                    int lane=role;
                    tasks.add(pool.submit(()->{
                        barrier.await(10,TimeUnit.SECONDS);
                        long start=System.nanoTime();
                        for(int i=0;i<6;i++) {
                            if(lane==2) call("GET","/reports/summary",s.supervisor,null,200);
                            else cycle(s,root(s,2*i+lane),lane==0?s.first:s.second);
                        }
                        return new long[]{start,System.nanoTime()};
                    }));
                }
                long latest=0,earliest=Long.MAX_VALUE;
                for(var f:tasks) {
                    var interval=f.get(60,TimeUnit.SECONDS);
                    latest=Math.max(latest,interval[0]);
                    earliest=Math.min(earliest,interval[1]);
                }
                assertTrue(earliest>latest);
                for(var s:stores) assertEquals(round*7200,sql.queryForObject(
                        "select sum(applied_amount)*100 from payment where tenant_id=?",Integer.class,s.tenant));
                System.out.printf("round=%d overlap_ms=%d per_store=12 orders,24 advances,12 payments,6 reports%n",round,(earliest-latest)/1000000);
            }
            for(var s:stores) {
                var peer=stores.get(s==stores.getFirst()?1:0);
                String held=root(s,10),local=root(s,11),remote=root(peer,10);
                call("GET",held,peer.supervisor,null,404);
                try(var c=dataSource.getConnection()) {
                    c.setAutoCommit(false);
                    try(var q=c.prepareStatement("select id from customer_order where id=? for update")) {
                        q.setObject(1,id(held));
                        assertTrue(q.executeQuery().next());
                        var blocked=pool.submit(()->send(s.first,held+"/batches",drink(s),201));
                        waiting(1);
                        send(s.second,local+"/batches",drink(s),201);
                        cycle(peer,remote,peer.first);
                        assertFalse(blocked.isDone());
                        c.rollback();
                        blocked.get(10,TimeUnit.SECONDS);
                    }
                }
            }
        }
        assertEquals(before,deadlocks());
    }

    @Test void competingDestinations() throws Exception {
        long baseline=deadlocks();
        var s=prepare(a,owner);
        for(int round=0;round<2;round++) {
            int offset=3*round;
            String first=root(s,offset),second=root(s,offset+1);
            String destination=s.tables.get(offset+2);
            var one=Map.of("version",0,"fromTableId",s.tables.get(offset),"toTableId",destination,
                    "expectedFromLabel","T"+(offset+1),"expectedToLabel","T"+(offset+3));
            var two=Map.of("version",0,"fromTableId",s.tables.get(offset+1),"toTableId",destination,
                    "expectedFromLabel","T"+(offset+2),"expectedToLabel","T"+(offset+3));
            boolean openingWins=round==0;
            Callable<?> open=()->send(s.supervisor,ROOT,Map.of("serviceType","TABLE","tableId",destination),openingWins?201:409);
            Callable<?> left=()->send(s.first,first+"/transfers",one,409);
            Callable<?> right=()->send(s.second,second+"/transfers",two,openingWins?409:201);
            queue("dining_table",UUID.fromString(destination),openingWins?open:right,left,openingWins?right:open);
            assertEquals(1,sql.queryForObject("select count(*) from customer_order where table_id=? and status='OPEN'",
                    Integer.class,UUID.fromString(destination)));
            assertEquals(s.tables.get(offset),read(first).get("tableId").asString());
            assertEquals(openingWins?s.tables.get(offset+1):destination,read(second).get("tableId").asString());
            assertEquals(round,count("table_transfer"));
        }
        assertEquals(baseline,deadlocks());
    }

    @Test void settlementVersusClose() throws Exception {
        long baseline=deadlocks();
        for(boolean paymentFirst:List.of(false,true)) {
            var register=send(cashier,"/cash-register/shifts",Map.of("openingFloat","100.00"),201);
            shift=UUID.fromString(register.get("shiftId").asString());
            String path="/cash-register/shifts/"+shift;
            String order=open(false);
            send(waiter,order+"/batches",batch(0),201);
            var totals=read(path).get("totals");
            var body=Map.of("version",0,"expectedTotals",totals,"countedAmounts",totals.get("expectedAmounts"));
            Callable<?> close=()->{
                var result=send(manager,path+"/close",body,paymentFirst?409:200);
                if(paymentFirst) assertEquals("RECONCILIATION_CHANGED",code(result));
                return result;
            };
            Callable<?> payment=()->{
                var result=send(cashier,order+"/payments",pay(1),paymentFirst?201:409);
                if(!paymentFirst) assertEquals("SHIFT_CLOSED",code(result));
                return result;
            };
            queue("cash_register_shift",shift,paymentFirst?payment:close,paymentFirst?close:payment);
            assertEquals(paymentFirst?"CLOSED":"OPEN",read(order).get("status").asString());
            assertEquals(paymentFirst?1:0,count("payment"));
            assertEquals(4,count("shift_reconciliation"));
        }
        assertEquals(baseline,deadlocks());
    }

    @Test void timeoutAndReplay(CapturedOutput logs) throws Exception {
        var order=open(false);
        var key=UUID.randomUUID();
        var marker="CD10-"+UUID.randomUUID();
        var body=Map.of("version",0,"items",List.of(Map.of("productId",coffee,"quantity",1,
                "expectedUnitPrice","6.00","notes",marker)));
        var path=order+"/batches";
        try(var c=dataSource.getConnection();var q=c.prepareStatement("select id from customer_order where id=? for update")) {
            c.setAutoCommit(false);
            q.setObject(1,id(order));
            assertTrue(q.executeQuery().next());
            long start=System.nanoTime();
            assertEquals("UNAVAILABLE",code(send(waiter,path,body,503,key)));
            assertTrue(System.nanoTime()-start>=7_000_000_000L);
            c.rollback();
        }
        assertEquals(0,count("order_batch"));
        assertEquals(0,sql.queryForObject("select count(*) from idempotency_record where idempotency_key=?",Integer.class,key));
        assertEquals(send(waiter,path,body,201,key),send(waiter,path,body,201,key));
        assertEquals(1,count("order_batch"));
        for(String value:List.of(marker,waiter,secret,password)) assertFalse(logs.getAll().contains(value));
    }

    LocalDateTime now() {
        return sql.queryForObject("select clock_timestamp() at time zone 'America/Manaus'",LocalDateTime.class);
    }

    @Test void minuteBoundary() throws Exception {

        String order=open(false);
        send(waiter,order+"/batches",batch(0),201);
        var cut=now().plusSeconds(91).withSecond(0).withNano(0);
        sql.update("update tenant_settings set business_day_start=? where tenant_id=?",cut.toLocalTime(),a);
        sql.update("insert into cash_register_shift(id,tenant_id,opened_by,opened_at,opening_float,operational_date) values(?,?,?,clock_timestamp(),100,?)",shift,a,managerId,cut.toLocalDate().minusDays(1));
        send(cashier,order+"/payments",installment(1,"PIX","10.00"),201);
        assertTrue(now().isBefore(cut));
        while(now().isBefore(cut)) Thread.sleep(250);
        send(cashier,order+"/payments",Map.of("version",2,"method","CASH","receivedAmount","20.00","shiftId",shift),201);
        var next=cut.toLocalDate();
        var d=next.minusDays(1);
        check("?date="+d,"0.00","10.00");
        check("?date="+next,"30.00","20.00");
        if(d.getYear()==next.getYear()) {
            String period=d.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)==next.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
                    ?"WEEK":d.getMonth()==next.getMonth()?"MONTH":"YEAR";
            check("?period="+period+"&date="+d,"30.00","30.00");
        }
    }

    void check(String filter,String sales,String receipts) throws Exception {
        var summary=read("/reports/summary"+filter);
        assertEquals(sales,summary.at("/sales/total").asString());
        assertEquals(receipts,summary.at("/receipts/appliedAmount").asString());
        for(String report:List.of("products","orders","shifts","cancellations")) {
            int expected=switch(report) {
                case "products" -> sales.equals("0.00")?0:2;
                case "orders" -> sales.equals("0.00")?0:1;
                case "shifts" -> receipts.equals("20.00")?0:1;
                default -> 0;
            };
            assertEquals(expected,read("/reports/"+report+filter).get("totalElements").asInt(),report);
        }
    }
}

~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/shared/EventRegistryTest.java

SHA-256 E3BD559C04C5BF94BBFA744CB48947EF05FCE45AE82BE1F60E6E60E898B62ECD

~~~~~
package br.com.comanda.shared;

import br.com.comanda.shared.EventRegistry.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.transaction.support.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EventRegistryTest {
    private final Instant now=Instant.parse("2026-01-01T00:00:00Z");
    private final Clock clock=mock(Clock.class);
    private final UUID tenant=UUID.randomUUID(), actor=UUID.randomUUID();
    private EventRegistry registry;

    @BeforeEach void start() {
        when(clock.instant()).thenReturn(now);
        var env=new MockEnvironment();
        for (String name:List.of("tickets","streams")) {
            env.setProperty("events."+name+".account","1");
            env.setProperty("events."+name+".tenant","2");
            env.setProperty("events."+name+".total","3");
        }
        registry=new EventRegistry(null,e->{},env,clock);
        TransactionSynchronizationManager.initSynchronization();
    }

    @AfterEach void finish() {
        TransactionSynchronizationManager.clearSynchronization();
        registry.shutdown();
    }

    Access access(UUID store, UUID id, int seconds) {
        return new Access(store,id,"WAITER",2,now.plusSeconds(seconds),Set.of(Signal.Channel.S));
    }

    @Test void failedStartReleasesReservationBeforeCommit() {
        var user=access(tenant,actor,60);
        var entry=registry.consume(registry.issue(user).ticket());
        registry.reserve(entry);
        var request=new org.springframework.mock.web.MockHttpServletRequest();
        request.setAsyncSupported(false);
        var response=new org.springframework.mock.web.MockHttpServletResponse();
        var failure=assertThrows(ApiFailure.class,()->registry.activate(entry,request,response));
        assertEquals(503,failure.status);
        assertEquals("UNAVAILABLE",failure.problem.code());
        assertFalse(response.isCommitted());
        assertNull(request.getAttribute("admittedStream"));
        assertEquals(401,assertThrows(ApiFailure.class,()->registry.activate(entry,request,response)).status);
        registry.reserve(registry.consume(registry.issue(user).ticket()));
    }

    @Test void exactDeadlinesAndSweep() {
        var user=access(tenant,actor,60);
        var ticket=registry.issue(user);
        assertEquals(now.plusSeconds(30),ticket.expiresAt());
        when(clock.instant()).thenReturn(now.plusSeconds(30));
        assertThrows(ApiFailure.class,()->registry.consume(ticket.ticket()));
        var shortTicket=registry.issue(access(tenant,actor,31));
        assertEquals(now.plusSeconds(31),shortTicket.expiresAt());
        when(clock.instant()).thenReturn(now.plusSeconds(31));
        registry.clean();
        assertDoesNotThrow(()->registry.issue(user));
    }

    @Test void quotasAndRollback() {
        var one=access(tenant,actor,60);
        var two=access(tenant,UUID.randomUUID(),60);
        var sameTenant=access(tenant,UUID.randomUUID(),60);
        var third=access(UUID.randomUUID(),UUID.randomUUID(),60);
        var fourth=access(UUID.randomUUID(),UUID.randomUUID(),60);
        for(boolean reserve:List.of(false,true)) {
            java.util.function.Consumer<Access> add=user->{
                var ticket=registry.issue(user);
                if (reserve) registry.reserve(registry.consume(ticket.ticket()));
            };
            add.accept(one);
            assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(one)).status);
            add.accept(two);
            assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(sameTenant)).status);
            add.accept(third);
            assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(fourth)).status);
            TransactionSynchronizationManager.getSynchronizations()
                    .forEach(sync->sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
        }
    }

    @Test void pendingRevocationCannotReinsertOrRemoveSuccessor() {
        var user=access(tenant,actor,60);
        var entry=registry.consume(registry.issue(user).ticket());
        registry.reserve(entry);
        registry.revoke(new AccountCut(actor,3));
        assertEquals(401,assertThrows(ApiFailure.class,()->registry.activate(entry,null,null)).status);
        var next=registry.issue(new Access(tenant,actor,"WAITER",3,user.expiry(),user.channels()));
        registry.revoke(new TenantCut(tenant,entry.generation()));
        registry.revoke(new AccountCut(actor,3));
        assertEquals(3,registry.consume(next.ticket()).access().version());
    }
    @Test void defaultCapacityReleasesAfterRevocation() {
        for(boolean streams:List.of(false,true)) {
            var defaults=new EventRegistry(null,e->{},new MockEnvironment(),clock);
            try {
                java.util.function.Consumer<Access> add=user->{
                    var issued=defaults.issue(user);
                    if(streams) defaults.reserve(defaults.consume(issued.ticket()));
                };
                int accountLimit=streams?6:8,tenantLimit=streams?64:256,totalLimit=streams?256:4096;
                Access first=access(tenant,actor,60);
                UUID store=tenant;
                Access current=first;
                for(int n=0;n<totalLimit;n++) {
                    if(n>0 && n%tenantLimit==0) store=UUID.randomUUID();
                    if(n>0 && n%tenantLimit%accountLimit==0) current=access(store,UUID.randomUUID(),60);
                    add.accept(current);
                    if(n+1==accountLimit) assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(first)).status);
                    if(n+1==tenantLimit) assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(access(tenant,UUID.randomUUID(),60))).status);
                }
                var overflow=access(UUID.randomUUID(),UUID.randomUUID(),60);
                assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(overflow)).status);
                defaults.revoke(new AccountCut(actor,3));
                add.accept(overflow);
            } finally { defaults.shutdown(); }
        }
    }

    @Test void drainingRejectsPreviouslyReservedStream() {
        var entry=registry.consume(registry.issue(access(tenant,actor,60)).ticket());
        registry.reserve(entry);
        registry.drain();
        assertEquals(401,assertThrows(ApiFailure.class,()->registry.activate(entry,null,null)).status);
    }
}

~~~~~

## scripts/migrations.sha256

SHA-256 E8FB895356E316CB7B2FD185E5563768EAA156CE1EEFF360203125C393834677

~~~~~
e3e3ba93c909aad874c6b44b2bf60f96f27335f3239c667288dca54ef381af83  src/main/resources/db/migration/V1__identity.sql
b457556ac70ab4bcbf96c1446121ba3e2b1f5d23ca60f5cd5f0834eb412b5d97  src/main/resources/db/migration/V2__tenant_administration.sql
6b604ae936fbc37ce828144c2c2655ecdf18df7c74633922fdf441ee4c7aa26b  src/main/resources/db/migration/V3__store_management.sql
0e24eb1455e31c800754341d94326f6504a0e3b13fc2ca749e335d7cc5b6a728  src/main/resources/db/migration/V4__ordering_and_basic_checkout.sql
129d2ebbdf00ed289d2d80eff237e0b61db568da7d63cc20237a33a2aac0bbbd  src/main/resources/db/migration/V5__pizza_catalog_and_snapshots.sql
011ad33fa881329b82c7b60541cef5d5d153246659fc728fc7df531fdfca8a31  src/main/resources/db/migration/V6__cash_register_and_settlement.sql
66aa23b3f1d188ab1a658a9d34b07d4aa8516be0d5fcc07d8cba7c0fd713b4f8  src/main/resources/db/migration/V7__transfers_and_cancellations.sql
9f4a1504d76118bd880915242fb04d3cae8e49c151a179cc9237744bdd33b09a  src/main/resources/db/migration/V8__operational_reporting.sql

~~~~~

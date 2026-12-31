Revise em pt-BR a implementação CD-010, pacote Frontend-Homologacao, na base 0ad5733 com alterações locais de 30/12/2026. Confronte o código e as evidências com a especificação. Examine isolamento, falhas e concorrência, custos de consultas, sigilo, rollback, restauração e falsos positivos de testes conforme o tema. São decisões fechadas a réplica única online, PostgreSQL 17, V1–V8 imutáveis, ausência de V9 e piloto No-Go. Permanecem em aberto os limites de RPO e RTO aceitos, as provas externas e a suficiência das medições locais. Diferencie lacuna do pacote de lacuna verificada no código. Entregue achados por gravidade com caminho, evidência, impacto e recomendação testável. Conclua com parecer sobre a etapa automatizada e indique separadamente as pendências de staging e loja.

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

## docs/SLICES.md

SHA-256 9C6C414A2194A222F070A8671AC0031DE1F18A95F8A9C27C9BC6555365A1914D

~~~~~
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
| [CD-010](slices/CD-010.md) | [Evidências locais e pendências](slices/CD-010-homologacao.md). Piloto No-Go. Homologar turno realista com concorrência, isolamento, queda de rede, recuperação, backup/restauração e testes em dispositivos da loja |

## Limite da demonstração

O pagamento único sem turno do CD-004 permanece identificável no histórico. A V6 do CD-007 verifica a correspondência com o subtotal e exige turno e data operacional nos pagamentos novos. As conferências excluem os pagamentos anteriores à V6.

A emissão de alertas após commit começa em CD-005. A autoria e a auditoria de cada ação entram junto com o respectivo fluxo.

~~~~~

## testar-e2e.ps1

SHA-256 944BDA37D84AA978589DB55A3F648845BC5BC1D1A8F81D83EFFDAE4EE155C43B

~~~~~
#Requires -Version 7.0
param([switch]$Desenvolvimento,[switch]$Homologacao)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
$keys = 'CD_DB_ID','CD_API_ID','DB_PASSWORD','JWT_SECRET','ADMIN_EMAIL','ADMIN_PASSWORD','COMPOSE_PROJECT_NAME','CD_E2E_DEV','CD_API_PORT','CD_WEB_PORT','APP_ORIGIN','PUBLIC_API_URL'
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
    $env:CD_DB_ID = docker compose ps -q db
    $env:CD_API_ID = docker compose ps -q api
    if (!$env:CD_DB_ID -or !$env:CD_API_ID) { throw 'Contêineres ausentes.' }
    $dbPassword,$jwtSecret=$env:DB_PASSWORD,$env:JWT_SECRET
    $env:DB_PASSWORD=$env:JWT_SECRET=$null
    try {
        if ($Homologacao) { npm run test:e2e -- homologation.spec.ts --output=test-results/homologation }
        else { npm run test:e2e -- session.spec.ts --output=test-results/regression }
    } finally {
        $env:DB_PASSWORD,$env:JWT_SECRET=$dbPassword,$jwtSecret
    }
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

~~~~~

## comanda-digital-frontend/playwright.config.ts

SHA-256 7F1B4120623BFF1633555BE1C100D65CA7E01112B9AB8C7AFF0C4C3AF540FF60

~~~~~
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

~~~~~

## comanda-digital-frontend/tests/e2e/homologation.spec.ts

SHA-256 D9FCD18FD6C04DFE385F1233B5A6E84602B64DFF4EA5A98E576EF75A0E7D5698

~~~~~
import { operation } from "../../src/operation-contracts";
import { test, expect, type Page } from "@playwright/test";
import { execFileSync, spawn } from "node:child_process";
import { once } from "node:events";
import { randomUUID } from "node:crypto";
import { setTimeout as delay } from "node:timers/promises";
import { change, connect } from "../../../scripts/lab.mjs";
import { seed, begin, finish, command, intercept } from "../../../scripts/journey.mjs";

const db = process.env.CD_DB_ID!;
const api = process.env.CD_API_ID!;
const sqlArgs = ["exec","-i",db,"psql","-XqAt","-U","comanda","-v","ON_ERROR_STOP=1"];
function docker(...args:string[]) {
  return execFileSync("docker",args,{timeout:60000,encoding:"utf8",stdio:["ignore","pipe","pipe"]}).trim();
}
function count(key:string) {
  expect(key).toMatch(/^[a-f0-9-]{36}$/);
  return docker(...sqlArgs,"-c","select count(*) from idempotency_record where response_status is not null and idempotency_key='"+key+"'");
}
type Intent={path:string,key:string,data:object};
async function submit(page:Page,intent:Intent) {
  return page.evaluate(async ({path,key,data})=>{
    const response=await fetch("/api"+path,{method:"POST",body:JSON.stringify(data),
      headers:{"Content-Type":"application/json","Idempotency-Key":key}}).catch(()=>null);
    if(!response)return null;
    return {status:response.status,body:await response.json()};
  },intent);
}
async function rollback(page:Page,intent:Intent) {
  const lock=spawn("docker",sqlArgs,{timeout:20000});
  try {
    const ready=once(lock.stdout,"data",{signal:AbortSignal.timeout(8000)});
    lock.stdin.write("begin; lock table audit_event in share mode; select 1;\n");
    await ready;
    expect((await submit(page,intent))?.status).toBe(503);
  } finally {
    lock.stdin.end("rollback;\n");
    await once(lock,"close",{signal:AbortSignal.timeout(5000)});
  }
  expect(count(intent.key)).toBe("0");
}
async function lose(page:Page,intent:Intent,reload:boolean) {
  const url="**/api"+intent.path;
  // Preparar a intenção sem executar o formulário. A estação faz os dois POSTs.
  const user=await (await page.request.get("/api/auth/me")).json();
  const area=new URL(page.url()).pathname.split("/").pop();
  const slot=["cd4",user.tenantId,user.id,"intent",area,operation(intent.path,"POST")!.name,intent.key].join(":");
  const saved={path:intent.path,body:JSON.stringify(intent.data),key:intent.key};
  await page.evaluate(({slot,saved})=>sessionStorage.setItem(slot,JSON.stringify(saved)),{slot,saved});
  await page.reload();
  const verify=page.locator(".pending button");
  await expect(verify).toBeEnabled();
  let original;
  await page.route(url,async route=>{
    const result=await route.fetch();
    original={status:result.status(),body:await result.json()};
    expect(result.ok(),intent.path+" "+result.status()).toBeTruthy();
    expect(count(intent.key)).toBe("1");
    await route.abort();
  },{times:1});
  const failed=page.waitForEvent("requestfailed",r=>r.headers()["idempotency-key"]===intent.key);
  await verify.click();
  await failed;
  await expect(verify).toBeEnabled();
  expect(await page.evaluate(slot=>sessionStorage.getItem(slot),slot)).toEqual(JSON.stringify(saved));
  if(reload)await page.reload();
  const response=page.waitForResponse(r=>r.request().headers()["idempotency-key"]===intent.key);
  await verify.click();
  const result=await response;
  expect(result.request().method()).toBe("POST");
  expect(new URL(result.url()).pathname).toBe("/api"+intent.path);
  expect(result.request().postData()).toBe(saved.body);
  const replay={status:result.status(),body:await result.json()};
  await expect(verify).toHaveCount(0);
  expect(replay).toEqual(original);
  expect(count(intent.key)).toBe("1");
  return replay.body;
}

async function outages(page:Page) {
  const connected=page.locator(".sync").filter({hasText:/Conectado/});
  await expect(connected).toBeVisible({timeout:45000});
  const reads:number[]=[];
  page.on("request",r=>{if(r.url().includes("/api/orders/tables"))reads.push(Date.now());});
  await page.route("**/events/stream**",r=>r.abort());
  await page.reload();
  await expect(page.locator(".sync").filter({hasText:/Reconectando|Desconectado/})).toBeVisible();
  await expect.poll(()=>reads.length,{timeout:22000}).toBeGreaterThanOrEqual(3);
  await page.context().setOffline(true);
  await expect(page.locator(".sync").filter({hasText:/Desconectado/})).toBeVisible();
  await page.unroute("**/events/stream**");
  await page.context().setOffline(false);
  await expect(connected).toBeVisible({timeout:40000});
  await page.addInitScript(()=>{
    const Native=window.EventSource;
    window.EventSource=class extends Native {
      constructor(url:string|URL,options?:EventSourceInit){
        super(url,options);
        let first=true;
        this.addEventListener("heartbeat",e=>{
          if(first){first=false;document.documentElement.dataset.pulse=String(Date.now());}
          else e.stopImmediatePropagation();
        });
        this.addEventListener("change",e=>e.stopImmediatePropagation());
      }
    };
  });
  await page.reload();
  await expect.poll(()=>page.locator("html").getAttribute("data-pulse")).toBeTruthy();
  const pulse=Number(await page.locator("html").getAttribute("data-pulse"));
  await page.route("**/events/tickets",r=>r.abort());
  await expect(page.locator(".sync").filter({hasText:/Reconectando|Desconectado/})).toBeVisible({timeout:45000});
  expect(Date.now()-pulse).toBeGreaterThanOrEqual(34900);
  await page.unroute("**/events/tickets");
  await expect(connected).toBeVisible({timeout:40000});
}

test("duas lojas, perdas após commit, contingência e reinício",async({browser,baseURL})=>{
  test.setTimeout(780000);
  expect(process.env.COMPOSE_PROJECT_NAME).toMatch(/^cd002-test-[a-f0-9]{32}$/);
  expect(process.env.DB_PASSWORD).toBeUndefined();
  expect(process.env.JWT_SECRET).toBeUndefined();
  for(const container of [db,api])expect(docker("inspect","-f",'{{index .Config.Labels "com.docker.compose.project"}}',container)).toBe(process.env.COMPOSE_PROJECT_NAME);
  const host="http://127.0.0.1:"+process.env.CD_API_PORT;
  connect(host);
  const admin=await change(process.env.ADMIN_EMAIL!,process.env.ADMIN_PASSWORD!,randomUUID());
  const stores=await Promise.all(["alpha","beta"].map(slug=>seed(admin,slug)));
  const pages=new Map<string,Page>();
  const floors:Page[]=[];
  for(const store of stores){
    for(const [role,width,path] of [["WAITER",360,"/salao"],["KITCHEN",820,"/cozinha"],["CASHIER",1280,"/caixa"],["MANAGER",1280,"/gestao/cancelamentos"]] as const){
      const page=await browser.newPage({baseURL,viewport:{width,height:840}});
      const email=role.toLowerCase()+store.slug+"@example.test";
      const login=await page.request.post("/api/auth/login",{headers:{Origin:baseURL!},data:{email,password:store.password}});
      expect(login.ok()).toBeTruthy();
      await page.goto(path);
      pages.set(Reflect.get(store,role),page);
      if(role==="WAITER")floors.push(page);
    }
  }
  const direct=command;
  let reload=false;
  const seen=new Set<string>();
  intercept(async(token:string,path:string,data:{type?:string},key=randomUUID(),status?:number)=>{
    const op=path.split("/").pop()!;
    const name=op==="movements"?data.type!:op;
    if(!["batches","transfers","cancellations","decision","payments","shifts","DEPOSIT","WITHDRAWAL","close"].includes(name)
      || (status && status>=400) || seen.has(name))return direct(token,path,data,key,status);
    const page=pages.get(token)!;
    const intent={path,key,data};
    if(!reload)await rollback(page,intent);
    const result=await lose(page,intent,reload);
    seen.add(name);
    console.log(name,reload?"recarga":"rollback + imediata");
    return result;
  });
  for(const store of stores){
    seen.clear();
    await begin(store);
    await finish(store);
    expect(seen.size).toBe(9);
    reload=true;
  }
  for(const page of floors)await page.goto("/salao");
  await outages(floors[0]);
  for(const [index,signal] of ["TERM","KILL"].entries()){
    const floor=floors[index];
    await floor.getByRole("button",{name:/Mesa 01.*Livre/}).click();
    await floor.locator("dialog[open]").getByRole("button",{name:"Confirmar",exact:true}).click();
    await floor.getByRole("button",{name:/Suco/}).click();
    const cart=floor.getByRole("button",{name:/Ver carrinho/});
    await cart.click();
    await floor.getByLabel("Observação").fill("CD10-rascunho");
    await delay(500);
    const t=Date.now();
    if(signal==="TERM")docker("stop","--time","45",api);
    else docker("kill","--signal=SIGKILL",api);
    const elapsed=Date.now()-t;
    console.log(signal,elapsed);
    docker("start",api);
    if(signal==="TERM")expect(elapsed).toBeLessThan(30000);
    await expect.poll(async()=>fetch(host+"/health").then(r=>r.status).catch(()=>0),{timeout:180000}).toBe(200);
    await floor.reload();
    await cart.click();
    await expect(floor.getByLabel("Observação")).toHaveValue("CD10-rascunho");
    await floor.keyboard.press("Escape");
    for(const device of floors)await expect(device.locator(".sync")).toHaveText(/Conectado/,{timeout:45000});
  }

  for(const page of pages.values())await page.context().close();
});

~~~~~

## comanda-digital-frontend/tests/e2e/session.spec.ts

SHA-256 8B0DF88F448D2C4EFD90E68D381EECDC4569C6E8D78399D5CEC35CC3F420F07A

~~~~~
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
      execFileSync("docker",["exec","-i",process.env.CD_DB_ID!,"psql","-U","comanda","-v","ON_ERROR_STOP=1"], {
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

~~~~~

## comanda-digital-frontend/tests/e2e/ordering.ts

SHA-256 8F760C7B5C791EB01D647FEDB2C2F2D606AF9425AA250E0A578B3A6F5D6B61B1

~~~~~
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
  execFileSync("docker",["restart","--time","45",process.env.CD_API_ID!],{stdio:"ignore"});
  await expect(kitchen.locator(".sync")).not.toHaveText(/Conectado/);
  await expect.poll(async()=>fetch("http://127.0.0.1:"+process.env.CD_API_PORT+"/health",{signal:AbortSignal.timeout(4000)}).then(r=>r.status).catch(()=>0),{timeout:180000}).toBe(200);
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

~~~~~

## comanda-digital-frontend/tests/live.test.tsx

SHA-256 6209BEBBC35F4244349E3F4AC9748AA45ED4B22AE6704D10096E997A785E1032

~~~~~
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

it("CD-010 faz duas consultas de contingência a cada 5 s e para ao desmontar",async()=>{
  vi.useFakeTimers();
  const api=vi.fn(async()=>Response.json("estado"));
  vi.stubGlobal("fetch",api);
  const {unmount}=renderHook(()=>useView("/orders",0));
  for(let n=1;n<=2;n++){
    await act(()=>vi.advanceTimersByTimeAsync(4999));
    expect(api).toHaveBeenCalledTimes(n);
    await act(()=>vi.advanceTimersByTimeAsync(1));
    expect(api).toHaveBeenCalledTimes(n+1);
  }
  unmount();
  await act(()=>vi.advanceTimersByTimeAsync(15000));
  expect(api).toHaveBeenCalledTimes(3);
});

~~~~~

## scripts/journey.mjs

SHA-256 8BF74989D1047CA6702AAE650733B9EAB8BF984E10C5A9859B7697E4EB771A65

~~~~~
import {api,secret,login,change,provision} from './lab.mjs'
import assert from 'node:assert/strict'
export const shifts='/cash-register/shifts'
export let command=(token,path,data,key=secret(),status)=>api(path,token,data,key,'POST',status)
export async function seed(admin,slug){
 const password=secret()
 const owner=await provision(slug,admin,password)
 const store={slug,password,owner}
 const create=(path,data)=>api('/store/'+path,owner,data)
 for(const role of ['MANAGER','WAITER','SECOND','CASHIER','KITCHEN']){
  const email=role.toLowerCase()+slug+'@example.test',temporaryPassword=secret()
  await create('team',{name:role,role:role==='SECOND'?'WAITER':role,email,temporaryPassword})
  store[role]=await change(email,temporaryPassword,password)
 }
 store.tables=[]
 for(const label of ['01','02','03'])store.tables.push((await create('tables',{label,capacity:4})).id)
 const categoryId=(await create('categories',{name:'Menu'})).id
 store.drink=(await create('products',{name:'Suco',price:'6.00',destination:'BAR',categoryId})).id
 const productId=(await create('products',{name:'Pizza',type:'PIZZA',destination:'KITCHEN',categoryId})).id
 const add=(path,body)=>create('products/'+productId+'/'+path,body)
 const sizeId=(await add('sizes',{name:'Grande',maxFlavors:2})).id
 const part=async(name,price,kind)=>(await add(kind?'options':'flavors',{name,kind,prices:[{sizeId,price}]})).id
 const flavorIds=[await part('Queijo','50.00'),await part('Tomate','60.00')]
 const crustId=await part('Borda','8.00','CRUST'),addonIds=[await part('Bacon','4.00','ADDON')]
 store.pizza={productId,quantity:1,expectedUnitPrice:'72.00',pizza:{sizeId,flavorIds,crustId,addonIds,expectedPricingRule:'HIGHEST_PRICE'}}
 return store
}
export async function close(token,id,cash){
 const path=shifts+'/'+id
 const {totals}=await api(path,token)
 return command(token,path+'/close',{version:0,expectedTotals:totals,countedAmounts:{...totals.expectedAmounts,CASH:cash}})
}
export async function begin(s,dr=false,cut){
 const {owner,WAITER:w,SECOND:b,CASHIER:c,MANAGER:m,KITCHEN:k,tables,pizza,drink}=s
 if(cut)await api('/store/settings',owner,{version:0,serviceFeePercentage:'10.00',pizzaPricingRule:'HIGHEST_PRICE',
  allowWaiterCloseOrder:false,businessDayStart:cut.time},null,'PUT')
 const open=async openingFloat=>(await command(c,shifts,{openingFloat})).shiftId
 if(dr)await close(c,await open('0.00'),'0.00')
 const shiftId=s.shiftId=await open('100.00')
 await command(c,shifts,{openingFloat:'100.00'},secret(),409)
 const order=async i=>'/orders/'+(await command(i===1?b:w,'/orders',i<2?{serviceType:'TABLE',tableId:tables[i]}:{serviceType:'COUNTER',customerLabel:s.slug})).orderId
 const root=s.root=await order(0),empty=await order(1),counter=await order(2)
 const line={productId:drink,expectedUnitPrice:'6.00',quantity:3}
 const {itemIds:[item,pie]}=await command(w,root+'/batches',{items:[line,pizza],version:0})
 const settings={serviceFeePercentage:'10.00',businessDayStart:cut?.time??'05:00',allowWaiterCloseOrder:false,pizzaPricingRule:'AVERAGE_PRICE',version:cut?1:0}
 await api('/store/settings',owner,settings,null,'PUT')
 await command(w,counter+'/batches',{items:[pizza],version:0},secret(),409)
 const average={...pizza,expectedUnitPrice:'67.00',pizza:{...pizza.pizza,expectedPricingRule:'AVERAGE_PRICE'}}
 const {itemIds:[takeout]}=await command(w,counter+'/batches',{items:[average],version:0})
 await command(w,root+'/transfers',{version:1,fromTableId:tables[0],toTableId:tables[2],expectedFromLabel:'01',expectedToLabel:'03'})
 await command(b,empty+'/cancel',{version:0,reason:'Duplicada'})
 const request=async(path,itemId,orderVersion,itemVersion,deliveredException=false)=>
  command(deliveredException?m:w,'/orders/items/'+itemId+'/cancellations',{orderId:path.slice(8),quantity:1,reason:'Troca',orderVersion,itemVersion,deliveredException})
 for(const version of [2,4]){
  const {request:r}=await request(root,item,version,version-2)
  await command(m,'/cancellations/'+r.requestId+'/decision',{orderId:root.slice(8),itemId:item,orderVersion:version+1,itemVersion:version-1,version:0,
   ...(version===2?{decision:'REJECT',decisionReason:'Manter'}:{decision:'APPROVE'})})
 }
 async function deliver(id,version){
  for(const productionStatus of ['IN_PROGRESS','READY'])await command(k,'/kitchen/items/'+id+'/advance',{productionStatus,version:version++})
  await command(w,'/orders/items/'+id+'/deliver',{version})
 }
 await deliver(item,4)
 await deliver(pie,0)
 await request(root,item,6,7,true)
 await command(c,counter+'/payments',{shiftId,version:1,method:'CREDIT_CARD',receivedAmount:'67.00',applyServiceFee:false,expectedServiceFeePercentage:'10.00'})
 await deliver(takeout,0)
 await command(c,shifts+'/'+shiftId+'/movements',{type:'DEPOSIT',amount:'20.00',reason:'Fundo'})
 if(dr){
  const pending=await order(1)
  const {itemIds:[id]}=await command(w,pending+'/batches',{items:[{...line,quantity:1}],version:0})
  const {request:r}=await request(pending,id,1,0)
  s.pending={path:'/cancellations/'+r.requestId+'/decision',body:{orderId:pending.slice(8),itemId:id,orderVersion:2,itemVersion:1,version:0,decision:'APPROVE'}}
 }
 const body={shiftId,version:7,method:'PIX',receivedAmount:'30.00',applyServiceFee:true,expectedServiceFeePercentage:'10.00'}
 await command(w,root+'/payments',body,secret(),403)
 await api('/store/settings',owner,{...settings,version:settings.version+1,allowWaiterCloseOrder:true},null,'PUT')
 s.body=body
 s.key=secret()
 s.receipt=await command(w,root+'/payments',body,s.key,201)
 assert.equal(s.receipt.remainingBalance,'55.80')
}
export async function resume(s){
 for(const role of ['MANAGER','WAITER','SECOND','CASHIER','KITCHEN','owner']){
  await api('/auth/me',s[role],null,null,'GET',401)
  s[role]=await login((role==='owner'?'':role.toLowerCase())+s.slug+'@example.test',s.password)
 }
 assert.deepEqual(await command(s.WAITER,s.root+'/payments',s.body,s.key,201),s.receipt)
}
export async function finish(s,filter=""){
 const {CASHIER:c,MANAGER:m,root,shiftId,pending}=s
 if(pending){
  await command(m,pending.path,pending.body)
  await command(m,'/orders/'+pending.body.orderId+'/cancel',{version:3,reason:'Sem consumo'})
 }
 const result=await command(c,root+'/payments',{version:8,shiftId,method:'CASH',receivedAmount:'60.00'})
 assert.equal(result.changeAmount,'4.20')
 await command(c,shifts+'/'+shiftId+'/movements',{type:'WITHDRAWAL',amount:'15.00',reason:'Retirada'})
 const report=await close(c,shiftId,'160.00')
 assert.equal(report.reconciliation.length,4)
 assert.equal(report.reconciliation[0].differenceAmount,'-0.80')
 if(filter===null)return
 const {sales,receipts}=await api('/reports/summary'+filter,m)
 assert.equal(sales.total,'152.80')
 assert.equal(sales.averageTicket,'76.40')
 assert.equal(receipts.appliedAmount,'152.80')
 const list=async name=>(await api('/reports/'+name+filter,m)).items
 const products=await list('products')
 assert.equal(products.reduce((sum,row)=>sum+Math.round(Number(row.revenue)*100),0),14500)
 assert.equal((await list('orders')).filter(o=>o.status==='CLOSED').length,2)
 assert.equal((await list('shifts')).length,pending?2:1)
 assert.equal((await list('cancellations')).length,pending?4:3)
}
export function intercept(next){command=next}

~~~~~

## scripts/lab.mjs

SHA-256 F326F5F2214E9EFD2D98422B2E79937EC109D8E0B1D61274E28A278DC0A1E386

~~~~~
import {execFileSync} from 'node:child_process'
import {randomUUID} from 'node:crypto'
import {setTimeout as sleep} from 'node:timers/promises'
import assert from 'node:assert/strict'
export const id='cd10-'+randomUUID()
export const image=id+'-api'
export const secret=()=>randomUUID()
export function docker(...args){
 try{return execFileSync('docker',args,{encoding:'utf8',stdio:['ignore','pipe','pipe'],timeout:240000}).trim()}
 catch{throw Error('Docker '+args[0]+' falhou')}
}
export async function lab(run){
 Object.assign(process.env,{COMPOSE_PROJECT_NAME:id,DB_PASSWORD:secret(),JWT_SECRET:secret(),ADMIN_PASSWORD:secret(),ADMIN_EMAIL:'admin@example.test'})
 try{
 docker('compose','up','-d','--wait','--wait-timeout','90','db')
 docker('compose','build','api')
 await run()
 }finally{
 for(const name of ['api','restore','target'])try{docker('rm','-f',id+name)}catch{}
 docker('compose','down','-v','--rmi','local')
 }
}
export let base
export async function start(port=8180,db='db',extra=[]){
 const name=id+(db==='db'?'api':'restore')
 docker('run','-d','--name',name,'--network',id+'_default','-p','127.0.0.1::'+port,
 '-e','APP_ORIGIN=http://localhost:3100','-e','PORT='+port,'-e','DB_URL=jdbc:postgresql://'+db+':5432/comanda','-e','DB_USER=comanda','-e','DB_PASSWORD','-e','JWT_SECRET',...extra,image)
 base='http://'+docker('port',name,String(port))
 for(let i=0;i<180;i++){
 try{if((await fetch(base+'/health',{signal:AbortSignal.timeout(1500)})).ok)return}catch{}
 await sleep(1000)
 }
 throw Error('API indisponível')
}
export async function api(path,token,data,key,method=data?'POST':'GET',expected){
 const headers={}
 if(token)headers.Authorization='Bearer '+token
 if(key)headers['Idempotency-Key']=key
 if(data)headers['Content-Type']='application/json'
 const r=await fetch(base+path,{method,headers,body:data?JSON.stringify(data):undefined,signal:AbortSignal.timeout(15000)})
 const result=await r.json().catch(()=>null)
 assert(expected?r.status===expected:r.ok,path+' '+r.status+' '+result?.code)
 return result
}
export async function login(email,password){
 return (await api('/auth/login',null,{email,password})).token
}
export async function change(email,currentPassword,newPassword){
 await api('/auth/change-password',await login(email,currentPassword),{currentPassword,newPassword})
 return login(email,newPassword)
}
export async function provision(slug,admin,password){
 const email=slug+'@example.test',temporaryPassword=secret()
 await api('/admin/tenants',admin,{name:'Unidade',displayName:'Loja',slug,timezone:'America/Manaus',owner:{name:'Ana',email,temporaryPassword}})
 return change(email,temporaryPassword,password)
}
export function connect(url){base=url}

~~~~~

Revise em pt-BR a implementação CD-010, pacote DR-Scripts, na base 0ad5733 com alterações locais de 30/12/2026. Confronte o código e as evidências com a especificação. Examine isolamento, falhas e concorrência, custos de consultas, sigilo, rollback, restauração e falsos positivos de testes conforme o tema. São decisões fechadas a réplica única online, PostgreSQL 17, V1–V8 imutáveis, ausência de V9 e piloto No-Go. Permanecem em aberto os limites de RPO e RTO aceitos, as provas externas e a suficiência das medições locais. Diferencie lacuna do pacote de lacuna verificada no código. Entregue achados por gravidade com caminho, evidência, impacto e recomendação testável. Conclua com parecer sobre a etapa automatizada e indique separadamente as pendências de staging e loja.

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

## README.md

SHA-256 9FD6ED2C156CFF648A84116A089F15C4C1652B43A65982C5D3EA5E54F57A8B3C

~~~~~
# Comanda Digital

## Homologação e recuperação do [CD-010](docs/slices/CD-010.md)

**Piloto No-Go.** Consulte as [medições locais, fichas e pendências](docs/slices/CD-010-homologacao.md). A homologação usa dados sintéticos e projetos descartáveis. A validação em staging e loja continua obrigatória.

Com PowerShell 7, Node 24, Docker Compose, frontend compilado e Chromium instalado, execute na raiz:

```powershell
./testar-e2e.ps1
./testar-e2e.ps1 -Homologacao
node scripts/probe.mjs
node scripts/cut.mjs
node scripts/interruption.mjs
./scripts/testar-dr.ps1
```

### Backup operacional

Use um diretório pai privado em volume cifrado e um arquivo pgpass fora do repositório, com permissão 0600 ou ACL exclusiva do operador. Mantenha uma cópia cifrada fora do volume, com manifesto protegido separadamente e chave sob custódia independente. O hash verifica integridade apenas se o manifesto for confiável. Use rede privada com transporte protegido. Não cole senhas na linha de comando.

Exemplo para clientes no contêiner postgres:17-alpine, em rede Docker isolada já existente. Substitua os identificadores e caminhos. O diretório final do backup deve ser novo. Provisionar o destino em outra instância com template0, locale e encoding compatíveis, papéis e concessões preparados, sem tráfego de aplicação.

```powershell
$common = @{ User='comanda'; Database='comanda'; Directory='/seguro/copia-001'; Network='rede-privada' }
./scripts/backup-banco.ps1 @common -Server origem -EnvironmentName loja -PassFile /seguro/origem.pgpass -Build (git rev-parse HEAD)
./scripts/restaurar-banco.ps1 @common -Server destino -EnvironmentName recuperacao -PassFile /seguro/destino.pgpass
```

Use -Native com binários PostgreSQL 17 no PATH para dispensar Docker. Com -Managed no restore, pg_restore omite proprietário e privilégios. Confira acesso com o papel real e reaplique concessões. A origem deve estar sem pg_stat_statements. Para compartilhar a visão com uma transação de conferência, exporte pg_export_snapshot() em REPEATABLE READ e passe -Snapshot e -SnapshotUtc mantendo a sessão aberta até o término do dump. Sem exportação, o manifesto registra o início da chamada como limite conservador.

Siga o §7 da especificação. Pare escritas, preserve a origem, valide o restore isoladamente, **troque JWT_SECRET** antes de liberar o tráfego e exija novo login. Concilie cobranças posteriores à captura com comprovantes e autorização do gestor. Não refaça uma cobrança com base apenas na ausência de reserva restaurada.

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

## scripts/backup-banco.ps1

SHA-256 BD894646C3BF3A186C93C60C3CA50C7C366A66A037B0F5F6984C36E53C49AB5B

~~~~~
#Requires -Version 7.0
param([Parameter(Mandatory)][string]$Server,[Parameter(Mandatory)][string]$Database,
    [Parameter(Mandatory)][string]$User,[Parameter(Mandatory)][string]$EnvironmentName,
    [Parameter(Mandatory)][string]$PassFile,[Parameter(Mandatory)][string]$Directory,
    [Parameter(Mandatory)][string]$Build,[ValidateRange(1,65535)][int]$Port=5432,
    [string]$Network='bridge',[switch]$Native,[ValidatePattern('^[0-9A-Fa-f-]+$')][string]$Snapshot,
    [datetimeoffset]$SnapshotUtc)
. "$PSScriptRoot/postgres.ps1"
if (Test-Path -LiteralPath $Directory) { throw 'Destino existente.' }
$work=$Directory+'.'+[guid]::NewGuid().ToString('N')
New-Item -ItemType Directory -Path $work | Out-Null
try {
    $version=Test-Server
    if ((Invoke-Query "select count(*) from pg_extension where extname='pg_stat_statements'") -ne '0') { throw 'Remova a extensão de diagnóstico da origem de produção.' }
    $options=$connection+@('-Fc','-f','database.dump')
    $utc=[datetimeoffset]::UtcNow
    if ($Snapshot) {
        if (!$SnapshotUtc -or $SnapshotUtc -gt $utc) { throw 'Informe o instante da captura.' }
        $utc=$SnapshotUtc
        $options+="--snapshot=$Snapshot"
    }
    Invoke-PgClient pg_dump $options | Out-Null
    $file=Get-Item -LiteralPath "$work/database.dump"
    if (!$file.Length -or (Invoke-PgClient pg_restore @('--list','database.dump')) -notmatch 'TABLE DATA') { throw 'Inventário vazio.' }
    [ordered]@{format=1;environment=$EnvironmentName;server=$Server;port=$Port;database=$Database;build=$Build
        snapshotUtc=$utc.UtcDateTime.ToString('o');finishedUtc=[datetime]::UtcNow.ToString('o')
        client=Invoke-PgClient pg_dump @('--version');version=$version;bytes=$file.Length
        sha256=(Get-FileHash -LiteralPath $file.FullName -Algorithm SHA256).Hash
    } | ConvertTo-Json | Set-Content -LiteralPath "$work/manifest.json"
    [IO.Directory]::Move($work,$Directory)
} finally {
    if (Test-Path -LiteralPath $work) {
        foreach($name in 'database.dump','manifest.json') { Remove-Item -LiteralPath "$work/$name" -ErrorAction SilentlyContinue }
        [IO.Directory]::Delete($work)
    }
}

~~~~~

## scripts/compare.sql

SHA-256 F21F79B2E5CF1E3EC8D07E335753278A0DCC0A34153C40FFF3126908B09050A3

~~~~~
set timezone='UTC';
select format('select %L,count(*) from %I; select to_jsonb(t) from %I t order by %s',
 c.relname,c.relname,c.relname,string_agg(quote_ident(a.attname),',' order by k.ordinality))
from pg_class c join pg_index i on i.indrelid=c.oid and i.indisprimary
cross join lateral unnest(i.indkey) with ordinality k(num,ordinality)
join pg_attribute a on a.attrelid=c.oid and a.attnum=k.num
where c.relnamespace='public'::regnamespace
group by c.relname order by c.relname
\gexec
select format('select tenant_id,count(*) from %I group by tenant_id order by tenant_id',table_name)
from information_schema.columns where table_schema='public' and column_name='tenant_id' order by table_name
\gexec
select table_name,column_name,ordinal_position,data_type,is_nullable,column_default
from information_schema.columns where table_schema='public' order by table_name,ordinal_position;
-- O parser do PG17 redistribui casts de arrays e literais no restore.
-- Reinterpretar cada CHECK uma vez nas duas pontas, conservando a flag original.
create temporary table normalized(rel oid, name text, definition text);
do $$
declare r record;
begin
 for r in select conrelid,conname,pg_get_constraintdef(oid) as expr from pg_constraint
   where connamespace='public'::regnamespace and contype='c'
 loop
  execute format('create temporary table shape (like %s)',r.conrelid::regclass);
  execute format('alter table shape add constraint probe %s',r.expr);
  insert into normalized select r.conrelid,r.conname,pg_get_constraintdef(oid) from pg_constraint
    where conrelid='pg_temp.shape'::regclass and conname='probe';
  drop table pg_temp.shape;
 end loop;
end $$;
select conrelid::regclass,conname,convalidated,condeferrable,condeferred,
 coalesce((select definition from normalized where rel=conrelid and name=conname),pg_get_constraintdef(oid))
from pg_constraint where connamespace='public'::regnamespace order by conrelid::regclass::text,conname;
select indexname,indexdef from pg_indexes where schemaname='public' order by indexname;
select tgrelid::regclass,tgname,tgenabled,pg_get_triggerdef(oid) from pg_trigger
where not tgisinternal and tgrelid in (select oid from pg_class where relnamespace='public'::regnamespace)
order by tgrelid::regclass::text,tgname;
select pg_get_functiondef(oid) from pg_proc where pronamespace='public'::regnamespace order by proname;
select tablename,tableowner from pg_tables where schemaname='public' order by tablename;
select * from pg_sequences where schemaname='public' order by sequencename;

~~~~~

## scripts/controls.sql

SHA-256 41A5ACA0395542E0FDDB07F4CC7A655B502E4E003FE8F26CE896B6D118288890

~~~~~
begin;
do $$
declare
 p payment;
 o customer_order;
 r cancellation_request;
 c text;
 ctx text;
 d date;
 st text;
begin
 if (select count(*) from pg_constraint where connamespace='public'::regnamespace
 and conname in ('ck_payment_date','ck_payment_shift','ck_order_closed_day','ck_request_decided_day')
 and not convalidated)<>4 or not exists(select from payment where shift_id is null)
 or not exists(select from cancellation_request where status='APPROVED' and decided_operational_date is null)
 then raise exception 'legacy'; end if;
 if (select count(*) from pg_constraint where conrelid='payment'::regclass and not convalidated and
 ((conname='ck_payment_shift' and pg_get_constraintdef(oid)='CHECK ((shift_id IS NOT NULL)) NOT VALID')
 or (conname='ck_payment_date' and pg_get_constraintdef(oid)='CHECK ((operational_date IS NOT NULL)) NOT VALID')))<>2
 then raise exception 'definition'; end if;
 select * into strict p from payment where shift_id is not null limit 1;
 p.id:=gen_random_uuid();
 insert into payment select p.*;
 p.id:=gen_random_uuid();
 p.operational_date:=null;
 begin
  insert into payment select p.*;
  raise exception 'context';
 exception when check_violation then
  get stacked diagnostics c=constraint_name;
  if c<>'ck_payment_context' then raise; end if;
 end;
 p.shift_id:=null;
 begin
  insert into payment select p.*;
  raise exception 'shift';
 exception when raise_exception then
  get stacked diagnostics ctx=pg_exception_context;
  if sqlerrm<>'Open shift required' or ctx not like '%require_open_shift%' then raise; end if;
 end;
 select * into strict o from customer_order where status='CLOSED' and closed_operational_date is not null and service_type='COUNTER' limit 1;
 o.id:=gen_random_uuid();
 select lpad(n::text,9,'0') into o.number from generate_series(1,1000) n
 where not exists(select from customer_order where number=lpad(n::text,9,'0')) limit 1;
 foreach st in array array['CLOSED','CANCELLED'] loop
  o.status:=st;
  if st='CANCELLED' then
   o.cancellation_reason:='Teste';
   o.service_fee_applied:=null;
   o.service_fee_percentage_snapshot:=null;
   o.service_fee_amount_snapshot:=null;
  end if;
  foreach d in array array[null::date,'infinity'::date] loop
   o.closed_operational_date:=d;
   begin
    insert into customer_order select o.*;
    raise exception 'order';
   exception when check_violation then
    get stacked diagnostics c=constraint_name;
    if c<>'ck_order_closed_day' then raise; end if;
   end;
  end loop;
 end loop;
 select * into strict r from cancellation_request where delivered_exception and decided_operational_date is not null limit 1;
 r.id:=gen_random_uuid();
 r.decided_operational_date:=null;
 begin
  insert into cancellation_request select r.*;
  raise exception 'terminal';
 exception when check_violation then
  get stacked diagnostics c=constraint_name,ctx=pg_exception_context;
  if c<>'' or ctx not like '%guard_cancellation%' then raise; end if;
 end;
 r.decided_operational_date:='infinity';
 begin
  insert into cancellation_request select r.*;
  raise exception 'infinity';
 exception when check_violation then
  get stacked diagnostics c=constraint_name;
  if c<>'ck_request_decided_day' then raise; end if;
 end;
 begin
  update cash_register_shift set status='CLOSED',version=1,closed_by=opened_by,closed_at=clock_timestamp() where status='OPEN';
  set constraints check_shift immediate;
  raise exception 'shift';
 exception when raise_exception then
  if sqlerrm<>'Incomplete reconciliation' then raise; end if;
 end;
 begin
  insert into shift_reconciliation select tenant_id,id,'PIX',0,0,0 from cash_register_shift where status='OPEN';
  set constraints check_lines immediate;
  raise exception 'lines';
 exception when raise_exception then
  if sqlerrm<>'Incomplete reconciliation' then raise; end if;
 end;
 begin
  update customer_order set service_fee_amount_snapshot=0 where status='CLOSING' and service_fee_amount_snapshot>0;
  raise exception 'service';
 exception when raise_exception then
  if sqlerrm<>'Frozen settlement' then raise; end if;
 end;
 begin
  update cancellation_request set version=version where status='APPROVED';
  raise exception 'decision';
 exception when check_violation then
  get stacked diagnostics ctx=pg_exception_context;
  if ctx not like '%guard_cancellation%' then raise; end if;
 end;
 begin
  update shift_reconciliation set counted_amount=counted_amount;
  raise exception 'immutable';
 exception when raise_exception then
  if sqlerrm<>'Immutable order history' then raise; end if;
 end;
 begin
  select id into p.shift_id from cash_register_shift where status='CLOSED' and tenant_id=p.tenant_id limit 1;
  p.operational_date:=current_date;
  insert into payment select p.*;
  raise exception 'closed';
 exception when raise_exception then
  if sqlerrm<>'Open shift required' then raise; end if;
 end;
 begin
  insert into customer_order(id,tenant_id,number,service_type,table_id,opened_by)
  select gen_random_uuid(),tenant_id,o.number,'TABLE',table_id,opened_by from customer_order
  where status='CLOSING' and tenant_id=o.tenant_id limit 1;
  raise exception 'occupied';
 exception when unique_violation then
  get stacked diagnostics c=constraint_name;
  if c<>'uq_active_table_order' then raise; end if;
 end;
 begin
  insert into customer_order(id,tenant_id,number,service_type,table_id,opened_by)
  select gen_random_uuid(),o.tenant_id,o.number,'TABLE',id,o.opened_by from dining_table where tenant_id<>o.tenant_id limit 1;
  raise exception 'foreign';
 exception when foreign_key_violation then
  get stacked diagnostics c=constraint_name;
  if c<>'customer_order_tenant_id_table_id_fkey' then raise; end if;
 end;
end $$;
rollback;

~~~~~

## scripts/cut.mjs

SHA-256 446CCFC92EA0D79CB709902C2BDA8F1E0177F0E2F7B6113BB181A53AAD22E8E3

~~~~~
import assert from 'node:assert/strict'
import {setTimeout as sleep} from 'node:timers/promises'
import {lab,start,change,secret,docker,api} from './lab.mjs'
import {seed,begin,finish} from './journey.mjs'

await lab(async()=>{
 await start(8180,'db',['-e','ADMIN_EMAIL','-e','ADMIN_PASSWORD'])
 const admin=await change(process.env.ADMIN_EMAIL,process.env.ADMIN_PASSWORD,secret())
 const stores=await Promise.all(['alpha','beta'].map(slug=>seed(admin,slug)))
 const db=docker('compose','ps','-q','db')
 const query=statement=>docker('exec',db,'psql','-XAt','-U','comanda','-c',statement)
 const [time,d,next,period,epoch]=query(`with target as (
    select date_trunc('minute',clock_timestamp()+interval '100 seconds') as cut
  ), days as (select cut,cut at time zone 'America/Manaus' as local_cut from target)
  select to_char(local_cut,'HH24:MI'),local_cut::date-1,local_cut::date,
    case when extract(doy from local_cut)=1 then 'SPLIT'
    when extract(isodow from local_cut)<>1 then 'WEEK'
    when extract(day from local_cut)<>1 then 'MONTH' else 'YEAR' end,
    extract(epoch from cut) from days`).split('|')
 const remaining=()=>Number(query('select '+epoch+'-extract(epoch from clock_timestamp())'))
 assert(remaining()>=30)
 await Promise.all(stores.map(s=>begin(s,false,{time})))
 assert(remaining()>0,'Janela de corte perdida')
 for(let seconds=remaining();seconds>0;seconds=remaining())await sleep(Math.ceil(seconds*1000))
 for(const s of stores){
  await finish(s,period==='SPLIT'?null:'?period='+period+'&date='+d)
  for(const [date,total,received,products,orders,shifts,cancellations] of [
    [d,'67.00','97.00',1,2,1,3],[next,'85.80','55.80',2,1,0,0]
  ]){
   const report=view=>api('/reports/'+view+'?date='+date,s.MANAGER)
   const summary=await report('summary')
   assert.equal(summary.sales.total,total)
   assert.equal(summary.receipts.appliedAmount,received)
   for(const [view,n] of Object.entries({products,orders,shifts,cancellations})){
    assert.equal((await report(view)).totalElements,n,view+' '+date)
   }
  }
 }
 console.log('D, D+1',d,next,period,time,'2 lojas')
})

~~~~~

## scripts/dr.mjs

SHA-256 7D3205E850597C0B91D0F76429C95CC4E9E2B0A4FC770EC2E4F6C658C9789D6E

~~~~~
import {spawn,execFileSync,spawnSync} from 'node:child_process'
import {createHash} from 'node:crypto'
import {mkdtempSync,writeFileSync,readFileSync,rmSync,cpSync,statSync} from 'node:fs'
import {tmpdir} from 'node:os'
import {join} from 'node:path'
import {once} from 'node:events'
import {createInterface} from 'node:readline'
import {setTimeout as sleep} from 'node:timers/promises'
import assert from 'node:assert/strict'
import {id,api,secret,login,change,docker,start,lab} from './lab.mjs'
import {seed,begin,resume,finish,command,shifts} from './journey.mjs'

const read=file=>readFileSync(new URL(file,import.meta.url),'utf8')
const sqlArgs=(db,database='comanda')=>['exec','-i',db,'psql','-XqAt','-U','comanda','-v','ON_ERROR_STOP=1','-d',database]
function sql(db,input,database){
 const r=spawnSync('docker',sqlArgs(db,database),{input,encoding:'utf8',timeout:30000})
 if(r.status)throw Error('SQL '+(r.stderr.match(/ERROR: [^\n]*/)?.[0]?.split('DETAIL')[0]??'falhou'))
 return r.stdout.trim()
}
async function compare(db,snapshot){
 const proc=spawn('docker',sqlArgs(db),{timeout:60000})
 const digest=createHash('sha256')
 const reader=createInterface({input:proc.stdout})
 reader.on('line',line=>digest.update(line).update('\n'))
 proc.stderr.resume()
 proc.stdin.end('begin isolation level repeatable read;\n'+
  (snapshot?"set transaction snapshot '"+snapshot+"';\n":'')+read('compare.sql')+'\ncommit;\n')
 assert.equal((await once(proc,'close'))[0],0,'Comparação SQL')
 return digest.digest('hex')
}
function equal(a,b){assert(a===b,'Divergência nas linhas ou no catálogo')}
const build=execFileSync('git',['rev-parse','HEAD'],{encoding:'utf8'}).trim()
const now=()=>Math.round(performance.now())
async function proof(planned){
 const dir=mkdtempSync(join(tmpdir(),'cd10-'))
 try{
 if(process.platform==='win32'){
  const user=execFileSync('whoami',{encoding:'utf8'}).trim()
  execFileSync('icacls',[dir,'/inheritance:r','/grant:r',user+':(OI)(CI)F'],{stdio:'ignore'})
 }
 const pass=join(dir,'pass')
 writeFileSync(pass,'*:5432:comanda:comanda:'+process.env.DB_PASSWORD+'\n',{mode:0o600})
 const source=docker('compose','ps','-q','db'),target=id+'target'
 const credentials=['-e','ADMIN_EMAIL','-e','ADMIN_PASSWORD']
 for(const version of [4,7]){
  console.log('Flyway',version)
  await start(8180,'db',[...credentials,'-e','SPRING_FLYWAY_TARGET='+version,'-e','SPRING_JPA_HIBERNATE_DDL_AUTO=none'])
  docker('rm','-f',id+'api')
  sql(source,version===4?read('legacy.sql'):`insert into cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
    requested_by,requested_at,decided_by,decided_at,version)
    select gen_random_uuid(),i.tenant_id,i.id,1,'Troca','APPROVED',true,sent_by,now(),sent_by,now(),1
    from order_item i join order_batch b on b.id=i.batch_id;`)
 }
 await start(8180,'db',credentials)
 const password=secret(),admin=await change(process.env.ADMIN_EMAIL,process.env.ADMIN_PASSWORD,password)
 const stores=await Promise.all(['alpha','beta'].map(slug=>seed(admin,slug)))
 await Promise.all(stores.map(s=>begin(s,true)))
 if(planned)docker('stop','--time','45',id+'api')
 const metrics="select count(*),coalesce(sum(amount)*100,0)::bigint from cash_register_movement"
 const initial=sql(source,metrics)
 assert.equal(sql(source,"select count(*) from pg_tables where schemaname='public' and not exists(select from pg_index where indrelid=tablename::regclass and indisprimary)"),'0')
 const proc=spawn('docker',sqlArgs(source),{timeout:240000})
 const common=['-NoProfile','-File']
 function run(script,server,path,extra=[],corrupt=false){
  const r=spawnSync('pwsh',[...common,'scripts/'+script+'-banco.ps1','-Server',server,'-Database','comanda','-User','comanda',
   '-EnvironmentName',server,'-Network',id+'_default','-PassFile',pass,'-Directory',join(dir,path),...extra],{encoding:'utf8',timeout:180000})
  if(corrupt){assert(r.status!==0 && r.stderr.includes('SHA-256'),'Adulteração');return}
  if(r.status!==0)throw Error(script+' '+r.stderr.slice(-220))
 }
 let digest
 const t0=now(),utc=new Date().toISOString()
 try{
  const lines=createInterface({input:proc.stdout})
  const first=once(lines,'line',{signal:AbortSignal.timeout(10000)})
  proc.stdin.write('begin isolation level repeatable read read only; select pg_export_snapshot();\n')
  const [snapshot]=await first
  assert.match(snapshot,/^[A-F0-9-]+$/)
  digest=await compare(source,snapshot)
  if(!planned)await command(stores[0].CASHIER,shifts+'/'+stores[0].shiftId+'/movements',{amount:'1.00',type:'DEPOSIT',reason:'Após captura'})
  run('backup','db','original',['-Build',build,'-Snapshot',snapshot,'-SnapshotUtc',utc])
 }finally{proc.stdin.end('rollback;\n')}
 const dump=now()-t0
 console.log('Backup concluído',dump)
 cpSync(join(dir,'original'),join(dir,'copy'),{recursive:true})
 const file=join(dir,'copy','database.dump')
 const bytes=statSync(file).size
 const [n,cents]=sql(source,metrics).split('|').map(Number)
 const t1=now(),incident=new Date().toISOString()
 docker('run','-d','--name',target,'--network',id+'_default','--tmpfs','/var/lib/postgresql/data','-e','POSTGRES_USER=comanda',
  '-e','POSTGRES_DB=postgres','-e','POSTGRES_PASSWORD','postgres:17-alpine')
 for(let i=0;i<60;i++){
  try{docker('exec',target,'pg_isready','-h','127.0.0.1','-U','comanda','-d','postgres');break}catch{await sleep(1000)}
 }
 sql(target,'create database comanda template template0;','postgres')
 const broken=readFileSync(file)
 broken[100]^=1
 writeFileSync(file,broken)
 run('restaurar',target,'copy',[],true)
 cpSync(join(dir,'original','database.dump'),file)
 run('restaurar',target,'copy')
 equal(await compare(target),digest)
 assert.equal(sql(target,metrics),initial)
 const [recovered,amount]=initial.split('|').map(Number)
 const lost=n-recovered,lostCents=cents-amount
 assert.equal(lost,planned?0:1)
 assert.equal(lostCents,planned?0:100)
 sql(target,read('controls.sql'))
 equal(await compare(target),digest)
 assert.equal(sql(target,'select count(*) from flyway_schema_history where success and version is not null'),'8')
 process.env.JWT_SECRET=secret()
 await start(8180,target)
 await api('/auth/me',admin,null,null,'GET',401)
 await login(process.env.ADMIN_EMAIL,password)
 const counts='select (select count(*) from payment),(select count(*) from audit_event),(select count(*) from idempotency_record);'
 const before=sql(target,counts)
 for(const s of stores)await resume(s)
 assert.equal(sql(target,counts),before)
 for(const s of stores){
  await api(stores.find(x=>x!==s).root,s.owner,null,null,'GET',404)
  await finish(s)
 }
 console.log({planned,utc,incident,released:new Date().toISOString(),bytes,dump,rpoMs:t1-t0,rtoMs:now()-t1,lost,lostCents})
 }finally{rmSync(dir,{recursive:true,force:true})}
}
for(const planned of [false,true])await lab(async()=>{
 process.env.POSTGRES_PASSWORD=process.env.DB_PASSWORD
 await proof(planned)
})

~~~~~

## scripts/interruption.mjs

SHA-256 B1DCAD396BD43B1F304F199708D19BE4A9BDE7951B02A4E3BD9C27B049CA4C10

~~~~~
import {spawn} from 'node:child_process'
import {once} from 'node:events'
import {setTimeout as sleep} from 'node:timers/promises'
import assert from 'node:assert/strict'
import {lab,id,api,connect,docker,start,base,secret,change} from './lab.mjs'
import {command,seed,begin,finish} from './journey.mjs'

async function ready(){
 const t=performance.now()
 while(performance.now()-t<180000){
  try{if((await fetch(base+'/health',{signal:AbortSignal.timeout(4000)})).ok)return Math.round(performance.now()-t)}catch{}
  await sleep(1000)
 }
 throw Error('Sem prontidão')
}

await lab(async()=>{
 await start(8180,'db',['-e','ADMIN_EMAIL','-e','ADMIN_PASSWORD'])
 const db=docker('compose','ps','-q','db')
 const args=['exec','-i',db,'psql','-U','comanda','-XqAt','-v','ON_ERROR_STOP=1']
 const sql=statement=>docker(...args,'-c',statement)
 const admin=await change(process.env.ADMIN_EMAIL,process.env.ADMIN_PASSWORD,secret())
 const stores=await Promise.all(['alpha','beta'].map(slug=>seed(admin,slug)))
 await Promise.all(stores.map(s=>begin(s,true)))
 const name=id+'api'
 const count=key=>Number(sql("select count(*) from idempotency_record where idempotency_key='"+key+"'"))
 const root=stores[0]
 const path=root.root+'/payments'
 assert.equal(count(root.key),1)
 for(const committed of [true,false]){
  const streams=[]
  for(const store of stores){
   const {ticket}=await api('/events/tickets',store.owner,null,null,'POST')
   const stream=await fetch(base+'/events/stream?ticket='+ticket,{headers:{Origin:'http://localhost:3100'}})
   assert.equal(stream.status,200)
   const reader=stream.body.getReader()
   assert(!(await reader.read()).done)
   streams.push(reader)
  }
  const key=secret()
  const data={serviceType:'COUNTER',customerLabel:'CD10'}
  let lock,flight
  try{
   if(!committed){
    lock=spawn('docker',args,{timeout:30000})
    const acquired=once(lock.stdout,'data',{signal:AbortSignal.timeout(8000)})
    lock.stdin.write('begin; lock table audit_event in share mode; select 1;\n')
    await acquired
    flight=command(root.SECOND,'/orders',data,key).then(()=>true,()=>false)
    const t=performance.now()
    while(!Number(sql("select count(*) from pg_stat_activity where datname=current_database() and cardinality(pg_blocking_pids(pid))>0 and query ilike '%audit_event%'"))){
     assert(performance.now()-t<5500,'Espera ausente')
     await sleep(50)
    }
   }
   docker('kill','--signal=SIGKILL',name)
   if(flight)assert.equal(await flight,false)
  }finally{
   lock?.stdin.end('rollback;\n')
   for(const reader of streams)await reader.cancel().catch(()=>{})
  }
  assert.equal(count(root.key),1)
  assert.equal(count(key),0)
  assert.equal(sql("select count(*) from customer_order where customer_label='CD10'"),'0')
  docker('start',name)
  connect('http://'+docker('port',name,'8180'))
  console.log('SIGKILL',committed?'commit':'bloqueio','prontidão ms',await ready())
  assert.deepEqual(await command(root.WAITER,path,root.body,root.key,201),root.receipt)
  if(!committed){
   const result=await command(root.SECOND,'/orders',data,key,201)
   assert.deepEqual(await command(root.SECOND,'/orders',data,key,201),result)
   assert.equal(count(key),1)
   await command(root.SECOND,'/orders/'+result.orderId+'/cancel',{version:0,reason:'Teste'})
  }
 }
 docker('stop','--time','45',db)
 try{
  const r=await fetch(base+'/health',{signal:AbortSignal.timeout(7000)})
  assert.equal(r.status,503)
 }finally{docker('start',db)}
 console.log('PG retorno ms',await ready())
 for(const s of stores){
  await api('/auth/me',s.owner)
  await finish(s)
 }
})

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

## scripts/legacy.sql

SHA-256 C6C40AE0A1B307624541CE0C82D28EC9099D41D21338AEAC37677272F0D20EBE

~~~~~
insert into tenant(id,name,display_name,slug,active,timezone) values(gen_random_uuid(),'Legado','Legado','legacy',true,'America/Manaus');
insert into tenant_settings(tenant_id) select id from tenant;
insert into user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password,auth_version)
 select gen_random_uuid(),id,'Ana','legacy@example.test','unused','OWNER',false,false,7 from tenant;
insert into category(id,tenant_id,name) select gen_random_uuid(),id,'Bebidas' from tenant;
insert into product(id,tenant_id,category_id,name,type,destination)
 select gen_random_uuid(),tenant_id,id,'Café','SIMPLE','BAR' from category;
insert into product_variant(id,tenant_id,product_id,price) select gen_random_uuid(),tenant_id,id,6 from product;
insert into customer_order(id,tenant_id,number,service_type,customer_label,status,opened_by,closed_by,closed_at)
 select gen_random_uuid(),tenant_id,'000000001','COUNTER','Cliente','CLOSED',id,id,clock_timestamp()+interval '1 minute'
 from user_account where role='OWNER';
insert into order_batch(id,tenant_id,order_id,sent_by) select gen_random_uuid(),tenant_id,id,opened_by from customer_order;
insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,
 quantity,unit_price_snapshot,total_price_snapshot,destination_snapshot,production_status,version)
 select gen_random_uuid(),b.tenant_id,b.id,v.product_id,v.id,'Café',1,6,6,'BAR','PENDING',0
 from order_batch b join product_variant v using(tenant_id);
insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount)
 select gen_random_uuid(),tenant_id,id,opened_by,'PIX',6,6 from customer_order;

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

## scripts/postgres.ps1

SHA-256 2B5776B808582B6238339251FE36D54FAD50A9D7AECD4B839BDA571FFF6E3D26

~~~~~
$ErrorActionPreference='Stop'
if ($Server -notmatch '^[a-zA-Z0-9.-]+$' -or $Database -notmatch '^[a-zA-Z_][a-zA-Z_0-9]*$' -or
    $User -notmatch '^[a-zA-Z_][a-zA-Z_0-9]*$' -or !$EnvironmentName.Trim()) { throw 'Identidade inválida.' }
$PassFile=(Resolve-Path -LiteralPath $PassFile).Path
$Directory=[IO.Path]::GetFullPath($Directory,$PWD.Path)
if (!(Test-Path -LiteralPath $PassFile -PathType Leaf)) { throw 'Arquivo de senha obrigatório.' }
if (!$IsWindows) {
    if (([int][IO.File]::GetUnixFileMode($PassFile) -band 63) -ne 0) { throw 'Restrinja o arquivo a 0600.' }
} else {
    $allowed=@([Security.Principal.WindowsIdentity]::GetCurrent().User.Value,'S-1-5-18','S-1-5-32-544')
    foreach($rule in (Get-Acl -LiteralPath $PassFile).Access) {
        if ($rule.AccessControlType -eq 'Allow' -and $rule.IdentityReference.Translate([Security.Principal.SecurityIdentifier]).Value -notin $allowed) { throw 'ACL de senha aberta.' }
    }
}
function Invoke-PgClient([string]$Program,[string[]]$Arguments) {
    $psi=[Diagnostics.ProcessStartInfo]::new()
    $psi.UseShellExecute=$false
    $psi.RedirectStandardOutput=$psi.RedirectStandardError=$true
    foreach($key in @($psi.Environment.Keys)) { if ($key -like 'PG*') { $psi.Environment.Remove($key) | Out-Null } }
    if ($Native) {
        $psi.FileName=$Program
        $psi.Environment['PGPASSFILE']=$PassFile
        $psi.WorkingDirectory=$work
        $params=$Arguments
    } else {
        $psi.FileName='docker'
        $params=@('run','--rm','--network',$Network,'-v',"${PassFile}:/source:ro",'-v',"${work}:/work",'-w','/work',
            'postgres:17-alpine','sh','-ec','umask 077; cp /source /tmp/pass; chmod 600 /tmp/pass; export PGPASSFILE=/tmp/pass; exec "$@"','pg',$Program)+$Arguments
    }
    foreach ($arg in $params) { $psi.ArgumentList.Add($arg) }
    $proc=[Diagnostics.Process]::Start($psi)
    try {
        $out=$proc.StandardOutput.ReadToEndAsync()
        $err=$proc.StandardError.ReadToEndAsync()
        if (!$proc.WaitForExit(1800000)) { $proc.Kill($true); throw "Tempo excedido em $Program" }
        if ($proc.ExitCode) { throw "Falha em $Program. Verifique versão, acesso e espaço." }
        $out.Result.Trim()
    } finally { $proc.Dispose() }
}
$connection=@('-w','-h',$Server,'-p',"$Port",'-U',$User,'-d',$Database)
function Invoke-Query([string]$Statement) {
    Invoke-PgClient psql ($connection+@('-XAt','-v','ON_ERROR_STOP=1','-c',$Statement))
}
function Test-Server {
    foreach($program in 'pg_dump','pg_restore','psql') {
        if ((Invoke-PgClient $program @('--version')) -notmatch 'PostgreSQL\) 17\.') { throw 'Cliente incompatível.' }
    }
    $version=Invoke-Query 'show server_version_num'
    if ($version -notmatch '^17\d{4}$') { throw 'Servidor incompatível.' }
    $version
}

~~~~~

## scripts/probe.mjs

SHA-256 4D6C64BA84B9F50BDDEC3B309FF1A32C99902AEF71FF650F4618AC9E232FE9DB

~~~~~
import {lab,id,api,docker,start,base,secret,change,provision} from './lab.mjs'
import {setTimeout as sleep} from 'node:timers/promises'
import assert from 'node:assert/strict'
await lab(async()=>{
 await start(8282,'db',['-e','ADMIN_EMAIL','-e','ADMIN_PASSWORD'])
 const admin=await change(process.env.ADMIN_EMAIL,process.env.ADMIN_PASSWORD,secret())
 const owner=await provision('teste',admin,secret())
 const db=docker('compose','ps','-q','db')
 const name=id+'api'
 await sleep(5500)
 const healthy=docker('inspect','-f','{{.State.Health.Status}}',name)
 console.log('PORT 8282 HTTP 200, Docker',healthy)
 docker('pause',db)
 let status=0,elapsed
 const begin=performance.now()
 try{status=(await fetch(base+'/health',{signal:AbortSignal.timeout(6500)})).status}catch{}finally{elapsed=performance.now()-begin;docker('unpause',db)}

 console.log('pause',status,Math.round(elapsed))
 await api('/auth/me',owner)
 assert.equal((await fetch(base+'/health')).status,200)
 const {ticket}=await api('/events/tickets',owner,null,null,'POST')
 const stream=await fetch(base+'/events/stream?ticket='+ticket,{headers:{Origin:'http://localhost:3100'}})
 assert.equal(stream.status,200)
 await stream.body.getReader().read()
 const t=performance.now()
 docker('stop','--time','45',name)
 const ms=performance.now()-t
 console.log('SIGTERM ms',Math.round(ms))
 const logs=docker('logs',name)
 const categories=[ticket,owner,admin,process.env.JWT_SECRET,process.env.DB_PASSWORD,process.env.ADMIN_PASSWORD]
 const leaks=categories.filter(marker=>logs.includes(marker)||logs.includes(encodeURIComponent(marker))).length
 console.log('Marcadores encontrados na API',leaks)
 assert.equal(leaks,0)
 assert(!/timeout per shutdown phase|failed to shut down|ticket=|Authorization: Bearer|Set-Cookie:/i.test(logs))
 assert.equal(docker('inspect','-f','{{.Config.User}}',name),'10001:10001')
 assert.notEqual(docker('inspect','-f','{{.State.ExitCode}}',name),'137')
 assert(elapsed<4000 && ms<30000 && status===503 && healthy==='healthy')
})

~~~~~

## scripts/restaurar-banco.ps1

SHA-256 08DAE62BD5BC3945926ADEF7F855F901B9EBF58CDA4FC2242B94B75E9A7D912A

~~~~~
#Requires -Version 7.0
param([Parameter(Mandatory)][string]$Server,[Parameter(Mandatory)][string]$Database,
    [Parameter(Mandatory)][string]$User,[Parameter(Mandatory)][string]$EnvironmentName,
    [Parameter(Mandatory)][string]$PassFile,[Parameter(Mandatory)][string]$Directory,
    [ValidateRange(1,65535)][int]$Port=5432,[string]$Network='bridge',[switch]$Native,[switch]$Managed)
. "$PSScriptRoot/postgres.ps1"
$work=$Directory
$m=Get-Content -LiteralPath "$work/manifest.json" -Raw | ConvertFrom-Json
$file=Get-Item -LiteralPath "$work/database.dump"
if ($m.format -ne 1 -or !$m.build -or !$m.environment -or !$m.server -or !$m.database -or !$m.port -or
    !$m.snapshotUtc -or !$m.finishedUtc -or $m.version -notmatch '^17\d{4}$' -or $m.client -notmatch 'PostgreSQL\) 17\.' -or
    $m.bytes -ne $file.Length -or $m.sha256 -cne (Get-FileHash -LiteralPath $file.FullName -Algorithm SHA256).Hash) {
    throw 'Manifesto ou SHA-256 inválido.'
}
if ($m.environment -eq $EnvironmentName -or ($m.server -eq $Server -and $m.port -eq $Port -and $m.database -eq $Database)) { throw 'Origem e destino ambíguos.' }
Test-Server | Out-Null
if ((Invoke-Query "select count(*) from pg_class where relnamespace not in (select oid from pg_namespace where nspname like 'pg_%' or nspname='information_schema')") -ne '0' -or
    (Invoke-Query "select count(*) from pg_extension where extname <> 'plpgsql'") -ne '0') { throw 'Destino ocupado.' }
$options=$connection+@('--single-transaction','--exit-on-error')
if ($Managed) { $options+=@('--no-owner','--no-privileges') }
Invoke-PgClient pg_restore ($options+@('database.dump')) | Out-Null
Invoke-Query 'analyze' | Out-Null

~~~~~

## scripts/testar-dr.ps1

SHA-256 7C993146A7DD55380F2A0985175F76CDD081BEC5E8F7ABE0B0B9AA2AF3FB2914

~~~~~
#Requires -Version 7.0
$ErrorActionPreference='Stop'
Push-Location "$PSScriptRoot/.."
try {
    node scripts/dr.mjs
    if ($LASTEXITCODE) { throw 'Prova DR reprovada.' }
} finally { Pop-Location }

~~~~~

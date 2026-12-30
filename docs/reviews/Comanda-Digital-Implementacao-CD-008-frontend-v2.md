# Revisão externa do CD-008 · frontend · v2 · 30/12/2026

Reavalie as ressalvas da primeira revisão. Confira a preservação do 409 TABLE_IN_USE, o encerramento sem consumo, os bloqueios síncronos, a navegação, a pizza zerada, a auditoria, a privacidade, as disputas com o turno e o comportamento dos sinais SSE conforme a camada. Revise em pt-BR a implementação de transferência de mesa e cancelamento por quantidade como líder técnico. Compare os critérios 01–14 aplicáveis a esta camada com a especificação v2 e os ajustes CD8-01 a CD8-06. Diferencie defeito reproduzível, risco de operação e lacuna de teste.

Examine a allowlist e os contratos do BFF, a proteção antes do streaming, as assinaturas e o bloqueio síncrono de ações, inclusive em resposta REST atrasada. Confira a recuperação da intenção, a sacola, o conteúdo operacional sem preços, o painel, teclado e foco, acessibilidade móvel e a impressão sem motivos internos.

Estão fechados o funcionamento online em réplica única, o histórico imutável, a pausa integral do item, o bloqueio de qualquer parcela durante pendência, a exceção motivada de gestão em entregue e a proibição de cancelamento após pagamento. Respeite o limite do CD-008. Permanecem em aberto a retenção de idempotência, o volume que exige paginação do histórico da comanda e o custo que justificaria materializar saldos.

Responda com achados por gravidade. Para cada um indique arquivo, trecho, evidência, cenário, impacto, recomendação e teste de regressão. Liste as provas ausentes e conclua com parecer de aprovação, aprovação com ressalvas ou bloqueio.

---

## Inventário dos originais em UTF-8 com finais LF e SHA-256

- AGENTS.md — 58e50a1705413f7c5d86dfaf00b035dfdffb81b3e6c7411fe4c85edc9bbfec6b
- README.md — 8bb34572b9e0199f95ec0c64c9dd5b3a620927b941e77b261b456130e619d905
- .github/workflows/ci.yml — 83e2ff1ca40bdb218e7b29e20c0a67f6c5f26235b35fe9ecf4003de689abb08c
- docs/slices/CD-008.md — dc7d876e792f0478955cee7927d177a939bb8d66fbfe82d49c535bbf4562875d
- docs/slices/CD-008-medicoes.md — dda8fb6c44d86ca335d1ff47145055ce140afd5596f692da201a513da88d6ca7
- docs/ARCHITECTURE.md — 12f499e3882c2352063ea27a51583e6fae0d0d4a2fa2436470457a4b30081d1d
- docs/DOMAIN_AND_RULES.md — 8d94d4b33b5308e8a1078d9747f27522e4e24c1a9922e47313b21f3ef47cb1b0
- docs/SLICES.md — 6c66e09a3706564d0019310a353c68b94f1ba0e4100c19c7d8384112e8b67dc8
- docs/DESIGN_SYSTEM.md — a193a467aee1fff640c7be14b3a307909c350c4f31d634cd8804c2cc18ce3cc5
- testar-e2e.ps1 — 9937804c90e3778d0968d97e0944c99dea9a8aca5614717d0c339e2d9e791586
- comanda-digital-frontend/package.json — ecfec6f9eb05d15f4b6a8593ff6a92b2342b87c352de0f5dc213622cab13d884
- comanda-digital-frontend/playwright.config.ts — 108b82724d3b781aae856e76e44428cae560e6ee4c3312f5e62ee5c6bc77d233
- comanda-digital-frontend/src/access.ts — 9f240f37f0cbb4e34144288f130a9da4072b24c50c9121ee8712f639a057a442
- comanda-digital-frontend/src/components.tsx — e16fea01f85ecbd104695495fcd812b391987810bb301b7cf9861868d45990e6
- comanda-digital-frontend/src/contracts.ts — ba1d65886014263f1daf98b05e4bd45af86878f3471adeefdafddff1e7644d97
- comanda-digital-frontend/src/operation-contracts.ts — 88dd93c6f8d9f1b6ce128f035fc7676e2cb4350c0e2e63afe8c25e8de842f22a
- comanda-digital-frontend/src/proxy.ts — 58499d2227bd22cc4a5ebd1ab83e0c5c83de504891401f6a9051e91d97ea0122
- comanda-digital-frontend/src/session.ts — 9d53e4559516b1d742964d84945107b12af2c050e7e6563701eb218031e3963c
- comanda-digital-frontend/src/store-contracts.ts — c33152c94650c138e0491be8a5d04d8450e150e87ba536ba3c4280eab6da9d01
- comanda-digital-frontend/src/app/shell.css — ed68c7a89f589a796563672fef3f514e1173c8afa4412f0cb101267760e2dd5a
- comanda-digital-frontend/src/app/style.css — e02027a493943afa80d12eb4fc1baa07bcf6374dad3573364544e5574b969888
- comanda-digital-frontend/src/components/shell.tsx — ebb400854ddbd0fc103a91be626c2a5c204dcbe7a514a7ffb112545d8692de54
- comanda-digital-frontend/src/operations/adjustments.tsx — 9d9242aeb094f1aeb9878535114f6796dd28ab67035660046b98317972f9cdd9
- comanda-digital-frontend/src/operations/alerts.tsx — 295e8ea10c63751cd503f3c62a9fe9f8217098d09896587b60777140631f8c5a
- comanda-digital-frontend/src/operations/cart.tsx — 374877c0df0961871de0e6b44f0a3a12c41f3480201cd843e14ef220c25981c4
- comanda-digital-frontend/src/operations/channel.ts — 41fe06e0b44241e72a0b4256fa22137bd263a2b36d32c77ae1a3eed2b359149d
- comanda-digital-frontend/src/operations/checkout.tsx — 88a80fe1f1e462a5a0dba99f1da5045a9707a8ece1237be409903f0e3fb1a389
- comanda-digital-frontend/src/operations/detail.tsx — 30555835c291cd01366183c82a9cf047290204762cc707554aced57124208cb5
- comanda-digital-frontend/src/operations/live.tsx — e9aca4754e3db69b6a8b842aaf153f9ffc16533e19c3b896999bcb4a91c48988
- comanda-digital-frontend/src/operations/menu.tsx — 5c96fd22f4e636b90d4e2988791f0afcbea5afa62ae558f1a36220459cc5030a
- comanda-digital-frontend/src/operations/model.ts — d070bcfea682b28698acc9d65728308922879e8ab3c8f59da70463e65c1ce6b2
- comanda-digital-frontend/src/operations/operations.css — 33fbf8e329e1f46c1ddc7c6d8c480db42b066c13a6b602318ce98fb4277a7164
- comanda-digital-frontend/src/operations/pizza-sheet.tsx — d57608422c3fe71d509799d5a922b3a4dded1ac95101977267dcc33a0b1ec1a2
- comanda-digital-frontend/src/operations/pizza.ts — e970fa4bab937a25cdda285f3c5309119f5f5647f603a01fa245b7180649eb44
- comanda-digital-frontend/src/operations/print.tsx — 87727081dca4f3376bb0090d6dda551b7391534c364e177e612ea39f0cc9bfbe
- comanda-digital-frontend/src/operations/register.tsx — 1df288d8e4d72cea3978e4671aa1baaeb75a59834baa9d11b1aa322dc53bc1bb
- comanda-digital-frontend/src/operations/settlement.ts — 32b237e899285e74686db57e19e7574e78e40461c539440b0a3c9c2fbaac0b17
- comanda-digital-frontend/src/operations/workstation.tsx — 0d2bcb2cbd33c92a8f57f4093102f5ec047f4d46ffc944c9033a4ee9389b184a
- comanda-digital-frontend/src/app/caixa/page.tsx — edc01934500494ea16993fcbcca57600b4a28293f53ba5110a94a2470a5b744e
- comanda-digital-frontend/src/app/cozinha/page.tsx — 09189488274c18ec6b8f9b536305bd5caad8cfca32b418e985d86a4f36e73608
- comanda-digital-frontend/src/app/gestao/history.tsx — 457d4280fb6dd3822727d724f46b3703724ff3759d996c5b7887fdf7092e61ea
- comanda-digital-frontend/src/app/gestao/model.ts — da4921615e25155536e82eebac0ff2a74e1ef4d395e3addd6fb85f0d43019ba7
- comanda-digital-frontend/src/app/salao/page.tsx — 8b6e98ee992ddedfab19d8be073fc5b0a7af475684d9e3ce5cc53adc83b417b8
- comanda-digital-frontend/src/components/ui/index.tsx — 5b1b3bdbbffa31cae66a8cce57612ff901ee2a25c6ebff7fd98b889c42494653
- comanda-digital-frontend/src/components/ui/modal.tsx — fe68348e465b87cecade4575cbadd5b372e18e6542561103d5ae96a5639a8bbb
- comanda-digital-frontend/src/app/api/[...path]/route.ts — d17f25a22ec87a2b7a30ce4b4dd3d2f51b5357b204ae22389dd5f5092f5085b6
- comanda-digital-frontend/src/app/gestao/cancelamentos/page.tsx — 42537df1d305fef44c12eb618d776eedb1515190b404f4c8b6f2a03353cb4928
- comanda-digital-frontend/tests/access.test.ts — 0ac049f790d5aac6cb07131a15d2af9215c31514486c5010adee3c86b82233eb
- comanda-digital-frontend/tests/checkout.test.tsx — 00d4c4bfb894c6668c459b7ff1183cc9027a9467ad53a68bce762c1df799110c
- comanda-digital-frontend/tests/events.test.tsx — 74ae20af64595f5c87230279e7e800f6c7040385ac5cb57f43d247f9b354c60c
- comanda-digital-frontend/tests/live.test.tsx — 6c4ca6563cbe29823c0fc293e6d9aa29f06d0a317d221b49b33fa96ca2855b9c
- comanda-digital-frontend/tests/operations.test.ts — e3fabda1b94af4660e003967d3a7abd9898a61b42e289c0cbdf98d588fdf520e
- comanda-digital-frontend/tests/pizza.test.ts — 0f4e2d2392d73c5455435ef36f8d26bf52ce1e54599495665362138f0481636a
- comanda-digital-frontend/tests/workstation.test.tsx — bf90f111dbc652d01986ef40127b57f814cdf5f10a3a6b4eb7043a58e05cd365
- comanda-digital-frontend/tests/e2e/ordering.ts — 8d9981973246ad0ecee4f85e84922aa7b47421b4ee38146dbdc40e4305858578
- comanda-digital-frontend/tests/e2e/session.spec.ts — 23d6a966cb4d50f07072f9da56a298a603841136bcb4eabcdeb1eac8e2a237f0
- comanda-digital-frontend/tests/e2e/store.ts — 6bb0e38cb58a654e78b90ad04e2812b5ecaa83efae80d1831d6a2e20067bb94d

## AGENTS.md

~~~~~~md
# Comanda Digital

Sistema web para atendimento em restaurantes. Cada unidade é um tenant. Para decisões vigentes, consulte [arquitetura](docs/ARCHITECTURE.md), [domínio](docs/DOMAIN_AND_RULES.md) e [roadmap](docs/SLICES.md).

## Revisão externa

- Em cada entrega para revisão de arquitetura, especificação, implementação ou análise técnica, gerar um Markdown consolidado em `docs/reviews/` e fornecer o link direto no chat. Usar nome descritivo com o slice ou tema e distinguir novas versões.
- Abrir o arquivo com um prompt em pt-BR pronto para a outra IA. Indicar objetivo, escopo, decisões fechadas, questões em aberto e formato da resposta. Solicitar achados por gravidade, evidências, impacto, recomendações e parecer.
- Separar o prompt do material com uma linha horizontal. Preservar o texto original dos documentos incluídos e verificar a integridade. Não incluir outros pacotes de revisão na consolidação. Os arquivos em `docs/reviews/` representam o material da data da entrega.

## Limites de trabalho

- Implementação autorizada apenas para a [especificação CD-008](docs/slices/CD-008.md). Não criar ADRs ou specs futuras nesta etapa.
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

~~~~~~

## README.md

~~~~~~md
# Comanda Digital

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

**Limites da evidência.** As verificações locais cobrem cenários dos critérios 01–14. Os planos isolam trechos de seleção e contagem. A amostra não mede carga sustentada, memória de históricos extensos ou todas as combinações possíveis de concorrência. Impressoras físicas, prévia nativa e paginação de documentos longos aguardam homologação. O workflow CD-008 repete as verificações no GitHub Actions a cada push e pull request.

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

O Flyway aplica as migrations até a V7 na partida. A V7 preserva as linhas enviadas e cria os históricos de transferência e cancelamento. A V6 cria os turnos e preserva a quitação anterior. A V5 adiciona o catálogo de pizzas e preserva os itens anteriores como SIMPLE. A V4 adiciona comandas, lotes, itens, pagamentos e reservas de idempotência sem criar consumo retroativo. Em bases V1 o nome cadastral é preservado, o de exibição recebe o nome sem espaços nas pontas e o slug recebe `unit-<uuid>`. O fuso inicial é `America/Sao_Paulo`. Os horários de criação e edição refletem a migração, pois os originais são desconhecidos. Confira os fusos antes da operação. A V3 inicia a revisão de cadastro das contas em zero e preserva os dados da V2, inclusive a versão de autenticação. Não há criação retroativa de proprietários ou eventos.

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

~~~~~~

## .github/workflows/ci.yml

~~~~~~yml
name: CD-008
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
      - name: Ambiente descartável, reinício e jornadas em celular, tablet e desktop
        shell: pwsh
        run: ./testar-e2e.ps1

~~~~~~

## docs/slices/CD-008.md

~~~~~~md
# CD-008 — Transferência de mesa e cancelamento por quantidade

**v2 aprovada para implementação com CD8-01 a CD8-06.** Base local `0a15e21`. Este documento define mudanças sobre CD-004 a CD-007. Os contratos não mencionados continuam vigentes.

**Jornada de referência.** Transferir a comanda da mesa 01 para 12 com uma sacola local e três refrigerantes de R$ 6,00 em preparo. Solicitar a retirada de um. A cozinha pausa a linha inteira, o caixa mostra R$ 18,00 e suspende o recebimento. Após aprovação, preparar dois, cobrar R$ 12,00 antes do serviço e preservar o lançamento de R$ 18,00. Repetir com rejeição e conferir três unidades no estágio anterior.

## Responsabilidades

| Fronteira | Entrega |
| --- | --- |
| identity e tenant | Validar conta, versão de autenticação, papel e unidade ativos em cada acesso. Estabilizar o ator real nas escritas |
| ordering | Transferir a raiz, registrar e decidir solicitações, derivar quantidades, subtotais e impedimentos, guardar histórico e proteger avanço e entrega em Items |
| kitchen | Projetar a fila dos itens de ordering e delegar avanço com a mesma guarda. Sem fila persistida paralela |
| billing | Coordenar turno, autorização, saldo e pagamento na mesma transação com os serviços de ordering. Sem escrita em repositório alheio |
| audit e shared | Autoria e correlação transacionais, reserva e replay, erros públicos, sinais após commit |
| Next.js e BFF | Contratos fechados, navegação por perfil, confirmação, recuperação de intenção, reconciliação e impressão |

G = OWNER e MANAGER. S = G + WAITER, K = G + KITCHEN, C = G + CASHIER. Qualquer S local atende comandas de colegas. ADMIN sem operação ou stream. Sem mudanças de catálogo ou reporting.

## Persistência

Aplicar `V7__transfers_and_cancellations.sql`. Flyway incremental sobre PostgreSQL 17, V1–V6 imutáveis, Hibernate em validate. Nenhum recálculo, preenchimento ou descarte de linhas anteriores. Histórico vazio implica zero cancelado. Preservar triggers V5/V6, inclusive `protect_order_history()` e congelamento do serviço.

Ambas as tabelas têm id uuid PK gerado no servidor, tenant_id uuid NOT NULL REFERENCES tenant(id) e UNIQUE (tenant_id, id). Demais IDs e autores uuid, instantes timestamptz finitos obtidos no banco após as esperas. Tudo NOT NULL salvo indicação. Cada referência local X → P significa FOREIGN KEY (tenant_id, X) REFERENCES P(tenant_id, id), imediata, sem cascata. Todo autor referencia user_account, inclusive decided_by quando presente. Sem DELETE físico ou TRUNCATE.

### table_transfer

- order_id → customer_order, from_table_id e to_table_id → dining_table, CHECK (from_table_id <> to_table_id), transferred_by, transferred_at. Guardar também from_label e to_label varchar(50) não brancos lidos sob lock para sobreviver a renomeações. reason varchar(250) nullable. A origem, o destino e o ator já explicam a movimentação usual, por isso o motivo é opcional.
- Guardar order_version bigint positiva após a troca, UNIQUE (tenant_id, order_id, order_version). Ordenar por essa revisão mesmo com relógio regressivo. Trigger imutável BEFORE UPDATE OR DELETE OR TRUNCATE FOR EACH STATEMENT.

### cancellation_request

order_item_id → order_item. A cadeia composta imutável item → order_batch → customer_order determina uma única comanda. Não duplicar order_id. Resolver e conferir a cadeia inteira pelo tenant em toda mutação. quantity integer CHECK entre 1 e 999, reason varchar(250), status text, delivered_exception boolean, requested_by, requested_at, decided_by e decided_at anuláveis, decision_reason varchar(250) anulável, version bigint. Para todos os motivos presentes exigir 1–250 caracteres, rejeitar brancos no serviço e CHECK estrito da V6 (<> '' AND !~ '^[[:space:]]|[[:space:]]$|[[:cntrl:]]') em table_transfer.reason, cancellation_request.reason e cancellation_request.decision_reason quando presentes.

CHECK disjuntivo fechado com presença e ausência explícitas, inclusive IS NOT NULL antes de comparações anuláveis. Em qualquer decisão exigir decided_at >= requested_at, usando o maior entre o instante atual e requested_at.

| status | delivered_exception | version | decided_by e decided_at | decision_reason |
| --- | --- | --- | --- | --- |
| REQUESTED | false | 0 | ambos nulos | null |
| APPROVED | false | 1 | ambos presentes | null |
| REJECTED | false | 1 | ambos presentes | obrigatório |
| APPROVED | true | 1 | iguais ao autor e instante do pedido, presentes | null |

Trigger BEFORE INSERT OR UPDATE por linha. Inserção aceita apenas REQUESTED ou a exceção já aprovada. UPDATE exige OLD REQUESTED e NEW APPROVED ou REJECTED, versão 0 → 1. Comparar com IS DISTINCT FROM todos os campos fora de status, decided_by, decided_at, decision_reason e version, inclusive exceção e chaves. Rejeitar reescrita terminal mesmo idêntica. Bloquear DELETE e TRUNCATE por trigger BEFORE por instrução.

Índice único parcial `uq_pending_cancellation` em (tenant_id, order_item_id) WHERE status = 'REQUESTED'. Indexar também (tenant_id, order_item_id, status) para somas e histórico, (tenant_id, requested_at, id) parcial de pendentes e (tenant_id, decided_at, id) parcial de terminais. Usar predicados compatíveis nas consultas.

## Invariantes e comandos

Para cada item, cancelled_quantity é a soma apenas de APPROVED, com zero na ausência. valid_quantity = quantity − cancelled_quantity. requested_quantity é a quantidade do único REQUESTED ou zero. Exigir sempre 0 ≤ cancelled_quantity ≤ quantity e 0 ≤ requested_quantity ≤ valid_quantity. O serviço recalcula após travar o item e testa também o resultado pretendido antes de gravar. Na aprovação normal substituir a reserva pela baixa uma única vez. Violação prévia implica abortar e sinalizar erro interno, nunca truncar a soma.

O índice garante exclusividade da pendência. O limite acumulado, a correspondência com o estágio, as permissões e a exclusão mútua com pagamento dependem do protocolo transacional do serviço. CHECK de linha não valida somas concorrentes. Evitar trigger que volte de solicitação a item ou raiz em ordem inversa. Escritas SQL avulsas podem violar essas regras e ficam fora dos caminhos suportados.

### Transferir mesa

S em TABLE OPEN, inclusive com cancelamento pendente. Conferir mesa atual, revisão e rótulos vistos. Exigir destino ativo distinto e FREE, sem TABLE OPEN ou CLOSING. Atualizar table_id e version na raiz e inserir histórico, auditoria e sinal interno juntos. A origem fica FREE no commit e pode ser reutilizada. Destino OCCUPIED. Nenhuma escrita de estado em dining_table. Manter UUID, número, lotes, produção, pendências, autoria e rascunhos por unidade, conta e orderId. Histórico mostra os rótulos de cada troca, cartões mostram o atual.

### Solicitar e decidir

1. Para TABLE e COUNTER exigir OPEN ou CLOSING sem qualquer payment CONFIRMED. Aplicar na solicitação, na exceção e novamente na decisão. Um parcial basta para impedir cancelamento. Os caminhos válidos nunca deixam uma pendência em comanda paga ou final.
2. S solicita de 1 até validQuantity em PENDING, IN_PROGRESS ou READY, com motivo. Havendo REQUESTED, bloquear nova solicitação e pausar **toda a linha**, inclusive unidades não solicitadas. Outros itens continuam. ADVANCE_ITEM e DELIVER_ITEM falham enquanto pausada.
3. G decide a quantidade inteira solicitada uma vez. Pode decidir o próprio pedido, sem impor segundo gestor no turno. REJECT exige justificativa para o solicitante, retoma o estado anterior sem mexer na cobrança. APPROVE reduz a quantidade válida. Nova solicitação após decisão exige nova intenção e saldo de unidades.
4. DELIVERED exige G, confirmação explícita de exceção e motivo. No mesmo REQUEST_CANCELLATION inserir APPROVED com delivered_exception=true. Uma decisão gerencial basta porque não há preparo a pausar. Perde-se revisão por outro operador, compensada por confirmação nominal e registro de autor, quantidade e motivo. Nunca converter automaticamente um pedido comum em exceção quando a entrega vence a corrida.
5. Preservar quantity, unit_price_snapshot, total_price_snapshot, composição, production_status e todos os marcos e autores de produção durante cancelamentos. Quantidade positiva mantém o estágio e a posição na fila correspondente. Zero remove de KDS e Prontos, impede avanço, entrega e novo pedido e exclui a linha das pendências de produção, inclusive do override. Preservar a linha no consumo histórico. Não sintetizar DELIVERED.

| Efeito confirmado | customer_order.version | order_item.version | cancellation_request.version |
| --- | --- | --- | --- |
| TRANSFER_TABLE | +1 | igual | igual |
| REQUEST_CANCELLATION normal | +1 | +1 | nasce 0 |
| DECIDE_CANCELLATION, qualquer resultado | +1 | +1 | 0 → 1 |
| REQUEST_CANCELLATION excepcional | +1 | +1 | nasce 1 |
| ADVANCE_ITEM ou DELIVER_ITEM | igual | +1 | igual |

Cada incremento ocorre uma vez por comando efetivo. Recusa, rollback e replay não incrementam. Invalidar a raiz mesmo na pausa e retomada impede confirmar pagamento antigo após uma rejeição. A revisão do item protege o preparo em voo. O custo é reconfirmar também intenções sobre outros itens da mesma comanda.

### Consumo, conta e pagamento

Definir uma projeção comum em ordering. validTotalPrice = unit_price_snapshot × validQuantity em BigDecimal exato, subtotal = soma dos valores válidos uma vez por item, vazio = 0.00. Pizza usa o unitário completo congelado. Preservar totalPrice original e nunca somar filhos, reprecificar ou arredondar componentes novamente.

- Substituir a soma original em OrderViews (lista e detalhe), Orders.subtotal, Orders.pending, transições, resposta e limite de SEND_BATCH, cálculo de billing e impressão. SEND_BATCH em OPEN pode coexistir com pendência. Testar subtotal válido ainda cobrado + lote ≤ 999999999999999999.99, senão 409 ORDER_LIMIT_EXCEEDED. A soma histórica bruta pode ultrapassar esse teto.
- REQUEST_BILL permite OPEN com subtotal positivo mesmo pausada, sem liquidar. REOPEN_ORDER segue CD-004 sem pagamento. Zerar não altera automaticamente OPEN ou CLOSING. Sem consumo válido e sem pagamento permitir CANCEL_EMPTY_ORDER por S com motivo, inclusive de CLOSING, liberando a mesa. Recusar pedido de conta e recebimento a zero. Todas as unidades têm preço positivo.
- CONFIRM_PAYMENT, inclusive parcial, COUNTER, garçom autorizado e exceção de preparo, verifica pendência em **qualquer** linha sob raiz antes de calcular a parcela ou congelar serviço. Bloqueio absoluto mesmo que a linha esteja READY. Após liberação manter CD-007, inclusive turno, preferência, expectativa de taxa, HALF_UP no serviço sobre subtotal válido, trio congelado na primeira parcela, total até 2M com M igual ao teto do subtotal, saldo menos aplicado, troco e conferência. Sem alteração retroativa.
- Na quitação TABLE, conferir novamente a soma válida e considerar exclusivamente PENDING e IN_PROGRESS com validQuantity > 0 para PRODUCTION_PENDING e IDs auditados na exceção G. Manter OVERRIDE_NOT_APPLICABLE se desnecessária. Balcão pago e mesa quitada por exceção continuam na fila pelas unidades válidas independentemente do estado financeiro.

## Contratos Spring e BFF

Caminhos Spring abaixo. No Next.js acrescentar /api. Incluir /cancellations nos filtros de private, no-store e 404/405 de Security.java. Spring Security nega por padrão, valida sessão, troca obrigatória e papel da rota antes do corpo. Tenant, conta e correlação do servidor. BFF com cd_session HttpOnly, SameSite=Lax, Path=/ e Secure em produção, Bearer somente no servidor, Origin único e exatamente APP_ORIGIN nas mutações. Permitir só métodos, rotas, parâmetros, cabeçalhos e projeções declarados. Sem redirecionamento upstream. Cache-Control: private, no-store inclusive em erros. Limpar cookie apenas em 401 de sessão.

POST sem query, um Idempotency-Key UUID v4 variante RFC em formato 8-4-4-4-12. Verificar versão e variante explicitamente nas duas camadas para as novas operações, pois Idempotency.read atual só confere formato. Manter compatibilidade das antigas. application/json UTF-8, até 128 KiB reais em ambas, inclusive sem Content-Length. Objeto fechado, sem nulos de entrada, campos extras, duplicatas, coerção, frações, expoentes ou tokens residuais. BFF valida o observável e encaminha texto original. Spring arbitra sintaxe, duplicatas e léxico com StrictJson e records validados.

IDs UUID canônicos, revisões inteiras 0–9007199254740991, quantity inteira 1–999, enums exatos, booleano literal. Motivos sem controles, rejeitar espaços externos no Spring e BFF com 400 VALIDATION_ERROR (somente a UI chama .trim() antes do envio), validar 1–250 pontos de código, calcular hash e persistir. Rótulos esperados exatos, 1–50 caracteres. Instantes UTC ISO 8601, valores strings decimais não negativas com duas casas, number string de nove dígitos. Campos obrigatórios salvo ? na entrada. Na resposta manter chaves anuláveis com null.

### Comandos e respostas exatas

| POST | Acesso e operação | Corpo na ordem canônica | Resposta |
| --- | --- | --- | --- |
| /orders/{orderId}/transfers | S · TRANSFER_TABLE | version, fromTableId, toTableId, expectedFromLabel, expectedToLabel, reason? | 201 Transfer |
| /orders/items/{itemId}/cancellations | S · REQUEST_CANCELLATION | orderId, orderVersion, itemVersion, quantity, reason, deliveredException | 201 Result |
| /cancellations/{requestId}/decision | G · DECIDE_CANCELLATION | orderId, itemId, orderVersion, itemVersion, version, decision, decisionReason? | 200 Result |

version de transferência é da comanda, de decisão é da solicitação. deliveredException=true exige G antes da reserva e do replay. Exigir true somente para DELIVERED, false nos demais. decision = APPROVE sem decisionReason ou REJECT com decisionReason. Decidir por requestId e conferir itemId e orderId, jamais escolher a pendência atual por aproximação.

| Projeção | Campos exatos |
| --- | --- |
| Transfer | transferId, orderId, orderVersion, fromTableId, fromLabel, toTableId, toLabel, transferredBy, transferredByName, transferredAt, reason anulável |
| Request | requestId, itemId, quantity, reason, status, deliveredException, requestedBy, requestedByName, requestedAt, decidedBy, decidedByName, decidedAt, decisionReason, version, com nulidades da V7 |
| Result | orderId, orderVersion, itemVersion, validQuantity, cancelledQuantity, request (Request) |
| Pending | quantity |
| PanelRow | orderId, number, serviceType, tableLabel, customerLabel, orderVersion, itemVersion, productName, itemType, pizza (operacional sem preços como em KDS e Prontos, omitida em SIMPLE), notes anulável, productionStatus, quantity, validQuantity, cancelledQuantity, request (Request) |

Preservar UUIDs para auditoria e nunca exibi-los na UI. Resolver nomes string (decidedByName anulável) na mesma consulta com JOIN para autor e LEFT JOIN para decisor em user_account por (tenant_id, id), inclusive OWNER visto por MANAGER, WAITER ou CASHIER e contas desativadas. Hidratar composição apenas dos itens da página em conjunto. Em Result e Transfer devolver revisões resultantes. Em PanelRow usar identificação atual com rótulo inaplicável nulo, quantity original, estágio e revisões atuais. O histórico da decisão reside em Request.

### GET 200

- G em /cancellations, query bucket=PENDING ou bucket=HISTORY (padrão PENDING), page e size. PENDING apenas REQUESTED por requestedAt, requestId crescentes. HISTORY apenas APPROVED e REJECTED, inclusive exceções, por decidedAt e requestId decrescentes. Envelope items de PanelRow, page, size, totalElements. Padrões 0 e 20, limites 0–21474836 e 1–100. Recusar filtros extras e repetidos. Sem GET por cartão.
- /orders/tables?state=FREE de S mantém somente mesas ativas paginadas. /orders de S ou C mantém filtros e resumo CD-004, com subtotal válido e **hasPendingCancellation** booleano da comanda.
- /orders/{orderId} de S ou C mantém detalhe integral CD-007 sem query, inclusive finais. Acrescentar tableId (null em COUNTER), hasPendingCancellation, transfers de Transfer por orderVersion crescente e cancellations de Request por requestedAt, requestId crescentes, ambos arrays completos inclusive vazios. Cada linha mantém dados CD-006 e acrescenta validTotalPrice e a extensão abaixo. canReceive exige também ausência de pendência. Antes do primeiro pagamento conservar serviço a definir, total igual ao subtotal e simulação local. Manter regras especiais de CANCELLED e legado.
- Extensão obrigatória por item de consumo, /kitchen/items (K) e /orders/ready-items (S) — validQuantity e cancelledQuantity inteiras 0–999, pendingCancellation null ou Pending com 1..validQuantity. quantity continua original. No consumo, associar histórico por itemId. A fila mostra PENDING e IN_PROGRESS, Prontos apenas READY, ambos com validQuantity positiva antes de contar e paginar, mesmo pausados. Preservar filtros, ordenação e composição operacional CD-006.
- Em cartões operacionais admitir **somente** a projeção fechada do CD-006 mais essa extensão. Usar SQL e DTO próprios sem selecionar preços, regras comerciais, pagamentos, situação financeira, histórico, motivos ou autores, inclusive para G. Validar recursivamente no BFF, inclusive composição e consistência das quantidades. Nenhum desses dados em HTML, erros ou stream de KITCHEN.

### Falhas e precedência

Envelope code, message em pt-BR e fields opcional de campos públicos. Preservar 400 VALIDATION_ERROR (inclusive mesma mesa, decisão malformada), 401 INVALID_SESSION, 403 FORBIDDEN, INVALID_ORIGIN ou PASSWORD_CHANGE_REQUIRED, 404 NOT_FOUND (inclusive alvo externo ou cadeia divergente), 405 método indevido no BFF, 413 PAYLOAD_TOO_LARGE, 415 UNSUPPORTED_MEDIA_TYPE, 500 INTERNAL_ERROR e 503 UNAVAILABLE inclusive projeção incompatível. Nunca ecoar entradas ou exceções.

Após autorização, entrada, reserva e eventual replay, em comando novo conferir escopo e aplicar as regras abaixo. Conflitos são 409 salvo indicação.

1. Transferência fora de TABLE OPEN dá INVALID_TRANSITION. Origem alterada durante a aquisição dá INVALID_TRANSITION. Revisão ou identificação vista divergente dá STALE_VERSION. Destino inativo dá TABLE_INACTIVE, ocupado dá TABLE_IN_USE.
2. REQUEST_CANCELLATION trava customer_order e order_item e valida a cadeia (404) antes das regras de estágio. WAITER sobre DELIVERED recebe 403 FORBIDDEN mesmo enviando false. Estado final dá INVALID_TRANSITION. Pagamento confirmado em ativa dá ORDER_HAS_PAYMENTS. Decisão sobre terminal ou exceção incompatível com estágio dá INVALID_TRANSITION. Nova solicitação sobre pendência dá CANCELLATION_PENDING.
3. Em avanço, entrega e pagamento autorizado com turno válido, priorizar CANCELLATION_PENDING sobre revisão defasada e override de produção. Depois da pausa, zero válido dá INVALID_TRANSITION em produção. Para as demais guardas aplicar STALE_VERSION antes de executar a transição e INVALID_TRANSITION para estágio ou consumo incompatível, inclusive quantidade acima da válida. Manter erros de turno e autorização CD-007. Reler e exigir confirmação renovada em conflito.

## Concorrência e ausência de ciclos

Uma transação curta READ COMMITTED por comando. Ordem comum tenant FOR SHARE ativo → user_account do ator FOR SHARE revalidado → reserva única em idempotency_record quando aplicável. Gestão de equipe mantém contas em ordem de UUID. A seguir, pular recursos dispensáveis sem voltar. UPDATE e SHARE abaixo indicam locks de linha. Usar ORDER BY id do PostgreSQL em conjuntos, nunca a ordenação assinada de UUID do Java.

| Caminho | Depois da reserva |
| --- | --- |
| TRANSFER_TABLE | Sem leitura preliminar, travar diretamente {fromTableId, toTableId} do corpo em dining_table por tenant_id ORDER BY id FOR UPDATE (duas linhas ou 404 NOT_FOUND), depois customer_order FOR UPDATE (ausente 404 NOT_FOUND) |
| REQUEST_CANCELLATION e DECIDE_CANCELLATION | customer_order UPDATE → order_item UPDATE da cadeia → na decisão, cancellation_request UPDATE por ID. Exceção segue a mesma ordem sem terceira linha existente |
| ADVANCE_ITEM e DELIVER_ITEM | Apenas order_item FOR UPDATE como lock de negócio |
| OPEN_ORDER e gestão de mesa | Mesa UPDATE antes de inserir TABLE ou conferir ocupação para desativar. COUNTER dispensa mesa |
| Conta, reabertura e encerramento vazio | Mesa se aplicável → raiz UPDATE |
| CONFIRM_PAYMENT | Turno SHARE → mesa se aplicável → raiz UPDATE → tenant_settings SHARE → somente na quitação TABLE itens UPDATE em UUID crescente |
| SEND_BATCH | Raiz UPDATE sem mesa → preferência SHARE se pizza → produtos, categorias, variações, tamanhos, sabores, opções e grades na ordem estável CD-006 → novos filhos |
| Movimento e fechamento de turno | Turno UPDATE, sem mesa, raiz ou item. Abertura disputa unicidade de turno, sem adquirir comanda |

**Leituras após espera.** Usar nova instrução após o lock para observar commits concorrentes. Na transferência validar TABLE OPEN e table_id = fromTableId (409 INVALID_TRANSITION sem terceira mesa), depois version, expectedFromLabel e expectedToLabel (409 STALE_VERSION) e toTable.active (409 TABLE_INACTIVE). Conferir ocupação do destino (409 TABLE_IN_USE) por EXISTS sem travar outra raiz. Não chamar Orders.acquire com includeTable=true depois de travar o par se isso puder descobrir terceira mesa. Nos demais fluxos que usam Orders.acquire(..., true), manter a comparação entre table_id preliminar e o travado. Se mudou, abortar integralmente com INVALID_TRANSITION, sem tentar travar a nova mesa sob raiz. Se houve ida e volta, a revisão detecta. Envio e cancelamento dispensam mesa e validam revisão. Nenhuma tentativa interna inversa.

**Pausa e cobrança.** Em Items.advance substituir a dependência exclusiva do UPDATE condicional atual por lock explícito seguido de nova consulta de pendência e soma. Manter atualização condicional por estágio e revisão. Não confiar em subconsulta no mesmo snapshot que esperou. Avanço vencedor muda versão e impede pedido antigo. Solicitação vencedora pausa inclusive entrega. Após rejeição um avanço enviado antes da pausa fica obsoleto. Em cancelamento conferir pagamentos após raiz e reler estágio, pedidos e somas após item. Em Payments.confirm, após autorização e estabilização do turno e raiz, consultar pendências antes de validar versão da parcela. Se pagamento vence, o cancelamento vê parcela ou estado final. Se aprovação vence, a parcela antiga fica obsoleta. Pagamento não precisa travar solicitações. Para quitação travar itens por ID em consulta sem GROUP BY e projetar quantidades em nova instrução sob os locks. Não manter locks durante rede, SSE, impressão ou confirmação humana.

**Prova para os caminhos da aplicação.** Uma espera circular precisaria de retorno a recurso anterior ou inversão entre pares do mesmo nível.

- A reserva concorrente espera antes dos recursos de negócio e seu titular não pede outra chave. Replay termina ali, salvo preferência do garçom no pagamento, sem retorno. Desativação espera a unidade antes das contas. Edição de preferência não adquire outros recursos depois dela. Catálogo não volta à venda. Fechamento de turno não pede raiz. Preparo encerra no item. Decisão encerra na solicitação. A raiz serializa pagamentos, envios, transferências e cancelamentos da mesma comanda.
- Duas transferências com interseção seguem a mesma ordem total, inclusive A→B contra B→A. Nenhuma troca de ocupantes é permitida. Abertura, troca e liberação disputam a mesa antes de alterar a associação. Assim, quando a unicidade parcial uq_active_table_order é verificada, o escritor da mesma vaga já terminou ou é a própria transação. Atualizações apenas de versão não mudam a chave ou a participação no índice. A unicidade de REQUESTED é disputada sob o mesmo item. Mapear 23505 apenas pelos índices conhecidos para TABLE_IN_USE e CANCELLATION_PENDING após rollback.
- Os KEY SHARE implícitos das FKs novas recaem em unidade e ator já estabilizados, nas duas mesas e raiz já próprias na transferência (inclusive FK da atualização de table_id), ou no item já travado na solicitação. Na decisão apenas o novo autor muda entre as FKs. Não rebuscar solicitante sob lock. Incrementos isolados de versão preservam vínculos e chaves referenciadas. Produção altera apenas estágio, versão, instante e autor já protegido. Pagamento referencia turno, raiz e ator estabilizados. Lote usa raiz, catálogo estabilizado e filhos próprios. Triggers de histórico não buscam pais adicionais. Auditoria não trava alvo de negócio. Assim nenhuma dessas dependências fecha o caminho de volta.
- A prova cobre esse protocolo e pressupõe IDs novos distintos. SQL externo, DDL e futuros escritores exigem nova análise. Esperas longas ainda podem reter mesa e turno. Medir com transações reais no aceite.

## Idempotência, autoria e tempo real

**Intenção.** Reutilizar Commands.run e Idempotency.Payload. SHA-256 dos bytes JSON UTF-8 compactos do record na ordem operation, target (único UUID do caminho), body tipado na ordem da tabela, UUIDs em minúsculas, números inteiros decimais, motivos validados sem alteração no servidor e opcionais omitidos representados internamente por null. Incluir todos os IDs, expectativas, versões, quantidade, modo e decisão enviados. Excluir identidade, chave, correlação e dados relidos. Fixar vetores sem mudar os hashes e respostas antigos.

UNIQUE (tenant_id, actor_id, operation, idempotency_key). Reservar com ON CONFLICT DO NOTHING. Após espera revalidar expiração e papel inclusive exigência G do modo excepcional e da decisão. Reler resultado em nova instrução. Hash divergente dá 409 IDEMPOTENCY_CONFLICT sem devolver dados. Uma intenção excepcional reapresentada como comum não acessa a resposta anterior. Mesmo hash autorizado retorna status e corpo originais antes das condições mutáveis, inclusive depois de entrega, decisão ou fechamento. Não derivar permissão de replay normal do estágio atual. Gravar resposta pública completa na mesma transação, sem reserva incompleta, segundo sinal ou auditoria duplicada. Qualquer falha anterior ao commit desfaz tudo e libera a chave.

**Auditoria.** audit_event inclui tenant, ator, papel, instante, ação, alvo e correlação do servidor. Usar reason próprio para motivo, nunca duplicá-lo em changes. Uma ocorrência por fato.

| Ação e alvo | changes permitidos | reason |
| --- | --- | --- |
| TABLE_TRANSFERRED · CUSTOMER_ORDER | transferId, fromTableId, toTableId, versão anterior e nova | opcional |
| CANCELLATION_REQUESTED · CANCELLATION_REQUEST | orderId, itemId, quantity, estágio, deliveredException=false, status resultante, revisões da raiz e item antes/depois | pedido |
| CANCELLATION_APPROVED ou CANCELLATION_REJECTED · CANCELLATION_REQUEST | mesmos IDs, quantidade, estágio, deliveredException, transição de status e versão da solicitação, revisões da raiz e item e validQuantity antes/depois | rejeição ou exceção obrigatória, aprovação comum null |

Exceção direta gera só CANCELLATION_APPROVED, sem REQUESTED fictício, com criação em APPROVED versão 1. Sem auditoria de consulta, recusa ou replay. Restringir motivos aos registros e respostas autorizados. Não registrar corpos, observações, motivos, credenciais, tickets ou tokens em logs, telemetria e mensagens de erro.

**SSE.** Publicar internamente na transação e distribuir somente AFTER_COMMIT por tenant, uma vez por eventId e conexão, mesmo para G. Cada change contém exatamente eventId, type, occurredAt e as referências da tabela. Ajustar simultaneamente validadores e assinaturas do cliente. Falha de distribuição não desfaz a operação.

| type | Canais | Referências | Invalidar quando montado |
| --- | --- | --- | --- |
| TABLE_TRANSFERRED | S, C | orderId | Mapa, destinos livres, ativos, consumo, painel e Prontos |
| QUEUE_LABEL_CHANGED | K | nenhuma | Toda fila se houver PENDING ou IN_PROGRESS válido na comanda transferida, inclusive pausado |
| CANCELLATION_REQUESTED, CANCELLATION_APPROVED, CANCELLATION_REJECTED | S, K, C | orderId, itemId, destination | Consumo, ativos, recebimento, pré-conta, painel, fila e Prontos conforme perfil |

Aplicar o mesmo filtro de quantidade ao aviso de renomeação de Tables. Painel também relê em mudanças de rótulo, estágio e revisão da raiz por outros comandos. Nunca incluir quantidade, decisão textual livre, dados do cliente, preço, autor ou informação financeira em change. Não tocar som de chegada nem marcar Novo em transferência, retomada ou decisão.

**T=0 ms é o tratamento local do aviso**, sem garantia de latência a partir do commit. Antes de debounce, renderização ou await, marcar visão afetada inválida e travar também o manipulador de submissão por referência síncrona. Para CANCELLATION_REQUESTED pausar cartão identificado de imediato. Mostrar “Cancelamento solicitado · consultando quantidade” até o GET autoritativo. Em qualquer mudança relevante bloquear confirmação aberta, inclusive pagamento no salão, avanço, entrega e decisão. Não confiar na ordem dos sinais nem liberar após resolver só uma entre várias pendências.

/gestao/cancelamentos é a primeira e única subpágina de gestão com Channel SSE e SyncStatus, substituindo a restrição CD-005 só nessa rota. Aplicar contingência a cada 5 s e bloqueio em T=0 ms na confirmação de decisão. Em affects() invalidar /cancellations para CANCELLATION_REQUESTED, CANCELLATION_APPROVED, CANCELLATION_REJECTED, TABLE_TRANSFERRED, TABLE_LABEL_CHANGED, ORDER_BATCH_SENT, BILL_REQUESTED, ORDER_REOPENED, EMPTY_ORDER_CANCELLED, PAYMENT_CONFIRMED, ORDER_CLOSED, ITEM_STARTED, ITEM_READY e ITEM_DELIVERED. No KDS limpar o marcador otimista “Cancelamento solicitado · consultando quantidade” assim que GET /kitchen/items autoritativo concluir sem nova invalidação pendente.

Manter CD-005, um stream por estação, ticket novo na reconexão, REST inicial e pós-open, invalidações agrupadas por até 150 ms, uma leitura em voo por visão e outra se invalidada durante a leitura. Descartar gerações antigas, corrigir página vazia e preservar foco. Comparar contexto congelado com leitura completa atual. Mudança exige nova revisão humana. Em erro manter bloqueio da confirmação invalidada, oferecer Atualizar e reconciliar no retorno à aba. Polling de 5 s apenas em contingência visível. Sem garantia de replay de sinal perdido. Autoridade final no servidor mesmo com desconexão ou POST já enviado.

## Consultas e custo

- Restringir por tenant em toda junção. Agrupar solicitações por tenant e item antes de juntar a linhas. Separar agregações de sabores, adicionais e pagamentos. Compartilhar a fórmula entre consultas e comandos sem carregar entidades por cartão. Em /orders paginar raízes antes de somar. Em KDS e Prontos filtrar elegibilidade antes de LIMIT e de totalElements, carregar composição apenas da página.
- Orçamentos além da autenticação e controle transacional, em REPEATABLE READ somente leitura nas projeções de múltiplas instruções. Até duas consultas por lista de mesas, ativos ou painel (página e contagem), três para fila ou Prontos, seis para detalhe (quatro do CD-007 mais dois históricos). Para o painel paginar solicitações antes de hidratar itens e agregar por IDs distintos. No detalhe usar mapas por itemId. Sem consulta adicional por solicitação ou lote. Transferência consulta existência na fila em conjunto. Cada guarda de pendência ou soma usa número constante de instruções, sem loop de locks por linha.
- Com I itens candidatos, R solicitações respectivas, F componentes, P parcelas e T transferências, montagem linear O(I + R + F + P + T) em volume lido com agrupamento por chave. Ordenação sem índice pode custar O(n log n). Contagem exata, filtros, OFFSET e agregação da fila podem percorrer mais que uma página. Históricos completos por comanda aumentam bytes e memória. Recalcular após cada uma de R decisões no mesmo item pode custar O(R²) acumulado. Medir antes de materializar saldos.
- Conferir EXPLAIN (ANALYZE, BUFFERS) em base de teste com rejeições repetidas, várias páginas, muitos zerados, pizza completa e múltiplas parcelas. Verificar índices V4–V7 por tenant, lote, pagamento e solicitação, contagem SQL, bytes, p95 e duração de locks sob disputa. Evitar varrer histórico de outras comandas para consultar uma só.

## Experiência em pt-BR

Seguir DESIGN_SYSTEM.md. Plus Jakarta Sans, tokens semânticos, números tabulares, reais pt-BR, rótulos exatos e número da comanda sempre visível. Reusar Shell, Button, Badge, Card, Modal, Input, Select, Toast, EmptyState e SyncStatus. Alvos ≥ 44 × 44 px, texto comum ≥ 4,5:1, estado também textual, diálogo rotulado com foco contido, Escape e retorno ao acionador ou próximo cartão se removido. Erro junto ao campo e foco no primeiro inválido. Anunciar apenas a mudança relevante.

- **/salao, 360 px primeiro.** Duas colunas de mesas e Voltar no detalhe. Na aba Comanda, “Transferir mesa” apenas TABLE OPEN. Listar páginas de destinos ativos livres. Confirmar “Transferir comanda 123456789 da mesa 01 para a mesa 12?” com motivo opcional. Preservar sacola, busca e seleção pelo orderId. Atualizar revisão somente após reler e revisar a intenção.
- **Consumo.** Mostrar original, válida, cancelada, valor original e cobrado inclusive se zero, histórico de movimentos e decisões com horários e motivos. “Cancelar item” em linha elegível de ativa sem pagamento. Seletor de 1 até validQuantity, motivo obrigatório e confirmação com produto, quantidade, mesa ou balcão e número. Badge “Cancelamento solicitado” com quantidade. Para DELIVERED somente G vê “Cancelar entregue por exceção”, com alerta de efeito imediato e confirmação distinta. Permitir a G no detalhe do caixa também.
- **/cozinha e Prontos.** KDS escuro, produto de 28 px e ação de 60 px. Faixa de alto contraste “CANCELAMENTO SOLICITADO” e “1 de 3 unidades válidas”, avanço ou entrega desabilitado por toda a pausa. Após aprovação destacar quantidade restante e cancelada ou remover cartão zerado. Rejeição retoma sem reiniciar cronômetro. Manter observação e composição legíveis, zero valores financeiros nas duas projeções.
- **/gestao/cancelamentos.** Link de gestão e atalho no consumo e caixa só G. proxy.ts barra WAITER, CASHIER, KITCHEN e ADMIN com HTTP 403 antes de streaming, inclusive acesso direto e recarga. Revalidar na página e API. Abas “Pendentes” e “Histórico”, paginação, contexto da comanda, item, quantidades, autoria, motivo, horários e estágio. Abrir detalhe por orderId. Confirmar “Aprovar” ou “Rejeitar” com quantidade e efeito, exigir motivo na rejeição. Cartões até 800 px.
- **/caixa e pré-conta.** Mostrar suspensão por qualquer pendência e desabilitar recebimento inclusive com exceção de produção. Recalcular saldo, serviço simulado e divisão em centavos sobre a projeção válida. Pré-conta disponível com aviso de solicitação ainda cobrada. Em 80 mm e A4 imprimir por linha original, cancelada, válida, pendente, unitário, valor original e válido, inclusive cancelamento total, composição e resumo das decisões com quantidade e data, sem motivos internos. Manter subtotal, serviço, pagamentos, troco, saldo e identificação CD-007. Atualizar antes de window.print(), bloquear cópia defasada e ocultar controles. Uma cópia já impressa exige reimpressão.
- **Recuperação.** Congelar corpo, chave e alvo antes do POST em sessionStorage segregado por unidade, conta, operação e intenção. Avisar falha de armazenamento. Impedir envio duplo. Em resposta incerta oferecer “Verificar transferência”, “Verificar solicitação” ou “Verificar decisão” com a mesma intenção inclusive após recarga ou saída da lista. SSE não comprova sucesso. Limpar após resultado definitivo ou saída explícita com aviso. Sem reenvio automático offline.

## Critérios de aceite da implementação

| ID | Prova objetiva |
| --- | --- |
| 01 | PostgreSQL 17 Testcontainers do zero e V6 populada com legado, pizzas e turno. Checar checksums V1–V6, validate, snapshots, históricos vazios, subtotais e replay anteriores intactos |
| 02 | SQL direto recusa FK externa inclusive por autor, tenant nulo, origem igual, motivo branco, 0/1000, estados e nulidades inválidos, data invertida, segunda pendência, mutação original ou terminal, DELETE e TRUNCATE. Confirmar nova pendência após decisão |
| 03 | Parametrizar seis perfis, duas lojas, todos os pares Spring/BFF, URLs diretas, perfil revogado, Origin, chave não v4, UUID, duplicatas, extras, 128 KiB e +1 byte, projeção malformada e no-store. Provar 403 antes do primeiro byte da página protegida |
| 04 | Transferir com sacola, fila pausada e Prontos. Reutilizar origem, renomear mesas e provar histórico. Recusar balcão, finais, CLOSING, destino externo, igual, inativo, ocupado e rótulo desatualizado |
| 05 | Unitários e integração com 1, 3 e 999 unidades SIMPLE e PIZZA. Rejeitar, aprovar parcialmente e zerar em etapas. Conferir revisões exatas, preservação de estágios e snapshots, retirada das filas, subtotal e teto após novo envio |
| 06 | Em READY pausar entrega. Em DELIVERED negar WAITER e modo implícito, aceitar G motivado uma vez. Testar OPEN e CLOSING, subtotal zero, encerramento vazio, impossibilidade de cobrar e de pedir conta sem consumo |
| 07 | Duas pendências em itens diferentes impedem primeira parcela até a última decisão, inclusive COUNTER e override G. Após parcial negar cancelamento. Conferir taxa, divisão, troco, pagamento misto, trio congelado, turno e recusa em finais. Quitar TABLE com pendência de produção apenas zerada |
| 08 | Com barreiras e conexões distintas disputar destino comum, A→B contra B→A, abrir, desativar, renomear, enviar pizza, pedir conta e pagar durante troca. Forçar mudança entre leitura inicial de Orders.acquire e lock. Garantir rollback do perdedor, sem terceira mesa travada ou dupla ocupação |
| 09 | Forçar ambas as ordens de pedido × avanço, entrega e pagamento, decisões opostas, dois pedidos, rejeição × avanço antigo, aprovação × quitação e fechamento de turno concorrente. Verificar estados, FKs e índices reais, espera limitada no teste, nenhum 40P01 e nenhuma baixa duplicada |
| 10 | Para cada POST testar paralelo com mesma chave, perda de resposta, replay após fechamento, revogação, alteração de cada campo e alvo. Injetar falha de auditoria e gravação de resposta. Um efeito no sucesso, rollback completo e chave reutilizável na falha |
| 11 | Segurar commit e inspecionar sinais exatos por canal e loja, sem duplicar G. Zero aviso antes de commit, em rollback e replay. Conferir auditoria, ausência de motivos em logs e isolamento de KDS e Prontos no SQL, HTTP, HTML e SSE |
| 12 | Vitest com relógio parado em T=0 ms, confirmação aberta e GET anterior em voo. Disparar SSE e tentar confirmar por clique e Enter antes dos 150 ms. Zero POST, inclusive após resposta velha. Repetir com falha REST, recarga, duas pendências e reconexão |
| 13 | Playwright em contextos WAITER, KITCHEN, CASHIER e G, 360/820/1280 px, jornada de referência, teclado, foco, textos extensos e impressão 80 mm/A4 sem cortes. Rede local estável atualiza em até 3 s, sem GET periódico em 15 s saudáveis, dois ciclos de 5 s em contingência e reconciliação ao retornar |
| 14 | Comparar 1 e 100 registros e carga histórica elevada. Anexar planos, medições de espera e contagens dentro dos orçamentos sem N+1. Executar testes e build via Maven Wrapper, lint, tipos, Vitest, build Next e Playwright |

## Limites e questões em aberto

V1 online em réplica única. Sem split de mesa, edição de item enviado, cancelamento após qualquer pagamento confirmado, estorno, crédito, desconto manual, cortesia, relatórios agregados, gráficos ou fechamento por período operacional do CD-009. Sem outbox, worker, Kafka, operação totalmente offline, TEF, fiscal ou drivers nativos.

Ficam para medição o volume de históricos por comanda que justificaria paginação dedicada e o custo das somas sob contenção. A política futura de retenção de idempotência continua aberta. Nenhuma dessas questões autoriza expurgo ou ampliação deste slice.

~~~~~~

## docs/slices/CD-008-medicoes.md

~~~~~~md
# CD-008 · PostgreSQL 17 e contenção

Amostra local de 29/12/2026. Execução de AdjustmentTest no Maven Wrapper com Testcontainers. As consultas de plano isolam a elegibilidade da fila e a seleção de IDs no painel. Os GETs usam MockMvc com autenticação e incluem montagem das projeções. Cada p95 corresponde ao 19º tempo em ordem crescente entre 20 leituras após aquecimento. Bytes correspondem ao JSON serializado.

A carga contém 1.100 itens de uma comanda em 22 lotes, 1.000 aprovações totais e 100 solicitações em aberto. O marcador `<tenant>` substitui a unidade aleatória do teste. As filas de locks em conexões distintas são observadas por pg_blocking_pids. queue_ms mede a formação da fila e finish_ms mede da liberação da barreira até a conclusão do último comando. Esses intervalos não representam o tempo exclusivo de posse de cada lock.

~~~text
AdjustmentTest dining_table queue_ms=317 finish_ms=172
AdjustmentTest dining_table queue_ms=56 finish_ms=17
AdjustmentTest dining_table queue_ms=50 finish_ms=34
AdjustmentTest dining_table queue_ms=73 finish_ms=40
/kitchen/items?size=1 calls=3 bytes=559 p95_us=30178
/kitchen/items?size=100 calls=3 bytes=51051 p95_us=41113
/cancellations?size=1 calls=3 bytes=754 p95_us=22838
/cancellations?size=100 calls=3 bytes=70551 p95_us=30511
/cancellations?bucket=HISTORY&size=1 calls=3 bytes=814 p95_us=23382
/cancellations?bucket=HISTORY&size=100 calls=3 bytes=76452 p95_us=31674
plan select count(*) from order_item i cross join lateral (   select coalesce(sum(r.quantity) filter(where r.status='APPROVED'),0)::integer cancelled,          coalesce(max(r.quantity) filter(where r.status='REQUESTED'),0) requested   from cancellation_request r where r.tenant_id=i.tenant_id and r.order_item_id=i.id   and r.status in ('APPROVED','REQUESTED') ) c cross join lateral (select i.quantity-c.cancelled as valid) q  where i.tenant_id=? and i.production_status in ('PENDING','IN_PROGRESS') and q.valid>0
Aggregate  (cost=13913.98..13913.99 rows=1 width=8) (actual time=4.592..4.594 rows=1 loops=1)
  Buffers: shared hit=3326
  ->  Nested Loop  (cost=12.60..13913.06 rows=366 width=0) (actual time=0.112..4.572 rows=100 loops=1)
        Buffers: shared hit=3326
        ->  Seq Scan on order_item i  (cost=0.00..42.58 rows=1098 width=36) (actual time=0.016..0.348 rows=1100 loops=1)
              Filter: ((production_status = ANY ('{PENDING,IN_PROGRESS}'::text[])) AND (tenant_id = '<tenant>'::uuid))
              Rows Removed by Filter: 5
              Buffers: shared hit=26
        ->  Subquery Scan on c  (cost=12.60..12.62 rows=1 width=4) (actual time=0.004..0.004 rows=0 loops=1100)
              Filter: ((i.quantity - c.cancelled) > 0)
              Rows Removed by Filter: 1
              Buffers: shared hit=3300
              ->  Aggregate  (cost=12.60..12.61 rows=1 width=8) (actual time=0.003..0.003 rows=1 loops=1100)
                    Buffers: shared hit=3300
                    ->  Index Scan using cancellation_by_item on cancellation_request r  (cost=0.28..12.59 rows=1 width=13) (actual time=0.002..0.003 rows=1 loops=1100)
                          Index Cond: ((tenant_id = i.tenant_id) AND (order_item_id = i.id) AND (status = ANY ('{APPROVED,REQUESTED}'::text[])))
                          Buffers: shared hit=3300
Planning Time: 0.362 ms
Execution Time: 4.689 ms
plan select id from cancellation_request where tenant_id=? and status='REQUESTED' order by requested_at,id limit 100
Limit  (cost=59.88..60.13 rows=100 width=24) (actual time=0.225..0.240 rows=100 loops=1)
  Buffers: shared hit=40
  ->  Sort  (cost=59.88..60.13 rows=100 width=24) (actual time=0.224..0.230 rows=100 loops=1)
        Sort Key: requested_at, id
        Sort Method: quicksort  Memory: 32kB
        Buffers: shared hit=40
        ->  Seq Scan on cancellation_request  (cost=0.00..56.56 rows=100 width=24) (actual time=0.025..0.157 rows=100 loops=1)
              Filter: ((tenant_id = '<tenant>'::uuid) AND (status = 'REQUESTED'::text))
              Rows Removed by Filter: 1004
              Buffers: shared hit=40
Planning Time: 0.196 ms
Execution Time: 0.283 ms
plan select id from cancellation_request where tenant_id=? and status in ('APPROVED','REJECTED') order by decided_at desc,id desc limit 100
Limit  (cost=0.28..15.28 rows=100 width=24) (actual time=0.047..0.082 rows=100 loops=1)
  Buffers: shared hit=6
  ->  Index Only Scan Backward using cancellation_history on cancellation_request  (cost=0.28..150.28 rows=1000 width=24) (actual time=0.046..0.072 rows=100 loops=1)
        Index Cond: (tenant_id = '<tenant>'::uuid)
        Heap Fetches: 100
        Buffers: shared hit=6
Planning Time: 0.138 ms
Execution Time: 0.145 ms
AdjustmentTest order_item queue_ms=45 finish_ms=30
AdjustmentTest order_item queue_ms=36 finish_ms=32
AdjustmentTest order_item queue_ms=36 finish_ms=17
AdjustmentTest order_item queue_ms=35 finish_ms=29
AdjustmentTest dining_table queue_ms=69 finish_ms=31
AdjustmentTest user_account queue_ms=26 finish_ms=32
AdjustmentTest user_account queue_ms=26 finish_ms=40
AdjustmentTest user_account queue_ms=25 finish_ms=36
AdjustmentTest customer_order queue_ms=35 finish_ms=34
AdjustmentTest customer_order queue_ms=37 finish_ms=29
AdjustmentTest customer_order queue_ms=29 finish_ms=33
AdjustmentTest customer_order queue_ms=43 finish_ms=38
AdjustmentTest order_item queue_ms=36 finish_ms=36
AdjustmentTest customer_order queue_ms=38 finish_ms=35
~~~

~~~~~~

## docs/ARCHITECTURE.md

~~~~~~md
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

## Execução e deploy

Localmente, `iniciar.ps1` prepara API e PostgreSQL via Docker Compose e inicia Next.js pelo npm. Em produção, frontend e BFF na Vercel, API em contêiner no Railway e PostgreSQL em rede privada. Apenas o stream longo vai diretamente do navegador à API. Validar CORS, expiração, buffering e reconexão no ambiente real antes do piloto. Segredos por ambiente. CI executa testes e builds antes de qualquer publicação.

~~~~~~

## docs/DOMAIN_AND_RULES.md

~~~~~~md
# Domínio e regras do v1

## Limite operacional até o CD-008

No [CD-008](slices/CD-008.md), a troca de mesa conserva a comanda e a sacola. Cancelamentos em mesa ou balcão exigem comanda aberta ou fechando, sem recebimentos. Toda pendência suspende inclusive a primeira parcela e o recebimento com exceção de preparo.

O [CD-007](slices/CD-007.md) substitui a quitação da demonstração. Toda parcela nova exige turno aberto. O primeiro recebimento congela a escolha e o percentual do serviço. O garçom autorizado pelo proprietário pode receber no salão, sem operar o turno ou justificar exceção de preparo. O histórico anterior permanece sem turno e fora da conferência.

Na [demonstração](slices/CD-004.md), garçom, gerente e proprietário podem encerrar sem consumo, com motivo auditado e sem pagamentos. Solicitar conta exige consumo. Caixa, gerente e proprietário recebem somente o valor integral, sem turno ou taxa. A preferência de recebimento pelo garçom ainda não libera pagamento. A fila continua disponível após a quitação. No [CD-005](slices/CD-005.md), avisos após commit atualizam as leituras e a consulta periódica fica como contingência. O [CD-006](slices/CD-006.md) permite enviar pizzas e itens simples no mesmo lote. As demais regras deste documento descrevem também etapas posteriores do v1.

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
| `pizza_size` | Tamanho configurável e `max_flavors` de 1 a 4 |
| `pizza_flavor_price` | Um preço por unidade, sabor e tamanho |
| `addon_option` | Tipo imutável CRUST ou ADDON, somente para PIZZA |
| `pizza_option_price` | Um preço por `(tenant_id, option_id, pizza_size_id)` para borda ou adicional de pizza |

Cada sabor ou opção controla sua grade pela própria revisão. Um preço omitido no PUT permanece intacto. Limpar a célula preserva o último valor inativo. Uma pizza ativa exige categoria ativa e ao menos um tamanho ativo com sabor ativo e preço disponível para entrar na venda. Validar vínculos com o produto e unidade. Ausência de preço para o tamanho torna a opção indisponível. Zero explícito indica gratuidade. Não usar preço de outro tamanho como fallback.

De 1 a `max_flavors` sabores distintos em frações iguais, mistura livre entre categorias. Até uma borda e 20 adicionais distintos sobre a pizza inteira. HIGHEST_PRICE usa o maior preço dos sabores no tamanho escolhido. AVERAGE_PRICE divide a soma exata por N e arredonda uma vez em centavos com HALF_UP. Somar borda e adicionais do tamanho uma vez por pizza, fora da média. Exemplo com sabores de R$ 50 e R$ 60, borda de R$ 8 e adicional de R$ 4 resulta em R$ 72 pelo maior ou R$ 67 pela média.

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

- Serializar pela comanda e depois pelo item. Solicitar apenas quantidade ainda válida. Exibir CANCELAMENTO SOLICITADO imediatamente no KDS, identificar a quantidade afetada e pausar seu avanço. Rejeição preserva o estágio de produção. Enquanto pendente, manter cobrança e bloquear liquidação.
- Aprovação reduz apenas a quantidade válida. Cancelar 1 de 3 refrigerantes a R$ 6 mantém o lançamento original de R$ 18 e deixa 2 unidades e R$ 12 de consumo. Não retirar da fila as unidades restantes. Quantidade válida zero encerra a produção afetada.
- Permitir solicitação em READY. Em DELIVERED, somente exceção motivada e auditada por OWNER/MANAGER. A exceção nasce aprovada. Bloquear solicitação, decisão e exceção após qualquer pagamento confirmado, inclusive parcial. O v1 não oferece estorno.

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

~~~~~~md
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
| CD-009 | Conferir vendas, recebimentos, turnos, produtos e histórico por período operacional, inclusive após meia-noite |
| CD-010 | Homologar turno realista com concorrência, isolamento, queda de rede, recuperação, backup/restauração e testes em dispositivos da loja |

## Limite da demonstração

O pagamento único sem turno do CD-004 permanece identificável no histórico. A V6 do CD-007 verifica a correspondência com o subtotal e exige turno e data operacional nos pagamentos novos. As conferências excluem os pagamentos anteriores à V6.

A emissão de alertas após commit começa em CD-005. A autoria e a auditoria de cada ação entram junto com o respectivo fluxo.

~~~~~~

## docs/DESIGN_SYSTEM.md

~~~~~~md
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
- Na comanda aberta, iniciar no cardápio. Manter busca, categorias e sacola ao alcance durante a rolagem. O ajuste rápido altera a primeira linha de um produto simples. Para pizza, abrir o montador em sheet com rodapé visível, seleção por tamanho e frações iguais. Cada montagem cria uma linha independente. A ação + obs cria outra linha, editável na sacola. Na aba Comanda, mostrar o consumo confirmado e as ações compatíveis com o estado.
- Caixa com painéis roláveis independentes a partir de 768 px. Exigir escolha do serviço na primeira parcela, meio por rádio e confirmação do recebido, aplicado, troco e saldo. Mostrar exceção apenas ao gestor autorizado quando aplicável. No salão, reutilizar o recebimento em sheet. Isolar a cópia de impressão em página nomeada A4 ou térmica, sem controles.
- Cozinha em tela escura, com identificação, destino, tempo, observações e estágio. Usar produto de 28 px e botão de pelo menos 60 px. Manter dados financeiros fora do KDS e de Prontos. Exibir uma linha por sabor com a fração, borda destacada e adicionais agrupados com quebra de linha.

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

## Cancelamentos e transferência

No [CD-008](slices/CD-008.md), sinalizar a pausa com texto em alto contraste e quantidade solicitada. Na cozinha e em Prontos, impedir o avanço da linha inteira até a leitura atualizada. No consumo, distinguir quantidade e valor originais dos válidos, inclusive após cancelamento total. Mostrar autoria por nome. A pré-conta omite motivos internos. O painel de gestão mantém Pendentes e Histórico em cartões e mostra a conexão no cabeçalho.

## Dados e verificação

No [CD-005](slices/CD-005.md), as projeções operacionais reconciliam via REST ao abrir o SSE e ao receber sinais relevantes. Consultar a cada cinco segundos em aba visível apenas em contingência. Na cozinha, oferecer som opcional por gesto explícito e marcar chegadas ao vivo com borda e texto Novo por dez segundos. Usar uma leitura em voo por visão, descartar respostas antigas e preservar foco e edição. O horário agregado usa a leitura válida mais antiga entre as visões operacionais carregadas. Erros locais oferecem nova tentativa. Reservar foco automático para erros de comando e pendências. Nunca anunciar toda a lista a cada ciclo.

O catálogo carrega produtos e categorias em páginas de 100 ao abrir e atualizar. Agrupar por categoria em memória custa O(P + C) para P produtos e C categorias. A busca local evita uma requisição por tecla. A sacola revalida até 50 linhas com uma consulta por tipo de produto presente. O caixa carrega todas as páginas de ativos para buscar localmente. Esse custo cresce com o volume ativo a cada ciclo e a paginação pode mudar entre leituras. Medir o volume antes de ampliar o uso.

Conferir em 360, 820 e 1280 px com textos extensos, teclado, Escape e retorno de foco. Exercitar rede interrompida, reconfirmação de preço, mudança de revisão e retomada após recarga. Preservar o bloqueio de confirmação desatualizada. Executar lint, tipos, Vitest, build e a jornada Playwright do repositório.

~~~~~~

## testar-e2e.ps1

~~~~~~ps1
#Requires -Version 7.0
param([switch]$Desenvolvimento)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
$keys = 'DB_PASSWORD','JWT_SECRET','ADMIN_EMAIL','ADMIN_PASSWORD','COMPOSE_PROJECT_NAME','CD_E2E_DEV','CD_API_PORT','CD_WEB_PORT','APP_ORIGIN','PUBLIC_API_URL'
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

    foreach ($key in $previous.Keys) {
        if ($null -eq $previous[$key]) { Remove-Item -LiteralPath "Env:$key" -ErrorAction SilentlyContinue }
        else { [Environment]::SetEnvironmentVariable($key, $previous[$key]) }
    }
    Pop-Location
}
if ($Desenvolvimento -and (Get-NetTCPConnection -LocalPort 3100 -State Listen -ErrorAction SilentlyContinue)) {
    throw 'A porta 3100 continua ocupada depois da jornada de desenvolvimento.'
}

~~~~~~

## comanda-digital-frontend/package.json

~~~~~~json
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

~~~~~~

## comanda-digital-frontend/playwright.config.ts

~~~~~~ts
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

~~~~~~

## comanda-digital-frontend/src/access.ts

~~~~~~ts
import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import { backend, cookieName, destination, permitted, identity } from "./session";

export async function access(page: "login" | "change" | "home" | "admin" | "gestao" | "salao" | "cozinha" | "caixa") {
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
  if (!permitted(user,page)) redirect(target);
  return user;
}

~~~~~~

## comanda-digital-frontend/src/components.tsx

~~~~~~tsx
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

~~~~~~

## comanda-digital-frontend/src/contracts.ts

~~~~~~ts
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

## comanda-digital-frontend/src/operation-contracts.ts

~~~~~~ts
import { pagination, uuid } from "./contracts";
import { project } from "./store-contracts";

type Rule = (value:unknown)=>boolean;
type Rules = Record<string,Rule>;
export const canonical = new RegExp("^"+uuid+"$");
const matches = (pattern:RegExp):Rule => v=>typeof v==="string" && pattern.test(v);
const id=matches(canonical);
const integer:Rule=v=>Number.isSafeInteger(v) && Number(v)>=0;
const string:Rule=v=>typeof v==="string";
const text=(max:number):Rule=>v=>typeof v==="string" && v.length>0 && v.trim()===v &&
  [...v].length<=max && !/[\p{Cc}\p{Cs}]/u.test(v);
const nullable=(rule:Rule):Rule=>v=>v===null || rule(v);
const money=matches(/^(0|[1-9]\d{0,17})\.\d{2}$/);
const price=matches(/^(?!0\.00$)(0|[1-9]\d{0,11})\.\d{2}$/);
const method=matches(/^(CASH|PIX|CREDIT_CARD|DEBIT_CARD)$/);
const destination=matches(/^(KITCHEN|BAR)$/);
const productionStatus=matches(/^(PENDING|IN_PROGRESS|READY|DELIVERED)$/);
const serviceType=matches(/^(TABLE|COUNTER)$/);
const state=matches(/^(FREE|OCCUPIED|CLOSING)$/);
const status=matches(/^(OPEN|CLOSING|CLOSED|CANCELLED)$/);
const version=integer;
const exact=(data:unknown,rules:Rules)=>Object.keys(project(data,rules)).length===Object.keys(data as object).length;
const ids:Rule=v=>{
  if(typeof v!=="string") return false;
  const list=v.toLowerCase().split(",");
  return list.length<=50 && list.every(id) && new Set(list).size===list.length;
};
const filters:Record<string,Rules>={
  tables:{state}, categories:{}, products:{categoryId:id,ids}, orders:{serviceType,status:matches(/^(OPEN|CLOSING)$/)},
  cancellations:{bucket:matches(/^(PENDING|HISTORY)$/)}, kitchen:{destination}, "ready-items":{},
};
const collections=new Map([["/cancellations","cancellations"],["/orders/pizzas","pizzas"],["/orders","orders"],["/orders/products","products"],["/orders/categories","categories"],
  ["/orders/tables","tables"],["/orders/ready-items","ready-items"],["/kitchen/items","kitchen"]]);
const order=new RegExp("^/orders/"+uuid+"(?:/(closing|reopen|cancel|batches|payments|transfers))?$");
export function operation(path:string,verb:string) {
  if(path==="/cash-register/shifts") return {name:"openShift",methods:["POST"]};
  if(path==="/cash-register/shifts/current") return {name:"current",methods:["GET"]};
  if(new RegExp("^/orders/items/"+uuid+"/cancellations$").test(path)) return {name:"request",methods:["POST"]};
  if(new RegExp("^/cancellations/"+uuid+"/decision$").test(path)) return {name:"decision",methods:["POST"]};
  const shift=new RegExp("^/cash-register/shifts/"+uuid+"(?:/(movements|close))?$").exec(path);
  if(shift) return shift[1]?{name:shift[1],methods:["POST"]}:{name:"report",methods:["GET"]};
  const collection=collections.get(path);
  if(collection==="orders" && verb==="POST") return {name:"open",methods:["POST"]};
  if(collection) return {name:collection,methods:["GET"]};
  const match=order.exec(path);
  if(match) return match[1]?{name:match[1],methods:["POST"]}:{name:"detail",methods:["GET"]};
  if(new RegExp("^/orders/items/"+uuid+"/deliver$").test(path)) return {name:"deliver",methods:["POST"]};
  if(new RegExp("^/kitchen/items/"+uuid+"/advance$").test(path)) return {name:"advance",methods:["POST"]};
}

export function operationQuery(name:string,params:URLSearchParams) {
  if(name==="pizzas") return params.size===1&&ids(params.get("ids"))?"?"+params.toString():null;
  if(!params.size) return "";
  if(!filters[name]) return null;
  const rest=new URLSearchParams(params);
  for(const [key,rule] of Object.entries(filters[name])) {
    if(rest.has(key) && (rest.getAll(key).length!==1 || !rule(rest.get(key)))) return null;
    rest.delete(key);
  }
  return pagination(rest)===null?null:"?"+params.toString();
}

const rule=matches(/^(HIGHEST_PRICE|AVERAGE_PRICE)$/);
const kind=matches(/^(CRUST|ADDON)$/);
const component=matches(/^(0|[1-9]\d{0,11})\.\d{2}$/);
const unit:Rule=v=>typeof v==="string"&&/^(?!0\.00$)(0|[1-9]\d{0,13})\.\d{2}$/.test(v)
  && BigInt(v.replace(".",""))<=BigInt("2199999999999978");
const array=(rules:Rules):Rule=>v=>Array.isArray(v)&&v.every(row=>exact(row,rules));
const max:Rule=v=>integer(v)&&Number(v)>=1&&Number(v)<=4;
const configuration={pizzaPricingRule:rule,items:array({productId:id,name:string,destination,
  sizes:array({sizeId:id,name:string,maxFlavors:max}),
  flavors:array({flavorId:id,name:string,prices:array({sizeId:id,price})}),
  options:array({optionId:id,name:string,kind,prices:array({sizeId:id,price:component})})})};
const distinct=(min:number,limit:number):Rule=>v=>Array.isArray(v)&&v.length>=min&&v.length<=limit&&v.every(id)
  &&new Set(v.map(value=>value.toLowerCase())).size===v.length;
const selection:Rule=v=>{
  const rules:Rules={sizeId:id,flavorIds:distinct(1,4),addonIds:distinct(0,20),expectedPricingRule:rule};
  const pizza=v as {addonIds:string[];crustId?:string};
  if(Object.hasOwn(pizza,"crustId")) rules.crustId=id;
  return exact(v,rules)&&!pizza.addonIds.some(a=>a.toLowerCase()===pizza.crustId?.toLowerCase());
};
function composition(detail:boolean):Rule {
  const fields:Rules={sizeName:string,
    flavors:array({name:string,fractionNumerator:v=>v===1,fractionDenominator:max,...(detail?{price}:{})}),
    options:array({name:string,kind,...(detail?{price:component}:{})})};
  if(detail) Object.assign(fields,{pricingRule:rule,basePrice:price,addonsPrice:money});
  return v=>exact(v,fields);
}

function line(row:unknown) {
  const rules:Rules={productId:id,quantity:v=>integer(v)&&Number(v)>=1&&Number(v)<=999,expectedUnitPrice:price};
  if(Object.hasOwn(row as object,"pizza")) Object.assign(rules,{pizza:selection,expectedUnitPrice:unit});
  if(Object.hasOwn(row as object,"notes")) rules.notes=text(250);
  return exact(row,rules);
}

const positive:Rule=v=>money(v)&&v!=="0.00";
const rate=matches(/^(?:(?:0|[1-9]\d?)\.\d{2}|100\.00)$/);
const bool:Rule=v=>typeof v==="boolean";
const date=matches(/^\d{4}-\d{2}-\d{2}$/);
const instant=matches(/^\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d(?:\.\d{1,9})?Z$/);
const large=matches(/^(0|[1-9]\d{0,18})\.\d{2}$/);
const counted=matches(/^(0|[1-9]\d{0,27})\.\d{2}$/);
const gross=matches(/^(0|[1-9]\d{0,28})\.\d{2}$/);
const signed=matches(/^(?!-0\.00$)-?(0|[1-9]\d{0,28})\.\d{2}$/);
const expectedAmounts:Rule=v=>exact(v,{CASH:signed,PIX:gross,CREDIT_CARD:gross,DEBIT_CARD:gross});
const countedAmounts:Rule=v=>exact(v,{CASH:counted,PIX:counted,CREDIT_CARD:counted,DEBIT_CARD:counted});
const totals:Rule=v=>exact(v,{paymentCount:integer,movementCount:integer,depositAmount:gross,withdrawalAmount:gross,
  cashAppliedAmount:gross,expectedAmounts});
const movement={type:matches(/^(DEPOSIT|WITHDRAWAL)$/),amount:positive,reason:text(250)};
const shift=(closed:boolean):Rule=>v=>exact(v,{shiftId:id,status:s=>s===(closed?"CLOSED":"OPEN"),openedBy:id,
  openedAt:instant,openingFloat:money,operationalDate:date,closedBy:closed?id:x=>x===null,closedAt:closed?instant:x=>x===null,version});
const report=(closed:boolean):Rule=>v=>exact(v,{shift:shift(closed),totals,reconciliation:rows=>Array.isArray(rows)&&
  rows.length===(closed?4:0)&&rows.every((row,i)=>exact(row,{method:m=>m===["CASH","PIX","CREDIT_CARD","DEBIT_CARD"][i],
    expectedAmount:i===0?signed:gross,countedAmount:counted,differenceAmount:signed}))});
const payment={paymentId:id,paymentStatus:matches(/^CONFIRMED$/),method,receivedAmount:positive,appliedAmount:positive,
  changeAmount:money,confirmedAt:instant,receivedBy:id,shiftId:id,operationalDate:date};
const balance={serviceFeeApplied:bool,serviceFeePercentage:rate,serviceFeeAmount:money,total:large,paidAmount:large,remainingBalance:large};
const financial={...balance,serviceFeeApplied:nullable(bool),serviceFeePercentage:nullable(rate),activeShiftId:nullable(id),canReceive:bool,
  payments:(v:unknown)=>Array.isArray(v)&&v.every(p=>exact(p,p.shiftId===null?
    {...payment,shiftId:x=>x===null,operationalDate:x=>x===null}:payment))};

export function operationBody(name:string,input:unknown) {
  const data=input as Record<string,unknown>;
  switch(name) {
    case "transfers":return exact(data,{version,fromTableId:id,toTableId:id,expectedFromLabel:text(50),expectedToLabel:text(50),
      ...("reason" in data?{reason:text(250)}:{})})&&String(data.fromTableId).toLowerCase()!==String(data.toTableId).toLowerCase();
    case "request":return exact(data,{orderId:id,orderVersion:version,itemVersion:version,quantity,reason:text(250),deliveredException:bool});
    case "decision":return exact(data,{orderId:id,itemId:id,orderVersion:version,itemVersion:version,version,
      decision:matches(/^(APPROVE|REJECT)$/),...(data.decision==="REJECT"?{decisionReason:text(250)}:{})});
    case "openShift":return exact(data,{openingFloat:money});
    case "movements":return exact(data,movement);
    case "close":return exact(data,{version,expectedTotals:totals,countedAmounts});
    case "open":return data.serviceType==="TABLE"?exact(data,{serviceType,tableId:id}):exact(data,{serviceType,customerLabel:text(80)});
    case "batches":return exact(data,{version,items:v=>Array.isArray(v)&&v.length>=1&&v.length<=50&&v.every(line)});
    case "cancel":return exact(data,{version,reason:text(250)});
    case "payments":{
      const rules:Rules={version,method,receivedAmount:money};
      if("shiftId" in data) {
        Object.assign(rules,{shiftId:id,receivedAmount:positive});
        if("applyServiceFee" in data || "expectedServiceFeePercentage" in data)
          Object.assign(rules,{applyServiceFee:bool,expectedServiceFeePercentage:rate});
      }
      if("overrideReason" in data || "overridePendingProduction" in data)
        Object.assign(rules,{overrideReason:text(250),overridePendingProduction:(v:unknown)=>v===true});
      return exact(data,rules);
    }
    case "advance":return exact(data,{version,productionStatus:matches(/^(IN_PROGRESS|READY)$/)});
    case "deliver":case "closing":case "reopen":return exact(data,{version});
    default:return false;
  }
}

const orderState={orderId:id,number:matches(/^\d{9}$/),version,status};
const identity={orderId:id,number:orderState.number,serviceType,tableLabel:nullable(string),customerLabel:nullable(string)};
const quantity:Rule=v=>integer(v)&&Number(v)>0&&Number(v)<=999;
const count:Rule=v=>integer(v)&&Number(v)<=999;
const quantities={quantity,validQuantity:count,cancelledQuantity:count};
const transfer={transferId:id,orderId:id,orderVersion:version,fromTableId:id,toTableId:id,fromLabel:text(50),toLabel:text(50),
  transferredBy:id,transferredByName:text(150),transferredAt:instant,reason:nullable(text(250))};
const nil:Rule=v=>v===null;
const request:Rule=v=>{
  const r=v as Record<string,unknown>;
  const pending=r.status==="REQUESTED", rejected=r.status==="REJECTED";
  return exact(v,{requestId:id,itemId:id,quantity,reason:text(250),status:matches(/^(REQUESTED|APPROVED|REJECTED)$/),
    requestedBy:id,requestedByName:text(150),requestedAt:instant,deliveredException:bool,
    decidedBy:pending?nil:id,decidedByName:pending?nil:text(150),decidedAt:pending?nil:instant,
    decisionReason:rejected?text(250):nil,version:x=>x===(pending?0:1)})&&
    (!r.deliveredException||(r.status==="APPROVED"&&r.decidedBy===r.requestedBy&&r.decidedAt===r.requestedAt));
};
const resultRules={orderId:id,orderVersion:version,itemVersion:version,validQuantity:count,cancelledQuantity:count,request};
const summary={...identity,hasPendingCancellation:bool,status,version,openedAt:string,subtotal:money};
const detail={...summary,...financial,tableId:nullable(id),transfers:array(transfer),cancellations:(v:unknown)=>Array.isArray(v)&&v.every(request)};
const item={batchId:id,itemId:id,productName:string,...quantities,pendingCancellation:nullable(v=>exact(v,{quantity})),notes:nullable(string),sentAt:string,destination,productionStatus,version};
const card={...identity,...item,startedAt:nullable(string),readyAt:nullable(string)};
const changed={itemId:id,version,productionStatus,changedAt:string};
const outputs:Record<string,Rules>={
  cancellations:{...identity,...quantities,productName:string,notes:nullable(string),productionStatus,orderVersion:version,itemVersion:version,request},
  orders:summary,tables:{tableId:id,label:string,capacity:integer,state,orderId:nullable(id),number:nullable(orderState.number)},
  products:{id,categoryId:id,name:string,destination,price},categories:{id,name:string},kitchen:card,"ready-items":card,
  open:orderState,closing:orderState,cancel:orderState,reopen:orderState,advance:changed,deliver:changed,
  batches:{...orderState,batchId:id,sentAt:string,subtotal:money,itemIds:v=>Array.isArray(v)&&v.every(id)},
  payments:{...orderState,paymentId:id,paymentStatus:matches(/^CONFIRMED$/),method,receivedAmount:money,
    appliedAmount:money,changeAmount:money,confirmedAt:string},
};
export function operationResult(name:string,data:unknown,http:number,legacy=false) {
  if(http!==(["transfers","request","open","batches","payments","openShift","movements"].includes(name)?201:200)) throw new Error();
  const commands:Record<string,Rule>={
    transfers:v=>exact(v,transfer),request:v=>exact(v,resultRules),decision:v=>exact(v,resultRules),
    openShift:shift(false),current:v=>exact(v,{shift:nullable(shift(false)),lastClosedShiftId:nullable(id)}),
    report:v=>report((v as {shift:{status:string}}).shift.status==="CLOSED")(v),close:report(true),
    movements:v=>exact(v,{...movement,movementId:id,shiftId:id,createdBy:id,occurredAt:instant,operationalDate:date}),
    payments:v=>exact(v,legacy?outputs.payments:{...orderState,...payment,...balance,subtotal:money}),
  };
  if(commands[name]) {
    if(!commands[name](data)) throw new Error();
    return data;
  }
  if(name==="detail"&&!exact(data,{...detail,items:Array.isArray})) throw new Error();
  if(name==="pizzas"){
    if(!exact(data,configuration)) throw new Error();
    return data;
  }
  if(name!=="detail"&&!filters[name]) return project(data,outputs[name]);
  const envelope={...(name==="detail"?detail:{page:integer,size:integer,totalElements:integer}),items:Array.isArray};
  if(["cancellations","kitchen","ready-items","orders"].includes(name)&&!exact(data,envelope)) throw new Error();
  const result=project(data,envelope);
  if(!Array.isArray(result.items)) throw new Error();
  const rules=name==="detail"?{...item,validTotalPrice:money,unitPrice:price,totalPrice:money}:outputs[name];
  const rows=result.items.map(row=>{
    const shape:Rules={...rules};
    if(name==="products"){
      shape.type=matches(/^(SIMPLE|PIZZA)$/);
      if(row.type==="PIZZA") delete shape.price;
    }
    if(["detail","ready-items","kitchen","cancellations"].includes(name)){
      if(row.validQuantity+row.cancelledQuantity!==row.quantity || row.pendingCancellation?.quantity>row.validQuantity ||
        (["ready-items","kitchen"].includes(name)&&!row.validQuantity) ||
        (name==="cancellations"&&row.request.status==="REQUESTED"&&row.request.quantity>row.validQuantity)) throw new Error();
      shape.itemType=matches(/^(SIMPLE|PIZZA)$/);
      if(row.itemType==="PIZZA"){
        shape.pizza=composition(name==="detail");
        if(name==="detail") shape.unitPrice=unit;
      }
    }
    if(["detail","ready-items","kitchen","cancellations","orders","products"].includes(name)&&!exact(row,shape)) throw new Error();
    return project(row,shape);
  });
  if(name==="detail"){
    const cents=(value:unknown)=>BigInt(String(value).replace(".",""));
    let subtotal=0n;
    for(const row of rows){
      const total=cents(row.unitPrice)*BigInt(Number(row.validQuantity));
      if(total!==cents(row.validTotalPrice)||cents(row.unitPrice)*BigInt(Number(row.quantity))!==cents(row.totalPrice)) throw new Error();
      subtotal+=total;
    }
    const pending=rows.some(row=>!!row.pendingCancellation);
    if(subtotal!==cents(result.subtotal)||pending!==result.hasPendingCancellation||(pending&&result.canReceive)||
      (result.serviceType==="TABLE")!==(result.tableId!==null)) throw new Error();
  }
  return {...result,items:rows};
}

~~~~~~

## comanda-digital-frontend/src/proxy.ts

~~~~~~ts
import { NextRequest, NextResponse } from "next/server";
import { backend, cookieName, destination, permitted, identity } from "./session";

export const config = { matcher: ["/gestao/:path*", "/salao/:path*", "/cozinha/:path*", "/caixa/:path*"] };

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
    if (!permitted(user,req.nextUrl.pathname.split("/")[1])) return notice(403,"Acesso negado",target,"Voltar ao início");
    return NextResponse.next();
  } catch {
    return retry();
  }
}

~~~~~~

## comanda-digital-frontend/src/session.ts

~~~~~~ts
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
    : user.role === "OWNER" || user.role === "MANAGER" ? "/gestao" :
    user.role === "WAITER" ? "/salao" : user.role === "KITCHEN" ? "/cozinha" : "/caixa";
}

export function permitted(user: Identity, area: string) {
  if (user.mustChangePassword) return false;
  if (["OWNER","MANAGER"].includes(user.role)) return ["gestao","salao","cozinha","caixa"].includes(area);
  return destination(user) === "/"+area;
}

export function identity({ id, name, email, role, tenantId, tenantName, mustChangePassword }: Identity): Identity {
  return { id, name, email, role, tenantId, tenantName, mustChangePassword };
}

export function backend(method: string, path: string, token?: string, body?: string, key?: string) {
  const base = process.env.API_URL?.replace(/\/+$/, "");
  return fetch(base + path, {
    method,
    headers: {
      ...(token ? { Authorization: "Bearer " + token } : {}),
      ...(key ? { "Idempotency-Key":key } : {}),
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

~~~~~~ts
import { pagination, uuid } from "./contracts";

export type Resource = "team" | "tables" | "categories" | "products" | "settings";
type CatalogResource=Resource|"sizes"|"flavors"|"options";
const child=new RegExp("^/store/products/"+uuid+"/(sizes|flavors|options)(?:/("+uuid+")(/status)?)?$");
const pattern = new RegExp("^/store/(team|tables|categories|products)(?:/("+uuid+")(/status)?)?$");
const identifier = new RegExp("^"+uuid+"$");
export function storeRoute(path: string) {
  if (path === "/store/settings") return { resource:"settings" as const, collection:false, methods:["GET","PUT"] };
  const match = child.exec(path) ?? pattern.exec(path);
  if (!match) return;
  return { resource:match[1] as CatalogResource, collection:!match[2],
    methods:match[3] ? ["PATCH"] : match[2] ? ["GET","PUT"] : ["GET","POST"] };
}

export function storeQuery(resource: CatalogResource, params: URLSearchParams) {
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
const fields: Record<CatalogResource,Rules> = {
  sizes:{ name:string,maxFlavors:v=>integer(v)&&Number(v)>=1&&Number(v)<=4 },
  flavors:{ name:string,prices:Array.isArray },
  options:{ name:string,prices:Array.isArray,kind:matches(/^(CRUST|ADDON)$/) },
  team:{ name:string, email:string, role:matches(/^(ADMIN|OWNER|MANAGER|WAITER|CASHIER|KITCHEN)$/) },
  tables:{ label:string, capacity:v => integer(v) && Number(v)>0 && Number(v)<=2147483647 },
  categories:{ name:string },
  products:{ name:string, categoryId:id, destination:matches(/^(BAR|KITCHEN)$/),
    price:matches(/^(?!0\.00$)(0|[1-9]\d{0,11})\.\d{2}$/) },
  settings:{ serviceFeePercentage:matches(/^(100\.00|(0|[1-9]\d?)\.\d{2})$/),
    pizzaPricingRule:matches(/^(HIGHEST_PRICE|AVERAGE_PRICE)$/), allowWaiterCloseOrder:bool,
    businessDayStart:matches(/^([01]\d|2[0-3]):[0-5]\d$/) },
};

export function project(data: unknown, rules: Rules) {
  if (!data || typeof data !== "object" || Array.isArray(data)) throw new Error();
  const row = data as Record<string, unknown>;
  return Object.fromEntries(Object.entries(rules).map(([key,test]) => {
    if (!Object.hasOwn(row,key) || !test(row[key])) throw new Error();
    return [key,row[key]];
  }));
}

function grid(resource:CatalogResource,method:string):Rule {
  return values=>{
    const sizes=new Set<string>();
    return Array.isArray(values)&&(method==="GET"||values.length<=100)&&values.every(cell=>{
      if(!cell||typeof cell!=="object"||Object.keys(cell).length!==2||!id(cell.sizeId)) return false;
      const key=cell.sizeId.toLowerCase();
      if(sizes.has(key)) return false;
      sizes.add(key);
      return method==="PUT"&&cell.unavailable===true ||
        fields.products.price(cell.price) || resource==="options"&&cell.price==="0.00";
    });
  };
}

export function validStoreBody(resource: CatalogResource, method: string, data: unknown) {
  const rules: Rules = method === "PATCH" ? status : { ...fields[resource],
    ...(method === "PUT" ? { version:integer } : resource === "team" ? { temporaryPassword:string } : {}) };
  const row=data as Record<string,unknown>;
  if(method!=="PATCH"){
    if(resource==="products"){
      if(method==="POST" && Object.hasOwn(row,"type")) rules.type=matches(/^(SIMPLE|PIZZA)$/);
      if(method==="PUT"?!Object.hasOwn(row,"price"):row.type==="PIZZA") delete rules.price;
    }
    if(resource==="options"&&method==="PUT") delete rules.kind;
    if("prices" in rules) rules.prices=grid(resource,method);
  }
  const projected = project(data,rules);
  return Object.keys(data as object).length === Object.keys(projected).length;
}

export async function validatedBody(request: Request, validate: (data:unknown) => boolean, limit=16384, excess=()=>{}) {
  if (Number(request.headers.get("content-length")) > limit) excess();
  if (Number(request.headers.get("content-length")) > limit || !request.body) return null;
  const reader = request.body.getReader();
  const decoder = new TextDecoder("utf-8",{fatal:true});
  let bytes = 0, raw = "";
  try {
    for (;;) {
      const {value,done} = await reader.read();
      if (done) break;
      bytes += value.byteLength;
      if (bytes > limit) { excess(); await reader.cancel(); return null; }
      raw += decoder.decode(value,{stream:true});
    }
    raw += decoder.decode();
    // Jackson decide duplicatas e forma lexical dos inteiros sem reserialização.
    return validate(JSON.parse(raw)) ? raw : null;
  } catch { return null; }
  finally { reader.releaseLock(); }
}

export function storeResult(resource: CatalogResource, list: boolean, data: unknown) {
  if (resource === "settings") return project(data,{...fields.settings,displayName:string,timezone:string,version:integer});
  const rules: Rules = { id,...status,...fields[resource] };
  if (resource !== "team") Object.assign(rules,{createdAt:string,updatedAt:string});
  if (resource === "products") Object.assign(rules,{categoryName:string,categoryActive:bool,available:bool,type:matches(/^(SIMPLE|PIZZA)$/)});
  if (["sizes","flavors","options"].includes(resource)) rules.productId=id;
  if ("prices" in rules) rules.prices=grid(resource,"GET");
  function result(row:unknown){
    const shape={...rules};
    if(resource==="products"&&(row as {type:string}).type==="PIZZA"){
      if(Object.hasOwn(row as object,"price")) throw new Error();
      delete shape.price;
    }
    return project(row,shape);
  }
  if (!list) return result(data);
  const {items,page,size,totalElements} = project(data,{items:Array.isArray,page:integer,size:integer,totalElements:integer});
  if (!Array.isArray(items) || Number(size)<1 || Number(size)>100 || items.length>Number(size)) throw new Error();
  return {items:items.map(result),page,size,totalElements};
}

~~~~~~

## comanda-digital-frontend/src/app/shell.css

~~~~~~css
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

~~~~~~

## comanda-digital-frontend/src/app/style.css

~~~~~~css
@import "tailwindcss";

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

.price-grid {table-layout:fixed;width:100%;overflow-wrap:anywhere}
.price-grid td,.price-grid th {padding:6px}
dialog {overflow-wrap:anywhere}

.workspace .price-grid th:last-child {width:auto;text-align:left;padding-right:10px}
.pizza-builder fieldset {min-inline-size:0}
.pizza-builder label span {min-width:0}

~~~~~~

## comanda-digital-frontend/src/components/shell.tsx

~~~~~~tsx
"use client";

import { useState, type ReactNode } from "react";
import {
  CircleX,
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
  ["/gestao/cancelamentos", "Cancelamentos", CircleX, "Revise solicitações e consulte decisões."],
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

~~~~~~

## comanda-digital-frontend/src/operations/adjustments.tsx

~~~~~~tsx
import { useState } from "react";
import { Button,Card,EmptyState,Input,Select } from "../components/ui";
import { Modal } from "../components/ui/modal";
import { Ingredients } from "./pizza-sheet";
import { identify,labels,type Cancellation,type Detail,type Page,type PanelRow,type Table } from "./model";
import type { Act } from "./workstation";
import type { useView } from "./live";

export type Destinations={
  page?:number;
  setPage:(page?:number)=>void;
  free:ReturnType<typeof useView<Page<Table>>>;
};

export function Transfer({order,targets,act,disabled}:{order:Detail;targets:Destinations;act:Act;disabled:boolean}) {
  const {page,setPage,free}=targets;
  const [reason,setReason]=useState("");
  return <>
    <Button disabled={disabled} onClick={()=>{setReason("");setPage(0);}}>Transferir mesa</Button>
    {page!==undefined&&<Modal title={"Transferir mesa · "+identify(order)} dismiss={()=>setPage()} closeButton>
      <div className="scroll stack">
        <label>Motivo opcional<Input maxLength={250} value={reason} onChange={e=>setReason(e.target.value)}/></label>
        {free.notice}
        {free.data&&<>
          {!free.data.items.length&&<EmptyState>Nenhuma mesa livre</EmptyState>}
          {free.data.items.map(t=><button key={t.tableId} className="card" disabled={disabled||!free.fresh}
            onClick={()=>act("transfers",{version:order.version,fromTableId:order.tableId,toTableId:t.tableId,
              expectedFromLabel:order.tableLabel,expectedToLabel:t.label,...(reason.trim()?{reason:reason.trim()}:{})},
              "Transferir comanda "+order.number+" da mesa "+order.tableLabel+" para a mesa "+t.label+"?")}>
            Mesa {t.label} · {t.capacity} lugares
          </button>)}
          <div className="row">
            <button disabled={!page} onClick={()=>setPage(page-1)}>Anterior</button>
            <button disabled={(page+1)*free.data.size>=free.data.totalElements} onClick={()=>setPage(page+1)}>Próxima</button>
          </div>
        </>}
      </div>
    </Modal>}
  </>;
}

const date=(value:string)=>new Date(value).toLocaleString("pt-BR");

export function History({entry:r,print=false}:{entry:Cancellation;print?:boolean}) {
  if(print) return r.decidedAt?<p>{labels[r.status]} · {r.quantity} un. · {date(r.decidedAt)}</p>:null;
  return <div className="request-history">
    <b>{labels[r.status]} · {r.quantity} un. {r.deliveredException&&" · Exceção após entrega"}</b>
    <p>{r.requestedByName} · {date(r.requestedAt)} · {r.reason}</p>
    {r.decidedAt&&<p>Decisão de {r.decidedByName} · {date(r.decidedAt)} {r.decisionReason&&" · "+r.decisionReason}</p>}
  </div>;
}

export function CancelItem({order,item,act,disabled}:{order:Detail;item:Detail["items"][number];act:Act;disabled:boolean}) {
  const [open,show]=useState(false);
  const exception=item.productionStatus==="DELIVERED";
  const title=exception?"Cancelar entregue por exceção":"Cancelar item";
  return <>
    <button disabled={disabled} onClick={()=>show(true)}>{title}</button>
    {open&&<Modal title={title+" · "+identify(order)} dismiss={()=>show(false)} closeButton>
      <form className="stack" onSubmit={e=>{
        e.preventDefault();
        const data=new FormData(e.currentTarget);
        const quantity=Number(data.get("quantity"));
        const reason=String(data.get("reason")).trim();
        if(!reason||disabled) return;
        show(false);
        act("/orders/items/"+item.itemId+"/cancellations",{orderId:order.orderId,orderVersion:order.version,
          itemVersion:item.version,quantity,reason,deliveredException:exception},
          (exception?"Cancelar imediatamente por exceção":"Solicitar cancelamento de")+" "+quantity+" × "+item.productName+" · "+reason);
      }}>
        <strong>{item.productName}</strong>
        {item.pizza&&<Ingredients pizza={item.pizza}/>}
        {item.notes&&<p>{item.notes}</p>}
        <p>{exception?"A confirmação reduz a cobrança imediatamente.":"A linha inteira ficará pausada até a decisão."}</p>
        <label>Quantidade<Select name="quantity">{Array.from({length:item.validQuantity},(_,i)=>
          <option key={i} value={i+1}>{i+1}</option>)}</Select></label>
        <label>Motivo do cancelamento<Input name="reason" required pattern=".*\S.*" maxLength={250}/></label>
        <Button type="submit" disabled={disabled}>Continuar</Button>
      </form>
    </Modal>}
  </>;
}

function Decision({row,disabled,decide}:{row:PanelRow;disabled:boolean;decide:Act}) {
  const [reject,show]=useState(false);
  const r=row.request;
  function review(reason?:string) {
    show(false);
    decide("/cancellations/"+r.requestId+"/decision",{orderId:row.orderId,itemId:r.itemId,orderVersion:row.orderVersion,
      itemVersion:row.itemVersion,version:r.version,decision:reason?"REJECT":"APPROVE",...(reason?{decisionReason:reason}:{})},
      (reason?"Rejeitar":"Aprovar")+" cancelamento de "+r.quantity+" × "+row.productName+" · "+identify(row)+
      (reason?" · Manter cobrança · "+reason:" · Restarão "+(row.validQuantity-r.quantity)+" unidades válidas"));
  }
  return <>
    <Button disabled={disabled} onClick={()=>review()}>Aprovar</Button>
    <button disabled={disabled} onClick={()=>show(true)}>Rejeitar</button>
    {reject&&<Modal title={"Rejeitar · "+identify(row)} dismiss={()=>show(false)} closeButton>
      <form className="stack" onSubmit={e=>{
        e.preventDefault();
        const reason=String(new FormData(e.currentTarget).get("reason")).trim();
        if(reason&&!disabled) review(reason);
      }}>
        <label>Motivo da rejeição<Input name="reason" required pattern=".*\S.*" maxLength={250}/></label>
        <Button type="submit" disabled={disabled}>Continuar</Button>
      </form>
    </Modal>}
  </>;
}

export function Requests({rows,disabled,open,decide}:{rows:PanelRow[];disabled:boolean;open:(id:string)=>void;decide:Act}) {
  if(!rows.length) return <EmptyState>Nenhuma solicitação</EmptyState>;
  return <div className="requests">{rows.map(row=><Card key={row.request.requestId} className="request stack">
    <strong>{identify(row)}</strong>
    <h2>{row.productName} · {labels[row.productionStatus]}</h2>
    {row.pizza&&<Ingredients pizza={row.pizza}/>}
    {row.notes&&<p>{row.notes}</p>}
    <p>Original {row.quantity} · Válida {row.validQuantity} · Cancelada {row.cancelledQuantity}</p>
    <History entry={row.request}/>
    <div className="row">
      {row.request.status==="REQUESTED"&&<Decision {...{row,disabled,decide}}/>}
      <button onClick={()=>open(row.orderId)}>Abrir comanda</button>
    </div>
  </Card>)}</div>;
}

~~~~~~

## comanda-digital-frontend/src/operations/alerts.tsx

~~~~~~tsx
import { useContext, useEffect, useRef, useState } from "react";
import { ChannelContext, type Change } from "./channel";
import { Button } from "../components/ui";

export function useAlerts(kitchen: boolean, filter: string) {
  const channel = useContext(ChannelContext);
  const audio = useRef<AudioContext | null>(null);
  const [enabled, enable] = useState(false);
  const [error, warn] = useState("");
  const [marks, mark] = useState(new Map<string,number>());

  function release() {
    const context = audio.current;
    audio.current = null;
    if (context) {
      context.onstatechange = null;
      void context.close().catch(()=>{});
    }
  }

  async function toggle() {
    warn("");
    if (enabled) {
      release();
      enable(false);
      return;
    }
    try {
      const context = audio.current ??= new AudioContext();
      context.onstatechange = () => {
        if (audio.current !== context) return;
        enable(context.state === "running");
        warn(context.state === "running" ? "" : "Som suspenso");
      };
      await context.resume();
      if (audio.current !== context) return;
      if (context.state !== "running") throw new Error();
      enable(true);
    } catch {
      release();
      enable(false);
      warn("Som indisponível");
    }
  }

  useEffect(()=>{
    if (!kitchen || !channel) return;
    const timers = new Set<number>();
    function arrived(change?: Change) {
      if (change?.type !== "ORDER_BATCH_SENT") return;
      const lines = change.items?.filter(row => !filter || row.destination === filter);
      if (!lines?.length) return;
      const until = Date.now()+10000;
      mark(previous => {
        const next = new Map(previous);
        for (const row of lines) next.set(row.itemId, until);
        return next;
      });
      const timer = window.setTimeout(()=>{
        mark(previous => new Map([...previous].filter(([,expiry])=>expiry>Date.now())));
        timers.delete(timer);
      },10000);
      timers.add(timer);
      const context = audio.current;
      if (context?.state !== "running") return;
      try {
        const oscillator = context.createOscillator();
        const gain = context.createGain();
        oscillator.frequency.value = 760;
        gain.gain.setValueAtTime(0.08,context.currentTime);
        gain.gain.exponentialRampToValueAtTime(0.001,context.currentTime+0.15);
        oscillator.connect(gain);
        gain.connect(context.destination);
        oscillator.start();
        oscillator.stop(context.currentTime+0.16);
      } catch {
        release();
        enable(false);
        warn("Som indisponível");
      }
    }
    channel.listeners.add(arrived);
    return ()=>{
      channel.listeners.delete(arrived);
      timers.forEach(id=>clearTimeout(id));
    };
  },[channel,filter,kitchen]);
  useEffect(()=>{
    window.addEventListener("pagehide",release);
    return ()=>{
      release();
      window.removeEventListener("pagehide",release);
    };
  },[]);
  return {marks, clear:()=>mark(new Map()), control:(
    <>
      <Button aria-pressed={enabled} onClick={toggle}>{enabled ? "Som ativo" : "Ativar som"}</Button>
      <small className="sound-status" role="status">{error || (marks.size ? "Novos itens · "+marks.size : "")}</small>
    </>
  )};
}

~~~~~~

## comanda-digital-frontend/src/operations/cart.tsx

~~~~~~tsx
import { useState } from "react";
import { useView } from "./live";
import { estimate, money, restore, save, type Line, type Page, type Product } from "./model";
import { Minus, Plus, ShoppingBag, Trash2 } from "lucide-react";
import { Modal } from "../components/ui/modal";
import { Menu } from "./menu";
import type { Act } from "./workstation";

import { Ingredients, PizzaSheet } from "./pizza-sheet";
import { assemble, type PizzaMenu } from "./pizza";
import { operationBody } from "../operation-contracts";

function payload({productId,quantity,expectedUnitPrice,notes,pizza}:Line){
  return {productId,quantity,expectedUnitPrice,...(notes?.trim()?{notes:notes.trim()}:{}),...(pizza?{pizza}:{})};
}
function recover(key:string) {
  try {
    const draft=restore<Draft>(key);
    if(!draft||!Array.isArray(draft.lines)||!operationBody("batches",{version:draft.version,items:draft.lines.map(line=>payload(line.quantity===0?{...line,quantity:1}:line))})) return;
    for(const line of draft.lines){
      if(typeof line.name!=="string"||line.notes!==undefined&&typeof line.notes!=="string") return;
      if(!line.pizza){if(line.composition||Object.hasOwn(line,"pizza")) return;continue;}
      const c=line.composition;
      if(!c||typeof c.sizeName!=="string"||c.pricingRule!==line.pizza.expectedPricingRule||
         !Array.isArray(c.flavors)||!Array.isArray(c.options)||c.flavors.length!==line.pizza.flavorIds.length||
         !c.flavors.every(f=>f.fractionDenominator===c.flavors.length)||
         c.options.length!==line.pizza.addonIds.length+Number(!!line.pizza.crustId)||
         !c.options.every((o,i)=>o.kind===(i===0&&line.pizza!.crustId?"CRUST":"ADDON"))||
         ![...c.flavors,...c.options].every(p=>typeof p.name==="string"&&typeof p.price==="string"&&/^(0|[1-9]\d{0,11})\.\d{2}$/.test(p.price))) return;
    }
    return draft;
  } catch { return; }
}

type Draft = { lines: Line[]; version: number };

export function Cart({
  storage,
  version,
  epoch,
  act,
  disabled,
  changed,
  showMenu = true,
  blocked = false,
  closed = false,
}: {
  showMenu?: boolean;
  blocked?: boolean;
  closed?: boolean;
  storage: string;
  version: number;
  epoch: number;
  act: Act;
  disabled: boolean;
  changed: (ok: boolean) => void;
}) {
  const [draft, setDraft] = useState<Draft>(() => recover(storage) ?? { lines: [], version });
  const [query,search]=useState("");
  const [expanded, expand] = useState(false);
  const { lines } = draft;
  const [builder,build]=useState<{id:string;name:string;index?:number}>();
  const ids = [...new Set(lines.filter(l=>!l.pizza).map(l=>l.productId))].join(",");
  const pizzaIds=[...new Set(lines.filter(l=>l.pizza).map(l=>l.productId))].join(",");
  const current = useView<Page<Product>>(ids&&!disabled ? "/orders/products?size=50&ids=" + ids : "", epoch, false);
  const pizzas=useView<PizzaMenu>(pizzaIds&&!disabled?"/orders/pizzas?ids="+pizzaIds:"",epoch,false);
  const fresh=(!ids||current.fresh)&&(!pizzaIds||pizzas.fresh);
  const products = new Map(current.data?.items.map((p) => [p.id, p]));
  const configs=new Map(pizzas.data?.items.map(p=>[p.productId,p]));
  const resolved=lines.map(line=>{
    if(!line.pizza){
      const p=products.get(line.productId);
      return p?.price?{...line,name:p.name,expectedUnitPrice:p.price}:undefined;
    }
    const p=configs.get(line.productId);
    return p&&assemble(p,{...line.pizza,expectedPricingRule:pizzas.data!.pizzaPricingRule},line.quantity,line.notes);
  });
  const unavailable=resolved.some(l=>!l);
  const review=resolved.map((l,i)=>l??lines[i]);
  const different=review.map((line,i)=>line.expectedUnitPrice!==lines[i].expectedUnitPrice||line.name!==lines[i].name||
    JSON.stringify(line.composition)!==JSON.stringify(lines[i].composition));
  const priceChange=different.some(Boolean);
  const update = (next: Line[], revision = draft.version) => {
    const value = { version: revision, lines: next };
    setDraft(value);
    changed(save(storage, next.length ? value : undefined));
  };
  const edit = (index: number, patch: Partial<Line>) =>
    update(lines.map((line, i) => (i === index ? { ...line, ...patch } : line)));
  const count = lines.reduce((sum, line) => sum + line.quantity, 0);
  const remove = (i: number) => update(lines.filter((_, j) => i !== j));
  const warning = closed ? "Comanda sem novos lançamentos" : current.error || pizzas.error
    ? "Verifique a conexão"
    : fresh && unavailable
      ? "Item indisponível"
      : fresh && priceChange
        ? "Preço alterado"
        : draft.version !== version
          ? "Revise a comanda"
          : "";
  return (
    <>
      {builder&&<PizzaSheet {...builder} initial={builder.index===undefined?undefined:lines[builder.index]}
        close={()=>build(undefined)} save={line=>{
          if(disabled) return;
          if(builder.index===undefined) update([...lines,line],lines.length?draft.version:version);
          else update(lines.map((old,i)=>i===builder.index?line:old));
          build(undefined);
        }}/>}
      {showMenu && (
        <Menu query={query} search={search}
          epoch={epoch}
          disabled={disabled}
          lines={lines}
          mount={p=>build(p)}
          adjust={(i, quantity) => (quantity < 1 ? remove(i) : edit(i, { quantity }))}
          add={(p, note) => {
            update(
              [...lines, { productId: p.id, name: p.name, expectedUnitPrice: p.price!, quantity: 1 }],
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
              {current.notice}{pizzas.notice}
              <form
                onSubmit={(event) => {
                  event.preventDefault();
                  if (blocked || draft.version !== version || priceChange || unavailable || !fresh) return;
                  const items = lines.map(payload);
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
                      {line.composition&&<>
                        <Ingredients pizza={line.composition} financial/>
                        <strong>Total {estimate([line])}</strong>
                        <button type="button" onClick={()=>build({id:line.productId,name:line.name,index:i})}>Remontar pizza</button>
                      </>}
                      {fresh &&
                        (!resolved[i] ? (
                          <p className="error">Indisponível. Remova ou substitua.</p>
                        ) : (
                          different[i] && (
                            <div className="error">→ Preço atual {money(review[i].expectedUnitPrice)} · {review[i].name}
                              {review[i].composition&&<><Ingredients pizza={review[i].composition} financial/>Total {estimate([review[i]])}</>}
                            </div>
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
                  {fresh && !unavailable && priceChange && (
                    <div>
                      <p>Novo total {estimate(review)}</p>
                      <button type="button" onClick={() => update(review, version)}>
                        Confirmar novos preços
                      </button>
                    </div>
                  )}
                  {closed ? <p>Rascunho preservado. Esta comanda não aceita novos lançamentos.</p> :
                    draft.version !== version && <>
                      <p>A comanda mudou. Revise o rascunho antes do envio.</p>
                      <button type="button" disabled={blocked} onClick={()=>update(lines,version)}>Revisei a comanda</button>
                    </>}
                  <button className="primary" disabled={blocked || draft.version !== version || !fresh || priceChange || unavailable}>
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

~~~~~~

## comanda-digital-frontend/src/operations/channel.ts

~~~~~~ts
import { flushSync } from "react-dom";
import { createContext } from "react";
import { canonical } from "../operation-contracts";

type Line = { itemId: string; destination: string };
export type Change = Partial<Line> & {
  type: string; eventId: string; occurredAt: string; orderId?: string; items?: Line[];
};
type Listener = (change?: Change) => void;
const orders = ["TABLE_TRANSFERRED","ORDER_OPENED","BILL_REQUESTED","ORDER_REOPENED","EMPTY_ORDER_CANCELLED","ORDER_CLOSED"];
const tables = ["TABLE_CREATED","TABLE_ACTIVATED","TABLE_DEACTIVATED","TABLE_UPDATED","TABLE_LABEL_CHANGED"];
const cancellations = ["CANCELLATION_REQUESTED","CANCELLATION_APPROVED","CANCELLATION_REJECTED"];
const items = [...cancellations,"ITEM_STARTED","ITEM_READY","ITEM_DELIVERED"];

function parse(raw: string): Change {
  const data = JSON.parse(raw);
  const line = (l: Line) => canonical.test(l.itemId) && ["BAR","KITCHEN"].includes(l.destination);
  const type = data.type;
  if(cancellations.includes(type) && Object.keys(data).length!==6) throw new Error();
  if(type==="TABLE_TRANSFERRED" && Object.keys(data).length!==4) throw new Error();
  const valid = tables.includes(type) ? canonical.test(data.tableId)
    : ["SHIFT_OPENED","SHIFT_CLOSED","SHIFT_MOVEMENT_RECORDED","CHECKOUT_SETTINGS_CHANGED"].includes(type) ?
      Object.keys(data).length===3 : type === "QUEUE_LABEL_CHANGED" || (canonical.test(data.orderId) && (
      orders.includes(type) || type === "PAYMENT_CONFIRMED" || (items.includes(type) && line(data)) ||
      (type === "ORDER_BATCH_SENT" && canonical.test(data.batchId) && Array.isArray(data.items) &&
       data.items.length > 0 && data.items.length <= 50 && data.items.every(line))));
  if (!valid || !canonical.test(data.eventId) || !Number.isFinite(Date.parse(data.occurredAt))) throw new Error();
  return data;
}

export function affects(path: string, change: Change) {
  const { type, orderId } = change;
  if (path.startsWith("/cancellations")) return items.includes(type) ||
    ["TABLE_TRANSFERRED","TABLE_LABEL_CHANGED","ORDER_BATCH_SENT","BILL_REQUESTED","ORDER_REOPENED",
      "EMPTY_ORDER_CANCELLED","PAYMENT_CONFIRMED","ORDER_CLOSED"].includes(type);
  if (path.startsWith("/kitchen/")) {
    const filter = new URLSearchParams(path.split("?")[1]).get("destination");
    return type === "QUEUE_LABEL_CHANGED" ||
      (type === "ORDER_BATCH_SENT" && change.items?.some(l => !filter || l.destination === filter)) ||
      ([...cancellations,"ITEM_STARTED","ITEM_READY"].includes(type) && (!filter || filter === change.destination));
  }
  if (path.startsWith("/orders/ready-items"))
    return [...cancellations,"TABLE_TRANSFERRED","ITEM_READY","ITEM_DELIVERED"].includes(type) || (type === "TABLE_LABEL_CHANGED" && !path.endsWith("?size=1"));
  if (path.startsWith("/cash-register/")) return ["SHIFT_OPENED","SHIFT_CLOSED"].includes(type) ||
    (!path.endsWith("/current") && ["SHIFT_MOVEMENT_RECORDED","PAYMENT_CONFIRMED"].includes(type));
  if (["SHIFT_OPENED","SHIFT_CLOSED","CHECKOUT_SETTINGS_CHANGED"].includes(type)) return canonical.test(path.split("/")[2]);
  if (path.startsWith("/orders/tables")) return tables.includes(type) || orders.includes(type) || type==="PAYMENT_CONFIRMED";
  if (type === "TABLE_LABEL_CHANGED") return true;
  if (path.split("?")[0] === "/orders") return cancellations.includes(type) || orders.includes(type) || ["ORDER_BATCH_SENT","PAYMENT_CONFIRMED"].includes(type);
  return !!orderId && path === "/orders/" + orderId;
}

export const ChannelContext = createContext<Channel | null>(null);

export class Channel {
  listeners = new Set<Listener>();
  pending = new Set<Listener>();
  cancellations = new Set<() => void>();
  connected = false;
  denied = false;
  private seen = new Map<string, number>();
  private heartbeat = false;
  private failures = 0;
  private cancel = () => {};
  private status?: (message: string) => void;

  reconciled(listener: Listener) {
    this.pending.delete(listener);
    if (this.heartbeat && !this.pending.size) this.failures = 0;
  }

  deny(status: number, code?: string) {
    this.denied = true;
    this.cancel();
    this.cancellations.forEach(stop => stop());
    this.status?.(status === 401 ? "Sessão inválida. Entre novamente." :
      code === "PASSWORD_CHANGE_REQUIRED" ? "Altere sua senha." : "Acesso negado.");
  }

  start(update: (message: string) => void) {
    this.status = update;
    let generation = 0;
    let source: EventSource | undefined;
    let controller: AbortController | undefined;
    let timer: number | undefined;
    let retryAt = 0;
    let paused = document.hidden;
    const invalidate = (change?: Change) => this.listeners.forEach(fn => fn(change));
    const cancel = () => {
      generation++;
      clearTimeout(timer);
      this.connected = this.heartbeat = false;
      controller?.abort();
      controller = undefined;
      source?.close();
      source = undefined;
    };
    this.cancel = cancel;
    const fail = (minimum = 0) => {
      const wasConnected = this.connected;
      const firstFailure = this.failures === 0;
      cancel();
      const delay = Math.min(30000, (2 ** Math.min(5,this.failures++)) * 1000 * (0.8 + Math.random()*0.4));
      update(this.failures >= 3 || !navigator.onLine ? "Desconectado" : "Reconectando");
      if (wasConnected || firstFailure) invalidate();
      retryAt = Date.now()+minimum;
      timer = window.setTimeout(connect, Math.min(2147483647,Math.max(delay,minimum)));
    };
    async function issue(bus: Channel) {
      if (paused || bus.denied || source || controller || typeof EventSource === "undefined") return;
      if (Date.now()<retryAt) {
        clearTimeout(timer);
        timer=window.setTimeout(connect,Math.min(2147483647,retryAt-Date.now()));
        return;
      }
      const current = ++generation;
      const watch = (ms: number) => {
        clearTimeout(timer);
        timer = window.setTimeout(() => fail(), ms);
      };
      controller = new AbortController();
      watch(10000);
      try {
        const response = await fetch("/api/events/tickets", {method:"POST", cache:"no-store", signal:controller.signal});
        if (generation !== current) return;
        if (response.status === 401 || response.status === 403) {
          const error = await response.json().catch(()=>null);
          if (generation === current) bus.deny(response.status,error?.code);
          return;
        }
        if (response.status !== 201) return fail(Number(response.headers.get("Retry-After") || 0)*1000);
        retryAt = 0;
        const {ticket,streamUrl} = await response.json();
        if (generation !== current) return;
        const url = new URL(streamUrl);
        url.searchParams.set("ticket",ticket);
        watch(10000);
        source = new EventSource(url.href,{withCredentials:false});
        source.onerror = () => { if (generation === current) fail(); };
        source.onopen = () => {
          if (generation !== current) return;
          bus.connected = true;
          update("Conectado");
          watch(10000);
          invalidate();
        };
        source.addEventListener("heartbeat",e=>{
          if (generation !== current) return;
          if (e.data !== "{}") return fail();
          watch(35000);
          bus.heartbeat = true;
          if (!bus.pending.size) bus.failures = 0;
        });
        source.addEventListener("change",e=>{
          if (generation !== current || document.hidden) return;
          try {
            const change = parse(e.data);
            const now = Date.now();
            for (const [key, at] of bus.seen) if (at <= now-120000) bus.seen.delete(key);
            if (bus.seen.has(change.eventId)) return;
            if (bus.seen.size >= 512) bus.seen.delete(bus.seen.keys().next().value!);
            bus.seen.set(change.eventId, now);
            flushSync(()=>invalidate(change));
          } catch { fail(); }
        });
      } catch { if (generation === current) fail(); }
    }
    const connect = () => void issue(this);
    const hide = () => {
      paused = true;
      cancel();
      this.cancellations.forEach(stop => stop());
    };
    const visibility = () => {
      if (this.denied) return;
      if (document.hidden) hide();
      else {
        paused = false;
        update("Conectando");
        invalidate();
        connect();
      }
    };
    const offline = () => { if (!paused && !this.denied) fail(); };
    document.addEventListener("visibilitychange",visibility);
    window.addEventListener("pagehide",hide);
    window.addEventListener("online",connect);
    window.addEventListener("offline",offline);
    connect();
    return () => {
      hide();
      document.removeEventListener("visibilitychange",visibility);
      window.removeEventListener("pagehide",hide);
      window.removeEventListener("online",connect);
      window.removeEventListener("offline",offline);
    };
  }
}

~~~~~~

## comanda-digital-frontend/src/operations/checkout.tsx

~~~~~~tsx
import { useState } from "react";
import { Button,Input } from "../components/ui";
import { Modal } from "../components/ui/modal";
import { identify,methods,money,type Detail } from "./model";
import { cents,decimal,divide,fee,inputAmount } from "./settlement";
import { History } from "./adjustments";
import { Print } from "./print";
import { Ingredients } from "./pizza-sheet";
import type { Act } from "./workstation";

export function Checkout({order,store,manager,checkout,act,fresh,disabled}:{
  order:Detail;store:string;manager:boolean;checkout:boolean;act:Act;fresh:boolean;disabled:boolean;
}) {
  const [sheet,show]=useState(false);
  const [choice,choose]=useState("");
  const [method,setMethod]=useState("");
  const [value,setValue]=useState("");
  const [override,allow]=useState(false);
  const [reason,setReason]=useState("");
  const [people,setPeople]=useState("");
  const [divideOpen,toggle]=useState(false);
  const history=Map.groupBy(order.cancellations??[],r=>r.itemId);
  const active=["OPEN","CLOSING"].includes(order.status);
  const first=active && order.serviceFeeApplied==null;
  const rate=order.serviceFeePercentage??"0.00";
  const applied=first?choice==="yes":order.serviceFeeApplied;
  const service=first?(applied?fee(cents(order.subtotal),rate):0n):cents(order.serviceFeeAmount??"0.00");
  const total=cents(order.subtotal)+service;
  const balance=total-cents(order.paidAmount??"0.00");
  const received=inputAmount(value);
  const amount=cents(received??"0.00");
  const excess=amount>balance;
  const invalid=excess && method!=="CASH";
  const change=excess?amount-balance:0n;
  const end=amount>=balance;
  const pending=order.serviceType==="TABLE" && order.items.some(i=>i.validQuantity!==0&&["PENDING","IN_PROGRESS"].includes(i.productionStatus));
  const exception=end && pending && manager && override;
  const groups=divide(balance,people);
  const action=end?"Quitar comanda":"Registrar parcial";
  const description=order.status==="CANCELLED"?"Comanda encerrada sem consumo":
    order.serviceFeePercentage===null?"Pagamento anterior ao controle de turnos":
    (first&&!choice?"Serviço a definir":applied?"Com serviço":"Serviço dispensado")+" · "+rate.replace(".",",")+"%"+(first?" (simulação)":"");
  const summary=<section className="financial">
    <p>Subtotal {money(order.subtotal)}</p>
    <p>{description} · {money(decimal(service))}</p>
    <strong>Total {money(decimal(total))}</strong>
    {order.payments?.map(p=><p key={p.paymentId}>{new Date(p.confirmedAt).toLocaleString("pt-BR")} · {methods[p.method]} ·
      Recebido {money(p.receivedAmount)} · Aplicado {money(p.appliedAmount)} · Troco {money(p.changeAmount)}</p>)}
    <p>Pago {money(order.paidAmount??"0.00")}</p>
    <strong>Saldo restante {money(decimal(balance))}</strong>
    {divideOpen && groups.length>0 && <div>Divisão de {money(decimal(balance))} por {people}
      {groups.map(g=><p key={String(g.from)}>Pessoa {String(g.from)}{g.to>g.from?" a "+g.to:""} · {money(decimal(g.value))} cada</p>)}
    </div>}
  </section>;
  const choiceFields=first&&<fieldset className="methods"><legend>Serviço · {rate.replace(".",",")}%</legend>
    {["yes","no"].map(v=><label key={v}><input type="radio" name="fee" required checked={choice===v}
      onChange={()=>choose(v)}/>{v==="yes"?"Com serviço":"Sem serviço"}</label>)}</fieldset>;
  const form=<form className="stack" onSubmit={e=>{
    e.preventDefault();
    if(!received||invalid||!amount||!fresh||disabled||!order.canReceive||!method||(first&&!choice)||
      (end&&pending&&(!exception||!reason.trim()))) return;
    show(false);
    act("payments",{version:order.version,shiftId:order.activeShiftId,method,receivedAmount:received,
      ...(first?{applyServiceFee:applied,expectedServiceFeePercentage:rate}:{}),
      ...(exception?{overridePendingProduction:true,overrideReason:reason.trim()}: {})},
      [action,"Turno aberto",description,methods[method],"Recebido "+money(received),
        "Aplicado "+money(decimal(amount-change)),"Troco "+money(decimal(change)),
        "Saldo após "+money(decimal(balance-amount+change)),exception?reason.trim():""].filter(Boolean).join(" · "));
  }}>
    <fieldset><legend>Forma de pagamento</legend><div className="methods">
      {Object.entries(methods).map(([key,label])=><label key={key}><input type="radio" name="method" required
        checked={method===key} onChange={()=>setMethod(key)}/>{label}</label>)}
    </div></fieldset>
    <label>Valor recebido<Input required inputMode="decimal" aria-invalid={!!value&&(!received||!amount||invalid)} value={value} aria-describedby="portion"
      onChange={e=>setValue(e.target.value)}/></label>
    <p id="portion">{invalid?"Só dinheiro permite troco.":!received||!amount?"Informe um valor positivo em reais.":
      "Aplicado "+money(decimal(amount-change))+" · Troco "+money(decimal(change))+" · Saldo após "+money(decimal(balance-amount+change))}</p>
    {pending && <p>Aguarde o preparo para quitar.</p>}
    {pending&&end&&manager&&<>
      <label className="check"><input type="checkbox" checked={override} onChange={e=>allow(e.target.checked)}/>Fechar com preparo pendente</label>
      {override&&<label>Motivo da exceção<Input required pattern=".*\S.*" maxLength={250} value={reason} onChange={e=>setReason(e.target.value)}/></label>}
    </>}
    <Button className="pay-action" type="submit" disabled={disabled||!fresh||invalid||!amount||(first&&!choice)||(end&&pending&&!exception)}>{action}</Button>
  </form>;
  return <div className="stack checkout">
    {!sheet&&order.subtotal!=="0.00"&&choiceFields}
    {(!sheet||!order.canReceive)&&summary}
    <button onClick={()=>toggle(!divideOpen)}>Dividir saldo</button>
    {divideOpen&&<label>Pessoas<Input inputMode="numeric" value={people} onChange={e=>setPeople(e.target.value)}/>
      {!groups.length&&"Informe um número inteiro positivo."}</label>}
    <Print verify={order} title="Pré-conta" store={store} fresh={fresh}>
      <h3>{identify(order)}</h3>
      {order.hasPendingCancellation&&<p>Cancelamento solicitado · unidades pendentes ainda cobradas</p>}
      {order.items.map(i=><article key={i.itemId}><b>{i.quantity} × {i.productName}</b>
        {i.pizza&&<Ingredients pizza={i.pizza} financial/>}
        {i.notes&&<p>{i.notes}</p>}<p>{money(i.unitPrice)} cada · Original {i.quantity} · {money(i.totalPrice)}</p>
        <p>Cancelada {i.cancelledQuantity} · Válida {i.validQuantity} · Pendente {i.pendingCancellation?.quantity??0} · Cobrado {money(i.validTotalPrice??i.totalPrice)}</p>
        {history.get(i.itemId)?.map(r=><History key={r.requestId} entry={r} print/>)}</article>)}
      {summary}
    </Print>
    {order.canReceive&&!order.hasPendingCancellation&&(checkout?form:<>
      <Button onClick={()=>show(true)}>Receber</Button>
      {sheet&&<Modal title={"Receber · "+identify(order)} dismiss={()=>show(false)} variant="sheet" closeButton>
        <div className="scroll stack">{choiceFields}{summary}{form}</div>
      </Modal>}
    </>)}
  </div>;
}

~~~~~~

## comanda-digital-frontend/src/operations/detail.tsx

~~~~~~tsx
import { Transfer,CancelItem,History,type Destinations } from "./adjustments";
import { Ingredients } from "./pizza-sheet";
import { useState } from "react";
import { Checkout } from "./checkout";
import { Badge, EmptyState } from "../components/ui";
import { Modal } from "../components/ui/modal";
import { Tabs } from "./live";
import { Cart } from "./cart";
import { identify, labels, money, type Detail } from "./model";
import type { Act } from "./workstation";

export function Consumption({
  order,store,paid,transfer,
  checkout,
  manager,
  management,
  disabled,
  fresh,
  act,
  storage,
  epoch,
  changed,
}: {
  transfer?:Destinations;
  order: Detail;store:string;paid:string;
  checkout: boolean;
  manager: boolean;
  management: boolean;
  disabled: boolean;
  fresh: boolean;
  act: Act;
  storage: string;
  epoch: number;
  changed: (ok: boolean) => void;
}) {
  const [tab, setTab] = useState("menu");
  const [cancel, setCancel] = useState(false);
  const [reason, setReason] = useState("");
  const open = order.status === "OPEN";
  const version = order.version;
  const empty = order.subtotal==="0.00";
  const history=Map.groupBy(order.cancellations??[],r=>r.itemId);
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
          {manager&&!management&&<a href="/gestao/cancelamentos" className="review-link">Cancelamentos</a>}
          {transfer&&open&&order.tableId&&<Transfer targets={transfer} order={order} act={act} disabled={disabled||!fresh}/>}
          {order.transfers?.map(t=><p key={t.transferId} className="request-history">
            Mesa {t.fromLabel} → {t.toLabel} · {t.transferredByName} · {new Date(t.transferredAt).toLocaleString("pt-BR")} {t.reason}
          </p>)}
          {order.hasPendingCancellation&&<p className="pause">Recebimento suspenso até a decisão de todos os cancelamentos.</p>}
          {!order.items.length ? (
            <EmptyState>Sem consumo</EmptyState>
          ) : (
            order.items.map((item) => (
              <div key={item.itemId} className="entry">
                <strong>
                  {item.quantity} × {item.productName}
                </strong>{" "}
                · {item.destination === "BAR" ? "Bar" : "Cozinha"}{" "}
                <Badge state={item.productionStatus}>{labels[item.productionStatus]}</Badge>
                {item.pizza&&<Ingredients pizza={item.pizza} financial/>}
                {item.notes && <p>{item.notes}</p>}
                <p>
                  {money(item.unitPrice)} cada · Original {item.quantity} · {money(item.totalPrice)}
                </p>
                <p>Cancelada {item.cancelledQuantity} · Válida {item.validQuantity} · Cobrado {money(item.validTotalPrice??item.totalPrice)}</p>
                {item.pendingCancellation&&<strong className="pause">Cancelamento solicitado · {item.pendingCancellation.quantity} un.</strong>}
                {history.get(item.itemId)?.map(r=><History key={r.requestId} entry={r}/>)}
                {active&&!order.payments?.length&&(!checkout||manager)&&!!item.validQuantity&&!item.pendingCancellation&&
                  (manager||item.productionStatus!=="DELIVERED")&&
                  <CancelItem key={item.version} {...{order,item,act}} disabled={disabled||!fresh}/>}
              </div>
            ))
          )}

          {active && (
            <fieldset disabled={disabled || !fresh} className="stack">
              {(!empty||!open) && !order.payments?.length && (
                <button
                  onClick={() =>
                    act(open ? "closing" : "reopen", { version }, open ? "Solicitar conta" : "Reabrir comanda")
                  }
                >
                  {open ? "Solicitar conta" : "Reabrir comanda"}
                </button>
              )}
              {(!checkout||manager) && empty && (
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
            </fieldset>
          )}
          {!!order.items.length && <Checkout key={paid} {...{order,store,manager,checkout,act,fresh,disabled}}/>}
        </div>
      )}
      {!checkout && <Cart showMenu={menu} blocked={!open || !fresh} closed={!open}
        {...{ storage, version, epoch, act, disabled, changed }} />}
    </>
  );
}

~~~~~~

## comanda-digital-frontend/src/operations/live.tsx

~~~~~~tsx
import { useContext, useEffect, useRef, useState } from "react";
import type { Page } from "./model";
import { affects, ChannelContext, type Change } from "./channel";

type Snapshot<T> = { url: string; data?: T; time?: number; error?: string; denied?: boolean; epoch: number; paused?: Set<string>; pending?: boolean };
type Row = { orderId?: string; itemId?: string; version?: number; items?: Row[] };

function revisions(rows: Row[], known: Map<string,number>) {
  const next = new Map<string,number>();
  for (const row of rows) {
    const id = row.itemId ?? row.orderId;
    if (!id || row.version === undefined) continue;
    if ((known.get(id) ?? -1) > row.version) throw new Error();
    next.set(id,row.version);
  }
  return next;
}

export function useView<T>(url: string, epoch: number, live = true, allPages = false) {
  const channel = useContext(ChannelContext);
  const [view, setView] = useState<Snapshot<T>>();
  const [retry, setRetry] = useState(0);
  const invalid = useRef(true);
  const known = useRef(new Map<string,number>());
  useEffect(() => {
    if (!url || channel?.denied) return;
    invalid.current=true;
    let active = true, running = false, pending = false, failures = 0;
    let controller = new AbortController();
    let batching = false;
    let timer: number | undefined;
    let poll: number | undefined;
    function stop() {
      invalid.current=true;
      clearTimeout(timer);
      clearInterval(poll);
      timer = poll = undefined;
      controller.abort();
      running = pending = false;
    }
    function schedulePoll() {
      if (!live || channel?.connected) {
        clearInterval(poll);
        poll = undefined;
        return;
      }
      if (poll === undefined) poll = window.setInterval(() => {
        if (!running && timer === undefined) void read();
      },5000);
    }
    function invalidate(change?: Change) {
      if (!active || channel?.denied || (change && !affects(url,change))) return;
      if (controller.signal.aborted) controller = new AbortController();
      channel?.pending.add(invalidate);
      invalid.current=true;
      setView(prev => {
        if(prev?.url!==url) return prev;
        const paused=new Set(prev.paused);
        if(change?.type==="CANCELLATION_REQUESTED"&&change.itemId) paused.add(change.itemId);
        return {...prev,pending:true,paused};
      });
      if (!change) schedulePoll();
      if (running) { pending = true; return; }
      if (change && batching) return;
      clearTimeout(timer);
      timer = undefined;
      batching = !!change;
      if (change) timer = window.setTimeout(read,150);
      else void read();
    }
    async function read() {
      batching = false;
      timer = undefined;
      if (!active || running || document.hidden || channel?.denied) return;
      running = true;
      const {signal} = controller;
      try {
        const items: Row[] = [];
        const ids = new Set<string>();
        let total: number | undefined;
        for (let page = 0; active; page++) {
          const path = allPages ? url + (url.includes("?") ? "&" : "?") + "size=100&page=" + page : url;
          const response = await fetch("/api" + path, {
            cache: "no-store",
            signal: AbortSignal.any([signal, AbortSignal.timeout(12000)]),
          });
          if (signal.aborted) return;
          if ([401,403].includes(response.status)) {
            const error = await response.json().catch(()=>null);
            if (signal.aborted) return;
            channel?.deny(response.status,error?.code);
            active = false;
            stop();
            setView({ url, epoch, denied:true, error:"Sessão ou acesso inválido." });
            return;
          }
          if (!response.ok) throw new Error();
          const result = await response.json();
          if (signal.aborted || pending) return;
          if (allPages) {
            const batch = result as Page<Row>;
            if (total !== undefined && total !== batch.totalElements) throw new Error();
            total = batch.totalElements;
            for (const row of batch.items) {
              if (row.orderId && ids.has(row.orderId)) throw new Error();
              if (row.orderId) ids.add(row.orderId);
              items.push(row);
            }
            if (items.length < total && batch.items.length === batch.size) continue;
            if (items.length !== total) throw new Error();
            batch.items = items;
          }
          if (live) known.current = revisions([result,...(result.items ?? [])],known.current);
          failures = 0;
          invalid.current=false;
          setView({url, data:result, epoch, time:Date.now()});
          channel?.reconciled(invalidate);
          break;
        }
      } catch {
        if (!signal.aborted && !pending) {
          invalid.current=true;
          setView(previous => ({
            ...(previous?.url === url ? previous : {}), url, epoch,
            error:"Sem conexão ou leitura indisponível. Dados desatualizados.",
          }));
          timer = window.setTimeout(read, Math.min(channel?.connected ? 30000 : 5000,1000*2**Math.min(failures++,5)));
        }
      } finally {
        if (!signal.aborted) {
          running = false;
          if (pending) { pending = false; void read(); }
        }
      }
    }
    const visible = () => {
      if (document.hidden) stop();
      else if (!channel || !live) invalidate();
    };
    if (live) channel?.listeners.add(invalidate);
    channel?.cancellations.add(stop);
    document.addEventListener("visibilitychange",visible);
    if (!document.hidden) {
      schedulePoll();
      void read();
    }
    return () => {
      active = false;
      stop();
      channel?.listeners.delete(invalidate);
      channel?.pending.delete(invalidate);
      channel?.cancellations.delete(stop);
      document.removeEventListener("visibilitychange",visible);
    };
  }, [url,epoch,live,retry,allPages,channel]);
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
    isCurrent:()=>!invalid.current&&!channel?.denied&&!document.hidden,
    paused:current?.paused,
    data: current?.data,
    notice,
    refresh,
    error: current?.error,
    fresh: current?.epoch === epoch && !current.error && !current.pending,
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

~~~~~~

## comanda-digital-frontend/src/operations/menu.tsx

~~~~~~tsx
import { useEffect, useMemo, useRef, useState } from "react";
import { Minus, Plus, Search } from "lucide-react";
import { EmptyState, Input } from "../components/ui";
import { destinations } from "../app/gestao/model";
import { useView } from "./live";
import { money, type Page, type Product, type Line } from "./model";

type Category = { id: string; name: string };

export function Menu({
  query,search,
  epoch,
  disabled,
  lines,
  add,
  mount,
  adjust,
}: {
  query:string;
  search:(value:string)=>void;
  epoch: number;
  disabled: boolean;
  lines: Line[];
  add: (product: Product, note: boolean) => void;
  mount: (p:Product)=>void;
  adjust: (index: number, quantity: number) => void;
}) {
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
                      <small>{destinations[p.destination]}</small> {p.price&&money(p.price)}
                    </p>
                  </div>
                  {p.type==="PIZZA"?<button disabled={disabled||lines.length>=50} onClick={()=>mount(p)}>Montar pizza</button>:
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
                  </div>}
                </div>
              );
            })}
          </section>
        ))}
      </div>
    </>
  );
}

~~~~~~

## comanda-digital-frontend/src/operations/model.ts

~~~~~~ts
import { localized } from "../app/gestao/model";

export type Area="salao"|"cozinha"|"caixa"|"cancelamentos";
export type Page<T>={items:T[];page:number;size:number;totalElements:number};
export type Ticket={orderId:string;number:string;tableLabel:string|null;customerLabel:string|null;serviceType:string};
export type Cancellation={requestId:string;itemId:string;quantity:number;reason:string;status:string;deliveredException:boolean;
  requestedByName:string;requestedAt:string;decidedByName:string|null;decidedAt:string|null;decisionReason:string|null;version:number};
type Transfer={transferId:string;fromLabel:string;toLabel:string;transferredByName:string;transferredAt:string;reason:string|null};
type Quantities={validQuantity:number;cancelledQuantity:number;quantity:number};
export type PanelRow=Ticket & Quantities & {request:Cancellation;itemVersion:number;orderVersion:number;productName:string;
  productionStatus:string;notes:string|null;pizza?:import("./pizza").Composition};
type Item=Quantities & {pendingCancellation:{quantity:number}|null;itemType:string;pizza?:import("./pizza").Composition;itemId:string;productName:string;quantity:number;notes:string|null;sentAt:string;
  destination:string;productionStatus:string;version:number};
export type Card=Ticket & Item;
export type Summary=Ticket & {hasPendingCancellation:boolean;subtotal:string;status:string;version:number};
export type Detail=Summary & {tableId:string|null;transfers:Transfer[];cancellations:Cancellation[];serviceFeeApplied:boolean|null;serviceFeePercentage:string|null;serviceFeeAmount:string;total:string;paidAmount:string;remainingBalance:string;canReceive:boolean;activeShiftId:string|null;payments:Payment[];items:(Item & {unitPrice:string;validTotalPrice:string;totalPrice:string})[]};
export type Table={tableId:string;label:string;capacity:number;state:string;orderId:string|null;number:string|null};
export type Product={id:string;categoryId:string;name:string;type:"SIMPLE"|"PIZZA";price?:string;destination:string};
export type Line={pizza?:import("./pizza").Choice;composition?:import("./pizza").Composition;productId:string;name:string;expectedUnitPrice:string;quantity:number;notes?:string};
export type Intent={key:string;path:string;body:string};
export type Receipt=Payment & {number:string};
export type Payment={paymentId:string;shiftId:string|null;changeAmount:string;appliedAmount:string;receivedAmount:string;method:string;confirmedAt:string};
export const methods:Record<string,string>={CASH:"Dinheiro",PIX:"Pix",CREDIT_CARD:"Cartão de crédito",DEBIT_CARD:"Cartão de débito"};
export const labels:Record<string,string>={REQUESTED:"Solicitado",APPROVED:"Aprovado",REJECTED:"Rejeitado",OPEN:"Aberta",CLOSING:"Fechando",CLOSED:"Paga",CANCELLED:"Encerrada",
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

~~~~~~

## comanda-digital-frontend/src/operations/operations.css

~~~~~~css
.workspace:has(.ops) {padding:0}
.ops,.detail {display:flex;flex-direction:column;height:100dvh;min-height:0}
.top,.floor-nav,.tabs,.step,.tables small,.methods label {display:flex;align-items:center;gap:6px}
.top,.floor-nav {background:var(--surface);padding:6px 12px;border-bottom:1px solid var(--border)}
.top h1 {font-size:20px;margin-right:12px}
.top button {color:var(--ink)}
.sync-group {display:flex;margin-left:auto;flex:none}
.top [role=status] {margin:0;padding:0;background:transparent;color:inherit}
.top>.sound-status {color:var(--secondary);max-width:13ch;line-height:1.25}
.top>.sound-status:empty {display:none}
.cozinha .top>.tabs {order:1}
@media(min-width:1024px){.cozinha .top>.tabs {order:0}}
.sync [data-sync] {width:9px;height:9px;border-radius:50%;background:var(--muted)}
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
.cozinha .production.new {border-color:#fde68a;box-shadow:inset 0 0 0 2px #fde68a}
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

.pizza-builder {display:flex;flex-direction:column;min-height:0;max-height:65dvh;gap:16px}
.pizza-scroll {overflow:auto;overscroll-behavior:contain;padding:4px;scroll-padding:12px}
.pizza-builder legend {font-weight:800;font-size:18px;padding-block:10px}
.pizza-builder fieldset label {display:flex;align-items:center;gap:10px;min-height:52px;padding:10px;border-bottom:1px solid var(--border);overflow-wrap:anywhere}
.pizza-builder label:has(:checked) {background:var(--tint);border-radius:10px}
.pizza-builder small {margin-left:auto;font-weight:700}
.pizza-builder footer {border-top:1px solid var(--border);padding-top:12px}
.ingredients {display:grid;gap:6px;overflow-wrap:anywhere;margin-block:8px}
.production .ingredients {font-size:22px;font-weight:750}
.production .ingredients small {font-size:17px;line-height:1.5;color:inherit}
.production .ingredients strong {color:var(--warning)}
.cozinha .ingredients strong {color:#fde68a}
.production h3 {font-size:28px}

.salao .split:has(.receipt) .listing {display:none}
.checkout .financial {padding:14px;background:var(--canvas);border-radius:12px}
.checkout .financial>strong {display:block}
.checkout .financial p {color:var(--secondary)}
.register {margin-bottom:16px;overflow-wrap:anywhere}
.register .row,.checkout .row {flex-wrap:wrap}
.checkout {margin-block:16px}
.financial {font-variant-numeric:tabular-nums;overflow-wrap:anywhere}
.financial p {margin-block:6px}
.financial>strong:last-of-type {display:block;font-size:20px}
.sheet:has(.pay-action) {display:flex;flex-direction:column}
.sheet .pay-action {position:sticky;bottom:0}
.paper {display:none}
@media print {
  @page a4-doc {size:A4 portrait;margin:12mm}
  @page thermal-80mm {size:auto;margin:4mm}
  html,body,body:has(dialog[open]) {display:block!important;overflow:visible!important;height:auto!important;margin:0!important;background:white!important}
  body>*:not(.paper),dialog,dialog::backdrop {display:none!important}
  .paper {display:block;font:11pt/1.4 sans-serif;font-variant-numeric:tabular-nums;overflow-wrap:anywhere}
  .paper,.paper * {color:black!important;background:white!important;box-shadow:none!important;overflow:visible!important;height:auto!important}
  .paper.a4-doc {page:a4-doc}
  .paper.thermal-80mm {page:thermal-80mm;width:min(100%,72mm);margin:auto;font-size:10pt}
  .paper h1,.paper h2,.paper h3,.paper .financial>strong:last-of-type {font-size:1.15em;margin:6px 0}
  .paper article {padding:6px 0;border-bottom:1px dashed black;break-inside:avoid}
  .paper .entry,.paper p,.paper strong {break-inside:avoid}
  .paper .financial {text-align:right}
}

.pause {display:block;padding:12px;background:var(--warning-bg);color:var(--warning);font-weight:800;border-radius:10px}
.cozinha .production .pause {background:#fde68a;color:#18181b}
.review-link {display:inline-flex;align-items:center;min-height:44px;padding:0 12px;text-decoration:underline}
.requests {display:grid;gap:16px;grid-template-columns:minmax(0,1fr)}
.request {padding:16px;overflow-wrap:anywhere}
.request h2 {font-size:20px}
.cancelamentos .top h1 {display:block}
.request .row,.cancelamentos .top {flex-wrap:wrap}
.request-history {border-left:3px solid var(--border);padding:8px 12px;margin-block:8px;overflow-wrap:anywhere}
@media(min-width:801px){.requests {grid-template-columns:repeat(auto-fit,minmax(340px,1fr))}}
.cancelamentos.selected .listing {display:none}
.cancelamentos.selected .detail .back {display:flex}

~~~~~~

## comanda-digital-frontend/src/operations/pizza-sheet.tsx

~~~~~~tsx
import { useState } from "react";
import { Modal } from "../components/ui/modal";
import { Button, Input } from "../components/ui";
import { rules } from "../app/gestao/model";
import { useView } from "./live";
import { assemble, atSize, fraction, type Composition, type PizzaMenu } from "./pizza";
import { estimate, money, type Line } from "./model";

export function Ingredients({pizza,financial=false}:{pizza:Composition;financial?:boolean}) {
  const crust=pizza.options.find(o=>o.kind==="CRUST");
  const extras=pizza.options.filter(o=>o.kind==="ADDON");
  const label=(part:{name:string;price?:string})=>part.name+(financial&&part.price?" · "+money(part.price):"");
  return <div className="ingredients">
    {financial&&<strong>{pizza.sizeName} · {rules[pizza.pricingRule!]}</strong>}
    {pizza.flavors.map((part,i)=><div key={i}>{fraction[part.fractionDenominator]} {label(part)}</div>)}
    {crust&&<strong>+ Borda {label(crust)}</strong>}
    {!!extras.length&&<small>{extras.map(o=>"+ "+label(o)).join(" · ")}</small>}
    {financial&&pizza.basePrice&&<small>Base {money(pizza.basePrice)} · Extras {money(pizza.addonsPrice!)}</small>}
  </div>;
}

function toggle(ids:string[],id:string) {
  return ids.includes(id)?ids.filter(value=>value!==id):[...ids,id];
}
export function PizzaSheet({id,name,close,save,initial}:{id:string;name:string;close:()=>void;save:(line:Line)=>void;initial?:Line}) {
  const view=useView<PizzaMenu>("/orders/pizzas?ids="+id,0,false);
  const product=view.data?.items[0];
  const [sizeId,size]=useState("");
  const [flavorIds,flavors]=useState<string[]>([]);
  const [addonIds,addons]=useState<string[]>([]);
  const [crustId,crust]=useState("");
  const [term,search]=useState("");
  const [quantity,count]=useState(initial?.quantity??1);
  const [notes,note]=useState(initial?.notes??"");
  const expectedPricingRule=view.data?.pizzaPricingRule??"";
  const line=product&&assemble(product,{sizeId,flavorIds,addonIds,...(crustId?{crustId}:{}),expectedPricingRule},quantity,notes);
  const current=product&&atSize(product,sizeId);
  const n=flavorIds.length;
  const full=n===current?.size?.maxFlavors;
  return <Modal title={name} variant="sheet" closeButton dismiss={close}>
    {view.notice}
    {view.fresh&&!product&&<p>Pizza indisponível. <button onClick={view.refresh}>Atualizar</button></p>}
    {product&&<form className="pizza-builder" onSubmit={e=>{
      e.preventDefault();
      if(line&&view.fresh) save(line);
    }}>
      <div className="pizza-scroll stack">
        <fieldset><legend>Tamanho</legend>
          {product.sizes.map(s=><label key={s.sizeId}>
            <input type="radio" name="size" checked={sizeId===s.sizeId} onChange={()=>{
              if((n||crustId||addonIds.length)&&!window.confirm("Trocar o tamanho e limpar sabores, borda e adicionais?")) return;
              size(s.sizeId); flavors([]); crust(""); addons([]); search("");
            }}/>{s.name} · até {s.maxFlavors} {s.maxFlavors===1?"sabor":"sabores"}
          </label>)}
        </fieldset>
        {current?.size&&<>
          <fieldset><legend aria-live="polite">{n} de {current.size.maxFlavors} sabores</legend>
            <Input type="search" aria-label="Buscar sabores" placeholder="Buscar sabores" value={term} onChange={e=>search(e.target.value)}/>
            {full&&<p>Limite atingido. Desmarque um sabor para trocar.</p>}
            {current.flavors.map(f=>{
              const checked=flavorIds.includes(f.flavorId);
              if(!checked&&!f.name.toLowerCase().includes(term.trim().toLowerCase())) return null;
              return <label key={f.flavorId}>
                <input type="checkbox" checked={checked} disabled={!checked&&full} onChange={()=>flavors(toggle(flavorIds,f.flavorId))}/>
                <span>{checked&&<><b aria-hidden="true">{fraction[n]} </b><span className="sr-only">{n===1?"Inteira":"1 de "+n+" partes"} </span></>}{f.name}</span>
                <small>{money(f.price)}</small>
              </label>;
            })}
          </fieldset>
          <fieldset><legend>Borda e adicionais para a pizza inteira</legend>
            <label><input type="radio" name="crust" checked={!crustId} onChange={()=>crust("")}/>Sem borda</label>
            {["CRUST","ADDON"].map(kind=>current.options.filter(o=>o.kind===kind).map(o=>{
              const border=kind==="CRUST",checked=border?crustId===o.optionId:addonIds.includes(o.optionId);
              return <label key={o.optionId}>
                <input type={border?"radio":"checkbox"} name={border?"crust":undefined} checked={checked}
                  disabled={!border&&!checked&&addonIds.length>=20}
                  onChange={()=>border?crust(o.optionId):addons(toggle(addonIds,o.optionId))}/>
                <span>{border?"Borda ":""}{o.name}</span><small>{o.price==="0.00"?"Grátis":money(o.price)}</small>
              </label>;
            }))}
          </fieldset>
          <label>Quantidade<Input type="number" required min={1} max={999} value={quantity||""} onChange={e=>count(Math.max(0, Math.min(999, Math.trunc(Number(e.target.value)) || 0)))}/></label>
          <label>Observação<Input maxLength={250} value={notes} onChange={e=>note(e.target.value)}/></label>
        </>}
      </div>
      <footer className="stack">
        <strong aria-live="polite">{rules[expectedPricingRule]}{line&&Number.isInteger(quantity)&&quantity>0&&quantity<=999&&
          " · "+money(line.expectedUnitPrice)+" cada · "+estimate([line])}</strong>
        <Button type="submit" disabled={!view.fresh||!line||!Number.isInteger(quantity)||quantity<1||quantity>999}>
          {initial?"Substituir pizza":"Adicionar ao carrinho"}
        </Button>
      </footer>
    </form>}
  </Modal>;
}

~~~~~~

## comanda-digital-frontend/src/operations/pizza.ts

~~~~~~ts
import type { Line } from "./model";

export type Choice={sizeId:string;flavorIds:string[];crustId?:string;addonIds:string[];expectedPricingRule:string};
type Prices={name:string;prices:{sizeId:string;price:string}[]};
export type Configuration={productId:string;name:string;destination:string;
  sizes:{sizeId:string;name:string;maxFlavors:number}[];
  flavors:(Prices & {flavorId:string})[];
  options:(Prices & {optionId:string;kind:string})[]};
export type PizzaMenu={pizzaPricingRule:string;items:Configuration[]};
export type Composition={sizeName:string;pricingRule?:string;basePrice?:string;addonsPrice?:string;
  flavors:{name:string;fractionDenominator:number;price?:string}[];
  options:{name:string;kind:string;price?:string}[]};

export const fraction=["","Inteira","½","⅓","¼"];
const cents=(price:string)=>BigInt(price.replace(".",""));
export function quote(rule:string,flavors:string[],extras:string[]) {
  const n=BigInt(flavors.length), two=BigInt(2), values=flavors.map(cents);
  const sum=values.reduce((a,b)=>a+b);
  const base=rule==="HIGHEST_PRICE"?values.reduce((a,b)=>a>b?a:b):(two*sum+n)/(two*n);
  const unit=extras.reduce((a,b)=>a+cents(b),base).toString().padStart(3,"0");
  return unit.slice(0,-2)+"."+unit.slice(-2);
}

export function atSize(product:Configuration,sizeId:string) {
  const priced=<T extends Prices>(parts:T[])=>parts.flatMap(part=>{
    const cell=part.prices.find(p=>p.sizeId===sizeId);
    return cell?[{...part,price:cell.price}]:[];
  });
  return {size:product.sizes.find(s=>s.sizeId===sizeId),
    flavors:priced(product.flavors),options:priced(product.options)};
}
export function assemble(product:Configuration,choice:Choice,quantity:number,notes?:string):Line|undefined {
  const {size,flavors,options}=atSize(product,choice.sizeId);
  const n=choice.flavorIds.length;
  if (!size||!n||n>size.maxFlavors||choice.addonIds.length>20) return;
  const selected=choice.flavorIds.flatMap(id=>flavors.filter(f=>f.flavorId===id));
  const extras=[...(choice.crustId?[choice.crustId]:[]),...choice.addonIds];
  const toppings=extras.flatMap(id=>options.filter(o=>o.optionId===id&&o.kind===(id===choice.crustId?"CRUST":"ADDON")));
  if(selected.length!==n||extras.length!==toppings.length) return;
  return {name:product.name,productId:product.productId,quantity,notes,pizza:choice,
    expectedUnitPrice:quote(choice.expectedPricingRule,selected.map(f=>f.price),toppings.map(o=>o.price)),
    composition:{sizeName:size.name,pricingRule:choice.expectedPricingRule,
      flavors:selected.map(({name,price})=>({name,price,fractionDenominator:n})),
      options:toppings.map(({name,price,kind})=>({name,price,kind}))}};
}

~~~~~~

## comanda-digital-frontend/src/operations/print.tsx

~~~~~~tsx
import { createRoot } from "react-dom/client";
import { flushSync } from "react-dom";
import type { Detail } from "./model";
import { useRef,useState,type ReactNode } from "react";
import { Button,Select } from "../components/ui";

export function Print({title,store,fresh,children,verify}:{verify?:Detail;title:string;store:string;fresh:boolean;children:ReactNode}) {
  const [error,warn]=useState("");
  const printing=useRef(false);
  const [format,setFormat]=useState("thermal-80mm");
  async function print(trigger:HTMLButtonElement) {
    if(printing.current) return;
    printing.current=true;
    warn("");
    try {
      await document.fonts?.ready;
      if(verify) {
        const res=await fetch("/api/orders/"+verify.orderId,{cache:"no-store",signal:AbortSignal.timeout(12000)});
        if(!res.ok||JSON.stringify(await res.json())!==JSON.stringify(verify)) throw new Error();
      }
      if(!trigger.isConnected || trigger.disabled) return;
      const copy=document.createElement("div");
      copy.className="paper "+format;
      document.body.append(copy);
      const root=createRoot(copy);
      flushSync(()=>root.render(<><h1>{store}</h1><h2>{title}{title==="Pré-conta"?" · Não fiscal":""}</h2>
        <time>Emissão · {new Date().toLocaleString("pt-BR")}</time>{children}</>));
      try { window.print(); }
      finally { root.unmount(); copy.remove(); trigger.focus({preventScroll:true}); }
    } catch { warn("Atualize e confira a comanda antes de imprimir."); }
    finally { printing.current=false; }
  }
  return <>
    {error&&<p role="alert">{error}</p>}
    <div className="row">
      <Select aria-label="Formato de impressão" value={format} onChange={e=>setFormat(e.target.value)}>
        <option value="thermal-80mm">Bobina 80 mm</option><option value="a4-doc">A4</option>
      </Select>
      <Button disabled={!fresh} onClick={e=>print(e.currentTarget)}>Imprimir {title.toLowerCase()}</Button>
    </div>
    <small>Confira papel e margens no diálogo e desative os cabeçalhos do navegador.</small>
  </>;
}

~~~~~~

## comanda-digital-frontend/src/operations/register.tsx

~~~~~~tsx
import { useState } from "react";
import { Button,Card,Input } from "../components/ui";
import { Modal } from "../components/ui/modal";
import { methods,money } from "./model";
import { cents,decimal,inputAmount } from "./settlement";
import { Print } from "./print";

export const shifts="/cash-register/shifts";
type Shift={shiftId:string;status:string;version:number;openingFloat:string;openedAt:string;closedAt:string;operationalDate:string};
export type Current={shift:Shift|null;lastClosedShiftId:string|null};
export type Report={shift:Shift;totals:{expectedAmounts:Record<string,string>;paymentCount:number;movementCount:number;
  cashAppliedAmount:string;depositAmount:string;withdrawalAmount:string};
  reconciliation:{method:string;countedAmount:string;differenceAmount:string}[]};
type Confirm=(path:string,body:object,title:string)=>void;

function difference(value:string) {
  const n=cents(value);
  return n===0n?"Sem diferença":(n>0n?"Sobra +":"Falta ")+money(value);
}

export function Register({current,select,confirm,disabled}:{current:Current;select:(id:string)=>void;confirm:Confirm;disabled:boolean}) {
  const [type,setType]=useState("");
  const [value,setValue]=useState("");
  const [reason,setReason]=useState("");
  function resetMovement(next:string) {
    setValue("");
    setReason("");
    setType(next);
  }
  const shift=current.shift;
  const amount=inputAmount(value);
  const title=type==="DEPOSIT"?"Suprimento":type==="WITHDRAWAL"?"Sangria":"Abrir turno";
  return <Card className="stack register">
    {shift?<><strong>Turno aberto · {shift.operationalDate}</strong>
      <p>{new Date(shift.openedAt).toLocaleString("pt-BR")} · Fundo {money(shift.openingFloat)}</p>
      <div className="row"><button onClick={()=>resetMovement("DEPOSIT")}>Suprimento</button>
        <button onClick={()=>resetMovement("WITHDRAWAL")}>Sangria</button></div>
      <Button onClick={()=>select(shift.shiftId)}>Conferir e fechar</Button></>:
      <><strong>Caixa fechado</strong><Button onClick={()=>resetMovement("OPEN")}>Abrir turno</Button></>}
    {current.lastClosedShiftId&&<button onClick={()=>select(current.lastClosedShiftId!)}>Última conferência</button>}
    {type&&<Modal title={title} dismiss={()=>resetMovement("")} closeButton>
      <form className="stack" onSubmit={e=>{
        e.preventDefault();
        if(!amount||disabled) return;
        setType("");
        if(shift) confirm(shifts+"/"+shift.shiftId+"/movements",{type,amount,reason:reason.trim()},title+" · "+money(amount)+" · "+reason.trim());
        else confirm(shifts,{openingFloat:amount},"Abrir turno com fundo de "+money(amount));
      }}>
        <label>{shift?"Valor":"Fundo de troco"}<Input required inputMode="decimal" value={value} onChange={e=>setValue(e.target.value)}/></label>
        {!!value&&(!amount||!!shift&&amount==="0.00")&&<p role="alert">Confira o valor em reais. Movimentos exigem valor positivo.</p>}
        {shift&&<label>Motivo<Input required maxLength={250} pattern=".*\S.*" value={reason} onChange={e=>setReason(e.target.value)}/></label>}
        <Button type="submit" disabled={disabled||!amount||!!shift&&amount==="0.00"}>Revisar</Button>
      </form>
    </Modal>}
  </Card>;
}

export function Reconciliation({report,store,confirm,disabled,fresh}:{
  report:Report;store:string;confirm:Confirm;disabled:boolean;fresh:boolean;
}) {
  const [inputs,setInputs]=useState<Record<string,string>>({});
  const {shift,totals}=report;
  const [previous,setPrevious]=useState(totals);
  const changed=JSON.stringify(previous)!==JSON.stringify(totals);
  const closed=shift.status==="CLOSED";
  const counts=Object.fromEntries(Object.keys(methods).map(k=>[k,inputAmount(inputs[k]??"",28)]));
  const rows=Object.entries(methods).map(([key,label])=>{
    const expected=totals.expectedAmounts[key];
    const saved=report.reconciliation.find(l=>l.method===key);
    const counted=saved?.countedAmount??counts[key];
    const delta=saved?.differenceAmount??(counted?decimal(cents(counted)-cents(expected)):undefined);
    return {label,key,expected,counted,delta};
  });
  const content=<section className="financial">
    <h3>Dia operacional · {shift.operationalDate}</h3>
    <p>Abertura {new Date(shift.openedAt).toLocaleString("pt-BR")}</p>
    {closed&&<p>Fechamento {new Date(shift.closedAt).toLocaleString("pt-BR")}</p>}
    <p>Fundo {money(shift.openingFloat)} · Dinheiro aplicado {money(totals.cashAppliedAmount)}</p>
    <p>Suprimentos {money(totals.depositAmount)} · Sangrias {money(totals.withdrawalAmount)}</p>
    <p>{totals.paymentCount} pagamentos · {totals.movementCount} movimentos</p>
    {rows.map(({label,key,expected,counted,delta})=><article key={key} className="entry">
      <strong>{label} · Esperado {money(expected)}</strong>
      {expected.startsWith("-")&&<p>⚠ Dinheiro esperado negativo</p>}
      {closed?<p>Contado {money(counted!)}</p>:<label>Contado em {label}
        <Input required inputMode="decimal" aria-invalid={!!inputs[key]&&!counted} value={inputs[key]??""} onChange={e=>setInputs({...inputs,[key]:e.target.value})}/></label>}
      {!closed&&!!inputs[key]&&!counted&&<p role="alert">Informe um valor não negativo com até duas casas decimais.</p>}
      {delta&&<p>{difference(delta)}</p>}
    </article>)}
  </section>;
  return <div className="stack">
    {changed&&!closed&&<div role="alert">Lançamentos alterados. Antes, {previous.paymentCount} pagamentos e {previous.movementCount} movimentos.
      {rows.map(r=>previous.expectedAmounts[r.key]!==r.expected&&<p key={r.key}>{r.label} de {money(previous.expectedAmounts[r.key])} para {money(r.expected)}</p>)}
      <button disabled={!fresh} onClick={()=>setPrevious(totals)}>Revisei os lançamentos</button></div>}
    {content}
    {closed?<Print title="Conferência de turno" store={store} fresh={fresh}>{content}</Print>:
      <Button disabled={disabled||!fresh||changed||Object.values(counts).some(v=>!v)} onClick={()=>confirm(shifts+"/"+shift.shiftId+"/close",
        {version:shift.version,expectedTotals:totals,countedAmounts:counts},"Encerrar turno definitivamente? "+
          rows.map(r=>r.label+" · Esperado "+money(r.expected)+" · Contado "+money(r.counted!)+" · "+difference(r.delta!)).join(" / "))}>Fechar turno</Button>}
  </div>;
}

~~~~~~

## comanda-digital-frontend/src/operations/settlement.ts

~~~~~~ts
export const cents=(s:string)=>BigInt(s.replace(".",""));
export function decimal(n:bigint) {
  const s=(n<0n?-n:n).toString().padStart(3,"0");
  return (n<0n?"-":"")+s.slice(0,-2)+"."+s.slice(-2);
}
export function inputAmount(s:string,digits=18) {
  if(!/^(?:\d+|[1-9]\d{0,2}(?:\.\d{3})+)(?:,\d{1,2})?$/.test(s)) return;
  const [whole,fraction=""]=s.replaceAll(".","").split(",");
  const normalized=whole.replace(/^0+(?=\d)/,"");
  if(normalized.length<=digits) return normalized+"."+fraction.padEnd(2,"0");
}
export const fee=(subtotal:bigint,rate:string)=>(subtotal*cents(rate)+5000n)/10000n;
export function divide(balance:bigint,people:string) {
  if(!/^[1-9]\d*$/.test(people)) return [];
  const n=BigInt(people), q=balance/n,r=balance%n;
  return [...(r?[{from:1n,to:r,value:q+1n}]:[]),{from:r+1n,to:n,value:q}];
}

~~~~~~

## comanda-digital-frontend/src/operations/workstation.tsx

~~~~~~tsx
"use client";

import { Requests } from "./adjustments";
import { Ingredients } from "./pizza-sheet";
import { useEffect, useLayoutEffect, useMemo, useRef, useState } from "react";
import type { Identity } from "../session";
import { canonical, operation, operationBody } from "../operation-contracts";
import { ArrowLeft, BellRing, CircleCheck, Grid2X2, Plus, Store, Users } from "lucide-react";
import { AccountMenu, Shell } from "../components/shell";
import { Badge, Button, Card, EmptyState, SyncStatus, Toast } from "../components/ui";
import { Modal } from "../components/ui/modal";
import { HistoryGuard } from "../app/gestao/history";
import { destinations } from "../app/gestao/model";
import { Channel, ChannelContext } from "./channel";
import { useAlerts } from "./alerts";
import { Tabs, useView } from "./live";
import { Register, Reconciliation, shifts, type Current, type Report } from "./register";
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
  type PanelRow,
  type Page,
  type Detail,
  type Intent,
  type Receipt,
  type Summary,
  type Table,
} from "./model";

const titles = { cancelamentos:"Cancelamentos", salao: "Salão", cozinha: "Cozinha", caixa: "Caixa" };
export type Act = (action: string, body: object, title: string) => void;
type Confirmation = { path: string; body: object; title: string; snapshot?: string; register?:string; panel?:string; destinations?:string };

export function Workstation({ area, user }: { area: Area; user: Identity }) {
  return <Connected key={[area,user.id,user.tenantId,user.role].join(":")} area={area} user={user} />;
}

function Connected({area,user}: {area: Area; user: Identity}) {
  const [channel] = useState(()=>new Channel());
  const [status,setStatus] = useState("Conectando");
  useEffect(()=>channel.start(setStatus),[channel]);
  if (channel.denied) return <p role="alert">{status} <a href={status.startsWith("Altere") ? "/alterar-senha" : "/login"}>Continuar</a></p>;
  return <ChannelContext.Provider value={channel}>
    <Station area={area} user={user} status={status}/>
  </ChannelContext.Provider>;
}

function Station({area,user,status}: {area: Area; user: Identity; status: string}) {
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
  const management=area==="cancelamentos";
  const [bucket,setBucket]=useState("PENDING");
  const panel=useView<Page<PanelRow>>(management?"/cancellations?bucket="+bucket+"&page="+page:"",epoch);
  const panelSnapshot=JSON.stringify(panel.data);
  const [targetPage,setTargetPage]=useState<number>();
  const free=useView<Page<Table>>(targetPage===undefined?"":"/orders/tables?state=FREE&page="+targetPage,epoch);
  const destinationsSnapshot=JSON.stringify(free.data);
  const kitchen = area === "cozinha",
    checkout = area === "caixa",
    ready = tab === "ready";
  const alerts = useAlerts(kitchen,filter);
  const detail = useView<Detail>(selected ? "/orders/" + selected : "", epoch);
  const [reportId,setReportId]=useState("");
  const [movement,setMovement]=useState("");
  const current=useView<Current>(checkout?shifts+"/current":"",epoch);
  const report=useView<Report>(checkout&&reportId?shifts+"/"+reportId:"",epoch);
  const registerSnapshot=JSON.stringify(reportId?report.data:current.data);
  const registerFresh=reportId?report.fresh:current.fresh;
  function review(path:string,body:object,title:string) { confirm({path,body,title,register:registerSnapshot}); }
  const disabled = !!pending || busy || !hydrated;
  const snapshot = useMemo(() => JSON.stringify(detail.data), [detail.data]);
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
        let target = pending?.path.split("/")[2] ?? keys[0]?.slice(drafts.length);
        if(pending?.path.endsWith("/cancellations")) {
          try { target=JSON.parse(pending.body).orderId; }
          catch { setError("Não foi possível ler a solicitação salva."); }
        }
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
    setTargetPage(undefined);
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
    const storage = slot + op.name + ":" + key;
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
      if (!save(storage) || !save(slot + op.name)) setUnsafe(true);
      setPending(undefined);
      refresh((n) => n + 1);
      if (response.status === 403 && op.name === "payments" && pending) {
        setError("Permissão alterada. Confira o pagamento com um responsável antes de cobrar novamente.");
        return;
      }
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
        select(data.status==="CLOSED"?"":target);
      }
      if(op.name==="movements"||op.name==="openShift") setMovement(key);
      if(op.name==="close") setReportId(data.shift.shiftId);
      if (op.name === "cancel") select("");
    } catch {
      if(op.name==="close") setReportId("");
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
        destinations:action==="transfers"?destinationsSnapshot:undefined,
        path: action.startsWith("/")?action:"/orders/" + selected + "/" + action,
        body,
        title: action==="transfers"?title:title + " · " + identify(detail.data),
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
      : checkout || management
        ? ""
        : ready ? "/orders/ready-items?page=" + page : "/orders/ready-items?size=1",
    epoch,
  );
  const changedSnapshot = (!!confirmation?.panel && (confirmation.panel!==panelSnapshot || !!panel.error)) ||
    (!!confirmation?.destinations && confirmation.destinations!==destinationsSnapshot) || (!!confirmation?.register && confirmation.register!==registerSnapshot) || !!confirmation?.snapshot && (confirmation.snapshot !== snapshot || !!detail.error ||
    (checkout && (!!orders.error || !orders.data?.items.some(row=>row.orderId===selected))));
  const [rejected, reject] = useState<Confirmation>();
  if (changedSnapshot && rejected !== confirmation) reject(confirmation);
  const stale = changedSnapshot || (!!confirmation && rejected === confirmation);
  const outdated = (!!confirmation?.panel && (!panel.fresh||stale)) || (!!confirmation?.destinations&&!free.fresh) || (!!confirmation?.register && (!registerFresh || stale)) || !!confirmation?.snapshot && (stale || !detail.fresh || (checkout && !orders.fresh));
  const views = [list, orders, queue, detail,current,report,panel,free];
  const times = views.flatMap((view) => (view.time ? [view.time] : []));
  const term = search.trim().toLowerCase();
  const rows = orders.data?.items.filter(
    (row) =>
      (!checkout || !filter || row.serviceType === filter) &&
      (!term || identify(row).toLowerCase().includes(term)),
  );
  const paged = management?panel.data:tables ? list.data : queue.data;
  function changeFilter(next: string) {
    alerts.clear();
    setPage(0);
    setFilter(next);
  }
  useEffect(()=>{
    if ((management || tables || ready || kitchen) && page && paged && !paged.items.length) {
      const timer = setTimeout(()=>setPage(Math.max(0,Math.ceil(paged.totalElements/paged.size)-1)),0);
      return ()=>clearTimeout(timer);
    }
  },[tables,ready,kitchen,page,paged,management]);
  useEffect(()=>{
    if(targetPage && free.data && !free.data.items.length) {
      const last=Math.max(0,Math.ceil(free.data.totalElements/free.data.size)-1);
      const timer=setTimeout(()=>setTargetPage(last),0);
      return ()=>clearTimeout(timer);
    }
  },[targetPage,free.data]);
  const listing = useRef<HTMLDivElement>(null);
  const previousFocus = useRef<{node:Element; index:number} | null>(null);
  useLayoutEffect(()=>{
    const panel = listing.current;
    const previous = previousFocus.current;
    if (!panel || !previous || previous.node.isConnected || document.activeElement !== document.body) return;
    const controls = panel.querySelectorAll<HTMLButtonElement>(".card:is(button), .production button, .request button");
    const target = controls[Math.min(previous.index,controls.length-1)] ?? panel.closest(".ops")?.querySelector<HTMLButtonElement>(".sync");
    target?.focus({preventScroll:true});
    previousFocus.current = null;
  });
  const content = (
    <div className={"ops " + area + (selected ? " selected" : "")}>
      <HistoryGuard />
      <header className="top">
        <h1>{titles[area]}</h1>
        {!checkout && !management && <strong>{user.tenantName}</strong>}
        {kitchen && (
          <Tabs value={filter} change={changeFilter} options={{ "": "Todos", KITCHEN: "Cozinha", BAR: "Bar" }} />
        )}
        {kitchen && alerts.control}
        <SyncStatus
          channel={status}
          time={times.length ? Math.min(...times) : undefined}
          failed={views.some((v) => !!v.error)}
          refresh={() => refresh((n) => n + 1)}
        />
        {!checkout && !management && <AccountMenu user={user} />}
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
            {pending.path.endsWith("/decision")?"Verificar decisão":pending.path.endsWith("/transfers")?"Verificar transferência":
              pending.path.endsWith("/cancellations")?"Verificar solicitação":pending.path.endsWith("/payments") ? "Verificar pagamento" : pending.path.endsWith("/close")?"Verificar fechamento":
              pending.path.endsWith("/movements")?"Verificar movimento":pending.path===shifts?"Verificar abertura":"Verificar envio"}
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
        <div className="listing scroll" ref={listing} onFocus={event=>{
          const controls = event.currentTarget.querySelectorAll(".card:is(button), .production button, .request button");
          const index = Array.from(controls).indexOf(event.target);
          previousFocus.current = index < 0 ? null : {node:event.target,index};
        }}>
          {tables && (
            <Tabs
              value={filter}
              change={changeFilter}
              options={{ "": "Todas", FREE: "Livres", OCCUPIED: "Ocupadas", CLOSING: "Fechando" }}
            />
          )}
          {management&&<>
            <Tabs options={{PENDING:"Pendentes",HISTORY:"Histórico"}} value={bucket} change={v=>{setPage(0);setBucket(v);}}/>
            {panel.notice}
            {panel.data&&<Requests rows={panel.data.items} disabled={disabled||!panel.fresh} open={choose}
              decide={(path,body,title)=>confirm({path,body,title,panel:panelSnapshot})}/>}
          </>}
          {checkout && (
            <>{manager&&<a className="review-link" href="/gestao/cancelamentos">Cancelamentos</a>}
              {current.notice}
              {current.data&&<Register key={movement+current.data.shift?.shiftId} current={current.data} select={setReportId}
                disabled={disabled||!current.fresh} confirm={review}/>}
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
                    Subtotal {money(row.subtotal)} {row.hasPendingCancellation&&" · Cancelamento solicitado"}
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
                  const waiting=queue.paused?.has(row.itemId);
                  const start = row.productionStatus === "PENDING";
                  return (
                    <Card key={row.itemId} className={"production " + row.productionStatus + (alerts.marks.has(row.itemId) ? " new" : "")}>
                      {alerts.marks.has(row.itemId) && <strong>Novo</strong>}
                      <div className="row">
                        {destinations[row.destination]} ·{" "}
                        {Math.max(0, Math.floor((queue.time! - Date.parse(row.sentAt)) / 60000))} min
                        <strong>{labels[row.productionStatus]}</strong>
                      </div>
                      <strong>{identify(row)}</strong>
                      <h3>
                        {row.validQuantity??row.quantity} × {row.productName}{row.pizza&&" · "+row.pizza.sizeName}
                      </h3>
                      {waiting?<strong className="pause">Cancelamento solicitado · consultando quantidade</strong>:
                        row.pendingCancellation&&<strong className="pause">CANCELAMENTO SOLICITADO · {row.pendingCancellation.quantity} de {row.validQuantity} unidades válidas</strong>}
                      {!!row.cancelledQuantity&&<b>{row.cancelledQuantity} cancelada(s) · Restam {row.validQuantity}</b>}
                      {row.pizza&&<Ingredients pizza={row.pizza}/>}
                {row.notes && <p>{row.notes}</p>}
                      <Button
                        disabled={disabled||!queue.fresh||!!row.pendingCancellation||waiting}
                        onClick={() => queue.isCurrent() && !row.pendingCancellation && (
                          ready
                            ? submit("/orders/items/" + row.itemId + "/deliver", { version: row.version })
                            : submit("/kitchen/items/" + row.itemId + "/advance", {
                                version: row.version,
                                productionStatus: start ? "IN_PROGRESS" : "READY",
                              }))
                        }
                      >
                        {ready ? "Marcar como entregue" : start ? "Iniciar preparo" : "Marcar como pronto"}
                      </Button>
                    </Card>
                  );
                })}
              </div>
            ))}
          {(management || tables || ready || kitchen) && paged && (page > 0 || paged.totalElements > paged.size) && (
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
                order={detail.data} store={user.tenantName??''} paid={receipt?.paymentId??''}
                checkout={checkout||management}
                management={management}
                transfer={area==="salao"?{page:targetPage,setPage:setTargetPage,free}:undefined}
                manager={manager}
                disabled={disabled}
                fresh={detail.fresh}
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
            <p>Aplicado {money(receipt.appliedAmount)} · Troco {money(receipt.changeAmount)}</p>
            <p>{new Date(receipt.confirmedAt).toLocaleString("pt-BR")}</p>
            <button onClick={() => setReceipt(undefined)}>Voltar</button>
          </Card>
        ) : (
          checkout && <EmptyState>Selecione uma comanda para conferir o consumo.</EmptyState>
        )}
      </div>
      {reportId&&<Modal title="Conferência de turno" closeButton dismiss={()=>setReportId("")}>
        {error&&<p role="alert">{error}</p>}
        {report.notice}
        {report.data&&<Reconciliation key={reportId} report={report.data} store={user.tenantName??""} disabled={disabled}
          fresh={report.fresh} confirm={review}/>}
      </Modal>}
      {confirmation && (
        <Modal title={confirmation.title} dismiss={() => confirm(undefined)}>
          {outdated && <p role="alert">{confirmation.register?"Confira novamente os dados do turno.":stale ? "A comanda mudou. Volte e confira os dados." : "Conferindo a comanda…"}</p>}
          <div className="actions">
            <button onClick={() => confirm(undefined)}>Voltar</button>
            <Button
              disabled={disabled || outdated}
              onClick={() => {
                if(disabled||outdated||(confirmation.snapshot&&(!detail.isCurrent()||(checkout&&!orders.isCurrent())))||
                  (confirmation.register&&!(reportId?report.isCurrent():current.isCurrent()))||
                  (confirmation.panel&&!panel.isCurrent())||(confirmation.destinations&&!free.isCurrent())) return;
                if(confirmation.destinations) setTargetPage(undefined);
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
  return management?<Shell user={user} path="/gestao/cancelamentos">{content}</Shell>:checkout ? (
    <Shell user={user} path="/caixa">
      {content}
    </Shell>
  ) : (
    content
  );
}

~~~~~~

## comanda-digital-frontend/src/app/caixa/page.tsx

~~~~~~tsx
import { access } from "../../access";
import { Retry } from "../../retry";
import { Workstation } from "../../operations/workstation";

export default async function Page() {
  const user=await access("caixa");
  return user?<Workstation area="caixa" user={user}/>:<Retry/>;
}

~~~~~~

## comanda-digital-frontend/src/app/cozinha/page.tsx

~~~~~~tsx
import { access } from "../../access";
import { Retry } from "../../retry";
import { Workstation } from "../../operations/workstation";

export default async function Page() {
  const user=await access("cozinha");
  return user?<Workstation area="cozinha" user={user}/>:<Retry/>;
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/history.tsx

~~~~~~tsx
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

## comanda-digital-frontend/src/app/gestao/model.ts

~~~~~~ts
import type { Resource } from "../../store-contracts";

export type Row = { version:number; id?:string; active?:boolean; name?:string; label?:string;
  role?:string; email?:string; capacity?:number; categoryId?:string; categoryName?:string; categoryActive?:boolean;
  type?:string;available?:boolean;kind?:string;maxFlavors?:number;prices?:{sizeId:string;price:string}[];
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

## comanda-digital-frontend/src/app/salao/page.tsx

~~~~~~tsx
import { access } from "../../access";
import { Retry } from "../../retry";
import { Workstation } from "../../operations/workstation";

export default async function Page() {
  const user=await access("salao");
  return user?<Workstation area="salao" user={user}/>:<Retry/>;
}

~~~~~~

## comanda-digital-frontend/src/components/ui/index.tsx

~~~~~~tsx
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
export function SyncStatus({ time, failed, refresh, channel = "Conectado" }: { channel?: string; time?: number; failed: boolean; refresh: () => void }) {
  const status = failed
    ? channel + " · Dados desatualizados"
    : time
      ? channel + " · Última atualização " + new Date(time).toLocaleTimeString("pt-BR")
      : channel + " · Carregando…";
  return (
    <div className="sync-group">
      <button
        className="sync"
        title={status}
        onClick={refresh}
        aria-label={(failed ? "Tentar novamente" : "Atualizar") + " · " + status}
      >
        <span data-sync={failed || channel === "Desconectado" ? "failed" : time && channel === "Conectado" ? "ok" : "loading"} />
        <RefreshCw size={17} />
        <small>{channel}<br/>{failed ? "Repetir" : time ? new Date(time).toLocaleTimeString("pt-BR") : "…"}</small>
      </button>
      <span className="sr-only" role="status">{channel}{failed && " · Dados desatualizados"}</span>
    </div>
  );
}

~~~~~~

## comanda-digital-frontend/src/components/ui/modal.tsx

~~~~~~tsx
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

~~~~~~

## comanda-digital-frontend/src/app/api/[...path]/route.ts

~~~~~~ts
import { NextRequest, NextResponse } from "next/server";
import { storeRoute, storeQuery, validStoreBody, validatedBody, storeResult } from "../../../store-contracts";
import { backend, cookieName, identity } from "../../../session";
import { allowed, list, pagination, payload, summary, tenant } from "../../../contracts";

import { canonical, operation, operationQuery, operationResult, operationBody } from "../../../operation-contracts";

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
  ["EVENT_LIMIT_REACHED","Limite de conexões ou tickets atingido."],
  ["PAYLOAD_TOO_LARGE","Envie menos dados."],["IDEMPOTENCY_CONFLICT","Chave já usada em outra ação."],
  ["TABLE_INACTIVE","Mesa inativa."],
  ["PRICE_CHANGED","O preço mudou. Revise o carrinho."],["PRODUCT_UNAVAILABLE","Remova ou substitua o produto indisponível."],
  ["SHIFT_ALREADY_OPEN","Já existe um turno aberto."],["SHIFT_CLOSED","Turno encerrado."],
  ["SERVICE_FEE_CHANGED","Percentual alterado. Revise o serviço."],["SERVICE_FEE_FROZEN","Serviço já definido."],
  ["SERVICE_FEE_DECISION_REQUIRED","Escolha o serviço."],["AMOUNT_EXCEEDED","O valor supera o saldo."],
  ["RECONCILIATION_CHANGED","Lançamentos alterados. Revise a conferência."],
  ["PAYMENT_CONTEXT_REQUIRED","Atualize a estação antes de receber."],["ORDER_LIMIT_EXCEEDED","Limite da comanda excedido."],
  ["CANCELLATION_PENDING","Aguarde a decisão do cancelamento."],["ORDER_HAS_PAYMENTS","Já há pagamento confirmado nesta comanda."],
  ["PRODUCTION_PENDING","Aguarde o preparo."],["OVERRIDE_NOT_APPLICABLE","Exceção não aplicável."],
  ["CATEGORY_INACTIVE","Escolha uma categoria ativa."], ["NOT_FOUND","Cadastro não encontrado."],
  ["ACCOUNT_CONFLICT","Não foi possível usar esses dados. Revise o cadastro."],
  ["TABLE_CONFLICT","Essa identificação já está em uso."],
  ["CATEGORY_CONFLICT","Esse nome de categoria já está em uso."],
  ["SIZE_CONFLICT","Esse tamanho já existe."],["FLAVOR_CONFLICT","Esse sabor já existe."],
  ["OPTION_CONFLICT","Essa opção já existe."],
  ["PRODUCT_CONFLICT","Esse nome de produto já está em uso nesta categoria."],
  ["UNSUPPORTED_MEDIA_TYPE", "Envie os dados em JSON."],
  ["FORBIDDEN","Acesso negado."], ["PASSWORD_CHANGE_REQUIRED","Altere sua senha."],
  ["TENANT_NOT_FOUND","Unidade não encontrada."], ["TENANT_CONFLICT","Não foi possível usar esses dados. Revise o cadastro."],
  ["INVALID_TRANSITION","A unidade já está nessa situação."],
  ["STALE_VERSION","A unidade foi alterada. Recarregue os dados para continuar."],
  ["VALIDATION_ERROR","Confira os dados informados."], ["INVALID_CREDENTIALS","E-mail ou senha inválidos."],
]);

async function failure(response: Response, store: boolean, operational: boolean, tableConflict?: string) {
  if (response.status === 500) return problem(500, "INTERNAL_ERROR", "Erro interno. Tente novamente.");
  if (response.status >= 500) throw new Error();
  const { code, fields } = await response.json();
  const message = operational && code === "STALE_VERSION" ? "Outra pessoa fez uma alteração. Revise os dados antes de continuar."
    : operational && code === "INVALID_TRANSITION" ? "A situação atual não permite esta ação."
    : code === "TABLE_IN_USE" ? tableConflict
    : store && code === "STALE_VERSION" ? "Outra pessoa alterou este cadastro. Recarregue os dados para continuar."
    : store && code === "INVALID_TRANSITION" ? "Cadastro já está nessa situação." : messages.get(code);
  if (!message) throw new Error();
  const safe = fields && Object.fromEntries(Object.keys(fields)
    .filter(key => /^(bucket|decisionReason|decision|expectedFromLabel|expectedToLabel|deliveredException|orderVersion|itemVersion|fromTableId|toTableId|openingFloat|amount|expectedTotals|countedAmounts|shiftId|applyServiceFee|expectedServiceFeePercentage|type|pizza|sizeId|flavorIds|addonIds|expectedPricingRule|crustId|maxFlavors|kind|prices|unavailable|optionId|flavorId|items|notes|quantity|productId|expectedUnitPrice|tableId|customerLabel|serviceType|reason|method|receivedAmount|overrideReason|overridePendingProduction|productionStatus|ids|id|page|size|version|active|role|temporaryPassword|label|capacity|categoryId|destination|price|serviceFeePercentage|pizzaPricingRule|allowWaiterCloseOrder|businessDayStart|email|password|currentPassword|newPassword|name|displayName|slug|timezone|owner\.(name|email|temporaryPassword))$/.test(key))
    .map(key => [key, key === "currentPassword" ? "Confira a senha atual." : "Confira este campo."]));
  const result = problem(response.status, code, message, safe);
  const retry = response.headers.get("Retry-After");
  if (response.status === 429 && code === "EVENT_LIMIT_REACHED" && retry &&
      /^[1-9]\d*$/.test(retry) && Number.isSafeInteger(Number(retry)))
    result.headers.set("Retry-After", retry);
  return result;
}

async function hasLogoutBody(body: ReadableStream<Uint8Array>) {
  const reader = body.getReader();
  try {
    for (;;) {
      const {done,value} = await reader.read();
      if (done) return false;
      if (value.byteLength) {
        await reader.cancel();
        return true;
      }
    }
  } catch {
    return true;
  } finally {
    reader.releaseLock();
  }
}

function streamEndpoint() {
  const local = (url: URL) => ["localhost", "127.0.0.1", "[::1]"].includes(url.hostname);
  function origin(value?: string) {
    if (!value || !/^https?:\/\/[^\s/@?#\\]+$/.test(value) || value.endsWith(":") || value.includes("*")) throw new Error();
    const url = new URL(value);
    if (local(url) && !/^https?:\/\/(?:localhost|127\.0\.0\.1|\[::1\])(?::\d+)?$/i.test(value)) throw new Error();
    if (url.port === "0" || (url.protocol !== "https:" && !local(url))) throw new Error();
    return url;
  }
  const configured = process.env.PUBLIC_API_URL;
  const api = origin(configured === undefined ? process.env.API_URL : configured);
  if (configured === undefined && (!local(api) || !local(origin(process.env.APP_ORIGIN)))) throw new Error();
  return api.origin + "/events/stream";
}

async function route(req: NextRequest) {
  const path = req.nextUrl.pathname.slice(4);
  const method = req.method;
  const store = storeRoute(path);
  const op = operation(path,method);
  const ticket = path === "/events/tickets";
  const methods = ticket ? ["POST"] : op?.methods ?? store?.methods ?? allowed(path);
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
  const query = op ? operationQuery(op.name,params) : store?.collection && method === "GET" ? storeQuery(store.resource,params)
    : path === "/admin/tenants" && method === "GET" ? pagination(params) : "";
  if (query === null || ((store || path.startsWith("/admin/")) && !query && params.size)) return bad();
  const key = op && method==="POST" ? req.headers.get("Idempotency-Key") ?? "" : undefined;
  if (key!==undefined && (!canonical.test(key) || (op && ["request","decision","transfers"].includes(op.name) && !/^[a-f0-9-]{14}4...-[89ab]/i.test(key)))) return bad();
  let body;
  if (ticket && (req.nextUrl.search || req.headers.has("Idempotency-Key"))) return bad();
  if ((ticket || logout) && req.body && await hasLogoutBody(req.body)) return bad();
  if (method !== "GET" && !logout && !ticket) {
    if (!/^application\/json(?:\s*;\s*charset=utf-8)?$/i.test(req.headers.get("content-type") ?? ""))
      return problem(415,"UNSUPPORTED_MEDIA_TYPE","Envie os dados em JSON.");
    let large=false;
    const raw = await validatedBody(req,data => op ? operationBody(op.name,data)
      : store ? validStoreBody(store.resource,method,data) : !!payload(path,method,data),
      op ? 128*1024 : 16384,()=>{large=true;});
    if (large && (op || store)) return problem(413,"PAYLOAD_TOO_LARGE","Envie menos dados.");
    if (!raw) return bad();
    body = raw;
  }

  try {
    const streamUrl = ticket ? streamEndpoint() : undefined;
    const response = await backend(method, path + query, token, body, key);
    if (logout && response.status !== 204) return unconfirmed();
    if (response.status === 401 && !login) return invalid();
    if (!response.ok) {
      const tableConflict = (op?.name==="open" || op?.name==="transfers") ? "Esta mesa já possui uma comanda aberta."
        : store?.resource==="tables" && method==="PATCH" ? "Encerre a comanda antes de desativar a mesa." : undefined;
      return await failure(response,!!store,!!op,tableConflict);
    }
    if (logout || path === "/auth/change-password") {
      if (response.status !== 204) throw new Error();
      return cookie(new NextResponse(null, { status: 204, headers }));
    }
    const data = await response.json();
    if (ticket) {
      if (response.status !== 201 || Object.keys(data).length !== 2 || typeof data.ticket !== "string" ||
          !/^[A-Za-z0-9_-]{42}[AEIMQUYcgkosw048]$/.test(data.ticket) || typeof data.expiresAt !== "string" ||
          !/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d{1,9})?Z$/.test(data.expiresAt) ||
          !(Date.parse(data.expiresAt) > Date.now())) throw new Error();
      return NextResponse.json({ ticket: data.ticket, expiresAt: data.expiresAt, streamUrl }, { status:201, headers });
    }
    if (op) return NextResponse.json(operationResult(op.name,data,response.status,op.name==='payments' && !('shiftId' in JSON.parse(body!))),{headers,status:response.status});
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

## comanda-digital-frontend/src/app/gestao/cancelamentos/page.tsx

~~~~~~tsx
import { access } from "../../../access";
import { Retry } from "../../../retry";
import { Workstation } from "../../../operations/workstation";

export default async function Page() {
  const user=await access("gestao");
  return user?<Workstation area="cancelamentos" user={user}/>:<Retry/>;
}

~~~~~~

## comanda-digital-frontend/tests/access.test.ts

~~~~~~ts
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

~~~~~~

## comanda-digital-frontend/tests/checkout.test.tsx

~~~~~~tsx
// @vitest-environment jsdom
import {cleanup,fireEvent,render,screen,within} from "@testing-library/react";
import {afterEach,beforeEach,it,expect,vi} from "vitest";
import {Checkout} from "../src/operations/checkout";
import {Reconciliation,Register,type Report} from "../src/operations/register";
import type {Detail} from "../src/operations/model";

beforeEach(()=>{
  HTMLDialogElement.prototype.showModal=function(){this.open=true;};
  HTMLDialogElement.prototype.close=function(){this.open=false;};
});
afterEach(cleanup);
it("descarta dados do suprimento cancelado antes de abrir uma sangria",()=>{
  const shift={shiftId:crypto.randomUUID(),status:"OPEN",version:0,openingFloat:"0.00",
    openedAt:new Date().toISOString(),closedAt:"",operationalDate:"2026-12-29"};
  const confirm=vi.fn();
  render(<Register current={{shift,lastClosedShiftId:null}} confirm={confirm} select={vi.fn()} disabled={false}/>);
  fireEvent.click(screen.getByText("Suprimento"));
  fireEvent.change(screen.getByLabelText("Valor"),{target:{value:"50"}});
  fireEvent.change(screen.getByLabelText("Motivo"),{target:{value:"Fundo adicional"}});
  fireEvent.click(screen.getByRole("button",{name:"Fechar"}));
  fireEvent.click(screen.getByText("Sangria"));
  for(const field of ["Valor","Motivo"]) expect((screen.getByLabelText(field) as HTMLInputElement).value).toBe("");
  expect(screen.getByText("Revisar").matches(":disabled")).toBe(true);
  expect(confirm).not.toHaveBeenCalled();
});
const order:Detail={tableId:crypto.randomUUID(),hasPendingCancellation:false,transfers:[],cancellations:[],orderId:crypto.randomUUID(),status:"OPEN",tableLabel:"01",number:"123456789",
  customerLabel:null,serviceType:"TABLE",version:1,subtotal:"156.00",serviceFeeApplied:null,serviceFeeAmount:"0.00",
  serviceFeePercentage:"10.00",activeShiftId:crypto.randomUUID(),total:"156.00",paidAmount:"0.00",
  remainingBalance:"156.00",payments:[],canReceive:true,items:[{itemType:"SIMPLE",validTotalPrice:"156.00",validQuantity:26,cancelledQuantity:0,pendingCancellation:null,quantity:26,productName:"Café",
    sentAt:new Date().toISOString(),itemId:crypto.randomUUID(),notes:null,unitPrice:"6.00",totalPrice:"156.00",
    productionStatus:"PENDING",version:0,destination:"BAR"}]};
it("identifica encerramento por cancelamento total sem indicar pagamento legado",()=>{
  const cancelled:Detail={...order,status:"CANCELLED",serviceFeePercentage:null,canReceive:false,
    subtotal:"0.00",total:"0.00",remainingBalance:"0.00",payments:[],
    items:[{...order.items[0],validQuantity:0,cancelledQuantity:26,validTotalPrice:"0.00"}]};
  render(<Checkout order={cancelled} store="Loja" manager checkout act={vi.fn()} fresh disabled={false}/>);
  expect(screen.getByText(/Comanda encerrada sem consumo/)).toBeTruthy();
  expect(screen.queryByText(/Pagamento anterior ao controle de turnos/)).toBeNull();
});

it("garçom recebe parcial em sheet sem exceção e sem controles do turno",()=>{
  const act=vi.fn();
  render(<Checkout order={order} store="Loja" manager={false} checkout={false} act={act} fresh disabled={false}/>);
  fireEvent.click(screen.getByText("Receber"));
  const sheet=within(screen.getByRole("dialog"));
  fireEvent.click(sheet.getByLabelText("Com serviço"));
  fireEvent.click(sheet.getByLabelText("Pix"));
  fireEvent.change(sheet.getByLabelText("Valor recebido"),{target:{value:"60"}});
  fireEvent.click(sheet.getByText("Registrar parcial"));
  expect(act).toHaveBeenCalledWith("payments",{shiftId:order.activeShiftId,version:1,applyServiceFee:true,
    expectedServiceFeePercentage:"10.00",receivedAmount:"60.00",method:"PIX"},expect.stringContaining("111,60"));
  fireEvent.click(screen.getByText("Receber"));
  fireEvent.change(screen.getByLabelText("Valor recebido"),{target:{value:"171,60"}});
  expect(screen.getByText("Quitar comanda").matches(":disabled")).toBe(true);
  expect(screen.queryByText(/Fechar com preparo|Sangria/)).toBeNull();
});
it("gestor precisa justificar preparo pendente e confere troco",()=>{
  const act=vi.fn();
  render(<Checkout order={order} store="Loja" manager checkout act={act} fresh disabled={false}/>);
  fireEvent.click(screen.getByLabelText("Sem serviço"));
  fireEvent.click(screen.getByLabelText("Dinheiro"));
  fireEvent.change(screen.getByLabelText("Valor recebido"),{target:{value:"160"}});
  fireEvent.click(screen.getByLabelText("Fechar com preparo pendente"));
  fireEvent.change(screen.getByLabelText("Motivo da exceção"),{target:{value:"Viagem"}});
  fireEvent.click(screen.getByText("Quitar comanda"));
  expect(act).toHaveBeenCalledWith("payments",expect.objectContaining({overrideReason:"Viagem",
    overridePendingProduction:true}),expect.stringContaining("Troco R$ 4,00"));
});
it("conferência preserva contagens e exige revisão de mudança compensada",()=>{
  const report={shift:{shiftId:crypto.randomUUID(),status:"OPEN",openingFloat:"100.00",version:0},
    totals:{paymentCount:0,movementCount:0,cashAppliedAmount:"0.00",depositAmount:"0.00",withdrawalAmount:"0.00",
      expectedAmounts:{CASH:"100.00",PIX:"0.00",CREDIT_CARD:"0.00",DEBIT_CARD:"0.00"}},reconciliation:[]} as unknown as Report;
  const confirm=vi.fn();
  const view=(data:Report)=><Reconciliation report={data} store="Loja" fresh confirm={confirm} disabled={false}/>;
  const {rerender}=render(view(report));
  for(const field of screen.getAllByRole("textbox")) fireEvent.change(field,{target:{value:"0"}});
  rerender(view({...report,totals:{...report.totals,movementCount:2,depositAmount:"10.00",withdrawalAmount:"10.00"}}));
  expect(screen.getByText("Fechar turno").matches(":disabled")).toBe(true);
  fireEvent.click(screen.getByText("Revisei os lançamentos"));
  fireEvent.click(screen.getByText("Fechar turno"));
  expect(confirm).toHaveBeenCalledWith(expect.stringContaining("/close"),expect.objectContaining({
    countedAmounts:{CASH:"0.00",PIX:"0.00",CREDIT_CARD:"0.00",DEBIT_CARD:"0.00"}}),expect.any(String));
});

~~~~~~

## comanda-digital-frontend/tests/events.test.tsx

~~~~~~tsx
// @vitest-environment jsdom
import {act,cleanup,fireEvent,render,screen} from "@testing-library/react";
import {beforeEach,afterEach,it,expect,vi} from "vitest";
import {Workstation} from "../src/operations/workstation";
import type {Identity} from "../src/session";

const id=crypto.randomUUID();
const user:Identity={id,name:"Ana",email:"a@example.test",role:"CASHIER",tenantId:id,tenantName:"Loja",mustChangePassword:false};
const item={itemId:id,destination:"BAR",productionStatus:"READY",version:1,sentAt:new Date().toISOString(),unitPrice:"6.00",totalPrice:"6.00"};
const summary={orderId:id,serviceType:"TABLE",tableLabel:"01",status:"OPEN",version:1,number:"123456789",subtotal:"6.00"};
const paths:string[]=[];
let reject=0;
let version=1;
let block:Promise<void>|undefined;
const sources:Source[]=[];
class Source extends EventTarget {
  onopen?:()=>void;
  onerror?:()=>void;
  close=vi.fn();
  constructor(readonly url:string) {super();sources.push(this);}
  open(){this.onopen?.();this.dispatchEvent(new MessageEvent("heartbeat",{data:"{}"}));}
  signal(type="ITEM_READY",eventId=crypto.randomUUID()){
    this.dispatchEvent(new MessageEvent("change",{data:JSON.stringify({
      type,eventId,occurredAt:new Date().toISOString(),orderId:id,itemId:id,destination:"BAR",...(type==="ORDER_BATCH_SENT"?{batchId:id,items:[item]}:{}),
    })}));
  }
}
const tick=(ms=0)=>act(()=>vi.advanceTimersByTimeAsync(ms));
beforeEach(()=>{
  vi.useFakeTimers();
  vi.spyOn(Math,"random").mockReturnValue(0.5);
  HTMLDialogElement.prototype.showModal=function(){this.open=true;};
  HTMLDialogElement.prototype.close=function(){this.open=false;};
  vi.stubGlobal("EventSource",Source);
  vi.stubGlobal("fetch",async(path:string)=>{
    paths.push(path);
    if(path.endsWith("/tickets")) return reject?new Response(null,{status:reject}):
      Response.json({ticket:crypto.randomUUID(),streamUrl:"https://api.example.test/events/stream"},{status:201});
    if(block) await block;
    if(path.startsWith("/api/cancellations")) return Response.json({page:0,size:20,totalElements:1,items:[{
      ...summary,orderVersion:version,itemVersion:1,validQuantity:1,cancelledQuantity:0,quantity:1,productName:"Café",
      request:{requestId:id,itemId:id,version:0,requestedByName:"Ana",requestedAt:new Date().toISOString(),
        quantity:1,status:"REQUESTED",reason:"Duplicado"}}]});
    if(path.endsWith(id)) return Response.json({...summary,version,items:[item],canReceive:true,activeShiftId:id,payments:[],serviceFeePercentage:"10.00"});
    return Response.json({items:path.startsWith("/api/kitchen")?[item]:path.startsWith("/api/orders?")?[summary]:[],
      page:0,size:100,totalElements:1});
  });
});
afterEach(()=>{
  cleanup();vi.useRealTimers();vi.restoreAllMocks();vi.unstubAllGlobals();
  paths.length=sources.length=reject=0;version=1;block=undefined;
});

it("bloqueia em T=0, agrega 150 ms e descarta a leitura em voo",async()=>{
  render(<Workstation user={user} area="caixa"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  fireEvent.click(screen.getByText(/Mesa 01/));
  await tick();
  fireEvent.click(screen.getByLabelText("Pix"));
  fireEvent.click(screen.getByLabelText("Sem serviço"));
  fireEvent.change(screen.getByLabelText("Valor recebido"),{target:{value:"6"}});
  fireEvent.click(screen.getByText("Quitar comanda"));
  const confirm=screen.getByText("Confirmar");
  expect(confirm.matches(":disabled")).toBe(false);
  paths.length=0;
  act(()=>sources[0].signal());
  expect(confirm.matches(":disabled")).toBe(true);
  await tick(100);
  act(()=>sources[0].signal());
  await tick(49);
  expect(paths).toHaveLength(0);
  let release!:()=>void;
  block=new Promise(resolve=>{release=resolve;});
  await tick(1);
  expect(paths).toHaveLength(1);
  act(()=>sources[0].signal());
  version++;
  release();
  await tick();
  expect(paths).toEqual(Array(2).fill("/api/orders/"+id));
  expect(confirm.matches(":disabled")).toBe(true);
});

it("suspende o polling, troca ticket com backoff e pausa em aba oculta",async()=>{
  render(<Workstation user={{...user,role:"WAITER"}} area="salao"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  paths.length=0;
  await tick(15000);
  expect(paths).toEqual([]);
  act(()=>sources[0].signal());
  await tick(150);
  expect(paths).toEqual(["/api/orders/ready-items?size=1"]);
  for(const delay of [1000,2000,4000,8000,16000,30000]){
    const n=sources.length;
    act(()=>sources[n-1].onerror?.());
    expect(sources[n-1].close).toHaveBeenCalledOnce();
    await tick(delay-1);
    expect(sources).toHaveLength(n);
    await tick(1);
    expect(sources).toHaveLength(n+1);
    expect(sources[n].url!==sources[n-1].url).toBe(true);
  }
  const hidden=vi.spyOn(document,"hidden","get").mockReturnValue(true);
  fireEvent(document,new Event("visibilitychange"));
  paths.length=0;
  await tick(45000);
  expect(paths).toEqual([]);
  hidden.mockReturnValue(false);
  fireEvent(document,new Event("visibilitychange"));
  await tick();
  expect(screen.getByRole("status").textContent).toBe("Conectando");
  expect(paths).toContain("/api/events/tickets");
});

it.each([401,403])("interrompe todas as leituras após %i",async(status)=>{
  reject=status;
  render(<Workstation user={user} area="caixa"/>);
  await tick();
  paths.length=0;
  await tick(60000);
  expect(paths).toEqual([]);
  expect(screen.getByRole("alert")).toBeTruthy();
});

it("emite um pulso por lote compatível e expira o destaque sem mover a página",async()=>{
  const start=vi.fn(),close=vi.fn(async()=>{});
  vi.stubGlobal("AudioContext",class {
    state="running";close=close;
    async resume(){}
    createOscillator(){return {frequency:{value:0},connect:vi.fn(),start,stop:vi.fn()};}
    createGain(){return {gain:{setValueAtTime:vi.fn(),exponentialRampToValueAtTime:vi.fn()},connect:vi.fn()};}
  });
  render(<Workstation user={{...user,role:"KITCHEN"}} area="cozinha"/>);
  await tick();
  act(()=>sources[0].open());
  fireEvent.click(screen.getByText("Ativar som"));
  await tick();
  expect(start).not.toHaveBeenCalled();
  fireEvent.click(screen.getByRole("button",{name:"Cozinha"}));
  act(()=>sources[0].signal("ORDER_BATCH_SENT"));
  expect(start).not.toHaveBeenCalled();
  fireEvent.click(screen.getByRole("button",{name:"Bar"}));
  act(()=>{sources[0].signal("ORDER_BATCH_SENT",id);sources[0].signal("ORDER_BATCH_SENT",id);});
  await tick();
  expect(start).toHaveBeenCalledOnce();
  expect(screen.getByText("Novo")).toBeTruthy();
  await tick(10000);
  expect(screen.queryByText("Novo")).toBeNull();
  fireEvent.click(screen.getByText("Som ativo"));
  expect(close).toHaveBeenCalledOnce();
});

it("respeita Retry-After mesmo em online, expira heartbeat e ignora callbacks antigos",async()=>{
  const api=globalThis.fetch;
  let limited=true;
  vi.stubGlobal("fetch",async(path:string,opts?:RequestInit)=>{
    if(limited && path.endsWith("/tickets")){
      limited=false;
      return new Response(null,{status:429,headers:{"Retry-After":"7"}});
    }
    return api(path,opts);
  });
  render(<Workstation user={user} area="caixa"/>);
  await tick(2000);
  fireEvent(window,new Event("online"));
  await tick(4999);
  expect(sources).toHaveLength(0);
  await tick(1);
  expect(sources).toHaveLength(1);
  act(()=>sources[0].onopen?.());
  await tick(10000);
  expect(sources[0].close).toHaveBeenCalledOnce();
  await tick(2000);
  act(()=>sources[1].open());
  await tick();
  paths.length=0;
  act(()=>sources[0].onerror?.());
  await tick(34999);
  expect(paths).toEqual([]);
  await tick(1);
  expect(sources[1].close).toHaveBeenCalledOnce();
  expect(paths.sort()).toEqual(["/api/cash-register/shifts/current","/api/orders?size=100&page=0"]);
});

it.each([401,403])("para ao receber %i na leitura mesmo com canal saudável",async(status)=>{
  const api=globalThis.fetch;
  let denied=false;
  vi.stubGlobal("fetch",(path:string,opts?:RequestInit)=> denied ? Promise.resolve(Response.json({}, {status})) : api(path,opts));
  render(<Workstation user={user} area="caixa"/>);
  await tick();
  denied=true;
  act(()=>sources[0].open());
  await tick();
  expect(sources[0].close).toHaveBeenCalledOnce();
  paths.length=0;
  await tick(60000);
  expect(paths).toEqual([]);
  expect(screen.getByRole("alert")).toBeTruthy();
});

it("rejeita páginas inconsistentes e tenta só a leitura com falha",async()=>{
  const api=globalThis.fetch;
  let cycles=0;
  vi.stubGlobal("fetch",(path:string,opts?:RequestInit)=>{
    if(!path.includes("/orders?")) return api(path,opts);
    const page=Number(new URL(path,"https://example.test").searchParams.get("page"));
    if(!page) cycles++;
    const row=page && cycles>2 ? {...summary,orderId:crypto.randomUUID(),tableLabel:"02"} : summary;
    return Promise.resolve(Response.json({page,size:1,totalElements:2,items:[row]}));
  });
  render(<Workstation user={user} area="caixa"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  expect(screen.getByRole("alert")).toBeTruthy();
  expect(screen.queryByText(/Mesa 01/)).toBeNull();
  await tick(2000);
  expect(screen.getByText(/Mesa 02/)).toBeTruthy();
  expect(cycles).toBe(3);
  expect(sources).toHaveLength(1);
});

it("reconcilia na queda e só no ciclo de 5 s durante as falhas em 1 e 3 s",async()=>{
  render(<Workstation user={{...user,role:"KITCHEN"}} area="cozinha"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  const status=screen.getByText("Conectado",{selector:'[role="status"]'});
  expect(status.closest("button")).toBeNull();
  expect(status.parentElement?.querySelectorAll("button")).toHaveLength(1);
  paths.length=0;
  const reads=()=>paths.filter(path=>path.startsWith("/api/kitchen/items"));
  for (const [index,delay] of [0,1000,2000].entries()) {
    await tick(delay);
    act(()=>sources[index].onerror?.());
    await tick();
    expect(reads()).toHaveLength(1);
  }
  await tick(1999);
  expect(reads()).toHaveLength(1);
  await tick(1);
  expect(reads()).toHaveLength(2);
});

it("volta da aba oculta em Conectando até a abertura da nova assinatura",async()=>{
  render(<Workstation user={user} area="caixa"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  const status=screen.getByRole("status");
  expect(status.textContent).toBe("Conectado");
  const hidden=vi.spyOn(document,"hidden","get").mockReturnValue(true);
  fireEvent(document,new Event("visibilitychange"));
  hidden.mockReturnValue(false);
  fireEvent(document,new Event("visibilitychange"));
  await tick();
  expect(status.textContent).toBe("Conectando");
  act(()=>sources[1].open());
  await tick();
  expect(status.textContent).toBe("Conectado");
});

it("libera o áudio e mantém o botão desligado quando resume é recusado",async()=>{
  const close=vi.fn(async()=>{});
  vi.stubGlobal("AudioContext",class {
    close=close;
    async resume(){throw new Error("Som bloqueado");}
  });
  render(<Workstation user={{...user,role:"KITCHEN"}} area="cozinha"/>);
  await tick();
  const button=screen.getByRole("button",{name:"Ativar som"});
  fireEvent.click(button);
  await tick();
  expect(screen.getByText("Som indisponível")).toBeTruthy();
  expect(button.getAttribute("aria-pressed")).toBe("false");
  expect(close).toHaveBeenCalledOnce();
});

it("fecha imediatamente ao receber change com JSON malformado",async()=>{
  render(<Workstation user={user} area="caixa"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  act(()=>{sources[0].dispatchEvent(new MessageEvent("change",{data:"{"}));});
  expect(sources[0].close).toHaveBeenCalledOnce();
  expect(sources).toHaveLength(1);
  await tick(1000);
  expect(sources).toHaveLength(2);
});

it.each(["caixa","cancelamentos","cozinha"] as const)("CD-008 · %s bloqueia clique e Enter já em T=0",async area=>{
  render(<Workstation user={{...user,role:"MANAGER"}} area={area}/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  if(area==="caixa"){
    fireEvent.click(screen.getByText(/Mesa 01/));
    await tick();
    fireEvent.click(screen.getByLabelText("Pix"));
    fireEvent.click(screen.getByLabelText("Sem serviço"));
    fireEvent.change(screen.getByLabelText("Valor recebido"),{target:{value:"6"}});
    fireEvent.click(screen.getByText("Quitar comanda"));
  }
  if(area==="cancelamentos") fireEvent.click(screen.getByText("Aprovar"));
  const button=screen.getByText(area==="cozinha"?"Marcar como pronto":"Confirmar");
  expect(button.matches(":disabled")).toBe(false);
  paths.length=0;
  act(()=>sources[0].signal("CANCELLATION_REQUESTED"));
  expect(button.matches(":disabled")).toBe(true);
  fireEvent.keyDown(button,{key:"Enter"});
  fireEvent.click(button);
  if(area==="cozinha") expect(screen.getByText(/consultando quantidade/)).toBeTruthy();
  await tick(100);
  act(()=>sources[0].signal("CANCELLATION_APPROVED"));
  version++;
  await tick(49);
  expect(paths).toEqual([]);
  await tick(1);
  expect(paths.length).toBe(area==="caixa"?2:1);
  expect(screen.queryByText(/consultando quantidade/)).toBeNull();
  expect(button.matches(":disabled")).toBe(area!=="cozinha");
});

it("CD-008 não libera decisão após GET anterior à invalidação ou falha REST",async()=>{
  const api=globalThis.fetch;
  let failure=false;
  vi.stubGlobal("fetch",async(path:string,init?:RequestInit)=>{
    if(failure&&path.startsWith("/api/cancellations")) return Response.json({}, {status:503});
    return api(path,init);
  });
  render(<Workstation user={{...user,role:"MANAGER"}} area="cancelamentos"/>);
  await tick();
  act(()=>sources[0].open());
  await tick();
  fireEvent.click(screen.getByText("Aprovar"));
  const confirm=screen.getByText("Confirmar");
  let release!:()=>void;
  block=new Promise(resolve=>{release=resolve;});
  act(()=>sources[0].signal("ITEM_READY"));
  await tick(150);
  act(()=>sources[0].signal("CANCELLATION_APPROVED"));
  failure=true;
  release();
  await tick();
  expect(confirm.matches(":disabled")).toBe(true);
  fireEvent.click(confirm);
  expect(paths.some(path=>path.endsWith("/decision"))).toBe(false);
  failure=false;
  version++;
  await tick(1000);
  expect(confirm.matches(":disabled")).toBe(true);
});

~~~~~~

## comanda-digital-frontend/tests/live.test.tsx

~~~~~~tsx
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

~~~~~~

## comanda-digital-frontend/tests/operations.test.ts

~~~~~~ts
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

it("protege os cinco caminhos de turno antes de encaminhar ao Spring",async()=>{
  const shifts="/cash-register/shifts",shift=shifts+"/"+id;
  const zero="0.00",amounts={CASH:zero,PIX:zero,CREDIT_CARD:zero,DEBIT_CARD:zero};
  const expectedTotals={paymentCount:0,movementCount:0,depositAmount:zero,withdrawalAmount:zero,
    cashAppliedAmount:zero,expectedAmounts:amounts};
  const posts:[string,object][]=[[shifts,{openingFloat:zero}],
    [shift+"/movements",{type:"DEPOSIT",amount:"1.00",reason:"Reserva"}],
    [shift+"/close",{version:0,expectedTotals,countedAmounts:amounts}]];
  for(const [path,input] of posts) {
    const body=JSON.stringify(input);
    expect((await request(path)).status).toBe(405);
    expect((await request(path,body,id,"https://outra.example")).status).toBe(403);
    for(const key of ["",id+","+id,"inválida"]) expect((await request(path,body,key)).status).toBe(400);
    expect((await request(path,body,id,origin,"text/plain")).status).toBe(415);
    expect((await request(path,body.padEnd(131073))).status).toBe(413);
  }
  for(const path of [shift,shifts+"/current"]) {
    expect((await request(path,"{}")).status).toBe(405);
    expect((await request(path+"?tenantId="+id)).status).toBe(400);
  }
  for(const path of [shifts+"/invalid",shifts+"/current/close",shift+"/extra"])
    expect((await request(path)).status).toBe(404);
  expect(api).not.toHaveBeenCalled();
  api.mockImplementation(async()=>Response.json({code:"NOT_FOUND",message:"privado"},{status:404}));
  for(const [path,input] of posts) {
    const body=JSON.stringify(input);
    const response=await request(path,body);
    expect(response.status).toBe(404);
    expect(await response.text()).not.toContain("privado");
    expect(api).toHaveBeenLastCalledWith("http://api"+path,expect.objectContaining({body,method:"POST",
      headers:expect.objectContaining({"Idempotency-Key":id})}));
  }
  expect((await request(shift)).status).toBe(404);
  api.mockResolvedValueOnce(Response.json({shift:null,lastClosedShiftId:null}));
  expect((await request(shifts+"/current")).status).toBe(200);
});

it("preserva o conflito definitivo de mesa ocupada na transferência",async()=>{
  api.mockResolvedValueOnce(Response.json({code:"TABLE_IN_USE",message:"interno"},{status:409}));
  const response=await request(root+"/transfers",JSON.stringify({
    version:1,fromTableId:id,toTableId:crypto.randomUUID(),expectedFromLabel:"01",expectedToLabel:"12",
  }));
  expect(response.status).toBe(409);
  expect(await response.json()).toEqual({code:"TABLE_IN_USE",message:"Esta mesa já possui uma comanda aberta."});
});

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

it("rejeita cartão com campos financeiros e soma centavos acima do limite seguro de number",()=>{
  const row={orderId:id,serviceType:"TABLE",tableLabel:"1",customerLabel:null,number:"123456789",batchId:id,itemId:id,
    itemType:"SIMPLE",productName:"Pão",quantity:1,notes:null,sentAt:"2026",startedAt:null,readyAt:null,destination:"BAR",productionStatus:"PENDING",
    version:0,price:"6.00",subtotal:"6.00",payment:"PIX",status:"OPEN"};
  expect(()=>operationResult("kitchen",{items:[row],page:0,size:1,totalElements:1},200)).toThrow();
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

it("CD-008 valida UUID v4 RFC, motivos, tamanho e projeções fechadas",async()=>{
  const target=crypto.randomUUID();
  const paths:[string,object][]=[
    [root+"/transfers",{version:1,fromTableId:id,toTableId:target,expectedFromLabel:"01",expectedToLabel:"12",reason:"Erro"}],
    ["/orders/items/"+id+"/cancellations",{orderId:id,orderVersion:1,itemVersion:0,quantity:1,reason:"Erro",deliveredException:false}],
    ["/cancellations/"+id+"/decision",{orderId:id,itemId:target,orderVersion:2,itemVersion:1,version:0,decision:"REJECT",decisionReason:"Erro"}],
  ];
  for(const [path,input] of paths){
    const body=JSON.stringify(input);
    for(const key of [id.replace("-41","-11"),id.replace("-a7","-07")]) expect((await request(path,body,key)).status).toBe(400);
    for(const bad of [" Erro","Erro ","x\\ny"]) expect((await request(path,body.replace("Erro",bad))).status).toBe(400);
    expect((await request(path,body.padEnd(131073))).status).toBe(413);
    expect((await request(path,body,id,"https://externo.test")).status).toBe(403);
    api.mockResolvedValueOnce(Response.json({code:"CANCELLATION_PENDING"},{status:409}));
    expect((await request(path,body.padEnd(131072))).status).toBe(409);
  }
  for(const query of ["bucket=X","bucket=PENDING&bucket=HISTORY","tenantId="+id])
    expect((await request("/cancellations?"+query)).status).toBe(400);
  api.mockResolvedValueOnce(Response.json({page:0,size:20,totalElements:1,items:[{reason:"privado"}]}));
  expect((await request("/cancellations")).status).toBe(503);
});

~~~~~~

## comanda-digital-frontend/tests/pizza.test.ts

~~~~~~ts
import { readFileSync } from "node:fs";
import { expect,it } from "vitest";
import { assemble,quote } from "../src/operations/pizza";
import { operationBody,operationQuery,operationResult } from "../src/operation-contracts";
import { validatedBody,validStoreBody,storeRoute } from "../src/store-contracts";

const cases=readFileSync("../comanda-digital-backend/src/test/resources/pizza.csv","utf8").trim().split(/\r?\n/);
it.each(cases)("centavos exatos %s",row=>{
  const [rule,flavors,extras,count,unit,total]=row.split(",");
  const value=quote(rule,flavors.split(" "),extras?extras.split(" "):[]);
  expect(value).toBe(unit);
  expect(BigInt(value.replace(".",""))*BigInt(count)).toBe(BigInt(total.replace(".","")));
});
const id=crypto.randomUUID(),other=crypto.randomUUID();
const choice={sizeId:id,flavorIds:[id,other],addonIds:[],expectedPricingRule:"AVERAGE_PRICE"};
it("revisa a regra mesmo em empate e bloqueia o novo limite",()=>{
  const product={productId:id,name:"Pizza",destination:"KITCHEN",sizes:[{sizeId:id,name:"M",maxFlavors:2}],
    flavors:[id,other].map(flavorId=>({flavorId,name:"A",prices:[{sizeId:id,price:"1.00"}]})),options:[]};
  expect(assemble(product,choice,1)?.pizza?.expectedPricingRule).toBe("AVERAGE_PRICE");
  product.sizes[0].maxFlavors=1;
  expect(assemble(product,choice,1)).toBeUndefined();
});
it("fecha a consulta de configuração e a seleção",async()=>{
  for(const query of ["","page=1","ids="+id+"&size=1","ids="+id+"&ids="+other])
    expect(operationQuery("pizzas",new URLSearchParams(query))).toBeNull();
  const batch=(pizza:object)=>operationBody("batches",{version:0,items:[{productId:id,quantity:999,expectedUnitPrice:"21999999999999.78",pizza}]});
  expect(batch(choice)).toBe(true);
  for(const extra of [{addonIds:["1-2-3-4-5"]},{flavorIds:[id,id.toUpperCase()]},{addonIds:[other],crustId:other},{fractions:[]}])
    expect(await validatedBody(new Request("http://localhost",{method:"POST",body:JSON.stringify({...choice,...extra})}),
      data=>batch(data as object))).toBeNull();
});
it("permite preço opcional no PUT e grade parcial tipada",()=>{
  const edit={version:0,categoryId:id,name:"Pizza",destination:"BAR"};
  expect(validStoreBody("products","PUT",edit)).toBe(true);
  expect(validStoreBody("products","PUT",{...edit,type:"SIMPLE",price:"1.00"})).toBe(false);
  expect(storeRoute("/store/products/"+id+"/flavors/"+other+"/status")?.methods).toEqual(["PATCH"]);
  expect(validStoreBody("flavors","PUT",{version:1,name:"A",prices:[{sizeId:id,unavailable:true}]})).toBe(true);
  expect(()=>validStoreBody("flavors","POST",{name:"A",prices:[{sizeId:id,price:"0.00"}]})).toThrow();
});
it("rejeita valores aninhados no KDS e em Prontos",()=>{
  const flavor={name:"A",fractionNumerator:1,fractionDenominator:1};
  const row={orderId:id,serviceType:"TABLE",tableLabel:"1",customerLabel:null,number:"123456789",batchId:id,itemId:id,
    validQuantity:1,cancelledQuantity:0,pendingCancellation:null,itemType:"PIZZA",productName:"Pizza",quantity:1,notes:null,sentAt:"2026",startedAt:null,readyAt:null,
    destination:"BAR",productionStatus:"PENDING",version:0,pizza:{sizeName:"G",flavors:[flavor],options:[]}};
  const data={items:[row],page:0,size:1,totalElements:1};
  for(const name of ["kitchen","ready-items"]) {
    expect(operationResult(name,data,200)).toEqual(data);
    expect(()=>operationResult(name,{...data,items:[{...row,pizza:{...row.pizza,flavors:[{...flavor,price:"1.00"}]}}]},200)).toThrow();
  }
});

~~~~~~

## comanda-digital-frontend/tests/workstation.test.tsx

~~~~~~tsx
// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { Workstation } from "../src/operations/workstation";
import { assemble } from "../src/operations/pizza";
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

it("libera o salão depois de 403 definitivo na verificação de pagamento",async()=>{
  sessionStorage.removeItem(draft);
  const key=crypto.randomUUID(),path="/orders/"+id+"/payments";
  const slot="cd4:"+id+":"+id+":intent:salao:payments:"+key;
  const body=JSON.stringify({version:1,shiftId:id,method:"PIX",receivedAmount:"1.00"});
  sessionStorage.setItem(slot,JSON.stringify({key,path,body}));
  const api=vi.fn(async(url:string)=>{
    if(url==="/api"+path) return Response.json({code:"FORBIDDEN"},{status:403});
    if(url.endsWith(id)) return Response.json({orderId:id,number:"123456789",tableLabel:"01",
      serviceType:"TABLE",status:"OPEN",subtotal:"0.00",version:1,items:[]});
    return page([]);
  });
  vi.stubGlobal("fetch",api);
  render(<Workstation area="salao" user={user}/>);
  fireEvent.click(await screen.findByText("Verificar pagamento"));
  await screen.findByText("Permissão alterada. Confira o pagamento com um responsável antes de cobrar novamente.");
  expect(api).toHaveBeenCalledWith("/api"+path,expect.objectContaining({body,method:"POST",
    headers:expect.objectContaining({"Idempotency-Key":key})}));
  expect(sessionStorage.getItem(slot)).toBeNull();
  expect(screen.queryByText("Verificar pagamento")).toBeNull();
  fireEvent.click(screen.getByText("Voltar"));
  fireEvent.click(screen.getByRole("button",{name:"Balcão"}));
  fireEvent.click(screen.getByText("Novo balcão"));
  expect(screen.getByRole("dialog",{name:"Novo balcão"})).toBeTruthy();
});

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
  expect(screen.getByText("Enviar pedido").matches(":disabled")).toBe(true);
  fireEvent.click(screen.getByText("Revisei a comanda"));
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
  expect(api.mock.calls.map(call=>(call as unknown[])[0])).toEqual(["/api/orders/tables?page=0","/api/orders/ready-items?size=1"]);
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

function pizzaDraft(){
  const flavorIds=[crypto.randomUUID(),crypto.randomUUID()];
  const product={productId:id,name:"Pizza",destination:"KITCHEN",sizes:[{sizeId:id,name:"M",maxFlavors:2}],
    flavors:flavorIds.map((flavorId,i)=>({flavorId,name:"Sabor "+i,prices:[{sizeId:id,price:"12.00"}]})),options:[]};
  const pizza=assemble(product,{sizeId:id,flavorIds,addonIds:[],expectedPricingRule:"HIGHEST_PRICE"},2,"Sem sal")!;
  sessionStorage.setItem(draft,JSON.stringify({version:0,lines:[pizza]}));
  return product;
}

it("reconfirma a regra no rascunho mesmo sem alteração do preço",async()=>{
  const product=pizzaDraft();
  const api=vi.fn(async()=>Response.json({pizzaPricingRule:"AVERAGE_PRICE",items:[product]}));
  vi.stubGlobal("fetch",api);
  const send=vi.fn();
  render(<Cart storage={draft} version={0} epoch={0} act={send} disabled={false} showMenu={false} changed={vi.fn()}/>);
  fireEvent.click(screen.getByText(/Ver carrinho/));
  const confirm=await screen.findByText("Confirmar novos preços");
  expect(screen.getByText("Enviar pedido").matches(":disabled")).toBe(true);
  fireEvent.click(confirm);
  expect(JSON.parse(sessionStorage.getItem(draft)!).lines[0].pizza.expectedPricingRule).toBe("AVERAGE_PRICE");
  fireEvent.click(screen.getByText("Enviar pedido"));
  expect(send.mock.calls[0][1].items[0]).toEqual({productId:id,quantity:2,notes:"Sem sal",expectedUnitPrice:"12.00",
    pizza:{sizeId:id,flavorIds:product.flavors.map(f=>f.flavorId),addonIds:[],expectedPricingRule:"AVERAGE_PRICE"}});
  expect(api).toHaveBeenCalledOnce();
});

it("bloqueia pizza restaurada com máximo menor e permite remover",async()=>{
  const product=pizzaDraft();
  product.sizes[0].maxFlavors=1;
  vi.stubGlobal("fetch",async()=>Response.json({pizzaPricingRule:"HIGHEST_PRICE",items:[product]}));
  render(<Cart storage={draft} version={0} epoch={0} act={vi.fn()} disabled={false} showMenu={false} changed={vi.fn()}/>);
  fireEvent.click(screen.getByText(/Ver carrinho/));
  await screen.findByText("Indisponível. Remova ou substitua.");
  expect(screen.getByText("Enviar pedido").matches(":disabled")).toBe(true);
  fireEvent.click(screen.getByText("Remover"));
  expect(sessionStorage.getItem(draft)).toBeNull();
});

it("preserva a intenção de pizza após falha sem reprecificar o envio incerto",async()=>{
  pizzaDraft();
  const pizza=JSON.parse(sessionStorage.getItem(draft)!).lines[0].pizza;
  const body=JSON.stringify({version:0,items:[{productId:id,pizza,quantity:2,expectedUnitPrice:"12.00"}]});
  const key=crypto.randomUUID();
  const api=vi.fn(async(url:string,init:RequestInit)=>{
    if(init.method==="POST") throw new Error();
    if(url.endsWith("/orders/"+id)) return Response.json({orderId:id,number:"123456789",tableLabel:"01",
      serviceType:"TABLE",status:"OPEN",subtotal:"0.00",version:0,items:[]});
    return page([]);
  });
  vi.stubGlobal("fetch",api);
  const slot="cd4:"+id+":"+id+":intent:salao:batches";
  sessionStorage.setItem(slot,JSON.stringify({key,path:"/orders/"+id+"/batches",body}));
  render(<Workstation area="salao" user={user}/>);
  fireEvent.click(await screen.findByText("Verificar envio"));
  await screen.findByText(/Resultado incerto/);
  expect(api.mock.calls.some(([url])=>url.includes("/orders/pizzas"))).toBe(false);
  expect(api.mock.calls.find(([,init])=>init.method==="POST")?.[1]).toMatchObject({body,headers:{"Idempotency-Key":key}});
  expect(sessionStorage.getItem(slot)).not.toBeNull();
});

it.each([
  ["transfers","Verificar transferência","/orders/"+id+"/transfers",
    {version:1,fromTableId:id,toTableId:crypto.randomUUID(),expectedFromLabel:"01",expectedToLabel:"12"}],
  ["request","Verificar solicitação","/orders/items/"+id+"/cancellations",
    {orderId:id,orderVersion:2,itemVersion:0,quantity:1,reason:"Erro",deliveredException:false}],
  ["decision","Verificar decisão","/cancellations/"+id+"/decision",
    {orderId:id,itemId:id,orderVersion:3,itemVersion:1,version:0,decision:"APPROVE"}],
] as const)("CD-008 recupera %s mesmo após a saída da lista",async(op,label,path,input)=>{
  sessionStorage.clear();
  const area=op==="decision"?"cancelamentos":"salao";
  const key=crypto.randomUUID(),body=JSON.stringify(input);
  const slot="cd4:"+id+":"+id+":intent:"+area+":"+op+":"+key;
  sessionStorage.setItem(slot,JSON.stringify({key,path,body}));
  const api=vi.fn(async(url:string,init:RequestInit)=>{
    if(init.method==="POST") return Response.json({}, {status:op==="decision"?200:201});
    if(url==="/api/orders/"+id) return Response.json({orderId:id,number:"123456789",tableLabel:"12",
      serviceType:"TABLE",status:"CLOSED",subtotal:"0.00",version:4,items:[]});
    return page([]);
  });
  vi.stubGlobal("fetch",api);
  render(<Workstation area={area} user={{...user,role:"MANAGER"}}/>);
  const verify=await screen.findByText(label);
  fireEvent.click(verify);
  fireEvent.click(verify);
  await screen.findByText("Ação confirmada");
  expect(api.mock.calls.filter(([url])=>url==="/api"+path)).toHaveLength(1);
  expect(api).toHaveBeenCalledWith("/api"+path,expect.objectContaining({body,method:"POST",
    headers:expect.objectContaining({"Idempotency-Key":key})}));
  expect(sessionStorage.getItem(slot)).toBeNull();
});

~~~~~~

## comanda-digital-frontend/tests/e2e/ordering.ts

~~~~~~ts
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
  const printBoth=async(title:string,adjusted=false)=>{
    console.log("CD-007 · impressão de "+title);
    for(const format of ["thermal-80mm","a4-doc"]) {
      await till.getByLabel("Formato de impressão").selectOption(format);
      await till.evaluate(()=>{
        window.print=()=>{
          const paper=document.querySelector(".paper")!.cloneNode(true);
          document.body.appendChild(paper);
        };
      });
      const button=till.getByRole("button",{name:"Imprimir "+title});
      await button.click();
      await expect(button).toBeFocused();
      await till.emulateMedia({media:"print"});
      const paper=till.locator(".paper."+format);
      await expect(paper).toBeVisible();
      await expect(paper).toContainText(title,{ignoreCase:true});
      if(adjusted){
        await expect(paper).toContainText("Cancelada 1");
        await expect(paper).toContainText("Aprovado");
        await expect(paper).not.toContainText("Motivo interno");
      }
      await expect(till.locator(".top")).toBeHidden();
      expect(await paper.evaluate(el=>el.scrollWidth<=el.clientWidth)).toBe(true);
      const pdf=await till.pdf({preferCSSPageSize:true,...(format==="thermal-80mm"?{width:"80mm",height:"250mm"}:{format:"A4"})});
      expect(pdf.byteLength).toBeGreaterThan(1000);
      await till.evaluate(()=>document.querySelector(".paper")!.remove());
      await till.emulateMedia({media:"screen"});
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
  execFileSync("docker",["compose","restart","api"],{stdio:"ignore"});
  await expect(kitchen.locator(".sync")).not.toHaveText(/Conectado/);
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

~~~~~~

## comanda-digital-frontend/tests/e2e/session.spec.ts

~~~~~~ts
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

~~~~~~

## comanda-digital-frontend/tests/e2e/store.ts

~~~~~~ts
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
  for(const [collection,data] of Object.entries({sizes:{name:"M",maxFlavors:2},flavors:{name:"A",prices:[]},options:{name:"B",prices:[]}})){
    const root="products/"+randomUUID()+"/"+collection, path=root+"/"+randomUUID();
    requests.push(["GET",root],["GET",path],["POST",root,collection==="options"?{...data,kind:"ADDON"}:data],
      ["PUT",path,{...data,version:0}],["PATCH",path+"/status",{version:0,active:false}]);
  }
  expect(requests).toHaveLength(37);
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
  await button("Cadastrar produto").click();
  await dialog.getByLabel("Nome").fill("ZZ Pizza especial");
  await dialog.getByLabel("Categoria").selectOption({label:"Bebidas"});
  await dialog.getByLabel("Tipo").selectOption("PIZZA");
  await expect(dialog.getByLabel("Preço (R$)")).toHaveCount(0);
  await save();
  await button("Configurar pizza").click();
  await button("Cadastrar tamanho").click();
  const editor=page.locator("dialog[open] dialog[open]");
  await editor.getByLabel("Nome").fill("Família");
  await editor.getByLabel("Máximo de sabores").selectOption("4");
  await editor.getByRole("button",{name:"Salvar"}).click();
  await expect(editor).toHaveCount(0);
  await button("Sabores").click();
  await button("Cadastrar sabor").click();
  await editor.getByLabel("Nome").fill("Marguerita");
  await editor.getByLabel("Preço · Família").fill("42,5");
  await fits(page);
  await editor.getByRole("button",{name:"Salvar"}).click();
  await expect(editor).toHaveCount(0);
  await expect(dialog.getByText("Disponível para venda")).toBeVisible();
  await button("Bordas e adicionais").click();
  await button("Cadastrar opção").click();
  await editor.getByLabel("Nome").fill("Orégano");
  await editor.getByLabel("Tipo").selectOption("ADDON");
  await editor.getByLabel("Preço · Família").fill("0");
  await editor.getByRole("button",{name:"Salvar"}).click();
  await expect(editor).toHaveCount(0);
  await expect(dialog.getByText("Orégano")).toBeVisible();
  await fits(page);
  await page.keyboard.press("Escape");
  await expect(dialog).toHaveCount(0);
  await page.getByRole("row").filter({hasText:"ZZ Pizza especial"}).getByRole("button",{name:"Desativar"}).click();
  await button("Confirmar").click();
  await expect(dialog).toHaveCount(0);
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

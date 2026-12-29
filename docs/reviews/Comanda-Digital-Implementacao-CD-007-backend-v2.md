# Revisão externa do CD-007 · backend · v2 · 29/12/2026

Verifique especialmente as ressalvas da v1 e as provas adicionadas no patch. Revise em pt-BR a implementação do CD-007 como líder técnico. Avalie os critérios 01 a 14 aplicáveis à camada e a aderência aos cinco ajustes aprovados. Distinga falha reproduzível, lacuna de prova e decisão de produto.

Examine V6, preservação de V4/V5, locks e FKs, isolamento por unidade, autorização antes do hash, valores finitos, cálculo, auditoria, conferência e SSE após commit.

Decisões fechadas incluem réplica única online, turno obrigatório para nova parcela, serviço congelado no primeiro pagamento, troco só em dinheiro e conferência imutável. Respeite os limites do slice. Permanecem abertos equipamentos reais, retenção de chaves e volume que justificaria materializar saldos.

Responda com achados por gravidade, indicando arquivo e trecho, cenário, impacto, recomendação e teste de regressão. Informe cobertura e dúvidas pendentes. Conclua com parecer de aprovação, aprovação com ressalvas ou bloqueio.

---

## Inventário SHA-256 dos textos em UTF-8 com finais de linha LF

- AGENTS.md — 53ce3247375ea821f3e49c4d92d15b85a7b4b579fcde67addcb8b6de85913b54
- README.md — 8f84cc9dba8626387a76c870b878595724349db1eeb25c1b8506119828f00747
- .github/workflows/ci.yml — 30d1a78385371793fbfa07cc9b0f95befcf331e1da5aa6ba863efb9017a34eb6
- docs/slices/CD-007.md — 7ab588b8725a003e9f12ef7216a9068aeabdd2e607cbb107369018a0a06f6013
- docs/ARCHITECTURE.md — 5719febc00412176a3fe2746fb45cd4f6fbd31dd53230e16ab40a24a6559bea5
- docs/DOMAIN_AND_RULES.md — 9b0e1604703d7ae640b2450dddcde16576741e05789ae292b3165658c700aee1
- docs/SLICES.md — fc5f11d3c5eb2ca60b5d7997b72b8b891c6477489c814230c97e01edb18ed156
- comanda-digital-backend/pom.xml — 40f158d1124b8baec287967e4ccfb199b8d853ba7c679397558b38356c9d8185
- comanda-digital-backend/src/main/java/br/com/comanda/billing/Balances.java — 55b737b76b7352af2b3f5f8c9b7b9be5129a5e2f979d07802ed0d9864a2a6308
- comanda-digital-backend/src/main/java/br/com/comanda/billing/Payments.java — b53d574d9ab92896fb78a97a026cfef9f76e1e342b6b61ccc5dc7e28ba4d348b
- comanda-digital-backend/src/main/java/br/com/comanda/billing/Register.java — 52c46cd362c8135c5cbf9295a1c25e352dabd76bbc55b0f14aa23bdbe057fb05
- comanda-digital-backend/src/main/java/br/com/comanda/billing/Settlement.java — fe1d10e36d02b22bfad5150745d27d6b09dedc68441c9f8de230c8ea2e1434e1
- comanda-digital-backend/src/main/java/br/com/comanda/identity/Security.java — 1141f404886702f2774dce9014cb1e2500fbf3cdbc8d87cb4d6e5b2215071d07
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/Batches.java — a242bc273997786076174e1ae45f976a1719b429758d4fbe7efc68e6efdec241
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/Commands.java — 439302b3e35079382371a11c5b43a72df95fbfa1b9d35fc4309b1c0b04f6e3cd
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/Items.java — e71c6c05a23316d66f3c9f6b4014af0ce2aef7c3c23c08ab43baab8c366f6803
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/OrderController.java — 51b78e41374cac59508bcccef2998e8c2ed092a8f8e6230d615524e7d4a301ca
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/OrderViews.java — 82ccdb246c6e9cacb133d24528ac232a3d3841d63960ee6f9a1538b070a5e533
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/Orders.java — aaa2637d0b16400f37d1424612108d0214c49c0b8b528821de1e712fbbf6de42
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/Tables.java — befc90f0cd6fbc6663c01488dd0bf46121c6d348bb7a75656ac92d122a3d29d1
- comanda-digital-backend/src/main/java/br/com/comanda/shared/Idempotency.java — 653efe7d3b17eb28a27b09a1a72e0dd639ef6c6be5c77361ad581062171fc888
- comanda-digital-backend/src/main/java/br/com/comanda/shared/Signal.java — 8cea416a80628615c771484d8c34b6c88331794c9a879ed60ab2cce251a9c4ba
- comanda-digital-backend/src/main/java/br/com/comanda/shared/StrictJson.java — d9d7c7dabe44815a3c3e910f8bcf22764d5e200990d4991d6dfd20dcd55a3175
- comanda-digital-backend/src/main/java/br/com/comanda/tenant/Settings.java — 1072dfeedde303387163ff23412f51ee06ac6d84aee008b35173f26aaa9b2313
- comanda-digital-backend/src/main/java/br/com/comanda/tenant/StoreCommands.java — b4e183bf7dddac5c8fa12c5ea7c4490e2ddf637092a96ab83beb2d997ec7ad39
- comanda-digital-backend/src/main/resources/db/migration/V4__ordering_and_basic_checkout.sql — 0e24eb1455e31c800754341d94326f6504a0e3b13fc2ca749e335d7cc5b6a728
- comanda-digital-backend/src/main/resources/db/migration/V5__pizza_catalog_and_snapshots.sql — 129d2ebbdf00ed289d2d80eff237e0b61db568da7d63cc20237a33a2aac0bbbd
- comanda-digital-backend/src/main/resources/db/migration/V6__cash_register_and_settlement.sql — 011ad33fa881329b82c7b60541cef5d5d153246659fc728fc7df531fdfca8a31
- comanda-digital-backend/src/test/java/br/com/comanda/billing/PaymentPolicyTest.java — f35d48c81f940495af1a6c03756fda51f3179370e6f62828aea1bd4de1a8fcbd
- comanda-digital-backend/src/test/java/br/com/comanda/billing/SettlementTest.java — 732d58bc2da96d7532a51154098984226138718c27507dfae2e6f6da37408e46
- comanda-digital-backend/src/test/java/br/com/comanda/identity/AdministrationTest.java — 37052d13a5c373f84eed8d647ff9e62afb2207c8b44302c219b06f18c4d3f38f
- comanda-digital-backend/src/test/java/br/com/comanda/identity/EventTest.java — ed6291aa16a519551c92fb42c197e814b9ca2179e27059cb79b6c74cddfa81da
- comanda-digital-backend/src/test/java/br/com/comanda/identity/OrderingFixture.java — e038029d1dbb56336431ffe47449c1681c9befe0743d2a37464c4fc535c742c7
- comanda-digital-backend/src/test/java/br/com/comanda/identity/OrderingTest.java — 43c3bebd7e72d7df434f54712bcf0cc18c6fdccbcaf99a5a5d43c3e1dbb6bfee
- comanda-digital-backend/src/test/java/br/com/comanda/identity/RegisterTest.java — 8edad0b85abbb8de3ff6222e09ff8f8873ef7a016440381515cd0833134613f9
- comanda-digital-backend/src/test/java/br/com/comanda/identity/SessionTest.java — 17f979c877bbf7e769707406f13dc44932cfc62da4af597088832ca183fc8a7a
- comanda-digital-backend/src/test/java/br/com/comanda/identity/StoreFixture.java — 4524c0b981f08e939e9cf2914d774c7300098d9ba868e10ed7e316bdd39ab6a9
- comanda-digital-backend/src/test/java/br/com/comanda/ordering/BatchesTest.java — ba585209c516087ccd4713e1b098c998f5a85253f4e2d4260041408e166ddc5c
- comanda-digital-backend/src/test/java/br/com/comanda/ordering/PizzaPricingTest.java — 5565b6168d14d7b28fa1ab86028332420a75eb9a68ae9f07e74d6ba98295b1a5
- comanda-digital-backend/src/test/java/br/com/comanda/ordering/ProductionTest.java — e39851c5f1ed333e73ff19b38eb17e496fb8584468ff9e23e95ab1503f74300c

## AGENTS.md

~~~~~~md
# Comanda Digital

Sistema web para atendimento em restaurantes. Cada unidade é um tenant. Para decisões vigentes, consulte [arquitetura](docs/ARCHITECTURE.md), [domínio](docs/DOMAIN_AND_RULES.md) e [roadmap](docs/SLICES.md).

## Revisão externa

- Em cada entrega para revisão de arquitetura, especificação, implementação ou análise técnica, gerar um Markdown consolidado em `docs/reviews/` e fornecer o link direto no chat. Usar nome descritivo com o slice ou tema e distinguir novas versões.
- Abrir o arquivo com um prompt em pt-BR pronto para a outra IA. Indicar objetivo, escopo, decisões fechadas, questões em aberto e formato da resposta. Solicitar achados por gravidade, evidências, impacto, recomendações e parecer.
- Separar o prompt do material com uma linha horizontal. Preservar o texto original dos documentos incluídos e verificar a integridade. Não incluir outros pacotes de revisão na consolidação. Os arquivos em `docs/reviews/` representam o material da data da entrega.

## Limites de trabalho

- Implementação autorizada apenas para a [especificação CD-007](docs/slices/CD-007.md). Não criar ADRs ou specs futuras nesta etapa.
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

Os resultados abaixo dos slices anteriores descrevem as versões da época. As regras de pagamento vigentes estão no CD-007.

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

O Flyway aplica as migrations até a V6 na partida. A V6 cria os turnos e preserva a quitação anterior. A V5 adiciona o catálogo de pizzas e preserva os itens anteriores como SIMPLE. A V4 adiciona comandas, lotes, itens, pagamentos e reservas de idempotência sem criar consumo retroativo. Em bases V1 o nome cadastral é preservado, o de exibição recebe o nome sem espaços nas pontas e o slug recebe `unit-<uuid>`. O fuso inicial é `America/Sao_Paulo`. Os horários de criação e edição refletem a migração, pois os originais são desconhecidos. Confira os fusos antes da operação. A V3 inicia a revisão de cadastro das contas em zero e preserva os dados da V2, inclusive a versão de autenticação. Não há criação retroativa de proprietários ou eventos.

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
name: CD-007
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

## docs/slices/CD-007.md

~~~~~~md
# CD-007 — Caixa, turno, pagamentos e impressão

**v2 aprovada para implementação · 29/12/2026.** Valem [arquitetura](../ARCHITECTURE.md), [domínio](../DOMAIN_AND_RULES.md), [roadmap](../SLICES.md), [Design System](../DESIGN_SYSTEM.md) e [CD-003](CD-003.md) a [CD-006](CD-006.md). Substituem-se as restrições da demonstração de pagamento único, integral, sem turno, serviço ou troco e a proibição incondicional de recebimento pelo garçom.

**Jornada de referência.** Abrir com R$ 100,00. Na mesa 01, os cafés e pizzas do CD-006 somam R$ 156,00. Com serviço de 10%, o total é R$ 171,60. Enquanto a pizza está em preparo, o garçom autorizado recebe R$ 60,00 em Pix. A mesa fica “Fechando”. Após o preparo, o caixa recebe R$ 120,00 em dinheiro, aplica R$ 111,60 e devolve R$ 8,40. A mesa fica livre. Com suprimento de R$ 20,00 e sangria de R$ 50,00, espera-se R$ 181,60 em dinheiro. Contar R$ 180,00 registra falta de R$ 1,60. Pix contado de R$ 60,00 e os dois cartões zerados fecham sem diferença.

## Responsabilidades

| Fronteira | Responsabilidade |
| --- | --- |
| identity e tenant | Estabilizar unidade, ator, sessão e preferências. Somente OWNER altera configurações. Oferecer leituras restritas na transação chamadora |
| billing | Coordenar turno, movimentos, conferência, projeção financeira e recebimento manual. Isolar funções puras de taxa, saldo, troco, data operacional e conferência |
| ordering | Travar mesa, comanda e itens, projetar consumo congelado, persistir a decisão de serviço e transicionar a raiz sob coordenação de billing. Manter número, autoria e revisões |
| catalog e kitchen | Preservar composição histórica e fluxo de produção. Nenhuma reprecificação, entrega automática ou dependência de caixa para avançar preparo |
| audit e shared | Auditar na transação. Reutilizar reserva, erros, validação e distribuição de sinais. Política de negócio permanece no módulo responsável |
| Next.js e BFF | Proteger páginas e contratos, compartilhar formulário de recebimento, simular divisão por função pura, reconciliar projeções e imprimir pelo navegador |

Usar serviços dos módulos na mesma transação local. Substituir o acesso direto de `Payments.confirm` a `orders.db()` por operações de ordering para consumo e transição e acesso próprio de billing para pagamentos. Sem saldo materializado, fila duplicada ou dependência de reporting.

## Persistência e transição

Planejar `V6__cash_register_and_settlement.sql` transacional em PostgreSQL 17, com réplica parada e Hibernate em `validate`. Manter V1–V5 imutáveis. Nomear constraints novas. Medir espaço, bloqueios e tempo dos índices e validações em cópia populada. Conferir backup restaurável antes da troca. Falha de migração reverte a transação. Após novas parcelas, a aplicação antiga é incompatível com o banco. Não voltar apenas o binário.

Toda tabela nova tem `tenant_id uuid NOT NULL` FK para tenant. Raízes e movimentos têm `id uuid` PK de servidor e UNIQUE (tenant_id, id). Toda referência local usa FK (tenant_id, coluna) → (tenant_id, id), inclusive autores para user_account. Sem cascata, DELETE físico ou TRUNCATE. Campos obrigatórios salvo indicação explícita, instantes timestamptz, datas date, enums textuais fechados por CHECK. Na V6 usar BETWEEN com limites finitos explícitos para cada coluna monetária contra NaN e infinitos. Validar também difference_amount antes da persistência com 409 ORDER_LIMIT_EXCEEDED em excesso. Seja M = 999999999999999999.99, teto de numeric(20,2).

### Turno e conferência

- **cash_register_shift** guarda status OPEN ou CLOSED, opened_by, opened_at, opening_float numeric(20,2) entre zero e M, operational_date, closed_by e closed_at anuláveis e version bigint não negativa. Inserir OPEN com versão 0 e ambos os campos de fechamento nulos. CLOSED exige ambos presentes e closed_at ≥ opened_at. Índice único parcial `uq_open_shift` em (tenant_id) WHERE status = 'OPEN'. Trigger por linha permite apenas INSERT inicial e UPDATE de OPEN para CLOSED com preenchimento do par, versão +1 e demais campos intactos. Bloquear UPDATE de CLOSED, DELETE e TRUNCATE. A versão protege somente a transição de fechamento.
- **cash_register_movement** guarda shift_id, type DEPOSIT ou WITHDRAWAL, amount numeric(20,2) entre 0.01 e M, reason varchar(250) preenchido, created_by, occurred_at e operational_date. Preservar motivo e autor mesmo que a conta seja desativada.
- **shift_reconciliation** tem PK (tenant_id, shift_id, method), method em CASH, PIX, CREDIT_CARD, DEBIT_CARD. expected_amount e difference_amount assinados, counted_amount ≥ 0. Para contagens usar numeric(30,2) e para esperado e diferença numeric(31,2), com CHECK de diferença igual a contado menos esperado. Somar com precisão arbitrária, validar faixa antes de persistir. Esses campos acomodam somas superiores a M. Conferir também escala e limites antes da conversão SQL.
- Movimentos e conferências recebem trigger `BEFORE UPDATE OR DELETE OR TRUNCATE FOR EACH STATEMENT`, inclusive sem linhas atingidas. Para INSERT nessas tabelas e em payment, exigir turno local OPEN por guarda no banco que relê o pai no modo do comando (SHARE para pagamento, UPDATE nos demais), já adquirido pelo serviço. Nunca promover lock. Para conferência inserir as quatro linhas **antes** da transição. Uma verificação diferida ao commit para turnos alterados e conferências inseridas exige zero linhas em OPEN e quatro em CLOSED. PK e domínio garantem cobertura dos meios. Não travar novamente outros turnos nessa verificação. O serviço responde pelos cálculos e pela autorização.

### Comanda, pagamento e legado

1. Antes da mudança, verificar por tenant e comanda a correspondência entre CLOSED e um pagamento CONFIRMED integral da V4/V5 pelo subtotal de snapshots. Conferir ausência em OPEN, CLOSING e CANCELLED. Havendo inconsistência, interromper com diagnóstico restrito e investigar. Não inferir correções.
2. Em customer_order acrescentar `service_fee_applied boolean`, `service_fee_percentage_snapshot numeric(5,2)` e `service_fee_amount_snapshot numeric(20,2)`. CHECK com presença explícita dos três ou ausência dos três. Quando presentes exigir CLOSING ou CLOSED, percentual 0.00–100.00, valor 0.00–M e zero quando dispensada. Trigger com comparação nula segura impede alterar ou limpar o trio congelado e voltar a OPEN ou cancelar após recebimento. Proteger também as encerradas antigas contra preenchimento posterior. Na primeira parcela nova preencher o trio na mesma transação do pagamento, inclusive quando o serviço for dispensado ou zero. Antes dela, inclusive após solicitar conta, tudo nulo.
3. Em payment remover **somente** `uq_payment_single_order`, `ck_payment_v4_exact_amount` e `ck_payment_v4_zero_change`, retirando o tratamento obsoleto da unicidade em Commands. Preservar `freeze_payment`, valores numeric(20,2), received_amount de 0.01 a M, status CONFIRMED, métodos, autores e FKs anteriores. Acrescentar `shift_id uuid` com FK composta e `operational_date date`, ambos sem default. Aplicar separadamente `CHECK (shift_id IS NOT NULL) NOT VALID` e `CHECK (operational_date IS NOT NULL) NOT VALID`. Exigir ainda nulidade conjunta, applied_amount > 0, change_amount ≥ 0, applied_amount = received_amount − change_amount e (method = 'CASH' OR change_amount = 0). Restringir explicitamente ambos os valores a M.
4. **Exceção histórica identificável.** NOT VALID dispensa a varredura inicial desses dois CHECKs, mas exige cumprimento em cada nova linha. Não executar VALIDATE nesses CHECKs enquanto houver legado. Não atualizar pagamentos, inventar turno, data, percentual ou decisão do operador. Conservar o trio nulo nas CLOSED antigas. Reconhecer legado apenas pelo pagamento confirmado sem turno e sem data. No detalhe histórico, taxa efetiva zero pela regra anterior, escolha e percentual desconhecidos. Incluir no pago da comanda e excluir de toda conferência de turno. Não confundir com uma comanda ainda sem pagamento. Preservar auditoria, reservas, instantes, autores, snapshots e revisões.
5. Para novas escritas o serviço, sob lock da raiz, garante correspondência entre trio e primeira parcela, soma aplicada limitada ao total e quitação única. Uma FK isolada não garante isso. Impedir gravação fora desse fluxo pela aplicação. Não retirar a proteção de histórico durante a migração. Testar também as invariantes que dependem do serviço.

## Regras de cálculo e estado

**Dia operacional.** Usar um único instante persistido por fato (opened_at, occurred_at ou confirmed_at), obtido no servidor com clock_timestamp() após esperas e validações, usando GREATEST(clock_timestamp(), shift.opened_at) para movimento, pagamento e encerramento do turno e GREATEST(clock_timestamp(), order.opened_at, confirmed_at) no fechamento da comanda antes de derivar datas. Com tenant.timezone e tenant_settings.business_day_start estabilizados, converter o instante para data e hora locais. Se a hora for estritamente anterior ao corte, subtrair um dia civil da data local. Não subtrair 24 horas do instante. Em 01/01 às 04:59 com corte 05:00, atribuir 31/12. Às 05:00 atribuir 01/01. Partir do instante inclusive em horas repetidas. Congelar cada data independentemente. Mudanças de corte ou fuso só atingem fatos futuros. Fechar pelo shift_id inteiro, mesmo cruzando o corte.

**Recebimento.** Usar BigDecimal sem ponto flutuante e centavos BigInt na interface. Somar total_price_snapshot uma vez por linha de todos os lotes, incluindo SIMPLE e PIZZA. A quantidade já compõe a linha. Proibir comanda vazia, estado final e saldo não positivo.

1. Na primeira parcela, inclusive saindo de OPEN, comparar expectedServiceFeePercentage com o percentual atual sob lock, mesmo se a escolha for “Sem serviço” ou o arredondamento coincidir. Divergência gera 409 SERVICE_FEE_CHANGED. Se aplicado, calcular subtotal × percentual ÷ 100, arredondando uma única vez com HALF_UP em duas casas. R$ 0,05 a 10% gera R$ 0,01. Se dispensado, guardar o percentual vigente e valor zero. Falha do comando não congela nada.
2. Total = subtotal + serviço. Preservar o teto M do subtotal do CD-006. O total e o saldo calculados podem chegar a 2M, portanto admitir 19 dígitos inteiros nas projeções de total, pago e saldo. Cada recebimento continua limitado a M. Para 2M são necessárias pelo menos duas parcelas. Jamais truncar ou reduzir a taxa para caber.
3. Pago = soma de applied_amount CONFIRMED da comanda em **todos** os turnos, zero no conjunto vazio. Saldo anterior = total − pago. Exigir recebido positivo. Em CASH aplicar o menor entre recebido e saldo anterior e devolver a diferença como troco. Em Pix e cartões aplicar exatamente o recebido, rejeitando excesso com 409 AMOUNT_EXCEEDED. Saldo posterior = saldo anterior − aplicado. Uma requisição confirma um meio. Misturar meios exige confirmações independentes, com nova leitura e chave por parcela. Uma falha posterior preserva as anteriores.
4. Saldo posterior positivo leva OPEN ou CLOSING a CLOSING. Incrementar a revisão **uma vez por pagamento**, mesmo sem mudança de estado. Não aceitar novo lote, reabertura ou cancelamento após qualquer pagamento. Solicitar conta e reabrir sem pagamento continuam como no CD-004. Saldo zero leva a CLOSED no mesmo commit, com closed_by do recebedor, instante não anterior à confirmação e liberação imediata da mesa. Transição direta a partir de OPEN passa logicamente por CLOSING sem revisão extra ou solicitação fictícia.
5. Nas parcelas seguintes usar apenas o trio congelado, mesmo se o percentual da loja mudar. Proibir reenviar a escolha ou expectativa. O operador não pode renegociar a taxa.

| Atendimento | Parcial | Quitação |
| --- | --- | --- |
| TABLE | Permitir inclusive PENDING e IN_PROGRESS, sem travar itens e sem exceção | Estabilizar itens. READY e DELIVERED permitem fechar. Com PENDING ou IN_PROGRESS exigir exceção explícita e motivada de OWNER ou MANAGER no próprio comando |
| COUNTER | Permitir em qualquer estágio | Permitir antes de preparar ou retirar, sem exceção |

Uma exceção desnecessária, inclusive se o último item ficou pronto durante a espera, invalida a intenção. Nunca converter quitação bloqueada em parcial automática. Preservar fila, Prontos, autores e revisões dos itens após pagamento.

**Divisão informativa.** Dividir o saldo restante da projeção escolhida, incluindo serviço simulado antes do primeiro pagamento. Indicar a base e recalcular após cada parcela. Para B centavos e N inteiro ≥ 1, q = piso(B/N), r = B mod N. As primeiras r pessoas recebem q+1 centavos e as demais q. R$ 100,00 por três resulta em R$ 33,34 + R$ 33,33 + R$ 33,33. Para R$ 0,02 por três, a última cota é zero e não gera pagamento. Exibir grupos por intervalo de pessoas para N grande, com no máximo dois grupos, sem alocar N objetos. Validar N como inteiro decimal positivo por string e BigInt. Sem rateio persistido, marcação de pessoa paga ou alteração de estado.

**Conferência.** Por tenant e turno, agregar separadamente pagamentos confirmados por meio e movimentos por tipo. Ausência vale zero. Dinheiro esperado = fundo + soma aplicada em CASH + suprimentos − sangrias. Nos outros meios, esperado = soma aplicada no meio. Nunca subtrair troco outra vez. Diferença = contado − esperado, com sobra positiva e falta negativa. Permitir diferença e destacar esperado negativo, sem criar limite de sangria implícito. Exigir quatro contagens explícitas inclusive zeros. Fechar mesmo com comandas ativas. Outra parcela só entra em novo turno aberto, sem transportar saldo de gaveta ou reatribuir recebimentos.

## Contratos Spring e BFF

Usar os caminhos Spring abaixo com prefixo `/api` no navegador. G = OWNER e MANAGER, C = G e CASHIER, S = G e WAITER. ADMIN e KITCHEN recebem 403 em todos os pares financeiros. Manter páginas e destinos do CD-004, com verificação antes do streaming e na página. WAITER continua restrito a /salao, sem acesso à gestão ou ao caixa. Qualquer C da unidade pode operar o turno, inclusive se outro operador o abriu.

### Projeções fechadas

Todos os campos abaixo são obrigatórios salvo indicação de omissão. Para entradas aplicar os limites da persistência, inclusive openingFloat de 0.00 a M, amount e receivedAmount novos de 0.01 a M e contagens não negativas. IDs de recursos e autores são UUIDs. Instantes UTC ISO 8601 e datas YYYY-MM-DD. Versões inteiras de 0 a 9007199254740991. Dinheiro e percentuais em strings decimais canônicas, ponto e duas casas, sem espaços, expoente ou zeros redundantes. Sinal menos apenas para esperado ou diferença negativos, sem zero negativo. Contagens até 28 dígitos inteiros, esperados e diferenças até 29. Motivos de 1–250 pontos de código sem controles, espaços externos ou só espaços.

| Nome local | Campos JSON exatos |
| --- | --- |
| Shift | shiftId, status, openedBy, openedAt, openingFloat, operationalDate, closedBy, closedAt, version. Par final nulo em OPEN |
| Movement | movementId, shiftId, type, amount, reason, createdBy, occurredAt, operationalDate |
| Totals | paymentCount, movementCount, depositAmount, withdrawalAmount, cashAppliedAmount, expectedAmounts. Contadores inteiros não negativos seguros, somas brutas decimais não negativas de até 29 dígitos inteiros |
| Amounts | Objeto de quatro chaves exatas CASH, PIX, CREDIT_CARD, DEBIT_CARD com strings monetárias. No BFF e Spring separar ExpectedAmounts (29 dígitos inteiros, negativo apenas CASH, vedado -0.00) e CountedAmounts (28 dígitos inteiros, todos não negativos) |
| Report | shift, totals, reconciliation. Shift e Totals acima. reconciliation é [] em OPEN e contém em CLOSED quatro objetos com method, expectedAmount, countedAmount, differenceAmount na ordem de Amounts |
| Payment | paymentId, shiftId, operationalDate, receivedBy, confirmedAt, paymentStatus (CONFIRMED), method, receivedAmount, appliedAmount, changeAmount. Somente no histórico pré-V6 shiftId e operationalDate são nulos |
| Balance | subtotal, serviceFeeApplied, serviceFeePercentage, serviceFeeAmount, total, paidAmount, remainingBalance |
| Receipt | orderId, number, status, version da comanda, mais todos os campos de Payment e Balance no mesmo nível, imediatamente após a parcela |

Em Report fechado usar os quatro esperados, contados e diferenças persistidos. Para decompor o dinheiro e mostrar contagens usar exclusivamente os lançamentos imutáveis daquele turno. Não recalcular com parâmetros atuais. A identificação visual da loja vem da sessão atual. A imutabilidade cobre os fatos financeiros, sem congelar a marca.

### Leituras GET, sem query, sucesso 200

| Caminho | Grupo | Resposta |
| --- | --- | --- |
| `/cash-register/shifts/current` | C | Objeto com shift (Shift ou null) e lastClosedShiftId (UUID ou null, último por closed_at e id decrescentes). Permite reabrir a última conferência após recarga |
| `/cash-register/shifts/{shiftId}` | C | Report do turno local, prévia em OPEN e conferência definitiva em CLOSED |
| `/orders/{orderId}` | S ou C | Detalhe completo CD-004/CD-006 inclusive finais, acrescido de Balance sem repetir subtotal, payments, activeShiftId e canReceive |

No detalhe manter orderId, number de nove dígitos, serviceType, tableLabel, customerLabel, status, version, openedAt, subtotal e items com a projeção de consumo e ordenação originais. payments inclui todos os Payment por confirmedAt e paymentId crescentes, inclusive após fechamento. Não inferir sequência financeira pela ordem de UUID em empates. activeShiftId é o UUID vigente ou null, sempre null para WAITER com allowWaiterCloseOrder=false. canReceive indica perfil autorizado pela preferência atual, turno aberto, comanda ativa e saldo positivo. A possibilidade de **quitar** depende ainda de preparo. WAITER lê a pré-conta mesmo com preferência desligada, sem fundo, movimentos, contagens ou acesso aos endpoints de turno. Não alterar GET /orders paginado nem enviar histórico por cartão. Identificar o valor da lista como “Subtotal”.

| Situação do detalhe | serviceFeeApplied | serviceFeePercentage | serviceFeeAmount e total |
| --- | --- | --- | --- |
| CANCELLED | null | null | 0.00 e 0.00 |
| Ativa sem pagamento | null | Vigente | 0.00 e subtotal. Antes da escolha mostrar “Serviço a definir”. Simular localmente com percentual retornado, sem escrever |
| Com parcela V6 | Booleano congelado | Congelado | Valor congelado e subtotal mais esse valor |
| Quitada pré-V6 | null | null | 0.00 e subtotal. Identificar “Pagamento anterior ao controle de turnos” |

Aplicar a mesma fórmula de saldo em todos os casos. Não simular serviço em estado final. Em Receipt sempre devolver o trio definido. O histórico de pagamentos pertence ao consumo, nunca aos DTOs de produção.

### Comandos POST, sem query

| Caminho | Grupo e operação | Corpo exato | Sucesso |
| --- | --- | --- | --- |
| `/cash-register/shifts` | C · OPEN_SHIFT | openingFloat | 201 Shift |
| `/cash-register/shifts/{shiftId}/movements` | C · REGISTER_MOVEMENT | type, amount, reason | 201 Movement |
| `/cash-register/shifts/{shiftId}/close` | C · CLOSE_SHIFT | version, expectedTotals (Totals da prévia), countedAmounts (Amounts) | 200 Report fechado |
| `/orders/{orderId}/payments` | C ou WAITER autorizado · CONFIRM_PAYMENT | version da comanda, shiftId, method, receivedAmount e extensões abaixo | 201 Receipt |

- **Primeira parcela** exige o par applyServiceFee booleano e expectedServiceFeePercentage entre 0.00 e 100.00. Parcelas posteriores omitem ambos. Par incompleto é 400. Com revisão atual, ausência na primeira ou presença após congelamento dá 409 SERVICE_FEE_DECISION_REQUIRED ou SERVICE_FEE_FROZEN, respectivamente. Uma revisão antiga tem precedência sobre esses dois erros. Sem valor de taxa autoritativo na entrada.
- **Exceção** aceita somente o par overridePendingProduction literalmente true e overrideReason válido, ou ausência dos dois. Forma inválida dá 400. Par válido de CASHIER ou WAITER dá 403 inclusive em replay, antes da reserva. G recebe 409 OVERRIDE_NOT_APPLICABLE em parcial, balcão ou sem pendência. Em quitação de mesa pendente sem exceção válida, 409 PRODUCTION_PENDING quando o par estiver ausente.
- Exigir shiftId explícito no pagamento novo para não deslocar uma intenção ao turno sucessor. UUID inexistente ou externo em rota ou corpo resulta em 404 NOT_FOUND indistinguível para intenção nova autorizada. Turno indicado encerrado dá 409 SHIFT_CLOSED inclusive se outro já abriu. Sem turno ativo, a leitura retorna null e a UI bloqueia o envio. Usar SHIFT_CLOSED como conflito único para turno local encerrado, mesmo sem sucessor. O formato anterior sem shiftId tem tratamento exclusivo abaixo.
- Em CLOSE_SHIFT priorizar 409 SHIFT_CLOSED em CLOSED e 409 STALE_VERSION com versão errada em OPEN. No fechamento comparar a versão e **todos** os campos de expectedTotals com a nova agregação após a espera. Mudança de valor ou contagem dá 409 RECONCILIATION_CHANGED. Manter contagens digitadas para revisão explícita. Só o servidor calcula o esperado persistido. Os contadores detectam até suprimento e sangria que se compensam. Uma movimentação não depende da revisão de outra, mas exige turno OPEN.
- **Compatibilidade de replay.** Reconhecer o corpo exato V4/V5 (version, method, receivedAmount e par de exceção opcional) apenas para procurar resultado existente de CONFIRM_PAYMENT, sob RBAC original e atual de C e privilégio de exceção. Manter a validação lexical antiga inclusive para 0.00, que nunca foi confirmado. Mesmo hash legado devolve 201 original com orderId, number, status, version, paymentId, paymentStatus, method, receivedAmount, appliedAmount, changeAmount, confirmedAt. Nunca executar pagamento novo com esse corpo. Sem reserva anterior, desfazer a tentativa e responder 409 PAYMENT_CONTEXT_REQUIRED, orientando atualizar a estação. WAITER sem shiftId recebe 403 FORBIDDEN. Antes do hash revalidar a operação e o corpo recebido. WAITER com allowWaiterCloseOrder=false e CASHIER ou WAITER enviando overridePendingProduction=true recebem 403. Ex-gestor agora CASHIER repetindo chave de exceção com corpo divergente sem override recebe 409 IDEMPOTENCY_CONFLICT sem recibo, consulta a audit_event ou mudança de idempotency_record. BFF aceita a projeção antiga apenas nesse ramo. Não transformar automaticamente a intenção antiga em nova.

### Fronteira e falhas

Spring Security nega por padrão e verifica sessão, troca obrigatória e perfil da rota antes do corpo. Derivar tenant, autor e correlação no servidor. BFF com lista fechada de métodos, caminhos, cabeçalhos e projeções recursivas. Usar apenas cd_session HttpOnly, SameSite=Lax, Path=/ e Secure em produção, Bearer no servidor e Origin único igual a APP_ORIGIN para mutações. Ignorar identidade forjada, sem redirects. Distinguir o literal current de UUID. Cache-Control private, no-store inclusive em erros. Limpar cookie somente em 401 de sessão.

Exigir em cada POST uma única Idempotency-Key UUID canônica, gerada v4 por intenção e preservada pelo BFF. JSON até 128 KiB UTF-8 nas duas camadas. Validar UUID 8-4-4-4-12, tipos, escala, faixas, enums e objetos aninhados fechados. Rejeitar nulos de entrada, desconhecidos, duplicatas, campos ausentes, coerções, query, tokens residuais e versões fracionárias. BFF valida o observável e encaminha texto original. Spring decide duplicatas e representação lexical com StrictJson e records validados.

Manter envelope code, message em pt-BR e fields opcional limitado a campos públicos. Atualizar mensagens, campos e projeções do BFF. Preservar 400 VALIDATION_ERROR (inclusive zero em parcela nova ou movimento), 401 INVALID_SESSION, 403 FORBIDDEN, PASSWORD_CHANGE_REQUIRED e INVALID_ORIGIN, 404 NOT_FOUND, 405 para método indevido no BFF, 413 PAYLOAD_TOO_LARGE, 415 UNSUPPORTED_MEDIA_TYPE, 500 INTERNAL_ERROR e 503 UNAVAILABLE inclusive resposta incompatível. Não ecoar valores ou exceções.

Demais conflitos 409 incluem SHIFT_ALREADY_OPEN pela unicidade conhecida, STALE_VERSION por revisão vencida, INVALID_TRANSITION por estado incompatível, comanda vazia, saldo esgotado ou reabertura com parcela, ORDER_LIMIT_EXCEEDED por resultado fora da faixa e IDEMPOTENCY_CONFLICT por mudança da intenção. Após autorização e replay, resolver referências locais, estado do turno, versão da raiz, transição, decisão de taxa, valor e preparo, nessa ordem. Reconsultar e exigir nova confirmação em conflito definitivo.

## Concorrência e idempotência

Uma transação curta READ COMMITTED por comando, sem rede, impressão ou interação humana. Validar forma e preparar a impressão digital antes dos locks. Adquirir no modo final, pulando etapas dispensáveis. Não promover locks nem voltar para buscar recursos anteriores. Restringir por tenant desde a primeira leitura, inclusive joins, FKs e locks.

1. **tenant FOR SHARE → user_account do ator FOR SHARE.** Reler unidade ativa, fuso, vínculo, conta, papel, auth_version, troca pendente e expiração. Preservar ordem de contas por UUID do CD-003. Revalidar validade após esperas e antes de responder ou concluir. Revogação vencedora impede escrita e replay.
2. **idempotency_record.** Reservar uma chave pela UNIQUE (tenant_id, actor_id, operation, idempotency_key). Após disputa, em nova instrução ler resultado confirmado ou assumir a reserva se houve rollback. Para replay de pagamento do WAITER, ir diretamente a tenant_settings FOR SHARE, revalidar a preferência e terminar sem adquirir turno ou comanda. Não expor nem conflito de hash a quem perdeu a permissão.
3. **cash_register_shift.** Por ID, FOR SHARE em pagamento e FOR UPDATE em movimento ou fechamento. Ler status depois da espera, manter até commit. Abertura não tem pai existente para travar. Ler preferências na etapa 5 e inserir nova raiz com unicidade parcial, sem tentar travar o turno concorrente. Se a inserção disputar a chave, só poderá aguardar outra abertura ou a saída de OPEN, que não precisa de preferências para concluir o fechamento. Traduzir apenas a colisão nomeada após rollback.
4. **dining_table FOR UPDATE → customer_order FOR UPDATE.** No pagamento TABLE descobrir mesa sem lock por consulta local, depois reconferir vínculo sob lock da raiz. COUNTER dispensa mesa. Serializar todas as parcelas, envios e reaberturas pela comanda. Separar em ordering a aquisição da raiz da emissão de erros de revisão e estado atualmente juntas em Orders.lock.
5. **tenant_settings FOR SHARE.** Uma leitura em abertura, movimento e todo pagamento novo, inclusive após congelamento, para corte operacional, permissão e percentual quando aplicável. No WAITER novo adiar erros de existência, estado e revisão até validar a preferência sob esse lock. Se algum alvo faltar, pular os locks inviáveis e seguir até a autorização antes de responder. Se false, 403 FORBIDDEN e rollback da reserva. Nunca instalar a leitura de preferências incondicionalmente no callback anterior ao trabalho de Idempotency.execute. Isso inverteria a ordem com a comanda. Distinguir expressamente o caminho terminal de replay do comando novo.
6. **order_item FOR UPDATE** apenas em quitação TABLE. Após travar a raiz, somar consumo e pagamentos em consultas independentes e classificar a parcela. Para a final de mesa, travar somente as linhas de item por UUID crescente do PostgreSQL, reler produção e conferir soma após espera. A raiz impede novos lotes. Avanço e entrega travam apenas o próprio item após as etapas comuns. Nunca aguardam comanda, turno ou preferências.
7. Gravar efeitos, auditoria e resultado da intenção na transação. Persistir pagamento com received_by do ator real, mesmo quando distinto do responsável pelo turno. No fechamento, após obter FOR UPDATE do turno, usar **nova instrução** para agregar os lançamentos já confirmados. Não combinar o lock e a soma em um único snapshot anterior à espera. Gravar quatro linhas e fechar atomicamente. Nenhum pagamento ou movimento posterior pode entrar. Em falha reverter inclusive reserva e sinais. Timeout de lock ou vítima de deadlock implica rollback e 503 recuperável com a mesma chave.

### Verificação da ordem na base consultada

| Caminho | Ordem observada e consequência para a proposta |
| --- | --- |
| StoreCommands.write e Settings.save, PUT /store/settings | Unidade e ator, depois FOR UPDATE OF s somente em tenant_settings. Atualiza a linha e audita. Não pede turno, mesa, comanda, item ou catálogo. Se o PUT vencer, o novo pagamento lê a preferência atual. Se perder, espera a decisão já estabilizada |
| Batches e Sales.lock, SEND_BATCH | Reserva → comanda sem mesa → PizzaRule.read compartilhada se houver pizza → produtos, categorias, variações, tamanhos, sabores, opções e grades por conjuntos ordenados. Não retorna ao turno ou à mesa. SIMPLE dispensa settings. Pagamento e envio disputam primeiro a mesma raiz e só depois leem preferências |
| Fechamento, movimento e preparo | Fechamento não busca comandas ou itens. Movimento não busca comanda. Preparo não busca a raiz. Pagamentos de comandas distintas compartilham o turno sem incrementar sua versão. Uma espera longa por preparo pode atrasar o fechamento |

Assim, nos caminhos descritos não há dependência inversa que complete um ciclo. Os locks de FK dos novos lançamentos recaem em pais já estabilizados ou inseridos na própria transação. A abertura cria um ID novo e a verificação diferida não percorre outras raízes. Esta é uma análise de ordem. A prova em PostgreSQL com barreiras, inclusive índices únicos, triggers e FKs implícitas, integra o aceite.

### Impressão digital e recuperação

Preservar SHA-256 do JSON UTF-8 canônico de Idempotency.Payload com operation, target (null para abertura, UUID do caminho nos demais) e body tipado. Ordem fixa dos campos conforme tabelas, no pagamento acrescentar após os campos comuns applyServiceFee, expectedServiceFeePercentage, overridePendingProduction e overrideReason, opcionais ausentes como null apenas na serialização interna nova. Normalizar UUIDs e ordenar chaves dos quatro meios na ordem publicada. Incluir versão, turno, valores, escolha, expectativas e motivos enviados. Nunca incluir estado consultado ou credenciais. No ramo legado usar exatamente a serialização original de Payments.Payment, inclusive ordem e nulidades, sem anexar novos campos. Fixar vetores anteriores e preservar SEND_BATCH.

Repetição autorizada idêntica devolve status e corpo públicos originais antes das precondições mutáveis, inclusive após fechamento, troca de turno ou mudança de taxa. Conteúdo ou alvo diferente dá 409. Sem commit de reserva incompleta, expurgo, recálculo ou novo efeito no replay. Chaves distintas representam intenções distintas. A revisão impede dupla aplicação da mesma versão da comanda, mas movimentos iguais com chaves distintas são legítimos. A UI precisa recuperar a chave original.

## Auditoria e sincronização

**Auditoria transacional.** Em audit_event preservar tenant, ator real, papel congelado, instante, correlação do comando, ação, tipo e UUID do alvo. Motivo no campo próprio apenas para movimento e exceção. Manter histórico somente de acréscimo.

| Alvo e ação | Dados autorizados em changes |
| --- | --- |
| CASH_REGISTER_SHIFT · SHIFT_OPENED | Fundo, data operacional, estado e versão inicial |
| CASH_REGISTER_MOVEMENT · CASH_DEPOSITED ou CASH_WITHDRAWN | shiftId, tipo, valor e data operacional |
| PAYMENT · PAYMENT_CONFIRMED | orderId, shiftId, data operacional, método, recebido, aplicado, troco, trio de serviço, saldo posterior e estado e revisão da comanda antes/depois |
| CUSTOMER_ORDER · CLOSING_OVERRIDDEN e ORDER_CLOSED | Na exceção, IDs pendentes e paymentId. No fechamento, tipo, mesa quando houver, estado e revisão antes/depois. Mesma correlação do pagamento |
| CASH_REGISTER_SHIFT · SHIFT_CLOSED | Estado e versão antes/depois, quatro meios com esperado, contado e diferença, correlacionados às linhas imutáveis |

Uma ação por fato efetivo. Parcial não emite ORDER_CLOSED. Manter SETTINGS_UPDATED e decisões explícitas anteriores. Sem auditoria de consulta, impressão local, recusa, rollback ou replay. Não registrar corpos, dados do cliente, observações, chaves, hashes, cookies, tokens, credenciais ou tickets em logs, auditoria ou evidências. Não copiar motivos para logs.

**SSE do CD-005.** Publicar sinais internos imutáveis na transação, distribuir somente AFTER_COMMIT por tenant e canais autorizados. Um quadro por eventId e conexão autorizada. Cada change traz somente eventId, type, occurredAt e a referência indicada. Alterar explicitamente a seleção atual de Signal.order que restringe PAYMENT_CONFIRMED a C. Atualizar validadores e roteamento do cliente em conjunto.

| Tipo | Canais e campo adicional | Invalidar |
| --- | --- | --- |
| PAYMENT_CONFIRMED, em cada parcela | S e C, orderId | Mapa, balcões, ativos, detalhe selecionado e prévia aberta da conferência. Necessário mesmo em CLOSING → CLOSING |
| ORDER_CLOSED, somente na quitação | S e C, orderId | Ocupação, listas e consumo. Sinal distinto no mesmo commit, sem BILL_REQUESTED implícito |
| SHIFT_OPENED e SHIFT_CLOSED | S e C, nenhum | Turno atual, conferência montada e detalhe com autorização de recebimento. Reler o turno anterior pelo ID selecionado para mostrar o fechamento |
| SHIFT_MOVEMENT_RECORDED | C, nenhum | Prévia da conferência |
| CHECKOUT_SETTINGS_CHANGED | S e C, nenhum | Detalhe e confirmação ao alterar percentual ou allowWaiterCloseOrder efetivamente em PUT. Não emitir por alteração exclusiva de corte ou regra de pizza |

Não transmitir método, valor, saldo, status, preferência, turno, paymentId, motivo, ator ou composição. KITCHEN não recebe nenhum desses tipos, inclusive após reconexão. Gestores em /cozinha processam somente K. Preservar isolamento financeiro de KDS e Prontos em rede, erros, HTML e tela. Sem sinais em recusa, rollback ou replay. Falha de entrega não desfaz o commit.

Manter um stream por estação, REST imediato e em open, ticket novo na reconexão, invalidação síncrona antes de agregar por até 150 ms, uma leitura em voo por visão e repetição pendente se houver sinal durante a leitura. Descartar respostas antigas por geração, seleção e revisão. Não ordenar por relógio. Reler também após sucesso, replay, retorno à aba e atualização manual. Polling a cada 5 s só em contingência visível. Heartbeat não consulta dados. Distinguir 403 contextual do comando (recarregar permissão) de perda de sessão ou acesso à estação (interromper conforme CD-005).

## Experiência em pt-BR

Reutilizar tokens, Plus Jakarta Sans, numerais tabulares, Button, Badge, Card, Modal, Input, Select, EmptyState, Toast e um SyncStatus por estação. Dinheiro em reais por conversão de strings, aceitar 12, 12,5 e 1.234,50, recusar agrupamento inválido ou terceira casa. Inputs de 16 px, alvos ≥ 44 × 44 px, contraste comum ≥ 4,5:1, texto além da cor, quebra de nomes longos. Sem rolagem horizontal da página. Diálogo rotulado com foco contido, Escape antes de enviar e retorno ao acionador ou próximo controle lógico. Associar erros e focar o primeiro inválido. Tratar carregamento, vazio e falha com nova tentativa. Anunciar sucesso definitivo por toast.

### /caixa

1. Manter Shell, busca por identificação e número, painéis independentes a partir de 768 px e navegação em coluna no celular. Card “Caixa fechado” com “Abrir turno”, fundo explícito inclusive zero e acesso à última conferência. Sem turno, continuar consultando e imprimindo pré-contas. Com turno, mostrar abertura, data operacional, fundo, “Suprimento”, “Sangria” e “Conferir e fechar”. Confirmar tipo, valor e motivo antes de registrar movimento.
2. Conferência mostra fundo, dinheiro líquido, suprimentos e sangrias, depois esperado, contado e diferença por meio. Em até 800 px usar cartões. Contagens inicialmente em branco. Explicitar “Falta”, “Sobra” ou “Sem diferença”. Confirmar encerramento irreversível do turno com todos os valores revisados. Se outra estação lançou algo, bloquear imediatamente, preservar digitação e mostrar o que mudou antes de reconfirmar. Após sucesso, mostrar Report fechado somente leitura com “Imprimir conferência de turno”, inclusive se outro turno iniciar.
3. No detalhe, número, mesa ou balcão, consumo e composição congelados, produção, subtotal, “Com serviço” ou “Sem serviço” por escolha explícita antes da primeira parcela, percentual e valor, total, pagamentos confirmados com hora, meio, recebido, aplicado e troco, pago e **Saldo restante** em destaque. Depois da primeira parcela, serviço somente leitura. Oferecer “Dividir saldo” e “Imprimir pré-conta”. Nunca alterar cobrança ao imprimir.
4. Selecionar por rádio “Dinheiro”, “Pix”, “Cartão de crédito” ou “Cartão de débito”. Informar “Valor recebido”, mostrar aplicado, troco e saldo após a operação. Recusar excesso fora de dinheiro. Confirmar identificação, situação do turno, serviço, método e valores exatos da parcela. Diferenciar “Registrar parcial” de “Quitar comanda”. Exibir “Fechar com preparo pendente” desmarcado e motivo somente a G em quitação TABLE com pendência. Após parcial manter seleção e limpar entrada confirmada. Após quitação mostrar recibo em tela com troco e atualizar mapa e ativos.

### /salao e gestão

Na aba “Comanda”, permitir consultar, dividir e “Imprimir pré-conta” independentemente de turno e permissão. Simular serviço antes do primeiro pagamento indicando estimativa, sem congelar pela impressão. Oferecer “Receber” somente com canReceive. Reutilizar o formulário em sheet com rodapé visível em 360 px. WAITER não tem exceção de preparo, controles de turno ou conferência. Informar “Aguarde o preparo para quitar” sem bloquear parcial válida. Ocultar reabertura após pagamento. Preservar sacola e identidade da ocupação anterior. Em /gestao/configuracoes explicar efeito do percentual no primeiro pagamento, da autorização nas próximas operações e do corte nos novos fatos. MANAGER continua somente leitura.

**Concorrência na tela.** Congelar o contexto da confirmação. Bloquear Confirmar imediatamente na invalidação pertinente, inclusive mudança de turno, preferência, revisão de item ou saldo. Comparar dados após a releitura. Em mudança efetiva exigir nova revisão, sem trocar silenciosamente meio, valor, motivo ou contagens. Preservar foco e cursor. Não usar versão do turno como indicador de pagamentos novos. Manter “Atualizar” e horário da leitura válida mais antiga.

**Resultado incerto.** Antes de cada POST guardar em sessionStorage por unidade, conta, operação e intenção o alvo, corpo e chave congelados. Avisar sobre falha de armazenamento e risco de perder recuperação. Impedir clique duplo e nova tentativa concorrente da mesma ação. Em timeout, perda de resposta ou falha ambígua oferecer “Verificar pagamento”, “Verificar abertura”, “Verificar movimento” ou “Verificar fechamento” com a mesma requisição, inclusive após recarga e saída da lista ativa. Nunca substituir o turno na intenção. SSE não confirma a operação. Se a permissão foi revogada e o replay negado, orientar conferência autorizada antes de nova cobrança, sem afirmar que a anterior falhou. Limpar após resultado definitivo ou saída explícita com aviso. Sem envio automático offline.

### Impressão 80 mm e A4

- Selecionar “Bobina 80 mm” ou “A4” antes de chamar window.print() por ação explícita. Montar um único documento de impressão fora do diálogo, a partir de uma leitura coerente e atual. Aguardar conteúdo e fontes. Congelar a cópia durante o diálogo e restaurar foco e tela ao sair, inclusive ao cancelar. Se a leitura estiver inválida, atualizar e revisar antes de imprimir. Impressão não confirma recebimento nem fechamento.
- Em @media print ocultar Shell, sidebar, navegação, controles, modais, fundos, overlays e toast. Remover alturas fixas, sticky e overflow que recortem conteúdo. Preto sobre branco, valores alinhados, cabeçalhos repetíveis em A4, evitar quebra dentro de linhas curtas e manter totais agrupados. Permitir quebra de blocos maiores que a página. Aplicar folha dinâmica por formato antes de window.print(), A4 retrato com 12 mm somente para A4 e tamanho automático com margem de 4 mm na bobina. Nunca fixar A4 globalmente. Na bobina usar fluxo vertical, área útil inicial de 72 mm centralizada limitada à largura disponível e papel de 80 mm selecionado no diálogo do sistema. Orientar ajuste de margens e cabeçalhos do navegador. Não prometer seleção automática de impressora, corte ou altura contínua universal.
- **Pré-conta** com estabelecimento, instante de emissão, “Pré-conta · Não fiscal”, mesa ou identificação de balcão e número. Listar quantidade, produto, tamanho, frações e sabores, borda, adicionais inclusive gratuitos, observação, unitário e total de linha. Não somar componentes novamente. Subtotal, serviço com percentual e indicação de simulado, dispensado ou confirmado, total, parcelas por horário e método, recebido, aplicado, troco, pago, saldo e divisão solicitada com base e N. Usar tratamento próprio do legado. Não imprimir IDs internos.
- **Conferência de turno** definitiva com estabelecimento, data operacional, instantes de abertura e fechamento, fundo, aplicado em dinheiro, totais de suprimento e sangria, quatro meios com esperado, contado e diferença assinada e legenda de falta ou sobra. Exibir emissão separada do fechamento. Reimprimir pelo turno selecionado sem consultar o turno atual para compor valores.

## Consultas e contenção

- Indexar payment por (tenant_id, order_id, confirmed_at, id) para substituir o acesso perdido com a UNIQUE e por (tenant_id, shift_id, method) para a conferência. Indexar cash_register_movement por (tenant_id, shift_id, type). Reaproveitar PK da conferência e índice parcial de OPEN. Avaliar índice parcial de encerrados por tenant, closed_at e id decrescentes para a última conferência. Medir custo adicional de escrita antes de incluir colunas de cobertura.
- GET de detalhe em até quatro consultas de conjunto além da autenticação, com snapshot REPEATABLE READ somente leitura. Preservar duas do consumo, uma de pagamentos e uma de contexto. GET atual em até duas e Report em até quatro, com mesma consistência. Não juntar pagamentos diretamente com itens, sabores, adicionais ou movimentos. Não usar SUM DISTINCT. Paginar ativos antes de agregar, sem GET por cartão. Manter orçamento e contingência do CD-006.
- Para I itens, F componentes e P parcelas, detalhe linear no volume retornado além da ordenação. Pagamento percorre O(I + P), com até O(I log I) para ordenar locks na quitação de mesa. Muitas parcelas na mesma comanda podem acumular O(P²) de leitura. Medir antes de introduzir saldo derivado persistido. Conferência percorre O(recebimentos + movimentos do turno) com quatro grupos fixos, sob exclusão no fechamento. O histórico integral favorece impressão consistente e aumenta bytes e memória em comandas extensas.
- Medir com EXPLAIN (ANALYZE, BUFFERS), contagem SQL, latência, bytes, memória, espera e retenção de locks. Comparar 1 e 100 ativos, 1 e 50 linhas de pizza, 1 e 100 parcelas e turnos com 10 e 10.000 lançamentos. Registrar impacto de pagamentos concorrentes, contingência e fechamento sobre a mesma loja e progresso independente em outra.

## Critérios de aceite da implementação

Testar funções puras em Java e Vitest conforme a camada. Usar PostgreSQL 17 real via Testcontainers com Flyway, Hibernate validate e Spring Security. Coordenar disputas por barreiras, observar esperas nas duas ordens relevantes e verificar o commit em terceira conexão. Nenhum sleep como prova.

| ID | Prova e resultado exigido |
| --- | --- |
| 01 | Migrar do zero, de V4 via V5 e de V5 populada com duas lojas. Reiniciar, comparar checksums V1–V5, IDs, autores, versões, históricos, reservas e valores. Legado sem turno preservado, detalhe correto e nenhuma inclusão em conferência. Base incoerente interrompe a migração |
| 02 | SQL direto rejeita vínculos cruzados inclusive autores, nulos novos, NaN, excesso, troco em cartão ou Pix, fórmula divergente, trio incompleto ou alterado, turno fechado recebendo lançamento, conferência incompleta, duplicada ou em OPEN, UPDATE, DELETE e TRUNCATE proibidos. Duas parcelas válidas na mesma comanda funcionam |
| 03 | Parametrizar pares Spring e BFF nos seis perfis, troca obrigatória, sessão revogada, IDs A↔B, origem, cookie, métodos, tamanho, query, chave repetida, duplicatas aninhadas, coerções, escalas, campos extras, contagens ausentes, headers forjados e resposta incompatível. Verificar 401, 403, 404, no-store e erros sanitizados |
| 04 | Duas aberturas com chaves distintas geram um 201 e um SHIFT_ALREADY_OPEN. Testar fundo zero, movimento sem motivo, turno vazio, esperado negativo, sobra, falta e igualdade. Reproduzir a jornada de R$ 171,60, quatro linhas exatas, reimpressão idêntica nos valores e segunda tentativa de fechamento recusada |
| 05 | Testar 0%, 10%, 100%, meio centavo, dispensa, M, 2M, parcela de 0.01, zero inválido, troco e excesso nos três meios sem troco. Dividir 100,00 por três, N=1, N maior que os centavos, zero e fração inválidos. Provar soma e diferença máxima de um centavo |
| 06 | Receber a partir de OPEN e CLOSING, repetir parcial em CLOSING, misturar quatro meios e operadores em dois turnos. Uma revisão por parcela. Impedir reabertura, lote e cancelamento. Variar corte e fuso antes e depois de 04:59/05:00, virada de ano e hora repetida. Datas antigas intactas, conferência integral por turno |
| 07 | TABLE em PENDING e IN_PROGRESS aceita parcial, bloqueia final comum e libera somente com exceção válida de G. Testar último READY concorrente, exceção sem necessidade, motivo vazio, balcão pago antes do preparo, reocupação da mesa e entrega posterior pelo número correto |
| 08 | Concorrer pagamento com PUT de taxa inclusive quando o arredondamento coincide, revogação de WAITER, SEND_BATCH simples e com pizza, reabertura e outra parcela. Um vencedor por revisão, taxa congelada preservada, sem ciclo. WAITER desautorizado recebe 403 inclusive em replay, sem override nem acesso a turno. Conferir received_by |
| 09 | Disputar pagamentos independentes, movimentos e fechamento. Se lançamento vencer, prévia antiga falha inclusive com movimentos compensados. Se fechamento vencer, lançamento falha sem migrar para sucessor. Provar paralelismo de pagamentos distintos e ausência de deadlock com settings, preparo e FKs |
| 10 | Repetir cada POST em paralelo e após perda de resposta, mudança de turno e fechamento. Conferir resposta original, um efeito, conflitos por alteração isolada de alvo ou campo e replay V4/V5 com e sem exceção. Corpo antigo inédito nunca grava. Falhar auditoria, última linha da conferência e persistência da resposta. Rollback total e chave reutilizável |
| 11 | Verificar eventos exatos, correlação, ausência de segredos e sinais somente após commit. Parcial gera um PAYMENT_CONFIRMED, final também ORDER_CLOSED. Gestor sem duplicação, outra loja e KITCHEN sem sinais financeiros. Inspecionar DTOs aninhados, HTML, erros e quadros com barreira de evento permitido |
| 12 | Vitest e Playwright com WAITER, CASHIER, KITCHEN e gestor em contextos distintos. Em 360, 820 e 1280 px verificar teclado, foco, contraste, erro, recarga, intenção incerta, troca de turno e bloqueio imediato de confirmação antiga. Em rede local estável atualizar em até 3 s, zero GET periódicos em 15 s saudáveis e dois ciclos de 5 s em contingência |
| 13 | Conferir pré-conta e conferência nos dois formatos em mídia print e prévia/PDF, com pizza extensa, várias páginas, troco, divisão e valores grandes. Sem cortes laterais, controles ou linhas omitidas. Cancelar impressão preserva foco e dados. Alterar catálogo e abrir novo turno sem alterar fatos impressos anteriores |
| 14 | Registrar planos e medições dos volumes definidos, sem crescimento de consultas por linha. Executar regressões CD-001–006 ajustando premissas substituídas, Maven Wrapper, lint, tipos, Vitest, builds, Playwright e CI antes do aceite |

## Limites e questões em aberto

Ficam para validação a largura útil e as margens dos equipamentos reais, o volume de parcelas e lançamentos que justificaria rever os orçamentos e a retenção de resultados de idempotência. Sem expurgo automático ou promessa de SLA. A proposta permite sangria acima do esperado com destaque da divergência. Uma política de bloqueio exigiria coordenar saldo de gaveta e movimentos e fica para decisão de produto.

Sem transferência de mesa ou cancelamento de itens enviados (CD-008), dashboard financeiro ou agregações por período (CD-009). Sem estorno, desconto manual, cortesia, subcomandas persistidas, TEF, NF-e/NFC-e, integração fiscal ou drivers nativos. V1 online em réplica única, sem outbox, worker de publicação, Kafka ou operação totalmente offline.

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

O detalhe combina quatro consultas em REPEATABLE READ. O saldo deriva das linhas e parcelas, sem contador compartilhado no turno. Essa escolha permite pagamentos de comandas distintas em paralelo, com custo acumulado quadrático no número de parcelas se a mesma comanda receber muitas vezes. A conferência percorre os lançamentos de um turno. Medir contenção antes de introduzir totais materializados. Sinais financeiros pós-commit invalidam as leituras autorizadas sem transportar valores. Consultar [CD-007](slices/CD-007.md).

## Execução e deploy

Localmente, `iniciar.ps1` prepara API e PostgreSQL via Docker Compose e inicia Next.js pelo npm. Em produção, frontend e BFF na Vercel, API em contêiner no Railway e PostgreSQL em rede privada. Apenas o stream longo vai diretamente do navegador à API. Validar CORS, expiração, buffering e reconexão no ambiente real antes do piloto. Segredos por ambiente. CI executa testes e builds antes de qualquer publicação.

~~~~~~

## docs/DOMAIN_AND_RULES.md

~~~~~~md
# Domínio e regras do v1

## Limite operacional até o CD-007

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
| CD-008 | Transferir mesa, cancelar quantidades, pausar preparo, aprovar ou rejeitar, auditar exceções e validar bloqueios financeiros |
| CD-009 | Conferir vendas, recebimentos, turnos, produtos e histórico por período operacional, inclusive após meia-noite |
| CD-010 | Homologar turno realista com concorrência, isolamento, queda de rede, recuperação, backup/restauração e testes em dispositivos da loja |

## Limite da demonstração

O pagamento único sem turno do CD-004 permanece identificável no histórico. A V6 do CD-007 verifica a correspondência com o subtotal e exige turno e data operacional nos pagamentos novos. As conferências excluem os pagamentos anteriores à V6.

A emissão de alertas após commit começa em CD-005. A autoria e a auditoria de cada ação entram junto com o respectivo fluxo.

~~~~~~

## comanda-digital-backend/pom.xml

~~~~~~xml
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

## comanda-digital-backend/src/main/java/br/com/comanda/billing/Balances.java

~~~~~~java
package br.com.comanda.billing;

import br.com.comanda.identity.Account;
import br.com.comanda.ordering.OrderViews;
import br.com.comanda.shared.Listing;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.*;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

@RestController
class Balances {
    private final OrderViews views;
    private final NamedParameterJdbcTemplate db;

    Balances(OrderViews views,NamedParameterJdbcTemplate db) {
        this.views=views;
        this.db=db;
    }

    @GetMapping("/orders/{id}")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object detail(@AuthenticationPrincipal Account actor,@PathVariable String id,@RequestParam MultiValueMap<String,String> query) {
        var order=views.consumption(actor,id,query);
        var page=Listing.parse(db,actor.tenantId(),query);
        page.params().put("id",order.get("orderId"));
        var payments=page.rows("""
                select id as "paymentId",shift_id as "shiftId",cast(operational_date as text) as "operationalDate",
                received_by as "receivedBy",confirmed_at as "confirmedAt",status as "paymentStatus",method,
                cast(received_amount as text) as "receivedAmount",cast(applied_amount as text) as "appliedAmount",
                cast(change_amount as text) as "changeAmount" from payment
                where tenant_id=:tenant and order_id=:id order by confirmed_at,id
                """);
        var context=page.rows("""
                select cast(service_fee_percentage as text) rate,allow_waiter_close_order allowed,s.id
                from tenant_settings t left join cash_register_shift s on s.tenant_id=t.tenant_id and s.status='OPEN'
                where t.tenant_id=:tenant
                """).getFirst();
        boolean active=Set.of("OPEN","CLOSING").contains(order.get("status"));
        if (active && payments.isEmpty()) order.put("serviceFeePercentage",context.get("rate"));
        var shift=actor.role().equals("WAITER") && !Boolean.TRUE.equals(context.get("allowed"))?null:context.get("id");
        var total=new BigDecimal((String)order.get("subtotal")).add(new BigDecimal((String)order.get("serviceFeeAmount")));
        var paid=payments.stream().map(p->new BigDecimal((String)p.get("appliedAmount"))).reduce(Settlement.ZERO,BigDecimal::add);
        order.put("activeShiftId",shift);
        order.put("canReceive",active && shift!=null && total.compareTo(paid)>0);
        order.put("payments",payments);
        order.put("total",total.toPlainString());
        order.put("paidAmount",paid.toPlainString());
        order.put("remainingBalance",total.subtract(paid).toPlainString());
        return order;
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/billing/Payments.java

~~~~~~java
package br.com.comanda.billing;

import br.com.comanda.identity.Account;
import br.com.comanda.ordering.*;
import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.StoreInput;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
record Payments(Commands commands,Orders orders,Register register,org.springframework.jdbc.core.JdbcTemplate db,
                br.com.comanda.audit.Audit audit,org.springframework.context.ApplicationEventPublisher events) {
    record Payment(Long version,String method,String receivedAmount,Boolean overridePendingProduction,String overrideReason) {
        void validate(String role) {
            Commands.revision(version);
            if (method==null || !method.matches("CASH|PIX|CREDIT_CARD|DEBIT_CARD")) throw ApiFailure.invalid("method");
            if (receivedAmount==null || !receivedAmount.matches("(0|[1-9][0-9]{0,17})[.][0-9]{2}"))
                throw ApiFailure.invalid("receivedAmount");
            if (overridePendingProduction!=null || overrideReason!=null) {
                if (!Boolean.TRUE.equals(overridePendingProduction) || overrideReason==null)
                    throw ApiFailure.invalid("overrideReason");
                StoreInput.text(overrideReason,"overrideReason",250);
                if (!role.equals("OWNER") && !role.equals("MANAGER")) throw ApiFailure.denied();
            }
        }
    }

    record Installment(Long version,UUID shiftId,String method,String receivedAmount,Boolean applyServiceFee,
                       String expectedServiceFeePercentage,Boolean overridePendingProduction,String overrideReason) {}

    @PostMapping(value="/orders/{id}/payments",consumes="application/json")
    Object pay(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var request=commands.keys().read(http,Installment.class);
        var p=request.body();
        var legacy=new Payment(p.version,p.method,p.receivedAmount,p.overridePendingProduction,p.overrideReason);
        legacy.validate(actor.role());
        UUID target=StoreInput.uuid(id);
        if ((p.applyServiceFee==null)!=(p.expectedServiceFeePercentage==null)) throw ApiFailure.invalid("applyServiceFee");
        if (p.shiftId==null) {
            if (p.applyServiceFee!=null) throw ApiFailure.invalid("shiftId");
            if (actor.role().equals("WAITER")) throw ApiFailure.denied();
            return commands.run(actor,"CONFIRM_PAYMENT",target,new br.com.comanda.shared.Idempotency.Request<>(request.key(),legacy),
                    201,c->{throw new ApiFailure(409,"PAYMENT_CONTEXT_REQUIRED","Atualize a estação para receber.");});
        }
        if ("0.00".equals(p.receivedAmount)) throw ApiFailure.invalid("receivedAmount");
        if (p.applyServiceFee!=null) StoreInput.decimal(p.expectedServiceFeePercentage,true);
        return commands.run(actor,"CONFIRM_PAYMENT",target,request,201,c->confirm(c,target,p,actor),()->{
            if (actor.role().equals("WAITER")) register.settings(actor.tenantId()).authorize(actor);
        });
    }

    private Object confirm(Commands.Context ctx,UUID target,Installment p,Account actor) {
        UUID tenant=ctx.tenant(),id=UUID.randomUUID();
        var shift=register.find(tenant,p.shiftId," for share");
        var order=shift==null?null:orders.acquire(ctx,target,true);
        var settings=register.settings(tenant);
        settings.authorize(actor);
        if (shift==null || order==null) throw ApiFailure.missing();
        shift.requireOpen();
        orders.validate(order,p.version);
        var subtotal=orders.subtotal(tenant,target);
        if (subtotal.signum()==0) throw Commands.invalidState();
        var fee=orders.fee(ctx,target);
        if (fee==null) {
            if (p.applyServiceFee==null) throw new ApiFailure(409,"SERVICE_FEE_DECISION_REQUIRED","Escolha o serviço.");
            if (settings.rate().compareTo(new BigDecimal(p.expectedServiceFeePercentage))!=0)
                throw new ApiFailure(409,"SERVICE_FEE_CHANGED","O percentual de serviço mudou.");
            fee=new Orders.ServiceFee(p.applyServiceFee,settings.rate(),
                    p.applyServiceFee?Settlement.fee(subtotal,settings.rate()):Settlement.ZERO);
        } else if (p.applyServiceFee!=null) throw new ApiFailure(409,"SERVICE_FEE_FROZEN","Serviço já definido.");
        var total=subtotal.add(fee.amount());
        var paid=db.queryForObject("""
                select coalesce(sum(applied_amount),0.00) from payment where tenant_id=? and order_id=? and status='CONFIRMED'
                """,BigDecimal.class,tenant,target);
        var received=new BigDecimal(p.receivedAmount);
        var portion=Settlement.split(total.subtract(paid),received,p.method);
        boolean end=portion.balance().signum()==0;
        var pending=end && order.table()!=null?orders.pending(ctx,target,subtotal):List.<UUID>of();
        if (p.overrideReason!=null && pending.isEmpty())
            throw new ApiFailure(409,"OVERRIDE_NOT_APPLICABLE","Não há exceção aplicável.");
        if (!pending.isEmpty() && p.overrideReason==null)
            throw new ApiFailure(409,"PRODUCTION_PENDING","Aguarde o preparo dos itens da mesa.");
        var at=register.now(shift);
        var date=settings.date(at);
        db.update("""
                insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount,
                change_amount,shift_id,confirmed_at,operational_date) values (?,?,?,?,?,?,?,?,?,?,?)
                """,id,tenant,target,ctx.actor(),p.method,received,portion.applied(),portion.change(),p.shiftId,at,date);
        if (!pending.isEmpty()) audit.record(ctx.audit(),tenant,"CUSTOMER_ORDER",target,"CLOSING_OVERRIDDEN",
                Map.of("pendingItemIds",pending,"paymentId",id),p.overrideReason);
        var changes=new HashMap<String,Object>();
        changes.putAll(Map.of("orderId",target,"shiftId",p.shiftId,"operationalDate",date,"method",p.method,
                "receivedAmount",p.receivedAmount,"appliedAmount",portion.applied().toPlainString(),
                "changeAmount",portion.change().toPlainString(),"remainingBalance",portion.balance().toPlainString()));
        changes.putAll(Map.of("serviceFeeApplied",fee.applied(),"serviceFeePercentage",fee.percentage().toPlainString(),
                "serviceFeeAmount",fee.amount().toPlainString()));
        var result=order.state(end?"CLOSED":"CLOSING",order.version()+1);
        result.putAll(changes);
        changes.put("status",Map.of("before",order.status(),"after",result.get("status")));
        changes.put("version",Map.of("before",order.version(),"after",result.get("version")));
        audit.record(ctx.audit(),tenant,"PAYMENT",id,"PAYMENT_CONFIRMED",changes);
        events.publishEvent(br.com.comanda.shared.Signal.order(tenant,"PAYMENT_CONFIRMED",target));
        orders.settle(ctx,order,fee,end,at);
        result.putAll(Map.of("paymentId",id,"confirmedAt",at.toInstant(),"paymentStatus","CONFIRMED",
                "receivedBy",ctx.actor(),"subtotal",subtotal.toPlainString(),"total",total.toPlainString(),
                "paidAmount",paid.add(portion.applied()).toPlainString()));
        return result;
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/billing/Register.java

~~~~~~java
package br.com.comanda.billing;

import br.com.comanda.audit.Audit;
import br.com.comanda.identity.Account;
import br.com.comanda.ordering.Commands;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.*;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.*;
import org.springframework.web.bind.annotation.*;
import static br.com.comanda.billing.Settlement.*;

@RestController
@RequestMapping("/cash-register/shifts")
class Register {
    private final JdbcTemplate db;
    private final Commands commands;
    private final Audit audit;
    private final ApplicationEventPublisher events;

    Register(JdbcTemplate db,Commands commands,Audit audit,ApplicationEventPublisher events) {
        this.db=db;
        this.commands=commands;
        this.audit=audit;
        this.events=events;
    }

    record Settings(ZoneId zone,LocalTime cut,boolean waiter,BigDecimal rate) {
        LocalDate date(Timestamp at) { return day(at.toInstant(),zone,cut); }
        void authorize(Account actor) {
            if ("WAITER".equals(actor.role()) && !waiter) throw ApiFailure.denied();
        }
    }

    Settings settings(UUID tenant) {
        return db.queryForObject("""
                select timezone,business_day_start,allow_waiter_close_order,service_fee_percentage
                from tenant_settings s join tenant t on t.id=s.tenant_id where tenant_id=? for share of s
                """,(r,n)->new Settings(ZoneId.of(r.getString(1)),r.getObject(2,LocalTime.class),
                r.getBoolean(3),r.getBigDecimal(4)),tenant);
    }

    record Shift(UUID shiftId,String status,UUID openedBy,Instant openedAt,String openingFloat,LocalDate operationalDate,
                 UUID closedBy,Instant closedAt,long version) {
        void requireOpen() {
            if (!status.equals("OPEN")) throw new ApiFailure(409,"SHIFT_CLOSED","Turno encerrado.");
        }
    }
    record Current(Shift shift,UUID lastClosedShiftId) {}
    record Open(String openingFloat) {}
    record Move(String type,String amount,String reason) {}
    record ExpectedAmounts(String CASH,String PIX,String CREDIT_CARD,String DEBIT_CARD) {
        void validate() {
            amount("expectedTotals",CASH,29,true);
            amount("expectedTotals",PIX,29,false);
            amount("expectedTotals",CREDIT_CARD,29,false);
            amount("expectedTotals",DEBIT_CARD,29,false);
        }
        List<String> values() { return List.of(CASH,PIX,CREDIT_CARD,DEBIT_CARD); }
    }
    record CountedAmounts(String CASH,String PIX,String CREDIT_CARD,String DEBIT_CARD) {
        List<String> values() {
            for (var v:Arrays.asList(CASH,PIX,CREDIT_CARD,DEBIT_CARD)) amount("countedAmounts",v,28,false);
            return List.of(CASH,PIX,CREDIT_CARD,DEBIT_CARD);
        }
    }
    record Totals(Long paymentCount,Long movementCount,String depositAmount,String withdrawalAmount,
                  String cashAppliedAmount,ExpectedAmounts expectedAmounts) {
        void validate() {
            Commands.revision(paymentCount);
            Commands.revision(movementCount);
            amount("expectedTotals",depositAmount,29,false);
            amount("expectedTotals",withdrawalAmount,29,false);
            amount("expectedTotals",cashAppliedAmount,29,false);
            if (expectedAmounts==null) throw ApiFailure.invalid("expectedTotals");
            expectedAmounts.validate();
        }
    }
    record Close(Long version,Totals expectedTotals,CountedAmounts countedAmounts) {}
    record Line(String method,String expectedAmount,String countedAmount,String differenceAmount) {}
    record Report(Shift shift,Totals totals,List<Line> reconciliation) {}
    static final List<String> METHODS=List.of("CASH","PIX","CREDIT_CARD","DEBIT_CARD");

    Shift find(UUID tenant,UUID id,String lock) {
        String sql="select * from cash_register_shift where tenant_id=? and "+(id==null?"status='OPEN'":"id=?")+lock;
        return db.query(sql,(r,n)->new Shift(r.getObject("id",UUID.class),r.getString("status"),
                r.getObject("opened_by",UUID.class),r.getTimestamp("opened_at").toInstant(),r.getString("opening_float"),
                r.getObject("operational_date",LocalDate.class),r.getObject("closed_by",UUID.class),
                Optional.ofNullable(r.getTimestamp("closed_at")).map(Timestamp::toInstant).orElse(null),r.getLong("version")),
                id==null?new Object[]{tenant}:new Object[]{tenant,id}).stream().findFirst().orElse(null);
    }

    private Shift require(UUID tenant,UUID id,String lock) {
        var shift=find(tenant,id,lock);
        if (shift==null) throw ApiFailure.missing();
        return shift;
    }

    Timestamp now(Shift shift) {
        return db.queryForObject("select greatest(clock_timestamp(),?::timestamptz)",Timestamp.class,
                shift==null?null:Timestamp.from(shift.openedAt));
    }

    @GetMapping("/current")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Current current(@AuthenticationPrincipal Account actor,HttpServletRequest http) {
        if (http.getQueryString()!=null) throw ApiFailure.invalid("query");
        return new Current(find(actor.tenantId(),null,""),db.queryForList("""
                select id from cash_register_shift where tenant_id=? and status='CLOSED'
                order by closed_at desc,id desc limit 1
                """,UUID.class,actor.tenantId()).stream().findFirst().orElse(null));
    }

    @GetMapping("/{id}")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Report report(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        if (http.getQueryString()!=null) throw ApiFailure.invalid("query");
        UUID tenant=actor.tenantId(),target=StoreInput.uuid(id);
        var shift=require(tenant,target,"");
        var lines=db.query("""
                select method,expected_amount,counted_amount,difference_amount from shift_reconciliation
                where tenant_id=? and shift_id=? order by array_position(array['CASH','PIX','CREDIT_CARD','DEBIT_CARD'],method)
                """,(r,n)->new Line(r.getString(1),r.getString(2),r.getString(3),r.getString(4)),tenant,target);
        return new Report(shift,totals(tenant,shift,lines),lines);
    }

    private Totals totals(UUID tenant,Shift shift,List<Line> lines) {
        var sums=new HashMap<String,BigDecimal>();
        long payments=db.query("""
                select method,count(*),sum(applied_amount) from payment where tenant_id=? and shift_id=?
                and status='CONFIRMED' group by method
                """,(r,n)->{ sums.put(r.getString(1),r.getBigDecimal(3)); return r.getLong(2); },
                tenant,shift.shiftId).stream().mapToLong(Long::longValue).sum();
        long movements=db.query("""
                select type,count(*),sum(amount) from cash_register_movement where tenant_id=? and shift_id=? group by type
                """,(r,n)->{ sums.put(r.getString(1),r.getBigDecimal(3)); return r.getLong(2); },
                tenant,shift.shiftId).stream().mapToLong(Long::longValue).sum();
        var cash=sums.getOrDefault("CASH",ZERO);
        var deposit=sums.getOrDefault("DEPOSIT",ZERO);
        var withdrawal=sums.getOrDefault("WITHDRAWAL",ZERO);
        var expected=lines.isEmpty()?new ExpectedAmounts(
                checked(new BigDecimal(shift.openingFloat).add(cash).add(deposit).subtract(withdrawal)),
                checked(sums.getOrDefault("PIX",ZERO)),checked(sums.getOrDefault("CREDIT_CARD",ZERO)),
                checked(sums.getOrDefault("DEBIT_CARD",ZERO))):
                new ExpectedAmounts(lines.get(0).expectedAmount,lines.get(1).expectedAmount,
                        lines.get(2).expectedAmount,lines.get(3).expectedAmount);
        return new Totals(payments,movements,checked(deposit),checked(withdrawal),checked(cash),expected);
    }

    @PostMapping(consumes="application/json")
    Object open(@AuthenticationPrincipal Account actor,HttpServletRequest http) {
        var request=commands.keys().read(http,Open.class);
        var opening=amount("openingFloat",request.body().openingFloat,18,false);
        return commands.run(actor,"OPEN_SHIFT",null,request,201,c->{
            var settings=settings(c.tenant());
            var at=now(null);
            var date=settings.date(at);
            var id=UUID.randomUUID();
            db.update("""
                    insert into cash_register_shift(id,tenant_id,opened_by,opened_at,opening_float,operational_date)
                    values(?,?,?,?,?,?)
                    """,id,c.tenant(),c.actor(),at,opening,date);
            audit.record(c.audit(),c.tenant(),"CASH_REGISTER_SHIFT",id,"SHIFT_OPENED",
                    Map.of("openingFloat",opening.toPlainString(),"operationalDate",date,"status","OPEN","version",0));
            events.publishEvent(Signal.order(c.tenant(),"SHIFT_OPENED",null));
            return require(c.tenant(),id,"");
        });
    }

    @PostMapping(value="/{id}/movements",consumes="application/json")
    Object move(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var request=commands.keys().read(http,Move.class);
        var move=request.body();
        var value=amount("amount",move.amount,18,false);
        if (value.signum()==0) throw ApiFailure.invalid("amount");
        if (move.type==null || !move.type.matches("DEPOSIT|WITHDRAWAL") || move.reason==null)
            throw ApiFailure.invalid("request");
        StoreInput.text(move.reason,"reason",250);
        UUID target=StoreInput.uuid(id);
        return commands.run(actor,"REGISTER_MOVEMENT",target,request,201,c->{
            var shift=require(c.tenant(),target," for update");
            shift.requireOpen();
            var settings=settings(c.tenant());
            var at=now(shift);
            var date=settings.date(at);
            var movement=UUID.randomUUID();
            db.update("""
                    insert into cash_register_movement(id,tenant_id,shift_id,type,amount,reason,created_by,occurred_at,operational_date)
                    values(?,?,?,?,?,?,?,?,?)
                    """,movement,c.tenant(),target,move.type,value,move.reason,c.actor(),at,date);
            var changes=new HashMap<String,Object>(Map.of("shiftId",target,"type",move.type,"amount",move.amount,"operationalDate",date));
            audit.record(c.audit(),c.tenant(),"CASH_REGISTER_MOVEMENT",movement,
                    move.type.equals("DEPOSIT")?"CASH_DEPOSITED":"CASH_WITHDRAWN",changes,move.reason);
            events.publishEvent(Signal.order(c.tenant(),"SHIFT_MOVEMENT_RECORDED",null));
            changes.putAll(Map.of("movementId",movement,"reason",move.reason,"createdBy",c.actor(),"occurredAt",at.toInstant()));
            return changes;
        });
    }

    @PostMapping(value="/{id}/close",consumes="application/json")
    Object close(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var request=commands.keys().read(http,Close.class);
        var close=request.body();
        Commands.revision(close.version);
        if (close.expectedTotals==null || close.countedAmounts==null) throw ApiFailure.invalid("request");
        close.expectedTotals.validate();
        var counts=close.countedAmounts.values();
        UUID target=StoreInput.uuid(id);
        return commands.run(actor,"CLOSE_SHIFT",target,request,200,c->{
            var shift=require(c.tenant(),target," for update");
            shift.requireOpen();
            StoreCommands.check(shift.version,close.version);
            var totals=totals(c.tenant(),shift,List.of());
            if (!totals.equals(close.expectedTotals))
                throw new ApiFailure(409,"RECONCILIATION_CHANGED","Os lançamentos mudaram. Revise a conferência.");
            var expected=totals.expectedAmounts.values();
            var lines=new ArrayList<Line>();
            for (int i=0;i<4;i++) {
                var difference=new BigDecimal(counts.get(i)).subtract(new BigDecimal(expected.get(i)));
                lines.add(new Line(METHODS.get(i),expected.get(i),counts.get(i),checked(difference)));
            }
            db.batchUpdate("""
                    insert into shift_reconciliation(tenant_id,shift_id,method,expected_amount,counted_amount,difference_amount)
                    values(?,?,?,?,?,?)
                    """,lines.stream().map(l->new Object[]{c.tenant(),target,l.method,new BigDecimal(l.expectedAmount),
                    new BigDecimal(l.countedAmount),new BigDecimal(l.differenceAmount)}).toList());
            db.update("""
                    update cash_register_shift set status='CLOSED',version=version+1,closed_by=?,
                    closed_at=greatest(clock_timestamp(),opened_at) where tenant_id=? and id=?
                    """,c.actor(),c.tenant(),target);
            audit.record(c.audit(),c.tenant(),"CASH_REGISTER_SHIFT",target,"SHIFT_CLOSED",
                    Map.of("status",Map.of("before","OPEN","after","CLOSED"),"version",Map.of("before",0,"after",1),"reconciliation",lines));
            events.publishEvent(Signal.order(c.tenant(),"SHIFT_CLOSED",null));
            return new Report(require(c.tenant(),target,""),totals,lines);
        });
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/billing/Settlement.java

~~~~~~java
package br.com.comanda.billing;

import br.com.comanda.shared.ApiFailure;
import java.math.*;
import java.time.*;

final class Settlement {
    static final BigDecimal ZERO=new BigDecimal("0.00");

    static BigDecimal amount(String field,String text,int digits,boolean signed) {
        if (text==null || text.equals("-0.00") || !text.matches((signed?"-?":"")+"(0|[1-9][0-9]{0,"+(digits-1)+"})[.][0-9]{2}"))
            throw ApiFailure.invalid(field);
        return new BigDecimal(text);
    }

    static String checked(BigDecimal value) {
        if (value.scale()!=2 || value.precision()>31)
            throw new ApiFailure(409,"ORDER_LIMIT_EXCEEDED","Valor fora do limite.");
        return value.toPlainString();
    }

    static LocalDate day(Instant at,ZoneId zone,LocalTime cut) {
        var local=at.atZone(zone);
        return local.toLocalDate().minusDays(local.toLocalTime().isBefore(cut)?1:0);
    }

    static BigDecimal fee(BigDecimal subtotal,BigDecimal rate) {
        return subtotal.multiply(rate).movePointLeft(2).setScale(2,RoundingMode.HALF_UP);
    }

    record Portion(BigDecimal applied,BigDecimal change,BigDecimal balance) {}
    static Portion split(BigDecimal balance,BigDecimal received,String method) {
        if (balance.signum()<=0 || received.signum()<=0) throw br.com.comanda.ordering.Commands.invalidState();
        if (!method.equals("CASH") && received.compareTo(balance)>0)
            throw new ApiFailure(409,"AMOUNT_EXCEEDED","O valor supera o saldo.");
        var applied=received.min(balance);
        return new Portion(applied,received.subtract(applied),balance.subtract(applied));
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Security.java

~~~~~~java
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
    private static final String UUID_PATH="[a-fA-F0-9]{8}(?:-[a-fA-F0-9]{4}){3}-[a-fA-F0-9]{12}";
    private static final java.util.regex.Pattern ORDER_PATH=java.util.regex.Pattern.compile(
            "/orders(?:/(?:tables|categories|products|pizzas|ready-items|"+UUID_PATH+"(?:/(?:closing|reopen|cancel|batches|payments))?|items/"+
            UUID_PATH+"/deliver))?|/kitchen/items(?:/"+UUID_PATH+"/advance)?");

    private static Errors.Problem operationPath(HttpServletRequest request) {
        String path=request.getRequestURI();
        if (!ORDER_PATH.matcher(path).matches()) return new Errors.Problem("NOT_FOUND","Rota desconhecida.",null);
        boolean collection=path.equals("/orders");
        boolean command=path.matches(".*/(closing|reopen|cancel|batches|payments|advance|deliver)");
        if (request.getMethod().equals("GET") && !command || request.getMethod().equals("POST") && (collection||command))
            return null;
        return new Errors.Problem("METHOD_NOT_ALLOWED","Método não permitido.",null);
    }

    @Bean
    BCryptPasswordEncoder encoder() {
        return new BCryptPasswordEncoder(11);
    }

    @Bean
    SecurityFilterChain chain(HttpSecurity http, Tokens tokens, ObjectMapper mapper,
            @org.springframework.beans.factory.annotation.Value("${APP_ORIGIN}") String origin) throws Exception {
        validateOrigin(origin);
        // O GET do stream usa ticket e origem exata. A sessão das demais rotas protegidas usa Bearer.
        return http.csrf(c -> c.disable()).logout(c -> c.disable()).requestCache(c -> c.disable())
                .sessionManagement(c -> c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Tomcat inclui /error em resposta já comprometida após falha de I/O.
                .addFilterBefore((request,response,chain) -> {
                    var type=request.getDispatcherType();
                    if ((type==DispatcherType.ASYNC || type==DispatcherType.ERROR || type==DispatcherType.INCLUDE)
                            && (Boolean.TRUE.equals(request.getAttribute("admittedStream")) ||
                                response.isCommitted() && "/events/stream".equals(request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI))))
                        return;
                    chain.doFilter(request,response);
                },AnonymousAuthenticationFilter.class)
                .addFilterBefore(new Bearer(tokens, mapper, origin), AnonymousAuthenticationFilter.class)
                .authorizeHttpRequests(c -> c
                        .requestMatchers(HttpMethod.GET,"/events/stream").permitAll()
                        .requestMatchers(HttpMethod.POST,"/events/tickets").hasAnyRole("OWNER","MANAGER","KITCHEN","WAITER","CASHIER")
                        .requestMatchers(HttpMethod.GET, "/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/auth/me").authenticated()
                        .requestMatchers(HttpMethod.POST, "/auth/change-password", "/auth/logout").authenticated()
                        .requestMatchers(HttpMethod.GET, "/admin/summary", "/admin/tenants").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/admin/tenants").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/admin/tenants/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/admin/tenants/{id}/status").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET,"/store/products/{product}/{child:sizes|flavors|options}",
                                "/store/products/{product}/{child:sizes|flavors|options}/{id}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.POST,"/store/products/{product}/{child:sizes|flavors|options}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.PUT,"/store/products/{product}/{child:sizes|flavors|options}/{id}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.PATCH,"/store/products/{product}/{child:sizes|flavors|options}/{id}/status").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.PUT, "/store/settings").hasRole("OWNER")
                        .requestMatchers(HttpMethod.GET, "/store/settings", "/store/{resource:team|tables|categories|products}",
                                "/store/{resource:team|tables|categories|products}/{id}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.POST, "/store/{resource:team|tables|categories|products}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.PUT, "/store/{resource:team|tables|categories|products}/{id}").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.PATCH, "/store/{resource:team|tables|categories|products}/{id}/status").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.GET,"/orders/tables","/orders/categories","/orders/products","/orders/pizzas","/orders/ready-items")
                            .hasAnyRole("OWNER","MANAGER","WAITER")
                        .requestMatchers(HttpMethod.GET,"/orders","/orders/{id:[a-fA-F0-9-]+}")
                            .hasAnyRole("OWNER","MANAGER","WAITER","CASHIER")
                        .requestMatchers(HttpMethod.POST,"/orders","/orders/{id}/batches","/orders/{id}/cancel","/orders/items/{id}/deliver")
                            .hasAnyRole("OWNER","MANAGER","WAITER")
                        .requestMatchers(HttpMethod.POST,"/orders/{id}/closing","/orders/{id}/reopen")
                            .hasAnyRole("OWNER","MANAGER","WAITER","CASHIER")
                        .requestMatchers(HttpMethod.POST,"/orders/{id}/payments").hasAnyRole("OWNER","MANAGER","CASHIER","WAITER")
                        .requestMatchers(HttpMethod.GET,"/cash-register/shifts/{id}").hasAnyRole("OWNER","MANAGER","CASHIER")
                        .requestMatchers(HttpMethod.POST,"/cash-register/shifts","/cash-register/shifts/{id}/movements",
                                "/cash-register/shifts/{id}/close").hasAnyRole("OWNER","MANAGER","CASHIER")
                        .requestMatchers(HttpMethod.GET,"/kitchen/items").hasAnyRole("OWNER","MANAGER","KITCHEN")
                        .requestMatchers(HttpMethod.POST,"/kitchen/items/{id}/advance").hasAnyRole("OWNER","MANAGER","KITCHEN")
                        .anyRequest().denyAll())
                .exceptionHandling(c -> c
                        .authenticationEntryPoint((req, res, ex) -> Errors.write(res, 401, Errors.INVALID, mapper))
                        .accessDeniedHandler((req, res, ex) -> Errors.write(res, 403,
                                new Errors.Problem("FORBIDDEN", "Acesso negado.", null), mapper)))
                .build();
    }

    static void validateOrigin(String origin) {
        try {
            var uri=java.net.URI.create(origin);
            if (List.of("http","https").contains(uri.getScheme()) && uri.getHost()!=null &&
                    uri.getRawUserInfo()==null && uri.getPort()!=0 && uri.getPort()<=65535 &&
                    !origin.endsWith(":") && origin.equals(uri.getScheme()+"://"+uri.getRawAuthority())) return;
        } catch (RuntimeException ignored) {}
        throw new IllegalArgumentException("APP_ORIGIN inválida");
    }

    static class Bearer extends OncePerRequestFilter {
        private final Tokens tokens;
        private final ObjectMapper mapper;

        private final String origin;

        Bearer(Tokens tokens, ObjectMapper mapper, String origin) {
            this.origin=origin;
            this.tokens = tokens;
            this.mapper = mapper;
        }

        @Override
        protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
                throws ServletException, IOException {
            String path = req.getRequestURI();
            if (path.startsWith("/events/")) {
                res.setHeader("Cache-Control","private, no-store");
                boolean stream=path.equals("/events/stream");
                if (!stream && !path.equals("/events/tickets")) {
                    Errors.write(res,404,new Errors.Problem("NOT_FOUND","Rota desconhecida.",null),mapper);
                    return;
                }
                boolean preflight=stream && req.getMethod().equals("OPTIONS");
                if (!preflight && !req.getMethod().equals(stream?"GET":"POST")) {
                    Errors.write(res,405,new Errors.Problem("METHOD_NOT_ALLOWED","Método não permitido.",null),mapper);
                    return;
                }
                if (stream) {
                    res.addHeader("Vary","Origin");
                    if (!java.util.Collections.list(req.getHeaders("Origin")).equals(List.of(origin)) ||
                            preflight && !"GET".equals(req.getHeader("Access-Control-Request-Method"))) {
                        Errors.write(res,403,new Errors.Problem("FORBIDDEN","Origem inválida.",null),mapper);
                        return;
                    }
                    res.setHeader("Access-Control-Allow-Origin",origin);
                    if (preflight) {
                        res.setHeader("Access-Control-Allow-Methods","GET");
                        res.setStatus(204);
                    } else chain.doFilter(req,res);
                    return;
                }
            }
            if (path.startsWith("/cash-register/") || path.startsWith("/store/") || path.startsWith("/orders") || path.startsWith("/kitchen/")) res.setHeader("Cache-Control", "private, no-store");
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
                    if (path.equals("/orders") || path.startsWith("/orders/") || path.startsWith("/kitchen/")) {
                        var error=operationPath(req);
                        if (error!=null) {
                            Errors.write(res,error.code().equals("NOT_FOUND")?404:405,error,mapper);
                            return;
                        }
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

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Batches.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.catalog.Sales;
import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.StoreInput;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;
import br.com.comanda.catalog.PizzaPricing.Choice;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.stereotype.Service;

@Service
record Batches(Orders orders, Sales sales,org.springframework.jdbc.core.JdbcTemplate db) {
    record Line(UUID productId,Integer quantity,String expectedUnitPrice,String notes,
                @JsonInclude(JsonInclude.Include.NON_NULL) Choice pizza) {
        Line(UUID id,Integer quantity,String price,String notes) { this(id,quantity,price,notes,null); }
    }
    record Batch(Long version,List<Line> items) {
        void validate() {
            Commands.revision(version);
            if (items==null || items.isEmpty() || items.size()>50) throw ApiFailure.invalid("items");
            for (var line:items) {
                if (line.productId==null || line.quantity==null || line.quantity<1 || line.quantity>999 ||
                        line.expectedUnitPrice==null) throw ApiFailure.invalid("items");
                if (line.pizza==null) StoreInput.decimal(line.expectedUnitPrice,false);
                else {
                    line.pizza.validate();
                    if (!line.expectedUnitPrice.matches("(0|[1-9][0-9]{0,13})[.][0-9]{2}") ||
                            line.expectedUnitPrice.equals("0.00") ||
                            new BigDecimal(line.expectedUnitPrice).compareTo(new BigDecimal("21999999999999.78"))>0)
                        throw ApiFailure.invalid("expectedUnitPrice");
                }
                if (line.notes!=null) StoreInput.text(line.notes,"notes",250);
            }
        }
    }

    static BigDecimal total(Line line,BigDecimal price) {
        if (!price.toPlainString().equals(line.expectedUnitPrice))
            throw new ApiFailure(409,"PRICE_CHANGED","O preço mudou. Revise os valores.");
        return price.multiply(BigDecimal.valueOf(line.quantity));
    }

    static BigDecimal accumulate(BigDecimal subtotal,BigDecimal batch) {
        var sum=subtotal.add(batch);
        if (sum.compareTo(new BigDecimal("999999999999999999.99"))>0)
            throw new ApiFailure(409,"ORDER_LIMIT_EXCEEDED","Limite da comanda excedido.");
        return sum;
    }

    Object send(Commands.Context ctx,UUID target,Batch batch) {
        UUID tenant=ctx.tenant(), id=UUID.randomUUID();
        var order=orders.lock(ctx,target,batch.version,false);
        if (!order.status().equals("OPEN")) throw Commands.invalidState();
        var products=sales.lock(tenant,batch.items.stream().map(l->new Sales.Request(l.productId,l.pizza)).toList());
        var lines=new ArrayList<br.com.comanda.shared.Signal.Line>();
        var ids=new ArrayList<UUID>();
        var rows=new ArrayList<Object[]>();
        var flavors=new ArrayList<Object[]>();
        var options=new ArrayList<Object[]>();
        var amount=BigDecimal.ZERO;
        for (var line:batch.items) {
            var resolved=products.get(ids.size());
            var product=resolved.product();
            var pizza=resolved.quote();
            var price=pizza==null?product.price():pizza.unit();
            if (pizza!=null && !pizza.rule().equals(line.pizza.expectedPricingRule()))
                throw new ApiFailure(409,"PRICE_CHANGED","A regra mudou. Confira a pizza.");
            var value=total(line,price);
            amount=amount.add(value);
            UUID item=UUID.randomUUID();
            ids.add(item);
            lines.add(new br.com.comanda.shared.Signal.Line(item,product.destination()));
            rows.add(new Object[]{tenant,item,id,line.productId,product.variant(),product.name(),price,
                    line.quantity,value,product.destination(),line.notes,pizza==null?"SIMPLE":"PIZZA",
                    pizza==null?null:line.pizza.sizeId(),pizza==null?null:pizza.sizeName(),pizza==null?null:pizza.rule(),
                    pizza==null?price:pizza.base(),pizza==null?BigDecimal.ZERO:pizza.extras(),
                    pizza==null?0:pizza.flavors().size(),pizza==null?0:pizza.options().size()});
            if (pizza!=null) {
                int position=0;
                for (var part:pizza.flavors()) flavors.add(new Object[]{tenant,item,line.productId,part.id(),part.name(),
                        part.price(),pizza.flavors().size(),++position});
                position=0;
                for (var part:pizza.options()) options.add(new Object[]{tenant,item,line.productId,part.id(),part.name(),
                        part.price(),part.kind(),pizza.options().size(),++position});
            }
        }
        var subtotal=accumulate(orders.subtotal(tenant,target),amount);

        var sent=db.queryForObject("""
                insert into order_batch(tenant_id,id,order_id,sent_by) values (?,?,?,?) returning sent_at
                """,Timestamp.class,tenant,id,target,ctx.actor()).toInstant();
        db.batchUpdate("""
                insert into order_item(tenant_id,id,batch_id,product_id,product_variant_id,product_name_snapshot,
                  unit_price_snapshot,quantity,total_price_snapshot,destination_snapshot,notes,item_type,
                  pizza_size_id,size_name_snapshot,pricing_rule_snapshot,base_price_snapshot,addons_price_snapshot,flavor_count,option_count)
                values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
                """,rows);
        if (!flavors.isEmpty()) db.batchUpdate("""
                insert into order_item_flavor(tenant_id,order_item_id,product_id,flavor_id,flavor_name_snapshot,
                  flavor_price_snapshot,fraction_numerator,fraction_denominator,position) values (?,?,?,?,?,?,1,?,?)
                """,flavors);
        if (!options.isEmpty()) db.batchUpdate("""
                insert into order_item_addon(tenant_id,order_item_id,product_id,option_id,option_name_snapshot,
                  option_price_snapshot,option_kind_snapshot,option_count,position) values (?,?,?,?,?,?,?,?,?)
                """,options);
        db.update("update customer_order set version=version+1 where tenant_id=? and id=?",tenant,target);
        orders.audit().record(ctx.audit(),tenant,"ORDER_BATCH",id,"BATCH_SENT",Map.of("orderId",target,
                "lineCount",rows.size(),"total",amount.toPlainString(),"version",Map.of("before",batch.version,"after",batch.version+1)));
        orders.events().publishEvent(br.com.comanda.shared.Signal.batch(tenant,target,id,sent,lines));
        var result=order.state("OPEN",batch.version+1);
        result.putAll(Map.of("batchId",id,"itemIds",ids,"sentAt",sent,"subtotal",subtotal.toPlainString()));
        return result;
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Commands.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.audit.Audit;
import br.com.comanda.identity.Account;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.StoreCommands;
import java.util.*;
import java.util.function.Function;
import org.postgresql.util.PSQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public record Commands(StoreCommands store, Idempotency keys) {
    public record Context(UUID tenant, Audit.Command audit) {
        public UUID actor() { return audit.actor(); }
    }

    public Object run(Account actor,String operation,UUID target,Idempotency.Request<?> request,int status,
                      Function<Context,?> work) {
        return run(actor,operation,target,request,status,work,()->{});
    }

    public Object run(Account actor,String operation,UUID target,Idempotency.Request<?> request,int status,
                      Function<Context,?> work,Runnable replay) {
        var reservation=keys.prepare(actor.tenantId(),actor.id(),operation,target,request);
        var ctx=new Context(actor.tenantId(),new Audit.Command(actor.id(),actor.role(),UUID.randomUUID()));
        try {
            return store.write(actor,null,() -> {
                actor.checkExpiry();
                return keys.execute(reservation,actor::checkExpiry,status,() -> work.apply(ctx),replay);
            },true);
        } catch (DataIntegrityViolationException e) {
            if (e.getMostSpecificCause() instanceof PSQLException pg && "23505".equals(pg.getSQLState())
                    && pg.getServerErrorMessage()!=null) {
                String name=pg.getServerErrorMessage().getConstraint();
                if ("uq_active_table_order".equals(name)) throw Orders.alreadyOpen();
                if ("uq_open_shift".equals(name)) throw new ApiFailure(409,"SHIFT_ALREADY_OPEN","Já existe um turno aberto.");
            }
            throw e;
        }
    }

    public static void revision(Long value) {
        if (value==null || value<0 || value>9007199254740991L) throw ApiFailure.invalid("version");
    }

    public static ApiFailure invalidState() {
        return new ApiFailure(409,"INVALID_TRANSITION","A situação atual não permite esta ação.");
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Items.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.audit.Audit;
import br.com.comanda.identity.Account;
import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.*;
import jakarta.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public record Items(Commands commands,JdbcTemplate db,Audit audit,org.springframework.context.ApplicationEventPublisher events) {
    public enum Step {
        START("PENDING","IN_PROGRESS","started","b.sent_at","ITEM_STARTED"),
        READY("IN_PROGRESS","READY","ready","i.started_at","ITEM_READY"),
        DELIVER("READY","DELIVERED","delivered","i.ready_at","ITEM_DELIVERED");

        final String from,to,column,previous,event;
        Step(String from,String to,String column,String previous,String event) {
            this.from=from; this.to=to; this.column=column; this.previous=previous; this.event=event;
        }
    }

    @PostMapping(value="/orders/items/{id}/deliver",consumes="application/json")
    Object deliver(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var request=commands.keys().read(http,OrderController.Revision.class);
        UUID target=StoreInput.uuid(id);
        Commands.revision(request.body().version());
        return commands.run(actor,"DELIVER_ITEM",target,request,200,c->advance(c,target,request.body().version(),Step.DELIVER));
    }

    public Object advance(Commands.Context ctx,UUID id,long version,Step step) {
        var rows=db.queryForList("""
                update order_item i set production_status=?,version=version+1,
                %1$s_by=?,%1$s_at=greatest(clock_timestamp(),%2$s)
                from order_batch b where b.id=i.batch_id and b.tenant_id=i.tenant_id
                and i.tenant_id=? and i.id=? and i.version=? and i.production_status=?
                returning b.order_id,i.destination_snapshot,i.batch_id,i.%1$s_at as changed
                """.formatted(step.column,step.previous),step.to,ctx.actor(),ctx.tenant(),id,version,step.from);
        if (rows.isEmpty()) {
            long current=db.queryForList("select version from order_item where tenant_id=? and id=?",
                    Long.class,ctx.tenant(),id).stream().findFirst().orElseThrow(ApiFailure::missing);
            StoreCommands.check(current,version);
            throw Commands.invalidState();
        }
        var row=rows.getFirst();
        events.publishEvent(br.com.comanda.shared.Signal.item(ctx.tenant(),step.event,(UUID)row.get("order_id"),
                id,(String)row.get("destination_snapshot"),((Timestamp)row.get("changed")).toInstant()));
        audit.record(ctx.audit(),ctx.tenant(),"ORDER_ITEM",id,step.event,Map.of("batchId",row.get("batch_id"),
                "productionStatus",Map.of("before",step.from,"after",step.to),"version",Map.of("before",version,"after",version+1)));
        return Map.of("itemId",id,"productionStatus",step.to,"version",version+1,"changedAt",((Timestamp)row.get("changed")).toInstant());
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/OrderController.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.identity.Account;
import br.com.comanda.shared.ApiFailure;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping(value="/orders",consumes="application/json")
record OrderController(Commands commands,Orders orders,Batches batches) {
    record Open(String serviceType, UUID tableId, String customerLabel) {}
    public record Revision(Long version) {}
    record Cancel(Long version,String reason) {}

    @PostMapping
    Object open(@AuthenticationPrincipal Account actor,HttpServletRequest http) {
        var request=commands.keys().read(http,Open.class);
        var body=request.body();
        if ("TABLE".equals(body.serviceType) && body.tableId!=null && body.customerLabel==null ||
                "COUNTER".equals(body.serviceType) && body.tableId==null && body.customerLabel!=null) {
            if (body.customerLabel!=null) text(body.customerLabel,"customerLabel",80);
            return commands.run(actor,"OPEN_ORDER",null,request,201,c->orders.open(c,body.tableId,body.customerLabel));
        }
        throw ApiFailure.invalid("serviceType");
    }

    @PostMapping("/{id}/batches")
    Object send(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        UUID target=uuid(id);
        var request=commands.keys().read(http,Batches.Batch.class);
        request.body().validate();
        return commands.run(actor,"SEND_BATCH",target,request,201,c->batches.send(c,target,request.body()));
    }

    @PostMapping("/{id}/{action:closing|reopen}")
    Object change(@AuthenticationPrincipal Account actor,@PathVariable String id,@PathVariable String action,HttpServletRequest http) {
        UUID target=uuid(id);
        var request=commands.keys().read(http,Revision.class);
        Commands.revision(request.body().version);
        boolean closing=action.equals("closing");
        return commands.run(actor,closing?"REQUEST_BILL":"REOPEN_ORDER",target,request,200,
                c->orders.change(c,orders.lock(c,target,request.body().version,true),closing?"CLOSING":"OPEN",null));
    }

    @PostMapping("/{id}/cancel")
    Object cancel(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        UUID target=uuid(id);
        var request=commands.keys().read(http,Cancel.class);
        var body=request.body();
        Commands.revision(body.version);
        if (body.reason==null) throw ApiFailure.invalid("reason");
        text(body.reason,"reason",250);
        return commands.run(actor,"CANCEL_EMPTY_ORDER",target,request,200,
                c->orders.change(c,orders.lock(c,target,body.version,true),"CANCELLED",body.reason));
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/OrderViews.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.identity.Account;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.StoreInput;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.*;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

@RestController
public class OrderViews {
    private final NamedParameterJdbcTemplate db;
    private final tools.jackson.databind.ObjectMapper mapper;
    OrderViews(NamedParameterJdbcTemplate db,tools.jackson.databind.ObjectMapper mapper) { this.db=db; this.mapper=mapper; }

    @GetMapping("/orders/tables")
    Object tables(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        var page=Listing.parse(db,actor.tenantId(),query,"state");
        String state="case when o.id is null then 'FREE' when o.status='OPEN' then 'OCCUPIED' else 'CLOSING' end";
        return page.list("select t.id as \"tableId\",t.label,t.capacity,o.id as \"orderId\",o.number,"+state+" as state ","""
                from dining_table t left join customer_order o on t.tenant_id=o.tenant_id and t.id=o.table_id
                and o.service_type='TABLE' and o.status in ('OPEN','CLOSING') where t.tenant_id=:tenant and t.active
                """+page.filter("state","FREE|OCCUPIED|CLOSING",state),"t.label,t.id");
    }

    private static final String SUMMARY="""
            select o.id as "orderId",o.number,o.status,o.version,o.opened_at as "openedAt",
            o.service_type as "serviceType",t.label as "tableLabel",o.customer_label as "customerLabel"
            """;
    private static final String TABLE=" left join dining_table t on t.tenant_id=o.tenant_id and t.id=o.table_id ";

    @GetMapping("/orders")
    Object list(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        var page=Listing.parse(db,actor.tenantId(),query,"serviceType","status");
        String from=" from customer_order where tenant_id=:tenant and status in ('OPEN','CLOSING')"+
                page.filter("serviceType","TABLE|COUNTER","service_type")+page.filter("status","OPEN|CLOSING","status");
        return page.result("with orders as materialized (select *"+from+
                " order by opened_at,id limit :size offset :offset) "+SUMMARY+"""
                ,cast(coalesce(sum(i.total_price_snapshot),0.00) as text) as subtotal from orders o
                """+TABLE+"""
                left join order_batch b on b.tenant_id=o.tenant_id and b.order_id=o.id
                left join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                group by o.id,o.number,o.status,o.version,o.opened_at,o.service_type,t.label,o.customer_label
                order by o.opened_at,o.id
                """,from);
    }

    public Map<String,Object> consumption(Account actor,String id,MultiValueMap<String,String> query) {
        StoreInput.noQuery(query);
        var page=Listing.parse(db,actor.tenantId(),query);
        page.params().put("id",StoreInput.uuid(id));
        var order=page.rows(SUMMARY+",o.service_fee_applied as \"serviceFeeApplied\",cast(o.service_fee_percentage_snapshot as text) as \"serviceFeePercentage\",cast(coalesce(o.service_fee_amount_snapshot,0.00) as text) as \"serviceFeeAmount\" from customer_order o"+TABLE+"where o.tenant_id=:tenant and o.id=:id")
                .stream().findFirst().orElseThrow(ApiFailure::missing);
        var rows=page.rows("""
                select b.id as "batchId",b.sent_at as "sentAt",i.id as "itemId",i.product_name_snapshot as "productName",
                i.item_type as "itemType",
                case when i.item_type='PIZZA' then cast(json_build_object('sizeName',i.size_name_snapshot,
                    'pricingRule',i.pricing_rule_snapshot,'basePrice',cast(i.base_price_snapshot as text),
                    'addonsPrice',cast(i.addons_price_snapshot as text),
                    'flavors',(select json_agg(json_build_object('name',f.flavor_name_snapshot,
                        'fractionNumerator',f.fraction_numerator,'fractionDenominator',f.fraction_denominator,'price',cast(f.flavor_price_snapshot as text))
                        order by f.position) from order_item_flavor f where f.tenant_id=i.tenant_id and f.order_item_id=i.id),
                    'options',coalesce((select json_agg(json_build_object('kind',a.option_kind_snapshot,'name',a.option_name_snapshot,'price',cast(a.option_price_snapshot as text))
                        order by a.position) from order_item_addon a where a.tenant_id=i.tenant_id and a.order_item_id=i.id),'[]'))
                    as text) end as pizza,
                i.quantity,i.notes,i.destination_snapshot as destination,cast(i.unit_price_snapshot as text) as "unitPrice",
                cast(i.total_price_snapshot as text) as "totalPrice",i.production_status as "productionStatus",i.version
                from order_batch b join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                where b.tenant_id=:tenant and b.order_id=:id order by b.sent_at,b.id,i.id
                """);
        rows.forEach(row->row.computeIfPresent("pizza",(k,v)->mapper.readTree((String)v)));
        rows.forEach(row->row.remove("pizza",null));
        order.put("items",rows);
        order.put("subtotal",rows.stream().map(row->new BigDecimal((String)row.get("totalPrice")))
                .reduce(new BigDecimal("0.00"),BigDecimal::add).toPlainString());
        return order;
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Orders.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.audit.Audit;
import br.com.comanda.ordering.Commands.Context;
import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.StoreCommands;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public record Orders(JdbcTemplate db, Audit audit, org.springframework.context.ApplicationEventPublisher events) {
    public record Order(UUID id,String number,UUID table,String status,long version) {
        public String type() { return table==null?"COUNTER":"TABLE"; }
        public Map<String,Object> state(String next,long revision) {
            return new HashMap<>(Map.of("orderId",id,"number",number,"status",next,"version",revision));
        }
    }

    static ApiFailure alreadyOpen() {
        return new ApiFailure(409,"TABLE_IN_USE","Esta mesa já possui uma comanda aberta.");
    }

    static boolean hasActiveOrder(JdbcTemplate db,UUID tenant,UUID table) {
        return db.queryForObject("""
                select exists(select from customer_order where tenant_id=? and table_id=?
                and service_type='TABLE' and status in ('OPEN','CLOSING'))
                """,Boolean.class,tenant,table);
    }

    private boolean lockTable(UUID tenant,UUID table) {
        return db.queryForList("select active from dining_table where tenant_id=? and id=? for update",
                Boolean.class,tenant,table).stream().findFirst().orElseThrow(ApiFailure::missing);
    }

    Object open(Context ctx,UUID table,String label) {
        if (table!=null) {
            if (!lockTable(ctx.tenant(),table)) throw new ApiFailure(409,"TABLE_INACTIVE","Mesa inativa.");
            if (hasActiveOrder(db,ctx.tenant(),table)) throw alreadyOpen();
        }
        UUID id=UUID.randomUUID();
        for (int attempt=0;attempt<8;attempt++) {
            String number=String.valueOf(ThreadLocalRandom.current().nextInt(100000000,1000000000));
            Order order=new Order(id,number,table,"OPEN",0);
            if (!db.queryForList("""
                    insert into customer_order(id,tenant_id,number,service_type,table_id,customer_label,opened_by)
                    values (?,?,?,?,?,?,?) on conflict (tenant_id,number) do nothing returning id
                    """,UUID.class,id,ctx.tenant(),number,order.type(),table,label,ctx.actor()).isEmpty()) {
                event(ctx,order,"OPEN","ORDER_OPENED",null);
                return order.state("OPEN",0);
            }
        }
        throw new ApiFailure(503,"UNAVAILABLE","Tente novamente.");
    }

    public Order lock(Context ctx,UUID id,long version,boolean includeTable) {
        return validate(acquire(ctx,id,includeTable),version);
    }

    public Order acquire(Context ctx,UUID id,boolean includeTable) {
        UUID table=null;
        if (includeTable) {
            var rows=db.queryForList("select table_id from customer_order where tenant_id=? and id=?",UUID.class,ctx.tenant(),id);
            if (rows.isEmpty()) return null;
            table=rows.getFirst();
            if (table!=null) lockTable(ctx.tenant(),table);
        }
        Order order=db.query("""
                select number,table_id,status,version from customer_order where tenant_id=? and id=? for update
                """,(rs,n)->new Order(id,rs.getString(1),rs.getObject(2,UUID.class),rs.getString(3),rs.getLong(4)),
                ctx.tenant(),id).stream().findFirst().orElseThrow(ApiFailure::missing);
        if (includeTable && !Objects.equals(order.table,table)) throw Commands.invalidState();
        return order;
    }

    public Order validate(Order order,long version) {
        if (order==null) throw ApiFailure.missing();
        StoreCommands.check(order.version,version);
        if (!List.of("OPEN","CLOSING").contains(order.status)) throw Commands.invalidState();
        return order;
    }

    public BigDecimal subtotal(UUID tenant, UUID order) {
        return db.queryForObject("""
                select coalesce(sum(i.total_price_snapshot),0.00) from order_batch b
                join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                where b.tenant_id=? and b.order_id=?
                """,BigDecimal.class,tenant,order);
    }

    Object change(Context ctx,Order order,String next,String reason) {
        if (next.equals(order.status)) throw Commands.invalidState();
        if ("CLOSING".equals(next) && subtotal(ctx.tenant(),order.id).signum()==0) throw Commands.invalidState();
        if ("CANCELLED".equals(next) && subtotal(ctx.tenant(),order.id).signum()!=0) throw Commands.invalidState();
        if (db.queryForObject("select exists(select from payment where tenant_id=? and order_id=?)",
                Boolean.class,ctx.tenant(),order.id)) throw Commands.invalidState();
        return transition(ctx,order,next,reason);
    }

    public record ServiceFee(boolean applied,BigDecimal percentage,BigDecimal amount) {}

    public ServiceFee fee(Context ctx,UUID order) {
        return db.query("""
                select service_fee_applied,service_fee_percentage_snapshot,service_fee_amount_snapshot
                from customer_order where tenant_id=? and id=? and service_fee_applied is not null
                """,(rs,n)->new ServiceFee(rs.getBoolean(1),rs.getBigDecimal(2),rs.getBigDecimal(3)),
                ctx.tenant(),order).stream().findFirst().orElse(null);
    }

    public List<UUID> pending(Context ctx,UUID order,BigDecimal subtotal) {
        List<UUID> pending=new ArrayList<>();
        var values=db.query("""
                select i.id,i.production_status,i.total_price_snapshot from order_item i
                join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                where b.tenant_id=? and b.order_id=? order by i.id for update of i
                """,(rs,n)->{
            if (Set.of("PENDING","IN_PROGRESS").contains(rs.getString(2))) pending.add(rs.getObject(1,UUID.class));
            return rs.getBigDecimal(3);
        },ctx.tenant(),order);
        if (values.stream().reduce(BigDecimal.ZERO,BigDecimal::add).compareTo(subtotal)!=0) throw Commands.invalidState();
        return pending;
    }

    public Map<String,Object> settle(Context ctx,Order order,ServiceFee fee,boolean end,java.sql.Timestamp at) {
        String next=end?"CLOSED":"CLOSING";
        db.update("""
                update customer_order set status=?,version=version+1,service_fee_applied=?,
                service_fee_percentage_snapshot=?,service_fee_amount_snapshot=?,closed_by=?,
                closed_at=case when ? then greatest(clock_timestamp(),opened_at,?) end where tenant_id=? and id=?
                """,next,fee.applied,fee.percentage,fee.amount,end?ctx.actor():null,end,at,ctx.tenant(),order.id);
        if (end) event(ctx,order,next,"ORDER_CLOSED",null);
        return order.state(next,order.version+1);
    }

    private Map<String,Object> transition(Context ctx,Order order,String next,String reason) {
        boolean end=next.equals("CLOSED") || next.equals("CANCELLED");
        db.update("""
                update customer_order set status=?,version=version+1,cancellation_reason=?,closed_by=?,
                closed_at=case when ? then greatest(clock_timestamp(),opened_at) end where tenant_id=? and id=?
                """,next,reason,end?ctx.actor():null,end,ctx.tenant(),order.id);
        event(ctx,order,next,switch(next) {
            case "OPEN" -> "ORDER_REOPENED";
            case "CLOSING" -> "BILL_REQUESTED";
            case "CANCELLED" -> "EMPTY_ORDER_CANCELLED";
            case "CLOSED" -> "ORDER_CLOSED";
            default -> throw new IllegalStateException();
        },reason);
        return order.state(next,order.version+1);
    }

    private void event(Context ctx,Order order,String next,String action,String reason) {
        var changes=new HashMap<String,Object>();
        changes.put("serviceType",order.type());
        if (order.table!=null) changes.put("tableId",order.table);
        boolean opening="ORDER_OPENED".equals(action);
        changes.put("status",opening?next:Map.of("before",order.status,"after",next));
        changes.put("version",opening?0:Map.of("before",order.version,"after",order.version+1));
        events.publishEvent(br.com.comanda.shared.Signal.order(ctx.tenant(),action,order.id));
        audit.record(ctx.audit(),ctx.tenant(),"CUSTOMER_ORDER",order.id,action,changes,reason);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Tables.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.shared.ApiFailure;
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

    private final org.springframework.context.ApplicationEventPublisher events;

    Tables(StoreCommands commands, org.springframework.context.ApplicationEventPublisher events) {
        super(commands,"dining_table","r.label,r.capacity,r.created_at as \"createdAt\",r.updated_at as \"updatedAt\"",
                "","label","TABLE","label","capacity","active","version");
        this.events=events;
    }

    protected void validateCreate(Create input) { text(input.label,"label",50); }
    protected void validateUpdate(Update input) { text(input.label,"label",50); }

    protected void transition(UUID tenant, UUID id, boolean active, Map<String,Object> current) {
        if (!active && Orders.hasActiveOrder(commands.jdbc(),tenant,id))
            throw new ApiFailure(409,"TABLE_IN_USE","Encerre a comanda antes de desativar a mesa.");
        super.transition(tenant,id,active,current);
        signal(tenant,active?"TABLE_ACTIVATED":"TABLE_DEACTIVATED",id);
    }

    protected void insert(UUID tenant, UUID id, Create input, String ignored) {
        commands.jdbc().update("insert into dining_table (tenant_id,id,label,capacity) values (?,?,?,?)",
                tenant,id,input.label,input.capacity);
        signal(tenant,"TABLE_CREATED",id);
    }

    protected boolean unchanged(Update input, Map<String,Object> row) {
        return input.label.equals(row.get("label")) && input.capacity.equals(row.get("capacity"));
    }

    protected void update(UUID tenant, UUID id, Update input, Map<String,Object> current) {
        commands.jdbc().update("""
                update dining_table set label=?,capacity=?,version=version+1,updated_at=clock_timestamp()
                where tenant_id=? and id=?
                """,input.label,input.capacity,tenant,id);
        if (!input.label.equals(current.get("label"))) {
            signal(tenant,"TABLE_LABEL_CHANGED",id);
            if (commands.jdbc().queryForObject("""
                    select exists(select 1 from customer_order o
                    join order_batch b on b.tenant_id=o.tenant_id and b.order_id=o.id
                    join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                    where o.tenant_id=? and o.table_id=? and i.production_status in ('PENDING','IN_PROGRESS'))
                    """,Boolean.class,tenant,id)) signal(tenant,"QUEUE_LABEL_CHANGED",null);
        } else if (Boolean.TRUE.equals(current.get("active"))) signal(tenant,"TABLE_UPDATED",id);
    }

    private void signal(UUID tenant,String type,UUID id) {
        events.publishEvent(br.com.comanda.shared.Signal.table(tenant,type,id));
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/Idempotency.java

~~~~~~java
package br.com.comanda.shared;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.security.*;
import java.util.*;
import java.util.function.Supplier;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.*;

@Service
public record Idempotency(JdbcTemplate jdbc, ObjectMapper mapper) {
    public record Request<T>(UUID key, T body) {}
    public record Reservation(UUID tenant, UUID actor, String operation, UUID key, byte[] hash) {}

    public <T> Request<T> read(HttpServletRequest http, Class<T> type) {
        if (http.getContentType()==null || !http.getContentType().matches("(?i)application/json(?:\\s*;\\s*charset=utf-8)?"))
            throw new ApiFailure(415,"UNSUPPORTED_MEDIA_TYPE","Envie os dados em JSON.");
        var headers = Collections.list(http.getHeaders("Idempotency-Key"));
        if (headers.size()!=1 || !headers.getFirst().matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}")
                || http.getQueryString()!=null || !http.getParameterMap().isEmpty()) throw ApiFailure.invalid("request");
        try {
            int limit=128*1024;
            byte[] bytes=http.getInputStream().readNBytes(limit+1);
            if (bytes.length>limit) throw new ApiFailure(413,"PAYLOAD_TOO_LARGE","Envie menos dados.");
            var raw=java.nio.charset.StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString();
            JsonNode tree=mapper.readTree(raw);
            if (!tree.isObject()) throw ApiFailure.invalid("request");
            validate(tree);
            return new Request<>(UUID.fromString(headers.getFirst()),mapper.treeToValue(tree,type));
        } catch (IOException | tools.jackson.core.JacksonException | IllegalArgumentException ex) {
            throw ApiFailure.invalid("request");
        }
    }

    public static void validate(JsonNode node) {
        if (node.isFloatingPointNumber()) throw ApiFailure.invalid("request");
        if (node.isNull()) throw ApiFailure.invalid("request");
        if (node.isObject()) {
            for (var entry:node.properties()) {
                if (entry.getKey().endsWith("Id") && (!entry.getValue().isString() ||
                        !entry.getValue().asString().matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}")))
                    throw ApiFailure.invalid(entry.getKey());
                if (entry.getKey().endsWith("Ids")) {
                    if (!entry.getValue().isArray()) throw ApiFailure.invalid(entry.getKey());
                    for (var id:entry.getValue())
                        if (!id.isString() || !id.asString().matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}"))
                            throw ApiFailure.invalid(entry.getKey());
                }
                validate(entry.getValue());
            }
        } else if (node.isArray()) node.forEach(Idempotency::validate);
    }

    // Somente records tipados, com ordem de componentes fixa e UUIDs normalizados.
    private record Payload(String operation, UUID target, Object body) {}
    public Reservation prepare(UUID tenant, UUID actor, String operation, UUID target, Request<?> request) {
        try {
            byte[] bytes=mapper.writeValueAsBytes(new Payload(operation,target,request.body()));
            return new Reservation(tenant,actor,operation,request.key(),MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    public ResponseEntity<JsonNode> execute(Reservation r, Runnable authorize, int status, Supplier<?> work) {
        return execute(r,authorize,status,work,()->{});
    }

    public ResponseEntity<JsonNode> execute(Reservation r,Runnable authorize,int status,Supplier<?> work,Runnable replay) {
        UUID id=UUID.randomUUID();
        int inserted=jdbc.update("""
                insert into idempotency_record(id,tenant_id,actor_id,operation,idempotency_key,request_hash)
                values (?,?,?,?,?,?) on conflict (tenant_id,actor_id,operation,idempotency_key) do nothing
                """,id,r.tenant,r.actor,r.operation,r.key,r.hash);
        authorize.run();
        if (inserted==0) {
            replay.run();
            authorize.run();
            var row=jdbc.queryForMap("""
                    select request_hash,response_status,response_body::text from idempotency_record
                    where tenant_id=? and actor_id=? and operation=? and idempotency_key=?
                    """,r.tenant,r.actor,r.operation,r.key);
            if (!Arrays.equals(r.hash,(byte[])row.get("request_hash")))
                throw new ApiFailure(409,"IDEMPOTENCY_CONFLICT","Esta chave já foi usada para outra ação.");
            return ResponseEntity.status((int)row.get("response_status")).body(mapper.readTree((String)row.get("response_body")));
        }
        String json=mapper.writeValueAsString(Objects.requireNonNull(work.get()));
        authorize.run();
        if (jdbc.update("update idempotency_record set response_status=?,response_body=?::jsonb where tenant_id=? and id=?",
                status,json,r.tenant,id)!=1) throw new IllegalStateException();
        return ResponseEntity.status(status).body(mapper.readTree(json));
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/Signal.java

~~~~~~java
package br.com.comanda.shared;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.*;

public record Signal(UUID tenant, Set<Channel> channels, Change change) {
    public enum Channel { S, K, C }
    public record Line(UUID itemId, String destination) {}
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Change(UUID eventId, String type, Instant occurredAt, UUID orderId, UUID batchId,
                         List<Line> items, UUID itemId, String destination, UUID tableId) {}

    public static Signal order(UUID tenant, String type, UUID order) {
        return new Signal(tenant, type.equals("SHIFT_MOVEMENT_RECORDED") ? Set.of(Channel.C) : Set.of(Channel.S,Channel.C),
                new Change(UUID.randomUUID(),type,Instant.now(),order,null,null,null,null,null));
    }

    public static Signal batch(UUID tenant, UUID order, UUID batch, Instant sent, List<Line> items) {
        return new Signal(tenant,Set.of(Channel.values()),new Change(UUID.randomUUID(),"ORDER_BATCH_SENT",
                sent,order,batch,List.copyOf(items),null,null,null));
    }

    public static Signal item(UUID tenant, String type, UUID order, UUID item, String destination, Instant changed) {
        return new Signal(tenant,type.equals("ITEM_DELIVERED") ? Set.of(Channel.S,Channel.C) : Set.of(Channel.values()),
                new Change(UUID.randomUUID(),type,changed,order,null,null,item,destination,null));
    }

    public static Signal table(UUID tenant, String type, UUID table) {
        var channels = switch (type) {
            case "QUEUE_LABEL_CHANGED" -> Set.of(Channel.K);
            case "TABLE_LABEL_CHANGED" -> Set.of(Channel.S,Channel.C);
            default -> Set.of(Channel.S);
        };
        return new Signal(tenant,channels,new Change(UUID.randomUUID(),type,Instant.now(),null,null,null,null,null,table));
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/StrictJson.java

~~~~~~java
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

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/Settings.java

~~~~~~java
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
record Settings(StoreCommands commands,org.springframework.context.ApplicationEventPublisher events) {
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
            if (!input.serviceFeePercentage.equals(row.get("serviceFeePercentage"))
                    || !input.allowWaiterCloseOrder.equals(row.get("allowWaiterCloseOrder")))
                events.publishEvent(br.com.comanda.shared.Signal.order(tenant,"CHECKOUT_SETTINGS_CHANGED",null));
            return after;
        });
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/StoreCommands.java

~~~~~~java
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
            "uq_table_label","TABLE_CONFLICT","uq_category_name","CATEGORY_CONFLICT","uq_product_name","PRODUCT_CONFLICT",
            "uq_size_name","SIZE_CONFLICT","uq_flavor_name","FLAVOR_CONFLICT","uq_option_name","OPTION_CONFLICT");

    public <T> T write(Account actor, UUID accountTarget, Supplier<T> work) {
        return write(actor,accountTarget,work,false);
    }

    public <T> T write(Account actor, UUID accountTarget, Supplier<T> work, boolean boundLockWait) {
        try {
            return tx.execute(ignore -> {
                if (boundLockWait) jdbc.execute("set local lock_timeout='7s'");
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
            if (!after.containsKey(field)) continue;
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

## comanda-digital-backend/src/main/resources/db/migration/V4__ordering_and_basic_checkout.sql

~~~~~~sql
ALTER TABLE product_variant ADD UNIQUE (tenant_id,product_id,id);

CREATE TABLE customer_order (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    UNIQUE (tenant_id,id),
    number varchar(9) NOT NULL CHECK (number ~ '^[0-9]{9}$'),
    UNIQUE (tenant_id,number),
    service_type text NOT NULL,
    table_id uuid,
    FOREIGN KEY (tenant_id,table_id) REFERENCES dining_table(tenant_id,id),
    customer_label varchar(80),
    CHECK ((service_type='TABLE' AND table_id IS NOT NULL AND customer_label IS NULL)
        OR (service_type='COUNTER' AND table_id IS NULL AND customer_label IS NOT NULL AND btrim(customer_label)<>'')),
    status text NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN','CLOSING','CLOSED','CANCELLED')),
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
    opened_by uuid NOT NULL,
    FOREIGN KEY (tenant_id,opened_by) REFERENCES user_account(tenant_id,id),
    opened_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    closed_by uuid,
    FOREIGN KEY (tenant_id,closed_by) REFERENCES user_account(tenant_id,id),
    closed_at timestamptz,
    CHECK ((status IN ('CLOSED','CANCELLED')) = (closed_by IS NOT NULL)),
    CHECK ((closed_by IS NULL) = (closed_at IS NULL)),
    CHECK (closed_at >= opened_at),
    cancellation_reason varchar(250),
    CHECK ((status='CANCELLED') = (cancellation_reason IS NOT NULL) AND btrim(coalesce(cancellation_reason,'-'))<>'')
);
CREATE UNIQUE INDEX uq_active_table_order ON customer_order(tenant_id,table_id)
    WHERE service_type='TABLE' AND status IN ('OPEN','CLOSING');
CREATE INDEX active_order_page ON customer_order(tenant_id,opened_at,id) WHERE status IN ('OPEN','CLOSING');

CREATE TABLE order_batch (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    UNIQUE (tenant_id,id),
    order_id uuid NOT NULL,
    FOREIGN KEY (tenant_id,order_id) REFERENCES customer_order(tenant_id,id),
    sent_by uuid NOT NULL,
    FOREIGN KEY (tenant_id,sent_by) REFERENCES user_account(tenant_id,id),
    sent_at timestamptz NOT NULL DEFAULT clock_timestamp()
);
CREATE INDEX order_batches ON order_batch(tenant_id,order_id,sent_at,id);

CREATE TABLE order_item (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    UNIQUE (tenant_id,id),
    batch_id uuid NOT NULL,
    FOREIGN KEY (tenant_id,batch_id) REFERENCES order_batch(tenant_id,id),
    product_id uuid NOT NULL,
    FOREIGN KEY (tenant_id,product_id) REFERENCES product(tenant_id,id),
    product_variant_id uuid NOT NULL,
    FOREIGN KEY (tenant_id,product_id,product_variant_id) REFERENCES product_variant(tenant_id,product_id,id),
    product_name_snapshot varchar(150) NOT NULL CHECK (btrim(product_name_snapshot)<>''),
    unit_price_snapshot numeric(14,2) NOT NULL CHECK (unit_price_snapshot BETWEEN 0.01 AND 999999999999.99),
    quantity integer NOT NULL CHECK (quantity BETWEEN 1 AND 999),
    total_price_snapshot numeric(17,2) NOT NULL CHECK (total_price_snapshot=unit_price_snapshot*quantity),
    destination_snapshot text NOT NULL CHECK (destination_snapshot IN ('KITCHEN','BAR')),
    notes varchar(250) CHECK (btrim(notes)<>''),
    version bigint NOT NULL DEFAULT 0 CHECK (version >= 0),
    production_status text NOT NULL DEFAULT 'PENDING' CHECK (production_status IN ('PENDING','IN_PROGRESS','READY','DELIVERED')),
    started_at timestamptz,
    started_by uuid,
    FOREIGN KEY (tenant_id,started_by) REFERENCES user_account(tenant_id,id),
    CHECK ((started_at IS NULL) = (started_by IS NULL)),
    CHECK ((started_at IS NOT NULL) = (production_status <>'PENDING')),
    ready_at timestamptz,
    ready_by uuid,
    FOREIGN KEY (tenant_id,ready_by) REFERENCES user_account(tenant_id,id),
    CHECK ((ready_at IS NULL) = (ready_by IS NULL)),
    CHECK ((ready_at IS NOT NULL) = (production_status IN ('READY','DELIVERED'))),
    delivered_at timestamptz,
    delivered_by uuid,
    FOREIGN KEY (tenant_id,delivered_by) REFERENCES user_account(tenant_id,id),
    CHECK ((delivered_at IS NULL) = (delivered_by IS NULL)),
    CHECK ((delivered_at IS NOT NULL) = (production_status ='DELIVERED')),
    CHECK (ready_at >= started_at AND delivered_at >= ready_at)
);
CREATE INDEX batch_items ON order_item(tenant_id,batch_id,id);
CREATE INDEX production_queue ON order_item(tenant_id,destination_snapshot,batch_id,id)
    WHERE production_status IN ('PENDING','IN_PROGRESS');
CREATE INDEX ready_queue ON order_item(tenant_id,ready_at,id) WHERE production_status='READY';

CREATE TABLE payment (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    UNIQUE (tenant_id,id),
    order_id uuid NOT NULL,
    FOREIGN KEY (tenant_id,order_id) REFERENCES customer_order(tenant_id,id),
    CONSTRAINT uq_payment_single_order UNIQUE (tenant_id,order_id),
    received_by uuid NOT NULL,
    FOREIGN KEY (tenant_id,received_by) REFERENCES user_account(tenant_id,id),
    confirmed_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    method text NOT NULL CHECK (method IN ('CASH','PIX','CREDIT_CARD','DEBIT_CARD')),
    status text NOT NULL DEFAULT 'CONFIRMED' CHECK (status='CONFIRMED'),
    received_amount numeric(20,2) NOT NULL CHECK (received_amount BETWEEN 0.01 AND 999999999999999999.99),
    applied_amount numeric(20,2) NOT NULL,
    change_amount numeric(20,2) NOT NULL DEFAULT 0,
    CONSTRAINT ck_payment_v4_exact_amount CHECK (received_amount=applied_amount),
    CONSTRAINT ck_payment_v4_zero_change CHECK (change_amount=0)
);

CREATE TABLE idempotency_record (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL REFERENCES tenant(id),
    UNIQUE (tenant_id,id),
    actor_id uuid NOT NULL,
    FOREIGN KEY (tenant_id,actor_id) REFERENCES user_account(tenant_id,id),
    operation varchar(64) NOT NULL,
    idempotency_key uuid NOT NULL,
    UNIQUE (tenant_id,actor_id,operation,idempotency_key),
    request_hash bytea NOT NULL CHECK (octet_length(request_hash)=32),
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    response_status integer,
    response_body jsonb,
    CHECK ((response_status IS NULL AND response_body IS NULL) OR
        (response_status IS NOT NULL AND response_status IN (200,201)
         AND response_body IS NOT NULL AND jsonb_typeof(response_body)='object'))
);

CREATE FUNCTION protect_order_history() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_LEVEL='ROW' THEN
        IF ROW(OLD.id,OLD.tenant_id,OLD.batch_id,OLD.product_id,OLD.product_variant_id,OLD.product_name_snapshot,OLD.unit_price_snapshot,OLD.quantity,OLD.total_price_snapshot,OLD.destination_snapshot,OLD.notes)
            IS NOT DISTINCT FROM ROW(NEW.id,NEW.tenant_id,NEW.batch_id,NEW.product_id,NEW.product_variant_id,NEW.product_name_snapshot,NEW.unit_price_snapshot,NEW.quantity,NEW.total_price_snapshot,NEW.destination_snapshot,NEW.notes) THEN
            RETURN NEW;
        END IF;
    END IF;
    RAISE EXCEPTION 'Immutable order history';
END;
$$;
CREATE TRIGGER freeze_batch BEFORE UPDATE OR DELETE OR TRUNCATE ON order_batch
    FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();
CREATE TRIGGER freeze_payment BEFORE UPDATE OR DELETE OR TRUNCATE ON payment
    FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();
CREATE TRIGGER keep_item BEFORE DELETE OR TRUNCATE ON order_item
    FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();
CREATE TRIGGER freeze_snapshot BEFORE UPDATE ON order_item
    FOR EACH ROW EXECUTE FUNCTION protect_order_history();

~~~~~~

## comanda-digital-backend/src/main/resources/db/migration/V5__pizza_catalog_and_snapshots.sql

~~~~~~sql
ALTER TABLE product
    DROP CONSTRAINT product_type_check,
    ADD CONSTRAINT ck_product_type CHECK (type IN ('SIMPLE','PIZZA')),
    ADD CONSTRAINT uq_product_type UNIQUE (tenant_id,id,type);
ALTER TABLE product_variant
    ADD COLUMN product_type varchar(16) NOT NULL DEFAULT 'SIMPLE' CONSTRAINT ck_variant_simple CHECK (product_type='SIMPLE'),
    ADD CONSTRAINT fk_variant_simple FOREIGN KEY (tenant_id,product_id,product_type) REFERENCES product(tenant_id,id,type);

CREATE FUNCTION reject_catalog_move() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'Immutable catalog key';
END;
$$;
CREATE TRIGGER freeze_product_type BEFORE UPDATE OF type ON product
    FOR EACH ROW WHEN (OLD.type IS DISTINCT FROM NEW.type) EXECUTE FUNCTION reject_catalog_move();

CREATE TABLE pizza_size (
    id uuid CONSTRAINT pk_pizza_size PRIMARY KEY,
    tenant_id uuid NOT NULL CONSTRAINT fk_pizza_size_tenant REFERENCES tenant(id),
    product_id uuid NOT NULL,
    product_type varchar(16) NOT NULL DEFAULT 'PIZZA' CONSTRAINT ck_pizza_size_type CHECK (product_type='PIZZA'),
    name varchar(150) NOT NULL CONSTRAINT ck_pizza_size_name CHECK (btrim(name)<>''),
    max_flavors integer NOT NULL CONSTRAINT ck_size_max CHECK (max_flavors BETWEEN 1 AND 4),
    active boolean NOT NULL DEFAULT true,
    version bigint NOT NULL DEFAULT 0 CONSTRAINT ck_pizza_size_version CHECK (version>=0),
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    updated_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    CONSTRAINT uq_pizza_size_tenant UNIQUE (tenant_id,id),
    CONSTRAINT uq_pizza_size_product UNIQUE (tenant_id,product_id,id),
    CONSTRAINT fk_pizza_size_product FOREIGN KEY (tenant_id,product_id,product_type) REFERENCES product(tenant_id,id,type)
);
CREATE UNIQUE INDEX uq_size_name ON pizza_size(tenant_id,product_id,lower(name));
CREATE INDEX pizza_size_page ON pizza_size(tenant_id,product_id,name,id);
CREATE TRIGGER freeze_pizza_size BEFORE UPDATE ON pizza_size
    FOR EACH ROW WHEN (OLD.product_id IS DISTINCT FROM NEW.product_id)
    EXECUTE FUNCTION reject_catalog_move();

CREATE TABLE pizza_flavor (
    id uuid CONSTRAINT pk_pizza_flavor PRIMARY KEY,
    tenant_id uuid NOT NULL CONSTRAINT fk_pizza_flavor_tenant REFERENCES tenant(id),
    product_id uuid NOT NULL,
    product_type varchar(16) NOT NULL DEFAULT 'PIZZA' CONSTRAINT ck_pizza_flavor_type CHECK (product_type='PIZZA'),
    name varchar(150) NOT NULL CONSTRAINT ck_pizza_flavor_name CHECK (btrim(name)<>''),
    active boolean NOT NULL DEFAULT true,
    version bigint NOT NULL DEFAULT 0 CONSTRAINT ck_pizza_flavor_version CHECK (version>=0),
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    updated_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    CONSTRAINT uq_pizza_flavor_tenant UNIQUE (tenant_id,id),
    CONSTRAINT uq_pizza_flavor_product UNIQUE (tenant_id,product_id,id),
    CONSTRAINT fk_pizza_flavor_product FOREIGN KEY (tenant_id,product_id,product_type) REFERENCES product(tenant_id,id,type)
);
CREATE UNIQUE INDEX uq_flavor_name ON pizza_flavor(tenant_id,product_id,lower(name));
CREATE INDEX pizza_flavor_page ON pizza_flavor(tenant_id,product_id,name,id);
CREATE TRIGGER freeze_pizza_flavor BEFORE UPDATE ON pizza_flavor
    FOR EACH ROW WHEN (OLD.product_id IS DISTINCT FROM NEW.product_id)
    EXECUTE FUNCTION reject_catalog_move();

CREATE TABLE pizza_flavor_price (
    tenant_id uuid NOT NULL CONSTRAINT fk_flavor_price_tenant REFERENCES tenant(id),
    product_id uuid NOT NULL,
    flavor_id uuid NOT NULL,
    pizza_size_id uuid NOT NULL,
    active boolean NOT NULL DEFAULT true,
    price numeric(14,2) NOT NULL CONSTRAINT ck_flavor_price CHECK (price BETWEEN 0.01 AND 999999999999.99),
    CONSTRAINT pk_flavor_price PRIMARY KEY (tenant_id,flavor_id,pizza_size_id),
    CONSTRAINT fk_flavor_price_root FOREIGN KEY (tenant_id,product_id,flavor_id) REFERENCES pizza_flavor(tenant_id,product_id,id),
    CONSTRAINT fk_flavor_price_size FOREIGN KEY (tenant_id,product_id,pizza_size_id) REFERENCES pizza_size(tenant_id,product_id,id)
);
CREATE INDEX active_flavor_prices ON pizza_flavor_price(tenant_id,product_id,pizza_size_id) WHERE active;

CREATE TABLE addon_option (
    id uuid CONSTRAINT pk_addon_option PRIMARY KEY,
    tenant_id uuid NOT NULL CONSTRAINT fk_addon_option_tenant REFERENCES tenant(id),
    product_id uuid NOT NULL,
    product_type varchar(16) NOT NULL DEFAULT 'PIZZA' CONSTRAINT ck_addon_option_type CHECK (product_type='PIZZA'),
    name varchar(150) NOT NULL CONSTRAINT ck_addon_option_name CHECK (btrim(name)<>''),
    kind varchar(8) NOT NULL CONSTRAINT ck_option_kind CHECK (kind IN ('CRUST','ADDON')),
    active boolean NOT NULL DEFAULT true,
    version bigint NOT NULL DEFAULT 0 CONSTRAINT ck_addon_option_version CHECK (version>=0),
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    updated_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    CONSTRAINT uq_addon_option_tenant UNIQUE (tenant_id,id),
    CONSTRAINT uq_addon_option_product UNIQUE (tenant_id,product_id,id),
    CONSTRAINT fk_addon_option_product FOREIGN KEY (tenant_id,product_id,product_type) REFERENCES product(tenant_id,id,type)
);
CREATE UNIQUE INDEX uq_option_name ON addon_option(tenant_id,product_id,kind,lower(name));
CREATE INDEX addon_option_page ON addon_option(tenant_id,product_id,name,id);
CREATE TRIGGER freeze_addon_option BEFORE UPDATE ON addon_option
    FOR EACH ROW WHEN (OLD.product_id IS DISTINCT FROM NEW.product_id OR OLD.kind IS DISTINCT FROM NEW.kind)
    EXECUTE FUNCTION reject_catalog_move();

CREATE TABLE pizza_option_price (
    tenant_id uuid NOT NULL CONSTRAINT fk_option_price_tenant REFERENCES tenant(id),
    product_id uuid NOT NULL,
    option_id uuid NOT NULL,
    pizza_size_id uuid NOT NULL,
    active boolean NOT NULL DEFAULT true,
    price numeric(14,2) NOT NULL CONSTRAINT ck_option_price CHECK (price BETWEEN 0 AND 999999999999.99),
    CONSTRAINT pk_option_price PRIMARY KEY (tenant_id,option_id,pizza_size_id),
    CONSTRAINT fk_option_price_root FOREIGN KEY (tenant_id,product_id,option_id) REFERENCES addon_option(tenant_id,product_id,id),
    CONSTRAINT fk_option_price_size FOREIGN KEY (tenant_id,product_id,pizza_size_id) REFERENCES pizza_size(tenant_id,product_id,id)
);
CREATE INDEX active_option_prices ON pizza_option_price(tenant_id,product_id,pizza_size_id) WHERE active;

ALTER TABLE order_item
    DROP CONSTRAINT order_item_unit_price_snapshot_check,
    ALTER COLUMN unit_price_snapshot TYPE numeric(16,2),
    ALTER COLUMN total_price_snapshot TYPE numeric(19,2),
    ALTER COLUMN product_variant_id DROP NOT NULL,
    ADD COLUMN item_type varchar(16),
    ADD COLUMN pizza_size_id uuid,
    ADD COLUMN size_name_snapshot varchar(150),
    ADD COLUMN pricing_rule_snapshot varchar(20),
    ADD COLUMN base_price_snapshot numeric(14,2),
    ADD COLUMN addons_price_snapshot numeric(16,2),
    ADD COLUMN flavor_count integer,
    ADD COLUMN option_count integer;

UPDATE order_item SET item_type='SIMPLE',base_price_snapshot=unit_price_snapshot,
    addons_price_snapshot=0,flavor_count=0,option_count=0;

ALTER TABLE order_item
    ALTER COLUMN item_type SET NOT NULL,
    ALTER COLUMN base_price_snapshot SET NOT NULL,
    ALTER COLUMN addons_price_snapshot SET NOT NULL,
    ALTER COLUMN flavor_count SET NOT NULL,
    ALTER COLUMN option_count SET NOT NULL,
    ADD CONSTRAINT fk_item_type FOREIGN KEY (tenant_id,product_id,item_type) REFERENCES product(tenant_id,id,type),
    ADD CONSTRAINT fk_item_size FOREIGN KEY (tenant_id,product_id,pizza_size_id) REFERENCES pizza_size(tenant_id,product_id,id),
    ADD CONSTRAINT uq_item_flavors UNIQUE (tenant_id,product_id,id,flavor_count),
    ADD CONSTRAINT uq_item_options UNIQUE (tenant_id,product_id,id,option_count),
    ADD CONSTRAINT ck_item_sum CHECK (base_price_snapshot BETWEEN 0.01 AND 999999999999.99
        AND unit_price_snapshot=base_price_snapshot+addons_price_snapshot),
    ADD CONSTRAINT ck_item_shape CHECK (
        (item_type='SIMPLE' AND product_variant_id IS NOT NULL AND pizza_size_id IS NULL
         AND size_name_snapshot IS NULL AND pricing_rule_snapshot IS NULL
         AND addons_price_snapshot=0 AND flavor_count=0 AND option_count=0)
        OR (item_type='PIZZA' AND product_variant_id IS NULL AND pizza_size_id IS NOT NULL
         AND size_name_snapshot IS NOT NULL AND btrim(size_name_snapshot)<>''
         AND pricing_rule_snapshot IS NOT NULL AND pricing_rule_snapshot IN ('HIGHEST_PRICE','AVERAGE_PRICE')
         AND flavor_count BETWEEN 1 AND 4 AND option_count BETWEEN 0 AND 21
         AND addons_price_snapshot BETWEEN 0 AND option_count*999999999999.99
         AND unit_price_snapshot BETWEEN 0.01 AND 21999999999999.78));

CREATE OR REPLACE FUNCTION protect_order_history() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_LEVEL='ROW' THEN
        IF ROW(OLD.id,OLD.tenant_id,OLD.batch_id,OLD.product_id,OLD.product_variant_id,OLD.product_name_snapshot,OLD.unit_price_snapshot,OLD.quantity,OLD.total_price_snapshot,OLD.destination_snapshot,OLD.notes,OLD.item_type,OLD.pizza_size_id,OLD.size_name_snapshot,OLD.pricing_rule_snapshot,OLD.base_price_snapshot,OLD.addons_price_snapshot,OLD.flavor_count,OLD.option_count)
            IS NOT DISTINCT FROM ROW(NEW.id,NEW.tenant_id,NEW.batch_id,NEW.product_id,NEW.product_variant_id,NEW.product_name_snapshot,NEW.unit_price_snapshot,NEW.quantity,NEW.total_price_snapshot,NEW.destination_snapshot,NEW.notes,NEW.item_type,NEW.pizza_size_id,NEW.size_name_snapshot,NEW.pricing_rule_snapshot,NEW.base_price_snapshot,NEW.addons_price_snapshot,NEW.flavor_count,NEW.option_count) THEN
            RETURN NEW;
        END IF;
    END IF;
    RAISE EXCEPTION 'Immutable order history';
END;
$$;

CREATE TABLE order_item_flavor (
    tenant_id uuid NOT NULL CONSTRAINT fk_order_item_flavor_tenant REFERENCES tenant(id),
    order_item_id uuid NOT NULL,
    product_id uuid NOT NULL,
    flavor_id uuid NOT NULL,
    flavor_name_snapshot varchar(150) NOT NULL CONSTRAINT ck_order_item_flavor_name CHECK (btrim(flavor_name_snapshot)<>''),
    flavor_price_snapshot numeric(14,2) NOT NULL CONSTRAINT ck_order_item_flavor_price CHECK (flavor_price_snapshot BETWEEN 0.01 AND 999999999999.99),
    fraction_numerator integer NOT NULL CONSTRAINT ck_numerator CHECK (fraction_numerator=1),
    fraction_denominator integer NOT NULL CONSTRAINT ck_order_item_flavor_count CHECK (fraction_denominator BETWEEN 1 AND 4),
    position integer NOT NULL CONSTRAINT ck_order_item_flavor_position CHECK (position BETWEEN 1 AND fraction_denominator),
    CONSTRAINT pk_order_item_flavor PRIMARY KEY (tenant_id,order_item_id,flavor_id),
    CONSTRAINT uq_order_item_flavor_position UNIQUE (tenant_id,order_item_id,position),
    CONSTRAINT fk_order_item_flavor_component FOREIGN KEY (tenant_id,product_id,flavor_id) REFERENCES pizza_flavor(tenant_id,product_id,id),
    CONSTRAINT fk_order_item_flavor_item FOREIGN KEY (tenant_id,product_id,order_item_id,fraction_denominator) REFERENCES order_item(tenant_id,product_id,id,flavor_count)
);
CREATE TRIGGER freeze_order_item_flavor BEFORE UPDATE OR DELETE OR TRUNCATE ON order_item_flavor
    FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();

CREATE TABLE order_item_addon (
    tenant_id uuid NOT NULL CONSTRAINT fk_order_item_addon_tenant REFERENCES tenant(id),
    order_item_id uuid NOT NULL,
    product_id uuid NOT NULL,
    option_id uuid NOT NULL,
    option_name_snapshot varchar(150) NOT NULL CONSTRAINT ck_order_item_addon_name CHECK (btrim(option_name_snapshot)<>''),
    option_price_snapshot numeric(14,2) NOT NULL CONSTRAINT ck_order_item_addon_price CHECK (option_price_snapshot BETWEEN 0 AND 999999999999.99),
    option_kind_snapshot varchar(8) NOT NULL CONSTRAINT ck_item_kind CHECK (option_kind_snapshot IN ('CRUST','ADDON')),
    option_count integer NOT NULL CONSTRAINT ck_order_item_addon_count CHECK (option_count BETWEEN 1 AND 21),
    position integer NOT NULL CONSTRAINT ck_order_item_addon_position CHECK (position BETWEEN 1 AND option_count),
    CONSTRAINT ck_crust_first CHECK (option_kind_snapshot <> 'CRUST' OR position = 1),
    CONSTRAINT pk_order_item_addon PRIMARY KEY (tenant_id,order_item_id,option_id),
    CONSTRAINT uq_order_item_addon_position UNIQUE (tenant_id,order_item_id,position),
    CONSTRAINT fk_order_item_addon_component FOREIGN KEY (tenant_id,product_id,option_id) REFERENCES addon_option(tenant_id,product_id,id),
    CONSTRAINT fk_order_item_addon_item FOREIGN KEY (tenant_id,product_id,order_item_id,option_count) REFERENCES order_item(tenant_id,product_id,id,option_count)
);
CREATE TRIGGER freeze_order_item_addon BEFORE UPDATE OR DELETE OR TRUNCATE ON order_item_addon
    FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();
CREATE UNIQUE INDEX single_crust ON order_item_addon(tenant_id,order_item_id) WHERE option_kind_snapshot='CRUST';

~~~~~~

## comanda-digital-backend/src/main/resources/db/migration/V6__cash_register_and_settlement.sql

~~~~~~sql
DO $$
BEGIN
 IF EXISTS (
    SELECT FROM customer_order o
    LEFT JOIN payment p ON (p.tenant_id,p.order_id)=(o.tenant_id,o.id)
    LEFT JOIN (
        SELECT b.tenant_id,b.order_id,sum(i.total_price_snapshot) subtotal
        FROM order_batch b JOIN order_item i ON (i.tenant_id,i.batch_id)=(b.tenant_id,b.id)
        GROUP BY b.tenant_id,b.order_id
    ) lines ON (lines.tenant_id,lines.order_id)=(o.tenant_id,o.id)
    WHERE (o.status='CLOSED')<>(p.id IS NOT NULL)
       OR p.id IS NOT NULL AND (p.status<>'CONFIRMED' OR p.applied_amount IS DISTINCT FROM lines.subtotal)
 ) THEN RAISE EXCEPTION 'Inconsistent legacy settlement'; END IF;
END $$;

CREATE TABLE cash_register_shift (
 id uuid PRIMARY KEY, tenant_id uuid NOT NULL REFERENCES tenant(id),
 UNIQUE(tenant_id,id),
 status text NOT NULL DEFAULT 'OPEN', version bigint NOT NULL DEFAULT 0,
 opened_by uuid NOT NULL, opened_at timestamptz NOT NULL, operational_date date NOT NULL,
 opening_float numeric(20,2) NOT NULL,
 closed_by uuid, closed_at timestamptz,
 CONSTRAINT fk_shift_opener FOREIGN KEY(tenant_id,opened_by) REFERENCES user_account(tenant_id,id),
 CONSTRAINT fk_shift_closer FOREIGN KEY(tenant_id,closed_by) REFERENCES user_account(tenant_id,id),
 CONSTRAINT ck_float CHECK(opening_float BETWEEN 0 AND 999999999999999999.99),
 CONSTRAINT ck_shift_state CHECK (
    status='OPEN' AND version=0 AND closed_by IS NULL AND closed_at IS NULL OR
    status='CLOSED' AND version=1 AND closed_by IS NOT NULL AND closed_at IS NOT NULL AND closed_at>=opened_at)
);
CREATE UNIQUE INDEX uq_open_shift ON cash_register_shift(tenant_id) WHERE status='OPEN';
CREATE INDEX latest_shift ON cash_register_shift(tenant_id,closed_at DESC,id DESC) WHERE status='CLOSED';

CREATE TABLE cash_register_movement (
 id uuid PRIMARY KEY, tenant_id uuid NOT NULL REFERENCES tenant(id), UNIQUE(tenant_id,id),
 shift_id uuid NOT NULL, created_by uuid NOT NULL, occurred_at timestamptz NOT NULL, operational_date date NOT NULL,
 type text NOT NULL, amount numeric(20,2) NOT NULL, reason varchar(250) NOT NULL,
 CONSTRAINT fk_movement_actor FOREIGN KEY(tenant_id,created_by) REFERENCES user_account(tenant_id,id),
 CONSTRAINT fk_movement_shift FOREIGN KEY(tenant_id,shift_id) REFERENCES cash_register_shift(tenant_id,id),
 CONSTRAINT ck_movement_type CHECK(type IN ('DEPOSIT','WITHDRAWAL')),
 CONSTRAINT ck_movement_reason CHECK(reason<>'' AND reason !~ '^[[:space:]]|[[:space:]]$|[[:cntrl:]]'),
 CONSTRAINT ck_movement_amount CHECK(amount BETWEEN 0.01 AND 999999999999999999.99)
);
CREATE INDEX shift_movements ON cash_register_movement(tenant_id,shift_id,type);

CREATE TABLE shift_reconciliation (
 tenant_id uuid NOT NULL REFERENCES tenant(id), shift_id uuid NOT NULL, method text NOT NULL,
 PRIMARY KEY(tenant_id,shift_id,method),
 expected_amount numeric(31,2) NOT NULL, counted_amount numeric(30,2) NOT NULL, difference_amount numeric(31,2) NOT NULL,
 CONSTRAINT fk_reconciliation_shift FOREIGN KEY(tenant_id,shift_id) REFERENCES cash_register_shift(tenant_id,id),
 CONSTRAINT ck_reconciliation_method CHECK(method IN ('CASH','PIX','CREDIT_CARD','DEBIT_CARD')),
 CONSTRAINT ck_counted CHECK(counted_amount BETWEEN 0 AND 9999999999999999999999999999.99),
 CONSTRAINT ck_expected CHECK(expected_amount BETWEEN -99999999999999999999999999999.99 AND 99999999999999999999999999999.99 AND (method='CASH' OR expected_amount>=0)),
 CONSTRAINT ck_difference CHECK(difference_amount BETWEEN -99999999999999999999999999999.99 AND 99999999999999999999999999999.99
    AND difference_amount=counted_amount-expected_amount)
);

ALTER TABLE customer_order ADD service_fee_applied boolean,
 ADD service_fee_percentage_snapshot numeric(5,2), ADD service_fee_amount_snapshot numeric(20,2),
 ADD CONSTRAINT ck_service CHECK (
    num_nonnulls(service_fee_applied,service_fee_percentage_snapshot,service_fee_amount_snapshot)=0 OR
    num_nonnulls(service_fee_applied,service_fee_percentage_snapshot,service_fee_amount_snapshot)=3
    AND status IN ('CLOSING','CLOSED') AND service_fee_percentage_snapshot BETWEEN 0 AND 100
    AND service_fee_amount_snapshot BETWEEN 0 AND 999999999999999999.99
    AND (service_fee_applied OR service_fee_amount_snapshot=0));

ALTER TABLE payment DROP CONSTRAINT uq_payment_single_order, DROP CONSTRAINT ck_payment_v4_exact_amount,
 DROP CONSTRAINT ck_payment_v4_zero_change, ADD shift_id uuid, ADD operational_date date,
 ADD CONSTRAINT fk_payment_shift FOREIGN KEY(tenant_id,shift_id) REFERENCES cash_register_shift(tenant_id,id),
 ADD CONSTRAINT ck_payment_shift CHECK(shift_id IS NOT NULL) NOT VALID,
 ADD CONSTRAINT ck_payment_date CHECK(operational_date IS NOT NULL) NOT VALID,
 ADD CONSTRAINT ck_payment_context CHECK((shift_id IS NULL)=(operational_date IS NULL)),
 ADD CONSTRAINT ck_payment_amounts CHECK(received_amount BETWEEN 0.01 AND 999999999999999999.99
 AND applied_amount BETWEEN 0.01 AND 999999999999999999.99 AND change_amount BETWEEN 0 AND 999999999999999999.99
 AND applied_amount=received_amount-change_amount AND (method='CASH' OR change_amount=0));
CREATE INDEX order_payments ON payment(tenant_id,order_id,confirmed_at,id);
CREATE INDEX shift_payments ON payment(tenant_id,shift_id,method);

CREATE FUNCTION guard_service() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 IF OLD.status IN ('CANCELLED','CLOSED') OR OLD.service_fee_applied IS NOT NULL AND
    (NEW.service_fee_applied,NEW.service_fee_percentage_snapshot,NEW.service_fee_amount_snapshot)
    IS DISTINCT FROM (OLD.service_fee_applied,OLD.service_fee_percentage_snapshot,OLD.service_fee_amount_snapshot)
 THEN RAISE EXCEPTION 'Frozen settlement'; END IF;
 RETURN NEW;
END $$;
CREATE TRIGGER freeze_service BEFORE UPDATE ON customer_order FOR EACH ROW EXECUTE FUNCTION guard_service();

CREATE FUNCTION guard_shift() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 IF TG_OP='INSERT' THEN
    IF NEW.status='OPEN' THEN RETURN NEW; END IF;
 ELSIF TG_OP='UPDATE' AND OLD.status='OPEN' AND NEW.status='CLOSED' AND
    (NEW.id,NEW.tenant_id,NEW.opened_at,NEW.opened_by,NEW.operational_date,NEW.opening_float)
    IS NOT DISTINCT FROM (OLD.id,OLD.tenant_id,OLD.opened_at,OLD.opened_by,OLD.operational_date,OLD.opening_float)
 THEN RETURN NEW;
 END IF;
 RAISE EXCEPTION 'Invalid shift transition';
END $$;
CREATE TRIGGER shift_transition BEFORE INSERT OR UPDATE ON cash_register_shift FOR EACH ROW EXECUTE FUNCTION guard_shift();
CREATE TRIGGER keep_shift BEFORE DELETE OR TRUNCATE ON cash_register_shift FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();
CREATE TRIGGER freeze_movement BEFORE UPDATE OR DELETE OR TRUNCATE ON cash_register_movement FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();
CREATE TRIGGER freeze_reconciliation BEFORE UPDATE OR DELETE OR TRUNCATE ON shift_reconciliation FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();

CREATE FUNCTION require_open_shift() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 IF TG_TABLE_NAME='payment' THEN
    PERFORM FROM cash_register_shift WHERE tenant_id=NEW.tenant_id AND id=NEW.shift_id AND status='OPEN' FOR SHARE;
 ELSE
    PERFORM FROM cash_register_shift WHERE tenant_id=NEW.tenant_id AND id=NEW.shift_id AND status='OPEN' FOR UPDATE;
 END IF;
 IF NOT FOUND THEN RAISE EXCEPTION 'Open shift required'; END IF;
 RETURN NEW;
END $$;
CREATE TRIGGER check_open BEFORE INSERT ON payment FOR EACH ROW EXECUTE FUNCTION require_open_shift();
CREATE TRIGGER check_open BEFORE INSERT ON cash_register_movement FOR EACH ROW EXECUTE FUNCTION require_open_shift();
CREATE TRIGGER check_open BEFORE INSERT ON shift_reconciliation FOR EACH ROW EXECUTE FUNCTION require_open_shift();

CREATE FUNCTION check_reconciliation() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE target uuid;
BEGIN
 IF TG_TABLE_NAME='shift_reconciliation' THEN target:=NEW.shift_id; ELSE target:=NEW.id; END IF;
 IF (SELECT count(*) FROM shift_reconciliation WHERE tenant_id=NEW.tenant_id AND shift_id=target)
    <> (SELECT CASE WHEN status='OPEN' THEN 0 ELSE 4 END FROM cash_register_shift WHERE tenant_id=NEW.tenant_id AND id=target)
 THEN RAISE EXCEPTION 'Incomplete reconciliation'; END IF;
 RETURN NULL;
END $$;
CREATE CONSTRAINT TRIGGER check_shift AFTER INSERT OR UPDATE ON cash_register_shift DEFERRABLE INITIALLY DEFERRED
 FOR EACH ROW EXECUTE FUNCTION check_reconciliation();
CREATE CONSTRAINT TRIGGER check_lines AFTER INSERT ON shift_reconciliation DEFERRABLE INITIALLY DEFERRED
 FOR EACH ROW EXECUTE FUNCTION check_reconciliation();

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/billing/PaymentPolicyTest.java

~~~~~~java
package br.com.comanda.billing;

import br.com.comanda.shared.ApiFailure;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PaymentPolicyTest {
    @Test void pairedOverrideRequiresManagement() {
        for (String role:new String[]{"OWNER","MANAGER","CASHIER"}) {
            assertDoesNotThrow(()->new Payments.Payment(0L,"CASH","1.00",null,null).validate(role));
            assertThrows(ApiFailure.class,()->new Payments.Payment(0L,"PIX","1.00",false,null).validate(role));
            assertThrows(ApiFailure.class,()->new Payments.Payment(0L,"PIX","1.00",true,"a".repeat(251)).validate(role));
            var request=new Payments.Payment(0L,"PIX","1.00",true,"a".repeat(250));
            if (role.equals("CASHIER")) assertThrows(ApiFailure.class,()->request.validate(role));
            else assertDoesNotThrow(()->request.validate(role));
        }
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/billing/SettlementTest.java

~~~~~~java
package br.com.comanda.billing;

import java.math.BigDecimal;
import java.time.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static br.com.comanda.billing.Settlement.*;

class SettlementTest {
    @Test void dates() {
        var zone=ZoneId.of("America/New_York");
        var cut=LocalTime.of(5,0);
        assertEquals(LocalDate.of(2025,12,31),day(Instant.parse("2026-01-01T09:59:00Z"),zone,cut));
        assertEquals(LocalDate.of(2026,1,1),day(Instant.parse("2026-01-01T10:00:00Z"),zone,cut));
        for (int h:new int[]{5,6}) assertEquals(LocalDate.of(2026,10,31),
                day(Instant.parse("2026-11-01T0"+h+":30:00Z"),zone,cut));
    }
    @Test void portions() {
        var max=new BigDecimal("999999999999999999.99");
        assertEquals(ZERO,fee(max,ZERO));
        assertEquals("0.01",fee(new BigDecimal("0.05"),BigDecimal.TEN).toPlainString());
        assertEquals(max,split(max.add(fee(max,new BigDecimal("100"))),max,"PIX").balance());
        assertEquals("0.01",split(new BigDecimal("0.01"),new BigDecimal("0.02"),"CASH").change().toPlainString());
        for (String method:new String[]{"DEBIT_CARD","CREDIT_CARD","PIX"})
            assertThrows(br.com.comanda.shared.ApiFailure.class,()->split(BigDecimal.ONE,BigDecimal.TEN,method));
        assertThrows(br.com.comanda.shared.ApiFailure.class,()->checked(BigDecimal.TEN.pow(29).setScale(2)));
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/AdministrationTest.java

~~~~~~java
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
        Flyway.configure().dataSource(dataSource).schemas("legacy").target("3").load().migrate();
        sql.execute("""
                insert into legacy.category(id,tenant_id,name) select gen_random_uuid(),id,'Bebidas' from legacy.tenant;
                insert into legacy.product(id,tenant_id,category_id,name,type,destination)
                select gen_random_uuid(),tenant_id,id,'Café','SIMPLE','BAR' from legacy.category;
                insert into legacy.product_variant(id,tenant_id,product_id,price)
                select gen_random_uuid(),tenant_id,id,6 from legacy.product
                """);
        String menu="select to_jsonb(p) as product,to_jsonb(v)-'product_type' as variant from legacy.product p join legacy.product_variant v on v.product_id=p.id order by p.id";
        var catalog=sql.queryForList(menu);
        var upgrade = Flyway.configure().dataSource(dataSource).schemas("legacy").load();
        Flyway.configure().dataSource(dataSource).schemas("legacy").target("4").load().migrate();
        sql.execute("""
                insert into legacy.customer_order(id,tenant_id,number,service_type,customer_label,status,opened_by,
                    closed_by,closed_at,cancellation_reason)
                select gen_random_uuid(),tenant_id,lpad(n::text,9,'0'),'COUNTER','Cliente',state,id,
                    case when n>=3 then id end,case when n>=3 then clock_timestamp()+interval '1 minute' end,
                    case when n=4 then 'Desistiu' end
                from legacy.user_account cross join (values(1,'OPEN'),(2,'CLOSING'),(3,'CLOSED'),(4,'CANCELLED')) s(n,state);
                insert into legacy.order_batch(id,tenant_id,order_id,sent_by)
                select gen_random_uuid(),tenant_id,id,opened_by from legacy.customer_order where status<>'CANCELLED';
                insert into legacy.order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,
                    quantity,unit_price_snapshot,total_price_snapshot,destination_snapshot,production_status,version,
                    started_at,started_by,ready_at,ready_by,delivered_at,delivered_by)
                select gen_random_uuid(),b.tenant_id,b.id,v.product_id,v.id,'Café',2,6,12,'BAR',state,n,
                    case when n>0 then sent_at end,case when n>0 then sent_by end,
                    case when n>1 then sent_at end,case when n>1 then sent_by end,
                    case when n>2 then sent_at end,case when n>2 then sent_by end
                from legacy.order_batch b join legacy.product_variant v using(tenant_id)
                cross join (values(0,'PENDING'),(1,'IN_PROGRESS'),(2,'READY'),(3,'DELIVERED')) s(n,state);
                insert into legacy.payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount)
                select gen_random_uuid(),tenant_id,id,opened_by,'PIX',48,48 from legacy.customer_order where status='CLOSED';
                insert into legacy.idempotency_record(id,tenant_id,actor_id,operation,idempotency_key,request_hash,response_status,response_body)
                select gen_random_uuid(),tenant_id,sent_by,'SEND_BATCH',gen_random_uuid(),sha256(id::text::bytea),201,
                    jsonb_build_object('batchId',id) from legacy.order_batch
                """);
        String history="""
                select to_jsonb(o)-array['service_fee_applied','service_fee_percentage_snapshot','service_fee_amount_snapshot'] as orders,to_jsonb(b) as batches,to_jsonb(p)-array['shift_id','operational_date'] as payment,to_jsonb(r) as reservation,
                  to_jsonb(i)-array['item_type','pizza_size_id','size_name_snapshot','pricing_rule_snapshot',
                    'base_price_snapshot','addons_price_snapshot','flavor_count','option_count'] as item
                from legacy.customer_order o left join legacy.order_batch b on b.order_id=o.id
                left join legacy.order_item i on i.batch_id=b.id left join legacy.payment p on p.order_id=o.id
                left join legacy.idempotency_record r on r.response_body->>'batchId'=b.id::text order by o.id,i.id
                """;
        var frozen=sql.queryForList(history);
        var checksums=sql.queryForList("select version,checksum from legacy.flyway_schema_history where version is not null order by version");
        Flyway.configure().dataSource(dataSource).schemas("legacy").target("5").load().migrate();
        assertEquals(frozen,sql.queryForList(history));
        sql.update("update legacy.customer_order set status='CLOSED',closed_by=opened_by,closed_at=opened_at where number='000000001'");
        assertThrows(org.flywaydb.core.api.FlywayException.class,upgrade::migrate);
        sql.update("update legacy.customer_order set status='OPEN',closed_by=null,closed_at=null where number='000000001'");
        assertEquals(1,upgrade.migrate().migrationsExecuted);
        assertEquals(checksums,sql.queryForList("select version,checksum from legacy.flyway_schema_history where version not in ('5','6') order by version"));
        assertEquals(frozen,sql.queryForList(history));
        assertEquals(24,count("legacy.order_item where item_type='SIMPLE' and base_price_snapshot=6 and addons_price_snapshot=0"));
        assertEquals(0,upgrade.migrate().migrationsExecuted);
        assertEquals(before,sql.queryForList(snapshot));
        assertEquals(catalog,sql.queryForList(menu));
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

## comanda-digital-backend/src/test/java/br/com/comanda/identity/EventTest.java

~~~~~~java
package br.com.comanda.identity;

import br.com.comanda.shared.*;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.support.TransactionTemplate;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
@Timeout(45)
class EventTest extends OrderingFixture {
    @Value("${local.server.port}") int port;
    @Autowired TransactionTemplate tx;
    @Autowired ApplicationEventPublisher events;
    @Autowired EventRegistry registry;
    static final String ORIGIN="http://localhost:3100";
    final HttpClient client=HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();

    @AfterEach void cleanup() {
        client.shutdownNow();
    }

    HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+"/events/"+path)).timeout(Duration.ofSeconds(8));
    }

    String ticket(String actor,int status) throws Exception {
        var result=client.send(request("tickets").header("Authorization",actor)
                .POST(HttpRequest.BodyPublishers.noBody()).build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(status,result.statusCode());
        assertTrue(result.headers().firstValue("cache-control").orElseThrow().contains("no-store"));
        if (status==429) assertEquals("5",result.headers().firstValue("Retry-After").orElseThrow());
        if (status!=201) return "";
        var body=json.readTree(result.body());
        assertEquals(2,body.size());
        assertTrue(body.get("ticket").asString().matches("[\\w-]{43}"));
        assertTrue(Instant.parse(body.get("expiresAt").asString()).isBefore(Instant.now().plusSeconds(31)));
        return body.get("ticket").asString();
    }

    HttpResponse<InputStream> get(String key,String origin) throws Exception {
        var result=client.send(request("stream?ticket="+key).header("Origin",origin).build(),HttpResponse.BodyHandlers.ofInputStream());
        assertEquals(origin.equals(ORIGIN)?Optional.of(ORIGIN):Optional.empty(),
                result.headers().firstValue("Access-Control-Allow-Origin"));
        assertTrue(result.headers().firstValue("Access-Control-Allow-Credentials").isEmpty());
        return result;
    }

    BufferedReader openStream(String actor) throws Exception {
        var response=get(ticket(actor,201),ORIGIN);
        assertEquals(200,response.statusCode());
        assertEquals("no",response.headers().firstValue("X-Accel-Buffering").orElseThrow());
        var reader=new BufferedReader(new InputStreamReader(response.body()));
        assertEquals("event: heartbeat",reader.readLine());
        assertEquals("data: {}",reader.readLine());
        assertEquals("",reader.readLine());
        return reader;
    }

    void expect(BufferedReader reader,String... types) throws Exception {
        for (String type:types) {
            assertEquals("event: change",reader.readLine());
            var change=json.readTree(reader.readLine().substring(6));
            assertEquals(type,change.get("type").asString());
            assertEquals("",reader.readLine());
            var fields=new HashSet<>(Set.of("eventId","occurredAt","type"));
            if (type.startsWith("TABLE_")) fields.add("tableId");
            else if (!type.startsWith("SHIFT_") && !type.equals("CHECKOUT_SETTINGS_CHANGED")
                    && !type.equals("QUEUE_LABEL_CHANGED")) fields.add("orderId");
            if (type.startsWith("ITEM_")) fields.addAll(Set.of("itemId","destination"));
            if (type.equals("ORDER_BATCH_SENT")) {
                fields.addAll(Set.of("items","batchId"));
                for (var line:change.get("items")) assertEquals(Set.of("itemId","destination"),line.propertyNames());
            }
            assertEquals(fields,change.propertyNames());
        }
    }

    @Test void financialSignalsStayOutOfProduction() throws Exception {
        var s=openStream(waiter);
        var c=openStream(cashier);
        var k=openStream(kitchen);
        var all=openStream(manager);
        String root="/cash-register/shifts",path=root+"/"+shift;
        var movement=Map.of("type","DEPOSIT","amount","1.00","reason","Reserva");
        var key=UUID.randomUUID();
        send(cashier,path+"/movements",movement,201,key);
        send(cashier,path+"/movements",movement,201,key);
        var totals=read(path).get("totals");
        send(owner,path+"/close",Map.of("version",0,"expectedTotals",totals,"countedAmounts",totals.get("expectedAmounts")),200);
        shift=UUID.fromString(send(owner,root,Map.of("openingFloat","0.00"),201).get("shiftId").asString());
        call("PUT",SETTINGS,owner,settings("10.00","06:00",0),200);
        String order=open(true);
        send(waiter,order+"/batches",batch(0),201);
        send(waiter,order+"/payments",installment(1,"PIX","1.00"),201);
        send(waiter,open(false)+"/batches",batch(0),201);
        expect(k,"ORDER_BATCH_SENT","ORDER_BATCH_SENT");
        expect(s,"SHIFT_CLOSED","SHIFT_OPENED","CHECKOUT_SETTINGS_CHANGED","ORDER_OPENED","ORDER_BATCH_SENT",
                "PAYMENT_CONFIRMED","ORDER_OPENED","ORDER_BATCH_SENT");
        for (var stream:List.of(c,all)) expect(stream,"SHIFT_MOVEMENT_RECORDED","SHIFT_CLOSED","SHIFT_OPENED",
                "CHECKOUT_SETTINGS_CHANGED","ORDER_OPENED","ORDER_BATCH_SENT","PAYMENT_CONFIRMED","ORDER_OPENED","ORDER_BATCH_SENT");
    }

    @Test void contractAndShortJwt() throws Exception {
        for (String bad:List.of("*","https://*.example.test","https://u@host","https://host/","https://host?x","http://host:70000"))
            assertThrows(IllegalArgumentException.class,()->Security.validateOrigin(bad));
        Security.validateOrigin("http://[::1]:3100");
        for(String suffix:List.of("tickets?x","tickets")) {
            var body=suffix.equals("tickets")?HttpRequest.BodyPublishers.ofString("{}"):HttpRequest.BodyPublishers.noBody();
            var res=client.send(request(suffix).header("Authorization",owner).POST(body).build(),HttpResponse.BodyHandlers.discarding());
            assertEquals(400,res.statusCode());
        }
        var keyed=request("tickets").header("Authorization",owner).header("Idempotency-Key",UUID.randomUUID().toString())
                .POST(HttpRequest.BodyPublishers.noBody()).build();
        assertEquals(400,client.send(keyed,HttpResponse.BodyHandlers.discarding()).statusCode());
        assertEquals(405,client.send(request("tickets").build(),HttpResponse.BodyHandlers.discarding()).statusCode());
        assertEquals(401,client.send(request("tickets").POST(HttpRequest.BodyPublishers.noBody()).build(),HttpResponse.BodyHandlers.discarding()).statusCode());
        var user=accounts.findById(waiterId).orElseThrow();
        Instant exp=Instant.now().plusSeconds(3).truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
        var signed=com.auth0.jwt.JWT.create().withIssuer("comanda-digital").withSubject(waiterId.toString())
                .withClaim("role","WAITER").withClaim("tenant_id",a.toString()).withClaim("auth_version",user.authVersion)
                .withExpiresAt(exp).sign(com.auth0.jwt.algorithms.Algorithm.HMAC256(secret));
        var stream=openStream("Bearer "+signed);
        assertNull(stream.readLine());
        assertTrue(Math.abs(Duration.between(exp,Instant.now()).toMillis())<1000);
        sql.update("update user_account set must_change_password=true where id=?",waiterId);
        var denied=client.send(request("tickets").header("Authorization",waiter)
                .POST(HttpRequest.BodyPublishers.noBody()).build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(403,denied.statusCode());
        assertEquals("PASSWORD_CHANGE_REQUIRED",json.readTree(denied.body()).get("code").asString());
    }

    @Test void commitBarrierAndFailedPayments() throws Exception {
        var stream=openStream(owner);
        var release=new CountDownLatch(1);
        var staged=new CountDownLatch(1);
        try (var pool=Executors.newVirtualThreadPerTaskExecutor()) {
            var writer=pool.submit(()->tx.executeWithoutResult(status->{
                events.publishEvent(Signal.order(a,"ORDER_OPENED",UUID.randomUUID()));
                staged.countDown();
                try { release.await(3,TimeUnit.SECONDS); }
                catch(InterruptedException ex) { throw new IllegalStateException(ex); }
            }));
            assertTrue(staged.await(3,TimeUnit.SECONDS));
            try { assertFalse(stream.ready()); } finally { release.countDown(); }
            writer.get();
        }
        expect(stream,"ORDER_OPENED");
        var path=open(true);
        send(waiter,path+"/batches",batch(0),201);
        UUID key=UUID.randomUUID();
        for(String table:List.of("audit_event","idempotency_record")) {
            String check=table.equals("audit_event")?"action<>'ORDER_CLOSED'":"response_status is null";
            sql.execute("alter table "+table+" add constraint reject_event check ("+check+") not valid");
            try { send(manager,path+"/payments",override(1),503,key); }
            finally { sql.execute("alter table "+table+" drop constraint reject_event"); }
        }
        var paid=send(manager,path+"/payments",override(1),201,key);
        assertEquals(paid,send(manager,path+"/payments",override(1),201,key));
        assertEquals(1,count("payment"));
        open(true);
        expect(stream,"ORDER_OPENED","ORDER_BATCH_SENT","PAYMENT_CONFIRMED","ORDER_CLOSED","ORDER_OPENED");
    }

    @Test void admissionBehindRevocation() throws Exception {
        String key=ticket(waiter,201);
        queue("user_account",waiterId,()->call("POST","/auth/logout",waiter,null,204),()->{
            assertEquals(401,get(key,ORIGIN).statusCode());
            return null;
        });
        var fresh=token(waiterId);
        var stream=openStream(fresh);
        tx.executeWithoutResult(status->{
            events.publishEvent(new EventRegistry.AccountCut(waiterId,100));
            status.setRollbackOnly();
        });
        send(fresh,ROOT,COUNTER,201);
        expect(stream,"ORDER_OPENED");
        call("PUT",TEAM+"/"+waiterId,owner,Map.of("email","changed@example.test","name","Ana","role","CASHIER","version",0),200);
        closed(stream);
    }


    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
            "logout,true,false","password,true,false","team,true,false","tenant,true,false",
            "logout,false,false","password,false,false","team,false,false","tenant,false,false",
            "logout,true,true","password,true,true","team,true,true","tenant,true,true",
            "logout,false,true","password,false,true","team,false,true","tenant,false,true"})
    void lockedAdmission(String action,boolean issue,boolean admissionFirst) throws Exception {
        var live=openStream(waiter);
        var isolated=openStream(other);
        var key=ticket(waiter,201);
        var admin=accounts.findByEmail(email).orElseThrow();
        if (action.equals("tenant")) sql.update("update user_account set must_change_password=false where id=?",admin.id);
        if (action.equals("password")) sql.update("update user_account set password_hash=? where id=?",encoder.encode(password),waiterId);
        Callable<Void> revoke=()->{
            switch (action) {
                case "logout" -> call("POST","/auth/logout",waiter,null,204);
                case "password" -> change(waiter,password,password+"x",204);
                case "team" -> call("PATCH",TEAM+"/"+waiterId+"/status",owner,state(false,0),200);
                case "tenant" -> call("PATCH","/admin/tenants/"+a+"/status",token(admin.id),state(false,0),200);
                default -> fail();
            }
            return null;
        };
        try {
            boolean unit=action.equals("tenant");
            String table=unit?"tenant":"user_account";
            UUID target=unit?a:waiterId;
            if (admissionFirst) {
                // Uma segunda trava compatível mantém a revogação na fila até a ativação HTTP.
                try (var pool=Executors.newVirtualThreadPerTaskExecutor(); var gate=dataSource.getConnection()) {
                    gate.setAutoCommit(false);
                    try (var lock=gate.prepareStatement("select id from "+table+" where id=? for share")) {
                        lock.setObject(1,target);
                        assertTrue(lock.executeQuery().next());
                    }
                    var issued=issue?ticket(waiter,201):null;
                    var admitted=issue?null:openStream(waiter);
                    var cut=pool.submit(revoke);
                    try { waiting(1); } finally { gate.rollback(); }
                    cut.get(10,TimeUnit.SECONDS);
                    if (issue) assertEquals(401,get(issued,ORIGIN).statusCode());
                    else closed(admitted);
                }
            } else {
                queue(table,target,revoke,()->{
                    if (issue) ticket(waiter,401);
                    else assertEquals(401,get(key,ORIGIN).statusCode());
                    return null;
                });
            }
            closed(live);
            assertEquals(401,get(key,ORIGIN).statusCode());
            call("POST",TABLE,other,Map.of("label","97","capacity",2),201);
            expect(isolated,"TABLE_CREATED");
            if(unit) {
                call("PATCH","/admin/tenants/"+a+"/status",token(admin.id),state(true,1),200);
                ticket(waiter,401);
                openStream(token(waiterId));
            }
        } finally {
            if(action.equals("tenant")) sql.update("update user_account set must_change_password=? where id=?",
                    admin.mustChangePassword,admin.id);
        }
    }

    @Test void queryBudgetWithSubscribers() throws Exception {
        sql.execute("create extension if not exists pg_stat_statements");
        var path=open(false);
        var readers=new ArrayList<BufferedReader>();
        for(int n:List.of(1,6)) {
            while (readers.size()<n) readers.add(openStream(kitchen));
            sql.execute("select pg_stat_statements_reset()");
            long start=System.nanoTime();
            send(waiter,path+"/batches",batch(n==1?0:1),201);
            for(var reader:readers) expect(reader,"ORDER_BATCH_SENT");
            long elapsed=(System.nanoTime()-start)/1000;
            int calls=sql.queryForObject("""
                    select sum(calls) from pg_stat_statements where query ilike 'select %'
                    and query not like '%pg_stat_statements%'
                    """,Integer.class);
            System.out.printf("CD005 streams=%d batch_reads=%d delivery_us=%d%n",n,calls,elapsed);
            assertEquals(8,calls);
        }
    }

    void preflight(String key,String origin,String method,int status) throws Exception {
        var options=request("stream?ticket="+key).header("Origin",origin)
                .header("Access-Control-Request-Method",method).method("OPTIONS",HttpRequest.BodyPublishers.noBody());
        var result=client.send(options.build(),HttpResponse.BodyHandlers.discarding());
        assertEquals(status,result.statusCode());
        if (status==204) {
            assertEquals(ORIGIN,result.headers().firstValue("Access-Control-Allow-Origin").orElseThrow());
            assertEquals("GET",result.headers().firstValue("Access-Control-Allow-Methods").orElseThrow());
        } else assertTrue(result.headers().firstValue("Access-Control-Allow-Origin").isEmpty());
    }

    @Test void raceAndCors(CapturedOutput logs) throws Exception {
        String key=ticket(owner,201);
        preflight(key,ORIGIN,"GET",204);
        preflight(key,"https://example.test","GET",403);
        preflight(key,ORIGIN,"POST",403);
        assertEquals(403,client.send(request("stream?ticket="+key).build(),HttpResponse.BodyHandlers.discarding()).statusCode());
        assertEquals(401,client.send(request("stream").header("Origin",ORIGIN).build(),HttpResponse.BodyHandlers.discarding()).statusCode());
        assertEquals(403,get(key,"https://example.test").statusCode());
        assertEquals(400,get(key+"&ticket=x",ORIGIN).statusCode());
        try (var pool=Executors.newVirtualThreadPerTaskExecutor()) {
            var start=new CyclicBarrier(2);
            Callable<Integer> attempt=()->{
                start.await();
                var result=get(key,ORIGIN);
                result.body().close();
                return result.statusCode();
            };
            var one=pool.submit(attempt);
            var two=pool.submit(attempt);
            assertEquals(Set.of(200,401),Set.of(one.get(),two.get()));
        }
        assertEquals(401,get(key,ORIGIN).statusCode());
        assertFalse(logs.getAll().contains(key));
        for(int i=0;i<8;i++) ticket(manager,201);
        ticket(manager,429);
        for(int i=0;i<6;i++) openStream(cashier);
        assertEquals(429,get(ticket(cashier,201),ORIGIN).statusCode());
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(booleans={false,true})
    void catalogAndRollback(boolean reverse) throws Exception {
        if (reverse) {
            var old=a;
            a=b;
            b=old;
            var temp=owner;
            owner=other;
            other=temp;
            manager=token(managerId=account(a,"MANAGER"));
            menu();
        }
        var s=openStream(waiter);
        var k=openStream(kitchen);
        var c=openStream(cashier);
        var all=openStream(manager);
        var isolated=openStream(other);
        tx.executeWithoutResult(status->{
            events.publishEvent(Signal.order(a,"ORDER_OPENED",UUID.randomUUID()));
            status.setRollbackOnly();
        });
        String path=open(true);
        var key=UUID.randomUUID();
        var result=send(waiter,path+"/batches",batch(0),201,key);
        assertEquals(result,send(waiter,path+"/batches",batch(0),201,key));
        call("PUT",TABLE+"/"+table,owner,Map.of("label","02","capacity",3,"version",0),200);
        send(waiter,path+"/closing",rev(1),200);
        send(waiter,path+"/reopen",rev(2),200);
        send(manager,path+"/payments",override(3),201);
        String item=result.get("itemIds").get(0).asString();
        send(kitchen,advance(item),stage(0),200);
        send(kitchen,advance(item),stage(1),200);
        send(waiter,"/orders/items/"+item+"/deliver",rev(2),200);
        call("PATCH",TABLE+"/"+table+"/status",owner,state(false,1),200);
        call("PATCH",TABLE+"/"+table+"/status",owner,state(true,2),200);
        call("PUT",TABLE+"/"+table,owner,Map.of("label","02","capacity",5,"version",3),200);
        String empty=open(true);
        send(waiter,empty+"/cancel",Map.of("version",0,"reason","Erro"),200);
        add(TABLE,Map.of("label","03","capacity",2));
        call("POST",TABLE,other,Map.of("label","99","capacity",2),201);
        expect(isolated,"TABLE_CREATED");
        expect(s,"ORDER_OPENED","ORDER_BATCH_SENT","TABLE_LABEL_CHANGED","BILL_REQUESTED","ORDER_REOPENED",
                "PAYMENT_CONFIRMED","ORDER_CLOSED","ITEM_STARTED","ITEM_READY","ITEM_DELIVERED","TABLE_DEACTIVATED","TABLE_ACTIVATED",
                "TABLE_UPDATED","ORDER_OPENED","EMPTY_ORDER_CANCELLED","TABLE_CREATED");
        expect(k,"ORDER_BATCH_SENT","QUEUE_LABEL_CHANGED","ITEM_STARTED","ITEM_READY");
        expect(c,"ORDER_OPENED","ORDER_BATCH_SENT","TABLE_LABEL_CHANGED","BILL_REQUESTED","ORDER_REOPENED",
                "PAYMENT_CONFIRMED","ORDER_CLOSED","ITEM_STARTED","ITEM_READY","ITEM_DELIVERED","ORDER_OPENED","EMPTY_ORDER_CANCELLED");
        expect(all,"ORDER_OPENED","ORDER_BATCH_SENT","TABLE_LABEL_CHANGED","QUEUE_LABEL_CHANGED","BILL_REQUESTED","ORDER_REOPENED",
                "PAYMENT_CONFIRMED","ORDER_CLOSED","ITEM_STARTED","ITEM_READY","ITEM_DELIVERED","TABLE_DEACTIVATED",
                "TABLE_ACTIVATED","TABLE_UPDATED","ORDER_OPENED","EMPTY_ORDER_CANCELLED","TABLE_CREATED");
    }

    void closed(BufferedReader reader) throws Exception {
        assertNull(CompletableFuture.supplyAsync(()->{
            try { return reader.readLine(); } catch(IOException ex) { throw new UncheckedIOException(ex); }
        }).get(2,TimeUnit.SECONDS));
    }

    @Test void mixedBatchAndDisconnectedPeer(CapturedOutput output) throws Exception {
        var reader=openStream(manager);
        var disconnected=openStream(kitchen);
        disconnected.close();
        String path=open(false);
        var lines=java.util.stream.IntStream.range(0,50)
                .mapToObj(i->i%2==0?line(food,"18.00",3):line(coffee,"6.00",2)).toList();
        send(waiter,path+"/batches",Map.of("version",0,"items",lines),201);
        expect(reader,"ORDER_OPENED");
        assertEquals("event: change",reader.readLine());
        var batch=json.readTree(reader.readLine().substring(6));
        assertEquals("ORDER_BATCH_SENT",batch.get("type").asString());
        assertEquals(50,batch.get("items").size());
        assertEquals("",reader.readLine());
        var ids=new HashSet<String>();
        for (int i=0;i<50;i++) {
            var line=batch.get("items").get(i);
            assertEquals(i%2==0?"KITCHEN":"BAR",line.get("destination").asString());
            assertTrue(ids.add(line.get("itemId").asString()));
        }
        var payment=installment(1,"PIX","1650.00");
        var key=UUID.randomUUID();
        var paid=send(cashier,path+"/payments",payment,201,key);
        assertEquals(paid,send(cashier,path+"/payments",payment,201,key));
        expect(reader,"PAYMENT_CONFIRMED","ORDER_CLOSED");
        send(kitchen,advance(batch.get("items").get(0).get("itemId").asString()),stage(0),200);
        expect(reader,"ITEM_STARTED");
        assertEquals(1,count("payment"));
        assertFalse(output.getAll().contains("AuthorizationDeniedException"));
    }

    @Test void stalledTcpClient() throws Exception {
        try (var socket=new Socket()) {
            socket.setReceiveBufferSize(1024);
            socket.connect(new InetSocketAddress("127.0.0.1",port));
            socket.setSoTimeout(2500);
            var key=ticket(kitchen,201);
            socket.getOutputStream().write(("GET /events/stream?ticket="+key+" HTTP/1.1\r\nHost: localhost:"+port+
                    "\r\nOrigin: "+ORIGIN+"\r\nConnection: close\r\n\r\n").getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            var lines=java.util.stream.IntStream.range(0,50).mapToObj(i->new Signal.Line(UUID.randomUUID(),"BAR")).toList();
            var batch=Signal.batch(a,UUID.randomUUID(),UUID.randomUUID(),Instant.now(),lines);
            var active=(Map<?,?>)org.springframework.test.util.ReflectionTestUtils.getField(registry,"active");
            Object target=null;
            for(int i=0;i<200 && target==null;i++) {
                Thread.sleep(10);
                synchronized(registry) {
                    for (var entry:active.entrySet())
                        if (((EventRegistry.Reservation)entry.getKey()).access().tenant().equals(a)) target=entry.getValue();
                }
            }
            assertNotNull(target);
            boolean stalled=false;
            int sent=0;
            for (;sent<5000 && !stalled;sent++) {
                registry.deliver(batch);
                Thread.sleep(2);
                synchronized(target) {
                    var task=(Future<?>)org.springframework.test.util.ReflectionTestUtils.getField(target,"stalled");
                    stalled=task!=null && !task.isDone();
                }
            }
            assertTrue(stalled);
            long start=System.nanoTime();
            var pool=(ThreadPoolExecutor)org.springframework.test.util.ReflectionTestUtils.getField(registry,"writers");
            assertEquals(0,pool.getActiveCount());
            var fast=openStream(owner);
            open(false);
            expect(fast,"ORDER_OPENED");
            while (System.nanoTime()-start<TimeUnit.SECONDS.toNanos(7)) {
                synchronized(registry) { if (!active.containsValue(target)) break; }
                Thread.sleep(20);
            }
            long elapsed=TimeUnit.NANOSECONDS.toMillis(System.nanoTime()-start);
            System.out.println("SSE frames="+sent+" stall_ms="+elapsed+" heap_bytes="+
                    java.lang.management.ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed());
            assertEquals(0,((Queue<?>)org.springframework.test.util.ReflectionTestUtils.getField(target,"queue")).size());
            assertTrue(elapsed>=4800 && elapsed<6200);
            socket.getInputStream().transferTo(OutputStream.nullOutputStream());
        }
    }

    @Test void revocations() throws Exception {
        var stream=openStream(owner);
        var pending=ticket(owner,201);
        call("POST","/auth/logout",owner,null,204);
        closed(stream);
        assertEquals(401,get(pending,ORIGIN).statusCode());
        sql.update("update user_account set password_hash=? where id=?",encoder.encode(password),ownerId);
        owner=token(ownerId);
        stream=openStream(owner);
        change(owner,password,password+"a",204);
        closed(stream);
        stream=openStream(waiter);
        owner=token(ownerId);
        var member=TEAM+"/"+waiterId;
        call("PUT",member,owner,Map.of("name","Bia","role","WAITER","email",waiterId+"@example.test","version",0),200);
        open(false);
        expect(stream,"ORDER_OPENED");
        call("PUT",member,owner,Map.of("name","Bia","role","WAITER","email",UUID.randomUUID()+"@example.test","version",1),200);
        closed(stream);
        stream=openStream(token(waiterId));
        call("PATCH",member+"/status",owner,state(false,2),200);
        closed(stream);
        stream=openStream(manager);
        pending=ticket(manager,201);
        var admin=accounts.findByEmail(email).orElseThrow().id;
        boolean original=accounts.findById(admin).orElseThrow().mustChangePassword;
        sql.update("update user_account set must_change_password=false where id=?",admin);
        try {
        ticket(token(admin),403);
        call("PATCH","/admin/tenants/"+a+"/status",token(admin),state(false,0),200);
        } finally { sql.update("update user_account set must_change_password=? where id=?",original,admin); }
        closed(stream);
        assertEquals(401,get(pending,ORIGIN).statusCode());
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/OrderingFixture.java

~~~~~~java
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
        sql.update("""
                insert into cash_register_shift(id,tenant_id,opened_by,opened_at,opening_float,operational_date)
                values(?,?,?,clock_timestamp(),100,current_date)
                """,shift,a,managerId);
    }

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

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/OrderingTest.java

~~~~~~java
package br.com.comanda.identity;

import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.dao.DataAccessException;
import tools.jackson.databind.JsonNode;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

class OrderingTest extends OrderingFixture {
    @Test void tableLifecycle() throws Exception {
        String order=open(true);
        assertEquals("INVALID_TRANSITION",code(send(waiter,order+"/closing",rev(0),409)));
        var opening=send(waiter,ROOT,seated(),409);
        assertEquals("TABLE_IN_USE",code(opening));
        assertEquals("Esta mesa já possui uma comanda aberta.",opening.get("message").asString());
        var disabling=call("PATCH",TABLE+"/"+table+"/status",owner,state(false,0),409);
        assertEquals("TABLE_IN_USE",code(disabling));
        assertEquals("Encerre a comanda antes de desativar a mesa.",disabling.get("message").asString());
        assertEquals(1,read(ROOT+"/tables?state=OCCUPIED").get("totalElements").asInt());
        var result=send(waiter,order+"/batches",batch(0),201);
        assertEquals("30.00",result.get("subtotal").asString());
        assertEquals("30.00",read(ROOT).get("items").get(0).get("subtotal").asString());
        send(waiter,order+"/cancel",Map.of("version",1,"reason","Erro"),409);
        send(cashier,order+"/closing",rev(1),200);
        call("PATCH",TABLE+"/"+table+"/status",manager,state(false,0),409);
        send(waiter,order+"/batches",batch(2),409);
        send(waiter,order+"/reopen",rev(2),200);
        assertEquals("PRODUCTION_PENDING",code(send(cashier,order+"/payments",pay(3),409)));
        for (String dest:List.of("KITCHEN","BAR")) {
            var cards=call("GET","/kitchen/items?destination="+dest,kitchen,null,200);
            assertEquals(1,cards.get("items").size());
            assertFalse(cards.toString().matches("(?is).*(price|subtotal|payment|closed|open).*"));
            String item=cards.get("items").get(0).get("itemId").asString();
            send(kitchen,advance(item),Map.of("version",0,"productionStatus","READY"),409);
            send(kitchen,advance(item),stage(0),200);
            send(cashier,order+"/payments",pay(3),409);
            send(kitchen,advance(item),stage(1),200);
        }
        assertEquals(0,read("/kitchen/items").get("totalElements").asInt());
        send(manager,order+"/payments",override(3),409);
        send(cashier,order+"/payments",pay(3),201);
        assertEquals(1,read(ROOT+"/tables?state=FREE").get("items").size());
        call("PATCH",TABLE+"/"+table+"/status",manager,state(false,0),200);
        assertEquals(0,read(ROOT+"/tables").get("items").size());
        var ready=read(ROOT+"/ready-items").get("items");
        assertEquals(2,ready.size());
        for (var row:ready) {
            String path="/orders/items/"+row.get("itemId").asString()+"/deliver";
            send(waiter,path,rev(2),200);
            send(waiter,path,rev(2),409);
        }
        assertEquals(0,read(ROOT+"/ready-items").get("items").size());
        assertEquals(2,count("order_item"));
        assertEquals(2,sql.queryForObject("select count(*) from order_item where tenant_id=? and delivered_by=? and ready_by=started_by",
                Integer.class,a,waiterId));
    }

    @Test void emptyAndOverride() throws Exception {
        for (boolean seated:List.of(true,false)) for (boolean closing:List.of(true,false)) {
            String order=open(seated);
            if (closing) sql.update("update customer_order set status='CLOSING' where id=?",id(order));
            send(waiter,order+"/cancel",Map.of("version",0,"reason","Engano"),200);
        }
        assertEquals(4,sql.queryForObject("select count(*) from audit_event where actor_id=? and reason='Engano' and actor_role='WAITER'",Integer.class,waiterId));
        String order=open(true);
        send(waiter,order+"/batches",batch(0),201);
        UUID key=UUID.randomUUID();
        send(cashier,ROOT+"/"+UUID.randomUUID()+"/payments",override(1),403,key);
        send(manager,order+"/payments",override(1),201,key);
        assertEquals(3,sql.queryForObject("""
                select count(*) from audit_event where correlation_id=(select correlation_id from audit_event
                where tenant_id=? and action='CLOSING_OVERRIDDEN' and reason='Viagem')
                """,Integer.class,a));
        sql.update("update user_account set role='CASHIER',auth_version=auth_version+1 where id=?",managerId);
        send(token(managerId),order+"/payments",override(1),403,key);
        assertEquals("IDEMPOTENCY_CONFLICT",code(send(token(managerId),order+"/payments",pay(1),409,key)));
        String next=open(true);
        assertNotEquals(read(order).get("number"),read(next).get("number"));
        for(var item:read("/kitchen/items").get("items")) {
            assertEquals(read(order).get("number"),item.get("number"));
            send(kitchen,advance(item.get("itemId").asString()),stage(0),200);
        }
    }

    @Test void counterAndPaymentContract() throws Exception {
        String second=open(false);
        send(cashier,second+"/payments",pay(0),409);
        for(String method:List.of("CASH","PIX","CREDIT_CARD","DEBIT_CARD")) {
            String order=open(false);
            String path=order+"/payments";
            send(waiter,order+"/batches",batch(0),201);
            for(String amount:List.of("29.99","30.01","0.00"))
                send(cashier,path,Map.of("version",1,"method",method,"receivedAmount",amount),409);
            for(String extra:List.of("\"overrideReason\":\"a\"","\"overridePendingProduction\":false",
                    "\"overridePendingProduction\":true","\"overridePendingProduction\":true,\"overrideReason\":\"\"",
                    "\"overridePendingProduction\":null","\"overridePendingProduction\":false,\"overrideReason\":\"a\""))
                send(cashier,path,json.writeValueAsString(pay(1)).replace("{","{"+extra+","),400);
            send(owner,path,override(1),409);
            var result=send(cashier,path,installment(1,method,"30.00"),201);
            assertEquals("0.00",result.get("changeAmount").asString());
            assertEquals("CLOSED",read(order).get("status").asString());
        }
        assertEquals(8,read("/kitchen/items").get("totalElements").asInt());
        assertEquals(1,read(ROOT).get("totalElements").asInt());
        assertEquals("OPEN",read(second).get("status").asString());
    }

    @Test void strictAndSnapshots() throws Exception {
        String order=open(false),path=order+"/batches";
        String raw=json.writeValueAsString(batch(0));
        for(String bad:List.of(raw+"{}",raw.replace("\"version\":0","\"version\":0.0"),
                raw.replace("\"quantity\":2","\"quantity\":2,\"quantity\":1"),
                raw.replace("\"6.00\"","6"),raw.replace("6.00","6.000"),raw.replace("{","{\"total\":1,"),
                raw.replace("{","{\"tenantId\":1,"))) send(waiter,path,bad,400);
        call("GET",ROOT+"/bad-id",owner,null,404);
        call("GET",path,owner,null,405);
        for (String key:List.of("x","1-2-3-4-5",UUID.randomUUID()+","+UUID.randomUUID())) {
            int status=mvc.perform(post(path).header("Authorization",owner).header("Idempotency-Key",key)
                    .contentType("application/json").content(raw)).andReturn().getResponse().getStatus();
            assertEquals(400,status);
        }
        for (String media:List.of("text/plain","application/json;charset=iso-8859-1")) {
            int status=mvc.perform(post(path).header("Authorization",owner).header("Idempotency-Key",UUID.randomUUID())
                    .contentType(media).content(raw)).andReturn().getResponse().getStatus();
            assertEquals(415,status);
        }
        send(waiter,path,raw,400,null);
        send(waiter,path," ".repeat(131073),413);
        call("GET",ROOT+"/products?ids="+coffee+","+coffee,owner,null,400);
        call("GET",ROOT+"/products?ids="+coffee+"&ids="+food,owner,null,400);
        call("GET",ROOT+"/products?ids=bad",owner,null,400);
        call("GET",ROOT+"/products?ids="+String.join(",",java.util.stream.Stream.generate(()->UUID.randomUUID().toString()).limit(51).toList()),owner,null,400);
        assertEquals(1,read(ROOT+"/products?ids="+coffee+","+UUID.randomUUID()).get("totalElements").asInt());
        assertEquals(0,call("GET",ROOT+"/products?ids="+coffee,other,null,200).get("totalElements").asInt());
        for(int q:List.of(0,1000)) send(waiter,path,Map.of("version",0,"items",List.of(line(food,"18.00",q))),400);
        for(int n:List.of(0,51)) send(waiter,path,Map.of("version",0,"items",Collections.nCopies(n,line(food,"18.00",1))),400);
        send(waiter,path,batch(0),201);
        var edit=product(cat,"0.01");
        edit.put("version",0);
        call("PUT",PRODUCT+"/"+coffee,owner,edit,200);
        assertEquals("PRICE_CHANGED",code(send(waiter,path,batch(1),409)));
        send(waiter,path,Map.of("version",1,"items",Collections.nCopies(50,line(coffee,"0.01",999))),201);
        call("PATCH",CAT+"/"+cat+"/status",owner,state(false,0),200);
        assertEquals("PRODUCT_UNAVAILABLE",code(send(waiter,path,batch(2),409)));
        assertEquals(0,read(ROOT+"/products?ids="+coffee).get("totalElements").asInt());
        assertEquals("529.50",read(order).get("subtotal").asString());
        assertEquals(1,sql.queryForObject("""
                select count(*) from order_item where tenant_id=? and product_name_snapshot='Café'
                and unit_price_snapshot=6 and destination_snapshot='BAR'
                """,Integer.class,a));
    }

    @Test void productFilterDefaultsAndValidationOrder() throws Exception {
        var ids=new HashSet<>(List.of(coffee,food));
        for (int i=0;i<23;i++)
            ids.add(add(PRODUCT,Map.of("name","Extra "+i,"categoryId",cat,"destination","BAR","price","1.00")));
        String products=ROOT+"/products?";
        String filter="ids="+String.join(",",ids);
        var result=read(products+filter);
        assertEquals(50,result.get("size").asInt());
        assertEquals(25,result.get("items").size());
        var returned=new HashSet<String>();
        for (var row:result.get("items")) returned.add(row.get("id").asString());
        assertEquals(ids,returned);
        assertEquals(5,read(products+filter+"&size=20&page=1").get("items").size());
        assertEquals(20,read(ROOT+"/products").get("items").size());

        String foreign="categoryId="+call("POST",CAT,other,Map.of("name","Menu"),201).get("id").asString();
        call("GET",products+foreign+"&"+filter,waiter,null,404);
        String excessive=String.join(",",java.util.stream.Stream.generate(()->UUID.randomUUID().toString()).limit(51).toList());
        for (String bad:List.of("invalido",coffee+","+coffee.toUpperCase(Locale.ROOT),excessive)) {
            for (String query:List.of(foreign+"&ids="+bad,"ids="+bad+"&"+foreign)) {
                var failure=call("GET",products+query,waiter,null,400);
                assertEquals("VALIDATION_ERROR",code(failure));
                assertTrue(failure.path("fields").has("ids"));
            }
        }
        assertTrue(call("GET",products+"categoryId=invalido",waiter,null,400).path("fields").has("categoryId"));
    }

    @Test void operationalAuditExcludesPrivateData(CapturedOutput output) throws Exception {
        String label="Cliente-"+UUID.randomUUID(), notes="Nota-"+UUID.randomUUID();
        UUID openKey=UUID.randomUUID(), batchKey=UUID.randomUUID();
        var input=Map.of("serviceType","COUNTER","customerLabel",label);
        String order=ROOT+"/"+send(waiter,ROOT,input,201,openKey).get("orderId").asString();
        var line=Map.of("productId",coffee,"quantity",5,"expectedUnitPrice","6.00","notes",notes);
        var batch=Map.of("version",0,"items",List.of(line));
        var sent=send(waiter,order+"/batches",batch,201,batchKey);
        send(waiter,order+"/batches",batch,201,batchKey);
        String item=sent.get("itemIds").get(0).asString();
        send(waiter,order+"/closing",rev(1),200);
        send(waiter,order+"/reopen",rev(2),200);
        send(cashier,order+"/payments",pay(3),201);
        send(kitchen,advance(item),stage(0),200);
        send(kitchen,advance(item),stage(1),200);
        send(waiter,ROOT+"/items/"+item+"/deliver",rev(2),200);
        send(waiter,open(false)+"/cancel",Map.of("version",0,"reason","Engano"),200);
        String seated=open(true);
        send(waiter,seated+"/batches",batch(0),201);
        send(manager,seated+"/payments",override(1),201);

        var actions=sql.queryForList("select action from audit_event where tenant_id=?",String.class,a);
        assertTrue(actions.containsAll(List.of("ORDER_OPENED","BATCH_SENT","BILL_REQUESTED","ORDER_REOPENED",
                "ORDER_CLOSED","PAYMENT_CONFIRMED","ITEM_STARTED","ITEM_READY","ITEM_DELIVERED",
                "EMPTY_ORDER_CANCELLED","CLOSING_OVERRIDDEN")));
        assertEquals(2,Collections.frequency(actions,"BATCH_SENT"));
        String history=String.join("\n",sql.queryForList(
                "select to_jsonb(e)::text from audit_event e where tenant_id=?",String.class,a));
        String logs=output.getAll();
        for (String value:List.of("customerLabel","notes","Idempotency-Key",label,notes,openKey.toString(),batchKey.toString(),
                waiter.substring(7),cashier.substring(7),kitchen.substring(7),manager.substring(7),owner.substring(7))) {
            assertFalse(history.contains(value),"Dados privados na auditoria");
            assertFalse(logs.contains(value),"Dados privados nos logs");
        }
    }

    @Test void permissionsAndIsolation() throws Exception {
        String order=open(true);
        String item=send(waiter,order+"/batches",batch(0),201).get("itemIds").get(0).asString();
        assertEquals(1,sql.update("update tenant_settings set allow_waiter_close_order=true where tenant_id=?",a));
        assertEquals("PRODUCTION_PENDING",code(send(waiter,order+"/payments",pay(1),409)));
        UUID pending=account(a,"OWNER");
        sql.update("update user_account set must_change_password=true where id=?",pending);
        var admin=accounts.findByEmail(email).orElseThrow();
        sql.update("update user_account set must_change_password=false where id=?",admin.id);
        try {
            String forced=token(pending);
            for (String actor:List.of(token(admin.id),owner,manager,waiter,kitchen,cashier)) {
                boolean g=actor.equals(owner)||actor.equals(manager);
                boolean s=g||actor.equals(waiter), k=g||actor.equals(kitchen), c=g||actor.equals(cashier);
                var gets=Map.of(ROOT,s||c,order,s||c,ROOT+"/tables",s,ROOT+"/categories",s,ROOT+"/products",s,
                        ROOT+"/ready-items",s,"/kitchen/items",k);
                var posts=Map.of(ROOT,s,order+"/batches",s,order+"/cancel",s,order+"/closing",s||c,order+"/reopen",s||c,
                        order+"/payments",s||c,advance(item),k,ROOT+"/items/"+item+"/deliver",s);
                for (var routes:List.of(gets,posts)) for (var entry:routes.entrySet()) {
                    String method=routes==gets?"GET":"POST",path=entry.getKey();
                    call(method,path,null,null,401);
                    assertEquals("PASSWORD_CHANGE_REQUIRED",code(call(method,path,forced,null,403)));
                    call(method,path,actor,routes==gets?null:"{}",entry.getValue()?(routes==gets?200:400):403);
                }
            }
        } finally {
            sql.update("update user_account set must_change_password=? where id=?",admin.mustChangePassword,admin.id);
        }
        call("GET",order,other,null,404);
        call("GET",ROOT+"/products?categoryId="+cat,other,null,404);
        send(other,ROOT,seated(),404);
        send(other,advance(item),stage(0),404);
        send(other,order+"/payments",pay(1),404);
        assertEquals(0,call("GET","/kitchen/items",other,null,200).get("totalElements").asInt());
        String foreign=ROOT+"/"+send(other,ROOT,COUNTER,201).get("orderId").asString();
        send(other,foreign+"/batches",batch(0),404);
        send(owner,foreign+"/closing",rev(0),404);
    }

    @Test void databaseInvariants() throws Exception {
        String order=open(true);
        send(waiter,order+"/batches",batch(0),201);
        send(manager,order+"/payments",override(1),201);
        String scope=" where tenant_id='"+a+"'";
        for(String statement:List.of("update order_item set notes='x'"+scope,"update order_item set production_status='READY'"+scope,
                "update order_batch set sent_at=clock_timestamp() where false","delete from order_item where false",
                "truncate payment","delete from payment where false","update payment set method='CASH' where false",
                "update customer_order set tenant_id=null"+scope,"update customer_order set table_id=null"+scope,
                "update customer_order set opened_by='"+account(b,"OWNER")+"'"+scope,
                "insert into payment select gen_random_uuid(),tenant_id,order_id,received_by,confirmed_at,method,status,received_amount,applied_amount,change_amount from payment"+scope,
                "insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,unit_price_snapshot,quantity,total_price_snapshot,destination_snapshot) select gen_random_uuid(),tenant_id,batch_id,'"+food+"',product_variant_id,'x',1,1,1,'BAR' from order_item"+scope+" and product_id='"+coffee+"'",
                "insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,unit_price_snapshot,quantity,total_price_snapshot,destination_snapshot) select gen_random_uuid(),tenant_id,batch_id,product_id,product_variant_id,'x',1,1,2,'BAR' from order_item"+scope))
            assertThrows(DataAccessException.class,()->sql.execute(statement));
        open(true);
        assertThrows(DataAccessException.class,()->sql.update("""
                insert into customer_order(id,tenant_id,number,service_type,table_id,opened_by)
                values(gen_random_uuid(),?,'000000001','TABLE',?,?)
                """,a,UUID.fromString(table),ownerId));
    }

    JsonNode twice(String actor,String path,Object body,int status) throws Exception {
        UUID key=UUID.randomUUID();
        var first=new java.util.concurrent.atomic.AtomicReference<JsonNode>();
        var second=new java.util.concurrent.atomic.AtomicReference<JsonNode>();
        queue("tenant",a,()->first.getAndSet(send(actor,path,body,status,key)),()->second.getAndSet(send(actor,path,body,status,key)));
        assertEquals(first.get(),second.get());
        assertEquals(first.get(),send(actor,path,body,status,key));
        return first.get();
    }

    @Test @Timeout(90) void concurrentReplayAndConflicts() throws Exception {
        String order=ROOT+"/"+twice(waiter,ROOT,COUNTER,201).get("orderId").asString();
        String item=twice(waiter,order+"/batches",batch(0),201).get("itemIds").get(0).asString();
        twice(cashier,order+"/closing",rev(1),200);
        twice(waiter,order+"/reopen",rev(2),200);
        twice(cashier,order+"/payments",pay(3),201);
        twice(kitchen,advance(item),stage(0),200);
        twice(kitchen,advance(item),stage(1),200);
        twice(waiter,ROOT+"/items/"+item+"/deliver",rev(2),200);
        twice(waiter,open(true)+"/cancel",Map.of("version",0,"reason","Erro"),200);
        assertEquals(1,count("payment"));
        assertEquals(1,count("order_batch"));
        UUID key=UUID.randomUUID();
        var receipt=send(owner,ROOT,COUNTER,201,key);
        send(owner,ROOT,seated(),409,key);
        String path=ROOT+"/"+receipt.get("orderId").asString();
        send(owner,path+"/batches",batch(0),201,key);
        send(owner,path+"/batches",batch(1),409,key);
        send(owner,path+"/batches",Map.of("version",0,"items",List.of(line(food,"18.00",1),line(coffee,"6.00",2))),409,key);
        send(owner,order+"/batches",batch(0),409,key);
        send(owner,path+"/payments",pay(1),201,key);
        assertEquals(receipt,send(owner,ROOT,COUNTER,201,key));
        send(manager,ROOT,COUNTER,201,key);
        send(other,ROOT,COUNTER,201,key);
    }

    @Test @Timeout(90) void serialization() throws Exception {
        queue("dining_table",UUID.fromString(table),()->send(waiter,ROOT,seated(),201),()->send(owner,ROOT,seated(),409));
        String order=ROOT+"/"+read(ROOT).get("items").get(0).get("orderId").asString();
        queue("customer_order",id(order),()->send(waiter,order+"/batches",batch(0),201),
                ()->send(manager,order+"/cancel",Map.of("version",0,"reason","x"),409));
        String item=read(order).get("items").get(0).get("itemId").asString();
        queue("order_item",UUID.fromString(item),()->send(kitchen,advance(item),stage(0),200),
                ()->send(manager,advance(item),stage(0),409));
        queue("dining_table",UUID.fromString(table),()->send(manager,order+"/payments",override(1),201),
                ()->send(owner,order+"/payments",override(1),409));
        queue("dining_table",UUID.fromString(table),()->call("PATCH",TABLE+"/"+table+"/status",owner,state(false,0),200),
                ()->send(waiter,ROOT,seated(),409));
        String counter=open(false);
        send(waiter,counter+"/batches",batch(0),201);
        queue("customer_order",id(counter),()->send(waiter,counter+"/batches",batch(1),201),
                ()->send(cashier,counter+"/payments",pay(1),409));
        assertEquals("60.00",read(counter).get("subtotal").asString());
        assertEquals(1,count("payment"));
        queue("user_account",waiterId,()->sql.update("update user_account set auth_version=auth_version+1 where id=?",waiterId),
                ()->send(waiter,ROOT,COUNTER,401));
    }

    @Test void rollbackAndRetry() throws Exception {
        String order=open(true);
        for (String action:List.of("BATCH_SENT","CLOSING_OVERRIDDEN","PAYMENT_CONFIRMED","ORDER_CLOSED","result")) {
            boolean batch=action.equals("BATCH_SENT");
            String target=action.equals("result")?"idempotency_record":"audit_event";
            String condition=action.equals("result")?"response_status is null":"action<>'"+action+"'";
            int events=count("audit_event"),records=count("idempotency_record");
            UUID key=UUID.randomUUID();
            sql.execute("alter table "+target+" add constraint force_failure check ("+condition+") not valid");
            try {
                send(manager,order+(batch?"/batches":"/payments"),batch?batch(0):override(1),503,key);
            } finally {
                sql.execute("alter table "+target+" drop constraint force_failure");
            }
            assertEquals(events,count("audit_event"));
            assertEquals(records,count("idempotency_record"));
            assertEquals(0,count("payment"));
            assertEquals(batch?0:2,count("order_item"));
            assertEquals("OPEN",read(order).get("status").asString());
            if (batch) send(manager,order+"/batches",batch(0),201,key);
            if (action.equals("result")) send(manager,order+"/payments",override(1),201,key);
        }
    }

    @Test @Timeout(90) void contentionAndProgress() throws Exception {
        String order=open(false);
        String first=send(waiter,order+"/batches",batch(0),201).get("itemIds").get(0).asString();
        try (var pool=Executors.newVirtualThreadPerTaskExecutor();var connection=dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try(var statement=connection.prepareStatement("select id from order_item where id=? for update")) {
                statement.setObject(1,UUID.fromString(first));
                assertTrue(statement.executeQuery().next());
                try {
                    var blocked=pool.submit(()->send(kitchen,advance(first),stage(0),200));
                    waiting(1);
                    var payment=pool.submit(()->send(cashier,order+"/payments",pay(1),201));
                    payment.get(5,TimeUnit.SECONDS);
                    send(other,ROOT,COUNTER,201);
                    assertFalse(blocked.isDone());
                    connection.rollback();
                    blocked.get(5,TimeUnit.SECONDS);
                } finally { connection.rollback(); }
            }
        }
        String seated=open(true);
        String item=send(waiter,seated+"/batches",Map.of("version",0,"items",List.of(line(coffee,"6.00",5))),201)
                .get("itemIds").get(0).asString();
        send(kitchen,advance(item),stage(0),200);
        queue("order_item",UUID.fromString(item),()->send(kitchen,advance(item),stage(1),200),
                ()->send(cashier,seated+"/payments",pay(1),201));
        String next=open(false);
        send(owner,next+"/batches",batch(0),201);
        send(owner,next+"/closing",rev(1),200);
        queue("customer_order",id(next),()->send(waiter,next+"/reopen",rev(2),200),
                ()->send(cashier,next+"/payments",pay(2),409));
        queue("customer_order",id(next),()->send(cashier,next+"/payments",pay(3),201),
                ()->send(waiter,next+"/batches",batch(3),409));
        String empty=open(false);
        queue("customer_order",id(empty),()->send(owner,empty+"/cancel",Map.of("version",0,"reason","x"),200),
                ()->send(waiter,empty+"/batches",batch(0),409));
    }

    @Test @Timeout(90) void catalogRaces() throws Exception {
        String order=open(false);
        var edit=product(cat,"5.99");
        edit.put("version",0);
        queue("product",UUID.fromString(coffee),()->send(waiter,order+"/batches",batch(0),201),
                ()->call("PUT",PRODUCT+"/"+coffee,owner,edit,200));
        edit.put("version",1);
        edit.put("price","5.98");
        queue("product",UUID.fromString(coffee),()->call("PUT",PRODUCT+"/"+coffee,owner,edit,200),
                ()->send(waiter,order+"/batches",batch(1),409));
        queue("category",UUID.fromString(cat),()->call("PATCH",CAT+"/"+cat+"/status",manager,state(false,0),200),
                ()->send(waiter,order+"/batches",batch(1),409));
        call("PATCH",CAT+"/"+cat+"/status",manager,state(true,1),200);
        queue("product",UUID.fromString(food),()->call("PATCH",PRODUCT+"/"+food+"/status",owner,state(false,0),200),
                ()->send(waiter,order+"/batches",batch(1),409));
        assertEquals("30.00",read(order).get("subtotal").asString());
        assertEquals(1,count("order_batch"));
    }

    int reads() {
        return sql.queryForObject("""
                select sum(calls) from pg_stat_statements where (query ilike 'select %' or query ilike 'with orders%')
                and query not like '%pg_stat_statements%'
                """,Integer.class);
    }

    @Test @Timeout(90) void oppositeRacesAndRevokedReplay() throws Exception {
        queue("dining_table",UUID.fromString(table),()->send(waiter,ROOT,seated(),201),
                ()->call("PATCH",TABLE+"/"+table+"/status",manager,state(false,0),409));
        String order=ROOT+"/"+read(ROOT).get("items").get(0).get("orderId").asString();
        var items=List.of(Map.of("productId",coffee,"expectedUnitPrice","6.00","quantity",2,"notes","Sem açúcar"),
                Map.of("productId",coffee,"expectedUnitPrice","6.00","quantity",3,"notes","Com leite"));
        var result=send(waiter,order+"/batches",Map.of("version",0,"items",items),201);
        String last=result.get("itemIds").get(1).asString();
        for (var item:result.get("itemIds")) send(kitchen,advance(item.asString()),stage(0),200);
        send(kitchen,advance(result.get("itemIds").get(0).asString()),stage(1),200);
        queue("order_item",UUID.fromString(last),()->send(cashier,order+"/payments",pay(1),409),
                ()->send(kitchen,advance(last),stage(1),200));
        send(waiter,order+"/closing",rev(1),200);
        queue("dining_table",UUID.fromString(table),()->send(cashier,order+"/payments",pay(2),201),
                ()->send(waiter,order+"/reopen",rev(2),409));
        UUID key=UUID.randomUUID();
        send(waiter,ROOT,COUNTER,201,key);
        queue("user_account",waiterId,()->sql.update("update user_account set auth_version=auth_version+1 where id=?",waiterId),
                ()->send(waiter,ROOT,COUNTER,401,key));
        assertEquals(1,count("payment"));
        assertEquals(2,count("customer_order"));
    }

    @Test void canonicalReplayAndLimit() throws Exception {
        var key=UUID.randomUUID();
        var result=send(owner,ROOT,seated(),201,key);
        assertEquals(result,send(owner,ROOT,"{\"tableId\":\""+table.toUpperCase(Locale.ROOT)+"\",\"serviceType\":\"TABLE\"}",201,key));
        String order=ROOT+"/"+result.get("orderId").asString();
        sql.update("""
                insert into order_batch(id,tenant_id,order_id,sent_by) values(gen_random_uuid(),?,?,?)
                """,a,id(order),ownerId);
        sql.update("""
                insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,item_type,base_price_snapshot,addons_price_snapshot,flavor_count,option_count,quantity,
                unit_price_snapshot,total_price_snapshot,destination_snapshot)
                select gen_random_uuid(),b.tenant_id,b.id,v.product_id,v.id,'X','SIMPLE',999999999999.99,0,0,0,999,999999999999.99,
                999999999999.99*999,'BAR' from order_batch b join product_variant v on v.tenant_id=b.tenant_id
                cross join generate_series(1,1001) where b.tenant_id=? and v.product_id=?
                """,a,UUID.fromString(coffee));
        sql.update("update product_variant set price=999999999999.99 where tenant_id=? and product_id=?",a,UUID.fromString(coffee));
        assertEquals("ORDER_LIMIT_EXCEEDED",code(send(owner,order+"/batches",
                Map.of("version",0,"items",List.of(line(coffee,"999999999999.99",999))),409)));
        assertEquals(1,count("order_batch"));
        assertEquals(1001,count("order_item"));
    }

    @Test @Timeout(120) void plans() throws Exception {
        sql.execute("create extension if not exists pg_stat_statements");
        sql.update("""
                insert into customer_order(id,tenant_id,number,service_type,customer_label,opened_by,status,closed_by,closed_at)
                select gen_random_uuid(),?,lpad(n::text,9,'0'),'COUNTER','B',?,
                case when n<=100 then 'OPEN' else 'CLOSED' end,case when n>100 then cast(? as uuid) end,
                case when n>100 then clock_timestamp()+interval '1 minute' end from generate_series(1,10000) n
                """,a,ownerId,ownerId);
        sql.update("""
                insert into order_batch(id,tenant_id,order_id,sent_by)
                select gen_random_uuid(),tenant_id,id,? from customer_order where tenant_id=?
                """,ownerId,a);
        sql.update("""
                insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,item_type,base_price_snapshot,addons_price_snapshot,flavor_count,option_count,quantity,
                unit_price_snapshot,total_price_snapshot,destination_snapshot,production_status,started_by,started_at,ready_by,ready_at,
                delivered_by,delivered_at)
                select gen_random_uuid(),b.tenant_id,b.id,v.product_id,v.id,'Café','SIMPLE',6,0,0,0,1,6,6,'BAR',
                case when done then 'DELIVERED' else 'PENDING' end,
                case when done then b.sent_by end,case when done then b.sent_at end,
                case when done then b.sent_by end,case when done then b.sent_at end,
                case when done then b.sent_by end,case when done then b.sent_at end
                from (select *,row_number() over(order by id)>100 as done from order_batch where tenant_id=?) b
                join product_variant v on v.tenant_id=b.tenant_id and v.product_id=?
                """,a,UUID.fromString(coffee));
        sql.execute("analyze customer_order; analyze order_batch; analyze order_item");
        for(String url:List.of(ROOT,"/kitchen/items","/kitchen/items?destination=BAR")) for(int n:List.of(1,100)) {
            sql.execute("select pg_stat_statements_reset()");
            long start=System.nanoTime();
            var result=read(url+(url.contains("?")?"&":"?")+"size="+n);
            long elapsed=System.nanoTime()-start;
            int calls=reads();
            System.out.printf("CD004 %s n=%d reads=%d us=%d bytes=%d%n",url,n,calls,elapsed/1000,json.writeValueAsBytes(result).length);
            assertEquals(n,result.get("items").size());
            assertEquals(3,calls);
        }
        String queue="""
                select i.id,b.sent_at,o.number,o.customer_label,i.quantity,i.notes,i.product_name_snapshot,i.version
                from order_item i join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                join customer_order o on o.tenant_id=b.tenant_id and o.id=b.order_id
                where i.tenant_id=? and i.production_status in ('PENDING','IN_PROGRESS')
                """;
        for(String condition:List.of(""," and i.destination_snapshot='BAR'"))
            sql.queryForList("explain (analyze,buffers) "+queue+condition+" order by b.sent_at,i.id limit 100",String.class,a)
                    .forEach(row->System.out.println("CD004 PLAN "+row));
        String order=open(false);
        int version=0, baseline=0;
        for (int n:List.of(1,50)) {
            sql.execute("select pg_stat_statements_reset()");
            long start=System.nanoTime();
            send(waiter,order+"/batches",Map.of("version",version++,"items",Collections.nCopies(n,line(coffee,"6.00",1))),201);
            long elapsed=System.nanoTime()-start;
            int calls=reads();
            System.out.printf("CD004 batch n=%d reads=%d us=%d%n",n,calls,elapsed/1000);
            if (n==1) baseline=calls;
            else assertEquals(baseline,calls);
        }
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/RegisterTest.java

~~~~~~java
package br.com.comanda.identity;

import java.util.*;
import java.util.concurrent.*;
import org.postgresql.util.PSQLException;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataAccessException;
import static org.junit.jupiter.api.Assertions.*;

class RegisterTest extends OrderingFixture {
    static final String ROOT_SHIFT="/cash-register/shifts";
    String path() { return ROOT_SHIFT+"/"+shift; }
    Object counts(String cash,String pix) {
        return Map.of("CASH",cash,"PIX",pix,"CREDIT_CARD","0.00","DEBIT_CARD","0.00");
    }
    Object close(Object totals) {
        return Map.of("version",0,"expectedTotals",totals,"countedAmounts",counts("180.00","60.00"));
    }

    @Test void reconciliationAndReplay() throws Exception {
        var order=open(false);
        send(waiter,order+"/batches",Map.of("version",0,"items",List.of(line(coffee,"6.00",26))),201);
        var first=installment(1,"PIX","60.00");
        first.put("applyServiceFee",true);
        assertTrue(call("GET",order,waiter,null,200).get("activeShiftId").isNull());
        send(waiter,order+"/payments",first,403);
        sql.update("update tenant_settings set allow_waiter_close_order=true where tenant_id=?",a);
        UUID key=UUID.randomUUID();
        var partial=send(waiter,order+"/payments",first,201,key);
        assertEquals("111.60",partial.get("remainingBalance").asString());
        assertEquals(waiterId.toString(),partial.get("receivedBy").asString());
        send(waiter,order+"/reopen",rev(2),409);
        sql.update("update tenant_settings set allow_waiter_close_order=false,service_fee_percentage=0 where tenant_id=?",a);
        send(waiter,order+"/payments",first,403,key);
        var cash=Map.of("method","CASH","receivedAmount","120.00","shiftId",shift,"version",2);
        var receipt=send(cashier,order+"/payments",cash,201,key);
        assertEquals("8.40",receipt.get("changeAmount").asString());
        assertEquals("171.60",read(order).get("paidAmount").asString());
        var stale=close(read(path()).get("totals"));
        for (String type:List.of("DEPOSIT","WITHDRAWAL")) {
            var move=Map.of("type",type,"amount",type.equals("DEPOSIT")?"20.00":"50.00","reason","Reserva");
            var movement=send(cashier,path()+"/movements",move,201,key);
            assertEquals(movement,send(cashier,path()+"/movements",move,201,key));
            key=UUID.randomUUID();
        }
        assertEquals("RECONCILIATION_CHANGED",code(send(owner,path()+"/close",stale,409)));
        var totals=read(path()).get("totals");
        assertEquals("181.60",totals.get("expectedAmounts").get("CASH").asString());
        var report=send(owner,path()+"/close",close(totals),200,key);
        assertEquals(report,send(owner,path()+"/close",close(totals),200,key));
        assertEquals(report,read(path()));
        assertEquals("-1.60",report.get("reconciliation").get(0).get("differenceAmount").asString());
        assertEquals("SHIFT_CLOSED",code(send(owner,path()+"/close",close(totals),409)));
        var opening=Map.of("openingFloat","0.00");
        var next=send(owner,ROOT_SHIFT,opening,201,key);
        assertEquals(next,send(owner,ROOT_SHIFT,opening,201,key));
        assertEquals("SHIFT_ALREADY_OPEN",code(send(cashier,ROOT_SHIFT,opening,409)));
        assertEquals(report,read(path()));
    }

    @Test void guards() throws Exception {
        for (String token:List.of(waiter,kitchen)) call("GET",path(),token,null,403);
        call("GET",path(),other,null,404);
        var invalidFloat=assertThrows(DataAccessException.class,()->sql.update("""
                insert into cash_register_shift(id,tenant_id,opened_by,opened_at,operational_date,opening_float)
                values(gen_random_uuid(),?,?,now(),current_date,'NaN')
                """,a,ownerId));
        assertConstraint(invalidFloat,"ck_float");
        var invalidCount=assertThrows(DataAccessException.class,()->sql.update("""
                insert into shift_reconciliation values(?,?,'CASH',0,'NaN','NaN')
                """,a,shift));
        assertConstraint(invalidCount,"ck_counted");
        for (var bad:List.of("NaN","Infinity","-Infinity","0")) assertThrows(DataAccessException.class,()->sql.update("""
                insert into cash_register_movement(id,tenant_id,shift_id,created_by,amount,type,reason,occurred_at,operational_date)
                values(gen_random_uuid(),?,?,?,?::numeric, 'DEPOSIT','Teste',now(),current_date)
                """,a,shift,managerId,bad));
        assertThrows(DataAccessException.class,()->sql.update("update cash_register_shift set status='CLOSED',closed_by=opened_by,closed_at=opened_at,version=1 where id=?",shift));
        assertThrows(DataAccessException.class,()->sql.update("insert into shift_reconciliation values(?,?,'CASH',0,0,0)",a,shift));
        for (var table:List.of("shift_reconciliation","cash_register_movement","cash_register_shift")) {
            assertThrows(DataAccessException.class,()->sql.execute("delete from "+table+" where false"));
            assertThrows(DataAccessException.class,()->sql.execute("truncate "+table+" cascade"));
        }
    }

    private void assertConstraint(DataAccessException error,String name) {
        var pg=assertInstanceOf(PSQLException.class,error.getMostSpecificCause());
        assertEquals("23514",pg.getSQLState());
        assertEquals(name,pg.getServerErrorMessage().getConstraint());
    }

    private static final String LEGACY_PAYMENT="""
            insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount)
            values(gen_random_uuid(),?,?,?,'PIX',30,30)
            """;

    // DDL restrita à transação de teste, revertida pelo Spring. A guarda de turno
    // executaria antes dos CHECKs e ocultaria a restrição sob teste.
    @Test @Transactional void newPaymentRequiresShift() throws Exception {
        String order=open(false);
        sql.execute("alter table payment disable trigger check_open");
        sql.execute("alter table payment drop constraint ck_payment_date");
        assertConstraint(assertThrows(DataAccessException.class,
                ()->sql.update(LEGACY_PAYMENT,a,id(order),ownerId)),"ck_payment_shift");
    }

    @Test @Transactional void historicalPaymentOutsideShift() throws Exception {
        String order=open(false);
        send(waiter,order+"/batches",batch(0),201);
        sql.execute("alter table payment disable trigger check_open");
        sql.execute("alter table payment drop constraint ck_payment_date, drop constraint ck_payment_shift");
        sql.update(LEGACY_PAYMENT,a,id(order),ownerId);
        sql.update("update customer_order set status='CLOSED',closed_by=?,closed_at=clock_timestamp() where id=?",ownerId,id(order));
        var detail=read(order);
        var payment=detail.get("payments").get(0);
        assertTrue(payment.get("shiftId").isNull());
        assertTrue(payment.get("operationalDate").isNull());
        assertTrue(detail.get("serviceFeeApplied").isNull());
        assertTrue(detail.get("serviceFeePercentage").isNull());
        assertEquals("30.00",detail.get("paidAmount").asString());
        assertEquals("0.00",detail.get("remainingBalance").asString());
        var totals=read(path()).get("totals");
        assertEquals(0,totals.get("paymentCount").asInt());
        assertEquals("0.00",totals.get("expectedAmounts").get("PIX").asString());
    }

    @Test void pendingTableAllowsPartialWithoutOverride() throws Exception {
        String order=open(true);
        send(waiter,order+"/batches",batch(0),201);
        sql.update("update tenant_settings set allow_waiter_close_order=true where tenant_id=?",a);
        var partial=installment(1,"PIX","10.00");
        partial.putAll(Map.of("overridePendingProduction",true,"overrideReason","Viagem"));
        for (String actor:List.of(owner,manager))
            assertEquals("OVERRIDE_NOT_APPLICABLE",code(send(actor,order+"/payments",partial,409)));
        var result=send(waiter,order+"/payments",installment(1,"PIX","10.00"),201);
        assertEquals("CLOSING",result.get("status").asString());
        assertEquals("20.00",result.get("remainingBalance").asString());
        assertThrows(DataAccessException.class,()->sql.update(
                "update customer_order set service_fee_applied=true where id=?",id(order)));
    }

    @Test void publicValidationFields() throws Exception {
        assertTrue(send(owner,ROOT_SHIFT,Map.of("openingFloat","-1.00"),400).get("fields").has("openingFloat"));
        assertTrue(send(owner,path()+"/movements",Map.of("type","DEPOSIT","amount","0.00","reason","Teste"),400)
                .get("fields").has("amount"));
        var totals=json.readTree(read(path()).get("totals").toString()).deepCopy();
        var bad=Map.of("version",0,"expectedTotals",totals,"countedAmounts",counts("-0.00","0.00"));
        assertTrue(send(owner,path()+"/close",bad,400).get("fields").has("countedAmounts"));
        var invalid=totals.toString().replace("\"100.00\"","\"-0.00\"");
        assertTrue(send(owner,path()+"/close",close(json.readTree(invalid)),400).get("fields").has("expectedTotals"));
    }

    @Test void competingOpenings() throws Exception {
        send(owner,path()+"/close",close(read(path()).get("totals")),200);
        var outcomes=new ConcurrentLinkedQueue<String>();
        Callable<Void> openShift=()->{
            var request=org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(ROOT_SHIFT)
                    .header("Authorization",cashier).header("Idempotency-Key",UUID.randomUUID())
                    .contentType("application/json").content("{\"openingFloat\":\"0.00\"}");
            var response=mvc.perform(request).andReturn().getResponse();
            var body=json.readTree(response.getContentAsByteArray());
            outcomes.add(response.getStatus()+" "+(response.getStatus()==201?body.get("status").asString():code(body)));
            return null;
        };
        queue("tenant",a,openShift,openShift);
        assertEquals(List.of("201 OPEN","409 SHIFT_ALREADY_OPEN"),outcomes.stream().sorted().toList());
    }

    @Test void independentPaymentsShareShift() throws Exception {
        String first=open(false),second=open(false);
        for(String order:List.of(first,second)) send(waiter,order+"/batches",batch(0),201);
        try(var pool=Executors.newVirtualThreadPerTaskExecutor();var gate=dataSource.getConnection()) {
            gate.setAutoCommit(false);
            try(var lock=gate.prepareStatement("select id from customer_order where id=? for update")) {
                lock.setObject(1,id(first));
                assertTrue(lock.executeQuery().next());
                var blocked=pool.submit(()->send(cashier,first+"/payments",pay(1),201));
                try {
                    waiting(1);
                    pool.submit(()->send(manager,second+"/payments",pay(1),201)).get(5,TimeUnit.SECONDS);
                    assertFalse(blocked.isDone());
                    assertEquals(1,count("payment"));
                } finally { gate.rollback(); }
                blocked.get(5,TimeUnit.SECONDS);
            }
        }
        assertEquals(2,read(path()).get("totals").get("paymentCount").asInt());
    }

    @Test void compensatedMovementsAndRollback() throws Exception {
        var before=read(path()).get("totals");
        for(String type:List.of("DEPOSIT","WITHDRAWAL"))
            send(cashier,path()+"/movements",Map.of("type",type,"amount","10.00","reason","Teste"),201);
        var totals=read(path()).get("totals");
        assertEquals(before.get("expectedAmounts"),totals.get("expectedAmounts"));
        assertEquals("RECONCILIATION_CHANGED",code(send(owner,path()+"/close",close(before),409)));
        var key=UUID.randomUUID();
        int records=count("idempotency_record"),events=count("audit_event");
        for(String table:List.of("audit_event","idempotency_record")) {
            var check=table.equals("audit_event")?"action<>'SHIFT_CLOSED'":"response_status is null";
            sql.execute("alter table "+table+" add constraint reject_close check ("+check+") not valid");
            try { send(owner,path()+"/close",close(totals),503,key); }
            finally { sql.execute("alter table "+table+" drop constraint reject_close"); }
            assertEquals("OPEN",read(path()).get("shift").get("status").asString());
            assertEquals(0,count("shift_reconciliation"));
            assertEquals(records,count("idempotency_record"));
            assertEquals(events,count("audit_event"));
        }
        send(owner,path()+"/close",close(totals),200,key);
        assertEquals(4,count("shift_reconciliation"));
    }

    @Test void pizzaAndPaymentRace() throws Exception {
        String product=add(PRODUCT,Map.of("categoryId",cat,"type","PIZZA","destination","KITCHEN","name","Pizza"));
        String size=add(PRODUCT+"/"+product+"/sizes",Map.of("name","Grande","maxFlavors",1));
        String flavor=add(PRODUCT+"/"+product+"/flavors",Map.of("name","Calabresa",
                "prices",List.of(Map.of("sizeId",size,"price","50.00"))));
        var choice=Map.of("sizeId",size,"flavorIds",List.of(flavor),"addonIds",List.of(),"expectedPricingRule","HIGHEST_PRICE");
        var pizza=Map.of("version",1,"items",List.of(Map.of("productId",product,"quantity",1,
                "expectedUnitPrice","50.00","pizza",choice)));
        for(boolean batchWins:List.of(true,false)) {
            String order=open(false);
            send(waiter,order+"/batches",batch(0),201);
            Callable<?> batch=()->send(waiter,order+"/batches",pizza,batchWins?201:409);
            Callable<?> payment=()->send(cashier,order+"/payments",pay(1),batchWins?409:201);
            queue("customer_order",id(order),batchWins?batch:payment,batchWins?payment:batch);
            var detail=read(order);
            assertEquals(batchWins?"80.00":"30.00",detail.get("subtotal").asString());
            assertEquals(batchWins?"OPEN":"CLOSED",detail.get("status").asString());
        }
    }

    @Test void settingsAndBatchLocks() throws Exception {
        String order=open(false);
        send(waiter,order+"/batches",batch(0),201);
        queue("tenant_settings",a,()->call("PUT",SETTINGS,owner,settings("11.00","05:00",0),200),
                ()->send(cashier,order+"/payments",pay(1),409));
        var body=pay(1);
        body.put("expectedServiceFeePercentage","11.00");
        queue("customer_order",id(order),()->send(cashier,order+"/payments",body,201),
                ()->send(waiter,order+"/batches",batch(1),409));
        assertEquals("CLOSED",read(order).get("status").asString());
    }

    @Test void legacyOnlyReplays() throws Exception {
        String order=open(false);
        for(boolean override:List.of(true,false)) {
            var body=new LinkedHashMap<String,Object>();
            body.put("version",1);
            body.put("method","PIX");
            body.put("receivedAmount","30.00");
            if (override) {
                body.put("overridePendingProduction",true);
                body.put("overrideReason","Viagem");
            }
            var key=UUID.randomUUID();
            assertEquals("PAYMENT_CONTEXT_REQUIRED",code(send(manager,order+"/payments",body,409,key)));
            var original=new LinkedHashMap<>(body);
            if (!override) {
                original.put("overridePendingProduction",null);
                original.put("overrideReason",null);
            }
            String payload="{\"operation\":\"CONFIRM_PAYMENT\",\"target\":\""+id(order)+"\",\"body\":"+json.writeValueAsString(original)+"}";
            sql.update("""
                    insert into idempotency_record(id,tenant_id,actor_id,operation,idempotency_key,request_hash,response_status,response_body)
                    values(gen_random_uuid(),?,?,'CONFIRM_PAYMENT',?,sha256(convert_to(?,'UTF8')),201,'{"status":"CLOSED"}')
                    """,a,managerId,key,payload);
            assertEquals("CLOSED",send(manager,order+"/payments",body,201,key).get("status").asString());
        }
        assertEquals(0,count("payment"));
    }

    @Test void shiftSerialization() throws Exception {
        var movement=Map.of("type","WITHDRAWAL","amount","110.00","reason","Retirada");
        var before=close(read(path()).get("totals"));
        queue("cash_register_shift",shift,()->send(cashier,path()+"/movements",movement,201),
                ()->send(manager,path()+"/close",before,409));
        var after=read(path()).get("totals");
        assertEquals("-10.00",after.get("expectedAmounts").get("CASH").asString());
        queue("cash_register_shift",shift,()->send(owner,path()+"/close",close(after),200),
                ()->send(cashier,path()+"/movements",movement,409));
        assertEquals(4,count("shift_reconciliation"));
        assertEquals(1,count("cash_register_movement"));
    }

    @Test void fourMethodsAcrossShifts() throws Exception {
        var order=open(false);
        send(waiter,order+"/batches",batch(0),201);
        String path=order+"/payments";
        var first=installment(1,"CREDIT_CARD","0.01");
        send(cashier,path,first,201);
        assertEquals("SERVICE_FEE_FROZEN",code(send(owner,path,pay(2),409)));
        var oldShift=shift;
        var initial=read(path()).get("totals");
        send(owner,path()+"/close",close(initial),200);
        shift=UUID.fromString(send(manager,ROOT_SHIFT,Map.of("openingFloat","0.00"),201).get("shiftId").asString());
        assertEquals("SHIFT_CLOSED",code(send(owner,path,Map.of("version",2,"shiftId",oldShift,
                "method","CASH","receivedAmount","1.00"),409)));
        int v=2;
        for(String method:List.of("DEBIT_CARD","PIX","CASH")) {
            var result=send(manager,path,Map.of("version",v,"method",method,"shiftId",shift,
                    "receivedAmount",method.equals("CASH")?"30.00":"1.00"),201);
            assertEquals(++v,result.get("version").asInt());
        }
        assertEquals(4,read(order).get("payments").size());
        assertEquals("CLOSED",read(order).get("status").asString());
        assertEquals("27.99",read(path()).get("totals").get("cashAppliedAmount").asString());
        assertThrows(DataAccessException.class,()->sql.update("update customer_order set status='OPEN',closed_by=null,closed_at=null where id=?",id(order)));
    }

    private int selectCount(String route) throws Exception {
        sql.execute("select pg_stat_statements_reset()");
        read(route);
        int count=sql.queryForObject("""
                select sum(calls) from pg_stat_statements where query ilike 'select %'
                and query not ilike '%pg_stat_statements%'
                """,Integer.class);
        System.out.printf("CD007 %s selects=%d%n",route.startsWith(ROOT_SHIFT)?"report":"detail",count);
        assertTrue(count>0 && count<=5);
        return count;
    }

    @Test void plans() throws Exception {
        String order=open(false);
        send(waiter,order+"/batches",batch(0),201);
        sql.execute("create extension if not exists pg_stat_statements");
        int detailQueries=selectCount(order),reportQueries=selectCount(path());
        sql.update("""
                insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount,shift_id,operational_date)
                select gen_random_uuid(),?,?,?,'PIX',0.01,0.01,?,current_date from generate_series(1,100)
                """,a,id(order),managerId,shift);
        sql.update("""
                insert into cash_register_movement(id,tenant_id,shift_id,created_by,amount,type,reason,occurred_at,operational_date)
                select gen_random_uuid(),?,?,?,1,'DEPOSIT','Teste',now(),current_date from generate_series(1,10000)
                """,a,shift,managerId);
        sql.execute("analyze payment");
        sql.execute("analyze cash_register_movement");
        assertEquals(detailQueries,selectCount(order));
        assertEquals(reportQueries,selectCount(path()));
        for (String query:List.of("select * from payment where tenant_id=? and order_id=? order by confirmed_at,id",
                "select type,count(*),sum(amount) from cash_register_movement where tenant_id=? and shift_id=? group by type")) {
            var plan=sql.queryForList("explain (analyze,buffers) "+query,String.class,a,query.contains("payment")?id(order):shift);
            plan.stream().filter(l->!l.contains("Cond:")&&!l.contains("Filter:")).forEach(l->System.out.println("CD007 "+l));
        }
        assertEquals(100,read(order).get("payments").size());
        assertEquals(10000,read(path()).get("totals").get("movementCount").asInt());
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/SessionTest.java

~~~~~~java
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
        assertEquals(6, sql.queryForObject("select count(*) from flyway_schema_history where success", Integer.class));
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/StoreFixture.java

~~~~~~java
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

abstract class StoreFixture extends ApiFixture {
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

    void waiting(int count) {
        long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(12);
        while (sql.queryForObject("""
                select count(*) from pg_stat_activity where datname=current_database()
                and wait_event_type='Lock' and cardinality(pg_blocking_pids(pid))>0
                """,Integer.class)<count) {
            if (System.nanoTime()>deadline) fail("Fila de locks não observada");
        }
    }

    void queue(String table, UUID id, Callable<?>... tasks) throws Exception {
        try (var pool=Executors.newVirtualThreadPerTaskExecutor();var connection=dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try (var statement=connection.prepareStatement("select 1 from "+table+" where "+
                    (table.equals("tenant_settings")?"tenant_id":"id")+"=? for update")) {
                statement.setObject(1,id);
                assertTrue(statement.executeQuery().next());
                long start=System.nanoTime();
                var futures=new ArrayList<Future<?>>();
                for (var task:tasks) {
                    futures.add(pool.submit(task));
                    waiting(futures.size());
                }
                long release=System.nanoTime();
                connection.rollback();
                for (var future:futures) future.get(10,TimeUnit.SECONDS);
                System.out.printf("%s %s queue_ms=%d finish_ms=%d%n",getClass().getSimpleName(),table,(release-start)/1000000,(System.nanoTime()-release)/1000000);
            }
        }
    }

}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/ordering/BatchesTest.java

~~~~~~java
package br.com.comanda.ordering;

import java.math.BigDecimal;
import java.util.UUID;
import br.com.comanda.shared.ApiFailure;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BatchesTest {
    @Test void exactCentsAndLimit() {
        for (String price:new String[]{"0.01","999999999999.99"}) {
            var line=new Batches.Line(UUID.randomUUID(),999,price,null);
            assertEquals(new BigDecimal(price).multiply(BigDecimal.valueOf(999)),Batches.total(line,new BigDecimal(price)));
            assertThrows(ApiFailure.class,()->Batches.total(line,BigDecimal.TEN));
        }
        var max=new BigDecimal("999999999999999999.99");
        assertEquals(max,Batches.accumulate(max.subtract(BigDecimal.ONE),BigDecimal.ONE));
        assertThrows(ApiFailure.class,()->Batches.accumulate(max,new BigDecimal("0.01")));
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/ordering/PizzaPricingTest.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.catalog.PizzaPricing;
import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import static org.junit.jupiter.api.Assertions.*;

class PizzaPricingTest {
    private List<PizzaPricing.Part> parts(String prices) {
        return prices==null?List.of():Arrays.stream(prices.split(" ")).map(p->
                new PizzaPricing.Part(UUID.randomUUID(),"A",null,new BigDecimal(p))).toList();
    }
    @ParameterizedTest @CsvFileSource(resources="/pizza.csv")
    void exact(String rule,String flavors,String options,int quantity,String unit,String total) {
        var quote=PizzaPricing.calculate("G",4,rule,parts(flavors),parts(options));
        assertEquals(unit,quote.unit().toPlainString());
        assertEquals(total,quote.unit().multiply(BigDecimal.valueOf(quantity)).toPlainString());
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/ordering/ProductionTest.java

~~~~~~java
package br.com.comanda.ordering;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProductionTest {
    @Test void oneSuccessorPerStageAndNoTransitionFromDelivered() {
        var path=List.of("PENDING","IN_PROGRESS","READY","DELIVERED");
        var steps=Items.Step.values();
        assertEquals(path.size()-1,steps.length);
        for (int i=0;i<steps.length;i++) {
            assertEquals(path.get(i),steps[i].from);
            assertEquals(path.get(i+1),steps[i].to);
        }
    }
}

~~~~~~

# Revisão externa do CD-007 · frontend · v2 · 29/12/2026

Verifique especialmente as ressalvas da v1 e as provas adicionadas no patch. Revise em pt-BR a implementação do CD-007 como líder técnico. Avalie os critérios 01 a 14 aplicáveis à camada e a aderência aos cinco ajustes aprovados. Distinga falha reproduzível, lacuna de prova e decisão de produto.

Examine BFF, projeções e replay, recuperação de intenção, cálculo em centavos, foco, acessibilidade, invalidação síncrona, adaptação móvel, isolamento da cozinha e impressão A4 e 80 mm.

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
- docs/DESIGN_SYSTEM.md — 6cd3d53ce90885d3ff829d76d1bb5de4540a13b3db6a90868f9fcb088f7ee146
- testar-e2e.ps1 — 9937804c90e3778d0968d97e0944c99dea9a8aca5614717d0c339e2d9e791586
- comanda-digital-frontend/package.json — ecfec6f9eb05d15f4b6a8593ff6a92b2342b87c352de0f5dc213622cab13d884
- comanda-digital-frontend/src/app/api/[...path]/route.ts — 0e7d453da79dd7c40c7ebcc6882fc1d89b508a384f71d21339a9419e5f187e85
- comanda-digital-frontend/src/app/gestao/editor.tsx — d305716a99e9780b2919273b89584af5015caa966c5d9af7cc21f8768aaffad0
- comanda-digital-frontend/src/app/gestao/management.tsx — f2dd7f9ca9c0f341738b6a3685461b98ffe59f8e9acc4cbd9b824908ab88ad8b
- comanda-digital-frontend/src/app/style.css — e02027a493943afa80d12eb4fc1baa07bcf6374dad3573364544e5574b969888
- comanda-digital-frontend/src/components/ui/index.tsx — 5b1b3bdbbffa31cae66a8cce57612ff901ee2a25c6ebff7fd98b889c42494653
- comanda-digital-frontend/src/components/ui/modal.tsx — fe68348e465b87cecade4575cbadd5b372e18e6542561103d5ae96a5639a8bbb
- comanda-digital-frontend/src/operation-contracts.ts — 307a4586f2f7a6b7d286658a2dc7f87b1dc627b38c5e1092017607d2807cad1d
- comanda-digital-frontend/src/operations/alerts.tsx — 295e8ea10c63751cd503f3c62a9fe9f8217098d09896587b60777140631f8c5a
- comanda-digital-frontend/src/operations/cart.tsx — 2821412f36c22714f24ca097dd6d1e0d745c22e5814109cd87d2b669f83a15ba
- comanda-digital-frontend/src/operations/channel.ts — a6454e29b460e6a8411271eaed7a795cbc11faff66abd222418d06d6d31b30f5
- comanda-digital-frontend/src/operations/checkout.tsx — a410b5e4c7b8ad84f06f36fdde1a3807196ae345168d2f9fc0274d7e9f57ab0d
- comanda-digital-frontend/src/operations/detail.tsx — 3be71d4b97c98228c699ef6104644b819a3883008cf98c32b2ba84c2751d3d39
- comanda-digital-frontend/src/operations/live.tsx — 404e667725a9dd40a91e5b2e6f1a95c092f4c1cb9585b1c8ec2636ae3b99a418
- comanda-digital-frontend/src/operations/menu.tsx — 3ed5ff8711583a150b7cfb44674dc38dc88493457449ed2b519a1878870f5816
- comanda-digital-frontend/src/operations/model.ts — fed0a00a75fcd261a8836288c50ba67a5edf9ac7d05ad81d6bfd85912811018c
- comanda-digital-frontend/src/operations/operations.css — d992871d89c2d7b97d518b286a8a2acfc35c6cec74b702addb81e24571c998f7
- comanda-digital-frontend/src/operations/pizza-sheet.tsx — d57608422c3fe71d509799d5a922b3a4dded1ac95101977267dcc33a0b1ec1a2
- comanda-digital-frontend/src/operations/pizza.ts — e970fa4bab937a25cdda285f3c5309119f5f5647f603a01fa245b7180649eb44
- comanda-digital-frontend/src/operations/print.tsx — ccfd8f111f8f757f9739ddef2ee2adc699c4901a9e5297ac770751bf0efb1ca4
- comanda-digital-frontend/src/operations/register.tsx — 1df288d8e4d72cea3978e4671aa1baaeb75a59834baa9d11b1aa322dc53bc1bb
- comanda-digital-frontend/src/operations/settlement.ts — 32b237e899285e74686db57e19e7574e78e40461c539440b0a3c9c2fbaac0b17
- comanda-digital-frontend/src/operations/workstation.tsx — 65ecb73df6316e48db3a921e3a8c1ba173ca9343d05cf4dd6e2b4581fcf32fd2
- comanda-digital-frontend/src/session.ts — 9d53e4559516b1d742964d84945107b12af2c050e7e6563701eb218031e3963c
- comanda-digital-frontend/src/store-contracts.ts — c33152c94650c138e0491be8a5d04d8450e150e87ba536ba3c4280eab6da9d01
- comanda-digital-frontend/tests/checkout.test.tsx — a45babb3aeef2fd551eaefbfba8b1ac16539c7d877a41ea79287ab9b3cc7443e
- comanda-digital-frontend/tests/e2e/ordering.ts — f4bdbb0a2b2818cd04938f8688aa3610f2423705660d5e8de0ec58c7903325dd
- comanda-digital-frontend/tests/events.test.tsx — 75a146548793cec83f964c61ec9cd3da21b6ae2938de63cb7f0a1ca88a72f5c7
- comanda-digital-frontend/tests/operations.test.ts — f0c38d9f3d34906248f6367c5366e858fbb5446b1d60bcd3f79a6a193a29bbf2
- comanda-digital-frontend/tests/settlement.test.ts — 4fc2304e5ed304b47d63499ac4a4b6e6374777ce22c25ce7c0d1e55ca10451c9
- comanda-digital-frontend/tests/workstation.test.tsx — 2998a80b19c9088b30432011a9eeb68a76980c2215a9e8924313677e616ce6bb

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
    .filter(key => /^(openingFloat|amount|expectedTotals|countedAmounts|shiftId|applyServiceFee|expectedServiceFeePercentage|type|pizza|sizeId|flavorIds|addonIds|expectedPricingRule|crustId|maxFlavors|kind|prices|unavailable|optionId|flavorId|items|notes|quantity|productId|expectedUnitPrice|tableId|customerLabel|serviceType|reason|method|receivedAmount|overrideReason|overridePendingProduction|productionStatus|ids|id|page|size|version|active|role|temporaryPassword|label|capacity|categoryId|destination|price|serviceFeePercentage|pizzaPricingRule|allowWaiterCloseOrder|businessDayStart|email|password|currentPassword|newPassword|name|displayName|slug|timezone|owner\.(name|email|temporaryPassword))$/.test(key))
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
  if (key!==undefined && !canonical.test(key)) return bad();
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
      const tableConflict = op?.name==="open" ? "Esta mesa já possui uma comanda aberta."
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

## comanda-digital-frontend/src/app/gestao/editor.tsx

~~~~~~tsx
"use client";

import { type FormEvent, useEffect, useId, useRef, useState } from "react";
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
  const [type,chooseType]=useState(row?.type??"SIMPLE");
  const dialog = useRef<HTMLDialogElement>(null);
  const titleId = useId();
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

  return <dialog className="editor" ref={dialog} aria-labelledby={titleId} onCancel={event => {
    event.preventDefault();
    if (!pending.current) close(reload?"":undefined);
  }}>
    <h2 id={titleId}>{verb} {names[resource]}</h2>
    <form noValidate onSubmit={submit}>
      {status ? <p>{verb} <strong>{target}</strong>?
        {resource==="categories" && row?.active && " Os produtos desta categoria ficarão indisponíveis."}
        {resource==="team" && row?.active && " Todas as sessões desta pessoa serão encerradas."}</p> :
        <div className={confirm?"hidden":""}>
        <fieldset disabled={busy || reload}>
          {resource==="settings" ? <>
            <p>O primeiro pagamento fixa o percentual e a escolha de serviço. A permissão vale para as próximas operações do garçom. O novo corte só afeta lançamentos futuros.</p>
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
            {row?<p>{type==="PIZZA"?"Pizza":"Simples"}</p>:<label>Tipo<select name="type" value={type} onChange={e=>chooseType(e.target.value)}>
              <option value="SIMPLE">Simples</option><option value="PIZZA">Pizza</option></select></label>}
            {type==="SIMPLE"&&field("price","Preço (R$)",localized(row?.price))}
          </>}
        </fieldset>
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

## comanda-digital-frontend/src/app/gestao/management.tsx

~~~~~~tsx
"use client";

import { Badge, Toast, Select, EmptyState } from "../../components/ui";
import { Plus } from "lucide-react";
import { useState } from "react";
import type { Resource } from "../../store-contracts";
import { type Action, type Page, type Row, roles, names, rules, destinations, localized } from "./model";
import { Pager, useStore } from "./pagination";
import { PizzaManagement } from "./pizza-management";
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
    <p className="subtitle">Maior preço e Preço médio afetam apenas novos envios de pizza.</p>
    <div className="actions">{owner ? <button className="primary" onClick={() => open({resource:"settings",row})}>Editar configurações</button> :
      <p className="subtitle">Somente o proprietário pode editar as configurações.</p>}</div>
    <dl className="settings">
      <dt>Unidade</dt><dd>{row.displayName}</dd>
      <dt>Fuso horário</dt><dd>{row.timezone}</dd>
      <dt>Taxa de serviço (%)</dt><dd>{localized(row.serviceFeePercentage)}%</dd>
      <dt>Preço da pizza</dt><dd>{rules[row.pizzaPricingRule!]}</dd>
      <dt>Permitir que o garçom receba e feche a comanda</dt><dd>{row.allowWaiterCloseOrder?"Sim":"Não"}</dd>
      <dt>Início do dia operacional</dt><dd>{row.businessDayStart}</dd>
      <dt>Vigência</dt><dd>A primeira parcela fixa o serviço. A autorização do garçom vale a cada recebimento. Alterações do corte afetam somente novos lançamentos.</dd>
    </dl>

  </>;
}

const columns = {
  team:["E-mail","Perfil"], tables:["Capacidade"], categories:[], products:["Categoria","Preço","Destino"],
};
const listTitles = {team:"Equipe",tables:"Mesas",categories:"Categorias",products:"Produtos"};

function Collection({resource,revision,open}: Props & {resource:Exclude<Resource,"settings">}) {
  const [pizza,configure]=useState<Row>();
  const [changes,update]=useState(0);
  const [page,setPage] = useState(0);
  const [filter,setFilter] = useState("");
  const {data,notice} = useStore<Page>(resource+"?page="+page+(filter?"&active="+filter:""),revision+changes);
  const headers = columns[resource];
  return <>
    {pizza&&<PizzaManagement product={pizza} close={()=>{configure(undefined);update(changes+1);}}/>}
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
            resource === "products" ? [row.categoryName,row.type==="PIZZA"?"Pizza":"R$ "+localized(row.price),destinations[row.destination!]] : [];
          return <tr key={row.id}>
            <th scope="row">{row.label ?? row.name}
              {row.type==="PIZZA"&&row.active&&row.categoryActive&&!row.available&&<p>Cadastre um tamanho e um sabor com preço para começar a vender</p>}</th>
            {values.map((value,i) => <td key={headers[i]} data-label={headers[i]}>{value}</td>)}
            <td><Badge state={row.active?"ACTIVE":"INACTIVE"}>{row.active?"Ativo":"Inativo"}</Badge>
              {row.active && row.categoryActive === false && <p>Indisponível por categoria inativa</p>}</td>
            <td>{row.role !== "OWNER" && <div className="actions">
              {row.type==="PIZZA"&&<button onClick={()=>configure(row)}>Configurar pizza</button>}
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
  kitchen:{destination}, "ready-items":{},
};
const collections=new Map([["/orders/pizzas","pizzas"],["/orders","orders"],["/orders/products","products"],["/orders/categories","categories"],
  ["/orders/tables","tables"],["/orders/ready-items","ready-items"],["/kitchen/items","kitchen"]]);
const order=new RegExp("^/orders/"+uuid+"(?:/(closing|reopen|cancel|batches|payments))?$");
export function operation(path:string,verb:string) {
  if(path==="/cash-register/shifts") return {name:"openShift",methods:["POST"]};
  if(path==="/cash-register/shifts/current") return {name:"current",methods:["GET"]};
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
const summary={...identity,status,version,openedAt:string,subtotal:money};
const item={batchId:id,itemId:id,productName:string,quantity:integer,notes:nullable(string),sentAt:string,destination,productionStatus,version};
const card={...identity,...item,startedAt:nullable(string),readyAt:nullable(string)};
const changed={itemId:id,version,productionStatus,changedAt:string};
const outputs:Record<string,Rules>={
  orders:summary,tables:{tableId:id,label:string,capacity:integer,state,orderId:nullable(id),number:nullable(orderState.number)},
  products:{id,categoryId:id,name:string,destination,price},categories:{id,name:string},kitchen:card,"ready-items":card,
  open:orderState,closing:orderState,cancel:orderState,reopen:orderState,advance:changed,deliver:changed,
  batches:{...orderState,batchId:id,sentAt:string,subtotal:money,itemIds:v=>Array.isArray(v)&&v.every(id)},
  payments:{...orderState,paymentId:id,paymentStatus:matches(/^CONFIRMED$/),method,receivedAmount:money,
    appliedAmount:money,changeAmount:money,confirmedAt:string},
};
export function operationResult(name:string,data:unknown,http:number,legacy=false) {
  if(http!==(["open","batches","payments","openShift","movements"].includes(name)?201:200)) throw new Error();
  const finance:Record<string,Rule>={
    openShift:shift(false),current:v=>exact(v,{shift:nullable(shift(false)),lastClosedShiftId:nullable(id)}),
    report:v=>report((v as {shift:{status:string}}).shift.status==="CLOSED")(v),close:report(true),
    movements:v=>exact(v,{...movement,movementId:id,shiftId:id,createdBy:id,occurredAt:instant,operationalDate:date}),
    payments:v=>exact(v,legacy?outputs.payments:{...orderState,...payment,...balance,subtotal:money}),
  };
  if(finance[name]) {
    if(!finance[name](data)) throw new Error();
    return data;
  }
  if(name==="detail"&&!exact(data,{...summary,...financial,items:Array.isArray})) throw new Error();
  if(name==="pizzas"){
    if(!exact(data,configuration)) throw new Error();
    return data;
  }
  if(name!=="detail"&&!filters[name]) return project(data,outputs[name]);
  const result=project(data,{...(name==="detail"?{...summary,...financial}:{page:integer,size:integer,totalElements:integer}),items:Array.isArray});
  if(!Array.isArray(result.items)) throw new Error();
  const rules=name==="detail"?{...item,unitPrice:price,totalPrice:money}:outputs[name];
  return {...result,items:result.items.map(row=>{
    const shape:Rules={...rules};
    if(name==="products"){
      shape.type=matches(/^(SIMPLE|PIZZA)$/);
      if(row.type==="PIZZA") delete shape.price;
    }
    if(["detail","ready-items","kitchen"].includes(name)){
      shape.itemType=matches(/^(SIMPLE|PIZZA)$/);
      if(row.itemType==="PIZZA"){
        shape.pizza=composition(name==="detail");
        if(name==="detail") shape.unitPrice=unit;
      }
    }
    if(["detail","ready-items","kitchen","products"].includes(name)&&!exact(row,shape)) throw new Error();
    return project(row,shape);
  })};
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
        <Menu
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
const orders = ["ORDER_OPENED","BILL_REQUESTED","ORDER_REOPENED","EMPTY_ORDER_CANCELLED","ORDER_CLOSED"];
const tables = ["TABLE_CREATED","TABLE_ACTIVATED","TABLE_DEACTIVATED","TABLE_UPDATED","TABLE_LABEL_CHANGED"];
const items = ["ITEM_STARTED","ITEM_READY","ITEM_DELIVERED"];

function parse(raw: string): Change {
  const data = JSON.parse(raw);
  const line = (l: Line) => canonical.test(l.itemId) && ["BAR","KITCHEN"].includes(l.destination);
  const type = data.type;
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
  if (path.startsWith("/kitchen/")) {
    const filter = new URLSearchParams(path.split("?")[1]).get("destination");
    return type === "QUEUE_LABEL_CHANGED" ||
      (type === "ORDER_BATCH_SENT" && change.items?.some(l => !filter || l.destination === filter)) ||
      (["ITEM_STARTED","ITEM_READY"].includes(type) && (!filter || filter === change.destination));
  }
  if (path.startsWith("/orders/ready-items"))
    return ["ITEM_READY","ITEM_DELIVERED"].includes(type) || (type === "TABLE_LABEL_CHANGED" && !path.endsWith("?size=1"));
  if (path.startsWith("/cash-register/")) return ["SHIFT_OPENED","SHIFT_CLOSED"].includes(type) ||
    (!path.endsWith("/current") && ["SHIFT_MOVEMENT_RECORDED","PAYMENT_CONFIRMED"].includes(type));
  if (["SHIFT_OPENED","SHIFT_CLOSED","CHECKOUT_SETTINGS_CHANGED"].includes(type)) return canonical.test(path.split("/")[2]);
  if (path.startsWith("/orders/tables")) return tables.includes(type) || orders.includes(type) || type==="PAYMENT_CONFIRMED";
  if (type === "TABLE_LABEL_CHANGED") return true;
  if (path.split("?")[0] === "/orders") return orders.includes(type) || ["ORDER_BATCH_SENT","PAYMENT_CONFIRMED"].includes(type);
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
  const pending=order.serviceType==="TABLE" && order.items.some(i=>["PENDING","IN_PROGRESS"].includes(i.productionStatus));
  const exception=end && pending && manager && override;
  const groups=divide(balance,people);
  const action=end?"Quitar comanda":"Registrar parcial";
  const description=order.serviceFeePercentage===null?"Pagamento anterior ao controle de turnos":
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
    {!sheet&&choiceFields}
    {!sheet&&summary}
    <button onClick={()=>toggle(!divideOpen)}>Dividir saldo</button>
    {divideOpen&&<label>Pessoas<Input inputMode="numeric" value={people} onChange={e=>setPeople(e.target.value)}/>
      {!groups.length&&"Informe um número inteiro positivo."}</label>}
    <Print title="Pré-conta" store={store} fresh={fresh}>
      <h3>{identify(order)}</h3>
      {order.items.map(i=><article key={i.itemId}><b>{i.quantity} × {i.productName}</b>
        {i.pizza&&<Ingredients pizza={i.pizza} financial/>}
        {i.notes&&<p>{i.notes}</p>}<p>{money(i.unitPrice)} cada · {money(i.totalPrice)}</p></article>)}
      {summary}
    </Print>
    {order.canReceive&&(checkout?form:<>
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
  order,store,paid,
  checkout,
  manager,
  disabled,
  fresh,
  act,
  storage,
  epoch,
  changed,
}: {
  order: Detail;store:string;paid:string;
  checkout: boolean;
  manager: boolean;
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
                {item.pizza&&<Ingredients pizza={item.pizza} financial/>}
                {item.notes && <p>{item.notes}</p>}
                <p>
                  {money(item.unitPrice)} cada · {money(item.totalPrice)}
                </p>
              </div>
            ))
          )}

          {active && (
            <fieldset disabled={disabled || !fresh} className="stack">
              {!empty && !order.payments?.length && (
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
            </fieldset>
          )}
          {!empty && <Checkout key={paid} {...{order,store,manager,checkout,act,fresh,disabled}}/>}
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

type Snapshot<T> = { url: string; data?: T; time?: number; error?: string; denied?: boolean; epoch: number; pending?: boolean };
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
  const known = useRef(new Map<string,number>());
  useEffect(() => {
    if (!url || channel?.denied) return;
    let active = true, running = false, pending = false, failures = 0;
    let controller = new AbortController();
    let batching = false;
    let timer: number | undefined;
    let poll: number | undefined;
    function stop() {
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
      setView(prev => prev?.url === url ? {...prev,pending:true} : prev);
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
          setView({url, data:result, epoch, time:Date.now()});
          channel?.reconciled(invalidate);
          break;
        }
      } catch {
        if (!signal.aborted && !pending) {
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
  epoch,
  disabled,
  lines,
  add,
  mount,
  adjust,
}: {
  epoch: number;
  disabled: boolean;
  lines: Line[];
  add: (product: Product, note: boolean) => void;
  mount: (p:Product)=>void;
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

export type Area="salao"|"cozinha"|"caixa";
export type Page<T>={items:T[];page:number;size:number;totalElements:number};
export type Ticket={orderId:string;number:string;tableLabel:string|null;customerLabel:string|null;serviceType:string};
type Item={itemType:string;pizza?:import("./pizza").Composition;itemId:string;productName:string;quantity:number;notes:string|null;sentAt:string;
  destination:string;productionStatus:string;version:number};
export type Card=Ticket & Item;
export type Summary=Ticket & {subtotal:string;status:string;version:number};
export type Detail=Summary & {serviceFeeApplied:boolean|null;serviceFeePercentage:string|null;serviceFeeAmount:string;total:string;paidAmount:string;remainingBalance:string;canReceive:boolean;activeShiftId:string|null;payments:Payment[];items:(Item & {unitPrice:string;totalPrice:string})[]};
export type Table={tableId:string;label:string;capacity:number;state:string;orderId:string|null;number:string|null};
export type Product={id:string;categoryId:string;name:string;type:"SIMPLE"|"PIZZA";price?:string;destination:string};
export type Line={pizza?:import("./pizza").Choice;composition?:import("./pizza").Composition;productId:string;name:string;expectedUnitPrice:string;quantity:number;notes?:string};
export type Intent={key:string;path:string;body:string};
export type Receipt=Payment & {number:string};
export type Payment={paymentId:string;shiftId:string|null;changeAmount:string;appliedAmount:string;receivedAmount:string;method:string;confirmedAt:string};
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
import { useState,type ReactNode } from "react";
import { Button,Select } from "../components/ui";

export function Print({title,store,fresh,children}:{title:string;store:string;fresh:boolean;children:ReactNode}) {
  const [format,setFormat]=useState("thermal-80mm");
  async function print(trigger:HTMLButtonElement) {
    await document.fonts?.ready;
    if(!trigger.isConnected || trigger.disabled) return;
    const copy=document.createElement("div");
    copy.className="paper "+format;
    document.body.append(copy);
    const root=createRoot(copy);
    flushSync(()=>root.render(<><h1>{store}</h1><h2>{title}{title==="Pré-conta"?" · Não fiscal":""}</h2>
      <time>Emissão · {new Date().toLocaleString("pt-BR")}</time>{children}</>));
    try { window.print(); }
    finally { root.unmount(); copy.remove(); trigger.focus({preventScroll:true}); }
  }
  return <>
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
  type Page,
  type Detail,
  type Intent,
  type Receipt,
  type Summary,
  type Table,
} from "./model";

const titles = { salao: "Salão", cozinha: "Cozinha", caixa: "Caixa" };
export type Act = (action: string, body: object, title: string) => void;
type Confirmation = { path: string; body: object; title: string; snapshot?: string; register?:string };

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
        : ready ? "/orders/ready-items?page=" + page : "/orders/ready-items?size=1",
    epoch,
  );
  const changedSnapshot = (!!confirmation?.register && confirmation.register!==registerSnapshot) || !!confirmation?.snapshot && (confirmation.snapshot !== snapshot || !!detail.error ||
    (checkout && (!!orders.error || !orders.data?.items.some(row=>row.orderId===selected))));
  const [rejected, reject] = useState<Confirmation>();
  if (changedSnapshot && rejected !== confirmation) reject(confirmation);
  const stale = changedSnapshot || (!!confirmation && rejected === confirmation);
  const outdated = (!!confirmation?.register && (!registerFresh || stale)) || !!confirmation?.snapshot && (stale || !detail.fresh || (checkout && !orders.fresh));
  const views = [list, orders, queue, detail,current,report];
  const times = views.flatMap((view) => (view.time ? [view.time] : []));
  const term = search.trim().toLowerCase();
  const rows = orders.data?.items.filter(
    (row) =>
      (!checkout || !filter || row.serviceType === filter) &&
      (!term || identify(row).toLowerCase().includes(term)),
  );
  const paged = tables ? list.data : queue.data;
  function changeFilter(next: string) {
    alerts.clear();
    setPage(0);
    setFilter(next);
  }
  useEffect(()=>{
    if ((tables || ready || kitchen) && page && paged && !paged.items.length) {
      const timer = setTimeout(()=>setPage(Math.max(0,Math.ceil(paged.totalElements/paged.size)-1)),0);
      return ()=>clearTimeout(timer);
    }
  },[tables,ready,kitchen,page,paged]);
  const listing = useRef<HTMLDivElement>(null);
  const previousFocus = useRef<{node:Element; index:number} | null>(null);
  useLayoutEffect(()=>{
    const panel = listing.current;
    const previous = previousFocus.current;
    if (!panel || !previous || previous.node.isConnected || document.activeElement !== document.body) return;
    const controls = panel.querySelectorAll<HTMLButtonElement>(".card:is(button), .production button");
    const target = controls[Math.min(previous.index,controls.length-1)] ?? panel.closest(".ops")?.querySelector<HTMLButtonElement>(".sync");
    target?.focus({preventScroll:true});
    previousFocus.current = null;
  });
  const content = (
    <div className={"ops " + area + (selected ? " selected" : "")}>
      <HistoryGuard />
      <header className="top">
        <h1>{titles[area]}</h1>
        {!checkout && <strong>{user.tenantName}</strong>}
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
            {pending.path.endsWith("/payments") ? "Verificar pagamento" : pending.path.endsWith("/close")?"Verificar fechamento":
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
          const controls = event.currentTarget.querySelectorAll(".card:is(button), .production button");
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
          {checkout && (
            <>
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
                    Subtotal {money(row.subtotal)}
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
                    <Card key={row.itemId} className={"production " + row.productionStatus + (alerts.marks.has(row.itemId) ? " new" : "")}>
                      {alerts.marks.has(row.itemId) && <strong>Novo</strong>}
                      <div className="row">
                        {destinations[row.destination]} ·{" "}
                        {Math.max(0, Math.floor((queue.time! - Date.parse(row.sentAt)) / 60000))} min
                        <strong>{labels[row.productionStatus]}</strong>
                      </div>
                      <strong>{identify(row)}</strong>
                      <h3>
                        {row.quantity} × {row.productName}{row.pizza&&" · "+row.pizza.sizeName}
                      </h3>
                      {row.pizza&&<Ingredients pizza={row.pizza}/>}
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
                order={detail.data} store={user.tenantName??''} paid={receipt?.paymentId??''}
                checkout={checkout}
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
const order:Detail={orderId:crypto.randomUUID(),status:"OPEN",tableLabel:"01",number:"123456789",
  customerLabel:null,serviceType:"TABLE",version:1,subtotal:"156.00",serviceFeeApplied:null,serviceFeeAmount:"0.00",
  serviceFeePercentage:"10.00",activeShiftId:crypto.randomUUID(),total:"156.00",paidAmount:"0.00",
  remainingBalance:"156.00",payments:[],canReceive:true,items:[{itemType:"SIMPLE",quantity:26,productName:"Café",
    sentAt:new Date().toISOString(),itemId:crypto.randomUUID(),notes:null,unitPrice:"6.00",totalPrice:"156.00",
    productionStatus:"PENDING",version:0,destination:"BAR"}]};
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
  const scope:Record<string,string>={manager:"sck",owner:"sck",waiter:s,kitchen:k,cashier:c,admin:""};
  const routes:[string,string,object?][]=[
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
  const printBoth=async(title:string)=>{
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
      type,eventId,occurredAt:new Date().toISOString(),orderId:id,itemId:id,destination:"BAR",batchId:id,items:[item],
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

~~~~~~

## comanda-digital-frontend/tests/settlement.test.ts

~~~~~~ts
import { expect,it } from "vitest";
import { cents,decimal,divide,fee,inputAmount } from "../src/operations/settlement";
import { operationBody,operationResult } from "../src/operation-contracts";

it("divide em até dois intervalos e conserva centavos",()=>{
  expect(divide(10000n,"3")).toEqual([{from:1n,to:1n,value:3334n},{from:2n,to:3n,value:3333n}]);
  for(const n of ["1","3","999999999999999999999999999"]) for(const base of [2n,10000n,199999999999999999998n]){
    const groups=divide(base,n);
    expect(groups.length).toBeLessThanOrEqual(2);
    expect(groups[0].value-groups.at(-1)!.value).toBeLessThanOrEqual(1n);
    expect(groups.reduce((sum,g)=>sum+g.value*(g.to-g.from+1n),0n)).toBe(base);
  }
  for(const n of ["0","1.5","-1"]) expect(divide(2n,n)).toEqual([]);
});
it("converte reais e calcula serviço em centavos",()=>{
  expect(["12","12,5","1.234,50","01.12","1,000"].map(v=>inputAmount(v))).toEqual(["12.00","12.50","1234.50",undefined,undefined]);
  const max=cents("999999999999999999.99");
  expect(fee(max,"0.00")).toBe(0n);
  expect(fee(5n,"10.00")).toBe(1n);
  expect(decimal(max+fee(max,"100.00"))).toBe("1999999999999999999.98");
});
it("separa esperado de contagem e restringe o replay legado",()=>{
  const zero="0.00";
  const all={CASH:zero,PIX:zero,CREDIT_CARD:zero,DEBIT_CARD:zero};
  const close=(expected:object,counted:object)=>operationBody("close",{version:0,countedAmounts:{...all,...counted},
    expectedTotals:{paymentCount:0,movementCount:1,depositAmount:zero,withdrawalAmount:"1.00",cashAppliedAmount:zero,
      expectedAmounts:{...all,...expected}}});
  expect(close({CASH:"-1.00"},{})).toBe(true);
  for(const bad of [{CASH:"-0.00"},{PIX:"-1.00"},{CASH:"9".repeat(30)+".00"}]) expect(()=>close(bad,{})).toThrow();
  for(const bad of [{CASH:"-1.00"},{PIX:"9".repeat(29)+".00"}]) expect(()=>close({},bad)).toThrow();
  const id=crypto.randomUUID();
  const receipt={orderId:id,number:"123456789",status:"CLOSED",version:1,paymentId:id,paymentStatus:"CONFIRMED",
    method:"PIX",receivedAmount:"1.00",appliedAmount:"1.00",changeAmount:zero,confirmedAt:new Date().toISOString()};
  expect(operationResult("payments",receipt,201,true)).toEqual(receipt);
  expect(()=>operationResult("payments",receipt,201,false)).toThrow();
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

~~~~~~

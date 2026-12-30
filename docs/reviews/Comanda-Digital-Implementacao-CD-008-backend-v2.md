# Revisão externa do CD-008 · backend · v2 · 30/12/2026

Reavalie as ressalvas da primeira revisão. Confira a preservação do 409 TABLE_IN_USE, o encerramento sem consumo, os bloqueios síncronos, a navegação, a pizza zerada, a auditoria, a privacidade, as disputas com o turno e o comportamento dos sinais SSE conforme a camada. Revise em pt-BR a implementação de transferência de mesa e cancelamento por quantidade como líder técnico. Compare os critérios 01–14 aplicáveis a esta camada com a especificação v2 e os ajustes CD8-01 a CD8-06. Diferencie defeito reproduzível, risco de operação e lacuna de teste.

Examine a V7, os caminhos de aquisição de locks inclusive FKs, o isolamento por loja, a precedência das recusas, replay e rollback. Confira as somas válidas e a elegibilidade antes de paginar, os planos, a auditoria e a publicação após commit. Verifique se algum caminho de liquidação ignora uma pendência ou permite cancelamento após pagamento.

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
- comanda-digital-backend/pom.xml — 40f158d1124b8baec287967e4ccfb199b8d853ba7c679397558b38356c9d8185
- comanda-digital-backend/src/main/resources/db/migration/V1__identity.sql — e3e3ba93c909aad874c6b44b2bf60f96f27335f3239c667288dca54ef381af83
- comanda-digital-backend/src/main/resources/db/migration/V2__tenant_administration.sql — b457556ac70ab4bcbf96c1446121ba3e2b1f5d23ca60f5cd5f0834eb412b5d97
- comanda-digital-backend/src/main/resources/db/migration/V3__store_management.sql — 6b604ae936fbc37ce828144c2c2655ecdf18df7c74633922fdf441ee4c7aa26b
- comanda-digital-backend/src/main/resources/db/migration/V4__ordering_and_basic_checkout.sql — 0e24eb1455e31c800754341d94326f6504a0e3b13fc2ca749e335d7cc5b6a728
- comanda-digital-backend/src/main/resources/db/migration/V5__pizza_catalog_and_snapshots.sql — 129d2ebbdf00ed289d2d80eff237e0b61db568da7d63cc20237a33a2aac0bbbd
- comanda-digital-backend/src/main/resources/db/migration/V6__cash_register_and_settlement.sql — 011ad33fa881329b82c7b60541cef5d5d153246659fc728fc7df531fdfca8a31
- comanda-digital-backend/src/main/resources/db/migration/V7__transfers_and_cancellations.sql — 66aa23b3f1d188ab1a658a9d34b07d4aa8516be0d5fcc07d8cba7c0fd713b4f8
- comanda-digital-backend/src/main/java/br/com/comanda/audit/Audit.java — 2e91b6637fec1b5cc7739b7c837733e98bbbed6cdcea24b04e81becb3818fb58
- comanda-digital-backend/src/main/java/br/com/comanda/billing/Balances.java — 75076e7b8c1659072eabbfcd1c7f1331d22ec981f505712a48216be598831196
- comanda-digital-backend/src/main/java/br/com/comanda/billing/Payments.java — 9f993dd745765294db7a49bd54c9bd661ca0ebacdbefd78e38de358a63a3ef1d
- comanda-digital-backend/src/main/java/br/com/comanda/billing/Register.java — 52c46cd362c8135c5cbf9295a1c25e352dabd76bbc55b0f14aa23bdbe057fb05
- comanda-digital-backend/src/main/java/br/com/comanda/billing/Settlement.java — fe1d10e36d02b22bfad5150745d27d6b09dedc68441c9f8de230c8ea2e1434e1
- comanda-digital-backend/src/main/java/br/com/comanda/catalog/Sales.java — 259c18b8483ebc35c6f3d839f5a321d6f5a9f0e5185736c7cccad8625fa7d8e1
- comanda-digital-backend/src/main/java/br/com/comanda/identity/Account.java — 0d44799917536b05607913a9cf1fea95927c98ef3472c6e9c654563b8eb0deba
- comanda-digital-backend/src/main/java/br/com/comanda/identity/Security.java — 4e53de187466de1985d1549d1f644ee9532949781c5a5ff97ed2a6fad48169de
- comanda-digital-backend/src/main/java/br/com/comanda/identity/TeamAccounts.java — ff1d89fbe2016ed71c1f4893d6d5ffd0d36a7fcc53060e8881505a0ec02a7ccb
- comanda-digital-backend/src/main/java/br/com/comanda/kitchen/Kitchen.java — 1f812163512d8003eb424a47720ceff3fa7eb2ba829f62872a0974ea9b8bbc03
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/Adjustments.java — 61911ea9e3df2653e614cc9998941533542ebf9a4f5d41f0b7a72700f856aa65
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/Batches.java — a242bc273997786076174e1ae45f976a1719b429758d4fbe7efc68e6efdec241
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/Commands.java — e04620e36b2d89101e94ed791b4deaffc2ff1137fe8cb740a28bd43ace8c5ab6
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/History.java — 4e721f1373e8026bafab60aff75e207fe6f4333df0ae548a317a99b442aab61f
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/Items.java — 025aa58a147aaa44c1d7b84a8598c73c1a98dfe560a23b030b23577bc8caedab
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/OrderController.java — 51b78e41374cac59508bcccef2998e8c2ed092a8f8e6230d615524e7d4a301ca
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/Orders.java — bf5958e5148462571bf300be7bf2b24cc47c4ce4df3f4ad5273a60f41b991b14
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/OrderViews.java — feea9be9eeb3bd1996e42dc08992d28a8347a375feb46695cec3acadb016af32
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/Quantities.java — 388c55d670173046a217933ca1cbec23bf653a21d6231d36f6fe18d8184b5dfc
- comanda-digital-backend/src/main/java/br/com/comanda/ordering/Tables.java — 500ba851c9350a13cff1b2d9dd27c461a1eff5c381aeae3155ce992e5d722af6
- comanda-digital-backend/src/main/java/br/com/comanda/shared/ApiFailure.java — 098adb04bdd4f028beb926ef200adb66d89aba9d28e44df68686cec113c3fc5c
- comanda-digital-backend/src/main/java/br/com/comanda/shared/Errors.java — 0061ec76e0a3a1ba2515b8cf7606e769b12c6e0f0985dd870b958812f1bf9416
- comanda-digital-backend/src/main/java/br/com/comanda/shared/EventRegistry.java — f2d03bda25b332f2c780115637a99ceae008a774c8e3967c9cb116bd5b7d5b1b
- comanda-digital-backend/src/main/java/br/com/comanda/shared/Idempotency.java — 653efe7d3b17eb28a27b09a1a72e0dd639ef6c6be5c77361ad581062171fc888
- comanda-digital-backend/src/main/java/br/com/comanda/shared/Listing.java — 7e24802619a49caf1d28812ccc96f1727274f212988a01ae7ac0c7e79386b34f
- comanda-digital-backend/src/main/java/br/com/comanda/shared/Signal.java — 8cea416a80628615c771484d8c34b6c88331794c9a879ed60ab2cce251a9c4ba
- comanda-digital-backend/src/main/java/br/com/comanda/shared/StrictJson.java — d9d7c7dabe44815a3c3e910f8bcf22764d5e200990d4991d6dfd20dcd55a3175
- comanda-digital-backend/src/main/java/br/com/comanda/tenant/StoreCommands.java — b4e183bf7dddac5c8fa12c5ea7c4490e2ddf637092a96ab83beb2d997ec7ad39
- comanda-digital-backend/src/main/java/br/com/comanda/tenant/StoreInput.java — e48b7da679b20846b437c088004e0c54325e3d738916c452d81923d2016ffd44
- comanda-digital-backend/src/test/java/br/com/comanda/billing/PaymentPolicyTest.java — f35d48c81f940495af1a6c03756fda51f3179370e6f62828aea1bd4de1a8fcbd
- comanda-digital-backend/src/test/java/br/com/comanda/billing/SettlementTest.java — 732d58bc2da96d7532a51154098984226138718c27507dfae2e6f6da37408e46
- comanda-digital-backend/src/test/java/br/com/comanda/identity/AdjustmentTest.java — 8c5031f4893a3d9450c619c79a15a7de4e84b5fab61846366386ccf0d0aa5c5f
- comanda-digital-backend/src/test/java/br/com/comanda/identity/AdministrationTest.java — 0a998b36e4e6b6cf5403b6072226bb72b42c7d95a86425393af3ec304d0eab38
- comanda-digital-backend/src/test/java/br/com/comanda/identity/ApiFixture.java — 3786d4ac6c311959c97d54051ba8aea430f9068afffee4a1ff0f0e7c26aa141e
- comanda-digital-backend/src/test/java/br/com/comanda/identity/EventTest.java — 86af1dc54fbf248b63636267a6783426c55264402ce261489ba13695462b6a2a
- comanda-digital-backend/src/test/java/br/com/comanda/identity/OrderingFixture.java — e038029d1dbb56336431ffe47449c1681c9befe0743d2a37464c4fc535c742c7
- comanda-digital-backend/src/test/java/br/com/comanda/identity/OrderingTest.java — c0fecb821fc2743f72b3226357211dc62b266cb748bf7715a31a5a5029c27bdc
- comanda-digital-backend/src/test/java/br/com/comanda/identity/PizzaTest.java — 30ff42bc604bbe6b988268111d2a8e47c33563e7fe8d50463c464a428472b9a3
- comanda-digital-backend/src/test/java/br/com/comanda/identity/RegisterTest.java — f6d7e48cc0288f36a45a38901134501c4d120b3ada69b1712f79eaa1501d6f9b
- comanda-digital-backend/src/test/java/br/com/comanda/identity/SessionTest.java — 20670c591c3a3842099553c2d4b0aa684a37bc65a67c4c24597c0d54b14a28d5
- comanda-digital-backend/src/test/java/br/com/comanda/identity/StoreFixture.java — 4524c0b981f08e939e9cf2914d774c7300098d9ba868e10ed7e316bdd39ab6a9
- comanda-digital-backend/src/test/java/br/com/comanda/ordering/AdjustmentHashTest.java — 8ae5d7b4e7daa8131a53988c72bc4a2bfff04e414495ead55ee8b0edf2e55c68
- comanda-digital-backend/src/test/java/br/com/comanda/ordering/BatchesTest.java — ba585209c516087ccd4713e1b098c998f5a85253f4e2d4260041408e166ddc5c
- comanda-digital-backend/src/test/java/br/com/comanda/ordering/PizzaPricingTest.java — 5565b6168d14d7b28fa1ab86028332420a75eb9a68ae9f07e74d6ba98295b1a5
- comanda-digital-backend/src/test/java/br/com/comanda/ordering/ProductionTest.java — e39851c5f1ed333e73ff19b38eb17e496fb8584468ff9e23e95ab1503f74300c
- comanda-digital-backend/src/test/java/br/com/comanda/ordering/QuantitiesTest.java — 49d17b8e7633869388c5ed5db6907a39f16b90153cb714e85af7e050edeb8a6b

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

## comanda-digital-backend/src/main/resources/db/migration/V1__identity.sql

~~~~~~sql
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

~~~~~~sql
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

~~~~~~sql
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

## comanda-digital-backend/src/main/resources/db/migration/V7__transfers_and_cancellations.sql

~~~~~~sql
CREATE TABLE table_transfer (
 id uuid PRIMARY KEY, tenant_id uuid NOT NULL REFERENCES tenant(id), UNIQUE(tenant_id,id),
 order_id uuid NOT NULL, order_version bigint NOT NULL CHECK(order_version>0),
 UNIQUE(tenant_id,order_id,order_version),
 from_table_id uuid NOT NULL, to_table_id uuid NOT NULL CHECK(to_table_id<>from_table_id),
 from_label varchar(50) NOT NULL CHECK(from_label ~ '[^[:space:]]'),
 to_label varchar(50) NOT NULL CHECK(to_label ~ '[^[:space:]]'),
 transferred_by uuid NOT NULL, transferred_at timestamptz NOT NULL CHECK(isfinite(transferred_at)),
 reason varchar(250) CHECK(reason <> '' AND reason !~ '^[[:space:]]|[[:space:]]$|[[:cntrl:]]'),
 FOREIGN KEY(tenant_id,order_id) REFERENCES customer_order(tenant_id,id),
 FOREIGN KEY(tenant_id,from_table_id) REFERENCES dining_table(tenant_id,id),
 FOREIGN KEY(tenant_id,to_table_id) REFERENCES dining_table(tenant_id,id),
 FOREIGN KEY(tenant_id,transferred_by) REFERENCES user_account(tenant_id,id)
);
CREATE TRIGGER freeze_transfer BEFORE UPDATE OR DELETE OR TRUNCATE ON table_transfer
 FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();

CREATE TABLE cancellation_request (
 id uuid PRIMARY KEY, tenant_id uuid NOT NULL REFERENCES tenant(id), UNIQUE(tenant_id,id),
 order_item_id uuid NOT NULL, quantity integer NOT NULL CHECK(quantity BETWEEN 1 AND 999),
 reason varchar(250) NOT NULL CHECK(reason <> '' AND reason !~ '^[[:space:]]|[[:space:]]$|[[:cntrl:]]'),
 status text NOT NULL, delivered_exception boolean NOT NULL,
 requested_by uuid NOT NULL, requested_at timestamptz NOT NULL CHECK(isfinite(requested_at)),
 decided_by uuid, decided_at timestamptz CHECK(isfinite(decided_at) AND decided_at>=requested_at),
 decision_reason varchar(250) CHECK(decision_reason <> '' AND decision_reason !~ '^[[:space:]]|[[:space:]]$|[[:cntrl:]]'),
 version bigint NOT NULL,
 FOREIGN KEY(tenant_id,order_item_id) REFERENCES order_item(tenant_id,id),
 FOREIGN KEY(tenant_id,requested_by) REFERENCES user_account(tenant_id,id),
 FOREIGN KEY(tenant_id,decided_by) REFERENCES user_account(tenant_id,id),
 CHECK (
   (status='REQUESTED' AND NOT delivered_exception AND version=0 AND decided_by IS NULL
      AND decided_at IS NULL AND decision_reason IS NULL)
   OR (version=1 AND decided_by IS NOT NULL AND decided_at IS NOT NULL AND (
      (status='REJECTED' AND NOT delivered_exception AND decision_reason IS NOT NULL)
      OR (status='APPROVED' AND decision_reason IS NULL AND
          (NOT delivered_exception OR (requested_by=decided_by AND requested_at=decided_at)))))
 )
);
CREATE UNIQUE INDEX uq_pending_cancellation ON cancellation_request(tenant_id,order_item_id) WHERE status='REQUESTED';
CREATE INDEX cancellation_by_item ON cancellation_request(tenant_id,order_item_id,status);
CREATE INDEX cancellation_pending ON cancellation_request(tenant_id,requested_at,id) WHERE status='REQUESTED';
CREATE INDEX cancellation_history ON cancellation_request(tenant_id,decided_at,id) WHERE status IN ('APPROVED','REJECTED');

CREATE FUNCTION guard_cancellation() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 IF TG_OP='INSERT' THEN
   IF NEW.status='REQUESTED' OR NEW.delivered_exception THEN RETURN NEW; END IF;
 ELSIF OLD.status='REQUESTED' AND NEW.status IN ('APPROVED','REJECTED')
   AND (OLD.id,OLD.tenant_id,OLD.order_item_id,OLD.quantity,OLD.reason,OLD.delivered_exception,OLD.requested_by,OLD.requested_at)
    IS NOT DISTINCT FROM
       (NEW.id,NEW.tenant_id,NEW.order_item_id,NEW.quantity,NEW.reason,NEW.delivered_exception,NEW.requested_by,NEW.requested_at)
 THEN RETURN NEW;
 END IF;
 RAISE EXCEPTION 'Invalid cancellation transition' USING ERRCODE='23514';
END $$;
CREATE TRIGGER cancellation_transition BEFORE INSERT OR UPDATE ON cancellation_request
 FOR EACH ROW EXECUTE FUNCTION guard_cancellation();
CREATE TRIGGER keep_cancellation BEFORE DELETE OR TRUNCATE ON cancellation_request
 FOR EACH STATEMENT EXECUTE FUNCTION protect_order_history();

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/audit/Audit.java

~~~~~~java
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
        record(command,tenant,type,target,action,changes,null);
    }

    public void record(Command command, UUID tenant, String type, UUID target, String action, Map<String, ?> changes, String reason) {
        jdbc.update("""
            insert into audit_event (id,tenant_id,actor_id,actor_role,action,target_type,target_id,correlation_id,changes,reason)
            values (?,?,?,?,?,?,?,?,?::jsonb,?)
            """, UUID.randomUUID(), tenant, command.actor(), command.role(), action, type, target,
                command.correlation(), mapper.writeValueAsString(changes), reason);
    }
}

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
        order.put("canReceive",active && !Boolean.TRUE.equals(order.get("hasPendingCancellation")) && shift!=null && total.compareTo(paid)>0);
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
        Quantities.requireUnpaused(db,tenant,target);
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

## comanda-digital-backend/src/main/java/br/com/comanda/catalog/Sales.java

~~~~~~java
package br.com.comanda.catalog;

import br.com.comanda.shared.ApiFailure;
import java.math.BigDecimal;
import java.util.*;
import br.com.comanda.catalog.PizzaPricing.*;
import br.com.comanda.tenant.PizzaRule;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public record Sales(NamedParameterJdbcTemplate db,PizzaRule rules) {
    public record Product(String name,String destination,UUID variant,BigDecimal price) {}

    public record Request(UUID productId,Choice pizza) {}
    public record Resolved(Product product,Quote quote) {}
    private record Pair(UUID part,UUID size) {}

    public List<Resolved> lock(UUID tenant,List<Request> requests) {
        var ids=new HashSet<UUID>();
        var sizes=new HashSet<UUID>();
        var flavors=new HashSet<UUID>();
        var options=new HashSet<UUID>();
        var flavorCells=new HashSet<Pair>();
        var optionCells=new HashSet<Pair>();
        for (var request:requests) {
            ids.add(request.productId);
            var pizza=request.pizza;
            if (pizza==null) continue;
            sizes.add(pizza.sizeId());
            flavors.addAll(pizza.flavorIds());
            options.addAll(pizza.options());
            pizza.flavorIds().forEach(id->flavorCells.add(new Pair(id,pizza.sizeId())));
            pizza.options().forEach(id->optionCells.add(new Pair(id,pizza.sizeId())));
        }
        String rule=sizes.isEmpty()?null:rules.read(tenant,true);
        var params=Map.of("tenant",tenant,"ids",ids);
        var rows=db.queryForList("""
                select id,category_id,name,destination,active,type from product
                where tenant_id=:tenant and id in (:ids) order by id for share
                """,params);
        if (rows.size()!=ids.size()) throw ApiFailure.missing();
        var categories=new HashSet<UUID>();
        for (var row:rows) {
            if (!Boolean.TRUE.equals(row.get("active"))) throw unavailable();
            categories.add((UUID)row.get("category_id"));
        }
        if (db.queryForList("""
                select id from category where tenant_id=:tenant and id in (:categories) and active order by id for share
                """,Map.of("tenant",tenant,"categories",categories)).size()!=categories.size()) throw unavailable();
        var variants=new HashMap<UUID,Map<String,Object>>();
        db.queryForList("""
                select id,product_id,price from product_variant
                where tenant_id=:tenant and product_id in (:ids) order by id for share
                """,params).forEach(row->variants.put((UUID)row.get("product_id"),row));
        var products=new HashMap<UUID,Product>();
        for (var row:rows) {
            UUID id=(UUID)row.get("id");
            var variant=variants.get(id);
            if (variant==null) {
                if ("SIMPLE".equals(row.get("type"))) throw unavailable();
                products.put(id,new Product((String)row.get("name"),(String)row.get("destination"),null,null));
                continue;
            }
            products.put(id,new Product((String)row.get("name"),(String)row.get("destination"),
                    (UUID)variant.get("id"),(BigDecimal)variant.get("price")));
        }
        for (var request:requests) {
            var product=products.get(request.productId);
            if ((request.pizza==null)!=(product.variant!=null)) throw ApiFailure.invalid("pizza");
        }
        var sizeRows=roots(tenant,"pizza_size",sizes);
        var flavorRows=roots(tenant,"pizza_flavor",flavors);
        var optionRows=roots(tenant,"addon_option",options);
        var flavorPrices=prices(tenant,"flavor",flavorCells);
        var optionPrices=prices(tenant,"option",optionCells);
        var result=new ArrayList<Resolved>();
        for (var request:requests) {
            var product=products.get(request.productId);
            var choice=request.pizza;
            if (choice==null) {
                result.add(new Resolved(product,null));
                continue;
            }
            var size=local(sizeRows.get(choice.sizeId()),request.productId);
            var selected=choice.flavorIds().stream().map(id->part(request,id,null,flavorRows,flavorPrices)).toList();
            var extras=choice.options().stream().map(id->part(request,id,id.equals(choice.crustId())?"CRUST":"ADDON",
                    optionRows,optionPrices)).toList();
            result.add(new Resolved(product,PizzaPricing.calculate((String)size.get("name"),(int)size.get("max_flavors"),
                    rule,selected,extras)));
        }
        return result;
    }

    private Map<UUID,Map<String,Object>> roots(UUID tenant,String table,Set<UUID> ids) {
        var result=new HashMap<UUID,Map<String,Object>>();
        if (!ids.isEmpty()) db.queryForList("select * from "+table+
                " where tenant_id=:tenant and id in (:ids) order by id for share",Map.of("tenant",tenant,"ids",ids))
                .forEach(row->result.put((UUID)row.get("id"),row));
        if (ids.size()!=result.size()) throw ApiFailure.missing();
        return result;
    }

    private Map<Pair,BigDecimal> prices(UUID tenant,String key,Set<Pair> pairs) {
        var result=new HashMap<Pair,BigDecimal>();
        if (pairs.isEmpty()) return result;
        var values=pairs.stream().map(p->new Object[]{p.part,p.size}).toList();
        for (var row:db.queryForList("select "+key+"_id as part,pizza_size_id,price,active from pizza_"+key+
                "_price where tenant_id=:tenant and ("+key+"_id,pizza_size_id) in (:pairs) order by 1,2 for share",
                Map.of("tenant",tenant,"pairs",values)))
            if ((boolean)row.get("active"))
                result.put(new Pair((UUID)row.get("part"),(UUID)row.get("pizza_size_id")),(BigDecimal)row.get("price"));
        return result;
    }

    private static Map<String,Object> local(Map<String,Object> row,UUID product) {
        if (!product.equals(row.get("product_id"))) throw ApiFailure.missing();
        if (!(boolean)row.get("active")) throw unavailable();
        return row;
    }

    private static Part part(Request request,UUID id,String kind,Map<UUID,Map<String,Object>> rows,Map<Pair,BigDecimal> prices) {
        var row=local(rows.get(id),request.productId);
        if (!Objects.equals(kind,row.get("kind"))) throw ApiFailure.invalid("kind");
        var price=prices.get(new Pair(id,request.pizza.sizeId()));
        if (price==null) throw unavailable();
        return new Part(id,(String)row.get("name"),kind,price);
    }

    static ApiFailure unavailable() {
        return new ApiFailure(409,"PRODUCT_UNAVAILABLE","Produto indisponível. Revise a seleção.");
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/identity/Account.java

~~~~~~java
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

    @Transient java.time.Instant expiresAt;
    public void checkExpiry() {
        if (expiresAt == null || !expiresAt.isAfter(java.time.Instant.now()))
            throw br.com.comanda.shared.ApiFailure.revoked();
    }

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
            "/orders(?:/(?:tables|categories|products|pizzas|ready-items|"+UUID_PATH+"(?:/(?:closing|reopen|cancel|batches|payments|transfers))?|items/"+
            UUID_PATH+"/(?:deliver|cancellations)))?|/cancellations(?:/"+UUID_PATH+"/decision)?|/kitchen/items(?:/"+UUID_PATH+"/advance)?");

    private static Errors.Problem operationPath(HttpServletRequest request) {
        String path=request.getRequestURI();
        if (!ORDER_PATH.matcher(path).matches()) return new Errors.Problem("NOT_FOUND","Rota desconhecida.",null);
        boolean collection=path.equals("/orders");
        boolean command=!path.equals("/cancellations") && path.matches(".*/(closing|reopen|cancel|batches|payments|advance|deliver|transfers|cancellations|decision)");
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
                        .requestMatchers(HttpMethod.GET,"/cancellations").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.POST,"/cancellations/{id}/decision").hasAnyRole("OWNER","MANAGER")
                        .requestMatchers(HttpMethod.GET,"/orders/tables","/orders/categories","/orders/products","/orders/pizzas","/orders/ready-items")
                            .hasAnyRole("OWNER","MANAGER","WAITER")
                        .requestMatchers(HttpMethod.GET,"/orders","/orders/{id:[a-fA-F0-9-]+}")
                            .hasAnyRole("OWNER","MANAGER","WAITER","CASHIER")
                        .requestMatchers(HttpMethod.POST,"/orders","/orders/{id}/batches","/orders/{id}/cancel","/orders/items/{id}/deliver","/orders/{id}/transfers","/orders/items/{id}/cancellations")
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
            if (path.startsWith("/cash-register/") || path.startsWith("/store/") || path.startsWith("/orders") || path.startsWith("/kitchen/") || path.startsWith("/cancellations")) res.setHeader("Cache-Control", "private, no-store");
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
                    if (path.equals("/orders") || path.startsWith("/orders/") || path.startsWith("/kitchen/") || path.startsWith("/cancellations")) {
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

## comanda-digital-backend/src/main/java/br/com/comanda/identity/TeamAccounts.java

~~~~~~java
package br.com.comanda.identity;

import br.com.comanda.shared.ApiFailure;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public record TeamAccounts(JdbcTemplate jdbc, PasswordEncoder encoder, org.springframework.context.ApplicationEventPublisher events) {
    public static String normalize(String email) { return Passwords.normalize(email); }

    public static void validatePassword(String value) {
        if (!Passwords.valid(value)) throw ApiFailure.invalid("temporaryPassword");
    }

    public String hash(String value) {
        return encoder.encode(value);
    }

    public void lock(Account actor, UUID target) {
        // Ordem de bytes do PostgreSQL, não a comparação de longs com sinal de UUID.
        boolean first = target != null && target.toString().compareTo(actor.id.toString()) < 0;
        boolean found = !first || lockTarget(actor.tenantId(),target);
        lockActive(actor.tenantId(),actor.id,actor.role,actor.authVersion);
        if (!first && target != null && !target.equals(actor.id)) found = lockTarget(actor.tenantId(),target);
        if (!found) throw ApiFailure.missing();
    }

    void lockActive(UUID tenant, UUID id, String role, long version) {
        if (jdbc.queryForList("""
                select id from user_account where tenant_id=? and id=? and active and not must_change_password
                and role=? and auth_version=? for share
                """, UUID.class, tenant,id,role,version).isEmpty())
            throw ApiFailure.revoked();
    }

    private boolean lockTarget(UUID tenant, UUID id) {
        return !jdbc.queryForList("select id from user_account where tenant_id=? and id=? for update",
                UUID.class,tenant,id).isEmpty();
    }

    public void create(UUID tenant, UUID id, String name, String email, String role, String hash) {
        jdbc.update("""
                insert into user_account (tenant_id,id,name,email,role,password_hash,active,must_change_password)
                values (?,?,?,?,?,?,true,true)
                """,tenant,id,name,email,role,hash);
    }

    public void edit(UUID tenant, UUID id, String name, String email, String role) {
        long version=jdbc.queryForObject("""
                update user_account set name=?, email=?, role=?, version=version+1,
                auth_version=auth_version+case when email<>? or role<>? then 1 else 0 end
                where tenant_id=? and id=? returning auth_version
                """,Long.class,name,email,role,email,role,tenant,id);
        events.publishEvent(new br.com.comanda.shared.EventRegistry.AccountCut(id,version));
    }

    public void status(UUID tenant, UUID id, boolean active) {
        long version=jdbc.queryForObject("""
                update user_account set active=?, version=version+1, auth_version=auth_version+?
                where tenant_id=? and id=? returning auth_version
                """,Long.class,active,active?0:1,tenant,id);
        events.publishEvent(new br.com.comanda.shared.EventRegistry.AccountCut(id,version));
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/kitchen/Kitchen.java

~~~~~~java
package br.com.comanda.kitchen;

import br.com.comanda.identity.Account;
import br.com.comanda.ordering.*;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.StoreInput;
import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

@RestController
class Kitchen {
    private final Commands commands;
    private final Items items;
    private final NamedParameterJdbcTemplate db;
    private final tools.jackson.databind.ObjectMapper mapper;

    Kitchen(Commands commands,Items items,NamedParameterJdbcTemplate db,tools.jackson.databind.ObjectMapper mapper) {
        this.commands=commands; this.items=items; this.db=db; this.mapper=mapper;
    }
    record Advance(Long version,String productionStatus) {}

    @PostMapping(value="/kitchen/items/{id}/advance",consumes="application/json")
    Object advance(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var request=commands.keys().read(http,Advance.class);
        UUID target=StoreInput.uuid(id);
        var body=request.body();
        Commands.revision(body.version);
        var step=switch(body.productionStatus) {
            case "IN_PROGRESS" -> Items.Step.START;
            case "READY" -> Items.Step.READY;
            case null, default -> throw ApiFailure.invalid("productionStatus");
        };
        return commands.run(actor,"ADVANCE_ITEM",target,request,200,c->items.advance(c,target,body.version,step));
    }

    @GetMapping("/kitchen/items")
    @org.springframework.transaction.annotation.Transactional(readOnly=true,isolation=org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
    public Object queue(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        var page=Listing.parse(db,actor.tenantId(),query,"destination");
        return cards(page,"i.production_status in ('PENDING','IN_PROGRESS')"+
                page.filter("destination","BAR|KITCHEN","i.destination_snapshot"),"b.sent_at,i.id");
    }

    @GetMapping("/orders/ready-items")
    @org.springframework.transaction.annotation.Transactional(readOnly=true,isolation=org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
    public Object ready(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        return cards(Listing.parse(db,actor.tenantId(),query),"i.production_status='READY'","i.ready_at,i.id");
    }

    private Object cards(Listing page,String filter,String order) {
        String select="""
                select o.id as "orderId",o.number,o.service_type as "serviceType",t.label as "tableLabel",
                o.customer_label as "customerLabel",b.id as "batchId",i.id as "itemId",i.product_name_snapshot as "productName",
"""+Quantities.PIZZA+Quantities.FIELDS+"""
                i.quantity,i.destination_snapshot as destination,i.notes,b.sent_at as "sentAt",i.started_at as "startedAt",
                i.ready_at as "readyAt",i.production_status as "productionStatus",i.version
                """;
        String from="""
                from order_item i join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                join customer_order o on o.tenant_id=b.tenant_id and o.id=b.order_id
                left join dining_table t on t.tenant_id=o.tenant_id and t.id=o.table_id
                """+Quantities.JOIN+"""
                where i.tenant_id=:tenant and q.valid>0 and
                """+filter;
        var rows=page.rows(select+from+" order by "+order+" limit :size offset :offset");
        rows.forEach(row->row.computeIfPresent("pizza",(k,v)->mapper.readTree((String)v)));
        rows.forEach(Quantities::project);
        rows.forEach(row->row.remove("pizza",null));
        return page.page(rows,db.queryForObject("select count(*) "+from,page.params(),Long.class));
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Adjustments.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.identity.Account;
import br.com.comanda.ordering.Commands.Context;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.*;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
record Adjustments(Commands commands,Orders orders,JdbcTemplate db,History history) {
    record Transfer(Long version,UUID fromTableId,UUID toTableId,String expectedFromLabel,String expectedToLabel,String reason) {}
    record Request(UUID orderId,Long orderVersion,Long itemVersion,Integer quantity,String reason,Boolean deliveredException) {}
    record Decision(UUID orderId,UUID itemId,Long orderVersion,Long itemVersion,Long version,String decision,String decisionReason) {}

    private <T> Idempotency.Request<T> read(HttpServletRequest http,Class<T> type) {
        var input=commands.keys().read(http,type);
        if (input.key().version()!=4 || input.key().variant()!=2) throw ApiFailure.invalid("request");
        return input;
    }

    @PostMapping(value="/orders/{id}/transfers",consumes="application/json")
    Object transfer(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var input=read(http,Transfer.class);
        var t=input.body();
        var target=StoreInput.uuid(id);
        Commands.revision(t.version);
        if (t.fromTableId==null || t.toTableId==null || t.fromTableId.equals(t.toTableId)
                || t.expectedFromLabel==null || t.expectedToLabel==null) throw ApiFailure.invalid("request");
        StoreInput.text(t.expectedFromLabel,"expectedFromLabel",50);
        StoreInput.text(t.expectedToLabel,"expectedToLabel",50);
        if (t.reason!=null) StoreInput.text(t.reason,"reason",250);
        return commands.run(actor,"TRANSFER_TABLE",target,input,201,c->move(c,target,t));
    }

    private Object move(Context c,UUID target,Transfer t) {
        UUID tenant=c.tenant(),id=UUID.randomUUID();
        record Table(UUID id,String label,boolean active) {}
        var pair=db.query("""
                select id,label,active from dining_table where tenant_id=? and id in (?,?) order by id for update
                """,(rs,n)->new Table(rs.getObject(1,UUID.class),rs.getString(2),rs.getBoolean(3)),
                tenant,t.fromTableId,t.toTableId);
        if (pair.size()!=2) throw ApiFailure.missing();
        var from=pair.getFirst().id.equals(t.fromTableId)?pair.getFirst():pair.getLast();
        var to=pair.getFirst()==from?pair.getLast():pair.getFirst();
        var order=orders.acquire(c,target,false);
        if (!from.id.equals(order.table()) || !"OPEN".equals(order.status())) throw Commands.invalidState();
        StoreCommands.check(order.version(),t.version);
        if (!from.label.equals(t.expectedFromLabel) || !to.label.equals(t.expectedToLabel))
            throw new ApiFailure(409,"STALE_VERSION","Confira os nomes das mesas novamente.");
        if (!to.active) throw new ApiFailure(409,"TABLE_INACTIVE","Mesa inativa.");
        if (Orders.hasActiveOrder(db,tenant,to.id)) throw Orders.alreadyOpen();
        db.update("update customer_order set table_id=?,version=version+1 where tenant_id=? and id=?",to.id,tenant,target);
        db.update("""
                insert into table_transfer(id,tenant_id,order_id,order_version,from_table_id,to_table_id,
                from_label,to_label,transferred_by,transferred_at,reason) values (?,?,?,?,?,?,?,?,?,clock_timestamp(),?)
                """,id,tenant,target,t.version+1,from.id,to.id,from.label,to.label,c.actor(),t.reason);
        orders.audit().record(c.audit(),tenant,"CUSTOMER_ORDER",target,"TABLE_TRANSFERRED",
                Map.of("transferId",id,"fromTableId",from.id,"toTableId",to.id,"version",increment(t.version)),t.reason);
        orders.events().publishEvent(Signal.order(tenant,"TABLE_TRANSFERRED",target));
        if (db.queryForObject("""
                select exists(select from order_batch b join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                """+Quantities.JOIN+" where b.tenant_id=? and b.order_id=? and q.valid>0 and i.production_status in ('PENDING','IN_PROGRESS'))",
                Boolean.class,tenant,target))
            orders.events().publishEvent(Signal.table(tenant,"QUEUE_LABEL_CHANGED",null));
        return history.entry(tenant,id,true);
    }

    @PostMapping(value="/orders/items/{id}/cancellations",consumes="application/json")
    Object request(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var input=read(http,Request.class);
        var r=input.body();
        var item=StoreInput.uuid(id);
        Commands.revision(r.orderVersion);
        Commands.revision(r.itemVersion);
        if (r.orderId==null || r.deliveredException==null || r.quantity==null || r.quantity<1 || r.quantity>999
                || r.reason==null) throw ApiFailure.invalid("request");
        StoreInput.text(r.reason,"reason",250);
        if (r.deliveredException && actor.role().equals("WAITER")) throw ApiFailure.denied();
        return commands.run(actor,"REQUEST_CANCELLATION",item,input,201,c->{
            var line=lock(c,r.orderId,item);
            if (line.delivered() && actor.role().equals("WAITER")) throw ApiFailure.denied();
            eligible(c,line);
            if (line.delivered()!=r.deliveredException) throw Commands.invalidState();
            var balance=Quantities.read(db,c.tenant(),item);
            if (balance.requested()>0) throw Quantities.paused();
            line.check(r.orderVersion,r.itemVersion);
            if (r.quantity>balance.valid()) throw Commands.invalidState();
            UUID request=UUID.randomUUID();
            String status=r.deliveredException?"APPROVED":"REQUESTED";
            db.update("""
                    insert into cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
                    requested_by,requested_at,decided_by,decided_at,version)
                    select ?,?,?,?,?,?,?,?,at_time,?,case when ? then at_time end,?
                    from (select clock_timestamp() at_time) stamp
                    """,request,c.tenant(),item,r.quantity,r.reason,status,r.deliveredException,c.actor(),
                    r.deliveredException?c.actor():null,r.deliveredException,r.deliveredException?1:0);
            return finish(c,line,balance,request,r.quantity,status,r.reason);
        });
    }

    @PostMapping(value="/cancellations/{id}/decision",consumes="application/json")
    Object decide(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var input=read(http,Decision.class);
        var d=input.body();
        var target=StoreInput.uuid(id);
        Commands.revision(d.orderVersion);
        Commands.revision(d.itemVersion);
        Commands.revision(d.version);
        if (d.orderId==null || d.itemId==null || d.decision==null || !d.decision.matches("APPROVE|REJECT")
                || d.decision.equals("REJECT")!=(d.decisionReason!=null)) throw ApiFailure.invalid("decision");
        if (d.decisionReason!=null) StoreInput.text(d.decisionReason,"decisionReason",250);
        return commands.run(actor,"DECIDE_CANCELLATION",target,input,200,c->{
            var line=lock(c,d.orderId,d.itemId);
            var row=db.queryForList("""
                    select quantity,status,version from cancellation_request where tenant_id=? and order_item_id=? and id=? for update
                    """,c.tenant(),d.itemId,target).stream().findFirst().orElseThrow(ApiFailure::missing);
            eligible(c,line);
            if (!"REQUESTED".equals(row.get("status")) || line.delivered()) throw Commands.invalidState();
            line.check(d.orderVersion,d.itemVersion);
            StoreCommands.check((long)row.get("version"),d.version);
            var balance=Quantities.read(db,c.tenant(),d.itemId);
            if (balance.requested()!=(int)row.get("quantity")) throw new IllegalStateException();
            String status=d.decision.equals("APPROVE")?"APPROVED":"REJECTED";
            db.update("""
                    update cancellation_request set status=?,decided_by=?,decision_reason=?,
                    decided_at=greatest(clock_timestamp(),requested_at),version=1 where tenant_id=? and id=?
                    """,status,c.actor(),d.decisionReason,c.tenant(),target);
            return finish(c,line,balance,target,balance.requested(),status,d.decisionReason);
        });
    }

    private record Line(Orders.Order order,UUID item,String stage,String destination,long version) {
        boolean delivered() { return stage.equals("DELIVERED"); }
        void check(long root,long revision) {
            StoreCommands.check(order.version(),root);
            StoreCommands.check(version,revision);
        }
    }

    private Line lock(Context c,UUID root,UUID item) {
        var order=orders.acquire(c,root,false);
        return db.query("""
                select i.production_status,i.destination_snapshot,i.version from order_item i
                join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                where i.tenant_id=? and i.id=? and b.order_id=? for update of i
                """,(rs,n)->new Line(order,item,rs.getString(1),rs.getString(2),rs.getLong(3)),
                c.tenant(),item,root).stream().findFirst().orElseThrow(ApiFailure::missing);
    }

    private void eligible(Context c,Line line) {
        if (!Set.of("OPEN","CLOSING").contains(line.order.status())) throw Commands.invalidState();
        if (db.queryForObject("select exists(select from payment where tenant_id=? and order_id=? and status='CONFIRMED')",
                Boolean.class,c.tenant(),line.order.id()))
            throw new ApiFailure(409,"ORDER_HAS_PAYMENTS","Já há pagamento confirmado nesta comanda.");
    }

    private static Map<String,Long> increment(long before) { return Map.of("before",before,"after",before+1); }

    private Object finish(Context c,Line line,Quantities before,UUID request,int quantity,String status,String reason) {
        var after=new Quantities(before.original(),before.cancelled()+("APPROVED".equals(status)?quantity:0),
                "REQUESTED".equals(status)?quantity:0);
        UUID tenant=c.tenant(),root=line.order.id();
        db.update("update customer_order set version=version+1 where tenant_id=? and id=?",tenant,root);
        db.update("update order_item set version=version+1 where tenant_id=? and id=?",tenant,line.item);
        String action="CANCELLATION_"+status;
        var changes=new HashMap<String,Object>(Map.of("orderId",root,"itemId",line.item,"quantity",quantity,
                "productionStatus",line.stage,"deliveredException",line.delivered(),"status",status,
                "orderVersion",increment(line.order.version()),"itemVersion",increment(line.version)));
        if (!status.equals("REQUESTED")) {
            changes.put("validQuantity",Map.of("before",before.valid(),"after",after.valid()));
            changes.put("version",line.delivered()?1:increment(0));
            if (!line.delivered()) changes.put("status",Map.of("before","REQUESTED","after",status));
        }
        orders.audit().record(c.audit(),tenant,"CANCELLATION_REQUEST",request,action,changes,reason);
        var row=history.entry(tenant,request,false);
        orders.events().publishEvent(Signal.item(tenant,action,root,line.item,line.destination,
                (Instant)row.get(status.equals("REQUESTED")?"requestedAt":"decidedAt")));
        return Map.of("orderId",root,"orderVersion",line.order.version()+1,"itemVersion",line.version+1,
                "validQuantity",after.valid(),"cancelledQuantity",after.cancelled(),"request",row);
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
                if ("uq_pending_cancellation".equals(name)) throw Quantities.paused();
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

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/History.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.identity.Account;
import br.com.comanda.shared.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.*;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

@RestController
class History {
    private final NamedParameterJdbcTemplate db;
    private final tools.jackson.databind.ObjectMapper mapper;

    History(NamedParameterJdbcTemplate db,tools.jackson.databind.ObjectMapper mapper) {
        this.db=db;
        this.mapper=mapper;
    }

    private static final String TRANSFER="""
            select h.id as "transferId",h.order_id as "orderId",h.order_version as "orderVersion",
            h.from_table_id as "fromTableId",h.to_table_id as "toTableId",h.from_label as "fromLabel",
            h.to_label as "toLabel",h.transferred_by as "transferredBy",a.name as "transferredByName",
            h.transferred_at as "transferredAt",h.reason from table_transfer h
            join user_account a on a.tenant_id=h.tenant_id and a.id=h.transferred_by where h.tenant_id=:tenant
            """;
    private static final String REQUEST="""
            select r.id as "requestId",r.order_item_id as "itemId",r.quantity,r.reason,r.status,
            r.delivered_exception as "deliveredException",r.requested_by as "requestedBy",a.name as "requestedByName",
            r.requested_at as "requestedAt",r.decided_by as "decidedBy",d.name as "decidedByName",
            r.decided_at as "decidedAt",r.decision_reason as "decisionReason",r.version
            """;
    private static final String AUTHORS="""
            join user_account a on a.tenant_id=r.tenant_id and a.id=r.requested_by
            left join user_account d on d.tenant_id=r.tenant_id and d.id=r.decided_by
            """;
    private static final String CHAIN="""
            join order_item i on i.tenant_id=r.tenant_id and i.id=r.order_item_id
            join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
            """;

    static void attach(Listing page,Map<String,Object> order) {
        order.put("transfers",page.rows(TRANSFER+" and h.order_id=:id order by h.order_version"));
        order.put("cancellations",page.rows(REQUEST+" from cancellation_request r "+AUTHORS+CHAIN+
                " where r.tenant_id=:tenant and b.order_id=:id order by r.requested_at,r.id"));
    }

    Map<String,Object> entry(UUID tenant,UUID id,boolean transfer) {
        return new Listing(db,Map.of("tenant",tenant,"id",id),0,1).rows(transfer?TRANSFER+" and h.id=:id":
                REQUEST+" from cancellation_request r "+AUTHORS+" where r.tenant_id=:tenant and r.id=:id").getFirst();
    }

    @GetMapping("/cancellations")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object panel(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        var page=Listing.parse(db,actor.tenantId(),query,"bucket");
        boolean pending=switch((String)page.params().getOrDefault("bucket","PENDING")) {
            case "PENDING" -> true;
            case "HISTORY" -> false;
            default -> throw ApiFailure.invalid("bucket");
        };
        String from=" from cancellation_request r where r.tenant_id=:tenant and "+
                (pending?"r.status='REQUESTED'":"r.status in ('APPROVED','REJECTED')");
        String order=pending?" order by r.requested_at,r.id":" order by r.decided_at desc,r.id desc";
        var rows=page.rows("with entries as materialized (select r.*"+from+order+" limit :size offset :offset), "+"""
                lines as materialized (
                  select i.tenant_id,i.id,b.order_id,i.version,i.product_name_snapshot,i.production_status,i.notes,
                  """+Quantities.PIZZA+"""
                  i.quantity,q.valid,c.cancelled
                  from (select distinct tenant_id,order_item_id from entries) r
                  """+CHAIN+Quantities.JOIN+") "+REQUEST+"""
                ,o.id as "orderId",o.number,o.service_type as "serviceType",t.label as "tableLabel",
                o.customer_label as "customerLabel",o.version as "orderVersion",i.version as "itemVersion",
                i.product_name_snapshot as "productName",i.production_status as "productionStatus",i.notes,
                i."itemType",i.pizza,i.quantity as original,i.valid as "validQuantity",i.cancelled as "cancelledQuantity"
                from entries r
                """+AUTHORS+"""
                join lines i on i.tenant_id=r.tenant_id and i.id=r.order_item_id
                join customer_order o on o.tenant_id=i.tenant_id and o.id=i.order_id
                left join dining_table t on t.tenant_id=o.tenant_id and t.id=o.table_id
                """+order);
        for (var row:rows) {
            var request=new LinkedHashMap<String,Object>();
            for (var key:List.of("requestId","itemId","quantity","reason","status","deliveredException","requestedBy",
                    "requestedByName","requestedAt","decidedBy","decidedByName","decidedAt","decisionReason","version"))
                request.put(key,row.remove(key));
            row.put("request",request);
            row.put("quantity",row.remove("original"));
            row.remove("pizza",null);
            row.computeIfPresent("pizza",(k,v)->mapper.readTree((String)v));
        }
        return page.page(rows,db.queryForObject("select count(*)"+from,page.params(),Long.class));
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
        if (db.queryForList("select id from order_item where tenant_id=? and id=? for update",
                UUID.class,ctx.tenant(),id).isEmpty()) throw ApiFailure.missing();
        var quantities=Quantities.read(db,ctx.tenant(),id);
        if (quantities.requested()>0) throw Quantities.paused();
        if (quantities.valid()==0) throw Commands.invalidState();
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
                select coalesce(sum(i.unit_price_snapshot*q.valid),0.00) from order_batch b
                join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                """+Quantities.JOIN+" where b.tenant_id=? and b.order_id=?",BigDecimal.class,tenant,order);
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
        db.queryForList("""
                select i.id from order_item i join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                where b.tenant_id=? and b.order_id=? order by i.id for update of i
                """,UUID.class,ctx.tenant(),order);
        var values=db.query("""
                select i.id,i.production_status,i.unit_price_snapshot*q.valid from order_item i
                join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                """+Quantities.JOIN+" where b.tenant_id=? and b.order_id=? and q.valid>0",(rs,n)->{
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
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object tables(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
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
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object list(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        var page=Listing.parse(db,actor.tenantId(),query,"serviceType","status");
        String from=" from customer_order where tenant_id=:tenant and status in ('OPEN','CLOSING')"+
                page.filter("serviceType","TABLE|COUNTER","service_type")+page.filter("status","OPEN|CLOSING","status");
        return page.result("with orders as materialized (select *"+from+
                " order by opened_at,id limit :size offset :offset) "+SUMMARY+"""
                ,cast(coalesce(sum(i.unit_price_snapshot*q.valid),0.00) as text) as subtotal,bool_or(c.requested>0) as "hasPendingCancellation" from orders o
                """+TABLE+"""
                left join order_batch b on b.tenant_id=o.tenant_id and b.order_id=o.id
                left join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                """+Quantities.JOIN+"""
                group by o.id,o.number,o.status,o.version,o.opened_at,o.service_type,t.label,o.customer_label
                order by o.opened_at,o.id
                """,from);
    }

    public Map<String,Object> consumption(Account actor,String id,MultiValueMap<String,String> query) {
        StoreInput.noQuery(query);
        var page=Listing.parse(db,actor.tenantId(),query);
        page.params().put("id",StoreInput.uuid(id));
        var order=page.rows(SUMMARY+",o.table_id as \"tableId\",o.service_fee_applied as \"serviceFeeApplied\",cast(o.service_fee_percentage_snapshot as text) as \"serviceFeePercentage\",cast(coalesce(o.service_fee_amount_snapshot,0.00) as text) as \"serviceFeeAmount\" from customer_order o"+TABLE+"where o.tenant_id=:tenant and o.id=:id")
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
                """+Quantities.FIELDS+"""
                cast(i.unit_price_snapshot*q.valid as text) as "validTotalPrice",i.quantity,i.notes,i.destination_snapshot as destination,cast(i.unit_price_snapshot as text) as "unitPrice",
                cast(i.total_price_snapshot as text) as "totalPrice",i.production_status as "productionStatus",i.version
                from order_batch b join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                """+Quantities.JOIN+"""
                where b.tenant_id=:tenant and b.order_id=:id order by b.sent_at,b.id,i.id
                """);
        rows.forEach(row->row.computeIfPresent("pizza",(k,v)->mapper.readTree((String)v)));
        rows.forEach(row->row.remove("pizza",null));
        rows.forEach(Quantities::project);
        order.put("hasPendingCancellation",rows.stream().anyMatch(r->r.get("pendingCancellation")!=null));
        History.attach(page,order);
        order.put("items",rows);
        order.put("subtotal",rows.stream().map(row->new BigDecimal((String)row.get("validTotalPrice")))
                .reduce(new BigDecimal("0.00"),BigDecimal::add).toPlainString());
        return order;
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Quantities.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.shared.ApiFailure;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;

public record Quantities(int original,int cancelled,int requested) {
    public Quantities {
        if (cancelled<0 || cancelled>original || requested<0 || requested>original-cancelled)
            throw new IllegalStateException("Invalid cancellation balance");
    }

    public int valid() { return original-cancelled; }

    public static ApiFailure paused() {
        return new ApiFailure(409,"CANCELLATION_PENDING","Aguarde a decisão do cancelamento.");
    }

    // Uma linha por item, mesmo quando ainda não há histórico.
    public static final String PIZZA="""
                i.item_type as "itemType",
                case when i.item_type='PIZZA' then cast(json_build_object('sizeName',i.size_name_snapshot,
                    'flavors',(select json_agg(json_build_object('name',f.flavor_name_snapshot,
                        'fractionNumerator',f.fraction_numerator,'fractionDenominator',f.fraction_denominator)
                        order by f.position) from order_item_flavor f where f.tenant_id=i.tenant_id and f.order_item_id=i.id),
                    'options',coalesce((select json_agg(json_build_object('kind',a.option_kind_snapshot,'name',a.option_name_snapshot)
                        order by a.position) from order_item_addon a where a.tenant_id=i.tenant_id and a.order_item_id=i.id),'[]'))
                    as text) end as pizza,
                """;
    public static final String JOIN="""
            cross join lateral (
              select coalesce(sum(r.quantity) filter(where r.status='APPROVED'),0)::integer cancelled,
                     coalesce(max(r.quantity) filter(where r.status='REQUESTED'),0) requested
              from cancellation_request r where r.tenant_id=i.tenant_id and r.order_item_id=i.id
              and r.status in ('APPROVED','REQUESTED')
            ) c
            cross join lateral (select i.quantity-c.cancelled as valid) q
            """;
    public static final String FIELDS="""
            q.valid as "validQuantity",c.cancelled as "cancelledQuantity",c.requested,
            """;

    public static void project(Map<String,Object> row) {
        var quantities=new Quantities((int)row.get("quantity"),(int)row.get("cancelledQuantity"),(int)row.remove("requested"));
        row.put("pendingCancellation",quantities.requested==0?null:Map.of("quantity",quantities.requested));
    }

    static Quantities read(JdbcTemplate db,UUID tenant,UUID item) {
        return db.queryForObject("select i.quantity,c.cancelled,c.requested from order_item i "+JOIN+
                " where i.tenant_id=? and i.id=?",(rs,n)->new Quantities(rs.getInt(1),rs.getInt(2),rs.getInt(3)),tenant,item);
    }

    public static void requireUnpaused(JdbcTemplate db,UUID tenant,UUID order) {
        if (db.queryForObject("""
                select exists(select from order_batch b join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                join cancellation_request r on r.tenant_id=i.tenant_id and r.order_item_id=i.id
                where b.tenant_id=? and b.order_id=? and r.status='REQUESTED')
                """,Boolean.class,tenant,order)) throw paused();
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
                    """+Quantities.JOIN+"""
                    where q.valid>0 and o.tenant_id=? and o.table_id=? and i.production_status in ('PENDING','IN_PROGRESS'))
                    """,Boolean.class,tenant,id)) signal(tenant,"QUEUE_LABEL_CHANGED",null);
        } else if (Boolean.TRUE.equals(current.get("active"))) signal(tenant,"TABLE_UPDATED",id);
    }

    private void signal(UUID tenant,String type,UUID id) {
        events.publishEvent(br.com.comanda.shared.Signal.table(tenant,type,id));
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/shared/ApiFailure.java

~~~~~~java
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

~~~~~~java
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
        if (response.isCommitted()) return;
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
        if (ex.status==429) return ResponseEntity.status(429).header("Retry-After","5").body(ex.problem);
        return ResponseEntity.status(ex.status).body(ex.problem);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Problem> failure(Exception ex, jakarta.servlet.http.HttpServletRequest request, HttpServletResponse response) {
        if (response.isCommitted() || Boolean.TRUE.equals(request.getAttribute("admittedStream")) &&
                (request.getDispatcherType()==jakarta.servlet.DispatcherType.ASYNC ||
                 request.getDispatcherType()==jakarta.servlet.DispatcherType.ERROR)) return null;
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

## comanda-digital-backend/src/main/java/br/com/comanda/shared/EventRegistry.java

~~~~~~java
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
        if (!streams.accounts.getOrDefault(entry.access.actor,Set.of()).contains(entry) ||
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

    @PreDestroy synchronized void shutdown() {
        List.copyOf(active.keySet()).forEach(this::remove);
        writers.shutdownNow();
        clock.shutdown();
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

## comanda-digital-backend/src/main/java/br/com/comanda/shared/Listing.java

~~~~~~java
package br.com.comanda.shared;

import java.sql.Timestamp;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.util.MultiValueMap;

public record Listing(NamedParameterJdbcTemplate db,Map<String,Object> params,int page,int size) {
    public static Listing parse(NamedParameterJdbcTemplate db,UUID tenant,MultiValueMap<String,String> query,String... filters) {
        var params=new HashMap<String,Object>();
        params.put("tenant",tenant);
        int page=0,size=20;
        for (var entry:query.entrySet()) {
            var key=entry.getKey();
            var values=entry.getValue();
            if (values.size()!=1 || values.getFirst()==null) throw ApiFailure.invalid("query");
            String value=values.getFirst();
            if (key.equals("page") || key.equals("size")) {
                if (!value.matches("[0-9]{1,8}")) throw ApiFailure.invalid(key);
                if (key.equals("page")) page=Integer.parseInt(value);
                else size=Integer.parseInt(value);
            } else if (List.of(filters).contains(key)) params.put(key,value);
            else throw ApiFailure.invalid("query");
        }
        if (size<1 || size>100 || page>21474836) throw ApiFailure.invalid("query");
        params.put("size",size);
        params.put("offset",size*page);
        return new Listing(db,params,page,size);
    }

    public String filter(String name,String allowed,String expression) {
        if (!params.containsKey(name)) return "";
        if (!params.get(name).toString().matches(allowed)) throw ApiFailure.invalid(name);
        return " and "+expression+"=:"+name;
    }

    public Object list(String select,String from,String order) {
        return result(select+from+" order by "+order+" limit :size offset :offset",from);
    }

    public Object result(String sql,String from) {
        var total=db.queryForObject("select count(*) "+from,params,Long.class);
        return page(rows(sql),total);
    }

    public Object page(List<?> items,long total) {
        return Map.of("page",page,"size",size,"items",items,"totalElements",total);
    }

    public List<Map<String,Object>> rows(String sql) {
        var rows=db.queryForList(sql,params);
        rows.forEach(row->{ if ("PIZZA".equals(row.get("type"))) row.remove("price"); });
        rows.forEach(row->row.replaceAll((k,v)->v instanceof Timestamp t?t.toInstant():v));
        return rows;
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

## comanda-digital-backend/src/main/java/br/com/comanda/tenant/StoreInput.java

~~~~~~java
package br.com.comanda.tenant;

import br.com.comanda.shared.ApiFailure;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class StoreInput {
    private StoreInput() {}

    public static UUID uuid(String input) {
        return uuid(input,"id");
    }

    public static UUID uuid(String input, String field) {
        if (!input.matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}")) throw ApiFailure.invalid(field);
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

## comanda-digital-backend/src/test/java/br/com/comanda/identity/AdjustmentTest.java

~~~~~~java
package br.com.comanda.identity;

import br.com.comanda.ordering.Quantities;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.boot.test.system.CapturedOutput;
import java.util.concurrent.Callable;
import org.junit.jupiter.api.*;
import org.springframework.dao.DataAccessException;
import tools.jackson.databind.JsonNode;
import static org.junit.jupiter.api.Assertions.*;

class AdjustmentTest extends OrderingFixture {
    String line(String order,int quantity) throws Exception {
        return send(waiter,order+"/batches",Map.of("version",0,"items",List.of(line(coffee,"6.00",quantity))),201)
                .get("itemIds").get(0).asString();
    }
    String cancel(String item) { return ROOT+"/items/"+item+"/cancellations"; }
    Map<String,Object> request(String order,int version,int itemVersion,int quantity) {
        return new HashMap<>(Map.of("orderId",id(order),"orderVersion",version,"itemVersion",itemVersion,
                "reason","Erro de digitação","quantity",quantity,"deliveredException",false));
    }
    Map<String,Object> decision(String order,String item,int version,int itemVersion,boolean approve) {
        var d=new HashMap<String,Object>(Map.of("orderId",id(order),"itemId",item,"orderVersion",version,
                "itemVersion",itemVersion,"version",0,"decision",approve?"APPROVE":"REJECT"));
        if (!approve) d.put("decisionReason","Manter");
        return d;
    }
    String path(JsonNode result) {
        return "/cancellations/"+result.get("request").get("requestId").asString()+"/decision";
    }
    Map<String,Object> move(String from,String to,String label,String next,int v) {
        return Map.of("version",v,"fromTableId",from,"toTableId",to,"expectedFromLabel",label,"expectedToLabel",next);
    }
    String destination() throws Exception { return add(TABLE,Map.of("label","12","capacity",4)); }

    private Object pizzaBatch() throws Exception {
        String product=add(PRODUCT,Map.of("categoryId",cat,"type","PIZZA","destination","KITCHEN","name","Pizza"));
        String root=PRODUCT+"/"+product;
        String size=add(root+"/sizes",Map.of("name","Grande","maxFlavors",2));
        String flavor=add(root+"/flavors",Map.of("name","Calabresa","prices",List.of(Map.of("sizeId",size,"price","50.00"))));
        String addon=add(root+"/options",Map.of("name","Bacon","kind","ADDON","prices",List.of(Map.of("sizeId",size,"price","4.00"))));
        var choice=Map.of("sizeId",size,"flavorIds",List.of(flavor),"addonIds",List.of(addon),"expectedPricingRule","HIGHEST_PRICE");
        return Map.of("version",0,"items",List.of(Map.of("productId",product,"quantity",3,"pizza",choice,
                "expectedUnitPrice","54.00","notes","Sem cebola")));
    }

    private void assertOperational(JsonNode node) {
        if (node.isObject()) {
            for (String field:node.propertyNames()) {
                assertFalse(field.matches("(?i).*(price|pricing|subtotal|total|payment|amount|balance|fee|reason|author|actor|by|byName|userId|cost|discount).*"),field);
                assertOperational(node.get(field));
            }
        } else if (node.isArray()) node.forEach(this::assertOperational);
    }

    @Test void pizzaBatchWinsTransferAndKeepsSnapshotsAfterTwoApprovals() throws Exception {
        String order=open(true),to=destination();
        var batch=pizzaBatch();
        queue("customer_order",id(order),()->send(manager,order+"/batches",batch,201),
                ()->send(waiter,order+"/transfers",move(table,to,"01","12",0),409));
        assertEquals(0,count("table_transfer"));
        var original=read(order).get("items").get(0);
        var unit=new BigDecimal(original.get("unitPrice").asString());
        assertEquals(new BigDecimal("54.00"),unit);
        String item=original.get("itemId").asString();
        for(int n=1;n<=2;n++) {
            int version=2*n-1;
            var result=send(waiter,cancel(item),request(order,version,version-1,n),201);
            var panel=read("/cancellations").get("items").get(0);
            assertEquals("PIZZA",panel.get("itemType").asString());
            assertEquals("Sem cebola",panel.get("notes").asString());
            var pizza=panel.get("pizza");
            assertEquals("Calabresa",pizza.get("flavors").get(0).get("name").asString());
            assertEquals("Bacon",pizza.get("options").get(0).get("name").asString());
            assertOperational(pizza);
            var card=read("/kitchen/items").get("items").get(0);
            assertOperational(card);
            assertEquals(pizza,card.get("pizza"));
            send(manager,path(result),decision(order,item,version+1,version,true),200);
            var detail=read(order);
            var line=detail.get("items").get(0);
            int remaining=n==1?2:0;
            assertEquals(remaining,line.get("validQuantity").asInt());
            assertEquals(original.get("pizza"),line.get("pizza"));
            assertEquals("162.00",line.get("totalPrice").asString());
            assertEquals(unit.multiply(BigDecimal.valueOf(remaining)).toPlainString(),line.get("validTotalPrice").asString());
            assertEquals(line.get("validTotalPrice"),detail.get("subtotal"));
        }
        assertEquals(0,read("/kitchen/items").get("totalElements").asInt());
    }

    @Test void decisionInvalidatesWaitingPaymentBeforeShiftCloses() throws Exception {
        String order=open(false),item=line(order,3);
        var pending=send(waiter,cancel(item),request(order,1,0,1),201);
        String register="/cash-register/shifts/"+shift;
        var totals=read(register).get("totals");
        var close=Map.of("version",0,"expectedTotals",totals,"countedAmounts",totals.get("expectedAmounts"));
        // A parcela retém SHARE no turno enquanto espera a raiz atrás da decisão.
        queue("customer_order",id(order),
                ()->send(manager,path(pending),decision(order,item,2,1,true),200),
                ()->{ assertEquals("STALE_VERSION",code(send(cashier,order+"/payments",installment(2,"PIX","18.00"),409))); return null; },
                ()->send(owner,register+"/close",close,200));
        assertEquals(0,count("payment"));
        assertEquals("12.00",read(order).get("subtotal").asString());
        assertEquals("CLOSED",read(register).get("shift").get("status").asString());
        assertEquals("SHIFT_CLOSED",code(send(cashier,order+"/payments",installment(3,"PIX","12.00"),409)));
    }

    @Test void auditAndOperationalPrivacy(CapturedOutput output) throws Exception {
        String order=open(true),to=destination();
        String item=send(waiter,order+"/batches",pizzaBatch(),201).get("itemIds").get(0).asString();
        String transferReason="move-"+UUID.randomUUID(),reason="request-"+UUID.randomUUID(),refusal="reject-"+UUID.randomUUID();
        var transfer=new HashMap<>(move(table,to,"01","12",1));
        transfer.put("reason",transferReason);
        send(owner,order+"/transfers",transfer,201);
        var body=request(order,2,0,1);
        body.put("reason",reason);
        var pending=send(waiter,cancel(item),body,201);
        assertOperational(call("GET","/kitchen/items",kitchen,null,200).get("items").get(0));
        var rejection=decision(order,item,3,1,false);
        rejection.put("decisionReason",refusal);
        send(manager,path(pending),rejection,200);
        send(kitchen,advance(item),Map.of("version",2,"productionStatus","IN_PROGRESS"),200);
        send(kitchen,advance(item),stage(3),200);
        body=request(order,4,4,1);
        body.put("reason",reason);
        pending=send(waiter,cancel(item),body,201);
        var ready=call("GET",ROOT+"/ready-items",waiter,null,200).get("items").get(0);
        assertOperational(ready);
        assertEquals(1,ready.get("pendingCancellation").get("quantity").asInt());
        send(manager,path(pending),decision(order,item,5,5,true),200);
        var rows=sql.queryForList("""
                select action,reason,changes::text as changes from audit_event where tenant_id=?
                and action in ('TABLE_TRANSFERRED','CANCELLATION_REQUESTED','CANCELLATION_REJECTED','CANCELLATION_APPROVED')
                """,a);
        var actions=rows.stream().map(r->r.get("action")).toList();
        assertEquals(5,actions.size());
        assertEquals(2,Collections.frequency(actions,"CANCELLATION_REQUESTED"));
        assertTrue(actions.containsAll(List.of("TABLE_TRANSFERRED","CANCELLATION_REJECTED","CANCELLATION_APPROVED")));
        for(var row:rows) {
            String expected=switch((String)row.get("action")) {
                case "TABLE_TRANSFERRED" -> transferReason;
                case "CANCELLATION_REQUESTED" -> reason;
                case "CANCELLATION_REJECTED" -> refusal;
                default -> null;
            };
            assertEquals(expected,row.get("reason"));
            String changes=(String)row.get("changes");
            assertFalse(changes.toLowerCase(Locale.ROOT).contains("reason"));
            for(String value:List.of(reason,refusal,transferReason)) {
                assertFalse(changes.contains(value));
                assertFalse(output.getAll().contains(value));
            }
        }
    }

    @Test void historicalLoad() throws Exception {
        String order=open(false);
        sql.execute("create extension if not exists pg_stat_statements");
        for(int n=0;n<22;n++) send(waiter,order+"/batches",Map.of("version",n,
                "items",Collections.nCopies(50,line(coffee,"6.00",1))),201);
        sql.update("""
                insert into cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
                  requested_by,requested_at,version)
                select gen_random_uuid(),tenant_id,id,1,'Erro','REQUESTED',false,?,now(),0 from order_item where tenant_id=?
                """,managerId,a);
        sql.update("""
                update cancellation_request set status='APPROVED',version=1,decided_by=?,decided_at=clock_timestamp()
                where tenant_id=? and id in (select id from cancellation_request where tenant_id=? limit 1000)
                """,managerId,a,a);
        sql.execute("analyze cancellation_request");
        sql.execute("analyze order_item");
        for(String route:List.of("/kitchen/items","/cancellations","/cancellations?bucket=HISTORY")) {
            for(int size:List.of(1,100)) {
                String url=route+(route.contains("?")?"&":"?")+"size="+size;
                sql.execute("select pg_stat_statements_reset()");
                var page=read(url);
                assertEquals(size,page.get("items").size());
                int calls=sql.queryForObject("""
                        select sum(calls) from pg_stat_statements where (query ilike 'select %' or query ilike 'with %')
                        and query not ilike '%pg_stat_statements%'
                        """,Integer.class);
                assertEquals(3,calls);
                long[] times=new long[20];
                for(int i=0;i<times.length;i++) {
                    long start=System.nanoTime();
                    read(url);
                    times[i]=(System.nanoTime()-start)/1000;
                }
                Arrays.sort(times);
                System.out.printf("CD008 %s calls=%d bytes=%d p95_us=%d%n",url,calls,json.writeValueAsBytes(page).length,times[18]);
            }
        }
        for (String query:List.of("select count(*) from order_item i "+Quantities.JOIN+
                " where i.tenant_id=? and i.production_status in ('PENDING','IN_PROGRESS') and q.valid>0",
                "select id from cancellation_request where tenant_id=? and status='REQUESTED' order by requested_at,id limit 100",
                "select id from cancellation_request where tenant_id=? and status in ('APPROVED','REJECTED') order by decided_at desc,id desc limit 100")) {
            System.out.println("CD008 plan "+query.replace('\n',' '));
            sql.queryForList("explain (analyze,buffers) "+query,String.class,a)
                    .forEach(s->System.out.println("CD008 "+s.replace(a.toString(),"<tenant>")));
        }
    }

    @Test void reference() throws Exception {
        String order=open(true),item=line(order,3),to=destination();
        var key=UUID.randomUUID();
        var transfer=move(table,to,"01","12",1);
        send(kitchen,order+"/transfers",transfer,403);
        send(other,order+"/transfers",transfer,404);
        send(waiter,order+"/transfers",move(table,table,"01","01",1),400);
        send(waiter,order+"/transfers",move(table,to,"X","12",1),409);
        var moved=send(owner,order+"/transfers",transfer,201,key);
        assertEquals("Ana",moved.get("transferredByName").asString());
        open(true);
        send(kitchen,advance(item),stage(0),200);
        var body=request(order,2,1,1);
        var result=send(waiter,cancel(item),body,201,key);
        assertEquals("CANCELLATION_PENDING",code(send(kitchen,advance(item),stage(1),409)));
        assertEquals("CANCELLATION_PENDING",code(send(manager,order+"/payments",override(2),409)));
        var card=read("/kitchen/items").get("items").get(0);
        assertEquals("12",card.get("tableLabel").asString());
        assertEquals(1,card.get("pendingCancellation").get("quantity").asInt());
        assertEquals("18.00",read(order).get("subtotal").asString());
        assertFalse(read(order).get("canReceive").asBoolean());
        var panel=read("/cancellations").get("items").get(0);
        assertEquals(result.get("request"),panel.get("request"));
        assertFalse(panel.has("pizza"));
        var approve=decision(order,item,3,2,true);
        var approved=send(manager,path(result),approve,200,key);
        assertEquals(2,approved.get("validQuantity").asInt());
        assertEquals("12.00",read(ROOT).get("items").get(0).get("subtotal").asString());
        send(kitchen,advance(item),stage(3),200);
        send(cashier,order+"/payments",installment(4,"PIX","12.00"),201);
        assertEquals(result,send(waiter,cancel(item),body,201,key));
        assertEquals(approved,send(manager,path(result),approve,200,key));
        assertEquals(moved,send(owner,order+"/transfers",transfer,201,key));
        sql.update("update user_account set active=false where id=?",ownerId);
        var detail=call("GET",order,cashier,null,200);
        assertEquals(moved,detail.get("transfers").get(0));
        assertEquals("18.00",detail.get("items").get(0).get("totalPrice").asString());
        assertEquals("12.00",detail.get("subtotal").asString());
        assertEquals(1,count("cancellation_request"));
        assertEquals(1,count("table_transfer"));
    }

    @Test void validationAndHistory() throws Exception {
        String order=open(false),item=line(order,999),path=cancel(item);
        var body=request(order,1,0,998);
        for (String role:List.of(cashier,kitchen)) send(role,path,body,403);
        for (String role:List.of(cashier,kitchen,waiter)) call("GET","/cancellations",role,null,403);
        for (String suffix:List.of("?bucket=x","?page=0&page=1","?size=101","?extra=x"))
            call("GET","/cancellations"+suffix,manager,null,400);
        send(other,path,body,404);
        send(waiter,path,body,400,new UUID(0,0));
        for (String reason:List.of(" x","x ","x\ny","x".repeat(251))) {
            var bad=new HashMap<>(body);
            bad.put("reason",reason);
            send(waiter,path,bad,400);
        }
        var result=send(owner,path,body,201);
        send(waiter,path,body,409);
        String insert="""
                insert into cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
                  requested_by,requested_at,version) values(gen_random_uuid(),?,?,?,?,'REQUESTED',false,?,now(),0)
                """;
        assertThrows(DataAccessException.class,()->sql.update(insert,a,UUID.fromString(item),1,"x",managerId));
        for (String assignment:List.of("quantity=1","reason='Novo'","requested_at=clock_timestamp()","status='APPROVED'",
                "status='REJECTED',version=1,decided_at=now(),decided_by=requested_by",
                "status='APPROVED',version=1,decided_at=requested_at-interval '1 day',decided_by=requested_by"))
            assertThrows(DataAccessException.class,()->sql.update("update cancellation_request set "+assignment+" where tenant_id=?",a));
        send(manager,path(result),decision(order,item,2,1,false),200);
        for (int n:List.of(0,1000))
            assertThrows(DataAccessException.class,()->sql.update(insert,a,UUID.fromString(item),n,"x",managerId));
        for (String reason:List.of(""," x","x ","x\ny"))
            assertThrows(DataAccessException.class,()->sql.update(insert,a,UUID.fromString(item),1,reason,managerId));
        UUID alien=account(b,"OWNER");
        assertThrows(DataAccessException.class,()->sql.update(insert,a,UUID.fromString(item),1,"x",alien));
        for (String statement:List.of("update cancellation_request set status=status","update table_transfer set reason=null",
                "delete from table_transfer","truncate table_transfer","delete from cancellation_request","truncate cancellation_request"))
            assertThrows(DataAccessException.class,()->sql.execute(statement));
        for(int n=0;n<2;n++) {
            int v=3+n*2;
            var r=send(waiter,path,request(order,v,v-1,n==0?998:1),201);
            send(manager,path(r),decision(order,item,v+1,v,true),200);
        }
        assertEquals(0,read("/kitchen/items").get("totalElements").asInt());
        assertEquals(3,read("/cancellations?bucket=HISTORY").get("totalElements").asInt());
        send(waiter,order+"/closing",rev(7),409);
        send(cashier,order+"/payments",pay(7),409);
        send(waiter,order+"/cancel",Map.of("version",7,"reason","Sem consumo"),200);
    }

    @Test void transferRaces() throws Exception {
        String order=open(true),to=destination(),path=order+"/transfers";
        var body=move(table,to,"01","12",0);
        String second=ROOT+"/"+send(owner,ROOT,Map.of("serviceType","TABLE","tableId",to),201).get("orderId").asString();
        queue("dining_table",UUID.fromString(Collections.min(List.of(table,to))),
                ()->send(owner,path,body,409),()->send(waiter,second+"/transfers",move(to,table,"12","01",0),409));
        send(owner,second+"/cancel",Map.of("version",0,"reason","Livre"),200);
        queue("dining_table",UUID.fromString(table),()->send(waiter,path,body,201),
                ()->assertTransition(send(owner,order+"/cancel",Map.of("version",0,"reason","Corrida"),409)));
        assertEquals(1,count("table_transfer"));
        assertEquals(to,read(order).get("tableId").asString());
    }

    String assertTransition(JsonNode error) {
        assertEquals("INVALID_TRANSITION",code(error));
        return code(error);
    }

    @Test void twoReservationsAndClosing() throws Exception {
        String order=open(true);
        var ids=send(waiter,order+"/batches",batch(0),201).get("itemIds");
        String first=ids.get(0).asString(),second=ids.get(1).asString();
        var r1=send(waiter,cancel(first),request(order,1,0,2),201);
        var r2=send(waiter,cancel(second),request(order,2,0,1),201);
        send(waiter,order+"/closing",rev(3),200);
        for(int v=4;v<=5;v++) {
            assertEquals("CANCELLATION_PENDING",code(send(manager,order+"/payments",override(v),409)));
            send(owner,path(v==4?r1:r2),decision(order,v==4?first:second,v,1,true),200);
        }
        assertEquals("CLOSING",read(order).get("status").asString());
        assertEquals("0.00",read(order).get("subtotal").asString());
        send(manager,order+"/cancel",Map.of("version",6,"reason","Sem consumo"),200);
        open(true);
    }

    @Test void destinationAndImmutableLabels() throws Exception {
        String order=open(true),to=destination(),from=add(TABLE,Map.of("label","11","capacity",2));
        String otherOrder=ROOT+"/"+send(manager,ROOT,Map.of("serviceType","TABLE","tableId",from),201).get("orderId").asString();
        queue("dining_table",UUID.fromString(to),
                ()->send(waiter,order+"/transfers",move(table,to,"01","12",0),201),
                ()->send(manager,otherOrder+"/transfers",move(from,to,"11","12",0),409));
        call("PUT",TABLE+"/"+to,manager,Map.of("label","13","capacity",4,"version",0),200);
        var detail=read(order);
        assertEquals("13",detail.get("tableLabel").asString());
        assertEquals("12",detail.get("transfers").get(0).get("toLabel").asString());
        call("PATCH",TABLE+"/"+table+"/status",manager,state(false,0),200);
        assertEquals("TABLE_INACTIVE",code(send(waiter,order+"/transfers",move(to,table,"13","01",1),409)));
        String counter=open(false);
        assertTransition(send(waiter,counter+"/transfers",move(from,to,"11","13",0),409));
    }

    @Test void concurrentRequestsAndOldAdvance() throws Exception {
        String order=open(false),item=line(order,3);
        var body=request(order,1,0,1);
        queue("customer_order",id(order),()->send(waiter,cancel(item),body,201),()->send(manager,cancel(item),body,409));
        var row=read("/cancellations").get("items").get(0);
        queue("order_item",UUID.fromString(item),()->send(manager,path(row),decision(order,item,2,1,false),200),
                ()->send(kitchen,advance(item),stage(0),409));
        send(kitchen,advance(item),Map.of("version",2,"productionStatus","IN_PROGRESS"),200);
        var r=send(waiter,cancel(item),request(order,3,3,1),201);
        queue("customer_order",id(order),()->send(manager,path(r),decision(order,item,4,4,true),200),
                ()->send(cashier,order+"/payments",installment(4,"PIX","12.00"),409));
        assertEquals(0,count("payment"));
    }

    @Test void transferAgainstTableWriters() throws Exception {
        String order=open(true),to=destination();
        var command=move(table,to,"01","12",0);
        queue("dining_table",UUID.fromString(to),
                ()->send(waiter,order+"/transfers",command,201),
                ()->send(manager,ROOT,Map.of("serviceType","TABLE","tableId",to),409),
                ()->call("PATCH",TABLE+"/"+to+"/status",owner,state(false,0),409),
                ()->call("PUT",TABLE+"/"+to,manager,Map.of("version",0,"label","13","capacity",4),200));
        assertEquals("13",read(order).get("tableLabel").asString());
        assertEquals(1,count("customer_order"));
    }

    @Test void transferAgainstCheckoutAndBill() throws Exception {
        String order=open(true),to=destination();
        send(waiter,order+"/batches",batch(0),201);
        queue("dining_table",UUID.fromString(table),
                ()->send(waiter,order+"/transfers",move(table,to,"01","12",1),201),
                ()->assertTransition(send(cashier,order+"/closing",rev(1),409)),
                ()->assertTransition(send(manager,order+"/payments",override(1),409)));
        assertEquals(0,count("payment"));
        assertEquals("OPEN",read(order).get("status").asString());
    }

    @Test void zeroedPreparationIsNotAnOverride() throws Exception {
        String order=open(true);
        var items=send(waiter,order+"/batches",batch(0),201).get("itemIds");
        String first=items.get(0).asString(),second=items.get(1).asString();
        var r=send(waiter,cancel(first),request(order,1,0,2),201);
        send(manager,path(r),decision(order,first,2,1,true),200);
        send(kitchen,advance(second),stage(0),200);
        send(kitchen,advance(second),stage(1),200);
        send(cashier,order+"/payments",installment(3,"PIX","18.00"),201);
        assertEquals(0,sql.queryForObject("select count(*) from audit_event where tenant_id=? and action='CLOSING_OVERRIDDEN'",Integer.class,a));
        assertEquals("CLOSED",read(order).get("status").asString());
    }

    @Test void productionRaces() throws Exception {
        for (boolean ready:List.of(false,true)) for (boolean pauseFirst:List.of(false,true)) {
            String order=open(false),item=line(order,3);
            if (ready) {
                send(kitchen,advance(item),stage(0),200);
                send(kitchen,advance(item),stage(1),200);
            }
            int version=ready?2:0;
            Callable<?> pause=()->send(waiter,cancel(item),request(order,1,version,1),
                    pauseFirst?201:ready?403:409);
            Callable<?> progress=()->ready?send(waiter,ROOT+"/items/"+item+"/deliver",rev(2),pauseFirst?409:200)
                    :send(kitchen,advance(item),stage(0),pauseFirst?409:200);
            queue("order_item",UUID.fromString(item),pauseFirst?pause:progress,pauseFirst?progress:pause);
            if (!pauseFirst&&ready) {
                var exceptional=request(order,1,3,2);
                send(manager,cancel(item),exceptional,409);
                exceptional.put("deliveredException",true);
                send(waiter,cancel(item),exceptional,403);
                var approved=send(manager,cancel(item),exceptional,201);
                assertEquals(1,approved.get("validQuantity").asInt());
                send(cashier,order+"/payments",installment(2,"PIX","6.00"),201);
                send(waiter,cancel(item),request(order,1,3,1),403);
            }
        }
    }

    @Test void paymentAndDecisionRaces() throws Exception {
        for(boolean first:List.of(false,true)) {
            String order=open(false),item=line(order,3);
            Callable<?> pause=()->send(waiter,cancel(item),request(order,1,0,1),first?201:409);
            Callable<?> payment=()->send(cashier,order+"/payments",installment(1,"PIX","1.00"),first?409:201);
            queue("customer_order",id(order),first?pause:payment,first?payment:pause);
            if (!first) {
                assertEquals("ORDER_HAS_PAYMENTS",code(send(manager,cancel(item),request(order,2,0,1),409)));
                continue;
            }
            String path="/cancellations/"+read("/cancellations").get("items").get(0).get("request").get("requestId").asString()+"/decision";
            queue("customer_order",id(order),()->send(manager,path,decision(order,item,2,1,true),200),
                    ()->send(owner,path,decision(order,item,2,1,false),409));
            assertEquals("12.00",read(order).get("subtotal").asString());
        }
    }

    @Test void intentIncludesTargetAndEveryField() throws Exception {
        String order=open(true),item=line(order,3),to=destination();
        var transfer=move(table,to,"01","12",1);
        var original=sendAndVary(order+"/transfers",transfer,201);
        assertEquals(2,original.get("orderVersion").asInt());
        var result=sendAndVary(cancel(item),request(order,2,0,1),201);
        var rejection=decision(order,item,3,1,false);
        sendAndVary(path(result),rejection,200);
        sql.update("update user_account set active=false,auth_version=auth_version+1 where id=?",managerId);
        send(manager,order+"/transfers",transfer,401,replayKeys.get(order+"/transfers"));
        send(manager,cancel(item),request(order,2,0,1),401,replayKeys.get(cancel(item)));
        send(manager,path(result),rejection,401,replayKeys.get(path(result)));
        assertEquals(1,count("table_transfer"));
        assertEquals(1,count("cancellation_request"));
    }

    private final Map<String,UUID> replayKeys=new HashMap<>();

    JsonNode sendAndVary(String path,Map<String,Object> body,int status) throws Exception {
        UUID key=UUID.randomUUID();
        replayKeys.put(path,key);
        var original=send(manager,path,body,status,key);
        var fields=new HashSet<>(body.keySet());
        if (path.endsWith("/transfers")) fields.add("reason");
        for (String field:fields) {
            var changed=new HashMap<>(body);
            if (field.equals("decision")) {
                changed.put("decision","APPROVE");
                changed.remove("decisionReason");
            } else if (field.endsWith("Id")) changed.put(field,UUID.randomUUID());
            else if (field.equals("deliveredException")) changed.put(field,true);
            else if (body.get(field) instanceof Integer value) changed.put(field,value+1);
            else changed.put(field,"Outro");
            assertEquals("IDEMPOTENCY_CONFLICT",code(send(manager,path,changed,409,key)),field);
        }
        String otherPath=path.replaceFirst("[a-f0-9-]{36}",UUID.randomUUID().toString());
        assertEquals("IDEMPOTENCY_CONFLICT",code(send(manager,otherPath,body,409,key)));
        assertEquals(original,send(manager,path,body,status,key));
        return original;
    }

    @Test void rollbackAndReplay() throws Exception {
        String order=open(true),item=line(order,1),to=destination();
        retry(order+"/transfers",move(table,to,"01","12",1),201);
        retry(cancel(item),request(order,2,0,1),201);
        var row=read("/cancellations").get("items").get(0);
        retry(path(row),decision(order,item,3,1,true),200);
        assertEquals(4,read(order).get("version").asInt());
    }

    void retry(String path,Object body,int status) throws Exception {
        var key=UUID.randomUUID();
        for (String table:List.of("audit_event","idempotency_record")) {
            int events=count("audit_event"),keys=count("idempotency_record");
            String check=table.equals("audit_event")?"false":"response_status is null";
            sql.execute("alter table "+table+" add constraint fail_write check ("+check+") not valid");
            try { send(manager,path,body,503,key); }
            finally { sql.execute("alter table "+table+" drop constraint fail_write"); }
            assertEquals(events,count("audit_event"));
            assertEquals(keys,count("idempotency_record"));
        }
        queue("user_account",managerId,()->send(manager,path,body,status,key),()->send(manager,path,body,status,key));
        send(manager,path,body,status,key);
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
        Flyway.configure().dataSource(dataSource).schemas("legacy").target("6").load().migrate();
        var v6=sql.queryForList("select version,checksum from legacy.flyway_schema_history where version is not null order by version");
        sql.update("""
                insert into legacy.cash_register_shift(id,tenant_id,opened_by,opened_at,operational_date,opening_float)
                select gen_random_uuid(),tenant_id,id,now(),current_date,0 from legacy.user_account
                """);
        assertEquals(1,upgrade.migrate().migrationsExecuted);
        upgrade.validate();
        assertEquals(v6,sql.queryForList("select version,checksum from legacy.flyway_schema_history where version<'7' order by version"));
        assertEquals(2,count("legacy.cash_register_shift"));
        assertEquals(0,count("legacy.table_transfer"));
        assertEquals(0,count("legacy.cancellation_request"));
        assertEquals(checksums,sql.queryForList("select version,checksum from legacy.flyway_schema_history where version not in ('5','6','7') order by version"));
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

## comanda-digital-backend/src/test/java/br/com/comanda/identity/ApiFixture.java

~~~~~~java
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
        r.add("APP_ORIGIN", () -> "http://localhost:3100");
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
                    .addFilterBefore(new Security.Bearer(tokens,mapper,"http://localhost:3100"),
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
            if (type.startsWith("TABLE_") && !type.equals("TABLE_TRANSFERRED")) fields.add("tableId");
            else if (!type.startsWith("SHIFT_") && !type.equals("CHECKOUT_SETTINGS_CHANGED")
                    && !type.equals("QUEUE_LABEL_CHANGED")) fields.add("orderId");
            if (type.startsWith("ITEM_") || type.startsWith("CANCELLATION_")) fields.addAll(Set.of("itemId","destination"));
            if (type.equals("ORDER_BATCH_SENT")) {
                fields.addAll(Set.of("items","batchId"));
                for (var line:change.get("items")) assertEquals(Set.of("itemId","destination"),line.propertyNames());
            }
            assertEquals(fields,change.propertyNames());
        }
    }

    @Test void cancellationCommitBarrier() throws Exception {
        String order=open(true),to=add(TABLE,Map.of("label","12","capacity",4));
        var item=send(waiter,order+"/batches",Map.of("version",0,"items",List.of(line(coffee,"6.00",1))),201)
                .get("itemIds").get(0).asString();
        var s=openStream(waiter);
        var c=openStream(cashier);
        var k=openStream(kitchen);
        var g=openStream(manager);
        var foreign=openStream(other);
        var key=UUID.randomUUID();
        var request=Map.of("orderId",id(order),"orderVersion",2,"itemVersion",0,"quantity",1,
                "reason","Interno","deliveredException",false);
        String path=ROOT+"/items/"+item+"/cancellations";
        send(waiter,order+"/transfers",Map.of("version",1,"fromTableId",table,"toTableId",to,
                "expectedFromLabel","01","expectedToLabel","12"),201);
        expect(k,"QUEUE_LABEL_CHANGED");
        for(var reader:List.of(g,s,c)) expect(reader,"TABLE_TRANSFERRED");
        expect(g,"QUEUE_LABEL_CHANGED");
        for(boolean rollback:List.of(true,false)) tx.executeWithoutResult(state->{
            try {
                send(waiter,path,request,201,key);
                for(var reader:List.of(s,c,k,g,foreign)) assertFalse(reader.ready());
                if(rollback) state.setRollbackOnly();
            } catch(Exception ex) { throw new AssertionError(ex); }
        });
        var result=send(waiter,path,request,201,key);
        send(manager,"/cancellations/"+result.get("request").get("requestId").asString()+"/decision",
                Map.of("orderId",id(order),"itemId",item,"orderVersion",3,"itemVersion",1,"version",0,
                        "decision","REJECT","decisionReason","Manter"),200);
        var next=send(waiter,path,Map.of("orderId",id(order),"orderVersion",4,"itemVersion",2,"quantity",1,
                "reason","Duplicado","deliveredException",false),201);
        send(manager,"/cancellations/"+next.get("request").get("requestId").asString()+"/decision",
                Map.of("orderId",id(order),"itemId",item,"orderVersion",5,"itemVersion",3,"version",0,"decision","APPROVE"),200);
        for(var reader:List.of(g,s,c,k)) expect(reader,"CANCELLATION_REQUESTED","CANCELLATION_REJECTED",
                "CANCELLATION_REQUESTED","CANCELLATION_APPROVED");
        assertEquals(0,read(order).get("items").get(0).get("validQuantity").asInt());
        send(waiter,order+"/transfers",Map.of("version",6,"fromTableId",to,"toTableId",table,
                "expectedFromLabel","12","expectedToLabel","01"),201);
        // O lote seguinte delimita a janela de observação em todos os canais.
        send(waiter,order+"/batches",batch(7),201);
        expect(k,"ORDER_BATCH_SENT");
        for(var reader:List.of(g,s,c)) expect(reader,"TABLE_TRANSFERRED","ORDER_BATCH_SENT");
        assertFalse(foreign.ready());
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
        var item=sql.queryForObject("select id from order_item where tenant_id=? limit 1",UUID.class,a);
        var result2=send(owner,ROOT+"/items/"+item+"/cancellations",Map.of("orderId",id(order),
                "orderVersion",0,"itemVersion",0,"quantity",999,"reason","Erro","deliveredException",false),201);
        send(manager,"/cancellations/"+result2.get("request").get("requestId").asString()+"/decision",
                Map.of("orderId",id(order),"itemId",item,"orderVersion",1,"itemVersion",1,"version",0,"decision","APPROVE"),200);
        var next=send(owner,order+"/batches",Map.of("version",2,"items",List.of(line(coffee,"999999999999.99",999))),201);
        assertEquals("999998999999990000.01",next.get("subtotal").asString());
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

## comanda-digital-backend/src/test/java/br/com/comanda/identity/PizzaTest.java

~~~~~~java
package br.com.comanda.identity;

import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.dao.DataAccessException;
import static org.junit.jupiter.api.Assertions.*;

class PizzaTest extends OrderingFixture {
    String pizza,root,size,first,second,crust,extra,menu;
    Object price(String price) { return Map.of("sizeId",size,"price",price); }
    Object flavor(String name,Object... prices) { return Map.of("name",name,"prices",List.of(prices)); }
    @BeforeEach void catalog() throws Exception {
        pizza=add(PRODUCT,Map.of("categoryId",cat,"type","PIZZA","destination","KITCHEN","name","Pizza"));
        root=PRODUCT+"/"+pizza;
        size=add(root+"/sizes",Map.of("name","Grande","maxFlavors",4));
        first=add(root+"/flavors",flavor("Calabresa",price("50.00")));
        second=add(root+"/flavors",flavor("Portuguesa",price("60.00")));
        crust=add(root+"/options",Map.of("name","Catupiry","kind","CRUST","prices",List.of(price("8.00"))));
        extra=add(root+"/options",Map.of("name","Bacon","kind","ADDON","prices",List.of(price("4.00"))));
        menu="/orders/pizzas?ids="+pizza;
    }
    Object mixed(String rule,String unit) {
        var choice=Map.of("sizeId",size,"flavorIds",List.of(first,second),"crustId",crust,
                "addonIds",List.of(extra),"expectedPricingRule",rule);
        return Map.of("version",0,"items",List.of(line(coffee,"6.00",2),
                Map.of("productId",pizza,"quantity",2,"pizza",choice,"expectedUnitPrice",unit,"notes","Sem cebola")));
    }
    @Test void populatedV6() throws Exception {
        var order=open(true);
        send(waiter,order+"/batches",mixed("HIGHEST_PRICE","72.00"),201);
        org.flywaydb.core.Flyway.configure().dataSource(dataSource).schemas("pizza6").target("6").load().migrate();
        sql.update("insert into pizza6.tenant select * from public.tenant where id=?",a);
        for(String name:List.of("tenant_settings","user_account","dining_table","category","product","product_variant",
                "pizza_size","pizza_flavor","pizza_flavor_price","addon_option","pizza_option_price","customer_order",
                "order_batch","order_item","order_item_flavor","order_item_addon","cash_register_shift","idempotency_record"))
            sql.update("insert into pizza6."+name+" select * from public."+name+" where tenant_id=?",a);
        String snapshot="""
                select (select jsonb_agg(to_jsonb(i) order by id) from pizza6.order_item i) lines,
                (select jsonb_agg(to_jsonb(r) order by id) from pizza6.idempotency_record r) replay,
                (select sum(unit_price_snapshot*quantity) from pizza6.order_item) subtotal,
                (select count(*) from pizza6.cash_register_shift) shifts
                """;
        var before=sql.queryForMap(snapshot);
        var migration=org.flywaydb.core.Flyway.configure().dataSource(dataSource).schemas("pizza6").load();
        assertEquals(1,migration.migrate().migrationsExecuted);
        migration.validate();
        assertEquals(before,sql.queryForMap(snapshot));
        assertEquals("156.00",before.get("subtotal").toString());
    }

    @Test void transferVersusPizza() throws Exception {
        String order=open(true),to=add(TABLE,Map.of("label","12","capacity",4));
        queue("customer_order",id(order),
                ()->send(waiter,order+"/transfers",Map.of("version",0,"fromTableId",table,"toTableId",to,
                        "expectedFromLabel","01","expectedToLabel","12"),201),
                ()->send(manager,order+"/batches",mixed("HIGHEST_PRICE","72.00"),409));
        assertEquals(0,count("order_batch"));
    }

    @Test void cancellationComposition() throws Exception {
        var order=open(false);
        send(waiter,order+"/batches",mixed("HIGHEST_PRICE","72.00"),201);
        var item=read("/kitchen/items?destination=KITCHEN").get("items").get(0);
        var itemId=item.get("itemId").asString();
        var result=send(waiter,ROOT+"/items/"+itemId+"/cancellations",Map.of("orderId",id(order),
                "orderVersion",1,"itemVersion",0,"quantity",1,"deliveredException",false,"reason","Duplicado"),201);
        var row=read("/cancellations").get("items").get(0);
        assertEquals(item.get("pizza"),row.get("pizza"));
        assertEquals("Sem cebola",row.get("notes").asString());
        assertFalse(row.toString().toLowerCase().contains("price"));
        send(manager,"/cancellations/"+result.get("request").get("requestId").asString()+"/decision",
                Map.of("orderId",id(order),"itemId",itemId,"orderVersion",2,"itemVersion",1,"version",0,"decision","APPROVE"),200);
        assertEquals("84.00",read(order).get("subtotal").asString());
    }

    record OldLine(UUID productId,Integer quantity,String expectedUnitPrice,String notes) {}
    record OldBatch(Long version,List<OldLine> items) {}
    record OldPayload(String operation,UUID target,Object body) {}

    @Test void legacyReplay() throws Exception {
        var order=open(false);
        var target=id(order);
        for (String note:Arrays.asList(null,"Sem açúcar")) {
            var key=UUID.randomUUID();
            var old=new OldPayload("SEND_BATCH",target,new OldBatch(0L,List.of(new OldLine(UUID.fromString(coffee),1,"6.00",note))));
            var hash=java.security.MessageDigest.getInstance("SHA-256").digest(json.writeValueAsBytes(old));
            var response=Map.of("orderId",target.toString(),"subtotal","6.00","version",1);
            sql.update("""
                    insert into idempotency_record(id,tenant_id,actor_id,operation,idempotency_key,request_hash,response_status,response_body)
                    values(gen_random_uuid(),?,?,'SEND_BATCH',?,?,201,?::jsonb)
                    """,a,waiterId,key,hash,json.writeValueAsString(response));
            var item=new HashMap<String,Object>(Map.of("productId",coffee,"quantity",1,"expectedUnitPrice","6.00"));
            if (note!=null) item.put("notes",note);
            assertEquals(json.readTree(json.writeValueAsString(response)),send(waiter,order+"/batches",
                    Map.of("version",0,"items",List.of(item)),201,key));
        }
        assertEquals(0,count("order_batch"));
    }

    @Test void mixedAndFrozen() throws Exception {
        var order=open(true);
        var body=mixed("HIGHEST_PRICE","72.00");
        var key=UUID.randomUUID();
        var result=send(waiter,order+"/batches",body,201,key);
        assertEquals("156.00",result.get("subtotal").asString());
        call("PUT",SETTINGS,owner,settings("0.00","05:00",0),200);
        assertEquals(result,send(waiter,order+"/batches",body,201,key));
        assertEquals("IDEMPOTENCY_CONFLICT",code(send(waiter,order+"/batches",mixed("AVERAGE_PRICE","67.00"),409,key)));
        var next=open(false);
        assertEquals("PRICE_CHANGED",code(send(waiter,next+"/batches",body,409)));
        assertEquals("146.00",send(waiter,next+"/batches",mixed("AVERAGE_PRICE","67.00"),201).get("subtotal").asString());
        call("PATCH",root+"/flavors/"+first+"/status",manager,state(false,0),200);
        var detail=read(order).toString();
        assertTrue(detail.contains("Calabresa")&&detail.contains("144.00")&&detail.contains("HIGHEST_PRICE"));
        var cards=call("GET","/kitchen/items",kitchen,null,200).toString();
        assertTrue(cards.contains("Bacon")&&!cards.toLowerCase().contains("price")&&!cards.contains("pricingRule"));
        var item=result.get("itemIds").get(1).asString();
        send(kitchen,advance(item),stage(0),200);
        send(kitchen,advance(item),stage(1),200);
        assertTrue(read("/orders/ready-items").toString().contains("Calabresa"));
        send(waiter,"/orders/items/"+item+"/deliver",rev(2),200);
        for (String statement:List.of("update order_item set flavor_count=1","update order_item set size_name_snapshot='A'",
                "delete from order_item_flavor","update order_item_addon set position=2","truncate order_item_addon",
                "update product set type='SIMPLE' where id='"+pizza+"'"))
            assertThrows(DataAccessException.class,()->sql.execute(statement));
    }
    @Test void partialAndIsolation() throws Exception {
        assertEquals(2,read(menu).get("items").get(0).get("flavors").size());
        assertEquals(0,call("GET",menu,other,null,200).get("items").size());
        call("GET",menu+"&size=1",waiter,null,400);
        call("GET","/orders/pizzas",waiter,null,400);
        call("GET",menu,cashier,null,403);
        call("GET",root+"/options",waiter,null,403);
        call("GET",root+"/options",other,null,404);
        String path=root+"/flavors/"+first;
        var edit=new HashMap<String,Object>(Map.of("name","Calabresa","version",0));
        edit.put("prices",List.of(Map.of("sizeId",UUID.randomUUID(),"unavailable",true)));
        call("PUT",path,owner,edit,404);
        edit.put("prices",List.of(Map.of("sizeId",size,"unavailable",true)));
        call("PUT",path,owner,edit,200);
        edit.put("version",1);
        int events=count("audit_event");
        assertEquals(1,call("PUT",path,manager,edit,200).get("version").asInt());
        assertEquals(events,count("audit_event"));
        edit.put("prices",List.of(price("50.00")));
        assertEquals(2,call("PUT",path,manager,edit,200).get("version").asInt());
        assertEquals(events+1,count("audit_event"));
        call("PUT",path,owner,edit,409);
        call("POST",root+"/flavors",owner,flavor("calabresa"),409);
        call("POST",root+"/flavors",owner,flavor("Zero",price("0.00")),400);
        call("POST",root+"/options",owner,Map.of("kind","ADDON","name","Molho","prices",List.of(price("0.00"))),201);
        var order=open(false);
        var text=json.writeValueAsString(mixed("HIGHEST_PRICE","72.00"));
        for (String id:List.of(first,extra)) send(waiter,order+"/batches",text.replace(id,"1-2-3-4-5"),400);
        send(waiter,order+"/batches",text.replace(first,second),400);
        send(waiter,order+"/batches",text.replace(extra,crust),400);
        send(waiter,order+"/batches",text.replace(first,UUID.randomUUID().toString()),404);
        assertEquals(0,count("order_batch"));
    }
    @Test void rollbackAfterChildrenAndParallelReplay() throws Exception {
        String path=open(false)+"/batches";
        var body=mixed("HIGHEST_PRICE","72.00");
        UUID key=UUID.randomUUID();
        int audit=count("audit_event"),records=count("idempotency_record");
        for (String target:List.of("audit_event","idempotency_record")) {
            String condition=target.equals("audit_event")?"action<>'BATCH_SENT'":"response_status is null";
            sql.execute("alter table "+target+" add constraint reject_pizza check ("+condition+") not valid");
            try { send(waiter,path,body,503,key); }
            finally { sql.execute("alter table "+target+" drop constraint reject_pizza"); }
            for (String table:List.of("order_batch","order_item","order_item_flavor","order_item_addon")) assertEquals(0,count(table));
            assertEquals(records,count("idempotency_record"));
            assertEquals(audit,count("audit_event"));
        }
        queue("product",UUID.fromString(pizza),()->send(waiter,path,body,201,key),()->send(waiter,path,body,201,key));
        assertEquals(1,count("order_batch"));
        assertEquals(2,count("order_item_flavor"));
        assertEquals(audit+1,count("audit_event"));
        var raw=json.writeValueAsString(body);
        for (String value:List.of(first,second,size,crust,extra,"Sem cebola","72.00","HIGHEST_PRICE"))
            assertEquals("IDEMPOTENCY_CONFLICT",code(send(waiter,path,raw.replace(value,switch(value) {
                case "Sem cebola" -> "Sem sal";
                case "72.00" -> "73.00";
                case "HIGHEST_PRICE" -> "AVERAGE_PRICE";
                default -> UUID.randomUUID().toString();
            }),409,key)));
        send(waiter,path,raw.replace(first,"temp").replace(second,first).replace("temp",second),409,key);
        queue("user_account",waiterId,()->sql.update("update user_account set auth_version=auth_version+1 where id=?",waiterId),
                ()->send(waiter,path,body,401,key));
    }

    @Test void shapeAndGradeIntegrity() throws Exception {
        var product=Map.of("name","Massa","destination","BAR","categoryId",cat,"version",0);
        call("PUT",PRODUCT+"/"+coffee,manager,product,400);
        var withPrice=new HashMap<String,Object>(product);
        withPrice.put("price","1.00");
        call("PUT",root,owner,withPrice,400);
        assertFalse(call("PUT",root,owner,product,200).has("price"));
        for (int limit:List.of(0,5))
            call("POST",root+"/sizes",manager,Map.of("name","A","maxFlavors",limit),400);
        var sibling=add(PRODUCT,Map.of("name","Outra","categoryId",cat,"destination","KITCHEN","type","PIZZA"));
        var otherSize=add(PRODUCT+"/"+sibling+"/sizes",Map.of("name","Grande","maxFlavors",1));
        call("POST",root+"/flavors",owner,flavor("B",Map.of("sizeId",otherSize,"price","1.00")),404);
        call("POST",root+"/flavors",owner,"{\"name\":\"B\",\"prices\":[{\"price\":null}]}",400);
        call("POST",root+"/flavors",owner," ".repeat(16385)+"{}",413);
        for (String statement:List.of(
                "update pizza_size set tenant_id=null where id='"+size+"'",
                "update pizza_size set product_id='"+sibling+"' where id='"+size+"'",
                "update addon_option set kind='ADDON' where id='"+crust+"'",
                "update pizza_flavor_price set pizza_size_id='"+otherSize+"' where flavor_id='"+first+"'",
                "update pizza_flavor_price set price=0 where flavor_id='"+first+"'",
                "insert into product_variant(id,tenant_id,product_id,price) values(gen_random_uuid(),'"+a+"','"+pizza+"',1)"))
            assertThrows(DataAccessException.class,()->sql.execute(statement));
        var order=open(false);
        var raw=json.writeValueAsString(mixed("HIGHEST_PRICE","72.00"));
        send(waiter,order+"/batches",raw.replace(size,otherSize),404);
        send(waiter,order+"/batches",raw.replace(pizza,coffee),400);
        send(waiter,order+"/batches",raw.replace(crust,"temp").replace(extra,crust).replace("temp",extra),400);
        assertEquals(0,count("order_batch"));
    }

    @Test void everySnapshotIsFrozen() throws Exception {
        send(waiter,open(false)+"/batches",mixed("HIGHEST_PRICE","72.00"),201);
        for (String assignment:List.of("item_type='SIMPLE'","pizza_size_id=null","size_name_snapshot='X'",
                "pricing_rule_snapshot='AVERAGE_PRICE'","base_price_snapshot=59,addons_price_snapshot=13",
                "flavor_count=3","option_count=3","product_name_snapshot='X'","notes=null","destination_snapshot='BAR'",
                "unit_price_snapshot=70,total_price_snapshot=140,addons_price_snapshot=10")) {
            assertThrows(DataAccessException.class,()->sql.update("update order_item set "+assignment+
                    " where tenant_id=? and item_type='PIZZA'",a));
        }
        for (String table:List.of("order_item_flavor","order_item_addon"))
            for (String statement:List.of("truncate "+table,"delete from "+table+" where false",
                    "update "+table+" set position=2 where false"))
                assertThrows(DataAccessException.class,()->sql.execute(statement));
    }

    @Test void sameUnitDifferentRuleAndMaximum() throws Exception {
        var path=open(false)+"/batches";
        var body=json.writeValueAsString(mixed("HIGHEST_PRICE","72.00")).replace("\""+first+"\",","");
        call("PUT",SETTINGS,owner,settings("0.00","05:00",0),200);
        assertEquals("PRICE_CHANGED",code(send(waiter,path,body,409)));
        send(waiter,path,body.replace("HIGHEST_PRICE","AVERAGE_PRICE"),201);
        var next=open(false)+"/batches";
        queue("product",UUID.fromString(pizza),()->call("PUT",root+"/sizes/"+size,manager,
                Map.of("name","Grande","maxFlavors",1,"version",0),200),
                ()->send(waiter,next,mixed("AVERAGE_PRICE","67.00"),409));
        assertEquals("PRODUCT_UNAVAILABLE",code(send(waiter,next,mixed("AVERAGE_PRICE","67.00"),409)));
    }

    private int reads() {
        return sql.queryForObject("""
                select sum(calls) from pg_stat_statements where query ilike 'select %'
                and query not like '%pg_stat_statements%'
                """,Integer.class);
    }

    @Test void dense() throws Exception {
        sql.execute("create extension if not exists pg_stat_statements");
        sql.update("""
                insert into product(tenant_id,id,category_id,name,type,destination)
                select ?,gen_random_uuid(),?,'Pizza '||n,'PIZZA','KITCHEN' from generate_series(1,50) n
                """,a,UUID.fromString(cat));
        for (String part:List.of("pizza_size","pizza_flavor","addon_option")) {
            boolean sizeRoot=part.equals("pizza_size"), option=part.equals("addon_option");
            sql.update("insert into "+part+"(tenant_id,id,product_id,name"+(sizeRoot?",max_flavors":option?",kind":"")+
                    ") select tenant_id,gen_random_uuid(),id,'Nome '||n"+(sizeRoot?",4":option?",case when n=1 then 'CRUST' else 'ADDON' end":"")+
                    " from product cross join generate_series(1,"+(sizeRoot?4:option?21:100)+") n where tenant_id=? and name like 'Pizza %'",a);
            if (!sizeRoot) {
                String key=option?"option":"flavor";
                sql.update("insert into pizza_"+key+"_price(tenant_id,product_id,"+key+"_id,pizza_size_id,price) "+
                        "select s.tenant_id,s.product_id,c.id,s.id,1 from pizza_size s join "+part+
                        " c using(tenant_id,product_id) where s.tenant_id=? and s.name like 'Nome %'",a);
            }
        }
        sql.execute("analyze pizza_size; analyze pizza_flavor_price; analyze pizza_option_price");
        var ids=sql.queryForList("select id from product where tenant_id=? and name like 'Pizza %'",String.class,a);
        var items=new ArrayList<Object>();
        int previous=0;
        for (int n:List.of(1,50)) {
            sql.execute("select pg_stat_statements_reset()");
            long start=System.nanoTime();
            var result=read("/orders/pizzas?ids="+String.join(",",ids.subList(0,n)));
            int calls=reads();
            assertEquals(5,calls);
            assertEquals(n,result.get("items").size());
            System.out.printf("CD006 grid n=%d reads=%d us=%d bytes=%d heap=%d%n",n,calls,(System.nanoTime()-start)/1000,
                    json.writeValueAsBytes(result).length,Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory());
            items.clear();
            for (var product:result.get("items")) {
                var flavors=new ArrayList<String>();
                for (var flavor:product.get("flavors")) if (flavors.size()<4) flavors.add(flavor.get("flavorId").asString());
                var options=new ArrayList<String>();
                String crustId="";
                for (var option:product.get("options")) {
                    if (option.get("kind").asString().equals("CRUST")) crustId=option.get("optionId").asString();
                    else options.add(option.get("optionId").asString());
                }
                items.add(Map.of("productId",product.get("productId").asString(),"quantity",1,"expectedUnitPrice","22.00",
                        "notes","A".repeat(250),"pizza",Map.of("sizeId",product.get("sizes").get(0).get("sizeId").asString(),
                        "flavorIds",flavors,"addonIds",options,"crustId",crustId,"expectedPricingRule","HIGHEST_PRICE")));
            }
            var order=open(false);
            var body=Map.of("version",0,"items",items);
            sql.execute("select pg_stat_statements_reset()");
            start=System.nanoTime();
            var sent=send(waiter,order+"/batches",body,201);
            calls=reads();
            System.out.printf("CD006 batch n=%d reads=%d us=%d bytes=%d%n",n,calls,(System.nanoTime()-start)/1000,json.writeValueAsBytes(body).length);
            assertEquals(n*22+".00",sent.get("subtotal").asString());
            if (n==1) previous=calls;
            else assertEquals(previous,calls);
        }
        for (int n:List.of(1,100)) {
            sql.execute("select pg_stat_statements_reset()");
            var page=read(PRODUCT+"/"+ids.getFirst()+"/flavors?size="+n);
            int calls=reads();
            assertEquals(n,page.get("items").size());
            assertEquals(5,calls);
            System.out.printf("CD006 management n=%d reads=%d%n",n,calls);
        }
        for (String query:List.of("select id from pizza_flavor where tenant_id=? and product_id=? order by name,id limit 100",
                "select pizza_size_id from pizza_flavor_price where tenant_id=? and product_id=? and active"))
            sql.queryForList("explain (analyze,buffers) "+query,String.class,a,UUID.fromString(ids.getFirst()))
                    .forEach(line->System.out.println("CD006 PLAN "+line));
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings={"category","product","size","flavor","option","price","remove","max"})
    void bothWinners(String change) throws Exception {
        var path=switch(change) {
            case "category" -> CAT+"/"+cat;
            case "product" -> root;
            case "size","max" -> root+"/sizes/"+size;
            case "option" -> root+"/options/"+extra;
            default -> root+"/flavors/"+second;
        };
        boolean category=change.equals("category");
        String lock=category?"category":"product";
        UUID target=UUID.fromString(category?cat:pizza);
        var sale=mixed("HIGHEST_PRICE","72.00");
        String firstOrder=open(false), secondOrder=open(false);
        for (int pass=0;pass<2;pass++) {
            int version=pass*2;
            boolean saleFirst=pass==0;
            String order=saleFirst?firstOrder:secondOrder;
            java.util.concurrent.Callable<?> edit=()->changeCatalog(path,change,version,false);
            java.util.concurrent.Callable<?> send=()->send(waiter,order+"/batches",sale,saleFirst?201:409);
            queue(lock,target,saleFirst?send:edit,saleFirst?edit:send);
            assertEquals("156.00",read(firstOrder).get("subtotal").asString());
            assertEquals("0.00",read(secondOrder).get("subtotal").asString());
            assertEquals(1,count("order_batch"));
            changeCatalog(path,change,version+1,true);
        }
        if (change.equals("remove")) {
            changeCatalog(path,change,4,false);
            queue(lock,target,()->changeCatalog(path,change,5,true),()->send(waiter,secondOrder+"/batches",sale,201));
            assertEquals(2,count("order_batch"));
        }
    }

    private Object changeCatalog(String path,String change,int version,boolean restore) throws Exception {
        if (change.equals("max")) return call("PUT",path,manager,Map.of("name","Grande","maxFlavors",restore?4:1,"version",version),200);
        if (change.equals("price")||change.equals("remove")) {
            Object cell=!restore&&change.equals("remove")?Map.of("sizeId",size,"unavailable",true):price(restore?"60.00":"65.00");
            return call("PUT",path,manager,Map.of("name","Portuguesa","prices",List.of(cell),"version",version),200);
        }
        return call("PATCH",path+"/status",manager,state(restore,version),200);
    }

    @Test void managersAndAudit() throws Exception {
        for (String path:List.of(root,root+"/sizes/"+size,root+"/flavors/"+first,root+"/options/"+extra)) {
            var edit=new HashMap<String,Object>(Map.of("version",0,"name","Editado"));
            if (path.equals(root)) edit.putAll(Map.of("categoryId",cat,"destination","KITCHEN"));
            else if (path.contains("sizes")) edit.put("maxFlavors",2);
            else edit.put("prices",List.of(price("9.00")));
            int events=count("audit_event");
            queue("product",UUID.fromString(pizza),()->call("PUT",path,manager,edit,200),
                    ()->call("PATCH",path+"/status",owner,state(false,0),409));
            assertEquals(events+1,count("audit_event"));
            edit.put("version",1);
            call("PUT",path,manager,edit,200);
            call("PATCH",path+"/status",manager,state(true,1),409);
            assertEquals(events+1,count("audit_event"));
        }
    }

    @Test void validationBeforeParentVersionAndComponents() throws Exception {
        String foreignCategory=call("POST",CAT,other,Map.of("name","Outra loja"),201).get("id").asString();
        String foreign=call("POST",PRODUCT,other,Map.of("categoryId",foreignCategory,"type","PIZZA",
                "destination","KITCHEN","name","Outra pizza"),201).get("id").asString();
        for (String product:List.of(foreign,coffee)) {
            String path=PRODUCT+"/"+product+"/sizes";
            for (var body:List.of(Map.of("name","   ","maxFlavors",5),Map.of("name","Grande","maxFlavors",5)))
                assertEquals("VALIDATION_ERROR",code(call("POST",path,owner,body,400)));
        }
        String path=root+"/flavors/"+first;
        call("PATCH",path+"/status",owner,state(false,0),200);
        assertEquals("VALIDATION_ERROR",code(call("PUT",path,owner,Map.of("name","   ","version",0,"prices",List.of()),400)));
        var invalid=json.writeValueAsString(mixed("HIGHEST_PRICE","72.00")).replace(pizza,coffee).replace(size,UUID.randomUUID().toString());
        assertEquals("VALIDATION_ERROR",code(send(waiter,open(false)+"/batches",invalid,400)));
        assertEquals(0,count("order_batch"));
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(booleans={true,false})
    void newCellAgainstSale(boolean saleFirst) throws Exception {
        String small=add(root+"/sizes",Map.of("name","Pequena","maxFlavors",1));
        var cell=Map.of("sizeId",small,"price","35.00");
        var edit=Map.of("name","Calabresa","version",0,"prices",List.of(cell));
        var choice=Map.of("sizeId",small,"flavorIds",List.of(first),"addonIds",List.of(),"expectedPricingRule","HIGHEST_PRICE");
        var item=Map.of("productId",pizza,"quantity",1,"expectedUnitPrice","35.00","pizza",choice);
        var body=Map.of("version",0,"items",List.of(item));
        String order=open(false),path=root+"/flavors/"+first;
        UUID key=UUID.randomUUID();
        java.util.concurrent.Callable<?> insert=()->call("PUT",path,manager,edit,200);
        java.util.concurrent.Callable<?> sale=()->{
            var response=send(waiter,order+"/batches",body,saleFirst?409:201,key);
            if (saleFirst) assertEquals("PRODUCT_UNAVAILABLE",code(response));
            return response;
        };
        queue("product",UUID.fromString(pizza),saleFirst?sale:insert,saleFirst?insert:sale);
        assertEquals(saleFirst?0:1,count("order_batch"));
        assertEquals(2,read(path).get("prices").size());
        assertEquals("35.00",send(waiter,order+"/batches",body,201,key).get("subtotal").asString());
        assertEquals(1,count("order_item_flavor"));
        assertTrue(read(order).toString().contains("Pequena"));
    }

    @Test void ruleChangeBetweenSalesOnDifferentOrders() throws Exception {
        String before=open(false),after=open(false);
        var old=mixed("HIGHEST_PRICE","72.00");
        queue("tenant_settings",a,
                ()->send(waiter,before+"/batches",old,201),
                ()->call("PUT",SETTINGS,owner,settings("0.00","05:00",0),200),
                ()->assertPriceChanged(after,old));
        assertEquals("0.00",read(after).get("subtotal").asString());
        send(waiter,after+"/batches",mixed("AVERAGE_PRICE","67.00"),201);
        var frozen=read(before);
        assertEquals("156.00",frozen.get("subtotal").asString());
        assertTrue(frozen.toString().contains("HIGHEST_PRICE"));
        var current=read(after);
        assertEquals("146.00",current.get("subtotal").asString());
        assertTrue(current.toString().contains("AVERAGE_PRICE"));
        assertEquals(2,count("order_batch"));
    }

    private String assertPriceChanged(String order,Object body) throws Exception {
        String error=code(send(waiter,order+"/batches",body,409));
        assertEquals("PRICE_CHANGED",error);
        return error;
    }

    @Test void writers() throws Exception {
        var order=open(false);
        queue("tenant_settings",a,()->call("PUT",SETTINGS,owner,settings("0.00","05:00",0),200),
                ()->send(waiter,order+"/batches",mixed("HIGHEST_PRICE","72.00"),409));
        queue("product",UUID.fromString(pizza),()->send(waiter,order+"/batches",mixed("AVERAGE_PRICE","67.00"),201),
                ()->call("PATCH",root+"/sizes/"+size+"/status",manager,state(false,0),200));
        assertEquals(0,read(menu).get("items").size());
        queue("product",UUID.fromString(pizza),()->call("PATCH",root+"/options/"+extra+"/status",manager,state(false,0),200),
                ()->call("PATCH",root+"/options/"+extra+"/status",owner,state(false,0),409));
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
        assertTrue(count>0 && count<=(route.startsWith(ROOT_SHIFT)?5:7));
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
        assertEquals(7, sql.queryForObject("select count(*) from flyway_schema_history where success", Integer.class));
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

## comanda-digital-backend/src/test/java/br/com/comanda/ordering/AdjustmentHashTest.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.shared.Idempotency;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AdjustmentHashTest {
    private final UUID target=UUID.fromString("00000000-0000-4000-8000-000000000001");
    private final UUID other=UUID.fromString("00000000-0000-4000-8000-000000000002");
    private final Idempotency keys=new Idempotency(null,new tools.jackson.databind.ObjectMapper());

    private String hash(String operation,Object input) {
        var request=new Idempotency.Request<>(UUID.randomUUID(),input);
        return HexFormat.of().formatHex(keys.prepare(UUID.randomUUID(),UUID.randomUUID(),operation,target,request).hash());
    }

    @Test void stableCanonicalPayload() {
        assertEquals("ef06ee997ba4b60d8b69f0357efe0271f5f79c08cdafa95e5a412efafd2ff6d6",
                hash("TRANSFER_TABLE",new Adjustments.Transfer(0L,target,other,"01","12",null)));
        assertEquals("633044570fd8a4b977d1edfe8ed6f8c2f943a6b66564cacce22f190ac8c89fc5",
                hash("REQUEST_CANCELLATION",new Adjustments.Request(other,1L,0L,1,"Erro",false)));
        assertEquals("51eb025e48ec82d5606c15abe57048c871ba4eb74814064900b9f257b2b3b501",
                hash("DECIDE_CANCELLATION",new Adjustments.Decision(other,target,2L,1L,0L,"APPROVE",null)));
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

## comanda-digital-backend/src/test/java/br/com/comanda/ordering/QuantitiesTest.java

~~~~~~java
package br.com.comanda.ordering;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuantitiesTest {
    @Test void reservationsRemainBillable() {
        for (int original:new int[]{1,3,999}) {
            assertEquals(original,new Quantities(original,0,original).valid());
            assertEquals(1,new Quantities(original,original-1,1).valid());
            assertEquals(0,new Quantities(original,original,0).valid());
            assertThrows(IllegalStateException.class,()->new Quantities(original,original,1));
            assertThrows(IllegalStateException.class,()->new Quantities(original,original+1,0));
        }
    }
}

~~~~~~

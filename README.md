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

### Frontend em contêiner no Railway

No mesmo projeto e ambiente, separar frontend Next.js com BFF, API Spring única, PostgreSQL 17 privado e cron de backup. Cada serviço usa apenas suas variáveis. A configuração é local e não autoriza publicação.

- Frontend com raiz `/comanda-digital-frontend`, arquivo de configuração `/comanda-digital-frontend/railway.toml` e Dockerfile dessa pasta. O build da imagem ativa NEXT_STANDALONE=1. O build npm comum mantém next start para Playwright. O processo Node escuta em :: na PORT injetada ou 3100. A sonda GET /login sem cookie deve responder 200 mesmo sem API.
- Configurar APP_ORIGIN=https://loja.example.test no Next e no Spring. No Next definir API_URL=http://api.railway.internal:8180 para REST e PUBLIC_API_URL=https://api.example.test para SSE. Substituir exemplos pelos DNS e porta efetivos. Usar origens sem caminho, credenciais ou barra final. HTTP apenas no trecho privado BFF → API dentro da [rede do Railway](https://docs.railway.com/networking/private-networking). O navegador usa HTTPS para ambos os serviços. Nunca injetar JWT_SECRET, ADMIN, credenciais de banco ou de backup no Next.
- API com raiz /comanda-digital-backend e porta interna correspondente a API_URL. Cron com raiz do repositório e configuração própria. O banco não precisa de domínio público.
- Na raiz, executar `node scripts/probe-web.mjs` com Docker. Usa base e API descartáveis, porta 3232 interna com publicação em loopback, login real pelo BFF e emissão de ticket. O teste não abre uma conexão com o endereço público de exemplo. A entrega dos frames e o TLS de borda continuam em S02 e S07.

### Backup operacional

O [serviço de backup Railway + R2](ops/backup/README.md) está preparado para uma execução por hora, 24/7, sem detector de atividade. Ainda sem deploy. Para testar localmente o ciclo de cifragem, armazenamento S3 simulado, recuperação e restauração em PG17 isolado, execute `node scripts/dr.mjs --local-s3`. O ensaio não exige credenciais de nuvem.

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

A CI [CD-005](https://github.com/kaiqueGeraldo/comanda-digital/actions/workflows/ci.yml) repete as verificações em ubuntu-latest com Java 21 e Node.js 24. Antes do piloto, seguir o [checklist do CD-005](docs/slices/CD-005.md). Permanecem pendentes a validação da borda do Railway, RSS e heap sob carga de produção, queda silenciosa em rede móvel e a homologação em dispositivos reais. As amostras locais não definem SLA.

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

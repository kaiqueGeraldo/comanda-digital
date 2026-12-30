# CD-009 — Medições locais de 30/12/2026

## Método e limites

PostgreSQL 17.11 em Testcontainers sobre Docker Desktop, Java 21, Spring Boot 4 e MockMvc. Em `comanda-digital-backend`, executar `.\mvnw.cmd test "-Dtest=ReportingLoadTest" "-Dreports.load=true"`. O teste separado de volume grava os planos em `target/report-plans-final.log`. Um novo clean remove o arquivo. O teste intercepta as consultas parametrizadas reais de reporting e executa EXPLAIN (ANALYZE, BUFFERS) antes de cada leitura, na mesma transação. Cada instrução roda duas vezes no ensaio. Os tempos abaixo vêm só do EXPLAIN. Não representam latência HTTP, p95 ou SLA. Houve outras tarefas concorrentes na máquina.

A unidade principal tem 100.200 comandas pagas distribuídas por 600 dias desde 01/01/2025, 167 por dia. São 200.400 lotes com um item cada, 102 produtos, 100.200 aprovações parciais, 200.400 parcelas iguais, 600 turnos de 20h a 06h com suprimento após o corte e uma conferência inicial da fixture. A segunda loja tem uma comanda cancelada. A carga usa SQL sintético para exercitar cardinalidade. Os fluxos de produção, exceções e autorização são verificados separadamente. ANALYZE entre etapas evita planejar o preenchimento com tabelas recém-criadas sem estatísticas. Novo ANALYZE antes das leituras. Âncora em 10/06/2025, vazio em 10/06/2030. A contagem SQL inclui o calendário. Acrescentar uma autenticação Spring e, via BFF, o pré-check de sessão.

## Nova medição após a revisão

O clean verify levou 4 min 40 s. Dos 168 testes Java, 167 passaram nessa etapa e o ReportingLoadTest passou na execução separada. Lint, checagem de tipos, 123 testes Vitest em 15 arquivos, build do Next.js e uma jornada Playwright no Chromium (3,6 minutos) passaram.

O ranking anual de 100 produtos passou de 6.024,062 para 4.853,234 ms (19,4% de redução). A consulta da página passou de 145.900 para 2.425 blocos temporários lidos. Com OFFSET 50.000, o ranking terminou em duas consultas. O tempo caiu de 4.143,395 para 2.313,909 ms com tamanho 1 e de 4.017,002 para 2.841,610 ms com tamanho 100.

| Recorte | Rota | Tamanho | SQL | Tempos por SQL (ms) | Soma (ms) | temp read | temp written |
|---|---|---:|---:|---|---:|---:|---:|
| Dia | products | 1 | 3 | 0,035 · 4,302 · 4,988 | 9,325 | 0 | 0 |
| Dia | products | 100 | 3 | 0,035 · 4,174 · 5,441 | 9,650 | 0 | 0 |
| Mês | products | 1 | 3 | 0,040 · 106,814 · 109,142 | 215,996 | 0 | 0 |
| Mês | products | 100 | 3 | 0,035 · 105,497 · 106,340 | 211,872 | 0 | 0 |
| Ano | products | 1 | 3 | 0,054 · 1.556,468 · 2.332,588 | 3.889,110 | 1459 | 1459 |
| Ano | products | 100 | 3 | 0,039 · 1.474,367 · 3.378,828 | 4.853,234 | 2425 | 2427 |
| Vazio | products | 1 | 2 | 0,092 · 0,371 | 0,463 | 0 | 0 |
| Vazio | products | 100 | 2 | 0,116 · 0,487 | 0,603 | 0 | 0 |
| Profunda | products | 1 | 2 | 0,059 · 2.313,850 | 2.313,909 | 333 | 333 |
| Profunda | products | 100 | 2 | 0,089 · 2.841,521 | 2.841,610 | 333 | 333 |

Os tempos seguem a ordem calendário, contagem e página. As colunas de blocos somam os contadores da raiz de cada plano, sem duplicar os nós filhos. Quando o período está vazio ou o deslocamento atinge o total, a contagem encerra a consulta.

No primeiro teste com DISTINCT ON em subconsulta, a varredura de itens para os nomes já ocorria uma vez, mas o nó Unique ainda rodava 100 vezes (53.215 blocos temporários lidos). Materializar last_item limitou esse resultado a 100 linhas. No plano final do ano com tamanho 100, a CTE lines teve uma passagem para agrupar e outra para escolher os nomes, com 121.910 linhas em cada. Unique entregou 100 linhas em uma execução. A página caiu de 4.564,423 para 3.378,828 ms e leu 98,3% menos blocos temporários. A ordenação externa usou 7.728 kB e as escritas temporárias subiram de 1.459 para 2.427 blocos. O JIT da página consumiu 3.136,515 ms.

A contagem ainda depende do volume anual. Na página profunda de tamanho 100, a consulta da página que escrevia 1.458 blocos foi eliminada. A contagem, antes sem temporários, leu e escreveu 333 blocos nesta execução. A variação entre amostras impede atribuir toda a diferença de tempo à mudança de SQL.

## Ensaio inicial, antes das correções

As seções abaixo preservam a referência usada na revisão externa. Os tempos, planos e contagens de testes desta parte são anteriores ao patch.

### Interpretação

- Dia com 167 vendas estimou 166 no Index Scan de report_orders. No ano, a leitura sequencial estimou 60.898 e encontrou 60.955 raízes em uma passagem. O agrupamento das linhas preservou a cardinalidade. O sort externo usou 5.976 kB. Na consulta de vendas anual, 1.870,943 ms vieram de JIT.
- O ranking anual com size 100 somou 6.024,062 ms. A contagem repete a seleção. A consulta da página agrupou 102 produtos e limitou a 100 antes de escolher os nomes. O plano percorreu a CTE de itens 100 vezes, estimando 398 linhas por produto e retornando 1.196 em média. Houve 145.900 blocos temporários lidos e 1.459 escritos na página. O JIT consumiu 1.800,108 ms na contagem e 2.672,844 ms na página. A agregação de aprovações usou o índice por item em 121.910 loops em cada SQL. O número de chamadas da aplicação fica constante, mas o trabalho do LATERAL pode chegar a O(itens × tamanho da página). Antes de ampliar a carga, comparar em ambiente representativo planos com JIT desligado localmente e uma seleção em lote dos últimos itens restrita aos IDs já paginados. Não houve ajuste global de memória ou JIT.
- Decisões do dia usaram report_decisions na ordem da página, 164 estimadas e 100 lidas até o limite. No OFFSET 50.000 anual o índice percorreu 50.100 entradas para entregar 100. A página passou de 6,126 a 30,563 ms. Turnos e produtos têm menos de 50.000 grupos, portanto o mesmo deslocamento devolveu página vazia. Turnos e comandas sem raízes dispensaram a hidratação dos filhos.
- O resumo anual sem legado usou quatro buscas indexadas em 0,249 ms e 11 buffers compartilhados em cache. No schema pequeno migrado da V7 com os quatro grupos sem dia, a mesma forma de consulta levou 0,135 ms, com quatro buffers em cache e uma linha estimada e retornada em um loop. Os volumes distintos impedem atribuir a diferença apenas ao legado. O teste de evolução preserva checksums, snapshots, reservas e auditoria e confirma que a parcela V6 permanece em recebimentos. Uma aprovação V7 reduz a venda de 48 para 42 mesmo sem integrar decisões do período.
- No ensaio isolado de 16 disputas de edição contra quitação, encerramento vazio, decisão e exceção nas duas ordens, a fila observada via pg_blocking_pids levou 52–173 ms em preferências e 35–56 ms na unidade. Da liberação da barreira até ambas as respostas foram 43–99 ms e 50–76 ms, respectivamente. São tempos da barreira e dos comandos, sem instrumentação individual de cada lock. O teste de timeout mantém a preferência bloqueada por mais de 7 s e reutiliza a chave após rollback.
- A execução de migração na base pequena durante o ensaio levou 154 ms e a diferença entre posições WAL foi 37.800 bytes, incluindo a atividade do cluster no intervalo. Não extrapolar a janela DDL para produção. Os 100 mil fechamentos foram gerados após a V8. A duração de bloqueio exclusivo em uma cópia real ainda precisa de aferição.

| Índice da unidade de teste no schema public | Bytes |
|---|---:|
| report_orders | 9.355.264 |
| report_payments | 1.654.784 |
| report_shifts | 106.496 |
| report_movements | 49.152 |
| report_decisions | 9.330.688 |

Os índices cobram manutenção em cada escrita elegível. O total em disco depende da distribuição, da compressão de chaves repetidas e da ordem de inserção. A amostra de vendas usa balcão e Pix para volume. Os testes funcionais incluem mesa, pizza, nomes repetidos, alterações de cadastro, troco, cancelamentos, mudança de dia e turno e mais de um meio.

### Verificação funcional e visual

- Maven Wrapper com Java 21 concluiu clean verify em 3 min 31 s. Dos 168 testes descobertos, 167 passaram e o ensaio optativo de volume foi executado e aprovado separadamente. Sem falhas ou erros finais. O teste de contagem por pg_stat_statements confirmou os tetos com uma leitura adicional de autenticação. Na última execução a V8 levou 165 ms, com delta WAL de 34.464 bytes. A consulta de legado na base pequena levou 0,051 ms. As variações entre execuções não constituem uma distribuição estatística.

- No cenário de virada de ano, as parcelas de 5,00 em Pix e 8,20 aplicados em dinheiro ficaram em dias distintos. As duas unidades de 6,00 e o serviço de 1,20 ficaram no segundo dia. A conferência do primeiro dia preservou a falta de 0,20 e a sobra de 1,00. O teste injeta os instantes e dias no PostgreSQL. Em teste separado, uma abertura no futuro força o limite inferior de GREATEST e faz o encerramento cair em dia posterior à confirmação. A fronteira exata de 05h é testada na função pura.
- O teste de snapshot bloqueia a tabela de mesas na hidratação da página, observa a espera, confirma o encerramento de uma comanda de balcão em outra conexão e libera a página. A primeira resposta conserva contagem e lista vazias. A seguinte vê a comanda.
- Lint, TypeScript, 117 testes Vitest e build do Next.js aprovados. A jornada Chromium com Compose isolado passou em 4,1 minutos na segunda execução. A matriz exerceu seis perfis, as quatro seções em 360, 820 e 1280 px, ausência de requisições de eventos na página, Escape, retorno de foco, mídia de impressão e PDF pelo navegador para as duas cópias em A4 e 80 mm. A verificação de PDF mede geração e tamanho e confere o conteúdo no DOM em mídia print. Não houve inspeção de papel físico nem auditoria visual página por página do PDF.
- Aferição de contraste por luminância relativa dos tokens CSS. Branco sobre ação primária atingiu 4,83 para 1, ação selecionada sobre fundo de destaque 5,91, texto secundário sobre superfície 7,58 e aviso sobre fundo de alerta 6,37. A amostra de cores não substitui auditoria de tecnologia assistiva.

### Execuções por cenário

Cada tempo em ms é o Execution Time de uma instrução em ordem de execução. O primeiro é o contexto. Nas listas o segundo é a contagem, seguida da página e dos filhos. No resumo seguem vendas, parcelas, decisões, indicadores de legado e movimentos. Profunda usa OFFSET 50.000 e o mesmo ano. O resumo repetido não usa OFFSET.

| Recorte | Rota | Tamanho | SQL | Tempos por SQL (ms) | Soma (ms) |
|---|---|---:|---:|---|---:|
| Dia | summary | — | 6 | 0.071 · 29.535 · 0.711 · 5.057 · 0.871 · 0.288 | 36.533 |
| Dia | products | 1 | 3 | 0.066 · 15.887 · 11.651 | 27.604 |
| Dia | products | 100 | 3 | 0.07 · 18.631 · 14.62 | 33.321 |
| Dia | orders | 1 | 4 | 0.068 · 0.695 · 0.152 · 0.593 | 1.508 |
| Dia | orders | 100 | 4 | 0.052 · 0.433 · 0.951 · 12.98 | 14.416 |
| Dia | shifts | 1 | 6 | 0.087 · 0.292 · 0.359 · 0.558 · 0.694 · 0.115 | 2.105 |
| Dia | shifts | 100 | 6 | 0.081 · 0.222 · 0.436 · 0.683 · 0.191 · 0.174 | 1.787 |
| Dia | cancellations | 1 | 3 | 0.108 · 0.803 · 1.036 | 1.947 |
| Dia | cancellations | 100 | 3 | 0.113 · 0.707 · 9.306 | 10.126 |
| Mês | summary | — | 6 | 0.095 · 617.654 · 19.085 · 105.698 · 0.362 · 0.293 | 743.187 |
| Mês | products | 1 | 3 | 0.072 · 213.839 · 231.889 | 445.800 |
| Mês | products | 100 | 3 | 0.068 · 248.216 · 445.076 | 693.360 |
| Mês | orders | 1 | 4 | 0.089 · 3.814 · 0.428 · 0.868 | 5.199 |
| Mês | orders | 100 | 4 | 0.091 · 3.742 · 0.771 · 10.043 | 14.647 |
| Mês | shifts | 1 | 6 | 0.072 · 0.418 · 0.46 · 0.538 · 0.234 · 0.162 | 1.884 |
| Mês | shifts | 100 | 6 | 0.078 · 0.332 · 1.029 · 18.901 · 0.447 · 0.518 | 21.305 |
| Mês | cancellations | 1 | 3 | 0.073 · 4.114 · 1.458 | 5.645 |
| Mês | cancellations | 100 | 3 | 0.112 · 4.601 · 14.815 | 19.528 |
| Ano | summary | — | 6 | 0.134 · 4651.531 · 107.305 · 388.551 · 0.249 · 0.318 | 5148.088 |
| Ano | products | 1 | 3 | 0.133 · 2298.228 · 2708.256 | 5006.617 |
| Ano | products | 100 | 3 | 0.171 · 1459.468 · 4564.423 | 6024.062 |
| Ano | orders | 1 | 4 | 0.065 · 46.671 · 0.301 · 0.969 | 48.006 |
| Ano | orders | 100 | 4 | 0.044 · 42.357 · 0.718 · 10.679 | 53.798 |
| Ano | shifts | 1 | 6 | 0.059 · 0.599 · 0.461 · 0.276 · 0.148 · 0.209 | 1.752 |
| Ano | shifts | 100 | 6 | 0.064 · 0.198 · 0.481 · 24.441 · 0.451 · 0.702 | 26.337 |
| Ano | cancellations | 1 | 3 | 0.044 · 37.143 · 0.543 | 37.730 |
| Ano | cancellations | 100 | 3 | 0.049 · 43.326 · 6.126 | 49.501 |
| Vazio | summary | — | 6 | 0.044 · 0.271 · 0.103 · 0.182 · 0.268 · 0.13 | 0.998 |
| Vazio | products | 1 | 3 | 0.046 · 0.192 · 0.332 | 0.570 |
| Vazio | products | 100 | 3 | 0.055 · 0.174 · 0.27 | 0.499 |
| Vazio | orders | 1 | 3 | 0.044 · 0.114 · 0.1 | 0.258 |
| Vazio | orders | 100 | 3 | 0.044 · 0.114 · 0.104 | 0.262 |
| Vazio | shifts | 1 | 3 | 0.041 · 0.16 · 0.078 | 0.279 |
| Vazio | shifts | 100 | 3 | 0.038 · 0.2 · 0.078 | 0.316 |
| Vazio | cancellations | 1 | 3 | 0.047 · 0.185 · 0.265 | 0.497 |
| Vazio | cancellations | 100 | 3 | 0.063 · 0.183 · 0.302 | 0.548 |
| Profunda | summary | — | 6 | 0.051 · 2634.087 · 80.927 · 295.866 · 0.24 · 0.187 | 3011.358 |
| Profunda | products | 1 | 3 | 0.041 · 1468.721 · 2674.633 | 4143.395 |
| Profunda | products | 100 | 3 | 0.044 · 1430.076 · 2586.882 | 4017.002 |
| Profunda | orders | 1 | 4 | 0.048 · 28.163 · 25.91 · 0.355 | 54.476 |
| Profunda | orders | 100 | 4 | 0.038 · 28.059 · 26.438 · 3.16 | 57.695 |
| Profunda | shifts | 1 | 3 | 0.041 · 0.296 · 0.347 | 0.684 |
| Profunda | shifts | 100 | 3 | 0.032 · 0.114 · 0.328 | 0.474 |
| Profunda | cancellations | 1 | 3 | 0.032 · 29.873 · 28.38 | 58.285 |
| Profunda | cancellations | 100 | 3 | 0.048 · 27.268 · 30.563 | 57.879 |

### Planos selecionados

Amostras com tamanho 100 ou resumo. Linhas estimadas e reais e loops são do nó raiz. Buffers incluem filhos. Disk soma os tamanhos de sorts externos informados pelo plano, em kB, sem incluir arquivos temporários de hash ou de CTE.

| Recorte | Rota e posição SQL | Estimadas | Reais | Loops | Buffers | Disk |
|---|---|---:|---:|---:|---|---:|
| Dia | summary 2 | 1 | 1 | 1 | hit=2073 read=1439 written=961 | 0 |
| Dia | summary 3 | 1 | 1 | 1 | hit=9 | 0 |
| Dia | summary 4 | 1 | 1 | 1 | hit=681 read=159 written=72 | 0 |
| Dia | summary 5 | 1 | 1 | 1 | hit=9 read=2 written=2 | 0 |
| Dia | summary 6 | 1 | 1 | 1 | hit=1 read=2 written=2 | 0 |
| Dia | products 2 | 1 | 1 | 1 | hit=3512 | 0 |
| Dia | products 3 | 1 | 17 | 1 | hit=3600 read=15 | 0 |
| Dia | orders 2 | 1 | 1 | 1 | hit=172 | 0 |
| Dia | orders 3 | 100 | 100 | 1 | hit=106 | 0 |
| Dia | orders 4 | 200 | 100 | 1 | hit=2367 | 0 |
| Dia | shifts 2 | 1 | 1 | 1 | hit=3 | 0 |
| Dia | shifts 3 | 1 | 1 | 1 | hit=6 | 0 |
| Dia | shifts 4 | 1 | 1 | 1 | hit=10 | 0 |
| Dia | shifts 5 | 1 | 1 | 1 | hit=3 | 0 |
| Dia | shifts 6 | 4 | 4 | 1 | hit=3 | 0 |
| Dia | cancellations 2 | 1 | 1 | 1 | hit=172 | 0 |
| Dia | cancellations 3 | 39 | 100 | 1 | hit=1121 read=188 | 0 |
| Mês | summary 2 | 1 | 1 | 1 | hit=72825 read=5129 written=3785 | 0 |
| Mês | summary 3 | 1 | 1 | 1 | hit=9 read=187 | 0 |
| Mês | summary 4 | 1 | 1 | 1 | hit=939 read=4161 written=94 | 0 |
| Mês | summary 5 | 1 | 1 | 1 | hit=11 | 0 |
| Mês | summary 6 | 1 | 1 | 1 | hit=3 read=1 | 0 |
| Mês | products 2 | 1 | 1 | 1 | hit=78010 | 0 |
| Mês | products 3 | 1 | 100 | 1 | hit=78541 read=63 | 0 |
| Mês | orders 2 | 1 | 1 | 1 | hit=329 | 0 |
| Mês | orders 3 | 100 | 100 | 1 | hit=106 | 0 |
| Mês | orders 4 | 200 | 100 | 1 | hit=2279 read=85 | 0 |
| Mês | shifts 2 | 1 | 1 | 1 | hit=5 | 0 |
| Mês | shifts 3 | 19 | 30 | 1 | hit=8 | 0 |
| Mês | shifts 4 | 600 | 30 | 1 | hit=255 read=13 | 0 |
| Mês | shifts 5 | 30 | 30 | 1 | hit=4 read=6 | 0 |
| Mês | shifts 6 | 120 | 120 | 1 | hit=31 | 0 |
| Mês | cancellations 2 | 1 | 1 | 1 | hit=329 | 0 |
| Mês | cancellations 3 | 39 | 100 | 1 | hit=1067 read=242 | 0 |
| Ano | summary 2 | 1 | 1 | 1 | hit=429387 read=6566 written=1113, temp read=3854 written=3856 | 5976 |
| Ano | summary 3 | 1 | 1 | 1 | hit=564 read=3096 written=1253 | 0 |
| Ano | summary 4 | 1 | 1 | 1 | hit=2081 read=4712 written=529, temp read=359 written=360 | 2872 |
| Ano | summary 5 | 1 | 1 | 1 | hit=11 | 0 |
| Ano | summary 6 | 1 | 1 | 1 | hit=10 | 0 |
| Ano | products 2 | 1 | 1 | 1 | hit=432414 read=3671 | 0 |
| Ano | products 3 | 1 | 100 | 1 | hit=433099 read=3573, temp read=145900 written=1459 | 0 |
| Ano | orders 2 | 1 | 1 | 1 | hit=2132 | 0 |
| Ano | orders 3 | 100 | 100 | 1 | hit=105 read=1 | 0 |
| Ano | orders 4 | 200 | 100 | 1 | hit=2095 read=270 | 0 |
| Ano | shifts 2 | 1 | 1 | 1 | hit=20 | 0 |
| Ano | shifts 3 | 62 | 100 | 1 | hit=16 read=2 | 0 |
| Ano | shifts 4 | 600 | 100 | 1 | hit=761 read=90 | 0 |
| Ano | shifts 5 | 100 | 100 | 1 | hit=10 | 0 |
| Ano | shifts 6 | 400 | 400 | 1 | hit=3 read=22 | 0 |
| Ano | cancellations 2 | 1 | 1 | 1 | hit=2132 | 0 |
| Ano | cancellations 3 | 39 | 100 | 1 | hit=995 read=314 | 0 |
| Profunda | summary 2 | 1 | 1 | 1 | hit=432744 read=3209, temp read=3854 written=3856 | 5976 |
| Profunda | summary 3 | 1 | 1 | 1 | hit=3660 | 0 |
| Profunda | summary 4 | 1 | 1 | 1 | hit=3648 read=3145, temp read=359 written=360 | 2872 |
| Profunda | summary 5 | 1 | 1 | 1 | hit=11 | 0 |
| Profunda | summary 6 | 1 | 1 | 1 | hit=10 | 0 |
| Profunda | products 2 | 1 | 1 | 1 | hit=433264 read=2821 | 0 |
| Profunda | products 3 | 1 | 0 | 1 | hit=434772 read=1309, temp written=1458 | 0 |
| Profunda | orders 2 | 1 | 1 | 1 | hit=2132 | 0 |
| Profunda | orders 3 | 100 | 100 | 1 | hit=50664 | 0 |
| Profunda | orders 4 | 200 | 100 | 1 | hit=1970 read=87 | 0 |
| Profunda | shifts 2 | 1 | 1 | 1 | hit=20 | 0 |
| Profunda | shifts 3 | 1 | 0 | 1 | hit=20 | 0 |
| Profunda | cancellations 2 | 1 | 1 | 1 | hit=2132 | 0 |
| Profunda | cancellations 3 | 39 | 100 | 1 | hit=51580 read=289 written=174 | 0 |

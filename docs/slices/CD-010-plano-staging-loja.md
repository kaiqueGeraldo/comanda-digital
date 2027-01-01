# CD-010 · Roteiro de homologação em staging e loja

**01/01/2027 · Revisão 3 · No-Go para piloto.** Aprovada a etapa automatizada com ressalvas tratadas na [CI 53012238587](https://github.com/kaiqueGeraldo/comanda-digital/actions/runs/53012238587). Os seis jobs do fluxo anterior passaram no SHA `a7a97a8c17ac5bf3d33670e30fe4389319705618`. A execução em nuvem e na loja ainda não começou. Este documento não autoriza deploy.

**Backup horário 24/7.** O [serviço local](../../ops/backup/README.md) segue o English Teacher Hub com cron no Railway, PostgreSQL 17 em rede privada sem proxy público, cópia cifrada em bucket privado Cloudflare R2 e alerta externo. Exigir uma cópia por hora mesmo sem escrita. Confirmar disparos na madrugada e sem movimentação, inclusive após o fechamento. A retenção, o orçamento e o aceite do risco financeiro dependem de B01 e da medição em staging. A CI anterior cobre a prova sintética original. Fixar o novo candidato em P01.

**Ordem de execução** — preparação P → staging S → recuperação B e custos C → liberação G01 → loja L → retorno G02 → decisão G03. Na loja usar o mesmo staging com dados sintéticos e sem cobranças reais. A aprovação de staging permite o ensaio supervisionado na loja. O piloto requer a decisão G03 e autorização separada para publicação.

- [Folha de execução preenchível](CD-010-evidencias.csv) · [Plano de backup Railway e R2](CD-010-backup-operacional.md) · [Especificação §§3–8](CD-010.md) · [Medições locais](CD-010-homologacao.md).
- Copiar a folha por rodada. Registrar em cada linha PASSOU, FALHOU ou PENDENTE, nome do executor, UTC, SHA, ambiente, loja sintética, aparelho ou plano, valor medido, evidência restrita e desvio. Duplicar a linha para cada combinação relevante de loja, aparelho, operação e tentativa. Preservar falhas anteriores. Não aceitar sucesso sem evidência.
- Usar o identificador da execução, item e tentativa como nome de arquivo. Guardar apenas contagens, durações, métricas de consumo e custos agregados, códigos, telas sintéticas recortadas e fotos de impressos fictícios. Proibir dumps, estado do navegador, HAR, logs brutos, tokens, cookies, URLs de ticket, senhas, chaves e dados reais. Em falha, registrar esperado, observado, impacto, responsável e prazo. Repetir o item e regressões afetadas no candidato corrigido.

## P · Preparar sem publicar

- [ ] **P01 · Fixar candidato.** Engenharia registra SHA da aplicação, run de CI e oito conclusões, incluindo backup-s3 e frontend-container. Antes do ensaio, comparar com as versões efetivamente selecionadas no Railway. Mudança de código ou serviço de backup exige versionar o artefato correspondente e repetir validações afetadas. Evidência — links e versões, sem credenciais.
- [ ] **P02 · Fechar escopo.** Gestor e engenharia registram loja, fuso, corte, janela, quantidade de estações, responsáveis por rede, caixa, cozinha, restauração e decisão. Preencher B01 do plano de backup e separar o teto da rodada de staging do limite mensal do piloto. Definir critérios de interrupção por gasto e impacto no caixa. Evidência — limites assinados e agenda. Não presumir SLA a partir do laboratório.
- [ ] **P03 · Autorizar a janela.** Reservar domínio HTTPS de teste, capacidade, dois tenants fictícios e equipamentos. Descrever como interromper o ensaio, fechar tráfego e voltar à versão aprovada. Evidência — aprovação de staging com custo e janela. **Parar aqui enquanto não houver autorização expressa.**

## S · Staging após autorização

Engenharia executa em ambiente separado. Não apontar testar-e2e.ps1, testar-dr.ps1, probe.mjs ou interruption.mjs para recursos persistentes. Também manter probe-web.mjs e dr.mjs --local-s3 restritos ao laboratório. Esses ensaios gerenciam e removem recursos locais. Reproduzir os comportamentos abaixo em instâncias de teste controladas.

- [ ] **S01 · Separar ambientes.** Usar ambiente Railway de teste com URL estável, acesso controlado e sem ligação com dados reais. No mesmo projeto e ambiente, frontend Next.js em contêiner, cron de backup, API única e PostgreSQL 17 com volume, DNS interno e zero proxy TCP público. Desativar publicação automática não autorizada e impedir sobreposição de réplicas. Evidência — diagrama e telas recortadas de rede, plano, versão, regiões e réplicas.
- [ ] **S02 · Configurar origens e TLS.** O Next standalone hospeda UI e BFF com UID/GID 10001 e HOSTNAME=::. Exigir /login 200 sem cookie na PORT publicada, inclusive com a API parada. Conferir ausência de variáveis ADMIN, JWT, banco e R2 no frontend. APP_ORIGIN igual nos dois serviços, exatamente a origem HTTPS da UI sem barra final. API_URL=http://api.railway.internal:8180 no BFF, com nome e porta privados efetivos. PUBLIC_API_URL aponta para a origem HTTPS pública da API sem sufixo /api. Não expor DNS interno no streamUrl. O domínio interno do PG fica no Railway. Verificar certificado e destino em navegador → Next, navegador → API e API e cron → PG, inclusive reencaminhamento da borda. Confirmar DNS e isolamento da rede privada WireGuard em BFF → API. Registrar HTTP interno sem TLS de aplicação. Evidência — matriz de trechos, protocolo, validação e lacunas. Trecho sem prova bloqueia.
- [ ] **S03 · Inicializar e reiniciar.** DB_URL JDBC, DB_USER e DB_PASSWORD somente nos consumidores autorizados, segredo JWT exclusivo da API com ao menos 32 bytes aleatórios, TTL positivo. Provisionar ADMIN apenas uma vez, trocar senha, remover ADMIN_EMAIL e ADMIN_PASSWORD e recriar processo. Verificar UID não root, PORT efetiva, histórico V1–V8, zero pendentes e Hibernate validate. Evidência — uma conta global, versão PG, resultado de validação e novo login após reinício.
- [ ] **S04 · Testar borda e sessão.** Executar a sondagem abaixo. Depois fazer login pela UI, verificar apenas os atributos HttpOnly, Secure, SameSite=Lax, Path=/ e expiração de cd_session. Testar logout, expiração, revogação e reativação sem ressuscitar sessão. Evidência — matriz de códigos e atributos, sem copiar valores.
- [ ] **S05 · Separar lojas.** Criar A e B com mesmos rótulos, IDs e marcadores distintos. Em cada uma, OWNER, MANAGER, dois WAITER, CASHIER e KITCHEN com troca inicial e sessões próprias. Negar operação, ticket e relatórios ao ADMIN, finanças à cozinha, decisão ao caixa e preferências ao gerente. Trocar IDs válidos entre unidades nos dois sentidos. Exigir 404 para recurso alheio, 403 por perfil, 401 para sessão inválida, vínculo cruzado sem efeito. Revogar A com B operante. Evidência — códigos, zero registros ou avisos cruzados e sinal de controle por loja.
- [ ] **S06 · Executar o turno.** Rodar T01–T06 em paralelo nas duas unidades, em massa limpa. Conferir diário, banco por leitura independente, UI, API, KDS e impressos. Congelar escritas durante comparação. Repetir em massa separada com diferença conhecida em B para identificar troca de totais. Evidência — diário por intenção, autor, comanda, turno, meio e dia, sem divergência.
- [ ] **S07 · Observar o stream.** Durante mais de 30 min atravessar a renovação. Testar CORS para origem exata, ausente e semelhante, Vary Origin, no-store, expiração e uso único. BFF emite ticket e EventSource acessa a API sem cookie. Primeiro heartbeat até 10 s, demais individuais a cada 15 s, mudança antes do seguinte em rede saudável. Cortar só SSE, depois toda a rede e simular silêncio superior a 35 s com REST saudável. Verificar estado textual, dois intervalos de polling de 5 s, pausa em aba oculta, reconciliação, novo ticket, canal único e fim do polling. Evidência — linha do tempo dos frames e GETs sem URLs.
- [ ] **S08 · Perder resposta.** Pela UI criar as intenções da matriz abaixo. Em intermediário de teste controlado, após confirmar commit em conexão independente, impedir entrega da resposta. Conferir estado incerto, bloqueio de repetição acidental, botão Verificar imediato e após recarga da mesma aba. Simular também rollback pré-commit, bloqueio acima de 7 s e resposta posterior ao prazo do BFF. Evidência — contagens de efeito, reserva e auditoria, igualdade de alvo, corpo e chave indicada apenas como sim/não. Nenhuma cobrança dupla.
- [ ] **S09 · Interromper e recuperar.** Em cópia descartável, com SSE A/B, leitor lento, sacola e escrita em voo, medir parada graciosa com tolerância superior a 30 s e depois a política real. Exigir saída abaixo de 30 s e do limite da plataforma sem escalada. Ensaiar queda abrupta após commit e com transação bloqueada. Simular perda e retorno do PG. Evidência — tempos, recusa de tráfego, nenhum 200 sem banco, retorno a 200 seguido de leitura autenticada, zero locks órfãos e reconciliação da sacola, parcela e caixa.
- [ ] **S10 · Medir capacidade.** Três ciclos de carga do §3, por loja dez mesas ocupadas, duas livres e dois balcões. Registrar progresso simultâneo por papel, zero deadlocks e zero 5xx inesperado. Medir heap pós-GC, RSS, CPU, filas, pool, temporários PG, consumo do BFF e streams antes, pico e estabilização. Exercitar cotas e recuperação após 429, incluindo leitor lento. Evidência — p50, p95, máximo e volume por rota, sem crescimento contínuo ou esgotamento.
- [ ] **S11 · Medir relatórios no plano alvo.** Massa isolada de 60.955 raízes e 121.910 linhas, cinco rotas, página inicial e OFFSET 50.000 onde aplicável, tamanhos 1 e 100, uma fria e dez aquecidas, isoladas e sob carga. Separar medição HTTP de EXPLAIN ANALYZE BUFFERS em cópia. Cada fetch BFF abaixo de 10 s, leituras operacionais antes de 12 s e comandos e relatórios antes de 15 s e do limite da plataforma. Evidência — distribuições e planos sanitizados. Os 32,897 s locais do ranking incluíram instrumentação e são motivo para medir a rota real.
- [ ] **S12 · Auditar sigilo.** Usar marcadores sintéticos distintos em login, observação, motivo e corpo. Conferir sucesso, validação, erro SQL, timeout, queda e shutdown em navegador, contêiner Next e borda Railway, banco, proxy, APM e monitor. Conferir supressão de query do stream antes da coleta. Evidência — somente categoria, fonte e contagem. Qualquer vazamento ou camada não verificável reprova.

### Sondagem S04 em PowerShell 7

Substituir as duas origens somente após P03 e S01–S03. Usar estação com acesso autorizado ao staging. O teste não usa credenciais, não segue redirects e não imprime resposta ou cabeçalhos. Se a proteção do ambiente de teste interceptar o tráfego, obter acesso normal antes de interpretar os códigos.

```powershell
$ui  = 'https://ui.staging.invalid'
$api = 'https://api.staging.invalid'
if ($ui -match '\.invalid$' -or $api -match '\.invalid$') { throw 'Configure as origens de staging autorizadas.' }
function Test-StagingStatus([string]$Url, [int]$Expected, [hashtable]$Options) {
    $r = Invoke-WebRequest -Uri $Url -SkipHttpErrorCheck -MaximumRedirection 0 -TimeoutSec 10 @Options
    if ($r.StatusCode -ne $Expected) { throw "Esperado $Expected, retornou $($r.StatusCode)" }
    "OK $Expected"
}
Test-StagingStatus "$api/health" 200 @{}
Test-StagingStatus "$ui/api/auth/me" 401 @{}
Test-StagingStatus "$ui/api/events/tickets" 403 @{Method='POST'}
Test-StagingStatus "$ui/api/events/tickets" 403 @{Method='POST'; Headers=@{Origin='https://outra.invalid'}}
Test-StagingStatus "$ui/api/events/tickets" 401 @{Method='POST'; Headers=@{Origin=$ui}}
```

### Diário T · valores por unidade

Repetir em loja com o mesmo roteiro. Configurar corte antes da jornada com folga suficiente para operação humana. Registrar relógio do banco dos dois lados e não alterar a preferência entre parcelas. Perdeu a janela, invalidar e repetir em massa limpa.

- [ ] **T01 · Caixa e salão.** Fundo R$ 100,00, segunda abertura recusada. Abrir 01, 02 e balcão. Guardar número sintético e autor.
- [ ] **T02 · Cardápio.** Na 01 enviar três bebidas de R$ 6,00 e pizza de dois sabores R$ 50/60, borda R$ 8 e adicional R$ 4. Confirmar R$ 72 pela maior. Montar outra, alterar para média, exigir reconfirmação e enviar a R$ 67. A primeira conserva preço e composição.
- [ ] **T03 · Transferência e ajustes.** Mover 01 → 03 com produção ativa e rascunho. Recarregar, conferir KDS, origem livre, histórico e sacola. Descartar rascunho, encerrar 02 vazia com motivo. Solicitar uma bebida, provar bloqueio de avanço e pagamento, rejeitar e depois aprovar novo pedido de uma. Entregar duas e a pizza. Negar exceção ao garçom, gestor cancela uma entregue. Restam R$ 78 de R$ 90.
- [ ] **T04 · Antes do corte.** Quitar balcão em crédito sem serviço por R$ 67 antes do preparo e entregar pela fila. Suprir R$ 20. Negar PIX ao garçom, habilitar pelo OWNER, receber R$ 30 com serviço congelado de R$ 7,80. Provar bloqueio de reabertura e cancelamento.
- [ ] **T05 · Após corte.** Receber R$ 60 em espécie, aplicar R$ 55,80, devolver R$ 4,20 e liberar a 03. Retirar R$ 15. Esperado em espécie R$ 160,80, contado R$ 160,00. PIX R$ 30, crédito R$ 67, débito zero. Exigir diferença intencional de −R$ 0,80 e quatro linhas imutáveis, sem novos lançamentos.
- [ ] **T06 · Gestão.** Resumo, produtos, comandas, turnos e cancelamentos até a última página. Vendas D/D+1 de R$ 67,00 e R$ 85,80. Aplicados R$ 97,00 e R$ 55,80. Turno pela abertura em D. Duas aprovações, uma rejeição e uma comanda vazia cancelada em D. Conjunto R$ 152,80, ticket médio R$ 76,40 e produtos líquidos R$ 145,00. Usar semana ISO comum, senão mês, senão ano. Em virada de ano conferir dias separados.

Matriz S08 — envio, transferência, solicitação, decisão, pagamento parcial e final, abertura, suprimento, retirada e fechamento. Cada caso exige verificação imediata, recarga e rollback. O ensaio automatizado preparou intenções em sessionStorage. Em staging começar nos formulários reais.

## B · Recuperação antes da loja

Confirmar B01 de P02 e executar [B02–B08](CD-010-backup-operacional.md) em staging. Iniciar C01 antes dos disparos de B05 e usar as mesmas execuções para C02. Comprovar cópia externa recuperável, alerta de ausência e falha, dois modos de recuperação e limites aceitos. Proibir uso de cópia de produção no ensaio sintético. Se uma etapa falhar, preservar evidência sanitizada e suspender a passagem para a loja.

## C · Quanto custa proteger a base em staging?

- [ ] **C01 · Medir a referência.** Engenharia registra plano, região, janela UTC, tamanho da base sintética completa A+B e carga de S10. Repetir a carga com cron desligado para obter CPU, RAM, I/O e saída do banco, p95 do pagamento e erros. Guardar recortes sanitizados do consumo inicial Railway e R2, tarifas datadas e franquias livres. Confirmar o limite autorizado em P03.
- [ ] **C02 · Medir três backups completos.** Executar um ciclo normal, um em pico equivalente a S10 e outro após fechamento. Incluir ao menos dois disparos agendados de B06. Para cada tentativa, preencher a [tabela de medição](CD-010-backup-operacional.md#medição-em-staging) e ligar o ID a B05. Comparar o pico com C01. Registrar falhas e novas tentativas separadamente. Interromper ao atingir o teto da rodada ou violar os limites operacionais.
- [ ] **C03 · Aprovar a projeção.** Engenharia concilia o gasto da rodada com os painéis e projeta o mês para o calendário de B01. Gestor registra orçamento, margem e aceite. Anexar cálculo reproduzível, custo bruto, aumento esperado da fatura e cenário sem créditos. Se faltar medição, houver diferença sem explicação ou o custo exceder o limite acordado, suspender G01. Rever o plano com o gestor e repetir os itens afetados sem relaxar o RPO ou o RTO.

## L · Loja em ambiente de teste

- [ ] **L01 · Garçons.** Repetir T01–T05 em Android e iOS, incluindo 360 px, bloqueio e retorno, Wi-Fi → 4G → Wi-Fi e nova leitura após queda. Verificar foco, estado textual, alvos de 44 px, sacola e ausência de rolagem indevida. Evidência — modelo, navegador, largura, vídeo curto sem dados sensíveis ou observação assinada.
- [ ] **L02 · Cozinha.** Tablet a 820 px e monitor no local real, luz e ruído do turno. Ativar som por gesto, repetir com áudio bloqueado, verificar alerta visual, filtros, transferência, pausa e retomada, legibilidade, alvos de 60 px e nenhum valor em KDS e Prontos. Evidência — observação da cozinha e tempos.
- [ ] **L03 · Caixa e gestor.** Desktop a 1280 px e tablet, toque e Tab, Enter, Escape, retorno de foco, impedir confirmação obsoleta. Repetir fechamento e reconsulta T05–T06 com conferência independente pelo gestor. Evidência — folha de caixa e totais dos cinco relatórios.
- [ ] **L04 · Impressão física.** Imprimir pré-conta longa e conferência em térmica 80 mm, área central 72 mm, margens iniciais 4 mm, e A4 retrato com 12 mm. Sem cabeçalhos do navegador. Conferir topo, fim, corte, quebras, adicionais, cancelamentos, parcelas, troco, saldo, totais e ausência de motivos internos. Evidência — quatro impressos identificados, modelo, escala, margens e fotos.
- [ ] **L05 · Contingência.** Simular perda total de rede durante cobrança fictícia. Operador deve parar confirmações, preservar a aba, chamar o gestor, conferir intenção e comprovante, usar Verificar e só prosseguir com resultado conhecido. Evidência — relato do operador e prova de efeito único.

## G · Decisão e retorno

- [ ] **G01 · Engenharia libera o ensaio na loja** somente após P, S, T, B e C aprovados no mesmo candidato, com evidências completas. Se bloqueado, anotar itens e repetir após correção. Esta liberação não permite atendimento real.
- [ ] **G02 · Ensaiar retorno.** Bloquear tráfego e escritas, resolver intenções incertas, parar a réplica, confirmar fim das transações, criar cópia pré-atualização e testar em destino novo. Voltar só binários quando compatíveis. Em restauração retroativa preservar origem, rotacionar JWT_SECRET antes da reabertura, negar todas as sessões antigas, revalidar revogações e reconciliar pagamentos com comprovantes. Exigir aprovação do gestor, prontidão, autenticação, isolamento, SSE, relatórios e escrita controlada. Evidência — cronologia, perdas, tempos e assinatura.
- [ ] **G03 · Engenharia e gestor decidem.** Go somente com todos os itens aprovados, zero divergência inexplicada de centavos, autoria ou isolamento, zero vazamento, nenhuma duplicidade, equipamentos aprovados e recuperação comprovada dentro dos limites assinados. Qualquer falha, pendência ou falta de prova significa No-Go. Suspender o piloto se qualquer critério deixar de valer.

**Ata** — data UTC ___ · loja ___ · SHA e IDs dos artefatos ___ · custo mensal incremental / limite (USD) ___ · decisão ___ · bloqueios ___ · próxima revisão ___ · engenharia ___ · gestor ___ · evidências ___.

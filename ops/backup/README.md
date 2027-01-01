# CD-010 · Backup horário do Comanda

Implementação local da opção 1, sem provisionamento. **Piloto No-Go.** O agendamento é incondicional a cada hora, inclusive de madrugada e sem atividade. A base é compartilhada. Recuperar o dump inteiro reverte todas as lojas.

## Ensaio sem credenciais externas

Na raiz, com Docker Compose, PowerShell 7 e Node 24, executar em sequência.

```powershell
docker build -f ops/backup/Dockerfile -t cd010-backup:local .
docker run --rm --network none --entrypoint python3 -v "${PWD}/ops/backup/railway.toml:/config.toml:ro" -v "${PWD}/ops/backup/test_contract.py:/test.py:ro" cd010-backup:local -I /test.py
./scripts/testar-dr.ps1
node scripts/dr.mjs --local-s3
```

O último comando monta projetos descartáveis com senhas aleatórias, PostgreSQL 17, API, [Moto](https://docs.getmoto.org/) e imagem local do cron. Baixa imagens e pacotes se necessário. O teste injeta um adaptador S3 local e intercepta Healthchecks apenas no processo de teste. A imagem final não contém esses adaptadores. Erros identificados pelos testes negativos são intencionais. Exigir saída final zero e duas conclusões com checks OK.

A prova original preserva o snapshot compartilhado e as medições de DR. A prova adicional usa a mesma massa estabilizada, uma referência anterior às cópias, sem mutação da aplicação entre essas capturas. Simula a escrita perdida após a cópia. Inclui montagem, casos negativos e download antes do cronômetro de restauração. Não usar esses tempos como RPO ou RTO de staging. O SHA de git identifica a base do laboratório, sem incluir alterações locais.

## Configuração futura, somente depois de P03

Usar a raiz do repositório e indicar explicitamente `/ops/backup/railway.toml` no serviço dedicado. O [arquivo de configuração](https://docs.railway.com/config-as-code/reference) seleciona Dockerfile, horário `0 * * * *` em UTC e reinício NEVER. Sem domínio, sem endpoint, mesma rede privada do PG, conexão direta sem pool por transação. Nunca apontar para um proxy TCP público. Confirmar configurações efetivas e dois disparos programados. O [Railway](https://docs.railway.com/cron-jobs) pula execuções sobrepostas. Limite interno de 45 min mais 15 s para encerramento forçado. O lock de sessão coordena apenas clientes da mesma base. Suspender a agenda ao trocar de primário.

| Variáveis do serviço | Origem e validação |
|---|---|
| DATABASE_URL | URL PostgreSQL do leitor dedicado com senha codificada, sem query ou fragmento. Não reutilizar o usuário administrador nem enviar segredos por argumentos |
| BACKUP_DB_HOST, BACKUP_DB_NAME | DNS exato do serviço na forma nome.railway.internal e nome simples da base, cadastrados separadamente da URL |
| BACKUP_CA_BASE64 | CA PEM em Base64 sem quebras. Tanto a sessão quanto os clientes nativos usam verify-full. Certificado sem SAN compatível bloqueia o ensaio |
| BACKUP_ENVIRONMENT, BACKUP_BUILD | staging ou production e SHA Git completo de 40 caracteres hexadecimais minúsculos do candidato aprovado |
| R2_ENDPOINT, R2_BUCKET_NAME | Endpoint S3 HTTPS da conta Cloudflare, bucket exclusivo com nome comanda-digital-backups-staging ou comanda-digital-backups-production |
| R2_ACCESS_KEY_ID, R2_SECRET_ACCESS_KEY, R2_SESSION_TOKEN | Credencial restrita ao bucket. Incluir o token de sessão apenas quando temporário. Garantir renovação antes do vencimento |
| BACKUP_ENCRYPTION_PASSPHRASE | Segredo aleatório forte com pelo menos 32 bytes, uma única linha |
| BACKUP_SIGNING_KEY, BACKUP_VERIFY_KEY | Chave privada Ed25519 de 32 bytes brutos e pública correspondente de 32 bytes, ambas codificadas em Base64. Manter a pública de confiança em custódia externa |
| HEALTHCHECKS_URL | Endereço HTTPS hc-ping.com com UUID exclusivo do ambiente. É segredo. Usar monitor horário com tolerância definida em B01 |

Provisionar leitor sem superusuário, sem escrita, com CONNECT na base, USAGE dos schemas e SELECT integral nas tabelas e sequências necessárias. Incluir histórico Flyway, tabelas de todas as lojas e objetos futuros. Testar concessões, RLS, exportação do snapshot e lock consultivo. O laboratório usa o papel backup_reader com GRANT CONNECT ON DATABASE comanda, USAGE ON SCHEMA public, SELECT ON ALL TABLES IN SCHEMA public e SELECT ON ALL SEQUENCES IN SCHEMA public. Reaplicar para novos objetos. No destino preparar backup_reader NOLOGIN antes da restauração das concessões. O cron recusa inclusive variáveis JWT_SECRET, ADMIN_EMAIL ou ADMIN_PASSWORD vazias. Não fornecer JWT ou ADMIN ao cron. Manter pg_stat_statements fora da origem.

## Fluxo e contenção de falhas

1. Exigir identidade, TLS e PG17 primário. Reservar lock de sessão. Abrir REPEATABLE READ READ ONLY, registrar T0 no relógio do cron imediatamente antes de exportar o snapshot e chamar o PowerShell nativo com pgpass temporário 0600. Transação termina após o backup local e antes de cifrar ou transferir. Um único pg_dump completo. Não há detector, comparação de tabelas ou LSN no cron.
2. Em diretório efêmero privado, cifrar dump e manifesto format=1 separadamente com GnuPG AES-256. Proteger diretório e disco do executor. Reservar espaço para ao menos duas cópias mais folga. Limite por arquivo cifrado de 5.000.000.000 bytes por PUT individual, sem multipart. Monitorar duração e tamanho antes de chegar a esse limite.
3. Usar chaves ambiente/ID/database.dump.gpg, manifest.json.gpg e receipt.sig sob o mesmo prefixo. O ID inclui UTC e UUID. Escrita com [If-None-Match](https://developers.cloudflare.com/r2/api/s3/api/) para evitar substituição. Baixar e conferir os dois objetos, decifrar, verificar SHA-256 e ler todo o arquivo via pg_restore. Publicar por último recibo Ed25519 com hashes dos arquivos cifrados, prefixo e horários, depois reler. Nenhum objeto anterior é removido. Objetos sem recibo não são candidatos.
4. O monitor recebe POST vazio de sucesso após a validação ou /fail em erro. Falha na entrega gera código não zero. Monitorar também ausência e idade efetiva do último T0 com verificador independente. Um processo interrompido à força pode não sinalizar. Erros de configuração do próprio monitor exigem alerta de ausência. Não exportar URLs nem stderr bruto.

Antes da liberação, ativar [Bucket Lock](https://developers.cloudflare.com/r2/buckets/bucket-locks/) e expiração conforme B01 cobrindo os três objetos. Validar sobrescrita e exclusão negadas. O programa usa apenas PutObject e GetObject. O token convencional de escrita não garante ausência de DeleteObject. Para isolamento por ação usar [credencial temporária restrita](https://developers.cloudflare.com/r2/api/s3/temporary-credentials/) emitida fora do cron, com renovação independente. Emissor, regras, monitor de idade e custódia são providências externas pendentes. Não confiar na assinatura se a chave privada do escritor for comprometida. Guardar chaves e versões anteriores em cofre separado. Testar segundo custodiante.

## Recuperação isolada

Selecionar o ID de execução validado a partir do registro operacional ou inventário restrito de recibos. Conferir T0 e versão com registro independente. A recuperação requer apenas BACKUP_ENVIRONMENT, R2_ENDPOINT, R2_BUCKET_NAME, credenciais de leitura do bucket, BACKUP_VERIFY_KEY e BACKUP_ENCRYPTION_PASSPHRASE correspondentes. Sem credenciais de banco de origem, chave de assinatura ou monitor. Não usar a identidade do cron.

Exemplo para estação de recuperação Linux com variáveis já injetadas pelo cofre, diretório privado cifrado /seguro gravável apenas pelo operador local sem privilégios e imagem construída localmente. Substituir o ID por um valor real. O destino final deve ser novo.

```sh
docker build -f ops/backup/Dockerfile -t comanda-backup:local .
docker run --rm --user "$(id -u):$(id -g)" -v /seguro:/recovery \
  -e BACKUP_ENVIRONMENT -e R2_ENDPOINT -e R2_BUCKET_NAME \
  -e R2_ACCESS_KEY_ID -e R2_SECRET_ACCESS_KEY -e R2_SESSION_TOKEN \
  -e BACKUP_VERIFY_KEY -e BACKUP_ENCRYPTION_PASSPHRASE \
  comanda-backup:local fetch "$RUN_ID" /recovery/copia-001
```

O fetch verifica assinatura, vínculo ao ambiente e ID, conteúdo e integridade antes de disponibilizar o par em claro no diretório protegido. Não escreve em banco. Em falha, preservar evidência sanitizada, investigar e escolher ponto anterior íntegro, recalculando pagamentos ausentes. Conferir no manifesto a origem e o build esperados. O arquivo pertence ao UID e grupo passados ao fetch. Manter o operador local como leitor e conferir permissões 0700 no diretório e 0600 nos arquivos. Em estação com clientes PG17 nativos, definir CD_BACKUP_CA para o caminho da CA do destino, manter pgpass 0600 e usar PowerShell 7.

```powershell
./scripts/restaurar-banco.ps1 -Native -Server $destinoPrivado -Database $baseVazia -User $operador -EnvironmentName recuperacao -Directory /seguro/copia-001 -PassFile /seguro/destino.pgpass
```

Usar instância isolada criada com template0, sem tráfego. Preparar papéis, locale e privilégios. Usar -Managed somente após revisar concessões. Aplicar [B07–B08 e C01–C03](../../docs/slices/CD-010-backup-operacional.md), incluindo comparação por loja, login com JWT rotacionado, pagamentos e relatórios. Eliminar cópia em claro após o ensaio conforme política de custódia. Não reabrir a base até reconciliação e autorização.

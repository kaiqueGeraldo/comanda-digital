Revise em pt-BR o patch final do CD-010 de 31/12/2026. Verifique se o backup Docker no Linux preserva a leitura do dump pelo operador com umask 077 e se a normalização de caminhos mantém a publicação atômica. Avalie a separação dos seis jobs de CI, o limite de espera da sonda, a distinção entre drenagem 503 e revogação 401 e os números do §5 contra a repetição em fluxo. Considere fechados o PostgreSQL 17, a réplica única, o congelamento V1–V8 e o No-Go do piloto. Aponte o que falta demonstrar em staging e na loja. Responda com achados por gravidade, arquivo e evidência, impacto, recomendação verificável e parecer sobre a etapa automatizada.

---

## .github/workflows/ci.yml

SHA-256 2b8f19c9ffc2a934d4de000b76b6454f7b9ca5bc1206598e2f3db02a877d278c

~~~~~
name: CD-010
on: [push, pull_request]
permissions:
  contents: read

jobs:
  backend-verify:
    runs-on: ubuntu-latest
    timeout-minutes: 40
    env:
      COMPOSE_PROJECT_NAME: cd10-backend-verify-${{ github.run_id }}-${{ github.run_attempt }}
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
          cache: maven
      - working-directory: comanda-digital-backend
        run: |
          sha256sum -c ../scripts/migrations.sha256
          test "$(find src/main/resources/db/migration -type f | wc -l)" = 8
          sh mvnw -B clean verify
  reporting-load:
    runs-on: ubuntu-latest
    timeout-minutes: 40
    env:
      COMPOSE_PROJECT_NAME: cd10-reporting-load-${{ github.run_id }}-${{ github.run_attempt }}
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
          cache: maven
      - working-directory: comanda-digital-backend
        run: sh mvnw -B -Dtest=ReportingLoadTest -Dreports.load=true test
  frontend-checks:
    runs-on: ubuntu-latest
    timeout-minutes: 20
    env:
      COMPOSE_PROJECT_NAME: cd10-frontend-checks-${{ github.run_id }}-${{ github.run_attempt }}
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '24'
          cache: npm
          cache-dependency-path: comanda-digital-frontend/package-lock.json
      - working-directory: comanda-digital-frontend
        run: |
          npm ci
          npm run lint
          npm run typecheck
          npm test
          npm run build
  e2e-regression:
    runs-on: ubuntu-latest
    timeout-minutes: 35
    env:
      COMPOSE_PROJECT_NAME: cd10-e2e-regression-${{ github.run_id }}-${{ github.run_attempt }}
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '24'
          cache: npm
          cache-dependency-path: comanda-digital-frontend/package-lock.json
      - working-directory: comanda-digital-frontend
        run: |
          npm ci
          npm run build
          npx playwright install --with-deps chromium --only-shell
      - shell: pwsh
        run: ./testar-e2e.ps1
  homologation-e2e:
    runs-on: ubuntu-latest
    timeout-minutes: 35
    env:
      COMPOSE_PROJECT_NAME: cd10-homologation-e2e-${{ github.run_id }}-${{ github.run_attempt }}
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '24'
          cache: npm
          cache-dependency-path: comanda-digital-frontend/package-lock.json
      - working-directory: comanda-digital-frontend
        run: |
          npm ci
          npm run build
          npx playwright install --with-deps chromium --only-shell
      - shell: pwsh
        run: ./testar-e2e.ps1 -Homologacao
      - run: node scripts/probe.mjs
      - run: node scripts/cut.mjs
      - run: node scripts/interruption.mjs
  dr-backup-restore:
    runs-on: ubuntu-latest
    timeout-minutes: 35
    env:
      COMPOSE_PROJECT_NAME: cd10-dr-backup-restore-${{ github.run_id }}-${{ github.run_attempt }}
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '24'
          cache: npm
          cache-dependency-path: comanda-digital-frontend/package-lock.json
      - shell: pwsh
        run: ./scripts/testar-dr.ps1

~~~~~

## scripts/postgres.ps1

SHA-256 6c75d3e0e6e994939c6473d041edf1226f48fc59746dfc8d8cac85887bc17cb5

~~~~~
$ErrorActionPreference='Stop'
if ($Server -notmatch '^[a-zA-Z0-9.-]+$' -or $Database -notmatch '^[a-zA-Z_][a-zA-Z_0-9]*$' -or
    $User -notmatch '^[a-zA-Z_][a-zA-Z_0-9]*$' -or !$EnvironmentName.Trim()) { throw 'Identidade inválida.' }
$PassFile=(Resolve-Path -LiteralPath $PassFile).Path
$Directory=[IO.Path]::TrimEndingDirectorySeparator([IO.Path]::GetFullPath($Directory,$PWD.Path))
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
        $params=@('run','--rm','--network',$Network)
        if (!$IsWindows) {
            $uid = (& id -u).Trim()
            $gid = (& id -g).Trim()
            $params+=@('--user',"${uid}:${gid}",'-e','HOME=/tmp')
        }
        $params+=@('-v',"${PassFile}:/source:ro",'-v',"${work}:/work",'-w','/work',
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

## scripts/backup-banco.ps1

SHA-256 79818e8d4c9614de31cf5d7ea93050c9cb28e5637bbe7b1a22750545d4b67f73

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

## scripts/restaurar-banco.ps1

SHA-256 7a1aa0267bd54749997252efedd6adc1d05f35e9667c6fe933d2d8271b551bc3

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

## scripts/probe.mjs

SHA-256 a5f2bcd435468f3481f1eb1b95e61ece9a46161ec7e387d90b518ff88481bada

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
 const deadline=performance.now()+20000
 let healthy
 do {
  healthy=docker('inspect','-f','{{.State.Health.Status}}',name)
  if(healthy==='healthy')break
  await sleep(Math.min(500,Math.max(0,deadline-performance.now())))
 } while(performance.now()<deadline)
 console.log('PORT 8282 HTTP 200, Docker',healthy)
 assert.equal(healthy,'healthy')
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
 assert(elapsed<4000 && ms<30000 && status===503)
})

~~~~~

## scripts/lab.mjs

SHA-256 d95896acefd0e315c8df6ceffeae1922ca417a308a7ecf4e5070ab5bba6536d9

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

## scripts/dr.mjs

SHA-256 4f0a376271bb62c426a03646638f761af2e26deb31e185c72627c5c065b97413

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

## comanda-digital-backend/src/main/java/br/com/comanda/shared/EventRegistry.java

SHA-256 19aee4d311deb06d9a8b36e4ce89d40548a2361de5a47a125ea295d9bc5baa64

~~~~~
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
    private boolean draining;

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
        if (draining) {
            remove(entry);
            throw new ApiFailure(503, "UNAVAILABLE", "Serviço indisponível. Tente novamente.");
        }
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

    @org.springframework.context.event.EventListener(org.springframework.context.event.ContextClosedEvent.class)
    synchronized void drain() {
        draining=true;
        List.copyOf(active.keySet()).forEach(this::remove);
    }

    @PreDestroy synchronized void shutdown() {
        List.copyOf(active.keySet()).forEach(this::remove);
        writers.shutdownNow();
        clock.shutdown();
    }
}

~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/shared/EventRegistryTest.java

SHA-256 7a0be26ca29b5a81459991af32b55c9559839641ad1635352d8e304b5af1cd56

~~~~~
package br.com.comanda.shared;

import br.com.comanda.shared.EventRegistry.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.transaction.support.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EventRegistryTest {
    private final Instant now=Instant.parse("2026-01-01T00:00:00Z");
    private final Clock clock=mock(Clock.class);
    private final UUID tenant=UUID.randomUUID(), actor=UUID.randomUUID();
    private EventRegistry registry;

    @BeforeEach void start() {
        when(clock.instant()).thenReturn(now);
        var env=new MockEnvironment();
        for (String name:List.of("tickets","streams")) {
            env.setProperty("events."+name+".account","1");
            env.setProperty("events."+name+".tenant","2");
            env.setProperty("events."+name+".total","3");
        }
        registry=new EventRegistry(null,e->{},env,clock);
        TransactionSynchronizationManager.initSynchronization();
    }

    @AfterEach void finish() {
        TransactionSynchronizationManager.clearSynchronization();
        registry.shutdown();
    }

    Access access(UUID store, UUID id, int seconds) {
        return new Access(store,id,"WAITER",2,now.plusSeconds(seconds),Set.of(Signal.Channel.S));
    }

    @Test void failedStartReleasesReservationBeforeCommit() {
        var user=access(tenant,actor,60);
        var entry=registry.consume(registry.issue(user).ticket());
        registry.reserve(entry);
        var request=new org.springframework.mock.web.MockHttpServletRequest();
        request.setAsyncSupported(false);
        var response=new org.springframework.mock.web.MockHttpServletResponse();
        var failure=assertThrows(ApiFailure.class,()->registry.activate(entry,request,response));
        assertEquals(503,failure.status);
        assertEquals("UNAVAILABLE",failure.problem.code());
        assertFalse(response.isCommitted());
        assertNull(request.getAttribute("admittedStream"));
        assertEquals(401,assertThrows(ApiFailure.class,()->registry.activate(entry,request,response)).status);
        registry.reserve(registry.consume(registry.issue(user).ticket()));
    }

    @Test void exactDeadlinesAndSweep() {
        var user=access(tenant,actor,60);
        var ticket=registry.issue(user);
        assertEquals(now.plusSeconds(30),ticket.expiresAt());
        when(clock.instant()).thenReturn(now.plusSeconds(30));
        assertThrows(ApiFailure.class,()->registry.consume(ticket.ticket()));
        var shortTicket=registry.issue(access(tenant,actor,31));
        assertEquals(now.plusSeconds(31),shortTicket.expiresAt());
        when(clock.instant()).thenReturn(now.plusSeconds(31));
        registry.clean();
        assertDoesNotThrow(()->registry.issue(user));
    }

    @Test void quotasAndRollback() {
        var one=access(tenant,actor,60);
        var two=access(tenant,UUID.randomUUID(),60);
        var sameTenant=access(tenant,UUID.randomUUID(),60);
        var third=access(UUID.randomUUID(),UUID.randomUUID(),60);
        var fourth=access(UUID.randomUUID(),UUID.randomUUID(),60);
        for(boolean reserve:List.of(false,true)) {
            java.util.function.Consumer<Access> add=user->{
                var ticket=registry.issue(user);
                if (reserve) registry.reserve(registry.consume(ticket.ticket()));
            };
            add.accept(one);
            assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(one)).status);
            add.accept(two);
            assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(sameTenant)).status);
            add.accept(third);
            assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(fourth)).status);
            TransactionSynchronizationManager.getSynchronizations()
                    .forEach(sync->sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
        }
    }

    @Test void pendingRevocationCannotReinsertOrRemoveSuccessor() {
        var user=access(tenant,actor,60);
        var entry=registry.consume(registry.issue(user).ticket());
        registry.reserve(entry);
        registry.revoke(new AccountCut(actor,3));
        assertEquals(401,assertThrows(ApiFailure.class,()->registry.activate(entry,null,null)).status);
        var next=registry.issue(new Access(tenant,actor,"WAITER",3,user.expiry(),user.channels()));
        registry.revoke(new TenantCut(tenant,entry.generation()));
        registry.revoke(new AccountCut(actor,3));
        assertEquals(3,registry.consume(next.ticket()).access().version());
    }
    @Test void defaultCapacityReleasesAfterRevocation() {
        for(boolean streams:List.of(false,true)) {
            var defaults=new EventRegistry(null,e->{},new MockEnvironment(),clock);
            try {
                java.util.function.Consumer<Access> add=user->{
                    var issued=defaults.issue(user);
                    if(streams) defaults.reserve(defaults.consume(issued.ticket()));
                };
                int accountLimit=streams?6:8,tenantLimit=streams?64:256,totalLimit=streams?256:4096;
                Access first=access(tenant,actor,60);
                UUID store=tenant;
                Access current=first;
                for(int n=0;n<totalLimit;n++) {
                    if(n>0 && n%tenantLimit==0) store=UUID.randomUUID();
                    if(n>0 && n%tenantLimit%accountLimit==0) current=access(store,UUID.randomUUID(),60);
                    add.accept(current);
                    if(n+1==accountLimit) assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(first)).status);
                    if(n+1==tenantLimit) assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(access(tenant,UUID.randomUUID(),60))).status);
                }
                var overflow=access(UUID.randomUUID(),UUID.randomUUID(),60);
                assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(overflow)).status);
                defaults.revoke(new AccountCut(actor,3));
                add.accept(overflow);
            } finally { defaults.shutdown(); }
        }
    }

    @Test void drainingRejectsPreviouslyReservedStream() {
        var entry=registry.consume(registry.issue(access(tenant,actor,60)).ticket());
        registry.reserve(entry);
        registry.drain();
        assertEquals(503,assertThrows(ApiFailure.class,()->registry.activate(entry,null,null)).status);
    }
}

~~~~~

## docs/slices/CD-010.md

SHA-256 22c9ffff8ab37c944ab24100f373a9f8985ef10c9e0648afe74420c4f6025359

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
| Incidente durante operação | 18,595 s, 1 suprimento de R$ 1,00 | 111,914 s até conferência, captura em 18,203 s antes do incidente |
| Atualização com escritas suspensas | 13,293 s, nenhuma escrita perdida | 77,914 s até conferência, captura em 13,016 s antes do incidente |

Amostras locais de 30/12/2026, com outras suítes simultâneas. Ver relatório para o escopo da prova. Sem SLA inferido. Periodicidade, retenção, custodiante e perda e indisponibilidade toleráveis dependem de decisão documentada da loja antes do piloto.

## 6. Aceite técnico em CI

CD10-03. CI CD-010 em push e pull request com jobs paralelos independentes backend-verify, reporting-load, frontend-checks, e2e-regression, homologation-e2e e dr-backup-restore, projetos Compose exclusivos descartáveis e prazos finitos. CD10-06. Remover DB_PASSWORD e JWT_SECRET antes de npm run test:e2e. Ensaiar PORT alternativo e docker pause do banco com /health, documentando defeitos conforme §1. O timeout atual de 480 s por teste Playwright recomenda casos independentes.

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

SHA-256 3dde34e913baa08dae65d292a2729df990cb80e7b87744cd5b924626f768d306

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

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
import {backupLocal} from './backup-local.mjs'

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
 const remoteProof=process.argv.includes('--local-s3')
 const t0=now(),utc=new Date().toISOString()
 try{
  const lines=createInterface({input:proc.stdout})
  const first=once(lines,'line',{signal:AbortSignal.timeout(10000)})
  proc.stdin.write('begin isolation level repeatable read read only; select pg_export_snapshot();\n')
  const [snapshot]=await first
  assert.match(snapshot,/^[A-F0-9-]+$/)
  digest=await compare(source,snapshot)
  if(remoteProof){
   proc.stdin.end('rollback;\n')
   backupLocal(source,join(dir,'original'),build,sql)
  }
  if(!planned)await command(stores[0].CASHIER,shifts+'/'+stores[0].shiftId+'/movements',{amount:'1.00',type:'DEPOSIT',reason:'Após captura'})
  if(!remoteProof)run('backup','db','original',['-Build',build,'-Snapshot',snapshot,'-SnapshotUtc',utc])
 }finally{if(!proc.stdin.writableEnded)proc.stdin.end('rollback;\n')}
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
 if(remoteProof)sql(target,'create role backup_reader nologin')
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
 if(remoteProof)console.log({planned,bytes,lost,lostCents,restored:'S3',checks:'OK'})
 else console.log({planned,utc,incident,released:new Date().toISOString(),bytes,dump,rpoMs:t1-t0,rtoMs:now()-t1,lost,lostCents})
 }finally{rmSync(dir,{recursive:true,force:true})}
}
for(const planned of [false,true])await lab(async()=>{
 process.env.POSTGRES_PASSWORD=process.env.DB_PASSWORD
 await proof(planned)
})

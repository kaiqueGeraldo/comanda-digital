import {spawn} from 'node:child_process'
import {once} from 'node:events'
import {setTimeout as sleep} from 'node:timers/promises'
import assert from 'node:assert/strict'
import {lab,id,api,connect,docker,start,base,secret,change} from './lab.mjs'
import {command,seed,begin,finish} from './journey.mjs'

async function ready(){
 const t=performance.now()
 while(performance.now()-t<180000){
  try{if((await fetch(base+'/health',{signal:AbortSignal.timeout(4000)})).ok)return Math.round(performance.now()-t)}catch{}
  await sleep(1000)
 }
 throw Error('Sem prontidão')
}

await lab(async()=>{
 await start(8180,'db',['-e','ADMIN_EMAIL','-e','ADMIN_PASSWORD'])
 const db=docker('compose','ps','-q','db')
 const args=['exec','-i',db,'psql','-U','comanda','-XqAt','-v','ON_ERROR_STOP=1']
 const sql=statement=>docker(...args,'-c',statement)
 const admin=await change(process.env.ADMIN_EMAIL,process.env.ADMIN_PASSWORD,secret())
 const stores=await Promise.all(['alpha','beta'].map(slug=>seed(admin,slug)))
 await Promise.all(stores.map(s=>begin(s,true)))
 const name=id+'api'
 const count=key=>Number(sql("select count(*) from idempotency_record where idempotency_key='"+key+"'"))
 const root=stores[0]
 const path=root.root+'/payments'
 assert.equal(count(root.key),1)
 for(const committed of [true,false]){
  const streams=[]
  for(const store of stores){
   const {ticket}=await api('/events/tickets',store.owner,null,null,'POST')
   const stream=await fetch(base+'/events/stream?ticket='+ticket,{headers:{Origin:'http://localhost:3100'}})
   assert.equal(stream.status,200)
   const reader=stream.body.getReader()
   assert(!(await reader.read()).done)
   streams.push(reader)
  }
  const key=secret()
  const data={serviceType:'COUNTER',customerLabel:'CD10'}
  let lock,flight
  try{
   if(!committed){
    lock=spawn('docker',args,{timeout:30000})
    const acquired=once(lock.stdout,'data',{signal:AbortSignal.timeout(8000)})
    lock.stdin.write('begin; lock table audit_event in share mode; select 1;\n')
    await acquired
    flight=command(root.SECOND,'/orders',data,key).then(()=>true,()=>false)
    const t=performance.now()
    while(!Number(sql("select count(*) from pg_stat_activity where datname=current_database() and cardinality(pg_blocking_pids(pid))>0 and query ilike '%audit_event%'"))){
     assert(performance.now()-t<5500,'Espera ausente')
     await sleep(50)
    }
   }
   docker('kill','--signal=SIGKILL',name)
   if(flight)assert.equal(await flight,false)
  }finally{
   lock?.stdin.end('rollback;\n')
   for(const reader of streams)await reader.cancel().catch(()=>{})
  }
  assert.equal(count(root.key),1)
  assert.equal(count(key),0)
  assert.equal(sql("select count(*) from customer_order where customer_label='CD10'"),'0')
  docker('start',name)
  connect('http://'+docker('port',name,'8180'))
  console.log('SIGKILL',committed?'commit':'bloqueio','prontidão ms',await ready())
  assert.deepEqual(await command(root.WAITER,path,root.body,root.key,201),root.receipt)
  if(!committed){
   const result=await command(root.SECOND,'/orders',data,key,201)
   assert.deepEqual(await command(root.SECOND,'/orders',data,key,201),result)
   assert.equal(count(key),1)
   await command(root.SECOND,'/orders/'+result.orderId+'/cancel',{version:0,reason:'Teste'})
  }
 }
 docker('stop','--time','45',db)
 try{
  const r=await fetch(base+'/health',{signal:AbortSignal.timeout(7000)})
  assert.equal(r.status,503)
 }finally{docker('start',db)}
 console.log('PG retorno ms',await ready())
 for(const s of stores){
  await api('/auth/me',s.owner)
  await finish(s)
 }
})

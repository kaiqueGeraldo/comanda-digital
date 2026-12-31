import assert from 'node:assert/strict'
import {setTimeout as sleep} from 'node:timers/promises'
import {lab,start,change,secret,docker,api} from './lab.mjs'
import {seed,begin,finish} from './journey.mjs'

await lab(async()=>{
 await start(8180,'db',['-e','ADMIN_EMAIL','-e','ADMIN_PASSWORD'])
 const admin=await change(process.env.ADMIN_EMAIL,process.env.ADMIN_PASSWORD,secret())
 const stores=await Promise.all(['alpha','beta'].map(slug=>seed(admin,slug)))
 const db=docker('compose','ps','-q','db')
 const query=statement=>docker('exec',db,'psql','-XAt','-U','comanda','-c',statement)
 const [time,d,next,period,epoch]=query(`with target as (
    select date_trunc('minute',clock_timestamp()+interval '100 seconds') as cut
  ), days as (select cut,cut at time zone 'America/Manaus' as local_cut from target)
  select to_char(local_cut,'HH24:MI'),local_cut::date-1,local_cut::date,
    case when extract(doy from local_cut)=1 then 'SPLIT'
    when extract(isodow from local_cut)<>1 then 'WEEK'
    when extract(day from local_cut)<>1 then 'MONTH' else 'YEAR' end,
    extract(epoch from cut) from days`).split('|')
 const remaining=()=>Number(query('select '+epoch+'-extract(epoch from clock_timestamp())'))
 assert(remaining()>=30)
 await Promise.all(stores.map(s=>begin(s,false,{time})))
 assert(remaining()>0,'Janela de corte perdida')
 for(let seconds=remaining();seconds>0;seconds=remaining())await sleep(Math.ceil(seconds*1000))
 for(const s of stores){
  await finish(s,period==='SPLIT'?null:'?period='+period+'&date='+d)
  for(const [date,total,received,products,orders,shifts,cancellations] of [
    [d,'67.00','97.00',1,2,1,3],[next,'85.80','55.80',2,1,0,0]
  ]){
   const report=view=>api('/reports/'+view+'?date='+date,s.MANAGER)
   const summary=await report('summary')
   assert.equal(summary.sales.total,total)
   assert.equal(summary.receipts.appliedAmount,received)
   for(const [view,n] of Object.entries({products,orders,shifts,cancellations})){
    assert.equal((await report(view)).totalElements,n,view+' '+date)
   }
  }
 }
 console.log('D, D+1',d,next,period,time,'2 lojas')
})

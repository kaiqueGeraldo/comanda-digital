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

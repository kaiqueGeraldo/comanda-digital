import assert from 'node:assert/strict'
import {spawnSync} from 'node:child_process'
import {setTimeout as sleep} from 'node:timers/promises'
import {lab,id,docker,start,secret,change,provision} from './lab.mjs'

const web=id+'web', image=id+'-web'
const origin='https://web.example.test', publicApi='https://stream.example.test'
const privateHost='api.railway.internal'
const port='3232'

async function healthy(){
 const deadline=performance.now()+60000
 do {
  if(docker('inspect','-f','{{.State.Health.Status}}',web)==='healthy')return
  await sleep(500)
 }while(performance.now()<deadline)
 throw Error('Frontend sem prontidão')
}

await lab(async()=>{
 try {
  docker('build','-t',image,'comanda-digital-frontend')
  await start(8180,'db',['--network-alias',privateHost,'-e','APP_ORIGIN='+origin,'-e','ADMIN_EMAIL','-e','ADMIN_PASSWORD'])
  const admin=await change(process.env.ADMIN_EMAIL,process.env.ADMIN_PASSWORD,secret())
  const password=secret()
  const owner=await provision('probeweb',admin,password)
  docker('run','-d','--name',web,'--network',id+'_default','-p','127.0.0.1::'+port,
   '-e','PORT='+port,'-e','APP_ORIGIN='+origin,'-e','API_URL=http://'+privateHost+':8180',
   '-e','PUBLIC_API_URL='+publicApi,image)
  await healthy()
  assert.equal(docker('exec',web,'id','-u'),'10001')
  assert.equal(docker('exec',web,'id','-g'),'10001')
  assert.equal(docker('exec',web,'node','-e',
   'console.log(Object.keys(process.env).some(k=>/^(DB_|JWT_|ADMIN_|R2_|BACKUP_|DATABASE_URL)/.test(k)))'),'false')
  const base='http://'+docker('port',web,port)
  const get=()=>fetch(base+'/login',{redirect:'manual',signal:AbortSignal.timeout(5000)})
  const post=(route,headers,body)=>fetch(base+'/api/'+route,{method:'POST',headers:{origin,...headers},
   body,redirect:'manual',signal:AbortSignal.timeout(12000)})
  assert.equal((await get()).status,200)
  const login=await post('auth/login',{'Content-Type':'application/json'},
   JSON.stringify({email:'probeweb@example.test',password}))
  assert.equal(login.status,200)
  assert.equal(login.headers.get('cache-control'),'private, no-store')
  const header=login.headers.get('set-cookie')
  assert(header && /; HttpOnly/i.test(header) && /; Secure/i.test(header) && /; SameSite=Lax/i.test(header))
  const cookie=header.split(';')[0]
  assert(/^cd_session=.+/.test(cookie))
  const identity=await login.json()
  assert(identity.role==='OWNER' && !('token' in identity))
  const response=await post('events/tickets',{cookie})
  assert.equal(response.status,201)
  assert.equal(response.headers.get('cache-control'),'private, no-store')
  const {streamUrl,ticket}=await response.json()
  assert(streamUrl===publicApi+'/events/stream' && typeof ticket==='string' && ticket.length===43)
  docker('stop','--time','45',id+'api')
  assert.equal((await get()).status,200)
  const stopped=Date.now()
  for(let attempt=0;attempt<30;attempt++){
   const health=JSON.parse(docker('inspect','-f','{{json .State.Health}}',web))
   if(health.Log.some(item=>Date.parse(item.Start)>=stopped && item.ExitCode===0))break
   assert(attempt<29,'Sonda não passou após parada da API')
   await sleep(500)
  }
  await healthy()
  const logs=spawnSync('docker',['logs',web],{encoding:'utf8',timeout:10000})
  assert.equal(logs.status,0)
  const output=logs.stdout+logs.stderr
  const markers=[password,ticket,admin,owner,cookie.slice('cd_session='.length),process.env.JWT_SECRET,
   process.env.DB_PASSWORD,process.env.ADMIN_PASSWORD]
  assert(!markers.some(value=>output.includes(value)||output.includes(encodeURIComponent(value))))
  assert(!/ticket=|authorization:\s*bearer|set-cookie:|cd_session=/i.test(output))
  console.log('Web 3232, UID/GID 10001, login BFF, cookie, SSE público e saúde sem API OK. Marcadores nos logs: 0')
 }finally{
  try{docker('rm','-f',web)}catch{}
  try{docker('image','rm',image)}catch{}
 }
})

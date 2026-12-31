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

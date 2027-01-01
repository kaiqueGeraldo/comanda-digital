import {execFileSync} from 'node:child_process'
import {readFileSync} from 'node:fs'
import {docker,id,secret} from './lab.mjs'

export function backupLocal(source, directory, build, sql) {
 const image=id+'-backup', network=id+'_default', storage=id+'s3', job=id+'job'
 const run=(args,input)=>execFileSync('docker',args,{input,timeout:240000,stdio:['pipe','pipe','inherit']})
 try {
  docker('build','-t',image,'-f','ops/backup/Dockerfile','.')
  docker('run','-d','--name',storage,'--network',network,'--network-alias','storage','motoserver/moto:5.1.12')
  const cert=run(['run','--rm','--network','none','--entrypoint','sh',image,'-ec',
   'cd /tmp && openssl req -x509 -newkey rsa:2048 -nodes -days 1 -subj /CN=db.railway.internal -addext subjectAltName=DNS:db.railway.internal -keyout server.key -out server.crt 2>/dev/null && tar cf - server.key server.crt'])
  run(['exec','-i','-u','postgres',source,'sh','-ec','cd "$PGDATA" && tar xf - && chmod 600 server.key'],cert)
  sql(source,"alter system set ssl='on'")
  sql(source,'select pg_reload_conf()')
  const password=secret()
  sql(source,"create role backup_reader login password '"+password+"'; "+
   "grant connect on database comanda to backup_reader; grant usage on schema public to backup_reader; "+
   "grant select on all tables in schema public to backup_reader; "+
   "grant select on all sequences in schema public to backup_reader;")
  const ip=docker('inspect','-f','{{range .NetworkSettings.Networks}}{{.IPAddress}}{{end}}',source)
  const ca=Buffer.from(docker('exec',source,'sh','-c','cat "$PGDATA/server.crt"')+'\n').toString('base64')
  const env={...process.env,DATABASE_URL:'postgresql://backup_reader:'+password+'@db.railway.internal/comanda',
   BACKUP_CA_BASE64:ca,BACKUP_BUILD:build}
  execFileSync('docker',['run','-i','--name',job,'--network',network,'--add-host','db.railway.internal:'+ip,
   '-e','DATABASE_URL','-e','BACKUP_CA_BASE64','-e','BACKUP_BUILD','--entrypoint','python3',image,'-I','-u','-'],
   {input:readFileSync('ops/backup/test_local.py'),stdio:['pipe','inherit','inherit'],env,timeout:180000})
  docker('cp',job+':/tmp/recovered',directory)
 } finally {
  for(const name of [job,storage])try{docker('rm','-f',name)}catch{}
  try{docker('image','rm',image)}catch{}
 }
}

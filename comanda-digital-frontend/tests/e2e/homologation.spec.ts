import { operation } from "../../src/operation-contracts";
import { test, expect, type Page } from "@playwright/test";
import { execFileSync, spawn } from "node:child_process";
import { once } from "node:events";
import { randomUUID } from "node:crypto";
import { setTimeout as delay } from "node:timers/promises";
import { change, connect } from "../../../scripts/lab.mjs";
import { seed, begin, finish, command, intercept } from "../../../scripts/journey.mjs";

const db = process.env.CD_DB_ID!;
const api = process.env.CD_API_ID!;
const sqlArgs = ["exec","-i",db,"psql","-XqAt","-U","comanda","-v","ON_ERROR_STOP=1"];
function docker(...args:string[]) {
  return execFileSync("docker",args,{timeout:60000,encoding:"utf8",stdio:["ignore","pipe","pipe"]}).trim();
}
function count(key:string) {
  expect(key).toMatch(/^[a-f0-9-]{36}$/);
  return docker(...sqlArgs,"-c","select count(*) from idempotency_record where response_status is not null and idempotency_key='"+key+"'");
}
type Intent={path:string,key:string,data:object};
async function submit(page:Page,intent:Intent) {
  return page.evaluate(async ({path,key,data})=>{
    const response=await fetch("/api"+path,{method:"POST",body:JSON.stringify(data),
      headers:{"Content-Type":"application/json","Idempotency-Key":key}}).catch(()=>null);
    if(!response)return null;
    return {status:response.status,body:await response.json()};
  },intent);
}
async function rollback(page:Page,intent:Intent) {
  const lock=spawn("docker",sqlArgs,{timeout:20000});
  try {
    const ready=once(lock.stdout,"data",{signal:AbortSignal.timeout(8000)});
    lock.stdin.write("begin; lock table audit_event in share mode; select 1;\n");
    await ready;
    expect((await submit(page,intent))?.status).toBe(503);
  } finally {
    lock.stdin.end("rollback;\n");
    await once(lock,"close",{signal:AbortSignal.timeout(5000)});
  }
  expect(count(intent.key)).toBe("0");
}
async function lose(page:Page,intent:Intent,reload:boolean) {
  const url="**/api"+intent.path;
  // Preparar a intenção sem executar o formulário. A estação faz os dois POSTs.
  const user=await (await page.request.get("/api/auth/me")).json();
  const area=new URL(page.url()).pathname.split("/").pop();
  const slot=["cd4",user.tenantId,user.id,"intent",area,operation(intent.path,"POST")!.name,intent.key].join(":");
  const saved={path:intent.path,body:JSON.stringify(intent.data),key:intent.key};
  await page.evaluate(({slot,saved})=>sessionStorage.setItem(slot,JSON.stringify(saved)),{slot,saved});
  await page.reload();
  const verify=page.locator(".pending button");
  await expect(verify).toBeEnabled();
  let original;
  await page.route(url,async route=>{
    const result=await route.fetch();
    original={status:result.status(),body:await result.json()};
    expect(result.ok(),intent.path+" "+result.status()).toBeTruthy();
    expect(count(intent.key)).toBe("1");
    await route.abort();
  },{times:1});
  const failed=page.waitForEvent("requestfailed",r=>r.headers()["idempotency-key"]===intent.key);
  await verify.click();
  await failed;
  await expect(verify).toBeEnabled();
  expect(await page.evaluate(slot=>sessionStorage.getItem(slot),slot)).toEqual(JSON.stringify(saved));
  if(reload)await page.reload();
  const response=page.waitForResponse(r=>r.request().headers()["idempotency-key"]===intent.key);
  await verify.click();
  const result=await response;
  expect(result.request().method()).toBe("POST");
  expect(new URL(result.url()).pathname).toBe("/api"+intent.path);
  expect(result.request().postData()).toBe(saved.body);
  const replay={status:result.status(),body:await result.json()};
  await expect(verify).toHaveCount(0);
  expect(replay).toEqual(original);
  expect(count(intent.key)).toBe("1");
  return replay.body;
}

async function outages(page:Page) {
  const connected=page.locator(".sync").filter({hasText:/Conectado/});
  await expect(connected).toBeVisible({timeout:45000});
  const reads:number[]=[];
  page.on("request",r=>{if(r.url().includes("/api/orders/tables"))reads.push(Date.now());});
  await page.route("**/events/stream**",r=>r.abort());
  await page.reload();
  await expect(page.locator(".sync").filter({hasText:/Reconectando|Desconectado/})).toBeVisible();
  await expect.poll(()=>reads.length,{timeout:22000}).toBeGreaterThanOrEqual(3);
  await page.context().setOffline(true);
  await expect(page.locator(".sync").filter({hasText:/Desconectado/})).toBeVisible();
  await page.unroute("**/events/stream**");
  await page.context().setOffline(false);
  await expect(connected).toBeVisible({timeout:40000});
  await page.addInitScript(()=>{
    const Native=window.EventSource;
    window.EventSource=class extends Native {
      constructor(url:string|URL,options?:EventSourceInit){
        super(url,options);
        let first=true;
        this.addEventListener("heartbeat",e=>{
          if(first){first=false;document.documentElement.dataset.pulse=String(Date.now());}
          else e.stopImmediatePropagation();
        });
        this.addEventListener("change",e=>e.stopImmediatePropagation());
      }
    };
  });
  await page.reload();
  await expect.poll(()=>page.locator("html").getAttribute("data-pulse")).toBeTruthy();
  const pulse=Number(await page.locator("html").getAttribute("data-pulse"));
  await page.route("**/events/tickets",r=>r.abort());
  await expect(page.locator(".sync").filter({hasText:/Reconectando|Desconectado/})).toBeVisible({timeout:45000});
  expect(Date.now()-pulse).toBeGreaterThanOrEqual(34900);
  await page.unroute("**/events/tickets");
  await expect(connected).toBeVisible({timeout:40000});
}

test("duas lojas, perdas após commit, contingência e reinício",async({browser,baseURL})=>{
  test.setTimeout(780000);
  expect(process.env.COMPOSE_PROJECT_NAME).toMatch(/^cd002-test-[a-f0-9]{32}$/);
  expect(process.env.DB_PASSWORD).toBeUndefined();
  expect(process.env.JWT_SECRET).toBeUndefined();
  for(const container of [db,api])expect(docker("inspect","-f",'{{index .Config.Labels "com.docker.compose.project"}}',container)).toBe(process.env.COMPOSE_PROJECT_NAME);
  const host="http://127.0.0.1:"+process.env.CD_API_PORT;
  connect(host);
  const admin=await change(process.env.ADMIN_EMAIL!,process.env.ADMIN_PASSWORD!,randomUUID());
  const stores=await Promise.all(["alpha","beta"].map(slug=>seed(admin,slug)));
  const pages=new Map<string,Page>();
  const floors:Page[]=[];
  for(const store of stores){
    for(const [role,width,path] of [["WAITER",360,"/salao"],["KITCHEN",820,"/cozinha"],["CASHIER",1280,"/caixa"],["MANAGER",1280,"/gestao/cancelamentos"]] as const){
      const page=await browser.newPage({baseURL,viewport:{width,height:840}});
      const email=role.toLowerCase()+store.slug+"@example.test";
      const login=await page.request.post("/api/auth/login",{headers:{Origin:baseURL!},data:{email,password:store.password}});
      expect(login.ok()).toBeTruthy();
      await page.goto(path);
      pages.set(Reflect.get(store,role),page);
      if(role==="WAITER")floors.push(page);
    }
  }
  const direct=command;
  let reload=false;
  const seen=new Set<string>();
  intercept(async(token:string,path:string,data:{type?:string},key=randomUUID(),status?:number)=>{
    const op=path.split("/").pop()!;
    const name=op==="movements"?data.type!:op;
    if(!["batches","transfers","cancellations","decision","payments","shifts","DEPOSIT","WITHDRAWAL","close"].includes(name)
      || (status && status>=400) || seen.has(name))return direct(token,path,data,key,status);
    const page=pages.get(token)!;
    const intent={path,key,data};
    if(!reload)await rollback(page,intent);
    const result=await lose(page,intent,reload);
    seen.add(name);
    console.log(name,reload?"recarga":"rollback + imediata");
    return result;
  });
  for(const store of stores){
    seen.clear();
    await begin(store);
    await finish(store);
    expect(seen.size).toBe(9);
    reload=true;
  }
  for(const page of floors)await page.goto("/salao");
  await outages(floors[0]);
  for(const [index,signal] of ["TERM","KILL"].entries()){
    const floor=floors[index];
    await floor.getByRole("button",{name:/Mesa 01.*Livre/}).click();
    await floor.locator("dialog[open]").getByRole("button",{name:"Confirmar",exact:true}).click();
    await floor.getByRole("button",{name:/Suco/}).click();
    const cart=floor.getByRole("button",{name:/Ver carrinho/});
    await cart.click();
    await floor.getByLabel("Observação").fill("CD10-rascunho");
    await delay(500);
    const t=Date.now();
    if(signal==="TERM")docker("stop","--time","45",api);
    else docker("kill","--signal=SIGKILL",api);
    const elapsed=Date.now()-t;
    console.log(signal,elapsed);
    docker("start",api);
    if(signal==="TERM")expect(elapsed).toBeLessThan(30000);
    await expect.poll(async()=>fetch(host+"/health").then(r=>r.status).catch(()=>0),{timeout:180000}).toBe(200);
    await floor.reload();
    await cart.click();
    await expect(floor.getByLabel("Observação")).toHaveValue("CD10-rascunho");
    await floor.keyboard.press("Escape");
    for(const device of floors)await expect(device.locator(".sync")).toHaveText(/Conectado/,{timeout:45000});
  }

  for(const page of pages.values())await page.context().close();
});

import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { NextRequest } from "next/server";
import { POST } from "../src/app/api/[...path]/route";
import { decimal, localized } from "../src/app/gestao/model";
import { proxy } from "../src/proxy";

const origin="http://localhost:3100";
const id="12345678-1111-2222-3333-123456789abc";
const api=vi.fn();
beforeEach(()=>{
  vi.stubEnv("API_URL","http://api");
  vi.stubEnv("APP_ORIGIN",origin);
  vi.stubGlobal("fetch",api.mockReset());
});
afterEach(()=>{vi.unstubAllGlobals();vi.unstubAllEnvs();});

function request(path:string,method="GET",body?:string,source=origin,type="application/json") {
  return POST(new NextRequest(origin+"/api/store/"+path,{method,body,
    headers:{origin:source,cookie:"cd_session=server","Content-Type":type,Authorization:"Bearer ignored","X-Tenant-Id":id}}));
}

it("encaminha a categoria e a situação juntas na lista de produtos",async()=>{
  const path="products?categoryId="+id+"&active=true";
  api.mockResolvedValueOnce(Response.json({items:[],page:0,size:20,totalElements:0}));
  expect((await request(path)).status).toBe(200);
  expect(api).toHaveBeenCalledWith("http://api/store/"+path,expect.objectContaining({method:"GET"}));
});

it("interrompe a leitura do logout no primeiro byte e preserva a sessão",async()=>{
  const cancel=vi.fn();
  const pull=vi.fn((controller:ReadableStreamDefaultController<Uint8Array>)=>{
    if (pull.mock.calls.length>1) throw new Error("Leitura além do primeiro byte");
    controller.enqueue(Uint8Array.of(32));
  });
  const options={method:"POST",headers:{origin,cookie:"cd_session=server"},duplex:"half" as const,
    body:new ReadableStream({pull,cancel},{highWaterMark:0})};
  const req=new NextRequest(origin+"/api/auth/logout",options);
  const buffer=vi.spyOn(req,"text");
  const result=await POST(req);
  expect(result.status).toBe(400);
  expect(buffer).not.toHaveBeenCalled();
  expect(pull).toHaveBeenCalledOnce();
  expect(cancel).toHaveBeenCalledOnce();
  expect(result.headers.has("set-cookie")).toBe(false);
  expect(api).not.toHaveBeenCalled();
});

it("converte decimais localizados sem ponto flutuante",()=>{
  for (const [input,expected] of Object.entries({"12":"12.00","12,5":"12.50","12,50":"12.50",
    "1.234,50":"1234.50","0000,01":"0.01","999.999.999.999,99":"999999999999.99"})) {
    expect(decimal(input)).toBe(expected);
    expect(decimal(localized(expected))).toBe(expected);
  }
  for (const value of ["","1,234","1.23","12,500"," 12","-1","1e2","1.23.456","1,","1.234,555"])
    expect(decimal(value)).toBeNull();
});

it("nega localmente rota, mídia, tamanho, método, origem e contratos inválidos",async()=>{
  for (const method of ["POST","PUT","PATCH"]) for (const source of ["",origin+".example"]) {
    const path=method==="POST"?"tables":"tables/"+id+(method==="PATCH"?"/status":"");
    expect((await request(path,method,"{}",source)).status).toBe(403);
  }
  for (const path of ["team/"+id+"%2Fstatus","team/"+id+"%2E","settings/x","orders","products/1","tables/"+id+"/other"])
    expect((await request(path)).status).toBe(404);
  for (const path of ["tables?active=True","products?categoryId=123","team?page=0&page=1","settings?tenantId=x","categories?size=101"])
    expect((await request(path)).status).toBe(400);
  expect((await request("categories","DELETE")).status).toBe(405);
  expect((await request("categories","POST","{}",origin,"text/plain")).status).toBe(415);
  for (const body of ['{"name":null}','{"name":"C","tenantId":"X"}','{"name":"C"}{}',"[]"])
    expect((await request("categories","POST",body)).status).toBe(400);
  expect((await request("categories","POST",JSON.stringify({name:"A".repeat(16385)}))).status).toBe(413);
  for (const version of [-1,"1",false,null,1.2,Number.MAX_SAFE_INTEGER+1])
    expect((await request("tables/"+id+"/status","PATCH",JSON.stringify({version,active:true}))).status).toBe(400);
  expect(api).not.toHaveBeenCalled();
});

it("preserva os tokens originais e limita os campos e erros",async()=>{
  const raw='{"version":1.0, "active":false,"active":true}';
  for (const code of ["CATEGORY_INACTIVE","ACCOUNT_CONFLICT","TABLE_CONFLICT","CATEGORY_CONFLICT","PRODUCT_CONFLICT","NOT_FOUND","STALE_VERSION"]) {
    const status=code==="NOT_FOUND"?404:409;
    api.mockResolvedValueOnce(Response.json({code,message:"private",fields:{price:"private",token:"private"}},{status}));
    const response=await request("tables/"+id+"/status","PATCH",raw);
    expect(response.status).toBe(status);
    expect(response.headers.get("cache-control")).toBe("private, no-store");
    expect(response.headers.has("set-cookie")).toBe(false);
    const body=await response.json();
    expect(body.code).toBe(code);
    expect(body.fields).toEqual({price:"Confira este campo."});
    expect(body.message).not.toContain("private");
    expect(api.mock.lastCall?.[1]).toMatchObject({body:raw,method:"PATCH",redirect:"error",
      headers:{Authorization:"Bearer server","Content-Type":"application/json"}});
    expect(api.mock.lastCall?.[1].headers).not.toHaveProperty("X-Tenant-Id");
  }
});

it("projeta detalhes e listas, trata upstream incompatível sem apagar cookie",async()=>{
  const row={id,name:"Ana",email:"a@example.test",role:"OWNER",active:true,version:1};
  const privateRow={...row,hash:"private"};
  api.mockResolvedValueOnce(Response.json(privateRow))
    .mockResolvedValueOnce(Response.json({items:[privateRow],page:0,size:1,totalElements:1}))
    .mockResolvedValueOnce(Response.json({name:"private"})).mockRejectedValueOnce(new Error());
  expect(await (await request("team/"+id)).json()).toEqual(row);
  expect((await (await request("team?size=1")).json()).items).toEqual([row]);
  for (let i=0;i<2;i++) {
    const result=await request("team/"+id);
    expect(result.status).toBe(503);
    expect(result.headers.has("set-cookie")).toBe(false);
  }
});

it("proxy distingue expiração, troca obrigatória, timeout e negação antes do streaming",async()=>{
  const req=new NextRequest(origin+"/gestao",{headers:{cookie:"cd_session=test"}});
  api.mockResolvedValueOnce(new Response(null,{status:401}))
    .mockResolvedValueOnce(Response.json({role:"ADMIN",mustChangePassword:true}))
    .mockRejectedValueOnce(new Error()).mockResolvedValueOnce(new Response(null,{status:503}))
    .mockResolvedValueOnce(Response.json({role:"ADMIN",name:"private",mustChangePassword:false}));
  expect((await proxy(req)).headers.get("location")).toBe(origin+"/login");
  expect((await proxy(req)).headers.get("location")).toBe(origin+"/alterar-senha");
  for (let i=0;i<2;i++) {
    const retry=await proxy(req);
    expect(retry.status).toBe(503);
    expect(retry.headers.get("cache-control")).toBe("private, no-store");
    expect(retry.headers.has("set-cookie")).toBe(false);
    expect(await retry.text()).toContain("Tentar novamente");
  }
  const denied=await proxy(req);
  expect(denied.status).toBe(403);
  expect(denied.headers.get("cache-control")).toBe("private, no-store");
  expect(await denied.text()).not.toContain("private");
});

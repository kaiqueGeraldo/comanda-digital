import { NextRequest } from "next/server";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { GET, POST } from "../src/app/api/[...path]/route";

const origin = "http://localhost:3100";
const fetchApi = vi.fn();
const identity = { id: "1", name: "Ana", email: "a@example.test", tenantId: null, tenantName: null, role: "ADMIN", mustChangePassword: true };

function request(path: string, method = "POST", source = origin, cookie = "", payload?: object) {
  const route = method === "GET" ? GET : POST;
  return route(new NextRequest(origin + "/api/" + path, {
    method, headers: { ...(source ? { origin: source } : {}), cookie, Authorization: "Bearer browser", "Content-Type":"application/json" },
    body: method === "GET" ? undefined : JSON.stringify(payload ?? (path === "auth/logout" ? undefined
      : { email: identity.email, password: "test-only" })),
  }));
}

beforeEach(() => {
  vi.stubEnv("API_URL", "http://api");
  vi.stubEnv("APP_ORIGIN", origin);
  vi.stubGlobal("fetch", fetchApi.mockReset());
});
afterEach(() => { vi.unstubAllGlobals(); vi.unstubAllEnvs(); });

it("separa o REST privado do SSE público no Railway", async () => {
  const app = "https://loja.example.test";
  const rest = "http://api.railway.internal:8180";
  vi.stubEnv("APP_ORIGIN", app);
  vi.stubEnv("API_URL", rest);
  const issue = () => POST(new NextRequest(app + "/api/events/tickets", {
    method: "POST", headers: { origin: app, cookie: "cd_session=session" },
  }));
  for (const url of [undefined, rest, "https://api.railway.internal", "http://localhost:8180"]) {
    vi.stubEnv("PUBLIC_API_URL", url);
    expect((await issue()).status).toBe(503);
  }
  vi.stubEnv("PUBLIC_API_URL", "https://stream.example.test");
  vi.stubEnv("APP_ORIGIN", "http://loja.example.test");
  expect((await issue()).status).toBe(503);
  vi.stubEnv("APP_ORIGIN", app);
  expect(fetchApi).not.toHaveBeenCalled();
  fetchApi.mockResolvedValueOnce(Response.json({
    ticket: "A".repeat(43), expiresAt: new Date(Date.now()+30000).toISOString(),
  }, {status:201}));
  const result = await issue();
  expect((await result.json()).streamUrl).toBe("https://stream.example.test/events/stream");
  expect(fetchApi.mock.calls[0][0]).toBe(rest + "/events/tickets");
});

it("nega origem, rota, método e ausência de cookie antes da API", async () => {
  for (const path of ["auth/login","auth/change-password","auth/logout"]) {
    for (const source of ["", origin + ".example", "null"]) {
      expect((await request(path, "POST", source)).status).toBe(403);
    }
  }
  expect((await request("health", "GET")).status).toBe(404);
  expect((await request("auth/me", "POST")).status).toBe(405);
  expect((await request("auth/me", "GET")).status).toBe(401);
  expect(fetchApi).not.toHaveBeenCalled();
});

it("filtra os dois sentidos e protege o cookie em produção", async () => {
  vi.stubEnv("NODE_ENV", "production");
  const expiresAt = Math.floor(Date.now()/1000) + 300;
  fetchApi.mockResolvedValue(Response.json({ identity: { ...identity, hash: "private" }, token: "private", expiresAt }));
  const res = await request("auth/login");
  expect(await res.json()).toEqual(identity);
  expect(res.headers.get("cache-control")).toContain("no-store");
  expect(res.cookies.get("cd_session")).toMatchObject({ httpOnly: true, secure: true, path: "/", sameSite: "lax",
    expires: new Date(expiresAt*1000) });
  const options = fetchApi.mock.calls[0][1];
  expect(options.headers.Authorization).toBeUndefined();
  expect(JSON.parse(options.body)).not.toHaveProperty("tenantId");
});

it("usa apenas o bearer do cookie e limpa na falha da saída", async () => {
  fetchApi.mockRejectedValue(new Error("private"));
  const res = await request("auth/logout", "POST", origin, "cd_session=server");
  expect(fetchApi.mock.calls[0][1].headers.Authorization).toBe("Bearer server");
  expect(res.cookies.get("cd_session")?.value).toBe("");
  expect(res.status).toBe(503);
  expect(await res.text()).not.toContain("private");
});

it("descarta cookie vencido e não encaminha query", async () => {
  fetchApi.mockResolvedValue(new Response(null, { status:401 }));
  const res = await request("auth/me?tenantId=other", "GET", "", "cd_session=old");
  expect(fetchApi.mock.calls[0][0]).toBe("http://api/auth/me");
  expect(res.status).toBe(401);
  expect(res.cookies.get("cd_session")?.value).toBe("");
});

it.each([204, 401])("troca de senha filtra a entrada e expira o cookie em %i", async status => {
  fetchApi.mockResolvedValue(new Response(null, { status }));
  const passwords = { currentPassword: "current", newPassword: "replacement" };
  const res = await request("auth/change-password", "POST", origin, "cd_session=server",
    passwords);
  const [url, options] = fetchApi.mock.calls[0];
  expect(url).toBe("http://api/auth/change-password");
  expect(options.headers.Authorization).toBe("Bearer server");
  expect(JSON.parse(options.body)).toEqual(passwords);
  expect(res.status).toBe(status);
  expect(res.cookies.get("cd_session")).toMatchObject({ value: "", expires: new Date(0) });
  if (status === 401) expect((await res.json()).code).toBe("INVALID_SESSION");
  else expect(await res.text()).toBe("");
});

it("saída confirmada expira o cookie e não envia payload", async () => {
  fetchApi.mockResolvedValue(new Response(null, { status: 204 }));
  const res = await request("auth/logout", "POST", origin, "cd_session=server");
  expect(res.status).toBe(204);
  expect(res.cookies.get("cd_session")).toMatchObject({ value: "", expires: new Date(0) });
  expect(fetchApi.mock.calls[0][1].body).toBeUndefined();
});

it.each(["http://api/", "http://api///"])("normaliza %s e entrega somente a identidade sem cache", async base => {
  vi.stubEnv("API_URL", base);
  fetchApi.mockResolvedValue(Response.json({ ...identity, token: "private", passwordHash: "private" }));
  const res = await request("auth/me", "GET", "", "cd_session=server");
  expect(fetchApi.mock.calls[0][0]).toBe("http://api/auth/me");
  expect(fetchApi.mock.calls[0][1]).toMatchObject({ method: "GET", cache: "no-store" });
  expect(res.status).toBe(200);
  expect(res.headers.get("cache-control")).toContain("no-store");
  expect(await res.json()).toEqual(identity);
});

it("preserva erro interno sem expor detalhes da API", async () => {
  fetchApi.mockResolvedValue(new Response("private", { status: 500 }));
  const res = await request("auth/me", "GET", "", "cd_session=server");
  expect(res.status).toBe(500);
  expect(await res.json()).toEqual({ code: "INTERNAL_ERROR", message: "Erro interno. Tente novamente." });
});

const id = "01234567-1234-1234-1234-123456789abc";
const endpoint = "admin/tenants/" + id;
const session = "cd_session=server";

it("preserva o 415 da API com a mensagem pública de formato inválido", async () => {
  fetchApi.mockResolvedValueOnce(Response.json({ code:"UNSUPPORTED_MEDIA_TYPE", message:"private" }, { status:415 }));
  const response = await request("auth/login");
  expect(response.status).toBe(415);
  expect(await response.json()).toEqual({ code:"UNSUPPORTED_MEDIA_TYPE", message:"Envie os dados em JSON." });
});

it("consulta o resumo por GET e projeta somente os totais", async () => {
  const totals = { totalTenants:3, activeTenants:2, inactiveTenants:1 };
  fetchApi.mockResolvedValueOnce(Response.json({ ...totals, internal:"private" }));
  const response = await request("admin/summary", "GET", "", session);
  expect(response.status).toBe(200);
  expect(await response.json()).toEqual(totals);
  expect(fetchApi).toHaveBeenCalledWith("http://api/admin/summary", expect.objectContaining({ method:"GET" }));
});

it("rejeita parâmetros extras no resumo antes de chamar a API", async () => {
  const response = await request("admin/summary?page=0", "GET", "", session);
  expect(response.status).toBe(400);
  expect((await response.json()).code).toBe("VALIDATION_ERROR");
  expect(fetchApi).not.toHaveBeenCalled();
});

it("rejeita corpo não vazio na saída sem encerrar a sessão", async () => {
  const response = await request("auth/logout", "POST", origin, session, { role:"ADMIN" });
  expect(response.status).toBe(400);
  expect((await response.json()).code).toBe("VALIDATION_ERROR");
  expect(response.cookies.get("cd_session")).toBeUndefined();
  expect(fetchApi).not.toHaveBeenCalled();
});

const details = { name:"Teste",displayName:"Teste",slug:"teste",timezone:"America/Manaus" };
const owner = { name:"Ana", email:"a@example.test", temporaryPassword:"sentinel-password" };
const unit = { ...details,id,active:true,version:0,createdAt:"now",updatedAt:"now" };
const mutations = [
  ["POST","admin/tenants",{...details,owner}],
  ["PUT",endpoint,{...details,version:0}],
  ["PATCH",endpoint+"/status",{active:false,version:0}],
] as const;

it("reconstrói cada comando, exige origem exata e projeta campos públicos", async () => {
  for (const [method,path,body] of mutations) {
    for (const source of ["", origin+".evil"])
      expect((await request(path,method,source,session,body)).status).toBe(403);
    expect((await request(path,method,origin,session,{...body,role:"ADMIN"})).status).toBe(400);
    expect((await request(path,"DELETE",origin,session)).status).toBe(405);
    expect(fetchApi).not.toHaveBeenCalled();
    fetchApi.mockResolvedValueOnce(Response.json({...unit,owner,token:"private"},{status:method==="POST"?201:200}));
    const response = await request(path,method,origin,session,body);
    expect(await response.json()).toEqual(unit);
    expect(response.headers.get("cache-control")).toBe("private, no-store");
    const [url,options] = fetchApi.mock.calls[0];
    expect(url).toEqual("http://api/"+path);
    expect(options).toMatchObject({method,redirect:"error",cache:"no-store"});
    expect(options.headers).toEqual({Authorization:"Bearer server","Content-Type":"application/json"});
    expect(JSON.stringify(JSON.parse(options.body)) === JSON.stringify(body)).toBe(true);
    fetchApi.mockReset();
  }
});

it("recusa segmentos ambíguos, coerções e paginação inválida sem chamar a API", async () => {
  for (const key of ["1-2-3-4-5",id+"%2f",id+"%2E",id+"x",id+"/other"])
    expect((await request("admin/tenants/"+key,"PUT",origin,session)).status).toBe(404);
  for (const query of ["size=1&size=1","tenantId=x","page=21474837","size=101","size=0","page=1.5"])
    expect((await request("admin/tenants?"+query,"GET",origin,session)).status).toBe(400);
  for (const data of [{active:"false",version:0},{active:false,version:"0"},{active:0,version:0},{version:1}])
    expect((await request(endpoint+"/status","PATCH",origin,session,data)).status).toBe(400);
  for (const data of [{...details,owner:{...owner,role:"ADMIN"}},{...details,name:1,owner}])
    expect((await request("admin/tenants","POST",origin,session,data)).status).toBe(400);
  expect((await request("auth/login","POST",origin,"",{email:"a",password:"b",role:"x"})).status).toBe(400);
  expect(fetchApi).not.toHaveBeenCalled();
});

it("pagina, preserva sessão em conflitos e não ecoa detalhes nem os registra", async () => {
  const log = vi.spyOn(console,"error");
  try {
    fetchApi.mockResolvedValueOnce(Response.json({items:[{...unit,owner}],page:1,size:1,totalElements:2,token:"private"}));
    const result = await request("admin/tenants?page=1&size=1","GET",origin,session);
    expect(await result.json()).toEqual({items:[unit],page:1,size:1,totalElements:2});
    expect(fetchApi.mock.calls[0][0]).toBe("http://api/admin/tenants?page=1&size=1");
    for (const [status,code] of [[403,"FORBIDDEN"],[409,"TENANT_CONFLICT"],[503,"UNAVAILABLE"]] as const) {
      fetchApi.mockResolvedValueOnce(Response.json({code,message:owner.temporaryPassword},{status}));
      const response = await request("admin/tenants","POST",origin,session,{...details,owner});
      expect(response.status).toBe(status);
      expect(response.headers.get("cache-control")).toContain("no-store");
      expect(response.cookies.get("cd_session")).toBeUndefined();
      expect((await response.text()).includes(owner.temporaryPassword)).toBe(false);
    }
    expect(log).not.toHaveBeenCalled();
  } finally { log.mockRestore(); }
});

it("valida a origem pública em execução antes de emitir e preserva cookie e Retry-After", async()=>{
  vi.stubEnv("NODE_ENV","production");
  vi.stubEnv("API_URL","http://127.0.0.1:8180");
  vi.stubEnv("PUBLIC_API_URL",undefined);
  const issue=(source=origin,body?:string,query="")=>POST(new NextRequest(origin+"/api/events/tickets"+query,{
    method:"POST",body,headers:{...(source?{origin:source}:{}),cookie:"cd_session=session"},
  }));
  for(const source of ["","null",origin+", "+origin]){
    const res=await issue(source);
    expect(res.status).toBe(403);
    expect((await res.json()).code).toBe("INVALID_ORIGIN");
  }
  expect((await issue(origin,"{}")).status).toBe(400);
  expect((await issue(origin,undefined,"?extra")).status).toBe(400);
  const external="https://web.example.test";
  vi.stubEnv("APP_ORIGIN",external);
  for(const url of [undefined,"","http://api.example.test","https://u@api","https://api/path","https://api?x","https://api#x"]){
    vi.stubEnv("PUBLIC_API_URL",url);
    expect((await issue(external)).status).toBe(503);
  }
  expect(fetchApi).not.toHaveBeenCalled();
  vi.stubEnv("APP_ORIGIN",origin);
  for(const url of [undefined,"http://[::1]:8100","https://api.example.test"]){
    vi.stubEnv("PUBLIC_API_URL",url);
    const data={ticket:"A".repeat(43),expiresAt:new Date(Date.now()+30000).toISOString()};
    fetchApi.mockResolvedValueOnce(Response.json(data,{status:201}));
    const response=await issue();
    expect(response.status).toBe(201);
    expect(await response.json()).toEqual({...data,streamUrl:(url??"http://127.0.0.1:8180")+"/events/stream"});
    expect(response.headers.get("cache-control")).toContain("no-store");
  }
  for(const value of ["5","0","-3","bad"]){
    fetchApi.mockResolvedValueOnce(Response.json({code:"EVENT_LIMIT_REACHED"},{status:429,headers:{"Retry-After":value}}));
    const res=await issue();
    expect(res.status).toBe(429);
    expect(res.headers.get("Retry-After")).toBe(value==="5"?"5":null);
    expect(res.headers.has("set-cookie")).toBe(false);
  }
});

it("relatórios verificam a sessão antes da query e preservam cookie na indisponibilidade",async()=>{
  const get=(query="page=0&")=>request("reports/products?"+query,"GET",origin,"cd_session=server");
  for(const [status,expected] of [[401,401],[500,503],[204,503]]){
    fetchApi.mockResolvedValueOnce(new Response(null,{status}));
    const res=await get();
    expect(res.status).toBe(expected);
    expect(res.cookies.has("cd_session")).toBe(expected===401);
    expect(res.headers.get("cache-control")).toContain("no-store");
  }
  for(const role of ["ADMIN","WAITER","CASHIER","KITCHEN","MANAGER","OWNER"]){
    fetchApi.mockResolvedValueOnce(Response.json({...identity,role,mustChangePassword:false}));
    expect((await get()).status).toBe(["MANAGER","OWNER"].includes(role)?400:403);
  }
  fetchApi.mockResolvedValueOnce(Response.json(identity));
  expect((await (await get()).json()).code).toBe("PASSWORD_CHANGE_REQUIRED");
  fetchApi.mockResolvedValueOnce(Response.json({...identity,role:"OWNER",mustChangePassword:false}))
    .mockResolvedValueOnce(Response.json({items:[]}));
  expect((await get("page=0")).status).toBe(503);
  expect(fetchApi.mock.calls.at(-1)?.[1].headers).toEqual({Authorization:"Bearer server"});
  expect((await request("reports/orders","POST")).status).toBe(405);
  expect((await request("reports/unknown","GET")).status).toBe(404);
});

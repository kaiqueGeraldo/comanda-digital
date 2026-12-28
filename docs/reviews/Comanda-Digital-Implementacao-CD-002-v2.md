# CD-002 · Revisão das ressalvas da implementação · v2

Revise em pt-BR somente os seis arquivos ajustados após a aprovação com ressalvas do CD-002. Verifique se as correções e os testes cobrem os pontos abaixo sem introduzir regressões. Mantenha o escopo do CD-002 e as decisões de arquitetura já aprovadas.

## Decisões fechadas

- Sugerir somente fusos com barra que não comecem por Etc/ ou SystemV/. Associar o título do diálogo à própria instância com useId.
- Preservar o status 415 e o código UNSUPPORTED_MEDIA_TYPE com mensagem pública fixa. Consultar o resumo sem parâmetros. Rejeitar query extra no resumo e corpo não vazio no logout com 400 antes de chamar a API.
- Verificar 409 TENANT_CONFLICT na edição com slug ocupado. Executar o teste de volume por último na classe AdministrationTest. Exibir a porta efetivamente configurada no diagnóstico de partida.

## Questões em aberto e parecer solicitado

Há algum cenário em que um desses testes passe mesmo com a respectiva regressão? A execução remota do workflow ainda está pendente. Diferencie lacunas de teste de defeitos demonstráveis. Ordene os achados por gravidade e indique arquivo, trecho, evidência, impacto e recomendação mínima. Conclua com parecer de aprovação, aprovação com ressalvas ou bloqueio.

---

## Verificação local em 28/12/2026

| Etapa | Executados | Aprovados | Resultado |
| --- | ---: | ---: | --- |
| mvnw clean verify | 19 | 19 | 6 classes, 0 falhas, 0 erros e 0 ignorados |
| npm run lint | — | — | Saída 0 |
| npm run typecheck | — | — | Saída 0 |
| npm test | 31 | 31 | Vitest, 4 de 4 arquivos aprovados |
| npm run build | — | — | Saída 0, 6 de 6 páginas estáticas geradas |
| .\testar-e2e.ps1 | 1 | 1 | Playwright, uma jornada em 360 e 1280 px |

Total local de 51 testes executados e 51 aprovados. Lint, verificação de tipos e build são etapas sem contagem de testes. O relatório Surefire confirmou plansAndIsolationOfLocks na última posição dos oito testes de AdministrationTest. A nova asserção de PUT integra lifecycleAndIsolation. O Vitest ganhou quatro casos no BFF e um no editor.

## Arquivos da revisão pontual

Cada bloco preserva o conteúdo original do arquivo local. O SHA-256 identifica os bytes da entrega.

### comanda-digital-frontend/src/app/admin/editor.tsx

SHA-256 902D283C382C12370F0F5B0A86267536089C9E2654E0F425531CA55B53AA478E

~~~~~~
"use client";

import { type FormEvent, useEffect, useId, useRef, useState } from "react";
import type { Tenant } from "../../contracts";
import { Submit } from "../../components";

export type Operation = { type:"create"; unit?: undefined } | { type:"edit" | "status"; unit: Tenant };
type Problem = { code:string; message:string; fields?:Record<string,string> };
const zones = Intl.supportedValuesOf("timeZone").filter(zone =>
  zone.includes("/") && !zone.startsWith("Etc/") && !zone.startsWith("SystemV/"));

export function Editor({ action, cancel, refresh }: {
  action: Operation; cancel: () => void; refresh: (message?:string) => void;
}) {
  const dialog = useRef<HTMLDialogElement>(null);
  const titleId = useId();
  const lock = useRef(false);
  const [busy, setBusy] = useState(false);
  const [failure, setFailure] = useState<Problem>();
  const { type, unit } = action;
  const status = type === "status";
  const verb = status ? unit.active ? "Desativar" : "Ativar" : type === "create" ? "Cadastrar" : "Editar";
  const reload = failure && ["STALE_VERSION","INVALID_TRANSITION","UNCERTAIN","TENANT_NOT_FOUND"].includes(failure.code);

  useEffect(() => {
    const element = dialog.current!;
    element.showModal();
    return () => element.close();
  }, []);

  useEffect(() => {
    if (busy || !failure) return;
    const root = dialog.current!;
    const inputs = Array.from(root.querySelectorAll<HTMLInputElement>("input:enabled"));
    const invalid = inputs.find(input => failure.fields?.[input.name]);
    (invalid ?? root.querySelector<HTMLElement>('[role="alert"]'))?.focus();
  }, [failure, busy]);

  function clearPassword() {
    const password = dialog.current?.querySelector<HTMLInputElement>('input[type="password"]');
    if (password) password.value = "";
  }
  function close() {
    if (lock.current) return;
    clearPassword();
    dialog.current?.close();
    if (reload) refresh();
    else cancel();
  }
  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (lock.current || reload) return;
    const form = event.currentTarget;
    const fields = Object.fromEntries(new FormData(form));
    const details = { name:fields.name, displayName:fields.displayName, slug:fields.slug, timezone:fields.timezone };
    const body = status ? { active:!unit.active, version:unit.version }
      : unit ? { ...details, version:unit.version }
      : { ...details, owner:{ name:fields["owner.name"], email:fields["owner.email"],
          temporaryPassword:fields["owner.temporaryPassword"] } };
    lock.current = true;
    setBusy(true);
    setFailure(undefined);
    try {
      const response = await fetch("/api/admin/tenants" + (unit ? "/" + unit.id : "") + (status ? "/status" : ""), {
        method:status ? "PATCH" : unit ? "PUT" : "POST",
        headers:{ "Content-Type":"application/json" }, body:JSON.stringify(body),
      });
      if (response.status === 401) return location.replace("/login");
      if (response.status === 403) return location.reload();
      if (response.ok) {
        clearPassword();
        dialog.current?.close();
        refresh(status ? unit.active ? "Unidade desativada." : "Unidade ativada."
          : unit ? "Unidade atualizada." : "Unidade cadastrada.");
        return;
      }
      if (response.status >= 500) throw new Error();
      const problem: Problem = await response.json();
      setFailure(problem);
    } catch {
      clearPassword();
      setFailure({code:"UNCERTAIN",message:"Resultado incerto. Recarregue os dados antes de tentar novamente."});
    } finally {
      lock.current = false;
      setBusy(false);
    }
  }

  function field(name:string, label:string, value = "", kind = "text") {
    const error = failure?.fields?.[name];
    return <div>
      <label htmlFor={name}>{label}</label>
      <input id={name} name={name} type={kind} defaultValue={value} required
        list={name === "timezone" ? "zones" : undefined}
        autoComplete={kind === "password" ? "new-password" : "off"}
        aria-invalid={!!error} aria-describedby={error ? name+"-error" : undefined} />
      {error && <p className="error" id={name+"-error"}>{error}</p>}
    </div>;
  }

  return <dialog ref={dialog} className="editor" aria-labelledby={titleId}
    onCancel={e => { e.preventDefault(); close(); }}>
    <h2 id={titleId}>{verb} unidade</h2>
    <form method="post" noValidate onSubmit={submit}>
      {status ? <p>{verb} <strong>{unit.displayName}</strong>?
        {unit.active && " Todos perderão o acesso e precisarão entrar novamente após a reativação."}</p> : <>
        <fieldset disabled={busy || reload}>
          <legend>Unidade</legend>
          {field("name","Nome cadastral",unit?.name)}
          {field("displayName","Nome de exibição",unit?.displayName)}
          {field("slug","Slug",unit?.slug)}
          {field("timezone","Fuso horário",unit?.timezone ?? "America/Sao_Paulo")}
          <datalist id="zones">{zones.map(zone => <option key={zone} value={zone} />)}</datalist>
        </fieldset>
        {!unit && <fieldset disabled={busy || reload}>
          <legend>Primeiro proprietário</legend>
          {field("owner.name","Nome do proprietário")}
          {field("owner.email","E-mail do proprietário","","email")}
          {field("owner.temporaryPassword","Senha temporária","","password")}
          <p>Use pelo menos 8 caracteres e até 72 bytes. A troca será obrigatória no primeiro acesso.</p>
        </fieldset>}
      </>}
      {failure && <p className="error" role="alert" tabIndex={-1}>{failure.message}</p>}
      <div className="actions">
        {reload ? <button type="button" className="primary" onClick={close}>Recarregar dados</button> : <>
          <button type="button" disabled={busy} onClick={close}>Cancelar</button>
          <Submit busy={busy}>{status ? "Confirmar" : "Salvar"}</Submit>
        </>}
      </div>
    </form>
  </dialog>;
}

~~~~~~

### comanda-digital-frontend/src/app/api/[...path]/route.ts

SHA-256 9F0AA0A979A23790684726728C011665CF7F2FB486855704D6A24C62E204A958

~~~~~~
import { NextRequest, NextResponse } from "next/server";
import { backend, cookieName, identity } from "../../../session";
import { allowed, list, pagination, payload, summary, tenant } from "../../../contracts";

const headers = { "Cache-Control": "private, no-store" };
const problem = (status: number, code: string, message: string, fields?: Record<string, string>) =>
  NextResponse.json({ code, message, fields }, { status, headers });

function cookie(response: NextResponse, value = "", expiresAt = 0) {
  response.cookies.set(cookieName, value, {
    httpOnly: true, secure: process.env.NODE_ENV === "production",
    sameSite: "lax", path: "/", expires: new Date(expiresAt * 1000),
  });
  return response;
}

const messages = new Map([
  ["UNSUPPORTED_MEDIA_TYPE", "Envie os dados em JSON."],
  ["FORBIDDEN","Acesso negado."], ["PASSWORD_CHANGE_REQUIRED","Altere sua senha."],
  ["TENANT_NOT_FOUND","Unidade não encontrada."], ["TENANT_CONFLICT","Não foi possível usar esses dados. Revise o cadastro."],
  ["INVALID_TRANSITION","A unidade já está nessa situação."],
  ["STALE_VERSION","A unidade foi alterada. Recarregue os dados para continuar."],
  ["VALIDATION_ERROR","Confira os dados informados."], ["INVALID_CREDENTIALS","E-mail ou senha inválidos."],
]);

async function failure(response: Response) {
  if (response.status === 500) return problem(500, "INTERNAL_ERROR", "Erro interno. Tente novamente.");
  if (response.status >= 500) throw new Error();
  const { code, fields } = await response.json();
  const message = messages.get(code);
  if (!message) throw new Error();
  const safe = fields && Object.fromEntries(Object.keys(fields)
    .filter(key => /^(email|password|currentPassword|newPassword|name|displayName|slug|timezone|owner\.(name|email|temporaryPassword))$/.test(key))
    .map(key => [key, key === "currentPassword" ? "Confira a senha atual." : "Confira este campo."]));
  return problem(response.status, code, message, safe);
}

async function route(req: NextRequest) {
  const path = req.nextUrl.pathname.slice(4);
  const method = req.method;
  const methods = allowed(path);
  if (!methods) return problem(404, "NOT_FOUND", "Rota desconhecida.");
  if (!methods.includes(method)) return problem(405, "METHOD_NOT_ALLOWED", "Método não permitido.");
  const origin = process.env.APP_ORIGIN;
  if (method !== "GET" && (!origin || req.headers.get("origin") !== origin))
    return problem(403, "INVALID_ORIGIN", "Origem inválida.");

  const login = path === "/auth/login";
  const logout = path === "/auth/logout";
  const token = login ? undefined : req.cookies.get(cookieName)?.value;
  const invalid = () => cookie(problem(401, "INVALID_SESSION", "Sessão inválida. Entre novamente."));
  const unconfirmed = () => cookie(problem(503, "LOGOUT_UNCONFIRMED",
    "Sessão local removida. Não foi possível confirmar a saída nos outros dispositivos."));
  if (!login && !token) return logout ? unconfirmed() : invalid();

  const bad = () => problem(400, "VALIDATION_ERROR", "Dados inválidos.");
  const params = req.nextUrl.searchParams;
  const query = path === "/admin/tenants" && method === "GET" ? pagination(params) : "";
  if (query === null || (path.startsWith("/admin/") && !query && params.size)) return bad();
  let body;
  if (logout && req.body && (await req.text()).length) return bad();
  if (method !== "GET" && !logout) {
    const data = payload(path, method, await req.json().catch(() => null));
    if (!data) return bad();
    body = data;
  }

  try {
    const response = await backend(method, path + query, token, body);
    if (logout && response.status !== 204) return unconfirmed();
    if (response.status === 401 && !login) return invalid();
    if (!response.ok) return await failure(response);
    if (logout || path === "/auth/change-password") {
      if (response.status !== 204) throw new Error();
      return cookie(new NextResponse(null, { status: 204, headers }));
    }
    const data = await response.json();
    if (path === "/auth/me") return NextResponse.json(identity(data), { headers });
    if (login) {
      if (!data.token || !(data.expiresAt > Date.now() / 1000)) throw new Error();
      return cookie(NextResponse.json(identity(data.identity), { headers }), data.token, data.expiresAt);
    }
    const result = path === "/admin/summary" ? summary(data) : method === "GET" ? list(data) : tenant(data);
    return NextResponse.json(result, { headers, status:response.status });
  } catch {
    return logout ? unconfirmed() : problem(503, "UNAVAILABLE", "Serviço indisponível. Tente novamente.");
  }
}

export { route as GET, route as POST, route as HEAD, route as PUT, route as DELETE, route as PATCH, route as OPTIONS };

~~~~~~

### comanda-digital-frontend/tests/bff.test.ts

SHA-256 FC009A9D83C0EB7C981A80952DB714FC237AF1D5149B7AE433ED67D628DBFD34

~~~~~~
import { NextRequest } from "next/server";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { GET, POST } from "../src/app/api/[...path]/route";

const origin = "http://localhost:3100";
const fetchApi = vi.fn();
const identity = { id: "1", name: "Ana", email: "a@example.test", tenantId: null, tenantName: null, role: "ADMIN", mustChangePassword: true };

function request(path: string, method = "POST", source = origin, cookie = "", payload?: object) {
  const route = method === "GET" ? GET : POST;
  return route(new NextRequest(origin + "/api/" + path, {
    method, headers: { ...(source ? { origin: source } : {}), cookie, Authorization: "Bearer browser" },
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
      expect(response.cookies.get("cd_session")).toBeUndefined();
      expect((await response.text()).includes(owner.temporaryPassword)).toBe(false);
    }
    expect(log).not.toHaveBeenCalled();
  } finally { log.mockRestore(); }
});

~~~~~~

### comanda-digital-frontend/tests/editor.test.tsx

SHA-256 595B7ED61CE58DBA18E1E09E57111F8A1329DECA6E4355D85F638425E4A36FFB

~~~~~~
// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, beforeEach, it, vi, expect } from "vitest";
import { Editor } from "../src/app/admin/editor";

beforeEach(() => {
  HTMLDialogElement.prototype.showModal = function() { this.open = true; };
  HTMLDialogElement.prototype.close = function() { this.open = false; };
});
afterEach(() => { cleanup(); vi.unstubAllGlobals(); });

it("exclui Etc/ e SystemV/ das sugestões de fuso horário", async () => {
  // As sugestões são calculadas ao importar o módulo e variam conforme o ambiente.
  vi.resetModules();
  const zones = vi.spyOn(Intl, "supportedValuesOf").mockReturnValue(["America/Manaus", "Etc/UTC", "SystemV/EST5"]);
  try {
    const { Editor: ZoneEditor } = await import("../src/app/admin/editor");
    const { container } = render(<ZoneEditor action={{type:"create"}} refresh={vi.fn()} cancel={vi.fn()} />);
    const options = container.querySelectorAll<HTMLOptionElement>("#zones option");
    expect(Array.from(options, option => option.value)).toEqual(["America/Manaus"]);
  } finally {
    zones.mockRestore();
    vi.resetModules();
  }
});

it("bloqueia envio duplo, limpa senha em falha incerta e exige recarga", async () => {
  const pending = Promise.withResolvers<Response>();
  const send = vi.fn(() => pending.promise);
  vi.stubGlobal("fetch",send);
  const refresh = vi.fn();
  render(<Editor action={{type:"create"}} refresh={refresh} cancel={vi.fn()} />);
  const password = screen.getByLabelText("Senha temporária") as HTMLInputElement;
  fireEvent.change(password,{target:{value:"sentinel"}});
  fireEvent.click(screen.getByText("Salvar"));
  fireEvent.submit(password.form!);
  expect(send).toHaveBeenCalledTimes(1);
  pending.reject(new Error("timeout"));
  await screen.findByRole("alert");
  expect(password.value.length).toBe(0);
  fireEvent.click(screen.getByText("Recarregar dados"));
  expect(refresh).toHaveBeenCalledOnce();
});

it("associa erro aninhado, foca o primeiro inválido e impede sobrescrita em conflito", async () => {
  const api = vi.fn().mockResolvedValueOnce(Response.json({code:"VALIDATION_ERROR",message:"Confira",
    fields:{"owner.email":"E-mail inválido"}},{status:400}))
    .mockResolvedValueOnce(Response.json({code:"STALE_VERSION",message:"Recarregue"},{status:409}));
  vi.stubGlobal("fetch",api);
  render(<Editor action={{type:"create"}} refresh={vi.fn()} cancel={vi.fn()} />);
  fireEvent.click(screen.getByText("Salvar"));
  const email = screen.getByLabelText("E-mail do proprietário");
  await waitFor(() => expect(document.activeElement).toBe(email));
  expect(email.getAttribute("aria-describedby")).toBe(screen.getByText("E-mail inválido").id);
  fireEvent.click(screen.getByText("Salvar"));
  await screen.findByText("Recarregar dados");
  expect(screen.queryByText("Salvar")).toBeNull();
});

~~~~~~

### comanda-digital-backend/src/test/java/br/com/comanda/identity/AdministrationTest.java

SHA-256 8EFFB81DE7095038E5A589DB76D92B5C017889CAB7068336D28617051EC4DB78

~~~~~~
package br.com.comanda.identity;

import java.util.*;
import java.util.concurrent.*;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AdministrationTest extends ApiFixture {
    static final String ROOT = "/admin/tenants";
    static final String SUMMARY = "/admin/summary";
    static final String temporary = UUID.randomUUID().toString();
    static final String permanent = UUID.randomUUID().toString();
    @Autowired Tokens tokens;
    String admin;
    UUID actor;

    @BeforeEach void prepare() {
        var global = accounts.findByEmail(email).orElseThrow();
        actor = global.id;
        sql.update("update user_account set must_change_password=false where id=?",actor);
        admin = token(actor);
    }

    @AfterEach void restore() {
        sql.update("update user_account set must_change_password=true where id=?",actor);
    }

    String token(UUID id) {
        return "Bearer " + tokens.issue(accounts.findById(id).orElseThrow()).token();
    }

    Map<String,Object> details(String slug) {
        return new HashMap<>(Map.of("name","Restaurante","displayName","Loja "+slug.strip(),"slug",slug,"timezone","America/Manaus"));
    }

    Map<String,Object> create(String slug, String address) {
        var data = details(slug);
        data.put("owner",Map.of("name","Ana","email",address,"temporaryPassword",temporary));
        return data;
    }

    MockHttpServletRequestBuilder requestFor(String method, String path, String token, Object body) {
        var request = request(HttpMethod.valueOf(method),path);
        if (token != null) request.header("Authorization",token);
        if (body != null) request.contentType("application/json").content(json.writeValueAsString(body));
        return request;
    }

    JsonNode call(String method,String path,String token,Object body,int expected) throws Exception {
        var result = mvc.perform(requestFor(method,path,token,body)).andReturn().getResponse();
        assertEquals(expected,result.getStatus(),method+" "+path);
        String text = result.getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        assertFalse(text.contains(temporary) || text.contains("$2a$") || text.contains(admin.substring(7)));
        return json.readTree(text);
    }

    UUID add(String slug) throws Exception {
        var result = call("POST",ROOT,admin,create(slug,slug+"@example.test"),201);
        assertEquals(9,result.size());
        assertEquals(result.get("createdAt"),result.get("updatedAt"));
        assertEquals(0,result.get("version").asLong());
        return UUID.fromString(result.get("id").asString());
    }

    Map<String,Object> status(boolean active,long version) {
        return Map.of("active",active,"version",version);
    }

    int count(String table) {
        return sql.queryForObject("select count(*) from "+table,Integer.class);
    }

    void totals(int total,int active) throws Exception {
        var result = call("GET",SUMMARY,admin,null,200);
        assertEquals(total,result.get("totalTenants").asInt());
        assertEquals(active,result.get("activeTenants").asInt());
        assertEquals(total-active,result.get("inactiveTenants").asInt());
    }

    @Test @Order(1) void lifecycleAndIsolation(CapturedOutput logs) throws Exception {
        int initial = count("tenant");
        int live = count("tenant where active");
        totals(initial,live);
        var me = call("GET","/auth/me",admin,null,200);
        assertTrue(me.get("tenantName").isNull() && me.get("tenantId").isNull());
        UUID a = add("alpha"), b = add("beta");
        totals(initial+2,live+2);
        for (String slug : List.of("alpha","beta")) {
            var owner = accounts.findByEmail(slug+"@example.test").orElseThrow();
            assertTrue(owner.active && owner.mustChangePassword && owner.authVersion==0);
            assertTrue(encoder.matches(temporary,owner.passwordHash));
            UUID id = owner.tenant.id();
            assertEquals(1,sql.queryForObject("select count(distinct correlation_id) from audit_event where tenant_id=?",Integer.class,id));
            assertEquals(2,sql.queryForObject("""
                    select count(*) from audit_event where tenant_id=? and actor_id=? and actor_role='ADMIN'
                    and target_id=tenant_id and target_type='TENANT' and occurred_at<=clock_timestamp() and reason is null
                    and (action='TENANT_CREATED' and changes->>'active'='true' or action='INITIAL_OWNER_CREATED'
                    and changes=jsonb_build_object('accountId',?::uuid,'role','OWNER'))
                    """,Integer.class,id,actor,owner.id));
            String old = login(owner.email,temporary,200);
            assertEquals("PASSWORD_CHANGE_REQUIRED",call("GET",SUMMARY,old,null,403).get("code").asString());
            change(old,temporary,permanent,204);
            refused(old);
            String session = login(owner.email,permanent,200);
            var identity = call("GET","/auth/me?tenantId="+(id.equals(a)?b:a),session,null,200);
            assertEquals(id.toString(),identity.get("tenantId").asString());
            assertEquals("Loja "+slug.strip(),identity.get("tenantName").asString());
            assertFalse(logs.getAll().contains(owner.passwordHash));
        }
        String other = login("beta@example.test",permanent,200);
        String session = login("alpha@example.test",permanent,200);
        String second = login("alpha@example.test",permanent,200);
        var edit = details("alpha");
        edit.put("version",0);
        String path = ROOT+"/"+a;
        assertEquals("TENANT_CONFLICT",
                call("PUT",path,admin,with(edit,"slug","beta"),409).get("code").asString());
        call("PUT",path,admin,edit,200);
        edit.put("displayName","Nova");
        call("PUT",path,admin,edit,200);
        assertEquals("Nova",call("GET","/auth/me",session,null,200).get("tenantName").asString());
        assertEquals("STALE_VERSION",call("PUT",path,admin,edit,409).get("code").asString());
        UUID pending = UUID.randomUUID(), disabled = UUID.randomUUID();
        for (UUID id : List.of(pending,disabled)) {
            sql.update("""
                    insert into user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password)
                    values (?,?,'Equipe',?,?,'WAITER',?,true)
                    """,id,a,id+"@example.test",encoder.encode(temporary),id.equals(pending));
        }
        String waiting = login(pending+"@example.test",temporary,200);
        String endpoint = path+"/status";
        assertEquals("INVALID_TRANSITION",call("PATCH",endpoint,admin,status(true,1),409).get("code").asString());
        call("PATCH",endpoint,admin,status(false,1),200);
        totals(initial+2,live+1);
        login("alpha@example.test",permanent,401);
        call("PATCH",endpoint,admin,status(true,2),200);
        totals(initial+2,live+2);
        for (String old : List.of(session,second,waiting)) {
            refused(old);
            change(old,permanent,temporary,401);
            call("POST","/auth/logout",old,null,401);
        }
        login("alpha@example.test",permanent,200);
        login(disabled+"@example.test",temporary,401);
        assertEquals(2,accounts.findByEmail("alpha@example.test").orElseThrow().authVersion);
        for (UUID id : List.of(pending,disabled)) assertEquals(1,accounts.findById(id).orElseThrow().authVersion);
        call("GET","/auth/me",other,null,200);
        assertEquals(3,sql.queryForObject("""
                select count(*) from audit_event where tenant_id=? and (
                action='TENANT_UPDATED' and changes='{"version":{"before":0,"after":1},"displayName":{"before":"Loja alpha","after":"Nova"}}'
                or action='TENANT_DEACTIVATED' and changes->>'affectedAccounts'='3' and changes#>>'{active,after}'='false'
                or action='TENANT_ACTIVATED' and changes#>>'{version,after}'='3')
                """,Integer.class,a));
        String audit = sql.queryForObject("select json_agg(e)::text from audit_event e",String.class);
        for (String value : List.of(temporary,permanent,session.substring(7),"$2a$","@example.test"))
            assertFalse(audit.contains(value) || logs.getAll().contains(value));
    }

    @Test void migrationAndConstraints() {
        var flyway = Flyway.configure().dataSource(dataSource).schemas("legacy").target("1").load();
        flyway.migrate();
        sql.update("insert into legacy.tenant select gen_random_uuid(),' Loja ',flag from (values(true),(false)) v(flag)");
        var upgrade = Flyway.configure().dataSource(dataSource).schemas("legacy").load();
        assertEquals(1,upgrade.migrate().migrationsExecuted);
        assertEquals(0,upgrade.migrate().migrationsExecuted);
        assertEquals(2,count("""
                legacy.tenant t join legacy.tenant_settings s on t.id=s.tenant_id
                where t.slug='unit-'||t.id and display_name='Loja' and t.name=' Loja ' and timezone='America/Sao_Paulo'
                and t.version=0 and s.version=0 and service_fee_percentage=10 and not allow_waiter_close_order
                and business_day_start='05:00' and pizza_pricing_rule='HIGHEST_PRICE'
                """));
        for (String statement : List.of("insert into legacy.tenant_settings(tenant_id) select id from legacy.tenant",
                "insert into legacy.tenant_settings(tenant_id) values(gen_random_uuid())",
                "update legacy.tenant_settings set service_fee_percentage=101",
                "update legacy.tenant_settings set pizza_pricing_rule='OTHER'",
                "update legacy.tenant set slug='same'","update legacy.tenant set version=-1",
                "update audit_event set action='INVALID' where false","delete from audit_event where false","truncate audit_event"))
            assertThrows(DataAccessException.class,()->sql.execute(statement));
    }

    @Test void validationAndRollback(CapturedOutput logs) throws Exception {
        UUID rollback = add("rollback");
        int tenants=count("tenant"), users=count("user_account"), events=count("audit_event"), settings=count("tenant_settings");
        var data = create("new-store","new@example.test");
        for (String zone : List.of("EST","Etc/UTC","SystemV/EST5","Unknown/Zone","+03:00"))
            call("POST",ROOT,admin,with(data,"timezone",zone),400);
        for (String key : List.of("name","displayName","slug","role","active"))
            call("POST",ROOT,admin,with(data,key," invalid! "),400);
        call("POST",ROOT,admin,with(data,"name",123),400);
        for (String password : List.of("short"," ".repeat(12),"á".repeat(37)))
            call("POST",ROOT,admin,with(data,"owner",Map.of("email",email,"name","Ana","temporaryPassword",password)),400);
        call("POST",ROOT,admin,with(data,"owner",Map.of("email",email,"name","Ana","temporaryPassword",temporary,"role","ADMIN")),400);
        for (String q : List.of("page=21474837","size=0","size=101","size=1&size=2","scope=a","page=-1"))
            call("GET",ROOT+"?"+q,admin,null,400);
        String missing = ROOT+"/"+UUID.randomUUID()+"/status";
        call("PATCH",missing,admin,status(false,0),404);
        call("PATCH",ROOT+"/1-1-1-1-1/status",admin,status(false,0),400);
        for (var body : List.of(Map.of("active",false),Map.of("version",0),Map.of("version",0,"active","false"),
                Map.of("version","0","active",true),Map.of("version",0.4,"active",true),status(true,-1)))
            assertEquals("VALIDATION_ERROR",call("PATCH",missing,admin,body,400).get("code").asString());
        assertEquals("TENANT_CONFLICT",call("POST",ROOT,admin,create("admin-collision"," ADMIN@example.test "),409).get("code").asString());
        sql.execute("""
                create function fail_event() returns trigger language plpgsql as $$
                begin if new.action in ('INITIAL_OWNER_CREATED','TENANT_DEACTIVATED') then
                    raise exception 'sentinel-error' using errcode='23514'; end if; return new; end; $$;
                create trigger inject_failure before insert on audit_event for each row execute function fail_event()
                """);
        try {
            call("POST",ROOT,admin,data,503);
            call("PATCH",ROOT+"/"+rollback+"/status",admin,status(false,0),503);
            var owner = accounts.findByEmail("rollback@example.test").orElseThrow();
            assertTrue(owner.enabled());
            assertEquals(0,owner.authVersion);
            assertEquals(0L,sql.queryForObject("select version from tenant where id=?",Long.class,rollback));
        } finally {
            sql.execute("drop trigger inject_failure on audit_event");
        }
        assertEquals(tenants,count("tenant"));
        assertEquals(users,count("user_account"));
        assertEquals(settings,count("tenant_settings"));
        assertEquals(events,count("audit_event"));
        assertFalse(logs.getAll().contains("sentinel-error") || logs.getAll().contains(temporary));
    }

    Map<String,Object> with(Map<String,Object> input,String key,Object value) {
        var copy = new HashMap<>(input);
        copy.put(key,value);
        return copy;
    }

    @Test void independentSessionsAndScopedProbe() throws Exception {
        UUID a=add("scope-a"), b=add("scope-b");
        sql.update("update user_account set must_change_password=false where tenant_id in (?,?)",a,b);
        for (UUID id : List.of(a,b)) {
            UUID other = id.equals(a)?b:a;
            String address = (id.equals(a)?"scope-a":"scope-b")+"@example.test";
            String peer = token(sql.queryForObject("select id from user_account where tenant_id=?",UUID.class,other));
            String session = login(address,temporary,200);
            for (UUID target : List.of(id,other)) {
                var response = mvc.perform(get("/scoped/"+target).header("Authorization",session)
                        .header("X-Tenant-Id",other).param("tenantId",other.toString())).andReturn().getResponse();
                assertEquals(target.equals(id)?200:404,response.getStatus());
            }
            change(session,temporary,permanent,204);
            call("GET","/auth/me",peer,null,200);
            call("POST","/auth/logout",login(address,permanent,200),null,204);
            call("GET","/auth/me",peer,null,200);
        }
    }

    @Test void permissions() throws Exception {
        UUID id = add("permissions");
        UUID user = accounts.findByEmail("permissions@example.test").orElseThrow().id;
        int events = count("audit_event");
        List<String[]> routes = List.of(new String[]{"GET",SUMMARY},new String[]{"GET",ROOT},new String[]{"POST",ROOT},
                new String[]{"PUT",ROOT+"/"+id},new String[]{"PATCH",ROOT+"/"+id+"/status"},
                new String[]{"PUT",ROOT+"/"+UUID.randomUUID()},new String[]{"PATCH",ROOT+"/"+UUID.randomUUID()+"/status"});
        for (String[] route : routes) call(route[0],route[1],null,null,401);
        sql.update("update user_account set must_change_password=true where id=?",actor);
        for (String[] route : routes)
            assertEquals("PASSWORD_CHANGE_REQUIRED",call(route[0],route[1],admin,null,403).get("code").asString());
        sql.update("update user_account set must_change_password=false where id=?",actor);
        for (String role : List.of("OWNER","MANAGER","WAITER","KITCHEN","CASHIER")) {
            sql.update("update user_account set role=?,must_change_password=false where id=?",role,user);
            String bearer = token(user);
            for (String[] route : routes)
                assertEquals("FORBIDDEN",call(route[0],route[1],bearer,null,403).get("code").asString());
        }
        call("GET",ROOT+"/"+id,admin,null,403);
        call("DELETE",ROOT+"/"+id,admin,null,403);
        assertEquals(events,count("audit_event"));
    }

    int send(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request).andReturn().getResponse().getStatus();
    }

    void compete(MockHttpServletRequestBuilder left,MockHttpServletRequestBuilder right,int success) throws Exception {
        var barrier = new CyclicBarrier(2);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = pool.submit(() -> { barrier.await(5,TimeUnit.SECONDS); return send(left); });
            var b = pool.submit(() -> { barrier.await(5,TimeUnit.SECONDS); return send(right); });
            assertEquals(List.of(success,409),List.of(a.get(),b.get()).stream().sorted().toList());
        }
    }

    @Test @Timeout(60) void concurrentCommands() throws Exception {
        int before=count("tenant"), users=count("user_account"), settings=count("tenant_settings"), events=count("audit_event");
        compete(requestFor("POST",ROOT,admin,create("race","one@example.test")),
                requestFor("POST",ROOT,admin,create(" RACE ","two@example.test")),201);
        compete(requestFor("POST",ROOT,admin,create("race-a"," Same@example.test ")),
                requestFor("POST",ROOT,admin,create("race-b","same@example.test")),201);
        assertEquals(before+2,count("tenant"));
        assertEquals(users+2,count("user_account"));
        assertEquals(settings+2,count("tenant_settings"));
        assertEquals(events+4,count("audit_event"));
        for (boolean both : List.of(true,false)) {
            UUID id = add("parallel-"+both);
            String path=ROOT+"/"+id;
            var patch=requestFor("PATCH",path+"/status",admin,status(false,0));
            var edit=with(details("changed"),"version",0);
            compete(patch,both ? requestFor("PATCH",path+"/status",admin,status(false,0))
                    : requestFor("PUT",path,admin,edit),200);
            assertEquals(3,sql.queryForObject("select count(*) from audit_event where tenant_id=?",Integer.class,id));
            assertEquals(1L,sql.queryForObject("select version from tenant where id=?",Long.class,id));
            assertEquals(1,count("tenant t join user_account u on u.tenant_id=t.id where t.id='"+id+
                    "' and u.auth_version=case when t.active then 0 else 1 end"));
        }
    }

    void waiting(int n) throws Exception {
        long deadline = System.nanoTime()+TimeUnit.SECONDS.toNanos(20);
        while (count("pg_stat_activity where datname=current_database() and wait_event_type='Lock' and query ilike '%update user_account%'")<n) {
            if (System.nanoTime()>deadline) fail("Escrita não chegou ao lock");
            Thread.sleep(20);
        }
    }

    @Test @Timeout(120) void sessionWritesInBothOrders() throws Exception {
        for (boolean rotate : List.of(true,false)) for (boolean first : List.of(true,false)) {
            String slug="session-"+rotate+"-"+first;
            UUID id=add(slug);
            var owner=accounts.findByEmail(slug+"@example.test").orElseThrow();
            var session=requestFor("POST",rotate?"/auth/change-password":"/auth/logout",token(owner.id),
                    rotate ? Map.of("currentPassword",temporary,"newPassword",permanent) : null);
            var deactivate=requestFor("PATCH",ROOT+"/"+id+"/status",admin,status(false,0));
            try (var pool=Executors.newFixedThreadPool(2); var blocker=dataSource.getConnection()) {
                blocker.setAutoCommit(false);
                try (var stmt=blocker.prepareStatement("select id from user_account where id=? for update")) {
                    stmt.setObject(1,owner.id);
                    stmt.execute();
                }
                try {
                    var a=pool.submit(() -> send(first?session:deactivate));
                    waiting(1);
                    var b=pool.submit(() -> send(first?deactivate:session));
                    waiting(2);
                    blocker.rollback();
                    assertEquals(first?204:200,a.get());
                    assertEquals(first?200:401,b.get());
                } finally { blocker.rollback(); }
            }
            assertEquals(first?2:1,accounts.findById(owner.id).orElseThrow().authVersion);
        }
    }

    @Test @Order(Integer.MAX_VALUE) @Timeout(60) void plansAndIsolationOfLocks() throws Exception {
        UUID a=add("volume-a"), b=add("volume-b");
        sql.execute("create extension if not exists pg_stat_statements");
        sql.update("""
                insert into tenant(id,name,active,display_name,slug,timezone)
                select gen_random_uuid(),'Volume',true,'Volume','volume-'||i,'America/Manaus' from generate_series(1,10000) i
                """);
        sql.update("insert into tenant_settings(tenant_id) select id from tenant where slug ~ '^volume-[0-9]+$'");
        sql.update("""
                insert into user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password)
                select gen_random_uuid(),?,'Volume',i||'@load.test','unused','WAITER',true,false from generate_series(1,999) i
                """,a);
        sql.execute("analyze tenant; analyze user_account");
        for (int size : List.of(1,100)) {
            sql.execute("select pg_stat_statements_reset()");
            var result=call("GET",ROOT+"?size="+size,admin,null,200);
            assertEquals(size,result.get("items").size());
            int reads=sql.queryForObject("""
                    select sum(calls) from pg_stat_statements where query ilike 'select %'
                    and query not like '%pg_stat_statements%'
                    """,Integer.class);
            System.out.println("CD002 size="+size+" reads="+reads);
            assertEquals(3,reads);
        }
        assertEquals(0,call("GET",ROOT+"?page=21474836&size=100",admin,null,200).get("items").size());
        System.out.println("CD002 tenants="+count("tenant")+" accounts="+count("user_account"));
        for (String query : List.of("select count(*), count(*) filter(where active), count(*) filter(where not active) from tenant",
                "select * from tenant order by created_at desc,id limit 100 offset 0",
                "select count(*) from tenant","update user_account set auth_version=auth_version+1 where tenant_id='"+a+"'"))
            sql.queryForList("explain (analyze,buffers) "+query,String.class).forEach(line -> System.out.println("PLAN "+line));
        try (var pool=Executors.newSingleThreadExecutor(); var blocker=dataSource.getConnection()) {
            blocker.setAutoCommit(false);
            try (var stmt=blocker.prepareStatement("select id from tenant where id=? for update")) {
                stmt.setObject(1,a);
                stmt.execute();
                long start=System.nanoTime();
                var write=pool.submit(() -> call("PATCH",ROOT+"/"+b+"/status",admin,status(false,0),200));
                write.get(5,TimeUnit.SECONDS);
                System.out.println("CD002 B with A locked ms="+TimeUnit.NANOSECONDS.toMillis(System.nanoTime()-start));
            } finally { blocker.rollback(); }
        }
    }
}

~~~~~~

### iniciar.ps1

SHA-256 E2243E7A23BD327E01D6ADA1FBB6F00EDC35705714649EAB0B0B04B8A82D192B

~~~~~~
#Requires -Version 5.1
param([switch]$SomenteBackend, [switch]$Reinstalar)
$ErrorActionPreference = 'Stop'
$previous = @{}
$apiPort = if ($env:CD_API_PORT) { [int]$env:CD_API_PORT } else { 8180 }
Push-Location $PSScriptRoot
try {
    if (!$SomenteBackend) {
        if (!(Get-Command npm.cmd -ErrorAction SilentlyContinue)) { throw 'Instale Node.js 24 com npm.' }
        $probe = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Any, 3100)
        try {
            if ([Net.Sockets.Socket]::OSSupportsIPv6) {
                $probe = [Net.Sockets.TcpListener]::new([Net.IPAddress]::IPv6Any, 3100)
                $probe.Server.DualMode = $true
            }
            $probe.ExclusiveAddressUse = $true
            $probe.Start()
        } catch { throw 'Porta 3100 indisponivel. Libere a porta ou use -SomenteBackend.' }
        finally { $probe.Stop() }
    }
    if (!(Get-Command docker -ErrorAction SilentlyContinue)) { throw 'Instale o Docker Desktop.' }
    if (!(Test-Path .env) -and (!$env:DB_PASSWORD -or !$env:JWT_SECRET)) {
        throw 'Copie .env.example para .env e configure DB_PASSWORD, JWT_SECRET e o primeiro ADMIN.'
    }
    $configuration = docker compose config --format json
    if ($LASTEXITCODE) { throw 'Confira o Docker Compose e as variaveis em .env.' }
    $settings = (($configuration -join "`n") | ConvertFrom-Json).services.api.environment
    if ($settings.JWT_SECRET -cne $settings.JWT_SECRET.Trim() -or [Text.Encoding]::UTF8.GetByteCount($settings.JWT_SECRET) -lt 32) {
        throw 'JWT_SECRET requer pelo menos 32 bytes UTF-8 e nao aceita espacos nas pontas.'
    }
    $hours = 0
    if (![int]::TryParse($settings.JWT_TTL_HOURS, [ref]$hours) -or $hours -le 0) {
        throw 'Defina JWT_TTL_HOURS como um numero inteiro positivo.'
    }
    if (!$settings.DB_PASSWORD.Trim()) { throw 'Defina DB_PASSWORD.' }
    if ($settings.ADMIN_PASSWORD -and ($settings.ADMIN_PASSWORD.Length -lt 8 -or [Text.Encoding]::UTF8.GetByteCount($settings.ADMIN_PASSWORD) -gt 72)) {
        throw 'ADMIN_PASSWORD requer pelo menos 8 caracteres e no maximo 72 bytes.'
    }
    docker info --format '{{.ServerVersion}}'
    if ($LASTEXITCODE) { throw 'Inicie o Docker Desktop e confira o acesso ao motor.' }
    docker compose up -d --build --wait --wait-timeout 180
    if ($LASTEXITCODE) {
        throw "Banco ou API indisponivel. Confira porta $apiPort, DB_PASSWORD, JWT_SECRET (32 bytes) e ADMIN_EMAIL e ADMIN_PASSWORD no primeiro acesso. Consulte docker compose logs api."
    }
    Write-Host "API pronta em http://localhost:$apiPort/health"
    if (!$SomenteBackend) {
        Set-Location comanda-digital-frontend
        # As credenciais da API nao devem chegar aos processos do npm e do Next.
        foreach ($key in 'DB_PASSWORD','ADMIN_PASSWORD','ADMIN_EMAIL','JWT_SECRET','API_URL','APP_ORIGIN') {
            $previous[$key] = [Environment]::GetEnvironmentVariable($key)
            [Environment]::SetEnvironmentVariable($key, $null)
        }
        $env:API_URL = "http://127.0.0.1:$apiPort"
        $env:APP_ORIGIN = 'http://localhost:3100'
        if ($Reinstalar -or !(Test-Path -LiteralPath node_modules -PathType Container)) {
            npm.cmd ci
            if ($LASTEXITCODE) { throw 'Falha ao instalar dependencias do frontend.' }
        }
        Write-Host 'Acesse http://localhost:3100/login'
        npm.cmd run dev
        if ($LASTEXITCODE) { throw 'Falha no Next.js. Confira a porta 3100 e a versao do Node.js.' }
    }
} finally {
    foreach ($key in $previous.Keys) { [Environment]::SetEnvironmentVariable($key, $previous[$key]) }
    Pop-Location
}

~~~~~~

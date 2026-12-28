# Revisão externa · CD-004 · Frontend e patch v2

Faça uma revisão independente em pt-BR. A primeira revisão aprovou o backend com ressalvas e foi truncada antes do frontend. Priorize o BFF, a navegação e as telas operacionais. Ao final confira o patch Java. Use somente as evidências deste recorte e identifique o que depende de arquivos ausentes.

**Escopo fechado.** Uma unidade por tenant. ADMIN sem operação. WAITER acessa salão, KITCHEN acessa cozinha sem dados financeiros e CASHIER acessa caixa. OWNER e MANAGER acessam as três áreas e gestão. A troca obrigatória de senha tem prioridade. Exigir 403 antes do streaming, proteção de origem, cookie HttpOnly, lista explícita de métodos e rotas, limite de 128 KiB nos novos comandos e chave UUID canônica preservada. Spring resolve duplicatas JSON e inteiros lexicais. O pagamento é integral e manual. A exceção por preparo pendente em mesa exige gestor e motivo. Balcão pago continua na produção.

**Riscos a verificar.** Examine paginação, precisão em centavos, polling visível de 5 s, respostas obsoletas, isolamento por conta e unidade, perda de resposta após commit, replay com a mesma chave, rascunho após revisão vencida, reconfirmação de preço, teclado, foco e telas de 360, 820 e 1280 px. No patch confira validação de todos os filtros antes da consulta de categoria, página padrão de 50 com ids, mensagens de mesa por ação, bloqueio de pagamento pelo garçom mesmo com a preferência ativa e proteção dos logs e da auditoria.

**Questões em aberto.** Há cenários de perda de rascunho, duplicação ou exposição entre sessões sem cobertura? Que provas faltam para aceitar este slice? Retenção de respostas e transição de pagamentos históricos sem turno permanecem abertas. Não antecipe funcionalidades futuras.

**Resposta.** Ordene achados por gravidade. Para cada um forneça arquivo e trecho, evidência ou reprodução, impacto, recomendação e teste de regressão. Distinga limitações do recorte de defeitos comprovados. Conclua com parecer separado sobre o frontend/BFF e o patch.

---

## comanda-digital-frontend/src/access.ts

~~~~~~ts
import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import { backend, cookieName, destination, permitted, identity } from "./session";

export async function access(page: "login" | "change" | "home" | "admin" | "gestao" | "salao" | "cozinha" | "caixa") {
  const token = (await cookies()).get(cookieName)?.value;
  const response = token ? await backend("GET", "/auth/me", token).catch(() => null) : null;
  if (!token || response?.status === 401) {
    if (page !== "login") redirect("/login");
    return null;
  }
  if (!response?.ok) return null;
  const user = await response.json().then(identity).catch(() => null);
  if (!user) return null;
  if (page === "change") return user;
  const target = destination(user);
  if (!permitted(user,page)) redirect(target);
  return user;
}

~~~~~~

## comanda-digital-frontend/src/app/api/[...path]/route.ts

~~~~~~ts
import { NextRequest, NextResponse } from "next/server";
import { storeRoute, storeQuery, validStoreBody, validatedBody, storeResult } from "../../../store-contracts";
import { backend, cookieName, identity } from "../../../session";
import { allowed, list, pagination, payload, summary, tenant } from "../../../contracts";

import { canonical, operation, operationQuery, operationResult, operationBody } from "../../../operation-contracts";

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
  ["PAYLOAD_TOO_LARGE","Envie menos dados."],["IDEMPOTENCY_CONFLICT","Chave já usada em outra ação."],
  ["TABLE_INACTIVE","Mesa inativa."],
  ["PRICE_CHANGED","O preço mudou. Revise o carrinho."],["PRODUCT_UNAVAILABLE","Remova ou substitua o produto indisponível."],
  ["AMOUNT_MISMATCH","Confira o valor integral."],["ORDER_LIMIT_EXCEEDED","Limite da comanda excedido."],
  ["PRODUCTION_PENDING","Aguarde o preparo."],["OVERRIDE_NOT_APPLICABLE","Exceção não aplicável."],
  ["CATEGORY_INACTIVE","Escolha uma categoria ativa."], ["NOT_FOUND","Cadastro não encontrado."],
  ["ACCOUNT_CONFLICT","Não foi possível usar esses dados. Revise o cadastro."],
  ["TABLE_CONFLICT","Essa identificação já está em uso."],
  ["CATEGORY_CONFLICT","Esse nome de categoria já está em uso."],
  ["PRODUCT_CONFLICT","Esse nome de produto já está em uso nesta categoria."],
  ["UNSUPPORTED_MEDIA_TYPE", "Envie os dados em JSON."],
  ["FORBIDDEN","Acesso negado."], ["PASSWORD_CHANGE_REQUIRED","Altere sua senha."],
  ["TENANT_NOT_FOUND","Unidade não encontrada."], ["TENANT_CONFLICT","Não foi possível usar esses dados. Revise o cadastro."],
  ["INVALID_TRANSITION","A unidade já está nessa situação."],
  ["STALE_VERSION","A unidade foi alterada. Recarregue os dados para continuar."],
  ["VALIDATION_ERROR","Confira os dados informados."], ["INVALID_CREDENTIALS","E-mail ou senha inválidos."],
]);

async function failure(response: Response, store: boolean, operational: boolean, tableConflict?: string) {
  if (response.status === 500) return problem(500, "INTERNAL_ERROR", "Erro interno. Tente novamente.");
  if (response.status >= 500) throw new Error();
  const { code, fields } = await response.json();
  const message = operational && code === "STALE_VERSION" ? "Outra pessoa fez uma alteração. Revise os dados antes de continuar."
    : operational && code === "INVALID_TRANSITION" ? "A situação atual não permite esta ação."
    : code === "TABLE_IN_USE" ? tableConflict
    : store && code === "STALE_VERSION" ? "Outra pessoa alterou este cadastro. Recarregue os dados para continuar."
    : store && code === "INVALID_TRANSITION" ? "Cadastro já está nessa situação." : messages.get(code);
  if (!message) throw new Error();
  const safe = fields && Object.fromEntries(Object.keys(fields)
    .filter(key => /^(items|notes|quantity|productId|expectedUnitPrice|tableId|customerLabel|serviceType|reason|method|receivedAmount|overrideReason|overridePendingProduction|productionStatus|ids|id|page|size|version|active|role|temporaryPassword|label|capacity|categoryId|destination|price|serviceFeePercentage|pizzaPricingRule|allowWaiterCloseOrder|businessDayStart|email|password|currentPassword|newPassword|name|displayName|slug|timezone|owner\.(name|email|temporaryPassword))$/.test(key))
    .map(key => [key, key === "currentPassword" ? "Confira a senha atual." : "Confira este campo."]));
  return problem(response.status, code, message, safe);
}

async function hasLogoutBody(body: ReadableStream<Uint8Array>) {
  const reader = body.getReader();
  try {
    for (;;) {
      const {done,value} = await reader.read();
      if (done) return false;
      if (value.byteLength) {
        await reader.cancel();
        return true;
      }
    }
  } catch {
    return true;
  } finally {
    reader.releaseLock();
  }
}

async function route(req: NextRequest) {
  const path = req.nextUrl.pathname.slice(4);
  const method = req.method;
  const store = storeRoute(path);
  const op = operation(path,method);
  const methods = op?.methods ?? store?.methods ?? allowed(path);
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
  const query = op ? operationQuery(op.name,params) : store?.collection && method === "GET" ? storeQuery(store.resource,params)
    : path === "/admin/tenants" && method === "GET" ? pagination(params) : "";
  if (query === null || ((store || path.startsWith("/admin/")) && !query && params.size)) return bad();
  const key = op && method==="POST" ? req.headers.get("Idempotency-Key") ?? "" : undefined;
  if (key!==undefined && !canonical.test(key)) return bad();
  let body;
  if (logout && req.body && await hasLogoutBody(req.body)) return bad();
  if (method !== "GET" && !logout) {
    if (!/^application\/json(?:\s*;\s*charset=utf-8)?$/i.test(req.headers.get("content-type") ?? ""))
      return problem(415,"UNSUPPORTED_MEDIA_TYPE","Envie os dados em JSON.");
    let large=false;
    const raw = await validatedBody(req,data => op ? operationBody(op.name,data)
      : store ? validStoreBody(store.resource,method,data) : !!payload(path,method,data),
      op ? 128*1024 : 16384,()=>{large=true;});
    if (large && op) return problem(413,"PAYLOAD_TOO_LARGE","Envie menos dados.");
    if (!raw) return bad();
    body = raw;
  }

  try {
    const response = await backend(method, path + query, token, body, key);
    if (logout && response.status !== 204) return unconfirmed();
    if (response.status === 401 && !login) return invalid();
    if (!response.ok) {
      const tableConflict = op?.name==="open" ? "Esta mesa já possui uma comanda aberta."
        : store?.resource==="tables" && method==="PATCH" ? "Encerre a comanda antes de desativar a mesa." : undefined;
      return await failure(response,!!store,!!op,tableConflict);
    }
    if (logout || path === "/auth/change-password") {
      if (response.status !== 204) throw new Error();
      return cookie(new NextResponse(null, { status: 204, headers }));
    }
    const data = await response.json();
    if (op) return NextResponse.json(operationResult(op.name,data,response.status),{headers,status:response.status});
    if (store) {
      if (response.status !== (method === "POST" ? 201 : 200)) throw new Error();
      return NextResponse.json(storeResult(store.resource,store.collection && method === "GET",data),
        {headers,status:response.status});
    }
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

## comanda-digital-frontend/src/app/caixa/page.tsx

~~~~~~tsx
import { access } from "../../access";
import { Retry } from "../../retry";
import { Workstation } from "../../operations/workstation";

export default async function Page() {
  const user=await access("caixa");
  return user?<Workstation area="caixa" user={user}/>:<Retry/>;
}

~~~~~~

## comanda-digital-frontend/src/app/cozinha/page.tsx

~~~~~~tsx
import { access } from "../../access";
import { Retry } from "../../retry";
import { Workstation } from "../../operations/workstation";

export default async function Page() {
  const user=await access("cozinha");
  return user?<Workstation area="cozinha" user={user}/>:<Retry/>;
}

~~~~~~

## comanda-digital-frontend/src/app/gestao/panel.tsx

~~~~~~tsx
import { access } from "../../access";
import { Retry } from "../../retry";
import { Logout } from "../../components";
import { Management } from "./management";
import { HistoryGuard } from "./history";

const areas = {
  configuracoes:"Configurações da loja", equipe:"Equipe", mesas:"Mesas", cardapio:"Cardápio",
};

export async function Panel({ area }: { area?: keyof typeof areas }) {
  const user = await access("gestao");
  if (!user) return <Retry />;
  const owner = user.role === "OWNER";
  return <div className="admin store">
    <HistoryGuard />
    <nav aria-label="Conta">
      <div><strong>{user.tenantName}</strong><br />{user.name} · {owner ? "Proprietário" : "Gerente"}</div>
      <div className="actions"><a href="/alterar-senha">Alterar senha</a><Logout /></div>
    </nav>
    {area && <a href="/gestao">← Voltar à gestão</a>}
    <h1>{area ? areas[area] : "Gestão da loja"}</h1>
    {area ? <Management area={area} owner={owner} /> :
      <nav className="areas" aria-label="Gestão">{Object.entries(areas).map(([path,title]) =>
        <a key={path} href={"/gestao/"+path}>{title}<span aria-hidden>→</span></a>)}
        <a href="/salao">Salão<span aria-hidden>→</span></a>
        <a href="/cozinha">Cozinha<span aria-hidden>→</span></a>
        <a href="/caixa">Caixa<span aria-hidden>→</span></a></nav>}
  </div>;
}

~~~~~~

## comanda-digital-frontend/src/app/inicio/page.tsx

~~~~~~tsx
import { Retry } from "../../retry";
import { access } from "../../access";

export default async function Home() {
  await access("home");
  return <Retry />;
}

~~~~~~

## comanda-digital-frontend/src/app/page.tsx

~~~~~~tsx
export { default } from "./inicio/page";

~~~~~~

## comanda-digital-frontend/src/app/salao/page.tsx

~~~~~~tsx
import { access } from "../../access";
import { Retry } from "../../retry";
import { Workstation } from "../../operations/workstation";

export default async function Page() {
  const user=await access("salao");
  return user?<Workstation area="salao" user={user}/>:<Retry/>;
}

~~~~~~

## comanda-digital-frontend/src/app/style.css

~~~~~~css
@import "tailwindcss";

.store h2 { margin-top:32px; }
.store h1 { margin:14px 0 22px; }
.store select { width:100%; max-width:100%; padding:10px; min-height:46px; border:1px solid #948f85; border-radius:9px; background:white; }
.store .toolbar select { width:auto; margin-left:6px; }
.store nav.areas { display:grid; grid-template-columns:repeat(auto-fit,minmax(min(100%,290px),1fr)); gap:14px; }
.areas a { background:#f6f3ec; padding:22px; justify-content:space-between; border-radius:12px; }
.areas a:hover { background:#efe8d9; }
.store .editor input { padding:12px; }
.store .editor form > div, .store .editor form > div > div { min-width:0; }
.store .actions button { min-width:44px; }
.store a { min-width:44px; }
.store .live,.store .inactive { display:inline-block; }
.store .actions button:disabled { cursor:default; }
.store [role=status] { margin-top:12px; }

.ops .stack,.ops .split,.ops .tile-grid { display:grid; grid-template-columns:minmax(0,1fr); gap:12px; min-width:0; align-items:start; }
.ops .tile-grid { grid-template-columns:repeat(auto-fit,minmax(min(100%,160px),1fr)); }
.ops .split { gap:28px; margin-top:14px; }
.ops .split > *, .ops fieldset { min-width:0; }
.ops .tabs,.ops .sync { display:flex; flex-wrap:wrap; align-items:center; gap:6px; margin:12px 0; }
.ops .sync { justify-content:space-between; font-size:.9rem; color:#554d43; }
.ops button { padding:8px 12px; border-radius:10px; }
.ops .tabs button,.ops .tile-grid button,.ops .tile { background:#f6f3ec; }
.ops .tile,.ops .tile-grid button { padding:16px; border-radius:12px; text-align:left; }
.ops button[aria-pressed=true] { background:#25483a; color:white; }
.ops .tile-grid:has(.production) { grid-template-columns:repeat(auto-fill,minmax(min(100%,300px),1fr)); }
.ops .production { padding:20px; background:#172b26; color:white; font-size:1.15rem; border-radius:14px; }
.ops .production p { color:#ffe69d; font-weight:bold; }
.ops .production button { background:#ffda88; color:#231c0c; margin-top:18px; width:100%; }
.ops h3 { font-size:1.35rem; font-weight:bold; margin:14px 0; }
.ops h2 { margin:16px 0 10px; }
.ops .entry { padding:12px 0; border-bottom:1px solid #d8d2c4; }
.ops input:not([type=checkbox]) { padding:12px; background:white; }
.ops .check { display:flex; align-items:center; gap:12px; min-height:44px; }
.ops .check input { width:24px; height:24px; }
.ops [role=status] { background:#e4f3ea; color:#19573c; }
@media(min-width:760px) { .ops .split { grid-template-columns:minmax(0,2fr) minmax(0,3fr); } }
@media(max-width:500px) { section:has(.ops) { padding:16px; } }
body { color:#27241f; background:#f6f3ec; font-family:Arial,sans-serif; }
main { display:grid; place-content:center; min-height:100svh; padding:24px 16px; }
header { display:flex; align-items:center; justify-content:center; gap:12px; font-size:21px; font-weight:700; letter-spacing:-.6px; margin-bottom:26px; }
section, dialog { background:white; padding:clamp(22px,5vw,40px); border:1px solid #dedbd3; border-radius:20px; box-shadow:0 14px 40px #5634180a; width:min(440px,100%); overflow-wrap:anywhere; }
section { width:min(440px,calc(100vw - 32px)); }
dialog { margin:auto; width:min(420px,calc(100vw - 32px)); }
dialog::backdrop { background:#201e1999; }
h1,h2 { font-weight:700; font-size:2rem; line-height:1.2; letter-spacing:-.04em; }
h2 { font-size:1.4rem; }
.subtitle,dt { color:#645f56; margin:8px 0 26px; }
dt { margin:8px 0 0; font-size:14px; }
dd,label { font-weight:600; }
label { display:block; font-size:14px; margin-bottom:7px; }
input { width:100%; padding:12px; border:1px solid #948f85; border-radius:9px; }
input:not([name=email]) { padding-right:84px; }
button,a { cursor:pointer; font-weight:600; color:#a9371a; min-height:44px; }
a { display:inline-flex; align-items:center; }
.reveal { position:absolute; right:0; padding:0 14px; top:0; height:100%; font-size:14px; }
.primary { background:#ac361b; color:white; padding:12px 16px; border-radius:9px; }
.primary:hover { background:#882813; }
.exit { display:block; margin:18px auto 0; }
:focus-visible { outline:3px solid #176598; outline-offset:3px; }
:disabled { opacity:.65; cursor:wait; }
.error { color:#a01919; font-size:14px; margin-top:6px; }
[aria-invalid=true] { border-color:#a01919; }
[role=status] { margin-bottom:20px; background:#f3f1e8; padding:12px; border-radius:8px; }

section:has(.admin) { width:min(1100px,calc(100vw - 32px)); }
main:has(.admin) { align-content:start; padding-top:clamp(24px,6vh,72px); }
.admin nav,.toolbar,.actions { display:flex; align-items:center; justify-content:space-between; flex-wrap:wrap; gap:8px 20px; }
.admin nav:first-child { border-bottom:1px solid #e5e1d8; padding-bottom:14px; margin-bottom:12px; color:#645f56; }
.admin .exit { margin:0; }
.admin button { min-width:44px; }
.toolbar { margin:20px 0 28px; }
.totals { display:grid; gap:16px; grid-template-columns:repeat(3,1fr); }
.totals div { background:#f6f3ec; border-radius:14px; padding:18px 24px; }
.totals dt { margin:0; font-size:1rem; }
.totals dd { font-size:2.5rem; font-variant-numeric:tabular-nums; }
.totals div:nth-child(2),.live { background:#e4f3ea; color:#19573c; }
.live,.inactive { padding:6px 10px; border-radius:20px; font-weight:600; font-size:.9rem; }
.inactive { color:#655344; background:#f3eee7; }
.admin table { text-align:left; width:100%; table-layout:fixed; margin-bottom:12px; }
.admin td,.admin th { padding:14px 8px; border-bottom:1px solid #e5e1d8; }
.admin tbody th { font-weight:400; }
.admin thead { background:#f6f3ec; }
.admin th:last-child { width:190px; }
.editor { width:min(560px,calc(100vw - 32px)); max-height:90svh; }
.editor fieldset,.editor form { display:grid; gap:16px; min-width:0; grid-template-columns:minmax(0,1fr); }
.editor form { margin-top:20px; }
.editor legend { font-weight:bold; margin:8px 0 12px; }
.editor input { padding:12px; min-width:0; }
.editor fieldset p { font-size:.9rem; color:#645f56; }
.editor .actions { justify-content:flex-end; }
@media (max-width:800px) {
  .totals { grid-template-columns:1fr; }
  .admin table,.admin tbody,.admin tr,.admin td,.admin th { display:block; width:100%; }
  .admin thead { position:absolute; clip-path:inset(50%); height:1px; width:1px; overflow:hidden; }
  .admin tr { padding:14px; border:1px solid #dedbd3; border-radius:14px; margin-bottom:14px; }
  .admin td,.admin th { padding:6px 0; border:none; }
  .admin td[data-label]::before { content:attr(data-label) " · "; color:#645f56; }
}

~~~~~~

## comanda-digital-frontend/src/components.tsx

~~~~~~tsx
"use client";

import { FormEvent, ReactNode, useId, useRef, useState } from "react";

import { localKeys, save } from "./operations/model";
import { destination } from "./session";

type Problem = { message: string; fields?: Record<string,string> };

export function Field({ name, label, error }: { name: string; label: string; error?: string }) {
  const [visible, setVisible] = useState(false);
  const password = name !== "email";
  return <div>
    <label htmlFor={name}>{label}</label>
    <div className="relative">
      <input id={name} name={name} required type={!password ? "email" : visible ? "text" : "password"}
        autoComplete={!password ? "username" : name === "newPassword" ? "new-password" : "current-password"}
        aria-invalid={!!error} aria-describedby={error ? name + "-error" : undefined} />
      {password && <button type="button" className="reveal" aria-label={(visible ? "Ocultar " : "Mostrar ") + label.toLowerCase()}
        onClick={() => setVisible(!visible)}>{visible ? "Ocultar" : "Mostrar"}</button>}
    </div>
    {error && <p className="error" id={name + "-error"}>{error}</p>}
  </div>;
}

export function Submit({ busy, children }: { busy: boolean; children: ReactNode }) {
  return <button className="primary" disabled={busy} aria-busy={busy}>{busy ? "Aguarde…" : children}</button>;
}

export function SessionForm({ change = false, requiredChange, notice }: {
  change?: boolean; requiredChange?: boolean; notice?: string;
}) {
  const [problem, setProblem] = useState<Problem>();
  const [busy, setBusy] = useState(false);
  const lock = useRef(false);
  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (lock.current) return;
    const form = event.currentTarget;
    const body = Object.fromEntries(new FormData(form));
    lock.current = true;
    setBusy(true);
    setProblem(undefined);
    try {
      const response = await fetch(change ? "/api/auth/change-password" : "/api/auth/login", {
        method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body),
      });
      if (response.ok || (change && response.status === 401)) {
        window.location.replace(change ? (response.ok ? "/login?aviso=senha" : "/login")
          : destination(await response.json()));
        return;
      }
      const failure: Problem = await response.json();
      setProblem(failure);
      requestAnimationFrame(() => {
        const inputs = Array.from(form.querySelectorAll("input"));
        (inputs.find(input => failure.fields?.[input.name]) ?? inputs[0])?.focus();
      });
    } catch {
      setProblem({ message: "Sem conexão. Tente novamente." });
    }
    lock.current = false;
    setBusy(false);
  }
  return <>
    <h1>{change ? "Alterar senha" : "Entrar"}</h1>
    <p className="subtitle">{change ? (requiredChange ? "Para continuar, substitua sua senha temporária. " : "") +
      "Use pelo menos 8 caracteres e até 72 bytes." : "Use o e-mail e a senha da sua conta."}</p>
    {notice && <p role="status">{notice}</p>}
    <form method="post" className="grid gap-5" onSubmit={submit} noValidate>
      {change ? <Field name="currentPassword" label="Senha atual" error={problem?.fields?.currentPassword} />
        : <Field name="email" label="E-mail" error={problem?.fields?.email} />}
      {change ? <Field name="newPassword" label="Nova senha" error={problem?.fields?.newPassword} />
        : <Field name="password" label="Senha" error={problem?.fields?.password} />}
      {problem && <p className="error" role="alert">{problem.message}</p>}
      <Submit busy={busy}>{change ? "Salvar nova senha" : "Entrar"}</Submit>
    </form>
  </>;
}

export function Logout() {
  const dialog = useRef<HTMLDialogElement>(null);
  const titleId = useId();
  const lock = useRef(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState(false);
  const [pending,setPending]=useState(false);
  async function logout() {
    if (lock.current) return;
    lock.current = true;
    setError(false);
    setBusy(true);
    try {
      const response = await fetch("/api/auth/logout", { method: "POST" });
      if (response.status === 204 || response.status === 503) {
        localKeys("cd4:").forEach(key=>save(key));
        window.location.replace(response.ok ? "/login" : "/login?aviso=saida");
        return;
      }
    } catch { /* Sem resposta do BFF, o navegador ainda pode ter o cookie. */ }
    setError(true);
    lock.current = false;
    setBusy(false);
  }
  return <>
    <button className="exit" onClick={() => {setPending(localKeys("cd4:").length>0);dialog.current?.showModal();}}>Sair</button>
    <dialog ref={dialog} aria-labelledby={titleId} onCancel={e => { if (busy) e.preventDefault(); }}>
      <h2 id={titleId}>Sair de todos os dispositivos?</h2>
      {pending && <p>Há pendências locais. Sair apaga os rascunhos e as confirmações pendentes desta aba.</p>}
      {error && <p role="alert" className="error">Não foi possível sair. Tente novamente.</p>}
      <div className="flex gap-5 mt-5">
        <button disabled={busy} onClick={() => dialog.current?.close()}>Cancelar</button>
        <button disabled={busy} aria-busy={busy} className="primary" onClick={logout}>
          {busy ? "Aguarde…" : "Confirmar saída"}
        </button>
      </div>
    </dialog>
  </>;
}

~~~~~~

## comanda-digital-frontend/src/operation-contracts.ts

~~~~~~ts
import { pagination, uuid } from "./contracts";
import { project } from "./store-contracts";

type Rule = (value:unknown)=>boolean;
type Rules = Record<string,Rule>;
export const canonical = new RegExp("^"+uuid+"$");
const matches = (pattern:RegExp):Rule => v=>typeof v==="string" && pattern.test(v);
const id=matches(canonical);
const integer:Rule=v=>Number.isSafeInteger(v) && Number(v)>=0;
const string:Rule=v=>typeof v==="string";
const text=(max:number):Rule=>v=>typeof v==="string" && v.length>0 && v.trim()===v &&
  [...v].length<=max && !/[\p{Cc}\p{Cs}]/u.test(v);
const nullable=(rule:Rule):Rule=>v=>v===null || rule(v);
const money=matches(/^(0|[1-9]\d{0,17})\.\d{2}$/);
const price=matches(/^(?!0\.00$)(0|[1-9]\d{0,11})\.\d{2}$/);
const method=matches(/^(CASH|PIX|CREDIT_CARD|DEBIT_CARD)$/);
const destination=matches(/^(KITCHEN|BAR)$/);
const productionStatus=matches(/^(PENDING|IN_PROGRESS|READY|DELIVERED)$/);
const serviceType=matches(/^(TABLE|COUNTER)$/);
const state=matches(/^(FREE|OCCUPIED|CLOSING)$/);
const status=matches(/^(OPEN|CLOSING|CLOSED|CANCELLED)$/);
const version=integer;
const exact=(data:unknown,rules:Rules)=>Object.keys(project(data,rules)).length===Object.keys(data as object).length;
const ids:Rule=v=>{
  if(typeof v!=="string") return false;
  const list=v.toLowerCase().split(",");
  return list.length<=50 && list.every(id) && new Set(list).size===list.length;
};
const filters:Record<string,Rules>={
  tables:{state}, categories:{}, products:{categoryId:id,ids}, orders:{serviceType,status:matches(/^(OPEN|CLOSING)$/)},
  kitchen:{destination}, "ready-items":{},
};
const collections=new Map([["/orders","orders"],["/orders/products","products"],["/orders/categories","categories"],
  ["/orders/tables","tables"],["/orders/ready-items","ready-items"],["/kitchen/items","kitchen"]]);
const order=new RegExp("^/orders/"+uuid+"(?:/(closing|reopen|cancel|batches|payments))?$");
export function operation(path:string,verb:string) {
  const collection=collections.get(path);
  if(collection==="orders" && verb==="POST") return {name:"open",methods:["POST"]};
  if(collection) return {name:collection,methods:["GET"]};
  const match=order.exec(path);
  if(match) return match[1]?{name:match[1],methods:["POST"]}:{name:"detail",methods:["GET"]};
  if(new RegExp("^/orders/items/"+uuid+"/deliver$").test(path)) return {name:"deliver",methods:["POST"]};
  if(new RegExp("^/kitchen/items/"+uuid+"/advance$").test(path)) return {name:"advance",methods:["POST"]};
}

export function operationQuery(name:string,params:URLSearchParams) {
  if(!params.size) return "";
  if(!filters[name]) return null;
  const rest=new URLSearchParams(params);
  for(const [key,rule] of Object.entries(filters[name])) {
    if(rest.has(key) && (rest.getAll(key).length!==1 || !rule(rest.get(key)))) return null;
    rest.delete(key);
  }
  return pagination(rest)===null?null:"?"+params.toString();
}

function line(row:unknown) {
  const rules:Rules={productId:id,quantity:v=>integer(v)&&Number(v)>=1&&Number(v)<=999,expectedUnitPrice:price};
  if(Object.hasOwn(row as object,"notes")) rules.notes=text(250);
  return exact(row,rules);
}

export function operationBody(name:string,input:unknown) {
  const data=input as Record<string,unknown>;
  switch(name) {
    case "open":return data.serviceType==="TABLE"?exact(data,{serviceType,tableId:id}):exact(data,{serviceType,customerLabel:text(80)});
    case "batches":return exact(data,{version,items:v=>Array.isArray(v)&&v.length>=1&&v.length<=50&&v.every(line)});
    case "cancel":return exact(data,{version,reason:text(250)});
    case "payments":{
      const rules:Rules={version,method,receivedAmount:money};
      if("overrideReason" in data || "overridePendingProduction" in data)
        Object.assign(rules,{overrideReason:text(250),overridePendingProduction:(v:unknown)=>v===true});
      return exact(data,rules);
    }
    case "advance":return exact(data,{version,productionStatus:matches(/^(IN_PROGRESS|READY)$/)});
    case "deliver":case "closing":case "reopen":return exact(data,{version});
    default:return false;
  }
}

const orderState={orderId:id,number:matches(/^\d{9}$/),version,status};
const identity={orderId:id,number:orderState.number,serviceType,tableLabel:nullable(string),customerLabel:nullable(string)};
const summary={...identity,status,version,openedAt:string,subtotal:money};
const item={batchId:id,itemId:id,productName:string,quantity:integer,notes:nullable(string),sentAt:string,destination,productionStatus,version};
const card={...identity,...item,startedAt:nullable(string),readyAt:nullable(string)};
const changed={itemId:id,version,productionStatus,changedAt:string};
const outputs:Record<string,Rules>={
  orders:summary,tables:{tableId:id,label:string,capacity:integer,state,orderId:nullable(id),number:nullable(orderState.number)},
  products:{id,categoryId:id,name:string,destination,price},categories:{id,name:string},kitchen:card,"ready-items":card,
  open:orderState,closing:orderState,cancel:orderState,reopen:orderState,advance:changed,deliver:changed,
  batches:{...orderState,batchId:id,sentAt:string,subtotal:money,itemIds:v=>Array.isArray(v)&&v.every(id)},
  payments:{...orderState,paymentId:id,paymentStatus:matches(/^CONFIRMED$/),method,receivedAmount:money,
    appliedAmount:money,changeAmount:money,confirmedAt:string},
};
export function operationResult(name:string,data:unknown,http:number) {
  if(http!==(["open","batches","payments"].includes(name)?201:200)) throw new Error();
  if(name!=="detail"&&!filters[name]) return project(data,outputs[name]);
  const result=project(data,{...(name==="detail"?summary:{page:integer,size:integer,totalElements:integer}),items:Array.isArray});
  if(!Array.isArray(result.items)) throw new Error();
  const rules=name==="detail"?{...item,unitPrice:price,totalPrice:money}:outputs[name];
  return {...result,items:result.items.map(row=>project(row,rules))};
}

~~~~~~

## comanda-digital-frontend/src/operations/cart.tsx

~~~~~~tsx
import { useState } from "react";
import { Collection, useView } from "./live";
import { estimate, money, restore, save, type Line, type Page, type Product } from "./model";
import { destinations } from "../app/gestao/model";
import type { Act } from "./workstation";

type Draft={lines:Line[];version:number};

export function Cart({storage,version,epoch,act,disabled,changed}:{
  storage:string;version:number;epoch:number;act:Act;disabled:boolean;changed:(ok:boolean)=>void;
}) {
  const [draft,setDraft]=useState<Draft>(()=>restore<Draft>(storage)??{lines:[],version});
  const [category,setCategory]=useState("");
  const {lines}=draft;
  const ids=[...new Set(lines.map(line=>line.productId))].join(",");
  const current=useView<Page<Product>>(ids?"/orders/products?size=50&ids="+ids:"",epoch,false);
  const products=new Map(current.data?.items.map(p=>[p.id,p]));
  const unavailable=lines.some(line=>!products.has(line.productId));
  const review=lines.map(line=>({...line,expectedUnitPrice:products.get(line.productId)?.price??line.expectedUnitPrice}));
  const priceChange=review.some((line,i)=>line.expectedUnitPrice!==lines[i].expectedUnitPrice);
  const update=(next:Line[],revision=draft.version)=>{
    const value={version:revision,lines:next};
    setDraft(value);
    changed(save(storage,next.length?value:undefined));
  };
  const edit=(index:number,patch:Partial<Line>)=>update(lines.map((line,i)=>i===index?{...line,...patch}:line));
  const menu="/orders/products"+(category?"?categoryId="+category:"");
  return <div className="cart">
    <Collection<{name:string;id:string}> title="Categorias" url="/orders/categories" live={false} grid epoch={epoch}
      render={row=><button key={row.id} aria-pressed={category===row.id} onClick={()=>setCategory(category===row.id?"":row.id)}>{row.name}</button>}/>
    {category && <button onClick={()=>setCategory("")}>Todas as categorias</button>}
    <Collection<Product> title="Produtos" key={menu} url={menu} live={false} epoch={epoch} grid
      render={p=><button key={p.id} disabled={disabled||lines.length>=50}
        onClick={()=>update([...lines,{productId:p.id,name:p.name,expectedUnitPrice:p.price,quantity:1}],lines.length?draft.version:version)}>
        {p.name} · {money(p.price)}<br/>{destinations[p.destination]}</button>}/>
    <h2>Carrinho · {lines.length}/50</h2>
    {!lines.length?<p>Selecione um produto para começar.</p>:<>
      <p>Rascunho</p>{current.notice}
      <form onSubmit={event=>{
        event.preventDefault();
        const items=lines.map(({productId,quantity,expectedUnitPrice,notes})=>
          ({productId,quantity,expectedUnitPrice,...(notes?.trim()?{notes:notes.trim()}:{})}));
        act("batches",{version,items},"Enviar "+items.length+" linha(s) · "+estimate(lines));
      }}>
        <fieldset disabled={disabled} className="stack">
          {lines.map((line,i)=><div className="tile" key={i}>
            <strong>{line.name} · {money(line.expectedUnitPrice)}</strong>
            {current.fresh && (!products.has(line.productId)?<p className="error">Indisponível. Remova ou substitua.</p>:
              review[i].expectedUnitPrice!==line.expectedUnitPrice && <p>Preço atual {money(review[i].expectedUnitPrice)}</p>)}
            <label>Quantidade<input type="number" required min={1} max={999} step={1} value={line.quantity||""}
              onChange={e=>edit(i,{quantity:Math.min(1000,Math.trunc(Number(e.target.value))||0)})}/></label>
            <label>Observação<input maxLength={250} value={line.notes??""} onChange={e=>edit(i,{notes:e.target.value})}/></label>
            <button type="button" onClick={()=>update(lines.filter((_,j)=>i!==j))}>Remover</button>
          </div>)}
          <strong>Total estimado {estimate(lines)}</strong>
          {current.fresh && !unavailable && priceChange && <div>
            <p>Novo total {estimate(review)}</p>
            <button type="button" onClick={()=>update(review,version)}>Confirmar novos preços</button>
          </div>}
          {draft.version!==version && <p>A comanda mudou. Revise o rascunho antes do envio.</p>}
          <button className="primary" disabled={!current.fresh||priceChange||unavailable}>Enviar pedido</button>
          <button type="button" onClick={()=>update([])}>Descartar rascunho</button>
        </fieldset>
      </form>
    </>}
  </div>;
}

~~~~~~

## comanda-digital-frontend/src/operations/detail.tsx

~~~~~~tsx
import { useState } from "react";
import { Cart } from "./cart";
import { identify, labels, methods, money, restore, save, type Detail, type Line } from "./model";
import type { Act } from "./workstation";

export function Consumption({order,checkout,manager,disabled,act,storage,epoch,changed}:{
  order:Detail;checkout:boolean;manager:boolean;disabled:boolean;act:Act;storage:string;epoch:number;changed:(ok:boolean)=>void;
}) {
  const [method,setMethod]=useState("");
  const [override,setOverride]=useState(false);
  const [reason,setReason]=useState("");
  const pending=order.serviceType==="TABLE" && order.items.some(i=>["PENDING","IN_PROGRESS"].includes(i.productionStatus));
  const open=order.status==="OPEN";
  const version=order.version;
  const empty=!order.items.length;
  const active=open || order.status==="CLOSING";
  return <article>
    <h2>{identify(order)}</h2><span className="live">{labels[order.status]}</span>
    {empty?<p>Sem consumo</p>:order.items.map(item=><div key={item.itemId} className="entry">
      <strong>{item.quantity} × {item.productName}</strong> · {item.destination==="BAR"?"Bar":"Cozinha"} · {labels[item.productionStatus]}
      {item.notes && <p>{item.notes}</p>}
      <p>{money(item.unitPrice)} cada · {money(item.totalPrice)}</p>
    </div>)}
    <h3>Subtotal {money(order.subtotal)}</h3>
    {active && <fieldset disabled={disabled} className="stack">
      {!empty && <button onClick={()=>act(open?"closing":"reopen",{version},open?"Solicitar conta":"Reabrir comanda")}>
        {open?"Solicitar conta":"Reabrir comanda"}</button>}
      {!checkout && empty && <form onSubmit={e=>{
        e.preventDefault();
        act("cancel",{version,reason:reason.trim()},"Encerrar sem consumo · "+reason.trim());
      }}>
        <label>Motivo do encerramento<input required pattern=".*\S.*" maxLength={250} value={reason} onChange={e=>setReason(e.target.value)}/></label>
        <button>Encerrar sem consumo</button>
      </form>}
      {checkout && !empty && <form className="stack" onSubmit={e=>{
        e.preventDefault();
        act("payments",{version,method,receivedAmount:order.subtotal,...(pending&&override?
          {overridePendingProduction:true,overrideReason:reason.trim()}:{})},
          "Confirmar recebimento manual de "+money(order.subtotal)+" · "+methods[method]+(pending?" · "+reason.trim():""));
      }}>
        <label>Valor exato<input readOnly value={money(order.subtotal)}/></label>
        <label>Forma de pagamento<select required value={method} onChange={e=>setMethod(e.target.value)}>
          <option value="">Selecione</option>{Object.entries(methods).map(([key,name])=><option key={key} value={key}>{name}</option>)}
        </select></label>
        {pending && <p>Há itens com preparo pendente.</p>}
        {pending && manager && <>
          <label className="check"><input type="checkbox" checked={override} onChange={e=>setOverride(e.target.checked)}/>Fechar com preparo pendente</label>
          {override && <label>Motivo da exceção<input required pattern=".*\S.*" maxLength={250} value={reason} onChange={e=>setReason(e.target.value)}/></label>}
        </>}
        <button className="primary" disabled={pending&&(!manager||!override)}>Receber pagamento</button>
      </form>}
    </fieldset>}
    {!checkout && open && <Cart {...{storage,version,epoch,act,disabled,changed}}/>}
    {!checkout && !open && <SavedDraft storage={storage} changed={changed}/>}
  </article>;
}

function SavedDraft({storage,changed}:{storage:string;changed:(ok:boolean)=>void}) {
  const draft=restore<{lines:Line[]}>(storage);
  return draft?<div><p>Rascunho não enviado · {draft.lines.map(l=>l.name).join(", ")}</p>
    <button onClick={()=>changed(save(storage))}>Descartar rascunho</button></div>:null;
}

~~~~~~

## comanda-digital-frontend/src/operations/live.tsx

~~~~~~tsx
import { useEffect, useState, type ReactNode } from "react";
import type { Page } from "./model";

type Snapshot<T>={url:string;data?:T;time?:number;error?:string;denied?:boolean;epoch:number};

export function useView<T>(url:string,epoch:number,live=true) {
  const [view,setView]=useState<Snapshot<T>>();
  const [retry,setRetry]=useState(0);
  useEffect(()=>{
    if(!url) return;
    let active=true, running=false, stopped=false;
    const controller=new AbortController();
    async function read() {
      if(running || stopped || document.hidden) return;
      running=true;
      try {
        const response=await fetch("/api"+url,{cache:"no-store",signal:AbortSignal.any([controller.signal,AbortSignal.timeout(12000)])});
        if(!active) return;
        if([401,403].includes(response.status)) {
          stopped=true;
          setView({url,epoch,denied:true,error:"Sessão ou acesso inválido."});
          return;
        }
        if(!response.ok) throw new Error();
        const data=await response.json() as T;
        if(active) setView({url,data,epoch,time:Date.now()});
      } catch {
        if(active) setView(previous=>({...(previous?.url===url?previous:{}),url,epoch,error:"Sem conexão ou leitura indisponível. Dados desatualizados."}));
      } finally { running=false; }
    }
    void read();
    const timer=live?window.setInterval(read,5000):undefined;
    document.addEventListener("visibilitychange",read);
    return ()=>{active=false;controller.abort();clearInterval(timer);document.removeEventListener("visibilitychange",read);};
  },[url,epoch,live,retry]);
  const current=view?.url===url?view:undefined;
  const refresh=()=>setRetry(n=>n+1);
  const notice=current?.denied?<p role="alert">{current.error} <a href="/login">Entrar novamente</a></p>:
    <div className="sync">
      {current?.error?<span role="alert">{current.error}</span>:current?.time?
        <span>Conectado · Última atualização {new Date(current.time).toLocaleTimeString("pt-BR")}</span>:"Carregando…"}
      <button onClick={refresh}>{current?.error?"Tentar novamente":"Atualizar"}</button>
    </div>;
  return {data:current?.data,notice,refresh,fresh:current?.epoch===epoch&&!current.error,time:current?.time};
}

export function Collection<T>({url,epoch,title,render,live=true,grid=false}:{
  url:string;epoch:number;title:string;render:(row:T,time:number)=>ReactNode;live?:boolean;grid?:boolean;
}) {
  const [page,setPage]=useState(0);
  const {data,notice,time}=useView<Page<T>>(url+(url.includes("?")?"&":"?")+"page="+page,epoch,live);
  return <div className="collection">
    <h2>{title}</h2>{notice}
    {data && <>
      {!data.items.length && <p>Nenhum resultado.</p>}
      <div className={grid?"tile-grid":"stack"}>{data.items.map(row=>render(row,time!))}</div>
      {(page>0 || data.totalElements>data.size) && <nav aria-label={"Páginas de "+title}>
        <button disabled={!page} onClick={()=>setPage(page-1)}>Anterior</button>
        Página {page+1}
        <button disabled={(page+1)*data.size>=data.totalElements} onClick={()=>setPage(page+1)}>Próxima</button>
      </nav>}
    </>}
  </div>;
}

export function Tabs({options,value,change}:{options:Record<string,string>;value:string;change:(next:string)=>void}) {
  return <div className="tabs">{Object.entries(options).map(([id,label])=>
    <button key={id} aria-pressed={value===id} onClick={()=>change(id)}>{label}</button>)}</div>;
}

~~~~~~

## comanda-digital-frontend/src/operations/model.ts

~~~~~~ts
import { localized } from "../app/gestao/model";

export type Area="salao"|"cozinha"|"caixa";
export type Page<T>={items:T[];page:number;size:number;totalElements:number};
export type Ticket={orderId:string;number:string;tableLabel:string|null;customerLabel:string|null;serviceType:string};
type Item={itemId:string;productName:string;quantity:number;notes:string|null;sentAt:string;
  destination:string;productionStatus:string;version:number};
export type Card=Ticket & Item;
export type Summary=Ticket & {subtotal:string;status:string;version:number};
export type Detail=Summary & {items:(Item & {unitPrice:string;totalPrice:string})[]};
export type Table={tableId:string;label:string;capacity:number;state:string;orderId:string|null;number:string|null};
export type Product={id:string;name:string;price:string;destination:string};
export type Line={productId:string;name:string;expectedUnitPrice:string;quantity:number;notes?:string};
export type Intent={key:string;path:string;body:string};
export type Receipt={number:string;receivedAmount:string;method:string;confirmedAt:string};
export const methods:Record<string,string>={CASH:"Dinheiro",PIX:"Pix",CREDIT_CARD:"Cartão de crédito",DEBIT_CARD:"Cartão de débito"};
export const labels:Record<string,string>={OPEN:"Aberta",CLOSING:"Fechando",CLOSED:"Paga",CANCELLED:"Encerrada",
  PENDING:"Na fila",IN_PROGRESS:"Em preparo",READY:"Pronto",DELIVERED:"Entregue",FREE:"Livre",OCCUPIED:"Ocupada"};
export const identify=(order:Ticket)=>(order.tableLabel?"Mesa "+order.tableLabel:"Balcão · "+order.customerLabel)+" · Nº "+order.number;
export const money=(value:string)=>"R$ "+localized(value);
export function estimate(lines:Line[]) {
  const cents=lines.reduce((sum,line)=>sum+BigInt(line.expectedUnitPrice.replace(".",""))*BigInt(line.quantity),BigInt(0));
  const value=String(cents).padStart(3,"0");
  return money(value.slice(0,-2)+"."+value.slice(-2));
}

export function save(key:string,value?:unknown) {
  try {
    if (value===undefined) sessionStorage.removeItem(key);
    else sessionStorage.setItem(key,JSON.stringify(value));
    return true;
  } catch { return false; }
}

export function restore<T>(key:string):T|undefined {
  try { return JSON.parse(sessionStorage.getItem(key)??"null")??undefined; }
  catch { return undefined; }
}

export function localKeys(prefix:string) {
  try { return Object.keys(sessionStorage).filter(key=>key.startsWith(prefix)); }
  catch { return []; }
}

~~~~~~

## comanda-digital-frontend/src/operations/workstation.tsx

~~~~~~tsx
"use client";

import { useEffect, useRef, useState } from "react";
import type { Identity } from "../session";
import { canonical, operation, operationBody } from "../operation-contracts";
import { Logout } from "../components";
import { HistoryGuard } from "../app/gestao/history";
import { destinations, roles } from "../app/gestao/model";
import { Collection, Tabs, useView } from "./live";
import { Consumption } from "./detail";
import { identify, labels, localKeys, methods, money, restore, save,
  type Area, type Card, type Detail, type Intent, type Receipt, type Summary, type Table } from "./model";

const titles={salao:"Salão",cozinha:"Cozinha",caixa:"Caixa"};
export type Act=(action:string,body:object,title:string)=>void;
type Confirmation={path:string;body:object;title:string;snapshot?:string};

export function Workstation({area,user}:{area:Area;user:Identity}) {
  const manager=user.role==="OWNER"||user.role==="MANAGER";
  const prefix="cd4:"+user.tenantId+":"+user.id+":";
  const drafts=prefix+"draft:";
  const slot=prefix+"intent:"+area+":";
  const [hydrated,setHydrated]=useState(false);
  const [selected,select]=useState("");
  const [epoch,refresh]=useState(0);
  const [cartGeneration,resetCart]=useState(0);
  const [pending,setPending]=useState<Intent>();
  const [busy,setBusy]=useState(false);
  const [error,setError]=useState("");
  const [success,setSuccess]=useState("");
  const [unsafe,setUnsafe]=useState(false);
  const [saved,setSaved]=useState<string[]>([]);
  const [receipt,setReceipt]=useState<Receipt>();
  const [confirmation,confirm]=useState<Confirmation>();
  const dialog=useRef<HTMLDialogElement>(null);
  const lock=useRef(false);
  const [filter,setFilter]=useState("");
  const [customer,setCustomer]=useState("");
  const kitchen=area==="cozinha",checkout=area==="caixa",ready=filter==="ready";
  const detail=useView<Detail>(selected?"/orders/"+selected:"",epoch);
  const disabled=!!pending||busy||!hydrated;
  const snapshot=JSON.stringify(detail.data);
  const outdated=!!confirmation?.snapshot && (!detail.fresh||confirmation.snapshot!==snapshot);
  function changed(ok:boolean) {
    if(!ok) setUnsafe(true);
    setSaved(localKeys(drafts));
  }
  useEffect(()=>{
    const recover=()=>{
      const key=localKeys(slot)[0];
      const pending=key?restore<Intent>(key):undefined;
      const keys=localKeys(drafts);
      setSaved(keys);
      setPending(pending);
      if(area==="salao") {
        const target=pending?.path.split("/")[2]??keys[0]?.slice(drafts.length);
        if(target&&canonical.test(target)) select(target);
      }
      setHydrated(true);
    };
    const timer=setTimeout(recover,0);
    return ()=>clearTimeout(timer);
  },[area,drafts,slot]);
  useEffect(()=>{
    function warn(e:BeforeUnloadEvent) {
      if(localKeys(prefix).length||unsafe) {e.preventDefault(); e.returnValue=true;}
    }
    window.addEventListener("beforeunload",warn);
    return ()=>window.removeEventListener("beforeunload",warn);
  },[prefix,unsafe]);
  useEffect(()=>{ if(confirmation) dialog.current?.showModal(); },[confirmation]);

  function choose(id:string) {
    select(id);
    setReceipt(undefined);
    setSuccess("");
    setError("");
  }

  async function execute(intent:Intent) {
    if(lock.current) return;
    const {path,key,body}=intent;
    const op=operation(path,"POST");
    try {
      if(!op?.methods.includes("POST")||!canonical.test(key)||!operationBody(op.name,JSON.parse(body))) throw new Error();
    } catch {
      setError("Confira os dados da operação.");
      return;
    }
    const storage=slot+op.name;
    lock.current=true;
    setSuccess(""); setError("");
    if(!save(storage,intent)) {
      setUnsafe(true);
      if(!window.confirm("Sem armazenamento. Não será possível recuperar o envio após recarregar. Continuar?")) {
        lock.current=false;
        return;
      }
    }
    setPending(intent);
    setBusy(true);
    try {
      const response=await fetch("/api"+path,{method:"POST",headers:{"Content-Type":"application/json","Idempotency-Key":key},
        body,signal:AbortSignal.timeout(15000)});
      if(response.status>=500) throw new Error();
      const data=await response.json();
      if(response.status===401) {window.location.replace("/login");return;}
      if(!save(storage)) setUnsafe(true);
      setPending(undefined);
      refresh(n=>n+1);
      const target=path.split("/")[2];
      if(!response.ok) {
        if(op.name==="batches") select(target);
        setError(data.message);
        return;
      }
      setSuccess(op.name==="batches"?"Enviado":op.name==="payments"?"Pagamento confirmado":"Ação confirmada");
      if(op.name==="batches") {
        changed(save(drafts+target));
        resetCart(n=>n+1);
      }
      if(op.name==="open") {select(data.orderId);setCustomer("");}
      if(op.name==="payments") {setReceipt(data);select("");}
      if(op.name==="cancel") select("");
    } catch {
      setError("Resultado incerto. Verifique com a mesma chave antes de continuar.");
    } finally {lock.current=false;setBusy(false);}
  }

  function submit(path:string,body:object) {
    if(!disabled) void execute({path,body:JSON.stringify(body),key:crypto.randomUUID()});
  }

  const act:Act=(action,body,title)=>{
    if(detail.data) confirm({path:"/orders/"+selected+"/"+action,body,title:title+" · "+identify(detail.data),snapshot});
  };
  const tables="/orders/tables"+(filter?"?state="+filter:"");
  const queue=ready?"/orders/ready-items":"/kitchen/items"+(filter?"?destination="+filter:"");
  return <div className="admin store ops">
    <HistoryGuard/>
    <nav aria-label="Conta">
      <div><strong>{user.tenantName}</strong><br/>{user.name} · {roles[user.role]}</div>
      <div className="actions"><a href="/alterar-senha">Alterar senha</a><Logout/></div>
    </nav>
    {manager && <a href="/gestao">← Voltar à gestão</a>}
    <h1>{titles[area]}</h1>
    {unsafe && <p role="alert">Armazenamento indisponível. Não feche esta aba.</p>}
    {error && <p role="alert" className="error">{error}</p>}
    {success && <p role="status" className="toast">{success}</p>}
    {pending && <div className="tile"><strong>Aguardando confirmação</strong>
      <button disabled={busy} onClick={()=>execute(pending)}>{pending.path.endsWith("/payments")?"Verificar pagamento":"Verificar envio"}</button>
    </div>}
    {receipt && <article className="tile"><h2>Comprovante · Nº {receipt.number}</h2>
      <p>{methods[receipt.method]} · {money(receipt.receivedAmount)}</p>
      <p>{new Date(receipt.confirmedAt).toLocaleString("pt-BR")}</p></article>}
    {!checkout && <Tabs value={filter} change={next=>{setFilter(next);choose("");}}
      options={kitchen?{"":"Todos",KITCHEN:"Cozinha",BAR:"Bar"}:
        {"":"Todas",FREE:"Livres",OCCUPIED:"Ocupadas",CLOSING:"Fechando",counter:"Balcão",ready:"Prontos"}}/>}
    {area==="salao" && saved.map((key,i)=><button key={key} onClick={()=>{setFilter("");choose(key.slice(drafts.length));}}>
      Retomar rascunho {i+1}</button>)}
    {kitchen||ready?<Collection<Card> title={ready?"Prontos":"Fila de preparo"} key={queue} url={queue} epoch={epoch} grid
      render={(row,time)=>{
        const start=row.productionStatus==="PENDING";
        return <article key={row.itemId} className="production">
          <div>{destinations[row.destination]} · {Math.max(0,Math.floor((time-Date.parse(row.sentAt))/60000))} min</div>
          <strong>{identify(row)}</strong><h3>{row.quantity} × {row.productName}</h3>
          {row.notes && <p>{row.notes}</p>}
          <div>{labels[row.productionStatus]}</div>
          <button disabled={disabled} onClick={()=>ready?submit("/orders/items/"+row.itemId+"/deliver",{version:row.version}):
            submit("/kitchen/items/"+row.itemId+"/advance",{version:row.version,productionStatus:start?"IN_PROGRESS":"READY"})}>
            {ready?"Marcar como entregue":start?"Iniciar preparo":"Marcar como pronto"}</button>
        </article>;
      }}/>:<div className="split">
      <div>
        {filter==="counter" && <form onSubmit={e=>{
          e.preventDefault();
          confirm({path:"/orders",body:{serviceType:"COUNTER",customerLabel:customer.trim()},title:"Abrir balcão · "+customer.trim()});
        }}>
          <label>Nome ou senha de retirada<input required pattern=".*\S.*" maxLength={80} value={customer} onChange={e=>setCustomer(e.target.value)}/></label>
          <button disabled={disabled} className="primary">Abrir balcão</button>
        </form>}
        {checkout||filter==="counter"?<Collection<Summary> title="Comandas ativas" epoch={epoch}
          url={checkout?"/orders":"/orders?serviceType=COUNTER"} render={row=>
            <button className="tile" key={row.orderId} aria-pressed={selected===row.orderId} onClick={()=>choose(row.orderId)}>
              {identify(row)}<br/>{labels[row.status]} · {money(row.subtotal)}</button>}/>:
          <Collection<Table> title="Mesas" key={tables} url={tables} epoch={epoch} grid render={row=>
            <button key={row.tableId} disabled={disabled&&!row.orderId} aria-pressed={selected===row.orderId}
              onClick={()=>row.orderId?choose(row.orderId):confirm({path:"/orders",title:"Abrir mesa "+row.label,
                body:{serviceType:"TABLE",tableId:row.tableId}})}>
              Mesa {row.label} · {labels[row.state]}<br/>{row.number?"Nº "+row.number:row.capacity+" lugares"}</button>}/>}
      </div>
      {selected?<div>{detail.notice}
        {detail.data && <Consumption key={selected+":"+cartGeneration} order={detail.data} checkout={checkout}
          manager={manager} disabled={disabled||!detail.fresh} act={act} storage={drafts+selected} epoch={epoch} changed={changed}/>}
      </div>:<p className="subtitle">{checkout?"Selecione uma comanda para conferir o consumo.":"Abra ou selecione um atendimento."}</p>}
    </div>}
    <dialog ref={dialog} aria-labelledby="confirm-title" onClose={()=>confirm(undefined)}>
      <h2 id="confirm-title">{confirmation?.title}</h2>
      {outdated && <p role="alert">A comanda mudou. Volte e confira os dados.</p>}
      <div className="actions"><button onClick={()=>dialog.current?.close()}>Voltar</button>
        <button className="primary" disabled={disabled||outdated} onClick={()=>{
          dialog.current?.close();
          if(confirmation) submit(confirmation.path,confirmation.body);
        }}>Confirmar</button></div>
    </dialog>
  </div>;
}

~~~~~~

## comanda-digital-frontend/src/proxy.ts

~~~~~~ts
import { NextRequest, NextResponse } from "next/server";
import { backend, cookieName, destination, permitted, identity } from "./session";

export const config = { matcher: ["/gestao/:path*", "/salao/:path*", "/cozinha/:path*", "/caixa/:path*"] };

function notice(status: number, title: string, href: string, label: string) {
  return new NextResponse(`<!doctype html><html lang="pt-BR"><meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${title}</title><main><h1>${title}</h1><a style="display:inline-block;padding:16px" href="${href}">${label}</a></main></html>`,
    { status, headers: { "Content-Type":"text/html; charset=utf-8", "Cache-Control":"private, no-store" } });
}

export async function proxy(req: NextRequest) {
  const redirect = (path: string) => NextResponse.redirect(new URL(path,req.url),
    {headers:{"Cache-Control":"private, no-store"}});
  const retry = () => notice(503,"Serviço indisponível","","Tentar novamente");
  const token = req.cookies.get(cookieName)?.value;
  if (!token) return redirect("/login");
  try {
    const response = await backend("GET","/auth/me",token);
    if (response.status === 401) return redirect("/login");
    if (!response.ok) return retry();
    const user = identity(await response.json());
    if (typeof user.mustChangePassword !== "boolean" ||
        !["OWNER","MANAGER","ADMIN","WAITER","KITCHEN","CASHIER"].includes(user.role)) return retry();
    if (user.mustChangePassword) return redirect("/alterar-senha");
    const target = destination(user);
    if (!permitted(user,req.nextUrl.pathname.split("/")[1])) return notice(403,"Acesso negado",target,"Voltar ao início");
    return NextResponse.next();
  } catch {
    return retry();
  }
}

~~~~~~

## comanda-digital-frontend/src/session.ts

~~~~~~ts
export const cookieName = "cd_session";
export type Identity = {
  id: string;
  name: string;
  email: string;
  role: "ADMIN" | "OWNER" | "MANAGER" | "WAITER" | "CASHIER" | "KITCHEN";
  tenantId: string | null;
  tenantName: string | null;
  mustChangePassword: boolean;
};

export function destination(user: Identity) {
  return user.mustChangePassword ? "/alterar-senha" : user.role === "ADMIN" ? "/admin"
    : user.role === "OWNER" || user.role === "MANAGER" ? "/gestao" :
    user.role === "WAITER" ? "/salao" : user.role === "KITCHEN" ? "/cozinha" : "/caixa";
}

export function permitted(user: Identity, area: string) {
  if (user.mustChangePassword) return false;
  if (["OWNER","MANAGER"].includes(user.role)) return ["gestao","salao","cozinha","caixa"].includes(area);
  return destination(user) === "/"+area;
}

export function identity({ id, name, email, role, tenantId, tenantName, mustChangePassword }: Identity): Identity {
  return { id, name, email, role, tenantId, tenantName, mustChangePassword };
}

export function backend(method: string, path: string, token?: string, body?: string, key?: string) {
  const base = process.env.API_URL?.replace(/\/+$/, "");
  return fetch(base + path, {
    method,
    headers: {
      ...(token ? { Authorization: "Bearer " + token } : {}),
      ...(key ? { "Idempotency-Key":key } : {}),
      ...(body ? { "Content-Type": "application/json" } : {}),
    },
    body,
    cache: "no-store",
    redirect: "error",
    signal: AbortSignal.timeout(10000),
  });
}

~~~~~~

## comanda-digital-frontend/src/store-contracts.ts

~~~~~~ts
import { pagination, uuid } from "./contracts";

export type Resource = "team" | "tables" | "categories" | "products" | "settings";
const pattern = new RegExp("^/store/(team|tables|categories|products)(?:/("+uuid+")(/status)?)?$");
const identifier = new RegExp("^"+uuid+"$");
export function storeRoute(path: string) {
  if (path === "/store/settings") return { resource:"settings" as const, collection:false, methods:["GET","PUT"] };
  const match = pattern.exec(path);
  if (!match) return;
  return { resource:match[1] as Resource, collection:!match[2],
    methods:match[3] ? ["PATCH"] : match[2] ? ["GET","PUT"] : ["GET","POST"] };
}

export function storeQuery(resource: Resource, params: URLSearchParams) {
  const query = new URLSearchParams(params);
  for (const field of ["active","categoryId"]) {
    const values = query.getAll(field);
    if (!values.length) continue;
    if (values.length !== 1 || (field === "active" ? !/^(true|false)$/.test(values[0])
      : resource !== "products" || !identifier.test(values[0]))) return null;
    query.delete(field);
  }
  return pagination(query) === null ? null : params.size ? "?"+params.toString() : "";
}

type Rule = (value: unknown) => boolean;
type Rules = Record<string, Rule>;
const string: Rule = v => typeof v === "string";
const bool: Rule = v => typeof v === "boolean";
const integer: Rule = v => typeof v === "number" && Number.isSafeInteger(v) && v >= 0;
const id: Rule = v => typeof v === "string" && identifier.test(v);
const matches = (regex: RegExp): Rule => v => typeof v === "string" && regex.test(v);
const status = { active:bool, version:integer };
const fields: Record<Resource,Rules> = {
  team:{ name:string, email:string, role:matches(/^(ADMIN|OWNER|MANAGER|WAITER|CASHIER|KITCHEN)$/) },
  tables:{ label:string, capacity:v => integer(v) && Number(v)>0 && Number(v)<=2147483647 },
  categories:{ name:string },
  products:{ name:string, categoryId:id, destination:matches(/^(BAR|KITCHEN)$/),
    price:matches(/^(?!0\.00$)(0|[1-9]\d{0,11})\.\d{2}$/) },
  settings:{ serviceFeePercentage:matches(/^(100\.00|(0|[1-9]\d?)\.\d{2})$/),
    pizzaPricingRule:matches(/^(HIGHEST_PRICE|AVERAGE_PRICE)$/), allowWaiterCloseOrder:bool,
    businessDayStart:matches(/^([01]\d|2[0-3]):[0-5]\d$/) },
};

export function project(data: unknown, rules: Rules) {
  if (!data || typeof data !== "object" || Array.isArray(data)) throw new Error();
  const row = data as Record<string, unknown>;
  return Object.fromEntries(Object.entries(rules).map(([key,test]) => {
    if (!Object.hasOwn(row,key) || !test(row[key])) throw new Error();
    return [key,row[key]];
  }));
}

export function validStoreBody(resource: Resource, method: string, data: unknown) {
  const rules: Rules = method === "PATCH" ? status : { ...fields[resource],
    ...(method === "PUT" ? { version:integer } : resource === "team" ? { temporaryPassword:string } : {}) };
  const projected = project(data,rules);
  return Object.keys(data as object).length === Object.keys(projected).length;
}

export async function validatedBody(request: Request, validate: (data:unknown) => boolean, limit=16384, excess=()=>{}) {
  if (Number(request.headers.get("content-length")) > limit) excess();
  if (Number(request.headers.get("content-length")) > limit || !request.body) return null;
  const reader = request.body.getReader();
  const decoder = new TextDecoder("utf-8",{fatal:true});
  let bytes = 0, raw = "";
  try {
    for (;;) {
      const {value,done} = await reader.read();
      if (done) break;
      bytes += value.byteLength;
      if (bytes > limit) { excess(); await reader.cancel(); return null; }
      raw += decoder.decode(value,{stream:true});
    }
    raw += decoder.decode();
    // Jackson decide duplicatas e forma lexical dos inteiros sem reserialização.
    return validate(JSON.parse(raw)) ? raw : null;
  } catch { return null; }
  finally { reader.releaseLock(); }
}

export function storeResult(resource: Resource, list: boolean, data: unknown) {
  if (resource === "settings") return project(data,{...fields.settings,displayName:string,timezone:string,version:integer});
  const rules: Rules = { id,...status,...fields[resource] };
  if (resource !== "team") Object.assign(rules,{createdAt:string,updatedAt:string});
  if (resource === "products") Object.assign(rules,{categoryName:string,categoryActive:bool,available:bool,type:matches(/^SIMPLE$/)});
  if (!list) return project(data,rules);
  const {items,page,size,totalElements} = project(data,{items:Array.isArray,page:integer,size:integer,totalElements:integer});
  if (!Array.isArray(items) || Number(size)<1 || Number(size)>100 || items.length>Number(size)) throw new Error();
  return {items:items.map(row => project(row,rules)),page,size,totalElements};
}

~~~~~~

## comanda-digital-frontend/tests/access.test.ts

~~~~~~ts
import { afterEach, expect, it, vi } from "vitest";
import { access } from "../src/access";
import { destination, type Identity } from "../src/session";

const cookie = vi.hoisted(() => vi.fn());
vi.mock("next/headers", () => ({ cookies:async () => ({ get:cookie }) }));
vi.mock("next/navigation", () => ({ redirect:(url:string) => { throw new Error(url); } }));
afterEach(() => { vi.unstubAllGlobals(); cookie.mockReset(); });

it("preserva a sessão em falha do SSR e redireciona apenas sem cookie ou em 401", async () => {
  const api = vi.fn();
  vi.stubGlobal("fetch",api);
  await expect(access("admin")).rejects.toThrow("/login");
  expect(api).not.toHaveBeenCalled();
  cookie.mockReturnValue({value:"test"});
  api.mockResolvedValueOnce(new Response(null,{status:401}));
  await expect(access("admin")).rejects.toThrow("/login");
  api.mockResolvedValueOnce(new Response(null,{status:503})).mockRejectedValueOnce(new Error("timeout"));
  expect(await access("admin")).toBeNull();
  expect(await access("admin")).toBeNull();
  expect(api.mock.calls.every(([,options]) => options.cache === "no-store")).toBe(true);
});

it.each(["ADMIN","OWNER","WAITER","MANAGER","KITCHEN","CASHIER"] as const)("destino de %s e prioridade da troca",async role => {
  cookie.mockReturnValue({value:"test"});
  const user: Identity = {role,id:"1",name:"Ana",email:"test@example.test",tenantName:null,tenantId:null,mustChangePassword:false};
  const target = role === "ADMIN" ? "/admin" : ["OWNER","MANAGER"].includes(role) ? "/gestao" : role==="WAITER"?"/salao":role==="CASHIER"?"/caixa":"/cozinha";
  expect(destination(user)).toBe(target);
  vi.stubGlobal("fetch",async () => Response.json(user));
  await expect(access(role==="ADMIN"?"home":"admin")).rejects.toThrow(target);
  expect(await access("change")).toEqual(user);
  user.mustChangePassword = true;
  await expect(access("admin")).rejects.toThrow("/alterar-senha");
});

~~~~~~

## comanda-digital-frontend/tests/e2e/ordering.ts

~~~~~~ts
import { expect, type Page, type Browser, type APIRequestContext } from "@playwright/test";
import { randomUUID } from "node:crypto";

export async function matrix(api:APIRequestContext,origin:string,role:string) {
  const id=randomUUID(), order="/orders/"+id;
  const s="s",k="k",c="c",both="sc";
  const scope:Record<string,string>={manager:"sck",owner:"sck",waiter:s,kitchen:k,cashier:c,admin:""};
  const routes:[string,string,object?][]=[
    ["/orders",both],[order,both],["/orders/products",s],["/orders/categories",s],["/orders/tables",s],
    ["/orders/ready-items",s],["/kitchen/items",k],["/orders",s,{serviceType:"TABLE",tableId:id}],
    [order+"/closing",both,{version:0}],[order+"/reopen",both,{version:0}],[order+"/cancel",s,{version:0,reason:"Teste"}],
    [order+"/batches",s,{version:0,items:[{productId:id,quantity:1,expectedUnitPrice:"1.00"}]}],
    [order+"/payments",c,{version:0,receivedAmount:"1.00",method:"PIX"}],
    ["/orders/items/"+id+"/deliver",s,{version:2}],["/kitchen/items/"+id+"/advance",k,{version:0,productionStatus:"READY"}],
  ];
  for(const [url,group,data] of routes) {
    const res=await api.fetch("/api"+url,{method:data?"POST":"GET",data,headers:{Origin:origin,"Idempotency-Key":randomUUID()}});
    expect(res.status(),role+" "+url).toBe([...group].some(g=>scope[role].includes(g))?data||url===order?404:200:403);
    expect(res.headers()["cache-control"]).toContain("no-store");
  }
}

export async function ordering(browser:Browser,origin:string,password:string,owner:APIRequestContext) {
  const headers={Origin:origin};
  const session=async(role:string,width:number)=>{
    const context=await browser.newContext({baseURL:origin,viewport:{width,height:880}});
    expect((await context.request.post("/api/auth/login",{headers,data:{email:role+"@example.test",password}})).status()).toBe(200);
    const page=await context.newPage();
    await page.goto("/inicio");
    return page;
  };
  const floor=await session("waiter",360), kitchen=await session("kitchen",820), till=await session("cashier",1280);
  const click=(page:Page,name:string)=>page.getByRole("button",{name,exact:true}).click();
  const confirm=(page:Page)=>page.getByRole("dialog").getByRole("button",{name:"Confirmar",exact:true}).click();
  const fits=async(page:Page)=>expect(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth)).toBe(true);
  await click(floor,"Balcão");
  await floor.getByLabel("Nome ou senha de retirada").fill("B12");
  await click(floor,"Abrir balcão");
  await expect(floor.getByRole("dialog").getByText("Voltar")).toBeFocused();
  await floor.keyboard.press("Escape");
  await expect(floor.getByRole("button",{name:"Abrir balcão"})).toBeFocused();
  await click(floor,"Abrir balcão");
  await confirm(floor);
  await floor.getByRole("button",{name:/Suco/}).click();
  await floor.getByLabel("Observação").fill("Sem gelo");
  await floor.reload();
  await expect(floor.getByLabel("Observação")).toHaveValue("Sem gelo");
  await fits(floor);
  const p=(await (await owner.get("/api/store/products")).json()).items[0];
  expect((await owner.put("/api/store/products/"+p.id,{headers,data:{
    version:p.version,categoryId:p.categoryId,name:p.name,destination:p.destination,price:"13.50",
  }})).status()).toBe(200);
  await click(floor,"Enviar pedido");
  await confirm(floor);
  await expect(floor.getByText(/Novo total/)).toContainText("13,50");
  await click(floor,"Confirmar novos preços");
  await floor.route("**/batches",async route=>{
    const result=await route.fetch();
    expect(result.status()).toBe(201);
    await route.abort();
  },{times:1});
  await click(floor,"Enviar pedido");
  await confirm(floor);
  await expect(floor.getByText(/Resultado incerto/)).toBeVisible();
  await floor.reload();
  await click(floor,"Verificar envio");
  await expect(floor.getByText("Enviado",{exact:true})).toBeVisible();
  await expect(kitchen.getByText("Sem gelo")).toBeVisible();
  await expect(kitchen.locator("body")).not.toContainText(/R\$|subtotal/i);
  await till.getByRole("button",{name:/B12.*13,50/}).click();
  await till.getByLabel("Forma de pagamento").selectOption("PIX");
  await click(till,"Receber pagamento");
  await till.route("**/payments",async route=>{await route.fetch();await route.abort();},{times:1});
  await confirm(till);
  await expect(till.getByText(/Resultado incerto/)).toBeVisible();
  await till.reload();
  await click(till,"Verificar pagamento");
  await expect(till.getByText(/Comprovante/)).toBeVisible();
  await expect(till.getByText(/Pix · R/)).toBeVisible();
  await click(kitchen,"Iniciar preparo");
  await click(kitchen,"Marcar como pronto");
  await click(floor,"Prontos");
  await click(floor,"Marcar como entregue");
  await expect(floor.getByText("Nenhum resultado.")).toBeVisible();
  for(const page of [floor,kitchen,till]) {
    await fits(page);
    await page.context().close();
  }
}

~~~~~~

## comanda-digital-frontend/tests/e2e/session.spec.ts

~~~~~~ts
import { test, expect } from "@playwright/test";
import { execFileSync } from "node:child_process";
import type { APIRequestContext } from "@playwright/test";
import { randomUUID } from "node:crypto";
import { ordering, matrix } from "./ordering";
import { checkPages, deniedStore, manage } from "./store";

async function deniedCommands(api: APIRequestContext, origin:string, id:string, status:number) {
  const details = { name:"Loja", displayName:"Loja", timezone:"America/Manaus", slug:"loja" };
  const owner = { name:"Teste", email:"test@example.test", temporaryPassword:randomUUID() };
  const root = "/api/admin/tenants";
  const requests: [string,string,object?][] = [
    ["GET","/api/admin/summary"],["GET",root],["POST",root,{...details,owner}],
  ];
  for (const key of [id,randomUUID()]) {
    requests.push(["PUT",root+"/"+key,{...details,version:1}],
      ["PATCH",root+"/"+key+"/status",{active:false,version:1}]);
  }
  for (const [method,url,data] of requests) {
    const response = await api.fetch(url,{method,data,headers:{Origin:origin}});
    expect(response.status()).toBe(status);
    if (status === 403) expect((await response.json()).code).toBe("FORBIDDEN");
  }
}

test("sessões, gestão, atendimento, preparo e pagamento em 360, 820 e 1280 px", async ({ page, context, browser, baseURL }) => {
  const email = process.env.ADMIN_EMAIL!;
  const first = process.env.ADMIN_PASSWORD!;
  const next = randomUUID();
  await page.goto("/inicio");
  await expect(page).toHaveURL(/\/login$/);
  await deniedCommands(context.request,baseURL!,randomUUID(),401);
  await deniedStore(context.request,baseURL!,401);
  const denied = await context.request.post("/api/auth/login", {
    headers: { Origin: "https://example.invalid" }, data: {},
  });
  expect(denied.status()).toBe(403);
  expect((await denied.json()).code).toBe("INVALID_ORIGIN");
  const login = async (password: string) => {
    await page.getByLabel("E-mail").fill(email);
    await page.keyboard.press("Tab");
    await page.keyboard.type(password);
    await page.keyboard.press("Enter");
  };
  await login("incorreta");
  await expect(page.locator("form").getByRole("alert")).toContainText("inválidos");
  await login(first);
  await expect(page).toHaveURL(/alterar-senha$/);
  await deniedStore(context.request,baseURL!,403,"PASSWORD_CHANGE_REQUIRED");
  await page.goto("/gestao");
  await expect(page).toHaveURL(/alterar-senha$/);
  const pending = await context.request.get("/api/admin/summary");
  expect(pending.status()).toBe(403);
  expect((await pending.json()).code).toBe("PASSWORD_CHANGE_REQUIRED");
  const back = page.getByRole("link", { name: "Voltar ao início" });
  await expect(back).toHaveCount(0);
  const cookie = (await context.cookies()).find(c => c.name === "cd_session");
  expect(cookie?.httpOnly && cookie.path === "/" && cookie.sameSite === "Lax").toBe(true);
  expect(cookie?.secure).toBe(process.env.CD_E2E_DEV !== "1");
  await page.goto("/inicio");
  await expect(page).toHaveURL(/alterar-senha$/);
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true);
  await page.getByLabel("Senha atual", { exact: true }).fill(first);
  const field = page.getByLabel("Nova senha", { exact: true });
  await field.fill("curta");
  await field.press("Enter");
  await expect(page.locator("form").getByRole("alert")).toBeVisible();
  await expect(field).toBeFocused();
  await field.fill(next);
  await field.press("Enter");
  await expect(page.getByRole("status")).toContainText("Senha alterada");
  expect((await context.cookies()).some(c => c.name === "cd_session")).toBe(false);
  await login(first);
  await expect(page.locator("form").getByRole("alert")).toContainText("inválidos");
  await login(next);
  await expect(page).toHaveURL(/admin$/);
  await page.reload();
  await expect(page.getByText("Administrador global")).toBeVisible();
  await page.getByRole("link", { name: "Alterar senha" }).click();
  await expect(back).toBeVisible();
  expect(await back.evaluate(link => link.getBoundingClientRect().height)).toBeGreaterThanOrEqual(44);
  await back.click();
  await expect(page).toHaveURL(/admin$/);
  await expect(page.locator(".totals dd")).toHaveText(["0","0","0"]);
  await deniedStore(context.request,baseURL!,403);
  for (const width of [360, 1280]) {
    await page.setViewportSize({ width, height:800 });
    await checkPages(page,403,"/admin");
    await page.goto("/admin");
    const display = "Unidade " + width;
    const owner = "owner" + width + "@example.test";
    const temporary = randomUUID();
    const fresh = randomUUID();
    const fits = async () => expect(await page.evaluate(() =>
      document.documentElement.scrollWidth <= innerWidth &&
      Array.from(document.querySelectorAll("dialog[open]")).every(d => d.scrollWidth <= d.clientWidth))).toBe(true);

    await page.getByText("Gerenciar unidades").click();
    const add = page.getByRole("button", { name:"Cadastrar unidade" });
    await add.click();
    const dialog = page.getByRole("dialog");
    await expect(dialog.getByLabel("Nome cadastral")).toBeFocused();
    const password = dialog.getByLabel("Senha temporária");
    await expect(password).toHaveAttribute("autocomplete","new-password");
    await password.fill(temporary);
    await page.keyboard.press("Escape");
    await expect(add).toBeFocused();
    await add.click();
    expect((await password.inputValue()).length).toBe(0);
    await dialog.getByLabel("Nome cadastral").fill("Loja " + "A".repeat(145));
    await dialog.getByLabel("Nome de exibição").fill(display);
    await dialog.getByLabel("Slug").fill("!");
    await dialog.getByLabel("Nome do proprietário").fill("Ana");
    await dialog.getByLabel("E-mail do proprietário").fill(owner);
    await password.fill(temporary);
    await fits();
    await dialog.getByText("Salvar").click();
    await expect(dialog.getByLabel("Slug")).toBeFocused();
    await dialog.getByLabel("Nome cadastral").fill(" Loja");
    await dialog.getByText("Salvar").click();
    await expect(dialog.getByLabel("Nome cadastral")).toBeFocused();
    await dialog.getByLabel("Nome cadastral").fill("Loja " + "A".repeat(145));
    await dialog.getByLabel("Slug").fill("loja-" + width);
    await dialog.getByText("Salvar").click();
    await expect(page.getByText("Unidade cadastrada.")).toBeVisible();
    const row = page.locator("tbody tr").filter({ hasText: display });
    await row.getByText("Editar").click();
    await expect(password).toHaveCount(0);
    await dialog.getByLabel("Nome de exibição").fill(display + " Sul");
    await dialog.getByText("Salvar").click();
    await expect(row).toContainText(display + " Sul");
    await fits();

    const store = await browser.newContext({baseURL,viewport:{width,height:800}});
    const local = await store.newPage();
    await local.goto("/admin");
    const enter = async (value:string) => {
      await local.getByLabel("E-mail").fill(owner);
      await local.getByLabel("Senha",{exact:true}).fill(value);
      await local.getByRole("button",{name:"Entrar"}).click();
    };
    await enter(temporary);
    await expect(local).toHaveURL(/alterar-senha$/);
    await local.goto("/admin/empresas");
    await expect(local).toHaveURL(/alterar-senha$/);
    await local.getByLabel("Senha atual",{exact:true}).fill(temporary);
    await local.getByLabel("Nova senha",{exact:true}).fill(fresh);
    await local.getByText("Salvar nova senha").click();
    await expect(local.getByRole("status")).toContainText("Senha alterada");
    await enter(fresh);
    await expect(local).toHaveURL(/gestao$/);
    await local.goto("/admin");
    await expect(local).toHaveURL(/gestao$/);
    await expect(local.getByText(display + " Sul")).toBeVisible();
    await expect(local.locator("body")).not.toContainText(/[a-f0-9]{8}-[a-f0-9]{4}-/i);
    const { tenantId } = await (await store.request.get("/api/auth/me")).json();
    await deniedCommands(store.request,baseURL!,tenantId,403);
    await checkPages(local,200);
    await manage(local,baseURL!,width);
    if (width === 360) {
      // Somente no volume efêmero do script. O hash permanece no PostgreSQL.
      if (!/^cd002-test-[a-f0-9]{32}$/.test(process.env.COMPOSE_PROJECT_NAME ?? "")) throw new Error("Exige Compose de teste");
      execFileSync("docker",["compose","exec","-T","db","psql","-U","comanda","-v","ON_ERROR_STOP=1"], {
        input: "insert into user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password) " +
          "select gen_random_uuid(),tenant_id,r,lower(r)||'@example.test',password_hash,r,true,false " +
          "from user_account cross join unnest(array['MANAGER','WAITER','KITCHEN','CASHIER']) as roles(r) " +
          "where email='owner360@example.test';",
      });
      await matrix(context.request,baseURL!,"admin");
      await matrix(store.request,baseURL!,"owner");
      for (const role of ["manager","waiter","kitchen","cashier"]) {
        const profile = await browser.newContext({baseURL});
        const login = await profile.request.post("/api/auth/login",{
          headers:{Origin:baseURL!},data:{email:role+"@example.test",password:fresh},
        });
        expect(login.status()).toBe(200);
        await deniedCommands(profile.request,baseURL!,tenantId,403);
        await matrix(profile.request,baseURL!,role);
        const client = await profile.newPage();
        for (const [area,allowed] of Object.entries({salao:"waiter",cozinha:"kitchen",caixa:"cashier"})) {
          const result=await client.goto("/"+area);
          expect(result?.status()).toBe(role==="manager"||role===allowed?200:403);
        }
        await client.goto("/admin/empresas");
        await expect(client).toHaveURL(role==="manager"?/gestao$/:role==="waiter"?/salao$/:role==="kitchen"?/cozinha$/:/caixa$/);
        await expect(client.getByText(display+" Sul")).toBeVisible();
        if (role!=="manager") await deniedStore(profile.request,baseURL!,403);
        for (const viewport of [360,1280]) {
          await client.setViewportSize({width:viewport,height:800});
          await checkPages(client,role==="manager"?200:403,role==="waiter"?"/salao":role==="kitchen"?"/cozinha":"/caixa");
        }
        if (role==="manager") {
          await client.goto("/gestao/configuracoes");
          await expect(client.getByText(/Somente o proprietário/)).toBeVisible();
          await expect(client.getByText("Editar configurações")).toHaveCount(0);
        }
        await profile.close();
      }
      await ordering(browser,baseURL!,fresh,store.request);
    }
    const disable = row.getByText("Desativar");
    await disable.click();
    await expect(dialog).toContainText("Todos perderão");
    await dialog.getByText("Cancelar").click();
    await expect(disable).toBeFocused();
    await disable.click();
    await dialog.getByText("Confirmar").click();
    await expect(row.getByText("Inativa")).toBeVisible();
    await page.getByText("Voltar ao resumo").click();
    await expect(page.locator(".totals div").filter({hasText:"Inativas"}).locator("dd")).toHaveText("1");
    await page.getByText("Gerenciar unidades").click();
    await row.getByText("Ativar",{exact:true}).click();
    await dialog.getByText("Confirmar").click();
    await expect(row.getByText("Ativa",{exact:true})).toBeVisible();
    await local.reload();
    await expect(local).toHaveURL(/login$/);
    await store.close();
    await page.getByText("Voltar ao resumo").click();
    await expect(page.locator(".totals div").filter({hasText:"Inativas"}).locator("dd")).toHaveText("0");
  }
  const other = await browser.newContext({ baseURL });
  const session = await other.request.post("/api/auth/login", { headers: { Origin: baseURL! }, data: { email, password: next } });
  expect(session.status()).toBe(200);
  expect(Object.keys(await session.json()).sort()).toEqual(
    ["email","id","mustChangePassword","name","role","tenantId","tenantName"]);
  expect((await other.request.get("/api/auth/me")).status()).toBe(200);
  await page.getByRole("button", { name: "Sair" }).click();
  await page.keyboard.press("Escape");
  await expect(page.getByRole("dialog")).not.toBeVisible();
  await page.getByRole("button", { name: "Sair" }).click();
  await page.getByText("Confirmar saída").click();
  await expect(page).toHaveURL(/login$/);
  expect((await context.cookies()).some(c => c.name === "cd_session")).toBe(false);
  await page.goto("/inicio");
  await expect(page).toHaveURL(/\/login$/);
  expect((await other.request.get("/api/auth/me")).status()).toBe(401);
  await other.close();
});

~~~~~~

## comanda-digital-frontend/tests/live.test.tsx

~~~~~~tsx
// @vitest-environment jsdom
import { act, cleanup, renderHook, waitFor } from "@testing-library/react";
import { afterEach, expect, it, vi } from "vitest";
import { useView } from "../src/operations/live";

afterEach(()=>{cleanup();vi.useRealTimers();vi.unstubAllGlobals();});

it("descarta leitura obsoleta e mantém os dados durante falha até a atualização manual",async()=>{
  let finish!:(response:Response)=>void;
  const api=vi.fn().mockImplementationOnce(()=>new Promise(resolve=>{finish=resolve;}))
    .mockResolvedValueOnce(Response.json("novo")).mockRejectedValueOnce(new Error()).mockResolvedValueOnce(Response.json("recuperado"));
  vi.stubGlobal("fetch",api);
  const {result,rerender}=renderHook(url=>useView<string>(url,1),{initialProps:"/old"});
  rerender("/new");
  await waitFor(()=>expect(result.current.data).toBe("novo"));
  await act(async()=>finish(Response.json("obsoleto")));
  expect(result.current.data).toBe("novo");
  act(()=>result.current.refresh());
  await waitFor(()=>expect(result.current.fresh).toBe(false));
  expect(result.current.data).toBe("novo");
  act(()=>result.current.refresh());
  await waitFor(()=>expect(result.current.data).toBe("recuperado"));
});

it("consulta a cada cinco segundos e interrompe em 403",async()=>{
  vi.useFakeTimers();
  const api=vi.fn().mockResolvedValueOnce(Response.json("ok")).mockResolvedValueOnce(new Response(null,{status:403}));
  vi.stubGlobal("fetch",api);
  renderHook(()=>useView("/orders",0));
  await act(()=>vi.advanceTimersByTimeAsync(4999));
  expect(api).toHaveBeenCalledTimes(1);
  await act(()=>vi.advanceTimersByTimeAsync(10001));
  expect(api).toHaveBeenCalledTimes(2);
});

~~~~~~

## comanda-digital-frontend/tests/operations.test.ts

~~~~~~ts
import { afterEach,beforeEach,it,vi,expect } from "vitest";
import { NextRequest } from "next/server";
import { POST } from "../src/app/api/[...path]/route";
import { operationResult } from "../src/operation-contracts";
import { estimate } from "../src/operations/model";
import { proxy } from "../src/proxy";

const api=vi.fn(), origin="http://localhost:3100", id="550e8400-e29b-41d4-a716-446655440000";
const root="/orders/"+id;
const payment={method:"CASH",receivedAmount:"12.00",version:0};
const batch={version:0,items:[{productId:id,quantity:1,expectedUnitPrice:"12.00"}]};
beforeEach(()=>{
  vi.stubEnv("API_URL","http://api");
  vi.stubEnv("APP_ORIGIN",origin);
  vi.stubGlobal("fetch",api.mockReset());
});
afterEach(()=>{vi.unstubAllGlobals();vi.unstubAllEnvs();});
function request(path:string,body?:string,key=id,source=origin,type="application/json",method=body?"POST":"GET") {
  return POST(new NextRequest(origin+"/api"+path,{method,body,headers:{origin:source,cookie:"cd_session=test",
    Authorization:"Bearer forged","X-Tenant-Id":id,"Content-Type":type,...(key?{"Idempotency-Key":key}:{})}}));
}

it("distingue a abertura da desativação de uma mesa ocupada",async()=>{
  api.mockImplementation(async()=>Response.json({code:"TABLE_IN_USE",message:"interno"},{status:409}));
  const open=await request("/orders",JSON.stringify({serviceType:"TABLE",tableId:id}));
  const disable=await request("/store/tables/"+id+"/status",JSON.stringify({active:false,version:0}),id,origin,"application/json","PATCH");
  expect(open.status).toBe(409);
  expect(disable.status).toBe(409);
  expect(await open.json()).toEqual({code:"TABLE_IN_USE",message:"Esta mesa já possui uma comanda aberta."});
  expect(await disable.json()).toEqual({code:"TABLE_IN_USE",message:"Encerre a comanda antes de desativar a mesa."});
});

it("valida chave, mídia, tamanho, origem, rota e filtros antes do upstream",async()=>{
  const body=JSON.stringify(batch), path=root+"/batches";
  for(const key of ["",id+","+id,"1-1-1-1-1",id+"a"]) expect((await request(path,body,key)).status).toBe(400);
  expect((await request(path,body,id,"")).status).toBe(403);
  expect((await request(path,body,id,origin,"text/plain")).status).toBe(415);
  expect((await request(path,body+" ".repeat(131072))).status).toBe(413);
  expect((await request(path)).status).toBe(405);
  expect((await request(path+"%2f",body)).status).toBe(404);
  for(const query of ["ids=","ids="+id+","+id.toUpperCase(),"ids=invalid","page=0&page=1","tenantId="+id,
    "ids="+Array.from({length:51},()=>crypto.randomUUID()).join(",")])
    expect((await request("/orders/products?"+query)).status).toBe(400);
  for(const extra of [{overrideReason:"x"},{overridePendingProduction:true},{overridePendingProduction:false},
    {overrideReason:"x",overridePendingProduction:false},{overrideReason:" ",overridePendingProduction:true},
    {overrideReason:null,overridePendingProduction:true},{tenantId:id},{version:0.1},{receivedAmount:12},{receivedAmount:"12.000"}])
    expect((await request(root+"/payments",JSON.stringify({...payment,...extra}))).status).toBe(400);
  expect(api).not.toHaveBeenCalled();
});

it("preserva texto, inclusive duplicatas decididas pelo Spring, e encaminha somente a chave e os cabeçalhos do servidor",async()=>{
  const body=JSON.stringify(batch).replace('"quantity":1','"quantity":1,"quantity":2').padEnd(131072);
  api.mockResolvedValueOnce(Response.json({code:"VALIDATION_ERROR",message:"private",fields:{secret:"private"}},{status:400}));
  const result=await request(root+"/batches",body);
  expect(result.status).toBe(400);
  expect(result.headers.get("Cache-Control")).toContain("no-store");
  expect(result.headers.has("set-cookie")).toBe(false);
  expect(await result.text()).not.toMatch(/private|secret/);
  expect(api.mock.calls[0][1].body).toBe(body);
  expect(api.mock.calls[0][1].headers).toEqual({"Idempotency-Key":id,Authorization:"Bearer test","Content-Type":"application/json"});
});

it("projeta o cartão sem campos financeiros e soma centavos acima do limite seguro de number",()=>{
  const row={orderId:id,serviceType:"TABLE",tableLabel:"1",customerLabel:null,number:"123456789",batchId:id,itemId:id,
    productName:"Pão",quantity:1,notes:null,sentAt:"2026",startedAt:null,readyAt:null,destination:"BAR",productionStatus:"PENDING",
    version:0,price:"6.00",subtotal:"6.00",payment:"PIX",status:"OPEN"};
  expect(JSON.stringify(operationResult("kitchen",{items:[row],page:0,size:1,totalElements:1},200))).not.toMatch(/price|subtotal|PIX|OPEN/);
  expect(estimate([{productId:id,quantity:999,name:"A",expectedUnitPrice:"999999999999.99"}])).toBe("R$ 998.999.999.999.990,01");
});

it.each(["ADMIN","OWNER","MANAGER","WAITER","KITCHEN","CASHIER"])("proxy verifica %s antes do streaming",async role=>{
  for(const [page,who] of Object.entries({gestao:"",salao:"WAITER",cozinha:"KITCHEN",caixa:"CASHIER"})) {
    api.mockResolvedValueOnce(Response.json({role,mustChangePassword:false}));
    const result=await proxy(new NextRequest(origin+"/"+page+"/sub",{headers:{cookie:"cd_session=test"}}));
    expect(result.status).toBe(["OWNER","MANAGER",who].includes(role)?200:403);
  }
});

~~~~~~

## comanda-digital-frontend/tests/workstation.test.tsx

~~~~~~tsx
// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { Workstation } from "../src/operations/workstation";
import { Cart } from "../src/operations/cart";
import type { Identity } from "../src/session";

const id="550e8400-e29b-41d4-a716-446655440000";
const user:Identity={id,name:"Ana",email:"ana@test.local",role:"WAITER",tenantId:id,tenantName:"Loja",mustChangePassword:false};
const draft="cd4:"+id+":"+id+":draft:"+id;
const line={productId:id,expectedUnitPrice:"6.00",name:"Café",quantity:2,notes:"Sem açúcar"};
const page=(items:unknown[])=>Response.json({items,size:20,page:0,totalElements:items.length});

beforeEach(()=>{
  HTMLDialogElement.prototype.showModal=function(){this.open=true;};
  HTMLDialogElement.prototype.close=function(){this.open=false;this.dispatchEvent(new Event("close"));};
  sessionStorage.setItem(draft,JSON.stringify({version:0,lines:[line]}));
});
afterEach(()=>{cleanup();sessionStorage.clear();vi.unstubAllGlobals();});

it("preserva o rascunho na disputa, usa nova revisão e nova chave apenas depois de revisar",async()=>{
  let version=0;
  const sent:{key:string;body:string}[]=[];
  const api=vi.fn(async(url:string,options:RequestInit)=>{
    if(options.method==="POST") {
      sent.push({key:new Headers(options.headers).get("Idempotency-Key")!,body:String(options.body)});
      version++;
      return version===1?Response.json({code:"STALE_VERSION",message:"Revise"},{status:409}):Response.json({orderId:id},{status:201});
    }
    if(url.endsWith("/orders/"+id)) return Response.json({orderId:id,number:"123456789",tableLabel:"01",serviceType:"TABLE",
      status:"OPEN",subtotal:"0.00",version,items:[]});
    if(url.includes("/products?")) return page([{id,price:"6.00",name:"Café",destination:"BAR"}]);
    return page([]);
  });
  vi.stubGlobal("fetch",api);
  expect(Object.keys(sessionStorage)).toContain(draft);
  render(<Workstation area="salao" user={user}/>);
  const submit=async()=>{
    await waitFor(()=>expect((screen.getByText("Enviar pedido") as HTMLButtonElement).disabled).toBe(false),{timeout:4000});
    fireEvent.click(screen.getByText("Enviar pedido"));
    await screen.findByRole("dialog");
    fireEvent.click(screen.getByText("Confirmar"));
  };
  await submit();
  await screen.findByText("Revise");
  await screen.findByText(/A comanda mudou. Revise/);
  expect(sent).toHaveLength(1);
  expect((screen.getByLabelText("Observação") as HTMLInputElement).value).toBe(line.notes);
  expect(JSON.parse(sessionStorage.getItem(draft)!).lines).toEqual([line]);
  await submit();
  await screen.findByText("Enviado");
  expect(sent[0].key).not.toEqual(sent[1].key);
  expect(JSON.parse(sent[1].body)).toEqual({...JSON.parse(sent[0].body),version:1});
  expect(sessionStorage.getItem(draft)).toBeNull();
  expect(api.mock.calls.some(([url])=>url.includes("ids="+id))).toBe(true);
});

it("revalida 25 produtos em uma consulta e reconfirma o preço do último",async()=>{
  const lines=Array.from({length:25},()=>({...line,productId:crypto.randomUUID()}));
  sessionStorage.setItem(draft,JSON.stringify({version:0,lines}));
  const queries:URLSearchParams[]=[];
  vi.stubGlobal("fetch",async(url:string)=>{
    const query=new URL(url,"http://localhost").searchParams;
    if(!query.has("ids")) return page([]);
    queries.push(query);
    const items=lines.map(({productId},i)=>({id:productId,price:i===24?"7.00":"6.00"}));
    return Response.json({items,page:0,size:50,totalElements:items.length});
  });
  render(<Cart storage={draft} version={0} epoch={0} act={vi.fn()} disabled={false} changed={vi.fn()}/>);
  await screen.findByText("Novo total R$ 302,00");
  expect(queries).toHaveLength(1);
  expect(queries[0].get("size")).toBe("50");
  expect(queries[0].get("ids")?.split(",")).toEqual(lines.map(l=>l.productId));
  expect(screen.queryByText(/Indisponível/)).toBeNull();
  fireEvent.click(screen.getByText("Confirmar novos preços"));
  expect((screen.getByText("Enviar pedido") as HTMLButtonElement).disabled).toBe(false);
  expect(JSON.parse(sessionStorage.getItem(draft)!).lines[24].expectedUnitPrice).toBe("7.00");
});

it("não restaura dados de outro usuário e avisa antes de limpar a aba",async()=>{
  const api=vi.fn(async()=>page([]));
  vi.stubGlobal("fetch",api);
  render(<Workstation area="salao" user={{...user,id:"other"}}/>);
  await screen.findByText("Nenhum resultado.");
  expect(screen.queryByText(/Retomar rascunho/)).toBeNull();
  expect(screen.queryByLabelText("Observação")).toBeNull();
  fireEvent.click(screen.getByText("Sair"));
  await screen.findByText(/pendências locais/);
  expect(api).toHaveBeenCalledTimes(1);
});

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/catalog/Menu.java

~~~~~~java
package br.com.comanda.catalog;

import br.com.comanda.identity.Account;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.StoreInput;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

@RestController
record Menu(NamedParameterJdbcTemplate db) {
    @GetMapping("/orders/categories")
    Object categories(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        return Listing.parse(db,actor.tenantId(),query).list("select id,name ","from category where tenant_id=:tenant and active","name,id");
    }

    @GetMapping("/orders/products")
    Object products(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        if (query.containsKey("ids") && !query.containsKey("size")) {
            query=new LinkedMultiValueMap<>(query);
            query.set("size","50");
        }
        var page=Listing.parse(db,actor.tenantId(),query,"categoryId","ids");
        var params=page.params();
        if (params.containsKey("categoryId"))
            params.put("categoryId",StoreInput.uuid((String)params.get("categoryId"),"categoryId"));
        if (params.containsKey("ids")) {
            var ids=new HashSet<UUID>();
            for (String id:params.get("ids").toString().split(",",-1))
                if (!ids.add(StoreInput.uuid(id,"ids")) || ids.size()>50) throw ApiFailure.invalid("ids");
            params.put("ids",ids);
        }
        String select="""
                select p.id,p.category_id as "categoryId",p.name,p.destination,cast(v.price as text) as price
                """;
        String from="""
                from product p join category c on c.tenant_id=p.tenant_id and c.id=p.category_id
                join product_variant v on v.tenant_id=p.tenant_id and v.product_id=p.id
                where p.tenant_id=:tenant and p.type='SIMPLE' and p.active and c.active
                """;
        if (params.containsKey("categoryId")) {
            if (db.queryForList("select id from category where tenant_id=:tenant and id=:categoryId",params).isEmpty())
                throw ApiFailure.missing();
            from+=" and p.category_id=:categoryId";
        }
        if (!params.containsKey("ids")) return page.list(select,from,"p.name,p.id");
        var rows=page.rows(select+from+" and p.id in (:ids) order by p.name,p.id");
        return page.page(rows.stream().skip((int)params.get("offset")).limit(page.size()).toList(),rows.size());
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Orders.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.audit.Audit;
import br.com.comanda.ordering.Commands.Context;
import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.StoreCommands;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public record Orders(JdbcTemplate db, Audit audit) {
    public record Order(UUID id,String number,UUID table,String status,long version) {
        public String type() { return table==null?"COUNTER":"TABLE"; }
        public Map<String,Object> state(String next,long revision) {
            return new HashMap<>(Map.of("orderId",id,"number",number,"status",next,"version",revision));
        }
    }

    static ApiFailure alreadyOpen() {
        return new ApiFailure(409,"TABLE_IN_USE","Esta mesa já possui uma comanda aberta.");
    }

    static boolean hasActiveOrder(JdbcTemplate db,UUID tenant,UUID table) {
        return db.queryForObject("""
                select exists(select from customer_order where tenant_id=? and table_id=?
                and service_type='TABLE' and status in ('OPEN','CLOSING'))
                """,Boolean.class,tenant,table);
    }

    private boolean lockTable(UUID tenant,UUID table) {
        return db.queryForList("select active from dining_table where tenant_id=? and id=? for update",
                Boolean.class,tenant,table).stream().findFirst().orElseThrow(ApiFailure::missing);
    }

    Object open(Context ctx,UUID table,String label) {
        if (table!=null) {
            if (!lockTable(ctx.tenant(),table)) throw new ApiFailure(409,"TABLE_INACTIVE","Mesa inativa.");
            if (hasActiveOrder(db,ctx.tenant(),table)) throw alreadyOpen();
        }
        UUID id=UUID.randomUUID();
        for (int attempt=0;attempt<8;attempt++) {
            String number=String.valueOf(ThreadLocalRandom.current().nextInt(100000000,1000000000));
            Order order=new Order(id,number,table,"OPEN",0);
            if (!db.queryForList("""
                    insert into customer_order(id,tenant_id,number,service_type,table_id,customer_label,opened_by)
                    values (?,?,?,?,?,?,?) on conflict (tenant_id,number) do nothing returning id
                    """,UUID.class,id,ctx.tenant(),number,order.type(),table,label,ctx.actor()).isEmpty()) {
                event(ctx,order,"OPEN","ORDER_OPENED",null);
                return order.state("OPEN",0);
            }
        }
        throw new ApiFailure(503,"UNAVAILABLE","Tente novamente.");
    }

    public Order lock(Context ctx,UUID id,long version,boolean includeTable) {
        UUID table=null;
        if (includeTable) {
            var rows=db.queryForList("select table_id from customer_order where tenant_id=? and id=?",UUID.class,ctx.tenant(),id);
            if (rows.isEmpty()) throw ApiFailure.missing();
            table=rows.getFirst();
            if (table!=null) lockTable(ctx.tenant(),table);
        }
        Order order=db.query("""
                select number,table_id,status,version from customer_order where tenant_id=? and id=? for update
                """,(rs,n)->new Order(id,rs.getString(1),rs.getObject(2,UUID.class),rs.getString(3),rs.getLong(4)),
                ctx.tenant(),id).stream().findFirst().orElseThrow(ApiFailure::missing);
        if (includeTable && !Objects.equals(order.table,table)) throw Commands.invalidState();
        StoreCommands.check(order.version,version);
        if (!List.of("OPEN","CLOSING").contains(order.status)) throw Commands.invalidState();
        return order;
    }

    public BigDecimal subtotal(UUID tenant, UUID order) {
        return db.queryForObject("""
                select coalesce(sum(i.total_price_snapshot),0.00) from order_batch b
                join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                where b.tenant_id=? and b.order_id=?
                """,BigDecimal.class,tenant,order);
    }

    Object change(Context ctx,Order order,String next,String reason) {
        if (next.equals(order.status)) throw Commands.invalidState();
        if ("CLOSING".equals(next) && subtotal(ctx.tenant(),order.id).signum()==0) throw Commands.invalidState();
        if ("CANCELLED".equals(next) && subtotal(ctx.tenant(),order.id).signum()!=0) throw Commands.invalidState();
        if (db.queryForObject("select exists(select from payment where tenant_id=? and order_id=?)",
                Boolean.class,ctx.tenant(),order.id)) throw Commands.invalidState();
        return transition(ctx,order,next,reason);
    }

    public Map<String,Object> close(Context ctx,Order order) {
        if ("OPEN".equals(order.status))
            db.update("update customer_order set status='CLOSING' where tenant_id=? and id=?",ctx.tenant(),order.id);
        return transition(ctx,order,"CLOSED",null);
    }

    private Map<String,Object> transition(Context ctx,Order order,String next,String reason) {
        boolean end=next.equals("CLOSED") || next.equals("CANCELLED");
        db.update("""
                update customer_order set status=?,version=version+1,cancellation_reason=?,closed_by=?,
                closed_at=case when ? then greatest(clock_timestamp(),opened_at) end where tenant_id=? and id=?
                """,next,reason,end?ctx.actor():null,end,ctx.tenant(),order.id);
        event(ctx,order,next,switch(next) {
            case "OPEN" -> "ORDER_REOPENED";
            case "CLOSING" -> "BILL_REQUESTED";
            case "CANCELLED" -> "EMPTY_ORDER_CANCELLED";
            case "CLOSED" -> "ORDER_CLOSED";
            default -> throw new IllegalStateException();
        },reason);
        return order.state(next,order.version+1);
    }

    private void event(Context ctx,Order order,String next,String action,String reason) {
        var changes=new HashMap<String,Object>();
        changes.put("serviceType",order.type());
        if (order.table!=null) changes.put("tableId",order.table);
        boolean opening="ORDER_OPENED".equals(action);
        changes.put("status",opening?next:Map.of("before",order.status,"after",next));
        changes.put("version",opening?0:Map.of("before",order.version,"after",order.version+1));
        audit.record(ctx.audit(),ctx.tenant(),"CUSTOMER_ORDER",order.id,action,changes,reason);
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Commands.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.audit.Audit;
import br.com.comanda.identity.Account;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.StoreCommands;
import java.util.*;
import java.util.function.Function;
import org.postgresql.util.PSQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public record Commands(StoreCommands store, Idempotency keys) {
    public record Context(UUID tenant, Audit.Command audit) {
        public UUID actor() { return audit.actor(); }
    }

    public Object run(Account actor,String operation,UUID target,Idempotency.Request<?> request,int status,
                      Function<Context,?> work) {
        var reservation=keys.prepare(actor.tenantId(),actor.id(),operation,target,request);
        var ctx=new Context(actor.tenantId(),new Audit.Command(actor.id(),actor.role(),UUID.randomUUID()));
        try {
            return store.write(actor,null,() -> {
                actor.checkExpiry();
                return keys.execute(reservation,actor::checkExpiry,status,() -> work.apply(ctx));
            },true);
        } catch (DataIntegrityViolationException e) {
            if (e.getMostSpecificCause() instanceof PSQLException pg && "23505".equals(pg.getSQLState())
                    && pg.getServerErrorMessage()!=null) {
                String name=pg.getServerErrorMessage().getConstraint();
                if ("uq_active_table_order".equals(name)) throw Orders.alreadyOpen();
                if ("uq_payment_single_order".equals(name)) throw invalidState();
            }
            throw e;
        }
    }

    public static void revision(Long value) {
        if (value==null || value<0 || value>9007199254740991L) throw ApiFailure.invalid("version");
    }

    public static ApiFailure invalidState() {
        return new ApiFailure(409,"INVALID_TRANSITION","A situação atual não permite esta ação.");
    }
}

~~~~~~

## comanda-digital-backend/src/main/java/br/com/comanda/ordering/Tables.java

~~~~~~java
package br.com.comanda.ordering;

import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.*;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/tables")
class Tables extends StoreCollection<Tables.Create,Tables.Update> {
    record Create(@NotNull String label, @NotNull @Positive Integer capacity) {}
    record Update(@NotNull String label, @NotNull @Positive Integer capacity, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) implements Edit {}

    Tables(StoreCommands commands) {
        super(commands,"dining_table","r.label,r.capacity,r.created_at as \"createdAt\",r.updated_at as \"updatedAt\"",
                "","label","TABLE","label","capacity","active","version");
    }

    protected void validateCreate(Create input) { text(input.label,"label",50); }
    protected void validateUpdate(Update input) { text(input.label,"label",50); }

    protected void transition(UUID tenant, UUID id, boolean active, Map<String,Object> current) {
        if (!active && Orders.hasActiveOrder(commands.jdbc(),tenant,id))
            throw new ApiFailure(409,"TABLE_IN_USE","Encerre a comanda antes de desativar a mesa.");
        super.transition(tenant,id,active,current);
    }

    protected void insert(UUID tenant, UUID id, Create input, String ignored) {
        commands.jdbc().update("insert into dining_table (tenant_id,id,label,capacity) values (?,?,?,?)",
                tenant,id,input.label,input.capacity);
    }

    protected boolean unchanged(Update input, Map<String,Object> row) {
        return input.label.equals(row.get("label")) && input.capacity.equals(row.get("capacity"));
    }

    protected void update(UUID tenant, UUID id, Update input, Map<String,Object> current) {
        commands.jdbc().update("""
                update dining_table set label=?,capacity=?,version=version+1,updated_at=clock_timestamp()
                where tenant_id=? and id=?
                """,input.label,input.capacity,tenant,id);
    }
}

~~~~~~

## comanda-digital-backend/src/test/java/br/com/comanda/identity/OrderingTest.java

~~~~~~java
package br.com.comanda.identity;

import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.dao.DataAccessException;
import tools.jackson.databind.JsonNode;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

class OrderingTest extends StoreFixture {
    String table,cat,coffee,food,waiter,kitchen,cashier;
    UUID waiterId;
    static final String ROOT="/orders";
    static final Map<String,String> COUNTER=Map.of("serviceType","COUNTER","customerLabel","B12");

    @BeforeEach void menu() throws Exception {
        table=add(TABLE,Map.of("label","01","capacity",4));
        cat=add(CAT,Map.of("name","Menu"));
        coffee=add(PRODUCT,Map.of("categoryId",cat,"name","Café","price","6.00","destination","BAR"));
        food=add(PRODUCT,Map.of("categoryId",cat,"name","Sanduíche","price","18.00","destination","KITCHEN"));
        waiter=token(waiterId=account(a,"WAITER"));
        kitchen=token(account(a,"KITCHEN"));
        cashier=token(account(a,"CASHIER"));
    }

    JsonNode send(String actor,String path,Object body,int expected) throws Exception {
        return send(actor,path,body,expected,UUID.randomUUID());
    }

    JsonNode send(String actor,String path,Object body,int expected,UUID key) throws Exception {
        var request=post(path).header("Authorization",actor).contentType("application/json")
                .content(body instanceof String s?s:json.writeValueAsString(body));
        if (key!=null) request.header("Idempotency-Key",key);
        var res=mvc.perform(request).andReturn().getResponse();
        var value=json.readTree(res.getContentAsByteArray());
        assertEquals(expected,res.getStatus(),path+" "+value.path("code").asString(""));
        assertTrue(res.getHeader("Cache-Control").contains("no-store"));
        return value;
    }

    Map<String,String> seated() { return Map.of("serviceType","TABLE","tableId",table); }
    String open(boolean seated) throws Exception {
        return ROOT+"/"+send(waiter,ROOT,seated?seated():COUNTER,201).get("orderId").asString();
    }
    Map<String,Object> rev(int v) { return Map.of("version",v); }
    Object line(String id,String price,int quantity) { return Map.of("productId",id,"quantity",quantity,"expectedUnitPrice",price); }
    Object batch(int v) { return Map.of("items",List.of(line(coffee,"6.00",2),line(food,"18.00",1)),"version",v); }
    Object pay(int v) { return Map.of("version",v,"method","PIX","receivedAmount","30.00"); }
    Object override(int v) { return Map.of("version",v,"method","PIX","receivedAmount","30.00","overridePendingProduction",true,"overrideReason","Viagem"); }
    String advance(String item) { return "/kitchen/items/"+item+"/advance"; }
    Object stage(int version) { return Map.of("version",version,"productionStatus",version==0?"IN_PROGRESS":"READY"); }
    String code(JsonNode response) { return response.get("code").asString(); }
    UUID id(String order) { return UUID.fromString(order.substring(ROOT.length()+1)); }
    int count(String table) { return sql.queryForObject("select count(*) from "+table+" where tenant_id=?",Integer.class,a); }

    @Test void tableLifecycle() throws Exception {
        String order=open(true);
        assertEquals("INVALID_TRANSITION",code(send(waiter,order+"/closing",rev(0),409)));
        var opening=send(waiter,ROOT,seated(),409);
        assertEquals("TABLE_IN_USE",code(opening));
        assertEquals("Esta mesa já possui uma comanda aberta.",opening.get("message").asString());
        var disabling=call("PATCH",TABLE+"/"+table+"/status",owner,state(false,0),409);
        assertEquals("TABLE_IN_USE",code(disabling));
        assertEquals("Encerre a comanda antes de desativar a mesa.",disabling.get("message").asString());
        assertEquals(1,read(ROOT+"/tables?state=OCCUPIED").get("totalElements").asInt());
        var result=send(waiter,order+"/batches",batch(0),201);
        assertEquals("30.00",result.get("subtotal").asString());
        assertEquals("30.00",read(ROOT).get("items").get(0).get("subtotal").asString());
        send(waiter,order+"/cancel",Map.of("version",1,"reason","Erro"),409);
        send(cashier,order+"/closing",rev(1),200);
        call("PATCH",TABLE+"/"+table+"/status",manager,state(false,0),409);
        send(waiter,order+"/batches",batch(2),409);
        send(waiter,order+"/reopen",rev(2),200);
        assertEquals("PRODUCTION_PENDING",code(send(cashier,order+"/payments",pay(3),409)));
        for (String dest:List.of("KITCHEN","BAR")) {
            var cards=call("GET","/kitchen/items?destination="+dest,kitchen,null,200);
            assertEquals(1,cards.get("items").size());
            assertFalse(cards.toString().matches("(?is).*(price|subtotal|payment|closed|open).*"));
            String item=cards.get("items").get(0).get("itemId").asString();
            send(kitchen,advance(item),Map.of("version",0,"productionStatus","READY"),409);
            send(kitchen,advance(item),stage(0),200);
            send(cashier,order+"/payments",pay(3),409);
            send(kitchen,advance(item),stage(1),200);
        }
        assertEquals(0,read("/kitchen/items").get("totalElements").asInt());
        send(manager,order+"/payments",override(3),409);
        send(cashier,order+"/payments",pay(3),201);
        assertEquals(1,read(ROOT+"/tables?state=FREE").get("items").size());
        call("PATCH",TABLE+"/"+table+"/status",manager,state(false,0),200);
        assertEquals(0,read(ROOT+"/tables").get("items").size());
        var ready=read(ROOT+"/ready-items").get("items");
        assertEquals(2,ready.size());
        for (var row:ready) {
            String path="/orders/items/"+row.get("itemId").asString()+"/deliver";
            send(waiter,path,rev(2),200);
            send(waiter,path,rev(2),409);
        }
        assertEquals(0,read(ROOT+"/ready-items").get("items").size());
        assertEquals(2,count("order_item"));
        assertEquals(2,sql.queryForObject("select count(*) from order_item where tenant_id=? and delivered_by=? and ready_by=started_by",
                Integer.class,a,waiterId));
    }

    @Test void emptyAndOverride() throws Exception {
        for (boolean seated:List.of(true,false)) for (boolean closing:List.of(true,false)) {
            String order=open(seated);
            if (closing) sql.update("update customer_order set status='CLOSING' where id=?",id(order));
            send(waiter,order+"/cancel",Map.of("version",0,"reason","Engano"),200);
        }
        assertEquals(4,sql.queryForObject("select count(*) from audit_event where actor_id=? and reason='Engano' and actor_role='WAITER'",Integer.class,waiterId));
        String order=open(true);
        send(waiter,order+"/batches",batch(0),201);
        UUID key=UUID.randomUUID();
        send(cashier,ROOT+"/"+UUID.randomUUID()+"/payments",override(1),403,key);
        send(manager,order+"/payments",override(1),201,key);
        assertEquals(3,sql.queryForObject("""
                select count(*) from audit_event where correlation_id=(select correlation_id from audit_event
                where tenant_id=? and action='CLOSING_OVERRIDDEN' and reason='Viagem')
                """,Integer.class,a));
        sql.update("update user_account set role='CASHIER',auth_version=auth_version+1 where id=?",managerId);
        send(token(managerId),order+"/payments",override(1),403,key);
        String next=open(true);
        assertNotEquals(read(order).get("number"),read(next).get("number"));
        for(var item:read("/kitchen/items").get("items")) {
            assertEquals(read(order).get("number"),item.get("number"));
            send(kitchen,advance(item.get("itemId").asString()),stage(0),200);
        }
    }

    @Test void counterAndPaymentContract() throws Exception {
        String second=open(false);
        send(cashier,second+"/payments",pay(0),409);
        for(String method:List.of("CASH","PIX","CREDIT_CARD","DEBIT_CARD")) {
            String order=open(false);
            String path=order+"/payments";
            send(waiter,order+"/batches",batch(0),201);
            for(String amount:List.of("29.99","30.01","0.00"))
                send(cashier,path,Map.of("version",1,"method",method,"receivedAmount",amount),409);
            for(String extra:List.of("\"overrideReason\":\"a\"","\"overridePendingProduction\":false",
                    "\"overridePendingProduction\":true","\"overridePendingProduction\":true,\"overrideReason\":\"\"",
                    "\"overridePendingProduction\":null","\"overridePendingProduction\":false,\"overrideReason\":\"a\""))
                send(cashier,path,json.writeValueAsString(pay(1)).replace("{","{"+extra+","),400);
            send(owner,path,override(1),409);
            var result=send(cashier,path,Map.of("version",1,"method",method,"receivedAmount","30.00"),201);
            assertEquals("0.00",result.get("changeAmount").asString());
            assertEquals("CLOSED",read(order).get("status").asString());
        }
        assertEquals(8,read("/kitchen/items").get("totalElements").asInt());
        assertEquals(1,read(ROOT).get("totalElements").asInt());
        assertEquals("OPEN",read(second).get("status").asString());
    }

    @Test void strictAndSnapshots() throws Exception {
        String order=open(false),path=order+"/batches";
        String raw=json.writeValueAsString(batch(0));
        for(String bad:List.of(raw+"{}",raw.replace("\"version\":0","\"version\":0.0"),
                raw.replace("\"quantity\":2","\"quantity\":2,\"quantity\":1"),
                raw.replace("\"6.00\"","6"),raw.replace("6.00","6.000"),raw.replace("{","{\"total\":1,"),
                raw.replace("{","{\"tenantId\":1,"))) send(waiter,path,bad,400);
        call("GET",ROOT+"/bad-id",owner,null,404);
        call("GET",path,owner,null,405);
        for (String key:List.of("x","1-2-3-4-5",UUID.randomUUID()+","+UUID.randomUUID())) {
            int status=mvc.perform(post(path).header("Authorization",owner).header("Idempotency-Key",key)
                    .contentType("application/json").content(raw)).andReturn().getResponse().getStatus();
            assertEquals(400,status);
        }
        for (String media:List.of("text/plain","application/json;charset=iso-8859-1")) {
            int status=mvc.perform(post(path).header("Authorization",owner).header("Idempotency-Key",UUID.randomUUID())
                    .contentType(media).content(raw)).andReturn().getResponse().getStatus();
            assertEquals(415,status);
        }
        send(waiter,path,raw,400,null);
        send(waiter,path," ".repeat(131073),413);
        call("GET",ROOT+"/products?ids="+coffee+","+coffee,owner,null,400);
        call("GET",ROOT+"/products?ids="+coffee+"&ids="+food,owner,null,400);
        call("GET",ROOT+"/products?ids=bad",owner,null,400);
        call("GET",ROOT+"/products?ids="+String.join(",",java.util.stream.Stream.generate(()->UUID.randomUUID().toString()).limit(51).toList()),owner,null,400);
        assertEquals(1,read(ROOT+"/products?ids="+coffee+","+UUID.randomUUID()).get("totalElements").asInt());
        assertEquals(0,call("GET",ROOT+"/products?ids="+coffee,other,null,200).get("totalElements").asInt());
        for(int q:List.of(0,1000)) send(waiter,path,Map.of("version",0,"items",List.of(line(food,"18.00",q))),400);
        for(int n:List.of(0,51)) send(waiter,path,Map.of("version",0,"items",Collections.nCopies(n,line(food,"18.00",1))),400);
        send(waiter,path,batch(0),201);
        var edit=product(cat,"0.01");
        edit.put("version",0);
        call("PUT",PRODUCT+"/"+coffee,owner,edit,200);
        assertEquals("PRICE_CHANGED",code(send(waiter,path,batch(1),409)));
        send(waiter,path,Map.of("version",1,"items",Collections.nCopies(50,line(coffee,"0.01",999))),201);
        call("PATCH",CAT+"/"+cat+"/status",owner,state(false,0),200);
        assertEquals("PRODUCT_UNAVAILABLE",code(send(waiter,path,batch(2),409)));
        assertEquals(0,read(ROOT+"/products?ids="+coffee).get("totalElements").asInt());
        assertEquals("529.50",read(order).get("subtotal").asString());
        assertEquals(1,sql.queryForObject("""
                select count(*) from order_item where tenant_id=? and product_name_snapshot='Café'
                and unit_price_snapshot=6 and destination_snapshot='BAR'
                """,Integer.class,a));
    }

    @Test void productFilterDefaultsAndValidationOrder() throws Exception {
        var ids=new HashSet<>(List.of(coffee,food));
        for (int i=0;i<23;i++)
            ids.add(add(PRODUCT,Map.of("name","Extra "+i,"categoryId",cat,"destination","BAR","price","1.00")));
        String products=ROOT+"/products?";
        String filter="ids="+String.join(",",ids);
        var result=read(products+filter);
        assertEquals(50,result.get("size").asInt());
        assertEquals(25,result.get("items").size());
        var returned=new HashSet<String>();
        for (var row:result.get("items")) returned.add(row.get("id").asString());
        assertEquals(ids,returned);
        assertEquals(5,read(products+filter+"&size=20&page=1").get("items").size());
        assertEquals(20,read(ROOT+"/products").get("items").size());

        String foreign="categoryId="+call("POST",CAT,other,Map.of("name","Menu"),201).get("id").asString();
        call("GET",products+foreign+"&"+filter,waiter,null,404);
        String excessive=String.join(",",java.util.stream.Stream.generate(()->UUID.randomUUID().toString()).limit(51).toList());
        for (String bad:List.of("invalido",coffee+","+coffee.toUpperCase(Locale.ROOT),excessive)) {
            for (String query:List.of(foreign+"&ids="+bad,"ids="+bad+"&"+foreign)) {
                var failure=call("GET",products+query,waiter,null,400);
                assertEquals("VALIDATION_ERROR",code(failure));
                assertTrue(failure.path("fields").has("ids"));
            }
        }
        assertTrue(call("GET",products+"categoryId=invalido",waiter,null,400).path("fields").has("categoryId"));
    }

    @Test void operationalAuditExcludesPrivateData(CapturedOutput output) throws Exception {
        String label="Cliente-"+UUID.randomUUID(), notes="Nota-"+UUID.randomUUID();
        UUID openKey=UUID.randomUUID(), batchKey=UUID.randomUUID();
        var input=Map.of("serviceType","COUNTER","customerLabel",label);
        String order=ROOT+"/"+send(waiter,ROOT,input,201,openKey).get("orderId").asString();
        var line=Map.of("productId",coffee,"quantity",5,"expectedUnitPrice","6.00","notes",notes);
        var batch=Map.of("version",0,"items",List.of(line));
        var sent=send(waiter,order+"/batches",batch,201,batchKey);
        send(waiter,order+"/batches",batch,201,batchKey);
        String item=sent.get("itemIds").get(0).asString();
        send(waiter,order+"/closing",rev(1),200);
        send(waiter,order+"/reopen",rev(2),200);
        send(cashier,order+"/payments",pay(3),201);
        send(kitchen,advance(item),stage(0),200);
        send(kitchen,advance(item),stage(1),200);
        send(waiter,ROOT+"/items/"+item+"/deliver",rev(2),200);
        send(waiter,open(false)+"/cancel",Map.of("version",0,"reason","Engano"),200);
        String seated=open(true);
        send(waiter,seated+"/batches",batch(0),201);
        send(manager,seated+"/payments",override(1),201);

        var actions=sql.queryForList("select action from audit_event where tenant_id=?",String.class,a);
        assertTrue(actions.containsAll(List.of("ORDER_OPENED","BATCH_SENT","BILL_REQUESTED","ORDER_REOPENED",
                "ORDER_CLOSED","PAYMENT_CONFIRMED","ITEM_STARTED","ITEM_READY","ITEM_DELIVERED",
                "EMPTY_ORDER_CANCELLED","CLOSING_OVERRIDDEN")));
        assertEquals(2,Collections.frequency(actions,"BATCH_SENT"));
        String history=String.join("\n",sql.queryForList(
                "select to_jsonb(e)::text from audit_event e where tenant_id=?",String.class,a));
        String logs=output.getAll();
        for (String value:List.of("customerLabel","notes","Idempotency-Key",label,notes,openKey.toString(),batchKey.toString(),
                waiter.substring(7),cashier.substring(7),kitchen.substring(7),manager.substring(7),owner.substring(7))) {
            assertFalse(history.contains(value),"Dados privados na auditoria");
            assertFalse(logs.contains(value),"Dados privados nos logs");
        }
    }

    @Test void permissionsAndIsolation() throws Exception {
        String order=open(true);
        String item=send(waiter,order+"/batches",batch(0),201).get("itemIds").get(0).asString();
        assertEquals(1,sql.update("update tenant_settings set allow_waiter_close_order=true where tenant_id=?",a));
        assertEquals("FORBIDDEN",code(send(waiter,order+"/payments",pay(1),403)));
        UUID pending=account(a,"OWNER");
        sql.update("update user_account set must_change_password=true where id=?",pending);
        var admin=accounts.findByEmail(email).orElseThrow();
        sql.update("update user_account set must_change_password=false where id=?",admin.id);
        try {
            String forced=token(pending);
            for (String actor:List.of(token(admin.id),owner,manager,waiter,kitchen,cashier)) {
                boolean g=actor.equals(owner)||actor.equals(manager);
                boolean s=g||actor.equals(waiter), k=g||actor.equals(kitchen), c=g||actor.equals(cashier);
                var gets=Map.of(ROOT,s||c,order,s||c,ROOT+"/tables",s,ROOT+"/categories",s,ROOT+"/products",s,
                        ROOT+"/ready-items",s,"/kitchen/items",k);
                var posts=Map.of(ROOT,s,order+"/batches",s,order+"/cancel",s,order+"/closing",s||c,order+"/reopen",s||c,
                        order+"/payments",c,advance(item),k,ROOT+"/items/"+item+"/deliver",s);
                for (var routes:List.of(gets,posts)) for (var entry:routes.entrySet()) {
                    String method=routes==gets?"GET":"POST",path=entry.getKey();
                    call(method,path,null,null,401);
                    assertEquals("PASSWORD_CHANGE_REQUIRED",code(call(method,path,forced,null,403)));
                    call(method,path,actor,routes==gets?null:"{}",entry.getValue()?(routes==gets?200:400):403);
                }
            }
        } finally {
            sql.update("update user_account set must_change_password=? where id=?",admin.mustChangePassword,admin.id);
        }
        call("GET",order,other,null,404);
        call("GET",ROOT+"/products?categoryId="+cat,other,null,404);
        send(other,ROOT,seated(),404);
        send(other,advance(item),stage(0),404);
        send(other,order+"/payments",pay(1),404);
        assertEquals(0,call("GET","/kitchen/items",other,null,200).get("totalElements").asInt());
        String foreign=ROOT+"/"+send(other,ROOT,COUNTER,201).get("orderId").asString();
        send(other,foreign+"/batches",batch(0),404);
        send(owner,foreign+"/closing",rev(0),404);
    }

    @Test void databaseInvariants() throws Exception {
        String order=open(true);
        send(waiter,order+"/batches",batch(0),201);
        send(manager,order+"/payments",override(1),201);
        String scope=" where tenant_id='"+a+"'";
        for(String statement:List.of("update order_item set notes='x'"+scope,"update order_item set production_status='READY'"+scope,
                "update order_batch set sent_at=clock_timestamp() where false","delete from order_item where false",
                "truncate payment","delete from payment where false","update payment set method='CASH' where false",
                "update customer_order set tenant_id=null"+scope,"update customer_order set table_id=null"+scope,
                "update customer_order set opened_by='"+account(b,"OWNER")+"'"+scope,
                "insert into payment select gen_random_uuid(),tenant_id,order_id,received_by,confirmed_at,method,status,received_amount,applied_amount,change_amount from payment"+scope,
                "insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,unit_price_snapshot,quantity,total_price_snapshot,destination_snapshot) select gen_random_uuid(),tenant_id,batch_id,'"+food+"',product_variant_id,'x',1,1,1,'BAR' from order_item"+scope+" and product_id='"+coffee+"'",
                "insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,unit_price_snapshot,quantity,total_price_snapshot,destination_snapshot) select gen_random_uuid(),tenant_id,batch_id,product_id,product_variant_id,'x',1,1,2,'BAR' from order_item"+scope))
            assertThrows(DataAccessException.class,()->sql.execute(statement));
        open(true);
        assertThrows(DataAccessException.class,()->sql.update("""
                insert into customer_order(id,tenant_id,number,service_type,table_id,opened_by)
                values(gen_random_uuid(),?,'000000001','TABLE',?,?)
                """,a,UUID.fromString(table),ownerId));
    }

    JsonNode twice(String actor,String path,Object body,int status) throws Exception {
        UUID key=UUID.randomUUID();
        var first=new java.util.concurrent.atomic.AtomicReference<JsonNode>();
        var second=new java.util.concurrent.atomic.AtomicReference<JsonNode>();
        queue("tenant",a,()->first.getAndSet(send(actor,path,body,status,key)),()->second.getAndSet(send(actor,path,body,status,key)));
        assertEquals(first.get(),second.get());
        assertEquals(first.get(),send(actor,path,body,status,key));
        return first.get();
    }

    @Test @Timeout(90) void concurrentReplayAndConflicts() throws Exception {
        String order=ROOT+"/"+twice(waiter,ROOT,COUNTER,201).get("orderId").asString();
        String item=twice(waiter,order+"/batches",batch(0),201).get("itemIds").get(0).asString();
        twice(cashier,order+"/closing",rev(1),200);
        twice(waiter,order+"/reopen",rev(2),200);
        twice(cashier,order+"/payments",pay(3),201);
        twice(kitchen,advance(item),stage(0),200);
        twice(kitchen,advance(item),stage(1),200);
        twice(waiter,ROOT+"/items/"+item+"/deliver",rev(2),200);
        twice(waiter,open(true)+"/cancel",Map.of("version",0,"reason","Erro"),200);
        assertEquals(1,count("payment"));
        assertEquals(1,count("order_batch"));
        UUID key=UUID.randomUUID();
        var receipt=send(owner,ROOT,COUNTER,201,key);
        send(owner,ROOT,seated(),409,key);
        String path=ROOT+"/"+receipt.get("orderId").asString();
        send(owner,path+"/batches",batch(0),201,key);
        send(owner,path+"/batches",batch(1),409,key);
        send(owner,path+"/batches",Map.of("version",0,"items",List.of(line(food,"18.00",1),line(coffee,"6.00",2))),409,key);
        send(owner,order+"/batches",batch(0),409,key);
        send(owner,path+"/payments",pay(1),201,key);
        assertEquals(receipt,send(owner,ROOT,COUNTER,201,key));
        send(manager,ROOT,COUNTER,201,key);
        send(other,ROOT,COUNTER,201,key);
    }

    @Test @Timeout(90) void serialization() throws Exception {
        queue("dining_table",UUID.fromString(table),()->send(waiter,ROOT,seated(),201),()->send(owner,ROOT,seated(),409));
        String order=ROOT+"/"+read(ROOT).get("items").get(0).get("orderId").asString();
        queue("customer_order",id(order),()->send(waiter,order+"/batches",batch(0),201),
                ()->send(manager,order+"/cancel",Map.of("version",0,"reason","x"),409));
        String item=read(order).get("items").get(0).get("itemId").asString();
        queue("order_item",UUID.fromString(item),()->send(kitchen,advance(item),stage(0),200),
                ()->send(manager,advance(item),stage(0),409));
        queue("dining_table",UUID.fromString(table),()->send(manager,order+"/payments",override(1),201),
                ()->send(owner,order+"/payments",override(1),409));
        queue("dining_table",UUID.fromString(table),()->call("PATCH",TABLE+"/"+table+"/status",owner,state(false,0),200),
                ()->send(waiter,ROOT,seated(),409));
        String counter=open(false);
        send(waiter,counter+"/batches",batch(0),201);
        queue("customer_order",id(counter),()->send(waiter,counter+"/batches",batch(1),201),
                ()->send(cashier,counter+"/payments",pay(1),409));
        assertEquals("60.00",read(counter).get("subtotal").asString());
        assertEquals(1,count("payment"));
        queue("user_account",waiterId,()->sql.update("update user_account set auth_version=auth_version+1 where id=?",waiterId),
                ()->send(waiter,ROOT,COUNTER,401));
    }

    @Test void rollbackAndRetry() throws Exception {
        String order=open(true);
        for (String action:List.of("BATCH_SENT","CLOSING_OVERRIDDEN","PAYMENT_CONFIRMED","ORDER_CLOSED","result")) {
            boolean batch=action.equals("BATCH_SENT");
            String target=action.equals("result")?"idempotency_record":"audit_event";
            String condition=action.equals("result")?"response_status is null":"action<>'"+action+"'";
            int events=count("audit_event"),records=count("idempotency_record");
            UUID key=UUID.randomUUID();
            sql.execute("alter table "+target+" add constraint force_failure check ("+condition+") not valid");
            try {
                send(manager,order+(batch?"/batches":"/payments"),batch?batch(0):override(1),503,key);
            } finally {
                sql.execute("alter table "+target+" drop constraint force_failure");
            }
            assertEquals(events,count("audit_event"));
            assertEquals(records,count("idempotency_record"));
            assertEquals(0,count("payment"));
            assertEquals(batch?0:2,count("order_item"));
            assertEquals("OPEN",read(order).get("status").asString());
            if (batch) send(manager,order+"/batches",batch(0),201,key);
            if (action.equals("result")) send(manager,order+"/payments",override(1),201,key);
        }
    }

    @Test @Timeout(90) void contentionAndProgress() throws Exception {
        String order=open(false);
        String first=send(waiter,order+"/batches",batch(0),201).get("itemIds").get(0).asString();
        try (var pool=Executors.newVirtualThreadPerTaskExecutor();var connection=dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try(var statement=connection.prepareStatement("select id from order_item where id=? for update")) {
                statement.setObject(1,UUID.fromString(first));
                assertTrue(statement.executeQuery().next());
                try {
                    var blocked=pool.submit(()->send(kitchen,advance(first),stage(0),200));
                    waiting(1);
                    var payment=pool.submit(()->send(cashier,order+"/payments",pay(1),201));
                    payment.get(5,TimeUnit.SECONDS);
                    send(other,ROOT,COUNTER,201);
                    assertFalse(blocked.isDone());
                    connection.rollback();
                    blocked.get(5,TimeUnit.SECONDS);
                } finally { connection.rollback(); }
            }
        }
        String seated=open(true);
        String item=send(waiter,seated+"/batches",Map.of("version",0,"items",List.of(line(coffee,"6.00",5))),201)
                .get("itemIds").get(0).asString();
        send(kitchen,advance(item),stage(0),200);
        queue("order_item",UUID.fromString(item),()->send(kitchen,advance(item),stage(1),200),
                ()->send(cashier,seated+"/payments",pay(1),201));
        String next=open(false);
        send(owner,next+"/batches",batch(0),201);
        send(owner,next+"/closing",rev(1),200);
        queue("customer_order",id(next),()->send(waiter,next+"/reopen",rev(2),200),
                ()->send(cashier,next+"/payments",pay(2),409));
        queue("customer_order",id(next),()->send(cashier,next+"/payments",pay(3),201),
                ()->send(waiter,next+"/batches",batch(3),409));
        String empty=open(false);
        queue("customer_order",id(empty),()->send(owner,empty+"/cancel",Map.of("version",0,"reason","x"),200),
                ()->send(waiter,empty+"/batches",batch(0),409));
    }

    @Test @Timeout(90) void catalogRaces() throws Exception {
        String order=open(false);
        var edit=product(cat,"5.99");
        edit.put("version",0);
        queue("product",UUID.fromString(coffee),()->send(waiter,order+"/batches",batch(0),201),
                ()->call("PUT",PRODUCT+"/"+coffee,owner,edit,200));
        edit.put("version",1);
        edit.put("price","5.98");
        queue("product",UUID.fromString(coffee),()->call("PUT",PRODUCT+"/"+coffee,owner,edit,200),
                ()->send(waiter,order+"/batches",batch(1),409));
        queue("category",UUID.fromString(cat),()->call("PATCH",CAT+"/"+cat+"/status",manager,state(false,0),200),
                ()->send(waiter,order+"/batches",batch(1),409));
        call("PATCH",CAT+"/"+cat+"/status",manager,state(true,1),200);
        queue("product",UUID.fromString(food),()->call("PATCH",PRODUCT+"/"+food+"/status",owner,state(false,0),200),
                ()->send(waiter,order+"/batches",batch(1),409));
        assertEquals("30.00",read(order).get("subtotal").asString());
        assertEquals(1,count("order_batch"));
    }

    int reads() {
        return sql.queryForObject("""
                select sum(calls) from pg_stat_statements where (query ilike 'select %' or query ilike 'with orders%')
                and query not like '%pg_stat_statements%'
                """,Integer.class);
    }

    @Test @Timeout(90) void oppositeRacesAndRevokedReplay() throws Exception {
        queue("dining_table",UUID.fromString(table),()->send(waiter,ROOT,seated(),201),
                ()->call("PATCH",TABLE+"/"+table+"/status",manager,state(false,0),409));
        String order=ROOT+"/"+read(ROOT).get("items").get(0).get("orderId").asString();
        var items=List.of(Map.of("productId",coffee,"expectedUnitPrice","6.00","quantity",2,"notes","Sem açúcar"),
                Map.of("productId",coffee,"expectedUnitPrice","6.00","quantity",3,"notes","Com leite"));
        var result=send(waiter,order+"/batches",Map.of("version",0,"items",items),201);
        String last=result.get("itemIds").get(1).asString();
        for (var item:result.get("itemIds")) send(kitchen,advance(item.asString()),stage(0),200);
        send(kitchen,advance(result.get("itemIds").get(0).asString()),stage(1),200);
        queue("order_item",UUID.fromString(last),()->send(cashier,order+"/payments",pay(1),409),
                ()->send(kitchen,advance(last),stage(1),200));
        send(waiter,order+"/closing",rev(1),200);
        queue("dining_table",UUID.fromString(table),()->send(cashier,order+"/payments",pay(2),201),
                ()->send(waiter,order+"/reopen",rev(2),409));
        UUID key=UUID.randomUUID();
        send(waiter,ROOT,COUNTER,201,key);
        queue("user_account",waiterId,()->sql.update("update user_account set auth_version=auth_version+1 where id=?",waiterId),
                ()->send(waiter,ROOT,COUNTER,401,key));
        assertEquals(1,count("payment"));
        assertEquals(2,count("customer_order"));
    }

    @Test void canonicalReplayAndLimit() throws Exception {
        var key=UUID.randomUUID();
        var result=send(owner,ROOT,seated(),201,key);
        assertEquals(result,send(owner,ROOT,"{\"tableId\":\""+table.toUpperCase(Locale.ROOT)+"\",\"serviceType\":\"TABLE\"}",201,key));
        String order=ROOT+"/"+result.get("orderId").asString();
        sql.update("""
                insert into order_batch(id,tenant_id,order_id,sent_by) values(gen_random_uuid(),?,?,?)
                """,a,id(order),ownerId);
        sql.update("""
                insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,quantity,
                unit_price_snapshot,total_price_snapshot,destination_snapshot)
                select gen_random_uuid(),b.tenant_id,b.id,v.product_id,v.id,'X',999,999999999999.99,
                999999999999.99*999,'BAR' from order_batch b join product_variant v on v.tenant_id=b.tenant_id
                cross join generate_series(1,1001) where b.tenant_id=? and v.product_id=?
                """,a,UUID.fromString(coffee));
        sql.update("update product_variant set price=999999999999.99 where tenant_id=? and product_id=?",a,UUID.fromString(coffee));
        assertEquals("ORDER_LIMIT_EXCEEDED",code(send(owner,order+"/batches",
                Map.of("version",0,"items",List.of(line(coffee,"999999999999.99",999))),409)));
        assertEquals(1,count("order_batch"));
        assertEquals(1001,count("order_item"));
    }

    @Test @Timeout(120) void plans() throws Exception {
        sql.execute("create extension if not exists pg_stat_statements");
        sql.update("""
                insert into customer_order(id,tenant_id,number,service_type,customer_label,opened_by,status,closed_by,closed_at)
                select gen_random_uuid(),?,lpad(n::text,9,'0'),'COUNTER','B',?,
                case when n<=100 then 'OPEN' else 'CLOSED' end,case when n>100 then cast(? as uuid) end,
                case when n>100 then clock_timestamp()+interval '1 minute' end from generate_series(1,10000) n
                """,a,ownerId,ownerId);
        sql.update("""
                insert into order_batch(id,tenant_id,order_id,sent_by)
                select gen_random_uuid(),tenant_id,id,? from customer_order where tenant_id=?
                """,ownerId,a);
        sql.update("""
                insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,quantity,
                unit_price_snapshot,total_price_snapshot,destination_snapshot,production_status,started_by,started_at,ready_by,ready_at,
                delivered_by,delivered_at)
                select gen_random_uuid(),b.tenant_id,b.id,v.product_id,v.id,'Café',1,6,6,'BAR',
                case when done then 'DELIVERED' else 'PENDING' end,
                case when done then b.sent_by end,case when done then b.sent_at end,
                case when done then b.sent_by end,case when done then b.sent_at end,
                case when done then b.sent_by end,case when done then b.sent_at end
                from (select *,row_number() over(order by id)>100 as done from order_batch where tenant_id=?) b
                join product_variant v on v.tenant_id=b.tenant_id and v.product_id=?
                """,a,UUID.fromString(coffee));
        sql.execute("analyze customer_order; analyze order_batch; analyze order_item");
        for(String url:List.of(ROOT,"/kitchen/items","/kitchen/items?destination=BAR")) for(int n:List.of(1,100)) {
            sql.execute("select pg_stat_statements_reset()");
            long start=System.nanoTime();
            var result=read(url+(url.contains("?")?"&":"?")+"size="+n);
            long elapsed=System.nanoTime()-start;
            int calls=reads();
            System.out.printf("CD004 %s n=%d reads=%d us=%d bytes=%d%n",url,n,calls,elapsed/1000,json.writeValueAsBytes(result).length);
            assertEquals(n,result.get("items").size());
            assertEquals(3,calls);
        }
        String queue="""
                select i.id,b.sent_at,o.number,o.customer_label,i.quantity,i.notes,i.product_name_snapshot,i.version
                from order_item i join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                join customer_order o on o.tenant_id=b.tenant_id and o.id=b.order_id
                where i.tenant_id=? and i.production_status in ('PENDING','IN_PROGRESS')
                """;
        for(String condition:List.of(""," and i.destination_snapshot='BAR'"))
            sql.queryForList("explain (analyze,buffers) "+queue+condition+" order by b.sent_at,i.id limit 100",String.class,a)
                    .forEach(row->System.out.println("CD004 PLAN "+row));
        String order=open(false);
        int version=0, baseline=0;
        for (int n:List.of(1,50)) {
            sql.execute("select pg_stat_statements_reset()");
            long start=System.nanoTime();
            send(waiter,order+"/batches",Map.of("version",version++,"items",Collections.nCopies(n,line(coffee,"6.00",1))),201);
            long elapsed=System.nanoTime()-start;
            int calls=reads();
            System.out.printf("CD004 batch n=%d reads=%d us=%d%n",n,calls,elapsed/1000);
            if (n==1) baseline=calls;
            else assertEquals(baseline,calls);
        }
    }
}

~~~~~~

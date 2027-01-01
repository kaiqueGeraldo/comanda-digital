Revise em pt-BR a segunda entrega local do serviço de backup CD-010 e o empacotamento do Next.js no Railway. Verifique os achados anteriores de relógio, permissões, ACL, credenciais, runtime e CI. Examine isolamento do BFF, contrato de origens, preservação do modo local e segurança dos logs. São decisões fechadas a topologia com frontend, API única, PostgreSQL 17 e cron no mesmo ambiente Railway, backup integral horário, R2 externo e V1–V8 congeladas. Avalie riscos restantes de custos, confiança na rede interna, certificado do PG, retenção e recuperação. Não autorize publicação. Responda com achados por gravidade, evidências por arquivo e trecho, impacto, recomendação verificável e parecer separado sobre código, staging e piloto.

---

# CD-010 · Backup horário e frontend no Railway · v2 · 01/01/2027

Base Git a7a97a8c17ac5bf3d33670e30fe4389319705618 mais arquivos locais identificados nos anexos. Sem deploy, push ou execução remota. Piloto No-Go. Os anexos preservam o estado de trabalho, inclusive suporte local a Wi-Fi já existente. Nenhum pacote de revisão anterior foi incorporado.

## Evidências locais

- Imagem de backup construída com as duas etapas em Debian 13. PowerShell portátil 7.7.1 verificado por SHA-256 no build. Sonda offline sem rede com sete testes aprovados. O instante imediatamente anterior à exportação do snapshot é do executor. Keepalives mantêm a detecção de falha de conexão, sem garantia contra perda do lock por encerramento da sessão.
- Prova S3 com Moto e PG17, leitura por concessões explícitas e backup_reader NOLOGIN no destino para restaurar ACL. Duas cópias por cenário. Incidente com dump de 158.158 bytes e perda esperada somente de um suprimento posterior de R$ 1,00. Parada planejada com 158.107 bytes e perda zero. Saída zero após recuperação, validações SQL, replay de pagamentos, isolamento e jornada das lojas. Recusas intencionais em configuração, TLS, contenção, upload, assinatura, decriptação, troca e corrupção. Sem teste de ACL efetiva no R2 real ou recuperação em host Linux de outro operador.
- Frontend com Node 24 slim standalone e teste de porta 3232 aprovado. O processo demonstrou UID/GID 10001, ausência das variáveis sensíveis verificadas, login real via BFF, cookie protegido, resposta sem cache, ticket para a origem pública, GET /login 200 e nova sonda saudável após parar a API. Zero marcadores procurados em stdout e stderr. A prova local usa alias Docker para o DNS privado e origens públicas sintéticas. Não mede TLS público, rede IPv6 real do provedor ou entrega contínua de SSE.
- Lint, typecheck, Vitest (127 testes em 15 arquivos) e build normal aprovados. O primeiro ensaio teve sete falhas de SSR por ausência de origens no ambiente simulado e exceção síncrona anterior ao fetch. A configuração foi explicitada nos testes e a falha passou a respeitar o contrato assíncrono, com regressão para indisponibilidade sem perda da sessão. O smoke do contêiner passou novamente. O build sem standalone respondeu 200 em /login com next start.
- YAML conferido com oito jobs. Os novos backup-s3 e frontend-container não foram executados no GitHub. git diff --check limpo. Os oito objetos de migration em HEAD conferem com scripts/migrations.sha256. V2 e V6 têm finais de linha mistos pré-existentes no checkout Windows e nenhuma mudança no Git. Nenhuma migration foi escrita.

## Critérios ainda pendentes

A autorização futura deve identificar o mesmo candidato na CI e nos serviços. Verificar a porta interna e a proteção WireGuard do HTTP privado, HTTPS das origens públicas, SSR, TLS do banco, monitor, WORM e privilégio real no R2. O GET /login sem sessão mede apenas a disponibilidade do frontend. Confirmar recuperação e custos pelos itens B e C. Não extrapolar resultados locais para disponibilidade em loja.

## Anexos integrais

## .github/workflows/ci.yml

SHA-256 406b57241fca951e16ef5e8186e015436434b07fddda2b805ff91c60c535390c

~~~~~~
name: CD-010
on: [push, pull_request]
permissions:
  contents: read

jobs:
  backend-verify:
    runs-on: ubuntu-latest
    timeout-minutes: 40
    env:
      COMPOSE_PROJECT_NAME: cd10-backend-verify-${{ github.run_id }}-${{ github.run_attempt }}
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
          cache: maven
      - working-directory: comanda-digital-backend
        run: |
          sha256sum -c ../scripts/migrations.sha256
          test "$(find src/main/resources/db/migration -type f | wc -l)" = 8
          sh mvnw -B clean verify
  reporting-load:
    runs-on: ubuntu-latest
    timeout-minutes: 40
    env:
      COMPOSE_PROJECT_NAME: cd10-reporting-load-${{ github.run_id }}-${{ github.run_attempt }}
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
          cache: maven
      - working-directory: comanda-digital-backend
        run: sh mvnw -B -Dtest=ReportingLoadTest -Dreports.load=true test
  frontend-checks:
    runs-on: ubuntu-latest
    timeout-minutes: 20
    env:
      COMPOSE_PROJECT_NAME: cd10-frontend-checks-${{ github.run_id }}-${{ github.run_attempt }}
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '24'
          cache: npm
          cache-dependency-path: comanda-digital-frontend/package-lock.json
      - working-directory: comanda-digital-frontend
        run: |
          npm ci
          npm run lint
          npm run typecheck
          npm test
          npm run build
  e2e-regression:
    runs-on: ubuntu-latest
    timeout-minutes: 35
    env:
      COMPOSE_PROJECT_NAME: cd10-e2e-regression-${{ github.run_id }}-${{ github.run_attempt }}
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '24'
          cache: npm
          cache-dependency-path: comanda-digital-frontend/package-lock.json
      - working-directory: comanda-digital-frontend
        run: |
          npm ci
          npm run build
          npx playwright install --with-deps chromium --only-shell
      - shell: pwsh
        run: ./testar-e2e.ps1
  homologation-e2e:
    runs-on: ubuntu-latest
    timeout-minutes: 35
    env:
      COMPOSE_PROJECT_NAME: cd10-homologation-e2e-${{ github.run_id }}-${{ github.run_attempt }}
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '24'
          cache: npm
          cache-dependency-path: comanda-digital-frontend/package-lock.json
      - working-directory: comanda-digital-frontend
        run: |
          npm ci
          npm run build
          npx playwright install --with-deps chromium --only-shell
      - shell: pwsh
        run: ./testar-e2e.ps1 -Homologacao
      - run: node scripts/probe.mjs
      - run: node scripts/cut.mjs
      - run: node scripts/interruption.mjs
  dr-backup-restore:
    runs-on: ubuntu-latest
    timeout-minutes: 35
    env:
      COMPOSE_PROJECT_NAME: cd10-dr-backup-restore-${{ github.run_id }}-${{ github.run_attempt }}
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '24'
          cache: npm
          cache-dependency-path: comanda-digital-frontend/package-lock.json
      - shell: pwsh
        run: ./scripts/testar-dr.ps1
  backup-s3:
    runs-on: ubuntu-latest
    timeout-minutes: 40
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '24'
      - run: docker build -f ops/backup/Dockerfile -t cd010-backup:local .
      - run: |
          docker run --rm --network none --entrypoint python3 \
            -v "$PWD/ops/backup/railway.toml:/config.toml:ro" \
            -v "$PWD/ops/backup/test_contract.py:/test.py:ro" cd010-backup:local -I /test.py
      - run: node scripts/dr.mjs --local-s3
  frontend-container:
    runs-on: ubuntu-latest
    timeout-minutes: 35
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: '24'
      - run: node scripts/probe-web.mjs

~~~~~~

## comanda-digital-frontend/Dockerfile

SHA-256 b2d1a7f278c23121e6d201515df7469085711b6dcddefca8522b1f0d8d7d8c46

~~~~~~
FROM node:24-slim AS build
WORKDIR /app
ENV NEXT_TELEMETRY_DISABLED=1
COPY package.json package-lock.json ./
RUN --mount=type=cache,target=/root/.npm npm ci
COPY . .
RUN mkdir -p public && NEXT_STANDALONE=1 npm run build

FROM node:24-slim
WORKDIR /app
ENV NODE_ENV=production NEXT_TELEMETRY_DISABLED=1 HOSTNAME=:: PORT=3100
COPY --from=build --chown=10001:10001 /app/.next/standalone ./
COPY --from=build --chown=10001:10001 /app/.next/static ./.next/static
COPY --from=build --chown=10001:10001 /app/public ./public
USER 10001:10001
EXPOSE 3100
HEALTHCHECK --interval=5s --timeout=4s --start-period=15s --retries=6 \
  CMD ["node","-e","fetch('http://127.0.0.1:'+(process.env.PORT||3100)+'/login',{redirect:'manual',signal:AbortSignal.timeout(3000)}).then(r=>process.exit(r.status===200?0:1),()=>process.exit(1))"]
CMD ["sh","-ec","export PORT=\"${PORT:-3100}\" HOSTNAME=::; exec node server.js"]

~~~~~~

## comanda-digital-frontend/.dockerignore

SHA-256 a5698447409e90394bda78cf43f4f88ab6e85ecee360eb31a7a15aa2b51ef17d

~~~~~~
**
!package.json
!package-lock.json
!postcss.config.mjs
!tsconfig.json
!next.config.ts
!src/
!public/
**/.env*
**/*.pem
**/*.key

~~~~~~

## comanda-digital-frontend/railway.toml

SHA-256 dcfb7ec2217ac9af588ffe6d49db8c06717a24313aa68035124b9cc629d6f661

~~~~~~
[build]
builder = "DOCKERFILE"
dockerfilePath = "Dockerfile"

[deploy]
healthcheckPath = "/login"
healthcheckTimeout = 90

~~~~~~

## comanda-digital-frontend/next.config.ts

SHA-256 82bdc1755a18451e6e4e4db1b210cc36890de1292feaad139cbc9e515b19687f

~~~~~~
import type { NextConfig } from "next";

// O repositório mantém suas instruções na raiz.
const config: NextConfig = {
  output: process.env.NEXT_STANDALONE === "1" ? "standalone" : undefined,
  agentRules: false,
  allowedDevOrigins: process.env.CD_DEV_WIFI_IP ? [process.env.CD_DEV_WIFI_IP] : [],
  experimental: { agentUpgrade: false },
};

export default config;

~~~~~~

## comanda-digital-frontend/playwright.config.ts

SHA-256 7f1b4120623bff1633555be1c100d65ca7e01112b9ab8c7aff0c4c3af540ff60

~~~~~~
import { defineConfig } from "@playwright/test";
const port = Number(process.env.CD_WEB_PORT ?? 3100);
const baseURL = "http://localhost:" + port;
export default defineConfig({
  testDir: "tests/e2e",
  timeout: 480000,
  expect: { timeout: 15000 },
  use: { baseURL, viewport: { width: 360, height: 740 } },
  webServer: process.env.CD_E2E_DEV === "1" ? undefined : {
    command: "npx --no-install next start -p " + port,
    url: baseURL + "/login",
    env: { API_URL: "http://127.0.0.1:" + (process.env.CD_API_PORT ?? "8180"), APP_ORIGIN: baseURL },
    reuseExistingServer: false,
  },
});

~~~~~~

## comanda-digital-frontend/src/session.ts

SHA-256 9bad4356fa51aa68396625409528f8cbcbb783514d01ac7db310729e99bc5c09

~~~~~~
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

export function loopback(url: URL) {
  return ["localhost", "127.0.0.1", "[::1]"].includes(url.hostname);
}

export function publicOrigin(value?: string) {
  if (!value || !/^https?:\/\/[^\s/@?#\\]+$/.test(value) || value.includes("*")) throw new Error();
  const url = new URL(value);
  if (url.origin !== value || url.port === "0" || url.hostname.endsWith(".railway.internal") ||
      (url.protocol !== "https:" && !loopback(url))) throw new Error();
  return url;
}

export async function backend(method: string, path: string, token?: string, body?: string, key?: string) {
  const base = process.env.API_URL?.replace(/\/+$/, "");
  if (!base) throw new Error();
  const api = new URL(base);
  const localApp = loopback(publicOrigin(process.env.APP_ORIGIN));
  const internal = /^[a-z0-9-]+\.railway\.internal$/.test(api.hostname);
  if (api.origin !== base || api.port === "0" || !["http:", "https:"].includes(api.protocol) ||
      (api.protocol === "http:" && !internal && !localApp) ||
      (internal && localApp)) throw new Error();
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

## comanda-digital-frontend/src/app/api/[...path]/route.ts

SHA-256 f9f5e7d11730ba5065dca306e2dd1e1c9f032d0c951b8aa9c00d21115e3f937c

~~~~~~
import {reports,reportQuery,type View} from "../../../report-contracts";
import { NextRequest, NextResponse } from "next/server";
import { storeRoute, storeQuery, validStoreBody, validatedBody, storeResult } from "../../../store-contracts";
import { backend, cookieName, identity, loopback, publicOrigin } from "../../../session";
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
  ["EVENT_LIMIT_REACHED","Limite de conexões ou tickets atingido."],
  ["PAYLOAD_TOO_LARGE","Envie menos dados."],["IDEMPOTENCY_CONFLICT","Chave já usada em outra ação."],
  ["TABLE_INACTIVE","Mesa inativa."],
  ["PRICE_CHANGED","O preço mudou. Revise o carrinho."],["PRODUCT_UNAVAILABLE","Remova ou substitua o produto indisponível."],
  ["SHIFT_ALREADY_OPEN","Já existe um turno aberto."],["SHIFT_CLOSED","Turno encerrado."],
  ["SERVICE_FEE_CHANGED","Percentual alterado. Revise o serviço."],["SERVICE_FEE_FROZEN","Serviço já definido."],
  ["SERVICE_FEE_DECISION_REQUIRED","Escolha o serviço."],["AMOUNT_EXCEEDED","O valor supera o saldo."],
  ["RECONCILIATION_CHANGED","Lançamentos alterados. Revise a conferência."],
  ["PAYMENT_CONTEXT_REQUIRED","Atualize a estação antes de receber."],["ORDER_LIMIT_EXCEEDED","Limite da comanda excedido."],
  ["CANCELLATION_PENDING","Aguarde a decisão do cancelamento."],["ORDER_HAS_PAYMENTS","Já há pagamento confirmado nesta comanda."],
  ["PRODUCTION_PENDING","Aguarde o preparo."],["OVERRIDE_NOT_APPLICABLE","Exceção não aplicável."],
  ["CATEGORY_INACTIVE","Escolha uma categoria ativa."], ["NOT_FOUND","Cadastro não encontrado."],
  ["ACCOUNT_CONFLICT","Não foi possível usar esses dados. Revise o cadastro."],
  ["TABLE_CONFLICT","Essa identificação já está em uso."],
  ["CATEGORY_CONFLICT","Esse nome de categoria já está em uso."],
  ["SIZE_CONFLICT","Esse tamanho já existe."],["FLAVOR_CONFLICT","Esse sabor já existe."],
  ["OPTION_CONFLICT","Essa opção já existe."],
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
    .filter(key => /^(bucket|decisionReason|decision|expectedFromLabel|expectedToLabel|deliveredException|orderVersion|itemVersion|fromTableId|toTableId|openingFloat|amount|expectedTotals|countedAmounts|shiftId|applyServiceFee|expectedServiceFeePercentage|type|pizza|sizeId|flavorIds|addonIds|expectedPricingRule|crustId|maxFlavors|kind|prices|unavailable|optionId|flavorId|items|notes|quantity|productId|expectedUnitPrice|tableId|customerLabel|serviceType|reason|method|receivedAmount|overrideReason|overridePendingProduction|productionStatus|ids|id|page|size|version|active|role|temporaryPassword|label|capacity|categoryId|destination|price|serviceFeePercentage|pizzaPricingRule|allowWaiterCloseOrder|businessDayStart|email|password|currentPassword|newPassword|name|displayName|slug|timezone|owner\.(name|email|temporaryPassword))$/.test(key))
    .map(key => [key, key === "currentPassword" ? "Confira a senha atual." : "Confira este campo."]));
  const result = problem(response.status, code, message, safe);
  const retry = response.headers.get("Retry-After");
  if (response.status === 429 && code === "EVENT_LIMIT_REACHED" && retry &&
      /^[1-9]\d*$/.test(retry) && Number.isSafeInteger(Number(retry)))
    result.headers.set("Retry-After", retry);
  return result;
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

function streamEndpoint() {
  const configured = process.env.PUBLIC_API_URL;
  const app = publicOrigin(process.env.APP_ORIGIN);
  const api = publicOrigin(configured ?? process.env.API_URL);
  if ((!loopback(app) && loopback(api)) || (configured === undefined && !loopback(api))) throw new Error();
  return api.origin + "/events/stream";
}

async function route(req: NextRequest) {
  const path = req.nextUrl.pathname.slice(4);
  const method = req.method;
  const store = storeRoute(path);
  const op = operation(path,method);
  const ticket = path === "/events/tickets";
  const view=path.slice(9) as View;
  const report=path.startsWith("/reports/")&&Object.hasOwn(reports,view);
  const methods = report ? ["GET"] : ticket ? ["POST"] : op?.methods ?? store?.methods ?? allowed(path);
  if (!methods) return problem(404, "NOT_FOUND", "Rota desconhecida.");
  if (!methods.includes(method)) return problem(405, "METHOD_NOT_ALLOWED", "Método não permitido.");
  const origin = req.headers.get("origin");
  try { publicOrigin(process.env.APP_ORIGIN); }
  catch { return problem(503, "UNAVAILABLE", "Serviço indisponível. Tente novamente."); }
  const wifi = process.env.CD_DEV_WIFI_IP;
  const viaWifi = process.env.NODE_ENV === "development" && process.env.APP_ORIGIN === "http://localhost:3100" &&
    !!wifi && origin === `http://${wifi}:3100` && req.headers.get("host") === `${wifi}:3100`;
  if (method !== "GET" && (!origin || (origin !== process.env.APP_ORIGIN && !viaWifi)))
    return problem(403, "INVALID_ORIGIN", "Origem inválida.");

  const login = path === "/auth/login";
  const logout = path === "/auth/logout";
  const token = login ? undefined : req.cookies.get(cookieName)?.value;
  const invalid = () => cookie(problem(401, "INVALID_SESSION", "Sessão inválida. Entre novamente."));
  const unconfirmed = () => cookie(problem(503, "LOGOUT_UNCONFIRMED",
    "Sessão local removida. Não foi possível confirmar a saída nos outros dispositivos."));
  if (!login && !token) return logout ? unconfirmed() : invalid();

  const bad = () => problem(400, "VALIDATION_ERROR", "Dados inválidos.");
  if(report) {
    try {
      const me=await backend("GET","/auth/me",token);
      if(me.status===401) return invalid();
      if(me.status!==200) throw new Error();
      const user=identity(await me.json());
      if(user.mustChangePassword===true) return problem(403,"PASSWORD_CHANGE_REQUIRED","Altere sua senha.");
      if(user.mustChangePassword!==false||typeof user.role!=="string") throw new Error();
      if(!["OWNER","MANAGER"].includes(user.role)) return problem(403,"FORBIDDEN","Acesso negado.");
      const query=reportQuery(view,req.nextUrl.search);
      if(query===null||req.body) return bad();
      const result=await backend("GET",path+query,token);
      if(result.status===401) return invalid();
      if(!result.ok) {
        if(result.status===500) return problem(500,"INTERNAL_ERROR","Erro interno. Tente novamente.");
        const {code}=await result.json();
        const allowed=result.status===400?["VALIDATION_ERROR"]:result.status===403?["PASSWORD_CHANGE_REQUIRED","FORBIDDEN"]:
          result.status===404?["NOT_FOUND"]:[];
        if(!allowed.includes(code)) throw new Error();
        return problem(result.status,code,messages.get(code)!);
      }
      if(result.status!==200) throw new Error();
      return NextResponse.json(reports[view](await result.json()),{headers});
    } catch {return problem(503,"UNAVAILABLE","Serviço indisponível. Tente novamente.");}
  }
  const params = req.nextUrl.searchParams;
  const query = op ? operationQuery(op.name,params) : store?.collection && method === "GET" ? storeQuery(store.resource,params)
    : path === "/admin/tenants" && method === "GET" ? pagination(params) : "";
  if (query === null || ((store || path.startsWith("/admin/")) && !query && params.size)) return bad();
  const key = op && method==="POST" ? req.headers.get("Idempotency-Key") ?? "" : undefined;
  if (key!==undefined && (!canonical.test(key) || (op && ["request","decision","transfers"].includes(op.name) && !/^[a-f0-9-]{14}4...-[89ab]/i.test(key)))) return bad();
  let body;
  if (ticket && (req.nextUrl.search || req.headers.has("Idempotency-Key"))) return bad();
  if ((ticket || logout) && req.body && await hasLogoutBody(req.body)) return bad();
  if (method !== "GET" && !logout && !ticket) {
    if (!/^application\/json(?:\s*;\s*charset=utf-8)?$/i.test(req.headers.get("content-type") ?? ""))
      return problem(415,"UNSUPPORTED_MEDIA_TYPE","Envie os dados em JSON.");
    let large=false;
    const raw = await validatedBody(req,data => op ? operationBody(op.name,data)
      : store ? validStoreBody(store.resource,method,data) : !!payload(path,method,data),
      op ? 128*1024 : 16384,()=>{large=true;});
    if (large && (op || store)) return problem(413,"PAYLOAD_TOO_LARGE","Envie menos dados.");
    if (!raw) return bad();
    body = raw;
  }

  try {
    // No celular o loopback aponta para o aparelho. Não emita um ticket para esse destino.
    if (ticket && viaWifi) return problem(503, "UNAVAILABLE", "Tempo real indisponível pelo Wi-Fi de desenvolvimento.");
    const streamUrl = ticket ? streamEndpoint() : undefined;
    const response = await backend(method, path + query, token, body, key);
    if (logout && response.status !== 204) return unconfirmed();
    if (response.status === 401 && !login) return invalid();
    if (!response.ok) {
      const tableConflict = (op?.name==="open" || op?.name==="transfers") ? "Esta mesa já possui uma comanda aberta."
        : store?.resource==="tables" && method==="PATCH" ? "Encerre a comanda antes de desativar a mesa." : undefined;
      return await failure(response,!!store,!!op,tableConflict);
    }
    if (logout || path === "/auth/change-password") {
      if (response.status !== 204) throw new Error();
      return cookie(new NextResponse(null, { status: 204, headers }));
    }
    const data = await response.json();
    if (ticket) {
      if (response.status !== 201 || Object.keys(data).length !== 2 || typeof data.ticket !== "string" ||
          !/^[A-Za-z0-9_-]{42}[AEIMQUYcgkosw048]$/.test(data.ticket) || typeof data.expiresAt !== "string" ||
          !/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d{1,9})?Z$/.test(data.expiresAt) ||
          !(Date.parse(data.expiresAt) > Date.now())) throw new Error();
      return NextResponse.json({ ticket: data.ticket, expiresAt: data.expiresAt, streamUrl }, { status:201, headers });
    }
    if (op) return NextResponse.json(operationResult(op.name,data,response.status,op.name==='payments' && !('shiftId' in JSON.parse(body!))),{headers,status:response.status});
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

## comanda-digital-frontend/src/access.ts

SHA-256 9f240f37f0cbb4e34144288f130a9da4072b24c50c9121ee8712f639a057a442

~~~~~~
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

## comanda-digital-frontend/tests/access.test.ts

SHA-256 682dbefd0a312608986856b6c41582049a346fb2cc37a8485c118c0ac82ded2b

~~~~~~
import { afterEach, beforeEach, expect, it, vi } from "vitest";
import { access } from "../src/access";
import { destination, permitted, type Identity } from "../src/session";

const cookie = vi.hoisted(() => vi.fn());
vi.mock("next/headers", () => ({ cookies:async () => ({ get:cookie }) }));
vi.mock("next/navigation", () => ({ redirect:(url:string) => { throw new Error(url); } }));
beforeEach(() => {
  vi.stubEnv("APP_ORIGIN", "https://web.example.test");
  vi.stubEnv("API_URL", "http://api.railway.internal:8180");
});
afterEach(() => { vi.unstubAllGlobals(); vi.unstubAllEnvs(); cookie.mockReset(); });

it("preserva a sessão se o destino do BFF estiver mal configurado", async () => {
  cookie.mockReturnValue({value:"test"});
  vi.stubEnv("API_URL", "http://api.example.test");
  const api = vi.fn();
  vi.stubGlobal("fetch", api);
  expect(await access("admin")).toBeNull();
  expect(api).not.toHaveBeenCalled();
});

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
  expect(permitted(user,target.slice(1))).toBe(true);
  user.mustChangePassword = true;
  expect(permitted(user,target.slice(1))).toBe(false);
  await expect(access("admin")).rejects.toThrow("/alterar-senha");
});

~~~~~~

## comanda-digital-frontend/tests/bff.test.ts

SHA-256 3a88bbe02addb4ff14b5207d3f7936cd266e1a8ca1482cfb7015c2fa42033cd5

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

it("aceita localhost e o Wi-Fi detectado só em desenvolvimento, sem emitir tickets para o celular", async () => {
  vi.stubEnv("NODE_ENV", "development");
  vi.stubEnv("CD_DEV_WIFI_IP", "172.16.0.73");
  const host = "172.16.0.73:3100";
  const wifi = "http://" + host;
  const login = (source = wifi, target = host) => POST(new NextRequest(wifi + "/api/auth/login", {
    method: "POST", headers: { origin: source, host: target, "Content-Type": "application/json" },
    body: JSON.stringify({ email: identity.email, password: "test-only" }),
  }));
  fetchApi.mockImplementation(() => Response.json({ identity, token: "private", expiresAt: Date.now()/1000 + 300 }));
  for (const res of [await login(), await request("auth/login")]) {
    expect(res.status).toBe(200);
    expect(res.cookies.get("cd_session")).toMatchObject({ httpOnly: true, secure: false });
  }
  expect((await login(wifi, "localhost:3100")).status).toBe(403);
  expect((await login("http://172.16.0.74:3100")).status).toBe(403);
  expect((await POST(new NextRequest(wifi + "/api/events/tickets", {
    method: "POST", headers: { origin: wifi, host, cookie: "cd_session=session" },
  }))).status).toBe(503);
  vi.stubEnv("NODE_ENV", "production");
  expect((await login()).status).toBe(403);
  expect(fetchApi).toHaveBeenCalledTimes(2);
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

~~~~~~

## scripts/probe-web.mjs

SHA-256 e2928123a3d587551878c8a510369318166efe52fe673bc00e317696571019a4

~~~~~~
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

~~~~~~

## scripts/lab.mjs

SHA-256 f326f5f2214e9efd2d98422b2e79937ec109d8e0b1d61274e28a278dc0a1e386

~~~~~~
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

~~~~~~

## docs/ARCHITECTURE.md

SHA-256 9ec571b972d331a64d8dbf3827caefd9d56b47a2e8841632e6d0fe2758067140

~~~~~~
# Arquitetura

Monólito modular em uma réplica. PostgreSQL é a fonte de verdade. Transações locais mantêm as invariantes de [domínio](DOMAIN_AND_RULES.md) sem coordenação distribuída.

## Limites dos oito módulos

| Módulo | Responsabilidade |
| --- | --- |
| `identity` | Conta, credenciais, autenticação e autorização |
| `tenant` | Administração global de unidades, criação do proprietário com identity, equipe e configurações |
| `catalog` | Produtos, composições, preços e disponibilidade |
| `ordering` | Mesas, balcão, comandas, transferências, lotes, snapshots e cancelamentos |
| `kitchen` | Projeção da fila e comandos de preparo sobre os itens de ordering |
| `billing` | Taxa, pagamentos, liquidação e turnos de caixa |
| `reporting` | Projeções, histórico e agregações por período operacional |
| `audit` | Registro de autoria e decisões na transação de negócio |

`shared` é um pacote técnico mínimo, sem entidades de negócio. Comandos usam serviços do módulo responsável. Evitar escrita direta em repositórios alheios. Por exemplo, billing coordena pagamento e encerramento via ordering na mesma transação. A cozinha consulta os itens originais, sem segunda cópia do pedido.

## Identidade e isolamento

- Banco e schema compartilhados. `user_account.tenant_id` nulo se e somente se o perfil for `ADMIN`. Conta operacional vinculada a uma única unidade. O administrador global gerencia unidades e cria o primeiro OWNER, sem acesso às operações, relatórios ou streams de loja.
- `tenant_id` obrigatório em dados comerciais. Chave única `(tenant_id, id)` nos pais e FKs compostas nos filhos, por exemplo `(tenant_id, order_id)` de payment para customer_order. Para mesa opcional, validar também a correspondência com `service_type`. Escopar unicidades locais por unidade.
- Toda leitura, escrita, projeção e assinatura usa o tenant autenticado, inclusive buscas por ID. FKs evitam vínculos cruzados, mas não filtram leituras. Recurso de outra unidade retorna 404. Rotas administrativas identificam explicitamente a unidade administrada.
- Navegador → BFF Next.js → Spring Security. Cookie JWT HttpOnly, SameSite=Lax, Path=/ e Secure em produção. BFF valida origem exata em mutações, permite apenas rotas e métodos conhecidos, monta o Bearer no servidor e desabilita cache privado compartilhado. Nunca devolver JWT ao JavaScript.
- Validar assinatura, expiração, identidade, papel, vínculo, conta e unidade ativos e `auth_version` a cada requisição. Incrementar a versão em troca/redefinição de senha, mudança de perfil ou desativação da conta. Desativar unidade invalida também as sessões de sua equipe. Reativação não restaura tokens antigos. Uma leitura indexada por requisição permite revogação sem cache defasado.
- Negar por padrão. BFF e UI orientam a navegação. Spring aplica RBAC e políticas contextuais em cada comando. O contrato de sessão inicial está em [CD-001](slices/CD-001.md).

## Tempo real em réplica única a partir do CD-005

1. O navegador autenticado solicita `POST /api/events/tickets` ao BFF. O BFF repassa o Bearer para `POST /events/tickets` no Spring. A resposta contém apenas um ticket opaco de uso único e validade curta, sem cache.
2. O backend mantém em memória ticket, vencimento, conta, tenant, versão e canais permitidos. Consumir atomicamente em `GET /events/stream?ticket=…` diretamente no Railway via `EventSource`. Revalidar autorização. Rejeitar expiração e replay. Usar HTTPS, origem explícita no CORS e ocultar a query nos logs de acesso. O JWT nunca vai na URL.
3. Registrar Servlet Async por unidade e permissão com WriteListener não bloqueante. A fila é limitada por conexão e o prazo sem progresso é de cinco segundos, independente do timeout REST. Remover em erro, conclusão e timeout. Encerrar streams na expiração da sessão, revogação ou desativação. Limpar tickets vencidos. Manter sinal periódico de conexão e limitar filas de clientes lentos.
4. Publicar eventos internos na transação. `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)` envia avisos aos emissores autorizados após confirmação. Rollback não gera aviso. Falha de envio não desfaz a venda. Não há outbox, worker ou polling de publicação no banco.
5. O KDS carrega a fila via REST ao iniciar, inclusive se o stream demorar. Ao abrir o canal, reconciliar novamente e reaplicar a consulta se chegarem avisos durante a leitura. Usar IDs e revisões para descartar duplicatas e respostas antigas. Salão e caixa também atualizam suas projeções.
6. Em erro, fechar o EventSource antigo para impedir tentativa automática com ticket consumido. Reconectar automaticamente com espera progressiva, novo ticket e nova reconciliação. Mostrar desconexão e consultar a fila periodicamente por REST durante a contingência. Em sessão inválida, interromper tentativas e pedir login.

Um processo pode cair entre commit e aviso. Reconciliação recupera o estado, sem garantia de replay de cada alerta. Aumentar o número de réplicas exige rever a distribuição de eventos e o consumo único dos tickets.

## Escritas e leituras

No [CD-004](slices/CD-004.md), `proxy.ts` verifica a sessão antes do streaming em gestão, salão, cozinha e caixa. Desde o [CD-005](slices/CD-005.md), as projeções operacionais usam polling a cada cinco segundos na aba visível somente durante a contingência. Cada página também valida a sessão no servidor, com uma segunda consulta para não confiar em identidade fornecida pelo navegador. A API aplica a autorização definitiva. O BFF valida o contrato de entrada e preserva o texto JSON até o Jackson decidir duplicatas e tipos numéricos.

Nos cadastros da loja, o lock compartilhado da unidade permite edições independentes e espera pela desativação administrativa. Em seguida, `identity` estabiliza ator e eventual conta alvo por UUID. A revisão de cadastro é distinta de `auth_version`. No produto SIMPLE, uma revisão pública protege o preço e os demais campos. A criação atômica pelo catálogo garante a presença da variação. A FK direta e a unicidade impedem órfãos e duplicatas, mas SQL externo poderia criar produto sem variação.

- Índice único parcial por `(tenant_id, table_id)` para TABLE em OPEN ou CLOSING. Abrir sob lock da mesa. Transferir com locks das mesas em ordem de ID, depois da comanda, revalidando origem e destino. Confirmar mudança, histórico e auditoria juntos.
- Serializar envio, cancelamento e pagamento por comanda, nunca por restaurante. Quando aplicável, adquirir primeiro o turno, depois a comanda e por fim os itens em ordem estável. Fechar turno sob o mesmo lock dos recebimentos. Usar revisão e transição condicional para preparo e edição de cadastro. Conflito de estado retorna 409.
- Uma `Idempotency-Key` por intenção de envio, transferência, decisão ou pagamento. BFF preserva a chave. Unicidade por tenant, autor, operação e chave. Incluir alvo e conteúdo na impressão digital da requisição. Reservar chave e persistir resultado com a operação na mesma transação. Repetição autorizada idêntica retorna o resultado original, conteúdo diferente retorna 409, rollback permite repetir. Revalidar autorização antes do replay.
- No CD-004, estabilizar unidade e ator, reservar a intenção, travar a mesa quando aplicável e depois a comanda. O envio dispensa mesa e lê conjuntos de produtos, categorias e variações nessa ordem. O caixa trava itens de mesa por UUID para conferir pendências. No balcão o subtotal é imutável sob a raiz e o caixa não espera pelo preparo. Não há turno nesta demonstração.
- Buscar preços em lote, montar projeções de mesas e fila sem N+1 e paginar históricos. Indexar por tenant e filtros de estado/data. Agregar pagamentos e itens separadamente antes de combinar totais.

### Catálogo de pizzas no CD-006

A [V5](../comanda-digital-backend/src/main/resources/db/migration/V5__pizza_catalog_and_snapshots.sql) amplia os valores de itens e congela tamanho, regra, parcelas e contagens. Chaves compostas restringem componentes à unidade e ao produto. O serviço garante a completude dos filhos na transação. A fila e Prontos agregam sabores e opções separadamente, sem selecionar preços. O consumo inclui os valores congelados e soma somente as linhas da comanda.

Em envios com pizza, depois da comanda, ler a regra com lock compartilhado. Depois estabilizar produtos, categorias, variações, tamanhos, sabores, opções e os pares de preço selecionados, por conjunto em ordem de chave. O gestor trava primeiro o produto em modo exclusivo. Esse custo serializa alterações na mesma pizza e protege a criação de células ausentes. Outras pizzas permanecem independentes. A leitura para montagem e as grades da gestão usam REPEATABLE READ. A montagem não reserva o preço.

A configuração normalizada exige quatro leituras além da autenticação e cresce com as células elegíveis. O limite de 50 produtos não limita os bytes da resposta. As estimativas no navegador usam centavos inteiros. A autoridade para disponibilidade, cálculo e limite acumulado permanece em Spring. O SSE não recebe a composição. Detalhes e critérios em [CD-006](slices/CD-006.md).

### Caixa e liquidação no CD-007

A [V6](../comanda-digital-backend/src/main/resources/db/migration/V6__cash_register_and_settlement.sql) exige turno e data nas novas parcelas. Antes de alterar a estrutura, verifica a quitação integral das comandas fechadas anteriores. A conferência é imutável e um trigger diferido verifica a quantidade de meios no commit.

Depois da unidade, ator e reserva, billing estabiliza o turno com SHARE para receber ou UPDATE para movimentar e encerrar. Ordering adquire mesa e raiz nessa ordem. A preferência é estabilizada após a raiz e antes dos itens, travados apenas na quitação de mesa. O replay do garçom segue direto da reserva à preferência e termina ali. O fechamento agrega em novas instruções após a espera e dispensa a raiz das comandas. A abertura disputa a unicidade parcial por loja. A ordem evita a inversão com o envio de pizzas. Uma quitação aguardando preparo pode atrasar o encerramento do turno.

Até o CD-007 o detalhe combina quatro consultas em REPEATABLE READ. O saldo deriva das linhas e parcelas, sem contador compartilhado no turno. Essa escolha permite pagamentos de comandas distintas em paralelo, com custo acumulado quadrático no número de parcelas se a mesma comanda receber muitas vezes. A conferência percorre os lançamentos de um turno. Medir contenção antes de introduzir totais materializados. Sinais financeiros pós-commit invalidam as leituras autorizadas sem transportar valores. Consultar [CD-007](slices/CD-007.md).

### Transferência e cancelamento no [CD-008](slices/CD-008.md)

A transferência adquire o par de mesas informado na ordem do PostgreSQL e depois a raiz. Se o vínculo mudou, a operação termina em conflito. Abrir a origem novamente só é possível após commit. Solicitar e decidir travam a raiz, o item e, na decisão, a solicitação. Avanço e entrega travam apenas o item. Reler em nova instrução após a espera impede usar o snapshot anterior ao lock.

A V7 guarda movimentos com rótulos históricos e uma única pendência por item. A autorização e a soma válida dependem dos serviços transacionais. As projeções agregam decisões por item com LATERAL e unem autores pelo par de unidade e ID. O detalhe usa seis consultas em REPEATABLE READ. A fila filtra zerados antes da paginação, por isso a contagem ainda percorre candidatos históricos. O painel pagina antes de buscar a composição dos itens distintos.

Somente /gestao/cancelamentos assina SSE na gestão. Um aviso invalida imediatamente a confirmação e a ação operacional afetadas. A reconciliação por REST mantém o limite de 150 ms para agrupar avisos e a contingência visível de cinco segundos. O aviso da cozinha sobre mudança de identificação não inclui o ID da mesa.

### Relatórios por dia operacional no [CD-009](slices/CD-009.md)

O serviço de calendário em tenant lê as preferências sob SHARE depois da raiz e antes do item. A unidade já está protegida contra troca de fuso. Billing passa o calendário à quitação sem nova leitura. Ordering consulta o relógio do PostgreSQL após as esperas, aplica os limites de abertura, confirmação ou solicitação e grava instante e dia juntos. A preferência pode prolongar a retenção da raiz. A reserva é revertida se a espera exceder o limite do comando.

A V8 adiciona dois dias anuláveis com CHECK NOT VALID e cinco índices. Os guards preservam terminais antigos. Aplicar com a réplica parada e reiniciar com API e BFF compatíveis. Cada GET de reporting tem snapshot próprio em REPEATABLE READ somente leitura. Resumo, produtos, turnos, comandas e decisões usam até 6, 3, 6, 4 e 3 SELECTs de negócio respectivamente. Somam-se autenticação e pré-checagem no BFF. A lista de produtos agrupa antes de paginar e busca o último nome apenas para os produtos selecionados. A contagem encerra a leitura de produtos em duas consultas se a página estiver vazia. Para páginas com resultados, DISTINCT ON escolhe os últimos itens em conjunto. A CTE last_item materializa no máximo 100 resultados para evitar que o join percorra a ordenação inteira a cada produto. O custo de ordenar os candidatos e de descartar linhas em OFFSET profundo está nas [medições](slices/CD-009-medicoes.md).

O navegador solicita o resumo e a seção ativa em sequência, sem stream ou polling. O proxy protege a navegação antes do streaming. O BFF verifica o perfil antes de interpretar a query, descarta campos não contratados e preserva o cookie em indisponibilidade. O Spring repete a autorização e obtém o tenant da sessão.

## Execução e deploy

Localmente, `iniciar.ps1` prepara API e PostgreSQL via Docker Compose e inicia Next.js pelo npm. O alvo é um projeto Railway com ambiente separado por estágio, quatro serviços e uma réplica da API. Next.js standalone serve UI e BFF em contêiner sem root, Spring expõe REST privado e SSE público, PostgreSQL 17 fica sem proxy público e o cron horário envia cópias cifradas ao R2. O Next recebe apenas configuração de origens e porta. APP_ORIGIN é a origem HTTPS exata da UI em Next e Spring. API_URL=http://api.railway.internal:8180 usa HTTP na [rede privada WireGuard](https://docs.railway.com/networking/private-networking) sem TLS de aplicação nesse trecho. PUBLIC_API_URL é a origem HTTPS pública do Spring, sem caminho. Apenas o stream longo vai diretamente do navegador à API. Validar CORS, expiração, buffering e reconexão no ambiente real antes do piloto. Segredos por ambiente. CI executa testes e builds antes de qualquer publicação.

### Recuperação e encerramento do CD-010

A API em réplica única drena streams no fechamento do contexto, antes da espera do servidor HTTP. A reserva de stream anterior à drenagem não autoriza um novo AsyncContext durante a parada. Encerrar o processo perde avisos transitórios. A reconciliação REST continua obrigatória. A sonda usa PORT (8180 por padrão), readiness e validação JDBC com limite de um segundo após a aquisição. A validação do pool também tem limite de um segundo. Conexões lentas podem ser descartadas durante degradação da rede.

O backup lógico do PostgreSQL 17 captura a visão MVCC, incluindo histórico Flyway, autoria e reservas idempotentes. A comparação ordenada custa ordenação por tabela e leitura integral. Monitorar retenção de versões, temporários e disco. O intervalo desde a última cópia determina a exposição a perda. Antes de reabrir após restauração, rotacionar JWT_SECRET e conciliar pagamentos com a loja. Ver [procedimento](slices/CD-010.md) e [evidências](slices/CD-010-homologacao.md).

~~~~~~

## README.md

SHA-256 9ffa744acf69b61bd52b5f5ec6f04a811178305b7293403f9a650c3a3e0e844a

~~~~~~
# Comanda Digital

## Homologação e recuperação do [CD-010](docs/slices/CD-010.md)

**Piloto No-Go.** Consulte as [medições locais, fichas e pendências](docs/slices/CD-010-homologacao.md). A homologação usa dados sintéticos e projetos descartáveis. A validação em staging e loja continua obrigatória.

Com PowerShell 7, Node 24, Docker Compose, frontend compilado e Chromium instalado, execute na raiz:

```powershell
./testar-e2e.ps1
./testar-e2e.ps1 -Homologacao
node scripts/probe.mjs
node scripts/cut.mjs
node scripts/interruption.mjs
./scripts/testar-dr.ps1
```

### Frontend em contêiner no Railway

No mesmo projeto e ambiente, separar frontend Next.js com BFF, API Spring única, PostgreSQL 17 privado e cron de backup. Cada serviço usa apenas suas variáveis. A configuração é local e não autoriza publicação.

- Frontend com raiz `/comanda-digital-frontend`, arquivo de configuração `/comanda-digital-frontend/railway.toml` e Dockerfile dessa pasta. O build da imagem ativa NEXT_STANDALONE=1. O build npm comum mantém next start para Playwright. O processo Node escuta em :: na PORT injetada ou 3100. A sonda GET /login sem cookie deve responder 200 mesmo sem API.
- Configurar APP_ORIGIN=https://loja.example.test no Next e no Spring. No Next definir API_URL=http://api.railway.internal:8180 para REST e PUBLIC_API_URL=https://api.example.test para SSE. Substituir exemplos pelos DNS e porta efetivos. Usar origens sem caminho, credenciais ou barra final. HTTP apenas no trecho privado BFF → API dentro da [rede do Railway](https://docs.railway.com/networking/private-networking). O navegador usa HTTPS para ambos os serviços. Nunca injetar JWT_SECRET, ADMIN, credenciais de banco ou de backup no Next.
- API com raiz /comanda-digital-backend e porta interna correspondente a API_URL. Cron com raiz do repositório e configuração própria. O banco não precisa de domínio público.
- Na raiz, executar `node scripts/probe-web.mjs` com Docker. Usa base e API descartáveis, porta 3232 interna com publicação em loopback, login real pelo BFF e emissão de ticket. O teste não abre uma conexão com o endereço público de exemplo. A entrega dos frames e o TLS de borda continuam em S02 e S07.

### Backup operacional

O [serviço de backup Railway + R2](ops/backup/README.md) está preparado para uma execução por hora, 24/7, sem detector de atividade. Ainda sem deploy. Para testar localmente o ciclo de cifragem, armazenamento S3 simulado, recuperação e restauração em PG17 isolado, execute `node scripts/dr.mjs --local-s3`. O ensaio não exige credenciais de nuvem.

Use um diretório pai privado em volume cifrado e um arquivo pgpass fora do repositório, com permissão 0600 ou ACL exclusiva do operador. Mantenha uma cópia cifrada fora do volume, com manifesto protegido separadamente e chave sob custódia independente. O hash verifica integridade apenas se o manifesto for confiável. Use rede privada com transporte protegido. Não cole senhas na linha de comando.

Exemplo para clientes no contêiner postgres:17-alpine, em rede Docker isolada já existente. Substitua os identificadores e caminhos. O diretório final do backup deve ser novo. Provisionar o destino em outra instância com template0, locale e encoding compatíveis, papéis e concessões preparados, sem tráfego de aplicação.

```powershell
$common = @{ User='comanda'; Database='comanda'; Directory='/seguro/copia-001'; Network='rede-privada' }
./scripts/backup-banco.ps1 @common -Server origem -EnvironmentName loja -PassFile /seguro/origem.pgpass -Build (git rev-parse HEAD)
./scripts/restaurar-banco.ps1 @common -Server destino -EnvironmentName recuperacao -PassFile /seguro/destino.pgpass
```

Use -Native com binários PostgreSQL 17 no PATH para dispensar Docker. Com -Managed no restore, pg_restore omite proprietário e privilégios. Confira acesso com o papel real e reaplique concessões. A origem deve estar sem pg_stat_statements. Para compartilhar a visão com uma transação de conferência, exporte pg_export_snapshot() em REPEATABLE READ e passe -Snapshot e -SnapshotUtc mantendo a sessão aberta até o término do dump. Sem exportação, o manifesto registra o início da chamada como limite conservador.

Siga o §7 da especificação. Pare escritas, preserve a origem, valide o restore isoladamente, **troque JWT_SECRET** antes de liberar o tráfego e exija novo login. Concilie cobranças posteriores à captura com comprovantes e autorização do gestor. Não refaça uma cobrança com base apenas na ausência de reserva restaurada.

## Relatórios do [CD-009](docs/slices/CD-009.md)

Entre como proprietário ou gerente e abra **Gestão → Relatórios**. Hoje usa o fuso e o corte da unidade. Selecione Dia, Semana, Mês ou Ano e use Atualizar para consultar novamente. As vendas seguem o fechamento, os recebimentos seguem cada parcela e os turnos mostram toda a conferência pela abertura. Nas abas Comandas e Turnos, abra o detalhe para imprimir em A4 ou bobina de 80 mm.

A V8 mantém o histórico sem recalcular datas desconhecidas. Pare a réplica durante a migração e publique a API e o BFF correspondentes. O aviso de cobertura identifica os grupos excluídos. Consulte as [medições e limites da validação local](docs/slices/CD-009-medicoes.md). A CI CD-009 executa as verificações usuais. O ensaio de volume é separado e usa PostgreSQL descartável. Na base de 100.200 comandas, medimos a soma dos tempos de execução do EXPLAIN, sem latência HTTP. O ranking anual de 100 produtos passou de 6.024,062 para 4.853,234 ms (19,4% de redução). A consulta da página passou de 145.900 para 2.425 blocos temporários lidos. Com OFFSET 50.000, o ranking terminou em duas consultas. O tempo caiu de 4.143,395 para 2.313,909 ms com tamanho 1 e de 4.017,002 para 2.841,610 ms com tamanho 100.

O clean verify levou 4 min 40 s. Dos 168 testes Java, 167 passaram nessa etapa e o ReportingLoadTest passou na execução separada. Lint, checagem de tipos, 123 testes Vitest em 15 arquivos, build do Next.js e uma jornada Playwright no Chromium (3,6 minutos) passaram. A impressão física e a janela de bloqueio da migração em escala real seguem em aberto.

## Transferências e cancelamentos do [CD-008](docs/slices/CD-008.md)

Em **Salão → Comanda → Transferir mesa**, escolha uma mesa livre e confirme os dois rótulos. A origem fica livre ao confirmar a transação. A busca, a seleção e a sacola acompanham a comanda. Revise o rascunho antes de enviá-lo com a nova versão.

Use **Cancelar item** para solicitar uma quantidade e informar o motivo. A cozinha ou a lista de Prontos pausa toda a linha. O recebimento fica suspenso e o valor solicitado permanece na pré-conta. Em **Gestão → Cancelamentos**, gerente ou proprietário pode aprovar ou justificar a rejeição. A aprovação reduz apenas a quantidade válida. A rejeição retoma a produção no mesmo estágio. Para itens entregues, **Cancelar entregue por exceção** tem efeito imediato e exige gestão. Uma parcela confirmada impede qualquer cancelamento.

Se faltar a resposta, use **Verificar transferência**, **Verificar solicitação** ou **Verificar decisão** na mesma aba. A aplicação consulta o resultado repetindo a intenção original. Sair da conta apaga as intenções e os rascunhos locais. Após alteração, confira e reimprima a pré-conta.

**Atualização.** A V7 acrescenta duas tabelas, sem alterar V1–V6 ou recalcular vendas antigas. Publique API e BFF compatíveis juntos. Após a primeira solicitação, o binário anterior não conhece pausas nem quantidades canceladas e pode cobrar além do consumo válido. Valide a restauração do backup antes da atualização.

### Verificação local após a revisão em 30/12/2026

| Verificação | Resultado |
| --- | --- |
| Maven Wrapper · clean verify | 157 testes aprovados em 2 min 11 s, sem falhas, erros ou ignorados. JDK 25.0.4 com release 21 e PostgreSQL 17 via Testcontainers |
| npm run lint e npm run typecheck | Código 0 em ambos, sem diagnósticos |
| npm test | Vitest com 110 testes em 14 arquivos, todos aprovados em 19,99 s |
| npm run build | Next.js 16.5.3, compilação em 1,551 s, verificação de tipos em 3,9 s |
| .\testar-e2e.ps1 | Uma jornada Playwright aprovada em 2,8 min, Compose descartável removido |

O Chromium verificou as permissões em seis perfis e a jornada com garçom, cozinha, caixa e gerente em contextos separados. Exercitou a troca 01 → 12, a manutenção da busca e da sacola, a pausa de três unidades, a rejeição e uma nova solicitação aprovada. O caixa passou de R$ 18,00 para R$ 12,00. O painel foi conferido em 360, 820 e 1280 px. A cópia em mídia print e PDF de 80 mm e A4 inclui as quantidades e a decisão, sem o motivo interno. A suíte também cobre 15 s sem leitura periódica em conexão saudável e dois ciclos de contingência.

**Regressões da revisão.** O BFF mantém o HTTP 409 TABLE_IN_USE quando o destino já está ocupado. A estação pode encerrar a intenção e pedir outra mesa. O caixa identifica comandas encerradas sem consumo mesmo quando o percentual de serviço é nulo. A confirmação de turno revalida a leitura de forma síncrona e o detalhe no painel omite o atalho para a própria página.

Os testes exercitam cancelamento parcial e total de pizza com adicional, preservação do preço original e ambas as ordens de disputa entre transferência e envio. A decisão que vence o pagamento invalida a parcela enquanto o fechamento aguarda o turno. A auditoria separa os motivos das alterações e os testes procuram valores sentinela nos logs. KDS e Prontos são inspecionados recursivamente. A barreira SSE cobre rejeição, aprovação e transferência sem aviso de cozinha quando todas as quantidades válidas são zero.

### Custo e concorrência

[Planos e medições do PostgreSQL 17](docs/slices/CD-008-medicoes.md) em base sintética com 1.100 itens, 1.000 zerados e 100 pendentes. Cada coluna mostra p95 de 20 GETs locais por MockMvc e tamanho do JSON. Os três endpoints usaram três consultas por leitura nos dois tamanhos, incluindo uma de autenticação.

| Visão | 1 registro | 100 registros |
| --- | --- | --- |
| Cozinha | 30,18 ms · 559 B | 41,11 ms · 51.051 B |
| Pendentes | 22,84 ms · 754 B | 30,51 ms · 70.551 B |
| Histórico | 23,38 ms · 814 B | 31,67 ms · 76.452 B |

O detalhe passou de quatro para seis consultas de negócio com os dois históricos. Com autenticação foram sete, inclusive com 100 parcelas. O relatório de turno manteve cinco. O painel pagina antes de buscar a composição por IDs distintos. A contagem da fila ainda examinou 1.100 candidatos e consultou o índice cancellation_by_item 1.100 vezes dentro da mesma instrução (4,689 ms). Os planos de seleção de IDs usaram varredura sequencial com ordenação em Pendentes (0,283 ms) e leitura reversa de cancellation_history no Histórico (0,145 ms). Medir a distribuição real de itens zerados antes de decidir por um saldo materializado, que exigiria manter outro estado a cada aprovação.

Em AdjustmentTest, as barreiras de mesa observadas por pg_blocking_pids levaram 50–317 ms para formar fila e 17–172 ms da liberação até a conclusão. As barreiras de item levaram 35–45 ms e 17–36 ms. A suíte cobre transferências opostas, mudança de origem durante aquisição, abertura, desativação, renomeação, pizza, conta, pagamento, decisão concorrente, entrega e preparo. A espera é induzida em teste. Esses números não estimam a latência de uma loja.

**Limites da evidência.** As verificações locais cobrem cenários dos critérios 01–14. Os planos isolam trechos de seleção e contagem. A amostra não mede carga sustentada, memória de históricos extensos ou todas as combinações possíveis de concorrência. Impressoras físicas, prévia nativa e paginação de documentos longos aguardam homologação. O workflow CD-008 repetia as verificações no GitHub Actions a cada push e pull request.

## Caixa e recebimentos do [CD-007](docs/slices/CD-007.md)

Em **Caixa**, abra um turno com fundo explícito, inclusive zero. Consulte o consumo e imprima a pré-conta mesmo sem turno. Na primeira parcela escolha o serviço e informe meio e valor. O percentual e a escolha ficam congelados. Cada parcela usa uma chave própria. Em dinheiro, devolva o troco exibido. Para dividir o saldo, informe o número de pessoas. A divisão é apenas uma simulação.

O proprietário habilita o recebimento pelo garçom em **Gestão → Configurações**. No salão use **Comanda → Receber**. Uma parcial deixa a mesa fechando. Para quitar com preparo pendente, somente gerente ou proprietário podem justificar a exceção. O balcão aceita pagamento antes do preparo. Em perda de resposta use **Verificar pagamento**, **Verificar abertura**, **Verificar movimento** ou **Verificar fechamento** na mesma aba. Se a permissão mudou, peça conferência antes de repetir uma cobrança.

Em **Conferir e fechar**, preencha os quatro meios, incluindo zeros. Dinheiro esperado soma fundo, aplicado em dinheiro e suprimentos e desconta sangrias. O troco já foi descontado. Uma mudança exige revisar novamente os lançamentos. Acesse **Última conferência** para reimprimir. Na bobina selecione papel de 80 mm no sistema e confira margens e cabeçalhos.

**Migração.** Pare a réplica e valide uma restauração de backup antes da V6. A verificação de integridade interrompe a migração em caso de divergência. Pagamentos antigos permanecem sem turno nem data operacional e fora da conferência. Preserve os dois CHECKs NOT VALID enquanto houver legado. Após o primeiro recebimento novo, voltar só o binário é incompatível.

### Evidências locais do CD-007 em 29/12/2026

| Verificação | Resultado |
| --- | --- |
| `mvnw.cmd clean verify` | BUILD SUCCESS em 5 min 41 s. 134 testes, 0 falhas, 0 erros e 0 ignorados. JDK 25.0.4 com release 21 e PostgreSQL 17.11 via Testcontainers |
| `npm run lint` | ESLint concluído com código 0, sem diagnósticos |
| `npm run typecheck` | TypeScript concluído com código 0, sem diagnósticos |
| `npm test` | 100 testes aprovados em 14 arquivos Vitest, 75,31 s |
| `npm run build` | Next.js 16.5.3 com Turbopack. Compilação em 6,0 s, geração de 9 páginas estáticas e rotas dinâmicas concluída |
| `.\testar-e2e.ps1` | Playwright em produção local, 1 jornada aprovada em 3,5 min (3,4 min de teste), código 0. Compose descartável removido com o volume |

**Navegador.** A matriz verifica as cinco rotas de turno em seis perfis. Cada perfil autorizado abre e fecha um turno vazio antes da jornada operacional. A jornada cobre 360, 820 e 1280 px, recuperação de pagamento após perda de resposta, parcial pelo garçom, quitação pelo gestor com troco, alteração concorrente por suprimento e preservação dos valores contados. O teste intercepta window.print, conserva uma cópia do documento e usa mídia print e PDF no Chromium para pré-conta e conferência em A4 e 80 mm. Verifica foco, presença do conteúdo e largura. A prévia nativa do sistema e a paginação de documentos extensos não foram inspecionadas manualmente.

**Banco.** AdministrationTest preserva os dados de duas lojas em V4 → V5 → V6, interrompe a migração com quitação inconsistente e repete a partida. RegisterTest reproduz o total de R$ 171,60, troco de R$ 8,40, esperado de R$ 181,60 e falta de R$ 1,60. Exercita quatro meios em dois turnos, revogação, reservas legadas e restrições SQL. OrderingTest cobre a perda de privilégio de exceção e a concorrência com lotes. EventTest verifica a separação dos canais com uma barreira de lote permitido na cozinha.

**Medições locais após o patch de revisão.** RegisterTest.plans usou pg_stat_statements para medir cada GET, incluindo a autenticação. O detalhe da comanda e o relatório de turno fizeram 5 SELECTs cada, tanto sem lançamentos quanto com 100 parcelas e 10.000 movimentos. Os testes exigem contagem constante e teto de 5. As consultas de consumo, pagamentos, contexto e movimentos permanecem separadas.

Após ANALYZE nas duas tabelas, EXPLAIN (ANALYZE, BUFFERS) mostrou varredura sequencial e ordenação em memória para 100 parcelas (79 estimadas, 38 kB, 3 blocos em cache, 0,196 ms). Para 10.000 movimentos foram 9.997 linhas estimadas, varredura sequencial e HashAggregate (24 kB, 154 blocos em cache, 6,099 ms). Os filtros selecionaram grande parte da base sintética. O plano não justifica remover os índices usados em consultas mais seletivas. Reavaliar em uma base com muitos turnos por loja.

As barreiras com pg_blocking_pids mediram o tempo até formar a fila e o intervalo entre liberação e conclusão, em milissegundos. A disputa de abertura levou 80/88, a de preferências 125/56 e as duas ordens de movimento e fechamento 56/40 e 55/72. As três disputas pela comanda, incluindo envio de pizza, levaram 106/80, 130/150 e 259/123. São amostras de espera induzida. Outra prova reteve a primeira comanda enquanto o pagamento da segunda confirmou no mesmo turno.

**Regressões da revisão.** RegisterTest cobre o detalhe pré-V6 sem inclusão no turno, parcial de mesa pendente pelo garçom, rejeição de exceção em parcial e imutabilidade do serviço. A simulação de legado e o isolamento do CHECK de turno usam DDL com rollback restrita ao Testcontainers. Movimentos compensados invalidam a prévia. Falhas forçadas na auditoria e no resultado do fechamento revertem a conferência e liberam a chave. No salão, o 403 definitivo da verificação limpa a intenção e mantém o aviso para conferir antes de cobrar. A sangria abre sem dados do suprimento cancelado. A impressão permite quebra entre parcelas.

**Limites da verificação.** A suíte cobre cenários representativos dos critérios 01–14. Ainda faltam uma matriz exaustiva de falhas e interleavings, comparação completa de memória, bytes e latências com dados de operação, validação da janela de migração e homologação de impressoras físicas. Os resultados desta seção são locais. O workflow CD-007 executa as verificações remotas a cada push e pull request.

Os resultados abaixo dos slices anteriores descrevem as versões da época. As regras de pagamento do CD-007 incorporam a suspensão por pendência do CD-008.

O [CD-006](docs/slices/CD-006.md) acrescenta pizzas configuráveis ao cardápio e ao atendimento. O [CD-005](docs/slices/CD-005.md) conecta salão, cozinha e caixa via SSE em uma réplica. O [CD-004](docs/slices/CD-004.md) permite atender mesas e balcão, preparar pedidos e registrar um pagamento integral manual de demonstração. O [CD-003](docs/slices/CD-003.md) permite configurar uma loja e administrar equipe, mesas e cardápio simples. Preserva a administração global de unidades do [CD-002](docs/slices/CD-002.md) e a autenticação do [CD-001](docs/slices/CD-001.md). A aplicação local usa Docker Desktop com Compose v2, PowerShell e Node.js 24 com npm. As portas 3100 e 8180 devem estar livres. PostgreSQL 17 fica na rede interna do Compose.

## Pizzas no CD-006

Em **Gestão → Cardápio**, cadastre uma pizza e abra **Configurar pizza**. Inclua o tamanho Grande com pelo menos dois sabores. Cadastre Calabresa por R$ 50,00 e Portuguesa por R$ 60,00, borda Catupiry por R$ 8,00 e Bacon por R$ 4,00. A grade exibe até três tamanhos por página. Campo vazio indica indisponibilidade. Uma opção com valor zero é grátis.

Em **Salão**, abra a mesa 01 e adicione dois cafés de R$ 6,00. Monte a pizza com os dois sabores, a borda e o adicional e informe quantidade 2. Com **Maior preço**, confira R$ 72,00 por pizza, R$ 144,00 na linha e R$ 156,00 no caixa. O KDS recebe um cartão por linha. A troca para **Preço médio** afeta novos envios, que passam a custar R$ 67,00 por pizza. Em perda de resposta, use **Verificar envio** para reapresentar a intenção salva com a mesma chave.

Aplique a V5 com a réplica parada. A ampliação de colunas e o preenchimento de linhas antigas exigem uma janela de manutenção. Dimensione duração, espaço e locks em cópia da base real antes de implantar. A regra e o preço são conferidos novamente no servidor. Não há integração fiscal, turno, impressão ou pagamentos parciais nesta entrega.

### Evidências locais do CD-006 em 29/12/2026

208 casos aprovados no total, contando a jornada Playwright uma vez. Os resultados das demais seções registram execuções históricas dos slices anteriores.

| Verificação | Resultado |
| --- | --- |
| `mvnw.cmd clean verify` | BUILD SUCCESS em 5 min 53 s. 116 testes, 0 falhas, 0 erros e 0 ignorados. JDK 25.0.4 com release 21 e PostgreSQL 17.11 via Testcontainers |
| `npm run build` | Next.js 16.5.3, compilação de produção e geração de 9/9 páginas estáticas |
| `npm run lint` e `npm run typecheck` | Ambos concluídos com código 0 |
| `npm test` | 91 testes aprovados em 12 arquivos Vitest, 47,56 s |
| `.\testar-e2e.ps1` | 1 jornada Playwright aprovada em 3,4 min com WAITER, KITCHEN e CASHIER simultâneos. Gestão em 360 e 1280 px, montador e KDS em 360, 820 e 1280 px |

**Medições da execução de referência de PizzaTest.dense** com pg_stat_statements, incluindo a autenticação e as leituras fixas do fluxo. Os bytes são do JSON de resposta da configuração e do corpo de entrada do envio. Os tempos de MockMvc incluem processamento da aplicação local. São amostras individuais com outras suítes em execução.

| Operação | Volume | SELECTs | Tempo em µs | Bytes |
| --- | ---: | ---: | ---: | ---: |
| Configuração | 1 pizza | 5 | 51.766 | 41.936 |
| Configuração | 50 pizzas | 5 | 845.270 | 2.094.587 |
| Envio | 1 linha | 14 | 104.244 | 1.486 |
| Envio | 50 linhas | 14 | 1.289.238 | 73.173 |

Cada pizza da amostra tem 4 tamanhos, 100 sabores e 21 opções, com 24.200 células ativas nas 50 grades. Cada linha enviada incluiu 4 sabores, borda, 20 adicionais e 250 caracteres de observação. A gestão leu 1 e 100 sabores em 5 SELECTs por requisição. O heap total em uso na JVM após serialização foi de 77.086.216 e 128.396.856 bytes nas leituras de 1 e 50 pizzas. Essas medidas incluem outras alocações da JVM. A contagem constante de consultas ainda deixa custo de tráfego proporcional à grade e de escrita proporcional aos componentes.

No EXPLAIN ANALYZE com BUFFERS, a página de 100 sabores usou Index Only Scan em pizza_flavor_page, 23 blocos em cache e 0,139 ms. As 400 células ativas usaram Bitmap Index Scan em active_flavor_prices, 9 blocos em cache no plano e 0,239 ms. Os índices aceleram leituras por produto e acrescentam manutenção em cada edição. Nas duas disputas pela regra de preço, a barreira observou a fila por pg_blocking_pids após 126 e 62 ms. Os comandos terminaram 122 e 52 ms depois da liberação, respectivamente. Esses tempos incluem o agendamento das tarefas e não isolam o tempo exato de retenção do lock.

**Cobertura e limites.** AdministrationTest migra duas unidades, quatro estados de comanda, 24 itens nos quatro estágios, pagamentos, auditorias e reservas. Compara os checksums V1–V4 e o histórico e repete a migration sem nova execução. PizzaTest testa separadamente a reapresentação de reservas geradas com os records do contrato anterior, rejeições por composição, grade parcial, consistência de snapshots, falhas após filhos e na gravação da resposta, além de corridas observáveis. Java e Vitest consomem os mesmos oito vetores em [pizza.csv](comanda-digital-backend/src/test/resources/pizza.csv). Os testes são amostrais. As disputas cobrem os dois vencedores para categoria, produto, tamanho, sabor, opção, preço, criação e remoção de célula e máximo de sabores. A V5 levou 690 ms na base pequena de migração. O dimensionamento da janela de DDL em escala de produção permanece em aberto.

**Ressalvas da revisão.** PizzaTest verifica que erros de formato precedem a busca do produto e a verificação da versão. Uma linha SIMPLE com configuração de pizza inválida recebe 400 antes da consulta de tamanhos. A corrida de criação usa uma célula inédita no segundo tamanho. Se a venda chega primeiro, o lote falha por indisponibilidade e a chave pode ser reutilizada após a criação. Na disputa de três transações, o primeiro envio congela o maior preço e a alteração de regra invalida a expectativa da segunda comanda. A reconfirmação pelo preço médio preserva os totais de R$ 156,00 e R$ 146,00 nas respectivas comandas. O Vitest de PizzaManagement verifica quatro tamanhos em duas páginas, bloqueio da paginação durante edição pendente, revisão após salvar, limpeza explícita, foco no preço inválido, ausência de alerta vazio e preservação dos dados em conflito.

| Critérios | Evidências e alcance |
| --- | --- |
| 01–02 | AdministrationTest.migrationAndConstraints, PizzaTest.legacyReplay, shapeAndGradeIntegrity e everySnapshotIsFrozen. A integridade relacional não substitui a conferência de completude da composição no serviço |
| 03–04 | PizzaTest.partialAndIsolation, StoreTest, store.test.ts, pizza.test.ts e a matriz HTTP de store.ts. Ausência de preço difere de uma opção gratuita |
| 05–06 | PizzaPricingTest e pizza.test.ts verificam média e limites em centavos. BatchesTest cobre o teto da comanda. PizzaTest envia lotes mistos e a carga máxima de componentes por pizza |
| 07–09 | PizzaTest, OrderingTest e EventTest usam barreiras de banco, reservas, rollback e replay. A validação do SSE reutiliza as provas de eventos do CD-005 |
| 10–12 | PizzaTest.mixedAndFrozen, operations.test.ts, workstation.test.tsx e a jornada Playwright com três contextos. Os perfis operacionais conferem a mesa de R$ 156,00 e o balcão quitado antes do preparo |
| 13 | PizzaTest.dense, OrderingTest.plans e StoreTest com PostgreSQL 17, pg_stat_statements e EXPLAIN (ANALYZE, BUFFERS). Cada largura de tela e cada passo da jornada integram o mesmo caso Playwright |

## Primeiro acesso

Na raiz, copie o modelo uma vez e preencha o arquivo local antes da partida.

```powershell
Copy-Item .env.example .env
notepad .env
.\iniciar.ps1
```

Use valores independentes e aleatórios para `DB_PASSWORD` e `JWT_SECRET`. Para gerar cada um, execute `node -p "require('node:crypto').randomBytes(32).toString('hex')"` em um terminal privado. Preencha `ADMIN_EMAIL` e `ADMIN_PASSWORD` no primeiro início. Use senha temporária com pelo menos oito caracteres e no máximo 72 bytes UTF-8. No .env, use aspas simples para preservar caracteres como $ e #. Não compartilhe o arquivo nem a saída de docker compose config.

No computador, acesse [Entrar](http://localhost:3100/login). No celular conectado ao mesmo Wi-Fi, abra o endereço que o script imprime em **Celular no mesmo Wi-Fi**. O script seleciona o primeiro IPv4 privado de uma interface Wi-Fi ativa com gateway IPv4. Se o IP mudar, reinicie o script. O endereço Network do Next pode indicar uma VPN. Cada endereço tem seu próprio cookie de sessão.

Use apenas uma rede confiável e credenciais de teste. O servidor de desenvolvimento usa HTTP sem criptografia. O script não altera o firewall. A origem adicional vale apenas em desenvolvimento. Pelo IP do Wi-Fi, o canal de eventos fica indisponível porque a API local usa loopback. Para testar operações que exigem contexto seguro, como a geração de UUID no salão, use localhost ou HTTPS.

Troque a senha, faça novo login e confira o perfil. A saída encerra todas as sessões da conta. Se a API estiver fora do ar, o BFF apaga o cookie e avisa que a revogação não foi confirmada.

Depois da troca obrigatória, o ADMIN entra em `/admin`. Em **Gerenciar unidades**, cadastre a unidade com fuso regional e o primeiro proprietário. Entregue a senha temporária ao titular fora do sistema. Não há envio automático. Desativar a unidade invalida todas as sessões da equipe. Reativar exige novo login e preserva contas individualmente inativas.

O proprietário troca a senha e entra novamente em `/gestao`. Em **Configurações da loja**, ajuste preferências e horário de corte. Em **Equipe**, cadastre a gerência e a equipe operacional. O gerente pode consultar configurações e administrar apenas garçons, operadores de caixa e cozinha. Os dois perfis podem cadastrar mesas e criar uma categoria ativa antes de incluir um produto em **Cardápio**. Use preço em reais, por exemplo 12,50. O garçom entra em `/salao`, a cozinha em `/cozinha` e o caixa em `/caixa`. `/inicio` redireciona conforme o perfil. Proprietário e gerente acessam as três áreas pela gestão.

O Flyway aplica as migrations até a V8 na partida. A V7 preserva as linhas enviadas e cria os históricos de transferência e cancelamento. A V6 cria os turnos e preserva a quitação anterior. A V5 adiciona o catálogo de pizzas e preserva os itens anteriores como SIMPLE. A V4 adiciona comandas, lotes, itens, pagamentos e reservas de idempotência sem criar consumo retroativo. Em bases V1 o nome cadastral é preservado, o de exibição recebe o nome sem espaços nas pontas e o slug recebe `unit-<uuid>`. O fuso inicial é `America/Sao_Paulo`. Os horários de criação e edição refletem a migração, pois os originais são desconhecidos. Confira os fusos antes da operação. A V3 inicia a revisão de cadastro das contas em zero e preserva os dados da V2, inclusive a versão de autenticação. Não há criação retroativa de proprietários ou eventos.

Depois do provisionamento, remova os valores ADMIN do arquivo e recrie o serviço pelo script. O ADMIN existente é preservado. A mudança de DB_PASSWORD no arquivo não altera a senha de um volume existente. A rotação de JWT_SECRET invalida tokens anteriores.

```powershell
.\iniciar.ps1 -SomenteBackend
Invoke-WebRequest http://localhost:8180/health
docker compose down
```

Para encerrar o Next.js use Ctrl+C. O comando down acima mantém os dados. O script completo executa `npm ci` quando falta `node_modules`. Para atualizar dependências após mudanças no lockfile ou recuperar uma instalação incompleta, use `.\iniciar.ps1 -Reinstalar`. O script define API_URL e APP_ORIGIN durante a execução do Next e restaura os valores anteriores ao sair. Para rodar o frontend em separado, copie o modelo do frontend para .env.local no mesmo diretório. Em produção configure APP_ORIGIN com a origem HTTPS exata da aplicação, sem barra final, no Spring e no Next. No servidor Next configure API_URL para REST e PUBLIC_API_URL para a origem pública HTTPS do Spring. No desenvolvimento local o fallback para API_URL exige ambas as origens em loopback. A validação independe de NODE_ENV. O cookie Secure é obrigatório nesse modo.

## Tempo real do CD-005

Use uma réplica. O BFF troca o cookie HttpOnly por um ticket opaco, consumido uma única vez no Spring. O registro guarda SHA-256 e permissões, sem JWT. A validade termina em 30 s ou na expiração da sessão, o que ocorrer primeiro. Não registre a query de assinatura, o corpo de emissão nem cabeçalhos de autenticação em proxy, APM, HAR ou traces.

A publicação ocorre após commit. Os avisos contêm referências e invalidam projeções. Reabrir o canal recupera o estado via REST, sem repetir avisos ou toques perdidos. A expiração individual e a revogação encerram o canal. Na ausência de rede não há confirmação local de envio nem de pagamento. O Caixa bloqueia a confirmação assim que recebe uma invalidação e exige nova conferência se os dados mudarem.

Os limites Spring `events.tickets.account/tenant/total` são 8, 256 e 4096. Para `events.streams.account/tenant/total` são 6, 64 e 256. A saída usa `events.frames=16`, `events.bytes=8192` e `events.writers=32`. O teto bruto das filas é 32 MiB, fora buffers, objetos e sockets. O WriteListener aguarda disponibilidade do transporte sem ocupar escritor. O prazo de cinco segundos começa quando a saída perde disponibilidade. O timeout global do REST permanece inalterado.

### Verificação local em 29/12/2026

| Comando | Resultado |
| --- | --- |
| `mvnw.cmd clean verify` | BUILD SUCCESS, 86 testes, zero falhas, erros ou ignorados. JDK 25.0.4 com release 21, Tomcat real e PostgreSQL 17.11 em Testcontainers |
| `npm run lint` | Saída 0, sem avisos ou erros |
| `npm run typecheck` | Saída 0, sem erros |
| `npm test` | 75 testes aprovados em 10 arquivos |
| `npm run build` | Next.js 16.5.3, build de produção aprovado |
| `.\testar-e2e.ps1` | 1 jornada aprovada (3.0m) em Chromium com next start, Compose descartável e API Java 21. Regressões em 360, 820 e 1280 px |

**Evidências.** EventTest, EventRegistryTest e OrderingTest cobrem emissão, disputa de ticket, escopo por loja e perfil, consumo de lotes mistos, barreira de commit, rollback, replay, expiração e revogação. O teste lockedAdmission cobre as duas ordens de revogação e admissão para logout, senha, equipe e unidade. A edição isolada do nome preserva a assinatura e a alteração de e-mail a encerra. Falha de abertura antes de comprometer a resposta libera a reserva e retorna 503. A saturação por unidade e processo usa limites reduzidos no teste do registro. A prova TCP enviou 19 quadros de carga até observar contrapressão e mediu 5012 ms até a remoção. Houve zero escritores ocupados na amostra de espera, entrega a um cliente rápido, fila esvaziada e fim da leitura no socket bruto. Heap usado na JVM de testes naquele instante, 77743416 bytes. A primeira disputa observada sobre a conta levou 144 ms até a fila de locks e 28 ms após a liberação.

Em Vitest, events.test.tsx e bff.test.ts cobrem relógio, coalescência, bloqueio em T=0, backoff, heartbeat, aba oculta, áudio, origem e Retry-After. As falhas em 0, 1 e 3 s geram apenas a reconciliação inicial e a primeira consulta de contingência em 5 s. Em Playwright, session.spec.ts e ordering.ts exercitam WAITER, KITCHEN e CASHIER simultâneos. A jornada confere a mesa de R$ 30, o badge de prontos, a confirmação obsoleta, o rascunho durante edição remota, um pulso no lote misto e nenhum retroativo. O teste exige zero GET periódicos em 15 s conectado, corta só o stream, observa dois ciclos de 5 s, restaura o canal com outra URL de assinatura, reinicia a API e confere o balcão pago na fila. A negativa após desativação deve aparecer em até 2 s. A conta do KDS fica 35 s sem novas tentativas após a negativa.

### Custo medido

| Operação | Tamanho | Leituras SQL | Tempo local (ms) | Bytes JSON |
| --- | ---: | ---: | ---: | ---: |
| /orders | 1 | 3 | 62,276 | 270 |
| /orders | 100 | 3 | 65,603 | 22151 |
| /kitchen/items | 1 | 3 | 87,381 | 460 |
| /kitchen/items | 100 | 3 | 96,541 | 41151 |
| /kitchen/items?destination=BAR | 1 | 3 | 76,259 | 460 |
| /kitchen/items?destination=BAR | 100 | 3 | 88,965 | 41151 |
| batch | 1 | 8 | 151,018 | — |
| batch | 50 | 8 | 250,784 | — |

Com uma e seis assinaturas da cozinha, o envio de duas linhas fez 8 e 8 leituras. Do início do comando até a leitura dos avisos foram 282,855 e 118,897 ms respectivamente. O registro distribui em O(conexões da unidade) sem consulta por destinatário. Nos planos EXPLAIN ANALYZE da fila sobre 10 mil itens, o tempo foi 24,974 ms sem filtro e 21,550 ms com BAR. A contagem exata e os joins podem crescer com o histórico.

A releitura completa do Caixa custa uma página por grupo de 100 ativos, com pelo menos uma requisição. Para 100 ativos, a resposta de 22151 bytes equivale a 265812 bytes por minuto em contingência estável, sem headers, compressão, detalhe ou tentativas adicionais. É uma projeção a partir da amostra. Paginação por offset não fornece snapshot entre páginas.

A CI [CD-005](https://github.com/kaiqueGeraldo/comanda-digital/actions/workflows/ci.yml) repete as verificações em ubuntu-latest com Java 21 e Node.js 24. Antes do piloto, seguir o [checklist do CD-005](docs/slices/CD-005.md). Permanecem pendentes a validação da borda do Railway, RSS e heap sob carga de produção, queda silenciosa em rede móvel e a homologação em dispositivos reais. As amostras locais não definem SLA.

## Atendimento de demonstração do CD-004

Em gestão, cadastre a mesa 01, uma categoria ativa, Café a R$ 6,00 destinado ao Bar e Sanduíche a R$ 18,00 destinado à Cozinha. Use perfis de navegador separados para testar sessões distintas.

1. No salão, confirme a abertura da mesa 01. Adicione dois cafés e um sanduíche, confira o total estimado e confirme o envio. A conta aberta com consumo aceita novos lotes até a solicitação da conta. Para desistir de uma abertura vazia, use **Encerrar sem consumo** e informe o motivo.
2. No caixa, confira o subtotal de R$ 30,00. O caixa comum aguarda a produção. Na cozinha, inicie e marque como prontas as duas linhas. A fila é relida ao conectar e receber mudanças. Use **Ativar som** para ouvir um pulso por lote compatível. O destaque **Novo** dura dez segundos. Em contingência a aba visível consulta a cada cinco segundos. **Atualizar** força a leitura.
3. Confirme o recebimento integral no caixa e confira o comprovante. A mesa fica livre. Registre as entregas em **Prontos** pelo número da comanda. Só gerente e proprietário podem liberar uma mesa com preparo pendente mediante confirmação e motivo.
4. Repita no balcão com a senha B12. Quite antes de preparar e confira a permanência na fila. A senha pode se repetir. Use o número de nove dígitos para distinguir os atendimentos.

Para repetir a demonstração com o CD-007, abra o turno antes de receber e escolha **Sem serviço** para conservar os valores do exemplo.

**Recuperação na mesma aba.** Após uma falha de rede, use **Verificar envio** ou **Verificar pagamento** na tela de origem. O cliente conserva a intenção original e impede outro comando nessa tela até a resolução. Não duplique o lançamento em outra aba. Rascunhos ficam separados por conta, unidade e comanda. A recarga consulta os produtos disponíveis em lote. Preços alterados exigem reconfirmação e itens indisponíveis precisam ser removidos ou substituídos. Uma disputa de revisão preserva o rascunho para novo envio explícito. Sair limpa os dados locais da aba. Fechar a aba ou perder o armazenamento pode impedir a recuperação da chave. A operação depende de conexão.

### Evidências de aceite do CD-004

| Critério | Onde conferir |
| --- | --- |
| 01 | AdministrationTest.migrationAndConstraints e OrderingTest.databaseInvariants cobrem V3 populada, V4, integridade composta e proteção do histórico. A jornada reinicia a API com Hibernate em validate |
| 02–03 | OrderingTest.permissionsAndIsolation, strictAndSnapshots, counterAndPaymentContract, operations.test.ts e a matriz de 15 pares por perfil em tests/e2e/ordering.ts |
| 04–05 | tableLifecycle, emptyAndOverride, serialization, catalogRaces, canonicalReplayAndLimit, strictAndSnapshots, BatchesTest e ProductionTest |
| 06–07 | concurrentReplayAndConflicts, oppositeRacesAndRevokedReplay, serialization e tableLifecycle verificam disputas com pg_blocking_pids, revisão, replay e autoria |
| 08–10 | tableLifecycle, counterAndPaymentContract, emptyAndOverride, contentionAndProgress, oppositeRacesAndRevokedReplay e PaymentPolicyTest cobrem mesa, balcão e concorrência com pagamento |
| 11 | rollbackAndRetry injeta falhas após lote, exceção, pagamento, fechamento e ao salvar a resposta. databaseInvariants testa escritas SQL diretas |
| 12 | live.test.tsx, workstation.test.tsx, operations.test.ts e Playwright verificam polling, isolamento, revisão do carrinho, 403 inicial, foco, alteração de preço e perda de resposta após commit |
| 13 | OrderingTest.plans usa PostgreSQL 17 com pg_stat_statements e EXPLAIN ANALYZE. StoreFixture.queue coordena transações independentes e observa bloqueios no banco |

### Resultados locais do CD-004 em 28/12/2026

JDK 21.0.13.1, Spring Boot 4.0.10, PostgreSQL 17.11 em Testcontainers, Node.js 24, Next.js 16.5.3 e Chromium. O workflow CD-004 executa as verificações no GitHub Actions em push e pull request.

| Comando | Resultado |
| --- | --- |
| `mvnw.cmd clean verify` | BUILD SUCCESS em 5 min 51 s. 56 testes, 0 falhas, 0 erros, 0 ignorados. Inclui 16 integrações de OrderingTest |
| `npm run lint` | Saída 0 |
| `npm run typecheck` | Saída 0 |
| `npm test` | 58/58 em 9 arquivos Vitest, 51,50 s |
| `npm run build` | Saída 0. 9/9 páginas estáticas geradas, rotas operacionais dinâmicas e proxy compilado |
| `.\testar-e2e.ps1` | 1/1 no Chromium. Caso em 34,2 s, suíte em 43,7 s. Reinício confirmado e volume temporário removido |

As primeiras execuções revelaram duas expectativas antigas sobre a versão do schema e um timeout de renderização no novo teste de rascunho. A regressão agora valida a etapa V3 populada antes da V4. O Vitest usa até três workers e o teste aguarda a renderização por até quatro segundos. A jornada ampliada tem limite de cinco minutos.

### Custo das operações

Medição local da primeira entrega do CD-004. Os valores variam entre execuções. A massa de uma unidade tem 10.000 comandas, 9.900 fechadas, 10.000 lotes e 10.000 itens, dos quais 100 pendentes e 9.900 entregues. A consulta de envio acrescenta uma comanda e dois lotes de um produto. Os tempos incluem MockMvc e autenticação, sem o tempo de rede ou do BFF. Os bytes correspondem ao JSON reserializado no teste. As leituras incluem a sessão e excluem INSERT, UPDATE e comandos de controle.

| Operação | Tamanhos | Leituras por requisição | Tempo em ms | Bytes da página |
| --- | --- | --- | --- | --- |
| Caixa ativo | 1 / 100 | 3 / 3 | 22,090 / 20,968 | 270 / 22.151 |
| Fila completa | 1 / 100 | 3 / 3 | 20,154 / 28,641 | 460 / 41.151 |
| Fila do bar | 1 / 100 | 3 / 3 | 22,019 / 28,565 | 460 / 41.151 |
| Envio de lote | 1 / 50 | 8 / 8 | 60,456 / 86,051 | — |

Os planos de `EXPLAIN (ANALYZE, BUFFERS)` do núcleo da fila sem filtro e com BAR duraram 4,003 e 3,020 ms. O PostgreSQL usou o índice parcial production_queue para os 100 itens, hash join com varredura sequencial dos 10.000 lotes, busca por customer_order_pkey e ordenação por envio e item. A projeção medida omite a mesa e parte das colunas do cartão. Os planos completos são impressos por OrderingTest.plans. O índice reduz os itens lidos e aumenta o custo dos avanços. Ainda existe custo proporcional ao histórico de lotes neste plano. Reavaliar com distribuição real antes de adicionar outro índice.

Uma coleção visível faz até 12 consultas HTTP periódicas por minuto em regime estável, além de abertura, retomada e comandos. Na amostra isso representa 36 leituras SQL por minuto para a lista. O detalhe selecionado acrescenta até 12 consultas HTTP por minuto, com duas leituras de negócio e autenticação por requisição. O caixa pagina antes de agregar. A contagem exata pode percorrer O(N) e a ordenação da fila pode custar O(F log F) para F itens. No envio há três leituras de catálogo em conjunto e escrita JDBC em lote com uma linha por item. O subtotal percorre M itens. Na mesa a ordenação dos locks pode custar O(M log M).

Nas 28 disputas instrumentadas por StoreFixture.queue em OrderingTest, o bloqueio deliberado ficou mantido por 16 a 117 ms entre o disparo e a observação dos dois bloqueados. Os dois comandos terminaram entre 7 e 70 ms depois da liberação. Na disputa do caixa com o último avanço de produção os pares foram 55/22 e 63/38 ms. Os intervalos medem a barreira e a conclusão dos comandos, sem isolar o tempo interno de cada lock. O limite local de espera por lock é de 7 s nos comandos operacionais. A prova de balcão completa o pagamento enquanto a cozinha ainda está bloqueada no item. Estes tempos não representam metas em produção.

<details>
<summary>Planos da fila completa e da fila do bar, com UUID da unidade de teste omitido</summary>

~~~text
Limit  (cost=548.86..549.11 rows=100 width=65) (actual time=3.785..3.806 rows=100 loops=1)
  Buffers: shared hit=430
  ->  Sort  (cost=548.86..549.15 rows=116 width=65) (actual time=3.783..3.793 rows=100 loops=1)
        Sort Key: b.sent_at, i.id
        Sort Method: quicksort  Memory: 38kB
        Buffers: shared hit=430
        ->  Nested Loop  (cost=198.05..544.88 rows=116 width=65) (actual time=0.175..3.679 rows=100 loops=1)
              Buffers: shared hit=430
              ->  Hash Join  (cost=197.77..498.04 rows=116 width=85) (actual time=0.150..3.050 rows=100 loops=1)
                    Hash Cond: (b.id = i.batch_id)
                    Buffers: shared hit=130
                    ->  Seq Scan on order_batch b  (cost=0.00..249.11 rows=10000 width=56) (actual time=0.016..1.643 rows=10000 loops=1)
                          Filter: (tenant_id = '<tenant>'::uuid)
                          Rows Removed by Filter: 9
                          Buffers: shared hit=124
                    ->  Hash  (cost=196.32..196.32 rows=116 width=77) (actual time=0.112..0.113 rows=100 loops=1)
                          Buckets: 1024  Batches: 1  Memory Usage: 19kB
                          Buffers: shared hit=6
                          ->  Index Scan using production_queue on order_item i  (cost=0.27..196.32 rows=116 width=77) (actual time=0.024..0.062 rows=100 loops=1)
                                Index Cond: (tenant_id = '<tenant>'::uuid)
                                Buffers: shared hit=6
              ->  Index Scan using customer_order_pkey on customer_order o  (cost=0.29..0.40 rows=1 width=44) (actual time=0.005..0.005 rows=1 loops=100)
                    Index Cond: (id = b.order_id)
                    Filter: (tenant_id = '<tenant>'::uuid)
                    Buffers: shared hit=300
Planning:
  Buffers: shared hit=12
Planning Time: 0.842 ms
Execution Time: 4.003 ms
Limit  (cost=549.15..549.40 rows=100 width=65) (actual time=2.832..2.852 rows=100 loops=1)
  Buffers: shared hit=430
  ->  Sort  (cost=549.15..549.44 rows=116 width=65) (actual time=2.831..2.840 rows=100 loops=1)
        Sort Key: b.sent_at, i.id
        Sort Method: quicksort  Memory: 38kB
        Buffers: shared hit=430
        ->  Nested Loop  (cost=198.34..545.17 rows=116 width=65) (actual time=0.176..2.770 rows=100 loops=1)
              Buffers: shared hit=430
              ->  Hash Join  (cost=198.06..498.33 rows=116 width=85) (actual time=0.155..2.440 rows=100 loops=1)
                    Hash Cond: (b.id = i.batch_id)
                    Buffers: shared hit=130
                    ->  Seq Scan on order_batch b  (cost=0.00..249.11 rows=10000 width=56) (actual time=0.014..1.223 rows=10000 loops=1)
                          Filter: (tenant_id = '<tenant>'::uuid)
                          Rows Removed by Filter: 9
                          Buffers: shared hit=124
                    ->  Hash  (cost=196.61..196.61 rows=116 width=77) (actual time=0.119..0.120 rows=100 loops=1)
                          Buckets: 1024  Batches: 1  Memory Usage: 19kB
                          Buffers: shared hit=6
                          ->  Index Scan using production_queue on order_item i  (cost=0.27..196.61 rows=116 width=77) (actual time=0.046..0.076 rows=100 loops=1)
                                Index Cond: ((tenant_id = '<tenant>'::uuid) AND (destination_snapshot = 'BAR'::text))
                                Buffers: shared hit=6
              ->  Index Scan using customer_order_pkey on customer_order o  (cost=0.29..0.40 rows=1 width=44) (actual time=0.003..0.003 rows=1 loops=100)
                    Index Cond: (id = b.order_id)
                    Filter: (tenant_id = '<tenant>'::uuid)
                    Buffers: shared hit=300
Planning:
  Buffers: shared hit=12
Planning Time: 1.120 ms
Execution Time: 3.020 ms
~~~

</details>

## Verificação

Use JDK 21 em JAVA_HOME e Docker em execução. Use PowerShell 7 na raiz para a jornada isolada. O teste de produção escolhe portas livres para a API e o Next.js. O modo de desenvolvimento ainda requer a porta 3100.

```powershell
Set-Location comanda-digital-backend
.\mvnw.cmd clean verify
Set-Location ..\comanda-digital-frontend
npm ci
npm run lint
npm run typecheck
npm test
npm run build
npx playwright install chromium --only-shell
Set-Location ..
.\testar-e2e.ps1
```

O teste cria um projeto Compose com nome aleatório, reinicia a API, valida uma conta única, executa a jornada contra o Next de produção e remove o volume exclusivo do teste. O workflow em .github/workflows/ci.yml executa as mesmas etapas sem deploy.

Para validar também a partida completa no Windows, execute `.\testar-e2e.ps1 -Desenvolvimento` na raiz com as portas livres e o Chromium do Playwright instalado. Esse modo chama `iniciar.ps1` sem parâmetros e testa o Next em desenvolvimento. Consulte `dev-e2e.log` e `dev-e2e-error.log` se a inicialização falhar. A jornada confere o atributo Secure em produção e sua ausência no HTTP local de desenvolvimento.

| Aceite CD-001 | Evidência reproduzível |
| --- | --- |
| 01–02 | iniciar.ps1, testar-e2e.ps1 e SessionTest. Sem .env nem variáveis externas, a partida deve falhar antes de criar serviços |
| 03, 05, 06 | session.spec.ts em 360 px e SessionTest.lifecycle |
| 04, 07 | SessionTest.lifecycle e isolation, com PostgreSQL real e rota de teste negada |
| 08 | bff.test.ts, incluindo saída sem confirmação |
| 09 | form.test.tsx, PasswordsTest e session.spec.ts |
| 10 | Workflow em push e pull request |

### Cobertura do CD-002

| Aceite | Evidência reproduzível |
| --- | --- |
| 01–03 | AdministrationTest, ApiFixture e SessionTest cobrem Flyway, constraints, identidade, isolamento e recurso restrito aos testes |
| 04–05 | AdministrationTest e session.spec.ts verificam RBAC, troca obrigatória, desativação e revogação permanente |
| 06–09 | AdministrationTest, ErrorsTest, TransitionTest e PasswordsTest verificam corridas, validação, rollback e sigilo |
| 10–11 | bff.test.ts, access.test.ts, editor.test.ts, form.test.tsx e session.spec.ts verificam contratos, navegação e formulários em Chromium a 360 e 1280 px |
| 12 | AdministrationTest.plansAndIsolationOfLocks emite contagens e EXPLAIN ANALYZE. O workflow CD-002 executa a sequência completa |

### Cobertura do CD-003

| Aceite | Evidência reproduzível |
| --- | --- |
| 01 | AdministrationTest.migrationAndConstraints compara dados em V2 e V3. StoreTest verifica constraints e rollback da criação com preço |
| 02–05 | StoreTest cobre os 22 pares, isolamento A↔B, preferências, política de equipe e revogação. PasswordsTest e StorePolicyTest cobrem limites e papéis |
| 06–09 | StoreTest verifica ciclo dos cadastros, 17 ações, concorrência observada por pg_blocking_pids, falhas da auditoria e disputa com comandos de sessão e ADMIN |
| 10–11 | store.test.ts, management.test.tsx, access.test.ts, bff.test.ts e session.spec.ts com store.ts cobrem BFF, proxy, conversão, formulários e jornada com seis perfis nas cinco páginas, em 360 e 1280 px |
| 12 | StoreTest.plansAndProgress usa pg_stat_statements e EXPLAIN ANALYZE. O workflow CD-003 roda em push e pull request |

### Medição histórica do CD-003 em 28/12/2026

**79 testes executados e 79 aprovados** com JDK 21, Node.js 24, Docker Desktop e Chromium. Contagem por caso de teste, sem contar novamente as iterações por papel, rota ou largura.

| Etapa | Resultado |
| --- | --- |
| `mvnw clean verify` | 37/37 em 8 classes, 0 falhas, 0 erros e 0 ignorados |
| `npm run lint` e `npm run typecheck` | Ambos com saída 0 |
| `npm test` | 41/41 em 6 arquivos Vitest |
| `npm run build` | Saída 0, 6/6 páginas estáticas geradas e cinco rotas de gestão dinâmicas |
| `.\testar-e2e.ps1` | 1/1 em 37,9 s, incluindo status HTTP 403 nas cinco páginas e limpeza do ambiente isolado |

A [CI remota](https://github.com/kaiqueGeraldo/comanda-digital/actions/runs/52326611419) aprovou a base `d6c33be`. Os resultados acima são do patch local, com seis novos testes Java e dois do Vitest.

O PostgreSQL 17.11 registrou **3 consultas** por requisição com páginas de 1 e 100 itens nas quatro coleções. A amostra usou 102 contas, 100 mesas, 101 categorias e 10.000 produtos com uma variação cada. As consultas correspondem à sessão, contagem e página. Filtrar produtos por categoria acrescenta uma validação de escopo.

| Consulta de produtos | Plano observado | Tempo de execução |
| --- | --- | ---: |
| Primeiros 100 | Index Scan em product_page e joins indexados | 0,563 ms |
| 100 após OFFSET 9.900 | Hash joins e ordenação de 10.000 linhas | 34,174 ms |
| Contagem | Hash joins e agregação | 10,048 ms |

A primeira página aproveita o índice em unidade, nome e ID. Contagem exata pode custar O(N) e a ordenação da página profunda O(N log N). Os índices de ordenação aumentam o custo de escrita. Reavaliar paginação por cursor se o uso de páginas profundas crescer.

Nas cinco disputas por revisão, a fila com dois comandos ficou observável após 29 a 52 ms e os dois terminaram entre 21 e 34 ms depois da liberação. Em outra prova, uma edição independente em A e um cadastro em B terminaram em 55 ms no total enquanto uma mesa de A permanecia bloqueada. São amostras locais com bloqueio deliberado, sem garantia de latência em produção.

## Decisões de implementação

O JWT dura **12 horas** por padrão, sem renovação, para cobrir turnos de pizzaria que atravessam a meia-noite. A duração conta a partir do login. Configure `JWT_TTL_HOURS` com um inteiro positivo para novos tokens. Uma validade maior prolonga a exposição de uma sessão esquecida até a revogação ou expiração. `JWT_SECRET` exige pelo menos 32 bytes UTF-8 sem espaços nas pontas.

A consulta por chave primária traz a unidade no mesmo acesso. A busca de login usa e-mail normalizado único. Ambos os caminhos usam índices B-tree, com custo de busca O(log n) e quantidade constante de consultas. O hash BCrypt de custo 11 roda antes da escrita. Tanto a troca quanto a saída exigem conta ativa, versão atual e unidade ativa quando aplicável. A saída altera somente a versão. O PostgreSQL aceita uma única escrita por versão e a sessão perdedora recebe 401. A versão por conta simplifica a revogação e impede sair de um único dispositivo de forma independente.

A escrita administrativa usa JDBC e TransactionTemplate para controlar o lock por unidade, retornar a linha atualizada e traduzir somente as duas violações únicas conhecidas após rollback. A autenticação continua via JPA com Hibernate em validate. O cadastro é atômico com configurações, proprietário e auditoria. Edições e mudanças de situação usam version e 409. Em timeout recarregue a lista antes de decidir se deve repetir. A desativação incrementa auth_version em lote, com custo proporcional às contas atingidas e locks até o commit.

O BFF limita comandos JSON de atendimento a 128 KiB e mantém 16 KiB nos demais comandos, valida campos e encaminha o texto original ao Jackson. A loja usa revisão da raiz, com revisão interna da variação para mudanças de preço. O cadastro de produto e preço é atômico pela API. A ausência de FK inversa permite produto sem preço via escrita SQL direta. A conta inicial depende de uma única réplica. Antes de mudar esse modelo, rever a concorrência do provisionamento.

~~~~~~

## ops/backup/README.md

SHA-256 f9ca19f68641b7ecca50d6c6c2cd7c39949524b2d9677a76a9fe4972184c3d07

~~~~~~
# CD-010 · Backup horário do Comanda

Implementação local da opção 1, sem provisionamento. **Piloto No-Go.** O agendamento é incondicional a cada hora, inclusive de madrugada e sem atividade. A base é compartilhada. Recuperar o dump inteiro reverte todas as lojas.

## Ensaio sem credenciais externas

Na raiz, com Docker Compose, PowerShell 7 e Node 24, executar em sequência.

```powershell
docker build -f ops/backup/Dockerfile -t cd010-backup:local .
docker run --rm --network none --entrypoint python3 -v "${PWD}/ops/backup/railway.toml:/config.toml:ro" -v "${PWD}/ops/backup/test_contract.py:/test.py:ro" cd010-backup:local -I /test.py
./scripts/testar-dr.ps1
node scripts/dr.mjs --local-s3
```

O último comando monta projetos descartáveis com senhas aleatórias, PostgreSQL 17, API, [Moto](https://docs.getmoto.org/) e imagem local do cron. Baixa imagens e pacotes se necessário. O teste injeta um adaptador S3 local e intercepta Healthchecks apenas no processo de teste. A imagem final não contém esses adaptadores. Erros identificados pelos testes negativos são intencionais. Exigir saída final zero e duas conclusões com checks OK.

A prova original preserva o snapshot compartilhado e as medições de DR. A prova adicional usa a mesma massa estabilizada, uma referência anterior às cópias, sem mutação da aplicação entre essas capturas. Simula a escrita perdida após a cópia. Inclui montagem, casos negativos e download antes do cronômetro de restauração. Não usar esses tempos como RPO ou RTO de staging. O SHA de git identifica a base do laboratório, sem incluir alterações locais.

## Configuração futura, somente depois de P03

Usar a raiz do repositório e indicar explicitamente `/ops/backup/railway.toml` no serviço dedicado. O [arquivo de configuração](https://docs.railway.com/config-as-code/reference) seleciona Dockerfile, horário `0 * * * *` em UTC e reinício NEVER. Sem domínio, sem endpoint, mesma rede privada do PG, conexão direta sem pool por transação. Nunca apontar para um proxy TCP público. Confirmar configurações efetivas e dois disparos programados. O [Railway](https://docs.railway.com/cron-jobs) pula execuções sobrepostas. Limite interno de 45 min mais 15 s para encerramento forçado. O lock de sessão coordena apenas clientes da mesma base. Suspender a agenda ao trocar de primário.

| Variáveis do serviço | Origem e validação |
|---|---|
| DATABASE_URL | URL PostgreSQL do leitor dedicado com senha codificada, sem query ou fragmento. Não reutilizar o usuário administrador nem enviar segredos por argumentos |
| BACKUP_DB_HOST, BACKUP_DB_NAME | DNS exato do serviço na forma nome.railway.internal e nome simples da base, cadastrados separadamente da URL |
| BACKUP_CA_BASE64 | CA PEM em Base64 sem quebras. Tanto a sessão quanto os clientes nativos usam verify-full. Certificado sem SAN compatível bloqueia o ensaio |
| BACKUP_ENVIRONMENT, BACKUP_BUILD | staging ou production e SHA Git completo de 40 caracteres hexadecimais minúsculos do candidato aprovado |
| R2_ENDPOINT, R2_BUCKET_NAME | Endpoint S3 HTTPS da conta Cloudflare, bucket exclusivo com nome comanda-digital-backups-staging ou comanda-digital-backups-production |
| R2_ACCESS_KEY_ID, R2_SECRET_ACCESS_KEY, R2_SESSION_TOKEN | Credencial restrita ao bucket. Incluir o token de sessão apenas quando temporário. Garantir renovação antes do vencimento |
| BACKUP_ENCRYPTION_PASSPHRASE | Segredo aleatório forte com pelo menos 32 bytes, uma única linha |
| BACKUP_SIGNING_KEY, BACKUP_VERIFY_KEY | Chave privada Ed25519 de 32 bytes brutos e pública correspondente de 32 bytes, ambas codificadas em Base64. Manter a pública de confiança em custódia externa |
| HEALTHCHECKS_URL | Endereço HTTPS hc-ping.com com UUID exclusivo do ambiente. É segredo. Usar monitor horário com tolerância definida em B01 |

Provisionar leitor sem superusuário, sem escrita, com CONNECT na base, USAGE dos schemas e SELECT integral nas tabelas e sequências necessárias. Incluir histórico Flyway, tabelas de todas as lojas e objetos futuros. Testar concessões, RLS, exportação do snapshot e lock consultivo. O laboratório usa o papel backup_reader com GRANT CONNECT ON DATABASE comanda, USAGE ON SCHEMA public, SELECT ON ALL TABLES IN SCHEMA public e SELECT ON ALL SEQUENCES IN SCHEMA public. Reaplicar para novos objetos. No destino preparar backup_reader NOLOGIN antes da restauração das concessões. O cron recusa inclusive variáveis JWT_SECRET, ADMIN_EMAIL ou ADMIN_PASSWORD vazias. Não fornecer JWT ou ADMIN ao cron. Manter pg_stat_statements fora da origem.

## Fluxo e contenção de falhas

1. Exigir identidade, TLS e PG17 primário. Reservar lock de sessão. Abrir REPEATABLE READ READ ONLY, registrar T0 no relógio do cron imediatamente antes de exportar o snapshot e chamar o PowerShell nativo com pgpass temporário 0600. Transação termina após o backup local e antes de cifrar ou transferir. Um único pg_dump completo. Não há detector, comparação de tabelas ou LSN no cron.
2. Em diretório efêmero privado, cifrar dump e manifesto format=1 separadamente com GnuPG AES-256. Proteger diretório e disco do executor. Reservar espaço para ao menos duas cópias mais folga. Limite por arquivo cifrado de 5.000.000.000 bytes por PUT individual, sem multipart. Monitorar duração e tamanho antes de chegar a esse limite.
3. Usar chaves ambiente/ID/database.dump.gpg, manifest.json.gpg e receipt.sig sob o mesmo prefixo. O ID inclui UTC e UUID. Escrita com [If-None-Match](https://developers.cloudflare.com/r2/api/s3/api/) para evitar substituição. Baixar e conferir os dois objetos, decifrar, verificar SHA-256 e ler todo o arquivo via pg_restore. Publicar por último recibo Ed25519 com hashes dos arquivos cifrados, prefixo e horários, depois reler. Nenhum objeto anterior é removido. Objetos sem recibo não são candidatos.
4. O monitor recebe POST vazio de sucesso após a validação ou /fail em erro. Falha na entrega gera código não zero. Monitorar também ausência e idade efetiva do último T0 com verificador independente. Um processo interrompido à força pode não sinalizar. Erros de configuração do próprio monitor exigem alerta de ausência. Não exportar URLs nem stderr bruto.

Antes da liberação, ativar [Bucket Lock](https://developers.cloudflare.com/r2/buckets/bucket-locks/) e expiração conforme B01 cobrindo os três objetos. Validar sobrescrita e exclusão negadas. O programa usa apenas PutObject e GetObject. O token convencional de escrita não garante ausência de DeleteObject. Para isolamento por ação usar [credencial temporária restrita](https://developers.cloudflare.com/r2/api/s3/temporary-credentials/) emitida fora do cron, com renovação independente. Emissor, regras, monitor de idade e custódia são providências externas pendentes. Não confiar na assinatura se a chave privada do escritor for comprometida. Guardar chaves e versões anteriores em cofre separado. Testar segundo custodiante.

## Recuperação isolada

Selecionar o ID de execução validado a partir do registro operacional ou inventário restrito de recibos. Conferir T0 e versão com registro independente. A recuperação requer apenas BACKUP_ENVIRONMENT, R2_ENDPOINT, R2_BUCKET_NAME, credenciais de leitura do bucket, BACKUP_VERIFY_KEY e BACKUP_ENCRYPTION_PASSPHRASE correspondentes. Sem credenciais de banco de origem, chave de assinatura ou monitor. Não usar a identidade do cron.

Exemplo para estação de recuperação Linux com variáveis já injetadas pelo cofre, diretório privado cifrado /seguro gravável apenas pelo operador local sem privilégios e imagem construída localmente. Substituir o ID por um valor real. O destino final deve ser novo.

```sh
docker build -f ops/backup/Dockerfile -t comanda-backup:local .
docker run --rm --user "$(id -u):$(id -g)" -v /seguro:/recovery \
  -e BACKUP_ENVIRONMENT -e R2_ENDPOINT -e R2_BUCKET_NAME \
  -e R2_ACCESS_KEY_ID -e R2_SECRET_ACCESS_KEY -e R2_SESSION_TOKEN \
  -e BACKUP_VERIFY_KEY -e BACKUP_ENCRYPTION_PASSPHRASE \
  comanda-backup:local fetch "$RUN_ID" /recovery/copia-001
```

O fetch verifica assinatura, vínculo ao ambiente e ID, conteúdo e integridade antes de disponibilizar o par em claro no diretório protegido. Não escreve em banco. Em falha, preservar evidência sanitizada, investigar e escolher ponto anterior íntegro, recalculando pagamentos ausentes. Conferir no manifesto a origem e o build esperados. O arquivo pertence ao UID e grupo passados ao fetch. Manter o operador local como leitor e conferir permissões 0700 no diretório e 0600 nos arquivos. Em estação com clientes PG17 nativos, definir CD_BACKUP_CA para o caminho da CA do destino, manter pgpass 0600 e usar PowerShell 7.

```powershell
./scripts/restaurar-banco.ps1 -Native -Server $destinoPrivado -Database $baseVazia -User $operador -EnvironmentName recuperacao -Directory /seguro/copia-001 -PassFile /seguro/destino.pgpass
```

Usar instância isolada criada com template0, sem tráfego. Preparar papéis, locale e privilégios. Usar -Managed somente após revisar concessões. Aplicar [B07–B08 e C01–C03](../../docs/slices/CD-010-backup-operacional.md), incluindo comparação por loja, login com JWT rotacionado, pagamentos e relatórios. Eliminar cópia em claro após o ensaio conforme política de custódia. Não reabrir a base até reconciliação e autorização.

~~~~~~

## ops/backup/railway.toml

SHA-256 996b31670b0153a2cda52d546e4beb06b8eb22dab39a7a67556ca84b20d13720

~~~~~~
[build]
builder = "DOCKERFILE"
dockerfilePath = "ops/backup/Dockerfile"

[deploy]
cronSchedule = "0 * * * *"
restartPolicyType = "NEVER"

~~~~~~

## ops/backup/Dockerfile

SHA-256 d90521f58b88f708034aa24d6ed954b5e0dc1c60707ace0dea7bd22f8a8a657c

~~~~~~
FROM debian:trixie-slim AS shell
ARG TARGETARCH
RUN apt-get update && apt-get install -y --no-install-recommends ca-certificates curl
RUN set -eu; case "$TARGETARCH" in \
    amd64) arch=x64; hash=a65a8c81e51dbc4d4f492c737b0a0c635444107748bfb470b04819932dde79eb ;; \
    arm64) arch=arm64; hash=e406d329edfec0a7c14b97acfce69c58365a4c709c8b682f1b4f71c0988d8ea1 ;; \
    *) exit 1 ;; esac; \
    curl -fsSL --retry 3 "https://github.com/PowerShell/PowerShell/releases/download/v7.7.1/powershell-7.7.1-linux-$arch.tar.gz" -o /tmp/pwsh.tar.gz; \
    echo "$hash  /tmp/pwsh.tar.gz" | sha256sum -c -; \
    mkdir -p /opt/microsoft/powershell/7; \
    tar xzf /tmp/pwsh.tar.gz -C /opt/microsoft/powershell/7; \
    chmod +x /opt/microsoft/powershell/7/pwsh
FROM debian:trixie-slim
RUN apt-get update && apt-get install -y --no-install-recommends \
    ca-certificates libicu76 openssl postgresql-client-17 python3-boto3 python3-psycopg \
    python3-cryptography gpg gpg-agent && rm -rf /var/lib/apt/lists/*
COPY --from=shell /opt/microsoft/powershell/7 /opt/microsoft/powershell/7
ENV PATH="/opt/microsoft/powershell/7:/usr/bin:/bin" HOME=/tmp POWERSHELL_TELEMETRY_OPTOUT=1
WORKDIR /opt/backup
COPY scripts/postgres.ps1 scripts/backup-banco.ps1 ./
COPY ops/backup/backup.py ./
USER 10001:10001
RUN pwsh -NoProfile -NonInteractive -Command 'exit 0' && python3 -I -c "import boto3, psycopg"
ENTRYPOINT ["timeout","-k","15s","45m","python3","-I","-u","/opt/backup/backup.py"]

~~~~~~

## ops/backup/Dockerfile.dockerignore

SHA-256 544cfeba322920b7267140af30009048460e5ef5a29dc408ab29e4d68cdcd5b1

~~~~~~
**
!scripts/postgres.ps1
!scripts/backup-banco.ps1
!ops/backup/backup.py

~~~~~~

## ops/backup/backup.py

SHA-256 8d64d626cbf4e4086b811c27fb2974bc0385a9acfd06e4397add362adcaca247

~~~~~~
"""One finite PostgreSQL 17 backup, or offline preparation for a separate restore."""
import base64
import hashlib
import http.client
import json
import os
import re
import subprocess
import sys
import tempfile
import time
import uuid
from contextlib import closing
from contextvars import ContextVar
from datetime import datetime, timezone
from pathlib import Path
from urllib.parse import unquote, urlsplit

import boto3
import psycopg
from botocore.config import Config
from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PrivateKey, Ed25519PublicKey


FILES = ("database.dump", "manifest.json")
stage = ContextVar("stage", default="config")
MAX_BYTES = 5_000_000_000  # Single PUT only
MONITOR = r"https://hc-ping\.com/([0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12})/?"
RUN_ID = r"[0-9]{8}T[0-9]{6}Z-[0-9a-f]{32}"


def check(condition):
    if not condition:
        raise ValueError("validation")


def required(name, pattern=None):
    value = os.environ.get(name, "")
    check(value.strip() and not any(c in value for c in "\r\n\0"))
    if pattern:
        check(re.fullmatch(pattern, value))
    return value


def now():
    return datetime.now(timezone.utc)


def digest(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def storage():
    endpoint = required("R2_ENDPOINT", r"https://[0-9a-f]{32}(?:\.(?:eu|fedramp))?\.r2\.cloudflarestorage\.com/?")
    return boto3.client(
        "s3", endpoint_url=endpoint, region_name="auto",
        aws_access_key_id=required("R2_ACCESS_KEY_ID"),
        aws_secret_access_key=required("R2_SECRET_ACCESS_KEY"),
        aws_session_token=required("R2_SESSION_TOKEN") if os.environ.get("R2_SESSION_TOKEN") else None,
        config=Config(signature_version="s3v4", s3={"addressing_style": "path"},
                      connect_timeout=10, read_timeout=60, retries={"max_attempts": 3},
                      request_checksum_calculation="when_required",
                      response_checksum_validation="when_required"))


def database(work):
    db = urlsplit(required("DATABASE_URL"))
    check(db.scheme in ("postgres", "postgresql") and not db.query and not db.fragment)
    host = required("BACKUP_DB_HOST", r"[a-z0-9][a-z0-9-]*\.railway\.internal")
    name = required("BACKUP_DB_NAME", r"[a-zA-Z_][a-zA-Z_0-9]*")
    check(db.hostname == host and db.path == "/" + name)
    user = unquote(db.username or "")
    password = unquote(db.password or "")
    check(re.fullmatch(r"[a-zA-Z_][a-zA-Z_0-9]*", user))
    check(password and not any(c in password for c in "\r\n\0"))
    port = db.port or 5432
    ca = work / "ca.pem"
    ca.write_bytes(base64.b64decode(required("BACKUP_CA_BASE64"), validate=True))
    auth = work / "pgpass"
    escaped = password.replace("\\", "\\\\").replace(":", "\\:")
    auth.write_text(f"{host}:{port}:{name}:{user}:{escaped}\n")
    auth.chmod(0o600)
    return dict(host=host, port=port, dbname=name, user=user, passfile=str(auth),
                sslmode="verify-full", sslrootcert=str(ca), gssencmode="disable",
                keepalives=1, keepalives_idle=30, keepalives_interval=10, keepalives_count=3,
                connect_timeout=15, application_name="comanda-backup")


def run(args, work, secret=None, **extra):
    env = dict(PATH=os.environ["PATH"], HOME=str(work), LANG="C.UTF-8",
               POWERSHELL_TELEMETRY_OPTOUT="1", **extra)
    subprocess.run(args, input=secret, env=env, check=True, timeout=1800,
                   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)


def capture(conn, db, work, environment, build):
    with conn.transaction():
        conn.execute("SET TRANSACTION ISOLATION LEVEL REPEATABLE READ READ ONLY")
        t0 = now()
        snapshot = conn.execute("SELECT pg_export_snapshot()").fetchone()[0]
        run(["pwsh", "-NonInteractive", "-NoProfile", "-File", "/opt/backup/backup-banco.ps1",
             "-Native", "-Server", db["host"], "-Port", str(db["port"]), "-User", db["user"],
             "-Database", db["dbname"], "-EnvironmentName", environment, "-Build", build,
             "-PassFile", db["passfile"], "-Directory", str(work / "plain"),
             "-Snapshot", snapshot, "-SnapshotUtc", t0.astimezone(timezone.utc).isoformat()],
            work, CD_BACKUP_CA=db["sslrootcert"])
    Path(db["passfile"]).unlink()


def crypt(work, source, dest, password, decrypt=False):
    args = ["gpg", "--batch", "--pinentry-mode", "loopback", "--no-symkey-cache",
            "--passphrase-fd", "0", "--output", str(dest)]
    if decrypt:
        args += ["--decrypt"]
    else:
        args += ["--cipher-algo", "AES256", "--s2k-mode", "3", "--s2k-count", "65011712",
                 "--s2k-digest-algo", "SHA512", "--compress-algo", "none", "--symmetric"]
    run(args + [str(source)], work, password, GNUPGHOME=str(work))


def download(client, bucket, key, path, limit):
    response = client.get_object(Bucket=bucket, Key=key)
    with closing(response["Body"]) as body, path.open("xb") as output:
        check(0 < response["ContentLength"] <= limit)
        for chunk in body.iter_chunks(chunk_size=1024 * 1024):
            output.write(chunk)
        check(output.tell() == response["ContentLength"])


def verify(client, bucket, prefix, work, password, hashes):
    plain = work / "verified"
    plain.mkdir()
    for name in FILES:
        stage.set("download")
        encrypted = work / (name + ".gpg")
        download(client, bucket, prefix + encrypted.name, encrypted,
                 MAX_BYTES if name == "database.dump" else 65536)
        check(digest(encrypted) == hashes[name])
        stage.set("decrypt")
        crypt(work, encrypted, plain / name, password, decrypt=True)
        encrypted.unlink()
    stage.set("verify")
    manifest = json.loads((plain / "manifest.json").read_text(encoding="utf-8-sig"))
    dump = plain / "database.dump"
    check(manifest["format"] == 1 and manifest["environment"] == prefix.split("/")[0])
    # Format 1 uses PowerShell Get-FileHash's uppercase hex representation.
    check(manifest["bytes"] == dump.stat().st_size and manifest["sha256"] == digest(dump).upper())
    run(["pg_restore", "--exit-on-error", "--no-owner", "--no-privileges",
         "--file=/dev/null", str(dump)], work)
    return manifest


def publish(client, bucket, prefix, work, password, signer, conn):
    original = json.loads((work / "plain/manifest.json").read_text(encoding="utf-8-sig"))
    hashes = {}
    for name in FILES:
        stage.set("encrypt")
        plain = work / "plain" / name
        encrypted = work / (name + ".gpg")
        crypt(work, plain, encrypted, password)
        check(0 < encrypted.stat().st_size <= MAX_BYTES)
        hashes[name] = digest(encrypted)
        plain.unlink()
        stage.set("upload")
        with encrypted.open("rb") as body:
            client.put_object(Bucket=bucket, Key=prefix + encrypted.name, Body=body, IfNoneMatch="*")
        encrypted.unlink()
    restored = verify(client, bucket, prefix, work, password, hashes)
    check(restored == original)
    stage.set("receipt")
    # A lost session means we no longer hold the advisory lock.
    check(conn.execute("SELECT NOT pg_is_in_recovery()").fetchone()[0])
    record = dict(format=1, prefix=prefix, hashes=hashes, snapshot=original["snapshotUtc"],
                  verified=now().isoformat())
    payload = json.dumps(record, sort_keys=True).encode()
    receipt = signer.sign(payload) + payload
    client.put_object(Bucket=bucket, Key=prefix + "receipt.sig", Body=receipt, IfNoneMatch="*")
    path = work / "receipt"
    download(client, bucket, prefix + "receipt.sig", path, 8192)
    check(path.read_bytes() == receipt)
    return original


def recover(client, bucket, prefix, work, password, public, output):
    check(not output.exists() and not output.is_symlink())
    path = work / "receipt"
    download(client, bucket, prefix + "receipt.sig", path, 8192)
    data = path.read_bytes()
    public.verify(data[:64], data[64:])
    record = json.loads(data[64:])
    check(record["format"] == 1 and record["prefix"] == prefix)
    manifest = verify(client, bucket, prefix, work, password, record["hashes"])
    check(record["snapshot"] == manifest["snapshotUtc"])
    (work / "verified").rename(output)


def execute(args):
    check(not any(name in os.environ for name in ("JWT_SECRET", "ADMIN_EMAIL", "ADMIN_PASSWORD")))
    environment = required("BACKUP_ENVIRONMENT", "staging|production")
    bucket = required("R2_BUCKET_NAME")
    check(bucket == "comanda-digital-backups-" + environment)
    password = required("BACKUP_ENCRYPTION_PASSPHRASE").encode()
    check(len(password) >= 32)
    client = storage()
    public = Ed25519PublicKey.from_public_bytes(
        base64.b64decode(required("BACKUP_VERIFY_KEY"), validate=True))
    if args:
        check(len(args) == 3 and args[0] == "fetch" and re.fullmatch(RUN_ID, args[1]))
        output = Path(args[2]).absolute()
        stage.set("fetch")
        with tempfile.TemporaryDirectory(dir=output.parent) as tmp:
            recover(client, bucket, environment + "/" + args[1] + "/", Path(tmp),
                    password, public, output)
        print("fetch_ok")
        return

    signer = Ed25519PrivateKey.from_private_bytes(
        base64.b64decode(required("BACKUP_SIGNING_KEY"), validate=True))
    check(signer.public_key().public_bytes_raw() == public.public_bytes_raw())
    build = required("BACKUP_BUILD", "[0-9a-f]{40}")
    run_id = now().strftime("%Y%m%dT%H%M%SZ-") + uuid.uuid4().hex
    started = time.monotonic()
    with tempfile.TemporaryDirectory() as tmp:
        work = Path(tmp)
        db = database(work)
        stage.set("connect")
        with psycopg.connect(**db, autocommit=True) as conn:
            stage.set("lock")
            valid, locked = conn.execute("""
                SELECT NOT pg_is_in_recovery() AND current_database() = %s
                       AND current_setting('server_version_num')::int BETWEEN 170000 AND 179999
                       AND NOT (SELECT rolsuper FROM pg_roles WHERE rolname=current_user),
                       pg_try_advisory_lock(10010717::bigint)
            """, (db["dbname"],)).fetchone()
            check(valid and locked)
            stage.set("capture")
            capture(conn, db, work, environment, build)
            stage.set("publish")
            result = publish(client, bucket, environment + "/" + run_id + "/", work, password, signer, conn)
    print(f"backup_ok id={run_id} bytes={result['bytes']} snapshot={result['snapshotUtc']} "
          f"seconds={time.monotonic()-started:.2f}")


def notify(target, failed):
    path = "/" + re.fullmatch(MONITOR, target)[1] + ("/fail" if failed else "")
    for delay in (0, 2, 5):
        time.sleep(delay)
        connection = http.client.HTTPSConnection("hc-ping.com", timeout=6)
        try:
            connection.request("POST", path, body=b"")
            if connection.getresponse().status == 200:
                return True
        except (OSError, http.client.HTTPException):
            pass
        finally:
            connection.close()
    return False


def main(args):
    stage.set("config")
    os.umask(0o077)
    target = None
    failed = False
    try:
        if not args:
            target = required("HEALTHCHECKS_URL", MONITOR)
        execute(args)
    except Exception as exc:
        failed = True
        print(f"backup_error stage={stage.get()} type={type(exc).__name__}", file=sys.stderr)
    if target and not notify(target, failed):
        print("monitor_error", file=sys.stderr)
        return 1
    return int(failed)


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))

~~~~~~

## ops/backup/test_contract.py

SHA-256 44cd2f8cb3aafbd44126e7caf60d634946996db0d3e7e34a25345d9844a4f544

~~~~~~
"""Offline contract checks, executed in the built image without a network."""
import os
import sys
import tempfile
import tomllib
import unittest
from io import StringIO
from pathlib import Path
from unittest.mock import MagicMock, patch
from uuid import uuid4

sys.path.insert(0, "/opt/backup")
import backup


class Contract(unittest.TestCase):
    def test_capture_uses_local_time_before_export(self):
        events = []
        local_time = backup.now()
        conn = MagicMock()

        def execute(sql):
            events.append(sql)
            cursor = MagicMock()
            cursor.fetchone.return_value = ("0001-0002-1",)
            return cursor

        conn.execute.side_effect = execute
        with tempfile.TemporaryDirectory() as tmp, patch.object(backup, "run") as run, \
                patch.object(backup, "now", side_effect=lambda: events.append("clock") or local_time):
            auth = Path(tmp) / "pass"
            auth.touch()
            db = dict(host="db", port=5432, dbname="comanda", user="reader",
                      passfile=str(auth), sslrootcert="ca.pem")
            backup.capture(conn, db, Path(tmp), "staging", "0"*40)
            self.assertEqual(events[-2:], ["clock", "SELECT pg_export_snapshot()"])
            args = run.call_args.args[0]
            self.assertEqual(args[args.index("-SnapshotUtc")+1], local_time.isoformat())
            self.assertFalse(auth.exists())

    def test_forbidden_application_secrets(self):
        for name in ("JWT_SECRET", "ADMIN_EMAIL", "ADMIN_PASSWORD"):
            with self.subTest(name=name), patch.dict(os.environ, {name: ""}, clear=True), \
                    patch.object(backup, "required") as required:
                with self.assertRaises(ValueError):
                    backup.execute([])
                required.assert_not_called()

    def test_token_and_safe_error(self):
        with patch.dict(os.environ, R2_SESSION_TOKEN="", R2_ACCESS_KEY_ID="synthetic",
                        R2_SECRET_ACCESS_KEY="synthetic",
                        R2_ENDPOINT="https://" + "a"*32 + ".r2.cloudflarestorage.com"), \
                patch.object(backup.boto3, "client") as client:
            backup.storage()
            self.assertIsNone(client.call_args.kwargs["aws_session_token"])
            for value in ("bad\nvalue", "bad\rvalue"):
                os.environ["R2_SESSION_TOKEN"] = value
                with self.assertRaises(ValueError):
                    backup.storage()
        with patch.object(backup, "execute", side_effect=ValueError("sensitive")), \
                patch("sys.stderr", new_callable=StringIO) as err:
            self.assertEqual(backup.main(["fetch"]), 1)
            self.assertEqual(err.getvalue(), "backup_error stage=config type=ValueError\n")

    def test_schedule(self):
        with open("/config.toml", "rb") as file:
            service = tomllib.load(file)
        self.assertEqual(service["deploy"]["cronSchedule"], "0 * * * *")
        self.assertEqual(service["deploy"]["restartPolicyType"], "NEVER")
        self.assertEqual(service["build"]["dockerfilePath"], "ops/backup/Dockerfile")

    def test_monitor(self):
        identifier = str(uuid4())
        target = "https://hc-ping.com/" + identifier
        with patch.object(backup.http.client, "HTTPSConnection") as connection, \
                patch.object(backup.time, "sleep"):
            request = connection.return_value.request
            response = connection.return_value.getresponse.return_value
            response.status = 200
            for failed in (True, False):
                self.assertTrue(backup.notify(target, failed))
                path = "/" + identifier + ("/fail" if failed else "")
                request.assert_called_with("POST", path, body=b"")
            response.status = 302
            self.assertFalse(backup.notify(target, False))
            self.assertEqual(request.call_count, 5)
            for call in connection.call_args_list:
                self.assertEqual(call.args, ("hc-ping.com",))

    def test_delivery_failure(self):
        with patch.dict(os.environ, HEALTHCHECKS_URL="https://hc-ping.com/" + str(uuid4())), \
                patch.object(backup, "execute") as execute, \
                patch.object(backup, "notify", return_value=False):
            self.assertEqual(backup.main([]), 1)
            execute.assert_called_once_with([])

    def test_identity(self):
        with tempfile.TemporaryDirectory() as work, patch.dict(
                os.environ, BACKUP_DB_NAME="comanda", BACKUP_DB_HOST="db.railway.internal",
                BACKUP_CA_BASE64="YWJj"):
            for destination in ("db.example.org/comanda", "other.railway.internal/comanda",
                                "db.railway.internal/other", "db.railway.internal/comanda?sslmode=disable"):
                os.environ["DATABASE_URL"] = "postgresql://reader:synthetic@" + destination
                with self.assertRaises(ValueError):
                    backup.database(Path(work))
            self.assertEqual(list(Path(work).iterdir()), [])


unittest.main()

~~~~~~

## ops/backup/test_local.py

SHA-256 de9b01ce18516a7c3c5afd3ea9924865c3b2f81a329a3caf8465f80c25ba10c0

~~~~~~
"""Only injected by the disposable DR lab. Never part of the service image."""
import base64
import os
import sys
import tempfile
import time
from pathlib import Path
from unittest.mock import patch

sys.path.insert(0, "/opt/backup")
import backup as app


def encode(value):
    return base64.b64encode(value).decode()


def test():
    assert os.getuid() == 10001
    os.umask(0o077)
    env = os.environ
    signer = app.Ed25519PrivateKey.generate()
    bucket = "comanda-digital-backups-staging"
    env.update(BACKUP_ENVIRONMENT="staging", R2_BUCKET_NAME=bucket,
               R2_ACCESS_KEY_ID="synthetic", R2_SECRET_ACCESS_KEY="synthetic",
               BACKUP_SIGNING_KEY=encode(signer.private_bytes_raw()),
               BACKUP_VERIFY_KEY=encode(signer.public_key().public_bytes_raw()),
               BACKUP_ENCRYPTION_PASSPHRASE=encode(os.urandom(32)),
               HEALTHCHECKS_URL="https://hc-ping.com/" + str(app.uuid.uuid4()),
               BACKUP_DB_HOST="db.railway.internal", BACKUP_DB_NAME="comanda",
               R2_ENDPOINT="https://" + "a"*32 + ".r2.cloudflarestorage.com")
    real = app.boto3.client

    def local(service, **kwargs):
        kwargs["endpoint_url"] = "http://storage:5000"
        kwargs["region_name"] = "us-east-1"
        return real(service, **kwargs)

    with patch.object(app.boto3, "client", local), patch.object(app, "notify", return_value=True) as monitor:
        s3 = app.storage()
        for attempt in range(30):
            try:
                s3.create_bucket(Bucket=bucket)
                break
            except Exception:
                if attempt == 29:
                    raise
                time.sleep(1)
        with patch.dict(env, R2_ENDPOINT="http://storage:5000"):
            assert app.main([]) == 1
            monitor.assert_called_with(env["HEALTHCHECKS_URL"], True)
        with patch.dict(env, BACKUP_CA_BASE64=encode(b"wrong ca")):
            assert app.main([]) == 1
        with tempfile.TemporaryDirectory() as tmp:
            with app.psycopg.connect(**app.database(Path(tmp)), autocommit=True) as conn:
                conn.execute("SELECT pg_advisory_lock(10010717::bigint)")
                assert app.main([]) == 1
        assert s3.list_objects_v2(Bucket=bucket)["KeyCount"] == 0
        with patch.object(app, "storage", return_value=s3), \
                patch.object(s3, "put_object", side_effect=OSError) as upload:
            assert app.main([]) == 1
            upload.assert_called_once()
        print("config, TLS, lock and upload failures rejected")
        for _ in range(2):
            assert app.main([]) == 0
            monitor.assert_called_with(env["HEALTHCHECKS_URL"], False)
        keys = [o["Key"] for o in s3.list_objects_v2(Bucket=bucket)["Contents"]]
        assert len(keys) == 6
        runs = sorted({key.split("/")[1] for key in keys})
        assert len(runs) == 2
        del env["DATABASE_URL"], env["BACKUP_SIGNING_KEY"]
        args = ["fetch", runs[1], "/tmp/recovered"]
        with patch.dict(env, BACKUP_VERIFY_KEY=encode(os.urandom(32))):
            assert app.main(args) == 1
        with patch.dict(env, BACKUP_ENCRYPTION_PASSPHRASE=encode(os.urandom(32))):
            assert app.main(args) == 1
        for name in ("manifest.json.gpg", "receipt.sig"):
            first, second = ["staging/" + item + "/" + name for item in runs]
            saved = s3.get_object(Bucket=bucket, Key=second)["Body"].read()
            other = s3.get_object(Bucket=bucket, Key=first)["Body"].read()
            s3.put_object(Bucket=bucket, Key=second, Body=other)
            assert app.main(args) == 1
            s3.put_object(Bucket=bucket, Key=second, Body=saved)
        key = "staging/" + runs[1] + "/database.dump.gpg"
        data = bytearray(s3.get_object(Bucket=bucket, Key=key)["Body"].read())
        data[100] ^= 1
        s3.put_object(Bucket=bucket, Key=key, Body=bytes(data))
        assert app.main(args) == 1
        assert not Path(args[2]).exists()
        args[1] = runs[0]
        assert app.main(args) == 0
        assert app.main(args) == 1
        print("invalid signature, wrong passphrase, corruption and overwrite rejected")


test()

~~~~~~

## scripts/backup-local.mjs

SHA-256 70b4d29bda9cb1e540dc2e00ccff89d3634d56c19bbf16348aceaf3d633406c7

~~~~~~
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

~~~~~~

## scripts/dr.mjs

SHA-256 d5b37f9fc3f4c889f9ccf2271917d4293085bea9cd2d2bd312c641db4f7a1ad3

~~~~~~
import {spawn,execFileSync,spawnSync} from 'node:child_process'
import {createHash} from 'node:crypto'
import {mkdtempSync,writeFileSync,readFileSync,rmSync,cpSync,statSync} from 'node:fs'
import {tmpdir} from 'node:os'
import {join} from 'node:path'
import {once} from 'node:events'
import {createInterface} from 'node:readline'
import {setTimeout as sleep} from 'node:timers/promises'
import assert from 'node:assert/strict'
import {id,api,secret,login,change,docker,start,lab} from './lab.mjs'
import {seed,begin,resume,finish,command,shifts} from './journey.mjs'
import {backupLocal} from './backup-local.mjs'

const read=file=>readFileSync(new URL(file,import.meta.url),'utf8')
const sqlArgs=(db,database='comanda')=>['exec','-i',db,'psql','-XqAt','-U','comanda','-v','ON_ERROR_STOP=1','-d',database]
function sql(db,input,database){
 const r=spawnSync('docker',sqlArgs(db,database),{input,encoding:'utf8',timeout:30000})
 if(r.status)throw Error('SQL '+(r.stderr.match(/ERROR: [^\n]*/)?.[0]?.split('DETAIL')[0]??'falhou'))
 return r.stdout.trim()
}
async function compare(db,snapshot){
 const proc=spawn('docker',sqlArgs(db),{timeout:60000})
 const digest=createHash('sha256')
 const reader=createInterface({input:proc.stdout})
 reader.on('line',line=>digest.update(line).update('\n'))
 proc.stderr.resume()
 proc.stdin.end('begin isolation level repeatable read;\n'+
  (snapshot?"set transaction snapshot '"+snapshot+"';\n":'')+read('compare.sql')+'\ncommit;\n')
 assert.equal((await once(proc,'close'))[0],0,'Comparação SQL')
 return digest.digest('hex')
}
function equal(a,b){assert(a===b,'Divergência nas linhas ou no catálogo')}
const build=execFileSync('git',['rev-parse','HEAD'],{encoding:'utf8'}).trim()
const now=()=>Math.round(performance.now())
async function proof(planned){
 const dir=mkdtempSync(join(tmpdir(),'cd10-'))
 try{
 if(process.platform==='win32'){
  const user=execFileSync('whoami',{encoding:'utf8'}).trim()
  execFileSync('icacls',[dir,'/inheritance:r','/grant:r',user+':(OI)(CI)F'],{stdio:'ignore'})
 }
 const pass=join(dir,'pass')
 writeFileSync(pass,'*:5432:comanda:comanda:'+process.env.DB_PASSWORD+'\n',{mode:0o600})
 const source=docker('compose','ps','-q','db'),target=id+'target'
 const credentials=['-e','ADMIN_EMAIL','-e','ADMIN_PASSWORD']
 for(const version of [4,7]){
  console.log('Flyway',version)
  await start(8180,'db',[...credentials,'-e','SPRING_FLYWAY_TARGET='+version,'-e','SPRING_JPA_HIBERNATE_DDL_AUTO=none'])
  docker('rm','-f',id+'api')
  sql(source,version===4?read('legacy.sql'):`insert into cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
    requested_by,requested_at,decided_by,decided_at,version)
    select gen_random_uuid(),i.tenant_id,i.id,1,'Troca','APPROVED',true,sent_by,now(),sent_by,now(),1
    from order_item i join order_batch b on b.id=i.batch_id;`)
 }
 await start(8180,'db',credentials)
 const password=secret(),admin=await change(process.env.ADMIN_EMAIL,process.env.ADMIN_PASSWORD,password)
 const stores=await Promise.all(['alpha','beta'].map(slug=>seed(admin,slug)))
 await Promise.all(stores.map(s=>begin(s,true)))
 if(planned)docker('stop','--time','45',id+'api')
 const metrics="select count(*),coalesce(sum(amount)*100,0)::bigint from cash_register_movement"
 const initial=sql(source,metrics)
 assert.equal(sql(source,"select count(*) from pg_tables where schemaname='public' and not exists(select from pg_index where indrelid=tablename::regclass and indisprimary)"),'0')
 const proc=spawn('docker',sqlArgs(source),{timeout:240000})
 const common=['-NoProfile','-File']
 function run(script,server,path,extra=[],corrupt=false){
  const r=spawnSync('pwsh',[...common,'scripts/'+script+'-banco.ps1','-Server',server,'-Database','comanda','-User','comanda',
   '-EnvironmentName',server,'-Network',id+'_default','-PassFile',pass,'-Directory',join(dir,path),...extra],{encoding:'utf8',timeout:180000})
  if(corrupt){assert(r.status!==0 && r.stderr.includes('SHA-256'),'Adulteração');return}
  if(r.status!==0)throw Error(script+' '+r.stderr.slice(-220))
 }
 let digest
 const remoteProof=process.argv.includes('--local-s3')
 const t0=now(),utc=new Date().toISOString()
 try{
  const lines=createInterface({input:proc.stdout})
  const first=once(lines,'line',{signal:AbortSignal.timeout(10000)})
  proc.stdin.write('begin isolation level repeatable read read only; select pg_export_snapshot();\n')
  const [snapshot]=await first
  assert.match(snapshot,/^[A-F0-9-]+$/)
  digest=await compare(source,snapshot)
  if(remoteProof){
   proc.stdin.end('rollback;\n')
   backupLocal(source,join(dir,'original'),build,sql)
  }
  if(!planned)await command(stores[0].CASHIER,shifts+'/'+stores[0].shiftId+'/movements',{amount:'1.00',type:'DEPOSIT',reason:'Após captura'})
  if(!remoteProof)run('backup','db','original',['-Build',build,'-Snapshot',snapshot,'-SnapshotUtc',utc])
 }finally{if(!proc.stdin.writableEnded)proc.stdin.end('rollback;\n')}
 const dump=now()-t0
 console.log('Backup concluído',dump)
 cpSync(join(dir,'original'),join(dir,'copy'),{recursive:true})
 const file=join(dir,'copy','database.dump')
 const bytes=statSync(file).size
 const [n,cents]=sql(source,metrics).split('|').map(Number)
 const t1=now(),incident=new Date().toISOString()
 docker('run','-d','--name',target,'--network',id+'_default','--tmpfs','/var/lib/postgresql/data','-e','POSTGRES_USER=comanda',
  '-e','POSTGRES_DB=postgres','-e','POSTGRES_PASSWORD','postgres:17-alpine')
 for(let i=0;i<60;i++){
  try{docker('exec',target,'pg_isready','-h','127.0.0.1','-U','comanda','-d','postgres');break}catch{await sleep(1000)}
 }
 sql(target,'create database comanda template template0;','postgres')
 if(remoteProof)sql(target,'create role backup_reader nologin')
 const broken=readFileSync(file)
 broken[100]^=1
 writeFileSync(file,broken)
 run('restaurar',target,'copy',[],true)
 cpSync(join(dir,'original','database.dump'),file)
 run('restaurar',target,'copy')
 equal(await compare(target),digest)
 assert.equal(sql(target,metrics),initial)
 const [recovered,amount]=initial.split('|').map(Number)
 const lost=n-recovered,lostCents=cents-amount
 assert.equal(lost,planned?0:1)
 assert.equal(lostCents,planned?0:100)
 sql(target,read('controls.sql'))
 equal(await compare(target),digest)
 assert.equal(sql(target,'select count(*) from flyway_schema_history where success and version is not null'),'8')
 process.env.JWT_SECRET=secret()
 await start(8180,target)
 await api('/auth/me',admin,null,null,'GET',401)
 await login(process.env.ADMIN_EMAIL,password)
 const counts='select (select count(*) from payment),(select count(*) from audit_event),(select count(*) from idempotency_record);'
 const before=sql(target,counts)
 for(const s of stores)await resume(s)
 assert.equal(sql(target,counts),before)
 for(const s of stores){
  await api(stores.find(x=>x!==s).root,s.owner,null,null,'GET',404)
  await finish(s)
 }
 if(remoteProof)console.log({planned,bytes,lost,lostCents,restored:'S3',checks:'OK'})
 else console.log({planned,utc,incident,released:new Date().toISOString(),bytes,dump,rpoMs:t1-t0,rtoMs:now()-t1,lost,lostCents})
 }finally{rmSync(dir,{recursive:true,force:true})}
}
for(const planned of [false,true])await lab(async()=>{
 process.env.POSTGRES_PASSWORD=process.env.DB_PASSWORD
 await proof(planned)
})

~~~~~~

## scripts/postgres.ps1

SHA-256 797de0cb24cc8bcb635fb05960620fdfbbaa6f06a484b634eadc09126e0053d0

~~~~~~
$ErrorActionPreference='Stop'
if ($Server -notmatch '^[a-zA-Z0-9.-]+$' -or $Database -notmatch '^[a-zA-Z_][a-zA-Z_0-9]*$' -or
    $User -notmatch '^[a-zA-Z_][a-zA-Z_0-9]*$' -or !$EnvironmentName.Trim()) { throw 'Identidade inválida.' }
$PassFile=(Resolve-Path -LiteralPath $PassFile).Path
$Directory=[IO.Path]::TrimEndingDirectorySeparator([IO.Path]::GetFullPath($Directory,$PWD.Path))
if (!(Test-Path -LiteralPath $PassFile -PathType Leaf)) { throw 'Arquivo de senha obrigatório.' }
if (!$IsWindows) {
    if (([int][IO.File]::GetUnixFileMode($PassFile) -band 63) -ne 0) { throw 'Restrinja o arquivo a 0600.' }
} else {
    $allowed=@([Security.Principal.WindowsIdentity]::GetCurrent().User.Value,'S-1-5-18','S-1-5-32-544')
    foreach($rule in (Get-Acl -LiteralPath $PassFile).Access) {
        if ($rule.AccessControlType -eq 'Allow' -and $rule.IdentityReference.Translate([Security.Principal.SecurityIdentifier]).Value -notin $allowed) { throw 'ACL de senha aberta.' }
    }
}
function Invoke-PgClient([string]$Program,[string[]]$Arguments) {
    $psi=[Diagnostics.ProcessStartInfo]::new()
    $psi.UseShellExecute=$false
    $psi.RedirectStandardOutput=$psi.RedirectStandardError=$true
    foreach($key in @($psi.Environment.Keys)) { if ($key -like 'PG*') { $psi.Environment.Remove($key) | Out-Null } }
    if ($Native) {
        $psi.FileName=$Program
        $psi.Environment['PGPASSFILE']=$PassFile
        if ($env:CD_BACKUP_CA) {
            $psi.Environment['PGSSLMODE']='verify-full'
            $psi.Environment['PGSSLROOTCERT']=$env:CD_BACKUP_CA
            $psi.Environment['PGCONNECT_TIMEOUT']='15'
            $psi.Environment['PGGSSENCMODE']='disable'
        }
        $psi.WorkingDirectory=$work
        $params=$Arguments
    } else {
        $psi.FileName='docker'
        $params=@('run','--rm','--network',$Network)
        if (!$IsWindows) {
            $uid = (& id -u).Trim()
            $gid = (& id -g).Trim()
            $params+=@('--user',"${uid}:${gid}",'-e','HOME=/tmp')
        }
        $params+=@('-v',"${PassFile}:/source:ro",'-v',"${work}:/work",'-w','/work',
            'postgres:17-alpine','sh','-ec','umask 077; cp /source /tmp/pass; chmod 600 /tmp/pass; export PGPASSFILE=/tmp/pass; exec "$@"','pg',$Program)+$Arguments
    }
    foreach ($arg in $params) { $psi.ArgumentList.Add($arg) }
    $proc=[Diagnostics.Process]::Start($psi)
    try {
        $out=$proc.StandardOutput.ReadToEndAsync()
        $err=$proc.StandardError.ReadToEndAsync()
        if (!$proc.WaitForExit(1800000)) { $proc.Kill($true); throw "Tempo excedido em $Program" }
        if ($proc.ExitCode) { throw "Falha em $Program. Verifique versão, acesso e espaço." }
        $out.Result.Trim()
    } finally { $proc.Dispose() }
}
$connection=@('-w','-h',$Server,'-p',"$Port",'-U',$User,'-d',$Database)
function Invoke-Query([string]$Statement) {
    Invoke-PgClient psql ($connection+@('-XAt','-v','ON_ERROR_STOP=1','-c',$Statement))
}
function Test-Server {
    foreach($program in 'pg_dump','pg_restore','psql') {
        if ((Invoke-PgClient $program @('--version')) -notmatch 'PostgreSQL\) 17\.') { throw 'Cliente incompatível.' }
    }
    $version=Invoke-Query 'show server_version_num'
    if ($version -notmatch '^17\d{4}$') { throw 'Servidor incompatível.' }
    $version
}

~~~~~~

## scripts/backup-banco.ps1

SHA-256 192c101f9f3324c70c44f110775c2f5319aa6b0a744fe63b589e495cbf14fa98

~~~~~~
#Requires -Version 7.0
param([Parameter(Mandatory)][string]$Server,[Parameter(Mandatory)][string]$Database,
    [Parameter(Mandatory)][string]$User,[Parameter(Mandatory)][string]$EnvironmentName,
    [Parameter(Mandatory)][string]$PassFile,[Parameter(Mandatory)][string]$Directory,
    [Parameter(Mandatory)][string]$Build,[ValidateRange(1,65535)][int]$Port=5432,
    [string]$Network='bridge',[switch]$Native,[ValidatePattern('^[0-9A-Fa-f-]+$')][string]$Snapshot,
    [datetimeoffset]$SnapshotUtc)
. "$PSScriptRoot/postgres.ps1"
if (Test-Path -LiteralPath $Directory) { throw 'Destino existente.' }
$work=$Directory+'.'+[guid]::NewGuid().ToString('N')
New-Item -ItemType Directory -Path $work | Out-Null
try {
    $version=Test-Server
    if ((Invoke-Query "select count(*) from pg_extension where extname='pg_stat_statements'") -ne '0') { throw 'Remova a extensão de diagnóstico da origem de produção.' }
    $options=$connection+@('-Fc','--lock-wait-timeout=30s','-f','database.dump')
    $utc=[datetimeoffset]::UtcNow
    if ($Snapshot) {
        if (!$SnapshotUtc -or $SnapshotUtc -gt $utc) { throw 'Informe o instante da captura.' }
        $utc=$SnapshotUtc
        $options+="--snapshot=$Snapshot"
    }
    Invoke-PgClient pg_dump $options | Out-Null
    $file=Get-Item -LiteralPath "$work/database.dump"
    if (!$file.Length -or (Invoke-PgClient pg_restore @('--list','database.dump')) -notmatch 'TABLE DATA') { throw 'Inventário vazio.' }
    [ordered]@{format=1;environment=$EnvironmentName;server=$Server;port=$Port;database=$Database;build=$Build
        snapshotUtc=$utc.UtcDateTime.ToString('o');finishedUtc=[datetime]::UtcNow.ToString('o')
        client=Invoke-PgClient pg_dump @('--version');version=$version;bytes=$file.Length
        sha256=(Get-FileHash -LiteralPath $file.FullName -Algorithm SHA256).Hash
    } | ConvertTo-Json | Set-Content -LiteralPath "$work/manifest.json"
    [IO.Directory]::Move($work,$Directory)
} finally {
    if (Test-Path -LiteralPath $work) {
        foreach($name in 'database.dump','manifest.json') { Remove-Item -LiteralPath "$work/$name" -ErrorAction SilentlyContinue }
        [IO.Directory]::Delete($work)
    }
}

~~~~~~

## scripts/restaurar-banco.ps1

SHA-256 08dae62bd5bc3945926adef7f855f901b9ebf58cda4fc2242b94b75e9a7d912a

~~~~~~
#Requires -Version 7.0
param([Parameter(Mandatory)][string]$Server,[Parameter(Mandatory)][string]$Database,
    [Parameter(Mandatory)][string]$User,[Parameter(Mandatory)][string]$EnvironmentName,
    [Parameter(Mandatory)][string]$PassFile,[Parameter(Mandatory)][string]$Directory,
    [ValidateRange(1,65535)][int]$Port=5432,[string]$Network='bridge',[switch]$Native,[switch]$Managed)
. "$PSScriptRoot/postgres.ps1"
$work=$Directory
$m=Get-Content -LiteralPath "$work/manifest.json" -Raw | ConvertFrom-Json
$file=Get-Item -LiteralPath "$work/database.dump"
if ($m.format -ne 1 -or !$m.build -or !$m.environment -or !$m.server -or !$m.database -or !$m.port -or
    !$m.snapshotUtc -or !$m.finishedUtc -or $m.version -notmatch '^17\d{4}$' -or $m.client -notmatch 'PostgreSQL\) 17\.' -or
    $m.bytes -ne $file.Length -or $m.sha256 -cne (Get-FileHash -LiteralPath $file.FullName -Algorithm SHA256).Hash) {
    throw 'Manifesto ou SHA-256 inválido.'
}
if ($m.environment -eq $EnvironmentName -or ($m.server -eq $Server -and $m.port -eq $Port -and $m.database -eq $Database)) { throw 'Origem e destino ambíguos.' }
Test-Server | Out-Null
if ((Invoke-Query "select count(*) from pg_class where relnamespace not in (select oid from pg_namespace where nspname like 'pg_%' or nspname='information_schema')") -ne '0' -or
    (Invoke-Query "select count(*) from pg_extension where extname <> 'plpgsql'") -ne '0') { throw 'Destino ocupado.' }
$options=$connection+@('--single-transaction','--exit-on-error')
if ($Managed) { $options+=@('--no-owner','--no-privileges') }
Invoke-PgClient pg_restore ($options+@('database.dump')) | Out-Null
Invoke-Query 'analyze' | Out-Null

~~~~~~

## scripts/compare.sql

SHA-256 f21f79b2e5cf1e3ec8d07e335753278a0dcc0a34153c40fff3126908b09050a3

~~~~~~
set timezone='UTC';
select format('select %L,count(*) from %I; select to_jsonb(t) from %I t order by %s',
 c.relname,c.relname,c.relname,string_agg(quote_ident(a.attname),',' order by k.ordinality))
from pg_class c join pg_index i on i.indrelid=c.oid and i.indisprimary
cross join lateral unnest(i.indkey) with ordinality k(num,ordinality)
join pg_attribute a on a.attrelid=c.oid and a.attnum=k.num
where c.relnamespace='public'::regnamespace
group by c.relname order by c.relname
\gexec
select format('select tenant_id,count(*) from %I group by tenant_id order by tenant_id',table_name)
from information_schema.columns where table_schema='public' and column_name='tenant_id' order by table_name
\gexec
select table_name,column_name,ordinal_position,data_type,is_nullable,column_default
from information_schema.columns where table_schema='public' order by table_name,ordinal_position;
-- O parser do PG17 redistribui casts de arrays e literais no restore.
-- Reinterpretar cada CHECK uma vez nas duas pontas, conservando a flag original.
create temporary table normalized(rel oid, name text, definition text);
do $$
declare r record;
begin
 for r in select conrelid,conname,pg_get_constraintdef(oid) as expr from pg_constraint
   where connamespace='public'::regnamespace and contype='c'
 loop
  execute format('create temporary table shape (like %s)',r.conrelid::regclass);
  execute format('alter table shape add constraint probe %s',r.expr);
  insert into normalized select r.conrelid,r.conname,pg_get_constraintdef(oid) from pg_constraint
    where conrelid='pg_temp.shape'::regclass and conname='probe';
  drop table pg_temp.shape;
 end loop;
end $$;
select conrelid::regclass,conname,convalidated,condeferrable,condeferred,
 coalesce((select definition from normalized where rel=conrelid and name=conname),pg_get_constraintdef(oid))
from pg_constraint where connamespace='public'::regnamespace order by conrelid::regclass::text,conname;
select indexname,indexdef from pg_indexes where schemaname='public' order by indexname;
select tgrelid::regclass,tgname,tgenabled,pg_get_triggerdef(oid) from pg_trigger
where not tgisinternal and tgrelid in (select oid from pg_class where relnamespace='public'::regnamespace)
order by tgrelid::regclass::text,tgname;
select pg_get_functiondef(oid) from pg_proc where pronamespace='public'::regnamespace order by proname;
select tablename,tableowner from pg_tables where schemaname='public' order by tablename;
select * from pg_sequences where schemaname='public' order by sequencename;

~~~~~~

## scripts/controls.sql

SHA-256 41a5aca0395542e0fddb07f4cc7a655b502e4e003fe8f26ce896b6d118288890

~~~~~~
begin;
do $$
declare
 p payment;
 o customer_order;
 r cancellation_request;
 c text;
 ctx text;
 d date;
 st text;
begin
 if (select count(*) from pg_constraint where connamespace='public'::regnamespace
 and conname in ('ck_payment_date','ck_payment_shift','ck_order_closed_day','ck_request_decided_day')
 and not convalidated)<>4 or not exists(select from payment where shift_id is null)
 or not exists(select from cancellation_request where status='APPROVED' and decided_operational_date is null)
 then raise exception 'legacy'; end if;
 if (select count(*) from pg_constraint where conrelid='payment'::regclass and not convalidated and
 ((conname='ck_payment_shift' and pg_get_constraintdef(oid)='CHECK ((shift_id IS NOT NULL)) NOT VALID')
 or (conname='ck_payment_date' and pg_get_constraintdef(oid)='CHECK ((operational_date IS NOT NULL)) NOT VALID')))<>2
 then raise exception 'definition'; end if;
 select * into strict p from payment where shift_id is not null limit 1;
 p.id:=gen_random_uuid();
 insert into payment select p.*;
 p.id:=gen_random_uuid();
 p.operational_date:=null;
 begin
  insert into payment select p.*;
  raise exception 'context';
 exception when check_violation then
  get stacked diagnostics c=constraint_name;
  if c<>'ck_payment_context' then raise; end if;
 end;
 p.shift_id:=null;
 begin
  insert into payment select p.*;
  raise exception 'shift';
 exception when raise_exception then
  get stacked diagnostics ctx=pg_exception_context;
  if sqlerrm<>'Open shift required' or ctx not like '%require_open_shift%' then raise; end if;
 end;
 select * into strict o from customer_order where status='CLOSED' and closed_operational_date is not null and service_type='COUNTER' limit 1;
 o.id:=gen_random_uuid();
 select lpad(n::text,9,'0') into o.number from generate_series(1,1000) n
 where not exists(select from customer_order where number=lpad(n::text,9,'0')) limit 1;
 foreach st in array array['CLOSED','CANCELLED'] loop
  o.status:=st;
  if st='CANCELLED' then
   o.cancellation_reason:='Teste';
   o.service_fee_applied:=null;
   o.service_fee_percentage_snapshot:=null;
   o.service_fee_amount_snapshot:=null;
  end if;
  foreach d in array array[null::date,'infinity'::date] loop
   o.closed_operational_date:=d;
   begin
    insert into customer_order select o.*;
    raise exception 'order';
   exception when check_violation then
    get stacked diagnostics c=constraint_name;
    if c<>'ck_order_closed_day' then raise; end if;
   end;
  end loop;
 end loop;
 select * into strict r from cancellation_request where delivered_exception and decided_operational_date is not null limit 1;
 r.id:=gen_random_uuid();
 r.decided_operational_date:=null;
 begin
  insert into cancellation_request select r.*;
  raise exception 'terminal';
 exception when check_violation then
  get stacked diagnostics c=constraint_name,ctx=pg_exception_context;
  if c<>'' or ctx not like '%guard_cancellation%' then raise; end if;
 end;
 r.decided_operational_date:='infinity';
 begin
  insert into cancellation_request select r.*;
  raise exception 'infinity';
 exception when check_violation then
  get stacked diagnostics c=constraint_name;
  if c<>'ck_request_decided_day' then raise; end if;
 end;
 begin
  update cash_register_shift set status='CLOSED',version=1,closed_by=opened_by,closed_at=clock_timestamp() where status='OPEN';
  set constraints check_shift immediate;
  raise exception 'shift';
 exception when raise_exception then
  if sqlerrm<>'Incomplete reconciliation' then raise; end if;
 end;
 begin
  insert into shift_reconciliation select tenant_id,id,'PIX',0,0,0 from cash_register_shift where status='OPEN';
  set constraints check_lines immediate;
  raise exception 'lines';
 exception when raise_exception then
  if sqlerrm<>'Incomplete reconciliation' then raise; end if;
 end;
 begin
  update customer_order set service_fee_amount_snapshot=0 where status='CLOSING' and service_fee_amount_snapshot>0;
  raise exception 'service';
 exception when raise_exception then
  if sqlerrm<>'Frozen settlement' then raise; end if;
 end;
 begin
  update cancellation_request set version=version where status='APPROVED';
  raise exception 'decision';
 exception when check_violation then
  get stacked diagnostics ctx=pg_exception_context;
  if ctx not like '%guard_cancellation%' then raise; end if;
 end;
 begin
  update shift_reconciliation set counted_amount=counted_amount;
  raise exception 'immutable';
 exception when raise_exception then
  if sqlerrm<>'Immutable order history' then raise; end if;
 end;
 begin
  select id into p.shift_id from cash_register_shift where status='CLOSED' and tenant_id=p.tenant_id limit 1;
  p.operational_date:=current_date;
  insert into payment select p.*;
  raise exception 'closed';
 exception when raise_exception then
  if sqlerrm<>'Open shift required' then raise; end if;
 end;
 begin
  insert into customer_order(id,tenant_id,number,service_type,table_id,opened_by)
  select gen_random_uuid(),tenant_id,o.number,'TABLE',table_id,opened_by from customer_order
  where status='CLOSING' and tenant_id=o.tenant_id limit 1;
  raise exception 'occupied';
 exception when unique_violation then
  get stacked diagnostics c=constraint_name;
  if c<>'uq_active_table_order' then raise; end if;
 end;
 begin
  insert into customer_order(id,tenant_id,number,service_type,table_id,opened_by)
  select gen_random_uuid(),o.tenant_id,o.number,'TABLE',id,o.opened_by from dining_table where tenant_id<>o.tenant_id limit 1;
  raise exception 'foreign';
 exception when foreign_key_violation then
  get stacked diagnostics c=constraint_name;
  if c<>'customer_order_tenant_id_table_id_fkey' then raise; end if;
 end;
end $$;
rollback;

~~~~~~

## docs/slices/CD-010-backup-operacional.md

SHA-256 70740e8771651fa940a947eee4137ff6fd2e60b6446e8353c0103aeb80927e36

~~~~~~
# CD-010 · Backup privado no Railway e recuperação pelo R2

**Opção 1 · 01/01/2027 · Implementação local, sem provisionamento.** O [serviço e o procedimento de recuperação](../../ops/backup/README.md) usam uma cópia completa por hora, todos os dias, inclusive sem atividade. O cron não consulta LSN nem executa compare.sql. Bloquear o piloto até restaurar uma cópia real de staging obtida do R2 e demonstrar que os limites aceitos pela operação são atendidos.

## Diagnóstico anterior ao serviço · 31/12/2026

| Pergunta | Resultado e evidência |
|---|---|
| O Actions toca no banco de uma loja? | No [workflow do candidato](../../.github/workflows/ci.yml) há apenas push e pull request. O job dr-backup-restore executa [testar-dr.ps1](../../scripts/testar-dr.ps1). [lab.mjs](../../scripts/lab.mjs) gera projeto e credenciais efêmeras. [dr.mjs](../../scripts/dr.mjs) aponta para db na rede Compose, usa outra instância PG17, copia localmente, adultera um byte, restaura, compara e remove o diretório temporário. [Compose](../../docker-compose.yml) publica a API em loopback. Não publica a porta do PG. |
| O que fica depois? | Resultados de teste. [backup-banco.ps1](../../scripts/backup-banco.ps1) produz database.dump custom e manifest.json com SHA-256 em diretório informado. [restaurar-banco.ps1](../../scripts/restaurar-banco.ps1) confere identidade declarada, integridade e destino vazio e usa transação única. Fora da prova, cabe ao operador proteger e transferir os arquivos. Não há cron, envio R2, criptografia de arquivo nem alerta externo nesses scripts. |
| O que existe nos provedores? | Nas duas conexões Railway consultadas, a mesma lista de cinco projetos, sem Comanda identificado. Na equipe Vercel conectada, sete projetos, sem Comanda identificado. Não há confirmação de serviço, volume, backup nativo ou bucket do Comanda. Não foram auditadas contas não conectadas, conteúdo do R2 ou entregas de alertas. |
| Como funciona no English Teacher Hub? | [README, seção Backup diário](https://github.com/kaiqueGeraldo/english-teacher-hub/blob/4295fa2fe8da4066ee287e26c9712db27803861c/README.md#backup-diário-e-restauração) e [implementação](https://github.com/kaiqueGeraldo/english-teacher-hub/blob/4295fa2fe8da4066ee287e26c9712db27803861c/ops/backup/backup.py). O inventário mostra postgres-backup-r2, Postgres e teacher-hub-api. A consulta de proxies TCP do Postgres retornou zero. A captura recebida mostra cron às 06h UTC e última execução bem-sucedida. |
| O que esse sucesso prova? | Conforme o código de referência, o cron limita o host à rede interna, usa PG17, GnuPG AES-256, upload HTTPS, download, comparação de hashes, decifragem e leitura por pg_restore com saída para /dev/null. O README prevê Healthchecks.io, falha e ausência com tolerância de 30 min. Ler o arquivo não comprova que uma instância restaurada aceita login e pagamentos. Não houve restauração do Teacher Hub nesta análise. |

## Estratégia aprovada · Railway + Cloudflare R2

**Manter o Actions somente com dados sintéticos.** O runner hospedado comum não tem rota direta para o DNS privado do Railway. Abrir um proxy TCP para viabilizar o dump seria desnecessário. Um runner privado ou túnel também exigiria gestão de acesso e segredos. A opção mais simples aqui é executar a tarefa curta dentro do mesmo projeto e ambiente do banco.

```text
GitHub Actions → Compose / Testcontainers descartáveis → descarte
Railway, ambiente da loja
  API única ──────┐
  cron dedicado ──┴── PostgreSQL 17 privado + volume
       │
       ├── HTTPS → R2 privado externo, cópia cifrada e manifesto protegido
       └── sinal sem dados → monitor independente de falha e ausência
R2 → executor de recuperação autorizado → PG17 isolado → API de prova
```

O cron é um consumidor de backup, sem endpoint público e sem função de atender pedidos. Não é uma segunda réplica da API. [Rede privada do Railway](https://docs.railway.com/networking/private-networking) e [cron](https://docs.railway.com/cron-jobs). Uma execução que não encerra pode fazer o próximo disparo ser ignorado. O agendamento é UTC e pode sofrer atraso.

**Backup dentro do Railway tem dois sentidos.** No Teacher Hub está confirmado o serviço que executa o dump. A existência do serviço não comprova snapshots do volume. Proponho habilitar e testar também [backups nativos do volume](https://docs.railway.com/volumes/backups) se disponíveis no plano, restaurando em um serviço novo. São úteis para retorno rápido, mas a restauração fica vinculada ao mesmo projeto e ambiente. Manter a cópia externa em outra conta de custódia. Registrar o custo e a decisão sobre a camada nativa.

## Preparação B01 e execução B02–B08 após autorização

Preencher B01 em P02, sem criar recursos. Executar B02–B08 somente em staging sintético após P03. B01 a B08 vinculam-se à [folha de execução](CD-010-evidencias.csv). Engenharia é responsável técnica. Gestor aprova risco financeiro e janela de indisponibilidade. Registrar o que for aceito antes de aplicar em produção.

- [ ] **B01 · Dimensionar.** Gestor informa perda tolerável em minutos, quantidade e valor máximo de pagamentos sem registro, RTO até operação verificada, retenção, responsável pelo plantão, orçamento e cofre alternativo. Registrar a previsão inicial. Medir consumo e validar a previsão em C01–C03 após autorização. Evidência — decisão datada e tabela de limites. Sem acordo, No-Go.
- [ ] **B02 · Isolar.** Engenharia prepara um serviço cron por ambiente, sem domínio ou proxy, reinício NEVER, processo finito, usuário sem root, PG17 e espaço efêmero privado. Usar DNS interno específico e confirmar identidade do servidor e banco antes do dump. Papel mínimo capaz de ler todas as tabelas de todos os tenants e sequências. Sem JWT ou ADMIN. Evidência — topologia sem valores, versão e prova de que conexão pública ou certificado incorreto é recusado.
- [ ] **B03 · Adaptar o cliente.** Reaproveitar o contrato do Comanda em imagem com PowerShell 7 e clientes 17 nativos, sem Docker aninhado. Fornecer PGPASSFILE temporário 0600, apagar em finally. [postgres.ps1](../../scripts/postgres.ps1) limpa PG* no processo filho. Configurar explicitamente CA, verificação do host e timeout no cliente antes de aprovar a imagem. O Teacher Hub usa require. Para o Comanda preferir [verify-full](https://www.postgresql.org/docs/17/libpq-ssl.html) com nome coberto e CA confiável. Validar também JDBC. Se o certificado não servir, corrigir a cadeia ou a infraestrutura antes de liberar. Evidência — testes de conexão válida e recusada, sem URI ou senha.
- [ ] **B04 · Custodiar.** Criar bucket R2 privado exclusivo por ambiente, sem acesso público, credencial restrita ao bucket e identidade separada para recuperação. Cifrar antes do upload, inclusive manifesto. Proteger a autenticidade do manifesto por assinatura ou registro imutável sob controle independente. Guardar a chave de recuperação e versões anteriores fora do Railway e do R2. Testar recuperação por segundo custodiante. Evidência — matriz de acesso, acesso anônimo negado, recuperação com chave correta e recusa com chave errada.
- [ ] **B05 · Produzir e recuperar.** Abrir transação de leitura REPEATABLE READ, exportar snapshot, registrar T0 e manter aberta só durante a captura consistente. Gerar dump completo e manifesto, verificar inventário e SHA-256, fechar transação. Enviar apenas material cifrado com chave de objeto única por ambiente, data UTC e execução. Baixar, conferir integridade, decifrar em área isolada, validar manifesto e percorrer o arquivo. Só então emitir sucesso. Recusar byte alterado e par dump/manifesto trocado. Evidência — ID opaco, horários, bytes, duração, etapa, resultado e limpeza.
- [ ] **B06 · Reter e alertar.** Configurar [Bucket Lock](https://developers.cloudflare.com/r2/buckets/bucket-locks/) e [expiração](https://developers.cloudflare.com/r2/buckets/object-lifecycles/) coerentes com B01. Testar em prefixo sintético bloqueio de exclusão e ciclo de expiração. Definir prazo menor que o intervalo, garantir encerramento e alertar fora do Railway em falha, atraso, execução ausente e cópia validada envelhecida. Simular erro de upload e ausência de sinal. Confirmar recebimento pelo plantão, escalonamento e recuperação. URL de monitor é segredo. Evidência — duas execuções agendadas válidas, falha, falta e recuperação com horários, sem payload.
- [ ] **B07 · Restaurar de verdade.** Obter do R2 a última cópia válida sem depender do disco de origem. Usar PG17 novo a partir de template0, compatibilidade de locale, extensões e papéis, sem tráfego. Executar restore com parada no primeiro erro. Usar -Managed só com revisão de concessões e ownership. Comparar com referência sintética da mesma visão, histórico Flyway V1–V8, quatro CHECKs NOT VALID, funções, FKs, triggers, contagens e centavos. Subir uma API isolada sem ADMIN, novo JWT_SECRET, negar tokens antigos, autenticar de novo, repetir PIX pré-captura sem duplicar, fechar e conferir cinco relatórios. Testar no banco recuperado a leitura e escrita via BFF isolado. Evidência — relatório sanitizado nos dois modos abaixo. Nunca executar os controles destrutivos em banco de loja.
- [ ] **B08 · Operar e retornar.** Executar restauração nativa em serviço novo se a camada foi adotada. Definir qual caminho usar por incidente, testar indisponibilidade do ambiente de origem com acesso independente ao R2 e ao cofre. Cronometrar a recuperação pelo substituto do plantonista. Registrar periodicidade de novas provas e repetir após mudança de versão, permissões ou chaves. Evidência — procedimento assinado, contato, custo medido e decisão da camada nativa.

## Como decidir a frequência

### Folha de decisão B01

| Campo | Valor a preencher antes da prova |
|---|---|
| Loja, fuso, horário de pico e aprovador | ___ |
| Perda máxima desde o último ponto recuperável | ___ min · ___ pagamentos · R$ ___ |
| RTO máximo e parada planejada máxima | ___ min · ___ min |
| Intervalo, horário UTC e tolerância do alerta | 60 min · 0 * * * * · ___ |
| Retenção total e período protegido contra exclusão | ___ dias · ___ dias |
| Custodiante da chave, substituto, plantão e escalonamento | ___ |
| Teto da rodada e limite mensal do backup (USD), bruto ou líquido | ___ · ___ · ___ |
| Periodicidade do teste e próxima data | ___ |
| Backup nativo do volume e motivo da decisão | ___ |

Registrar por modo em B07 os valores medidos ao lado dos limites. Uma execução que ultrapasse qualquer limite exige revisão e nova prova. Não preencher campos desconhecidos com zero.

O horário do Teacher Hub equivale a um intervalo nominal de 24 h. Se o último dump válido for de ontem, pagamentos de todo o turno seguinte podem faltar. **Não assumir que uma cópia diária atende ao caixa.** Considerar intervalo, duração até validação e atraso do agendador. Exemplo para discussão, sem SLA definido — intervalo de 15 min mais 4 min até validação e 2 min de atraso já pode expor 21 min. Uma execução perdida amplia a janela. Monitorar a idade de T0 da última cópia recuperável, inclusive durante o expediente. Com risco incompatível com dumps, avaliar recuperação pontual com WAL ou serviço gerenciado e repetir a prova antes do piloto.

O dump completo cresce com o volume de dados. Cada ciclo lê a base e transfere o artefato para envio e conferência. Medir impacto em I/O, pool, espaço e duração da visão MVCC durante o pico. Não manter a transação aberta durante upload. Se não couber na janela, rever a estratégia em vez de sobrepor execuções.

## Medição em staging

Usar C01–C03 do [roteiro](CD-010-plano-staging-loja.md) e anexar à [folha](CD-010-evidencias.csv) uma cópia preenchida desta tabela por tentativa. Registrar fonte e janela de cada métrica. Guardar apenas valores agregados e IDs opacos.

| Medida | Referência sem cron | Ciclo com cron |
|---|---|---|
| ID, cenário, UTC início/fim, tamanho da base em bytes | ___ | ___ |
| Horário previsto, T0, fim da captura, fim da validação, resultado | — | ___ |
| Bytes do dump, do pacote cifrado e de saída faturável Railway | — | ___ |
| Cron em vCPU-min, GB-min de RAM e pico de disco temporário | — | ___ |
| Banco em vCPU-min, GB-min, I/O, locks e saída faturável | ___ | ___ |
| Pagamento p95 em ms, erros, limites S10/S11 respeitados | ___ | ___ |
| R2 em bytes armazenados, operações A/B, leituras de validação | ___ | ___ |
| USD da janela, custos ainda estimados e motivo | ___ | ___ |

Se o painel só mostrar valores agregados, isolar a janela e conciliar o lote após atualização da cobrança. Marcar rateios como estimativas. Não preencher lacunas com zero. Comparar janelas equivalentes e evitar contar duas vezes o tráfego já incluído no painel.

### Cálculo C03 em USD

1. Separar o gasto efetivo do ensaio, inclusive restaurações e falhas induzidas, do custo recorrente. Consultar [tarifas Railway](https://docs.railway.com/pricing/plans) e [R2 Standard](https://developers.cloudflare.com/r2/pricing/) na data da rodada. Anotar unidades e conversões.
2. Contar execuções mensais por cenário e pela base inteira. Em 30 dias, prever 720 disparos horários, inclusive na madrugada e em repouso. Somar tentativas e cópias extraordinárias separadamente. Não há disparo automático por fechamento. Confirmar em B07 o risco financeiro e o RPO com atraso, falha e duração da validação. Se o limite for ultrapassado, manter No-Go e reavaliar a frequência.
3. Railway por ciclo = vCPU-min × tarifa de CPU + GB-min × tarifa de RAM + GB de saída × tarifa de rede + consumo incremental do banco frente ao controle. Multiplicar pelo número de ciclos de cada tipo e somar os subtotais. Destacar snapshots opcionais, monitoramento e provas periódicas separadamente.
4. R2 mensal = GB-mês médios retidos × tarifa de armazenamento + operações A e B nas unidades tarifadas. Considerar manifesto, sobreposição das retenções, tempo até expiração e releituras. Distinguir bytes guardados de bytes transferidos no mês.
5. Apresentar o bruto sem descontos e o incremento por provedor pela diferença entre fatura projetada com e sem backup, respeitando os créditos do workspace e franquias compartilhadas da conta. Simular também o mês sem saldo disponível. Registrar em C03 o total da rodada, os dois totais mensais, o limite de B01, a margem e o aceite datado. Reavaliar quando o volume ou o calendário mudar.

## Registro obrigatório de recuperação

| Modo | Preparação | Prova exigida |
|---|---|---|
| Incidente | Confirmar uma intenção antes de T0 e outra depois. Simular indisponibilidade em T1 com cópia externa íntegra já acessível. | Recuperar até T2. Demonstrar a primeira inteira e a posterior ausente, incluindo auditoria e reserva. Identificar quantidade e valor perdidos por loja e conciliar com comprovantes. |
| Parada planejada | Suspender escritas, confirmar fim de transações e capturar T0. Registrar também o início da parada. | Recuperar sem perder nenhuma escrita confirmada. Medir indisponibilidade desde o bloqueio até T2 além do RTO. |

RPO observado = T1 − T0 da última cópia íntegra disponível. RTO observado = T2 − T1 até autenticação, leitura, escrita, reconciliação e autorização de retorno. Usar UTC e cronômetro monotônico. Não usar o fim do upload como T0. Em produção, uma cópia retroativa exige manter tráfego fechado, preservar a base afetada, reconciliar confirmações e revogações, rotacionar JWT_SECRET e exigir login novo. Nunca repetir cobrança pela simples ausência da chave no banco recuperado.

~~~~~~

## docs/slices/CD-010-plano-staging-loja.md

SHA-256 dc08c2fc427d877898226ef4e5f37f093e27b030edcf1e5383c0377c0fb8f4e3

~~~~~~
# CD-010 · Roteiro de homologação em staging e loja

**01/01/2027 · Revisão 3 · No-Go para piloto.** Aprovada a etapa automatizada com ressalvas tratadas na [CI 53012238587](https://github.com/kaiqueGeraldo/comanda-digital/actions/runs/53012238587). Os seis jobs do fluxo anterior passaram no SHA `a7a97a8c17ac5bf3d33670e30fe4389319705618`. A execução em nuvem e na loja ainda não começou. Este documento não autoriza deploy.

**Backup horário 24/7.** O [serviço local](../../ops/backup/README.md) segue o English Teacher Hub com cron no Railway, PostgreSQL 17 em rede privada sem proxy público, cópia cifrada em bucket privado Cloudflare R2 e alerta externo. Exigir uma cópia por hora mesmo sem escrita. Confirmar disparos na madrugada e sem movimentação, inclusive após o fechamento. A retenção, o orçamento e o aceite do risco financeiro dependem de B01 e da medição em staging. A CI anterior cobre a prova sintética original. Fixar o novo candidato em P01.

**Ordem de execução** — preparação P → staging S → recuperação B e custos C → liberação G01 → loja L → retorno G02 → decisão G03. Na loja usar o mesmo staging com dados sintéticos e sem cobranças reais. A aprovação de staging permite o ensaio supervisionado na loja. O piloto requer a decisão G03 e autorização separada para publicação.

- [Folha de execução preenchível](CD-010-evidencias.csv) · [Plano de backup Railway e R2](CD-010-backup-operacional.md) · [Especificação §§3–8](CD-010.md) · [Medições locais](CD-010-homologacao.md).
- Copiar a folha por rodada. Registrar em cada linha PASSOU, FALHOU ou PENDENTE, nome do executor, UTC, SHA, ambiente, loja sintética, aparelho ou plano, valor medido, evidência restrita e desvio. Duplicar a linha para cada combinação relevante de loja, aparelho, operação e tentativa. Preservar falhas anteriores. Não aceitar sucesso sem evidência.
- Usar o identificador da execução, item e tentativa como nome de arquivo. Guardar apenas contagens, durações, métricas de consumo e custos agregados, códigos, telas sintéticas recortadas e fotos de impressos fictícios. Proibir dumps, estado do navegador, HAR, logs brutos, tokens, cookies, URLs de ticket, senhas, chaves e dados reais. Em falha, registrar esperado, observado, impacto, responsável e prazo. Repetir o item e regressões afetadas no candidato corrigido.

## P · Preparar sem publicar

- [ ] **P01 · Fixar candidato.** Engenharia registra SHA da aplicação, run de CI e oito conclusões, incluindo backup-s3 e frontend-container. Antes do ensaio, comparar com as versões efetivamente selecionadas no Railway. Mudança de código ou serviço de backup exige versionar o artefato correspondente e repetir validações afetadas. Evidência — links e versões, sem credenciais.
- [ ] **P02 · Fechar escopo.** Gestor e engenharia registram loja, fuso, corte, janela, quantidade de estações, responsáveis por rede, caixa, cozinha, restauração e decisão. Preencher B01 do plano de backup e separar o teto da rodada de staging do limite mensal do piloto. Definir critérios de interrupção por gasto e impacto no caixa. Evidência — limites assinados e agenda. Não presumir SLA a partir do laboratório.
- [ ] **P03 · Autorizar a janela.** Reservar domínio HTTPS de teste, capacidade, dois tenants fictícios e equipamentos. Descrever como interromper o ensaio, fechar tráfego e voltar à versão aprovada. Evidência — aprovação de staging com custo e janela. **Parar aqui enquanto não houver autorização expressa.**

## S · Staging após autorização

Engenharia executa em ambiente separado. Não apontar testar-e2e.ps1, testar-dr.ps1, probe.mjs ou interruption.mjs para recursos persistentes. Também manter probe-web.mjs e dr.mjs --local-s3 restritos ao laboratório. Esses ensaios gerenciam e removem recursos locais. Reproduzir os comportamentos abaixo em instâncias de teste controladas.

- [ ] **S01 · Separar ambientes.** Usar ambiente Railway de teste com URL estável, acesso controlado e sem ligação com dados reais. No mesmo projeto e ambiente, frontend Next.js em contêiner, cron de backup, API única e PostgreSQL 17 com volume, DNS interno e zero proxy TCP público. Desativar publicação automática não autorizada e impedir sobreposição de réplicas. Evidência — diagrama e telas recortadas de rede, plano, versão, regiões e réplicas.
- [ ] **S02 · Configurar origens e TLS.** O Next standalone hospeda UI e BFF com UID/GID 10001 e HOSTNAME=::. Exigir /login 200 sem cookie na PORT publicada, inclusive com a API parada. Conferir ausência de variáveis ADMIN, JWT, banco e R2 no frontend. APP_ORIGIN igual nos dois serviços, exatamente a origem HTTPS da UI sem barra final. API_URL=http://api.railway.internal:8180 no BFF, com nome e porta privados efetivos. PUBLIC_API_URL aponta para a origem HTTPS pública da API sem sufixo /api. Não expor DNS interno no streamUrl. O domínio interno do PG fica no Railway. Verificar certificado e destino em navegador → Next, navegador → API e API e cron → PG, inclusive reencaminhamento da borda. Confirmar DNS e isolamento da rede privada WireGuard em BFF → API. Registrar HTTP interno sem TLS de aplicação. Evidência — matriz de trechos, protocolo, validação e lacunas. Trecho sem prova bloqueia.
- [ ] **S03 · Inicializar e reiniciar.** DB_URL JDBC, DB_USER e DB_PASSWORD somente nos consumidores autorizados, segredo JWT exclusivo da API com ao menos 32 bytes aleatórios, TTL positivo. Provisionar ADMIN apenas uma vez, trocar senha, remover ADMIN_EMAIL e ADMIN_PASSWORD e recriar processo. Verificar UID não root, PORT efetiva, histórico V1–V8, zero pendentes e Hibernate validate. Evidência — uma conta global, versão PG, resultado de validação e novo login após reinício.
- [ ] **S04 · Testar borda e sessão.** Executar a sondagem abaixo. Depois fazer login pela UI, verificar apenas os atributos HttpOnly, Secure, SameSite=Lax, Path=/ e expiração de cd_session. Testar logout, expiração, revogação e reativação sem ressuscitar sessão. Evidência — matriz de códigos e atributos, sem copiar valores.
- [ ] **S05 · Separar lojas.** Criar A e B com mesmos rótulos, IDs e marcadores distintos. Em cada uma, OWNER, MANAGER, dois WAITER, CASHIER e KITCHEN com troca inicial e sessões próprias. Negar operação, ticket e relatórios ao ADMIN, finanças à cozinha, decisão ao caixa e preferências ao gerente. Trocar IDs válidos entre unidades nos dois sentidos. Exigir 404 para recurso alheio, 403 por perfil, 401 para sessão inválida, vínculo cruzado sem efeito. Revogar A com B operante. Evidência — códigos, zero registros ou avisos cruzados e sinal de controle por loja.
- [ ] **S06 · Executar o turno.** Rodar T01–T06 em paralelo nas duas unidades, em massa limpa. Conferir diário, banco por leitura independente, UI, API, KDS e impressos. Congelar escritas durante comparação. Repetir em massa separada com diferença conhecida em B para identificar troca de totais. Evidência — diário por intenção, autor, comanda, turno, meio e dia, sem divergência.
- [ ] **S07 · Observar o stream.** Durante mais de 30 min atravessar a renovação. Testar CORS para origem exata, ausente e semelhante, Vary Origin, no-store, expiração e uso único. BFF emite ticket e EventSource acessa a API sem cookie. Primeiro heartbeat até 10 s, demais individuais a cada 15 s, mudança antes do seguinte em rede saudável. Cortar só SSE, depois toda a rede e simular silêncio superior a 35 s com REST saudável. Verificar estado textual, dois intervalos de polling de 5 s, pausa em aba oculta, reconciliação, novo ticket, canal único e fim do polling. Evidência — linha do tempo dos frames e GETs sem URLs.
- [ ] **S08 · Perder resposta.** Pela UI criar as intenções da matriz abaixo. Em intermediário de teste controlado, após confirmar commit em conexão independente, impedir entrega da resposta. Conferir estado incerto, bloqueio de repetição acidental, botão Verificar imediato e após recarga da mesma aba. Simular também rollback pré-commit, bloqueio acima de 7 s e resposta posterior ao prazo do BFF. Evidência — contagens de efeito, reserva e auditoria, igualdade de alvo, corpo e chave indicada apenas como sim/não. Nenhuma cobrança dupla.
- [ ] **S09 · Interromper e recuperar.** Em cópia descartável, com SSE A/B, leitor lento, sacola e escrita em voo, medir parada graciosa com tolerância superior a 30 s e depois a política real. Exigir saída abaixo de 30 s e do limite da plataforma sem escalada. Ensaiar queda abrupta após commit e com transação bloqueada. Simular perda e retorno do PG. Evidência — tempos, recusa de tráfego, nenhum 200 sem banco, retorno a 200 seguido de leitura autenticada, zero locks órfãos e reconciliação da sacola, parcela e caixa.
- [ ] **S10 · Medir capacidade.** Três ciclos de carga do §3, por loja dez mesas ocupadas, duas livres e dois balcões. Registrar progresso simultâneo por papel, zero deadlocks e zero 5xx inesperado. Medir heap pós-GC, RSS, CPU, filas, pool, temporários PG, consumo do BFF e streams antes, pico e estabilização. Exercitar cotas e recuperação após 429, incluindo leitor lento. Evidência — p50, p95, máximo e volume por rota, sem crescimento contínuo ou esgotamento.
- [ ] **S11 · Medir relatórios no plano alvo.** Massa isolada de 60.955 raízes e 121.910 linhas, cinco rotas, página inicial e OFFSET 50.000 onde aplicável, tamanhos 1 e 100, uma fria e dez aquecidas, isoladas e sob carga. Separar medição HTTP de EXPLAIN ANALYZE BUFFERS em cópia. Cada fetch BFF abaixo de 10 s, leituras operacionais antes de 12 s e comandos e relatórios antes de 15 s e do limite da plataforma. Evidência — distribuições e planos sanitizados. Os 32,897 s locais do ranking incluíram instrumentação e são motivo para medir a rota real.
- [ ] **S12 · Auditar sigilo.** Usar marcadores sintéticos distintos em login, observação, motivo e corpo. Conferir sucesso, validação, erro SQL, timeout, queda e shutdown em navegador, contêiner Next e borda Railway, banco, proxy, APM e monitor. Conferir supressão de query do stream antes da coleta. Evidência — somente categoria, fonte e contagem. Qualquer vazamento ou camada não verificável reprova.

### Sondagem S04 em PowerShell 7

Substituir as duas origens somente após P03 e S01–S03. Usar estação com acesso autorizado ao staging. O teste não usa credenciais, não segue redirects e não imprime resposta ou cabeçalhos. Se a proteção do ambiente de teste interceptar o tráfego, obter acesso normal antes de interpretar os códigos.

```powershell
$ui  = 'https://ui.staging.invalid'
$api = 'https://api.staging.invalid'
if ($ui -match '\.invalid$' -or $api -match '\.invalid$') { throw 'Configure as origens de staging autorizadas.' }
function Test-StagingStatus([string]$Url, [int]$Expected, [hashtable]$Options) {
    $r = Invoke-WebRequest -Uri $Url -SkipHttpErrorCheck -MaximumRedirection 0 -TimeoutSec 10 @Options
    if ($r.StatusCode -ne $Expected) { throw "Esperado $Expected, retornou $($r.StatusCode)" }
    "OK $Expected"
}
Test-StagingStatus "$api/health" 200 @{}
Test-StagingStatus "$ui/api/auth/me" 401 @{}
Test-StagingStatus "$ui/api/events/tickets" 403 @{Method='POST'}
Test-StagingStatus "$ui/api/events/tickets" 403 @{Method='POST'; Headers=@{Origin='https://outra.invalid'}}
Test-StagingStatus "$ui/api/events/tickets" 401 @{Method='POST'; Headers=@{Origin=$ui}}
```

### Diário T · valores por unidade

Repetir em loja com o mesmo roteiro. Configurar corte antes da jornada com folga suficiente para operação humana. Registrar relógio do banco dos dois lados e não alterar a preferência entre parcelas. Perdeu a janela, invalidar e repetir em massa limpa.

- [ ] **T01 · Caixa e salão.** Fundo R$ 100,00, segunda abertura recusada. Abrir 01, 02 e balcão. Guardar número sintético e autor.
- [ ] **T02 · Cardápio.** Na 01 enviar três bebidas de R$ 6,00 e pizza de dois sabores R$ 50/60, borda R$ 8 e adicional R$ 4. Confirmar R$ 72 pela maior. Montar outra, alterar para média, exigir reconfirmação e enviar a R$ 67. A primeira conserva preço e composição.
- [ ] **T03 · Transferência e ajustes.** Mover 01 → 03 com produção ativa e rascunho. Recarregar, conferir KDS, origem livre, histórico e sacola. Descartar rascunho, encerrar 02 vazia com motivo. Solicitar uma bebida, provar bloqueio de avanço e pagamento, rejeitar e depois aprovar novo pedido de uma. Entregar duas e a pizza. Negar exceção ao garçom, gestor cancela uma entregue. Restam R$ 78 de R$ 90.
- [ ] **T04 · Antes do corte.** Quitar balcão em crédito sem serviço por R$ 67 antes do preparo e entregar pela fila. Suprir R$ 20. Negar PIX ao garçom, habilitar pelo OWNER, receber R$ 30 com serviço congelado de R$ 7,80. Provar bloqueio de reabertura e cancelamento.
- [ ] **T05 · Após corte.** Receber R$ 60 em espécie, aplicar R$ 55,80, devolver R$ 4,20 e liberar a 03. Retirar R$ 15. Esperado em espécie R$ 160,80, contado R$ 160,00. PIX R$ 30, crédito R$ 67, débito zero. Exigir diferença intencional de −R$ 0,80 e quatro linhas imutáveis, sem novos lançamentos.
- [ ] **T06 · Gestão.** Resumo, produtos, comandas, turnos e cancelamentos até a última página. Vendas D/D+1 de R$ 67,00 e R$ 85,80. Aplicados R$ 97,00 e R$ 55,80. Turno pela abertura em D. Duas aprovações, uma rejeição e uma comanda vazia cancelada em D. Conjunto R$ 152,80, ticket médio R$ 76,40 e produtos líquidos R$ 145,00. Usar semana ISO comum, senão mês, senão ano. Em virada de ano conferir dias separados.

Matriz S08 — envio, transferência, solicitação, decisão, pagamento parcial e final, abertura, suprimento, retirada e fechamento. Cada caso exige verificação imediata, recarga e rollback. O ensaio automatizado preparou intenções em sessionStorage. Em staging começar nos formulários reais.

## B · Recuperação antes da loja

Confirmar B01 de P02 e executar [B02–B08](CD-010-backup-operacional.md) em staging. Iniciar C01 antes dos disparos de B05 e usar as mesmas execuções para C02. Comprovar cópia externa recuperável, alerta de ausência e falha, dois modos de recuperação e limites aceitos. Proibir uso de cópia de produção no ensaio sintético. Se uma etapa falhar, preservar evidência sanitizada e suspender a passagem para a loja.

## C · Quanto custa proteger a base em staging?

- [ ] **C01 · Medir a referência.** Engenharia registra plano, região, janela UTC, tamanho da base sintética completa A+B e carga de S10. Repetir a carga com cron desligado para obter CPU, RAM, I/O e saída do banco, p95 do pagamento e erros. Guardar recortes sanitizados do consumo inicial Railway e R2, tarifas datadas e franquias livres. Confirmar o limite autorizado em P03.
- [ ] **C02 · Medir três backups completos.** Executar um ciclo normal, um em pico equivalente a S10 e outro após fechamento. Incluir ao menos dois disparos agendados de B06. Para cada tentativa, preencher a [tabela de medição](CD-010-backup-operacional.md#medição-em-staging) e ligar o ID a B05. Comparar o pico com C01. Registrar falhas e novas tentativas separadamente. Interromper ao atingir o teto da rodada ou violar os limites operacionais.
- [ ] **C03 · Aprovar a projeção.** Engenharia concilia o gasto da rodada com os painéis e projeta o mês para o calendário de B01. Gestor registra orçamento, margem e aceite. Anexar cálculo reproduzível, custo bruto, aumento esperado da fatura e cenário sem créditos. Se faltar medição, houver diferença sem explicação ou o custo exceder o limite acordado, suspender G01. Rever o plano com o gestor e repetir os itens afetados sem relaxar o RPO ou o RTO.

## L · Loja em ambiente de teste

- [ ] **L01 · Garçons.** Repetir T01–T05 em Android e iOS, incluindo 360 px, bloqueio e retorno, Wi-Fi → 4G → Wi-Fi e nova leitura após queda. Verificar foco, estado textual, alvos de 44 px, sacola e ausência de rolagem indevida. Evidência — modelo, navegador, largura, vídeo curto sem dados sensíveis ou observação assinada.
- [ ] **L02 · Cozinha.** Tablet a 820 px e monitor no local real, luz e ruído do turno. Ativar som por gesto, repetir com áudio bloqueado, verificar alerta visual, filtros, transferência, pausa e retomada, legibilidade, alvos de 60 px e nenhum valor em KDS e Prontos. Evidência — observação da cozinha e tempos.
- [ ] **L03 · Caixa e gestor.** Desktop a 1280 px e tablet, toque e Tab, Enter, Escape, retorno de foco, impedir confirmação obsoleta. Repetir fechamento e reconsulta T05–T06 com conferência independente pelo gestor. Evidência — folha de caixa e totais dos cinco relatórios.
- [ ] **L04 · Impressão física.** Imprimir pré-conta longa e conferência em térmica 80 mm, área central 72 mm, margens iniciais 4 mm, e A4 retrato com 12 mm. Sem cabeçalhos do navegador. Conferir topo, fim, corte, quebras, adicionais, cancelamentos, parcelas, troco, saldo, totais e ausência de motivos internos. Evidência — quatro impressos identificados, modelo, escala, margens e fotos.
- [ ] **L05 · Contingência.** Simular perda total de rede durante cobrança fictícia. Operador deve parar confirmações, preservar a aba, chamar o gestor, conferir intenção e comprovante, usar Verificar e só prosseguir com resultado conhecido. Evidência — relato do operador e prova de efeito único.

## G · Decisão e retorno

- [ ] **G01 · Engenharia libera o ensaio na loja** somente após P, S, T, B e C aprovados no mesmo candidato, com evidências completas. Se bloqueado, anotar itens e repetir após correção. Esta liberação não permite atendimento real.
- [ ] **G02 · Ensaiar retorno.** Bloquear tráfego e escritas, resolver intenções incertas, parar a réplica, confirmar fim das transações, criar cópia pré-atualização e testar em destino novo. Voltar só binários quando compatíveis. Em restauração retroativa preservar origem, rotacionar JWT_SECRET antes da reabertura, negar todas as sessões antigas, revalidar revogações e reconciliar pagamentos com comprovantes. Exigir aprovação do gestor, prontidão, autenticação, isolamento, SSE, relatórios e escrita controlada. Evidência — cronologia, perdas, tempos e assinatura.
- [ ] **G03 · Engenharia e gestor decidem.** Go somente com todos os itens aprovados, zero divergência inexplicada de centavos, autoria ou isolamento, zero vazamento, nenhuma duplicidade, equipamentos aprovados e recuperação comprovada dentro dos limites assinados. Qualquer falha, pendência ou falta de prova significa No-Go. Suspender o piloto se qualquer critério deixar de valer.

**Ata** — data UTC ___ · loja ___ · SHA e IDs dos artefatos ___ · custo mensal incremental / limite (USD) ___ · decisão ___ · bloqueios ___ · próxima revisão ___ · engenharia ___ · gestor ___ · evidências ___.

~~~~~~

## docs/slices/CD-010.md

SHA-256 4a792127d44669ebd4c9583d41cbe41f96edcf2ce26ab74a7589b3a31cd0dd07

~~~~~~
# CD-010 — Homologação do turno e recuperação do v1

**Aprovada com ressalvas incorporadas · base 0ad5733 · piloto No-Go.** Etapa automatizada autorizada. Registrar resultados em [homologação](CD-010-homologacao.md).

## 1. Objetivo e congelamento

Demonstrar que duas unidades fecham um turno com autoria, produção e centavos corretos mesmo sob disputa, interrupção e recuperação. Demonstrar separadamente até que ponto um backup permite voltar a operar. A decisão de piloto depende também da borda real e da loja.

Valem [arquitetura](../ARCHITECTURE.md), [domínio](../DOMAIN_AND_RULES.md), [design](../DESIGN_SYSTEM.md) e [roadmap](../SLICES.md). Preservar os contratos de [eventos](CD-005.md), [caixa](CD-007.md), [ajustes](CD-008.md) e [relatórios](CD-009.md). PostgreSQL 17 é a fonte de verdade. Uma réplica Spring, online. V1–V8 imutáveis byte a byte, sem V9, tabela de negócio adicional ou alteração avulsa de schema.

Criar testes, procedimentos e automação operacional. Para cada correção de aplicação ou infraestrutura exigir ficha com cenário reproduzível na base, esperado e observado, evidência sanitizada, causa, diff mínimo, risco, teste que falhava e repetição verde. Suspeita de latência ou de shutdown não autoriza ajuste preventivo. Se a correção exigir romper o congelamento, bloquear o piloto e devolver a decisão ao responsável.

Excluídos novos fluxos de negócio, desconto manual, cortesia, estorno, operação offline, múltiplas réplicas, Kafka, outbox, worker de publicação, TEF, fiscal, drivers, exportação de relatórios no servidor e deploy automático em produção.

## 2. Inspeção do estado atual

| Evidência no repositório | Consequência para a homologação |
|---|---|
| Na raiz existe `docker-compose.yml`. O [Dockerfile do frontend](../../comanda-digital-frontend/Dockerfile) usa o diretório do Next como contexto, separado do Compose. Compose sobe `postgres:17-alpine` com volume, pg_isready a cada 3 s e API após banco saudável, publicada em loopback. | O banco local aceita conexões antes da prova de negócio. Não extrapolar rede local para nuvem. O Next roda fora do Compose. |
| Dockerfile da API em duas etapas Temurin 21, build pula testes, JRE com UID/GID 10001 e Java em exec. Sonda HTTP por bash na PORT efetiva, padrão 8180, intervalo 5 s, timeout 4 s, início 60 s e 12 tentativas. Spring aceita PORT variável. | Verificar UID efetivo, sinal recebido pelo processo e HTTP 200 no endereço efetivamente roteado. Exercitar PORT alternativa com a API e o frontend. Provar a configuração da plataforma e cada sonda em uso. O frontend usa imagem Node 24 slim standalone, UID/GID 10001 e GET /login sem sessão na PORT efetiva. Confirmar saúde na 3232 com Spring parado e manter next start no build comum. |
| `Health.java` exige ACCEPTING_TRAFFIC e consulta select 1. Retorna 503 ao recusar tráfego. Falha JDBC segue tratamento de erro. Hikari espera 2,5 s por conexão. | Testar partida, perda e retorno do banco e drenagem. Nunca 200 sem acesso ao banco. Registrar código real ou indisponibilidade de conexão, tempo e volta a 200 seguida de leitura autenticada. Aquisição do pool não limita duração de SQL. |
| `application.properties` usa Hibernate validate, OSIV desligado, valida nomes Flyway e reduz detalhes MVC/JDBC. Sem prazo explícito de shutdown de fase. Compose não fixa stop_grace_period. | Validar Flyway e logs na execução. Medir encerramento sem deixar o orquestrador mascarar demora com kill. |
| `EventStream` usa AsyncContext de 30 min, WriteListener, flush, heartbeat inicial e a cada 15 s, prazo de 5 s sem progresso quando a saída não está pronta. `EventRegistry.shutdown` em @PreDestroy remove ativos, agenda complete, interrompe writers e encerra o agendador. | Verificar se Tomcat espera conexões async antes da destruição dos beans. A ordem e a conclusão do trabalho agendado precisam de prova com cliente lento. O timeout do stream não é a tolerância de parada. |
| `iniciar.ps1` valida configuração local, espera Compose até 180 s e no modo completo remove segredos do processo antes de npm dev. `testar-e2e.ps1` usa projeto descartável, portas e credenciais efêmeras, reinicia API antes do Playwright, verifica uma conta e remove volumes ao final. | Preservar essa prova de bootstrap. O reinício atual antecede o turno. Auditar herança de ambiente no npm/Next do modo de teste, inclusive webServer do Playwright, que inicia next start. Nunca reutilizar esses scripts para desligar volumes de loja. |
| `next.config.ts` ativa standalone somente com NEXT_STANDALONE=1. `session.ts` usa API_URL, Bearer no servidor, no-store, redirect error e timeout de 10 s por fetch. O handler `src/app/api/[...path]/route.ts` controla cookie, Origin e URL pública do stream. | Medir rota completa, inclusive autenticação e chamadas sequenciais. Leituras operacionais têm 12 s no cliente, comandos e relatórios 15 s. O orçamento restante pode se esgotar mesmo com cada chamada abaixo de 10 s. |

`StoreCommands` condiciona o `lock_timeout='7s'` local ao comando e `EventController` também o configura. É por espera de lock. Pool, esperas sucessivas, SQL e transporte podem ultrapassar o BFF. Medir separadamente fila, espera observável, transação, API, BFF e navegador. Injetar espera maior que 7 s em comando limitado, conferir rollback e 503 recuperável com caminho disponível. Simular também expiração do BFF e do cliente com resposta tardia. Tratar resultado incerto conforme §4.

Nas [medições finais](CD-009-medicoes.md) o ranking anual de 100 produtos somou **4.853,234 ms** de SQL, dos quais 3.378,828 ms na página com 3.136,515 ms de JIT incluídos. O valor inicial de 6.024,062 ms precede a otimização. A amostra local não mede HTTP. Repetir no plano alvo com a massa anual de referência (60.955 raízes, 121.910 linhas), estatísticas atualizadas, página inicial e OFFSET 50.000, tamanhos 1 e 100. Comparar execução fria e dez aquecidas, isoladas e durante o turno. Coletar planos com ANALYZE e BUFFERS em cópia sintética, JIT, temporários e tempos sem instrumentação. Comparação sem JIT somente na sessão de diagnóstico.

## 3. Ensaio integrado reproduzível

### Matriz, carga e oráculo

Usar seed e relógios registrados, dados sintéticos, dois tenants com mesmos rótulos e identificadores visuais, IDs distintos e marcadores exclusivos por loja. Há **um ADMIN global** sem tenant que provisiona A e B e troca a senha inicial. Em cada uma, OWNER, MANAGER, dois WAITER individuais, CASHIER e KITCHEN com sessões independentes e senhas iniciais trocadas. OWNER configura, MANAGER decide e consulta, cozinha prepara, garçons atendem, caixa opera o turno. Exercitar negações de ADMIN em operação, ticket e relatórios, de KITCHEN em finanças, de CASHIER em decisões, de MANAGER em preferências e do garçom sem autorização.

1. No backend, usar Spring real, Testcontainers PG17 e conexões independentes. Carga proposta por loja em três rodadas com base reproduzível por rodada, dez mesas ocupadas, duas livres e dois balcões, dois garçons enviando ao menos um lote por atendimento, cozinha avançando itens, caixa recebendo e gestor consultando durante as escritas. Sincronizar início e comprovar sobreposição pelos intervalos. Contabilizar operações por papel e loja. Nenhum participante pode terminar sem progresso.
2. No Compose, manter A e B simultâneas com contextos Playwright distintos, pelo menos duas mesas e um balcão por loja, salão a 360 px, KDS a 820 px e caixa/gestão a 1280 px. Repetir trocando a loja afetada pela falha localizada. Separar massas de carga, testes de falha e cenário numérico para que os totais sejam verificáveis.
3. Manter no teste um diário independente em centavos por intenção confirmada, loja, comanda, turno, autor, meio e dia. Calcular o esperado a partir dos dados de entrada e da ordem de commit observada. Conferir banco por conexão independente, detalhe, KDS, pré-conta, conferência, API e UI. Congelar escritas nas comparações entre GETs com snapshots distintos. Proibir somar joins que multipliquem itens por parcelas.
4. Nos dois sentidos, trocar IDs reais de mesa, produto/componente, comanda, item, destino, solicitação e turno com perfil habilitado. Recurso alheio por ID deve parecer ausente (404), vínculo cruzado deve falhar sem efeito, ação proibida deve dar 403 e sessão inválida 401 conforme contrato. Comparar listas, filtros, páginas, contagens, avisos de legado, impressão, auditoria e canais com os marcadores. Sem dados ou efeitos alheios. Usar observadores SSE simultâneos e sinal local de controle em cada um. KDS e Prontos sem valores financeiros. Repetir a mesma chave em escopos independentes. Revogar conta e desativar A em prova separada, mantendo B operante e sem ressuscitar sessões na reativação.

### Turno de referência por loja

| Etapa | Ação e resultado exigido |
|---|---|
| Abertura | CASHIER abre com R$ 100,00. Recusar segunda abertura. Abrir mesas 01 e 02 e balcão identificado. |
| Envio | Na 01 enviar juntos três bebidas a R$ 6,00 para bar e pizza para cozinha com sabores de R$ 50 e R$ 60, borda de R$ 8 e adicional de R$ 4. Maior preço resulta em R$ 72. Montar outra antes de OWNER mudar para média. Recusar preço antigo, reconfirmar e enviar por R$ 67 no balcão. Validar frações, nomes, valores e regra anteriores intactos. |
| Transferência | Com produção ativa e sacola ainda não enviada, mover 01 para 03. Verificar mesma raiz, histórico, origem livre, destino ocupado, novo rótulo no KDS e rascunho intacto na mesma aba após recarga. Descartar explicitamente esse rascunho antes de liquidar. Encerrar 02 vazia com motivo. |
| Ajustes | Pedir 1 de 3 bebidas. Bloquear avanço da linha e pagamento inclusive com exceção. Rejeitar, retomar mesmo estágio, pedir novamente e aprovar uma. Produzir e entregar as duas restantes e a pizza. Negar exceção ao garçom. Gestor aprova diretamente uma bebida entregue com motivo. Restam R$ 6 mais R$ 72, com original de R$ 90 e histórico integral. |
| Balcão | Quitar R$ 67 em crédito sem serviço antes do preparo. Verificar CLOSED ainda na fila, avançar até READY e entregar. |
| Mesa e corte | Com serviço de 10%, provar recusa ao garçom antes da autorização. OWNER habilita. WAITER recebe PIX de R$ 30 antes do corte, congelando serviço de R$ 7,80. CLOSING impede reabrir e cancelar. Após o corte CASHIER recebe R$ 60 em espécie, aplica R$ 55,80, devolve R$ 4,20 e libera 03. |
| Turno | Suprir R$ 20 antes e retirar R$ 15 depois do corte com motivo. Dinheiro esperado R$ 160,80, PIX R$ 30, crédito R$ 67, débito zero. Contar R$ 160 em dinheiro e valores exatos nos demais. Fechar uma vez, quatro linhas imutáveis, diferença de −R$ 0,80 em espécie. Negar movimento e parcela nesse turno após fechar. |

Fixar fuso da loja, D antes e D+1 a partir de business_day_start. No cenário numérico concluir balcão, decisões e cancelamento vazio em D. CD10-02. Em teste rápido dedicado após o setup, posicionar o corte com pelo menos 30 s de folga pelo relógio PostgreSQL, sem alterar a preferência entre parcelas. Comparar WEEK na mesma semana ISO, senão MONTH no mesmo mês, senão YEAR no mesmo ano. Em 31/12 → 01/01 comparar apenas os dois dias separados no ensaio real. Se perder a janela, invalidar a execução. Complementar com casos determinísticos do calendário às 04:59 e 05:00, inclusive virada de ano.

Em `/gestao/relatorios` conferir `/reports/summary`, `products`, `orders`, `shifts` e `cancellations` por dia e período comum, paginando até o fim. D tem venda de R$ 67, recebimentos de R$ 97, duas aprovações incluindo a exceção, uma rejeição e uma comanda cancelada separada. D+1 tem venda de R$ 85,80 e recebimento de R$ 55,80. Turno inteiro pela abertura em D, movimentos pelos dias próprios. No conjunto, vendas e aplicados de R$ 152,80, ticket médio de R$ 76,40, produtos líquidos de R$ 145 (duas pizzas e uma bebida). Verificar B também com valores sentinela diferentes em rodada adicional para detectar troca de totais.

## 4. Disputas, falhas e retomada

### Disputas controladas

Usar barreira de banco, observar pg_blocking_pids e confirmar estado final por terceira conexão. Repetir nas duas ordens com limite externo finito por cenário. Registrar início, bloqueio observado, soltura e término. Medir duração da transação separadamente. Enquanto a raiz de A está retida, exigir conclusão de envio em outra raiz com outro ator e de ciclo envio → preparo → recebimento em B antes de soltar A, respeitando o orçamento do comando bloqueado. Repetir invertendo lojas. Não confundir contenção legítima no mesmo turno ou ator com bloqueio global.

| Disputa | Invariante depois dos dois resultados |
|---|---|
| Abertura e duas transferências ao mesmo destino | Uma ocupação ativa, histórico apenas do vencedor, sem perda de origem do perdedor. Mesas travadas por ID antes da raiz. |
| Dois envios, edição de regra e pedido de conta | Cada lote aceito aparece uma vez, snapshot coerente, revisão antiga ou preço divergente exige revisão. |
| Avanço × solicitação, decisões opostas e primeira parcela × pendência | Serialização compatível com raiz → item → solicitação. Uma decisão terminal. Nunca parcela com solicitação ainda pendente nem cancelamento criado após pagamento. |
| Dois recebimentos finais e fechamento × parcela ou movimento | Turno antes da raiz. Uma quitação, nenhuma ultrapassagem. Fechamento inclui tudo que venceu a disputa ou recusa prévia desatualizada. Escrita posterior no turno fechado falha. |

Exigir zero SQLSTATE 40P01, delta zero de deadlocks em pg_stat_database na base isolada, zero espera sem término, zero 5xx inesperado e nenhuma divergência de auditoria. Distinguir conflitos esperados por código, sem aceitar qualquer erro como vitória. Medir contagem de SQL para 1 e 100 resultados, excluindo autenticação. Tetos de SELECTs de negócio por resumo/produtos/turnos/comandas/decisões de 6/3/6/4/3. Investigar crescimento por linha em KDS, consumo e caixa. Medir páginas e bytes de ativos, custo do ranking e tempo de conferência. Recalcular saldo a cada parcela pode custar O(p²) acumulado em p parcelas, testar série longa sem introduzir cache de totais.

### Resposta perdida depois do commit

Parametrizar **SEND_BATCH, TRANSFER_TABLE, REQUEST_CANCELLATION, DECIDE_CANCELLATION, CONFIRM_PAYMENT, OPEN_SHIFT, REGISTER_MOVEMENT** (ambos os tipos) **e CLOSE_SHIFT**. Para cada linha usar uma execução com verificação imediata e outra com recarga da mesma aba.

1. Interceptar a resposta do BFF no teste. Deixar o POST real terminar, reter status e resultado apenas em memória e confirmar commit em outra conexão pela chave e efeito. Interromper a entrega ao navegador antes de qualquer byte de sucesso. Uma requisição abortada antes de chegar ao servidor não satisfaz o caso.
2. Conferir estado incerto sem sucesso por SSE, sem duplicação por clique, Enter ou retorno da rede. Preservar intenção em sessionStorage por tenant, conta e operação. Verificar pela UI mesmo após saída da lista ativa. Comparar método, alvo, conteúdo congelado e Idempotency-Key, inclusive turno original. Validar também armazenamento indisponível e aviso de risco.
3. Exigir mesmo status e resultado de negócio original, uma reserva persistida, mesmos IDs, revisões, efeitos, auditorias previstas e nenhum sinal adicional por replay. Cobrir parcela parcial e final, transferência já consumada, solicitação já decidida e turno já encerrado. Testar em paralelo a mesma chave. Conteúdo ou alvo válido divergente no mesmo escopo dá 409. Revogação impede replay e exige conferência autorizada antes de nova cobrança.
4. No contracaso abortar a transação antes do commit. Zero efeito, reserva e aviso. Repetição autorizada pela mesma chave deve funcionar uma vez.

### Rede e limites

- Interromper somente SSE mantendo REST, depois toda a rede de uma estação, depois descartar silenciosamente bytes sem FIN nem evento offline. Gerar mudanças em outra estação. Checar SyncStatus textual, primeiro heartbeat em até 10 s após abertura e detecção de silêncio após 35 s do último heartbeat. Usar relógio controlado em Vitest e timestamps reais em Playwright. Em aba visível com REST saudável e SSE indisponível observar pelo menos dois intervalos de polling de 5 s. Na queda total manter estado desatualizado, sem simular confirmação. Ocultar suspende. Relatórios permanecem manuais.
- Fechar canal antigo, observar espera progressiva com jitter até 30 s respeitando Retry-After, novo ticket a cada tentativa, reconciliação REST na abertura e ao voltar à aba. Rejeitar ticket expirado, reutilizado e de processo anterior. Sessão revogada interrompe tentativas. Após recuperação, um canal por estação, polling normal suspenso, estado igual ao banco. Injetar aviso durante GET, resposta antiga e clique antes dos 150 ms de agrupamento. Uma leitura por visão em voo, nova leitura pendente, zero POST com confirmação invalidada.
- Testar limites `events.*` no valor e em +1 por conta/unidade/global. Defaults de tickets 8/256/4096 com validade máxima de 30 s e limpeza a cada 5 s, streams 6/64/256, 16 frames por fila, 8.192 bytes por quadro de mudança e 32 writers. Provar a configuração padrão e usar limites reduzidos isolados para atingir cada dimensão sem esbarrar antes em outra. Conferir 429 na admissão excedente, liberação por expiração, erro e revogação, encerramento de leitor lento e recuperação de capacidade. Medir fila, threads e heap após ciclos. Distribuição por aviso cresce com os assinantes da unidade. Saturação global pode afetar ambas, manter REST disponível.

### Processo da API

Em execuções independentes, manter banco, BFF e abas vivos, rascunho local, parcelas e solicitações confirmadas, streams de A e B ativos, um leitor lento e uma escrita em voo. Interromper apenas a API. Marcar tempos monotônicos de sinal, recusa de tráfego, último frame, saída, nova prontidão e reconciliação.

- **SIGTERM** via docker stop --time 45 com janela de observação superior a 30 s sem kill antecipado. Exigir saída antes de 30 s e antes do limite efetivo da plataforma, sem escalada, aviso de timeout de fase, travamento, erro async tardio ou resposta misturada com JSON. Repetir com a tolerância real de parada. Se falhar, localizar a espera entre drenagem e @PreDestroy antes de propor fechamento antecipado dos streams.
- **SIGKILL** com commit já visível e, separadamente, transação aberta bloqueada. Não depender de callbacks. Após reinício com o mesmo volume, verificar ausência de sessão de banco órfã e locks residuais. Classificar a operação em voo por commit inteiro ou rollback inteiro. Resolver ambiguidade com a chave original.

Nos dois casos exigir novo processo saudável no limite local de espera de 180 s, login ainda válido ou reautenticação legítima, streams novos, restauração da sacola na mesma aba e continuação até conferência. Sem perda de commit ou duplicação. Um aviso transitório pode se perder entre commit e publicação. A leitura REST deve recuperar o fato.

## 5. Backup lógico e prova de recuperação

### Contrato da automação (CD10-04)

Três entradas operacionais separadas para gerar backup, restaurar em destino vazio e orquestrar a prova. Receber identificadores de ambiente, origem ou destino, diretório protegido e referência a credencial segregada. Restringir a prova destrutiva a recursos descartáveis criados pela execução. Recusar origem igual ao destino, identidade ambígua, destino povoado, versão incompatível, arquivo existente a sobrescrever ou manifesto inválido. Falhar com saída não zero por etapa. Limpar temporários em finally sem remover a origem nem o último backup válido.

- Usar postgres:17-alpine por padrão ou cliente nativo validado (pg_dump --version 17.x), servidor 17 e PGPASSFILE restrito. Excluir pg_stat_statements da produção e do dump. Para papel gerenciado distinto oferecer explicitamente --no-owner --no-privileges e validar concessões. Fornecer autenticação por arquivo de senha temporário protegido de acesso exclusivo, referenciado por PGPASSFILE ou segredo montado equivalente. Nada em argumentos, URL com senha, histórico, tracing, logs ou artefatos públicos. Não ecoar ambiente nem configuração Compose resolvida. Restringir e cifrar o backup em trânsito e repouso, guardar chave separada e verificar uma cópia fora do volume de origem. O dump contém hashes de senha e dados internos.
- Gerar com pg_dump em formato custom completo de uma base, sem filtro de tabela, em arquivo temporário binário. Conferir saída, tamanho, inventário via pg_restore --list e SHA-256 sobre o arquivo. Publicar atomicamente só após sucesso, com manifesto protegido independente contendo UTC do snapshot, fim, versões, build, tamanho e checksum. Revalidar após cópia e antes da leitura. Um byte alterado deve impedir a restauração. Listagem e checksum não provam que o conteúdo restaura.
- Provisionar destino PG17 isolado a partir de template0, compatível em encoding, locale, extensões e permissões. Preparar papéis e concessões necessários por canal seguro, pois o dump da base não inclui globais do cluster. Verificar proprietários e ACLs. Executar pg_restore com transação única e parada no primeiro erro, todas as seções, sem limpeza da origem, sem desabilitar triggers, sem repair, baseline ou recriação pelo Hibernate. Bloquear conexão da aplicação até terminar. Atualizar estatísticas e conferir acesso com o papel real.

### Prova DR automatizada

1. Em cada loja incluir turno fechado com quatro reconciliações e outro OPEN, movimentos, mesas e balcões, comandas OPEN, CLOSING parcial, CLOSED integral e CANCELLED, snapshots de pizza sob ambas as regras, transferência, REQUESTED em comanda sem pagamento, APPROVED e REJECTED, pagamentos, audit_event e idempotency_record. Guardar em memória intenção e resposta de parcela confirmada. Usar Flyway progressivo target=4 → 7 → 8. Incluir legado válido criado nas versões anteriores apropriadas antes da migração normal até V8, inclusive pagamento pré-V6 e terminais sem dia pré-V8.
2. Para comparar com escritas concorrentes, abrir transação de leitura REPEATABLE READ, estabelecer e exportar snapshot, mantê-la aberta durante o pg_dump com --snapshot correspondente. Computar referência na mesma visão. Confirmar uma intenção antes e outra depois da captura enquanto a origem continua ativa. A primeira entra inteira e a segunda fica inteira fora, inclusive auditoria e idempotência. Monitorar duração e espaço, pois a visão longa retém versões. Na atualização planejada interromper escritas previamente.
3. Restaurar em outra instância vazia sem reutilizar volume. Antes de iniciar tráfego comparar todas as tabelas por contagem global e por tenant quando aplicável e igualdade de todas as colunas ordenadas por chave, com representação estável de NULL, bytea, JSON, decimais e horários UTC. Fazer comparação em fluxo em ambiente protegido, publicar apenas resultado e contagens. Conferir sequências existentes contra regressão ou colisão, separadamente da visão MVCC.
4. Comparar catálogo de origem e destino por nomes e definições, incluindo FKs compostas, unicidades parciais, índices, funções, triggers habilitados, diferimento e convalidated. Subir o mesmo build Spring isolado apontando exclusivamente ao destino, sem ADMIN_EMAIL/ADMIN_PASSWORD. Exigir Flyway validando histórico bem-sucedido e checksums de V1–V8 contra as migrations originais, zero pendentes ou reaplicadas, Hibernate validate, /health 200, mesmo ADMIN e login funcional. Recusar migração ausente ou alterada. Validar novamente antes das novas escritas.
5. Executar os controles SQL abaixo no destino isolado. Depois autenticar o autor original e repetir CONFIRM_PAYMENT pré-snapshot com a mesma chave, alvo e corpo. Exigir resultado original e nenhuma diferença nas contagens. Registrar nova parcela para quitar CLOSING, decidir REQUESTED em outra comanda, concluir os demais atendimentos, fechar o turno e conferir os cinco relatórios e a tela contra diário restaurado mais deltas, por loja. Repetir negações cruzadas. Verificar ausência da escrita posterior ao snapshot antes de qualquer reconciliação humana.

### Provas SQL sem interferência da API

Usar conexões normais com triggers ativos, dados válidos em todos os outros campos, controle positivo revertido e transação independente por caso. Inspecionar SQLSTATE e nome da constraint ou origem exata da exceção, nunca aceitar erro genérico. Reverter alterações de teste. Conferir que os quatro CHECK continuam com **convalidated=false** e preservam o legado.

| Objeto | Controle negativo esperado |
|---|---|
| V6 ck_payment_date e ck_payment_shift | CD10-01. OPEN válido e operational_date NULL exige 23514 em ck_payment_context. Ambos NULL exigem rejeição por check_open. Inspecionar definição e convalidated=false de ck_payment_shift e ck_payment_date em pg_constraint. |
| V8 ck_order_closed_day e ck_request_decided_day | INSERT customer_order CLOSED e CANCELLED com NULL e infinity exige 23514 em ck_order_closed_day. cancellation_request terminal sem dia exige 23514 por guard_cancellation sem constraint. Exceção entregue aprovada com decided_operational_date infinity exige 23514 em ck_request_decided_day. |
| Integridade e imutabilidade | Tentar vínculo entre tenants, segunda ocupação ativa, pagamento em turno fechado, alteração de serviço congelado, segunda decisão e edição de conferência. Confirmar FK, índice e guards esperados. |
| check_shift e check_lines | Forçar verificação diferida ao fechar sem quatro meios e ao inserir linha em turno ainda aberto. Exigir falha de conferência incompleta. Provar commit válido pelo fechamento real da jornada. |

### Medições obrigatórias

Registrar por execução máquina, versão, volume de dados e bytes do dump, instante UTC do snapshot recuperável T0, incidente simulado T1 e liberação verificada T2. Usar relógio comum e duração monotônica. **RPO observado** = T1 − T0 para o último backup íntegro disponível no incidente, acompanhado da última confirmação recuperada e quantidade e valor dos commits ausentes. **RTO observado** = T2 − T1, incluindo provisionamento, obtenção e verificação da cópia, restore, validações, subida e prova funcional de leitura e escrita. Marcar à parte a duração do dump e a conclusão do turno. Medir também parada planejada com zero escrita após congelamento.

| Ensaio local | RPO e perdas | RTO e tempos por etapa |
|---|---|---|
| Incidente durante operação | 18,595 s, 1 suprimento de R$ 1,00 | 111,914 s até conferência, captura em 18,203 s antes do incidente |
| Atualização com escritas suspensas | 13,293 s, nenhuma escrita perdida | 77,914 s até conferência, captura em 13,016 s antes do incidente |

Amostras locais de 30/12/2026, com outras suítes simultâneas. Ver relatório para o escopo da prova. Sem SLA inferido. Periodicidade, retenção, custodiante e perda e indisponibilidade toleráveis dependem de decisão documentada da loja antes do piloto.

## 6. Aceite técnico em CI

CD10-03. CI CD-010 em push e pull request com jobs paralelos independentes backend-verify, reporting-load, frontend-checks, e2e-regression, homologation-e2e, dr-backup-restore, backup-s3 e frontend-container, projetos Compose exclusivos descartáveis e prazos finitos. CD10-06. Remover DB_PASSWORD e JWT_SECRET antes de npm run test:e2e. Ensaiar PORT alternativo e docker pause do banco com /health, documentando defeitos conforme §1. O timeout atual de 480 s por teste Playwright recomenda casos independentes.

| Prova obrigatória no candidato | Evidência para aprovar |
|---|---|
| Regressão e congelamento | Build e suítes verdes, diff contra base sem mudança em V1–V8 nem migration extra, fichas de defeito para cada ajuste. |
| Spring e PostgreSQL | Todas as rodadas e ordens de disputa concluídas com progresso bilateral, sem vazamento, deadlock, N+1 novo ou efeito duplicado. Contagens e tempos por cenário. |
| Vitest e Playwright/Compose | Turno, corte, matriz completa de perdas, relógios e indisponibilidade, dois modos de parada e retomada, totais exatos, teclado e impressão simulada. |
| DR isolado | Cópia corrompida recusada, destino vazio comprovado, igualdade antes da retomada, catálogo e controles negativos aprovados, replay e fechamento reconciliados. Anexar também medições locais de RPO/RTO ao aceite. |
| Sigilo e limpeza | Zero ocorrência proibida, nenhum volume temporário sobrevivente e nenhuma alteração fora dos recursos da execução. |

Guardar relatório sanitizado por SHA, data UTC, ambiente, versões, seed, cenário, tentativas, amostras, p50/p95/máximo quando houver volume, códigos, resultados e desvios. Identificar explicitamente o que rodou separado, inclusive carga anual. Teste ignorado, timeout ou nova tentativa verde sem explicar falha anterior deixa a prova pendente. CI não publica produção.

**Sigilo em todas as camadas.** Usar marcadores sintéticos distintos em autenticação, ticket, cookie, senha, observação, motivo e corpo. Exercitar sucesso, erro de validação, falha SQL, timeout, desconexão e shutdown. Examinar em ambiente restrito stdout/stderr, acessos HTTP, proxy, banco, APM, scripts, CI e coleta dos provedores. Procurar valores e formas codificadas, Authorization, Cookie/Set-Cookie, JWT, query de ticket, hashes de credenciais ou pedidos, parâmetros SQL, corpos JSON e motivos internos. Suprimir na origem antes da coleta. Não anexar dumps, HAR, traces, estado do navegador ou logs brutos. Registrar só categoria e contagem de violações. Falta de visibilidade ou impossibilidade de ocultar queries na borda bloqueia liberação. Preservar auditoria transacional protegida.

## 7. Runbook de staging e loja

Usar o mesmo candidato da CI, dados sintéticos, ambiente separado e uma réplica efetiva inclusive durante substituição. Para cada item anotar data, responsável, versão, configuração sem valores secretos, equipamento/plano, resultado, evidência sanitizada e pendência. Engenharia responde por nuvem e DR, gestor e operadores pela homologação física.

### Nuvem e configuração

- [ ] No mesmo ambiente Railway, Next.js em contêiner, API, PostgreSQL 17 privado e cron horário. Next e Spring com APP_ORIGIN igual à origem HTTPS exata da UI, sem caminho ou barra final. Security.validateOrigin aceita também HTTP, portanto conferir a configuração publicada. API_URL=http://api.railway.internal:8180 do BFF para a API em DNS e porta internos, PUBLIC_API_URL explícita com origem HTTPS acessível pelo navegador para SSE. Fallback local não serve à nuvem. Testar mutação com Origin ausente ou diferente, recusa 403, e acesso correto após login.
- [ ] Somente backend recebe JWT_SECRET aleatório exclusivo de pelo menos 32 bytes UTF-8 sem espaços nas pontas, JWT_TTL_HOURS positivo, DB_URL e DB_USER adequados e DB_PASSWORD secreto e distinto por ambiente. Credencial de banco apenas nos consumidores necessários. Sem segredos de API no build ou runtime Next. Provisionar ADMIN_EMAIL e ADMIN_PASSWORD apenas no bootstrap, trocar senha inicial, remover ambos na plataforma e recriar processo. Provar uma conta global e login válido sem reprovisionamento.
- [ ] Conferir cd_session HttpOnly, Secure em produção, SameSite=Lax, Path=/, expiração, logout e revogação. Sem JWT no JS ou URL. Conferir HTTPS e identidade nas origens públicas, terminação e reencaminhamento da borda e TLS com certificado validado em API e cron → PG17. BFF → API usa HTTP sobre a [rede privada WireGuard](https://docs.railway.com/networking/private-networking), sem TLS de aplicação. Provar isolamento por ambiente e DNS, sem credenciais da API ou banco no Next. Documentar qualquer trecho sem prova. Verificar banco sem exposição pública, UID não root da API, porta, readiness e parada do §4 no plano contratado.
- [ ] Ticket pelo BFF e EventSource direto navegador → Railway sem credenciais de cookie. Testar CORS com origem correta, ausente e host parecido, Vary Origin, no-store, expiração e uso único. Cronometrar frames no cliente por mais de 30 min, atravessando renovação do stream. Heartbeats individuais a cada 15 s sem agrupamento, mudanças visíveis antes do próximo heartbeat em rede estável. Confirmar reconciliação após queda silenciosa e troca Wi-Fi/4G em ambos os sentidos. X-Accel-Buffering isolado não comprova entrega.
- [ ] Medir CPU, heap usado após GC, RSS e limites do contêiner, reinícios, conexões e espera no pool, CPU e temporários do PG, duração e memória do contêiner Next.js com BFF. Registrar pico e estabilização após três ciclos, sem OOM, crescimento contínuo de streams ou esgotamento do pool. Repetir a carga anual do §2 nas cinco rotas pertinentes e registrar tempos reais. Em condições saudáveis exigir cada fetch do BFF abaixo de 10 s e respostas antes dos limites de cliente e plataforma, sem timeout ou 5xx. Se exceder, investigar plano, JIT, rede e capacidade antes de alterar prazos.

### Dispositivos e papel

- [ ] Garçom em Android e iOS, navegador e largura CSS registrados, incluir 360 px. Percorrer salão → pizza → transferência → atualização de preço → envio → entrega → pagamento autorizado. Bloquear tela, retornar e trocar rede. Conferir sacola, estado textual, foco, alvos de 44 px, ausência de corte e de rolagem horizontal indevida.
- [ ] KDS em tablet e monitor na distância e iluminação reais. Identificar mesa após transferência, sabores, observações, pausa e retomada sem erro. Ativar som por gesto e confirmar chegada audível no ruído da cozinha e alerta visual com áudio bloqueado. Conferir filtros, legibilidade, ações de 60 px e nenhuma informação financeira.
- [ ] Caixa em desktop e tablet. Operador abre, recebe, confere troco, movimenta, fecha e reconsulta diferença imutável. Exercitar toque, Tab, Enter, Escape, retorno de foco e bloqueio de confirmação obsoleta. Gestor confronta relatórios com a folha.
- [ ] Imprimir fisicamente pré-conta longa e conferência nos dois formatos. Na térmica selecionar 80 mm, área útil central de 72 mm, margens iniciais de 4 mm. Em A4 retrato usar 12 mm. Desligar cabeçalhos e rodapés do navegador. Registrar impressora, navegador, escala, margens e corte efetivo. Conferir primeira e última linha, quebras, pizzas, adicionais, observações, cancelamentos, serviço, parcelas, troco, saldo e totais aplicáveis. Sem sobreposição, truncamento, duplicação, controles ou motivos internos. Exigir leitura completa após corte físico.

### Atualização e retorno

1. Responsável registra versões compatíveis e janela, comunica parada, resolve intenções incertas e confere caixa. Bloqueia entrada de tráfego e para a réplica. Confirma fim de transações e ausência de escritores.
2. Gera backup pré-deploy, verifica cópia independente e testa restauração em destino isolado. Se falhar, aborta antes de migrar e mantém a origem intacta.
3. Confere histórico, aplica somente migrations aprovadas pendentes sob exclusão, com tráfego fechado. Na base atual em V8 são zero. Se Flyway executar na partida, manter a API isolada até validar. Sobe API e BFF compatíveis, verifica saúde, login, isolamento, SSE, comanda, turno e relatórios antes de reabrir.
4. Se houver falha, interrompe escritas e preserva a base afetada para investigação. Volta apenas de binários exige compatibilidade demonstrada com schema e dados. Após escritas sob migrations novas, restaurar backup pré-deploy em banco limpo e voltar ao par anterior compatível. Nunca editar histórico Flyway nem executar downgrade improvisado.
5. Antes de liberar, identificar commits posteriores ao snapshot, inclusive cobranças externas, conciliar com operadores e comprovantes e obter aprovação do gestor sobre perdas e recuperação. Chaves posteriores podem estar ausentes. Não repetir pagamentos às cegas. Revalidar contas e revogações que possam ter retrocedido, obrigatoriamente rotacionar JWT_SECRET após restore antes de reabrir tráfego (CD10-05), provar na recuperação que 100% dos tokens anteriores são inválidos e exigir nova autenticação. Repetir controles de prontidão e registrar RPO/RTO efetivos.

## 8. Decisão do piloto e riscos residuais

**Go** somente com todas as provas técnicas na mesma versão, checklist presencial e de nuvem completo, backup recuperado e retorno ensaiado, janela de perda e tempo de recuperação aceitos pela loja, zero divergência de centavos, isolamento ou autoria e aprovação registrada por engenharia e gestor. Registrar decisão, SHA, loja, data e responsáveis. Qualquer item obrigatório falho, sem evidência ou pendente implica **No-Go**. Corrigir com ficha, repetir a prova e regressões afetadas e renovar a decisão. Suspender o piloto se esses critérios deixarem de valer.

Permanecem riscos de indisponibilidade da réplica única, perda de aviso entre commit e SSE, perda de rascunho ou intenção ao destruir armazenamento local, disputa por recursos globais, variação de JIT e latência, incompatibilidades físicas e perda de escritas posteriores ao backup lógico. Na dúvida sobre cobrança, interromper a repetição e chamar o responsável para confrontar pagamento, comanda e turno. Sem rede, interromper confirmações até reconciliar. Ficam em aberto a reprodução das medições no ambiente alvo, os limites aceitos pela operação e eventuais defeitos reproduzidos. Esta especificação não libera o piloto.

~~~~~~

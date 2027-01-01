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

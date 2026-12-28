export const cookieName = "cd_session";
export type Identity = {
  id: string;
  name: string;
  email: string;
  role: "ADMIN" | "OWNER" | "MANAGER" | "WAITER" | "CASHIER" | "KITCHEN";
  tenantId: string | null;
  mustChangePassword: boolean;
};

export function identity({ id, name, email, role, tenantId, mustChangePassword }: Identity): Identity {
  return { id, name, email, role, tenantId, mustChangePassword };
}

export function backend(path: string, token?: string, body?: object) {
  const base = process.env.API_URL?.replace(/\/+$/, "");
  return fetch(base + path, {
    method: path === "/auth/me" ? "GET" : "POST",
    headers: {
      ...(token ? { Authorization: "Bearer " + token } : {}),
      ...(body ? { "Content-Type": "application/json" } : {}),
    },
    body: body && JSON.stringify(body),
    cache: "no-store",
    redirect: "error",
    signal: AbortSignal.timeout(10000),
  });
}

import { NextRequest, NextResponse } from "next/server";
import { backend, cookieName, identity } from "../../../session";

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

async function route(req: NextRequest) {
  const path = req.nextUrl.pathname.slice(4);
  const login = path === "/auth/login";
  const logout = path === "/auth/logout";
  const change = path === "/auth/change-password";
  const me = path === "/auth/me";
  if (!(me || login || logout || change)) return problem(404, "NOT_FOUND", "Rota desconhecida.");
  if (req.method !== (me ? "GET" : "POST")) return problem(405, "METHOD_NOT_ALLOWED", "Método não permitido.");
  const origin = process.env.APP_ORIGIN;
  if (!me && (!origin || req.headers.get("origin") !== origin))
    return problem(403, "INVALID_ORIGIN", "Origem inválida.");

  const token = login ? undefined : req.cookies.get(cookieName)?.value;
  const invalid = () => cookie(problem(401, "INVALID_SESSION", "Sessão inválida. Entre novamente."));
  const unconfirmed = () => cookie(problem(503, "LOGOUT_UNCONFIRMED",
    "Sessão local removida. Não foi possível confirmar a saída nos outros dispositivos."));
  if (!login && !token) return logout ? unconfirmed() : invalid();

  let body;
  if (login || change) {
    const input = await req.json().catch(() => null);
    if (!input || typeof input !== "object") return problem(400, "VALIDATION_ERROR", "Dados inválidos.");
    body = login ? { email: input.email, password: input.password }
      : { currentPassword: input.currentPassword, newPassword: input.newPassword };
  }
  try {
    const response = await backend(path, token, body);
    if (logout && response.status !== 204) return unconfirmed();
    if (response.status === 401 && !login) return invalid();
    if (!response.ok) {
      if (response.status === 500) return problem(500, "INTERNAL_ERROR", "Erro interno. Tente novamente.");
      if (response.status >= 500) throw new Error();
      const { code, message, fields } = await response.json();
      return problem(response.status, code, message, fields);
    }
    if (logout || change) {
      if (response.status !== 204) throw new Error();
      return cookie(new NextResponse(null, { status: 204, headers }));
    }
    const data = await response.json();
    if (me) return NextResponse.json(identity(data), { headers });
    if (!data.token || !(data.expiresAt > Date.now() / 1000)) throw new Error();
    return cookie(NextResponse.json(identity(data.identity), { headers }), data.token, data.expiresAt);
  } catch {
    return logout ? unconfirmed() : problem(503, "UNAVAILABLE", "Serviço indisponível. Tente novamente.");
  }
}

export { route as GET, route as POST, route as HEAD, route as PUT, route as DELETE, route as PATCH, route as OPTIONS };

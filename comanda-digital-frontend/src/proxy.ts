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
    const next=NextResponse.next();
    if(req.nextUrl.pathname==="/gestao/relatorios") next.headers.set("Cache-Control","private, no-store");
    return next;
  } catch {
    return retry();
  }
}

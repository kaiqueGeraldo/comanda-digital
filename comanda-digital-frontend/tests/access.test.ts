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

import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import { backend, cookieName, identity } from "./session";

export async function access(page: "login" | "change" | "home") {
  const token = (await cookies()).get(cookieName)?.value;
  const response = token ? await backend("/auth/me", token).catch(() => null) : null;
  if (!response?.ok) {
    if (page !== "login") redirect("/login");
    return null;
  }
  const user = identity(await response.json());
  if (user.mustChangePassword && page !== "change") redirect("/alterar-senha");
  if (page === "login") redirect("/inicio");
  return user;
}

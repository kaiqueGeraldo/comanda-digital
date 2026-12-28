import { Retry } from "../../retry";
import { access } from "../../access";
import { Logout } from "../../components";
import Link from "next/link";

const roles = { ADMIN: "Administrador global", OWNER: "Proprietário", MANAGER: "Gerente",
  WAITER: "Garçom", CASHIER: "Caixa", KITCHEN: "Cozinha" };

export default async function Home() {
  const user = await access("home");
  if (!user) return <Retry />;
  return <>
    <h1>Olá, {user.name}</h1>
    <dl className="my-7 grid gap-2">
      <dt>E-mail</dt><dd>{user.email}</dd>
      <dt>Perfil</dt><dd>{roles[user.role]}</dd>
      {user.tenantId && <><dt>Unidade</dt><dd>{user.tenantName}</dd></>}
    </dl>
    <Link href="/alterar-senha">Alterar senha</Link>
    <Logout />
  </>;
}

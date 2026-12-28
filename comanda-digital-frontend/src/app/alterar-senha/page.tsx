import Link from "next/link";
import { access } from "../../access";
import { SessionForm, Logout } from "../../components";
export default async function Change() {
  const user = await access("change");
  return <>
    <SessionForm change requiredChange={user?.mustChangePassword} />
    {!user?.mustChangePassword && <Link href="/inicio">Voltar ao início</Link>}
    <Logout />
  </>;
}

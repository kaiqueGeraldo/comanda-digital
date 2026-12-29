import { Brand } from "../../components/ui";
import { Retry } from "../../retry";
import { destination } from "../../session";
import { access } from "../../access";
import { SessionForm, Logout } from "../../components";
export default async function Change() {
  const user = await access("change");
  if (!user) return <Retry />;
  return (
    <div className="auth">
      <Brand />
      <section>
        <SessionForm change requiredChange={user?.mustChangePassword} />
        {!user?.mustChangePassword && <a href={destination(user)}>Voltar ao início</a>}
        <Logout />
      </section>
    </div>
  );
}

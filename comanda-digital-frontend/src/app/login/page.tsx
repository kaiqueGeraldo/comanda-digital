import { Brand } from "../../components/ui";
import { access } from "../../access";
import { SessionForm } from "../../components";
export default async function Login({ searchParams }: { searchParams: Promise<{ aviso?: string }> }) {
  await access("login");
  const { aviso } = await searchParams;
  return (
    <div className="auth">
      <Brand />
      <section>
        <SessionForm
          notice={
            aviso === "senha"
              ? "Senha alterada. Entre com a nova senha."
              : aviso === "saida"
                ? "Sessão local removida. Não foi possível confirmar a saída nos outros dispositivos."
                : undefined
          }
        />
      </section>
    </div>
  );
}
